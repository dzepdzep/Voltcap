package com.shelf.launcher.device.tune

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import com.shelf.launcher.data.perf.PerfSettings

/**
 * The quiet notification while the overlays run over a game ([com.shelf.launcher.ui.PerfOverlayService]): which show, with their size and
 * opacity, each one tap to cycle - as the Quick Settings tile, which stays the main place for these.
 */
object GameNotification {
    const val ID = 7710
    /** Its channel can be switched off (Settings › Device › Notifications, or Android's settings): out of sight, the overlays keep running. */
    const val CHANNEL_OVERLAY = "voltcap_ingame_overlay"
    /** Channels of older notifications, removed once (905: the power tuner's too). */
    private val OLD_CHANNELS = listOf("perf_overlay", "tuner", "voltcap_ingame", "voltcap_ingame_power")

    /** Set by the overlay service. */
    @Volatile var overlayOn = false

    internal const val ACTION = "com.shelf.launcher.INGAME_CONTROL"
    internal const val EXTRA_WHAT = "what"

    /** Creates the channel (once). Public so Settings can open it before anything has run. */
    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        // LOW, not MIN: Android raises a foreground service's MIN channel to LOW anyway.
        if (nm.getNotificationChannel(CHANNEL_OVERLAY) == null) nm.createNotificationChannel(
            NotificationChannel(CHANNEL_OVERLAY, "While playing: overlays", NotificationManager.IMPORTANCE_LOW).apply {
                description = "While the performance / music / trophy overlays run: their size and opacity buttons. Switch it off to hide it; the overlays keep working."
                setShowBadge(false)
            }
        )
        OLD_CHANNELS.forEach { id -> if (nm.getNotificationChannel(id) != null) runCatching { nm.deleteNotificationChannel(id) } }
    }

    /** False when the person switched [channel] off (in Voltcap's switch, which opens Android's page, or Android's settings). */
    fun shown(context: Context, channel: String): Boolean = runCatching {
        if (Build.VERSION.SDK_INT < 26) return@runCatching true
        val nm = context.getSystemService(NotificationManager::class.java) ?: return@runCatching true
        (nm.getNotificationChannel(channel)?.importance ?: NotificationManager.IMPORTANCE_LOW) != NotificationManager.IMPORTANCE_NONE
    }.getOrDefault(true)

    /** What the notification says right now. */
    fun build(context: Context): Notification {
        ensureChannels(context)
        val cfg = PerfSettings.config(context)
        val overlays = listOfNotNull(
            "Stats".takeIf { cfg.showDuringGames }, "Music".takeIf { cfg.musicDuringGames }, "Trophies".takeIf { cfg.raDuringGames }
        ).joinToString("+").ifEmpty { "off" }
        val text = "Overlay $overlays · size ${cfg.overlayScale}% · opacity ${cfg.overlayOpacity}%"
        val b = NotificationCompat.Builder(context, CHANNEL_OVERLAY)
            .setSmallIcon(com.shelf.launcher.R.drawable.ic_stat_voltcap)
            .setContentTitle("Voltcap overlays")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            // A tap opens the in-game panel: which overlays show, size, opacity, moving them.
            .setContentIntent(
                PendingIntent.getActivity(
                    context, 9,
                    Intent(context, com.shelf.launcher.ui.OverlayControlActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setSubText("Tap for the overlay panel")
        b.addAction(action(context, "size", "Size ${cfg.overlayScale}%", 1))
        b.addAction(action(context, "opacity", "Opacity ${cfg.overlayOpacity}%", 2))
        return b.build()
    }

    private fun action(context: Context, what: String, label: String, code: Int) = NotificationCompat.Action(
        0, label,
        PendingIntent.getBroadcast(
            context, code,
            Intent(context, GameNotificationReceiver::class.java).setAction(ACTION).putExtra(EXTRA_WHAT, what),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    )

    /** Foreground with the shared notification (from the service). False if Android refuses. */
    fun foreground(service: Service): Boolean = runCatching {
        val n = build(service)
        if (Build.VERSION.SDK_INT >= 34) service.startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else service.startForeground(ID, n)
        true
    }.getOrElse {
        // (update 91) The full notification (or its service type) was refused: still go foreground with a plain one
        // (the manifest's type), so a service started with startForegroundService never stops without having
        // called startForeground — Android kills the whole app for that.
        runCatching {
            ensureChannels(service)
            val plain = NotificationCompat.Builder(service, CHANNEL_OVERLAY)
                .setSmallIcon(com.shelf.launcher.R.drawable.ic_stat_voltcap)
                .setContentTitle("Voltcap")
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setOngoing(true)
                .setSilent(true)
                .build()
            service.startForeground(ID, plain)
            true
        }.getOrDefault(false)
    }

    /** Brings the text and buttons up to date (no-op when nothing runs). */
    fun refresh(context: Context) {
        if (!overlayOn) return
        runCatching { context.getSystemService(NotificationManager::class.java)?.notify(ID, build(context)) }
    }

    /** One of the buttons: cycles that setting; overlays and tiles follow live. */
    internal fun handle(context: Context, what: String?) {
        when (what) {
            "size" -> PerfSettings.update(context) { c ->
                c.copy(overlayScale = when { c.overlayScale < 75 -> 75; c.overlayScale < 100 -> 100; c.overlayScale < 125 -> 125; c.overlayScale < 150 -> 150; else -> 75 })
            }
            "opacity" -> PerfSettings.update(context) { c ->
                c.copy(overlayOpacity = when { c.overlayOpacity > 75 -> 75; c.overlayOpacity > 50 -> 50; c.overlayOpacity > 30 -> 30; else -> 100 })
            }
        }
        // The Quick Settings tiles show the new state next time the shade opens.
        if (Build.VERSION.SDK_INT >= 24) runCatching {
            android.service.quicksettings.TileService.requestListeningState(context, android.content.ComponentName(context, OverlayTileService::class.java))
        }
        refresh(context)
    }
}

/** The shared notification's buttons (not exported: only Voltcap's own PendingIntents reach it). */
class GameNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != GameNotification.ACTION) return
        val pending = goAsync()
        Thread {
            try { GameNotification.handle(context.applicationContext, intent.getStringExtra(GameNotification.EXTRA_WHAT)) }
            finally { pending.finish() }
        }.start()
    }
}
