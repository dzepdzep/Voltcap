package com.shelf.launcher.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * 529k (owner, 13 Nov: every layout's own Details / Stats / Options / Achievements pages, "literally all popups" - not the shared
 * expanded page in the layout's colours): the shelf family - Game shelf, Case stacks, Console stack, Coverflow details (one window
 * scene, INDEX_CARD). Their pages are further cards of the same make: the next index card is drawn up out of the shelf's slot
 * (from below) over the one it replaces, which sinks back a little and fades; going back runs it the other way. The case, the
 * module, the big cover and the card's own wood / slate / metal stay put - the window never turns into another design.
 */

/** The shelf family's pages in key order (Info, Details, Achievements, Options; L1 / R1 walk them). */
internal val SHELF_TABS = listOf(WinPage.MAIN, WinPage.DETAILS, WinPage.TROPHIES, WinPage.OPTIONS)

/** The room a shelf-family page asks for: most of the window's height, so a list has whole rows (Pure). */
internal fun shelfPageHeight(maxH: Dp): Dp = (maxH * 0.86f).coerceAtLeast(200.dp)

/**
 * The inside of a shelf-family card: [main] (Info, as each window draws it) or one of its pages - the page's name on the card's
 * label, the game's name, the page in a well of the card's own ground ([well]) and the card's keys ([key], each window's own
 * style). A page change draws the next card up from the slot; with animations off it is immediate. [main] gets `live` = false
 * for the copy on its way out: its keys must not keep focus requesters (WinAction.inert).
 */
@Composable
internal fun ShelfFamilyPages(
    ctx: WinSceneCtx,
    modifier: Modifier,
    label: Color,
    ink: Color,
    well: Color,
    /** A page's key drawn as a full-width bar of this window's own make (SceneKey(wide = true)) - [PageBars] sets its width. */
    key: @Composable (WinAction) -> Unit,
    /** 529o: false where the window already shows the game's name in full beside the card (Coverflow details: the home's big
     *  title next to the case) - the page's card then spends that room on the page. */
    nameOnCard: Boolean = true,
    /** 529o: the height of a page's card; Coverflow details gives its pages the whole panel (the Info panel is shorter). */
    pageHeight: Dp = shelfPageHeight(ctx.maxH),
    main: @Composable ColumnScope.(live: Boolean, keys: List<WinAction>) -> Unit
) {
    val anim = rememberAnimationsEnabled()
    val tabs = SHELF_TABS.filter { it in ctx.pages }
    val keysOf = rememberPageKeys(ctx)
    AnimatedContent(
        targetState = ctx.page,
        transitionSpec = {
            val dir = pageDirection(tabs, initialState, targetState)
            if (!anim) EnterTransition.None togetherWith ExitTransition.None
            // (Forward: the next card rises out of the slot; back: the card drops back and the one before comes down to it.)
            // (529l, frame review k529s1: the leaving card faded over the whole 280 ms while the new one was already whole after
            // 110 ms - for several frames both names and both texts read through each other. The leaving card is gone in 90 ms
            // and the new one fades in just behind it, so there is one readable card per frame.)
            else (slideInVertically(tween(NATIVE_PAGE_MS, easing = FastOutSlowInEasing)) { h -> h * dir / 3 } + fadeIn(tween(150, delayMillis = 60))) togetherWith
                (slideOutVertically(tween(NATIVE_PAGE_MS, easing = FastOutSlowInEasing)) { h -> -h * dir / 10 } + fadeOut(tween(90)))
        },
        contentKey = { it },
        modifier = modifier.onPreviewKeyEvent { e ->
            // (L1 / R1 walk Info, Details, Achievements, Options - as their keys open them, as on Tile home and Storage boxes.)
            if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val step = when (e.key) { Key.ButtonL1 -> -1; Key.ButtonR1 -> 1; else -> return@onPreviewKeyEvent false }
            val to = pageStep(tabs, ctx.page, step)
            if (to != ctx.page) ctx.open(to)
            true
        },
        label = "shelfPage"
    ) { p ->
        val live = p == ctx.page
        androidx.compose.runtime.CompositionLocalProvider(LocalShownPage provides p) {
        if (p == WinPage.MAIN) Column { main(live, keysOf(p, live)) }
        else Column(Modifier.height(pageHeight)) {
            // (529r, owner P0 - KONKR ×1.3: the page's name and the game's name on two lines of their own left the Achievements card
            // no room for its first row. With large text they share one heading - the page's name in the label's caps, the game's
            // name after it in whole words - nothing dropped, nothing smaller than asked.)
            if (nameOnCard && bigPageText()) {
                PageHeading(winPageTitle(p), ctx.name, label, ink, oneLine = ctx.pageTight())
                Spacer(Modifier.height(4.dp))
            } else {
                Text(winPageTitle(p).uppercase(), color = label, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                if (nameOnCard) StableFullText(ctx.name, color = ink, fontSize = 17.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false)
                Spacer(Modifier.height(if (nameOnCard) 8.dp else 6.dp))
            }
            val big = bigPageText()
            Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(well).padding(if (big) 5.dp else 6.dp)) {
                // (The page draws on this card's well, without the case and name the card already shows.)
                // (682aa, P2 batch 5: the card's own catalogue, checklist and entries - WinPagesShelf.kt; the shared rows are gone.)
                OwnPageRoom(ctx, p) { ShelfCardPage(ctx, p, live, ink, label, Modifier.fillMaxSize()) }
            }
            Spacer(Modifier.height(if (big) 6.dp else 8.dp))
            // (529o, owner #15 6866376184: the page's keys as full-width bars like the Info card's, not short mixed-width keys with
            // Back alone on a second row; their room is reserved under the well, which gets the rest.)
            PageBars(keysOf(p, live), 6.dp, page = true) { key(it) }
        }
        }
    }
}

