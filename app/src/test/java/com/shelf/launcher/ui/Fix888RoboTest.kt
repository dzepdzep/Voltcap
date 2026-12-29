package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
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

/** 888: the Flip 2 findings of qa-887 (D870's and D876's rests, D879 to D884). CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class Fix888RoboTest {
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
        return File(File("build/fix888").apply { mkdirs() }, "$name.png").also { f -> java.io.FileOutputStream(f).use { m.compress(Bitmap.CompressFormat.PNG, 100, it) } }.absolutePath
    }
    private fun nodes(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>(); fun walk(s: SemanticsNode) { out += s; s.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk); return out
    }
    private fun said(name: String): List<Rect> = nodes().filter { n -> n.layoutInfo.isPlaced && n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(name, true) } == true }
        .map { it.boundsInRoot }.filter { it.width > 1f && it.height > 1f }
    private val none = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})

    private fun press(l: HomeLayout, code: Int, focus: Int, n: Int, set: (Int) -> Unit): Boolean {
        var took = false
        for (act in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) styleHomeKey(androidx.compose.ui.input.key.KeyEvent(android.view.KeyEvent(act, code)), l, n, focus, set, {}, {}).let { if (act == android.view.KeyEvent.ACTION_DOWN) took = it }
        return took
    }

    /** D882: Panels, two games, Endless: the game you leave goes left with ▶, right with ◀, on every press. */
    @Test fun panelsWithTwoGamesGoesTheWayYouPress() {
        val games = listOf("Alpha Run", "Beta Quest").mapIndexed { i, n -> Game(n, "GameCube", 1, SourceType.ROM, romPath = "/r/$i.iso") }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = HomeLayout.PANELS, loopRow = true)))
        val go = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { StyleHome(HomeLayout.PANELS, state, emptyMap(), emptyList(), go) }
        frames(90)
        val bad = mutableListOf<String>()
        for ((i, right) in listOf(true, true, true, true, false, false, false).withIndex()) {
            val next = games[1 - state.focusedIndex].name; val was = state.focusedIndex
            val lead = said(next).filter { it.width > 20f }.map { it.left }
            compose.runOnUiThread { press(HomeLayout.PANELS, if (right) android.view.KeyEvent.KEYCODE_DPAD_RIGHT else android.view.KeyEvent.KEYCODE_DPAD_LEFT, state.focusedIndex, 2) { state = state.copy(focusedIndex = it) } }
            assertTrue("press $i moved", state.focusedIndex != was)
            val v0 = said(games[was].name).map { it.left }
            frames(5); val v1 = said(games[was].name).map { it.left }
            println("888 panels press ${i + 1} right=$right '${games[was].name}' $v0 -> $v1 (next stood at $lead)")
            // (the panels are laid out by their place: a step to the right takes every one of them to the left)
            val moved = v1.min() - v0.max()
            if (if (right) moved > 1f else moved < -1f) bad += "press ${i + 1} ${if (right) "right" else "left"}: moved $moved"
            frames(80)
        }
        assertEquals(emptyList<String>(), bad)
    }

    /** D882, everywhere: a layout that moves the games with its own keys round the end says which way it went, or draws no endless row. */
    @Test fun everyOwnKeySaysWhichWayItWent() {
        val games = listOf("Alpha Run", "Beta Quest").mapIndexed { i, n -> Game(n, "SNES", 1, SourceType.ROM, romPath = "/r/$i.sfc") }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = HomeLayout.PANELS, loopRow = true)))
        val go = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.runtime.key(state.appearance.homeLayout) { StyleHome(state.appearance.homeLayout, state, emptyMap(), emptyList(), go) } }
        val silent = sortedSetOf<String>()
        for (l in HomeLayout.entries.filter { it.styleHome && endlessApplies(it) }) {
            compose.runOnUiThread { state = state.copy(focusedIndex = 0, appearance = state.appearance.copy(homeLayout = l)) }; frames(12)
            for (code in listOf(android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_DOWN, android.view.KeyEvent.KEYCODE_DPAD_UP)) {
                val f = state.focusedIndex; val w = StyleLoop.walked to StyleLoop.tick
                compose.runOnUiThread { press(l, code, f, 2) { state = state.copy(focusedIndex = it) } }
                if (state.focusedIndex != f && w == StyleLoop.walked to StyleLoop.tick) silent += l.name
                frames(12)
            }
        }
        println("888 own keys without word: $silent")
        // (Lists, pages and single pictures: they move by the game's own number, none goes round a drawn row; Channel grid and Night menu say it where they go round.)
        assertEquals(emptySet<String>(), silent - setOf("BLADES", "MAGAZINE", "CAMERA", "GREENCORE", "BUBBLES", "TERMINAL", "POCKET_CLASSIC", "BOX", "CHAN", "FILESELECT", "MEMCARD", "SHOP", "STORAGE", "NIGHT"))
    }

    /** D880: Up / Down held over games without a picture: one with a bright picture leaves the ground alone; let go, it comes. */
    @Test fun heroHeldDoesNotFlicker() {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val url = picture("hero", 1280, 720, 0xFFEEEEEE.toInt(), 0xFFDDCCAA.toInt())
        val a = Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/m.sfc"); val rich = Game("Gold Rush", "GBA", 1, SourceType.ROM, romPath = "/r/g.gba"); val b = Game("Dry Land", "SNES", 1, SourceType.ROM, romPath = "/r/d.sfc")
        var at by mutableStateOf<Pair<Game, String?>>(rich to url)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.size(640.dp, 400.dp).background(Color.Black)) { HeroCarouselBackdrop(at.second, null, gameKey = at.first.stableKey, game = at.first) }
        }
        repeat(8) { frames(4, 10) } // (its picture is in memory from here on)
        fun light(): Int { val m = hardwareShot(host!!); var s = 0L; var n = 0; for (y in 20 until 180 step 8) for (x in 330 until 620 step 8) { val p = m.getPixel(x, y); s += (p shr 16 and 255) + (p shr 8 and 255) + (p and 255); n += 3 }; return (s / n).toInt() }
        val bright = light()
        compose.runOnUiThread { at = a to null }; frames(60); val ground = light()
        println("888 hero bright=$bright ground=$ground"); assertTrue("$bright over $ground", bright > ground + 15)
        val seen = mutableListOf<Int>()
        try {
            for (i in 0 until 12) {
                StepPace.key(true, i + 1)
                compose.runOnUiThread { at = when (i % 3) { 0 -> a to null; 1 -> rich to url; else -> b to null } }
                repeat(6) { frames(1, 4); seen += light() }
            }
            println("888 hero held: bright=$bright ground=$ground $seen")
            assertTrue("a flicker while held: $seen", seen.max() < ground + 8)
            compose.runOnUiThread { at = rich to url }; frames(4)
        } finally { StepPace.key(false, 0) }
        repeat(20) { frames(4, 5) }
        assertTrue("let go, the picture comes", light() > ground + 15)
    }

    /** D881: a lit key lifted above its row is whole (the row cuts at its sides only). */
    @Test fun aLiftedKeyIsNotCutByItsRow() {
        compose.mainClock.autoAdvance = false
        compose.setContent { Box(Modifier.fillMaxSize().background(Color.Black)) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.padding(top = 40.dp).width(300.dp)) { UniformKeyRow(listOf(WinAction("Play", androidx.compose.material.icons.Icons.Filled.PlayArrow, {})), 8.dp) {
                Box(Modifier.size(50.dp).graphicsLayer { translationY = -6f }.background(Color.Red)) } }
        } }
        frames(10)
        val m = hardwareShot(host!!); val red = (20..100).filter { y -> (5 until 300 step 5).any { x -> m.getPixel(x, y) == android.graphics.Color.RED } }
        assertEquals("its top, 6 px over the row's", 34, red.first())
    }

    /** D876: a console without discs of its own: its printed disc whole in the first frame once made ahead. */
    @Test fun theDiscIsPrintedInItsFirstFrame() {
        Features.discSpin.value = false
        val cover = picture("cover", 600, 860, 0xFFAA5533.toInt(), 0xFFAA5533.toInt())
        val g = Game("Tetris", "GB", 1, SourceType.ROM, romPath = "/r/t.gb")
        val st = LauncherUiState(games = listOf(g), art = mapOf(g.stableKey to GameArt(gridUrl = cover, heroUrl = null, logoUrl = null)), appearance = AppearanceSettings(homeLayout = HomeLayout.DISCS))
        away { warmLanding(ctx, st, listOf(g)) }; for (i in 1..50) { Thread.sleep(10); shadowOf(Looper.getMainLooper()).idle() }
        var on by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        compose.setContent { Box(Modifier.fillMaxSize().background(Color.Black)) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            if (on) StyleHome(HomeLayout.DISCS, st, st.art, emptyList(), none)
        } }
        frames(3); compose.runOnUiThread { on = true }
        fun print(): Int { val b = hardwareShot(host!!); var n = 0; for (y in 60 until 400 step 4) for (x in 0 until 320 step 4) { val p = b.getPixel(x, y); if ((p shr 16 and 255) > 130 && (p shr 8 and 255) in 50..125 && (p and 255) < 95) n++ }; return n }
        fun keep(n: String) { java.io.FileOutputStream(File("build/fix888/" + n + ".png")).use { o -> hardwareShot(host!!).compress(Bitmap.CompressFormat.PNG, 100, o) } }
        frames(1); val first = print(); keep("disc1")
        val steps = (1..12).map { frames(1, 3); print() }
        frames(60, 5); val last = print(); keep("disc9")
        println("888 disc steps " + steps)
        println("888 disc: printed points first $first last $last")
        assertTrue("printed at all", last > 40); assertTrue("first $first, then $last", first >= last * 0.8f)
    }

    /** D876, D884: Spotlight's square tile: its name in place in the first frame, and a cover still being read leaves the tile its colour, not black. */
    @Test fun spotlightsFirstFrame() {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val g = Game("Super Mario 3D Land", "3DS", 200, SourceType.ROM, romPath = "/r/l.3ds")
        val slow = picture("late", 600, 860, 0xFF808080.toInt(), 0xFF808080.toInt())
        val st = LauncherUiState(games = listOf(g), art = mapOf(g.stableKey to GameArt(gridUrl = slow, heroUrl = null, logoUrl = null)), appearance = AppearanceSettings(homeLayout = HomeLayout.SPOT))
        var on by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        compose.setContent { Box(Modifier.fillMaxSize().background(Color.Black)) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            if (on) StyleHome(HomeLayout.SPOT, st, st.art, emptyList(), none)
        } }
        frames(3); compose.runOnUiThread { on = true }; frames(1)
        val words = said("3D LAND"); val x0 = words.map { it.left }
        val shot = hardwareShot(host!!); val tile = nodes().mapNotNull { n -> n.config.getOrNull(SemanticsProperties.ContentDescription)?.takeIf { d -> d.any { it.contains("3D Land") } }?.let { n.boundsInRoot } }.filter { it.width > 30f }
        frames(60, 5)
        val x1 = said("3D LAND").map { it.left }
        println("888 spot name $x0 then $x1, tile $tile")
        assertTrue(x0.isNotEmpty() && tile.isNotEmpty()); assertEquals(x1.min(), x0.min(), 2f)
        val r = tile.first(); val p = shot.getPixel(r.center.x.toInt(), r.center.y.toInt())
        assertTrue("the waiting tile is black: ${Integer.toHexString(p)}", (p shr 16 and 255) + (p shr 8 and 255) + (p and 255) > 45)
    }

    /** D879, D883: the sign asks for white where a logo is dark; no Endless switch where every row stops at its ends. */
    @Test fun darkLogosAndRowsThatStop() {
        for (p in listOf("GB", "GBC", "GBA")) assertTrue(p, PlatformLogos.whiteOnDark(p))
        assertTrue(File("src/main/java/com/shelf/launcher/ui/StyleRentalShop.kt").readText().contains("tint = if (PlatformLogos.whiteOnDark(plat)) Color.White else null"))
        for (l in listOf(HomeLayout.CINEMA, HomeLayout.ARCTIC)) assertTrue("$l", !endlessApplies(l))
    }

    /** D870: Consoles' heading in the light theme on its pale ground (#CDCFCF on the Flip 2). */
    @Test fun consolesHeadingReadsOnAPaleGround() {
        val games = listOf("Chrono Trigger", "Star Fox", "Earthbound").mapIndexed { i, n -> Game(n, "SNES", 30 * i, SourceType.ROM, romPath = "/r/$i.rom") }
        compose.mainClock.autoAdvance = false
        compose.setContent { ShelfLauncherTheme(appTheme = AppTheme.LOBBY) { Box(Modifier.fillMaxSize().background(Color(0xFFCDCFCF))) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            StyleHome(HomeLayout.CONSOLES, LauncherUiState(games = games, focusedIndex = 1, appearance = AppearanceSettings(homeLayout = HomeLayout.CONSOLES)), emptyMap(), emptyList(), none)
        } } }
        frames(60)
        val r = said("3 games").first(); val b = hardwareShot(host!!)
        val lum = buildList { for (y in r.top.toInt() until r.bottom.toInt()) for (x in r.left.toInt() until r.right.toInt()) add(androidx.core.graphics.ColorUtils.calculateLuminance(b.getPixel(x, y))) }.sorted()
        val ratio = (lum.last() + 0.05) / (lum[lum.size / 2] + 0.05)
        println("888 consoles heading $ratio"); assertTrue("$ratio : 1", ratio >= 3.0)
    }
}
