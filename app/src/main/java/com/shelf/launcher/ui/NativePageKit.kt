package com.shelf.launcher.ui

import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.modifier.modifierLocalProvider
import kotlinx.coroutines.ensureActive
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.focus.onFocusChanged
import kotlinx.coroutines.launch
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.RaAchievementDetail

/*
 * P2 (owner 17 Nov 21:31): the 40 layouts that still opened the shared expanded page get Details / Achievements / Options of
 * their own, each drawn the way its home is drawn - "not the shared pages in different borders". This kit is the part they share
 * and nothing more: the data (the facts, the story, the achievements in the chosen order, the options) and the behaviour (L1 / R1
 * walk the pages (nativeBumpers, on the window's root); the leaving copy's rows do nothing when pressed; the page's first row takes the list focus; move / select sounds; a
 * touch box of at least 32 dp; lists scroll with the D-pad and show a scroll cue). Every layout keeps its own look, its own
 * page names and its own motion. The first family: Record crate (WinPagesCrate.kt).
 */

/** One fact of the game for a native page (label, value) - the same facts every window lists (sceneFacts). */
internal data class NativeFact(val label: String, val value: String)

internal fun nativeFacts(ctx: WinSceneCtx, omit: Set<String> = emptySet()): List<NativeFact> =
    shownFacts(ctx, omit).map { NativeFact(it.first, it.second) }

/** 870 (pure): how many facts stand side by side in [width] (all in dp): as many [cell]s as fit, at most [max] - and fewer, wider ones
 *  where that takes no more rows. */
internal fun nativeFactCols(width: Float, cell: Float, gap: Float, n: Int, max: Int = 3): Int {
    if (n <= 1 || cell <= 0f) return 1
    var cols = ((width + gap) / (cell + gap)).toInt().coerceIn(1, minOf(max, n))
    fun rows(c: Int) = (n + c - 1) / c
    while (cols > 1 && rows(cols - 1) == rows(cols)) cols--
    return cols
}

/**
 * 870: a Details page's facts side by side where the page is wide enough - in one column they filled it and the game's story lay out of
 * view under them. Each layout draws its own [content]; a [back] (a card's ground) is as tall as its row; a [rule] stands under each row
 * ([ruleLast]: under the last too). [cell] is the least a fact needs at normal text (larger text needs more); a short last row takes the
 * whole width.
 */
@Composable
internal fun NativeFactGrid(
    facts: List<NativeFact>, cell: Dp, gap: Dp = 4.dp, rowGap: Dp = gap, max: Int = 3,
    rule: (@Composable () -> Unit)? = null, ruleLast: Boolean = true,
    back: (@Composable () -> Unit)? = null,
    content: @Composable (Int, NativeFact) -> Unit
) {
    if (facts.isEmpty()) return
    androidx.compose.ui.layout.Layout(contents = listOf(
        { facts.forEachIndexed { i, f -> Box(propagateMinConstraints = true) { content(i, f) } } },
        { if (back != null) repeat(facts.size) { Box(propagateMinConstraints = true) { back() } } },
        { if (rule != null) repeat(facts.size) { Box(propagateMinConstraints = true) { rule() } } }
    ), modifier = Modifier.fillMaxWidth()) { (cells, backs, rules), c ->
        val w = c.maxWidth; val g = gap.roundToPx(); val n = cells.size
        val cols = nativeFactCols(w.toDp().value, cell.value * fontScale.coerceAtLeast(1f), gap.value, n, max)
        val at = ArrayList<Triple<androidx.compose.ui.layout.Placeable, Int, Int>>()
        var y = 0
        for ((row, idx) in (0 until n).chunked(cols).withIndex()) {
            if (row > 0) y += rowGap.roundToPx()
            val inRow = idx.size
            fun x(i: Int) = (w + g) * i / inRow
            val ps = idx.mapIndexed { i, k -> cells[k].measure(androidx.compose.ui.unit.Constraints.fixedWidth((x(i + 1) - g - x(i)).coerceAtLeast(0))) }
            val h = ps.maxOf { it.height }
            idx.forEachIndexed { i, k ->
                backs.getOrNull(k)?.let { at += Triple(it.measure(androidx.compose.ui.unit.Constraints.fixed(ps[i].width, h)), x(i), y) }
                at += Triple(ps[i], x(i), y + if (backs.isEmpty()) 0 else (h - ps[i].height) / 2)
            }
            y += h
            if (rules.isNotEmpty() && (ruleLast || idx.last() < n - 1)) rules[row].measure(androidx.compose.ui.unit.Constraints.fixedWidth(w)).let { at += Triple(it, 0, y); y += it.height }
        }
        layout(w, y) { at.forEach { (p, x, py) -> p.place(x, py) } }
    }
}

/** 870: a fact's label column, [base] wide at normal text: it grows with the text ("Last played" broke in two or touched its value at x1.3). */
@Composable
internal fun factLabelW(base: Dp): Dp = base * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.4f)

/** 870: a page's order key stands at its line's end - its share of the line kept, its words at the right of it (it hung in mid line). */
internal fun androidx.compose.foundation.layout.RowScope.nativeOrderEnd(): Modifier =
    Modifier.weight(1f).wrapContentWidth(Alignment.End)

/** The achievements a native page shows: in the window's chosen order (Features.winTrophyOrder), and how to step that order. */
internal class NativeTrophies(
    /** The rows to draw now - the first [NATIVE_ROWS_FIRST] at once, the rest added a few a frame once the page has opened
     *  ([nativeRowsShown]). Counts, totals and look-ups use [all]. */
    val list: List<RaAchievementDetail>,
    val order: Features.TrophyOrder,
    val nextOrder: () -> Unit,
    /** Every row of the order in use (839: "Locked only", "Unlocked only" and "Next up" leave some out). */
    val all: List<RaAchievementDetail> = list,
    /** 839: the whole set, whatever the order shows - counts and totals are always the set's. */
    val full: List<RaAchievementDetail> = all
) {
    val earned: Int get() = full.count { it.isUnlocked }
    val total: Int get() = full.size
    val gained: List<RaAchievementDetail> get() = full.filter { it.isUnlocked }
}

