package com.shelf.launcher.museum

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * 958: a console with its controller, sculpted after photographs of the real ones (tools/consoles3d: its scripts, what was measured and what is an estimate are in
 * docs/claude/museum/consoles3d.md). assets/museum/consoles3d: [key].vcm the shapes (near and far version), pictures with the light, the fine surface and the shadow on the table, and sets.json:
 * how the pieces stand on the table and how the lead runs. Real size, with the real signs.
 */
class Sculpt private constructor(val key: String, private val parts: List<Part>, private val places: List<FloatArray>, val w: Float, val h: Float, val d: Float, private val wire: FloatArray?, private val thick: Float, private val shadow: Float, private val assets: AssetManager,
    /** Its colour when it isn't the one it was sculpted in, and for a handheld where its screen is. */ private val look: String? = null, private val screen: FloatArray? = null) {
    private class Part(val far: Boolean, val piece: Int, val corners: ByteBuffer, val index: ShortArray, val w: Float, val h: Float, val d: Float)

    val tex = "c3d:$key" + (look?.let { "/$it" } ?: "")
    fun triangles(far: Boolean) = parts.filter { it.far == far }.sumOf { it.index.size / 3 }

    private fun picture(f: String, side: Int): Bitmap {
        // (Another colour has its own paint and its own shine; the shape of the surface is the same.)
        val path = "$DIR/$key" + (if (look != null && (f == "a" || f == "g")) "_$look" else "") + "_$f.webp"; val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        assets.open(path).use { BitmapFactory.decodeStream(it, null, o) }
        var n = 1; while (o.outWidth / n > side) n *= 2
        return assets.open(path).use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = n; inScaled = false }) } ?: error(path)
    }

    /** Its pictures, [side] dots wide (halved until they fit): the colours with the light, the fine surface, the shadow on the table. */
    fun pictures(side: Int): Map<String, Bitmap> = mapOf(tex to picture("a", side), tex + Mesh.FINE to fine(side), tex + SHADOW to picture("s", side))

    /**
     * The fine surface: red and green say how it leans, blue how it shines. Three grey pictures in the app: a picture's colours are kept at half the fineness with coarse steps,
     * and shiny plastic showed every one of those steps as a speck.
     */
    private fun fine(side: Int): Bitmap {
        val x = picture("x", side); val w = x.width; val h = x.height; val all = IntArray(w * h); x.getPixels(all, 0, w, 0, 0, w, h); x.recycle()
        val row = IntArray(w); val y = picture("y", side)
        for (r in 0 until h) { y.getPixels(row, 0, w, 0, r, w, 1); val at = r * w; for (c in 0 until w) all[at + c] = (all[at + c] and 0xFF0000) or (row[c] and 0xFF00) or -0x1000000 }
        y.recycle()
        // (Where it is exactly flat the app knows it from a picture of its own, kept without loss: the other two have squares beside strong edges, and glass shows each of them.)
        // The shine of glass stands in the same picture (green), for the same reason; everything else has its own, half as fine.
        val flat = picture("f", side); val g = picture("g", side); val k = w / g.width; val small = IntArray(g.width)
        for (r in 0 until h) {
            flat.getPixels(row, 0, w, 0, r, w, 1); if (r % k == 0) g.getPixels(small, 0, g.width, 0, r / k, g.width, 1); val at = r * w
            for (c in 0 until w) { val shine = row[c] shr 8 and 0xFF; all[at + c] = (if ((row[c] and 0xFF) > 0xF0) FLAT else all[at + c]) or (if (shine in GLASS) shine else small[c / k] and 0xFF) }
        }
        flat.recycle(); g.recycle(); return Bitmap.createBitmap(all, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun turned(yaw: Float, x: Float, y: Float, z: Float, k: Float): FloatArray { val c = kotlin.math.cos(yaw) * k; val s = kotlin.math.sin(yaw) * k; return floatArrayOf(c, 0f, -s, 0f, 0f, k, 0f, 0f, s, 0f, c, 0f, x, y, z, 1f) }

    /** The whole set on a table at [x],[z] with its foot at [y]. */
    fun build(book: MeshBook, light: RoomLight, x: Float, y: Float, z: Float, far: Boolean) {
        val at = turned(0f, x, y, z, 1f)
        parts.filter { it.far == far && it.piece < places.size }.forEach { p ->
            val m = Camera.times(at, places[p.piece]); book.add(Mesh(Look.MODEL, tex, p.corners, p.index, m))
        }
        // The shadow of the whole set on the table, worked out with its real shape.
        Shapes.sheet(book.of(Look.BLEND, "$tex$SHADOW"), x - shadow / 2, y + 0.0012f, z - shadow / 2, shadow, 0f, 0f, 0f, 0f, shadow, 0f, 1f, 0f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(0f, 0f, 0f), 1f, 255) }
        wire?.let { q -> val n = q.size / 3; val step = if (far && n < 100) 3 else 1
            val pts = (0 until n step step).map { floatArrayOf(x + q[it * 3], y + q[it * 3 + 1], z + q[it * 3 + 2]) }
            Shapes.rod(book.of(Look.SOLID, "plain"), pts, thick, if (far) 5 else 8) { _, ny, _ -> light.at(x, y, z, 0f, ny, 0.3f, Rgb(0.045f, 0.045f, 0.05f), false) } }
    }

    /** 958: a handheld for the stand in the entrance hall, near and far; [home] = how wide the picture for its screen is to its height (null: the screen stays dark). */
    fun handheld(home: Float?): HandheldModel? {
        val s = screen ?: return null; val on = home?.let { HandheldModel.shown(s, it) }
        fun all(far: Boolean) = parts.filter { it.far == far && it.piece < places.size }.sortedBy { it.piece }.map { Mesh(Look.MODEL, tex, it.corners, it.index) } + listOfNotNull(on)
        return HandheldModel(tex, all(false), all(true), places, w, h, s)
    }

    /** The console alone in miniature, [wide] metres at its widest. */
    fun mini(book: MeshBook, x: Float, y: Float, z: Float, nx: Float, nz: Float, wide: Float, tall: Float) {
        val p = parts.first { it.far && it.piece == 0 }; val k = minOf(wide / maxOf(p.w, p.d), tall / p.h)
        book.add(Mesh(Look.MODEL, tex, p.corners, p.index, turned(kotlin.math.atan2(nx, nz) + 0.35f, x, y, z, k)))
    }

    companion object {
        const val DIR = "museum/consoles3d"
        private const val FLAT = -0x1000000 or 0x808000
        /** The shine glass has in the picture kept without loss (0 and full mean: not there). */
        private val GLASS = 150..249
        /** The table's wood (tools/consoles3d/table.py). */
        const val TABLE = "table"
        /** Behind a picture's name: the shadow on the table. */
        const val SHADOW = "~"
        fun table(assets: AssetManager): Map<String, Bitmap> = runCatching { assets.open("$DIR/table.webp").use { BitmapFactory.decodeStream(it) } }.getOrNull()?.let { mapOf(TABLE to it) } ?: emptyMap()
        private var sets: org.json.JSONObject? = null
        private fun sets(assets: AssetManager) = sets ?: org.json.JSONObject(assets.open("$DIR/sets.json").bufferedReader().use { it.readText() }).also { sets = it }
        internal fun names(assets: AssetManager): List<String> = runCatching { sets(assets).keys().asSequence().toList() }.getOrDefault(emptyList())

        /** Null: this one hasn't been sculpted (yet). */
        fun of(name: String, assets: AssetManager, look: String? = null): Sculpt? = runCatching {
            val e = sets(assets).optJSONObject(name) ?: return null; if (look != null && look !in (e.optJSONArray("looks")?.let { a -> List(a.length()) { a.getString(it) } } ?: emptyList())) return null; fun floats(a: org.json.JSONArray) = FloatArray(a.length()) { a.getDouble(it).toFloat() }
            val all = assets.open("$DIR/$name.vcm").use { it.readBytes() }; val b = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN)
            check(b.int == 0x324D4356) { "not a model" }; b.short; val n = b.short.toInt()
            // (Each column as the steps from one corner to the next, all low bytes before all high ones: pack.py.)
            fun column(count: Int, wide: Int): IntArray { val at = b.position(); var v = 0; b.position(at + count * wide)
                return IntArray(count) { i -> v += (all[at + i].toInt() and 0xFF) or (if (wide == 2) (all[at + count + i].toInt() and 0xFF) shl 8 else 0); v = v and (if (wide == 2) 0xFFFF else 0xFF); v } }
            val parts = List(n) {
                val far = b.get().toInt() == 1; val piece = b.get().toInt(); val corners = b.short.toInt() and 0xFFFF; val index = b.int; val s = FloatArray(3) { b.float }; val lo = FloatArray(3) { b.float }
                val p = Array(3) { column(corners, 2) }; val u = Array(2) { column(corners, 2) }; val d = Array(3) { column(corners, 1) }; val t = column(index, 2)
                val out = ByteBuffer.allocateDirect(corners * Mesh.STRIDE).order(ByteOrder.nativeOrder())
                for (i in 0 until corners) { for (k in 0..2) out.putFloat(lo[k] + p[k][i] / 65535f * s[k]); for (k in 0..1) out.putFloat(u[k][i] / 65535f); for (k in 0..2) out.put((d[k][i].toByte() + 128).coerceIn(0, 255).toByte()); out.put(-1) }
                out.position(0); Part(far, piece, out, ShortArray(index) { t[it].toShort() }, s[0], s[1], s[2])
            }
            val size = floats(e.getJSONArray("size")); val pl = e.getJSONArray("places")
            Sculpt(name, parts, List(pl.length()) { floats(pl.getJSONArray(it)) }, size[0], size[1], size[2], e.optJSONArray("wire")?.let { floats(it) }, e.optDouble("thick", 0.0).toFloat(), e.optDouble("shadow", 0.5).toFloat(), assets, look, e.optJSONArray("screen")?.let { floats(it) })
        }.getOrNull()
    }
}
