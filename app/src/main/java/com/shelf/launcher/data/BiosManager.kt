package com.shelf.launcher.data

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.JsonParser
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** One slot (or, for an emulator that takes any, one file) and what fills it. */
data class BiosLine(val slot: BiosSlot, val found: BiosFound?)

data class BiosStatus(val target: BiosTarget, val lines: List<BiosLine>) {
    val have: Int get() = lines.count { it.found != null }
    /** Games start: what is required is there. */
    val ready: Boolean get() = when {
        !target.required -> true
        target.any != null -> have > 0
        target.needOne -> lines.any { !it.slot.optional && it.found != null }
        else -> lines.all { it.slot.optional || it.found != null }
    }
}

/** A copy to make: [found] to [path] under a folder. */
data class BiosCopy(val found: BiosFound, val path: String)

data class BiosReport(
    val statuses: List<BiosStatus>, val found: List<BiosFound>,
    /** The same content more than once among your own files (an emulator's own copy and Voltcap's folder don't count). */
    val duplicates: List<List<BiosFound>>,
    val wrong: List<BiosFound>,
    /** Good files nothing here needs. */
    val unneeded: List<BiosFound>
) {
    val missing: List<BiosStatus> get() = statuses.filter { !it.ready }
}

data class BiosSetup(
    val made: Int, val already: Int, val removed: Int,
    /** Files put where an emulator reads them itself. */
    val placed: Int,
    /** Places that hold another file under that name. They are left as they are. */
    val kept: List<String>,
    val failed: List<String>
)

/**
 * Update 820: the BIOS Manager (Settings > Emulators). It takes over from the old BIOS check, which only looked for names.
 *
 * Your files are only READ: nothing of yours is moved, renamed or overwritten, a file of yours is deleted only when you choose that
 * file and confirm ([BiosEngine.delete]), and a different file already in an emulator's folder stays. Voltcap writes to its own folder (Voltcap/BIOS on the internal storage) and adds missing files to the
 * folders emulators share. The engine below is plain files, so it is tested without a device; [BiosManager] is its Android side.
 */
object BiosEngine {
    const val MANIFEST = "voltcap-bios.json"
    const val IMPORTED = "Imported"
    private const val PART = ".voltcap-part"
    private const val MAX_DEPTH = 8
    private const val MAX_FILES = 80_000
    private const val MAX_PACK = 1024L * 1024 * 1024
    internal const val MAX_ENTRY = 512L * 1024 * 1024
    private const val MAX_IMPORT = 2048L * 1024 * 1024

    /** Remembered checksums, so a second look doesn't read everything again. The key names the file, its size and its date. */
    class Sums(private val store: File?) {
        private val map: MutableMap<String, List<String>> = java.util.concurrent.ConcurrentHashMap(runCatching {
            JsonParser.parseString(store!!.readText()).asJsonObject.entrySet().associate { (k, v) -> k to v.asString.split(',') }
        }.getOrDefault(emptyMap()))
        private val used = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

        fun of(s: BiosSource, size: Long, stamp: Long): BiosDb.Sum? {
            val key = "${s.file.path}!${s.entry.orEmpty()}|$size|$stamp"
            used += key
            map[key]?.takeIf { it.size == 2 }?.let { return BiosDb.Sum(size, it[0], it[1]) }
            return runCatching { s.read { BiosDb.sum(it) } }.getOrNull()?.also { map[key] = listOf(it.md5, it.sha1) }
        }

        fun save() {
            runCatching { store?.writeText(Gson().toJson(map.filterKeys { it in used }.mapValues { it.value.joinToString(",") })) }
        }
    }

    /** Where to look. [own]: Voltcap's BIOS folder. [inUse]: emulators' BIOS folders. [mine]: your folders, with zips opened. */
    class Places(val own: File, val inUse: List<File>, val mine: List<File>, val roms: List<File> = emptyList())

