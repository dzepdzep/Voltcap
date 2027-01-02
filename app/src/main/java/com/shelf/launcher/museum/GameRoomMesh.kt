package com.shelf.launcher.museum

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Where game [i]'s pictures lie in the big picture of all sides or covers (0..1): left, top, right, bottom. */
class Atlas(val at: List<FloatArray>)

/**
 * 957: the pieces of a [GameRoomPlan]: walls, wooden floor, the two bookcases with every game on them, the TV on its cabinet and the console
 * before it. Lit once when it is built, like the museum's halls.
 */
class GameRoomMesh(private val plan: GameRoomPlan, private val style: MuseumStyle, private val full: Boolean, private val set: TvSet, private val console: ConsoleModel?,
    /** How wide the console's name hangs over the TV (0 = not). */
    private val sign: Float = 2.6f) {
    private val step = if (full) 0.16f else 0.32f
    private val room = Room(0, RoomKind.ENTRANCE, "", plan.floor, GameRoomPlan.HIGH, emptyList(), emptyList(), null)
    private val f = plan.floor
    private val h = GameRoomPlan.HIGH
    private val book = MeshBook()
    private val wood = if (style == MuseumStyle.MARBLE) Rgb(0.46f, 0.37f, 0.27f) else Rgb(0.235f, 0.145f, 0.088f)
    private val lamp = Rgb(1f, 0.85f, 0.66f)
    private val spots = ArrayList<Spot>().apply {
        plan.cases.forEach { b -> for (s in listOf(-0.62f, 0.62f)) add(Spot(-b.nx * (GameRoomPlan.HALF_W - 1.35f), h - 0.12f, b.z + s, -b.nx * (GameRoomPlan.HALF_W - 0.25f), 1.15f, b.z + s, lamp, if (style == MuseumStyle.MARBLE) 1.15f else 1.75f, 52f, 30f)) }
        add(Spot(0f, h - 0.12f, TABLE_Z + 1.0f, 0f, TABLE_H, TABLE_Z, lamp, 2.1f, 34f, 20f))
        add(Spot(0f, h - 0.15f, f.z0 + 1.0f, 0f, SIGN_Y - 0.25f, f.z0, lamp, 1.5f, 62f, 24f))
        // The TV's own light on what stands before it.
        add(Spot(0f, CAB_H + set.h * 0.5f, TV_Z + 0.05f, 0f, 0.1f, TABLE_Z + 0.7f, Rgb(0.55f, 0.70f, 1f), 0.9f, 75f, 60f))
    }
    private val light = RoomLight(room, if (style == MuseumStyle.MARBLE) Rgb(0.30f, 0.29f, 0.28f) else Rgb(0.20f, 0.185f, 0.18f), if (style == MuseumStyle.MARBLE) Rgb(0.52f, 0.49f, 0.44f) else Rgb(0.44f, 0.38f, 0.32f), spots)
    private val solid = book.of(Look.SOLID, "plain")
    private val wall = if (style == MuseumStyle.MARBLE) Rgb.of(0xA89F8E) else if (style == MuseumStyle.WOOD) Rgb.of(0x35584B) else Rgb.of(0x3B4768)

    private fun box(x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, c: Rgb, st: Float = step, down: Boolean = false, tex: MeshBuilder = solid, k: Float = 0f) =
        Shapes.box(tex, x0, y0, z0, x1, y1, z1, st, k, down) { x, y, z, nx, ny, nz -> light.at(x, y, z, nx, ny, nz, c, false) }

    /** [atlas]: the sides, or the covers when they face the room. */
    fun build(atlas: Atlas): List<Mesh> {
        shell(); plan.cases.forEach { bookcase(it) }; games(atlas); tv(); table()
        console?.build(book, light, 0f, TABLE_H, TABLE_Z, full)
        return book.build()
    }

    private fun shell() {
        val w = f.x1 - f.x0; val d = f.z1 - f.z0; val t = 1f / 1.6f
        Shapes.sheet(book.of(Look.FLOOR, "wood"), f.x0, 0f, f.z1, w, 0f, 0f, 0f, 0f, -d, 0f, 1f, 0f, step, w * t, d * t) { x, y, z -> light.at(x, y, z, 0f, 1f, 0f, Rgb(0.44f, 0.30f, 0.19f)) }
        Shapes.sheet(solid, f.x0, h, f.z0, w, 0f, 0f, 0f, 0f, d, 0f, -1f, 0f, 0.5f, 1f, 1f) { x, y, z -> light.at(x, y, z, 0f, -1f, 0f, Rgb(0.62f, 0.60f, 0.56f)) }
        val m = book.of(Look.SOLID, "wall")
        fun side(x: Float, z: Float, ux: Float, uz: Float, len: Float, nx: Float, nz: Float) {
            Shapes.sheet(m, x, 0f, z, ux * len, 0f, uz * len, 0f, h, 0f, nx, 0f, nz, step, len / 2f, h / 2f) { a, y, b -> light.at(a, y, b, nx, 0f, nz, wall) }
            // Skirting board.
            val xa = x; val xb = x + ux * len + nx * 0.016f; val za = z; val zb = z + uz * len + nz * 0.016f
            box(minOf(xa, xb), 0f, minOf(za, zb), maxOf(xa, xb), 0.10f, maxOf(za, zb), wood * 0.8f, 0.5f)
        }
        side(f.x0, f.z0, 1f, 0f, w, 0f, 1f); side(f.x0, f.z1, 1f, 0f, w, 0f, -1f); side(f.x0, f.z0, 0f, 1f, d, 1f, 0f); side(f.x1, f.z0, 0f, 1f, d, -1f, 0f)
        // The door you came in by, shut behind you.
        box(-0.50f, 0f, f.z1 - 0.03f, 0.50f, 2.08f, f.z1, wood * 0.75f, 0.4f); box(-0.43f, 0f, f.z1 - 0.045f, 0.43f, 2.01f, f.z1, wood * 1.15f, 0.3f)
        for (y in floatArrayOf(0.22f, 1.14f)) box(-0.30f, y, f.z1 - 0.055f, 0.30f, y + 0.72f, f.z1, wood * 1.0f, 0.3f)
        Shapes.pillow(book.of(Look.METAL, "gold"), -0.36f, 1.02f, f.z1 - 0.085f, 0.055f, 0.055f, 0.055f, 0.027f, 5) { a, b, c -> RoomLight.way(a, b, c, 1f) }
        // A rug under the table and a good part of the way to it.
        val rug = Rgb.of(if (style == MuseumStyle.WOOD) 0x4A1E19 else if (style == MuseumStyle.MARBLE) 0x46525E else 0x2C3350)
        fun mat(x: Float, z0: Float, z1: Float, y: Float, c: Rgb) = Shapes.sheet(solid, -x, y, z1, x * 2, 0f, 0f, 0f, 0f, z0 - z1, 0f, 1f, 0f, step, 1f, 1f) { a, b, e -> light.at(a, b, e, 0f, 1f, 0f, c, false) }
        mat(1.06f, TABLE_Z - 0.42f, 0.85f, 0.008f, rug * 0.55f); mat(0.99f, TABLE_Z - 0.35f, 0.78f, 0.010f, rug); mat(0.90f, TABLE_Z - 0.26f, 0.69f, 0.012f, rug * 0.72f); mat(0.87f, TABLE_Z - 0.23f, 0.66f, 0.014f, rug * 1.12f)
        // What this room is, in gold over the TV, with a light of its own.
        if (sign > 0f) Shapes.sheet(book.of(Look.BLEND, SIGN), -sign / 2, SIGN_Y + sign / SIGN_WIDE / 2, f.z0 + 0.012f, sign, 0f, 0f, 0f, -sign / SIGN_WIDE, 0f, 0f, 0f, 1f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(1f, 1f, 1f), 1f) }
        // Two round lamps in the ceiling over the shelves, one over the console.
        spots.dropLast(2).forEach { s -> Shapes.lathe(solid, s.x, h - 0.03f, s.z, floatArrayOf(0f, 0f, 0.055f, 0f, 0.07f, 0.03f), 16) { _, y, _, _, _, _ -> RoomLight.plain(lamp, if (y < h - 0.01f) 1.9f else 0.5f) } }
    }

    private fun bookcase(b: Bookcase) {
        val half = GameRoomPlan.INNER / 2; val side = 0.028f; val deep = GameRoomPlan.DEEP
        val wallX = -b.nx * GameRoomPlan.HALF_W; val front = wallX + b.nx * deep
        val x0 = minOf(wallX, front); val x1 = maxOf(wallX, front)
        val z0 = b.z - half; val z1 = b.z + half
        val low = b.boards.last()
        patch(book, (x0 + x1) / 2, b.z, deep * 0.9f, half + 0.12f)
        box(x0, 0f, z0 - side, x1, b.top + 0.03f, z0, wood); box(x0, 0f, z1, x1, b.top + 0.03f, z1 + side, wood)
        box(x0, b.top, z0, x1, b.top + 0.03f, z1, wood, down = true)
        b.boards.forEach { y -> box(x0, y - GameRoomPlan.BOARD / 2, z0, x1, y + GameRoomPlan.BOARD / 2, z1, wood * 1.12f, down = true) }
        // The back, darker the further in.
        Shapes.sheet(solid, wallX + b.nx * 0.012f, low, z0, 0f, 0f, z1 - z0, 0f, b.top - low, 0f, b.nx, 0f, 0f, 0.14f, 1f, 1f) { x, y, z ->
            val under = b.boards.map { it + (b.top - b.boards.first()) - y }.filter { it >= -0.001f }.minOrNull() ?: 0.2f
            light.at(x, y, z, b.nx, 0f, 0f, wood * (0.42f + 0.5f * (under / 0.25f).coerceIn(0f, 1f)), false)
        }
        // Doors below, with small knobs.
        if (low > 0.2f) {
            val n = 4; val w = (z1 - z0) / n; val y0 = 0.06f; val y1 = low - GameRoomPlan.BOARD / 2 - 0.006f
            box(minOf(wallX, front - b.nx * 0.02f), 0f, z0, maxOf(wallX, front - b.nx * 0.02f), y1, z1, wood * 0.5f)
            for (i in 0 until n) {
                val a = z0 + w * i + 0.004f; val e = z0 + w * (i + 1) - 0.004f; val o = front - b.nx * 0.002f
                box(minOf(front - b.nx * 0.02f, o), y0, a, maxOf(front - b.nx * 0.02f, o), y1, e, wood * 1.05f)
                val kz = if (i % 2 == 0) e - 0.045f else a + 0.045f
                Shapes.pillow(book.of(Look.METAL, "gold"), o + b.nx * 0.012f, y1 - 0.09f, kz, 0.022f, 0.022f, 0.022f, 0.0105f, 4) { p, q, r -> RoomLight.way(p, q, r, 1f) }
            }
        }
    }

    /** Every game, four faces each and always in this order, so the one you take can be left out ([CORNERS], [INDEX]). */
    private fun games(atlas: Atlas) {
        val m = book.of(Look.SOLID, SHELF)
        plan.places.forEachIndexed { i, p ->
            val g = plan.games[i]; val b = plan.book(p); val a = atlas.at[i]
            val t = g.tMm / 1000f; val w = g.wMm / 1000f; val tall = g.hMm / 1000f
            val across = (if (plan.fronts) w else t) / 2; val deep = if (plan.fronts) t else w
            val face = -b.nx * (GameRoomPlan.HALF_W - GameRoomPlan.DEEP + GameRoomPlan.FACE)
            val z = b.z + b.rz * p.along; val y0 = p.foot; val y1 = y0 + tall
            // A darker foot and head where the boards take the light, and a touch lighter or darker from case to case.
            val k = 0.94f + 0.10f * ((i * 7919) % 17) / 17f
            fun c(y: Float, zz: Float, nx: Float, ny: Float, nz: Float, j: Float) = light.at(face, y, zz, nx, ny, nz, Rgb(0.98f, 0.97f, 0.95f) * (k * j), false)
            val l = z - b.rz * across; val r = z + b.rz * across; val back = face - b.nx * deep
            val q0 = m.corner(face, y0, l, a[0], a[3], c(y0, l, b.nx, 0f, 0f, 0.86f)); val q1 = m.corner(face, y0, r, a[2], a[3], c(y0, r, b.nx, 0f, 0f, 0.86f))
            val q2 = m.corner(face, y1, r, a[2], a[1], c(y1, r, b.nx, 0f, 0f, 0.92f)); val q3 = m.corner(face, y1, l, a[0], a[1], c(y1, l, b.nx, 0f, 0f, 0.92f))
            m.quad(q0, q1, q2, q3)
            // Its other faces in the colour of its edge.
            val u = a[0] + (a[2] - a[0]) * 0.03f; val v = (a[1] + a[3]) / 2
            fun plane(zz: Float, n: Float, flip: Boolean) {
                val e0 = m.corner(face, y0, zz, u, v, c(y0, zz, 0f, 0f, n, 0.55f)); val e1 = m.corner(back, y0, zz, u, v, c(y0, zz, 0f, 0f, n, 0.22f))
                val e2 = m.corner(back, y1, zz, u, v, c(y1, zz, 0f, 0f, n, 0.22f)); val e3 = m.corner(face, y1, zz, u, v, c(y1, zz, 0f, 0f, n, 0.55f))
                if (flip) m.quad(e1, e0, e3, e2) else m.quad(e0, e1, e2, e3)
            }
            plane(r, b.rz, false); plane(l, -b.rz, true)
            val s0 = m.corner(face, y1, l, u, v, c(y1, l, 0f, 1f, 0f, 0.7f)); val s1 = m.corner(face, y1, r, u, v, c(y1, r, 0f, 1f, 0f, 0.7f))
            val s2 = m.corner(back, y1, r, u, v, c(y1, r, 0f, 1f, 0f, 0.25f)); val s3 = m.corner(back, y1, l, u, v, c(y1, l, 0f, 1f, 0f, 0.25f))
            m.quad(s0, s1, s2, s3)
        }
    }

    private fun tv() {
        // The long low cabinet, its doors, and the set on it.
        val hw = 0.95f; val z0 = f.z0 + 0.03f; val z1 = z0 + 0.50f; val ink = wood * 0.9f
        patch(book, 0f, (z0 + z1) / 2, hw + 0.2f, 0.42f)
        for (x in floatArrayOf(-hw + 0.10f, hw - 0.14f)) for (z in floatArrayOf(z0 + 0.05f, z1 - 0.09f)) box(x, 0f, z, x + 0.04f, 0.10f, z + 0.04f, wood * 0.5f)
        box(-hw, 0.10f, z0, hw, CAB_H, z1, ink, down = true)
        for (i in 0 until 4) { val w = hw * 2 / 4; val a = -hw + w * i + 0.006f; box(a, 0.115f, z1, a + w - 0.012f, CAB_H - 0.03f, z1 + 0.012f, wood * 1.12f); box(a + w / 2 - 0.05f, CAB_H - 0.085f, z1 + 0.012f, a + w / 2 + 0.05f, CAB_H - 0.075f, z1 + 0.022f, wood * 0.4f) }
        set.build(book, light, 0f, CAB_H, TV_Z, full)
    }

    private fun table() {
        val sc = console?.sculpt; val hw = 0.56f; val d = if (sc != null) (sc.d / 2 + 0.035f).coerceAtLeast(0.27f) else 0.25f
        patch(book, 0f, TABLE_Z, hw + 0.16f, d + 0.14f)
        for (x in floatArrayOf(-hw + 0.03f, hw - 0.07f)) for (z in floatArrayOf(TABLE_Z - d + 0.03f, TABLE_Z + d - 0.07f)) box(x, 0.014f, z, x + 0.04f, TABLE_H - 0.03f, z + 0.04f, wood * 0.7f)
        Shapes.slab(book.of(Look.SOLID, Sculpt.TABLE), -hw, TABLE_H - 0.03f, TABLE_Z - d, hw, TABLE_H, TABLE_Z + d, 0.008f) { x, y, z, nx, ny, nz -> light.at(x, y, z, nx, ny, nz, Rgb(1f, 1f, 1f)) }
        if (console == null) return
        // The lead from the console over the table's edge down to the floor and up behind the cabinet.
        val dark = Rgb(0.035f, 0.035f, 0.04f)
        val pts = listOf(floatArrayOf(0.10f, TABLE_H + 0.012f, TABLE_Z - 0.12f), floatArrayOf(0.14f, TABLE_H + 0.010f, TABLE_Z - 0.20f), floatArrayOf(0.17f, TABLE_H + 0.004f, TABLE_Z - d - 0.01f), floatArrayOf(0.19f, 0.22f, TABLE_Z - d - 0.03f),
            floatArrayOf(0.22f, 0.05f, TABLE_Z - d - 0.07f), floatArrayOf(0.30f, 0.016f, TABLE_Z - d - 0.16f), floatArrayOf(0.52f, 0.012f, f.z0 + 0.62f), floatArrayOf(0.74f, 0.012f, f.z0 + 0.40f))
        Shapes.rod(solid, smooth(pts, 5), 0.0042f, 6) { _, ny, _ -> light.at(0.2f, 0.3f, TABLE_Z, 0f, ny, 1f, dark, false) }
    }

    /** A soft line through the points. */
    private fun smooth(p: List<FloatArray>, n: Int): List<FloatArray> = (0 until p.lastIndex).flatMap { i ->
        val a = p[maxOf(i - 1, 0)]; val b = p[i]; val c = p[i + 1]; val d = p[minOf(i + 2, p.lastIndex)]
        (0 until n).map { k -> val t = k.toFloat() / n; FloatArray(3) { j -> 0.5f * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t * t + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t * t * t) } }
    } + listOf(p.last())

    companion object {
        /** The cabinet under the TV, the TV's middle, and the low table with the console. */
        const val CAB_H = 0.46f
        const val TV_Z = -2.20f
        const val TABLE_H = 0.40f
        const val TABLE_Z = -1.22f
        const val SIGN = "sign"
        const val SIGN_Y = 1.92f
        const val SIGN_WIDE = 6f
        const val SHELF = "shelf"
        const val SCREEN = "tv"
        /** Of one game on the shelf: triangles' corners in the list. */
        const val INDEX = 24

        fun patch(book: MeshBook, x: Float, z: Float, rx: Float, rz: Float, y: Float = 0.004f, dark: Int = 190) =
            Shapes.sheet(book.of(Look.BLEND, "shade"), x - rx, y, z + rz, rx * 2, 0f, 0f, 0f, 0f, -rz * 2, 0f, 1f, 0f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(0f, 0f, 0f), 1f, dark) }

        /** A case in your hand, built around its own middle: cover, spine, back and edges, in even light. */
        fun held(g: Boxed): List<Mesh> = MeshBook().also { GameCase.build(it, g, "front", "spine", "spine") }.build()
    }
}

