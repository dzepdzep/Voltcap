package com.shelf.launcher.ui

import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.CardArtType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 821: the game looks on every layout - the badge on the drawn piece (D529), a spine's name (D535), the Hero's wide looks (D536). */
internal class Looks821Test {
    private val tile = IntSize(160, 220)
    private fun console(at: Alignment = Alignment.TopStart, w: Int = 90, h: Int = 22) = BadgeBox(BadgeKind.CONSOLE, at, 6, 6, w, h)
    private fun art(l: Int, t: Int, w: Int, h: Int, round: Boolean = false) = ArtSpot(IntRect(IntOffset(l, t), IntSize(w, h)), round)
    private fun at(b: BadgeBox, a: ArtSpot?) = badgeRect(badgeOnArt(b, tile, a), tile, LayoutDirection.Ltr)

    @Test fun aTileFullOfArtKeepsItsBadge() {
        assertEquals(console(), badgeOnArt(console(), tile, null))
        assertEquals(badgeRect(console(), tile, LayoutDirection.Ltr), at(console(), art(0, 0, 160, 220)))
    }

    @Test fun onASmallerCaseTheBadgeSitsOnItsEdge() {
        val case = art(10, 60, 140, 140)
        val top = at(console(), case)
        assertEquals(60, top.center.y) // half over the case's top edge (it stood at 6..28, 32 px above the case)
        assertTrue(top.left >= 10 && top.right <= 150)
        val low = at(console(Alignment.BottomEnd), case)
        assertEquals(200, low.center.y)
        assertTrue(low.right in 100..150)
    }

    @Test fun onADiscTheBadgeSitsOnTheRim() {
        val disc = art(4, 34, 152, 152, round = true)
        val b = at(console(w = 40), disc)
        val dx = b.center.x - 80f; val dy = b.center.y - 110f
        assertEquals(76f, kotlin.math.sqrt(dx * dx + dy * dy), 2.5f)
    }

    /** 877: the console's pill stood over the title on a SNES / Mega Drive cartridge's label. */
    @Test fun theBadgeStandsAboveACartridgesLabel() {
        val cart = ArtSpot(IntRect(IntOffset(10, 60), IntSize(140, 100)), labelTop = 4)
        assertEquals("its foot at the label's top edge", 64, at(console(), cart).bottom)
        val low = ArtSpot(IntRect(IntOffset(10, 60), IntSize(140, 100)), labelTop = 30)
        assertEquals("a label further down: half over the edge, as before", at(console(), art(10, 60, 140, 100)), at(console(), low))
        val high = ArtSpot(IntRect(IntOffset(10, 10), IntSize(140, 200)), labelTop = 4)
        assertEquals("no room above: at the tile's margin", 6, at(console(), high).top)
        assertEquals("at its foot nothing changes", at(console(Alignment.BottomEnd), art(10, 60, 140, 100)), at(console(Alignment.BottomEnd), cart))
        assertEquals(CartShells.of("snes_na")!!.let { it.label[1] / it.h }, shellLabelAt("${SHELL_PREFIX}snes_na~grey|SNES"), 0.001f)
        assertEquals("none told", -1f, shellLabelAt("SNES"), 0f)
        assertEquals("a label up to the top edge", 60, at(console(), ArtSpot(IntRect(IntOffset(10, 60), IntSize(140, 100)), labelTop = 0)).bottom)
    }

    @Test fun theBadgeNeverLeavesItsTile() {
        for (a in listOf(art(0, 0, 160, 220), art(50, 0, 60, 60), art(0, 190, 40, 30), art(10, 60, 140, 140, true)))
            for (c in listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd, Alignment.TopCenter)) {
                val r = at(console(c), a)
                assertTrue("$a $c $r", r.left >= 6 && r.top >= 6 && r.right <= 154 && r.bottom <= 214)
            }
    }

    @Test fun aNamePlateIsNeverMoved() {
        val plate = BadgeBox(BadgeKind.CONTENT, Alignment.TopStart, 20, 80, 100, 40)
        assertEquals(plate, badgeOnArt(plate, tile, art(10, 60, 140, 140)))
    }

    @Test fun aSpinesNameStaysInsideTheGrid() {
        val room = 600.dp; val cell = 40.dp
        for (i in 0..12) {
            val x = 44.dp * i
            val p = spineNamePlace(x, cell, room, 220.dp)
            assertTrue("$i", x + p.x >= (-0.1f).dp && x + p.x + p.width <= room + 0.1f.dp)
            assertTrue("$i ${p.width}", p.width >= 100.dp)
        }
        assertEquals(TextAlign.Start, spineNamePlace(0.dp, cell, room, 220.dp).align)
        assertEquals(TextAlign.Center, spineNamePlace(264.dp, cell, room, 220.dp).align)
        assertEquals(TextAlign.End, spineNamePlace(528.dp, cell, room, 220.dp).align)
    }

    @Test fun theHeroWheelShowsTheLooksOwnPicture() {
        assertEquals("s", heroWideArt(CardArtType.SCREENSHOT, "w", "h", "s"))
        assertEquals("h", heroWideArt(CardArtType.HERO, "w", "h", "s"))
        assertEquals("w", heroWideArt(CardArtType.CAPSULE, "w", "h", "s"))
        assertEquals("h", heroWideArt(CardArtType.CAPSULE, null, "h", "s"))
        assertNull(heroWideArt(CardArtType.COVER, null, "h", "s")) // the Wide card style with the cover look: as before
        assertTrue(heroWideLook(CardArtType.SCREENSHOT) && !heroWideLook(CardArtType.CASE) && !heroWideLook(CardArtType.COVER))
    }

    @Test fun aPresentedCoverStaysUnderTheStatusBar() {
        // Cinema and Arctic at 640 x 480 dp (D537): the case began at 15 dp, the clock stands down to about 34.
        for ((h, reserve) in listOf(330f to 0.1f, 480f to 0.42f)) for (a in listOf(0.58f, 0.7f, 1f)) {
            val b = WideCoverRules.placeBelow(640f, h, a, 0.72f, reserve, 40f)
            assertTrue("$h $a ${b[1]}", b[1] >= 40f && b[1] + b[3] <= h * (1f - reserve) + 0.5f)
            assertEquals(a, b[2] / b[3], 0.01f)
        }
        // already clear, or no bar: exactly as before
        assertTrue(WideCoverRules.place(640f, 330f, 0.7f, 0f, 0f).contentEquals(WideCoverRules.placeBelow(640f, 330f, 0.7f, 0f, 0f, 0f)))
    }

    @Test fun theWideCardsNameStartsUnderTheBadge() {
        assertEquals(34, bannerNameTop(67, 21, 34)) // the Voltcap row's wide look on a 4:3 screen: it stood at 23, on the badge
        assertEquals(45, bannerNameTop(110, 20, 34)) // room enough: centred, as before
        assertEquals(20, bannerNameTop(60, 40, 34)) // no room under it: as low as it fits
        assertEquals(-5, bannerNameTop(30, 40, 34)) // taller than the room: centred, as before
        assertEquals(23, bannerNameTop(67, 21, 0)) // no badge there
    }
}
