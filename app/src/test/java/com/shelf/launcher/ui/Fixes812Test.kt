package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 812: the shared rules behind the 810 hardware findings (pure) and where each is used (source pins). */
class Fixes812Test {
    private fun src(name: String): String {
        val roots = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui")
        return roots.map { File(it, name) }.first { it.exists() }.readText()
    }

    @Test fun stripSnapsLongWaysAndGlidesNearOnes() { // D488 / D489
        assertTrue(StripScroll.glides(cur = 100, target = 200, viewW = 400))
        assertFalse(StripScroll.glides(cur = 0, target = 5400, viewW = 400)) // the Library wrap
        assertFalse(StripScroll.glides(cur = 0, target = 10, viewW = 0)) // not measured yet: snap
        assertTrue(src("WholeChipRow.kt").contains("!StripScroll.glides(scroll.value, target, viewW.intValue)) scroll.scrollTo(target)"))
    }

    @Test fun livePivotNeverPushesTheSelectedTabOut() { // D489
        assertEquals(300, LivePivot.livePrevRoom(prevW = 300, selW = 200, width = 1000))
        // (828, D567) 'Nintendo Entertainment System' 979 px before 'PlayStation' 300 px on a 1240 px strip: no room for it, the selected word starts the line
        assertEquals(0, LivePivot.livePrevRoom(prevW = 979, selW = 300, width = 1240))
        assertEquals(0, LivePivot.livePrevRoom(prevW = 500, selW = 1300, width = 1240))
        // the strip at rest, the 810 hardware case (failed on 810: 'PlayStation' at x 1091 of 1240 - 89 px of 300 shown)
        val ws = intArrayOf(400, 979, 300, 520, 260)
        val r = LivePivot.rest(ws, first = 0, v = 2, ds = listOf(-1, 0, 1, 2), width = 1240, hintRoom = 0)
        assertTrue("selected at ${r.xs[2]}", r.xs[2] >= -0.5f && r.xs[2] + ws[2] <= 1240.5f)
        // a short previous word stands whole at the left as before
        val ws2 = intArrayOf(200, 180, 300, 260)
        val r2 = LivePivot.rest(ws2, first = 0, v = 2, ds = listOf(-1, 0, 1), width = 1240, hintRoom = 0)
        assertEquals(0f, r2.xs[1], 0.5f)
        assertTrue(src("StyleLiveTiles.kt").contains("livePrevRoom(ws[vi - 1], selW, width)"))
    }

    @Test fun pocketQuestSelectedTabTightensInsteadOfSliding() { // D466
        assertTrue(pqSelectedTight(nameW = 120.dp, textMax = 100.dp))
        assertFalse(pqSelectedTight(nameW = 80.dp, textMax = 100.dp))
    }

    @Test fun oneCategoryLabelPerLayout() { // D477 / D459
        assertFalse(categoryPartDrawn(isCategoryPart = true, layoutNamesCategory = true))
        assertTrue(categoryPartDrawn(isCategoryPart = true, layoutNamesCategory = false))
        assertTrue(categoryPartDrawn(isCategoryPart = false, layoutNamesCategory = true))
        val ls = src("LauncherScreen.kt")
        assertTrue(ls.contains(".filter { categoryPartDrawn(it == HomeWidgets.CATEGORY, nativeOnThisLayout) }"))
        assertTrue(ls.contains("com.shelf.launcher.data.HomeLayout.RESUME -> true"))
        assertTrue(ls.contains("com.shelf.launcher.data.HomeLayout.COVERDETAILS -> true"))
        assertTrue(coverNamesCategory(titleOn = true, partHidden = false))
        assertFalse(coverNamesCategory(titleOn = false, partHidden = false))
        assertFalse(coverNamesCategory(titleOn = true, partHidden = true))
        val cover = src("StyleCoverDetails.kt").substringAfter("private fun CoverDetailsHead(").substringBefore("\n}\n")
        // the category line is placed BEFORE the title (its room reserved), outside the case flight
        assertTrue(cover.indexOf("CategoryNamePart(") in 0 until cover.indexOf("CoverWithFlight("))
        assertTrue(cover.contains("CategoryTitle.Native()"))
    }

    @Test fun largerTextStepsUnderTheFloorButStaysLargerThanX10() { // Resume / Pocket 'Achievements', short labels
        assertEquals(9f, largeTextFloor(9f, 1f), 0f)
        val f13 = largeTextFloor(9f, 1.3f)
        assertTrue(f13 < 9f && f13 * 1.3f >= 9f * 1.15f - 0.01f)
        assertTrue(largeTextFloor(9f, 3f) >= 9f * 0.72f - 0.001f)
        assertTrue(shortLabelCondenses("Achievements"))
        assertTrue(shortLabelCondenses("START"))
        assertFalse(shortLabelCondenses("Shadow Of The Colossus"))
        assertFalse(shortLabelCondenses("a b c"))
        assertTrue(SHORT_LABEL_CONDENSE >= 0.85f)
        val fit = src("FitText.kt")
        assertTrue(fit.contains("val floor = largeTextFloor(bottom, fontScale)"))
        assertTrue(src("StyleConsoleHomes.kt").contains("largeTextFloor(9f, dens.fontScale)"))
    }

