package com.shelf.launcher.ui

import android.graphics.Bitmap
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 859 (owner, 27 Dec: "I still don't think the custom cartridges look anything like the real ones"): every drawn shell's front and back
 * as large pictures, to put beside photographs of the real one. Off unless asked for: VOLTCAP_CARTS=1 (all) or shell ids
 * ("n64,snes_na"), VOLTCAP_CARTS_PX (900), VOLTCAP_CARTS_OUT (build/carts859/now or /lit). Sample covers from build/realart. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CartSheet859RoboTest {
    @org.junit.After fun back() { com.shelf.launcher.data.Features.litCarts.value = false }

    @Test fun sheet() {
        val want = System.getenv("VOLTCAP_CARTS"); assumeTrue(want != null)
        // VOLTCAP_CARTS_LIT=1: the lit fronts (Features.litCarts), else the drawn ones.
        val lit = System.getenv("VOLTCAP_CARTS_LIT") == "1"
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        com.shelf.launcher.data.Features.init(ctx); SwitchLabel.prime(ctx)
        com.shelf.launcher.data.Features.litCarts.value = lit
        val ids = want.split(",").map { it.trim() }.toSet()
        val px = System.getenv("VOLTCAP_CARTS_PX")?.toInt() ?: 900
        val out = File(System.getenv("VOLTCAP_CARTS_OUT") ?: "build/carts859/${if (lit) "lit" else "now"}").apply { mkdirs() }
        val covers = File("build/realart").listFiles { f -> f.name.startsWith("box_") }.orEmpty().sortedBy { it.name }
        fun cover(s: CartShell): Bitmap? {
            val key = when { "gba" in s.id -> "gba"; "gb" in s.id -> "gba"; "n64" in s.id -> "n64"; "snes" in s.id || "sfc" in s.id -> "snes"
                "genesis" in s.id || "megadrive" in s.id -> "genesis"; else -> "" }
            val f = covers.firstOrNull { key.isNotEmpty() && key in it.name.lowercase() } ?: covers.getOrNull(Math.floorMod(s.id.hashCode(), covers.size.coerceAtLeast(1)))
            return f?.let { android.graphics.BitmapFactory.decodeFile(it.path) }
        }
        fun save(b: Bitmap, n: String) = java.io.FileOutputStream(File(out, "$n.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        for (s0 in CartShells.all) if (want == "1" || s0.id in ids) {
            val s = CartShells.of(s0.id)!!
            val col = CartShells.colourOf(s, null)
            save(CartShells.front(s, col, cover(s), "", "Sample Quest", px, false), "${s.id}_front")
            save(CartShells.back(s, col, px), "${s.id}_back")
            println("CART ${s.id} ${s.w}x${s.h}x${s.t}")
        }
    }
}