/** 682am (D389): rows composed in the page's first frame. */
internal const val NATIVE_ROWS_FIRST = 10
/** 682am (D389): rows added each frame after the page has opened. */
internal const val NATIVE_ROWS_STEP = 3

/** 682am (D389, pure): how many rows to draw - never fewer than were already shown (a list that refreshes or re-sorts keeps
 *  the rows the D-pad may be on), never more than there are. */
internal fun nativeRowsShown(had: Int, total: Int): Int = maxOf(had, minOf(NATIVE_ROWS_FIRST, total)).coerceAtMost(total)

/** How a meter turns the earned share into whole cells (801, D441). */
internal enum class MeterRound { DOWN, NEAREST, UP }

/**
 * 801 (D441 - S1 / S2 re-run 2, RP Classic: the Pocket camera page crashed the QA app - a one-cell meter and `coerceIn(1, cells - 1)`;
 * 800 fixed Camera alone, seven sibling meters kept the same line). The one rule every achievement meter shares, pure and total -
 * it never throws, whatever the numbers (negative, zero, more earned than there are, a one-cell meter, totals near Int.MAX_VALUE):
 *  - nothing earned: no cell lit; everything earned: every cell lit;
 *  - in between: at least one cell and never all of them - a full meter always means complete;
 *  - a ONE-cell meter has no "in between": it lights only when everything is earned (the count beside it says the rest).
 */
internal fun nativeMeterLit(earned: Int, total: Int, cells: Int, round: MeterRound = MeterRound.DOWN): Int {
    if (total <= 0 || cells <= 0) return 0
    val e = earned.coerceIn(0, total)
    if (e == 0) return 0
    if (e == total) return cells
    if (cells == 1) return 0
    val share = e.toLong() * cells
    val t = total.toLong()
    val raw = when (round) {
        MeterRound.DOWN -> share / t
        MeterRound.NEAREST -> (share * 2 + t) / (t * 2)
        MeterRound.UP -> (share + t - 1) / t
    }
    return raw.coerceIn(1L, (cells - 1).toLong()).toInt()
}

@Composable
internal fun rememberNativeTrophies(ctx: WinSceneCtx): NativeTrophies {
    val given = ctx.state.raAchievementDetails[ctx.g.stableKey]
    // (870: an empty description is none - it kept an empty line under the name, which then stood at the row's top.)
    val details = remember(given) { given?.map { if (it.description != null && it.description.isBlank()) it.copy(description = null) else it } }
    val picked = Features.winTrophyOrder.state.value
    val order = remember(details, picked) { trophyOrderFor(details.orEmpty(), picked) }
    val list = remember(details, order) { trophyOrder(details.orEmpty(), order) }
    // (682am, D389 - KONKR atrace kt_big: a 120-achievement game's Achievements page took one 1031 ms frame in Cinema, 194 ms in
    // Arcade - every row composed at once, each with its badge picture and fitted texts. The first rows come at once, the rest a
    // few a frame after the page has slid in: same rows, same order, same look.)
    val shown = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val n = nativeRowsShown(shown.intValue, list.size)
    if (n != shown.intValue) androidx.compose.runtime.SideEffect { shown.intValue = n }
    LaunchedEffect(list) {
        if (shown.intValue >= list.size) return@LaunchedEffect
        kotlinx.coroutines.delay(NATIVE_PAGE_MS.toLong())
        while (shown.intValue < list.size) {
            androidx.compose.runtime.withFrameNanos { }
            shown.intValue = minOf(list.size, maxOf(shown.intValue, NATIVE_ROWS_FIRST) + NATIVE_ROWS_STEP)
        }
    }
    val rows = if (n >= list.size) list else list.subList(0, n)
    return NativeTrophies(rows, order, {
        Features.winTrophyOrder.value = nextTrophyOrder(details.orEmpty(), order)
    }, all = list, full = details.orEmpty())
}

/** The pages a native window walks with L1 / R1, in key order - only those the window offers (ctx.pages). Pure. */
internal fun nativeTabs(pages: Set<WinPage>, order: List<WinPage> = NATIVE_TAB_ORDER): List<WinPage> = order.filter { it in pages }

internal val NATIVE_TAB_ORDER = listOf(WinPage.MAIN, WinPage.DETAILS, WinPage.TROPHIES, WinPage.OPTIONS)

/**
 * The page area of a native window: [content] draws [WinPage.MAIN] or a page, the layout's own [move] carries one to the
 * next (forward +1 / back -1, never with animations off), L1 / R1 walk the [tabs]. The copy on its way out gets `live` = false
 * (its rows take no focus and no click - WinAction.inert) and [LocalShownPage] says which page it is.
 */
@Composable
internal fun NativePages(
    ctx: WinSceneCtx,
    modifier: Modifier,
    label: String,
    tabs: List<WinPage> = nativeTabs(ctx.pages),
    move: (dir: Int) -> ContentTransform,
    /** (681b) In the page change's scope: a layout can drive its own motion from `transition` (the crate's insert tilts as it is
     *  pulled out, then settles). */
    content: @Composable androidx.compose.animation.AnimatedVisibilityScope.(page: WinPage, live: Boolean) -> Unit
) {
    val anim = rememberAnimationsEnabled()
    AnimatedContent(
        targetState = ctx.page,
        transitionSpec = {
            if (!anim) EnterTransition.None togetherWith ExitTransition.None
            // (682ah, RP Classic x1.3 rh13: the default size animation clipped the new Magazine sheet while its header stepped
            // down - its key row rose into view over ~250 ms. The page area is the layout's to size: no size animation.)
            else move(pageDirection(tabs, initialState, targetState)).using(null)
        },
        contentKey = { it },
        modifier = modifier.nativeBumpers(ctx, tabs),
        label = label
    ) { p ->
        androidx.compose.runtime.CompositionLocalProvider(LocalShownPage provides p, LocalNativeLive provides (p == ctx.page), LocalTightRows provides tightRowsOn(ctx, p), androidx.compose.ui.platform.LocalDensity provides pageDensity(ctx, p)) {
            NativePageOpening { this@AnimatedContent.content(p, p == ctx.page) }
        }
    }
}

