package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 800: the pure parts of the D408 / D418 / D436 fixes (S1 / S2 re-run 2 on ca32d9a, 1 Dec). */
internal class FitHelpers800Test {
    private fun src(n: String) = listOf("src/main/java/com/shelf/launcher/ui/$n", "app/src/main/java/com/shelf/launcher/ui/$n").map { File(it) }.first { it.exists() }.readText()

    /** A monospace-like model: every letter 0.6 em plus the spacing; [room] in sp units. */
    private fun fitsIn(room: Float) = { l: String, size: Float, sp: Float -> l.length * (0.6f * size + sp) <= room }

    @Test fun trackedFitTightensSpacingBeforeShrinking() {
        // 'SELECTED TITLE' (14) at 9 sp / 2 sp needs 103.6; 100 fits at 1.5 sp spacing, still 9 sp
        assertEquals(Triple("SELECTED TITLE", 9f, 1.5f), trackedFit(listOf("SELECTED TITLE"), 9f, 8f, 2f, 0.5f, fitsIn(100f)))
        // tighter room: spacing at its minimum first, then the size steps down
        val p = trackedFit(listOf("SELECTED TITLE"), 9f, 8f, 2f, 0.5f, fitsIn(80f))!!
        assertEquals(0.5f, p.third); assertTrue(p.second < 9f && p.second >= 8f)
        // nothing fits: null (the caller slides)
        assertNull(trackedFit(listOf("SELECTED TITLE"), 9f, 8f, 2f, 0.5f, fitsIn(40f)))
        // fits as it is: unchanged
        assertEquals(Triple("ALL", 13f, 2f), trackedFit(listOf("ALL"), 13f, 11f, 2f, 0.5f, fitsIn(200f)))
    }

    @Test fun trackedFitTakesTheShortFormOnlyWhenTheWholeCannotFit() {
        val room = fitsIn(60f)
        val p = trackedFit(listOf("PLAYSTATION 2", "PS2"), 9f, 8f, 1f, 0f, room)!!
        assertEquals("PS2", p.first); assertEquals(9f, p.second); assertEquals(1f, p.third)
        assertEquals("OTHER APPS", trackedFit(listOf("OTHER APPS", "APPS"), 9f, 8f, 1f, 0f, fitsIn(60f))!!.first)
        // empty / duplicate short forms are ignored
        assertNull(trackedFit(listOf("PLAYSTATION 2", "", "PLAYSTATION 2"), 9f, 8f, 1f, 0f, fitsIn(10f)))
    }

    @Test fun wheelNamesMayStepDownButStayReadable() {
        assertEquals(8f, wholeWordsMin(10.sp).value, 0.001f)   // the Hero side names (fitMin(10 sp) was 10 sp: no step at all)
        assertEquals(10f, wholeWordsMin(13.sp).value, 0.001f)  // the one you're on keeps fitMin
        assertEquals(7f, wholeWordsMin(8.sp).value, 0.001f)    // never under 7 sp
        assertEquals(listOf("Pokemon", "Silver"), nameWords("Pokemon  Silver"))
        assertEquals(listOf("Banjo-Kazooie"), nameWords("Banjo-Kazooie"))
    }

    @Test fun tinyPlatesOnlyUnder56dp() {
        assertTrue(namePlateTiny(49.dp)); assertFalse(namePlateTiny(56.dp)); assertFalse(namePlateTiny(120.dp))
        assertEquals(7.5f, NAME_PLATE_TINY_MIN, 0f)
    }

    @Test fun wiredWhereTheDevicesFoundTheCuts() {
        val gc = src("StyleGreenCore.kt")
        assertTrue("DETAILS / PLAY keys", gc.contains("TrackedFitText(text, if (primary) gcTone(Color(0xFF03130A)) else accent, 11.sp, letterSpacing = 2.sp, minSize = 9.sp"))
        assertTrue("console line beside the logo", gc.contains("short = com.shelf.launcher.data.ConsoleNames.short(g.platform).uppercase()"))
        assertTrue("header path", gc.contains("minSpacing = 0.sp, short = short, shortest = shortest, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false)"))
        assertFalse("no FullTextOrShort left in the header", gc.contains("FullTextOrShort("))
        val hero = src("HeroCarousel.kt")
        assertTrue("the name room ends at the cover one row down too", hero.contains("c.nameEdge = if (mirrored) maxOf(own, next) else minOf(own, next)"))
        assertTrue(hero.contains("p.place(if (mirrored) (n.nameEdge + 12.dp).roundToPx() else 8.dp.roundToPx()"))
        assertTrue(src("ScrollingName.kt").contains("WholeWordsFitAutoSize(fontSize.value, min.value, words)"))
        assertTrue("plates and labels are marked for homecut (D442)", src("StyleHomes.kt").contains("this[QaClip.Plate] = true") &&
            src("FitText.kt").contains("this[QaClip.Label] = true"))
    }
}
