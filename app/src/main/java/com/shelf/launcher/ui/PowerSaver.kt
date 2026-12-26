package com.shelf.launcher.ui

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/**
 * Power saving while nobody is using the handheld (Appearance › Behind the dock › Save power when idle).
 *
 * After [IDLE_MS] without a button, stick or touch the home screen counts as *idle*: the animated
 * background drops to ~15 frames a second, the focus pulse, shimmer and electric bolts hold still.
 * After [DEEP_MS] it is *deeply idle*: the background drops to ~8 frames a second. The first press
 * brings everything back at once. A music visualizer keeps its full speed while music plays — that's
 * what you're watching then.
 *
 * Input is reported from MainActivity's dispatch methods, so every kind of input counts.
 */
object HomeIdle {
    const val IDLE_MS = 30_000L
    const val DEEP_MS = 3 * 60_000L
    /** Update 510: after this long without input a resting idle motion (Game shelf's bob) settles and stops drawing. */
    const val SETTLE_MS = 10_000L

    /** Switched by the setting; when off the home screen never counts as idle. */
    @Volatile var enabled = true

    var idle by mutableStateOf(false)
        private set
    /**
     * Update 510 (owner: "Game Shelf idle CPU — ~35 % at rest on the GT78"): [SETTLE_MS] without input — a decorative resting
     * motion that would otherwise redraw the screen forever (Game shelf's bob and turn) eases to its rest pose and stops.
     * Read only by such motions; the first press clears it (every kind of input, see [poke]). Off with the setting.
     * Update 511: also the decorative effects that ran until the 30 s step — the focus pulse ([rememberFocusPulseState]),
     * the shimmer / glow clock ([EffectClockDriver]) and the charging light (PlainBattery): they ease to their rest and stop
     * redrawing. Never read by anything the screen is for (music, video, the background scene, the screensaver, a marquee
     * that shows a whole name).
     */
    var settled by mutableStateOf(false)
        private set
    /** 682at: tests only - what 10 s without input (true) and the next press (false) do to [settled]. */
    @androidx.annotation.VisibleForTesting internal fun settleForTest(v: Boolean) { settled = v }
    var deep by mutableStateOf(false)
        private set
    /**
     * Update 321: resting after [Features.idleRestMin] minutes without input (Settings › Device › Battery saver › Rest
     * when nobody's using it): no background clip, the animated background a still frame. The first press brings it back.
     */
    var rest by mutableStateOf(false)
        private set
    /**
     * Update 456: the app drawer or Settings is open over the home screen (owner-approved D64 option B): the home behind it
     * holds still — see [calmHere]. Set by the home screen.
     */
    var panelHeld by mutableStateOf(false)
    private fun restMs(): Long = com.shelf.launcher.data.Features.idleRestMin.value * 60_000L

    /** Update 187: as still as when deeply idle — or the battery saver's low-battery rest (BatterySaver.low). */
    val still: Boolean get() = deep || com.shelf.launcher.data.BatterySaver.low
    /** Update 187: as calm as when idle — or the battery saver's low-battery rest. */
    val calm: Boolean get() = idle || com.shelf.launcher.data.BatterySaver.low

    @Volatile private var lastInput = SystemClock.elapsedRealtime()
    /**
     * Update 511: the last input of any kind — this screen's ([poke]) or a touch on the second screen ([touchedElsewhere]).
     * Only [settled] counts from it: a touch on the Thor's lower screen brings the decorative effects back at once without
     * changing what the 30 s idle step means for this screen.
     */
    @Volatile private var lastAnyInput = SystemClock.elapsedRealtime()
    /** 682ar (D391): how long since the last input of any kind - the home's keys, touches, and the keys of a game window over it. */
    fun sinceAnyInputMs(): Long = SystemClock.elapsedRealtime() - lastAnyInput
    /** When the last input came (elapsedRealtime). */
    val lastInputAt: Long get() = lastInput
    /** Idle focus mode (hero carousel): the UI is faded out until the next input. */
    var focusHide by mutableStateOf(false)

