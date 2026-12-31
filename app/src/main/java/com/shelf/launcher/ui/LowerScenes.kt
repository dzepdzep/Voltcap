package com.shelf.launcher.ui

import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.luminance
import com.shelf.launcher.data.HomeLayout

/*
 * 837 (owner, 31 Dec 2026: "make the layout-specific scenes too, like the tv room console ... but keep it all in the same style"):
 * what each layout's lower half (LowerHalf.kt, 836) is DRESSED as. The arrangement, the keys, the text and the look stay 836's;
 * a scene adds two things, both drawn here and both still (no clock, no animation - rule 14 and the battery):
 *
 *  - a STAGE for the picture ([lowerStage]): where it stands and what stands round it - the TV room's set with its console
 *    under it, the record half out of its sleeve in the crate, the cabinet's marquee, stick and buttons, the shelf's plank ...
 *  - a BACKDROP for the whole half ([lowerBackdrop]): the lamp's glow, the terminal's scanlines, the board's traces - faint
 *    enough that every word on it reads as before.
 *
 * All of it is set dressing in the layout's own colours (the look's ink / accent, or the layout's fixed wood / card / metal):
 * generic shapes drawn for Voltcap - no console's, maker's or game's own shape, mark or label, and NOT a media model (R25: the
 * cases, cartridges and discs of the layouts themselves are untouched; a cover here is the same picture the strip shows).
 */

/** A word printed on a stage (the magazine's FEATURE flag, the terminal's window title). */
internal class LowerTag(val text: String, val at: Alignment, val ink: (LowerLook) -> Color, val fill: (LowerLook) -> Color)

/**
 * 837: how a layout stands its picture in the box the arrangement gives it. [slot] is the picture's place in that box (px; the
 * second argument is the px of 1 dp); [behind] and [over] draw the scene round, under and on it.
 */
internal class LowerStage(
    /** The picture is the game's wide art (a screen shows the game); else its cover. */
    val wide: Boolean = false,
    /** The picture fills its place (a screen, a disc); else it is shown whole. */
    val crop: Boolean = false,
    /** Where a picture shown whole stands in its place (on a shelf: at the bottom). */
    val align: Alignment = Alignment.Center,
    /** The picture is a disc. */
    val round: Boolean = false,
    val tag: LowerTag? = null,
    val slot: (Size, Float) -> Rect,
    val behind: (DrawScope.(Rect, LowerLook) -> Unit)? = null,
    val over: (DrawScope.(Rect, LowerLook) -> Unit)? = null
)

// ---- geometry and drawing helpers -------------------------------------------------------------------------------------------

private fun Size.box() = Rect(0f, 0f, width, height)

/** This rect with [l] / [t] / [r] / [b] of its own width / height taken off its sides. */
internal fun Rect.frac(l: Float, t: Float, r: Float, b: Float) = Rect(left + width * l, top + height * t, right - width * r, bottom - height * b)

private fun Rect.grown(by: Float) = Rect(left - by, top - by, right + by, bottom + by)

/** 837 (pure): the largest rect of [aspect] (width / height) inside this one, at [ax] / [ay] of the room left over (0 start, 1 end). */
internal fun Rect.fitted(aspect: Float, ax: Float = 0.5f, ay: Float = 0.5f): Rect {
    val w = minOf(width, height * aspect)
    val h = w / aspect
    val l = left + (width - w) * ax
    val t = top + (height - h) * ay
    return Rect(l, t, l + w, t + h)
}

/** 837 (pure): a steady 0..1 for [i] - the same stars, dots and spines every frame and every start. */
internal fun lowerNoise(i: Int): Float {
    var x = i * 374761393 + 668265263
    x = (x xor (x ushr 13)) * 1274126177
    return ((x xor (x ushr 16)) and 0xFFFF) / 65535f
}

private fun DrawScope.rr(c: Color, r: Rect, rad: Float) = drawRoundRect(c, r.topLeft, r.size, CornerRadius(rad, rad))
private fun DrawScope.rr(b: Brush, r: Rect, rad: Float) = drawRoundRect(b, r.topLeft, r.size, CornerRadius(rad, rad))
private fun DrawScope.rrLine(c: Color, r: Rect, rad: Float, w: Float) = drawRoundRect(c, r.topLeft, r.size, CornerRadius(rad, rad), style = Stroke(w))
private fun vgrad(a: Color, b: Color, r: Rect) = Brush.verticalGradient(listOf(a, b), r.top, r.bottom)
/** A corner of a [poly] (px). */
private class P(val x: Float, val y: Float)
private fun DrawScope.poly(b: Brush, vararg p: P) = drawPath(Path().apply { moveTo(p[0].x, p[0].y); for (i in 1 until p.size) lineTo(p[i].x, p[i].y); close() }, b)
private fun DrawScope.poly(c: Color, vararg p: P) = drawPath(Path().apply { moveTo(p[0].x, p[0].y); for (i in 1 until p.size) lineTo(p[i].x, p[i].y); close() }, c)

/** A screen's lines and the light on its glass. */
private fun DrawScope.glass(scr: Rect, lines: Float = 0.16f) {
    val step = 3f * density
    var y = scr.top
    while (y < scr.bottom) { drawLine(Color.Black.copy(alpha = lines), Offset(scr.left, y), Offset(scr.right, y), 1f); y += step }
    drawRect(
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.13f), Color.Transparent), scr.topLeft, Offset(scr.left + scr.width * 0.6f, scr.top + scr.height * 0.7f)),
        scr.topLeft, scr.size
    )
}

/** A shelf's board across the box at [y], with the shadow under it. */
private fun DrawScope.plank(y: Float, edge: Color, body: Color) {
    val d = density
    drawRect(Brush.verticalGradient(listOf(body, Color(body.red * 0.6f, body.green * 0.6f, body.blue * 0.6f)), y, y + 7 * d), Offset(0f, y), Size(size.width, 7 * d))
    drawRect(edge, Offset(0f, y), Size(size.width, 1.5f * d))
    drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.26f), Color.Transparent), y + 7 * d, y + 13 * d), Offset(0f, y + 7 * d), Size(size.width, 6 * d))
}

private val SPINE = listOf(0xFF6A3B3B, 0xFF37506E, 0xFF5B4A2E, 0xFF2F5A48, 0xFF4B3A66, 0xFF6B5A3A).map { Color(it) }
/** The game shelf's own cases: dark, red-brown. */
private val SPINE_WOOD = listOf(0xFF4A1F1A, 0xFF33201A, 0xFF5A2B1E, 0xFF2B1A14, 0xFF4F2622, 0xFF3D2518).map { Color(it) }
/** The case stacks' own: near black. */
private val SPINE_DARK = listOf(0xFF17181C, 0xFF202127, 0xFF121316, 0xFF26272E).map { Color(it) }

/** [n] cases standing spine-out from [x0] towards [dir] (-1 left, 1 right), on [base]; [fall]: each one that much lower than the last. */
private fun DrawScope.spines(x0: Float, dir: Int, n: Int, base: Float, h: Float, w: Float, seed: Int, fall: Float = 0f, tones: List<Color> = SPINE, titled: Boolean = false) {
    for (k in 0 until n) {
        val hh = h * (0.66f + 0.28f * lowerNoise(seed + k)) * (1f - fall * k)
        val x = x0 + dir * (w + 2f * density) * k - (if (dir < 0) w else 0f)
        drawRect(tones[(seed + k) % tones.size], Offset(x, base - hh), Size(w, hh))
        // (the name down the spine, as a pale line - too small to be words; or the maker's label near the top)
        if (titled) drawRect(Color.White.copy(alpha = 0.42f), Offset(x + w * 0.42f, base - hh * 0.86f), Size(maxOf(1f, w * 0.16f), hh * (0.4f + 0.3f * lowerNoise(seed + k + 40))))
        else drawRect(Color.White.copy(alpha = 0.22f), Offset(x + w * 0.25f, base - hh * 0.84f), Size(w * 0.5f, hh * 0.12f))
        drawRect(Color.Black.copy(alpha = 0.28f), Offset(x + w - 1.5f * density, base - hh), Size(1.5f * density, hh))
    }
}

/** A disc's hub and the light across it, on the picture. */
private fun DrawScope.discHub(r: Rect) {
    val rad = r.width / 2f
    drawArc(Color.White.copy(alpha = 0.16f), -62f, 36f, true, r.topLeft, r.size)
    drawArc(Color.White.copy(alpha = 0.09f), 118f, 36f, true, r.topLeft, r.size)
    drawCircle(Color(0xFFD9DCE2), rad * 0.2f, r.center)
    drawCircle(Color.White.copy(alpha = 0.6f), rad * 0.2f, r.center, style = Stroke(1.2f * density))
    drawCircle(Color(0xFF24262B), rad * 0.07f, r.center)
}

