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
 * 894 (D908, Thor): the REAL whole home of every layout - LauncherScreen with its status bar, as the app opens it - on the Thor's screen at the
 * largest sizes, one console picked, very long names: no text on another one, none under the status bar's. (HomeOverlap893 draws the homes without
 * it.) VOLTCAP_WHOLE=NAMES: only those; VOLTCAP_WHOLESHOT=1: pictures in app/build/whole894. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-mdpi", shadows = [AllFiles848::class])
internal class WholeHome894RoboTest {
    private val compose = oneThreadComposeRule()
    /** 949: VOLTCAP_WHOLESIZE=640x480 (dp): the same check on another screen. */
    private val size = org.junit.rules.TestRule { base, _ -> object : org.junit.runners.model.Statement() { override fun evaluate() {
        System.getenv("VOLTCAP_WHOLESIZE")?.split("x")?.let { (w, h) -> org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-mdpi") }
        base.evaluate()
    } } }
    @get:Rule val rules: RuleChain = RuleChain.outerRule(size).around(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun ownSize() { Features.easyToSee.value = false; TestHooks.scale.value = null; TestHooks.statusFake.value = null }
    private var view: android.view.View? = null
    /** The home the screen has really taken over (915: see [untilDrawn]). */
    @Volatile private var drawn: HomeLayout? = null

    /**
     * 915 (CI run 52993970661, one machine of two): on a busy machine the composition can stand still for a moment while the test's frames run on;
     * two homes long the one before was measured, and its name "moved at rest" when the right one came. Wait for the home itself, and fail if it
     * never comes: a home that wasn't there passed as checked.
     */
    private fun untilDrawn(l: HomeLayout) {
        val end = System.nanoTime() + 20_000_000_000L
        while (drawn != l && System.nanoTime() < end) { frames(1); if (drawn != l) Thread.sleep(5) }
        assertTrue("$l never came to the screen (still $drawn)", drawn == l)
    }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    /** 954: VOLTCAP_WHOLENAMES=script: names with marks over and under the letters, and in other scripts (the test machine has no Japanese font: boxes there). */
    private val names = if (System.getenv("VOLTCAP_WHOLENAMES") != null) listOf("Čudesna Šetnja: Žuti Đavo i Ćuprija", "Ägäis Übergröße", "Ścieżka Łowcy", "Ведьмак 3: Дикая Охота", "Ṻǻḉ Ȃǧĵ Ỗ") else listOf("Aaa · The Extraordinarily Long Chronicle of the Forgotten Lighthouse Keeper and the Seven Clockwork Islands", "Abd · Adventure", "Adi · SuperUltraMegaCompoundWord",
        "Castlevania: Symphony of the Night", "Chrono Trigger")

    private fun isGame(t: String) = t in names || t.startsWith("Row Game")

    @Suppress("UNCHECKED_CAST")
    @Test fun nothingLiesOnAnotherOrUnderTheStatusBar() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true; TestHooks.scale.value = (System.getenv("VOLTCAP_WHOLESCALE")?.toFloat() ?: 1f).let { k -> 1.6f * k to 1.5f * k }
        TestHooks.statusFake.value = mapOf("batt" to 75, "wifi" to 1)
        val vm = LauncherViewModel(ctx)
        Features.easyToSee.value = System.getenv("VOLTCAP_EASY") != null // (901)
        WhoPlaying.asked = true; com.shelf.launcher.data.BatterySaver.introSeen(ctx)
        val s = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>
        // (895, Thor: with counts on the covers and more than a screenful - without them the cut counts and the Library's second row were never seen)
        val games = (names + (1..20).map { "Row Game $it" }).mapIndexed { i, n -> Game(n, "SNES", 1, SourceType.ROM, romPath = "/r/$i.rom", raGameId = 100 + i) } + listOf("GBA", "PS1", "N64").map { Game("One on $it", it, 1, SourceType.ROM, romPath = "/r/$it.rom") }
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        val at = System.getenv("VOLTCAP_WHOLEAT")?.toInt() ?: 0 // (the game you are on)
        fun put(l: HomeLayout) { s.value = s.value.copy(games = games, libraryLoaded = true, focusedIndex = at, specialFilter = null, platformFilter = "SNES",
            raProgress = games.filter { it.raGameId != null }.associate { it.stableKey to com.shelf.launcher.data.RaGameProgress(NumPossibleAchievements = 120, NumAchieved = 24) },
            appearance = AppearanceSettings(homeLayout = l, loopRow = false, introStyle = com.shelf.launcher.data.IntroStyle.OFF)) }
        compose.mainClock.autoAdvance = false
        put(HomeLayout.CLASSIC)
        compose.setContent {
            view = androidx.compose.ui.platform.LocalView.current.rootView
            val on = vm.uiState.collectAsState().value.appearance.homeLayout
            androidx.compose.runtime.SideEffect { drawn = on }
            WithTestScale { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.valueOf(System.getenv("VOLTCAP_WHOLETHEME") ?: "EMBER"), appearance = s.value.appearance) { LauncherScreen(vm) } }
        }
        frames(60)
        if (System.getenv("VOLTCAP_CUBEGAMES") != null) { Features.cubeHome.value = false; frames(2) } // (Cube menu's games in place of its big cube)
        val only = System.getenv("VOLTCAP_WHOLE")?.split(",")
        val dir = File("build/whole894").apply { mkdirs() }
        val bad = ArrayList<String>()
        for (l in HomeLayout.pickable.filter { only == null || it.name in only }) {
            put(l); untilDrawn(l); frames(90); System.getenv("VOLTCAP_ZONE")?.let { z -> StyleNav.enter(StyleNav.Zone.valueOf(z), 0); frames(20) }
            // (at rest nothing changes its width or place: the category's name must not go back and forth between beside and under the clock)
            val seen = HashSet<List<String>>()
            repeat(6) {
                val now = ArrayList<String>()
                fun names(n: SemanticsNode) {
                    if (n.layoutInfo.isPlaced && n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.equals("Super Nintendo Entertainment System", true) } == true) now += "${n.size} ${n.positionInRoot}"
                    n.children.forEach { names(it) }
                }
                compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { names(it) }
                seen += now; frames(1)
            }
            if (seen.size > 1 && l != HomeLayout.CONSOLES) bad += "$l: the console's name moves at rest: ${seen.take(3)}"
            val shown = ArrayList<Pair<String, Rect>>(); val cutAtEdge = HashSet<String>()
            fun walk(n: SemanticsNode) {
                val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                if (t != null && t.isNotBlank() && n.layoutInfo.isPlaced) {
                    val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                    runCatching { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out) }
                    val r = out.firstOrNull(); val c = n.layoutInfo.coordinates
                    if (r != null && r.lineCount > 0 && c.isAttached) {
                        val o = c.findRootCoordinates()
                        val a = o.localPositionOf(c, androidx.compose.ui.geometry.Offset((0 until r.lineCount).minOf { r.getLineLeft(it) }, r.getLineTop(0)))
                        val b = o.localPositionOf(c, androidx.compose.ui.geometry.Offset((0 until r.lineCount).maxOf { r.getLineRight(it) }, r.getLineBottom(r.lineCount - 1)))
                        var vis = Rect(minOf(a.x, b.x), minOf(a.y, b.y), maxOf(a.x, b.x), maxOf(a.y, b.y)).intersect(Rect(0f, 0f, view!!.width.toFloat(), view!!.height.toFloat()))
                        if (maxOf(a.x, b.x) > view!!.width + 2f) cutAtEdge += t
                        // (a name that slides: only what shows in its own place)
                        n.layoutInfo.getModifierInfo().forEach { m -> if (m.coordinates.isAttached) vis = vis.intersect(m.coordinates.boundsInRoot()) }
                        var q = n.layoutInfo.parentInfo
                        while (q != null) { if (q.isPlaced) vis = vis.intersect(q.coordinates.boundsInRoot()); q = q.parentInfo }
                        if (vis.width > 2f && vis.height > 2f) shown += t to vis
                    }
                }
                n.children.forEach { walk(it) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().take(1).forEach { walk(it) } // (the home itself, not a window over it)
            // (the clock whole on the screen: a header that left it no room pushed it over the edge)
            shown.filter { it.first.endsWith("AM") || it.first.endsWith("PM") }.forEach { (t, _) -> if (cutAtEdge.any { it == t }) bad += "$l: the clock '$t' runs off the screen" }
            for (i in shown.indices) for (j in i + 1 until shown.size) {
                val x = shown[i].second.intersect(shown[j].second)
                // (Night's huge word behind everything is only a decoration.)
                if (l == HomeLayout.NIGHT && (shown[i].first.startsWith("SUPER NINT") || shown[j].first.startsWith("SUPER NINT"))) continue
                // (the cards of a hand lie behind one another: only the category's name counts there)
                if (l == HomeLayout.CARDS && shown[i].second.top > 60f && shown[j].second.top > 60f) continue
                // (the covers behind one another in the crate and on the console's row, each with its name)
                if ((l == HomeLayout.CRATE || l == HomeLayout.CONSOLES || l == HomeLayout.CUBE) && isGame(shown[i].first) && isGame(shown[j].first)) continue
                if (shown[i].first != shown[j].first && !(shown[i].first in names && shown[j].first in names) && x.width > 6f && x.height > 6f)
                    bad += "$l: '${shown[i].first.take(30)}' on '${shown[j].first.take(30)}' ${x.width.toInt()} x ${x.height.toInt()} at ${x.left.toInt()},${x.top.toInt()}"
            }
            if (System.getenv("VOLTCAP_WEAK") != null) hardwareShot(view!!).let { b -> shown.forEach { (t, r) -> drawnContrast(b, r).let { k -> if (k < 3.2f) println("WEAK ${"%.2f".format(k)} $l '${t.take(40)}' ${r.left.toInt()},${r.top.toInt()} ${r.width.toInt()}x${r.height.toInt()}") } } }
            if (System.getenv("VOLTCAP_WHOLESHOT") != null) { hardwareShot(view!!); frames(6)
                java.io.FileOutputStream(File(dir, "$l.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        }
        println("WHOLE894: ${bad.size}\n" + bad.joinToString("\n"))
        assertTrue("On the whole home:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
