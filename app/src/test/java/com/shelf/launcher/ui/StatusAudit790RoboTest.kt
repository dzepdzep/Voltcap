package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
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
import com.shelf.launcher.data.statusMinimal
import com.shelf.launcher.data.statusOn
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 790 STATUS BAR 2.0 - AUDIT (owner: "Read the existing status bar ... Identify unnecessary reserved top space, duplicate headers,
 * bars floating awkwardly above a layout, repeated outlined pills, overcrowded information, hardcoded top margins, collisions
 * between the clock, console title, category name, buttons or music player"). For every layout, as LauncherScreen places it today:
 * the style home under the same top padding (max(46 dp, the bar + 4 dp); Cinema / Arctic draw under it), the real StatusBar dressed
 * for the layout (statusLookFor, Minimal where the layout asks for it), at KONKR size x1.0 and x1.3, plain and crowded (3
 * notifications, 2 controllers, RA points). Measures the bar's height, the band kept free for it, the width its pieces take, and
 * every place a piece of the bar overlaps the layout's own text. CLOUD RENDER; runs when asked: VOLTCAP_SBAUDIT=1 ->
 * app/build/sbaudit790/ (PNGs + metrics.tsv).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class StatusAudit790RoboTest(private val big: Boolean, private val v2: Boolean) {
    companion object {
        /** v2: the Status Bar 2.0 preview on (Features.statusV2) - the same cameras, the layout's placement and the measured lane. */
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0} v2={1}")
        fun cases(): List<Array<Any>> = listOf(false, true).flatMap { v -> listOf(arrayOf<Any>(false, v), arrayOf<Any>(true, v)) }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        // (The 2.0 pass always runs on the layouts it designs - a regression check, no files; everything else on request.)
        org.junit.Assume.assumeTrue("audit: VOLTCAP_SBAUDIT=1 only", gated || v2)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        Features.statusV2.value = v2
    }
    @org.junit.After fun reset() { TestHooks.statusFake.value = null; TestHooks.scale.value = null; Features.statusV2.value = false }
    private var host: android.view.View? = null
    private val gated = System.getenv("VOLTCAP_SBAUDIT") != null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    /** A stand-in for a game's artwork behind the layout (bright sky to dark ground) - SYNTHETIC, the same in every render. */
    private val ART_BACKDROP = androidx.compose.ui.graphics.Brush.linearGradient(
        listOf(androidx.compose.ui.graphics.Color(0xFFBFD8F2), androidx.compose.ui.graphics.Color(0xFFE9B07A), androidx.compose.ui.graphics.Color(0xFF5A3B5E), androidx.compose.ui.graphics.Color(0xFF15131C)),
        start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(400f, 900f))

    private class Found(val text: String, val rect: Rect, val inBar: Boolean)

    @Test fun audit() {
        val names = listOf("Chrono Trigger", "Final Fantasy Tactics Advance", "Metroid Fusion", "The Legend of Zelda: The Minish Cap", "Golden Sun", "Advance Wars")
        val games = names.mapIndexed { i, n -> Game(n, if (i % 2 == 0) "SNES" else "GBA", 1, SourceType.ROM, romPath = "/r/$i.rom") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var layout by mutableStateOf(HomeLayout.CLASSIC)
        var barH by mutableStateOf(0)
        var cluster by mutableStateOf<Rect?>(null)
        var rootW = 0f
        var lookNow = "?"
        val dir = File(if (gated) "build/sbaudit790" else "build/sbaudit790-check").apply { mkdirs() }
        val failures = ArrayList<String>()
        val sfx = (if (big) "x13" else "x10")
        val tsv = File(dir, "metrics_$sfx${if (v2) "_v2" else ""}.tsv")
        tsv.writeText("layout\tscale\tcrowded\tbar_on\tminimal\tlook\tplacement\tbar_h_dp\tband_dp\tunused_band_dp\tpieces_w_dp\tfirst_word_dp\tcollisions\n")
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    androidx.compose.runtime.key(layout) {
                        val a = AppearanceSettings(homeLayout = layout, loopRow = false)
                        val st = LauncherUiState(games = games, focusedIndex = 1, appearance = a)
                        val dens = androidx.compose.ui.platform.LocalDensity.current
                        val lk = statusLookFor(layout, false)
                        lookNow = lk.backing.name + (if (lk.left) "/left" else "")
                        val barDp = with(dens) { barH.toDp() }
                        // (the same rules as LauncherScreen: BAND - max(46 dp, the bar + 4 dp); 2.0 - 12 dp and the measured lane)
                        val place = if (a.statusOn) statusPlacementNow(layout) else StatusPlacement.BAND
                        rootW = androidx.compose.ui.platform.LocalView.current.rootView.width.toFloat()
                        val lane = if (place == StatusPlacement.BAND) StatusLane() else cluster?.let { r ->
                            val left = r.center.x < rootW / 2
                            with(dens) { StatusLane(place, left, (if (left) r.right else rootW - r.left).coerceAtLeast(0f).toDp(), r.bottom.toDp(),
                                if (layout.drawsUnderStatusBar()) 0.dp else 12.dp) }
                        } ?: StatusLane(place, height = barDp, contentTop = if (layout.drawsUnderStatusBar()) 0.dp else 12.dp)
                        val band = if (!a.statusOn) 12.dp else if (place == StatusPlacement.BAND) maxOf(46.dp, barDp + 4.dp) else 12.dp
                        val under = if (!a.statusOn) 12.dp else if (place == StatusPlacement.BAND) maxOf(46.dp, barDp + 4.dp) else lane.height + 4.dp
                        Box(Modifier.fillMaxSize().background(ART_BACKDROP)) {
                            if (layout.styleHome) CompositionLocalProvider(LocalStatusLane provides lane) {
                                StyleHome(layout, st, emptyMap(), emptyList(), actions,
                                modifier = Modifier.fillMaxSize().padding(top = if (layout.drawsUnderStatusBar()) 0.dp else band, start = 12.dp, end = 12.dp, bottom = 8.dp),
                                statusInset = if (layout.drawsUnderStatusBar()) under else 0.dp) }
                            if (a.statusOn) Box(Modifier.fillMaxWidth().align(Alignment.TopCenter).testTag("sbaudit_bar")
                                .onGloballyPositioned { barH = it.size.height }) {
                                StatusBar(scrapeDone = 0, scrapeTotal = 0, raMatchDone = 0, raMatchTotal = 0, artSaveDone = 0, artSaveTotal = 0,
                                    raProfile = com.shelf.launcher.data.RaUserProfile(User = "Toni", TotalPoints = 1234),
                                    onSearchButtonClick = {}, lookLayout = layout, minimal = a.statusMinimal,
                                    notificationCount = 0, modifier = Modifier.fillMaxWidth(), onCluster = { if (cluster != it) cluster = it })
                            }
                        }
                    }
                }
            }
        }
        for (l in HomeLayout.entries) for (crowded in listOf(false, true)) {
            if (crowded && !big) continue
            if (!gated && l.statusPlacement2() == StatusPlacement.BAND) continue
            TestHooks.statusFake.value = if (crowded) mapOf("notes" to 3, "pads" to 2, "points" to 12345, "trophy" to 2) else null
            if (layout != l) { layout = l; cluster = null }; frames(40)
            val a = AppearanceSettings(homeLayout = l)
            val dens = host!!.resources.displayMetrics.density * (if (big) 1.15f else 1f)
            // what the bar shows vs the layout's own words
            val found = ArrayList<Found>()
            fun walk(n: SemanticsNode, inBar: Boolean) {
                val bar = inBar || n.config.getOrNull(SemanticsProperties.TestTag) == "sbaudit_bar"
                val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                    ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
                if (t != null && n.layoutInfo.isPlaced && n.boundsInRoot.width > 1f && !(bar && n.config.getOrNull(SemanticsProperties.TestTag) == "sbaudit_bar"))
                    found += Found(t, n.boundsInRoot, bar)
                n.children.forEach { walk(it, bar) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it, false) }
            val pieces = found.filter { it.inBar }
            val own = found.filter { !it.inBar }
            // (Night menu's category word is a 9 %-alpha decoration behind everything, 120 sp - not a collision.)
            fun decor(o: Found) = l == HomeLayout.NIGHT && o.text == "All".uppercase()
            val collisions = pieces.flatMap { p -> own.filter { o -> !decor(o) && p.rect.overlaps(o.rect) && p.rect.intersect(o.rect).let { it.width > 2f && it.height > 2f } }
                .map { o -> "'${p.text.take(14)}' over '${o.text.take(20)}'" } }.distinct()
            // where the layout's own words start (dp from the top) - measured, for the room given back
            val firstWord = own.filter { it.rect.height > 4f && !decor(it) }.minOfOrNull { it.rect.top }?.let { "%.0f".format(it / dens) } ?: "-"
            val rw = host!!.width.toFloat(); val rh = host!!.height.toFloat()
            val offScreen = pieces.filter { it.rect.left < -1f || it.rect.top < -1f || it.rect.right > rw + 1f || it.rect.bottom > rh + 1f }.map { "'${it.text}' off screen" }
            if (v2 && l.statusPlacement2() != StatusPlacement.BAND) (collisions + offScreen).forEach { failures += "$l x${if (big) "1.3" else "1.0"}${if (crowded) " crowded" else ""}: $it" }
            val barHdp = barH / dens
            val place = if (a.statusOn) (if (v2) l.statusPlacement2() else StatusPlacement.BAND) else StatusPlacement.BAND
            val laneH = (cluster?.bottom ?: 0f) / dens
            // band: where the layout's own content starts; 2.0: 12 dp (the pieces sit beside its header in the measured lane)
            val band = if (!a.statusOn) 12f else if (place == StatusPlacement.BAND) maxOf(46f, barHdp + 4f) else 12f
            val piecesW = if (pieces.isEmpty()) 0f else (pieces.maxOf { it.rect.right } - pieces.minOf { it.rect.left }) / dens
            val lookName = if (a.statusOn) lookNow else "own header"
            tsv.appendText("$l\t${if (big) "1.3" else "1.0"}\t$crowded\t${a.statusOn}\t${a.statusMinimal}\t$lookName\t$place\t${"%.0f".format(if (place == StatusPlacement.BAND) barHdp else laneH)}\t${"%.0f".format(band)}\t" +
                "${"%.0f".format(if (a.statusOn && !l.drawsUnderStatusBar()) (band - barHdp).coerceAtLeast(0f) else 0f)}\t${"%.0f".format(piecesW)}\t${firstWord}\t${collisions.joinToString("; ")}\n")
            if (!gated) continue
            val v = host!!
            val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            java.io.FileOutputStream(File(dir, "${l}_$sfx${if (crowded) "_crowded" else ""}${if (v2) "_v2" else ""}.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            // CONTEXTUAL: what just changed shows for 4 s (the peek above), then the essentials again - the settled bar too.
            if (crowded && place == StatusPlacement.CONTEXTUAL) {
                compose.mainClock.advanceTimeBy(4_500); frames(20)
                val b2 = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
                java.io.FileOutputStream(File(dir, "${l}_${sfx}_crowded_settled_v2.png")).use { b2.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
        org.junit.Assert.assertTrue("Status Bar 2.0: the status pieces lie over the layout's own words / leave the screen:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

}
