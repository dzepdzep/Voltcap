package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 863: the soft ground behind a whole cover is one small ready picture - its colours, half dark, no blocks. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CoverWash863Test {
    @Test fun theCoversColoursHalfDarkAndSmooth() {
        val b = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        for (y in 0 until 8) for (x in 0 until 8) b.setPixel(x, y, if (x < 4) Color.RED else Color.BLUE)
        val w = CoverWash.smooth(b)
        assertEquals(48, w.width); assertEquals(48, w.height)
        assertTrue("red on the left, half as bright", Color.red(w.getPixel(1, 24)) in 110..135 && Color.blue(w.getPixel(1, 24)) < 10)
        assertTrue("blue on the right", Color.blue(w.getPixel(46, 24)) in 110..135)
        var most = 0
        for (x in 1 until 48) most = maxOf(most, kotlin.math.abs(Color.red(w.getPixel(x, 24)) - Color.red(w.getPixel(x - 1, 24))))
        assertTrue("no hard step: $most", most < 24)
        for (y in 0 until 48 step 7) for (x in 0 until 48) assertEquals(255, Color.alpha(w.getPixel(x, y)))
    }
}
