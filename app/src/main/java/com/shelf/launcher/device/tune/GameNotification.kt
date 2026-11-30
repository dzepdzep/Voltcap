package com.shelf.launcher.device.tune

import kotlin.math.roundToInt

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
 * ONE quiet notification while a game runs, shared by the overlays ([com.shelf.launcher.ui.PerfOverlayService])
 * and the performance tuner ([TuneService]) instead of one each. Both foreground services post it with
 * the same id, so it stays while either runs and goes when both stop.
 *
 * It shows what's active (power tier / AutoTDP with live watts / °C / fan, and the overlays with their
 * size and opacity) and has the same quick controls as the Quick Settings tiles (Power tier, Overlay):
 * Size, Opacity and Power, each one tap to cycle. The tiles stay the main place for these.
 */
object GameNotification {
    const val ID = 7710
    /**
     * Two channels, so each part can be hidden on its own (Settings › Device › Notifications, or Android's settings):
     * the power tuner (TDP) and the overlays. Android needs a notification while either service runs; a channel the
     * person switched off keeps it out of sight (the service keeps running). It goes on the power channel when the
     * power part is shown, else on the overlay one.
     */
    const val CHANNEL_POWER = "voltcap_ingame_power"
    const val CHANNEL_OVERLAY = "voltcap_ingame_overlay"
    /** Channels of older notifications (separate ones, then the single shared one), removed once. */
    private val OLD_CHANNELS = listOf("perf_overlay", "tuner", "voltcap_ingame")

    /** Which parts are running (set by the two services). */
    @Volatile var overlayOn = false
    @Volatile var tunerOn = false

    internal const val ACTION = "com.shelf.launcher.INGAME_CONTROL"
    internal const val EXTRA_WHAT = "what"