/** Four corner marks round [r] (a viewfinder's, a selection's). */
private fun DrawScope.brackets(r: Rect, c: Color, len: Float, w: Float) {
    for ((x, sx) in listOf(r.left to 1f, r.right to -1f)) for ((y, sy) in listOf(r.top to 1f, r.bottom to -1f)) {
        drawLine(c, Offset(x, y), Offset(x + len * sx, y), w)
        drawLine(c, Offset(x, y), Offset(x, y + len * sy), w)
    }
}

// ---- the stages -------------------------------------------------------------------------------------------------------------

private fun tvCabinet(s: Size) = s.box().frac(0.02f, 0f, 0.02f, 0.37f)

/** TV room: the set on its legs on the sideboard, the game on its screen, the console on the shelf under it. */
private val StageTv = LowerStage(
    wide = true, crop = true, slot = { s, _ -> tvCabinet(s).frac(0.06f, 0.13f, 0.24f, 0.16f) },
    behind = { scr, look ->
        val d = density; val w = size.width; val h = size.height
        val cab = tvCabinet(size)
        // the sideboard: its top, the open shelf under it (dark, the wall behind), its sides and its foot
        val board = Rect(0f, h * 0.69f, w, h * 0.69f + maxOf(4 * d, h * 0.03f))
        val bay = Rect(w * 0.03f, board.bottom, w * 0.97f, h - 4 * d)
        drawRect(Color(0xFF1B0F08), bay.topLeft, bay.size)
        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent), bay.top, bay.top + bay.height * 0.5f), bay.topLeft, Size(bay.width, bay.height * 0.5f))
        for (x in listOf(bay.left, bay.right - 5 * d)) drawRect(Color(0xFF4A2A12), Offset(x, bay.top), Size(5 * d, bay.height))
        drawRect(Color(0xFF4A2A12), Offset(w * 0.01f, h - 4 * d), Size(w * 0.98f, 4 * d))
        // the set's legs, then the set
        for ((x, lean) in listOf(cab.left + cab.width * 0.14f to -1f, cab.right - cab.width * 0.14f to 1f)) {
            val lw = cab.width * 0.035f
            poly(Color(0xFF2A160B), P(x - lw, cab.bottom - 2 * d), P(x + lw, cab.bottom - 2 * d), P(x + lw * 0.6f + lean * lw, board.top), P(x - lw * 0.6f + lean * lw, board.top))
        }
        rr(vgrad(Color(0xFF7A4A24), Color(0xFF41240F), cab), cab, 10 * d)
        rrLine(Color(0xFFB07A42).copy(alpha = 0.5f), cab.grown(-1 * d), 9 * d, 1f * d)
        rr(Color(0xFF2B180C), cab.frac(0.03f, 0.06f, 0.03f, 0.07f), 8 * d)
        rr(Color(0xFF0E0C0B), scr.grown(5 * d), 12 * d)
        // the two dials and the speaker beside the screen
        val cx = (scr.right + 5 * d + cab.right - cab.width * 0.03f) / 2f
        val kr = minOf(cab.width * 0.055f, cab.height * 0.085f)
        for (k in 0..1) {
            val c = Offset(cx, cab.top + cab.height * (0.25f + 0.2f * k))
            drawCircle(Color(0xFFC79A55), kr, c); drawCircle(Color(0xFF6B4A22), kr * 0.45f, c)
            drawLine(Color(0xFF2B180C), c, Offset(c.x, c.y - kr * 0.9f), 1.5f * d)
        }
        for (k in 0..4) { val y = cab.top + cab.height * (0.6f + 0.05f * k); drawLine(Color(0xFF6B4A22), Offset(cx - kr, y), Offset(cx + kr, y), 1.5f * d) }
        // the board the set stands on (over the legs' feet)
        drawRect(vgrad(Color(0xFF8A5630), Color(0xFF55301A), board), board.topLeft, board.size)
        drawRect(Color(0xFFC48E56), board.topLeft, Size(board.width, 1.5f * d))
        // the console on the shelf: its slot, two sockets, the light that says it is on - and its lead up to the set
        val con = Rect(w * 0.2f, bay.top + bay.height * 0.3f, w * 0.8f, bay.bottom)
        drawLine(Color(0xFF0B0B0D), Offset(con.left + con.width * 0.85f, con.top + 2 * d), Offset(con.left + con.width * 0.85f, bay.top), 2 * d)
        rr(vgrad(Color(0xFF474B55), Color(0xFF22242A), con), con, 5 * d)
        drawRect(Color.White.copy(alpha = 0.14f), Offset(con.left + 5 * d, con.top + 1f), Size(con.width - 10 * d, 1f * d))
        rr(Color(0xFF121317), con.frac(0.3f, 0.16f, 0.3f, 0.62f), 2 * d)
        for (k in 0..1) rr(Color(0xFF121317), con.frac(0.08f + 0.11f * k, 0.56f, 0.84f - 0.11f * k, 0.2f), 2 * d)
        drawCircle(look.accent.copy(alpha = 0.3f), 5f * d, Offset(con.right - con.width * 0.1f, con.top + con.height * 0.68f))
        drawCircle(look.accent, 2.5f * d, Offset(con.right - con.width * 0.1f, con.top + con.height * 0.68f))
    },
    over = { scr, _ -> glass(scr) }
)

/** Game shelf: the case stands in the shelf's bay - the board above, the board under it, its neighbours spine-out beside it. */
private val StageShelf = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.18f, 0.1f, 0.18f, 0.09f) },
    behind = { r, _ ->
        val w = size.width * 0.065f
        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.34f), Color.Black.copy(alpha = 0.14f)), 0f, r.bottom), Offset.Zero, Size(size.width, r.bottom))
        spines(r.left - 4 * density, -1, 2, r.bottom, r.height * 0.84f, w, 3, tones = SPINE_WOOD, titled = true)
        spines(r.right + 4 * density, 1, 2, r.bottom, r.height * 0.84f, w, 7, tones = SPINE_WOOD, titled = true)
        plank(0f, Color(0xFFD9A066), Color(0xFF8A5A2B))
        plank(r.bottom, Color(0xFFD9A066), Color(0xFF8A5A2B))
    }
)

/** Case stacks: the row of dark cases falls away to both sides; the one pulled out stands on the dock. */
private val StageStacks = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.2f, 0.04f, 0.2f, 0.1f) },
    behind = { r, look ->
        val w = size.width * 0.045f
        spines(r.left - 5 * density, -1, 3, r.bottom, r.height * 0.8f, w, 11, fall = 0.1f, tones = SPINE_DARK, titled = true)
        spines(r.right + 5 * density, 1, 3, r.bottom, r.height * 0.8f, w, 17, fall = 0.1f, tones = SPINE_DARK, titled = true)
        drawOval(look.ink.copy(alpha = 0.12f), Offset(size.width * 0.04f, r.bottom - 5 * density), Size(size.width * 0.92f, 13 * density))
        drawOval(look.ink.copy(alpha = 0.26f), Offset(size.width * 0.04f, r.bottom - 5 * density), Size(size.width * 0.92f, 13 * density), style = Stroke(1f * density))
    }
)

/** Case flow: the case on the dark floor it is mirrored in. */
private val StageFlow = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.08f, 0.02f, 0.08f, 0.13f) },
    behind = { r, look ->
        drawRect(Brush.horizontalGradient(listOf(Color.Transparent, look.ink.copy(alpha = 0.45f), Color.Transparent)), Offset(0f, r.bottom), Size(size.width, 1.5f * density))
        drawRect(Brush.verticalGradient(listOf(look.ink.copy(alpha = 0.16f), Color.Transparent), r.bottom, size.height), Offset(size.width * 0.14f, r.bottom), Size(size.width * 0.72f, size.height - r.bottom))
    }
)

/** Coverflow details: the case on its strip of wood. */
private val StageCoverDetails = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.08f, 0.02f, 0.08f, 0.13f) },
    behind = { r, look ->
        rr(Brush.horizontalGradient(listOf(Color(0xFF6E5127), Color(0xFFB08A4C), Color(0xFF6E5127))), Rect(size.width * 0.03f, r.bottom + 2 * density, size.width * 0.97f, r.bottom + 6 * density), 2 * density)
        drawRect(Brush.verticalGradient(listOf(look.ink.copy(alpha = 0.12f), Color.Transparent), r.bottom + 6 * density, size.height), Offset(size.width * 0.14f, r.bottom + 6 * density), Size(size.width * 0.72f, (size.height - r.bottom - 6 * density).coerceAtLeast(0f)))
    }
)

