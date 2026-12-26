package com.shelf.launcher.data

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.ui.PocketPhoto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.InputStream

/** 837, D641: a picture that can't be read leaves the one that was there, and says it didn't work. */
@RunWith(RobolectricTestRunner::class)
internal class PicturePick837Test {
    private val ctx: android.content.Context = ApplicationProvider.getApplicationContext()
    private fun uri(name: String, s: InputStream): Uri = Uri.parse("content://probe/$name").also { shadowOf(ctx.contentResolver).registerInputStream(it, s) }
    private fun breaks() = object : InputStream() { var n = 0; override fun read(): Int { if (n++ > 3) throw java.io.IOException("gone"); return 7 } }

    @Test fun consolePicture() {
        assertTrue(FolderArt.setMine(ctx, "PS2", uri("good", byteArrayOf(1, 2, 3).inputStream())))
        val dir = ctx.filesDir.walkTopDown().first { it.isFile && it.nameWithoutExtension.equals("ps2", ignoreCase = true) }.parentFile!!
        fun mine() = dir.listFiles()!!.single { it.isFile }.readBytes().toList()
        assertEquals(listOf<Byte>(1, 2, 3), mine())
        assertFalse(FolderArt.setMine(ctx, "PS2", uri("broken", breaks())))
        assertEquals(listOf<Byte>(1, 2, 3), mine())
        assertTrue(FolderArt.setMine(ctx, "PS2", uri("next", byteArrayOf(9).inputStream())))
        assertEquals(listOf<Byte>(9), mine())
    }

    @Test fun pocketPhoto() {
        assertTrue(PocketPhoto.set(ctx, uri("a", byteArrayOf(1, 2).inputStream())))
        assertFalse(PocketPhoto.set(ctx, uri("b", breaks())))
        assertEquals(listOf<Byte>(1, 2), PocketPhoto.file(ctx).readBytes().toList())
    }
}
