package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Update 848: what looking through every preset on the real home turned up (pure parts). */
class PresetFixes848Test {
    /** Rental shop: a case picked up on the top shelf stays under the section's sign, and still rises a little. */
    @Test fun aPickedUpCaseStaysUnderTheSign() {
        assertEquals("plenty of room: the whole rise", 1f, shopLift(100f, 200f), 0.001f)
        assertEquals("no room", 0.15f, shopLift(100f, 100f), 0.001f)
        for (room in listOf(110f, 118f, 126f)) {
            val k = shopLift(100f, room)
            assertTrue("room $room", 100f * (1f + 0.28f * k) <= room + 0.5f && k > 0.15f)
        }
    }

    /** File select: eight blocks on a page put the name under the cover; four and five keep it beside. */
    @Test fun theNameGoesUnderTheCoverOnlyInANarrowBlock() {
        assertTrue(fsNameUnder(130f, 130f))
        assertFalse(fsNameUnder(300f, 140f))
        assertFalse(fsNameUnder(220f, 110f))
        assertEquals("wide block: the whole height", 57.6f, fsCoverWidth(130f, 80f), 0.1f)
        assertEquals("4:3: half the block stays for the stars", 52.8f, fsCoverWidth(110f, 130f), 0.1f)
    }

    /** Big tile home: the chips step aside only when they really stand in the profile picture's row. */
    @Test fun chipsStepAsideOnlyInTheProfilePicturesRow() {
        assertTrue(TileRowEdit.besideBadge(40f, 60f))
        assertFalse(TileRowEdit.besideBadge(60f, 60f))
        assertFalse(TileRowEdit.besideBadge(10f, 0f))
    }
}
