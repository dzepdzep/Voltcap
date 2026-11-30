package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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

/**
 * 791 (owner 30 Nov: "Verify that the 240 ms animations do not cause visible content jitter or unnecessary performance overhead").
 * A notification arrives (and, on a contextual layout, the whole cluster is revealed) while the home is up; every frame of the change is
 * measured:
 *  - no frame where a status piece lies over the layout's own visible words (the header's room and the cluster glide together);
 *  - no jitter: the cluster's visible left edge moves one way only, and the header's words don't move back and forth;
 *  - it settles: nothing moves after ~0.3 s;
 *  - no overhead: the home (the scope that reads the measured lane, as LauncherScreen does) recomposes a handful of times for the
 *    change, not once per frame - the glide runs in the layout phase.
 * CLOUD RENDER (Robolectric frame clock) - frame pacing on a real handheld is HW-41.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class StatusMotion791RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; Features.statusV2.value = true }
    @org.junit.After fun reset() { TestHooks.statusFake.value = null; Features.statusV2.value = false }

    private fun frame() {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private class Seen(val text: String, val r: Rect, val inBar: Boolean)

    private fun visible(n: SemanticsNode): Rect = runCatching {
        var r = n.boundsInRoot
        var p = n.layoutInfo.parentInfo
        while (p != null) { if (p.isPlaced) r = r.intersect(p.coordinates.boundsInRoot()); p = p.parentInfo }
        if (r.width <= 1f || r.height <= 1f) Rect.Zero else r
    }.getOrDefault(Rect.Zero)

    private fun seen(): List<Seen> {
        val out = ArrayList<Seen>()
        fun walk(n: SemanticsNode, inBar: Boolean) {
            val bar = inBar || n.config.getOrNull(SemanticsProperties.TestTag) == "motion_bar"
            val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
            val v = visible(n)
            if (t != null && n.layoutInfo.isPlaced && v != Rect.Zero) out += Seen(t, v, bar)
            n.children.forEach { walk(it, bar) }
        }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it, false) }
        return out
    }

    /** A header that shares the cluster's line and makes room for it (clearOfStatus). */
    @Test fun timelineNotificationGlidesWithoutJitterOrOverlap() = check(HomeLayout.TIMELINE)
    /** Contextual: the whole cluster is revealed beside a tab that keeps its width. */
    @Test fun iconBarRevealGlidesWithoutJitterOrOverlap() = check(HomeLayout.BAR)
    /** A header that goes beside the cluster or under it (besideStatus). */
    @Test fun storageNotificationGlidesWithoutJitterOrOverlap() = check(HomeLayout.STORAGE)

    private fun check(layout: HomeLayout) {
        val games = listOf("Chrono Trigger", "Golden Sun", "Metroid Fusion", "Advance Wars").mapIndexed { i, n -> Game(n, if (i % 2 == 0) "SNES" else "GBA", 1, SourceType.ROM, romPath = "/r/$i.rom") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var cluster by mutableStateOf<Rect?>(null)
        var homeComps = 0
        val rects = ArrayList<Rect>()
        TestHooks.statusFake.value = mapOf("batt" to 76, "wifi" to 1, "notes" to 0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                // (the scope that reads the measured lane - LauncherScreen's role)
                SideEffect { homeComps++ }
                val a = AppearanceSettings(homeLayout = layout, loopRow = false)
                val st = LauncherUiState(games = games, focusedIndex = 0, appearance = a)
                val dens = androidx.compose.ui.platform.LocalDensity.current
                val rootW = androidx.compose.ui.platform.LocalView.current.rootView.width.toFloat()
                val place = statusPlacementNow(layout)
                val lane = cluster?.let { r ->
                    val left = r.center.x < rootW / 2
                    with(dens) { StatusLane(place, left, (if (left) r.right else rootW - r.left).coerceAtLeast(0f).toDp(), r.bottom.toDp(), 12.dp) }
                } ?: StatusLane(place, contentTop = 12.dp)
                Box(Modifier.fillMaxSize()) {
                    CompositionLocalProvider(LocalStatusLane provides lane) {
                        StyleHome(layout, st, emptyMap(), emptyList(), actions, modifier = Modifier.fillMaxSize().padding(top = 12.dp, start = 12.dp, end = 12.dp, bottom = 8.dp))
                    }
                    Box(Modifier.fillMaxWidth().align(Alignment.TopCenter).testTag("motion_bar")) {
                        StatusBar(scrapeDone = 0, scrapeTotal = 0, raMatchDone = 0, raMatchTotal = 0, artSaveDone = 0, artSaveTotal = 0,
                            raProfile = com.shelf.launcher.data.RaUserProfile(User = "Toni", TotalPoints = 1234), onSearchButtonClick = {}, lookLayout = layout,
                            notificationCount = 0, modifier = Modifier.fillMaxWidth(), onCluster = { if (cluster != it) { cluster = it; rects += it } })
                    }
                }
            }
        }
        repeat(60) { frame() }
        val before = seen()
        // The change: 3 notifications arrive (Icon bar - contextual - also reveals its whole cluster for the reveal time).
        TestHooks.statusFake.value = mapOf("batt" to 76, "wifi" to 1, "notes" to 3)
        val compsAtChange = homeComps
        val barLeft = ArrayList<Float>(); val ownRight = ArrayList<Float>(); val problems = ArrayList<String>()
        val ownWords = before.filter { !it.inBar }.map { it.text }.toSet()
        for (f in 0 until 30) {
            frame()
            val s = seen()
            val bar = s.filter { it.inBar }; val own = s.filter { !it.inBar && it.text in ownWords }
            bar.minOfOrNull { it.r.left }?.let { barLeft += it }
            // the header's words on the cluster's line (above the cluster's bottom)
            val line = bar.maxOfOrNull { it.r.bottom } ?: 0f
            own.filter { it.r.top < line }.maxOfOrNull { it.r.right }?.let { ownRight += it }
            for (b in bar) for (o in own) if (b.r.overlaps(o.r) && b.r.intersect(o.r).let { it.width > 2f && it.height > 2f }) problems += "$layout frame $f: '${b.text}' over '${o.text}'"
        }
        val compsDuring = homeComps - compsAtChange
        // monotonic: the cluster's left edge only moves left (it grows), never back (tolerance 1 px)
        val jitter = barLeft.zipWithNext().count { (a, b) -> b > a + 1f }
        val headerJitter = ownRight.zipWithNext().zipWithNext().count { (ab, bc) -> (ab.second - ab.first) * (bc.second - bc.first) < -1f }
        // settles: the last 10 frames (~0.16 s) don't move
        val settled = barLeft.takeLast(10).let { it.isEmpty() || it.max() - it.min() <= 1f }
        if (jitter > 0) problems += "$layout: the cluster's edge moved back $jitter times"
        if (headerJitter > 0) problems += "$layout: the header's words moved back and forth $headerJitter times"
        if (!settled) problems += "$layout: still moving 0.3 s after the change"
        if (compsDuring > 6) problems += "$layout: the home recomposed $compsDuring times during the change (per-frame work)"
        println("STATUS-MOTION $layout rects: " + rects.takeLast(12).joinToString { "[${it.left.toInt()},${it.top.toInt()},${it.right.toInt()},${it.bottom.toInt()}]" })
        println("STATUS-MOTION $layout edges: " + barLeft.joinToString { it.toInt().toString() })
        println("STATUS-MOTION $layout: cluster edge ${barLeft.firstOrNull()} -> ${barLeft.lastOrNull()} over ${barLeft.size} frames, home recompositions $compsDuring")
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
