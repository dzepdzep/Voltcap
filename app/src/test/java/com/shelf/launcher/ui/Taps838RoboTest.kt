package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.Profiles
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
 * Update 838 (D689, QA rule R29): a tap acts on what is on the screen now. The touch handlers kept the game, the category or the "this is
 * the one you're on" of the moment they started: Play started another game, a tap on the game in the middle did nothing.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-mdpi")
class Taps838RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var layout by mutableStateOf(HomeLayout.CINEMA)
    private var focus by mutableIntStateOf(0)
    private var filter by mutableStateOf<String?>(null)
    private val did = ArrayList<Pair<String, Any?>>()
    private val games = (1..9).map { Game("Game number $it", listOf("PS1", "SNES", "N64")[it % 3], 1, SourceType.ROM, romPath = "/r/$it.rom") }

    @org.junit.After fun leave() { CoverFlight.headRight = null; BoxNav.pull = null; BoxNav.flipped = null; GamePopup.game = null }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun home() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val actions = StyleActions(
            select = { did += "select" to it }, open = { did += "open" to null }, play = { did += "play" to it }, category = { did += "category" to it },
            achievements = { did += "achievements" to it }, options = { did += "options" to it }, sync = { did += "sync" to it }, needPhysical = {}, needMedia = {}
        )
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val shown = if (filter == null) games else games.filter { it.platform == filter }
            val st = LauncherUiState(games = games, platformFilter = filter, focusedIndex = focus.coerceAtMost(shown.lastIndex), physicalMedia = games.associate { it.stableKey to emptyList() },
                appearance = AppearanceSettings().copy(homeLayout = layout), raProgress = games.associate { it.stableKey to com.shelf.launcher.data.RaGameProgress(10, 100, 8, 80) })
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().padding(top = 34.dp)) {
                StyleHome(layout, st, emptyMap(), emptyList(), actions)
            } } }
        }
    }

    private fun tap(at: Offset) { compose.onAllNodes(isRoot()).onFirst().performTouchInput { click(at) }; frames(2) }

    private fun texts(): List<Pair<Rect, String>> {
        val out = ArrayList<Pair<Rect, String>>()
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            val r = mutableListOf<TextLayoutResult>(); s.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
            r.firstOrNull()?.let { out += s.boundsInRoot to it.layoutInput.text.text }
            s.children.forEach(::walk)
        }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    private fun showLayout(l: HomeLayout) {
        compose.runOnUiThread { BoxNav.pull = null; BoxNav.flipped = null; GamePopup.game = null; StyleNav.reset(); focus = 0; layout = l }; frames(50)
    }

    /** Every place of a home is tapped after moving two games on: what a tap does belongs to the game that is there now. */
    private fun walk(l: HomeLayout): List<String> {
        val wrong = LinkedHashSet<String>()
        showLayout(l)
        for (to in 1..2) { compose.runOnUiThread { focus = to }; frames(30) }
        val now = games[focus]
        var opens = 0
        for (y in 0 until 10) for (x in 0 until 16) {
            did.clear()
            tap(Offset(853f * (x + 0.5f) / 16f, 480f * (y + 0.5f) / 10f))
            for ((what, arg) in did.toList()) when (what) {
                "open" -> opens++
                // (Selecting the game you're on already: the tap was meant to open it.)
                "select" -> if (arg == focus) wrong += "$l: a tap at ${x},${y} selects the game it is on, again"
                "category" -> Unit
                else -> if (arg == games[0] && arg != now) wrong += "$l: $what at $x,$y is for ${(arg as Game).name}, on ${now.name}"
            }
        }
        println("$l: $opens opens")
        if (opens == 0 && l !in elsewhere) wrong += "$l: no tap opens the game you're on"
        return wrong.toList()
    }

    /** Homes [StyleHome] doesn't draw, and the ones that stand on another page first. */
    private val elsewhere = setOf(HomeLayout.TILES, HomeLayout.HERO, HomeLayout.GRID, HomeLayout.TV, HomeLayout.CUBE, HomeLayout.BOX, HomeLayout.BLADES)

    private fun check(all: List<HomeLayout>) {
        layout = all.first(); home(); frames(30)
        val wrong = all.flatMap(::walk)
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test fun tapsAreForTheGameThatIsThere() = check(listOf(HomeLayout.CINEMA, HomeLayout.ARCTIC, HomeLayout.CASEFLOW, HomeLayout.CIRCUIT))

    @Test fun everyHome() { assumeTrue(System.getenv("VOLTCAP_TAPS") != null); check(HomeLayout.pickable.filter { it != HomeLayout.CLASSIC }) }

    /** Bubble home's LiveArea: Start is for the game whose page it is. */
    @Test fun liveAreaStartsItsOwnGame() {
        layout = HomeLayout.BUBBLES; home(); frames(50)
        compose.runOnUiThread { bubblesOpenLive() }; frames(60)
        compose.runOnUiThread { focus = 2 }; frames(40)
        val (r, _) = texts().first { it.second in listOf("Start", "START", "Continue", "CONTINUE", "Play") }
        did.clear(); tap(r.center)
        compose.runOnUiThread { bubblesBack() }
        assertEquals(listOf<Pair<String, Any?>>("play" to games[2]), did.filter { it.first == "play" })
    }

    /** Arctic's rail: a second tap goes to the console it says, counted from the one you're on now. */
    @Test fun arcticRailCountsFromWhereYouAre() {
        layout = HomeLayout.ARCTIC; home(); frames(50)
        fun tapConsole(p: String): Int {
            compose.runOnUiThread { ArcticNav.nav = true }; frames(40)
            val name = com.shelf.launcher.data.ConsoleNames.display(p)
            val t = texts(); val (r, _) = t.filter { it.second == name }.minByOrNull { it.first.left } ?: error("no $name in ${t.map { it.second }}")
            did.clear(); tap(r.center); frames(10)
            return did.first { it.first == "category" }.second as Int
        }
        val stops = styleStops(LauncherUiState(games = games), TitleOptions()).first.map { it.platform }
        assertEquals(stops.indexOf("N64") - stops.indexOf(null), tapConsole("N64"))
        compose.runOnUiThread { filter = "N64" }; frames(40)
        assertEquals(stops.indexOf("SNES") - stops.indexOf("N64"), tapConsole("SNES"))
    }

    /** A profile locked since the screen came up asks for its PIN by touch too. */
    @Test fun aLockedProfileAsksItsPin() {
        var list by mutableStateOf(listOf(Profiles.Profile(0, "One"), Profiles.Profile(1, "Two")))
        val picked = ArrayList<Int>()
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { ProfileSelectScreen(list, 0, listOf(null, null), null, false, { picked += it }, {}) } }
        frames(60)
        compose.runOnUiThread { list = list.map { if (it.id == 1) it.copy(pinHash = "x") else it } }
        frames(10)
        compose.onAllNodes(androidx.compose.ui.test.hasText("Two"), useUnmergedTree = true).onFirst().performTouchInput { click() }
        frames(60)
        assertEquals("opened without its PIN", emptyList<Int>(), picked)
        compose.onAllNodes(androidx.compose.ui.test.hasText("Two's PIN"), useUnmergedTree = true).onFirst().assertExists()
    }

    /** The mixer's speaker mutes and brings back, tap after tap. */
    @Test fun theMixersSpeakerGoesBothWays() {
        var v by mutableIntStateOf(80)
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize()) { VolumeBar(v, 20, {}, onToggle = if (v == 0) ({ v = 80 }) else ({ v = 0 })) } } }
        compose.waitForIdle()
        for (want in listOf(0, 80, 0)) {
            compose.onNode(androidx.compose.ui.test.hasContentDescription(if (want == 0) "Mute" else "Unmute"), useUnmergedTree = true).performTouchInput { click() }
            compose.waitForIdle(); assertEquals(want, v)
        }
    }
}
