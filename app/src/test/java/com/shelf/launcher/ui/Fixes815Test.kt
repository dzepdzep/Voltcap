package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 815: the app findings of the 812 hardware re-run (D456, D485, D490, D491, D494) - pure rules and where they are used. */
class Fixes815Test {
    private fun src(name: String): String =
        listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map { File(it, name) }.first { it.exists() }.readText()

    @Test fun aPictureThatFailedCountsAsNone() { // D491
        assertTrue(pictureMissing(null) { false })
        assertTrue(pictureMissing("https://x/cover.png") { true })   // the link failed: the plate shows the name - no second caption
        assertFalse(pictureMissing("https://x/cover.png") { false })
        assertTrue(src("StyleHomes.kt").contains("pictureMissing(if (wide) wide(g) else (cover(g) ?: wide(g)))"))
    }

    @Test fun batteryPercentStaysUntilTheSearchAndPadsHaveGone() { // D456 (KONKR x1.3 reveal)
        // narrow alone (< 520 dp, the KONKR at x1.3) no longer hides it
        assertTrue(statusPercentShown(true, 0, narrow = true, voltGauge = true))
        assertTrue(statusPercentShown(true, 3, narrow = true, voltGauge = true))
        assertFalse(statusPercentShown(true, 4, narrow = true, voltGauge = true))
        assertTrue(statusPercentShown(true, 4, narrow = false, voltGauge = false))
        assertFalse(statusPercentShown(true, 5, narrow = false, voltGauge = false))
        for (w in listOf(400, 640, 1240)) for (v in listOf(false, true)) for (l in 0 until STATUS_LEVELS)
            if (statusPointsShown(w, l)) assertTrue(statusPercentShown(true, l, w < 520, v))
    }

    @Test fun aSearchJumpToAHeadingHandsTheFocusDown() { // D485
        val j = src("SettingsJump.kt")
        assertTrue(j.contains("if (inside.value) runCatching { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }"))
        // the stop exists only during that moment - a switched-off stop still caught the D-pad (SettingsExtras486RoboTest)
        assertTrue(j.contains(".then(if (stop.value) Modifier.focusable() else Modifier)"))
        assertFalse(j.contains("canFocus = stop.value"))
    }

    @Test fun timelineDatesUseTheSharedShortLabelRule() { // D490
        val t = src("StyleTimelineHistory.kt")
        assertTrue(t.contains("if (date != null && !spinesOn(c.type)) FitText("))
        assertTrue(t.contains("slideWhenCut = true, extraLine = false, textAlign = TextAlign.Center"))
        assertTrue(shortLabelCondenses("Never played"))
    }

    @Test fun pocketTabsTakeTheirOwnWidthInTheScrollingStrip() { // D494
        // RP Classic x1.3 crowded: a 120 dp strip, the old cap 56 dp -> the name gets the strip less the sides and the icon
        assertEquals(120.dp - 16.dp - 22.dp, pqTabTextMax(120.dp, 56.dp, tight = false, iconW = 17.dp))
        assertEquals(120.dp - 16.dp, pqTabTextMax(120.dp, 56.dp, tight = true, iconW = 17.dp))
        assertEquals(56.dp, pqTabTextMax(60.dp, 56.dp, tight = false, iconW = 17.dp)) // never under the old cap
    }

    @Test fun pocketSelectedNameWholeOrItsShortName() { // D498
        assertTrue(pqNameWhole(false, 30, 32))
        assertFalse(pqNameWhole(false, 40, 32))   // two lines in a one-line strip (RP Classic x1.3)
        assertFalse(pqNameWhole(true, 20, 32))    // overflow or a split word
        val pq = src("StylePocketQuest.kt")
        assertTrue(pq.contains("if (pqNameWhole(r.hasVisualOverflow || brokenWord(r), r.size.height, roomH)) full else short"))
        assertTrue(com.shelf.launcher.data.ConsoleNames.short("Genesis").length < com.shelf.launcher.data.ConsoleNames.label("Genesis").length)
    }
}
