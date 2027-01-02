package com.shelf.launcher.museum

import kotlin.math.atan2
import kotlin.math.ceil

/** A rectangle on the floor, in metres (x to the right, z towards the entrance: walking in goes to smaller z). */
class Rect(val x0: Float, val z0: Float, val x1: Float, val z1: Float) {
    val cx get() = (x0 + x1) / 2
    val cz get() = (z0 + z1) / 2
    fun has(x: Float, z: Float) = x in x0..x1 && z in z0..z1
    fun grown(by: Float) = Rect(x0 - by, z0 - by, x1 + by, z1 + by)
}

/** Where an exhibit hangs: the middle of its picture on the wall and which way it looks ([nx], [nz] into the room). */
class Slot(val exhibit: Exhibit, val room: Int, val x: Float, val z: Float, val nx: Float, val nz: Float, private val off: Float = MuseumPlan.STAND) {
    /** The spot to stand on and the way to look at it. */
    val standX get() = x + nx * off
    val standZ get() = z + nz * off
    val yaw: Float get() = atan2(-nx, nz)
    /** The plinth with its trophy stands to the right of the picture (seen from the front). */
    val sideX get() = x + nx * 0.36f + nz * MuseumPlan.PLINTH_OFF
    val sideZ get() = z + nz * 0.36f - nx * MuseumPlan.PLINTH_OFF
}

/**
 * An opening in the wall of room [south] (the one nearer to the entrance) into room [north]. ([x], [z]): its middle on [south]'s side of
 * the wall; ([nx], [nz]): the way through, outwards (the halls lie to the north, 955: the wings to the west and the east).
 */
class Door(val south: Int, val north: Int, val x: Float, val z: Float, val nx: Float = 0f, val nz: Float = -1f) {
    /** How far along the wall from the door's middle, and how far into the wall ([MuseumPlan.WALL] = through it). */
    fun along(px: Float, pz: Float) = (px - x) * -nz + (pz - z) * nx
    fun into(px: Float, pz: Float) = (px - x) * nx + (pz - z) * nz
    fun at(along: Float, into: Float) = x - nz * along + nx * into to z + nx * along + nz * into
    /** On its floor, [slack] metres of it kept free on both sides and let in at both ends? */
    fun lets(px: Float, pz: Float, slack: Float, ends: Float) = kotlin.math.abs(along(px, pz)) <= MuseumPlan.DOOR_W / 2 - slack && into(px, pz) in -ends..MuseumPlan.WALL + ends
    fun other(room: Int) = if (south == room) north else if (north == room) south else null
}

/** What a room shows. 955: what you played most, what you finished, and your consoles, each in a wing of its own; never mixed with masteries. */
enum class RoomKind { ENTRANCE, MASTERY, PLAYED, FINISHED, CONSOLES }

/** 955: how a wing lies: its rooms are worked out like the halls to the north and then turned a quarter round the entrance. */
enum class Turn {
    WEST, EAST;
    fun x(x: Float, z: Float) = if (this == WEST) z - ASIDE else ASIDE - z
    fun z(x: Float, z: Float) = if (this == WEST) -x else x
    fun nx(nx: Float, nz: Float) = if (this == WEST) nz else -nz
    fun nz(nx: Float, nz: Float) = if (this == WEST) -nx else nx
    fun rect(r: Rect): Rect { val ax = x(r.x0, r.z0); val az = z(r.x0, r.z0); val bx = x(r.x1, r.z1); val bz = z(r.x1, r.z1); return Rect(minOf(ax, bx), minOf(az, bz), maxOf(ax, bx), maxOf(az, bz)) }
    companion object { /** The entrance is wider than deep. */ const val ASIDE = 1.0f }
}

class Room(
    val id: Int, val kind: RoomKind, val name: String, val floor: Rect, val height: Float,
    val slots: List<Slot>,
    /** What stands on the floor and can't be walked through. */
    val solids: List<Rect>,
    /** The trophy of the whole hall stands here (the last room). */
    val centre: Pair<Float, Float>?,
    /** 955: a room of a wing is built as [made] (lying to the north) and then turned. */
    val turn: Turn? = null, val made: Room? = null
)

/**
 * 911: the museum's rooms, worked out from what there is to show. Rooms are modules of the same kind: more masteries make more rooms, never
 * a bigger one, so what has to be in memory stays the same.
 */
class MuseumPlan(val rooms: List<Room>, val doors: List<Door>, /** 958: the handheld on the table in the entrance hall: yours; null = there is no table. */ val held: Handheld? = null) {
    val slots: List<Slot> = rooms.flatMap { it.slots }

    /** 958: before your handheld in the middle of the entrance hall (not an exhibit: L1 / R1 don't stop there, and no list counts it). */
    val table: Slot? = held?.let { Slot(Exhibit("handheld", it.full, "", 0L, 0, 0, null, null, RoomKind.ENTRANCE, "Pick it up to go back"), 0, 0f, TABLE_Z, 0f, 1f, 0.8f) }

    fun roomAt(x: Float, z: Float): Room? = rooms.firstOrNull { it.floor.has(x, z) } ?: rooms.minByOrNull { r -> maxOf(maxOf(r.floor.z0 - z, z - r.floor.z1), maxOf(r.floor.x0 - x, x - r.floor.x1)) }

    fun next(room: Int): List<Int> = doors.mapNotNull { it.other(room) }

    fun between(a: Int, b: Int): Door? = doors.firstOrNull { it.other(a) == b }

    /** The rooms up to [reach] doors away, yours first, the nearer ones before the others. */
    fun around(room: Int, reach: Int): List<Int> {
        val out = arrayListOf(room); var edge = listOf(room)
        repeat(reach) { edge = edge.flatMap(::next).filter { it !in out }.distinct(); out += edge }
        return out
    }

