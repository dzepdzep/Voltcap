package com.shelf.launcher.ui

import android.view.KeyEvent
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Update 919: a popup's edge fades where its content goes on, and what the D-pad reaches in it stands clear of that fade. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w640dp-h427dp-land-hdpi")
class PopupEdge919RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun aLitButtonStandsClearOfThePopupsEdges() = walk { rows -> ShelfDialog(Icons.Filled.Info, "Popup", null, {}) { rows() } }
    @Test fun aLitMenuRowStandsClearOfTheMenusEdges() = walk { rows -> ShelfMenuDialog(title = "Menu", subtitle = null, onDismiss = {}, icon = Icons.Filled.Info) { rows() } }

    private fun walk(popup: @androidx.compose.runtime.Composable (@androidx.compose.runtime.Composable () -> Unit) -> Unit) {
        KeyInput.lastWasKey = true
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme(appTheme = AppTheme.EMBER) { popup { Column {
            for (i in 0 until 14) MenuRow(Icons.Filled.Info, "Row $i", "Line $i", focusFirst = i == 0) {}
        } } } }
        fun frames(n: Int) = repeat(n) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
        }
        fun press(code: Int) {
            val w = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!
            compose.runOnUiThread { w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); w.callback.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }
            frames(30)
        }
        frames(60)
        val edge = with(compose.density) { POPUP_FADE.toPx() }
        fun check(at: String) {
            val body = compose.onAllNodes(SemanticsMatcher("scrolls") { it.config.contains(SemanticsProperties.VerticalScrollAxisRange) }, useUnmergedTree = true).fetchSemanticsNodes().first()
            val range = body.config[SemanticsProperties.VerticalScrollAxisRange]
            val n = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes().first()
            val top = n.positionInRoot.y - body.positionInRoot.y; val bottom = top + n.size.height
            val v = range.value()
            println("EDGE $at $top..$bottom of ${body.size.height} at $v / ${range.maxValue()}")
            if (v > 0f) assertTrue("$at: top $top", top >= edge - 1)
            if (v < range.maxValue()) assertTrue("$at: bottom $bottom of ${body.size.height}", bottom <= body.size.height - edge + 1)
        }
        repeat(13) { press(KeyEvent.KEYCODE_DPAD_DOWN); check("down ${it + 1}") }
        repeat(13) { press(KeyEvent.KEYCODE_DPAD_UP); check("up ${12 - it}") }
    }
}