/** Cardboard box: the case stands in the open carton - its far wall and flaps behind, its near wall and tape in front. */
private val StageCarton = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.17f, 0.02f, 0.17f, 0.17f) },
    behind = { _, _ ->
        val w = size.width; val h = size.height; val top = h * 0.36f
        poly(Color(0xFFC9A26B), P(w * 0.08f, top), P(0f, top - h * 0.09f), P(0f, top + h * 0.12f))
        poly(Color(0xFFC9A26B), P(w * 0.92f, top), P(w, top - h * 0.09f), P(w, top + h * 0.12f))
        poly(Color(0xFFA9824F), P(w * 0.08f, top), P(w * 0.92f, top), P(w, h), P(0f, h))
        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.06f)), top, h), Offset(0f, top), Size(w, h - top))
    },
    over = { _, _ ->
        val w = size.width; val h = size.height; val top = h * 0.8f; val d = density
        drawRect(Color(0xFFD2AB72), Offset(0f, top), Size(w, h - top))
        var x = 5 * d
        while (x < w) { drawLine(Color.Black.copy(alpha = 0.05f), Offset(x, top), Offset(x, h), 1f); x += 5 * d }
        drawRect(Color(0xFFEFE2BD).copy(alpha = 0.85f), Offset(w * 0.44f, top), Size(w * 0.12f, h - top))
        drawRect(Color(0xFFEBCB96), Offset(0f, top), Size(w, 2 * d))
    }
)

/** Storage boxes: the box's own pale-blue pocket with its dark rim. */
private val StageStorage = LowerStage(
    slot = { s, _ -> s.box().frac(0.14f, 0.08f, 0.14f, 0.1f) },
    behind = { _, _ ->
        val p = size.box().frac(0.04f, 0.01f, 0.04f, 0.02f); val d = density
        rr(vgrad(Color(0xFFD6E6F8), Color(0xFFAECBEF), p), p, 10 * d)
        rrLine(Color(0xFF2D3F63), p, 10 * d, 2.5f * d)
        rrLine(Color.White.copy(alpha = 0.6f), p.grown(-4 * d), 7 * d, 1f * d)
    }
)

/** Rental shop: the case on the shop's shelf against its purple wall, the neon over it and under the shelf's lip, the NEW! flag. */
private val StageShop = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.17f, 0.11f, 0.17f, 0.15f) },
    tag = LowerTag("NEW!", Alignment.BottomStart, { Color(0xFF10222B) }, { Color(0xFF5FE3F0) }),
    behind = { r, _ ->
        val d = density; val wall = Rect(0f, 0f, size.width, r.bottom + 2 * d)
        rr(vgrad(Color(0xFF341D55), Color(0xFF1B0F2E), wall), wall, 6 * d)
        drawRect(Brush.verticalGradient(listOf(Color(0xFFFF4FD8).copy(alpha = 0.3f), Color.Transparent), 7 * d, 7 * d + r.height * 0.3f), Offset(0f, 7 * d), Size(size.width, r.height * 0.3f))
        rr(Color(0xFFFF7BE3), Rect(10 * d, 5 * d, size.width - 10 * d, 8 * d), 2 * d)
        plank(r.bottom, Color(0xFFD59B62), Color(0xFF8A5630))
        drawRect(Color(0xFFFF4FD8), Offset(0f, r.bottom + 7 * density), Size(size.width, 2 * density))
    }
)

/** Disc station: the disc in the open player - its rim, hub and the three lights. */
private val StageDisc = LowerStage(
    crop = true, round = true, slot = { s, _ -> s.box().frac(0.09f, 0.07f, 0.09f, 0.15f).fitted(1f) },
    behind = { r, look ->
        val d = density; val body = size.box().frac(0f, 0f, 0f, 0.02f)
        rr(look.ink.copy(alpha = 0.09f), body, 14 * d)
        rrLine(look.ink.copy(alpha = 0.16f), body, 14 * d, 1.5f * d)
        for (x in listOf(0.16f, 0.66f)) rr(look.ink.copy(alpha = 0.22f), Rect(size.width * x, -3 * d, size.width * (x + 0.18f), 5 * d), 3 * d)
        drawCircle(Brush.sweepGradient(listOf(Color(0xFFE8EAEE), Color(0xFF9FA3AB), Color(0xFFF4F5F7), Color(0xFF8D9199), Color(0xFFE8EAEE)), r.center), r.width / 2f + 3 * d, r.center)
        for (k in -1..1) drawCircle(if (k == 0) look.accent else look.ink.copy(alpha = 0.35f), 3 * d, Offset(size.width / 2f + k * 14 * d, size.height * 0.92f))
    },
    over = { r, _ -> discHub(r) }
)

/** Console stack: the game stands in the console's slot; the console's light and vents under it. */
private val StageDeck = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.2f, 0.02f, 0.2f, 0.24f) },
    over = { r, look ->
        val d = density; val deck = Rect(size.width * 0.05f, size.height * 0.74f, size.width * 0.95f, size.height * 0.97f)
        rr(vgrad(Color(0xFF4A4F5B), Color(0xFF24272E), deck), deck, 10 * d)
        rr(Color(0xFF111216), Rect(r.left - 6 * d, deck.top, r.right + 6 * d, deck.top + 5 * d), 2 * d)
        rr(look.accent, Rect(deck.left + 10 * d, deck.top + deck.height * 0.56f, deck.left + deck.width * 0.34f, deck.top + deck.height * 0.56f + 3 * d), 2 * d)
        for (k in 0..5) { val x = deck.right - 12 * d - k * 6 * d; drawLine(Color(0xFF15171B), Offset(x, deck.top + deck.height * 0.4f), Offset(x, deck.bottom - deck.height * 0.18f), 2 * d) }
    }
)

private fun crateSleeve(s: Size): Rect {
    val side = minOf(s.width * 0.7f, s.height * 0.78f)
    val l = s.width * 0.03f; val b = s.height * 0.87f
    return Rect(l, b - side, l + side, b)
}

/** Record crate: the sleeve with the record half out of it, standing in the crate's slats. */
private val StageCrate = LowerStage(
    slot = { s, _ -> crateSleeve(s).frac(0.04f, 0.04f, 0.04f, 0.04f) },
    behind = { _, look ->
        val sl = crateSleeve(size); val d = density
        val c = Offset(sl.right - sl.width * 0.1f, sl.center.y); val rad = sl.width * 0.42f
        drawCircle(Color(0xFF0E0E10), rad, c)
        for (k in 0..3) drawCircle(Color.White.copy(alpha = 0.07f), rad * (0.9f - 0.12f * k), c, style = Stroke(1f * d))
        drawCircle(look.accent, rad * 0.34f, c); drawCircle(Color(0xFF0E0E10), rad * 0.05f, c)
        rr(Color(0xFF17171A), sl, 3 * d); rrLine(Color.White.copy(alpha = 0.12f), sl, 3 * d, 1f * d)
    },
    over = { _, _ ->
        val w = size.width; val h = size.height; val d = density; val top = h * 0.8f; val sh = (h - top) / 2f
        for (k in 0..1) drawRect(if (k == 0) Color(0xFFE9C58C) else Color(0xFFDDB377), Offset(0f, top + k * sh), Size(w, sh - 2 * d))
        for (x in listOf(0f, w - 8 * d)) drawRect(Color(0xFFC99A5B), Offset(x, top - 3 * d), Size(8 * d, h - top + 3 * d))
        rr(Color(0xFF3A2A1A), Rect(w * 0.4f, top + sh * 0.3f, w * 0.6f, top + sh * 0.3f + 6 * d), 3 * d)
    }
)

private fun cardBody(s: Size) = s.box().frac(0.06f, 0.01f, 0.06f, 0.02f)

