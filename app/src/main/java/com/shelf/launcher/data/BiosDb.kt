package com.shelf.launcher.data

import com.google.gson.JsonParser
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

/**
 * Update 820 (BIOS Manager): what the emulators ask for and how a file is recognised. The facts (names, folders, sizes,
 * checksums) are libretro's own published lists, generated into assets/bios/requirements.json by
 * tools/bios/gen_requirements.py. No BIOS content is in Voltcap and nothing here downloads any.
 */
class BiosDb(val cores: Map<String, List<Need>>, val files: List<Known>) {
    /** One file a RetroArch core asks for: [path] inside its system folder. */
    data class Need(val path: String, val what: String, val optional: Boolean, val platforms: List<String>)

    /** One known good file. The same content can be listed under several names. */
    data class Known(val name: String, val platforms: List<String>, val size: Long, val md5: String, val sha1: String) {
        val base: String get() = name.substringAfterLast('/')
    }

    private val byMd5 = files.groupBy { it.md5 }
    private val byName = files.groupBy { it.name.lowercase() }
    private val byBase = files.groupBy { it.base.lowercase() }
    val sizes: Set<Long> = files.mapTo(HashSet()) { it.size }

    fun known(sum: Sum): List<Known> = byMd5[sum.md5].orEmpty().filter { it.size == sum.size && (it.sha1.isEmpty() || it.sha1 == sum.sha1) }
    fun named(base: String): List<Known> = byBase[base.lowercase()].orEmpty()

    /** The checksums that satisfy the file [path] (its own entry first, else every entry with its name). */
    fun accepted(path: String): Set<String> =
        (byName[path.lowercase()] ?: byBase[path.substringAfterLast('/').lowercase()]).orEmpty().mapTo(LinkedHashSet()) { it.md5 }

    /** A file's content, summed up. */
    data class Sum(val size: Long, val md5: String, val sha1: String)

    companion object {
        fun parse(json: String): BiosDb {
            val o = JsonParser.parseString(json).asJsonObject
            fun com.google.gson.JsonObject.list(k: String) = getAsJsonArray(k).map { it.asString }
            return BiosDb(
                o.getAsJsonObject("cores").entrySet().associate { (core, list) ->
                    core to list.asJsonArray.map { it.asJsonObject }.map { Need(it["f"].asString, it["d"].asString, it["o"].asInt == 1, it.list("p")) }
                },
                o.getAsJsonArray("files").map { it.asJsonObject }
                    .map { Known(it["n"].asString, it.list("p"), it["s"].asLong, it["m"].asString, it["h"].asString) }
            )
        }

        @Volatile private var loaded: BiosDb? = null

        fun load(c: android.content.Context): BiosDb = loaded
            ?: parse(c.applicationContext.assets.open("bios/requirements.json").bufferedReader().use { it.readText() }).also { loaded = it }

        fun sum(input: InputStream): Sum {
            val md5 = MessageDigest.getInstance("MD5")
            val sha1 = MessageDigest.getInstance("SHA-1")
            val buf = ByteArray(128 * 1024)
            var n = 0L
            while (true) {
                val r = input.read(buf)
                if (r < 0) break
                md5.update(buf, 0, r); sha1.update(buf, 0, r); n += r
            }
            fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(java.util.Locale.ROOT, it) }
            return Sum(n, hex(md5.digest()), hex(sha1.digest()))
        }
    }
}

/** How sure Voltcap is of a file. */
enum class BiosGrade {
    /** Size and checksums are those of a known good copy. */
    VERIFIED,
    /** No public checksum can settle it (it differs per console or per emulator version), but its content is of the right kind. */
    LOOKS_RIGHT,
    /** It has a BIOS file's name but not its content. Never used. */
    WRONG
}

/** Where a file was found: on its own, or inside a zip of BIOS files ([entry]). */
data class BiosSource(val file: File, val entry: String? = null) {
    val name: String get() = (entry ?: file.name).substringAfterLast('/')
    val shown: String get() = file.path.removePrefix("/storage/emulated/0/") + (entry?.let { " > $it" } ?: "")

    fun <T> read(block: (InputStream) -> T): T =
        if (entry == null) file.inputStream().buffered().use(block)
        else java.util.zip.ZipFile(file).use { z -> z.getInputStream(z.getEntry(entry) ?: throw java.io.FileNotFoundException(entry)).buffered().use(block) }
}

data class BiosFound(
    val source: BiosSource, val sum: BiosDb.Sum, val grade: BiosGrade,
    /** The name emulators know it by; for a file without a public checksum, its own. */
    val name: String,
    val platforms: List<String>,
    /** What it is, or for a wrong file what is wrong with it. */
    val note: String,
    /** In Voltcap's own BIOS folder or in an emulator's folder - a copy in use, never counted as a duplicate. */
    val inUse: Boolean = false,
    /** Never offered for deletion: in an emulator's own folder, or beside your games (an arcade set there belongs to them). */
    val fixed: Boolean = false
) {
    /** You may delete it from the BIOS Manager. A zip's inside is left alone. */
    val deletable: Boolean get() = !fixed && source.entry == null
    val usable: Boolean get() = grade != BiosGrade.WRONG
}

