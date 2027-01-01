package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.contrastRatio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 868: the polish round of 28 Dec (game windows with real pictures, Green Core's colours, Live tiles, Side menu, Cinema). */
@RunWith(RobolectricTestRunner::class)
class Polish868Test {
    private val panel = Color(0xCC08160C); private val word = Color(0xFFB4D6BB)

    @Test fun greenCoreTakesThePickedColour() {
        for (c in listOf(panel, word)) assertEquals("Core green as it always was", c, gcTone(c, Features.GcAccent.GREEN))
        val amber = gcTone(panel, Features.GcAccent.AMBER)
        assertTrue("amber: red over green over blue", amber.red > amber.green && amber.green > amber.blue)
        assertEquals("as see-through as before", panel.alpha, amber.alpha, 0.01f)
        val cyan = gcTone(word, Features.GcAccent.CYAN); assertTrue(cyan.blue > cyan.red)
        val white = gcTone(word, Features.GcAccent.WHITE)
        assertTrue("white: hardly any colour", maxOf(white.red, white.green, white.blue) - minOf(white.red, white.green, white.blue) < 0.03f)
        for (a in Features.GcAccent.values()) assertTrue("$a words read on the panel", contrastRatio(gcTone(word, a), gcTone(panel.copy(alpha = 1f), a)) > 7f)
    }

    @Test fun sceneryFillsAWideBand() {
        val shot = SmartFill.maxCropFor("shot", "cover"); val cover = SmartFill.maxCropFor("cover", "cover")
        assertTrue("a 4:3 screenshot in Case flow's band", SmartFill.fills(4f / 3f, 5.7f, shot))
        assertTrue("a banner in it", SmartFill.fills(3.1f, 5.7f, shot))
        assertFalse("a cover never", SmartFill.fills(0.7f, 5.7f, cover))
        assertFalse("a screenshot in a tall tile stays whole", SmartFill.fills(16f / 9f, 0.66f, shot))
        assertTrue("as before: up to 45 % off its sides", SmartFill.fills(16f / 9f, 1f, shot))
        assertEquals("the band in a tall tile as before", 16f / 9f * 0.55f, SmartFill.tileBand(16f / 9f, 0.66f, shot), 0.001f)
    }

    @Test fun aStoryPreviewEndsWithASentence() {
        val s = "Dr. No wakes up. \"Is it late?\" Nobody knows. The last one is long."
        assertEquals(s to true, wholeSentences(s) { true })
        assertEquals("Dr. No wakes up. \"Is it late?\" Nobody knows." to true, wholeSentences(s) { it.length < 50 })
        assertEquals("nothing fits whole: the story itself, to fade out", s to false, wholeSentences(s) { it.length < 2 })
        assertFalse(wholeSentences(s) { it.length < 50 }.first.contains("…"))
    }

    /** 869: every window frame with a cover beside words takes the cover's shape (a new one: add it here and in the window). */
    @Test fun windowFramesTakeTheCoversShape() {
        assertEquals("a square cover in a 72 x 100 frame", listOf(72, 72), CoverShape.size(72, 100, 1f, ArtFallback.WHOLE_CUT).toList())
        assertEquals("a tall one in a square frame", listOf(70, 100), CoverShape.size(100, 100, 0.7f, ArtFallback.WHOLE_CUT).toList())
        val dir = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map { java.io.File(it) }.first { it.isDirectory }
        for ((f, n) in listOf("WinSceneFamilies.kt" to 2, "WinSceneStudio.kt" to 1, "WinScenes.kt" to 3, "WinScenesConsole.kt" to 3, "WinScenesHomes.kt" to 1,
            "WinScenesHomes2.kt" to 7, "WinSceneChip.kt" to 1, "WinSceneCube.kt" to 1, "WinScenesMore.kt" to 2, "WinScenesStyled.kt" to 1, "WinPagesVolt.kt" to 1))
            assertEquals(f, n, Regex("\\.winCoverShape\\(ctx[,)]").findAll(java.io.File(dir, f).readText()).count())
    }

    @Test fun aShortCinemaRowStandsStill() {
        assertEquals("room for all of it", 16f, cinemaSpare(1000f, 200f, 8f, 3), 0.01f)
        assertEquals("what is left", 5f, cinemaSpare(40f + 616f + 16f + 24f + 10f, 200f, 8f, 3), 0.01f)
        assertTrue("too wide: it glides", cinemaSpare(690f, 200f, 8f, 3) < 0f)
    }
}
