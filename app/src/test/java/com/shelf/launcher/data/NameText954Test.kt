package com.shelf.launcher.data

import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.quickJumpLetter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 954: sorting, the letter jumps and the searches follow one rule for a name. */
@RunWith(RobolectricTestRunner::class)
class NameText954Test {
    private val names = listOf("Zelda II", "Ōkami", "Okage", "Pokémon Emerald (Europe)", "Poker Night", "Čudo", "Crash", "The Legend of Zelda", "Mario", "Legend of Mana", "Tetris", ".hack//Infection", "1942",
        "Élan", "Echo", "ゼルダの伝説", "Đavo", "Spider-Man", "Theme Park")
    private val state = LauncherUiState(games = names.mapIndexed { i, n -> Game(n, "SNES", i, SourceType.ROM, romPath = "/r/$i.rom") })

    @Test fun accentsStandWithTheirLetter() {
        val order = state.visibleGames.map { it.name }
        assertEquals(listOf(".hack//Infection", "1942", "Crash", "Čudo", "Đavo", "Echo", "Élan", "Legend of Mana", "Mario", "Okage", "Ōkami", "Pokémon Emerald (Europe)", "Poker Night", "Spider-Man", "Tetris",
            "The Legend of Zelda", "Theme Park", "Zelda II", "ゼルダの伝説"), order)
    }

    /** Going through the letters one after the other only ever goes down the list. */
    @Test fun theLettersGoDownTheList() {
        val order = state.visibleGames.map { it.name }
        val at = ('A'..'Z').mapNotNull { l -> order.indexOfFirst { quickJumpLetter(it) == l }.takeIf { it >= 0 } }
        assertEquals(at.sorted(), at)
        // from every game the next letter's first game is further down
        for (i in order.indices) { val here = quickJumpLetter(order[i]); if (here == '#') continue
            val next = order.indices.firstOrNull { quickJumpLetter(order[it]) > here } ?: continue
            assertTrue("${order[i]} -> ${order[next]}", next > i) }
        assertEquals('T', quickJumpLetter("The Legend of Zelda")); assertEquals('O', quickJumpLetter("Ōkami")); assertEquals('D', quickJumpLetter("đavo")); assertEquals('#', quickJumpLetter("ゼルダの伝説")); assertEquals('#', quickJumpLetter(""))
    }

    @Test fun theSearchFindsWhatYouMean() {
        fun found(q: String) = state.copy(searchQuery = q).visibleGames.map { it.name }
        assertEquals(listOf("Pokémon Emerald (Europe)"), found("pokemon")); assertEquals(listOf("Pokémon Emerald (Europe)"), found("POKÉMON"))
        assertEquals(listOf("Ōkami"), found("okami")); assertEquals(listOf("Čudo"), found("cudo")); assertEquals(listOf("Spider-Man"), found("spiderman")); assertEquals(listOf("Spider-Man"), found("spider man"))
        assertEquals(listOf("ゼルダの伝説"), found("ゼルダ")); assertEquals(emptyList<String>(), found("xyz")); assertEquals(names.size, found("  ").size)
        assertFalse("three letters never run over a gap", NameText.has("Super Tennis", "rte")); assertTrue(NameText.has("Tom Clancy’s", "clancy's"))
    }

    /** Terminal's short file names: the plain letter in place of the accented one, never a gap. */
    @Test fun theTerminalKeepsTheLetters() {
        assertEquals("AGAISUBERGROSSE", com.shelf.launcher.ui.termStem("Ägäis Übergröße (Europe)")); assertEquals("CUDO", com.shelf.launcher.ui.termFileName("Čudo")); assertEquals("GAME", com.shelf.launcher.ui.termStem("ゼルダ"))
    }
}
