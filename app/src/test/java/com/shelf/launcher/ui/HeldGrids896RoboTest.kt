package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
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

/**
 * 896 (D915, D916, Thor, the largest text): with a button held the Grid stood still while the names ran on, and the game picked was out of the
 * picture; Library's was cut by the lower edge even at rest. Step by step, held and single, the game picked is whole on the screen. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-mdpi", shadows = [AllFiles848::class])
internal class HeldGrids896RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun ownSize() { TestHooks.scale.value = null; TestHooks.statusFake.value = null; StepPace.key(false, 0) }
    private var view: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun gridHeld() = walk(HomeLayout.GRID, held = true, large = false)
    @Test fun gridHeldLarge() = walk(HomeLayout.GRID, held = true, large = true)
    @Test fun libraryHeld() = walk(HomeLayout.LIBRARY, held = true, large = false)
    @Test fun libraryHeldLarge() = walk(HomeLayout.LIBRARY, held = true, large = true)
    @Test fun libraryStepLarge() = walk(HomeLayout.LIBRARY, held = false, large = true)

    /** A jump (a long way at once) used to leave the game picked under the lower edge. */
    @Test fun libraryJumpLarge() = walk(HomeLayout.LIBRARY, held = false, large = true, jump = true)

    @Suppress("UNCHECKED_CAST")
    private fun walk(l: HomeLayout, held: Boolean, large: Boolean, jump: Boolean = false) {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true; if (large) TestHooks.scale.value = 1.6f to 1.5f
        TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        val vm = LauncherViewModel(ctx)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        val games = (0 until 60).map { Game("Row Game ${100 + it}", "SNES", 1, SourceType.ROM, romPath = "/r/$it.rom") }
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        fun put() { s.value = s.value.copy(games = games, libraryLoaded = true, focusedIndex = 0, specialFilter = null, platformFilter = "SNES",
            appearance = AppearanceSettings(homeLayout = l, loopRow = false, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) }
        put()
        compose.mainClock.autoAdvance = false
        compose.setContent { view = androidx.compose.ui.platform.LocalView.current.rootView; WithTestScale { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = s.value.appearance) { LauncherScreen(vm) } } }
        frames(60); put(); frames(90) // (the library's own first look finds nothing here)
        val cols = if (l == HomeLayout.GRID) GridHome.columns else LibraryNav.cols
        assertTrue("columns $cols", cols in 2..12)
        if (System.getenv("VOLTCAP_SHOT896") != null) { File("build/held896").mkdirs(); hardwareShot(view!!); frames(6); java.io.FileOutputStream(File("build/held896/$l-$large.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        val rows = (0 until games.size step cols).toList(); val bad = ArrayList<String>()
        fun check(at: Int, step: Int) {
            val name = games[at].name; val boxes = ArrayList<Rect>()
            fun go(n: SemanticsNode) {
                if (!n.layoutInfo.isPlaced) return
                if (n.config.getOrNull(SemanticsProperties.Text)?.any { it.text == name } == true) {
                    val at0 = n.positionInRoot; val r = Rect(at0, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))
                    if (l == HomeLayout.GRID || r.left > 200f) boxes += r // (Library: not the panel at the left)
                }
                n.children.forEach { go(it) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().take(1).forEach { go(it) }
            val low = boxes.maxByOrNull { it.bottom }
            if (low == null || low.bottom > 445f || low.top < 60f) bad += "$name, step $step: $boxes"
        }
        for ((i, at) in (if (jump) listOf(30, 5, 50, 10) else rows + rows.reversed().drop(1)).withIndex()) {
            StepPace.key(held, i + 1)
            s.value = s.value.copy(focusedIndex = at)
            if (held) { frames(1); check(at, i); frames(2) } else { frames(70); check(at, i) }
        }
        StepPace.key(false, 0); frames(60); if (!jump) check(rows.first(), -1)
        println("HELD896 $l held=$held large=$large cols=$cols: ${bad.size}\n" + bad.take(12).joinToString("\n"))
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
