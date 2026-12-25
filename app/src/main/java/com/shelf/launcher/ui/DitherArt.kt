package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * Update 344: game art turned into a few-shade pixel picture (Pocket camera's dithered photos, Terminal's preview): the
 * picture shrunk to a handheld camera's size, its levels stretched, then ordered (Bayer 4 × 4) dithering into the
 * palette's shades, darkest first. Made off the main thread once per picture / size / palette and kept in a small cache;
 * drawn scaled up with no smoothing so every pixel stays a sharp block.
 */

internal object DitherCache {
    val cache = LruCache<String, ImageBitmap>(64)
}

private val BAYER4 = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)

/** [url]'s picture as a [w] × [h] dithered picture in [palette] (ARGB, darkest first); null until it's made. */
@Composable
internal fun rememberDithered(url: String?, w: Int, h: Int, palette: IntArray, crop: Boolean = true,
    /** 819: the app the picture is of - with no picture ([url] null) its own icon is the photo. */
    app: String? = null,
    /** 829: the game's console - with neither a picture nor an icon the photo is of the console (Missing wide artwork › Automatic). */
    platform: String? = null): ImageBitmap? {
    if (url == null && app != null) return rememberDitheredIcon(app, w, h, palette)
    if (url == null && platform != null) return rememberDitheredConsole(platform, w, h, palette)
    val src = rememberSoftBitmap(url, maxSide = max(w, h) * 3)
    val key = remember(url, w, h, palette.contentHashCode(), crop) { url?.let { "$it|$w|$h|${palette.contentHashCode()}|$crop" } }
    val cached = remember(key) { key?.let { DitherCache.cache.get(it) } }
    val out by produceKeyed(cached, key, key, src) {
        if (cached != null) { value = cached; return@produceKeyed }
        val s = src ?: run { value = null; return@produceKeyed }
        val made = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { runCatching { ditherBitmap(s, w, h, palette, crop) }.getOrNull() }
        if (made != null && key != null) DitherCache.cache.put(key, made)
        value = made
    }
    return out
}

/** 819: an app's icon as the camera's photo - whole in the middle, on the paper's lightest shade; null while it loads (or no app). */
@Composable
internal fun rememberDitheredIcon(packageName: String?, w: Int, h: Int, palette: IntArray): ImageBitmap? {
    val icon = if (packageName == null) null else rememberOwnAppIcon(packageName)
    return remember(icon, w, h, palette.contentHashCode()) {
        if (icon == null) null else runCatching {
            ditherBitmap(iconPage(icon, w, h, 0.65f), w, h, palette, true)
        }.getOrNull()
    }
}

/** 829: a console's picture (ConsoleArt; else its black logo) as the camera's photo; null while it loads, or As designed. */
@Composable
internal fun rememberDitheredConsole(platform: String, w: Int, h: Int, palette: IntArray): ImageBitmap? {
    if (!ArtFallback.automatic() || com.shelf.launcher.data.isCollectionKey(platform)) return null
    val url = com.shelf.launcher.data.ConsoleArt.model(platform)
    val context = androidx.compose.ui.platform.LocalContext.current
    val shot = if (url != null) rememberSoftBitmap(url, maxSide = max(w, h) * 3) else null
    val logo = if (url == null) remember(platform) { PlatformLogos.plain(context, platform)?.asAndroidBitmap() ?: wordPicture(com.shelf.launcher.data.ConsoleNames.short(platform)) } else null
    val src = shot ?: logo
    return remember(src, w, h, palette.contentHashCode()) {
        if (src == null) null else runCatching {
            ditherBitmap(picturePage(src, w, h, 0.9f, ink = if (shot == null) 0xFF202020.toInt() else null), w, h, palette, true)
        }.getOrNull()
    }
}

/** 829: a console with neither a picture nor a logo: its short name as one ('Switch 2' was an empty photo), a word a line. */
internal fun wordPicture(name: String): Bitmap {
    val p = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { textSize = 64f; typeface = android.graphics.Typeface.DEFAULT_BOLD; textAlign = android.graphics.Paint.Align.CENTER }
    val lines = name.trim().ifEmpty { "?" }.split(' ')
    val w = lines.maxOf { p.measureText(it) }.toInt().coerceAtLeast(64) + 16
    val made = Bitmap.createBitmap(w, 70 * lines.size + 10, Bitmap.Config.ARGB_8888)
    android.graphics.Canvas(made).apply { lines.forEachIndexed { i, l -> drawText(l, w / 2f, 58f + 70f * i, p) } }
    return made
}

