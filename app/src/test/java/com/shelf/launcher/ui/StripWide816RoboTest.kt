package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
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
 * 816 (D494, RP Classic x1.3 crowded on fb5b600: Pocket's unselected 'Continue playing' slid in 82 px of 243 - the shared strip held
 * every chip but the kept one to the strip less both fades). `wideChips` lets every chip take the strip's width (Pocket only); without
 * it the cap stays (every other strip unchanged). With it, a selected chip that grows is still brought clear of the fade one glide
 * after each L2 (D501 stays fixed).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class StripWide816RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun w(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().size.width.toFloat() // (laid-out width: a chip past the strip end is clipped on screen)

    private fun widthOfUnselected(wide: Boolean): Pair<Float, Float> {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.width(200.dp)) {
                WholeChipRow(4, 0, Modifier.width(200.dp).testTag("strip"), spacing = 4.dp, wideChips = wide) { i ->
                    Box(Modifier.width(170.dp).height(20.dp).testTag("chip$i")) // a name wider than the strip less both fades
                }
            }
        }
        frames(30)
        return w("chip1") to w("strip")
    }

    @Test fun pocketsChipsTakeTheStripWidth() {
        val (chip, strip) = widthOfUnselected(true)
        assertTrue("wideChips: an unselected chip gets its whole 170 dp (was $chip of a $strip strip)", chip >= 169.5f)
    }

    @Test fun otherStripsKeepTheFadeCap() {
        val (chip, strip) = widthOfUnselected(false)
        val cap = strip - 2 * StripScroll.fadePx(56f, strip.toInt())
        assertTrue("default: an unselected chip stays within the strip less both fades ($chip > $cap)", chip <= cap + 0.5f)
    }

    @Test fun aGrowingSelectedTabIsStillBroughtInWithWideChips() {
        var focused by mutableIntStateOf(14)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.width(300.dp)) {
                WholeChipRow(16, focused, Modifier.width(300.dp).testTag("strip"), spacing = 4.dp, wideChips = true) { i ->
                    val extra by animateDpAsState(if (i == focused) 48.dp else 0.dp, tween(600), label = "grow")
                    Row(Modifier.testTag("chip$i")) { Spacer(Modifier.width(60.dp + 40.dp * (i % 3)).height(20.dp)); Spacer(Modifier.width(extra)) }
                }
            }
        }
        frames(60)
        val strip = compose.onNodeWithTag("strip").fetchSemanticsNode().boundsInRoot
        val fade = StripScroll.fadePx(56f, strip.width.toInt())
        fun aimed(i: Int): Boolean {
            val c = compose.onNodeWithTag("chip$i", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            return c.left >= strip.left + fade - 1.5f && c.right <= strip.right + 0.5f
        }
        for (k in 1..6) {
            focused -= 1; frames(22)
            assertTrue("L2 to chip $focused: not brought clear of the fade 360 ms after the press while it grows", aimed(focused))
            frames(30)
        }
    }
}
