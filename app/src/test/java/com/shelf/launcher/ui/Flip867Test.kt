package com.shelf.launcher.ui

import com.shelf.launcher.data.HomeLayout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** 867: what the Flip 2 found on qa-863 (28 Dec 2026). */
@RunWith(RobolectricTestRunner::class)
class Flip867Test {
    private fun src(f: String) = File("src/main/java/com/shelf/launcher/$f").readText()
    @After fun letGo() { StepPace.key(false, 0) }

    @Test fun aHeldButtonIsHeldOnSlowFramesToo() { // D760, D761
        // Steps that come in bunches, 200 ms apart: the pace alone says "single presses".
        StepPace.mark(50_000); StepPace.mark(50_200); assertFalse(StepPace.held(50_200))
        StepPace.key(true, 0, 60_000); assertFalse("the first press", StepPace.held(60_000))
        StepPace.key(true, 1, 60_400); assertTrue(StepPace.held(60_400)); assertTrue("a slow frame later", StepPace.held(60_800))
        StepPace.key(false, 0, 60_850); assertFalse("let go", StepPace.held(60_850))
        StepPace.key(true, 7, 61_000); assertFalse("its letting go was missed", StepPace.held(62_000))
        assertTrue("StepPace.key(event.action" in src("MainActivity.kt"))
    }

    @Test fun thePickedGameIsNeverFarFromItsPlaceWhileHeld() {
        assertEquals(9.75f, heldNear(8.2f, 10f, true), 1e-4f); assertEquals(10.25f, heldNear(11f, 10f, true), 1e-4f)
        assertEquals(10.1f, heldNear(10.1f, 10f, true), 1e-4f); assertEquals("a single step glides all the way", 9f, heldNear(9f, 10f, false), 1e-4f)
        for (f in listOf("TileBig", "AnchoredStrip", "StyleRecordCrate")) assertTrue(f, "heldNear(" in src("ui/$f.kt"))
        for (f in listOf("StyleArctic", "StyleConsoleHomes")) assertTrue(f, "heldView(" in src("ui/$f.kt")) // (871: heldNear, one place more in view)
    }

    @Test fun aWholeCoverLosesNothing() { // D766
        for (art in listOf(1f, 1.38f, 0.72f, 0.58f, 1.78f)) {
            val s = CoverShape.size(1000, 1500, art, ArtFallback.WHOLE_CUT)
            val lost = SmartFill.cropLoss(art, s[0] / s[1].toFloat())
            assertTrue("$art in ${s[0]} x ${s[1]} loses $lost", lost <= 0.021f)
        }
    }

    @Test fun thePartsKnowVoltcapsOwnTextSize() { // D772
        for (f in listOf("HomePartsQuick", "LauncherScreen")) assertFalse(f, "LocalConfiguration.current.fontScale" in src("ui/$f.kt"))
    }

    @Test fun nothingBesideALongConsoleNameOnTheMemoryCard() { // D773: its words end at MEMCARD_NAME
        for (p in HomePartsQuick.list) for (font in listOf(1f, 1.3f)) PartSpots.place(HomeLayout.MEMCARD, listOf(p.first), 698f, 392f, font).values.forEach {
            assertTrue("${p.first} at ${it.room}", it.room.left >= 698f * PartSpots.MEMCARD_NAME) }
        for (p in HomePartsQuick.list) PartSpots.place(HomeLayout.MEMCARD, listOf(p.first), 640f, 480f).values.forEach { assertTrue(p.first, it.room.top >= 92f) }
    }

    @Test fun aClipStandsStillBehindAWindow() { // D768
        val part = src("ui/LauncherScreen.kt").substringAfter("HomeClipPart(focusedGame").substringBefore("HomeWidgets.LOGO)")
        for (w in listOf("GamePopup.game != null", "aDialogIsOpen", "launchingGame != null")) assertTrue(w, w in part)
    }

    @Test fun theConsoleBadgeKeepsOffACoversTitle() { // D775
        assertEquals(androidx.compose.ui.Alignment.BottomStart, badgeAutoAt(true)); assertEquals(androidx.compose.ui.Alignment.TopStart, badgeAutoAt(false))
        for (f in listOf("StyleHomes", "GridHome", "StyleRecordCrate")) assertTrue(f, "badgeAutoAt(" in src("ui/$f.kt"))
    }

    @Test fun theCountNeverStandsAcrossTheMiddleOfACover() { // the console badge at the foot, both 6 px apart at least
        val foot = androidx.compose.ui.Alignment.BottomStart; val end = androidx.compose.ui.Alignment.BottomEnd
        fun plan(w: Int, h: Int): Pair<androidx.compose.ui.unit.IntRect, androidx.compose.ui.unit.IntRect> {
            val tile = androidx.compose.ui.unit.IntSize(w, h)
            val con = BadgeBox(BadgeKind.CONSOLE, foot, 4, 4, 34, 14); val n = BadgeBox(BadgeKind.PROGRESS, end, 4, 4, 40, 18)
            val p = planBadges(tile, listOf(con, n), 6)
            fun at(b: BadgeBox) = badgeRect(b, tile, androidx.compose.ui.unit.LayoutDirection.Ltr).translate(p[b.kind]!!.dx, p[b.kind]!!.dy).also { assertTrue(p[b.kind]!!.shown) }
            return at(con) to at(n)
        }
        plan(100, 100).let { (_, n) -> assertEquals("beside the badge", 96, n.bottom) }
        plan(56, 56).let { (c, n) -> assertEquals("a small tile: the upper corner", 4, n.top); assertFalse(badgesTouch(c, n, 6)) }
        plan(80, 160).let { (c, n) -> assertTrue("a tall one: on top of it, in the lower part", n.top >= 96); assertFalse(badgesTouch(c, n, 6)) }
    }
}
