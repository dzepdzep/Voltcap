package com.shelf.launcher.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.foundation.gestures.stopScroll

/*
 * 810 (D475 / D472 / D462 / D466, owner 2 Dec: "remove the '+N' hidden-category counters; one shared smoothly scrolling strip -
 * D-pad auto-scroll keeping the focused tab whole, touch swipe, subtle edge fades, selected highlight, whole labels, no shrink,
 * shoulder shortcuts kept - on every screen that uses it, all UI scales"): every row of chips / tabs that used update 294's
 * whole-chip pager ("‹ +N" / "+N ›", only whole chips shown, a drag stepping a chip at a time) is now one strip that scrolls:
 *  - all chips at their own width, in a row that scrolls sideways (touch: drag and fling);
 *  - the chip you're on ([focused], or the one holding real D-pad focus - whichever changed last) glides into view and is kept
 *    whole, clear of the fades (StripScroll.target);
 *  - the ends fade out softly where more chips carry on past them (GlidingChips' fade ramp, the home bar's look);
 *  - nothing hidden behind a counter; nothing shrunk to fit (a single name longer than the whole strip slides inside its chip);
 *  - when everything fits it sits as before ([align], as wide as its chips unless the caller asks for more).
 * The chips' focus rings / glows above and below keep their room (the strip is drawn [RING] taller than it lays out).
 * The home's own category bar (GlidingChipRow) works the same way and shares GlidingChips' pure parts.
 */

/**
 * 529j: the pure parts of [WholeChipRow]'s glide (ChipGlide529Test). At rest the row is exactly update 294's: only whole
 * chips show. Between two windows the strip moves as one piece and a chip shows as much as it is inside the span of whole
 * chips - an incoming chip slides in from the edge and comes up as it enters, never appears whole at once.
 */
internal object ChipGlide {
    const val MS = 280
    /** QA A/B only (voltcap_test_chipglide legacy): the old instant re-layout, for a same-build before / after recording. */
    @Volatile var legacy = false
    /** Tests only (ChipStrip529RoboTest): each placement's chip x and how much of each shows. Null in the app. */
    @Volatile var probe: ((FloatArray, FloatArray) -> Unit)? = null

    /**
     * QA only (QaTrace on): one `chipglide` line per placed frame of a row that is moving, and its first frame at rest -
     * `row=<id> k=<progress> a=<how much of each chip shows> x=<each chip's x>` - so tools/qa/tools/chipglide.py can check
     * frame by frame on the handheld that nothing came in whole in one frame (a pop-in) and nothing jumped.
     */
    fun qa(row: String, k: Float, xs: FloatArray, al: FloatArray) {
        if (!QaTrace.on) return
        QaTrace.event("chipglide", "row=$row k=${"%.3f".format(k)} a=" + al.joinToString(",") { "%.2f".format(it) } +
            " x=" + xs.joinToString(",") { it.toInt().toString() })
    }
    fun lerp(a: Float, b: Float, k: Float): Float = a + (b - a) * k
    /** A new glide starts where the strip is drawn now ([k] of the way from [from] to [to]) - mid-glide too. Pure. */
    fun restart(from: Float, to: Float, k: Float): Float = lerp(from, to, k)
    /** Where each chip starts on the strip (chip 0 at 0). */
    fun starts(widths: IntArray, gap: Int): IntArray {
        val out = IntArray(widths.size); var x = 0
        for (i in widths.indices) { out[i] = x; x += widths[i] + gap }
        return out
    }
    /** How much of a chip at [x] (width [w]) lies inside [l, r]: 0 (none) .. 1 (whole). */
    fun inside(x: Float, w: Float, l: Float, r: Float): Float {
        if (w <= 0f || r <= l) return 0f
        return ((minOf(x + w, r) - maxOf(x, l)) / w).coerceIn(0f, 1f)
    }
}