    fun scan(db: BiosDb, places: Places, sums: Sums, progress: (Int) -> Unit = {}): List<BiosFound> {
        val seen = HashSet<String>()
        val out = ArrayList<BiosFound>()
        var files = 0
        fun below(f: File, d: File) = f.path.startsWith(d.path.trimEnd('/') + "/", true)
        // (Beside your games, a folder called bios apart: that one is yours to tidy.)
        fun withGames(f: File) = places.roms.any { below(f, it) && !f.path.substring(it.path.trimEnd('/').length).startsWith("/bios/", true) }
        fun fixed(f: File) = withGames(f) || places.inUse.any { below(f, it) }
        fun take(s: BiosSource, size: Long, stamp: Long, inUse: Boolean) {
            if (!BiosIdentify.worthReading(db, s.name, size)) return
            val sum = sums.of(s, size, stamp) ?: return
            BiosIdentify.identify(db, s, sum)?.let { out += it.copy(inUse = inUse, fixed = fixed(s.file)) }
        }
        fun walk(dir: File, depth: Int, inUse: Boolean, zips: Boolean, skipOwn: Boolean) {
            val list = dir.listFiles() ?: return
            for (f in list.sortedBy { it.name.lowercase() }) {
                if (f.name.startsWith(".") || files >= MAX_FILES) continue
                if (f.isDirectory) {
                    if (depth <= 0 || f.name.equals("Android", true) || (skipOwn && f.path.equals(places.own.path, true))) continue
                    walk(f, depth - 1, inUse, zips, skipOwn)
                    continue
                }
                if (f.name == MANIFEST || f.name.endsWith(PART) || !seen.add(runCatching { f.canonicalPath }.getOrDefault(f.path).lowercase())) continue
                files++
                if (files % 200 == 0) progress(files)
                val size = f.length()
                take(BiosSource(f), size, f.lastModified(), inUse)
                // A pack: a zip that isn't itself a BIOS set.
                if (zips && f.extension.equals("zip", true) && size <= MAX_PACK && db.named(f.name).isEmpty()) runCatching {
                    ZipFile(f).use { z ->
                        z.entries().asSequence().filter { !it.isDirectory && it.size in 1..MAX_ENTRY }.take(5000).toList()
                    }.forEach { e -> take(BiosSource(f, e.name), e.size, e.crc, inUse) }
                }
            }
        }
        // (Emulators' folders first: a folder you added that contains one doesn't turn its files into duplicates.)
        places.inUse.forEach { walk(it, 3, inUse = true, zips = false, skipOwn = true) }
        walk(places.own, MAX_DEPTH, inUse = true, zips = false, skipOwn = false)
        places.mine.forEach { walk(it, MAX_DEPTH, inUse = false, zips = true, skipOwn = true) }
        places.roms.forEach { walk(it, 2, inUse = false, zips = false, skipOwn = true) }
        progress(files)
        sums.save()
        return out
    }

    /** The best file for a slot: a verified copy first, then one of the right kind under that name. */
    private fun pick(slot: BiosSlot, found: List<BiosFound>): BiosFound? =
        found.firstOrNull { it.grade == BiosGrade.VERIFIED && it.sum.md5 in slot.md5s }
            ?: found.firstOrNull { it.grade == BiosGrade.LOOKS_RIGHT && (it.name.equals(slot.base, true) || (it.name == "firmware.bin" && slot.base == "nds_firmware.bin")) }

