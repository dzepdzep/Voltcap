package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 835 (D612, D609): the Settings header's blurb is never cut mid-sentence, and a percent value reads "42 %" everywhere in Settings.
 *
 * At 640 dp wide and larger text the blurb had four lines of some 22 letters beside a 280 dp search field and simply ended
 * ("... size and text, effects and"). Now it steps down to fit (FitText: a fifth line, then a slide - never an end without the
 * rest) and the search field is narrower on a narrow window.
 */
class SettingsHeader835Test {
    private fun src(name: String): String = listOf("src/main/java/com/shelf/launcher/ui/$name", "app/src/main/java/com/shelf/launcher/ui/$name")
        .map(::File).first { it.exists() }.readText()

    @Test fun theSearchFieldLeavesTheBlurbRoomOnANarrowWindow() {
        assertEquals(200f, settingsSearchWidth(640f), 0f)
        assertEquals(200f, settingsSearchWidth(759f), 0f)
        assertEquals("a wide window keeps the field as it was", 280f, settingsSearchWidth(760f), 0f)
        assertEquals(280f, settingsSearchWidth(1280f), 0f)
    }

    /** 935: the blurb has no line cap, so it always ends; a window too narrow for it (or large text) leaves it out instead of cutting it. */
    @Test fun theBlurbIsWholeOrNotThere() {
        val s = src("SettingsDialog.kt")
        val at = s.indexOf("category.blurb,")
        assertTrue("the header's blurb is drawn", at > 0)
        assertTrue("only where it has the room", "if (!compact && !narrowHeader) {" in s.substring(at - 200, at))
        val call = s.substring(at, s.indexOf("\n                        }", at))
        assertFalse("nothing that ends it early", "maxLines" in call || "overflow" in call)
        assertTrue("the search field follows the window", "settingsSearchWidth(windowW.value)" in s)
    }

    @Test fun percentValuesHaveTheirSpaceInEverySettingsSlider() {
        val dir = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map(::File).first { it.exists() }
        val tight = Regex("""valueText = \{[^}]*\$(it|\{it\})%""")
        val left = dir.listFiles { f -> f.name.endsWith(".kt") && f.name != "ThemeShaders.kt" }!!.sortedBy { it.name }
            .flatMap { f -> f.readLines().mapIndexedNotNull { i, l -> if (tight.containsMatchIn(l)) "${f.name}:${i + 1}" else null } }
        assertTrue("slider values written \"42%\" (the rest of Settings writes \"42 %\"): $left", left.isEmpty())
        assertTrue("the default slider value too", "\"\${drag.roundToInt()} %\"" in src("SettingsSlider.kt"))
    }
}