/**
 * L1 / R1 walk [tabs] wherever the D-pad is in the window - put it on the window's root too (its keys sit outside the page
 * area: on Info the focus is on a key, and the bumpers must still turn the page).
 */
internal fun Modifier.nativeBumpers(ctx: WinSceneCtx, tabs: List<WinPage> = nativeTabs(ctx.pages)): Modifier = this.onPreviewKeyEvent { e ->
    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
    val step = when (e.key) { Key.ButtonL1 -> -1; Key.ButtonR1 -> 1; else -> return@onPreviewKeyEvent false }
    val to = pageStep(tabs, ctx.page, step)
    if (to != ctx.page) ctx.open(to)
    true
}


/** The list focus for a page's first row: the window's own while the page is live, a loose one for the copy that leaves. */
@Composable
internal fun nativeListFocus(ctx: WinSceneCtx, live: Boolean): FocusRequester {
    val loose = remember { FocusRequester() }
    return if (live) ctx.listFocus else loose
}

/** Smallest touch box of a native page's row (dp) - above the 24 dp gate, so a slim printed line is still easy to tap. */
internal const val NATIVE_ROW_MIN = 32

/**
 * A row of a native page that the D-pad stops on and a tap / A presses: the shared part (focus, the move and select sounds, the
 * touch box, inert while leaving). The layout draws it: [content] gets whether the D-pad is on it.
 */
@Composable
internal fun NativeItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focus: FocusRequester? = null,
    live: Boolean = true,
    minTouch: Dp = NATIVE_ROW_MIN.dp,
    back: Boolean = false,
    content: @Composable (focused: Boolean) -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    // (682h, emulator review 44272567211: an armed removing row - and an opened achievement - grows a line under it; at the
    // list's bottom that line was cut by the page's edge. A focused row that grows brings itself whole into view again.)
    val bring = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val lastH = remember { intArrayOf(-1) }
    // (682k: a tapped row that grows - the touch screen's armed confirmation - brings itself into view too.)
    val pressedAt = remember { longArrayOf(0L) }
    val row = remember { PageRow() }
    androidx.compose.runtime.DisposableEffect(row) { onDispose { row.page?.rows?.remove(row) } }
    Box(
        modifier
            .modifierLocalConsumer { val p = ModifierLocalPageScroller.current; if (row.page !== p) { row.page?.rows?.remove(row); row.page = p; p?.rows?.add(row) } }
            .onPlaced { row.at = it }
            .onPreviewKeyEvent { e ->
                val dir = when (e.key) {
                    androidx.compose.ui.input.key.Key.DirectionDown -> 1
                    androidx.compose.ui.input.key.Key.DirectionUp -> -1
                    else -> 0
                }
                if (dir == 0 || !live || e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val by = row.page?.step(row, dir) ?: 0f
                if (by != 0f) scope.launch { row.page?.state?.animateScrollBy(by) }
                by != 0f
            }
            .then(if (focus != null) Modifier.focusRequester(focus) else Modifier)
            .bringIntoViewRequester(bring)
            .onSizeChanged { sz ->
                val grew = lastH[0] >= 0 && sz.height > lastH[0]
                lastH[0] = sz.height
                val justPressed = android.os.SystemClock.uptimeMillis() - pressedAt[0] < 600
                if (grew && (focused || justPressed)) scope.launch { kotlinx.coroutines.delay(16); bring.bringIntoView() }
            }
            .heightIn(min = minTouch)
            // (The copy on its way out stays focusable - disabling it handed the focus to Play for a frame on B (WinFocusRoboTest) -
            // but its press does nothing. 819, D521: it only KEEPS a focus it already has. A quick D-pad press after B could move onto a
            // row sliding away and was lost there - Night x1.3 then never reached Play.)
            // (Only ever a "no": a plain true would also light rows in touch mode, where clickable itself says no.)
            .focusProperties { if (!live && !focused) canFocus = false }
            .clickable(interactionSource = source, indication = null) {
                if (!live) return@clickable
                WinClickProbe.clicks++
                pressedAt[0] = android.os.SystemClock.uptimeMillis()
                sounds?.play(if (back) UiSound.BACK else UiSound.SELECT)
                onClick()
            },
        // (870: a slim key in its 32 dp touch box stood at the box's top, above the words beside it.)
        contentAlignment = Alignment.CenterStart
    ) { content(focused) }
}

/** A native page's list: it scrolls (the D-pad brings the row it is on into view), with the slim scroll cue in [ink]. */
@Composable
internal fun Modifier.nativeScroll(ink: Color): Modifier {
    val state = rememberScrollState()
    // (870: a page that scrolls keeps its right edge clear of the bar - it lay over the values and the cards' ends.)
    var bar by remember { mutableStateOf(false) }
    if (!bar && state.maxValue in 1 until Int.MAX_VALUE) androidx.compose.runtime.SideEffect { bar = true }
    val dens = androidx.compose.ui.platform.LocalDensity.current
    val scroller = remember(state, dens) { with(dens) { PageScroller(state, slack = 16.dp.toPx(), smallView = 96.dp.toPx()) } }
    return this.pageScrollCue(state, ink).modifierLocalProvider(ModifierLocalPageScroller) { scroller }.onPlaced { scroller.view = it }
        .verticalScroll(state).then(if (bar) Modifier.padding(end = 9.dp) else Modifier)
}

