package com.shelf.launcher.ui

import com.shelf.launcher.ui.theme.onDarkGround
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.foundation.basicMarquee
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription

/**
 * Text that shrinks (from [maxSize] down to [minSize]) until it fits the room it's given in at most
 * [maxLines] lines — wrapping first, getting smaller second, and only cutting off with "…" when even
 * the smallest size plus one extra line can't hold it. Used for lyrics and song titles, which used to be
 * cut off at the screen edge or after a fixed two lines on small screens (the lower screen of a
 * dual-screen handheld especially).
 *
 * The height it may use comes from the incoming constraints (bounded) or [maxHeight] in px.
 */
@Composable
internal fun FitText(
    text: String,
    color: Color,
    maxSize: TextUnit,
    minSize: TextUnit,
    maxLines: Int,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    // The surrounding text style (the interface font: plain, 32-bit…), so a fitted title or lyric uses
    // the same font as the text next to it (it used to fall back to the default font).
    style: TextStyle = uiFontStyle(),
    lineHeightRatio: Float = 1.18f,
    /** Extra limit on the height in px (0 = only what the parent allows). */
    maxHeight: Int = 0,
    /**
     * 676r (D340, rule 11): where even the smallest size and an extra line don't fit, slide the whole text along one line
     * (FullText's slow marquee) instead of ending it in "…". Off keeps the old last resort for the music players' lyrics.
     */
    slideWhenCut: Boolean = false,
    /**
     * 678r (D350): false = never take the extra line - where the smallest size doesn't fit [maxLines], slide (needs
     * [slideWhenCut]). For a plate of fixed height over art (the Channel grid's name), where a second line rose over the badges.
     */
    extraLine: Boolean = true,
    /**
     * 682as (owner 24 Nov, Arcade): a size fits only when the longest word fits a line too - words wrap whole, never split.
     */
    wholeWords: Boolean = false,
    /**
     * 682as (owner 24 Nov, Arcade - "prefer static text for unfocused machines"): where nothing fits and [slideWhenCut] is off, the
     * text stays still at the smallest size - whole lines only, no "…" - instead of the lyrics' ellipsis. For text whose whole
     * wording is reachable elsewhere (the machine you move onto shows it in full, and the game's name is beside it).
     */
    stillWhenCut: Boolean = false,
    /**
     * 795 (D412, S1 KONKR / S2 RP Classic x1.3: a far arcade machine's tube left 10 - 23 px for its name and the name was laid out in
     * 2 - 4 lines anyway - cut in height): never more lines than the box's height holds at the size picked (condensed to fit them),
     * and where not even one line fits, no text at all - for decoration whose whole wording is reachable elsewhere (the machine you
     * move onto shows it in full). Needs a bounded height. Off = as before.
     */
    roomLines: Boolean = false,
    /** 830: always as tall as [maxLines] lines at [maxSize] ([FullText]'s `reserve`), so what is under a name never moves with it. */
    reserve: Boolean = false
) {
    // Centred / end-aligned text fills the width, so it's placed the same way while it fades in and out
    // (it used to start at the left edge and then jump to the middle once the old line was gone).
    val wide = textAlign == TextAlign.Center || textAlign == TextAlign.End
    val room = if (reserve) Modifier.heightIn(min = reservedLinesHeight(maxSize, maxSize * lineHeightRatio, fontWeight, style = style, lines = maxLines)) else Modifier
    BoxWithConstraints(modifier.then(room), contentAlignment = if (wide) androidx.compose.ui.Alignment.TopCenter else androidx.compose.ui.Alignment.TopStart) {
        val measurer = rememberTextMeasurer(cacheSize = 8)
        val w = constraints.maxWidth
        val parentH = if (constraints.hasBoundedHeight) constraints.maxHeight else Constraints.Infinity
        val h = if (maxHeight > 0) minOf(maxHeight, parentH) else parentH
        val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val fit = remember(text, w, h, maxSize, minSize, maxLines, fontWeight, style, lineHeightRatio, extraLine, wholeWords, stillWhenCut, roomLines, fontScale) {
            fun styled(s: Float) = style.copy(fontSize = s.sp, lineHeight = (s * lineHeightRatio).sp, fontWeight = fontWeight ?: style.fontWeight)
            val longest = if (wholeWords) text.split(' ', '\n').maxByOrNull { it.length }.orEmpty() else ""
            fun fits(s: Float, lines: Int): Boolean {
                if (w <= 0 || w == Constraints.Infinity) return true
                if (longest.isNotEmpty() && measurer.measure(longest, styled(s), softWrap = false, maxLines = 1).size.width > w) return false
                val r = measurer.measure(
                    text, styled(s), overflow = TextOverflow.Clip, maxLines = lines,
                    constraints = Constraints(maxWidth = w, maxHeight = h)
                )
                return !r.hasVisualOverflow
            }
            val top = maxSize.value
            val bottom = minOf(minSize.value, top)
            var s = top
            var lines = maxLines
            // Step down ~6 % at a time: a handful of measurements at most, and only when the text changes.
            // (682au, owner 24 Nov - Arcade B: on the RP Classic the step-down cost ~1.5 ms per text, ~11 ms of each ~100 ms game
            // change. The same steps, searched by halves: the first step that fits, in ~4 measurements instead of up to ~20.
            // FitSearch.legacy: the old walk, QA A/B only.)
            s = fitStepSize(top, bottom, FitSearch.legacy.value) { fits(it, lines) }
            // (812, the shared rule behind D467 / D464 / D445 - RP Classic x1.3: 'Achievements' slid in 152 of 168 px. With larger
            // text (x1.3) a text that would slide may step under its floor, never under 115 % of what x1.0 draws at that floor
            // (largeTextFloor): larger than at x1.0, and whole.)
            if (slideWhenCut && !fits(s, lines)) {
                val floor = largeTextFloor(bottom, fontScale)
                if (floor < bottom) { val s2 = fitStepSize(bottom, floor, FitSearch.legacy.value) { fits(it, lines) }; if (fits(s2, lines)) s = s2 }
            }
            if (extraLine && !fits(s, lines)) lines = maxLines + 1
            // (795, D412: no more lines than the box holds; none at all = nothing drawn)
            var none = false
            if (roomLines && h != Constraints.Infinity && h > 0) {
                val lineH = measurer.measure("Ag", styled(s), softWrap = false, maxLines = 1).size.height.coerceAtLeast(1)
                val room = h / lineH
                if (room < 1) none = true else if (lines > room) lines = room
            }
            if (none) return@remember FitPick(s, 0, false, true, 0)
            // (682as: a still text that fits nowhere at its smallest size is laid out wider and drawn condensed - the least squeeze,
            // never under half, that holds the whole text in its lines and the longest word on one line.)
            var layoutW = 0
            // (812: a short label (a word or two, <= 12 letters - 'Achievements', 'START', a clock) that still misses by a little is drawn
            // a little condensed (>= 0.85) instead of sliding: a label that slides reads as broken (clashcheck 'tiny slide').)
            val shortLabel = slideWhenCut && shortLabelCondenses(text)
            val minK = if (stillWhenCut && !slideWhenCut) 0.5f else SHORT_LABEL_CONDENSE
            if ((stillWhenCut && !slideWhenCut || shortLabel) && w > 0 && w != Constraints.Infinity && !fits(s, lines)) {
                fun fitsAt(lw: Int): Boolean {
                    if (longest.isNotEmpty() && measurer.measure(longest, styled(s), softWrap = false, maxLines = 1).size.width > lw) return false
                    return !measurer.measure(text, styled(s), overflow = TextOverflow.Clip, maxLines = lines,
                        constraints = Constraints(maxWidth = lw, maxHeight = h)).hasVisualOverflow
                }
                var k = 0.95f
                while (k >= minK - 0.001f && !fitsAt((w / k).toInt())) k -= 0.05f
                layoutW = (w / k.coerceAtLeast(minK)).toInt()
                // (795, roomLines: even half as wide it doesn't fit the lines the box holds - nothing drawn, never a cut text)
                if (roomLines && !fitsAt(layoutW)) return@remember FitPick(s, 0, false, true, 0)
                // (812: a short label that doesn't fit even condensed slides as before)
                if (shortLabel && !fitsAt(layoutW)) layoutW = 0
                else if (shortLabel) return@remember FitPick(s, lines, false, false, layoutW)
            }
            val slides = slideWhenCut && !fits(s, lines)
            // (837, D657: it slides on one line, so as large as the lines it gives up leave room for - a badge's long name slid by in 8 sp
            // letters under names of 11 sp. With one line as before.)
            if (slides && lines > 1 && !roomLines) {
                val oneLine = if (h == Constraints.Infinity || h <= 0) top else measurer.measure("Ag", styled(top), softWrap = false, maxLines = 1).size.height
                    .let { if (it <= h) top else top * h / it }
                s = minOf(top, s * maxLines, oneLine).coerceAtLeast(s)
            }
            FitPick(s, lines, slides, layoutW == 0, layoutW)
        }
        if (fit.second == 0) return@BoxWithConstraints // (795, roomLines: not one line fits - nothing drawn)
        @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
        // (676y: it slides at the size it shrank to - a far arcade machine's sign is a few px tall; at the full size its letters
        // were cut in height.)
        if (fit.third) FullTextMarquee(
            text, color, fit.first.sp, if (wide) Modifier.fillMaxWidth() else Modifier, fontWeight, null, TextUnit.Unspecified,
            (fit.first * lineHeightRatio).sp, textAlign, style
        ) else Text(
            text, color = color,
            fontSize = fit.first.sp, lineHeight = (fit.first * lineHeightRatio).sp,
            fontWeight = fontWeight, textAlign = textAlign, style = withInkEdge(style, color),
            // qa-ok: TRUNCATE (lyrics / song titles in a fixed box: only after the smallest readable size AND an extra line)
            maxLines = fit.second, overflow = if (stillWhenCut) TextOverflow.Clip else TextOverflow.Ellipsis,
            // (682as: a word wider than the line even at the smallest size is never split: the lines are laid out as wide as that
            // word and drawn narrower - condensed letters, as an arcade screen's lettering is - at the smallest size's height.)
            modifier = (if (wide) Modifier.fillMaxWidth() else Modifier).then(
                if (!fit.fourth) Modifier.condensedTo(fit.wordW) else Modifier)
        )
    }
}

