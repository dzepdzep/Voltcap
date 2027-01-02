package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * 840 (owner: "meaningful lower-screen experiences for ALL existing layouts, not just differently decorated versions of
 * shared templates"): seven more companions, for layouts that shared one in 838 - the fact sheet, the collections, the
 * charts, the sleeve notes, what is up next, the system status, the trophy shelf. Same rules as LowerCompanions.kt: real
 * data, every control a key for touch and controller, nothing moves when the game or the category changes, no text cut.
 */

/** A list of the category's games in [order] (indices into the games): a row takes you to that game. [lead] / [value]: what stands before and after the name. */
@Composable
internal fun CGameRows(
    c: StyleCtx, look: LowerLook, id: String, order: List<Int>, empty: String, modifier: Modifier,
    lead: (Int, Game) -> String, value: (Game) -> String, share: ((Game) -> Float?)? = null, /** 848: covers under a list too short for its room. */ rest: Boolean = false,
    /** 937: this under it instead. */ under: (@Composable () -> Unit)? = null,
    /** 937: the room of [value] at a row's end; a row without one gives it to the name. */ valueDp: Float = 88f
) {
    val leadW = (26f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    val valueW = (valueDp * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    if (order.isEmpty() && rest) LowerNothing(c, look, empty, modifier)
    else if (order.isEmpty()) Box(modifier.padding(8.dp)) { LowerText(empty, look.muted, 13f, look, lines = 3) }
    else CList(order.size, LOWER_ROW_DP.dp, modifier, upTo = LOWER_ROW_HIGH, rest = if (under != null) { { Box(it, contentAlignment = Alignment.BottomCenter) { under() } } } else if (rest) { { LowerRest(c, look, it) } } else null) { n ->
        order[n].let { i ->
            val game = c.games[i]
            val first = lead(n, game)
            CRow(look, "$id-$n", listOf(first, gameDisplayName(game.name)).filter { it.isNotBlank() }.joinToString(": "), on = i == c.focus, onClick = { c.actions.select(i) }) { ink, look ->
                if (first.isNotBlank()) Box(Modifier.width(leadW)) { LowerText(first, if (n == 0) look.accent else look.muted, 13f, look, bold = true) }
                LowerThumb(c, game, look, LocalLowerRow.current - 8.dp)
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    LowerRowName(game, ink, look)
                    share?.invoke(game)?.let { s ->
                        Box(Modifier.fillMaxWidth().padding(top = 2.dp).height(4.dp).clip(RoundedCornerShape(50)).background(look.muted.copy(alpha = 0.28f))) {
                            Box(Modifier.fillMaxWidth(s.coerceIn(0f, 1f)).fillMaxHeight().background(look.accent))
                        }
                    }
                }
                val end = value(game)
                if (end.isNotBlank()) Box(Modifier.width(valueW).padding(start = 6.dp), contentAlignment = Alignment.CenterEnd) { LowerText(end, ink, 12.5f, look) }
            }
        }
    }
}

/** A list on the left in a plate, the game's name and [info] on the right, the keys under both. */
@Composable
private fun CListAndInfo(
    c: StyleCtx, g: Game, look: LowerLook, tall: Boolean, extras: List<CKey>, left: Float = 0.58f,
    list: @Composable ColumnScope.() -> Unit, info: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(left).fillMaxHeight().cPlate(look).padding(6.dp), content = list)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f - left).fillMaxHeight()) {
                info()
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, extras)
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// SHEET - Coverflow details, Spotlight, Hero carousel: the game's fact sheet
// ---------------------------------------------------------------------------------------------------------------------

/**
 * 840 (pure): the fact sheet's lines - label, value, and a share where the line is a measure (a meter is drawn).
 * "Your story" is your play time against the main story's length, where both are known.
 */
