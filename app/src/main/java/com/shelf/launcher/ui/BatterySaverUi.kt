package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Speed
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import com.shelf.launcher.data.BatterySaver
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.ShelfTheme

/*
 * Update 187: the battery saver's home-screen side (BatterySaver.kt): the battery listener, the settings (Settings ›
 * Device › Battery saver, also in the R1 tile's popup) and the one-time note about it.
 */

/** Keeps [BatterySaver] told about the battery while the home screen is on screen (placed once, AmbientEffects). */
@Composable
internal fun BatterySaverDriver() {
    val context = LocalContext.current
    val resumed = rememberIsResumed()
    DisposableEffect(resumed) {
        if (!resumed) return@DisposableEffect onDispose { }
        BatterySaver.ensure(context)
        fun read(i: Intent) {
            val level = i.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
            val scale = i.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val plugged = i.getIntExtra(android.os.BatteryManager.EXTRA_PLUGGED, 0) != 0
            if (level >= 0) BatterySaver.onBattery(level * 100 / scale, plugged)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) { i?.let { runCatching { read(it) } } }
        }
        // (The sticky battery intent comes back at once: the level is known without waiting for a change.)
        runCatching { context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let { read(it) } }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    // Moving pictures aren't Compose: told on every change (a setting too).
    val resting = BatterySaver.resting
    LaunchedEffect(resting) { BatterySaver.sync() }
}