/**
 * 529m (KONKR frame review k529l2): the page a native page scene's copy is drawing - the leaving copy of a page change draws
 * its own page, not the one that is opening (Game shelf's leaving Info card showed the Details body with a second cover for
 * the whole change). Null outside a page change: [WinSceneCtx.page].
 */
internal val LocalShownPage = androidx.compose.runtime.compositionLocalOf<WinPage?> { null }

/**
 * 529m: each page's own keys as they last were while it was open, for the copy that is leaving (its keys were the opening
 * page's: Details' card showed "Full list"). Inert for a copy that is not live (WinAction.inert).
 */
@Composable
internal fun rememberPageKeys(ctx: WinSceneCtx): (WinPage, Boolean) -> List<WinAction> {
    val seen = androidx.compose.runtime.remember { HashMap<WinPage, List<WinAction>>() }
    val now = sceneKeys(ctx)
    seen[ctx.page] = now
    return { p, live -> (if (p == ctx.page) now else seen[p] ?: now).map { if (live) it else it.inert() } }
}

/**
 * 529o (owner, #15 6866376184 - compact pages): a page's keys as bars that span the card, as few rows as keep every word whole
 * on one line (Play | Full list | Back), each row exactly the card's width and its bars the same height - never short keys with
 * Back left alone on a second line, and not three stacked bars that squeeze the page. [key] draws a bar that fills
 * the width it is given (SceneKey(wide = true)).
 */
@Composable
internal fun PageBars(keys: List<WinAction>, gap: Dp,
    /** 682aa: a window's own page (not its main page) - Play keeps the first of two slots (see below). */
    page: Boolean = false, key: @Composable (WinAction) -> Unit) {
    // (673g, owner brief 15 Nov - "Horizontal = one scrollable row", identical buttons: the page's bars are one row of equal
    // bars spanning the card where they fit, scrolling a whole bar at a time where they don't (UniformKeyRow) - no longer as few
    // rows as kept every word whole with the bars sharing out the width by their words (529o).)
    // (682aa, batch 5 sheet: on Options - Play alone - Play was a short bar in the middle, on Details / Achievements the left
    // half. A page's row has two slots: Play keeps the first half with or without the page's own key.)
    UniformKeyRow(keys.filterNot { it.status }, gap, slots = if (page) PAGE_SLOTS else 0, key = key)
}

/**
 * 529o: which bars share a row - the fewest rows in which every bar's word fits on one line (at most three to a row); among
 * those, the order closest to the keys' own (Play first). Play | Full details | Back too wide for one row at large text becomes
 * Play | Back over a whole-width Full details, not three stacked bars.
 */
