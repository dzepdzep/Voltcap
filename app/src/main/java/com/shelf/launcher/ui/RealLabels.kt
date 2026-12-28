package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import androidx.compose.runtime.getValue
import com.shelf.launcher.data.Features

/**
 * Update 873 (owner, 28 Dec: "the custom cartridges being the same as the real ones, so should the labels replicate it"): the sticker of a
 * drawn cartridge laid out as that console's real stickers are - where the picture sits, its borders, strips and rows, measured on the
 * photographs in docs/physical_media/CART_LABELS_873.md. The picture always fills its place edge to edge: no small cover with blurred
 * sides. Only for a game without a picture of its real label; real label scans, your own labels and models come first, as always.
 *
 * What is printed is only what's true: the game's logo or name, its console's name in plain letters, a product code when the game
 * file has one. No maker's logo, seal, rating, licence line or invented code.
 */
internal object RealLabels {
    /** Shape and sticker belong together: the real sticker's size and place come with the realistic shapes. */
    val on: Boolean get() = Features.litCarts.state.value && Features.realLabels.state.value

    /** What a sticker can be made of besides the cover: the game's logo and a wide picture without a title (its background art). */
    class Parts(val logo: Bitmap?, val scene: Bitmap?) {
        val key: String get() = "${logo?.let { System.identityHashCode(it) } ?: 0}/${scene?.let { System.identityHashCode(it) } ?: 0}"
    }

    /** Shells whose own printed sticker is made elsewhere (SwitchLabel): the Switch, DS and 3DS cards. */
    fun covers(shellId: String): Boolean = shellId !in setOf("switch", "switch2", "switch2_key", "ds", "3ds")

    /** A picture this much of which stays when it fills the sticker is simply printed on it (pure). */
    const val KEEP = 0.72f

    /** How much of a picture of aspect [pa] stays when it fills a place of aspect [la] (pure). */
    fun kept(pa: Float, la: Float): Float = if (pa <= 0f || la <= 0f) 0f else minOf(pa / la, la / pa)

    enum class Fill { COVER, SCENE, PANEL }

    /**
     * How the picture's place ([la] wide for 1 tall) is filled (pure): the cover when little of it is lost; else the background art
     * with the logo on it, as most real stickers are composed; else the cover beside (or under) a panel in its own colour with
     * the name, the way the Atari Karts and Onyanko Town stickers are.
     */
    fun fill(coverAspect: Float, la: Float, sceneAspect: Float?, logo: Boolean): Fill = when {
        kept(coverAspect, la) >= KEEP -> Fill.COVER
        logo && sceneAspect != null && kept(sceneAspect, la) >= 0.4f -> Fill.SCENE
        else -> Fill.PANEL
    }

    /** The panel's share of the place so the cover beside it loses little: 28 - 54 % (pure). */
    fun panelShare(coverAspect: Float, la: Float): Float =
        (1f - (if (coverAspect < la) coverAspect / la else la / coverAspect) * 1.15f).coerceIn(0.28f, 0.54f)

    /** The whole sticker for [shellId] at [w] x [h] px ([mm]: px per millimetre). */
    fun paint(shellId: String, cover: Bitmap, parts: Parts?, w: Int, h: Int, mm: Float, title: String?, brand: String, code: String?, region: String?): Bitmap {
        val b = Bitmap.createBitmap(w.coerceAtLeast(8), h.coerceAtLeast(8), Bitmap.Config.ARGB_8888)
        val s = Sheet(Canvas(b), b.width.toFloat(), b.height.toFloat(), mm, cover, parts,
            title?.let { GeneratedLabels.cleanName(it) }?.takeIf { it.isNotBlank() }, brand, code, region)
        with(s) { flat(ground(cover)); design(shellId) }
        return b
    }

