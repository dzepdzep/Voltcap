package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 879 (owner, 28 Dec: "how could we make the sides of the cases that don't have a scan more authentic"): every console's drawn side as
 * a large picture beside the present one, to put next to scans of the real ones. Off unless asked for: VOLTCAP_SIDES=1. The games'
 * fronts, logos and list.txt (id|console|region|name) are laid in build/sides879 by hand and never committed. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaseSide879RoboTest {
    @Test fun sheet() {
        assumeTrue(System.getenv("VOLTCAP_SIDES") != null)
        val ctx = org.robolectric.RuntimeEnvironment.getApplication()
        com.shelf.launcher.data.Features.init(ctx)
        val dir = File("build/sides879")
        fun pic(n: String) = File(dir, n).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }
        fun save(b: Bitmap, n: String) = java.io.FileOutputStream(File(dir, n)).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        for (l in File(dir, "list.txt").readLines()) {
            val (id, platform, region, title) = l.split("|")
            val r = CaseRegion.valueOf(region)
            val aspect = CaseCatalog.of(platform, r)?.depth ?: 0.08f
            val w = CaseSpines.width(aspect)
            val cover = pic("${id}_front.png")
            for (logo in listOf(true, false)) {
                val t0 = System.nanoTime()
                val b = CaseSpines.paint(ctx, platform, r, title, w, cover, if (logo) pic("${id}_logo.png")?.let { trimmed(it) } else null)!!
                println("SIDE $id ${b.width}x${b.height} ${(System.nanoTime() - t0) / 1_000_000} ms")
                save(b, "${id}_new${if (logo) "" else "_name"}.png")
            }
            // The present look: the console's picture from the spine pack with the name written in its box.
            val file = CustomSpines.packFiles().entries.firstOrNull { platform in it.value }?.key
            val src = BitmapFactory.decodeFile("../packs/v1/spine_$file.webp")
            val ink = if (GeneratedLabels.lum(src.getPixel(src.width / 2, src.height / 2)) > 140) androidx.compose.ui.graphics.Color(0xFF161616) else androidx.compose.ui.graphics.Color.White
            save(spineWithTitle(src, SpineTpl(0, floatArrayOf(0.0972f, 0.1646f, 0.9028f, 0.8901f), ink), title), "${id}_now.png")
        }
    }

    private fun trimmed(b: Bitmap): Bitmap {
        var l = b.width; var t = b.height; var r = 0; var e = 0
        for (y in 0 until b.height step 2) for (x in 0 until b.width step 2) if ((b.getPixel(x, y) ushr 24) > 40) { l = minOf(l, x); r = maxOf(r, x); t = minOf(t, y); e = maxOf(e, y) }
        return if (r <= l || e <= t) b else Bitmap.createBitmap(b, l, t, r - l, e - t)
    }
}
