package com.shelf.launcher.museum

import android.content.res.AssetManager
import android.graphics.Bitmap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/** One real colour of a handheld: which sculpt wears it ([set], [look]; null = as sculpted), and its dot on the screen ([dot], a second half for two-coloured ones). */
class HandheldColour(val name: String, val set: String, val look: String?, val dot: Long, val dot2: Long? = null) { val id get() = if (look == null) set else "$set/$look" }

/** 958: the real handhelds: yours, in your colour, is on the table in the museum's entrance hall (owner, 2 Jan 2027: "only the user owned console should be there"). The colours are the makers' own, with their names where they have one. */
enum class Handheld(val title: String, val maker: String, private val marks: List<String>, val colours: List<HandheldColour>) {
    THOR("Thor", "AYN", listOf("ayn+thor"), listOf(
        HandheldColour("Rainbow", "thor", null, 0xFFD3D5D4), HandheldColour("Black", "thor", "black", 0xFF1D1E20), HandheldColour("White", "thor", "white", 0xFFF2F4F4), HandheldColour("Clear purple", "thor", "purple", 0xFF8D6FC4))),
    PORTAL("Odin 2 Portal", "AYN", listOf("odin2portal"), listOf(
        HandheldColour("Indigo", "portal", null, 0xFF2C4198), HandheldColour("Black", "portal", "black", 0xFF212224), HandheldColour("White", "portal", "white", 0xFFC6C8CA))),
    ODIN2("Odin 2", "AYN", listOf("odin2"), listOf(
        HandheldColour("Cold grey", "android", null, 0xFFC3C1CF), HandheldColour("Black", "android", "black", 0xFF33363A), HandheldColour("White", "android", "white", 0xFFF2F0F4),
        HandheldColour("Clear blue", "android", "blue", 0xFF7CB4F2), HandheldColour("Clear purple", "android", "purple", 0xFFB585EC))),
    FLIP2("Pocket Flip 2", "Retroid", listOf("flip2"), listOf(
        HandheldColour("GC Indigo", "flip2", null, 0xFF434A9A), HandheldColour("Black", "flip2", "black", 0xFF232427), HandheldColour("16Bit US", "flip2", "us", 0xFFC3C2C6, 0xFF6A4FC0), HandheldColour("Ice Blue", "flip2", "ice", 0xFF3FD6CB))),
    CLASSIC("Pocket Classic", "Retroid", listOf("pocketclassic", "rpclassic"), listOf(
        HandheldColour("Classic 6", "rpc", null, 0xFFBFB4AB), HandheldColour("SG", "rpc", "sg", 0xFF2A2B2D), HandheldColour("Retro", "rpc4", "retro", 0xFFE0DAD6, 0xFFB81C5C), HandheldColour("Berry", "rpc4", "berry", 0xFFC4204F),
        HandheldColour("Yellow and blue", "rpc4", "yellow", 0xFFEB9F26, 0xFF2B459C), HandheldColour("Teal", "rpc4", "teal", 0xFF1FB5AB), HandheldColour("Kiwi", "rpc4", "kiwi", 0xFF9CCB45), HandheldColour("Clear purple", "rpc4", "purple", 0xFFB98AF0))),
    NOVA("Pocket Nova", "Retroid", listOf("pocketnova", "rpnova"), listOf(
        HandheldColour("16 Bit", "nova", null, 0xFFE9E1DC), HandheldColour("Black", "nova", "black", 0xFF232426), HandheldColour("GC", "nova", "gc", 0xFF453A9E, 0xFFF0B60E), HandheldColour("Crystal", "nova", "crystal", 0xFFD9DBDD),
        HandheldColour("Watermelon", "nova", "watermelon", 0xFFFF7A76), HandheldColour("Clear purple", "nova", "purple", 0xFFA78CD8), HandheldColour("Ice Blue", "nova", "ice", 0xFF4FC9D6))),
    ADVANCE("Pocket Advance", "KONKR", listOf("gt78", "konkr+advance"), listOf(
        HandheldColour("Navy Blue", "kpa", null, 0xFF4359BD), HandheldColour("Coral Orange", "kpa", "coral", 0xFFF08A12), HandheldColour("Gray", "kpa", "grey", 0xFF9B9B9E), HandheldColour("Peach", "kpa", "peach", 0xFFF4B9BD), HandheldColour("Onyx Ice", "kpa", "ice", 0xFF54575C)));

    val full get() = "$maker $title"

