package com.shelf.launcher.ui

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Update 919 (D969): Game shelf's pulled-out case doesn't stay an empty box while the look-up of its scans hangs (slow or no internet). */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w640dp-h480dp-land-hdpi")
class ShelfWait919RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val front = Features.caseConsoleFront.value
    @After fun back() { Features.caseConsoleFront.value = front }

    @Test fun theGameShowsWhenTheLookUpHangs() {
        Features.caseConsoleFront.value = false
        compose.mainClock.autoAdvance = false
        val g = Game("Sample Game", "SNES", 1, SourceType.ROM, romPath = "/r/1.sfc")
        compose.setContent { ShelfLauncherTheme(appTheme = AppTheme.EMBER) { PulledOutCase(g, null, null, false, Modifier.size(300.dp, 220.dp), waitForCase = true) } }
        fun shows() = compose.onAllNodesWithText("Sample Game", substring = true).fetchSemanticsNodes().isNotEmpty()
        fun run(ms: Long) = repeat((ms / 16).toInt()) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
        }
        run(600); assertFalse("a quick answer still finds the plain case (151)", shows())
        run(1200); assertTrue("the game stands there, not an empty box", shows())
    }
}
