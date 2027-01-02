package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.RaAchievementDetail

/*
 * 844 (owner: the second screen "not the same stuff as on the main screen, more like a continuation of it"): the pieces that tell what
 * the main screen doesn't. It has the game's name, its cover, its console, the time played, the achievements' count, the clock and the
 * battery already; down here stand the game itself in pictures, what is in its box, how far its story still goes and what to earn next.
 */

/**
 * 844 (pure): the pictures the main screen isn't showing, each once: the screenshots, then its wide art, backdrop and logo - without
 * the [cover] and the [behind] (what stands behind the home). Where these two are all there is, the backdrop is better than none.
 */
internal fun lowerPictures(shots: List<String>, wide: String?, hero: String?, logo: String?, cover: String?, behind: String?): List<Pair<String, String>> {
    val all = (shots.map { "Screenshot" to it } + listOf("Wide art" to wide, "Backdrop" to hero, "Logo" to logo).mapNotNull { (k, v) -> v?.let { k to it } })
        .filter { it.second.isNotBlank() && it.second != cover }.distinctBy { it.second }
    val fresh = all.filter { it.second != behind }
    return (if (fresh.any { it.first != "Logo" }) fresh else all).take(8)
}

@Composable
internal fun rememberLowerPictures(c: StyleCtx, g: Game): List<Pair<String, String>> {
    val ctx by rememberUpdatedState(c)
    LaunchedEffect(g.stableKey) { kotlinx.coroutines.delay(LOWER_REST_MS); ctx.actions.needMedia(g); ctx.actions.needPhysical(g) }
    val art = c.art[g.stableKey]; val own = c.state.artOverrides[g.stableKey]; val shots = c.state.screenshots[g.stableKey]
    val all = remember(g.stableKey, art, own, shots) { lowerPictures(shots.orEmpty(), own?.wide ?: art?.wideGridUrl, own?.hero ?: art?.heroUrl, c.logo(g), c.cover(g), c.backdrop(g)) }
    return all.filterNot { StyleArtFailed.has(it.second) }
}

/** The drawn case, cartridge or disc on the lower screen (for the checks: words on it are printed on the thing). */
internal const val LOWER_INSIDE = "lower-inside"

/** What is in the box: the game's cartridge, disc or card ([case]: its case instead), as Voltcap draws it on the layouts that show them. */
@Composable
internal fun LowerInside(c: StyleCtx, g: Game, modifier: Modifier, case: Boolean = false) {
    val piece = StyleCtx(c.state, c.games, -1, c.art, c.shortcuts, c.actions, if (case) CardArtType.CASE else CardArtType.CARTRIDGE_DISC, false, c.stops, c.stop, c.categoryLabel)
    val ctx by rememberUpdatedState(c)
    LaunchedEffect(g.stableKey) { kotlinx.coroutines.delay(LOWER_REST_MS); ctx.actions.needPhysical(g) }
    // (focus -1: it doesn't tell the game window where to grow out of - that is the main screen's picture)
    StyleArt(piece, g, modifier.testTag(LOWER_INSIDE))
}

/** A picture as the layout's main screen would show it: in the camera's or the monitor's own shades on these two, as it is on the others. */
@Composable
internal fun LowerImage(url: String, look: LowerLook, modifier: Modifier, crop: Boolean = true) {
    val shades = look.shades
    if (shades == null) { SlotImage(url, null, modifier, contentScale = if (crop) ContentScale.Crop else ContentScale.Fit); return }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        // (blocks of about two and a half dp, as on the main screen)
        val w = (maxWidth.value / 2.4f).toInt().coerceIn(24, 200); val h = (maxHeight.value / 2.4f).toInt().coerceIn(24, 200)
        val bmp = rememberDithered(url, w, h, shades, crop)
        if (bmp != null) androidx.compose.foundation.Image(bmp, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds, filterQuality = androidx.compose.ui.graphics.FilterQuality.None)
    }
}

