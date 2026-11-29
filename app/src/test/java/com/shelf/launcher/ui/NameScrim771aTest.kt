package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.shelf.launcher.ui.theme.contrastRatio
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 771a (P12 contrast part 3): white names written over cover art (Live tiles, Console hub, Icon bar, the 462 category tiles)
 * sat on a gradient that started fully transparent at the label's top, so the name's first line was on ~10-30 % black: on a
 * white cover ~1.2-2.5:1. The shade now fades in above the text and holds >= NAME_SCRIM_FLOOR behind it.
 */
class NameScrim771aTest {
    private fun whiteOnArtAt(art: Color, alpha: Float) = contrastRatio(Color.White, Color.Black.copy(alpha = alpha).compositeOver(art))

    @Test fun oldShadeFailedOnPaleArt() {
        // The old single gradient: the text's top line sits ~6 dp padding into a ~46 dp box (two 13 sp lines + padding).
        val oldAlphaAtTextTop = 0.7f * (6f / 46f)
        assertTrue(whiteOnArtAt(Color.White, oldAlphaAtTextTop) < 2f)
    }

    @Test fun textRegionReadsOnAnyArt() {
        val arts = listOf(Color.White, Color(0xFFF5E6A0), Color(0xFFBFE3FF), Color(0xFFCCCCCC), Color(0xFF808080), Color.Black)
        // Box heights / fades / ends as used: Live 12 dp + 46 dp at 0.7, Icon bar 6 dp + 26 dp at 0.6, 462 tiles 8 dp + 36 dp at 0.85.
        for ((fade, text, end) in listOf(Triple(12f, 46f, 0.7f), Triple(6f, 26f, 0.6f), Triple(8f, 36f, 0.85f), Triple(12f, 20f, 0.7f))) {
            val h = fade + text
            var y = fade
            while (y <= h) {
                val a = nameScrimAlphaAt(y, h, fade, end)
                assertTrue("alpha $a at $y/$h", a >= NAME_SCRIM_FLOOR - 0.005f)
                for (art in arts) assertTrue("white on $art at $y: ${whiteOnArtAt(art, a)}", whiteOnArtAt(art, a) >= 4.5f)
                y += 0.5f
            }
        }
    }

    @Test fun keepsTheSoftFadeAndTheBottomDarkness() {
        assertEquals(0f, nameScrimAlphaAt(0f, 58f, 12f, 0.7f), 1e-4f) // still starts clear over the art
        assertTrue(nameScrimAlphaAt(6f, 58f, 12f, 0.7f) in 0.2f..0.4f) // fades in above the text
        assertEquals(0.7f, nameScrimAlphaAt(58f, 58f, 12f, 0.7f), 0.005f) // each layout's own bottom
        assertEquals(0.85f, nameScrimAlphaAt(44f, 44f, 8f, 0.85f), 0.005f)
        // A fade taller than the box (tiny boxes) never inverts: the floor is reached at the bottom at the latest.
        assertTrue(nameScrimAlphaAt(10f, 10f, 20f, 0.7f) >= NAME_SCRIM_FLOOR)
    }

    @Test fun theFourNameLabelsUseTheShade() {
        val dir = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map(::File).first { it.isDirectory }
        for (f in listOf("StyleLiveTiles.kt", "StyleConsoleHomes.kt", "StyleIconBar.kt", "CategoryLooks462.kt")) {
            assertTrue("$f uses nameScrim", File(dir, f).readText().contains(".nameScrim("))
        }
        // Live tiles' name label no longer starts its shade at the text's top.
        val live = File(dir, "StyleLiveTiles.kt").readText()
        assertTrue(!live.contains("verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))))\n                    .padding(horizontal = 8.dp"))
    }
}
