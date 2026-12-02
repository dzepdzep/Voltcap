package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 808 (D449, RP Classic x1.3 popup gate): the Arcade machine's attract screen (no picture) - its name and the console line under
 * it laid out over each other. Swept on the JVM (real text layout, the pixel font) over tube sizes round the RP Classic's and the
 * KONKR's at text x1.0 / x1.3, on the machine you're on (live) and the near one: the two texts' boxes never cross by more than a
 * sliver. Not hardware - the popup gate on the handheld stays the check.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class ArcadeAttract808RoboTest {
    private val rule = createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(rule)

    private fun texts(n: SemanticsNode, out: MutableList<Pair<String, Rect>>) {
        n.config.getOrNull(SemanticsProperties.Text)?.let { t -> out += t.joinToString(" ") { it.text } to n.boundsInRoot }
        n.children.forEach { texts(it, out) }
    }

    @Test
    fun nameAndConsoleNeverDrawnOverEachOther() {
        val g = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso")
        val sizes = listOf(24 to 16, 30 to 20, 36 to 24, 44 to 30, 52 to 36, 60 to 40, 70 to 50, 90 to 64, 110 to 80, 130 to 96, 150 to 110, 170 to 120, 120 to 70, 160 to 90)
        var case by androidx.compose.runtime.mutableStateOf(Triple(sizes[0], 1.3f, true))
        rule.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, case.second)) {
                Box(Modifier.size(case.first.first.dp, case.first.second.dp)) { ArcadeAttract(g, detail = true, live = case.third) }
            }
        }
        val bad = mutableListOf<String>()
        var seen = 0
        for (s in sizes) for (f in listOf(1.0f, 1.3f)) for (live in listOf(true, false)) {
            rule.runOnIdle { case = Triple(s, f, live) }
            shadowOf(Looper.getMainLooper()).idle(); rule.waitForIdle()
            val out = mutableListOf<Pair<String, Rect>>()
            texts(rule.onRoot(useUnmergedTree = true).fetchSemanticsNode(), out)
            seen += out.size
            for (i in out.indices) for (j in i + 1 until out.size) {
                val a = out[i].second; val b = out[j].second
                val ix = (minOf(a.right, b.right) - maxOf(a.left, b.left)).coerceAtLeast(0f)
                val iy = (minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)).coerceAtLeast(0f)
                val small = minOf(a.width * a.height, b.width * b.height)
                if (small > 0f && ix * iy > 0.5f * small) bad += "${s.first}x${s.second} dp x$f live=$live: '${out[i].first}' $a / '${out[j].first}' $b"
            }
        }
        assertTrue("no texts found", seen >= 2 * sizes.size * 4)
        assertTrue("attract texts over each other:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
