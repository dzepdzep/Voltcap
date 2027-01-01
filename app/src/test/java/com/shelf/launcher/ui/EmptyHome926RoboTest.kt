package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.collectAsState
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
 * 926 (D990): a library without a game, in the REAL whole home of every layout: it says so in words that can be seen, and A goes to the ROM
 * folders - it was one small grey line on an empty screen, and A did nothing. VOLTCAP_EMPTYSHOT=1: pictures in app/build/empty926. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi", shadows = [AllFiles848::class])
internal class EmptyHome926RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun putBack() { TestHooks.statusFake.value = null; EmptyShelf.add = null; EmptyShelf.text = "No games match." }
    private var view: android.view.View? = null
    @Volatile private var drawn: HomeLayout? = null

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun texts(): List<String> {
        val out = ArrayList<String>()
        fun walk(n: SemanticsNode) { if (n.layoutInfo.isPlaced) n.config.getOrNull(SemanticsProperties.Text)?.forEach { out += it.text }; n.children.forEach { walk(it) } }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
        return out
    }

    @Suppress("UNCHECKED_CAST")
    @Test fun anEmptyLibrarySaysSoAndAAddsGames() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores()
        TestHooks.previewOnly = true; TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        val vm = LauncherViewModel(ctx)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        fun put(l: HomeLayout) { s.value = s.value.copy(games = emptyList(), libraryLoaded = true, focusedIndex = 0, specialFilter = null, platformFilter = null,
            appearance = AppearanceSettings(homeLayout = l, loopRow = false, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) }
        compose.mainClock.autoAdvance = false
        put(HomeLayout.CLASSIC)
        compose.setContent {
            view = androidx.compose.ui.platform.LocalView.current.rootView
            val on = vm.uiState.collectAsState().value.appearance.homeLayout
            androidx.compose.runtime.SideEffect { drawn = on }
            WithTestScale { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = s.value.appearance) { LauncherScreen(vm) } }
        }
        frames(60)
        val only = System.getenv("VOLTCAP_WHOLE")?.split(",")
        val shot = System.getenv("VOLTCAP_EMPTYSHOT") != null
        val dir = File("build/empty926").apply { if (shot) mkdirs() }
        // (these have a menu of their own on A, games or none: Settings and the consoles are there)
        val ownMenu = setOf(HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON, HomeLayout.GREENCORE, HomeLayout.POCKET, HomeLayout.CUBE)
        val silent = ArrayList<String>(); val deaf = ArrayList<String>()
        fun key(v: android.view.View, code: Int) { val at = android.os.SystemClock.uptimeMillis() // (a press without its time is older than the last window: not taken)
            for (a in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) {
                compose.runOnUiThread { v.dispatchKeyEvent(android.view.KeyEvent(at, android.os.SystemClock.uptimeMillis(), a, code, 0)) }; frames(3) } }
        // (as on a handheld: keys, no finger - and the home has the focus)
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        val home = (compose.onAllNodes(isRoot())[0].fetchSemanticsNode().root as androidx.compose.ui.platform.ViewRootForTest).view
        // (a window that closes gives the focus back to the home's: the simulator has to be told)
        fun focus() { for (on in listOf(false, true)) { compose.runOnUiThread { if (on) home.requestFocus(); view!!.dispatchWindowFocusChanged(on) }; frames(10) } }
        fun folders() = "Where Voltcap looks for games." in texts()
        for (l in HomeLayout.pickable.filter { only == null || it.name in only }) {
            put(l)
            val end = System.nanoTime() + 20_000_000_000L
            while (drawn != l && System.nanoTime() < end) { frames(1); if (drawn != l) Thread.sleep(5) }
            StyleNav.reset(); frames(40)
            if (shot) view!!.let { v -> val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888); v.draw(android.graphics.Canvas(b))
                File(dir, "$l.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
            if (l == HomeLayout.TERMINAL) frames(300) // (it boots first)
            if (l != HomeLayout.GREENCORE && texts().none { it.contains("No games", true) || it.contains("nothing here", true) }) silent += l.name // (Green Core's menu: "0 TITLES")
            if (l in ownMenu) continue
            focus()
            key(view!!, android.view.KeyEvent.KEYCODE_BUTTON_A); frames(10)
            if (!folders()) deaf += l.name else {
                val top = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().last()
                key((top.root as androidx.compose.ui.platform.ViewRootForTest).view.rootView, android.view.KeyEvent.KEYCODE_BACK); frames(30)
                assertTrue("$l: closing the ROM folders doesn't lead back to the home", !folders() && "Search settings" !in texts())
            }
        }
        println("926 silent: $silent"); println("926 deaf: $deaf")
        assertTrue("says nothing: $silent", silent.isEmpty())
        assertTrue("A does nothing: $deaf", deaf.isEmpty())
    }
}
