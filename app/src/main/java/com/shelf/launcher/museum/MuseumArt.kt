package com.shelf.launcher.museum

import com.shelf.launcher.ui.isHardwareBitmap
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** 911: the museum's own pictures (floor, wall, metal, plaques, signs), all made here in code. */
object MuseumArt {
    // ---- materials ----

    private fun hash(x: Int, y: Int, s: Int): Float { var h = x * 374761393 + y * 668265263 + s * 1274126177; h = (h xor (h ushr 13)) * 1103515245; return ((h xor (h ushr 16)) and 0xFFFF) / 65535f }

    /** Soft noise that repeats after [n] cells. */
    private fun noise(x: Float, y: Float, n: Int, s: Int): Float {
        val xi = floor(x).toInt(); val yi = floor(y).toInt()
        val u = (x - xi).let { it * it * (3 - 2 * it) }; val v = (y - yi).let { it * it * (3 - 2 * it) }
        fun h(a: Int, b: Int) = hash(Math.floorMod(a, n), Math.floorMod(b, n), s)
        return (h(xi, yi) * (1 - u) + h(xi + 1, yi) * u) * (1 - v) + (h(xi, yi + 1) * (1 - u) + h(xi + 1, yi + 1) * u) * v
    }

    private fun cloud(u: Float, v: Float, cells: Int, s: Int, octaves: Int = 4): Float {
        var a = 0f; var w = 0.5f; var n = cells; var all = 0f
        repeat(octaves) { a += noise(u * n, v * n, n, s + it) * w; all += w; w *= 0.5f; n *= 2 }
        return a / all
    }

    private inline fun made(size: Int, f: (Float, Float) -> Int): Bitmap {
        val px = IntArray(size * size)
        for (y in 0 until size) for (x in 0 until size) px[y * size + x] = f((x + 0.5f) / size, (y + 0.5f) / size)
        return Bitmap.createBitmap(px, size, size, Bitmap.Config.ARGB_8888)
    }

    private fun grey(v: Float, warm: Float = 0f): Int { val c = (v.coerceIn(0f, 1f) * 255).toInt(); return Color.rgb((c * (1 + warm)).toInt().coerceIn(0, 255), c, (c * (1 - warm)).toInt().coerceIn(0, 255)) }

