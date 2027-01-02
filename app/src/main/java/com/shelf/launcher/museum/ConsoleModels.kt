package com.shelf.launcher.museum

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 957: the consoles on the game rooms' tables, built from their own pieces (assets/museum/consoles.json, made by tools/museum/consoles.py from
 * what was measured: docs/claude/museum/consoles_*.json with the sources and what is an estimate). Real size, no maker's name or emblem.
 */
class ConsoleModel internal constructor(val w: Float, val h: Float, val d: Float, val stand: Boolean, private val turned: Float, private val parts: List<Piece>, private val pad: ConsoleModel?, private val isPad: Boolean = false,
    /** 958: its sculpted version; drawn instead of the pieces. */ val sculpt: Sculpt? = null) {
    /** [k]: b box, r rounded, p plate, c round, e an outline drawn out along [axis], s a box with a sloping top, t a box narrower above. Millimetres. */
    internal class Piece(val k: Char, val a: FloatArray, val colour: Rgb, val axis: Char, val outline: FloatArray?, val front: Float, val back: Float)

    /** On the table at [x],[z] with its foot at [y]; its controller lies beside it. A handheld leans on a little stand. */
    fun build(book: MeshBook, light: RoomLight, x: Float, y: Float, z: Float, full: Boolean) {
        if (sculpt != null) { sculpt.build(book, light, x, y, z, !full); return }
        if (stand) {
            val t = 0.30f; val s = book.of(Look.SOLID, "plain")
            GameRoomMesh.patch(book, x, z, w / 2000f + 0.03f, 0.055f, y + 0.002f, 150)
            Shapes.box(s, x - w / 4000f, y, z - 0.045f, x + w / 4000f, y + 0.014f, z + 0.035f, 1f) { a, b, c, p, q, r -> light.at(a, b, c, p, q, r, Rgb(0.05f, 0.05f, 0.06f), false) }
            Shapes.box(s, x - w / 5000f, y, z - 0.045f, x + w / 5000f, y + h / 1700f, z - 0.035f, 1f) { a, b, c, p, q, r -> light.at(a, b, c, p, q, r, Rgb(0.05f, 0.05f, 0.06f), false) }
            pieces(book, light, Put(x, y + 0.013f, z + 0.004f, 0f, t), full); return
        }
        val beside = if (pad != null) 0.10f.coerceAtMost((1.0f - w / 1000f) / 2 - pad.w / 1000f) else 0f
        val at = x - beside
        GameRoomMesh.patch(book, at, z, w / 2000f + 0.035f, d / 2000f + 0.035f, y + 0.002f, 200)
        pieces(book, light, Put(at, y + 0.001f, z, turned, 0f), full)
        pad?.let { p ->
            val px = at + w / 2000f + p.w / 2000f + 0.05f; val pz = z + 0.09f
            GameRoomMesh.patch(book, px, pz, p.w / 2000f + 0.015f, p.d / 2000f + 0.015f, y + 0.002f, 150)
            p.pieces(book, light, p.Put(px, y + 0.001f, pz, -0.22f, 0f), full)
            // Its lead, loosely back to the console.
            val from = floatArrayOf(px - 0.02f, y + 0.012f, pz - p.d / 2200f); val to = floatArrayOf(at + w / 2600f, y + 0.02f, z + d / 2000f)
            val pts = (0..14).map { i -> val t = i / 14f; val u = 1 - t
                fun b(k: Int, a: Float, c: Float) = u * u * u * from[k] + 3 * u * u * t * a + 3 * u * t * t * c + t * t * t * to[k]
                floatArrayOf(b(0, px - 0.05f, at + w / 2200f), b(1, y + 0.004f, y + 0.004f), b(2, pz - p.d / 1100f - 0.03f, z + d / 2000f + 0.09f)) }
            Shapes.rod(book.of(Look.SOLID, "plain"), pts, 0.0019f, 5) { _, ny, _ -> light.at(px, y, pz, 0f, ny, 0.3f, Rgb(0.05f, 0.05f, 0.055f), false) }
        }
    }

    /** 957: in miniature, [wide] metres at its widest, looking along [nx], [nz]: what stands under the museum's glass for a game without a cover. */
    fun mini(book: MeshBook, light: RoomLight, x: Float, y: Float, z: Float, nx: Float, nz: Float, wide: Float, tall: Float, full: Boolean) {
        if (sculpt != null) { sculpt.mini(book, x, y, z, nx, nz, wide, tall); return }
        val k = minOf(wide / (maxOf(w, if (stand) w else d) / 1000f), tall / (h / 1000f))
        pieces(book, light, Put(x, y, z, kotlin.math.atan2(nx, nz) + 0.35f, if (stand) 0.25f else 0f, k), full)
    }

    /** Where a piece's point (millimetres, x right, y up, z to the back) stands in the room. */
    inner class Put(val x: Float, val y: Float, val z: Float, yaw: Float, lean: Float, val k: Float = 1f) {
        val cy = cos(yaw); val sy = sin(yaw); val cl = cos(lean); val sl = sin(lean)
        fun turn(a: Float, b: Float, c: Float): FloatArray { val b1 = b * cl + c * sl; val c1 = -b * sl + c * cl; return floatArrayOf(a * cy + c1 * sy, b1, -a * sy + c1 * cy) }
        fun at(mx: Float, my: Float, mz: Float): FloatArray { val v = turn((mx - w / 2) / 1000f * k, my / 1000f * k, (d / 2 - mz) / 1000f * k); return floatArrayOf(x + v[0], y + v[1], z + v[2]) }
    }

    private fun pieces(book: MeshBook, light: RoomLight, put: Put, full: Boolean) {
        val m = book.of(Look.SOLID, "plain")
        fun corner(p: FloatArray, nx: Float, ny: Float, nz: Float, c: Rgb): Int { // (a normal in the piece's own directions: z to the back)
            val q = put.at(p[0], p[1], p[2]); val n = put.turn(nx, ny, -nz)
            // A soft shine from the lamp above and in front, so dark plastic has its edges.
            val s = (n[1] * 0.74f + n[2] * 0.67f).coerceAtLeast(0f).pow(22) * 0.085f
            // (The photos they were measured from were lit already: as a colour under the lamps here they are a little darker.)
            return m.corner(q[0], q[1], q[2], 0f, 0f, light.at(q[0], q[1], q[2], n[0], n[1], n[2], Rgb(c.r * PAPER + s, c.g * PAPER + s, c.b * PAPER + s), false))
        }
        parts.forEachIndexed { i, p ->
            // (Pieces that lie on one another stand a hair further out, later ones over earlier ones.)
            val out = 0.05f + i * 0.02f
            val x0 = p.a[0] - out; val y0 = p.a[1] - (if (p.a[1] <= 0f) 0f else out); val z0 = p.a[2] - out; val x1 = p.a[0] + p.a[3] + out; val y1 = p.a[1] + p.a[4] + out; val z1 = p.a[2] + p.a[5] + out
            when (p.k) {
                'c' -> round(x0, y0, z0, x1, y1, z1, p.axis, if (full) 28 else 14) { q, a, b, c -> corner(q, a, b, c, p.colour) }.forEach { t -> m.tri(t[0], t[1], t[2]) }
                'e' -> drawn(p, out) { q, a, b, c -> corner(q, a, b, c, p.colour) }.forEach { t -> m.tri(t[0], t[1], t[2]) }
                else -> {
                    val least = minOf(x1 - x0, y1 - y0, z1 - z0)
                    val r = minOf(if (p.k == 'r') (if (isPad) 13f else 5f) else if (p.k == 'p') 0.25f else 1.4f, least * (if (isPad && p.k == 'r') 0.48f else 0.42f))
                    // Where its top is, and how far its walls lean in.
                    val fit: (FloatArray) -> Unit = { q ->
                        val up = if (y1 > y0) ((q[1] - y0) / (y1 - y0)).coerceIn(0f, 1f) else 0f
                        if (p.k == 's') { val f = p.front + (p.back - p.front) * ((q[2] - z0) / (z1 - z0)).coerceIn(0f, 1f) + out; q[1] = y0 + up * (f - y0) }
                        if (p.k == 't') { val k = 1f + (p.front - 1f) * up; q[0] = (x0 + x1) / 2 + (q[0] - (x0 + x1) / 2) * k; q[2] = (z0 + z1) / 2 + (q[2] - (z0 + z1) / 2) * k }
                    }
                    soft(x0, y0, z0, x1, y1, z1, r, full, if (p.k == 's') (p.back - p.front) / (z1 - z0) else 0f, fit) { q, a, b, c -> corner(q, a, b, c, p.colour) }.forEach { t -> m.tri(t[0], t[1], t[2]) }
                }
            }
        }
    }

    /** A box with its edges rounded by [r]; [slope]: how its top rises to the back. */
    private fun soft(x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, r: Float, full: Boolean, slope: Float, fit: (FloatArray) -> Unit, corner: (FloatArray, Float, Float, Float) -> Int): List<IntArray> {
        val out = ArrayList<IntArray>(); val lo = floatArrayOf(x0, y0, z0); val hi = floatArrayOf(x1, y1, z1)
        fun lines(k: Int): FloatArray { val a = lo[k]; val b = hi[k]; if (r > 4f) { // (a large round edge needs more than one cut)
                val c = if (full) 4 else 2; return FloatArray(c * 2 + 2) { i -> if (i <= c) a + r * (1f - cos(i * PI.toFloat() / 2 / c)).let { v -> if (i == 0) 0f else if (i == c) 1f else v } else b - r * (1f - cos((c * 2 + 1 - i) * PI.toFloat() / 2 / c)).let { v -> if (i == c * 2 + 1) 0f else v } } }
            return if (full && b - a > 60f) floatArrayOf(a, a + r, a + (b - a) / 3, a + (b - a) * 2 / 3, b - r, b) else floatArrayOf(a, a + r, b - r, b) }
        for (ax in 0..2) for (sign in intArrayOf(-1, 1)) {
            val u = (ax + 1) % 3; val v = (ax + 2) % 3; val lu = lines(u); val lv = lines(v)
            val ids = Array(lv.size) { IntArray(lu.size) }
            for (j in lv.indices) for (i in lu.indices) {
                val q = FloatArray(3); q[ax] = if (sign > 0) hi[ax] else lo[ax]; q[u] = lu[i]; q[v] = lv[j]
                val n = FloatArray(3) { k -> q[k] - q[k].coerceIn(lo[k] + r, hi[k] - r) }
                val l = sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]).coerceAtLeast(1e-6f)
                for (k in 0..2) { n[k] /= l; q[k] = q[k].coerceIn(lo[k] + r, hi[k] - r) + n[k] * r }
                if (slope != 0f && n[1] > 0f) { n[2] -= slope * n[1]; val e = sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]); for (k in 0..2) n[k] /= e }
                fit(q); ids[j][i] = corner(q, n[0], n[1], n[2])
            }
            for (j in 0 until lv.size - 1) for (i in 0 until lu.size - 1) { val a = ids[j][i]; val b = ids[j][i + 1]; val c = ids[j + 1][i + 1]; val e = ids[j + 1][i]
                // (Its z runs to the back: seen from outside the corners go round the other way.)
                if (sign < 0) { out += intArrayOf(a, b, c); out += intArrayOf(a, c, e) } else { out += intArrayOf(a, c, b); out += intArrayOf(a, e, c) } }
        }
        return out
    }

    /** A round piece along [axis], its two ends with a small rounded edge. */
    private fun round(x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, axis: Char, n: Int, corner: (FloatArray, Float, Float, Float) -> Int): List<IntArray> {
        val ax = "xyz".indexOf(axis); val u = (ax + 1) % 3; val v = (ax + 2) % 3; val lo = floatArrayOf(x0, y0, z0); val hi = floatArrayOf(x1, y1, z1); val out = ArrayList<IntArray>()
        val cu = (lo[u] + hi[u]) / 2; val cv = (lo[v] + hi[v]) / 2; val ru = (hi[u] - lo[u]) / 2; val rv = (hi[v] - lo[v]) / 2; val r = minOf(1.2f, (hi[ax] - lo[ax]) * 0.45f, ru * 0.3f)
        fun ring(at: Float, k: Float, na: Float, nr: Float) = IntArray(n) { i -> val a = i * 2 * PI.toFloat() / n; val c = cos(a); val s = sin(a); val q = FloatArray(3); q[ax] = at; q[u] = cu + ru * k * c; q[v] = cv + rv * k * s
            val d = FloatArray(3); d[ax] = na; d[u] = nr * c; d[v] = nr * s; corner(q, d[0], d[1], d[2]) }
        fun band(a: IntArray, b: IntArray) { for (i in 0 until n) { val j = (i + 1) % n; out += intArrayOf(a[i], b[j], a[j]); out += intArrayOf(a[i], b[i], b[j]) } }
        val inner = 1f - r / max(ru, 0.01f)
        val low = ring(lo[ax] + r, 1f, 0f, 1f); val high = ring(hi[ax] - r, 1f, 0f, 1f); band(low, high)
        for (end in intArrayOf(-1, 1)) {
            val side = if (end < 0) lo[ax] else hi[ax]; val near = if (end < 0) lo[ax] + r else hi[ax] - r
            val a = ring(near, 1f, end * 0.3f, 0.95f); val b = ring(side, inner, end * 0.95f, 0.3f); val c = ring(side, inner, end.toFloat(), 0f)
            val q = FloatArray(3); q[ax] = side; q[u] = cu; q[v] = cv; val d = FloatArray(3); d[ax] = end.toFloat(); val mid = corner(q, d[0], d[1], d[2])
            if (end > 0) band(a, b) else band(b, a)
            for (i in 0 until n) { val j = (i + 1) % n; out += if (end > 0) intArrayOf(mid, c[j], c[i]) else intArrayOf(mid, c[i], c[j]) }
        }
        return out
    }

    /** An outline drawn out along its axis: x (a side view z, y) or y (a plan x, z). */
    private fun drawn(p: Piece, out: Float, corner: (FloatArray, Float, Float, Float) -> Int): List<IntArray> {
        val o = p.outline!!; val n = o.size / 2; val tris = ArrayList<IntArray>()
        val side = p.axis == 'x'; val from = (if (side) p.a[0] else p.a[1]) - out; val to = (if (side) p.a[0] + p.a[3] else p.a[1] + p.a[4]) + out
        val area = (0 until n).sumOf { i -> val j = (i + 1) % n; (o[i * 2] * o[j * 2 + 1] - o[j * 2] * o[i * 2 + 1]).toDouble() }; val way = if (area > 0) 1f else -1f
        val mx = (0 until n).map { o[it * 2] }.average().toFloat(); val my = (0 until n).map { o[it * 2 + 1] }.average().toFloat()
        fun pt(i: Int, at: Float): FloatArray { val a = o[i * 2] + (if (o[i * 2] > mx) out else -out); val b = o[i * 2 + 1] + (if (o[i * 2 + 1] > my) out else -out); return if (side) floatArrayOf(at, b, a) else floatArrayOf(a, at, b) }
        fun dir(a: Float, b: Float) = if (side) floatArrayOf(0f, b, a) else floatArrayOf(a, 0f, b)
        // The normal of each edge, and softly between two that bend only a little.
        val nx = FloatArray(n); val ny = FloatArray(n)
        for (i in 0 until n) { val j = (i + 1) % n; val a = o[j * 2] - o[i * 2]; val b = o[j * 2 + 1] - o[i * 2 + 1]; val l = sqrt(a * a + b * b).coerceAtLeast(1e-6f); nx[i] = b / l * way; ny[i] = -a / l * way }
        fun at(i: Int, e: Int): FloatArray { val other = if (i == e) (e + n - 1) % n else (e + 1) % n; val s = nx[e] * nx[other] + ny[e] * ny[other] > 0.80f
            val a = if (s) nx[e] + nx[other] else nx[e]; val b = if (s) ny[e] + ny[other] else ny[e]; val l = sqrt(a * a + b * b); return dir(a / l, b / l) }
        // (Which way round a triangle looks out, asked of its own three points.)
        fun face(a: FloatArray, b: FloatArray, c: FloatArray, ia: Int, ib: Int, ic: Int, n3: FloatArray) {
            val e = FloatArray(3) { b[it] - a[it] }; val f = FloatArray(3) { c[it] - a[it] }
            val k = (e[1] * f[2] - e[2] * f[1]) * n3[0] + (e[2] * f[0] - e[0] * f[2]) * n3[1] + (e[0] * f[1] - e[1] * f[0]) * n3[2]
            tris += if (k < 0) intArrayOf(ia, ib, ic) else intArrayOf(ia, ic, ib) // (mirrored by z to the back)
        }
        for (e in 0 until n) { val j = (e + 1) % n; val a = at(e, e); val b = at(j, e); val m = dir(nx[e], ny[e])
            val p0 = pt(e, from); val p1 = pt(e, to); val p2 = pt(j, to); val p3 = pt(j, from)
            val i0 = corner(p0, a[0], a[1], a[2]); val i1 = corner(p1, a[0], a[1], a[2]); val i2 = corner(p2, b[0], b[1], b[2]); val i3 = corner(p3, b[0], b[1], b[2])
            face(p0, p1, p2, i0, i1, i2, m); face(p0, p2, p3, i0, i2, i3, m) }
        // Both ends, cut into triangles ear by ear.
        for (end in intArrayOf(-1, 1)) {
            val d = if (side) floatArrayOf(end.toFloat(), 0f, 0f) else floatArrayOf(0f, end.toFloat(), 0f); val z = if (end < 0) from else to
            val pts = (0 until n).map { pt(it, z) }; val ids = pts.map { corner(it, d[0], d[1], d[2]) }
            ears(o, way).forEach { (a, b, c) -> face(pts[a], pts[b], pts[c], ids[a], ids[b], ids[c], d) }
        }
        return tris
    }

    companion object {
        private const val PAPER = 0.74f

        internal fun ears(o: FloatArray, way: Float): List<Triple<Int, Int, Int>> {
            val left = (0 until o.size / 2).toMutableList(); val out = ArrayList<Triple<Int, Int, Int>>()
            fun cross(a: Int, b: Int, c: Int) = ((o[b * 2] - o[a * 2]) * (o[c * 2 + 1] - o[a * 2 + 1]) - (o[b * 2 + 1] - o[a * 2 + 1]) * (o[c * 2] - o[a * 2])) * way
            while (left.size > 3) {
                val k = left.indices.firstOrNull { i ->
                    val a = left[(i + left.size - 1) % left.size]; val b = left[i]; val c = left[(i + 1) % left.size]
                    cross(a, b, c) > 1e-4f && left.none { q -> q != a && q != b && q != c && cross(a, b, q) >= 0 && cross(b, c, q) >= 0 && cross(c, a, q) >= 0 }
                } ?: left.indices.minByOrNull { i -> abs(cross(left[(i + left.size - 1) % left.size], left[i], left[(i + 1) % left.size])) }!!
                out += Triple(left[(k + left.size - 1) % left.size], left[k], left[(k + 1) % left.size]); left.removeAt(k)
            }
            out += Triple(left[0], left[1], left[2]); return out
        }

        /** 958: one that has only its sculpted version. */
        internal fun of(s: Sculpt) = ConsoleModel(s.w * 1000, s.h * 1000, s.d * 1000, false, 0f, emptyList(), null, sculpt = s)

        internal fun read(o: org.json.JSONObject, pad: Boolean = false, sculpt: Sculpt? = null): ConsoleModel {
            val s = o.getJSONArray("size"); val ps = o.getJSONArray("parts")
            fun floats(a: org.json.JSONArray) = FloatArray(a.length()) { a.getDouble(it).toFloat() }
            return ConsoleModel(s.getDouble(0).toFloat(), s.getDouble(1).toFloat(), s.getDouble(2).toFloat(), o.optBoolean("stand"), o.optDouble("turn", 0.0).toFloat(), (0 until ps.length()).map { i ->
                val p = ps.getJSONObject(i); val c = p.getString("c").toInt(16); val top = p.optJSONArray("top")?.let { floats(it) }
                Piece(p.getString("k")[0], floats(p.getJSONArray("a")), Rgb.of(c.toLong()), p.optString("axis", "y").ifEmpty { "y" }[0], p.optJSONArray("o")?.let { floats(it) }, top?.get(0) ?: p.optDouble("taper", 1.0).toFloat(), top?.get(1) ?: 1f)
            }, o.optJSONObject("pad")?.let { read(it, true) }, pad, sculpt)
        }
    }
}

