package com.shelf.launcher.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.shelf.launcher.data.Features
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * Update 847 (owner: "the name of the games and categories are sometimes hard to see because the letters are almost always white and the
 * background white or light colored"): the picture behind a home is measured once on its tiny copy, and only a bright one is darkened,
 * just as far as white letters need. A picture that is dark enough already is shown exactly as before.
 */
internal object BrightArt {
    /** How bright a picture may be on average (0 black - 1 white) before it is darkened: white letters have 4.5 : 1 on it. */
    const val MOST = 0.47f
    private val known = object : LinkedHashMap<String, Float>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Float>) = size > 400
    }

    /** How much black goes over a picture of brightness [light]. Pure. */
    fun shadeFor(light: Float): Float = if (light <= MOST) 0f else 1f - MOST / light.coerceAtMost(1f)

    /**
     * How bright [b] looks behind words: the brighter of its average and its brighter half's middle, so a white title screen with a dark
     * corner still counts as bright. Pure but for reading the picture.
     */
    fun brightness(b: Bitmap): Float {
        val step = maxOf(1, minOf(b.width, b.height) / 24)
        val v = ArrayList<Float>(1024)
        var y = step / 2
        while (y < b.height) {
            var x = step / 2
            while (x < b.width) {
                val p = b.getPixel(x, y)
                v += (0.2126f * ((p shr 16) and 255) + 0.7152f * ((p shr 8) and 255) + 0.0722f * (p and 255)) / 255f
                x += step
            }
            y += step
        }
        if (v.isEmpty()) return 0f
        v.sort()
        return maxOf(v.average().toFloat(), 0.5f * (v.average().toFloat() + v[v.size * 3 / 4]))
    }

    fun knownFor(url: String): Float? = synchronized(known) { known[url] }

    suspend fun of(context: android.content.Context, url: String): Float? {
        knownFor(url)?.let { return it }
        val drawable = coil.Coil.imageLoader(context).execute(thumbRequest(context, url)).drawable ?: return null
        val light = withContext(Dispatchers.Default) {
            runCatching {
                val b = (drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
                    ?: Bitmap.createBitmap(48, 27, Bitmap.Config.ARGB_8888).also { drawable.setBounds(0, 0, 48, 27); drawable.draw(android.graphics.Canvas(it)) }
                brightness(b)
            }.getOrNull()
        } ?: return null
        synchronized(known) { known[url] = light }
        return light
    }
}

/** The darkening over a bright background picture (call right over it). Nothing over a dark one, or when it's switched off. */
@Composable
internal fun BrightArtShade(url: String?, modifier: Modifier = Modifier,
    /** 887: the picture stands there at once when there was none before it: so does its shade (it flashed bright for ten frames first). */
    cut: Boolean = false) {
    if (!Features.brightArtShade.state.value) return
    val context = LocalContext.current
    var want by remember { mutableFloatStateOf(url?.let { BrightArt.knownFor(it) }?.let { BrightArt.shadeFor(it) } ?: 0f) }
    LaunchedEffect(url) {
        // (Until the new picture is measured the old one's shade stays: no blink between two games.)
        want = if (url == null) 0f else BrightArt.of(context, url)?.let { BrightArt.shadeFor(it) } ?: want
    }
    var before by remember { androidx.compose.runtime.mutableStateOf(url) }
    val atOnce = cut && before == null
    LaunchedEffect(url) { if (url == null) before = null else { kotlinx.coroutines.delay(300); before = url } }
    val eased by animateFloatAsState(want, if (atOnce) androidx.compose.animation.core.snap() else tween(220), label = "brightArt")
    val shade = if (atOnce) url?.let { BrightArt.knownFor(it) }?.let { BrightArt.shadeFor(it) } ?: eased else eased
    Spacer(modifier.fillMaxSize().drawBehind { if (shade > 0.004f) drawRect(Color.Black, alpha = shade) })
}
