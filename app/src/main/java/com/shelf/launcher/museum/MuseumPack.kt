package com.shelf.launcher.museum

import android.graphics.Bitmap

/** One room ready to be drawn: its pieces and its own pictures. */
class RoomPack(val room: Int, val meshes: List<Mesh>, val pictures: Map<String, Bitmap>)

/** A picture for a frame; [small] = only RetroAchievements' little icon. */
class Cover(val picture: Bitmap, val small: Boolean)

/** 911: puts a room together: its pieces, plaques, signs and covers. Runs beside the screen's thread. */
object MuseumPack {
    fun materials(style: MuseumStyle, full: Boolean): Map<String, Bitmap> =
        listOf("plain", "wall", style.floorTex, "gold", "silver", "navy", "ink", "shade", "glass", "voltface", "leaf", "beam").distinct().mapNotNull { n -> MuseumArt.material(n, full)?.let { n to it } }.toMap()

    fun room(plan: MuseumPlan, room: Room, style: MuseumStyle, full: Boolean, volt: Boolean, closest: Closest?, covers: Map<String, Cover>): RoomPack {
        val pics = HashMap<String, Bitmap>()
        val hung = room.slots.map { s ->
            val c = covers[s.exhibit.key]
            val own = c?.picture ?: MuseumArt.nameSheet(s.exhibit)
            pics["art:${s.exhibit.key}"] = MuseumArt.square(own, if (c?.small == true) 128 else if (full) 512 else 256)
            pics["plaque:${s.exhibit.key}"] = MuseumArt.plaque(s.exhibit, full)
            Hung(s, own.width.toFloat() / own.height, c?.small == true)
        }
        plan.doors.forEach { d ->
            if (d.south == room.id) plan.rooms[d.north].let { pics["sign:${room.id}:n"] = MuseumArt.sign(it.name, years(it), style.letters, full) }
            if (d.north == room.id) plan.rooms[d.south].let { pics["sign:${room.id}:s"] = MuseumArt.sign(it.name, years(it), style.letters, full) }
        }
        val all = plan.slots.map { it.exhibit }
        if (room.centre != null) pics["end"] = MuseumArt.sign(mastered(all.size), null, style.letters, full)
        if (room.kind == RoomKind.ENTRANCE) {
            val soft = if (style == MuseumStyle.MARBLE) 0xFF4A4438.toInt() else 0xFFC9CFDD.toInt()
            val first = all.filter { it.at > 0 }
            val left = if (all.isEmpty()) MuseumArt.wallText(
                "Your museum", "Nothing mastered yet",
                listOfNotNull("The first game you master gets the first place in the hall.", closest?.let { "Closest now: ${it.title}, ${it.done} of ${it.total} in hardcore." }), style.letters, soft, full
            ) else MuseumArt.wallText(
                "Your museum", mastered(all.size),
                listOfNotNull(
                    first.maxByOrNull { it.at }?.let { "Newest: ${it.title}, ${MuseumContent.day(it.at)}" },
                    first.minByOrNull { it.at }?.takeIf { first.size > 1 }?.let { "First: ${it.title}, ${MuseumContent.day(it.at)}" }
                ), style.letters, soft, full
            )
            pics["wall:left"] = left
            pics["wall:right"] = MuseumArt.wallText(
                "Welcome", "Take your time",
                listOf("Walk with the left stick, look around with the right one.", "L1 and R1 take you from picture to picture."), style.letters, soft, full
            )
        }
        return RoomPack(room.id, MuseumRooms(plan, style, full, volt).build(room, hung), pics)
    }

    fun mastered(n: Int) = if (n == 1) "1 game mastered" else "$n games mastered"

    private fun years(r: Room): String? {
        val c = java.util.Calendar.getInstance()
        val y = r.slots.map { it.exhibit.at }.filter { it > 0 }.map { c.timeInMillis = it; c.get(java.util.Calendar.YEAR) }
        if (y.isEmpty()) return null
        return if (y.min() == y.max()) "${y.min()}" else "${y.max()} to ${y.min()}"
    }

    /** Volt as you, in third person: five steps of its walk. */
    fun walker(): List<List<Mesh>> = listOf(-1f, -0.5f, 0f, 0.5f, 1f).map { s -> MeshBook().also { MuseumRooms.voltBody(it, 0f, 0f, 0f, 1.05f, s) }.build() } 
}
