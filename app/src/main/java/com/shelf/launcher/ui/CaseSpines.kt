package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asAndroidBitmap
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game

/**
 * 879 (owner, 28 Dec 2026: "how could we make the sides of the cases that don't have a scan more authentic, I don't like the current
 * look that much" - "Game Boy boxes, N64 etc. too"): the side of a case or box laid out as that console's real ones are. Measured on
 * scans of real covers and unfolded boxes, listed with what was taken from each in docs/physical_media/CASE_SPINES_879.md.
 *
 * Only for a game without a picture of its real side: real scans, your own pick, your cut of a full scan, "Matching spines" and one
 * console's spine for all come first, as always. A console without a reference is not drawn here ([covers]); it keeps its present spine.
 *
 * What is printed is only what's true: the console's mark (the ones Voltcap already shows), the game's own logo or name, colours and
 * pictures from its cover. No maker's or publisher's logo, rating, seal, warranty text or invented code.
 */
internal object CaseSpines {
    val on: Boolean get() = Features.caseSpines.state.value

    /** The height a side is drawn at (px); its width follows the case. */
    const val H = 900

    private val KEYS = setOf("PS1", "PS2", "PS3", "PS4", "PSP", "PSVita", "GameCube", "Wii", "WiiU", "Switch", "Switch2", "3DS", "NDS", "GB", "GBC", "GBA",
        "NES", "SNES", "N64", "Genesis", "MegaDrive", "MasterSystem", "Saturn", "Dreamcast", "Xbox", "Xbox360")

    /** Whether [platform]'s real sides were measured. */
    fun covers(platform: String?): Boolean = platform in KEYS

    fun width(aspect: Float): Int = (H * aspect.coerceIn(0.04f, 0.3f)).toInt().coerceIn(36, 270)

    /**
     * Whether the game's logo can be printed on [ground] (pure): long enough to fill a good part of the [along] px it has when it is
     * [across] px thick, and enough of it standing out from the colour behind it ([clear]: 0 - 1).
     */
    fun logoFits(logoAspect: Float, along: Float, across: Float, clear: Float): Boolean =
        logoAspect >= 1.5f && minOf(across * logoAspect, along) >= along * 0.25f && clear >= 0.34f

    /** 881 (Flip 2): [logo] without the empty margins some files have round it - printed with them it came out small. */
    fun tight(logo: Bitmap): Bitmap {
        val w = logo.width; val h = logo.height
        if (w < 8 || h < 8 || !logo.hasAlpha() || logo.isHardwareBitmap()) return logo
        val px = IntArray(w * h); logo.getPixels(px, 0, w, 0, 0, w, h)
        var l = w; var t = h; var r = -1; var b = -1
        for (y in 0 until h) for (x in 0 until w) if ((px[y * w + x] ushr 24) > 40) { if (x < l) l = x; if (x > r) r = x; if (y < t) t = y; if (y > b) b = y }
        if (r - l < 8 || b - t < 4 || (r - l + 1 > w * 0.96f && b - t + 1 > h * 0.96f)) return logo
        return Bitmap.createBitmap(logo, l, t, r - l + 1, b - t + 1)
    }

    /** How much of [logo] (its opaque part) clearly stands out from [ground], by lightness or by colour: 0 - 1. */
    fun clear(logo: Bitmap, ground: Int): Float {
        val g = GeneratedLabels.lum(ground); var n = 0; var ok = 0
        fun far(c: Int): Boolean = kotlin.math.abs(GeneratedLabels.lum(c) - g) > 58 || maxOf(kotlin.math.abs(((c shr 16) and 255) - ((ground shr 16) and 255)),
            kotlin.math.abs(((c shr 8) and 255) - ((ground shr 8) and 255)), kotlin.math.abs((c and 255) - (ground and 255))) > 120
        val sx = maxOf(1, logo.width / 48); val sy = maxOf(1, logo.height / 24)
        for (y in 0 until logo.height step sy) for (x in 0 until logo.width step sx) {
            val c = logo.getPixel(x, y); if ((c ushr 24) < 160) continue
            n++; if (far(c)) ok++
        }
        return if (n < 12) 0f else ok.toFloat() / n
    }

