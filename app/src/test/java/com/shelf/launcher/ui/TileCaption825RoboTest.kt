package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import com.shelf.launcher.device.tune.AutoTdpMode
import com.shelf.launcher.device.tune.Tuner
import org.junit.Assert.assertEquals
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
import java.io.File
import java.time.Duration

/**
 * 825 (D514, rule 11): the R1 panel's tile captions on the narrow RP Classic cell (40 dp) - 'Stock · sessi', 'Device · Stoc' and AutoTDP
 * read 'Aut' (docs/qa-evidence/hw-20261203-hw40/h39_inherit_toast.png). Every line is whole, or slides from its start; a long value never
 * takes the short name above it along. VOLTCAP_TILES825=1 also writes app/build/tiles825/caption_x10 / _x13.png (CLOUD RENDER).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h540dp-land-xhdpi")
class TileCaption825RoboTest(private val scale: Float) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "x{0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(1f), arrayOf<Any>(1.3f))
        val LABELS = listOf("Power\nDevice · Stock", "Power\nStock · session", "AutoTDP\nSmooth −14 % now", "AutoTDP\nSmooth −14 % now · session",
            "Underclock\nLight 2.4 GHz · session", "Heat guard\nBalanced 44 °C", "Overlay\nOff", "Fan\nQuiet", "Achievements", "Airplane")
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap { all(it) }

    @Test fun everyLineIsWholeOrSlides() {
        var host: android.view.View? = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                Column(Modifier.background(Color(0xFF241F1C)).padding(8.dp)) {
                    LABELS.chunked(5).forEachIndexed { r, row ->
                        Row { row.forEachIndexed { i, l ->
                            Box(Modifier.width(40.dp).height(40.dp).testTag("t${r * 5 + i}")) {
                                Box(Modifier.fillMaxWidth()) {
                                    TileCaption(l, Color.White, TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)), TextUnit(1.167f, TextUnitType.Em))
                                }
                            }
                        } }
                    }
                }
            }
        }
        repeat(4) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
        if (System.getenv("VOLTCAP_TILES825") != null) host!!.let { v ->
            val bmp = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
            v.draw(android.graphics.Canvas(bmp))
            val f = File("build/tiles825").apply { mkdirs() }
            File(f, "caption_x${(scale * 10).toInt()}.png").outputStream().use {
                android.graphics.Bitmap.createBitmap(bmp, 0, 0, 440, 200).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        val bad = mutableListOf<String>()
        LABELS.forEachIndexed { i, label ->
            val texts = all(compose.onNodeWithTag("t$i", useUnmergedTree = true).fetchSemanticsNode())
                .filter { it.config.getOrNull(SemanticsProperties.Text) != null }
            val shown = texts.map { it.config[SemanticsProperties.Text].joinToString("") { t -> t.text } }
            println("825 x$scale '${label.replace('\n', '|')}' -> $shown slides=${texts.map { it.config.getOrNull(QaClip.Slides) == true }}")
            assertEquals("a node per line of '$label'", label.split('\n').size, texts.size)
            texts.forEachIndexed { k, n ->
                val slides = n.config.getOrNull(QaClip.Slides) == true
                val r = mutableListOf<TextLayoutResult>().also { l -> n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(l) }.first()
                if (!slides && r.hasVisualOverflow) bad += "'${shown[k]}' cut (x$scale)"
                if (k == 1 && slides && "Device" !in label) bad += "'${shown[k]}' slides instead of its short form (x$scale)"
                if (k == 0 && slides) bad += "the name '${shown[0]}' slides (x$scale)"
            }
        }
        assertTrue(bad.joinToString(), bad.isEmpty())
    }

    @Test fun aLongValueHasShortForms() {
        assertEquals(listOf("Smooth −14 % now · session", "Smooth −14% · session", "Smooth −14% · once", "Smooth · once"), tileLineForms("Smooth −14 % now · session"))
        assertEquals(listOf("Stock · session", "Stock · once"), tileLineForms("Stock · session"))
        assertEquals(listOf("Balanced 44 °C", "Balanced 44°", "Balanced"), tileLineForms("Balanced 44 °C"))
        for (own in listOf("Quiet", "Device · Stock", "Focus 2", "PS2 3D", "1 h 20 min", "3/24")) assertEquals(listOf(own), tileLineForms(own))
        assertEquals(7.5f, tileCaptionSize(7f) { it <= 7.6f })
        assertNull(tileCaptionSize(7f) { false })
    }

    /** Android cuts a toast after two lines: every one is two short lines at most, whatever the game is called. */
    @Test fun theToastFitsItsTwoLines() {
        for (scope in Tuner.PerfScope.values()) for (name in listOf("the device-wide profile", "The Legend of Zelda: Ocarina of Time (Master Quest)'s profile")) {
            val t = Tuner.PerfChange(scope, name, Tuner.PerfControl.AUTO_TDP, "AutoTDP Efficient", true, AutoTdpMode.SMOOTH).toast
            assertTrue(t, t.split('\n').let { l -> l.size <= 2 && l.all { it.length <= 40 } })
        }
    }
}
