package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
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

/**
 * Update 838: every home layout with keys, taps and a library that changes while you're on it (none, one, two, many games; the place you're on
 * past the new end for a frame): nothing may crash. VOLTCAP_MONKEY=<steps per layout>; a short round always runs.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-mdpi")
class Monkey838RoboTest : Monkey838() {
    @Test fun aFew() = round(style, 14)
}

/** The same on a small square screen, a phone held upright and a very low one, with large text (VOLTCAP_MONKEY only). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w480dp-h432dp-mdpi")
class MonkeySquare838RoboTest : Monkey838()

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-port-mdpi")
class MonkeyUpright838RoboTest : Monkey838()

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w740dp-h300dp-land-mdpi")
class MonkeyLow838RoboTest : Monkey838()

abstract class Monkey838 {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val w get() = android.content.res.Resources.getSystem().displayMetrics.widthPixels.toFloat()
    private val h get() = android.content.res.Resources.getSystem().displayMetrics.heightPixels.toFloat()
    private var layout by mutableStateOf(HomeLayout.CINEMA)
    private var focus by mutableIntStateOf(0)
    private var filter by mutableStateOf<String?>(null)
    private var count by mutableIntStateOf(9)
    private val consoles = listOf("PS1", "SNES", "N64")
    private val games = (1..40).map { Game("Game number $it", consoles[it % 3], 1, SourceType.ROM, romPath = "/r/$it.rom") }

    @org.junit.After fun leave() { reset(); StyleLoop.on = false }
    private var endless by mutableStateOf(false)

    private fun reset() { CoverFlight.headRight = null; BoxNav.pull = null; BoxNav.flipped = null; GamePopup.game = null; runCatching { bubblesBack() }; StyleNav.reset() }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun shown() = games.take(count).filter { filter == null || it.platform == filter }
    private fun category(d: Int) { val all = listOf(null) + consoles; filter = all[(all.indexOf(filter) + d).mod(all.size)] }

    /** As the view model does it. */
    private fun go(i: Int) { focus = i.coerceIn(0, (shown().size - 1).coerceAtLeast(0)) }

    private fun home() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val actions = StyleActions(select = ::go, open = {}, play = {}, category = { category(it) }, achievements = {}, options = {}, sync = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val lib = games.take(count)
            val st = LauncherUiState(games = lib, platformFilter = filter, focusedIndex = focus, physicalMedia = lib.associate { it.stableKey to emptyList() },
                appearance = AppearanceSettings().copy(homeLayout = layout, loopRow = endless))
            val d = androidx.compose.ui.platform.LocalDensity.current
            val big = androidx.compose.ui.unit.Density(d.density, if (w == 853f) 1f else 1.3f)
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides big) { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().padding(top = 34.dp)) {
                StyleHome(layout, st, emptyMap(), emptyList(), actions)
            } } } }
        }
    }

    private val keys = listOf(
        android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN,
        android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_DOWN, android.view.KeyEvent.KEYCODE_BUTTON_A, android.view.KeyEvent.KEYCODE_BUTTON_B,
        android.view.KeyEvent.KEYCODE_BUTTON_X, android.view.KeyEvent.KEYCODE_BUTTON_Y, android.view.KeyEvent.KEYCODE_BUTTON_L1, android.view.KeyEvent.KEYCODE_BUTTON_R1)

    private fun key(code: Int) {
        val now = android.os.SystemClock.uptimeMillis()
        for (a in intArrayOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) {
            val e = KeyEvent(android.view.KeyEvent(now, now, a, code, 0, 0, 0, 0, 0, android.view.InputDevice.SOURCE_GAMEPAD))
            val handled = styleHomeKey(e, layout, shown().size, focus.coerceIn(0, (shown().size - 1).coerceAtLeast(0)), ::go, { category(if (it) 1 else -1) }, {})
            // The home screen's own ◀ ▶.
            val n = shown().size
            if (!handled && a == android.view.KeyEvent.ACTION_DOWN && n > 0) when (code) {
                android.view.KeyEvent.KEYCODE_DPAD_LEFT -> focus = (focus - 1).mod(n)
                android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> focus = (focus + 1).mod(n)
            }
        }
    }

    /** Drawn too: what only the drawing does is run as well. */
    private fun draw() {
        val v = (compose.onAllNodes(isRoot()).onFirst().fetchSemanticsNode().root as androidx.compose.ui.platform.ViewRootForTest).view
        compose.runOnUiThread { v.draw(canvas) }
    }
    private val canvas by lazy { android.graphics.Canvas(android.graphics.Bitmap.createBitmap(w.toInt(), h.toInt(), android.graphics.Bitmap.Config.ARGB_8888)) }

    private fun run(l: HomeLayout, steps: Int, seed: Int): String? {
        val rnd = Random(seed); val did = ArrayList<String>()
        try {
            compose.runOnUiThread { reset(); count = 9; filter = null; focus = 0; layout = l }; frames(20)
            repeat(steps) {
                when (rnd.nextInt(12)) {
                    // Another library / category, the place you're on set right a frame later (as the view model does) or not at all.
                    0 -> { val to = listOf(0, 1, 2, 3, 9, 40).random(rnd); did += "games=$to"; compose.runOnUiThread { count = to }; frames(1); compose.runOnUiThread { focus = focus.coerceIn(0, (shown().size - 1).coerceAtLeast(0)) } }
                    1 -> { did += "category"; compose.runOnUiThread { category(1); focus = 0 } }
                    2, 3 -> { val at = Offset(w * rnd.nextFloat(), h * rnd.nextFloat()); did += "tap ${at.x.toInt()},${at.y.toInt()}"; compose.onAllNodes(isRoot()).onFirst().performTouchInput { click(at) } }
                    else -> { val k = keys.random(rnd); did += android.view.KeyEvent.keyCodeToString(k).removePrefix("KEYCODE_"); compose.runOnUiThread { key(k) } }
                }
                frames(rnd.nextInt(1, 6))
                if (it % 6 == 5) draw()
            }
            return null
        } catch (e: Throwable) {
            val t = generateSequence(e) { it.cause }.last()
            return "$l (endless $endless): $t\n    ${t.stackTrace.filter { "shelf" in it.className }.take(4).joinToString("\n    ")}\n    after ${did.takeLast(8)}"
        }
    }

    protected fun round(all: List<HomeLayout>, steps: Int) {
        layout = all.first(); home(); frames(10)
        val bad = ArrayList<String>()
        for (e in listOf(false, true)) { compose.runOnUiThread { endless = e }; for (l in all) { println("$l $e"); run(l, steps, l.ordinal * 7 + (if (e) 1 else 0) + 1000 * (System.getenv("VOLTCAP_SEED")?.toInt() ?: 0))?.let { bad += it } } }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    protected val style = HomeLayout.pickable.filter { it !in listOf(HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.HERO, HomeLayout.GRID, HomeLayout.TV) }

    @Test fun many() { assumeTrue(System.getenv("VOLTCAP_MONKEY") != null); round(style, System.getenv("VOLTCAP_MONKEY")!!.toInt()) }
}
