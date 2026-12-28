package com.shelf.launcher.ui

import android.graphics.Bitmap
import com.shelf.launcher.data.Features
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** 878: a list with many cartridge consoles works each one's light out once, not again for every piece that comes in. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Reliefs878RoboTest {
    @Before fun on() {
        Features.litCarts.value = true
        CartShells.resources = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>().resources
    }
    @After fun back() { Features.litCarts.value = Features.litCarts.default }

    private val kinds = listOf("nes", "snes_na", "n64", "gb", "gbc", "gba", "genesis", "game_gear", "sms", "atari2600", "hucard", "lynx")

    @Test fun twelveConsolesInOneListKeepTheirLight() {
        val cache = CartShells::class.java.getDeclaredField("reliefs").apply { isAccessible = true }.get(CartShells) as android.util.LruCache<*, *>
        val art = Bitmap.createBitmap(300, 300, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF3060A0.toInt()) }
        fun round(n: Int): Long {
            val t = System.nanoTime()
            for (id in kinds) { val s = CartShells.of(id)!!; assertTrue(id, s.relief != 0); CartShells.front(s, CartShells.colourOf(s, null), art, "", "Game $n $id", 640, false) }
            return (System.nanoTime() - t) / 1_000_000
        }
        val first = round(1); val made = cache.missCount()
        val second = round(2)
        println("RELIEFS first $first ms, again $second ms for ${kinds.size} pieces")
        assertEquals("nothing worked out twice", made, cache.missCount())
    }

    @Test fun theLightIsTheSameAsBefore() {
        assertEquals("plain plastic: nothing over it", 0, CartShells.reliefPixel(170, 0) ushr 24)
        assertEquals("deep shadow: black", 0xFF000000.toInt(), CartShells.reliefPixel(0, 0))
        assertEquals("full shine: white", 0xFFFFFFFF.toInt(), CartShells.reliefPixel(170, 255))
    }

    /** 877 / 878 (TV room, Console shelf, Case flow): their pieces tell the badge where the label starts. */
    @Test fun theShelvesPieceKeepsItsBadgeOffTheLabel() {
        val src = File("src/main/java/com/shelf/launcher/ui/Carousel.kt").readText().substringAfter("internal fun ShelfGameArt(").substringBefore("CardArtType.CAPSULE")
        assertTrue("LanePickArt(lane, pick" in src && "onCase = real == null && pick == null, lane = lane)" in src)
    }
}
