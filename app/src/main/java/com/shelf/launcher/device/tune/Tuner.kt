package com.shelf.launcher.device.tune

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** What the tuner is doing right now (settings page, R1 tile, notification). */
data class TunerStatus(
    val supported: Boolean = false,
    /** "Device" or the game / app the active profile belongs to. */
    val source: String = "Device",
    /** (682bd) Whose profile that is: the game's own, its app / emulator package's, its console's or the device-wide one. */
    val sourceKind: TuneSource = TuneSource.DEVICE,
    val profile: TuneProfile = TuneProfile(),
    /** AutoTDP's current scale (1 = the profile's own caps). */
    val level: Float = 1f,
    val targetFps: Int? = null,
    val fps: Float? = null,
    val powerW: Float? = null,
    val tempC: Float? = null,
    val fanPercent: Int? = null,
    val sleeping: Boolean = false,
    /** Last write that didn't stick, or null. */
    val note: String? = null,
    /** Extra underclock steps the heat guard is holding (0 = none). */
    val heatStep: Int = 0,
    /** (682bd) What those steps take off the current caps, % - temporary, never written into a profile. */
    val heatCut: Int = 0,
    /** (682bd) The heat guard's smoothed reading, °C (null: off or no reading). */
    val heatC: Float? = null,
    /** (779) The heat guard is on during a game but has had no temperature reading for a while (TuneFailSafe.heatBlind). */
    val heatBlind: Boolean = false,
    /** (779) Fan curve / hold temp without a temperature reading: the fan is held at its safe speed (TuneFailSafe.fanPercent). */
    val fanFailSafe: Boolean = false,
    /** (682bd) The handheld's OWN thermal control is holding a core under Voltcap's cap (its scaling_max_freq read back lower). */
    val vendorThrottle: Boolean = false,
    /**
     * Update 201: how often the handheld put its own clocks back over Voltcap's limits since they were set (AYN's
     * root service does it every 10 s while its performance mode is Standard / Performance / High), and Voltcap
     * wrote them again. Shown on the tuner page so the fight isn't hidden.
     */
    val resets: Int = 0,
    /** (Update 237, #85: the underclock AutoTDP has stepped to right now, or null when it isn't AutoTDP's to move.) */
    val autoUnderclock: Underclock? = null,
    /** (Update 429) What AutoTDP is doing (power-limited, recovering, no signal…), null when it's off. */
    val tdpState: TdpState? = null,
    /** (Update 430) [fps] is the game's own layer reading or a panel counter that proved itself; false = shown as unverified. */
    val fpsVerified: Boolean = true,
    /** (781) AutoTDP was changed for this game session only (R1 tile): the shared profile it inherits is unchanged. */
    val sessionOnly: Boolean = false,
    /** (781) AutoTDP's power budget is holding the clocks down right now (its smoothed battery draw is over the style's budget). */
    val budgetOver: Boolean = false
)

/**
 * The performance tuner: turns a [TuneProfile] into CPU / GPU caps, floors and governors, keeps the
 * device's own values to put back, swaps profiles when a game starts and ends, and handles the
 * screen-off "sleep" profile. The live parts (AutoTDP, fan control, re-applying caps that the
 * vendor's own game daemon resets mid-game) run in [TuneService].
 */
object Tuner {
    private val _status = MutableStateFlow(TunerStatus())
    val status: StateFlow<TunerStatus> = _status

    private data class Stock(
        val max: Map<String, Int>, val min: Map<String, Int>, val gov: Map<String, String>,
        val gpuMax: Int?, val gpuMin: Int?, val fanMode: Int?,
        val msmMax: String? = null, val msmMin: String? = null,
        val gpuMaxHz: String? = null, val gpuMinHz: String? = null
    )

    /**
     * [limit] = a real limit is active: the vendor's boosts are switched off and the caps are also
     * written where the perf HAL looks (msm_performance, GPU devfreq). False = put everything back.
     */
    data class Target(
        val max: Map<String, Int>, val min: Map<String, Int>, val gov: Map<String, String>,
        val gpuMax: Int?, val gpuMin: Int?, val limit: Boolean = false
    )

    @Volatile private var stock: Stock? = null
    @Volatile private var lastTarget: Target? = null
    @Volatile private var current: TuneProfile = TuneProfile()
    @Volatile private var currentKey: String? = null
    /** Where the running game's profile comes from: its store key, or null for the device-wide one. */
    @Volatile private var currentSourceKey: String? = null
    @Volatile private var level: Float = 1f
    @Volatile private var sleeping = false
    @Volatile private var started = false
    /** Stick lights as a battery / temperature light (run by [TuneService]). */
    @Volatile var ledStatus: LedStatus = LedStatus.OFF
        private set

    fun setLedStatus(context: Context, mode: LedStatus) {
        TuneStore(context).ledStatus = mode
        ledStatus = mode
        if (mode != LedStatus.OFF) TuneService.ensure(context)
        else {
            runCatching { com.shelf.launcher.data.ControllerLights.apply(context, false, false, 0, 0) }
            // Still needed for an active profile, or mid-game for the heat guard / measurements.
            if (!current.needsLoop && !current.active && !(currentKey != null && (heatGuardOn || measuring))) TuneService.stop(context)
        }
    }

    /** Blocking (root queries): never call it from composition or the main thread; use [supportedState] there. */
    val supported: Boolean get() = (TuneHardware.available && TuneHardware.clusters().isNotEmpty()).also { _supportedState.value = it }

    private val _supportedState = MutableStateFlow<Boolean?>(null)
    /** Update 373: null until probed; then whether the handheld can be tuned. Safe to read anywhere. */
    val supportedState: StateFlow<Boolean?> = _supportedState
    @Volatile private var probing = false
    @Volatile private var probedAt = 0L