    private class Sheet(
        val c: Canvas, val W: Float, val H: Float, val mm: Float, val cover: Bitmap, val parts: Parts?,
        val name: String?, val brand: String, val code: String?, val region: String?
    ) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        fun at(l: Float, t: Float, r: Float, b: Float) = RectF(l * W, t * H, r * W, b * H)
        fun flat(argb: Int, r: RectF = RectF(0f, 0f, W, H)) { p.shader = null; p.color = argb; c.drawRect(r, p); p.color = BLACK }
        fun text(s: String, r: RectF, size: Float, argb: Int, align: Paint.Align = Paint.Align.LEFT, bold: Boolean = true, italic: Boolean = false) =
            GeneratedLabels.line(c, s, r, size, argb, align, bold, italic)
        fun nameIn(r: RectF, argb: Int, max: Float = r.height(), align: Layout.Alignment = Layout.Alignment.ALIGN_CENTER, lines: Int = 3) {
            name?.let { GeneratedLabels.typeset(c, it, r, max, 0.4f * mm, argb, lines, align) }
        }

        /** [pic] filling [r]: cut to its shape, a tall picture a little above its middle (its title and faces), never stretched. */
        fun filled(pic: Bitmap, r: RectF) {
            val la = r.width() / r.height().coerceAtLeast(1f)
            val pa = pic.width.toFloat() / pic.height.coerceAtLeast(1)
            val src = if (pa < la) {
                val ch = (pic.width / la).toInt().coerceIn(1, pic.height)
                val t = ((pic.height - ch) * 0.3f).toInt(); Rect(0, t, pic.width, t + ch)
            } else {
                val cw = (pic.height * la).toInt().coerceIn(1, pic.width)
                val l = (pic.width - cw) / 2; Rect(l, 0, l + cw, pic.height)
            }
            p.shader = null; p.color = BLACK
            c.drawBitmap(pic, src, r, p)
        }

        /** The logo whole in [r], with a soft dark edge so it reads on any picture. */
        fun logo(pic: Bitmap, r: RectF, edge: Boolean = true) {
            val k = minOf(r.width() / pic.width, r.height() / pic.height)
            val lw = pic.width * k; val lh = pic.height * k
            val d = RectF(r.centerX() - lw / 2f, r.centerY() - lh / 2f, r.centerX() + lw / 2f, r.centerY() + lh / 2f)
            if (edge) runCatching {
                val off = IntArray(2)
                val blur = Paint(Paint.ANTI_ALIAS_FLAG).apply { maskFilter = BlurMaskFilter((pic.width / 40f).coerceAtLeast(2f), BlurMaskFilter.Blur.NORMAL) }
                val a = pic.extractAlpha(blur, off)
                p.color = 0xB4000000.toInt()
                c.drawBitmap(a, null, RectF(d.left + off[0] * k, d.top + off[1] * k + 0.25f * mm, d.left + (off[0] + a.width) * k, d.top + (off[1] + a.height) * k + 0.25f * mm), p)
                p.color = BLACK
            }
            c.drawBitmap(pic, null, d, p)
        }

        /** The picture's place, filled ([fill]). [logoAt]: where a logo sits on background art, in parts of the place. */
        fun art(
            r: RectF, logoAt: RectF = RectF(0.08f, 0.08f, 0.92f, 0.62f),
            /** False where the sticker prints the name beside the picture: the picture alone, no name twice. */
            named: Boolean = true,
            /** Where a panel's name ends (a row of the sticker's own under it). */
            panelTo: Float = 1f
        ) {
            if (r.width() < 4f || r.height() < 4f) return
            c.save(); c.clipRect(r)
            val la = r.width() / r.height()
            val ca = cover.width.toFloat() / cover.height.coerceAtLeast(1)
            val scene = parts?.scene; val lg = parts?.logo
            // (Nothing to print on a panel: the cover fills the place.)
            if (!named) filled(if (kept(ca, la) >= KEEP) cover else scene ?: cover, r)
            else if (lg == null && name == null) filled(cover, r) else when (fill(ca, la, scene?.let { it.width.toFloat() / it.height.coerceAtLeast(1) }, lg != null)) {
                Fill.COVER -> filled(cover, r)
                Fill.SCENE -> {
                    filled(scene!!, r)
                    logo(lg!!, RectF(r.left + logoAt.left * r.width(), r.top + logoAt.top * r.height(), r.left + logoAt.right * r.width(), r.top + logoAt.bottom * r.height()))
                }
                Fill.PANEL -> {
                    val share = panelShare(ca, la)
                    val wide = ca < la
                    val panel = if (wide) RectF(r.left, r.top, r.left + r.width() * share, r.bottom) else RectF(r.left, r.top, r.right, r.top + r.height() * share)
                    val pic = if (wide) RectF(panel.right, r.top, r.right, r.bottom) else RectF(r.left, panel.bottom, r.right, r.bottom)
                    val tone = ground(cover)
                    flat(tone, panel)
                    filled(cover, pic)
                    val inset = 0.09f
                    val zone = RectF(panel.left + panel.width() * inset, panel.top + panel.height() * inset, panel.right - panel.width() * inset, panel.top + panel.height() * (panelTo - inset))
                    if (lg != null) logo(lg, zone) else nameIn(zone, ink(tone), max = if (wide) r.height() * 0.24f * panelTo else panel.height() * 0.62f, lines = if (wide) 4 else 2)
                }
            }
            c.restore()
            p.color = BLACK
        }