    /**
     * The colour a cardboard box is printed in: the commonest colour along its front's right, top and bottom edges (the console's own
     * strip runs down the left one) when it is a good part of them, else the front's strongest colour.
     */
    fun boxColour(art: Bitmap): Int {
        val n = HashMap<Int, IntArray>(); var all = 0
        fun add(c: Int) {
            if ((c ushr 24) < 128) return
            val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255; all++
            n.getOrPut((r / 40 shl 6) or (g / 40 shl 3) or (b / 40)) { IntArray(4) }.let { it[0]++; it[1] += r; it[2] += g; it[3] += b }
        }
        val dx = (art.width / 160).coerceAtLeast(1); val dy = (art.height / 160).coerceAtLeast(1)
        for (y in 0 until art.height step dy) for (k in 1..4) add(art.getPixel(art.width - 1 - (art.width * 0.008f * k).toInt().coerceAtMost(art.width - 1), y))
        for (x in art.width / 4 until art.width step dx) for (k in 1..3) { val d = (art.height * 0.008f * k).toInt().coerceAtMost(art.height - 1); add(art.getPixel(x, d)); add(art.getPixel(x, art.height - 1 - d)) }
        val m = n.values.maxByOrNull { it[0] } ?: return RealLabels.ground(art)
        if (m[0] < all * 0.3f) return RealLabels.ground(art)
        // (A strong colour lying in the front's shaded edge is printed bright on the side: Red Version's dark red corner is a red box.)
        val hsv = FloatArray(3); android.graphics.Color.RGBToHSV(m[1] / m[0], m[2] / m[0], m[3] / m[0], hsv)
        if (hsv[1] > 0.6f) hsv[2] = hsv[2].coerceAtLeast(0.58f)
        return android.graphics.Color.HSVToColor(hsv)
    }

    /** The cover's colours down its left edge, softened into each other: what runs round the fold of a wrapped sleeve (no letters in it). */
    fun edgeRun(art: Bitmap, steps: Int = 14): IntArray {
        val x0 = (art.width * 0.012f).toInt(); val x1 = (art.width * 0.05f).toInt().coerceIn(x0 + 1, art.width)
        val rows = Array(steps) { IntArray(4) }
        for (y in 0 until art.height step 3) { val r = rows[(y * steps / art.height).coerceIn(0, steps - 1)]
            for (x in x0 until x1 step 2) { val c = art.getPixel(x, y); if ((c ushr 24) < 128) continue; r[0]++; r[1] += (c shr 16) and 255; r[2] += (c shr 8) and 255; r[3] += c and 255 } }
        return IntArray(steps) { i -> var n = 0; var a = 0; var b = 0; var d = 0
            for (j in (i - 1)..(i + 1)) rows.getOrNull(j)?.let { n += it[0]; a += it[1]; b += it[2]; d += it[3] }
            if (n == 0) 0xFF202024.toInt() else (0xFF shl 24) or (a / n shl 16) or (b / n shl 8) or (d / n) }
    }

    /** [platform]'s side for a game, reading top to bottom, [w] x [H] px; null: no reference for that console. */
    fun paint(context: android.content.Context, platform: String?, region: CaseRegion, title: String, w: Int, cover: Bitmap?, logo: Bitmap?, h: Int = H): Bitmap? {
        if (!covers(platform)) return null
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Side(context, platform!!, region, title, Canvas(b), w.toFloat(), h.toFloat(), cover, logo?.let { tight(it) }).draw()
        return b
    }

