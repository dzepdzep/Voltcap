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
        assertTrue("Game shelf", Regex("""hidden = wrapShapePending\(cover, g\.platform\),\s*title = gameDisplayName\(g\.name\)\)""").containsMatchIn(src("ShelfHome.kt")))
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
        assertEquals(2, WIN_ACH_REST_LINES)
        val one = Regex("""WinFullText\(d,[^\n]*maxLines = 1,""")
        val pages = ui.listFiles { f -> f.name.startsWith("WinPages") && f.name.endsWith(".kt") }!!.sortedBy { it.name }
        val left = pages.filter { it.name != "WinPagesTerm.kt" && one.containsMatchIn(it.readText()) }.map { it.name } // (the terminal prints one line per entry)
        assertTrue("a description on one line that ends at the panel's edge (D614): $left", left.isEmpty())
        assertTrue("the pages use the shared number", pages.count { "maxLines = winAchRestLines()" in it.readText() } >= 30)
        // 835b (CI, AchFirstRowRoboTest - 529r): the second line only where the list has the room for a two-line row whole; the
        // smallest handheld at the largest text (640 x 427 dp, x1.3 at density 1.15) has lists 71 to 106 px high - one line there.
        for (room in listOf(71, 79, 85, 86, 87, 106)) assertEquals("a list $room px high at x1.3", 1, winAchRestLinesFor(room, 1.15f, 1.3f))
        assertEquals(2, winAchRestLinesFor(134, 1.15f, 1.3f)); assertEquals(2, winAchRestLinesFor(104, 1f, 1f)); assertEquals(1, winAchRestLinesFor(103, 1f, 1f))
        assertEquals("a list with no limit", 2, winAchRestLinesFor(Int.MAX_VALUE, 2.75f, 1.3f))
        val kit = src("NativePageKit.kt")
        assertTrue("the list's room is known before its rows are built", "ctl.room = if (c.hasBoundedHeight) c.maxHeight else Int.MAX_VALUE" in kit)
    }

    @Test fun theSideMenusLongestEntryKeepsOneLine() {
        val s = src("SettingsDialog.kt")
        val nav = s.substring(s.indexOf("private fun NavItem("))
        val call = nav.substring(nav.indexOf("FitText("), nav.indexOf("Update 202: a dot on"))
        assertTrue("the entry's name is fitted", "entry.label" in call && "minSize = SETTINGS_NAV_MIN_SP.sp" in call && "maxLines = 1" in call)
        assertTrue("it stays readable", SETTINGS_NAV_MIN_SP >= 12f)
    }

    @Test fun circuitLabelsFitTheirStrip() {
        // room for three letters: 10 dp on screen at every text size (10 sp at the default one, as before)
        assertEquals(10f, circuitLabelSp(30f, 3, 1f), 0.001f)
        assertEquals(10f, circuitLabelSp(30f, 3, 1.3f) * 1.3f, 0.001f)
        // a narrow chip: smaller, and it fits
        val sp = circuitLabelSp(14f, 3, 1f)
        assertTrue("fits", sp * 0.62f * 3 <= 14f + 0.001f && sp < 10f)
        // no room for a readable label: none
        assertEquals(0f, circuitLabelSp(8f, 3, 1.3f), 0f)
        assertEquals(0f, circuitLabelSp(-3f, 2, 1f), 0f)
        val c = src("StyleCircuit.kt")
        assertTrue("the board draws with it", "fontSize = labelSp.sp" in c && "labels && labelSp > 0f" in c)
        // (it stood beside the chip, where the next chip on that side covered it)
        assertTrue("printed between the chip and the line", ".size(chipW / 2f, lead)" in c && "xNow() + chipW + 3.dp" !in c)
    }

    @Test fun theCratesTrackListMeasuresAWholeRow() {
        val s = src("WinScenesMore.kt")
        assertTrue("the row is measured with its padding (the view ends on a whole row)",
            "Row((if (i == 0) Modifier.onSizeChanged { rowH = it.height } else Modifier).fillMaxWidth().padding(vertical = 2.dp))" in s)
        assertTrue("not inside it", "padding(vertical = 2.dp).then(if (i == 0) Modifier.onSizeChanged { rowH" !in s)
    }
}
