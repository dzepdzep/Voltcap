package com.shelf.launcher.ui

import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * The R1 panel's home / library / game tiles and helpers (QuickSettings.kt shows them): the home layout, the
 * carousel look, the theme, rescan, scrape missing art, the game's power profile, the battery, the brightness and
 * volume sliders, the two pages (L1 / R1) and "hold a tile for its settings".
 */

/** What the R1 panel needs from the home screen (LauncherScreen builds it). */
class R1Home(
    val appearance: AppearanceSettings,
    val setAppearance: (AppearanceSettings) -> Unit,
    /** Theme in use and switching to another. */
    val themeName: String,
    val themeAction: (() -> Unit)?,
    /** Update 122: the theme in use (its AppTheme name), for the Colours tile; null hides it. */
    val themeKey: String? = null,
    /** Rescan every ROM folder and the apps; true while a scan runs. */
    val scanning: Boolean,
    val onRescan: () -> Unit,
    /** Missing artwork: (done, total) while it runs (total 0 = idle). */
    val scrapeDone: Int, val scrapeTotal: Int,
    val onScrapeMissing: () -> Unit,
    /** The game you're on (key, name, platform, console name), for its power profile; null = none. */
    val gameKey: String?, val gameName: String?, val gamePlatform: String?, val gameConsole: String?,
    /** The other games of that console (for "Copy to all"). */
    val consoleSiblings: () -> List<String>,
    /** Opens Voltcap's settings at a setting's place (its label in the settings search), else at [section]. */
    val openSettingsAt: (section: String?, label: String?) -> Unit,
    /** The achievements progress bar on the wide capsule: is the badge beside the title, and flip that. */
    val badgeNextToTitle: Boolean = false,
    val onToggleBadgePlacement: () -> Unit = {}
)

/** The two pages of tiles (L1 / R1 flip them while the panel is open). */
internal object R1Pages {
    var page by mutableStateOf(0)
    /** QuickSettingsCard is on screen (only then do L1 / R1 flip pages). */
    var active = false
    /** Set by a shoulder press: the page's first tile takes the focus. */
    var focusAfterFlip by mutableStateOf(0)

    /** 833 (D598): puts the focus on the page's first tile (set by the tiles while they are on screen); false = it didn't take it. */
    var toFirstTile: (() -> Boolean)? = null
    /** Counts the D-pad presses that lit it: the tiles' own tries stop then, so they never pull the focus back from where you went. */
    var litByKey = 0

    fun flip(step: Int) {
        page = (page + step).mod(2)
        focusAfterFlip++
    }

    /** Tiles that belong on the Device page (the handheld's own switches, power, battery, Android). */
    fun onDevicePage(id: String): Boolean =
        id.startsWith("dev_") || id in setOf("mixer", "battery", "batterywatch", "profile", "settings", "navbar", "fps")
}

/** Where holding a tile goes: a setting's label in the settings search (or a section), or Android's own screen. */
internal sealed class R1Target {
    class Voltcap(val section: String?, val label: String?) : R1Target()
    class Android(val action: String) : R1Target()
}

