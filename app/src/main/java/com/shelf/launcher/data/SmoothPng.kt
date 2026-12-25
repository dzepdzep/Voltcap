package com.shelf.launcher.data

import com.shelf.launcher.ui.isHardwareConfig
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import coil.ImageLoader
import coil.decode.DecodeResult
import coil.decode.DecodeUtils
import coil.decode.Decoder
import coil.decode.ImageSource
import coil.fetch.SourceResult
import coil.request.Options
import coil.size.pxOrElse
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Update 829 (owner: "don't leave photos pixelated"): Android reads a big PNG small by keeping every 2nd / 4th / 8th pixel and
 * dropping the rest (JPEG and WebP are averaged by their own readers) - thin lines and lettering of a cover came out jagged, and
 * most SteamGridDB / ScreenScraper pictures are PNGs. A PNG that would lose pixels that way is read bigger here (whole, up to
 * [MAX_PX]) and halved down with every pixel counted. Anything read at its own size, and every other format, goes the ordinary way.
 */
internal class SmoothPng(private val source: ImageSource, private val options: Options, private val w: Int, private val h: Int, private val sample: Int) : Decoder {

    class Factory : Decoder.Factory {
        override fun create(result: SourceResult, options: Options, imageLoader: ImageLoader): Decoder? {
            val head = runCatching {
                val s = result.source.source().peek()
                if (!s.request(24)) return null
                s.readByteArray(24)
            }.getOrNull() ?: return null
            val (w, h) = pngSize(head) ?: return null
            val sample = sampleFor(w, h, options) ?: return null
            return SmoothPng(result.source, options, w, h, sample)
        }
    }

    override suspend fun decode(): DecodeResult? = gate.withPermit { runInterruptible { read() } }

    private fun read(): DecodeResult {
        val dst = target(w, h, options)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inScaled = false
            inPremultiplied = true
            inPreferredConfig = Bitmap.Config.ARGB_8888
            if (Build.VERSION.SDK_INT >= 26 && options.colorSpace != null) inPreferredColorSpace = options.colorSpace
        }
        val big = source.source().inputStream().use { BitmapFactory.decodeStream(it, null, opts) } ?: error("PNG could not be read")
        var out = shrink(big, dst.first, dst.second)
        if (Build.VERSION.SDK_INT >= 26 && options.config.isHardwareConfig()) out.copy(Bitmap.Config.HARDWARE, false)?.let { out.recycle(); out = it }
        out.density = options.context.resources.displayMetrics.densityDpi
        return DecodeResult(BitmapDrawable(options.context.resources, out), isSampled = true)
    }

    companion object {
        /** The most pixels held for a moment while one is read (4 bytes each); half of it on a small-memory handheld. */
        const val MAX_PX = 3_200_000
        private val gate = Semaphore(2)

        /** A PNG's width and height from its first 24 bytes, or null when it isn't one. Pure. */
        fun pngSize(b: ByteArray): Pair<Int, Int>? {
            if (b.size < 24 || SIGNATURE.indices.any { b[it] != SIGNATURE[it] }) return null
            fun int(at: Int) = (0..3).fold(0) { n, i -> (n shl 8) or (b[at + i].toInt() and 255) }
            val w = int(16); val h = int(20)
            return if (w in 1..20_000 && h in 1..20_000) w to h else null
        }
        private val SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

        /** How far a [w] x [h] PNG is thinned before it is halved smoothly, or null: the ordinary way loses nothing. */
        private fun sampleFor(w: Int, h: Int, o: Options): Int? {
            val dw = o.size.width.pxOrElse { return null }; val dh = o.size.height.pxOrElse { return null }
            return sampleFor(w, h, DecodeUtils.calculateInSampleSize(w, h, dw, dh, o.scale), if (com.shelf.launcher.device.MemoryBudget.small(o.context)) MAX_PX / 2 else MAX_PX)
        }

        /** [ordinary]: the thinning Android would do. The least thinning that keeps the read under [most] pixels; null when that is no better. Pure. */
        fun sampleFor(w: Int, h: Int, ordinary: Int, most: Int = MAX_PX): Int? {
            if (ordinary < 2) return null
            var s = 1
            while (w.toLong() / s * (h / s) > most) s *= 2
            return s.takeIf { it < ordinary }
        }

        private fun target(w: Int, h: Int, o: Options): Pair<Int, Int> {
            val dw = o.size.width.pxOrElse { w }; val dh = o.size.height.pxOrElse { h }
            val k = DecodeUtils.computeSizeMultiplier(w, h, dw, dh, o.scale).coerceAtMost(1.0)
            return maxOf(1, Math.round(w * k).toInt()) to maxOf(1, Math.round(h * k).toInt())
        }

        /** [src] halved while it is far bigger (each new pixel the average of four), then averaged over exactly the pixels each new one covers. */
        fun shrink(src: Bitmap, w: Int, h: Int): Bitmap {
            var b = src
            while (b.width >= w * 3 && b.height >= h * 3 && b.width % 2 == 0 && b.height % 2 == 0) {
                val n = Bitmap.createScaledBitmap(b, b.width / 2, b.height / 2, true)
                if (n !== b) b.recycle()
                b = n
            }
            if (b.width == w && b.height == h) return b
            val alpha = b.hasAlpha()
            val px = IntArray(b.width * b.height); b.getPixels(px, 0, b.width, 0, 0, b.width, b.height)
            val out = average(px, b.width, b.height, w, h)
            b.recycle()
            return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888).also { it.setHasAlpha(alpha) }
        }

        /** [px] ([sw] x [sh], ARGB) as [w] x [h]: every new pixel the average of the area it covers, see-through pixels counting for less. Pure. */
        fun average(px: IntArray, sw: Int, sh: Int, w: Int, h: Int): IntArray {
            val out = IntArray(w * h)
            val a = FloatArray(w); val r = FloatArray(w); val g = FloatArray(w); val bl = FloatArray(w)
            val kx = sw.toFloat() / w; val ky = sh.toFloat() / h; val norm = 1f / (kx * ky)
            for (y in 0 until h) {
                a.fill(0f); r.fill(0f); g.fill(0f); bl.fill(0f)
                val y0 = y * ky; val y1 = minOf((y + 1) * ky, sh.toFloat())
                var sy = y0.toInt()
                while (sy < sh && sy < y1) {
                    val wy = minOf(sy + 1f, y1) - maxOf(sy.toFloat(), y0)
                    if (wy > 0f) for (x in 0 until w) {
                        val x0 = x * kx; val x1 = minOf((x + 1) * kx, sw.toFloat())
                        var sx = x0.toInt()
                        while (sx < sw && sx < x1) {
                            val wx = minOf(sx + 1f, x1) - maxOf(sx.toFloat(), x0)
                            if (wx > 0f) {
                                val c = px[sy * sw + sx]; val k = wx * wy * (c ushr 24)
                                a[x] += k; r[x] += k * ((c shr 16) and 255); g[x] += k * ((c shr 8) and 255); bl[x] += k * (c and 255)
                            }
                            sx++
                        }
                    }
                    sy++
                }
                for (x in 0 until w) {
                    val k = a[x]
                    if (k > 0f) out[y * w + x] = (minOf(255, (k * norm + 0.5f).toInt()) shl 24) or (minOf(255, (r[x] / k + 0.5f).toInt()) shl 16) or
                        (minOf(255, (g[x] / k + 0.5f).toInt()) shl 8) or minOf(255, (bl[x] / k + 0.5f).toInt())
                }
            }
            return out
        }
    }
}