    /**
     * Update 329: the R1 tile walk (TileCheck, test hooks only) holds the home screen still — the rest's still frame,
     * the clip paused, effects held — so its before / after pictures differ only by what a tile changed. Input it sends
     * then doesn't wake it, but still counts as input (no idle fading).
     */
    @Volatile private var testHold = false
    internal fun holdForTest(on: Boolean) {
        lastInput = SystemClock.elapsedRealtime()
        focusHide = false
        testHold = on
        if (on) {
            if (!idle) { idle = true; com.shelf.launcher.data.AnimatedArt.setSleeping(true) }
            rest = true
        } else poke()
    }

    /** Any input. Cheap: only writes state when the home screen was idle. */
    fun poke() {
        lastInput = SystemClock.elapsedRealtime()
        lastAnyInput = lastInput
        if (testHold) { if (focusHide) focusHide = false; return }
        if (focusHide) focusHide = false
        if (settled) { settled = false; wake.trySend(Unit) } // (510: the watch starts the next 10 s from this press, not later)
        if (idle) { idle = false; com.shelf.launcher.data.AnimatedArt.setSleeping(false) } // (Update 235: wakes with the idle flag, not the deep one)
        if (deep) deep = false
        if (rest) rest = false
    }

    /**
     * Update 511: a touch on the second screen (SecondScreen's touch watcher). Wakes only what [settled] holds — the
     * decorative effects — and, like [poke], only writes state when they had settled.
     */
    fun touchedElsewhere() {
        lastAnyInput = SystemClock.elapsedRealtime()
        if (settled) { settled = false; wake.trySend(Unit) }
    }

    /** Keeps [idle] / [deep] up to date; runs while the home screen is on screen (one wake-up per step). */
    suspend fun watch() {
        while (true) {
            if (!enabled) {
                if (idle) { idle = false; com.shelf.launcher.data.AnimatedArt.setSleeping(false) } // (Update 235)
                if (deep) deep = false
                if (settled) settled = false
                delay(IDLE_MS)
                continue
            }
            val since = SystemClock.elapsedRealtime() - lastInput
            val sinceAny = SystemClock.elapsedRealtime() - lastAnyInput // (Update 511: the settle counts every screen's input)
            // Update 152: animated covers stop too without input (they kept a CPU core busy). (Update 235: at the 30 s
            // idle, like the background clip, instead of the 3-minute deep idle; each holds the frame it was on.)
            if (settles(sinceAny, true) && !settled) settled = true
            if (since >= IDLE_MS && !idle) { idle = true; com.shelf.launcher.data.AnimatedArt.setSleeping(true) }
            if (since >= DEEP_MS && !deep) deep = true
            // (Update 321) The long rest, when it's set.
            val r = restMs()
            if (r > 0 && since >= r && !rest) rest = true
            val next = when {
                sinceAny < SETTLE_MS -> SETTLE_MS - sinceAny
                since < IDLE_MS -> IDLE_MS - since
                since < DEEP_MS -> DEEP_MS - since
                r > 0 && since < r -> r - since
                else -> 10_000L
            }
            // (Update 510: a press while settled wakes this early, so the next settle is 10 s after it — one wake-up per
            // settle, nothing per frame or per key.)
            kotlinx.coroutines.withTimeoutOrNull(next.coerceIn(500L, 30_000L)) { wake.receive() }
        }
    }

    /** Update 510: [poke] wakes [watch] when it clears [settled] (conflated: at most one waiting). */
    private val wake = kotlinx.coroutines.channels.Channel<Unit>(kotlinx.coroutines.channels.Channel.CONFLATED)

    /** Pure (update 510): whether a resting idle motion should have settled after [sinceInputMs] without input. */
    internal fun settles(sinceInputMs: Long, enabled: Boolean): Boolean = enabled && sinceInputMs >= SETTLE_MS
}

/**
 * True while something opaque or nearly so covers the home screen (screensaver, settings, the details
 * window, a category page): the animated background then holds a still frame instead of drawing
 * frames nobody sees.
 */
val LocalSceneCovered = compositionLocalOf { false }

/**
 * Update 456: true while the app drawer or Settings holds the home's background on its current frame (it is also
 * [LocalSceneCovered] then). A clip under it pauses where it is — kept, never dropped — so it plays on from there.
 */
val LocalScenePanelHold = compositionLocalOf { false }

/**
 * Update 121: the slowest a background may step on this screen right now (ms per frame, 0 = no limit),
 * besides the background quality and [HomeIdle]. ~15 fps while a popup leaves the home screen showing
 * round its edges, and on a second screen nobody has touched for a while ([SecondIdle]). A music
 * visualizer keeps its full speed while music plays.
 */
