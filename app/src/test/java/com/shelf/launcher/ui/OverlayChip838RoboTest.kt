package com.shelf.launcher.ui

import android.os.Looper
import android.view.View
import com.shelf.launcher.data.NowPlaying
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 838 (D677): the music chip over a game shows every lyric whole, keeps its height from line to line, and opened it isn't as wide as the game. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class OverlayChip838RoboTest {
    private val screen = 853 * 3 / 2
    private val song = NowPlaying("A Song With Quite A Long Title Indeed", "The Placeholders", "com.example.music", true)
    private fun chip() = MusicOverlayView(RuntimeEnvironment.getApplication(), CoroutineScope(SupervisorJob() + Dispatchers.Main)) {}
    private fun lay(v: View) {
        shadowOf(Looper.getMainLooper()).idle()
        v.measure(View.MeasureSpec.makeMeasureSpec(screen, View.MeasureSpec.AT_MOST), View.MeasureSpec.makeMeasureSpec(720, View.MeasureSpec.AT_MOST))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
    }
    private fun save(v: View, name: String) {
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(b))
        File("build/overlay838").apply { mkdirs() }.resolve("$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun lyricsAreWholeAndTheChipKeepsItsHeight() {
        for (scale in listOf(1f, 1.3f)) {
            RuntimeEnvironment.setFontScale(scale)
            val v = chip()
            val heights = linkedSetOf<Int>()
            for (line in listOf("♪", "Short one", "And every word of this one has to be there while they are still singing it", "♪", "Hey")) {
                v.bind(song, line); lay(v)
                val l = v.lyricView
                assertEquals(line, l.text.toString())
                assertTrue("x$scale '$line': ${l.lineCount} lines, room for ${l.maxLines}", l.lineCount <= l.maxLines && l.layout.height <= l.height)
                assertTrue("x$scale '$line' is wider than its room", (0 until l.lineCount).all { l.layout.getLineMax(it) <= l.width })
                heights += v.height
                if (line.length > 20) save(v, "chip_x$scale")
            }
            assertTrue("heights at x$scale: $heights", if (scale == 1f) heights.max() - heights.min() <= 1 else heights.size <= 2)
        }
    }

    @Test fun openedItIsAsWideAsItsControls() {
        val v = chip()
        v.bind(song, null); v.expand(); lay(v)
        save(v, "opened")
        assertTrue("opened: ${v.width / 1.5f} dp wide", v.width / 1.5f in 240f..310f)
        v.collapse(); lay(v)
        assertTrue("closed again: ${v.width / 1.5f} dp", v.width / 1.5f < 310f)
    }

    /** The service looks the words up beside the chip, so the new song's name is there at once. */
    @Test fun theChipDoesNotWaitForTheWords() {
        val s = listOf("src/main/java/com/shelf/launcher/ui/PerfOverlayService.kt", "app/src/main/java/com/shelf/launcher/ui/PerfOverlayService.kt").map { File(it) }.first { it.exists() }.readText()
        assertTrue(s.contains("lookingUp = launch {"))
        assertTrue(s.indexOf("LyricsRepository.lookup(") < s.indexOf("mv.bind(np, line)"))
        assertTrue(!s.contains("LyricsRepository.fetch("))
    }
}
