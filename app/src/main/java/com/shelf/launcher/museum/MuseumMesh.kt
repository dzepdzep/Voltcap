package com.shelf.launcher.museum

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/** How a piece is drawn (MuseumShaders). */
enum class Look {
    /** A picture times the light baked into its corners. */
    SOLID,
    /** 958: a sculpted console: its light baked into its own picture, its shine worked out live. */
    MODEL,
    /** Shiny: the light comes from a small picture of a lit room, looked up by which way the surface looks. */
    METAL,
    /** The floor: like SOLID, but a little see-through so the room mirrored under it shows. */
    FLOOR,
    /** Painted over what is there: glass, shadows on the floor. */
    BLEND,
    /** Added to what is there: light in the air. */
    GLOW
}

/** One draw: 24 bytes a corner (place 3 floats, picture place 2 floats, colour or direction 4 bytes) and triangles. */
class Mesh(val look: Look, val tex: String, val corners: ByteBuffer, val index: ShortArray, /** Where it stands (a 4 x 4, column by column); null = its corners are in the room already. */ val place: FloatArray? = null) { val count get() = corners.capacity() / STRIDE; companion object { const val STRIDE = 24; /** Behind a picture's name: its second one, the fine surface. */ const val FINE = "+" }
    /** The same piece with its room turned a quarter round. */
    fun turned(t: Turn?): Mesh = if (t == null || place == null) this else Mesh(look, tex, corners, index, FloatArray(16) { i -> val c = i / 4 * 4; val w = if (c == 12) 1f else 0f
        when (i - c) { 0 -> t.x(place[c], place[c + 2]) - (1 - w) * t.x(0f, 0f); 2 -> t.z(place[c], place[c + 2]) - (1 - w) * t.z(0f, 0f); else -> place[i] } })
}

/** Collects the pieces of one room by how they look and which picture they wear. */
class MeshBook {
    private val open = LinkedHashMap<Pair<Look, String>, MeshBuilder>()
    private val full = ArrayList<MeshBuilder>()
    private val made = ArrayList<Mesh>()

    /** 958: a finished piece, set down as it is. */
    fun add(m: Mesh) { made += m }

    fun of(look: Look, tex: String): MeshBuilder {
        val k = look to tex
        val b = open[k]
        // (A list of triangles can't count past 65535 corners.)
        if (b != null && b.size > 56_000) { full += b; open.remove(k) }
        return open.getOrPut(k) { MeshBuilder(look, tex) }
    }

    /** [turn]: everything turned a quarter round into a wing, its light with it. */
    fun build(turn: Turn? = null): List<Mesh> = ((full + open.values.filter { it.size > 0 }).map { it.build(turn) } + made.map { it.turned(turn) }).sortedBy { it.look.ordinal }
}

class MeshBuilder(private val look: Look, private val tex: String) {
    private var f = FloatArray(1024)
    private var c = IntArray(256)
    private var ix = IntArray(1024)
    var size = 0; private set
    private var tris = 0

    fun corner(x: Float, y: Float, z: Float, u: Float, v: Float, colour: Int): Int {
        if ((size + 1) * 5 > f.size) f = f.copyOf(f.size * 2)
        if (size + 1 > c.size) c = c.copyOf(c.size * 2)
        val o = size * 5
        f[o] = x; f[o + 1] = y; f[o + 2] = z; f[o + 3] = u; f[o + 4] = v; c[size] = colour
        return size++
    }

    fun tri(a: Int, b: Int, d: Int) {
        if (tris + 3 > ix.size) ix = ix.copyOf(ix.size * 2)
        ix[tris++] = a; ix[tris++] = b; ix[tris++] = d
    }

    /** How bright a corner is. */
    fun tone(i: Int): Int = c[i].let { (it and 255) + (it shr 8 and 255) + (it shr 16 and 255) }

    fun quad(a: Int, b: Int, d: Int, e: Int) { tri(a, b, d); tri(a, d, e) }

