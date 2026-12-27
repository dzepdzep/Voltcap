package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/** 852 (D754): another RetroAchievements account: the old one's data is gone at once, without the file being read on the spot; Steam's lists stay (839). */
@RunWith(RobolectricTestRunner::class)
class RaDrop852RoboTest {
    @Test fun theOldAccountIsGoneAtOnceAndForGood() {
        val app = RuntimeEnvironment.getApplication(); val c = RaDataCache(app); c.clear()
        c.update { RaDataCache.Saved(details = mapOf("ra" to emptyList(), "steam" to emptyList()), detailsMeta = mapOf("ra" to RaDataCache.DetailsMeta(5, 1L), "steam" to RaDataCache.DetailsMeta(-7, 1L)), completion = emptyList()) }
        assertEquals(setOf("ra", "steam"), c.load().details!!.keys)
        c.dropAccount(); assertEquals(setOf("steam"), c.load().details!!.keys); assertNull(c.load().completion)
        // The new account's first answer comes in before the file was written.
        c.update { it.copy(details = it.details.orEmpty() + ("new" to emptyList()), detailsMeta = it.detailsMeta.orEmpty() + ("new" to RaDataCache.DetailsMeta(9, 2L))) }
        c.update { it }
        assertEquals(setOf("steam", "new"), c.load().details!!.keys); assertEquals(setOf("steam", "new"), RaDataCache(app).load().details!!.keys)
        c.clear()
    }
}
