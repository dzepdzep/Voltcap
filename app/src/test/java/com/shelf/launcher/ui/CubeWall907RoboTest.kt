package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 907 (D947, Thor): Voltcap Cube's game window at the largest text, 120 achievements: the wall took the page. VOLTCAP_SHOT907=1 -> app/build/cube907. CLOUD RENDER. */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-mdpi")
class CubeWall907RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun page(big: Boolean, total: Int, long: Boolean = false) {
        val l = (1..total).map { i -> RaAchievementDetail(-1000 - i, if (long) "QA achievement $i of game 26, Trial" else "Trial %03d".format(i), if (long) "Synthetic fixture (QA app)." else "Reach the Ramparts.", null, null, null, if (i % 4 != 0) null else "2026-11-01 10:00:00", null, unlockPercent = 50f, displayOrder = i) }
        val game = Game("Dead Cells", "Steam", 1, SourceType.ROM, romPath = "/r/x.droiddeck", steamAppId = 588650)
        org.robolectric.RuntimeEnvironment.setFontScale(if (big) 1.6f else 1f)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { GameWindow(HomeLayout.CUBE, game,
            LauncherUiState().copy(raAchievementDetails = mapOf(game.stableKey to l)), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, onAchievements = {}) } }
        frames(150)
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        fun rows() = compose.onAllNodes(SemanticsMatcher("row") { n -> n.config.contains(SemanticsActions.OnClick) && n.config.getOrNull(SemanticsProperties.Text)?.any { "Trial" in it.text } == true || n.config.getOrNull(SemanticsProperties.ContentDescription)?.any { "Trial" in it } == true })
            .fetchSemanticsNodes(atLeastOneRootRequired = false)
        fun first(v: android.view.View): android.view.View? = when (v) { is androidx.compose.ui.platform.ViewRootForTest -> v
            is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { first(v.getChildAt(it)) }; else -> null }
        compose.runOnUiThread { first(d.window!!.decorView)!!.let { it.isFocusable = true; it.requestFocusFromTouch(); it.dispatchWindowFocusChanged(true) } }; frames(4)
        var tries = 0
        while (rows().isEmpty() && tries++ < 6) { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BUTTON_R1)); d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BUTTON_R1)); frames(50) }
        if (System.getenv("VOLTCAP_SHOT907") != null) java.io.FileOutputStream(java.io.File(java.io.File("build/cube907").apply { mkdirs() }, "${if (big) "big" else "std"}_$total${if (long) "_long" else ""}.png")).use { hardwareShot(d.window!!.decorView).compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
        val whole = rows().map { it.boundsInRoot.height to it.size.height }
        println("907 cube big=$big $total: $whole")
        assertTrue("one whole achievement at least: $whole", whole.any { (shown, own) -> own > 24 && shown >= own - 1 })
    }
    @Config(qualifiers = "w526dp-h296dp-land-hdpi") @Test fun largest() = page(true, 120)
    @Config(qualifiers = "w526dp-h296dp-land-hdpi") @Test fun largestFew() = page(true, 30)
    /** 912 (D947 on the Thor): a title of several words, with its description. */
    @Config(qualifiers = "w526dp-h296dp-land-hdpi") @Test fun largestLong() = page(true, 120, long = true)
    @Test fun standard() = page(false, 120)
}