/**
 * 812 (pure, shared): the floor a text that would otherwise slide may step down to with larger text ([fontScale] > 1.05): never
 * under 115 % of what x1.0 draws at [floorSp] (so x1.3 still reads larger than x1.0), never under 72 % of [floorSp]. At x1.0 the
 * floor itself.
 */
internal fun largeTextFloor(floorSp: Float, fontScale: Float): Float =
    if (fontScale <= 1.05f) floorSp else maxOf(floorSp * 0.72f, minOf(floorSp, floorSp / fontScale * 1.15f))

/** 812: the least a short label is condensed to instead of sliding. */
internal const val SHORT_LABEL_CONDENSE = 0.85f

/** 812 (pure): a label short enough to be condensed a little rather than slide - one or two words, at most 12 letters. */
internal fun shortLabelCondenses(text: String): Boolean {
    val t = text.trim()
    return t.isNotEmpty() && t.length <= 12 && '\n' !in t && t.split(' ').size <= 2
}

/**
 * Only the interface font (Normal / 32-bit, Appearance › Interface style) as a style to build on: texts that set a
 * style of their own (a shadow, centred lines) keep their sizes and spacing and just take the font.
 */
@Composable
internal fun uiFontStyle(): TextStyle = TextStyle(fontFamily = androidx.compose.material3.LocalTextStyle.current.fontFamily)

/**
 * 839 (owner: "the letters are almost always white and the background white or light colored"): true over a home screen, where
 * a name can stand on any picture. Light letters then always have at least a thin dark edge ([withInkEdge]).
 */
internal val LocalInkEdge = androidx.compose.runtime.staticCompositionLocalOf { false }

/** 839 (pure; 841, D706: the accent's orange too, about 2 : 1 on a white picture): letters that need the edge: light ones that are really drawn (not a style's hollow or see-through lettering). */
internal fun needsInkEdge(color: Color, style: TextStyle): Boolean =
    color != Color.Unspecified && color.alpha > 0.3f && color.luminance() > 0.3f && style.shadow == null && style.drawStyle == null

/** 839: [style] with a thin dark edge when [color] needs one over a home's pictures. A style with its own shadow, glow or outline stays as it is. */
@Composable
internal fun withInkEdge(style: TextStyle, color: Color): TextStyle {
    if (!LocalInkEdge.current || !needsInkEdge(color, style)) return style
    val k = com.shelf.launcher.data.Features.nameBlur.state.value / 100f // (Settings › "Blur behind the names": 0 = none, there as well)
    if (k <= 0f) return style
    val px = androidx.compose.ui.platform.LocalDensity.current.density
    return remember(style, k, px) { style.copy(shadow = inkEdge(px)) } // (841: dimmed letters keep the whole edge, they need it most)
}

/**
 * 841 (D706, Flip 2: the orange category line and Library's selected name on a light picture): the accent as small letters straight on a
 * home's picture - a third of the way to white, so its dark edge carries it on a light one; still the theme's colour.
 */
internal fun accentOnPicture(accent: Color, light: Boolean = false): Color = androidx.compose.ui.graphics.lerp(accent, Color.White, if (light) 0.8f else 0.35f)

/** 884 (D865): [accentOnPicture] in the theme's accent - a light theme's is deep, made for its white windows, and stood 1.9:1 on the grey home: nearly white there. */
@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
internal fun themeAccentOnPicture(): Color = accentOnPicture(com.shelf.launcher.ui.theme.ShelfTheme.accent, lightPage())

/**
 * 885 (D870): small writing in the theme's accent on a home's dark ground (a dark panel, a dimmed picture). A light theme's accent is deep, made for
 * its white windows; dark themes' own accent, unchanged. Not for buttons, bars and frames: those keep [ShelfTheme.accent].
 */
@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
internal fun accentOnDark(): Color = com.shelf.launcher.ui.theme.ShelfTheme.colors.onDarkGround().accent

/**
 * 887 (D870, Flip 2): small writing in the accent straight on a home's own ground, no panel under it. A light theme's ground is a mid grey there, not
 * dark: its pale blue was 1.3 to 2.4 : 1 - white, as the other names beside it. Dark themes: [dark], their own accent.
 */
@androidx.compose.runtime.Composable
@androidx.compose.runtime.ReadOnlyComposable
internal fun accentOnGround(dark: Color = com.shelf.launcher.ui.theme.ShelfTheme.accent): Color = if (lightPage()) Color.White else dark

/** 887 (D870): the dark edge for such writing where a light theme's ground needs it; nothing on a dark theme. */
@androidx.compose.runtime.Composable
internal fun groundEdge(): androidx.compose.ui.text.TextStyle =
    if (lightPage()) androidx.compose.ui.text.TextStyle(shadow = inkEdge(androidx.compose.ui.platform.LocalDensity.current.density)) else androidx.compose.ui.text.TextStyle.Default

/** 839: the edge itself: about 2.5 dp of dark round the letters. */
internal fun inkEdge(density: Float) =
    androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.9f), androidx.compose.ui.geometry.Offset(0f, 0.5f * density), 2.5f * density)

/** 839: a layout's own plain label (counts, button hints, small facts) with that edge where it needs one: Material's Text otherwise. */
@Composable
internal fun InkText(
    text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: androidx.compose.ui.text.font.FontStyle? = null, fontWeight: FontWeight? = null, fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified, textDecoration: androidx.compose.ui.text.style.TextDecoration? = null,
    textAlign: TextAlign? = null, lineHeight: TextUnit = TextUnit.Unspecified, overflow: TextOverflow = TextOverflow.Clip, softWrap: Boolean = true, maxLines: Int = Int.MAX_VALUE, minLines: Int = 1,
    onTextLayout: ((androidx.compose.ui.text.TextLayoutResult) -> Unit)? = null, style: TextStyle = androidx.compose.material3.LocalTextStyle.current
) = Text(
    text, modifier, color = color, fontSize = fontSize, fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
    textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
    onTextLayout = onTextLayout, style = withInkEdge(style, color)
)

