package com.shelf.launcher.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.contrastRatio

/**
 * 901: Easy to see - one switch (Features.easyToSee, off by default) for bright sun, small screens and tired eyes. It lies over your settings
 * and changes none of them: a thick two-tone frame round whatever you are on, plain black-or-white writing, bigger and a step heavier letters,
 * solid panels, a darker shade under names. Off, everything is as you had it.
 */
internal object EasySee {
    val on: Boolean get() = Features.easyToSee.state.value

    /** The D-pad is on the games, not on a menu, a header or a shortcut: one frame at a time says where you are. */
    val onGames: Boolean get() = StyleNav.zone == StyleNav.Zone.GAMES && HomeReach.zone == null

    /** The smallest text size while it is on (percent; your own if that is bigger). */
    const val TEXT = 115

    /** Your own text size ([own], percent), at least Large - counting what Android's own text size ([system]) already adds. */
    fun textScale(own: Int, system: Float): Int = maxOf(own, (TEXT / system.coerceAtLeast(1f)).toInt())
    val FRAME = 3.5.dp

    /** Main writing on [background]. Pure. */
    fun text(background: Color): Color = Color.Black.let { if (contrastRatio(it, background) > contrastRatio(Color.White, background)) it else Color.White }

    /** The quieter writing: the main one a little nearer to the background, at 7:1 on it and on a [panel], or as strong as the main one. Pure. */
    fun muted(background: Color, panel: Color = background): Color {
        val t = text(background)
        for (k in listOf(0.22f, 0.16f, 0.1f, 0.05f)) lerpColor(t, background.copy(alpha = 1f), k).let { if (contrastRatio(it, background) >= 7f && contrastRatio(it, panel) >= 7f) return it }
        return t
    }
}

/** The frame: a white line between two dark ones, seen on any picture; inside the bounds, so nothing cuts it off. */
internal fun DrawScope.easyFrame(corner: Dp) {
    val w = EasySee.FRAME.toPx(); val edge = 1.5.dp.toPx(); val all = w + edge * 2
    if (size.minDimension < all * 3) return
    val r = corner.toPx().coerceAtMost(size.minDimension / 2)
    fun ring(inset: Float, width: Float, color: Color) = drawRoundRect(
        color, Offset(inset + width / 2, inset + width / 2), Size(size.width - 2 * inset - width, size.height - 2 * inset - width),
        CornerRadius((r - inset - width / 2).coerceAtLeast(0f)), Stroke(width)
    )
    ring(0f, all, Color.Black.copy(alpha = 0.85f)); ring(edge, w, Color.White)
}

/** On what you are on, over its picture. Nothing while Easy to see is off. */
internal fun Modifier.easyFrame(on: Boolean, corner: Dp = EASY_CORNER): Modifier = if (!on || !EasySee.on) this else drawWithContent { drawContent(); if (EasySee.onGames) easyFrame(corner) }

internal val EASY_CORNER = 8.dp
/** For round pieces (bubbles, discs). */
internal val EASY_ROUND = 999.dp

/** The same for a control in its own shape, in the window's writing and background colours. */
internal fun DrawScope.easyRing(shape: androidx.compose.ui.graphics.Shape, outer: Color, inner: Color) {
    val w = EasySee.FRAME.toPx(); val line = 1.5.dp.toPx()
    if (size.minDimension <= (w + line) * 2) return
    fun ring(at: Float, width: Float, color: Color) = inset(at + width / 2) { drawOutline(shape.createOutline(size, layoutDirection, this), color, style = Stroke(width)) }
    ring(w, line, inner); ring(0f, w, outer)
}
