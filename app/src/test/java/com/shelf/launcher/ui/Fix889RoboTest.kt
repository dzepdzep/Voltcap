package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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

/** 889: a finger moves the games in every home layout. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class Fix889RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @org.junit.Before fun start() { Features.warmUiStores(); TestHooks.previewOnly = true }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private val games = (0 until 40).map { Game("Game number $it", "SNES", 1 + it % 5, SourceType.ROM, romPath = "/r/$it.sfc") }
    private var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 10, appearance = AppearanceSettings(homeLayout = HomeLayout.BAR, loopRow = false)))
    private var steps = 0
    private val go = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = { steps += it }, achievements = {}, needPhysical = {}, needMedia = {})

    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.runtime.key(state.appearance.homeLayout) { Box(Modifier.fillMaxSize().testTag("home")) { StyleHome(state.appearance.homeLayout, state, emptyMap(), emptyList(), go) } } }
    }
    private fun on(l: HomeLayout, focus: Int, loop: Boolean = false, n: Int = games.size) {
        compose.runOnUiThread { state = state.copy(games = games.take(n), focusedIndex = focus, appearance = state.appearance.copy(homeLayout = l, loopRow = loop)); steps = 0 }; frames(12)
    }
    private fun swipe(dx: Float, dy: Float, at: Offset = Offset(400f, 230f)) {
        compose.onNodeWithTag("home").performTouchInput { down(at); repeat(8) { moveBy(Offset(dx / 8, dy / 8)) }; up() }; frames(12)
    }

    /** Every layout with a row, a page or a list of games answers a finger. */
    @Test fun everyHomeTakesASwipe() {
        show()
        val still = sortedSetOf<String>()
        for (l in HomeLayout.entries.filter { it.styleHome && it != HomeLayout.CUBE && homeSwipeOf(it) != HomeSwipe.NONE }) {
            on(l, 10)
            if (l == HomeLayout.CROSS) swipe(0f, -100f) else swipe(-100f, 0f)
            val a = state.focusedIndex
            if (l == HomeLayout.CROSS) swipe(0f, 100f) else swipe(100f, 0f)
            val b = state.focusedIndex
            println("889 $l 10 -> $a -> $b")
            if (a <= 10 || b >= a) still += "$l 10 -> $a -> $b"
        }
        assertEquals(emptySet<String>(), still)
    }

    /** 891 (D893, Flip 2): Dashboard with few games (its row had nothing to scroll and took the finger all the same), Pocket classic's pages, Cube menu. */
    @Test fun theThreeThatStoodStill() {
        show()
        for (p in listOf(Offset(400f, 200f), Offset(400f, 340f))) { on(HomeLayout.DASH, 1, n = 3); swipe(-100f, 0f, p); println("891 DASH $p 1 -> ${state.focusedIndex} " + compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange), useUnmergedTree = true).fetchSemanticsNodes().map { n -> n.boundsInRoot.toString() + n.config[androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange].let { " ${it.value()} of ${it.maxValue()}" } }); assertEquals("$p", 2, state.focusedIndex); swipe(100f, 0f, p); assertEquals("$p", 1, state.focusedIndex) }
        PocketNav.page = PocketNav.Page.HOME; on(HomeLayout.POCKET_CLASSIC, 10)
        for (p in listOf(Offset(400f, 230f), Offset(300f, 300f))) { val a = state.focusedIndex; swipe(-100f, 0f, p); println("891 POCKET $p $a -> ${state.focusedIndex}"); assertTrue("$p", state.focusedIndex > a) }
        PocketNav.page = PocketNav.Page.GAMES; PocketNav.cursor = 3; frames(6); swipe(-240f, 0f); assertEquals("one page a swipe", 18, PocketNav.cursor); swipe(100f, 0f); assertEquals(3, PocketNav.cursor)
        PocketNav.page = PocketNav.Page.HOME
        val look = Features.cubeLook.state.value
        try {
            for (hub in listOf(true, false)) {
                Features.cubeLook.state.value = if (hub) Features.CubeLook.HUB else Features.CubeLook.entries.first { it != Features.CubeLook.HUB }
                CubeHub.section = 0; CubeNav.page = CubeNav.Page.LIBRARY; on(HomeLayout.BAR, 10); on(HomeLayout.CUBE, 10)
                swipe(-100f, 0f); val a = state.focusedIndex; swipe(100f, 0f, Offset(300f, 230f)); println("891 CUBE hub=$hub 10 -> $a -> ${state.focusedIndex}")
                assertTrue("hub=$hub $a", a > 10); assertTrue(state.focusedIndex < a)
            }
            // The big cube: a swipe beside it turns it, up tips it to its bottom face; the game stays.
            CubeNav.page = CubeNav.Page.HOME; CubeNav.tip = 0; on(HomeLayout.BAR, 10); on(HomeLayout.CUBE, 10); val r = CubeNav.ring
            swipe(-100f, 0f, Offset(600f, 60f)); println("891 CUBE ring $r -> ${CubeNav.ring}, homeOn ${CubeNav.homeOn}"); assertTrue("${CubeNav.ring}", CubeNav.ring > r); assertEquals(10, state.focusedIndex)
        } finally { Features.cubeLook.state.value = look; CubeNav.page = CubeNav.Page.HOME }
    }

    /** 892 (D896, Flip 2): Pocket classic: a short flick on the game card is one game, there as below it. */
    @Test fun aShortFlickOnPocketClassicsCard() {
        show(); PocketNav.page = PocketNav.Page.HOME; on(HomeLayout.POCKET_CLASSIC, 10)
        val words = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .map { n -> n.config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text } to n.boundsInRoot }
        println("892 POCKET words $words")
        val card = words.first { it.first.contains("number", ignoreCase = true) }.second.center
        for ((dx, to) in listOf(-40f to 11, 40f to 10)) { swipe(dx, 0f, card); println("892 POCKET card $card $dx -> ${state.focusedIndex}"); assertEquals("$dx", to, state.focusedIndex) }
        val a = state.focusedIndex; swipe(-200f, 0f, card); assertTrue("a long one goes several: ${state.focusedIndex}", state.focusedIndex >= a + 2)
    }

    /** 892 (D895, Flip 2): the Cube menu counts what a category opens, not every installed app ("Other apps, 22 games", and empty). */
    @Test fun theCubeCountsWhatItOpens() {
        val apps = (0 until 22).map { Game("App $it", "App", it, SourceType.APP, packageName = "x.app$it") }
        val look = Features.cubeLook.state.value
        show()
        fun said() = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config[androidx.compose.ui.semantics.SemanticsProperties.Text].map { it.text } }
        try {
            for (hub in listOf(false, true)) {
                Features.cubeLook.state.value = if (hub) Features.CubeLook.HUB else Features.CubeLook.entries.first { it != Features.CubeLook.HUB }
                on(HomeLayout.BAR, 0); compose.runOnUiThread { state = state.copy(games = games.take(3) + apps, platformFilter = "SNES") }
                CubeHub.section = if (hub) 1 else 0; CubeNav.page = CubeNav.Page.HOME; CubeNav.tip = 0
                compose.runOnUiThread { state = state.copy(appearance = state.appearance.copy(homeLayout = HomeLayout.CUBE)) }; frames(30)
                val seen = sortedSetOf<String>(); var others = false
                repeat(8) {
                    val t = said(); if (t.any { it.contains("Other apps") }) others = true
                    seen += t.filter { it.contains(Regex("\\d+ (game|app)")) }
                    compose.runOnUiThread { if (hub) CubeHub.sysFocus++ else CubeNav.ring++ }; frames(20)
                }
                println("892 CUBE hub=$hub others=$others $seen"); assertTrue("hub=$hub: Other apps came by", others)
                assertEquals("hub=$hub", emptyList<String>(), seen.filter { it.contains("22") || it.contains("25") })
                assertTrue("hub=$hub $seen", seen.any { it.contains("3 games") })
            }
        } finally { Features.cubeLook.state.value = look; CubeNav.page = CubeNav.Page.HOME; CubeHub.section = 0 }
    }

    /** What the homes without this swipe do with one (a list for the notes, no verdict). */
    @Test fun theOthers() {
        show()
        val none = HomeLayout.entries.filter { it.styleHome && homeSwipeOf(it) == HomeSwipe.NONE }.filter { l ->
            var any = false
            for ((x, y) in listOf(-140f to 0f, 0f to -140f)) for (p in listOf(Offset(400f, 230f), Offset(300f, 380f), Offset(320f, 120f))) { on(l, 10); swipe(x, y, p); if (state.focusedIndex != 10 || steps != 0) any = true }
            !any
        }
        println("889 no answer to a finger: $none")
    }

    /** Endless: round the end, the way you swipe; off: it stops there. */
    @Test fun theEndOfTheRow() {
        show()
        on(HomeLayout.BAR, 39); swipe(-100f, 0f); assertEquals(39, state.focusedIndex)
        on(HomeLayout.BAR, 39, loop = true); val w = StyleLoop.walked; swipe(-100f, 0f); assertEquals(0, state.focusedIndex); assertEquals(w + 1, StyleLoop.walked)
        on(HomeLayout.CROSS, 5); swipe(-100f, 0f); assertEquals("sideways: the next category", 1, steps); assertEquals(5, state.focusedIndex)
    }

    /** A tap still selects, and a small wobble of the finger is a tap. */
    @Test fun aTapIsATap() {
        show()
        for (l in listOf(HomeLayout.SPOT, HomeLayout.BAR)) {
            on(l, 10)
            val got = listOf(370f, 350f, 330f).flatMap { x -> (40..300 step 20).map { y -> Offset(x, y.toFloat()) } }.firstNotNullOfOrNull { p ->
                compose.onNodeWithTag("home").performTouchInput { down(p); moveBy(Offset(3f, 1f)); up() }; frames(12)
                state.focusedIndex.takeIf { it != 10 }
            }
            println("889 $l tap -> $got"); assertTrue("$l: a tile further along, not the next one as a swipe would: $got", got != null && got in 12..16)
        }
    }

    /** The two-screen homes with a grid: in the panel with the games, a row / a column at a time, there and back. */
    @Test fun theTwinGrids() {
        show()
        on(HomeLayout.TWIN_ICONS, 10); swipe(0f, -100f, Offset(320f, 380f)); val a = state.focusedIndex; swipe(0f, 100f, Offset(320f, 340f))
        println("889 TWIN_ICONS 10 -> $a -> ${state.focusedIndex}"); assertEquals(10 + TwinNav.cols, a); assertEquals(10, state.focusedIndex)
        on(HomeLayout.TWIN_SHOWCASE, 10); swipe(-100f, 0f, Offset(400f, 380f)); val b = state.focusedIndex; swipe(100f, 0f, Offset(300f, 380f))
        println("889 TWIN_SHOWCASE 10 -> $b -> ${state.focusedIndex}"); assertEquals(10 + TwinShowNav.rows, b); assertEquals(10, state.focusedIndex)
    }

    /** One quick swipe, all in one frame: as many games as the finger went, and the row's own count agrees. */
    @Test fun aQuickSwipeLosesNoGame() {
        show(); on(HomeLayout.BAR, 10); val w = StyleLoop.walked
        compose.onNodeWithTag("home").performTouchInput { down(Offset(500f, 230f)); moveBy(Offset(-30f, 0f), 0L); moveBy(Offset(-210f, 0f), 0L); up() }; frames(12)
        println("889 quick 10 -> ${state.focusedIndex}, walked ${StyleLoop.walked - w}")
        assertTrue("${state.focusedIndex}", state.focusedIndex >= 13); assertEquals(state.focusedIndex - 10, StyleLoop.walked - w)
    }

    /** Endless in the grids: from the last page / column round to the first, and the page slides on that way. */
    @Test fun pagesGoRound() {
        show()
        on(HomeLayout.CHAN, 39, loop = true); val t = StyleLoop.tick; swipe(-100f, 0f); println("889 chan 39 -> ${state.focusedIndex}")
        assertTrue("${state.focusedIndex}", state.focusedIndex < 12); assertEquals(t + 1, StyleLoop.tick); assertEquals(1, StyleLoop.step)
        on(HomeLayout.LIVE, 39, loop = true); swipe(-100f, 0f); println("889 live 39 -> ${state.focusedIndex}"); assertTrue("${state.focusedIndex}", state.focusedIndex < 10)
    }

    @Test fun whereASwipeGoes() {
        assertEquals(6 to false, swipeTo(5, 10, 1, 1, false)); assertEquals(null, swipeTo(9, 10, 1, 1, false)); assertEquals(0 to true, swipeTo(9, 10, 1, 1, true)); assertEquals(9 to true, swipeTo(0, 10, -1, 1, true))
        // Pages of 12, 30 games: the same tile a page on; the last page is shorter; round to the first / last page.
        assertEquals(15 to false, swipeTo(3, 30, 1, 12, false)); assertEquals(29 to false, swipeTo(20, 30, 1, 12, false)); assertEquals(null, swipeTo(25, 30, 1, 12, false))
        assertEquals(1 to true, swipeTo(25, 30, 1, 12, true)); assertEquals(29 to true, swipeTo(8, 30, -1, 12, true)); assertEquals(null, swipeTo(3, 8, 1, 12, true))
    }
}
