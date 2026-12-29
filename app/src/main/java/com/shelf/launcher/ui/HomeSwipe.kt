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
internal enum class HomeSwipe { NONE, ROW, COLUMN, PAGE, STRIP, LINES, ROWS, CROSS, CUBE, POCKET }

/** (pure but for the layout's own look) which swipe [layout] takes here; NONE: it has its own (the Twin layouts in the panel with their games). */
internal fun homeSwipeOf(layout: HomeLayout): HomeSwipe = when (layout) {
    HomeLayout.BAR, HomeLayout.SPOT, HomeLayout.HUB, HomeLayout.SHELF, HomeLayout.DISCS, HomeLayout.RESUME, HomeLayout.DASH -> HomeSwipe.ROW
    HomeLayout.CUSTOM -> if (CustomSceneNow.direction == "column") HomeSwipe.COLUMN else HomeSwipe.ROW
    HomeLayout.LIVE -> HomeSwipe.PAGE
    HomeLayout.CHAN -> if (Features.gridsContinuous.value) HomeSwipe.STRIP else HomeSwipe.PAGE
    HomeLayout.HERO_TILES -> HomeSwipe.STRIP
    HomeLayout.CINEMA, HomeLayout.ARCTIC -> HomeSwipe.ROWS
    HomeLayout.CROSS -> HomeSwipe.CROSS
    HomeLayout.CUBE -> HomeSwipe.CUBE // 891 (D893)
    HomeLayout.POCKET_CLASSIC -> HomeSwipe.POCKET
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

/** One step of a swipe from game [at] of [c]: the game it goes to, null at the end of the row. */
private fun swipeStep(layout: HomeLayout, kind: HomeSwipe, c: StyleCtx, at: Int, d: Int): Int? {
    val by = when (kind) {
        HomeSwipe.PAGE -> if (layout == HomeLayout.LIVE) StyleNav.livePage else Features.chanCols.value * 3
        HomeSwipe.STRIP -> when (layout) {
            HomeLayout.CHAN -> 3
            HomeLayout.TWIN_SHOWCASE -> TwinShowNav.rows.coerceIn(1, 3)
            else -> Features.heroTilesRows.value.coerceIn(1, 2)
        }
        HomeSwipe.LINES -> TwinNav.cols.coerceAtLeast(1)
        else -> 1
    }
    val (to, round) = swipeTo(at, c.games.size, d, by, kind != HomeSwipe.LINES && loopRowOn(c)) ?: return null
    // (Which way it went, for a row that goes round: EndlessRow.kt.)
    when {
        kind == HomeSwipe.LINES -> StyleLoop.walked += to - at // (its grid counts every game, twinIconsKey)
        by == 1 -> StyleLoop.walked += d
        round && layout == HomeLayout.LIVE -> LiveLoop.wrapped(at, to, d)
        round -> StyleLoop.wrapped(d)
    }
    c.actions.select(to)
    return to
}

/** A swipe along the rows of Cinema / Arctic hub ([across]: to the row above / below). */
private fun swipeRows(layout: HomeLayout, c: StyleCtx, at: Int, across: Boolean, d: Int): Int? {
    val cinema = layout == HomeLayout.CINEMA
    val rows = if (cinema) CinemaNav.rows else ArcticNav.rows
    val cursor = if (cinema) CinemaNav.cursor else ArcticNav.cursor
    if (cinema) CinemaNav.hero = -1 else ArcticNav.nav = false
    var to = at
    val select: (Int) -> Unit = { i -> to = i; c.actions.select(i); if (cinema) CinemaNav.tick++ else ArcticNav.tick++ }
    cursor.follow(rows, at)
    return if (if (across) cursor.across(rows, d, select) else cursor.along(rows, d, select)) to else null
}

/** 891 (D893): a swipe beside the big cube turns or tips it as one on it does; over its games it goes along them. */
private fun swipeCube(c: StyleCtx, at: Int, upDown: Boolean, d: Int): Int? = when {
    CubeHub.active && CubeHub.section == 1 -> if (upDown) null else { CubeHub.sysFocus += d; cubeSound(UiSound.MOVE); at }
    !CubeHub.active && CubeNav.homeOn && CubeNav.page == CubeNav.Page.HOME -> { if (upDown) cubeTip(d, ::cubeSound) else cubeTurn(c, d, ::cubeSound); at }
    else -> if (upDown) null else swipeStep(HomeLayout.CUBE, HomeSwipe.ROW, c, at, d)
}

/** Update 889: the swipe over a home's games ([homeSwipeOf]); nothing where the layout has its own. */
@Composable
internal fun homeSwipe(c: StyleCtx, layout: HomeLayout, kind: HomeSwipe = homeSwipeOf(layout)): Modifier {
    val now by rememberUpdatedState(c)
    if (kind == HomeSwipe.NONE || c.games.isEmpty()) return Modifier
    return Modifier.pointerInput(layout, kind) {
        // One step for every [stepPx] the finger goes, a page or a category once a swipe; a short flick is one step too.
        val stepPx = 64.dp.toPx(); val flickPx = 20.dp.toPx()
        var acc = 0f; var steps = 0; var upDown = false; var axis = false
        // The game the finger is on: a quick swipe takes two steps before the home has drawn the first.
        var at = 0
        fun go(d: Int) {
            val sideways = !upDown
            val moved = when (kind) {
                HomeSwipe.ROWS -> swipeRows(layout, now, at, across = upDown, d)
                HomeSwipe.CROSS -> if (sideways) { now.actions.category(d); at } else swipeStep(layout, kind, now, at, d)
                HomeSwipe.CUBE -> swipeCube(now, at, upDown, d)
                HomeSwipe.POCKET -> if (PocketNav.page == PocketNav.Page.HOME) swipeStep(layout, HomeSwipe.ROW, now, at, d) else pocketTurnPage(now, d)
                else -> swipeStep(layout, kind, now, at, d)
            }
            if (moved != null) at = moved
            if (moved == null && steps == 0 && sideways) EdgeBump.hit(d)
            steps++
        }
        val once = { kind == HomeSwipe.PAGE || (kind == HomeSwipe.CROSS && !upDown) || (kind == HomeSwipe.ROWS && upDown) || (kind == HomeSwipe.POCKET && PocketNav.page != PocketNav.Page.HOME) }
        fun moved(by: Float) {
            acc += by
            while (abs(acc) >= stepPx) {
                val d = if (acc < 0) 1 else -1
                acc += d * stepPx
                if (!(once() && steps > 0)) go(d)
            }
        }
        val start = { acc = 0f; steps = 0; axis = false; upDown = kind == HomeSwipe.COLUMN || kind == HomeSwipe.LINES; at = now.focus }
        val end = { if (steps == 0 && abs(acc) >= flickPx) go(if (acc < 0) 1 else -1) }
        if (kind == HomeSwipe.ROW || kind == HomeSwipe.PAGE || kind == HomeSwipe.STRIP || kind == HomeSwipe.POCKET)
            detectHorizontalDragGestures(onDragStart = { start() }, onDragEnd = { end() }) { ch, dx -> ch.consume(); moved(dx) }
        else detectDragGestures(onDragStart = { start() }, onDragEnd = { end() }) { ch, by ->
            ch.consume()
            if (!axis && kind != HomeSwipe.COLUMN && kind != HomeSwipe.LINES) { upDown = abs(by.y) > abs(by.x); axis = true }
            moved(if (upDown) by.y else by.x)
        }
    }
}