    private class Side(
        val context: android.content.Context, val platform: String, val region: CaseRegion, val title: String,
        val c: Canvas, val W: Float, val H: Float, val cover: Bitmap?, val logo: Bitmap?
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        /** The game's own colour: its cover's edge, or its strongest colour. */
        val own: Int by lazy { cover?.let { RealLabels.ground(it) } ?: consoleColor(platform).let { android.graphics.Color.argb(255, (it.red * 255).toInt(), (it.green * 255).toInt(), (it.blue * 255).toInt()) } }

        fun draw() {
            when (platform) {
                "PS1" -> ps1(); "PS2" -> ps2(); "PS3" -> ps3(); "PS4" -> ps4(); "PSP" -> psp(); "PSVita" -> vita()
                "GameCube" -> gameCube(); "Wii" -> wii(); "WiiU" -> wiiU(); "Switch" -> switch(); "Switch2" -> switch2()
                "3DS" -> threeDs(); "NDS" -> ds()
                "GB", "GBC", "GBA" -> handheldBox(); "NES" -> nes(); "SNES" -> snes(); "N64" -> n64()
                "Genesis", "MegaDrive" -> genesis(); "MasterSystem" -> masterSystem(); "Saturn" -> saturn(); "Dreamcast" -> dreamcast()
                "Xbox" -> xbox(); "Xbox360" -> xbox360()
            }
        }

        // ---- The parts ----

        fun band(argb: Int, t: Float = 0f, b: Float = 1f) { p.shader = null; p.color = argb; c.drawRect(0f, t * H, W, b * H, p) }

        /** The cover's colours running round the fold, from [t] to [b], with [shade] of [toward] over them; returns their middle one. */
        fun wrapped(t: Float, b: Float, toward: Int = BLACK, shade: Float = 0.3f): Int {
            val art = cover ?: run { band(own, t, b); return own }
            val run = edgeRun(art).map { CaseInside.mix(it, toward, shade) }
            p.shader = LinearGradient(0f, 0f, 0f, H, run.toIntArray(), null, Shader.TileMode.CLAMP); p.color = BLACK
            c.drawRect(0f, t * H, W, b * H, p); p.shader = null
            return run[(run.size * (t + b) / 2f).toInt().coerceIn(0, run.size - 1)]
        }

        /** The console's own mark; [white]: in one colour. */
        fun mark(key: String = platform, white: Boolean = false): Bitmap? = runCatching {
            (if (white) PlatformLogos.oneColour(context, key) else PlatformLogos.forMedia(context, key))?.asAndroidBitmap()
        }.getOrNull()

        /** [b] upright in the middle, its top at [t], [share] of the width wide. */
        fun upright(b: Bitmap?, t: Float, share: Float, tint: Int? = null) {
            b ?: return
            val w = W * share; val h = w * b.height / b.width
            p.colorFilter = tint?.let { PorterDuffColorFilter(it, PorterDuff.Mode.SRC_IN) }
            c.drawBitmap(b, null, RectF((W - w) / 2f, t * H, (W + w) / 2f, t * H + h), p); p.colorFilter = null
        }

        /** [b] reading down the side in [t] - [e], at most [share] of the width thick; [start]: from its top, else in its middle. */
        fun turned(b: Bitmap?, t: Float, e: Float, share: Float, tint: Int? = null, start: Boolean = false, shift: Float = 0f) {
            b ?: return
            val along = (e - t) * H; val k = minOf(along / b.width, W * share / b.height)
            val l = b.width * k; val th = b.height * k
            c.save(); c.translate(W / 2f + shift * W, t * H + if (start) 0f else (along - l) / 2f); c.rotate(90f)
            p.colorFilter = tint?.let { PorterDuffColorFilter(it, PorterDuff.Mode.SRC_IN) }
            c.drawBitmap(b, null, RectF(0f, -th / 2f, l, th / 2f), p); p.colorFilter = null
            c.restore()
        }

        /** Letters down the side in [t] - [e]: as large as [share] of the width, smaller for more of them, then on a second line. */
        fun words(s: String, t: Float, e: Float, share: Float, ink: Int, face: Typeface = BOLD, start: Boolean = false, spacing: Float = 0f, shift: Float = 0f, across: Float = 0.86f, scaleX: Float = 1f) {
            val along = (e - t) * H
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; typeface = face; letterSpacing = spacing; textScaleX = scaleX }
            // (One line, down to two thirds of the size, before it goes on a second.)
            tp.textSize = W * share
            val one = tp.textSize * along / tp.measureText(s).coerceAtLeast(1f)
            val lines = if (one >= W * share * 0.66f) { tp.textSize = minOf(W * share, one * 0.99f); listOf(s) } else SpineTitleFit.fit(tp, s, along, W * across, W * share * 0.8f, W * 0.2f)
            val room = if (start) (lines.maxOfOrNull { tp.measureText(it) } ?: along).coerceAtMost(along) else along
            c.save(); c.translate(W / 2f + shift * W, t * H); c.rotate(90f); SpineTitleFit.draw(c, tp, lines, room); c.restore()
        }

        /** The game's own logo where it can be read on [ground], else its name in the console's kind of letters. */
        fun name(t: Float, e: Float, ground: Int, ink: Int = if (GeneratedLabels.lum(ground) > 150) INK else WHITE, share: Float = 0.5f, face: Typeface = BOLD, start: Boolean = false,
                 thick: Float = 0.82f, spacing: Float = 0f, scaleX: Float = 1f, caps: Boolean = false) {
            val g = logo
            if (g != null && logoFits(g.width.toFloat() / g.height.coerceAtLeast(1), (e - t) * H, W * thick, clear(g, ground))) {
                // (A short one stands in the upper part, as on the real ones, not in the middle of an empty side.)
                val len = minOf(W * thick * g.width / g.height, (e - t) * H) / H
                turned(g, t, maxOf(t + len, t + (e - t) * 0.66f).coerceAtMost(e), thick, start = start)
            }
            else words(if (caps) title.uppercase() else title, t, e, share, ink, face, start, spacing, scaleX = scaleX)
        }

        /** The small square picture of the game a 3DS and a Wii U side carry. */
        fun icon(t: Float, share: Float) {
            val art = cover ?: return
            val s = W * share; val r = RectF((W - s) / 2f, t * H, (W + s) / 2f, t * H + s)
            val q = minOf(art.width, art.height); val sy = ((art.height - q) * 0.55f).toInt(); val sx = (art.width - q) / 2
            c.save(); c.clipPath(Path().apply { addRoundRect(r, s * 0.12f, s * 0.12f, Path.Direction.CW) })
            c.drawBitmap(art, Rect(sx, sy, sx + q, sy + q), r, p); c.restore()
            p.style = Paint.Style.STROKE; p.strokeWidth = 1.5f; p.color = 0x33000000; c.drawRoundRect(r, s * 0.12f, s * 0.12f, p); p.style = Paint.Style.FILL
        }

