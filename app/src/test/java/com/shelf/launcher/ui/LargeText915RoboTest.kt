package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

/** 915: the lower screen's player at the largest text (its keys were slivers), and a console's short name on the category pages. CLOUD - not hardware. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-mdpi")
class LargeText915RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun keysAt(font: Float, w: Int, h: Int, lyrics: Boolean = false, card: Boolean = false) {
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        val now = com.shelf.launcher.data.NowPlaying("A Song With Quite A Long Title (Remastered Deluxe Version)", "The Example Band", "com.example.music", true, "The Album", null, 245_000L, 61_000L, 0L, 1f, true)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.size(w.dp, h.dp)) {
            if (card) MusicPlayer(now, {}, {}, {}, {}) else FullMusicScreen(now, true, 50, lyrics, {}, {}, {}, {}, {}, {}) } } }
        repeat(20) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
        for ((label, want) in listOf("Pause" to 30f, "Previous" to 30f, "Next" to 30f)) {
            val n = compose.onNode(SemanticsMatcher("icon $label") { it.config.getOrElse(SemanticsProperties.ContentDescription) { emptyList() }.contains(label) }, useUnmergedTree = true).fetchSemanticsNode()
            val b = n.boundsInRoot
            assertTrue("x$font ${w}x$h: $label is ${b.width} x ${b.height}", b.height >= want - 1f && b.width >= want - 1f)
            assertTrue("x$font ${w}x$h: $label ends at ${b.bottom}", b.bottom <= h)
        }
    }

    @Test fun keysWholeOnTheLowerScreenAtTheLargestText() = keysAt(1.6f, 690, 296)
    @Test fun keysWholeAtNormalText() = keysAt(1f, 690, 296)
    @Test fun keysWholeInALowBand() = keysAt(1.3f, 690, 250)
    @Test fun keysWholeOnASquareScreen() = keysAt(1.6f, 480, 420)

    @Test fun theCardsKeysWholeInALowRoom() = keysAt(1.6f, 690, 230, card = true)
    @Test fun theCardsKeysWholeWithRoom() = keysAt(1f, 690, 400, card = true)

    @Test fun shortNameOnlyForTheConsolesOwnName() {
        assertEquals("SNES", lookShortName(com.shelf.launcher.data.ConsoleNames.display("SNES"), "SNES"))
        assertNull("a name you gave it yourself stays", lookShortName("My childhood", "SNES"))
        assertNull("nothing shorter", lookShortName("Switch", "Switch"))
    }
}
