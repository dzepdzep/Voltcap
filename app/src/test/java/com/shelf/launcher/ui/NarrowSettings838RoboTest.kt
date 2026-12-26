package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 838 (D676): Settings at 130 % text on a 640 dp screen - names whole, buttons never slivers, descriptions with room. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-hdpi", fontScale = 1.3f)
class NarrowSettings838RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: org.junit.rules.RuleChain = org.junit.rules.RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun layoutOf(text: String): TextLayoutResult {
        val out = ArrayList<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)!!.action!!(out)
        return out.single()
    }

    @Test fun narrowIsAboutLettersNotOnlyWidth() {
        assertTrue("640 dp at 130 %", isNarrowForText(960, 1.5f, 1.3f))
        assertFalse("640 dp at 100 %", isNarrowForText(960, 1.5f, 1f))
        assertFalse("853 dp at 130 %", isNarrowForText(1280, 1.5f, 1.3f))
        assertTrue("a phone held upright", isNarrowForText(1080, 2.625f, 1f))
        assertFalse("nothing known yet", isNarrowForText(0, 1.5f, 1.3f))
    }

    @Test fun everyColourNameIsWhole() {
        val names = Features.Palette.values().filter { it != Features.Palette.CUSTOM }.map { it.label }.distinct()
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            Column(Modifier.wrapContentHeight(unbounded = true)) { names.forEach { SwatchDot(0xFF446688.toInt(), it, false) {} } }
        } }
        names.forEach { n ->
            val r = layoutOf(n)
            assertFalse("$n: more lines than fit", r.multiParagraph.didExceedMaxLines)
            assertTrue("$n: ${r.multiParagraph.width} x ${r.multiParagraph.height} in ${r.size}", r.multiParagraph.height <= r.size.height + 1f && (0 until r.lineCount).all { r.getLineRight(it) - r.getLineLeft(it) <= r.size.width + 1f })
            for (l in 0 until r.lineCount - 1) {
                val end = r.getLineEnd(l)
                assertTrue("$n breaks inside a word", n[end - 1].isWhitespace() || n.getOrNull(end)?.isWhitespace() == true || n[end - 1] in "-·/")
            }
        }
    }

    @Test fun aNameAndItsButtonsDontShareALineThatIsTooShort() {
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            Column(Modifier.width(290.dp)) {
                LabelWithActions(label = { Text("Achievements (Cross menu only)") }) { listOf("Up", "Down", "Hidden").forEach { Chip(it) {} } }
                LabelWithActions(label = { Text("http://127.0.0.1:43821/callback") }) { Chip("Copy", accent = false) {} }
            }
        } }
        val name = compose.onNodeWithText("Achievements (Cross menu only)").getUnclippedBoundsInRoot()
        listOf("Up", "Down", "Hidden").forEach { b ->
            val r = compose.onNodeWithText(b).getUnclippedBoundsInRoot()
            assertTrue("$b under the name", r.top >= name.bottom)
        }
        val copy = compose.onNodeWithText("Copy").getUnclippedBoundsInRoot()
        assertTrue("Copy is a whole button (${copy.right - copy.left})", copy.right - copy.left > 50.dp)
    }

    @Test fun aSwitchsDescriptionUsesTheRoomUnderTheSwitch() {
        val note = "Only games with an animated picture play in the slideshow, every other one waits its turn until you pick it."
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            Column(Modifier.width(290.dp)) { SwitchRow(Icons.Filled.Star, "Animated", note, true, {}) }
        } }
        val row = compose.onNodeWithText(note).getUnclippedBoundsInRoot()
        val text = compose.onNodeWithText(note, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("the note ends where the row's padding starts", (row.right - 16.dp).value, text.right.value, 12f)
    }
}
