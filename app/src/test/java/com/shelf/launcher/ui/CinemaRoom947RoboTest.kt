package com.shelf.launcher.ui

import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Dp
import com.shelf.launcher.data.Features
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** 947 (D1030): Cinema's count and year stay above its row of posters, also on a low screen under the status bar. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(sdk = [36])
class CinemaRoom947RoboTest(private val w: Int, private val h: Int, private val bar: Int) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}x{1} bar {2}")
        fun sizes() = listOf(arrayOf<Any>(698, 393, 40), arrayOf<Any>(698, 393, 0), arrayOf<Any>(853, 480, 40), arrayOf<Any>(640, 480, 40), arrayOf<Any>(1280, 720, 40))
    }
    private val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun `the facts stand above the posters`() {
        RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-mdpi")
        val tiles = listOf("PS1" to "PlayStation", "SNES" to "Super Nintendo Entertainment System", "PSP" to "PlayStation Portable").mapIndexed { i, (k, n) ->
            CategoryTile("p:$k", n, "${i + 1} games", emptyList(), i * 45, count = i + 1, platform = k) }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            PlatformBrowser(tiles, 1, remember { PlatformBrowserState() }, Features.PlatformView.CINEMA, {}, {}, {}, {}, { _, _ -> }, topInset = Dp(bar.toFloat())) } }
        repeat(20) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame() }
        val facts = compose.onNodeWithText("2\u00A0games", substring = true, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val head = compose.onNodeWithText("CATEGORY", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        // (the lit poster: 128 dp grown by 8 % from its foot, 40 dp off the floor; the header's keys end 56 dp under the bar)
        val row = h - 40f - 128f * 1.08f
        assertTrue("facts end at ${facts.bottom}, the posters start at $row", facts.bottom <= row && facts.height > 8f)
        assertTrue("the card starts at ${head.top}, under the header", head.top >= bar + 52f)
    }
}
