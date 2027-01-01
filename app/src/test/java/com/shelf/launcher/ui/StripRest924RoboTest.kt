package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.Dp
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
 * 924 (D966, AYN Thor, qa-921): "What should I play?" opened again on Travel showed Continue Adventure to Battery Saver. The light had
 * touched one of the first tabs and left within a frame; the strip looked at itself before Android's own scroll to that tab had begun.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class StripRest924RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val names = (1..14).map { "Kind number $it" }
    private val keys = names.map { FocusRequester() }
    private val below = FocusRequester()
    private var extra by mutableStateOf(0.dp)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun box(t: String) = compose.onNodeWithTag(t, useUnmergedTree = true).fetchSemanticsNode()
    private fun show(on: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Column {
                WholeChipRow(names.size, on, Modifier.width(360.dp).testTag("strip"), spacing = 4.dp) { i ->
                    val pad: Dp = if (i == 0) extra else 0.dp
                    Text(names[i], Modifier.testTag("chip$i").focusRequester(keys[i]).focusable().padding(start = 10.dp + pad, end = 10.dp, top = 4.dp, bottom = 4.dp))
                }
                Box(Modifier.size(40.dp).focusRequester(below).focusable())
            }
        }
        frames(60)
    }
    private fun whole(i: Int): Boolean {
        val s = box("strip"); val c = box("chip$i")
        return c.positionInRoot.x >= s.positionInRoot.x - 0.5f && c.positionInRoot.x + c.size.width <= s.positionInRoot.x + s.size.width + 0.5f
    }

    @Test fun aTabTouchedForAFrameDoesNotTakeTheStripAlong() {
        show(13)
        for (by in listOf(1, 0, 5)) {
            compose.runOnUiThread { keys[by].requestFocus(); below.requestFocus() }
            frames(60); assertTrue("touched ${names[by]}: the kind you are on is out of sight", whole(13))
            compose.runOnUiThread { keys[by].requestFocus() }; frames(1); compose.runOnUiThread { below.requestFocus() }
            frames(60); assertTrue("one frame on ${names[by]}: the kind you are on is out of sight", whole(13))
        }
    }

    /** A tab in front of yours that gets wider (its picture or count comes in) pushed yours out of sight. */
    @Test fun aTabThatGrowsInFrontDoesNotPushItOut() {
        show(6); assertTrue(whole(6)); extra = 160.dp; frames(60); assertTrue("the kind you are on was pushed out", whole(6))
    }

    /** What your finger moved stays where you put it. */
    @Test fun yourFingerHasTheLastWord() {
        show(13); compose.onNodeWithTag("strip").performTouchInput { swipeRight(startX = 20f, endX = 340f, durationMillis = 120) }
        frames(90); assertTrue("the strip sprang back", !whole(13))
    }
}
