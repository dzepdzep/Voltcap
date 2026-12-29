package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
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

/** 886: the Flip 2 findings of qa-884 (D867, D872). CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h400dp-mdpi")
internal class Fix886RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private var shown by mutableStateOf<Pair<Game, String?>?>(null)

    @org.junit.Before fun start() { Features.warmUiStores(); TestHooks.previewOnly = true; StyleArtFailed.clear(); DerivedArt.clear(); CaseBands.cache.evictAll()
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>() // (the app's own cutter of whole wraps)
        coil.Coil.setImageLoader(coil.ImageLoader.Builder(ctx).components { add(BoxCropInterceptor()) }.build())
    }

    private fun frames(n: Int, sleep: Long = 0) = repeat(n) {
        if (sleep > 0) Thread.sleep(sleep)
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun game(n: String, p: String) = Game(n, p, 200, SourceType.ROM, romPath = "/r/$n (USA).rom")
    /** A cover file: colours in stripes, each [Pair.first] of the width wide. */
    private fun cover(name: String, w: Int, h: Int, vararg stripes: Pair<Float, Int>): String {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = android.graphics.Canvas(b); var x = 0f; val p = android.graphics.Paint()
        for ((k, col) in stripes) { p.color = col; c.drawRect(x, 0f, x + k * w, h.toFloat(), p); x += k * w }
        p.color = android.graphics.Color.BLACK; for (i in 0..6) c.drawRect(0f, h * (0.1f + i * 0.13f), w.toFloat(), h * (0.11f + i * 0.13f), p)
        return File(File("build/fix886").apply { mkdirs() }, "$name.png").also { f -> java.io.FileOutputStream(f).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }.absolutePath
    }
    private fun stage() {
        compose.mainClock.autoAdvance = false
        compose.setContent { Box(Modifier.fillMaxSize().background(Color.Black)) {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            shown?.let { (g, c) -> androidx.compose.runtime.key(g.stableKey) { Case3D(g, c, emptyList(), 0f, case3dAspect(g, false), Modifier.size(300.dp, 380.dp), pitch = 0f, realFront = true) } }
        } }
        frames(3)
    }
    /** The different pictures the case goes through from the moment it is put there (as distinct frames, the last one the one that stays). */
    private fun looks(name: String, g: Game, c: String?, sleep: Long = 6): List<Bitmap> {
        compose.runOnUiThread { shown = g to c }; val out = ArrayList<Bitmap>()
        repeat(60) { frames(1, sleep); val b = hardwareShot(host!!); if (out.isEmpty() || differs(out.last(), b) > 0.01f) out += b }
        out.forEachIndexed { i, b -> java.io.FileOutputStream("build/fix886/${name}_$i.png").use { b.compress(Bitmap.CompressFormat.PNG, 90, it) } }
        println("886 $name: ${out.size} looks"); return out
    }
    private fun differs(a: Bitmap, b: Bitmap): Float {
        // (the front only: its spine and mirror come by themselves)
        val x0 = a.width * 20 / 100; val w = a.width * 35 / 100; val y0 = a.height * 20 / 100; val h = a.height * 45 / 100
        val p = IntArray(w * h); val q = IntArray(w * h); a.getPixels(p, 0, w, x0, y0, w, h); b.getPixels(q, 0, w, x0, y0, w, h)
        return p.indices.count { i -> (0..16 step 8).any { kotlin.math.abs((p[i] shr it and 255) - (q[i] shr it and 255)) > 12 } } / p.size.toFloat()
    }

    /** D867: a case made ahead has its whole front, with its console's band, in its first frame; so has one with a drawn front. */
    @Test fun aCaseMadeAheadIsWholeInItsFirstFrame() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val gc = game("Donkey Konga", "GC") to cover("gc", 600, 860, 0.5f to 0xFFCC2244.toInt(), 0.5f to 0xFF2266CC.toInt())
        val gb = game("Tetris", "GB") to null
        val sat = game("Nights into Dreams", "Saturn") to cover("sat", 1240, 860, 0.47f to 0xFFCC2222.toInt(), 0.06f to 0xFFFFFFFF.toInt(), 0.47f to 0xFF22AA44.toInt())
        val wide = game("Rhyme Rider", "Saturn") to cover("wide", 1240, 860, 1f to 0xFFDD8822.toInt())
        // (Not on this thread: the pictures' loader needs it.)
        val job = CoroutineScope(Dispatchers.Default).launch { warmCaseFaces(ctx, listOf(gc, gb, sat, wide).map { (g, c) -> CaseWarm(g, c, emptyList(), true) }) }
        for (i in 1..1000) { if (job.isCompleted) break; Thread.sleep(10); shadowOf(Looper.getMainLooper()).idle() }
        assertTrue("made ahead", job.isCompleted)
        stage()
        for ((n, x) in listOf("gc" to gc, "gb" to gb, "sat" to sat, "wide" to wide)) assertEquals("$n: the first frame is not the one that stays", 1, looks("ahead_$n", x.first, x.second).size)
    }

    /** D872: a case nobody made ready goes from its waiting colour to its front, once: never a front without its band first, nor the whole wrap. */
    @Test fun aCaseGetsItsFrontOnce() {
        stage(); val bad = ArrayList<String>()
        for ((n, x) in listOf(
            "gc" to (game("Pikmin", "GC") to cover("gc2", 600, 860, 0.5f to 0xFFCC2244.toInt(), 0.5f to 0xFF2266CC.toInt())),
            "gb" to (game("Kirby", "GB") to null),
            "sat" to (game("Panzer Dragoon", "Saturn") to cover("sat2", 1240, 860, 0.47f to 0xFFCC2222.toInt(), 0.06f to 0xFFFFFFFF.toInt(), 0.47f to 0xFF22AA44.toInt())),
        )) looks("cold_$n", x.first, x.second).size.let { if (it > 2) bad += "$n $it" }
        assertTrue("more than waiting, front: $bad", bad.isEmpty())
    }

    /** D872: another cover for the same game: the one it had stays until the new one is made, no empty case between. */
    @Test fun theOldFrontStaysUntilTheNewOne() {
        stage(); val g = game("Ico", "PS2")
        looks("swap_a", g, cover("a", 600, 860, 1f to 0xFFCC2244.toInt()))
        assertEquals("old, new", 2, looks("swap_b", g, cover("b", 600, 860, 1f to 0xFF2266CC.toInt())).size)
    }

    /** D867: with a category change the old game's name is gone in the first frame; between two games of one category it still fades. */
    @Test fun theNameGoesWithTheCategory() {
        compose.mainClock.autoAdvance = false; var name by mutableStateOf("Pokemon Silver")
        compose.setContent { GameContent(name, transitionSpec = { unlessCategoryChange { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) } }) { Text(it) } }
        frames(3); compose.runOnUiThread { CategorySlide.markChange(); name = "Donkey Konga" }; frames(1)
        fun n(t: String) = compose.onAllNodesWithText(t).fetchSemanticsNodes().size
        assertEquals(0 to 1, n("Pokemon Silver") to n("Donkey Konga"))
        CategorySlide.endChange(); frames(2); compose.runOnUiThread { name = "Pikmin" }; frames(2)
        assertEquals(1 to 1, n("Donkey Konga") to n("Pikmin"))
    }
}