/** Card binder: the game as a card - its rim, name bar, picture window and the row of pips. */
private val StageCard = LowerStage(
    slot = { s, _ -> cardBody(s).frac(0.08f, 0.13f, 0.08f, 0.17f) },
    behind = { r, look ->
        val card = cardBody(size); val d = density
        rr(look.ink.copy(alpha = 0.07f), card, 12 * d); rrLine(look.accent, card, 12 * d, 2.5f * d)
        rr(look.ink.copy(alpha = 0.4f), Rect(card.left + card.width * 0.08f, card.top + card.height * 0.055f, card.left + card.width * 0.62f, card.top + card.height * 0.055f + 4 * d), 2 * d)
        drawCircle(look.ink.copy(alpha = 0.4f), 5 * d, Offset(card.right - card.width * 0.12f, card.top + card.height * 0.065f), style = Stroke(1.5f * d))
        rr(Color.Black.copy(alpha = 0.3f), r.grown(2 * d), 4 * d)
        for (k in 0..4) drawCircle(look.ink.copy(alpha = 0.45f), 3 * d, Offset(card.center.x + (k - 2) * 11 * d, card.bottom - card.height * 0.08f), style = Stroke(1.2f * d))
    }
)

private fun cabinet(s: Size) = s.box().frac(0.05f, 0f, 0.05f, 0f)

/** Arcade cabinets: the cabinet's lit marquee, the game on its screen, the stick and three buttons, the coin door. */
private val StageCabinet = LowerStage(
    wide = true, crop = true, slot = { s, _ -> cabinet(s).frac(0.1f, 0.17f, 0.1f, 0.38f) },
    behind = { scr, look ->
        val cab = cabinet(size); val d = density
        rr(vgrad(Color(0xFF1D1D23), Color(0xFF0C0C0F), cab), cab, 8 * d)
        for (x in listOf(cab.left + 2 * d, cab.right - 2 * d)) drawLine(look.accent.copy(alpha = 0.85f), Offset(x, cab.top + 8 * d), Offset(x, cab.bottom - 8 * d), 2 * d)
        val m = cab.frac(0.06f, 0.03f, 0.06f, 0.87f)
        rr(Brush.horizontalGradient(listOf(Color(0xFFFF4FA3), Color(0xFFFFB347)), m.left, m.right), m, 4 * d)
        rr(Color.Black.copy(alpha = 0.28f), m.frac(0.1f, 0.3f, 0.1f, 0.3f), 2 * d)
        rr(Color(0xFF050506), scr.grown(6 * d), 6 * d)
        val p = cab.frac(0.02f, 0.66f, 0.02f, 0.2f)
        rr(Color(0xFF2B2B33), p, 4 * d); drawRect(Color.White.copy(alpha = 0.12f), p.topLeft, Size(p.width, 1.5f * d))
        val stick = Offset(p.left + p.width * 0.22f, p.center.y + 3 * d)
        drawCircle(Color(0xFF0D0D10), 5 * d, stick); drawLine(Color(0xFF8D9199), stick, Offset(stick.x, stick.y - 9 * d), 2.5f * d)
        drawCircle(Color(0xFFE5484D), 5 * d, Offset(stick.x, stick.y - 10 * d))
        for ((k, col) in listOf(Color(0xFFE5484D), Color(0xFFF2C94C), Color(0xFF4FC3F7)).withIndex()) {
            val c = Offset(p.left + p.width * (0.52f + 0.16f * k), p.center.y)
            drawCircle(col, 5.5f * d, c); drawCircle(Color.White.copy(alpha = 0.35f), 2 * d, Offset(c.x - 1.5f * d, c.y - 1.5f * d))
        }
        val door = cab.frac(0.34f, 0.85f, 0.34f, 0.03f)
        rr(Color(0xFF202026), door, 3 * d)
        for (k in 0..1) rr(Color(0xFFFF8A3D), Rect(door.left + door.width * (0.2f + 0.36f * k), door.top + door.height * 0.25f, door.left + door.width * (0.44f + 0.36f * k), door.top + door.height * 0.6f), 1.5f * d)
    },
    over = { scr, _ -> glass(scr, lines = 0.2f) }
)

/** Cube menu: the cover is the glass cube's near face - its top and its side behind it, the light under it. */
private val StageCube = LowerStage(
    slot = { s, _ -> s.box().frac(0.04f, 0.17f, 0.2f, 0.06f).fitted(1f, 0.5f, 0.6f) },
    behind = { r, look ->
        val d = density
        val dx = minOf(size.width * 0.15f, size.width - r.right - 2 * d); val dy = -minOf(size.width * 0.12f, r.top - 2 * d)
        val edge = Color.White.copy(alpha = 0.4f)
        drawOval(look.accent.copy(alpha = 0.2f), Offset(r.left - 4 * d, r.bottom - 5 * d), Size(r.width + dx + 8 * d, 12 * d))
        poly(look.accent.copy(alpha = 0.34f), P(r.left, r.top), P(r.right, r.top), P(r.right + dx, r.top + dy), P(r.left + dx, r.top + dy))
        poly(look.accent.copy(alpha = 0.2f), P(r.right, r.top), P(r.right + dx, r.top + dy), P(r.right + dx, r.bottom + dy), P(r.right, r.bottom))
        drawRect(look.accent.copy(alpha = 0.12f), r.topLeft, r.size)
        drawLine(edge, Offset(r.left + dx, r.top + dy), Offset(r.right + dx, r.top + dy), 1.2f * d)
        drawLine(edge, Offset(r.right + dx, r.top + dy), Offset(r.right + dx, r.bottom + dy), 1.2f * d)
        for ((a, b) in listOf(r.topLeft to Offset(r.left + dx, r.top + dy), r.topRight to Offset(r.right + dx, r.top + dy), r.bottomRight to Offset(r.right + dx, r.bottom + dy)))
            drawLine(edge, a, b, 1.2f * d)
    },
    over = { r, _ ->
        drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent), r.topLeft, Offset(r.left + r.width * 0.7f, r.top + r.height * 0.6f)), r.topLeft, r.size)
        drawRect(Color.White.copy(alpha = 0.55f), r.topLeft, r.size, style = Stroke(1.2f * density))
    }
)

/** Console hub: the case on a lit plinth. */
private val StageHub = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.1f, 0.02f, 0.1f, 0.1f) },
    behind = { r, look ->
        drawOval(look.accent.copy(alpha = 0.22f), Offset(size.width * 0.08f, r.bottom - 6 * density), Size(size.width * 0.84f, 14 * density))
        drawOval(look.accent.copy(alpha = 0.5f), Offset(size.width * 0.08f, r.bottom - 6 * density), Size(size.width * 0.84f, 14 * density), style = Stroke(1.2f * density))
    }
)

/** Orbit deck: the game's disc at the middle of its orbits, among the stars. */
private val StageOrbit = LowerStage(
    crop = true, round = true, slot = { s, _ -> s.box().frac(0.16f, 0.12f, 0.16f, 0.12f).fitted(1f) },
    behind = { r, look ->
        val d = density; val c = r.center
        for (k in 0 until 26) drawCircle(Color.White.copy(alpha = 0.2f + 0.5f * lowerNoise(k + 90)), (0.6f + lowerNoise(k + 50)) * d, Offset(size.width * lowerNoise(k), size.height * lowerNoise(k + 200)))
        for ((w, h) in listOf(size.width * 0.98f to r.height * 0.42f, size.width * 0.8f to r.height * 0.72f))
            drawOval(Color.White.copy(alpha = 0.2f), Offset(c.x - w / 2f, c.y - h / 2f), Size(w, h), style = Stroke(1.2f * d))
        drawCircle(Brush.radialGradient(listOf(look.accent.copy(alpha = 0.4f), Color.Transparent), c, r.width * 0.68f), r.width * 0.68f, c)
        drawCircle(Color.White.copy(alpha = 0.55f), r.width / 2f + 1.5f * d, c, style = Stroke(1.5f * d))
    },
    over = { r, _ -> discHub(r) }
)

/** Cinema: a frame of film - the sprocket holes above and below the picture. */
private val StageFilm = LowerStage(
    wide = true, crop = true, slot = { s, d -> Rect(0f, 11 * d, s.width, s.height - 11 * d) },
    behind = { _, _ ->
        val d = density
        rr(Color(0xFF0A0A0B), size.box(), 4 * d)
        var x = 4 * d
        while (x + 8 * d < size.width) {
            for (y in listOf(3 * d, size.height - 8 * d)) rr(Color(0xFF3B3B40), Rect(x, y, x + 8 * d, y + 5 * d), 1.5f * d)
            x += 16 * d
        }
    }
)

/** Game magazine: the feature's flag on the picture and the rule under it. */
private val StageMagazine = LowerStage(
    wide = true, crop = true, slot = { s, _ -> s.box() },
    tag = LowerTag("FEATURE", Alignment.TopStart, { Color.White }, { Color(0xFFE5332A) }),
    over = { r, _ -> drawRect(Color(0xFFF2C94C), Offset(r.left, r.bottom - 3 * density), Size(r.width * 0.22f, 3 * density)) }
)

