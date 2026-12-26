package com.shelf.launcher.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 838 (D692): reading a text with the D-pad shows every line of it, in a small box and on a sharp screen. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ReadStep838RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    /** Opens a box [h] dp high with 24 lines of 20 dp; the lines seen whole after each press, and the presses to the end. */
    private fun read(h: Int): Pair<Set<Int>, Int> {
        val focus = FocusRequester(); lateinit var scroll: androidx.compose.foundation.ScrollState; var px = 0f
        compose.setContent {
            px = androidx.compose.ui.platform.LocalDensity.current.density
            scroll = rememberScrollState()
            Column(Modifier.fillMaxWidth().height(h.dp).storyStop(focus, scroll).focusable().verticalScroll(scroll)) { repeat(24) { Text("Line $it", Modifier.height(20.dp)) } }
        }
        compose.runOnIdle { focus.requestFocus() }
        val seen = HashSet<Int>(); var presses = 0
        fun look() { for (i in 0 until 24) if (i * 20 * px >= scroll.value - 1f && (i + 1) * 20 * px <= scroll.value + scroll.viewportSize + 1f) seen += i }
        compose.waitForIdle(); look()
        while (scroll.value < scroll.maxValue && presses < 60) { compose.onNode(isRoot()).performKeyInput { pressKey(Key.DirectionDown) }; compose.waitForIdle(); look(); presses++ }
        return seen to presses
    }

    @Test @Config(sdk = [34], qualifiers = "w640dp-h480dp-land-hdpi") fun aSmallBoxSkipsNothing() { assertEquals((0 until 24).toSet(), read(64).first) }

    @Test @Config(sdk = [34], qualifiers = "w853dp-h480dp-land-xxhdpi") fun aSharpScreenIsReadInAFewPresses() {
        val (seen, presses) = read(200)
        assertEquals((0 until 24).toSet(), seen); assertTrue("$presses presses", presses in 2..3)
    }
}