        /** A soft roundness across a plastic sleeve (lighter in the middle), or a box's worn edges ([card]). */
        fun light(card: Boolean = false) {
            val dark = if (card) 0x1E000000 else 0x24000000
            p.shader = LinearGradient(0f, 0f, W, 0f, intArrayOf(dark, 0x00000000, if (card) 0x00000000 else 0x12FFFFFF, 0x00000000, dark), floatArrayOf(0f, 0.12f, 0.38f, 0.86f, 1f), Shader.TileMode.CLAMP)
            p.color = BLACK; c.drawRect(0f, 0f, W, H, p); p.shader = null
        }

        // ---- PlayStation ----

        /** Black; the coloured mark in a thin square on top, the name in bold white letters down it (PAL: the region's white tag). */
        fun ps1() {
            band(BLACKISH)
            val s = W * 0.8f; val r = RectF((W - s) / 2f, H * 0.032f, (W + s) / 2f, H * 0.032f + s * 1.02f)
            p.style = Paint.Style.STROKE; p.strokeWidth = (W * 0.012f).coerceAtLeast(1f); p.color = 0xFF77777C.toInt(); c.drawRect(r, p); p.style = Paint.Style.FILL
            mark()?.let { b -> val w = s * 0.62f; c.drawBitmap(b, null, RectF(W / 2f - w / 2f, r.top + s * 0.1f, W / 2f + w / 2f, r.top + s * 0.1f + w * b.height / b.width), p) }
            across("PlayStation", r.bottom - s * 0.13f, s * 0.84f, WHITE, LIGHT)
            var top = r.bottom / H
            if (region == CaseRegion.EU) {
                val bar = RectF(r.left, r.bottom + W * 0.12f, r.right, r.bottom + W * 0.12f + W * 0.17f)
                p.color = WHITE; c.drawRect(bar, p); across("PAL", bar.bottom - W * 0.035f, W * 0.3f, INK, BOLD); top = bar.bottom / H
            }
            name(top + 0.045f, 0.95f, BLACKISH, WHITE, share = 0.5f, thick = 0.74f, caps = true, scaleX = 1.08f)
            light()
        }

