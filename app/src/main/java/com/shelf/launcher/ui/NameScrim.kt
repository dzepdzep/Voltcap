package com.shelf.launcher.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * 771a (P12 contrast part 3): the shade under a white game / category name written over cover art.
 * The old shade was one gradient from transparent at the label box's top to ~0.6-0.85 black at its bottom, so the first line
 * of a name sat on ~10-30 % black: white on a white or pale cover read 1.2-2.5:1. Now the shade fades in ABOVE the text (the
 * box grows upward by [fade]; the text stays exactly where it was, the box is bottom-aligned) and never drops under
 * [NAME_SCRIM_FLOOR] behind the text - white then reads >= 4.5:1 on any art, even pure white. The bottom keeps each
 * layout's own darkness ([end]), so the look stays the same soft gradient.
 */

/** Black alpha behind the name's text, at the least: white over 0.6 black on pure white art is ~5.7:1. */
internal const val NAME_SCRIM_FLOOR = 0.6f

/** The shade's colour stops for a box [heightPx] tall that fades in over its top [fadePx] and ends at [end] black. */
internal fun nameScrimStops(heightPx: Float, fadePx: Float, end: Float): Array<Pair<Float, Color>> {
    val e = end.coerceAtLeast(NAME_SCRIM_FLOOR)
    if (heightPx <= 0f) return arrayOf(0f to Color.Black.copy(alpha = e), 1f to Color.Black.copy(alpha = e))
    val f = (fadePx / heightPx).coerceIn(0f, 1f)
    return arrayOf(0f to Color.Transparent, f to Color.Black.copy(alpha = NAME_SCRIM_FLOOR), 1f to Color.Black.copy(alpha = e))
}

/** The shade's black alpha at [y] px from the top of a box [heightPx] tall (what [nameScrimStops] draws; for tests). */
internal fun nameScrimAlphaAt(y: Float, heightPx: Float, fadePx: Float, end: Float): Float {
    val s = nameScrimStops(heightPx, fadePx, end)
    val t = if (heightPx <= 0f) 1f else (y / heightPx).coerceIn(0f, 1f)
    for (k in 1 until s.size) {
        val (p0, c0) = s[k - 1]; val (p1, c1) = s[k]
        if (t <= p1) { val u = if (p1 > p0) (t - p0) / (p1 - p0) else 1f; return c0.alpha + (c1.alpha - c0.alpha) * u }
    }
    return s.last().second.alpha
}

/**
 * The name shade: draws behind the whole box, then pads its top by [fade] so the text below starts on the full floor.
 * Put it where the old `.background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = end))))` was
 * (after any clip, before the text padding).
 */
internal fun Modifier.nameScrim(end: Float = 0.7f, fade: Dp = 12.dp): Modifier =
    this.drawBehind {
        drawRect(Brush.verticalGradient(*nameScrimStops(size.height, fade.toPx(), end)))
    }.padding(top = fade)
