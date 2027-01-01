package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 893: every game window on four screens with a long name and full facts, closed and with "More" open: no line cut at its upper or lower edge, no
 * word broken in two, no two texts on each other, every key whole on the screen. CLOUD RENDER. VOLTCAP_SHOT893=1: pictures in app/build/sweep893.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WindowSweep893RoboTest(private val layout: HomeLayout, private val screen: String) {
    companion object {
        private val SCREENS = mapOf("THOR_BIG" to ("w790dp-h444dp-land-mdpi" to 1f) /* 894: 1920 x 1080 at 389 dpi, text and parts at their largest (TestHooks.scale, as the hook on the device) */, "FLIP2_BIG" to ("w569dp-h320dp-land-mdpi" to 1.6f), "THOR" to ("w960dp-h540dp-land-mdpi" to 1f), "NOVA" to ("w640dp-h480dp-land-mdpi" to 1.3f), "KONKR" to ("w640dp-h427dp-land-mdpi" to 1.3f))
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun cases(): List<Array<Any?>> = HomeLayout.entries.filter { System.getenv("VOLTCAP_ONLY893")?.split(",")?.contains(it.name) ?: true }.flatMap { l -> SCREENS.keys.filter { System.getenv("VOLTCAP_SCREEN893")?.split(",")?.contains(it) ?: true }.map { arrayOf<Any?>(l, it) } }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun texts(): List<SemanticsNode> {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val out = mutableListOf<SemanticsNode>()
        // (only what is placed: a row a layout leaves out - WholeRows, "gives way" - stays in the tree at its parent's corner)
        fun walk(n: SemanticsNode) {
            if (!n.layoutInfo.isPlaced) return
            if (n.config.getOrNull(SemanticsProperties.Text) != null) out += n
            // (a node that clears its children's semantics - covered content, e.g. Blades' game blade under a page - is what
            // accessibility services see: nothing below it; the unmerged tree still lists it)
            if (n.config.isClearingSemantics) return
            n.children.forEach(::walk)
        }
        roots.forEach { r -> walk(r) }
        return out
    }

    private fun name(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    private fun layoutOf(n: SemanticsNode): TextLayoutResult? {
        val got = mutableListOf<TextLayoutResult>()
        val act = n.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: return null
        runCatching { act.action?.invoke(got) }
        return got.firstOrNull()
    }


    private fun said(n: SemanticsNode) = name(n).ifEmpty { n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty() }
    @org.junit.After fun ownSize() { TestHooks.scale.value = null; com.shelf.launcher.data.Features.easyToSee.value = false }
    private var rowSeen = false
    private fun look(what: String): List<String> {
        val dm = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView ?: return listOf("$what no window")
        val bad = mutableListOf<String>()
        val all = texts().filter { it.boundsInRoot.width > 0.5f && it.boundsInRoot.height > 0.5f && name(it).isNotBlank() }
        val shown = mutableListOf<Pair<String, androidx.compose.ui.geometry.Rect>>()
        val fades = mutableSetOf<androidx.compose.ui.geometry.Rect>() // (899: writing at the edge of a list that scrolls: it fades out there on purpose)
        for (n in all) {
            val r = layoutOf(n) ?: continue
            if (name(n).contains("old castle gate", ignoreCase = true) && n.boundsInRoot.height >= n.size.height - 1.5f) rowSeen = true
            var p = n.parent; var scrolls = false; var pane: androidx.compose.ui.geometry.Rect? = null
            while (p != null) { if (p.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null) { scrolls = true; if (pane == null) pane = p.boundsInRoot }; p = p.parent }
            if (!scrolls && (n.size.height - n.boundsInRoot.height > 3f || r.multiParagraph.height - r.size.height > 3f)) bad += "$what CUT '${name(n).take(40)}' text ${r.multiParagraph.height} box ${n.size.height} shown ${n.boundsInRoot.height}"
            val src = r.layoutInput.text.text
            if ((0 until r.lineCount - 1).any { l -> val e = r.getLineEnd(l, visibleEnd = true); e in 1 until src.length && src[e - 1].isLetter() && src[e].isLetter() }) bad += "$what BROKEN '${src.take(60)}'"
            // (where the letters are, not the box)
            val o = n.boundsInRoot; val left = (0 until r.lineCount).minOf { r.getLineLeft(it) }; val right = (0 until r.lineCount).maxOf { r.getLineRight(it) }
            val top = n.positionInRoot.y + (n.size.height - r.multiParagraph.height).coerceAtLeast(0f) * 0f
            // (one sliding line: measured without an edge, drawn inside its own)
            if (r.layoutInput.constraints.hasBoundedWidth) shown += name(n) to androidx.compose.ui.geometry.Rect(n.positionInRoot.x + left, top + r.getLineTop(0), n.positionInRoot.x + right, top + r.getLineBottom(r.lineCount - 1)).intersect(o)
                .also { w -> pane?.let { v -> if (w.bottom > v.bottom - 44f || w.top < v.top + 1f) fades += w } }
        }
        for (a in shown.indices) for (b in a + 1 until shown.size) {
            val x = shown[a].second.intersect(shown[b].second)
            if (shown[a].first != shown[b].first && x.width > 4f && x.height > 7f) // (a card hung a little askew: its rows' boxes cross by up to 6)
                bad += "$what ON EACH OTHER '${shown[a].first.take(30)}' ${shown[a].second} '${shown[b].first.take(30)}' ${shown[b].second}"
        }
        val w = dm.width; val h = dm.height
        fun walk(n: SemanticsNode) {
            if (!n.layoutInfo.isPlaced) return
            if (n.config.getOrNull(SemanticsActions.OnClick) != null && n.size.width in 1 until w * 9 / 10) {
                val q = androidx.compose.ui.geometry.Rect(n.positionInRoot.x, n.positionInRoot.y, n.positionInRoot.x + n.size.width, n.positionInRoot.y + n.size.height); val v = n.boundsInRoot
                var p = n.parent; var scrolls = false
                while (p != null) { if (p.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null || p.config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange) != null) scrolls = true; p = p.parent }
                // (914: the achievement you stand on is whole, its description too - half the windows cut it at the largest text)
                if (n.config.getOrNull(SemanticsProperties.Focused) == true && what.startsWith("page") && all.any { name(it).contains("old castle gate 1", ignoreCase = true) }) { println("914 $layout $screen $what ROW ${v.height.toInt()} of ${q.height.toInt()}"); if (q.height - v.height > 3f) bad += "$what ACHIEVEMENT CUT, ${v.height.toInt()} of ${q.height.toInt()}" }
                // (913: the key you start on whole, also where the keys scroll - Magazine at the largest text: a red sliver)
                if (!what.startsWith("page") && n.config.getOrNull(SemanticsProperties.Focused) == true && q.height - v.height > 3f) bad += "$what LIT KEY CUT '${said(n).take(30)}' $q shown $v"
                if (!scrolls && v.width > 0f && (q.left < -2f || q.top < -2f || q.right > w + 2f || q.bottom > h + 2f || q.height - v.height > 3f || q.width - v.width > 3f)) bad += "$what KEY '${said(n).take(30)}' $q shown $v"
            }
            // (914: a page opens at its top - twelve windows opened Details on the story, the facts scrolled out above it)
            n.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.let { if (what.startsWith("page") && it.value() > 1f) bad += "$what OPENED SCROLLED by ${it.value().toInt()} of ${it.maxValue().toInt()}" }
            if (n.config.isClearingSemantics) return
            n.children.forEach(::walk)
        }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        // 899: the window's own words stand out from what is really drawn behind them (measured on the picture). Before: "Hide from library" red on
        // the green blade 1.9 to 1, "About" lime on white 1.3, a lit "Options" black on the dark bar 2.5. (Not under More's or a page's turn: settled by now.)
        val b = hardwareShot(dm)
        shown.forEach { (t, r) -> drawnContrast(b, r).let { k ->
            if (t.lowercase().trim() in OWN_WORDS && k < 2.6f && r !in fades) bad += "$what FAINT '$t' ${"%.2f".format(k)} to 1"
            if (System.getenv("VOLTCAP_WEAK") != null && k < 3.2f) println("WEAK ${"%.2f".format(k)} $layout $screen $what '${t.take(60)}' ${r.left.toInt()},${r.top.toInt()} ${r.width.toInt()}x${r.height.toInt()}")
        } }
        if (System.getenv("VOLTCAP_SHOT893") != null) java.io.FileOutputStream(java.io.File(java.io.File("build/sweep893").apply { mkdirs() }, "${layout}_${screen}_$what.png")).use { o -> hardwareShot(dm).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) }
        return bad
    }

    @Test fun nothingCutOrOnEachOther() = sweep(com.shelf.launcher.data.Features.MissingArt.AUTOMATIC)

    /** 937 (D1005): "Classic" missing art, at the largest text: six windows cut the console's name on the small plate where the cover would be. */
    @Test fun nothingCutWithClassicMissingArt() {
        org.junit.Assume.assumeTrue(screen == "THOR_BIG")
        sweep(com.shelf.launcher.data.Features.MissingArt.AS_DESIGNED)
    }
    @org.junit.After fun artBack() { com.shelf.launcher.data.Features.missingArt.value = com.shelf.launcher.data.Features.missingArt.default }

    private fun sweep(art: com.shelf.launcher.data.Features.MissingArt) {
        com.shelf.launcher.data.Features.missingArt.value = art
        TestHooks.scale.value = if (screen == "THOR_BIG") 1.6f to 1.5f else null
        FileSelectNav.openColor = 0xFFF0B429 // (923: the lightest of its bright files; it took the colour another test had left)
        CoverFlight.headRight = null // (923: where a home drawn by another test ended its title)
        val (q, font) = SCREENS.getValue(screen); RuntimeEnvironment.setQualifiers(q); RuntimeEnvironment.setFontScale(font)
        val g = Game("Castlevania: Harmony of Despair and the Night of the Moon", "SNES", 1, SourceType.ROM, romPath = "/r/p.sfc")
        val meta = GameMetadata("p", "The night falls over the old castle once more. A young hunter takes the whip of the family and walks up the long road to the gate, alone. ".repeat(3), 1997, 88, 20, listOf("Platformer", "Action"), "QA Studio North", 12.0, 18.0, 25.0, 90)
        val state = LauncherUiState().copy(appearance = com.shelf.launcher.data.AppearanceSettings(homeLayout = layout) /* (899: the Twin windows draw by it) */, metadata = mapOf(g.stableKey to meta), raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 120, NumAchieved = 47)))
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.mainClock.autoAdvance = false
        val list = (1..12).map { i -> com.shelf.launcher.data.RaAchievementDetail(i, "The road to the old castle gate $i", "Walk up the whole road to the gate without being hit once, number $i.", 5 + i, null, null,
            if (i % 3 == 0) "2026-11-01 10:00:00" else null, null, unlockPercent = 10f + i, displayOrder = i) }
        val full = state.copy(raAchievementDetails = mapOf(g.stableKey to list))
        com.shelf.launcher.data.Features.easyToSee.value = System.getenv("VOLTCAP_EASY") != null // (901)
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.valueOf(System.getenv("VOLTCAP_THEME893") ?: "EMBER")) { GameWindow(layout, g, full, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {},
            options = listOf(WinOption("Add to favorites") {}, WinOption("Game settings") {}, WinOption("Hide from library", "Takes it off your library", destructive = true) {})) } }
        frames(180)
        val bad = look("closed").toMutableList()
        val more = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("More") { n -> n.config.getOrNull(SemanticsActions.OnClick) != null && said(n).lowercase().let { it == "more" || it.startsWith("more ") || it == "more options" } }).fetchSemanticsNodes().firstOrNull()
        if (more == null) println("893 $layout $screen has no More") else { compose.runOnUiThread { more.config[SemanticsActions.OnClick].action?.invoke() }; frames(90); bad += look("more") }
        // Its own pages, turned with R1 as on the device.
        val dlg = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        for (pg in 1..3) {
            for (act in listOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP)) { dlg.dispatchKeyEvent(android.view.KeyEvent(act, android.view.KeyEvent.KEYCODE_BUTTON_R1)); frames(1) }
            frames(60); bad += look("page$pg")
        }
        // (these show them another way: the TV's teletext by its own key, the Cross menu's own list, the Bar's row of medals)
        if (!rowSeen && layout !in setOf(HomeLayout.TV, HomeLayout.CROSS, HomeLayout.BAR)) bad += "no page shows a whole achievement"
        bad.forEach { println("893 $layout $screen $it") }
        org.junit.Assert.assertEquals(emptyList<String>(), bad)
    }
}

/** 899: words every window writes itself (the game's own texts may run out at a list's foot). */
private val OWN_WORDS = setOf("hide from library", "takes it off your library", "add to favorites", "game settings", "play", "start", "details", "achievements", "options", "trophies",
    "console", "year", "genre", "made by", "played", "about", "notes", "the story", "story", "full details", "full list", "save sync", "inspect", "more", "less")