        /** One line of letters across the side, [w] px wide at most, its feet at [y]. */
        fun across(s: String, y: Float, w: Float, ink: Int, face: Typeface) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink; typeface = face; textSize = 40f; textAlign = Paint.Align.CENTER }
            tp.textSize = 40f * w / tp.measureText(s).coerceAtLeast(1f); c.drawText(s, W / 2f, y, tp)
        }

        /** Black; the mark on a white square, the console's name in a thin line's corner, then the name from there down. */
        fun ps2() {
            band(BLACKISH)
            val s = W * 0.74f; val r = RectF((W - s) / 2f, H * 0.012f, (W + s) / 2f, H * 0.012f + s)
            p.color = WHITE; c.drawRect(r, p)
            mark("PS1")?.let { b -> val w = s * 0.86f; val h = w * b.height / b.width; c.drawBitmap(b, null, RectF(W / 2f - w / 2f, r.centerY() - h / 2f, W / 2f + w / 2f, r.centerY() + h / 2f), p) }
            val e = 0.293f
            words("PlayStation 2", 0.104f, e - 0.012f, 0.4f, WHITE, LIGHT)
            p.color = 0xFF9C9CA2.toInt(); val t = (W * 0.014f).coerceAtLeast(1f)
            c.drawRect(0f, e * H, W * 0.95f, e * H + t, p); c.drawRect(W * 0.95f, H * 0.098f, W * 0.95f + t, e * H + t, p)
            name(0.32f, 0.95f, BLACKISH, WHITE, share = 0.52f, start = true)
            light()
        }

        /** A dark block with the mark and PS3, a thin red line, the rest in the cover's colour. */
        fun ps3() {
            val g = if (cover != null) wrapped(0f, 1f, toward = if (GeneratedLabels.lum(own) > 150) WHITE else BLACK, shade = 0.55f) else own.also { band(it) }
            band(0xFF17171A.toInt(), 0f, 0.2f); band(0xFFB01E2A.toInt(), 0.2f, 0.2035f)
            upright(mark("PS1", white = true), 0.02f, 0.56f, WHITE)
            turned(mark(white = true), 0.085f, 0.188f, 0.42f, WHITE)
            name(0.235f, 0.95f, g, share = 0.5f, start = true)
            light()
        }

        /** The blue block with the mark and PS4, a white line, the cover's art running round. */
        fun ps4() {
            val g = wrapped(0f, 1f, shade = 0.42f)
            band(0xFF0B3C91.toInt(), 0f, 0.21f); band(WHITE, 0.21f, 0.2145f)
            upright(mark("PS1", white = true), 0.018f, 0.6f, WHITE)
            turned(mark(white = true), 0.082f, 0.196f, 0.36f, WHITE)
            name(0.26f, 0.95f, g, WHITE, share = 0.5f)
            light()
        }

        /** Black with the mark on white and PSP, the game's own colour, black again at the foot. */
        fun psp() {
            band(own); band(BLACKISH, 0f, 0.245f); band(BLACKISH, 0.945f, 1f)
            val s = W * 0.6f; val r = RectF((W - s) / 2f, H * 0.018f, (W + s) / 2f, H * 0.018f + s)
            p.color = WHITE; c.drawRect(r, p)
            mark("PS1")?.let { b -> val w = s * 0.76f; val h = w * b.height / b.width; c.drawBitmap(b, null, RectF(W / 2f - w / 2f, r.centerY() - h / 2f, W / 2f + w / 2f, r.centerY() + h / 2f), p) }
            turned(mark(white = true), 0.09f, 0.228f, 0.42f, WHITE)
            name(0.27f, 0.925f, own, share = 0.52f)
            light()
        }

        /** White, the blue block with PS VITA, the name dark. */
        fun vita() {
            band(PAPER); p.color = 0xFF0E5CAB.toInt(); c.drawRect(W * 0.02f, H * 0.018f, W * 0.98f, H * 0.2f, p)
            turned(mark(white = true), 0.034f, 0.186f, 0.32f, WHITE)
            name(0.24f, 0.93f, PAPER, 0xFF26282C.toInt(), share = 0.56f, face = CONDENSED, caps = true)
            light()
        }

        // ---- Nintendo cases ----

        /** The cover's colour, the name high up, the black block with the console's cube and name at the foot. */
        fun gameCube() {
            val lightCover = GeneratedLabels.lum(cover?.let { GeneratedLabels.edgeColour(it) } ?: own) > 170
            val g = if (lightCover) PAPER.also { band(it) } else wrapped(0f, 0.68f, shade = 0.55f)
            name(0.05f, 0.65f, g, share = 0.5f)
            band(BLACKISH, 0.68f, 1f); band(WHITE, 0.68f, 0.6835f)
            upright(mark(), 0.735f, 0.56f)
            words("GAMECUBE", 0.8f, 0.965f, 0.34f, WHITE, BOLD, spacing = 0.02f, shift = -0.14f, across = 0.5f)
            words("NINTENDO", 0.8f, 0.965f, 0.2f, 0xFFB4B4BA.toInt(), LIGHT, spacing = 0.3f, shift = 0.24f, across = 0.4f)
            light()
        }

        /** White, the grey console mark on top, the name in narrow dark letters. */
        fun wii() {
            band(PAPER); turned(mark(white = true), 0.035f, 0.145f, 0.52f, 0xFF8B8D90.toInt(), start = true)
            name(0.19f, 0.94f, PAPER, 0xFF4A4B4E.toInt(), share = 0.46f, face = CONDENSED)
            light()
        }

        /** White under a cyan edge, the console's mark, the game's small picture, its name. */
        fun wiiU() {
            band(PAPER); band(0xFF14A8DC.toInt(), 0f, 0.028f)
            turned(mark(), 0.05f, 0.2f, 0.5f, start = true); icon(0.222f, 0.6f)
            name(0.31f, 0.94f, PAPER, 0xFF4A4B4E.toInt(), share = 0.46f, face = CONDENSED)
            light()
        }

        /** Red from top to foot, the mark in white, the name in narrow white letters. */
        fun switch() {
            band(SWITCH_RED); upright(mark(white = true), 0.021f, 0.5f, WHITE)
            words(title, 0.1f, 0.93f, 0.46f, WHITE, CONDENSED)
            light()
        }

        /** Red on top with the mark and a 2, the cover's art running round. */
        fun switch2() {
            wrapped(0f, 1f, shade = 0.42f); band(SWITCH_RED, 0f, 0.125f)
            upright(mark("Switch", white = true), 0.02f, 0.44f, WHITE); across("2", H * 0.1f, W * 0.3f, WHITE, BOLD)
            words(title, 0.155f, 0.94f, 0.46f, WHITE, CONDENSED)
            light()
        }

        /** White, the console's mark, the game's small picture, the name in narrow grey letters. */
        fun threeDs() {
            band(PAPER); turned(mark(), 0.03f, 0.235f, 0.34f, start = true); icon(0.262f, 0.62f)
            words(title, 0.36f, 0.94f, 0.42f, 0xFF55565A.toInt(), CONDENSED)
            light()
        }

        /** White, the console's mark, the name in narrow grey letters under it. */
        fun ds() {
            band(PAPER); turned(mark(), 0.045f, 0.36f, 0.32f, start = true)
            words(title, 0.41f, 0.94f, 0.32f, 0xFF55565A.toInt(), CONDENSED)
            light()
        }

        // ---- Cardboard ----

        /** The box's own colour, a little deeper to the foot, and the game's logo as large as it goes. */
        fun handheldBox() {
            val g = cover?.let { boxColour(it) } ?: own; band(g)
            p.shader = LinearGradient(0f, H * 0.45f, 0f, H, 0, CaseInside.mix(g, BLACK, 0.45f), Shader.TileMode.CLAMP); p.color = BLACK; c.drawRect(0f, 0f, W, H, p); p.shader = null
            name(0.05f, 0.95f, g, share = 0.5f, thick = 0.84f)
            light(card = true)
        }

        fun nes() { val g = cover?.let { boxColour(it) } ?: own; band(g); name(0.06f, 0.94f, g, share = 0.46f, thick = 0.8f); light(card = true) }

        /** Black, the name from the top, a square of fine grey lines with two dark sweeps through it low on the side. */
        fun snes() {
            band(BLACKISH)
            name(0.045f, 0.665f, BLACKISH, WHITE, share = 0.36f, thick = 0.68f, start = true)
            if (region != CaseRegion.JP) {
                val t = H * 0.695f; val e = (t + W * 0.98f).coerceAtMost(H * 0.9f); val step = W * 0.046f
                p.color = 0xFF55585B.toInt(); var x = W * 0.02f
                while (x < W * 0.98f) { c.drawRect(x, t, x + step * 0.5f, e, p); x += step }
                p.color = BLACKISH; val hh = e - t
                c.save(); c.clipRect(0f, t, W, e)
                for (dx in floatArrayOf(0.22f, 0.62f)) { c.save(); c.rotate(24f, W * dx, t + hh * 0.52f); c.drawOval(RectF(W * (dx - 0.1f), t + hh * 0.08f, W * (dx + 0.1f), t + hh * 0.96f), p); c.restore() }
                c.restore()
            }
            light(card = true)
        }

        /** The cover's art printed in one colour, lying as on the box's long side, the white card with the console's mark at the foot. */
        fun n64() {
            val art = cover
            val g = FloatArray(3).also { android.graphics.Color.colorToHSV(art?.let { a -> RealLabels.ground(a) } ?: own, it) }.let { if (it[1] > 0.08f) it[1] = it[1].coerceAtLeast(0.72f); it[2] = it[2].coerceIn(0.55f, 0.82f); android.graphics.Color.HSVToColor(it) }
            band(g)
            if (art != null) {
                val sh = (art.width * (W / H)).toInt().coerceIn(1, art.height); val sy = ((art.height - sh) * 0.55f).toInt()
                val hsv = FloatArray(3); android.graphics.Color.colorToHSV(g, hsv)
                val lo = android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], hsv[1], hsv[2] * 0.42f)); val hi = android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], hsv[1] * 0.78f, (hsv[2] * 1.5f).coerceAtMost(1f)))
                fun ch(s: Int) = Pair(((lo shr s) and 255).toFloat(), (((hi shr s) and 255) - ((lo shr s) and 255)) / 255f)
                val m = ColorMatrix(FloatArray(20).also { a -> listOf(16, 8, 0).forEachIndexed { i, s -> val (o, k) = ch(s); a[i * 5] = 0.3f * k; a[i * 5 + 1] = 0.59f * k; a[i * 5 + 2] = 0.11f * k; a[i * 5 + 4] = o }; a[18] = 1f })
                p.colorFilter = ColorMatrixColorFilter(m)
                c.save(); c.translate(W, 0f); c.rotate(90f); c.drawBitmap(art, Rect(0, sy, art.width, sy + sh), RectF(0f, 0f, H, W), p); c.restore(); p.colorFilter = null
            }
            name(0.04f, 0.75f, CaseInside.mix(g, BLACK, 0.25f), WHITE, share = 0.4f, thick = 0.78f, start = true)
            val r = RectF(W * 0.14f, H * 0.955f - W * 0.72f, W * 0.86f, H * 0.955f)
            p.color = 0xFFF6F6F4.toInt(); c.drawRect(r, p)
            c.save(); c.translate(r.right, r.top); c.rotate(90f)
            val s = r.width()
            mark()?.let { b -> val w = s * 0.62f; val h = w * b.height / b.width; c.drawBitmap(b, null, RectF((s - w) / 2f, s * 0.3f, (s + w) / 2f, s * 0.3f + h), p) }
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF20368C.toInt(); typeface = BOLD; textSize = 40f; textAlign = Paint.Align.CENTER }
            tp.textSize = 40f * s * 0.84f / tp.measureText("NINTENDO 64"); c.drawText("NINTENDO 64", s / 2f, s * 0.2f, tp)
            c.restore()
            light(card = true)
        }

        // ---- Sega ----

        /** Black with a fine grey grid, the name, the console's own mark low on the side. */
        fun genesis() {
            band(0xFF101416.toInt()); grid(0xFF4A5256.toInt(), W * 0.24f)
            name(0.05f, 0.6f, 0xFF101416.toInt(), WHITE, share = 0.46f, thick = 0.7f)
            if (platform == "MegaDrive" || region == CaseRegion.EU) words("MEGA DRIVE", 0.65f, 0.95f, 0.36f, WHITE, BLACKF, spacing = 0.04f)
            else turned(mark("Genesis"), 0.65f, 0.95f, 0.4f)
            light()
        }

        fun grid(argb: Int, step: Float) {
            p.color = argb; val t = (W * 0.009f).coerceAtLeast(1f)
            var y = step * 0.4f; while (y < H) { c.drawRect(0f, y, W, y + t, p); y += step }
            var x = step * 0.4f; while (x < W) { c.drawRect(x, 0f, x + t, H, p); x += step }
        }

        /** White with a pale blue grid, the name in blue book letters, the console's mark at the foot. */
        fun masterSystem() {
            band(0xFFF7F7F5.toInt()); grid(0xFFB9C2D6.toInt(), W * 0.36f)
            words(title, 0.05f, 0.64f, 0.44f, 0xFF27499B.toInt(), SERIF, start = true)
            turned(mark(), 0.7f, 0.96f, 0.44f)
            light()
        }

        /** Japan: dark ends, a panel in the game's colour with its name. Elsewhere black, the name on top, the console's mark at the foot. */
        fun saturn() {
            if (region == CaseRegion.JP) {
                val g = GeneratedLabels.vivid(own); band(0xFF142426.toInt()); band(g, 0.2f, 0.86f)
                turned(mark(white = true), 0.022f, 0.18f, 0.5f, WHITE); name(0.225f, 0.835f, g, WHITE, share = 0.56f, face = ITALIC, thick = 0.78f)
            } else {
                band(BLACKISH); name(0.05f, 0.55f, BLACKISH, WHITE, share = 0.5f, face = ITALIC, thick = 0.72f)
                turned(mark(white = true), 0.6f, 0.95f, 0.56f, WHITE)
            }
            light()
        }

        /** Europe: blue with the white swirl on top. Elsewhere pale, the orange swirl and the console's name, then the name in black. */
        fun dreamcast() {
            if (region == CaseRegion.EU) {
                band(0xFF3F78BE.toInt()); upright(mark(white = true), 0.03f, 0.56f, WHITE)
                across("Dreamcast", H * 0.03f + W * 0.72f, W * 0.72f, INK, LIGHT); name(0.03f + W * 0.72f / H + 0.07f, 0.94f, 0xFF3F78BE.toInt(), WHITE, share = 0.52f, caps = true)
            } else {
                band(0xFFE4E2DC.toInt()); upright(mark(), 0.02f, 0.56f)
                words("Dreamcast", 0.095f, 0.27f, 0.36f, 0xFF2A2A2E.toInt(), LIGHT, start = true)
                words(title.uppercase(), 0.33f, 0.94f, 0.46f, INK, CONDENSED)
            }
            light()
        }

        // ---- Xbox ----

        /** Black, the green console mark on top, the name from there down. */
        fun xbox() {
            band(BLACKISH); turned(mark(), 0.03f, 0.215f, 0.42f, start = true)
            name(0.29f, 0.94f, BLACKISH, WHITE, share = 0.48f, face = ITALIC, caps = true); light()
        }

        /** The white head with the green mark, then the cover's art running round. */
        fun xbox360() {
            val pale = cover != null && GeneratedLabels.lum(GeneratedLabels.edgeColour(cover)) > 170
            val g = wrapped(0f, 1f, toward = if (pale) WHITE else BLACK, shade = 0.5f)
            band(0xFFF3F4F2.toInt(), 0f, 0.255f); band(0xFF8FC23C.toInt(), 0.255f, 0.2585f)
            turned(mark(), 0.022f, 0.24f, 0.46f)
            name(0.3f, 0.94f, g, share = 0.5f)
            light()
        }
    }

    private val BLACK = 0xFF000000.toInt()
    private val BLACKISH = 0xFF0D0D0F.toInt()
    private val WHITE = 0xFFF5F5F7.toInt()
    private val INK = 0xFF141416.toInt()
    private val PAPER = 0xFFF6F6F5.toInt()
    private val SWITCH_RED = 0xFFDF1F1C.toInt()
    private val BOLD: Typeface by lazy { Typeface.create("sans-serif", Typeface.BOLD) }
    private val BLACKF: Typeface by lazy { Typeface.create("sans-serif-black", Typeface.NORMAL) }
    private val LIGHT: Typeface by lazy { Typeface.create("sans-serif", Typeface.NORMAL) }
    private val ITALIC: Typeface by lazy { Typeface.create("sans-serif-black", Typeface.ITALIC) }
    private val CONDENSED: Typeface by lazy { Typeface.create("sans-serif-condensed", Typeface.BOLD) }
    private val SERIF: Typeface by lazy { Typeface.create("serif", Typeface.NORMAL) }
}

