package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 848: short badges on small covers, bigger Bar tiles in a small category. */
class Looks848Test {
    @Test fun aSmallCoverTakesTheShortBadge() {
        assertTrue(badgeShortForm(100f, true))
        assertFalse("a big cover shows the whole logo", badgeShortForm(220f, true))
        assertFalse("switched off: as before", badgeShortForm(100f, false))
    }

    @Test fun fewTilesStandBiggerManyStayAsSet() {
        assertEquals(1.5f, barFewScale(3, 830f, 50f, 1.55f, compact = false, filled = false), 0.001f)
        assertEquals(1.2f, barFewScale(3, 830f, 41f, 1.55f, compact = true, filled = false), 0.001f)
        assertEquals(1f, barFewScale(12, 830f, 50f, 1.55f, compact = false, filled = false), 0.001f)
        assertEquals("a row filled by repeats is full already", 1f, barFewScale(3, 830f, 50f, 1.55f, compact = false, filled = true), 0.001f)
        assertEquals(1f, barFewScale(0, 830f, 50f, 1.55f, compact = false, filled = false), 0.001f)
    }

    @Test fun theScaledRowStaysInsideTheLine() {
        for (n in 1..12) {
            val k = barFewScale(n, 640f, 50f, 1.55f, compact = false, filled = false)
            val row = 50f * 1.55f * k + (n - 1) * (50f * k + 6f)
            assertTrue("$n games: $row", k == 1f || row <= 640f * 0.62f)
        }
    }
}
