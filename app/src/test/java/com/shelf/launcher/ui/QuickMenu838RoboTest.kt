package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaOverlayData
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 838 (D681): the in-game Quick menu with a controller: a tab is lit when it opens, the D-pad reads the whole list, the buttons stay on the screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class QuickMenu838RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun key(code: Int) {
        host!!.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); frames(1)
        host!!.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(30)
    }
    private fun label(n: SemanticsNode): String = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: n.children.joinToString(" ") { label(it) }.trim()
    private fun focused() = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString { label(it) }
    private fun top(text: String) = compose.onNode(hasText(text), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
    /** Where it stands, also outside the part of the list you see. */
    private fun place(text: String) = compose.onNode(hasText(text), useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y
    @After fun clear() = RaOverlayData.publish(null, null, emptySet())

    @Test fun everythingIsReachedWithTheDpad() {
        RaOverlayData.publish("A Game", (1..14).map { RaAchievementDetail(it, "Achievement number $it", "What to do for number $it", 5, null, null, null, null) }, emptySet())
        val act = Robolectric.buildActivity(QuickMenuActivity::class.java).get()
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { act.Menu {} }
        }
        frames(40)
        assertEquals("Achievements", focused())
        val done = top("Done")
        assertTrue("$done", done.bottom <= 400f && done.height > 0f)
        var presses = 0
        val before = place("Achievement number 12")
        while (focused() != "Done" && presses < 20) { key(KeyEvent.KEYCODE_DPAD_DOWN); presses++ }
        assertEquals("Done", focused())
        assertTrue("the list was jumped over ($presses presses, from $before to ${place("Achievement number 12")})", presses >= 3 && place("Achievement number 12") < before - 300f)
        assertEquals("the buttons moved", done, top("Done"))
    }
}
