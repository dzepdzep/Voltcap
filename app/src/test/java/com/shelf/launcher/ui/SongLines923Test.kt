package com.shelf.launcher.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 923: a song's name on a label (tape, polaroid, magazine ...): large on one line, over two where it's long, whole. */
class SongLines923Test {
    private val width: (String, Float) -> Float = { t, size -> t.length * size * 0.5f }

    @Test fun aShortNameStaysOnOneLine() {
        val (lines, size) = songLines("Paper Lanterns", 104f, 18f, 616f, width)
        org.junit.Assert.assertEquals(listOf("Paper Lanterns"), lines)
        assertTrue("$size", size > 80f)
    }

    @Test fun aLongNameTakesTwoLinesAndIsWhole() {
        val name = "The Long and Winding Night Train to the Last Station (Extended Version)"
        val (lines, size) = songLines(name, 104f, 18f, 616f, width)
        org.junit.Assert.assertEquals(2, lines.size)
        org.junit.Assert.assertEquals(name, lines.joinToString(" "))
        assertTrue("larger than on one line (18): $size", size >= 30f)
        assertTrue(lines.all { width(it, size) <= 616f })
    }

    @Test fun oneLongWordShrinks() {
        val (lines, size) = songLines("Supercalifragilisticexpialidocious", 104f, 18f, 616f, width)
        org.junit.Assert.assertEquals(1, lines.size)
        assertTrue(size in 18f..40f)
        assertFalse(lines[0].endsWith("…"))
    }
}
