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
import androidx.compose.ui.layout.findRootCoordinates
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
 * 893: no text of a style home lies on another one: the Nova (640 x 480 dp), the KONKR, the Thor and the Flip 2 with large text, long names. Read
 * from the letters' own places; what is slid out of sight or see-through isn't counted. Pictures of what it finds: build/homeover893. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class HomeOverlap893RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }

    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private data class Case(val layout: HomeLayout, val w: Dp, val h: Dp, val density: Float, val font: Float)

    @Test fun noHomeTextLiesOnAnother() {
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
        val dir = File("build/homeover893").apply { mkdirs() }
        
        val cuts = ArrayList<String>()
        var shotNeeded: String? = null
        val cutRects = ArrayList<Rect>()
        val only = System.getenv("VOLTCAP_HOMECUT")?.split(",")
        val screens = listOf("KONKR" to (640.dp to 427.dp), "Nova" to (640.dp to 480.dp), "Thor" to (960.dp to 540.dp), "ThorBig" to (790.dp to 444.dp), "Flip2" to (853.dp to 480.dp)).filter { only == null || it.first in only }
        for (l in HomeLayout.entries.filter { it.styleHome && it != HomeLayout.CARDS /* a fan of cards, each one's words behind the next */ }) for ((sn, wh) in screens) for ((scale, df) in listOf(when (sn) { "Flip2", "ThorBig" -> "1.6" to (1.5f to 1.6f); "Thor" -> "1.0" to (1f to 1f); else -> "1.3" to (1.15f to 1.3f) })) {
            case = Case(l, wh.first, wh.second, df.first, df.second); frames(45)
            val sceneR = wh.first.value * 1f; val sceneB = wh.second.value * 1f // (mdpi: dp = px)
            val shown = ArrayList<Pair<String, Rect>>()
            fun walk(n: SemanticsNode) {
                val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
                if (t != null && t.isNotBlank() && n.layoutInfo.isPlaced) {
                    val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                    runCatching { n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(out) }
                    val r = out.firstOrNull()
                    val c = n.layoutInfo.coordinates
                    if (r != null && r.lineCount > 0 && c.isAttached) {
                        val l = (0 until r.lineCount).minOf { r.getLineLeft(it) }; val e = (0 until r.lineCount).maxOf { r.getLineRight(it) }
                        val o = c.findRootCoordinates()
                        val p = listOf(androidx.compose.ui.geometry.Offset(l, r.getLineTop(0)), androidx.compose.ui.geometry.Offset(e, r.getLineBottom(r.lineCount - 1))).map { o.localPositionOf(c, it) }
                        var vis = Rect(minOf(p[0].x, p[1].x), minOf(p[0].y, p[1].y), maxOf(p[0].x, p[1].x), maxOf(p[0].y, p[1].y)).intersect(Rect(0f, 0f, sceneR, sceneB))
                        var q = n.layoutInfo.parentInfo
                        while (q != null) { if (q.isPlaced) vis = vis.intersect(q.coordinates.boundsInRoot()); q = q.parentInfo }
                        if (vis.width > 2f && vis.height > 2f) shown += t to vis
                    }
                }
                n.children.forEach { walk(it) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
            for (i in shown.indices) for (j in i + 1 until shown.size) {
                val x = shown[i].second.intersect(shown[j].second)
                // (two games' names: covers behind one another - Console stacks, Crate, the fans)
                if (shown[i].first != shown[j].first && !(shown[i].first in names && shown[j].first in names) &&
                    // (the category's name as large as a ghost behind the art, by design; the blades' rims; a name that slides, its box taller than its line)
                    !(l == HomeLayout.NIGHT && "ALL" in listOf(shown[i].first, shown[j].first)) && l != HomeLayout.BLADES && !(l == HomeLayout.FILESELECT && x.height < 14f) && x.width > 6f && x.height > 7f) {
                    shotNeeded = "${l}_${sn}_x$scale"; cutRects += shown[i].second; cutRects += shown[j].second
                    cuts += "$l $sn x$scale: '${shown[i].first.take(30)}' on '${shown[j].first.take(30)}' ${x.width.toInt()} x ${x.height.toInt()}"
                }
            }
            if (System.getenv("VOLTCAP_HOMEOVERSHOT")?.split(",")?.contains(l.name) == true) shotNeeded = "${l}_${sn}_x$scale"
            shotNeeded?.let { name ->
                val v = host!!
                val bm = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
                val cv = android.graphics.Canvas(bm); val paint = android.graphics.Paint().apply { color = android.graphics.Color.RED; style = android.graphics.Paint.Style.STROKE; strokeWidth = 2f }
                cutRects.forEach { r -> cv.drawRect(r.left, r.top, r.right, r.bottom, paint) }
                java.io.FileOutputStream(File(dir, "$name.png")).use { bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            shotNeeded = null; cutRects.clear()
        }
        println("HOMEOVER893: ${cuts.size} texts on each other\n" + cuts.joinToString("\n"))
        org.junit.Assert.assertTrue("Home texts on each other:\n" + cuts.joinToString("\n"), cuts.isEmpty())
    }
}
