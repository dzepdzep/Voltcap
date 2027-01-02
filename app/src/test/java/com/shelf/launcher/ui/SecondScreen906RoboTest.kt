package com.shelf.launcher.ui

import android.app.Application
import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.Profiles
import com.shelf.launcher.data.SecondPage
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.cancel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDisplayManager
import java.time.Duration

/** 906: the second screen has all its pages beside an app or a game, and shows nothing of a player's before the player is chosen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-xhdpi", shadows = [AllFiles848::class])
internal class SecondScreen906RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val app get() = RuntimeEnvironment.getApplication() as Application
    private val games = listOf(Game("Star Harbour", "SNES", 0, SourceType.ROM, romPath = "/r/a.sfc"), Game("Moon Garden", "GBA", 0, SourceType.ROM, romPath = "/r/b.gba"))
    private lateinit var vm: LauncherViewModel
    @Suppress("UNCHECKED_CAST")
    private val flow get() = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>

    @Before fun start() {
        com.shelf.launcher.data.FirstRun.markDone(app)
        TestHooks.previewOnly = true
        Features.warmUiStores()
        vm = LauncherViewModel(app)
        Features.secondLook.value = Features.SecondLook.CLASSIC
        CompanionBridge.asked = null
        compose.mainClock.autoAdvance = false
        fill()
    }
    /** (The view model reads its own - empty - library as it starts: these go in after it.) */
    private fun fill(page: SecondPage = SecondPage.ART) {
        repeat(5) { Thread.sleep(30); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)) }
        flow.value = flow.value.copy(games = games, libraryLoaded = true, focusedIndex = 0,
            appearance = flow.value.appearance.copy(secondPage = page, secondDock = true, useSecondScreen = true, secondPageTitleOnly = false))
    }
    // (Cut off while the games rolled in after "Who's playing?", their roll-in stayed on: every card of the tests after it in this worker was
    // still invisible - 7 red tests in CI, 3 of them this.)
    @After fun end() { vm.viewModelScope.cancel(); Rollout::class.java.getDeclaredMethod("setActive", Boolean::class.java).apply { isAccessible = true }.invoke(Rollout, false)
        TestHooks.previewOnly = false; CompanionBridge.asked = null; WhoPlaying.asked = false; Features.secondLook.value = Features.SecondLook.SHOWCASE; Features.whoPlays.value = false }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun count(t: String) = compose.onAllNodes(hasText(t), useUnmergedTree = false).fetchSemanticsNodes(atLeastOneRootRequired = false).size
    private fun press(t: String) {
        val n = compose.onAllNodes(androidx.compose.ui.test.hasClickAction().and(hasText(t).or(androidx.compose.ui.test.hasAnyDescendant(hasText(t)))), useUnmergedTree = true).fetchSemanticsNodes().last()
        compose.runOnUiThread { n.config[SemanticsActions.OnClick].action!!.invoke() }; frames(40)
    }

    private var back = 0
    private fun hub(besideApp: Boolean, key: String = games[0].stableKey) {
        compose.setContent {
            ShelfLauncherTheme(appTheme = AppTheme.EMBER, appearance = flow.value.appearance) {
                CompanionHub(vm, CompanionInfo("Video app", "App", null, null, 0L, 0, 0, System.currentTimeMillis(), "", key, besideApp = besideApp)) { back++ }
            }
        }
        frames(20)
    }

    @Test @Config(qualifiers = "w900dp-h516dp-land-xhdpi")
    fun besideAnAppTheGamesPageOpensAGameInVoltcap() {
        hub(besideApp = true)
        press("Games")
        assertEquals("the page changes, the app stays", 0, back)
        assertTrue(count("Wide cards") > 0)
        assertEquals(SecondPage.LIBRARY, vm.uiState.value.appearance.secondPage)
    }

    /** Something started that isn't in the library: the pages all the same. */
    @Test @Config(qualifiers = "w900dp-h516dp-land-xhdpi")
    fun whateverRunsThePagesAreThere() {
        hub(besideApp = false, key = "pkg:com.example.unknown")
        press("Games"); assertTrue(count("Wide cards") > 0)
        press("Performance"); assertEquals(SecondPage.PERFORMANCE, vm.uiState.value.appearance.secondPage); assertTrue(count("Games") > 0)
    }

    /** What opens on the main screen is asked for and Voltcap comes back; a switch works where it is. */
    @Test fun theDocksShortcuts() {
        val asked = ArrayList<String>()
        val ask: (String) -> String? = { asked += it; null }
        for (id in SecondDockShortcuts.opensOnMain + "voltcap:r1:whoplays") SecondDockActions.run(app, vm, vm.uiState.value, id, ask)
        assertEquals((SecondDockShortcuts.opensOnMain + "voltcap:r1:whoplays").toList(), asked)
        asked.clear()
        val was = vm.uiState.value.appearance.loopRow
        SecondDockActions.run(app, vm, vm.uiState.value, "voltcap:r1:endless", ask)
        assertTrue(asked.isEmpty()); assertEquals(!was, vm.uiState.value.appearance.loopRow)
    }

    /** A game starts on its picture, not on the folders the second screen was left on; the Games page is one tap away. */
    @Test @Config(qualifiers = "w900dp-h516dp-land-xhdpi")
    fun besideAGameTheFoldersWaitForATap() {
        fill(SecondPage.LIBRARY)
        hub(besideApp = false)
        assertEquals(0, count("Wide cards"))
        press("Games")
        assertTrue(count("Wide cards") > 0)
    }

    /** The real home with two players on two screens. */
    @Test fun nothingBelowBeforeThePlayerIsChosen() {
        ShadowDisplayManager.addDisplay("w900dp-h516dp-land-xhdpi")
        Profiles.ensure(app)
        if (Profiles.list.value.size < 2) Profiles.add(app, "Second player")
        Features.whoPlays.value = true
        Features.startupMode.value = Features.StartupMode.PROFILES_LAYOUT
        WhoPlaying.asked = false
        compose.setContent { ShelfLauncherTheme(appTheme = AppTheme.EMBER, appearance = flow.value.appearance) { LauncherScreen(viewModel = vm) } }
        frames(5); fill()
        var asking = false
        repeat(30) {
            frames(10)
            asking = asking || count("Who's playing?") > 0
            assertEquals("the pages below, step $it", 0, count("Details"))
        }
        assertTrue("the question is up", asking)
        val v = (compose.onNodeWithText("Keep Player", useUnmergedTree = true).fetchSemanticsNode().root as androidx.compose.ui.platform.ViewRootForTest).view.rootView
        for (a in listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) { compose.runOnUiThread { v.dispatchKeyEvent(KeyEvent(a, KeyEvent.KEYCODE_BUTTON_B)) }; frames(3) }
        frames(120)
        assertEquals(0, count("Who's playing?"))
        assertTrue("the pages below once it is chosen", count("Details") > 0)
    }

    /** 950: at random about the real pages (both looks) with the D-pad and A, nothing stubbed: no crash, and something stays lit. */
    @Test @Config(qualifiers = "w620dp-h516dp-land-xhdpi") fun atRandomAboutTheRealPages() {
        SecondScreenShown.value = true; SecondPad.leave()
        compose.setContent {
            val st by vm.uiState.collectAsState()
            ShelfLauncherTheme(appTheme = AppTheme.EMBER, appearance = st.appearance) {
                androidx.compose.runtime.CompositionLocalProvider(LocalOnSecondScreen provides true) {
                    CompanionHub(vm, CompanionInfo("Video app", "App", null, null, 0L, 0, 0, System.currentTimeMillis(), "", games[0].stableKey, besideApp = true)) { back++ }
                }
            }
        }
        frames(20)
        val rnd = java.util.Random(950L + (System.getenv("VOLTCAP_SEED")?.toLong() ?: 0L)); val bad = ArrayList<String>(); val been = HashSet<SecondPage>()
        for (look in listOf(Features.SecondLook.CLASSIC, Features.SecondLook.SHOWCASE)) {
            Features.secondLook.value = look; frames(20)
            repeat(System.getenv("VOLTCAP_MONKEY")?.toInt() ?: 120) { i ->
                if (!SecondPad.active && !SecondPad.enter()) { frames(20); if (!SecondPad.enter()) { bad += "$look step $i: nothing to light"; return@repeat } }
                val was = SecondPad.focused
                val code = when (rnd.nextInt(8)) { 0, 1, 2 -> KeyEvent.KEYCODE_BUTTON_A; 3 -> KeyEvent.KEYCODE_BUTTON_X; 4 -> KeyEvent.KEYCODE_DPAD_LEFT; 5 -> KeyEvent.KEYCODE_DPAD_RIGHT; 6 -> KeyEvent.KEYCODE_DPAD_UP; else -> KeyEvent.KEYCODE_DPAD_DOWN }
                compose.runOnUiThread { for (a in 0..1) SecondPad.key(androidx.compose.ui.input.key.KeyEvent(KeyEvent(0, 0, a, code, 0)), {}) }
                frames(14); been += vm.uiState.value.appearance.secondPage
                if (SecondPad.active && SecondPad.focused == null) { frames(20); if (SecondPad.active && SecondPad.focused == null) bad += "$look step $i: nothing lit after key $code on $was, page ${vm.uiState.value.appearance.secondPage}" }
            }
        }
        SecondPad.leave(); SecondScreenShown.value = false
        println("REALPAGES $been")
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun whatWasAskedForBelowOpensInVoltcap() {
        WhoPlaying.asked = true
        compose.setContent { ShelfLauncherTheme(appTheme = AppTheme.EMBER, appearance = flow.value.appearance) { LauncherScreen(viewModel = vm) } }
        frames(5); fill(); frames(200)
        assertFalse(count("Screens") > 0)
        compose.runOnUiThread { CompanionBridge.asked = CompanionBridge.SCREENS }
        frames(60)
        assertNull(CompanionBridge.asked)
        assertTrue(count("Screens") > 0)
    }
}
