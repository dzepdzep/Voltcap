package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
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
 * 874 (Flip 2 check of qa-871), every layout's own window, with a controller: the whole of a long story can be read with Down and gone back
 * up through (D835), and a new order puts the achievements back at their start (D833). CLOUD, not hardware evidence.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
class FlipPages874RoboTest(private val what: String) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases(): List<String> = HomeLayout.values().filter { it != HomeLayout.CROSS }.map { it.name }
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
    private fun nodes(unmerged: Boolean = false, of: (SemanticsNode) -> Boolean) =
        compose.onAllNodes(SemanticsMatcher("874", of), useUnmergedTree = unmerged).fetchSemanticsNodes(atLeastOneRootRequired = false)
    private fun focused() = nodes { it.config.getOrNull(SemanticsProperties.Focused) == true }.lastOrNull()?.let { words(it) } ?: "nothing"

    private val story = (1..12).joinToString(" ") { "Sentence number $it tells a little more of a tale that goes on for longer than any page is tall." } + " And here it ends."
    private fun list() = (1..40).map { i -> RaAchievementDetail(1000 + i, "Trial %03d".format(i), "Do the thing.", 5 + i * 7 % 20, null, null, if (i % 4 != 0) null else "2026-11-0${1 + i % 9} 10:00:00", null,
        unlockPercent = 5f + i * 37 % 90, displayOrder = i) }

    private fun open(page: WinPage) {
        val game = Game("A long tale", "PS2", 1, SourceType.ROM, romPath = "/r/tale.iso")
        val state = LauncherUiState().copy(raAchievementDetails = mapOf(game.stableKey to list()),
            metadata = mapOf(game.stableKey to GameMetadata(title = game.name, summary = story, releaseYear = 2004, criticScore = null, criticCount = null, genres = listOf("Adventure"), developer = "A studio",
                hastilyHours = null, normallyHours = null, completelyHours = null, publisher = "A publisher")))
        compose.mainClock.autoAdvance = false
        TestHooks.winPage.value = null
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { GameWindow(HomeLayout.valueOf(what), game, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
        frames(120)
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
        // (L1 / R1 walk the pages in key order: Info, Details, Achievements.)
        repeat(if (page == WinPage.DETAILS) 1 else 2) { key(KeyEvent.KEYCODE_BUTTON_R1); frames(40) }
    }

    /** How much of the story's text is on screen: its share cut off above and below. */
    private fun storyCut(): Pair<Float, Float>? {
        val n = nodes(true) { words(it).contains("And here it ends") && it.config.contains(SemanticsActions.GetTextLayoutResult) }.firstOrNull() ?: return null
        val seen = n.boundsInRoot; val top = n.positionInRoot.y
        return (seen.top - top) to (top + n.size.height - seen.bottom)
    }

    @Test fun aLongStoryIsReadToItsEndAndBack() {
        open(WinPage.DETAILS)
        val at = storyCut(); org.junit.Assume.assumeTrue("$what: a story on its Details page", at != null)
        var end = at!!.second; val way = ArrayList<String>(); var presses = 0
        while (end > 2f && presses++ < 30) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(24); end = storyCut()?.second ?: Float.MAX_VALUE; way += "${focused().take(24)}|${end.toInt()}" }
        assertTrue("$what: the story's last lines never come up: $way", end <= 2f)
        // Out to the keys, and back up to its first line.
        repeat(3) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(24) }
        var top = storyCut()?.first ?: Float.MAX_VALUE; way.clear(); presses = 0
        while (top > 2f && presses++ < 30) {
            // (Night menu's keys stand beside its page, not under it: Left goes back to it.)
            key(if (what == "NIGHT" && way.size == 2) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_UP); frames(24); top = storyCut()?.first ?: Float.MAX_VALUE; way += "${focused().take(24)}|${top.toInt()}"
        }
        println("story $what: end ${end.toInt()} top ${top.toInt()} $way")
        assertTrue("$what: no way back to its first line: $way", top <= 2f)
    }

    @Test fun aNewOrderStartsAtTheTop() {
        val was = Features.winTrophyOrder.value
        try {
            open(WinPage.TROPHIES)
            fun rows() = nodes(true) { Regex("(?i)trial \\d{3}").containsMatchIn(words(it)) && it.boundsInRoot.height > 1f }.sortedWith(compareBy({ it.boundsInRoot.top }, { it.boundsInRoot.left }))
                .map { Regex("(?i)trial (\\d{3})").find(words(it))!!.groupValues[1].toInt() }.distinct()
            org.junit.Assume.assumeTrue("$what: its own achievements page", rows().isNotEmpty())
            repeat(9) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(12) }
            val bad = ArrayList<String>()
            repeat(3) {
                val order = trophyOrderFor(list(), Features.winTrophyOrder.value)
                val next = nextTrophyOrder(list(), order)
                compose.runOnUiThread { Features.winTrophyOrder.value = next }; frames(3)
                val first = trophyOrder(list(), next).first().id - 1000
                if (rows().firstOrNull() != first) bad += "$next: ${rows().take(4)}, not from $first"
                frames(30); if (rows().firstOrNull() != first) bad += "$next, later: ${rows().take(4)}, not from $first"
                repeat(9) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(12) }
            }
            println("order $what: $bad"); assertTrue("$what: $bad", bad.isEmpty())
        } finally { Features.winTrophyOrder.value = was }
    }
}
