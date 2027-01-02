package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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
import kotlin.random.Random
import android.view.KeyEvent as AKey

/**
 * 951: the REAL whole home - its games, menus, popups, Settings and everything they open - with keys and taps at random, going where they lead:
 * nothing may crash, and B must always lead back to the home. VOLTCAP_WHOLEMONKEY=<steps per layout>, VOLTCAP_SEED, VOLTCAP_WHOLE=<layouts>;
 * a short round always runs. CLOUD RENDER (no handheld).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi", shadows = [AllFiles848::class])
internal class Monkey951RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun putBack() { TestHooks.statusFake.value = null; TestHooks.previewOnly = false; StyleNav.reset(); GamePopup.game = null }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    /** The view of the window in front. */
    private fun top(): android.view.View = (compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().last().root as ViewRootForTest).view.rootView
    private fun windows() = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).size
    private fun press(k: Int, hold: Int = 1) {
        val t = android.os.SystemClock.uptimeMillis(); val v = top(); val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing && it.window?.decorView === v }
        fun send(e: AKey) = compose.runOnUiThread { if (d != null) d.dispatchKeyEvent(e) else if (v.isAttachedToWindow) v.dispatchKeyEvent(e) }
        repeat(hold) { n -> send(AKey(t, android.os.SystemClock.uptimeMillis(), AKey.ACTION_DOWN, k, n)); frames(2) }
        send(AKey(t, android.os.SystemClock.uptimeMillis(), AKey.ACTION_UP, k, 0)); frames(1)
    }
    private val keys = intArrayOf(AKey.KEYCODE_DPAD_LEFT, AKey.KEYCODE_DPAD_RIGHT, AKey.KEYCODE_DPAD_RIGHT, AKey.KEYCODE_DPAD_UP, AKey.KEYCODE_DPAD_DOWN, AKey.KEYCODE_DPAD_DOWN, AKey.KEYCODE_BUTTON_A, AKey.KEYCODE_BUTTON_A, AKey.KEYCODE_BUTTON_A,
        AKey.KEYCODE_BUTTON_X, AKey.KEYCODE_BUTTON_Y, AKey.KEYCODE_BUTTON_L1, AKey.KEYCODE_BUTTON_R1, AKey.KEYCODE_BUTTON_L2, AKey.KEYCODE_BUTTON_R2, AKey.KEYCODE_BUTTON_START, AKey.KEYCODE_BUTTON_SELECT, AKey.KEYCODE_BUTTON_B)

    @Suppress("UNCHECKED_CAST")
    @Test fun nothingCrashesAndBLeadsHome() {
        val steps = System.getenv("VOLTCAP_WHOLEMONKEY")?.toInt() ?: 12; val seed = System.getenv("VOLTCAP_SEED")?.toInt() ?: 0
        val only = System.getenv("VOLTCAP_WHOLE")?.split(",") ?: if (System.getenv("VOLTCAP_WHOLEMONKEY") == null) listOf("CLASSIC", "TILES", "BAR") else null
        System.getenv("VOLTCAP_WHOLESIZE")?.split("x")?.let { (w, h) -> org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-mdpi") }
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true; TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        val vm = LauncherViewModel(ctx)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        val games = (1..14).map { i -> Game(if (i == 3) "A Very Long Name of a Game That Goes On and On: The Second Part" else "Sample Game $i", listOf("PS1", "SNES", "GBA", "PSP")[i % 4], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        fun put(l: HomeLayout, n: Int) { s.value = s.value.copy(games = games.take(n), libraryLoaded = true, focusedIndex = 0, specialFilter = null, platformFilter = null,
            appearance = AppearanceSettings(homeLayout = l, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) }
        compose.mainClock.autoAdvance = false
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        put(HomeLayout.CLASSIC, 14)
        compose.setContent { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = vm.uiState.collectAsState().value.appearance) { LauncherScreen(vm) } }
        frames(60)
        val bad = ArrayList<String>(); var opened = 0; val lost = ArrayList<String>()
        for (l in HomeLayout.pickable.filter { only == null || it.name in only }) {
            val r = Random(l.ordinal * 31 + seed * 1000); val did = ArrayList<String>()
            try {
                put(l, listOf(14, 14, 2, 1).random(r)); frames(40)
                repeat(steps) {
                    if (r.nextInt(7) == 0) {
                        val v = top(); val x = v.width * r.nextFloat(); val y = v.height * r.nextFloat(); did += "tap ${x.toInt()},${y.toInt()}"
                        val t = android.os.SystemClock.uptimeMillis()
                        for (a in 0..1) { compose.runOnUiThread { android.view.MotionEvent.obtain(t, t + a * 40L, a, x, y, 0).let { e -> v.dispatchTouchEvent(e); e.recycle() } }; frames(2) }
                    } else { val k = keys[r.nextInt(keys.size)]; val hold = if (k in 19..22 && r.nextInt(5) == 0) 8 else 1; did += AKey.keyCodeToString(k).removePrefix("KEYCODE_").removePrefix("BUTTON_").removePrefix("DPAD_") + (if (hold > 1) " held" else ""); press(k, hold) }
                    frames(r.nextInt(2, 14)); if (windows() > 1) opened++
                    // (the D-pad always has a place: after a direction something in the window in front has the focus)
                    if (did.last().substringBefore(' ') in setOf("UP", "DOWN", "LEFT", "RIGHT")) {
                        frames(12); val v = top()
                        if (compose.onAllNodes(androidx.compose.ui.test.isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).none { (it.root as? ViewRootForTest)?.view?.rootView === v }) lost += "$l (${windows()} windows) ${words()} after ${did.takeLast(5)}"
                    }
                }
                // (and home again: B, as often as it takes)
                var n = 0; while (windows() > 1 && n++ < 14) { press(AKey.KEYCODE_BACK); frames(16) }
                if (windows() > 1) { bad += "$l: B doesn't lead back to the home: ${words()}\n    after ${did.takeLast(14)}"; org.robolectric.shadows.ShadowDialog.getShownDialogs().filter { it.isShowing }.asReversed().forEach { d -> compose.runOnUiThread { d.dismiss() } }; frames(20) }
            } catch (e: Throwable) {
                val t = generateSequence(e) { it.cause }.last()
                bad += "$l: $t\n    ${t.stackTrace.filter { "shelf" in it.className }.take(5).joinToString("\n    ")}\n    after ${did.takeLast(10)}"
                break
            }
        }
        println("MONKEY951 steps with a window open: $opened")
        println("MONKEY951 nothing lit: ${lost.size}"); lost.groupBy { it.substringAfter("windows) ").substringBefore(" after") }.forEach { (w, x) -> println("MONKEY951 LOST ${x.size} $w :: ${x.first()}") }
        assertTrue("nothing lit after a direction: " + lost.joinToString("\n"), lost.isEmpty())
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
    private fun words(): String {
        val out = ArrayList<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { if (androidx.compose.ui.semantics.SemanticsProperties.Text in n.config) n.config[androidx.compose.ui.semantics.SemanticsProperties.Text].forEach { out += it.text }; n.children.forEach { walk(it) } }
        walk(compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().last()); return out.take(8).toString()
    }
}
