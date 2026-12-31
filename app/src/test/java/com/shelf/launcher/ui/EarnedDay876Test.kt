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
        assertEquals("Dec 1, 2026 10:00 AM", earnedDayAndTime("2026-12-01 10:00:00"))
    }

    @Test fun theDayIsTheHandheldsOwn() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Zagreb"))
        assertEquals("Dec 2, 2026", earnedDay("2026-12-01 23:30:00"))
        assertEquals("2026-12-02", earnedDayKey("2026-12-01 23:30:00"))
    }

    /** 919: times are the handheld's too, and in its own way of writing them. */
    @Test fun theTimeIsTheHandheldsOwn() {
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Zagreb"))
        assertEquals("12:30 AM", earnedClock("2026-12-01 23:30:00"))
        Locale.setDefault(Locale.GERMANY)
        assertEquals("00:30", earnedClock("2026-12-01 23:30:00"))
        assertEquals("", earnedClock("")); assertEquals("", earnedClock("2026-12-01"))
    }

    /** 919: a release's day is a calendar day: west of Greenwich it isn't the day before. */
    @Test fun aReleaseDayStaysThatDay() {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
        assertEquals("Dec 31, 2026", plainDayText("2026-12-31"))
        assertEquals("Dec 31, 2026", plainDayText("2026-12-31T08:00:00Z"))
        listOf("", "soon", "2026-13-41").forEach { assertEquals(it, plainDayText(it)) }
    }

    /** 919: release notes are read whole and without the site's marks. */
    @Test fun releaseNotesReadAsWords() {
        val t = releaseNotesText("## What's new\n\n- **Museum** opens\n- `Volt IQ`, [read more](https://example.org/x)\n" + "word ".repeat(300) + "end")
        assertTrue(t, "**" !in t && "##" !in t && "`" !in t)
        assertTrue(t.contains("Museum opens")); assertTrue(t, t.contains("Volt IQ, read more\n")); assertTrue(t.trimEnd().endsWith("end"))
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
