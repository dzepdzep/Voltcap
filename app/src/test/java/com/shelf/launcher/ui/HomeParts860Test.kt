package com.shelf.launcher.ui

import androidx.compose.ui.geometry.Rect
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.LayoutPresets
import com.shelf.launcher.data.PresetParts
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 860: Edit Home parts by one press each, in the free places of a layout, never over each other. */
@RunWith(RobolectricTestRunner::class)
class HomeParts860Test {
    private lateinit var start: Map<String, String>
    private val screens = listOf(698f to 393f, 640f to 480f, 853f to 480f, 960f to 540f, 640f to 427f)

    @Before fun fresh() {
        Features.warmUiStores(); start = Features.snapshot().mapValues { it.value.toString() }
        Features.overlayParts.value = ""; Features.widgetPositions.value = ""; Features.widgetScales.value = ""
        Features.autoParts.value = emptySet(); Features.presetParts.value = ""; Features.hiddenParts.value = emptySet()
        PartSpots.rowFree = 0f to 0f
    }
    @After fun back() { Features.restore(start); PartSpots.rowFree = 0f to 0f }

    private fun clear(l: HomeLayout, w: Float, h: Float, places: Map<String, PartSpots.Place>, what: String) {
        val list = places.entries.toList()
        for ((i, a) in list.withIndex()) {
            val r = a.value.room
            assertTrue("$what ${a.key} on the screen: $r", r.left >= 0f && r.top >= 0f && r.right <= w + 0.5f && r.bottom <= h + 0.5f)
            for (b in list.drop(i + 1)) assertFalse("$what: ${a.key} $r over ${b.key} ${b.value.room}", r.overlaps(b.value.room))
        }
    }

    @Test fun nothingEverLiesOverAnotherPart() {
        val parts = HomePartsQuick.list.map { it.first }
        for (l in HomeLayout.values()) for ((w, h) in screens) for (font in listOf(1f, 1.3f)) for (turn in parts.indices) for (dock in listOf(false, true)) {
            val order = parts.drop(turn) + parts.take(turn)
            for (some in listOf(order, order.reversed(), order.filterIndexed { i, _ -> i % 2 == 0 })) {
                val got = PartSpots.place(l, some, w, h, font, dock)
                clear(l, w, h, got, "$l ${w}x$h x$font $some")
                got.forEach { (p, at) -> assertTrue("$l $p ${at.scale}", at.scale in 0.4f..1.5f) }
            }
        }
    }

    @Test fun aPartYouPlacedKeepsItsRoom() {
        val mine = androidx.compose.ui.geometry.Rect(420f, 40f, 680f, 130f) // (869: 20 dp higher - the name line over the row took the place's lowest strip)
        val got = PartSpots.place(HomeLayout.SIDE, listOf(HomeWidgets.CLIP, HomeWidgets.PLAYER, HomeWidgets.NEWS), 698f, 393f, taken = listOf(mine))
        assertTrue(got.isNotEmpty())
        got.values.forEach { assertFalse("${it.room}", it.room.overlaps(mine)) }
    }

    @Test fun onePressOnAndOff() {
        val l = HomeLayout.SIDE; val id = HomeWidgets.overlayId(l, HomeWidgets.NEWS)
        HomePartsQuick.turn(l, HomeWidgets.NEWS)
        assertTrue(HomePartsQuick.on(l, HomeWidgets.NEWS) && HomePartsQuick.auto(l) == listOf(HomeWidgets.NEWS))
        assertFalse("only this layout", HomePartsQuick.on(HomeLayout.HUB, HomeWidgets.NEWS))
        // Moved by you: it stays there, off and on again too.
        Features.widgetPositions.value = "$id=0.2000,0.3000"
        assertEquals(emptyList<String>(), HomePartsQuick.auto(l))
        HomePartsQuick.turn(l, HomeWidgets.NEWS); assertFalse(HomePartsQuick.on(l, HomeWidgets.NEWS))
        HomePartsQuick.turn(l, HomeWidgets.NEWS)
        assertEquals(0.2f to 0.3f, HomeWidgets.position(id)); assertEquals(emptyList<String>(), HomePartsQuick.auto(l))
    }

    @Test fun aPartTakenOffInEditHomeComesBackWithOnePress() {
        val l = HomeLayout.SIDE
        HomePartsQuick.turn(l, HomeWidgets.ACH)
        Features.hiddenParts.value = setOf(HomeWidgets.overlayId(l, HomeWidgets.ACH))
        assertFalse(HomePartsQuick.on(l, HomeWidgets.ACH))
        HomePartsQuick.turn(l, HomeWidgets.ACH)
        assertTrue(HomePartsQuick.on(l, HomeWidgets.ACH))
    }

    @Test fun onlyWhatFitsIsOffered() {
        val l = HomeLayout.SPOT
        for ((p, _) in HomePartsQuick.list) {
            val fits = p in HomePartsQuick.places(l, 698f, 393f, 1f, false, plus = p)
            if (fits) { HomePartsQuick.turn(l, p); assertTrue(p, p in HomePartsQuick.places(l, 698f, 393f, 1f, false)) }
        }
        assertTrue(HomePartsQuick.auto(l).size in 2..7)
        assertNull("a grid of covers has no free place", HomePartsQuick.places(HomeLayout.GRID, 698f, 393f, 1f, false, plus = HomeWidgets.NEWS)[HomeWidgets.NEWS])
    }