/** 829: [src] whole in the middle of a white [w] x [h] page (drawn at twice that), [share] of the page; [ink] paints its shape one colour. */
internal fun picturePage(src: Bitmap, w: Int, h: Int, share: Float, ink: Int? = null): Bitmap {
    val soft = if (src.config == Bitmap.Config.ARGB_8888) src else src.copy(Bitmap.Config.ARGB_8888, false)
    val page = Bitmap.createBitmap(w * 2, h * 2, Bitmap.Config.ARGB_8888)
    val k = min(w * 2 * share / soft.width, h * 2 * share / soft.height)
    val hw = soft.width * k / 2f; val hh = soft.height * k / 2f
    val at = android.graphics.RectF(w - hw, h - hh, w + hw, h + hh)
    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
    if (ink != null) paint.colorFilter = android.graphics.PorterDuffColorFilter(ink, android.graphics.PorterDuff.Mode.SRC_IN)
    android.graphics.Canvas(page).apply { drawColor(android.graphics.Color.WHITE); drawBitmap(soft, null, at, paint) }
    return page
}

/** 819: [icon] whole in the middle of a white [w] x [h] page (drawn at twice that), [share] of its shorter side. */
internal fun iconPage(icon: ImageBitmap, w: Int, h: Int, share: Float): Bitmap {
    val src = icon.asAndroidBitmap().let { b -> if (b.config == Bitmap.Config.ARGB_8888) b else b.copy(Bitmap.Config.ARGB_8888, false) }
    val page = Bitmap.createBitmap(w * 2, h * 2, Bitmap.Config.ARGB_8888)
    val half = min(w, h) * share
    val at = android.graphics.RectF(w - half, h - half, w + half, h + half)
    android.graphics.Canvas(page).apply { drawColor(android.graphics.Color.WHITE); drawBitmap(src, null, at, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)) }
    return page
}

/** The work itself (kept free of Compose so a test can run it). */
internal fun ditherPixels(src: IntArray, w: Int, h: Int, palette: IntArray): IntArray {
    val n = w * h
    val lum = FloatArray(n)
    for (i in 0 until n) {
        val p = src[i]
        val r = (p shr 16) and 0xFF; val g = (p shr 8) and 0xFF; val b = p and 0xFF
        lum[i] = 0.299f * r + 0.587f * g + 0.114f * b
    }
    // Stretch the levels (2nd–98th percentile) so dull covers still use every shade.
    val sorted = lum.copyOf().also { it.sort() }
    val lo = sorted[(n * 0.02f).toInt().coerceIn(0, n - 1)]
    val hi = sorted[(n * 0.98f).toInt().coerceIn(0, n - 1)].let { if (it - lo < 8f) lo + 8f else it }
    val levels = palette.size
    val out = IntArray(n)
    for (y in 0 until h) for (x in 0 until w) {
        val i = y * w + x
        val v = ((lum[i] - lo) / (hi - lo)).coerceIn(0f, 1f) * (levels - 1)
        val t = (BAYER4[(y and 3) * 4 + (x and 3)] + 0.5f) / 16f - 0.5f
        val idx = (v + t).roundToInt().coerceIn(0, levels - 1)
        out[i] = palette[idx]
    }
    return out
}

private fun ditherBitmap(src: Bitmap, w: Int, h: Int, palette: IntArray, crop: Boolean): ImageBitmap {
    val scaled = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(scaled)
    canvas.drawColor(palette.last())
    val sw = src.width.toFloat(); val sh = src.height.toFloat()
    val k = if (crop) max(w / sw, h / sh) else min(w / sw, h / sh)
    val dw = sw * k; val dh = sh * k
    val left = (w - dw) / 2f; val top = (h - dh) / 2f
    val paint = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(src, null, android.graphics.RectF(left, top, left + dw, top + dh), paint)
    val px = IntArray(w * h)
    scaled.getPixels(px, 0, w, 0, 0, w, h)
    val out = ditherPixels(px, w, h, palette)
    scaled.setPixels(out, 0, w, 0, 0, w, h)
    return scaled.asImageBitmap()
}
