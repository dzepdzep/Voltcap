package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Game

/* 844 (owner: "wherever you can use icons and not too much blandness and empty spaces"): the lower screen's small pictures, one place for all. */

/** The picture on a key, by the key's id; null: the word stands alone. */
internal fun lowerKeyIcon(id: String): ImageVector? = when (id) {
    "lh-play" -> Icons.Filled.PlayArrow
    "lh-details" -> Icons.Filled.Info
    "lh-ach", "lh-hub" -> Icons.Filled.EmojiEvents
    "lh-find", "lh-search" -> Icons.Filled.Search
    "lh-sort" -> Icons.AutoMirrored.Filled.Sort
    "lh-stats" -> Icons.Filled.BarChart
    "lh-options" -> Icons.Filled.Tune
    "lh-saves", "lh-sync" -> Icons.Filled.Sync
    "lh-vault" -> Icons.Filled.Save
    "lh-cloud" -> Icons.Filled.Cloud
    "lh-manual" -> Icons.AutoMirrored.Filled.MenuBook
    else -> null
}

/** The picture before a fact, by what it is a fact of. */
internal fun lowerFactIcon(label: String): ImageVector? = when (label) {
    "Main story", "Your story" -> Icons.Filled.AutoStories
    "Everything" -> Icons.Filled.DoneAll
    "Critics", "Metacritic", "Favorites" -> Icons.Filled.Star
    "Made by" -> Icons.Filled.Groups
    "Published by" -> Icons.Filled.Business
    "Released" -> Icons.Filled.Event
    "Genre" -> Icons.Filled.Category
    "Media", "Kept in" -> Icons.Filled.Folder
    "Size" -> Icons.Filled.SdCard
    "Cloud", "Cloud saves" -> Icons.Filled.Cloud
    "Played" -> Icons.Filled.SportsEsports
    "Time", "All together" -> Icons.Filled.AccessTime
    "Storage" -> Icons.Filled.Storage
    "Account" -> Icons.Filled.Person
    "Notifications" -> Icons.Filled.Notifications
    "Music" -> Icons.Filled.MusicNote
    "Settings" -> Icons.Filled.Settings
    "Saves" -> Icons.Filled.Inventory2
    else -> null
}

/** 844 (pure): do the keys of a row have room for their pictures - all of them, or none (a row with some looks like a mistake)? [room] dp for all keys. */
internal fun lowerKeysTakeIcons(labels: List<String>, weights: List<Float>, room: Float, fontScale: Float): Boolean {
    val all = weights.sum().coerceAtLeast(1f)
    return labels.indices.all { room * weights[it] / all >= labels[it].length * 8.6f * fontScale + 16f + 24f }
}

/** A game's small picture in a row: its whole cover (945: a square cut the top off a tall one, where its title is), else a controller on a plate. The place is square for every game, so the names start in one line. */
@Composable
internal fun LowerThumb(c: StyleCtx, g: Game, look: LowerLook, side: Dp) {
    val url = c.cover(g) ?: c.wide(g)
    val shape = RoundedCornerShape(look.mediaCorner.coerceIn(0.dp, 4.dp))
    Box(Modifier.size(side).then(if (url == null) Modifier.clip(shape).background(look.ink.copy(alpha = 0.10f)) else Modifier), contentAlignment = Alignment.Center) {
        if (url == null) Icon(Icons.Filled.SportsEsports, null, tint = look.muted, modifier = Modifier.size(side * 0.62f))
        else if (look.shades != null) LowerImage(url, look, Modifier.fillMaxSize().clip(shape)) // (in the monitor's few blocks it fills its place: bars beside it looked broken)
        else {
            // (its own shape once it is there: the picture stays where it is, only its corners are cut round)
            var ratio by remember(url) { mutableFloatStateOf(0f) }
            SlotImage(url, null, (if (ratio > 0f) Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = ratio < 1f) else Modifier.fillMaxSize()).clip(shape).testTag(LOWER_THUMB),
                contentScale = ContentScale.Fit, onSuccess = { st -> st.painter.intrinsicSize.let { if (it.isSpecified && it.width > 0f && it.height > 0f) ratio = it.width / it.height } })
        }
    }
}

/** The small cover in a lower list (for the checks: whole, in its own shape). */
internal const val LOWER_THUMB = "lower-thumb"

/** A category's mark: the console's own logo in one colour, else its icon. */
@Composable
internal fun LowerStopMark(stop: StyleStop, look: LowerLook, on: Boolean) = Box(Modifier.size(34.dp, 22.dp), contentAlignment = Alignment.Center) {
    StopMark(stop, if (on) look.accent else look.muted, Modifier.size(32.dp, 18.dp), Modifier.size(20.dp), Modifier.size(34.dp, 22.dp))
}

/** A tile's picture on a round plate in the accent. */
@Composable
internal fun LowerBadge(icon: ImageVector, look: LowerLook, lit: Boolean, side: Dp) {
    val round = look.corner > 0.dp
    Box(Modifier.size(side).clip(if (round) CircleShape else RoundedCornerShape(0.dp)).background((if (lit) look.btnOnInk else look.accent).copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = if (lit) look.btnOnInk else look.accent, modifier = Modifier.size(side * 0.58f))
    }
}

/** 845: no save to show: the slots a card has, free, and the words below them - it was one line of text in a large empty box. */
@Composable
internal fun LowerNoSaves(words: String, look: LowerLook) = BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
    val scale = LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
    val slots = lowerFreeSlots(maxWidth.value, maxHeight.value, 62f * scale)
    // (848: as large as the box has room for)
    val side = minOf((maxWidth - 20.dp) / 3, maxHeight - (70f * scale).dp).coerceIn(LOWER_SLOT.dp, 104.dp)
    // (936: as many rows of them as there is room for, like a real card, and the words right under them - three stood alone in the middle and the words far below)
    val rows = lowerFreeRows(maxHeight.value, 70f * scale, side.value)
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
        if (slots > 0) repeat(rows) { r ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
                repeat(slots) { i ->
                    val first = i == 0 && r == 0
                    val shape = RoundedCornerShape(look.corner.coerceIn(0.dp, 10.dp))
                    Box(
                        Modifier.size(side).clip(shape).background(look.ink.copy(alpha = if (first) 0.10f else 0.05f)).border(1.dp, look.ink.copy(alpha = if (first) 0.40f else 0.18f), shape),
                        contentAlignment = Alignment.Center
                    ) { if (first) Icon(Icons.Filled.Save, null, tint = look.accent, modifier = Modifier.size(side * 0.5f)) }
                }
            }
        }
        LowerText(words, look.muted, 13f, look, lines = 3)
    }
}

/** 936 (pure, dp): how many rows of free slots of [side] stand over words of [words] in a box of [h]: one to three. */
internal fun lowerFreeRows(h: Float, words: Float, side: Float): Int = ((h - words) / (side + 10f)).toInt().coerceIn(1, 3)

/** 845: one free slot, dp. */
internal const val LOWER_SLOT = 58f

/** 845 (pure): how many free slots stand beside each other over words of [wordsDp] - none where there is no room for them. */
internal fun lowerFreeSlots(widthDp: Float, heightDp: Float, wordsDp: Float): Int =
    if (heightDp - wordsDp < LOWER_SLOT + 8f) 0 else ((widthDp + 10f) / (LOWER_SLOT + 10f)).toInt().coerceIn(0, 3)