/**
 * Update 136: the smallest size a text that shrinks to fit may reach — 60 % of [size], but never under 10 sp (or
 * [size] itself, when that's smaller). Text that shrank to 6–7 sp was barely readable on a handheld's screen; past
 * this it ends in "…" instead.
 */
internal fun fitMin(size: TextUnit): TextUnit =
    if (size.isSp) kotlin.math.max(size.value * 0.6f, kotlin.math.min(size.value, 10f)).sp else size * 0.6f


/**
 * 779 (owner, Night at x1.3): a label with a standard shorter form - a console's short name ("SNES" for "Super Nintendo
 * Entertainment System") - shows [full] when it fits on one line in the room it has, else [short], so the tag never shows an
 * arbitrary slice of a sliding name. Only if even [short] doesn't fit does it slide ([FullText], start first). [full] stays the
 * label's accessible name either way.
 */
@Composable
internal fun FullTextOrShort(
    full: String, short: String, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null, style: TextStyle = androidx.compose.material3.LocalTextStyle.current,
    /** 818: the lines [full] may take (its words whole) before [short] stands in. */
    maxLines: Int = 1, lineHeight: TextUnit = TextUnit.Unspecified, textAlign: TextAlign? = null,
    /** [FullText]'s `reserve`: the room of [maxLines] lines, whichever form shows. */
    reserve: Boolean = true,
    /** 917: how far [full] may step down (0.85 = to 85 %) before [short] stands in. */
    stepDown: Float = 1f
) {
    val measurer = rememberTextMeasurer()
    val merged = androidx.compose.material3.LocalTextStyle.current.merge(style).copy(fontSize = fontSize, fontWeight = fontWeight ?: style.fontWeight)
        .let { if (lineHeight == TextUnit.Unspecified) it else it.copy(lineHeight = lineHeight) }
    BoxWithConstraints(modifier.semantics { contentDescription = full },
        contentAlignment = if (textAlign == TextAlign.Center) androidx.compose.ui.Alignment.TopCenter else androidx.compose.ui.Alignment.TopStart) { // (915: a centred label's short form stood at the left)
        val maxW = constraints.maxWidth
        val maxH = if (maxLines > 1) constraints.maxHeight else Constraints.Infinity // (915: a plate two lines don't fit on cut the name in half)
        fun fitsAt(st: TextStyle) = maxW == Constraints.Infinity ||
            if (maxLines <= 1) measurer.measure(full, st, maxLines = 1, softWrap = false).size.width <= maxW
            else measurer.measure(full, st, maxLines = maxLines, constraints = Constraints(maxWidth = maxW.coerceAtLeast(1), maxHeight = maxH.coerceAtLeast(1)))
                .let { !it.hasVisualOverflow && !brokenWord(it) }
        val fits = remember(full, merged, maxW, maxLines, maxH) { fitsAt(merged) }
        val fitsSmaller = !fits && stepDown < 1f && remember(full, merged, maxW, maxLines, maxH, stepDown) {
            fitsAt(merged.copy(fontSize = merged.fontSize * stepDown, lineHeight = if (merged.lineHeight.isSp) merged.lineHeight * stepDown else merged.lineHeight))
        }
        val shown = if (fits || fitsSmaller || short.isBlank() || short == full) full else short
        // (818: where the whole form doesn't fit, the shown one may step down a little before it slides - 'ever played · SNES'.)
        FullText(shown, color = color, fontSize = fontSize, fontWeight = fontWeight, style = style, autoFit = !fits,
            maxLines = maxLines, lineHeight = lineHeight, textAlign = textAlign, reserve = reserve)
    }
}

/**
 * 800 (D408 x1.3, RP Classic + KONKR: Green core's 'SELECTED TITL', 'DETAI', 'OTHER A' / 'PLAYSTA', 'ALL' - spaced-out lettering a
 * few px too wide for its fixed box, so it fell back to a slide that rests cut): which of [labels] (the whole first, then a standard
 * shorter form) shows on one line, and how - the spacing tightens first (0.5 sp steps from [spacing] to [minSpacing]), then the size
 * steps down (0.5 sp from [size] to [minSize]) at the tightest spacing. [fits] says whether a label fits at a size and spacing.
 * Null = nothing fits: the caller slides the last label. Pure.
 */
internal fun trackedFit(labels: List<String>, size: Float, minSize: Float, spacing: Float, minSpacing: Float,
                        fits: (String, Float, Float) -> Boolean): Triple<String, Float, Float>? {
    for (label in labels.filter { it.isNotEmpty() }.distinct()) {
        var sp = spacing
        while (true) { if (fits(label, size, sp)) return Triple(label, size, sp); if (sp <= minSpacing) break; sp = maxOf(minSpacing, sp - 0.5f) }
        var sz = size
        while (sz > minSize) { sz = maxOf(minSize, sz - 0.5f); if (fits(label, sz, minSpacing)) return Triple(label, sz, minSpacing) }
    }
    return null
}

/**
 * 800 (D408): one line of spaced-out lettering in a fixed box ([trackedFit]); a line height of 1.15 em, so a fixed-height row never
 * clips it in height (the 30 dp header at x1.3 did, and 'ALL' slid). Nothing fits: the shorter form (or the whole) slides (FullText).
 */
