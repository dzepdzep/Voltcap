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
 * 772a (owner 29 Nov, high priority: "with Fill mode on the selection bounces between the currently visible games instead of
 * continuing through the full game list"): every endless home (each style home that goes round, and Tiles), Endless ON,
 * Fill the row ON and OFF, 2 / 5 / 20 / 100 games. The D-pad is held ONE way across the end of the list (the way the view
 * model steps it: focus mod n, loopTick + 1, loopStep +-1), then the other way back across the start. At each settled step:
 *  - BOUNCE: the lit highlight ([QaClip.Lit]) moves against the press along the row's own axis by more than a third of its
 *    size (a forward press may move it forward, or keep it while the row scrolls - never back);
 *  - WRONG: a game name drawn inside the lit box is not the selected game's;
 * Investigation mode: VOLTCAP_FILLWALK="LAYOUT ..." (or ALL) runs those layouts and prints every step (FILLWALK lines).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class FillWalk772aRoboTest(private val layout: HomeLayout, private val n: Int, private val fill: Boolean) {
    companion object {
        internal fun walkLayouts() = HomeLayout.entries.filter { it.styleHome && endlessApplies(it) } + HomeLayout.TILES + HomeLayout.CLASSIC
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} n={1} fill={2}")
        fun rows(): List<Array<Any>> {
            val want = System.getenv("VOLTCAP_FILLWALK").orEmpty().split(Regex("[ ,]+")).filter { it.isNotBlank() }
            val ls = when {
                want == listOf("ALL") -> walkLayouts()
                want.isNotEmpty() -> walkLayouts().filter { it.name in want }
                else -> REGRESSION
            }
            val sizes = System.getenv("VOLTCAP_FILLWALK_N")?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: listOf(2, 5, 20, 100)
            return ls.flatMap { l -> sizes.flatMap { k -> listOf(true, false).map { f -> arrayOf<Any>(l, k, f) } } }
                // (CI: with Each game once (Fill off) a lazy row shorter than the screen does not go round by design - update 174 /
                // 226 - so its wrap returns to the first card; only Fill on is held to "never back" there.)
                .filter { r -> want.isNotEmpty() || r[2] == true || r[0] == HomeLayout.CLASSIC || (r[1] as Int) > 8 }
        }
        fun name(i: Int) = "Walk Game %03d".format(i)
        /** The rows CI runs (no VOLTCAP_FILLWALK): the rows the investigation found bouncing (Dashboard, Side menu) + Classic. */
        internal val REGRESSION = listOf(HomeLayout.DASH, HomeLayout.SIDE, HomeLayout.CLASSIC)
        /**
         * 775c: grids - their highlight goes along a row, then down to the next row's start (or the next column's top: Rental
         * shop), and the grid scrolls under it; at the last game it returns to the first (a grid doesn't go round - owner, 772a:
         * "grids by design"). A jump back there is no bounce: on these the walk checks that the highlight is there at every step
         * and on the game you're on, not its direction.
         */
        internal val GRIDS = setOf(HomeLayout.MEMCARD, HomeLayout.STORAGE, HomeLayout.TWIN_ICONS, HomeLayout.SHOP)
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @After fun reset() { Features.endlessFill.value = false; QaClip.litMarks = false; GreenCoreNav.page = GreenCoreNav.Page.MENU }

    private fun frames(k: Int) = repeat(k) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    /** [ids]: 777b - the game the lit element itself says it draws (QaClip.LitGame), where it says so. */
    private class Seen(val lit: List<Rect>, val names: List<String>, val ids: List<String> = emptyList())

    private fun look(): Seen {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val screen = roots.firstOrNull()?.boundsInRoot ?: Rect.Zero
        val lit = mutableListOf<Rect>()
        val texts = mutableListOf<Pair<String, Rect>>()
        val idNodes = mutableListOf<Pair<String, Rect>>()
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            val b = s.boundsInRoot
            if (s.config.getOrNull(QaClip.Lit) == true && b.width > 1f && b.height > 1f && b.overlaps(screen)) lit += b
            s.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }?.let { t -> if (t.startsWith("Walk Game")) texts += t to b }
            s.config.getOrNull(QaClip.LitGame)?.let { idNodes += it to b }
            s.children.forEach(::walk)
        }
        roots.forEach(::walk)
        val groups = mutableListOf<Rect>()
        for (r in lit) if (groups.none { it.overlaps(r) }) groups += r
        val inLit = groups.firstOrNull()?.let { g -> texts.filter { (_, b) -> g.contains(b.center) }.map { it.first }.distinct() } ?: emptyList()
        val ids = groups.firstOrNull()?.let { g -> idNodes.filter { (_, b) -> g.contains(b.center) || b.overlaps(g) }.map { it.first }.distinct() } ?: emptyList()
        return Seen(groups, inLit, ids)
    }

    @Test fun holdOneWayAcrossTheEnd() {
        QaClip.litMarks = true
        Features.endlessFill.value = fill
        // (775c: Green core's home is its menu; its games are on its Games page - the walk opens that page, as A on "Games" does.)
        if (layout == HomeLayout.GREENCORE) GreenCoreNav.page = GreenCoreNav.Page.GAMES
        val games = (0 until n).map { i -> Game(name(i), "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        val start = if (n > 3) n - 3 else 0
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = start,
            appearance = AppearanceSettings(homeLayout = layout, loopRow = true)))
        val actions = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {},
            needPhysical = {}, needMedia = {})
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
        val verbose = System.getenv("VOLTCAP_FILLWALK") != null
        val problems = mutableListOf<String>()
        var tick = 0
        var seen = 0; var named = 0; var steps = 0; var identified = 0
        var prev = look()
        val path = mutableListOf<String>()
        fun step(d: Int, label: String) {
            tick++
            state = state.copy(focusedIndex = (state.focusedIndex + d).mod(n), loopTick = tick, loopStep = d)
            // (777b: VOLTCAP_FILLWALK_SETTLE frames per step - investigation only; 40 = the press rhythm the walk measures.)
            frames(System.getenv("VOLTCAP_FILLWALK_SETTLE")?.toIntOrNull() ?: 40)
            val now = look()
            val a = prev.lit.firstOrNull(); val b = now.lit.firstOrNull()
            val focusName = name(state.focusedIndex)
            steps++
            // (775c: every walked layout carries the mark now - a step without it is a failure, never a silent pass.)
            if (b == null) problems += "$label: NO LIT - the highlight's mark (QaClip.Lit) not found on #${state.focusedIndex}" else seen++
            if (now.names.isNotEmpty()) named++
            // (777b: the lit element's own game - art-only layouts - must be the game you're on.)
            if (now.ids.isNotEmpty()) { identified++; if (focusName !in now.ids) problems += "$label: WRONG GAME lit element draws ${now.ids} on #${state.focusedIndex} ($focusName)" }
            if (a != null && b != null && layout !in GRIDS) {
                val dx = b.center.x - a.center.x; val dy = b.center.y - a.center.y
                // the row's own axis: the larger of the two moves; a press forward (d > 0) = right / down
                val along = if (kotlin.math.abs(dx) >= kotlin.math.abs(dy)) dx else dy
                val size = if (kotlin.math.abs(dx) >= kotlin.math.abs(dy)) b.width else b.height
                if (along * d < -size / 3f) problems += "$label: BOUNCE ${"%.0f".format(along)}px against the press (lit ${a.center} -> ${b.center}, on #${state.focusedIndex})"
            }
            if (now.names.isNotEmpty() && focusName !in now.names) problems += "$label: WRONG lit shows ${now.names} on #${state.focusedIndex} ($focusName)"
            path += "${state.focusedIndex}@${b?.center?.let { "${it.x.toInt()},${it.y.toInt()}" } ?: "-"}"
            prev = now
        }
        val span = if (n <= 5) 2 * n + 2 else 8
        repeat(span) { step(+1, "fwd ${it + 1}") }
        repeat(span) { step(-1, "back ${it + 1}") }
        // (777b, owner: "No false PASS reports for tests that cannot measure the intended behaviour": a layout where the walk can read
        // neither a name inside the highlight nor the lit element's game fails as NOT MEASURED.)
        if (steps > 0 && named == 0 && identified == 0) problems += "NOT MEASURED: no name or game identity inside the highlight on any step"
        if (verbose) println("FILLWALK $layout n=$n fill=$fill path=${path.joinToString(" ")} problems=${problems.size} lit=$seen/$steps named=$named/$steps id=$identified/$steps${if (layout in GRIDS) " grid" else ""}")
        assertTrue("$layout n=$n fill=$fill: ${problems.size} problem(s)\n" + problems.take(10).joinToString("\n"), problems.isEmpty())
    }
}

/** 772a: when a lazy row (Dashboard, Side menu) goes round. Pure. */
class LazyRowGoesRound772aTest {
    @Test fun fillGoesRoundFromTwoGames() {
        assertTrue(!lazyRowGoesRound(1, 7, fill = true))
        for (n in listOf(2, 3, 5, 8, 9, 100)) assertTrue("fill n=$n", lazyRowGoesRound(n, 7, fill = true))
    }
    @Test fun eachGameOnceKeepsTheOldRule() {
        // (update 174 / 226: only with more games than fit, and more than LAZY_LOOP_MIN)
        assertTrue(!lazyRowGoesRound(5, 7, fill = false)); assertTrue(!lazyRowGoesRound(8, 7, fill = false))
        assertTrue(!lazyRowGoesRound(9, 12, fill = false)); assertTrue(lazyRowGoesRound(13, 12, fill = false))
        assertTrue(lazyRowGoesRound(9, 7, fill = false))
    }
}