        fun grid(r: RectF, argb: Int, step: Float) {
            p.color = argb; p.strokeWidth = (0.12f * mm).coerceAtLeast(0.6f)
            var x = r.left + step / 2f; while (x < r.right) { c.drawLine(x, r.top, x, r.bottom, p); x += step }
            var y = r.top + step / 2f; while (y < r.bottom) { c.drawLine(r.left, y, r.right, y, p); y += step }
            p.color = BLACK
        }

        fun upright(s: String, r: RectF, size: Float, argb: Int, up: Boolean) = GeneratedLabels.vertical(c, s, r, size, argb, up, bold = true)

        fun rainbow(r: RectF) {
            p.shader = LinearGradient(r.left, 0f, r.right, 0f, intArrayOf(0xFF7A3E9D.toInt(), 0xFFC8372D.toInt(), 0xFFE9A23B.toInt(), 0xFF6FA84B.toInt(), 0xFF3C78B4.toInt()), null, Shader.TileMode.CLAMP)
            c.drawRect(r, p); p.shader = null
        }

        fun design(id: String) {
            when (id) {
                "gb", "gbc_dual", "np_gb", "gbc", "kirby_tilt", "pokemon_pinball", "gb_camera" -> gameBoy()
                "snes_na" -> snes()
                "sfc", "np_sfc" -> { art(at(0f, 0f, 1f, 1f), RectF(0.14f, 0.2f, 0.86f, 0.82f)); corner(if (region == "JPN") "SUPER FAMICOM" else "SUPER NINTENDO") }
                "famicom" -> famicom()
                "fds" -> disk()
                "genesis" -> genesis()
                "genesis_ea" -> { flat(INK); art(at(0.06f, 0.18f, 0.94f, 0.80f), named = false); nameIn(at(0.08f, 0.02f, 0.92f, 0.17f), WHITE, lines = 1) }
                "32x" -> { flat(0xFFF2C81E.toInt()); upright("32X", at(0f, 0f, 0.13f, 1f), 7f * mm, INK, up = true); art(at(0.13f, 0f, 1f, 1f)) }
                "sms" -> masterSystem()
                "sega_card" -> { flat(PAPER); text(brand.uppercase(), at(0.06f, 0f, 0.94f, 0.13f), 3.2f * mm, 0xFF1D3F94.toInt()); art(at(0.04f, 0.13f, 0.96f, 0.97f)) }
                "game_gear" -> { flat(INK); art(at(0f, 0f, 1f, 0.79f)); text("GAME GEAR", at(0.04f, 0.79f, 0.96f, 1f), 6.2f * mm, WHITE) }
                "atari2600" -> atari2600()
                "atari5200" -> atari5200()
                "atari7800" -> { flat(SILVER); text("ATARI 7800", at(0.06f, 0.02f, 0.94f, 0.16f), 6.5f * mm, INK, Paint.Align.CENTER); art(at(0.176f, 0.175f, 0.796f, 0.85f)); foot(at(0.06f, 0.87f, 0.94f, 0.98f), INK) }
                "atari2600_activision" -> activision()
                "lynx" -> lynx()
                "jaguar" -> { art(at(0f, 0f, 1f, 1f), RectF(0.1f, 0.06f, 0.9f, 0.62f), panelTo = 0.72f); shadowText("JAGUAR", at(0.04f, 0.72f, 0.4f, 0.96f), 8f * mm, 0xFFE0322B.toInt()) }
                "neogeo_aes" -> { flat(INK); art(at(0.36f, 0f, 1f, 1f), named = false); nameIn(at(0.03f, 0.08f, 0.33f, 0.62f), WHITE, max = H * 0.2f, lines = 4); text("NEO GEO", at(0.03f, 0.72f, 0.33f, 0.92f), H * 0.14f, 0xFFE0B23A.toInt(), Paint.Align.CENTER) }
                "ngp" -> { flat(PAPER); art(at(0f, 0.13f, 1f, 1f)); text(code ?: brand.uppercase(), at(0.04f, 0f, 0.96f, 0.13f), 2f * mm, INK) }
                "colecovision" -> coleco()
                "intellivision" -> strip(0xFFC43127.toInt(), grid = false)
                "gx4000" -> { flat(0xFFD23A3A.toInt(), at(0f, 0f, 1f, 0.24f)); art(at(0f, 0.24f, 1f, 1f)) }
                "gamecom" -> { flat(0xFF2A2A2E.toInt()); art(at(0f, 0f, 0.89f, 1f)); upright("game.com", at(0.89f, 0f, 1f, 1f), 3f * mm, 0xFFD8D8DC.toInt(), up = true) }
                "odyssey2" -> odyssey()
                "pv1000" -> { flat(PAPER); art(at(0f, 0f, 1f, 0.49f), named = false); flat(0xFFD42A22.toInt(), at(0f, 0.49f, 1f, 0.6f)); text("PV-1000", at(0.05f, 0.49f, 0.95f, 0.6f), 4.5f * mm, WHITE, Paint.Align.CENTER); nameIn(at(0.06f, 0.64f, 0.94f, 0.94f), INK, lines = 2) }
                "ngage" -> { flat(INK); text("N-GAGE", at(0.06f, 0.02f, 0.94f, 0.17f), 3.2f * mm, WHITE); art(at(0f, 0.2f, 1f, 0.86f)) }
                // The rest carry one picture over the whole sticker (Game Boy Advance, N64, NES, Mega Drive in Japan, HuCard, Loopy, Supervision ...).
                else -> art(at(0f, 0f, 1f, 1f))
            }
            if (code != null && id in CODED) text(code, at(0.55f, 0.88f, 0.96f, 0.99f), 1.2f * mm, if (GeneratedLabels.lum(ground(cover)) > 150) INK else WHITE, Paint.Align.RIGHT)
        }