/** Holding tile [id] opens this (null = nothing, or the tile has its own hold action). */
internal fun r1HoldTarget(id: String): R1Target? = when {
    id == "wifi" -> R1Target.Android(Settings.ACTION_WIFI_SETTINGS)
    id == "bt" -> R1Target.Android(Settings.ACTION_BLUETOOTH_SETTINGS)
    id == "dnd" -> R1Target.Android("android.settings.ZEN_MODE_SETTINGS")
    id == "lights" -> R1Target.Voltcap("Theme", "Controller lights")
    id == "music" -> R1Target.Voltcap("Home", "Music player")
    id == "saves" -> R1Target.Voltcap("Sync", "Google Drive")
    id == "dual" -> R1Target.Voltcap("Screens", null)
    id == "navbar" -> R1Target.Voltcap("Device", "Hide navigation bar")
    id == "sort" -> R1Target.Voltcap("Library", "Sort games by")
    id == "rowpos" -> R1Target.Voltcap("Home", "Where the row sits")
    id == "romm" -> R1Target.Voltcap("Accounts", "RomM (download games from your RomM server)")
    id == "gamelook" || id == "media" || id == "badges" -> R1Target.Voltcap("Game look", "Game look")
    id == "outline" -> R1Target.Voltcap("Game look", "Coloured frame") // (Update 325)
    // 831: these did nothing when held - now their own place in Settings, like the tiles around them.
    id == "corners" -> R1Target.Voltcap("Game look", "Corners")
    id == "headertight" -> R1Target.Voltcap("Home", "Game header")
    id == "crosscut" -> R1Target.Voltcap("Home", "Cross menu options")
    id == "batterywatch" -> R1Target.Voltcap("Device", "Battery watcher")
    id == "layout" -> R1Target.Voltcap("Home", "Home layout")
    id == "carousel" -> R1Target.Voltcap("Home", "Carousel look")
    id == "theme" -> R1Target.Voltcap("Theme", "Themes")
    id == "easysee" -> R1Target.Voltcap("Theme", "Easy to see")
    id == "colors" -> R1Target.Voltcap("Theme", "Colours follow (theme, game or music)")
    id == "rescan" -> R1Target.Voltcap("Library", "Your games")
    id == "scrape" -> R1Target.Voltcap("Metadata", "Artwork source")
    id == "profile" -> R1Target.Voltcap("Performance", "Performance tuner")
    id == "mixer" -> R1Target.Voltcap("Music & sound", null)
    id == "settings" -> R1Target.Voltcap(null, null)
    id == "dev_AIRPLANE" -> R1Target.Android(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    id == "dev_REFRESH_RATE" -> R1Target.Android(Settings.ACTION_DISPLAY_SETTINGS)
    id == "dev_CONTROLLER_STYLE" || id == "dev_FLOATING_BUTTON" -> R1Target.Voltcap("Controls", null)
    id.startsWith("dev_") -> R1Target.Voltcap("Performance", null)
    else -> null
}

internal fun openAndroidScreen(context: Context, action: String) {
    runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }
}

// ---- Battery ----

/** Percent, charging, and the time left (to empty, or to full while charging) when Android / the gauge can tell. */
internal class BatteryNow(val percent: Int, val charging: Boolean, val minutesLeft: Int?)

internal fun readBattery(context: Context): BatteryNow {
    val sticky = runCatching { context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }.getOrNull()
    val level = sticky?.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = sticky?.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100) ?: 100
    val status = sticky?.getIntExtra(android.os.BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == android.os.BatteryManager.BATTERY_STATUS_CHARGING || status == android.os.BatteryManager.BATTERY_STATUS_FULL
    val percent = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 0
    val bm = context.getSystemService(Context.BATTERY_SERVICE) as? android.os.BatteryManager
    val minutes: Int? = runCatching {
        if (bm == null) return@runCatching null
        if (charging) {
            if (android.os.Build.VERSION.SDK_INT >= 28) bm.computeChargeTimeRemaining().takeIf { it > 0 }?.let { (it / 60_000L).toInt() } else null
        } else {
            // What's left in the battery over what flows out now (µAh / µA = hours).
            val left = bm.getLongProperty(android.os.BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
            val now = kotlin.math.abs(bm.getLongProperty(android.os.BatteryManager.BATTERY_PROPERTY_CURRENT_NOW))
            // Some gauges report mA instead of µA: anything under 5 is no reading at all.
            val draw = if (now in 5..5_000) now * 1000 else now
            if (left > 0 && draw > 1_000) ((left.toDouble() / draw) * 60).toInt().takeIf { it in 1..(60 * 48) } else null
        }
    }.getOrNull()
    return BatteryNow(percent, charging, minutes)
}

internal fun minutesLabel(m: Int): String = if (m >= 60) "${m / 60}h ${m % 60}m" else "${m}m"

/** Holding the battery tile: the charge controls in one place (80 % limit, charge bypass) and Android's battery page. */
@Composable
internal fun BatteryChargePopup(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var refresh by remember { mutableStateOf(0) }
    val battery = remember(refresh) { readBattery(context) }
    // Root / sysfs reads: off the main thread.
    val charge by androidx.compose.runtime.produceState<Triple<Boolean, Boolean, String>?>(null, refresh) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                Triple(
                    com.shelf.launcher.device.ChargeLimiter.supported(context),
                    com.shelf.launcher.device.ChargeLimiter.isOn(context),
                    com.shelf.launcher.device.ChargeLimiter.currentStatus(context).label
                )
            }.getOrNull()
        }
    }
    val bypass by androidx.compose.runtime.produceState<com.shelf.launcher.device.ControlState?>(null, refresh) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (com.shelf.launcher.device.DeviceControl.BYPASS_CHARGING in com.shelf.launcher.device.DeviceControls.available(context))
                    com.shelf.launcher.device.DeviceControls.read(context, com.shelf.launcher.device.DeviceControl.BYPASS_CHARGING)
                else null
            }.getOrNull()
        }
    }
    val limitSupported = charge?.first == true
    val limitOn = charge?.second == true
    val statusLabel = charge?.third.orEmpty()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    ShelfDialog(
        icon = Icons.Filled.BatteryChargingFull, title = "Battery & charging",
        subtitle = "${battery.percent}%" + (battery.minutesLeft?.let { " · " + minutesLabel(it) + if (battery.charging) " to full" else " left" } ?: "") +
            if (battery.charging) " · charging" else "",
        onDismiss = onDismiss
    ) {
        if (limitSupported) {
            SwitchRow(
                Icons.Filled.BatteryChargingFull, "80 % charge limit",
                "Stops charging at 80 % to spare the battery." + (if (statusLabel.isNotEmpty()) " Now: $statusLabel." else ""),
                limitOn, { on ->
                    scope.launch {
                        withContext(Dispatchers.IO) { runCatching { com.shelf.launcher.device.ChargeLimiter.setOn(context, on) } }
                        refresh++
                    }
                }
            )
        } else if (charge != null) MutedNote("This handheld's charge limit can't be switched from Voltcap.")
        val bp = bypass
        if (bp != null) {
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                Icons.Filled.Speed, "Charge bypass",
                "Plugged in, the handheld runs from the charger and leaves the battery alone (less heat while playing).",
                bp.on, {
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            runCatching { com.shelf.launcher.device.DeviceControls.next(context, com.shelf.launcher.device.DeviceControl.BYPASS_CHARGING) }
                        }
                        refresh++
                    }
                }
            )
        }
        Spacer(Modifier.height(10.dp))
        ChipFlow {
            Chip("Android battery settings", accent = false) { openAndroidScreen(context, Intent.ACTION_POWER_USAGE_SUMMARY) }
        }
    }
}

