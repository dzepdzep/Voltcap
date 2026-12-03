package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * 813: Peanuts Native's `.nutshell` frontend entries (peanuts/docs/LAUNCHERS.md "Frontend folder", read 3 Dec 2026) -
 * `<game name> [<title ID>].nutshell`, two lines `Peanuts Native <application ID>` / the title ID, launched by its path in the
 * extra `game`. Listed as games of their console, never a second record of a game whose dump / .nup is in the library, and
 * opened by the app that wrote them.
 */
class NutshellEntries813Test {
    @get:Rule val tmp = TemporaryFolder()
    private fun entry(dir: File, name: String, app: String = NativeRuntimes.PEANUTS_PACKAGE, id: String = "0100F43008C44000") =
        File(dir, name).apply { parentFile.mkdirs(); writeText("Peanuts Native $app\n$id\n") }

    @Test fun titleIdsAndTheEntrysOwnApp() {
        assertEquals("0100F43008C44000", NativeRuntimes.titleIdIn("Pokémon Legends Z-A [0100F43008C44000].nutshell"))
        assertEquals("0100F43008C44000", NativeRuntimes.titleIdIn("Game [0100f43008c44000][v0].nsp"))
        assertNull(NativeRuntimes.titleIdIn("Game (USA).nsp"))
        // a renamed entry: its text's second line ("starts the game even when someone renamed the file")
        assertEquals("01007EF00011E000", NativeRuntimes.nutshellTitleId("renamed.nutshell", "Peanuts Native ${NativeRuntimes.PEANUTS_PACKAGE}\n01007EF00011E000\n"))
        assertNull(NativeRuntimes.nutshellTitleId("renamed.nutshell", "something else\nnot an id"))
        assertEquals(NativeRuntimes.PEANUTS_PACKAGE, NativeRuntimes.nutshellApp("Peanuts Native dev.nxnative.android.peanuts\n0100F43008C44000"))
        assertEquals(NativeRuntimes.BANANA_PACKAGE, NativeRuntimes.nutshellApp("﻿Peanuts Native dev.bananative.android\r\nX"))
        assertNull(NativeRuntimes.nutshellApp("Some other app\n0100F43008C44000"))
        assertEquals("Switch", NativeRuntimes.nutshellPlatform("Peanuts Native dev.nxnative.android.peanuts\nX"))
        assertEquals("Switch2", NativeRuntimes.nutshellPlatform("Peanuts Native dev.bananative.android\nX"))
        assertNull(NativeRuntimes.nutshellPlatform("not an entry"))
        assertEquals("0100F43008C44000", NativeRuntimes.baseTitleId("0100F43008C44800")) // its update
        assertEquals("0100F43008C45001", NativeRuntimes.baseTitleId("0100F43008C45001")) // a DLC stays
    }

    @Test fun anEntryRepeatingAFileOfTheScanIsLeftOut() {
        val d = NativeRuntimes.nutshellDuplicates(listOf(
            "/r/switch/Game [0100F43008C44000][v0].nsp" to "0100F43008C44000",
            "/r/peanuts/Game [0100F43008C44000].nutshell" to "0100F43008C44000",   // same game, another folder
            "/r/switch/Upd [0100AAAA0000B800].nsp" to "0100AAAA0000B800",           // an update's file
            "/r/peanuts/Upd Game [0100AAAA0000B000].nutshell" to "0100AAAA0000B000",// its base game's entry
            "/r/peanuts/Only Here [0100CCCC0000C000].nutshell" to "0100CCCC0000C000",
            "/r/other/Only Here copy [0100CCCC0000C000].nutshell" to "0100CCCC0000C000", // a second entry of one game
            "/r/peanuts/No id.nutshell" to null
        ))
        assertEquals(setOf("/r/peanuts/Game [0100F43008C44000].nutshell", "/r/peanuts/Upd Game [0100AAAA0000B000].nutshell",
            "/r/other/Only Here copy [0100CCCC0000C000].nutshell"), d.keys)
        assertEquals("/r/switch/Game [0100F43008C44000][v0].nsp", d["/r/peanuts/Game [0100F43008C44000].nutshell"])
    }