val LocalSceneMinFrameMs = compositionLocalOf { 0 }

/** Update 125: a scene that is the whole point of the screen (the screensaver's theme): never slowed down for being idle. */
val LocalSceneFullSpeed = compositionLocalOf { false }

/**
 * Update 121: the second screen counts as not in use once nobody has touched it for [IDLE_MS]: its
 * animated background then runs at ~15 frames a second (Appearance › Second screen slower when unused).
 * The first touch there brings it back to full speed at once.
 */
object SecondIdle {
    const val IDLE_MS = 20_000L

    var idle by mutableStateOf(false)
        private set

    @Volatile private var last = SystemClock.elapsedRealtime()

    /** A touch on the second screen. Cheap: only writes state when it was idle. */
    fun poke() {
        last = SystemClock.elapsedRealtime()
        if (idle) idle = false
    }

    /** Keeps [idle] up to date while the second screen is showing (one wake-up per step). */
    suspend fun watch() {
        while (true) {
            val since = SystemClock.elapsedRealtime() - last
            if (since >= IDLE_MS) {
                if (!idle) idle = true
                delay(5_000L)
            } else delay((IDLE_MS - since).coerceIn(500L, IDLE_MS))
        }
    }
}

/**
 * One slow clock for the small looping effects (focus pulse, mastered shimmer): about 24 updates a
 * second instead of every display frame (60–120 Hz), shared by every card on screen, and stopped while
 * the handheld sits idle. Draw code reads [seconds] in the draw phase, so only drawing repeats.
 */
object EffectClock {
    val seconds = mutableFloatStateOf(0f)
    /** Update 144: the mastered shimmer's own clock. (Update 235: it rests at the 30 s idle again, like the background
     *  clip — HomeIdle.calm — holding the band where it was, and moves on from there with the next press.) */
    val shimmer = mutableFloatStateOf(0f)
}

/**
 * Update 456: [HomeIdle.calm], or — only for what is drawn in the home screen's own window — the drawer / Settings holding
 * the home behind them ([HomeIdle.panelHeld]). Those panels are windows of their own, so their own slides and previews
 * keep moving; the home's focused piece, sliding names and sparks under the dim keep their frame and go on afterwards.
 */
@Composable
internal fun calmHere(): Boolean {
    if (HomeIdle.calm) return true
    if (!HomeIdle.panelHeld) return false
    val v = androidx.compose.ui.platform.LocalView.current
    return androidx.compose.runtime.remember(v) {
        var c: android.content.Context? = v.context
        while (c is android.content.ContextWrapper && c !is android.app.Activity) c = c.baseContext
        (c as? android.app.Activity)?.window?.decorView === v.rootView
    }
}

/** Drives [EffectClock]; placed once on the home screen. */
@Composable
internal fun EffectClockDriver(hold: Boolean = false) {
    // (Update 456: [hold] — the app drawer or Settings is open over the home screen: the home's focus pulse, shimmer and
    // bolts keep their frame like the background does, then go on from there. Nothing inside those panels uses this clock.)
    val active = rememberIsActive() && rememberAnimationsEnabled() && !hold
    // (Update 511: and from HomeIdle.settled — 10 s without input — instead of only the 30 s step: the clocks hold their value,
    // so every shine / glow keeps its frame and goes on from there with the next press.)
    val on = active && !HomeIdle.calm && !HomeIdle.settled
    // Update 144: the shimmer's clock (see EffectClock.shimmer). (Update 235: stops at HomeIdle.calm, the same signal
    // as the background clip; the value is left as it was, so every shining card keeps a still frame.)
    val shimmerOn = active && !HomeIdle.calm && !HomeIdle.settled
    LaunchedEffect(shimmerOn) {
        if (!shimmerOn) return@LaunchedEffect
        val base = EffectClock.shimmer.floatValue
        val start = SystemClock.uptimeMillis()
        while (true) {
            EffectClock.shimmer.floatValue = (base + (SystemClock.uptimeMillis() - start) / 1000f) % 3600f
            delay(42)
        }
    }
    LaunchedEffect(on) {
        if (!on) return@LaunchedEffect
        val base = EffectClock.seconds.floatValue
        val start = SystemClock.uptimeMillis()
        while (true) {
            EffectClock.seconds.floatValue = (base + (SystemClock.uptimeMillis() - start) / 1000f) % 3600f
            delay(42)
        }
    }
}

