package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features

/*
 * 937: Circuit board's game window stands on Circuit board's own board (CircuitBackdrop), as its home does: the game is the big chip on the
 * glowing power line - its cover in the package, its legs at the sides - and its datasheet hangs on the chip's traces. The charge bar is the
 * home's own readout. (Was a small sheet of print in the middle of a green veil, whatever the board's colour, with no picture at all.)
 */

/** Where the chip stands: its room in dp beside the sheet, or none (a narrow window, large text on a small one). Pure. */
internal class ChipRoom(val total: Float, val chipW: Float, val chipH: Float) { val beside: Boolean get() = chipW > 0f }

/** The traces' room between the chip and its sheet. */
internal const val CHIP_GAP = 40f

/** [shape]: the cover's w / h where it is known - a tall cover makes a narrow chip, the whole closer together in the middle. */
internal fun chipRoom(w: Float, h: Float, font: Float, shape: Float? = null): ChipRoom {
    val total = minOf(w, 920f)
    // (The sheet's keys and facts need their width: 340 dp at the normal text size, more at a larger one.)
    val chipW = minOf(total * 0.31f, h * 0.74f, 300f)
    val sheet = total - chipW - CHIP_GAP
    return if (w < h * 1.1f || chipW < 96f || sheet < 340f * font.coerceAtLeast(1f)) ChipRoom(minOf(w, 620f), 0f, 0f) else {
        val chipH = minOf(h * 0.74f, 300f)
        // (the package and its legs are 16 dp round the cover each way, the room's own edges 16 and 12)
        val own = coverRoom(shape, chipH - 28f, chipW - 32f) + 32f
        ChipRoom(total - (chipW - own), own, chipH)
    }
}

/** The board behind the window, over the whole screen, lit where the chip stands. */
@Composable
internal fun CircuitWinRoom(shown: () -> Float) {
    val (_, trace, _) = circuitSheetColors()
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = shown().coerceIn(0f, 1f) }) {
        CircuitBackdrop(Modifier.fillMaxSize())
        Spacer(Modifier.fillMaxSize().drawBehind {
            if (size.width > size.height * 1.1f)
                drawRect(Brush.radialGradient(listOf(trace.copy(alpha = 0.16f), Color.Transparent), Offset(size.width * 0.24f, size.height * 0.5f), size.minDimension * 0.75f))
        })
    }
}

/** The power line from the screen's edge through the chip, and the chip's traces to its sheet. [chipW] and [gap] in px. */
private fun DrawScope.chipTraces(trace: Color, chipW: Float, gap: Float, on: Float, flow: Float?) {
    val y = size.height / 2f
    val from = -size.width; val to = chipW + gap
    val end = from + (to - from) * on
    drawLine(trace.copy(alpha = 0.16f), Offset(from, y), Offset(end, y), 12.dp.toPx(), StrokeCap.Round)
    drawLine(trace.copy(alpha = 0.8f), Offset(from, y), Offset(end, y), 3.dp.toPx(), StrokeCap.Round)
    if (flow != null && on >= 1f) drawLine(Color.White.copy(alpha = 0.55f), Offset(from, y), Offset(to, y), 1.5.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 19.dp.toPx()), -flow * 24.dp.toPx()))
    val side = ((on - 0.5f) * 2f).coerceIn(0f, 1f)
    if (side <= 0f) return
    val thin = 1.5.dp.toPx(); val pad = Stroke(thin)
    val ink = trace.copy(alpha = 0.5f * side)
    for (n in 1..3) for (s in intArrayOf(-1, 1)) {
        val a = y + s * n * 26.dp.toPx(); val b = y + s * n * 15.dp.toPx()
        val x1 = chipW + gap * 0.28f; val x2 = x1 + kotlin.math.abs(a - b).coerceAtMost(gap * 0.5f)
        drawLine(ink, Offset(chipW, a), Offset(x1, a), thin); drawLine(ink, Offset(x1, a), Offset(x2, b), thin); drawLine(ink, Offset(x2, b), Offset(to - 7.dp.toPx(), b), thin)
        drawCircle(ink, 2.5.dp.toPx(), Offset(to - 5.dp.toPx(), b), style = pad)
    }
}

/** The row the chip and its sheet stand in: the board's lines run behind both. */
@Composable
internal fun Modifier.chipWires(room: ChipRoom, trace: Color, reveal: () -> Float): Modifier {
    val moving = room.beside && !LocalLiteEffects.current && rememberAnimationsEnabled() && !calmHere() && Features.circuitCurrent.state.value
    val clock = MediaClock.rememberFrameTime(running = moving)
    return if (!room.beside) this else drawBehind {
        chipTraces(trace, room.chipW.dp.toPx(), CHIP_GAP.dp.toPx(), sceneEase(reveal()), if (moving) ((clock.longValue / 1_000_000L) % 1200L) / 1200f else null)
    }
}

/** The game as the board's big chip: a black package with its legs, the cover printed on it, its light round it. */
@Composable
internal fun ChipPackage(ctx: WinSceneCtx, room: ChipRoom, trace: Color) {
    Box(Modifier.size(room.chipW.dp, room.chipH.dp).padding(vertical = 6.dp, horizontal = 8.dp).winCoverShape(ctx, up = 0.5f, across = 1f)
        .graphicsLayer { alpha = (ctx.reveal() * 2f).coerceIn(0f, 1f) }
        .drawBehind {
            // the light, the legs, the package
            for (i in 3 downTo 1) { val o = i * 4.dp.toPx(); drawRoundRect(trace.copy(alpha = 0.07f), Offset(-o, -o), Size(size.width + 2 * o, size.height + 2 * o), CornerRadius(8.dp.toPx() + o)) }
            val lw = 7.dp.toPx(); val lh = 4.dp.toPx(); val legs = (size.height / 22.dp.toPx()).toInt().coerceIn(3, 12)
            for (n in 0 until legs) {
                val y = size.height * (n + 1) / (legs + 1f) - lh / 2
                for (x in floatArrayOf(-lw, size.width)) {
                    drawRect(Color(0xFFB8BEC6), Offset(x, y), Size(lw, lh))
                    drawRect(Color.Black.copy(alpha = 0.28f), Offset(x, y + lh * 0.6f), Size(lw, lh * 0.4f))
                }
            }
            val round = CornerRadius(7.dp.toPx())
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF2A2D34), Color(0xFF121317))), cornerRadius = round)
            drawRoundRect(trace.copy(alpha = 0.85f), cornerRadius = round, style = Stroke(1.5.dp.toPx()))
        }.padding(8.dp).clip(RoundedCornerShape(3.dp))) {
        WinCover(ctx, Modifier.fillMaxSize())
    }
}

/** The home's charge bar: how many of the game's achievements are yours, in ten cells. */
@Composable
internal fun ChipCharge(ctx: WinSceneCtx, trace: Color, silk: Color) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Bolt, null, tint = trace, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        val lit = (ctx.earnedShare * 10f).toInt().coerceIn(if (ctx.earned > 0) 1 else 0, 10) // (one of many is a cell too; all ten only when it is all)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) { for (n in 0 until 10) Box(Modifier.size(13.dp, 9.dp).background(if (n < lit) trace else trace.copy(alpha = 0.15f))) }
        Spacer(Modifier.width(8.dp))
        Text(if (ctx.total > 0) "${ctx.earned} / ${ctx.total}" else WIN_NO_FACT, color = silk.copy(alpha = 0.85f), fontSize = 11.sp, fontFamily = FontFamily.Monospace, softWrap = false)
    }
}