/** Timeline: the line the games hang from, this one's mark on it. */
private val StageTimeline = LowerStage(
    wide = true, crop = true, slot = { s, d -> Rect(0f, 16 * d, s.width, s.height) },
    behind = { r, look ->
        val d = density; val y = 6 * d; val node = Offset(size.width * 0.12f, y)
        drawLine(look.ink.copy(alpha = 0.35f), Offset(0f, y), Offset(size.width, y), 2 * d)
        var x = 14 * d
        while (x < size.width) { drawLine(look.ink.copy(alpha = 0.3f), Offset(x, y), Offset(x, y + 5 * d), 1f * d); x += 28 * d }
        drawLine(look.accent.copy(alpha = 0.7f), node, Offset(node.x, r.top), 1.5f * d)
        drawCircle(look.accent, 5 * d, node); drawCircle(look.accent.copy(alpha = 0.4f), 8.5f * d, node, style = Stroke(1.5f * d))
    }
)

/** Spotlight: the lamp's beam on the picture - dimmer outside it, towards the top corners (the name at the bottom stays as it is). */
private val StageSpot = LowerStage(
    wide = true, crop = true, slot = { s, _ -> s.box() },
    over = { r, look ->
        val rad = look.mediaCorner.toPx()
        clipPath(Path().apply { addRoundRect(RoundRect(r, CornerRadius(rad, rad))) }) {
            // (darkest in the corner, gone at the beam's edge: the foot of the corner on that edge is where the shade ends)
            val a = r.width * 0.37f; val b = r.height * 0.7f; val t = a * b / (a * a + b * b)
            for (sx in listOf(1f, -1f)) {
                val x0 = if (sx > 0) r.left else r.right
                val shade = Brush.linearGradient(listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent), Offset(x0, r.top), Offset(x0 + sx * b * t, r.top + a * t))
                poly(shade, P(x0, r.top), P(x0 + sx * a, r.top), P(x0, r.top + b))
            }
            drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.16f), Color.Transparent), Offset(r.center.x, r.top), r.height * 0.8f), r.topLeft, r.size)
        }
    }
)

/** Dashboard: the panel's corner marks on the picture. */
private val StageDash = LowerStage(
    wide = true, crop = true, slot = { s, _ -> s.box() },
    over = { r, look -> brackets(r.grown(-5 * density), look.accent.copy(alpha = 0.85f), 14 * density, 2 * density) }
)

/** Artwork library: the picture in its gilt frame. */
private val StageGallery = LowerStage(
    wide = true, crop = true, slot = { s, d -> s.box().grown(-8 * d) },
    behind = { r, _ ->
        rr(vgrad(Color(0xFFDDB95E), Color(0xFF8F6B25), size.box()), size.box(), 3 * density)
        rrLine(Color(0xFF3A2A10), r.grown(1.5f * density), 1f * density, 1.5f * density)
        rrLine(Color.White.copy(alpha = 0.35f), size.box().grown(-1.5f * density), 2 * density, 1f * density)
    }
)

/** Airy home: the picture on the layout's white card. */
private val StageAiry = LowerStage(
    wide = true, crop = true, slot = { s, d -> s.box().grown(-6 * d) },
    behind = { _, _ ->
        val b = size.box(); val d = density
        rr(Color.Black.copy(alpha = 0.16f), Rect(b.left, b.top + 2 * d, b.right, b.bottom + 2 * d), 14 * d)
        rr(Color.White.copy(alpha = 0.94f), b, 14 * d)
    }
)

/** Panel dashboard: the game's panel in front with its lit edge, the next panels smaller and smaller behind it. */
private val StagePanels = LowerStage(
    wide = true, crop = true, slot = { s, _ -> Rect(0f, 0f, s.width * 0.86f, s.height) },
    behind = { r, look ->
        val d = density
        for (k in 3 downTo 1) {
            val inset = size.height * 0.085f * k
            val p = Rect(r.right - 12 * d, inset, r.right + size.width * 0.045f * k, size.height - inset)
            rr(Color.Black.copy(alpha = 0.12f), Rect(p.left, p.top + 2 * d, p.right + 2 * d, p.bottom + 2 * d), 2 * d)
            rr(vgrad(Color.White, Color(0xFFDADFD6), p), p, 2 * d)
            drawRect(Color.Black.copy(alpha = 0.1f * k), p.topLeft, p.size)
            rrLine(look.ink.copy(alpha = 0.2f), p, 2 * d, 1f * d)
        }
    },
    over = { r, look -> val d = density; drawRect(look.accent, Offset(r.left + d, r.top + d), Size(r.width - 2 * d, r.height - 2 * d), style = Stroke(2 * d)) }
)

/** Resume & discover: the game you were in, flagged. */
private val StageResume = LowerStage(
    wide = true, crop = true, slot = { s, _ -> s.box() },
    tag = LowerTag("RESUME", Alignment.TopStart, { if (it.accent.luminance() > 0.5f) Color(0xFF111111) else Color.White }, { it.accent })
)

/** Bubble home: the game in its glossy bubble - the white rim, the light on top, its shadow under it. */
private val StageBubble = LowerStage(
    crop = true, round = true, slot = { s, _ -> s.box().frac(0.1f, 0.07f, 0.1f, 0.14f).fitted(1f) },
    behind = { r, _ ->
        val d = density
        drawOval(Color.Black.copy(alpha = 0.2f), Offset(r.left + r.width * 0.12f, r.bottom + 3 * d), Size(r.width * 0.76f, 10 * d))
        drawCircle(Color.White.copy(alpha = 0.95f), r.width / 2f + 4 * d, r.center)
        drawCircle(Color(0xFF9FB4CC).copy(alpha = 0.7f), r.width / 2f + 4 * d, r.center, style = Stroke(1f * d))
    },
    over = { r, _ ->
        drawOval(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.Transparent), r.top, r.top + r.height * 0.5f), Offset(r.left + r.width * 0.17f, r.top + r.height * 0.04f), Size(r.width * 0.66f, r.height * 0.42f))
        drawArc(Color.White.copy(alpha = 0.3f), 25f, 130f, false, Offset(r.left + 4 * density, r.top + 4 * density), Size(r.width - 8 * density, r.height - 8 * density), style = Stroke(2 * density))
    }
)

/** The corner the picture itself is cut to on a stage (px). */
private fun DrawScope.artRad(look: LowerLook) = minOf(look.mediaCorner.toPx(), 16 * density)

/** Voltcap row: the card you're on - its lit rim and the glow round it. */
private val StageRow = LowerStage(
    wide = true, crop = true, slot = { s, d -> s.box().grown(-4 * d) },
    behind = { r, look ->
        val d = density; val rad = artRad(look)
        rr(look.accent.copy(alpha = 0.26f), size.box(), rad + 4 * d)
        rr(look.accent, r.grown(2 * d), rad + 2 * d)
    }
)

/** Tile home: the tile you're on, rimmed, between the edges of the tiles beside it. */
private val StageTiles = LowerStage(
    wide = true, crop = true, slot = { s, d -> Rect(s.width * 0.065f, 3 * d, s.width * 0.935f, s.height - 3 * d) },
    behind = { r, look ->
        val d = density; val rad = artRad(look); val inset = size.height * 0.09f
        clipRect(0f, 0f, size.width, size.height) {
            for (x in listOf(-2 * rad to r.left - 7 * d, r.right + 7 * d to size.width + 2 * rad)) {
                rr(look.ink.copy(alpha = 0.13f), Rect(x.first, inset, x.second, size.height - inset), rad)
                rrLine(look.ink.copy(alpha = 0.16f), Rect(x.first, inset, x.second, size.height - inset), rad, 1f * d)
            }
        }
        rr(look.accent, r.grown(2.5f * d), rad + 2.5f * d)
    }
)

/** Hero carousel: the carousel's dots on the picture - this one lit, the others beside it. */
private val StageHero = LowerStage(
    wide = true, crop = true, slot = { s, _ -> s.box() },
    over = { r, _ ->
        val d = density; val n = 5; val step = 13 * d
        val pill = Rect(r.right - 10 * d - (n - 1) * step - 22 * d, r.top + 9 * d, r.right - 10 * d, r.top + 31 * d)
        rr(Color.Black.copy(alpha = 0.62f), pill, 11 * d)
        for (k in 0 until n) drawCircle(if (k == n / 2) Color.White else Color.White.copy(alpha = 0.45f), (if (k == n / 2) 4.2f else 3f) * d, Offset(pill.left + 11 * d + k * step, pill.center.y))
    }
)

