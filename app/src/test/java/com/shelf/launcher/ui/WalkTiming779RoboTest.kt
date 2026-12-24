package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.After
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
 * 779 (owner, D407: "Investigate the 0.64 s delay in cloud tests where feasible, and distinguish intentional animation duration
 * from input lag"). Per press, frame by frame (16 ms, the test clock):
 *  - response: the first frame the screen changes at all (pixels) - input lag would show here;
 *  - lit moves: the first frame the highlighted piece itself moves (a page that slides first moves it later);
 *  - identity: the first frame the highlighted piece says it draws the new game (QaClip.LitGame);
 *  - settled: the first frame from which the piece no longer moves - the animation's own length.
 * Input lag = a late response. A long identity that ends with the motion is the animation (the piece carries its game while it
 * travels). The test holds the response to <= 2 frames and the identity to the motion; it prints D407TIMING lines for the record.
 * CLOUD measurement (test clock), not a handheld's: HW-35 measures the device.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class WalkTiming779RoboTest(private val layout: HomeLayout, private val n: Int) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} n={1}")
        fun cases(): List<Array<Any>> = listOf(
            arrayOf<Any>(HomeLayout.STACKS, 2), arrayOf<Any>(HomeLayout.STACKS, 20),
            arrayOf<Any>(HomeLayout.BOX, 100), arrayOf<Any>(HomeLayout.BOX, 5))
        const val MAX = 150
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @After fun reset() { QaClip.litMarks = false }

    private fun frame() {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun look(): Pair<Rect?, List<String>> {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val screen = roots.firstOrNull()?.boundsInRoot ?: Rect.Zero
        val lit = mutableListOf<Rect>(); val ids = mutableListOf<Pair<String, Rect>>()
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            val b = s.boundsInRoot
            if (s.config.getOrNull(QaClip.Lit) == true && b.width > 1f && b.height > 1f && b.overlaps(screen)) lit += b
            s.config.getOrNull(QaClip.LitGame)?.let { ids += it to b }
            s.children.forEach(::walk)
        }
        roots.forEach(::walk)
        val g = lit.firstOrNull() ?: return null to emptyList()
        return g to ids.filter { (_, b) -> g.contains(b.center) || b.overlaps(g) }.map { it.first }.distinct()
    }

    @Test fun inputAnswersAtOnceAndTheIdentityFollowsTheMotion() {
        QaClip.litMarks = true; BoxReady.warm.clear()
        val games = (0 until n).map { i -> Game("Walk Game %03d".format(i), "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        val scans = games.associate { it.stableKey to emptyList<Pair<String, String>>() } // (looked up, none found - as the app answers)
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 0, physicalMedia = scans, appearance = AppearanceSettings(homeLayout = layout, loopRow = true)))
        val actions = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {},
            needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        var host: android.view.View? = null
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView; StyleHome(layout, state, emptyMap(), emptyList(), actions) }
        fun pixels(): IntArray { val v = host!!; val b = android.graphics.Bitmap.createBitmap(v.width / 2, v.height / 2, android.graphics.Bitmap.Config.ARGB_8888)
            v.draw(android.graphics.Canvas(b).apply { scale(0.5f, 0.5f) }); return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) } }
        repeat(150) { frame() }
        // (D539: the box holds its cases back until their spines are made, on a background thread in real time; the 150 frames of the test
        // clock pass in a moment, so the presses met an empty box and only its small shift answered them - or nothing did, on a busy machine.)
        if (layout == HomeLayout.BOX) {
            val until = System.nanoTime() + 20_000_000_000L
            val first = games.take(5).map { it.stableKey }
            while (!BoxReady.warm.containsAll(first) && System.nanoTime() < until) { Thread.sleep(5); frame() }
            assertTrue("the box never showed its cases: ${BoxReady.warm.size} ready", BoxReady.warm.containsAll(first))
            repeat(40) { frame() }
        }
        val problems = mutableListOf<String>()
        var tick = 0
        // the wrap back (0 -> last), a step on, and a step back across the wrap again
        for ((d, label) in listOf(-1 to "wrap back", +1 to "wrap fwd", +1 to "fwd")) {
            tick++
            val before = look().first
            val still = pixels()
            state = state.copy(focusedIndex = (state.focusedIndex + d).mod(n), loopTick = tick, loopStep = d)
            val want = "Walk Game %03d".format(state.focusedIndex)
            var response = -1; var litMove = -1; var identity = -1; var lastMove = 0
            var prev = before
            for (f in 1..MAX) {
                frame()
                val (r, ids) = look()
                val moved = r != null && prev != null && (kotlin.math.abs(r.center.x - prev.center.x) > 0.5f || kotlin.math.abs(r.center.y - prev.center.y) > 0.5f ||
                    kotlin.math.abs(r.width - prev.width) > 0.5f)
                if (moved) { if (litMove < 0) litMove = f; lastMove = f }
                if (response < 0 && f <= 10 && !pixels().contentEquals(still)) response = f
                if (identity < 0 && want in ids) identity = f
                if (identity > 0 && want !in ids) { problems += "$label: identity flickered back at frame $f"; identity = -1 }
                prev = r
            }
            val settled = lastMove + 1
            println("D407TIMING $layout n=$n $label: screen=${response}f lit-moves=${litMove}f identity=${identity}f (${identity * 16} ms) settled=${settled}f (${settled * 16} ms)")
            if (identity < 0) problems += "$label: the lit piece never drew $want in $MAX frames"
            // input lag: the highlight must start answering within 2 frames (a piece that doesn't move - a page that cuts - is fine)
            if (response !in 1..2) problems += "$label: the screen first changed at frame $response (input lag; -1 = not within 10 frames)"
            // the identity arrives with the motion, never after it has stopped
            if (identity > settled + 1) problems += "$label: identity at frame $identity, after the motion settled at $settled"
        }
        assertTrue("$layout n=$n:\n" + problems.joinToString("\n"), problems.isEmpty())
    }
}
