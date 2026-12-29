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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.foundation.layout.fillMaxHeight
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

/** 891: the Flip 2 findings of qa-890 (D890 to D893). CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class Fix891RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    /** Pictures named "late" take their time, as a first download does. */
    private object Late : coil.intercept.Interceptor {
        @Volatile var hold = true
        override suspend fun intercept(chain: coil.intercept.Interceptor.Chain): coil.request.ImageResult {
            if (chain.request.data.toString().contains("late")) while (hold) kotlinx.coroutines.delay(5)
            return chain.proceed(chain.request)
        }
    }
    private val ctx get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    @org.junit.Before fun start() {
        Late.hold = true
        Features.warmUiStores(); TestHooks.previewOnly = true; StyleArtFailed.clear(); DerivedArt.clear(); Features.endlessFill.value = false
        coil.Coil.setImageLoader(coil.ImageLoader.Builder(ctx).components { add(Late); add(BoxCropInterceptor()); add(SharedArtInterceptor(styleArtPx(ctx))) }.build())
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
        return File(File("build/fix891").apply { mkdirs() }, "$name.png").also { f -> java.io.FileOutputStream(f).use { m.compress(Bitmap.CompressFormat.PNG, 100, it) } }.absolutePath
    }
    private fun nodes(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>(); fun walk(s: SemanticsNode) { out += s; s.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk); return out
    }
    private fun said(name: String): List<Rect> = nodes().filter { n -> n.layoutInfo.isPlaced && n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(name, true) } == true }
        .map { it.boundsInRoot }.filter { it.width > 1f && it.height > 1f }
    private val none = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})

    /** Along a line across x [x0] until [x1], where the picture's two colours (red / blue) change. */
    private fun changes(x0: Int, x1: Int, y: Int): List<Int> {
        val m = hardwareShot(host!!); var was = 0; val out = mutableListOf<Int>()
        for (x in x0 until x1) { val p = m.getPixel(x, y); val d = (p shr 16 and 255) - (p and 255); if (kotlin.math.abs(d) < 8) continue; val s = if (d > 0) 1 else -1; if (was != 0 && s != was) out += x; was = s }
        return out
    }
    /** How wide a stripe is there, px (0: no picture there). */
    private fun stripe(x0: Int, x1: Int): Int = changes(x0, x1, 200).zipWithNext { a, b -> b - a }.minOrNull() ?: 0
    private fun striped(name: String, w: Int, h: Int): String { val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until h) for (x in 0 until w) b.setPixel(x, y, if (x * 20 / w % 2 == 0) 0xFFFF0000.toInt() else 0xFF0000FF.toInt())
        return File(ctx.cacheDir, "$name.png").also { f -> java.io.FileOutputStream(f).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }.absolutePath }

    /** D890: a tall cover is drawn whole in every frame: when you leave it, and from its first frame when it comes late. */
    private fun neverBlownUp(name: String, content: @androidx.compose.runtime.Composable (Game, String?) -> Unit) {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val a = Game("Moonlit Caravan", "N64", 1, SourceType.ROM, romPath = "/r/m.z64"); val b = Game("Gold Rush", "N64", 1, SourceType.ROM, romPath = "/r/g.z64")
        val tall = striped("tall_$name", 400, 600); val wide = striped("wide_$name", 1280, 720); val late = striped("late_$name", 400, 600)
        CoverAspects.note(tall, 400f, 600f); CoverAspects.note(wide, 1280f, 720f)
        var at by mutableStateOf<Pair<Game, String?>>(b to tall)
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            androidx.compose.runtime.CompositionLocalProvider(LocalLiteEffects provides true) { Box(Modifier.fillMaxSize().background(Color.Black)) { content(at.first, at.second) } } }
        repeat(10) { frames(6, 5) }
        // (640 x 480: the tall one is 320 wide, at the right or in the middle; blown up it shows its stripes twice as wide.)
        val x0 = if (name == "library") 330 else 170; val x1 = x0 + 300
        val whole = stripe(x0, x1); val bad = mutableListOf<String>()
        fun walk(what: String, to: Pair<Game, String?>) { compose.runOnUiThread { at = to }; val seen = (1..45).map { frames(1, 4); stripe(x0, x1) }; println("891 $name $what $seen"); if (seen.any { it > whole + 2 }) bad += "$what $seen" }
        println("891 $name whole=$whole"); assertTrue("$whole", whole in 14..17)
        walk("to none", a to null); walk("back", b to tall)
        compose.runOnUiThread { at = a to null }; frames(60)
        compose.runOnUiThread { at = b to late }; frames(30, 1); Late.hold = false; walk("late", b to late)
        assertEquals("it came", whole, stripe(x0, x1))
        // ...and one that fills the screen still does.
        compose.runOnUiThread { at = a to wide }; repeat(10) { frames(6, 5) }; val filled = stripe(4, 636); println("891 $name wide $filled"); assertTrue("$filled", filled >= 30)
        assertEquals(emptyList<String>(), bad)
    }
    @Test fun artworkLibrarysTallCover() = neverBlownUp("library") { g, u -> StyleBackLayer(HomeLayout.ARTLIB, g.stableKey, u, 0.dp, 0.dp, game = g) }
    @Test fun coverDetailsTallCover() = neverBlownUp("details") { g, u -> StyleBackLayer(HomeLayout.COVERDETAILS, g.stableKey, u, 0.dp, 0.dp, game = g) }

    /** D892: with another key lit, Play doesn't have that key's colour - in every layout's window. */
    @Test fun oneKeyLooksChosen() {
        val game = Game("Probe Quest", "SNES", 1, SourceType.ROM, romPath = "/r/p.sfc")
        var l by mutableStateOf<HomeLayout?>(null)
        compose.mainClock.autoAdvance = false
        compose.setContent { l?.let { x -> androidx.compose.runtime.key(x) { GameWindow(x, game, LauncherUiState(), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, options = listOf(WinOption("Probe option") {})) } } }
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val alike = mutableListOf<String>(); val unlit = mutableListOf<String>()
        for (x in HomeLayout.entries) {
            compose.runOnUiThread { l = null }; steps(20); compose.runOnUiThread { l = x }; steps(130)
            val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
            fun lit() = nodes().filter { it.config.getOrNull(SemanticsProperties.Focused) == true }.maxByOrNull { it.boundsInRoot.width }?.boundsInRoot
            val play = lit()
            d.dispatchKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)); steps(1)
            d.dispatchKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_DPAD_RIGHT)); steps(30)
            var other = lit()
            if (other == play) { for (a in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) { d.dispatchKeyEvent(android.view.KeyEvent(a, android.view.KeyEvent.KEYCODE_DPAD_DOWN)); steps(1) }; steps(30); other = lit() }
            if (play == null || other == null || other == play) { unlit += "$x"; continue }
            val m = hardwareShot(d.window!!.decorView)
            if (System.getenv("VOLTCAP_KEYS891") != null) { val r0 = minOf(play.top, other.top).toInt() - 40; val r1 = maxOf(play.bottom, other.bottom).toInt() + 40; val y0 = r0.coerceAtLeast(0); java.io.FileOutputStream(File(File("build/fix891").apply { mkdirs() }, "key_$x.png")).use { o -> Bitmap.createBitmap(m, 0, y0, m.width, (r1.coerceAtMost(m.height) - y0).coerceAtLeast(1)).compress(Bitmap.CompressFormat.PNG, 100, o) } }
            // (the key's own colour: the most common one in it)
            fun fill(r: Rect): Int { val c = HashMap<Int, Int>(); for (py in r.top.toInt() + 3 until r.bottom.toInt() - 3) for (px in r.left.toInt() + 4 until r.right.toInt() - 4) if (px in 0 until m.width && py in 0 until m.height) c.merge(m.getPixel(px, py), 1, Int::plus); return c.maxByOrNull { it.value }?.key ?: 0 }
            val a = fill(play); val b = fill(other); val far = listOf(16, 8, 0).sumOf { kotlin.math.abs((a shr it and 255) - (b shr it and 255)) }
            val ringed = x == HomeLayout.BAR || x == HomeLayout.CHAN // (round / white keys: the one you are on has its own ring there, looked at)
            println("891 keys $x play=${Integer.toHexString(a)} lit=${Integer.toHexString(b)} $far"); if (far < 40 && !ringed) alike += "$x $far"
            // 892 (D894, Case flow's round keys): the keys further along don't look like Play at rest either.
            var last: Rect = other
            for (step in 2..6) {
                val key = if (step % 2 == 0) android.view.KeyEvent.KEYCODE_DPAD_RIGHT else android.view.KeyEvent.KEYCODE_DPAD_DOWN
                for (act in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) { d.dispatchKeyEvent(android.view.KeyEvent(act, key)); steps(1) }; steps(24)
                val now = lit() ?: continue
                if (now == play || now == last || now == other) continue
                last = now
                val sh = hardwareShot(d.window!!.decorView); val tally = HashMap<Int, Int>()
                for (py in now.top.toInt() + 3 until now.bottom.toInt() - 3) for (px in now.left.toInt() + 4 until now.right.toInt() - 4) if (px in 0 until sh.width && py in 0 until sh.height) tally.merge(sh.getPixel(px, py), 1, Int::plus)
                val c = tally.maxByOrNull { it.value }?.key ?: continue
                // (Camera: Play at rest has no fill, the screen shows through - the lit key's letters are in that colour)
                // (a round key is not all fill: its colour anywhere over a tenth of it counts)
                val same = tally.filter { (k, n) -> n * 10 > tally.values.sum() && listOf(16, 8, 0).sumOf { kotlin.math.abs((a shr it and 255) - (k shr it and 255)) } < 40 }
                println("892 key $x step=$step play=${Integer.toHexString(a)} lit=${Integer.toHexString(c)} same=${same.values.sum()}"); if (same.isNotEmpty() && !ringed && x != HomeLayout.CAMERA) alike += "$x step $step"
            }
        }
        println("891 alike $alike, not walked $unlit"); assertTrue("walked too few: $unlit", unlit.size < 12); assertEquals(emptyList<String>(), alike)
    }
    private fun steps(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
}