/** Hero tiles: the hero's card on top of the tiles under it - their edges below it. */
private val StageHeroCard = LowerStage(
    wide = true, crop = true, slot = { s, d -> Rect(0f, 0f, s.width, s.height - 13 * d) },
    behind = { r, look ->
        val d = density; val rad = artRad(look)
        for (k in 2 downTo 1) {
            val p = Rect(r.left + 12 * d * k, r.bottom - rad - 2 * d, r.right - 12 * d * k, r.bottom + 6.5f * d * k)
            rr(look.base, p, rad.coerceAtMost(8 * d)); rr(look.ink.copy(alpha = 0.42f - 0.13f * k), p, rad.coerceAtMost(8 * d))
        }
    }
)

/** Live tiles: the big tile and the two small ones beside it - flat, square. */
private val StageLive = LowerStage(
    wide = true, crop = true,
    slot = { s, d -> Rect(0f, 0f, s.width - minOf((s.height - 4 * d) / 2f, s.width * 0.24f) - 4 * d, s.height) },
    behind = { r, _ ->
        val d = density; val x = r.right + 4 * d; val h = (size.height - 4 * d) / 2f
        for (k in 0..1) {
            val t = Rect(x, k * (h + 4 * d), size.width, k * (h + 4 * d) + h)
            drawRect(if (k == 0) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.2f), t.topLeft, t.size)
            val g = minOf(t.width, t.height) * 0.17f
            if (k == 0) drawCircle(Color.White.copy(alpha = 0.7f), g, t.center, style = Stroke(1.6f * d))
            else drawRect(Color.White.copy(alpha = 0.7f), Offset(t.center.x - g, t.center.y - g), Size(2 * g, 2 * g), style = Stroke(1.6f * d))
            drawRect(Color.White.copy(alpha = 0.6f), Offset(t.left + 6 * d, t.bottom - 8 * d), Size(t.width * 0.4f, 1.6f * d))
        }
    }
)

/** Side menu: the game on the side panel - the panel's edge lit beside it. */
private val StageSide = LowerStage(
    slot = { s, d -> Rect(12 * d, 8 * d, s.width - 8 * d, s.height - 8 * d) },
    behind = { _, look ->
        val d = density; val p = size.box()
        rr(look.ink.copy(alpha = 0.06f), p, 8 * d)
        rrLine(look.accent.copy(alpha = 0.4f), p.grown(-0.5f * d), 8 * d, 1f * d)
        rr(look.accent, Rect(p.left + 3 * d, p.top + p.height * 0.2f, p.left + 6 * d, p.bottom - p.height * 0.2f), 1.5f * d)
    }
)

/** Cross menu: the game where the row and the column cross - the row's other entries beside it. */
private val StageCross = LowerStage(
    slot = { s, _ -> s.box().frac(0.2f, 0.03f, 0.2f, 0.03f) },
    behind = { r, look ->
        val d = density; val cy = r.center.y; val line = look.ink.copy(alpha = 0.2f)
        drawLine(line, Offset(0f, cy), Offset(size.width, cy), 1f * d)
        drawLine(line, Offset(r.center.x, 0f), Offset(r.center.x, size.height), 1f * d)
        val side = minOf(size.width * 0.08f, size.height * 0.22f)
        for (k in 0..1) for (sx in listOf(0, 1)) {
            val off = size.width * (0.145f - 0.09f * k)
            val cx = if (sx == 0) off else size.width - off
            val box = Rect(cx - side / 2f, cy - side / 2f, cx + side / 2f, cy + side / 2f)
            rr(look.base, box, 3 * d); rr(look.ink.copy(alpha = 0.36f - 0.14f * k), box, 3 * d)
        }
    }
)

/** Night menu: the cover on its white card, leaning; the pointer from it to the list. */
private val StageNight = LowerStage(
    slot = { s, d -> s.box().frac(0.14f, 0f, 0.08f, 0f).grown(-8 * d).fitted(1f) },
    behind = { r, look ->
        val d = density; val p = r.grown(7 * d); val lean = 3.5f * d
        poly(Color.Black.copy(alpha = 0.3f), P(p.left + lean + 3 * d, p.top + 3 * d), P(p.right + lean + 3 * d, p.top + 3 * d), P(p.right - lean + 3 * d, p.bottom + 3 * d), P(p.left - lean + 3 * d, p.bottom + 3 * d))
        poly(Color.White.copy(alpha = 0.93f), P(p.left + lean, p.top), P(p.right + lean, p.top), P(p.right - lean, p.bottom), P(p.left - lean, p.bottom))
        val t = minOf(8 * d, size.width * 0.045f); val x = p.left - lean - 6 * d
        poly(look.accent, P(x, r.center.y - t), P(x, r.center.y + t), P(x - t * 1.3f, r.center.y))
    }
)

/** Blades: the game on the glossy blade in front, the edges of the next blades beside it. */
private val StageBlade = LowerStage(
    slot = { s, d -> Rect(7 * d, 7 * d, s.width * 0.84f - 7 * d, s.height - 7 * d) },
    behind = { _, _ ->
        val d = density; val w = size.width; val h = size.height
        for (k in 2 downTo 1) {
            val x = w * (0.79f + 0.07f * k)
            val t = Rect(x, h * 0.07f * k, x + w * 0.06f, h * (1f - 0.07f * k))
            rr(Color.White.copy(alpha = 0.22f - 0.06f * k), t, 6 * d); rrLine(Color.White.copy(alpha = 0.3f), t, 6 * d, 1f * d)
        }
        val p = Rect(0f, 0f, w * 0.84f, h)
        rr(vgrad(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.07f), p), p, 10 * d)
        rr(Color.White.copy(alpha = 0.12f), Rect(p.left + 4 * d, p.top + 3 * d, p.right - 4 * d, p.top + p.height * 0.28f), 8 * d)
        rrLine(Color.White.copy(alpha = 0.45f), p.grown(-0.5f * d), 10 * d, 1f * d)
    }
)

/** Arctic hub: the game on a sheet of frosted glass - its rim, the light across it. */
private val StageFrost = LowerStage(
    slot = { s, d -> s.box().grown(-8 * d) },
    behind = { _, _ ->
        val d = density; val p = size.box()
        rr(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.04f)), p.topLeft, p.bottomRight), p, 10 * d)
        clipPath(Path().apply { addRoundRect(RoundRect(p, CornerRadius(10 * d, 10 * d))) }) {
            for ((a, b) in listOf(0.14f to 0.3f, 0.38f to 0.44f))
                poly(Color.White.copy(alpha = 0.06f), P(p.left + p.width * (a + 0.14f), p.top), P(p.left + p.width * (b + 0.14f), p.top), P(p.left + p.width * (b - 0.14f), p.bottom), P(p.left + p.width * (a - 0.14f), p.bottom))
        }
        rrLine(Color.White.copy(alpha = 0.26f), p.grown(-0.5f * d), 10 * d, 1f * d)
        drawLine(Color.White.copy(alpha = 0.5f), Offset(p.left + 10 * d, p.top + 0.5f * d), Offset(p.right - 10 * d, p.top + 0.5f * d), 1f * d)
    }
)

/** Terminal: the preview window - its rule and its title. */
private val StageTerminal = LowerStage(
    slot = { s, _ -> s.box().frac(0.08f, 0.15f, 0.08f, 0.05f) },
    tag = LowerTag("[ PREVIEW ]", Alignment.TopStart, { it.accent }, { Color.Transparent }),
    behind = { _, look -> drawRect(look.accent.copy(alpha = 0.9f), Offset(1f, 1f), Size(size.width - 2f, size.height - 2f), style = Stroke(1.5f * density)) }
)

/** Memory card: the block's case standing in the card's grey light, its shadow under it. */
private val StageBlock = LowerStage(
    align = Alignment.BottomCenter, slot = { s, _ -> s.box().frac(0.12f, 0.04f, 0.12f, 0.13f) },
    behind = { r, _ ->
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.2f), Color.Transparent), r.center, r.height * 0.75f), r.height * 0.75f, r.center)
        drawOval(Color.Black.copy(alpha = 0.24f), Offset(r.left + r.width * 0.1f, r.bottom - 4 * density), Size(r.width * 0.8f, 12 * density))
    }
)

