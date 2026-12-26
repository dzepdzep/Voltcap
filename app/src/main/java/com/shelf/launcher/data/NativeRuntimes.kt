package com.shelf.launcher.data

import java.io.File

/**
 * Native runtimes for the existing Switch / Switch 2 platforms (owner 25 Nov 23:41: "Peanuts Native: existing Nintendo Switch
 * platform. Banana Native: existing Nintendo Switch 2 platform ... selectable as alternative external runtimes for compatible
 * games, including per-game selection"). No platform of their own and no new game records: they are two more emulators in
 * [EmulatorCatalog] for "Switch" / "Switch2", picked per console or per game like any other.
 *
 * Their documented frontend entry points (read from the official sources, 25 Nov 2026):
 * - Banana Native (git.eden-emu.dev/moceure/BananaNative, android/FRONTENDS.md): release package `dev.bananative.android`,
 *   component `dev.bananative.android/dev.bananative.android.Launch` (an alias of FrontendLaunch with no intent filters).
 * - Peanuts Native (github.com/igawa6/peanuts-native, peanuts/docs/LAUNCHERS.md, release 0.1.8): release package
 *   `dev.nxnative.android.peanuts`, build-stable component `dev.peanuts.launch.LaunchActivity`.
 * Both take the extra `game` with the file's path ("the most reliable form"), a `.nup` (github.com/a55uka/nup) or a game
 * folder; anything that still needs the user (Prepare, shaders, All files access) opens the runtime's own Home.
 */
object NativeRuntimes {
    const val BANANA_PACKAGE = "dev.bananative.android"
    const val BANANA_ACTIVITY = "dev.bananative.android.Launch"
    const val PEANUTS_PACKAGE = "dev.nxnative.android.peanuts"
    /** 816: Joey64 (N64 + 64DD), github.com/JoeysRetroHandhelds/joey64 "Frontends": VIEW, content:// + read grant, no extras. */
    const val JOEY64_PACKAGE = "com.joeysretro.joey64"
    const val JOEY64_ACTIVITY = "com.joeysretro.joey64.MainActivity"
    /** Emulators that can't open a file:// link: they only ever get the shared content:// one. */
    val CONTENT_URI_ONLY = setOf(JOEY64_PACKAGE)
    const val PEANUTS_ACTIVITY = "dev.peanuts.launch.LaunchActivity"
    /** The extra both take with the game's path. */
    const val GAME_EXTRA = "game"
    /** Their single-file game format. */
    const val NUP = "nup"
    /**
     * The per-game entry file Peanuts Native keeps in a frontend folder for every game that is ready to play (its
     * `peanuts/docs/LAUNCHERS.md` "Frontend folder", read 3 Dec 2026): named `<game name> [<title ID>].nutshell`, two lines of
     * text - `Peanuts Native <application ID>` and the title ID. Started like a `.nup` (extra [GAME_EXTRA] = its path); the app
     * then starts the game by its title ID (a ready game at once, else its Home with that game).
     */
    const val NUTSHELL = "nutshell"
    /** The extra for a game already in the runtime's library, by its 16-hex-digit title ID (documented; launches here use [GAME_EXTRA]). */
    const val TITLE_ID_EXTRA = "title_id"
    /** The files a native runtime opens as they are. */
    val OWN_FORMATS = setOf(NUP, NUTSHELL)

    private val TITLE_ID = Regex("""\[([0-9A-Fa-f]{16})\]""")
    private val TITLE_ID_LINE = Regex("""^\s*([0-9A-Fa-f]{16})\s*$""")

    /** The title ID in a file name's brackets ("Game [0100F43008C44000][v0].nsp"), upper case, or null. */
    fun titleIdIn(name: String): String? = TITLE_ID.find(name)?.groupValues?.get(1)?.uppercase()

    /** A `.nutshell`'s title ID: from its name, else its text's second line (the doc: "starts the game even when someone renamed the file"). */
    fun nutshellTitleId(name: String, text: String?): String? =
        titleIdIn(name) ?: text?.lineSequence()?.drop(1)?.firstOrNull()?.let { TITLE_ID_LINE.find(it)?.groupValues?.get(1)?.uppercase() }

    /** The application ID on a `.nutshell`'s first line ("Peanuts Native <application ID>"), or null when the file isn't one. */
    fun nutshellApp(text: String?): String? =
        text?.lineSequence()?.firstOrNull()?.trim()?.removePrefix("﻿")?.takeIf { it.startsWith("Peanuts Native ") }
            ?.removePrefix("Peanuts Native ")?.trim()?.takeIf { it.isNotEmpty() }

    /** The console a `.nutshell` belongs to when no folder says it: Banana Native's entries are Switch 2 games, the rest Switch. */
    fun nutshellPlatform(text: String?): String? = when (nutshellApp(text)) {
        null -> null
        BANANA_PACKAGE -> "Switch2"
        else -> "Switch"
    }

    /** A title ID and its update's (base ...000, update ...800) are the same game; DLC IDs are left as they are. */
    fun baseTitleId(id: String): String = if (id.length == 16 && id.endsWith("800")) id.dropLast(3) + "000" else id

    val PACKAGES = setOf(BANANA_PACKAGE, PEANUTS_PACKAGE)

    fun isNative(packageName: String?): Boolean = packageName != null && packageName in PACKAGES