/** The game's pictures one at a time in a wide frame: a tap shows the next. With none, what is in its box. */
@Composable
internal fun LowerPicture(c: StyleCtx, g: Game, look: LowerLook, modifier: Modifier, at: Int, pictures: List<Pair<String, String>>, onNext: () -> Unit) {
    val shape = RoundedCornerShape(look.mediaCorner.coerceIn(0.dp, 14.dp))
    val many = pictures.size > 1
    Box(
        modifier.clip(shape).background(if (look.pale) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.34f))
            .border(1.dp, look.ink.copy(alpha = 0.16f), shape)
            .padTarget("lh-shot") { if (many) onNext() else c.actions.open() }.tapOnly { if (many) onNext() else c.actions.open() }
            .semantics { contentDescription = if (many) "Next picture" else "${gameDisplayName(g.name)}: details"; role = Role.Button },
        contentAlignment = Alignment.Center
    ) {
        val p = pictures.getOrNull(at.coerceIn(0, (pictures.size - 1).coerceAtLeast(0)))
        if (p == null) LowerInside(c, g, Modifier.fillMaxSize().padding(10.dp))
        else LowerImage(p.second, look, Modifier.fillMaxSize().padding(if (p.first == "Logo") 18.dp else 0.dp), crop = p.first != "Logo")
        if (many) Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.5f)).padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in pictures.indices) Box(Modifier.size(5.dp).clip(CircleShape).background(Color.White.copy(alpha = if (i == at.coerceIn(0, pictures.size - 1)) 1f else 0.4f)))
        }
    }
}

/** 844 (pure): what the main screen doesn't say about a game: how far its story goes, all of it, the critics, who made it. A share where the line is a measure. */
internal fun lowerMoreLines(meta: GameMetadata?, playMs: Long): List<Triple<String, String, Float?>> = buildList {
    val mine = playMs / 3_600_000.0
    meta?.normallyHours?.takeIf { it > 0.0 }?.let { story ->
        add(Triple("Main story", when {
            playMs <= 0L -> "About ${lowerHours(story)}"
            mine < story -> "About ${lowerHours(story - mine)} to go"
            else -> "Past its ${lowerHours(story)}"
        }, (mine / story).toFloat().coerceIn(0f, 1f)))
    }
    meta?.completelyHours?.takeIf { it > 0.0 }?.let { add(Triple("Everything", "About ${lowerHours(it)}", null)) }
    (meta?.criticScore ?: meta?.metacritic)?.let { add(Triple("Critics", "$it of 100", it / 100f)) }
    meta?.developer?.takeIf { it.isNotBlank() }?.let { add(Triple("Made by", it, null)) }
}

/** The next achievement to go for, in two or three lines. Nothing while none is known. */
@Composable
internal fun LowerNext(next: RaAchievementDetail, look: LowerLook) {
    // (936: whole lines only - in a low foot the last one was cut through the middle)
    LowerWholeRows(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        CCaption(listOf("Next to earn", lowerPoints(next, "points")).filter { it.isNotEmpty() }.joinToString(" - "), look)
        LowerText(next.title.orEmpty(), look.ink, 14f, look, lines = 2, bold = true)
        next.description?.takeIf { it.isNotBlank() }?.let { LowerText(it, look.muted, 12f, look, lines = 2) }
    }
}

/**
 * What stands beside a companion's own thing: the game in pictures ([picture]), then the lines the main screen doesn't have - as many
 * as fit whole. Nothing here repeats the name, the cover, the console, the time played or the achievements' count.
 */
