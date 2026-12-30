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
 * 899 (owner, 30 Dec: "achievements in game window popups"): the achievements page of every layout's game window opens on its first achievement;
 * X shows all / locked / unlocked / next up from anywhere and the light goes to the first of them, Y opens the full list where you are.
 * CLOUD, not hardware evidence.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-mdpi")
class WinAch899RoboTest(private val what: String) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases(): List<String> = HomeLayout.values().filter { it != HomeLayout.CROSS }.map { it.name }.filter { val only = System.getenv("VOLTCAP_WINACH"); only == null || it in only.split(",") }
        private const val N = 30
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

    private var full = 0
    private var plays = 0

    @Test fun theLightStaysOnTheAchievements() {
        val was = Features.winTrophyOrder.value
        val bad = ArrayList<String>()
        try {
            Features.winTrophyOrder.value = Features.TrophyOrder.SET
            compose.mainClock.autoAdvance = false
            val l = list()
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { GameWindow(HomeLayout.valueOf(what), game, LauncherUiState().copy(raAchievementDetails = mapOf(game.stableKey to l)), emptyMap(),
                onClose = {}, onPlay = { plays++ }, onFullDetails = {}, onNeedMedia = {}, onAchievements = { full++ }) } }
            frames(150); controllerFocus()
            // (its own Achievements key where the window shows one, else R1)
            val ach = SemanticsMatcher("achievements control") { n -> n.config.contains(SemanticsActions.OnClick) &&
                words(n).lowercase().split(Regex("[^a-z]+")).filter { it.isNotEmpty() }.let { w -> w.isNotEmpty() && w.all { it in setOf("achievements", "trophies") } } }
            val found = compose.onAllNodes(ach).fetchSemanticsNodes()
            if (found.isNotEmpty()) { compose.onAllNodes(ach)[found.size - 1].performSemanticsAction(SemanticsActions.OnClick); frames(60); controllerFocus() }
            var tries = 0
            while (rows().isEmpty() && tries++ < 4) { key(KeyEvent.KEYCODE_BUTTON_R1); frames(40) }
            assertTrue("$what: page reached", rows().isNotEmpty())
            fun shot(name: String) { if (System.getenv("VOLTCAP_WINACHSHOT") != null) java.io.FileOutputStream(java.io.File(java.io.File("build/winach").apply { mkdirs() }, "${what}_$name.png")).use { o -> hardwareShot(dialog().window!!.decorView).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) } }
            shot("1open")
            if (at().first != 1) bad += "opened on ${at().first}"
            // X from the fourth one: only what is locked, on the first of them, the light never elsewhere on the way
            repeat(3) { key(KeyEvent.KEYCODE_DPAD_DOWN); frames(20) }
            fun show(code: Int, first: Int, word: String) {
                key(code); val lit = LinkedHashSet<Int>()
                repeat(30) { frames(1); val a = at(); if (a.first != -1 || a.third - a.second > 1f) lit += a.first } // (the hand-over's holder has no size: nothing is lit there)
                if (at().first != first) bad += "$word: on ${at().first}, not $first"
                if (-1 in lit) bad += "$word: something else lit on the way ($lit)"
            }
            show(KeyEvent.KEYCODE_BUTTON_X, 1, "locked"); shot("2locked")
            if (rows().keys.any { it % 4 == 0 }) bad += "an unlocked one among the locked: ${rows().keys}"
            show(KeyEvent.KEYCODE_BUTTON_X, 4, "unlocked")
            if (rows().keys.any { it % 4 != 0 }) bad += "a locked one among the unlocked: ${rows().keys}"
            show(KeyEvent.KEYCODE_BUTTON_X, 1, "next up")
            show(KeyEvent.KEYCODE_BUTTON_X, 1, "all")
            // A opens it, B's page is still the window's; Y is the full list, on the achievement you are on
            key(KeyEvent.KEYCODE_DPAD_DOWN); frames(20)
            val on = at().first
            key(KeyEvent.KEYCODE_DPAD_CENTER); frames(40); shot("3opened") // (Android turns A into this)
            // (Bar says it in its plate, which a screen reader is not told twice - no text to find there)
            if (what != "BAR" && compose.onAllNodes(SemanticsMatcher("share") { Regex("(?i)\\d[.,]\\d ?%").containsMatchIn(words(it)) }).fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()) bad += "A: the players' share is not said"
            key(KeyEvent.KEYCODE_BUTTON_Y); frames(4)
            if (full != 1) bad += "Y: the full list opened $full times"
            if (WinAchAt.take(game.stableKey) != -1000 - on) bad += "Y: not on $on"
            if (plays != 0) bad += "Play was pressed"
            println("winach $what ${bad.size}" + bad.joinToString("") { "\nwinach $what:   $it" })
            assertTrue("$what:\n" + bad.joinToString("\n"), bad.isEmpty())
        } finally { Features.winTrophyOrder.value = was }
    }
}
