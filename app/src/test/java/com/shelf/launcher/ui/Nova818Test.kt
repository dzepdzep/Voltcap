package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** 818: the RP Nova's 4:3 screen (640 x 480 dp). */
class Nova818Test {
    @Test fun twin_stacked_screens_leave_room_for_the_status_pieces_only_when_they_meet() {
        // Nova: a 480 dp column in the middle, the pieces 240 dp wide in the corner - they met over the calendar.
        assertEquals(30f, twinStatusRoom(640f, 480f, 240f, 26f), 0.01f)
        // A narrow column clear of them, no pieces, or a band above the layout: nothing given up.
        assertEquals(0f, twinStatusRoom(900f, 400f, 240f, 26f), 0.01f)
        assertEquals(0f, twinStatusRoom(640f, 480f, 0f, 26f), 0.01f)
        assertEquals(0f, twinStatusRoom(640f, 480f, 240f, 0f), 0.01f)
    }

    @Test fun a_console_takes_its_standard_short_name_and_nothing_else_does() {
        val t = TitleOptions()
        assertEquals("SNES", t.consoleShort("SNES"))
        assertEquals("Steam", t.consoleShort("Steam"))
    }
}
