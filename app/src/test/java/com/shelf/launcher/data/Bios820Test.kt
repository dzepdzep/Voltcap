package com.shelf.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Update 820: the BIOS Manager. Every "BIOS" here is made-up bytes with made-up checksums; no real file is involved. */
class Bios820Test {
    @get:Rule val tmp = TemporaryFolder()

    private fun bytes(seed: Int, size: Int) = ByteArray(size).also { java.util.Random(seed.toLong()).nextBytes(it) }
    private val us = bytes(1, 5120); private val eu = bytes(2, 5120); private val gba = bytes(3, 1600); private val cd = bytes(4, 2100); private val gb = bytes(5, 256)

    private fun known(name: String, b: ByteArray, vararg on: String): BiosDb.Known {
        val s = BiosDb.sum(ByteArrayInputStream(b)); return BiosDb.Known(name, on.toList(), s.size, s.md5, s.sha1)
    }
    private fun need(p: String, optional: Boolean, vararg on: String) = BiosDb.Need(p, p, optional, on.toList())
    private val db = BiosDb(
        mapOf("swanstation" to listOf(need("scph5501.bin", true, "PS1"), need("scph5502.bin", true, "PS1")),
            "mgba" to listOf(need("gba_bios.bin", true, "GBA"), need("gb_bios.bin", true, "GB", "GBC")),
            "genesis_plus_gx" to listOf(need("bios_CD_U.bin", true, "SegaCD"), need("bios_MD.bin", true, "Genesis", "MegaDrive")),
            "flycast" to listOf(need("dc/dc_boot.bin", true, "Dreamcast"))),
        listOf(known("scph5501.bin", us, "PS1"), known("scph5502.bin", eu, "PS1"), known("gba_bios.bin", gba, "GBA"), known("bios_CD_U.bin", cd, "SegaCD"),
            known("gb_bios.bin", gb, "GB", "GBC"), known("neogeo.zip", bytes(9, 900), "Arcade", "NeoGeo"))
    )
    private fun ra(platform: String, core: String) = platform to EmulatorConfig(platform, LaunchMode.EXPLICIT_INTENT, "com.retroarch.aarch64", coreExtraValue = CoreRegistry.corePath("com.retroarch.aarch64", core))
    private fun File.put(rel: String, b: ByteArray) = File(this, rel).apply { parentFile!!.mkdirs(); writeBytes(b) }
    private fun look(own: File, mine: File, inUse: List<File> = emptyList()) = BiosEngine.scan(db, BiosEngine.Places(own, inUse, listOf(mine)), BiosEngine.Sums(null))
    private fun asset(): BiosDb = listOf("src/main/assets/bios/requirements.json", "app/src/main/assets/bios/requirements.json").map(::File).first { it.exists() }.let { BiosDb.parse(it.readText()) }

    @Test fun theOfficialListIsReadAndEveryAskedFileCanBeRecognised() {
        val a = asset()
        assertTrue(a.cores.size > 50 && a.files.size > 300)
        assertEquals(setOf("a860e8c0b6d573d191e4ec7db1b1e4f6"), a.accepted("gba_bios.bin"))
        assertEquals(setOf("490f666e1afb15b7362b406ed1cea246"), a.accepted("scph5501.bin"))
        val unique = setOf("dsi_firmware.bin", "dsi_nand.bin", "eos.rom")
        val blind = a.cores.values.flatten().map { it.path }.filter { it.substringAfterLast('/') !in unique && a.accepted(it).isEmpty() }
        assertTrue("no checksum: $blind", blind.isEmpty())
        // A path stays inside its folder, and nothing but names and numbers is in the file.
        assertTrue(a.cores.values.flatten().none { it.path.startsWith("/") || ".." in it.path })
        assertTrue(a.files.all { it.md5.length == 32 && it.size > 0 && "http" !in it.name })
    }