/**
 * 874 (D835, Flip 2: a long story opened with its last lines below the edge, and Down went to the keys - the rest could not be read): what a
 * scrolling page tells its rows ([NativeItem]). A row that reaches past the page's edge, or the last one before facts that do, scrolls the
 * page first; once there is no more that way the press goes on as before. (The shelf's card had this for itself since 682aq8.)
 */
internal class PageScroller(val state: androidx.compose.foundation.ScrollState,
    /** 875: px a row may reach past a view under [smallView] tall - the TV set's panel shows one row at a time, and its row's last 10 dp cost every row a second press. */
    val slack: Float = 1f, val smallView: Float = 0f) {
    var view: LayoutCoordinates? = null
    val rows = LinkedHashSet<PageRow>()
    /** How far [dir] (1 down, -1 up) goes first for the row [me]; 0: the press goes to the next row. */
    fun step(me: PageRow, dir: Int): Float {
        val v = view?.takeIf { it.isAttached } ?: return 0f
        fun box(r: PageRow) = r.at?.takeIf { it.isAttached }?.let { v.localBoundingBoxOf(it, clipBounds = false) }
        val b = box(me) ?: return 0f
        val left = if (dir > 0) state.maxValue - state.value else state.value
        val more = rows.any { o -> o !== me && box(o)?.let { if (dir > 0) it.top >= b.bottom - 1f else it.bottom <= b.top + 1f } == true }
        val view = v.size.height.toFloat()
        // (a row that fits is still gliding into view under a held button: the press is the next row's, never one more scroll)
        if (b.height <= view + 1f && state.isScrollInProgress) return 0f
        return pageRowStep(b.top, b.bottom, view, left, more, dir, if (view < smallView) slack else 1f)
    }
}
internal class PageRow { var at: LayoutCoordinates? = null; var page: PageScroller? = null }
internal val ModifierLocalPageScroller = androidx.compose.ui.modifier.modifierLocalOf<PageScroller?> { null }

/** 874 (pure): [PageScroller.step] for a row from [top] to [bottom] in a page [view] tall that can go on for [left]; [more]: another row stands that way. */
internal fun pageRowStep(top: Float, bottom: Float, view: Float, left: Int, more: Boolean, dir: Int, slack: Float = 1f): Float {
    if (left <= 0) return 0f
    val out = if (dir > 0) bottom - view else -top
    val want = if (out > slack) out else if (!more) left.toFloat() else return 0f
    return dir * minOf(want, view * 0.6f, left.toFloat())
}

/** Which achievement a page has opened (A on it shows all it asks); one at a time, forgotten with the game. */
@Composable
internal fun rememberOpenTrophy(ctx: WinSceneCtx): androidx.compose.runtime.MutableState<Int?> =
    remember(ctx.g.stableKey) { mutableStateOf<Int?>(null) }

/**
 * (681b, owner 17 Nov: "show destructive-option confirmations") A row that removes something asks first: the first press arms
 * it (the row says so - its layout draws [armed]), a second press does it; moving off the row disarms it. One row at a time.
 */
internal class NativeConfirm {
    var armed by mutableStateOf<Int?>(null)
    /** True when [i]'s press should run now (it was armed); otherwise arms it. Pure on its state. */
    fun press(i: Int, destructive: Boolean): Boolean {
        if (!destructive) { armed = null; return true }
        return if (armed == i) { armed = null; true } else { armed = i; false }
    }
    fun leave(i: Int) { if (armed == i) armed = null }
}

@Composable
internal fun rememberNativeConfirm(ctx: WinSceneCtx): NativeConfirm = remember(ctx.g.stableKey) { NativeConfirm() }

/**
 * 682t (owner 18 Nov, RP Classic review: the Hub's medal discs were empty black icons - the badge pictures had not loaded there).
 * An achievement's badge with a fallback that is always drawn first: the achievement's own mark - its first letter on a disc in
 * the layout's colour (earned) or grey (to get) - and the picture over it when it loads. A badge that never loads (offline, no
 * badge, a fixture) leaves a readable mark, never an empty black square. [locked] greys a picture that is not earned.
 */
@Composable
internal fun NativeBadge(badgeName: String?, title: String?, earned: Boolean, accent: Color, modifier: Modifier,
                         shape: androidx.compose.ui.graphics.Shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp), locked: Boolean = true) {
    val ink = if (earned) accent else Color(0xFF6B6F78)
    Box(modifier.clip(shape).background(androidx.compose.ui.graphics.lerp(Color(0xFF15171C), ink, if (earned) 0.4f else 0.3f)) // (886: solid - the white letter was lost on a light window)
        .border(1.dp, ink.copy(alpha = 0.7f), shape), contentAlignment = Alignment.Center) {
        Text(nativeBadgeMark(title), color = if (earned) Color.White else Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Black,
            fontSize = 12.sp, maxLines = 1, softWrap = false)
        com.shelf.launcher.data.RaBadges.url(badgeName)?.let { url ->
            coil.compose.AsyncImage(url, title, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                colorFilter = if (!earned && locked) androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) }) else null,
                alpha = if (!earned && locked) 0.6f else 1f, modifier = Modifier.matchParentSize())
        }
    }
}

/** 831: what an achievement's row says at its end: its points, or - Steam gives none - how many players have it. "" with neither. Pure. */
internal fun achWorth(a: com.shelf.launcher.data.RaAchievementDetail, unit: String = ""): String =
    a.points?.let { "$it$unit" } ?: a.unlockPercent?.let { if (it < 1f) "<1%" else "${it.toInt()}%" }.orEmpty()

/** The fallback mark: the title's first letter or digit, upper case; "★" with none. Pure. */
internal fun nativeBadgeMark(title: String?): String = title?.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "★"

/** 682v: [NativeBadge]'s fallback mark alone, for a page's own badge frame - drawn under the picture, so a badge that never
 *  loads shows the achievement's letter instead of an empty black tile (RP Classic, owner 18 Nov). */
