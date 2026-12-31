package com.shelf.launcher.museum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

/** 917: the AYN Thor's findings of 31 Dec 2026 in the museum: stripes on pictures further away (D957), a tap on the floor. */
class Museum917Test {
    private fun won(n: Int) = (1..n).map { Exhibit("ra:$it", "Game $it", "Game Boy", 1_700_000_000_000L - it * 86_400_000L, 40, 40, null, null) }
    private fun rest(w: MuseumWalk) { var n = 0; while (w.step(1f / 60f) && n < 600) n++ }

    @Test fun asksForAFineDepthFirst() {
        for (full in listOf(true, false)) {
            val l = MuseumSurface.wants(full)
            assertEquals("the finest first", 24, l.first().second)
            assertTrue("a chip without it still draws", l.contains(0 to 16))
        }
    }

    /** What the chip can tell apart [bits] fine at [far] metres, against the 10 mm between a picture and its mat. */
    @Test fun aPictureStandsClearOfItsMat() {
        fun step(bits: Int, d: Float) = d * d * (Camera.FAR - Camera.NEAR) / (Camera.FAR * Camera.NEAR * (1L shl bits).toFloat())
        assertTrue("24 bits: across the whole hall", step(24, 20f) < 0.001f)
        assertTrue("16 bits, all a weak chip has: as far as you look at a picture", step(16, 7f) < 0.010f)
    }

    @Test fun aTapOnTheFloorFindsThatPlace() {
        val w = MuseumWalk(MuseumPlan.of(won(11)))
        for (aspect in listOf(1.78f, 1.33f)) {
            val cam = Camera.of(w, aspect)
            val (u, v) = cam.onScreen(w.x + 0.5f, 0f, w.z - 3f)!!
            val (fx, fz) = cam.floor(u, v)!!
            assertEquals(w.x + 0.5f, fx, 0.02f); assertEquals(w.z - 3f, fz, 0.05f)
            assertNull("the wall is no floor", cam.floor(0f, 0.4f))
        }
    }

    @Test fun walksToTheFloorAndStopsBeforeThings() {
        val w = MuseumWalk(MuseumPlan.of(won(11)))
        val x = w.x; val z = w.z; val yaw = w.yaw
        assertTrue(w.goToFloor(x, z - 1.5f)); rest(w)
        assertEquals(z - 1.5f, w.z, 0.1f); assertEquals("you keep looking where you looked", yaw, w.yaw, 0.001f)
        // Out through the side wall: only as far as there is floor.
        w.goToFloor(w.x + 60f, w.z); rest(w)
        assertTrue(w.free(w.x, w.z)); assertTrue(hypot(w.x - x, 0f) < 20f)
        assertFalse("already at the wall", w.goToFloor(w.x + 60f, w.z))
    }
}