    fun build(turn: Turn? = null): Mesh {
        if (turn != null) for (i in 0 until size) {
            val o = i * 5; val x = f[o]; val z = f[o + 2]
            f[o] = turn.x(x, z); f[o + 2] = turn.z(x, z)
            // (A shiny corner's colour is the way it looks.)
            if (look == Look.METAL) c[i].let { v ->
                val r = v and 255; val b = v shr 16 and 255
                c[i] = (v and 0xFF00FF00.toInt()) or (if (turn == Turn.WEST) b else 255 - b) or ((if (turn == Turn.WEST) 255 - r else r) shl 16)
            }
        }
        val buf = ByteBuffer.allocateDirect(size * Mesh.STRIDE).order(ByteOrder.nativeOrder())
        for (i in 0 until size) {
            for (k in 0 until 5) buf.putFloat(f[i * 5 + k])
            val v = c[i]; buf.put((v and 255).toByte()); buf.put((v shr 8 and 255).toByte()); buf.put((v shr 16 and 255).toByte()); buf.put((v ushr 24).toByte())
        }
        buf.position(0)
        return Mesh(look, tex, buf, ShortArray(tris) { ix[it].toShort() })
    }
}

/** A colour with its own numbers (0..1, may be brighter than 1 as light). */
class Rgb(val r: Float, val g: Float, val b: Float) {
    operator fun times(k: Float) = Rgb(r * k, g * k, b * k)
    companion object { fun of(hex: Long) = Rgb((hex shr 16 and 255) / 255f, (hex shr 8 and 255) / 255f, (hex and 255) / 255f) }
}

/** A lamp on the ceiling's rail, aimed at a spot. */
class Spot(val x: Float, val y: Float, val z: Float, tx: Float, ty: Float, tz: Float, val colour: Rgb, val power: Float, wide: Float = 30f, soft: Float = 16f) {
    val dx: Float; val dy: Float; val dz: Float
    val inner = cos(((wide - soft).coerceAtLeast(1f)) * PI.toFloat() / 180f); val outer = cos(wide * PI.toFloat() / 180f)
    init { val l = sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y) + (tz - z) * (tz - z)); dx = (tx - x) / l; dy = (ty - y) / l; dz = (tz - z) / l }
}

/**
 * 911: the light of one room, worked out once per corner when the room is built ("baked"), so a weak handheld pays nothing for it: soft
 * light from the ceiling panel, the lamps' pools, and darker corners where walls meet.
 */
class RoomLight(private val room: Room, private val low: Rgb, private val panel: Rgb, private val spots: List<Spot>) {
    private val o = FloatArray(3)

    /** The colour of a corner of [albedo] at a place, looking along the normal. Packed for [MeshBuilder]; half = as bright as the picture. */
    fun at(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float, albedo: Rgb, corners: Boolean = true, alpha: Int = 255): Int {
        val f = room.floor
        // Soft light: more from above, the panel is a long strip in the middle of the ceiling.
        val pz = z.coerceIn(f.z0 + 1f, f.z1 - 1f)
        val lx = f.cx - x; val ly = room.height - y; val lz = pz - z
        val d2 = lx * lx + ly * ly + lz * lz + 0.6f
        val d = sqrt(d2)
        val facing = ((lx * nx + ly * ny + lz * nz) / d * 0.75f + 0.25f).coerceAtLeast(0f)
        val p = facing * 7f / (d2 + 5f)
        val sky = 0.72f + 0.28f * ny
        o[0] = low.r * sky + panel.r * p; o[1] = low.g * sky + panel.g * p; o[2] = low.b * sky + panel.b * p
        for (s in spots) {
            val sx = x - s.x; val sy = y - s.y; val sz = z - s.z
            val q2 = sx * sx + sy * sy + sz * sz
            if (q2 > 60f) continue
            val q = sqrt(q2)
            val cone = (sx * s.dx + sy * s.dy + sz * s.dz) / q
            if (cone <= s.outer) continue
            val k = ((cone - s.outer) / (s.inner - s.outer)).coerceIn(0f, 1f)
            val n = (-(sx * nx + sy * ny + sz * nz) / q).coerceAtLeast(0f)
            val e = k * k * (3 - 2 * k) * n * s.power / (1f + q2 * 0.12f)
            o[0] += s.colour.r * e; o[1] += s.colour.g * e; o[2] += s.colour.b * e
        }
        var ao = 1f
        if (corners) {
            fun dark(dist: Float) = 1f - 0.42f * exp(-dist.coerceAtLeast(0f) * 2.4f)
            if (nx == 0f) ao *= dark(minOf(x - f.x0, f.x1 - x))
            if (nz == 0f) ao *= dark(minOf(z - f.z0, f.z1 - z))
            if (ny == 0f) ao *= dark(y) * dark(room.height - y)
        }
        return pack(o[0] * albedo.r * ao, o[1] * albedo.g * ao, o[2] * albedo.b * ao, alpha)
    }

