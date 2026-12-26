package com.shelf.launcher.data

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** 837: a game whose file is gone says so (D642); a file that isn't a manual isn't reported as one (D643). */
@RunWith(RobolectricTestRunner::class)
internal class LaunchMissing837Test {
    private fun why(path: String, vararg there: String) = GameLauncher.missingGame(path) { it in there }

    @Test fun theFileIsThere() {
        assertNull(why("/storage/emulated/0/ROMs/ps2/a.iso", "/storage/emulated/0/ROMs/ps2/a.iso"))
        assertNull("not a path on the device", why("content://x/y"))
    }

    @Test fun theFileIsGone() {
        assertTrue(why("/storage/emulated/0/ROMs/ps2/a.iso")!!.contains("(a.iso)"))
        assertTrue("its card is in", why("/storage/1A2B-3C4D/ps2/a.iso", "/storage/1A2B-3C4D")!!.contains("isn't there any more"))
    }

    @Test fun theCardIsOut() = assertEquals("the SD card or drive it is on isn't connected.", why("/storage/1A2B-3C4D/ps2/a.iso"))

    @Test fun onlyAManualIsAManual() = kotlinx.coroutines.runBlocking {
        val ctx: android.content.Context = ApplicationProvider.getApplicationContext()
        val game = Game(name = "Probe", platform = "PS2", hue = 10, sourceType = SourceType.ROM, romPath = "/nowhere/probe.iso")
        fun uri(n: String, b: ByteArray) = Uri.parse("content://probe/$n").also { shadowOf(ctx.contentResolver).registerInputStream(it, b.inputStream()) }
        val pdf = "%PDF".toByteArray() + ByteArray(2000)
        assertNotNull(Manuals.import(ctx, game, uri("a", pdf)))
        assertNull("the older manual was reported as the new one", Manuals.import(ctx, game, uri("b", ByteArray(3000))))
        assertNotNull("the older manual stays", Manuals.local(ctx, game))
        Unit
    }
}
