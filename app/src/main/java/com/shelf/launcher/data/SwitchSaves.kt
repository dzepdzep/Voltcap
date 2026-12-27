package com.shelf.launcher.data

import android.content.Context
import java.io.File
import java.io.RandomAccessFile

/**
 * Update 840: a Switch runtime's saves folder in the existing Drive sync (Peanuts Native; [SaveKind.SWITCH]). Path parsing and
 * read-only checks; the copying, conflicts and backups are [CloudSync]'s, as for every other folder.
 *
 * The layout, from Peanuts Native's own documentation (`peanuts-docs/players/faq/saves-and-users.md` and
 * `peanuts-docs/development/android/TESTING.md`, read 26 Dec 2026, release 0.2.3): inside the saves folder
 * - `<title ID>/` the first user's save,
 * - `<title ID>_user_<their ID>/` another user's save,
 * - `<title ID>_device/` the device save,
 * all beside each other. Each of these folders is one save here: its files never come from two devices at once.
 */
internal object SwitchSaves {

    enum class Owner { MAIN, USER, DEVICE }

    /** One save folder: [folder] as it's called, [titleId] upper case, [user] the other user's ID ([Owner.USER] only). */
    data class Save(val folder: String, val titleId: String, val owner: Owner, val user: String? = null) {
        /** "Save data", "Device save", "Save data of user 2". */
        val label: String get() = when (owner) {
            Owner.MAIN -> "Save data"
            Owner.DEVICE -> "Device save"
            Owner.USER -> "Save data of user $user"
        }
    }

    private val SAVE_FOLDER = Regex("""([0-9A-Fa-f]{16})(?:_(device)|_user_(.+))?""", RegexOption.IGNORE_CASE)

    /**
     * The working files Peanuts Native keeps beside its saves and asks sync apps to leave out - its list, in full:
     * `*.lock`, `*.work`, `*.new`, `*.re`, `*.restore`, `*.restore-set`, `*.old`, `*.pend1`, `*.pend2` and `.*.copying`.
     */
    private val WORKING = setOf("lock", "work", "new", "re", "restore", "restore-set", "old", "pend1", "pend2")

    /** The end of the name of a file this app is still writing ([FileTree.write]). */
    private const val PART = ".voltcap-part"

    /** A file or folder name that is one of those. */
    fun isWorking(name: String): Boolean =
        ('.' in name && name.substringAfterLast('.').lowercase() in WORKING) || (name.startsWith(".") && name.endsWith(".copying", true))

    /** The save folder [name] is, or null (working copies such as "<title ID>.work" aren't saves). */
    fun saveFolder(name: String): Save? {
        if (isWorking(name)) return null
        val m = SAVE_FOLDER.matchEntire(name) ?: return null
        val id = m.groupValues[1].uppercase()
        // Titles start with 01; 0000000000000000 and system titles' folders are no game's save.
        if (!id.startsWith("01")) return null
        val user = m.groupValues[3]
        return when {
            m.groupValues[2].isNotEmpty() -> Save(name, id, Owner.DEVICE)
            user.isNotEmpty() -> Save(name, id, Owner.USER, user)
            else -> Save(name, id, Owner.MAIN)
        }
    }

    /** The save [rel] (a path inside the saves folder) belongs to; null for anything that isn't a game's save file. */
    fun saveOf(rel: String): Save? {
        val parts = rel.split('/')
        // (A game may start its own files' names with a dot: only the documented working files, and this app's own, are left out.)
        if (parts.size < 2 || parts.any { it.isEmpty() || isWorking(it) || it.endsWith(PART) }) return null
        return saveFolder(parts.first())
    }

    /** Whether [names] (the folders in a folder) are a saves folder's: at least one save, and nothing but saves and their working files. */
    fun looksLikeSaves(names: List<String>): Boolean =
        names.any { saveFolder(it) != null } && names.all { saveFolder(it) != null || isWorking(it) || it.startsWith(".") }