    /** The same light, but a picture keeps its own colours: 1 at [mx], [my], [mz] (its middle), a little less or more around it. */
    fun even(x: Float, y: Float, z: Float, mx: Float, my: Float, mz: Float, nx: Float, nz: Float): Rgb {
        fun sum(c: Int) = ((c and 255) + (c shr 8 and 255) + (c shr 16 and 255)).toFloat()
        val one = Rgb(0.5f, 0.5f, 0.5f)
        val k = sum(at(x, y, z, nx, 0f, nz, one, false)) / sum(at(mx, my, mz, nx, 0f, nz, one, false)).coerceAtLeast(1f)
        val v = (0.55f + 0.45f * k).coerceIn(0.80f, 1.06f)
        return Rgb(v, v * 0.985f, v * 0.955f)
    }

    companion object {
        /** Bright light bends towards white instead of being cut off; 127 = the picture as it is. */
        fun pack(r: Float, g: Float, b: Float, alpha: Int = 255): Int {
            fun c(v: Float): Int = ((1f - exp(-v * 1.05f)) * 1.62f * 127.5f).toInt().coerceIn(0, 255)
            return c(r) or (c(g) shl 8) or (c(b) shl 16) or (alpha shl 24)
        }

        /** A colour that isn't lit (a lamp's own light, a sign). */
        fun plain(c: Rgb, k: Float = 1f, alpha: Int = 255): Int {
            fun v(x: Float) = (x * k * 127.5f).toInt().coerceIn(0, 255)
            return v(c.r) or (v(c.g) shl 8) or (v(c.b) shl 16) or (alpha shl 24)
        }

        /** Which way a shiny corner looks, and how much light it gets. */
        fun way(nx: Float, ny: Float, nz: Float, light: Float = 1f): Int {
            val l = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
            fun v(x: Float) = ((x / l * 0.5f + 0.5f) * 255f).toInt().coerceIn(0, 255)
            return v(nx) or (v(ny) shl 8) or (v(nz) shl 16) or ((light * 127.5f).toInt().coerceIn(0, 255) shl 24)
        }
    }
}

