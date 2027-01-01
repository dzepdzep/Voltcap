package com.shelf.launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FiberNew
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.PlayStatus
import com.shelf.launcher.data.SortMode
import com.shelf.launcher.ui.theme.ShelfTheme

/*
 * 921 (owner: "wherever you can use icons and not too much blandness and empty spaces"): the picture that goes with a word, in one
 * place, so the same thing has the same icon in every list, tile and popup.
 */

/** A part of the home screen ([HomeWidgets] ids, with or without their layout; a layout's own part: a module). */
internal fun homePartIcon(id: String): ImageVector = if (id.startsWith(LayoutParts.PREFIX)) Icons.Filled.ViewModule else when (id.substringAfterLast(':')) {
    HomeWidgets.MUSIC, HomeWidgets.PLAYER -> Icons.Filled.MusicNote
    HomeWidgets.SHORTCUTS -> Icons.Filled.Apps
    HomeWidgets.HEADER -> Icons.Filled.ViewCarousel
    HomeWidgets.H_TITLE -> Icons.Filled.Title
    HomeWidgets.H_LINE -> Icons.Filled.History
    HomeWidgets.H_STATS -> Icons.Filled.GridView
    HomeWidgets.H_ACTIONS, HomeWidgets.H_PLAY -> Icons.Filled.PlayArrow
    HomeWidgets.H_BUTTONS -> Icons.Filled.SmartButton
    HomeWidgets.H_BADGE -> Icons.Filled.VideogameAsset
    HomeWidgets.CATEGORY -> Icons.Filled.Label
    HomeWidgets.INFO -> Icons.Filled.Info
    HomeWidgets.NEWS -> Icons.Filled.Newspaper
    HomeWidgets.LOGO, HomeWidgets.LOGO_SGDB, HomeWidgets.LOGO_RA -> Icons.Filled.Badge
    HomeWidgets.DESC -> Icons.Filled.Notes
    HomeWidgets.ACH -> Icons.Filled.EmojiEvents
    HomeWidgets.PROGRESS -> Icons.Filled.LinearScale
    HomeWidgets.AWARD -> Icons.Filled.MilitaryTech
    HomeWidgets.CLIP -> Icons.Filled.OndemandVideo
    HomeWidgets.STREAK -> Icons.Filled.LocalFireDepartment
    else -> Icons.Filled.Widgets
}

internal fun sortIcon(m: SortMode): ImageVector = when (m) {
    SortMode.NAME -> Icons.Filled.SortByAlpha
    SortMode.NAME_DESC -> Icons.Filled.ArrowUpward
    SortMode.RECENT -> Icons.Filled.History
    SortMode.PLAYTIME -> Icons.Filled.Timer
    SortMode.NEWLY_ADDED -> Icons.Filled.FiberNew
    SortMode.FAVORITES_FIRST -> Icons.Filled.Favorite
    SortMode.PROGRESS -> Icons.Filled.Percent
    SortMode.MASTERED -> Icons.Filled.EmojiEvents
    SortMode.METACRITIC -> Icons.Filled.Star
    SortMode.CRITIC -> Icons.Filled.Verified
    SortMode.NEWEST -> Icons.Filled.Event
    SortMode.OLDEST -> Icons.Filled.ArrowDownward
    SortMode.SHORTEST -> Icons.Filled.AccessTime
    SortMode.PLATFORM -> Icons.Filled.SportsEsports
}

internal fun statusIcon(s: PlayStatus): ImageVector = when (s) {
    PlayStatus.PLAYING -> Icons.Filled.PlayCircle
    PlayStatus.FINISHED -> Icons.Filled.CheckCircle
    PlayStatus.DROPPED -> Icons.Filled.NotInterested
    PlayStatus.WISHLIST -> Icons.Filled.Star
    PlayStatus.BACKLOG -> Icons.Filled.FormatListBulleted
}

/** What an account under Settings › Accounts brings. */
internal fun accountIcon(name: String): ImageVector = when (name) {
    "SteamGridDB", "TheGamesDB" -> Icons.Filled.Image
    "ScreenScraper" -> Icons.Filled.Storage
    "IGDB" -> Icons.Filled.Info
    "RAWG" -> Icons.Filled.Star
    "RetroAchievements" -> Icons.Filled.EmojiEvents
    else -> Icons.Filled.Link
}

