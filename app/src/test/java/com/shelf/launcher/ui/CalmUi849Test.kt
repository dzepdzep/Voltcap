package com.shelf.launcher.ui

import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.CardCorner
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 849: the achievement count off the covers' titles, and the calm picture behind the layouts that write on it. */
class CalmUi849Test {
    @Test fun automaticGoesToTheFootOnlyWhereItIsFree() {
        val auto = Features.AchPlace.AUTO
        assertEquals(CardCorner.BOTTOM_RIGHT, Features.achCorner(auto, CardCorner.TOP_RIGHT, footFree = true))
        assertEquals(CardCorner.TOP_RIGHT, Features.achCorner(auto, CardCorner.TOP_RIGHT, footFree = false))
    }

    @Test fun aPickedCornerStaysWhereItWas() {
        // Picked before Automatic came: the corner is stored, the place isn't.
        for (corner in CardCorner.values()) if (corner != CardCorner.TOP_RIGHT)
            assertEquals(corner, Features.achCorner(Features.AchPlace.AUTO, corner, footFree = true))
        for (corner in CardCorner.values())
            assertEquals(corner, Features.achCorner(Features.AchPlace.CORNER, corner, footFree = true))
    }

    @Test fun theMarkedSpotIsTheOneShown() {
        assertEquals(AchSpot.AUTO, AchSpot.of(Features.AchPlace.AUTO, CardCorner.TOP_RIGHT))
        assertEquals(AchSpot.BOTTOM_LEFT, AchSpot.of(Features.AchPlace.AUTO, CardCorner.BOTTOM_LEFT))
        assertEquals(AchSpot.TOP_RIGHT, AchSpot.of(Features.AchPlace.CORNER, CardCorner.TOP_RIGHT))
        assertEquals(AchSpot.OFF, AchSpot.of(Features.AchPlace.OFF, CardCorner.TOP_RIGHT))
    }

    @Test fun calmOnlyWhereWordsStandOnThePicture() {
        for (l in listOf(HomeLayout.GRID, HomeLayout.LIBRARY, HomeLayout.TIMELINE, HomeLayout.CONSOLES)) assertTrue(l.name, calmArtLayout(l))
        // The homes that show the picture itself, and the ones with their own band (row, Tile home).
        for (l in listOf(HomeLayout.SPOT, HomeLayout.SIDE, HomeLayout.BAR, HomeLayout.HUB, HomeLayout.HERO, HomeLayout.STACKS, HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.TV))
            assertFalse(l.name, calmArtLayout(l))
    }

    @Test fun calmFollowsItsSlider() {
        val low = calmArtLook(5); val mid = calmArtLook(35); val full = calmArtLook(100)
        assertTrue(low.first < mid.first && mid.first < full.first)
        assertTrue(low.second < mid.second && mid.second < full.second)
        assertEquals(1f, full.first, 0.001f) // never softer than Blurred art itself
        assertEquals(heroBlurRadius(960), heroBlurRadius(960, 1f))
        assertTrue(heroBlurRadius(960, mid.first) in 6..20)
    }

    @Test fun theTickerNeedsRoomOverTheTitle() {
        assertFalse(tickerFits(92.dp)) // the Hub's tallest card
        assertTrue(tickerFits(160.dp)) // Resume's
    }

    @Test fun darkLogosAreWhiteOnDarkConsoles() {
        for (p in listOf("GB", "GBA", "GBC", "PS4", "PSP", "NDS")) assertTrue(p, PlatformLogos.whiteOnDark(p))
        for (p in listOf("SNES", "N64", "GameCube", "PS1", "Switch", "Dreamcast")) assertFalse(p, PlatformLogos.whiteOnDark(p)) // their colours read
    }
}
