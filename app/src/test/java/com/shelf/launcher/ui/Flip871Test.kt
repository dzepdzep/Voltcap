package com.shelf.launcher.ui

import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 871: the rules behind the fixes from the Flip 2 check of qa-869. */
class Flip871Test {
    /** D760, D761: held down, one more place than the picked game stays in view, and the row never runs away from it. */
    @Test fun heldTheRowKeepsThePickedGameInView() {
        for (per in 1..8) for (dir in listOf(1, -1)) {
            var first = 0; var at = if (dir > 0) 0 else 40; first = firstInView(first, at, per, false, 41 - per, 0)
            repeat(30) {
                at += dir; first = firstInView(first, at, per, true, 41 - per, 0)
                assertTrue("$per: $at from $first", at in first until first + per)
                if (per >= 3 && at in 1..39) assertTrue("$per: nothing beside $at from $first", at - dir in first until first + per)
                val v = heldView(first - dir * 3f, first, per, true)
                assertTrue("$per: the glide at $v leaves $at", at >= v - 0.01f && at <= v + per - 1 + 0.01f)
            }
        }
        assertEquals("at rest the glide is left alone", 3.4f, heldView(3.4f, 20, 5, false), 0f)
    }

    /** D821: with Whole covers on, only a cover of the tile's own shape fills it. */
    @Test fun aTileShowsTheWholeCover() {
        assertEquals(WideCover.PRESENTED, WideCoverRules.whole(320f, 150f, 1f))
        assertEquals(WideCover.PRESENTED, WideCoverRules.whole(320f, 150f, 1.4f))
        assertEquals(WideCover.PRESENTED, WideCoverRules.whole(320f, 40f, 0.7f))
        assertEquals(WideCover.FILL, WideCoverRules.whole(320f, 150f, 2.1f))
        val b = WideCoverRules.place(320f, 150f, 1.4f, 0f, most = 0.9f)
        assertEquals("not squeezed to half the tile", 1.4f, b[2] / b[3], 0.02f); assertTrue(b[3] > 110f)
    }

    /** D782: beside a part the words end before it, at every size and with the menu open or not. */
    @Test fun arcticsWordsEndBeforeThePart() {
        for ((w, h) in listOf(698f to 392f, 853f to 480f, 640f to 480f)) for (font in listOf(1f, 1.3f)) for (open in listOf(false, true)) {
            val start = androidx.compose.ui.unit.Dp((if (open) 230f else 68f) + 22f); val part = PartSpots.of(HomeLayout.ARCTIC, w, h, font).firstOrNull() ?: continue
            val words = arcticWordsWidth(androidx.compose.ui.unit.Dp(w), start, open, androidx.compose.ui.unit.Dp(w * part.l))
            assertTrue("$w x $h font $font open $open: $words", (start + words).value <= w * part.l || words.value == 140f)
        }
    }

    /** D822: Spotlight's part ends above the two lines of key hints. */
    @Test fun spotlightsPartLeavesTheHints() = assertTrue(PartSpots.of(HomeLayout.SPOT, 698f, 392f, 1.3f).all { it.b <= 0.79f })
}
