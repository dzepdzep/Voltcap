package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import androidx.compose.ui.graphics.Color
import org.junit.Test
import java.io.File

/** 940: the whole-app look-through of 1 January 2027 - the rules behind what changed. */
class Sweep940Test {
    private fun src(n: String) = File("src/main/java/com/shelf/launcher/ui/$n").readText()

    @Test fun theCountNeverStandsOnASmallCoversTitle() { // the cover's title is at its top, the console badge at its foot
        // (dp: a tile, what the badge takes with its margin and the gap, the count's words)
        assertEquals("beside the badge", FootCount.PILL, footCount(tile = 76f, taken = 36f, need = 26f, mastered = false))
        assertEquals("a long count: a thin bar there", FootCount.BAR, footCount(tile = 76f, taken = 36f, need = 44f, mastered = false))
        assertEquals("a small tile", FootCount.BAR, footCount(tile = 56f, taken = 36f, need = 26f, mastered = false))
        assertEquals("no room at all: the badge alone", FootCount.NONE, footCount(tile = 52f, taken = 40f, need = 26f, mastered = false))
        assertEquals("the trophy is never a bar", FootCount.NONE, footCount(tile = 56f, taken = 40f, need = 14f, mastered = true))
        assertTrue("the real badge's width, not a guess", src("StyleHomes.kt").contains("foot.mx + foot.w + foot.reach"))
    }

    @Test fun aDiscsBadgeStandsAtItsFoot() {
        val s = src("StyleHomes.kt")
        assertTrue(s.contains("cornerAuto = badgeAutoAt(flat || round)"))
        assertTrue("the name printed on a disc without its picture keeps its own rule", s.contains("val round = !printed && if (pick != null) pickIsDisc(pick)"))
    }

    @Test fun storagesFourKeysStandTwoAndTwo() {
        assertEquals(2, storageRowOf(3, 4))
        assertEquals(3, storageRowOf(3, 3)); assertEquals(3, storageRowOf(3, 5)); assertEquals(3, storageRowOf(3, 6))
        assertEquals(2, storageRowOf(2, 4)); assertEquals(1, storageRowOf(1, 4))
    }

    @Test fun aPaleWindowsKeysCarryWhiteWhereTheyNearlyDid() {
        fun c(a: Color, b: Color) = com.shelf.launcher.ui.theme.contrastRatio(a, b)
        listOf(Color(0xFF2F84E0), Color(0xFFE0483E), Color(0xFF8A5CF0)).forEach { a ->
            val k = whiteKeyAccent(a)
            assertTrue("$a", c(Color.White, k) >= 4.75f && c(Color.White, k) > c(Color.Black, k))
        }
        listOf(Color(0xFFF2C230), Color(0xFF7FE0B0), Color(0xFFFF9A3C)).forEach { assertEquals("a light colour keeps its look, black on it", it, whiteKeyAccent(it)) }
        assertEquals("deep enough already", Color(0xFF1B4F9C), whiteKeyAccent(Color(0xFF1B4F9C)))
    }

    @Test fun theCategoryScreensKeysAreShort() {
        assertEquals(listOf("A", "Y", "Start", "B"), categoryKeys(false).map { it.first })
        assertEquals(listOf("A", "B"), categoryKeys(true).map { it.first })
        assertTrue("no sentence of arrows", !src("CategoryScreen.kt").contains("\"◀ ▶ ▲ ▼ Choose"))
    }

    /** The phone's own coloured emoji look different on every handheld: Voltcap's buttons and lines use its own pictures. (The overlay over a game is a plain Android view.) */
    @Test fun noEmojiStandsForAPictureInVoltcapsScreens() {
        val emoji = Regex("[\uD83C-\uD83E][\uDC00-\uDFFF]|[\u2699\u2601\u23F1\u27F3\u21B6\u26A0\u270E]")
        val drawn = Regex("\\b(Chip|ToolKey|R1UndoPill|MutedNote|IconWords|FullText|Text)\\(.*\"")
        val hits = File("src/main/java/com/shelf/launcher/ui").listFiles()!!.filter { it.extension == "kt" && it.name != "ThemeShaders.kt" }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, l ->
                val c = l.substringBefore("//")
                if (drawn.containsMatchIn(c) && emoji.containsMatchIn(c) && !c.contains("\\\"") && "\uD83D\uDCCC pinned" !in c && "\uD83C\uDFC6 buttons" !in c) "${f.name}:${i + 1} ${c.trim().take(90)}" else null
            }
        }
        assertEquals(hits.joinToString("\n"), 0, hits.size)
    }
}
