package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * 900: Settings shows what people use; the rest waits behind "Show all settings" (Features.settingsAll). Nothing is taken away and nothing
 * set is changed: a hidden setting keeps its value and works, the search finds it and opens its page with everything on it, and a page that
 * leaves something out says so by name at its foot, one press away.
 */
internal object SettingsLevel {
    /** Whole sections. One you use ([inUse]) stays. */
    val moreSections = setOf("Performance", "Overlay", "Permissions", "Device", "Diagnostics")

    /** Sub-pages: "section/page". */
    val morePages = setOf(
        "Home/Round shortcuts", "Home/Next to the row", "Home/Details window",
        "Game look/Cards", "Game look/Frames & mastered games", "Game look/Artwork",
        "Achievements/Matching achievements",
        "Controls/Music buttons", "Controls/Phone remote",
        "Metadata/Artwork source", "Metadata/Artwork source per look", "Metadata/Details source", "Metadata/Game details", "Metadata/Saved on this device"
    )

    /** Groups on a page, by their key (FoldGroup). */
    val moreFolds = setOf(
        "lo_layout_colors", "lo_window", "look_more",
        "theme_look", "theme_rotation", "theme_custom_packs", "bg_shade", "bg_motion", "bg_scene_style",
        "Badge view", "Motion", "In the backdrop",
        "cat_layouts", "cat_game_looks", "cat_platform",
        "lib_living", "lib_running", "lib_import", "lib_esde", "lib_shots",
        "second_games", "second_tools"
    )

    /** The pages that show everything until Settings closes: "section/page" ("section/" is the section's own list). */
    private val opened = mutableStateMapOf<String, Boolean>()

    /** The controller explorer walks everything (QA builds). */
    var qaAll = false

    val all: Boolean get() = Features.settingsAll.state.value || qaAll

    private fun key(section: String, page: String?) = "$section/${page.orEmpty()}"
    fun open(section: String, page: String?) { opened[key(section, page)] = true }
    fun close() = opened.clear()

    /** What stands under "more" on this page shows: all settings are on, the page was opened up, or the search is on its way to something. */
    fun shows(section: String, page: String?): Boolean = all || SettingsJump.pending != null || opened[key(section, page)] == true

    fun section(label: String, inUse: (String) -> Boolean): Boolean = label !in moreSections || all || inUse(label)

    /** A hidden section whose feature is switched on stays in the list. */
    fun inUse(context: android.content.Context, label: String): Boolean = when (label) {
        "Performance" -> com.shelf.launcher.device.tune.GameNotification.tunerOn
        "Overlay" -> com.shelf.launcher.data.perf.PerfSettings.config(context).let { it.showDuringGames || it.musicDuringGames || it.raDuringGames }
        else -> false
    }
}

/** The names of what this page leaves out, for its foot (null outside Settings: nothing is left out there). */
internal val LocalLeftOut = staticCompositionLocalOf<androidx.compose.runtime.snapshots.SnapshotStateList<String>?> { null }

@Composable
internal fun rememberLeftOut() = androidx.compose.runtime.remember { mutableStateListOf<String>() }

/** True when [name] stands on this page now; else the page's foot names it. */
@Composable
internal fun settingShows(name: String, more: Boolean = true): Boolean {
    val left = LocalLeftOut.current ?: return true
    val (section, page) = LocalSettingsPlace.current
    val hidden = more && !SettingsLevel.shows(section, page)
    DisposableEffect(hidden, left, name) {
        if (hidden) left.add(name)
        onDispose { if (hidden) left.remove(name) }
    }
    return !hidden
}

/** The section and sub-page a setting is on. */
internal val LocalSettingsPlace = staticCompositionLocalOf<Pair<String, String?>> { "" to null }

/** Settings few people need, called [name] together: here with all settings, else named at the page's foot. */
@Composable
internal fun MoreSettings(name: String, content: @Composable () -> Unit) { if (settingShows(name)) content() }

/** The foot of a page that leaves something out: what, and a press shows it here. */
@Composable
internal fun LeftOutRow(names: List<String>, onShow: () -> Unit) {
    if (names.isEmpty()) return
    val shape = uiRounded(14.dp)
    Spacer(Modifier.height(14.dp))
    Row(
        Modifier.fillMaxWidth().voltSurface(shape, alpha = 0.45f).shelfClickable(shape) { onShow() }.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(Icons.Filled.Tune, size = 30.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("More on this page", color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(names.distinct().joinToString(" · "), color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

/** The end of the section list: all settings, or only the main ones. */
@Composable
internal fun AllSettingsRow(leftOut: List<String>, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    val all = Features.settingsAll.state.value
    Row(modifier.fillMaxWidth().shelfClickable(uiRounded(12.dp)) { onToggle() }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.Tune, null, tint = ShelfTheme.accent.copy(alpha = 0.85f), modifier = Modifier.padding(top = 1.dp).size(18.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(if (all) SETTINGS_FEWER else SETTINGS_ALL, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
            Text(
                if (all) "Back to the ones most people use" else (leftOut.joinToString(" · ") + if (leftOut.isEmpty()) "More on every page" else ", and more on every page"),
                color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 14.sp
            )
        }
    }
}

internal const val SETTINGS_ALL = "Show all settings"
internal const val SETTINGS_FEWER = "Show fewer settings"