        fun foot(r: RectF, argb: Int) { name?.let { text(it, r, r.height() * 0.42f, argb, Paint.Align.CENTER, bold = false) } }

        fun shadowText(s: String, r: RectF, size: Float, argb: Int) {
            text(s, RectF(r.left + 0.25f * mm, r.top + 0.25f * mm, r.right + 0.25f * mm, r.bottom + 0.25f * mm), size, 0xB0000000.toInt(), italic = true)
            text(s, r, size, argb, italic = true)
        }

        /** The small console name in the top right corner of a Super Famicom sticker. */
        fun corner(s: String) {
            val r = at(0.6f, 0.02f, 0.965f, 0.13f)
            for (a in 0 until 8) {
                val x = 0.2f * mm * kotlin.math.cos(a * 0.7854f); val y = 0.2f * mm * kotlin.math.sin(a * 0.7854f)
                text(s, RectF(r.left + x, r.top + y, r.right + x, r.bottom + y), 3f * mm, 0x8C000000.toInt(), Paint.Align.RIGHT)
            }
            text(s, r, 3f * mm, WHITE, Paint.Align.RIGHT)
        }

        /** Picture the sticker's full height between two printed borders with the upright rows (44.1 x 39.3 mm bed; borders 10.5 %). */
        fun gameBoy() {
            val tone = GeneratedLabels.edgeColour(cover)
            val g = CaseInside.mix(tone, 0xFFB9BABD.toInt(), 0.35f)
            flat(g)
            art(at(0.105f, 0f, 0.895f, 1f))
            val argb = if (GeneratedLabels.lum(g) > 140) 0xFF26262A.toInt() else 0xFFF1F1F3.toInt()
            (code ?: name?.uppercase())?.let { upright(it, at(0f, 0f, 0.105f, 1f), 1.35f * mm, argb, up = false) }
            upright("THIS SIDE OUT", at(0.895f, 0f, 1f, 1f), 1.35f * mm, argb, up = true)
        }

