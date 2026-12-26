package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.RandomAccessFile

/** 840: Peanuts Native's saves folder in the Drive sync (its layout and working files from its own docs, read 26 Dec 2026). */
class SwitchSaves840Test {
    @get:Rule val tmp = TemporaryFolder()
    private val id = "0100F2C0115B6000"

    @Test fun aSaveIsATitleFolderAUsersOrTheDevices() {
        val main = SwitchSaves.saveOf("$id/slot/progress.sav")!!
        assertEquals(id, main.titleId); assertEquals(SwitchSaves.Owner.MAIN, main.owner); assertEquals("Save data", main.label)
        assertEquals(SwitchSaves.Owner.DEVICE, SwitchSaves.saveOf("${id}_device/main")!!.owner)
        val user = SwitchSaves.saveOf("${id.lowercase()}_user_2/main")!!
        assertEquals("2", user.user); assertEquals("the ID in upper case whatever the folder says", id, user.titleId)
        assertEquals("three saves, never one", 3, setOf("$id/main", "${id}_device/main", "${id}_user_2/main").map { SaveLayouts.unitOf(SaveKind.SWITCH, it) }.toSet().size)
        for (no in listOf("main", "readme/main", "$id", "0000000000000000/main", "${id}x/main", "nand/user/save/$id/main")) assertNull(no, SwitchSaves.saveOf(no))
    }

    @Test fun theDocumentedWorkingFilesAreLeftOut() {
        for (n in listOf("lock", "work", "new", "re", "restore", "restore-set", "old", "pend1", "pend2")) {
            assertFalse(n, SaveKind.SWITCH.accepts("$id.$n/main")); assertFalse(n, SaveKind.SWITCH.accepts("${id}_user_2.$n/main")); assertFalse(n, SaveKind.SWITCH.accepts("$id/main.$n"))
        }
        assertFalse(SaveKind.SWITCH.accepts("$id/.main.copying")); assertFalse(SaveKind.SWITCH.accepts(".$id.migrate/main"))
        assertFalse("this app's own half-written file", SaveKind.SWITCH.accepts("$id/.main.voltcap-part"))
        // A game's own names stay, also those that look like another emulator's save state.
        for (n in listOf("main", "save.dat", "slot.ss0", "states/0.bin", "world.newer", "old", ".slot0", ".meta/a")) assertTrue(n, SaveKind.SWITCH.accepts("$id/$n"))
    }

    @Test fun everyFileOfASaveIsListed() {
        val root = tmp.newFolder("Peanuts saves")
        for (f in listOf("$id/main", "$id/states/0.bin", "$id/.slot0", "$id/.meta/a", "$id/.b.copying", "${id}_device/d", "$id.lock", "$id.work/main")) File(root, f).apply { parentFile!!.mkdirs(); writeText("x") }
        assertEquals(setOf("$id/main", "$id/states/0.bin", "$id/.slot0", "$id/.meta/a", "${id}_device/d"), FileTree(root, stateDirs = true).list().keys.filter { SaveKind.SWITCH.accepts(it) }.toSet())
    }

    @Test fun aGameIsMatchedByItsTitleIdOnly() {
        val dir = tmp.newFolder("switch")
        assertEquals(id, SwitchSaves.titleIdOf("/roms/Game [$id][v0].nsp"))
        assertEquals("an update's ID is its game's", id, SwitchSaves.titleIdOf("/roms/Game [${id.dropLast(3)}800].nsp"))
        val entry = File(dir, "Renamed.nutshell").apply { writeText("Peanuts Native dev.nxnative.android.peanuts\n$id\n") }
        assertEquals(id, SwitchSaves.titleIdOf(entry.path))
        assertEquals("the entry beside a .nup says it", id, SwitchSaves.titleIdOf(File(dir, "Renamed.nup").path))
        assertNull("never guessed from the title", SwitchSaves.titleIdOf(File(dir, "Another Game.nup").path))
        assertTrue(SwitchSaves.isOf("${id}_user_2/main", id)); assertFalse(SwitchSaves.isOf("0100000000010000/main", id))
    }

    @Test fun theSavesFolderIsFoundAndNothingElse() {
        val sd = tmp.newFolder("sd")
        fun make(path: String) = File(sd, path).mkdirs()
        make("Eden/load/$id"); make("Switch2/save-backups/$id"); make("saves/snes"); make("Android/saves/$id"); make("packs/$id")
        assertNull(SwitchSaves.find(listOf(sd)))
        make("Games/Switch saves/$id"); make("Games/Switch saves/${id}_device"); make("Games/Switch saves/$id.work")
        assertEquals(File(sd, "Games/Switch saves"), SwitchSaves.find(listOf(sd)))
        assertFalse("an emulator's whole save folder isn't one", SwitchSaves.looksLikeSaves(listOf("0123456789ABCDEF0123456789ABCDEF")))
        assertFalse(SwitchSaves.looksLikeSaves(listOf(id, "Zelda"))); assertFalse(SwitchSaves.looksLikeSaves(emptyList()))
    }

    @Test fun aSaveTheGameHoldsIsInUse() {
        val root = tmp.newFolder("held")
        assertFalse("no lock file", SwitchSaves.inUse(root, id))
        val f = File(root, "$id.lock").apply { writeText("") }
        assertFalse("left over from last time", SwitchSaves.inUse(root, id))
        RandomAccessFile(f, "rw").use { r -> r.channel.lock().use { assertTrue(SwitchSaves.inUse(root, id)) } }
        assertFalse(SwitchSaves.inUse(root, id))
    }

    @Test fun aSaveBeingWrittenWaitsAsAWhole() {
        val now = 1_000_000L
        val local = mapOf("$id/a" to LocalEntry(1, now - 100_000), "$id/b" to LocalEntry(1, now - 1_000), "${id}_device/d" to LocalEntry(1, now - 60_000))
        assertEquals(setOf(id), SwitchSaves.unsettled(local, now))
        assertTrue("a clock in the future doesn't hold it for ever", SwitchSaves.unsettled(mapOf("$id/a" to LocalEntry(1, now + 9_000)), now).isEmpty())
    }

    @Test fun aFileTheGameRemovedStaysAwayAWipedSaveComesBack() {
        assertTrue(SwitchSaves.removedByGame("$id/old_slot", knownBefore = true, local = setOf("$id/main")))
        assertFalse("new from the other handheld", SwitchSaves.removedByGame("$id/new_slot", knownBefore = false, local = setOf("$id/main")))
        assertFalse("the app was installed again", SwitchSaves.removedByGame("$id/main", knownBefore = true, local = setOf("${id}_device/main")))
    }

    @Test fun onlySwitchGamesUseTheFolder() {
        assertEquals(setOf(SaveKind.SWITCH), CloudSync.kindsForPlatform("Switch"))
        assertTrue(SaveKind.SWITCH !in CloudSync.kindsForPlatform("Switch2"))
        assertEquals(SaveKind.SWITCH, kindForName(PEANUTS_SAVES))
        assertEquals(SaveKind.SWITCH, DriveOnlySaves.kindOf("My saves", listOf("$id/main", "${id}_user_2/main")))
        assertEquals("a folder you picked for anything doesn't take mods sorted by title ID", false, SaveKind.GENERIC.accepts("$id/romfs/a.bin"))
    }
}
