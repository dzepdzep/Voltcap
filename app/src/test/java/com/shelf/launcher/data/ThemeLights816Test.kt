package com.shelf.launcher.data

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 816 (owner): theme-derived controller lights softer - own brightness / saturation shares, same hue; picked colours untouched. */
@RunWith(RobolectricTestRunner::class)
class ThemeLights816Test {
    @After fun reset() { Features.lightsThemeBrightness.value = 35; Features.lightsThemeSaturation.value = 60; LightsTheme.accent = 0xFFFF6A00.toInt() }
    private fun hsv(c: Int) = FloatArray(3).also { android.graphics.Color.colorToHSV(c, it) }

    @Test fun defaultsAre35And60() {
        assertEquals(35, Features.lightsThemeBrightness.default); assertEquals(60, Features.lightsThemeSaturation.default)
        assertEquals(35, LightsTheme.level(LIGHTS_THEME_COLOR, 100))
    }

    @Test fun themeColourKeepsItsHueAndLosesSaturation() {
        LightsTheme.accent = 0xFF00A0FF.toInt()
        val a = hsv(LightsTheme.accent); val l = hsv(LightsTheme.resolve(LIGHTS_THEME_COLOR))
        assertEquals(a[0], l[0], 2f)
        assertEquals(a[1] * 0.60f, l[1], 0.02f)
        Features.lightsThemeSaturation.value = 20
        assertEquals(a[1] * 0.20f, hsv(LightsTheme.resolve(LIGHTS_THEME_COLOR))[1], 0.02f)
        assertEquals("the accent itself (the launcher's theme) is not changed", 0xFF00A0FF.toInt(), LightsTheme.accent)
    }

    @Test fun brightnessShareFollowsTheSlider() {
        Features.lightsThemeBrightness.value = 80
        assertEquals(40, LightsTheme.level(LIGHTS_THEME_COLOR, 50))
        assertEquals("never fully dark by the share", 3, LightsTheme.level(LIGHTS_THEME_COLOR, 1))
    }

    @Test fun aPickedColourAndItsBrightnessAreNeverChanged() {
        Features.lightsThemeBrightness.value = 10; Features.lightsThemeSaturation.value = 0
        assertEquals(0xFFFF0000.toInt(), LightsTheme.resolve(0xFFFF0000.toInt()))
        assertEquals(70, LightsTheme.level(0xFFFF0000.toInt(), 70))
    }

    @Test fun lightsSettleBeforeAHardwareWrite() = assertTrue(com.shelf.launcher.ui.LIGHTS_SETTLE_MS in 100L..400L)
}