    companion object {
        /** The one you hold in your hands; null = another make. [name]: maker, model, device and product as Android gives them. */
        fun own(name: String): Handheld? { val n = name.lowercase().filter { it.isLetterOrDigit() }; return values().firstOrNull { h -> h.marks.any { m -> m.split('+').all { it in n } } } }

        /** Yours: the one this runs on; where that one isn't sculpted, the one picked in the settings ([com.shelf.launcher.data.Features.museumHeld]); null = no table. */
        fun mine(picked: String, name: String): Handheld? = own(name) ?: values().firstOrNull { it.name == picked }

        /** Which colour each of them has: "THOR=thor/black;…" ([com.shelf.launcher.data.Features.museumColours]). A colour that is gone: the first one. */
        fun colour(h: Handheld, kept: String): HandheldColour = kept.split(';').firstOrNull { it.startsWith(h.name + "=") }?.substringAfter('=')?.let { id -> h.colours.firstOrNull { it.id == id } } ?: h.colours.first()
        fun keep(h: Handheld, c: HandheldColour, kept: String): String = (kept.split(';').filter { it.isNotBlank() && !it.startsWith(h.name + "=") } + "${h.name}=${c.id}").joinToString(";")
    }
}

/**
 * 958: your handheld on its table in the middle of the entrance hall: up a little while you stand before it, and right up to your eyes when you pick it up,
 * until its screen is the whole picture: then you are back in Voltcap. Plain numbers (checked by tests); the drawing thread calls [step] once per picture.
 */
class HandheldStand {
    /** You stand before it. */
    @Volatile var open = false
    /** Picked up: on its way to your eyes. */
    @Volatile var taken = false
    private var lift = 0f
    /** What stands there now. */
    @Volatile var model: HandheldModel? = null
    /** How far it has come: 1 = its screen fills yours. */
    @Volatile var way = 0f; private set

    /** One picture further; true while anything moves. */
    fun step(dt: Float): Boolean {
        val d = dt.coerceIn(0f, 0.1f); var moves = false; val to = if (open) 1f else 0f
        if (abs(lift - to) > 0.002f) { lift += (to - lift) * (1f - exp(-d * 11f)); moves = true } else lift = to
        val was = way; way = if (taken) (way + d / TAKE).coerceAtMost(1f) else 0f
        return moves || way != was
    }

    /** Where it stands: [piece] 0 = itself, 1 = what it leans on. */
    fun place(piece: Int, at: HandheldModel, cam: Camera): FloatArray {
        val l = lift; val foot = Camera.times(floatArrayOf(SIZE, 0f, 0f, 0f, 0f, SIZE, 0f, 0f, 0f, 0f, SIZE, 0f, 0f, MuseumPlan.TABLE_H, MuseumPlan.TABLE_Z + 0.04f, 1f), at.places[piece])
        if (piece != 0) return foot
        foot[13] += 0.045f * l; foot[14] += 0.07f * l
        if (way <= 0f) return foot
        val e = way * way * (3f - 2f * way); val to = before(at, cam); val m = FloatArray(16) { foot[it] + (to[it] - foot[it]) * e }
        // (Half way between two turns the three directions are no longer square to each other: put right, with the size in between.)
        val k0 = len(foot, 0); val k1 = len(to, 0); val k = k0 * Math.pow((k1 / k0).toDouble(), e.toDouble()).toFloat()
        val r = unit(m, 0); val u = unit(m, 4); val dot = r[0] * u[0] + r[1] * u[1] + r[2] * u[2]; for (j in 0..2) u[j] -= dot * r[j]; val ul = sqrt(u[0] * u[0] + u[1] * u[1] + u[2] * u[2]); for (j in 0..2) u[j] /= ul
        val n = floatArrayOf(r[1] * u[2] - r[2] * u[1], r[2] * u[0] - r[0] * u[2], r[0] * u[1] - r[1] * u[0])
        for (j in 0..2) { m[j] = r[j] * k; m[4 + j] = u[j] * k; m[8 + j] = n[j] * k }; m[3] = 0f; m[7] = 0f; m[11] = 0f; m[15] = 1f
        return m
    }

