package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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

/** 894: the Grid on a low screen (the largest text): the game you're on is whole, up and down through all rows; it stood under the screen's edge. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Grid894RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test @Config(qualifiers = "w527dp-h240dp-land-mdpi") fun onlyOneRowFits() = walk(240f)
    @Test @Config(qualifiers = "w790dp-h360dp-land-mdpi") fun oneRowAndAPartFit() = walk(360f)

    private fun walk(height: Float) {
        val games = (0 until 40).map { Game("Game number ${100 + it}", "SNES", it, SourceType.ROM, romPath = "/r/$it.rom") }
        var focus by mutableStateOf(0); val bad = mutableListOf<String>()
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme { Box(Modifier.fillMaxSize()) {
            HomeGameGrid(games = games, focus = focus, art = emptyMap(), overrides = emptyMap(), physicalMedia = emptyMap(), screenshots = emptyMap(), cardArtType = CardArtType.COVER,
                onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {}, modifier = Modifier.fillMaxSize(), loop = false)
        } } }
        frames(30)
        val cols = GridHome.columns; assertTrue("columns $cols", cols in 2..8)
        val rows = (0 until games.size step cols).toList()
        for (at in rows + rows.reversed()) {
            compose.runOnUiThread { focus = at }; frames(90)
            // (its name under the cell - the lowest text with that name - and the cell over it)
            val boxes = ArrayList<androidx.compose.ui.geometry.Rect>()
            fun go(n: SemanticsNode) {
                if (n.config.getOrNull(SemanticsProperties.Text)?.any { it.text == games[at].name } == true) boxes += androidx.compose.ui.geometry.Rect(n.positionInRoot, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))
                n.children.forEach { go(it) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { go(it) }
            val low = boxes.maxByOrNull { it.bottom }
            if (low == null || low.bottom > height || boxes.minOf { it.top } < 0f) bad += "game $at: $boxes"
        }
        assertEquals(emptyList<String>(), bad)
    }

    @Test fun theSums() {
        // (896: where only a scrap of the upper row's name would stay, the whole row goes out)
        assertEquals(112.dp, gridRowCut(100.dp, 12.dp, 105.dp, 15.dp)); assertEquals(60.dp, gridRowCut(100.dp, 12.dp, 152.dp, 15.dp)); assertEquals(0.dp, gridRowCut(100.dp, 12.dp, 212.dp, 15.dp))
        assertEquals(0.dp, gridRowCut(100.dp, 12.dp, 212.dp)); assertEquals(60.dp, gridRowCut(100.dp, 12.dp, 152.dp)); assertEquals(112.dp, gridRowCut(100.dp, 12.dp, 90.dp))
        assertEquals(2, gridNameLines(100.dp, 13.dp, 131.dp)); assertEquals(1, gridNameLines(100.dp, 13.dp, 125.dp)); assertEquals(2, gridNameLines(100.dp, 13.dp, 90.dp))
    }

    /** A centred name's room beside the clock is the same however wide the name is now (it shrank step by step to nothing); at the left edge as before. */
    @Test fun aCentredNamesRoomIsTheSameAtEveryWidth() {
        val rooms = listOf(120f, 200f, 300f).map { text -> val w = text + 20f; val left = (790f - w) / 2f
            centredRoomPx(480f - 8f - 20f - left, text, left, left + w, 790f) }
        rooms.forEach { assertEquals(rooms[0], it, 0.5f) }
        // (a plate with that room ends 8 px before the clock)
        val w = rooms[0] + 20f; assertEquals(472f, (790f - w) / 2f + w, 0.5f)
        assertEquals(300f, centredRoomPx(300f, 200f, 10f, 230f, 790f), 0.01f)
    }
}
