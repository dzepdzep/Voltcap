package com.shelf.launcher.museum

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin

/**
 * 911: you in the museum: where you stand and look, what stops you, and the glide to an exhibit. Plain numbers, no Android and no drawing,
 * so it is checked by tests. The drawing thread calls [step] once per picture; the sticks only set the [walk] / [look] fields.
 */
class MuseumWalk(plan: MuseumPlan) {
    @Volatile var plan: MuseumPlan = plan; private set

    @Volatile var x = 0f; private set
    @Volatile var z = 0f; private set
    /** 0 = towards the halls (smaller z), growing to the right. */
    @Volatile var yaw = 0f; private set
    @Volatile var pitch = 0f; private set
    /** How fast you really move (m/s): Volt's step and the picture's rest follow it. */
    var speed = 0f; private set
    /** Which way the walker's body looks (third person). */
    var heading = 0f; private set
    /** 0 = through your own eyes, 1 = from behind Volt; glides between the two. */
    var behind = 0f; private set
    @Volatile var third = false
    /** How far the picture steps aside for a card on the right (0 = middle): [asideTo] is where it goes, [aside] where it is. */
    @Volatile var asideTo = 0f
    var aside = 0f; private set

    /** 958: you bow a little to your handheld on its table: [lowTo] is where it goes (0 or 1), [low] where it is. */
    @Volatile var lowTo = 0f
    var low = 0f; private set

    // The controls, -1..1: forward / sideways, and turning.
    @Volatile var walkX = 0f
    @Volatile var walkY = 0f
    @Volatile var lookX = 0f
    @Volatile var lookY = 0f
    @Volatile var run = false
    // Touch: radians to turn since the last picture.
    private var dragYaw = 0f
    private var dragPitch = 0f

    private var vx = 0f
    private var vz = 0f
    private var turn = 0f
    private var tilt = 0f
    private var against = 0f

    private class Glide(val px: FloatArray, val pz: FloatArray, val len: FloatArray, val yaw0: Float, val yaw1: Float, val pitch0: Float, val pitch1: Float, val time: Float) { var t = 0f }
    @Volatile private var glide: Glide? = null
    val gliding: Boolean get() = glide != null

    init { enter() }

    /** The first place: just inside the entrance, looking towards the halls. */
    fun enter() = put(rooms().first().floor.let { 0f to it.z1 - 1.4f }, 0f)

    private fun rooms() = plan.rooms

    private fun put(at: Pair<Float, Float>, yaw: Float) {
        glide = null; x = at.first; z = at.second; this.yaw = yaw; pitch = 0f; heading = yaw; vx = 0f; vz = 0f; turn = 0f; tilt = 0f
    }

    /** New masteries while you are inside: the rooms change, you stay where that is still a floor. */
    fun take(p: MuseumPlan) { plan = p; glide = null; glideTo = null; if (!free(x, z)) enter() }

    fun drag(dx: Float, dy: Float) { glide = null; synchronized(this) { dragYaw += dx; dragPitch += dy } }

    /** Straight to a room (the map). */
    fun jump(room: Int) { rooms().getOrNull(room)?.let { r -> if (r.id == 0) enter() else plan.doors.first { it.north == r.id }.let { d -> put(d.at(0f, MuseumPlan.WALL + 0.75f), kotlin.math.atan2(d.nx, -d.nz)) } } }

    /** Walks to an exhibit and turns to it; from far away it is simply there. [at] = at once. */
    fun goTo(s: Slot, at: Boolean = false) {
        glideTo = s
        val from = plan.roomAt(x, z)?.id ?: 0
        val door = plan.between(from, s.room)
        if (at || (from != s.room && door == null)) { put(s.standX to s.standZ, s.yaw); if (s === plan.table) pitch = BOWED; return }
        val px = arrayListOf(x); val pz = arrayListOf(z)
        if (from != s.room) door?.at(0f, MuseumPlan.WALL / 2)?.let { px += it.first; pz += it.second }
        px += s.standX; pz += s.standZ
        // (958: round the table in the middle, never through it.)
        for (k in px.lastIndex downTo 1) round(px[k - 1], pz[k - 1], px[k], pz[k]).let { v -> px.addAll(k, v.map { it.first }); pz.addAll(k, v.map { it.second }) }
        val len = FloatArray(px.size)
        for (i in 1 until px.size) len[i] = len[i - 1] + hypot(px[i] - px[i - 1], pz[i] - pz[i - 1])
        val to = yaw + wrap(s.yaw - yaw)
        glide = Glide(px.toFloatArray(), pz.toFloatArray(), len, yaw, to, pitch, if (s === plan.table) BOWED else 0f, (0.55f + len.last() * 0.16f).coerceAtMost(2.4f))
        vx = 0f; vz = 0f
    }

