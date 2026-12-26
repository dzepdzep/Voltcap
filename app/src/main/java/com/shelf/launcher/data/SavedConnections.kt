package com.shelf.launcher.data

import com.shelf.launcher.LauncherUiState

/** 848 (D24): the saved art and details connections, read from their encrypted stores in the background at start. */
internal data class SavedConnections(
    val igdb: Boolean, val rawg: Boolean, val tgdb: Boolean, val screenScraper: Boolean, val screenScraperUser: String?,
    val artSource: ArtSource, val metadataSource: MetadataSource, val sgdbEncrypted: Boolean
) {
    /** The chosen details source has what it needs. */
    val metadataReady: Boolean get() = when (metadataSource) {
        MetadataSource.IGDB -> igdb
        MetadataSource.SCREENSCRAPER -> screenScraper
        MetadataSource.RAWG -> rawg
        MetadataSource.COMBINED -> igdb || rawg || screenScraper
        MetadataSource.NONE -> false
    }

    fun onto(s: LauncherUiState): LauncherUiState = s.copy(
        igdbConnected = igdb, rawgConnected = rawg, tgdbConnected = tgdb, screenScraperConnected = screenScraper,
        screenScraperUsername = screenScraperUser, artSource = artSource, metadataSource = metadataSource,
        metadataReady = metadataReady, isArtKeyEncrypted = sgdbEncrypted
    )
}
