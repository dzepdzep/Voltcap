package com.shelf.launcher.ui

import com.shelf.launcher.data.Features
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 824 (D557): the hand-over of a short endless row ([onceFade]) - each game counts as one the whole way, and nothing jumps. */
class OnceGlide824Test {
    @Test fun eachGameAddsUpToOneAllTheWay() {
        for (n in 2..9) for (before in 0 until n) {
            var last = mutableMapOf<Int, Float>()
            for (step in 0..(4 * n * 20)) {
                val pos = -2f * n + step / 20f
                for (g in 0 until n) {
                    var sum = 0f
                    for (v in -4 * n..4 * n) if (v.mod(n) == g) sum += onceFade(v - pos, n, before)
                    assertEquals("n=$n before=$before pos=$pos game $g", 1f, sum, 0.001f)
                }
                val now = (-4 * n..4 * n).associateWith { onceFade(it - pos, n, before) }.toMutableMap()
                if (step > 0) for ((v, a) in now) assertTrue("n=$n before=$before pos=$pos place $v jumped", kotlin.math.abs(a - last.getValue(v)) <= 0.0501f)
                last = now
            }
        }
    }
    @Test fun settledItIsDrawnOnce() {
        val was = Features.endlessFill.value
        try {
            Features.endlessFill.value = false
            for (n in 1..9) for (before in 0 until n) for (off in -12..12)
                assertEquals("n=$n before=$before off=$off", if (drawnOnce(off, n, before)) 1f else 0f, onceFade(off.toFloat(), n, before), 0f)
        } finally { Features.endlessFill.value = was }
    }
    @Test fun openStartNeverFadesTheLeavingGame() {
        assertEquals(1f, onceFade(-0.7f, 2, 0, startOpen = true), 0f)
        assertEquals(0.3f, onceFade(-0.7f, 2, 0), 0.001f)
        assertEquals(0.7f, onceFade(1.3f, 2, 0, startOpen = true), 0.001f)
    }
}
