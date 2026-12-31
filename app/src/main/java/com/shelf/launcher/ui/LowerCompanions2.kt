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
    val names = listOf("Cover story", "Review", "Contents")
    LowerNeeds(c, g, story = page < 2)
    val meta = c.state.metadata[g.stableKey]
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            when (page) {
                0 -> {
                    LowerArt(c, g, look, wide = false, modifier = Modifier.weight(0.36f).fillMaxHeight(), crop = false)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(0.64f).fillMaxHeight()) {
                        CName(g, look)
                        Spacer(Modifier.height(4.dp))
                        LowerRead(meta?.summary?.trim()?.takeIf { it.isNotEmpty() } ?: "No story for this game yet. It is fetched when the game has been matched.", look, Modifier.fillMaxWidth().weight(1f))
                    }
                }
                1 -> Column(Modifier.weight(1f).fillMaxHeight()) {
                    CName(g, look, lines = 1)
                    Spacer(Modifier.height(4.dp))
                    val review = lowerReview(meta)
                    LowerWholeRows(Modifier.fillMaxWidth().weight(1f)) {
                        if (review.isEmpty()) LowerText("No review for this game yet.", look.muted, 13f, look)
                        for ((k, v, share) in review) CMeter(k, v, share, look)
                        CFact("You played", stylePlaytime(c.playtime(g), played = c.lastPlayed(g) != null), look)
                        c.progress(g)?.let { (e, t) -> CMeter("Achievements", "$e of $t", e.toFloat() / t.coerceAtLeast(1), look) }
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
                                Box(Modifier.weight(1f)) { LowerText(gameDisplayName(game.name), ink, 14f, look) }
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

@Composable
internal fun CMedia(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val np = c.state.nowPlaying
    val now = rememberMinuteNow()
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Box(Modifier.weight(0.34f).fillMaxHeight().cPlate(look), contentAlignment = Alignment.Center) {
                val art = np?.art
                if (art != null) androidx.compose.foundation.Image(art.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(Icons.Filled.MusicNote, null, tint = look.muted, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.66f).fillMaxHeight()) {
                CCaption(if (np == null) "Music" else if (np.isPlaying) "Now playing" else "Paused", look)
                LowerText(np?.title?.takeIf { it.isNotBlank() } ?: if (np == null) "Nothing is playing" else "Music", look.ink, 19f, look, bold = true)
                if (np != null) listOfNotNull(np.artist, np.album).filter { it.isNotBlank() }.joinToString(" - ").takeIf { it.isNotEmpty() }?.let { LowerText(it, look.muted, 13f, look) }
                Spacer(Modifier.weight(1f))
                if (np != null) lowerSongShare(np.positionMs, np.positionAt, np.speed, np.isPlaying, np.durationMs, now)?.let { share ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)).background(look.muted.copy(alpha = 0.28f))) {
                            Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(look.accent))
                        }
                        Box(Modifier.padding(start = 8.dp).width(56.dp), contentAlignment = Alignment.CenterEnd) { LowerText(lowerClock(np.durationMs), look.muted, 11.5f, look) }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (np != null) CTransport(c, np, look)
                    LowerKey(look, "lh-music", "Player", Modifier.weight(1f), desc = "Music player") { c.actions.music() }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        // the feature: the game you're on
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(74.dp)) { CCaption("Feature", look) }
            Box(Modifier.weight(1f)) { CName(g, look, lines = 1, size = 16f) }
        }
        Spacer(Modifier.height(4.dp))
        CBottom(c, g, look, tall = false, extras = listOf(cDetails(c, look), cAchievements(c, g)))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// HISTORY - the timeline: what you played and when
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the games of [keys] that have a last-played time, newest first - their places in the list. */
internal fun lowerHistory(keys: List<String>, lastPlayed: Map<String, Long>): List<Int> =
    keys.indices.filter { (lastPlayed[keys[it]] ?: 0L) > 0L }.sortedByDescending { lastPlayed[keys[it]] ?: 0L }

