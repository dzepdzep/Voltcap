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
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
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
 * 810 (D475 / D472 / D462 / D466, owner 2 Dec: "remove the '+N' hidden-category counters; one shared smoothly scrolling strip"): the
 * shared chip strip (WholeChipRow) in a narrow row with many categories. Fails on update 294's pager (a "+N ›" hint, chips hidden,
 * chips squeezed between the hints); passes on the scrolling strip.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class ChipStrip810RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val names = listOf("All", "Continue playing", "Nintendo 3DS", "Game Boy", "Game Boy Advance", "PlayStation 2", "Super Nintendo", "Favourites")
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun scrollsInsteadOfCounting() {
        var focused by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            Box(Modifier.width(260.dp).testTag("box")) {
                WholeChipRow(names.size, focused, Modifier.width(260.dp).testTag("strip"), spacing = 6.dp) { i ->
                    Text(names[i], modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp).testTag("chip$i"))
                }
            }
        }
        frames(30)
        // no counter anywhere
        assertTrue("a '+N' counter is drawn", compose.onAllNodesWithText("+", substring = true).fetchSemanticsNodes().isEmpty())
        val strip = compose.onNodeWithTag("strip").fetchSemanticsNode().boundsInRoot
        // every chip laid out at its own width (never squeezed), in one row
        for (i in names.indices) {
            val n = compose.onNodeWithTag("chip$i", useUnmergedTree = true).fetchSemanticsNode()
            val lr = n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.let { a ->
                val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>(); a.action?.invoke(out); out.firstOrNull() }
            assertTrue("chip $i '${names[i]}' squeezed: lines ${lr?.lineCount} ovW ${lr?.didOverflowWidth} w ${lr?.size} box ${n.size}", lr == null || (lr.lineCount == 1 && kotlin.math.ceil(lr.multiParagraph.intrinsics.maxIntrinsicWidth) <= lr.size.width + 1))
        }
        // the focused chip far down the list: scrolled to, whole, clear of the fades
        for (f in listOf(6, 3, 7, 0)) {
            focused = f; frames(40)
            val c = compose.onNodeWithTag("chip$f", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertTrue("chip $f '${names[f]}' not whole: $c in $strip", c.left >= strip.left - 0.5f && c.right <= strip.right + 0.5f)
        }
        // a scroll range for the QA dumps (a scroll, not a pager) and a touch swipe moves it
        val range = compose.onNodeWithTag("strip", useUnmergedTree = true).fetchSemanticsNode().let { s ->
            generateSequence(listOf(s)) { l -> l.flatMap { it.children }.takeIf { it.isNotEmpty() } }.flatten()
                .firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) } }
        assertTrue("no scroll range", range != null && range.maxValue() > 0f)
        val before = range!!.value()
        compose.onNodeWithTag("strip").performTouchInput { swipeLeft() }; frames(40)
        assertTrue("a swipe didn't move the strip (${range.value()} vs $before)", range.value() > before)
    }

    @Test fun pureTargetKeepsTheChipWholeAndClearOfTheFades() {
        // already whole between the fades: no move
        assertEquals(100, StripScroll.target(left = 200, width = 60, viewW = 300, cur = 100, margin = 40))
        // past the right fade: the least move
        assertEquals(260 + 60 - (300 - 40), StripScroll.target(left = 260, width = 60, viewW = 300, cur = 0, margin = 40))
        // before the left fade
        assertEquals(500 - 40, StripScroll.target(left = 500, width = 60, viewW = 300, cur = 600, margin = 40))
        // a chip wider than the room between the fades shows its start
        assertEquals(100 - 25, StripScroll.target(left = 100, width = 250, viewW = 300, cur = 0, margin = 40)) // centred in what is left
        assertEquals(50f, StripScroll.fadePx(56f * 1.5f, 300), 0f) // a narrow strip: a sixth of it
    }
}