/** 810 (pure, StripScroll810Test): where a scrolling chip strip stands so the chip you're on is whole and clear of the fades. */
internal object StripScroll {
    /** The fade at each end: GlidingChips' 56 dp, never more than a sixth of a narrow strip. */
    fun fadePx(fadeDp56Px: Float, viewW: Int): Float = minOf(fadeDp56Px, viewW / 6f).coerceAtLeast(0f)
    /**
     * 815 (D498 - Pocket Quest x1.3 on the RP Classic: the selected 'Sega Mega Drive / Genesis' was capped at the strip less both
     * fades, 212 of 316 px, could not wrap and slid, cut at the strip's end). The chip you're on may take the whole strip; the
     * fades then narrow to the room it leaves ([keptW] its width, 0 = not measured), so it stands whole and clear of them. Pure.
     */
    fun keptFade(fade: Float, viewW: Int, keptW: Int): Float =
        if (keptW <= 0 || viewW <= 0) fade else minOf(fade, ((viewW - keptW) / 2f).coerceAtLeast(0f))
    /**
     * The scroll for the chip at [left] (width [width]) in a strip [viewW] wide scrolled to [cur]: unchanged when it already
     * stands whole between the fades ([margin] each side); else the least move that brings it there; a chip wider than the room
     * between the fades shows its start. Pure.
     */
    fun target(left: Int, width: Int, viewW: Int, cur: Int, margin: Int): Int {
        val room = viewW - 2 * margin
        if (room <= 0 || width >= room) return left - margin.coerceAtMost(maxOf(0, (viewW - width) / 2))
        val onL = left - cur; val onR = onL + width
        return when {
            onL < margin -> left - margin
            onR > viewW - margin -> left + width - (viewW - margin)
            else -> cur
        }
    }
    /** The drawn strip reaches this far above and below its laid-out box, for the chips' focus rings. */
    val RING = 8.dp
    /** 812 (D488, pure): a strip glides to [target] only over a short way (at most half its width [viewW]); further - a wrap, a jump
     *  across the list - it snaps, so the selected tab is whole in the same frames as the collection it names. */
    fun glides(cur: Int, target: Int, viewW: Int): Boolean = viewW > 0 && kotlin.math.abs(target - cur) <= viewW / 2
}


