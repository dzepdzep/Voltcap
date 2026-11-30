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

    @Test fun onlyTheRepresentativeLayoutsAreDesignedYet() {
        val designed = HomeLayout.entries.filter { it.statusPlacement2() != StatusPlacement.BAND }.associateWith { it.statusPlacement2() }
        assertEquals(
            mapOf(
                HomeLayout.CLASSIC to StatusPlacement.FLOATING, HomeLayout.HERO to StatusPlacement.FLOATING,
                HomeLayout.SPOT to StatusPlacement.FLOATING, HomeLayout.CINEMA to StatusPlacement.FLOATING,
                HomeLayout.ARCADE to StatusPlacement.CONTEXTUAL, HomeLayout.CASEFLOW to StatusPlacement.CONTEXTUAL,
                HomeLayout.NIGHT to StatusPlacement.CONTEXTUAL, HomeLayout.BAR to StatusPlacement.CONTEXTUAL,
                HomeLayout.CUBE to StatusPlacement.INTEGRATED, HomeLayout.BOX to StatusPlacement.INTEGRATED,
                HomeLayout.STORAGE to StatusPlacement.INTEGRATED, HomeLayout.MEMCARD to StatusPlacement.INTEGRATED
            ),
            designed
        )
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
