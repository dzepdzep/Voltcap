package com.shelf.launcher.ui

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import kotlin.math.abs

/*
 * Update 889: a finger moves the games in the home layouts that only knew taps. One place for all of them, on the whole home: what
 * scrolls, slides or is dragged on its own (lists, sliders, the parts you move, a player's bar) takes its touch first and is as before.
 * A swipe does what the D-pad does there: along a row game by game, a page or a column at a time in the grids, between Cinema's and
 * Arctic hub's rows, up and down Cross menu's list (sideways its categories). With Endless on it goes round, the way you swipe.
 */

/** How a home without a swipe of its own takes one. */
internal enum class HomeSwipe { NONE, ROW, COLUMN, PAGE, STRIP, ROWS, CROSS }

/** (pure but for the layout's own look) which swipe [layout] takes here; NONE: it has its own. */
internal fun homeSwipeOf(layout: HomeLayout): HomeSwipe = when (layout) {
    HomeLayout.BAR, HomeLayout.SPOT, HomeLayout.HUB, HomeLayout.SHELF, HomeLayout.DISCS, HomeLayout.RESUME -> HomeSwipe.ROW
    HomeLayout.CUSTOM -> if (CustomSceneNow.direction == "column") HomeSwipe.COLUMN else HomeSwipe.ROW
    HomeLayout.LIVE -> HomeSwipe.PAGE
    HomeLayout.CHAN -> if (Features.gridsContinuous.value) HomeSwipe.STRIP else HomeSwipe.PAGE
    HomeLayout.HERO_TILES -> HomeSwipe.STRIP
    HomeLayout.CINEMA, HomeLayout.ARCTIC -> HomeSwipe.ROWS
    HomeLayout.CROSS -> HomeSwipe.CROSS
    else -> HomeSwipe.NONE
}

/** (pure) From game [focus] of [n], [d] (1 / -1) steps of [by] games on: the game, and whether it went round. Null: the end. */
internal fun swipeTo(focus: Int, n: Int, d: Int, by: Int, loop: Boolean): Pair<Int, Boolean>? {
    if (n < 2 || by < 1) return null
    val to = focus + d * by
    if (to in 0 until n) return to to false
    if (by > 1) {
        // The last page / column is shorter: its last game.
        if (d > 0 && focus / by < (n - 1) / by) return n - 1 to false
        if (!loop || n <= by) return null
        return (if (d > 0) focus % by else ((n - 1) / by * by + focus % by).coerceAtMost(n - 1)) to true
    }
    return if (loop) to.mod(n) to true else null
}

/** One step of a swipe over the games of [c]; false at the end of the row. */
private fun swipeStep(layout: HomeLayout, kind: HomeSwipe, c: StyleCtx, d: Int): Boolean {
    val by = when (kind) {
        HomeSwipe.PAGE -> if (layout == HomeLayout.LIVE) StyleNav.livePage else Features.chanCols.value * 3
        HomeSwipe.STRIP -> if (layout == HomeLayout.CHAN) 3 else Features.heroTilesRows.value.coerceIn(1, 2)
        else -> 1
    }
    val (to, round) = swipeTo(c.focus, c.games.size, d, by, loopRowOn(c)) ?: return false
    // (Which way it went, for a row that goes round: EndlessRow.kt.)
    when {
        by == 1 -> StyleLoop.walked += d
        round && layout == HomeLayout.LIVE -> LiveLoop.wrapped(c.focus, to, d)
        round -> StyleLoop.wrapped(d)
    }
    c.actions.select(to)
    return true
}

/** A swipe along the rows of Cinema / Arctic hub ([across]: to the row above / below). */
private fun swipeRows(layout: HomeLayout, c: StyleCtx, across: Boolean, d: Int): Boolean {
    val cinema = layout == HomeLayout.CINEMA
    val rows = if (cinema) CinemaNav.rows else ArcticNav.rows
    val cursor = if (cinema) CinemaNav.cursor else ArcticNav.cursor
    if (cinema) CinemaNav.hero = -1 else ArcticNav.nav = false
    val select: (Int) -> Unit = { i -> c.actions.select(i); if (cinema) CinemaNav.tick++ else ArcticNav.tick++ }
    cursor.follow(rows, c.focus)
    return if (across) cursor.across(rows, d, select) else cursor.along(rows, d, select)
}

/** Update 889: the swipe over a home's games ([homeSwipeOf]); nothing where the layout has its own. */
@Composable
internal fun homeSwipe(c: StyleCtx, layout: HomeLayout): Modifier {
    val kind = homeSwipeOf(layout)
    val now by rememberUpdatedState(c)
    if (kind == HomeSwipe.NONE || c.games.isEmpty()) return Modifier
    return Modifier.pointerInput(layout, kind) {
        // One step for every [stepPx] the finger goes, a page or a category once a swipe; a short flick is one step too.
        val stepPx = 64.dp.toPx(); val flickPx = 20.dp.toPx()
        var acc = 0f; var steps = 0; var upDown = false; var axis = false
        fun go(d: Int) {
            val sideways = !upDown
            val moved = when (kind) {
                HomeSwipe.ROWS -> swipeRows(layout, now, across = upDown, d)
                HomeSwipe.CROSS -> if (sideways) { now.actions.category(d); true } else swipeStep(layout, kind, now, d)
                else -> swipeStep(layout, kind, now, d)
            }
            if (!moved && steps == 0 && sideways) EdgeBump.hit(d)
            steps++
        }
        val once = { kind == HomeSwipe.PAGE || (kind == HomeSwipe.CROSS && !upDown) || (kind == HomeSwipe.ROWS && upDown) }
        fun moved(by: Float) {
            acc += by
            while (abs(acc) >= stepPx) {
                val d = if (acc < 0) 1 else -1
                acc += d * stepPx
                if (!(once() && steps > 0)) go(d)
            }
        }
        val start = { acc = 0f; steps = 0; axis = false; upDown = kind == HomeSwipe.COLUMN }
        val end = { if (steps == 0 && abs(acc) >= flickPx) go(if (acc < 0) 1 else -1) }
        if (kind == HomeSwipe.ROW || kind == HomeSwipe.PAGE || kind == HomeSwipe.STRIP)
            detectHorizontalDragGestures(onDragStart = { start() }, onDragEnd = { end() }) { ch, dx -> ch.consume(); moved(dx) }
        else detectDragGestures(onDragStart = { start() }, onDragEnd = { end() }) { ch, by ->
            ch.consume()
            if (!axis && kind != HomeSwipe.COLUMN) { upDown = abs(by.y) > abs(by.x); axis = true }
            moved(if (upDown) by.y else by.x)
        }
    }
}