        /** Black, the picture at 14.7 - 70.7 %, the column on the right with its red rows. */
        fun snes() {
            flat(0xFF0D0D0F.toInt())
            art(at(0.147f, 0.03f, 0.707f, 0.93f))
            flat(0xFFB9201F.toInt(), at(0.722f, 0.03f, 0.985f, 0.07f))
            p.color = 0xFF3A3A3E.toInt(); p.strokeWidth = 0.16f * mm
            val g = at(0.80f, 0.22f, 0.955f, 0.62f)
            for (i in 0..10) { val y = g.top + g.height() * i / 10f; c.drawLine(g.left, y, g.right, y, p) }
            p.color = BLACK
            text("SUPER NINTENDO", at(0.722f, 0.74f, 0.985f, 0.93f), H * 0.2f, 0xFFD8262A.toInt(), Paint.Align.LEFT, italic = true)
            p.color = 0xFF7468B8.toInt()
            c.drawPath(Path().apply { val t = at(0.045f, 0.2f, 0.085f, 0.25f); moveTo(t.left, t.top); lineTo(t.right, t.top); lineTo(t.centerX(), t.bottom); close() }, p)
            p.color = BLACK
            name?.let { GeneratedLabels.typeset(c, it.uppercase(), at(0.02f, 0.6f, 0.14f, 0.94f), 1.7f * mm, 0.4f * mm, 0xFFD0D0D4.toInt(), 5, Layout.Alignment.ALIGN_NORMAL) }
        }

        /** Silver paper, the console's row on top, the picture in its rounded frame below. */
        fun famicom() {
            flat(0xFFC9CDD1.toInt())
            text("FAMILY COMPUTER", at(0.42f, 0.015f, 0.965f, 0.135f), 3.6f * mm, 0xFF2C3038.toInt(), Paint.Align.RIGHT)
            code?.let { text(it, at(0.035f, 0.015f, 0.4f, 0.135f), 2.6f * mm, 0xFF2C3038.toInt()) }
            val r = at(0.022f, 0.145f, 0.978f, 0.955f)
            c.save(); c.clipPath(Path().apply { addRoundRect(r, 1.6f * mm, 1.6f * mm, Path.Direction.CW) })
            art(r, RectF(0.06f, 0.1f, 0.6f, 0.7f)); c.restore()
        }

        /** Three rows between white lines: the system, the game's name large, a foot. No picture on the real ones. */
        fun disk() {
            val tone = GeneratedLabels.vivid(ground(cover)); flat(tone)
            val i = ink(tone)
            flat(0xFFF0F0F2.toInt(), at(0f, 0.24f, 1f, 0.27f)); flat(0xFFF0F0F2.toInt(), at(0f, 0.76f, 1f, 0.79f))
            text("DISK SYSTEM", at(0.05f, 0.02f, 0.95f, 0.23f), H * 0.13f, i, Paint.Align.CENTER)
            val z = at(0.05f, 0.31f, 0.95f, 0.72f)
            parts?.logo?.let { logo(it, z) } ?: nameIn(z, i, lines = 2)
            code?.let { text(it, at(0.05f, 0.8f, 0.95f, 0.98f), H * 0.1f, i, Paint.Align.CENTER) }
        }

