package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
 * 842: what the review of the lower-screen companions (838 - 840) found, seen on the screen itself. Each of these failed on 840's
 * code. CLOUD (Robolectric), not a second screen and not hardware evidence. The pure halves of it: [LowerFixes842Test].
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class LowerFixes842RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private val games = (1..12).map { Game("Game %02d".format(it), "SNES", 1, SourceType.ROM, romPath = "/r/$it.sfc") }
    private var layout by mutableStateOf<HomeLayout?>(null)
    private var state by mutableStateOf(LauncherUiState(games = games))
    private val log = ArrayList<String>()
    private val asked = ArrayList<String>()

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @org.junit.After fun putBack() { SecondPad.leave(); SecondScreenShown.value = false }

    private fun show(l: HomeLayout, focus: Int = 0, more: LauncherUiState.() -> LauncherUiState = { this }) {
        state = LauncherUiState(games = games, focusedIndex = focus, appearance = AppearanceSettings(homeLayout = l)).more()
        if (layout == null) {
            compose.mainClock.autoAdvance = false
            layout = l
            compose.setContent {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(553.dp, 482.dp)) {
                    CompositionLocalProvider(LocalOnSecondScreen provides true) {
                        com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
                            val st = state
                            LowerHalfScreen(StyleCtx(st, st.visibleGames, st.focusedIndex, emptyMap(), emptyList(), actions(),
                                st.appearance.cardArtFor(st.appearance.homeLayout), true, listOf(StyleStop(null, null, "All", null)), 0, "All"))
                        }
                    }
                } }
            }
        }
        layout = l; frames(6)
    }
    private fun actions() = StyleActions(
        select = { log += "select $it" }, open = { log += "open" }, play = { log += "play" }, category = {},
        achievements = { log += "achievements" }, favorite = {}, needPhysical = {}, needMedia = {},
        needAchievements = { asked += "achievements ${it.name}" }, needMetadata = { asked += "story ${it.name}" }
    )
    private fun words(n: SemanticsNode) = (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() + " " +
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()).trim()
    private fun texts() = compose.onAllNodes(SemanticsMatcher("text") { words(it).isNotEmpty() }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString(" | ") { words(it) }.lowercase()
    private fun tap(label: String) {
        val nodes = compose.onAllNodes(SemanticsMatcher(label) { it.config.getOrNull(SemanticsProperties.Role) == Role.Button &&
            it.config.getOrNull(SemanticsProperties.ContentDescription)?.any { d -> d.equals(label, ignoreCase = true) } == true }, useUnmergedTree = true)
        assertTrue("no key '$label' in ${texts()}", nodes.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty())
        nodes[0].performTouchInput { click() }; frames(6)
    }
    private val scrolls = SemanticsMatcher("scrolls") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null }
    private fun scrolled() = compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().first().config[SemanticsProperties.VerticalScrollAxisRange].value()

    private fun story(name: String) = GameMetadata(name, (1..60).joinToString(" ") { "$name, sentence $it of a long story." }, 2001, null, null, emptyList(), null, null, null, null)
    private fun steam(id: Int, earned: Boolean) =
        RaAchievementDetail(-id, "Steam $id", "Do it", null, null, null, if (earned) "2026-01-01 10:00:00" else null, null, unlockPercent = 10f * id, displayOrder = id)

    /** D619: a direction held through the games asks the servers for the one you stop on, not for every one you pass. */
    @Test fun onlyTheGameYouRestOnIsAskedAbout() {
        for (l in listOf(HomeLayout.CRATE, HomeLayout.POCKET, HomeLayout.CARDS, HomeLayout.ARCTIC, HomeLayout.COVERDETAILS, HomeLayout.MAGAZINE)) {
            show(l, 0); frames(40); asked.clear()
            for (i in 1..9) show(l, i) // (6 frames, about 0.1 s, on each)
            frames(40)
            assertTrue("$l asked for something: $asked", asked.isNotEmpty())
            assertEquals("$l: only the game you stopped on", setOf(games[9].name), asked.map { it.substringAfter(' ') }.toSet())
        }
    }

    /** D620: the next game's story starts at its top, not where the last one had been scrolled to. */
    @Test fun aNewStoryStartsAtItsTop() {
        for (l in listOf(HomeLayout.CRATE, HomeLayout.MAGAZINE)) {
            val meta: LauncherUiState.() -> LauncherUiState = { copy(metadata = games.associate { it.stableKey to story(it.name) }) }
            show(l, 0, meta)
            compose.onAllNodes(scrolls, useUnmergedTree = true)[0].performTouchInput { swipeUp() }; frames(60)
            assertTrue("$l: it scrolls", scrolled() > 20f)
            show(l, 1, meta); frames(10)
            assertTrue("$l: the next game's story", "game 02, sentence 1 " in texts())
            assertEquals("$l: from its top", 0f, scrolled(), 0f)
        }
    }

    /** D621: a Steam achievement has no points: nothing is written in their place. */
    @Test fun aSteamAchievementHasNoPointsToShow() {
        val list: LauncherUiState.() -> LauncherUiState = { copy(raAchievementDetails = mapOf(games[0].stableKey to listOf(steam(1, true), steam(2, false), steam(3, false)))) }
        show(HomeLayout.CRATE, 0, list); tap("Side B: track list")
        assertTrue(texts(), "steam 2" in texts()); assertFalse(texts(), "null" in texts())
        show(HomeLayout.ARCTIC, 0, list)
        assertTrue(texts(), "next to earn" in texts() && "steam 3" in texts()); assertFalse(texts(), "null" in texts() || "worth" in texts())
        show(HomeLayout.POCKET, 0, list); assertFalse(texts(), "null" in texts())
    }

    /** D622: 3 of 40 earned and the list not here yet is not "every achievement earned", nor "none known". */
    @Test fun aListThatIsNotHereYetIsNotAFinishedOne() {
        val known: LauncherUiState.() -> LauncherUiState = { copy(raProgress = mapOf(games[0].stableKey to RaGameProgress(NumPossibleAchievements = 40, NumAchieved = 3))) }
        show(HomeLayout.ARCTIC, 0, known)
        assertTrue(texts(), "3 of 40" in texts()); assertFalse(texts(), "every achievement here is earned" in texts())
        show(HomeLayout.ARCTIC, 0) { known().copy(raAchievementDetailsLoading = setOf(games[0].stableKey)) }
        assertTrue(texts(), "loading the achievements" in texts())
        show(HomeLayout.CARDS, 0, known); assertFalse(texts(), "no achievement cards for this game" in texts())
        show(HomeLayout.CRATE, 0, known); if ("sleeve" in texts()) tap("Side B: track list")
        assertFalse(texts(), "no achievements are known" in texts())
        // all of them earned IS known without the list
        show(HomeLayout.ARCTIC, 0) { copy(raProgress = mapOf(games[0].stableKey to RaGameProgress(NumPossibleAchievements = 40, NumAchieved = 40))) }
        assertTrue(texts(), "every achievement here is earned" in texts())
    }

    /** D626: Live tiles' lower screen - white words on the theme's orange read 4.5 to 1 (it was 2 to 1), the small ones 3.5. */
    @Test fun theLiveTilesPlateIsDeepEnoughForItsWords() {
        var look: LowerLook? = null; var host: android.view.View? = null
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            look = lowerLookFor(HomeLayout.LIVE, resumed = false)
            Box(Modifier.size(40.dp).drawBehind { drawRect(look!!.panel) })
        } }
        compose.waitForIdle()
        val plate = androidx.compose.ui.graphics.Color(hardwareShot(host!!).getPixel(20, 20))
        assertTrue("white on $plate", com.shelf.launcher.ui.theme.contrastRatio(look!!.ink, plate) >= 5.4f)
        assertTrue("small words on $plate", com.shelf.launcher.ui.theme.contrastRatio(look!!.muted.compositeOver(plate), plate) >= 4.5f)
    }

    /** D625: a tap on "One hour in" reads about the game; only "Start this game once" starts it. */
    @Test fun onlyTheFirstQuestStartsTheGame() {
        show(HomeLayout.POCKET, 0) { copy(lastPlayedAt = mapOf(games[0].stableKey to 5L), playtime = mapOf(games[0].stableKey to 60_000L)) }
        log.clear(); tap("Quest: One hour in"); assertEquals(listOf("open"), log.toList())
        show(HomeLayout.POCKET, 1); log.clear(); tap("Quest: First steps"); assertEquals(listOf("play"), log.toList())
    }

    /** 842: "Windows follow the home layout" is on for everyone since 841 - on the layouts that wear the theme it must read in EVERY theme. */
    @Test fun theWindowsOfTheThemesOwnLayoutsReadInEveryTheme() {
        var theme by mutableStateOf(AppTheme.entries.first()); var l by mutableStateOf(HomeLayout.CLASSIC)
        var t: ChannelWindowTokens? = null
        compose.mainClock.autoAdvance = false
        Features.windowsFollowLayout.value = true
        try {
            compose.setContent { androidx.compose.runtime.key(theme, l) { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = theme) {
                MotionPrefs.layout = l; t = rememberWindowTokens(WindowLook.Style.LAYOUT); Box(Modifier.size(4.dp))
            } } }
            val bad = ArrayList<String>()
            for (x in AppTheme.entries) for (y in listOf(HomeLayout.CLASSIC, HomeLayout.GRID, HomeLayout.TV, HomeLayout.TILES, HomeLayout.HUB)) {
                MotionPrefs.layout = y; theme = x; l = y; frames(3)
                val c = t!!.colors
                fun need(what: String, a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color, min: Float) {
                    val r = com.shelf.launcher.ui.theme.contrastRatio(a, b); if (r < min - 0.05f) bad += "$x on $y: $what ${"%.2f".format(r)} (needs $min)"
                }
                need("writing", c.textPrimary, c.surface, 7f); need("writing on a raised panel", c.textPrimary, c.surfaceRaised, 4.5f)
                need("small writing", c.textMuted, c.surface, 4.5f); need("small writing on a raised panel", c.textMuted, c.surfaceRaised, 4.5f)
                need("writing behind", c.textPrimary, c.background, 4.5f); need("accent", c.accent, c.surface, 3f); need("words on the accent", t!!.onAccent, c.accent, 4.5f)
            }
            assertTrue("${bad.size}: " + bad.take(40).joinToString("\n"), bad.isEmpty())
        } finally { Features.windowsFollowLayout.value = Features.windowsFollowLayout.default; MotionPrefs.layout = HomeLayout.CLASSIC }
    }
}