    @Test fun aFileIsKnownByItsContentWhateverItsName() {
        val d = tmp.newFolder()
        fun id(name: String, b: ByteArray): BiosFound? { val f = d.put(name, b); return BiosIdentify.identify(db, BiosSource(f), BiosDb.sum(f.inputStream())) }
        id("my playstation thing.rom", us)!!.let { assertEquals("scph5501.bin", it.name); assertEquals(BiosGrade.VERIFIED, it.grade) }
        id("scph5501.bin", bytes(77, 5120))!!.let { assertEquals(BiosGrade.WRONG, it.grade); assertTrue(it.note.contains("checksum")) }
        id("gba_bios.bin", bytes(78, 10))!!.let { assertEquals(BiosGrade.WRONG, it.grade); assertTrue(it.note, it.note.contains("10 bytes")) }
        assertNull(id("holiday.bin", bytes(79, 5120)))
        assertEquals(BiosGrade.WRONG, id("neogeo.zip", bytes(80, 700))!!.grade) // not a zip at all
        val zip = ByteArrayOutputStream().also { o -> ZipOutputStream(o).use { it.putNextEntry(ZipEntry("sp-s2.sp1")); it.write(1); it.closeEntry() } }.toByteArray()
        assertEquals(BiosGrade.LOOKS_RIGHT, id("neogeo.zip", zip)!!.grade)
        val fw = bytes(81, 256 * 1024).also { "MACP".toByteArray().copyInto(it, 8) }
        assertEquals("firmware.bin", id("firmware.bin", fw)!!.name)
        assertNull(id("some firmware.bin", bytes(82, 256 * 1024).also { it[8] = 0 }))
    }

    @Test fun aPs2BiosTellsItsOwnVersion() {
        val b = ByteArray(4 * 1024 * 1024)
        val dir = 0x2700
        fun entry(i: Int, name: String, size: Int) { name.toByteArray().copyInto(b, dir + i * 16); for (k in 0..3) b[dir + i * 16 + 12 + k] = (size shr (8 * k)).toByte() }
        entry(0, "RESET", dir); entry(1, "ROMDIR", 64); entry(2, "ROMVER", 16)
        "0220EC20060905\n".toByteArray().copyInto(b, dir + 64)
        assertEquals("v02.20 (Europe)", BiosIdentify.ps2Version(b))
        assertNull(BiosIdentify.ps2Version(ByteArray(4 * 1024 * 1024)))
        assertNull(BiosIdentify.ps2Version(bytes(5, 4 * 1024 * 1024)))
    }

    @Test fun onlyWhatYourEmulatorsAndConsolesNeedIsAsked() {
        val st = tmp.newFolder(); val sys = File(st, "RetroArch/system").apply { mkdirs() }
        fun targets(p: List<String>, c: Map<String, EmulatorConfig>, i: Set<String>) = BiosEmulators.targets(db, p, c, i, st) { sys }
        val r = "com.retroarch.aarch64"; val duck = "com.github.stenzek.duckstation"
        val t = targets(listOf("GBA", "PS1", "SNES"), mapOf(ra("GBA", "mgba")), setOf(r, duck))
        assertEquals(listOf("GBA", "PS1"), t.map { it.platform })
        assertEquals(listOf("gba_bios.bin"), t[0].slots.map { it.path }) // not the core's Game Boy files
        assertEquals(listOf(sys), t[0].places); assertFalse(t[0].required)
        assertEquals("DuckStation", t[1].emulator); assertTrue(t[1].required); assertEquals("PS1", t[1].any); assertTrue(t[1].places.isEmpty())
        // The core's CD files only for Sega CD; one region is enough.
        targets(listOf("SegaCD"), mapOf(ra("SegaCD", "genesis_plus_gx")), setOf(r)).single().let { assertEquals(listOf("bios_CD_U.bin"), it.slots.map { s -> s.path }); assertTrue(it.needOne && it.required) }
        // A chosen emulator that is gone asks for nothing.
        assertTrue(targets(listOf("GBA"), mapOf(ra("GBA", "mgba")), emptySet()).isEmpty())
        // A console with an emulator set but no games yet counts too.
        assertEquals(listOf("GBA"), targets(emptyList(), mapOf(ra("GBA", "mgba")), setOf(r)).map { it.platform })
        assertEquals("/storage/ABCD/sys", BiosEmulators.systemDirectory("a = \"b\"\nsystem_directory = \"/storage/ABCD/sys\"\n"))
        assertNull(BiosEmulators.systemDirectory("system_directory = \"default\""))
    }

