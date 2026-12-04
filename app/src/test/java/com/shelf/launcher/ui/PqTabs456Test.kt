package com.shelf.launcher.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Update 456 (owner, RP Classic: "Continue playing", "Game Boy Advance", "Super Nintendo Entertainment System" tabs lost their
 * plate and were cut off / covered by the "+N ›" hint): a Pocket Quest tab's name is bounded by the bar's room, wraps onto a
 * second line, steps down to a readable minimum and only then slides — never measured as wide as the whole bar.
 */
class PqTabs456Test {
    private val src: String = listOf(
        File("../src_copy/ui/StylePocketQuest.kt"), File("src/main/java/com/shelf/launcher/ui/StylePocketQuest.kt"),
        File("app/src/main/java/com/shelf/launcher/ui/StylePocketQuest.kt"),
    ).first { it.exists() }.readText()
    private val tabs = src.substringAfter("private fun PqTabs(").substringBefore("/** Update 456: the widest")

    @Test fun nameBoundedByTheBar() {
        assertTrue(tabs.contains("val textMax = minOf("))
        // (812, D466: the selected tab may take up to the strip's width when its name doesn't fit - still bounded)
        // (815, D494: every tab up to the strip's own width - the strip scrolls; never under the old cap)
        assertTrue(tabs.contains("val cap = pqTabTextMax(stripW, textMax, tight, if (compact) 14.dp else 17.dp)") && tabs.contains("Modifier.widthIn(max = cap)"))
        assertTrue(tabs.contains("StableFullText("))
        assertTrue(tabs.contains("maxLines = 2"))
    }

    @Test fun noUnboundedOneLineName() {
        assertFalse(tabs.contains("maxLines = 1, softWrap = false"))
    }
}