    /** Right before the eyes: its screen covers the whole picture. */
    private fun before(at: HandheldModel, cam: Camera): FloatArray {
        val s = at.screen; val far = 0.4f; val k = maxOf(cam.high(far) / s[10], cam.broad(far) / s[9])
        // The screen's own right, up and out, and the eye's.
        val own = Array(3) { c -> if (c < 2) FloatArray(3) { s[3 + c * 3 + it] } else floatArrayOf(s[4] * s[8] - s[5] * s[7], s[5] * s[6] - s[3] * s[8], s[3] * s[7] - s[4] * s[6]) }
        val eye = Array(3) { r -> FloatArray(3) { cam.look[r + it * 4] } }; val m = FloatArray(16); m[15] = 1f
        for (c in 0..2) for (r in 0..2) m[c * 4 + r] = (0..2).sumOf { (own[it][c] * eye[it][r]).toDouble() }.toFloat() * k
        for (r in 0..2) m[12 + r] = (if (r == 0) cam.x else if (r == 1) cam.y else cam.z) - eye[2][r] * far + cam.aim(far, r) - (m[r] * s[0] + m[4 + r] * s[1] + m[8 + r] * s[2])
        return m
    }

    private fun len(m: FloatArray, o: Int) = sqrt(m[o] * m[o] + m[o + 1] * m[o + 1] + m[o + 2] * m[o + 2])
    private fun unit(m: FloatArray, o: Int): FloatArray { val l = len(m, o); return floatArrayOf(m[o] / l, m[o + 1] / l, m[o + 2] / l) }

    companion object {
        /** A little larger than life, so the colours show from the door. */
        const val SIZE = 1.9f
        /** Seconds from the stand to your eyes. */
        const val TAKE = 0.75f

        /** Is the finger on it? */
        fun under(cam: Camera, m: HandheldModel, u: Float, v: Float): Boolean {
            val z = MuseumPlan.TABLE_Z + 0.06f; val a = cam.onScreen(0f, MuseumPlan.TABLE_H + m.h * SIZE / 2, z) ?: return false; val b = cam.onScreen(m.w * SIZE / 2, MuseumPlan.TABLE_H + m.h * SIZE, z) ?: return false
            return abs(u - a.first) <= abs(b.first - a.first) * 1.15f && abs(v - a.second) <= abs(b.second - a.second) * 1.3f
        }
    }
}

/** A handheld ready to stand there: its two pieces near and far, how they stand, and where its screen is (middle, right, up, width, height). */
class HandheldModel(val key: String, val near: List<Mesh>, val far: List<Mesh>, val places: List<FloatArray>, val w: Float, val h: Float, val screen: FloatArray) {
    companion object {
        /** Voltcap on its screen: the picture of your home, cut to the screen's shape, with the screen's round corners. */
        fun shown(s: FloatArray, aspect: Float): Mesh {
            val m = MeshBuilder(Look.SOLID, HOME); val w = s[9]; val h = s[10]; val r = h * 0.03f; val own = w / h
            val n = floatArrayOf(s[4] * s[8] - s[5] * s[7], s[5] * s[6] - s[3] * s[8], s[3] * s[7] - s[4] * s[6]); val tone = RoomLight.plain(Rgb(1f, 1f, 1f), 1f)
            val ku = if (own < aspect) own / aspect else 1f; val kv = if (own > aspect) aspect / own else 1f
            fun put(a: Float, b: Float) = m.corner(s[0] + s[3] * a + s[6] * b + n[0] * 0.0003f, s[1] + s[4] * a + s[7] * b + n[1] * 0.0003f, s[2] + s[5] * a + s[8] * b + n[2] * 0.0003f, 0.5f + a / w * ku, 0.5f - b / h * kv, tone)
            val mid = put(0f, 0f); val ring = (0 until 4).flatMap { q -> (0..4).map { j -> val t = (q + j / 4f) * PI.toFloat() / 2; val cx = (w / 2 - r) * (if (q == 0 || q == 3) 1 else -1); val cy = (h / 2 - r) * (if (q < 2) 1 else -1); put(cx + r * cos(t), cy + r * sin(t)) } }
            ring.indices.forEach { m.tri(mid, ring[it], ring[(it + 1) % ring.size]) }
            return m.build()
        }

        /** The picture of Voltcap's home ([HandheldPack]). */
        const val HOME = "home"
    }
}

/** A handheld in its colour for the drawing thread. */
class HandheldPack(val model: HandheldModel, val pictures: Map<String, Bitmap>)

/** Takes one of them from the app's files. */
object Handhelds {
    /** Maker, model, device and product of the handheld this runs on. */
    val device: String get() = android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + " " + android.os.Build.DEVICE + " " + android.os.Build.PRODUCT

    fun read(c: HandheldColour, assets: AssetManager, side: Int, home: Float?): HandheldPack? {
        val s = Sculpt.of(c.set, assets, c.look) ?: return null
        val m = s.handheld(home) ?: return null
        return HandheldPack(m, s.pictures(side).filterKeys { !it.endsWith(Sculpt.SHADOW) })
    }
}
