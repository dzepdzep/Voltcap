package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.ScenePart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Update 821: what the 4:3 sweep of the homes found (D522 - D527). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class Fixes821RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    /** D523: Case stacks' panel - a short name in a full-width slot stood at its start instead of over the clock. */
    @Test fun aCentredNameStandsInTheMiddleOfItsSlot() {
        compose.setContent {
            Box(Modifier.width(400.dp)) {
                StableFullText("Chrono Trigger", Color.White, 14.sp, Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
        val b = compose.onNodeWithText("Chrono Trigger").getUnclippedBoundsInRoot()
        val middle = (b.left + b.right).value / 2f
        assertTrue("the name's middle at $middle dp of a 400 dp slot", kotlin.math.abs(middle - 200f) <= 1.5f)
    }

    @Test fun aNameStandsWhereItIsAligned() {
        assertEquals(androidx.compose.ui.Alignment.TopStart, fullTextPlace(null))
        assertEquals(androidx.compose.ui.Alignment.TopStart, fullTextPlace(TextAlign.Start))
        assertEquals(androidx.compose.ui.Alignment.TopCenter, fullTextPlace(TextAlign.Center))
        assertEquals(androidx.compose.ui.Alignment.TopEnd, fullTextPlace(TextAlign.End))
    }

    /** D522: Timeline - the heading at the very top was half faded with nothing above it. */
    @Test fun theTimelineFadesOnlyWhatRunsUnderTheHeader() {
        assertEquals("on a period's start nothing is above it", 0f, historyFade(0, 300, 28f))
        assertEquals(12f, historyFade(12, 300, 28f))
        assertEquals("deep inside a period", 28f, historyFade(150, 300, 28f))
        assertEquals("the next heading arrives whole", 5f, historyFade(295, 300, 28f))
        assertEquals("nothing laid out yet", 0f, historyFade(0, 0, 28f))
    }

    /** D527: the example layout wrote the name twice for a game without a logo. */
    @Test fun aLayoutWithATitleDoesNotRepeatTheName() {
        fun part(type: String, text: String? = null, alpha: Float = 1f) = ScenePart(type = type, x = 0f, y = 0f, w = 1f, h = 1f, alpha = alpha, text = text)
        assertTrue(sceneNamesGame(listOf(part("art"), part("title"))))
        assertTrue(sceneNamesGame(listOf(part("text", "Now: {name}"))))
        assertFalse("only a logo: the name stays in its place", sceneNamesGame(listOf(part("art"), part("clock"))))
        assertFalse(sceneNamesGame(listOf(part("text", "Voltcap"))))
        assertFalse("a hidden title", sceneNamesGame(listOf(part("title", alpha = 0f))))
    }
}
