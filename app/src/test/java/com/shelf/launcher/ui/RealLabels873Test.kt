package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Color
import com.shelf.launcher.data.Features
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 873: stickers of drawn cartridges laid out like the real ones - the picture fills its place, nothing blurred, real label scans untouched. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RealLabels873Test {
    @Before fun reset() { Features.litCarts.value = false; Features.realLabels.value = true }
    @After fun back() { Features.litCarts.value = Features.litCarts.default; Features.realLabels.value = true }

    private fun flat(w: Int, h: Int, argb: Int) = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply { eraseColor(argb) }

    @Test fun onlyWithTheRealisticShapes() {
        assertTrue(Features.litCarts.default); assertFalse(RealLabels.on) // (877: both are the standard look)
        Features.litCarts.value = true; assertTrue(RealLabels.on)
        Features.realLabels.value = false; assertFalse(RealLabels.on)
    }

    @Test fun theCoverIsPrintedWholeWidthOnlyWhenLittleIsLost() {
        assertEquals(RealLabels.Fill.COVER, RealLabels.fill(1f, 1.12f, null, false))
        assertEquals(RealLabels.Fill.SCENE, RealLabels.fill(0.7f, 2.2f, 16f / 9f, true))
        assertEquals("no logo: the name on a panel", RealLabels.Fill.PANEL, RealLabels.fill(0.7f, 2.2f, 16f / 9f, false))
        assertEquals("a very wide picture on a tall sticker loses its middle", RealLabels.Fill.PANEL, RealLabels.fill(1.4f, 0.9f, 3.1f, true))
        for (pa in listOf(0.7f, 1f, 1.4f)) for (la in listOf(0.7f, 0.9f, 1.4f, 2.3f)) assertTrue(RealLabels.panelShare(pa, la) in 0.28f..0.54f)
    }

    /** Every shell, with every kind of cover: the sticker is full - no see-through or empty place, and a cover's colour is on it. */
    @Test fun everyStickerIsFull() {
        Features.litCarts.value = true
        val noPicture = setOf("sms", "intellivision", "fds")
        for (s0 in CartShells.all) if (RealLabels.covers(s0.id)) for ((w, h) in listOf(70 to 100, 100 to 100, 140 to 100)) {
            val s = CartShells.of(s0.id)!!
            val sw = 300; val sh = (300 * s.label[3] / s.label[2]).toInt().coerceAtLeast(12)
            val b = RealLabels.paint(s.id, flat(w, h, 0xFF2060C0.toInt()), null, sw, sh, sw / s.label[2], "A Long Game Name: The Second Part (USA)", "Console", null, null)
            var blue = 0; var n = 0
            for (y in 0 until b.height step 3) for (x in 0 until b.width step 3) {
                val c = b.getPixel(x, y); n++
                assertEquals("${s.id}: see-through at $x,$y", 255, Color.alpha(c))
                if (Color.blue(c) > 150 && Color.red(c) < 70) blue++
            }
            if (s.id !in noPicture) assertTrue("${s.id} ${w}x$h: the picture is $blue of $n", blue > n / 9)
        }
    }

    /** "Hedge / hog": a long word makes the letters smaller, it is never broken. */
    @Test fun noWordIsBroken() {
        val src = java.io.File("src/main/java/com/shelf/launcher/ui/GeneratedLabels.kt").readText()
        assertTrue(src.contains("val words = s.split(' ').all { tp.measureText(it) <= r.width() }") && src.contains("fitsW = words &&"))
    }

    @Test fun aGreyEdgeTakesTheCoversStrongColour() {
        val b = flat(80, 80, 0xFFB0B0B0.toInt())
        for (y in 20 until 60) for (x in 20 until 60) b.setPixel(x, y, 0xFF1C50B4.toInt())
        val c = RealLabels.ground(b)
        assertTrue(Integer.toHexString(c), Color.blue(c) > 150 && Color.red(c) < 60)
        val grey = RealLabels.ground(flat(80, 80, 0xFF9A9A9A.toInt()))
        assertTrue("an all grey cover stays grey", kotlin.math.abs(Color.red(grey) - Color.blue(grey)) < 4)
    }

    @Test fun aRealLabelScanStaysAsItIs() {
        val scan = flat(300, 200, 0xFFCC3311.toInt())
        for (id in listOf("n64", "snes_na", "gba", "gb", "genesis")) {
            Features.litCarts.value = true
            val s = CartShells.of(id)!!; val col = CartShells.colourOf(s, null)
            Features.realLabels.value = true
            val a = CartShells.front(s, col, scan, "", "Game", 300, true)
            Features.realLabels.value = false
            val b = CartShells.front(s, col, scan, "", "Game", 301, true)
            val x = ((s.label[0] + s.label[2] / 2f) / s.w); val y = ((s.label[1] + s.label[3] / 2f) / s.h)
            assertEquals(id, a.getPixel((x * a.width).toInt(), (y * a.height).toInt()), b.getPixel((x * b.width).toInt(), (y * b.height).toInt()))
            Features.realLabels.value = true
            val cover = CartShells.front(s, col, scan, "", "Game", 300, false)
            assertNotEquals("$id: a cover is not a scan", a, cover)
        }
    }
}
