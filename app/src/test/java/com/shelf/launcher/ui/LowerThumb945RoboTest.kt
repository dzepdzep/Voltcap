package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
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

/** 945: the small cover in a lower list is the whole cover in its own shape, in a place that is square for every game (a square cut the title off the tall ones). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w620dp-h540dp-land-xhdpi")
class LowerThumb945RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun cover(name: String, w: Int, h: Int): String = File.createTempFile(name, ".png").also { f ->
        f.outputStream().use { Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF3060A0.toInt()) }.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }.absolutePath

    @Test fun everyCoverIsWholeInASquarePlace() {
        val shapes = listOf("Tall" to (200 to 300), "Wide" to (300 to 200), "Square" to (200 to 200))
        val games = shapes.map { (n, _) -> Game(n, "SNES", 1, SourceType.ROM, romPath = "/r/$n.sfc") }
        val art = shapes.indices.associate { games[it].stableKey to GameArt(gridUrl = cover(shapes[it].first, shapes[it].second.first, shapes[it].second.second), heroUrl = null) }
        val st = LauncherUiState(games = games, art = art)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val look = lowerLookFor(HomeLayout.RESUME, false)
            val c = StyleCtx(st, games, 0, art, emptyList(), StyleActions({}, {}, {}, {}, {}, {}, {}, {}, {}), CardArtType.COVER, true, emptyList(), 0, "All")
            Column { for (g in games) androidx.compose.foundation.layout.Box(Modifier.testTag("place-${g.name}")) { LowerThumb(c, g, look, 60.dp) } }
        }
        repeat(60) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)); Thread.sleep(8) }
        for ((i, s) in shapes.withIndex()) {
            val place = compose.onNodeWithTag("place-${s.first}").getUnclippedBoundsInRoot()
            assertEquals("${s.first}: its place", 60f, (place.right - place.left).value, 0.5f); assertEquals(60f, (place.bottom - place.top).value, 0.5f)
            val b = compose.onAllNodesWithTag(LOWER_THUMB)[i].getUnclippedBoundsInRoot()
            val w = (b.right - b.left).value; val h = (b.bottom - b.top).value
            assertEquals("${s.first}: $w x $h", s.second.first.toFloat() / s.second.second, w / h, 0.05f)
            assertEquals("${s.first}: as large as its place lets it", 60f, maxOf(w, h), 0.6f)
        }
    }
}