/** Shapes. Corners go round against the clock seen from the side you look at. */
object Shapes {
    /** A flat piece from [a] along [u] and [v] (vectors with their lengths), cut in small squares so the light on it is smooth. */
    fun sheet(
        m: MeshBuilder, ax: Float, ay: Float, az: Float, ux: Float, uy: Float, uz: Float, vx: Float, vy: Float, vz: Float,
        nx: Float, ny: Float, nz: Float, step: Float, texU: Float, texV: Float, u0: Float = 0f, v0: Float = 0f, colour: (Float, Float, Float) -> Int
    ) {
        val lu = sqrt(ux * ux + uy * uy + uz * uz); val lv = sqrt(vx * vx + vy * vy + vz * vz)
        val cu = (lu / step).toInt().coerceIn(1, 120); val cv = (lv / step).toInt().coerceIn(1, 120)
        val first = m.size
        for (j in 0..cv) for (i in 0..cu) {
            val s = i.toFloat() / cu; val t = j.toFloat() / cv
            val x = ax + ux * s + vx * t; val y = ay + uy * s + vy * t; val z = az + uz * s + vz * t
            m.corner(x, y, z, u0 + texU * s, v0 + texV * t, colour(x, y, z))
        }
        // (Which way round, from the normal.)
        val cx = uy * vz - uz * vy; val cy = uz * vx - ux * vz; val cz = ux * vy - uy * vx
        val same = cx * nx + cy * ny + cz * nz > 0
        for (j in 0 until cv) for (i in 0 until cu) {
            val a = first + j * (cu + 1) + i; val b = a + 1; val d = a + cu + 2; val e = a + cu + 1
            // (Cut along the two corners that are lit alike: a pool of light keeps its round edge.)
            val slant = kotlin.math.abs(m.tone(a) - m.tone(d)) > kotlin.math.abs(m.tone(b) - m.tone(e))
            if (same) { if (slant) m.quad(b, d, e, a) else m.quad(a, b, d, e) } else { if (slant) m.quad(b, a, e, d) else m.quad(a, e, d, b) }
        }
    }

    /** A box with lit sides. [skipDown]: the side on the floor is never seen. */
    fun box(m: MeshBuilder, x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, step: Float = 1f, tex: Float = 0f, down: Boolean = false, colour: (Float, Float, Float, Float, Float, Float) -> Int) {
        fun face(ax: Float, ay: Float, az: Float, ux: Float, uy: Float, uz: Float, vx: Float, vy: Float, vz: Float, nx: Float, ny: Float, nz: Float) {
            val lu = sqrt(ux * ux + uy * uy + uz * uz); val lv = sqrt(vx * vx + vy * vy + vz * vz)
            sheet(m, ax, ay, az, ux, uy, uz, vx, vy, vz, nx, ny, nz, step, lu * tex, lv * tex) { x, y, z -> colour(x, y, z, nx, ny, nz) }
        }
        val w = x1 - x0; val h = y1 - y0; val d = z1 - z0
        face(x0, y0, z1, w, 0f, 0f, 0f, h, 0f, 0f, 0f, 1f)
        face(x1, y0, z0, -w, 0f, 0f, 0f, h, 0f, 0f, 0f, -1f)
        face(x1, y0, z1, 0f, 0f, -d, 0f, h, 0f, 1f, 0f, 0f)
        face(x0, y0, z0, 0f, 0f, d, 0f, h, 0f, -1f, 0f, 0f)
        face(x0, y1, z1, w, 0f, 0f, 0f, 0f, -d, 0f, 1f, 0f)
        if (down) face(x0, y0, z0, w, 0f, 0f, 0f, 0f, d, 0f, -1f, 0f)
    }

