package com.shelf.launcher.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Update 928: a long explanation shows its first sentence; every word of the rest stays behind More. */
class LongNote928Test {
    private val long = "Your games as real 3D cases on a curved carousel. " + "The one you're on is in the middle and faces you. ".repeat(5).trim()

    @Test fun theFirstSentenceStandsAndNothingIsLost() {
        val (first, rest) = splitNote(long)
        assertEquals("Your games as real 3D cases on a curved carousel.", first)
        assertEquals(long, "$first $rest")
    }

    @Test fun shortOnesAndStepsStayWhole() {
        assertNull(splitNote("A short line. And one more.").second)
        assertNull("numbered steps are never folded", splitNote(long.replaceFirst(". ", ".\n")).second)
        val one = "a".repeat(400) + ". More of it follows here."
        assertEquals(one, splitNote(one).first); assertNull(splitNote(one).second)
        val nearlyAll = "b".repeat(200) + ". Only a few words more."
        assertNull("for a few words nobody has to press anything", splitNote(nearlyAll).second)
    }

    @Test fun theLayoutsSayWhatTheyAreInOneSentence() {
        val dir = listOf("src/main/java/com/shelf/launcher/ui", "app/src/main/java/com/shelf/launcher/ui").map { java.io.File(it) }.first { it.isDirectory }
        val call = Regex("""LongNote\(\s*((?:"(?:[^"\\]|\\.)*"\s*\+?\s*)+)""")
        val whole = dir.listFiles()!!.filter { it.name.startsWith("Style") || it.name.startsWith("Twin") || it.name.startsWith("Pocket") }.flatMap { f ->
            call.findAll(f.readText()).map { m -> f.name to Regex(""""((?:[^"\\]|\\.)*)"""").findAll(m.groupValues[1]).joinToString("") { it.groupValues[1] } }
        }.filter { splitNote(it.second).second == null }
        assertTrue("these still begin with a paragraph: ${whole.map { it.first }}", whole.isEmpty())
    }
}
