package com.shelf.launcher.museum

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

/** 957: where every game's side or cover lies in one big picture: one picture for the whole room instead of hundreds. */
class ShelfSheet(plan: GameRoomPlan, private val side: Int) {
    private val cells: List<Rect>
    val atlas: Atlas
    init {
        // As tall as it can be with every game in the picture.
        val games = plan.games.take(plan.places.size); val most = games.maxOfOrNull { it.hMm } ?: 190f
        fun lay(tall: Float): List<Rect>? {
            val out = ArrayList<Rect>(games.size); var x = 0; var y = 0; val row = tall.toInt() + 2
            for (g in games) {
                val k = tall / most; val w = ((if (plan.fronts) g.wMm else g.tMm) * k).toInt().coerceAtLeast(4); val h = (g.hMm * k).toInt().coerceAtLeast(4)
                if (x + w + 2 > side) { x = 0; y += row }
                if (y + row > side) return null
                out += Rect(x + 1, y + 1, x + 1 + w, y + 1 + h); x += w + 2
            }
            return out
        }
        var tall = if (plan.fronts) 420f else 512f
        var got = lay(tall)
        while (got == null && tall > 24f) { tall *= 0.93f; got = lay(tall) }
        cells = got ?: games.map { Rect(0, 0, 4, 4) }
        // (Half a dot inside: the neighbour's colour doesn't shine in.)
        atlas = Atlas(cells.map { floatArrayOf((it.left + 0.5f) / side, (it.top + 0.5f) / side, (it.right - 0.5f) / side, (it.bottom - 0.5f) / side) })
    }
    fun cell(i: Int) = cells[i]

    private val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    val picture: Bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
    private val canvas = Canvas(picture)

    /** Puts game [i]'s picture in its place, one dot over its edge on every side. */
    fun put(i: Int, b: Bitmap) { val c = cells[i]; val from = if (b.height > c.height() * 2) half(b, c) else b; canvas.drawBitmap(from, null, Rect(c.left - 1, c.top - 1, c.right + 1, c.bottom + 1), paint); if (from !== b) from.recycle() }
    fun fill(i: Int, colour: Int) { val c = cells[i]; paint.color = colour; canvas.drawRect(RectF(c.left - 1f, c.top - 1f, c.right + 1f, c.bottom + 1f), paint); paint.color = Color.BLACK }

    /** (Much smaller in one go loses lines: halved first.) */
    private fun half(b: Bitmap, c: Rect): Bitmap {
        var n = b; while (n.height > c.height() * 2 && n.width > 8) { val m = Bitmap.createScaledBitmap(n, (n.width / 2).coerceAtLeast(1), (n.height / 2).coerceAtLeast(1), true); if (n !== b) n.recycle(); n = m }
        return n
    }
}

/** 957: what the TV shows, and the plain pictures of a game that has none. */
object GameRoomArt {
    /** A cover [aspect] wide for 1 tall: the picture cut to it, in the colour of the case round its edge. Without a picture: its name on that colour. */
    fun front(title: String, cover: Bitmap?, aspect: Float, edge: Int, rim: Float, tall: Int): Bitmap {
        val w = (tall * aspect).toInt().coerceAtLeast(8); val b = Bitmap.createBitmap(w, tall, Bitmap.Config.ARGB_8888); val c = Canvas(b)
        c.drawColor(edge); val r = rim * tall; val box = RectF(r, r, w - r, tall - r); val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        if (cover != null) {
            val a = box.width() / box.height(); val own = cover.width.toFloat() / cover.height
            val sw = if (own > a) (cover.height * a).toInt() else cover.width; val sh = if (own > a) cover.height else (cover.width / a).toInt()
            c.drawBitmap(cover, Rect((cover.width - sw) / 2, (cover.height - sh) / 2, (cover.width + sw) / 2, (cover.height + sh) / 2), box, p)
        } else {
            p.shader = LinearGradient(0f, 0f, 0f, tall.toFloat(), 0xFF39415A.toInt(), 0xFF1B2030.toInt(), Shader.TileMode.CLAMP); c.drawRect(box, p); p.shader = null
            words(c, title, box, Color.WHITE, tall * 0.085f)
        }
        // A light edge where the case catches it.
        p.style = Paint.Style.STROKE; p.strokeWidth = (tall * 0.004f).coerceAtLeast(1f); p.color = Color.argb(70, 255, 255, 255); c.drawRect(box, p)
        return b
    }