/** A page of the second screen. */
internal fun secondPageIcon(p: com.shelf.launcher.data.SecondPage): ImageVector = when (p) {
    com.shelf.launcher.data.SecondPage.LIBRARY -> Icons.Filled.SportsEsports
    com.shelf.launcher.data.SecondPage.ART -> Icons.Filled.Image
    com.shelf.launcher.data.SecondPage.VIDEO -> Icons.Filled.OndemandVideo
    com.shelf.launcher.data.SecondPage.DETAILS -> Icons.Filled.Info
    com.shelf.launcher.data.SecondPage.ACHIEVEMENTS -> Icons.Filled.EmojiEvents
    com.shelf.launcher.data.SecondPage.MUSIC -> Icons.Filled.MusicNote
    com.shelf.launcher.data.SecondPage.WALKTHROUGH -> Icons.Filled.MenuBook
    com.shelf.launcher.data.SecondPage.PERFORMANCE -> Icons.Filled.Speed
    com.shelf.launcher.data.SecondPage.WIDGETS -> Icons.Filled.Widgets
    com.shelf.launcher.data.SecondPage.WALL -> Icons.Filled.ViewCarousel
    com.shelf.launcher.data.SecondPage.MAGNIFIER -> Icons.Filled.Search
}

/** The icon of a number tile (Stats, Profile, the recaps, a game's own numbers), by its label; null = none known. */
internal fun statIcon(label: String): ImageVector? = when (label.lowercase()) {
    "all time", "total", "play time", "time played" -> Icons.Filled.AllInclusive
    "daily streak", "best streak", "streak" -> Icons.Filled.LocalFireDepartment
    "games played", "games", "played" -> Icons.Filled.SportsEsports
    "mastered" -> Icons.Filled.EmojiEvents
    "beaten", "finished", "finished this month" -> Icons.Filled.CheckCircle
    "sessions" -> Icons.Filled.PlayArrow
    "unlocks" -> Icons.Filled.LockOpen
    "last played" -> Icons.Filled.History
    "first played" -> Icons.Filled.Event
    "last 7 days", "last 30 days" -> Icons.Filled.DateRange
    "average", "longest" -> Icons.Filled.Timer
    "achievements" -> Icons.Filled.EmojiEvents
    else -> null
}

/** [statIcon] in front of a tile's label: as high as its small text, so no tile grows. */
@Composable
internal fun StatMark(label: String, tint: Color = ShelfTheme.accent) {
    val icon = statIcon(label) ?: return
    Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
    Spacer(Modifier.width(5.dp))
}

/** An installed app's own icon in a list row; [other] on the usual plate while there is none (not installed, still loading). */
@Composable
internal fun AppMark(packageName: String?, other: ImageVector, size: Dp = 34.dp) {
    val art = rememberOwnAppIcon(packageName)
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        if (art != null) Image(art, null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
        else IconBadge(other, size = size)
    }
}

/**
 * 921: "Settings › Accounts › …" written on an empty page is now a button that goes there. The main screen ([LauncherScreen]) opens
 * Settings at that place and clears [to]; the button's page closes itself first.
 */
internal object SettingsGo {
    /** The section, and the setting in it ([SettingsIndex] label; null = the section's start). */
    var to by mutableStateOf<Pair<String, String?>?>(null)
}

/** Where [label] is in [section] ("RetroAchievements" is an account and a switch of the Achievements page: the section decides); null = nowhere. */
internal fun settingsPlace(section: String, label: String?): SettingsIndex.E? = label?.let { l -> SettingsIndex.all.firstOrNull { it.section == section && it.label == l } }

@Composable
internal fun SettingsGoChip(label: String, section: String, setting: String?, modifier: Modifier = Modifier, close: () -> Unit) {
    Spacer(Modifier.height(14.dp))
    Chip(label, icon = Icons.Filled.Settings, modifier = modifier) { close(); SettingsGo.to = section to setting }
}
