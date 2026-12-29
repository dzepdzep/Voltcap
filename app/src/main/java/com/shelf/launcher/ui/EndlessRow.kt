package com.shelf.launcher.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.isActive
import com.shelf.launcher.data.HomeLayout

/*
 * Update 125: the endless row ("Endless" in R1) on the other layouts too. The games repeat on both sides, and the
 * place you're on is tracked on an endless "virtual" index: stepping from the last game to the first slides one game
 * on, like the Voltcap row (GameDock), instead of the row racing back over everything to the start.
 */

/** Layouts whose row goes round on its own (no "comes back in from the other side" over the whole layout). */
// Update 156: every layout now goes round on its own (the Grid's and TV room's every look, Tiles, Game shelf, Case stacks,
// Console stack, Library, Timeline, Channel grid, Live tiles, Arcade, Disc station joined): going past the end is one
// more step, never the whole layout coming back in from the other side (it looked like the layout reloading).
@Suppress("UNUSED_PARAMETER")
internal fun loopsOnItsOwn(layout: HomeLayout): Boolean = true

/** Copies of the games a looping lazy row holds; the row starts in the middle one. */
internal const val LOOP_COPIES = 1000

/** True when [c]'s row should go round (Endless on, at least two games). */
internal fun loopRowOn(c: StyleCtx): Boolean = c.state.appearance.loopRow && c.games.size >= 2 && endlessApplies(c.state.appearance.homeLayout)

/** Update 182: Hero tiles has no Endless (its rows going round were confusing): it stops at the ends there. */
// (Update 329, found by the R1 tile walk: Twin showcase's grid stops at its ends too — StyleTwinShowcase keeps Endless off —
// so the R1 tile switched nothing there.)
internal fun endlessApplies(layout: com.shelf.launcher.data.HomeLayout): Boolean =
    layout != com.shelf.launcher.data.HomeLayout.HERO_TILES && layout != com.shelf.launcher.data.HomeLayout.TWIN_SHOWCASE &&
        layout != com.shelf.launcher.data.HomeLayout.POCKET_RIBBON && // Update 401: the Pocket ribbon stops at its ends
        // 888 (D883): Cinema's and Arctic's several rows each stop at their ends too, the switch did nothing there.
        layout != com.shelf.launcher.data.HomeLayout.CINEMA && layout != com.shelf.launcher.data.HomeLayout.ARCTIC

/**
 * The virtual place of [focus] on an endless row of [n] games: it moves by the D-pad's step ([tick] / [step] from the
 * view model), so with the row going round it keeps counting up (or down) instead of jumping back. Without [loop] it is
 * just [focus]. A new list of the same size keeps the place; a different size starts again at [focus].
 */
@Composable
internal fun rememberLoopFocus(focus: Int, n: Int, loop: Boolean, tick: Int, step: Int, list: Any?,
    /** 888 (D882): the steps a layout's own keys left word of ([StyleLoop.walked]); told which way a move without a [tick] went. */
    walked: Int = 0): Int {
    // [last focus, virtual focus, last tick, size, looping, last walked]
    val t = remember { intArrayOf(focus, focus, tick, n, 0, walked) }
    val seen = remember { arrayOfNulls<Any>(1) }
    if (!loop || n <= 0) {
        t[0] = focus; t[1] = focus; t[2] = tick; t[3] = n; t[4] = 0; t[5] = walked
        seen[0] = list
        return focus
    }
    if (t[4] == 0 || t[3] != n) {
        t[0] = focus; t[1] = focus; t[2] = tick; t[3] = n; t[4] = 1; t[5] = walked
    } else if (seen[0] != null && seen[0] !== list) {
        // Re-sorted, or art came in: carry on from the same place on the endless row.
        t[1] = t[1] - t[1].mod(n) + focus
        t[0] = focus
        t[2] = tick
    }
    seen[0] = list
    if (t[2] != tick) {
        // A D-pad step: slide exactly that way. (Batch 523, owner - Endless "bounced left and right" on fast presses: two
        // steps that land in one frame bump the tick twice; counting only one step left the place one behind the focus, and
        // the "jump" below then went back the short way. Every step since the last look is counted - [loopSteps].)
        val k = loopSteps(t[0], focus, n, step, tick - t[2])
        t[2] = tick
        if (step != 0) {
            t[1] += step * k
            t[0] = (t[0] + step * k).mod(n)
        }
    }
    if (t[0] != focus) {
        // (888, D882 - Panels, two games: both ways round are equally short, and every other ▶ went left. The key says which way it was.)
        val w = walked - t[5]
        // A jump (a tap, a letter): the shorter way round.
        var d = focus - t[0]
        if (w != 0 && (t[0] + w).mod(n) == focus) d = w
        else {
            if (d > n / 2) d -= n
            if (d < -n / 2) d += n
        }
        t[5] = walked
        t[1] += d
        t[0] = focus
    }
    return t[1]
}

