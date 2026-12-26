package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** 837 (D652): the hyphen that belongs to a game's name stays in it. */
class RomNames837Test {
    @Test fun namesKeepTheirHyphens() {
        for ((file, shown) in listOf(
            "Spider-Man 2 - Enter Electro (USA)" to "Spider-Man 2 Enter Electro (USA)",
            "F-Zero (USA)" to "F-Zero (USA)", "Pac-Man" to "Pac-Man", "X-Men_vs._Street_Fighter" to "X-Men Vs. Street Fighter",
            "super-mario-world" to "Super Mario World", "mega-man" to "Mega Man", "zelda-ocarina-of-time (USA)" to "Zelda Ocarina Of Time (USA)",
            "WWE All Stars.dec" to "WWE All Stars", "Sonic - The Hedgehog" to "Sonic The Hedgehog", "Wario Ware -" to "Wario Ware"
        )) assertEquals(file, shown, RomScanner.prettifyName(file))
    }

    /** Everything that looks a game up by name sees the same words as before. */
    @Test fun lookingItUpIsUnchanged() {
        assertEquals(TitleMatch.normalize("Spider Man 2"), TitleMatch.normalize("Spider-Man 2"))
        assertEquals(RaTitleMatcher.normalise("F Zero"), RaTitleMatcher.normalise("F-Zero"))
    }
}