/** File select: the file's slab with the light along its top. */
private val StageFile = LowerStage(
    slot = { s, _ -> s.box().frac(0.14f, 0.16f, 0.14f, 0.08f) },
    behind = { _, look ->
        val d = density; val b = size.box()
        rr(look.ink.copy(alpha = 0.1f), b, 14 * d); rrLine(look.ink.copy(alpha = 0.4f), b.grown(-1.5f * d), 13 * d, 2.5f * d)
        rr(Color.White.copy(alpha = 0.22f), Rect(10 * d, 7 * d, size.width - 10 * d, 15 * d), 4 * d)
    }
)

/** Circuit board: the game as the chip - its legs, their traces and the dot that marks pin 1. */
private val StageChip = LowerStage(
    slot = { s, _ -> s.box().frac(0.2f, 0.08f, 0.2f, 0.08f) },
    behind = { r, look ->
        val d = density; val body = r.grown(5 * d)
        for (k in 0..5) {
            val y = body.top + body.height * (0.12f + 0.152f * k)
            for ((x0, x1) in listOf(0f to body.left, body.right to size.width)) {
                drawLine(look.accent.copy(alpha = 0.4f), Offset(x0, y), Offset(x1, y), 1.2f * d)
                drawCircle(look.accent.copy(alpha = 0.5f), 2.2f * d, Offset(if (x0 == 0f) x0 + 3 * d else x1 - 3 * d, y), style = Stroke(1f * d))
            }
            drawRect(look.accent.copy(alpha = 0.85f), Offset(body.left - 7 * d, y - 1.5f * d), Size(7 * d, 3 * d))
            drawRect(look.accent.copy(alpha = 0.85f), Offset(body.right, y - 1.5f * d), Size(7 * d, 3 * d))
        }
        rr(Color(0xFF14171C), body, 4 * d); rrLine(look.accent.copy(alpha = 0.5f), body, 4 * d, 1f * d)
    },
    over = { r, look -> drawCircle(look.accent, 2.5f * density, Offset(r.left + 6 * density, r.top + 6 * density)) }
)

/** Pocket camera: the viewfinder's corners round the shot. */
private val StageViewfinder = LowerStage(
    slot = { s, _ -> s.box().frac(0.09f, 0.09f, 0.09f, 0.09f) },
    over = { r, look -> brackets(r.grown(5 * density), look.ink, 14 * density, 2.5f * density) }
)

/** Pocket Quest: the white selection corners its cartridge has on the home screen. */
private val StageQuest = LowerStage(
    slot = { s, _ -> s.box().frac(0.12f, 0.1f, 0.12f, 0.1f) },
    over = { r, _ -> brackets(r.grown(7 * density), Color.White, 16 * density, 3 * density) }
)

/** Green Core: the wire globe behind the game. */
private val StageCore = LowerStage(
    slot = { s, _ -> s.box().frac(0.22f, 0.14f, 0.22f, 0.14f) },
    behind = { _, look ->
        val d = density; val c = size.box().center; val rad = minOf(size.width, size.height) * 0.48f
        drawCircle(Brush.radialGradient(listOf(look.accent.copy(alpha = 0.2f), Color.Transparent), c, rad), rad, c)
        drawCircle(look.accent.copy(alpha = 0.4f), rad, c, style = Stroke(1.2f * d))
        for (k in 1..3) {
            val f = k / 4f
            drawOval(look.accent.copy(alpha = 0.24f), Offset(c.x - rad * f, c.y - rad), Size(rad * 2 * f, rad * 2), style = Stroke(1f * d))
            drawOval(look.accent.copy(alpha = 0.24f), Offset(c.x - rad, c.y - rad * f), Size(rad * 2, rad * 2 * f), style = Stroke(1f * d))
        }
    }
)

/** Library panel: the panel's own card behind the cover. */
private val StageLibrary = LowerStage(
    slot = { s, _ -> s.box().frac(0.1f, 0.06f, 0.1f, 0.06f) },
    behind = { _, look -> rr(look.ink.copy(alpha = 0.06f), size.box(), 12 * density); rrLine(look.ink.copy(alpha = 0.14f), size.box(), 12 * density, 1f * density) }
)

/** 837: [layout]'s stage for its picture; null = the picture as 836 showed it (the layouts that are a plain picture or a wall). */
internal fun lowerStage(layout: HomeLayout): LowerStage? = when (layout) {
    HomeLayout.TV -> StageTv
    HomeLayout.SHELF -> StageShelf
    HomeLayout.STACKS -> StageStacks
    HomeLayout.CASEFLOW -> StageFlow
    HomeLayout.COVERDETAILS -> StageCoverDetails
    HomeLayout.BOX -> StageCarton
    HomeLayout.STORAGE -> StageStorage
    HomeLayout.SHOP -> StageShop
    HomeLayout.DISCS -> StageDisc
    HomeLayout.CONSOLES -> StageDeck
    HomeLayout.CRATE -> StageCrate
    HomeLayout.CARDS -> StageCard
    HomeLayout.ARCADE -> StageCabinet
    HomeLayout.CUBE -> StageCube
    HomeLayout.HUB -> StageHub
    HomeLayout.ORBIT -> StageOrbit
    HomeLayout.CINEMA -> StageFilm
    HomeLayout.MAGAZINE -> StageMagazine
    HomeLayout.TIMELINE -> StageTimeline
    HomeLayout.SPOT -> StageSpot
    HomeLayout.DASH -> StageDash
    HomeLayout.ARTLIB -> StageGallery
    HomeLayout.AIRY -> StageAiry
    HomeLayout.PANELS -> StagePanels
    HomeLayout.RESUME -> StageResume
    HomeLayout.BUBBLES -> StageBubble
    HomeLayout.TERMINAL -> StageTerminal
    HomeLayout.MEMCARD -> StageBlock
    HomeLayout.FILESELECT -> StageFile
    HomeLayout.CIRCUIT -> StageChip
    HomeLayout.CAMERA -> StageViewfinder
    HomeLayout.POCKET -> StageQuest
    HomeLayout.GREENCORE -> StageCore
    HomeLayout.LIBRARY -> StageLibrary
    HomeLayout.CLASSIC -> StageRow
    HomeLayout.TILES -> StageTiles
    HomeLayout.HERO -> StageHero
    HomeLayout.HERO_TILES -> StageHeroCard
    HomeLayout.LIVE -> StageLive
    HomeLayout.SIDE -> StageSide
    HomeLayout.CROSS -> StageCross
    HomeLayout.NIGHT -> StageNight
    HomeLayout.BLADES -> StageBlade
    HomeLayout.ARCTIC -> StageFrost
    else -> null
}

// ---- the backdrops ----------------------------------------------------------------------------------------------------------

/** Faint lines across the half, [step] dp apart. */
private fun DrawScope.scanlines(c: Color, step: Float) {
    var y = 0f
    while (y < size.height) { drawLine(c, Offset(0f, y), Offset(size.width, y), 1f); y += step * density }
}

