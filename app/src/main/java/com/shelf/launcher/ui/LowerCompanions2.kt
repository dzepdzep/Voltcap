package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaBadges

/* 838: the lower screen's companions, second file (see LowerCompanions.kt for what they are and the rules they keep). */

// ---------------------------------------------------------------------------------------------------------------------
// PAGES - the magazine: cover story, review, contents
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the review's lines for [meta] - what the critics gave it and how long it takes; empty when nothing is known. */
internal fun lowerReview(meta: com.shelf.launcher.data.GameMetadata?): List<Triple<String, String, Float?>> = buildList {
    if (meta == null) return@buildList
    meta.criticScore?.let { add(Triple("Critics", "$it of 100" + (meta.criticCount?.takeIf { n -> n > 0 }?.let { n -> " ($n reviews)" } ?: ""), it / 100f)) }
    meta.metacritic?.let { add(Triple("Metacritic", "$it of 100", it / 100f)) }
    meta.hastilyHours?.takeIf { it > 0.0 }?.let { add(Triple("In a hurry", lowerHours(it), null)) }
    meta.normallyHours?.takeIf { it > 0.0 }?.let { add(Triple("Main story", lowerHours(it), null)) }
    meta.completelyHours?.takeIf { it > 0.0 }?.let { add(Triple("Everything", lowerHours(it), null)) }
}

@Composable
internal fun CMeter(label: String, value: String, share: Float?, look: LowerLook) {
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        CFact(label, value, look)
        if (share != null) Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(look.muted.copy(alpha = 0.28f))) {
            Box(Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).fillMaxHeight().background(look.accent))
        }
    }
}