/** [rememberLoopFocus] for a style home's row. */
@Composable
internal fun rememberLoopFocus(c: StyleCtx): Int =
    rememberLoopFocus(c.focus, c.games.size, loopRowOn(c), c.state.loopTick, c.state.loopStep, c.games, StyleLoop.walked)

/**
 * A lazy row of [c]'s games that goes round: how many items it holds, which game item [i] shows, which item is the
 * one you're on ([focusItem]), and a key for each item.
 */
internal class LoopRow(val loop: Boolean, val n: Int, virtual: Int) {
    private val base = if (loop) (LOOP_COPIES / 2) * n else 0
    val count: Int get() = if (loop) n * LOOP_COPIES else n
    val focusItem: Int = (base + virtual).let { if (loop) it.coerceIn(0, n * LOOP_COPIES - 1) else it }
    fun game(i: Int): Int = if (loop) i.mod(n) else i
    fun key(i: Int, keys: List<Any>): Any = if (loop) "${keys[i.mod(n)]}#${i / n}" else keys[i]
}

@Composable
internal fun rememberLoopRow(c: StyleCtx, fits: Int = LAZY_LOOP_MIN): LoopRow {
    val v = rememberLoopFocus(c)
    // (Update 174: a lazy row goes round only with more games than fit, else its copies show side by side.)
    // (Update 226, #105: [fits] = how many the row really shows, measured by its owner — eight was too few for slim art
    // on a wide screen.)
    val loop = loopRowOn(c) && lazyRowGoesRound(c.games.size, fits, com.shelf.launcher.data.Features.endlessFill.state.value)
    return remember(loop, c.games.size, v, c.focus) { LoopRow(loop, c.games.size, if (loop) v else c.focus) }
}

/**
 * 772a (owner 29 Nov, high priority - "with Fill mode on the selection bounces between the currently visible games"): whether
 * a lazy row of [n] games, [fits] of which the row shows, goes round. Each game once (Fill off): only with more games than fit
 * (update 174 / 226 - else copies would stand side by side). Fill the row ON asks for exactly those copies, so the row goes
 * round from two games on: before, a short category on Dashboard / Side menu never went round with Fill on - the selection ran
 * to the last game and jumped back to the first (FillWalk772aRoboTest: 3 -> 4 -> 0 drawn 152 px left). Pure.
 */
internal fun lazyRowGoesRound(n: Int, fits: Int, fill: Boolean): Boolean =
    if (fill) n >= 2 else n > maxOf(LAZY_LOOP_MIN, fits)

/**
 * Update 226 (#105): a lazy row's owner measures how many games it shows ([report] from inside its BoxWithConstraints:
 * the width over one game and its gap, plus the two part-shown ones) and passes [value] to [rememberLoopRow] — read on the
 * next frame, changed only when the room or the game size does.
 */
internal class RowFits {
    private val n = androidx.compose.runtime.mutableIntStateOf(LAZY_LOOP_MIN)
    val value: Int get() = n.intValue
    private val whole = androidx.compose.runtime.mutableIntStateOf(LAZY_LOOP_MIN - 2)
    /** Update 390: how many whole cards fit between the row's paddings (what [rowBefore] places the selection by). */
    val visible: Int get() = whole.intValue
    fun report(width: androidx.compose.ui.unit.Dp, item: androidx.compose.ui.unit.Dp, gap: androidx.compose.ui.unit.Dp,
               pad: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp(0f)) {
        if (item <= androidx.compose.ui.unit.Dp(0f)) return
        val w = ((width - pad * 2 + gap) / (item + gap)).toInt().coerceAtLeast(1)
        if (w != whole.intValue) whole.intValue = w
        val k = ((width + gap) / (item + gap)).toInt() + 2
        if (k != n.intValue) n.intValue = k
    }
}

