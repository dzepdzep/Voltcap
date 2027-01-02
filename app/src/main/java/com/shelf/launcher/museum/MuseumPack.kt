package com.shelf.launcher.museum

import android.graphics.Bitmap

/** One room ready to be drawn: its pieces and its own pictures. */
class RoomPack(val room: Int, val meshes: List<Mesh>, val pictures: Map<String, Bitmap>)

/** A picture for a frame; [small] = only RetroAchievements' little icon. */
class Cover(val picture: Bitmap, val small: Boolean)

/** 957 (owner: "instead of those basic trophies, something more fitting"): the mastered game itself, its case with its cover, or without one the console it is played on. */
class Standing(val case: Boxed?, val spine: Bitmap?, val console: ConsoleModel?)

/** 911: puts a room together: its pieces, plaques, signs and covers. Runs beside the screen's thread. */
object MuseumPack {
    fun materials(style: MuseumStyle, full: Boolean): Map<String, Bitmap> =
        listOf("plain", "wall", style.floorTex, "gold", "silver", "navy", "ink", "shade", "glass", "voltface", "leaf", "beam").distinct().mapNotNull { n -> MuseumArt.material(n, full)?.let { n to it } }.toMap()

    fun room(plan: MuseumPlan, room: Room, style: MuseumStyle, full: Boolean, volt: Boolean, nothing: Pair<String, List<String>>, covers: Map<String, Cover>, standing: Map<String, Standing> = emptyMap(), /** 958: the wood of the handhelds' table. */ table: Bitmap? = null): RoomPack {
        val pics = HashMap<String, Bitmap>()
        val hung = room.slots.map { s ->
            val c = covers[s.exhibit.key]
            val own = c?.picture?.let { if (s.exhibit.kind == RoomKind.CONSOLES) MuseumArt.onLight(it) else it } ?: MuseumArt.nameSheet(s.exhibit)
            pics["art:${s.exhibit.key}"] = MuseumArt.square(own, if (c?.small == true) 128 else if (full) 512 else 256)
            pics["plaque:${s.exhibit.key}"] = MuseumArt.plaque(s.exhibit, full)
            s.exhibit.engraved?.let { (words, day) -> pics["date:${s.exhibit.key}"] = MuseumArt.engraved(words, day, full) }
            val st = standing[s.exhibit.key]; st?.spine?.let { pics["side:${s.exhibit.key}"] = it }
            if (st != null && (st.case == null || c?.small == true)) st.console?.sculpt?.let { m -> if (m.tex !in pics) pics += m.pictures(if (full) 1024 else 512) }
            Hung(s, own.width.toFloat() / own.height, c?.small == true, st)
        }
        plan.doors.forEach { d -> d.other(room.id)?.let { o -> pics["sign:${room.id}:$o"] = MuseumArt.sign(plan.rooms[o].name, MuseumContent.under(plan.rooms[o]), style.letters, full) } }
        val exhibits = plan.slots.map { it.exhibit }
        val all = exhibits.filter { it.kind == RoomKind.MASTERY }
        if (room.centre != null) pics["end"] = MuseumArt.sign(MuseumContent.end(room.kind, exhibits), null, style.letters, full)
        if (room.kind == RoomKind.ENTRANCE) {
            val soft = if (style == MuseumStyle.MARBLE) 0xFF4A4438.toInt() else 0xFFC9CFDD.toInt()
            val first = all.filter { it.at > 0 }
            val left = if (all.isEmpty()) MuseumArt.wallText(
                "Your museum", nothing.first, nothing.second, style.letters, soft, full
            ) else MuseumArt.wallText(
                "Your museum", mastered(all.size),
                listOfNotNull(
                    first.maxByOrNull { it.at }?.let { "Newest: ${it.title}, ${MuseumContent.day(it.at)}" },
                    first.minByOrNull { it.at }?.takeIf { first.size > 1 }?.let { "First: ${it.title}, ${MuseumContent.day(it.at)}" }
                ), style.letters, soft, full
            )
            pics["wall:left"] = left
            plan.held?.let { h -> pics["handheld"] = MuseumArt.sign(h.full, "Pick it up to go back to Voltcap", if (style == MuseumStyle.MARBLE) 0xFF4A4438 else style.letters, full, h = 256) }
            table?.let { pics[Sculpt.TABLE] = it }
            if (exhibits.none { it.kind == RoomKind.CONSOLES }) pics["wall:west"] = MuseumArt.wallText("Here opens", "Your Consoles", listOf("As soon as there are games in Voltcap, their consoles hang behind this wall."), style.letters, soft, full)
            if (exhibits.none { it.kind == RoomKind.PLAYED || it.kind == RoomKind.FINISHED }) pics["wall:east"] = MuseumArt.wallText("Here opens", "Most Played", listOf("Play a game for an hour, or finish one, and a room opens behind this wall."), style.letters, soft, full)
            pics["wall:right"] = MuseumArt.wallText(
                "Welcome", "Take your time",
                listOf("Walk with the left stick, look around with the right one.", "L1 and R1 take you from picture to picture, X shows the map."), style.letters, soft, full
            )
        }
        return RoomPack(room.id, MuseumRooms(plan, style, full, volt).build(room, hung).filter { it.tex != Sculpt.TABLE || table != null }, pics)
    }

    fun mastered(n: Int) = if (n == 1) "1 game mastered" else "$n games mastered"

    /** Volt as you, in third person: five steps of its walk. */
    fun walker(): List<List<Mesh>> = listOf(-1f, -0.5f, 0f, 0.5f, 1f).map { s -> MeshBook().also { MuseumRooms.voltBody(it, 0f, 0f, 0f, 1.05f, s) }.build() } 
}