@Composable
internal fun CPages(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    var page by remember { mutableIntStateOf(0) }
    val names = listOf("In pictures", "Review", "Contents")
    val pictures = rememberLowerPictures(c, g)
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    LowerNeeds(c, g, story = page < 2)
    val meta = c.state.metadata[g.stableKey]
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            when (page) {
                // (844: the cover and the story are the main screen's own pages - this one goes on with the pictures)
                0 -> {
                    LowerPicture(c, g, look, Modifier.weight(0.62f).fillMaxHeight(), at, pictures) { at = (at + 1) % pictures.size.coerceAtLeast(1) }
                    Spacer(Modifier.width(12.dp))
                    BoxWithConstraints(Modifier.weight(0.38f).fillMaxHeight()) {
                        // (848: a short story left the rest of its column empty: what is next and how long the game is stand under it.)
                        val line = with(LocalDensity.current) { 18.sp.toDp() }
                        // (whole lines: a longer one scrolls, and never stands with half a line at its foot)
                        val most = if (meta == null) maxHeight else line * ((maxHeight * 0.66f - 4.dp) / line).toInt().coerceAtLeast(3) + 4.dp
                        Column(Modifier.fillMaxSize()) {
                            LowerRead(meta?.summary?.trim()?.takeIf { it.isNotEmpty() } ?: "No story for this game yet. It is fetched when the game has been matched.", look, Modifier.fillMaxWidth().heightIn(max = most))
                            if (meta != null) { Spacer(Modifier.height(8.dp)); LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), picture = false) }
                            else { Spacer(Modifier.height(8.dp)); LowerAlike(c, look, Modifier.fillMaxWidth().weight(1f)) } // (850)
                        }
                    }
                }
                1 -> Column(Modifier.weight(1f).fillMaxHeight()) {
                    val review = lowerReview(meta)
                    LowerWholeRows(Modifier.fillMaxWidth().weight(1f)) {
                        if (review.isEmpty()) LowerText("No review for this game yet.", look.muted, 13f, look)
                        for ((k, v, share) in review) CMeter(k, v, share, look)
                    }
                }
                else -> BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                    // the issue's contents: the games of the category round the one you're on, as many as fit whole
                    val n = lowerFit(maxHeight.value, LOWER_ROW_DP, 0f)
                    val start = lowerWindowStart(c.focus, c.games.size, n)
                    Column(Modifier.fillMaxSize()) {
                        for (i in start until minOf(start + n, c.games.size)) {
                            val game = c.games[i]
                            CRow(look, "lh-toc-$i", gameDisplayName(game.name), on = i == c.focus, onClick = { if (i == c.focus) c.actions.open() else c.actions.select(i) }) { ink, look ->
                                Box(Modifier.width(40.dp)) { LowerText((i + 1).toString().padStart(2, '0'), look.muted, 13f, look, bold = true) }
                                Box(Modifier.weight(1f)) { LowerRowName(game, ink, look) }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().height(LOWER_KEY), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LowerIconKey(look, "lh-page-prev", Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous page") { page = (page + 2) % 3 }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { LowerText("${names[page]} - page ${page + 1} of 3", look.muted, 13f, look) }
            LowerIconKey(look, "lh-page-next", Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next page") { page = (page + 1) % 3 }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall = false, extras = listOf(cDetails(c, look), cAchievements(c, g)))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// MEDIA - the cinema: the music that is playing
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): how far the song is, 0..1 - from where it was when the player last said ([at]) and how long ago that is. Null without a length. */
internal fun lowerSongShare(positionMs: Long, at: Long, speed: Float, playing: Boolean, durationMs: Long, now: Long): Float? {
    if (durationMs <= 0L) return null
    val pos = positionMs + if (playing && at > 0L) ((now - at).coerceAtLeast(0L) * speed).toLong() else 0L
    return (pos.toFloat() / durationMs).coerceIn(0f, 1f)
}

/**
 * 848: the cinema between two shows. What plays stands on top with its cover, its bar and its keys; under it the game goes on in
 * pictures with what is still to come. With no music that is the whole page and the music is one line (it was an empty page with a note).
 */
@Composable
internal fun CMedia(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val np = c.state.nowPlaying
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val font = LocalDensity.current.fontScale
            val song = (118f + 62f * (font - 1f)).dp
            val split = np != null && maxHeight >= song + 120.dp
            Column(Modifier.fillMaxSize()) {
                if (np != null) CSong(c, np, look, if (split) Modifier.fillMaxWidth().height(song) else Modifier.fillMaxWidth().weight(1f))
                if (np == null || split) {
                    if (np != null) Spacer(Modifier.height(10.dp))
                    CShow(c, g, look, Modifier.fillMaxWidth().weight(1f))
                }
                if (np == null) {
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth().height(LOWER_KEY), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MusicNote, null, tint = look.accent, modifier = Modifier.size(20.dp))
                        Box(Modifier.weight(1f).padding(horizontal = 8.dp)) { LowerText("Nothing is playing", look.muted, 14f, look) }
                        LowerKey(look, "lh-music", "Player", Modifier.width((116f * font.coerceIn(1f, 1.3f)).dp), desc = "Music player") { c.actions.music() }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall = false, extras = listOf(cDetails(c, look), cAchievements(c, g)))
    }
}

/** The game in a wide picture, what is next and its story's length beside it. */
@Composable
private fun CShow(c: StyleCtx, g: Game, look: LowerLook, modifier: Modifier) {
    val pictures = rememberLowerPictures(c, g)
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    Row(modifier) {
        LowerPicture(c, g, look, Modifier.weight(0.58f).fillMaxHeight(), at, pictures) { at = (at + 1) % pictures.size.coerceAtLeast(1) }
        Spacer(Modifier.width(12.dp))
        LowerMore(c, g, look, Modifier.weight(0.42f).fillMaxHeight(), picture = false, alike = true)
    }
}

/** The song: its cover square (a record without one), its name, how far it is and the keys. */
@Composable
private fun CSong(c: StyleCtx, np: com.shelf.launcher.data.NowPlaying, look: LowerLook, modifier: Modifier) {
    val now = rememberMinuteNow()
    BoxWithConstraints(modifier) {
        val side = minOf(maxHeight, maxWidth * 0.34f)
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.size(side).cPlate(look), contentAlignment = Alignment.Center) {
                val art = np.art
                if (art != null) androidx.compose.foundation.Image(art.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else RestingRecord(Modifier.fillMaxSize().padding(6.dp), look.accent)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                CCaption(if (np.isPlaying) "Now playing" else "Paused", look)
                LowerText(np.title?.takeIf { it.isNotBlank() } ?: "Music", look.ink, 19f, look, bold = true)
                listOfNotNull(np.artist, np.album).filter { it.isNotBlank() }.joinToString(" - ").takeIf { it.isNotEmpty() }?.let { LowerText(it, look.muted, 13f, look) }
                Spacer(Modifier.weight(1f))
                lowerSongShare(np.positionMs, np.positionAt, np.speed, np.isPlaying, np.durationMs, now)?.let { share ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)).background(look.muted.copy(alpha = 0.28f))) {
                            Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(look.accent))
                        }
                        Box(Modifier.padding(start = 8.dp).width(56.dp), contentAlignment = Alignment.CenterEnd) { LowerText(lowerClock(np.durationMs), look.muted, 11.5f, look) }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CTransport(c, np, look)
                    LowerKey(look, "lh-music", "Player", Modifier.weight(1f), desc = "Music player") { c.actions.music() }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// HISTORY - the timeline: what you played and when
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the games of [keys] that have a last-played time, newest first - their places in the list. */
internal fun lowerHistory(keys: List<String>, lastPlayed: Map<String, Long>): List<Int> =
    keys.indices.filter { (lastPlayed[keys[it]] ?: 0L) > 0L }.sortedByDescending { lastPlayed[keys[it]] ?: 0L }

/** 936: the room the right column of the play history needs before this week's days stand in it, dp: under it the game's own lines come first. */
internal const val LOWER_WEEK_ROOM = 210f

/** 936: this week's seven days out of the play calendar, the days in a row over them; a press opens the whole calendar on the main screen. */
@Composable
internal fun LowerWeek(look: LowerLook, book: com.shelf.launcher.data.PlayCalendar.Book? = rememberPlayBook()) {
    val lit = SecondPad.active && SecondPad.focused == "lh-week"
    val shape = RoundedCornerShape(look.corner.coerceIn(0.dp, 12.dp))
    val open = { CalendarDoor.ask = true }
    Column(
        Modifier.fillMaxWidth().clip(shape).border(if (lit) 2.dp else 1.dp, if (lit) look.accent else look.ink.copy(alpha = 0.14f), shape)
            .padTarget("lh-week") { open() }.tapOnly { open() }.semantics { contentDescription = "Play calendar"; role = Role.Button }.padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        LowerText(book?.takeIf { it.streak > 0 }?.let { streakWords(it.streak, it.playedToday(), it.best).first } ?: "The last seven days", look.ink, 13f, look, bold = true)
        Spacer(Modifier.height(4.dp))
        WeekDots(book, look.ink, dot = 19.dp, modifier = Modifier.fillMaxWidth(), spread = true)
    }
    Spacer(Modifier.height(5.dp))
}

/**
 * 844: the timeline itself runs along the main screen; here is where the time went - the games with the most of it, a bar to each, and
 * what it comes to.
 */
@Composable
internal fun CHistory(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val played = remember(keys, c.state.lastPlayedAt) { lowerHistory(keys, c.state.lastPlayedAt).size }
    val order = remember(keys, c.state.playtime) { lowerScores(keys, c.state.playtime) }
    val top = order.firstOrNull()?.let { c.state.playtime[keys[it]] ?: 0L } ?: 0L
    val total = remember(keys, c.state.playtime) { keys.sumOf { c.state.playtime[it] ?: 0L } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.58f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption("Where your time went", look, Modifier.padding(horizontal = 8.dp))
                CGameRows(c, look, "lh-hist", order, "Nothing played here yet.", Modifier.fillMaxWidth().weight(1f), lead = { n, _ -> "${n + 1}" },
                    value = { stylePlaytime(c.playtime(it), played = true) }, share = { (c.playtime(it) ?: 0L) / top.coerceAtLeast(1L).toFloat() }, rest = true)
            }
            Spacer(Modifier.width(12.dp))
            BoxWithConstraints(Modifier.weight(0.42f).fillMaxHeight()) { Column(Modifier.fillMaxSize()) {
                if (this@BoxWithConstraints.maxHeight >= LOWER_WEEK_ROOM.dp) LowerWeek(look)
                LowerWholeRows(Modifier.fillMaxWidth()) {
                    if (total > 0L) CFact("All together", stylePlaytime(total, played = true), look)
                    CMeter("Played", "$played of ${c.games.size} games", played / c.games.size.coerceAtLeast(1).toFloat(), look)
                }
                Spacer(Modifier.height(4.dp))
                LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f))
            } }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g), CKey("lh-stats", "Statistics") { c.actions.stats() }))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// WIDGETS and SYSTEM - tiles that do things
