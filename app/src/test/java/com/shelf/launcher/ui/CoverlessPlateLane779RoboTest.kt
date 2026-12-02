package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 779 (owner: "Replace unnecessarily brittle exact-source-formatting tests with behaviour tests where possible"): BadgeLane676Test
 * counted the source line `else -> StyleNamePlate(titles.display(g.name), lane = lane)`. What it guarded is behaviour: a coverless
 * tile's name plate shares the tile's badge lane, so the console pill and the achievement count never cover the name. Rendered
 * here: tile layouts with coverless games with long names and achievements, x1.0 and x1.3 - in every tile, no placed badge
 * overlaps the plate's name.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class CoverlessPlateLane779RoboTest(private val layout: HomeLayout, private val big: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} big={1}")
        // (Cube at x1.3 draws no badge lanes on these tiles - nothing there to measure; it is not claimed)
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(HomeLayout.CUBE, false), arrayOf<Any>(HomeLayout.HERO_TILES, false), arrayOf<Any>(HomeLayout.HERO_TILES, true))
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun badgesNeverCoverTheName() {
        val names = listOf("The Legend of Heroes: Trails in the Sky Second Chapter", "Ico", "Castlevania: Symphony of the Night",
            "Tactics Ogre: Let Us Cling Together", "Mega Man Legends 2", "Vagrant Story")
        val games = names.mapIndexed { i, n -> Game(n, "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        val progress = games.associate { it.stableKey to RaGameProgress(NumPossibleAchievements = 48, NumAchieved = 31) }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    StyleHome(layout, LauncherUiState(games = games, focusedIndex = 1, raProgress = progress,
                        appearance = AppearanceSettings(homeLayout = layout, loopRow = false)), emptyMap(), emptyList(), actions)
                }
            }
        }
        frames(150)
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val tiles = mutableListOf<Pair<String, Rect>>()
        val badges = mutableListOf<Pair<String, Rect>>()
        val nameRects = mutableListOf<Pair<String, Rect>>()
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            s.config.getOrNull(BadgeTileTag)?.let { tiles += it to s.boundsInRoot }
            s.config.getOrNull(BadgeTag)?.let { badges += it to s.boundsInRoot }
            s.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }?.let { t ->
                if (names.any { n -> t.isNotBlank() && n.contains(t.trim()) }) nameRects += t to s.boundsInRoot }
            s.children.forEach(::walk)
        }
        roots.forEach(::walk)
        val problems = mutableListOf<String>()
        var checked = 0
        for ((id, tile) in tiles) {
            val mine = badges.filter { it.first.endsWith("#$id") && it.second.width > 1f && it.second.height > 1f }
            val plate = nameRects.filter { tile.contains(it.second.center) }
            if (mine.isEmpty() || plate.isEmpty()) continue
            checked++
            for ((kind, b) in mine) for ((t, r) in plate) {
                val o = b.intersect(r)
                if (o.width > 1.5f && o.height > 1.5f) problems += "tile $id: $kind over \"$t\" ($b vs $r)"
            }
        }
        println("PLATELANE779 $layout big=$big tiles=${tiles.size} checked=$checked problems=${problems.size}")
        // (not measured is a failure, never a silent pass)
        assertTrue("$layout big=$big: no tile with both badges and a name plate to measure", checked > 0)
        assertTrue("$layout big=$big:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
