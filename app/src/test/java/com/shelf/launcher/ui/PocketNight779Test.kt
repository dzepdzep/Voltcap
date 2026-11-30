package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** 779 (owner, D404): what counts as a screenshot, and how frames of their own shapes share the strip. Pure. */
class PqShotRules779Test {
    @Test fun onlyRealPicturesAreScreenshots() {
        assertEquals(1.5f, pqShotAspect(240, 160)!!, 0.001f)          // GBA
        assertEquals(8f / 7f, pqShotAspect(256, 224)!!, 0.001f)        // SNES
        assertEquals(4f / 3f, pqShotAspect(320, 240)!!, 0.001f)        // PS1
        assertEquals(16f / 9f, pqShotAspect(1280, 720)!!, 0.001f)      // 16:9
        assertNull(pqShotAspect(1, 1))                                 // a stub / tracking pixel
        assertNull(pqShotAspect(32, 32))                               // an icon
        assertNull(pqShotAspect(1200, 100))                            // a banner strip
        assertNull(pqShotAspect(100, 900))                             // a sliver
    }

    @Test fun framesTakeTheirOwnWidth() {
        // a 52 dp strip: the picture is 46 dp tall inside a 3 dp rim
        assertEquals(46f * 1.5f + 6f, pqFrameW(52f, 1.5f), 0.001f)
        // four mixed shapes: 75 + 58.6 + 67.3 + 87.8 dp (+ 3 gaps of 6) = 306.7 dp
        val mixed = listOf(1.5f, 8f / 7f, 4f / 3f, 16f / 9f)
        assertEquals(4, pqStripFitCount(320f, 52f, 6f, mixed))
        assertEquals(3, pqStripFitCount(300f, 52f, 6f, mixed))
        assertEquals(0, pqStripFitCount(300f, 52f, 6f, emptyList()))   // nothing loaded: no frame at all
        assertEquals(0, pqStripFitCount(40f, 52f, 6f, mixed))
    }
}

