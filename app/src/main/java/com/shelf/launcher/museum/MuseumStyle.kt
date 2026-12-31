package com.shelf.launcher.museum

/** 911: what the rooms are made of. Every one is Voltcap's own. */
enum class MuseumStyle(
    val label: String, val line: String,
    val wall: Rgb, val trim: Rgb, val ceiling: Rgb, val floor: Rgb, val floorTex: String,
    /** The soft light everywhere, the ceiling panel's and the lamps'. */
    val low: Rgb, val panel: Rgb, val lamp: Rgb, val power: Float,
    val fog: Rgb, val letters: Long, val mirror: Float
) {
    MIDNIGHT(
        "Midnight", "Dark walls, warm lamps, a polished floor",
        Rgb.of(0x3A4566), Rgb.of(0x161B2A), Rgb.of(0x141824), Rgb.of(0x5A6076), "stone",
        Rgb(0.24f, 0.27f, 0.38f), Rgb(0.62f, 0.66f, 0.80f), Rgb(1.0f, 0.74f, 0.44f), 6.4f,
        Rgb.of(0x070910), 0xFFE9C27A, 0.62f
    ),
    MARBLE(
        "Marble", "Bright halls of light stone",
        Rgb.of(0xD9D3C6), Rgb.of(0xB9AF9C), Rgb.of(0xE9E5DB), Rgb.of(0xD8D2C6), "marble",
        Rgb(0.44f, 0.45f, 0.48f), Rgb(0.95f, 0.93f, 0.88f), Rgb(1.0f, 0.88f, 0.70f), 3.4f,
        Rgb.of(0xB9B4A8), 0xFF6E5420, 0.42f
    ),
    WOOD(
        "Old gallery", "Deep green walls and a wooden floor",
        Rgb.of(0x2F5145), Rgb.of(0x5A3A20), Rgb.of(0x2A2620), Rgb.of(0xA9713F), "wood",
        Rgb(0.26f, 0.24f, 0.20f), Rgb(0.55f, 0.48f, 0.36f), Rgb(1.0f, 0.82f, 0.56f), 6.0f,
        Rgb.of(0x0D0B08), 0xFFF0D79A, 0.34f
    )
}