/** 879: [bitmap]: the side, once made; [wanted]: this look draws this console's side (so nothing else stands in for it meanwhile). */
internal class CaseSide(val wanted: Boolean, val bitmap: Bitmap?)

/** 879: whether [g] gets its side from [CaseSpines] when it has no picture of its real one: never over a spine picked for all, Matching spines or Voltcap's own Steam / Android cases. */
internal fun caseSideFor(g: Game): Boolean =
    CaseSpines.on && CaseSpines.covers(g.platform) && !LookStyles.spineForAll() && !Features.spinesOwn.state.value && MediaCovers.own(g.platform) == null

/** 879: how wide [g]'s side is for its height: its real case's thickness. */
internal fun caseSideAspect(g: Game): Float = (CaseCatalog.forGame(g)?.depth ?: 0.085f).coerceIn(0.05f, 0.26f)

private fun caseSideKey(g: Game, region: CaseRegion, title: String, w: Int, cover: String?, logo: String?) = "caseSide|${g.platform}|$region|$title|$w|$cover|$logo"

/**
 * 879: the side of [g]'s case as [CaseSpines] draws it, [aspect] wide for 1 tall, made away from the screen's thread and kept
 * ([DerivedArt]) by what it is made from. It waits a moment for the cover and logo, so it isn't drawn twice, and the side it had stays
 * until the next one is made.
 */