        /** Picture to 71 %, under it the black grid with the console's name on a plate. */
        fun genesis() {
            flat(INK)
            val f = at(0f, 0.71f, 1f, 1f)
            grid(f, 0xFF45454C.toInt(), 2.1f * mm)
            art(at(0f, 0f, 1f, 0.71f))
            val plate = at(0.2f, 0.755f, 0.8f, 0.945f)
            p.color = 0xFFE7E7EA.toInt(); c.drawRoundRect(plate, plate.height() * 0.45f, plate.height() * 0.45f, p)
            p.color = INK; val q = RectF(plate.left + 0.4f * mm, plate.top + 0.4f * mm, plate.right - 0.4f * mm, plate.bottom - 0.4f * mm)
            c.drawRoundRect(q, q.height() * 0.45f, q.height() * 0.45f, p); p.color = BLACK
            text(if (usa(region)) "GENESIS" else "MEGA DRIVE", RectF(q.left + 3f * mm, q.top, q.right - 3f * mm, q.bottom), q.height() * 0.78f, 0xFFF4F4F6.toInt(), Paint.Align.CENTER)
        }

        /** A red strip with a fine grid, the name in white letters with feet at the left, the system small at the right. No picture. */
        fun masterSystem() = strip(0xFFB3262B.toInt(), grid = true)

        fun strip(argb: Int, grid: Boolean) {
            flat(argb); if (grid) grid(RectF(0f, 0f, W, H), 0x38000000, 1.6f * mm)
            val serif = grid
            val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = WHITE; typeface = android.graphics.Typeface.create(if (serif) android.graphics.Typeface.SERIF else android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
            }
            val right = if (grid) at(0.74f, 0f, 0.97f, 1f) else at(1f, 0f, 1f, 1f)
            val r = RectF(0.035f * W, 0f, (if (grid) right.left - 2f * mm else W * 0.965f), H)
            name?.let {
                tp.textSize = H * 0.46f
                val need = tp.measureText(it); if (need > r.width()) tp.textSize *= r.width() / need
                val x = if (grid) r.left else r.centerX() - tp.measureText(it) / 2f
                c.drawText(it, x, r.centerY() - (tp.ascent() + tp.descent()) / 2f, tp)
            }
            if (grid) text(brand.uppercase(), right, H * 0.24f, WHITE, Paint.Align.RIGHT)
        }

        /** Silver, the system's name in red, a rainbow line, the red name bar, the picture 11 - 85 % wide under it. */
        fun atari2600() {
            flat(SILVER)
            text("VIDEO GAME CARTRIDGE", at(0.05f, 0.02f, 0.52f, 0.12f), 2.3f * mm, INK)
            text("ATARI 2600", at(0.55f, 0.015f, 0.95f, 0.125f), 5f * mm, 0xFFC5281F.toInt(), Paint.Align.RIGHT)
            rainbow(at(0f, 0.135f, 1f, 0.15f))
            flat(0xFFC8261D.toInt(), at(0.11f, 0.175f, 0.85f, 0.3f))
            name?.let { text(it.uppercase(), at(0.14f, 0.175f, 0.82f, 0.3f), 6f * mm, WHITE, Paint.Align.CENTER, italic = true) }
            art(at(0.11f, 0.3f, 0.85f, 0.88f), named = false)
        }

        /** Silver, the big blue system name, a rainbow line, the blue name bar, the picture 22 - 80 % wide. */
        fun atari5200() {
            flat(SILVER)
            text("ATARI 5200", at(0.1f, 0.01f, 0.9f, 0.23f), 12f * mm, 0xFF2D6FAE.toInt(), Paint.Align.CENTER)
            rainbow(at(0f, 0.245f, 1f, 0.265f))
            flat(0xFF2D6FAE.toInt(), at(0f, 0.275f, 1f, 0.37f))
            name?.let { text(it.uppercase(), at(0.05f, 0.275f, 0.95f, 0.37f), 5f * mm, WHITE, Paint.Align.CENTER) }
            art(at(0.22f, 0.386f, 0.8f, 0.89f), named = false)
        }

