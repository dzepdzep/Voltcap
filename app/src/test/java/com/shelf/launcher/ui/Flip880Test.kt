package com.shelf.launcher.ui

import com.shelf.launcher.data.PhysicalOverrides
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 880: the rules behind the fixes from the Flip 2 check of qa-878. */
class Flip880Test {
    /** D843: a logo that can't be loaded counts as none, at once, and isn't waited for a second time. */
    @Test fun aLogoThatFailedIsNotWaitedFor() {
        val url = "art://flip880"; val loading = SoftLoad(null, false); val failed = SoftLoad(null, true)
        assertTrue(PartsMissing.settled(null, loading))
        assertFalse(PartsMissing.settled(url, loading))
        assertTrue(PartsMissing.settled(url, failed))
        PartsMissing.note(url, loading); assertFalse("still on its way", PartsMissing.settled(url, loading))
        PartsMissing.note(url, failed); assertTrue("known to be missing", PartsMissing.settled(url, loading))
    }

    /** D845: a picture of your own is never taken for a scanned one. */
    @Test fun yourOwnPictureIsNotPartOfTheScans() {
        val mine = mapOf("Disc / cartridge" to "file:///mine.png"); val shown = listOf("Title screen" to "t", "Disc / cartridge" to "file:///mine.png")
        assertEquals(listOf("Title screen" to "t"), PhysicalOverrides.base(null, null, shown, mine))
        assertEquals("before the first pick", shown, PhysicalOverrides.base(null, null, shown, emptyMap()))
        assertEquals(listOf("Box" to "b"), PhysicalOverrides.base(null, listOf("Box" to "b"), shown, mine))
        assertEquals(listOf("Box" to "s"), PhysicalOverrides.base(listOf("Box" to "s"), listOf("Box" to "b"), shown, mine))
        val scan = mapOf(BoxTexture.LABEL to "file:///full.png")
        assertEquals("nor a cut of your own case scan", emptyList<Pair<String, String>>(),
            PhysicalOverrides.base(null, null, listOf(BoxTexture.LABEL to "file:///full.png", "Box" to "cut:front:PS2:file:///full.png"), scan))
    }

    /** D846: an ordinary 2:3 cover fills its square tile. */
    @Test fun aTallCoverFillsItsTile() {
        assertTrue(SmartFill.fills(2f / 3f, 1f, ArtFallback.TILE_CUT)); assertTrue(SmartFill.fills(600f / 900f, 1f, ArtFallback.TILE_CUT))
        assertFalse("16:9 stands whole", SmartFill.fills(16f / 9f, 1f, ArtFallback.TILE_CUT))
    }

    /** D847: only badges that stand whole. */
    @Test fun badgesFitTheirBox() {
        assertEquals("the Flip 2's box", 4, magBadges(116f, 5)); assertEquals(5, magBadges(132f, 5)); assertEquals(4, magBadges(131f, 5))
        assertEquals(2, magBadges(400f, 2)); assertEquals(1, magBadges(10f, 5))
    }

    @Test fun anEarnedDayStaysTogether() = assertEquals("UNLOCKED NOV\u00A01,\u00A02026", orbitTrackLine(true, "2026-11-01 10:00:00"))
}
