package com.shelf.launcher.device

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** The stick lights as a battery or temperature light, in games too (905: from the old performance page; it only reads, and sets the lights). */
object StatusLight {
    enum class Mode(val label: String) { OFF("Off"), BATTERY("Battery"), TEMPERATURE("Temperature") }

    // (Its old place: a choice made before 905 stays.)
    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences("tuner", Context.MODE_PRIVATE)

    fun mode(c: Context): Mode = runCatching { Mode.valueOf(prefs(c).getString("led_status", null).orEmpty()) }.getOrDefault(Mode.OFF)

    fun set(c: Context, mode: Mode) {
        prefs(c).edit().putString("led_status", mode.name).apply()
        if (mode != Mode.OFF) StatusLightService.start(c)
        else {
            StatusLightService.stop(c)
            runCatching { com.shelf.launcher.data.ControllerLights.apply(c.applicationContext, false, false, 0, 0) }
        }
    }

    /** Voltcap's start: on again if it is chosen. */
    fun start(c: Context) { if (mode(c) != Mode.OFF) StatusLightService.start(c) }

    /** Green to amber to red for the battery left ([value] %), blue to green to red for the temperature ([value] °C). Pure. */
    fun hue(mode: Mode, value: Float): Float = when {
        mode == Mode.BATTERY -> value.coerceIn(0f, 100f) * 1.2f
        value <= 40f -> 220f
        value <= 60f -> 220f - (value - 40f) * 5f
        else -> (120f - (value - 60f) * 6f).coerceAtLeast(0f)
    }

    internal fun show(c: Context) {
        val mode = mode(c)
        val value = when (mode) {
            Mode.OFF -> return
            Mode.BATTERY -> {
                val b = c.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return
                val l = b.getIntExtra(BatteryManager.EXTRA_LEVEL, -1); val s = b.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                if (l < 0 || s <= 0) return
                l * 100f / s
            }
            Mode.TEMPERATURE -> SocTemp.read() ?: return
        }
        val color = android.graphics.Color.HSVToColor(floatArrayOf(hue(mode, value), 1f, 1f))
        com.shelf.launcher.data.ControllerLights.apply(c.applicationContext, true, true, color, 60)
    }
}

/** Keeps the light right while a game has the screen: a look every 20 seconds, none with the screen off. */
class StatusLightService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loop: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        runCatching { foreground() }
        running = true
        if (StatusLight.mode(this) == StatusLight.Mode.OFF) { stopSelf(); return START_NOT_STICKY }
        if (loop == null) loop = scope.launch {
            while (isActive) {
                if (com.shelf.launcher.ui.ScreenState.isInteractive(applicationContext)) runCatching { StatusLight.show(applicationContext) }
                delay(20_000)
            }
        } else scope.launch { runCatching { StatusLight.show(applicationContext) } }
        return START_STICKY
    }

    private fun foreground() {
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(CHANNEL, "Stick lights as a status light", NotificationManager.IMPORTANCE_LOW).apply {
                description = "While the stick lights show the battery or the temperature. Switch it off to hide it; the lights keep working."
                setShowBadge(false)
            }
        )
        val n = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(com.shelf.launcher.R.drawable.ic_stat_voltcap)
            .setContentTitle("Stick lights: " + StatusLight.mode(this).label.lowercase())
            .setPriority(NotificationCompat.PRIORITY_MIN).setOngoing(true).setSilent(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(ID, n)
    }

    override fun onDestroy() { running = false; scope.cancel(); super.onDestroy() }

    companion object {
        private const val CHANNEL = "voltcap_status_light"
        private const val ID = 7711
        @Volatile private var running = false

        fun start(c: Context) {
            runCatching { androidx.core.content.ContextCompat.startForegroundService(c.applicationContext, Intent(c.applicationContext, StatusLightService::class.java)) }
        }

        // (Not while a start is on its way - Android closes an app whose service ends before it stood in front; it sees "Off" and stops itself.)
        fun stop(c: Context) { if (running) runCatching { c.applicationContext.stopService(Intent(c.applicationContext, StatusLightService::class.java)) } }
    }
}
