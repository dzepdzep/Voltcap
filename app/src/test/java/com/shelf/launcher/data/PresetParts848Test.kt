package com.shelf.launcher.data

import com.shelf.launcher.ui.HomeWidgets
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 848: the Edit Home parts a preset brings - put on, taken off by the next preset, and never touching what you placed yourself. */
@RunWith(RobolectricTestRunner::class)
class PresetParts848Test {
    private val home = HomeLayout.HUB
    private fun id(part: String) = HomeWidgets.overlayId(home, part)
    private fun shown() = Features.overlayPartsFor(home)
    private fun at(part: String) = HomeWidgets.parse(Features.widgetPositions.value)[id(part)]
    private lateinit var was: Map<String, String>

    @Before fun clean() {
        Features.warmUiStores(); was = Features.snapshot().mapValues { it.value.toString() }
        for (p in listOf(Features.overlayParts, Features.widgetPositions, Features.widgetScales, Features.widgetStretch, Features.partStyles, Features.presetParts)) p.value = ""
    }
    @After fun back() = Features.restore(was)

    @Test fun aPresetBringsItsPartsAndTheNextOneTakesThemOff() {
        PresetParts.apply("hub_std", home)
        assertEquals(PresetParts.of("hub_std").map { it.part }, shown())
        PresetParts.of("hub_std").forEach { p -> assertEquals(p.x, at(p.part)!!.first, 0.001f); assertEquals(p.y, at(p.part)!!.second, 0.001f) }
        PresetParts.apply("hub_boxes", home)
        assertEquals(PresetParts.of("hub_boxes").map { it.part }, shown())
        PresetParts.apply("hub_plain", home, emptyList())
        assertEquals(emptyList<String>(), shown()); assertEquals("", Features.widgetPositions.value); assertEquals("", Features.presetParts.value)
    }

    @Test fun partsOfYourOwnStayExactlyAsTheyAre() {
        Features.toggleOverlayPart(home, HomeWidgets.INFO); HomeWidgets.set(id(HomeWidgets.INFO), 0.4f, 0.6f)
        val before = Features.snapshot()
        assertTrue(PresetParts.keepsYours("hub_std", home))
        PresetParts.apply("hub_std", home)
        assertEquals(before, Features.snapshot())
        // Another layout's parts have nothing to do with it.
        assertFalse(PresetParts.keepsYours("l_bar", HomeLayout.BAR))
        PresetParts.apply("l_bar", HomeLayout.BAR)
        assertEquals(listOf(HomeWidgets.INFO), shown())
    }

    /** 852: a part you gave a look of its own kept the preset "modified" for good, also after Reset. */
    @Test fun resetTakesAPartsOwnLookOffToo() {
        PresetParts.apply("hub_std", home)
        com.shelf.launcher.ui.PartStyles.set(id(HomeWidgets.LOGO), com.shelf.launcher.ui.PartStyle(still = true))
        assertTrue(PresetParts.changed("hub_std", home))
        PresetParts.apply("hub_std", home); assertFalse(PresetParts.changed("hub_std", home)); assertEquals("", Features.partStyles.value)
    }

    @Test fun aPartYouMovedIsYoursAndResetPutsItBack() {
        PresetParts.apply("hub_std", home)
        assertFalse(PresetParts.changed("hub_std", home))
        HomeWidgets.set(id(HomeWidgets.LOGO), 0.5f, 0.5f)
        assertTrue(PresetParts.changed("hub_std", home))
        PresetParts.apply("hub_boxes", home)
        assertEquals("another preset leaves it", 0.5f, at(HomeWidgets.LOGO)!!.first, 0.001f)
        PresetParts.apply("hub_std", home)
        assertEquals("the same preset again puts it back", PresetParts.of("hub_std").first { it.part == HomeWidgets.LOGO }.x, at(HomeWidgets.LOGO)!!.first, 0.001f)
        assertFalse(PresetParts.changed("hub_std", home))
    }

    @Test fun theSmallLogoStepsAsideOnlyForAPresetsBigOne() {
        assertFalse(PresetParts.logoStands(home))
        Features.toggleOverlayPart(home, HomeWidgets.LOGO)
        assertFalse("your own logo part changes nothing", PresetParts.logoStands(home))
        Features.toggleOverlayPart(home, HomeWidgets.LOGO)
        PresetParts.apply("hub_std", home)
        assertTrue(PresetParts.logoStands(home))
        Features.toggleOverlayPart(home, HomeWidgets.LOGO)
        assertFalse("taken off again", PresetParts.logoStands(home))
    }

    @Test fun everyPresetWithPartsExistsAndTheTvRoomHasNone() {
        assertEquals(emptySet<String>(), PresetParts.presetIds - LayoutPresets.builtIns.map { it.id }.toSet())
        assertTrue(LayoutPresets.forLayout(HomeLayout.TV).all { it.parts.isEmpty() })
        for (p in LayoutPresets.builtIns) { assertTrue(p.id, p.parts.size <= 2); for (x in p.parts) assertTrue(p.id, (x.auto || x.x in 0f..1f && x.y in 0f..1f) && x.scale in HomeWidgets.SCALE_MIN..HomeWidgets.SCALE_MAX) }
    }
}