@Composable
internal fun WholeChipRow(
    count: Int,
    /** The chip you're on (kept whole); -1 when the row follows real focus only. */
    focused: Int,
    modifier: Modifier = Modifier,
    spacing: Dp = 6.dp,
    /** Where the chips sit when they don't fill the row. */
    align: Alignment.Horizontal = Alignment.Start,
    startPadding: Dp = 0.dp,
    endPadding: Dp = 0.dp,
    /** (810: no "+N" hints any more - kept so callers need no change) */
    @Suppress("UNUSED_PARAMETER") hintColor: Color = Color.White.copy(alpha = 0.72f),
    @Suppress("UNUSED_PARAMETER") hintSize: TextUnit = 12.sp,
    /** (816, D494) every chip may take the whole strip, not only the kept one - Pocket's crowded tabs. Off: the fade-capped chips as before. */
    wideChips: Boolean = false,
    chip: @Composable (Int) -> Unit
) {
    // Update 460 (KONKR Pocket crash in 0.6.66: IndexOutOfBounds 6 / 6 in the Cube hub's tabs): when the list gets
    // shorter, an old chip's slot can still be recomposed once before it is dropped — it then draws nothing instead of
    // asking its caller for an item that no longer exists.
    val liveCount = androidx.compose.runtime.rememberUpdatedState(count)
    val scroll = androidx.compose.foundation.rememberScrollState()
    val lefts = remember(count) { IntArray(count) }
    val widths = remember(count) { IntArray(count) }
    val laidOut = remember { mutableIntStateOf(0) }
    val viewW = remember { mutableIntStateOf(0) }
    // The chip kept whole: the one that changed last - the row's own ([focused]) or the one holding real D-pad focus.
    val keep = remember { mutableIntStateOf(focused) }
    val keptW = remember { mutableIntStateOf(0) } // (815, D498: the kept chip's width - it re-aims the strip when the chip grows)
    // (919: only when the row's own chip has changed. It was put back at every redraw, so a chip the D-pad was on was never the kept
    // one: it stood where Android had scrolled it to, half under the fade, and the strip never came back to its own chip.)
    val own = remember { intArrayOf(focused) }
    if (own[0] != focused) { own[0] = focused; if (focused >= 0) keep.intValue = focused } // (812, D488: the same frame, not one effect later)
    val density = LocalDensity.current
    val fade56 = with(density) { GlidingChips.FADE_DP.dp.toPx() }
    val ring = with(density) { StripScroll.RING.roundToPx() }
    val first = remember { booleanArrayOf(true) }
    // 815b (RP Classic Library x1.0 on 6650000: L2 back to 'All' left it off screen for ~0.6 s - the effect was keyed on the kept
    // chip's width, and a selected tab that grows (its game count comes in) restarted it every frame, cancelling each glide before
    // it moved). The width is followed INSIDE one run: the strip aims once, then re-aims after each new width is laid out (D498:
    // the kept chip may take the whole strip), one move after another - a growing chip never cancels the glide.
    // 918 (D964, Thor: "Rediscover" lit but half under the fade): the light arriving on the chip scrolls it "just into view" and that
    // stopped the strip's own glide for good. When something else took the strip - not your finger - it aims again once that has stopped.
    val dragged = remember { booleanArrayOf(false) }
    androidx.compose.runtime.LaunchedEffect(scroll) { scroll.interactionSource.interactions.collect { if (it is androidx.compose.foundation.interaction.DragInteraction.Start) dragged[0] = true } }
    val lit = remember { booleanArrayOf(false) }
    val back = remember { mutableIntStateOf(0) } // (919: counted up when the light leaves the strip - lit and left within one frame, [keep] is the same as before)
    androidx.compose.runtime.LaunchedEffect(keep.intValue, viewW.intValue, count) {
        val f = keep.intValue
        if (f !in 0 until count || viewW.intValue <= 0) return@LaunchedEffect
        androidx.compose.runtime.snapshotFlow { laidOut.intValue }.first { f < widths.size && widths[f] > 0 }
        suspend fun glide() {
            if (f >= widths.size || widths[f] <= 0) return
            val margin = StripScroll.keptFade(StripScroll.fadePx(fade56, viewW.intValue), viewW.intValue, widths[f]).toInt()
            val target = StripScroll.target(lefts[f], widths[f], viewW.intValue, scroll.value, margin).coerceIn(0, scroll.maxValue)
            if (target != scroll.value) {
                // (812, D488 - RP Classic Library wrap on 810: R2 from the last tab to 'All' glided ~5400 px for ~720 ms with no tab
                // selected in view while the grid already showed All. A long way (a wrap, a jump, a long neighbour) snaps: the selected
                // tab and the collection agree at once; a step to a neighbour still glides.)
                if (first[0] || ChipGlide.legacy || !StripScroll.glides(scroll.value, target, viewW.intValue)) scroll.scrollTo(target)
                else scroll.animateScrollTo(target, androidx.compose.animation.core.tween(ChipGlide.MS, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
        }
        suspend fun aim() {
            dragged[0] = false
            repeat(4) {
                try { glide(); return } catch (e: kotlinx.coroutines.CancellationException) {
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    if (dragged[0]) return
                    androidx.compose.runtime.snapshotFlow { scroll.isScrollInProgress }.first { !it }
                }
            }
        }
        // (919: the light left the strip: Android's own scroll to the chip it had lit is still on its way - it ends, and the strip aims)
        launch { androidx.compose.runtime.snapshotFlow { back.intValue }.drop(1).collect { if (!dragged[0]) scroll.stopScroll(); aim() } }
        aim()
        first[0] = false
        // (sequential: waits for the glide above. 924, D966 - Thor: "What should I play?" opened again stood on Continue Adventure with
        // Travel out of sight: the light had touched that tab and left within one frame, the strip looked before Android's own scroll to it
        // had begun, and nothing looked again. Now it looks whenever the strip has come to rest or its chips have moved - unless your finger
        // put it there. It ends: a chip that stands whole moves nothing.)
        var seenW = keptW.intValue
        androidx.compose.runtime.snapshotFlow { listOf(keptW.intValue, laidOut.intValue, scroll.maxValue, if (scroll.isScrollInProgress) 1 else 0) }.collect {
            val grew = keptW.intValue != seenW; seenW = keptW.intValue
            if (it[3] == 0 && !lit[0] && !dragged[0] && own[0] in 0 until count && keep.intValue != own[0]) keep.intValue = own[0] // (no light on the strip: your own chip)
            if (grew || (it[3] == 0 && !dragged[0])) aim()
        }
    }
    androidx.compose.runtime.LaunchedEffect(Unit) { kotlinx.coroutines.delay(400); first[0] = false }
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier
            // (drawn RING taller than laid out: the masked layer below must not cut the chips' focus rings above / below)
            .layout { m, c ->
                val p = m.measure(if (c.hasBoundedHeight) c.copy(maxHeight = c.maxHeight + 2 * ring, minHeight = c.minHeight + 2 * ring)
                    else c.copy(minHeight = c.minHeight + 2 * ring))
                layout(p.width, (p.height - 2 * ring).coerceAtLeast(0)) { p.place(0, -ring) }
            }
            .onSizeChanged { viewW.intValue = it.width }
            .graphicsLayer {
                compositingStrategy = if (scroll.maxValue > 0) androidx.compose.ui.graphics.CompositingStrategy.Offscreen
                    else androidx.compose.ui.graphics.CompositingStrategy.Auto
            }
            .drawWithContent {
                drawContent()
                if (scroll.maxValue <= 0) return@drawWithContent
                // (the ends fade in as the strip moves away from them and out as it arrives - GlidingChips.fadeStrength)
                val fade = StripScroll.keptFade(StripScroll.fadePx(fade56, size.width.toInt()), size.width.toInt(), keptW.intValue)
                val fl = GlidingChips.fadeStrength(scroll.value, fade)
                val fr = GlidingChips.fadeStrength(scroll.maxValue - scroll.value, fade)
                if (fl > 0f) drawRect(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 1f - fl), Color.Black), startX = 0f, endX = fade),
                    size = androidx.compose.ui.geometry.Size(fade, size.height), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
                )
                if (fr > 0f) drawRect(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color.Black, Color.Black.copy(alpha = 1f - fr)), startX = size.width - fade, endX = size.width),
                    topLeft = androidx.compose.ui.geometry.Offset(size.width - fade, 0f),
                    size = androidx.compose.ui.geometry.Size(fade, size.height), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
                )
            }
            .padding(vertical = StripScroll.RING)
    ) {
        // A chip never wider than the strip less its two fades (a name longer than that slides inside its own chip - FullText).
        // (815, D498: the chip you're on may take the whole strip - its name wraps / fits whole there; the fades give way, keptFade.)
        val maxChip = with(density) { (constraints.maxWidth - 2 * StripScroll.fadePx(fade56, constraints.maxWidth)).toInt().coerceAtLeast(1).toDp() }
        val maxKept = with(density) { constraints.maxWidth.coerceAtLeast(1).toDp() }
        androidx.compose.foundation.layout.Row(
            // (919: opening a window lights one of its first chips for a moment; the strip went there and stayed, the chip you're on out of
            // sight - "What should I play?" opened on Travel. Once the light has left the strip, it is that chip again.)
            Modifier.onFocusChanged { if (it.hasFocus) lit[0] = true else if (lit[0]) { lit[0] = false; if (focused in 0 until count) { keep.intValue = focused; back.intValue++ } } }
                .horizontalScroll(scroll).padding(start = startPadding, end = endPadding),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing, align),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until count) {
                Box(
                    Modifier.widthIn(max = if (wideChips || i == keep.intValue) maxKept else maxChip)
                        .onGloballyPositioned { c ->
                            val x = c.positionInParent().x.toInt()
                            if (i < lefts.size && (lefts[i] != x || widths[i] != c.size.width)) { lefts[i] = x; widths[i] = c.size.width; laidOut.intValue++ }
                            if (i == keep.intValue && keptW.intValue != c.size.width) keptW.intValue = c.size.width
                        }
                        .onFocusChanged { if (it.hasFocus) keep.intValue = i }
                ) { if (i < liveCount.value) chip(i) }
            }
        }
    }
}
