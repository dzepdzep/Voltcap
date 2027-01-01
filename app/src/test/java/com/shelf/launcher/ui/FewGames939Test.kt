package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 939: Pocket camera's album beside the game you're on: no photo twice, however few games there are. */
class FewGames939Test {
    private fun album(focus: Int, n: Int, loop: Boolean) = ((-4..-1) + (1..4)).map { albumPlace(focus + it, focus, n, loop) }

    @Test fun noPhotoIsThereTwice() {
        for (n in 1..14) for (focus in 0 until n) for (loop in listOf(true, false)) {
            val shown = album(focus, n, loop).filter { it >= 0 }
            assertEquals("$n games on $focus loop=$loop: $shown", shown.distinct(), shown)
            assertTrue("$n games on $focus loop=$loop: $shown", shown.all { it in 0 until n && it != focus })
            if (loop) assertEquals("$n games on $focus: every game that fits", minOf(8, n - 1), shown.size)
        }
    }

    @Test fun manyGamesStandAsBefore() {
        assertEquals(listOf(16, 17, 18, 19, 1, 2, 3, 4), album(0, 20, true))
        assertEquals(listOf(-1, -1, -1, -1, 1, 2, 3, 4), album(0, 20, false))
    }

    @Test fun theSecondScreenOffersNoGameTwice() {
        for (n in 1..9) {
            val keys = List(n) { "g$it" }
            for (played in 0..n) for (stars in listOf(emptySet(), setOf("g0"), keys.toSet())) for (roll in 0..3) {
                val last = keys.take(played).withIndex().associate { (i, k) -> k to 1_000L + i }
                val got = lowerPicks(keys, 0, last, stars) { k -> roll % k }.map { it.second }
                assertEquals("$n games, $played played: $got", got.distinct(), got)
                assertTrue("never the one you're on: $got", 0 !in got)
                if (n > 1) assertTrue("something to offer", got.isNotEmpty())
            }
        }
    }
}