    fun report(targets: List<BiosTarget>, all: List<BiosFound>): BiosReport {
        // (Your own files first, Voltcap's copies last: a plan never leans on a copy while the original is there.)
        val found = all.sortedBy { it.inUse }
        val statuses = targets.map { t ->
            val any = t.any
            BiosStatus(t, if (any != null) found.filter { it.usable && any in it.platforms }.distinctBy { it.sum.md5 }.sortedBy { it.name.lowercase() }
                .map { BiosLine(BiosSlot(it.name, it.note, false, setOf(it.sum.md5)), it) }
            else t.slots.map { BiosLine(it, pick(it, found)) })
        }
        val needed = statuses.flatMap { s -> s.lines.mapNotNull { it.found?.sum?.md5 } }.toSet()
        return BiosReport(
            statuses, found,
            duplicates = found.filter { it.usable && !it.inUse }.groupBy { it.sum.md5 }.values.filter { it.size > 1 },
            wrong = found.filter { !it.usable },
            unneeded = found.filter { it.usable && it.sum.md5 !in needed }.distinctBy { it.sum.md5 }
        )
    }

    /** The organised folder, path by path: one folder per emulator, each laid out as that emulator reads it. */
    fun plan(report: BiosReport): List<BiosCopy> = report.statuses.flatMap { s -> s.lines.mapNotNull { l -> l.found?.let { BiosCopy(it, "${s.target.folder}/${safePath(l.slot.path)}") } } }
        .distinctBy { it.path.lowercase() }

    private fun safePath(p: String) = p.split('/').filter { it.isNotEmpty() && it != "." && it != ".." }.joinToString("/") { safeName(it) }
    internal fun safeName(n: String) = n.substringAfterLast('/').substringAfterLast('\\').map { if (it.code < 32 || it in "\\:*?\"<>|") '_' else it }.joinToString("").trim().trimEnd('.').ifEmpty { "file" }

    private enum class Put { MADE, SAME, OTHER, FAILED }

    /** Copies [f] to [dest] unless something is there. Checked while it is written; a broken copy never gets the name. */
    private fun put(f: BiosFound, dest: File): Put {
        if (dest.exists()) return if (dest.isFile && dest.length() == f.sum.size && runCatching { dest.inputStream().use { BiosDb.sum(it) } }.getOrNull() == f.sum) Put.SAME else Put.OTHER
        val part = File(dest.path + PART)
        return try {
            dest.parentFile?.mkdirs()
            f.source.read { i -> part.outputStream().use { o -> i.copyTo(o); o.fd.sync() } }
            val ok = part.inputStream().use { BiosDb.sum(it) } == f.sum && !dest.exists() && part.renameTo(dest)
            if (ok) Put.MADE else Put.FAILED
        } catch (_: Exception) { Put.FAILED } finally { part.delete() }
    }

    private fun manifest(own: File): Map<String, String> = runCatching {
        JsonParser.parseString(File(own, MANIFEST).readText()).asJsonObject.getAsJsonObject("files").entrySet().associate { (k, v) -> k to v.asString }
    }.getOrDefault(emptyMap())