/** 837: the still backdrop of [layout]'s half, over its panel and under everything on it. Faint: the words on it read as before. */
internal fun DrawScope.lowerBackdrop(layout: HomeLayout, look: LowerLook) {
    val w = size.width; val h = size.height; val d = density
    when (layout) {
        // the lamp beside the set
        HomeLayout.TV -> drawRect(Brush.radialGradient(listOf(Color(0xFFFF9A3D).copy(alpha = 0.2f), Color.Transparent), Offset(0f, h * 0.3f), w * 0.75f))
        // the shelf's uprights
        HomeLayout.SHELF -> for (x in listOf(0f, w - 5 * d)) drawRect(Color.Black.copy(alpha = 0.22f), Offset(x, 0f), Size(5 * d, h))
        // the arcade carpet's confetti
        HomeLayout.ARCADE -> for (k in 0 until 44) {
            val col = listOf(Color(0xFF4FC3F7), Color(0xFFFF4FA3), Color(0xFFF2C94C))[k % 3]
            drawRect(col.copy(alpha = 0.2f), Offset(w * lowerNoise(k + 300), h * lowerNoise(k + 400)), Size(3 * d, 3 * d))
        }
        HomeLayout.TERMINAL -> scanlines(Color.Black.copy(alpha = 0.22f), 3f)
        HomeLayout.CAMERA -> scanlines(look.ink.copy(alpha = 0.07f), 3f)
        HomeLayout.CHAN -> scanlines(look.ink.copy(alpha = 0.035f), 4f)
        // the board: a grid of traces, a pad here and there
        HomeLayout.CIRCUIT -> {
            var x = 17 * d
            while (x < w) { drawLine(look.ink.copy(alpha = 0.045f), Offset(x, 0f), Offset(x, h), 1f); x += 34 * d }
            var y = 17 * d
            while (y < h) { drawLine(look.ink.copy(alpha = 0.045f), Offset(0f, y), Offset(w, y), 1f); y += 34 * d }
            for (k in 0 until 16) drawCircle(look.accent.copy(alpha = 0.16f), 2.5f * d,
                Offset(17 * d + 34 * d * (lowerNoise(k + 500) * (w / (34 * d))).toInt(), 17 * d + 34 * d * (lowerNoise(k + 600) * (h / (34 * d))).toInt()), style = Stroke(1f * d))
        }
        // the file screen's diamonds
        HomeLayout.FILESELECT -> {
            val s = 30 * d; var row = 0; var y = 0f
            while (y < h + s) {
                var x = if (row % 2 == 0) 0f else s / 2f
                while (x < w + s) { poly(look.ink.copy(alpha = 0.045f), P(x, y - 6 * d), P(x + 6 * d, y), P(x, y + 6 * d), P(x - 6 * d, y)); x += s }
                y += s / 2f; row++
            }
        }
        HomeLayout.ORBIT -> for (k in 0 until 70) drawCircle(Color.White.copy(alpha = 0.12f + 0.4f * lowerNoise(k + 700)), (0.5f + lowerNoise(k + 800)) * d, Offset(w * lowerNoise(k + 900), h * lowerNoise(k + 1000)))
        HomeLayout.CUBE -> for (k in 0 until 16) {
            val s = (2f + 3f * lowerNoise(k + 1100)) * d
            drawRect(look.accent.copy(alpha = 0.22f), Offset(w * lowerNoise(k + 1200), h * lowerNoise(k + 1300)), Size(s, s), style = Stroke(1f * d))
        }
        // soap bubbles
        HomeLayout.BUBBLES, HomeLayout.AIRY -> for (k in 0 until 9) {
            val c = Offset(w * lowerNoise(k + 1400), h * lowerNoise(k + 1500)); val r = (14f + 30f * lowerNoise(k + 1600)) * d
            // (white bubbles on a dark half, ink-edged ones on a pale one)
            val pale = look.ink.luminance() < 0.5f
            drawCircle(if (pale) look.accent.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.05f), r, c)
            drawCircle(if (pale) look.ink.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.14f), r, c, style = Stroke(1f * d))
            drawArc(Color.White.copy(alpha = 0.35f), 200f, 50f, false, Offset(c.x - r * 0.75f, c.y - r * 0.75f), Size(r * 1.5f, r * 1.5f), style = Stroke(1.5f * d))
        }
        // the blades' edges at both sides
        HomeLayout.BLADES -> for (k in 0..2) {
            val a = look.accent.copy(alpha = 0.26f - 0.07f * k)
            drawOval(a, Offset(-w * 0.5f + k * 9 * d, -h * 0.2f), Size(w * 0.53f, h * 1.4f), style = Stroke(3 * d))
            drawOval(a, Offset(w * 0.97f - k * 9 * d, -h * 0.2f), Size(w * 0.53f, h * 1.4f), style = Stroke(3 * d))
        }
        // the moon, and the menu's slant
        HomeLayout.NIGHT -> {
            drawCircle(Color.White.copy(alpha = 0.09f), minOf(w, h) * 0.2f, Offset(w * 0.84f, h * 0.2f))
            for (k in 0..2) poly(Color.White.copy(alpha = 0.03f), P(0f, h * (0.5f + 0.2f * k)), P(w, h * (0.3f + 0.2f * k)), P(w, h * (0.38f + 0.2f * k)), P(0f, h * (0.58f + 0.2f * k)))
        }
        // the menu's ribbon
        HomeLayout.CROSS -> for (k in 0..1) {
            val p = Path(); val y0 = h * (0.56f + 0.07f * k)
            p.moveTo(0f, y0)
            var x = 0f
            while (x <= w) { p.lineTo(x, y0 + kotlin.math.sin((x / w) * 6.28f * 1.5f + k * 1.1f) * 12 * d); x += 8 * d }
            drawPath(p, Color.White.copy(alpha = 0.1f), style = Stroke(1.5f * d))
        }
        HomeLayout.ARCTIC -> for (k in 0..5) drawLine(look.ink.copy(alpha = 0.045f), Offset(w * (0.1f + 0.2f * k), 0f), Offset(w * (0.2f * k - 0.15f), h), 1.5f * d)
        // the globe's rings, from the corner
        HomeLayout.GREENCORE -> for (k in 1..5) drawCircle(look.accent.copy(alpha = 0.1f), k * 46 * d, Offset(0f, h), style = Stroke(1f * d))
        // the box's dotted lining
        HomeLayout.STORAGE -> {
            var y = 9 * d
            while (y < h) { var x = 9 * d; while (x < w) { drawCircle(look.ink.copy(alpha = 0.07f), 1.2f * d, Offset(x, y)); x += 18 * d }; y += 18 * d }
        }
        HomeLayout.PANELS -> poly(Color.White.copy(alpha = 0.06f), P(w * 0.45f, 0f), P(w * 0.8f, 0f), P(w * 0.4f, h), P(w * 0.05f, h))
        HomeLayout.MEMCARD -> drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent), Offset(w * 0.5f, h * 0.45f), w * 0.6f))
        else -> {}
    }
}

// ---- the walls of covers --------------------------------------------------------------------------------------------

/** 837 (pure, px): the places of a wall's [shown] covers - [cols] to a row, each [cellW] x [cellH], [gap] apart, the rows in the middle of a room [h] high. */
internal fun lowerWallCells(h: Float, cols: Int, shown: Int, cellW: Float, cellH: Float, gap: Float): List<Rect> {
    if (cols <= 0 || shown <= 0) return emptyList()
    val rows = (shown + cols - 1) / cols
    val top = (h - (rows * cellH + (rows - 1) * gap)) / 2f
    return List(shown) { i -> val x = (i % cols) * (cellW + gap); val y = top + (i / cols) * (cellH + gap); Rect(x, y, x + cellW, y + cellH) }
}

/** The layouts whose wall of covers is dressed ([lowerWallDress]). */
internal fun lowerWallDressed(layout: HomeLayout) = layout == HomeLayout.GRID || layout == HomeLayout.CHAN || layout == HomeLayout.BAR

/**
 * 837: what a wall of covers stands on, behind its covers ([cells], [lowerWallCells]) - Grid: the grid's marks where the covers meet
 * and along its top and bottom; Channel grid: each game's white channel tile; Icon bar: the bar each row sits on.
 */
internal fun DrawScope.lowerWallDress(layout: HomeLayout, look: LowerLook, cells: List<Rect>, cols: Int, gap: Float) {
    if (cells.isEmpty()) return
    val d = density
    val rows = cells.chunked(cols)
    when (layout) {
        HomeLayout.GRID -> {
            val c = look.ink.copy(alpha = 0.34f); val arm = gap * 0.5f; val w = 1.2f * d
            val xs = (1 until minOf(cols, cells.size)).map { rows[0][it].left - gap / 2f }
            val ys = (1 until rows.size).map { rows[it][0].top - gap / 2f }
            for (x in xs) {
                for (y in ys) { drawLine(c, Offset(x - arm, y), Offset(x + arm, y), w); drawLine(c, Offset(x, y - arm), Offset(x, y + arm), w) }
                drawLine(c, Offset(x, rows[0][0].top - 3 * d - 5 * d), Offset(x, rows[0][0].top - 3 * d), w)
                drawLine(c, Offset(x, rows.last()[0].bottom + 3 * d), Offset(x, rows.last()[0].bottom + 8 * d), w)
            }
        }
        HomeLayout.CHAN -> for (r in cells) {
            val rad = minOf(look.mediaCorner.toPx(), 8 * d) + 2.5f * d; val p = r.grown(2.5f * d)
            rr(Color.Black.copy(alpha = 0.1f), Rect(p.left, p.top + 1.5f * d, p.right, p.bottom + 1.5f * d), rad)
            rr(Color.White, p, rad); rrLine(Color(0xFFAEB8C6), p, rad, 1f * d)
        }
        HomeLayout.BAR -> for (row in rows) {
            val bar = Rect(0f, row[0].top - 2.5f * d, size.width, row[0].bottom + 2.5f * d)
            rr(look.ink.copy(alpha = 0.08f), bar, 9 * d)
            rrLine(look.ink.copy(alpha = 0.14f), bar.grown(-0.5f * d), 9 * d, 1f * d)
        }
        else -> Unit
    }
}
