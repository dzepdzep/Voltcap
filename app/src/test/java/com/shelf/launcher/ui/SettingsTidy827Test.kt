package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 827 (owner: "settings need a lot of polishing", "tidied up in the right categories"). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class SettingsTidy827Test {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val src = File("src/main/java/com/shelf/launcher/ui").listFiles()!!.filter { it.extension == "kt" && it.name != "SettingsIndex.kt" && it.name != "ThemeShaders.kt" }.associate { it.name to it.readText() }
    private fun count(what: String) = src.values.sumOf { it.split(what).size - 1 }

    @Test fun oneSettingHasOneHome() {
        for (t in listOf("Cover light", "Charge gauge battery", "Game header", "In-game Quick menu"))
            assertEquals("'$t' as a switch", 1, src.values.sumOf { Regex("(title = |Icons\\.Filled\\.\\w+, )\"" + Regex.escape(t) + "\"").findAll(it).count() })
        assertEquals("the switch only for Steam games is a choice under Achievement views", 0, count("title = \"Badge wall\""))
    }

    /** Search and R1's hold go where the setting really is. */
    @Test fun searchKnowsTheNewPlaces() {
        fun at(label: String) = SettingsIndex.all.filter { it.label == label }.map { listOf(it.section, it.subpage, it.foldKey) }.distinct()
        assertTrue("A Steam game's achievements: ${at("A Steam game's achievements")}", at("A Steam game's achievements") == listOf(listOf("Achievements", "Achievement views", null)))
        assertTrue("Steam on the Achievements page", SettingsIndex.all.any { it.section == "Achievements" && it.subpage == ACH_SOURCES && "Steam" in it.label })
        for ((l, section) in listOf("Home app" to "Device", "In-game Quick menu" to "Overlay", "Cover light" to "Game look", "Charge gauge battery" to "Home", "Phone remote" to "Controls"))
            assertEquals(l, setOf(section), at(l).map { it[0] }.toSet())
        // Every section and page search opens is there.
        assertTrue(SettingsIndex.all.all { it.section in SETTINGS_CATEGORY_NAMES })
        val all = src.values.joinToString("\n")
        val missing = SettingsIndex.all.mapNotNull { it.subpage }.distinct().filter { it != ACH_SOURCES && "CollapsibleSection(\"$it\"" !in all }
        assertTrue("pages search opens that no longer exist: $missing", missing.isEmpty())
    }

    /** 837 (D645): "ROM folders", "RetroAchievements" and 60 more were nowhere in the search. Every row of the settings pages is. */
    @Test fun searchFindsEveryRow() {
        val known = SettingsIndex.all.map { it.label.lowercase() }.toSet()
        val rows = Regex("""\b(?:SwitchRow|ActionCard|ConnectionCard)\((?:[^"()]|\([^()]*\)){0,120}?"([^"$]{3,60})"""")
        val missing = rows.findAll(src.getValue("SettingsDialog.kt")).map { it.groupValues[1] }.distinct().filter { it.lowercase() !in known }.toList()
        assertTrue("rows the settings search doesn't know (add them to SettingsIndex): $missing", missing.isEmpty())
    }

    /** A tick comes from another font with a taller line: that chip stood taller than its neighbours. */
    @Test fun chipsInARowAreEquallyTall() {
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Row { for (t in listOf("Title", "✓ Title", "★ Favorites", "▶ Preview")) Chip(t) { } } } }
        val h = compose.onAllNodes(hasClickAction()).let { n -> (0 until 4).map { n[it].getUnclippedBoundsInRoot().run { bottom - top } } }
        // (a pixel for rounding; it was 4-5 dp)
        assertTrue("$h", h.max().value - h.min().value <= 1.01f)
    }

    @Test fun aPagesNameIsNotRepeatedUnderIt() {
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { CompositionLocalProvider(LocalPageTitle provides "Music player") {
            androidx.compose.foundation.layout.Column { Text("page"); SectionLabel("Music player"); ChoiceLabel("Music player", bottom = androidx.compose.ui.unit.Dp(4f)); SettingsHeading("Music player"); SectionLabel("Position") }
        } } }
        compose.onAllNodesWithText("Music player", ignoreCase = true).fetchSemanticsNodes().let { assertEquals(0, it.size) }
        assertEquals(1, compose.onAllNodesWithText("Position").fetchSemanticsNodes().size)
    }
}
