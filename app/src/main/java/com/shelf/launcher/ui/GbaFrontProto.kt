package com.shelf.launcher.ui

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface

/**
 * 780 PROTOTYPE - tests only (CartProto.fronts; never on in the app). The Game Boy Advance pak's front as the reference photos
 * show it (docs/claude/GB_GEOMETRY_PROTO_778.md, 780): no ridges across the top - an ARCHED RECESS above the label window, its
 * top a shallow arc from shoulder to shoulder, its floor stepped down into the shell; the console's name MOULDED in that recess
 * (raised letters, the same plastic, lit from above); a small debossed down-pointing TRIANGLE under the label (the insertion
 * mark). Plain sans letters - no logo typeface is copied. Millimetres on the 60 x 35 mm face:
 *  - recess: from x 3.5 to 56.5, its floor line at y 8.6 (the label window's top is 9.0), the arc's top at y 2.2 in the middle
 *    - ESTIMATED from the PD three-quarter and front photos (by eye; the arc's ends meet the window's top near the shoulders);
 *  - name: cap height 2.1 mm, centred at x 33, baseline y 7.4 - ESTIMATED (the PD photo's lettering sits right of centre);
 *  - triangle: 4.0 mm wide, 1.5 mm tall, centred under the window at y 32.3 (below its rim) - ESTIMATED.
 */
internal object GbaFrontProto {
    const val X0 = 3.5f; const val X1 = 56.5f; const val FLOOR_Y = 8.6f; const val APEX_Y = 2.2f
    const val NAME = "GAME BOY ADVANCE"
    const val NAME_CAP = 2.1f; const val NAME_X = 33f; const val NAME_Y = 7.4f
    const val TRI_W = 4.0f; const val TRI_H = 1.5f; const val TRI_Y = 32.3f

    /** The recess outline at [k] px / mm. Pure. */
    fun recess(k: Float): Path = Path().apply {
        moveTo(X0 * k, FLOOR_Y * k)
        cubicTo(X0 * k, (APEX_Y + 2.2f) * k, 16f * k, APEX_Y * k, 30f * k, APEX_Y * k)
        cubicTo(44f * k, APEX_Y * k, X1 * k, (APEX_Y + 2.2f) * k, X1 * k, FLOOR_Y * k)
        close()
    }

    fun draw(c: Canvas, k: Float, base: Int, op: Float, p: Paint) {
        val a = maxOf(op, 0.6f)
        val path = recess(k)
        // The floor: a step down, so a little darker, darkest under its top wall (the light comes from above).
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, APEX_Y * k, 0f, FLOOR_Y * k,
            withAlpha(shade(base, -0.30f), a), withAlpha(shade(base, -0.10f), a), Shader.TileMode.CLAMP)
        c.drawPath(path, p)
        p.shader = null
        // Its walls: a shadow line along the arc (the top wall faces down, away from the light), a lit line along the floor's edge.
        p.style = Paint.Style.STROKE
        p.strokeWidth = 0.45f * k
        p.color = withAlpha(shade(base, -0.5f), a)
        c.save(); c.clipRect(0f, 0f, X1 * k + k, (FLOOR_Y - 0.4f) * k); c.drawPath(path, p); c.restore()
        p.strokeWidth = 0.3f * k
        p.color = withAlpha(shade(base, 0.28f), a * 0.9f)
        c.drawLine((X0 + 1.2f) * k, (FLOOR_Y + 0.25f) * k, (X1 - 1.2f) * k, (FLOOR_Y + 0.25f) * k, p)
        p.style = Paint.Style.FILL
        // The moulded name: raised, so lit on its top edge and shaded below, in the shell's own plastic.
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            textAlign = Paint.Align.CENTER
            textSize = NAME_CAP * k / 0.72f
            letterSpacing = 0.04f
        }
        val w = tp.measureText(NAME)
        val maxW = (X1 - X0 - 12f) * k
        if (w > maxW) tp.textSize *= maxW / w
        tp.color = withAlpha(shade(base, -0.55f), a); c.drawText(NAME, NAME_X * k + 0.12f * k, NAME_Y * k + 0.16f * k, tp)
        tp.color = withAlpha(shade(base, 0.32f), a); c.drawText(NAME, NAME_X * k - 0.08f * k, NAME_Y * k - 0.12f * k, tp)
        tp.color = withAlpha(shade(base, 0.02f), a); c.drawText(NAME, NAME_X * k, NAME_Y * k, tp)
        // The insertion mark under the window: debossed (dark top edges, lit bottom).
        val cx = 30f * k; val top = TRI_Y * k; val hw = TRI_W / 2f * k; val th = TRI_H * k
        val tri = Path().apply { moveTo(cx - hw, top); lineTo(cx + hw, top); lineTo(cx, top + th); close() }
        p.color = withAlpha(shade(base, -0.22f), a); c.drawPath(tri, p)
        p.style = Paint.Style.STROKE; p.strokeWidth = 0.22f * k
        p.color = withAlpha(shade(base, -0.5f), a); c.drawLine(cx - hw, top, cx + hw, top, p)
        p.color = withAlpha(shade(base, 0.3f), a); c.drawLine(cx + hw * 0.92f, top + 0.15f * k, cx, top + th, p)
        p.style = Paint.Style.FILL
    }

    private fun shade(c: Int, f: Float): Int = CaseInside.mix(c, if (f >= 0f) 0xFFFFFFFF.toInt() else 0xFF000000.toInt(), kotlin.math.abs(f))
    private fun withAlpha(c: Int, a: Float): Int = (c and 0x00FFFFFF) or ((a.coerceIn(0f, 1f) * 255).toInt() shl 24)
}
