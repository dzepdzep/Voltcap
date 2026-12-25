package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.lerp
import org.junit.Assert.assertEquals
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
 * 833 (D597, found on the Flip 2): touching any text field closed the app. Material slides a field's label from bodyLarge to bodySmall and can't
 * mix a line height in em with one in sp; the theme had given bodyLarge alone an em one (819). Every style of the theme can be mixed with every other.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class TextField833RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    @Test fun aFieldOpensTakesWordsAndCloses() {
        run {
            var text by mutableStateOf("")
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Column {
                ShelfTextField(text, { text = it }, "Username")
                ShelfTextField("secret", {}, "Password", password = true)
                TextField("", {}, label = { Text("Plain") }); OutlinedTextField("", {}, label = { Text("Outlined") })
            } } }
            frames(10)
            compose.onNode(hasText("Press A to type"), useUnmergedTree = false).performSemanticsAction(SemanticsActions.OnClick); frames(40)
            compose.onNode(hasSetTextAction() and hasText("Username")).performSemanticsAction(SemanticsActions.SetText) { it(AnnotatedString("someone")) }; frames(40)
            assertEquals("someone", text)
            for (n in listOf("Plain", "Outlined")) { compose.onNode(hasSetTextAction() and hasText(n)).requestFocus(); frames(30) }
        }
    }

    @Test fun everyStyleMixes() {
        var styles = emptyList<androidx.compose.ui.text.TextStyle>()
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { MaterialTheme.typography.run {
            styles = listOf(displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium, headlineSmall, titleLarge, titleMedium, titleSmall, bodyLarge, bodyMedium, bodySmall, labelLarge, labelMedium, labelSmall) } } }
        compose.waitForIdle()
        assertEquals(15, styles.size)
        for (a in styles) for (b in styles) lerp(a, b, 0.4f)
    }
}
