package com.shelf.launcher.device.tune

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.shelf.launcher.data.perf.PerfSampler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The tuner's live loop while a profile needs one: AutoTDP, Voltcap's own fan curve / hold-temp
 * control, and re-applying caps the vendor's game daemon resets mid-game. A minimum-priority
 * foreground service so it keeps running while the game has the screen.
 */
class TuneService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loop: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!goForeground()) {
            // Started with startForegroundService: stopping without ever calling startForeground still crashes
            // the app, so a plain notification is tried first (update 91).
            GameNotification.tunerOn = false
            runCatching {
                GameNotification.ensureChannels(this)
                startForeground(
                    GameNotification.ID,
                    NotificationCompat.Builder(this, GameNotification.CHANNEL_POWER)
                        .setSmallIcon(com.shelf.launcher.R.drawable.ic_stat_voltcap)
                        .setContentTitle("Voltcap")
                        .setSilent(true)
                        .build()
                )
            }
            stopSelf()
            return START_NOT_STICKY
        }
        // (838, D672: not needed any more by the time it started - it stayed on, with its notification, until the next game ended.)
        if (intent != null && !wanted) { GameNotification.tunerOn = false; stopSelf(startId); return START_NOT_STICKY }
        running = true
        // (782, owner: "Temporary session overrides cannot be accidentally restored after process death or service restart" - the
        // session's changes live only in memory and die with the process; but the CLOCKS keep what was last written. Android
        // restarting this sticky service in a fresh process left them so (nothing re-applied until Voltcap's screen next opened). Now
        // the tuner starts here as the app does: the device-wide profile is applied - a known state, the stock record kept.)
        runCatching { Tuner.start(applicationContext) }
        if (loop == null) loop = scope.launch { run() }
        return START_STICKY
    }

    override fun onDestroy() {
        running = false
        GameNotification.tunerOn = false
        GameNotification.refresh(applicationContext)
        loop?.cancel(); loop = null
        if (sampling) { PerfSampler.release(); sampling = false }
        // (779: a Curve / Hold-temp fan has nobody setting its speed now - back to the handheld's own fan mode.)
        if (TuneFailSafe.FAN_CHANGES_ENABLED) runCatching { Tuner.releaseManualFan() }
        super.onDestroy()
    }

    private var sampling = false

    private suspend fun run() {
        var tick = 0
        var controller: AutoTdpController? = null
        var lastFreshKind: com.shelf.launcher.data.perf.FpsKind? = null
        val qaLog = com.shelf.launcher.ui.TestHooks.enabled(applicationContext)
        var controllerFor: TuneProfile? = null
        var controllerSession = -1
        var integral = 0f
        var lastReassert = 0L
        var lastTemp: Float? = null
        var lastTempAt = 0L
        var lastTickAt = android.os.SystemClock.elapsedRealtime()
        var lastFgAt = 0L
        while (scope.isActive) {
            val p = Tuner.currentProfile()
            val st = Tuner.status.value
            val wantSamples = p.autoTdp
            if (wantSamples && !sampling) { PerfSampler.acquire(applicationContext); sampling = true }
            if (!wantSamples && sampling) { PerfSampler.release(); sampling = false }
            val snap = if (sampling) PerfSampler.snapshot.value else null
            // The chip temperature costs a root call: only every tick when the fan or the temperature
            // light needs it, otherwise every 20 s (for the notification).
            val needTemp = (p.fan == FanMode.CURVE || p.fan == FanMode.HOLD_TEMP) || Tuner.ledStatus == LedStatus.TEMPERATURE ||
                Tuner.heatGuardActive
            val nowMs = android.os.SystemClock.elapsedRealtime()
            // (682bd: the QA app's simulated hardware reports the test's temperature - TuneSim.)
            val temp = if (TuneSim.on) TuneSim.tempC else snap?.socTempC ?: if (needTemp || nowMs - lastTempAt > 20_000L) {
                lastTempAt = nowMs
                TuneHardware.socTempC().also { lastTemp = it }
            } else lastTemp

            // (682bd: a recognised library game switched to from Recents while another game's profile runs - its own now.)
            // (782: whenever a game session runs - a game on the device-wide profile reads "Device" as its source too, so it was never
            // checked, and a switch from it kept its session-only changes into the next game.)
            if (Tuner.libraryApps.isNotEmpty() && Tuner.gameRunning && nowMs - lastFgAt > 5_000L) {
                lastFgAt = nowMs
                Tuner.foregroundPackage(applicationContext)?.let { fg -> runCatching { Tuner.onForeground(applicationContext, fg) } }
            }
            val dt = (nowMs - lastTickAt).coerceIn(0L, 10_000L)
            lastTickAt = nowMs
            if (st.sleeping) { delay(4_000); continue }

            // AutoTDP
            var target: Int? = null
            var tdpState: TdpState? = null
            if (p.autoTdp) {
                // (Update 431: also a new controller per game session — on the Odin 2 Portal the same profile carried a target of
                // 120 detected from Voltcap's own animated screen into the next game.)
                if (controllerFor != p || controllerSession != Tuner.session) {
                    controller = AutoTdpController(p.autoMode, p.targetFps); controllerFor = p; controllerSession = Tuner.session
                }
                val c = controller!!
                // (Update 429: only the game's frame rate (never the screen's refresh rate) and only a battery reading
                // taken on battery reach the controller; see TdpSignals.)
                val live = Tuner.status.value
                // (781: the heat guard's cut / the handheld's own thermal limit marks readings as restricted - a target found then is
                // looked for again once it lifts, AutoTdpController.)
                val input = TdpSignals.from(snap?.fps, snap?.fpsKind?.name, snap?.powerW, snap?.plugged, snap?.charging, snap?.screenHz)
                    .copy(restricted = live.heatCut > 0 || live.vendorThrottle)
                Tuner.setLevel(c.tick(Tuner.autoTdpLevel(), input))
                target = c.target
                tdpState = c.state
                // (Update 237, #85: then AutoTDP's own underclock, from the same readings plus the CPU / GPU busy %.)
                val ucFps = input.fps.takeIf { input.fresh }
                runCatching { Tuner.autoUnderclockTick(ucFps, c.underclockTarget, snap?.cpuPercent, snap?.gpuPercent, c.state == TdpState.POWER_LIMITED || (c.smoothedW ?: 0f) > p.autoMode.ceilingW, dt) }
            } else { controller = null; controllerFor = null }

            // Fan
            var fan: Int? = null
            // (779, safety audit: Voltcap owns the fan in Curve / Hold temp - without readings it no longer stays at its last,
            // possibly quiet, speed: after TuneFailSafe.FAN_GRACE_MS it is held at the safe speed until readings return.)
            val ownsFan = (p.fan == FanMode.CURVE || p.fan == FanMode.HOLD_TEMP) && TuneHardware.hasCustomFan()
            if (TuneFailSafe.FAN_CHANGES_ENABLED && ownsFan && temp == null) {
                fanMissingMs += dt
                TuneFailSafe.fanPercent(lastFanPercent, fanMissingMs)?.let { safe ->
                    if (safe != lastFanPercent) { TuneHardware.setFanPercent(safe); lastFanPercent = safe }
                    Tuner.setFanFailSafe(true)
                }
            } else { fanMissingMs = 0L; Tuner.setFanFailSafe(false) }
            if (temp != null && TuneHardware.hasCustomFan()) {
                when (p.fan) {
                    FanMode.CURVE -> fan = curve(p.fanCurve, temp)
                    FanMode.HOLD_TEMP -> {
                        val err = temp - p.holdTempC
                        integral = (integral + err).coerceIn(-60f, 60f)
                        fan = (35 + err * 6f + integral * 0.6f).toInt().coerceIn(15, 100)
                    }
                    else -> integral = 0f
                }
                fan?.let { TuneHardware.setFanPercent(it); lastFanPercent = it }
            }

            // Measurements and the heat guard (games only): the battery's own power reading when the
            // sampler isn't running; watts only count on battery.
            val awake = runCatching { (getSystemService(Context.POWER_SERVICE) as android.os.PowerManager).isInteractive }.getOrDefault(true)
            if (Tuner.wantsReadings && awake) {
                val (onBattery, batteryW) = batteryPower()
                // The frame rate also when the performance overlay keeps the sampler running.
                val shared = snap ?: PerfSampler.snapshot.value.takeIf { PerfSampler.activeRefs > 0 }
                Tuner.measureSample(shared?.let { sh -> sh.fps.takeIf { sh.fpsKind != com.shelf.launcher.data.perf.FpsKind.SCREEN } }, snap?.powerW ?: batteryW, temp, onBattery)
                Tuner.heatTick(temp, dt)
            }
            // (Update 429: watts shown only on battery — plugged in, the battery current is the charge, not the draw.)
            val shownW = snap?.let { sn -> sn.powerW?.takeIf { sn.plugged == false && sn.charging != true } }
            // (Update 430: the tuner page shows only a game's frame rate — never the screen's refresh rate — and says when it
            // comes from a panel counter that hasn't proved it follows the game's frames.)
            val kind = snap?.fpsKind
            if (kind == com.shelf.launcher.data.perf.FpsKind.GAME_LAYER || kind == com.shelf.launcher.data.perf.FpsKind.DISPLAY) lastFreshKind = kind
            else if (kind != com.shelf.launcher.data.perf.FpsKind.HELD) lastFreshKind = null
            val shownFps = snap?.fps?.takeIf { lastFreshKind != null }
            val fpsVerified = lastFreshKind == com.shelf.launcher.data.perf.FpsKind.GAME_LAYER || controller?.displayVerified == true
            Tuner.updateLive(shownFps, target, shownW, temp, fan ?: lastFanPercent.takeIf { Tuner.status.value.fanFailSafe }, tdpState, fpsVerified,
                budgetOver = controller?.budgetOver == true)
            // (Update 431, QA only: one line a tick for the hardware comparisons — with the test hooks file and a test profile only.)
            if (qaLog && Tuner.testProfile != null) android.util.Log.i("VoltcapTdp", "fps=${snap?.fps} kind=${snap?.fpsKind} tgt=$target lvl=${"%.3f".format(Tuner.autoTdpLevel())} " +
                "st=$tdpState ver=$fpsVerified gpu%=${snap?.gpuPercent} cpu%=${snap?.cpuPercent} cpuMax=${snap?.cpuMaxMhz} gpuMhz=${snap?.gpuMhz} " +
                "W=${snap?.powerW} plugged=${snap?.plugged} T=$temp uc=${Tuner.status.value.autoUnderclock} src=${Tuner.status.value.source} " +
                "pkg=${com.shelf.launcher.data.perf.PerfSampler.gamePackage} note=${snap?.fpsNote}")
            // Caps the vendor's daemon lifted are put back within ~4 s.
            // Update 201: while the handheld keeps putting its own clocks back (AYN's root service: every 10 s), a cheap
            // one-call look every second puts them back within a second instead of up to 4 s of every 10 (on the Odin 2
            // Portal the little cores went from the Eco cap of 0.79 GHz back to 1.46 GHz for ~4 s after every reset).
            val fighting = Tuner.vendorFighting(nowMs)
            if (nowMs - lastReassert >= 4_000L) { lastReassert = nowMs; runCatching { Tuner.reassert() } }
            else if (fighting) runCatching { Tuner.quickCheck() }
            if (tick % 5 == 0 && Tuner.ledStatus != LedStatus.OFF) runCatching { statusLight(Tuner.ledStatus, temp) }
            if (tick % 10 == 0) refreshNotification()
            tick++
            // As few wake-ups as the job allows (Voltcap's own power use while a game runs):
            // AutoTDP / hold-temp need a reading a second, a fan curve every 3 s, plain caps every 4 s.
            delay(
                when {
                    p.autoTdp || p.fan == FanMode.HOLD_TEMP || fighting -> 1_000L
                    p.fan == FanMode.CURVE -> 3_000L
                    else -> 4_000L
                }
            )
        }
    }

    /** (on battery, watts drawn) from the battery driver; watts null when it doesn't say or a charger is in. */
    private fun batteryPower(): Pair<Boolean, Float?> = runCatching {
        val b = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return@runCatching true to null
        val plugged = b.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0) != 0
        if (plugged) return@runCatching false to null
        val bm = getSystemService(Context.BATTERY_SERVICE) as? android.os.BatteryManager ?: return@runCatching true to null
        val raw = bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val mv = b.getIntExtra(android.os.BatteryManager.EXTRA_VOLTAGE, 0)
        if (raw == Int.MIN_VALUE || raw == 0 || mv <= 0) return@runCatching true to null
        // Most drivers report microamps; a few milliamps (values far too small to be microamps).
        val amps = Math.abs(raw.toDouble()) / (if (Math.abs(raw) < 20_000) 1_000.0 else 1_000_000.0)
        true to (amps * mv / 1000.0).toFloat().takeIf { it in 0.05f..100f }
    }.getOrDefault(true to null)

    /** Green → amber → red for battery left, or blue → green → red for chip temperature. */
    private fun statusLight(mode: LedStatus, temp: Float?) {
        val hue = when (mode) {
            LedStatus.BATTERY -> {
                val b = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return
                val l = b.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1); val sc = b.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100)
                if (l < 0 || sc <= 0) return
                (l * 100f / sc).coerceIn(0f, 100f) * 1.2f // 0 % red (0°) … 100 % green (120°)
            }
            LedStatus.TEMPERATURE -> {
                val t = temp ?: return
                // 40 °C and below blue (220°), 60 green (120°), 80+ red (0°).
                when {
                    t <= 40f -> 220f
                    t <= 60f -> 220f - (t - 40f) * 5f
                    else -> (120f - (t - 60f) * 6f).coerceAtLeast(0f)
                }
            }
            LedStatus.OFF -> return
        }
        val color = android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f))
        com.shelf.launcher.data.ControllerLights.apply(applicationContext, true, true, color, 60)
    }

    /** (779) The fan speed written last and how long the temperature has been unreadable while Voltcap owns the fan. */
    private var lastFanPercent: Int? = null
    private var fanMissingMs = 0L

    private fun curve(points: List<FanPoint>, t: Float): Int {
        val pts = points.sortedBy { it.tempC }
        if (t <= pts.first().tempC) return pts.first().percent
        if (t >= pts.last().tempC) return pts.last().percent
        val hi = pts.indexOfFirst { it.tempC >= t }
        val a = pts[hi - 1]; val b = pts[hi]
        val f = (t - a.tempC) / (b.tempC - a.tempC).coerceAtLeast(1)
        return (a.percent + (b.percent - a.percent) * f).toInt()
    }

    /** The in-game notification shared with the overlays (GameNotification): power and live readings. */
    private fun refreshNotification() = GameNotification.refresh(applicationContext)

    private fun goForeground(): Boolean {
        GameNotification.tunerOn = true
        return GameNotification.foreground(this)
    }

    companion object {
        @Volatile private var running = false
        /** (838, D672) What was asked for last: [ensure] or [stop]. */
        @Volatile private var wanted = false

        private val main by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }
        private const val STOP_AFTER_MS = 1_500L
        @Volatile private var pendingStop: Runnable? = null

        @Synchronized
        fun ensure(context: Context) {
            wanted = true
            pendingStop?.let { main.removeCallbacks(it) }
            pendingStop = null
            if (running) return
            runCatching {
                androidx.core.content.ContextCompat.startForegroundService(
                    context.applicationContext, Intent(context.applicationContext, TuneService::class.java)
                )
            }
        }

        /**
         * No profile needs the loop any more. (838, D672: a moment later, and not at all when [ensure] comes first - switching straight
         * from one game to another ends the first and starts the next in one go: the start was skipped as "still running" while the
         * service was on its way out, so the second game had no AutoTDP and no heat guard. Stopping and starting anew is no way
         * out of it: Android doesn't let an app start such a service from behind a game.)
         */
        @Synchronized
        fun stop(context: Context) {
            wanted = false
            if (!running) return
            val app = context.applicationContext
            pendingStop?.let { main.removeCallbacks(it) }
            pendingStop = Runnable { stopNow(app) }.also { main.postDelayed(it, STOP_AFTER_MS) }
        }

        @Synchronized
        private fun stopNow(app: Context) {
            pendingStop = null
            if (wanted || !running) return
            running = false
            runCatching { app.stopService(Intent(app, TuneService::class.java)) }
        }
    }
}
