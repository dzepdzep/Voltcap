package com.shelf.launcher.ui

import com.shelf.launcher.data.Features.UnlockLook
import com.shelf.launcher.data.RaAchievementDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** 831: the three reveals, the length of a stage with many unlocks, what a Steam row says, and where holding an R1 tile goes. */
class Unlock831Test {
    private fun ach(id: Int, points: Int? = null, percent: Float? = null, got: Boolean = true) =
        RaAchievementDetail(id, "A$id", null, points, null, null, if (got) "2026-01-01 00:00:00" else null, null, percent, id)

    @Test fun manyUnlocksDontTakeMinutes() {
        for (look in UnlockLook.values()) for (n in listOf(1, 6, 7, 40, 200)) {
            val p = unlockStagePlan(1f, 1f, n, look)
            val total = p.leadMs + n * (p.badgeMs + p.gapMs)
            assertTrue("$look $n: $total ms", total <= 12_000)
            assertTrue("$look: the sounds fall inside the badge's own time", p.impactMs + p.lockMs <= p.badgeMs)
        }
        assertEquals("one to six play as before", unlockStagePlan(1f, 1f), unlockStagePlan(1f, 1f, 6))
    }

    @Test fun everyRevealEndsStillAndStartsHidden() {
        for (look in UnlockLook.values()) {
            val end = unlockPose(look)(1f, false, 1f)
            assertEquals("$look", 0f, end.lift, 0.01f); assertEquals(1f, end.scale, 0.01f); assertEquals(0f, end.flash, 0.01f)
            assertEquals(0f, end.turn, 0.01f); assertEquals(0f, end.ring, 0.01f); assertEquals(0f, end.silhouette, 0.01f); assertEquals(1f, end.capsuleCharge, 0.01f)
            // No jump between two frames (a badge plays 1.5 s = 90 frames).
            var last = unlockPose(look)(0f, false, 1f)
            for (i in 1..90) { val q = unlockPose(look)(i / 90f, false, 1f)
                assertTrue("$look jumps at $i", kotlin.math.abs(q.lift - last.lift) < 9f && kotlin.math.abs(q.scale - last.scale) < 0.09f && kotlin.math.abs(q.turn - last.turn) < 25f); last = q }
        }
    }

    @Test fun onlyRealNewUnlocksPlay() {
        val list = listOf(ach(3), ach(1), ach(2, got = false))
        assertEquals(listOf(1, 3), momentBadges(list, setOf(1, 2, 3, 99)).map { it.id })
        assertTrue(momentBadges(list, emptySet()).isEmpty())
    }

    @Test fun rowsWithoutPoints() {
        assertEquals("5 pts", achWorth(ach(1, 5, 40f), " pts")); assertEquals("40%", achWorth(ach(-1, null, 40.4f), " pts"))
        assertEquals("<1%", achWorth(ach(-1, null, 0.3f))); assertEquals("", achWorth(ach(-1)))
        assertEquals(AchTier.GOLD, AchTier.of(ach(-1, null, 4f))); assertEquals(AchTier.SILVER, AchTier.of(ach(-1, null, 20f))); assertEquals(AchTier.BRONZE, AchTier.of(ach(-1, null, 60f)))
        assertEquals(AchTier.of(25), AchTier.of(ach(1, 25, 60f)))
    }

    /** Holding a tile opens Settings at a place that exists (a renamed or moved setting left the hold at the section's top). */
    @Test fun heldTilesGoToARealSetting() {
        for (id in R1_RULED_TILES) (r1HoldTarget(id) as? R1Target.Voltcap)?.let { t ->
            val e = t.label?.let { l -> SettingsIndex.all.firstOrNull { it.label == l } }
            if (t.label != null) { assertTrue("$id: no setting called \"${t.label}\"", e != null); assertEquals(id, t.section, e!!.section) }
            else if (t.section != null) assertTrue("$id: ${t.section}", SettingsIndex.all.any { it.section == t.section })
        }
    }
}
