package com.shelf.launcher.museum

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.math.abs

/** 958: the real handhelds in the middle of the entrance hall: the way round their table, picking one up, and their colours. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class Handhelds958RoboTest {
    private val assets get() = RuntimeEnvironment.getApplication().assets
    private val plan = MuseumPlan.of(MuseumContent911.some(11), Handheld.THOR)
    private val table = plan.table!!

    @Test fun theTableIsInTheWayButNeverStopsYou() {
        val w = MuseumWalk(plan); val t = MuseumPlan.TABLE
        assertFalse(w.free(t.cx, t.cz)); assertTrue(w.free(table.standX, table.standZ))
        // Just walking on from the entrance: round it, and through the door behind it.
        w.walkY = 1f; var n = 0; while (w.z > -5f && n++ < 900) { w.step(1f / 60f); assertTrue("in something at ${w.x}, ${w.z}", w.free(w.x, w.z)) }
        assertTrue("held up at ${w.x}, ${w.z}", w.z <= -5f || n < 900 || w.z < t.z0); w.walkY = 0f
        // The glides go round it too, there and back, to every exhibit next door.
        for (s in plan.slots.filter { it.room == 1 }) for (back in listOf(false, true)) {
            if (back) { w.goTo(s, true); w.goTo(table) } else { w.enter(); w.goTo(s) }
            var k = 0; while (w.gliding && k++ < 600) { w.step(1f / 60f); assertFalse("through the table at ${w.x}, ${w.z}", t.has(w.x, w.z)) }
            val to = if (back) table else s; assertEquals(to.standX, w.x, 0.01f); assertEquals(to.standZ, w.z, 0.01f); assertSame(to, w.facing())
        }
        assertTrue("no exhibit: no list counts it", plan.slots.none { it === table }); w.goTo(table, true); assertNotSame(table, w.neighbour(1))
    }

    @Test fun yourOwnIsKnown() {
        assertEquals(Handheld.THOR, Handheld.own("AYN AYN Thor kalama thor")); assertEquals(Handheld.PORTAL, Handheld.own("AYN Odin2 Portal odin2portal")); assertEquals(Handheld.ODIN2, Handheld.own("AYN Odin2 kalama"))
        assertEquals(Handheld.NOVA, Handheld.own("Moorechip Retroid Pocket Nova")); assertEquals(Handheld.ADVANCE, Handheld.own("KONKR GT78-VN"))
        assertEquals(Handheld.CLASSIC, Handheld.own("Moorechip Retroid Pocket Classic")); assertEquals(Handheld.FLIP2, Handheld.own("Moorechip Retroid Pocket Flip 2")); assertNull(Handheld.own("samsung SM-S911B Thorium"))
        // (Another make: the one picked in the settings, or no table at all; on one of these always itself.)
        assertEquals(Handheld.FLIP2, Handheld.mine("FLIP2", "samsung")); assertNull(Handheld.mine("", "samsung")); assertEquals(Handheld.THOR, Handheld.mine("FLIP2", "AYN Thor"))
    }

    @Test fun withoutAHandheldThereIsNoTable() {
        val p = MuseumPlan.of(MuseumContent911.some(11)); assertNull(p.table); val w = MuseumWalk(p); assertTrue(w.free(MuseumPlan.TABLE.cx, MuseumPlan.TABLE.cz))
        w.walkY = 1f; repeat(600) { w.step(1f / 60f); if (w.facing()?.room == 0) fail("nothing to look at there") }; assertTrue(w.z < -5f)
    }

    @Test fun everyColourIsThere() {
        var kept = ""
        for (h in Handheld.values()) {
            assertTrue(h.colours.size >= 3); assertEquals(h.colours.size, h.colours.map { it.id }.toSet().size); assertEquals(h.colours.size, h.colours.map { it.name }.toSet().size)
            assertEquals(h.colours.first(), Handheld.colour(h, "")); assertEquals(h.colours.first(), Handheld.colour(h, "${h.name}=gone/blue"))
            kept = Handheld.keep(h, h.colours.last(), kept); assertEquals(h.colours.last(), Handheld.colour(h, kept))
            for (c in h.colours) { val p = Handhelds.read(c, assets, 512, 1.78f); assertNotNull("${h.full}: ${c.name} (${c.id})", p); assertEquals(setOf(p!!.model.key, p.model.key + Mesh.FINE), p.pictures.keys) }
        }
        for (h in Handheld.values()) assertEquals("one choice leaves the others alone", h.colours.last(), Handheld.colour(h, kept))
    }

    @Test fun pickedUpItsScreenIsTheWholePicture() {
        val w = MuseumWalk(plan); w.goTo(table, true); w.lowTo = 1f; repeat(120) { w.step(1f / 60f) }
        for (h in Handheld.values()) for (aspect in listOf(1.333f, 1.5f, 1.778f, 2.1f)) {
            val cam = Camera.of(w, aspect); val s = HandheldStand(); val m = Handhelds.read(h.colours.first(), assets, 256, aspect)!!.model
            fun corner(p: FloatArray, a: Int, b: Int): Pair<Float, Float> { val q = m.screen; val l = FloatArray(3) { q[it] + q[3 + it] * q[9] / 2 * a + q[6 + it] * q[10] / 2 * b }; return cam.onScreen(p[0] * l[0] + p[4] * l[1] + p[8] * l[2] + p[12], p[1] * l[0] + p[5] * l[1] + p[9] * l[2] + p[13], p[2] * l[0] + p[6] * l[1] + p[10] * l[2] + p[14])!! }
            val first = s.place(0, m, cam); val all = listOf(-1 to -1, 1 to -1, 1 to 1, -1 to 1).map { corner(first, it.first, it.second) }
            assertTrue("${h.full} at $aspect stands in the picture", all.all { abs(it.first) < 0.95f && abs(it.second) < 0.95f }); assertTrue("looks at you", all[1].first > all[0].first && all[2].second > all[1].second)
            s.open = true; s.taken = true; var before = first; var n = 0
            while (s.way < 1f && n++ < 200) { s.step(1f / 60f); val p = s.place(0, m, cam); assertTrue("no jump", (12..14).all { abs(p[it] - before[it]) < 0.09f }); before = p }
            val end = s.place(0, m, cam); val e = listOf(-1 to -1, 1 to -1, 1 to 1, -1 to 1).map { corner(end, it.first, it.second) }
            e.forEachIndexed { i, (u, v) -> assertTrue("${h.full} at $aspect, corner $i: $u $v", abs(u) >= 0.999f && abs(v) >= 0.999f) }; assertTrue(e[1].first > 0 && e[2].second > 0 && e[0].first < 0)
            assertTrue("one pair of sides fits exactly", abs(abs(e[0].first) - 1f) < 0.01f || abs(abs(e[0].second) - 1f) < 0.01f)
        }
    }

    @Test fun aFingerFindsIt() {
        val w = MuseumWalk(plan); w.goTo(table, true); w.lowTo = 1f; repeat(120) { w.step(1f / 60f) }; val cam = Camera.of(w, 1.778f)
        for (h in Handheld.values()) {
            val m = Handhelds.read(h.colours.first(), assets, 256, null)!!.model; assertTrue("${h.full} has room on the table", m.w * HandheldStand.SIZE < MuseumPlan.TABLE_W - 0.1f)
            val (u, v) = cam.onScreen(0f, MuseumPlan.TABLE_H + m.h * HandheldStand.SIZE / 2, MuseumPlan.TABLE_Z)!!
            assertTrue(HandheldStand.under(cam, m, u, v)); assertFalse(HandheldStand.under(cam, m, 0f, 0.95f)); assertFalse(HandheldStand.under(cam, m, 0.95f, v))
        }
    }
}
