package com.shelf.launcher.museum

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** What [MuseumRooms] has to know about a picture before it can frame it. */
class Hung(val slot: Slot, /** width / height of the cover; 0 = no picture. */ val aspect: Float, /** Only the small RetroAchievements icon: hung smaller, in a wide mat. */ val small: Boolean, /** 957: the game itself, for under the glass. */ val standing: Standing? = null)

/** 911: builds one room: walls, floor, ceiling, lamps, doors and what is on show in it. Pure geometry, no drawing. */
class MuseumRooms(private val plan: MuseumPlan, private val style: MuseumStyle, private val full: Boolean, private val volt: Boolean) {
    private val step = if (full) 0.19f else 0.36f
    private val round = if (full) 28 else 14

    /** 955: a wing's room is built lying to the north, as it was worked out, and turned at the end. */
    fun build(room: Room, hung: List<Hung>): List<Mesh> = room.made?.let { m -> made(m, hung.mapIndexed { i, h -> Hung(m.slots[i], h.aspect, h.small) }, room.turn) } ?: made(room, hung, null)

    private fun made(room: Room, hung: List<Hung>, turn: Turn?): List<Mesh> {
        val f = room.floor; val h = room.height
        val book = MeshBook()
        val lamps = lamps(room)
        val light = RoomLight(room, style.low, style.panel, lamps)
        // (Its doors as they lie before the turn: a hall's are in the middle of its two short walls; the entrance has up to three ways out.)
        val out = plan.doors.filter { it.south == room.id }.map { d -> if (turn == null) d else Door(d.south, d.north, 0f, f.z0) }
        val south = plan.doors.firstOrNull { it.north == room.id }?.let { Door(it.south, it.north, 0f, f.z1 + MuseumPlan.WALL) }

        // Floor and ceiling.
        val t = 1f / 2.4f
        Shapes.sheet(book.of(Look.FLOOR, style.floorTex), f.x0, 0f, f.z1, f.x1 - f.x0, 0f, 0f, 0f, 0f, f.z0 - f.z1, 0f, 1f, 0f, step * 1.15f, (f.x1 - f.x0) * t, (f.z1 - f.z0) * t, f.x0 * t, -f.z1 * t) { x, y, z -> light.at(x, y, z, 0f, 1f, 0f, style.floor) }
        val solid = book.of(Look.SOLID, "plain")
        Shapes.sheet(solid, f.x0, h, f.z0, f.x1 - f.x0, 0f, 0f, 0f, 0f, f.z1 - f.z0, 0f, -1f, 0f, 0.8f, 1f, 1f) { x, y, z -> light.at(x, y, z, 0f, -1f, 0f, style.ceiling) }
        // The long lit panel in the ceiling, in a frame.
        val pw = 0.55f; val pz0 = f.z0 + 1.1f; val pz1 = f.z1 - 1.1f
        Shapes.sheet(solid, f.cx - pw, h - 0.05f, pz0, pw * 2, 0f, 0f, 0f, 0f, pz1 - pz0, 0f, -1f, 0f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(PANEL, 1.7f) }
        val bars = ((pz1 - pz0) / 1.5f).toInt().coerceAtLeast(1)
        for (i in 1 until bars) { val z = pz0 + (pz1 - pz0) * i / bars; box(solid, light, f.cx - pw, h - 0.09f, z - 0.025f, f.cx + pw, h, z + 0.025f, style.trim, down = true) }
        listOf(-1f, 1f).forEach { s -> box(solid, light, f.cx + s * pw - 0.05f, h - 0.12f, pz0 - 0.05f, f.cx + s * pw + 0.05f, h, pz1 + 0.05f, style.trim, down = true) }
        listOf(pz0, pz1).forEach { z -> box(solid, light, f.cx - pw, h - 0.12f, z - 0.05f, f.cx + pw, h, z + 0.05f, style.trim, down = true) }

        // Walls, each from its first corner along ([ux], [uz]), looking in along the normal; with an opening where a way leads on.
        val wall = book.of(Look.SOLID, "wall"); val gold = book.of(Look.METAL, "gold")
        fun side(x: Float, z: Float, ux: Float, uz: Float, len: Float, nx: Float, nz: Float, door: Float?) {
            val from = if (ux != 0f) x else z
            fun part(a0: Float, a1: Float, y0: Float, y1: Float) = Shapes.sheet(wall, x + ux * a0, y0, z + uz * a0, ux * (a1 - a0), 0f, uz * (a1 - a0), 0f, y1 - y0, 0f, nx, 0f, nz, step, (a1 - a0) / 2f, (y1 - y0) / 2f, (from + a0) / 2f, y0 / 2f) { xx, y, zz -> light.at(xx, y, zz, nx, 0f, nz, style.wall) }
            fun block(a0: Float, a1: Float, y0: Float, y1: Float, thick: Float, trim: Boolean, down: Boolean = false) {
                val xa = x + ux * a0; val xb = x + ux * a1 + nx * thick; val za = z + uz * a0; val zb = z + uz * a1 + nz * thick
                if (trim) box(solid, light, minOf(xa, xb), y0, minOf(za, zb), maxOf(xa, xb), y1, maxOf(za, zb), style.trim, down = down)
                else shiny(gold, light, minOf(xa, xb), y0, minOf(za, zb), maxOf(xa, xb), y1, maxOf(za, zb))
            }
            if (door == null) { part(0f, len, 0f, h); block(0f, len, 0f, 0.17f, 0.035f, true) } else {
                val a = door - MuseumPlan.DOOR_W / 2; val b = door + MuseumPlan.DOOR_W / 2; val top = MuseumPlan.DOOR_H
                part(0f, a, 0f, h); part(b, len, 0f, h); part(a, b, top, h)
                // The frame around the opening.
                block(a - 0.09f, a, 0f, top + 0.09f, 0.05f, false); block(b, b + 0.09f, 0f, top + 0.09f, 0.05f, false); block(a, b, top, top + 0.09f, 0.05f, false)
                block(0f, a - 0.09f, 0f, 0.17f, 0.035f, true); block(b + 0.09f, len, 0f, 0.17f, 0.035f, true)
            }
            // (Skirting board above, the shadow gap under the ceiling here.)
            block(0f, len, h - 0.14f, h, 0.05f, true, down = true)
        }
        val wide = f.x1 - f.x0; val deep = f.z1 - f.z0
        fun way(nx: Float, nz: Float) = out.firstOrNull { it.nx == nx && it.nz == nz }
        side(f.x0, f.z0, 1f, 0f, wide, 0f, 1f, way(0f, -1f)?.let { it.x - f.x0 })
        side(f.x0, f.z1, 1f, 0f, wide, 0f, -1f, south?.let { it.x - f.x0 })
        side(f.x0, f.z0, 0f, 1f, deep, 1f, 0f, way(-1f, 0f)?.let { it.z - f.z0 })
        side(f.x1, f.z0, 0f, 1f, deep, -1f, 0f, way(1f, 0f)?.let { it.z - f.z0 })
        // The ways through the wall to the next rooms.
        out.forEach { d ->
            val w = MuseumPlan.DOOR_W / 2; val deepIn = MuseumPlan.WALL; val top = MuseumPlan.DOOR_H
            listOf(-w to 1f, w to -1f).forEach { (o, n) ->
                val (x, z) = d.at(o, deepIn); val nx = -d.nz * n; val nz = d.nx * n
                Shapes.sheet(solid, x, 0f, z, -d.nx * deepIn, 0f, -d.nz * deepIn, 0f, top, 0f, nx, 0f, nz, 0.5f, 1f, 1f) { xx, y, zz -> light.at(xx, y, zz, nx - d.nx * 0.4f, 0f, nz - d.nz * 0.4f, style.trim * 1.6f) }
            }
            val (x, z) = d.at(-w, deepIn)
            Shapes.sheet(solid, x, top, z, -d.nz * w * 2, 0f, d.nx * w * 2, -d.nx * deepIn, 0f, -d.nz * deepIn, 0f, -1f, 0f, 0.5f, 1f, 1f) { xx, y, zz -> light.at(xx, y, zz, 0f, -1f, 0f, style.trim) }
            val (fx, fz) = d.at(-w, 0f)
            Shapes.sheet(book.of(Look.FLOOR, style.floorTex), fx, 0f, fz, -d.nz * w * 2, 0f, d.nx * w * 2, d.nx * deepIn, 0f, d.nz * deepIn, 0f, 1f, 0f, 0.4f, w * 2 * t, deepIn * t, (if (d.nz != 0f) fx else fz) * t, -(if (d.nz != 0f) fz else fx) * t) { xx, y, zz -> light.at(xx, y, zz, 0f, 1f, 0f, style.floor) }
        }

        // The lamps on their rails.
        lamps.forEach { s ->
            Shapes.lathe(solid, s.x, h - 0.34f, s.z, floatArrayOf(0.055f, 0f, 0.065f, 0.02f, 0.065f, 0.2f, 0.02f, 0.22f, 0.02f, 0.34f), 10) { x, y, z, nx, ny, nz -> light.at(x, y, z, nx, ny, nz, Rgb(0.10f, 0.10f, 0.12f), false) }
            Shapes.lathe(solid, s.x, h - 0.335f, s.z, floatArrayOf(0f, 0f, 0.052f, 0f), 10) { _, _, _, _, _, _ -> RoomLight.plain(style.lamp, 2f) }
        }
        // The light in the air under the lamps over the pictures.
        if (full) room.slots.forEach { s ->
            val lx = s.x + s.nx * 1.75f; val lz = s.z + s.nz * 1.75f; val ly = h - 0.32f
            beam(book, lx, ly, lz, s.x + s.nx * 0.5f, 1.9f, s.z + s.nz * 0.5f, 0.55f)
        }
        lamps.groupBy { it.x }.forEach { (x, l) -> if (l.size > 1) box(solid, light, x - 0.025f, h - 0.05f, l.minOf { it.z } - 0.5f, x + 0.025f, h - 0.01f, l.maxOf { it.z } + 0.5f, Rgb(0.08f, 0.08f, 0.10f), down = true) }

        hung.forEach { exhibit(book, light, it) }
        when (room.kind) {
            RoomKind.ENTRANCE -> entrance(book, light, room)
            else -> hall(book, light, room)
        }
        // The names over the doors, on both sides of the wall.
        out.forEach { d -> letters(book, "sign:${room.id}:${d.north}", d.x - d.nx * 0.012f, sign(h), d.z - d.nz * 0.012f, -d.nx, -d.nz, 4.4f, 0.55f) }
        south?.let { d -> letters(book, "sign:${room.id}:${d.south}", d.x, sign(h), d.z - MuseumPlan.WALL - 0.012f, 0f, -1f, 4.4f, 0.55f) }
        return book.build(turn)
    }