    /** 958: a board with rounded edges, its picture lying flat on it (1.2 x 0.6 metres of it). */
    fun slab(m: MeshBuilder, x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, r: Float, colour: (Float, Float, Float, Float, Float, Float) -> Int) {
        val cz = (z0 + z1) / 2; val cx = (x0 + x1) / 2
        fun put(x: Float, y: Float, z: Float, nx: Float, ny: Float, nz: Float) = m.corner(x, y, z, 0.5f + (x - cx) / 1.2f, 0.5f + (z - cz) / 0.68f - (y1 - y) * (if (nz > 0.01f) 1.5f else 0f), colour(x, y, z, nx, ny, nz))
        val cu = 24; val cv = 14; val a0 = x0 + r; val a1 = x1 - r; val b0 = z0 + r; val b1 = z1 - r; val first = m.size
        for (j in 0..cv) for (i in 0..cu) put(a0 + (a1 - a0) * i / cu, y1, b1 + (b0 - b1) * j / cv, 0f, 1f, 0f)
        for (j in 0 until cv) for (i in 0 until cu) { val a = first + j * (cu + 1) + i; m.quad(a, a + 1, a + cu + 2, a + cu + 1) }
        // Round the edge: from the top over the rounding down the side and a little under.
        val ring = (0 until cu).map { Triple(a0 + (a1 - a0) * it / cu, b1, 0) } + (0 until cv).map { Triple(a1, b1 + (b0 - b1) * it / cv, 1) } + (0 until cu).map { Triple(a1 + (a0 - a1) * it / cu, b0, 2) } + (0..cv).map { Triple(a0, b0 + (b1 - b0) * it / cv, 3) }
        val turns = floatArrayOf(0f, 0.4f, 0.8f, 1.2f, PI.toFloat() / 2); val low = turns.size + 1; val at = m.size
        ring.forEachIndexed { i, (x, z, s) ->
            val corner = i > 0 && ring[i - 1].third != s; val t = if (corner) 0.7071f else 1f
            val nx = when (s) { 0 -> if (i == 0) -0.7071f else 0f; 1 -> t; 2 -> if (corner) 0.7071f else 0f; else -> if (i == ring.lastIndex) -0.7071f else -t }
            val nz = when (s) { 0 -> if (i == 0) 0.7071f else 1f; 1 -> if (corner) 0.7071f else 0f; 2 -> -t; else -> if (corner) -0.7071f else if (i == ring.lastIndex) 0.7071f else 0f }
            turns.forEach { a -> put(x + nx * r * sin(a), y1 - r + r * cos(a), z + nz * r * sin(a), nx * sin(a), cos(a), nz * sin(a)) }
            put(x + nx * r, y0, z + nz * r, nx, 0f, nz)
        }
        for (i in 0 until ring.lastIndex) for (k in 0 until low - 1) { val a = at + i * low + k; m.quad(a, a + 1, a + low + 1, a + low) }
        val b = m.size; for ((x, z) in listOf(x0 to z0, x1 to z0, x1 to z1, x0 to z1)) put(x, y0, z, 0f, -1f, 0f); m.quad(b, b + 1, b + 2, b + 3)
    }

    /** Turned on a lathe: [profile] = radius, height pairs from the bottom to the top. */
    fun lathe(m: MeshBuilder, x: Float, y: Float, z: Float, profile: FloatArray, around: Int, colour: (Float, Float, Float, Float, Float, Float) -> Int) {
        val n = profile.size / 2
        for (k in 0 until n - 1) {
            val r0 = profile[k * 2]; val h0 = profile[k * 2 + 1]; val r1 = profile[k * 2 + 2]; val h1 = profile[k * 2 + 3]
            if (r0 == r1 && h0 == h1) continue
            // Smooth where the profile bends softly: the direction is the middle of the two pieces beside it.
            fun dir(a: Int): Pair<Float, Float> { val dr = profile[a * 2 + 2] - profile[a * 2]; val dh = profile[a * 2 + 3] - profile[a * 2 + 1]; val l = sqrt(dr * dr + dh * dh).coerceAtLeast(1e-5f); return dh / l to -dr / l }
            val here = dir(k)
            fun mix(o: Int): Pair<Float, Float> { if (o < 0 || o >= n - 1) return here; val b = dir(o); return if (here.first * b.first + here.second * b.second > 0.72f) (here.first + b.first) / 2 to (here.second + b.second) / 2 else here }
            val low = mix(k - 1); val high = mix(k + 1)
            val first = m.size
            for (i in 0..around) {
                val a = i * 2 * PI.toFloat() / around; val c = cos(a); val s = sin(a)
                m.corner(x + r0 * c, y + h0, z + r0 * s, i.toFloat() / around, 0f, colour(x + r0 * c, y + h0, z + r0 * s, low.first * c, low.second, low.first * s))
                m.corner(x + r1 * c, y + h1, z + r1 * s, i.toFloat() / around, 1f, colour(x + r1 * c, y + h1, z + r1 * s, high.first * c, high.second, high.first * s))
            }
            for (i in 0 until around) { val a = first + i * 2; m.quad(a, a + 1, a + 3, a + 2) }
        }
    }

