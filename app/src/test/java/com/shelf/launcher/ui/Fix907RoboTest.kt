package com.shelf.launcher.ui

import android.view.KeyEvent
import com.shelf.launcher.data.Features
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** 907: the Thor's findings of 31 Dec 2026 (qa-904), D946-D951. The parts with a page of their own: WinAch899Large, FirstStart903. */
@RunWith(RobolectricTestRunner::class)
class Fix907RoboTest {
    private fun src(f: String) = File("src/main/java/com/shelf/launcher/$f").readText()

    /** D947: the wall of cubes leaves the list its room. */
    @Test fun theWallOfCubesLeavesRoom() {
        fun high(c: Float, total: Int, w: Float) = ((total + ((w + 3) / (c + 3)).toInt() - 1) / ((w + 3) / (c + 3)).toInt()) * (c + 3) - 3
        assertEquals("room enough: as before", 12f, cubeSize(16, 300f, 200f, 12f)); assertEquals(9f, cubeSize(120, 300f, 200f, 9f))
        val c = cubeSize(120, 300f, 45f, 9f); assertTrue("smaller: $c", c in 6f..8f); assertTrue(high(c, 120, 300f) <= 45f)
        assertEquals("no room: no wall", 0f, cubeSize(120, 300f, 20f, 9f)); assertEquals(0f, cubeSize(120, 300f, -5f, 9f))
    }

    /** D948: the first gamepad button after a touch gives the window its light back. */
    @Test fun aGamepadButtonAfterATouch() {
        for (k in listOf(KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_X)) assertTrue(wakesFocus(KeyEvent.ACTION_DOWN, k, 0, true))
        assertFalse("already lit", wakesFocus(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BUTTON_R1, 0, false))
        assertFalse(wakesFocus(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BUTTON_R1, 0, true)); assertFalse("held", wakesFocus(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BUTTON_R1, 1, true))
        assertFalse("B goes back as it is", wakesFocus(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BUTTON_B, 0, true)); assertFalse("volume", wakesFocus(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_UP, 0, true))
    }

    /** D946: the second screen's saver fades in with the first one's, over the page. */
    @Test fun theSecondScreensSaverFadesIn() {
        val s = src("ui/LauncherScreen.kt"); val part = s.substringAfter("fun SecondScreenContent() {").substringBefore("\n    }\n")
        assertTrue(part, "AnimatedVisibility(saver, enter = fadeIn(tween(1200)), exit = fadeOut(tween(250))) { SecondSaver() }" in part)
        assertTrue("the last run's slides go", "SaverSync.slides = emptyList(); SaverSync.index.value = 0" in src("ui/ScreenSaver.kt"))
    }

    /** D950: one light at a time; D949: the pill is not over the close cross; the QA hook asks the switch. */
    @Test fun oneLightAndNoPillOverTheCross() {
        assertFalse("selected = index == selectedIndex" in src("ui/CategoryScreen.kt"))
        assertTrue("if (!sheetOpen) Row(" in src("ui/CompanionHub.kt")); assertTrue("onSheet = { sheetOpen = it }" in src("ui/CompanionHub.kt"))
        assertTrue("Features.secondStaysWithApps.value" in src("ui/TestHooks.kt")); assertTrue(Features.secondStaysWithApps.value)
    }
}
