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
class Slot(val exhibit: Exhibit, val room: Int, val x: Float, val z: Float, val nx: Float, val nz: Float) {
    /** The spot to stand on and the way to look at it. */
    val standX get() = x + nx * MuseumPlan.STAND
    val standZ get() = z + nz * MuseumPlan.STAND
    val yaw: Float get() = atan2(-nx, nz)
    /** The plinth with its trophy stands to the right of the picture (seen from the front). */
    val sideX get() = x + nx * 0.36f + nz * MuseumPlan.PLINTH_OFF
    val sideZ get() = z + nz * 0.36f - nx * MuseumPlan.PLINTH_OFF
}

/** An opening in the wall at z = [z], centred on [x], from room [south] to room [north]. */
class Door(val south: Int, val north: Int, val x: Float, val z: Float)

enum class RoomKind { ENTRANCE, MASTERY }

class Room(
    val id: Int, val kind: RoomKind, val name: String, val floor: Rect, val height: Float,
    val slots: List<Slot>,
    /** What stands on the floor and can't be walked through. */
    val solids: List<Rect>,
    /** The trophy of the whole hall stands here (the last room). */
    val centre: Pair<Float, Float>?
)

/**
 * 911: the museum's rooms, worked out from what there is to show. Rooms are modules of the same kind: more masteries make more rooms, never
 * a bigger one, so what has to be in memory stays the same.
 */
class MuseumPlan(val rooms: List<Room>, val doors: List<Door>) {
    val slots: List<Slot> = rooms.flatMap { it.slots }

    fun roomAt(x: Float, z: Float): Room? = rooms.firstOrNull { it.floor.has(x, z) } ?: rooms.minByOrNull { r -> maxOf(r.floor.z0 - z, z - r.floor.z1) }

    fun next(room: Int): List<Int> = doors.mapNotNull { if (it.south == room) it.north else if (it.north == room) it.south else null }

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
        /** Bays on each side of a room. */
        const val BAYS = 4
        const val PER_ROOM = BAYS * 2

        fun of(exhibits: List<Exhibit>): MuseumPlan {
            val rooms = ArrayList<Room>()
            val doors = ArrayList<Door>()
            val hall = Rect(-5.2f, -4.2f, 5.2f, 4.2f)
            rooms += Room(0, RoomKind.ENTRANCE, "Entrance hall", hall, 4.8f, emptyList(), listOf(Rect(VOLT_X - 0.62f, VOLT_Z - 0.62f, VOLT_X + 0.62f, VOLT_Z + 0.62f), Rect(DESK_X - 1.0f, VOLT_Z - 0.34f, DESK_X + 1.0f, VOLT_Z + 0.34f)) +
                listOf(-4.55f, 4.55f).flatMap { x -> listOf(-3.55f, 3.55f).map { z -> Rect(x - 0.32f, z - 0.32f, x + 0.32f, z + 0.32f) } }, null)
            var south = hall.z0
            val parts = exhibits.chunked(PER_ROOM).ifEmpty { listOf(emptyList()) }
            parts.forEachIndexed { i, part ->
                val id = i + 1
                val last = i == parts.lastIndex
                val bays = ceil(part.size / 2f).toInt().coerceAtLeast(2)
                val z1 = south - WALL
                val length = bays * BAY + 1.0f + if (last) 2.6f else 0f
                val f = Rect(-HALL_W / 2, z1 - length, HALL_W / 2, z1)
                doors += Door(id - 1, id, 0f, south)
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
                val name = "Hall of Mastery" + if (parts.size > 1) " ${id}" else ""
                rooms += Room(id, RoomKind.MASTERY, name, f, 4.4f, slots, solids, centre)
                south = f.z0
            }
            return MuseumPlan(rooms, doors)
        }

        fun bench(z: Float) = Rect(-0.9f, z - 0.28f, 0.9f, z + 0.28f)
    }
}
