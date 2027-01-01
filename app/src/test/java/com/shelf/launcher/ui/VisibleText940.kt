package com.shelf.launcher.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull

/** 940: the words really on the screen and where their letters are (root px), clipped by everything round them (as HomeOverlap893 reads them). */
internal object VisibleText940 {
    fun of(root: SemanticsNode): List<Pair<String, Rect>> {
        val shown = ArrayList<Pair<String, Rect>>()
        fun walk(n: SemanticsNode) {
            val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
            if (!t.isNullOrBlank() && n.layoutInfo.isPlaced) {
                val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                runCatching { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out) }
                val r = out.firstOrNull(); val c = n.layoutInfo.coordinates
                if (r != null && r.lineCount > 0 && c.isAttached) {
                    val l = (0 until r.lineCount).minOf { r.getLineLeft(it) }; val e = (0 until r.lineCount).maxOf { r.getLineRight(it) }
                    val o = c.findRootCoordinates()
                    val p = listOf(Offset(l, r.getLineTop(0)), Offset(e, r.getLineBottom(r.lineCount - 1))).map { o.localPositionOf(c, it) }
                    var vis = Rect(minOf(p[0].x, p[1].x), minOf(p[0].y, p[1].y), maxOf(p[0].x, p[1].x), maxOf(p[0].y, p[1].y))
                    var q = n.layoutInfo.parentInfo
                    while (q != null) { if (q.isPlaced) vis = vis.intersect(q.coordinates.boundsInRoot()); q = q.parentInfo }
                    if (vis.width > 2f && vis.height > 2f) shown += t to vis
                }
            }
            n.children.forEach { walk(it) }
        }
        walk(root)
        return shown
    }
}
