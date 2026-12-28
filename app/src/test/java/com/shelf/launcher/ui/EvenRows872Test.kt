package com.shelf.launcher.ui

import com.shelf.launcher.data.Features
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 872 (owner, 28 Dec: "i don't like games being different sizes in rows"): the games of a row are all the same size unless you ask for whole covers. */
@RunWith(RobolectricTestRunner::class)
internal class EvenRows872Test {
    private val was = Features.wholeCovers.value
    @After fun back() { Features.wholeCovers.value = was }

    @Test fun theTilesOfARowAreTheSameSize() {
        assertFalse("off for everyone who never chose", com.shelf.launcher.data.Features.wholeCovers.default)
        Features.wholeCovers.value = false
        assertNull("the tile keeps its size", wholeShape("u"))
        assertEquals("a cover that stands alone is whole", "u", wholeShape("u", alone = true))
        Features.wholeCovers.value = true
        assertEquals("on: the tile takes the cover's shape", "u", wholeShape("u"))
    }

    @Test fun aBoxFillsItsSquareTileAWidePictureStandsAcrossIt() {
        Features.wholeCovers.value = false
        for (box in listOf(0.7f, 0.72f, 1f, 1.37f, 1.4f)) assertTrue("$box", SmartFill.fills(box, 1f, ArtFallback.tileCut()))
        assertFalse("16:9 (816)", SmartFill.fills(16f / 9f, 1f, ArtFallback.tileCut()))
        Features.wholeCovers.value = true
        assertFalse(SmartFill.fills(1.37f, 1f, ArtFallback.tileCut(ArtFallback.WHOLE_CUT)))
    }
}
