package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

/** 818: the custom Steam CD's "STEAM" is white - it must stand on the dark band (it was white on the light one: gone). */
internal class SteamDisc818Test {
    private fun dark(name: String): Boolean {
        val b = ImageIO.read(File("src/main/assets/system_logos_png/$name.png"))
        val luma = ArrayList<Float>()
        for (y in 0 until b.height) for (x in 0 until b.width) {
            val p = b.getRGB(x, y)
            if ((p ushr 24) > 140) luma += 0.2126f * ((p shr 16) and 0xFF) + 0.7152f * ((p shr 8) and 0xFF) + 0.0722f * (p and 0xFF)
        }
        return discLogoWantsDarkBand(luma, luma.size.toFloat() / (b.width * b.height))
    }

    @Test fun whiteLetteringGetsTheDarkBand() {
        for (n in listOf("steam", "android", "naomi", "atomiswave", "amiga")) assertTrue(n, dark(n))
        for (n in listOf("arcade", "mame", "dos", "scummvm", "msx")) assertFalse(n, dark(n))
    }

    @Test fun steamsDiscIsBrandedHoweverItsAskedFor() {
        assertEquals("Steam", brandedDiscConsole(MediaShell.DISC, "Steam"))
        assertEquals("Steam", brandedDiscConsole(MediaShell.DISC, genericDiscKey("Steam")))
        assertNull(brandedDiscConsole(MediaShell.DISC, "PS2"))
        assertNull(brandedDiscConsole(MediaShell.GB, "Steam"))
    }
}
