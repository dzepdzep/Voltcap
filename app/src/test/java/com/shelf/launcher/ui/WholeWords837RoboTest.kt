package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 837, D637: a label of several lines steps down to a size that keeps its words whole, where a readable one does; it never slides for it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-xhdpi")
internal class WholeWords837RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun laidOut(tag: String): TextLayoutResult {
        val out = mutableListOf<TextLayoutResult>()
        compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.single()
    }

    @Test fun wordsStayWholeWhereAReadableSizeKeepsThem() {
        compose.setContent { Column {
            FullText("PlayStation Portable", Color.White, 16.sp, Modifier.width(76.dp).testTag("shrinks"), maxLines = 2)
            FullText("Super Nintendo", Color.White, 16.sp, Modifier.width(200.dp).testTag("fits"), maxLines = 2)
            FullText("An Extraordinarilylongword", Color.White, 16.sp, Modifier.width(76.dp).testTag("toolong"), maxLines = 3)
        } }
        compose.waitForIdle()
        val shrunk = laidOut("shrinks")
        assertFalse("a word is split", brokenWord(shrunk))
        assertFalse(shrunk.hasVisualOverflow)
        assertTrue("under the readable size", shrunk.layoutInput.style.fontSize.value >= fitMin(16.sp).value)
        assertEquals("a name with room keeps its size", 16f, laidOut("fits").layoutInput.style.fontSize.value, 0f)
        // One word no readable size holds: as before - its lines, not a slide on one.
        assertTrue(laidOut("toolong").lineCount > 1)
    }
}
