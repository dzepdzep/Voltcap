package com.shelf.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.DefaultAlpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest

/*
 * Update 829 (owner: "don't leave photos pixelated or blurred"). Every card's picture is read once, in one shared size (styleArtRequest:
 * half the screen's short side), so a game's art is there in the first frame of any layout. A place bigger than that stretched the
 * shared copy (soft covers and wide pictures on the layouts with one big picture); a small thumb shrank it to a tenth and skipped
 * most of its lines (jagged). SlotImage shows the shared copy first, exactly as before, and then swaps in one read at the place's
 * own size - never a blank, never a fade between the two.
 */
internal object SlotSizes {
    /** The shared copy may be stretched this much before a sharper one is read ... */
    const val STRETCH = 1.12f
    /** ... and shrunk to this much of its size before a smaller one is. */
    const val SHRINK = 0.45f

    /** The shared size in a style request's memory key ("url|style|540|trim"), or 0 when the request isn't one. Pure. */
    fun shared(key: String?): Int {
        val at = key?.lastIndexOf("|style|") ?: return 0
        return if (at < 0) 0 else key.substring(at + 7).substringBefore('|').toIntOrNull() ?: 0
    }

    /**
     * The size (px, the longer side) to read for a place that draws the shared copy ([w] x [h], read to fit [px]) at [scale]; 0 = the
     * shared copy is right. A shared copy well under [px] is the whole file: nothing sharper to read. [cap]: the most to read. Pure.
     */
    fun want(w: Float, h: Float, px: Int, scale: Float, cap: Int): Int {
        if (px <= 0 || w <= 0f || h <= 0f || !scale.isFinite() || scale <= 0f) return 0
        val need = maxOf(w, h) * scale
        if (scale > STRETCH) {
            if (maxOf(w, h) < px * 0.72f) return 0
            // (a trimmed cover is a little smaller than [px]: the file is read at the size that leaves the trimmed one big enough)
            val read = need * (px / maxOf(w, h))
            val step = BIG.firstOrNull { px * it >= read }?.let { (px * it).toInt() } ?: (px * BIG.last()).toInt()
            return minOf(step, cap).let { if (it <= px * STRETCH) 0 else it }
        }
        if (scale < SHRINK) return SMALL.firstOrNull { it >= need * (px / maxOf(w, h)) && it < px * 0.6f } ?: 0
        return 0
    }
    private val BIG = floatArrayOf(1.35f, 1.8f, 2.4f, 3.2f)
    private val SMALL = intArrayOf(48, 72, 108, 160, 240, 320)

    /** The most a picture is read at: the screen's long side, less on a small-memory device. */
    fun cap(context: android.content.Context): Int {
        val m = context.resources.displayMetrics
        return minOf(maxOf(m.widthPixels, m.heightPixels), if (com.shelf.launcher.device.MemoryBudget.small(context)) 960 else 1600)
    }

    /** The shared copies' own sizes, once seen - the next place that shows one knows at once which size it needs. */
    private val seen = android.util.LruCache<String, Size>(600)
    fun note(key: String, size: Size) { seen.put(key, size) }
    fun of(key: String): Size? = seen.get(key)

    /** [req] read at [px] instead of the shared size, the shared copy standing in while it is. */
    fun at(req: ImageRequest, key: String, shared: Int, px: Int, stand: Boolean): ImageRequest =
        req.newBuilder().size(px, px).memoryCacheKey(key.replace("|style|$shared", "|slot|$px"))
            .apply { if (stand) placeholderMemoryCacheKey(key) }.crossfade(0).build()
}

/** An AsyncImage whose [model] may be a style request (rememberStyleArtRequest): sharp at the size it is really drawn. Anything else: AsyncImage. */
@Composable
internal fun SlotImage(
    model: Any?, contentDescription: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center, alpha: Float = DefaultAlpha, colorFilter: ColorFilter? = null,
    onSuccess: ((AsyncImagePainter.State.Success) -> Unit)? = null, onError: ((AsyncImagePainter.State.Error) -> Unit)? = null
) {
    val req = model as? ImageRequest
    val key = req?.memoryCacheKey?.key
    val shared = remember(key) { SlotSizes.shared(key) }
    // (835, D607: a link that fails is remembered by every slot, not only by the layouts that asked - the layouts that draw their own
    // cards left an empty tile with no name where the others showed the console's picture. StyleCtx.cover / wide read it.)
    val link = artLinkOf(model)
    val failed: (AsyncImagePainter.State.Error) -> Unit = { st -> link?.let { StyleArtFailed.note(it) }; onError?.invoke(st) }
    if (req == null || key == null || shared == 0) {
        AsyncImage(model, contentDescription, modifier, contentScale = contentScale, alignment = alignment, alpha = alpha, colorFilter = colorFilter, onSuccess = onSuccess, onError = failed)
        return
    }
    val context = LocalContext.current
    val cap = remember(context) { SlotSizes.cap(context) }
    val place = remember { arrayOf(IntSize.Zero) } // (the place's size: read by the callbacks only)
    fun wanted(): Int {
        val s = SlotSizes.of(key) ?: return 0
        val p = place[0]
        if (p.width <= 0 || p.height <= 0) return 0
        val f = contentScale.computeScaleFactor(s, Size(p.width.toFloat(), p.height.toFloat()))
        return SlotSizes.want(s.width, s.height, shared, maxOf(f.scaleX, f.scaleY), cap)
    }
    // (another game in the same place: its size is known already - no second step when its shared copy was seen before)
    var px by remember(key, contentScale) { mutableIntStateOf(wanted()) }
    val shown = remember(req, px) {
        if (px == 0) req else {
            val inMemory = runCatching { coil.Coil.imageLoader(context).memoryCache?.get(coil.memory.MemoryCache.Key(key)) != null }.getOrDefault(false)
            SlotSizes.at(req, key, shared, px, inMemory)
        }
    }
    AsyncImage(
        shown, contentDescription,
        modifier.onSizeChanged { place[0] = it; val n = wanted(); if (n > px || (px in 1 until shared && n == 0)) px = n },
        contentScale = contentScale, alignment = alignment, alpha = alpha, colorFilter = colorFilter,
        onSuccess = { st ->
            if (px == 0) {
                val sz = st.painter.intrinsicSize
                if (sz.width > 0f && sz.height > 0f && sz.width.isFinite() && sz.height.isFinite()) { SlotSizes.note(key, sz); val n = wanted(); if (n != 0) px = n }
            }
            onSuccess?.invoke(st)
        },
        onError = failed
    )
}
