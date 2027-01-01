package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SecondMusicLayout
import com.shelf.launcher.data.SecondPage
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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

/** 847: what the AYN Thor found in qa-846-21596cd (D650, D653, D654). CLOUD (Robolectric), not hardware evidence. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h516dp-land-xhdpi")
internal class ThorFixes847RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() {
        Features.warmUiStores(); StyleArtFailed.clear(); compose.mainClock.autoAdvance = false
        // (848: other tests leave "Missing artwork" on "As designed" and the art greyed behind them - this one is about the app as it comes)
        Features.missingArt.value = Features.missingArt.default; SecondDim.artGrey.floatValue = 0f
    }
    @org.junit.After fun putBack() { StyleArtFailed.clear(); Features.secondLook.value = Features.secondLook.default }

    private fun second(page: SecondPage, info: SecondHomeGame) {
        Features.secondLook.value = Features.SecondLook.SHOWCASE
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            ShelfLauncherTheme(appearance = AppearanceSettings()) { Box(Modifier.size(600.dp, 500.dp)) {
            SecondScreenHome(
                info = info, page = page, onPage = {}, nowPlaying = null,
                onPlayPause = {}, onNext = {}, onPrevious = {}, onSeek = {}, videoSound = false, onNeedMetadata = {}, onNeedVideo = {}, showDock = false, dockApps = emptyList(),
                allApps = emptyList(), onLaunchApp = {}, onDockChange = {}, onOpenSettings = {}, options = SecondScreenOptions(musicLayout = SecondMusicLayout.STAGE)
            )
        } } }
        frames(20); repeat(20) { Thread.sleep(15); frames(2) }
    }

    /** D653: the Lyrics stage (the default music page) with nothing playing: the record, not one faint line in an empty page. */
    @Test fun theStageAtRestHasTheRecord() {
        second(SecondPage.MUSIC, SecondHomeGame(null, null, null, null, null, null, null, null, false, null, emptyList()))
        assertEquals("the heading beside the record", 1, compose.onAllNodes(hasText("Nothing playing")).fetchSemanticsNodes().size)
        assertEquals("the one line of before", 0, compose.onAllNodes(hasText("Nothing playing. Start", substring = true)).fetchSemanticsNodes().size)
    }

    /** D654: a game whose pictures can't be loaded: its console's colour and picture, not a name on plain black. */
    @Test fun aGameWhosePicturesFailIsNotBlack() {
        val gone = "file:///nowhere/a.png"
        for (u in listOf(gone, "$gone?w", "$gone?l")) StyleArtFailed.note(u)
        second(SecondPage.ART, SecondHomeGame(Game("Chrono Trigger", "SNES", 1, SourceType.ROM, romPath = "/r/c.sfc"), gone, null, "$gone?w", null, null, null, null, false, null, emptyList(), logoUrl = "$gone?l"))
        assertTrue("its name", compose.onAllNodes(hasText("Chrono Trigger")).fetchSemanticsNodes().isNotEmpty())
        val b = hardwareShot(host!!); var dark = 0; var n = 0
        for (y in b.height / 5 until b.height * 4 / 5 step 7) for (x in 40 until b.width - 40 step 7) { val p = b.getPixel(x, y); n++
            if (maxOf((p shr 16) and 255, (p shr 8) and 255, p and 255) < 24) dark++ }
        assertTrue("$dark of $n points are black", dark < n / 2)
    }

    /** 848, D655: the Volt look's badges: a trophy's plate where the badge can't be loaded, not a hole. */
    @Test fun aBadgeThatFailsIsATrophy() {
        val url = "https://a.test/badge848.png"
        fun plate(): Int { frames(6); val b = hardwareShot(host!!); return b.getPixel(6, b.height / 2) }
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            ShelfLauncherTheme(appearance = AppearanceSettings()) { Box(Modifier.size(96.dp)) { BadgeOrSign(url, 96.dp) } } }
        frames(3)
        compose.runOnUiThread { StyleArtFailed.note(url) }
        assertTrue("the plate behind the trophy", android.graphics.Color.alpha(plate()) > 0)
        val src = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map { java.io.File(it) }.first { it.exists() }
        for (f in listOf("SecondScreenVolt.kt", "CompanionHub.kt", "SecondScreenHome.kt")) assertFalse("$f shows a bare badge",
            Regex("AsyncImage\\(\\s*(model = )?(a\\.badgeName|RaBadges)").containsMatchIn(java.io.File(src, f).readText()))
    }

    /** D650: a logo that is known but can't be loaded gives way to the game's name. */
    @Test fun aLogoThatFailsGivesWayToTheName() {
        var tell: (() -> Unit)? = null; var pictures = 0
        compose.setContent { LogoElseName("https://a.test/847.png", { _, failed -> pictures++; tell = failed }) { androidx.compose.material3.Text("Chrono Trigger") } }
        frames(3); assertTrue(compose.onAllNodes(hasText("Chrono Trigger")).fetchSemanticsNodes().isEmpty())
        compose.runOnUiThread { tell!!() }; frames(3)
        assertEquals(1, compose.onAllNodes(hasText("Chrono Trigger")).fetchSemanticsNodes().size)
        val src = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map { java.io.File(it) }.first { it.exists() }
        assertFalse("a window still shows nothing for a logo that fails", java.io.File(src, "WinScenesHomes2.kt").readText().contains("ctx.logo?.let { SlotImage"))
    }
}
