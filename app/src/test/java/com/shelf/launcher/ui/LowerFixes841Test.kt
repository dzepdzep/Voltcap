package com.shelf.launcher.ui

import com.shelf.launcher.data.RaAchievementDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 841: the pure halves of the lower screen's fixes (D621 - D624) and the Settings search entries. */
class LowerFixes841Test {
    @Test fun theSizeIsTheGamesOwnFile() {
        val dir = File("build/size841").apply { mkdirs() }
        val rom = File(dir, "game.sfc").apply { writeBytes(ByteArray(5000)) }
        assertEquals(5000L, lowerFileSize(rom))
        // a folder's own entry and a sheet that names the disc files are not the game's size: no line instead of "4 KB"
        assertEquals(0L, lowerFileSize(dir))
        for (e in listOf("cue", "M3U", "gdi", "ccd", "mds")) assertEquals(e, 0L, lowerFileSize(File(dir, "disc.$e").apply { writeBytes(ByteArray(90)) }))
        assertEquals(0L, lowerFileSize(File(dir, "gone.iso")))
        dir.deleteRecursively()
    }

    @Test fun theWords() {
        fun a(points: Int?) = RaAchievementDetail(1, "A", "", points, null, null, null, null)
        assertEquals("10 pts", lowerPoints(a(10), "pts")); assertEquals("", lowerPoints(a(null), "pts")); assertEquals("", lowerPoints(a(0), "points"))
        assertEquals("Not signed in", lowerAccounts(null, false)); assertEquals("Steam: connected", lowerAccounts(null, true))
        assertEquals("RetroAchievements: me", lowerAccounts("me", false)); assertEquals("RetroAchievements: me, Steam", lowerAccounts("me", true))
        assertEquals("Loading the achievements", lowerNoAchievements(3 to 40, true)); assertTrue("Achievements opens it" in lowerNoAchievements(3 to 40, false))
        assertEquals("No achievements are known for this game.", lowerNoAchievements(null, false))
    }

    @Test fun theLowerScreensSwitchesAreFoundInSettings() {
        for (p in LowerPart.entries) assertTrue(p.label, SettingsIndex.all.any { it.label.startsWith(p.label) && it.section == "Screens" })
    }
}
