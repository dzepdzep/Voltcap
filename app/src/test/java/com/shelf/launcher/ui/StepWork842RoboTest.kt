package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import org.junit.Assume.assumeTrue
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
 * 842 (D137 / D716): how much a home rebuilds for one step to the next game. The survey of every one: VOLTCAP_STEPS=1, app/build/steps842.txt.
 * Before 842 the five below rebuilt 973-3289 parts a step: every game on screen, on every frame of the glide.
 */
@OptIn(InternalComposeTracingApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class StepWork842RoboTest {
    /** Parts made again in 1.6 s that still count as quiet (a cursor, a clock). */
    private val QUIET = 40

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var focus by mutableIntStateOf(20)
    private var layout by mutableStateOf(HomeLayout.STACKS)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun survey() {
        assumeTrue(System.getenv("VOLTCAP_STEPS") != null)
        java.io.File("build/steps842.txt").writeText(steps(HomeLayout.pickable).sortedByDescending { it.second }.joinToString("\n") { "${it.second} ${it.third}" })
    }
    @Test fun surveyAtRest() {
        assumeTrue(System.getenv("VOLTCAP_STEPS") != null)
        java.io.File("build/rest842.txt").writeText(steps(HomeLayout.pickable, rest = true).sortedByDescending { it.second }.joinToString("\n") { "${it.second} ${it.third}" })
    }

    @Test fun aStepRebuildsOnlyWhatMoves() {
        val most = mapOf(HomeLayout.GRID to 500, HomeLayout.TV to 500, HomeLayout.SHELF to 1100, HomeLayout.SHOP to 800, HomeLayout.SIDE to 600, HomeLayout.CIRCUIT to 600, HomeLayout.CUSTOM to 650)
        val over = steps(most.keys.toList()).filter { it.second > most.getValue(it.first) }
        org.junit.Assert.assertTrue("rebuilt per step: " + over.joinToString("\n") { "${it.second} ${it.third}" }, over.isEmpty())
    }

    @androidx.compose.runtime.Composable private fun Home(st: LauncherUiState, actions: StyleActions) {
        val g = st.games; val art = st.appearance.cardArtFor()
        when (layout) {
            HomeLayout.CLASSIC -> androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = true)) {
                GameDock(games = g, art = emptyMap(), focusedIndex = focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(), onFocus = {}, onLaunch = {}, onOpenOptions = {},
                    onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS,
                    badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = 0, loopStep = 0, cardArtType = art)
            }
            HomeLayout.TILES -> TileHomeRow(games = g, art = emptyMap(), artOverrides = emptyMap(), focusedIndex = focus, raProgress = emptyMap(), favorites = emptySet(), cardArtType = art,
                cardSize = st.appearance.cardSize, dimmed = false, onFocus = {}, onOpen = {}, loop = false, loopTick = 0, loopStep = 0)
            HomeLayout.HERO -> Box(Modifier.fillMaxSize()) { HeroCarouselLayer(games = g, focused = focus, page = 0, coverFor = { null }, info = null, categoryLabel = "All", onSelect = {}, onOpen = {}, onPage = {},
                onOpenAchievements = {}, onOpenScreenshot = { _, _ -> }, onOpenGuide = {}, onLoadMedia = {}) }
            HomeLayout.GRID -> HomeGameGrid(games = g, focus = focus, art = emptyMap(), overrides = emptyMap(), physicalMedia = st.physicalMedia, screenshots = emptyMap(), cardArtType = art,
                onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {}, modifier = Modifier.fillMaxSize())
            HomeLayout.TV -> TvRoomHome(games = g, focus = focus, art = emptyMap(), overrides = emptyMap(), screenshots = emptyMap(), videoUrls = emptyMap(), metadata = emptyMap(),
                playtime = emptyMap(), lastPlayed = emptyMap(), nowPlaying = null, videoSound = false, onSelect = {}, onOpen = {}, onNeedMedia = {}, cardArtType = art, modifier = Modifier.fillMaxSize())
            else -> StyleHome(layout, st, emptyMap(), emptyList(), actions)
        }
    }

    /** D717: Grid and TV room made every game again ~20 times a second while you only looked at them. */
    @Test fun atRestNothingIsRebuiltOverAndOver() {
        val over = steps(listOf(HomeLayout.GRID, HomeLayout.TV, HomeLayout.TILES, HomeLayout.SIDE, HomeLayout.SPOT, HomeLayout.CIRCUIT, HomeLayout.HERO_TILES, HomeLayout.LIBRARY, HomeLayout.MEMCARD, HomeLayout.SHOP, HomeLayout.POCKET_RIBBON), rest = true).filter { it.second > QUIET }
        org.junit.Assert.assertTrue("rebuilt in 1.6 s at rest: " + over.joinToString("\n") { "${it.second} ${it.third}" }, over.isEmpty())
    }

    /** What each home makes again for one step; [rest]: in 1.6 s without a press. */
    private fun steps(layouts: List<HomeLayout>, rest: Boolean = false): List<Triple<HomeLayout, Int, String>> {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val games = (1..60).map { Game("Game number $it", "PS2", it, SourceType.ROM, romPath = "/r/$it.iso") }
        val media = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val seen = HashMap<String, Int>(); var on = false
        Composer.setTracer(object : CompositionTracer {
            override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) { seen.merge(info.substringBefore(" (") + "@" + info.substringAfterLast('(').substringBefore(')'), 1, Int::plus) }
            override fun traceEventEnd() {}
            override fun isTraceInProgress() = on
        })
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val st = LauncherUiState(games = games, focusedIndex = focus, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = layout))
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) { Home(st, actions) } } }
        }
        val rows = mutableListOf<Triple<HomeLayout, Int, String>>()
        val times = if (rest) 1 else 5
        for (l in layouts) {
            compose.runOnUiThread { layout = l; focus = 20 }; frames(if (rest) 120 else 50); seen.clear(); on = true
            // (At rest: pictures are loaded on other threads in real time, later on a busy machine, and each is made once as it comes in.
            // So it looks again, up to 12 times 1.6 s, until one look is quiet; what never stops is in every one of them and fails.
            // Each look's count is kept in build/quiet842.txt.)
            if (rest) {
                val looks = mutableListOf<Int>()
                do { if (looks.isNotEmpty()) Thread.sleep(100); seen.clear(); frames(100); looks += seen.filterKeys { "shelf.launcher" in it }.values.sum() } while (looks.last() > QUIET && looks.size < 12)
                java.io.File("build/quiet842.txt").appendText("$l $looks\n")
            } else repeat(5) { compose.runOnUiThread { focus++ }; frames(40) }
            on = false; val own = seen.filterKeys { "shelf.launcher" in it }
            rows += Triple(l, own.values.sum() / times, own.entries.sortedByDescending { it.value }.take(9).joinToString("  ") { "${it.key.substringAfterLast("launcher.").substringBefore('@').removePrefix("ui.")}(${it.key.substringAfter('@')})=${it.value / times}" }.let { "$l: ${seen.values.sum() / times} all, $it" })
        }
        Composer.setTracer(null)
        return rows
    }
}