    @Test fun entriesAreGamesOfTheirConsoleAndNeverASecondRecord() {
        val roms = File(tmp.root, "ROMs").apply { mkdirs() }
        File(roms, "switch/Kept Game [0100F43008C44000][v0].nsp").apply { parentFile.mkdirs(); writeText("k") }
        File(roms, "Switch2/Kart.xci").apply { parentFile.mkdirs(); writeText("x") }
        val before = RomScanner.scanAll(listOf(roms.path), false).games
        // Peanuts' entries: one for the game whose dump is listed (in the dump's folder and in its own folder), one for a game
        // only Peanuts has; Banana's in a folder that says nothing - its first line makes it a Switch 2 game
        entry(File(roms, "switch"), "Kept Game [0100F43008C44000].nutshell")
        entry(File(roms, "peanutsnative"), "Kept Game [0100F43008C44000].nutshell")
        entry(File(roms, "peanutsnative"), "Only In Peanuts [0100CCCC0000C000].nutshell", id = "0100CCCC0000C000")
        entry(File(roms, "Frontend"), "Banana Game [0400AAAA0000A000].nutshell", app = NativeRuntimes.BANANA_PACKAGE, id = "0400AAAA0000A000")
        val scan = RomScanner.scanAll(listOf(roms.path), false)
        val after = scan.games
        // the games that were there keep their record
        before.forEach { g -> assertTrue(g.name, after.any { it.romPath == g.romPath && it.platform == g.platform && it.stableKey == g.stableKey }) }
        // the kept game once - its entries are reported as duplicates
        assertEquals(0, after.count { it.romPath!!.contains("Kept Game [0100F43008C44000].nutshell") })
        assertEquals(1, after.count { it.romPath!!.contains("Kept Game") })
        assertTrue(scan.duplicates.count { it.skipped.endsWith("Kept Game [0100F43008C44000].nutshell") } == 2)
        // a game only Peanuts has: listed under Switch; Banana's entry under Switch 2 - no new console
        assertEquals("Switch", after.single { it.romPath!!.endsWith("Only In Peanuts [0100CCCC0000C000].nutshell") }.platform)
        assertEquals("Switch2", after.single { it.romPath!!.endsWith("Banana Game [0400AAAA0000A000].nutshell") }.platform)
        assertEquals(setOf("Switch", "Switch2"), after.map { it.platform }.toSet())
    }

    @Test fun anEntryOpensInTheAppThatWroteIt() {
        val peanuts = NativeRuntimes.nutshellConfig("Switch", NativeRuntimes.PEANUTS_PACKAGE)
        assertEquals(NativeRuntimes.PEANUTS_PACKAGE, peanuts.packageName)
        assertEquals(NativeRuntimes.PEANUTS_ACTIVITY, peanuts.activityClassName)
        assertEquals(NativeRuntimes.GAME_EXTRA, peanuts.romExtraKey)
        assertEquals(RomFormat.FILE_PATH, peanuts.romFormat)
        assertEquals(LaunchMode.EXPLICIT_INTENT, peanuts.mode)
        val banana = NativeRuntimes.nutshellConfig("Switch2", NativeRuntimes.BANANA_PACKAGE)
        assertEquals(NativeRuntimes.BANANA_ACTIVITY, banana.activityClassName)
        // another build of the same app: its package with Peanuts' fixed alias
        val test = NativeRuntimes.nutshellConfig("Switch", "dev.nxnative.android")
        assertEquals("dev.nxnative.android", test.packageName)
        assertEquals(NativeRuntimes.PEANUTS_ACTIVITY, test.activityClassName)
        assertEquals(NativeRuntimes.PEANUTS_PACKAGE, NativeRuntimes.nutshellConfig("Switch", null).packageName)
        // an entry is opened as it is; it counts as compatible with the native runtimes
        val e = entry(tmp.root, "G [0100F43008C44000].nutshell")
        assertEquals(e.path, NativeRuntimes.romFor(NativeRuntimes.PEANUTS_PACKAGE, e.path))
        assertTrue(NativeRuntimes.compatible(e.path))
        assertTrue(NativeRuntimes.isNutshell(e.path))
        assertFalse(NativeRuntimes.isNutshell("/r/a.nsp"))
        val gl = listOf("src/main/java/com/shelf/launcher/data/GameLauncher.kt", "app/src/main/java/com/shelf/launcher/data/GameLauncher.kt")
            .map { File(it) }.first { it.exists() }.readText()
        assertTrue(gl.contains("if (!nutshellRouted && NativeRuntimes.isNutshell(game.romPath))"))
    }

    @Test fun readinessComesFromTheFilesOnly() {
        val dir = File(tmp.root, "switch").apply { mkdirs() }
        val nsp = File(dir, "Game.nsp").apply { writeText("d") }
        assertEquals(NativeRuntimes.Readiness.PREPARE, NativeRuntimes.readiness(nsp.path))
        File(dir, "Game.nup").writeText("u")
        assertEquals(NativeRuntimes.Readiness.OPENS, NativeRuntimes.readiness(nsp.path))
        assertEquals(NativeRuntimes.Readiness.OPENS, NativeRuntimes.readiness(File(dir, "Game.nup").path))
        assertEquals(NativeRuntimes.Readiness.OWN_ENTRY, NativeRuntimes.readiness(entry(dir, "G [0100F43008C44000].nutshell").path))
        assertNull(NativeRuntimes.readinessNote(NativeRuntimes.Readiness.OPENS, "Peanuts Native"))
        assertTrue(NativeRuntimes.readinessNote(NativeRuntimes.Readiness.PREPARE, "Peanuts Native")!!.contains("prepare"))
        assertTrue(NativeRuntimes.readinessNote(NativeRuntimes.Readiness.OWN_ENTRY, "Banana Native")!!.contains("always opens in Banana Native"))
    }
}
