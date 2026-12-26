package com.shelf.launcher.ui

import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/** 848 (D61): the pictures you're not on are drawn from one object that stays while you move, and changes with everything else. */
class StillCtx848Test {
    private val games = List(6) { Game("Game $it", "GBA", it, SourceType.ROM, romPath = "/r/$it.gba") }
    private val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
    private val art = emptyMap<String, com.shelf.launcher.data.GameArt>()
    private fun ctx(st: LauncherUiState) = StyleCtx(st, st.games.toList(), st.focusedIndex, art, emptyList(), actions, CardArtType.COVER, false, emptyList(), 0, "All")

    @Test fun aStepKeepsIt() {
        val a = ctx(LauncherUiState(games = games, focusedIndex = 1)); a.still = stillCtx(a, null)
        val b = ctx(LauncherUiState(games = games, focusedIndex = 2)); b.still = stillCtx(b, a.still)
        assertSame(a.still, b.still)
        assertNull("no game is the one you're on in it", b.still!!.game)
        assertSame("the game you're on takes the live one", b, b.forGame(games[2]))
        assertSame(b.still, b.forGame(games[1]))
    }

    @Test fun anythingElseChangesIt() {
        val base = LauncherUiState(games = games, focusedIndex = 1)
        val a = stillCtx(ctx(base), null)
        assertNotSame(a, stillCtx(ctx(base.copy(favorites = setOf(games[3].stableKey))), a))
        assertNotSame(a, stillCtx(ctx(base.copy(physicalMedia = mapOf(games[3].stableKey to emptyList()))), a))
        assertNotSame(a, stillCtx(ctx(base.copy(playtime = mapOf(games[3].stableKey to 5L))), a))
        assertEquals(5L, stillCtx(ctx(base.copy(playtime = mapOf(games[3].stableKey to 5L))), a).playtime(games[3]))
    }
}