/** The game's power profile (own / console / device-wide), short, for the tile: "Own · Balanced". */
internal fun r1ProfileLabel(context: Context, key: String, platform: String?): String {
    val store = com.shelf.launcher.device.tune.TuneStore(context)
    val own = store.forKey(key)
    val cons = platform?.takeIf { it.isNotBlank() && store.consoleProfiles }?.let { store.forKey("plat:$it") }
    val p = own ?: cons ?: store.global()
    val where = when { own != null -> "Own"; cons != null -> "Console"; else -> "Device" }
    return where + " · " + p.tier.label
}

/** Pressing the power tile: the game's performance profile right in the panel (the same card as in its game settings). */
@Composable
internal fun GameProfilePopup(home: R1Home, onDismiss: () -> Unit) {
    val key = home.gameKey ?: return
    ShelfDialog(
        icon = Icons.Filled.Speed, title = "Power for " + (home.gameName ?: "this game"),
        subtitle = "Set when the game starts, put back when you return to Voltcap.",
        onDismiss = onDismiss, maxContentHeightFraction = 0.75f
    ) {
        GamePerformanceProfile(key, home.gameName.orEmpty(), home.gamePlatform, home.gameConsole, home.consoleSiblings)
    }
}

// ---- Sliders ----

/**
 * A slim slider for the top of the panel: icon, bar, value. Tap or drag the bar; with the D-pad, ◀ ▶ change it by
 * [step] while it has the focus.
 */
