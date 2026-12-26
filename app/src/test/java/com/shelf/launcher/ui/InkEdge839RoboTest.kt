package com.shelf.launcher.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.NameBackdrop
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 839 (D702, owner: "the letters are almost always white and the background white or light colored"). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InkEdge839RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun lightLettersNeedItDarkOnesAndStyledOnesDont() {
        assertTrue(needsInkEdge(Color.White, TextStyle.Default)); assertTrue(needsInkEdge(Color.White.copy(alpha = 0.72f), TextStyle.Default))
        // (841, D706: the accent's orange read 1.2 : 1 on a light picture)
        assertTrue("the orange accent", needsInkEdge(Color(0xFFE8A54B), TextStyle.Default))
        assertFalse("dark ink on paper", needsInkEdge(Color(0xFF202020), TextStyle.Default))
        assertFalse("its own glow stays", needsInkEdge(Color.White, TextStyle(shadow = Shadow(Color.Red, blurRadius = 4f))))
        assertFalse("hollow letters", needsInkEdge(Color.White, TextStyle(drawStyle = Stroke(2f))))
        assertFalse(needsInkEdge(Color.Unspecified, TextStyle.Default))
    }

    private fun shadowOf(text: String): Shadow? {
        val out = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
        return out.first().layoutInput.style.shadow
    }

    @Test fun everyKindOfNameOverAHomeHasIt() {
        Features.warmUiStores(); Features.nameBlur.value = 100
        val none = arrayOfNulls<TextStyle>(1)
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            none[0] = nameTextStyle(NameBackdrop.NONE)
            FullText("window", Color.White, 16.sp)
            CompositionLocalProvider(LocalInkEdge provides true) {
                FullText("full", Color.White, 16.sp); StableFullText("stable", Color.White, 16.sp); WinFullText("win", Color.White, 16.sp)
                FitText("fit", Color.White, 16.sp, 10.sp, 1); FullText("dark", Color.Black, 16.sp)
            }
        } }
        for (t in listOf("full", "stable", "win", "fit")) assertNotNull(t, shadowOf(t))
        assertNull("dark letters", shadowOf("dark")); assertNull("a window's text isn't over a picture", shadowOf("window"))
        assertNotNull("the name with no style", none[0]!!.shadow)
        assertEquals(Color.Black.copy(alpha = 0.9f), shadowOf("full")!!.color)
    }
}
