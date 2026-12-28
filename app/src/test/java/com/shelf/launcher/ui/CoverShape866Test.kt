package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.shelf.launcher.ui.theme.contrastRatio
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 866 (owner, 28 Dec): no blurred copy behind a cover - the tile takes the cover's shape; where it can't, one calm dark colour. */
class CoverShape866Test {
    private val square = intArrayOf(100, 139) // a 0.72 card

    @Test fun aCoverOfTheCardsShapeFillsItAsBefore() {
        assertArrayEquals(square, CoverShape.size(100, 139, 0.715f, ArtFallback.WHOLE_CUT))
        assertArrayEquals("not measured yet", square, CoverShape.size(100, 139, null, ArtFallback.WHOLE_CUT))
        assertArrayEquals("opened into its wide picture", square, CoverShape.size(100, 139, 1f, ArtFallback.WHOLE_CUT, 0f))
    }

    @Test fun anotherShapeIsTheTilesShape() {
        val sq = CoverShape.size(100, 139, 1f, ArtFallback.WHOLE_CUT)
        assertEquals("as wide as the card", 100, sq[0]); assertTrue("about square: ${sq[1]}", sq[1] in 100..106)
        val snes = CoverShape.size(100, 139, 1.37f, ArtFallback.WHOLE_CUT)
        assertEquals(100, snes[0]); assertTrue("${snes[1]}", snes[1] in 73..77)
        val tall = CoverShape.size(200, 200, 0.7f, ArtFallback.WHOLE_CUT)
        assertEquals("as high as a square tile", 200, tall[1]); assertEquals(140, tall[0])
        val half = CoverShape.size(100, 139, 1f, ArtFallback.WHOLE_CUT, 0.5f)
        assertTrue("on its way between the two: ${half[1]}", half[1] in 117..124)
        // the picture then fills its own tile with at most a sliver of its edge lost
        for (a in listOf(0.4f, 0.7f, 1f, 1.37f, 1.8f)) for (room in listOf(0.72f, 1f, 1.5f)) {
            val s = CoverShape.size((1000 * room).toInt(), 1000, a, ArtFallback.WHOLE_CUT)
            assertTrue("$a in $room", SmartFill.fills(a, s[0] / s[1].toFloat(), ArtFallback.WHOLE_CUT + 0.01f))
        }
    }

    @Test fun theGroundIsOneDarkColourOfThePicture() {
        val red = CoverTone.of(IntArray(64) { if (it < 40) 0xFFE02020.toInt() else 0xFFFFFFFF.toInt() })
        assertTrue("red leads: $red", red.red > red.green * 1.4f && red.red > red.blue * 1.4f)
        for (px in listOf(0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFF40C0FF.toInt(), 0xFFFFE000.toInt())) {
            val t = CoverTone.of(IntArray(64) { px })
            assertTrue("white words read on it: $t", contrastRatio(Color.White, t) >= 7f)
            assertTrue("never a black hole: $t", t.luminance() > 0.004f)
        }
        assertEquals("an empty picture", Color(0xFF24262B), CoverTone.of(IntArray(64)))
    }

    @Test fun noTileDrawsABlurredCopyAnyMore() {
        val dir = java.io.File("src/main/java/com/shelf/launcher/ui")
        val users = dir.walk().filter { it.extension == "kt" }.filter { it.readText().contains("rememberSoftArt(") }.map { it.name }.toSet()
        // (HeroCarousel's is the whole screen's own backdrop, not a tile.)
        assertEquals(setOf("SmartArt.kt", "HeroCarousel.kt"), users)
    }

    @Test fun theCrossMenusPaleTopIsDeepEnoughForItsWhiteWords() {
        val (t, b) = crossReadable(Color(0xFFF2F4F8), Color(0xFF3B82B8))
        assertTrue(contrastRatio(Color.White, t) >= 4.5f && contrastRatio(Color.White, b) >= 3f)
        assertEquals("a dark theme stays", Color(0xFF101418) to Color(0xFFE0A040), crossReadable(Color(0xFF101418), Color(0xFFE0A040)))
    }

    @Test fun circuitsSwitchHoldsItsWordBesideTheKnob() {
        val dp = { v: Float -> androidx.compose.ui.unit.Dp(v) }
        assertEquals("the usual text size: as before", 140f, circuitPlayWidth(dp(140f), dp(48f), dp(63f)).value, 0.01f)
        val w = circuitPlayWidth(dp(140f), dp(48f), dp(82f)).value
        val knobLeft = w - 4f - (w - 48f) * 0.12f - 40f
        assertTrue("$knobLeft", knobLeft >= 14f + 82f)
    }
}
