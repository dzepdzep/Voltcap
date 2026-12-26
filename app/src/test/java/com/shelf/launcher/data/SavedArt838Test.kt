package com.shelf.launcher.data

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import coil.intercept.Interceptor
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.ImageResult
import coil.request.SuccessResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Update 838 (D687): a saved file that isn't a picture (a server's error text) or isn't there any more doesn't stand for the picture for good. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SavedArt838Test {
    private val c = ApplicationProvider.getApplicationContext<Context>()

    /** The image loader's end of the chain: a file is drawn when it is a picture, an address always. */
    private inner class Chain(override val request: ImageRequest, val asked: MutableList<Any>) : Interceptor.Chain {
        override val size = coil.size.Size.ORIGINAL
        override fun withSize(size: coil.size.Size): Interceptor.Chain = this
        override fun withRequest(request: ImageRequest): Interceptor.Chain = Chain(request, asked)
        override suspend fun proceed(request: ImageRequest): ImageResult {
            asked += request.data
            val f = request.data as? File
            val ok = f == null || (f.isFile && android.graphics.BitmapFactory.decodeFile(f.path) != null)
            return if (ok) SuccessResult(android.graphics.drawable.ColorDrawable(0), request, coil.decode.DataSource.DISK) else ErrorResult(null, request, IllegalStateException("not a picture"))
        }
    }

    private fun show(url: String): Pair<ImageResult, List<Any>> {
        val asked = ArrayList<Any>()
        val r = runBlocking { SavedArtInterceptor().intercept(Chain(ImageRequest.Builder(c).data(url).build(), asked)) }
        return r to asked
    }

    @Test fun aBrokenOrMissingSavedPictureIsAskedForAgain() {
        ArtFiles.init(c); ArtFiles.tidy()
        val tmp = File(c.cacheDir, "t838").apply { mkdirs() }
        val text = File(tmp, "e.txt").apply { writeText("{\"error\":\"quota\"}") }
        val pic = File(tmp, "p.png").apply { outputStream().use { Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) } }

        val good = "https://a.example/good.png"
        assertTrue(ArtFiles.keep(good, pic))
        show(good).let { (r, asked) -> assertTrue(r is SuccessResult); assertEquals(listOf(ArtFiles.savedFile(good)), asked) }

        val bad = "https://a.example/bad.png"
        assertTrue(ArtFiles.keep(bad, text))
        val f = ArtFiles.savedFile(bad)!!
        show(bad).let { (r, asked) -> assertTrue(r is SuccessResult); assertEquals(listOf(f, bad), asked) }
        assertFalse(f.exists()); assertNull(ArtFiles.savedFile(bad))

        // The card with the saved art is out: the picture comes from its address.
        val out = "https://a.example/out.png"
        assertTrue(ArtFiles.keep(out, pic))
        assertTrue(ArtFiles.savedFile(out)!!.delete())
        show(out).let { (r, asked) -> assertTrue(r is SuccessResult); assertEquals(out, asked.last()) }
        assertNotNull(ArtFiles.savedFile(good))
    }
}