    /** Builds the organised folder and fills the folders emulators share. */
    fun setUp(report: BiosReport, own: File): BiosSetup {
        val plan = plan(report)
        val before = manifest(own)
        val files = LinkedHashMap<String, String>()
        var made = 0; var already = 0; var placed = 0; var removed = 0
        val kept = ArrayList<String>(); val failed = ArrayList<String>()
        // What Voltcap itself copied, unchanged, with its original still among your files: only that is ever replaced or removed.
        val originals = report.found.filter { !it.source.file.path.startsWith(own.path + "/") }.map { it.sum.md5 }.toSet()
        fun ownCopy(f: File, md5: String?): Boolean = md5 != null && md5 in originals && f.isFile && f.canonicalPath.startsWith(own.canonicalPath + File.separator) &&
            runCatching { f.inputStream().use { BiosDb.sum(it) } }.getOrNull()?.md5 == md5
        // (828, D574: a verified file found later takes the place of the doubtful one copied before it - that copy was in its way for good.)
        fun better(c: BiosCopy, f: File): Boolean = c.found.grade == BiosGrade.VERIFIED && before[c.path].let { old ->
            old != c.found.sum.md5 && report.found.none { it.sum.md5 == old && it.grade == BiosGrade.VERIFIED } && ownCopy(f, old) }
        for (c in plan) when (File(own, c.path).let { f -> put(c.found, f).let { p -> if (p == Put.OTHER && better(c, f) && f.delete()) put(c.found, f) else p } }) {
            Put.MADE -> { made++; files[c.path] = c.found.sum.md5 }
            Put.SAME -> { already++; files[c.path] = c.found.sum.md5 }
            Put.OTHER -> kept += File(own, c.path).path
            Put.FAILED -> failed += File(own, c.path).path
        }
        for (s in report.statuses) for (place in s.target.places) for (l in s.lines) {
            val f = l.found ?: continue
            val dest = File(place, safePath(l.slot.path))
            when (put(f, dest)) { Put.MADE -> placed++; Put.SAME -> {}; Put.OTHER -> kept += dest.path; Put.FAILED -> failed += dest.path }
        }
        // What an emulator that is gone needed goes too - only a copy Voltcap made itself, unchanged, whose original is still there.
        for ((path, md5) in before) {
            if (plan.any { it.path.equals(path, true) }) continue
            val f = File(own, path)
            if (!f.isFile) continue
            if (ownCopy(f, md5) && f.delete()) {
                removed++
                var d = f.parentFile
                while (d != null && d != own && d.list()?.isEmpty() == true) { d.delete(); d = d.parentFile }
            } else files[path] = md5
        }
        runCatching {
            own.mkdirs()
            File(own, MANIFEST).writeText(Gson().newBuilder().setPrettyPrinting().create().toJson(mapOf("made by" to "Voltcap BIOS Manager", "files" to files)))
        }
        return BiosSetup(made, already, removed, placed, kept.distinct(), failed.distinct())
    }

    /** Left alone: [last] a file an emulator here needs and no other copy of; [changed] not the file that was looked at any more. */
    data class Deleted(val gone: Int, val last: List<String>, val changed: List<String>)

    /**
     * Deletes the files you chose, one by one, for good - the only place where Voltcap touches a file of yours. Each must still be the
     * file that was looked at, and the last copy of one an emulator here needs always stays.
     */
    fun delete(report: BiosReport, chosen: List<BiosFound>): Deleted {
        val needed = report.statuses.flatMap { s -> s.lines.mapNotNull { it.found?.sum?.md5 } }.toSet()
        fun same(f: BiosFound) = runCatching { f.source.read { BiosDb.sum(it) } }.getOrNull() == f.sum
        var gone = 0; val last = ArrayList<String>(); val changed = ArrayList<String>()
        for (f in chosen) {
            val file = f.source.file
            when {
                !f.deletable || !file.isFile || !same(f) -> changed += file.path
                f.usable && f.sum.md5 in needed && report.found.none { it.sum == f.sum && it.source != f.source &&
                    runCatching { it.source.file.canonicalPath != file.canonicalPath }.getOrDefault(false) && same(it) } -> last += file.path
                file.delete() -> gone++
                else -> changed += file.path
            }
        }
        return Deleted(gone, last, changed)
    }

    /** Every good file once, by console, so another handheld with other emulators finds what it needs. Returns how many. */
    fun export(report: BiosReport, out: OutputStream): Int {
        val names = HashSet<String>()
        val list = report.found.filter { it.usable }.distinctBy { it.sum.md5 }.sortedBy { (it.platforms.firstOrNull().orEmpty() + "/" + it.name).lowercase() }
        val index = LinkedHashMap<String, String>()
        ZipOutputStream(out.buffered()).use { z ->
            for (f in list) {
                val dir = safeName(f.platforms.firstOrNull() ?: "Other")
                var n = "$dir/${safeName(f.name)}"; var i = 2
                while (!names.add(n.lowercase())) n = "$dir/${f.name.substringBeforeLast('.')} (${i++}).${f.name.substringAfterLast('.')}"
                z.putNextEntry(ZipEntry(n))
                val sum = f.source.read { i2 -> Tee(i2, z).let { BiosDb.sum(it) } }
                z.closeEntry()
                if (sum != f.sum) throw java.io.IOException("${f.source.shown} changed while it was read")
                index[n] = f.sum.md5
            }
            z.putNextEntry(ZipEntry(MANIFEST))
            z.write(Gson().toJson(mapOf("made by" to "Voltcap BIOS Manager", "files" to index)).toByteArray())
            z.closeEntry()
        }
        return list.size
    }

