package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.text.TextLayoutResult
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.Ps2Icons
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.YearRecap
import com.shelf.launcher.LauncherUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 842: what the Flip 2 check of 841 left (D706, D711 to D715), and Case stacks' work per step (D137). */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Fixes842RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var focus by mutableIntStateOf(20)
    /** The game the drawn home was last built for. */
    @Volatile private var seen = -1
    @org.junit.After fun leave() { KeyInput.lastWasKey = false; qa(false) }

    private fun qa(on: Boolean) = QaTrace::class.java.getDeclaredField("on").apply { isAccessible = true }.setBoolean(null, on)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private fun home(layout: HomeLayout, games: List<Game>) {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val at = focus; androidx.compose.runtime.SideEffect { seen = at }
            val st = LauncherUiState(games = games, focusedIndex = focus, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = layout))
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) { StyleHome(layout, st, emptyMap(), emptyList(), actions) } }
        }
    }
    private fun nodes(): List<SemanticsNode> { val out = mutableListOf<SemanticsNode>()
        fun walk(s: SemanticsNode) { if (s.layoutInfo.isPlaced) { out += s; s.children.forEach(::walk) } }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk); return out }
    private fun text(s: SemanticsNode): TextLayoutResult? = mutableListOf<TextLayoutResult>().also { r -> s.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r) }.firstOrNull()
    private fun lit(): List<SemanticsNode> = nodes().filter { it.config.getOrNull(SemanticsProperties.Focused) == true }
    private fun words(s: SemanticsNode): String { val b = StringBuilder(); fun w(n: SemanticsNode) { n.config.getOrNull(SemanticsProperties.Text)?.forEach { b.append(it.text).append(' ') }; n.children.forEach(::w) }; w(s); return b.toString() }

    /** D137: a step along Case stacks rebuilds the games round the middle, not every spine in both stacks. */
    @Test fun aStepInCaseStacksLeavesTheFarSpinesAlone() {
        val games = (1..60).map { Game("Game $it", "PS2", it, SourceType.ROM, romPath = "/r/$it.iso") }
        home(HomeLayout.STACKS, games); frames(40)
        val counts = QaTrace::class.java.getDeclaredField("counts").apply { isAccessible = true }.get(null) as java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.atomic.AtomicInteger>
        qa(true); org.robolectric.shadows.ShadowLog.clear(); counts.clear()
        // (936: failed a second time on one of CI's two machines, with nothing counted at all: the home hadn't been built for the new game yet. Wait for it.)
        repeat(5) { compose.runOnUiThread { focus++ }; frames(40); var more = 0; while (seen != focus && more++ < 50) frames(4) }
        assertEquals("the home follows the selection", focus, seen)
        val logged = org.robolectric.shadows.ShadowLog.getLogs().mapNotNull { l -> Regex("StkItem=(\\d+)").find(l.msg.orEmpty())?.groupValues?.get(1)?.toInt() }.sum()
        val n = logged + (counts["StkItem"]?.get() ?: 0)
        println("StkItem per step: ${n / 5f}")
        // (881: failed once on one of CI's two machines, not seen again: what was on screen and logged is said, to find out why.)
        assertTrue("it moved: focus $focus, trace ${QaTrace.on}, counts $counts, ${nodes().size} parts on screen, log ${org.robolectric.shadows.ShadowLog.getLogs().filter { it.tag == "VoltcapQA" }.takeLast(5).map { it.msg }}", n > 0)
        assertTrue("$n games rebuilt in 5 steps", n / 5f <= 16f)
    }

    /** D712: Cinema's tile without a cover shows a very long name in lines, whole. */
    @Test fun aVeryLongNameOnCinemasTileIsWhole() {
        val long = "The Long Chronicles of the Wandering Knight and the Seven Sleeping Towers of Ember"
        focus = 1
        home(HomeLayout.CINEMA, listOf(long, "Ico", long + " II").mapIndexed { i, n -> Game(n, "PS2", 1, SourceType.ROM, romPath = "/r/$i.iso") }); frames(60)
        val tiles = nodes().mapNotNull { s -> text(s)?.takeIf { it.layoutInput.text.text.startsWith("The Long") && s.size.width < 260 }?.let { s to it } }
        assertTrue("the tiles' names are there", tiles.isNotEmpty())
        for ((s, t) in tiles) assertTrue("${s.boundsInRoot} ${t.lineCount} lines", t.lineCount > 2 && !t.hasVisualOverflow && !brokenWord(t))
    }
    @Test fun ordinaryNamesKeepTheirLines() {
        assertEquals(3, styledTitleLines(35, true, 8)); assertEquals(2, styledTitleLines(80, false, 8)); assertEquals(6, styledTitleLines(80, true, 9)); assertEquals(5, styledTitleLines(80, true, 5))
    }

    /** D711: an icon that grows to twice its height in its animation stays in the picture; one that hardly moves is as large as ever. */
    @Test fun aSaveIconThatStretchesStaysWhole() {
        fun icon(grow: Float): Ps2Icons.Icon {
            fun at(top: Float) = floatArrayOf(-1f, top, -1f, 1f, top, 1f, -1f, 1f, 1f, -1f, top, -1f, 1f, 1f, 1f, 1f, 1f, -1f)
            val anim = Ps2Icons.Anim(60, 1f, arrayOf(at(-1f), at(-1f - 2f * grow)), arrayOf(floatArrayOf(0f, 1f, 30f, 0f, 60f, 1f), floatArrayOf(0f, 0f, 30f, 1f, 60f, 0f)))
            return Ps2Icons.Icon(1, 0, 6, at(-1f), FloatArray(12), IntArray(6) { -1 }, null, 2, anim)
        }
        fun box(i: Ps2Icons.Icon, s: Float): android.graphics.Rect { val m = Ps2IconMesh(i); m.animate(s)
            val b = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888); m.draw(android.graphics.Canvas(b), 200f, 200f, 0f)
            val out = android.graphics.Rect(200, 200, 0, 0); for (x in 0 until 200) for (y in 0 until 200) if (b.getPixel(x, y) != 0) out.union(x, y, x + 1, y + 1); return out }
        val tall = box(icon(1.5f), 0.5f)
        assertTrue("cut: $tall", tall.top > 0 && tall.bottom < 200 && tall.height() > 90)
        assertEquals("as before", box(icon(0f), 0f).height().toFloat(), box(icon(0.05f), 0f).height().toFloat(), 1f)
    }

    /** D711: a plain shell round a figure is told from the figure; an icon without one, or with a plain part beside the rest, has none. */
    @Test fun aPlainShellRoundAFigureIsFound() {
        val rnd = kotlin.random.Random(1)
        fun cloud(tris: Int, r: Float, x: Float = 0f) = FloatArray(tris * 9) { val v = if ((it / 3) % 3 == 0) r else -r; (if (rnd.nextBoolean()) v else -v) + if (it % 3 == 0) x else 0f }
        fun uv(tris: Int, plain: Boolean) = FloatArray(tris * 6) { if (plain) 30f else (it * 7 % 128).toFloat() }
        val shell = ps2Shell(cloud(40, 3f) + cloud(20, 1f), uv(40, true) + uv(20, false), 60)
        assertEquals((0 until 60).map { it < 40 }, shell?.toList())
        assertEquals(null, ps2Shell(cloud(40, 3f), uv(40, false), 40)); assertEquals(null, ps2Shell(cloud(40, 3f), uv(40, true), 40))
        assertEquals(null, ps2Shell(cloud(40, 1f, 9f) + cloud(20, 1f), uv(40, true) + uv(20, false), 60))
    }

    private fun dialog(byPad: Boolean, content: @androidx.compose.runtime.Composable () -> Unit) {
        KeyInput.lastWasKey = byPad; Features.warmUiStores()
        shadowOf(RuntimeEnvironment.getApplication()) // (the app is up)
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(!byPad)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { content() } }; frames(120)
    }
    private val game = Game("Contra III", "SNES", 1, SourceType.ROM, romPath = "/r/c.sfc")

    /** D713: opened with the pad the first control is lit; opened by touch nothing is. */
    @Test fun windowsOpenedWithThePadStartOnTheirFirstControl() {
        dialog(true) { ArtworkPickerDialog(game, null, false, null, onSet = { _, _ -> }, onSearch = {}, onClearAll = {}, onDismiss = {}) }
        assertTrue("lit: ${lit().map(::words)}", lit().any { "Search artwork" in words(it) })
    }
    @Test fun theShellPickerStartsOnItsSearch() { dialog(true) { CartShellPicker(game, null) {} }; assertTrue("lit: ${lit().map(::words)}", lit().any { "Search shells" in words(it) }) }
    @Test fun theGuideStartsOnItsFirstButton() {
        dialog(true) { GuideScreen(game, GuideUiState(game.stableKey), {}, {}, {}, {}, {}, {}, {}, {}) }
        assertTrue("lit: ${lit().map(::words)}", lit().any { "guides folder" in words(it) })
    }
    @Test fun openedByTouchNothingIsLit() {
        dialog(false) { ArtworkPickerDialog(game, null, false, null, onSet = { _, _ -> }, onSearch = {}, onClearAll = {}, onDismiss = {}) }
        assertTrue("lit: ${lit().map(::words)}", lit().none { words(it).isNotBlank() })
    }

    /** D714: with large text on a 480 dp high screen a whole row of shells shows under the filters. */
    @Test fun theShellPickerShowsShellsWithLargeText() {
        RuntimeEnvironment.setFontScale(1.3f); dialog(true) { CartShellPicker(game, null) {} }
        val done = nodes().first { text(it)?.layoutInput?.text?.text == "Done" }.boundsInRoot
        val names = nodes().filter { s -> text(s)?.layoutInput?.text?.text == "★ " + CartShells.of(CartShells.authenticIdFor("SNES", CaseCatalog.regionOf(game.romPath!!), game.stableKey))?.name }
        assertTrue("the game's own shell is in sight", names.isNotEmpty() && names.all { it.boundsInRoot.height > 8f && it.boundsInRoot.bottom < done.top })
    }

    /** D715: the light goes with R2 from week to month. */
    @Test fun theRecapsLightFollowsThePeriod() {
        dialog(true) { YearRecapDialog(YearRecap.period(YearRecap.Kind.WEEK), listOf(game), coverForLib = { null }, onDismiss = {}) }
        fun widthOf(k: YearRecap.Kind): Float = nodes().filter { text(it)?.layoutInput?.text?.text == k.label }.maxOf { it.boundsInRoot.width / it.size.width }
        fun press(k: Key) { compose.onAllNodes(isRoot()).let { r -> r[r.fetchSemanticsNodes().lastIndex].performKeyInput { pressKey(k) } }; frames(20) }
        // (867, D771: it opens in the page - Left goes a week back at once; Up lights the button of the period shown)
        assertTrue("in the page", widthOf(YearRecap.Kind.WEEK) < 1.02f)
        val before = nodes().mapNotNull { text(it)?.layoutInput?.text?.text }
        press(Key.DirectionLeft)
        // (868: the week is added up off the main thread - on a slow computer the page still said this week after 20 frames.)
        fun moved() = nodes().mapNotNull { text(it)?.layoutInput?.text?.text } != before
        var wait = 0; while (!moved() && wait++ < 200) { Thread.sleep(10); frames(2) }
        assertTrue("Left: the week before", moved())
        press(Key.DirectionUp)
        assertTrue("week lit", widthOf(YearRecap.Kind.WEEK) > 1.04f)
        press(Key.ButtonR2)
        assertTrue("month lit", widthOf(YearRecap.Kind.MONTH) > 1.04f); assertTrue("week not", widthOf(YearRecap.Kind.WEEK) < 1.02f)
    }
    @Test fun theRecapOpenedByTouchLightsNothing() {
        dialog(false) { YearRecapDialog(YearRecap.period(YearRecap.Kind.WEEK), listOf(game), coverForLib = { null }, onDismiss = {}) }
        assertTrue(nodes().filter { text(it)?.layoutInput?.text?.text == "Week" }.all { it.boundsInRoot.width / it.size.width < 1.02f })
    }
}
