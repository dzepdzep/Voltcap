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
import androidx.compose.material.icons.filled.Settings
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
internal class StatusAudit790RoboTest(private val big: Boolean) {
    companion object {
        /** 806: Status Bar 2.0 is the status bar (the 790 preview switch and today's band are gone) - x1.0 and x1.3. */
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(false, true).map { arrayOf<Any>(it) }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        // (The 2.0 pass always runs on the layouts it designs - a regression check, no files; everything else on request.)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        barOn = true
    }
    @org.junit.After fun reset() {
        TestHooks.statusFake.value = null; TestHooks.scale.value = null; barOn = true; StatusV2Prefs.resetForTest()
        for (l in OWN_BAR) setOwnBar(l, false)
    }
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

    private val OWN_BAR = setOf(HomeLayout.SPOT, HomeLayout.CHAN, HomeLayout.HERO_TILES, HomeLayout.TWIN_SHOWCASE)
    /** The layouts that draw their own header and never Voltcap's bar (2.0: battery + alerts go into that header). */
    private val NATIVE = setOf(HomeLayout.CHAN, HomeLayout.POCKET, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON)
    private fun setOwnBar(l: HomeLayout, on: Boolean) {
        Features.spotStatusBar.value = on && l == HomeLayout.SPOT
        Features.chanStatusBar.value = on && l == HomeLayout.CHAN
        Features.heroTilesStatusBar.value = on && l == HomeLayout.HERO_TILES
        Features.twinShowStatusBar.value = on && l == HomeLayout.TWIN_SHOWCASE
    }

    /** 806: the status bar shown / hidden (Settings › Status bar) - the baseline for "the layout keeps its own controls". */
    private var barOn by mutableStateOf(true)

    /**
     * 791 / 806: the 4 own-header layouts (battery + alerts in their own header): nothing in the header area lies over anything else,
     * nothing leaves the screen, and the layout's controls are the same with the status bar hidden and shown (the native pieces add none).
     */
    private fun nativeHeader(l: HomeLayout, crowded: Boolean, failures: MutableList<String>) {
        val tag = "$l (own header) x${if (big) "1.3" else "1.0"}${if (crowded) " crowded" else ""}"
        barOn = false; frames(40)
        val base = controls(l)
        barOn = true; frames(40)
        val now = controls(l)
        if (now.layoutControls != base.layoutControls) failures += "$tag: the layout's controls changed (${base.layoutControls} -> ${now.layoutControls})"
        val dens = host!!.resources.displayMetrics.density * (if (big) 1.15f else 1f)
        val top = ArrayList<Found>()
        fun walk(n: SemanticsNode) {
            val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
            if (t != null && t.isNotBlank() && n.layoutInfo.isPlaced) {
                var r = n.boundsInRoot; var p = n.layoutInfo.parentInfo
                while (p != null) { if (p.isPlaced) r = r.intersect(p.coordinates.boundsInRoot()); p = p.parentInfo }
                if (r.width > 1f && r.height > 1f && r.top < 60f * dens) top += Found(t, r, false)
            }
            n.children.forEach { walk(it) }
        }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
        for (i in top.indices) for (j in i + 1 until top.size) {
            val a = top[i]; val b = top[j]
            if (a.text == b.text) continue
            if (a.rect.overlaps(b.rect) && a.rect.intersect(b.rect).let { it.width > 2f && it.height > 2f }) failures += "$tag: '${a.text.take(16)}' over '${b.text.take(16)}'"
        }
        val rw = host!!.width.toFloat()
        top.filter { it.rect.right > rw + 1f || it.rect.left < -1f }.forEach { failures += "$tag: '${it.text}' off screen" }
        if (gated) {
            val v = host!!
            val bm = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            java.io.FileOutputStream(File(File("build/sbaudit790"), "${l}_${if (big) "x13" else "x10"}${if (crowded) "_crowded" else ""}_native_v2.png")).use { bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private class Controls(val layoutControls: Int, val barFocusStops: Int, val problems: List<String>, val barFocusNames: List<String> = emptyList())

    /** 791: the layout's tap / A targets, the bar's focus stops, and the overlap / off-screen problems - as drawn now. */
    private fun controls(l: HomeLayout): Controls {
        var ctl = 0; var focus = 0
        val focusNames = ArrayList<String>()
        val found = ArrayList<Found>()
        fun walk(n: SemanticsNode, inBar: Boolean) {
            val bar = inBar || n.config.getOrNull(SemanticsProperties.TestTag) == "sbaudit_bar"
            if (!bar && n.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)) ctl++
            // (only placed nodes can take focus - StatusFit's measuring probes are composed, never placed)
            if (bar && n.layoutInfo.isPlaced && n.config.contains(SemanticsProperties.Focused)) { focus++; focusNames += (n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: n.children.joinToString("/") { c -> c.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: c.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString() ?: "?" }) }
            val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
            val vis = runCatching {
                var r = n.boundsInRoot
                var pi = n.layoutInfo.parentInfo
                while (pi != null) { if (pi.isPlaced) r = r.intersect(pi.coordinates.boundsInRoot()); pi = pi.parentInfo }
                if (r.width < 0f || r.height < 0f) Rect.Zero else r
            }.getOrDefault(n.boundsInRoot)
            if (t != null && n.layoutInfo.isPlaced && vis.width > 1f && vis.height > 1f) found += Found(t, vis, bar)
            n.children.forEach { walk(it, bar) }
        }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it, false) }
        val pieces = found.filter { it.inBar }; val own = found.filter { !it.inBar }
        fun decor(o: Found) = l == HomeLayout.NIGHT && o.text == "All".uppercase()
        val rw = host!!.width.toFloat(); val rh = host!!.height.toFloat()
        val problems = pieces.flatMap { p -> own.filter { o -> !decor(o) && p.rect.overlaps(o.rect) && p.rect.intersect(o.rect).let { it.width > 2f && it.height > 2f } }
            .map { o -> "'${p.text.take(14)}' over '${o.text.take(20)}'" } }.distinct() +
            pieces.filter { it.rect.left < -1f || it.rect.top < -1f || it.rect.right > rw + 1f || it.rect.bottom > rh + 1f }.map { "'${it.text}' off screen" }
        return Controls(ctl, focus, problems, focusNames)
    }