/** The settings (Settings › Device › Battery saver; the R1 Battery saver tile's popup). */
@Composable
internal fun BatterySaverSettings() {
    LongNote(
        "Low battery: below the level set here (not plugged in) the theme animation holds still, covers stop moving, " +
            "video clips wait and the card effects rest. Moving through your games stays as it is, and plugged in " +
            "everything comes back. Games are never slowed down."
    )
    Spacer(Modifier.height(6.dp))
    val now = BatterySaver.reason() ?: ("Not saving now · battery ${BatterySaver.level} %" + if (BatterySaver.plugged) ", plugged in" else "")
    Text(now, color = if (BatterySaver.resting) ShelfTheme.accent else ShelfTheme.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    StyleChoice("Save battery", BatterySaver.Mode.values(), Features.saverMode.state.value, { it.label }) { Features.saverMode.value = it }
    if (Features.saverMode.state.value == BatterySaver.Mode.AUTO) {
        StyleChoice("Below", arrayOf(10, 15, 20, 25, 30), Features.saverLowAt.state.value, { "$it %" }) { Features.saverLowAt.value = it }
        SwitchRow(
            Icons.Filled.BatterySaver, "Also with Android's Battery Saver",
            "While Android's own Battery Saver is on, Voltcap saves too, whatever the level.",
            Features.saverFollowSystem.state.value, { Features.saverFollowSystem.value = it }
        )
    }
    // (Update 321) The long idle rest.
    StyleChoice(
        "Rest when nobody's using it", arrayOf(0, 5, 10, 30, 60), Features.idleRestMin.state.value,
        { if (it == 0) "Never" else "After $it min" }
    ) { Features.idleRestMin.value = it }
    MutedNote("After that long without a press or a touch, the background clip stops and the theme's animation holds a still frame, on both screens. The first press brings everything back.")
    FormGap(10f)
    SwitchRow(
        Icons.Filled.BatterySaver, "Pause gameplay clips when idle",
        "The background clip holds its frame after 30 s without a press and plays on with the next one. Off: clips keep " +
            "looping (on a smaller handheld such as the RP Classic a looping clip keeps the graphics chip busy).",
        Features.clipIdlePause.state.value, { Features.clipIdlePause.value = it }
    )
    FormGap(8f)
    SwitchRow(
        Icons.Filled.SportsEsports, "Rest while you play",
        "On a two-screen handheld a game on one screen leaves Voltcap showing on the other. While a game you started " +
            "from Voltcap has the controller, Voltcap rests as if it were behind it: no animation, moving covers, video " +
            "clips, slideshows or timers. A touch on Voltcap's screen wakes it.",
        Features.saverAway.state.value, { Features.saverAway.value = it }
    )
    // Update 188: the second screen's dimming, here too (it's in Settings › Screens as well).
    if (SecondScreenShown.value) {
        Spacer(Modifier.height(8.dp))
        SecondDimSettings()
    }
}

/**
 * D3 (update 485): the second screen's own brightness, apart from the main screen's. Android lets an app set it only for its
 * own window there, so it holds while Voltcap's second-screen view is up (Settings › Screens).
 */
@Composable
internal fun SecondBrightnessChoice() {
    StyleChoice(
        "Second screen brightness", arrayOf(0, 10, 25, 50, 75, 100), Features.secondBrightness.state.value,
        { if (it == 0) "Same as main" else "$it %" }
    ) { Features.secondBrightness.value = it; SecondDim.settingsChanged() }
    MutedNote("While Voltcap's view is on the second screen; a game there uses the system brightness.")
}

/**
 * Update 188: when the second screen dims (SecondDim.kt): after how long unused, how dark, and the backlight.
 * (Settings › Screens › Dim the second screen, and Settings › Device › Battery saver.)
 */
@Composable
internal fun SecondDimSettings() {
    val after = Features.secondDimAfter.state.value
    val both = Features.screensTogether.state.value
    SwitchRow(
        Icons.Filled.BrightnessLow, "Both screens together",
        "Both dim, start the screensaver and wake up at the same moment. Off: only the second screen dims, and it goes by its own clock.",
        both, { Features.screensTogether.value = it; SecondDim.settingsChanged() }
    )
    StyleChoice(
        if (both) "Dim both screens after" else "Dim the second screen after", arrayOf(0, 30, 60, 120, 300), after,
        { when (it) { 0 -> "Never"; 30 -> "30 s"; 60 -> "1 min"; 120 -> "2 min"; else -> "5 min" } }
    ) { Features.secondDimAfter.value = it; SecondDim.settingsChanged() }
    if (after > 0) {
        StyleChoice(
            "How dark", arrayOf(30, 45, 60), Features.secondDimLevel.state.value,
            { when (it) { 30 -> "Light"; 45 -> "Medium"; else -> "Strong" } }
        ) { Features.secondDimLevel.value = it; SecondDim.settingsChanged() }
        SwitchRow(
            Icons.Filled.BrightnessLow, "Backlight down too",
            if (both) "While they're dimmed, the brightness goes down as well."
            else "While it's dimmed, the second screen's own brightness goes down as well (the main screen is untouched).",
            Features.secondDimBacklight.state.value, { Features.secondDimBacklight.value = it; SecondDim.settingsChanged() }
        )
    }
    if (both) MutedNote(
        "Nothing touched or pressed on either screen for that long, and both dim. Any press or touch lights both up again. " +
            "They stay lit while you read a guide or a manual, or have the full music player open with a song playing."
    ) else LongNote(
        "Nobody touching the second screen and nothing pressed in Voltcap for that long — also while a game runs on " +
            "the other screen — and it dims: the game's pictures go black-and-white, everything else stays in colour, " +
            "just darker, so you can still read and use it. Touch it to light it up again (that touch doesn't press anything)."
    )
}

/** The R1 tile's popup: the saver and, under it, the battery watcher. Fits the screen; Done always shows. */
@Composable
internal fun BatterySaverPopup(onDismiss: () -> Unit) {
    // (837: the frame every other window has.)
    ShelfDialog(
        icon = Icons.Filled.BatterySaver, title = "Battery saver", onDismiss = onDismiss, widthFraction = 0.9f,
        footer = { Chip("Done", onClick = onDismiss) }
    ) {
        BatterySaverSettings()
        Spacer(Modifier.height(12.dp))
        BatteryWatchCard()
    }
}

/**
 * The one-time note (first start, or the first start after this update): what the battery saver does and where its
 * settings are. Wide and short so it fits a handheld's screen; the buttons always show.
 */
@Composable
internal fun BatterySaverIntroDialog(onSettings: () -> Unit, onDismiss: () -> Unit) {
    // (837: the frame every other window has.)
    ShelfDialog(
        icon = Icons.Filled.BatterySaver, title = "Voltcap saves your battery", onDismiss = onDismiss, widthFraction = 0.8f,
        footer = {
            Chip("Settings", accent = false, onClick = onSettings)
            Chip("Got it", modifier = Modifier.initialFocus(), onClick = onDismiss)
        }
    ) {
                ReadStop()
                // (940: a picture and a line each, not one block of dots)
                saverPoints(Features.saverLowAt.value).forEach { (icon, what) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(icon, size = 30.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(what, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(4.dp))
                MutedNote("Settings › Device › Battery saver, or hold the Battery saver tile in R1.")
    }
}

/** 940: what the battery saver does, a picture each ([BatterySaverIntroDialog]). */
internal fun saverPoints(lowAt: Int): List<Pair<androidx.compose.ui.graphics.vector.ImageVector, String>> = listOf(
    Icons.Filled.SportsEsports to "While you play, Voltcap rests. Your saves still sync and artwork keeps downloading quietly.",
    Icons.Filled.Devices to "Two screens: the other one rests and dims too when nobody uses it. A touch lights it up again.",
    Icons.Filled.BatterySaver to "Below $lowAt % (not plugged in), or with Android's Battery Saver on, the moving background, covers and video clips hold still.",
    Icons.Filled.Speed to "Games are never slowed down."
)
