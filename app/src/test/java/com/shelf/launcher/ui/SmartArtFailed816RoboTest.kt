package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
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
import java.io.File
import java.time.Duration

/**
 * 816-art (RP Classic HW-34, Tiles under Automatic): a cover-only game whose cover failed to load stayed a black square - SmartArt
 * kept its well up for good. A failed picture is no picture: SmartArt shows its caller's noArt; Tiles takes the console's plate and
 * the name (StyleArtFailed). Fails on 7e13c9d (noArt never shown, onError never called by Tiles). CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
internal class SmartArtFailed816RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); StyleArtFailed.clear() }

    @Test fun aPictureThatFailsShowsTheCallersNoArt() {
        var errors = 0
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                Box(Modifier.size(160.dp, 160.dp)) {
                    SmartArt("file:///nowhere/816/cover.png", "Golden Sun", Modifier.size(160.dp, 160.dp), tile = true,
                        noArt = { m -> Box(m.testTag("noart")) }, onError = { errors++ })
                }
            }
        }
        repeat(60) {
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        }
        compose.waitForIdle()
        assertEquals("the caller's no-art look after the load failed", 1,
            compose.onAllNodes(androidx.compose.ui.test.hasTestTag("noart"), useUnmergedTree = true).fetchSemanticsNodes().size)
        assertTrue("the caller still hears about it", errors >= 1)
    }

    @Test fun tilesSendsAFailedCoverToItsPlate() {
        val src = listOf(File("src/main/java/com/shelf/launcher/ui/TileHome.kt"), File("app/src/main/java/com/shelf/launcher/ui/TileHome.kt"))
            .first { it.exists() }.readText()
        assertTrue(src.contains("val coverFailed = ArtFallback.automatic() && coverUrl != null && url == coverUrl && StyleArtFailed.has(coverUrl)"))
        assertTrue(src.contains(Regex("""tile = true,[^}]*onError = \{ StyleArtFailed\.note\(coverUrl\) \}\)""")))
        assertTrue(src.contains("} else if (request != null && !coverFailed) {"))
    }
}
