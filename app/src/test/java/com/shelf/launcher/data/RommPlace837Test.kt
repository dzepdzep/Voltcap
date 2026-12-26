package com.shelf.launcher.data

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** 837, D636: a downloaded game goes into the ROM folder whole or not at all, and the copy you had stays until then. */
class RommPlace837Test {
    @get:Rule val tmp = TemporaryFolder()

    private fun zip(vararg files: Pair<String, String>, cutTo: Int? = null): File {
        val f = tmp.newFile("dl-${System.nanoTime()}.zip")
        ZipOutputStream(f.outputStream()).use { z -> files.forEach { (n, t) -> z.putNextEntry(ZipEntry(n)); z.write(t.toByteArray()); z.closeEntry() } }
        if (cutTo != null) f.writeBytes(f.readBytes().copyOf(cutTo))
        return f
    }

    private fun names(dir: File) = dir.walkTopDown().filter { it.isFile }.map { it.relativeTo(dir).path }.toSortedSet().toList()

    @Test fun oneFileReplacesTheOldOne() {
        val roms = tmp.newFolder("roms"); val target = File(roms, "Game.gba").apply { writeText("old") }
        val dl = tmp.newFile("dl.gba").apply { writeText("new game") }
        assertTrue(Romm.place(dl, target, false))
        assertEquals("new game", target.readText()); assertEquals(listOf("Game.gba"), names(roms)); assertFalse(dl.exists())
    }

    @Test fun anEmptyDownloadKeepsTheOldOne() {
        val roms = tmp.newFolder("roms"); val target = File(roms, "Game.gba").apply { writeText("old") }
        assertFalse(Romm.place(tmp.newFile("empty.gba"), target, false))
        assertEquals("old", target.readText()); assertEquals(listOf("Game.gba"), names(roms))
    }

    @Test fun aZipIsUnpackedAndLeavesYourOwnFiles() {
        val roms = tmp.newFolder("roms"); val dir = File(roms, "Big Game").apply { mkdirs() }
        File(dir, "Big Game.srm").writeText("my save")
        assertTrue(Romm.place(zip("Big Game (Disc 1).cue" to "one", "sub/track.bin" to "two", "../escape.txt" to "no"), dir, true))
        assertEquals(listOf("Big Game (Disc 1).cue", "Big Game.srm", "sub/track.bin"), names(dir))
        assertEquals("my save", File(dir, "Big Game.srm").readText())
        assertFalse(File(roms, "escape.txt").exists())
        assertEquals(1, roms.listFiles()!!.size)
    }

    /** The download was cut off: nothing of it may be in the ROM folder, and the old game is as it was. */
    @Test fun aDamagedZipLeavesNothingBehind() {
        val roms = tmp.newFolder("roms"); val dir = File(roms, "Big Game").apply { mkdirs() }
        File(dir, "disc.cue").writeText("old")
        val big = (1..4000).joinToString("") { (it * 7919 % 997).toString() }
        val dl = zip("disc.cue" to "new", "disc.bin" to big, cutTo = 900)
        val ok = runCatching { Romm.place(dl, dir, true) }.getOrDefault(false)
        assertFalse(ok)
        assertArrayEquals(arrayOf("disc.cue"), names(dir).toTypedArray()); assertEquals("old", File(dir, "disc.cue").readText())
        assertEquals("nothing half-done next to it", 1, roms.listFiles()!!.size)
    }

    @Test fun failuresAreSaidInWords() {
        assertEquals("there isn't enough free space", Romm.failure(android.app.DownloadManager.ERROR_INSUFFICIENT_SPACE))
        assertEquals("RomM refused the sign-in", Romm.failure(401))
    }
}