// ---------------------------------------------------------------------------------------------------------------------

/** One tile: its picture, what it is and what it says; a key when [onClick] is given. */
@Composable
internal fun CTile(look: LowerLook, id: String, icon: ImageVector, title: String, value: String?, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val lit = onClick != null && SecondPad.active && SecondPad.focused == id
    val shape = RoundedCornerShape(look.corner.coerceIn(0.dp, 12.dp))
    Column(
        modifier.cTileFrame(look, id, title, lit, shape, onClick),
        verticalArrangement = Arrangement.SpaceBetween // (844: pictures in one line, words in one line, whatever a tile says)
    ) {
        val ink = if (lit) look.btnOnInk else look.ink
        // (844: on a plate in the accent, as large as the tile has room for beside its words)
        BoxWithConstraints(Modifier.weight(1f, fill = false)) {
            val side = minOf(maxHeight * 0.8f, maxWidth * 0.78f).coerceIn(46.dp, 92.dp).coerceAtMost(maxHeight) // (845, 848: a high tile, a larger sign)
            if (side >= 20.dp) LowerBadge(icon, look, lit, side)
        }
        if (value == null) LowerText(title, ink, 15f, look, lines = 2, bold = true)
        else Column(Modifier.padding(top = 4.dp)) {
            LowerText(title, if (lit) ink else look.muted, 12f, look)
            LowerText(value, ink, 16f, look, lines = 2, bold = true)
        }
    }
}

@Composable
private fun Modifier.cTileFrame(look: LowerLook, id: String, title: String, lit: Boolean, shape: androidx.compose.ui.graphics.Shape, onClick: (() -> Unit)?): Modifier =
    clip(shape).then(if (lit) Modifier.background(look.btnOnFill) else Modifier.background(if (look.pale) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.32f)))
        .border(1.dp, if (lit) look.accent else look.ink.copy(alpha = 0.14f), shape)
        .then(if (onClick != null) Modifier.padTarget(id) { onClick() }.tapOnly { onClick() }.semantics { contentDescription = title; role = Role.Button } else Modifier)
        .padding(horizontal = 8.dp, vertical = 6.dp)

/** 937: the statistics as a tile two wide: the time played, and this week's seven days under it where the tile has the room. */
@Composable
private fun CWeekTile(c: StyleCtx, look: LowerLook, total: Long, modifier: Modifier, onClick: () -> Unit) {
    val id = "lh-s-stats"
    val lit = SecondPad.active && SecondPad.focused == id
    val ink = if (lit) look.btnOnInk else look.ink
    val book = rememberPlayBook()
    // (951: a high tile was empty between the two lines: the game with the most time stands there)
    val most = remember(c.state.games, c.state.playtime) { c.state.games.maxByOrNull { c.state.playtime[it.stableKey] ?: 0L }?.takeIf { (c.state.playtime[it.stableKey] ?: 0L) > 0L } }
    BoxWithConstraints(modifier.cTileFrame(look, id, "Statistics", lit, RoundedCornerShape(look.corner.coerceIn(0.dp, 12.dp)), onClick)) {
        val f = LocalDensity.current.fontScale
        val week = maxHeight >= (56f * f + 46f).dp && maxWidth >= 190.dp
        val badge = (if (week) maxHeight - 52.dp else maxHeight).coerceIn(28.dp, 64.dp)
        val room = if (week && most != null) maxHeight - badge - (20f + 15f * f + 16f).dp else 0.dp
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth().weight(1f, fill = false), verticalAlignment = Alignment.CenterVertically) {
                LowerBadge(Icons.Filled.BarChart, look, lit, badge)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    LowerText("Statistics", if (lit) ink else look.muted, 12f, look)
                    LowerText(if (total > 0L) stylePlaytime(total, played = true) else "Nothing yet", ink, 18f, look, bold = true)
                    book?.takeIf { it.streak > 0 }?.let { LowerText(streakWords(it.streak, it.playedToday(), it.best).first, if (lit) ink else look.muted, 12f, look) }
                }
            }
            if (most != null && room >= (36f * f).dp) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(badge), contentAlignment = Alignment.Center) { LowerThumb(c, most, look, room.coerceAtMost(badge)) }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    LowerText("Most played", if (lit) ink else look.muted, 12f, look)
                    LowerText(gameDisplayName(most.name), ink, 15f, look, bold = true)
                }
            }
            if (week) WeekDots(book, ink, dot = 20.dp, modifier = Modifier.fillMaxWidth(), spread = true)
        }
    }
}

