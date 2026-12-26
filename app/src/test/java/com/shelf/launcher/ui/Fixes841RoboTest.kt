package com.shelf.launcher.ui

import com.shelf.launcher.data.Ps2Icons
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 841: what the Flip 2 check of 840 found (D704 to D711), the parts that need no screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Fixes841RoboTest {
    /** A flat square of [r] about ([x], [z]), [y] up; its animation moves it to [leapY]. */
    private fun icon(x: Float, z: Float, r: Float, y: Float = 0f, leapY: Float? = null): Ps2Icons.Icon {
        fun at(y0: Float) = floatArrayOf(x - r, y0 - r, z - r, x + r, y0 - r, z + r, x - r, y0 + r, z + r, x - r, y0 - r, z - r, x + r, y0 + r, z + r, x + r, y0 + r, z - r)
        val anim = leapY?.let { Ps2Icons.Anim(60, 1f, arrayOf(at(y), at(it)), arrayOf(floatArrayOf(0f, 1f, 30f, 0f, 60f, 1f), floatArrayOf(0f, 0f, 30f, 1f, 60f, 0f))) }
        return Ps2Icons.Icon(1, 0, 6, at(y), FloatArray(12), IntArray(6) { -1 }, null, if (anim == null) 0 else 2, anim)
    }
    private fun box(i: Ps2Icons.Icon, seconds: Float?): android.graphics.Rect {
        val m = Ps2IconMesh(i); if (seconds != null) m.animate(seconds)
        val b = android.graphics.Bitmap.createBitmap(200, 200, android.graphics.Bitmap.Config.ARGB_8888)
        val out = android.graphics.Rect(200, 200, 0, 0)
        for (a in listOf(0f, 40f)) { b.eraseColor(0); m.draw(android.graphics.Canvas(b), 200f, 200f, a)
            for (px in 0 until 200) for (py in 0 until 200) if (b.getPixel(px, py) != 0) out.union(px, py, px + 1, py + 1) }
        return out
    }

    /** D711: a save icon that stands off its upright turns in the middle, as large as one that stands on it, and its leap stays in the picture. */
    @Test fun aSaveIconOffItsUprightTurnsInThePicturesMiddle() {
        val mid = box(icon(0f, 0f, 1f), null); val off = box(icon(0f, -4f, 1f), null)
        assertTrue("drawn: $mid", mid.width() > 60)
        assertEquals("as large as one in the middle: $off / $mid", mid.width().toFloat(), off.width().toFloat(), 3f)
        assertTrue("in the middle: $off", abs(off.centerX() - 100) < 25)
        val leap = box(icon(0f, -4f, 1f, leapY = -12f), 0.5f)
        assertTrue("still in the picture at the top of its leap: $leap", leap.height() > 40 && leap.top < 60)
    }

    @Test fun anIconRoundItsUprightStaysAsTheGamePlacedIt() {
        assertEquals(0f, ps2AxisOffset(icon(0.6f, 0f, 1f).positions, 6, 0), 0f)
        assertEquals(-4f, ps2AxisOffset(icon(0f, -4f, 1f).positions, 6, 2), 1e-4f)
    }
}
