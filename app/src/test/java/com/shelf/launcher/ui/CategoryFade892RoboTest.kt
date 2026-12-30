package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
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
import java.io.File
import java.time.Duration

/** 892 (D898, Flip 2): Choose a category - the lit tile's name stands clear of the dark fade at the bottom, in every row, by D-pad down and up. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
internal class CategoryFade892RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun theLitNameIsClearOfTheFade() {
        val tiles = (0 until 40).map { CategoryTile("p:$it", "Console $it", "$it games", emptyList(), it * 9 % 360) }
        var at by mutableStateOf(0); var style by mutableStateOf(com.shelf.launcher.data.CategoryTileStyle.TILES)
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.runtime.key(style) { ShelfLauncherTheme { CategoryScreen(tiles, at, onPick = {}, art = com.shelf.launcher.data.CategoryTileArt.PLAIN, style = style) } } }
        val low = mutableListOf<String>()
        for (st in com.shelf.launcher.data.CategoryTileStyle.entries) for (open in listOf(0, st.columns * 2)) {
            compose.runOnUiThread { at = open; style = com.shelf.launcher.data.CategoryTileStyle.entries.first { it != st } }; frames(6)
            compose.runOnUiThread { style = st }; frames(60)
            val walk = (open until tiles.size step st.columns).toList().let { it + it.reversed() }.flatMap { listOf(it, (it + 1).coerceAtMost(tiles.lastIndex)) }
            for (i in walk) {
                compose.runOnUiThread { at = i }; frames(45)
                val b = compose.onAllNodes(androidx.compose.ui.test.hasText("$i games"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.let { n -> n.positionInRoot.y to n.positionInRoot.y + n.size.height }
                val lastRow = i / st.columns == tiles.lastIndex / st.columns
                // (the fade is as good as clear in its upper quarter)
                val ok = b != null && b.first >= 0f && b.second <= if (lastRow) 480f else 480f - 72f + 18f
                if (!ok) low += "$st from $open: tile $i $b"
                // (898: back on the first row the title is whole again, without one more Up)
                if (i < st.columns) {
                    val y = compose.onAllNodes(androidx.compose.ui.test.hasText("Choose a category"), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()?.positionInRoot?.y
                    if (y == null || y < 0f) low += "$st from $open: tile $i title $y"
                }
            }
        }
        println("892 fade $low"); assertEquals(emptyList<String>(), low)
    }
}