@Composable
internal fun QuickSlider(
    icon: ImageVector, percent: Int, onSet: (Int) -> Unit, step: Int = 10, label: String = "$percent%",
    /** ◀ ▶ as a step down / up (−1 / +1) instead of [step] %, e.g. one real volume step (update 119). */
    onKeyStep: ((Int) -> Unit)? = null
) {
    var widthPx by remember { mutableStateOf(1) }
    val latest = androidx.compose.runtime.rememberUpdatedState(onSet)
    val keyStep = androidx.compose.runtime.rememberUpdatedState(onKeyStep)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(uiRounded(10.dp))
            .shelfFocusable(uiRounded(10.dp))
            .onKeyEvent { e ->
                if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (e.key) {
                    Key.DirectionLeft -> { keyStep.value?.invoke(-1) ?: latest.value((percent - step).coerceIn(0, 100)); true }
                    Key.DirectionRight -> { keyStep.value?.invoke(1) ?: latest.value((percent + step).coerceIn(0, 100)); true }
                    else -> false
                }
            }
            .height(28.dp)
            .padding(start = 6.dp, end = 8.dp), // (831: the sign and the value stood on the focus outline)
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = ShelfTheme.colors.textPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .weight(1f)
                .height(24.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
                .pointerInput(Unit) {
                    detectTapGestures { o -> latest.value((o.x / widthPx * 100).toInt().coerceIn(0, 100)) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        latest.value((change.position.x / widthPx * 100).toInt().coerceIn(0, 100))
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(Modifier.fillMaxWidth().height(if (VoltUi.on) 6.dp else 4.dp).clip(uiRounded(3.dp)).background(inkTint(0.12f))) {
                Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight().background(ShelfTheme.accent))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(label, color = ShelfTheme.textMuted, fontSize = 12.sp, modifier = Modifier.width(38.dp), textAlign = TextAlign.End)
    }
}

/** Media volume, 0–100 %. */
internal fun mediaVolumePercent(context: Context): Int = runCatching {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
    val max = am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    // (Update 119: rounded, the same way it's set, so a value never reads back lower than it was set.)
    Math.round(am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) * 100f / max)
}.getOrDefault(50)

/**
 * Sets the media volume to the system's step nearest [percent] and returns the percent that step really is (what
 * the bar should show). Update 119: Android has only so many volume steps (15 on many devices): the bar showed the
 * value asked for (93 %), then the step it really landed on (90 %) — it "jumped back". Now it shows the real value.
 */
internal fun setMediaVolumePercent(context: Context, percent: Int): Int = runCatching {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
    val max = am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val step = Math.round(percent.coerceIn(0, 100) / 100f * max)
    am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, step, 0)
    Math.round(step * 100f / max)
}.getOrDefault(percent)

/** Update 119: the media volume one real step up ([dir] 1) or down (−1); returns its percent. */
internal fun stepMediaVolume(context: Context, dir: Int): Int = runCatching {
    val am = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
    val max = am.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val step = (am.getStreamVolume(android.media.AudioManager.STREAM_MUSIC) + dir).coerceIn(0, max)
    am.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, step, 0)
    Math.round(step * 100f / max)
}.getOrDefault(mediaVolumePercent(context))


/**
 * Update 490 (R0, owner-approved): the saved R1 order stays as it is. A tile id the saved order doesn't have yet (a new
 * tile, or one this layout builds and the order never saw) goes after every saved tile, so it lands in More on its page;
 * nothing saved moves and the hidden set is not touched (the caller filters by it). With no saved order (a fresh install,
 * never arranged) the tiles keep the order they're built in.
 * (Update 325 put a new tile right after the tile it's built beside — that pushed the owner's own tiles along.)
 */
internal fun r1Order(saved: List<String>, built: List<String>): List<String> {
    // (Update 491, R0 on the Thor: with no saved order the tiles new since 490 still go last, so every older tile keeps the
    // exact place it had — nothing is written, a fresh install shows the old tiles as before and the new ones after them.)
    if (saved.isEmpty()) return built.filter { it !in R1_APPENDED } + built.filter { it in R1_APPENDED }
    val have = built.toSet()
    val kept = saved.distinct().filter { it in have }
    val keptSet = kept.toSet()
    return kept + built.filter { it !in keptSet }
}

/**
 * Update 490 (R2, owner-approved): the Game spacing tile. The five layouts with a spacing of their own, each with the very
 * pref and range its Settings slider writes (Voltcap row 50–300 %, the others 50–250 %); every other layout: none (no tile).
 * Game size and the carousel's spacing stay separate controls.
 */
/** Update 491 (R0): tiles added after the owner's arrangement existed — always after the older tiles, in More. */
internal val R1_APPENDED = listOf("layoutopts", "spacing", "focuspos", "dev_HEAT_GUARD") // (723a: Focus position; 682bd: Heat guard)

