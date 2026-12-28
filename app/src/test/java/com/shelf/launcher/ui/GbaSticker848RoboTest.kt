package com.shelf.launcher.ui

import android.graphics.Bitmap
import com.shelf.launcher.data.Features
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 848 (D185): a Game Boy Advance cartridge without a label scan can wear a full-size sticker with the whole cover in its middle. Off by
 * itself (R25); a real label scan never changes. With build/realart there, now / then pictures in app/build/gba848 (CLOUD RENDER).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GbaSticker848RoboTest {
    private fun cover(): Bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888).apply {
        for (x in 0 until 200) for (y in 0 until 200) setPixel(x, y, if (x < 100) 0xFF2060C0.toInt() else 0xFFC04020.toInt())
    }
    private val shell = CartShells.all.first { it.id == "gba" }
    private fun front(art: Bitmap, scan: Boolean = false) = CartShells.front(shell, CartShells.colourOf(shell, null), art, "", "Sample", 600, scan)
    /** How much of the sticker's middle line is the shell's plastic: the pixels like the plastic just left of the sticker. */
    private fun at(b: Bitmap, fx: Float): Int { val l = shell.label; return b.getPixel(((l[0] + l[2] * fx) / shell.w * b.width).toInt(), ((l[1] + l[3] * 0.5f) / shell.h * b.height).toInt()) }

    @Test fun offByItselfAndOnlyWithoutAScan() {
        val was = Features.gbaFullLabel.value
        try {
            Features.realLabels.value = false // (877: with the labels laid out like the real ones every sticker is full already)
            assertFalse(Features.gbaFullLabel.default)
            Features.gbaFullLabel.value = false
            val before = front(cover()); val scanBefore = front(cover(), scan = true)
            assertFalse(GeneratedLabels.fullSticker(GeneratedLabels.Kind.AGB))
            Features.gbaFullLabel.value = true
            val after = front(cover()); val scanAfter = front(cover(), scan = true)
            // The sticker reaches its real ends now: the cover's own blue at the left, its red at the right.
            fun blue(c: Int) = (c and 255) > ((c shr 16) and 255) + 40
            fun red(c: Int) = ((c shr 16) and 255) > (c and 255) + 40
            assertTrue(blue(at(after, 0.06f))); assertTrue(red(at(after, 0.94f)))
            assertFalse(at(before, 0.06f) == at(after, 0.06f))
            assertTrue("a real label scan stays as it is", scanBefore.sameAs(scanAfter))
            // Only the Game Boy Advance.
            assertEquals(listOf(GeneratedLabels.Kind.AGB), GeneratedLabels.Kind.values().filter { GeneratedLabels.fullSticker(it) })
            val dir = File("build/realart").listFiles { f -> f.name.startsWith("box_") }.orEmpty()
            if (dir.isNotEmpty()) for (f in dir.sortedBy { it.name }) for (on in listOf(false, true)) {
                Features.gbaFullLabel.value = on
                val art = android.graphics.BitmapFactory.decodeFile(f.path) ?: continue
                val out = File("build/gba848").apply { mkdirs() }.resolve("${f.name.removePrefix("box_").removeSuffix(".png")}_${if (on) "2then" else "1now"}.png")
                java.io.FileOutputStream(out).use { front(art).compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        } finally { Features.gbaFullLabel.value = was; Features.realLabels.value = Features.realLabels.default }
    }
}
