package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.NowPlaying
import com.shelf.launcher.data.SecondMusicLayout
import com.shelf.launcher.data.SecondPage
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.onDarkGround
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

/** 882 (D852-D856): on a Thor's lower screen and in the screensaver nothing stands on top of something else. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h516dp-land-xhdpi", shadows = [AllFiles848::class])
internal class Fix882RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val game = Game("Star Harbour", "GBA", 1, SourceType.ROM, romPath = "/r/1.rom")
    private val np = NowPlaying("Quiet Orbit", "Harbour Lights", "com.example.music", true, "Low Tide", null, 214_000L, 83_000L, 0L, 1f, true)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun show(scale: Int = 100, content: @androidx.compose.runtime.Composable () -> Unit) {
        Features.warmUiStores(); TestHooks.previewOnly = true
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme(appearance = AppearanceSettings(textScale = scale)) { Box(Modifier.fillMaxSize()) { content() } } }
        frames(60)
    }
    private fun second(page: SecondPage, options: SecondScreenOptions, scale: Int = 100) = show(scale) {
        Features.secondLook.value = Features.SecondLook.SHOWCASE
        SecondScreenHome(
            info = SecondHomeGame(game, null, null, null, null, null, null, null, false, null, emptyList(), emptyList(), logoUrl = null),
            page = page, onPage = {}, nowPlaying = np, onPlayPause = {}, onNext = {}, onPrevious = {}, onSeek = {}, videoSound = false,
            onNeedMetadata = {}, onNeedVideo = {}, showDock = true, dockApps = emptyList(), allApps = emptyList(), onLaunchApp = {}, onDockChange = {},
            onOpenSettings = {}, options = options
        )
    }
    private val SemanticsNodeInteraction.box: Rect get() = fetchSemanticsNode().boundsInRoot
    private fun text(t: String, part: Boolean = false) = compose.onNodeWithText(t, substring = part, useUnmergedTree = true).box
    private fun icon(d: String) = compose.onAllNodesWithContentDescription(d, useUnmergedTree = true).onFirst().box

    @Test fun theNameStandsAboveThePlayer() {
        second(SecondPage.ART, SecondScreenOptions(playerOverArt = true))
        val name = text("Star Harbour"); val card = text("PLAYING FROM", part = true)
        assertTrue("$name $card", name.bottom <= card.top)
    }

    @Test fun titleAndArtistStandTogether() {
        second(SecondPage.ART, SecondScreenOptions(playerOverArt = true))
        val title = text("Quiet Orbit"); val artist = text("Harbour Lights", part = true)
        assertTrue("$title $artist", artist.top - title.bottom < title.height * 0.5f)
    }

    private fun stageIsClear(scale: Int) {
        Features.stageStatus.value = Features.StageStatus.ALWAYS
        second(SecondPage.MUSIC, SecondScreenOptions(musicLayout = SecondMusicLayout.STAGE, musicLyrics = true), scale)
        val status = text("Effects", part = true)
        for (other in listOf(text("Quiet Orbit"), icon("Pause"), icon("Next song"), text("Turn on lyrics"), text("Lyrics are off", part = true)))
            assertFalse("$status over $other", status.overlaps(other))
        // the page beside its arrows
        assertTrue(icon("Previous page").right <= text("Quiet Orbit").left)
    }
    @Test fun theStatusStandsClearOfThePlayer() = stageIsClear(100)
    @Test fun theStatusStandsClearOfThePlayerInLargeText() = stageIsClear(130)

    @Test fun theSaversNameStandsBesideTheCover() {
        val name = "Star Harbour: The Long Night of the Forgotten Moon"
        show { ScreenSaver(listOf(ScreensaverSlide(name, "PlayStation", "/none/cover.png", null, coverOnly = true)), null, true, 0, {}) }
        val title = text(name); val cover = compose.onNodeWithContentDescription(name, useUnmergedTree = true).box
        assertFalse("$title $cover", title.overlaps(cover))
    }

    /** Square, portrait and landscape boxes on a Thor's lower screen, a 4:3 one, a Flip 2 and a wide phone. */
    @Test fun theNameKeepsClearOnEveryScreen() {
        for ((w, h) in listOf(620f to 516f, 640f to 480f, 853f to 480f, 960f to 432f)) for (a in listOf(0.7f, 1f, 1.4f)) {
            val box = WideCoverRules.placeBelow(w, h - 136f, a, 0.6f, 0f, 0f)
            assertTrue("$w x $h $a", 36f + saverNameRoom(w, h, a) <= box[0] - w * 0.03f)
            assertTrue("$w x $h $a", saverNameRoom(w, h, a) >= 150f)
        }
    }

    /** The ‹ › tabs: 30 dp wide, 2 dp from the edge. */
    @Test fun thePageStandsBesideItsArrows() { assertTrue(showcaseSide(true) >= SECOND_EDGE_TAB); assertEquals(12f, showcaseSide(false).value, 0f) }

    /** The Now playing widget keeps its three keys whole on the narrow board. */
    @Test fun theWidgetsKeysAreWhole() {
        for (w in listOf(200f, 240f, 261f, 300f, 420f)) for (z in listOf(WidgetSize.COMPACT, WidgetSize.NORMAL)) {
            val art = widgetArtSize(w, z); assertTrue(art >= 56f)
            if (w >= 224f) assertTrue("$w $z", w - art - (if (z == WidgetSize.COMPACT) 32f else 36f) >= 132f)
        }
    }

    /** Writing over a part that is always dark reads in every theme; a dark theme keeps its very own colours. */
    @Test fun everyThemeReadsOnADarkGround() {
        fun lum(c: androidx.compose.ui.graphics.Color) = androidx.core.graphics.ColorUtils.calculateLuminance(android.graphics.Color.argb(255, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt()))
        fun ratio(a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color): Double { val x = lum(a); val y = lum(b); return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05) }
        val glass = androidx.compose.ui.graphics.Color(0xFF1C1C1C); var light = 0
        for (t in com.shelf.launcher.ui.theme.AppTheme.entries) {
            val was = t.colors; val c = was.onDarkGround()
            if (lum(was.textPrimary) > 0.36) org.junit.Assert.assertSame("$t", was, c) else light++
            assertTrue("$t text", ratio(c.textPrimary, glass) >= 7.0)
            if (c !== was) { assertTrue("$t panel", ratio(c.textMuted, c.surfaceRaised) >= 4.5); assertTrue("$t accent", ratio(c.accent, glass) >= 3.0) }
        }
        assertTrue("at least Lobby is light", light >= 1)
    }

    @org.junit.After fun reset() {
        TestHooks.previewOnly = false; Features.secondLook.value = Features.SecondLook.SHOWCASE; Features.stageStatus.value = Features.StageStatus.AUTO
    }
}