    private fun sign(h: Float) = (MuseumPlan.DOOR_H + h) / 2 + 0.02f

    private fun lamps(room: Room): List<Spot> {
        val h = room.height
        val out = ArrayList<Spot>()
        val ways = if (room.kind == RoomKind.ENTRANCE) plan.doors.filter { it.south == room.id } else emptyList()
        room.slots.forEach { s ->
            val off = 1.75f
            out += Spot(s.x + s.nx * off, h - 0.3f, s.z + s.nz * off, s.x, 1.55f, s.z, style.lamp, style.power, 33f, 20f)
        }
        room.centre?.let { (x, z) -> out += Spot(x, h - 0.3f, z + 1.3f, x, 1.1f, z, style.lamp, style.power * 1.1f, 27f, 18f); out += Spot(x, h - 0.3f, z + 0.9f, x, 2.9f, room.floor.z0, style.lamp, style.power * 0.3f, 52f, 44f) }
        if (room.kind == RoomKind.ENTRANCE) {
            val f = room.floor
            out += Spot(MuseumPlan.VOLT_X, h - 0.3f, MuseumPlan.VOLT_Z + 1.4f, MuseumPlan.VOLT_X, 0.8f, MuseumPlan.VOLT_Z, style.lamp, style.power, 28f, 20f)
            out += Spot(MuseumPlan.DESK_X, h - 0.3f, MuseumPlan.VOLT_Z + 1.4f, MuseumPlan.DESK_X, 0.7f, MuseumPlan.VOLT_Z, style.lamp, style.power * 0.8f, 30f, 22f)
            // (958: on the table with the handhelds.)
            if (plan.held != null) out += Spot(0f, h - 0.3f, MuseumPlan.TABLE_Z + 1.5f, 0f, 0.8f, MuseumPlan.TABLE_Z, style.lamp, style.power * 0.9f, 32f, 24f)
            out += Spot(0f, h - 0.3f, 1.2f, 0f, 0f, 0.6f, style.lamp, style.power * 0.55f, 46f, 40f)
            // (955: on the side walls' words, or beside the way into a wing and on its name.)
            listOf(f.x0 to 1f, f.x1 to -1f).forEach { (x, n) ->
                val open = ways.any { it.nx == -n }
                listOf(-1f, 1f).forEach { s -> val z = s * (if (open) 2.3f else 1.3f); out += Spot(x + n * 1.9f, h - 0.3f, z, x, 2.0f, z, style.lamp, style.power * (if (open) 0.5f else 0.75f), 34f, 24f) }
                if (open) out += Spot(x + n * 1.5f, h - 0.3f, 0f, x, sign(h), 0f, style.lamp, style.power * 0.28f, 56f, 44f)
                // The words beside the way to the halls.
                out += Spot(-n * WORDS_X, h - 0.3f, f.z0 + 1.7f, -n * WORDS_X, WORDS_Y, f.z0, style.lamp, style.power * 0.5f, 42f, 30f)
            }
            out += Spot(0f, h - 0.3f, f.z0 + 1.5f, 0f, sign(h), f.z0, style.lamp, style.power * 0.28f, 56f, 44f)
        }
        return out
    }