        /** One flat colour, the name in yellow on top, the picture as a small rounded screen in the middle. */
        fun activision() {
            val tone = GeneratedLabels.vivid(ground(cover)); flat(tone)
            nameIn(at(0.08f, 0.06f, 0.92f, 0.26f), 0xFFF3D36A.toInt(), lines = 2)
            val r = at(0.2f, 0.32f, 0.8f, 0.72f)
            c.save(); c.clipPath(Path().apply { addRoundRect(r, 4f * mm, 4f * mm, Path.Direction.CW) }); filled(parts?.scene ?: cover, r); c.restore()
        }

        /** The black row with the system's name down to 22 %, the picture to 84 %, a black foot with the game's name. */
        fun lynx() {
            flat(INK)
            val t = at(0.12f, 0.02f, 0.88f, 0.2f)
            text("LYNX", t, t.height() * 0.95f, 0xFFEFA02B.toInt(), Paint.Align.CENTER)
            art(at(0f, 0.22f, 1f, 0.84f), RectF(0.06f, 0.08f, 0.94f, 0.6f))
            foot(at(0.05f, 0.85f, 0.95f, 0.99f), WHITE)
        }

        /** Black with a white-lined upper box (system, name) and a white lower one. */
        fun coleco() {
            flat(INK)
            val u = at(0.05f, 0.05f, 0.95f, 0.56f); val d = at(0.05f, 0.62f, 0.95f, 0.96f)
            p.style = Paint.Style.STROKE; p.strokeWidth = 0.7f * mm; p.color = WHITE; c.drawRoundRect(u, 3f * mm, 3f * mm, p); p.style = Paint.Style.FILL
            c.save(); c.clipPath(Path().apply { addRoundRect(d, 3f * mm, 3f * mm, Path.Direction.CW) }); art(d, named = false); c.restore()
            text("COLECOVISION", RectF(u.left + 3f * mm, u.top + 1f * mm, u.right - 3f * mm, u.top + u.height() * 0.36f), 6f * mm, WHITE, Paint.Align.CENTER)
            val z = RectF(u.left + 3f * mm, u.top + u.height() * 0.4f, u.right - 3f * mm, u.bottom - 2f * mm)
            parts?.logo?.let { logo(it, z) } ?: nameIn(z, 0xFFE4483C.toInt(), lines = 2)
        }

        /** Black, the name in orange letters on top, the picture under it, the system's name at the foot. */
        fun odyssey() {
            flat(INK)
            nameIn(at(0.07f, 0.03f, 0.93f, 0.2f), 0xFFF08A24.toInt(), align = Layout.Alignment.ALIGN_NORMAL, lines = 2)
            art(at(0.07f, 0.22f, 0.93f, 0.86f), named = false)
            text("ODYSSEY\u00B2", at(0.4f, 0.87f, 0.93f, 0.98f), 5f * mm, 0xFFF08A24.toInt(), Paint.Align.RIGHT)
        }