    private class Tee(private val i: InputStream, private val o: OutputStream) : InputStream() {
        override fun read(): Int = i.read().also { if (it >= 0) o.write(it) }
        override fun read(b: ByteArray, off: Int, len: Int): Int = i.read(b, off, len).also { if (it > 0) o.write(b, off, it) }
    }

    /** [added] new files, [had] you already have, [other] files that are not a BIOS Voltcap knows (left out). */
    data class Imported(val added: Int, val had: Int, val other: Int)

    /** Reads a zip (an export, or any pack) into Voltcap/BIOS/Imported. Names come from the lists, never from the zip's paths. */
    fun import(db: BiosDb, zip: InputStream, own: File, have: Collection<BiosFound>, temp: File): Imported {
        val known = have.filter { it.usable }.mapTo(HashSet()) { it.sum.md5 }
        var added = 0; var had = 0; var other = 0; var total = 0L
        val dir = File(temp, "bios-import").apply { deleteRecursively(); mkdirs() }
        try {
            ZipInputStream(zip.buffered()).use { z ->
                var n = 0
                while (true) {
                    val e = z.nextEntry ?: break
                    if (e.isDirectory || e.name.substringAfterLast('/') == MANIFEST) continue
                    if (++n > 5000) break
                    val name = safeName(e.name)
                    val part = File(dir, name)
                    val size = part.outputStream().use { o -> copyLimited(z, o, minOf(MAX_ENTRY, MAX_IMPORT - total)) }
                    if (size < 0) { total += part.length(); part.delete(); other++; if (total >= MAX_IMPORT) break; continue }
                    total += size
                    val f = if (BiosIdentify.worthReading(db, name, size)) BiosIdentify.identify(db, BiosSource(part), part.inputStream().use { BiosDb.sum(it) }) else null
                    when {
                        f == null || !f.usable -> other++
                        !known.add(f.sum.md5) -> had++
                        else -> {
                            val to = File(own, "$IMPORTED/${safeName(f.platforms.firstOrNull() ?: "Other")}")
                            var dest = File(to, safeName(f.name)); var i = 2
                            while (dest.exists()) dest = File(to, "${safeName(f.name).substringBeforeLast('.')} (${i++}).${f.name.substringAfterLast('.')}")
                            if (put(f, dest) == Put.MADE) added++ else throw java.io.IOException("Couldn't write ${dest.path}")
                        }
                    }
                    part.delete()
                }
            }
        } finally { dir.deleteRecursively() }
        return Imported(added, had, other)
    }

    /** Copies up to [max] bytes; -1 when there is more (the rest of the entry is skipped by the zip reader). */
    private fun copyLimited(i: InputStream, o: OutputStream, max: Long): Long {
        val b = ByteArray(64 * 1024); var n = 0L
        while (true) {
            val r = i.read(b)
            if (r < 0) return n
            n += r
            if (n > max) return -1
            o.write(b, 0, r)
        }
    }
}

object BiosManager {
    private const val STORAGE = "/storage/emulated/0"
    /** Folders people and frontends keep BIOS files in. */
    private val USUAL = listOf("bios", "Bios", "BIOS", "Download/bios", "Download/BIOS", "Emulation/bios", "Documents/bios")
    /** Folders emulators read. */
    private val EMULATORS = listOf("RetroArch/system", "ARMSX2/bios", "NetherSX2/bios", "AetherSX2/bios", "Flycast/data", "DuckStation/bios", "DraStic/system", "epsxe/bios", "yabause/bios", "dolphin-emu/GC")