    @Test fun setUpBuildsTheFolderAndNeverTouchesYourFiles() {
        val st = tmp.newFolder(); val own = File(st, "Voltcap/BIOS"); val mine = File(st, "stuff"); val sys = File(st, "RetroArch/system").apply { mkdirs() }
        val a = mine.put("ps1/USA bios.bin", us); mine.put("old/scph5501 copy.bin", us); mine.put("x/gba.rom", gba); mine.put("gb.bin", gb)
        val foreign = sys.put("gba_bios.bin", bytes(50, 1600)) // someone's different file, already there
        mine.listFiles(); a.setLastModified(1_000_000_000_000)
        val before = st.walk().filter { it.isFile }.associate { it.path to (it.readBytes().toList() to it.lastModified()) }
        val cfg = mapOf(ra("GBA", "mgba"), ra("PS1", "swanstation"))
        fun report(p: List<String>, i: Set<String>, c: Map<String, EmulatorConfig> = cfg) = BiosEngine.report(BiosEmulators.targets(db, p, c, i, st) { sys }, look(own, mine, listOf(sys)))
        val both = setOf("com.retroarch.aarch64", "com.github.stenzek.duckstation")
        val r = report(listOf("GBA", "PS1"), both)
        assertTrue(r.missing.isEmpty()); assertEquals(1, r.duplicates.size); assertEquals(2, r.duplicates[0].size)
        assertEquals(listOf("gb_bios.bin"), r.unneeded.map { it.name }); assertEquals(1, r.wrong.size)

        val done = BiosEngine.setUp(r, own)
        assertEquals(setOf("RetroArch/gba_bios.bin", "RetroArch/scph5501.bin", "DuckStation/scph5501.bin", BiosEngine.MANIFEST),
            own.walk().filter { it.isFile }.map { it.relativeTo(own).path }.toSet())
        assertEquals(3, done.made); assertEquals(1, done.placed); assertEquals(listOf(foreign.path), done.kept); assertTrue(done.failed.isEmpty())
        assertTrue(File(sys, "scph5501.bin").readBytes().contentEquals(us))
        before.forEach { (p, v) -> assertEquals(p, v, File(p).readBytes().toList() to File(p).lastModified()) }

        // Again: nothing to do, and Voltcap's own copies are no duplicates.
        val again = report(listOf("GBA", "PS1"), both)
        assertEquals(1, again.duplicates.size); assertEquals(2, again.duplicates[0].size)
        BiosEngine.setUp(again, own).let { assertEquals(0, it.made); assertEquals(3, it.already); assertEquals(0, it.placed) }

        // DuckStation is gone: its copy goes, the originals stay.
        val less = BiosEngine.setUp(report(listOf("GBA", "PS1"), setOf("com.retroarch.aarch64")), own)
        assertEquals(1, less.removed); assertFalse(File(own, "DuckStation").exists()); assertTrue(a.exists())
        // The originals are gone too: now Voltcap's copy is the last one and stays, needed or not.
        mine.deleteRecursively(); sys.deleteRecursively()
        val last = BiosEngine.setUp(report(emptyList(), emptySet(), emptyMap()), own)
        assertEquals(0, last.removed); assertTrue(File(own, "RetroArch/scph5501.bin").readBytes().contentEquals(us))
        // ...and it is still found for the next set up.
        assertEquals(2, report(listOf("GBA", "PS1"), both).statuses.count { it.have > 0 && it.target.platform == "PS1" })
    }

