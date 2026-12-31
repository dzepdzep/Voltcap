package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.shelf.launcher.data.PlaySuggest
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * 910: Volt, drawn in code (an original little battery with a face, nobody's character): the charge in the body is the handheld's own
 * ([charge] 0..1, null = full), its light is the theme's colour. Holds still; it only looks different when the battery does.
 */
@Composable
internal fun VoltBuddy(charge: Float?, modifier: Modifier = Modifier, light: Color = ShelfTheme.accent) {
    val low = charge != null && charge < 0.2f
    val fill = if (low) Color(0xFFFF6B5E) else light
    Canvas(modifier) {
        val w = size.width; val h = size.height; val u = minOf(w, h * 0.78f) / 100f
        val x0 = w / 2 - 34 * u; val y0 = h - 104 * u
        val body = Size(68 * u, 82 * u)
        // The soft shade it stands on.
        drawOval(Color.Black.copy(alpha = 0.22f), Offset(w / 2 - 30 * u, h - 11 * u), Size(60 * u, 9 * u))
        // Feet, arms, cap.
        val dark = Color(0xFF1B2130)
        listOf(-15f, 15f).forEach { drawRoundRect(dark, Offset(w / 2 + (it - 7) * u, h - 18 * u), Size(14 * u, 11 * u), CornerRadius(5 * u)) }
        drawLine(dark, Offset(x0 + 2 * u, y0 + 50 * u), Offset(x0 - 9 * u, y0 + 60 * u), 7 * u, StrokeCap.Round)
        drawLine(dark, Offset(x0 + 66 * u, y0 + 50 * u), Offset(x0 + 77 * u, y0 + (if (low) 60 else 38) * u), 7 * u, StrokeCap.Round)
        drawRoundRect(Color(0xFFB9C2D0), Offset(w / 2 - 13 * u, y0 - 3 * u), Size(26 * u, 14 * u), CornerRadius(5 * u))
        // The shell, and the charge in it.
        drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF39435A), Color(0xFF232A3B)), y0, y0 + body.height), Offset(x0, y0 + 6 * u), body, CornerRadius(20 * u))
        val inner = Size(56 * u, 26 * u)
        val at = Offset(x0 + 6 * u, y0 + 55 * u)
        drawRoundRect(Color(0xFF11151F), at, inner, CornerRadius(10 * u))
        val c = (charge ?: 1f).coerceIn(0.08f, 1f)
        drawRoundRect(Brush.horizontalGradient(listOf(fill, lerpColor(fill, Color.White, 0.35f)), at.x, at.x + inner.width), Offset(at.x + 2.5f * u, at.y + 2.5f * u), Size((inner.width - 5 * u) * c, inner.height - 5 * u), CornerRadius(8 * u))
        val bolt = Path().apply {
            val bx = at.x + inner.width / 2; val by = at.y + 3.5f * u
            moveTo(bx + 3 * u, by); lineTo(bx - 7 * u, by + 11 * u); lineTo(bx - 0.5f * u, by + 11 * u)
            lineTo(bx - 3 * u, by + 19 * u); lineTo(bx + 7 * u, by + 8 * u); lineTo(bx + 0.5f * u, by + 8 * u); close()
        }
        drawPath(bolt, Color.White); drawPath(bolt, Color(0xFF11151F), style = Stroke(1.4f * u))
        // The face: a dark glass with two lit eyes and a mouth.
        drawRoundRect(Color(0xFF0D1119), Offset(x0 + 6 * u, y0 + 15 * u), Size(56 * u, 35 * u), CornerRadius(14 * u))
        listOf(-12f, 12f).forEach { drawRoundRect(fill, Offset(w / 2 + (it - 4) * u, y0 + 22 * u), Size(8 * u, (if (low) 7 else 12) * u), CornerRadius(4 * u)) }
        drawArc(fill, if (low) 200f else 20f, 140f, false, Offset(w / 2 - 7 * u, y0 + (if (low) 40 else 32) * u), Size(14 * u, 10 * u), style = Stroke(2.6f * u, cap = StrokeCap.Round))
        // The light on its shell.
        drawRoundRect(Color.White.copy(alpha = 0.14f), Offset(x0 + 5 * u, y0 + 9 * u), Size(58 * u, 3 * u), CornerRadius(2 * u))
    }
}

/** 910: what Volt says over the picks: plain facts in a friendly voice, the same for the same question. */
internal object VoltSays {
    fun line(ask: PlaySuggest.Ask, picks: Int, measured: Boolean, hour: Int): String = when {
        picks == 0 -> when (ask.mode) {
            PlaySuggest.Mode.CONTINUE -> "Nothing on the go here. How about something new?"
            PlaySuggest.Mode.ACHIEVEMENTS -> "No game here has its achievements half done."
            PlaySuggest.Mode.BACKLOG -> "You've started everything here. Nice!"
            PlaySuggest.Mode.REDISCOVER -> "Nothing here has been left alone for long."
            PlaySuggest.Mode.TRAVEL -> "Nothing here is ready to go without internet."
            else -> "I have nothing for you here."
        }
        ask.battery != null && ask.battery < 15 -> "I'm running low. Plug me in, or pick something short."
        ask.mode == PlaySuggest.Mode.BATTERY && !measured -> "I haven't measured these yet. Play unplugged for a while and I'll know."
        ask.mode == PlaySuggest.Mode.CONTINUE -> "Welcome back. Here's where you left off."
        ask.mode == PlaySuggest.Mode.ACHIEVEMENTS -> "So close! These need the fewest more."
        ask.mode == PlaySuggest.Mode.BACKLOG -> "Let's make that pile smaller."
        ask.mode == PlaySuggest.Mode.REDISCOVER -> "Remember these?"
        ask.mode == PlaySuggest.Mode.BATTERY -> "These go easy on the battery."
        ask.mode == PlaySuggest.Mode.TRAVEL -> "Packing your bag? Here is how ready these are."
        ask.minutes in 1..30 -> "A quick one, then."
        hour in 5..10 -> "Good morning. How about one of these?"
        hour >= 22 || hour < 5 -> "Still up? Me too. How about one of these?"
        else -> "How about one of these?"
    }
}
