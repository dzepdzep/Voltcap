package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Update 922: no empty halves - in the game windows, on the second screen's pages, and the Timeline's cards clear of the parts at its foot. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w853dp-h480dp-land-xhdpi")
class Polish922RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var parts = ""
    private var places = ""
    @Before fun keep() { parts = Features.overlayParts.value; places = Features.widgetPositions.value }
    @After fun tidy() { Features.overlayParts.value = parts; Features.widgetPositions.value = places }

    @Test fun aFewConsolesFillTheGamesPage() {
        val (cols, cell) = folderGrid(5, 560f, 330f, 100f, 1.35f, 10f)
        assertTrue("five folders: $cols x $cell", cols == 3 && cell > 150f)
        // all of them fit the page
        assertTrue(2 * cell / 1.35f + 10f <= 330.5f && 3 * cell + 20f <= 560.5f)
        // many consoles: the size they always had, the page scrolls
        val (c, w) = folderGrid(40, 560f, 330f, 100f, 1.35f, 10f)
        assertEquals(5, c); assertEquals((560f - 40f) / 5f, w, 0.1f)
        assertTrue(folderGrid(0, 560f, 330f, 100f, 1.35f, 10f).second > 0f)
    }

    @Test fun theBoardKnowsHowHighItIs() {
        assertEquals(0, widgetBoardHeight(emptyList(), 2))
        val small = WidgetSize.values().first { it != WidgetSize.EXPANDED }
        assertEquals(small.heightDp, widgetBoardHeight(listOf(small, small), 2))
        assertEquals(small.heightDp * 2 + 10, widgetBoardHeight(listOf(small, small, small), 2))
        assertEquals(small.heightDp + WidgetSize.EXPANDED.heightDp + 10, widgetBoardHeight(listOf(small, WidgetSize.EXPANDED), 2))
    }

    @Test fun theStoryTakesWholeLinesOnly() {
        assertEquals(0, restStoryLines(10, 18f, 14))
        assertEquals(3, restStoryLines(55, 18f, 14))
        assertEquals(14, restStoryLines(4000, 18f, 14))
        assertEquals(14, restStoryLines(androidx.compose.ui.unit.Constraints.Infinity, 18f, 14))
    }

    @Test fun theGalleryTextHangsBesideANarrowWorkOnly() {
        assertEquals(320f, galleryTextWidth(660f, 200f, 1f, true), 0f)
        assertEquals(0f, galleryTextWidth(660f, 200f, 1f, false), 0f)
        assertEquals(0f, galleryTextWidth(660f, 300f, 1.78f, true), 0f)
        for (shape in listOf(0.5f, 0.7f, 1f, 1.4f, 1.78f, 3f)) {
            val t = galleryTextWidth(660f, 200f, shape, true)
            assertTrue("$shape", t == 0f || 200f * shape + 22f + t <= 660f)
        }
    }

    private fun app(name: String, pkg: String) = Game(name, "Android", 0, SourceType.APP, packageName = pkg)

    @Test fun theMusicPageOffersYourMusicApps() {
        val all = listOf(app("Notes", "org.notes"), app("Spotify", "com.spotify.music"), app("Poweramp", "com.maxmpz.audioplayer"), app("My tunes", "org.tunes"))
        assertEquals(listOf("My tunes", "Poweramp", "Spotify"), musicAppsOf(all, setOf("org.tunes")).map { it.name })
        assertEquals(2, musicAppsOf(all, setOf("org.tunes"), most = 2).size)
        assertTrue(musicAppsOf(all.take(1), emptySet()).isEmpty())
    }

    /** D975: the bigger cards of 921 ran under the News / Achievements box a preset puts at the foot. */
    @Test fun theTimelineLeavesRoomForThePartsAtItsFoot() {
        Features.overlayParts.value = ""
        assertEquals(0.dp, timelineFootRoom(1f))
        Features.toggleOverlayPart(HomeLayout.TIMELINE, HomeWidgets.NEWS)
        Features.widgetPositions.value = HomeWidgets.overlayId(HomeLayout.TIMELINE, HomeWidgets.NEWS) + "=1.0,1.0"
        val news = timelineFootRoom(1f)
        assertTrue("$news", news >= 100.dp)
        assertTrue(timelineFootRoom(1.3f) > news)
        // at the top it takes nothing from the cards
        Features.widgetPositions.value = HomeWidgets.overlayId(HomeLayout.TIMELINE, HomeWidgets.NEWS) + "=1.0,0.0"
        assertEquals(0.dp, timelineFootRoom(1f))
    }

    /** 943 (D1027): with a full library the years under the one you're on ran on behind the description / achievements at the foot. */
    @Test fun theTimelinesSmallerRowsEndBeforeThePartsAtItsFoot() {
        Features.overlayParts.value = ""
        assertEquals(null, timelineFootLeft(698f))
        Features.toggleOverlayPart(HomeLayout.TIMELINE, HomeWidgets.ACH)
        val id = HomeWidgets.overlayId(HomeLayout.TIMELINE, HomeWidgets.ACH)
        Features.widgetPositions.value = "$id=1.0,1.0"
        assertEquals(698f - 300f - 14f, timelineFootLeft(698f)!!, 1f)
        for (elsewhere in listOf("1.0,0.0", "0.0,1.0")) { Features.widgetPositions.value = "$id=$elsewhere"; assertEquals(null, timelineFootLeft(698f)) }
        // and no preset puts a second big name where a year's covers stand
        for (p in com.shelf.launcher.data.PresetParts.presetIds.filter { it.startsWith("tl_") }) assertTrue(p, com.shelf.launcher.data.PresetParts.of(p).none { it.part == HomeWidgets.LOGO || it.y < 0.6f })
    }

    @Test fun whatWasThereBeforeTheStoryKeepsItsRoom() {
        compose.setContent { ShelfLauncherTheme {
            Box(Modifier.size(300.dp, 200.dp).testTag("page")) {
                TopThenRest(Modifier.size(300.dp, 200.dp), 10.dp, top = { Box(Modifier.fillMaxWidth().height(150.dp).testTag("top")) }, rest = { Box(Modifier.size(300.dp, 400.dp).testTag("rest")) })
            }
        } }
        val top = compose.onNodeWithTag("top").getUnclippedBoundsInRoot(); val rest = compose.onNodeWithTag("rest").getUnclippedBoundsInRoot()
        assertEquals(150f, (top.bottom - top.top).value, 0.6f)
        assertEquals(160f, rest.top.value, 0.6f)
        assertEquals(40f, (rest.bottom - rest.top).value, 0.6f)
    }

    @Test fun nothingPlayingSaysSoBesideTheRecord() {
        compose.setContent { ShelfLauncherTheme { Box(Modifier.size(600.dp, 360.dp)) { MusicNothingYet(emptyList()) {} } } }
        compose.onNodeWithText("Nothing playing").assertExists()
        compose.onNodeWithText("Start music in any app and it shows up here.").assertExists()
    }

    @Test fun nightsPageStaysClearOfItsKeys() {
        val w = 760.dp
        // usual text: as wide as before
        assertEquals((w * 0.68f).value, nightPageWidth(w, 200.dp).value, 0.1f)
        // large text: the keys need more, the page gives way (it starts 3 % in)
        val keys = nightCommandWidth(w - nightCmdDrift(NIGHT_CMD_ROWS), 400.dp) + nightCmdDrift(NIGHT_CMD_ROWS) + 6.dp
        assertTrue(w * 0.03f + nightPageWidth(w, keys) < w - keys)
        // a small window keeps the width its lines need (Flip 2 at text 1.6, WindowSweep893)
        assertEquals((569.dp * 0.68f).value, nightPageWidth(569.dp, 216.dp).value, 0.1f)
    }

    /** 845: free slots only where they stand whole over the words, never more than three. */
    @Test fun theFreeSlotsStandWholeOrNotAtAll() {
        assertEquals(3, lowerFreeSlots(230f, 240f, 62f))
        assertEquals(2, lowerFreeSlots(140f, 240f, 62f))
        assertEquals(0, lowerFreeSlots(50f, 240f, 62f))
        assertEquals("no room over the words", 0, lowerFreeSlots(230f, 110f, 62f))
    }

    /** 922: in whole pixels the columns fit at every width and density (rounded up, a full row lost its last folder). */
    @Test fun everyColumnOfFoldersFitsInWholePixels() {
        for (d in listOf(1f, 1.5f, 1.75f, 2f, 2.625f, 3f)) for (w in 500..1900 step 7) for (n in 1..12) {
            val (columns, cell) = folderGrid(n, w / d, 300f, 118f, 1.2f, 10f)
            val (c, gap) = folderPixels(w, columns, cell * d, (36 * d).toInt())
            assertTrue("$n folders, $w px at $d", c * columns + gap * (columns - 1) <= w && (w + gap) / (c + gap) >= columns)
        }
    }
}
