package com.shelf.launcher.museum

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** 957: a game as it stands on a shelf: its case or box in its real size (mm) and the colour of its plastic or card. */
class Boxed(val key: String, val title: String, val wMm: Float, val hMm: Float, val tMm: Float, val edge: Int)

/** Where one stands: on the left (0) or right (1) bookcase, its shelf, the middle of it along the wall (to the right as you look at it) and its foot. */
class Place(val wall: Int, val row: Int, val along: Float, val foot: Float)

/** A bookcase against a side wall: its middle, its shelves (height of each board) and how high it is. */
class Bookcase(val wall: Int, val z: Float, val boards: List<Float>, val top: Float) {
    val nx get() = if (wall == 0) 1f else -1f
    /** To the right, for someone looking at it. */
    val rz get() = -nx
}

/**
 * 957 (owner, 2 Jan 2027: "the game collection in real cases and consoles in front of them, hooked up to a TV", every game to be picked up,
 * sorted by alphabet or last played): a console's own room. Its TV at the end, its console before it, the games on both sides. Everything in
 * its real size in metres; pure numbers, checked by tests.
 *
 * With few games every cover looks into the room; with many they stand side by side with their spines out. The order reads like a page: along
 * a shelf, then the next one down, the left bookcase and then the right one.
 */
class GameRoomPlan(val games: List<Boxed>) {
    val floor = Rect(-HALF_W, -HALF_D, HALF_W, HALF_D)
    val fronts: Boolean
    val places: List<Place>
    val cases: List<Bookcase>
    /** (More than the shelves hold: the first ones of the order you chose stand there.) */
    val left: Int

    init {
        val hi = (games.maxOfOrNull { it.hMm } ?: 190f) / 1000f
        // How they stand: as covers while there is room for all of them.
        fun lay(front: Boolean): Pair<List<List<Int>>, Float> {
            val pitch = hi + (if (front) 0.085f else 0.06f)
            val rows = ArrayList<List<Int>>(); var row = ArrayList<Int>(); var x = 0f
            games.forEachIndexed { i, g ->
                val w = wide(g, front)
                if (row.isNotEmpty() && x + w > INNER) { rows += row; row = ArrayList(); x = 0f }
                row += i; x += w
            }
            if (row.isNotEmpty()) rows += row
            return rows to pitch
        }
        fun most(pitch: Float) = ((TOP - FOOT) / pitch).toInt().coerceIn(1, 9)
        val asCovers = lay(true)
        fronts = asCovers.first.size <= most(asCovers.second) * 2
        val (rows0, pitch) = if (fronts) asCovers else lay(false)
        val rows = rows0.take(most(pitch) * 2)
        left = games.size - rows.sumOf { it.size }
        // Half of the shelves on each side; few games stand at the height of your eyes, over a closed cabinet.
        val onLeft = (rows.size + 1) / 2
        val books = ArrayList<Bookcase>(); val out = arrayOfNulls<Place>(games.size)
        for (wall in 0..1) {
            val mine = if (wall == 0) rows.take(onLeft) else rows.drop(onLeft)
            val n = mine.size.coerceAtLeast(minOf(2, most(pitch)))
            val top = minOf(TOP, FOOT + 0.62f + n * pitch).coerceAtLeast(FOOT + n * pitch)
            val boards = (0 until n).map { top - (it + 1) * pitch }
            books += Bookcase(wall, MID_Z, boards, top)
            mine.forEachIndexed { r, row ->
                val w = row.sumOf { wide(games[it], fronts).toDouble() }.toFloat()
                // Covers fill the shelf evenly and a last short one stands in the middle; spines lean to the left like books.
                val full = fronts && row.size > 1 && w > INNER * 0.72f
                val gap = if (full) (INNER - w) / row.size else 0f
                var x = if (fronts) -(w + gap * row.size) / 2 else -INNER / 2
                row.forEach { i -> val g = wide(games[i], fronts) + gap; out[i] = Place(wall, r, x + g / 2, boards[r] + BOARD / 2); x += g }
            }
        }
        cases = books
        places = out.filterNotNull()
    }

    fun book(p: Place) = cases[p.wall]

    /** The next game from [i]: [dx] along the shelf, [dy] a shelf up or down (the one nearest above or below). Null = there is none that way. */
    fun step(i: Int, dx: Int, dy: Int): Int? {
        val p = places.getOrNull(i) ?: return null
        if (dx != 0) return (i + dx).takeIf { it in places.indices }
        val row = places.indices.filter { places[it].wall == p.wall && places[it].row == p.row + dy }
        return row.minByOrNull { abs(places[it].along - p.along) }
    }

    /** Where you stand and look for game [i]: x, height of the eye, z, and how far you turn. */
    fun eye(i: Int): FloatArray {
        val p = places[i]; val b = book(p); val g = games[i]
        // (Near the end of a shelf the view stays on it: half of it would be the wall.)
        val reach = INNER / 2 - 0.34f
        val a = p.along.coerceIn(-reach, reach)
        val mid = p.foot + g.hMm / 2000f
        val away = (if (fronts) 1.06f else 0.84f)
        return floatArrayOf(-b.nx * (HALF_W - DEEP) + b.nx * away, mid + 0.05f, b.z + b.rz * a, if (b.wall == 0) -PI / 2 else PI / 2)
    }

    /**
     * Game [i] on its way out of the shelf ([out] 0..1): first straight towards you, then turned so its cover looks at you. Column by column,
     * for a case built around its own middle (x = to the right of its cover, z = out of the cover).
     */
    fun pose(i: Int, out: Float): FloatArray {
        val p = places[i]; val b = book(p); val g = games[i]; val w = g.wMm / 1000f; val t = g.tMm / 1000f
        fun soft(v: Float) = v.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }
        val round = soft((out - 0.38f) / 0.62f)
        val turn = if (fronts) 0.30f * soft(out) else PI / 2 * (1f - round) + 0.34f * round
        // (Metres from the shelf's front edge to the case's middle.)
        val off = if (fronts) -FACE - t / 2 + (0.17f + t / 2) * soft(out) else -FACE - w / 2 + (w + 0.03f) * soft(out / 0.62f)
        // At rest a cover looks along the wall's normal; turned by a quarter its spine (the left edge) does.
        val c = cos(turn); val s = sin(turn)
        return floatArrayOf(-s * b.nx, 0f, c * b.rz, 0f, 0f, 1f, 0f, 0f, c * b.nx, 0f, s * b.rz, 0f,
            b.nx * (DEEP + off - HALF_W), p.foot + g.hMm / 2000f + 0.01f * soft(out), b.z + b.rz * p.along, 1f)
    }

    companion object {
        const val HALF_W = 2.35f
        const val HALF_D = 2.5f
        const val HIGH = 2.75f
        const val PI = 3.1415927f
        /** Bookcases: how deep, how wide inside, where along the room, the lowest and highest board. */
        const val DEEP = 0.30f
        const val INNER = 2.20f
        const val MID_Z = -0.25f
        const val FOOT = 0.40f
        const val TOP = 2.10f
        const val BOARD = 0.022f
        /** How far behind the shelf's edge a case stands. */
        const val FACE = 0.018f

        fun wide(g: Boxed, front: Boolean) = if (front) g.wMm / 1000f + 0.035f else g.tMm / 1000f + 0.0012f
    }
}
