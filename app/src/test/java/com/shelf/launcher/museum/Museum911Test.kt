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

    @Test fun theControllerWalksAndTurns() {
        val plan = MuseumPlan.of(MuseumContent911.some(11)); val w = MuseumWalk(plan); val pad = MuseumPad(w)
        val asked = ArrayList<MuseumAct>()
        pad.sticks(0f, -1f, 0f, 0f, 0f, 0f, 0f); val z = w.z; repeat(60) { w.step(1f / 60f) }
        assertTrue("left stick up walks in", w.z < z - 1.5f)
        pad.sticks(0f, 0f, 1f, 0f, 0f, 0f, 0f); val yaw = w.yaw; repeat(20) { w.step(1f / 60f) }
        assertTrue("right stick turns right", w.yaw > yaw + 0.2f)
        pad.release(); repeat(60) { w.step(1f / 60f) }
        assertTrue("everything rests after letting go", !w.step(1f / 60f))
        // The D-pad alone gets everywhere: as buttons and as an axis.
        assertTrue(pad.key(android.view.KeyEvent.KEYCODE_DPAD_UP, true, true) { asked += it }); assertEquals(1f, w.walkY, 0.001f)
        pad.key(android.view.KeyEvent.KEYCODE_DPAD_UP, false, false) { asked += it }; assertEquals(0f, w.walkY, 0.001f)
        pad.sticks(0f, 0f, 0f, 0f, -1f, 0f, 0f); assertTrue(w.lookX < -0.5f); pad.release()
        // One question per press, Leave on letting go; volume keys stay Android's.
        listOf(android.view.KeyEvent.KEYCODE_BUTTON_A, android.view.KeyEvent.KEYCODE_BUTTON_R1, android.view.KeyEvent.KEYCODE_BUTTON_X, android.view.KeyEvent.KEYCODE_BUTTON_START, android.view.KeyEvent.KEYCODE_BUTTON_B).forEach { k ->
            pad.key(k, true, true) { asked += it }; pad.key(k, true, false) { asked += it }; pad.key(k, false, false) { asked += it }
        }
        assertEquals(listOf(MuseumAct.LOOK, MuseumAct.NEXT, MuseumAct.MAP, MuseumAct.MENU, MuseumAct.LEAVE), asked)
        assertTrue(!pad.key(android.view.KeyEvent.KEYCODE_VOLUME_UP, true, true) { asked += it })
    }

    @Test fun aTapFindsWhatHangsThere() {
        val plan = MuseumPlan.of(MuseumContent911.some(11)); val w = MuseumWalk(plan)
        plan.slots.forEach { s ->
            w.goTo(s, true); w.step(1f / 60f)
            assertTrue("standing at ${s.exhibit.title}", w.facing() === s && w.near(s))
            val c = Camera.of(w, 1.78f); val (u, v) = c.onScreen(s.x, Camera.PICTURE_Y, s.z)!!
            assertTrue(c.pick(plan.rooms[s.room], u, v) === s)
            assertTrue("the floor is nothing", c.pick(plan.rooms[s.room], 0f, -0.95f) == null)
        }
        // With a card open the picture steps aside, and is still found.
        val s = plan.slots[2]; w.goTo(s, true); w.asideTo = 0.42f; repeat(120) { w.step(1f / 60f) }
        val (u, _) = Camera.of(w, 1.78f).onScreen(s.x, Camera.PICTURE_Y, s.z)!!
        assertEquals(-0.42f, u, 0.03f)
    }

    @Test fun nothingIsClaimedThatIsNotKnown() {
        assertEquals("Not signed in yet", MuseumContent.nothing(false, false, null).first)
        assertEquals("Nothing read yet", MuseumContent.nothing(true, false, null).first)
        val n = MuseumContent.nothing(true, true, Closest("Hollow Orchard", 41, 50))
        assertEquals("Nothing mastered yet", n.first); assertTrue(n.second.any { "41 of 50" in it })
    }

    @Test fun whatTheDrawingTellsReachesThePageOnce() {
        val heard = ArrayList<String>()
        val t: MuseumNews = com.shelf.launcher.ui.MuseumTold({ r, _, _ -> heard += "at $r" }, { heard += "ready" }, { heard += "lost" }, { heard += it })
        t.at(2, null, false); t.ready(); t.lost(); t.broken("no")
        assertEquals(listOf("at 2", "ready", "lost", "no"), heard)
    }

    @Test fun onlyWhatYouCanSeeIsDrawn() {
        val plan = MuseumPlan.of(MuseumContent911.some(40))
        val w = MuseumWalk(plan)
        fun shown() = Camera.of(w, 1.78f).rooms(plan, plan.roomAt(w.x, w.z)!!.id)
        assertEquals("from the entrance through two doors", listOf(0, 1, 2), shown())
        w.goTo(plan.rooms[2].slots[2], at = true)
        assertEquals("at a picture on the wall: this room only", listOf(2), shown())
        w.jump(3); assertEquals("just inside a door, looking on", listOf(3, 2, 4, 5).sorted(), shown().sorted().let { if (5 in plan.rooms.indices) it else it + 5 })
        // Whatever hangs in a room and shows on the screen belongs to a room that is drawn.
        val rnd = java.util.Random(911)
        repeat(4000) {
            val r = plan.rooms[rnd.nextInt(plan.rooms.size)].floor
            val c = Camera(r.x0 + 0.4f + rnd.nextFloat() * (r.x1 - r.x0 - 0.8f), 1.6f, r.z0 + 0.4f + rnd.nextFloat() * (r.z1 - r.z0 - 0.8f), rnd.nextFloat() * 6.28f - 3.14f, rnd.nextFloat() * 1.3f - 0.7f, Camera.WIDE, 1.78f, if (rnd.nextBoolean()) 0.42f else 0f)
            val here = plan.roomAt(c.x, c.z)!!.id
            val drawn = c.rooms(plan, here)
            plan.doors.filter { it.south == here || it.north == here }.forEach { d ->
                val inDoor = listOf(-1.1f, 0f, 1.1f).any { dx -> listOf(0.1f, 1.5f, 2.9f).any { y -> c.onScreen(d.x + dx, y, d.z)?.let { (u, v) -> kotlin.math.abs(u) <= 1f && kotlin.math.abs(v) <= 1f } == true } }
                if (inDoor) assertTrue("door ${d.south}-${d.north}", (if (d.south == here) d.north else d.south) in drawn)
            }
        }
    }

    @Test fun picturesKeepTheScreensOwnBeat() {
        fun ms(rate: Float, full: Boolean) = MuseumSurface.every(rate, full) / 1e6f
        fun shown(rate: Float, full: Boolean): Float { val beat = 1000f / rate; return rate / kotlin.math.ceil(ms(rate, full) / beat) }
        assertEquals(60f, shown(60f, true), 0.1f); assertEquals(59.94f, shown(59.94f, true), 0.1f); assertEquals(90f, shown(90f, true), 0.1f)
        assertEquals(60f, shown(120f, true), 0.1f); assertEquals(72f, shown(144f, true), 0.1f)
        assertEquals(30f, shown(60f, false), 0.1f); assertEquals(30f, shown(90f, false), 0.1f); assertEquals(30f, shown(120f, false), 0.1f)
    }

    @Test fun aWornStickNeitherStopsTheGlideNorKeepsDrawing() {
        val plan = MuseumPlan.of((1..9).map { Exhibit("ra:$it", "Game $it", "SNES", 1_700_000_000_000L - it * 86_400_000L, 10, 10, null, null) })
        val w = MuseumWalk(plan)
        w.walkX = 0.07f; w.walkY = -0.05f; w.lookX = 0.09f; w.lookY = 0.04f
        w.goTo(plan.slots[2]); repeat(300) { w.step(1f / 60f) }
        assertEquals("it arrives", plan.slots[2].standX, w.x, 0.01f); assertEquals(plan.slots[2].standZ, w.z, 0.01f)
        assertFalse("and then rests", w.step(1f / 60f))
    }

    // ---- 955: the wings ----

    private fun of(k: RoomKind, n: Int) = (1..n).map { Exhibit("${k.name}:$it", "$k $it", "NES", 0L, 0, 0, null, null, k, "line", "small", 3_600_000L) }
    private fun big(masteries: Int = 11) = MuseumPlan.of(MuseumContent911.some(masteries) + of(RoomKind.PLAYED, 8) + of(RoomKind.FINISHED, 9) + of(RoomKind.CONSOLES, 13))

    @Test fun wingsOpenOnlyWhenThereIsSomething() {
        assertEquals(listOf(RoomKind.ENTRANCE, RoomKind.MASTERY), MuseumPlan.of(emptyList()).rooms.map { it.kind })
        assertEquals(listOf(RoomKind.ENTRANCE, RoomKind.MASTERY, RoomKind.CONSOLES), MuseumPlan.of(of(RoomKind.CONSOLES, 1)).rooms.map { it.kind })
        val p = big()
        assertEquals(listOf("Entrance hall", "Hall of Mastery 1", "Hall of Mastery 2", "Most Played", "Finished Games 1", "Finished Games 2", "Your Consoles 1", "Your Consoles 2"), p.rooms.map { it.name })
        // No two rooms on the same ground, and every room has its way in.
        for (a in p.rooms) for (b in p.rooms) if (a.id < b.id) assertTrue("${a.name} in ${b.name}", a.floor.x1 <= b.floor.x0 || b.floor.x1 <= a.floor.x0 || a.floor.z1 <= b.floor.z0 || b.floor.z1 <= a.floor.z0)
        assertEquals(p.rooms.size - 1, p.doors.size); assertEquals(p.rooms.size, p.around(0, 9).size)
    }

    @Test fun everyPlaceInTheWingsIsReached() {
        val p = big(); val w = MuseumWalk(p)
        p.slots.forEach { s ->
            val f = p.rooms[s.room].floor
            assertTrue("${s.exhibit.key} hangs in its room", f.grown(0.01f).has(s.x, s.z)); assertTrue("room to stand", w.free(s.standX, s.standZ))
            w.goTo(s, at = true); assertEquals(s, w.facing())
            val c = Camera.of(w, 1.78f); val (u, v) = c.onScreen(s.x, Camera.PICTURE_Y, s.z)!!; assertTrue("a tap finds it", c.pick(p.rooms[s.room], u, v) === s)
        }
        // The map puts you inside the door, looking in; straight on from there you come through the next door or to the end.
        p.rooms.drop(1).forEach { r -> w.jump(r.id); assertEquals(r.id, p.roomAt(w.x, w.z)!!.id); assertTrue(w.free(w.x, w.z)); assertTrue("looks on", r.floor.has(w.x + kotlin.math.sin(w.yaw) * 5f, w.z - kotlin.math.cos(w.yaw) * 5f)) }
        // On foot from the entrance into both wings, and back.
        for (turn in listOf(-1f, 1f)) {
            w.enter(); w.walkY = 1f; var n = 0; while (w.z > 0.05f && n++ < 300) w.step(1f / 60f)
            w.walkY = 0f; w.drag(turn * 1.5708f, 0f); repeat(40) { w.step(1f / 60f) }
            w.walkY = 1f; repeat(170) { w.step(1f / 60f); assertTrue("in a wall at ${w.x}, ${w.z}", w.free(w.x, w.z)) }; w.walkY = 0f
            assertEquals(if (turn < 0) RoomKind.CONSOLES else RoomKind.PLAYED, p.roomAt(w.x, w.z)!!.kind)
            w.walkY = -1f; repeat(170) { w.step(1f / 60f) }; w.walkY = 0f; repeat(60) { w.step(1f / 60f) }
            assertEquals(0, p.roomAt(w.x, w.z)!!.id)
        }
        // L1 / R1 go through all of it, from one row of rooms into the next.
        w.goTo(p.slots.first(), true)
        val seen = arrayListOf(w.facing()!!); while (true) { val s = w.neighbour(1) ?: break; w.goTo(s); var n = 0; while (w.gliding && n++ < 400) w.step(1f / 60f); seen += w.facing()!! }
        assertEquals(p.slots.map { it.exhibit.key }, seen.map { it.exhibit.key })
    }

    @Test fun throughEveryDoorYouSeeTheNextRoom() {
        val plan = big(); val rnd = java.util.Random(955)
        repeat(4000) {
            val r = plan.rooms[rnd.nextInt(plan.rooms.size)].floor
            val c = Camera(r.x0 + 0.4f + rnd.nextFloat() * (r.x1 - r.x0 - 0.8f), 1.6f, r.z0 + 0.4f + rnd.nextFloat() * (r.z1 - r.z0 - 0.8f), rnd.nextFloat() * 6.28f - 3.14f, rnd.nextFloat() * 1.3f - 0.7f, Camera.WIDE, 1.78f, if (rnd.nextBoolean()) 0.42f else 0f)
            val here = plan.roomAt(c.x, c.z)!!.id; val drawn = c.rooms(plan, here)
            plan.doors.filter { it.other(here) != null }.forEach { d ->
                val inDoor = listOf(-1.1f, 0f, 1.1f).any { a -> listOf(0.1f, 1.5f, 2.9f).any { y -> val (x, z) = d.at(a, 0f); c.onScreen(x, y, z)?.let { (u, v) -> kotlin.math.abs(u) <= 1f && kotlin.math.abs(v) <= 1f } == true } }
                if (inDoor) assertTrue("door ${d.south}-${d.north}", d.other(here)!! in drawn)
            }
        }
    }

    /** Everything a room is made of stands on its own ground, and every wall looks into the room, in the turned rooms too. */
    @Test fun turnedRoomsAreWhole() {
        val p = big()
        MuseumStyle.values().forEach { st -> p.rooms.forEach { r ->
            val made = MuseumRooms(p, st, true, true).build(r, r.slots.map { Hung(it, 1.5f, false) })
            assertTrue("${r.name}: ${made.sumOf { it.index.size / 3 }}", made.sumOf { it.index.size / 3 } < 90_000)
            made.forEach { m ->
                val b = m.corners
                fun at(i: Int) = FloatArray(3) { b.getFloat(i * Mesh.STRIDE + it * 4) }
                for (i in 0 until m.count) at(i).let { assertTrue("${r.name} ${m.tex} at ${it.toList()}", r.floor.grown(MuseumPlan.WALL + 0.1f).has(it[0], it[2]) && it[1] in -0.01f..r.height + 0.01f) }
                var wrong = 0; var all = 0
                for (t in m.index.indices step 3) {
                    val i = IntArray(3) { m.index[t + it].toInt() and 0xFFFF }; val (a, c, d) = i.map(::at)
                    val u = FloatArray(3) { c[it] - a[it] }; val v = FloatArray(3) { d[it] - a[it] }
                    val n = floatArrayOf(u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0])
                    if (hypot(hypot(n[0], n[1]), n[2]) < 1e-9f) continue
                    val say = if (m.look == Look.METAL) FloatArray(3) { k -> i.sumOf { q -> ((b.get(q * Mesh.STRIDE + 20 + k).toInt() and 255) / 127.5 - 1.0) }.toFloat() }
                    else if (m.tex == "wall") floatArrayOf(r.floor.cx - a[0], 0f, r.floor.cz - a[2]) else continue
                    all++; if (n[0] * say[0] + n[1] * say[1] + n[2] * say[2] <= 0) wrong++
                }
                assertTrue("${r.name} ${m.tex}: $wrong of $all inside out", wrong * 50 <= all)
            }
        } }
    }

    @Test fun theWingsSayOnlyWhatIsTrue() {
        fun g(n: String, p: String = "SNES", ra: Int? = null) = com.shelf.launcher.data.Game(n, p, 1, com.shelf.launcher.data.SourceType.ROM, romPath = "/r/$n", raGameId = ra)
        val a = g("a"); val b = g("b", "GBA"); val c = g("c", ra = 1); val d = g("d", ra = 2); val e = g("e", ra = 3)
        val app = com.shelf.launcher.data.Game("Browser", "App", 1, com.shelf.launcher.data.SourceType.APP, packageName = "x.y")
        val all = listOf(a, b, c, d, e, app); val hour = 3_600_000L
        val played = MuseumContent.played(all, mapOf(a.stableKey to 5 * hour + 12 * 60_000L, b.stableKey to 42 * hour, c.stableKey to hour - 1, app.stableKey to 90 * hour), emptyMap()) { it }
        assertEquals(listOf("b" to "42 h played", "a" to "5 h 12 min played"), played.map { it.title to it.line })
        val ra = mapOf(
            1 to com.shelf.launcher.data.RaCompletionEntry(GameID = 1, MaxPossible = 10, NumAwarded = 10, NumAwardedHardcore = 10, HighestAwardKind = "mastered"),
            2 to com.shelf.launcher.data.RaCompletionEntry(GameID = 2, MaxPossible = 10, NumAwarded = 10, HighestAwardKind = "completed"),
            3 to com.shelf.launcher.data.RaCompletionEntry(GameID = 3, MaxPossible = 10, NumAwarded = 4, HighestAwardKind = "beaten-softcore")
        )
        val mastered = MuseumContent.masteries(ra.values, emptyList(), all) { 0L }
        assertEquals(listOf("ra:1"), mastered.map { it.key })
        val marks = mapOf(c.stableKey to com.shelf.launcher.data.StatusEntry(com.shelf.launcher.data.PlayStatus.FINISHED, 5), a.stableKey to com.shelf.launcher.data.StatusEntry(com.shelf.launcher.data.PlayStatus.PLAYING, 5))
        val done = MuseumContent.finished(all, marks, ra, mastered, { 0L }) { it }
        assertEquals("the mastered one hangs in its hall, a game on the go nowhere", listOf("d" to "Completed", "e" to "Beaten"), done.map { it.title to it.line })
        assertEquals(listOf("SNES · every achievement, softcore", "SNES · in softcore"), done.map { it.small })
        // 956: engraved in the frame: the word and the day, and never a day nobody knows.
        assertEquals("Mastered" to null, mastered[0].engraved); assertEquals("Mastered" to "14 November 2023", Exhibit("ra:9", "T", "NES", 1_700_000_000_000L, 1, 1, null, null).engraved)
        assertEquals("Every achievement" to "14 November 2023", Exhibit("steam:9", "T", "Steam", 1_700_000_000_000L, 1, 1, null, null).engraved)
        assertEquals(listOf<Any?>(null, null), done.map { it.engraved }); assertTrue(played.all { it.engraved == null })
        val beaten = MuseumContent.finished(all, emptyMap(), mapOf(3 to ra.getValue(3).copy(HighestAwardDate = "2026-02-03T10:00:00+00:00")), emptyList(), { 1_770_112_800_000L }) { it }
        assertEquals("its own word, not another", listOf<Any?>("Beaten" to MuseumContent.day(1_770_112_800_000L)), beaten.map { it.engraved })
        val cons = MuseumContent.consoles(all, mapOf(b.stableKey to 42 * hour)) { it }
        assertEquals(listOf(Triple("SNES", "4 games", "On this handheld"), Triple("GBA", "1 game", "42 h played")), cons.map { Triple(it.title, it.line, it.small) })
        // Only masteries count as mastered.
        assertEquals("1 game mastered", MuseumContent.end(RoomKind.MASTERY, mastered + played + done + cons)); assertEquals("47 h together", MuseumContent.end(RoomKind.PLAYED, played))
    }
}

internal object MuseumContent911 {
    fun some(n: Int) = (1..n).map { Exhibit("ra:$it", "Game $it", "NES", 1_700_000_000_000L - it * 86_400_000L, 10, 10, null, null) }
}
