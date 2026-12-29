package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** 887: the Flip 2 findings of qa-886 (D870's rest, D874 to D878). CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class Fix887RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private val ctx get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    @org.junit.Before fun start() {
        Features.warmUiStores(); TestHooks.previewOnly = true; StyleArtFailed.clear(); DerivedArt.clear(); Features.endlessFill.value = false
        coil.Coil.setImageLoader(coil.ImageLoader.Builder(ctx).components { add(BoxCropInterceptor()); add(SharedArtInterceptor(styleArtPx(ctx))) }.build())
    }
    @org.junit.After fun end() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }

    private fun frames(n: Int, sleep: Long = 0) = repeat(n) {
        if (sleep > 0) Thread.sleep(sleep)
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun away(work: suspend () -> Unit) { // (not on this thread: the pictures' loader needs it)
        val job = CoroutineScope(Dispatchers.Default).launch { work() }
        for (i in 1..1000) { if (job.isCompleted) break; Thread.sleep(10); shadowOf(Looper.getMainLooper()).idle() }
        assertTrue("made ahead", job.isCompleted)
    }
    private fun picture(name: String, w: Int, h: Int, a: Int, b: Int): String {
        val m = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = android.graphics.Canvas(m); c.drawColor(a)
        val p = android.graphics.Paint().apply { color = b }; for (i in 0..5) c.drawRect(w * i / 6f, 0f, w * (i + 0.5f) / 6f, h.toFloat(), p)
        return File(File("build/fix887").apply { mkdirs() }, "$name.png").also { f -> java.io.FileOutputStream(f).use { m.compress(Bitmap.CompressFormat.PNG, 100, it) } }.absolutePath
    }
    private fun nodes(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>(); fun walk(s: SemanticsNode) { out += s; s.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk); return out
    }
    private fun said(name: String): List<Rect> = nodes().filter { n -> n.layoutInfo.isPlaced && n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(name, true) } == true }
        .map { it.boundsInRoot }.filter { it.width > 1f && it.height > 1f }
    private val none = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})

    /** D874: from a game without a picture to one with: no black frame on the way. */
    @Test fun heroKeepsItsGroundUntilThePictureIsDrawn() {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val url = picture("hero", 1280, 720, 0xFFEEEEEE.toInt(), 0xFFDDCCAA.toInt())
        val plain = Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/m.sfc"); val rich = Game("Gold Rush", "GBA", 1, SourceType.ROM, romPath = "/r/g.gba")
        var at by mutableStateOf<Pair<Game, String?>>(plain to null)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.size(640.dp, 400.dp).background(Color.Black)) { HeroCarouselBackdrop(at.second, null, gameKey = at.first.stableKey, game = at.first) }
        }
        repeat(8) { frames(4, 10) }
        fun light(): Int { val b = hardwareShot(host!!); var s = 0L; var n = 0; for (y in 20 until 180 step 8) for (x in 330 until 620 step 8) { val p = b.getPixel(x, y); s += (p shr 16 and 255) + (p shr 8 and 255) + (p and 255); n += 3 }; return (s / n).toInt() }
        val ground = light(); assertTrue("the plain ground is lit ($ground)", ground > 12)
        compose.runOnUiThread { at = rich to url }
        val seen = (1..60).map { frames(1, 5); light() }
        println("887 hero ground=$ground then $seen")
        assertTrue("the picture came", seen.last() > ground + 15)
        assertTrue("brighter than it stays, for a moment: $seen", seen.max() <= seen.last() * 1.15f)
        assertTrue("darker than the ground on the way: $seen", seen.min() >= ground * 0.8f)
    }

    /** D875: two games, Endless on: every ▼ goes one way (the next game comes from below, never from above); ▲ the other. */
    @Test fun crossWithTwoGamesGoesTheWayYouPress() {
        val games = listOf("Alpha Run", "Beta Quest").mapIndexed { i, n -> Game(n, "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = HomeLayout.CROSS, loopRow = true)))
        compose.mainClock.autoAdvance = false
        compose.setContent { StyleHome(HomeLayout.CROSS, state, emptyMap(), emptyList(), none) }
        frames(90)
        val bad = mutableListOf<String>()
        for ((i, down) in listOf(true, true, true, true, false, false, false).withIndex()) {
            val left = games[state.focusedIndex].name; val y0 = said(left).minOf { it.top }
            compose.runOnUiThread { for (act in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) styleHomeKey(
                androidx.compose.ui.input.key.KeyEvent(android.view.KeyEvent(act, if (down) android.view.KeyEvent.KEYCODE_DPAD_DOWN else android.view.KeyEvent.KEYCODE_DPAD_UP)),
                HomeLayout.CROSS, 2, state.focusedIndex, { state = state.copy(focusedIndex = it) }, {}, {}) }
            frames(4) // (a few frames in: the game you leave goes up with ▼, down with ▲)
            val y = said(left).map { it.top }
            val moved = y.minByOrNull { kotlin.math.abs(it - y0) }?.minus(y0)
            if (moved != null && (if (down) moved > 1f else moved < -1f)) bad += "press ${i + 1} ${if (down) "down" else "up"}: '$left' went $moved ($y0 -> $y)"
            frames(60)
        }
        assertEquals(emptyList<String>(), bad)
    }

    /** D876: an app with only its icon: its case is whole in the first frame when it was made ahead. */
    @Test fun anAppsCaseIsWholeInItsFirstFrame() {
        val pkg = "com.example.iconapp"
        val icon = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888).also { it.eraseColor(0xFFF4511E.toInt()) }
        shadowOf(ctx.packageManager).installPackage(android.content.pm.PackageInfo().apply { packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg } })
        shadowOf(ctx.packageManager).setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, icon)); AppIconCache.invalidate(pkg)
        val g = Game("Icon App", "Android", 200, SourceType.APP, packageName = pkg)
        away { warmCaseFaces(ctx, listOf(CaseWarm(g, null, emptyList(), true))) }
        var on by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        compose.setContent { Box(Modifier.fillMaxSize().background(Color.Black)) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            if (on) Case3D(g, null, emptyList(), 0f, case3dAspect(g, false), Modifier.size(300.dp, 380.dp), pitch = 0f, realFront = true)
        } }
        frames(3); compose.runOnUiThread { on = true }
        fun orange(): Int { val b = hardwareShot(host!!); var n = 0; for (y in 0 until 380 step 4) for (x in 0 until 300 step 4) { val p = b.getPixel(x, y); if ((p shr 16 and 255) > 150 && (p shr 8 and 255) in 30..140 && (p and 255) < 90) n++ }; return n }
        frames(1); val first = orange(); frames(60, 5); val last = orange()
        println("887 app case: icon points first $first last $last")
        assertTrue("its icon is on it at all", last > 50)
        assertTrue("first $first, then $last", first >= last * 0.8f)
    }

    /** D876: what Disc station and Storage boxes ask for on arrival is in memory under the name they ask for it by. */
    @Test fun theNextCategorysPicturesAreReadyByTheirNames() {
        val cover = picture("cover", 600, 860, 0xFF3355AA.toInt(), 0xFFAA5533.toInt()); val logo = picture("logo", 400, 120, 0xFFFFFFFF.toInt(), 0xFF000000.toInt())
        val g = Game("Pokemon Silver", "GBC", 1, SourceType.ROM, romPath = "/r/s.gbc")
        fun st(l: HomeLayout) = LauncherUiState(games = listOf(g), art = mapOf(g.stableKey to GameArt(gridUrl = cover, heroUrl = null, logoUrl = logo)), appearance = AppearanceSettings(homeLayout = l))
        val cache = coil.Coil.imageLoader(ctx).memoryCache!!; val px = styleArtPx(ctx)
        fun ready(k: coil.memory.MemoryCache.Key?): Boolean { for (i in 1..200) { if (k != null && cache[k] != null) return true; Thread.sleep(10); shadowOf(Looper.getMainLooper()).idle() }; return false }
        away { warmLanding(ctx, st(HomeLayout.DISCS), listOf(g)) }
        assertTrue("the disc's label", ready(styleArtRequest(ctx, cover, px, still = true).memoryCacheKey))
        assertTrue("the logo", ready(styleArtRequest(ctx, logo, px).memoryCacheKey))
        away { warmLanding(ctx, st(HomeLayout.STORAGE), listOf(g)) }
        assertTrue("the sprite", ready(coil.memory.MemoryCache.Key(softKey(96, cover, true))))
        away { warmLanding(ctx, st(HomeLayout.SPOT), listOf(g)) }
        assertTrue("the card", ready(styleArtRequest(ctx, cover, px, trim = true).memoryCacheKey))
    }

    /** D877: a centred part whose text changes is centred in the very frame of the change. */
    @Test fun aPartIsPlacedByItsOwnWidth() {
        var w by mutableStateOf(280.dp)
        compose.mainClock.autoAdvance = false
        compose.setContent { Box(Modifier.fillMaxSize()) { MovableWidget("qa887.part", Alignment.TopCenter, PaddingValues(0.dp), defaultFrac = 0.5f to 0.1f) { Box(Modifier.testTag("part").width(w).height(30.dp)) } } }
        frames(5)
        fun mid() = compose.onNodeWithTag("part", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center.x
        val at = mid(); assertEquals(320f, at, 4f)
        for (next in listOf(90.dp, 280.dp, 150.dp)) {
            compose.runOnUiThread { w = next }; frames(1); assertEquals("$next, first frame", at, mid(), 2f)
            frames(3); assertEquals("$next, then", at, mid(), 2f)
        }
    }

    /** D870: the light theme's homes: the lit name in Grid and the small counts read on the mid grey the Flip 2 showed (#9A9A9A). */
    @Test fun litNamesAndCountsReadOnTheLightThemesGround() {
        val games = listOf("Chrono Trigger" to "SNES", "Shenmue" to "DC", "Pikmin" to "GC").mapIndexed { i, (n, p) -> Game(n, p, 30 * i, SourceType.ROM, romPath = "/r/$i.rom") }
        var layout by mutableStateOf(HomeLayout.GRID); val ground = Color(0xFF9A9A9A); val bad = mutableListOf<String>()
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme(appTheme = AppTheme.LOBBY) { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(ground)) {
            val st = LauncherUiState(games = games, focusedIndex = 1, lastPlayedAt = games.associate { it.stableKey to 1_780_000_000_000L }, appearance = AppearanceSettings(homeLayout = layout))
            if (layout == HomeLayout.GRID) HomeGameGrid(games = games, focus = 1, art = emptyMap(), overrides = emptyMap(), physicalMedia = emptyMap(), screenshots = emptyMap(), cardArtType = st.appearance.cardArtType,
                onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {}, modifier = Modifier.fillMaxSize())
            else StyleHome(layout, st, emptyMap(), emptyList(), none)
        } } } }
        for ((l, what) in listOf(HomeLayout.GRID to Regex("Shenmue"), HomeLayout.CONSOLES to Regex(".*3 games"), HomeLayout.LIBRARY to Regex("3"), HomeLayout.TIMELINE to Regex("3 games"), HomeLayout.BAR to Regex("3"))) {
            compose.runOnUiThread { layout = l }; frames(60)
            val inks = nodes().mapNotNull { TextContrast883.inkOf(it) }.filter { what.matches(it.first.trim()) }
            assertTrue("$l: ${what.pattern} not found", inks.isNotEmpty())
            for ((t, c) in inks) { val white = c.red > 0.95f && c.green > 0.95f && c.blue > 0.95f && c.alpha > 0.9f; if (!white) bad += "$l '$t' $c" }
        }
        assertEquals(emptyList<String>(), bad)
    }

    /** D878: a message is laid over the home, never a line of its page (that pushed the Voltcap row and Tiles down and up). */
    @Test fun aMessageNeverMovesTheHome() {
        val s = File("src/main/java/com/shelf/launcher/ui/LauncherScreen.kt").readText()
        assertEquals(1, Regex("state\\.statusMessage\\?\\.let").findAll(s).count())
        assertTrue(!s.contains("|| styleLayout) state.statusMessage?.let"))
    }
}
