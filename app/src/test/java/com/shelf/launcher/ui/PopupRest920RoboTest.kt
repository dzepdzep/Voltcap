package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** 920, D970: a popup that Android tries narrow and then wide comes to rest, and its texts stand still where they fit. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-hdpi")
internal class PopupRest920RoboTest {
    private val compose = androidx.compose.ui.test.junit4.createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
    }
    private fun sliding() = compose.onAllNodes(SemanticsMatcher.expectValue(QaClip.Slides, true), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    /** (Lines that fit the wide try only, and [long] ones too long for both.) */
    private fun popup(long: Int, stable: Boolean) {
        var sizes = 0; val seen = LinkedHashSet<String>()
        compose.mainClock.autoAdvance = false
        try {
            compose.setContent { androidx.compose.ui.window.Dialog(onDismissRequest = {}) {
                Column(Modifier.onSizeChanged { seen += "$it"; if (++sizes > 300) throw IllegalStateException("never rests: $seen") }.fillMaxWidth().padding(16.dp)) {
                    repeat(24) { i ->
                        val t = "A line that fits a wide window and not a narrow one".let { if (i < long) List(8) { _ -> it }.joinToString() else if (i % 2 == 0) "$it, $it" else it }
                        if (stable) StableFullText(t, color = Color.White, fontSize = 13.sp) else FullText(t, color = Color.White, fontSize = 13.sp)
                    }
                }
            } }
            frames(40)
        } catch (e: IllegalStateException) { throw AssertionError(e.message) }
        assertTrue("tried in more than one width (else this proves nothing): $seen", seen.size > 1)
        val before = sizes
        frames(30)
        assertEquals("still changing its size: $seen", before, sizes)
        assertEquals("only what doesn't fit slides", long, sliding())
    }

    @Test fun textsThatFitTheWideTryStandStill() = popup(0, false)
    @Test fun textsTooLongForBothSlide() = popup(3, false)
    @Test fun theSteadyTextsToo() = popup(2, true)
}