@Composable
internal fun TrackedFitText(
    text: String, color: Color, fontSize: TextUnit, letterSpacing: TextUnit, modifier: Modifier = Modifier,
    minSize: TextUnit = fitMin(fontSize), minSpacing: TextUnit = 0.5.sp, short: String? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null, fontWeight: FontWeight? = null, textAlign: TextAlign? = null,
    /** 809 (D446): a still shorter standard form tried after [short] (a console's short name, "GBA") before anything slides. */
    shortest: String? = null
) {
    val measurer = rememberTextMeasurer(cacheSize = 16)
    val base = androidx.compose.material3.LocalTextStyle.current.merge(TextStyle(fontFamily = fontFamily, fontWeight = fontWeight,
        lineHeight = androidx.compose.ui.unit.TextUnit(1.15f, androidx.compose.ui.unit.TextUnitType.Em)))
    BoxWithConstraints(modifier.semantics { contentDescription = text; this[QaClip.Label] = true }) {
        val w = constraints.maxWidth
        val pick = remember(text, short, shortest, w, base, fontSize, minSize, letterSpacing, minSpacing) {
            if (w == Constraints.Infinity) Triple(text, fontSize.value, letterSpacing.value)
            else trackedFit(listOfNotNull(text, short, shortest), fontSize.value, minSize.value, letterSpacing.value, minSpacing.value) { l, sz, sp ->
                measurer.measure(l, base.copy(fontSize = sz.sp, letterSpacing = sp.sp), maxLines = 1, softWrap = false).size.width <= w
            }
        }
        if (pick != null) Text(pick.first, color = color, style = base.copy(fontSize = pick.second.sp, letterSpacing = pick.third.sp),
            textAlign = textAlign, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
        else FullText(shortest?.takeIf { it.isNotEmpty() } ?: short?.takeIf { it.isNotEmpty() } ?: text, color = color, fontSize = minSize, fontWeight = fontWeight, fontFamily = fontFamily,
            letterSpacing = minSpacing, lineHeight = androidx.compose.ui.unit.TextUnit(1.15f, androidx.compose.ui.unit.TextUnitType.Em),
            textAlign = textAlign, maxLines = 1, autoFit = false, reserve = false)
    }
}

/** 875: [bits] as two lines without a dot left hanging at the first one's end: the fullest first line [fits] takes. Pure. */
internal fun dottedBreak(bits: List<String>, fits: (String) -> Boolean): String {
    val all = bits.filter { it.isNotBlank() }
    val whole = all.joinToString(DOT_GAP)
    if (all.size < 2 || fits(whole)) return whole
    val n = (all.size - 1 downTo 1).firstOrNull { fits(all.take(it).joinToString(DOT_GAP)) } ?: return whole
    return all.take(n).joinToString(DOT_GAP) + "\n" + all.drop(n).joinToString(DOT_GAP)
}
private const val DOT_GAP = "  \u00B7  "

/** 875: a game's quiet facts ("Game Boy Advance · 1997 · Adventure") centred on up to two lines, broken by [dottedBreak]. */
@Composable
internal fun DottedLines(bits: List<String>, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer(cacheSize = 4)
    val style = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = fontSize)
    BoxWithConstraints(modifier) {
        val w = constraints.maxWidth
        val shown = remember(bits, style, w, androidx.compose.ui.platform.LocalDensity.current) { dottedBreak(bits) { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width <= w } }
        Text(shown, color = color, fontSize = fontSize, maxLines = 2, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/**
 * Permanent rule (CLAUDE.md #11, QA R18): a label shown whole, never cut with "…". It wraps onto up to [maxLines] lines,
 * shrinks to a size that stays readable ([fitMin], when [autoFit]), and if it still doesn't fit it slides along one line
 * (a slow marquee) so all of it can be read. Use it instead of `maxLines = n, overflow = TextOverflow.Ellipsis`. (qa-ok: TRUNCATE - doc comment naming what this replaces)
 */
/** 875: the content [pad] taller above and below than what it takes in the layout around it. */
private fun Modifier.tallerThanItsPlace(pad: androidx.compose.ui.unit.Dp): Modifier = layout { m, c ->
    val px = pad.roundToPx()
    val p = m.measure(c.copy(minHeight = c.minHeight + 2 * px, maxHeight = if (c.hasBoundedHeight) c.maxHeight + 2 * px else Constraints.Infinity))
    layout(p.width, (p.height - 2 * px).coerceAtLeast(0)) { p.place(0, -px) }
}

/** 948 (pure): how far a sliding line [width] px wide fades out at its end: [most] px, never more than an eighth of a short one. */
internal fun slideEndPx(width: Float, most: Float): Float = minOf(most, width / 8f).coerceAtLeast(0f)

/** 948: a line too long for its place runs out softly at its end - it stopped hard in the middle of a letter ("Quick on the d"). */
internal fun Modifier.slideEnd(): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val end = slideEndPx(size.width, 16.dp.toPx())
        if (end > 0f) drawRect(androidx.compose.ui.graphics.Brush.horizontalGradient(0f to Color.Black, 1f to Color.Transparent, startX = size.width - end, endX = size.width),
            androidx.compose.ui.geometry.Offset(size.width - end, 0f), androidx.compose.ui.geometry.Size(end, size.height), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
    }

/** 875: a resting slide: its line whole, seen as far as its place goes (a Text cut by its own overflow clips the tops as well). */
private fun Modifier.restingSlide(): Modifier = clipToBounds().layout { m, c ->
    val p = m.measure(c.copy(maxWidth = Constraints.Infinity))
    layout(c.constrainWidth(p.width), p.height) { p.place(0, 0) }
}

/**
 * 920, D970: Android's own sliding text writes down the width it is measured at and asks to be measured again when that changed: in a popup tried
 * narrow and then wide it changed twice in every pass, so the popup was laid out for ever. It only gets to know the width it is really placed at.
 */
@Composable
internal fun steadyRoom(): Modifier {
    val placed = androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(-1) }
    return Modifier.layout { m, c ->
        if (!c.hasBoundedWidth) { val p = m.measure(c); return@layout layout(p.width, p.height) { p.place(0, 0) } }
        val w = placed.intValue.takeIf { it >= 0 } ?: c.maxWidth
        val p = m.measure(c.copy(minWidth = if (c.hasFixedWidth) w else minOf(c.minWidth, w), maxWidth = w))
        layout(p.width.coerceIn(c.minWidth, c.maxWidth), p.height) { placed.intValue = c.maxWidth; p.place(0, 0) }
    }
}

@androidx.compose.foundation.ExperimentalFoundationApi
@Composable
private fun FullTextMarquee(
    text: String, color: Color, fontSize: TextUnit, modifier: Modifier, fontWeight: FontWeight?, fontFamily: androidx.compose.ui.text.font.FontFamily?,
    letterSpacing: TextUnit, lineHeight: TextUnit, textAlign: TextAlign?, style: TextStyle
) {
    // (875, Pocket ribbon: a slide clips to its own line, and letters taller than the line - a pixel font, a close line height - lost their
    // tops. It clips a little further out now; the line's height and place stay.)
    val pad = with(androidx.compose.ui.platform.LocalDensity.current) { if (fontSize.isSp) (fontSize * 0.4f).toDp() else 4.dp }
    Text(
        text, color = color, fontSize = fontSize, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        lineHeight = lineHeight, textAlign = textAlign, style = withInkEdge(style, color), maxLines = 1, softWrap = false, overflow = TextOverflow.Clip,
        // (RP Classic QA: a slide never stops, so a home screen with long names redrew forever. It rests with the home
        // screen — 30 s without input, HomeIdle.calm — and starts again with the first press.)
        // (Update 477: marked as sliding for the QA gate — QaClip.Slides — whether it moves now or rests.)
        modifier = modifier.tallerThanItsPlace(pad).slideEnd()
            .then(if (calmHere()) Modifier.restingSlide() else steadyRoom().basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1200, repeatDelayMillis = 1500, velocity = 28.dp))
            .padding(vertical = pad)
            .semantics { this[QaClip.Slides] = true }
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun FullText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    fontWeight: FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    style: TextStyle = androidx.compose.material3.LocalTextStyle.current,
    /** Shrink (to [fitMin]) before sliding; off where a size that changes while the screen moves would flicker. */
    autoFit: Boolean = true,
    /**
     * Update 460 (owner: "the cube layout jumps up and down depending on how big the text under the games is — never do
     * this"): the text always takes the height of [maxLines] lines at its full size, whether the name needs one line or
     * two, shrinks or slides — so whatever sits above or below it never moves with the name. Off only where the text is
     * centred over a picture by itself (a missing-cover placeholder), which nothing else is laid out around.
     */
    reserve: Boolean = true,
    /**
     * 774c (D405 - the global Pixel UI style: "Banjo-Kaz / ooie" on a no-art card): words stay whole. A hyphen is a place to
     * break ("Banjo- / Kazooie"), the size steps down until the longest word fits (never under [fitMin]), and a word that still
     * can't fit slides on one line instead of breaking inside itself. Off = as before.
     */
    wholeWords: Boolean = false,
    /**
     * 775a (owner 29 Nov, D405: "for exceptionally narrow cards use a polished, controlled scrolling-title treatment when
     * appropriate. Do not constantly animate titles or shrink them until they're unreadable"): where the text can't fit even at
     * [fitMin], it stays STILL instead of sliding - its lines laid out as wide as the longest word and drawn a little condensed
     * (never under [STILL_CONDENSE_MIN]: the letters stay readable), else on one line from its start with a soft fade at the end
     * (no "…"). For text whose whole wording is shown elsewhere the moment it matters (an unfocused card: the focused name line
     * and the game window show it whole). Off = slides as before.
     */
    still: Boolean = false,
    /** 810 (D445): the still form's narrowest condensing ([STILL_CONDENSE_MIN] by default; a tiny name plate goes further). */
    stillMin: Float = STILL_CONDENSE_MIN
) {
    // (Update 470, long-name run: the slide was decided once and kept — a window's first layout pass, narrower while it opens
    // beside an inspected piece, made a name overflow and it then slid for good on one line although its full width had room
    // for the wrapped lines (Pocket Quest, Cover details, Resume). The width it slid at is kept; a wider one tries again.)
    var slideAt by androidx.compose.runtime.remember(text, fontSize, maxLines) { androidx.compose.runtime.mutableIntStateOf(-1) }
    // (837, D635 - a freeze: in a full window a label was laid out narrow and wide in turns; it slid in the one, tried again in the other, and
    // each time asked for one more pass, for ever. [SlideRoom] ends that.)
    val room = androidx.compose.runtime.remember(text, fontSize, maxLines) { SlideRoom() } // (920, D970)
    val widthMod = Modifier.layout { m, c ->
        room.now = c.maxWidth
        if (slideAt >= 0 && room.freer(c.maxWidth, slideAt)) slideAt = -1
        val pl = m.measure(c)
        layout(pl.width, pl.height) { if (slideAt < 0 && room.slidesAt(c.maxWidth)) slideAt = c.maxWidth; pl.place(0, 0) }
    }
    val reserveMod = if (reserve) Modifier.heightIn(min = reservedLinesHeight(fontSize, lineHeight, fontWeight, fontFamily, letterSpacing, style, maxLines)) else Modifier
    // (835, D612 - File select: a name that stepped down to 13 sp kept the 19 sp lines of its full size, two lines standing apart. In em
    // the lines close up with the letters; at full size nothing changes.)
    val lines = if (lineHeight.isSp && fontSize.isSp && fontSize.value > 0f) (lineHeight.value / fontSize.value).em else lineHeight
    // (778: at the size the text had reached - the readable minimum where it shrinks first, its own size where it doesn't.)
    if (slideAt >= 0 && still) FullTextStill(if (wholeWords) wholeWordsShown(text) else text, longestWholeUnit(text), color,
        if (autoFit || wholeWords) fitMin(fontSize) else fontSize, maxLines,
        modifier.then(widthMod).then(reserveMod), fontWeight, fontFamily, letterSpacing, lines, textAlign, style, stillMin)
    else if (slideAt >= 0) FullTextMarquee(text, color, fontSize, modifier.then(widthMod).then(reserveMod), fontWeight, fontFamily, letterSpacing, lineHeight, textAlign, style)
    else Text(
        if (wholeWords) wholeWordsShown(text) else text, color = color, fontSize = fontSize, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        lineHeight = lines, textAlign = textAlign, style = withInkEdge(style, color), maxLines = maxLines, overflow = TextOverflow.Clip,
        autoSize = if (wholeWords) androidx.compose.runtime.remember(fontSize, text) { WholeWordsAutoSize(fontSize.value, fitMin(fontSize).value, longestWholeUnit(text)) }
            else if (autoFit && maxLines > 1) androidx.compose.runtime.remember(fontSize) { SoftWordsAutoSize(fontSize.value, fitMin(fontSize).value) }
            else if (autoFit) androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = fitMin(fontSize), maxFontSize = fontSize) else null,
        onTextLayout = {
            if (room.tooLong(it.hasVisualOverflow || (wholeWords && brokenWord(it)))) {
                slideAt = room.now.coerceAtLeast(0)
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "slide '${text.take(24)}' w=${room.now} lines=${it.lineCount}/$maxLines size=${it.size} ow=${it.didOverflowWidth} oh=${it.didOverflowHeight} c=${it.layoutInput.constraints}")
            }
        },
        modifier = modifier.then(widthMod).then(reserveMod)
    )
}