    /** A bent rod (the trophy's handles): points with a radius. */
    fun rod(m: MeshBuilder, pts: List<FloatArray>, radius: Float, around: Int, colour: (Float, Float, Float) -> Int) {
        val first = m.size
        pts.forEachIndexed { i, p ->
            val q = pts[minOf(i + 1, pts.lastIndex)]; val o = pts[maxOf(i - 1, 0)]
            val t = unit(q[0] - o[0], q[1] - o[1], q[2] - o[2])
            val side = unit(t[1] * 0f - t[2] * 0.02f, t[2] * 0.01f - t[0] * 0f, t[0] * 0.02f - t[1] * 0.01f).let { if (it[0].isNaN()) floatArrayOf(0f, 0f, 1f) else it }
            val b = unit(t[1] * side[2] - t[2] * side[1], t[2] * side[0] - t[0] * side[2], t[0] * side[1] - t[1] * side[0])
            for (k in 0..around) {
                val a = k * 2 * PI.toFloat() / around; val c = cos(a); val s = sin(a)
                val nx = side[0] * c + b[0] * s; val ny = side[1] * c + b[1] * s; val nz = side[2] * c + b[2] * s
                m.corner(p[0] + nx * radius, p[1] + ny * radius, p[2] + nz * radius, 0f, 0f, colour(nx, ny, nz))
            }
        }
        for (i in 0 until pts.lastIndex) for (k in 0 until around) { val a = first + i * (around + 1) + k; val b = a + around + 1; m.quad(a, a + 1, b + 1, b) }
    }

    /** A box with round edges, its middle at (x, y, z). */
    fun pillow(m: MeshBuilder, x: Float, y: Float, z: Float, w: Float, h: Float, d: Float, r: Float, cuts: Int, colour: (Float, Float, Float) -> Int) {
        val hx = w / 2 - r; val hy = h / 2 - r; val hz = d / 2 - r
        fun side(f: (Float, Float) -> FloatArray) {
            val first = m.size
            for (j in 0..cuts) for (i in 0..cuts) {
                val p = f(i * 2f / cuts - 1f, j * 2f / cuts - 1f) // on the outer box
                val ox = p[0] * w / 2; val oy = p[1] * h / 2; val oz = p[2] * d / 2
                val ix = ox.coerceIn(-hx, hx); val iy = oy.coerceIn(-hy, hy); val iz = oz.coerceIn(-hz, hz)
                val n = unit(ox - ix, oy - iy, oz - iz)
                m.corner(x + ix + n[0] * r, y + iy + n[1] * r, z + iz + n[2] * r, i.toFloat() / cuts, 1f - j.toFloat() / cuts, colour(n[0], n[1], n[2]))
            }
            for (j in 0 until cuts) for (i in 0 until cuts) { val a = first + j * (cuts + 1) + i; m.quad(a, a + 1, a + cuts + 2, a + cuts + 1) }
        }
        side { a, b -> floatArrayOf(a, b, 1f) }; side { a, b -> floatArrayOf(-a, b, -1f) }
        side { a, b -> floatArrayOf(1f, b, -a) }; side { a, b -> floatArrayOf(-1f, b, a) }
        side { a, b -> floatArrayOf(a, 1f, -b) }; side { a, b -> floatArrayOf(a, -1f, b) }
    }

    private fun unit(x: Float, y: Float, z: Float): FloatArray { val l = sqrt(x * x + y * y + z * z).coerceAtLeast(1e-6f); return floatArrayOf(x / l, y / l, z / l) }
}