@Composable
internal fun androidx.compose.foundation.layout.BoxScope.NativeBadgeMark(title: String?, earned: Boolean, ink: Color = Color.White) {
    Text(nativeBadgeMark(title), color = ink.copy(alpha = if (earned) 0.85f else 0.45f), fontWeight = FontWeight.Black, fontSize = 11.sp,
        maxLines = 1, softWrap = false, modifier = Modifier.align(Alignment.Center))
}


/** 682ag: how long after a page appears its first focus does not scroll it (ms). */
internal const val NATIVE_OPEN_HOLD_MS = 600L

/** 682ag (pure): the scroll a focus asks for while the page is opening - none in the first [NATIVE_OPEN_HOLD_MS]. */
internal fun nativeOpeningScroll(sinceOpenMs: Long, wanted: Float): Float = if (sinceOpenMs < NATIVE_OPEN_HOLD_MS) 0f else wanted

/**
 * 682ag (owner 23 Nov 13:32, page-transition audit on the KONKR x1.3 clips): a page's first focus is often below its top (the
 * story under the facts on Details), and focusing it scrolled the page for ~250 ms right after it had appeared - the content
 * jumped up under the new heading. While a page opens its first focus scrolls nothing: the page appears at its top and stays
 * there; D-pad Down / a touch scroll it afterwards as before (a row that grows still brings itself into view after that).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun NativePageOpening(content: @Composable () -> Unit) {
    val openedAt = remember { android.os.SystemClock.uptimeMillis() }
    val default = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
    val spec = remember(default, openedAt) {
        object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                nativeOpeningScroll(android.os.SystemClock.uptimeMillis() - openedAt, default.calculateScrollDistance(offset, size, containerSize))
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides spec, content = content)
}

/**
 * 914: page [p] of a window that turns its pages itself (the shelf cards, Tiles, the blades, Night, Storage, Twin), opened as [NativePages]
 * opens one: at its top. Those twelve went straight down to the story at large text, with the year, the maker and the genre above the edge.
 * [fit]: its achievements at [pageDensity]'s letters too, for the ones whose rows did not fit without.
 */
@Composable
internal fun OwnPageRoom(ctx: WinSceneCtx, p: WinPage, fit: Boolean = false, content: @Composable () -> Unit) = androidx.compose.runtime.key(p) {
    if (fit) androidx.compose.runtime.CompositionLocalProvider(LocalTightRows provides tightRowsOn(ctx, p), androidx.compose.ui.platform.LocalDensity provides pageDensity(ctx, p)) { NativePageOpening(content) }
    else NativePageOpening(content)
}

/** 682ag: how long a native page's outgoing copy takes to fade out (ms) - the incoming one starts after it, and a page's heading
 *  changes then: never a new heading over the old page's content, never both pages' text at once. */
internal const val NATIVE_OUT_MS = 90

/**
 * 682ag (owner 23 Nov 13:32, transition audit KONKR x1.3: Magazine's masthead said THE REVIEW, Library's tab moved and Arctic's
 * heading changed in the first frame while the old page was still on screen): the page a heading shows - [page], [NATIVE_OUT_MS]
 * after it changed (the moment the old content is gone); at once with animations off.
 */
@Composable
internal fun rememberHeadingPage(page: WinPage): WinPage {
    val anim = rememberAnimationsEnabled()
    val shown = remember { androidx.compose.runtime.mutableStateOf(page) }
    LaunchedEffect(page, anim) {
        if (anim && shown.value != page) kotlinx.coroutines.delay(NATIVE_OUT_MS.toLong())
        shown.value = page
    }
    return if (anim) shown.value else page
}

/** 682au (Arcade B profiling builds only): a zero-length named section - a timestamp in an atrace. */
@Suppress("NOTHING_TO_INLINE")
internal inline fun vcMark(name: String) {
    if (android.os.Build.VERSION.SDK_INT >= 29 && android.os.Trace.isEnabled()) { android.os.Trace.beginSection(name); android.os.Trace.endSection() }
}

/** 682ap (D386 / D389 profiling): [vcTrace] (PerfTrace.kt) for a composable [content] - its composition as a named section. */
@Composable
internal inline fun vcTraceC(name: String, content: @Composable () -> Unit) {
    val on = android.os.Build.VERSION.SDK_INT >= 29 && android.os.Trace.isEnabled()
    if (on) android.os.Trace.beginSection(name)
    content()
    if (on) android.os.Trace.endSection()
}