    /**
     * Whether [dir] is a saves folder. A folder of mods, updates or texture packs is sorted by title ID as well, so one only
     * counts when it's called something with "save" in it and isn't a backup.
     */
    fun isSavesFolder(dir: File): Boolean {
        val name = dir.name.lowercase()
        if ("save" !in name && "peanuts" !in name || "backup" in name || isStateFolder(dir.path)) return false
        return looksLikeSaves(dir.listFiles { f -> f.isDirectory }?.map { it.name } ?: return false)
    }

    /** The first saves folder up to two levels below [roots] ("Peanuts saves", "Switch/saves"); Android's own folder is left out. */
    fun find(roots: List<File>): File? {
        fun dirs(d: File) = d.listFiles { f -> f.isDirectory && !f.name.startsWith(".") && !f.name.equals("Android", true) }.orEmpty().sortedBy { it.name.lowercase() }
        val top = roots.flatMap { dirs(it) }
        return top.firstOrNull { isSavesFolder(it) } ?: top.asSequence().flatMap { dirs(it).asSequence() }.firstOrNull { isSavesFolder(it) }
    }

    /**
     * A game's title ID: from its file name's brackets, a `.nutshell`'s second line, or the `.nutshell` of the same name beside
     * it. Null when nothing says it (never guessed from the title).
     */
    fun titleIdOf(romPath: String?): String? {
        val f = File(romPath ?: return null)
        NativeRuntimes.titleIdIn(f.name)?.let { return NativeRuntimes.baseTitleId(it) }
        val entry = if (f.extension.equals(NativeRuntimes.NUTSHELL, true)) f else File(f.parentFile, f.nameWithoutExtension + "." + NativeRuntimes.NUTSHELL)
        val text = runCatching { entry.takeIf { it.isFile }?.bufferedReader()?.use { r -> listOfNotNull(r.readLine(), r.readLine()).joinToString("\n") } }.getOrNull()
            ?: return null
        return NativeRuntimes.nutshellTitleId(entry.name, text)?.let { NativeRuntimes.baseTitleId(it) }
    }

    /** Whether [rel] is a save (any user's, or the device's) of the title [titleId]. */
    fun isOf(rel: String, titleId: String): Boolean = saveOf(rel)?.let { NativeRuntimes.baseTitleId(it.titleId) == titleId } == true

    /**
     * Whether a game has the save folder [save] of [root] open: while it runs it holds a lock on `<save>.lock` beside it (the
     * same check Peanuts Native makes before a backup or restore). Asks for that lock and gives it straight back. False
     * when there is no such file or it can't be asked: the session and [EmulatorGuard] rules still apply then.
     */
    fun inUse(root: File, save: String): Boolean {
        val f = File(root, "$save.lock")
        if (!f.isFile) return false
        return try {
            RandomAccessFile(f, "rw").use { r ->
                val lock = r.channel.tryLock() ?: return true
                lock.release()
                false
            }
        } catch (e: java.nio.channels.OverlappingFileLockException) {
            true
        } catch (e: Exception) {
            false
        }
    }

    /** A save written less than this long ago may still be in the middle of it: it waits for the next look. */
    const val SETTLE_MS = 5_000L

    /** The saves (folder names) with a file written within [SETTLE_MS] of [now]. */
    fun unsettled(local: Map<String, LocalEntry>, now: Long): Set<String> =
        local.entries.filter { now - it.value.modified in 0 until SETTLE_MS }.mapNotNullTo(HashSet()) { saveOf(it.key)?.folder }

    /**
     * 852 (D747): one file of a save as this device has it ([here]), as Drive has it ([drive]) and as both had it at the last sync ([last]),
     * as checksums; null = no such file. [gone]: it was already away here at the last sync (the game took it away, or your choice left it out).
     */
    data class Sides(val here: String?, val drive: String?, val last: String?, val gone: Boolean = false)

    /** What the sync does with one file. [AWAY]: Drive has it, this save doesn't any more, and it isn't fetched. [ASK]: the whole save waits for the player. */
    enum class Do { SAME, SEND, FETCH, AWAY, ASK }

