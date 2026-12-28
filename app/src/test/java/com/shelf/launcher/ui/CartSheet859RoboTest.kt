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
    @org.junit.After fun back() { com.shelf.launcher.data.Features.litCarts.value = com.shelf.launcher.data.Features.litCarts.default; com.shelf.launcher.data.Features.realLabels.value = true }

    /**
     * VOLTCAP_CARTS_LIT=1: the lit fronts (Features.litCarts), else the drawn ones. VOLTCAP_CARTS_LABEL (873): what the stickers are made
     * of: real (logo + background art), cover (only a cover), off (the 859 sticker), or several ("now,off,cover,real"; now = the plain
     * default look), each in its own folder.
     */
    @Test fun sheet() {
        val want = System.getenv("VOLTCAP_CARTS"); assumeTrue(want != null)
        val modes = System.getenv("VOLTCAP_CARTS_LABEL")?.split(",") ?: listOf(null)
        for (m in modes) sheet(want, m, if (m == "now") false else m != null || System.getenv("VOLTCAP_CARTS_LIT") == "1")
    }

    private fun sheet(want: String, mode: String?, lit: Boolean) {
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        com.shelf.launcher.data.Features.init(ctx); SwitchLabel.prime(ctx)
        com.shelf.launcher.data.Features.litCarts.value = lit
        val label = mode ?: "cover"
        com.shelf.launcher.data.Features.realLabels.value = label != "off"
        val ids = want.split(",").map { it.trim() }.toSet()
        val px = System.getenv("VOLTCAP_CARTS_PX")?.toInt() ?: 900
        val out = File(System.getenv("VOLTCAP_CARTS_OUT") ?: "build/carts859/${mode?.let { "l_$it" } ?: if (lit) "lit" else "now"}").apply { mkdirs() }
        val covers = File("build/realart").listFiles { f -> f.name.startsWith("box_") }.orEmpty().sortedBy { it.name }
        var picked: File? = null
        // A stand-in logo: the game's name in thick outlined letters (the real app has the game's own).
        fun logo(name: String): Bitmap {
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { textSize = 90f; typeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.ITALIC) }
            val ls = name.split(" ").let { w -> if (w.size < 3) listOf(name) else listOf(w.take(w.size / 2).joinToString(" "), w.drop(w.size / 2).joinToString(" ")) }
            val b = Bitmap.createBitmap((ls.maxOf { p.measureText(it) } + 40).toInt(), 100 * ls.size + 24, Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(b)
            ls.forEachIndexed { i, l -> val x = (b.width - p.measureText(l)) / 2f; val y = 92f + i * 100
                p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = 16f; p.color = 0xFF10244F.toInt(); c.drawText(l, x, y, p)
                p.style = android.graphics.Paint.Style.FILL; p.color = 0xFFFFD23C.toInt(); c.drawText(l, x, y, p) }
            return b
        }
        fun cover(s: CartShell): Bitmap? {
            val key = when { s.id == "gbc" -> "golden"; "gba" in s.id -> "advance"; "gb" in s.id -> "minish"; "n64" in s.id -> "64"; "snes" in s.id -> "chrono"; "sfc" in s.id -> "super_metroid"
                "genesis" in s.id || "megadrive" in s.id || s.id == "32x" || s.id == "game_gear" || s.id.startsWith("sms") || s.id == "sega_card" -> "sonic"; "snes" in s.id || "sfc" in s.id -> "metroid"
                "nes" == s.id || "famicom" == s.id -> "world"; else -> "" }
            picked = covers.firstOrNull { key.isNotEmpty() && key in it.name.lowercase() } ?: covers.getOrNull(Math.floorMod(s.id.hashCode(), covers.size.coerceAtLeast(1)))
            val f = picked
            return f?.let { android.graphics.BitmapFactory.decodeFile(it.path) }
        }
        fun save(b: Bitmap, n: String) = java.io.FileOutputStream(File(out, "$n.png")).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        for (s0 in CartShells.all) if (want == "1" || s0.id in ids) {
            val s = CartShells.of(s0.id)!!
            val col = CartShells.colourOf(s, null)
            val art = cover(s)
            val name = picked?.name?.removePrefix("box_")?.removeSuffix(".png")?.replace("Legend_of_Zelda_The_-_", "")?.replace("_-_", " ")?.replace('_', ' ') ?: "Sample Quest"
            val parts = if (label != "real") null else RealLabels.Parts(logo(name), picked?.let { File(it.parentFile, it.name.replace("box_", "sna_")) }?.takeIf { it.exists() }?.let { android.graphics.BitmapFactory.decodeFile(it.path) })
            save(CartShells.front(s, col, art, when (s.id) { "sms", "sega_card" -> "Master System"; "ngp" -> "Neo Geo Pocket"; else -> "" }, name, px, false, parts = parts), "${s.id}_front")
            if (mode == null) save(CartShells.back(s, col, px), "${s.id}_back")
            println("CART ${s.id} ${s.w}x${s.h}x${s.t}")
        }
    }
}
