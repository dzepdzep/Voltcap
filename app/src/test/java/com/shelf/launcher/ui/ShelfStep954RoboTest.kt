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
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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

/** 954: a step on the Game shelf made every standing case on screen again. VOLTCAP_SHELF954=<folder name>: the frames of two steps and a step back, to compare. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi", shadows = [AllFiles848::class])
internal class ShelfStep954RoboTest {
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun off() { TestHooks.statusFake.value = null; Features.shelfStand.value = Features.ShelfStand.SPINES }
    private var view: android.view.View? = null
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private fun steps(stand: Features.ShelfStand) {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true; TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        Features.shelfStand.value = stand
        val vm = LauncherViewModel(ctx)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        @Suppress("UNCHECKED_CAST")
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        val consoles = listOf("SNES", "PS1", "GBA", "N64", "PS2")
        val games = (0 until 300).map { i -> Game("${('A' + i / 12)} game number $i", consoles[i % 5], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        compose.mainClock.autoAdvance = false
        compose.setContent { view = androidx.compose.ui.platform.LocalView.current.rootView
            ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = vm.uiState.collectAsState().value.appearance) { LauncherScreen(vm) } }
        frames(60)
        s.value = s.value.copy(games = games, libraryLoaded = true, focusedIndex = 20, appearance = AppearanceSettings(homeLayout = HomeLayout.SHELF, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) // (after the view model's own first reading, which finds no folders here)
        frames(90)
        assertTrue("the games are there", s.value.games.size == 300)
        repeat(60) { frames(1); Thread.sleep(25) } // (the spines' pictures are read on other threads)
        val dir = System.getenv("VOLTCAP_SHELF954")?.let { File("build/shelf954/$it").apply { mkdirs() } }
        val made = ArrayList<Int>(); var shot = 0
        assertTrue("the shelf is there", dir != null || TestHooks.standingMade > 40)
        for (at in listOf(21, 22, 21, 70)) {
            val was = TestHooks.standingMade
            compose.runOnUiThread { vm.setFocus(at) }
            repeat(if (dir == null) 12 else 54) { f -> frames(1)
                if (dir != null && f % 6 == 1) File(dir, "${stand}_%02d_${at}_$f.png".format(shot++)).outputStream().use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
            made += TestHooks.standingMade - was
            if (dir == null) frames(50)
        }
        println("954 $stand made $made")
        assertTrue("the games are still there, the last one picked", s.value.games.size == 300 && s.value.focusedIndex == 70)
        // (the last one goes to another shelf: a shelf coming into view may bring its own cases)
        if (dir == null) assertTrue("$stand: a step makes the standing cases again: $made", made.take(3).all { it <= 4 })
    }

    @Test fun aStepLeavesTheOtherSpinesAlone() = steps(Features.ShelfStand.SPINES)
    @Test fun aStepLeavesTheOtherFrontsAlone() = steps(Features.ShelfStand.FRONTS)
    @Test fun aStepLeavesTheOtherTurnedCasesAlone() = steps(Features.ShelfStand.ANGLED)
}
