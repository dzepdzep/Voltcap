package com.shelf.launcher.ui

import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * 790 Status Bar 2.0 (preview): no silent change for anyone - the preview is off by default and BAND (today's bar, today's
 * max(46 dp, bar + 4 dp) room) is what every layout gets without it; the designed families are the representative layouts only.
 * (The layout checks with the preview on - collisions, pieces on screen, x1.0 / x1.3, crowded - are StatusAudit790RoboTest's v2 pass.)
 */
class StatusBar2Preview790Test {
    @Test fun previewIsOffByDefault() = assertFalse(Features.statusV2.default)

    @Test fun bandLeavesTheLookAsItIs() {
        assertSame(PlainStatusLook, PlainStatusLook.placed(StatusPlacement.BAND))
    }

    /** 791: every layout has its own designed placement now; only the four that draw their own header keep none (battery / alerts go
     *  into that header). Changing a layout's placement is a design decision - this list makes it a visible one. */
    @Test fun everyLayoutHasItsDesignedPlacement() {
        val p = HomeLayout.entries.associateWith { it.statusPlacement2() }
        val own = setOf(HomeLayout.CHAN, HomeLayout.POCKET, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON)
        for (l in own) assertEquals("$l draws its own header", StatusPlacement.BAND, p[l])
        for (l in HomeLayout.entries - own) org.junit.Assert.assertNotEquals("$l has no 2.0 design", StatusPlacement.BAND, p[l])
        // the owner's 30 Nov notes, pinned
        assertEquals(StatusPlacement.CONTEXTUAL, p[HomeLayout.ARCADE]); assertEquals(StatusPlacement.CONTEXTUAL, p[HomeLayout.CASEFLOW])
        assertEquals(StatusPlacement.FLOATING, p[HomeLayout.CINEMA]); assertEquals(StatusPlacement.INTEGRATED, p[HomeLayout.CUBE])
        assertEquals(StatusPlacement.CONTEXTUAL, p[HomeLayout.NIGHT]); assertEquals(StatusPlacement.INTEGRATED, p[HomeLayout.STORAGE])
        assertEquals(StatusPlacement.INTEGRATED, p[HomeLayout.BOX]); assertEquals(StatusPlacement.INTEGRATED, p[HomeLayout.MEMCARD])
        // every allowed placement list holds the layout's own design (an override can always go back)
        for (l in HomeLayout.entries - own) org.junit.Assert.assertTrue(l.name, p[l] in l.statusPlacementsAllowed())
    }

    /** 791: overrides - only a placement the layout allows wins; "the layout's design" removes the override; bad text is ignored. */
    @Test fun overridesKeepToWhatTheLayoutAllows() {
        try {
            StatusV2Prefs.resetForTest()
            StatusV2Prefs.setOverride(HomeLayout.CUBE, StatusPlacement.FLOATING)
            assertEquals(StatusPlacement.FLOATING, statusPlacementFor(HomeLayout.CUBE))
            StatusV2Prefs.setOverride(HomeLayout.CUBE, null)
            assertEquals(StatusPlacement.INTEGRATED, statusPlacementFor(HomeLayout.CUBE))
            Features.statusV2Over.value = "CLASSIC=INTEGRATED;NOPE=FLOATING;CUBE=WHAT"
            // (Classic has no header to join: Integrated isn't allowed there - its design stays)
            assertEquals(StatusPlacement.FLOATING, statusPlacementFor(HomeLayout.CLASSIC))
            assertEquals(StatusPlacement.INTEGRATED, statusPlacementFor(HomeLayout.CUBE))
            assertEquals(4, Features.statusV2Reveal.default)
        } finally { StatusV2Prefs.resetForTest() }
    }

    @Test fun noBandAcrossTheScreenOutsideBand() {
        val shaded = PlainStatusLook.copy(shade = 0.4f)
        for (p in listOf(StatusPlacement.FLOATING, StatusPlacement.CONTEXTUAL, StatusPlacement.INTEGRATED)) {
            val l = shaded.placed(p)
            assertEquals(0f, l.shade)
            assertFalse(l.backing == BarBacking.SHADE || l.backing == BarBacking.TOOLBAR)
        }
        // a layout's own box (a label, a facet, an LCD) stays
        val label = StatusLook(BarBacking.LABEL)
        assertEquals(BarBacking.LABEL, label.placed(StatusPlacement.INTEGRATED).backing)
    }
}
