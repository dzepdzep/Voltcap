package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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

/** 925 (D137): what a held direction costs the screen's own thread on the WHOLE home, drawing included. VOLTCAP_HELD=STACKS,CASEFLOW. CLOUD, not hardware evidence. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-xhdpi", shadows = [AllFiles848::class])
internal class WholeHeld925RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun off() { TestHooks.statusFake.value = null }
    private var view: android.view.View? = null
    private val consoles = listOf("SNES", "PS1", "GBA", "N64", "Dreamcast", "GameCube", "PS2", "NES", "Genesis", "PSP", "Saturn", "Wii", "3DS", "NDS", "Switch", "GB")
    private val node by lazy { android.graphics.RenderNode("held") }
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun paint() { val v = view ?: return; val c = node.beginRecording(1580, 888); try { v.draw(c) } finally { node.endRecording() } }
    private fun cpu() = java.lang.management.ManagementFactory.getThreadMXBean().currentThreadCpuTime / 1e6

    @Suppress("UNCHECKED_CAST")
    @Test fun held() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_HELD") != null)
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true; TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        val vm = LauncherViewModel(ctx)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        val covers = File("build/held925").apply { mkdirs() }
        val games = (0 until 400).map { i -> Game("Game number $i", consoles[i % 16], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        val art = if (System.getenv("VOLTCAP_HELDART") == null) emptyMap() else games.associate { g -> val f = File(covers, g.name.filter { it.isDigit() } + ".png")
            if (!f.exists()) { val b = android.graphics.Bitmap.createBitmap(300, 420, android.graphics.Bitmap.Config.ARGB_8888); b.eraseColor(android.graphics.Color.HSVToColor(floatArrayOf((g.name.hashCode() and 255) * 1.4f, .6f, .7f))); f.outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) } }
            g.stableKey to com.shelf.launcher.data.GameArt(gridUrl = f.toURI().toString(), heroUrl = null) }
        fun put(l: HomeLayout, p: String?, at: Int) { s.value = s.value.copy(games = games, art = art, libraryLoaded = true, focusedIndex = at, specialFilter = null, platformFilter = p,
            appearance = AppearanceSettings(homeLayout = l, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) }
        compose.mainClock.autoAdvance = false
        put(HomeLayout.STACKS, null, 0)
        compose.setContent { view = androidx.compose.ui.platform.LocalView.current.rootView
            ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = vm.uiState.collectAsState().value.appearance) { LauncherScreen(vm) } }
        frames(60)
        for (l in System.getenv("VOLTCAP_HELD")!!.split(",").map { HomeLayout.valueOf(it) }) for ((turn, p) in listOf("SNES", null, "SNES", null, "SNES", null).withIndex()) {
            put(l, p, 0); repeat(60) { frames(1); paint(); Thread.sleep(5) }
            val a = ArrayList<Double>(); val b = ArrayList<Double>()
            val main = Thread.currentThread(); var on = true; val inc = HashMap<String, Int>(); val own = HashMap<String, Int>(); var n = 0; var phase = ""
            val t = kotlin.concurrent.thread { while (on) { Thread.sleep(1); val ph = phase; if (ph.isEmpty()) continue; val st = main.stackTrace; n++
                st.map { ph + it.className.substringAfterLast('.') + "." + it.methodName + (if ("shelf" in it.className) ":" + it.lineNumber else "") }.toSet().forEach { k -> inc.merge(k, 1, Int::plus) }
                own.merge(ph + (st.filter { "shelf.launcher" in it.className && "925" !in it.className && "RegisterCompose" !in it.className }.take(3).joinToString(" < ") { it.className.substringAfterLast('.') + "." + it.methodName + ":" + it.lineNumber }.ifEmpty { "- " + st.filter { "compose" in it.className || "coil" in it.className || "android" in it.className }.take(2).joinToString(" < ") { it.className.substringAfterLast('.') + "." + it.methodName } }), 1, Int::plus) } }
            repeat(20) { i -> compose.runOnUiThread { StepPace.mark(); vm.setFocus(i + 1) }
                repeat(6) { var t0 = cpu(); phase = "S "; frames(1); a += cpu() - t0; t0 = cpu(); phase = "D "; paint(); b += cpu() - t0; phase = ""; Thread.sleep(6) } }
            on = false; t.join()
            File("build/held925_${l}_${p}_own.txt").writeText("$n\n" + own.entries.sortedByDescending { it.value }.take(300).joinToString("\n") { "${it.value} ${it.key}" })
            File("build/held925_${l}_$p.txt").writeText("$n\n" + inc.entries.sortedByDescending { it.value }.take(900).joinToString("\n") { "${it.value * 1000 / n / 10.0}% ${it.key}" })
            fun f(x: List<Double>) = "mean %.1f p90 %.1f max %.1f".format(x.average(), x.sorted()[x.size * 9 / 10], x.max())
            println("925 $turn $l ${p ?: "All"} at ${s.value.focusedIndex}: step ${f(a)}; draw ${f(b)}")
        }
    }
}