@Composable
internal fun rememberCaseSide(g: Game, title: String, aspect: Float, wanted: Boolean): CaseSide {
    if (!wanted || !caseSideFor(g)) return NONE
    val ctx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    // (881, D849: a cover or logo that can't be loaded counts as none, as on the stickers since 880: the side stood dark for the whole
    // moment, on every visit, and what was then made was kept where nothing looked for it.)
    val coverUrl = HomeScans.cover?.invoke(g.stableKey)?.takeUnless { PartsMissing.gone(it) }
    val logoUrl = HomeScans.labelArt?.invoke(g.stableKey)?.first?.takeUnless { PartsMissing.gone(it) }
    val region = CaseCatalog.regionOf(g.romPath ?: g.name)
    val w = CaseSpines.width(aspect)
    val key = caseSideKey(g, region, title, w, coverUrl, logoUrl)
    var made by remember(g.stableKey, region) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(key) { mutableStateOf(false) }
    val known = remember(key, made) { DerivedArt.peekNamed<Bitmap>(key) }
    if (known != null) return remember(known) { CaseSide(true, known) }
    val coverLoad = rememberSoftLoad(coverUrl, 480, trim = true); val logoLoad = rememberSoftLoad(logoUrl, 480, trim = true)
    val cover = coverLoad.bitmap; val logo = logoLoad.bitmap
    val here = coverLoad.done && logoLoad.done
    LaunchedEffect(key, here) {
        if (!here) kotlinx.coroutines.delay(1500)
        // (Made without a picture that is still missing: shown, but not kept under the full key.)
        if (here) { PartsMissing.note(coverUrl, coverLoad); PartsMissing.note(logoUrl, logoLoad) }
        val k = if (here) caseSideKey(g, region, title, w, coverUrl.takeIf { cover != null }, logoUrl.takeIf { logo != null }) else "$key|${cover != null}|${logo != null}"
        val b = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching { DerivedArt.named(k) { CaseSpines.paint(ctx, g.platform, region, title, w, cover, logo)!! } }.getOrNull()
        }
        if (b != null) made = b else failed = true
    }
    return remember(made, failed) { CaseSide(!failed || made != null, made) }
}

