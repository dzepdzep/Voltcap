package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 847: a bright picture behind the home is darkened as far as white letters need, a dark one never; the console case front keeps the whole name. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BrightArt847RoboTest {
    private fun flat(c: Int, w: Int = 160, h: Int = 90) = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply { eraseColor(c) }

    private fun contrast(grey: Float): Float {
        val l = CollectorBacks.relLuminance(Color.rgb((grey * 255).toInt(), (grey * 255).toInt(), (grey * 255).toInt())).toFloat()
        return 1.05f / (l + 0.05f)
    }

    @Test fun whiteLettersReadOnEveryBrightness() {
        for (i in 0..100) {
            val light = i / 100f
            val after = light * (1f - BrightArt.shadeFor(light))
            assertTrue("brightness $light -> $after: ${contrast(after)}", contrast(after) >= 4.4f)
        }
    }

    @Test fun darkPicturesStayAsTheyAre() {
        for (l in listOf(0f, 0.1f, 0.3f, BrightArt.MOST)) assertEquals(0f, BrightArt.shadeFor(l), 0f)
        assertEquals(0f, BrightArt.shadeFor(BrightArt.brightness(flat(Color.rgb(30, 40, 60)))), 0f)
        assertTrue(BrightArt.shadeFor(BrightArt.brightness(flat(Color.WHITE))) > 0.5f)
    }

    @Test fun aWhiteScreenWithADarkCornerIsStillBright() {
        val b = flat(Color.WHITE); android.graphics.Canvas(b).drawRect(0f, 0f, 60f, 90f, android.graphics.Paint().apply { color = Color.BLACK })
        assertTrue("${BrightArt.brightness(b)}", BrightArt.shadeFor(BrightArt.brightness(b)) > 0.35f)
    }

    @Test fun theShadeNeverJumpsBetweenTwoNearPictures() {
        var last = 0f
        for (i in 0..100) { val s = BrightArt.shadeFor(i / 100f); assertTrue("$i", s >= last && s - last < 0.03f); last = s }
    }

    @Test fun aCaseNameIsWholeWordsInOrder() {
        for (t in listOf("The Legend of Zelda: Ocarina of Time - Master Quest", "Hades", "  Two   spaces ", "Donaudampfschifffahrtsgesellschaft X"))
            assertEquals(t.trim().split(Regex("\\s+")).joinToString(" "), caseLines(t, 120f) { it.length * 10f }.joinToString(" "))
        assertTrue(caseLines("one two three four", 90f) { it.length * 10f }.all { it.length <= 9 })
    }

    @Test fun aCaseFrontIsDrawnInItsShape() {
        for (a in listOf(0.7f, 1f, 1.4f)) {
            val b = consoleCaseFront("Castlevania: Symphony of the Night", 0xFF7A7F88.toInt(), flat(Color.GREEN, 300, 200), a)
            assertEquals(a, b.width.toFloat() / b.height, 0.01f)
            assertEquals("the console stands in the lower part", Color.GREEN, b.getPixel(b.width / 2, (b.height * 0.72f).toInt()))
        }
    }
}