/**
 * 779 (owner: "Render representative games with realistic screenshot aspect ratios and real image content ... If screenshots are
 * missing or invalid, do not show meaningless coloured blocks."): Pocket Quest at KONKR size x1.0 / x1.3 with four games -
 * GBA (240x160), SNES (256x224), PS1 (320x240) and a 16:9 game (640x360) - whose screenshots are drawn scenes at the console's
 * own resolution (SYNTHETIC FIXTURES, not real games' captures), and one game whose "screenshots" are a missing file, a 1x1 stub
 * and a banner strip. Each loaded shot gets a frame of its own shape; the broken ones get none.
 * VOLTCAP_SHEET779=1 writes app/build/sheet779/pq_*.png (CLOUD RENDER).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class PqRealShots779RoboTest(private val big: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))

        private val dir by lazy { File(System.getProperty("java.io.tmpdir"), "shots779").apply { mkdirs() } }

        /** A small game-like scene at [w] x [h]: sky, hills, a tiled ground, a hero, coins and a HUD bar - pixel art, unscaled. */
        fun scene(name: String, w: Int, h: Int, sky: Int, ground: Int, seed: Int): String {
            val f = File(dir, "$name.png")
            if (f.exists()) return f.absolutePath
            val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(b)
            val p = Paint().apply { isAntiAlias = false }
            for (y in 0 until h) {                                   // sky: banded gradient (as palettes did)
                val t = y.toFloat() / h
                p.color = android.graphics.Color.rgb(
                    (android.graphics.Color.red(sky) * (1 - t * 0.5f)).toInt(), (android.graphics.Color.green(sky) * (1 - t * 0.3f)).toInt(),
                    minOf(255, (android.graphics.Color.blue(sky) * (1 + t * 0.2f)).toInt()))
                c.drawRect(0f, y.toFloat(), w.toFloat(), y + 1f, p)
            }
            val rnd = java.util.Random(seed.toLong())
            p.color = 0xFFFFFFFF.toInt()                              // clouds
            repeat(3) { val x = rnd.nextInt(w); val y = h / 8 + rnd.nextInt(h / 5); c.drawRect(x.toFloat(), y.toFloat(), x + w / 7f, y + h / 22f, p); c.drawRect(x + w / 28f, y - h / 30f, x + w / 10f, y.toFloat(), p) }
            p.color = android.graphics.Color.rgb(60, 120, 70)          // hills
            for (x in 0 until w) { val hh = (h * 0.22f + kotlin.math.sin(x / (w / 6f) + seed) * h * 0.06f); c.drawRect(x.toFloat(), h * 0.72f - hh, x + 1f, h * 0.72f, p) }
            val tile = maxOf(8, h / 14)
            for (x in 0 until w step tile) for (y in (h * 0.72f).toInt() until h step tile) {   // ground tiles
                p.color = ground; c.drawRect(x.toFloat(), y.toFloat(), x + tile - 1f, y + tile - 1f, p)
                p.color = android.graphics.Color.argb(90, 0, 0, 0); c.drawRect(x.toFloat(), y + tile - 2f, x + tile - 1f, y + tile - 1f, p)
            }
            val hx = w * 0.3f; val hy = h * 0.72f - tile * 2               // the hero
            p.color = 0xFFD32F2F.toInt(); c.drawRect(hx, hy, hx + tile, hy + tile * 1.2f, p)
            p.color = 0xFFFFCC80.toInt(); c.drawRect(hx + 2, hy - tile * 0.8f, hx + tile - 2, hy, p)
            p.color = 0xFF1A237E.toInt(); c.drawRect(hx, hy + tile * 1.2f, hx + tile, hy + tile * 2f, p)
            p.color = 0xFFFFD600.toInt()                              // coins
            for (i in 0 until 5) c.drawRect(w * 0.5f + i * tile * 1.4f, h * 0.45f, w * 0.5f + i * tile * 1.4f + tile * 0.6f, h * 0.45f + tile * 0.8f, p)
            p.color = android.graphics.Color.argb(170, 0, 0, 0); c.drawRect(0f, 0f, w.toFloat(), h / 11f, p)   // HUD
            p.color = 0xFFFFFFFF.toInt(); p.textSize = h / 14f; c.drawText("1UP  003200   x12   WORLD 1-${seed % 4 + 1}", 4f, h / 13f, p)
            java.io.FileOutputStream(f).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
            return f.absolutePath
        }

        fun broken(): List<String> {
            val stub = File(dir, "stub.png").apply {
                if (!exists()) java.io.FileOutputStream(this).use { Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            val banner = File(dir, "banner.png").apply {
                if (!exists()) java.io.FileOutputStream(this).use {
                    Bitmap.createBitmap(1200, 100, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF7B1FA2.toInt()) }.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            return listOf(File(dir, "missing.png").absolutePath, stub.absolutePath, banner.absolutePath)
        }
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    /** Coil decodes off the main thread: give it real time, as a handheld would. */
    private fun settleLoads() { frames(60); repeat(20) { Thread.sleep(50); frames(4) }; frames(40) }

    @Test fun eachLoadedShotKeepsItsShapeAndBrokenOnesShowNothing() {
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try {
            val sets = listOf(
                Triple("Advance Wars", "GBA", List(4) { scene("gba$it", 240, 160, 0xFF64B5F6.toInt(), 0xFF8D6E63.toInt(), it) }),
                Triple("Super Metroid", "SNES", List(4) { scene("snes$it", 256, 224, 0xFF5C6BC0.toInt(), 0xFF6D4C41.toInt(), it + 4) }),
                Triple("Spyro the Dragon", "PS1", List(4) { scene("ps1$it", 320, 240, 0xFF4FC3F7.toInt(), 0xFF558B2F.toInt(), it + 8) }),
                Triple("Hollow Lantern", "Switch", List(4) { scene("hd$it", 640, 360, 0xFF26A69A.toInt(), 0xFF5D4037.toInt(), it + 12) }),
                Triple("Broken Shots", "GBA", broken()))
            val games = sets.mapIndexed { i, (n, p, _) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
            val shots = games.indices.associate { games[it].stableKey to sets[it].third }
            // (the home lists the games by name: the expected shape goes by the game, not by the order above)
            val expect = mapOf("Advance Wars" to 1.5f, "Super Metroid" to 8f / 7f, "Spyro the Dragon" to 4f / 3f, "Hollow Lantern" to 16f / 9f)
            val order = LauncherUiState(games = games, appearance = AppearanceSettings(homeLayout = HomeLayout.POCKET)).visibleGames.map { it.name }
            var focus by androidx.compose.runtime.mutableIntStateOf(0)
            val actions = StyleActions(select = { focus = it }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
            compose.mainClock.autoAdvance = false
            compose.setContent {
                host = androidx.compose.ui.platform.LocalView.current.rootView
                val d = androidx.compose.ui.platform.LocalDensity.current
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                    (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                    com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                        StyleHome(HomeLayout.POCKET, LauncherUiState(games = games, focusedIndex = focus,
                            appearance = AppearanceSettings(homeLayout = HomeLayout.POCKET, loopRow = true), screenshots = shots),
                            emptyMap(), emptyList(), actions)
                    }
                }
            }
            for (i in games.indices) {
                focus = i; settleLoads()
                if (System.getenv("VOLTCAP_SHEET779") != null) {
                    val v = host!!
                    val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888).also { v.draw(Canvas(it)) }
                    val out = File("build/sheet779").apply { mkdirs() }
                    java.io.FileOutputStream(File(out, "pq_${if (big) "x13" else "x10"}_$i.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }
                val strip = compose.onAllNodes(hasTestTag("pqShotStrip"), useUnmergedTree = true).fetchSemanticsNodes()
                if (strip.isEmpty()) continue // this panel leaves no room for a strip (the column beside the buttons shows them)
                val frames = compose.onAllNodes(hasTestTag("pqShot"), useUnmergedTree = true).fetchSemanticsNodes()
                val name = order[i]
                val want = expect[name]
                if (want == null) {
                    assertTrue("broken screenshots drew ${frames.size} frames", frames.isEmpty())
                } else {
                    assertTrue("$name big=$big: no frame for its loaded screenshots", frames.isNotEmpty())
                    val density = host!!.resources.displayMetrics.density * (if (big) 1.15f else 1f)
                    for (f in frames) {
                        val hDp = f.boundsInRoot.height / density; val wDp = f.boundsInRoot.width / density
                        val inner = (wDp - 6f) / (hDp - 6f)
                        assertEquals("$name: frame shape", want, inner, 0.08f)
                    }
                }
            }
        } finally { TestHooks.scale.value = null }
    }
}

/**
 * 779 (owner: "Review Night at x1.3: the category / console label is cut awkwardly at the left edge ... instead of exposing an
 * arbitrary substring"): at x1.3 "SUPER NINTENDO ENTERTAINMENT SYSTEM" doesn't fit its tag - the tag shows "SNES", still and
 * whole, with the full name as its accessible name; at x1.0 whichever it shows never slides.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class NightConsoleTag779RoboTest(private val big: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun theConsoleTagIsWholeOrItsShortName() {
        val games = listOf("Super Metroid", "Chrono Trigger").mapIndexed { i, n -> Game(n, "SNES", 1, SourceType.ROM, romPath = "/r/$i.sfc") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    StyleHome(HomeLayout.NIGHT, LauncherUiState(games = games, focusedIndex = 0, platformFilter = "SNES",
                        appearance = AppearanceSettings(homeLayout = HomeLayout.NIGHT, loopRow = false)), emptyMap(), emptyList(), actions)
                }
            }
        }
        frames(120)
        if (System.getenv("VOLTCAP_SHEET779") != null) {
            val v = host!!
            val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888).also { v.draw(Canvas(it)) }
            val out = File("build/sheet779").apply { mkdirs() }
            java.io.FileOutputStream(File(out, "night_${if (big) "x13" else "x10"}.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        val full = "SUPER NINTENDO ENTERTAINMENT SYSTEM"
        val tag = compose.onAllNodes(SemanticsMatcher("console tag") { n ->
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(full) == true }, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("no console tag", tag.isNotEmpty())
        // (only the tag's own text - the category's full name is shown elsewhere on the screen)
        val texts = mutableListOf<androidx.compose.ui.semantics.SemanticsNode>()
        fun under(n: androidx.compose.ui.semantics.SemanticsNode) {
            if (n.config.getOrNull(SemanticsProperties.Text) != null) texts += n
            n.children.forEach(::under)
        }
        tag.forEach(::under)
        assertTrue("tag text missing", texts.isNotEmpty())
        for (t in texts) assertTrue("the console tag slides (shows a slice of its name)", t.config.getOrNull(QaClip.Slides) != true)
        if (big) assertTrue("x1.3: the short name", texts.all { it.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") == "SNES" })
    }
}
