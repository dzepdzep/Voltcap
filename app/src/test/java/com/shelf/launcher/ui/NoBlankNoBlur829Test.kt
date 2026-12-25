package com.shelf.launcher.ui

import com.shelf.launcher.data.ConsoleArt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Update 829 (owner: "don't leave anything without any logo or picture, don't pixelate or blur photos"). */
class NoBlankNoBlur829Test {
    private fun root(n: String) = listOf("src/main/$n", "app/src/main/$n").map { File(it) }.first { it.exists() }
    private fun ui(n: String) = root("java/com/shelf/launcher/ui/$n").readText()

    @Test fun aSmallLogoIsNeverShrunkByMoreThanHalf() {
        assertEquals(0, SharpLevels.level(384, 100, 384f, 100f))
        assertEquals(0, SharpLevels.level(384, 100, 200f, 52f)) // half would be smaller than drawn
        assertEquals(1, SharpLevels.level(384, 100, 190f, 50f))
        assertEquals(2, SharpLevels.level(768, 256, 100f, 34f))
        for (w in listOf(384, 768, 1200)) for (d in listOf(12f, 25f, 40f, 61f, 97f, 150f, 300f)) {
            val h = w / 3; val dh = d / 3f; val n = SharpLevels.level(w, h, d, dh)
            assertTrue("$w at $d", (w shr n) >= d)                                 // never enlarged
            assertTrue("$w at $d level $n", (w shr n) < d * 2.1f || (h shr n) < 14) // nor shrunk past half
        }
        assertEquals(0, SharpLevels.level(384, 100, 0f, 0f))
    }

    @Test fun everyConsoleLogoHasItsLargeAndItsOneColourCopy() {
        val more = listOf("Atari5200", "Famicom", "FDS", "SFC", "SG1000", "CDi", "XboxOne", "XboxSeries", "PS5", "PC", "Epic", "GOG", "Amazon")
        for (p in more) {
            assertTrue(p, root("assets/platform_logos").list()!!.any { it.equals("$p.svg", true) })
            assertTrue(p, root("assets/logos_hd/platform_logos").list()!!.any { it.equals("$p.webp", true) })
            assertTrue(p, root("assets/platform_icons_mono").list()!!.any { it.equals("$p.webp", true) })
            // (R25: a drawn case / disc / cartridge prints exactly what it printed before)
            assertTrue(p, Regex("MORE[^\n]*\n?[^)]*\"$p\"").containsMatchIn(ui("PlatformLogos.kt")))
            assertNotNull(p, PlatformLogos.url(p))
        }
    }

    @Test fun theNoPictureTilePlansNameAndConsole() {
        val always: (Float, Float) -> Boolean = { _, _ -> true }
        assertEquals(NoArtPlan.PICTURE, noArtPlan(40f, 56f, named = false, fits = always).first)
        assertEquals(NoArtPlan.STACK, noArtPlan(100f, 150f, named = true, fits = always).first)
        assertEquals(NoArtPlan.SIDE, noArtPlan(200f, 100f, named = true, fits = always).first)
        // the name comes first: it gets as much as it needs, up to 68 % of the height ...
        val (p, s) = noArtPlan(100f, 150f, named = true) { _, h -> h >= 90f }
        assertEquals(NoArtPlan.STACK, p); assertTrue(s * 150f >= 90f)
        // ... and stands alone where both don't fit - or gives way where it is written beside the tile
        assertEquals(NoArtPlan.NAME, noArtPlan(60f, 60f, named = true) { _, h -> h >= 55f }.first)
        assertEquals(NoArtPlan.PICTURE, noArtPlan(60f, 60f, named = true, optional = true) { _, h -> h >= 55f }.first)
        // never a console too small to be one
        for (h in 20..60) { val (pl, sh) = noArtPlan(60f, h.toFloat(), named = true, fits = always); if (pl == NoArtPlan.STACK) assertTrue(h * (1f - sh) >= NO_ART_MIN) }
    }

    @Test fun consolePicturesAreReadAtSharedSizesNeverSmaller() {
        for (w in 1..1200) assertTrue(consolePictureBucket(w) >= w)
        assertEquals(1200, consolePictureBucket(5000))
        for (n in ConsoleArt.FILES) assertTrue(n, root("assets/console_hw").resolve("$n.webp").exists())
    }

    @Test fun aPlaceBiggerThanTheSharedCopyReadsASharperOne() {
        assertEquals(540, SlotSizes.shared("http://x/a|b.png|style|540|trim1"))
        assertEquals(360, SlotSizes.shared("/a.png|style|360"))
        assertEquals(0, SlotSizes.shared("http://x/a.png")); assertEquals(0, SlotSizes.shared(null)); assertEquals(0, SlotSizes.shared("a|slot|900"))
        // a cover 360 x 540, drawn 1.0x: the shared copy; 1.5x: at least that much; the whole file is small: nothing to gain
        assertEquals(0, SlotSizes.want(360f, 540f, 540, 1.0f, 1600))
        assertEquals(0, SlotSizes.want(360f, 540f, 540, 1.1f, 1600))
        for (k in listOf(1.2f, 1.5f, 2f, 2.9f)) assertTrue("$k", SlotSizes.want(360f, 540f, 540, k, 4000) >= 540 * k)
        assertEquals(1600, SlotSizes.want(540f, 300f, 540, 3.1f, 1600)) // never past the screen
        assertEquals(0, SlotSizes.want(200f, 300f, 540, 1.6f, 1600))
        // a thumb: a smaller copy, not smaller than drawn
        for (k in listOf(0.05f, 0.1f, 0.2f, 0.3f)) { val w = SlotSizes.want(360f, 540f, 540, k, 1600); assertTrue("$k $w", w == 0 || (w >= 540 * k && w < 540 * 0.6f)) }
        assertTrue(SlotSizes.want(360f, 540f, 540, 0.1f, 1600) in 54..120)
    }

