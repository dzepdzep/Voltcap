package com.shelf.launcher.ui

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult

/** 883: how well each piece of writing in a rendered window reads on what is really drawn behind it. */
internal object TextContrast883 {
    class Finding(val text: String, val ratio: Double, val ink: Color, val ground: Color)

    fun inkOf(n: SemanticsNode): Pair<String, Color>? {
        val act = n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action ?: return null
        val out = mutableListOf<TextLayoutResult>()
        if (!act(out)) return null
        val r = out.firstOrNull() ?: return null
        val c = r.layoutInput.style.color.takeIf { it.isSpecified } ?: return null
        return r.layoutInput.text.text to c
    }

    fun ratio(a: Color, b: Color): Double {
        fun lum(c: Color) = androidx.core.graphics.ColorUtils.calculateLuminance(android.graphics.Color.argb(255, (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt()))
        val x = lum(a); val y = lum(b)
        return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05)
    }

    /** The writing in [nodes] (their root drawn as [shot]) under [min]:1. The ground is the commonest colour round the writing's box. */
    fun weak(nodes: List<SemanticsNode>, shot: Bitmap, min: Double): List<Finding> = nodes.mapNotNull { n ->
        val (text, ink) = inkOf(n) ?: return@mapNotNull null
        val b = n.boundsInWindow
        if (text.isBlank() || b.width < 2f || b.height < 2f || ink.alpha < 0.05f) return@mapNotNull null
        val l = b.left.toInt().coerceIn(0, shot.width - 1); val r = (b.right.toInt() - 1).coerceIn(l, shot.width - 1)
        val t = b.top.toInt().coerceIn(0, shot.height - 1); val m = (b.bottom.toInt() - 1).coerceIn(t, shot.height - 1)
        if (b.left >= shot.width || b.top >= shot.height) return@mapNotNull null
        val seen = HashMap<Int, Int>()
        fun see(x: Int, y: Int) { val p = shot.getPixel(x, y); val k = p and 0xFFF0F0F0.toInt(); seen[k] = (seen[k] ?: 0) + 1 }
        for (x in l..r) { see(x, t); see(x, m) }
        for (y in t..m) { see(l, y); see(r, y) }
        val g = Color(seen.maxBy { it.value }.key or 0x080808)
        val q = ratio(ink.compositeOver(g), g)
        if (q < min) Finding(text, q, ink, g) else null
    }
}
