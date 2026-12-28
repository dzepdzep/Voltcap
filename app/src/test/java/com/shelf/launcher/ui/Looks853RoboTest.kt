package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.CloudSync
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 853: whole covers; no line about save sync in game windows of someone who doesn't use it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
class Looks853RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun aCoverOfTheCardsShapeStaysAsItWas() {
        assertNull("the card's own shape, to a hair", ArtFallback.coverBand(true, 0.715f, 0.72f))
        assertEquals("(867, D766) 2:3 on 3:4 is whole as well", 2f / 3f, ArtFallback.coverBand(true, 2f / 3f, 0.72f)!!, 1e-4f)
        assertNull("not measured yet", ArtFallback.coverBand(true, null, 0.72f))
        assertNull("off", ArtFallback.coverBand(false, 1f, 0.72f))
        val square = ArtFallback.coverBand(true, 1f, 0.72f)!!
        assertTrue("a square cover is whole: $square", square == 1f)
        val snes = ArtFallback.coverBand(true, 1.37f, 0.72f)!!
        assertTrue("$snes", snes == 1.37f)
    }

    private fun words(): List<String> {
        val out = ArrayList<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }; n.children.forEach { walk(it) } }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
        return out
    }

    @Test fun noSaveSyncLineForWhoDoesNotUseIt() {
        Features.warmUiStores(); val app = RuntimeEnvironment.getApplication(); CloudSync.load(app); val before = CloudSync.state.value.settings
        val g = Game("Some game", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso"); var layout by mutableStateOf(HomeLayout.CLASSIC)
        try {
            CloudSync.updateSettings(app) { it.copy(connected = false) }
            compose.mainClock.autoAdvance = false
            compose.setContent { androidx.compose.runtime.key(layout) { GameWindow(layout, g, LauncherUiState(games = listOf(g)), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, syncOn = false) } }
            for (l in listOf(HomeLayout.CLASSIC, HomeLayout.BAR, HomeLayout.SIDE, HomeLayout.STORAGE)) {
                compose.runOnUiThread { layout = l }; frames(120); val w = words()
                assertTrue("$l has no window: $w", w.any { it.contains("Some game", true) })
                assertFalse("$l: $w", w.any { it.contains("not set up", true) })
            }
            CloudSync.updateSettings(app) { it.copy(connected = true, syncSaves = true) }; frames(60)
            assertEquals("with sync on the line is there", 1, words().count { it.equals("Save sync off for this game", true) })
        } finally { CloudSync.updateSettings(app) { before } }
    }
}