    /** Creates both channels (once). Public so Settings can open them before anything has run. */
    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        // LOW, not MIN: Android raises a foreground service's MIN channel to LOW anyway.
        if (nm.getNotificationChannel(CHANNEL_POWER) == null) nm.createNotificationChannel(
            NotificationChannel(CHANNEL_POWER, "While playing: power tuner (TDP)", NotificationManager.IMPORTANCE_LOW).apply {
                description = "While the performance tuner holds your power tier / AutoTDP: live watts, °C, fan and a Power button. Switch it off to hide it; the tuner keeps working."
                setShowBadge(false)
            }
        )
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
        // Only the parts whose channel is on are written in; it goes on the channel of a part that's shown.
        val showPower = tunerOn && shown(context, CHANNEL_POWER)
        val showOverlay = overlayOn && shown(context, CHANNEL_OVERLAY)
        val channel = when {
            showPower -> CHANNEL_POWER
            showOverlay -> CHANNEL_OVERLAY
            tunerOn -> CHANNEL_POWER   // both hidden: it stays out of sight on a switched-off channel
            else -> CHANNEL_OVERLAY
        }
        val powerPart = showPower || (!showOverlay && tunerOn)
        val overlayPart = showOverlay || (!showPower && overlayOn && !tunerOn)
        val cfg = PerfSettings.config(context)
        val tuner = Tuner.supported
        val st = Tuner.status.value
        // Update 200: while a game's (or its console's) own profile is in charge, that one is what runs: the notification
        // showed the device-wide profile's "Underclock Medium" even then.
        val p = if (!tuner) null else if (st.source != "Device") st.profile else TuneStore(context).global()
        // (682bd, owner 25 Nov 20:58: "AutoTDP Balanced · Underclock Light" read as if it were a choice - now whose profile
        // runs and whether the underclock is your own pick or follows the power - powerLine.)
        val powerLabel = p?.let { powerLine(it, st.autoUnderclock, st.heatCut, if (st.source != "Device") st.sourceKind else TuneSource.DEVICE, st.source, st.vendorThrottle, st.level) }
        val overlays = listOfNotNull(
            "Stats".takeIf { cfg.showDuringGames }, "Music".takeIf { cfg.musicDuringGames }, "Trophies".takeIf { cfg.raDuringGames }
        ).joinToString("+").ifEmpty { "off" }
        val title = when {
            powerPart && powerLabel != null -> "Playing · $powerLabel"
            else -> "Voltcap overlays"
        }
        // (Update 144: each reading can come first in the text, so each starts with a capital.)
        val live = if (powerPart) listOfNotNull(
            st.targetFps?.let { "Target $it fps" },
            st.powerW?.let { "%.1f W".format(it) },
            st.tempC?.let { "${it.toInt()} °C" },
            st.fanPercent?.let { if (st.fanFailSafe) "Fan $it % (safe: no temperature)" else "Fan $it %" }
        ) else emptyList()
        val overlayLine = if (overlayPart) "Overlay $overlays · size ${cfg.overlayScale}% · opacity ${cfg.overlayOpacity}%" else null
        val text = (live + listOfNotNull(overlayLine)).joinToString(" · ")
            // Update 201: this said "Clock limits held against the system's boosts" whatever happened — also on Stock, and
            // while (before update 201) only the little cores were really capped. Now a cap that didn't hold says so.
            .ifEmpty {
                when {
                    !powerPart -> "Overlays ready"
                    st.note != null -> st.note
                    tuner && Tuner.limitOn -> "Limits set · put back when the handheld resets them"
                    else -> "The handheld's own clocks"
                }
            }
        val b = NotificationCompat.Builder(context, channel)
            .setSmallIcon(com.shelf.launcher.R.drawable.ic_stat_voltcap)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                listOfNotNull(
                    if (powerPart) "Power: $powerLabel" + (if (live.isNotEmpty()) " · " + live.joinToString(" · ") else "") else null,
                    if (powerPart) st.let { tdpHint(it) } else null,
                    overlayLine
                ).joinToString("\n").ifEmpty { text }
            ))
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            // A tap opens the in-game panel: which overlays show, size, opacity, moving them, power.
            .setContentIntent(
                PendingIntent.getActivity(
                    context, 9,
                    Intent(context, com.shelf.launcher.ui.OverlayControlActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setSubText("Tap for the overlay panel")
        // Three buttons at most (what Android shows): Size and Opacity for the overlays, Power for the tuner.
        if (overlayPart) {
            b.addAction(action(context, "size", "Size ${cfg.overlayScale}%", 1))
            b.addAction(action(context, "opacity", "Opacity ${cfg.overlayOpacity}%", 2))
        }
        if (powerPart && tuner && powerLabel != null) b.addAction(action(context, "power", "Power: $powerLabel", 3))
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

    /** Foreground with the shared notification (from either service). False if Android refuses. */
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
            val plain = NotificationCompat.Builder(service, if (tunerOn) CHANNEL_POWER else CHANNEL_OVERLAY)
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
        if (!overlayOn && !tunerOn) return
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
            // (782: the active game's profile / this session / device-wide - Tuner.perfAction, with its feedback.)
            "power" -> if (Tuner.supported) perfPress(context, Tuner.PerfControl.POWER_CYCLE)
        }
        // The Quick Settings tiles show the new state next time the shade opens.
        if (Build.VERSION.SDK_INT >= 24) runCatching {
            android.service.quicksettings.TileService.requestListeningState(context, android.content.ComponentName(context, TunerTileService::class.java))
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
        // Tuner changes are root calls: off the main thread.
        Thread {
            try { GameNotification.handle(context.applicationContext, intent.getStringExtra(GameNotification.EXTRA_WHAT)) }
            finally { pending.finish() }
        }.start()
    }
}

/**
 * (682bd) The power line of the in-game notification, each source said apart: the mode, the SAVED underclock (your own pick -
 * Off included - or "(with power)", with AutoTDP's live step), then what is temporary - the heat guard's cut and the handheld's
 * own thermal limit - and whose profile runs ("Game profile", "App profile", "PS2 profile", "Device-wide"). A temporary
 * restriction never reads as a change to the profile.
 */
internal fun powerLine(
    p: TuneProfile, liveUc: Underclock?, heatCut: Int, kind: TuneSource, sourceName: String, vendorThrottle: Boolean = false,
    /** (780) AutoTDP's live level (1 = the profile's own caps). */
    level: Float = 1f
): String =
    listOfNotNull(
        // (780, AutoTDP practical audit: with AutoTDP on, a tier below Max still caps everything AutoTDP does - it was hidden, and
        // "AutoTDP Balanced" read like the Balanced tier. Max / Stock add no cap of their own, so they stay unnamed.)
        if (p.autoTdp) (if (p.tier != PowerTier.OFF && p.tier != PowerTier.MAX) "${p.tier.label} tier + " else "") + "AutoTDP ${p.autoMode.label}"
        else p.tier.label,
        // (780: the power target and AutoTDP's own live reduction, both caps in force, were never shown.)
        "Power ${p.powerTarget.coerceIn(30, 100)} %".takeIf { p.powerTarget < 100 },
        "AutoTDP −${((1f - level) * 100f).roundToInt()} % now".takeIf { p.autoTdp && level < 0.995f },
        p.underclockPart(liveUc),
        "Heat guard −$heatCut % for now".takeIf { heatCut > 0 },
        "Handheld's own thermal limit".takeIf { vendorThrottle },
        if (kind == TuneSource.CONSOLE) sourceName else kind.label
    ).joinToString(" · ")

/**
 * 781 (owner: "Display a clear hint when Efficient mode or an explicit power target is preventing a game from reaching its FPS
 * target ... do not automatically change the user's chosen mode"): the hint for [st], or null. Only what the player chose and can
 * change: the style's power budget holding the clocks down right now, or AutoTDP at the ceiling of a power target under 100 %.
 * Never a hint for the heat guard (it is temporary, said apart) or for a game simply holding its target.
 */
internal fun tdpHint(st: TunerStatus): String? {
    val p = st.profile
    if (!p.autoTdp || st.sleeping || st.fps == null) return null
    val w = p.autoMode.ceilingW.toInt()
    return when {
        st.budgetOver && p.autoMode == AutoTdpMode.EFFICIENT ->
            "Efficient's $w W budget is holding this game below its full speed - Balanced suits demanding games (PS2, GameCube, Switch)."
        st.budgetOver && p.autoMode == AutoTdpMode.BALANCED -> "Balanced's $w W budget is holding this game below its full speed - Smooth allows more."
        st.budgetOver -> "Smooth's $w W budget is holding this game below its full speed (on battery)."
        p.powerTarget < 100 && st.level >= 0.97f ->
            "AutoTDP is at the ceiling of the ${p.powerTarget} % power target - raise the power target if this game needs more."
        else -> null
    }
}

/**
 * 782: a performance control's press from outside Voltcap's own screens (Quick Settings tiles, the notification, the overlay) -
 * Tuner.perfAction, then a toast naming the profile it changed and whether saved or for this session only. Any thread.
 */
internal fun perfPress(context: Context, c: Tuner.PerfControl): Tuner.PerfChange? {
    val change = runCatching { Tuner.perfAction(context, c) }.getOrNull() ?: return null
    android.os.Handler(android.os.Looper.getMainLooper()).post {
        runCatching { android.widget.Toast.makeText(context.applicationContext, change.message, android.widget.Toast.LENGTH_LONG).show() }
    }
    return change
}

/** 782: the profile every performance control shows - the one Tuner applied (the device-wide one before it has applied any). */
internal fun perfShown(context: Context): TuneProfile = Tuner.status.value.let { if (it.supported) it.profile else TuneStore(context).global() }

/** 782: whose profile a press would change, short, for tiles and chips ("Doom", "this session", "device-wide"). */
internal fun perfScopeShort(): String = when {
    !Tuner.gameRunning -> "device-wide"
    Tuner.status.value.sessionOnly || Tuner.perfTarget().startsWith("this session") -> "this session"
    else -> "this game"
}