/**
 * 682aq (owner 22:43 - D389 / D386: "efficient or lazy row composition ... no blocking, no visible staggered filling"): a native
 * page's achievement rows built lazily - only the rows on screen (and the one the D-pad moves to next) are composed and measured,
 * so a 120-achievement page costs what its first screen costs. Same look as [nativeScroll]: the page's scroll cue and faded
 * edges; the D-pad scrolls it as it scrolled the column (bring-into-view; beyond-bounds focus).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun NativeRows(
    ink: androidx.compose.ui.graphics.Color, modifier: Modifier, spacing: androidx.compose.ui.unit.Dp = 0.dp,
    /** The page's first focus (its order key) is printed in the list's first row - the Record crate's stamp, the Dock's key. */
    head: Boolean = false,
    /** The order of the rows: a new one puts the list back at its start (874, D833: every list - it held its place by key, and the change seemed to do nothing). */
    order: Any?,
    /** 831: the rows end in a percent or points at the list's edge: they stay clear of the scroll bar (it stood on them). */
    barRoom: Boolean = true,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    // (682aq7, NoStrayPlay682jTest CRATE: rememberLazyListState is saved - a page turned away from and back to came back
    // scrolled, its first row - the record's ORDER stamp, the page's first focus - not built, so the turn's focus fell back to
    // Play and a quick A started the game. The page opens at its top, where its first focus is, as the column effectively did.)
    val state = remember { androidx.compose.foundation.lazy.LazyListState() }
    // (682ar, owner 24 Nov - "A after quick L1 / R1 reached Play", Record crate: root cause. The crate prints its order stamp - the
    // page's first focus - on the first side's line, inside the list. Lazy, a re-sort kept the old first track at the top (a lazy
    // list holds its place by key) and a page turned away from and back to kept its scroll, so the head row was not built: the
    // window's request for the page's first focus found no stamp for its 8 frames and fell back to Play. An eager column kept
    // every row, and the request brought the stamp into view. A [head] list goes back to its head when the page is turned to
    // again and when the order changes - the stamp is then built and takes the focus in the same frames as before.)
    if (head) {
        val live = LocalNativeLive.current
        val seen = remember { booleanArrayOf(false) }
        LaunchedEffect(live) {
            if (seen[0] && live && (state.firstVisibleItemIndex > 0 || state.firstVisibleItemScrollOffset > 0)) state.requestScrollToItem(0)
            seen[0] = true
        }
    }
    // (asked for before the new order is laid out: never a frame of it at the old place)
    val lastOrder = remember { arrayOf(order) }
    if (lastOrder[0] != order) androidx.compose.runtime.SideEffect { lastOrder[0] = order; state.requestScrollToItem(0) }
    // (682aq, KONKR + RP Classic lazywalk: 140 quick Downs - bursts of ten - stopped on row 30 / 52 of 120 where the eager column
    // reached the end. Diagnostics (682aq6 / aq9): every press reached the rows and every focus move "succeeded" - but a move made
    // while the list was gliding, or onto a row not yet laid out, landed by position on a row already passed (Down 5 -> 4, again
    // and again). So Up / Down inside the rows go through a queue, in order, and before each move the row it goes to is put whole
    // in view - at once while more presses wait, gliding for a single press - so the move is made as the eager column made it: to
    // a row laid out and on screen (682aq7: Back reached on KONKR and RP Classic). The list is only scrolled from here when no
    // other scroll runs (a scroll that cut a bring-into-view short can throw "uncancelled requests present" in Compose).
    // Leaving the rows - the first row's Up, the last row's Down - is the same focus move as before, through the window.)
    val fm = androidx.compose.ui.platform.LocalFocusManager.current
    val moves = remember { kotlinx.coroutines.channels.Channel<androidx.compose.ui.focus.FocusDirection>(kotlinx.coroutines.channels.Channel.UNLIMITED) }
    val queued = remember { intArrayOf(0) }
    val ctl = remember { NativeRowsCtl() }
    // (839, owner 26 Dec - "going through achievements with the D-pad just keeps jumping around", AchWalk839RoboTest: a row not yet
    // laid out was put at the list's TOP first and glided back, a whole screen of rows flying by; and each press waited for that
    // glide, so a held D-pad stood still for 24 frames and then skipped five rows. Now the next row is only nudged into being, the
    // light moves at once, and the list glides the little that is missing - at once when more presses wait.)
    val glideOn = rememberAnimationsEnabled()
    val edgePx = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    edgePx.floatValue = with(androidx.compose.ui.platform.LocalDensity.current) { NATIVE_FADE.toPx() }
    LaunchedEffect(moves, glideOn) {
        val qa = com.shelf.launcher.data.QaVariant.isolatedNow
        for (d in moves) {
            val down = d == androidx.compose.ui.focus.FocusDirection.Down
            val from = ctl.focused
            var settle = 0
            while (state.isScrollInProgress && settle < 30) { androidx.compose.runtime.withFrameNanos { }; settle++ }
            ctl.driving = true
            try {
                // (the list's own index of the lit row - a list may have items before its rows, the crate's head line: 682ar)
                val at = state.layoutInfo.visibleItemsInfo.firstOrNull { it.key == ctl.focusedKey }?.index ?: -1
                // (909, Thor HW-106.12: an opened achievement taller than Camera's or Discs' window could not be read to its end - the light
                // went on to the next one. A press reads on in it first; a held direction doesn't stop for it.)
                val rest = if (from >= 0 && at >= 0 && queued[0] <= 1) nativeRowRest(state, ctl.focusedKey, edgePx.floatValue, down) else 0
                if (rest != 0) {
                    val went = if (glideOn) state.animateScrollBy(rest.toFloat(), androidx.compose.animation.core.tween(180)) else state.scrollBy(rest.toFloat())
                    if (kotlin.math.abs(went) >= 1f) continue
                }
                if (from >= 0 && at >= 0 && !state.isScrollInProgress) nativeRowsNudge(state, if (down) at + 1 else at - 1, down)
                var ok = fm.moveFocus(d); var waited = 0
                // (a move after the rows were left - the presses past the last row - is made once, as the window would, not retried)
                while (!ok && from >= 0 && waited < 6) { androidx.compose.runtime.withFrameNanos { }; waited++; ok = fm.moveFocus(d) }
                if (qa && (waited > 0 || !ok || (ctl.focused >= 0 && from >= 0 && ctl.focused != from + (if (down) 1 else -1))))
                    android.util.Log.e("VoltcapQA", "rows move $d $from->${ctl.focused} ok=$ok frames=$waited settle=$settle queued=${queued[0]}")
                nativeRowsGlide(state, edgePx.floatValue, { ctl.focusedKey }) { !glideOn || queued[0] > 1 }
            } catch (e: kotlinx.coroutines.CancellationException) {
                // (a finger took the list over: this glide ends, the presses to come don't)
                kotlinx.coroutines.currentCoroutineContext().ensureActive()
            } finally {
                queued[0]--
                if (queued[0] <= 0) ctl.driving = false
            }
        }
    }
    // (While a press is being followed only the glide above scrolls: the row's own "bring me into view" started a second one.)
    val outer = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
    val edge = with(androidx.compose.ui.platform.LocalDensity.current) { NATIVE_FADE.toPx() }
    val spec = remember(outer, ctl, edge) {
        object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                if (ctl.driving) 0f else rowsClearOfFade(size, containerSize, edge).let { m -> outer.calculateScrollDistance(offset - m, size + 2 * m, containerSize) }
        }
    }
    run {
    androidx.compose.runtime.CompositionLocalProvider(LocalNativeRows provides ctl, androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides spec) {
    androidx.compose.foundation.lazy.LazyColumn(
        modifier.onPreviewKeyEvent { e ->
            // (899: L2 / R2 go a screenful through a long list, as on the full achievement page - six rows, never past its ends.)
            if (e.key == androidx.compose.ui.input.key.Key.ButtonL2 || e.key == androidx.compose.ui.input.key.Key.ButtonR2) {
                val down = e.key == androidx.compose.ui.input.key.Key.ButtonR2
                val on = ctl.focused
                if (on < 0 && queued[0] == 0) return@onPreviewKeyEvent false
                if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && queued[0] == 0) repeat(kotlin.math.abs(achJump(on, if (down) 1 else -1, ctl.count) - on)) {
                    queued[0]++; moves.trySend(if (down) androidx.compose.ui.focus.FocusDirection.Down else androidx.compose.ui.focus.FocusDirection.Up)
                }
                return@onPreviewKeyEvent true
            }
            val dir = when (e.key) {
                androidx.compose.ui.input.key.Key.DirectionDown -> androidx.compose.ui.focus.FocusDirection.Down
                androidx.compose.ui.input.key.Key.DirectionUp -> androidx.compose.ui.focus.FocusDirection.Up
                else -> null
            }
            val more = dir != null && (queued[0] > 0 ||
                (if (dir == androidx.compose.ui.focus.FocusDirection.Down) state.canScrollForward else state.canScrollBackward))
            if (more && e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) { queued[0]++; moves.trySend(dir!!); true } else false
        }.layout { m, c -> // (899: before the rows are composed - they are, inside the list's own measure - so none is drawn at two heights)
            ctl.room = if (c.hasBoundedHeight) (c.maxHeight.toDp().value / fontScale).toInt() else Int.MAX_VALUE
            ctl.width = if (c.hasBoundedWidth) (c.maxWidth.toDp().value / fontScale).toInt() else Int.MAX_VALUE
            val pl = m.measure(c); layout(pl.width, pl.height) { pl.place(0, 0) }
        }.nativeLazyCue(state, ink), state = state,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(end = if (barRoom) 7.dp else 0.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing), content = content
    )
    }
    }
}

