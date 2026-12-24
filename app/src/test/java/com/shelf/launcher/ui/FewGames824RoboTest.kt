package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import org.junit.After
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
 * 824 (D557, owner 24 Dec: "still somewhat weird when it's only 2 or a bit more games, like skips back and forward"): the movement
 * of a short endless row, each game once (the default). Ring layouts: while the row glides both copies of the game going round are
 * there (OnceGlide hands over from one to the other) - before, one vanished as the other appeared. Rows that show all their games
 * and move to the edges (Tiles, Cinema): the games stand still. And with three games at rest, three games are on the screen.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class FewGames824RoboTest(private val layout: HomeLayout, private val n: Int, private val kind: String) {
    companion object {
        /**
         * The layouts whose own row goes round and where this fails on the code before 824 (proved 24 Dec, 25 rows). Arcade, Bar, Circuit,
         * Consoles, Crate, Pocket, Spotlight and Stacks share the same helper but their changing title adds names of its own, so the count
         * passed there before the fix too - left out rather than a pass that says nothing (OnceGlide824Test + FewGames824SheetTest's pictures).
         */
        internal val RING = listOf(HomeLayout.CLASSIC, HomeLayout.AIRY, HomeLayout.NIGHT, HomeLayout.HUB, HomeLayout.CROSS,
            HomeLayout.CUBE, HomeLayout.CUSTOM, HomeLayout.PANELS, HomeLayout.ARTLIB, HomeLayout.CARDS, HomeLayout.TWIN_DESK)
        internal val STILL = listOf(HomeLayout.TILES, HomeLayout.CINEMA)
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} n={1} {2}")
        fun rows(): List<Array<Any>> = RING.flatMap { l -> listOf(2, 3).map { arrayOf<Any>(l, it, "ring") } } + STILL.flatMap { l -> listOf(2, 3).map { arrayOf<Any>(l, it, "still") } }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @After fun reset() { Features.endlessFill.value = false }
    private fun frames(k: Int) = repeat(k) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun name(i: Int) = "Few Game %03d".format(i)
    /** Every game name standing on the screen (any case), with its place. */
    private fun names(): List<Pair<String, Rect>> {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val screen = roots.firstOrNull()?.boundsInRoot ?: Rect.Zero
        val out = mutableListOf<Pair<String, Rect>>()
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            val b = s.boundsInRoot
            s.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }?.let { t ->
                if (b.width > 1f && b.height > 1f && b.overlaps(screen)) (0 until n).firstOrNull { t.contains(name(it), ignoreCase = true) }?.let { out += name(it) to b } }
            s.children.forEach(::walk)
        }
        roots.forEach(::walk)
        return out
    }
    @Test fun shortRowMovesOneWay() {
        Features.endlessFill.value = false
        val games = (0 until n).map { i -> Game(name(i), "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout, loopRow = true)))
        val actions = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            if (layout == HomeLayout.CLASSIC) androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = true)) {
                // (the Classic / Voltcap row - GameDock - as the home draws it with Endless on)
                GameDock(games = state.visibleGames, art = emptyMap(), focusedIndex = state.focusedIndex, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                    onFocus = { state = state.copy(focusedIndex = it) }, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(),
                    onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                    recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = state.loopTick, loopStep = state.loopStep)
            }
            else if (layout == HomeLayout.TILES) TileHomeRow(games = state.visibleGames, art = emptyMap(), artOverrides = emptyMap(), focusedIndex = state.focusedIndex,
                raProgress = emptyMap(), favorites = emptySet(), cardArtType = state.appearance.cardArtFor(), cardSize = state.appearance.cardSize,
                dimmed = false, onFocus = { state = state.copy(focusedIndex = it) }, onOpen = {}, loop = state.appearance.loopRow, loopTick = state.loopTick, loopStep = state.loopStep)
            else StyleHome(layout, state, emptyMap(), emptyList(), actions)
        }
        frames(120)
        val problems = mutableListOf<String>()
        fun say(l: List<Pair<String, Rect>>) = l.joinToString(" ") { (a, b) -> "${a.takeLast(1)}@${b.center.x.toInt()},${b.center.y.toInt()}" }
        if (layout == HomeLayout.CLASSIC || layout == HomeLayout.CROSS) names().map { it.first }.distinct().let { if (it.size < n) problems += "at rest only $it of $n games on the screen" }
        var tick = 0
        val path = mutableListOf<String>()
        for ((k, d) in listOf(1, 1, 1, -1, -1, -1).withIndex()) {
            val rest = names()
            tick++; state = state.copy(focusedIndex = (state.focusedIndex + d).mod(n), loopTick = tick, loopStep = d)
            var most = 0
            for (f in 1..12) { frames(1); val now = names(); if (now.size > most) most = now.size }
            frames(60)
            val after = names()
            path += "${if (d > 0) "+" else "-"} rest=${rest.size} most=$most after=${after.size}"
            if (kind == "ring" && most <= maxOf(rest.size, after.size)) problems += "press ${k + 1} ($d): never both copies while gliding (rest ${rest.size}, most $most): ${say(rest)} -> ${say(after)}"
            if (kind == "still") for (i in 0 until n) {
                // (12 dp: the picked card grows a little in place) (the card's name: the title that follows the selection is only there for the game you're on)
                val a = rest.filter { it.first == name(i) }.map { it.second.center.x }; val b = after.filter { it.first == name(i) }.map { it.second.center.x }
                if (a.none { x -> b.any { y -> kotlin.math.abs(x - y) < 12f } }) problems += "press ${k + 1} ($d): ${name(i)} moved from $a to $b"
            }
        }
        println("FEW824 $layout n=$n $kind ${path.joinToString("; ")}")
        assertTrue("$layout n=$n $kind: ${problems.size} problem(s)\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