    /** The pictures every room uses, by name. */
    fun material(name: String, full: Boolean): Bitmap? = when (name) {
        "plain" -> made(4) { _, _ -> Color.WHITE }
        "wall" -> made(if (full) 256 else 128) { u, v -> grey(0.90f + 0.08f * cloud(u, v, 8, 3) + 0.05f * (hash((u * 256).toInt(), (v * 256).toInt(), 9) - 0.5f)) }
        "stone" -> made(if (full) 512 else 256) { u, v -> // two by two slabs with thin joints
            val a = (u * 2) % 1f; val b = (v * 2) % 1f; val id = (u * 2).toInt() + 2 * (v * 2).toInt()
            val edge = minOf(minOf(a, 1 - a), minOf(b, 1 - b))
            val c = cloud(u, v, 4, 20 + id, 5); val speck = hash((u * 512).toInt(), (v * 512).toInt(), 5)
            val base = 0.74f + 0.05f * hash(id, 3, 1) + 0.22f * (c - 0.5f) + (if (speck > 0.985f) 0.22f else 0f) - (if (speck < 0.03f) 0.10f else 0f)
            grey(base * (if (edge < 0.0045f) 0.42f else if (edge < 0.008f) 0.8f else 1f))
        }
        "marble" -> made(if (full) 512 else 256) { u, v ->
            val a = (u * 2) % 1f; val b = (v * 2) % 1f; val id = (u * 2).toInt() + 2 * (v * 2).toInt()
            val edge = minOf(minOf(a, 1 - a), minOf(b, 1 - b))
            val warp = cloud(u, v, 3, 40 + id, 5)
            val vein = abs(sin(((u + v * (if (id % 2 == 0) 1 else -1)) * 2 + warp * 3.2f) * PI.toFloat())).pow(0.35f)
            grey((0.72f + 0.26f * vein + 0.05f * (warp - 0.5f)) * (if (edge < 0.004f) 0.6f else 1f), 0.012f)
        }
        "wood" -> made(if (full) 512 else 256) { u, v -> // boards of different lengths
            val row = (v * 12).toInt(); val b = (v * 12) % 1f
            val shift = hash(row, 1, 2); val along = (u + shift) % 1f; val board = (along * 2).toInt(); val a = (along * 2) % 1f
            val tone = hash(row, board, 7)
            val grain = noise(u * 6f, v * 192f, 192, 60 + row % 5) * 0.6f + noise(u * 24f, v * 384f, 384, 70) * 0.4f
            val edge = minOf(minOf(b, 1 - b) / 12f, minOf(a, 1 - a) / 2f)
            grey((0.62f + 0.24f * tone + 0.20f * (grain - 0.5f)) * (if (edge < 0.0022f) 0.45f else 1f), 0.03f)
        }
        "gold" -> metal(Rgb.of(0xFFE09A), Rgb.of(0xB97A22), Rgb.of(0x3A2108), full)
        "silver" -> metal(Rgb.of(0xE6ECF5), Rgb.of(0x77808F), Rgb.of(0x1D222B), full)
        "navy" -> metal(Rgb.of(0x6377A6), Rgb.of(0x2C3754), Rgb.of(0x10141F), full, 0.55f)
        "ink" -> metal(Rgb.of(0x3B4560), Rgb.of(0x151A27), Rgb.of(0x06080D), full, 0.45f)
        "shade" -> made(64) { u, v -> val x = (u - 0.5f) * 2; val y = (v - 0.5f) * 2; val d = maxOf(0f, 1f - (x * x * x * x + y * y * y * y).pow(0.25f) * 0.9f - 0.1f); Color.argb((210 * (1 - exp(-d * 3.2f)) / (1 - exp(-2.9f))).toInt().coerceIn(0, 255), 0, 0, 0) }
        "glass" -> made(64) { u, v ->
            val e = minOf(minOf(u, 1 - u), minOf(v, 1 - v)); val streak = exp(-((u + v * 0.55f - 0.62f) * 9f).pow(2)) * 0.10f + exp(-((u + v * 0.55f - 0.84f) * 16f).pow(2)) * 0.06f
            Color.argb(((0.035f + streak + if (e < 0.03f) 0.34f else 0f) * 255).toInt(), 235, 244, 255)
        }
        "beam" -> made(32) { _, v -> val a = ((1 - v).pow(1.6f) * v.coerceAtMost(0.12f) / 0.12f * 255).toInt().coerceIn(0, 255); Color.argb(255, a, a, a) }
        "leaf" -> made(64) { u, v -> val x = (u - 0.5f) * 2; grey(0.62f + 0.3f * (1 - abs(x)) - (if (abs(x) < 0.05f) 0.18f else 0f) + 0.08f * sin((v * 26 + abs(x) * 5))) }
        "voltface" -> voltFace(if (full) 256 else 128)
        else -> null
    }

    /** What a shiny ball would show in a room with a bright panel above and lamps around: looked up by direction. */
    private fun metal(hi: Rgb, mid: Rgb, low: Rgb, full: Boolean, shine: Float = 1f): Bitmap = made(if (full) 128 else 64) { u, v ->
        val x = u * 2 - 1; val y = 1 - v * 2; val r2 = x * x + y * y
        val z = sqrt((1 - r2).coerceAtLeast(0f))
        // The picture is read upwards (GL), see MuseumShaders: y = up.
        fun bump(cx: Float, cy: Float, w: Float) = exp(-((x - cx) * (x - cx) + (y - cy) * (y - cy)) / (w * w))
        val band = exp(-((y - 0.42f) * 4.2f).pow(2)) * 0.55f * (0.65f + 0.35f * z)
        val ground = exp(-((y + 0.55f) * 3.4f).pow(2)) * 0.22f
        // Lit from above and a little from the front, darker towards the rim where it shows the far walls.
        val l = ((0.30f + 0.30f * y + 0.34f * z * z) + band * 0.8f + ground - 0.10f * (1 - z)).coerceIn(0f, 1f)
        fun mix(a: Float, b: Float, k: Float) = a + (b - a) * k
        val spec = (bump(-0.34f, 0.52f, 0.16f) + bump(0.46f, 0.38f, 0.12f) * 0.7f) * shine
        fun ch(h: Float, m: Float, o: Float): Int { val c = if (l < 0.45f) mix(o, m, l / 0.45f) else mix(m, h, (l - 0.45f) / 0.55f); return ((c + spec * 0.85f).coerceIn(0f, 1f) * 255).toInt() }
        Color.rgb(ch(hi.r, mid.r, low.r), ch(hi.g, mid.g, low.g), ch(hi.b, mid.b, low.b))
    }

