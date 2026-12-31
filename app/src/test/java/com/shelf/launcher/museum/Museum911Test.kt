package com.shelf.launcher.museum

import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaCompletionEntry
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

/** 911: what hangs in the museum, its rooms and walking through them. Made-up games only. */
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
class Museum911Test {
    private fun won(n: Int) = (1..n).map { Exhibit("ra:$it", "Game $it", "Game Boy", 1_700_000_000_000L - it * 86_400_000L, 40, 40, null, null) }

    @Test fun onlyRealMasteriesHang() {
        val ra = listOf(
            RaCompletionEntry(1, "Mastered", null, "GB", 40, 40, 40, "mastered", "2025-03-12T10:00:00+00:00"),
            RaCompletionEntry(2, "Softcore", null, "GB", 40, 40, 3, "completed", "2025-03-13T10:00:00+00:00"),
            RaCompletionEntry(3, "Beaten", null, "GB", 40, 20, 20, "beaten-hardcore", "2025-03-14T10:00:00+00:00"),
            RaCompletionEntry(4, "Nearly", null, "GB", 50, 48, 48, null, null)
        )
        val here = Game(name = "Mastered (Europe)", platform = "Game Boy", hue = 0, sourceType = SourceType.ROM, romPath = "/r/m.gb", raGameId = 1)
        val steam = listOf(MuseumLedger.Done(620, 5L, 51, "Two Doors"), MuseumLedger.Done(7, 6L, 10, ""))
        val l = MuseumContent.masteries(ra, steam, listOf(here)) { com.shelf.launcher.ui.TrophyShelf.raTime(it) }
        assertEquals(listOf("ra:1", "steam:620"), l.map { it.key })
        assertEquals(here, l[0].game)
        assertTrue(l[0].at > 0)
        val c = MuseumContent.closest(ra)!!
        assertEquals("Nearly", c.title); assertEquals(48, c.done)
        assertNull(MuseumContent.closest(ra.take(1)))
    }

    @Test fun steamListKeepsWhatItSaw() {
        val a = MuseumLedger.Done(1, 10L, 5, "One"); val b = MuseumLedger.Done(2, 20L, 6, "Two")
        val m = MuseumLedger.merge(listOf(a), listOf(b, a.copy(name = ""))) { false }
        assertEquals(listOf("Two", "One"), m.map { it.name })
        assertEquals(m, MuseumLedger.read(MuseumLedger.write(m)))
        // New achievements came: no longer complete.
        assertEquals(listOf(b), MuseumLedger.merge(m, emptyList()) { it == 1 })
        assertTrue(MuseumLedger.read("broken").isEmpty())
    }

    @Test fun moreGamesMakeMoreRooms() {
        for (n in intArrayOf(0, 1, 7, 8, 9, 40, 203)) {
            val p = MuseumPlan.of(won(n))
            assertEquals(n, p.slots.size)
            assertTrue(p.rooms.size >= 2 && p.rooms.size == 1 + maxOf(1, (n + 7) / 8))
            assertTrue(p.rooms.all { it.slots.size <= MuseumPlan.PER_ROOM })
            // Nobody hangs outside their room or in front of a door, and every one has a place to stand.
            val w = MuseumWalk(p)
            p.slots.forEach { s ->
                val f = p.rooms[s.room].floor
                assertTrue(s.z > f.z0 + 1f && s.z < f.z1 - 1f)
                assertTrue("no room to stand at ${s.exhibit.key}", w.free(s.standX, s.standZ))
                w.goTo(s, at = true)
                assertEquals(s, w.facing())
            }
        }
    }

    @Test fun walkingStopsAtWalls() {
        val p = MuseumPlan.of(won(20))
        val w = MuseumWalk(p)
        assertEquals(0, p.roomAt(w.x, w.z)!!.id)
        val r = java.util.Random(4)
        repeat(6000) { i ->
            if (i % 40 == 0) { w.walkX = r.nextFloat() * 2 - 1; w.walkY = r.nextFloat() * 2 - 1; w.lookX = r.nextFloat() * 2 - 1; w.run = r.nextBoolean() }
            w.step(if (i % 97 == 0) 0.1f else 1f / 60f)
            assertTrue("in a wall at ${w.x}, ${w.z}", w.free(w.x, w.z))
        }
        // Straight ahead from the entrance: past the stand and through the doors into the halls.
        w.enter(); w.walkX = 1f; w.walkY = 0f; w.lookX = 0f; w.run = false; repeat(25) { w.step(1f / 60f) }
        w.walkX = 0f; w.walkY = 1f; repeat(260) { w.step(1f / 60f) }
        assertTrue("still in the entrance", w.z < p.rooms[0].floor.z1 - 4f)
        w.walkY = 0f; repeat(120) { w.step(1f / 60f) }
        assertFalse("rests when nothing is pressed", w.step(1f / 60f))
    }

    @Test fun shouldersFollowThePictures() {
        val p = MuseumPlan.of(won(12)); val w = MuseumWalk(p)
        fun settle() { var n = 0; while (w.gliding && n++ < 400) w.step(1f / 60f) }
        w.goTo(w.neighbour(1)!!); settle()
        val seen = arrayListOf(w.facing()!!)
        repeat(11) { w.goTo(w.neighbour(1)!!); if (it % 3 == 0) w.step(1f / 60f) else settle(); }
        settle(); seen += w.facing()!!
        assertEquals("ra:1", seen[0].exhibit.key); assertEquals("ra:12", seen[1].exhibit.key)
        assertNull(w.neighbour(1))
        w.goTo(w.neighbour(-1)!!); w.walkY = 1f; w.step(1f / 60f)
        assertFalse("the stick takes over", w.gliding)
    }

    @Test fun piecesLookOutwards() {
        val p = MuseumPlan.of(won(9))
        MuseumStyle.values().forEach { st -> p.rooms.forEach { r ->
            val made = MuseumRooms(p, st, true, true).build(r, r.slots.mapIndexed { i, s -> Hung(s, if (i % 2 == 0) 0.72f else 1.3f, i == 3) })
            assertTrue(made.sumOf { it.index.size / 3 } < 90_000)
            made.forEach { m ->
                var wrong = 0; var all = 0
                val b = m.corners
                fun at(i: Int) = FloatArray(3) { b.getFloat(i * Mesh.STRIDE + it * 4) }
                for (t in m.index.indices step 3) {
                    val i = IntArray(3) { m.index[t + it].toInt() and 0xFFFF }
                    assertTrue(i.all { it < m.count })
                    if (m.look != Look.METAL) continue
                    val (a, c, d) = i.map(::at)
                    val u = FloatArray(3) { c[it] - a[it] }; val v = FloatArray(3) { d[it] - a[it] }
                    val n = floatArrayOf(u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0])
                    if (hypot(hypot(n[0], n[1]), n[2]) < 1e-9f) continue
                    val say = FloatArray(3) { k -> i.sumOf { q -> ((b.get(q * Mesh.STRIDE + 20 + k).toInt() and 255) / 127.5 - 1.0) }.toFloat() }
                    all++; if (n[0] * say[0] + n[1] * say[1] + n[2] * say[2] <= 0) wrong++
                }
                assertTrue("${m.tex}: $wrong of $all inside out", wrong * 50 <= all)
            }
        } }
    }
}
