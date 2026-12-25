package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 826 (owner: "this jumping back and forward and bugs like that"): the movement faults that were in many layouts at once. */
class Movement826Test {
    private val ui = File("src/main/java/com/shelf/launcher/ui")
    private val homes get() = ui.listFiles()!!.filter { f ->
        f.name.startsWith("Style") || f.name.startsWith("Twin") || f.name in setOf("ShelfHome.kt", "CubeHub.kt", "CategoryLooks.kt", "GlidePos.kt", "PocketRibbon.kt", "HeroCarousel.kt")
    }

    /** D558: Compose's own spring stops 0.01 of a game (2-6 px) short and hops the rest. */
    @Test fun aGlideCountedInGamesEndsLessThanAPixelAway() {
        val s = glideSpring(1f, 300f)
        assertTrue("0.0005 of a 600 px step is under a pixel", (s.visibilityThreshold ?: 1f) * 600f < 1f)
        assertEquals(1f, s.dampingRatio); assertEquals(300f, s.stiffness)
        // Everything that glides a place in games uses it.
        val bad = homes.flatMap { f -> f.readLines().mapIndexedNotNull { i, l ->
            if (Regex("""\b(pos|page|place|glide)\w*\.animateTo\([^\n]*(?<![A-Za-z])spring\(""").containsMatchIn(l)) "${f.name}:${i + 1}" else null } }
        assertTrue("a place in games glided with the plain spring: $bad", bad.isEmpty())
    }

    /** D559: the gap one game leaves and the gap the next one opens add up to one gap, so the shelf between them stands still. */
    @Test fun shelfHandOverAlwaysAddsUpToOneGap() {
        for (k in 0..20) {
            val pull = k / 20f
            // (the game going back closes at least as slowly as the next one opens)
            assertEquals("at pull $pull", 1f, shelfHandOver(0f, 1f, pull) + shelfClose(pull), 0.0001f)
        }
        // Moved on before it was all the way out: never more than it had opened.
        assertTrue(shelfHandOver(0f, 0.4f, 0f) <= shelfClose(0.4f) + 0.0001f)
    }

    /**
     * D563: a `continue` before a key() in a composable loop makes each pass a group of its own - when the window in view moves on,
     * every card is thrown away and built again (the blink while moving). Pick the range before the loop.
     */
    @Test fun noLoopSkipsPassesOfAMovingWindowBeforeAKey() {
        // Skips that don't depend on where you are: a page without a system, a grid's last short row, a box filled over some frames.
        val still = setOf("StyleBlades.kt", "StyleBubbles.kt", "StyleStorageBoxes.kt", "StyleCardboardBox.kt")
        val found = homes.filter { it.name !in still }.flatMap { f -> skips(f.readText()).map { "${f.name}:$it" } }
        assertTrue("a skipped pass before a key(): $found", found.isEmpty())
        assertEquals("the check sees the old code", listOf(1), skips(OLD))
    }

    private fun skips(src: String): List<Int> {
        val lines = src.split("\n")
        val out = ArrayList<Int>()
        for ((i, l) in lines.withIndex()) {
            val m = Regex("""^( *)for \(.*\{\s*(//.*)?$""").find(l) ?: continue
            val ind = m.groupValues[1].length
            var skipped = false
            for (j in i + 1 until minOf(i + 40, lines.size)) {
                val s = lines[j]
                if (s.isNotBlank() && s.length - s.trimStart().length <= ind) break
                val code = s.substringBefore("//")
                if (Regex("""\bcontinue\b""").containsMatchIn(code)) skipped = true
                if (Regex("""(?<![\w.])key\(|runtime\.key\(""").containsMatchIn(code)) { if (skipped) out.add(i + 1); break }
            }
        }
        return out
    }

    private val OLD = """
        for (i in tiles.indices) {
            val r = i / cols
            if (r < firstRow - 2) continue
            androidx.compose.runtime.key(tiles[i].key) { }
        }""".trimIndent()
}
