package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 831: a Steam game's achievements in the shape every achievements page draws, with IDs that stay the same and never meet RA's. */
class SteamAchievements831Test {
    private fun a(id: String, order: Int, got: Boolean = false, at: Long = 0, percent: Float? = null) =
        SteamAchievements.Achievement(id, "Name $id", "", "https://cdn.example/$id.jpg", "https://cdn.example/${id}_g.jpg", got, at, percent, order)

    @Test fun keepsTheGamesOwnOrderAndUtcDates() {
        val d = SteamAchievements.asDetails(listOf(a("B", 1, got = true, at = 1_700_000_000_000), a("A", 0), a("C", 2, got = true)))
        assertEquals(listOf("Name A", "Name B", "Name C"), d.map { it.title })
        assertEquals("2023-11-14 22:13:20", d[1].dateEarned)
        assertFalse(d[0].isUnlocked); assertTrue(d[1].isUnlocked)
        assertTrue("unlocked without a date still counts", d[2].isUnlocked)
        assertTrue(d.all { it.fromSteam && it.points == null && it.description == null })
        assertEquals("https://cdn.example/A.jpg", RaBadges.url(d[0].badgeName))
    }

    @Test fun idsAreStableNegativeAndApart() {
        val names = listOf("Aa", "BB", "ACH_1", "ACH_2") // ("Aa" and "BB" have the same hash)
        val ids = SteamAchievements.detailIds(names)
        assertEquals(4, ids.values.toSet().size)
        assertTrue(ids.values.all { it < 0 })
        assertEquals(ids, SteamAchievements.detailIds(names.reversed()))
    }

    @Test fun keysAndWhoHasAny() {
        val steam = Game("Forts", "Steam", 1, SourceType.ROM, steamAppId = 410900)
        assertEquals("steam:410900", AchievementSeen.keyFor(steam)); assertTrue(steam.hasAchievements)
        val ra = Game("Ico", "PS2", 1, SourceType.ROM, romPath = "/r/i.iso", raGameId = 7)
        assertEquals("ra:7", AchievementSeen.keyFor(ra))
        val none = Game("Ico", "PS2", 1, SourceType.ROM, romPath = "/r/i.iso")
        assertNull(AchievementSeen.keyFor(none)); assertFalse(none.hasAchievements)
    }
}