internal fun pageBarRows(need: List<Int>, width: Int, gap: Int): List<List<Int>> {
    val n = need.size
    if (n == 0) return emptyList()
    fun fits(row: List<Int>) = row.size == 1 || row.size <= 3 && row.sumOf { need[it] } + gap * (row.size - 1) <= width
    for (k in 1..n) {
        var best: List<List<Int>>? = null; var bestCost = Int.MAX_VALUE
        // every way to put the bars into k rows (row of each bar), rows ordered by their first bar, bars in their own order
        val total = Math.pow(k.toDouble(), n.toDouble()).toInt()
        for (code in 0 until total) {
            var c = code
            val rows = List(k) { ArrayList<Int>() }
            for (i in 0 until n) { rows[c % k].add(i); c /= k }
            if (rows.any { it.isEmpty() }) continue
            if (rows.zipWithNext().any { (x, y) -> x.first() > y.first() }) continue
            if (!rows.all { fits(it) }) continue
            val flat = rows.flatten()
            val cost = flat.indices.sumOf { kotlin.math.abs(flat[it] - it) }
            if (cost < bestCost) { bestCost = cost; best = rows }
        }
        if (best != null) return best
    }
    return need.indices.map { listOf(it) }
}

/**
 * 529o (owner #15 6866376184: "a deliberate usable content area plus clear scrolling affordances"): a page's list scrolls as
 * before; on a native page (a layout's own Details / Achievements / Options card) its edge fades where rows run on and a slim
 * bar along its right edge shows how much more there is and where the view is. Elsewhere it is the plain verticalScroll.
 */
@Composable
internal fun Modifier.pageScroll(state: androidx.compose.foundation.ScrollState = androidx.compose.foundation.rememberScrollState()): Modifier {
    val host = LocalNativePageHost.current ?: return this.then(Modifier.verticalScroll(state))
    return this.pageScrollCue(state, if (host.dark) Color.White else Color(0xFF2E3640)).verticalScroll(state)
}

/**
 * 529o / 529r: [pageScroll]'s cue - a slim scroll bar along the list's right edge (where the rows have their margin), its
 * length the share of the list in view, its place where the view is; drawn over the faded edge, never faded itself; it reads
 * the scroll while drawing. (529r, KONKR ×1.3 sp529s13: the round chevron at the bottom centre lay over the last whole row's
 * description - Console stack - so it is a bar at the edge now, never over a word.)
 */
internal fun Modifier.pageScrollCue(state: androidx.compose.foundation.ScrollState, ink: Color): Modifier =
    this.drawWithContent {
        drawContent()
        val max = state.maxValue
        if (max <= 0 || max == Int.MAX_VALUE) return@drawWithContent
        val vh = size.height
        val w = 3.dp.toPx(); val inset = 1.dp.toPx()
        val thumb = (vh * vh / (vh + max)).coerceAtLeast(18.dp.toPx()).coerceAtMost(vh)
        val y = (vh - thumb) * (state.value.toFloat() / max)
        val x = size.width - w - inset
        drawRoundRect(ink.copy(alpha = 0.16f), androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Size(w, vh),
            androidx.compose.ui.geometry.CornerRadius(w / 2f))
        drawRoundRect(ink.copy(alpha = 0.7f), androidx.compose.ui.geometry.Offset(x, y), androidx.compose.ui.geometry.Size(w, thumb),
            androidx.compose.ui.geometry.CornerRadius(w / 2f))
    }.sceneFadeEdges(state, 22.dp)

/** 529o: the widths of one row of bars - each its word's width plus an equal part of the room left, the row exactly [width]. */
internal fun pageBarWidths(need: List<Int>, width: Int, gap: Int, fixed: List<Boolean> = need.map { false }): List<Int> {
    if (need.isEmpty()) return emptyList()
    if (need.size == 1) return listOf(if (fixed[0]) need[0] else width)
    val inner = width - gap * (need.size - 1)
    val grow = need.indices.filter { !fixed[it] }
    if (grow.isEmpty()) return need
    val spare = (inner - need.sum()).coerceAtLeast(0)
    val ws = need.indices.map { if (fixed[it]) need[it] else need[it] + spare / grow.size }.toMutableList()
    // a row that is too narrow for the words shares the room evenly (a fixed key keeps its size); the last bar takes the rounding
    if (need.sum() > inner) {
        val left = inner - need.indices.filter { fixed[it] }.sumOf { need[it] }
        for (i in grow) ws[i] = (left / grow.size).coerceAtLeast(0)
    }
    val last = grow.last()
    ws[last] = inner - ws.indices.filter { it != last }.sumOf { ws[it] }
    return ws
}