/**
 * 920, D970: whether a text slides is its room's doing, and Android tries a popup narrow first, then wide: a text too long for the narrow try only
 * began to slide and stopped again, for ever - the popup was laid out without a rest. After [TURNS] such turns only the room it is really
 * PLACED in counts, so it neither turns on nor slides where it fits.
 */
internal class SlideRoom {
    /** The width it is being measured at. */
    var now = 0
    /** How often it stopped sliding for a wider room. */
    private var turns = 0
    private var over = -1
    /** A layout at [now] is done: true when it starts sliding at once. */
    fun tooLong(overflows: Boolean): Boolean { over = if (overflows) now else -1; return overflows && turns < TURNS }
    /** Placed [width] wide: true when it has to slide there after all. */
    fun slidesAt(width: Int) = turns >= TURNS && over == width
    /** It slides since [at] wide and has [width] now: true when it tries to stand again (not for ever: a room shown narrow and wide by turns). */
    fun freer(width: Int, at: Int): Boolean = width > at && turns < LAST && true.also { turns++ }
    private companion object { const val TURNS = 3; const val LAST = 8 }
}

/** 775a: the narrowest a still text is drawn ([FullText] `still`): 78 % of its width - condensed, every letter still readable. */
internal const val STILL_CONDENSE_MIN = 0.78f

/**
 * 775a: how much a still text is condensed so its longest word ([wordW] px) fits a line of [room] px: 1 when it fits, the factor
 * down to [STILL_CONDENSE_MIN], or null when even that is too little (the text then stays on one line, faded at its end). Pure.
 */
internal fun stillCondense(room: Int, wordW: Int, min: Float = STILL_CONDENSE_MIN): Float? = when {
    room <= 0 || wordW <= room -> 1f
    room.toFloat() / wordW >= min -> room.toFloat() / wordW
    else -> null
}

/**
 * 812 (pure): the condensing a still text takes - [start] (what its longest word needs) when the whole text fits its lines there, else
 * the first step (4 % at a time) down to [min] at which it does; null when not even [min] holds it (one faded line).
 */
internal fun stillLinesK(start: Float, min: Float, fits: (Float) -> Boolean): Float? {
    var k = start
    while (true) {
        if (fits(k)) return k
        if (k <= min + 0.001f) return null
        k = maxOf(min, k - 0.04f)
    }
}

/** 775a: [FullText]'s still form - see its `still` parameter. [shown] the text as laid out, [longest] its longest unbreakable part. */
@Composable
private fun FullTextStill(
    shown: String, longest: String, color: Color, fontSize: TextUnit, maxLines: Int, modifier: Modifier, fontWeight: FontWeight?,
    fontFamily: androidx.compose.ui.text.font.FontFamily?, letterSpacing: TextUnit, lineHeight: TextUnit, textAlign: TextAlign?, style: TextStyle,
    stillMin: Float = STILL_CONDENSE_MIN
) {
    val st = style.merge(TextStyle(color = color, fontSize = fontSize, fontWeight = fontWeight, fontFamily = fontFamily,
        letterSpacing = letterSpacing, lineHeight = lineHeight, textAlign = textAlign ?: TextAlign.Unspecified))
    val measurer = rememberTextMeasurer(cacheSize = 4)
    BoxWithConstraints(modifier) {
        val w = constraints.maxWidth
        // The width the lines are laid out at (drawn condensed into [w]); 0 = no condensing keeps every word whole within
        // [maxLines] - one still line, faded at its end.
        val plan = remember(shown, longest, w, st, maxLines, stillMin, constraints.maxHeight) {
            if (w <= 0 || w == Constraints.Infinity) return@remember w.coerceAtLeast(0) to false
            val k0 = stillCondense(w, measurer.measure(longest, st, softWrap = false, maxLines = 1).size.width, stillMin) ?: return@remember 0 to false
            // (812, D445 - RP Classic Bar on 810: 'The Legend Of Zelda Ocarina Of Time' faded on one line (101 of 388 px) on a 50 dp tile:
            // the condensing was worked out for the longest word only, and a name whose WORDS fit but whose lines didn't took the one
            // faded line. The condensing now goes on, down to [stillMin], until the whole text fits its lines (stillLinesK).)
            val hMax = if (constraints.hasBoundedHeight) constraints.maxHeight else Constraints.Infinity
            fun whole(k: Float): Boolean {
                val r = measurer.measure(shown, st, overflow = TextOverflow.Clip, maxLines = maxLines, softWrap = maxLines > 1, constraints = Constraints(maxWidth = (w / k).toInt()))
                return !brokenWord(r) && !r.hasVisualOverflow && r.size.height <= hMax
            }
            // (778: lines left out are a cut by rule 11's gate (ShelfTextRoboTest) even with a fade - more lines than room: the one
            // still line instead, whose whole wording the focused name shows)
            val k = stillLinesK(k0, stillMin, ::whole) ?: return@remember 0 to false
            (w / k).toInt() to false
        }
        val inner = plan.first
        if (inner > 0) Text(shown, style = st, maxLines = maxLines, overflow = TextOverflow.Clip,
            modifier = Modifier.fillMaxWidth().then(if (inner > w) Modifier.condensedTo(inner) else Modifier))
        // (Full text reachable: the focused card's name line and the game window; marked for the QA gate like a slide. Laid out as
        // a slide's line is - its whole width, in a box that clips it - so the line itself is whole, only shown in part.)
        else androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().clipToBounds().endFade()) {
            Text(shown, style = st.copy(textAlign = TextAlign.Start), maxLines = 1, softWrap = false, overflow = TextOverflow.Clip,
                modifier = Modifier.wrapContentWidth(androidx.compose.ui.Alignment.Start, unbounded = true).semantics { this[QaClip.Slides] = true })
        }
    }
}

