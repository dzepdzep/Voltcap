package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 847: a home with only a few games - they stand in the middle, whole and apart, instead of in a corner. */
class FewGames847Test {
    private val sizes = listOf(853f to 480f, 1280f to 720f, 640f to 480f)

    @Test fun bubblesStandInTheMiddleWholeAndApart() {
        for ((w, h) in sizes) for (cols in 4..5) for (n in 1..3 * cols - 1) {
            val spots = (0 until n).map { bubbleSpot(it, cols, w, h, 40f, n) }
            for ((x, y, d) in spots) {
                assertTrue("$w $cols $n", x - d / 2 >= 0f && x + d / 2 <= w && y - d / 2 >= 40f && y + d / 2 <= h)
            }
            for (i in spots.indices) for (j in 0 until i) {
                val (a, b) = spots[i] to spots[j]
                assertTrue("$w $cols $n: $i on $j", kotlin.math.hypot(a.first - b.first, a.second - b.second) >= (a.third + b.third) / 2)
            }
            if (n <= cols) assertEquals("$w $cols $n", w / 2, spots.map { it.first }.average().toFloat(), 0.5f)
        }
    }

    @Test fun aFullPageIsAsItWas() {
        for (s in 0 until 14) assertEquals(bubbleSpot(s, 5, 853f, 480f, 40f), bubbleSpot(s, 5, 853f, 480f, 40f, 14))
    }

    @Test fun theCardsOneRowGrowsOnlyWhereItFits() {
        assertEquals(1.3f, mcFew(4, 7, 4), 0f)
        assertEquals(1f, mcFew(7, 7, 4), 0f)
        assertEquals(1f, mcFew(8, 7, 4), 0f)
        assertEquals(1f, mcFew(3, 7, 1), 0f)
        assertEquals(1f, mcFew(0, 7, 3), 0f)
        for (n in 1..7) assertTrue(mcFew(n, 7, 3) * n <= 7.0001f)
    }
}
