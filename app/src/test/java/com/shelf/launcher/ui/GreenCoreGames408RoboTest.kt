package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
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
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 799 (D408 - S1 / S2 re-run 2 on ca32d9a, Green core GAMES page at x1.3 on the KONKR and the RP Classic: 'SELECTED TITL',
 * 'PLAYSTA' / 'OTHER A', 'DETAI', and the header's 'ALL' clipped - the path shared the free room half and half with the spacer
 * before the keys). The page at KONKR (640 x 427 dp) and RP Classic (620 x 540 dp) size, x1.0 and x1.3: the panel's label, the
 * console's name (or its standard short name), Play / Details and the header's category are whole - not cut, not sliding; no
 * name broken inside a word.
 * CLOUD RENDER - the device stills (sb2run extra, GREENCORE) are the final word.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class GreenCoreGames408RoboTest(private val device: String, private val big: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} big={1}")
        fun cases(): List<Array<Any>> = listOf("KONKR", "RPC").flatMap { d -> listOf(false, true).map { arrayOf<Any>(d, it) } }
        /** The panel's label, the console, the keys, and the header's category - "ALL" where only the short form fits, else the
         *  whole path "GAMES · ALL" (FullTextOrShort). */
        val MUST_BE_WHOLE = listOf("SELECTED TITLE", "PLAYSTATION 2", "PS2", "PLAY", "DETAILS", "ALL", "GAMES · ALL")
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); GreenCoreNav.gamesFromSystems = false; GreenCoreNav.page = GreenCoreNav.Page.GAMES }
    @org.junit.After fun reset() { GreenCoreNav.page = GreenCoreNav.Page.MENU }

    @Test fun gamesPageTextsAreWhole() {
        val names = listOf("Pokemon Silver", "QA Case PS3", "Shadow Of The Colossus", "Sonic The Hedgehog", "Super Mario 3D Land", "Super Mario 64")
        val plats = listOf("GBC", "PS3", "PS2", "MD", "3DS", "N64")
        val games = names.mapIndexed { i, n -> Game(n, plats[i], 1, SourceType.ROM, romPath = "/r/$i.bin") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val (w, h) = if (device == "KONKR") 640.dp to 427.dp else 620.dp to 540.dp
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    Box(Modifier.size(if (big) w / 1.15f else w, if (big) h / 1.15f else h)) {
                        StyleHome(HomeLayout.GREENCORE, LauncherUiState(games = games, focusedIndex = 2, platformFilter = null,
                            appearance = AppearanceSettings(homeLayout = HomeLayout.GREENCORE, loopRow = false)), emptyMap(), emptyList(), actions)
                    }
                }
            }
        }
        repeat(60) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
        assertEquals("the GAMES page is shown", GreenCoreNav.Page.GAMES, GreenCoreNav.page)
        val nodes = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
            .fetchSemanticsNodes()
        val found = mutableListOf<String>()
        val seenWhole = mutableSetOf<String>()
        for (n in nodes) {
            val rs = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(rs)
            val r = rs.firstOrNull() ?: continue
            val t = r.layoutInput.text.text
            val slides = n.config.getOrNull(QaClip.Slides) == true
            if (brokenWord(r)) found += "'$t' broken inside a word"
            // (whole = its glyphs inside its box, no line dropped, nothing cut by a parent, not sliding - the H16 survey's measures;
            // a plain Text's own hasVisualOverflow reads true whenever it is narrower than its paragraph, so it is not used)
            val inkW = inkedWidth((0 until r.lineCount).map { r.getLineLeft(it) }, (0 until r.lineCount).map { r.getLineRight(it) })
            val cut = cutAtEdge(inkW, r.size.width, r.multiParagraph.height, r.size.height, r.multiParagraph.didExceedMaxLines)
            val clip = clipFindingOf(n)
            if (t in MUST_BE_WHOLE && !slides && !cut && clip == null) seenWhole += t
            if (t in MUST_BE_WHOLE && System.getenv("VOLTCAP_GC408_DEBUG") != null)
                println("GC408DBG $device big=$big '$t' slides=$slides cut=$cut clip=$clip inkW=$inkW size=${r.size} at ${n.boundsInRoot}")
        }
        val header = listOf("ALL", "GAMES · ALL")
        val console = listOf("PLAYSTATION 2", "PS2") // (800: the console's standard short name where the full one doesn't fit - 779's rule)
        for (t in MUST_BE_WHOLE - header - console) if (t !in seenWhole) found += "'$t' not shown whole (cut or sliding)"
        if (console.none { it in seenWhole }) found += "the panel's console not shown whole ('PLAYSTATION 2' / 'PS2')"
        if (header.none { it in seenWhole }) found += "the header's category not shown whole ('GAMES · ALL' / 'ALL')"
        found.distinct().forEach { println("GC408 $device big=$big $it") }
        assertTrue("$device big=$big:\n" + found.distinct().joinToString("\n"), found.isEmpty())
    }

    /** 802 (D408 - RP Classic x1.3, 801 re-run: on the Game Boy category the header read 'GAME BOY' sliding in 86 of 172 px - the
     *  path shared the free room 50 / 50 with the spacer before the keys; 'ALL' fitted in its half). A longer category's header whole. */
    @Test fun aLongerCategoryHeaderIsWhole() {
        val games = listOf(Game("Tetris", "GB", 1, SourceType.ROM, romPath = "/r/t.gb"), Game("Kirby's Dream Land", "GB", 1, SourceType.ROM, romPath = "/r/k.gb"))
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val (w, h) = if (device == "KONKR") 640.dp to 427.dp else 620.dp to 540.dp
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    Box(Modifier.size(if (big) w / 1.15f else w, if (big) h / 1.15f else h)) {
                        StyleHome(HomeLayout.GREENCORE, LauncherUiState(games = games, focusedIndex = 0, platformFilter = "GB",
                            appearance = AppearanceSettings(homeLayout = HomeLayout.GREENCORE, loopRow = false)), emptyMap(), emptyList(), actions)
                    }
                }
            }
        }
        repeat(60) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
        val nodes = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
            .fetchSemanticsNodes()
        val texts = mutableMapOf<String, Boolean>()
        for (n in nodes) {
            val rs = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(rs)
            val r = rs.firstOrNull() ?: continue
            val t = r.layoutInput.text.text.uppercase()
            if ("GAME BOY" !in t || n.boundsInRoot.top > 60f) continue // the header only (the panel / rows name the console too)
            val inkW = inkedWidth((0 until r.lineCount).map { r.getLineLeft(it) }, (0 until r.lineCount).map { r.getLineRight(it) })
            val cut = cutAtEdge(inkW, r.size.width, r.multiParagraph.height, r.size.height, r.multiParagraph.didExceedMaxLines)
            texts[t] = n.config.getOrNull(QaClip.Slides) != true && !cut && clipFindingOf(n) == null
        }
        println("GC408H $device big=$big $texts")
        assertTrue("$device big=$big: the header's category 'GAME BOY' not whole: $texts", texts.values.any { it })
    }
}
