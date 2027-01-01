package com.shelf.launcher.ui

import androidx.compose.ui.input.key.KeyEvent
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 933: what the AYN Thor found in qa-932-7eebdff (D998, D999). CLOUD, not hardware evidence. */
@RunWith(RobolectricTestRunner::class)
class ThorFixes933Test {
    private lateinit var start: Map<String, String>
    @Before fun fresh() {
        Features.warmUiStores(); start = Features.snapshot().mapValues { it.value.toString() }
        Features.overlayParts.value = ""; Features.widgetPositions.value = ""; Features.autoParts.value = emptySet(); Features.hiddenParts.value = emptySet()
    }
    @After fun back() { HomeEditState.active = false; Features.restore(start) }

    private fun key(code: Int, down: Boolean, repeat: Int = 0) =
        KeyEvent(android.view.KeyEvent(0L, 0L, if (down) android.view.KeyEvent.ACTION_DOWN else android.view.KeyEvent.ACTION_UP, code, repeat))
    private val startKey = android.view.KeyEvent.KEYCODE_BUTTON_START

    /** D998: Start ends Edit Home; its release must not reach the home screen, which opens the game's options on it. */
    @Test fun theReleaseOfStartStaysInEditHome() {
        HomeEditState.active = true
        assertTrue(HomeEditState.onKey(key(startKey, true)) { 0f to 0f })
        assertFalse("Start is Done", HomeEditState.active)
        assertTrue("still held", HomeEditState.ownsRelease(key(startKey, true, repeat = 1)))
        assertTrue("its release", HomeEditState.ownsRelease(key(startKey, false)))
        assertFalse("the next Start is the home screen's", HomeEditState.ownsRelease(key(startKey, true)))
        assertFalse(HomeEditState.ownsRelease(key(startKey, false)))
    }

    /** D999: a part added by hand in a layout without a free place stays on the home screen (it was there in Edit Home only). */
    @Test fun aPartYouAddNeverDisappears() {
        for (l in HomeLayout.values()) {
            Features.overlayParts.value = ""; Features.autoParts.value = emptySet()
            val over = HomePartsQuick.add(l, HomeWidgets.STREAK, 753f, 423f, 1f)
            assertTrue("$l on", HomePartsQuick.on(l, HomeWidgets.STREAK))
            val auto = HomeWidgets.STREAK in HomePartsQuick.auto(l); val placed = HomeWidgets.STREAK in HomePartsQuick.places(l, 753f, 423f, 1f, false)
            assertTrue("$l: waits for a place that isn't there", !auto || placed)
            assertEquals("$l says so", !placed, over)
        }
        assertTrue(HomeWidgets.STREAK !in HomePartsQuick.auto(HomeLayout.TILES))
    }

    /** A widget added to the board is scrolled to; a game's widget is offered first. */
    @Test fun theNewWidgetAndTheGameWidget() {
        assertEquals(2, boardNewest(listOf("a", "b"), listOf("a", "b", "c")))
        assertEquals(null, boardNewest(listOf("a", "b"), listOf("b", "a"))); assertEquals(null, boardNewest(listOf("a", "b"), listOf("a")))
        assertEquals(listOf("Start PS5 game", "Console Remote Play", "Gamepad"), gameWidgetsFirst(listOf("Console Remote Play" to 1, "Gamepad" to 2, "Start PS5 game" to 3)).map { it.first })
    }
}
