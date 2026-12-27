package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 854: every sub-page of Settings says what is inside it, in few words. */
class SettingsHints854Test {
    private val pages = SettingsIndex.all.mapNotNull { it.subpage }.distinct()

    @Test fun everySubpageHasALine() = assertEquals(emptyList<String>(), pages.filter { SettingsHints.of(it) == null })

    @Test fun theLinesAreShortAndDiffer() {
        val lines = pages.mapNotNull { SettingsHints.of(it) }
        assertTrue(lines.filter { it.length > 80 }.toString(), lines.all { it.length <= 80 })
        assertEquals(lines.size, lines.toSet().size)
    }

    /** The list says "53 home layouts". */
    @Test fun theNumberOfLayoutsIsRight() {
        val n = Regex("\\d+").find(SettingsHints.of("Layout & presets")!!)!!.value.toInt()
        assertEquals(com.shelf.launcher.data.HomeLayout.values().size, n)
    }

    /** Grid, cases at their real sizes: the cell has the biggest case's shape. */
    @Test fun realCasesFillTheirCell() {
        assertEquals(0.7f, realCaseAspect(null), 0f)
        assertEquals(178f / 190f, realCaseAspect(RealCaseRef(178f, 190f)), 0.001f)
        assertEquals(1.4f, realCaseAspect(RealCaseRef(500f, 100f)), 0f)
    }
}
