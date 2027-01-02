package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createComposeRule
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

/** 949 (D1040): the soft blur behind the games is for the game's own picture; the console drawn for a game without one stays sharp. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h300dp-land-mdpi", sdk = [34])
class SoftRow949RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    /** How many pixels the hard edge in the middle of the picture takes from dark to light. */
    private fun edge(picture: Boolean): Int {
        var view: android.view.View? = null
        compose.mainClock.autoAdvance = false
        val half: @androidx.compose.runtime.Composable () -> Unit = {
            Canvas(Modifier.fillMaxSize()) { drawRect(Color.Black); drawRect(Color.White, Offset(size.width / 2, 0f), Size(size.width / 2, size.height)) }
        }
        compose.setContent { view = LocalView.current; half(); SoftRowBlur(Rect(0f, 100f, 400f, 300f), 60, liteBlur = false, picture = picture) { half() } }
        repeat(30) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        }
        val b = hardwareShot(view!!)
        val row = (0 until b.width).map { android.graphics.Color.red(b.getPixel(it, 220)) }
        val lo = row.first(); val hi = row.last()
        assertTrue("there is an edge: $lo..$hi", hi - lo > 60)
        return row.count { it > lo + (hi - lo) * 0.1f && it < hi - (hi - lo) * 0.1f }
    }

    @Test fun aGamesOwnPictureIsSoft() { val e = edge(true); assertTrue("soft over $e px", e >= 8) }
    @Test fun theDrawnConsoleStaysSharp() { val e = edge(false); assertTrue("sharp, $e px", e <= 2) }
}
