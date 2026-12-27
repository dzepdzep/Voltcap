package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 812 (D455 / D486 - KONKR on 810, INJECTED D-pad): Settings › Home › Extras - RIGHT on a chip row's last chip left the card for the
 * other column; DOWN on 'Hidden' (the last chip of the left column's Status bar card) jumped up to the search box. The same shared
 * pieces as that page (SettingsGrid's two columns, ShelfCard, ChipFlow / Chip, SwitchRow, the pane's dpadScroll) and the keys sent
 * through the window as a controller's arrive.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class SettingsFocus812RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private var modes: androidx.compose.ui.input.InputModeManager? = null
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun key(code: Int) {
        val v = host!!
        v.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); frames(1)
        v.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(6)
    }
    private fun label(n: SemanticsNode): String {
        val c = n.config
        val t = c.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""
        val d = c.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ") ?: ""
        val own = (t + " " + d).trim()
        return if (own.isNotEmpty()) own else n.children.joinToString(" ") { label(it) }.trim() // (a chip's words are its child's)
    }
    private fun focused(): String = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString { label(it) }
    private fun focusChip(text: String) {
        val target = compose.onAllNodes(androidx.compose.ui.test.isFocusable() and androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText(text)), useUnmergedTree = true)
        val nodes = target.fetchSemanticsNodes()
        // the innermost focusable holding the words (the chip, not the card round it)
        val i = nodes.indices.minByOrNull { nodes[it].boundsInRoot.width * nodes[it].boundsInRoot.height } ?: error("no '$text'")
        target[i].requestFocus(); frames(4)
    }

    private var spacerH = 0
    /** 854: side by side only from 700 dp on; these tests are about the two columns, so they ask for them at the pane's 640. */
    private var twoFrom = 460f

    private fun page() {
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current
            modes = androidx.compose.ui.platform.LocalInputModeManager.current
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                val scroll = rememberScrollState()
                Column(Modifier.fillMaxSize().verticalScroll(scroll).dpadScroll(scroll)) {
                    Box(Modifier.fillMaxWidth().height(40.dp).shelfClickable(uiRounded(8.dp)) { }) { Text("Search settings") }
                    // (the page as on the KONKR: the Status bar card ends near the bottom of the pane, the next card below the fold)
                    Box(Modifier.fillMaxWidth().height(spacerH.dp))
                    SettingsGrid(twoFrom) {
                        item { m -> SwitchRow(Icons.Filled.Palette, "Buttons on the wide capsule", "Play, favourite.", true, {}, m) }
                        item { m -> SwitchRow(Icons.Filled.Palette, "Played ago on the wide capsule", "When you last played.", true, {}, m) }
                        item { m ->
                            Box(m) { ShelfCard {
                                Text("Status bar")
                                ChipFlow { listOf("Follow layout", "Always", "Minimal", "Hidden").forEach { Chip(it, accent = it == "Always") { } } }
                                MutedNote("The full bar on every layout that doesn't draw its own: clock, battery, Wi-Fi, search and your profile.")
                            } }
                        }
                        item { m -> SwitchRow(Icons.Filled.Palette, "Status bar matches the layout", "Each layout's own style for the clock and icons, a capsule, a toolbar, an LCD, paper.", true, {}, m) }
                        item { m ->
                            Box(m) { ShelfCard {
                                Text("Placement")
                                ChipFlow { Chip("Layout's design (Floating)", accent = true) { } }
                            } }
                        }
                        item { m -> SwitchRow(Icons.Filled.Palette, "Date next to the clock", "The day beside the time.", false, {}, m) }
                    }
                    Box(Modifier.size(10.dp, 400.dp))
                }
            }
        }
    }

    @Test fun downFromALastChipFindsTheCardBelowTheFold() { // D486
        spacerH = 190
        compose.mainClock.autoAdvance = false
        page()
        frames(20)
        compose.runOnUiThread { modes!!.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }; frames(2)
        focusChip("Hidden")
        assertEquals("Hidden", focused())
        val below = compose.onAllNodes(androidx.compose.ui.test.isFocusable() and androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText("Layout's design (Floating)")), useUnmergedTree = true)
            .fetchSemanticsNodes().minByOrNull { it.boundsInRoot.width * it.boundsInRoot.height }!!.boundsInRoot
        // (clipped by the pane's scroll: an empty visible rect = below the fold)
        assertTrue("the next card should be below the 400 dp pane here: $below", below.height <= 0f || below.top >= 380f)
        key(KeyEvent.KEYCODE_DPAD_DOWN); frames(30)
        val f = focused()
        assertTrue("DOWN from 'Hidden' went to '$f' (810 hardware: up to the search box)", "Search" !in f && f.isNotBlank())
    }

    /** 854: one card under the other on a handheld: DOWN goes to the very next card. */
    @Test fun oneColumnGoesDownCardByCard() {
        twoFrom = 700f
        compose.mainClock.autoAdvance = false
        page()
        frames(20)
        compose.runOnUiThread { modes!!.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }; frames(2)
        focusChip("Hidden")
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        assertTrue("DOWN from 'Hidden' went to '${focused()}'", "Status bar matches the layout" in focused())
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        assertTrue("then to '${focused()}'", "Layout's design" in focused())
    }

    @Test fun chipRowsKeepTheDpadInTheirCard() {
        compose.mainClock.autoAdvance = false
        page()
        frames(20)
        // a controller's keys: keyboard input mode (chips are focusable there, as on the handheld)
        compose.runOnUiThread { modes!!.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }; frames(2)
        focusChip("Hidden")
        assertEquals("Hidden", focused())
        // D486: DOWN from the left column's last chip goes on down the page - never up to the search box
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        val down = focused()
        assertTrue("DOWN from 'Hidden' went to '$down'", "Search" !in down && down.isNotBlank() && down != "Hidden")
        assertTrue("DOWN from 'Hidden' went to '$down' (expected the next card below)", "Layout's design" in down)
        // D455: RIGHT on a row's last chip stays on it (the card's own row); LEFT / UP still move
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertTrue("RIGHT on the row's last chip went to '${focused()}'", "Layout's design" in focused())
        focusChip("Hidden")
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertEquals("RIGHT on 'Hidden' (its row's last chip)", "Hidden", focused())
        // a wrapped row: RIGHT / LEFT along the chip's own line, whatever the wrap (worked out from where the chips are)
        val chips = listOf("Follow layout", "Always", "Minimal", "Hidden")
        val tops = chips.associateWith { t -> compose.onAllNodes(androidx.compose.ui.test.hasText(t), useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot.top }
        val hiddenLine = chips.filter { kotlin.math.abs(tops.getValue(it) - tops.getValue("Hidden")) < 4f }
        assertTrue("the four chips wrap (the case on hardware): $tops", tops.values.distinct().size > 1)
        if (hiddenLine.size >= 2) {
            key(KeyEvent.KEYCODE_DPAD_LEFT)
            assertEquals("LEFT along Hidden's line", hiddenLine[hiddenLine.size - 2], focused())
            key(KeyEvent.KEYCODE_DPAD_RIGHT)
            assertEquals("RIGHT back along the line", "Hidden", focused())
        }
        val firstLine = chips.filter { kotlin.math.abs(tops.getValue(it) - tops.getValue("Follow layout")) < 4f }
        focusChip(firstLine.last())
        key(KeyEvent.KEYCODE_DPAD_RIGHT)
        assertEquals("RIGHT at the first line's end stays (810: went to the other column)", firstLine.last(), focused())
    }
}
