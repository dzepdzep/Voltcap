package com.shelf.launcher.ui

import com.shelf.launcher.data.Features
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 859: the cartridge shapes drawn after photographs - the standard look since 877, the older ones with the switch off, and the shells otherwise exactly as they were. */
@RunWith(RobolectricTestRunner::class)
class LitCarts859Test {
    @Before fun off() { Features.litCarts.value = false }
    @org.junit.After fun back() { Features.litCarts.value = Features.litCarts.default }

    @Test fun standardAndTheOldOnesWithTheSwitchOff() {
        assertTrue(Features.litCarts.default) // (877, owner: "Make them standard")
        for (s in CartShells.all) assertSame(s.id, s, CartShells.of(s.id))
    }

    @Test fun everyNewShapeIsTheSameCartridgeWithItsStickerOnIt() {
        val ids = CartShells.all.map { it.id }.toSet()
        assertEquals(emptySet<String>(), CartReliefs.all.keys - ids)
        assertEquals(CartReliefs.all.keys, CartShells.lit.keys)
        Features.litCarts.value = true
        for (old in CartShells.all) {
            val s = CartShells.of(old.id)!!
            assertEquals(old.id, s.id); assertEquals(old.id, old.name, s.name); assertEquals(old.id, old.t, s.t, 0f)
            val r = CartReliefs.all[old.id] ?: continue
            val (x, y, w, h) = r.label.toList()
            assertTrue("${old.id}: the sticker is on it", x >= -0.1f && y >= -0.1f && w > 5f && h > 3f && x + w <= r.w + 0.1f && y + h <= r.h + 0.1f)
            assertTrue("${old.id}: a whole outline", r.outline.size % 3 == 0 && r.outline.size >= 12)
        }
    }
}
