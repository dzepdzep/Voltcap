package com.shelf.launcher.data

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import androidx.test.core.app.ApplicationProvider
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Update 829 (D581): a PNG with fine lines read small is an even tone (every pixel counted), not stripes or a flat black / white. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class)
class SmoothPng829RoboTest {
    private fun read(smooth: Boolean, size: Int): Bitmap {
        val ctx = ApplicationProvider.getApplicationContext<android.app.Application>()
        val f = File(ctx.cacheDir, "lines.png")
        // black and white lines, 2 px each: half grey once every pixel counts
        val src = Bitmap.createBitmap(IntArray(1600 * 1600) { if ((it % 1600) / 2 % 2 == 0) Color.BLACK else Color.WHITE }, 1600, 1600, Bitmap.Config.ARGB_8888)
        f.outputStream().use { src.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val loader = ImageLoader.Builder(ctx).apply { if (smooth) components { add(SmoothPng.Factory()) } }.build()
        // (Coil hands its result to the main thread, which is this test's own: asked from another one, this one kept running)
        var r: coil.request.ImageResult? = null
        val t = Thread { r = runBlocking { loader.execute(ImageRequest.Builder(ctx).data(f).size(size, size).allowHardware(false).build()) } }.apply { start() }
        val until = System.currentTimeMillis() + 30_000
        while (t.isAlive && System.currentTimeMillis() < until) { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(5) }
        assertTrue("$r", r is SuccessResult)
        return ((r as SuccessResult).drawable as BitmapDrawable).bitmap
    }
    private fun spread(b: Bitmap): Int { val v = (0 until b.width).map { Color.red(b.getPixel(it, b.height / 2)) }; return v.max() - v.min() }

    @Test fun fineLinesReadSmallAreAnEvenTone() {
        for (size in intArrayOf(108, 160, 360)) {
            val b = read(true, size)
            assertEquals(size, b.width); assertEquals(size, b.height)
            assertTrue("$size: spread ${spread(b)}", spread(b) <= 40)
            assertTrue("$size: tone ${Color.red(b.getPixel(size / 2, size / 2))}", Color.red(b.getPixel(size / 2, size / 2)) in 105..150)
        }
    }

    /** Pure: areas, and a see-through pixel's colour never bleeds in. */
    @Test fun averageCountsEveryPixel() {
        val k = Color.BLACK; val w = Color.WHITE
        assertEquals(0xFF808080.toInt(), SmoothPng.average(intArrayOf(k, w, w, k), 2, 2, 1, 1)[0])
        assertEquals(0x80FF0000.toInt(), SmoothPng.average(intArrayOf(0xFFFF0000.toInt(), 0x0000FF00), 2, 1, 1, 1)[0])
    }
}
