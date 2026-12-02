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
 * 809 (D449, owner 2 Dec: "reproduce the Arcade cabinet text overlap at RP Classic x1.3 and fix it if confirmed"). The Arcade home on
 * the JVM at RP Classic (620 x 540 dp) and KONKR (640 x 427 dp), x1.0 / x1.3, the PS2 category with 'Shadow Of The Colossus' selected
 * (the R0 run's state), no art (the attract screen). Every pair of texts is graded with readcheck.py's overlap rule (more than half of
 * the smaller box covered) twice: on the screen's straight boxes (what the device dump reports) and in the tube's own coordinates, before
 * its turn / skew (what is drawn on the face). The drawn lines must never cross; a straight-box overlap of texts on a turned face must
 * be marked tilted (QaClip.Tilted), so readcheck grades it as a WARN. Writes build/arcade809/report.tsv and the tube's picture.
 * CLOUD RENDER - the popup gate on the RP Classic is the final word.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class ArcadeTube809RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; QaClip.litMarks = true }
    @org.junit.After fun done() { QaClip.litMarks = false }
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private data class Case(val w: Dp, val h: Dp, val density: Float, val font: Float)

    private fun SemanticsNode.up() = generateSequence(this) { it.parent }
    private fun cover(a: Rect, b: Rect): Boolean {
        val i = a.intersect(b); if (i.width <= 0f || i.height <= 0f) return false
        val small = minOf(a.width * a.height, b.width * b.height)
        return small > 0f && i.width * i.height > 0.5f * small && maxOf(a.height, b.height) < 3 * minOf(a.height, b.height)
    }

    @Test fun tubeLinesNeverDrawnOverEachOther() {
        val names = listOf("Shadow Of The Colossus", "Okami", "Kingdom Hearts", "Final Fantasy X", "Gran Turismo 4", "Ico")
        val games = names.mapIndexed { i, n -> Game(n, "PS2", 1, SourceType.ROM, romPath = "/r/$i.iso") }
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
                            val st = LauncherUiState(games = games, focusedIndex = 0, platformFilter = "PS2",
                                appearance = AppearanceSettings(homeLayout = HomeLayout.ARCADE, loopRow = false))
                            StyleHome(HomeLayout.ARCADE, st, emptyMap(), emptyList(), actions, modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, bottom = 8.dp),
                                statusInset = 46.dp)
                        }
                    }
                }
            } }
        }
        val dir = File("build/arcade809").apply { mkdirs() }
        val report = File(dir, "report.tsv"); report.writeText("screen\tscale\ta\tb\tstraight_overlap\tdrawn_overlap\ttilted\n")
        val drawn = ArrayList<String>(); val unmarked = ArrayList<String>()
        var tubeTexts = 0
        for ((sn, wh) in listOf("RPClassic" to (620.dp to 540.dp), "KONKR" to (640.dp to 427.dp)))
            for ((scale, df) in listOf("1.3" to (1.15f to 1.3f), "1.0" to (1f to 1f))) {
                case = Case(wh.first, wh.second, df.first, df.second); frames(90)
                val all = ArrayList<SemanticsNode>()
                fun collect(n: SemanticsNode) { all += n; n.children.forEach { collect(it) } }
                compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { collect(it) }
                val texts = all.filter { n -> n.layoutInfo.isPlaced && n.config.getOrNull(SemanticsProperties.Text)?.joinToString("")?.isNotBlank() == true &&
                    n.config.getOrNull(QaClip.Slides) != true && n.boundsInRoot.width > 2f && n.boundsInRoot.height > 2f }
                fun face(n: SemanticsNode) = n.up().drop(1).firstOrNull { it.config.getOrNull(QaClip.Tilted) == true }
                tubeTexts += texts.count { face(it) != null }
                for (i in texts.indices) for (j in i + 1 until texts.size) {
                    val a = texts[i]; val b = texts[j]
                    val ta = a.config.getOrNull(SemanticsProperties.Text)!!.joinToString(" ") { it.text }
                    val tb = b.config.getOrNull(SemanticsProperties.Text)!!.joinToString(" ") { it.text }
                    if (ta == tb) continue
                    val straight = cover(a.boundsInRoot, b.boundsInRoot)
                    val fa = face(a); val fb = face(b)
                    // on the same turned face: their boxes in the face's own (unturned) coordinates - what is drawn on it
                    val sameFace = fa != null && fa.id == fb?.id
                    // (their lowest common layout parent: the attract screen's column, inside every turn / skew layer of the face)
                    val common = if (sameFace) {
                        val upA = generateSequence(a.layoutInfo) { it.parentInfo }.toList()
                        generateSequence(b.layoutInfo) { it.parentInfo }.firstOrNull { pb -> upA.any { it === pb } }?.coordinates
                    } else null
                    val drawnOverlap = if (common != null) cover(common.localBoundingBoxOf(a.layoutInfo.coordinates, clipBounds = false),
                        common.localBoundingBoxOf(b.layoutInfo.coordinates, clipBounds = false)) else straight
                    if (straight || drawnOverlap) report.appendText("$sn\t$scale\t$ta\t$tb\t$straight\t$drawnOverlap\t${fa != null || fb != null}\n")
                    if (drawnOverlap) {
                        val fc = common ?: (fa ?: a).layoutInfo.coordinates
                        drawn += "$sn x$scale: '$ta' ${fc.localBoundingBoxOf(a.layoutInfo.coordinates, false)} / '$tb' ${fc.localBoundingBoxOf(b.layoutInfo.coordinates, false)} drawn over each other; face ${fa?.boundsInRoot} screen ${a.boundsInRoot}"
                    }
                    else if (straight && fa == null && fb == null) unmarked += "$sn x$scale: '$ta' / '$tb' straight boxes cross, not on a turned face"
                }
                host?.let { v ->
                    val bm = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
                    java.io.FileOutputStream(File(dir, "ARCADE_${sn}_x$scale.png")).use { bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                }
            }
        println("ARCADE809: tube texts $tubeTexts; drawn overlaps ${drawn.size}; straight-box overlaps off a turned face ${unmarked.size}\n" + (drawn + unmarked).joinToString("\n"))
        org.junit.Assert.assertTrue("no tube text found - the harness is broken", tubeTexts > 0)
        org.junit.Assert.assertTrue("Arcade texts drawn over each other (D449):\n" + drawn.joinToString("\n"), drawn.isEmpty())
        org.junit.Assert.assertTrue("Arcade texts over each other off a turned face (D449):\n" + unmarked.joinToString("\n"), unmarked.isEmpty())
    }
}
