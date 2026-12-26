package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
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

/** 835: the look through every home (CLOUD RENDER with VOLTCAP_835=1: app/build/look835), and what it found (D607, D608). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Look835RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private var layout by mutableStateOf(HomeLayout.CINEMA)
    @org.junit.After fun leave() { CoverFlight.headRight = null }

    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private fun home(focus: Int, filter: String?, names: List<Pair<String, String>>) {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val games = names.mapIndexed { i, (n, p) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            val st = LauncherUiState(games = games, platformFilter = filter, focusedIndex = focus, physicalMedia = games.associate { it.stableKey to emptyList() }, appearance = AppearanceSettings().copy(homeLayout = layout),
                raProgress = games.associate { it.stableKey to com.shelf.launcher.data.RaGameProgress(10, 100, 8, 80) })
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(System.getenv("VOLTCAP_BG")?.let { Color(android.graphics.Color.parseColor(it)) } ?: Color(0xFF2A3450)).padding(top = 34.dp)) {
                StyleHome(layout, st, emptyMap(), emptyList(), actions)
            } } } }
    }
    private val zelda = listOf("The Legend Of Zelda Ocarina Of Time" to "N64", "Mario Kart 64" to "N64", "Super Mario 64" to "N64")
    private val mixed = listOf("Castlevania: Symphony of the Night" to "PS1", "Donkey Kong Country 2: Diddy's Kong Quest" to "SNES", "Ico" to "PS2", "Rhyme Rider Kerorican" to "WonderSwanColor",
        "Metal Slug Mobile Impact" to "NGage", "Super Smash Bros. Melee" to "GameCube", "Pokemon Mystery Dungeon: Explorers of Sky" to "NDS", "Tetris" to "GB", "Daytona USA: Championship Circuit Edition" to "Saturn", "Portal 2" to "Steam")

    private fun texts(): List<Pair<Rect, TextLayoutResult>> {
        val out = mutableListOf<Pair<Rect, TextLayoutResult>>()
        fun walk(s: SemanticsNode) { if (!s.layoutInfo.isPlaced) return
            val r = mutableListOf<TextLayoutResult>(); s.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
            r.firstOrNull()?.let { out += Rect(s.positionInRoot, androidx.compose.ui.geometry.Size(s.size.width.toFloat(), s.size.height.toFloat())) to it }
            s.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    /** D607: Pocket Quest's category names stand in the middle of the bar, beside their icons. */
    @Test fun pocketQuestTabsAreInTheMiddle() {
        layout = HomeLayout.POCKET; home(1, "N64", zelda); frames(40)
        val all = texts(); val brand = all.first { it.second.layoutInput.text.text.equals("voltcap", true) }.first
        for (w in listOf("All", "Continue playing")) { val (r, t) = all.first { it.second.layoutInput.text.text == w }
            val ink = r.top + (t.getLineTop(0) + t.getLineBottom(t.lineCount - 1)) / 2f
            assertEquals("$w beside ${brand.center.y}", brand.center.y, ink, 4f) }
    }

    /** D608: Cinema's tile without art shows the whole name. */
    @Test fun cinemaTileNameIsWhole() {
        layout = HomeLayout.CINEMA; home(1, "N64", zelda); frames(60)
        val tiles = texts().filter { it.second.layoutInput.text.text == "The Legend Of Zelda Ocarina Of Time" && it.first.width < 200f }
        assertTrue("the tile's name is there", tiles.isNotEmpty())
        for ((r, t) in tiles) assertTrue("cut at $r (${t.lineCount} lines)", !t.hasVisualOverflow && (0 until t.lineCount).all { t.getLineRight(it) <= r.width + 1f })
    }

    /** D610: a long Library name on a game you're not on stands still, its end fading out - not a slide cut off at the tile's edge. */
    @Test fun libraryNamesStandStill() {
        layout = HomeLayout.LIBRARY; home(3, null, mixed); frames(90)
        val found = mutableListOf<Rect>()
        fun walk(n: SemanticsNode) { val r = mutableListOf<TextLayoutResult>(); n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
            if (r.firstOrNull()?.layoutInput?.text?.text?.startsWith("Castlevania") == true) found += n.boundsInRoot; n.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        val b = found.maxByOrNull { it.top }!!; val shot = hardwareShot(host!!)
        fun bright(from: Float, to: Float): Int { var m = 0
            for (x in (b.left + b.width * from).toInt() until (b.left + b.width * to).toInt()) for (y in b.top.toInt() until b.bottom.toInt()) m = maxOf(m, android.graphics.Color.red(shot.getPixel(x, y))); return m }
        assertTrue("the name is drawn", bright(0f, 0.5f) > 200)
        assertTrue("cut at full strength: ${bright(0.95f, 1f)}", bright(0.95f, 1f) < 150)
    }

    /** D612: File select's two-line name keeps its lines together when it steps down in size. */
    @Test @Config(qualifiers = "w640dp-h480dp-land-hdpi") fun fileSelectNameLinesStayTogether() {
        RuntimeEnvironment.setFontScale(1.3f); layout = HomeLayout.FILESELECT; home(3, null, mixed); frames(60)
        val two = texts().map { it.second }.filter { it.lineCount == 2 && it.layoutInput.text.text.startsWith("Daytona") }
        assertTrue("a two-line name is there", two.isNotEmpty())
        for (t in two) { val glyph = t.layoutInput.density.run { t.layoutInput.style.fontSize.toPx() }
            val pitch = t.getLineBaseline(1) - t.getLineBaseline(0)
            assertTrue("lines $pitch apart at $glyph", pitch <= glyph * 1.25f) }
    }

    /** D613, D614: with large text a coverless tile's name stands in whole lines - not one faded line, and no ':' by itself on the next. */
    @Test fun largeTextNamesAreWhole() {
        RuntimeEnvironment.setFontScale(1.3f); layout = HomeLayout.CHAN; home(3, null, mixed); frames(60)
        for (l in listOf(HomeLayout.CHAN, HomeLayout.TWIN_ICONS)) { compose.runOnUiThread { layout = l }; frames(60)
            val names = texts().map { it.second }.filter { t -> mixed.any { it.first == t.layoutInput.text.text && it.first.length > 24 } }
            assertTrue("$l: ${names.size} long names", names.size >= 4)
            for (t in names) { val n = t.layoutInput.text.text
                assertTrue("$l '$n': one line of ${t.size.width} px", t.lineCount > 1)
                assertTrue("$l '$n': a word is broken", !brokenWord(t)) } }
    }

    /** D616: Twin desk's rows show their console under a two-line name with large text. */
    @Test fun twinDeskConsoleLineIsWhole() {
        RuntimeEnvironment.setFontScale(1.3f); layout = HomeLayout.TWIN_DESK; home(2, null, mixed); frames(60)
        val lines = texts().filter { it.second.layoutInput.text.text in listOf("Nintendo DS", "Super Nintendo Entertainment System", "PlayStation 2") }
        assertTrue("rows are there", lines.isNotEmpty())
        for ((r, t) in lines) assertTrue("'${t.layoutInput.text.text}' ${r.height} of ${t.getLineBottom(0)} px", r.height >= t.getLineBottom(0) - 1f)
    }

    /** D617: File select's block in the top row rocks clear of "SELECT FILE". */
    @Test fun fileSelectClearOfItsTitle() {
        layout = HomeLayout.FILESELECT; home(0, "PS1", mixed.take(1)); frames(60)
        val (r, t) = texts().first { it.second.layoutInput.text.text == "SELECT FILE" }; val foot = (r.top + t.getLineBaseline(0)).toInt()
        repeat(40) { i -> frames(6); val b = hardwareShot(host!!)
            for (x in r.left.toInt() until r.right.toInt() step 2) for (y in foot - 6..foot) { val c = b.getPixel(x, y)
                assertTrue("the block's edge on the title at $x,$y, moment $i", !(android.graphics.Color.red(c) > 200 && android.graphics.Color.blue(c) < 140)) } }
    }

    /** D618: Cover details' console line under a two-line name stands clear of the case. */
    @Test fun coverDetailsConsoleLineIsFree() {
        layout = HomeLayout.COVERDETAILS; home(0, null, listOf("Castlevania: Symphony of the Night" to "PS2")); frames(60)
        val line = texts().first { it.second.layoutInput.text.text == "PlayStation 2" }
        assertTrue("stage ${CoverFlight.stage?.top} under ${line.first.bottom}", CoverFlight.stage!!.top >= line.first.bottom - 38f)
    }

    private fun look(name: String, scale: Float, names: List<Pair<String, String>> = mixed, filter: String? = null) {
        assumeTrue(System.getenv("VOLTCAP_835") != null)
        RuntimeEnvironment.setFontScale(scale); home(minOf(3, (names.size - 1).coerceAtLeast(0)), filter, names)
        val dir = java.io.File("build/look835/$name").apply { mkdirs() }
        for (l in HomeLayout.pickable) { compose.runOnUiThread { layout = l }; frames(if (l == HomeLayout.TERMINAL) 160 else 40); repeat(4) { Thread.sleep(30); frames(2) }
            dir.resolve("$l.png").outputStream().use { hardwareShot(host!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
    }
    @Test fun lookWide() = look("wide", 1f)
    @Test fun lookWideLarge() = look("wide13", 1.3f)
    @Test @Config(qualifiers = "w640dp-h480dp-land-hdpi") fun lookNova() = look("nova", 1f)
    @Test @Config(qualifiers = "w640dp-h480dp-land-hdpi") fun lookNovaLarge() = look("nova13", 1.3f)
    @Test fun lookEmpty() = look("widempty", 1f, emptyList())
    @Test fun lookOne() = look("wideone", 1f, mixed.take(1), "PS1")
    @Test fun lookTwoLarge() = look("widetwo13", 1.3f, zelda.take(2), "N64")
}