    @Test fun aChangedFileInVoltcapsFolderIsNeverReplacedOrRemoved() {
        val st = tmp.newFolder(); val own = File(st, "BIOS"); val mine = File(st, "m"); mine.put("a.bin", gba)
        val c = mapOf(ra("GBA", "mgba")); val i = setOf("com.retroarch.aarch64")
        fun report(cfg: Map<String, EmulatorConfig>) = BiosEngine.report(BiosEmulators.targets(db, emptyList(), cfg, i, st) { null }, look(own, mine))
        BiosEngine.setUp(report(c), own)
        val f = File(own, "RetroArch/gba_bios.bin"); f.writeBytes(bytes(60, 1600))
        assertEquals(listOf(f.path), BiosEngine.setUp(report(c), own).kept)
        assertEquals(0, BiosEngine.setUp(report(emptyMap()), own).removed)
        assertTrue(f.readBytes().contentEquals(bytes(60, 1600)))
    }

    @Test fun aVerifiedFileFoundLaterReplacesVoltcapsDoubtfulCopy() { // D574
        val st = tmp.newFolder(); val own = File(st, "BIOS"); val mine = File(st, "m")
        val other = java.io.ByteArrayOutputStream().also { o -> java.util.zip.ZipOutputStream(o).use { it.putNextEntry(java.util.zip.ZipEntry("x")); it.write(1); it.closeEntry() } }.toByteArray()
        val old = mine.put("old/neogeo.zip", other)
        fun report() = BiosEngine.report(BiosEmulators.targets(db, listOf("NeoGeo"), emptyMap(), setOf("com.explusalpha.NeoEmu"), st) { null }, look(own, mine))
        val f = File(own, "NEO.emu/neogeo.zip")
        BiosEngine.setUp(report(), own); assertTrue(f.readBytes().contentEquals(other))
        mine.put("new/neogeo.zip", bytes(9, 900))
        BiosEngine.setUp(report(), own).let { assertEquals(1, it.made); assertTrue(it.kept.isEmpty()) }
        assertTrue(f.readBytes().contentEquals(bytes(9, 900))); assertTrue("your own file stays", old.readBytes().contentEquals(other))
        BiosEngine.setUp(report(), own).let { assertEquals(0, it.made); assertEquals(1, it.already) }
        // Changed by someone else, or the original gone: never replaced.
        val st2 = File(st, "two"); val own2 = File(st2, "BIOS"); val mine2 = File(st2, "m"); mine2.put("old/neogeo.zip", other)
        fun report2() = BiosEngine.report(BiosEmulators.targets(db, listOf("NeoGeo"), emptyMap(), setOf("com.explusalpha.NeoEmu"), st2) { null }, look(own2, mine2))
        BiosEngine.setUp(report2(), own2); File(mine2, "old").deleteRecursively(); mine2.put("new/neogeo.zip", bytes(9, 900))
        val f2 = File(own2, "NEO.emu/neogeo.zip")
        assertEquals(listOf(f2.path), BiosEngine.setUp(report2(), own2).kept); assertTrue(f2.readBytes().contentEquals(other))
    }

    @Test fun onlyWhatYouChoseIsDeletedAndNeverTheLastNeededCopy() {
        val st = tmp.newFolder(); val own = File(st, "own"); val m = File(st, "m"); val roms = File(st, "roms"); val sys = File(st, "RetroArch/system")
        val one = m.put("a/gba.bin", gba); val two = m.put("b/gba.bin", gba); val spare = m.put("gb.bin", gb); val wrong = m.put("scph5501.bin", bytes(70, 5120))
        val game = roms.put("arcade/gb.bin", gb); val ra = sys.put("gb_bios.bin", gb); val tidy = roms.put("bios/cd.bin", cd)
        val t = BiosEmulators.targets(db, emptyList(), mapOf(ra("GBA", "mgba")), setOf("com.retroarch.aarch64"), st) { null }
        fun report() = BiosEngine.report(t, BiosEngine.scan(db, BiosEngine.Places(own, listOf(sys), listOf(m, File(roms, "bios")), listOf(roms)), BiosEngine.Sums(null)))
        val r = report()
        fun at(f: File) = r.found.single { it.source.file == f }
        assertTrue(at(one).deletable && at(spare).deletable && at(wrong).deletable && at(tidy).deletable)
        assertFalse(at(game).deletable || at(ra).deletable)
        // The games' and RetroArch's files stay even when asked for; both copies of a needed one: the last stays.
        BiosEngine.delete(r, listOf(at(game), at(ra), at(one), at(two), at(spare), at(wrong))).let {
            assertEquals(3, it.gone); assertEquals(listOf(two.path), it.last); assertEquals(listOf(game.path, ra.path), it.changed) }
        assertEquals(setOf(two, game, ra, tidy), st.walk().filter { it.isFile }.toSet())
        // Changed after the check: not the file you chose any more.
        val again = report(); tidy.writeBytes(bytes(71, 2100))
        assertEquals(0, BiosEngine.delete(again, again.found.filter { it.source.file == tidy }).gone); assertTrue(tidy.exists())
    }

