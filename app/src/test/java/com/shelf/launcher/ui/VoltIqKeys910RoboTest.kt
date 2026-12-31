package com.shelf.launcher.ui

import android.view.KeyEvent
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlaySuggest
import com.shelf.launcher.data.SourceType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 910: "What should I play?" with the controller: the first game is lit, L1 / R1 what you feel like, X how long, Y something else. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-hdpi")
class VoltIqKeys910RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val asked = ArrayList<PlaySuggest.Ask>()
    private val skipped = ArrayList<Set<String>>()
    private var picked: Game? = null

    @After fun back() { Features.iqMode.value = PlaySuggest.Mode.ANY; Features.iqMinutes.value = 0 }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
    }
    private fun press(code: Int, wait: Int = 30) {
        val w = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!
        compose.runOnUiThread { w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }
        frames(wait)
    }
    private fun lit(t: String) = compose.onAllNodes(isFocused()).fetchSemanticsNodes().any { n -> n.config.any { "$it".contains(t) } } ||
        compose.onAllNodesWithText(t, substring = true).fetchSemanticsNodes().any { it.config.any { e -> e.key.name == "Focused" && e.value == true } }

    @Test fun theButtonsDoWhatTheySay() {
        back(); KeyInput.lastWasKey = true
        compose.mainClock.autoAdvance = false
        val games = (1..9).map { Game(name = "Game $it", platform = "SNES", hue = 0, sourceType = SourceType.ROM, romPath = "/roms/$it.sfc") }
        val iq = VoltIq({ a, skip -> asked += a; skipped += skip; games.filter { it.stableKey !in skip }.take(3).map { PlaySuggest.Pick(it, "Because of ${it.name}") } }, battery = 60)
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) { WhatToPlayDialog({ emptyList() }, { picked = it }, {}, iq = iq) }
        }
        frames(40)
        assertTrue("the first game is lit", lit("Game 1"))
        press(KeyEvent.KEYCODE_BUTTON_R1); assertEquals(PlaySuggest.Mode.values()[1], Features.iqMode.value); assertEquals(Features.iqMode.value, asked.last().mode)
        press(KeyEvent.KEYCODE_BUTTON_L1); assertEquals(PlaySuggest.Mode.ANY, Features.iqMode.value)
        press(KeyEvent.KEYCODE_BUTTON_X); assertEquals(15, asked.last().minutes)
        press(KeyEvent.KEYCODE_BUTTON_Y)
        assertEquals("three others", games.take(3).map { it.stableKey }.toSet(), skipped.last())
        assertTrue(compose.onAllNodesWithText("Game 4", substring = true).fetchSemanticsNodes().isNotEmpty())
        press(KeyEvent.KEYCODE_DPAD_CENTER); assertEquals("A still picks the lit game", "Game 4", picked?.name)
    }

    /** 917 (D960): in a kind without games the light went to "Anything" while another kind was chosen. */
    @Test fun theLightStaysOnYourKind() {
        back(); KeyInput.lastWasKey = true
        compose.mainClock.autoAdvance = false
        val g = Game(name = "Game 1", platform = "SNES", hue = 0, sourceType = SourceType.ROM, romPath = "/roms/1.sfc")
        val full = PlaySuggest.Mode.values()[3]
        val iq = VoltIq({ a, _ -> if (a.mode == PlaySuggest.Mode.ANY || a.mode == full) listOf(PlaySuggest.Pick(g, "Because")) else emptyList() }, battery = 60)
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) { WhatToPlayDialog({ emptyList() }, {}, {}, iq = iq) }
        }
        frames(40); assertTrue(lit("Game 1"))
        for (i in 1..2) { press(KeyEvent.KEYCODE_BUTTON_R1); assertTrue("${PlaySuggest.Mode.values()[i].label} is lit", lit(PlaySuggest.Mode.values()[i].label)) }
        press(KeyEvent.KEYCODE_BUTTON_R1); assertTrue("a game again: it is lit", lit("Game 1"))
    }
}