    @Test fun stillTextCondensesForItsLinesNotOnlyItsLongestWord() { // D445 RP Classic Bar Zelda
        assertEquals(1f, stillLinesK(1f, 0.62f) { true }!!, 0f)
        assertEquals(0.8f, stillLinesK(1f, 0.62f) { it <= 0.81f }!!, 0.02f)
        assertNull(stillLinesK(1f, 0.62f) { false })
        assertTrue(NAME_PLATE_LINES >= 5)
        assertTrue(NAME_PLATE_TINY_LH < 1.167f)
        assertTrue(NAME_PLATE_TINY_CONDENSE in 0.6f..0.66f) // never under 0.6: the letters stay readable
        assertTrue(src("FitText.kt").contains("val k = stillLinesK(k0, stillMin, ::whole) ?: return@remember 0 to false"))
    }

    @Test fun pocketLinesStepDownBeforeSliding() { // D464 / D465 / D481
        assertEquals(5.2f, pocketLineMin(6.5f), 0.001f)
        val pc = src("PocketClassic.kt")
        assertTrue(pc.contains("val floor = if (single) pocketLineMin(size) else size * 0.55f"))
        assertFalse("one line kept its size whatever its width", pc.contains("val fitSize = if (maxLines <= 1) size else"))
    }

    @Test fun dashboardNowPlayingAlwaysNamesTheGame() { // D484
        assertEquals(13f, dashHeroNameSize(small = true, tiny = true), 0f)
        assertEquals(16f, dashHeroNameSize(small = true, tiny = false), 0f)
        assertEquals(22f, dashHeroNameSize(small = false, tiny = false), 0f)
        assertFalse(src("StyleDashboard.kt").contains("if (!tiny) FullText("))
    }

    @Test fun cameraHeaderUsesItsShortForm() { // D487
        assertTrue(src("StylePocketCamera.kt").contains("FullTextOrShort(\"POCKET CAMERA\", \"CAMERA\""))
    }

    @Test fun heroSideListNeverSlides() { // D469
        assertTrue(src("HeroCarousel.kt").contains("gameDisplayName(g.name), scrolling = false, lines = nameLines, wholeWords = true,"))
    }

    @Test fun batteryPercentOutlastsThePointsAtEveryLevel() { // D456 (compact and the whole-bar reveal)
        for (w in listOf(400, 560, 640, 1240)) for (volt in listOf(false, true)) for (level in 0 until STATUS_LEVELS) {
            if (statusPointsShown(w, level)) assertTrue("w $w volt $volt level $level: points without the %",
                statusPercentShown(true, level, w < 520, volt))
        }
        assertTrue(statusPercentShown(true, 1, narrow = false, voltGauge = true)) // 810 dropped it here
        assertFalse(statusPercentShown(false, 0, narrow = false, voltGauge = false)) // the user's switch
        val hc = src("HomeChrome.kt")
        assertTrue(hc.contains("statusPercentShown(bar.showPercent, level, widthDp < 520, voltGauge)"))
        assertTrue(hc.contains("statusPointsShown(widthDp, level)"))
    }

    @Test fun alignmentPreviewShowsWhatClassicDrew() { // D452
        val drewNoLine = TextAlignPrefs.ClassicDrawn(nameLine = false, align = HAlign.END)
        // 810: the settings said a line at the right; the row drew none - the preview follows the row
        assertEquals(false to HAlign.START, TextAlignPrefs.classicPreview(drewNoLine, computedLine = true, computedAlign = HAlign.END))
        assertEquals(true to HAlign.END, TextAlignPrefs.classicPreview(TextAlignPrefs.ClassicDrawn(true, HAlign.END), false, HAlign.START))
        assertEquals(true to HAlign.CENTER, TextAlignPrefs.classicPreview(null, computedLine = true, computedAlign = HAlign.CENTER))
        assertTrue(src("GameDock.kt").contains("TextAlignPrefs.classicDrawn = TextAlignPrefs.ClassicDrawn(nameOnLine, alignNow)"))
        assertTrue(src("SettingsDialog.kt").contains("TextAlignPrefs.classicPreview(TextAlignPrefs.classicDrawn, classicLine,"))
    }

    @Test fun chipLinesKeepLeftRightOnTheLine() { // D455
        val o = { x: Float, y: Float -> androidx.compose.ui.geometry.Offset(x, y) }
        val chips = listOf("Follow" to o(0f, 0f), "Always" to o(120f, 0f), "Minimal" to o(0f, 40f), "Hidden" to o(90f, 40f))
        assertEquals(null, chipLineNext(chips, o(90f, 40f), 1)) // RIGHT at the second line's end stays (810: up to 'Always')
        assertEquals("Minimal", chipLineNext(chips, o(90f, 40f), -1))
        assertEquals("Always", chipLineNext(chips, o(0f, 0f), 1))
        val dc = src("DialogChrome.kt")
        assertTrue(dc.contains("}.focusGroup(),")) // the exit rule is the group's own (before focusGroup)
        assertTrue(dc.contains(".chipLineNav()"))
    }

    @Test fun searchJumpAsksUntilTheFocusIsInside() { // D485
        assertTrue(JUMP_FOCUS_TRIES >= 3)
        assertTrue(src("SettingsJump.kt").contains("if (!inside.value) runCatching { focusReq.requestFocus() }"))
    }

    @Test fun memoryCardPointsTakeTheHeadersInk() { // D473
        assertTrue(src("StatusLooks.kt").contains("clockWeight = FontWeight.SemiBold, pointsInInk = true)"))
        assertTrue(src("HomeChrome.kt").contains("val pointsInk = if (look.pointsInInk) ink else statusReadable(barAccent, ground, 4.5f)"))
    }
}
