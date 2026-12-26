package com.shelf.launcher.data

import com.shelf.launcher.LauncherUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 848 (D24): the saved connections come in after the first frame, whole; nothing on the main thread opens their stores before it. */
class SavedConnections848Test {
    private fun saved(source: MetadataSource, igdb: Boolean = false, rawg: Boolean = false, ss: Boolean = false) =
        SavedConnections(igdb, rawg, tgdb = true, screenScraper = ss, screenScraperUser = if (ss) "me" else null,
            artSource = ArtSource.THEGAMESDB, metadataSource = source, sgdbEncrypted = false)

    @Test fun readyFollowsTheChosenSource() {
        assertTrue(saved(MetadataSource.IGDB, igdb = true).metadataReady)
        assertFalse(saved(MetadataSource.IGDB, rawg = true, ss = true).metadataReady)
        assertTrue(saved(MetadataSource.RAWG, rawg = true).metadataReady)
        assertTrue(saved(MetadataSource.SCREENSCRAPER, ss = true).metadataReady)
        assertTrue(saved(MetadataSource.COMBINED, ss = true).metadataReady)
        assertFalse(saved(MetadataSource.COMBINED).metadataReady)
        assertFalse(saved(MetadataSource.NONE, igdb = true).metadataReady)
    }

    @Test fun everythingLandsInTheState() {
        val s = saved(MetadataSource.COMBINED, igdb = true, ss = true).onto(LauncherUiState(searchQuery = "kept"))
        assertTrue(s.igdbConnected); assertFalse(s.rawgConnected); assertTrue(s.tgdbConnected); assertTrue(s.screenScraperConnected)
        assertEquals("me", s.screenScraperUsername); assertEquals(ArtSource.THEGAMESDB, s.artSource)
        assertEquals(MetadataSource.COMBINED, s.metadataSource); assertTrue(s.metadataReady); assertFalse(s.isArtKeyEncrypted)
        assertEquals("kept", s.searchQuery)
    }

    @Test fun theFirstStateOpensNoneOfTheirStores() {
        val src = java.io.File("src/main/java/com/shelf/launcher/LauncherViewModel.kt").readText()
        val first = src.substringAfter("private val _uiState = MutableStateFlow(").substringBefore("val uiState: StateFlow")
        for (store in listOf("igdbCredentialsStore", "rawgKeyStore", "tgdbKeyStore", "screenScraperStore", "metadataSourceStore", "sgdbKeyStore"))
            assertFalse("$store is opened for the first frame", first.contains(store))
        for (f in listOf("SgdbKeyStore", "TgdbKeyStore", "IgdbCredentialsStore", "MetadataSourceStore"))
            assertTrue("$f opens its store when it is first asked", java.io.File("src/main/java/com/shelf/launcher/data/$f.kt").readText().contains("by lazy"))
    }
}
