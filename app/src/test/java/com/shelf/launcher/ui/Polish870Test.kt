package com.shelf.launcher.ui

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 870: the game windows' own pages (facts side by side, Order at the end, the scroll bar's room) and popups at Voltcap's own text size. */
class Polish870Test {
    private val ui = File("src/main/java/com/shelf/launcher/ui")

    @Test fun factsStandSideBySideWhereTheyFit() {
        assertEquals(1, nativeFactCols(200f, 150f, 4f, 6))
        assertEquals(2, nativeFactCols(310f, 150f, 4f, 6))
        assertEquals(3, nativeFactCols(900f, 150f, 4f, 6))
        // four facts in three columns take two rows as well: two wider columns
        assertEquals(2, nativeFactCols(900f, 150f, 4f, 4))
        assertEquals(1, nativeFactCols(900f, 150f, 4f, 1))
    }

    @Test fun orderStandsAtTheRowsEndInEveryWindow() {
        val left = ui.listFiles()!!.filter { it.name.startsWith("WinPages") && it.name != "WinPagesTv.kt" }
            .filter { it.readText().contains("t.nextOrder, Modifier.weight(1f, fill = false)") }.map { it.name }
        assertTrue("$left", left.isEmpty())
    }

    @Test fun ribbonTabsKeepOneLine() {
        assertEquals(12f, ribbonTabSp(300, 300), 0f)
        assertTrue(ribbonTabSp(330, 300) in 10f..10.9f)
        assertEquals(12f, ribbonTabSp(500, 300), 0f) // far too long: two lines at full size
    }

    @Test fun ownSizesReachEveryPopup() {
        val d = Density(2f, 1.3f)
        assertSame(d, AppScale().on(d))
        val on = AppScale(1.12f, 1.15f).on(d)
        assertEquals(2.24f, on.density, 0.001f); assertEquals(1.495f, on.fontScale, 0.001f)
        // every window goes through ScaledDialog (a plain Dialog starts at the system's size again)
        val plain = File("src/main/java").walkTopDown().filter { it.extension == "kt" && it.name != "ScaledDialog.kt" }
            .filter { f -> f.readLines().any { l -> l.trim() == "import androidx.compose.ui.window.Dialog" || l.contains("androidx.compose.ui.window.Dialog(") } }.map { it.name }.toList()
        assertTrue("$plain", plain.isEmpty())
    }
}
