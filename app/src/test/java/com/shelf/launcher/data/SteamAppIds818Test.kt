package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** 818: a Steam game added through DroidDeck gets its Steam AppID, so its achievements can be asked for (it never had one). */
@RunWith(RobolectricTestRunner::class)
internal class SteamAppIds818Test {
    private val ctx get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    private fun game(name: String, path: String, platform: String = "Steam") = Game(name, platform, 0, SourceType.ROM, romPath = path)
    private fun shortcut(id: String, name: String = "Portal 2") = game(name, "shortcut:${GameClients.DROIDDECK}/$id")

    @Test fun aDroidDeckFileGivesItsAppId() {
        val dir = java.nio.file.Files.createTempDirectory("dd").toFile()
        try {
            val steam = File(dir, "Portal 2.droiddeck").apply { writeText("droiddeck://game/620\n") }
            val added = File(dir, "My Exe.droiddeck").apply { writeText("13835058055282163712") }
            val g = game("Portal 2", steam.path); val other = game("My Exe", added.path)
            assertNull(SteamAppIds.apply(ctx, listOf(g)).single().steamAppId)
            kotlinx.coroutines.runBlocking { SteamAppIds.resolve(ctx, listOf(g, other)) }
            val out = SteamAppIds.apply(ctx, listOf(g, other))
            assertEquals(620, out[0].steamAppId)
            assertEquals("the key (play time, art) stays the file", g.stableKey, out[0].stableKey)
            assertNull("a non-Steam game added to Steam has no AppID", out[1].steamAppId)
        } finally { dir.deleteRecursively() }
    }

    @Test fun shortcutIds() {
        assertEquals(620, SteamAppIds.fromHandover(shortcut("620")))
        assertEquals(1245620, SteamAppIds.fromHandover(shortcut("game_1245620")))
        assertEquals(620, SteamAppIds.fromHandover(shortcut("droiddeck://game/620")))
        assertEquals("64-bit: a non-Steam game", 0, SteamAppIds.fromHandover(shortcut("game_13835058055282163712")))
        assertNull("a random id says nothing", SteamAppIds.fromHandover(shortcut("5f3a-91bc-77")))
        assertNull(SteamAppIds.fromHandover(shortcut("shortcut-12")))
        for (id in listOf("12", "game_7", "30", "1245621", "8423947201187")) assertNull("$id may be a counter or a hash: the title decides", SteamAppIds.fromHandover(shortcut(id)))
    }

    @Test fun theStoreEntryMustBeTheTitle() {
        val body = """{"total":3,"items":[{"type":"app","name":"Hades II","id":1145350},{"type":"app","name":"Hades","id":1145360},{"type":"app","name":"Hades' Star","id":755800}]}"""
        assertEquals(1145360, SteamAppIds.matchStore("Hades", body))
        assertEquals(1145350, SteamAppIds.matchStore("HADES 2", body))
        assertNull(SteamAppIds.matchStore("Hade", body))
        assertNull("two games of one name: ask, never guess", SteamAppIds.matchStore("Prey",
            """{"items":[{"name":"Prey","id":480490},{"name":"PREY","id":3970}]}"""))
        assertNull(SteamAppIds.matchStore("Hades", "<html>busy</html>"))
    }

    @Test fun yoursWinsAndCanBeTakenBack() {
        val g = shortcut("620")
        kotlinx.coroutines.runBlocking { SteamAppIds.resolve(ctx, listOf(g)) }
        SteamAppIds.setByHand(ctx, g, 400)
        assertEquals(400, SteamAppIds.apply(ctx, listOf(g)).single().steamAppId)
        SteamAppIds.setByHand(ctx, g, null)
        kotlinx.coroutines.runBlocking { SteamAppIds.resolve(ctx, listOf(g)) }
        assertEquals(620, SteamAppIds.apply(ctx, listOf(g)).single().steamAppId)
    }

    @Test fun onlyHandedOverSteamGames() {
        assertTrue(SteamAppIds.wants(shortcut("620")))
        assertFalse(SteamAppIds.wants(game("Portal", "/roms/ps3/portal.iso", "PS3")))
        assertFalse(SteamAppIds.wants(Game("Portal", "Steam", 0, SourceType.STEAM, steamAppId = 400)))
    }

    @Test fun typedIds() {
        assertEquals(620, SteamAppIds.parseInput(" 620 "))
        assertEquals(620, SteamAppIds.parseInput("https://store.steampowered.com/app/620/Portal_2/"))
        assertNull(SteamAppIds.parseInput("Portal 2"))
        assertNull(SteamAppIds.parseInput("https://store.steampowered.com/"))
    }
}