internal object R1Spacing {
    fun prefFor(l: com.shelf.launcher.data.HomeLayout): com.shelf.launcher.data.Features.IntPref? = when (l) {
        com.shelf.launcher.data.HomeLayout.CLASSIC -> com.shelf.launcher.data.Features.rowSpacing
        com.shelf.launcher.data.HomeLayout.TILES -> com.shelf.launcher.data.Features.tilesSpacing
        com.shelf.launcher.data.HomeLayout.SHELF -> com.shelf.launcher.data.Features.shelfSpacing
        com.shelf.launcher.data.HomeLayout.COVERDETAILS -> com.shelf.launcher.data.Features.cdSpacing
        com.shelf.launcher.data.HomeLayout.STACKS -> com.shelf.launcher.data.Features.stacksSpacing
        com.shelf.launcher.data.HomeLayout.GRID -> com.shelf.launcher.data.Features.gridSpacing
        com.shelf.launcher.data.HomeLayout.HERO_TILES -> com.shelf.launcher.data.Features.heroTilesSpacing
        com.shelf.launcher.data.HomeLayout.CINEMA -> com.shelf.launcher.data.Features.cnSpacing
        // Batch 520 (K1): the layouts whose own Spacing slider is already a percentage of today's room (100 % = as it was)
        // get the R1 tile and its slider too — the same pref and range as their own options, nothing new stored.
        com.shelf.launcher.data.HomeLayout.CASEFLOW -> com.shelf.launcher.data.Features.cfSpacing
        com.shelf.launcher.data.HomeLayout.BOX -> com.shelf.launcher.data.Features.boxSpacing
        com.shelf.launcher.data.HomeLayout.STORAGE -> com.shelf.launcher.data.Features.stSpacing
        com.shelf.launcher.data.HomeLayout.FILESELECT -> com.shelf.launcher.data.Features.fsSpacing
        else -> null
    }
    /** The slider's range for [l] — the same as that layout's own Spacing slider. */
    fun minFor(l: com.shelf.launcher.data.HomeLayout): Int = when (l) {
        com.shelf.launcher.data.HomeLayout.CASEFLOW, com.shelf.launcher.data.HomeLayout.STORAGE, com.shelf.launcher.data.HomeLayout.FILESELECT -> 60
        com.shelf.launcher.data.HomeLayout.BOX -> 70
        else -> MIN
    }
    fun maxFor(l: com.shelf.launcher.data.HomeLayout): Int = when (l) {
        com.shelf.launcher.data.HomeLayout.CLASSIC -> 300
        com.shelf.launcher.data.HomeLayout.CASEFLOW -> 160
        com.shelf.launcher.data.HomeLayout.BOX, com.shelf.launcher.data.HomeLayout.STORAGE, com.shelf.launcher.data.HomeLayout.FILESELECT -> 150
        else -> 250
    }
    const val MIN = 50
    /** Tap: the next step (a value between steps goes to the next one up), round to the first. */
    val STEPS = listOf(80, 100, 120, 150)
    fun next(now: Int): Int = STEPS.firstOrNull { it > now + 2 } ?: STEPS.first()
    fun label(v: Int): String = when { v < 93 -> "Tight"; v > 135 -> "Wide"; v > 107 -> "Roomy"; else -> "Normal" }
}

/**
 * 682bd: holding the R1 heat guard tile - on / off, Gentle / Balanced / Aggressive, the limit, and what it is doing now (the
 * temporary cut, the smoothed reading, the handheld's own thermal limit) - kept apart from any profile.
 */
@Composable
internal fun HeatGuardPopup(onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember { com.shelf.launcher.device.tune.TuneStore(context) }
    var on by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(store.heatGuard) }
    var preset by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(store.heatGuardPreset) }
    var limit by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(store.heatGuardC) }
    val st by com.shelf.launcher.device.tune.Tuner.status.collectAsState()
    fun changed() = com.shelf.launcher.device.tune.Tuner.profileChanged(context, null)
    ShelfDialog(
        icon = androidx.compose.material.icons.Icons.Filled.Thermostat, title = "Heat guard",
        subtitle = "Temporary: lowers Voltcap's own speed caps while a game runs hot. Your profiles stay as they are.",
        onDismiss = onDismiss, maxContentHeightFraction = 0.75f
    ) {
        // (owner 26 Nov: the active restriction is seen at once, near the top - never only after scrolling, at any text size)
        MutedNote(
            when {
                !on -> "Off: only the handheld's own thermal protection acts."
                st.heatBlind -> "Now: no chip temperature can be read, so the heat guard can't act" +
                    (if (st.heatCut > 0) " (it keeps its −${st.heatCut} % until it reads one)" else "") + ". The handheld's own thermal protection still applies."
                st.heatCut > 0 -> "Now: −${st.heatCut} % on the speed caps" + (st.heatC?.let { " (about ${it.toInt()} °C)" } ?: "") + " - comes back once it cools."
                st.source == "Device" -> "Now: waiting for a game (it acts only while one runs)."
                else -> "Now: not restricting" + (st.heatC?.let { " (about ${it.toInt()} °C)" } ?: "") + "."
            } + if (st.vendorThrottle) " The handheld's own thermal limit is holding the clocks lower right now." else ""
        )
        Spacer(Modifier.height(8.dp))
        SwitchRow(androidx.compose.material.icons.Icons.Filled.Thermostat, "Heat guard", if (on) "On" else "Off", on,
            onChange = { on = it; store.heatGuard = it; changed() })
        if (on) HeatGuardChoices(preset, limit, { preset = it; store.heatGuardPreset = it; changed() }, { limit = it; store.heatGuardC = it; changed() })
    }
}

