package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.ShelfTheme
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Update 928: a layout's options begin with one sentence; More shows the rest, Less folds it again. VOLTCAP_NOTESHOT=1: pictures in app/build/note928. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h900dp-port-mdpi")
class LongNote928RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun shot(name: String) {
        if (System.getenv("VOLTCAP_NOTESHOT") == null) return
        val dir = java.io.File("build/note928").apply { mkdirs() }
        compose.runOnUiThread {
            val v = (compose.onNodeWithText("Your games as arcade machines", substring = true).fetchSemanticsNode().root as androidx.compose.ui.platform.ViewRootForTest).view
            val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
            v.draw(android.graphics.Canvas(b))
            java.io.File(dir, "$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun moreShowsTheRestAndLessFoldsIt() {
        compose.setContent { ShelfLauncherTheme { Column(Modifier.fillMaxWidth().background(ShelfTheme.background).padding(16.dp)) { ArcadeSettings() } } }
        val rest = compose.onNodeWithText("swipe to move along", substring = true)
        rest.assertDoesNotExist(); shot("short")
        compose.onNodeWithText("More").performClick()
        compose.waitForIdle(); rest.assertIsDisplayed(); shot("open")
        compose.onNodeWithText("Less").performClick()
        compose.waitForIdle(); rest.assertDoesNotExist()
    }
}