    /** The whole name, smaller until it fits. */
    fun words(c: Canvas, text: String, box: RectF, colour: Int, size: Float) {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = colour; typeface = Typeface.DEFAULT_BOLD; textSize = size }
        val w = (box.width() * 0.84f).toInt().coerceAtLeast(1)
        fun lay() = StaticLayout.Builder.obtain(text, 0, text.length, p, w).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).build()
        var l = lay()
        while ((l.height > box.height() * 0.8f || text.split(' ').any { p.measureText(it) > w }) && p.textSize > 7f) { p.textSize *= 0.92f; l = lay() }
        c.save(); c.translate(box.centerX() - w / 2f, box.centerY() - l.height / 2f); l.draw(c); c.restore()
    }

    /**
     * The TV's picture: [shot] (the game's own screenshot) filling it, else the console's [logo] in the middle of its colour. [tube]: fine
     * lines and a darker rim, as on glass.
     */
    fun screen(shot: Bitmap?, logo: Bitmap?, name: String, colour: Int, tube: Boolean, full: Boolean): Bitmap {
        val w = if (full) 1024 else 512; val h = if (full) 512 else 256 // (a power of two: fine from far away as well)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        // (The picture's own shape on the set: 4:3 or 16:9, squeezed into the 2:1 picture it is kept in.)
        val set = if (tube) 4f / 3f else 16f / 9f; val sx = (w.toFloat() / h) / set
        c.save(); c.scale(sx, 1f); val vw = w / sx; val vh = h.toFloat()
        if (shot != null) {
            val own = shot.width.toFloat() / shot.height; val a = vw / vh
            // Whole when its shape is near the set's, else black bars, never pulled wide.
            val k = if (own / a in 0.86f..1.16f) maxOf(vw / shot.width, vh / shot.height) else minOf(vw / shot.width, vh / shot.height)
            c.drawColor(Color.BLACK); val dw = shot.width * k; val dh = shot.height * k
            c.drawBitmap(shot, null, RectF((vw - dw) / 2, (vh - dh) / 2, (vw + dw) / 2, (vh + dh) / 2), p)
        } else {
            val hsv = FloatArray(3); Color.colorToHSV(colour, hsv)
            p.shader = android.graphics.RadialGradient(vw / 2, vh * 0.46f, vw * 0.72f, intArrayOf(Color.HSVToColor(floatArrayOf(hsv[0], hsv[1] * 0.8f, 0.62f)), Color.HSVToColor(floatArrayOf(hsv[0], hsv[1], 0.13f))), null, Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, vw, vh, p); p.shader = null
            if (logo != null) { val k = minOf(vw * 0.62f / logo.width, vh * 0.40f / logo.height); val dw = logo.width * k; val dh = logo.height * k; c.drawBitmap(logo, null, RectF((vw - dw) / 2, (vh - dh) / 2, (vw + dw) / 2, (vh + dh) / 2), p) }
            else words(c, name, RectF(0f, 0f, vw, vh), Color.WHITE, vh * 0.16f)
        }
        c.restore()
        if (tube) {
            p.shader = null; p.color = Color.argb(46, 0, 0, 0); val lines = 120; for (i in 0 until lines) c.drawRect(0f, h * i / lines.toFloat(), w.toFloat(), h * (i + 0.45f) / lines, p)
            p.shader = android.graphics.RadialGradient(w / 2f, h / 2f, w * 0.62f, intArrayOf(0, 0, Color.argb(120, 0, 0, 0)), floatArrayOf(0f, 0.72f, 1f), Shader.TileMode.CLAMP); c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        }
        // The light of the room in the glass.
        p.shader = LinearGradient(0f, 0f, w * 0.45f, h.toFloat(), intArrayOf(Color.argb(30, 255, 255, 255), Color.argb(8, 255, 255, 255), 0), floatArrayOf(0f, 0.5f, 0.52f), Shader.TileMode.CLAMP); c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        return b
    }

    /** The console's name in gold letters for the wall over the TV, six times as wide as high. */
    fun sign(name: String, full: Boolean): Bitmap {
        val w = if (full) 1536 else 768; val h = w / 6; val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b)
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); textAlign = Paint.Align.CENTER; letterSpacing = 0.10f; textSize = h * 0.46f }
        val t = name.uppercase(); while (p.measureText(t) > w * 0.96f && p.textSize > 8f) p.textSize *= 0.95f
        val y = h / 2f - (p.ascent() + p.descent()) / 2
        p.color = Color.argb(150, 0, 0, 0); p.maskFilter = android.graphics.BlurMaskFilter(h * 0.03f, android.graphics.BlurMaskFilter.Blur.NORMAL); c.drawText(t, w / 2f + h * 0.02f, y + h * 0.035f, p); p.maskFilter = null
        p.color = 0xFF6E4A16.toInt(); c.drawText(t, w / 2f, y + h * 0.014f, p)
        p.shader = LinearGradient(0f, y + p.ascent() * 0.8f, 0f, y, intArrayOf(0xFFFFE9AE.toInt(), 0xFFE0AE55.toInt(), 0xFFB98232.toInt()), null, Shader.TileMode.CLAMP); c.drawText(t, w / 2f, y, p)
        return b
    }
}
