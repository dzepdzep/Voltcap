package com.shelf.launcher.ui

import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.os.Looper
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.printToString
import androidx.compose.ui.semantics.SemanticsActions
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import java.time.Duration

/**
 * Lets Robolectric start Compose's test activity (ComponentActivity) without ui-test-manifest's manifest entry: the unit test
 * manifest isn't merged with test dependencies, so the activity is registered with Robolectric's package manager instead.
 */
internal class RegisterComposeTestActivity : TestRule {
    override fun apply(base: Statement, description: Description): Statement = object : Statement() {
        override fun evaluate() {
            val app = RuntimeEnvironment.getApplication()
            val cn = ComponentName(app.packageName, ComponentActivity::class.java.name)
            val pm = shadowOf(app.packageManager)
            pm.addActivityIfNotPresent(cn)
            pm.addIntentFilterForActivity(cn, IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) })
            forgetDrawnHomes()
            base.evaluate()
        }
    }
}

/** 845: what a home drawn earlier in the same worker left behind: how the Voltcap row placed its names, where the TV room's screen and figure stand; and whether a button came last. */
internal fun forgetDrawnHomes() {
    TextAlignPrefs.classicDrawn = null; KeyInput.lastWasKey = false
    TvScreen.rect = null; TvScreen.front = null; TvScreen.displayId = -1
}

