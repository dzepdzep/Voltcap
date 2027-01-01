package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features

/*
 * Next version: the collections Cinema and Arctic hub show as rows (Netflix-like rows / Arctic widgets). Each row is a
 * list of positions in the category's own game list (StyleCtx.games), so picking a game in any row is the same
 * StyleActions.select as everywhere else — the game window, Play, the background and the second screen all follow.
 */

/** One row: its title and the games in it, as positions in StyleCtx.games. */
internal class HomeRow(val key: String, val title: String, val games: List<Int>)

/** Which rows a layout shows (its own switches). */
internal class HomeRowSwitches(val continuePlaying: Boolean, val favourites: Boolean, val mostPlayed: Boolean, val notPlayed: Boolean)

/**
 * The rows for [c]: Continue playing (newest first), the category itself, Your favourites, Most played and Not played
 * yet — each only when it has games. The category's own row is always there (it holds every game, so the game you're on
 * is always in some row).
 */
internal fun homeRows(c: StyleCtx, on: HomeRowSwitches): List<HomeRow> {
    val n = c.games.size
    if (n == 0) return emptyList()
    val rows = ArrayList<HomeRow>()
    val idx = (0 until n)
    if (on.continuePlaying) {
        val played = idx.filter { c.lastPlayed(c.games[it]) != null }.sortedByDescending { c.lastPlayed(c.games[it]) ?: 0L }.take(20)
        if (played.isNotEmpty()) rows += HomeRow("continue", "Continue playing", played)
    }
    rows += HomeRow("all", c.categoryLabel, idx.toList())
    if (on.favourites) {
        val fav = idx.filter { c.games[it].stableKey in c.state.favorites }
        if (fav.isNotEmpty()) rows += HomeRow("fav", "Your favorites", fav)
    }
    if (on.mostPlayed) {
        val most = idx.filter { (c.playtime(c.games[it]) ?: 0L) > 0L }.sortedByDescending { c.playtime(c.games[it]) ?: 0L }.take(15)
        if (most.size >= 2) rows += HomeRow("most", "Most played", most)
    }
    if (on.notPlayed) {
        val fresh = idx.filter { c.lastPlayed(c.games[it]) == null && c.playtime(c.games[it]) == null }.take(30)
        if (fresh.isNotEmpty() && fresh.size < n) rows += HomeRow("new", "Not played yet", fresh)
    }
    return rows
}

/** Where the controller is in a row layout: the row, and the place in each row it was last on. */
internal class RowCursor {
    var row = 0
    val cols = HashMap<String, Int>()

    /** Keeps the cursor on [focus] (the game you're on may have changed elsewhere: a category step, a search). */
    fun follow(rows: List<HomeRow>, focus: Int) {
        if (rows.isEmpty()) { row = 0; return }
        row = row.coerceIn(0, rows.lastIndex)
        val r = rows[row]
        val at = cols[r.key]?.let { r.games.getOrNull(it) }
        if (at == focus) return
        val here = r.games.indexOf(focus)
        if (here >= 0) { cols[r.key] = here; if (QaTrace.on) QaTrace.rowPos = focus to "${r.key}:$here"; return }
        // Another row has it: the category's row always does.
        val k = rows.indexOfFirst { it.key == "all" }.coerceAtLeast(0)
        row = k; cols[rows[k].key] = rows[k].games.indexOf(focus).coerceAtLeast(0)
        if (QaTrace.on) QaTrace.rowPos = focus to "${rows[k].key}:${cols[rows[k].key]}"
    }

    fun col(rows: List<HomeRow>): Int = rows.getOrNull(row)?.let { (cols[it.key] ?: 0).coerceIn(0, (it.games.size - 1).coerceAtLeast(0)) } ?: 0

    /** ◀ ▶: the game [d] along the row (false at its end). */
    fun along(rows: List<HomeRow>, d: Int, select: (Int) -> Unit): Boolean {
        val r = rows.getOrNull(row) ?: return false
        val now = col(rows); val to = now + d
        if (to !in r.games.indices) return false
        cols[r.key] = to; if (QaTrace.on) QaTrace.rowPos = r.games[to] to "${r.key}:$to"; select(r.games[to]); return true
    }

    /** ▲ ▼: the row [d] away, on the game it was last on there (false past the first / last row). */
    fun across(rows: List<HomeRow>, d: Int, select: (Int) -> Unit): Boolean {
        val to = row + d
        if (to !in rows.indices) return false
        row = to
        val r = rows[to]
        val c = (cols[r.key] ?: 0).coerceIn(0, r.games.lastIndex)
        cols[r.key] = c; if (QaTrace.on) QaTrace.rowPos = r.games[c] to "${r.key}:$c"; select(r.games[c]); return true
    }
}