    /** /storage/emulated/0/Voltcap/BIOS */
    fun folder(): File = File(AppStorage.rootFolder(), "BIOS")

    /** Folders you added (kept from the old BIOS check). */
    fun userFolders(c: Context): Set<String> =
        c.applicationContext.getSharedPreferences("bios_check", Context.MODE_PRIVATE).getStringSet("folders", emptySet()).orEmpty()

    fun setUserFolders(c: Context, folders: Set<String>) =
        c.applicationContext.getSharedPreferences("bios_check", Context.MODE_PRIVATE).edit().putStringSet("folders", folders).apply()

    fun canWrite(): Boolean = AppStorage.canUseRootFolder()

    private fun installed(c: Context): Set<String> {
        val pm = c.packageManager
        return (EmulatorRegistry.known.map { it.packageName } + EmulatorSettingsStore(c).loadAll().values.mapNotNull { it.packageName }).distinct()
            .filter { p -> p !in EmulatorCatalog.BORROWED_NAMES && runCatching { pm.getApplicationInfo(p, 0).enabled }.getOrDefault(false) }.toSet()
    }

    /** RetroArch's own system folder: from its settings file where this handheld lets Voltcap read it, else the usual one. */
    private fun raSystem(pkg: String): File? {
        val cfg = "$STORAGE/Android/data/$pkg/files/retroarch.cfg"
        val text = runCatching { File(cfg).readText() }.getOrNull()
            ?: if (Regex("[A-Za-z0-9_.]+").matches(pkg)) com.shelf.launcher.device.RootShell.exec("grep system_directory $cfg") else null
        text?.let { BiosEmulators.systemDirectory(it) }?.let { return File(it).takeIf { d -> d.isDirectory && !d.path.contains("/Android/data/") } }
        return File(STORAGE, "RetroArch").takeIf { it.isDirectory }?.let { File(it, "system") }
    }

    /** 910 (Volt IQ): what the last check found, for this run of Voltcap (null: not looked yet). */
    @Volatile var last: BiosReport? = null
        internal set

    /** Blocking: call off the main thread. */
    fun check(c: Context, platforms: Collection<String>, romRoot: String, progress: (Int) -> Unit = {}): BiosReport {
        val db = BiosDb.load(c)
        val storage = File(STORAGE)
        val ra = HashMap<String, File?>()
        val targets = BiosEmulators.targets(db, platforms, EmulatorSettingsStore(c).loadAll(), installed(c), storage) { p -> ra.getOrPut(p) { raSystem(p) } }
        val inUse = (EMULATORS.map { File(storage, it) } + targets.flatMap { it.places }).filter { it.isDirectory }.distinct()
        val roms = listOf(romRoot).filter { it.isNotBlank() }.map { File(it) }
        val mine = (USUAL.map { File(storage, it) } + roms.flatMap { listOf(File(it, "bios"), File(it, "BIOS")) } + userFolders(c).map { File(it) }).filter { it.isDirectory }.distinct()
        val places = BiosEngine.Places(folder(), inUse, mine, roms)
        return BiosEngine.report(targets, BiosEngine.scan(db, places, BiosEngine.Sums(File(c.filesDir, "bios_sums.json")), progress)).also { last = it }
    }

    fun setUp(report: BiosReport): BiosSetup = BiosEngine.setUp(report, folder())

    fun export(c: Context, report: BiosReport, to: Uri): Int =
        (c.contentResolver.openOutputStream(to, "wt") ?: throw java.io.IOException("That place can't be written")).use { BiosEngine.export(report, it) }

    fun import(c: Context, report: BiosReport, from: Uri): BiosEngine.Imported =
        (c.contentResolver.openInputStream(from) ?: throw java.io.IOException("That file can't be opened")).use { BiosEngine.import(BiosDb.load(c), it, folder(), report.found, c.cacheDir) }
}
