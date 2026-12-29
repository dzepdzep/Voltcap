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

/** 890: the Flip 2 findings of qa-888 (D876's rests, D885 to D889). CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class Fix890RoboTest {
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
        return File(File("build/fix890").apply { mkdirs() }, "$name.png").also { f -> java.io.FileOutputStream(f).use { m.compress(Bitmap.CompressFormat.PNG, 100, it) } }.absolutePath
    }
    private fun nodes(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>(); fun walk(s: SemanticsNode) { out += s; s.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk); return out
    }
    private fun said(name: String): List<Rect> = nodes().filter { n -> n.layoutInfo.isPlaced && n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.contains(name, true) } == true }
        .map { it.boundsInRoot }.filter { it.width > 1f && it.height > 1f }
    private val none = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})

    /** The mean light of a part of the picture (px), 0..765. */
    private fun light(x0: Int, y0: Int, x1: Int, y1: Int): Int { val m = hardwareShot(host!!); var s = 0L; var n = 0
        for (y in y0 until y1 step 6) for (x in x0 until x1 step 6) { val p = m.getPixel(x, y); s += (p shr 16 and 255) + (p shr 8 and 255) + (p and 255); n++ }; return (s / n).toInt() }
    private fun colour(x0: Int, y0: Int, x1: Int, y1: Int): List<Int> { val m = hardwareShot(host!!); val c = LongArray(3); var n = 0
        for (y in y0 until y1 step 6) for (x in x0 until x1 step 6) { val p = m.getPixel(x, y); c[0] += (p shr 16 and 255).toLong(); c[1] += (p shr 8 and 255).toLong(); c[2] += (p and 255).toLong(); n++ }; return c.map { (it / n).toInt() } }
    private fun keep(n: String) { java.io.FileOutputStream(File(File("build/fix890").apply { mkdirs() }, "$n.png")).use { o -> hardwareShot(host!!).compress(Bitmap.CompressFormat.PNG, 100, o) } }

    /** D886: from a game without a picture to one with: never darker than both. */
    private fun neverBlack(name: String, content: @androidx.compose.runtime.Composable (Game, String?) -> Unit) {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val url = picture("wide", 1280, 720, 0xFFEEEEEE.toInt(), 0xFFDDCCAA.toInt())
        val a = Game("Moonlit Caravan", "GBA", 1, SourceType.ROM, romPath = "/r/m.gba"); val b = Game("Gold Rush", "GBA", 1, SourceType.ROM, romPath = "/r/g.gba")
        var at by mutableStateOf<Pair<Game, String?>>(b to url)
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color.Black)) { content(at.first, at.second) } }
        repeat(10) { frames(6, 5) }
        val bright = light(330, 40, 620, 300)
        repeat(3) { round ->
            compose.runOnUiThread { at = a to null }; frames(70, 1); val ground = light(330, 40, 620, 300)
            compose.runOnUiThread { at = b to url }
            val seen = (1..40).map { frames(1, 4); light(330, 40, 620, 300) }; repeat(6) { frames(6, 5) }
            println("890 $name $round: ground=$ground bright=$bright $seen")
            assertTrue("$bright over $ground", bright > ground + 15); assertTrue("$name: ${seen.min()} under the ground's $ground", seen.min() >= ground * 0.85f)
            assertTrue("the picture comes: ${light(330, 40, 620, 300)}", light(330, 40, 620, 300) > bright * 0.9f)
        }
    }
    @Test fun artworkLibraryIsNeverBlack() = neverBlack("artlib") { g, u -> StyleBackLayer(HomeLayout.ARTLIB, g.stableKey, u, 0.dp, 0.dp, game = g) }
    @Test fun aHeroGroundIsNeverBlack() = neverBlack("hero ground") { g, u -> SmartHeroGround(g, u, null, Modifier.fillMaxSize()) { HeldImage(u, Modifier.fillMaxSize(), fadeMs = 380, shared = true) } }

    /** D887: the Voltcap row, two games, Endless: a swipe to the left takes the row left, one to the right right. */
    @Test fun theRowGoesWithTheFinger() {
        val games = listOf("Alpha Run", "Beta Quest").mapIndexed { i, n -> Game(n, "GameCube", 200 * i, SourceType.ROM, romPath = "/r/$i.iso") }
        var focus by mutableStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides LocalCardLook.current.copy(loopRow = true)) {
            Box(Modifier.fillMaxSize().background(Color.Black).testTag("row")) {
                GameDock(games = games, art = emptyMap(), focusedIndex = focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(), onFocus = { focus = it }, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {},
                    favorites = emptySet(), onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {}) } } }
        frames(90)
        println("890 row nodes " + nodes().map { it.boundsInRoot }.filter { it.width > 40f }.distinct().joinToString())
        fun at(n: String) = nodes().filter { x -> x.layoutInfo.isPlaced && (x.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty() + x.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()).any { it.contains(n, true) } }
            .map { it.boundsInRoot }.filter { it.width > 1f }.map { "${it.top.toInt()}" to it.left }
        val bad = mutableListOf<String>()
        for ((i, left) in listOf(true, true, false, false, true, false).withIndex()) {
            val was = games[focus]; val v0 = at(was.name)
            compose.onNodeWithTag("row").performTouchInput { down(androidx.compose.ui.geometry.Offset(320f, 150f)) }
            val from = focus; var moves = 0
            while (focus == from && moves++ < 14) { compose.onNodeWithTag("row").performTouchInput { moveBy(androidx.compose.ui.geometry.Offset(if (left) -20f else 20f, 0f)) }; frames(1) }
            compose.onNodeWithTag("row").performTouchInput { up() }
            frames(4); val v1 = at(was.name)
            println("890 row swipe ${i + 1} left=$left focus=${focus} '${was.name}' $v0 -> $v1")
            if (games[focus] === was) bad += "swipe ${i + 1} did not move"
            else { val d = v0.flatMap { a -> v1.map { it.second - a.second } }.minByOrNull { kotlin.math.abs(it) } ?: 0f; if (if (left) d >= 0f else d <= 0f) bad += "swipe ${i + 1} ${if (left) "left" else "right"}: $d" }
            frames(80)
        }
        assertEquals(emptyList<String>(), bad)
    }

    /** D888: a logo that takes its time: the name in its place after 0.3 s, gone once the logo is there. */
    @Test fun aLateLogoHasItsName() {
        val logo = picture("late_logo", 600, 200, 0xFFFF0000.toInt(), 0xFFFF0000.toInt())
        val g = Game("Mario Kart DS", "NDS", 1, SourceType.ROM, romPath = "/r/m.nds")
        var l by mutableStateOf(HomeLayout.HERO_TILES)
        val art = mapOf(g.stableKey to GameArt(gridUrl = null, heroUrl = null, logoUrl = logo))
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.runtime.CompositionLocalProvider(LocalTitleOptions provides LocalTitleOptions.current.copy(showLogos = true)) { androidx.compose.runtime.key(l) {
            StyleHome(l, LauncherUiState(games = listOf(g), art = art, appearance = AppearanceSettings(homeLayout = l)), art, emptyList(), none) } } }
        for (x in listOf(HomeLayout.HERO_TILES, HomeLayout.ARTLIB, HomeLayout.CINEMA)) {
            Late.hold = true; coil.Coil.imageLoader(ctx).memoryCache?.clear()
            compose.runOnUiThread { l = x }; frames(40, 1)
            fun big() = said("Mario Kart DS").filter { it.height > 20f && it.top < 330f && it.width > 90f }
            val waiting = big(); Late.hold = false; frames(40, 5); val then = big()
            println("890 late logo $x: waiting $waiting, then $then"); assertTrue("$x: no name while the logo is on its way", waiting.isNotEmpty()); assertTrue("$x: the name stays under the logo $then", then.size < waiting.size)
        }
    }

    /** ...and a logo that can't be read: the name, at once and for good (816). */
    @Test fun aBrokenLogoHasItsName() {
        val broken = File(ctx.cacheDir, "broken_logo.png").apply { writeText("not a picture") }.absolutePath
        val g = Game("Mario Kart DS", "NDS", 1, SourceType.ROM, romPath = "/r/m.nds")
        val art = mapOf(g.stableKey to GameArt(gridUrl = null, heroUrl = null, logoUrl = broken))
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.runtime.CompositionLocalProvider(LocalTitleOptions provides LocalTitleOptions.current.copy(showLogos = true)) {
            StyleHome(HomeLayout.HERO_TILES, LauncherUiState(games = listOf(g), art = art, appearance = AppearanceSettings(homeLayout = HomeLayout.HERO_TILES)), art, emptyList(), none) } }
        frames(60, 4)
        assertTrue("the name for a logo that can't be read", said("Mario Kart DS").any { it.height > 20f && it.top < 330f && it.width > 90f })
    }

    /** D889: from a game without a picture to another console's whose picture takes long: that console's own ground, then the picture. */
    @Test fun theConsoleBeforeDoesNotStay() {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val url = picture("late_wide", 1280, 720, 0xFFEEEEEE.toInt(), 0xFFDDCCAA.toInt())
        val ds = Game("Mario Kart DS", "NDS", 1, SourceType.ROM, romPath = "/r/m.nds"); val nes = Game("Super Mario Bros.", "NES", 1, SourceType.ROM, romPath = "/r/s.nes")
        var art by mutableStateOf<Map<String, GameArt>>(emptyMap()); var at by mutableStateOf(nes)
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color.Black)) { BackdropArt(at, LauncherUiState(games = listOf(ds, nes), art = art, appearance = AppearanceSettings(homeLayout = HomeLayout.SPOT)), blurred = false) } }
        frames(100, 2); val own = colour(330, 60, 620, 400); keep("d889_nes")
        compose.runOnUiThread { at = ds }; frames(100, 2); val before = colour(330, 60, 620, 400)
        compose.runOnUiThread { art = mapOf(nes.stableKey to GameArt(gridUrl = null, heroUrl = url, logoUrl = null)); at = nes }
        val seen = (1..60).map { frames(1, 3); colour(330, 60, 620, 400) }; keep("d889_wait")
        fun far(a: List<Int>, b: List<Int>) = a.zip(b).sumOf { (x, y) -> kotlin.math.abs(x - y) }
        println("890 console before: nes=$own ds=$before then ${seen.filterIndexed { i, _ -> i % 6 == 5 }}")
        assertTrue("the two grounds differ", far(own, before) > 12)
        assertTrue("after a second still the DS: ${seen.last()}", far(seen.last(), own) <= 6)
        assertTrue("never black", seen.minOf { it.sum() } >= minOf(own.sum(), before.sum()) * 0.8f)
        Late.hold = false; val come = (1..60).map { frames(1, 4); colour(330, 60, 620, 400).sum() }; keep("d889_there")
        println("890 then its picture $come"); assertTrue(come.last() > own.sum() + 60); assertTrue("not black on the way", come.min() >= own.sum() * 0.8f)
    }

    /** D876: "Other apps": the logo on the plain disc in the first frame; a drawn cover's console after one large picture. */
    @Test fun madeReadyAhead() {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC; Features.discSpin.value = false
        val app = Game("Notes", "Android", 1, SourceType.ROM, romPath = "/r/n.apk"); val gb = Game("Tetris", "GB", 1, SourceType.ROM, romPath = "/r/t.gb")
        var show by mutableStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color.Black)) { when (show) {
                1 -> ConsolePicture("N64", Modifier.fillMaxSize())
                2 -> Box(Modifier.size(200.dp)) { NoArtCover(gb, null, badge = false) }
                3 -> GenericDisc(genericDiscConsole(stationPick("App").platform)!!, null, Modifier.size(300.dp))
            } } }
        // (three sizes seen, all of them large, as on a home with only big pictures)
        compose.runOnUiThread { show = 1 }; frames(30, 3)
        val st = LauncherUiState(games = listOf(gb), appearance = AppearanceSettings(homeLayout = HomeLayout.SPOT))
        away { warmLanding(ctx, st, listOf(gb)); warmLanding(ctx, st.copy(appearance = AppearanceSettings(homeLayout = HomeLayout.DISCS)), listOf(app.copy(platform = "App"))) }; for (i in 1..60) { Thread.sleep(10); shadowOf(Looper.getMainLooper()).idle() }
        fun same(a: Bitmap, b: Bitmap, w: Int, h: Int): Int { var n = 0; for (y in 0 until h step 4) for (x in 0 until w step 4) { val p = a.getPixel(x, y); val q = b.getPixel(x, y); if (listOf(16, 8, 0).sumOf { kotlin.math.abs((p shr it and 255) - (q shr it and 255)) } > 90) n++ }; return n }
        val off = mutableListOf<String>()
        for ((k, w) in listOf(2 to 200, 3 to 300)) {
            compose.runOnUiThread { show = 0 }; frames(3); compose.runOnUiThread { show = k }; frames(1); val first = hardwareShot(host!!); keep("d876_${k}_first"); frames(60, 4); keep("d876_${k}_last")
            val n = same(first, hardwareShot(host!!), w, w); println("890 made ahead $k: $n points still change"); if (n > 40) off += "$k: $n"
        }
        assertEquals(emptyList<String>(), off)
    }
}

