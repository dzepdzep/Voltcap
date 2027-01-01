package com.shelf.launcher.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Update 940 (D1009-D1012, owner 1 Jan: "sometimes if the name of the game is longer then it overlaps" / "fixed size, so they don't change the size"). */
class PartNames940Test {
    private val line = Rect(20f, 300f, 620f, 330f)
    private fun room(parts: List<Rect>, middle: Boolean = false, end: Boolean = false) = PartRects.nameRoom(line, parts, gap = 10f, least = 72f, touch = 3f, middle = middle, end = end)

    @Test fun aNameStopsBeforeThePartBesideIt() {
        assertEquals("nothing beside it", 0f to 600f, room(emptyList()))
        assertEquals("above it", 0f to 600f, room(listOf(Rect(200f, 200f, 400f, 295f))))
        assertEquals("only a hair of its height", 0f to 600f, room(listOf(Rect(200f, 200f, 400f, 302f))))
        assertEquals("up to the achievements", 0f to 170f, room(listOf(Rect(200f, 280f, 400f, 400f))))
        assertEquals("a part at the left: after it", 130f to 470f, room(listOf(Rect(20f, 280f, 140f, 400f))))
        assertEquals("between two", 130f to 260f, room(listOf(Rect(20f, 280f, 140f, 400f), Rect(420f, 280f, 600f, 400f))))
    }

    /** The side it stands on depends on the part's place only, never on the name: it must not hop from game to game. */
    @Test fun aNameKeepsItsSideAndAPartOverItStaysWhereItWasPut() {
        assertEquals("the left side is enough, though the right one is wider", 0f to 90f, room(listOf(Rect(120f, 280f, 200f, 400f))))
        assertEquals("over the whole line: left alone", 0f to 600f, room(listOf(Rect(40f, 280f, 610f, 400f))))
        assertEquals("a name that ends at the right keeps the right", 390f to 210f, room(listOf(Rect(200f, 280f, 400f, 400f)), end = true))
    }

    @Test fun aNameInTheMiddleStaysInTheMiddle() {
        val (x, w) = room(listOf(Rect(420f, 280f, 600f, 400f)), middle = true)
        assertEquals("as much room on both sides", x, 600f - x - w, 0.01f)
        assertTrue("before the part", 20f + x + w <= 410f)
    }

    @Test fun aNameAtItsCoverHasTheStretchRoundThatCover() {
        fun at(x: Float) = PartRects.nameStretch(line, listOf(Rect(250f, 280f, 400f, 400f)), x, gap = 10f, least = 72f, touch = 3f)
        assertEquals("cover left of the part", 20f to 240f, at(60f))
        assertEquals("cover right of it", 410f to 620f, at(500f))
    }

    @Test fun aStoryEndsBeforeThePartUnderIt() {
        val own = Rect(20f, 100f, 300f, 230f)
        assertNull(PartRects.roomBelow(own, listOf(Rect(320f, 180f, 500f, 300f)), gap = 6f, least = 40f))
        assertEquals(74f, PartRects.roomBelow(own, listOf(Rect(20f, 180f, 300f, 300f)), gap = 6f, least = 40f)!!, 0.01f)
        assertNull("beside its first line: not under it", PartRects.roomBelow(own, listOf(Rect(200f, 110f, 300f, 300f)), gap = 6f, least = 40f))
    }

    @Test fun whatAPartSaysStandsAtTheSideItWasPut() {
        assertEquals(0, steadyPartX(200, 120, 0.1f)); assertEquals(40, steadyPartX(200, 120, 0.5f)); assertEquals(80, steadyPartX(200, 120, 0.9f))
        assertEquals("never outside its room", 0, steadyPartX(100, 120, 0.9f))
    }

    /** "Ico" in Tile home: the bar under a name narrower than its smallest length stopped Voltcap. */
    @Test fun theBarUnderAVeryShortNameHasALength() {
        for (w in listOf(0f, 5f, 27f, 28f, 90f, 900f)) assertTrue("$w", nameBarWidth(w, 28f) >= 0f)
    }

    /** Resume's Achievements card: whole rows over its title - half of a third one stood on the word "Achievements". */
    @Test fun theNextAchievementsStandWholeOverTheTitle() {
        for (h in 112..260) assertTrue("$h dp", 8 + tickerRows(h.dp) * 26 <= h - 50)
        assertEquals(2, tickerRows(112.dp))
    }

    /** Every home that writes the picked game's name on a line of its own keeps it clear of the parts. */
    @Test fun everyHomeWithANameLineFollowsTheRule() {
        val homes = listOf("ShelfHome", "StyleCircuit", "StyleSpotlight", "StyleConsoleStack", "StyleCinema", "StyleCaseFlow", "StyleHeroTiles", "StyleIconBar", "StyleArcade", "StyleArctic",
            "StyleSideMenu", "StyleCube", "StyleRentalShop", "StylePanels", "StyleMemoryCard", "StyleAiryHome", "StyleCrossMenu", "StyleDashboard", "TvRoomHome", "TwinDesk", "TwinIcons",
            "StyleLibrary", "StacksArch", "StyleDiscStation", "StyleOrbitDeck", "StyleBlades", "StyleMagazine", "StyleBubbles", "StyleCoverDetails", "PlayHeader")
        val without = homes.filter { "nameStopsAtParts(" !in File("src/main/java/com/shelf/launcher/ui/$it.kt").readText() }
        assertEquals(emptyList<String>(), without)
    }

