package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
import java.io.File
import java.time.Duration

/**
 * 835, third pass (owner, 31 Dec: "use favorite and fix the rest too") - what the whole-UI review had left for the owner:
 *  - D610: one spelling on screen, "Favorite" (the other still finds the settings in the search);
 *  - D611: a console case without a cover - none found, or its link failed - shows the game's name in its window;
 *  - D613: Arctic hub with the clock on its rail - the status bar leaves its own out (the time read twice);
 *  - D614: a closed achievement row's description takes two lines in the game windows before it slides;
 *  - D615: "Updates & downloads" keeps one line in the Settings side menu;
 *  - D616: Circuit board's silkscreen labels fit the gap between chips (never half behind the next chip);
 *  - D617: Record crate's game window - the track list ends on a whole row.
 * CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class Rest835RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); StyleArtFailed.clear() }

    private val ui: File = listOf("src/main", "app/src/main").map { File("$it/java/com/shelf/launcher/ui") }.first { it.exists() }
    private fun src(name: String) = File(ui, name).readText()
    private fun settle() = repeat(40) {
        Thread.sleep(15)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
    }

    @Test fun oneSpellingOnScreen() {
        val quoted = Regex("\"(?:[^\"\\\\]|\\\\.)*\"")
        val left = ArrayList<String>()
        File(ui, "..").walkTopDown().filter { it.name.endsWith(".kt") && it.name != "ThemeShaders.kt" }.forEach { f ->
            f.readLines().forEachIndexed { i, line ->
                if ("avourite" !in line || line.trimStart().let { it.startsWith("//") || it.startsWith("*") || it.startsWith("/*") }) return@forEachIndexed
                // (the old spelling may stand in brackets after a setting's real name - only the Settings search reads it)
                quoted.findAll(line).map { it.value }.filter { "avourite" in it && !Regex("\\(favourites?\\)\"$").containsMatchIn(it) }
                    .forEach { left += "${f.name}:${i + 1} $it" }
            }
        }
        assertTrue("\"Favourite\" on screen (D610 - the app writes \"Favorite\"):\n" + left.joinToString("\n"), left.isEmpty())
        val index = SettingsIndex.all.map { it.label }
        assertTrue("the star's setting under its name", "Favorite star" in index)
        assertTrue("typing the other spelling still finds it", index.any { "favourite" in it.lowercase() && it.startsWith("Favorite star") })
    }

    @Test fun aCaseWithoutACoverShowsTheGamesName() {
        assumeTrue("the console's case template is in the build", MediaCovers.used("PS1") != null)
        val dead = "file:///nowhere/835/case_dead.png"
        StyleArtFailed.note(dead)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                Box(Modifier.size(400.dp, 240.dp)) {
                    CoverCase(MediaCovers.used("PS1")!!, null, CaseArtPlaceholder, Modifier.size(150.dp, 200.dp), title = "Vagrant Story")
                    CoverCase(MediaCovers.used("PS1")!!, dead, CaseArtPlaceholder, Modifier.padding(start = 200.dp).size(150.dp, 200.dp), title = "Tomba")
                }
            }
        }
        settle()
        assertEquals("no cover: its name in the case's window", 1, compose.onAllNodesWithText("Vagrant Story", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals("a cover whose link failed: its name too", 1, compose.onAllNodesWithText("Tomba", useUnmergedTree = true).fetchSemanticsNodes().size)
        // (every layout's case comes through these three)
        assertTrue("CaseArt", "caseModifier = caseModifier, title = title)" in src("RealMedia.kt"))
        assertTrue("the shared case card", Regex("""hidden = wrapShapePending\(cover, g\.platform\),\s*title = gameDisplayName\(g\.name\)\)""").containsMatchIn(src("Carousel.kt")))
        // (935: the shelf writes the name itself since 829 - its cover is one that loads, or none)
        assertTrue("Game shelf", "if (cover == null && g.appPackage == null) BoxWithConstraints(" in src("ShelfHome.kt"))
    }

    @Test fun arcticShowsOneClock() {
        val games = listOf("Chrono Trigger", "Pikmin").mapIndexed { i, n -> Game(n, listOf("SNES", "GC")[i], 1, SourceType.ROM, romPath = "/r/835c_$i.rom") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var layout by mutableStateOf(HomeLayout.DASH)
        val was = Features.arClock.value
        compose.mainClock.autoAdvance = false
        try {
            Features.arClock.value = true
            compose.setContent {
                Box(Modifier.size(640.dp, 427.dp)) {
                    com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                        androidx.compose.runtime.key(layout) {
                            StyleHome(layout, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout)),
                                emptyMap(), emptyList(), actions, modifier = Modifier.fillMaxSize().padding(top = 34.dp))
                        }
                    }
                }
            }
            settle()
            val before = OwnClock.count
            layout = HomeLayout.ARCTIC; settle()
            assertEquals("the rail's clock tells the status bar to leave its own out", before + 1, OwnClock.count)
            Features.arClock.value = false; settle()
            assertEquals("the rail's clock off: the status bar's is back", before, OwnClock.count)
        } finally { Features.arClock.value = was }
    }

    @Test fun aClosedAchievementRowHasTwoLinesForItsDescription() {
        val one = Regex("""WinFullText\(d,[^\n]*maxLines = 1,""")
        val pages = ui.listFiles { f -> f.name.startsWith("WinPages") && f.name.endsWith(".kt") }!!.sortedBy { it.name }
        val left = pages.filter { it.name != "WinPagesTerm.kt" && one.containsMatchIn(it.readText()) }.map { it.name } // (the terminal prints one line per entry)
        assertTrue("a description on one line that ends at the panel's edge (D614): $left", left.isEmpty())
        // 935: the words of a row come through WinRowText (two lines, more where a page asks for it) ...
        assertTrue("the pages use the shared row text", pages.count { "WinRowText(" in it.readText() } >= 30)
        // ... and a list with no room for such a row keeps one line, so the first achievement is whole (AchFirstRowRoboTest): the room in sp
        for (room in listOf(47, 60, 70, 120)) assertTrue("a list $room sp high", rowsLow(room, 11f))
        for (room in listOf(121, 134, Int.MAX_VALUE)) assertFalse("a list $room sp high", rowsLow(room, 11f))
        assertTrue("a wide pixel face in a narrow list needs more", rowsLow(150, 11f, wide = true, width = 200))
        assertFalse(rowsLow(150, 11f, wide = true, width = 400))
        assertTrue("the list's room is known before its rows are built", "ctl.room = if (c.hasBoundedHeight)" in src("NativePageKit.kt"))
    }

    @Test fun theSideMenusLongestEntryKeepsOneLine() {
        val s = src("SettingsDialog.kt")
        val nav = s.substring(s.indexOf("private fun NavItem("))
        val call = nav.substring(nav.indexOf("FitText("), nav.indexOf("Update 202: a dot on"))
        assertTrue("the entry's name is fitted", "entry.label" in call && "minSize = SETTINGS_NAV_MIN_SP.sp" in call && "maxLines = 1" in call)
        assertTrue("it stays readable", SETTINGS_NAV_MIN_SP >= 12f)
    }

    /** 935: printed at the chip's trace in dp, so the text size never grows them into the next chip (it stood beside the chip, half under the next). */
    @Test fun circuitLabelsFitTheirStrip() {
        val c = src("StyleCircuit.kt")
        assertTrue("one size at every text size", "9.dp.toSp()" in c && "11.dp.toSp()" in c)
        assertTrue("at the trace", "(xNow() + chipW / 2 + 4.dp).roundToPx()" in c && "xNow() + chipW + 3.dp" !in c)
    }

    @Test fun theCratesTrackListMeasuresAWholeRow() {
        val s = src("WinScenesMore.kt")
        assertTrue("the row is measured with its padding (the view ends on a whole row)",
            "then(if (i == 0) Modifier.onSizeChanged { rowH = it.height } else Modifier).padding(vertical = 2.dp)" in s)
        assertTrue("not inside it", "padding(vertical = 2.dp).then(if (i == 0) Modifier.onSizeChanged { rowH" !in s)
    }
}
