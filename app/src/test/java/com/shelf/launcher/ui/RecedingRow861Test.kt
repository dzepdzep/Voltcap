package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** 861 (owner 27 Dec: "they go to a certain point and then go bigger from there"): the Receding row only ever gets smaller. */
class RecedingRow861Test {
    /** Tall Mega Drive, wide SNES / N64, square PS1 and GBA boxes, in the order that jumped. */
    private val shapes = listOf(1f, 0.71f, 1.37f, 1.37f, 1.37f, 0.71f, 1f, 1.37f, 0.5f, 1.25f, 0.71f, 1f)
    private val bigW = 144.dp
    private val bigH = 200.dp
    private fun h(i: Int) = recedeSlotH(shapes[i.mod(shapes.size)], bigW, bigH).value
    private fun w(i: Int) = h(i) * shapes[i.mod(shapes.size)]

    @Test fun eachGameIsSmallerThanTheOneBefore() {
        for (first in shapes.indices) for (d in 1..11) {
            val before = h(first + d - 1) * Carousel.recedeScale(d - 1f)
            val here = h(first + d) * Carousel.recedeScale(d.toFloat())
            assertTrue("$first + $d: $here after $before", here < before)
        }
    }

    @Test fun coversStandSideBySideAtTheirOwnWidths() {
        for (first in shapes.indices) for (d in 1..11) {
            fun left(k: Int) = Carousel.recedeLeft(first + k, k.toFloat(), 1f) { w(it) }
            val end = left(d - 1) + w(first + d - 1) * Carousel.recedeScale(d - 1f)
            val gap = left(d) - end
            assertTrue("$first + $d: gap $gap", gap <= 0.01f && gap > -0.08f * w(first + d - 1))
        }
    }

    @Test fun theRowGlidesWithoutAJump() {
        for (i in 1..12) {
            var last = Carousel.recedeLeft(i, i.toFloat(), 1f) { w(it) }
            var pos = 0f
            while (pos < i + 0.9f) {
                pos += 0.01f
                val x = Carousel.recedeLeft(i, i - pos, 1f) { w(it) }
                assertTrue("game $i at $pos: $last -> $x", abs(last - x) < 6f)
                // (Near you a game only ever comes closer; far out one may give way a little while a wide one before it grows.)
                if (i - pos < 4f) assertTrue("game $i at $pos: $last -> $x", x < last + 0.25f)
                last = x
            }
        }
    }

    @Test fun theOneYouAreOnStandsAtTheStart() {
        for (i in 0..11) assertEquals(0f, Carousel.recedeLeft(i, 0f, 1f) { w(it) }, 0.001f)
    }
}