    /** Where to go round the table on the way from one place to another: past its two corners on the nearer side; empty = it isn't in the way. */
    private fun round(ax: Float, az: Float, bx: Float, bz: Float): List<Pair<Float, Float>> {
        if (plan.table == null) return emptyList()
        val r = MuseumPlan.TABLE.grown(RADIUS * 0.8f)
        if ((0..60).none { val t = it / 60f; r.has(ax + (bx - ax) * t, az + (bz - az) * t) }) return emptyList()
        val x = ax + (bx - ax) * (if (abs(bz - az) > 0.01f) ((r.cz - az) / (bz - az)).coerceIn(0f, 1f) else 0.5f); val side = if (x < 0f) r.x0 - 0.12f else r.x1 + 0.12f
        return listOf(side to r.z1, side to r.z0).let { if (bz > az) it.reversed() else it }
    }

    /** 917: walks to a place on the floor (a tap on it), as far as nothing is in the way; you keep looking where you look. False = there is nowhere to go. */
    fun goToFloor(px: Float, pz: Float): Boolean {
        val far = hypot(px - x, pz - z); if (far < 0.05f) return false
        val ux = (px - x) / far; val uz = (pz - z) / far
        var d = 0f
        while (d < minOf(far, 9f) && free(x + ux * (d + 0.05f), z + uz * (d + 0.05f))) d += 0.05f
        if (d < 0.25f) return false
        glideTo = null
        glide = Glide(floatArrayOf(x, x + ux * d), floatArrayOf(z, z + uz * d), floatArrayOf(0f, d), yaw, yaw, pitch, pitch, (0.45f + d * 0.22f).coerceAtMost(2.4f))
        vx = 0f; vz = 0f
        return true
    }

    /** The exhibit you are standing at: near, in the same room, and more or less in front of you. */
    fun facing(): Slot? {
        val room = plan.roomAt(x, z) ?: return null
        val fx = sin(yaw); val fz = -cos(yaw)
        // (958: the table with the handhelds, from nearer than a picture on the wall: it isn't one of the exhibits.)
        if (room.id == 0) plan.table?.let { t -> val dx = t.x - x; val dz = t.z - z; val d = hypot(dx, dz); if (z > t.z && d in 0.3f..2.1f && (dx * fx + dz * fz) / d > 0.8f) return t }
        var best: Slot? = null; var score = 0.62f
        for (s in room.slots) {
            val dx = s.x - x; val dz = s.z - z
            val d = hypot(dx, dz)
            if (d > 4.2f || d < 0.01f) continue
            val c = (dx * fx + dz * fz) / d - d * 0.02f
            if (c > score) { score = c; best = s }
        }
        return best
    }

    /** Are you right before [s], where its plaque is read? (From behind Volt it is too far away.) */
    fun near(s: Slot?): Boolean = s != null && !third && s !== plan.table && hypot(x - s.standX, z - s.standZ) < 0.7f

    /** The next / previous exhibit from the one you're at (or the nearest). */
    fun neighbour(d: Int): Slot? {
        val all = plan.slots.ifEmpty { return null }
        val here = (if (gliding) glideTo else null) ?: facing()
        val i = if (here != null) all.indexOf(here) + d else all.indices.minByOrNull { hypot(all[it].standX - x, all[it].standZ - z) } ?: 0
        return all.getOrNull(i)
    }

    /** Where the last glide went: pressing again on the way goes on from there. */
    @Volatile var glideTo: Slot? = null

