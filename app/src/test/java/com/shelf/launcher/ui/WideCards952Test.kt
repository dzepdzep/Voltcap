package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 952 (D1050): the category page's wide cards fill a screen they don't fill by themselves, and keep 16:10 otherwise. */
class WideCards952Test {
    private fun bottom(w: Float, h: Float, count: Int, scale: Float = 1f): Float {
        val card = (w - 64f - 42f) / 4f
        val rows = (count + 3) / 4
        return 28f + 72f * scale + rows * (14f + card / wideCardRatio(w, h, count, 4, scale))
    }

    @Test fun fewCardsAreHigher() {
        assertTrue(wideCardRatio(640f, 427f, 8, 4, 1f) < 1.3f)
        assertTrue(wideCardRatio(853f, 480f, 4, 4, 1f) < 1.3f)
    }

    @Test fun manyCardsStayAsTheyWere() {
        assertEquals(1.6f, wideCardRatio(640f, 427f, 20, 4, 1f), 0.001f)
        assertEquals(1.6f / 1.2f, wideCardRatio(853f, 480f, 20, 4, 1.3f), 0.001f)
        assertEquals(1.6f, wideCardRatio(640f, 427f, 0, 4, 1f), 0.001f)
    }

    @Test fun neverPastTheFoot() {
        for ((w, h) in listOf(640f to 427f, 640f to 480f, 853f to 480f, 960f to 540f)) for (n in 1..12) {
            val r = wideCardRatio(w, h, n, 4, 1f)
            assertTrue("$w x $h, $n: $r", r in 1.05f..1.6f)
            if (r < 1.599f) assertTrue("$w x $h, $n ends at ${bottom(w, h, n)}", bottom(w, h, n) <= h - 20f)
        }
    }
}
