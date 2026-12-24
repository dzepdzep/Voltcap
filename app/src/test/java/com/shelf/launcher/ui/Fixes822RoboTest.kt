package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 822 (D541): a picture that doesn't fill its place stays inside it, its soft copy too. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class Fixes822RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun softCopyStaysInItsPlace() {
        val f = File.createTempFile("soft822", ".png").also { it.deleteOnExit() }
        val bmp = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888).apply { eraseColor(0xFFFF2020.toInt()) }
        f.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        var host: android.view.View? = null
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current
            Box(Modifier.size(480.dp, 240.dp).background(Color(0xFF102030))) {
                SmartArt("file://${f.path}", null, Modifier.offset(40.dp, 80.dp).size(400.dp, 80.dp))
            }
        }
        // (the picture loads off the main thread)
        var inside = 0
        for (i in 0 until 60) {
            compose.waitForIdle(); Thread.sleep(50)
            val b = android.graphics.Bitmap.createBitmap(480, 240, android.graphics.Bitmap.Config.ARGB_8888)
            compose.runOnUiThread { host!!.draw(android.graphics.Canvas(b)) }
            fun red(x: Int, y: Int) = b.getPixel(x, y).let { (it shr 16 and 255) > 60 && (it shr 8 and 255) < 60 && (it and 255) < 40 }
            inside = (90 until 150 step 4).count { y -> red(60, y) } // (the soft copy, beside the whole picture)
            if (inside < 8) continue
            var out = 0
            for (y in 0 until b.height) for (x in 0 until b.width) if ((x !in 39..440 || y !in 79..160) && b.getPixel(x, y) != 0xFF102030.toInt()) out++
            assertEquals("pixels drawn outside the picture's place", 0, out)
            return
        }
        assertTrue("the soft copy never showed ($inside)", false)
    }

    @org.junit.Test fun twinIconsAccentReadsOnItsDarkWindow() { // D552
        val dark = listOf(Color(0xFF101318), Color(0xFF1A1E25))
        for (c in listOf(Color(0xFF4A3F78), Color(0xFF1B2A5C), Color(0xFF5A1414), Color(0xFFFFC040))) {
            val a = twinAccent(com.shelf.launcher.data.HomeLayout.TWIN_ICONS, c)
            dark.forEach { org.junit.Assert.assertTrue("$c on $it", com.shelf.launcher.ui.theme.contrastRatio(a, it) >= 4.4f) }
            org.junit.Assert.assertEquals(c, twinAccent(com.shelf.launcher.data.HomeLayout.TWIN_DESK, c))
        }
    }
}