        private fun usa(r: String?): Boolean = when (r) {
            "USA" -> true; "EUR", "JPN" -> false
            else -> Features.caseRegion.state.value.code.let { it == "US" }
        }
    }

    /** The colour a sticker's printed panel takes from the cover: its edge, or its most common strong colour when the edge is white, black or grey. */
    fun ground(cover: Bitmap): Int {
        val e = GeneratedLabels.edgeColour(cover)
        if (GeneratedLabels.lum(e) in 24..205 && spread(e) >= 40) return e
        val n = HashMap<Int, IntArray>()
        val sx = maxOf(1, cover.width / 40); val sy = maxOf(1, cover.height / 40)
        for (y in 0 until cover.height step sy) for (x in 0 until cover.width step sx) {
            val c = cover.getPixel(x, y); if ((c ushr 24) < 128) continue
            val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255
            if (spread(c) < 48 || GeneratedLabels.lum(c) !in 30..200) continue
            n.getOrPut((r shr 5 shl 6) or (g shr 5 shl 3) or (b shr 5)) { IntArray(4) }.let { it[0]++; it[1] += r; it[2] += g; it[3] += b }
        }
        // (A cover that is nearly all grey keeps its grey.)
        val m = n.values.maxByOrNull { it[0] }?.takeIf { it[0] >= 12 } ?: return e
        return (0xFF shl 24) or (m[1] / m[0] shl 16) or (m[2] / m[0] shl 8) or (m[3] / m[0])
    }

    /** How strong a colour is: its largest channel less its smallest. */
    private fun spread(c: Int): Int {
        val r = (c shr 16) and 255; val g = (c shr 8) and 255; val b = c and 255
        return maxOf(r, g, b) - minOf(r, g, b)
    }

    private fun ink(ground: Int): Int = if (GeneratedLabels.lum(ground) > 150) INK else WHITE

    private val CODED = setOf("gba", "n64", "megadrive_jp")
    private val BLACK = 0xFF000000.toInt()
    private val WHITE = 0xFFF5F5F7.toInt()
    private val INK = 0xFF121214.toInt()
    private val PAPER = 0xFFEFEEE9.toInt()
    private val SILVER = 0xFFBDBEC1.toInt()
}

/** 880 (D843): the logos and wide pictures that could not be loaded in this session: a sticker doesn't wait for them a second time. */
internal object PartsMissing {
    private val failed = java.util.concurrent.ConcurrentHashMap<String, Long>()
    /** 881: forgotten after a while, so a picture that failed without a connection is tried again. */
    const val KEEP_MS = 5 * 60_000L
    fun note(url: String?, load: SoftLoad) { if (load.done) note(url, load.bitmap != null) }
    fun note(url: String?, loaded: Boolean) { if (url != null) { if (loaded) failed.remove(url) else failed[url] = now() } }
    /** [url] could not be loaded a moment ago. */
    fun gone(url: String?): Boolean = url != null && failed[url]?.let { now() - it < KEEP_MS } == true
    /** Nothing more to wait for: there is none, it is here, it failed now or before. */
    fun settled(url: String?, load: SoftLoad): Boolean = url == null || load.done || gone(url)
    private fun now() = System.nanoTime() / 1_000_000
}

/**
 * 873: the logo and background art of the game whose cover is [art], for its cartridge's sticker, and whether the sticker can be printed
 * (they are here, there are none, or a moment has passed). Nothing is loaded while the look is off or the real label is shown.
 */
@androidx.compose.runtime.Composable
internal fun rememberLabelParts(art: Any?, scan: Boolean): Pair<RealLabels.Parts?, Boolean> {
    if (!RealLabels.on || scan) return null to true
    val (logoUrl, sceneUrl) = androidx.compose.runtime.remember(art) {
        (art as? String)?.let { HomeScans.keyOfCover[it] }?.let { HomeScans.labelArt?.invoke(it) } ?: (null to null)
    }
    // (880, D843: a picture that can't be loaded counts as none. It counted as one on its way, so the sticker stood empty for the whole
    // moment, on every visit. One that failed before isn't waited for again; it is still asked for, and printed should it come after all.)
    val logoLoad = rememberSoftLoad(logoUrl, 480, trim = true); val sceneLoad = rememberSoftLoad(sceneUrl, 720)
    val logo = logoLoad.bitmap; val scene = sceneLoad.bitmap
    androidx.compose.runtime.SideEffect { PartsMissing.note(logoUrl, logoLoad); PartsMissing.note(sceneUrl, sceneLoad) }
    val here = PartsMissing.settled(logoUrl, logoLoad) && PartsMissing.settled(sceneUrl, sceneLoad)
    val late by androidx.compose.runtime.produceState(false, art, here) { value = false; if (!here) { kotlinx.coroutines.delay(1500); value = true } }
    val parts = androidx.compose.runtime.remember(logo, scene) { if (logo == null && scene == null) null else RealLabels.Parts(logo, scene) }
    return parts to (here || late)
}
