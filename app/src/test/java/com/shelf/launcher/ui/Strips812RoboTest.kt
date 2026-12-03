package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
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
 * 812 (D488 - RP Classic Library on 810: R2 from the last tab to 'All' showed NO selected tab for ~720 ms while the strip glided
 * ~5400 px; owner 2 Dec: "category selection and the displayed game collection must remain synchronized during scrolling and
 * wrapping"). The shared strip (WholeChipRow) with many long categories: a wrap and a run of rapid R2 / L2 presses keep the selected
 * tab whole from the frame after the change, never a frame later than the games. Fails on 810's always-glide (the far tab off screen
 * for the glide's length); passes with the snap for long ways.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class Strips812RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val names = listOf("All", "Continue playing", "Nintendo Entertainment System", "Game Boy", "Game Boy Advance", "PlayStation 2",
        "Super Nintendo Entertainment System", "Sega Mega Drive / Genesis", "Nintendo 64", "PlayStation", "PlayStation Portable", "Xbox 360")
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun wrapAndRapidStepsKeepTheSelectedTabWhole() {
        var focused by mutableIntStateOf(names.size - 1)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.width(300.dp)) {
                WholeChipRow(names.size, focused, Modifier.width(300.dp).testTag("strip"), spacing = 4.dp) { i ->
                    Text(names[i], modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).testTag("chip$i"))
                }
            }
        }
        frames(40)
        val strip = compose.onNodeWithTag("strip").fetchSemanticsNode().boundsInRoot
        fun whole(i: Int): Boolean {
            val c = compose.onNodeWithTag("chip$i", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            return c.left >= strip.left - 0.5f && c.right <= strip.right + 0.5f
        }
        assertTrue("start: the last tab not whole", whole(names.size - 1))
        // the wrap (R2 on the last tab -> All) and back (L2): whole within 2 frames
        for (f in listOf(0, names.size - 1, 0)) {
            focused = f; frames(2)
            assertTrue("wrap to $f '${names[f]}': not whole 2 frames after the change", whole(f))
        }
        // rapid R2 x5, one per frame, then L2 x3: the tab the games are on is whole 2 frames after the last press
        for (k in 1..5) { focused = (focused + 1) % names.size; frames(1) }
        frames(1); assertTrue("after rapid R2 the tab ${names[focused]} not whole", whole(focused))
        for (k in 1..3) { focused = (focused - 1 + names.size) % names.size; frames(1) }
        frames(1); assertTrue("after rapid L2 the tab ${names[focused]} not whole", whole(focused))
        // a near step still glides (no snap needed): whole once settled
        focused = (focused + 1) % names.size; frames(40)
        assertTrue("near step: not whole once settled", whole(focused))
    }
}
