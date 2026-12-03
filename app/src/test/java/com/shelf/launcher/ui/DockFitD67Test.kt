package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** 794 (D67, RP Classic): a big logo placed in Edit Home never covers the games row's name line out of edit mode. */
internal class DockFitD67Test {
    private fun bottom(top: Float, h: Float, r: Pair<Float, Float>) = top - r.second + h * r.first

    @Test fun clearLogoIsUntouched() = assertEquals(1f to 0f, dockFit(20f, 80f, 200f))

    @Test fun aLittleOverShrinks() {
        val r = dockFit(100f, 120f, 200f) // room 94 of 120 -> 0.78, no lift
        assertEquals(0f, r.second, 0.001f)
        assertEquals(194f, bottom(100f, 120f, r), 0.01f)
    }

    @Test fun halfStillOverIsLiftedClear() {
        // the RP Classic case: the logo starts 40 dp above the row and is 160 dp tall - half is 80, so it was over by 46 dp
        val r = dockFit(154f, 160f, 200f)
        assertEquals(0.5f, r.first, 0.001f)
        assertEquals(194f, bottom(154f, 160f, r), 0.01f)   // before 794: 234 (over the name line)
    }

    @Test fun neverLiftedAboveTheScreen() {
        val r = dockFit(10f, 400f, 200f)
        assertEquals(10f, r.second, 0.001f)
    }

    @Test fun placedInsideTheRowOnPurposeStays() = assertEquals(1f to 0f, dockFit(210f, 50f, 200f))
}