/** Update 174: the fewest games a lazy row / list needs to go round (fewer fit on screen, so copies would show). */
internal const val LAZY_LOOP_MIN = 8

/**
 * Update 390: how many cards stand before the one you're on in a followed row ([FollowFocus]'s `before`) for the chosen
 * [com.shelf.launcher.data.Features.RowFocus], with [visible] whole cards fitting the row (the selection always stays on screen).
 * 821 (D533, a 4:3 screen with wide cards): the designed second place only where two whole cards fit - with room for one the card
 * you are on stood second and was cut by the panel's edge; it takes the first place there, the next game peeking in.
 */
internal fun rowBefore(pos: com.shelf.launcher.data.Features.RowFocus, visible: Int): Int = when (pos) {
    com.shelf.launcher.data.Features.RowFocus.DESIGN -> if (visible <= 1) 0 else 1
    com.shelf.launcher.data.Features.RowFocus.LEFT -> 0
    com.shelf.launcher.data.Features.RowFocus.CENTER -> ((visible - 1) / 2).coerceAtLeast(0)
    com.shelf.launcher.data.Features.RowFocus.RIGHT -> (visible - 1).coerceAtLeast(0)
}

/**
 * Update 383 (D77): the item a followed row scrolls to so that the item you're on always stands [before] items from the left
 * edge. (Until 382 a card already in view was left where it was, so ▶ from the second slot left two games to its left and the
 * row only moved later, when the focus reached an edge: "two games left of the selected one", and a row that moved a press
 * after the selection.) One press = one step of the row, the selected card keeps its place.
 */
internal fun followTarget(focusItem: Int, before: Int): Int = (focusItem - before).coerceAtLeast(0)

/**
 * Update 389 (D77, third time): the highlight is a function of where the row IS, never of a second clock. 388 handed the frame
 * from one card to the next half-way through the glide (the frame rode the old card 90 px to the left, then jumped a whole slot
 * to the right: measured per frame on the Thor), 383 jumped it to the new card at once. Now the card that is gliding into the
 * selection's slot fades its highlight in while the card leaving it fades its out, both as the row moves (a continuous crossfade,
 * nothing jumps); settled it is exactly the selected card. [slotPos] is the (fractional) item standing in the selection's slot:
 * the selection minus how far the row still has to move ([followTarget] - first - offset / pitch); NaN = not following the row (settled, the user's own scroll, a row that can't move further).
 */
internal fun slotPosition(focusItem: Int, before: Int, first: Int, offsetPx: Int, pitchPx: Int): Float =
    if (pitchPx <= 0) Float.NaN else focusItem - (followTarget(focusItem, before) - (first + offsetPx.toFloat() / pitchPx))

/** 0..1: how much [item] wears the highlight — the selected item alone when [slotPos] is NaN, else its closeness to the slot. */
internal fun highlightStrength(item: Int, focusItem: Int, slotPos: Float): Float =
    if (slotPos.isNaN()) (if (item == focusItem) 1f else 0f) else (1f - kotlin.math.abs(item - slotPos)).coerceIn(0f, 1f)

/**
 * Whether the highlight follows the row's slot instead of sitting on the selection: from the first frame after a press ([settledFor]
 * is the selection the row last finished gliding to) and for as long as one of this row's glides runs ([gliding], which also covers
 * a ◀ right after a ▶), never while the user scrolls — and not when the row can't move any further towards the selection
 * ([stuck]: a row without Endless at its last game; there the selected card is simply where it is).
 */
internal fun highlightFollowsRow(settledFor: Int, focusItem: Int, gliding: Int, stuck: Boolean = false): Boolean =
    !stuck && (settledFor != focusItem || gliding > 0)

/** What [FollowFocus] hands back: the selected item and how strongly each item wears the highlight right now. */
@androidx.compose.runtime.Stable
internal class FocusFollow(val selected: Int, private val slot: androidx.compose.runtime.State<Float>) {
    /** Read while drawing or inside a derivedStateOf (it follows the scroll position frame by frame). */
    fun strength(item: Int): Float = highlightStrength(item, selected, slot.value)
}

/**
 * Keeps the item you're on at the same place of a lazy row: one step glides, a long way (a new list, Endless switched on) jumps.
 * [before] is how many items stand before it ([followTarget]). Returns the [FocusFollow] that says which items wear the highlight.
 */