internal fun lowerSheet(meta: GameMetadata?, playMs: Long, progress: Pair<Int, Int>?): List<Triple<String, String, Float?>> = buildList {
    meta?.releaseYear?.let { add(Triple("Released", "$it", null)) }
    meta?.genres?.takeIf { it.isNotEmpty() }?.let { add(Triple("Genre", it.take(3).joinToString(", "), null)) }
    meta?.developer?.takeIf { it.isNotBlank() }?.let { add(Triple("Made by", it, null)) }
    meta?.publisher?.takeIf { it.isNotBlank() && it != meta.developer }?.let { add(Triple("Published by", it, null)) }
    addAll(lowerReview(meta).filter { it.third != null })
    val story = meta?.normallyHours?.takeIf { it > 0.0 }
    if (story != null) {
        val mine = playMs / 3_600_000.0
        add(Triple("Your story", if (playMs <= 0L) "Not started - about ${lowerHours(story)}" else "${lowerHours(mine)} of about ${lowerHours(story)}", (mine / story).toFloat().coerceIn(0f, 1f)))
    }
    progress?.takeIf { it.second > 0 }?.let { (e, t) -> add(Triple("Achievements", "$e of $t", e / t.toFloat())) }
}

@Composable
internal fun CSheet(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    LowerNeeds(c, g, story = true, achievements = true)
    val meta = c.state.metadata[g.stableKey]
    val go = remember(g.stableKey, c.state.raAchievementDetails[g.stableKey]) { lowerNextTrophy(c.state.raAchievementDetails[g.stableKey]) }
    // (844: the count of the achievements is on the main screen, the cover too - a picture of the game and the facts it leaves out)
    val lines = remember(g.stableKey, meta, c.state.playtime[g.stableKey]) { lowerSheet(meta, c.playtime(g) ?: 0L, null) }
    val pictures = rememberLowerPictures(c, g)
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    CSplit(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g)), left = 0.5f, caption = "Fact sheet",
        device = { LowerPicture(c, g, look, Modifier.fillMaxSize(), at, pictures) { at = (at + 1) % pictures.size.coerceAtLeast(1) } }
    ) {
        if (lines.isEmpty()) LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), picture = false, alike = true)
        else LowerWholeRows(Modifier.fillMaxWidth().weight(1f)) {
            for ((label, value, share) in lines) CMeter(label, value, share, look)
            // (848: the room under the facts: everything's length, and what to go for next)
            meta?.completelyHours?.takeIf { it > 0.0 }?.let { CMeter("Everything", "About ${lowerHours(it)}", null, look) }
            if (go != null) Box(Modifier.padding(top = 6.dp)) { LowerNext(go, look) }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// CATALOGUE - Storage boxes, Console stack, Library panel, Side menu: your categories, and what is in the one that is open
// ---------------------------------------------------------------------------------------------------------------------

/** 840 (pure): what a layout calls its categories - the boxes of the storage shelf, the systems of the console stack. */
internal fun lowerShelfWord(layout: HomeLayout): Pair<String, String> = when (layout) {
    HomeLayout.STORAGE -> "Boxes" to "Box"
    HomeLayout.CONSOLES -> "Systems" to "System"
    HomeLayout.SIDE -> "Menu" to "Entry"
    else -> "Collections" to "Collection"
}

/** 840 (pure): what is in a category - games, how many you played, how many are favorites, the time in all of them. */
internal class LowerShelfCount(val games: Int, val played: Int, val favorites: Int, val timeMs: Long)

internal fun lowerShelfCount(keys: List<String>, lastPlayed: Map<String, Long>, favorites: Set<String>, playtime: Map<String, Long>) =
    LowerShelfCount(keys.size, keys.count { (lastPlayed[it] ?: 0L) > 0L }, keys.count { it in favorites }, keys.sumOf { playtime[it] ?: 0L })

@Composable
internal fun CCatalogue(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val (many, one) = lowerShelfWord(c.state.appearance.homeLayout)
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val count = remember(keys, c.state.lastPlayedAt, c.state.favorites, c.state.playtime) { lowerShelfCount(keys, c.state.lastPlayedAt, c.state.favorites, c.state.playtime) }
    CListAndInfo(c, g, look, tall, listOf(cDetails(c, look), CKey("lh-find", "Search") { c.actions.search() }, CKey("lh-sort", "Sort") { c.actions.sort() }), left = 0.46f,
        list = {
            CCaption(many, look, Modifier.padding(horizontal = 8.dp))
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val n = if (maxHeight < LOWER_ROW_DP.dp) 0 else lowerFit(maxHeight.value, LOWER_ROW_DP, 0f)
                val start = lowerWindowStart(c.stop, c.stops.size, n)
                val high = (maxHeight / minOf(n, c.stops.size).coerceAtLeast(1)).coerceIn(LOWER_ROW_DP.dp, LOWER_ROW_HIGH)
                LowerListAndRest(c, look, high * minOf(n, c.stops.size), maxHeight) {
                    for (i in start until minOf(start + n, c.stops.size)) {
                        CRow(look, "lh-cat-$i", rowHeight = high, desc = "$one: ${c.stops[i].label}", on = i == c.stop, onClick = { if (i != c.stop) c.actions.openCategory(i - c.stop) }) { ink, look ->
                            LowerStopMark(c.stops[i], look, i == c.stop)
                            Box(Modifier.weight(1f).padding(start = 8.dp)) { LowerText(c.stops[i].label, ink, 14f, look) }
                        }
                    }
                }
            }
        }
    ) {
        LowerWholeRows(Modifier.fillMaxWidth()) {
            CCaption("In ${c.categoryLabel}", look)
            CMeter("Played", "${count.played} of ${count.games}", count.played / count.games.coerceAtLeast(1).toFloat(), look)
            CFact("Favorites", "${count.favorites}", look)
            if (count.timeMs > 0L) CFact("Time", stylePlaytime(count.timeMs, played = true), look)
        }
        Spacer(Modifier.height(4.dp))
        LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f))
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// CHARTS - Rental shop, Night menu: three charts of the category
// ---------------------------------------------------------------------------------------------------------------------

