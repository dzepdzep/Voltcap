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
import androidx.compose.ui.semantics.SemanticsActions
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
 * 809 (D445, owner 2 Dec): "approve a selected tile's faded name only when the full game name is clearly visible in an adjacent
 * dedicated title area. Otherwise, provide sufficient space for the complete name. Apply this rule consistently." The same rule as
 * homecut.py's title_beside, for every style home in the cloud: KONKR (640 x 427 dp) and RP Classic (620 x 540 dp), x1.0 and x1.3,
 * the hardware fixture's names on no-art tiles (console badges on), the long name selected. A no-art name plate (QaClip.Plate) is
 * whole when it neither slides / fades (QaClip.Slides) nor overflows its layout nor is clipped by a parent. Otherwise it passes only
 * on the selected tile (QaClip.Lit / LitGame) with the same name whole in a QaClip.Title text within 24 dp of that tile. Writes
 * build/plate809/report.tsv. CLOUD RENDER - homecut on the handheld stays the final word.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class PlateRule809RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; QaClip.litMarks = true }
    @org.junit.After fun done() { QaClip.litMarks = false }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private var host: android.view.View? = null
    private data class Case(val layout: HomeLayout, val w: Dp, val h: Dp, val density: Float, val font: Float)

    private fun SemanticsNode.up(): Sequence<SemanticsNode> = generateSequence(this) { it.parent }
    private fun SemanticsNode.has(key: androidx.compose.ui.semantics.SemanticsPropertyKey<Boolean>) = up().any { it.config.getOrNull(key) == true }
    private fun SemanticsNode.text() = config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
    private fun SemanticsNode.layoutResult() = runCatching {
        val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
        config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out); out.firstOrNull()
    }.getOrNull()
    private fun SemanticsNode.visible(): Rect {
        var vis = boundsInRoot; var p = layoutInfo.parentInfo
        while (p != null) { if (p.isPlaced) vis = vis.intersect(p.coordinates.boundsInRoot()); p = p.parentInfo }
        return vis
    }
    /** Why the text is not whole (null = whole): slides / fades, its own layout overflows, or the TILE it sits in (not a row's edge,
     *  where the whole tile is partly scrolled out) leaves part of it out. */
    private fun SemanticsNode.notWhole(tile: Rect?): String? {
        if (!layoutInfo.isPlaced) return "not placed"
        if (has(QaClip.Slides)) return "slides / fades"
        val r = layoutResult()
        if (r != null && (r.hasVisualOverflow || r.didOverflowWidth || r.didOverflowHeight)) return "overflows its box"
        if (tile != null) {
            val full = boundsInRoot; val inTile = full.intersect(tile)
            if (inTile.width < full.width - 1f || inTile.height < full.height - 1f) return "outside its tile"
        }
        return null
    }
    private fun SemanticsNode.whole() = notWhole(null) == null && visible().let { v -> v.width >= boundsInRoot.width - 1f && v.height >= boundsInRoot.height - 1f }
    private fun gap(a: Rect, b: Rect): Float {
        val dx = maxOf(0f, maxOf(a.left, b.left) - minOf(a.right, b.right)); val dy = maxOf(0f, maxOf(a.top, b.top) - minOf(a.bottom, b.bottom))
        return kotlin.math.sqrt(dx * dx + dy * dy)
    }

    @Test fun aFadedPlateOnlyBesideItsWholeTitle() {
        // (809-HW, RP Classic Bar x1.3 on 808: 'WWE SmackDown' - a short first word, a long second one - cut to "WWE Sm"; with the 806 / 808
        // fixture's other one-long-word names)
        val names = listOf("Donkey Konga 2", "Mario Kart 64", "Pokemon Emerald", "Mario Kart DS", "Super Metroid", "Tetris", "Golden Sun",
            "Super Mario Bros.", "Shadow Of The Colossus", "The Legend Of Zelda Ocarina Of Time", "Castlevania: Symphony of the Night", "Chrono Trigger", "Metroid Fusion",
            "WWE SmackDown", "Kirby Superstar", "Ico", "Spyro: Enter the Dragonfly")
        val plats = listOf("GC", "N64", "GBA", "NDS", "SNES", "GB", "GBA", "NES", "PS2", "N64", "PS1", "SNES", "GBA", "PS1", "SNES", "PS2", "PS2")
        val games = names.mapIndexed { i, n -> Game(n, plats[i], 1, SourceType.ROM, romPath = "/r/$i.rom") }
        val sel = names.indexOf("Shadow Of The Colossus")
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
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(c.w, c.h)) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides dens, androidx.compose.ui.platform.LocalConfiguration provides cfg) {
                    host = androidx.compose.ui.platform.LocalView.current.rootView
                    com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                        androidx.compose.runtime.key(c) {
                            val st = LauncherUiState(games = games, focusedIndex = sel, appearance = AppearanceSettings(homeLayout = c.layout, loopRow = false))
                            StyleHome(c.layout, st, emptyMap(), emptyList(), actions,
                                modifier = Modifier.fillMaxSize().padding(top = if (c.layout.drawsUnderStatusBar()) 0.dp else 46.dp, start = 12.dp, end = 12.dp, bottom = 8.dp),
                                statusInset = if (c.layout.drawsUnderStatusBar()) 46.dp else 0.dp)
                        }
                    }
                }
            } }
        }
        val dir = File("build/plate809").apply { mkdirs() }
        val report = File(dir, "report.tsv"); report.writeText("layout\tscreen\tscale\tplate\tselected\tverdict\n")
        val fails = ArrayList<String>()
        var plates = 0
        val screens = listOf("KONKR" to (640.dp to 427.dp), "RPClassic" to (620.dp to 540.dp))
        // (812, D445 - RP Classic Bar on 810: 'The Legend Of Zelda Ocarina Of Time' 101 of 388 px with the display size at x1.3 and the
        // text at x1.0 (the dump: density 2.0, fontScale 1.0) - a case the two scales above never drew.)
        val scales = listOf("1.0" to (1f to 1f), "1.3" to (1.15f to 1.3f), "1.3d" to (1.3f to 1f))
        for (l in HomeLayout.entries.filter { it.styleHome }) for ((sn, wh) in screens) for ((scale, df) in scales) {
            case = Case(l, wh.first, wh.second, df.first, df.second); frames(45)
            val scene = Rect(0f, 0f, wh.first.value, wh.second.value)
            val all = ArrayList<SemanticsNode>()
            fun collect(n: SemanticsNode) { all += n; n.children.forEach { collect(it) } }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { collect(it) }
            val titles = all.filter { it.config.getOrNull(QaClip.Title) == true || (it.text() != null && it.has(QaClip.Title)) }
            for (n in all) {
                val t = n.text() ?: continue
                if (t.isBlank() || !n.has(QaClip.Plate) || !n.layoutInfo.isPlaced) continue
                val vis = n.visible().intersect(scene)
                if (vis.width <= 2f || vis.height <= 2f) continue // off screen / scrolled away: not on show
                plates++
                val tileNode = n.up().firstOrNull { it.config.getOrNull(BadgeTileTag) != null }
                val why = n.notWhole(tileNode?.boundsInRoot) ?: continue
                val lit = n.up().any { it.config.getOrNull(QaClip.Lit) == true || it.config.getOrNull(QaClip.LitGame) != null }
                val tile = tileNode?.boundsInRoot ?: n.boundsInRoot
                val beside = lit && titles.any { o -> o.text() == t && o.whole() && gap(tile, o.boundsInRoot) <= 24f * df.first }
                val lr = n.layoutResult()
                val dbg = "font ${lr?.layoutInput?.style?.fontSize} lines ${lr?.lineCount} box ${(n.boundsInRoot.width / df.first).toInt()}x${(n.boundsInRoot.height / df.first).toInt()} dp"
                report.appendText("$l\t$sn\t$scale\t$t\t$lit\t${if (beside) "beside-title" else "CUT"} ($why; tile ${(tile.width / df.first).toInt()}x${(tile.height / df.first).toInt()} dp; $dbg)\n")
                if (!beside && System.getenv("PLATE809_SHOTS") != null) host?.let { v ->
                    val bm = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
                    java.io.FileOutputStream(File(dir, "${l}_${sn}_x$scale.png")).use { bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                }
                if (!beside) fails += "$l $sn x$scale: '${t.take(40)}'${if (lit) " (selected)" else ""} $why, no whole title beside it"
            }
        }
        println("PLATE809: $plates plates on show, ${fails.size} cut\n" + fails.joinToString("\n"))
        org.junit.Assert.assertTrue("no plate rendered - the harness is broken", plates > 0)
        org.junit.Assert.assertTrue("No-art names cut (D445 rule):\n" + fails.joinToString("\n"), fails.isEmpty())
    }
}