@Composable
internal fun FollowFocus(list: LazyListState, row: LoopRow, before: Int = 1): FocusFollow {
    val settledFor = remember { androidx.compose.runtime.mutableIntStateOf(row.focusItem) }
    val gliding = remember { androidx.compose.runtime.mutableIntStateOf(0) }
    // (821, D533: the place changes when the row first knows its room, or with the card look / size: the row takes it at once - it kept
    // the old place until the next press, so a wide card stayed cut by the panel's edge.)
    val placedAt = remember { androidx.compose.runtime.mutableIntStateOf(before) }
    StandAtOnce(list) { followTarget(row.focusItem, before) to 0 }
    LaunchedEffect(row.focusItem, row.count, before) {
        val target = followTarget(row.focusItem, before)
        val moved = placedAt.intValue != before
        placedAt.intValue = before
        gliding.intValue++
        try {
            if (moved || kotlin.math.abs(list.firstVisibleItemIndex - target) > 12) runCatching { list.scrollToItem(target) }
            else runCatching { list.glideToItem(target) }
            if (coroutineContext.isActive) settledFor.intValue = row.focusItem // (a newer press cancels this effect: it stays unsettled)
        } finally { gliding.intValue-- }
    }
    val slot = remember(row.focusItem, row.count, before) {
        androidx.compose.runtime.derivedStateOf {
            val target = followTarget(row.focusItem, before)
            val stuck = list.firstVisibleItemIndex < target && !list.canScrollForward
            if (!highlightFollowsRow(settledFor.intValue, row.focusItem, gliding.intValue, stuck)) Float.NaN else {
                val info = list.layoutInfo
                val pitch = (info.visibleItemsInfo.firstOrNull()?.size ?: 0) + info.mainAxisItemSpacing
                slotPosition(row.focusItem, before, list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset, pitch)
            }
        }
    }
    return remember(row.focusItem, slot) { FocusFollow(row.focusItem, slot) }
}

/** 871 (D823, rule 14): a category change - [list] stands at its new place (item, offset) in the frame that shows the new games, not one or two later. */
@Composable
internal fun StandAtOnce(list: LazyListState, at: () -> Pair<Int, Int>) = StandAtOnce(at, list::requestScrollToItem)

@Composable
internal fun StandAtOnce(at: () -> Pair<Int, Int>, place: (Int, Int) -> Unit) {
    val seen = remember { intArrayOf(CategorySlide.changes) }
    if (seen[0] != CategorySlide.changes) androidx.compose.runtime.SideEffect {
        seen[0] = CategorySlide.changes
        val (i, off) = at(); if (i >= 0) place(i, off)
    }
}

/**
 * Update 174: going round a row of only [n] games, whether the copy [off] places from the one you're on is the one drawn —
 * each game once ([before] of them may stand before it), so a short category doesn't show the same games again and again
 * (two Android games stood three times, four games twice each side). With more games than fit nothing changes.
 */
internal fun drawnOnce(off: Int, n: Int, before: Int = (n - 1) / 2): Boolean {
    if (n <= 0) return true
    // (Update 324: Endless › Fill the row — the games again past both edges, every layout.)
    if (com.shelf.launcher.data.Features.endlessFill.value) return true
    val b = before.coerceIn(0, n - 1)
    return off >= -b && off <= n - 1 - b
}

/**
 * 824 (D557, owner 24 Dec: "still somewhat weird when it's only 2 or a bit more games, like skips back and forward"): how much a
 * copy standing [rel] places from where the row is right now shows on a short endless row - whole inside the window of
 * [drawnOnce], fading over the one place past either end. A game going round leaves at one end exactly as its next copy comes in
 * at the other. [startOpen]: the row's own start already takes a leaving game away (it slides off the screen, or has a fade). Pure.
 */
internal fun onceFade(rel: Float, n: Int, before: Int = (n - 1) / 2, startOpen: Boolean = false): Float {
    if (n <= 0) return 1f
    val b = before.coerceIn(0, n - 1)
    val out = maxOf(if (startOpen) 0f else -b - rel, rel - (n - 1 - b))
    return (1f - out).coerceIn(0f, 1f)
}

/**
 * 824 (D557): which places of a short endless row are built and how much each shows, following the GLIDE. The window of
 * [drawnOnce] was picked round the game you're on (or the glide's whole part), so with two or a few games a neighbour vanished
 * on one side and stood on the other in one frame, at the press or at the end of the slide. While the row glides, the windows of
 * both places it stands between are built and [alpha] hands over from one to the other; settled it is each game once, as before.
 * A row with more games than [places] (or with Fill the row on) isn't [short]: every place is drawn, nothing fades.
 */