internal enum class LowerChart(val label: String, val shop: String) { MOST("Most played", "Top rentals"), RECENT("Played lately", "Just returned"), FAVORITE("Favorites", "Staff picks") }

/** 840 (pure): the games of a chart, best first - by time played, by when you last played, the favorites in their own order. */
internal fun lowerChart(kind: LowerChart, keys: List<String>, playtime: Map<String, Long>, lastPlayed: Map<String, Long>, favorites: Set<String>): List<Int> = when (kind) {
    LowerChart.MOST -> lowerScores(keys, playtime)
    LowerChart.RECENT -> lowerHistory(keys, lastPlayed)
    LowerChart.FAVORITE -> keys.indices.filter { keys[it] in favorites }
}

@Composable
internal fun CCharts(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    var chart by remember { mutableIntStateOf(0) }
    val shop = c.state.appearance.homeLayout == HomeLayout.SHOP
    val kind = LowerChart.entries[chart]
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val order = remember(kind, keys, c.state.playtime, c.state.lastPlayedAt, c.state.favorites) { lowerChart(kind, keys, c.state.playtime, c.state.lastPlayedAt, c.state.favorites) }
    val top = order.firstOrNull()?.let { c.state.playtime[keys[it]] ?: 0L } ?: 0L
    val now = remember(keys, c.state.lastPlayedAt) { System.currentTimeMillis() }
    val tabs = LowerChart.entries.mapIndexed { i, k -> CKey("lh-chart-$i", if (shop) k.shop else k.label, picked = chart == i, desc = "Chart: ${if (shop) k.shop else k.label}") { chart = i } }
    Column(Modifier.fillMaxSize()) {
        CKeys(look, tabs)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.6f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CGameRows(c, look, "lh-top", order,
                    when (kind) { LowerChart.MOST -> "Nothing played here yet."; LowerChart.RECENT -> "Nothing played here yet."; LowerChart.FAVORITE -> "No favorites here yet. The star adds one." },
                    Modifier.fillMaxWidth().weight(1f), rest = true, lead = { n, _ -> "${n + 1}" },
                    value = { game ->
                        when (kind) {
                            LowerChart.RECENT -> lowerAgo(now - (c.lastPlayed(game) ?: now))
                            else -> stylePlaytime(c.playtime(game), played = c.lastPlayed(game) != null)
                        }
                    },
                    share = if (kind == LowerChart.MOST && top > 0L) { game -> (c.playtime(game) ?: 0L) / top.toFloat() } else null
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.4f).fillMaxHeight()) {
                LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        CKeys(look, listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g))) { CStar(c, g, look) }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// SLEEVE - Record crate: the sleeve notes on side A, the track list (the achievements) on side B