/** Recognises one file by its content (pure; the scan feeds it). */
object BiosIdentify {
    private val DS_FIRMWARE = setOf(128L * 1024, 256L * 1024, 512L * 1024)
    private const val PS2_SIZE = 4L * 1024 * 1024
    private const val PS2_BIG = 8L * 1024 * 1024
    private val PER_CONSOLE = mapOf("dsi_nand.bin" to "NDS", "dsi_firmware.bin" to "NDS")
    /** Games of these kinds share the BIOS files' sizes; they are only looked at when they carry a BIOS file's name. */
    private val GAMES = setOf(
        "gb", "gbc", "gba", "nes", "sfc", "smc", "md", "gen", "smd", "z64", "n64", "v64", "nds", "a26", "a78", "lnx", "ngp", "ngc", "ws", "wsc",
        "sav", "srm", "state", "png", "jpg", "jpeg", "webp", "mp3", "mp4", "ogg", "txt", "xml", "cue", "chd", "iso", "pbp", "cso", "rvz", "apk"
    )

    /** Whether a file is worth reading at all, by its name and size only. */
    fun worthReading(db: BiosDb, name: String, size: Long): Boolean {
        val n = name.lowercase()
        if (size <= 0) return false
        if (n in PER_CONSOLE || db.named(n).isNotEmpty() || isFirmwareName(n)) return true
        if (n.substringAfterLast('.', "") in GAMES) return false
        return size in db.sizes || size == PS2_SIZE || (size == PS2_BIG && n.contains("scph"))
    }

    private fun isFirmwareName(n: String) = n.contains("firmware") && n.endsWith(".bin")

    /** Null: not a BIOS file, nothing to say about it. */
    fun identify(db: BiosDb, source: BiosSource, sum: BiosDb.Sum): BiosFound? {
        val name = source.name
        db.known(sum).takeIf { it.isNotEmpty() }?.let { k ->
            // (Its own name when that is one of the right ones, else the plainest.)
            val best = k.firstOrNull { it.base.equals(name, true) } ?: k.minBy { it.name.count { c -> c == '/' } }
            return BiosFound(source, sum, BiosGrade.VERIFIED, best.base, k.flatMap { it.platforms }.distinct(), "Known good copy")
        }
        val low = name.lowercase()
        if (sum.size == PS2_SIZE || sum.size == PS2_BIG) ps2Version(runCatching { source.read { it.readBytes() } }.getOrNull() ?: return null)?.let {
            return BiosFound(source, sum, BiosGrade.LOOKS_RIGHT, name, listOf("PS2"), "PlayStation 2 BIOS $it")
        }
        if (isFirmwareName(low) && sum.size in DS_FIRMWARE && !low.startsWith("dsi") && dsFirmware(source))
            return BiosFound(source, sum, BiosGrade.LOOKS_RIGHT, "firmware.bin", listOf("NDS"), "DS firmware: every console's is different, there is no checksum for it")
        PER_CONSOLE[low]?.let { return BiosFound(source, sum, BiosGrade.LOOKS_RIGHT, low, listOf(it), "Every console's is different, there is no checksum for it") }
        val named = db.named(name)
        if (named.isEmpty()) return null
        if (low.endsWith(".zip")) {
            val ok = source.entry != null || runCatching { java.util.zip.ZipFile(source.file).use { it.size() > 0 } }.getOrDefault(false)
            return if (ok) BiosFound(source, sum, BiosGrade.LOOKS_RIGHT, named.first().base, named.flatMap { it.platforms }.distinct(), "The set's version isn't in the public list; emulator updates change it")
            else BiosFound(source, sum, BiosGrade.WRONG, named.first().base, named.flatMap { it.platforms }.distinct(), "The zip is damaged")
        }
        val sizes = named.map { it.size }.distinct()
        return BiosFound(source, sum, BiosGrade.WRONG, named.first().base, named.flatMap { it.platforms }.distinct(),
            if (sum.size !in sizes) "Wrong size: ${sum.size} bytes, should be ${sizes.joinToString(" or ")}" else "Not a known good copy: its checksum is in no list")
    }

    /** A PlayStation 2 BIOS names its own version, the way PCSX2 reads it: ROMVER in the image's file table. "v02.20 (USA)". */
    fun ps2Version(b: ByteArray): String? {
        fun name(at: Int) = buildString { for (i in 0 until 10) { val c = b[at + i].toInt(); if (c == 0) break; append(c.toChar()) } }
        var dir = 0
        val end = minOf(b.size - 16, 512 * 1024)
        while (dir <= end && !(b[dir] == 'R'.code.toByte() && name(dir) == "RESET")) dir += 16
        if (dir > end) return null
        var at = dir; var offset = 0L
        while (at + 16 <= b.size) {
            val n = name(at)
            if (n.isEmpty()) return null
            val size = (0..3).fold(0L) { v, i -> v or ((b[at + 12 + i].toLong() and 0xff) shl (8 * i)) }
            if (n == "ROMVER") {
                if (offset + 14 > b.size) return null
                val v = String(b, offset.toInt(), 14, Charsets.US_ASCII)
                if (!Regex("\\d{4}[A-Z]{2}\\d{8}").matches(v)) return null
                val region = when (v[4]) { 'J' -> "Japan"; 'A' -> "USA"; 'E' -> "Europe"; 'H' -> "Asia"; 'C' -> "China"; 'R' -> "Russia"; else -> "test or arcade" }
                return "v${v.take(2)}.${v.substring(2, 4)} ($region)"
            }
            offset += (size + 15) / 16 * 16
            if (offset > b.size) return null
            at += 16
        }
        return null
    }

    /** DS firmware carries "MAC" + a letter at byte 8. */
    private fun dsFirmware(s: BiosSource): Boolean = runCatching {
        s.read { i -> val h = ByteArray(12); var n = 0; while (n < 12) { val r = i.read(h, n, 12 - n); if (r < 0) break; n += r }; n == 12 && String(h, 8, 3, Charsets.US_ASCII) == "MAC" }
    }.getOrDefault(false)
}