    @Test fun missingFilesAreSaid() {
        val st = tmp.newFolder(); val m = File(st, "m").apply { mkdirs() }
        val t = BiosEmulators.targets(db, listOf("PS1", "SegaCD"), mapOf(ra("SegaCD", "genesis_plus_gx")), setOf("com.retroarch.aarch64", "com.github.stenzek.duckstation"), st) { null }
        val r = BiosEngine.report(t, look(File(st, "own"), m))
        assertEquals(listOf("PS1", "SegaCD"), r.missing.map { it.target.platform })
        m.put("j.bin", eu)
        assertEquals(listOf("SegaCD"), BiosEngine.report(t, look(File(st, "own"), m)).missing.map { it.target.platform })
    }

    @Test fun aZipOfBiosFilesIsReadAndTheCollectionTravels() {
        val st = tmp.newFolder(); val m = File(st, "m")
        fun zip(vararg e: Pair<String, ByteArray>) = ByteArrayOutputStream().also { o -> ZipOutputStream(o).use { z -> e.forEach { (n, b) -> z.putNextEntry(ZipEntry(n)); z.write(b); z.closeEntry() } } }.toByteArray()
        m.put("pack.zip", zip("deep/er/ps.bin" to us, "readme.txt" to bytes(1, 30))); m.put("gba.bin", gba)
        val r = BiosEngine.report(emptyList(), look(File(st, "own"), m))
        assertEquals(setOf("scph5501.bin", "gba_bios.bin"), r.found.map { it.name }.toSet())
        val out = ByteArrayOutputStream()
        assertEquals(2, BiosEngine.export(r, out))
        val names = ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { z -> generateSequence { z.nextEntry }.map { it.name }.toList() }
        assertEquals(listOf("GBA/gba_bios.bin", "PS1/scph5501.bin", BiosEngine.MANIFEST), names)
        // The other handheld has one of them already.
        val own2 = File(st, "other/BIOS"); val m2 = File(st, "other/m").also { it.put("g.bin", gba) }
        val got = BiosEngine.import(db, ByteArrayInputStream(out.toByteArray()), own2, look(own2, m2), tmp.newFolder())
        assertEquals(BiosEngine.Imported(1, 1, 0), got)
        assertTrue(File(own2, "Imported/PS1/scph5501.bin").readBytes().contentEquals(us))
        assertEquals(setOf("scph5501.bin", "gba_bios.bin"), look(own2, m2).map { it.name }.toSet())
    }

    @Test fun aZipCanNotWriteOutsideVoltcapsFolder() {
        val st = tmp.newFolder(); val own = File(st, "a/b/BIOS")
        val b = ByteArrayOutputStream().also { o -> ZipOutputStream(o).use { z -> listOf("../../../evil/scph5501.bin" to us, "../gba_bios.bin" to bytes(3, 9), "notes.txt" to gb).forEach { (n, d) -> z.putNextEntry(ZipEntry(n)); z.write(d); z.closeEntry() } } }
        val got = BiosEngine.import(db, ByteArrayInputStream(b.toByteArray()), own, emptyList(), tmp.newFolder())
        assertEquals(1, got.added); assertEquals(2, got.other)
        assertEquals(listOf("a/b/BIOS/Imported/PS1/scph5501.bin"), st.walk().filter { it.isFile }.map { it.relativeTo(st).path }.toList())
        assertNotNull(BiosEngine.safeName("..\\..\\x?.bin").also { assertFalse(it.contains('\\') || it.contains('?')) })
    }
}
