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

    /** 918 (D964, Thor): the last kind lit, but half under the fade - the light arriving on it stopped the strip on its way. */
    @Test @Config(sdk = [34], qualifiers = "w720dp-h405dp-land-xhdpi") fun theKindYouAreOnIsWhole720() = theKindYouAreOnIsWhole(60)
    @Test @Config(sdk = [34], qualifiers = "w768dp-h432dp-land-400dpi") fun theKindYouAreOnIsWhole768() = theKindYouAreOnIsWhole(60)
    @Test @Config(sdk = [34], qualifiers = "w823dp-h463dp-land-373dpi") fun theKindYouAreOnIsWhole823() = theKindYouAreOnIsWhole(60)
    @Test @Config(sdk = [34], qualifiers = "w853dp-h480dp-land-360dpi") fun theKindYouAreOnIsWhole853() = theKindYouAreOnIsWhole(60)
    @Test @Config(sdk = [34], qualifiers = "w768dp-h432dp-land-400dpi") fun theKindYouAreOnIsWholeFast() = theKindYouAreOnIsWhole(8)

    private fun theKindYouAreOnIsWhole(wait: Int) {
        back(); KeyInput.lastWasKey = true
        compose.mainClock.autoAdvance = false
        val modes = PlaySuggest.Mode.values()
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) { WhatToPlayDialog({ emptyList() }, {}, {}, iq = VoltIq({ _, _ -> emptyList() }, battery = 60)) }
        }
        frames(40)
        fun at(t: String) = compose.onAllNodesWithText(t, useUnmergedTree = true).fetchSemanticsNodes().first().let { it.positionInRoot.x to it.positionInRoot.x + it.size.width }
        val strip = androidx.compose.ui.test.SemanticsMatcher("the strip") { it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange) }
        fun whole(m: PlaySuggest.Mode) {
            val (l, r) = at(m.label); val s = compose.onAllNodes(strip, useUnmergedTree = true).fetchSemanticsNodes().first()
            val at = s.config[androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange]
            assertTrue("the strip is longer than its place here", at.maxValue() > 0f)
            // (where more of the strip follows, its end fades: a kind has to stand clear of that)
            val clear = 40 * androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density
            val from = s.positionInRoot.x; val to = from + s.size.width
            assertTrue("${m.label} is $l..$r between $from and $to", (at.value() <= 1f || l >= from + clear) && (at.value() >= at.maxValue() - 3f || r <= to - clear))
        }
        for (i in 1 until modes.size) { press(KeyEvent.KEYCODE_BUTTON_R1, wait); if (wait > 30) whole(modes[i]) }
        frames(60); whole(modes.last())
        for (i in modes.size - 2 downTo 0) { press(KeyEvent.KEYCODE_BUTTON_L1, wait); if (wait > 30) whole(modes[i]) }
        frames(60); whole(modes.first())
    }

    /** 919: opened on the kind you used last, that kind stands in view at once. */
    @Test @Config(sdk = [34], qualifiers = "w640dp-h427dp-land-hdpi") fun theLastKindIsInViewWhenItOpens() = inViewAtOnce(0, true)
    /** 924 (D966, Thor): the same with the games found a moment later, as on a handheld, opened by touch and by the pad. */
    @Test @Config(sdk = [34], qualifiers = "w768dp-h432dp-land-400dpi") fun theLastKindIsInViewOnTheThor() = inViewAtOnce(300, true)
    @Test @Config(sdk = [34], qualifiers = "w768dp-h432dp-land-400dpi") fun theLastKindIsInViewOnTheThorByTouch() = inViewAtOnce(300, false)
    @Test @Config(sdk = [34], qualifiers = "w768dp-h432dp-land-400dpi") fun theLastKindIsInViewOnTheThorQuick() = inViewAtOnce(40, false)

    private fun inViewAtOnce(wait: Long, pad: Boolean) {
        back(); KeyInput.lastWasKey = pad
        compose.mainClock.autoAdvance = false
        for (m in PlaySuggest.Mode.values().reversed()) {
            com.shelf.launcher.data.Features.iqMode.value = m
            if (m == PlaySuggest.Mode.values().last()) compose.setContent {
                androidx.compose.runtime.key(generation.value) { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) { WhatToPlayDialog({ emptyList() }, {}, {}, iq = VoltIq({ _, _ -> if (wait > 0) kotlinx.coroutines.delay(wait); picksFor }, battery = 60)) } }
            } else compose.runOnUiThread { generation.value++ }
            frames(60)
            val s = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("the strip") { it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange) }, useUnmergedTree = true).fetchSemanticsNodes().first()
            val at = s.config[androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange]
            val n = compose.onAllNodesWithText(m.label, useUnmergedTree = true).fetchSemanticsNodes().first()
            val l = n.positionInRoot.x; val r = l + n.size.width
            println("OPEN ${m.label} $l..$r in ${s.positionInRoot.x}+${s.size.width} scroll ${at.value()} / ${at.maxValue()}")
            assertTrue("${m.label} is $l..$r", l >= s.positionInRoot.x && r <= s.positionInRoot.x + s.size.width)
        }
    }
    private val generation = androidx.compose.runtime.mutableStateOf(0)
    private val picksFor = (1..3).map { PlaySuggest.Pick(com.shelf.launcher.data.Game("Sample Game $it", "PS2", it, com.shelf.launcher.data.SourceType.ROM, romPath = "/r/$it.iso"), "Last played 4 days ago", emptyList(), emptyList(), null) }
}