@Composable
internal fun CHistory(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val order = remember(keys, c.state.lastPlayedAt) { lowerHistory(keys, c.state.lastPlayedAt) }
    val now = remember(keys, c.state.lastPlayedAt) { System.currentTimeMillis() }
    val whenW = (96f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.58f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption("Played in ${c.categoryLabel}", look, Modifier.padding(horizontal = 8.dp))
                if (order.isEmpty()) Box(Modifier.fillMaxSize().padding(8.dp)) { LowerText("Nothing played here yet.", look.muted, 13f, look, lines = 2) }
                else CList(order.size, LOWER_ROW_DP.dp, Modifier.fillMaxWidth().weight(1f)) { n ->
                    order[n].let { i ->
                        val game = c.games[i]
                        val at = c.state.lastPlayedAt[game.stableKey] ?: 0L
                        CRow(look, "lh-hist-$n", "${lowerAgo(now - at)}: ${gameDisplayName(game.name)}", on = i == c.focus, onClick = { c.actions.select(i) }) { ink, look ->
                            // the line of the timeline with a dot on it
                            Box(Modifier.width(16.dp).fillMaxHeight().drawBehind {
                                val x = size.width / 2f
                                drawLine(look.muted.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
                                drawCircle(if (i == c.focus) look.accent else look.muted, radius = 4.dp.toPx(), center = Offset(x, size.height / 2f))
                            })
                            Box(Modifier.padding(start = 6.dp).width(whenW)) { LowerText(lowerAgo(now - at), look.muted, 12f, look) }
                            Box(Modifier.weight(1f)) { LowerText(gameDisplayName(game.name), ink, 14f, look) }
                        }
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.42f).fillMaxHeight()) {
                CName(g, look)
                Spacer(Modifier.height(4.dp))
                LowerWholeRows(Modifier.fillMaxWidth().weight(1f)) {
                    c.lastPlayed(g)?.let { CFact("Last time", lowerAgo(now - it), look) }
                    CFact("Played", stylePlaytime(c.playtime(g), played = c.lastPlayed(g) != null), look)
                    CFact("Here", "${order.size} of ${c.games.size} games played", look)
                    val total = c.games.sumOf { c.state.playtime[it.stableKey] ?: 0L }
                    if (total > 0L) CFact("All together", stylePlaytime(total, played = true), look)
                    c.games.maxByOrNull { c.state.playtime[it.stableKey] ?: 0L }?.takeIf { (c.state.playtime[it.stableKey] ?: 0L) > 0L }?.let { CFact("Most played", gameDisplayName(it.name), look) }
                }
            }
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
        modifier.clip(shape)
            .then(if (lit) Modifier.background(look.btnOnFill) else Modifier.background(look.ink.copy(alpha = 0.06f)))
            .border(1.dp, if (lit) look.accent else look.muted.copy(alpha = 0.3f), shape)
            .then(if (onClick != null) Modifier.padTarget(id) { onClick() }.tapOnly { onClick() }.semantics { contentDescription = title; role = Role.Button } else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        val ink = if (lit) look.btnOnInk else look.ink
        // (a tile that only names what it opens wears its picture large; one that says something, small beside what it says)
        Icon(icon, null, tint = if (lit) look.btnOnInk else look.accent, modifier = Modifier.size(if (value == null) 30.dp else 22.dp))
        Spacer(Modifier.height(if (value == null) 6.dp else 3.dp))
        if (value == null) LowerText(title, ink, 14f, look, lines = 2, bold = true)
        else {
            LowerText(title, if (lit) ink else look.muted, 12f, look)
            LowerText(value, ink, 16f, look, lines = 2, bold = true)
        }
    }
}

/** The line every tile companion ends with: the game's name, then Play and the rest. */
@Composable
private fun CNameAndKeys(c: StyleCtx, g: Game, look: LowerLook) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.weight(0.34f)) { CName(g, look, lines = 2, size = 15f) }
        CKeys(look, listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g)), Modifier.weight(0.66f)) { CStar(c, g, look) }
    }
}

