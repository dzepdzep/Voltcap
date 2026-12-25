package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Update 329: official console names on the screens unless Short console names is on. */
class ConsoleNames329Test {
    @Test fun officialByDefaultShortWhenAsked() {
        val before = Features.shortConsoleNames.value
        try {
            Features.shortConsoleNames.value = false
            assertEquals("Game Boy Advance", ConsoleNames.label("GBA"))
            assertEquals("PlayStation 2", ConsoleNames.label("PS2"))
            Features.shortConsoleNames.value = true
            assertEquals("GBA", ConsoleNames.label("GBA"))
            assertEquals("PS2", ConsoleNames.label("PS2"))
            assertEquals("Mega Drive", ConsoleNames.label("MegaDrive"))
            // What's printed on media stays official either way.
            assertEquals("Game Boy Advance", ConsoleNames.display("GBA"))
        } finally {
            Features.shortConsoleNames.value = before
        }
    }

    /** 835 (D609): the consoles Voltcap draws a cartridge for have their proper name; START > Categories' offer stays as it was. */
    @org.junit.Test fun drawnCartridgesHaveNames() {
        org.junit.Assert.assertEquals("N-Gage", ConsoleNames.display("NGage")); org.junit.Assert.assertEquals("N-Gage", ConsoleNames.short("ngage"))
        org.junit.Assert.assertEquals("Watara Supervision", ConsoleNames.display("supervision")); org.junit.Assert.assertEquals("Odyssey 2", ConsoleNames.short("Odyssey2"))
        org.junit.Assert.assertFalse("NGage" in ConsoleNames.keys)
    }
}
