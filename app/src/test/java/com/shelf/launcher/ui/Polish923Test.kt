package com.shelf.launcher.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 923: what stands on a small screen where there's the room for it (Magazine's stats, Arcade's facts), and Pocket classic to its edges. */
class Polish923Test {
    @Test fun magazineStatsByThePage() {
        assertTrue("a big page, always", magStatsFit(150f, 1.3f, compact = false))
        assertTrue("Flip 2", magStatsFit(250f, 1f, compact = true))
        assertFalse("Flip 2, large text: they'd be cut", magStatsFit(250f, 1.3f, compact = true))
        assertFalse("a short page", magStatsFit(190f, 1f, compact = true))
    }

    @Test fun arcadeFactsWhereTheyFit() {
        assertTrue("Flip 2", arcadeInfoFits(200f, 1f))
        assertFalse("a 360 dp screen, large text", arcadeInfoFits(180f, 1.3f))
        assertFalse(arcadeInfoFits(120f, 1f))
    }

    /** Two screens one above the other on a 4:3 display (RP Nova): each is over 2.25 times as wide as it's tall. */
    @Test fun pocketReachesItsSides() {
        val w = 860f; val h = 355f
        assertTrue(POCKET_WIDEST * POCKET_H * (h / (POCKET_H + POCKET_STRIP_H)) >= w)
    }
}