    /** 941 (D1017, D1019): what stands under a name never moves with the name's length, and the name never changes its size. Fails on 940. */
    @Test fun theNameKeepsItsLineAndItsSize() {
        fun src(f: String) = listOf(java.io.File("src/main/java/com/shelf/launcher/ui/$f"), java.io.File("app/src/main/java/com/shelf/launcher/ui/$f")).first { it.exists() }.readText()
        val quest = src("StylePocketQuest.kt").lines()
        org.junit.Assert.assertEquals("Pocket Quest, both panels", 2, quest.count { "maxLines = 1, extraLine = false" in it })
        org.junit.Assert.assertTrue("Cover details", Regex("""fontSize = nameSize[\s\S]{0,420}?maxLines = 1,[^\n]*reserve = false, autoFit = false""").containsMatchIn(src("StyleCoverDetails.kt")))
        val hero = src("HeroCarousel.kt")
        org.junit.Assert.assertTrue("Hero: the story's room", hero.contains("PageText(it, maxLines = 3, steady = true)"))
        org.junit.Assert.assertTrue("Hero: the title's room", hero.contains("Modifier.heightIn(min = titleH)"))
    }

    /** 941 (D1018): a small disc has no free corner for the count - it lay on the title. */
    @Test fun aSmallDiscShowsNoCount() {
        org.junit.Assert.assertFalse("Pocket Quest's strip", countOnDisc(76f)); org.junit.Assert.assertTrue("its big disc", countOnDisc(180f))
    }

    /** D1020: in Case flow's popup a long name took the story's room - the picture gives way instead. */
    @Test fun caseFlowsPictureMakesRoomForALongName() {
        org.junit.Assert.assertEquals(0, caseFlowNameRoom(1))
        org.junit.Assert.assertTrue(caseFlowNameRoom(2) >= 40)
        org.junit.Assert.assertTrue(caseFlowNameRoom(3) > caseFlowNameRoom(2))
        org.junit.Assert.assertEquals(caseFlowNameRoom(3), caseFlowNameRoom(7))
    }

    /** D1022: a line is drawn in whole px - four lines of 23.4 px need 96, not 94. */
    @Test fun aStorysLinesAreCountedInWholePixels() {
        org.junit.Assert.assertEquals(3, storyLinesThatFit(95, 23.4f, 4))
        org.junit.Assert.assertEquals(4, storyLinesThatFit(96, 23.4f, 4))
        fun tall(n: Int) = minOf(n, 6).let { it * 24 + 3 to it }
        org.junit.Assert.assertEquals(3, storyLinesMeasured(4, 97, ::tall))
        org.junit.Assert.assertEquals(4, storyLinesMeasured(4, 98, ::tall))
        org.junit.Assert.assertEquals(0, storyLinesMeasured(9, 20, ::tall))
        org.junit.Assert.assertEquals(5, storyLinesMeasured(9, 130, ::tall))
    }

    /** D1023: a long name in the second screen's lists keeps the others' size. */
    @Test fun aListsNamesAreOneSize() {
        org.junit.Assert.assertEquals(2 to 1f, lowerRowName(52f, 1f))
        org.junit.Assert.assertEquals(1, lowerRowName(34f, 1f).first)
        org.junit.Assert.assertTrue(lowerRowName(34f, 1f).second >= 0.85f)
        org.junit.Assert.assertEquals(2, lowerRowName(52f, 1.3f).first)
        org.junit.Assert.assertEquals(1, lowerRowName(44f, 1.3f).first)
    }

    private fun src(f: String) = java.io.File("src/main/java/com/shelf/launcher/ui/$f").readText()

    /** 943 (D1024): the facts under Case flow's name stop for what stands beside them, not for what stands beside the name. */
    @Test fun caseFlowsTwoLinesStopEachForItself() {
        val t = src("StyleCaseFlow.kt").substringAfter("private fun CaseFlowTitle(")
        assertEquals(2, Regex("nameStopsAtParts\\(middle = true, place = ").findAll(t).count())
        assertEquals(0, Regex("nameStopsAtParts").findAll(src("StyleCaseFlow.kt").substringBefore("private fun CaseFlowTitle(")).count())
    }

    /** 943 (D1026): Circuit's parts start under its lower covers (72.4 % of the Thor's height, 69.5 % of the Flip 2's) and still all fit on the Flip 2. */
    @Test fun circuitsPartsStandUnderItsCovers() {
        val c = com.shelf.launcher.data.HomeLayout.CIRCUIT; val w = HomeWidgets
        for ((size, end) in listOf((960f to 540f) to 0.724f, (698f to 393f) to 0.695f)) for (parts in listOf(listOf(w.PLAYER, w.PROGRESS), listOf(w.CLIP), listOf(w.NEWS))) {
            val at = PartSpots.place(c, parts, size.first, size.second)
            assertEquals("$size $parts", parts.toSet(), at.keys)
            at.forEach { (k, p) -> assertTrue("$size $k ${p.room}", p.room.top >= end * size.second + 6f) }
        }
    }

    /** 943 (D1025): the small player keeps its room for two lines each, with the words together in the middle of it. */
    @Test fun theSmallPlayersWordsStandTogether() {
        val t = src("MusicPlayer.kt").substringAfter("private fun MiniPlayerBody(").substringBefore("MiniControl(Icons.Filled.SkipPrevious")
        assertTrue("heightIn(min" in t && "Arrangement.Center" in t); assertEquals(2, Regex("maxLines = 2, reserve = false").findAll(t).count())
    }
}
