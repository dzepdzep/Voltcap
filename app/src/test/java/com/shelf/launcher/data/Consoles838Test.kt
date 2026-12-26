package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** 838 (D666): the consoles Voltcap finds games of are looked up on that console, at every source that knows it. */
class Consoles838Test {
    private val known = listOf("NES", "SNES", "N64", "GB", "GBC", "GBA", "NDS", "3DS", "GameCube", "Wii", "WiiU", "Switch", "VirtualBoy", "PokemonMini",
        "PS1", "PS2", "PS3", "PS4", "PSP", "PSVita", "Xbox", "Xbox360", "Genesis", "MasterSystem", "GameGear", "SegaCD", "32X", "Saturn", "Dreamcast",
        "Atari2600", "Atari7800", "Lynx", "Jaguar", "3DO", "NeoGeo", "NeoGeoCD", "NeoGeoPocket", "PCEngine", "WonderSwan", "ColecoVision", "Intellivision",
        "Vectrex", "MSX", "Amiga", "C64", "Arcade", "DOS", "PC", "Epic", "GOG", "Amazon")

    @Test fun igdb() = assertEquals(emptyList<String>(), known.filter { IgdbPlatforms.idFor(it) == null })

    @Test fun theGamesDb() = assertEquals(emptyList<String>(), known.filter { TgdbPlatforms.idFor(it) == null })
}
