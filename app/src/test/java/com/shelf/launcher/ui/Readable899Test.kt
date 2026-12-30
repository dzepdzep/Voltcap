package com.shelf.launcher.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 899: writing that sank into its own ground (the rules; the drawn windows themselves: WindowSweep893RoboTest's own words). */
class Readable899Test {
    @Test fun aLightPanelIsNeverThinEnoughToTurnMuddyOverDarkArt() {
        // (the Dashboard's usual 62 %: 0.9 x 0.62 left a mid grey, 4.4 to 1 for its darkest words and half that for the quiet ones)
        for (op in listOf(0.15f, 0.62f, 1f)) {
            val drawn = Color(0xFFF4F6F8).copy(alpha = lightPanelAlpha(op)).compositeOver(Color.Black)
            assertTrue("$op", contrast(Color(0xFF1C2430), drawn) >= 6.5f)
        }
        assertTrue(contrast(Color(0xFF1C2430), Color(0xFFF4F6F8).copy(alpha = 0.9f * 0.62f).compositeOver(Color.Black)) < 5f)
        assertTrue("the setting still counts", lightPanelAlpha(1f) - lightPanelAlpha(0.15f) > 0.2f)
    }

    @Test fun fileSelectsGoldAndPaleBlocksHaveDarkWriting() {
        assertEquals(Color.White, fsInk(Color(0xFFE5483C))); assertEquals(Color.White, fsInk(Color(0xFF2F7BE0))); assertEquals(Color.White, fsInk(Color(0xFF3DB24E)))
        assertEquals(Color(0xFF1B1B1B), fsInk(Color(0xFFF0B429))); assertEquals(Color(0xFF1B1B1B), fsInk(Color(0xFFE3CC8C)))
    }

    @Test fun theBoxsStampIsWrittenInWhatReadsOnIt() {
        for (a in listOf(Color(0xFFF58A1F), Color(0xFF2F78B4), Color(0xFFFFD54A), Color(0xFF7A1F1F), Color(0xFFB8F05A))) assertTrue("$a", contrast(boxOn(a), a) >= 3f)
    }

    @Test fun theBoxsStickerKeepsItsWordsWhole() {
        fun fits(room: Float) = { w: String, sp: Int -> w.length * sp * 0.66f <= room }
        assertEquals(12, boxStickerSize("GAME BOY", fits(80f)))
        assertEquals(9, boxStickerSize("SUPER NINTENDO ENTERTAINMENT SYSTEM", fits(80f)))
        assertNull("then its short name", boxStickerSize("SUPER NINTENDO ENTERTAINMENT SYSTEM", fits(70f)))
    }
}