/**
 * The focus pulse (0.35…1, breathing every 2.2 s) for the card you're on; a steady 0.75 when [animate]
 * is false, with Lite effects, or while idle. Updated ~20 times a second rather than every frame.
 */
@Composable
internal fun rememberFocusPulse(animate: Boolean): Float = rememberFocusPulseState(animate).value

/**
 * 842 (D716): [content] in its own restart scope: a value it reads every frame makes only it again. A @Composable declared inside another has
 * none of its own - Compose hands its reads to the one around it, so Game shelf's whole bookcase was made again on every frame of a pull-out.
 */
@Composable
internal fun OwnScope(content: @Composable () -> Unit) = content()

/** 842 (D716): a glow that holds still, where a card's glow is wanted as a State ([StyleArt]'s fx). */
@androidx.compose.runtime.Stable
internal class StillPulse(override val value: Float) : androidx.compose.runtime.State<Float> {
    override fun equals(other: Any?) = other is StillPulse && other.value == value
    override fun hashCode() = value.hashCode()
}

/**
 * QA (P1): the same pulse as a State, to be read only inside drawing (draw / graphicsLayer lambdas) — reading the value in
 * composition rebuilt the whole focused card ~20 times a second while you just looked at it.
 */
@Composable
internal fun rememberFocusPulseState(animate: Boolean): androidx.compose.runtime.State<Float> {
    val pulseState = remember { mutableFloatStateOf(0.75f) }
    var pulse by pulseState
    // (Update 456: also still behind the drawer / Settings — calmHere — keeping the glow it had, not snapping to rest.)
    val calm = calmHere()
    val keep = calm && !HomeIdle.calm
    val on = animate && rememberIsActive() && rememberAnimationsEnabled() && !calm
    // Update 511: 10 s without input (HomeIdle.settled, "Save power when idle") — the glow eases to its steady 0.75 and stops
    // updating; the next input breathes on from that brightness (no dip to the dim end first).
    val settle = HomeIdle.settled
    val rested = remember { booleanArrayOf(false) }
    LaunchedEffect(on, settle) {
        if (!on) { if (!keep) pulse = 0.75f; return@LaunchedEffect }
        if (settle) {
            val from = pulse
            val t0 = SystemClock.uptimeMillis()
            while (true) {
                val k = ((SystemClock.uptimeMillis() - t0) / FOCUS_PULSE_SETTLE_MS.toFloat()).coerceIn(0f, 1f)
                pulse = from + (FOCUS_PULSE_REST - from) * (k * k * (3f - 2f * k))
                if (k >= 1f) break
                delay(50)
            }
            rested[0] = true
            return@LaunchedEffect
        }
        val resume = rested[0]
        rested[0] = false
        val start = SystemClock.uptimeMillis() - (if (resume) focusPulsePhaseMs(pulse) else 0L)
        while (true) {
            pulse = focusPulseAt(SystemClock.uptimeMillis() - start)
            delay(50)
        }
    }
    return pulseState
}

/** Update 511: the pulse's rest (the steady glow) and how long it takes to ease there once [HomeIdle.settled]. */
internal const val FOCUS_PULSE_REST = 0.75f
internal const val FOCUS_PULSE_SETTLE_MS = 700L

/** The focus pulse [ms] into its 2.2 s breath: 0.35 … 1 … 0.35, eased (pure; unchanged curve). */
internal fun focusPulseAt(ms: Long): Float {
    val ph = (((ms % 2200L) + 2200L) % 2200L) / 1100f
    val tri = if (ph <= 1f) ph else 2f - ph
    return 0.35f + 0.65f * (tri * tri * (3f - 2f * tri))
}

/** Update 511: where on the rising half of the breath the pulse has the value [v] (ms), so a resume starts from there. */
internal fun focusPulsePhaseMs(v: Float): Long {
    val target = v.coerceIn(0.35f, 1f)
    var lo = 0L; var hi = 1100L
    while (hi - lo > 1) { val mid = (lo + hi) / 2; if (focusPulseAt(mid) < target) lo = mid else hi = mid }
    return hi
}