/**
 * Popup native pages (12 Nov, Phase 2): the REAL game window of each native-page layout composed on the JVM (Robolectric +
 * Compose UI test) at the KONKR's 640 × 427 dp, driven with key events through the window's own dialog (the path a
 * controller's keys take: the dialog's key dispatch, the window's key handlers, Compose focus, the back dispatcher).
 * Frames are stepped one by one (16 ms); the focus is checked on every frame of a page change, not only once it settles.
 * Not hardware: Android's real input timing, the GPU and the handheld's display are not in this.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
class WinFocusRoboTest(private val layout: HomeLayout, private val plain: Boolean) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} plain={1}")
        // (Phase 3 / 9: every layout - B onto the opener, popup-first, no Play after B are shared rules; the bumper walk is the
        // native-page layouts' own.)
        // (plain: Settings › Game window › the layouts' own windows off - the plain window every layout then shares.)
        fun layouts(): List<Array<Any>> = HomeLayout.values().map { arrayOf<Any>(it, false) } +
            listOf(HomeLayout.CLASSIC, HomeLayout.SHELF, HomeLayout.STORAGE).map { arrayOf<Any>(it, true) }
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private var plays = 0
    private var closes = 0
    private var optionHits = 0
    private val game = Game("Probe Quest", "SNES", 1, SourceType.ROM, romPath = "/r/p.sfc")

    private var scenesBefore = true
    @org.junit.After fun restoreScenes() { com.shelf.launcher.data.Features.winScenes.state.value = scenesBefore }

    private fun open() {
        scenesBefore = com.shelf.launcher.data.Features.winScenes.state.value
        com.shelf.launcher.data.Features.winScenes.state.value = !plain
        // (The window has endless motion - marquees, glows: an auto-advancing clock never goes idle. Frames are stepped here.)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            GameWindow(
                layout, game, LauncherUiState(), emptyMap(), onClose = { closes++ }, onPlay = { plays++ }, onFullDetails = {}, onNeedMedia = {},
                options = listOf(WinOption("Probe option") { optionHits++ }, WinOption("Second probe option") {})
            )
        }
        frames(150)   // opened, Play asked for (update 122's asks run up to ~1.5 s)
    }

    /** One 16 ms frame: Compose's clock and the main looper (SystemClock, Handler posts) together. */
    private fun frames(n: Int, each: () -> Unit = {}) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        each()
    }

    private fun dialog() = ShadowDialog.getLatestDialog() ?: error("the window's dialog is not showing")

    /** A key pressed and released through the dialog, as a controller's key arrives. */
    private fun key(code: Int) {
        val d = dialog()
        d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        frames(1)
        d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    private fun label(n: SemanticsNode): String {
        val c = n.config
        val t = c.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""
        val d = c.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ") ?: ""
        return (t + " " + d).trim()
    }

    private fun focused(): List<String> = compose.onAllNodes(isFocused()).fetchSemanticsNodes(atLeastOneRootRequired = false).map(::label)

    private fun tree(): String = runCatching { compose.onAllNodes(isRoot()).let { r -> (0 until r.fetchSemanticsNodes().size).joinToString("\n") { r[it].printToString(80) } } }.getOrDefault("?")

    // (distinct: a control's text and its description often say the same word - "Options Options")
    private fun words(l: String) = l.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }.distinct()

    /** The game-options control in each layout's own words (TV room: "Game options", Channel grid: "Config"). */
    private val OPTIONS_NAMES = listOf(listOf("options"), listOf("game", "options"), listOf("config"))

    /** A control whose label is [text] (case and the icon glyphs ignored: the layouts' looks write "OPTIONS", "▶, PLAY"). */
    private fun clickable(text: String): SemanticsMatcher = SemanticsMatcher("control '$text'") { n ->
        n.config.contains(SemanticsActions.OnClick) && words(label(n)) == words(text)
    }

    private fun click(text: String) {
        val nodes = compose.onAllNodes(clickable(text)).fetchSemanticsNodes()
        assertTrue("$layout: no '$text' control; controls ${controls()}", nodes.isNotEmpty())
        // (the window's own action, not a tab of the same name: the last one drawn)
        compose.onAllNodes(clickable(text))[nodes.size - 1].performSemanticsAction(SemanticsActions.OnClick)
    }

    /** Options: on the window, or behind More (the compact windows, update 451). */
    private val optionsControl = SemanticsMatcher("Options") { n -> n.config.contains(SemanticsActions.OnClick) && words(label(n)) in OPTIONS_NAMES }

    private fun openOptions() {
        if (compose.onAllNodes(optionsControl).fetchSemanticsNodes().isEmpty()) {
            // More: "More", or the dots (Tiles' "•••")
            val more = SemanticsMatcher("More") { n -> n.config.contains(SemanticsActions.OnClick) && (words(label(n)) == listOf("more") || label(n).trim() == "•••") }
            val ms = compose.onAllNodes(more).fetchSemanticsNodes()
            assertTrue("$layout: no Options and no More; controls ${controls()}", ms.isNotEmpty())
            compose.onAllNodes(more)[ms.size - 1].performSemanticsAction(SemanticsActions.OnClick)
            frames(12)
        }
        val os = compose.onAllNodes(optionsControl).fetchSemanticsNodes()
        assertTrue("$layout: no Options control; controls ${controls()}", os.isNotEmpty())
        compose.onAllNodes(optionsControl)[os.size - 1].performSemanticsAction(SemanticsActions.OnClick)
    }

    private fun onOptionsButton(f: List<String>) = f.size == 1 && words(f[0]) in OPTIONS_NAMES

    /** [text] is on screen (case ignored: several looks write in capitals). */
    private fun shows(text: String): Boolean = compose.onAllNodes(hasText(text, substring = true, ignoreCase = true), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()

    /** The labels of every control on screen (for failure messages). */
    private fun controls(): List<String> = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)).fetchSemanticsNodes(atLeastOneRootRequired = false).map(::label)

    /** The Play control's label in this layout (look.play: "Play", "Start", "Load"...): the one focused right after opening. */
    private fun playLabel(): String {
        val f = focused()
        assertEquals("$layout: one control lit after opening, found $f\n${tree()}", 1, f.size)
        return f[0]
    }

    @Test fun opensOnPlayAndPlayWorksAfterTheGuard() {
        open()
        val play = playLabel()
        assertTrue("$layout: opened on '$play'", play.isNotBlank())
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        frames(2)
        assertEquals("$layout: A on Play after the open guard starts the game", 1, plays)
    }

    /** 890 (D885, Flip 2): Right and Down from Play never end on the "B Back" hint, which shows no light; one control stays lit. */
    @Test fun theBackHintIsForAFinger() {
        open()
        val seen = mutableListOf<List<String>>()
        for (code in listOf(KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT)) repeat(5) { key(code); frames(4); seen += focused() }
        // (TV room's and the plain window's Back is one of the lit buttons, not the hint)
        val button = plain || layout == HomeLayout.TV
        assertTrue("$layout: on the hint, or nothing lit: $seen", seen.none { f -> f.isEmpty() || !button && f.any { "back" in words(it) } })
    }

    @Test fun backFromOptionsLandsOnTheOpenerOnEveryFrame() {
        open()
        val play = playLabel()
        openOptions()
        frames(30)                                   // the page change (NATIVE_PAGE_MS 280) has run
        assertTrue("$layout: Options page shows the game's options\n${tree()}", shows("Probe option"))
        val lit = mutableListOf<List<String>>()
        key(KeyEvent.KEYCODE_BACK)
        frames(30) { lit += focused() }
        assertFalse("$layout: Play was lit during B's page change: $lit", lit.any { play in it })
        assertTrue("$layout: frames with nothing lit after B: ${lit.count { it.isEmpty() }} of ${lit.size}: $lit", lit.count { it.isEmpty() } <= 2)
        assertTrue("$layout: B settles on the control that opened the page, lit ${focused()}\n${tree()}", onOptionsButton(focused()))
        assertEquals(0, plays); assertEquals("$layout: B on a page goes back to the main page, not out", 0, closes)
    }

    @Test fun rapidBThenANeverStartsTheGame() {
        open()
        openOptions()
        frames(30)
        key(KeyEvent.KEYCODE_BACK)
        frames(1)
        key(KeyEvent.KEYCODE_DPAD_CENTER)            // A one frame after B
        frames(30)
        assertEquals("$layout: a quick A after B started the game", 0, plays)
        assertEquals(0, closes)
    }

    /** One-press rule (R23): an A ~100 ms after B is the opener's - it opens that page again, never ignored, never Play. */
    @Test fun anASoonAfterBActsOnTheOpener() {
        open()
        openOptions()
        frames(30)
        key(KeyEvent.KEYCODE_BACK)
        frames(6)
        key(KeyEvent.KEYCODE_DPAD_CENTER)
        frames(30)
        assertEquals("$layout: an A after B started the game", 0, plays)
        assertTrue("$layout: an A 100 ms after B was ignored (Options not reopened), lit ${focused()}\n${tree()}", shows("Probe option"))
    }

    @Test fun bInTheMiddleOfAPageChange() {
        open()
        val play = playLabel()
        openOptions()
        frames(4)                                    // mid page change (~64 of 280 ms)
        key(KeyEvent.KEYCODE_BACK)
        val lit = mutableListOf<List<String>>()
        frames(40) { lit += focused() }
        assertFalse("$layout: Play lit after an interrupted page change: $lit", lit.any { play in it })
        assertTrue("$layout: interrupted change settles on the opener, lit ${focused()}\n${tree()}", onOptionsButton(focused()))
        assertEquals(0, plays); assertEquals(0, closes)
        assertFalse("$layout: the left page is gone", shows("Second probe option"))
    }

    @Test fun bumpersWalkThePagesAndFocusStaysOnAVisibleControl() {
        org.junit.Assume.assumeTrue("L1 / R1 page walk: native-page layouts only", !plain && nativePages(winSceneFor(layout)))
        open()
        val play = playLabel()
        openOptions()
        frames(30)
        val lit = mutableListOf<List<String>>()
        // R1 / L1 quickly, twice each, then settle: never two lit controls, never Play on a page that isn't Details,
        // the game never starts, the window never closes.
        val trace = StringBuilder()
        for (code in listOf(KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_L1)) {
            trace.append(if (code == KeyEvent.KEYCODE_BUTTON_R1) " R1@" else " L1@").append(focused())
            key(code); frames(3) { lit += focused() }
        }
        frames(40) { lit += focused() }
        assertTrue("$layout: two controls lit at once: ${lit.filter { it.size > 1 }}", lit.none { it.size > 1 })
        assertEquals(0, plays); assertEquals(0, closes)
        assertEquals("$layout: settled with one control lit\n${tree()}", 1, focused().size)
        // R1 R1 L1 L1 from Options is back on Options
        assertTrue("$layout: back on the Options page after R1 R1 L1 L1 (lit before each press:$trace)\n${tree()}", shows("Probe option"))
        key(KeyEvent.KEYCODE_BACK); frames(30)
        assertTrue("$layout: B after the bumpers lands on the opener, not '$play': ${focused()}", onOptionsButton(focused()))
    }

    /** Phase 5: the window still opening - A (its press may be the one that opened it) never plays; B then A never plays. */
    @Test fun aOrBWhileOpeningNeverStartsTheGame() {
        compose.mainClock.autoAdvance = false
        scenesBefore = com.shelf.launcher.data.Features.winScenes.state.value
        com.shelf.launcher.data.Features.winScenes.state.value = !plain
        compose.setContent {
            GameWindow(layout, game, com.shelf.launcher.LauncherUiState(), emptyMap(), onClose = { closes++ }, onPlay = { plays++ }, onFullDetails = {}, onNeedMedia = {},
                options = listOf(WinOption("Probe option") { optionHits++ }))
        }
        frames(3)
        key(KeyEvent.KEYCODE_DPAD_CENTER)              // A while it grows in
        frames(3)
        key(KeyEvent.KEYCODE_BACK)                     // B while it grows in
        frames(2)
        key(KeyEvent.KEYCODE_DPAD_CENTER)              // A while it flies back
        frames(90)
        assertEquals("$layout: a press while opening / closing started the game", 0, plays)
    }

    /** Phase 5: rapid B A B A on the main page (B closes the window; the A's land on a closing window): never Play. */
    @Test fun rapidBABAOnTheMainPageNeverStartsTheGame() {
        open()
        for (code in listOf(KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_DPAD_CENTER)) { key(code); frames(4) }
        frames(90)
        assertEquals("$layout: rapid B A B A started the game", 0, plays)
    }
}
