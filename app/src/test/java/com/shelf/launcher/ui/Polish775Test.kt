package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 775a (D405 still captions) / 775b (D404 screenshot strip): the pure rules. */
class Polish775Test {
    @Test fun stillCondensesALittleOrFades() {
        assertEquals(1f, stillCondense(100, 90)!!, 0f)                 // the word fits
        assertEquals(0.8f, stillCondense(80, 100)!!, 0.001f)           // 80 %: condensed, still readable
        assertNull(stillCondense(70, 100))                             // under 78 %: one still line, faded
        assertEquals(1f, stillCondense(0, 100)!!, 0f)                  // not laid out yet
    }
    @Test fun stripFitsOnlyUnderTheText() {
        assertTrue(pqStripFits(room = 200, text = 120, strip = 52, gap = 10))
        assertFalse(pqStripFits(room = 180, text = 120, strip = 52, gap = 10))
        assertFalse(pqStripFits(room = 400, text = 0, strip = 0, gap = 10))
    }
    @Test fun stripCountsWholeFrames() {
        // 52 dp 16:9 frames are ~88 dp wide: 300 dp holds 3, never more than the loaded shots or 4 (779: each at its own aspect)
        val wide = 16f / 9f
        assertEquals(3, pqStripFitCount(300f, 52f, 6f, List(5) { wide }))
        assertEquals(2, pqStripFitCount(300f, 52f, 6f, List(2) { wide }))
        assertEquals(4, pqStripFitCount(900f, 52f, 6f, List(9) { wide }))
        assertEquals(0, pqStripFitCount(80f, 52f, 6f, List(3) { wide }))
    }
}

/**
 * 775a (owner 29 Nov, D405: "Do not constantly animate titles"): a still FullText whose word can't fit never moves - drawn the same
 * 3 s later (the old caption slid: a marquee). A word a little too wide is condensed, whole, not faded.
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class StillCaption775aRoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun pixels(): IntArray {
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(b))
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }
    private fun show(text: String, width: Int) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.background(Color.Black).width(width.dp)) {
                FullText(text, Color.White, 10.sp, maxLines = 3, reserve = false, wholeWords = true, still = true)
            }
        }
        frames(30)
    }
    private fun slides() = compose.onAllNodes(SemanticsMatcher.keyIsDefined(QaClip.Slides), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    @Test fun aHopelessWordStaysStill() {
        show("Supercalifragilisticexpialidocious", 40)
        assertTrue("faded still line expected", slides())
        val a = pixels(); frames(200); val b = pixels()
        assertTrue("the caption moved (a marquee)", a.contentEquals(b))
    }

    @Test fun aSlightlyLongWordIsCondensedWhole() {
        // (at 10 sp "Castlevania" is ~52 px; 46 px is ~88 % of it - condensed, all of it drawn, no fade)
        show("Castlevania", 46)
        assertFalse("condensed, not faded", slides())
        val r = mutableListOf<TextLayoutResult>()
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes().first().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(r)
        assertEquals(1, r.first().lineCount)
        assertFalse(brokenWord(r.first()))
        assertFalse(r.first().hasVisualOverflow)
    }
}

/**
 * 775b (owner 29 Nov, D404): the Pocket Quest home where the screenshots column can't stand beside the buttons (KONKR x1.0 / x1.3,
 * RP Classic): its screenshots are a strip above the buttons (774b hid them), and "Play Game" stays whole, one line, not sliding.
 * VOLTCAP_SHEET775=1 also writes app/build/sheet775/pq_<screen>_<x10|x13>.png (CLOUD RENDER).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal open class PqShotStrip775bRoboTest(private val big: Boolean) {
    protected open val screen = "konkr"
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { com.shelf.launcher.data.Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    /** Four small solid-colour "screenshots" on disk (Coil loads files in a test). */
    private fun shotFiles(): List<String> {
        val dir = java.io.File(System.getProperty("java.io.tmpdir"), "shots775").apply { mkdirs() }
        return listOf(0xFF2E7D32, 0xFF1565C0, 0xFFC62828, 0xFFF9A825).mapIndexed { i, c ->
            val f = java.io.File(dir, "s$i.png")
            if (!f.exists()) {
                val b = android.graphics.Bitmap.createBitmap(320, 180, android.graphics.Bitmap.Config.ARGB_8888)
                android.graphics.Canvas(b).apply { drawColor(c.toInt()); drawCircle(220f, 70f, 40f, android.graphics.Paint().apply { color = -1 }) }
                java.io.FileOutputStream(f).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            f.absolutePath
        }
    }

    @Test fun screenshotsMoveAboveTheButtons() {
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try {
            val games = listOf("Advance Wars", "Golden Sun", "Super Metroid", "Spyro the Dragon")
                .mapIndexed { i, n -> Game(n, listOf("GBA", "GBA", "SNES", "PS1")[i], 1, SourceType.ROM, romPath = "/r/$i.gba") }
            val st = LauncherUiState(games = games, focusedIndex = 0,
                appearance = AppearanceSettings(homeLayout = HomeLayout.POCKET, loopRow = true),
                screenshots = mapOf(games[0].stableKey to shotFiles()))
            val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
            compose.mainClock.autoAdvance = false
            compose.setContent {
                host = androidx.compose.ui.platform.LocalView.current.rootView
                val d = androidx.compose.ui.platform.LocalDensity.current
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
                    (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                    com.shelf.launcher.ui.theme.ShelfLauncherTheme { StyleHome(HomeLayout.POCKET, st, emptyMap(), emptyList(), actions) }
                }
            }
            frames(150)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(500)); frames(30)
            if (System.getenv("VOLTCAP_SHEET775") != null) runCatching {
                val v = host!!
                val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
                v.draw(android.graphics.Canvas(b))
                val dir = java.io.File("build/sheet775").apply { mkdirs() }
                java.io.FileOutputStream(java.io.File(dir, "pq_${screen}_${if (big) "x13" else "x10"}.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            val strip = compose.onAllNodes(androidx.compose.ui.test.hasTestTag("pqShotStrip"), useUnmergedTree = true).fetchSemanticsNodes()
            assertTrue("$screen x${if (big) 1.3 else 1.0}: no screenshot strip", strip.isNotEmpty())
            val play = compose.onNodeWithText("Play Game", useUnmergedTree = true).fetchSemanticsNode()
            assertNull("Play Game slides", play.config.getOrNull(QaClip.Slides))
            val r = mutableListOf<TextLayoutResult>()
            play.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
            assertNotNull(r.firstOrNull())
            assertEquals(1, r.first().lineCount); assertFalse("Play Game cut", r.first().hasVisualOverflow)
            // the strip stands above the buttons, never over them
            assertTrue("strip over the Play key", strip.first().boundsInRoot.bottom <= play.boundsInRoot.top)
        } finally { TestHooks.scale.value = null }
    }
}

@Config(qualifiers = "w620dp-h540dp-land-xhdpi")
internal class PqShotStrip775bRpcRoboTest(big: Boolean) : PqShotStrip775bRoboTest(big) {
    override val screen = "rpc"
    companion object { @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}") fun cases() = PqShotStrip775bRoboTest.cases() }
}