    // (810, D457 / D458: with no shortcuts the layouts' own tool strips / top icons never showed here - on the handhelds they do. Ten
    // round shortcuts, as a full home has; each icon names itself (contentDescription), so the collision check sees it.)
    private val SHORTCUTS = listOf("Library", "Apps", "Search", "Notifications", "Music", "Achievements", "Stats", "Quick", "Saves", "Settings")
        .map { HomeShortcut(it, androidx.compose.material.icons.Icons.Filled.Settings, androidx.compose.ui.graphics.Color.White) {} }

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
        val tsv = File(dir, "metrics_$sfx.tsv")
        tsv.writeText("layout\tscale\tcrowded\tbar_on\tminimal\tlook\tplacement\tbar_h_dp\tband_dp\tunused_band_dp\tpieces_w_dp\tfirst_word_dp\tcollisions\n")
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    androidx.compose.runtime.key(layout) {
                        val a = AppearanceSettings(homeLayout = layout, loopRow = false, showStatusBar = barOn)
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
                        val band = if (!a.statusOn) 12.dp else if (place == StatusPlacement.BAND) maxOf(46.dp, barDp + 4.dp)
                            else if (layout.statusStartsBelow()) maxOf(12.dp, lane.height + 4.dp) else 12.dp
                        val under = if (!a.statusOn) 12.dp else if (place == StatusPlacement.BAND) maxOf(46.dp, barDp + 4.dp) else lane.height + 4.dp
                        Box(Modifier.fillMaxSize().background(ART_BACKDROP)) {
                            if (layout.styleHome) CompositionLocalProvider(LocalStatusLane provides lane) {
                                StyleHome(layout, st, emptyMap(), SHORTCUTS, actions,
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
        // (791: the own-header layouts are checked twice - as they ship (own top), and with their "Status bar" option switched on, so
        // Spotlight / Channel / Hero tiles / Twin showcase are really tested with Voltcap's bar, not passed for showing none)
        for (l in HomeLayout.entries) for (ownBar in (if (l in OWN_BAR) listOf(false, true) else listOf(false))) for (crowded in listOf(false, true)) {
            if (crowded && !big) continue
            setOwnBar(l, ownBar)
            if (l in NATIVE && !ownBar) { if (layout != l) { layout = l; cluster = null }; nativeHeader(l, crowded, failures); continue }
            // (806: the placement it really gets - Channel with its own "Status bar" option on floats, it no longer takes a band)
            val placed = statusPlacementOf(l, Features.chanStatusBar.value)
            if (!gated && placed == StatusPlacement.BAND) continue
            TestHooks.statusFake.value = if (crowded) mapOf("notes" to 3, "pads" to 2, "points" to 12345, "trophy" to 2, "batt" to 14) else null
            if (layout != l) { layout = l; cluster = null }; frames(40)
            val a = AppearanceSettings(homeLayout = l)
            val dens = host!!.resources.displayMetrics.density * (if (big) 1.15f else 1f)
            // what the bar shows vs the layout's own words
            val found = ArrayList<Found>()
            fun walk(n: SemanticsNode, inBar: Boolean) {
                val bar = inBar || n.config.getOrNull(SemanticsProperties.TestTag) == "sbaudit_bar"
                // (810, D457 / D458: the layout's own icon buttons with no words - Hub's top icons, Stacks' toolbar - were never looked
                // at, so the cluster over them passed. A tap target of the layout's counts as its own "word" too.)
                val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                    ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
                    ?: (if (n.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)) "<control>" else null)
                // (791: the VISIBLE bounds - clipped by the parents, as drawn. A tab a strip has scrolled out of sight (Library's
                // overflow chips behind "+6") isn't on screen to be covered; the unclipped semantics bounds reported it as an overlap.)
                val vis = runCatching {
                    var r = n.boundsInRoot
                    var pi = n.layoutInfo.parentInfo
                    while (pi != null) { if (pi.isPlaced) r = r.intersect(pi.coordinates.boundsInRoot()); pi = pi.parentInfo }
                    if (r.width < 0f || r.height < 0f) Rect.Zero else r
                }.getOrDefault(n.boundsInRoot)
                if (t != null && n.layoutInfo.isPlaced && vis.width > 1f && vis.height > 1f && !(bar && n.config.getOrNull(SemanticsProperties.TestTag) == "sbaudit_bar"))
                    found += Found(t, vis, bar)
                n.children.forEach { walk(it, bar) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it, false) }
            val pieces = found.filter { it.inBar }
            val own = found.filter { !it.inBar }
            // (Night menu's category word is a 9 %-alpha decoration behind everything, 120 sp - not a collision.)
            fun decor(o: Found) = l == HomeLayout.NIGHT && o.text == "All".uppercase()
            val rootArea = host!!.width.toFloat() * host!!.height.toFloat()
            fun backdrop(o: Found) = o.text == "<control>" && o.rect.width * o.rect.height > 0.25f * rootArea // (the home's own big tap areas)
            val collisions = pieces.flatMap { p -> own.filter { o -> !decor(o) && !backdrop(o) && p.rect.overlaps(o.rect) && p.rect.intersect(o.rect).let { it.width > 2f && it.height > 2f } }
                .map { o -> "'${p.text.take(14)}' over '${o.text.take(20)}'" } }.distinct()
            // where the layout's own words start (dp from the top) - measured, for the room given back
            val firstWord = own.filter { it.rect.height > 4f && !decor(it) }.minOfOrNull { it.rect.top }?.let { "%.0f".format(it / dens) } ?: "-"
            val rw = host!!.width.toFloat(); val rh = host!!.height.toFloat()
            val offScreen = pieces.filter { it.rect.left < -1f || it.rect.top < -1f || it.rect.right > rw + 1f || it.rect.bottom > rh + 1f }.map { "'${it.text}' off screen" }
            if (placed != StatusPlacement.BAND) (collisions + offScreen).forEach { failures += "$l x${if (big) "1.3" else "1.0"}${if (crowded) " crowded" else ""}: $it" }
            // 791 (owner: "Ensure per-layout overrides cannot introduce overlaps or broken navigation"): every placement the layout lets you
            // pick (Settings > Status bar > Placement here), with the same checks - and navigation: the bar adds no focus stop, and the
            // layout keeps exactly the controls (tap / A targets) it has with today's bar.
            if (l.statusPlacementsAllowed().isNotEmpty()) {
                val tag = "$l x${if (big) "1.3" else "1.0"}${if (crowded) " crowded" else ""}"
                // (806: two baselines now that there is no other bar - the layout's controls with the status bar HIDDEN (a placement must
                // not take or add any of the layout's own), and the bar's focus stops in the layout's DESIGNED placement (an override must
                // not add any). Before: both against today's band.)
                barOn = false; frames(30)
                val bare = controls(l)
                barOn = true; StatusV2Prefs.setOverride(l, null); frames(30)
                val design = controls(l)
                // (the bar's own tap targets - controller chips, the bell, the trophy - are what the FULL cluster has: a Contextual design
                // shows only the essentials under Follow layout, so its focus stops are measured with Always too, as today's band had them)
                val modeWas = Features.statusMode.value
                Features.statusMode.value = Features.StatusMode.ALWAYS; frames(30)
                val full = controls(l)
                Features.statusMode.value = modeWas; frames(20)
                val base = if (full.barFocusStops >= design.barFocusStops) full else design
                if (design.layoutControls != bare.layoutControls)
                    failures += "$tag design: the layout's controls changed (${bare.layoutControls} without the status bar, ${design.layoutControls} with it)"
                for (p in l.statusPlacementsAllowed()) {
                    StatusV2Prefs.setOverride(l, p); frames(40)
                    val now = controls(l)
                    now.problems.forEach { failures += "$tag override $p: $it" }
                    if (now.layoutControls != bare.layoutControls)
                        failures += "$tag override $p: the layout's controls changed (${bare.layoutControls} without the status bar, ${now.layoutControls} now)"
                    // (today's bar already has its tap targets - the bell, controller chips, trophy - as focusable nodes; the home's D-pad
                    // runs its own zones, not Compose focus search. An override must not ADD any.)
                    if (now.barFocusStops > base.barFocusStops) failures += "$tag override $p: the status bar took ${now.barFocusStops} focus stop(s), the full bar in the layout's design ${base.barFocusStops} (${now.barFocusNames} vs ${base.barFocusNames})"
                }
                StatusV2Prefs.setOverride(l, null); frames(20)
            }
            val barHdp = barH / dens
            val place = if (a.statusOn) placed else StatusPlacement.BAND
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
            java.io.FileOutputStream(File(dir, "${l}_$sfx${if (crowded) "_crowded" else ""}.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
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
