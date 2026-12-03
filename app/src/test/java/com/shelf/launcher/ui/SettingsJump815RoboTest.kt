package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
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
 * 815 (D486 - KONKR: a connected controller's chip in the Extras page's status-bar preview stood between 'Hidden' and the next card;
 * DOWN picked it, could not land, and the window wrapped the focus to the top. The cloud had no controller, so it never showed.)
 * 815 (D485 - KONKR on 812, INJECTED keys: Settings search 'Alignment' -> Home > Name & logo scrolled to the heading, but the D-pad
 * stayed on the sub-page's back arrow, off screen). A sub-page as there: its back row takes the focus on opening, the heading
 * 'Alignment' far below, its choices under it. The search jump must leave the focus on screen at the result.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class SettingsJump815RoboTest {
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
        val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""
        return t.ifBlank { n.children.joinToString(" ") { label(it) }.trim() }
    }
    private fun focused(): String = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString { label(it) }

    @Test fun aHeadingHitTakesTheFocusOnScreenThenDownReachesItsChoices() {
        SettingsJump.pending = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current
            modes = androidx.compose.ui.platform.LocalInputModeManager.current
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                val scroll = rememberScrollState()
                val back = remember { FocusRequester() }
                LaunchedEffect(Unit) { kotlinx.coroutines.delay(30); runCatching { back.requestFocus() } }
                Column(Modifier.fillMaxSize().verticalScroll(scroll).dpadScroll(scroll)) {
                    Box(Modifier.fillMaxWidth().height(40.dp).focusRequester(back).shelfClickable(uiRounded(8.dp)) { }) { Text("‹ Name & logo") }
                    Box(Modifier.fillMaxWidth().height(700.dp))
                    SectionLabel("Alignment")
                    ChipFlow { listOf("As designed", "Left", "Right").forEach { Chip(it, accent = it == "As designed") { } } }
                    Box(Modifier.fillMaxWidth().height(400.dp))
                }
            }
        }
        frames(10)
        compose.runOnUiThread { modes!!.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }; frames(2)
        assertTrue("start: ${focused()}", "Name & logo" in focused())
        SettingsJump.pending = "Alignment"
        frames(120) // ~2 s: the settle, the focus tries, the second scroll
        val f = focused()
        assertTrue("after the jump the focus is on '$f' (812 hardware: the back arrow, off screen)", f == "Alignment")
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        val d = focused()
        assertTrue("DOWN from the heading went to '$d'", d == "As designed")
        // The heading is no stop any more: UP from the choices does not land on it again.
        key(KeyEvent.KEYCODE_DPAD_UP)
        assertTrue("UP went back to the heading: '${focused()}'", focused() != "Alignment")
        SettingsJump.pending = null
    }

    @Test fun downPassesOverAPreviewsControllerChip_D486() {
        val pad = com.shelf.launcher.device.accessories.Accessory("pad1", "Microsoft X-box 360 pad",
            com.shelf.launcher.device.accessories.AccessoryKind.CONTROLLER, com.shelf.launcher.device.accessories.AccessoryTransport.USB, null)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current
            modes = androidx.compose.ui.platform.LocalInputModeManager.current
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                val scroll = rememberScrollState()
                Column(Modifier.fillMaxSize().verticalScroll(scroll).dpadScroll(scroll)) {
                    Box(Modifier.fillMaxWidth().height(40.dp).shelfClickable(uiRounded(8.dp)) { }) { Text("Buttons on the wide capsule") }
                    ChipFlow { listOf("Minimal", "Hidden").forEach { Chip(it, accent = it == "Minimal") { } } }
                    // the live preview, with the handheld's real controller in its bar
                    androidx.compose.runtime.CompositionLocalProvider(LocalStatusPreview provides true) {
                        Box(Modifier.fillMaxWidth().height(96.dp)) { AccessoryChips(listOf(pad), 3) { } }
                    }
                    ChipFlow { Chip("Bring in a notification") { } }
                    Box(Modifier.fillMaxWidth().height(400.dp))
                }
            }
        }
        frames(10)
        compose.runOnUiThread { modes!!.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }; frames(2)
        val hidden = compose.onAllNodes(androidx.compose.ui.test.isFocusable() and androidx.compose.ui.test.hasAnyDescendant(androidx.compose.ui.test.hasText("Hidden")), useUnmergedTree = true)
        val nodes = hidden.fetchSemanticsNodes()
        hidden[nodes.indices.minByOrNull { nodes[it].boundsInRoot.width * nodes[it].boundsInRoot.height }!!].requestFocus()
        frames(4)
        assertTrue(focused() == "Hidden")
        key(KeyEvent.KEYCODE_DPAD_DOWN)
        val d = focused()
        assertTrue("DOWN from 'Hidden' went to '$d' (hardware: the pad chip / the top of the page)", d == "Bring in a notification")
    }
}