    /** A framed cover with its plaque, and the trophy on its plinth beside it. */
    private fun exhibit(book: MeshBook, light: RoomLight, hung: Hung) {
        val s = hung.slot
        // From the picture's middle: a = to the right for someone looking at it, b = up, c = out of the wall.
        val rx = s.nz; val rz = -s.nx
        val maxW = 1.36f; val maxH = 1.5f; val cy = 1.86f
        val mat = if (hung.small) 0.20f else 0.065f
        val a = hung.aspect.takeIf { it > 0f } ?: 0.75f
        val w: Float; val hh: Float
        if (hung.small) { w = 0.74f; hh = 0.74f / a } else { val k = minOf((maxW - mat * 2) / a, maxH - mat * 2); w = a * k; hh = k }
        val iw = w / 2 + mat; val ih = hh / 2 + mat
        val key = s.exhibit.key
        fun px(x: Float, out: Float) = s.x + rx * x + s.nx * out
        fun pz(x: Float, out: Float) = s.z + rz * x + s.nz * out
        fun flat(m: MeshBuilder, x0: Float, y0: Float, ww: Float, hg: Float, out: Float, st: Float, alb: Rgb) =
            Shapes.sheet(m, px(x0, out), y0 + hg, pz(x0, out), rx * ww, 0f, rz * ww, 0f, -hg, 0f, s.nx, 0f, s.nz, st, 1f, 1f) { x, y, z -> light.at(x, y, z, s.nx, 0f, s.nz, alb, false) }
        fun own(m: MeshBuilder, x0: Float, y0: Float, ww: Float, hg: Float, out: Float, st: Float, c: Rgb) =
            Shapes.sheet(m, px(x0, out), y0 + hg, pz(x0, out), rx * ww, 0f, rz * ww, 0f, -hg, 0f, s.nx, 0f, s.nz, st, 1f, 1f) { x, y, z -> light.even(x, y, z, s.x, cy, s.z, s.nx, s.nz).let { RoomLight.plain(Rgb(it.r * c.r, it.g * c.g, it.b * c.b)) } }
        // The mat, then the picture on it (its colours as they are, only the light around it falls off).
        own(book.of(Look.SOLID, "plain"), -iw, cy - ih, iw * 2, ih * 2, 0.022f, 0.3f, if (hung.small) Rgb(0.11f, 0.125f, 0.17f) else Rgb(0.90f, 0.87f, 0.80f))
        own(book.of(Look.SOLID, "art:$key"), -w / 2, cy - hh / 2, w, hh, 0.032f, 0.2f, Rgb(1f, 1f, 1f))
        // The frame: a bent strip of gold around it, mitred at the corners. Inset from the mat's edge, and how far it stands out.
        val gold = book.of(Look.METAL, "gold")
        val prof = floatArrayOf(0f, 0.022f, -0.008f, 0.045f, 0.012f, 0.056f, 0.03f, 0.05f, 0.045f, 0.075f, 0.075f, 0.082f, 0.095f, 0.066f, 0.1f, 0f)
        val lit = 0.62f + 0.55f
        for (i in 0 until prof.size / 2 - 1) {
            val g0 = prof[i * 2]; val o0 = prof[i * 2 + 1]; val g1 = prof[i * 2 + 2]; val o1 = prof[i * 2 + 3]
            // The strip's own direction: along the wall outwards (dn) and out of the wall (dt).
            val dg = g1 - g0; val d0 = o1 - o0
            fun side(ax: Float, ay: Float, bx: Float, by: Float, ex: Float, ey: Float) {
                // ex, ey = outwards from the picture on this side; the normal of a strip going outwards and up is (-d0, dg).
                val nx = rx * ex * -d0 + s.nx * dg; val ny = ey * -d0; val nz = rz * ex * -d0 + s.nz * dg
                val c = RoomLight.way(nx, ny, nz, lit * (if (ey < 0) 0.72f else 1f))
                val q0 = gold.corner(px(ax * iw + (if (ax > 0) g0 else -g0), o0), cy + ay * ih + (if (ay > 0) g0 else -g0), pz(ax * iw + (if (ax > 0) g0 else -g0), o0), 0f, 0f, c)
                val q1 = gold.corner(px(bx * iw + (if (bx > 0) g0 else -g0), o0), cy + by * ih + (if (by > 0) g0 else -g0), pz(bx * iw + (if (bx > 0) g0 else -g0), o0), 0f, 0f, c)
                val q2 = gold.corner(px(bx * iw + (if (bx > 0) g1 else -g1), o1), cy + by * ih + (if (by > 0) g1 else -g1), pz(bx * iw + (if (bx > 0) g1 else -g1), o1), 0f, 0f, c)
                val q3 = gold.corner(px(ax * iw + (if (ax > 0) g1 else -g1), o1), cy + ay * ih + (if (ay > 0) g1 else -g1), pz(ax * iw + (if (ax > 0) g1 else -g1), o1), 0f, 0f, c)
                gold.quad(q0, q3, q2, q1)
            }
            side(-1f, -1f, 1f, -1f, 0f, -1f); side(1f, -1f, 1f, 1f, 1f, 0f); side(1f, 1f, -1f, 1f, 0f, 1f); side(-1f, 1f, -1f, -1f, -1f, 0f)
        }
        // 956: the day it was mastered, on a gold plate let into the frame's lower side (a thin edge of metal around it).
        if (s.exhibit.engraved != null) {
            val dw = minOf(0.72f, iw * 2 + 0.1f); val dh = dw * 112f / 512f; val dy = cy - ih - 0.05f - dh / 2; val e = 0.009f; val c = RoomLight.way(s.nx, 0.55f, s.nz, 1.15f)
            Shapes.sheet(gold, px(-dw / 2 - e, 0.088f), dy + dh + e, pz(-dw / 2 - e, 0.088f), rx * (dw + e * 2), 0f, rz * (dw + e * 2), 0f, -dh - e * 2, 0f, s.nx, 0f, s.nz, 9f, 0f, 0f) { _, _, _ -> c }
            flat(book.of(Look.SOLID, "date:$key"), -dw / 2, dy, dw, dh, 0.093f, 0.3f, Rgb(1.0f, 0.98f, 0.93f))
        }
        // The shadow the frame throws on the wall.
        val sw = iw + 0.1f; val sh = ih + 0.1f
        Shapes.sheet(book.of(Look.BLEND, "shade"), px(-sw * 1.16f, 0.006f), cy + sh * 1.02f, pz(-sw * 1.16f, 0.006f), rx * sw * 2.32f, 0f, rz * sw * 2.32f, 0f, -sh * 2.2f, 0f, s.nx, 0f, s.nz, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(0f, 0f, 0f), 1f, 190) }
        // The plaque.
        val pw = 1.16f; val ph = 0.3625f; val py = 0.60f
        flat(book.of(Look.SOLID, "plaque:$key"), -pw / 2, py, pw, ph, 0.03f, 0.4f, Rgb(0.9f, 0.9f, 0.9f))
        val m = 0.014f
        listOf(floatArrayOf(-pw / 2 - m, py - m, pw + m * 2, m), floatArrayOf(-pw / 2 - m, py + ph, pw + m * 2, m), floatArrayOf(-pw / 2 - m, py, m, ph), floatArrayOf(pw / 2, py, m, ph)).forEach { r ->
            val c = RoomLight.way(s.nx, 0.35f, s.nz, 1f)
            Shapes.sheet(gold, px(r[0], 0.036f), r[1] + r[3], pz(r[0], 0.036f), rx * r[2], 0f, rz * r[2], 0f, -r[3], 0f, s.nx, 0f, s.nz, 9f, 0f, 0f) { _, _, _ -> c }
        }
        // The plinth and the trophy under glass.
        val top = 0.98f; val half = 0.2f
        plinth(book, light, s.sideX, s.sideZ, half, top)
        if (s.exhibit.kind != RoomKind.MASTERY || !itself(book, light, hung, s.sideX, top, s.sideZ)) stands(s.exhibit.kind, book, s.sideX, top, s.sideZ, 0.36f, light, s.nx, s.nz)
        glass(book, s.sideX, top, s.sideZ, 0.17f, 0.46f)
    }

    /** 957: the mastered game itself on a gold foot: its case, a little larger than life and turned so its side shows, or its console in small. False = neither is known. */
    private fun itself(book: MeshBook, light: RoomLight, hung: Hung, x: Float, y: Float, z: Float): Boolean {
        val s = hung.slot; val st = hung.standing ?: return false
        // (Only RetroAchievements' little icon: blown up over a case it is a blur, so its console stands there.)
        val g = st.case?.takeIf { !hung.small || st.console == null }; if (g == null && st.console == null) return false
        val gold = book.of(Look.METAL, "gold"); val round = if (full) 32 else 16; val foot = 0.052f
        Shapes.lathe(gold, x, y, z, floatArrayOf(0.135f, 0f, 0.135f, 0.012f, 0.122f, 0.018f, 0.118f, 0.036f, 0.126f, 0.042f, 0.126f, foot, 0f, foot), round) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1.05f) }
        if (g == null) { st.console!!.mini(book, light, x, y + foot, z, s.nx, s.nz, 0.25f, 0.30f, full); return true }
        val k = minOf(0.305f / (g.hMm / 1000f), 0.245f / (g.wMm / 1000f)); val tall = g.hMm / 1000f * k
        val yaw = kotlin.math.atan2(s.nx, s.nz) + 0.42f; val cy = cos(yaw); val sy = sin(yaw); val lean = 0.10f; val cl = cos(lean); val sl = sin(lean)
        fun put(a: Float, b: Float, c: Float): FloatArray { val u = b * k + tall / 2; val b1 = u * cl; val c1 = c * k - u * sl + tall / 2 * sl; return floatArrayOf(x + a * k * cy + c1 * sy, y + foot + 0.004f + b1, z - a * k * sy + c1 * cy) }
        // The cover cut to the case's own shape.
        val own = hung.aspect.takeIf { it > 0f } ?: 0.75f; val want = g.wMm / g.hMm
        GameCase.build(book, g, "art:${s.exhibit.key}", st.spine?.let { "side:${s.exhibit.key}" }, null, if (own > want) want / own to 1f else 1f to own / want, ::put)
        // Two gold pins hold it in front, a rod behind.
        val t = g.tMm / 1000f * k
        for (a in floatArrayOf(-0.3f, 0.3f)) { val q = put(a * g.wMm / 1000f, 0f, g.tMm / 2000f + 0.004f / k); Shapes.lathe(gold, q[0], y + foot, q[2], floatArrayOf(0.005f, 0f, 0.005f, 0.022f, 0f, 0.027f), 8) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1f) } }
        val b = put(0f, 0f, -g.tMm / 2000f - 0.02f / k); Shapes.rod(gold, listOf(floatArrayOf(b[0] - sy * t * 0.2f, y + foot, b[2] - cy * t * 0.2f), floatArrayOf(b[0], y + foot + tall * 0.62f, b[2])), 0.005f, 6) { nx, ny, nz -> RoomLight.way(nx, ny, nz, 0.9f) }
        return true
    }

    private fun plinth(book: MeshBook, light: RoomLight, x: Float, z: Float, half: Float, top: Float) {
        val solid = book.of(Look.SOLID, "plain")
        shade(book, x, z, half * 2.1f)
        box(solid, light, x - half * 0.92f, 0f, z - half * 0.92f, x + half * 0.92f, 0.08f, z + half * 0.92f, style.trim * 0.7f)
        box(solid, light, x - half, 0.08f, z - half, x + half, top, z + half, if (style == MuseumStyle.MARBLE) Rgb(0.93f, 0.91f, 0.86f) else if (style == MuseumStyle.WOOD) Rgb(0.42f, 0.31f, 0.21f) else style.trim * 1.9f, step = 0.3f)
        val gold = book.of(Look.METAL, "gold")
        shiny(gold, light, x - half - 0.008f, top - 0.05f, z - half - 0.008f, x + half + 0.008f, top - 0.035f, z + half + 0.008f)
    }

    /** A cup with two handles on a dark foot. [along]: the handles stand along x. */
    private fun trophy(book: MeshBook, x: Float, y: Float, z: Float, tall: Float, light: RoomLight, along: Boolean) {
        val k = tall
        val solid = book.of(Look.SOLID, "plain")
        Shapes.lathe(solid, x, y, z, floatArrayOf(0.27f * k, 0f, 0.27f * k, 0.1f * k, 0.22f * k, 0.13f * k, 0f, 0.13f * k), round) { xx, yy, zz, nx, ny, nz -> light.at(xx, yy, zz, nx, ny, nz, Rgb(0.10f, 0.09f, 0.11f), false) }
        val gold = book.of(Look.METAL, "gold")
        val p = floatArrayOf(
            0.17f, 0.13f, 0.17f, 0.16f, 0.09f, 0.19f, 0.045f, 0.25f, 0.04f, 0.33f, 0.075f, 0.36f, 0.075f, 0.385f, 0.045f, 0.41f, 0.06f, 0.44f,
            0.15f, 0.49f, 0.215f, 0.57f, 0.25f, 0.68f, 0.262f, 0.80f, 0.268f, 0.93f, 0.292f, 0.965f, 0.292f, 1.0f, 0.262f, 1.0f, 0.245f, 0.94f, 0.23f, 0.75f, 0.16f, 0.60f, 0f, 0.56f
        )
        Shapes.lathe(gold, x, y, z, FloatArray(p.size) { p[it] * k }, round) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1.12f) }
        listOf(-1f, 1f).forEach { s ->
            val pts = (0..10).map { i ->
                val a = -1.15f + i * 2.35f / 10f
                val out = (0.245f + 0.17f * cos(a) - 0.055f) * k * s; val up = (0.72f + 0.19f * sin(a)) * k
                if (along) floatArrayOf(x + out, y + up, z) else floatArrayOf(x, y + up, z + out)
            }
            Shapes.rod(gold, if (s > 0) pts else pts.reversed(), 0.021f * k, if (full) 8 else 5) { nx, ny, nz -> RoomLight.way(nx, ny, nz, 1.05f) }
        }
    }

    /** What stands under the glass, and big at the end: a cup for a mastery, and for the wings their own sign. ([nx], [nz]): the way it looks. */
    private fun stands(kind: RoomKind, book: MeshBook, x: Float, y: Float, z: Float, tall: Float, light: RoomLight, nx: Float, nz: Float) = when (kind) {
        RoomKind.PLAYED -> hourglass(book, x, y, z, tall, light)
        RoomKind.FINISHED -> star(book, x, y, z, tall, light, nx, nz)
        RoomKind.CONSOLES -> handheld(book, x, y, z, tall, light, nx, nz)
        else -> trophy(book, x, y, z, tall, light, along = nx == 0f)
    }

    private fun foot(book: MeshBook, x: Float, y: Float, z: Float, k: Float, light: RoomLight) =
        Shapes.lathe(book.of(Look.SOLID, "plain"), x, y, z, floatArrayOf(0.27f * k, 0f, 0.27f * k, 0.1f * k, 0.22f * k, 0.13f * k, 0f, 0.13f * k), round) { xx, yy, zz, nx, ny, nz -> light.at(xx, yy, zz, nx, ny, nz, Rgb(0.10f, 0.09f, 0.11f), false) }

    /** 955: the time you gave a game: two glass bulbs between gold plates, the sand in the lower one. */
    private fun hourglass(book: MeshBook, x: Float, y: Float, z: Float, k: Float, light: RoomLight) {
        foot(book, x, y, z, k, light)
        val gold = book.of(Look.METAL, "gold"); val way: (Float, Float, Float, Float, Float, Float) -> Int = { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1.1f) }
        listOf(0.13f, 0.90f).forEach { h -> Shapes.lathe(gold, x, y + h * k, z, floatArrayOf(0f, 0f, 0.27f, 0f, 0.285f, 0.02f, 0.285f, 0.05f, 0.27f, 0.07f, 0f, 0.07f).let { p -> FloatArray(p.size) { p[it] * k } }, round, way) }
        repeat(3) { i -> val a = (i * 2f / 3f + 0.5f) * PI.toFloat(); val ox = cos(a) * 0.235f * k; val oz = sin(a) * 0.235f * k
            Shapes.lathe(gold, x + ox, y + 0.2f * k, z + oz, floatArrayOf(0.018f * k, 0f, 0.018f * k, 0.70f * k), 8, way) }
        fun bulb(m: MeshBuilder, h0: Float, h1: Float, colour: (Float, Float, Float, Float, Float, Float) -> Int) {
            // (A neck of 0.03 in the middle, 0.19 at its widest.)
            val n = 7
            Shapes.lathe(m, x, y, z, FloatArray((n + 1) * 2) { i -> val h = h0 + (h1 - h0) * (i / 2) / n; if (i % 2 == 1) h * k else { val d = kotlin.math.abs(h - 0.55f) / 0.35f; (0.03f + 0.165f * sin((d * 0.62f).coerceAtMost(0.62f) * PI.toFloat())) * k } }, round, colour)
        }
        val sand = Rgb(0.98f, 0.66f, 0.22f)
        bulb(book.of(Look.SOLID, "plain"), 0.20f, 0.40f) { xx, yy, zz, nx, ny, nz -> light.at(xx, yy, zz, nx, ny, nz, sand * 1.3f, false) }
        val silver = book.of(Look.METAL, "silver")
        bulb(silver, 0.40f, 0.55f) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 0.95f) }
        bulb(silver, 0.55f, 0.90f) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 0.95f) }
    }

    /** 955: a game you finished: a cut gold star on its foot. */
    private fun star(book: MeshBook, x: Float, y: Float, z: Float, k: Float, light: RoomLight, nx: Float, nz: Float) {
        foot(book, x, y, z, k, light)
        val gold = book.of(Look.METAL, "gold"); val rx = nz; val rz = -nx
        Shapes.lathe(gold, x, y + 0.13f * k, z, floatArrayOf(0.15f * k, 0f, 0.05f * k, 0.05f * k, 0.03f * k, 0.18f * k, 0.03f * k, 0.38f * k), round) { _, _, _, ax, ay, az -> RoomLight.way(ax, ay, az, 1.1f) }
        val cy = y + 0.64f * k
        fun rim(i: Int): Pair<Float, Float> { val a = (0.5f + i / 5f) * PI.toFloat(); val rr = (if (i % 2 == 0) 0.36f else 0.155f) * k; return cos(a) * rr to sin(a) * rr }
        listOf(1f, -1f).forEach { s ->
            for (i in 0 until 10) {
                val (a0, b0) = rim(i); val (a1, b1) = rim((i + 1) % 10); val d = 0.095f * k * s
                // The facet from the raised middle to two corners of the rim: its way is the cross of its two edges.
                val ux = a0; val uy = b0; val uo = -d; val vx = a1; val vy = b1; val vo = -d
                val na = (uy * vo - uo * vy) * s; val nb = (uo * vx - ux * vo) * s; val no = (ux * vy - uy * vx) * s
                val c = RoomLight.way(rx * na + nx * no, nb, rz * na + nz * no, 1.15f)
                val m = gold.corner(x + nx * d, cy, z + nz * d, 0f, 0f, c)
                val p = gold.corner(x + rx * a0, cy + b0, z + rz * a0, 0f, 0f, c); val q = gold.corner(x + rx * a1, cy + b1, z + rz * a1, 0f, 0f, c)
                if (s > 0) gold.tri(m, p, q) else gold.tri(m, q, p)
            }
        }
    }

    /** 955: your consoles: a small handheld of no make, standing up. */
    private fun handheld(book: MeshBook, x: Float, y: Float, z: Float, k: Float, light: RoomLight, nx: Float, nz: Float) {
        foot(book, x, y, z, k, light)
        val navy = book.of(Look.METAL, "navy"); val ink = book.of(Look.METAL, "ink"); val gold = book.of(Look.METAL, "gold")
        val way: (Float, Float, Float) -> Int = { ax, ay, az -> RoomLight.way(ax, ay, az, 1.1f) }
        val rx = nz; val rz = -nx
        fun piece(m: MeshBuilder, a: Float, b: Float, o: Float, w: Float, h: Float, d: Float, r: Float, cuts: Int, c: (Float, Float, Float) -> Int = way) =
            Shapes.pillow(m, x + (rx * a + nx * o) * k, y + b * k, z + (rz * a + nz * o) * k, (if (rx != 0f) w else d) * k, h * k, (if (rx != 0f) d else w) * k, r * k, cuts, c)
        // (On a small gold stand: it hung in the air over its foot.)
        Shapes.lathe(gold, x, y + 0.13f * k, z, floatArrayOf(0.15f * k, 0f, 0.05f * k, 0.04f * k, 0.035f * k, 0.10f * k, 0.035f * k, 0.22f * k), round) { _, _, _, ax, ay, az -> RoomLight.way(ax, ay, az, 1.1f) }
        piece(navy, 0f, 0.53f, 0f, 0.86f, 0.46f, 0.15f, 0.07f, if (full) 7 else 4)
        piece(ink, 0f, 0.54f, 0.06f, 0.46f, 0.34f, 0.05f, 0.02f, 3)
        // The lit screen.
        piece(book.of(Look.SOLID, "plain"), 0f, 0.54f, 0.08f, 0.39f, 0.27f, 0.02f, 0.008f, 3) { _, up, _ -> RoomLight.plain(Rgb(1f, 0.74f, 0.38f), 0.95f + up * 0.08f) }
        piece(gold, -0.33f, 0.57f, 0.075f, 0.13f, 0.042f, 0.03f, 0.012f, 3); piece(gold, -0.33f, 0.57f, 0.075f, 0.042f, 0.13f, 0.03f, 0.012f, 3)
        listOf(0.33f to 0.62f, 0.33f to 0.52f, 0.28f to 0.57f, 0.38f to 0.57f).forEach { (a, b) -> piece(gold, a, b, 0.075f, 0.045f, 0.045f, 0.03f, 0.014f, 3) }
    }

    private fun glass(book: MeshBook, x: Float, y: Float, z: Float, half: Float, tall: Float) {
        val g = book.of(Look.BLEND, "glass")
        val c = RoomLight.plain(Rgb(0.95f, 0.98f, 1f), 1f, 255)
        fun pane(ax: Float, az: Float, ux: Float, uz: Float, nx: Float, nz: Float) = Shapes.sheet(g, ax, y + tall, az, ux, 0f, uz, 0f, -tall, 0f, nx, 0f, nz, 9f, 1f, 1f) { _, _, _ -> c }
        pane(x - half, z + half, half * 2, 0f, 0f, 1f); pane(x + half, z - half, -half * 2, 0f, 0f, -1f)
        pane(x + half, z + half, 0f, -half * 2, 1f, 0f); pane(x - half, z - half, 0f, half * 2, -1f, 0f)
        Shapes.sheet(g, x - half, y + tall, z + half, half * 2, 0f, 0f, 0f, 0f, -half * 2, 0f, 1f, 0f, 9f, 1f, 1f) { _, _, _ -> c }
    }

    /** The soft dark patch where something stands. */
    private fun shade(book: MeshBook, x: Float, z: Float, r: Float, rz: Float = r) =
        Shapes.sheet(book.of(Look.BLEND, "shade"), x - r, 0.004f, z + rz, r * 2, 0f, 0f, 0f, 0f, -rz * 2, 0f, 1f, 0f, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(0f, 0f, 0f), 1f, 215) }

    /** Gold letters on a wall (a picture with a clear background). */
    private fun letters(book: MeshBook, tex: String, x: Float, y: Float, z: Float, nx: Float, nz: Float, w: Float, h: Float) {
        val rx = nz; val rz = -nx
        Shapes.sheet(book.of(Look.BLEND, tex), x - rx * w / 2, y + h / 2, z - rz * w / 2, rx * w, 0f, rz * w, 0f, -h, 0f, nx, 0f, nz, 9f, 1f, 1f) { _, _, _ -> RoomLight.plain(Rgb(1f, 1f, 1f), 1f) }
    }

    private fun hall(book: MeshBook, light: RoomLight, room: Room) {
        val f = room.floor
        val solid = book.of(Look.SOLID, "plain")
        room.solids.filter { it.x1 - it.x0 > 1.5f }.forEach { b ->
            shade(book, b.cx, b.cz, 1.05f, 0.5f)
            box(solid, light, b.x0, 0.38f, b.z0, b.x1, 0.47f, b.z1, if (style == MuseumStyle.MARBLE) Rgb(0.32f, 0.24f, 0.18f) else Rgb(0.42f, 0.20f, 0.17f), step = 0.3f, down = true)
            listOf(b.x0 + 0.18f, b.x1 - 0.26f).forEach { x -> box(solid, light, x, 0f, b.z0 + 0.06f, x + 0.08f, 0.38f, b.z1 - 0.06f, Rgb(0.10f, 0.10f, 0.12f)) }
        }
        room.centre?.let { (x, z) ->
            shade(book, x, z, 1.1f)
            box(solid, light, x - 0.56f, 0f, z - 0.56f, x + 0.56f, 0.12f, z + 0.56f, style.trim * 0.8f, step = 0.3f)
            box(solid, light, x - 0.42f, 0.12f, z - 0.42f, x + 0.42f, 0.86f, z + 0.42f, if (style == MuseumStyle.MARBLE) Rgb(0.93f, 0.91f, 0.86f) else if (style == MuseumStyle.WOOD) Rgb(0.42f, 0.31f, 0.21f) else style.trim * 1.9f, step = 0.3f)
            shiny(book.of(Look.METAL, "gold"), light, x - 0.43f, 0.80f, z - 0.43f, x + 0.43f, 0.82f, z + 0.43f)
            // (Nothing mastered: the stand waits empty.)
            if (room.slots.isNotEmpty()) stands(room.kind, book, x, 0.86f, z, 1.02f, light, 0f, 1f)
            letters(book, "end", f.cx, 3.35f, f.z0 + 0.012f, 0f, 1f, 4.0f, 0.5f)
        }
    }

    private fun entrance(book: MeshBook, light: RoomLight, room: Room) {
        val f = room.floor
        val solid = book.of(Look.SOLID, "plain")
        val gold = book.of(Look.METAL, "gold")
        // (955: beside the way to the halls, where you look when you come in; they hung on the side walls behind your shoulders.)
        letters(book, "wall:left", -WORDS_X, WORDS_Y, f.z0 + 0.012f, 0f, 1f, 3.5f, 1.75f)
        letters(book, "wall:right", WORDS_X, WORDS_Y, f.z0 + 0.012f, 0f, 1f, 3.5f, 1.75f)
        // Where there is no wing yet: what would open it.
        if (plan.doors.none { it.south == room.id && it.nx < 0 }) letters(book, "wall:west", f.x0 + 0.012f, 2.0f, 0f, 1f, 0f, 5.2f, 2.6f)
        if (plan.doors.none { it.south == room.id && it.nx > 0 }) letters(book, "wall:east", f.x1 - 0.012f, 2.0f, 0f, -1f, 0f, 5.2f, 2.6f)
        // The round stand where Volt (or a trophy) stands, the desk across from it, and green in the corners.
        val z = MuseumPlan.VOLT_Z; val vx = MuseumPlan.VOLT_X
        shade(book, vx, z, 1.15f)
        Shapes.lathe(solid, vx, 0f, z, floatArrayOf(0.62f, 0f, 0.62f, 0.10f, 0.54f, 0.10f, 0.54f, 0.46f, 0.58f, 0.49f, 0.58f, 0.52f, 0f, 0.52f), 40) { x, y, zz, nx, ny, nz -> light.at(x, y, zz, nx, ny, nz, if (style == MuseumStyle.MARBLE) Rgb(0.93f, 0.91f, 0.86f) else style.trim * 1.9f, false) }
        Shapes.lathe(gold, vx, 0f, z, floatArrayOf(0.545f, 0.40f, 0.555f, 0.415f, 0.545f, 0.43f), 40) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1f) }
        if (volt) voltBody(book, vx, 0.52f, z, 1.15f) else trophy(book, vx, 0.52f, z, 0.95f, light, along = true)
        desk(book, light, MuseumPlan.DESK_X, z)
        if (plan.held != null) table(book, light)
        listOf(-4.55f, 4.55f).forEach { x -> listOf(-3.55f, 3.55f).forEach { pz -> plant(book, light, x, pz) } }
        // The big closed doors you came in by.
        val zz = f.z1
        box(solid, light, -1.45f, 0f, zz - 0.06f, 1.45f, 3.3f, zz, style.trim * 1.2f)
        listOf(-1f, 1f).forEach { s ->
            val x0 = if (s < 0) -1.3f else 0.02f
            box(solid, light, x0, 0.02f, zz - 0.10f, x0 + 1.28f, 3.15f, zz - 0.06f, Rgb(0.36f, 0.22f, 0.13f), step = 0.4f)
            listOf(0.25f to 1.2f, 1.62f to 1.3f).forEach { (y, hh) -> box(solid, light, x0 + 0.18f, y, zz - 0.125f, x0 + 1.10f, y + hh, zz - 0.10f, Rgb(0.44f, 0.27f, 0.16f), step = 0.4f) }
            Shapes.rod(gold, listOf(floatArrayOf(s * 0.10f, 1.75f, zz - 0.17f), floatArrayOf(s * 0.101f, 1.4f, zz - 0.18f), floatArrayOf(s * 0.10f, 1.05f, zz - 0.17f)), 0.02f, 8) { nx, ny, nz -> RoomLight.way(nx, ny, nz, 1f) }
        }
        shiny(gold, light, -1.52f, 0f, zz - 0.09f, -1.45f, 3.37f, zz); shiny(gold, light, 1.45f, 0f, zz - 0.09f, 1.52f, 3.37f, zz); shiny(gold, light, -1.45f, 3.3f, zz - 0.09f, 1.45f, 3.37f, zz)
    }

    /** 958: the table in the middle with your real handheld on it (it is drawn on its own: [HandheldStand]). */
    private fun table(book: MeshBook, light: RoomLight) {
        val t = MuseumPlan.TABLE; val solid = book.of(Look.SOLID, "plain"); val gold = book.of(Look.METAL, "gold"); val h = MuseumPlan.TABLE_H
        val body = if (style == MuseumStyle.MARBLE) Rgb(0.93f, 0.91f, 0.86f) else if (style == MuseumStyle.WOOD) Rgb(0.34f, 0.24f, 0.16f) else style.trim * 1.9f
        val top = if (style == MuseumStyle.MARBLE) Rgb(0.46f, 0.33f, 0.22f) else Rgb(0.52f, 0.37f, 0.25f)
        shade(book, t.cx, t.cz, 0.88f, 0.62f)
        box(solid, light, t.x0 + 0.10f, 0f, t.z0 + 0.08f, t.x1 - 0.10f, 0.08f, t.z1 - 0.08f, style.trim * 0.8f, step = 0.3f)
        box(solid, light, t.x0 + 0.06f, 0.08f, t.z0 + 0.05f, t.x1 - 0.06f, h - 0.06f, t.z1 - 0.05f, body, step = 0.2f)
        shiny(gold, light, t.x0 + 0.05f, h - 0.075f, t.z0 + 0.04f, t.x1 - 0.05f, h - 0.055f, t.z1 - 0.04f)
        Shapes.slab(book.of(Look.SOLID, if (style == MuseumStyle.MARBLE) "plain" else Sculpt.TABLE), t.x0, h - 0.055f, t.z0, t.x1, h, t.z1, 0.012f) { x, y, z, nx, ny, nz -> light.at(x, y, z, nx, ny, nz, if (style == MuseumStyle.MARBLE) top else Rgb(1f, 1f, 1f), false) }
        letters(book, "handheld", t.cx, 0.56f, t.z1 - 0.038f, 0f, 1f, 0.94f, 0.235f)
    }

    /** A cone of light in the air from a lamp towards its picture. */
    private fun beam(book: MeshBook, x: Float, y: Float, z: Float, tx: Float, ty: Float, tz: Float, wide: Float) {
        val m = book.of(Look.GLOW, "beam"); val n = 18
        val c = RoomLight.plain(style.lamp, 0.075f)
        val first = m.size
        for (i in 0..n) {
            val a = -i * 2 * PI.toFloat() / n; val dx = cos(a); val dz = sin(a)
            m.corner(x + dx * 0.05f, y, z + dz * 0.05f, i.toFloat() / n, 0f, c); m.corner(tx + dx * wide, ty, tz + dz * wide, i.toFloat() / n, 1f, c)
        }
        for (i in 0 until n) { val a = first + i * 2; m.quad(a, a + 1, a + 3, a + 2) }
    }

    /** The desk with its lamp. */
    private fun desk(book: MeshBook, light: RoomLight, x: Float, z: Float) {
        val solid = book.of(Look.SOLID, "plain"); val gold = book.of(Look.METAL, "gold")
        val wood = if (style == MuseumStyle.MARBLE) Rgb(0.42f, 0.30f, 0.20f) else Rgb(0.34f, 0.21f, 0.13f)
        shade(book, x, z, 1.35f, 0.75f)
        box(solid, light, x - 0.92f, 0f, z - 0.26f, x + 0.92f, 0.92f, z + 0.26f, wood, step = 0.3f)
        listOf(-0.6f, 0f, 0.6f).forEach { o -> box(solid, light, x + o - 0.26f, 0.12f, z + 0.26f, x + o + 0.26f, 0.80f, z + 0.28f, wood * 1.35f, step = 0.3f) }
        box(solid, light, x - 1.0f, 0.92f, z - 0.34f, x + 1.0f, 0.98f, z + 0.34f, if (style == MuseumStyle.MARBLE) Rgb(0.92f, 0.90f, 0.86f) else Rgb(0.13f, 0.13f, 0.16f), step = 0.3f, down = true)
        shiny(gold, light, x - 0.93f, 0.90f, z - 0.27f, x + 0.93f, 0.92f, z + 0.27f)
        // A small lamp with a lit shade, and a bell.
        Shapes.lathe(gold, x + 0.66f, 0.98f, z, floatArrayOf(0.10f, 0f, 0.10f, 0.015f, 0.02f, 0.03f, 0.013f, 0.05f, 0.013f, 0.30f), 16) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1.1f) }
        Shapes.lathe(solid, x + 0.66f, 1.24f, z, floatArrayOf(0.15f, 0f, 0.09f, 0.17f, 0f, 0.17f), 20) { _, yy, _, _, _, _ -> RoomLight.plain(Rgb(1f, 0.82f, 0.52f), if (yy < 1.3f) 1.95f else 1.45f) }
        Shapes.lathe(gold, x - 0.5f, 0.98f, z + 0.08f, floatArrayOf(0.06f, 0f, 0.058f, 0.02f, 0.04f, 0.045f, 0.01f, 0.055f, 0.008f, 0.07f, 0f, 0.072f), 16) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1.15f) }
    }

    /** A plant in a pot: bent leaves around the middle. */
    private fun plant(book: MeshBook, light: RoomLight, x: Float, z: Float) {
        val solid = book.of(Look.SOLID, "plain"); val leaf = book.of(Look.SOLID, "leaf")
        shade(book, x, z, 0.62f)
        Shapes.lathe(solid, x, 0f, z, floatArrayOf(0.19f, 0f, 0.27f, 0.42f, 0.29f, 0.44f, 0.29f, 0.50f, 0.25f, 0.50f, 0.25f, 0.46f, 0f, 0.46f), round) { xx, y, zz, nx, ny, nz -> light.at(xx, y, zz, nx, ny, nz, if (y > 0.455f && nx * nx + nz * nz < 0.1f) Rgb(0.10f, 0.07f, 0.05f) else Rgb(0.55f, 0.53f, 0.50f), false) }
        val n = if (full) 17 else 10; val cuts = if (full) 7 else 4
        repeat(n) { i ->
            val a = i * 2.39996f; val up = 0.55f + 0.45f * ((i * 7) % n) / n; val len = 0.62f + 0.38f * up; val wide = 0.075f + 0.02f * (i % 3)
            val dx = cos(a); val dz = sin(a)
            listOf(1f, -1f).forEach { side ->
                val first = leaf.size
                for (k in 0..cuts) {
                    val t = k.toFloat() / cuts
                    val out = (0.10f + 0.36f * (1.15f - up)) * t + 0.10f * t * t * t; val y = 0.46f + len * (1.35f * t - 0.55f * t * t * (1.3f - up))
                    val w = wide * sin((0.12f + 0.88f * t) * PI.toFloat()).coerceAtLeast(0f)
                    val c = light.at(x + dx * out, y, z + dz * out, -dx * 0.4f * side, 0.8f * side, -dz * 0.4f * side, Rgb(0.24f, 0.46f, 0.25f) * (0.75f + 0.5f * t), false)
                    leaf.corner(x + dx * out - dz * w, y, z + dz * out + dx * w, 0f, t, c); leaf.corner(x + dx * out + dz * w, y, z + dz * out - dx * w, 1f, t, c)
                }
                for (k in 0 until cuts) { val q = first + k * 2; if (side > 0) leaf.quad(q, q + 1, q + 3, q + 2) else leaf.quad(q, q + 2, q + 3, q + 1) }
            }
        }
    }

    companion object {
        /** The words on both sides of the way to the halls. */
        const val WORDS_X = 3.25f
        const val WORDS_Y = 2.95f
        private val PANEL = Rgb(1f, 0.98f, 0.94f)

        /**
         * Volt in 3D (the same little battery as [com.shelf.launcher.ui.VoltBuddy]): feet at [y], [tall] high, looking towards +z.
         * [step] -1..1 swings the feet and arms (third person).
         */
        fun voltBody(book: MeshBook, x: Float, y: Float, z: Float, tall: Float, step: Float = 0f) {
            val k = tall
            val shell = book.of(Look.METAL, "navy"); val dark = book.of(Look.METAL, "ink"); val cap = book.of(Look.METAL, "silver"); val face = book.of(Look.SOLID, "voltface")
            val way: (Float, Float, Float) -> Int = { nx, ny, nz -> RoomLight.way(nx, ny, nz, 1f) }
            Shapes.pillow(shell, x, y + 0.50f * k, z, 0.62f * k, 0.72f * k, 0.46f * k, 0.17f * k, 9, way)
            Shapes.lathe(cap, x, y + 0.84f * k, z, floatArrayOf(0.13f * k, 0f, 0.13f * k, 0.08f * k, 0.11f * k, 0.105f * k, 0f, 0.105f * k), 18) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 1f) }
            listOf(-1f, 1f).forEach { s ->
                val swing = step * s
                Shapes.pillow(dark, x + s * 0.15f * k, y + 0.07f * k + kotlin.math.max(0f, swing) * 0.05f * k, z + 0.03f * k + swing * 0.12f * k, 0.17f * k, 0.14f * k, 0.25f * k, 0.06f * k, 4, way)
                Shapes.pillow(dark, x + s * 0.36f * k, y + 0.43f * k, z + 0.02f * k - swing * 0.10f * k, 0.12f * k, 0.26f * k, 0.14f * k, 0.055f * k, 4, way)
            }
            // The face: a dark glass bent a little around the front, with the lit eyes, the mouth and the charge painted on it.
            val n = 8; val first = face.size
            for (j in 0..1) for (i in 0..n) {
                val u = i.toFloat() / n; val px = (u - 0.5f) * 0.50f * k
                val bend = (u - 0.5f) * 2f
                face.corner(x + px, y + (0.76f - 0.50f * j) * k, z + (0.236f - 0.030f * bend * bend * bend * bend) * k, u, j.toFloat(), RoomLight.plain(Rgb(1f, 1f, 1f), 1.05f))
            }
            for (i in 0 until n) face.quad(first + i, first + i + n + 1, first + i + n + 2, first + i + 1)
        }

        private fun box(m: MeshBuilder, light: RoomLight, x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float, c: Rgb, step: Float = 0.6f, down: Boolean = false) =
            Shapes.box(m, x0, y0, z0, x1, y1, z1, step, 0f, down) { x, y, z, nx, ny, nz -> light.at(x, y, z, nx, ny, nz, c) }

        private fun shiny(m: MeshBuilder, light: RoomLight, x0: Float, y0: Float, z0: Float, x1: Float, y1: Float, z1: Float) =
            Shapes.box(m, x0, y0, z0, x1, y1, z1, 9f, 0f, true) { _, _, _, nx, ny, nz -> RoomLight.way(nx, ny, nz, 0.9f) }
    }
}
