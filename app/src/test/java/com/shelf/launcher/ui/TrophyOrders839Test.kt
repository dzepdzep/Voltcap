package com.shelf.launcher.ui

import com.shelf.launcher.data.Features.TrophyOrder
import com.shelf.launcher.data.RaAchievementDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 839 (owner: "can't show locked, unlocked, next"): the views every layout's achievements page steps through. */
class TrophyOrders839Test {
    private fun a(id: Int, got: Boolean, pct: Float?, points: Int? = null) =
        RaAchievementDetail(id, "T$id", null, points, null, null, if (got) "2026-11-0$id 10:00:00" else null, null, unlockPercent = pct, displayOrder = id)
    private val set = listOf(a(1, true, 90f), a(2, false, 10f), a(3, false, 60f), a(4, true, 40f))

    @Test fun lockedUnlockedNext() {
        assertEquals(listOf(2, 3), trophyOrder(set, TrophyOrder.LOCKED).map { it.id })
        assertEquals(listOf(1, 4), trophyOrder(set, TrophyOrder.UNLOCKED).map { it.id })
        assertEquals("the one most players have first", listOf(3, 2), trophyOrder(set, TrophyOrder.NEXT).map { it.id })
    }

    @Test fun onlyWhatSaysSomething() {
        assertFalse("Steam has no points", TrophyOrder.POINTS in trophyOrders(set))
        val none = set.map { it.copy(dateEarned = null) }
        assertFalse(TrophyOrder.LOCKED in trophyOrders(none)); assertTrue(TrophyOrder.NEXT in trophyOrders(none))
        assertFalse("nobody's shares known", TrophyOrder.NEXT in trophyOrders(set.map { it.copy(unlockPercent = null) }))
        assertEquals("a kept order that would leave the page empty", TrophyOrder.SET, trophyOrderFor(none, TrophyOrder.UNLOCKED))
        assertEquals(TrophyOrder.SET, trophyOrderFor(emptyList(), TrophyOrder.LOCKED))
    }

    @Test fun aStepsThroughAllAndComesBack() {
        val seen = ArrayList<TrophyOrder>(); var o = TrophyOrder.SET
        do { seen += o; o = nextTrophyOrder(set, o) } while (o != TrophyOrder.SET && seen.size < 20)
        assertEquals(trophyOrders(set), seen)
        assertEquals("locked is the first press", TrophyOrder.LOCKED, seen[1])
    }
}
