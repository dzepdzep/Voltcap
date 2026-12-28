package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 865: a real cartridge photo - its empty room cut off, its plastic read off both edges, not one spot. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PhotoCut865Test {
    private val grey = Color.rgb(170, 172, 176)
    private fun cart(w: Int, h: Int, x0: Int, y0: Int, cw: Int, ch: Int, paint: (Int, Int) -> Int = { _, _ -> grey }): Bitmap {
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        for (y in 0 until ch) for (x in 0 until cw) b.setPixel(x0 + x, y0 + y, paint(x, y))
        return b
    }

    @Test fun theEmptySheetRoundAPhotoGoes() {
        val t = TrimToOpaque.trim(cart(300, 260, 30, 13, 200, 220))
        assertEquals(200, t.width); assertEquals(220, t.height)
    }

    @Test fun oneDarkGrooveHalfWayDownIsNotThePlastic() {
        val c = photoShellTone(cart(200, 220, 0, 0, 200, 220) { x, y -> if (x < 20 && y in 104..116) Color.BLACK else if (x > 180 && y in 80..100) Color.WHITE else grey })
        assertNotNull(c); assertEquals(172f / 255f, c!!.green, 0.02f)
    }

    @Test fun nothingSolidIsNoColour() = assertNull(photoShellTone(Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)))

    @Test fun thePhotosRequestHasItsOwnKey() {
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        val cut = styleArtRequest(ctx, "http://x/a.png", 400, still = true, cut = true); val plain = styleArtRequest(ctx, "http://x/a.png", 400, still = true)
        assertTrue(cut.memoryCacheKey != plain.memoryCacheKey && cut.transformations.isNotEmpty() && plain.transformations.isEmpty())
    }
}