/**
 * A TV of the console's time: a tube in its box (wood and a strip of keys at the right before about 1986, black in the nineties, flat and
 * silver after 2000) or a flat screen. [w], [h]: the picture in metres; the sizes and their sources are in docs/claude/museum/room.json.
 */
class TvSet(val tube: Boolean, val w: Float, val h: Float, private val shell: Rgb = Rgb(0.055f, 0.055f, 0.062f), private val keys: Float = 0f, private val bulge: Float = 0.016f) {
    fun build(book: MeshBook, light: RoomLight, x: Float, y: Float, z: Float, full: Boolean) {
        val solid = book.of(Look.SOLID, "plain"); val cuts = if (full) 10 else 5
        fun part(cx: Float, cy: Float, cz: Float, ww: Float, hh: Float, dd: Float, r: Float, c: Rgb, n: Int = cuts) =
            Shapes.pillow(solid, x + cx, y + cy, z + cz, ww, hh, dd, r, n) { nx, ny, nz -> light.at(x + cx + nx * ww / 2, y + cy + ny * hh / 2, z + cz + nz * dd / 2, nx, ny, nz, c, false) }
        val glow = RoomLight.plain(Rgb(1f, 1f, 1f), 1.0f)
        if (tube) {
            val rim = 0.055f; val foot = 0.085f; val bw = w + rim * 2 + keys; val bh = h + rim + foot; val mid = bh / 2
            GameRoomMesh.patch(book, x, z, bw / 2 + 0.05f, 0.26f, y + 0.003f, 170)
            // The front frame, and the box that narrows behind it.
            part(0f, mid, 0.155f, bw, bh, 0.11f, 0.022f, shell); part(0f, mid, 0.02f, bw * 0.94f, bh * 0.93f, 0.24f, 0.03f, shell * 0.8f); part(0f, mid + 0.01f, -0.14f, bw * 0.66f, bh * 0.66f, 0.16f, 0.05f, shell * 0.7f)
            val cy = y + foot + h / 2; val face = z + 0.2115f; val mx = x - keys / 2
            // The dark hollow round the glass, then the glass itself, a little round.
            Shapes.sheet(solid, mx - w / 2 - 0.012f, cy + h / 2 + 0.012f, face, w + 0.024f, 0f, 0f, 0f, -h - 0.024f, 0f, 0f, 0f, 1f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(0.02f, 0.02f, 0.024f)) }
            val m = book.of(Look.SOLID, GameRoomMesh.SCREEN); val n = if (full) 14 else 7; val first = m.size
            for (j in 0..n) for (i in 0..n) {
                val u = i * 2f / n - 1f; val v = 1f - j * 2f / n
                // Round corners: the picture's edge bends in towards them.
                val sx = u * (1f - 0.022f * v * v * v * v); val sy = v * (1f - 0.026f * u * u * u * u)
                m.corner(mx + sx * w / 2, cy + sy * h / 2, face + 0.002f + bulge * (1f - (u * u + v * v) / 2), (u + 1) / 2, (1 - v) / 2, RoomLight.plain(Rgb(1f, 1f, 1f), 1.0f - 0.16f * (u * u + v * v) / 2))
            }
            for (j in 0 until n) for (i in 0 until n) { val a = first + j * (n + 1) + i; m.quad(a + n + 1, a + n + 2, a + 1, a) }
            if (keys > 0f) { // a dark strip with its grille, six keys and two knobs
                val kx = w / 2 - keys / 2 + rim + keys / 2 + 0.002f - 0.02f
                part(kx, mid, 0.21f, keys + 0.012f, bh - 0.05f, 0.010f, 0.004f, Rgb(0.05f, 0.042f, 0.036f), 3)
                for (i in 0 until 9) bar(solid, x + kx - keys * 0.38f, y + bh - 0.07f - i * 0.017f, z + 0.2156f, keys * 0.76f, 0.008f, Rgb(0.012f, 0.011f, 0.010f))
                for (i in 0 until 6) part(kx, 0.105f + i * 0.019f, 0.218f, keys * 0.66f, 0.012f, 0.010f, 0.003f, Rgb(0.56f, 0.52f, 0.44f), 3)
                for (i in 0..1) part(kx + (i - 0.5f) * keys * 0.42f, bh * 0.52f, 0.221f, 0.034f, 0.034f, 0.018f, 0.0085f, Rgb(0.48f, 0.44f, 0.36f), 5)
            } else {
                // Speaker slots, buttons and the little light.
                for (i in 0 until 14) { val sx = -w / 2 + 0.02f + i * 0.012f; bar(solid, x + sx, y + 0.028f, face, 0.006f, 0.03f, Rgb(0.02f, 0.02f, 0.02f)) }
                for (i in 0 until 5) part(w / 2 - 0.03f - i * 0.028f, 0.04f, 0.212f, 0.018f, 0.009f, 0.008f, 0.003f, shell * 1.7f, 3)
                bar(solid, x + w / 2 - 0.19f, y + 0.037f, face + 0.0005f, 0.006f, 0.006f, Rgb(1f, 0.16f, 0.10f))
            }
        } else {
            val rim = 0.014f; val bw = w + rim * 2; val bh = h + rim * 2; val up = 0.07f
            GameRoomMesh.patch(book, x, z, bw * 0.36f, 0.20f, y + 0.003f, 150)
            part(0f, 0.008f, 0f, bw * 0.42f, 0.014f, 0.24f, 0.006f, shell); part(0f, up / 2 + 0.01f, -0.02f, 0.14f, up + 0.02f, 0.035f, 0.012f, shell)
            part(0f, up + bh / 2, 0f, bw, bh, 0.045f, 0.007f, shell)
            Shapes.sheet(book.of(Look.SOLID, GameRoomMesh.SCREEN), x - w / 2, y + up + rim + h, z + 0.0235f, w, 0f, 0f, 0f, -h, 0f, 0f, 0f, 1f, 9f, 1f, 1f) { _, _, _ -> glow }
            bar(solid, x - 0.003f, y + up + 0.004f, z + 0.0236f, 0.006f, 0.004f, Rgb(0.9f, 0.95f, 1f))
        }
    }

    private fun bar(m: MeshBuilder, x: Float, y: Float, z: Float, w: Float, h: Float, c: Rgb) =
        Shapes.sheet(m, x, y + h, z, w, 0f, 0f, 0f, -h, 0f, 0f, 0f, 1f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(c) }

    companion object {
        val WOOD = TvSet(true, 0.518f, 0.390f, Rgb(0.20f, 0.105f, 0.050f), 0.145f, 0.025f)
        val TUBE = TvSet(true, 0.56f, 0.42f)
        val SILVER = TvSet(true, 0.58f, 0.435f, Rgb(0.34f, 0.35f, 0.37f), 0f, 0.002f)
        val FLAT = TvSet(false, 0.95f, 0.535f)

        /** The set a console of this year stood at. */
        fun of(year: Int) = when { year < 1986 -> WOOD; year < 2000 -> TUBE; year < 2005 -> SILVER; else -> FLAT }
    }
}