/** The line every tile companion ends with: Play and the rest. */
@Composable
private fun CLastKeys(c: StyleCtx, g: Game, look: LowerLook) = CKeys(look, listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g))) { CStar(c, g, look) }

/** 844: a tile two wide with a picture all over it ([url]) and its words on the picture's foot. */
@Composable
private fun CPictureTile(look: LowerLook, id: String, icon: ImageVector, title: String, value: String, url: Any?, modifier: Modifier, onClick: () -> Unit) {
    if (url == null) { CTile(look, id, icon, title, value, modifier, onClick); return }
    val lit = SecondPad.active && SecondPad.focused == id
    val shape = RoundedCornerShape(look.corner.coerceIn(0.dp, 12.dp))
    Box(modifier.clip(shape).background(Color.Black).border(if (lit) 3.dp else 1.dp, if (lit) look.accent else look.ink.copy(alpha = 0.16f), shape)
        .padTarget(id) { onClick() }.tapOnly { onClick() }.semantics { contentDescription = title; role = Role.Button }) {
        if (url is android.graphics.Bitmap) androidx.compose.foundation.Image(url.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else SlotImage(url.toString(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(androidx.compose.ui.graphics.Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color.Black.copy(alpha = 0.72f), 1f to Color.Black.copy(alpha = 0.86f)))
            .padding(start = 10.dp, end = 10.dp, top = 18.dp, bottom = 8.dp)) {
            LowerText(title, Color.White.copy(alpha = 0.85f), 12f, look)
            LowerText(value, Color.White, 16f, look, bold = true)
        }
    }
}

@Composable
internal fun CWidgets(c: StyleCtx, g: Game, look: LowerLook) {
    LowerNeeds(c, g, achievements = true)
    // the game you played last here - "continue" is that one, whichever you're on
    val recent = remember(c.games, c.state.lastPlayedAt) { c.games.filter { (c.state.lastPlayedAt[it.stableKey] ?: 0L) > 0L }.maxByOrNull { c.state.lastPlayedAt[it.stableKey] ?: 0L } }
    val np = c.state.nowPlaying
    val next = remember(g.stableKey, c.state.raAchievementDetails[g.stableKey]) { lowerNextTrophy(c.state.raAchievementDetails[g.stableKey]) }
    val notes = c.state.notifications.size
    Column(Modifier.fillMaxSize()) {
        // (844: the clock and the battery are the main screen's - two wide tiles with their pictures, four small ones under them)
        Row(Modifier.fillMaxWidth().weight(1.15f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (recent != null) CPictureTile(look, "lh-w-continue", Icons.Filled.History, "Continue", gameDisplayName(recent.name), c.backdrop(recent) ?: c.wide(recent), Modifier.weight(1f).fillMaxHeight()) { c.actions.play(recent) }
            else CTile(look, "lh-w-continue", Icons.Filled.History, "Continue", "Nothing played yet", Modifier.weight(1f).fillMaxHeight())
            CPictureTile(look, "lh-w-music", Icons.Filled.MusicNote, if (np == null) "Music" else if (np.isPlaying) "Pause music" else "Play music",
                np?.title?.takeIf { it.isNotBlank() } ?: "Open the player", np?.art, Modifier.weight(1f).fillMaxHeight()) { if (np == null) c.actions.music() else c.actions.mediaPlayPause() }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val m = Modifier.weight(1f).fillMaxHeight()
            CTile(look, "lh-w-ach", Icons.Filled.EmojiEvents, "Next to earn", next?.title?.takeIf { it.isNotBlank() } ?: if (c.progress(g)?.let { (e, t) -> e >= t } == true) "All earned" else "See the list", m) { c.actions.achievements(g) }
            CTile(look, "lh-w-notif", Icons.Filled.Notifications, "Notifications", if (notes == 0) "None" else "$notes", m) { c.actions.notifications() }
            CTile(look, "lh-w-cloud", Icons.Filled.Cloud, "Cloud saves", "Status", m) { c.actions.cloud() }
            CTile(look, "lh-w-search", Icons.Filled.Search, "Search", "Find a game", m) { c.actions.search() }
        }
        Spacer(Modifier.height(6.dp))
        CLastKeys(c, g, look)
    }
}

@Composable
internal fun CSystem(c: StyleCtx, g: Game, look: LowerLook) {
    val notes = c.state.notifications.size
    // (844: the tiles say something real where there is something to say)
    val total = remember(c.state.playtime) { c.state.playtime.values.sum() }
    val earned = remember(c.state.raProgress) { c.state.raProgress.values.sumOf { it.NumAchieved ?: 0 } }
    Column(Modifier.fillMaxSize()) {
        // (937: eight tiles of the same size were a lot of empty plate - the week is in the wide one now, the plain ways in are smaller)
        val gap = Arrangement.spacedBy(6.dp)
        Row(Modifier.fillMaxWidth().weight(1.1f), horizontalArrangement = gap) {
            CWeekTile(c, look, total, Modifier.weight(2f).fillMaxHeight()) { c.actions.stats() }
            CTile(look, "lh-s-hub", Icons.Filled.EmojiEvents, "All achievements", earned.takeIf { it > 0 }?.let { "$it earned" } ?: "See the lists", Modifier.weight(1f).fillMaxHeight()) { c.actions.achievementsHub() }
            CTile(look, "lh-s-profile", Icons.Filled.Person, "Profile", c.state.raUsername?.takeIf { it.isNotBlank() } ?: "Not signed in", Modifier.weight(1f).fillMaxHeight()) { c.actions.profile() }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = gap) {
            val m = Modifier.weight(1f).fillMaxHeight()
            CTile(look, "lh-s-search", Icons.Filled.Search, "Search", "Find a game", m) { c.actions.search() }
            CTile(look, "lh-s-sort", Icons.AutoMirrored.Filled.Sort, "Sort", c.state.effectiveSortMode.short, m) { c.actions.sort() }
            CTile(look, "lh-s-notif", Icons.Filled.Notifications, "Notifications", if (notes == 0) "None" else "$notes", m) { c.actions.notifications() }
            CTile(look, "lh-s-cloud", Icons.Filled.Cloud, "Cloud saves", "Status", m) { c.actions.cloud() }
            CTile(look, "lh-s-settings", Icons.Filled.Settings, "Settings", "Open", m) { c.actions.settings() }
        }
        Spacer(Modifier.height(6.dp))
        CLastKeys(c, g, look)
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// QUESTS - Pocket quest: a quest log made of your play time and the achievements still to earn
// ---------------------------------------------------------------------------------------------------------------------

internal class LowerQuest(val title: String, val detail: String, val done: Boolean, val reward: String, val achievement: Boolean,
    /** 844 (D625): the one quest whose key starts the game: "start this game once", not done yet. */ val starts: Boolean = false)

internal fun RaAchievementDetail.earned(): Boolean = dateEarned != null || dateEarnedHardcore != null

/**
 * 838 (pure): the quests of a game - first the achievements still to earn, the ones most players get first (the set's own
 * order where that isn't known), then three made of the time played; the ones that are done come last. Real data only.
 */
internal fun lowerQuests(playMs: Long, played: Boolean, achievements: List<RaAchievementDetail>?): List<LowerQuest> {
    val min = (playMs / 60_000L).toInt()
    val time = listOf(
        LowerQuest("First steps", if (played) "You started this game" else "Start this game once", played, "", false, starts = !played),
        LowerQuest("One hour in", if (min >= 60) "An hour played" else "$min of 60 minutes played", min >= 60, "", false),
        LowerQuest("Seasoned", if (min >= 600) "Ten hours played" else "${min / 60} of 10 hours played", min >= 600, "", false)
    )
    val list = achievements.orEmpty().sortedWith(compareByDescending<RaAchievementDetail> { it.unlockPercent ?: -1f }.thenBy { it.displayOrder ?: Int.MAX_VALUE }.thenBy { it.id })
    val ach = list.map { a ->
        LowerQuest(a.title?.takeIf { it.isNotBlank() } ?: "Achievement", a.description?.takeIf { it.isNotBlank() } ?: "", a.earned(), a.points?.takeIf { it > 0 }?.let { "$it pts" } ?: "", true)
    }
    val all = ach + time
    return all.filter { !it.done } + all.filter { it.done }
}

@Composable
internal fun CQuests(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    LowerNeeds(c, g, achievements = true)
    val list = c.state.raAchievementDetails[g.stableKey]
    val quests = remember(g.stableKey, list, c.state.playtime[g.stableKey], c.lastPlayed(g)) { lowerQuests(c.playtime(g) ?: 0L, c.lastPlayed(g) != null, list) }
    val done = quests.count { it.done }
    val rewardW = (52f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.6f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption("Quest log - $done of ${quests.size} done", look, Modifier.padding(horizontal = 8.dp))
                // (two lines to a quest: the row grows with the text size, so the second is never cut)
                val rowH = (4f + 40f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
                CList(quests.size, rowH, Modifier.fillMaxWidth().weight(1f), rest = { LowerRest(c, look, it) }) { n ->
                    quests[n].let { q ->
                        CRow(look, "lh-quest-$n", "Quest: ${q.title}", rowHeight = rowH, // (842, D625: only "start this game once" starts it; the hours played open its details - a tap to read one started the game)
                            onClick = { if (q.achievement) c.actions.achievements(g) else if (q.starts) c.actions.play(g) else c.actions.open() }) { ink, look ->
                            Icon(if (q.done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked, null, tint = if (q.done) look.accent else look.muted, modifier = Modifier.size(18.dp))
                            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                                LowerText(q.title, if (q.done) look.muted else ink, 13.5f, look, bold = !q.done)
                                if (q.detail.isNotEmpty()) LowerText(q.detail, look.muted, 10.5f, look)
                            }
                            if (q.reward.isNotEmpty()) Box(Modifier.width(rewardW), contentAlignment = Alignment.CenterEnd) { LowerText(q.reward, look.accent, 11.5f, look, bold = true) }
                        }
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.4f).fillMaxHeight()) {
                LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), next = false)
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g)))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// BINDER - the card binder: the game's card and its achievements as cards in pockets
// ---------------------------------------------------------------------------------------------------------------------

@Composable
internal fun CBinder(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    LowerNeeds(c, g, achievements = true)
    val list = c.state.raAchievementDetails[g.stableKey].orEmpty()
    // (the cards you have first, newest set order; the ones still in the pack face down after them)
    val cards = remember(list) { list.sortedWith(compareByDescending<RaAchievementDetail> { it.earned() }.thenBy { it.displayOrder ?: Int.MAX_VALUE }.thenBy { it.id }) }
    val have = cards.count { it.earned() }
    Column(Modifier.fillMaxSize()) {
        // (844: the game's own card lies on the main screen - the binder has the whole width for the others)
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(1f).fillMaxHeight().cPlate(look).padding(10.dp)) {
                CCaption(if (cards.isEmpty()) lowerNoAchievements(c.progress(g), g.stableKey in c.state.raAchievementDetailsLoading) else "Collected $have of ${cards.size} cards", look)
                Spacer(Modifier.height(4.dp))
                // (849: a game without achievements left the whole binder empty: it goes on in pictures there)
                if (cards.isEmpty()) CShow(c, g, look, Modifier.fillMaxWidth().weight(1f))
                else BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                    val gap = 6f
                    val next = remember(list) { lowerNextTrophy(list) }
                    val foot = if (next == null) 0f else 66f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
                    val cardW = lowerCardWidthOver(maxWidth.value, maxHeight.value, cards.size, gap, foot)
                    val cardH = cardW / 0.78f
                    val cols = lowerFit(maxWidth.value, cardW, gap)
                    val rows = lowerFit(maxHeight.value, cardH, gap)
                    val shown = cards.take(cols * rows)
                    val under = maxHeight.value - (shown.size + cols - 1) / cols * (cardH + gap)
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap.dp)) {
                        for ((r, line) in shown.chunked(cols).withIndex()) Row(horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                            for ((k, a) in line.withIndex()) {
                                val id = "lh-card-${r * cols + k}"
                                val lit = SecondPad.active && SecondPad.focused == id
                                val got = a.earned()
                                val shape = RoundedCornerShape(look.mediaCorner.coerceIn(0.dp, 8.dp))
                                Box(
                                    Modifier.size(cardW.dp, cardH.dp).clip(shape).background(look.ink.copy(alpha = if (got) 0.12f else 0.05f))
                                        .border(if (lit) 2.dp else 1.dp, if (lit || got) look.accent else look.muted.copy(alpha = 0.4f), shape)
                                        .padTarget(id) { c.actions.achievements(g) }.tapOnly { c.actions.achievements(g) }
                                        .semantics { contentDescription = "Card: ${a.title ?: "Achievement"}" + if (got) "" else " (not collected)"; role = Role.Button },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val url = RaBadges.url(a.badgeName)
                                    if (got && url != null) SlotImage(url, null, Modifier.fillMaxSize().padding(5.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                    else Icon(if (got) Icons.Filled.EmojiEvents else Icons.Filled.Lock, null, tint = if (got) look.accent else look.muted, modifier = Modifier.size((cardW * 0.4f).dp).alpha(if (got) 1f else 0.7f))
                                }
                            }
                        }
                        // (849: the card to go for, in the room under them)
                        if (next != null && under >= 56f) LowerWholeRows(Modifier.fillMaxWidth().weight(1f)) { LowerNext(next, look) }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g)))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// CONSOLE - the terminal, the circuit board: commands
// ---------------------------------------------------------------------------------------------------------------------

/** 844 (pure): the widest card (50 to 112 dp, height = width / 0.78) at which all [count] cards still fit; the small one where they never do. */
internal fun lowerCardWidth(w: Float, h: Float, count: Int, gap: Float): Float {
    var c = 112f
    while (c > 58f) { if (lowerFit(w, c, gap) * lowerFit(h, c / 0.78f, gap) >= count) return c; c -= 2f }
    return if (h >= 150f) 58f else 50f
}

/** 936 (pure): [lowerCardWidth], a little smaller (to five sixths) where all the cards and the [foot] under them stand whole then. */
internal fun lowerCardWidthOver(w: Float, h: Float, count: Int, gap: Float, foot: Float): Float {
    val full = lowerCardWidth(w, h, count, gap)
    if (foot <= 0f) return full
    var c = full
    while (c >= full * 5f / 6f) {
        val cols = lowerFit(w, c, gap)
        if (cols > 0 && (count + cols - 1) / cols * (c / 0.78f + gap) + foot <= h) return c
        c -= 2f
    }
    return full
}

@Composable
internal fun CConsole(c: StyleCtx, g: Game, look: LowerLook) {
    val fav = g.stableKey in c.state.favorites
    val running = g.stableKey in com.shelf.launcher.data.RunningGames.keys
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.weight(0.46f).fillMaxHeight().cPlate(look).padding(10.dp)) {
            CCaption(if (running) "> status: running" else "> status: ready", look)
            Spacer(Modifier.height(6.dp))
            LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), alike = true)
        }
        Spacer(Modifier.width(12.dp))
        // the commands, two to a line, the ones that fit whole (the first lines are the ones you need most)
        BoxWithConstraints(Modifier.weight(0.54f).fillMaxHeight()) {
            val lines = listOf(
                listOf(cPlay(c, g, look), cDetails(c, look)),
                listOf(cAchievements(c, g), CKey("lh-saves", "Saves") { c.actions.sync(g) }),
                listOf(CKey("lh-options", "Options") { c.actions.options(g) }, CKey("lh-search", "Find") { c.actions.search() }),
                listOf(CKey("lh-sort", "Sort") { c.actions.sort() }) +
                    if (running) emptyList() else listOf(CKey("lh-fav", if (fav) "Unfavorite" else "Favorite", picked = fav, desc = if (fav) "Remove from favorites" else "Add to favorites") { c.actions.favorite(g) })
            )
            val keysH = (LOWER_KEY + 6.dp) * lines.size
            val order = remember(c.games, c.state.lastPlayedAt) { lowerHistory(c.games.map { it.stableKey }, c.state.lastPlayedAt) }
            val log = maxHeight - keysH >= (if (order.isEmpty()) LOWER_REST_DP + 24f else 90f).dp
            Column(Modifier.fillMaxSize()) {
                CList(lines.size, LOWER_KEY + 6.dp, if (log) Modifier.fillMaxWidth().height(keysH) else Modifier.fillMaxSize()) { n -> Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (k in lines[n]) LowerKey(look, k.id, k.label, Modifier.weight(1f), primary = k.primary, picked = k.picked, desc = k.desc, onClick = k.run)
                } }
                // (844: what ran last, in the room under the commands)
                if (log) Column(Modifier.fillMaxWidth().weight(1f).padding(top = 6.dp).cPlate(look).padding(6.dp)) {
                    if (order.isEmpty()) LowerRest(c, look, Modifier.fillMaxWidth().weight(1f)) // (849: nothing ran yet: what could)
                    else CCaption("> last started", look, Modifier.padding(horizontal = 8.dp))
                    val now = remember(order) { System.currentTimeMillis() }
                    if (order.isNotEmpty()) CGameRows(c, look, "lh-log", order, "", Modifier.fillMaxWidth().weight(1f), lead = { _, _ -> "" }, value = { lowerAgo(now - (c.lastPlayed(it) ?: now)) })
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// GALLERY - the camera, the art library, the spotlight: the game's pictures one by one
// ---------------------------------------------------------------------------------------------------------------------

/** 844: the main screen has the cover; here are the others - one large, the rest as a strip beside it. */
@Composable
internal fun CGallery(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val shots = rememberLowerPictures(c, g)
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    val i = at.coerceIn(0, (shots.size - 1).coerceAtLeast(0))
    Column(Modifier.fillMaxSize()) {
        CCaption(if (shots.isEmpty()) "What is in its box - no pictures of the game yet" else "${shots[i].first} - ${i + 1} of ${shots.size}", look)
        Spacer(Modifier.height(4.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val thumbH = 54f; val gap = 6f
            val n = if (shots.size < 2) 0 else lowerFit(maxHeight.value, thumbH, gap).coerceAtMost(shots.size)
            // (848: three or four small pictures fill their column instead of half of it)
            val high = ((maxHeight - gap.dp * (n - 1).coerceAtLeast(0)) / n.coerceAtLeast(1)).coerceIn(thumbH.dp, 104.dp)
            Row(Modifier.fillMaxSize()) {
                LowerPicture(c, g, look, Modifier.weight(1f).fillMaxHeight(), i, shots) { at = (i + 1) % shots.size.coerceAtLeast(1) }
                if (n > 0) {
                    Spacer(Modifier.width(8.dp))
                    val start = lowerWindowStart(i, shots.size, n)
                    Column(Modifier.width((high * 1.25f).coerceIn(92.dp, 124.dp)), verticalArrangement = Arrangement.spacedBy(gap.dp)) {
                        for (k in start until start + n) {
                            val id = "lh-shot-$k"; val lit = SecondPad.active && SecondPad.focused == id
                            val shape = RoundedCornerShape(look.mediaCorner.coerceIn(0.dp, 8.dp))
                            Box(Modifier.fillMaxWidth().height(high).clip(shape).background(Color.Black.copy(alpha = 0.4f))
                                .border(if (lit || k == i) 2.dp else 1.dp, if (lit) look.ink else if (k == i) look.accent else look.ink.copy(alpha = 0.16f), shape)
                                .padTarget(id) { at = k }.tapOnly { at = k }.semantics { contentDescription = "Picture ${k + 1}: ${shots[k].first}"; role = Role.Button }) {
                                LowerImage(shots[k].second, look, Modifier.fillMaxSize(), crop = shots[k].first != "Logo")
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g)))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// INDEX - the plain rows and grids: jump to a letter
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the tab a name files under - its first letter, '#' for anything else. */
internal fun lowerLetterOf(name: String): Char = com.shelf.launcher.quickJumpLetter(name) // (954: one rule on both screens)

/** 838 (pure): where each tab's first game is in [names] (the list as it is sorted now - the first one found, whatever the order). */
internal fun lowerLetters(names: List<String>): Map<Char, Int> {
    val out = LinkedHashMap<Char, Int>()
    names.forEachIndexed { i, n -> out.putIfAbsent(lowerLetterOf(n), i) }
    return out
}

internal val LOWER_TABS: List<Char> = listOf('#') + ('A'..'Z')

/** 838 (pure, dp): the lines the tabs stand in for a room [roomH] high - 3, 2 or 1, each key at least 32 high. */
internal fun lowerTabRows(roomH: Float, gap: Float): Int = ((roomH + gap) / (32f + gap)).toInt().coerceIn(1, 3)

/**
 * 848 (pure): the games that stand under the lit letter: from the first of its letter on by name, [n] of them - further on when the one
 * you're on ([focus]) comes later, and always as many as fit while there are that many.
 */
internal fun lowerUnderLetter(names: List<String>, focus: Int, n: Int): List<Int> {
    if (focus !in names.indices || n <= 0) return emptyList()
    val order = names.indices.sortedWith(compareBy({ LOWER_TABS.indexOf(lowerLetterOf(names[it])) }, { com.shelf.launcher.sortName(names[it]) }))
    val from = order.indexOfFirst { lowerLetterOf(names[it]) == lowerLetterOf(names[focus]) }
    val start = maxOf(from, order.indexOf(focus) - n + 1).coerceAtMost((order.size - n).coerceAtLeast(0))
    return order.subList(start, minOf(start + n, order.size))
}

@Composable
internal fun CIndex(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val first = remember(c.games) { lowerLetters(c.games.map { gameDisplayName(it.name) }) }
    val here = lowerLetterOf(gameDisplayName(g.name))
    val names = remember(c.games) { c.games.map { gameDisplayName(it.name) } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val whole = maxHeight
    Column(Modifier.fillMaxSize()) {
        CCaption("Jump to a letter", look)
        Spacer(Modifier.height(6.dp))
        // (848: where there is room the keys are lower, and the covers from your letter on stand under them - the letters alone were a page of grey)
        val covers = whole >= 390.dp
        BoxWithConstraints(Modifier.fillMaxWidth().then(if (covers) Modifier.height(144.dp) else Modifier.weight(1f))) {
            val gap = 6.dp
            // three lines of nine where there is room, two of fourteen under that; with room for one line only, the tabs that
            // have games, the ones round yours that fit whole
            val rows = lowerTabRows(maxHeight.value, gap.value)
            val lines: List<List<Char>> = if (rows > 1) LOWER_TABS.chunked(if (rows == 3) 9 else 14) else {
                val have = LOWER_TABS.filter { it in first }
                val n = lowerFit(maxWidth.value, 40f, gap.value)
                listOf(have.drop(lowerWindowStart(have.indexOf(here), have.size, n)).take(n))
            }
            val cols = lines.maxOf { it.size }
            val keyH = ((maxHeight - gap * (rows - 1)) / rows).coerceIn(24.dp, 76.dp)
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically)) {
                for (line in lines) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (ch in line) {
                        val at = first[ch]
                        val id = "lh-az-$ch"
                        val lit = SecondPad.active && SecondPad.focused == id
                        val on = lit || ch == here
                        Box(
                            Modifier.weight(1f).height(keyH).clip(look.btnShape)
                                .then(if (at == null) Modifier else if (on) Modifier.background(look.btnOnFill) else Modifier.background(look.btnFill))
                                .then(if (at != null && look.btnBorder != null && !look.textKeys) Modifier.border(1.5.dp, if (on) look.accent else look.btnBorder, look.btnShape) else Modifier)
                                .then(if (at != null) Modifier.padTarget(id) { c.actions.select(at) }.tapOnly { c.actions.select(at) }
                                    .semantics { contentDescription = if (ch == '#') "Jump to numbers" else "Jump to $ch"; role = Role.Button } else Modifier),
                            contentAlignment = Alignment.Center
                        ) { LowerText(ch.toString(), if (at == null) look.muted.copy(alpha = 0.45f) else if (on) look.btnOnInk else look.btnInk, 16f, look, bold = at != null) }
                    }
                    if (rows > 1) repeat(cols - line.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        if (covers) {
            Spacer(Modifier.height(8.dp))
            CCaption(if (here == '#') "From the numbers on" else "From $here on", look)
            Spacer(Modifier.height(4.dp))
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val n = lowerFit(maxWidth.value, (maxHeight * 0.72f).value, 6f).coerceAtLeast(4)
                val w = minOf(maxHeight * 0.72f, (maxWidth - 6.dp * (n - 1)) / n)
                val shown = remember(names, c.focus, n) { lowerUnderLetter(names, c.focus, n) }
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                    for (i in shown) LowerTile(c, look, i, false, Modifier.width(w).height(w / 0.72f), id = "lh-under-$i")
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g), CKey("lh-search", "Search") { c.actions.search() }))
    }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// DICE - the orbit, the cube, the bubbles: Voltcap picks
// ---------------------------------------------------------------------------------------------------------------------

internal enum class LowerDice(val label: String) { ANY("Surprise me"), NEW("Never played"), FAVORITE("A favorite"), OLDEST("Longest ago") }

/**
 * 838 (pure): the game [rule] picks out of [keys] - never the one you're on ([focus]); null when it has none to offer.
 * ANY / NEW / FAVORITE roll ([roll]: a number below its argument); OLDEST is the played game whose last time is furthest back.
 */
internal fun lowerDice(rule: LowerDice, keys: List<String>, focus: Int, lastPlayed: Map<String, Long>, favorites: Set<String>, roll: (Int) -> Int): Int? {
    val others = keys.indices.filter { it != focus }
    val pool = when (rule) {
        LowerDice.ANY -> others
        LowerDice.NEW -> others.filter { (lastPlayed[keys[it]] ?: 0L) <= 0L }
        LowerDice.FAVORITE -> others.filter { keys[it] in favorites }
        LowerDice.OLDEST -> return others.filter { (lastPlayed[keys[it]] ?: 0L) > 0L }.minByOrNull { lastPlayed[keys[it]] ?: 0L }
    }
    return if (pool.isEmpty()) null else pool[roll(pool.size).coerceIn(0, pool.size - 1)]
}

/**
 * 844 (pure): a game for each rule, in the rules' own order. The rule with the least choice picks first (the one longest ago is one game,
 * "Surprise me" can be any), and no game is offered twice (939: with two games in the list the same cover stood there twice).
 */
internal fun lowerPicks(keys: List<String>, from: Int, last: Map<String, Long>, favorites: Set<String>, random: (Int) -> Int): List<Pair<LowerDice, Int>> {
    val taken = HashSet<Int>(); val got = HashMap<LowerDice, Int>()
    for (r in listOf(LowerDice.OLDEST, LowerDice.FAVORITE, LowerDice.NEW, LowerDice.ANY)) {
        val free = (0..12).firstNotNullOfOrNull { n -> lowerDice(r, keys, from, last, favorites) { k -> if (n < 8) random(k) else (n - 8) % k }?.takeIf { it !in taken } }
        free?.let { taken += it; got[r] = it }
    }
    return LowerDice.entries.mapNotNull { r -> got[r]?.let { r to it } }
}

/** 844: four games to go to instead, each with its cover (it was the cover of the game on the main screen once more). */
@Composable
internal fun CDice(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    // (rolled once for the list, and again when a pick was taken - not on every step through the games)
    var roll by remember(keys) { mutableIntStateOf(0) }
    val from = remember(keys, roll) { c.focus }
    val picks = remember(keys, roll, c.state.lastPlayedAt, c.state.favorites) {
        // (a rule with nothing of its own to offer has no key)
        lowerPicks(keys, from, c.state.lastPlayedAt, c.state.favorites) { n -> kotlin.random.Random.nextInt(n) }
    }
    Column(Modifier.fillMaxSize()) {
        CCaption("Or play something else", look)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((r, i) in picks) LowerPick(c, i, look, "lh-dice-${r.name}", r.label, Modifier.weight(1f).fillMaxHeight()) { c.actions.select(i); roll++ }
            // (939: one other game, or none: more of the game you're on beside it)
            if (picks.size < 2) LowerMore(c, g, look, Modifier.weight(1f).fillMaxHeight())
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g)))
    }
}