/** 893: one of the window's own pages on a low screen with large text (under 230 dp for the text's size): its head keeps to one line. */
@Composable
internal fun WinSceneCtx.pageTight(): Boolean = page != WinPage.MAIN && maxH / androidx.compose.ui.platform.LocalDensity.current.fontScale < 230.dp

/** 894 (D907): the largest letters of an achievements page in a low window ([pageTight]). */
internal const val TIGHT_ROWS_FONT = 1.25f

/** 894 (D907): inside an achievements page drawn at [TIGHT_ROWS_FONT]: its head leaves out what is only for show, so an achievement is whole. */
internal val LocalTightRows = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
internal fun tightRowsOn(ctx: WinSceneCtx, p: WinPage): Boolean =
    androidx.compose.ui.platform.LocalDensity.current.fontScale.let { p == WinPage.TROPHIES && it > TIGHT_ROWS_FONT && ctx.maxH / it < 230.dp }

/** 894 (D907): the density page [p] is drawn at: in a low window with very large text its achievements keep to [TIGHT_ROWS_FONT] - at 1.6 not one of them was whole. */
@Composable
internal fun pageDensity(ctx: WinSceneCtx, p: WinPage): androidx.compose.ui.unit.Density {
    val d = androidx.compose.ui.platform.LocalDensity.current
    val step = tightRowsOn(ctx, p)
    return androidx.compose.runtime.remember(d, step) { if (step) androidx.compose.ui.unit.Density(d.density, TIGHT_ROWS_FONT) else d }
}

/** 893: the lines the game's name takes: [n], but one sliding line on a page of a low window with large text ([pageTight]) - the name took the page's room there. */
@Composable
internal fun WinSceneCtx.nameLines(n: Int): Int = if (pageTight()) 1 else n

/** 893: the console in a window's head: its short name where the page needs the room ([pageTight]). */
internal val WinSceneCtx.headConsole: String
    @Composable get() = if (pageTight()) com.shelf.launcher.data.ConsoleNames.short(g.platform).ifBlank { console } else console

/** 529r: the text is drawn larger than standard (×1.15 or more) - a page's chrome then gives its room to the page. */
@Composable
internal fun bigPageText(): Boolean = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.1f

/**
 * 529r: a page's heading on one line with large text - "ACHIEVEMENTS  Shadow of the Colossus": the page's name in [label]'s
 * caps, the game's name after it in [ink], wrapping in whole words (never cut, never smaller than asked).
 */
@Composable
internal fun PageHeading(page: String, name: String, label: Color, ink: Color, pageSize: androidx.compose.ui.unit.TextUnit = 11.sp,
    nameSize: androidx.compose.ui.unit.TextUnit = 17.sp, caps: Boolean = true, oneLine: Boolean = false) {
    // (893: on a low screen the page keeps its room: the page's name, and the game's on the same line, sliding)
    if (oneLine) { Row(verticalAlignment = Alignment.CenterVertically) {
        Text(if (caps) page.uppercase() else page, color = label, fontSize = pageSize, fontWeight = FontWeight.Black, letterSpacing = if (caps) 1.5.sp else 0.sp, maxLines = 1, softWrap = false)
        Spacer(Modifier.width(8.dp))
        StableFullText(name, color = ink, fontSize = nameSize, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false, modifier = Modifier.weight(1f))
    }; return }
    val t = androidx.compose.ui.text.buildAnnotatedString {
        withStyle(androidx.compose.ui.text.SpanStyle(color = label, fontSize = pageSize, fontWeight = FontWeight.Black, letterSpacing = if (caps) 1.5.sp else 0.sp)) {
            append(if (caps) page.uppercase() else page)
        }
        append("  ")
        withStyle(androidx.compose.ui.text.SpanStyle(color = ink, fontSize = nameSize, fontWeight = FontWeight.Bold)) { append(name) }
    }
    Text(t, lineHeight = nameSize * 1.3f)
}