object ConsoleModels {
    /** Which of the built consoles stands for a [platform] of the library. */
    private val of = mapOf(
        "NES" to "nes", "FDS" to "famicom", "SNES" to "snes", "N64" to "n64", "N64DD" to "n64dd", "GameCube" to "gamecube", "Wii" to "wii", "WiiU" to "wiiu", "Switch" to "switch", "Switch2" to "switch2",
        "GB" to "gameboy", "GBC" to "gbc", "GBA" to "gba", "NDS" to "nds", "3DS" to "3ds", "VirtualBoy" to "virtualboy", "PS1" to "psx", "PS2" to "ps2", "PS3" to "ps3", "PS4" to "ps4", "PS5" to "ps5", "PSP" to "psp", "PSVita" to "psvita",
        "Xbox" to "xbox", "Xbox360" to "xbox360", "XboxOne" to "xboxone", "XboxSeries" to "xboxseries_x", "Genesis" to "genesis", "MegaDrive" to "genesis", "SegaCD" to "segacd", "32X" to "sega32x", "MasterSystem" to "mastersystem",
        "GameGear" to "gamegear", "Saturn" to "saturn", "Dreamcast" to "dreamcast", "Atari2600" to "atari2600", "Atari5200" to "atari5200", "Atari7800" to "atari7800", "Jaguar" to "jaguar", "Lynx" to "lynx",
        "PCEngine" to "pcengine", "PCEngineCD" to "pcenginecd", "TG16" to "tg16", "NeoGeo" to "neogeo", "NeoGeoCD" to "neogeocd", "NeoGeoPocket" to "ngp", "WonderSwan" to "wonderswan", "ColecoVision" to "colecovision", "Intellivision" to "intellivision", "3DO" to "3do", "Vectrex" to "vectrex",
        "C64" to "c64", "Amiga" to "amiga", "MSX" to "msx", "Arcade" to "arcade", "Naomi" to "naomi", "Atomiswave" to "atomiswave", "PokemonMini" to "pokemini",
        "Steam" to "pc", "PC" to "pc", "Windows" to "pc", "DOS" to "pc", "Android" to "android"
    )
    private var all: org.json.JSONObject? = null

    /** Only for before / after pictures: false = the simple ones of 957. */
    internal var sculpted = true

    fun name(platform: String): String? = of[platform]

    /** Null: this console hasn't been built (its picture stands on the table instead). */
    fun of(platform: String, assets: android.content.res.AssetManager): ConsoleModel? {
        val n = of[platform] ?: return null
        val a = all ?: runCatching { org.json.JSONObject(assets.open("museum/consoles.json").bufferedReader().use { it.readText() }) }.getOrNull()?.also { all = it } ?: return null
        val s = if (sculpted) Sculpt.of(n, assets) else null
        return a.optJSONObject(n)?.let { ConsoleModel.read(it, sculpt = s) } ?: s?.let { ConsoleModel.of(it) }
    }
}