    /** Volt's front: a dark glass with two lit eyes and a smile, and the charge below it. */
    private fun voltFace(px: Int): Bitmap {
        val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888); val c = Canvas(b); val u = px / 100f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.drawColor(Color.rgb(44, 55, 84))
        p.color = Color.rgb(10, 13, 20); c.drawRoundRect(RectF(3 * u, 4 * u, 97 * u, 60 * u), 22 * u, 24 * u, p)
        val lit = Color.rgb(255, 196, 92)
        p.color = lit
        listOf(30f, 70f).forEach { x -> c.drawRoundRect(RectF((x - 6.5f) * u, 17 * u, (x + 6.5f) * u, 39 * u), 6.5f * u, 8 * u, p) }
        p.style = Paint.Style.STROKE; p.strokeWidth = 4.2f * u; p.strokeCap = Paint.Cap.ROUND
        c.drawArc(RectF(39 * u, 34 * u, 61 * u, 51 * u), 20f, 140f, false, p)
        p.style = Paint.Style.FILL
        p.color = Color.rgb(14, 18, 28); c.drawRoundRect(RectF(6 * u, 68 * u, 94 * u, 97 * u), 12 * u, 11 * u, p)
        p.color = lit; c.drawRoundRect(RectF(10 * u, 72 * u, 78 * u, 93 * u), 9 * u, 8 * u, p)
        p.color = Color.WHITE
        c.drawPath(android.graphics.Path().apply { moveTo(53 * u, 73 * u); lineTo(40 * u, 84 * u); lineTo(49 * u, 84 * u); lineTo(45 * u, 92 * u); lineTo(59 * u, 81 * u); lineTo(50 * u, 81 * u); close() }, p)
        return b
    }

    // ---- words ----

    private fun face(bold: Boolean) = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
    private val serif: Typeface get() = Typeface.create("serif", Typeface.BOLD)

    /** The largest size at which [text] fits in [w] x [h] in at most [lines] lines; the whole text always (rule 11): smaller, never cut. */
    private fun fit(text: String, face: Typeface, colour: Int, w: Int, h: Float, biggest: Float, lines: Int, align: Layout.Alignment, spacing: Float = 0f): StaticLayout {
        var size = biggest
        while (true) {
            val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = face; color = colour; textSize = size; letterSpacing = spacing }
            val l = StaticLayout.Builder.obtain(text, 0, text.length, p, w).setAlignment(align).setIncludePad(false).setLineSpacing(0f, 0.98f).build()
            val whole = text.split(' ').all { p.measureText(it) <= w }
            if ((l.lineCount <= lines && l.height <= h && whole) || size < 9f) return l
            size *= 0.94f
        }
    }

    private fun Canvas.put(l: StaticLayout, x: Float, y: Float) { save(); translate(x, y); l.draw(this); restore() }

    /** The plaque under a picture: the game, its console, the day and where it was won. 512 x 160. */
    fun plaque(e: Exhibit, full: Boolean): Bitmap {
        val k = if (full) 2 else 1
        val w = 512 * k; val h = 160 * k
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b)
        c.drawColor(Color.rgb(20, 23, 33))
        val pad = 20 * k; val inner = w - pad * 2
        val title = fit(com.shelf.launcher.ui.gameDisplayName(e.title), face(true), Color.rgb(247, 240, 224), inner, 74f * k, 38f * k, 2, Layout.Alignment.ALIGN_NORMAL)
        // (956: the day is engraved in the frame; the gold line then says where and how many.)
        val onFrame = e.engraved?.second != null
        val when_ = fit(if (onFrame) e.small else e.line, face(true), Color.rgb(233, 194, 122), inner, 30f * k, 25f * k, 1, Layout.Alignment.ALIGN_NORMAL)
        val sub = fit(if (onFrame) "" else e.small, face(false), Color.rgb(176, 184, 202), inner, 26f * k, 21f * k, 1, Layout.Alignment.ALIGN_NORMAL)
        val all = title.height + when_.height + (if (onFrame) 0 else sub.height + 4 * k) + 6f * k
        var y = (h - all) / 2
        c.put(title, pad.toFloat(), y); y += title.height + 6 * k
        c.put(when_, pad.toFloat(), y); y += when_.height + 4 * k
        c.put(sub, pad.toFloat(), y)
        return b
    }

    /** 956 (owner's wish): the day a game was mastered, engraved in a gold plate that sits in its frame. 512 x 112: the words above, the day under them. */
    fun engraved(words: String, day: String?, full: Boolean): Bitmap {
        val k = if (full) 2f else 1f
        val b = Bitmap.createBitmap((512 * k).toInt(), (112 * k).toInt(), Bitmap.Config.ARGB_8888); val c = Canvas(b); c.scale(k, k)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = android.graphics.LinearGradient(0f, 0f, 0f, 112f, intArrayOf(Color.rgb(255, 232, 170), Color.rgb(226, 178, 92), Color.rgb(206, 152, 66), Color.rgb(232, 190, 108)), floatArrayOf(0f, 0.42f, 0.72f, 1f), Shader.TileMode.CLAMP)
        c.drawPaint(p); p.shader = null
        // Brushed along its length, and a light edge cut all around.
        var y = 0.5f
        while (y < 112f) { p.color = if (hash(y.toInt(), 5, 3) > 0.5f) Color.argb(16, 255, 250, 225) else Color.argb(14, 90, 52, 10); c.drawRect(0f, y, 512f, y + 1f, p); y += 1f }
        p.style = Paint.Style.STROKE; p.strokeWidth = 3f; p.color = Color.argb(120, 110, 66, 16); c.drawRoundRect(RectF(8f, 8f, 504f, 104f), 8f, 8f, p)
        p.strokeWidth = 1.5f; p.color = Color.argb(150, 255, 244, 208); c.drawRoundRect(RectF(9.5f, 10f, 505f, 106f), 8f, 8f, p); p.style = Paint.Style.FILL
        // A screw at each end.
        for (x in floatArrayOf(30f, 482f)) {
            p.shader = RadialGradient(x - 2.5f, 53f, 12f, intArrayOf(Color.rgb(255, 240, 196), Color.rgb(176, 120, 44)), null, Shader.TileMode.CLAMP); c.drawCircle(x, 56f, 9f, p); p.shader = null
            p.color = Color.rgb(96, 58, 14); p.strokeWidth = 2.4f; c.drawLine(x - 5f, 60f, x + 5f, 52f, p)
        }
        // Cut into the metal: dark letters with the light caught on their lower edge.
        fun cut(text: String, face: Typeface, h: Float, big: Float, spacing: Float, y: Float) {
            val mid = Layout.Alignment.ALIGN_CENTER
            val dark = fit(text, face, Color.rgb(72, 40, 6), 404, h, big, 1, mid, spacing); val light = fit(text, face, Color.argb(190, 255, 246, 214), 404, h, big, 1, mid, spacing)
            val at = y + (h - dark.height) / 2f
            c.put(light, 54f, at + 1.6f); c.put(dark, 54f, at)
        }
        if (day == null) cut(words.uppercase(), serif, 72f, 52f, 0.12f, 20f) else { cut(words.uppercase(), face(true), 27f, 24f, 0.22f, 15f); cut(day, serif, 54f, 46f, 0.01f, 43f) }
        return b
    }

    /** A name over a door: big letters, a smaller line under it. 1024 x 128, clear background. */
    fun sign(text: String, line: String?, colour: Long, full: Boolean, w: Int = 1024, h: Int = 128): Bitmap {
        val k = if (full) 1f else 0.5f
        val b = Bitmap.createBitmap((w * k).toInt(), (h * k).toInt(), Bitmap.Config.ARGB_8888); val c = Canvas(b); c.scale(k, k)
        val room = if (line.isNullOrBlank()) h * 0.9f else h * 0.62f
        val a = fit(text.uppercase(), serif, colour.toInt(), w - 16, room, h * 0.62f, 1, Layout.Alignment.ALIGN_CENTER, 0.12f)
        val s = line?.takeIf { it.isNotBlank() }?.let { fit(it, face(true), (colour.toInt() and 0xFFFFFF) or (0xE8 shl 24), w - 16, h * 0.36f, h * 0.30f, 1, Layout.Alignment.ALIGN_CENTER, 0.02f) }
        val y = (h - a.height - (s?.height ?: 0)) / 2f
        c.put(a, 8f, y); s?.let { c.put(it, 8f, y + a.height) }
        return b
    }

    /** Words on the entrance's side walls: a small heading, one big line, and a few sentences. 1024 x 512, clear background. */
    fun wallText(head: String, big: String, lines: List<String>, colour: Long, soft: Int, full: Boolean): Bitmap {
        val k = if (full) 1f else 0.5f
        val b = Bitmap.createBitmap((1024 * k).toInt(), (512 * k).toInt(), Bitmap.Config.ARGB_8888); val c = Canvas(b); c.scale(k, k)
        val mid = Layout.Alignment.ALIGN_CENTER
        val a = fit(head.uppercase(), face(true), (colour.toInt() and 0xFFFFFF) or (0xC8 shl 24), 1000, 50f, 30f, 1, mid, 0.18f)
        val m = fit(big, serif, colour.toInt(), 1000, 170f, 92f, 2, mid)
        val l = lines.map { fit(it, face(false), soft, 1000, 90f, 34f, 2, mid) }
        val gap = 12f
        var y = (512 - a.height - m.height - l.sumOf { it.height } - gap * (l.size + 1)) / 2f
        c.put(a, 12f, y); y += a.height + gap
        c.put(m, 12f, y); y += m.height + gap
        l.forEach { c.put(it, 12f, y); y += it.height + gap }
        return b
    }

    /** A cover (or the small icon) on a square sheet of [px]: the renderer wants sides of 2^n, the frame stretches it back to its own shape. */
    fun square(src: Bitmap, px: Int): Bitmap {
        val soft = if (src.isHardwareBitmap()) src.copy(Bitmap.Config.ARGB_8888, false) else src
        val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(Color.rgb(14, 16, 22))
        // (Halved step by step first: a big cover read straight down to 256 flickers.)
        var s = soft
        while (s.width > px * 2 && s.height > px * 2) s = Bitmap.createScaledBitmap(s, s.width / 2, s.height / 2, true)
        c.drawBitmap(s, null, RectF(0f, 0f, px.toFloat(), px.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
        return b
    }

    /** 955: a console's picture (cut out, clear around) on a soft light ground, three to two. */
    fun onLight(src: Bitmap): Bitmap {
        val soft = if (src.isHardwareBitmap()) src.copy(Bitmap.Config.ARGB_8888, false) else src
        val b = Bitmap.createBitmap(600, 400, Bitmap.Config.ARGB_8888); val c = Canvas(b); val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(300f, 170f, 400f, intArrayOf(Color.rgb(250, 247, 240), Color.rgb(203, 200, 196)), null, Shader.TileMode.CLAMP); c.drawPaint(p)
        p.shader = RadialGradient(300f, 0f, 200f, intArrayOf(Color.argb(70, 30, 28, 34), Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        c.save(); c.translate(0f, 345f); c.scale(1f, 0.11f); c.drawRect(60f, -200f, 540f, 200f, p); c.restore(); p.shader = null
        val k = minOf(520f / soft.width, 330f / soft.height); val w = soft.width * k; val h = soft.height * k
        c.drawBitmap(soft, null, RectF(300 - w / 2, 200 - h / 2, 300 + w / 2, 200 + h / 2), p)
        return b
    }

    /** For a game without any picture: its name on a dark sheet (three to four). */
    fun nameSheet(e: Exhibit): Bitmap {
        val b = Bitmap.createBitmap(384, 512, Bitmap.Config.ARGB_8888); val c = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = RadialGradient(192f, 180f, 420f, intArrayOf(Color.rgb(52, 62, 92), Color.rgb(16, 19, 30)), null, Shader.TileMode.CLAMP); c.drawPaint(p)
        val t = fit(com.shelf.launcher.ui.gameDisplayName(e.title), face(true), Color.rgb(247, 240, 224), 328, 330f, 58f, 5, Layout.Alignment.ALIGN_CENTER)
        c.put(t, 28f, (440 - t.height) / 2f)
        val s = fit(e.console, face(false), Color.rgb(233, 194, 122), 328, 40f, 26f, 1, Layout.Alignment.ALIGN_CENTER); c.put(s, 28f, 446f)
        return b
    }
}