/** 682ar: whether the native page this content draws is the window's page now (false for the copy on its way out). */
internal val LocalNativeLive = androidx.compose.runtime.compositionLocalOf { true }

/** 682aq7: which row of a [NativeRows] list has the focus (its index; -1 none) - kept by [nativeItems]' rows. */
internal class NativeRowsCtl { var focused = -1; /** 899: how many rows there are. */ var count = 0; var focusedKey: Any? = null; /** 839: a press is being followed (see [NativeRows]). */ var driving = false
    /** 899: how high the list is, in sp ([rowsLow]). */
    var room by androidx.compose.runtime.mutableIntStateOf(Int.MAX_VALUE)
    var width by androidx.compose.runtime.mutableIntStateOf(Int.MAX_VALUE) }

/** 899 (pure): a list [room] sp high has no room for a row whose [font] sp description wraps: it keeps to one line, so the first achievement is whole. */
internal fun rowsLow(room: Int, font: Float, wide: Boolean = false, width: Int = Int.MAX_VALUE): Boolean =
    room < font * (if (wide && width < font * 22f) 17f else 11f) // (a wide pixel face in a narrow list takes twice the lines)
internal val LocalNativeRows = androidx.compose.runtime.staticCompositionLocalOf<NativeRowsCtl?> { null }

/** 682aq7: a native page's rows in a [NativeRows] list - each row tells the list when it has the focus. */
internal fun <T> androidx.compose.foundation.lazy.LazyListScope.nativeItems(
    list: List<T>, key: (T) -> Any, content: @Composable androidx.compose.foundation.lazy.LazyItemScope.(Int, T) -> Unit
) = items(list.size, key = { key(list[it]) }) { i ->
    val ctl = LocalNativeRows.current
    androidx.compose.foundation.layout.Box(Modifier.onFocusChanged { f ->
        (list[i] as? com.shelf.launcher.data.RaAchievementDetail)?.let { WinAchAt.focus(it.id, f.hasFocus) }
        if (f.hasFocus) { ctl?.focused = i; ctl?.count = list.size; ctl?.focusedKey = key(list[i]) }
        else if (ctl != null && ctl.focused == i) { ctl.focused = -1; ctl.focusedKey = null }
    }) { content(i, list[i]) }
}

/** 839: lays row [target] out when it isn't yet, by scrolling only as far as its first edge (nothing when it is, or past either end). */
internal suspend fun nativeRowsNudge(state: androidx.compose.foundation.lazy.LazyListState, target: Int, down: Boolean) {
    if (target !in 0 until state.layoutInfo.totalItemsCount) return
    repeat(3) {
        val info = state.layoutInfo
        if (info.visibleItemsInfo.any { it.index == target }) return
        val edge = (if (down) info.visibleItemsInfo.lastOrNull() else info.visibleItemsInfo.firstOrNull()) ?: return@repeat
        val by = if (down) (edge.offset + edge.size - (info.viewportEndOffset - info.afterContentPadding) + info.mainAxisItemSpacing + 2).coerceAtLeast(2)
            else (edge.offset - info.viewportStartOffset - info.mainAxisItemSpacing - 2).coerceAtMost(-2)
        state.scrollBy(by.toFloat())
    }
    if (state.layoutInfo.visibleItemsInfo.none { it.index == target }) state.scrollToItem(target)
}

/** How deep the faded edge of a native page's list is. */
internal val NATIVE_FADE = 22.dp

