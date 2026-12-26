package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 837, D635 - "Add to the home screen" at 640 x 480 dp with large text never came to rest: a label in a flowing row was laid out narrow and
 * wide in turns, slid in the one, tried again in the other, and asked for one more pass each time. The app stood still.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-hdpi")
internal class TextLoop837RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun labelsInAFullWindowComeToRest() {
        org.robolectric.RuntimeEnvironment.setFontScale(1.3f)
        var passes = 0
        val labels = overlayChoices(HomeLayout.CUSTOM).map { it.second }
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            // (The sheet as it was: a window without scrolling, lower than its labels - the last ones get what is left.)
            androidx.compose.ui.window.Dialog(onDismissRequest = {}) { ShelfCard {
                SectionLabel("Add to the home screen")
                MutedNote("Pick what to show; it appears on this layout and can be moved and resized. Its red cross takes it off again.")
                Spacer(Modifier.height(8.dp))
                ChipFlow { labels.forEach { l -> Box { Chip("+ $l", accent = false, modifier = Modifier.layout { m, c ->
                    passes++
                    check(passes < 5000) { "still laying out '$l' after $passes passes" }
                    val p = m.measure(c); layout(p.width, p.height) { p.place(0, 0) }
                }) {} } } }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth()) { Chip("Done", modifier = Modifier.align(Alignment.CenterEnd)) {} }
            } }
        } }
        compose.waitForIdle()
        assertTrue("$passes layout passes for ${labels.size} labels", passes < labels.size * 60)
    }
}
