package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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
 * 810 (D451 - RP Classic Dashboard with Fill on 806): a tile whose cover link fails to load showed the console badge and no name,
 * focused or not. StyleArt now treats a failed picture as none (StyleArtFailed): the name plate. Fails on 809 (no name text at all
 * for the dead-art games), passes after. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class DeadArt810RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); StyleArtFailed.clear() }

    /** Text inside a no-art name plate (QaClip.Plate) - not the layout's own name line. */
    private fun SemanticsNode.plateTexts(inPlate: Boolean = false): List<String> {
        val p = inPlate || config.getOrNull(QaClip.Plate) == true
        return (if (p) config.getOrNull(SemanticsProperties.Text)?.map { it.text } ?: emptyList() else emptyList()) + children.flatMap { it.plateTexts(p) }
    }

    @Test fun aCoverThatFailsShowsTheName() {
        val names = listOf("Chrono Trigger", "Crash Bandicoot", "Jet Grind Radio", "Lumines", "Pikmin")
        val games = names.mapIndexed { i, n -> Game(n, listOf("SNES", "PS1", "DC", "PSP", "GC")[i], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        // Every cover points at a file that isn't there (a cover deleted, a card unmounted).
        val art = games.associate { it.stableKey to GameArt(gridUrl = "file:///nowhere/810/${it.stableKey}.png", heroUrl = null) }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var current by androidx.compose.runtime.mutableStateOf(HomeLayout.DASH)
        compose.setContent {
            Box(Modifier.size(620.dp, 540.dp)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    androidx.compose.runtime.key(current) {
                        val layout = current
                        StyleHome(layout, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout)),
                            art, emptyList(), actions, modifier = Modifier.fillMaxSize().padding(top = 46.dp))
                    }
                }
            }
        }
        for (layout in listOf(HomeLayout.DASH, HomeLayout.BAR)) {
            StyleArtFailed.clear()
            current = layout
            // Coil works off the main thread: let the loads fail, then recompose.
            repeat(60) {
                Thread.sleep(20)
                shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            }
            compose.waitForIdle()
            val shown = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { it.plateTexts() }.joinToString(" | ")
            val missing = names.take(3).filter { n -> n !in shown }
            assertTrue("$layout: dead-art tiles without their names $missing (texts: $shown)", missing.isEmpty())
            assertTrue("$layout: the failed links are remembered", StyleArtFailed.has("file:///nowhere/810/${games[0].stableKey}.png"))
        }
    }

    /** Every text node with its bounds, and whether it sits in a no-art name plate. */
    private fun SemanticsNode.texts(inPlate: Boolean = false, out: MutableList<Triple<String, androidx.compose.ui.geometry.Rect, Boolean>> = ArrayList()):
        MutableList<Triple<String, androidx.compose.ui.geometry.Rect, Boolean>> {
        val p = inPlate || config.getOrNull(QaClip.Plate) == true
        config.getOrNull(SemanticsProperties.Text)?.forEach { out += Triple(it.text, boundsInRoot, p) }
        children.forEach { it.texts(p, out) }
        return out
    }

    @Test fun aFailedPictureNeverShowsItsNameTwice() { // 815, D491 - RP Classic Live / Channel / Hub on 812
        val names = listOf("Pokemon Silver", "QA Case PS3", "QA Case Xbox360", "Lumines", "Pikmin")
        val games = names.mapIndexed { i, n -> Game(n, listOf("GBC", "PS3", "Xbox360", "PSP", "GC")[i], 1, SourceType.ROM, romPath = "/r/d$i.rom") }
        // links that exist but fail to load: square and wide
        val art = games.associate { it.stableKey to GameArt(gridUrl = "file:///nowhere/815/${it.stableKey}.png", heroUrl = null,
            wideGridUrl = "file:///nowhere/815/${it.stableKey}_w.png") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var current by androidx.compose.runtime.mutableStateOf(HomeLayout.LIVE)
        compose.setContent {
            Box(Modifier.size(620.dp, 540.dp)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    androidx.compose.runtime.key(current) {
                        val layout = current
                        StyleHome(layout, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout)),
                            art, emptyList(), actions, modifier = Modifier.fillMaxSize().padding(top = 46.dp))
                    }
                }
            }
        }
        val fails = ArrayList<String>()
        for (layout in listOf(HomeLayout.LIVE, HomeLayout.CHAN, HomeLayout.HUB)) {
            StyleArtFailed.clear()
            current = layout
            repeat(60) {
                Thread.sleep(20)
                shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            }
            compose.waitForIdle()
            val all = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { it.texts() }
                .filter { it.second.width > 1f && it.second.height > 1f }
            val plates = all.filter { it.third && it.first in names }
            for ((t, r, _) in plates) {
                val twin = all.firstOrNull { (o, b, inPlate) -> !inPlate && o == t &&
                    maxOf(0f, maxOf(r.left, b.left) - minOf(r.right, b.right)) <= 24f && maxOf(0f, maxOf(r.top, b.top) - minOf(r.bottom, b.bottom)) <= 24f }
                if (twin != null) fails += "$layout: '$t' plate $r and caption ${twin.second}"
            }
            if (plates.isEmpty()) fails += "$layout: no plate drawn for the failed pictures (texts: ${all.map { it.first }.distinct().take(12)})"
        }
        assertTrue("a failed picture's name shown twice (D491):\n" + fails.joinToString("\n"), fails.isEmpty())
    }
}
