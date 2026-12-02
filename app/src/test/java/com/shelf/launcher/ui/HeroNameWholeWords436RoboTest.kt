package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 799 (D436 - S1 / S2 re-run 2 on ca32d9a, Hero x1.3: the side list beside the cover wheel still broke names inside a word -
 * KONKR 'Pokemo / n Silver', RP Classic 'EarthBound', 'Metroid Fusion'). The 798 fix let the whole-words size step down, but an
 * unfocused name is 10 sp and fitMin(10 sp) is 10 sp - no room - so the line breaker split the word. Hero's ScrollingName, unfocused
 * (10 sp, Medium) and focused (13 sp, Bold), x1.0 and x1.3, every column width from 36 dp (the narrowest Hero draws a name in) to
 * 140 dp: no name broken inside a word unless it is marked as sliding (QaClip.Slides - the still line faded at its end, or the
 * focused name's slide). Fails on ca32d9a, and on the 800 commit in a 36-40 dp column ('Earth / Bound'). (An unfocused name too
 * long for its lines still ends in "…" - the update-274 exemption, qa-ok: TRUNCATE - not this defect.)
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class HeroNameWholeWords436RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val names = listOf("Pokemon Silver", "EarthBound", "Metroid Fusion", "Sonic The Hedgehog", "Super Mario 3D Land",
        "Supercalifragilisticexpialidocious", "Shadow Of The Colossus", "Ico")

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun heroSideNamesKeepWordsWhole() {
        var width by mutableIntStateOf(36)
        var big by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big == 1) Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                Column {
                    for (n in names) for (focused in listOf(false, true)) ScrollingName(
                        n, scrolling = focused, lines = heroWheelNameLines(60f, (if (focused) 13f else 10f) * 1.2f), wholeWords = true,
                        color = Color.White, fontSize = (if (focused) 13 else 10).sp,
                        fontWeight = if (focused) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.End,
                        modifier = Modifier.width(width.dp))
                }
            }
        }
        val found = mutableListOf<String>()
        for (b in 0..1) for (w in (36..140 step 4)) {
            big = b; width = w; frames(6)
            val nodes = compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
                .fetchSemanticsNodes()
            for (n in nodes) {
                if (n.config.getOrNull(QaClip.Slides) == true) continue
                val rs = mutableListOf<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(rs)
                val r = rs.firstOrNull() ?: continue
                val t = r.layoutInput.text.text
                if (brokenWord(r)) found += "x${if (b == 1) "1.3" else "1.0"} w=$w '$t' broken inside a word"
            }
        }
        found.distinct().forEach { println("HERO436 $it") }
        assertTrue("Hero side names:\n" + found.distinct().joinToString("\n"), found.isEmpty())
    }
}
