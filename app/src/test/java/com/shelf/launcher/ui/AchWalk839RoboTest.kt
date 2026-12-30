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
 * 839 (owner, 26 Dec: "going through achievements with the D-pad just keeps jumping around"): a long Steam list (Dead Cells' 121) walked
 * with Down and Up, in every layout's own page and in the full page's four views: each press goes to the next achievement and nothing
 * but the needed scroll moves. CLOUD, not hardware evidence.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
class AchWalk839RoboTest(private val what: String) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases(): List<String> = (Features.AchView.values().map { "full_$it" } + HomeLayout.values().filter { it != HomeLayout.CROSS }.map { it.name }).filter { val only = System.getenv("VOLTCAP_WALK839"); only == null || it in only.split(",") }
        private const val N = 121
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
    private fun list() = (1..N).map { i -> RaAchievementDetail(-1000 - i, "Trial %03d".format(i) + listOf("", " of the island", " that goes on for quite a while and needs another line")[i % 3],
        listOf("Reach the Ramparts.", "Reach the Promenade of the Condemned for the first time without being hit by anything at all on the way there.", "Kill 5 enemies with one shot.")[i * 7 % 3],
        null, null, null, if (i % 4 != 0) null else "2026-11-0${1 + i % 9} 10:00:00", null, unlockPercent = 92f - i * 0.7f, displayOrder = i) }

    @Test fun downAndUpGoOneByOne() {
        val before = Features.achView.value
        try {
            compose.mainClock.autoAdvance = false
            val l = list()
            if (what.startsWith("full_")) {
                Features.achView.value = Features.AchView.valueOf(what.removePrefix("full_"))
                compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { AchievementListDialog(game = game, achievements = l, isLoading = false, onDismiss = {}, title = "Steam achievements") } }
                frames(180)
            } else {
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
            }
            controllerFocus()
            org.junit.Assume.assumeTrue("$what: page reached", rows().isNotEmpty())
            // To the first achievement.
            var tries = 0
            while (at().first < 1 && tries++ < 8) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(14) }
            if (at().first < 1) { println("achwalk $what: never reached a row (${at()})"); org.junit.Assume.assumeTrue(false) }
            val bad = ArrayList<String>()
            val grid = what in setOf("full_BADGES", "BAR")
            fun walk(code: Int, dir: Int, presses: Int) {
                var from = at(); var was = rows()
                repeat(presses) {
                    key(code)
                    // the way there: which achievements were lit on the way, and did a neighbour go back and forth?
                    val lit = LinkedHashSet<Int>(); val ys = ArrayList<Map<Int, Float>>()
                    repeat(24) { frames(1); val a = at(); if (a.first != from.first) lit += a.first; ys += rows() }
                    val to = at(); val now = rows()
                    val step = to.first - from.first
                    if (to.first > 0 && step != dir && !(grid && step * dir in 0..12)) bad += "${if (dir > 0) "down" else "up"} ${from.first} -> ${to.first}"
                    if (lit.size > 1) bad += "from ${from.first}: lit $lit on the way"
                    // how the rows moved: all by the same amount, never against the way walked
                    val moved = now.keys.intersect(was.keys).map { (now.getValue(it) - was.getValue(it)) to it }
                    if (moved.isNotEmpty()) {
                        val lo = moved.minOf { it.first }; val hi = moved.maxOf { it.first }
                        if (hi - lo > 2.5f) bad += "from ${from.first} to ${to.first}: rows moved unevenly ${lo.toInt()}..${hi.toInt()}"
                        if (dir > 0 && hi > 2.5f || dir < 0 && lo < -2.5f) bad += "from ${from.first} to ${to.first}: the list went back by ${(if (dir > 0) hi else lo).toInt()}"
                    }
                    val one = ys.mapNotNull { it[to.first] }
                    if (one.size > 2) { var turns = 0; for (k in 2 until one.size) { val a = one[k - 1] - one[k - 2]; val b = one[k] - one[k - 1]; if (a * b < -1f) turns++ }; if (turns > 0) bad += "to ${to.first}: went back and forth $turns x" }
                    from = to; was = now
                }
            }
            /** Held down: a press every 5 frames. The light only ever goes on, the list only ever scrolls on, and every press counts. */
            fun hold(code: Int, dir: Int, presses: Int) {
                val from = at().first; var last = from; var was = rows(); val seen = ArrayList<Int>()
                fun look() {
                    val a = at().first; val now = rows()
                    if (a != last) { seen += a; if (a > 0 && last > 0 && (a - last) * dir < 0) bad += "held: $last -> $a"; if (a < 1 && !(grid && (last > N - 12 || last < 13))) bad += "held: lost after $last"; last = a }
                    val back = now.keys.intersect(was.keys).map { (now.getValue(it) - was.getValue(it)) * dir }.maxOrNull() ?: 0f
                    if (back > 2.5f) bad += "held at $a: the list went back by ${back.toInt()}"
                    if (System.getenv("VOLTCAP_WALKLOG") != null) println("trace $what lit=$a " + now.entries.sortedBy { it.value }.joinToString(" ") { "${it.key}@${it.value.toInt()}" })
                    was = now
                }
                repeat(presses) { key(code); look(); repeat(3) { frames(1); look() } }
                repeat(40) { frames(1); look() }
                if (!grid && last - from != dir * presses) bad += "held $presses presses from $from: ended on $last"
            }
            val start = at().first
            walk(KeyEvent.KEYCODE_DPAD_DOWN, 1, 18)
            val low = at().first
            walk(KeyEvent.KEYCODE_DPAD_UP, -1, 8)
            hold(KeyEvent.KEYCODE_DPAD_DOWN, 1, 30)
            hold(KeyEvent.KEYCODE_DPAD_UP, -1, 25)
            // 899: L2 / R2 go six rows on and back, and stop at the first one.
            if (!grid) {
                val at0 = at().first
                key(KeyEvent.KEYCODE_BUTTON_R2); frames(60)
                if (at().first != minOf(at0 + 6, N)) bad += "R2 from $at0: ${at().first} (pager ${WinStory.pager})"
                key(KeyEvent.KEYCODE_BUTTON_L2); frames(60)
                if (at().first != at0) bad += "L2 back to $at0: ${at().first}"
                repeat((at0 + 5) / 6 + 1) { key(KeyEvent.KEYCODE_BUTTON_L2); frames(60) }
                if (at().first != 1) bad += "L2 to the first one: ${at().first}"
            }
            println("achwalk $what: $start down to $low, now ${at().first}")
            println("achwalk $what: ${bad.size} findings" + bad.take(8).joinToString("") { "\nachwalk $what:   $it" })
            assertTrue("$what:\n" + bad.joinToString("\n"), bad.isEmpty())
        } finally { Features.achView.value = before }
    }
}
