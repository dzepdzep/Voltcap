package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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
 * Release blocker A4 / D342 (high, "Home texts cut in HEIGHT (homecut 676u, box < 60 % of the line height) - RP Nova x1.3 ..."):
 * the same measure in the cloud, for every style home, KONKR (640 x 427 dp) and RP Classic (620 x 540 dp), x1.0 and x1.3, with long
 * real game names. A text is CUT IN HEIGHT when the part of it its parents let show is under 60 % of its own height (and it isn't simply
 * scrolled / slid out of a strip - only partly-visible text counts). Writes build/homecut342/report.tsv; fails on any cut so a fix can't
 * regress. CLOUD RENDER - the device check (homecut on the RP family) is still the final word.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class HomeCut342RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }

    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private data class Case(val layout: HomeLayout, val w: Dp, val h: Dp, val density: Float, val font: Float)

    @Test fun noHomeTextIsCutInHeight() {
        val names = listOf("Castlevania: Symphony of the Night", "The Legend of Zelda: The Minish Cap", "Final Fantasy Tactics Advance",
            "Chrono Trigger", "Metroid Fusion", "Sonic the Hedgehog 2", "Super Mario World 2: Yoshi's Island", "Golden Sun: The Lost Age",
            // (795: the hardware fixture's names behind D412-D417)
            "Shadow Of The Colossus", "Pokemon Emerald", "Mario Kart 64", "Super Mario Bros.")
        val plats = listOf("PS1", "GBA", "GBA", "SNES", "GBA", "Genesis", "SNES", "GBA", "PS2", "GBA", "N64", "NES")
        val games = names.mapIndexed { i, n -> Game(n, plats[i], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var case by mutableStateOf<Case?>(null)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val c = case ?: return@setContent
            val d0 = androidx.compose.ui.platform.LocalDensity.current
            val dens = androidx.compose.ui.unit.Density(d0.density * c.density, d0.fontScale * c.font)
            val cfg = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current).apply {
                screenWidthDp = (c.w.value / (dens.density / d0.density)).toInt(); screenHeightDp = (c.h.value / (dens.density / d0.density)).toInt()
            }
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(c.w, c.h)) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides dens, androidx.compose.ui.platform.LocalConfiguration provides cfg) {
                    com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                        androidx.compose.runtime.key(c) {
                            val st = LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = c.layout, loopRow = false))
                            StyleHome(c.layout, st, emptyMap(), emptyList(), actions,
                                modifier = Modifier.fillMaxSize().padding(top = if (c.layout.drawsUnderStatusBar()) 0.dp else 46.dp, start = 12.dp, end = 12.dp, bottom = 8.dp),
                                statusInset = if (c.layout.drawsUnderStatusBar()) 46.dp else 0.dp)
                        }
                    }
                }
            } }
        }
        val dir = File("build/homecut342").apply { mkdirs() }
        val report = File(dir, "report.tsv"); report.writeText("layout\tscreen\tscale\ttext\tvisible_pct\n")
        val cuts = ArrayList<String>()
        var shotNeeded: String? = null
        val cutRects = ArrayList<Rect>()
        // (893: + the Nova's 4:3 screen and the Flip 2 with its largest text, parts x1.5)
        val only = System.getenv("VOLTCAP_HOMECUT")?.split(",")
        val screens = listOf("KONKR" to (640.dp to 427.dp), "RPClassic" to (620.dp to 540.dp), "Nova" to (640.dp to 480.dp), "Flip2" to (853.dp to 480.dp), "ThorBig" to (790.dp to 444.dp)).filter { only == null || it.first in only }
        // (owner: "across all layouts and supported scaling levels": x0.85, x1.0, x1.3 (density x1.15 + font x1.3) and x1.5)
        val scales = listOf("0.85" to (0.9f to 0.85f), "1.0" to (1f to 1f), "1.3" to (1.15f to 1.3f), "1.5" to (1.25f to 1.5f))
        for (l in HomeLayout.entries.filter { it.styleHome }) for ((sn, wh) in screens) for ((scale, df) in if (sn == "Flip2" || sn == "ThorBig") listOf("1.6" to (1.5f to 1.6f)) else scales) {
            case = Case(l, wh.first, wh.second, df.first, df.second); frames(45)
            val sceneR = wh.first.value * 1f; val sceneB = wh.second.value * 1f // (mdpi: dp = px)
            fun walk(n: SemanticsNode) {
                val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                if (t != null && t.isNotBlank() && n.layoutInfo.isPlaced) {
                    val full = n.boundsInRoot
                    var vis = full
                    var p = n.layoutInfo.parentInfo
                    while (p != null) { if (p.isPlaced) vis = vis.intersect(p.coordinates.boundsInRoot()); p = p.parentInfo }
                    vis = vis.intersect(Rect(0f, 0f, sceneR, sceneB))
                    // only text that is partly on screen counts: wholly hidden (slid / scrolled away) is something else
                    // (the text's OWN laid-out height - a sliding / centred text's node can be far taller than its glyphs: Arcade's
                    // live tube name, one line sliding inside a tall box, read as "31 %" though every glyph showed)
                    val textH = runCatching {
                        val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                        n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                        out.firstOrNull()?.size?.height?.toFloat()
                    }.getOrNull()?.takeIf { it > 0f } ?: full.height
                    // (795, D413 / D415 / D416 - S1 KONKR x1.3: 'Colossu / s', 'Achievements' and 'Pokemo / n' broke inside a word; the
                    // device's homecut caught it, this test didn't look. A line that ends between two letters of one word is a cut too.)
                    val broken = runCatching {
                        val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                        n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                        val r = out.firstOrNull()
                        r != null && r.lineCount > 1 && (0 until r.lineCount - 1).any { li ->
                            val e = r.getLineEnd(li, visibleEnd = true); val src = r.layoutInput.text.text
                            e in 1 until src.length && src[e - 1].isLetter() && src[e].isLetter()
                        }
                    }.getOrDefault(false)
                    if (broken && vis.width > 2f && vis.height > 0f) {
                        shotNeeded = "${l}_${sn}_x$scale"; cutRects += full
                        cuts += "$l $sn x$scale: '${t.take(40)}' broken inside a word"
                        report.appendText("$l\t$sn\t$scale\t${t.take(60)}\tword-broken\n")
                    }
                    if (full.height > 4f && vis.width > 2f && vis.height > 0f) {
                        val pct = (vis.height / minOf(full.height, textH)).coerceAtMost(1f)
                        if (pct < 0.6f) {
                            shotNeeded = "${l}_${sn}_x$scale"
                            cutRects += full
                            cuts += "$l $sn x$scale: '${t.take(40)}' shows ${(pct * 100).toInt()} % of its height"
                            report.appendText("$l\t$sn\t$scale\t${t.take(60)}\t${(pct * 100).toInt()}\n")
                        }
                    }
                }
                n.children.forEach { walk(it) }
            }
            fun measure() = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
            val before = cuts.size
            measure()
            // (822, D510: twice on CI, on one of two machines, the first Timeline measured had its selected game's name at 9 % - whole on the same
            // commit elsewhere and from the first frame here. What the owner must never see is a name that STAYS cut: found once, the home gets
            // another second and is measured again. The first finding is printed with where it was, for whoever meets it next.)
            if (cuts.size > before) {
                val first = cuts.drop(before).joinToString(" | ")
                println("HOMECUT342 measured again at rest: $first at ${cutRects.joinToString()}")
                report.appendText("$l\t$sn\t$scale\t(measured again at rest: $first)\t\n")
                while (cuts.size > before) cuts.removeAt(cuts.size - 1)
                shotNeeded = null; cutRects.clear()
                frames(60); measure()
            }
            shotNeeded?.let { name ->
                val v = host!!
                val bm = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
                val cv = android.graphics.Canvas(bm); val paint = android.graphics.Paint().apply { color = android.graphics.Color.RED; style = android.graphics.Paint.Style.STROKE; strokeWidth = 2f }
                cutRects.forEach { r -> cv.drawRect(r.left, r.top, r.right, r.bottom, paint) }
                java.io.FileOutputStream(File(dir, "$name.png")).use { bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            shotNeeded = null; cutRects.clear()
        }
        println("HOMECUT342: ${cuts.size} cut texts\n" + cuts.joinToString("\n"))
        org.junit.Assert.assertTrue("Home texts cut in height (D342):\n" + cuts.joinToString("\n"), cuts.isEmpty())
    }
}
