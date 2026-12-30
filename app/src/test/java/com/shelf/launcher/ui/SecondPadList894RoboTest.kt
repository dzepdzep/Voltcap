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