@androidx.compose.runtime.Stable
internal class OnceGlide(
    val short: Boolean, private val n: Int, private val pos: androidx.compose.runtime.State<() -> Float>,
    private val ends: androidx.compose.runtime.State<IntRange>
) {
    /** Whether place [i] is built, with the selection at [focus]. */
    fun built(i: Int, focus: Int, before: Int = (n - 1) / 2): Boolean =
        !short || drawnOnce(i - focus, n, before) || ends.value.let { drawnOnce(i - it.first, n, before) || drawnOnce(i - it.last, n, before) }
    /** Every place built, in order (a [short] row). */
    fun places(focus: Int, before: Int = (n - 1) / 2): List<Int> =
        (minOf(focus, ends.value.first) - n..maxOf(focus, ends.value.last) + n).filter { built(it, focus, before) }
    /** How much place [i] shows now (read it while drawing). */
    fun alpha(i: Int, before: Int = (n - 1) / 2, startOpen: Boolean = false): Float =
        if (!short) 1f else onceFade(i - pos.value(), n, before, startOpen)
}

/** [OnceGlide] for a row of [n] games drawing [places] places at most; [pos] is where the row is, in places (read lazily). */
@Composable
internal fun rememberOnceGlide(n: Int, loop: Boolean, places: Int, pos: () -> Float): OnceGlide {
    val now = androidx.compose.runtime.rememberUpdatedState(pos)
    val ends = remember {
        androidx.compose.runtime.derivedStateOf {
            // (827: within a hundredth of a game the leaving copy shows a hundredth of itself: gone. A glide's last pixels - glideSpring -
            // take a while longer, and the second copy stood there, unseen, until the very end.)
            val p = now.value()
            kotlin.math.floor(p + 0.01f).toInt()..kotlin.math.ceil(p - 0.01f).toInt()
        }
    }
    val short = loop && n >= 2 && n <= places && !com.shelf.launcher.data.Features.endlessFill.state.value
    return remember(short, n) { OnceGlide(short, n, now, ends) }
}


/**
 * Batch 523: how many D-pad steps of [step] (+1 / -1) went by since the row last looked: [ticks] key steps were made; if
 * that many lead from [from] to [focus] on [n] games they all count, else one (a tick that also moved by other means). Pure.
 */
internal fun loopSteps(from: Int, focus: Int, n: Int, step: Int, ticks: Int): Int {
    if (n <= 0 || step == 0 || ticks <= 1) return 1
    val k = ticks.coerceAtMost(n * 8)
    return if ((from + step * k).mod(n) == focus.mod(n)) k else 1
}

/**
 * Batch 524 (owner: "exactly one logical selected game and one visually selected game"): whether place [slot] (showing
 * game [game]) is the lit one. Going round with Fill the row on, the same game can stand at several places: only the one
 * at the endless place [target] is lit. Otherwise each game stands once, so the game you're on ([focus]) is the lit one.
 */
internal fun loopLit(loop: Boolean, fill: Boolean, slot: Int, target: Int, game: Int, focus: Int): Boolean =
    if (loop && fill) slot == target else game == focus

/**
 * Batch 523 (owner: Endless "the same game appears or is highlighted several times" with few games): the slots a
 * hand-drawn endless list draws around [base] (its rounded scroll place), [half] each side, as (virtual place, game index).
 * With more games than slots, every slot (games repeat only far apart, never on screen twice); with fewer, each game ONCE,
 * at its copy nearest the scroll place (so one game, two, three... show once each and step round predictably); Endless off:
 * the real places only; [fill] (Endless › Fill the row) keeps every slot as before. Pure.
 */
internal fun loopSlots(base: Int, count: Int, half: Int, loop: Boolean, fill: Boolean = false): List<Pair<Int, Int>> {
    if (count <= 0) return emptyList()
    if (!loop) return (base - half..base + half).filter { it in 0 until count }.map { it to it }
    // (Endless › Fill the row, the owner's own choice, keeps the copies.)
    if (fill || count >= 2 * half + 1) return (base - half..base + half).map { it to it.mod(count) }
    return (0 until count).map { i ->
        val v = i + count * Math.floorDiv(base - i + count / 2, count)
        v to i
    }.sortedBy { it.first }
}
