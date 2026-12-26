package com.shelf.launcher.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 837 (D653): the right song's lyrics win over a synced version of another length. */
@RunWith(RobolectricTestRunner::class)
class LyricsPick837Test {
    private fun o(id: Int, seconds: Int, synced: Boolean) = JSONObject().put("id", id).put("duration", seconds).put("syncedLyrics", if (synced) "[00:01.00] la" else JSONObject.NULL)

    @Test fun lengthComesBeforeSynced() {
        assertEquals(2, LyricsRepository.bestMatch(listOf(o(1, 290, true), o(2, 201, false)), 200)?.optInt("id"))
        assertEquals(3, LyricsRepository.bestMatch(listOf(o(1, 290, true), o(2, 200, false), o(3, 204, true)), 200)?.optInt("id"))
        assertNull(LyricsRepository.bestMatch(listOf(o(1, 290, true)), 200))
        assertEquals(1, LyricsRepository.bestMatch(listOf(o(1, 290, true)), null)?.optInt("id"))
    }
}
