package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.ShelfTheme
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

/** 883 (D857-D860): in the light theme (Lobby) the windows' writing is dark on light, and light where a window is always dark. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi", shadows = [AllFiles848::class])
internal class Fix883RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var surface = Color.Unspecified
    @org.junit.After fun putBack() { Features.windowsFollowLayout.value = Features.windowsFollowLayout.default }

    private fun show(theme: AppTheme, content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
        Features.warmUiStores(); TestHooks.previewOnly = true
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme(appTheme = theme) {
            surface = ShelfTheme.colors.surface
            Box(Modifier.fillMaxSize().background(ShelfTheme.background)) { content() }
        } }
        repeat(30) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
    }
    private fun ink(t: String): Color = TextContrast883.inkOf(compose.onAllNodesWithText(t, useUnmergedTree = true).onFirst().fetchSemanticsNode())!!.second
    private fun reads(t: String, ground: Color) {
        val i = ink(t); val r = TextContrast883.ratio(i.compositeOver(ground), ground)
        assertTrue("\"$t\" $i on $ground = $r", r >= 4.0)
    }

    @Test fun theSyncWindowReads() {
        show(AppTheme.LOBBY) { SaveSyncDialog("k", "Star Harbour", null, {}, {}, {}, {}) }
        reads("Not synced yet", surface)
    }
    @Test fun theControlsCardReads() {
        show(AppTheme.LOBBY) { ControlsHelpCard() }
        reads("Controls", surface)
    }
    @Test fun theCategoryTitleReads() {
        show(AppTheme.LOBBY) { CategoryScreen(emptyList(), 0, {}) }
        reads("Choose a category", surface)
    }
    @Test fun whoIsPlayingsButtonReads() {
        show(AppTheme.LOBBY) { WhoIsPlayingScreen(listOf("One", "Two"), 0, {}, {}) }
        reads("Skip", Color(0xFF15181E))
    }
    /** A dark theme keeps its white writing exactly (935: with windows in their own look; one that follows the layout writes in the layout's ink, below). */
    @Test fun aDarkThemeStaysAsItWas() {
        Features.windowsFollowLayout.value = false
        show(AppTheme.EMBER) { ControlsHelpCard(); SaveSyncDialog("k", "Star Harbour", null, {}, {}, {}, {}) }
        assertEquals(Color.White, ink("Controls")); assertEquals(Color.White, ink("Not synced yet"))
    }

    /** 935: a window that follows the layout on a dark theme: light writing that reads, too. */
    @Test fun aDarkWindowInTheLayoutsLookReads() {
        Features.windowsFollowLayout.value = true
        show(AppTheme.EMBER) { ControlsHelpCard(); SaveSyncDialog("k", "Star Harbour", null, {}, {}, {}, {}) }
        assertTrue(ink("Controls").luminance() > 0.8f); reads("Controls", surface); reads("Not synced yet", surface)
    }

    /** Every interface style's panel keeps the light theme's writing readable; a dark theme's panels are shaded as before. */
    @Test fun lightPanelsStayLight() {
        val light = AppTheme.LOBBY.colors; val dark = AppTheme.EMBER.colors
        listOf(0.18f, 0.2f, 0.38f, 0.55f).forEach { k ->
            val g = panelDeeper(light.surfaceRaised, k)
            assertTrue("$k ${TextContrast883.ratio(light.textPrimary, g)}", TextContrast883.ratio(light.textPrimary, g) >= 4.5)
            assertEquals(lerpColor(dark.surfaceRaised, Color.Black, k), panelDeeper(dark.surfaceRaised, k))
        }
    }
}
