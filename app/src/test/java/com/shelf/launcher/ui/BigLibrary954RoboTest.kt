package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.collectAsState
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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

/**
 * 954: what one step costs the screen's own thread with 100 games and with 3000, for every layout (VOLTCAP_BIG=1 or layout names; VOLTCAP_BIGWHERE=1: where the
 * time goes, build/big954_*.txt). A step must not grow with the library. CLOUD, processor time only, not hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi", shadows = [AllFiles848::class])
internal class BigLibrary954RoboTest {
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun off() { TestHooks.statusFake.value = null }
    private val consoles = listOf("SNES", "PS1", "GBA", "N64", "Dreamcast", "GameCube", "PS2", "NES", "Genesis", "PSP", "Saturn", "Wii", "3DS", "NDS", "Switch", "GB")
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun cpu() = java.lang.management.ManagementFactory.getThreadMXBean().currentThreadCpuTime / 1e6

    @Suppress("UNCHECKED_CAST")
    @Test fun aStepDoesNotGrowWithTheLibrary() {
        val want = System.getenv("VOLTCAP_BIG"); org.junit.Assume.assumeTrue(want != null)
        val where = System.getenv("VOLTCAP_BIGWHERE") != null
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true; TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        val vm = LauncherViewModel(ctx)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        val all = (0 until 3000).map { i -> Game("${('A' + i * 26 / 3000)} game number $i", consoles[i % 16], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        HomeScans.map = all.associate { it.stableKey to emptyList() }
        val now = System.currentTimeMillis()
        fun put(l: HomeLayout, n: Int) { val g = all.take(n); s.value = s.value.copy(games = g, libraryLoaded = true, focusedIndex = 0, specialFilter = null, platformFilter = null,
            playtime = g.filterIndexed { i, _ -> i % 3 == 0 }.associate { it.stableKey to 60_000L * (it.name.length + 5) }, lastPlayedAt = g.filterIndexed { i, _ -> i % 3 == 0 }.associate { it.stableKey to now - 3_600_000L * it.name.hashCode().mod(900) },
            appearance = AppearanceSettings(homeLayout = l, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) }
        compose.mainClock.autoAdvance = false
        put(HomeLayout.CLASSIC, 100)
        compose.setContent { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = vm.uiState.collectAsState().value.appearance) { LauncherScreen(vm) } }
        frames(60)
        fun run(l: HomeLayout, n: Int): Pair<Double, Double> {
            var t0 = cpu(); put(l, n); frames(30); val open = cpu() - t0
            repeat(3) { i -> compose.runOnUiThread { vm.setFocus(i + 1) }; frames(4) }
            val main = Thread.currentThread(); var on = true; val own = HashMap<String, Int>(); var k = 0
            val t = if (!where || n < 3000) null else kotlin.concurrent.thread { while (on) { Thread.sleep(1); val st = main.stackTrace; k++
                own.merge(st.filter { "shelf.launcher" in it.className && "954" !in it.className && "RegisterCompose" !in it.className }.take(4).joinToString(" < ") { it.className.substringAfterLast('.') + "." + it.methodName + ":" + it.lineNumber }, 1, Int::plus) } }
            t0 = cpu(); val steps = if (where) 60 else 14
            repeat(steps) { i -> compose.runOnUiThread { vm.setFocus(i + 4) }; frames(4) }
            val step = (cpu() - t0) / steps
            org.junit.Assert.assertTrue("$l $n: the games are there and the last one is picked", s.value.games.size == n && s.value.focusedIndex == steps + 3)
            on = false; t?.join(); if (t != null) File("build/big954_$l.txt").writeText("$k\n" + own.entries.sortedByDescending { it.value }.take(60).joinToString("\n") { "${it.value} ${it.key}" })
            return step to open
        }
        val layouts = HomeLayout.values().filter { want == "1" || it.name in want!!.split(",") }
        val out = ArrayList<String>()
        for (l in layouts) { run(l, 100); val (a, ao) = run(l, 100); val (b, bo) = run(l, 3000); val (b2, bo2) = run(l, 3000)
            out += "%-12s step %6.1f -> %6.1f ms (x%.1f)   open %6.0f -> %6.0f ms".format(java.util.Locale.US, l, a, minOf(b, b2), minOf(b, b2) / a, ao, minOf(bo, bo2)) }
        File("build/big954.txt").writeText(out.joinToString("\n")); println(out.joinToString("\n"))
    }

    /** The same for the lower screen's pages (VOLTCAP_BIGLOWER=1 or layout names). */
    @Test fun aStepOnTheLowerScreenDoesNotGrowWithTheLibrary() {
        val want = System.getenv("VOLTCAP_BIGLOWER"); org.junit.Assume.assumeTrue(want != null)
        val where = System.getenv("VOLTCAP_BIGWHERE") != null
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>(); Features.warmUiStores()
        val all = (0 until 3000).map { i -> Game("${('A' + i * 26 / 3000)} game number $i", consoles[i % 16], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        HomeScans.map = all.associate { it.stableKey to emptyList() }
        val now = System.currentTimeMillis()
        val full = HashMap<Int, LauncherUiState>()
        fun state(l: HomeLayout, n: Int, at: Int): LauncherUiState { val g = all.take(n)
            return full.getOrPut(n) { LauncherUiState(games = g, playtime = g.filterIndexed { i, _ -> i % 3 == 0 }.associate { it.stableKey to 60_000L * (it.name.hashCode().mod(900) + 5) },
                lastPlayedAt = g.filterIndexed { i, _ -> i % 3 == 0 }.associate { it.stableKey to now - 3_600_000L * it.name.hashCode().mod(900) }) }.copy(focusedIndex = at, appearance = AppearanceSettings(homeLayout = l)) }
        val shown = androidx.compose.runtime.mutableStateOf(state(HomeLayout.TV, 100, 0))
        compose.mainClock.autoAdvance = false
        val stops = listOf(StyleStop(null, null, "All", null), StyleStop(null, "SNES", "Super Nintendo", null))
        val acts = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, favorite = {}, needPhysical = {}, needMedia = {}, mediaPlayPause = {}, mediaNext = {}, mediaPrevious = {},
            options = {}, sync = {}, profile = {}, settings = {}, notifications = {}, cloud = {}, quickMenu = {}, stats = {}, achievementsHub = {}, sort = {}, search = {}, manual = {}, music = {}, vault = {})
        compose.setContent { androidx.compose.runtime.CompositionLocalProvider(LocalOnSecondScreen provides true) { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) {
            val st = shown.value; androidx.compose.runtime.key(st.appearance.homeLayout) { LowerHalfScreen(StyleCtx(st, st.visibleGames, st.focusedIndex, st.art, emptyList(), acts, st.appearance.cardArtFor(st.appearance.homeLayout), true, stops, 0, "All")) } } } }
        frames(30)
        fun run(l: HomeLayout, n: Int): Double {
            shown.value = state(l, n, 0); frames(20)
            val main = Thread.currentThread(); var on = true; val own = HashMap<String, Int>(); var k = 0
            val t = if (!where || n < 3000) null else kotlin.concurrent.thread { while (on) { Thread.sleep(1); val st = main.stackTrace; k++
                own.merge(st.filter { "shelf.launcher" in it.className && "954" !in it.className && "RegisterCompose" !in it.className }.take(4).joinToString(" < ") { it.className.substringAfterLast('.') + "." + it.methodName + ":" + it.lineNumber }, 1, Int::plus) } }
            val steps = if (where) 60 else 14
            val t0 = cpu(); repeat(steps) { i -> shown.value = state(l, n, i + 1); frames(4) }; val step = (cpu() - t0) / steps
            on = false; t?.join(); if (t != null) File("build/big954_low_$l.txt").writeText("$k\n" + own.entries.sortedByDescending { it.value }.take(60).joinToString("\n") { "${it.value} ${it.key}" })
            return step
        }
        val out = ArrayList<String>()
        for (l in HomeLayout.values().filter { it.lowerKind != null && (want == "1" || it.name in want!!.split(",")) }) { run(l, 100); val a = run(l, 100); run(l, 3000); val b = run(l, 3000)
            out += "%-12s lower step %6.1f -> %6.1f ms (x%.1f)".format(java.util.Locale.US, l, a, b, b / a) }
        File("build/big954_low.txt").writeText(out.joinToString("\n")); println(out.joinToString("\n"))
    }
}
