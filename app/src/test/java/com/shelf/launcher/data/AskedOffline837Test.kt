package com.shelf.launcher.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.lang.reflect.Proxy

/** 837 (D662, D663): "no logo" / "no clip" is only kept when the source answered - never because the network was off. */
@RunWith(RobolectricTestRunner::class)
class AskedOffline837Test {
    private val c: Context = ApplicationProvider.getApplicationContext()

    @Test fun aClipIsNoneOnlyWhenScreenScraperSaidSo() {
        val s = VideoUrlStore(c)
        s.put("a", null, OUTCOME_OFFLINE); assertNull(s.get("a"))
        s.put("a", null, "ScreenScraper answered 430"); assertNull(s.get("a"))
        s.put("a", null, null); assertNull(s.get("a"))
        s.put("a", null, OUTCOME_UNKNOWN); assertEquals("", s.get("a"))
        s.put("b", "https://x/clip.mp4", OUTCOME_FOUND); assertEquals("https://x/clip.mp4", s.get("b"))
        // Kept by an older version: not sure, so it is asked once more.
        c.getSharedPreferences("video_urls", Context.MODE_PRIVATE).edit().putString("old", "").commit()
        assertNull(s.get("old"))
    }

    @Test fun offlineIsNotNoLogo() = runBlocking {
        val before = SgdbAuth.apiKey
        SgdbAuth.apiKey = "key"
        try {
            fun repo(answer: () -> Any?) = SteamGridDbRepository(Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SteamGridDbApi::class.java)) { _, _, _ -> answer() } as SteamGridDbApi)
            val game = Game(name = "Golden Sun", platform = "GBA", hue = 1, sourceType = SourceType.ROM, romPath = "/r/gs.gba")
            assertNull(repo { throw java.io.IOException("offline") }.fetchLogo(game))
            assertEquals("", repo { SgdbResponse<SgdbSearchResult>(success = true, data = emptyList()) }.fetchLogo(game))
        } finally { SgdbAuth.apiKey = before }
    }
}