/** 775a: the last 18 % of the content fades out - a still line that runs on, never a hard cut, never "…". */
internal fun Modifier.endFade(): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(androidx.compose.ui.graphics.Brush.horizontalGradient(0.82f to Color.Black, 1f to Color.Transparent),
            blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
    }

/**
 * Update 460: the height [lines] lines of text take at [fontSize] (measured once per size and style, not per frame) — what
 * [FullText] keeps for a name however many lines it really needs, and what a plain `Text` under a game row can be given
 * (`Modifier.heightIn(min = reservedLinesHeight(…))`) for the same reason.
 */
@Composable
internal fun reservedLinesHeight(
    fontSize: TextUnit, lineHeight: TextUnit = TextUnit.Unspecified, fontWeight: FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null, letterSpacing: TextUnit = TextUnit.Unspecified,
    style: TextStyle = androidx.compose.material3.LocalTextStyle.current, lines: Int = 1,
    /** 830: a sign the line may hold that comes from another, taller font (the achievements' star). */
    sign: String = ""
): androidx.compose.ui.unit.Dp {
    val measurer = rememberTextMeasurer(cacheSize = 4)
    val density = androidx.compose.ui.platform.LocalDensity.current
    return remember(fontSize, lineHeight, fontWeight, fontFamily, letterSpacing, style, lines, density, sign) {
        // (908: kept for the whole app - every new card and panel measured the same two letters again, a tenth of a step in Case stacks.)
        val asked = listOf(fontSize, lineHeight, fontWeight, fontFamily, letterSpacing, style, lines, density.density, density.fontScale, sign)
        lineHeights.get(asked)?.let { return@remember it }
        val probe = List(lines.coerceAtLeast(1)) { "Ag$sign" }.joinToString("\n")
        val r = measurer.measure(
            probe, style.merge(TextStyle(fontSize = fontSize, lineHeight = lineHeight, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing)),
            maxLines = lines.coerceAtLeast(1), softWrap = false
        )
        with(density) { r.size.height.toDp() }.also { lineHeights.put(asked, it) }
    }
}
private val lineHeights = android.util.LruCache<List<Any?>, androidx.compose.ui.unit.Dp>(400)

/**
 * Update 363 (Cinema / Arctic hub, Thor): [FullText] whose size that fits is worked out in the same layout pass as the room it
 * gets — [FullText]'s own auto-size draws nothing for a few frames after each change while it fits itself, so a name in a
 * fixed slot popped in late. Same wrapping, same readable minimum ([fitMin]), same slide as the last resort.
 */
@Composable
internal fun StableFullText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    // (Update 478, D271: the window scenes' own type — a mono / pixel face, italic, an outline or glow — so their names could
    // move from a plain Text cut at maxLines to this one without changing how they look.)
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    textAlign: TextAlign? = null,
    style: TextStyle = androidx.compose.material3.LocalTextStyle.current,
    /** Update 478: keep the height of [maxLines] lines whatever the text needs (home rows); a window's own text: false. */
    reserve: Boolean = true,
    /** 682aq (D386): the fit worked out inside the text's own measure ([StableFitAutoSize]) - no subcomposition per text. The
     *  same steps and result; the reserved height keeps the old way (its height follows the lines the fit chose). */
    inMeasure: Boolean = !reserve
) {
    if (inMeasure) { StableFitText(text, color, fontSize, modifier, maxLines, fontWeight, lineHeight, letterSpacing, fontFamily, textAlign, style); return }
    // (821, D523: the text wraps its own width, so in a slot wider than it (Case stacks' panel, full width) a centred name stood at
    // the slot's start, off the clock under it - the slot places it the way it is aligned.)
    BoxWithConstraints(modifier, contentAlignment = fullTextPlace(textAlign)) {
        val measurer = rememberTextMeasurer(cacheSize = 8)
        val base = if (fontFamily != null) style.copy(fontFamily = fontFamily) else style
        val w = constraints.maxWidth
        val h = if (constraints.hasBoundedHeight) constraints.maxHeight else Constraints.Infinity
        val top = fontSize.value
        val bottom = fitMin(fontSize).value
        val ratio = if (lineHeight.isSp && top > 0f) lineHeight.value / top else 1.2f
        // (Update 470, long-name run: "From TV Animation One Piece Yume No Luffy Kaizokudan Tanjou!" still overflowed three lines at
        // the smallest readable size and slid sideways in Pocket Quest, Cover details, Resume and Bubbles although the room
        // under it was free. Where the height allows, one more line is used before the text slides.)
        val fit = remember(text, w, h, top, bottom, maxLines, fontWeight, base, ratio, letterSpacing) { vcTrace("VC:stableFit") {
            fun laid(s: Float, lines: Int) = measurer.measure(
                // (Update 470: the theme's own letter spacing when none is given — copy(letterSpacing = Unspecified) measured
                // the name without it, narrower than the Text draws it: "fits in 3 lines" here, 4 on screen, and it slid.)
                text, base.copy(fontSize = s.sp, lineHeight = (s * ratio).sp, fontWeight = fontWeight ?: base.fontWeight,
                    letterSpacing = if (letterSpacing.isSpecified) letterSpacing else base.letterSpacing),
                overflow = TextOverflow.Clip, maxLines = lines, constraints = Constraints(maxWidth = w, maxHeight = h)
            )
            fun over(s: Float, lines: Int) = laid(s, lines).hasVisualOverflow
            var s = top
            var fits = 0f // (893: as in [StableFitAutoSize]: whole words first)
            while (w > 0 && w != Constraints.Infinity) {
                val r = laid(s, maxLines)
                if (!r.hasVisualOverflow) {
                    if (r.lineCount < 2 || !brokenWord(r)) break
                    if (fits == 0f) fits = s
                }
                if (s <= bottom) { if (fits > 0f) s = fits; break }
                s = maxOf(bottom, s - 1f)
            }
            val lines = if (maxLines in 2..3 && w > 0 && w != Constraints.Infinity && over(s, maxLines) && !over(s, maxLines + 1)) maxLines + 1 else maxLines
            s to lines
        } }
        FullText(
            text, color = color, fontSize = fit.first.sp, maxLines = fit.second, fontWeight = fontWeight,
            lineHeight = (fit.first * ratio).sp, letterSpacing = letterSpacing, autoFit = false,
            fontFamily = fontFamily, textAlign = textAlign, style = style, reserve = reserve
        )
    }
}

/** 821 (D523): where a text narrower than its slot stands in it. */
internal fun fullTextPlace(align: TextAlign?): androidx.compose.ui.Alignment = when (align) {
    TextAlign.Center -> androidx.compose.ui.Alignment.TopCenter
    TextAlign.End, TextAlign.Right -> androidx.compose.ui.Alignment.TopEnd
    else -> androidx.compose.ui.Alignment.TopStart
}

