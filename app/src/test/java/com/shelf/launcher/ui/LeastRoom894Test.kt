package com.shelf.launcher.ui

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** 894 (D907): the largest sizes never leave a window less than 320 dp on its shorter side, and never make anything smaller than the handheld's own. */
class LeastRoom894Test {
    @Test fun theThorKeepsItsRoom() {
        val own = 389 / 160f
        val d = densityWithRoom(Density(own * 1.5f, 1.6f), 1080, own)
        assertEquals(320f, 1080 / d.density, 0.01f); assertEquals("the letters keep their factor", 1.6f, d.fontScale, 0f)
    }
    @Test fun whereThereIsRoomNothingChanges() {
        val flip2 = Density(2.25f * 1.5f, 1.6f); assertSame(flip2, densityWithRoom(flip2, 1080, 2.25f))
        val thor = Density(389 / 160f * 1.12f, 1.4f); assertSame("Voltcap's own largest alone", thor, densityWithRoom(thor, 1080, 389 / 160f))
        assertSame(thor, densityWithRoom(thor, 0, 389 / 160f))
    }
    @Test fun neverSmallerThanTheHandheldsOwn() {
        assertEquals(2f, densityWithRoom(Density(2.6f, 1f), 600, 2f).density, 0f)
        val small = Density(1.7f, 1f); assertSame("made smaller in Android on purpose", small, densityWithRoom(small, 500, 2f))
    }
}
