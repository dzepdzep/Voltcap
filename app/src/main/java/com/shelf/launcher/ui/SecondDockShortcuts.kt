package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.BuiltinShortcuts
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SecondPage
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * Update 193: Voltcap's own shortcuts in the second screen's dock (both looks), next to the apps — your L1 screens and
 * R1 tiles that work from there. Each one does its thing on the second screen: a screen with a second-screen page
 * opens as that page (Achievements, Music, Games, Magnifier); a switch (Lights, Overlay, Endless, Do not disturb…)
 * switches at once and says so in a small note there; Android's own Wi-Fi, Bluetooth and settings panels open on the
 * second screen. Nothing pops up on the main screen. Stored in the dock's list like an app ("voltcap:…").
 */
internal object SecondDockShortcuts {
    /** What can go in the dock (id, name), in the picker's order. */
    val entries: List<Pair<String, String>> = listOf(
        "voltcap:achievements" to "Achievements",
        "voltcap:music" to "Music",
        "voltcap:categories" to "Games",
        "voltcap:r1:magnifier" to "Magnifier",
        "voltcap:spotify" to "Play / pause music",
        "voltcap:explore" to "Explore",
        "voltcap:rediscover" to "Rediscover",
        "voltcap:r1:lights" to "Lights on / off",
        "voltcap:r1:fps" to "Overlay",
        "voltcap:r1:endless" to "Endless row",
        "voltcap:r1:navbar" to "Hide nav bar",
        "voltcap:r1:whoplays" to "Who is playing",
        "voltcap:r1:theme" to "Next theme",
        "voltcap:r1:saver" to "Battery saver",
        "voltcap:r1:rescan" to "Rescan library",
        "voltcap:r1:scrape" to "Missing art",
        "voltcap:r1:dnd" to "Do not disturb",
        "voltcap:r1:wifi" to "Wi-Fi",
        "voltcap:r1:bt" to "Bluetooth",
        "voltcap:r1:settings" to "Android settings",
        // Update 207: Voltcap's own screens, opened on the main screen from down here.
        "voltcap:saves" to "Save Vault",
        "voltcap:whattoplay" to "What to play",
        "voltcap:museum" to "Volt Museum",
        "voltcap:stats" to "Stats",
        "voltcap:calendar" to "Play calendar",
        "voltcap:search" to "Search",
        "voltcap:vsettings" to "Voltcap settings",
        "voltcap:screensaver" to "Screensaver"
    )

    /** Update 207: the shortcuts that open one of Voltcap's screens on the main screen (the rest work down here). */
    val opensOnMain: Set<String> = setOf("voltcap:saves", "voltcap:whattoplay", "voltcap:museum", "voltcap:stats", "voltcap:calendar", "voltcap:search", "voltcap:vsettings", "voltcap:screensaver")

    private val names = entries.toMap()

    fun isShortcut(id: String?): Boolean = id != null && id in names

    /** The page a shortcut opens on the second screen (null: it's a switch or an Android panel). */
    fun page(id: String?): SecondPage? = when (id) {
        "voltcap:achievements" -> SecondPage.ACHIEVEMENTS
        "voltcap:music" -> SecondPage.MUSIC
        "voltcap:categories" -> SecondPage.LIBRARY
        "voltcap:r1:magnifier" -> SecondPage.MAGNIFIER
        else -> null
    }

    /** The shortcut as a dock item (drawn with its own icon). */
    fun game(id: String): Game? = names[id]?.let { label ->
        Game(name = label, platform = "Voltcap", hue = (id.hashCode() and 0x7fffffff) % 360,
            sourceType = com.shelf.launcher.data.SourceType.APP, packageName = id)
    }

    fun all(): List<Game> = entries.mapNotNull { game(it.first) }

    private fun iconOf(id: String) = when (id) {
        "voltcap:r1:theme" -> androidx.compose.material.icons.Icons.Filled.Palette
        "voltcap:r1:saver" -> androidx.compose.material.icons.Icons.Filled.BatterySaver
        "voltcap:search" -> androidx.compose.material.icons.Icons.Filled.Search
        "voltcap:vsettings" -> androidx.compose.material.icons.Icons.Filled.Settings
        else -> builtinIcon(id)
    }