/**
 * 682aq (D386, owner 22:43: "continue investigating StableFullText ... don't change text appearance just to improve measurements"):
 * [StableFullText]'s fit without its BoxWithConstraints - the size steps down 1 sp at a time from the full size to [fitMin] until
 * the text fits [maxLines] lines (one more line, for 2-3 lines, where the room allows and it still doesn't fit), measured by the
 * Text itself in its layout pass. Past the minimum it slides, at the minimum, as before.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun StableFitText(
    text: String, color: Color, fontSize: TextUnit, modifier: Modifier, maxLines: Int, fontWeight: FontWeight?, lineHeight: TextUnit,
    letterSpacing: TextUnit, fontFamily: androidx.compose.ui.text.font.FontFamily?, textAlign: TextAlign?, style: TextStyle,
    /** 899: what still needs more lines at the readable minimum takes them - it never slides ([WinRowText]). */
    wrapOn: Boolean = false
) {
    val top = fontSize.value
    val bottom = fitMin(fontSize).value
    val ratio = if (lineHeight.isSp && top > 0f) lineHeight.value / top else 1.2f
    val extra = maxLines in 2..3
    var slideAt by androidx.compose.runtime.remember(text, fontSize, maxLines) { androidx.compose.runtime.mutableIntStateOf(-1) }
    val room = androidx.compose.runtime.remember(text, fontSize, maxLines) { SlideRoom() } // (920, D970)
    val widthMod = Modifier.layout { m, c ->
        room.now = c.maxWidth
        if (slideAt >= 0 && room.freer(c.maxWidth, slideAt)) slideAt = -1
        val pl = m.measure(c)
        layout(pl.width, pl.height) { if (slideAt < 0 && room.slidesAt(c.maxWidth)) slideAt = c.maxWidth; pl.place(0, 0) }
    }
    if (slideAt >= 0) FullTextMarquee(text, color, bottom.sp, modifier.then(widthMod), fontWeight, fontFamily, letterSpacing, (bottom * ratio).sp, textAlign, style)
    else Text(
        text, color = color, fontSize = fontSize, fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
        lineHeight = ratio.em, textAlign = textAlign, style = withInkEdge(style, color), maxLines = if (wrapOn) Int.MAX_VALUE else if (extra) maxLines + 1 else maxLines, overflow = TextOverflow.Clip,
        autoSize = StableFitAutoSize(top, bottom, maxLines),
        onTextLayout = { if (room.tooLong(it.hasVisualOverflow)) slideAt = room.now.coerceAtLeast(0) },
        modifier = modifier.then(widthMod)
    )
}

/** 682aq: [StableFullText]'s steps as a [androidx.compose.foundation.text.TextAutoSize]: the largest size, 1 sp apart from [max]
 *  down to [min], whose text has no overflow in [lines] lines. The text's own maxLines may allow one line more (used only at
 *  [min]). The last layout is always the size returned (the scope keeps the last one it made). */
internal data class StableFitAutoSize(val max: Float, val min: Float, val lines: Int) : androidx.compose.foundation.text.TextAutoSize {
    override fun androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints, text: androidx.compose.ui.text.AnnotatedString
    ): TextUnit {
        val w = constraints.maxWidth
        var s = max
        if (w > 0 && w != Constraints.Infinity) {
            var fits = 0f // (893: the largest size that fits but breaks a word: used only when no size keeps the words whole)
            while (true) {
                val r = performLayout(constraints, text, s.sp)
                if (!r.hasVisualOverflow && r.lineCount <= lines) {
                    if (r.lineCount < 2 || !brokenWord(r)) break
                    if (fits == 0f) fits = s
                }
                if (s <= min) { if (fits > 0f) s = fits; break }
                s = maxOf(min, s - 1f)
            }
        }
        performLayout(constraints, text, s.sp)
        return s.sp
    }
}

/**
 * Update 478 (D271): a window's name or line — [StableFullText] without the reserved height, so a short name takes one line
 * and the window's other parts keep their room (the Blades guide's Back was pushed under its edge by a reserved 2nd line).
 */
@Composable
internal fun WinFullText(
    text: String, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier, maxLines: Int = 1, fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified, letterSpacing: TextUnit = TextUnit.Unspecified,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null, textAlign: TextAlign? = null,
    style: TextStyle = androidx.compose.material3.LocalTextStyle.current
) = StableFullText(text, color, fontSize, modifier, maxLines, fontWeight, lineHeight, letterSpacing, fontFamily, textAlign, style, reserve = false)

/**
 * 899: a list row's description - [WinFullText]'s fit into [maxLines] lines, and as many lines as it needs when even the readable
 * minimum has no room. A long one slid instead: every such row moved at once, and it was drawn whole first and a sliding line a frame
 * later, so a row coming into view changed its height and pushed the list (AchWalk839RoboTest, Camera: 91 px, then 61).
 */
@Composable
internal fun WinRowText(
    text: String, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier, maxLines: Int = 2, fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified, letterSpacing: TextUnit = TextUnit.Unspecified,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null, textAlign: TextAlign? = null,
    style: TextStyle = androidx.compose.material3.LocalTextStyle.current,
    /** A wide pixel face ([rowsLow]). */
    wide: Boolean = false
) {
    val low = LocalNativeRows.current?.let { rowsLow(it.room, fontSize.value, wide, it.width) } == true // (a list with room for hardly one row: one line, sliding, as it was)
    StableFitText(text, color, fontSize, modifier, if (low) 1 else maxLines, fontWeight, lineHeight, letterSpacing, fontFamily, textAlign, style, wrapOn = !low)
}

/**
 * Update 471 (owner review, Box Details page: "(Parmentat / ion)"): a wrapping text whose size steps down until its longest
 * word fits a line — so normal words are never split across lines — down to the readable minimum ([fitMin]); only a word
 * longer than a line at that size still breaks. Wraps freely otherwise (no line limit, nothing hidden).
 */
@Composable
internal fun WholeWordsText(
    text: String, color: Color, fontSize: TextUnit, modifier: Modifier = Modifier, fontWeight: FontWeight? = null,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null, lineHeight: TextUnit = TextUnit.Unspecified,
    /** Batch 523: the lines' alignment (a centred plate); default as before. */
    textAlign: TextAlign? = null
) {
    // (682al, D386 - owner 23 Nov 18:23 "the launcher must feel smooth": a native page change spent 50-140 ms composing and
    // laying out its new page on the KONKR, most of it these texts - each one a BoxWithConstraints (a composition of its own at
    // layout time) plus its own text measurer. The same step-down now runs inside the text's own layout ([WholeWordsAutoSize]):
    // same sizes, same whole words, no subcomposition.)
    val ratio = if (lineHeight.isSpecified && lineHeight.isSp && fontSize.value > 0f) lineHeight.value / fontSize.value else 1.25f
    val longest = remember(text) { text.split(' ', '\n').maxByOrNull { it.length } ?: "" }
    val auto = remember(fontSize, longest) { WholeWordsAutoSize(fontSize.value, fitMin(fontSize).value, longest) }
    // (682ag: an aligned text takes the line's width - laid out at its content's width a centred line measured past its own
    // right edge, a false "cut" in the text checks.)
    Text(text, color = color, fontSize = fontSize, lineHeight = ratio.em, fontWeight = fontWeight, fontFamily = fontFamily, textAlign = textAlign,
        autoSize = auto, modifier = if (textAlign != null) modifier.fillMaxWidth() else modifier)
}

/**
 * 682al: [WholeWordsText]'s size - from [max] down 1 sp at a time while the longest word is wider than the line, never under [min]
 * (its readable minimum). Runs in the text's own layout pass. The last layout it asks for is always the whole text at the chosen
 * size: Compose keeps the search's last layout when its size matches, and that must be the text, never the lone word.
 */
internal data class WholeWordsAutoSize(val max: Float, val min: Float, val longest: String) : androidx.compose.foundation.text.TextAutoSize {
    override fun androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints, text: androidx.compose.ui.text.AnnotatedString
    ): TextUnit {
        val w = constraints.maxWidth
        var s = max
        if (w > 0 && w != Constraints.Infinity && longest.isNotEmpty()) {
            val word = androidx.compose.ui.text.AnnotatedString(longest)
            s = largestThatFits(max, min, 1f) { performLayout(Constraints(), word, it.sp).size.width <= w }
        }
        performLayout(constraints, text, s.sp)
        return s.sp
    }
}

/**
 * 837 (D637, Collector's Drawers on a 640 x 480 screen: 'PlayStati / on', 'PlayStatio / n Portable'): [FullText]'s own step-down for text
 * of several lines. The largest size at which the whole text fits and no word is split; where no readable size keeps every word whole,
 * the largest that fits, as before - so nothing slides that didn't.
 */