/**
 * A story longer than its box rolls up slowly, holds at the end, and comes back (R18: all of it can be read, nothing cut
 * with "…"). It rests with the home screen (HomeIdle.calm) and starts again from the top for each game.
 */
@Composable
internal fun RollingStory(
    text: String, color: Color, fontSize: TextUnit, lineHeight: TextUnit, height: Dp, modifier: Modifier = Modifier, roll: Boolean = true,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    /** 940: a story shorter than [height] takes only its own height. */
    wrap: Boolean = false
) {
    val scroll: ScrollState = rememberScrollState()
    val calm = HomeIdle.calm
    val animate = rememberAnimationsEnabled()
    LaunchedEffect(text, roll, calm, animate) {
        scroll.scrollTo(0)
        if (!roll || calm || !animate) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(3500)
            val max = scroll.maxValue
            if (max <= 0) return@LaunchedEffect
            scroll.animateScrollTo(max, tween((max * 22).coerceIn(1500, 30_000), easing = LinearEasing))
            kotlinx.coroutines.delay(3000)
            scroll.animateScrollTo(0, tween(600))
        }
    }
    Box(modifier.then(if (wrap) Modifier.heightIn(max = height) else Modifier.height(height)).sceneFadeEdges(scroll, 14.dp).verticalScroll(scroll, enabled = true)) {
        Text(text, color = color, fontSize = fontSize, lineHeight = lineHeight, fontFamily = fontFamily)
    }
}

/**
 * Update 361 (Thor): the game's logo, or [name] drawn by [text] when it has none — or when its "logo" turns out to be a
 * square picture (a cover saved as the logo), which showed as a tiny box where the name belongs.
 */
/** 871 (D809): [picture] draws [logo] and calls its argument when it can't be loaded; then, or without a logo, the name ([text]) stands there. */
@Composable
internal fun LogoElseName(logo: String?, picture: @Composable (url: String, failed: () -> Unit) -> Unit, text: @Composable () -> Unit) {
    var failed by androidx.compose.runtime.remember(logo) { androidx.compose.runtime.mutableStateOf(logo != null && LogoAspects.isFailed(logo)) }
    if (logo == null || failed) text() else picture(logo) { LogoAspects.noteFailed(logo); failed = true }
}

/** 888: how long a logo may take before its game's name stands in for it. */
private const val LOGO_LATE_MS = 300L

/** 890 (D888): whether a logo is still on its way after [LOGO_LATE_MS] ([late]: its game's name stands in the place until it has [arrived]). */
internal class LogoWait {
    private var here = false
    var late by androidx.compose.runtime.mutableStateOf(false)
        private set
    fun arrived() { here = true; late = false }
    fun over() { late = !here }
}

@Composable
internal fun rememberLogoWait(logo: String?): LogoWait {
    val wait = androidx.compose.runtime.remember(logo) { LogoWait() }
    if (logo != null) androidx.compose.runtime.LaunchedEffect(logo) { kotlinx.coroutines.delay(LOGO_LATE_MS); wait.over() }
    return wait
}

@Composable
internal fun LogoOrName(logo: String?, name: String, modifier: Modifier, text: @Composable () -> Unit) {
    // (Update 503, Thor + late-art fixture, Arctic: a game whose logo can't be read — or is square, shown as its name — had a
    // blank title for as long as the read took, then its name, on EVERY visit: the title "jumped in" each time. What a logo
    // turned out to be (failed / its shape) is remembered for the session (LogoAspects), so later visits show the name at once;
    // a logo that is in memory draws in the first frame as before.)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var square by androidx.compose.runtime.remember(logo) {
        androidx.compose.runtime.mutableStateOf(logo != null && (LogoAspects.isFailed(logo) || (LogoAspects.of(ctx, logo)?.let { it < 1.4f } == true)))
    }
    // (Update 363: one slot of a fixed size whichever it is — a logo, the name, or nothing yet while the logo loads — so the
    // facts and buttons under it never move when a game with a logo follows one without, or its picture arrives.)
    val wait = rememberLogoWait(logo) // (890, D888: nothing at all stood there for as long as a first download took)
    Box(modifier, contentAlignment = androidx.compose.ui.Alignment.CenterStart) {
        if (logo == null || square || wait.late) text()
        if (logo != null && !square) coil.compose.AsyncImage(
            rememberStyleArtRequest(logo, trim = true), name, contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            alignment = androidx.compose.ui.Alignment.CenterStart, modifier = Modifier.fillMaxSize(),
            onSuccess = { st ->
                wait.arrived()
                LogoAspects.note(logo, st.result.drawable, ctx)
                val sz = st.painter.intrinsicSize
                if (sz.width > 0f && sz.height > 0f && sz.width / sz.height < 1.4f) square = true
            },
            onError = { LogoAspects.noteFailed(logo); square = true }
        )
    }
}
