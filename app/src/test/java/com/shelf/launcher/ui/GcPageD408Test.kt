package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 797 (D408, S1 / S2 re-run 1 Dec on fdc18e5: every suite starts in a fresh QA process, where Green core opens on its MENU page,
 * so the GAMES-page header the 2.0 cluster had covered was never captured). `voltcap_test_gcpage` opens a page - QA hooks only.
 */
internal class GcPageD408Test {
    @Test fun parsesThePageNames() {
        assertEquals(GreenCoreNav.Page.GAMES, qaGcPage("GAMES"))
        assertEquals(GreenCoreNav.Page.GAMES, qaGcPage(" games "))
        assertEquals(GreenCoreNav.Page.SYSTEMS, qaGcPage("systems"))
        assertEquals(GreenCoreNav.Page.MENU, qaGcPage("Menu"))
        assertNull(qaGcPage(""))
        assertNull(qaGcPage("WINDOW"))
    }

    @Test fun theExtraIsBehindTheQaHooks() {
        val src = File("src/main/java/com/shelf/launcher/ui/TestHooks.kt").takeIf { it.exists() }
            ?: File("app/src/main/java/com/shelf/launcher/ui/TestHooks.kt")
        val line = src.readLines().single { "\"voltcap_test_gcpage\"" in it }
        assertTrue("only with the QA hooks on", "if (enabled(context))" in line)
    }
}
