package com.shelf.launcher.ui

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 847: the cover that starts a game leaves from the card you picked and lands in the middle, without a jump on the way. */
class Launch847Test {
    /** The cover lies over its own card: what is seen of it (through both) never gets darker before it lands. */
    @Test fun theCoverNeverGoesDarkOnTheWayOut() {
        for (t in 0..340 step 4) { val s = IgnState(t.toFloat(), true); val light = s.seen + (1f - s.seen) * (1f - s.scrim); assertTrue("$t ms: $light", light > 0.97f) }
        assertEquals("without a card's place it rises as before", IgnState(100f).rise, IgnState(100f).seen, 0f)
    }

    private val goal = Rect(300f, 80f, 500f, 380f)

    @Test fun itStartsOnTheCardAndEndsInTheMiddle() {
        for (card in listOf(Rect(20f, 200f, 120f, 350f), Rect(700f, 300f, 780f, 340f), Rect(250f, 20f, 650f, 460f))) {
            val (s, x, y) = launchFly(card, goal, 0f)
            assertEquals(card.center.x, goal.center.x + x, 0.01f); assertEquals(card.center.y, goal.center.y + y, 0.01f)
            assertTrue("inside its card: $card", goal.width * s <= card.width + 0.01f && goal.height * s <= card.height + 0.01f)
            assertEquals(Triple(1f, 0f, 0f), launchFly(card, goal, 1f).let { Triple(it.first, it.second + 0f, it.third + 0f) })
            var last = launchFly(card, goal, 0f)
            for (i in 1..50) { val n = launchFly(card, goal, i / 50f); assertTrue(kotlin.math.abs(n.second - last.second) < 12f && kotlin.math.abs(n.first - last.first) < 0.06f); last = n }
        }
    }
}
