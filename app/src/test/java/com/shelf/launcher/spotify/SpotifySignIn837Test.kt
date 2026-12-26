package com.shelf.launcher.spotify

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections

/** 837 (D664): an old sign-in tab loaded again doesn't end the sign-in that is on; a "no" isn't shown as connected. */
@RunWith(RobolectricTestRunner::class)
class SpotifySignIn837Test {
    private fun get(url: String): String =
        (URL(url).openConnection(java.net.Proxy.NO_PROXY) as HttpURLConnection).run { connectTimeout = 5000; readTimeout = 5000; inputStream.bufferedReader().readText() }

    @Test fun onlyThisSignInEndsTheWait() {
        val seen = Collections.synchronizedList(mutableListOf<Uri>())
        val c = LoopbackCatcher("mine", "com.example.app", onRedirect = { seen += it })
        try {
            c.start()
            assertFalse("Spotify said yes" in get("${c.redirectUri}?code=1&state=old"))
            val page = get("${c.redirectUri}?code=2&state=mine")
            assertTrue(page, "Spotify said yes" in page && "package=com.example.app;" in page)
            // (the page is sent first, then the app is told - on the catcher's own thread)
            for (i in 1..200) if (seen.size < 2) Thread.sleep(25)
            assertEquals(listOf("old", "mine"), seen.map { it.getQueryParameter("state") })
        } finally { c.close() }
    }

    @Test fun aNoIsNotConnected() {
        assertTrue("isn't connected" in LoopbackCatcher.page(false, "x"))
    }
}
