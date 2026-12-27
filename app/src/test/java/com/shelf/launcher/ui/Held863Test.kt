package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.runtime.BroadcastFrameClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 863 (D760, Flip 2, a button held): a row whose glide starts again with every step must still move, on slow frames too. */
class Held863Test {
    /** Every [frameMs] a frame and a step: the effect of the last step ends, the next starts (as a LaunchedEffect does). Returns the most it was behind, once going. */
    private fun behind(frameMs: Long, dir: Int, glide: suspend Animatable<Float, AnimationVector1D>.(Float) -> Unit): Float {
        val clock = BroadcastFrameClock()
        val scope = CoroutineScope(Dispatchers.Unconfined + clock + Job())
        val pos = Animatable(100f)
        var job: Job? = null
        var t = 1_000_000_000L
        var most = 0f
        for (n in 1..40) {
            job?.cancel()
            val to = 100f + dir * n
            job = scope.launch { pos.glide(to) }
            t += frameMs * 1_000_000; clock.sendFrame(t)
            if (n > 5) most = maxOf(most, kotlin.math.abs(to - pos.value))
        }
        repeat(200) { t += 16_000_000L; clock.sendFrame(t) }
        assertEquals("it ends where it was sent", 100f + dir * 40, pos.value, 0.001f)
        return most
    }

    @Test fun aRowKeepsUpWithAHeldButton() {
        for (dir in listOf(-1, 1)) {
            assertTrue("as it was, it stood still", behind(50, dir) { animateTo(it, spring(1f, HELD_PULL, GLIDE_THERE)) } > 20f)
            val edge = behind(50, dir) { glideOn(it, spring(1f, HELD_EDGE, GLIDE_THERE)) }
            assertTrue("a row with its game at the edge: $edge", edge < 0.6f)
            val row = behind(50, dir) { glideOn(it, spring(1f, HELD_PULL, GLIDE_THERE)) }
            assertTrue("the others: $row", row < 1.2f)
        }
    }
}