    /** A dock item's icon: an app's own, or a Voltcap shortcut's symbol on a round plate. */
    @Composable
    fun Icon(id: String?, modifier: Modifier) {
        // (Update 319: the dock's icon pack — every item one symbol in the theme's accent, nothing behind it.)
        val mono = com.shelf.launcher.data.Features.secondDockMono.state.value
        if (mono && BuiltinShortcuts.isBuiltin(id) && id != null) {
            Icon(iconOf(id), names[id], tint = ShelfTheme.accent, modifier = modifier.padding(4.dp))
        } else if (mono) {
            // (Update 321: rememberAppIcon follows the app's own style — Detail, Solid or its own colours.)
            val icon = rememberThemedAppIcon(id, IconSurface.SECOND_DOCK)
            if (icon != null) androidx.compose.foundation.Image(icon, null, contentScale = androidx.compose.ui.layout.ContentScale.Fit, modifier = modifier)
            else Box(modifier)
        } else if (BuiltinShortcuts.isBuiltin(id) && id != null) {
            Box(modifier.clip(CircleShape).background(ShelfTheme.accent.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                Icon(iconOf(id), names[id], tint = ShelfTheme.accent, modifier = Modifier.fillMaxSize().padding(7.dp))
            }
        } else PlainAppIcon(id, modifier)
    }
}

/**
 * What a tap on a Voltcap shortcut in that dock does (its pages aside), and the note it leaves there: a switch at once, Android's own panels on
 * the second screen, and Voltcap's own screens on the main one ([run]'s onMain). 906: beside a running app or game too (CompanionHub).
 */
internal object SecondDockActions {
    fun run(context: android.content.Context, vm: com.shelf.launcher.LauncherViewModel, state: com.shelf.launcher.LauncherUiState, id: String, onMain: (String) -> String?): String? {
        val f = com.shelf.launcher.data.Features
        fun onSecond(intent: android.content.Intent): Boolean {
            val d = com.shelf.launcher.data.ScreenPlacement.secondScreen(context)?.displayId
            return runCatching {
                context.startActivity(intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK), com.shelf.launcher.data.ScreenPlacement.optionsFor(d))
                true
            }.getOrDefault(false)
        }
        return when (id) {
            "voltcap:spotify" -> { MusicApps.playPause(context, state.nowPlaying?.isPlaying == true); null }
            "voltcap:explore" -> {
                f.exploreMode.value = !f.exploreMode.value
                if (f.exploreMode.value) "Explore on: the whole collection, shown equally" else "Explore off: Living Library highlights are back"
            }
            "voltcap:rediscover" -> { vm.setSpecialFilter(com.shelf.launcher.SpecialFilter.REDISCOVER); "Rediscover: games you haven't played in a while" }
            "voltcap:r1:lights" -> {
                if (!state.appearance.lightsEnabled) {
                    f.lightsHeldOff.value = false
                    vm.setAppearance(state.appearance.copy(lightsEnabled = true))
                    "Lights: Voltcap's colour"
                } else {
                    f.lightsHeldOff.value = !f.lightsHeldOff.value
                    if (f.lightsHeldOff.value) "Lights off" else "Lights on"
                }
            }
            "voltcap:r1:fps" -> {
                var label = "Off"
                com.shelf.launcher.data.perf.PerfSettings.update(context) { c ->
                    val now = when {
                        c.showDuringGames && c.musicDuringGames && c.raDuringGames -> "All"
                        !c.showDuringGames && !c.musicDuringGames && !c.raDuringGames -> "Off"
                        c.showDuringGames && !c.musicDuringGames && !c.raDuringGames -> "Stats"
                        !c.showDuringGames && c.musicDuringGames && !c.raDuringGames -> "Music"
                        !c.showDuringGames && !c.musicDuringGames && c.raDuringGames -> "Trophies"
                        else -> "Mixed"
                    }
                    val next = when (now) {
                        "Off" -> Triple(true, false, false)
                        "Stats" -> Triple(false, true, false)
                        "Music" -> Triple(false, false, true)
                        "Trophies" -> Triple(true, true, true)
                        else -> Triple(false, false, false)
                    }
                    label = when (next) {
                        Triple(true, false, false) -> "Stats"
                        Triple(false, true, false) -> "Music"
                        Triple(false, false, true) -> "Trophies"
                        Triple(true, true, true) -> "All"
                        else -> "Off"
                    }
                    c.copy(showDuringGames = next.first, musicDuringGames = next.second, raDuringGames = next.third)
                }
                PerfOverlayService.reconfigure(context)
                if (label == "Stats" && com.shelf.launcher.data.perf.PerfAutoSetup.possible) {
                    Thread { runCatching { com.shelf.launcher.data.perf.PerfAutoSetup.run(context.applicationContext) } }.start()
                }
                "Overlay over games: $label"
            }
            "voltcap:r1:endless" -> if (!endlessApplies(state.appearance.homeLayout)) "${state.appearance.homeLayout.label} has no Endless row" else {
                vm.setAppearance(state.appearance.copy(loopRow = !state.appearance.loopRow))
                if (!state.appearance.loopRow) "Endless row on" else "Endless row off"
            }
            "voltcap:r1:navbar" -> {
                val on = !com.shelf.launcher.data.GestureHint.immersiveState.value
                com.shelf.launcher.data.GestureHint.setImmersive(context, on)
                if (on) "Navigation bar hidden" else "Navigation bar shown"
            }
            // (Update 325: "Drawn only" is gone — the old dock shortcut just says so.)
            "voltcap:r1:drawnmedia" -> "Own photos are always used"
            "voltcap:r1:theme" -> {
                val favs = f.favoriteThemes.state.value
                val favThemes = com.shelf.launcher.ui.theme.AppTheme.values().filter { it.name in favs }
                if (favThemes.isEmpty()) "Star some themes first (Settings › Theme), then this steps through them"
                else {
                    val next = favThemes[(favThemes.indexOf(state.appTheme) + 1).mod(favThemes.size)]
                    vm.setTheme(next)
                    "Theme: ${next.label}"
                }
            }
            "voltcap:r1:saver" -> {
                val modes = com.shelf.launcher.data.BatterySaver.Mode.values()
                val next = modes[(f.saverMode.value.ordinal + 1) % modes.size]
                f.saverMode.value = next
                when (next) {
                    com.shelf.launcher.data.BatterySaver.Mode.AUTO -> "Battery saver: when the battery is low"
                    com.shelf.launcher.data.BatterySaver.Mode.ALWAYS -> "Battery saver: always"
                    com.shelf.launcher.data.BatterySaver.Mode.OFF -> "Battery saver: off"
                }
            }
            "voltcap:r1:rescan" -> if (state.isScanning) "Already scanning" else { vm.rescanEverything(); "Rescanning your library" }
            "voltcap:r1:scrape" -> if (state.scrapeTotal > 0) "Getting art: ${state.scrapeDone} of ${state.scrapeTotal}" else { vm.scrapeMissingArt(manual = true); "Getting the missing art" }
            "voltcap:r1:dnd" -> {
                val nm = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                if (!nm.isNotificationPolicyAccessGranted) {
                    onSecond(android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                    "Allow Voltcap to change Do not disturb, then tap it again"
                } else {
                    val wasOn = QuickControls.isDndOn(context)
                    QuickControls.toggleDnd(context)
                    if (wasOn) "Do not disturb off" else "Do not disturb on"
                }
            }
            "voltcap:r1:wifi" -> {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    if (!onSecond(android.content.Intent(android.provider.Settings.Panel.ACTION_WIFI))) onSecond(android.content.Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
                    null
                } else { QuickControls.toggleWifi(context); "Wi-Fi switched" }
            }
            "voltcap:r1:bt" -> {
                if (android.os.Build.VERSION.SDK_INT <= android.os.Build.VERSION_CODES.R) { QuickControls.toggleBluetooth(context); "Bluetooth switched" }
                else { onSecond(android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)); null }
            }
            "voltcap:r1:settings" -> { onSecond(android.content.Intent(android.provider.Settings.ACTION_SETTINGS)); null }
            "voltcap:r1:whoplays" -> onMain(id)
            in SecondDockShortcuts.opensOnMain -> onMain(id)
            else -> "That shortcut only works on the main screen"
        }
    }
}
