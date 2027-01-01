package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.contrastRatio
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

/** 846: what the AYN Thor found in qa-844-d93f33e (D648, D649). CLOUD (Robolectric). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ThorFixes846RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.Before fun warm() { Features.warmUiStores(); Features.windowsFollowLayout.value = true; compose.mainClock.autoAdvance = false }
    @org.junit.After fun putBack() { Features.windowsFollowLayout.value = Features.windowsFollowLayout.default; MotionPrefs.layout = HomeLayout.CLASSIC; if (SecondPad.active) SecondPad.leave(); SecondScreenShown.value = false }

    /** D649: Side panels, System status: the lit row's first word was pale on light green, 1.8 : 1. */
    @Test @Config(qualifiers = "w960dp-h540dp-land-mdpi") fun bothWordsOfALitStatusRowRead() {
        val layout = HomeLayout.PANELS; MotionPrefs.layout = layout
        val games = (1..6).map { Game("Game %02d".format(it), "SNES", 1, SourceType.ROM, romPath = "/r/$it.sfc") }
        var host: android.view.View? = null
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.size(620.dp, 540.dp)) { CompositionLocalProvider(LocalOnSecondScreen provides true) {
                val st = LauncherUiState(games = games, appearance = AppearanceSettings(homeLayout = layout))
                LowerHalfScreen(StyleCtx(st, st.visibleGames, 0, emptyMap(), emptyList(), StyleActions({}, {}, {}, {}, {}, {}, {}, {}, {}), st.appearance.cardArtFor(layout), true, listOf(StyleStop(null, null, "All", null)), 0, "All"))
            } }
        } }
        SecondScreenShown.value = true; frames(20); assertTrue("somewhere to go", SecondPad.enter()); frames(10)
        compose.runOnUiThread { SecondPad.focus("lh-st-account") }
        assertEquals("the pad gets to the row", "lh-st-account", SecondPad.focused); frames(20)
        val row = compose.onNode(hasContentDescription("Account:", substring = true)).fetchSemanticsNode().boundsInRoot
        val b: Bitmap = hardwareShot(host!!)
        val n = HashMap<Int, Int>()
        for (y in row.top.toInt() + 3 until row.bottom.toInt() - 3) for (x in row.left.toInt() + 8 until row.right.toInt() - 8) n.merge(b.getPixel(x, y), 1, Int::plus)
        val fill = Color(n.maxByOrNull { it.value }!!.key)
        // (after the icon, 38 dp in, to where the second word begins)
        var best = 1f
        for (y in row.top.toInt() + 3 until row.bottom.toInt() - 3) for (x in row.left.toInt() + 42 until row.left.toInt() + 84) best = maxOf(best, contrastRatio(Color(b.getPixel(x, y)), fill))
        assertTrue("'Account' on the lit row: ${"%.1f".format(best)} : 1", best >= 4f)
    }

    /** D648: Edit Home, + Add: "Done" was cut in half at the foot. The Thor's two sizes and a small one. */
    @Test @Config(qualifiers = "w768dp-h432dp-land-400dpi") fun doneIsWholeThor() = doneIsWhole()
    @Test @Config(qualifiers = "w640dp-h360dp-land-xhdpi") fun doneIsWholeSmall() = doneIsWhole()
    private fun doneIsWhole() {
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) { HomeAddSheet(HomeLayout.BUBBLES) {} } }
        frames(40)
        val d = compose.onNode(hasText("Done"), useUnmergedTree = true).fetchSemanticsNode()
        assertEquals("'Done' is cut", d.size.height.toFloat(), d.boundsInRoot.height, 1f)
        val root = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
        assertTrue("'Done' is inside the window", d.boundsInRoot.bottom <= root.height)
        var p = d.parent; while (p != null) { assertTrue("'Done' scrolls with the list", !p.config.contains(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange)); p = p.parent }
    }
}
