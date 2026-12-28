package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 874: the rules behind the fixes from the Flip 2 check of qa-871. */
class Flip874Test {
    /** D835: a story taller than its page goes by in steps, and only then does the press go on. */
    @Test fun aPageScrollsBeforeThePressGoesOn() {
        assertEquals("nothing below", 0f, pageRowStep(0f, 100f, 200f, 0, false, 1), 0f)
        assertEquals("a whole row with another below goes on", 0f, pageRowStep(0f, 100f, 200f, 300, true, 1), 0f)
        assertEquals("facts below the last row", 40f, pageRowStep(0f, 100f, 200f, 40, false, 1), 0f)
        assertEquals("facts above the first row", -120f, pageRowStep(20f, 100f, 200f, 150, false, -1), 0.01f)
        var at = 0f; var n = 0
        while (true) { val by = pageRowStep(-at, 900f - at, 200f, (700 - at).toInt(), true, 1); if (by == 0f) break; at += by; n++ }
        assertEquals(700f, at, 1f); assertTrue("in $n steps", n in 5..8)
    }

    /** D829: a box fills in few frames where the handheld is quick, and goes back to small steps where it isn't. */
    @Test fun aBoxFillsAsFastAsTheHandheldCan() {
        fun frames(ms: Long): Int { var upto = BOX_COMPOSE_FIRST; var step = BOX_COMPOSE_PER_FRAME; var n = 0; while (upto < 60) { if (n > 0) step = boxComposeStep(step, ms); upto += step; n++ }; return n }
        assertTrue("${frames(16)}", frames(16) <= 5)
        assertEquals(BOX_COMPOSE_PER_FRAME, boxComposeStep(32, 60))
    }

    /** The play time made up for a handheld check: most for the first game, nothing in the future. */
    @Test fun madeUpPlayFitsTheRecap() {
        val now = 1_800_000_000_000L; val s = QaArtFixture.sessions((1..12).map { "g$it" }, now)
        val by = s.groupBy { it.key }.mapValues { e -> e.value.sumOf { it.ms } / 3_600_000f }
        assertTrue("$by", by.getValue("g1") > 100f && by.size == 8 && by.values.toList() == by.values.sortedDescending())
        assertTrue(s.all { it.start + it.ms <= now && it.start > now - 75L * 86_400_000L })
        assertTrue("some this week", s.count { it.start > now - 7L * 86_400_000L } >= 5)
    }
}