@Composable
private fun CTileGrid(tiles: List<@Composable (Modifier) -> Unit>, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (line in tiles.chunked(4)) Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (t in line) t(Modifier.weight(1f).fillMaxHeight())
            repeat(4 - line.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
internal fun CWidgets(c: StyleCtx, g: Game, look: LowerLook) {
    val context = LocalContext.current
    val now = rememberMinuteNow()
    val battery = rememberBatteryInfo()
    val time = remember(now) { runCatching { android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(now)) }.getOrDefault("") }
    val day = remember(now) { runCatching { java.text.SimpleDateFormat("EEE d MMM", java.util.Locale.getDefault()).format(java.util.Date(now)) }.getOrDefault("") }
    // the game you played last here - "continue" is that one, whichever you're on
    val recent = remember(c.games, c.state.lastPlayedAt) { c.games.filter { (c.state.lastPlayedAt[it.stableKey] ?: 0L) > 0L }.maxByOrNull { c.state.lastPlayedAt[it.stableKey] ?: 0L } }
    val np = c.state.nowPlaying
    val progress = c.progress(g)
    Column(Modifier.fillMaxSize()) {
        CTileGrid(listOf(
            { m -> CTile(look, "lh-w-clock", Icons.Filled.AccessTime, day, time, m) },
            { m -> CTile(look, "lh-w-battery", Icons.Filled.BatteryFull, if (battery.charging) "Charging" else "Battery", "${battery.percent}%", m) },
            { m -> CTile(look, "lh-w-continue", Icons.Filled.History, "Continue", recent?.let { gameDisplayName(it.name) } ?: "Nothing played yet", m, onClick = recent?.let { r -> { c.actions.play(r) } }) },
            { m ->
                CTile(look, "lh-w-music", Icons.Filled.MusicNote, if (np == null) "Music" else if (np.isPlaying) "Pause music" else "Play music",
                    np?.title?.takeIf { it.isNotBlank() } ?: "Open the player", m) { if (np == null) c.actions.music() else c.actions.mediaPlayPause() }
            },
            { m -> CTile(look, "lh-w-ach", Icons.Filled.EmojiEvents, "Achievements", progress?.let { (e, t) -> "$e of $t" } ?: "None for this game", m) { c.actions.achievements(g) } },
            { m -> CTile(look, "lh-w-notif", Icons.Filled.Notifications, "Notifications", c.state.notifications.size.let { if (it == 0) "None" else "$it" }, m) { c.actions.notifications() } },
            { m -> CTile(look, "lh-w-cloud", Icons.Filled.Cloud, "Cloud saves", "Status", m) { c.actions.cloud() } },
            { m -> CTile(look, "lh-w-search", Icons.Filled.Search, "Search", "Find a game", m) { c.actions.search() } }
        ), Modifier.fillMaxWidth().weight(1f))
        Spacer(Modifier.height(6.dp))
        CNameAndKeys(c, g, look)
    }
}

@Composable
internal fun CSystem(c: StyleCtx, g: Game, look: LowerLook) {
    val notes = c.state.notifications.size
    Column(Modifier.fillMaxSize()) {
        CTileGrid(listOf(
            { m -> CTile(look, "lh-s-profile", Icons.Filled.Person, "Profile", c.state.raUsername?.takeIf { it.isNotBlank() }, m) { c.actions.profile() } },
            { m -> CTile(look, "lh-s-notif", Icons.Filled.Notifications, "Notifications", if (notes == 0) null else "$notes", m) { c.actions.notifications() } },
            { m -> CTile(look, "lh-s-search", Icons.Filled.Search, "Search", null, m) { c.actions.search() } },
            { m -> CTile(look, "lh-s-sort", Icons.AutoMirrored.Filled.Sort, "Sort", null, m) { c.actions.sort() } },
            { m -> CTile(look, "lh-s-stats", Icons.Filled.BarChart, "Statistics", null, m) { c.actions.stats() } },
            { m -> CTile(look, "lh-s-hub", Icons.Filled.EmojiEvents, "All achievements", null, m) { c.actions.achievementsHub() } },
            { m -> CTile(look, "lh-s-cloud", Icons.Filled.Cloud, "Cloud saves", null, m) { c.actions.cloud() } },
            { m -> CTile(look, "lh-s-settings", Icons.Filled.Settings, "Settings", null, m) { c.actions.settings() } }
        ), Modifier.fillMaxWidth().weight(1f))
        Spacer(Modifier.height(6.dp))
        CNameAndKeys(c, g, look)
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// QUESTS - Pocket quest: a quest log made of your play time and the achievements still to earn
// ---------------------------------------------------------------------------------------------------------------------

internal class LowerQuest(val title: String, val detail: String, val done: Boolean, val reward: String, val achievement: Boolean)

internal fun RaAchievementDetail.earned(): Boolean = dateEarned != null || dateEarnedHardcore != null

/**
 * 838 (pure): the quests of a game - first the achievements still to earn, the ones most players get first (the set's own
 * order where that isn't known), then three made of the time played; the ones that are done come last. Real data only.
 */
internal fun lowerQuests(playMs: Long, played: Boolean, achievements: List<RaAchievementDetail>?): List<LowerQuest> {
    val min = (playMs / 60_000L).toInt()
    val time = listOf(
        LowerQuest("First steps", if (played) "You started this game" else "Start this game once", played, "", false),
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
                CList(quests.size, rowH, Modifier.fillMaxWidth().weight(1f)) { n ->
                    quests[n].let { q ->
                        CRow(look, "lh-quest-$n", "Quest: ${q.title}", rowHeight = rowH, // (842, D625: only "start this game once" starts it; the hours played open its details - a tap to read one started the game)
                            onClick = { if (q.achievement) c.actions.achievements(g) else if (c.lastPlayed(g) == null) c.actions.play(g) else c.actions.open() }) { ink, look ->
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
                CName(g, look)
                Spacer(Modifier.height(4.dp))
                LowerFacts(c, g, look, Modifier.fillMaxWidth().weight(1f))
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
        Row(Modifier.fillMaxWidth().weight(1f)) {
            LowerStaged(c, g, look, wide = false, modifier = Modifier.weight(0.32f).fillMaxHeight())
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.68f).fillMaxHeight()) {
                CName(g, look, lines = 1)
                CCaption(if (cards.isEmpty()) lowerNoAchievements(c.progress(g), g.stableKey in c.state.raAchievementDetailsLoading) else "Collected $have of ${cards.size} cards", look)
                Spacer(Modifier.height(4.dp))
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                    val gap = 6f
                    val cardW = if (maxHeight >= 150.dp) 58f else 50f
                    val cardH = cardW / 0.78f
                    val cols = lowerFit(maxWidth.value, cardW, gap)
                    val rows = lowerFit(maxHeight.value, cardH, gap)
                    val shown = cards.take(cols * rows)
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
                                    else Icon(if (got) Icons.Filled.EmojiEvents else Icons.Filled.Lock, null, tint = if (got) look.accent else look.muted, modifier = Modifier.size(22.dp).alpha(if (got) 1f else 0.7f))
                                }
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
// CONSOLE - the terminal, the circuit board: commands
// ---------------------------------------------------------------------------------------------------------------------

@Composable
internal fun CConsole(c: StyleCtx, g: Game, look: LowerLook) {
    val fav = g.stableKey in c.state.favorites
    val running = g.stableKey in com.shelf.launcher.data.RunningGames.keys
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.weight(0.46f).fillMaxHeight().cPlate(look).padding(10.dp)) {
            CCaption(if (running) "> status: running" else "> status: ready", look)
            CName(g, look)
            Spacer(Modifier.height(4.dp))
            LowerFacts(c, g, look, Modifier.fillMaxWidth().weight(1f))
        }
        Spacer(Modifier.width(12.dp))
        // the commands, two to a line, the ones that fit whole (the first lines are the ones you need most)
        Box(Modifier.weight(0.54f).fillMaxHeight()) {
            val lines = listOf(
                listOf(cPlay(c, g, look), cDetails(c, look)),
                listOf(cAchievements(c, g), CKey("lh-saves", "Saves") { c.actions.sync(g) }),
                listOf(CKey("lh-options", "Options") { c.actions.options(g) }, CKey("lh-search", "Find") { c.actions.search() }),
                listOf(CKey("lh-sort", "Sort") { c.actions.sort() }) +
                    if (running) emptyList() else listOf(CKey("lh-fav", if (fav) "Unfavorite" else "Favorite", picked = fav, desc = if (fav) "Remove from favorites" else "Add to favorites") { c.actions.favorite(g) })
            )
            CList(lines.size, LOWER_KEY + 6.dp, Modifier.fillMaxSize()) { n -> Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (k in lines[n]) LowerKey(look, k.id, k.label, Modifier.weight(1f), primary = k.primary, picked = k.picked, desc = k.desc, onClick = k.run)
            } }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// GALLERY - the camera, the art library, the spotlight: the game's pictures one by one
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the pictures a game has, named, each address once: cover, wide art, backdrop, logo. */
internal fun lowerShots(cover: String?, wide: String?, hero: String?, logo: String?): List<Pair<String, String>> =
    listOf("Cover" to cover, "Wide art" to wide, "Backdrop" to hero, "Logo" to logo)
        .mapNotNull { (k, v) -> v?.takeIf { it.isNotBlank() }?.let { k to it } }.distinctBy { it.second }

@Composable
internal fun CGallery(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val art = c.art[g.stableKey]
    val shots = remember(g.stableKey, art, c.cover(g), c.wide(g)) { lowerShots(c.cover(g), c.wide(g), art?.heroUrl, art?.logoUrl) }
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    val i = at.coerceIn(0, (shots.size - 1).coerceAtLeast(0))
    CSplit(
        c, g, look, tall, extras = listOf(cDetails(c, look), cAchievements(c, g)), left = 0.54f,
        caption = if (shots.isEmpty()) "No pictures yet" else "${shots[i].first} - ${i + 1} of ${shots.size}",
        device = {
            val shape = RoundedCornerShape(look.mediaCorner.coerceIn(0.dp, 14.dp))
            Box(
                Modifier.fillMaxSize().clip(shape).background(Color.Black.copy(alpha = 0.28f))
                    .then(if (look.mediaFrame != null && look.mediaFrameW > 0.dp) Modifier.border(look.mediaFrameW.coerceAtMost(3.dp), look.mediaFrame, shape) else Modifier)
                    .padTarget("lh-art") { c.actions.open() }.tapOnly { c.actions.open() }
                    .semantics { contentDescription = "${gameDisplayName(g.name)}: details"; role = Role.Button },
                contentAlignment = Alignment.Center
            ) {
                if (shots.isEmpty()) StyleNamePlate(gameDisplayName(g.name), lane = null)
                else SlotImage(shots[i].second, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            }
        }
    ) {
        LowerFacts(c, g, look, Modifier.fillMaxWidth().weight(1f))
        if (shots.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LowerIconKey(look, "lh-shot-prev", Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous picture") { at = (i + shots.size - 1) % shots.size }
            LowerIconKey(look, "lh-shot-next", Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next picture") { at = (i + 1) % shots.size }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// INDEX - the plain rows and grids: jump to a letter
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the tab a name files under - its first letter, '#' for anything else. */
internal fun lowerLetterOf(name: String): Char = name.trim().firstOrNull()?.uppercaseChar()?.takeIf { it in 'A'..'Z' } ?: '#'

/** 838 (pure): where each tab's first game is in [names] (the list as it is sorted now - the first one found, whatever the order). */
internal fun lowerLetters(names: List<String>): Map<Char, Int> {
    val out = LinkedHashMap<Char, Int>()
    names.forEachIndexed { i, n -> out.putIfAbsent(lowerLetterOf(n), i) }
    return out
}

internal val LOWER_TABS: List<Char> = listOf('#') + ('A'..'Z')

/** 838 (pure, dp): the lines the tabs stand in for a room [roomH] high - 3, 2 or 1, each key at least 32 high. */
internal fun lowerTabRows(roomH: Float, gap: Float): Int = ((roomH + gap) / (32f + gap)).toInt().coerceIn(1, 3)

@Composable
internal fun CIndex(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val first = remember(c.games) { lowerLetters(c.games.map { gameDisplayName(it.name) }) }
    val here = lowerLetterOf(gameDisplayName(g.name))
    Column(Modifier.fillMaxSize()) {
        CName(g, look, lines = 1)
        Spacer(Modifier.height(6.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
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
            val keyH = ((maxHeight - gap * (rows - 1)) / rows).coerceIn(24.dp, 56.dp)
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
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g), CKey("lh-search", "Search") { c.actions.search() }))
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

@Composable
internal fun CDice(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    // (a rule with nothing to offer has no key - a key that did nothing would be a picture of one)
    val rules = LowerDice.entries.filter { lowerDice(it, keys, c.focus, c.state.lastPlayedAt, c.state.favorites) { 0 } != null }
    CSplit(
        c, g, look, tall, extras = listOf(cDetails(c, look), cAchievements(c, g)), caption = "Picked for you",
        above = if (rules.isEmpty()) null else {
            {
                CKeys(look, rules.map { r ->
                    CKey("lh-dice-${r.name}", r.label) {
                        lowerDice(r, keys, c.focus, c.state.lastPlayedAt, c.state.favorites) { n -> kotlin.random.Random.nextInt(n) }?.let { c.actions.select(it) }
                    }
                })
            }
        },
        device = { LowerStaged(c, g, look, wide = false, modifier = Modifier.fillMaxSize()) }
    ) {
        LowerFacts(c, g, look, Modifier.fillMaxWidth().weight(1f))
    }
}