    /**
     * The file a native runtime is given for a library game. A `.nup` or a game folder as it is; a game listed by its
     * `.nsp` / `.xci` (the record, its artwork and settings stay as they are) gets the `.nup` of the same name beside it
     * when there is one - the runtimes' frontend entry only opens `.nup` files and game folders. Else the path unchanged
     * (the runtime then says itself what it needs). Any other emulator: unchanged. [exists] is for tests.
     */
    fun romFor(packageName: String?, romPath: String, exists: (File) -> Boolean = { it.isFile }): String {
        if (!isNative(packageName)) return romPath
        val f = File(romPath)
        if (f.extension.lowercase() in OWN_FORMATS || f.isDirectory) return romPath
        val dir = f.parentFile ?: return romPath
        val base = f.nameWithoutExtension
        for (ext in listOf(NUP, NUP.uppercase())) {
            val nup = File(dir, "$base.$ext")
            if (exists(nup)) return nup.path
        }
        return romPath
    }

    /** True when a game's file can go to a native runtime as it is or through its `.nup` beside it. */
    fun compatible(romPath: String, exists: (File) -> Boolean = { it.isFile }): Boolean {
        val f = File(romPath)
        return f.extension.lowercase() in OWN_FORMATS || f.isDirectory ||
            romFor(PEANUTS_PACKAGE, romPath, exists) != romPath
    }

    /**
     * 813 (owner: "NUP scanning and duplicate prevention"): the `.nutshell` entries that are the same game as another file of the
     * scan - the same title ID (an update's counts as its base game's), in any folder. Peanuts' entry points at a game it built
     * from a dump or `.nup`; where that file is in the library too, the entry would be a second record of one game. [files]:
     * (path, its title ID or null); the `.nutshell`s are found by extension. Returns each entry to leave out with the file it repeats.
     */
    fun nutshellDuplicates(files: List<Pair<String, String?>>): Map<String, String> {
        val others = HashMap<String, String>()
        files.filter { !it.first.endsWith(".$NUTSHELL", true) }.forEach { (p, id) -> if (id != null) others.putIfAbsent(baseTitleId(id), p) }
        val seen = HashMap<String, String>()
        val out = LinkedHashMap<String, String>()
        files.filter { it.first.endsWith(".$NUTSHELL", true) }.forEach { (p, id) ->
            val key = id?.let { baseTitleId(it) } ?: return@forEach
            val twin = others[key] ?: seen[key]
            if (twin != null) out[p] = twin else seen[key] = p
        }
        return out
    }

    /**
     * 813: the runtime a `.nutshell` entry opens in - the app named on its first line ([appId]; Peanuts Native's release when the
     * file says nothing). An entry is that app's own (LAUNCHERS.md: "the first line is how the app knows the file is its own"), so
     * it never goes to another Switch emulator: Banana Native by its component, any other build by Peanuts' fixed alias
     * `<applicationId>/dev.peanuts.launch.LaunchActivity` ("the alias name is fixed; only the package before the `/` changes").
     * The entry's path in [GAME_EXTRA], as the doc's `am start ... -e game "<...>.nutshell"`.
     */
    fun nutshellConfig(platform: String, appId: String?): EmulatorConfig {
        val pkg = appId ?: PEANUTS_PACKAGE
        val activity = if (pkg == BANANA_PACKAGE) BANANA_ACTIVITY else PEANUTS_ACTIVITY
        return EmulatorConfig(platform = platform, mode = LaunchMode.EXPLICIT_INTENT, packageName = pkg, activityClassName = activity,
            romExtraKey = GAME_EXTRA, romFormat = RomFormat.FILE_PATH)
    }

    private val apps = java.util.concurrent.ConcurrentHashMap<String, String>()

    /** 840: the app a `.nutshell` entry opens in (its first line, read once; Peanuts Native when the file says nothing). */
    fun appOf(nutshell: String): String = apps.getOrPut(nutshell) {
        nutshellApp(runCatching { File(nutshell).bufferedReader().use { it.readLine() } }.getOrNull()) ?: PEANUTS_PACKAGE
    }

    /** 813: a game recorded by its `.nutshell` entry is launched by the entry's own app, whatever emulator its console uses. */
    fun isNutshell(romPath: String?): Boolean = romPath?.endsWith(".$NUTSHELL", ignoreCase = true) == true

    /** 813: what a native runtime does with a game, from the documented facts only (never guessed from the title). */
    enum class Readiness { OWN_ENTRY, OPENS, PREPARE }

    /**
     * 813 (checklist "compatibility filtering"): [romPath] given to a native runtime - its own `.nutshell` entry ([Readiness.OWN_ENTRY]),
     * a `.nup`, a game folder or a dump with its `.nup` beside it (opens it: [Readiness.OPENS]), else a dump the runtime has to prepare
     * first ([Readiness.PREPARE] - per LAUNCHERS.md it then "opens Home with that game instead of failing silently").
     */
    fun readiness(romPath: String, exists: (File) -> Boolean = { it.isFile }): Readiness = when {
        isNutshell(romPath) -> Readiness.OWN_ENTRY
        compatible(romPath, exists) -> Readiness.OPENS
        else -> Readiness.PREPARE
    }

    /** 813: the note the game's Emulator section shows for [runtimeName] (null where nothing needs saying). */
    fun readinessNote(r: Readiness, runtimeName: String): String? = when (r) {
        Readiness.OWN_ENTRY -> "This game is $runtimeName's own entry: it always opens in $runtimeName, whatever emulator is picked."
        Readiness.OPENS -> null
        Readiness.PREPARE -> "$runtimeName opens its own Home with this game first, to prepare it (it plays .nup files and the games it has prepared)."
    }
}