/** 957: a game's case or box in its real size, around its own middle (x to the right of its cover, y up, z out of the cover). */
object GameCase {
    /** [spine], [back]: null = plain, in the colour of its plastic. [crop]: how much of the cover's width and height shows. [put]: where a point stands, [lit]: how bright a side is. */
    fun build(
        book: MeshBook, g: Boxed, front: String, spine: String?, back: String?, crop: Pair<Float, Float> = 1f to 1f,
        put: (Float, Float, Float) -> FloatArray = { x, y, z -> floatArrayOf(x, y, z) }
    ) {
        val w = g.wMm / 2000f; val h = g.hMm / 2000f; val t = g.tMm / 2000f
        val edge = Rgb((g.edge shr 16 and 255) / 255f, (g.edge shr 8 and 255) / 255f, (g.edge and 255) / 255f)
        fun side(tex: String?, a: FloatArray, b: FloatArray, c: FloatArray, d: FloatArray, k: Float, cu: Float = 1f, cv: Float = 1f) { // a..d: top left, bottom left, bottom right, top right, seen from outside
            val m = book.of(Look.SOLID, tex ?: "plain"); val col = if (tex == null) edge else Rgb(1f, 0.99f, 0.97f)
            fun corner(p: FloatArray, u: Float, v: Float, j: Float): Int { val q = put(p[0], p[1], p[2]); return m.corner(q[0], q[1], q[2], u, v, RoomLight.plain(col, j)) }
            val u0 = (1 - cu) / 2; val v0 = (1 - cv) / 2
            m.quad(corner(b, u0, 1 - v0, k * 0.95f), corner(c, 1 - u0, 1 - v0, k * 0.95f), corner(d, 1 - u0, v0, k * 1.04f), corner(a, u0, v0, k * 1.04f))
        }
        fun p(x: Float, y: Float, z: Float) = floatArrayOf(x * w, y * h, z * t)
        side(front, p(-1f, 1f, 1f), p(-1f, -1f, 1f), p(1f, -1f, 1f), p(1f, 1f, 1f), 1f, crop.first, crop.second)
        side(spine, p(-1f, 1f, -1f), p(-1f, -1f, -1f), p(-1f, -1f, 1f), p(-1f, 1f, 1f), 0.84f)
        side(back, p(1f, 1f, -1f), p(1f, -1f, -1f), p(-1f, -1f, -1f), p(-1f, 1f, -1f), 0.8f)
        side(null, p(1f, 1f, 1f), p(1f, -1f, 1f), p(1f, -1f, -1f), p(1f, 1f, -1f), 0.8f)
        side(null, p(-1f, 1f, -1f), p(-1f, 1f, 1f), p(1f, 1f, 1f), p(1f, 1f, -1f), 1.15f)
        side(null, p(-1f, -1f, 1f), p(-1f, -1f, -1f), p(1f, -1f, -1f), p(1f, -1f, 1f), 0.4f)
    }
}
