package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 881: what the Flip 2 check of qa-880 found (D849 - D851). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Flip881Test {
    private fun src(f: String) = File("src/main/java/com/shelf/launcher/ui/$f").readText()

    /** D851: a game asked for in the background first, then by a screen that is being composed from an earlier moment. */
    @Test fun aGameWarmedInTheBackgroundCanBeReadByTheScreen() {
        val key = "flip881-${System.nanoTime()}"
        HomeScans.map // (the app has long shown its home by then)
        val screen = androidx.compose.runtime.snapshots.Snapshot.takeMutableSnapshot()
        try {
            val t = Thread { HomeScans.knownHere(key); HomeScans.of(key) }
            t.start(); t.join()
            screen.enter { assertNull(HomeScans.of(key)); assertFalse(HomeScans.knownHere(key)) } // (threw: "Reading a state that was created after the snapshot was taken")
        } finally { screen.dispose() }
    }

    /** D851, the other way to it (EndlessFillLitRoboTest, Case flow, once in a full run): the background is the first to use the object itself. */
    @Test fun aStateMadeInTheBackgroundCanBeReadByAnEarlierScreen() {
        fun readBy(make: () -> androidx.compose.runtime.State<Int>): Int {
            val screen = androidx.compose.runtime.snapshots.Snapshot.takeMutableSnapshot()
            try {
                var made: androidx.compose.runtime.State<Int>? = null
                Thread { made = make() }.also { it.start(); it.join() }
                return screen.enter { made!!.value }
            } finally { screen.dispose() }
        }
        assertEquals(7, readBy { readableByAll { androidx.compose.runtime.mutableStateOf(7) } })
        assertTrue("(made plainly it can't: the reason for readableByAll)", runCatching { readBy { androidx.compose.runtime.mutableStateOf(7) } }.isFailure)
        // The objects the warming of pictures may be the first to use.
        for ((f, n) in listOf("PhysicalMedia.kt" to 1, "RealMedia.kt" to 1, "Carousel.kt" to 2, "StyleArtRequests.kt" to 1, "BoxTexture.kt" to 1, "ShelfHome.kt" to 1, "CoverCases.kt" to 1, "ShelfCase3D.kt" to 1))
            assertEquals(f, n, Regex("""= readableByAll \{""").findAll(src(f)).count())
    }

    @Test fun theWarmingAsksWithoutMakingASlot() {
        assertFalse(Regex("""warmCaseSide\(context, g\)""").find(src("RealMedia.kt"))!!.let { m -> src("RealMedia.kt").substring(m.range.first - 200, m.range.first) }.contains("knownHere("))
    }

    /** D849: a picture that can't be loaded is waited for once, not on every visit - and tried again after a while. */
    @Test fun aMissingPictureIsRemembered() {
        val u = "https://example.invalid/${System.nanoTime()}.png"
        assertFalse(PartsMissing.gone(u)); assertFalse(PartsMissing.gone(null))
        PartsMissing.note(u, false); assertTrue(PartsMissing.gone(u))
        PartsMissing.note(u, true); assertFalse(PartsMissing.gone(u))
        assertTrue(PartsMissing.KEEP_MS in 60_000L..3_600_000L)
        // Both ways a side is made leave the missing one out of what they look it up by.
        assertEquals(2, Regex("""takeIf \{ logo != null \}""").findAll(src("CaseSpines.kt")).count())
        assertEquals(4, Regex("""takeUnless \{ PartsMissing.gone\(it\) \}""").findAll(src("CaseSpines.kt")).count())
    }

    @Test fun aLogosEmptyMarginsAreNotPrinted() {
        val b = Bitmap.createBitmap(400, 200, Bitmap.Config.ARGB_8888)
        Canvas(b).drawRect(100f, 80f, 300f, 120f, Paint().apply { color = Color.RED })
        val t = CaseSpines.tight(b)
        assertEquals(200 to 40, t.width to t.height)
        assertSame(t, CaseSpines.tight(t))
        val full = Bitmap.createBitmap(100, 40, Bitmap.Config.ARGB_8888).also { it.eraseColor(Color.BLUE) }
        assertSame(full, CaseSpines.tight(full))
        val empty = Bitmap.createBitmap(100, 40, Bitmap.Config.ARGB_8888)
        assertSame(empty, CaseSpines.tight(empty))
    }
}
