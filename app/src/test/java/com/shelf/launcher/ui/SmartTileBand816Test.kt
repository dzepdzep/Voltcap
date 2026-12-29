package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 816 (owner 3 Dec): landscape covers stay (nearly) whole in small square tiles, in a band that spends the same 16 % crop budget a
 * fill may - not cropped to a third, not shrunk to their bare fit.
 */
class SmartTileBand816Test {
    private fun src(name: String) = listOf(File("src/main/java/com/shelf/launcher/ui/$name"), File("app/src/main/java/com/shelf/launcher/ui/$name"))
        .first { it.exists() }.readText()

    @Test fun aLandscapeCoverInASquareTileIsAFullWidthBandLargerThanItsFit() {
        val band = SmartFill.tileBand(16f / 9f, 1f)
        assertEquals(16f / 9f * 0.84f, band, 0.001f)
        val heightShare = 1f / band
        assertTrue("taller than the bare fit (56 %): $heightShare", heightShare > 0.66f && heightShare < 0.68f)
        // the band is cut by the budget only, never more
        assertTrue(SmartFill.cropLoss(16f / 9f, band) <= SmartFill.MAX_CROP + 0.0001f)
    }

    @Test fun aPortraitCoverInASquareTileIsAFullHeightBand() {
        val band = SmartFill.tileBand(2f / 3f, 1f)
        assertEquals(2f / 3f / 0.84f, band, 0.001f)
        assertTrue(band < 1f)
    }

    @Test fun theBandNeverOutgrowsTheTile() {
        assertEquals(1f, SmartFill.tileBand(1.1f, 1f), 0.0001f) // a near-square picture: the band is the tile (the fill rule crops it anyway)
        assertEquals(1f, SmartFill.tileBand(0.9f, 1f), 0.0001f)
        assertEquals(1f, SmartFill.tileBand(Float.NaN, 1f), 0.0001f) // unknown shape: the room
    }

    @Test fun onlyTheHomeTilesUseTheBand_popupsKeepTheirWholePicture() {
        assertTrue(src("SmartArt.kt").contains("onError = { StyleArtFailed.note(cov) }, tile = true)"))
        assertTrue(src("StyleHomes.kt").contains(Regex("""onError = \{ StyleArtFailed\.note\(url\) \}, tile = true, well = Color\.Transparent [^\n]*maxCrop = ArtFallback\.tileCut\(\)\)"""))) // (888, D884: its own ground while it waits)
        assertTrue(src("TileHome.kt").contains(Regex("""request = request, tile = true,[^}]*onError = \{ StyleArtFailed\.note\(coverUrl\) \}\)""")))
        assertTrue(src("SmartArt.kt").contains("tile: Boolean = false"))
    }
}