    /** One picture further. True while anything moves (nothing needs to be drawn again otherwise). */
    fun step(dt: Float): Boolean {
        val d = dt.coerceIn(0f, 0.1f)
        val b = if (third) 1f else 0f
        val turning = abs(behind - b) > 0.002f
        behind = if (turning) behind + (b - behind) * (1f - exp(-d * 7f)) else b
        val shifting = abs(aside - asideTo) > 0.002f
        aside = if (shifting) aside + (asideTo - aside) * (1f - exp(-d * 9f)) else asideTo
        val bowing = abs(low - lowTo) > 0.002f
        low = if (bowing) low + (lowTo - low) * (1f - exp(-d * 6f)) else lowTo
        val (dy, dp) = synchronized(this) { (dragYaw to dragPitch).also { dragYaw = 0f; dragPitch = 0f } }
        // (Worn sticks never rest at 0: what the dead spot swallows neither stops a glide nor asks for pictures.)
        val pushing = abs(curve(walkX)) + abs(curve(walkY)) + abs(curve(lookX)) + abs(curve(lookY)) > 0f
        if (pushing) glide = null
        glide?.let { g ->
            g.t = (g.t + d / g.time).coerceAtMost(1f)
            val e = g.t * g.t * (3f - 2f * g.t)
            val at = e * g.len.last()
            var i = 1
            while (i < g.len.lastIndex && at > g.len[i]) i++
            val k = if (g.len[i] > g.len[i - 1]) (at - g.len[i - 1]) / (g.len[i] - g.len[i - 1]) else 1f
            val ox = x; val oz = z
            x = g.px[i - 1] + (g.px[i] - g.px[i - 1]) * k; z = g.pz[i - 1] + (g.pz[i] - g.pz[i - 1]) * k
            yaw = g.yaw0 + (g.yaw1 - g.yaw0) * e; pitch = g.pitch0 + (g.pitch1 - g.pitch0) * e
            speed = if (d > 0f) hypot(x - ox, z - oz) / d else 0f
            face(x - ox, z - oz, d)
            if (g.t >= 1f) { glide = null; yaw = wrap(yaw); speed = 0f }
            return true
        }
        glideTo = null
        // Turning eases in and out, slower for small tilts of the stick (looking at a picture needs a steady hand).
        val ease = 1f - exp(-d * 12f)
        turn += (curve(lookX) * 2.5f - turn) * ease
        tilt += (curve(lookY) * 1.5f - tilt) * ease
        yaw = wrap(yaw + turn * d + dy)
        pitch = (pitch - tilt * d + dp).coerceIn(-0.7f, 0.6f)
        // Walking.
        val f = curve(walkY); val s = curve(walkX)
        val n = hypot(f, s).coerceAtLeast(1f)
        val top = if (run) 5.2f else 3.0f
        val wx = (sin(yaw) * f + cos(yaw) * s) / n * top
        val wz = (-cos(yaw) * f + sin(yaw) * s) / n * top
        val go = 1f - exp(-d * 9f)
        vx += (wx - vx) * go; vz += (wz - vz) * go
        if (abs(wx) + abs(wz) < 0.001f && hypot(vx, vz) < 0.03f) { vx = 0f; vz = 0f }
        if (curve(lookX) == 0f && curve(lookY) == 0f && abs(turn) + abs(tilt) < 0.004f) { turn = 0f; tilt = 0f }
        val ox = x; val oz = z
        // Small steps, so a long picture never jumps through a wall; each direction on its own, so you slide along it.
        val parts = (hypot(vx, vz) * d / 0.12f).toInt() + 1
        repeat(parts) {
            val nx = x + vx * d / parts; if (free(nx, z)) x = nx else vx = 0f
            val nz = z + vz * d / parts; if (free(x, nz)) z = nz else vz = 0f
        }
        // (958: keep walking against the table in the middle and you go round it, as anyone would, on the nearer side.)
        val stuck = plan.table != null && abs(wz) > 1.2f && z == oz && abs(x) < MuseumPlan.TABLE_W / 2 + RADIUS && abs(z - MuseumPlan.TABLE_Z) < 1f
        against = if (stuck) against + d else 0f
        if (against > 0.35f) { val side = (if (x < 0f) -1.7f else 1.7f) * d; if (free(x + side, z)) { x += side } }
        speed = if (d > 0f) hypot(x - ox, z - oz) / d else 0f
        face(x - ox, z - oz, d)
        return turning || shifting || bowing || pushing || speed > 0.001f || abs(turn) + abs(tilt) > 0f || dy != 0f || dp != 0f
    }

    private fun face(dx: Float, dz: Float, d: Float) {
        val want = if (hypot(dx, dz) > 0.002f) kotlin.math.atan2(dx, -dz) else return
        heading = wrap(heading + wrap(want - heading) * (1f - exp(-d * 10f)))
    }

    /** Is this a place to stand on: a room's floor or a doorway, and nothing in the way. */
    fun free(px: Float, pz: Float): Boolean {
        val r = RADIUS
        val floor = rooms().any { it.floor.grown(-r).has(px, pz) } || plan.doors.any { it.lets(px, pz, r, r) }
        return floor && rooms().none { room -> room.solids.any { it.grown(r * 0.8f).has(px, pz) } }
    }

    /** Room for the eye behind Volt: not inside a wall (things on the floor don't matter, it is above them). */
    fun seesFrom(px: Float, pz: Float): Boolean = rooms().any { it.floor.grown(-0.2f).has(px, pz) } ||
        plan.doors.any { it.lets(px, pz, 0.2f, 0.3f) }

    companion object {
        const val RADIUS = 0.36f
        const val EYE = 1.62f
        /** 958: how far you bow to the table with the handhelds. */
        const val BOW = 0.26f
        const val BOWED = -0.47f

        fun wrap(a: Float): Float { var r = a % (2 * PI).toFloat(); if (r > PI) r -= (2 * PI).toFloat(); if (r < -PI) r += (2 * PI).toFloat(); return r }

        /** A dead spot in the middle of the stick, then slow to fast. */
        fun curve(v: Float): Float { val a = abs(v); if (a < 0.16f) return 0f; val k = (a - 0.16f) / 0.84f; return (if (v < 0) -1 else 1) * k * (0.45f + 0.55f * k) }
    }
}