@Composable
internal fun LowerMore(c: StyleCtx, g: Game, look: LowerLook, modifier: Modifier = Modifier, picture: Boolean = true, next: Boolean = true,
    /** 850: covers of the same console's games where nothing is known about this one (not beside a list that has covers under it). */ alike: Boolean = false,
    /** 850: what is in its box stands on this page already: never a second one beside it. */ inside: Boolean = false) {
    LowerNeeds(c, g, story = true, achievements = next)
    val pictures = rememberLowerPictures(c, g)
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    val meta = c.state.metadata[g.stableKey]
    val lines = remember(meta, c.state.playtime[g.stableKey]) { lowerMoreLines(meta, c.playtime(g) ?: 0L) }
    val go = remember(g.stableKey, c.state.raAchievementDetails[g.stableKey]) { lowerNextTrophy(c.state.raAchievementDetails[g.stableKey]) }
    BoxWithConstraints(modifier) {
        val bare = alike && lines.isEmpty() && !(next && go != null)
        // (936: what is in its box gives the covers under it the room they need; where it would be too small for its own sign then, they
        // stand alone - Disc station had the piece and a hole, and its case lies beside it)
        val rest = maxHeight - (LOWER_REST_DP + 10f + 58f * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
        val picH = minOf(maxWidth * 9f / 16f, maxHeight * 0.62f).let {
            if (pictures.isNotEmpty() || lines.isNotEmpty() || (next && go != null)) it
            else if (bare) minOf(it, rest)
            // (with nothing else to stand here the piece has the room to itself, over the one line that says so)
            else maxOf(it, minOf(maxWidth * 1.15f, maxHeight - (8f + 40f * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp))
        }
        val show = picture && maxHeight >= 110.dp && !(inside && pictures.isEmpty()) &&
            !(bare && pictures.isEmpty() && picH < 104.dp && maxHeight >= LOWER_REST_DP.dp + 50.dp && c.games.size > 1)
        Column(Modifier.fillMaxSize()) {
            if (show) { LowerPicture(c, g, look, Modifier.fillMaxWidth().height(picH), at, pictures) { at = (at + 1) % pictures.size.coerceAtLeast(1) }; Spacer(Modifier.height(6.dp)) }
            if (bare) {
                CCaption("More about it comes when the game has been matched.", look)
                Spacer(Modifier.height(4.dp))
                LowerAlike(c, look, Modifier.fillMaxWidth().weight(1f))
            } else {
                LowerWholeRows(Modifier.fillMaxWidth()) {
                    if (next && go != null) LowerNext(go, look)
                    for ((label, value, share) in lines) CMeter(label, value, share, look)
                    if (lines.isEmpty() && !(next && go != null)) CCaption("More about it comes when the game has been matched.", look)
                }
                // (936: half the column stood empty under a new game's few lines. Not while its next achievement is still on its way to that room.)
                if (alike && (!next || go != null || c.progress(g) == null)) LowerAlikeRow(c, look, Modifier.fillMaxWidth().weight(1f))
            }
        }
    }
}

/**
 * 850 (pure): the page of [n] games that the one you're on ([focus]) is on, among its console's games here (false: everything here, where the console
 * has no other). The page keeps its games and their order while you go through it: nothing moves under the finger that picked one.
 */
internal fun lowerAlike(platforms: List<String>, focus: Int, n: Int): Pair<Boolean, List<Int>> {
    if (focus !in platforms.indices || n <= 0) return false to emptyList()
    val same = platforms.indices.filter { platforms[it] == platforms[focus] }
    val all = if (same.size > 1) same else platforms.indices.toList()
    if (all.size < 2) return false to emptyList()
    return (same.size > 1) to all.chunked(n).first { focus in it }
}

/** 850: the covers of [lowerAlike], as many as fit whole; nothing where the room is too low for them. */
@Composable
internal fun LowerAlike(c: StyleCtx, look: LowerLook, modifier: Modifier) = BoxWithConstraints(modifier) {
    if (maxHeight >= LOWER_REST_DP.dp) {
        val room = maxHeight - 22.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
        val platforms = remember(c.games) { c.games.map { it.platform } }
        val all = remember(platforms, c.focus) { lowerAlike(platforms, c.focus, Int.MAX_VALUE).second.size }
        val (n, high, rows) = lowerFewGrid(all, maxWidth.value, room.value)
        val (same, order) = remember(platforms, c.focus, n, rows) { lowerAlike(platforms, c.focus, n * rows) }
        if (order.isNotEmpty()) Column(Modifier.fillMaxSize()) {
            CCaption(if (same) "More on ${com.shelf.launcher.data.ConsoleNames.label(platforms[c.focus])}" else "Also in ${c.categoryLabel}", look)
            Spacer(Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (line in order.chunked(n)) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in line) LowerTile(c, look, i, false, Modifier.width((high * 0.72f).dp).height(high.dp), id = "lh-alike-$i")
                }
            }
        }
    }
}

