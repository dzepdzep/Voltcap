package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration
import kotlin.math.abs

/**
 * 826 (owner, 25 Dec: "what else can be polished and improved on, such as this jumping back and forward"): the movement of every home,
 * frame by frame, for what an eye reads as a jump. A review tool (VOLTCAP_MOTION=ALL or layout names); it prints MOTION lines:
 *  - WRONGWAY: a game sets off against the way it ends up going; WIGGLE: it moves and comes back to where it was;
 *  - OVERSHOOT: it passes its place by more than a sixth of the way; POP: one frame changes far more of the picture than the frames
 *    around it (something appears / vanishes / jumps at once), and LATEPOP: that happens after the movement had come to rest;
 *  - DRIFT: right and at once left again does not end where it began.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class MotionReview826RoboTest(private val layout: HomeLayout, private val n: Int, private val loop: Boolean, private val start: Int) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} n={1} loop={2} at={3}")
        fun rows(): List<Array<Any>> {
            val want = System.getenv("VOLTCAP_MOTION").orEmpty().split(Regex("[ ,]+")).filter { it.isNotBlank() }
            val ls = if (want == listOf("ALL")) HomeLayout.entries.filter { it != HomeLayout.GRID && it != HomeLayout.TV } else HomeLayout.entries.filter { it.name in want }
            val rows = ls.flatMap { l -> listOf(arrayOf<Any>(l, 3, true, 0), arrayOf<Any>(l, 7, true, 5), arrayOf<Any>(l, 7, false, 3), arrayOf<Any>(l, 40, true, 38)) }
            return rows.ifEmpty { listOf(arrayOf<Any>(HomeLayout.CLASSIC, 0, true, 0)) }
        }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { org.junit.Assume.assumeTrue("review tool: VOLTCAP_MOTION only", n > 0); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @After fun reset() { GreenCoreNav.page = GreenCoreNav.Page.MENU }

    private var host: android.view.View? = null
    private fun frame() {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun name(i: Int) = "Few Game %03d".format(i)
    private fun places(): List<Pair<Int, Offset>> {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val screen = roots.firstOrNull()?.boundsInRoot ?: Rect.Zero
        val out = mutableListOf<Pair<Int, Offset>>()
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            val b = s.boundsInRoot
            s.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }?.let { t ->
                // (whole on the screen only: a name cut by the edge has a centre that moves with the cut)
                if (b.width > 1f && b.left > 1f && b.right < screen.right - 1f && b.height > 1f && b.overlaps(screen))
                    Regex("(?i)few game (\\d{3})").find(t)?.let { out += it.groupValues[1].toInt() to b.center } }
            s.children.forEach(::walk)
        }
        roots.forEach(::walk)
        return out
    }
    /** Every layout node on screen, by its id (new when it is made again). */
    private fun nodeIds(): Set<Int> {
        val out = HashSet<Int>()
        fun walk(n: Any) {
            out += (n as androidx.compose.ui.layout.LayoutInfo).semanticsId
            val kids = n.javaClass.methods.first { it.name.startsWith("getChildren") && it.parameterCount == 0 }.invoke(n) as List<*>
            for (k in kids) if (k != null) walk(k)
        }
        for (r in compose.onAllNodes(androidx.compose.ui.test.isRoot()).fetchSemanticsNodes(atLeastOneRootRequired = false)) walk(r.layoutInfo)
        return out
    }
    private val shots = System.getenv("VOLTCAP_MOTION_SHOTS") != null
    private val film = mutableListOf<android.graphics.Bitmap>()
    /** The frame as the graphics hardware draws it ([hardwareShot]): the plain canvas cuts fading and tilted layers in half. */
    private var full: android.graphics.Bitmap? = null
    private fun pixels(): IntArray {
        val shot = hardwareShot(host!!); full = shot
        val b = android.graphics.Bitmap.createScaledBitmap(shot.copy(android.graphics.Bitmap.Config.ARGB_8888, false), shot.width / 4, shot.height / 4, true)
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }
    /** The mean change of the picture, 0..255. */
    private fun change(a: IntArray, b: IntArray): Float {
        var s = 0L
        for (i in a.indices) { val x = a[i]; val y = b[i]; if (x != y) s += abs((x shr 16 and 255) - (y shr 16 and 255)) + abs((x shr 8 and 255) - (y shr 8 and 255)) + abs((x and 255) - (y and 255)) }
        return s / 3f / a.size
    }
    private class Track(val game: Int, val from: Int, p: Offset) { val at = mutableListOf(p) }

    @Test fun review() {
        if (layout == HomeLayout.GREENCORE) GreenCoreNav.page = GreenCoreNav.Page.GAMES
        val games = (0 until n).map { i -> Game(name(i), "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        val scans = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = start, physicalMedia = scans, appearance = AppearanceSettings(homeLayout = layout, loopRow = loop)))
        val actions = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            when (layout) {
                HomeLayout.CLASSIC -> androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = loop)) {
                    GameDock(games = state.visibleGames, art = emptyMap(), focusedIndex = state.focusedIndex, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                        onFocus = { state = state.copy(focusedIndex = it) }, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(),
                        onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                        recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = state.loopTick, loopStep = state.loopStep)
                }
                HomeLayout.HERO -> androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier) {
                    HeroCarouselLayer(games = state.visibleGames, focused = state.focusedIndex, page = 0, coverFor = { null }, info = null, categoryLabel = "All",
                        onSelect = { state = state.copy(focusedIndex = it) }, onOpen = {}, onPage = {}, onOpenAchievements = {}, onOpenScreenshot = { _, _ -> }, onOpenGuide = {}, onLoadMedia = {},
                        loop = loop, loopTick = state.loopTick, loopStep = state.loopStep)
                }
                HomeLayout.TILES -> TileHomeRow(games = state.visibleGames, art = emptyMap(), artOverrides = emptyMap(), focusedIndex = state.focusedIndex,
                    raProgress = emptyMap(), favorites = emptySet(), cardArtType = state.appearance.cardArtFor(), cardSize = state.appearance.cardSize,
                    dimmed = false, onFocus = { state = state.copy(focusedIndex = it) }, onOpen = {}, loop = loop, loopTick = state.loopTick, loopStep = state.loopStep)
                else -> StyleHome(layout, state, emptyMap(), emptyList(), actions)
            }
        }
        repeat(70) { frame() }
        if (layout == HomeLayout.BOX) {
            val until = System.nanoTime() + 15_000_000_000L; val first = games.take(3).map { it.stableKey }
            while (!BoxReady.warm.containsAll(first) && System.nanoTime() < until) { Thread.sleep(5); frame() }
            repeat(40) { frame() }
        }
        val found = mutableListOf<String>()
        var tick = 0
        fun press(d: Int) {
            tick++
            val to = if (loop) (state.focusedIndex + d).mod(n) else (state.focusedIndex + d).coerceIn(0, n - 1)
            state = state.copy(focusedIndex = to, loopTick = if (loop) state.loopTick + 1 else state.loopTick, loopStep = d)
        }
        fun watch(label: String, d: Int, length: Int, again: Map<Int, Int> = emptyMap()) {
            val live = mutableListOf<Track>(); val done = mutableListOf<Track>()
            places().forEach { (g, p) -> live += Track(g, 0, p) }
            film.clear(); val before = found.size
            var parts = nodeIds()
            val first = places(); var last = pixels(); val ch = FloatArray(length + 1)
            press(d)
            for (f in 1..length) {
                again[f]?.let { press(it) }
                frame()
                val now = places().toMutableList()
                // (nearest pairs first: two copies of one game stay two tracks, one that ends never takes over the other's place)
                val left = live.toMutableList()
                live.flatMap { t -> now.filter { it.first == t.game }.map { t to it } }.map { (t, c) -> Triple(t, c, (c.second - t.at.last()).getDistance()) }
                    .filter { it.third < 90f }.sortedBy { it.third }.forEach { (t, c, _) -> if (t in left && now.any { it === c }) { t.at += c.second; left.remove(t); now.removeAll { it === c } } }
                live -= left.toSet(); done += left
                now.forEach { (g, p) -> live += Track(g, f, p) }
                val px = pixels(); ch[f] = change(last, px); last = px
                // REBUILD: a large part of the screen thrown away and made again in one frame (a stall, and pictures that blink).
                val partsNow = nodeIds(); val fresh = partsNow.count { it !in parts }; val gone = parts.count { it !in partsNow }
                if (minOf(fresh, gone) >= 12 && minOf(fresh, gone) > partsNow.size * 0.3f) found += "$label REBUILD f$f ${minOf(fresh, gone)} of ${partsNow.size} parts made again"
                parts = partsNow
                if (shots) film += full!!.copy(android.graphics.Bitmap.Config.ARGB_8888, false)
            }
            if (again.isEmpty()) for (t in live + done) {
                if (t.at.size < 4) continue
                for ((axis, v) in listOf("x" to t.at.map { it.x }, "y" to t.at.map { it.y })) {
                    val a = v.first(); val e = v.last(); val go = e - a
                    val hi = v.max() - a; val lo = a - v.min()
                    if (abs(go) < 6f) { if (maxOf(hi, lo) > 12f && t in live) found += "$label WIGGLE ${t.game}$axis from f${t.from}: ${a.toInt()} -> ${(if (hi > lo) v.max() else v.min()).toInt()} -> ${e.toInt()}" }
                    else {
                        val wrong = if (go > 0) lo else hi; val over = (if (go > 0) hi else lo) - abs(go)
                        if (wrong > 8f) found += "$label WRONGWAY ${t.game}$axis from f${t.from}: ${a.toInt()} ${wrong.toInt()}px back, then -> ${e.toInt()} [${v.take(16).joinToString(" ") { "%.0f".format(it) }}]"
                        if (over > 10f && over > abs(go) / 6f && t in live) found += "$label OVERSHOOT ${t.game}$axis: ${a.toInt()} -> ${e.toInt()}, ${over.toInt()}px past"
                    }
                }
            }
            val peak = ch.max()
            for (f in 3 until length) {
                if (again.keys.any { f - it in 0..1 }) continue // (the second press answers at once)
                val around = maxOf(ch[f - 1], ch[f + 1])
                if (ch[f] > 1.2f && ch[f] > 3.5f * maxOf(around, 0.15f)) found += "$label ${if ((f - 3 until f).all { ch[it] < 0.15f }) "LATEPOP" else "POP"} f$f change ${"%.1f".format(ch[f])} (around ${"%.1f".format(ch[f - 1])} / ${"%.1f".format(ch[f + 1])}, most $peak)"
            }
            if (again.isNotEmpty()) {
                val after = places()
                for ((g, p) in first) if (after.filter { it.first == g }.none { (it.second - p).getDistance() < 4f }) found += "$label DRIFT $g from ${p.x.toInt()},${p.y.toInt()} to ${after.filter { it.first == g }.map { "${it.second.x.toInt()},${it.second.y.toInt()}" }}"
            }
            // (VOLTCAP_MOTION_SHOTS=film: every frame, to watch a move.)
            if (System.getenv("VOLTCAP_MOTION_SHOTS") == "film") film.forEachIndexed { k, b ->
                val dir = java.io.File("build/motion826/film").apply { mkdirs() }
                java.io.File(dir, "${layout}_n${n}_${if (loop) "loop" else "ends"}_${label.take(6)}_f%02d.png".format(k + 1)).outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            if (shots) found.drop(before).mapNotNull { Regex("POP f(\\d+)").find(it)?.groupValues?.get(1)?.toInt() }.forEach { f ->
                val dir = java.io.File("build/motion826").apply { mkdirs() }
                for (k in listOf(f - 1, f)) java.io.File(dir, "${layout}_n${n}_${if (loop) "loop" else "ends"}_${label.take(6)}_f%02d.png".format(k)).outputStream().use { film[k - 1].compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            if (System.getenv("VOLTCAP_MOTION_CURVE") != null) println("CURVE $layout n=$n loop=$loop $label ${ch.drop(1).joinToString(" ") { "%.1f".format(it) }}")
        }
        for ((i, d) in listOf(1, 1, 1, -1, -1).withIndex()) watch("press${i + 1}(${if (d > 0) "+" else "-"})", d, 45)
        watch("quick+-", 1, 60, mapOf(4 to -1))
        println("MOTION $layout n=$n loop=$loop at=$start found=${found.size}" + found.distinct().take(20).joinToString("") { "\n   MOTIONX $layout n=$n loop=$loop | $it" })
    }
}
