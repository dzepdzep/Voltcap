package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.contrastRatio
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 770a (P12 contrast): the Live tiles home's shortcut tiles write white icons and labels on the Live colour (theme accent, the
 * game's hue or green) or the dark slate. Before 770a the first tile was the raw theme accent: Voltcap orange ~2.5:1, a yellow
 * theme ~1.3:1. Now every tile colour reaches 4.5:1 with white, keeps its hue, and a colour that already reads is unchanged.
 */
class LiveTileContrast770aTest {
    private fun hue(c: Color): Float {
        val hsv = FloatArray(3)
        val argb = c.toArgb()
        // Plain RGB -> hue (no android.graphics on the JVM).
        val r = (argb shr 16 and 0xFF) / 255f; val g = (argb shr 8 and 0xFF) / 255f; val b = (argb and 0xFF) / 255f
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b); val d = mx - mn
        hsv[0] = when {
            d == 0f -> 0f
            mx == r -> 60f * (((g - b) / d) % 6f)
            mx == g -> 60f * ((b - r) / d + 2f)
            else -> 60f * ((r - g) / d + 4f)
        }.let { if (it < 0f) it + 360f else it }
        return hsv[0]
    }

    private fun hueDiff(a: Float, b: Float): Float { val d = kotlin.math.abs(a - b) % 360f; return minOf(d, 360f - d) }

    @Test fun everyThemeAccentTileReadsWithWhite() {
        val bad = AppTheme.entries.mapNotNull { t ->
            val tile = liveTileBg(t.colors.accent)
            val cr = contrastRatio(Color.White, tile)
            if (cr < 4.5f) "${t.name} ${"%.2f".format(cr)}" else null
        }
        assertTrue("tiles under 4.5:1 with white: $bad", bad.isEmpty())
    }

    @Test fun gameHuesAndGreenRead() {
        for (h in 0 until 360 step 5) {
            val rgb = java.awt.Color.HSBtoRGB(h / 360f, 0.7f, 0.62f)
            val c = Color(rgb)
            val cr = contrastRatio(Color.White, liveTileBg(c))
            assertTrue("hue $h: ${"%.2f".format(cr)}", cr >= 4.5f)
        }
        val green = Color(0xFF107C10)
        assertEquals("the green already reads: unchanged", green, liveTileBg(green))
        val slate = Color(0xFF2E2E2E)
        assertEquals("the dark slate unchanged", slate, liveTileBg(slate))
    }

    @Test fun paleAccentDeepensKeepingHue() {
        val yellow = Color(0xFFFFD54F)
        assertTrue("yellow fails before", contrastRatio(Color.White, yellow) < 2f)
        val tile = liveTileBg(yellow)
        assertTrue("deepened tile reads", contrastRatio(Color.White, tile) >= 4.5f)
        assertTrue("hue kept", hueDiff(hue(yellow), hue(tile)) < 4f)
        assertTrue("not pushed to black: just far enough", contrastRatio(Color.White, tile) < 5.5f)
        val translucent = yellow.copy(alpha = 0.8f)
        assertEquals("alpha kept", 0.8f, liveTileBg(translucent).alpha, 0.01f)
    }

    @Test fun sourceUsesGuardOnEveryShortcutTile() {
        val src = File("src/main/java/com/shelf/launcher/ui/StyleLiveTiles.kt").let { if (it.exists()) it else File("app/" + it.path) }.readText()
        assertTrue("shortcut tile background goes through liveTileBg", src.contains(".background(liveTileBg(if (i == 0) tint else themeDark("))
        assertTrue("no raw tint tile left", !src.contains(".background(if (i == 0) tint else"))
    }
}
