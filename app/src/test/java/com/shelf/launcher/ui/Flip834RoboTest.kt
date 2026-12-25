package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.ConsoleNames
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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

/** 834 (D601 - D605, found on the Flip 2, 25 Dec 2026). VOLTCAP_834=1: pictures in app/build/flip834 (CLOUD RENDER). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Flip834RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    @org.junit.After fun leave() { CoverFlight.headRight = null }
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun shot(n: String) {
        if (System.getenv("VOLTCAP_834") == null) return
        repeat(8) { Thread.sleep(40); frames(3) }
        java.io.File("build/flip834").apply { mkdirs() }.resolve("$n.png").outputStream().use { hardwareShot(host!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** D601, D602: opened by touch, a field has its cursor behind the words that are there; folded, its box has the focus. */
    @Test fun aFieldOpenedByTouch() {
        var name by mutableStateOf("Toby"); var code by mutableStateOf("")
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { Column { ShelfTextField(name, { name = it }, "Name"); ShelfTextField(code, { code = it.uppercase().take(4) }, "Code") } } }
        frames(10)
        compose.onNode(hasText("Toby")).performSemanticsAction(SemanticsActions.OnClick); frames(30)
        val field = compose.onNode(hasSetTextAction() and hasText("Toby"))
        assertEquals(TextRange(4), field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        field.performSemanticsAction(SemanticsActions.InsertTextAtCursor) { it(AnnotatedString("qa")) }; frames(10)
        assertEquals("Tobyqa", name)
        compose.onNode(hasSetTextAction() and hasText("Tobyqa")).performSemanticsAction(SemanticsActions.OnImeAction); frames(30)
        val lit = compose.onAllNodes(isFocused()).fetchSemanticsNodes().joinToString { it.config.getOrNull(SemanticsProperties.Text).toString() }
        assertTrue("lit after the tick: '$lit'", "Tobyqa" in lit)
        // (what the caller changes - capitals, four letters - is what the field shows)
        compose.onNode(hasText("Code")).performSemanticsAction(SemanticsActions.OnClick); frames(30)
        compose.onNode(hasSetTextAction() and hasText("Code")).performSemanticsAction(SemanticsActions.InsertTextAtCursor) { it(AnnotatedString("abcdef")) }; frames(10)
        assertEquals("ABCD", code)
        assertEquals("ABCD", compose.onNode(hasSetTextAction() and hasText("Code")).fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
    }

    /** D605: a console whose folder isn't in the scanner's list keeps the folder's name as its key; the screens show the console's name. */
    @Test fun foldersReadAsTheirConsole() {
        assertEquals("WonderSwan Color", ConsoleNames.display("wonderswancolor")); assertEquals("WSC", ConsoleNames.short("wonderswancolor"))
        assertEquals("Neo Geo Pocket Color", ConsoleNames.display("ngpc")); assertEquals("Atari Lynx", ConsoleNames.display("atarilynx")); assertEquals("Atari 5200", ConsoleNames.display("atari5200"))
        assertEquals("Sega SG-1000", ConsoleNames.display("sg-1000")); assertEquals("My hacks", ConsoleNames.display("My hacks")); assertEquals("My hacks", ConsoleNames.short("My hacks"))
        assertEquals("SNES", ConsoleNames.short("SNES")); assertEquals("PSP", ConsoleNames.short("PSP"))
    }

    private var layout by mutableStateOf(HomeLayout.CROSS)
    private fun home(look: AppearanceSettings = AppearanceSettings(), more: Int = 0) {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val games = listOf("The Legend Of Zelda Ocarina Of Time", "Mario Kart 64", "Super Mario 64").plus((1..more).map { "Stand-in game $it" }).mapIndexed { i, n -> Game(n, "N64", 1, SourceType.ROM, romPath = "/r/$i.z64") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            val st = LauncherUiState(games = games, focusedIndex = 2, platformFilter = "N64", physicalMedia = games.associate { it.stableKey to emptyList() }, appearance = look.copy(homeLayout = layout),
                raProgress = games.associate { it.stableKey to com.shelf.launcher.data.RaGameProgress(10, 100, 8, 80) })
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(Color(0xFF101014)).padding(top = 34.dp)) {
                StyleHome(layout, st, emptyMap(), emptyList(), actions)
            } } } }
    }
    private fun texts(): List<Pair<Rect, TextLayoutResult>> {
        val out = mutableListOf<Pair<Rect, TextLayoutResult>>()
        fun walk(s: SemanticsNode) { if (!s.layoutInfo.isPlaced) return
            val r = mutableListOf<TextLayoutResult>(); s.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
            r.firstOrNull()?.let { out += Rect(s.positionInRoot, androidx.compose.ui.geometry.Size(s.size.width.toFloat(), s.size.height.toFloat())) to it }
            s.children.forEach(::walk) }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }

    /** D604: no layout's achievements chip lies over the name on a tile without a cover. */
    @Test fun theChipKeepsOffTheName() {
        home(); val bad = mutableListOf<String>(); var chips = 0
        for (l in HomeLayout.pickable) {
            compose.runOnUiThread { layout = l }; frames(30); shot(l.name)
            val all = texts()
            val chip = all.filter { it.second.layoutInput.text.text.startsWith("8/10") }
            chips += chip.size
            // (the chip round the words: 7 dp and 3 dp, and with the percent the bar and its tick before them)
            val chipRects = chip.map { (r, t) -> Rect(r.left - 1.5f * if ('%' in t.layoutInput.text.text) 50f else 7f, r.top - 3f, r.right + 10f, r.bottom + 3f) to t }
            for ((cr, _) in chipRects) for ((nr, n) in all) if ("Ocarina" in n.layoutInput.text.text) for (i in 0 until n.lineCount) {
                val line = Rect(nr.left + n.getLineLeft(i), nr.top + n.getLineTop(i) + 2f, nr.left + n.getLineRight(i), nr.top + n.getLineBottom(i) - 2f)
                if (line.overlaps(cr)) bad += "$l: '8/10' at $cr over line ${i + 1} at $line"
            }
        }
        println("FLIP834 chips on $chips"); assertTrue("chips: $chips", chips >= 12)
        assertEquals("", bad.joinToString("\n"))
    }

    /** D603: at x1.3 every word of the Dashboard's right column is whole. */
    @Test fun dashboardWordsAreWhole() {
        RuntimeEnvironment.setFontScale(1.3f); layout = HomeLayout.DASH
        val app = RuntimeEnvironment.getApplication()
        shadowOf(app).grantPermissions(android.Manifest.permission.ACCESS_NETWORK_STATE)
        val net = app.getSystemService(android.net.ConnectivityManager::class.java)
        val caps = org.robolectric.shadows.ShadowNetworkCapabilities.newInstance()
        shadowOf(caps).addTransportType(android.net.NetworkCapabilities.TRANSPORT_WIFI)
        shadowOf(net).setNetworkCapabilities(net.activeNetwork, caps)
        home(more = 35); frames(40); shot("DASH_x13")
        val all = texts()
        for (w in listOf("Library", "Network", "Battery", "Connected", "Offline", "38 games", "On this device")) for ((r, t) in all.filter { it.second.layoutInput.text.text == w })
            assertTrue("'$w' is cut: ${t.size} in $r", t.getLineRight(0) - t.getLineLeft(0) <= r.width + 1f && !brokenWord(t) && t.getLineEnd(t.lineCount - 1) == w.length)
        for (w in listOf("Library", "38 games", "Network", "Connected", "On this device")) assertTrue("$w is there", all.any { it.second.layoutInput.text.text == w })
    }
}