/** 899 (pure): the room a lit row keeps to the list's faded edges - its last line stood in the fade - as far as the list has it beside the row. */
internal fun rowsClearOfFade(row: Float, view: Float, edge: Float): Float = minOf(edge, view / 3f, (view - row) / 2f).coerceAtLeast(0f)

/** 839 (pure): how far a list scrolls to show a row whole - [top] / [bottom] in a view from 0 to [view]; a taller row shows its start. */
internal fun nativeRowsMissing(top: Int, bottom: Int, view: Int): Int = when {
    bottom - top > view -> top
    bottom > view -> bottom - view
    top < 0 -> top
    else -> 0
}

/** 909: how far (px, down positive) a row from [top] to [bottom], taller than the whole [view], still has to be read, kept [edge] clear of the fades; 0 = move on. Pure. */
internal fun rowRest(top: Int, bottom: Int, view: Int, edge: Int, down: Boolean): Int {
    if (view <= 0 || bottom - top <= view) return 0
    val step = view * 2 / 3
    val left = if (down) bottom + edge - view else top - edge
    return (if (down) left.coerceIn(0, step) else left.coerceIn(-step, 0)).let { if (it in -2..2) 0 else it }
}

private fun nativeRowRest(state: androidx.compose.foundation.lazy.LazyListState, key: Any?, edge: Float, down: Boolean): Int {
    val info = state.layoutInfo
    val r = info.visibleItemsInfo.firstOrNull { it.key == key } ?: return 0
    val first = r.index == 0
    val last = r.index == info.totalItemsCount - 1
    return rowRest(r.offset, r.offset + r.size, info.viewportEndOffset - info.afterContentPadding, if (if (down) last else first) 0 else edge.toInt(), down)
}

/** 839: scrolls the lit row whole into view, smoothly and only by what is missing (a row that grows on the way included); [atOnce]: no glide. */
internal suspend fun nativeRowsGlide(state: androidx.compose.foundation.lazy.LazyListState, edge: Float, key: () -> Any?, atOnce: () -> Boolean) {
    fun missing(): Int {
        val k = key() ?: return 0
        val info = state.layoutInfo
        val r = info.visibleItemsInfo.firstOrNull { it.key == k } ?: return 0
        val end = info.viewportEndOffset - info.afterContentPadding
        val m = rowsClearOfFade(r.size.toFloat(), end.toFloat(), edge).toInt()
        return nativeRowsMissing(r.offset - (if (r.index > 0) m else 0), r.offset + r.size + (if (r.index < info.totalItemsCount - 1) m else 0), end)
    }
    if (missing() == 0) return
    state.scroll {
        var last = 0L
        var frames = 0
        while (frames++ < 60) {
            val left = missing()
            if (left == 0) break
            if (atOnce()) { scrollBy(left.toFloat()); break }
            val now = androidx.compose.runtime.withFrameNanos { it }
            val ms = if (last == 0L) 16f else ((now - last) / 1_000_000f).coerceIn(1f, 50f)
            last = now
            val part = left * (1f - kotlin.math.exp(-ms / 55f))
            val step = if (kotlin.math.abs(part) < 1f) (if (left > 0) 1f else -1f) else part
            if (scrollBy(step) == 0f) break
        }
    }
}

/** 682aq: [pageScrollCue] + faded edges for a lazy list - the thumb from the rows laid out so far (their average height). */
internal fun Modifier.nativeLazyCue(state: androidx.compose.foundation.lazy.LazyListState, ink: androidx.compose.ui.graphics.Color): Modifier =
    this.graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val info = state.layoutInfo
            val shown = info.visibleItemsInfo
            if (shown.isEmpty()) return@drawWithContent
            val vh = size.height
            val avg = shown.sumOf { it.size }.toFloat() / shown.size + info.mainAxisItemSpacing
            val total = avg * info.totalItemsCount
            val max = (total - vh).coerceAtLeast(0f)
            if (max > 0.5f && (state.canScrollForward || state.canScrollBackward)) {
                val w = 3.dp.toPx(); val inset = 1.dp.toPx()
                val thumb = (vh * vh / (vh + max)).coerceAtLeast(18.dp.toPx()).coerceAtMost(vh)
                val off = (state.firstVisibleItemIndex * avg + state.firstVisibleItemScrollOffset).coerceIn(0f, max)
                val y = (vh - thumb) * (off / max)
                val x = size.width - w - inset
                drawRoundRect(ink.copy(alpha = 0.16f), androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Size(w, vh),
                    androidx.compose.ui.geometry.CornerRadius(w / 2f))
                drawRoundRect(ink.copy(alpha = 0.7f), androidx.compose.ui.geometry.Offset(x, y), androidx.compose.ui.geometry.Size(w, thumb),
                    androidx.compose.ui.geometry.CornerRadius(w / 2f))
            }
            // (899: never into a row that nearly fills the list - at the largest text it lay over the achievement you're on)
            val e = rowsClearOfFade(shown.maxOf { it.size }.toFloat(), vh, NATIVE_FADE.toPx()).coerceAtLeast(4.dp.toPx())
            if (state.canScrollBackward) drawRect(
                androidx.compose.ui.graphics.Brush.verticalGradient(0f to androidx.compose.ui.graphics.Color.Transparent, 1f to androidx.compose.ui.graphics.Color.Black, startY = 0f, endY = e),
                size = androidx.compose.ui.geometry.Size(size.width, e), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
            if (state.canScrollForward) drawRect(
                androidx.compose.ui.graphics.Brush.verticalGradient(0f to androidx.compose.ui.graphics.Color.Black, 1f to androidx.compose.ui.graphics.Color.Transparent, startY = vh - e, endY = vh),
                topLeft = androidx.compose.ui.geometry.Offset(0f, vh - e), size = androidx.compose.ui.geometry.Size(size.width, e),
                blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
        }
