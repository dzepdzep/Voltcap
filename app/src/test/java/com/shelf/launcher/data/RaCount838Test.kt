package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Update 838 (D694): the unlocks of this session count on the game's cards at once. */
class RaCount838Test {
    private fun a(id: Int, hard: Int = 1) = RaRecentAchievement(AchievementID = id, GameID = 7, Points = 5, HardcoreMode = hard)

    @Test fun eachUnlockCounts() {
        val p = RaGameProgress(10, 100, 3, 30, 1, 10)
        val one = p.plus(listOf(a(1)))
        assertEquals(RaGameProgress(10, 100, 4, 35, 2, 15), one)
        assertEquals(6, one.plus(listOf(a(2, 0), a(3))).NumAchieved)
        assertEquals(10, p.copy(NumAchieved = 10).plus(listOf(a(4))).NumAchieved)
    }

    /** RetroAchievements' list came after the unlock: it isn't counted twice. */
    @Test fun neverTwice() {
        assertEquals(4, RaGameProgress(10, 100, 4, 40).plus(listOf(a(1)), setOf(1, 11, 12, 13)).NumAchieved)
        assertEquals(4, RaGameProgress(10, 100, 3, 30).plus(listOf(a(1)), setOf(1, 11, 12, 13)).NumAchieved)
    }
}