/** 936 (pure, dp): the height of the covers in [LowerAlikeRow], three beside each other in [w]; 0 where [h], the room under the facts, is too low for them. */
internal fun lowerAlikeRowHigh(w: Float, h: Float, caption: Float): Float =
    minOf((w - 12f) / 3f / 0.72f, 132f).let { if (it >= 60f && h >= it + caption + 10f) it else 0f }

/** 936: one row of [lowerAlike]'s covers at the foot of the column: the same size and place whatever stands over it, so nothing moves from game to game. */
@Composable
internal fun LowerAlikeRow(c: StyleCtx, look: LowerLook, modifier: Modifier) = BoxWithConstraints(modifier, contentAlignment = Alignment.BottomStart) {
    val caption = 22f * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
    val high = lowerAlikeRowHigh(maxWidth.value, maxHeight.value, caption)
    val platforms = remember(c.games) { c.games.map { it.platform } }
    val n = lowerFit(maxWidth.value, high * 0.72f, 6f).coerceAtLeast(3)
    val (same, order) = remember(platforms, c.focus, n) { lowerAlike(platforms, c.focus, n) }
    if (high > 0f && order.size > 1) Column {
        CCaption(if (same) "More on ${com.shelf.launcher.data.ConsoleNames.label(platforms[c.focus])}" else "Also in ${c.categoryLabel}", look)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (i in order) LowerTile(c, look, i, false, Modifier.width((high * 0.72f).dp).height(high.dp), id = "lh-alike-$i")
        }
    }
}

/** 948 (pure, dp): the width of a card's cover (0.72 of its height) in a room [w] x [h]. */
internal fun lowerPickWidth(w: Float, h: Float): Float = minOf(w, h * 0.72f).coerceAtLeast(0f)

/** A card of another game to go to: its cover, why it is here and its name. */
@Composable
internal fun LowerPick(c: StyleCtx, i: Int, look: LowerLook, id: String, why: String, modifier: Modifier, onClick: () -> Unit) {
    val g = c.games[i]
    val lit = SecondPad.active && SecondPad.focused == id
    val shape = RoundedCornerShape(look.corner.coerceIn(0.dp, 14.dp))
    Column(
        modifier.clip(shape).background(if (look.pale) Color.White.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.34f))
            .border(if (lit) 2.dp else 1.dp, if (lit) look.accent else look.ink.copy(alpha = 0.16f), shape)
            .padTarget(id) { onClick() }.tapOnly { onClick() }.semantics { contentDescription = why; role = Role.Button }.padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LowerText(why, look.accent, 12.5f, look, bold = true)
        Spacer(Modifier.height(4.dp))
        val url = c.cover(g) ?: c.wide(g)
        // (948, owner: no games of different sizes in a row - the four covers all stand in one shape, as the tiles and walls here; "Whole covers" keeps each its own)
        val whole = com.shelf.launcher.data.Features.wholeCovers.state.value
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val w = lowerPickWidth(maxWidth.value, maxHeight.value).dp
            val place = if (whole) Modifier.fillMaxSize() else Modifier.width(w).height(w / 0.72f).clip(RoundedCornerShape(look.mediaCorner.coerceIn(0.dp, 8.dp)))
            if (url != null) LowerImage(url, look, place, crop = !whole)
            else LowerInside(c, g, Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(4.dp))
        // (two lines' room for every name: a long one pushed its own cover up)
        val nameH = reservedLinesHeight(12.5.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, style = look.type(), lines = 2)
        Box(Modifier.fillMaxWidth().height(nameH), contentAlignment = Alignment.Center) { LowerText(gameDisplayName(g.name), look.ink, 12.5f, look, lines = 2, bold = true, center = true) }
    }
}

/** 848 (pure): the games to show under a short list: the ones never played, in the category's order; with none, the ones left alone longest. The one you're on stays in its place: the row would jump under the finger that picked it. */
internal fun lowerUntried(keys: List<String>, lastPlayed: Map<String, Long>): Pair<String, List<Int>> {
    val fresh = keys.indices.filter { (lastPlayed[keys[it]] ?: 0L) <= 0L }
    return if (fresh.isNotEmpty()) "Not played yet" to fresh else "Not played for long" to keys.indices.sortedBy { lastPlayed[keys[it]] ?: 0L }
}

