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
        assertTrue("949: a 540 dp screen keeps the big letters", arcadeLargeFits(300f, 1f)); assertFalse("949: KONKR, 427 dp", arcadeLargeFits(222f, 1f))
    }

    /** Two screens one above the other on a 4:3 display (RP Nova): each is over 2.25 times as wide as it's tall. */
    @Test fun pocketReachesItsSides() {
        val w = 860f; val h = 355f
        assertTrue(POCKET_WIDEST * POCKET_H * (h / (POCKET_H + POCKET_STRIP_H)) >= w)
    }
}

/** 923: a song's name on a label (tape, polaroid, magazine ...): large on one line, over two where it's long, whole. */
class SongLines923Test {
    private val width: (String, Float) -> Float = { t, size -> t.length * size * 0.5f }

    @Test fun aShortNameStaysOnOneLine() {
        val (lines, size) = songLines("Paper Lanterns", 104f, 18f, 616f, width)
        org.junit.Assert.assertEquals(listOf("Paper Lanterns"), lines)
        assertTrue("$size", size > 80f)
    }

    @Test fun aLongNameTakesTwoLinesAndIsWhole() {
        val name = "The Long and Winding Night Train to the Last Station (Extended Version)"
        val (lines, size) = songLines(name, 104f, 18f, 616f, width)
        org.junit.Assert.assertEquals(2, lines.size)
        org.junit.Assert.assertEquals(name, lines.joinToString(" "))
        assertTrue("larger than on one line (18): $size", size >= 30f)
        assertTrue(lines.all { width(it, size) <= 616f })
    }

    @Test fun oneLongWordShrinks() {
        val (lines, size) = songLines("Supercalifragilisticexpialidocious", 104f, 18f, 616f, width)
        org.junit.Assert.assertEquals(1, lines.size)
        assertTrue(size in 18f..40f)
        assertFalse(lines[0].endsWith("…"))
    }

    /** 924: Twin desk's lit panel stays inside the 4 dp beside it; narrow ones grow as before. */
    @org.junit.Test fun theLitDeskPanelKeepsItsOutline() {
        org.junit.Assert.assertEquals(0.025f, deskLift(260f), 0.0001f)
        for (w in listOf(200f, 400f, 540f, 700f, 1200f)) org.junit.Assert.assertTrue("$w", w * deskLift(w) / 2f <= 4f)
        org.junit.Assert.assertEquals(0f, deskLift(0f), 0f)
    }
}
