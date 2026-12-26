package com.shelf.launcher.ui

import com.shelf.launcher.data.Lyrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 838 (D677, D679): words without times follow the song in every player, and a playlist that doesn't start says so. */
class SongWords838Test {
    private val main = listOf("src/main/java/com/shelf/launcher", "app/src/main/java/com/shelf/launcher").map { File(it) }.first { it.exists() }

    @Test fun wordsWithoutTimesFollowTheSong() {
        val l = Lyrics(emptyList(), (1..10).map { "Line $it" })
        val seen = (0..200_000L step 5_000L).map { lyricLinesAt(l, it, 200_000L).first }.distinct()
        assertEquals(listOf("\u266A") + l.plain, seen)
    }

    /** Every player reads the words through [lyricLinesAt] and the look-up that forgets the last song's words. */
    @Test fun noPlayerStandsOnTheFirstLine() {
        val bad = main.walkTopDown().filter { it.extension == "kt" && it.name != "Lyrics.kt" }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, line ->
                "${f.name}:${i + 1}".takeIf { "LyricsRepository.fetch(" in line || "plain.firstOrNull()" in line }
            }
        }.toList()
        assertTrue("$bad", bad.isEmpty())
    }

    @Test fun playlistsAreStartedInOnePlace() {
        val callers = main.walkTopDown().filter { it.extension == "kt" && ".playPlaylist(" in it.readText() }.map { it.name }.toList()
        assertTrue("$callers", callers.isEmpty())
    }
}