    @Test fun noGameTileIsAPlainDarkSquare() {
        // (every place that drew placeholderBrush alone for a game without art; the grounds under pictures stay)
        for ((f, call) in listOf("StyleBlades.kt" to "NoArtThumb(g)", "StyleBubbles.kt" to "ConsolePicture(", "StyleCardBinder.kt" to "NoArtThumb(g)", "GridHome.kt" to "NoArtCover(g",
            "HeroCarousel.kt" to "NoArtCover(g", "StyleFileSelect.kt" to "NoArtThumb(g)", "StyleStorageBoxes.kt" to "NoArtThumb(g)", "PocketClassic.kt" to "PocketNoArt(g",
            "PocketRibbon.kt" to "PocketNoArt(g", "StylePocketQuest.kt" to "NoArtCover(g", "StylePocketCamera.kt" to "platform = g.platform", "StyleTerminal.kt" to "platform = g.platform",
            "StyleGreenCore.kt" to "NoArtThumb(g)", "TwinDesk.kt" to "NoArtThumb(g)", "Carousel.kt" to "NoArtCover(g", "StyleCaseStacks.kt" to "NoArtCover(g", "StyleCustom.kt" to "NoArtThumb(g)",
            "CrossTrophies.kt" to "NoArtThumb(g)", "ShelfHome.kt" to "NoArtCover(g", "StyleRecordCrate.kt" to "NoArtCover(g", "StyleOrbitDeck.kt" to "MissingArtPlate(g", "StyleMemoryCard.kt" to "ConsolePicture(g",
            "StyleHomes.kt" to "NoArtCover(g", "TileHome.kt" to "ConsolePicture(game", "StyleAiryHome.kt" to "NoArtCover(g", "StyleMagazine.kt" to "NoArtThumb(g)"))
            assertTrue(f, ui(f).contains(call))
        // the TV room keeps its look (owner, 6 Dec)
        assertFalse(ui("TvRoomHome.kt").contains("NoArt"))
    }

    /** A PNG read small: whole (or thinned less than Android would), then averaged; read near its own size: the ordinary way. */
    @Test fun aPngReadSmallKeepsItsPixels() {
        val png = com.shelf.launcher.data.SmoothPng
        val head = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13, 0x49, 0x48, 0x44, 0x52, 0, 0, 2, 0x58, 0, 0, 3, 0x84.toByte())
        assertEquals(600 to 900, png.pngSize(head))
        assertEquals(null, png.pngSize(ByteArray(24)))
        assertEquals(null, png.pngSize(head.copyOf(10)))
        assertEquals(null, png.sampleFor(600, 900, 1))
        assertEquals(1, png.sampleFor(600, 900, 4))
        assertEquals("a wide background is thinned once, not eight times", 2, png.sampleFor(3840, 1240, 8))
        assertEquals("no better than the ordinary way", null, png.sampleFor(3840, 1240, 2))
    }

    /** The home's background: the console stands only where a row of games leaves the place free. */
    @Test fun theHomeShowsTheConsoleWhereThereIsRoom() {
        assertEquals(0.38f, artlessReserve(com.shelf.launcher.data.HomeLayout.CLASSIC))
        assertEquals(null, artlessReserve(com.shelf.launcher.data.HomeLayout.GRID))
        assertEquals(null, artlessReserve(com.shelf.launcher.data.HomeLayout.LIBRARY))
    }

    /** A cartridge label keeps every word of the name ('The Legend of' was all three lines held). */
    @Test fun aLabelLosesNoWord() {
        val name = "The Legend of Zelda: Ocarina of Time - Master Quest"
        val lines = labelLines(name, 100f) { it.length * 10f }
        assertEquals(name, lines.joinToString(" "))
        assertTrue(lines.filter { ' ' in it }.all { it.length * 10f <= 100f })
        assertTrue("the drawn label steps its size down instead of dropping lines", "lines.take(maxLines)" !in ui("CartShells.kt"))
    }

    /** No game's name ends in dots: a FitText with a game's name slides or stays whole. */
    @Test fun gameNamesNeverEndInDots() {
        val at = Regex("""\bFitText\(\s*(titles|LocalTitleOptions\.current)\.display\(""")
        val dir = root("java/com/shelf/launcher/ui")
        val bad = dir.listFiles().orEmpty().filter { it.extension == "kt" }.flatMap { f ->
            val t = f.readText()
            at.findAll(t).filter { m -> t.substring(m.range.first, minOf(t.length, m.range.first + 900)).let { "slideWhenCut" !in it && "stillWhenCut" !in it } }.map { f.name + ":" + t.substring(0, it.range.first).count { c -> c == '\n' }.plus(1) }
        }
        assertTrue("$bad", bad.isEmpty())
    }
}