/** (782) The R1 device tiles that are performance controls - they go through Tuner.perfAction. */
internal fun perfControlOf(c: com.shelf.launcher.device.DeviceControl): com.shelf.launcher.device.tune.Tuner.PerfControl? = when (c) {
    com.shelf.launcher.device.DeviceControl.CPU_CAP -> com.shelf.launcher.device.tune.Tuner.PerfControl.TIER
    com.shelf.launcher.device.DeviceControl.AUTO_TDP -> com.shelf.launcher.device.tune.Tuner.PerfControl.AUTO_TDP
    com.shelf.launcher.device.DeviceControl.UNDERCLOCK -> com.shelf.launcher.device.tune.Tuner.PerfControl.UNDERCLOCK
    else -> null
}

/**
 * 781 / 782 (owner: "Provide 'Save for this game', Undo, and clear feedback identifying the affected profile and whether changes
 * are temporary or saved"): holding an R1 performance tile (Power, Underclock, AutoTDP) - which profile a press changes right now
 * (Tuner.perfTarget), what [control] is set to, the power hint, the last change, then Next / Undo / Save for this game. Everything
 * here reads Tuner.status - the profile in charge - so what is shown and what a press changes always agree.
 */
@Composable
internal fun PerfScopePopup(control: com.shelf.launcher.device.tune.Tuner.PerfControl, onDismiss: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val st by com.shelf.launcher.device.tune.Tuner.status.collectAsState()
    var tick by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val T = com.shelf.launcher.device.tune.Tuner
    val title = when (control) {
        com.shelf.launcher.device.tune.Tuner.PerfControl.TIER -> "Power"
        com.shelf.launcher.device.tune.Tuner.PerfControl.UNDERCLOCK -> "Underclock"
        else -> "AutoTDP"
    }
    ShelfDialog(
        icon = androidx.compose.material.icons.Icons.Filled.Speed, title = title,
        subtitle = androidx.compose.runtime.key(tick) { "A press changes " + T.perfTarget() + "." },
        onDismiss = onDismiss, maxContentHeightFraction = 0.75f
    ) {
        androidx.compose.runtime.key(tick) {
            val p = st.profile
            MutedNote("Now: " + T.perfState(control, p) +
                (if (control == com.shelf.launcher.device.tune.Tuner.PerfControl.AUTO_TDP && p.autoTdp && st.level < 0.995f) ", −${((1f - st.level) * 100f).toInt()} % right now" else "") +
                (T.lastPerfChange?.let { " · last change: ${it.message.substringBefore(" · save or undo")}" } ?: ""))
            com.shelf.launcher.device.tune.tdpHint(st)?.let { Spacer(Modifier.height(6.dp)); MutedNote(it) }
            Spacer(Modifier.height(8.dp))
            MenuRow(androidx.compose.material.icons.Icons.Filled.Speed, "Next", when (control) {
                com.shelf.launcher.device.tune.Tuner.PerfControl.TIER -> "Stock, Max, Balanced, Power saving, Eco"
                com.shelf.launcher.device.tune.Tuner.PerfControl.UNDERCLOCK -> "With power, Off, Light, Medium, Heavy"
                else -> "Off, Efficient, Balanced, Smooth"
            }, focusFirst = true) { T.perfAction(context, control); tick++ }
            if (T.canUndoPerf) MenuRow(androidx.compose.material.icons.Icons.AutoMirrored.Filled.Undo, "Undo the last change", null) {
                T.undoPerf(context); tick++
            }
            if (T.canSaveSessionPerf) MenuRow(androidx.compose.material.icons.Icons.Filled.Save, "Save for this game",
                "Keeps what runs now as the game's own profile - later changes to the profile it inherits won't reach it") { T.saveSessionPerfForGame(context); tick++ }
        }
    }
}
