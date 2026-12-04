package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
 * 815b (RP Classic Library x1.0 on 6650000, INJECTED L2: back on 'All' the tab stayed off screen ~0.6 s - 814 had it whole at
 * 0.5 s). 815's D498 fix keyed the strip's scroll effect on the kept chip's width; a selected tab that grows over several frames
 * (its game count comes in) restarted the effect every frame and each restart cancelled the glide before it moved. A strip whose
 * selected chip grows for 600 ms: a step back to the neighbour on the left has it brought clear of the fade once the glide (ChipGlide.MS) is
 * over, while the chip is still growing. Fails on 6650000 (the restart per frame); passes with the width followed inside one run.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class StripGrow815bRoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val names = (1..16).map { "Tab $it" }
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun aGrowingSelectedTabDoesNotHoldTheGlideBack() {
        var focused by mutableIntStateOf(14)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.width(300.dp)) {
                WholeChipRow(names.size, focused, Modifier.width(300.dp).testTag("strip"), spacing = 4.dp) { i ->
                    // the selected tab grows by 48 dp over 600 ms (as 'All' does when its game count comes in)
                    val extra by animateDpAsState(if (i == focused) 48.dp else 0.dp, tween(600), label = "grow")
                    Row(Modifier.testTag("chip$i")) {
                        Text(names[i], modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                        Spacer(Modifier.width(extra))
                    }
                }
            }
        }
        frames(60)
        val strip = compose.onNodeWithTag("strip").fetchSemanticsNode().boundsInRoot
        fun whole(i: Int): Boolean {
            val c = compose.onNodeWithTag("chip$i", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            return c.left >= strip.left - 0.5f && c.right <= strip.right + 0.5f
        }
        // where the strip aims a tab on the left: clear of the left fade (StripScroll.fadePx: 56 dp, at most a sixth of the strip)
        val fade = StripScroll.fadePx(56f, strip.width.toInt())
        fun aimed(i: Int): Boolean {
            val c = compose.onNodeWithTag("chip$i", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            return whole(i) && c.left >= strip.left + fade - 1.5f
        }
        assertTrue("start: tab 15 not whole", whole(14))
        // step left one tab at a time (L2: a near step glides); the new tab grows for 600 ms. 360 ms after the press (the 280 ms
        // glide + a few frames), while it is still growing, the strip has brought it clear of the fade.
        for (k in 1..6) {
            focused -= 1; frames(22)
            assertTrue("L2 to '${names[focused]}': not brought in 360 ms after the press while it grows", aimed(focused))
            frames(30)
        }
    }
}