    @Test fun everyPresetPartHasItsPlace() {
        for (p in LayoutPresets.builtIns) {
            val l = p.layout ?: continue
            val free = p.parts.filter { it.auto }.map { it.part }
            if (free.isEmpty()) continue
            Features.restore(start); Features.restore(p.features)
            val got = PartSpots.place(l, free, 698f, 393f)
            assertEquals(p.id, free.toSet(), got.keys)
        }
    }

    @Test fun theMusicPlayerIsNeverTooSmallToRead() {
        for (l in HomeLayout.values()) for ((w, h) in screens) PartSpots.place(l, listOf(HomeWidgets.PLAYER, HomeWidgets.NEWS, HomeWidgets.ACH), w, h)[HomeWidgets.PLAYER]?.let {
            assertTrue("$l ${it.scale}", it.scale >= 0.92f); assertTrue("$l ${it.room}", it.room.height >= 55f)
        }
    }

    @Test fun aPresetsFreePartsComeAndGoWithIt() {
        PresetParts.apply("side_carts", HomeLayout.SIDE)
        assertEquals(listOf(HomeWidgets.CLIP, HomeWidgets.PLAYER), HomePartsQuick.auto(HomeLayout.SIDE))
        assertFalse(PresetParts.changed("side_carts", HomeLayout.SIDE)); assertFalse(PresetParts.keepsYours("side_boxes", HomeLayout.SIDE))
        // One switched off: the preset is "modified"; the same preset again puts it back.
        HomePartsQuick.turn(HomeLayout.SIDE, HomeWidgets.CLIP)
        assertTrue(PresetParts.changed("side_carts", HomeLayout.SIDE))
        PresetParts.apply("side_carts", HomeLayout.SIDE)
        assertEquals(setOf(HomeWidgets.CLIP, HomeWidgets.PLAYER), HomePartsQuick.auto(HomeLayout.SIDE).toSet())
        // Another preset takes them away and brings its own.
        PresetParts.apply("side_boxes", HomeLayout.SIDE)
        assertEquals(listOf(HomeWidgets.DESC), Features.overlayPartsFor(HomeLayout.SIDE)); assertEquals(emptySet<String>(), Features.autoParts.value)
        // With a part of your own there, a preset leaves everything as it is.
        HomePartsQuick.turn(HomeLayout.SIDE, HomeWidgets.NEWS)
        assertTrue(PresetParts.keepsYours("side_carts", HomeLayout.SIDE))
    }

    @Test fun theVoltcapRowsBandIsWhereItsPiecesLeaveIt() {
        PartSpots.rowFree = 36f to 100f
        HomePartsQuick.turn(HomeLayout.CLASSIC, HomeWidgets.NEWS)
        val r = HomePartsQuick.places(HomeLayout.CLASSIC, 698f, 393f, 1f, false).getValue(HomeWidgets.NEWS).room
        assertTrue("$r", r.top >= 35.9f && r.bottom <= 100.1f)
        PartSpots.rowFree = 36f to 60f
        assertTrue("no room, not over the header", HomePartsQuick.places(HomeLayout.CLASSIC, 698f, 393f, 1f, false).isEmpty())
    }

    /** 952 (D1052): on a small 3:2 screen (640 x 427 dp) the parts keep off Spotlight's facts and covers, Circuit's Continue, the Bar's play time and the Card binder's card. */
    @Test fun aSmallThreeTwoScreenHasItsOwnPlaces() {
        val w = 640f; val h = 427f
        fun at(l: HomeLayout, part: String, opt: String) = PartSpots.place(l, listOf(part), w, h, spots = PartSpots.of(l, w, h) { opt })[part]!!.room
        assertTrue(at(HomeLayout.SPOT, HomeWidgets.PLAYER, Features.SpotLook.ROW_MENU.name).top >= 325f)
        assertTrue(at(HomeLayout.SPOT, HomeWidgets.ACH, "").top >= 198f)
        assertTrue(at(HomeLayout.CIRCUIT, HomeWidgets.NEWS, "").right <= 474f)
        assertTrue(at(HomeLayout.BAR, HomeWidgets.CLIP, Features.SpotSide.BOTTOM.name).bottom <= 275f)
        assertTrue(at(HomeLayout.CARDS, HomeWidgets.PLAYER, "").left >= 434f)
        // (the other sizes as they were)
        assertFalse(PartSpots.threeTwo(640f, 480f)); assertFalse(PartSpots.threeTwo(698f, 393f)); assertFalse(PartSpots.threeTwo(960f, 540f)); assertTrue(PartSpots.threeTwo(w, h))
    }

    /** 953 (D1054): Panel dashboard's parts stand in the room its right column leaves, not on its music keys; without that column they have no place of their own. */
    @Test fun thePanelDashboardsPartsStandInItsGap() {
        val w = 960f; val h = 540f; val gap = Rect(723f, 157f, 948f, 393f)
        try {
            PartSpots.dashFree = gap
            val at = PartSpots.place(HomeLayout.DASH, listOf(HomeWidgets.AWARD, HomeWidgets.NEWS, HomeWidgets.PROGRESS), w, h, spots = PartSpots.dashSpots(w, h))
            assertTrue("all three: ${at.keys}", at.size == 3)
            for (p in at.values) assertTrue("${p.room}", p.room.left >= gap.left - 0.5f && p.room.top >= gap.top - 0.5f && p.room.right <= gap.right + 0.5f && p.room.bottom <= gap.bottom + 0.5f)
            PartSpots.dashFree = null
            assertTrue(PartSpots.dashSpots(640f, 427f).isEmpty())
        } finally { PartSpots.dashFree = null }
    }
}