    /**
     * 852 (D747): what to do with a save, judged on all its files at once ([files]: every file either side has, or had). A game's save is one
     * thing: it comes from one device whole, or the player is asked - never some files from here and some from there. Judged file by
     * file, a file the game had taken away here and that changed there was skipped while the rest came down, and one only one side had
     * was copied after the player had picked the other side's save. Pure.
     */
    fun plan(files: Map<String, Sides>): Map<String, Do> {
        val here = files.values.any { it.here != null }; val there = files.values.any { it.drive != null }
        // (Not one file here - a new device, the app installed again - or none in Drive: all of it comes, or goes.)
        if (!here) return files.filterValues { it.drive != null }.mapValues { Do.FETCH }
        if (!there) return files.filterValues { it.here != null }.mapValues { Do.SEND }
        val changedHere = files.values.any { it.here != it.drive && (if (it.here == null) it.last != null && !it.gone else it.gone || it.here != it.last) }
        val changedThere = files.values.any { it.drive != null && it.here != it.drive && it.drive != it.last }
        // (837: a save that is suddenly empty asks first, both ways.)
        val emptied = files.values.any { it.here != null && it.drive != null && CloudSync.emptied(it.here, it.drive) }
        fun of(f: Sides, ask: Boolean) = when {
            f.here == f.drive -> Do.SAME
            ask -> Do.ASK
            f.here == null -> if (f.drive == f.last) Do.AWAY else Do.FETCH
            f.drive == null || f.drive == f.last -> Do.SEND
            else -> Do.FETCH
        }
        val known = files.filterValues { it.here != null || it.drive != null }
        // (Some up and some down is a mixture too: a file that went missing in Drive beside a newer one there.)
        val steps = known.values.map { of(it, false) }.toSet()
        val ask = emptied || changedHere && changedThere || Do.SEND in steps && Do.FETCH in steps
        // (A newer save from Drive comes with all of its files, also one that went away here before: over there it is part of it.)
        return known.mapValues { (_, f) -> of(f, ask).let { if (it == Do.AWAY && Do.FETCH in steps) Do.FETCH else it } }
    }

    /** What settling a save does with one file. The version that isn't kept is put aside first (PARK_...); [AWAY]: Drive keeps it, this save goes without it. */
    enum class Settle { SAME, FETCH, PARK_FETCH, PARK_REMOVE, SEND, PARK_SEND, PARK_AWAY }

    /** 852 (D747): the player picked Drive's save ([useDrive]) or this device's: every file of it, also those only one side has. Pure. */
    fun settle(files: Map<String, Sides>, useDrive: Boolean): Map<String, Settle> = files.filterValues { it.here != null || it.drive != null }.mapValues { (_, f) ->
        when {
            f.here == f.drive -> Settle.SAME
            useDrive -> if (f.drive == null) Settle.PARK_REMOVE else if (f.here == null) Settle.FETCH else Settle.PARK_FETCH
            else -> if (f.here == null) Settle.PARK_AWAY else if (f.drive == null) Settle.SEND else Settle.PARK_SEND
        }
    }

    /** What to tell the player when Peanuts Native is installed but its saves can't be reached from here; null when all is well. */
    fun problem(context: Context, folders: List<SyncFolder>): String? {
        val pm = context.packageManager
        if (runCatching { pm.getPackageInfo(NativeRuntimes.PEANUTS_PACKAGE, 0) }.isFailure) return null
        val how = "In Peanuts Native's own settings, open Library › Add folder › Saves and pick an empty folder on the device or the SD card"
        val mine = folders.firstOrNull { it.saveKind == SaveKind.SWITCH }
            ?: return "Peanuts Native is installed, but its saves aren't synced. $how, then add that folder here."
        if (mine.treeUri != null) return null
        val dir = File(mine.path)
        return when {
            !dir.isDirectory -> "Peanuts Native's saves folder (${mine.path}) isn't there any more. Press Change and pick it again."
            "/Android/data/" in mine.path && dir.listFiles().isNullOrEmpty() ->
                "Peanuts Native keeps its saves in its private folder, which Android hides from other apps. $how, then press Change here and pick the same one."
            else -> null
        }
    }
}
