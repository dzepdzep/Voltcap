package com.shelf.launcher.ui.spotify

import com.shelf.launcher.spotify.SpotifyErrorKind
import com.shelf.launcher.spotify.SpotifyResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 838 (D690): a Spotify list after a failed page, and past a page that has nothing to show. */
class Pager838Test {
    private val asked = ArrayList<Any?>()

    @Test fun aFailedPageIsAskedAgain() = runBlocking {
        var online = false
        val p = Pager<String> { c -> asked += c
            if (!online && c != null) SpotifyResult.Error(SpotifyErrorKind.NETWORK, "No connection") else SpotifyResult.Ok(PageResult(listOf("song after $c"), 50, c == null)) }
        p.loadMore(); p.loadMore()
        assertEquals("No connection", p.error); assertEquals(1, p.items.size)
        p.retry(); assertEquals("No connection", p.error)
        online = true
        p.retry()
        assertNull(p.error); assertEquals(listOf("song after null", "song after 50"), p.items.toList()); assertTrue(p.done)
        assertEquals(listOf(null, 50, 50, 50), asked)
    }

    @Test fun aPageOfEpisodesGoesOnToTheSongs() = runBlocking {
        val p = Pager<String> { c -> asked += c; val at = (c as? Int) ?: 0
            SpotifyResult.Ok(PageResult(if (at < 100) emptyList() else listOf("song"), at + 50, at < 100)) }
        p.loadMore()
        assertEquals(listOf("song"), p.items.toList()); assertEquals(listOf(null, 50, 100), asked)
    }
}
