package com.shelf.launcher.data

import com.shelf.launcher.data.CloudSync.LauncherData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 837 (D644, D647, D650, D651): what the player does while a sync runs stays; an emptied save asks; Drive's refusals in words. */
class Sync837Test {
    private val before = LauncherData(favorites = setOf("a", "b"), recent = mapOf("a" to 5L), artOverrides = mapOf("a" to "{old}"), playtime = mapOf("a" to 10L))
    /** Drive's side added c and took b away; a's cover is new there. */
    private val synced = LauncherData(favorites = setOf("a", "c"), recent = mapOf("a" to 5L, "c" to 9L), artOverrides = mapOf("a" to "{theirs}"), playtime = mapOf("a" to 40L))

    @Test fun nothingDoneMeanwhileIsJustTheSync() = assertEquals(synced, CloudSync.withLateChanges(before, before.copy(devices = mapOf("me" to "{}")), synced))

    @Test fun aStarSetDuringTheSyncStays() {
        val now = before.copy(favorites = setOf("b", "d"), recent = mapOf("a" to 5L, "d" to 12L), artOverrides = mapOf("a" to "{old}", "d" to "{mine}"))
        val out = CloudSync.withLateChanges(before, now, synced)
        assertEquals("d starred, a unstarred here; c from Drive, b taken away there", setOf("c", "d"), out.favorites)
        assertEquals(mapOf("a" to 5L, "c" to 9L, "d" to 12L), out.recent)
        assertEquals(mapOf("a" to "{theirs}", "d" to "{mine}"), out.artOverrides)
        assertEquals("play time isn't counted twice", synced.playtime, out.playtime)
    }

    @Test fun anEmptiedSaveIsNotSentOrFetchedUnasked() {
        val empty = "d41d8cd98f00b204e9800998ecf8427e"
        assertTrue(CloudSync.emptied(empty, "abc")); assertTrue(CloudSync.emptied("abc", empty))
        assertFalse(CloudSync.emptied("abc", "def")); assertFalse(CloudSync.emptied(empty, empty))
    }

    @Test fun drivesRefusalsAreWords() {
        assertTrue("full" in driveRefused(403, """{"error":{"errors":[{"reason":"storageQuotaExceeded"}]}}"""))
        for (c in listOf(400, 403, 404, 410, 429, 503)) { val t = driveRefused(c, "{ \"error\": 1 }"); assertTrue(t, "$c" in t && "{" !in t && t == Exception(t).plain()) }
    }

    @Test fun aKeyThatCantBeTriedIsNotAWrongKey() {
        assertTrue("connection" in keyProblem(java.net.UnknownHostException("x")))
        val refused = retrofit2.HttpException(retrofit2.Response.error<Any>(401, okhttp3.ResponseBody.create(null, "")))
        assertTrue("key" in keyProblem(refused))
    }
}
