package com.shelf.launcher.ui

/**
 * 812 (test only): Robolectric's native graphics on Windows has no image codecs ("Failed to create image decoder with message
 * 'unimplemented'") - every cover / hero failed to load in a local render, so a game with real art was drawn as one without and the
 * As designed / Automatic comparisons measured the fallback, not the art. On Windows this puts a Coil decoder in front that reads
 * the picture with the JVM's ImageIO and hands Android a bitmap made from its pixels (scaled down to the request's size). On Linux
 * (the cloud runs) nothing changes.
 */
internal object JvmImageDecoding {
    /** [f] as a path Coil reads as a file: on Windows "C:\\a\\b.png" parses as a URI with the scheme "c" (nothing loads) - the
     *  drive is dropped ("/a/b.png", on the working drive). Elsewhere: its absolute path. */
    fun path(f: java.io.File): String {
        val a = f.absolutePath
        return if (a.length > 2 && a[1] == ':') a.substring(2).replace('\\', '/') else a
    }

    fun install(context: android.content.Context) {
        if (!System.getProperty("os.name").orEmpty().startsWith("Windows")) return
        val base = coil.Coil.imageLoader(context)
        coil.Coil.setImageLoader(base.newBuilder().components { add(Factory()) }.build())
    }

    private class Factory : coil.decode.Decoder.Factory {
        override fun create(result: coil.fetch.SourceResult, options: coil.request.Options, imageLoader: coil.ImageLoader): coil.decode.Decoder =
            Dec(result.source, options)
    }

    private class Dec(private val source: coil.decode.ImageSource, private val options: coil.request.Options) : coil.decode.Decoder {
        override suspend fun decode(): coil.decode.DecodeResult {
            val img = source.source().inputStream().use { javax.imageio.ImageIO.read(it) } ?: error("ImageIO could not read the picture")
            val w = img.width; val h = img.height
            val px = IntArray(w * h); img.getRGB(0, 0, w, h, px, 0, w)
            var bmp = android.graphics.Bitmap.createBitmap(px, w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val tw = options.size.width.let { if (it is coil.size.Dimension.Pixels) it.px else w }
            val th = options.size.height.let { if (it is coil.size.Dimension.Pixels) it.px else h }
            val k = (if (options.scale == coil.size.Scale.FILL) maxOf(tw / w.toFloat(), th / h.toFloat()) else minOf(tw / w.toFloat(), th / h.toFloat())).coerceAtMost(1f)
            val sampled = k < 1f
            if (sampled) bmp = android.graphics.Bitmap.createScaledBitmap(bmp, maxOf(1, (w * k).toInt()), maxOf(1, (h * k).toInt()), true)
            return coil.decode.DecodeResult(android.graphics.drawable.BitmapDrawable(options.context.resources, bmp), isSampled = sampled)
        }
    }
}
