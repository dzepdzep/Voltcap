package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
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

/** 836: every layout's game window at the Flip 2's size: a game never played says so once, a console is named once on its plate, and it opens on Play. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
internal class Windows836RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private val fresh = Game("Probe Quest", "My Own Console", 1, SourceType.ROM, romPath = "/r/p.bin")

    private fun texts() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
        .filter { it.boundsInRoot.width > 1f && it.boundsInRoot.height > 1f }.sortedWith(compareBy({ it.boundsInRoot.top }, { it.boundsInRoot.left }))
        .map { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }

    private fun windows(layouts: List<HomeLayout>, wait: Int, look: (HomeLayout) -> Unit) {
        val before = Features.winScenes.state.value; Features.winScenes.state.value = true
        val shown = androidx.compose.runtime.mutableStateOf<HomeLayout?>(null)
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { shown.value?.let { l -> androidx.compose.runtime.key(l) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(l, fresh, LauncherUiState(physicalMedia = mapOf(fresh.stableKey to emptyList())), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } } } }
            for (l in layouts) { shown.value = l; frames(wait); look(l); shown.value = null; frames(20) }
        } finally { Features.winScenes.state.value = before }
    }

    /** D619: "Played  Never played", "TIME NEVER PLAYED" - on one line, or as a label and its value. */
    @Test fun neverPlayedIsSaidOnce() {
        val bad = mutableListOf<String>()
        windows(HomeLayout.values().toList(), 60) { l ->
            val t = texts()
            t.filter { Regex("(played|time)[\\s:]+never played", RegexOption.IGNORE_CASE).containsMatchIn(it) }.forEach { bad += "$l: $it" }
            t.forEachIndexed { i, s -> if (s.trim().lowercase() in LABELS && t.drop(i + 1).take(3).any { it.trim().equals("never played", ignoreCase = true) }) bad += "$l: $s | Never played" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** D620: a console without a picture stands on its plate in letters; its name over them too read twice. The letters and the subtitle are left. */
    @Test fun ownConsoleIsNamedOnce() {
        val bad = mutableListOf<String>()
        windows(listOf(HomeLayout.CLASSIC, HomeLayout.GRID, HomeLayout.TILES, HomeLayout.CARDS, HomeLayout.CUBE, HomeLayout.TWIN_DESK, HomeLayout.ARCTIC, HomeLayout.MAGAZINE), 60) { l ->
            val n = texts().count { it.trim().equals("My Own Console", ignoreCase = true) }; if (n > 2) bad += "$l: $n times"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun wordsForPlayed() {
        assertEquals("Never", playedFact(null, false)); assertEquals("Under a minute", playedFact(0L, true)); assertEquals("9 h 5 min", playedFact(32_700_000L, true))
        assertEquals("0 min", playTimeFact(null, false)); assertEquals("Never played", playedWords(null, false)); assertEquals("Played 45 min", playedWords(2_700_000L, true))
        assertEquals("today", dayInLine("Today")); assertEquals("3 days ago", dayInLine("3 days ago")); assertEquals("Dec 1, 2026", dayInLine("Dec 1, 2026"))
        assertTrue(saysConsole("PlayStation", "PS1")); assertTrue(saysConsole("my own console", "My Own Console")); assertTrue(!saysConsole("Gran Turismo", "PS1")); assertTrue(!saysConsole(null, "PS1"))
    }

    private companion object { val LABELS = setOf("played", "time", "play time", "time played") }
}

/** 836: [Windows836RoboTest]'s focus part, set up as WinFocusRoboTest (mdpi, no native graphics - with them Robolectric's dialog window has no focus). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
internal class WindowsFocus836RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private val fresh = Game("Probe Quest", "PS1", 1, SourceType.ROM, romPath = "/r/p.bin")

    /** D621: Arctic's facts and Cinema's text that fit are no stop for the D-pad - the window opens on Play. (One window per test, as a home opens it.) */
    @Test fun arcticOpensOnPlay() = opensOnPlay(HomeLayout.ARCTIC)
    @Test fun cinemaOpensOnPlay() = opensOnPlay(HomeLayout.CINEMA)
    private fun opensOnPlay(l: HomeLayout) {
        val before = Features.winScenes.state.value; Features.winScenes.state.value = true
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { GameWindow(l, fresh, LauncherUiState(), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, options = listOf(WinOption("Probe option") {})) }
            frames(150)
            val f = compose.onAllNodes(isFocused()).fetchSemanticsNodes(atLeastOneRootRequired = false)
            assertEquals("$l: ${f.map { it.config.getOrNull(SemanticsProperties.Text) }}", 1, f.size)
            assertTrue("$l opened on something that does nothing", f[0].config.contains(SemanticsActions.OnClick))
            val stops = compose.onAllNodes(SemanticsMatcher("a stop without an action") { n -> n.config.contains(SemanticsProperties.Focused) && !n.config.contains(SemanticsActions.OnClick) })
                .fetchSemanticsNodes(atLeastOneRootRequired = false).filter { it.boundsInRoot.height > 60f && it.boundsInRoot.height < 700f }
            assertTrue("$l: ${stops.map { it.boundsInRoot }}", stops.isEmpty())
        } finally { Features.winScenes.state.value = before }
    }
}