    companion object {
        const val STAND = 2.25f
        const val PLINTH_OFF = 1.28f
        const val WALL = 0.5f
        const val DOOR_W = 2.4f
        const val DOOR_H = 3.0f
        const val BAY = 3.3f
        const val HALL_W = 8.6f
        /** In the entrance hall: Volt on its stand, and the desk. */
        const val VOLT_X = -2.75f
        const val VOLT_Z = -1.9f
        const val DESK_X = 2.75f
        /** 958: the table with your handheld: in the middle, between Volt and the desk, clear of the ways to the sides. */
        const val TABLE_Z = -1.15f
        const val TABLE_W = 1.1f
        const val TABLE_D = 0.56f
        const val TABLE_H = 0.94f
        val TABLE = Rect(-TABLE_W / 2, TABLE_Z - TABLE_D / 2, TABLE_W / 2, TABLE_Z + TABLE_D / 2)
        /** Bays on each side of a room. */
        const val BAYS = 4
        const val PER_ROOM = BAYS * 2

        fun of(exhibits: List<Exhibit>, held: Handheld? = null): MuseumPlan {
            val rooms = ArrayList<Room>()
            val doors = ArrayList<Door>()
            val hall = Rect(-5.2f, -4.2f, 5.2f, 4.2f)
            rooms += Room(0, RoomKind.ENTRANCE, "Entrance hall", hall, 4.8f, emptyList(), listOf(Rect(VOLT_X - 0.62f, VOLT_Z - 0.62f, VOLT_X + 0.62f, VOLT_Z + 0.62f), Rect(DESK_X - 1.0f, VOLT_Z - 0.34f, DESK_X + 1.0f, VOLT_Z + 0.34f)) + listOfNotNull(TABLE.takeIf { held != null }) +
                listOf(-4.55f, 4.55f).flatMap { x -> listOf(-3.55f, 3.55f).map { z -> Rect(x - 0.32f, z - 0.32f, x + 0.32f, z + 0.32f) } }, null)
            // The halls of mastery to the north, always: what you did with every achievement is the museum's heart.
            row(exhibits.filter { it.kind == RoomKind.MASTERY }.chunked(PER_ROOM).ifEmpty { listOf(emptyList()) }.map { RoomKind.MASTERY to it }, hall.z0, null, rooms, doors)
            // 955: the wings, each only when there is something real to hang in it.
            fun wing(vararg kinds: RoomKind) = kinds.flatMap { k -> exhibits.filter { it.kind == k }.chunked(PER_ROOM).map { k to it } }
            row(wing(RoomKind.PLAYED, RoomKind.FINISHED), hall.z0, Turn.EAST, rooms, doors)
            row(wing(RoomKind.CONSOLES), hall.z0, Turn.WEST, rooms, doors)
            return MuseumPlan(rooms, doors, held)
        }

        /** Rooms one behind the other, the first one's door in the entrance hall. */
        private fun row(parts: List<Pair<RoomKind, List<Exhibit>>>, from: Float, turn: Turn?, rooms: MutableList<Room>, doors: MutableList<Door>) {
            var south = from
            parts.forEachIndexed { i, (kind, part) ->
                val id = rooms.size
                val last = i == parts.lastIndex
                val bays = ceil(part.size / 2f).toInt().coerceAtLeast(2)
                val z1 = south - WALL
                val length = bays * BAY + 1.0f + if (last) 2.6f else 0f
                val f = Rect(-HALL_W / 2, z1 - length, HALL_W / 2, z1)
                val before = if (i == 0) 0 else id - 1
                doors += if (turn == null) Door(before, id, 0f, south) else Door(before, id, turn.x(0f, south), turn.z(0f, south), turn.nx(0f, -1f), turn.nz(0f, -1f))
                val slots = part.mapIndexed { n, e ->
                    val left = n % 2 == 0
                    val z = z1 - 0.5f - BAY * (n / 2 + 0.5f)
                    Slot(e, id, if (left) f.x0 else f.x1, z, if (left) 1f else -1f, 0f)
                }
                val solids = ArrayList<Rect>()
                slots.forEach { s -> solids += Rect(s.sideX - 0.24f, s.sideZ - 0.24f, s.sideX + 0.24f, s.sideZ + 0.24f) }
                // Benches down the middle, between the bays.
                (0 until bays).forEach { b -> if (b % 2 == 1) solids += bench(z1 - 0.5f - BAY * b) }
                val centre = if (last) 0f to f.z0 + 1.5f else null
                centre?.let { solids += Rect(it.first - 0.6f, it.second - 0.6f, it.first + 0.6f, it.second + 0.6f) }
                val same = parts.count { it.first == kind }
                val name = when (kind) { RoomKind.PLAYED -> "Most Played"; RoomKind.FINISHED -> "Finished Games"; RoomKind.CONSOLES -> "Your Consoles"; else -> "Hall of Mastery" } +
                    if (same > 1) " ${parts.take(i + 1).count { it.first == kind }}" else ""
                val r = Room(id, kind, name, f, 4.4f, slots, solids, centre)
                rooms += if (turn == null) r else Room(
                    id, kind, name, turn.rect(f), 4.4f, slots.map { Slot(it.exhibit, id, turn.x(it.x, it.z), turn.z(it.x, it.z), turn.nx(it.nx, it.nz), turn.nz(it.nx, it.nz)) },
                    solids.map(turn::rect), centre?.let { (x, z) -> turn.x(x, z) to turn.z(x, z) }, turn, r
                )
                south = f.z0
            }
        }

        fun bench(z: Float) = Rect(-0.9f, z - 0.28f, 0.9f, z + 0.28f)
    }
}
