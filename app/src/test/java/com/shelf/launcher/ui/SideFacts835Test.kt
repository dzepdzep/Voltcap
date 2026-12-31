package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 835 (D608 - whole-UI review): the Side menu's console and time played, under the capsule, shared one line that shrank to 6 sp in
 * the narrow panel. A line each now, never under 7 sp, in the room the capsule already kept free. Fails on 834 (one line, 6 sp).
 */
internal class SideFacts835Test {
    @Test fun theFactsHaveALineEachInTheSameRoom() {
        // capsule 104 + name 28 + two fact lines + gap 6: what the panel keeps free under its menu, unchanged
        assertEquals(160, SIDE_CAPSULE_ROOM_DP)
        assertEquals(160, 104 + 28 + 2 * SIDE_FACT_LINE_DP + 6)
        assertTrue("readable at the least", SIDE_FACT_MIN_SP >= 7f)
        // a line of the largest size (8.5 sp x 1.18) fits its room at x1.0
        assertTrue(8.5f * 1.18f <= SIDE_FACT_LINE_DP)
    }

    @Test fun thePanelUsesThem() {
        val src = listOf("src/main", "app/src/main").map { java.io.File("$it/java/com/shelf/launcher/ui/StyleSideMenu.kt") }.first { it.exists() }.readText()
        assertTrue("no 6 sp line left", "minSize = 6.sp" !in src)
        assertTrue("minSize = SIDE_FACT_MIN_SP.sp" in src && "height(SIDE_FACT_LINE_DP.dp)" in src && "SIDE_CAPSULE_ROOM_DP.dp <= panelH" in src)
        // the console and the time are two texts, not one joined by a dot
        assertTrue("LocalTitleOptions.current.console(g.platform) + \" · \"" !in src)
    }
}
