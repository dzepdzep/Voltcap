package com.shelf.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/*
 * Update 829 (D578, owner: "don't leave photos pixelated or blurred"): a small logo drawn from a big picture. The screen's own
 * smoothing only looks at four pixels, so a 384 px logo drawn 60 px wide skipped most of its lines and came out jagged
 * (the console badges, the logos in Arctic's rail, the folders). Here each picture keeps smaller copies of itself, each half the one
 * before, and the copy nearest the drawn size is used: never shrunk to less than half, so no line is skipped.
 */
internal object SharpLevels {
    /** No copy narrower or lower than this. */
    private const val MIN_SIDE = 6
    private const val MAX_LEVELS = 6

    /** The smaller copies only (never the picture itself: it is the key, held weakly). */
    private val copies = java.util.Collections.synchronizedMap(java.util.WeakHashMap<android.graphics.Bitmap, List<ImageBitmap>>())

    /** Which copy to draw at [dw] x [dh] px a picture of [w] x [h]: 0 = the picture, n = halved n times; never smaller than drawn. Pure. */
    fun level(w: Int, h: Int, dw: Float, dh: Float, have: Int = MAX_LEVELS): Int {
        if (dw <= 0f || dh <= 0f) return 0
        var n = 0; var cw = w / 2; var ch = h / 2
        while (n < have && cw >= dw && ch >= dh && cw >= MIN_SIDE && ch >= MIN_SIDE) { n++; cw /= 2; ch /= 2 }
        return n
    }

    /** [img]'s smaller copies, made once ([ImageBitmap]s whose pixels can be read; a GPU-only picture has none). */
    fun of(img: ImageBitmap): List<ImageBitmap> {
        val src = img.asAndroidBitmap()
        copies[src]?.let { return it }
        val made = ArrayList<ImageBitmap>()
        if (!src.isHardwareBitmap()) runCatching {
            var b = src
            while (made.size < MAX_LEVELS && b.width / 2 >= MIN_SIDE && b.height / 2 >= MIN_SIDE) {
                b = android.graphics.Bitmap.createScaledBitmap(b, b.width / 2, b.height / 2, true)
                made += b.asImageBitmap()
            }
        }
        copies[src] = made
        return made
    }

    /** The copy of [img] to draw at [dw] x [dh] px. */
    fun pick(img: ImageBitmap, dw: Float, dh: Float): ImageBitmap {
        if (level(img.width, img.height, dw, dh) == 0) return img
        val c = of(img)
        val n = level(img.width, img.height, dw, dh, c.size)
        return if (n == 0) img else c[n - 1]
    }
}

/** [img] drawn from its nearest smaller copy ([SharpLevels]). */
internal class SharpPainter(private val img: ImageBitmap) : Painter() {
    private var a = 1f
    private var filter: ColorFilter? = null
    override val intrinsicSize: Size get() = Size(img.width.toFloat(), img.height.toFloat())
    override fun applyAlpha(alpha: Float): Boolean { a = alpha; return true }
    override fun applyColorFilter(colorFilter: ColorFilter?): Boolean { filter = colorFilter; return true }
    override fun DrawScope.onDraw() {
        val w = size.width.roundToInt(); val h = size.height.roundToInt()
        if (w <= 0 || h <= 0) return
        drawImage(SharpLevels.pick(img, size.width, size.height), dstSize = IntSize(w, h), alpha = a, colorFilter = filter, filterQuality = FilterQuality.Medium)
    }
}

/** An app picture (a console's logo) that stays clean however small it is drawn. */
@Composable
internal fun SharpImage(img: ImageBitmap, contentDescription: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit, colorFilter: ColorFilter? = null) =
    androidx.compose.foundation.Image(remember(img) { SharpPainter(img) }, contentDescription, modifier, contentScale = contentScale, colorFilter = colorFilter)

/** For an AsyncImage of a logo (its request with allowHardware(false)): the loaded picture through [SharpPainter]. */
internal val sharpened: (coil.compose.AsyncImagePainter.State) -> coil.compose.AsyncImagePainter.State = { s ->
    val b = ((s as? coil.compose.AsyncImagePainter.State.Success)?.result?.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
    if (b == null || b.isHardwareBitmap()) s else (s as coil.compose.AsyncImagePainter.State.Success).copy(painter = SharpPainter(b.asImageBitmap()))
}
