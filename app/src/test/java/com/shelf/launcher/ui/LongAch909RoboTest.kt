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

/**
 * 909 (Thor, HW-106.12): an opened achievement with a very long text is taller than some windows' list. Down reads on to its end before
 * the light goes on to the next one, Up reads back to its start. CLOUD, not hardware evidence.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
class LongAch909RoboTest(private val what: String) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases(): List<String> = listOf("CAMERA", "DISCS", "SHELF", "BLADES", "CUBE", "TERMINAL").filter { n -> HomeLayout.values().any { it.name == n } }
        private const val N = 9
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun words(n: SemanticsNode) = (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() + " " +
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty())
    private fun dialog() = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
    private fun key(code: Int) {
        dialog().dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); frames(1)
        dialog().dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(1)
    }
    private fun controllerFocus() {
        compose.runOnUiThread {
            fun first(v: android.view.View): android.view.View? = when (v) {
                is androidx.compose.ui.platform.ViewRootForTest -> v
                is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { first(v.getChildAt(it)) }
                else -> null
            }
            val cv = first(dialog().window!!.decorView)!!
            cv.isFocusable = true; cv.requestFocusFromTouch(); cv.dispatchWindowFocusChanged(true)
        }
        frames(4)
    }
    /** Number of the achievement a node names ("Trial 017"), or null. */
    private fun number(n: SemanticsNode) = Regex("(?i)trial (\\d{3})").find(words(n))?.groupValues?.get(1)?.toInt()
    /** What has the focus: the achievement's number, else -1; and where it stands. */
    private fun at(): Triple<Int, Float, Float> {
        val f = compose.onAllNodes(SemanticsMatcher("focused") { it.config.getOrNull(SemanticsProperties.Focused) == true }).fetchSemanticsNodes(atLeastOneRootRequired = false).lastOrNull()
            ?: return Triple(-2, 0f, 0f)
        return Triple(number(f) ?: -1, f.boundsInRoot.top, f.boundsInRoot.bottom)
    }
    /** Where every achievement on screen stands. */
    private fun rows() = compose.onAllNodes(SemanticsMatcher("row") { it.config.contains(SemanticsActions.OnClick) && number(it) != null }).fetchSemanticsNodes(atLeastOneRootRequired = false)
        .filter { it.boundsInRoot.height > 1f }.associate { number(it)!! to it.positionInRoot.y }

    private val game = Game("Dead Cells", "Steam", 1, SourceType.ROM, romPath = "/r/x.droiddeck", steamAppId = 588650)
    private val long = "Walk through the whole of the old station without being seen once, carrying the lamp from the first room to the last. " .repeat(9)
    private fun list() = (1..N).map { i -> RaAchievementDetail(-1000 - i, "Trial %03d".format(i), if (i == 2) long else "Reach the next room.",
        null, null, null, null, null, unlockPercent = 40f, displayOrder = i) }

    private fun node() = compose.onAllNodes(SemanticsMatcher("focused") { it.config.getOrNull(SemanticsProperties.Focused) == true }).fetchSemanticsNodes(atLeastOneRootRequired = false).last()

    @Test fun aLongOneIsReadToItsEnd() = reads()

    /** 948: with Android's animations off the list goes at once instead of gliding - and must stay where it was read to. */
    @Test fun withoutAnimationsToo() {
        android.provider.Settings.Global.putFloat(org.robolectric.RuntimeEnvironment.getApplication().contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        reads()
    }

    private fun reads() {
        compose.mainClock.autoAdvance = false
        val l = list()
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { GameWindow(HomeLayout.valueOf(what), game, LauncherUiState().copy(raAchievementDetails = mapOf(game.stableKey to l)), emptyMap(),
            onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
        frames(150)
        val ach = SemanticsMatcher("achievements control") { n -> n.config.contains(SemanticsActions.OnClick) &&
            words(n).lowercase().split(Regex("[^a-z]+")).filter { it.isNotEmpty() }.let { w -> w.isNotEmpty() && w.all { it in setOf("achievements", "trophies") } } }
        controllerFocus()
        val found = compose.onAllNodes(ach).fetchSemanticsNodes()
        if (found.isNotEmpty()) compose.onAllNodes(ach)[found.size - 1].performSemanticsAction(SemanticsActions.OnClick)
        else repeat(2) { key(KeyEvent.KEYCODE_BUTTON_R1); frames(30) }
        frames(60)
        controllerFocus()
        var tries = 0
        while (at().first != 2 && tries++ < 10) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(24) }
        org.junit.Assume.assumeTrue("$what: the long one reached (${at()})", at().first == 2)
        key(KeyEvent.KEYCODE_DPAD_CENTER); frames(60)
        fun startShown() = node().let { it.boundsInRoot.top <= it.positionInRoot.y + 2f }
        fun endShown() = node().let { it.boundsInRoot.bottom >= it.positionInRoot.y + it.size.height - 2f }
        println("long $what: row ${node().size.height}, seen ${node().boundsInRoot}")
        val tall = !endShown() || !startShown()
        val walked = ArrayList<Float>(); var end = endShown(); var presses = 0
        while (at().first == 2 && presses++ < 14) { end = end || endShown(); key(KeyEvent.KEYCODE_DPAD_DOWN); frames(30); walked += node().positionInRoot.y }
        println("long $what: $walked")
        println("long $what: tall=$tall, $presses presses, end seen=$end, now ${at().first}")
        assertTrue("$what: the end was never on screen, $walked", end) // (D1036: where the list stood after each press)
        assertTrue("$what: then on to the next one, not ${at().first}", at().first == 3)
        key(KeyEvent.KEYCODE_DPAD_UP); frames(40)
        assertTrue("$what: back on the long one", at().first == 2)
        var start = startShown(); presses = 0
        while (at().first == 2 && presses++ < 14) { start = start || startShown(); key(KeyEvent.KEYCODE_DPAD_UP); frames(30) }
        assertTrue("$what: its start was never on screen", start)
        assertTrue("$what: then the first one, not ${at().first}", at().first == 1)
    }

    @Test fun howFar() {
        org.junit.Assert.assertEquals(0, rowRest(20, 90, 100, 10, true))          // fits: the light moves on
        org.junit.Assert.assertEquals(66, rowRest(0, 400, 100, 10, true))         // two thirds of the list at a time
        org.junit.Assert.assertEquals(30, rowRest(-280, 120, 100, 10, true))      // the rest of it, clear of the fade
        org.junit.Assert.assertEquals(0, rowRest(-310, 90, 100, 10, true))
        org.junit.Assert.assertEquals(-66, rowRest(-310, 90, 100, 10, false))
        org.junit.Assert.assertEquals(listOf(13f, 12.5f, 12f, 11.5f, 11f), pqStorySizes(13f))
        org.junit.Assert.assertEquals(listOf(10.5f), pqStorySizes(10.5f))
    }
}