/** 879: [g]'s side made ahead of the scroll (the cases next to the one shown), as [rememberCaseSide] asks for it. */
internal suspend fun warmCaseSide(context: android.content.Context, g: Game) {
    val coverUrl = HomeScans.cover?.invoke(g.stableKey)?.takeUnless { PartsMissing.gone(it) }
    val logoUrl = HomeScans.labelArt?.invoke(g.stableKey)?.first?.takeUnless { PartsMissing.gone(it) }
    val region = CaseCatalog.regionOf(g.romPath ?: g.name); val title = gameDisplayName(g.name); val w = CaseSpines.width(caseSideAspect(g))
    var key = caseSideKey(g, region, title, w, coverUrl, logoUrl)
    if (DerivedArt.peekNamed<Bitmap>(key) != null) return
    suspend fun pic(u: String?): Bitmap? = u?.let {
        val r = coil.request.ImageRequest.Builder(context).data(it).size(480, 480).precision(coil.size.Precision.INEXACT).allowHardware(false)
            .setParameter(com.shelf.launcher.data.AnimatedArt.PARAM_STILL, true).transformations(TrimUniformMargins)
            .memoryCacheKey(coil.memory.MemoryCache.Key(softKey(480, it, true))).build()
        val res = coil.Coil.imageLoader(context).execute(r)
        (res.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap.also { b -> PartsMissing.note(it, b != null || res !is coil.request.ErrorResult) }
    }
    val cover = pic(coverUrl); val logo = pic(logoUrl)
    key = caseSideKey(g, region, title, w, coverUrl.takeIf { cover != null }, logoUrl.takeIf { logo != null })
    runCatching { DerivedArt.named(key) { CaseSpines.paint(context, g.platform, region, title, w, cover, logo)!! } }
}

private val NONE = CaseSide(false, null)