    /**
     * Probes [supported] once, off the caller's thread (false is tried again after 30 s, true is kept). It waits for
     * [RootShell]'s lock like every other call, so a dead or slow root service only delays this answer: the UI shows
     * "not (yet) supported" meanwhile.
     */
    suspend fun probeSupported() {
        if (_supportedState.value == true) return
        if (_supportedState.value == false && System.currentTimeMillis() - probedAt < 30_000L) return
        if (probing) return
        probing = true
        try {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { supported }.onFailure { _supportedState.value = false } }
            probedAt = System.currentTimeMillis()
        } finally { probing = false }
    }

    /** (682bd, QA - TuneSim switched): probe [supported] again. */
    fun resetSupported() { _supportedState.value = null; probedAt = 0L; _status.value = _status.value.copy(supported = supported) }

    /** Once per process: applies the device-wide profile and watches the screen for the sleep profile. */
    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        Thread {
            runCatching {
                _status.value = _status.value.copy(supported = supported)
                if (supported) applyGlobal(app)
            }
        }.start()
        runCatching {
            app.registerReceiver(object : BroadcastReceiver() {
                override fun onReceive(c: Context, i: Intent) {
                    val off = i.action == Intent.ACTION_SCREEN_OFF
                    Thread { runCatching { onScreen(app, !off) } }.start()
                }
            }, IntentFilter().apply { addAction(Intent.ACTION_SCREEN_OFF); addAction(Intent.ACTION_SCREEN_ON) })
        }
    }

    /** The device-wide profile (Settings › Device › Performance tuner), when no game has its own. Blocking. */
    @Synchronized
    fun applyGlobal(context: Context) {
        if (currentKey != null) return // a game's profile is in charge right now
        val t = testProfile
        apply(context, t ?: TuneStore(context).global(), key = null, source = if (t != null) "QA test" else "Device")
    }

    /**
     * (Update 431, QA only — reached through the test hooks `--es voltcap_test_tune …`, see TestHooks.) A profile used for
     * this process instead of every saved one (device-wide, console, game), for controlled Stock / underclock / AutoTDP
     * comparisons on hardware. NOTHING is saved: no profile, no learned level, no measurement; null puts the saved ones back.
     */
    @Volatile var testProfile: TuneProfile? = null
        private set

    fun setTestProfile(context: Context, p: TuneProfile?) {
        testProfile = p
        val g = game
        if (g != null && currentKey != null) {
            Thread { runCatching { synchronized(this) {
                val (profile, sourceKey, label) = resolve(TuneStore(context), g)
                level = if (profile.autoTdp) AutoTdpController.startLevel(null) else 1f
                ucStep = -1; ucMode = null
                currentSourceKey = sourceKey
                apply(context, profile, g.key, label)
            } } }.start()
        } else Thread { runCatching { synchronized(this) { applyGlobal(context) } } }.start()
    }

    /**
     * (Update 431) Counts game launches (and game ends): AutoTDP starts a fresh controller for each, so a detected target,
     * a counter's proof or a failed-step floor never carries over from one game (or the home screen) to the next.
     */
    @Volatile var session = 0
        private set

    /** The running game, as launched (to work its profile out again when profiles change mid-game). */
    private data class RunningGame(val key: String, val name: String, val packageName: String?, val platform: String?, val consoleName: String?)
    @Volatile private var game: RunningGame? = null

    /**
     * Which profile a game uses, and where it comes from: its own (or its app package's), else its
     * console's ("plat:<platform>", when console profiles are on), else the device-wide one.
     * Returns (profile, store key or null for device-wide, label for "from …").
     */
    private fun resolve(store: TuneStore, g: RunningGame): Triple<TuneProfile, String?, String> {
        testProfile?.let { return Triple(withSession(it), null, "QA test") }
        // (682bd: the one rule the popup and the settings use too - TuneResolve.)
        val (p, key) = TuneResolve.pick(store::forKey, store::global, g.key, g.packageName, g.platform, store.consoleProfiles)
        val label = when {
            key == null -> "Device"
            key.startsWith("plat:") -> "${g.consoleName ?: g.platform} profile"
            else -> g.name
        }
        return Triple(withSession(p), key, label)
    }

    // ---- 781 / 782 - one action system for every performance control (owner: "the R1 AutoTDP control should affect the active
    // game rather than silently editing device-wide settings"; 782: "Make the other performance-related controls follow the same
    // profile-scoping rules ... Use one shared performance-control action system") ----

    /** The performance controls that go through [perfAction] (R1 tiles, Quick Settings tiles, the notification, the overlay). */
    enum class PerfControl { TIER, AUTO_TDP, UNDERCLOCK, POWER_CYCLE }

    /** Where a change went. */
    enum class PerfScope { SAVED_PROFILE, SESSION_ONLY, DEVICE_WIDE }

    /** 825: the longest profile name a toast's second line holds ("Saved in " before it). */
    private const val TOAST_NAME_MAX = 26

    /** What a control press changed: [profileName] whose profile, [state] what that control is set to now. */
    data class PerfChange(val scope: PerfScope, val profileName: String, val control: PerfControl, val state: String,
        val autoTdp: Boolean, val mode: AutoTdpMode) {
        val message: String get() = when (scope) {
            PerfScope.SAVED_PROFILE -> "$state · saved in $profileName"
            PerfScope.SESSION_ONLY -> "$state · this session only ($profileName unchanged) · save or undo in the quick panel"
            PerfScope.DEVICE_WIDE -> "$state · device-wide"
        }
        /**
         * 825 (D514): the same as a toast - Android cuts a toast after two lines, so [message]'s last part never showed. Two short lines:
         * what changed and for how long, then where the rest is (holding the control's tile there names the
         * profile and has Undo and Save).
         */
        val toast: String get() = when (scope) {
            PerfScope.SAVED_PROFILE -> "$state\nSaved in " + (if (profileName.length <= TOAST_NAME_MAX) profileName else "this game's profile")
            PerfScope.SESSION_ONLY -> "$state · this session only\nSave or undo in the quick panel"
            PerfScope.DEVICE_WIDE -> message
        }
    }

    /** The R1 AutoTDP cycle: off -> each style in turn -> off. Pure. */
    fun nextTdp(on: Boolean, mode: AutoTdpMode): Pair<Boolean, AutoTdpMode> {
        val modes = AutoTdpMode.values()
        return when {
            !on -> true to modes.first()
            mode == modes.last() -> false to mode
            else -> true to modes[mode.ordinal + 1]
        }
    }

    /**
     * A control's next step on a game's / a session's profile [p] - only that control's own fields: never the governor, the
     * power target, floors, fan, an underclock the control isn't about (an explicit Underclock Off stays), or anything else. Pure.
     * (The device-wide steps keep their own, older behaviour - [cycleTier], [cycleAutoTdp], [cycleUnderclock], [cycleTile].)
     */
    fun perfStep(c: PerfControl, p: TuneProfile): TuneProfile = when (c) {
        PerfControl.TIER -> p.copy(tier = CYCLE[(CYCLE.indexOf(p.tier).coerceAtLeast(0) + 1) % CYCLE.size])
        PerfControl.AUTO_TDP -> nextTdp(p.autoTdp, p.autoMode).let { (on, m) -> p.copy(autoTdp = on, autoMode = m) }
        PerfControl.UNDERCLOCK -> {
            val order = buildList {
                add(Underclock.AUTO); add(Underclock.OFF); add(Underclock.LIGHT); add(Underclock.MEDIUM); add(Underclock.HEAVY)
                if (p.underclockKhz.isNotEmpty() || p.underclockGpuMhz > 0) add(Underclock.CUSTOM)
            }
            p.copy(underclock = order[(order.indexOf(p.underclock).coerceAtLeast(0) + 1) % order.size])
        }
        PerfControl.POWER_CYCLE -> {
            val modes = AutoTdpMode.values()
            when {
                p.autoTdp && p.autoMode == modes.last() -> p.copy(autoTdp = false, tier = PowerTier.OFF)
                p.autoTdp -> p.copy(autoMode = modes[p.autoMode.ordinal + 1])
                p.tier == CYCLE.last() -> p.copy(autoTdp = true, autoMode = modes.first(), tier = PowerTier.MAX)
                else -> p.copy(tier = CYCLE[(CYCLE.indexOf(p.tier).coerceAtLeast(0) + 1) % CYCLE.size])
            }
        }
    }

    /** What [c] shows for [p] ("Power: Balanced", "AutoTDP Smooth", "Underclock Off"). Pure. */
    fun perfState(c: PerfControl, p: TuneProfile): String = when (c) {
        PerfControl.TIER -> "Power: ${p.tier.label}"
        PerfControl.AUTO_TDP -> if (p.autoTdp) "AutoTDP ${p.autoMode.label}" else "AutoTDP off"
        PerfControl.UNDERCLOCK -> "Underclock ${p.underclock.label}"
        PerfControl.POWER_CYCLE -> if (p.autoTdp) "AutoTDP ${p.autoMode.label}" else "Power: ${p.tier.label}"
    }

    /** This game session's own changes - only the fields the controls touch - over whatever profile it inherits. Never saved. */
    data class PerfPatch(val tier: PowerTier? = null, val autoTdp: Boolean? = null, val autoMode: AutoTdpMode? = null, val underclock: Underclock? = null) {
        fun applyTo(p: TuneProfile): TuneProfile =
            p.copy(tier = tier ?: p.tier, autoTdp = autoTdp ?: p.autoTdp, autoMode = autoMode ?: p.autoMode, underclock = underclock ?: p.underclock)
        /** This patch plus what changed from [from] to [to]. */
        fun plus(from: TuneProfile, to: TuneProfile): PerfPatch = copy(
            tier = if (to.tier != from.tier) to.tier else tier,
            autoTdp = if (to.autoTdp != from.autoTdp) to.autoTdp else autoTdp,
            autoMode = if (to.autoMode != from.autoMode) to.autoMode else autoMode,
            underclock = if (to.underclock != from.underclock) to.underclock else underclock)
    }
    @Volatile private var sessionPatch: PerfPatch? = null
    private fun withSession(p: TuneProfile): TuneProfile = sessionPatch?.applyTo(p) ?: p

    /** What the last press changed - tied to the session (and so the game) it was made in. */
    private sealed class PerfUndo(val session: Int) {
        class Device(session: Int, val before: TuneProfile) : PerfUndo(session)
        class Saved(session: Int, val key: String, val before: TuneProfile?) : PerfUndo(session)
        class Session(session: Int, val before: PerfPatch?) : PerfUndo(session)
        /** A "Save for this game": undoing it removes the saved profile AND gives the session's changes back, as before the save. */
        class SavedFromSession(session: Int, val key: String, val before: TuneProfile?, val patch: PerfPatch) : PerfUndo(session)
    }
    @Volatile private var perfUndo: PerfUndo? = null
    /** The last change made through [perfAction] (for the panels' feedback); null after an undo or in a later session. */
    @Volatile private var lastChange: Pair<Int, PerfChange>? = null
    val lastPerfChange: PerfChange? get() = lastChange?.takeIf { it.first == session }?.second
    /** (781) A game's session is running (its own, an inherited or a QA test profile in charge). */
    val gameRunning: Boolean get() = currentKey != null
    /** Undo is possible only in the very session (and game) the change was made in. */
    val canUndoPerf: Boolean get() = perfUndo?.session == session
    /** A session-only change can be kept for this game (never while a QA test profile runs). */
    val canSaveSessionPerf: Boolean get() = sessionPatch != null && game != null && testProfile == null
    /** Whose profile a press changes right now, for the panels ("Doom's profile", "this session (PS2 profile unchanged)"...). */
    fun perfTarget(): String {
        val g = game ?: return "the device-wide profile (no game recognised)"
        val kind = _status.value.sourceKind
        return when {
            testProfile != null -> "this session only (QA test profile - never saved)"
            sessionPatch == null && (kind == TuneSource.GAME || kind == TuneSource.APP) -> "${g.name}'s own profile (saved)"
            else -> "this session only (${sharedName(kind)} unchanged)"
        }
    }
    private fun sharedName(kind: TuneSource): String = when {
        testProfile != null -> "the QA test profile"
        kind == TuneSource.CONSOLE -> _status.value.source
        kind == TuneSource.EMULATOR -> "the emulator's profile"
        kind == TuneSource.GAME || kind == TuneSource.APP -> "${game?.name ?: "the game"}'s profile"
        else -> "the device-wide profile"
    }

    /**
     * (782, owner: "Saving a game-only override never ... unintentionally copies unrelated settings") What "Save for this game"
     * keeps: exactly what runs now - the inherited profile's settings in force plus this session's changes (a game's own profile
     * replaces its inheritance as a whole, so the rest has to come along to keep the game as it is). The per-game extras (screen rate,
     * button layout, charge limit) are only in force for a console / emulator profile; inherited from the DEVICE-WIDE profile they
     * never applied to this game, so they are left out - saving must not switch them on. Pure.
     */
    internal fun savedFromSession(running: TuneProfile, inheritedKey: String?): TuneProfile =
        if (inheritedKey == null) running.copy(refreshHz = 0, buttonLayout = null, chargeLimit = null) else running

    /** Works the running game's profile out again and applies it now (synchronous, unlike [profileChanged]). */
    private fun reapplyGame(context: Context) {
        val g = game ?: return
        val store = TuneStore(context)
        val (profile, sourceKey, label) = resolve(store, g)
        if (profile.autoTdp && !current.autoTdp) level = AutoTdpController.startLevel(if (testProfile != null) null else store.learnedLevel(g.key))
        if (!profile.autoTdp) level = 1f
        currentSourceKey = sourceKey
        apply(context, profile, g.key, label)
    }

    /**
     * Every performance control's press (R1 Power / Underclock / AutoTDP tiles, the Quick Settings tiles, the notification's power
     * action, the overlay's chips). While a recognised game runs:
     *  - its OWN saved profile (the game's, or the Android app's own) is in charge: that profile's field(s) for [c] change, saved -
     *    everything else in it stays (Underclock Off, power target, governor...);
     *  - it inherits a shared one (console, emulator, device-wide) or a QA test profile runs: a change for THIS SESSION ONLY, nothing
     *    written; [saveSessionPerfForGame] keeps it as the game's own when the player asks (never for a QA test profile).
     * No recognised game: the device-wide profile, as each control always did - and the feedback says "device-wide".
     */
    @Synchronized
    fun perfAction(context: Context, c: PerfControl): PerfChange {
        val g = game
        val store = TuneStore(context)
        val change = if (currentKey == null || g == null) {
            val before = store.global()
            when (c) {
                PerfControl.TIER -> cycleTier(context)
                PerfControl.AUTO_TDP -> cycleAutoTdp(context)
                PerfControl.UNDERCLOCK -> cycleUnderclock(context)
                PerfControl.POWER_CYCLE -> cycleTile(context)
            }
            val after = store.global()
            perfUndo = PerfUndo.Device(session, before)
            PerfChange(PerfScope.DEVICE_WIDE, "the device-wide profile", c, perfState(c, after), after.autoTdp, after.autoMode)
        } else {
            val kind = _status.value.sourceKind
            val src = currentSourceKey
            if (testProfile == null && sessionPatch == null && (kind == TuneSource.GAME || kind == TuneSource.APP) && src != null) {
                val saved = store.forKey(src) ?: current
                val next = perfStep(c, saved)
                perfUndo = PerfUndo.Saved(session, src, store.forKey(src))
                store.setForKey(src, next)
                reapplyGame(context)
                PerfChange(PerfScope.SAVED_PROFILE, "${g.name}'s profile", c, perfState(c, next), next.autoTdp, next.autoMode)
            } else {
                val shared = sharedName(kind)
                val next = perfStep(c, current)
                perfUndo = PerfUndo.Session(session, sessionPatch)
                sessionPatch = (sessionPatch ?: PerfPatch()).plus(current, next)
                reapplyGame(context)
                PerfChange(PerfScope.SESSION_ONLY, shared, c, perfState(c, current), current.autoTdp, current.autoMode)
            }
        }
        lastChange = session to change
        return change
    }

    /** (781) The R1 AutoTDP tile: [perfAction] for AutoTDP. */
    fun cycleAutoTdpActive(context: Context): PerfChange = perfAction(context, PerfControl.AUTO_TDP)

    /** Puts back what the last [perfAction] changed - only in the same session (and so the same game). False: nothing to undo. */
    @Synchronized
    fun undoPerf(context: Context): Boolean {
        val u = perfUndo ?: return false
        if (u.session != session) { perfUndo = null; return false }
        val store = TuneStore(context)
        when (u) {
            is PerfUndo.Device -> { store.setGlobal(u.before); if (currentKey == null) applyGlobal(context) else reapplyGame(context) }
            is PerfUndo.Saved -> { store.setForKey(u.key, u.before); reapplyGame(context) }
            is PerfUndo.Session -> { sessionPatch = u.before; reapplyGame(context) }
            is PerfUndo.SavedFromSession -> { store.setForKey(u.key, u.before); sessionPatch = u.patch; reapplyGame(context) }
        }
        perfUndo = null
        lastChange = null
        return true
    }

    /**
     * Keeps this session's changes as the game's OWN profile (a copy of what it runs now - the inherited profile plus the session's
     * changes), on the player's request. Never for a QA test profile. Returns the change, or null when there is nothing to save.
     */
    @Synchronized
    fun saveSessionPerfForGame(context: Context): PerfChange? {
        val g = game ?: return null
        val patch = sessionPatch ?: return null
        if (testProfile != null) return null
        val store = TuneStore(context)
        perfUndo = PerfUndo.SavedFromSession(session, g.key, store.forKey(g.key), patch)
        store.setForKey(g.key, savedFromSession(current, currentSourceKey))
        sessionPatch = null
        reapplyGame(context)
        return PerfChange(PerfScope.SAVED_PROFILE, "${g.name}'s profile", PerfControl.POWER_CYCLE, "This session's settings", current.autoTdp, current.autoMode)
            .also { lastChange = session to it }
    }

    /**
     * A game is starting: its own profile, its console's, or the device-wide one. Blocking.
     * [platform] / [consoleName]: ROM games only (console profiles).
     */
    @Synchronized
    fun onGameLaunch(context: Context, key: String, name: String, packageName: String?, platform: String? = null, consoleName: String? = null) {
        if (!supported) return
        val store = TuneStore(context)
        val g = RunningGame(key, name, packageName, platform, consoleName)
        game = g
        session++
        sessionPatch = null // (781 / 782: a session-only change ends with its session)
        heatReset()
        val (profile, sourceKey, label) = resolve(store, g)
        // (Update 429: from what the game learned plus a margin — the saved level is where the last session ENDED, often a
        // menu or a quiet scene; starting there made the first heavy scene stutter. The controller lowers it in ~12 s if unneeded.)
        level = if (profile.autoTdp) AutoTdpController.startLevel(if (testProfile != null) null else store.learnedLevel(key)) else 1f
        // (Update 237, #85: AutoTDP's underclock starts from what this game learned (read in apply → ucBegin).)
        ucStep = -1
        currentSourceKey = sourceKey
        apply(context, profile, key = key, source = label)
        // Screen rate, button layout, charge limit: a game's own or its console's profile changes those.
        if (sourceKey != null) GameExtras.apply(context, profile)
        if (store.measure && testProfile == null) measureStart(context, key, profile)
    }

    // ---- 682bd (owner 25 Nov 21:24, Recent Apps: OPTION A) - a library game back in front without a Voltcap launch ----

    /**
     * Android games in the library whose stableKey IS their package (package -> name; set by the view model). Only these can
     * be recognised from the app in front: the package names exactly one game. Games run by an emulator or GameNative are
     * never recognised this way - the emulator's package says nothing about which game it has open - so they keep the
     * device-wide profile until started from Voltcap again (and the notification says "Device-wide").
     */
    @Volatile var libraryApps: Map<String, String> = emptyMap()

    /**
     * Voltcap left the front. If no Voltcap launch follows (nothing in charge after 1.5 s / 4 s) and the app now in front is
     * one of [libraryApps] (Recents, a notification, another launcher), its own profile is applied - exactly as a launch
     * from Voltcap would. Nothing without usage access, nothing for an unknown app.
     */
    fun onVoltcapLeft(context: Context) {
        if (libraryApps.isEmpty()) return
        val app = context.applicationContext
        Thread {
            runCatching {
                for (wait in listOf(1_500L, 2_500L)) {
                    Thread.sleep(wait)
                    if (currentKey != null) return@Thread
                    val fg = foregroundPackage(app) ?: continue
                    if (onForeground(app, fg)) return@Thread
                }
            }
        }.start()
    }

    /**
     * [pkg] is in front: if it is a recognised library game ([libraryApps]) and not the one already in charge, its profile is
     * applied (another game's profile ends first). Returns true when it did. Blocking.
     */
    @Synchronized
    fun onForeground(context: Context, pkg: String): Boolean {
        if (!supported) return false
        val name = libraryApps[pkg] ?: return false // never a guess: only a package that names one library game
        if (currentKey == pkg) return false
        // The package already running for the game in charge (its emulator, or the app itself): nothing new is in front.
        if (currentKey != null && game?.packageName == pkg) return false
        if (currentKey != null) onGameEnded(context)
        onGameLaunch(context, pkg, name, pkg)
        android.util.Log.i("VoltcapTdp", "foreground $pkg: its profile applied (${_status.value.sourceKind})")
        return true
    }

    /** The package of the activity in front (usage events), or null: no usage access, Voltcap itself, or not known. */
    @Suppress("DEPRECATION")
    fun foregroundPackage(context: Context): String? {
        if (!com.shelf.launcher.data.Permissions.usageAccess(context)) return null
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
            val now = System.currentTimeMillis()
            val events = usm.queryEvents(now - 10 * 60_000L, now)
            val ev = android.app.usage.UsageEvents.Event()
            val open = LinkedHashMap<String, String>() // pkg/class -> pkg, in resume order
            while (events.hasNextEvent()) {
                events.getNextEvent(ev)
                val pkg = ev.packageName ?: continue
                if (pkg == "com.android.systemui") continue
                val id = pkg + "/" + (ev.className ?: "")
                when (ev.eventType) {
                    android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND -> { open.remove(id); open[id] = pkg }
                    android.app.usage.UsageEvents.Event.MOVE_TO_BACKGROUND, 23, 24 -> open.remove(id)
                }
            }
            open.values.lastOrNull()?.takeIf { it != context.packageName }
        }.getOrNull()
    }

    /** Back in Voltcap: the game's profile ends; the device-wide one (or stock) returns. Blocking. */
    @Synchronized
    fun onGameEnded(context: Context) {
        // Voltcap was closed while the game ran: no session here, but the buttons / screen rate it set still
        // have to go back.
        val key = currentKey ?: run { GameExtras.restore(context); return }
        // (Update 431: a QA test profile learns nothing — your saved levels stay as they were.)
        // (781: a session-only R1 change learns nothing either - nothing of it is kept unless the player saved it.)
        val testing = testProfile != null || sessionPatch != null
        if (current.autoTdp && !testing) TuneStore(context).setLearnedLevel(key, level)
        // (Update 237, #85: and the underclock step AutoTDP ended on, under "uc:<key>" in the same map.)
        if (ucStep >= 0 && !testing) TuneStore(context).setLearnedLevel("uc:$key", ucStep.toFloat())
        ucStep = -1
        measureEnd(context)
        currentKey = null
        currentSourceKey = null
        game = null
        session++
        sessionPatch = null
        heatReset()
        level = 1f
        GameExtras.restore(context)
        val t = testProfile
        apply(context, t ?: TuneStore(context).global(), key = null, source = if (t != null) "QA test" else "Device")
    }

    /**
     * A profile was edited (tuner page, a game's settings, a tile, the notification): apply it at once if it
     * concerns what's running. [key] null = the device-wide profile. Mid-game the game's profile is worked
     * out again, so adding / removing a game's or console's profile takes effect too (it used to wait until
     * the game ended).
     */
    fun profileChanged(context: Context, key: String?) {
        Thread {
            runCatching {
                synchronized(this) {
                    val g = game
                    if (currentKey == null || g == null) {
                        if (key == null) applyGlobal(context)
                        return@synchronized
                    }
                    val relevant = key == null || key == g.key || key == "pkg:${g.packageName}" || key == "plat:${g.platform}"
                    if (!relevant) return@synchronized
                    val store = TuneStore(context)
                    val (profile, sourceKey, label) = resolve(store, g)
                    if (profile.autoTdp && !current.autoTdp) level = AutoTdpController.startLevel(store.learnedLevel(g.key))
                    if (!profile.autoTdp) level = 1f
                    currentSourceKey = sourceKey
                    apply(context, profile, g.key, label)
                    if (sourceKey != null) GameExtras.apply(context, profile)
                    measureProfile(context, profile)
                }
            }
        }.start()
    }

    private fun apply(context: Context, p: TuneProfile, key: String?, source: String) {
        if (!supported) return
        appCtx = context.applicationContext
        captureStock(context)
        current = p
        currentKey = key
        val store = TuneStore(context)
        ledStatus = store.ledStatus
        heatGuardOn = store.heatGuard
        // (682bd: never above 5 °C under the handheld's own first trip, where it is known.)
        heatGuardC = HeatGuard.validLimit(store.heatGuardC, if (heatGuardOn) TuneHardware.vendorTripC() else null)
        heatPreset = store.heatGuardPreset
        measuring = key != null && store.measure && testProfile == null
        // Heat guard switched off, or no game: its extra steps end with it.
        if (!heatGuardOn || key == null) heatReset()
        // (Update 237, #85: AutoTDP's own underclock, when the profile leaves it to AutoTDP.)
        ucBegin(store, p, key)
        val t = compute(p, level)
        // Update 201: the count of the handheld's resets starts again with each profile.
        resets = 0
        lastResetAt = 0L
        write(t)
        // (682bd: whose profile it is, for the notification and the screens - a game back in front without a Voltcap launch
        // runs the device-wide one, and now says so.)
        val kind = when { testProfile != null -> TuneSource.QA_TEST; key == null -> TuneSource.DEVICE; else -> TuneSource.of(currentSourceKey, key) }
        _status.value = _status.value.copy(supported = true, source = source, sourceKind = kind, profile = p, level = level, heatStep = heatStep, heatCut = heatCutNow(), resets = 0, autoUnderclock = liveUcLabel(), vendorThrottle = false,
            sessionOnly = key != null && sessionPatch != null)
        // Any active profile needs the loop: the vendor's daemon lifts caps within seconds, also
        // outside games (the device-wide tier used to be written once and then quietly undone).
        // During a game the heat guard and the measurements need it too.
        val gameLoop = key != null && (heatGuardOn || measuring)
        if (p.needsLoop || p.active || ledStatus != LedStatus.OFF || gameLoop) TuneService.ensure(context) else TuneService.stop(context)
        // Fan: vendor modes are set once here; Voltcap's own curve / hold-temp runs in the service.
        applyFanMode(p)
    }

    // ---- AutoTDP (called by the service) ----

    fun autoTdpLevel(): Float = level

    @Synchronized
    fun setLevel(newLevel: Float) {
        val l = newLevel.coerceIn(AutoTdpController.MIN_LEVEL, 1f)
        if (kotlin.math.abs(l - level) < 0.015f) return
        // (Update 237, #85: when a ceiling — your own underclock, or the one AutoTDP stepped to — already holds every
        // clock, a higher level changes nothing: it isn't raised, so AutoTDP doesn't wind up to 100 % against a manual
        // underclock (it respects it as the upper bound) and can come down at once when the game gets easier. A miss
        // then shows up as "no room" for autoUnderclockTick, which lifts its own ceiling instead.)
        if (l > level && !sleeping && compute(current, level) == compute(current, 1f)) return
        level = l
        if (!sleeping) write(compute(current, level))
        _status.value = _status.value.copy(level = level)
    }

    fun currentProfile(): TuneProfile = current

    // ---- AutoTDP's own underclock (Update 237, #85) ----

    /**
     * (Update 237, #85: with AutoTDP on and the underclock "With power", the underclock is AutoTDP's to move: [ucStep]
     * indexes [UC_LADDER] (0 = Off), within 0 .. the style's [AutoTdpMode.ucDeepest], starting at the style's own preset
     * (or what this game learned last time). -1 = not adaptive: the profile's own underclock, unchanged — a manual pick
     * (Off, Light…Custom) is never moved by AutoTDP and stays the upper bound for its level.)
     */
    @Volatile private var ucStep = -1
    @Volatile private var ucMode: AutoTdpMode? = null
    private val ucCtl = AutoUnderclock()
    private val UC_LADDER = listOf(Underclock.OFF, Underclock.LIGHT, Underclock.MEDIUM, Underclock.HEAVY)

    private fun adaptiveUc(p: TuneProfile): Boolean = autoTdpMovesUnderclock(p)
    /** (682bd) AutoTDP moves the underclock only when it is "With power": a chosen Off (or Light…Custom) stays as chosen. */
    internal fun autoTdpMovesUnderclock(p: TuneProfile): Boolean = p.autoTdp && p.underclock == Underclock.AUTO
    private fun ucRange(p: TuneProfile): IntRange = 0..UC_LADDER.indexOf(p.autoMode.ucDeepest).coerceAtLeast(0)
    private fun ucDefault(p: TuneProfile): Int = UC_LADDER.indexOf(p.effectiveUnderclock).coerceIn(ucRange(p))

    /** [p] with the preset AutoTDP has stepped to in place of "With power"; [p] itself otherwise. */
    private fun liveUc(p: TuneProfile, step: Int): TuneProfile =
        if (adaptiveUc(p) && step >= 0) p.copy(underclock = UC_LADDER[step.coerceIn(ucRange(p))]) else p

    private fun liveUcLabel(): Underclock? = if (ucStep >= 0 && adaptiveUc(current)) UC_LADDER[ucStep.coerceIn(ucRange(current))] else null

    /** Sets [ucStep] up for a newly applied profile: kept while AutoTDP's style stays, else its start (or the learned one). */
    private fun ucBegin(store: TuneStore, p: TuneProfile, key: String?) {
        if (!adaptiveUc(p)) { ucStep = -1; ucMode = null; return }
        if (ucStep >= 0 && ucMode == p.autoMode) { ucStep = ucStep.coerceIn(ucRange(p)); return }
        val learned = key?.takeIf { testProfile == null }?.let { store.learnedLevel("uc:$it") }?.toInt()
        ucStep = (learned ?: ucDefault(p)).coerceIn(ucRange(p))
        ucMode = p.autoMode
        ucCtl.reset()
    }

    /**
     * (Update 237, #85: called by the service after each AutoTDP tick. Steps AutoTDP's own underclock one preset
     * shallower when frames are missed (or the load is saturated) and the level has no room left, one deeper when the
     * target has held at low load and the deeper preset would really lower a clock; see [AutoUnderclock] for the
     * dwell times and hysteresis. Uses only what the sampler reads: frame rate, CPU / GPU busy %, power.)
     */
    @Synchronized
    fun autoUnderclockTick(fps: Float?, target: Int?, cpuPct: Int?, gpuPct: Int?, overPower: Boolean, dtMs: Long) {
        val p = current
        if (!adaptiveUc(p) || ucStep < 0 || sleeping) return
        val now = compute(p, level)
        val levelHasRoom = compute(p, 1f) != now
        val range = ucRange(p)
        val deeperLowers = ucStep < range.last && computeAt(p, level, ucStep + 1) != now
        // (Update 429: "over" comes from the controller's smoothed battery-only reading, not a raw one that counted the charger.)
        val next = ucCtl.tick(ucStep, range, fps, target, cpuPct, gpuPct, overPower, levelHasRoom, deeperLowers, dtMs)
        if (next != ucStep) {
            ucStep = next
            write(compute(p, level))
            _status.value = _status.value.copy(autoUnderclock = liveUcLabel())
        }
    }

    fun updateLive(fps: Float?, target: Int?, powerW: Float?, tempC: Float?, fan: Int?, tdp: TdpState? = null, fpsVerified: Boolean = true,
        budgetOver: Boolean = false) {
        _status.value = _status.value.copy(fps = fps, targetFps = target, powerW = powerW, tempC = tempC, fanPercent = fan, tdpState = tdp, fpsVerified = fpsVerified,
            budgetOver = budgetOver)
    }

    /** Update 201: when the handheld last put its own clocks back over the limits (elapsedRealtime), 0 = not yet. */
    @Volatile private var lastResetAt = 0L
    @Volatile private var resets = 0

    /**
     * Update 201: the handheld is putting its clocks back over the limits right now (seen within the last 30 s).
     * AYN's root service ("pservice", read from its binary and seen in its log as "cpu_init boot_completed
     * cpugpumode=N" every 10.05 s on both the Odin 2 Portal and the Thor) writes, every 10 s while the screen is on:
     * full scaling_max_freq on all three clusters, its performance-mode floors in scaling_min_freq
     * (Performance: 1.23 / 2.05 / 2.48 GHz), GPU max_pwrlevel 0 and min_pwrlevel 2. The caps that msm_performance and
     * GPU devfreq hold survive that (they are separate limits the kernel takes the lowest of), but the floors and the
     * GPU's min level don't: with them back, the cores sit pinned at the cap and the GPU can't go below 550 MHz. While
     * this is true, [TuneService] looks every second ([quickCheck]) instead of every 4 s.
     */
    /** Update 201: a clock limit (not just a fan mode or Stock) is what's written right now. */
    val limitOn: Boolean get() = lastTarget?.limit == true && !sleeping

    fun vendorFighting(nowMs: Long = android.os.SystemClock.elapsedRealtime()): Boolean =
        lastResetAt > 0L && nowMs - lastResetAt < 30_000L && lastTarget?.limit == true && !sleeping

    /**
     * Update 201: one cheap root call (the fastest cluster's floor and top speed, and the GPU's min level): when the
     * handheld has just put its own values back, the full [reassert] runs at once.
     */
    fun quickCheck() {
        val t = lastTarget ?: return
        if (sleeping || !t.limit) return
        val c = TuneHardware.clusters().lastOrNull() ?: return
        val g = TuneHardware.gpu()
        val paths = listOfNotNull("${c.policy}/scaling_min_freq", "${c.policy}/scaling_max_freq", g?.let { "${it.root}/min_pwrlevel" })
        val v = TuneHardware.readMany(paths)
        val min = v.getOrNull(0)?.toIntOrNull()
        val max = v.getOrNull(1)?.toIntOrNull()
        val gpuMin = v.getOrNull(2)?.toIntOrNull()
        val undone = (min != null && t.min[c.policy]?.let { min > it } == true) ||
            (max != null && t.max[c.policy]?.let { max != it } == true) ||
            (gpuMin != null && t.gpuMin != null && gpuMin < t.gpuMin)
        if (undone) reassert()
    }

    /** The vendor's game daemon resets caps mid-game: read back and write again if it did. */
    @Synchronized
    fun reassert() {
        val t = lastTarget ?: return
        if (sleeping || !t.limit) return
        // Update 201: every value in a few root calls ([TuneHardware.readMany]) instead of one call per file (it was
        // 3 per cluster + 2 for the GPU + one per boost switch, every 4 s).
        val clusters = TuneHardware.clusters()
        val g = TuneHardware.gpu()
        val o = TuneHardware.overrides()
        val paths = ArrayList<String>()
        clusters.forEach { c -> paths += "${c.policy}/scaling_max_freq"; paths += "${c.policy}/scaling_min_freq"; paths += "${c.policy}/scaling_governor" }
        g?.let { paths += "${it.root}/max_pwrlevel"; paths += "${it.root}/min_pwrlevel" }
        o?.msmMax?.let { paths += it }
        o?.boosts?.keys?.forEach { paths += it }
        val read = TuneHardware.readMany(paths)
        val v = HashMap<String, String?>().apply { paths.forEachIndexed { i, p -> put(p, read.getOrNull(i)) } }
        // (682bd: a max read back LOWER than Voltcap's is the handheld's own thermal limit holding the core - shown, never
        // fought: writing again would not lift it, and it must not be lifted.)
        val vendorLow = clusters.any { c -> val m = v["${c.policy}/scaling_max_freq"]?.toIntOrNull(); val want = t.max[c.policy]; m != null && want != null && m < want }
        if (vendorLow != _status.value.vendorThrottle) _status.value = _status.value.copy(vendorThrottle = vendorLow)
        val drifted = clusters.any { c ->
            val max = v["${c.policy}/scaling_max_freq"]?.toIntOrNull()
            val min = v["${c.policy}/scaling_min_freq"]?.toIntOrNull()
            val gov = v["${c.policy}/scaling_governor"]
            t.max[c.policy]?.let { max != null && max > it } == true ||
                // Update 200: AYN's root service writes its performance-mode floors (scaling_min_freq, GPU min_pwrlevel)
                // again every 10 s (seen on both the Thor and the Odin 2 Portal): those count as drift too.
                t.min[c.policy]?.let { want -> (min ?: want) > want } == true ||
                t.gov[c.policy]?.let { gov != null && it != gov } == true
        } || g?.let {
            val maxLv = v["${it.root}/max_pwrlevel"]?.toIntOrNull()
            val minLv = v["${it.root}/min_pwrlevel"]?.toIntOrNull()
            // A min level below the target's = a faster GPU floor (AYN's performance mode puts level 2 back).
            (t.gpuMax != null && maxLv != null && maxLv != t.gpuMax) || (t.gpuMin != null && minLv != null && minLv < t.gpuMin)
        } == true ||
            o?.let {
                // The perf HAL raised its own limit again, or switched a boost back on.
                (it.msmMax != null && !msmHolds(v[it.msmMax], msmList(t.max))) ||
                    it.boosts.keys.any { k -> v[k].let { b -> b != null && b != "0" } }
            } == true
        if (drifted) {
            lastResetAt = android.os.SystemClock.elapsedRealtime()
            resets++
            write(t)
            _status.value = _status.value.copy(resets = resets)
        }
    }

    // ---- screen off / on ----

    private fun onScreen(context: Context, on: Boolean) {
        // Screen-off time isn't play: the measurements leave it out.
        run?.let { r ->
            val now = android.os.SystemClock.elapsedRealtime()
            if (!on && r.pausedAt == 0L) r.pausedAt = now
            if (on && r.pausedAt > 0L) { r.pausedMs += now - r.pausedAt; r.pausedAt = 0L }
        }
        if (!supported || !TuneStore(context).sleepProfile) { if (on && sleeping) synchronized(this) { if (sleeping) wake() }; return }
        synchronized(this) {
            if (!on && !sleeping) {
                sleeping = true
                write(compute(TuneProfile(tier = PowerTier.SAVER, powerTarget = 50, governor = GovernorChoice.POWERSAVE), 1f), remember = false)
                _status.value = _status.value.copy(sleeping = true)
            } else if (on) wake()
        }
    }

    private fun wake() {
        sleeping = false
        write(compute(current, level))
        _status.value = _status.value.copy(sleeping = false)
    }

    // ---- the maths: profile → targets ----

    fun compute(profile: TuneProfile, lvl: Float): Target = computeAt(profile, lvl, ucStep)

    private fun computeAt(profile: TuneProfile, lvl: Float, step: Int): Target {
        // (Update 237, #85: with AutoTDP on and the underclock "With power", the preset AutoTDP has stepped to.)
        val adaptive = adaptiveUc(profile) && step >= 0
        val p = liveUc(profile, step)
        val s = stock
        val clusters = TuneHardware.clusters()
        val max = HashMap<String, Int>()
        val min = HashMap<String, Int>()
        val gov = HashMap<String, String>()
        val scale = (p.powerTarget.coerceIn(30, 100) / 100f) * lvl
        val limit = (p.active && (p.tier != PowerTier.OFF || p.powerTarget < 100 || p.autoTdp || p.primeBoost < 100 || p.underclocked)) ||
            heatCutNow() > 0
        clusters.forEachIndexed { i, c ->
            val base = when (p.tier) {
                // Update 201: before this update AYN handhelds showed one cluster named "CPU" (really the little cores, see
                // TuneHardware.clusters): a cap saved under that name goes on to the little cluster.
                PowerTier.CUSTOM -> p.clusterCaps[c.name] ?: p.clusterCaps["CPU"].takeIf { i == 0 && clusters.size > 1 } ?: 100
                else -> p.tier.cpu
            }
            var pct = base * scale
            if (i == clusters.lastIndex && clusters.size > 1) pct = minOf(pct, p.primeBoost.toFloat())
            val stockMax = s?.max?.get(c.policy) ?: c.maxKhz
            var khz = if (pct >= 99.5f) stockMax else TuneHardware.snap(c, (c.maxKhz * pct / 100f).toInt())
            // Underclock: a hard ceiling on top of whatever the tier / AutoTDP chose; the heat guard's
            // extra steps on top of that while the chip runs hot.
            underclockKhz(p, c, i, clusters.size)?.let { uc ->
                // (Update 237, #85: AutoTDP's own underclock never goes below the profile's CPU floor.)
                val bounded = if (adaptive && p.cpuFloor > 0) maxOf(uc, TuneHardware.snap(c, (c.maxKhz * p.cpuFloor / 100f).toInt())) else uc
                khz = minOf(khz, bounded)
            }
            // (682bd: the heat guard takes a few % off whatever cap is in force - the little cores half as much - instead of a
            // whole preset over it; temporary, the profile is not changed.)
            heatCutNow().takeIf { it > 0 }?.let { cut ->
                val share = if (i == 0 && clusters.size > 1) cut / 2f else cut.toFloat()
                khz = maxOf(c.minKhz, TuneHardware.snap(c, (khz * (100f - share) / 100f).toInt()))
            }
            max[c.policy] = khz
            // Update 200: with a limit the floor is the chip's own lowest speed, not the "stock" one. On AYN handhelds the
            // stock floor is the handheld's performance mode (system setting performance_mode, applied by AYN's root
            // service): on Performance it holds Little / Big / Prime at >= 1.23 / 2.05 / 2.48 GHz even in the menu, so
            // an underclock kept as floor what it was meant to lower, and the cores sat pinned at the cap.
            val floorKhz = if (p.cpuFloor > 0) TuneHardware.snap(c, (c.maxKhz * p.cpuFloor / 100f).toInt())
                else if (limit) c.minKhz else (s?.min?.get(c.policy) ?: c.minKhz)
            min[c.policy] = minOf(floorKhz, khz)
            var choice = if (p.tier == PowerTier.CUSTOM || p.tier == PowerTier.OFF) p.governor else p.tier.governor
            // AutoTDP sets the ceiling; "performance" would pin every core at it even on easy frames.
            if (p.autoTdp && choice == GovernorChoice.PERFORMANCE) choice = GovernorChoice.BALANCED
            (TuneHardware.governorFor(c, choice) ?: s?.gov?.get(c.policy))?.let { gov[c.policy] = it }
        }
        val g = TuneHardware.gpu()
        var gpuMax: Int? = null
        var gpuMin: Int? = null
        if (g != null) {
            val base = if (p.tier == PowerTier.CUSTOM) p.gpuCap else p.tier.gpu
            val pct = base * (if (p.cpuOnly) lvl else scale)
            val tierMax = if (pct >= 99.5f) (s?.gpuMax ?: 0) else TuneHardware.gpuLevelFor(g, pct.toInt())
            // Higher level = slower: the underclock wins when it's the slower of the two.
            // (Update 237, #85: AutoTDP's own GPU underclock never goes below the profile's GPU floor; lower level = faster.)
            val ownUc = underclockGpuLevel(p, g)?.let { if (adaptive && p.gpuFloor > 0) minOf(it, TuneHardware.gpuLevelFor(g, p.gpuFloor)) else it }
            val capLevel = if (ownUc != null) maxOf(tierMax, ownUc) else tierMax
            // (682bd: the heat guard's cut on the GPU too: the level at or under the current one's speed less the cut.)
            val cut = heatCutNow()
            val maxLevel = if (cut > 0) heatGpuLevel(g, capLevel, cut) else capLevel
            gpuMax = maxLevel
            // Update 200: same for the GPU — AYN's performance mode sets min_pwrlevel 2 (550 MHz) as its floor; with a limit
            // the floor is the slowest level, and never faster than the cap (a min level below the max level is invalid).
            gpuMin = if (p.gpuFloor > 0) maxOf(TuneHardware.gpuLevelFor(g, p.gpuFloor), maxLevel)
                else if (limit) g.slowest else maxOf(s?.gpuMin ?: g.slowest, maxLevel)
        }
        return Target(max, min, gov, gpuMax, gpuMin, limit)
    }

    // ---- heat guard ----

    /** (682bd) The heat guard: smoothing, steps and hysteresis in [HeatGuard] (pure, tested with synthetic traces). */
    private val guard = HeatGuard()
    @Volatile private var heatStep = 0
    @Volatile private var heatGuardOn = false
    @Volatile private var heatGuardC = 85
    @Volatile private var heatPreset = HeatGuardPreset.BALANCED

    private fun heatReset() {
        guard.reset(); heatStep = 0; heatMissingMs = 0L
        if (_status.value.heatBlind) _status.value = _status.value.copy(heatBlind = false)
    }
    /** (779) How long the heat guard has gone without a reading during this game, ms. */
    @Volatile private var heatMissingMs = 0L

    private fun heatCutNow(): Int = if (heatStep > 0) guard.cutPercent(heatPreset) else 0

    /** The GPU level (higher = slower) whose speed is at or under [level]'s less [cut] %. */
    internal fun heatGpuLevel(g: TuneHardware.Gpu, level: Int, cut: Int): Int {
        val mhz = g.levelMhz.getOrNull(level) ?: return level
        val want = mhz * (100 - cut) / 100
        val i = g.levelMhz.indexOfFirst { it <= want }
        return maxOf(level, if (i < 0) g.slowest else i)
    }

    /**
     * Called by the service with each temperature reading while a game runs ([HeatGuard.tick]: smoothed, a sustained run
     * over the limit steps the caps down a few %, a sustained run under limit - hysteresis gives it back). Steps only while
     * a game runs; reset when it ends.
     */
    @Synchronized
    fun heatTick(tempC: Float?, dtMs: Long) {
        if (!heatGuardOn || currentKey == null || sleeping) return
        // (779: no reading - the guard cannot act; it says so after a while instead of "not restricting", and keeps any step.)
        if (tempC == null) {
            heatMissingMs += dtMs.coerceAtLeast(0L)
            val blind = TuneFailSafe.heatBlind(heatMissingMs)
            if (blind != _status.value.heatBlind) _status.value = _status.value.copy(heatBlind = blind)
            return
        }
        heatMissingMs = 0L
        val changed = guard.tick(tempC, dtMs, heatGuardC, heatPreset)
        heatStep = guard.step
        if (changed) write(compute(current, level))
        _status.value = _status.value.copy(heatStep = heatStep, heatCut = heatCutNow(), heatC = guard.smoothedC, heatBlind = false)
    }

    /** (779) The service's fan fail-safe state, for the tuner page. */
    fun setFanFailSafe(on: Boolean) { if (_status.value.fanFailSafe != on) _status.value = _status.value.copy(fanFailSafe = on) }

    // ---- measurements (what each profile costs, per game) ----

    private class MeasureRun(
        val key: String, var label: String, val startedAt: Long, val startPct: Int?, var onBattery: Boolean,
        /** Screen-off time (not play), and when the screen went off. */
        var pausedMs: Long = 0L, var pausedAt: Long = 0L,
        var wattSum: Double = 0.0, var wattN: Int = 0, var tempSum: Double = 0.0, var tempN: Int = 0,
        var fpsSum: Double = 0.0, var fpsN: Int = 0
    )
    @Volatile private var run: MeasureRun? = null
    @Volatile private var measuring = false

    private fun batteryNow(context: Context): Pair<Int?, Boolean> = runCatching {
        val b = context.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val l = b?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val sc = b?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100) ?: 100
        val plugged = (b?.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        (if (l >= 0 && sc > 0) l * 100 / sc else null) to plugged
    }.getOrDefault(null to true)

    private fun measureStart(context: Context, key: String, p: TuneProfile) {
        val (pct, plugged) = batteryNow(context)
        run = MeasureRun(key, p.powerLabel(), android.os.SystemClock.elapsedRealtime(), pct, !plugged)
    }

    /** The profile changed mid-game: what was measured so far goes to the old profile, the rest to the new one. */
    private fun measureProfile(context: Context, p: TuneProfile) {
        val r = run ?: return
        if (r.label == p.powerLabel()) return
        measureEnd(context)
        measureStart(context, r.key, p)
    }

    /** Adds a reading from the service (watts only on battery: a charger makes the current meaningless). */
    fun measureSample(fps: Float?, powerW: Float?, tempC: Float?, onBattery: Boolean) {
        val r = run ?: return
        if (!onBattery) r.onBattery = false
        if (powerW != null && onBattery && powerW in 0.3f..60f) { r.wattSum += powerW; r.wattN++ }
        if (tempC != null) { r.tempSum += tempC; r.tempN++ }
        if (fps != null && fps > 1f) { r.fpsSum += fps; r.fpsN++ }
    }

    private fun measureEnd(context: Context) {
        val r = run ?: return
        run = null
        val now = android.os.SystemClock.elapsedRealtime()
        val paused = r.pausedMs + if (r.pausedAt > 0L) now - r.pausedAt else 0L
        val minutes = (now - r.startedAt - paused).coerceAtLeast(0L) / 60_000f
        if (minutes < 3f) return // backing straight out says nothing about a profile
        val (pct, plugged) = batteryNow(context)
        // Battery used with the screen off can't be told apart: a session that was mostly screen-off doesn't count it.
        val mostlyAwake = paused <= (now - r.startedAt) / 5
        val drained = if (mostlyAwake && r.onBattery && !plugged && r.startPct != null && pct != null && r.startPct >= pct) (r.startPct - pct).toFloat() else null
        TuneStore(context).addStat(r.key, r.label) { s ->
            s.copy(
                sessions = s.sessions + 1,
                minutes = s.minutes + minutes,
                drainPct = s.drainPct + (drained ?: 0f),
                drainMinutes = s.drainMinutes + (if (drained != null) minutes else 0f),
                wattSum = s.wattSum + r.wattSum, wattN = s.wattN + r.wattN,
                tempSum = s.tempSum + r.tempSum, tempN = s.tempN + r.tempN,
                fpsSum = s.fpsSum + r.fpsSum, fpsN = s.fpsN + r.fpsN,
                lastAt = System.currentTimeMillis()
            )
        }
    }

    /** Whether the service should read the battery current and temperature for the measurements / heat guard. */
    val wantsReadings: Boolean get() = currentKey != null && (measuring || heatGuardOn)
    val heatGuardActive: Boolean get() = currentKey != null && heatGuardOn

    // ---- underclock (ClusterTune / PULSE style ceilings) ----

    /** The underclock's top speed for cluster [index] of [count] (slowest first), kHz; null = no ceiling. */
    fun underclockKhz(p: TuneProfile, c: TuneHardware.Cluster, index: Int, count: Int): Int? {
        if (!p.underclocked) return null
        if (p.effectiveUnderclock == Underclock.CUSTOM) {
            // Update 201: a speed saved under the old single "CPU" cluster (the little cores, see TuneHardware.clusters).
            val want = p.underclockKhz[c.name] ?: p.underclockKhz["CPU"].takeIf { index == 0 && count > 1 } ?: return null
            return if (want >= c.maxKhz) null else TuneHardware.snap(c, want)
        }
        val u = p.effectiveUnderclock
        val pct = when {
            count <= 1 -> u.big
            index == 0 -> u.little
            index == count - 1 && count >= 3 -> u.prime
            else -> u.big
        }
        // (Update 237, #86: resolved against this cluster's own frequency table, see TuneHardware.presetKhz.)
        return TuneHardware.presetKhz(c, pct)
    }

    /** The underclock's GPU ceiling as a power level (0 = fastest); null = no ceiling. */
    fun underclockGpuLevel(p: TuneProfile, g: TuneHardware.Gpu): Int? {
        if (!p.underclocked) return null
        if (p.effectiveUnderclock == Underclock.CUSTOM) {
            val mhz = p.underclockGpuMhz.takeIf { it > 0 } ?: return null
            if (mhz >= (g.levelMhz.firstOrNull() ?: 0)) return null
            return g.levelMhz.indexOfFirst { it <= mhz }.let { if (it < 0) g.slowest else it }
        }
        // (Update 237, #86: same rule for the GPU's level table, see TuneHardware.presetGpuLevel.)
        return TuneHardware.presetGpuLevel(g, p.effectiveUnderclock.gpu)
    }

    /** "1.8 / 2.2 / 2.4 GHz · GPU 600 MHz": the underclock's real ceilings on this chip (blocking, cached reads). */
    fun underclockSummary(p: TuneProfile): String {
        if (!p.underclocked) return "Stock speeds"
        val clusters = TuneHardware.clusters()
        val cpu = clusters.mapIndexed { i, c ->
            val khz = underclockKhz(p, c, i, clusters.size) ?: c.maxKhz
            "%.1f".format(java.util.Locale.US, khz / 1_000_000f)
        }.joinToString(" / ")
        val gpu = TuneHardware.gpu()?.let { g -> underclockGpuLevel(p, g)?.let { g.levelMhz.getOrNull(it) } }
        return (if (cpu.isNotEmpty()) "$cpu GHz" else "") + (gpu?.let { " · GPU $it MHz" } ?: "")
    }

    /** "2.4 GHz": the highest ceiling the underclock sets right now (null when it is off or the chip can't be read). Blocking. */
    fun underclockTopGhz(p: TuneProfile): String? {
        if (!p.underclocked) return null
        val clusters = TuneHardware.clusters()
        val top = clusters.mapIndexedNotNull { i, c -> underclockKhz(p, c, i, clusters.size) ?: c.maxKhz }.maxOrNull() ?: return null
        return "%.1f GHz".format(java.util.Locale.US, top / 1_000_000f)
    }

    /** Whether msm_performance's [current] list still holds every "cpu:kHz" pair of [wanted] (kernels print all CPUs). */
    private fun msmHolds(current: String?, wanted: String): Boolean {
        val have = current?.split(Regex("\\s+"))?.toSet() ?: return true
        return wanted.split(' ').filter { it.isNotBlank() }.all { it in have }
    }

    /**
     * "0:1200000 1:1200000 2:1200000 3:1800000 …" for msm_performance, from per-policy kHz.
     * Update 201: every CPU of a cluster, not just its first: msm_performance keeps one limit per CPU and the kernel
     * takes the highest floor / lowest cap of them, so a floor the perf HAL left on CPUs 1 and 2 (1.46 GHz on the Odin 2
     * Portal) kept holding the whole little cluster up when only CPU 0's was lowered.
     */
    /** (817c) Every CPU's cluster top speed, for [msmNoCap]. */
    private fun cpuTops(): Map<Int, Int> = TuneHardware.clusters().flatMap { c -> TuneHardware.cpusOf(c).map { it to c.maxKhz } }.toMap()

    /**
     * (817c) The vendor value to put back. msm_performance reads "cpu:0" when nothing caps a CPU, but a 0 written to
     * cpu_max_freq caps it at 0 kHz - the kernel raises that to the lowest step (seen on the RP Classic: 499 / 691 MHz until a
     * reboot). In a max list each "cpu:0" becomes that CPU's cluster top speed (no cap); null (nothing written) when a top
     * is unknown. Every other path and value is returned unchanged.
     */
    internal fun msmNoCap(path: String, value: String, tops: Map<Int, Int>): String? {
        if (!path.endsWith("cpu_max_freq")) return value
        val parts = value.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return parts.map { e ->
            val cpu = e.substringBefore(':').toIntOrNull(); val khz = e.substringAfter(':', "").toIntOrNull()
            if (cpu != null && khz == 0) "$cpu:${tops[cpu] ?: return null}" else e
        }.joinToString(" ")
    }

    private fun msmList(perPolicy: Map<String, Int>): String = TuneHardware.clusters().flatMap { c ->
        val khz = perPolicy[c.policy] ?: return@flatMap emptyList<String>()
        TuneHardware.cpusOf(c).map { cpu -> "$cpu:$khz" }
    }.joinToString(" ")

    private fun write(t: Target, remember: Boolean = true) {
        val writes = ArrayList<Pair<String, String>>()
        TuneHardware.clusters().forEach { c ->
            t.gov[c.policy]?.let { writes += "${c.policy}/scaling_governor" to it }
            // Max first (it may be going up), then the floor, then max again in case the floor clamped it.
            t.max[c.policy]?.let { writes += "${c.policy}/scaling_max_freq" to it.toString() }
            t.min[c.policy]?.let { writes += "${c.policy}/scaling_min_freq" to it.toString() }
            t.max[c.policy]?.let { writes += "${c.policy}/scaling_max_freq" to it.toString() }
        }
        TuneHardware.gpu()?.let { g ->
            if (t.gpuMax != null) {
                // Widen the floor first, or the kernel refuses a cap slower than it.
                writes += "${g.root}/min_pwrlevel" to g.slowest.toString()
                writes += "${g.root}/max_pwrlevel" to t.gpuMax.toString()
                writes += "${g.root}/min_pwrlevel" to (t.gpuMin ?: g.slowest).toString()
                // devfreq's own window: thermal and the perf HAL raise the GPU through it.
                if (TuneHardware.hasGpuDevfreq(g)) {
                    val s = stock
                    if (t.limit) {
                        writes += "${g.root}/devfreq/min_freq" to (TuneHardware.gpuHz(g, g.slowest) ?: 0L).toString()
                        TuneHardware.gpuHz(g, t.gpuMax)?.let { writes += "${g.root}/devfreq/max_freq" to it.toString() }
                        TuneHardware.gpuHz(g, t.gpuMin ?: g.slowest)?.let { writes += "${g.root}/devfreq/min_freq" to it.toString() }
                    } else {
                        s?.gpuMaxHz?.let { writes += "${g.root}/devfreq/max_freq" to it }
                        s?.gpuMinHz?.let { writes += "${g.root}/devfreq/min_freq" to it }
                    }
                }
            }
        }
        TuneHardware.overrides()?.let { o ->
            if (t.limit) {
                // Update 201: what the perf HAL / game service had there is kept right before Voltcap's first limit and
                // put back after the last one. (It used to put back what it read when the tuner first started, which
                // can be a stale boost: the Odin 2 Portal's game service had /proc/sys/walt/sched_boost at 1 —
                // "full throttle" — after a game, and the msm_performance floors held the little cores at 1.46 GHz.
                // Those writes never ran before update 201, see TuneHardware.writeAll, so it didn't show.)
                if (vendorSaved == null) {
                    val paths = listOfNotNull(o.msmMax, o.msmMin) + o.boosts.keys
                    val now = TuneHardware.readMany(paths)
                    vendorSaved = paths.indices.mapNotNull { i ->
                        now.getOrNull(i)?.takeIf { v -> v.matches(Regex("[0-9: ]+")) || v.matches(Regex("-?[0-9]+")) }?.let { paths[i] to it }
                    }.toMap()
                    // (Update 255: kept with the stock clocks, for a Voltcap that restarts while its limits are on.)
                    appCtx?.let { c -> runCatching {
                        c.getSharedPreferences(stockPrefs(), Context.MODE_PRIVATE).edit()
                            .putString("vendor", org.json.JSONObject().also { o -> vendorSaved?.forEach { (k, v) -> o.put(k, v) } }.toString()).apply()
                    } }
                }
                o.msmMin?.let { writes += it to msmList(t.min) }
                o.msmMax?.let { writes += it to msmList(t.max) }
                o.boosts.keys.forEach { writes += it to "0" }
            } else {
                // (817c: msm_performance shows "cpu:0" for "no cap" - written back, 0 IS a cap and the kernel raises it to the
                // lowest step: the RP Classic held at 499 / 691 MHz after Restore stock on 0.7.0. See [msmNoCap].)
                vendorSaved?.forEach { (path, value) -> msmNoCap(path, value, cpuTops())?.let { writes += path to it } }
                vendorSaved = null
            }
        }
        // (817d, D512: "limits on the chip" is recorded BEFORE they are written and cleared only after stock went back
        // completely. Recorded after a fully successful write, one refused file (a governor, a vendor list) left it unsaved:
        // killed under Eco, the restarted app read the leftover caps as stock and kept them - RP Classic, HW-40 T2.)
        if (t.limit) markDirty(true)
        val ok = TuneHardware.writeAll(writes)
        if (ok && !t.limit) markDirty(false)
        if (remember) lastTarget = t
        // Update 200: "the command ran" isn't "the caps hold". On the Thor the notification said "Underclock Medium"
        // while every core could still reach its full speed, so with a limit the top speeds are read back and a cap
        // that didn't take is said on the tuner page instead of being assumed.
        // Update 201: the GPU's cap is read back too (it was never written on AYN handhelds and nothing said so), all in
        // one or two root calls.
        val clusters = TuneHardware.clusters()
        val g = TuneHardware.gpu()
        val back = if (ok && t.limit) TuneHardware.readMany(clusters.map { "${it.policy}/scaling_max_freq" } + listOfNotNull(g?.let { "${it.root}/max_pwrlevel" }))
            else emptyList()
        val missed = if (ok && t.limit) clusters.filterIndexed { i, c ->
            t.max[c.policy]?.let { want -> back.getOrNull(i)?.toIntOrNull()?.let { it > want } } == true
        }.map { it.name } + listOfNotNull(
            "GPU".takeIf { t.gpuMax != null && back.getOrNull(clusters.size)?.toIntOrNull()?.let { it < t.gpuMax } == true }
        ) else emptyList()
        _status.value = _status.value.copy(
            note = when {
                !ok -> "The root service didn't take the new clocks."
                missed.isNotEmpty() -> "The handheld didn't keep the top speed for " + missed.joinToString() +
                    " (its own performance mode or game service sets clocks too). Voltcap writes it again within seconds."
                else -> null
            }
        )
    }

    /** Update 201: msm_performance / boost values from right before Voltcap's first limit, put back after the last one. */
    @Volatile private var vendorSaved: Map<String, String>? = null

    /**
     * Update 254 (#96 / #104): the stock clocks are kept on disk with the boot they were read in, and whether Voltcap's own
     * limits were on the chip ("dirty"). A Voltcap that starts again in the same boot while its limits are still written
     * (an app update, Android ending the process, a crash) takes the kept stock instead of reading its own caps back as
     * the device's. Before, that's what happened: on the RP Classic (whose own software never puts the clocks back) the
     * Balanced caps — 1.29 / 1.65 GHz, GPU 605 MHz — were read as "stock" after a restart and from then on Stock and even
     * Max stayed at them until the handheld was restarted.
     */
    @Volatile private var appCtx: Context? = null
    @Volatile private var dirtyWritten: Boolean? = null
    private const val STOCK_PREFS = "tuner_stock"
    /** (682bd: the QA app's simulated hardware keeps its "stock" apart - TuneSim never leaves a trace in the real record.) */
    private fun stockPrefs(): String = if (TuneSim.on) "tuner_stock_sim" else STOCK_PREFS

    /** When this boot started (wall clock, ±1 s): a different value means the handheld restarted since. */
    private fun bootStamp(): Long = (System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime()) / 1000L

    private fun sameBoot(saved: Long): Boolean = kotlin.math.abs(saved - bootStamp()) <= 60L

    private fun captureStock(context: Context) {
        if (stock != null) { settleFloors(context); return }
        val prefs = context.applicationContext.getSharedPreferences(stockPrefs(), Context.MODE_PRIVATE)
        val kept = runCatching {
            if (prefs.getBoolean("dirty", false) && sameBoot(prefs.getLong("boot", 0L)))
                prefs.getString("stock", null)?.let { stockFromJson(it) }
            else null
        }.getOrNull()
        if (kept != null && kept.max.isNotEmpty()) {
            stock = kept
            dirtyWritten = true
            // (The vendor values under Voltcap's limits too — msm_performance's caps, the boosts: read now they'd be
            // Voltcap's own Balanced caps, and Stock put those back. Seen on the RP Classic in testing.)
            vendorSaved = runCatching {
                prefs.getString("vendor", null)?.let { t -> org.json.JSONObject(t).let { o -> o.keys().asSequence().associateWith { o.getString(it) } } }
            }.getOrNull()
            return
        }
        readStock()
        runCatching {
            prefs.edit().putLong("boot", bootStamp()).putString("stock", stockToJson(stock!!)).putBoolean("dirty", false).apply()
            dirtyWritten = false
        }
    }

    /**
     * 893 (D513, RP Classic): read while the handheld's own app-launch boost held the cores up, the raised floor was kept as
     * "stock" and Stock put it back for good. With nothing of Voltcap's on the chip the floors are read again before the next
     * profile: a lower one is the real one. Only ever lower, and only the floors - never a top speed.
     */
    private fun settleFloors(context: Context) {
        val s = stock ?: return
        if (dirtyWritten != false || vendorSaved != null || lastTarget?.limit == true) return
        val low = TuneHardware.clusters().mapNotNull { c ->
            val was = s.min[c.policy] ?: return@mapNotNull null
            TuneHardware.currentMin(c)?.takeIf { it in c.minKhz until was }?.let { c.policy to it }
        }
        if (low.isEmpty()) return
        val now = s.copy(min = s.min + low); stock = now
        runCatching {
            context.applicationContext.getSharedPreferences(stockPrefs(), Context.MODE_PRIVATE).edit().putString("stock", stockToJson(now)).apply()
        }
    }

    // (Written by hand, not with Gson: the release build renames fields, and an update would read an older file wrong.)
    private fun stockToJson(s: Stock): String = org.json.JSONObject().apply {
        fun ints(m: Map<String, Int>) = org.json.JSONObject().also { o -> m.forEach { (k, v) -> o.put(k, v) } }
        put("max", ints(s.max)); put("min", ints(s.min))
        put("gov", org.json.JSONObject().also { o -> s.gov.forEach { (k, v) -> o.put(k, v) } })
        s.gpuMax?.let { put("gpuMax", it) }; s.gpuMin?.let { put("gpuMin", it) }; s.fanMode?.let { put("fanMode", it) }
        s.msmMax?.let { put("msmMax", it) }; s.msmMin?.let { put("msmMin", it) }
        s.gpuMaxHz?.let { put("gpuMaxHz", it) }; s.gpuMinHz?.let { put("gpuMinHz", it) }
    }.toString()

    private fun stockFromJson(text: String): Stock {
        val o = org.json.JSONObject(text)
        fun ints(k: String): Map<String, Int> = o.optJSONObject(k)?.let { m -> m.keys().asSequence().associateWith { m.getInt(it) } } ?: emptyMap()
        fun str(k: String): String? = if (o.has(k)) o.getString(k) else null
        fun int(k: String): Int? = if (o.has(k)) o.getInt(k) else null
        val gov = o.optJSONObject("gov")?.let { m -> m.keys().asSequence().associateWith { m.getString(it) } } ?: emptyMap()
        return Stock(ints("max"), ints("min"), gov, int("gpuMax"), int("gpuMin"), int("fanMode"), str("msmMax"), str("msmMin"), str("gpuMaxHz"), str("gpuMinHz"))
    }

    /** Whether Voltcap's own limits are on the chip now (kept for [captureStock]); written only when it changes. */
    private fun markDirty(on: Boolean) {
        if (dirtyWritten == on) return
        val c = appCtx ?: return
        runCatching {
            val e = c.getSharedPreferences(stockPrefs(), Context.MODE_PRIVATE).edit().putBoolean("dirty", on).putLong("boot", bootStamp())
            // (817d: "on" goes to disk before the limit is written - a kill right after must still find it.)
            if (on) e.commit() else e.apply()
            dirtyWritten = on
        }
    }

    private fun readStock() {
        val clusters = TuneHardware.clusters()
        val g = TuneHardware.gpu()
        val lv = g?.let { TuneHardware.gpuLevels(it) }
        val o = TuneHardware.overrides()
        stock = Stock(
            max = clusters.associate { it.policy to (TuneHardware.currentMax(it) ?: it.maxKhz) },
            min = clusters.associate { it.policy to (TuneHardware.currentMin(it) ?: it.minKhz) },
            gov = clusters.mapNotNull { c -> TuneHardware.currentGovernor(c)?.let { c.policy to it } }.toMap(),
            gpuMax = lv?.first, gpuMin = lv?.second,
            fanMode = TuneHardware.fanMode(),
            msmMax = o?.msmMax?.let { TuneHardware.read(it) }?.takeIf { it.matches(Regex("[0-9: ]+")) },
            msmMin = o?.msmMin?.let { TuneHardware.read(it) }?.takeIf { it.matches(Regex("[0-9: ]+")) },
            gpuMaxHz = g?.let { TuneHardware.read("${it.root}/devfreq/max_freq") }?.takeIf { it.matches(Regex("[0-9]+")) },
            gpuMinHz = g?.let { TuneHardware.read("${it.root}/devfreq/min_freq") }?.takeIf { it.matches(Regex("[0-9]+")) }
        )
    }

    // ---- fan ----

    private var fanOwned = false
    /** The fan mode Voltcap itself wrote last: a change to anything else came from outside (Android's shade). */
    @Volatile private var lastFanWritten: Int? = null

    private fun setFan(mode: Int) {
        lastFanWritten = mode
        TuneHardware.setFanMode(mode)
    }

    /**
     * The handheld's fan setting changed (SystemSync saw it). When it wasn't Voltcap — the handheld's own
     * fan tile in Android's shade — the tuner takes it over instead of fighting it: with a fan mode in the
     * profile in charge, the device-wide profile's fan becomes the new mode (so Voltcap's screens show it),
     * and a game's own profile follows it until the game ends. With "System" nothing needs to change.
     * Blocking (one root read).
     */
    fun onSystemFanMode(context: Context) {
        if (!supported) return
        val mode = TuneHardware.fanMode() ?: return
        synchronized(this) {
            if (mode == lastFanWritten) return
            // "System" already means the handheld decides: keep it, and remember the new choice as the
            // one to put back after a profile with its own fan.
            if (current.fan == FanMode.SYSTEM) { stock = stock?.copy(fanMode = mode); return }
            val fm = FanMode.values().firstOrNull { it.vendorMode == mode && it != FanMode.CURVE && it != FanMode.HOLD_TEMP } ?: return
            lastFanWritten = mode
            fanOwned = true
            val store = TuneStore(context)
            if (currentSourceKey == null) {
                val g = store.global()
                if (g.fan != fm) store.setGlobal(g.copy(fan = fm))
            }
            current = current.copy(fan = fm)
            _status.value = _status.value.copy(profile = current)
        }
    }

    private fun applyFanMode(p: TuneProfile) {
        val mode = p.fan.vendorMode
        when {
            mode == null -> if (fanOwned) { stock?.fanMode?.let { setFan(it) }; fanOwned = false }
            p.fan == FanMode.CURVE || p.fan == FanMode.HOLD_TEMP -> if (TuneHardware.hasCustomFan()) {
                setFan(6); fanOwned = true
            }
            else -> { setFan(mode); fanOwned = true }
        }
    }

    /**
     * (779, safety audit) The service that sets a Curve / Hold-temp fan's speed every second stopped while that fan is still
     * Voltcap's (the system stopped it, or it failed): nothing would set the speed now, so the fan goes back to the handheld's
     * own mode (what it was before Voltcap took it). Returns whether it did. Clocks stay as they are (the safe direction);
     * a whole-process kill can't run this - the next start applies the profiles again.
     */
    @Synchronized
    fun releaseManualFan(): Boolean {
        if (!fanOwned || (current.fan != FanMode.CURVE && current.fan != FanMode.HOLD_TEMP)) return false
        val m = stock?.fanMode ?: return false
        setFan(m)
        fanOwned = false
        return true
    }

    /** Puts every clock back to how the device had it (Settings › Performance tuner › Restore). */
    @Synchronized
    fun restoreStock(context: Context) {
        val s = stock ?: return
        val t = Target(s.max, s.min, s.gov, s.gpuMax, s.gpuMin)
        write(t, remember = false)
        lastTarget = null
        s.fanMode?.let { setFan(it) }
        fanOwned = false
        current = TuneProfile()
        currentKey = null
        currentSourceKey = null
        level = 1f
        ucStep = -1; ucMode = null
        // (838: the sticks' battery / temperature light runs in the same loop and isn't a clock - it stood still after Restore)
        if (ledStatus == LedStatus.OFF) TuneService.stop(context)
        _status.value = _status.value.copy(source = "Device", profile = current, level = 1f, autoUnderclock = null)
    }

    // ---- quick controls (R1 tiles, Quick Settings tile) ----

    private val CYCLE = listOf(PowerTier.OFF, PowerTier.MAX, PowerTier.BALANCED, PowerTier.SAVER, PowerTier.ECO)

    /** Next device-wide tier; returns its label. Applies in the background. */
    fun cycleTier(context: Context): String {
        val store = TuneStore(context)
        val g = store.global()
        val next = CYCLE[(CYCLE.indexOf(g.tier).coerceAtLeast(0) + 1) % CYCLE.size]
        store.setGlobal(g.copy(tier = next, governor = next.governor))
        profileChanged(context, null)
        return next.label
    }

    /**
     * AutoTDP for the device-wide profile, stepping through every mode: Off → Efficient → Balanced →
     * Smooth → Off (it used to be on / off only, which always meant Balanced). Returns the new label.
     */
    fun cycleAutoTdp(context: Context): String {
        val store = TuneStore(context)
        val g = store.global()
        val modes = AutoTdpMode.values()
        val next = when {
            !g.autoTdp -> g.copy(autoTdp = true, autoMode = modes.first(), tier = if (g.tier == PowerTier.OFF) PowerTier.MAX else g.tier)
            g.autoMode == modes.last() -> g.copy(autoTdp = false)
            else -> g.copy(autoMode = modes[g.autoMode.ordinal + 1])
        }
        store.setGlobal(next)
        profileChanged(context, null)
        return if (next.autoTdp) "AutoTDP ${next.autoMode.label}" else "AutoTDP off"
    }

    /**
     * The Quick Settings tile's one cycle: the power tiers, then AutoTDP in each of its modes, then back
     * to Stock — so TDP is reachable from the tile without a notification.
     */
    fun cycleTile(context: Context): String {
        val store = TuneStore(context)
        val g = store.global()
        val modes = AutoTdpMode.values()
        val next = when {
            g.autoTdp && g.autoMode == modes.last() -> g.copy(autoTdp = false, tier = PowerTier.OFF, governor = PowerTier.OFF.governor)
            g.autoTdp -> g.copy(autoMode = modes[g.autoMode.ordinal + 1])
            g.tier == CYCLE.last() -> g.copy(autoTdp = true, autoMode = modes.first(), tier = PowerTier.MAX, governor = PowerTier.MAX.governor)
            else -> CYCLE[(CYCLE.indexOf(g.tier).coerceAtLeast(0) + 1) % CYCLE.size].let { t -> g.copy(tier = t, governor = t.governor) }
        }
        store.setGlobal(next)
        profileChanged(context, null)
        return if (next.autoTdp) "AutoTDP ${next.autoMode.label}" else next.tier.label
    }

    /**
     * The underclock tile (R1 and Android Quick Settings): Off → Light → Medium → Heavy → (Custom, once
     * you've set your own speeds) → Off, for the device-wide profile. Returns the new level.
     */
    fun cycleUnderclock(context: Context): Underclock {
        val store = TuneStore(context)
        val g = store.global()
        val order = buildList {
            add(Underclock.AUTO); add(Underclock.OFF); add(Underclock.LIGHT); add(Underclock.MEDIUM); add(Underclock.HEAVY)
            if (g.underclockKhz.isNotEmpty() || g.underclockGpuMhz > 0) add(Underclock.CUSTOM)
        }
        val next = order[(order.indexOf(g.underclock).coerceAtLeast(0) + 1) % order.size]
        store.setGlobal(g.copy(underclock = next))
        profileChanged(context, null)
        return next
    }

    /** AutoTDP on / off for the device-wide profile; returns the new state. */
    fun toggleAutoTdp(context: Context): Boolean {
        val store = TuneStore(context)
        val g = store.global()
        store.setGlobal(g.copy(autoTdp = !g.autoTdp))
        profileChanged(context, null)
        return !g.autoTdp
    }
}
