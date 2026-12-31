package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent as AKey
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.SourceType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** 894 (D905, Thor): by pad the second screen's lists are gone through to their end before the bar under them; long text scrolls too. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w538dp-h468dp-mdpi")
internal class SecondPadList894RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @After fun up() { compose.runOnUiThread { SecondPad.leave() }; SecondScreenShown.value = false }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun press(code: Int, wait: Int = 30) {
        compose.runOnUiThread { SecondPad.key(KeyEvent(AKey(AKey.ACTION_DOWN, code))) {}; SecondPad.key(KeyEvent(AKey(AKey.ACTION_UP, code))) {} }
        frames(wait)
    }
    private fun show(page: @Composable () -> Unit) {
        com.shelf.launcher.data.Features.warmUiStores()
        compose.mainClock.autoAdvance = false; SecondScreenShown.value = true
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { CompositionLocalProvider(LocalOnSecondScreen provides true) {
            Column(Modifier.size(500.dp, 420.dp)) {
                Box(Modifier.fillMaxWidth().weight(1f)) { page() }
                Box(Modifier.size(60.dp, 40.dp).padTarget("bar") {})
            }
        } } }
        frames(40)
        compose.runOnUiThread { SecondPad.enter() }; frames(10)
    }
    private val list = (1..120).map { i -> RaAchievementDetail(i, if (i % 4 == 0) "Achievement $i with a deliberately long title that has to wrap onto a second line" else "Achievement $i", "Do it $i times.", 5, null, null, null, null, unlockPercent = 10f, displayOrder = i) }

    private fun walk(wait: Int): Pair<Set<String>, Set<String>> {
        val down = LinkedHashSet<String>()
        for (n in 0 until 400) { SecondPad.focused?.let { down += it }; if (SecondPad.focused == "bar") break; press(AKey.KEYCODE_DPAD_DOWN, wait) }
        assertEquals("the bar comes after the list", "bar", SecondPad.focused)
        val back = LinkedHashSet<String>()
        for (n in 0 until 400) { press(AKey.KEYCODE_DPAD_UP, wait); if (!SecondPad.active) break; SecondPad.focused?.let { back += it } }
        assertTrue("up past the top goes back to the main screen", !SecondPad.active)
        return down to back
    }

    @Test fun everyAchievementIsReachedDownAndUp() {
        show { VoltAchievementBoard(Game("ActRaiser", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc"), 0, 120, null, list) }
        val all = list.map { "ach-${it.id}" }
        val (down, up) = walk(40)
        assertEquals("not reached going down", emptyList<String>(), all.filterNot { it in down })
        assertEquals("not reached going up", emptyList<String>(), all.filterNot { it in up })
        assertEquals("in order", all, down.filter { it.startsWith("ach-") })
    }

    /** Held down (a press every three frames) it never falls out of the list or back to its top. */
    @Test fun heldDownItStaysInOrder() {
        show { VoltAchievementBoard(Game("ActRaiser", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc"), 0, 120, null, list) }
        val seen = ArrayList<Int>()
        for (n in 0 until 1500) { SecondPad.focused?.removePrefix("ach-")?.toIntOrNull()?.let { if (seen.lastOrNull() != it) seen += it }; if (SecondPad.focused == "bar") break; press(AKey.KEYCODE_DPAD_DOWN, 3) }
        assertEquals("bar", SecondPad.focused)
        assertEquals("one after the other", (1..120).toList(), seen)
    }

    /** 912 (D955, Thor): the third achievement tapped - its details opened under the list's lower edge and stayed there. */
    @Test fun detailsOfATappedAchievementComeIntoView() {
        show { VoltAchievementBoard(Game("ActRaiser", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc"), 0, 120, null, list) }
        for (n in listOf(3)) {
            compose.onNodeWithText(list[n - 1].title!!, useUnmergedTree = true).performSemanticsActionOnParent(); frames(60)
            val locked = compose.onAllNodesWithText("Locked", useUnmergedTree = true).fetchSemanticsNodes()
            assertEquals("the details are open", 1, locked.size)
            assertTrue("$n: whole on the page: ${locked[0].boundsInRoot} of ${locked[0].size}", locked[0].boundsInRoot.height >= locked[0].size.height - 1)
        }
    }
    private fun androidx.compose.ui.test.SemanticsNodeInteraction.performSemanticsActionOnParent() {
        var node: androidx.compose.ui.semantics.SemanticsNode? = fetchSemanticsNode()
        while (node != null && !node.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)) node = node.parent
        compose.runOnUiThread { node!!.config[androidx.compose.ui.semantics.SemanticsActions.OnClick].action!!.invoke() }
    }

    /** 896 (D918): the filters over the list are stops too, ◀ ▶ go along all of them - also those out of view - and A picks one. */
    @Test fun theFiltersAreReachedAndPicked() {
        show { VoltAchievementBoard(Game("ActRaiser", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc"), 3, 120, null, list.map { if (it.id <= 3) it.copy(dateEarned = "2026-12-01 10:00:00") else it }) }
        repeat(3) { if (SecondPad.focused?.startsWith("board-") != true) press(AKey.KEYCODE_DPAD_UP, 40) }
        val all = listOf("ALL", "UNLOCKED", "LOCKED", "MISSABLE", "RARE").map { "board-$it" }
        assertTrue("on a filter: ${SecondPad.focused}", SecondPad.focused in all)
        repeat(all.size) { if (SecondPad.focused != all.first()) press(AKey.KEYCODE_DPAD_LEFT, 40) }
        val seen = ArrayList<String>()
        for (n in all.indices) { seen += SecondPad.focused.orEmpty(); press(AKey.KEYCODE_DPAD_RIGHT, 40) }
        assertEquals(all, seen)
        repeat(all.size) { if (SecondPad.focused != "board-UNLOCKED") press(AKey.KEYCODE_DPAD_LEFT, 40) }
        press(AKey.KEYCODE_BUTTON_A, 40); press(AKey.KEYCODE_DPAD_DOWN, 40)
        val got = LinkedHashSet<String>(); for (n in 0 until 12) { SecondPad.focused?.let { got += it }; if (SecondPad.focused == "bar") break; press(AKey.KEYCODE_DPAD_DOWN, 40) }
        assertEquals("only what is unlocked", listOf("ach-1", "ach-2", "ach-3", "bar"), got.toList())
    }

    /** From the bar ▼ moves nothing: the list above stays where it is (the folders scrolled while the ring stayed on the bar). */
    @Test fun longTextScrollsAndThenGoesOn() {
        var at = -1; var max = -1
        show {
            val s = rememberScrollState(); at = s.value; max = s.maxValue
            Column(Modifier.padReads("text", s).verticalScroll(s)) { repeat(60) { Text("Line $it of a long story") } }
        }
        assertEquals("text", SecondPad.focused)
        repeat(30) { if (SecondPad.focused == "text") press(AKey.KEYCODE_DPAD_DOWN, 40) }
        assertEquals("bar", SecondPad.focused); assertEquals("read to its end", max, at)
        repeat(3) { press(AKey.KEYCODE_DPAD_DOWN) }
        assertEquals("bar", SecondPad.focused); assertEquals(max, at)
    }

    @Test fun textThatFitsIsNoStop() {
        show { val s = rememberScrollState(); Column(Modifier.padReads("text", s).verticalScroll(s)) { Text("Short"); Box(Modifier.height(10.dp)) } }
        assertEquals("bar", SecondPad.focused)
    }
}
