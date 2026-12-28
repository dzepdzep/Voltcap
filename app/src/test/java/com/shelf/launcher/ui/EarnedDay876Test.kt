package com.shelf.launcher.ui

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.Locale
import java.util.TimeZone

/** Update 876: the dates of achievements and comments read as people write them, in the handheld's own time. */
class EarnedDay876Test {
    private val zone = TimeZone.getDefault()
    private val locale = Locale.getDefault()
    @Before fun set() { Locale.setDefault(Locale.US); TimeZone.setDefault(TimeZone.getTimeZone("UTC")) }
    @After fun back() { Locale.setDefault(locale); TimeZone.setDefault(zone) }

    @Test fun aStampIsADay() {
        assertEquals("Dec 1, 2026", earnedDay("2026-12-01 10:00:00"))
        assertEquals("Dec 1, 2026", earnedDay(" 2026-12-01T10:00:00+00:00 "))
        assertEquals("Dec 1, 2026 10:00", earnedDayAndTime("2026-12-01 10:00:00"))
    }

    @Test fun theDayIsTheHandheldsOwn() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Zagreb"))
        assertEquals("Dec 2, 2026", earnedDay("2026-12-01 23:30:00"))
        assertEquals("2026-12-02", earnedDayKey("2026-12-01 23:30:00"))
    }

    @Test fun otherTextStaysAsGiven() {
        listOf("2026-12-01", "12 Mar 2024", "", "2026-13-41 10:00:00").forEach { assertEquals(it, earnedDay(it)) }
    }

    @Test fun thePagesSayTheDay() {
        val raw = "2026-12-01 10:00:00"
        assertEquals("Unlocked Dec 1, 2026", panelAwardLine(true, raw))
        assertEquals("UNLOCKED DEC 1, 2026", orbitTrackLine(true, raw).replace('\u00A0', ' '))
        assertEquals("earned dec 1, 2026", liveAwardLine(true, raw))
        assertEquals("Unlocked", heroUnlockLine(true, "")) // (Steam doesn't date every unlock)
    }

    @Test fun noScreenCutsTheRawDateAnyMore() {
        val ui = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map(::File).first { it.isDirectory }
        val raw = Regex("""(dateEarned\)?|Submitted)\??\.(let \{[^}]*)?it\.take\(10\)|(dateEarned\)?|Submitted)\?\.take\(10\)""")
        val left = ui.walkTopDown().filter { it.extension == "kt" }.flatMap { f -> f.readLines().filter { raw.containsMatchIn(it) }.map { f.name + ": " + it.trim() } }.toList()
        assertTrue(left.joinToString("\n"), left.isEmpty())
        assertFalse(earnedDay("2026-12-01 10:00:00").contains(":"))
    }

    @Test fun theCubesStandInEvenRows() {
        assertEquals(12, cubesInARow(24, 20)); assertEquals(20, cubesInARow(20, 20)); assertEquals(5, cubesInARow(5, 20))
        assertEquals(17, cubesInARow(50, 20)); assertEquals(1, cubesInARow(3, 0)); assertEquals(1, cubesInARow(0, 20))
    }

    @Test fun panelsDatesReadOnTheirRows() {
        val panel = androidx.compose.ui.graphics.Color(0xFFF2F4EE)
        val k = PanelInk(androidx.compose.ui.graphics.Color(0xFF20241C), androidx.compose.ui.graphics.Color(0xFF8BE234), panel)
        assertTrue(com.shelf.launcher.ui.theme.contrastRatio(k.earnedInk, panel) >= 4.4f)
    }
}