// ---------------------------------------------------------------------------------------------------------------------

/** 842 (D621, pure): "10 pts"; nothing for an achievement without points (Steam's have none: it read "null pts"). */
internal fun lowerPoints(a: RaAchievementDetail, word: String): String = a.points?.takeIf { it > 0 }?.let { "$it $word" }.orEmpty()

/** 842 (D624, pure): the accounts you are signed in to ([ra]: the RetroAchievements name). */
internal fun lowerAccounts(ra: String?, steam: Boolean): String = when {
    ra != null && steam -> "RetroAchievements: $ra, Steam"
    ra != null -> "RetroAchievements: $ra"
    steam -> "Steam: connected"
    else -> "Not signed in"
}

/** 840 (pure): a track's number on its side - A1, A2 ... on the first half of the list, B1 ... on the second. */
internal fun lowerTrackNo(i: Int, total: Int): String {
    val half = (total + 1) / 2
    return if (i < half) "A${i + 1}" else "B${i - half + 1}"
}

/** 844: the record and its sleeve stand on the main screen - here are the notes and, beside them, the track list (they were two sides to switch). */
@Composable
internal fun CSleeve(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    LowerNeeds(c, g, story = true, achievements = true)
    val tracks = remember(g.stableKey, c.state.raAchievementDetails[g.stableKey]) { c.state.raAchievementDetails[g.stableKey].orEmpty().sortedBy { it.displayOrder } }
    val pointsW = (46f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.46f).fillMaxHeight()) {
                CCaption("Sleeve notes", look)
                Spacer(Modifier.height(4.dp))
                val meta = c.state.metadata[g.stableKey]
                if (!meta?.summary.isNullOrBlank()) LowerRead(lowerBackText(meta), look, Modifier.fillMaxWidth().weight(1f))
                else {
                    // (954: one line over half an empty page - the game's pictures, or what is in its box, take that room)
                    LowerRead(lowerBackText(meta), look, Modifier.fillMaxWidth())
                    val pictures = rememberLowerPictures(c, g)
                    var at by remember(g.stableKey) { androidx.compose.runtime.mutableIntStateOf(0) }
                    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(top = 6.dp)) {
                        if (maxHeight >= 96.dp) LowerPicture(c, g, look, Modifier.fillMaxWidth().height(minOf(maxHeight, maxWidth * 1.05f)), at, pictures) { at = (at + 1) % pictures.size.coerceAtLeast(1) }
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.54f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption(if (tracks.isEmpty()) "Track list" else "Track list - ${tracks.count { it.earned() }} of ${tracks.size} played through", look, Modifier.padding(horizontal = 8.dp))
                if (tracks.isEmpty()) LowerNothing(c, look, lowerNoAchievements(c.progress(g), g.stableKey in c.state.raAchievementDetailsLoading), Modifier.fillMaxWidth().weight(1f))
                else CList(tracks.size, LOWER_ROW_DP.dp, Modifier.fillMaxWidth().weight(1f)) { n ->
                    tracks[n].let { t ->
                        CRow(look, "lh-track-$n", "Track ${lowerTrackNo(n, tracks.size)}: ${t.title.orEmpty()}", onClick = { c.actions.achievements(g) }) { ink, look ->
                            Box(Modifier.width(34.dp)) { LowerText(lowerTrackNo(n, tracks.size), look.muted, 12.5f, look, bold = true) }
                            Icon(if (t.earned()) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked, null, tint = if (t.earned()) look.accent else look.muted, modifier = Modifier.size(16.dp))
                            Box(Modifier.weight(1f).padding(start = 6.dp)) { LowerText(t.title.orEmpty(), ink, 13.5f, look) }
                            Box(Modifier.width(pointsW), contentAlignment = Alignment.CenterEnd) { LowerText(lowerPoints(t, "pts"), look.muted, 11.5f, look) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        CKeys(look, listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g))) { CStar(c, g, look) }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// QUEUE - Resume & discover, Hero tiles: what to continue, and what you have not tried
// ---------------------------------------------------------------------------------------------------------------------

/** 840 (pure): the games to continue (played, the latest first) and the ones not played yet (in the category's own order). */
internal fun lowerQueue(keys: List<String>, lastPlayed: Map<String, Long>): Pair<List<Int>, List<Int>> =
    lowerHistory(keys, lastPlayed) to keys.indices.filter { (lastPlayed[keys[it]] ?: 0L) <= 0L }

@Composable
internal fun CQueue(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val (resume, fresh) = remember(keys, c.state.lastPlayedAt) { lowerQueue(keys, c.state.lastPlayedAt) }
    val now = remember(keys, c.state.lastPlayedAt) { System.currentTimeMillis() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // (849: nothing to continue yet: the game you're on instead of an empty box)
            if (resume.isEmpty()) LowerMore(c, g, look, Modifier.weight(1f).fillMaxHeight())
            else Column(Modifier.weight(1f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption("Continue", look, Modifier.padding(horizontal = 8.dp))
                CGameRows(c, look, "lh-resume", resume, "Nothing played here yet.", Modifier.fillMaxWidth().weight(1f), lead = { _, _ -> "" }, value = { lowerAgo(now - (c.lastPlayed(it) ?: now)) },
                    under = { LowerWeek(look) })
            }
            // (939: every game here played: the game you're on instead of a sentence in an empty box)
            if (fresh.isEmpty() && resume.isNotEmpty()) LowerMore(c, g, look, Modifier.weight(1f).fillMaxHeight())
            else Column(Modifier.weight(1f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption("Not played yet", look, Modifier.padding(horizontal = 8.dp))
                CGameRows(c, look, "lh-fresh", fresh, "You have played every game here.", Modifier.fillMaxWidth().weight(1f), lead = { _, _ -> "" },
                    value = { game -> c.state.metadata[game.stableKey]?.releaseYear?.toString().orEmpty() }, valueDp = 44f)
            }
        }
        Spacer(Modifier.height(6.dp))
        CKeys(look, listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g))) { CStar(c, g, look) }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// STATUS - Circuit board, Panel dashboard: the handheld's readouts
// ---------------------------------------------------------------------------------------------------------------------

/** 840 (pure): "12.4 GB free of 128 GB" and the share that is USED; null when the sizes are not known. */
internal fun lowerStorage(freeBytes: Long, totalBytes: Long): Pair<String, Float>? =
    if (totalBytes <= 0L || freeBytes < 0L) null else "${lowerBytes(freeBytes)} free of ${lowerBytes(totalBytes)}" to (1f - freeBytes / totalBytes.toFloat()).coerceIn(0f, 1f)

@Composable
internal fun CStatus(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val context = LocalContext.current
    val now = rememberMinuteNow()
    val storage by produceState<Pair<String, Float>?>(null, now) {
        value = withContext(Dispatchers.IO) {
            runCatching { android.os.StatFs(context.filesDir.path).let { lowerStorage(it.availableBytes, it.totalBytes) } }.getOrNull()
        }
    }
    val np = c.state.nowPlaying
    val notes = c.state.notifications.size
    val user = c.state.raUsername?.takeIf { it.isNotBlank() }
    val labelW = (88f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    class Line(val id: String, val label: String, val value: String, val share: Float? = null, val run: (() -> Unit)? = null)
    val lines = listOf(
        Line("lh-st-storage", "Storage", storage?.first ?: "Reading", storage?.second),
        Line("lh-st-account", "Account", lowerAccounts(user, SteamAccountState.connected)) { c.actions.profile() },
        Line("lh-st-cloud", "Cloud saves", "Open the status") { c.actions.cloud() },
        Line("lh-st-notes", "Notifications", if (notes == 0) "None" else "$notes waiting") { c.actions.notifications() },
        Line("lh-st-music", "Music", np?.title?.takeIf { it.isNotBlank() }?.let { if (np.isPlaying) "Playing: $it" else "Paused: $it" } ?: "Nothing is playing") { c.actions.music() },
        Line("lh-st-settings", "Settings", "Open") { c.actions.settings() }
    )
    CListAndInfo(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g)), left = 0.6f,
        list = {
            CCaption("System status", look, Modifier.padding(horizontal = 8.dp))
            CList(lines.size, LOWER_ROW_DP.dp, Modifier.fillMaxWidth().weight(1f), upTo = LOWER_ROW_HIGH) { n ->
                lines[n].let { l ->
                    val plain = look
                    @Composable
                    fun body(ink: androidx.compose.ui.graphics.Color, look: LowerLook) { // (846, D649: the lit row's own look - its first word stayed pale on light green)
                        lowerFactIcon(l.label)?.let { Icon(it, null, tint = if (ink == plain.ink) plain.accent else ink, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(10.dp)) }
                        Box(Modifier.width(labelW)) { LowerText(l.label, look.muted, 12f, look) }
                        Column(Modifier.weight(1f)) {
                            LowerText(l.value, ink, 13.5f, look)
                            l.share?.let { s ->
                                Box(Modifier.fillMaxWidth().padding(top = 2.dp).height(4.dp).clip(RoundedCornerShape(50)).background(look.muted.copy(alpha = 0.28f))) {
                                    Box(Modifier.fillMaxWidth(s.coerceIn(0f, 1f)).fillMaxHeight().background(look.accent))
                                }
                            }
                        }
                    }
                    // (a readout is a line; one that opens something is a key)
                    if (l.run != null) CRow(look, l.id, "${l.label}: ${l.value}", onClick = l.run) { ink, lit -> body(ink, lit) }
                    else Row(Modifier.fillMaxWidth().height(LocalLowerRow.current).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) { body(look.ink, look) }
                }
            }
        }
    ) { LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), alike = true) }
}

// ---------------------------------------------------------------------------------------------------------------------
// TROPHIES - Arctic hub: the category's games by how far their achievements are, and the next one to earn
// ---------------------------------------------------------------------------------------------------------------------

/** 840 (pure): the games with achievements, the furthest first ([progress]: earned to all); the rest are left out. */
internal fun lowerTrophies(progress: List<Pair<Int, Int>?>): List<Int> =
    progress.indices.filter { (progress[it]?.second ?: 0) > 0 }.sortedByDescending { progress[it]!!.first / progress[it]!!.second.toFloat() }

/** 840 (pure): the next achievement to go for - not earned yet, the one most players got. */
internal fun lowerNextTrophy(list: List<RaAchievementDetail>?): RaAchievementDetail? =
    list.orEmpty().filter { !it.earned() }.maxByOrNull { it.unlockPercent ?: 0f }

@Composable
internal fun CTrophies(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    LowerNeeds(c, g, achievements = true)
    val all = remember(c.games, c.state.raProgress, c.state.raAchievementDetails) { c.games.map { c.progress(it) } }
    val order = remember(all) { lowerTrophies(all) }
    val done = order.count { all[it]!!.first == all[it]!!.second }
    val next = remember(g.stableKey, c.state.raAchievementDetails[g.stableKey]) { lowerNextTrophy(c.state.raAchievementDetails[g.stableKey]) }
    CListAndInfo(c, g, look, tall, listOf(cDetails(c, look), cAchievements(c, g), CKey("lh-hub", "All achievements") { c.actions.achievementsHub() }),
        list = {
            CCaption(if (order.isEmpty()) "Trophy shelf" else "Trophy shelf - $done of ${order.size} complete", look, Modifier.padding(horizontal = 8.dp))
            CGameRows(c, look, "lh-trophy", order, "No achievements are known for the games here yet. Sign in to RetroAchievements in the profile.", Modifier.fillMaxWidth().weight(1f),
                lead = { n, _ -> "${n + 1}" }, value = { game -> c.progress(game)?.let { (e, t) -> "$e of $t" }.orEmpty() },
                share = { game -> c.progress(game)?.let { (e, t) -> if (t > 0) e / t.toFloat() else null } }, rest = true)
        }
    ) {
        LowerWholeRows(Modifier.fillMaxWidth()) {
            if (next != null) LowerNext(next, look) else CCaption(
                // (842, D622: "every one is earned" only when that is known - before its list had come it was said of any game)
                if (c.progress(g)?.let { (e, t) -> e >= t } == true) "Every achievement here is earned."
                else lowerNoAchievements(c.progress(g), g.stableKey in c.state.raAchievementDetailsLoading), look
            )
        }
        Spacer(Modifier.height(4.dp))
        LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), next = false)
    }
}