internal data class SoftWordsAutoSize(val max: Float, val min: Float) : androidx.compose.foundation.text.TextAutoSize {
    override fun androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints, text: androidx.compose.ui.text.AnnotatedString
    ): TextUnit {
        var fits = 0f
        var s = largestThatFits(max, min, 0.5f) { !performLayout(constraints, text, it.sp).hasVisualOverflow }
        while (true) {
            val r = performLayout(constraints, text, s.sp)
            if (!r.hasVisualOverflow) {
                if (!brokenWord(r)) return s.sp
                if (fits == 0f) fits = s
            }
            if (s <= min) break
            s = maxOf(min, s - 0.5f)
        }
        val pick = if (fits > 0f) fits else min
        performLayout(constraints, text, pick.sp)
        return pick.sp
    }
}

/**
 * 797 (D436, Hero x1.3: 'Pokemo / n Silver', 'EarthBound' broken beside the cover wheel): the size steps down until the longest word
 * fits a line AND the whole text fits the lines it may use - words stay whole; at [min] whatever is left is the caller's (an
 * unfocused name's ellipsis there - the focused one slides whole).
 */
internal data class WholeWordsFitAutoSize(val max: Float, val min: Float, val words: List<String>) : androidx.compose.foundation.text.TextAutoSize {
    override fun androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints, text: androidx.compose.ui.text.AnnotatedString
    ): TextUnit {
        val w = constraints.maxWidth
        var s = max
        if (w > 0 && w != Constraints.Infinity) {
            // (800, D436: every word measured - the most letters is not always the widest, 'Metroid' vs 'Fusion')
            fun widest(sz: Float) = words.maxOfOrNull { performLayout(Constraints(), androidx.compose.ui.text.AnnotatedString(it), sz.sp).size.width } ?: 0
            s = largestThatFits(max, min, 0.5f) { widest(it) <= w && !performLayout(constraints, text, it.sp).hasVisualOverflow }
        }
        performLayout(constraints, text, s.sp)
        return s.sp
    }
}

/**
 * 909: the largest of [max], [max] - [step], ... [min] that [fits] ([min] when none does), found by halving. A name that had to shrink was laid
 * out once for every half step - up to 24 times, and again on every frame of a card that grows - now five or so for the same size. Pure.
 */
internal inline fun largestThatFits(max: Float, min: Float, step: Float, fits: (Float) -> Boolean): Float {
    if (max <= min || fits(max)) return max
    var no = 0; var yes = kotlin.math.ceil((max - min) / step).toInt()
    while (yes - no > 1) { val mid = (no + yes) / 2; if (fits(maxOf(min, max - mid * step))) yes = mid else no = mid }
    return maxOf(min, max - yes * step)
}

/** 800 (D436): the words a name breaks between (spaces, line breaks; a hyphen stays with its word - the line may break after it). Pure. */
internal fun nameWords(text: String): List<String> = text.split(' ', '\n').filter { it.isNotEmpty() }

/**
 * 800 (D436, Hero x1.3: the side names beside the wheel are 10 sp, and fitMin(10 sp) is 10 sp - the whole-words fitter could not
 * step down at all, 'Pokemo / n' and 'EarthBound' broke): a small name may go to 80 % of its size (8 sp for 10 sp - still 10.4 sp at
 * x1.3), never under 7 sp; a large one keeps [fitMin]. Pure.
 */
internal fun wholeWordsMin(size: TextUnit): TextUnit =
    if (size.isSp) minOf(fitMin(size).value, maxOf(size.value * 0.8f, 7f)).sp else fitMin(size)

/**
 * 677h (owner, RP Classic: Storage Boxes "6 / 1 0", "Neve / r play / ed"): a line break inside a word (677l: detection only on
 * the v0.6.73 line - QaClip "brokenWord"; the fitters keeping words whole moved to v0.6.74, branch claude/whole-words-v0674) - the two characters
 * either side of a line end are letters or digits of a script that separates its words with spaces. Chinese, Japanese,
 * Korean, Thai and their neighbours break between characters by design and never count.
 */
internal fun brokenWord(r: androidx.compose.ui.text.TextLayoutResult): Boolean =
    brokenWordAt(r.layoutInput.text.text, IntArray((r.lineCount - 1).coerceAtLeast(0)) { r.getLineEnd(it) })

/** 677h: [brokenWord] on the text and the offsets its lines end at (all lines but the last). */
internal fun brokenWordAt(t: String, lineEnds: IntArray): Boolean =
    // (835, D614: "Castlevania / : Symphony" on a small tile - a word's own ':' or ',' alone on the next line is a broken word too)
    lineEnds.any { e -> e in 1 until t.length && wordChar(t[e - 1]) && (wordChar(t[e]) || t[e] in ":;,.!?)") }

private fun wordChar(c: Char): Boolean {
    if (!c.isLetterOrDigit()) return false
    return when (Character.UnicodeScript.of(c.code)) {
        Character.UnicodeScript.HAN, Character.UnicodeScript.HIRAGANA, Character.UnicodeScript.KATAKANA,
        Character.UnicodeScript.HANGUL, Character.UnicodeScript.THAI, Character.UnicodeScript.LAO,
        Character.UnicodeScript.KHMER, Character.UnicodeScript.MYANMAR, Character.UnicodeScript.TIBETAN -> false
        else -> true
    }
}

/** 682as: [FitText]'s choice - size, lines, slide, whether it fits as it is, and else the width it is laid out at (drawn condensed). */
private data class FitPick(val first: Float, val second: Int, val third: Boolean, val fourth: Boolean, val wordW: Int)

/** 682as: lay the content out [wide] px wide (its longest word's width) and draw it squeezed into the width it was given -
 *  horizontally only, never below half; centred in that width. */
internal fun Modifier.condensedTo(wide: Int): Modifier = layout { m, c ->
    val room = c.maxWidth
    val k = (room.toFloat() / wide).coerceIn(0.5f, 1f)
    val inner = (room / k).toInt()
    val p = m.measure(c.copy(minWidth = minOf(c.minWidth, inner), maxWidth = inner))
    val drawn = (p.width * k).toInt()
    layout(room, p.height) {
        p.placeWithLayer((room - drawn) / 2, 0) {
            scaleX = k
            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f)
        }
    }
}

/** 682au: QA-only same-build A/B for [FitText]'s size search (`--es voltcap_test_fitsearch legacy|new`, isolated QA app, session). */
internal object FitSearch { val legacy = androidx.compose.runtime.mutableStateOf(false) }

/** 682au: [FitText]'s size - the first of the ~6 % steps down from [top] to [bottom] that [fits], else [bottom]. [legacy]: tried one
 *  by one (the old walk); else galloping then halves (the same steps, the same answer where a smaller size never fits worse). Pure. */
internal fun fitStepSize(top: Float, bottom: Float, legacy: Boolean, fits: (Float) -> Boolean): Float {
    if (legacy) { var s = top; while (s > bottom && !fits(s)) s = maxOf(bottom, s * 0.94f - 0.1f); return s }
    if (top <= bottom || fits(top)) return top
    val steps = ArrayList<Float>(24).apply { var t = top; while (t > bottom) { t = maxOf(bottom, t * 0.94f - 0.1f); add(t) } }
    // (galloping: steps 1, 2, 4, 8 ... down until one fits, then halves between - a fit just under the top costs what the walk
    // did, one near the bottom ~log2 of the walk)
    val last = steps.size - 1
    var prev = -1; var probe = 0; var stride = 1
    while (true) {
        if (fits(steps[probe])) break
        prev = probe
        if (probe == last) return steps[last]
        probe = minOf(last, probe + stride); stride *= 2
    }
    var lo = prev + 1; var hi = probe
    while (lo < hi) { val mid = (lo + hi) / 2; if (fits(steps[mid])) hi = mid else lo = mid + 1 }
    return steps[lo]
}

/** 774c: [FullText] wholeWords - a break place after each hyphen (a zero-width space), nothing else changed. Pure. */
internal fun wholeWordsShown(text: String): String = if ('-' in text) text.replace("-", "-\u200B") else text

/** 774c: the longest piece [FullText] wholeWords must keep on one line - words, and the parts of a hyphenated word ("Banjo-"). Pure. */
internal fun longestWholeUnit(text: String): String =
    wholeWordsShown(text).split(' ', '\n', '\u200B').maxByOrNull { it.length } ?: ""
