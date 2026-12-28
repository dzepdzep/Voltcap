package com.shelf.launcher.ui

import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 864: at a large text size a part that places itself keeps clear of what the layouts write there (measured at 1.3 on the cloud renders, dp). */
@RunWith(RobolectricTestRunner::class)
class PartsLargeText864Test {
    private val all = listOf(HomeWidgets.PLAYER, HomeWidgets.PROGRESS, HomeWidgets.NEWS, HomeWidgets.CLIP, HomeWidgets.AWARD, HomeWidgets.ACH, HomeWidgets.DESC)
    private fun rects(l: HomeLayout, w: Float, h: Float, font: Float) = all.flatMap { p -> PartSpots.place(l, listOf(p), w, h, font).values.map { it.room } } +
        PartSpots.place(l, all, w, h, font).values.map { it.room }
    private fun clear(l: HomeLayout, w: Float, h: Float, words: androidx.compose.ui.geometry.Rect) {
        for (r in rects(l, w, h, 1.3f)) assertTrue("$l $w x $h: $r on the words at $words", !r.overlaps(words))
    }
    private fun box(l: Float, t: Float, r: Float, b: Float) = androidx.compose.ui.geometry.Rect(l, t, r, b)

    @Test fun nothingOnTheLayoutsOwnWords() {
        clear(HomeLayout.CIRCUIT, 698f, 392f, box(26f, 300f, 318f, 392f)); clear(HomeLayout.CIRCUIT, 698f, 392f, box(520f, 300f, 698f, 392f))
        clear(HomeLayout.CIRCUIT, 640f, 480f, box(26f, 382f, 640f, 480f))
        clear(HomeLayout.COVERDETAILS, 698f, 392f, box(300f, 0f, 698f, 138f)); clear(HomeLayout.COVERDETAILS, 640f, 480f, box(300f, 0f, 640f, 188f))
        clear(HomeLayout.MEMCARD, 698f, 392f, box(362f, 20f, 698f, 74f)); clear(HomeLayout.MEMCARD, 698f, 392f, box(60f, 0f, 154f, 72f))
        clear(HomeLayout.MEMCARD, 640f, 480f, box(0f, 0f, 640f, 92f))
        clear(HomeLayout.CONSOLES, 698f, 392f, box(200f, 280f, 698f, 330f)); clear(HomeLayout.CONSOLES, 640f, 480f, box(200f, 320f, 640f, 368f))
        clear(HomeLayout.CASEFLOW, 698f, 392f, box(100f, 345f, 698f, 392f))
    }

    @Test fun theUsualTextSizeKeepsItsPlaces() {
        for (l in HomeLayout.entries) for ((w, h) in listOf(698f to 392f, 640f to 480f)) assertEquals("$l", PartSpots.of(l, w, h), PartSpots.of(l, w, h, 1.1f))
    }
}