/** The least room the covers under a short list are worth, dp. */
internal const val LOWER_REST_DP = 112f

/**
 * 848 / 849 (pure, dp): covers beside each other (three at least), their height, and their rows: a second and a third one where they fit, a little
 * smaller (to four fifths) where they nearly do.
 */
internal fun lowerRestGrid(w: Float, h: Float): Triple<Int, Float, Int> {
    val n = lowerFit(w, minOf(h, 132f) * 0.72f, 6f).coerceAtLeast(3)
    val high = minOf(h, 132f, (w - 6f * (n - 1)) / n / 0.72f)
    val rows = ((h + 6f) / (high + 6f)).toInt().coerceIn(1, 3)
    if (rows == 3) return Triple(n, high, rows)
    val small = (h - 6f * rows) / (rows + 1)
    return if (small >= high * 0.8f) Triple(lowerFit(w, small * 0.72f, 6f).coerceAtLeast(3), small, rows + 1) else Triple(n, high, rows)
}

/**
 * 936 (pure, dp): [lowerRestGrid] for [count] covers that all fit one page: in even rows where that makes them no smaller (four stood as three and
 * a lonely one under them, two or three in a corner of the room), a cover at most 190 high. More than a page of them: the grid as it is.
 */
internal fun lowerFewGrid(count: Int, w: Float, h: Float): Triple<Int, Float, Int> {
    val usual = lowerRestGrid(w, h)
    if (count < 2 || count > usual.first * usual.third) return usual
    val even = (1..count).filter { count % it == 0 }.map { n -> val rows = count / n; Triple(n, minOf((h - 6f * (rows - 1)) / rows, (w - 6f * (n - 1)) / n / 0.72f, 190f), rows) }
    return even.maxByOrNull { it.second }?.takeIf { it.second >= usual.second } ?: usual
}

/** 848: what stands in the room a short list leaves: covers of the category's games you haven't tried, as many as fit whole. A tap goes to one. */
@Composable
internal fun LowerRest(c: StyleCtx, look: LowerLook, modifier: Modifier) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val (word, order) = remember(keys, c.state.lastPlayedAt) { lowerUntried(keys, c.state.lastPlayedAt) }
    if (order.isNotEmpty()) Column(modifier.padding(horizontal = 8.dp)) {
        CCaption(word, look)
        Spacer(Modifier.height(4.dp))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            // (three beside each other at least, a little smaller where the list is narrow)
            val (n, high, rows) = lowerFewGrid(order.size, maxWidth.value, maxHeight.value)
            val itemH = high.dp; val itemW = itemH * 0.72f
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (line in order.take(n * rows).chunked(n)) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in line) LowerTile(c, look, i, false, Modifier.width(itemW).height(itemH), id = "lh-rest-$i")
                }
            }
        }
    }
}

/** 849: a list with nothing in it yet: its words, and under them the covers of games to begin with - it was one line in an empty box. */
@Composable
internal fun LowerNothing(c: StyleCtx, look: LowerLook, words: String, modifier: Modifier) = BoxWithConstraints(modifier) {
    val high = maxHeight >= (LOWER_REST_DP + 70f).dp
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.padding(8.dp)) { LowerText(words, look.muted, 13f, look, lines = 3) }
        if (high) LowerRest(c, look, Modifier.fillMaxWidth().weight(1f))
    }
}

/** 848: [rows] on top in the height they need ([used]), the covers of [LowerRest] in what is left, where that is enough for them. */
@Composable
internal fun LowerListAndRest(c: StyleCtx, look: LowerLook, used: androidx.compose.ui.unit.Dp, room: androidx.compose.ui.unit.Dp, rows: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        rows()
        if (room - used >= LOWER_REST_DP.dp + 8.dp) { Spacer(Modifier.height(8.dp)); LowerRest(c, look, Modifier.fillMaxWidth().height(room - used - 8.dp)) }
    }
}
