package com.shelf.launcher.ui

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect

/**
 * 899: how well a text stands out from what is really drawn behind it - measured on the picture, not on the colours asked for: the most common shade in
 * its place is the ground, the strongest 1.5 % of its pixels the letters (thin letters never reach their full colour). WCAG's ratio, 1 to 21.
 */
internal fun drawnContrast(b: Bitmap, r: Rect): Float {
    val x0 = r.left.toInt().coerceIn(0, b.width - 1); val y0 = r.top.toInt().coerceIn(0, b.height - 1)
    val w = (r.right.toInt().coerceAtMost(b.width) - x0); val h = (r.bottom.toInt().coerceAtMost(b.height) - y0)
    if (w < 4 || h < 4) return 21f
    val px = IntArray(w * h); b.getPixels(px, 0, w, x0, y0, w, h)
    val lum = FloatArray(px.size) { i -> androidx.compose.ui.graphics.Color(px[i]).copy(alpha = 1f).let { c -> 0.2126f * lin(c.red) + 0.7152f * lin(c.green) + 0.0722f * lin(c.blue) } }
    // (the ground: the fullest of 48 even steps of perceived lightness, and its own middle)
    val step = IntArray(48); fun at(l: Float) = (Math.cbrt(l.toDouble()) * 47).toInt().coerceIn(0, 47)
    lum.forEach { step[at(it)]++ }
    val best = step.indices.maxBy { step[it] + (step.getOrElse(it - 1) { 0 } + step.getOrElse(it + 1) { 0 }) / 2 }
    val ground = lum.filter { at(it) == best }.ifEmpty { lum.toList() }.sorted().let { it[it.size / 2] }
    val k = lum.map { l -> (maxOf(l, ground) + 0.05f) / (minOf(l, ground) + 0.05f) }.sortedDescending()
    return k[(k.size * 0.015f).toInt().coerceIn(0, k.size - 1)]
}

private fun lin(c: Float) = if (c <= 0.04045f) c / 12.92f else Math.pow((c + 0.055) / 1.055, 2.4).toFloat()
