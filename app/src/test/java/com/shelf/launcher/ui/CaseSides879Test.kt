package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** 879: the sides of cases and boxes laid out like each console's real ones (CaseSpines). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaseSides879Test {
    private val ctx get() = org.robolectric.RuntimeEnvironment.getApplication()
    private val measured = listOf("PS1", "PS2", "PS3", "PS4", "PSP", "PSVita", "GameCube", "Wii", "WiiU", "Switch", "Switch2", "3DS", "NDS", "GB", "GBC", "GBA",
        "NES", "SNES", "N64", "Genesis", "MegaDrive", "MasterSystem", "Saturn", "Dreamcast", "Xbox", "Xbox360")

    private fun game(platform: String, name: String = "Sample") = Game(name, platform, 0, SourceType.ROM, romPath = "/roms/$platform/$name (USA).bin")
    private fun box(edge: Int, strip: Int = edge) = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888).also {
        it.eraseColor(edge); val c = Canvas(it); val p = Paint()
        p.color = strip; c.drawRect(0f, 0f, 55f, 300f, p); p.color = Color.rgb(240, 200, 40); c.drawRect(90f, 60f, 230f, 240f, p)
    }

    @Before fun set() { Features.init(ctx); Features.caseSpines.value = true; Features.spinesOwn.value = false }
    @After fun back() { Features.caseSpines.value = Features.caseSpines.default; Features.spinesOwn.value = Features.spinesOwn.default }

    /** (R25: the owner, 28 Dec 2026, after the side by side: "Make them standard".) */
    @Test fun standardAndCanBeSwitchedOff() {
        assertTrue(Features.caseSpines.default)
        Features.caseSpines.value = false
        assertFalse(caseSideFor(game("PS2")))
    }

    @Test fun ownPicksComeFirst() {
        assertTrue(caseSideFor(game("PS2")))
        Features.spinesOwn.value = true
        assertFalse("Matching spines wins", caseSideFor(game("PS2")))
        Features.spinesOwn.value = false
        for (p in listOf("Steam", "App", "Android")) assertFalse(p, caseSideFor(game(p)))
    }

    @Test fun onlyConsolesWithAReference() {
        for (p in measured) assertTrue(p, CaseSpines.covers(p))
        for (p in listOf("SegaCD", "PS5", "NeoGeo", "Atari2600", "PCEngine", null)) { assertFalse("$p", CaseSpines.covers(p)); assertNull(CaseSpines.paint(ctx, p, CaseRegion.US, "Sample", 90, null, null)) }
    }

    @Test fun everyConsoleRegionAndNameIsDrawn() {
        val long = "The Extraordinarily Long Adventures of Somebody and the Seven Forgotten Kingdoms: Definitive Anniversary Edition"
        val cover = box(Color.rgb(20, 60, 160), Color.LTGRAY)
        for (p in measured) for (r in CaseRegion.values()) for (t in listOf("Ico", long)) for (c in listOf(cover, null)) {
            val w = CaseSpines.width(CaseCatalog.of(p, r)?.depth ?: 0.085f)
            val b = CaseSpines.paint(ctx, p, r, t, w, c, null)
            assertNotNull("$p $r", b); assertEquals(w, b!!.width); assertEquals(CaseSpines.H, b.height)
            for (y in intArrayOf(2, 450, 897)) assertEquals("$p $r whole", 255, b.getPixel(w / 2, y) ushr 24)
        }
    }

    @Test fun aLongNameStaysOnTheSide() {
        // White letters on the all red Switch side: none of them touch its long edges.
        val b = CaseSpines.paint(ctx, "Switch", CaseRegion.US, "The Extraordinarily Long Adventures of Somebody and the Seven Forgotten Kingdoms", 56, null, null)!!
        for (y in 100 until b.height) for (x in intArrayOf(0, 1, b.width - 2, b.width - 1)) assertTrue("$x,$y", Color.green(b.getPixel(x, y)) < 90)
        assertTrue((100 until 860).any { y -> Color.green(b.getPixel(b.width / 2, y)) > 200 })
    }

    @Test fun aBoxTakesItsFrontsColour() {
        val blue = CaseSpines.boxColour(box(Color.rgb(16, 40, 150), Color.rgb(200, 200, 205)))
        assertTrue("not the grey strip: ${Integer.toHexString(blue)}", Color.blue(blue) > 130 && Color.red(blue) < 40)
        val red = CaseSpines.boxColour(box(Color.rgb(70, 4, 4), Color.rgb(200, 200, 205)))
        assertTrue("printed bright: ${Integer.toHexString(red)}", Color.red(red) > 140 && Color.green(red) < 40)
        val grey = CaseSpines.boxColour(box(Color.rgb(28, 28, 30)))
        assertTrue("black stays black", Color.red(grey) < 40)
    }

    @Test fun aLogoIsPrintedOnlyWhereItReads() {
        val white = Bitmap.createBitmap(400, 100, Bitmap.Config.ARGB_8888).also { it.eraseColor(Color.WHITE) }
        assertTrue(CaseSpines.clear(white, Color.BLACK) > 0.9f); assertTrue(CaseSpines.clear(white, 0xFFF1F1EF.toInt()) < 0.1f)
        assertTrue(CaseSpines.logoFits(4f, 600f, 70f, 1f))
        assertFalse("a square badge", CaseSpines.logoFits(1f, 600f, 70f, 1f)); assertFalse("unreadable", CaseSpines.logoFits(4f, 600f, 70f, 0.2f)); assertFalse("tiny", CaseSpines.logoFits(1.6f, 600f, 50f, 1f))
    }
}
