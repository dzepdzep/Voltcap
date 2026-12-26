package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

/** Update 838 (D693): the consoles RetroAchievements has that were never looked up, and folders with ES-DE's own names. */
class RaConsoles838Test {
    private fun md5(b: ByteArray) = MessageDigest.getInstance("MD5").digest(b).joinToString("") { "%02x".format(it) }
    private fun rom(ext: String, bytes: ByteArray) = File.createTempFile("ra838", ".$ext").apply { deleteOnExit(); writeBytes(bytes) }
    private fun hash(f: File, p: String) = (RaHasher.hash(f.path, p) as? RaHasher.Result.Hashed)?.md5

    @Test fun everyConsoleIsLookedUp() {
        assertEquals(listOf("Game Gear"), RaMatchStore.raConsolesFor("GameGear"))
        assertEquals(listOf("Atari Lynx"), RaMatchStore.raConsolesFor("atarilynx"))
        assertEquals(RaMatchStore.raConsolesFor("WonderSwan"), RaMatchStore.raConsolesFor("wonderswancolor"))
        assertEquals(RaMatchStore.raConsolesFor("NeoGeoPocket"), RaMatchStore.raConsolesFor("ngpc"))
        assertEquals(RaMatchStore.raConsolesFor("Genesis"), RaMatchStore.raConsolesFor("MegaDrive"))
        assertEquals(emptyList<String>(), RaMatchStore.raConsolesFor("Switch"))
        for (p in listOf("NES", "SNES", "GBA", "PS1", "Arcade")) assertEquals(p, listOf(RaMatchStore.PLATFORM_TO_RA_CONSOLE[p]), RaMatchStore.raConsolesFor(p))
    }

    @Test fun disksAndCdsHaveTheirOwnList() {
        assertEquals(listOf("NES/Famicom"), RaMatchStore.raConsolesFor("NES", listOf("/r/a.nes")))
        assertEquals(listOf("NES/Famicom", "Famicom Disk System"), RaMatchStore.raConsolesFor("NES", listOf("/r/a.nes", "/r/b.fds")))
        assertEquals(listOf("PC Engine/TurboGrafx-16", "PC Engine CD/TurboGrafx-CD"), RaMatchStore.raConsolesFor("PCEngine", listOf("/r/a.chd")))
        assertTrue(RaMatchStore.sameRaName("Magnavox Odyssey 2", "magnavox odyssey2"))
    }

    @Test fun romsAreHashedTheirWay() {
        val body = ByteArray(4096) { (it * 7).toByte() }
        assertEquals(md5(body), hash(rom("gg", body), "GameGear"))
        assertEquals(md5(body), hash(rom("lnx", "LYNX\u0000".toByteArray() + ByteArray(59) + body), "atarilynx"))
        assertEquals(md5(body), hash(rom("a78", byteArrayOf(1) + "ATARI7800".toByteArray() + ByteArray(118) + body), "Atari7800"))
        assertEquals(md5(body), hash(rom("wsc", body), "wonderswancolor"))
        // A CD in a PC Engine folder is no cartridge: a hash of the whole file would never be known.
        assertTrue(RaHasher.hash(rom("chd", body).path, "PCEngine") is RaHasher.Result.Unsupported)
    }

    @Test fun es_deFoldersGetTheirEmulators() {
        assertTrue(CoreRegistry.coresFor("wonderswancolor").any { it.id == "mednafen_wswan" })
        assertTrue(CoreRegistry.coresFor("ngpc").any { it.id == "mednafen_ngp" })
        assertTrue(CoreRegistry.coresFor("atarilynx").any { it.id == "handy" })
        assertTrue(EmulatorRegistry.suggestionsFor("wonderswancolor").any { it.packageName == "com.explusalpha.SwanEmu" })
        assertEquals(emptyList<LibretroCore>(), CoreRegistry.coresFor("Nothing at all"))
    }

    @Test fun colourGamesAskForTheirOwnSystem() {
        fun g(p: String, f: String) = Game("G", p, 1, SourceType.ROM, romPath = "/r/$f")
        assertEquals(46, ScreenScraperRepository.systemId(g("WonderSwan", "a.wsc"))); assertEquals(45, ScreenScraperRepository.systemId(g("WonderSwan", "a.ws")))
        assertEquals(46, ScreenScraperRepository.systemId(g("wonderswancolor", "a.zip"))); assertEquals(28, ScreenScraperRepository.systemId(g("atarilynx", "a.zip")))
        assertEquals(null, ScreenScraperRepository.systemId(g("Ports", "a.sh")))
    }
}
