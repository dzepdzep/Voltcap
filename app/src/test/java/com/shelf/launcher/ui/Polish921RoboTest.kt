package com.shelf.launcher.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.PlayStatus
import com.shelf.launcher.data.SortMode
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Update 921: icons instead of plain lists, and an empty page's own button to the setting it needs. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-xhdpi")
class Polish921RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @After fun tidy() { SettingsGo.to = null }

    @Test fun everyHomePartHasItsOwnPicture() {
        for (l in HomeLayout.values()) for ((id, label) in overlayChoices(l))
            assertTrue("$label ($id) has only the stand-in icon", homePartIcon(id) != homePartIcon("no such part"))
        // (with its layout in front of it, as the Elements list has it)
        assertEquals(homePartIcon(HomeWidgets.NEWS), homePartIcon(HomeWidgets.overlayId(HomeLayout.CUSTOM, HomeWidgets.NEWS)))
    }

    @Test fun sortAndStatusIconsAreAllDifferent() {
        assertEquals(SortMode.values().size, SortMode.values().map { sortIcon(it).name }.toSet().size)
        assertEquals(PlayStatus.values().size, PlayStatus.values().map { statusIcon(it).name }.toSet().size)
    }

    @Test fun theStatTilesKnowTheirLabels() {
        for (l in listOf("All time", "Daily streak", "Games played", "Mastered", "Finished this month", "Beaten", "Unlocks", "Games", "Sessions", "Best streak", "Finished"))
            assertNotNull(l, statIcon(l))
    }

    /** The places the buttons go to are in the settings (a renamed setting would only open the section). */
    @Test fun theButtonsKnowTheirSettings() {
        for (l in listOf("RetroAchievements", "Steam achievements", "RomM (download games from your RomM server)"))
            assertEquals(l, "Accounts", settingsPlace("Accounts", l)?.section)
    }

    @Test fun achievementsWithoutAnAccountGoToTheAccount() {
        var closed = 0
        compose.setContent { ShelfLauncherTheme { AchievementsHub(emptyList(), emptyMap(), emptyList(), false, {}, {}, { closed++ }) } }
        compose.onNodeWithText("Connect RetroAchievements").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals(1, closed)
        assertEquals("Accounts" to "RetroAchievements", SettingsGo.to)
    }

    @Test fun rommWithoutAServerGoesToItsSettings() {
        var closed = 0
        compose.setContent { ShelfLauncherTheme { RommBrowser({ closed++ }, {}) } }
        compose.onNodeWithText("Set up RomM").assertIsDisplayed().performClick()
        compose.waitForIdle()
        assertEquals(1, closed)
        assertEquals("Accounts", SettingsGo.to?.first)
    }
}
