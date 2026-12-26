package com.shelf.launcher.data

import java.io.File

/**
 * Walks a folder tree looking for files whose extension matches a known
 * platform, and turns each into a Game entry. This is deliberately simple —
 * extension-based platform detection and filename-derived titles — rather
 * than trying to match against a games database. Good enough to get a real
 * library on screen; swap in per-file metadata lookups later if you want
 * cleaner titles than "file name, underscores swapped for spaces."
 *
 * Multi-disc games (mainly PS1) are collapsed into a single entry using the
 * .m3u playlist format RetroArch and most PS1 cores already understand
 * natively for in-game disc swapping — this scanner doesn't invent its own
 * disc-switching, it just makes sure an .m3u exists and points at that
 * instead of individual disc files. Three cases:
 *   1. An .m3u already exists in the folder — its listed discs become one
 *      Game entry, and those disc files are excluded from the rest of the
 *      scan so they don't also show up individually.
 *   2. No .m3u exists, but files share a title with only a "(Disc N)" /
 *      "(Disk N)" / "(CD N)" style suffix differing — one is generated
 *      on disk next to the discs (only if that filename isn't already
 *      taken by something unrelated) and used as the entry.
 *   3. Anything left over is scanned as a normal single-file game, same as
 *      before.
 */
object RomScanner {

    /** Extensions that identify a system on their own. */
    private val extensionToPlatform = mapOf(
        "nes" to "NES", "fds" to "NES",
        "sfc" to "SNES", "smc" to "SNES",
        "gba" to "GBA",
        "gb" to "GB", "gbc" to "GBC",
        "z64" to "N64", "n64" to "N64", "v64" to "N64", "ndd" to "N64", // (816: 64DD disks; a .d64 only in an N64 / 64DD folder - it is also a C64 disk)
        "nds" to "NDS",
        "3ds" to "3DS", "cia" to "3DS", "cci" to "3DS", "cxi" to "3DS", "3dsx" to "3DS", // (Update 207: .cci / .cxi / .3dsx too)
        "gcm" to "GameCube", "rvz" to "GameCube",
        "wbfs" to "Wii",
        "cso" to "PSP",
        "gdi" to "Dreamcast", "cdi" to "Dreamcast",
        "md" to "Genesis", "gen" to "Genesis", "smd" to "Genesis",
        "sms" to "MasterSystem",
        "pce" to "PCEngine",
        "a26" to "Atari2600",
        "vb" to "VirtualBoy",
        "ws" to "WonderSwan", "wsc" to "WonderSwan",
        "ngp" to "NeoGeoPocket", "ngc" to "NeoGeoPocket",
        "nsp" to "Switch", "xci" to "Switch",
        "xiso" to "Xbox", // (hakuX: .iso / .xiso / .xiso.iso / .cso / .cci in an Xbox folder; .xiso on its own is Xbox)
        "wua" to "WiiU", "wux" to "WiiU", "rpx" to "WiiU",
        "gg" to "GameGear", "32x" to "32X",
        "lnx" to "Lynx", "j64" to "Jaguar", "a78" to "Atari7800",
        "vpk" to "PSVita", "p8" to "PICO8", "min" to "PokemonMini",
        "col" to "ColecoVision", "int" to "Intellivision", "vec" to "Vectrex",
    )

    /**
     * Extensions shared by several systems. A .chd could be PS1, PS2, Saturn,
     * Dreamcast or PC Engine CD; a .iso could be PS2, PSP, GameCube or Wii.
     * These can't be resolved by extension alone — the containing folder name
     * decides, which is how ROM collections are organised in practice and how
     * other frontends handle it.
     */
    private val ambiguousExtensions = setOf(
        "chd", "iso", "bin", "cue", "img", "mdf", "nrg", "ccd", "pbp", "zip", "7z"
    )

    /**
     * Folder names mapped to systems. Matched case-insensitively against the
     * ROM's parent folder (and its parents, walking up), so
     * /ROMs/PS2/game.chd resolves correctly where the extension can't.
     */
    private val folderAliasToPlatform: Map<String, String> = mapOf(
        "ps1" to "PS1", "psx" to "PS1", "playstation" to "PS1", "psone" to "PS1",
        "sony playstation" to "PS1",
        "ps2" to "PS2", "playstation2" to "PS2", "playstation 2" to "PS2",
        "sony playstation 2" to "PS2",
        "psp" to "PSP", "playstation portable" to "PSP",
        "psvita" to "PSVita", "vita" to "PSVita",
        "gc" to "GameCube", "gamecube" to "GameCube", "ngc" to "GameCube",
        "wii" to "Wii",
        "dc" to "Dreamcast", "dreamcast" to "Dreamcast",
        "saturn" to "Saturn", "segasaturn" to "Saturn",
        "segacd" to "SegaCD", "megacd" to "SegaCD", "scd" to "SegaCD", // (Update 207: ES-DE's "scd")
        "pcecd" to "PCEngine", "pcenginecd" to "PCEngine",
        "arcade" to "Arcade", "mame" to "Arcade", "fbneo" to "Arcade", "fba" to "Arcade",
        "neogeo" to "NeoGeo",
        "nes" to "NES", "famicom" to "NES",
        "snes" to "SNES", "superfamicom" to "SNES", "sfc" to "SNES",
        "n64" to "N64", "nintendo64" to "N64", "n64dd" to "N64", "64dd" to "N64",
        "gba" to "GBA", "gameboyadvance" to "GBA",
        "gb" to "GB", "gameboy" to "GB",
        "gbc" to "GBC", "gameboycolor" to "GBC",
        "nds" to "NDS", "ds" to "NDS",
        "3ds" to "3DS", "n3ds" to "3DS", "nintendo3ds" to "3DS", "nintendo 3ds" to "3DS", "new3ds" to "3DS", // (Update 207: ES-DE's "n3ds")
        "genesis" to "Genesis", "megadrive" to "Genesis", "md" to "Genesis",
        "mastersystem" to "MasterSystem", "sms" to "MasterSystem",
        "ps3" to "PS3", "playstation3" to "PS3", "playstation 3" to "PS3",
        "ps4" to "PS4", "playstation4" to "PS4", "playstation 4" to "PS4",
        "switch" to "Switch", "nintendoswitch" to "Switch", "nintendo switch" to "Switch",
        "peanutsnative" to "Switch", // (813: ES-DE's folder for Peanuts Native's entries - its LAUNCHERS.md example)
        "wiiu" to "WiiU", "wii u" to "WiiU",
        "xbox" to "Xbox", "xbox360" to "Xbox360", "xbox 360" to "Xbox360",
        "gamegear" to "GameGear", "gg" to "GameGear", "game gear" to "GameGear",
        "32x" to "32X", "sega32x" to "32X",
        "naomi" to "Naomi", "atomiswave" to "Atomiswave",
        "neogeocd" to "NeoGeoCD",
        "pcengine" to "PCEngine", "tg16" to "PCEngine", "turbografx16" to "PCEngine",
        "atari2600" to "Atari2600", "atari7800" to "Atari7800", "lynx" to "Lynx", "jaguar" to "Jaguar",
        "3do" to "3DO", "dos" to "DOS", "scummvm" to "ScummVM", "msx" to "MSX",
        "c64" to "C64", "commodore64" to "C64", "amiga" to "Amiga",
        "pico8" to "PICO8", "pico-8" to "PICO8", "pokemini" to "PokemonMini",
        "colecovision" to "ColecoVision", "intellivision" to "Intellivision", "vectrex" to "Vectrex",
        "virtualboy" to "VirtualBoy", "vb" to "VirtualBoy",
        "wonderswan" to "WonderSwan", "ngp" to "NeoGeoPocket", "neogeopocket" to "NeoGeoPocket",
    )

    /** The Voltcap console a folder name stands for ("psx", "Game Boy Advance"…), or null (RomM downloads, update 93). */
    fun platformForFolderName(name: String): String? {
        val n = name.trim().lowercase()
        return folderAliasToPlatform[n] ?: folderAliasToPlatform[n.replace(" ", "").replace("-", "").replace("_", "")]
    }

    /**
     * Resolves a file to a system: folder name first (the only thing that can
     * disambiguate shared disc formats), then extension, then nothing.
     */
    /**
     * Original Xbox: only disc images are games (hakuX's own scanner: .iso, .xiso, .xiso.iso, .cso, .cci). The MCPX boot
     * ROM, the flash BIOS (.bin) and the hard-disk image (.qcow2 / .img) that sit in the same folder are left out, so
     * they never show up as games.
     */
    private val XBOX_GAME_EXT = setOf("iso", "xiso", "cso", "cci")

    private fun platformFor(file: File, rootPath: String, deep: Boolean = false): String? {
        val p = platformFor0(file, rootPath, deep)
        return if (p == "Xbox" && file.extension.lowercase() !in XBOX_GAME_EXT) null else p
    }

    private fun platformFor0(file: File, rootPath: String, deep: Boolean): String? {
        val ext = file.extension.lowercase()
        val root = File(rootPath).absoluteFile

        // Deep search: a console folder anywhere on the way down counts, the
        // nearest one first — ROMs/Nintendo/SNES/game.sfc is SNES, not
        // "Nintendo"; ROMs/Sony/PS2/Japan/game.chd is PS2.
        if (deep) {
            var dir: File? = file.absoluteFile.parentFile
            while (dir != null && dir.absolutePath.startsWith(root.absolutePath) && dir.absolutePath != root.absolutePath) {
                val name = dir.name.lowercase().replace('_', ' ').replace('-', ' ').trim()
                val known = folderAliasToPlatform[name] ?: folderAliasToPlatform[name.replace(" ", "")]
                if (known != null) return known
                dir = dir.parentFile
            }
        }

        // The top-level folder under the scan root IS the console, by
        // convention: ROMs/PS2/game.chd, ROMs/Nintendo 64/game.z64. That's how
        // ROM collections are organised, and it's the only thing that can tell
        // a PS1 .chd from a PS2 .chd.
        val topFolder = topLevelFolderUnder(file, root)
        if (topFolder != null) {
            val name = topFolder.lowercase().replace('_', ' ').replace('-', ' ').trim()
            val known = folderAliasToPlatform[name] ?: folderAliasToPlatform[name.replace(" ", "")]
            // A recognised alias gets the canonical label ("ps2" -> "PS2");
            // anything else keeps the folder's own name, so an arbitrary
            // collection layout still groups correctly instead of collapsing
            // into "Disc".
            if (known != null) return known
            // (813: a .nutshell in a folder named otherwise - its own first line says whose entry it is: Switch / Switch 2)
            if (ext == NativeRuntimes.NUTSHELL) nutshellPlatformOf(file)?.let { return it }
            if (isLikelyRom(ext)) return topFolder
        }
        if (ext == NativeRuntimes.NUTSHELL) return nutshellPlatformOf(file)

        extensionToPlatform[ext]?.let { return it }
        if (ext in ambiguousExtensions) return "Disc"
        return null
    }

    /** 813: a `.nutshell`'s text (two short lines) - only read where it is needed. */
    private fun nutshellText(file: File): String? = runCatching { file.bufferedReader().use { r -> r.readLine()?.let { a -> a + "\n" + (r.readLine() ?: "") } } }.getOrNull()
    private fun nutshellPlatformOf(file: File): String? = NativeRuntimes.nutshellPlatform(nutshellText(file))

    /** Name of the first folder below [root] on this file's path, or null if
     * the file sits directly in the root. */
    private fun topLevelFolderUnder(file: File, root: File): String? {
        var candidate: File? = file.absoluteFile.parentFile
        var lastName: String? = null
        while (candidate != null && candidate.absolutePath.startsWith(root.absolutePath)) {
            if (candidate.absolutePath == root.absolutePath) return lastName
            lastName = candidate.name
            candidate = candidate.parentFile
        }
        return lastName
    }

    /** Guards against every stray folder becoming a "console" — only files
     * that look like ROMs adopt their folder's name as a platform. */
    private fun isLikelyRom(ext: String): Boolean =
        ext.isNotBlank() && (ext in ambiguousExtensions || extensionToPlatform.containsKey(ext) ||
            ext in setOf("rom", "col", "int", "a78", "lnx", "32x", "sg", "pc2", "min", "vec", "d64", NativeRuntimes.NUP, NativeRuntimes.NUTSHELL))

    private val discPattern = Regex("""(?i)[\(\[]\s*(?:disc|disk|cd)\s*(\d+)(?:\s*(?:of|/)\s*\d+)?\s*[\)\]]""")

    data class ScanResult(
        val games: List<Game>,
        val skippedExtensions: Set<String>,
        val multiDiscGroupsCreated: Int = 0,
        val multiDiscWriteFailures: Int = 0,
        /** Folders that don't exist or can't be read. */
        val unreadable: List<String> = emptyList(),
        /**
         * (681r, owner: deleted last game still listed) Folders inside a root the walk could not open (a permission, an
         * unplugged card under a mount point): what was listed under them is kept, never taken as deleted.
         */
        val failedDirs: List<String> = emptyList(),
        /** Update 177: multi-disc games without a .m3u playlist (listed as one game, started from disc 1). */
        val missingM3u: List<MultiDiscSet> = emptyList(),
        /** Update 177: the same game found more than once (left out: [Duplicate.skipped]; or in two places). */
        val duplicates: List<Duplicate> = emptyList()
    )

    /** Update 177: a game on several discs: [discs] relative to [dir], in order; its playlist would be [dir]/[title].m3u. */
    data class MultiDiscSet(val title: String, val platform: String, val dir: File, val discs: List<String>) {
        val m3u: File get() = File(dir, "$title.m3u")
    }

    /**
     * Update 177: one game found twice. [kept] is listed; [skipped] is the other copy — left out when it's the same game in
     * another format beside it ([sameFolder]), listed too when it's in another folder (then both show; tidy up by hand).
     */
    data class Duplicate(val name: String, val platform: String, val kept: String, val skipped: String, val sameFolder: Boolean)

    /** Update 177: which format of a game is kept when there are several side by side (lower first). */
    private fun formatRank(ext: String): Int = when (ext.lowercase()) {
        "m3u" -> 0
        "chd" -> 1
        "rvz", "wbfs", "wua", "nsp", "xci" -> 2
        "cue", "gdi", "ccd" -> 3
        "iso" -> 4
        "cso", "zso", "pbp", "gcz" -> 5
        "zip" -> 80
        "7z" -> 81
        // (native runtimes: a .nup beside the same game's dump never takes over the dump's record - Peanuts / Banana
        // Native get the .nup through NativeRuntimes.romFor; any other format stays ahead of it)
        NativeRuntimes.NUP -> 45
        // (813: Peanuts' .nutshell entry points at a game; the game's own file always keeps the record)
        NativeRuntimes.NUTSHELL -> 46
        else -> 40
    }

    /** Update 177: the playlist for [set]: one disc per line, relative to its folder. True when written. */
    fun writeM3u(set: MultiDiscSet): Boolean = try {
        if (set.m3u.exists()) false else { set.m3u.writeText(set.discs.joinToString("\n") + "\n"); true }
    } catch (e: Exception) { false }

    /**
     * Every ROM folder at once. A game found through two folders (one inside
     * the other) counts once. Folders that can't be read are reported.
     */
    /**
     * Update 478 (D1): one GameNative frontend export — `<Game title>.steam` whose whole content is the Steam AppID as a
     * decimal number (GameNative's FrontendSyncManager: `file.writeText(appId.toString())`). A PC / Steam game (platform
     * "Steam", key "steam:<id>" — the same game a manual or folder import of that AppID gives, so a rescan never doubles
     * it) started through GameNative's own LAUNCH_GAME intent like the others. Null for anything that isn't a plain
     * positive AppID (empty, text, a huge or binary file).
     */
    internal fun gameNativeExport(file: File): Game? {
        if (!file.isFile || file.length() !in 1..64) return null
        val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return null
        val id = parseSteamExport(text) ?: return null
        val title = file.nameWithoutExtension.trim().ifBlank { "Steam game $id" }
        return Game(name = title, platform = "Steam", hue = (("steam$id").hashCode() and 0x7fffffff) % 360,
            sourceType = SourceType.STEAM, steamAppId = id)
    }

    /**
     * Batch 522: GameNative's frontend exports for its other stores (its FrontendSyncManager: `<title>.epic` / `.gog` /
     * `.amazon` / `.pcgame`, the file holding GameNative's int id for the game - EpicGame.id, GOGGame.id parsed, AmazonGame.appId,
     * the custom game's id) → the `game_source` GameNative's LAUNCH_GAME intent takes with that id (IntentLaunchManager) and
     * the category the game goes in. Checked against GameNative's source (master, Nov 2026); a GOG id that isn't a number is
     * exported as 0 and skipped (no game to start).
     */
    internal val GAMENATIVE_STORES = mapOf("epic" to ("EPIC" to "Epic"), "gog" to ("GOG" to "GOG"), "amazon" to ("AMAZON" to "Amazon"),
        "pcgame" to ("CUSTOM_GAME" to "PC"))

    internal fun gameNativeStoreExport(file: File): Game? {
        val (source, platform) = GAMENATIVE_STORES[file.extension.lowercase()] ?: return null
        if (!file.isFile || file.length() !in 1..64) return null
        val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return null
        val id = parseSteamExport(text) ?: return null
        val title = file.nameWithoutExtension.trim().ifBlank { "$platform game $id" }
        return Game(name = title, platform = platform, hue = (("$source$id").hashCode() and 0x7fffffff) % 360,
            sourceType = SourceType.STEAM, storeGameId = id, gameNativeSource = source)
    }

    /**
     * Batch 522: one DroidDeck launch file - `<Game title>.droiddeck` holding DroidDeck's game id (digits, or the same
     * `droiddeck://game/<id>` DroidDeck uses; GameClients.droidDeckId). A Steam game (platform "Steam", like DroidDeck's
     * pinned shortcuts) whose key stays the file's path - the file itself is what Play hands back to DroidDeck. Null for a
     * file that is empty, too big or not a DroidDeck id (it used to be listed as a game that could only fail to start).
     */
    internal fun droidDeckExport(file: File): Game? {
        if (!file.isFile || file.length() !in 1..128) return null
        val text = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return null
        GameClients.droidDeckId(text.removePrefix("\uFEFF")) ?: return null
        val title = prettifyName(file.nameWithoutExtension).ifBlank { file.nameWithoutExtension.trim() }
        return Game(name = title, platform = "Steam", hue = hueFor(file.name), sourceType = SourceType.ROM, romPath = file.absolutePath)
    }

    /** The AppID of a `.steam` export's text: digits only (a BOM / whitespace / newline round it allowed), 1..Int.MAX. */
    internal fun parseSteamExport(text: String): Int? {
        val t = text.removePrefix("\uFEFF").trim()
        if (t.isEmpty() || t.length > 10 || !t.all { it in '0'..'9' }) return null
        return t.toLongOrNull()?.takeIf { it in 1..Int.MAX_VALUE }?.toInt()
    }

    fun scanAll(rootPaths: List<String>, deep: Boolean): ScanResult {
        val results = rootPaths.map { scan(it, deep) }
        // Update 177: one file reached two ways (/sdcard and /storage/emulated/0, "ROMs/psx" and "ROMs/PSX" — Android's
        // shared storage and SD cards don't tell capitals apart — or one ROM folder inside another) counts once.
        fun same(path: String?): String = path?.let { p -> (runCatching { File(p).canonicalPath }.getOrNull() ?: p).lowercase() } ?: ""
        val games = results.flatMap { it.games }.distinctBy { if (it.romPath == null) it.stableKey else same(it.romPath) }.sortedBy { it.name }
        // The same game (console + name) in two folders: both stay listed, but it's reported.
        val twice = games.groupBy { it.platform to it.name.lowercase() }.values.filter { it.size > 1 }.flatMap { list ->
            list.drop(1).map { Duplicate(list[0].name, list[0].platform, list[0].romPath.orEmpty(), it.romPath.orEmpty(), sameFolder = false) }
        }
        return ScanResult(
            games,
            results.flatMap { it.skippedExtensions }.toSet(),
            results.sumOf { it.multiDiscGroupsCreated },
            results.sumOf { it.multiDiscWriteFailures },
            unreadable = rootPaths.filterIndexed { i, _ -> results[i].unreadable.isNotEmpty() },
            failedDirs = results.flatMap { it.failedDirs }.distinct(),
            missingM3u = results.flatMap { it.missingM3u }.distinctBy { same(it.m3u.path) },
            duplicates = (results.flatMap { it.duplicates } + twice).distinctBy { same(it.skipped) }
        )
    }

    /**
     * Update 175: files that are never a game, whatever folder they're in: pictures, texts, a disc's system files
     * (PARAM.SFO, PS3_DISC.SFB, an update's .PUP), checksums and the like.
     */
    private val notGames = setOf(
        "txt", "nfo", "diz", "pdf", "htm", "html", "url", "xml", "json", "ini", "cfg", "log",
        "png", "jpg", "jpeg", "gif", "bmp", "webp", "ico",
        "sfo", "sfb", "pup", "edat", "rap", "sprx", "self", "sdat",
        "md5", "sha1", "sfv", "crc", "db", "ds_store", "tmp", "part", "torrent"
    )

    /** Update 207: folders that hold a Switch game's extras (updates, DLC, mods), never games. */
    private val switchExtraFolders = setOf("update", "updates", "upd", "dlc", "dlcs", "mod", "mods", "patch", "patches",
        "atmosphere", "contents", "romfs", "exefs", "firmware", "keys")
    private val SWITCH_TITLE_ID = Regex("""\b(0100[0-9a-fA-F]{12})\b""")
    private val SWITCH_EXTRA_WORDS = Regex("""(?i)[\[(](upd|update|dlc|patch|mods?)[\])]|_(upd|update|dlc)(_|$)|\s(update|dlc)$|\bv[1-9]\d{4,}\b""")

    /** Update 207: [file] is inside an update / DLC / mods / firmware folder (below [root]). */
    private fun inSwitchExtraFolder(file: File, root: File): Boolean {
        var dir = file.parentFile
        while (dir != null && dir.absolutePath != root.absolutePath) {
            if (dir.name.lowercase() in switchExtraFolders) return true
            dir = dir.parentFile
        }
        return false
    }

    /**
     * Update 207: a Switch file that is an update, DLC or mod rather than a game: in an update / DLC / mods folder, its
     * title ID (in the name) not a base game's (a base game's ends in 000: 800 is its update, anything else DLC), or
     * marked [UPD] / [DLC] / (Update) / a version number above v0.
     */
    private fun isSwitchExtra(file: File, root: File): Boolean {
        if (inSwitchExtraFolder(file, root)) return true
        val name = file.nameWithoutExtension
        SWITCH_TITLE_ID.find(name)?.let { return !it.groupValues[1].endsWith("000") }
        return SWITCH_EXTRA_WORDS.containsMatchIn(name.trim())
    }

    /** Update 175: a folder that is a whole game (a PS3 disc or game folder). */
    private fun isFolderGame(dir: File): Boolean =
        File(dir, "PS3_GAME").isDirectory || File(dir, "PS3_DISC.SFB").isFile

    /** Update 175: a folder game's console: PS3 for a PS3 game folder, else its folders' console. */
    private fun folderGamePlatform(dir: File, rootPath: String, deep: Boolean): String? =
        if (File(dir, "PS3_GAME").isDirectory || File(dir, "PS3_DISC.SFB").isFile) "PS3"
        else platformFor(File(dir, "x.iso"), rootPath, deep)

    /** Update 175: a folder game's name: its PARAM.SFO title, else the folder's name without its serial or ".iso". */
    private fun folderGameTitle(dir: File): String {
        val sfo = File(dir, "PS3_GAME/PARAM.SFO")
        val title = runCatching { if (sfo.isFile && sfo.length() < 64_000) SaveCapsules.sfoTitle(sfo.readBytes()) else null }.getOrNull()
        if (!title.isNullOrBlank()) return title.replace('\n', ' ').trim()
        val raw = dir.name.removeSuffix(".iso").removeSuffix(".ISO").removeSuffix(".ps3").removeSuffix(".PS3")
            .replace(Regex("""\s*\[?\b[A-Z]{4}\d{5}\b\]?"""), "").trim()
        return prettifyName(raw.ifBlank { dir.name })
    }

    /**
     * Update 408: Android's trash / pending placeholders (`.trashed-<epoch>-Name.gb`, `.pending-<epoch>-Name.gb`) and other
     * hidden dot-files (`._Name.gb`, `.DS_Store`) are never games. Only the name is judged; no file is touched.
     */
    fun isTrashedOrHiddenName(name: String): Boolean =
        // Update 409: only the known placeholders — Android's `.trashed-<epoch>-` / `.pending-<epoch>-` files, macOS AppleDouble
        // `._Name` shadows, `.DS_Store`. NOT every dot-name: real games start with a dot (".hack//Infection.iso", ".hack//G.U.").
        TRASH_NAME.containsMatchIn(name) || name.startsWith("._") || name == ".DS_Store"
    private val TRASH_NAME = Regex("^[.](trashed|pending)-")

    /** Update 408: an indexed game whose file (or a folder above it) is a trash / hidden placeholder is an invalid record. */
    fun isTrashedPath(path: String?): Boolean =
        path != null && path.replace('\\', '/').split('/').dropLast(1).any { it.startsWith(".trashed-") || it.startsWith(".pending-") || isTrashFolder(it) } ||
            path != null && path.replace('\\', '/').substringAfterLast('/').let { it.startsWith(".trashed-") || it.startsWith(".pending-") || isTrashedOrHiddenName(it) }

    /**
     * Update 453: recycle / trash / recovery folders — Windows `$RECYCLE.BIN` / `RECYCLER` (an SD card formatted or cleaned on a PC:
     * a deleted ROM sits there as `$Rxxxxxx.gba` with its real extension), `System Volume Information`, Android's `LOST.DIR`, and the
     * desktop `.Trash` / `.Trash-1000` / `.Trashes` folders. Never walked, and a record inside one is invalid. Exact names only.
     */
    fun isTrashFolder(name: String): Boolean =
        name.equals("\$RECYCLE.BIN", ignoreCase = true) || name == "RECYCLER" || name == "System Volume Information" ||
            name == "LOST.DIR" || name == ".Trash" || name == ".Trashes" || TRASH_UID.matches(name)
    private val TRASH_UID = Regex("^[.]Trash-\\d+$")

    /** Folders never worth walking: hidden ones and Android's app-data trees. */
    private fun skipFolder(dir: File, root: File): Boolean {
        if (dir.absolutePath == root.absolutePath) return false
        val name = dir.name
        if (name.startsWith(".")) return true
        if (isTrashFolder(name)) return true
        // /storage/emulated/0/Android (data, obb, media of every app).
        if (name == "Android" && (File(dir, "data").isDirectory || File(dir, "obb").isDirectory)) return true
        return false
    }

    /**
     * (681r) A ROM folder that no longer exists, on storage that is there and readable: the folder was deleted (or renamed) -
     * its games are gone. A folder whose storage is not there (an SD card out, a volume not mounted yet) or can't be read is
     * NOT that: [rootState] says UNREADABLE and the games listed from it stay. Nothing is touched.
     */
    enum class RootState { OK, GONE, UNREADABLE }

    fun rootState(root: File): RootState {
        if (root.isDirectory) return if (root.listFiles() == null) RootState.UNREADABLE else RootState.OK
        if (root.exists()) return RootState.UNREADABLE // (a file where the folder was: not judged)
        // The nearest folder above it that exists: the storage must be readable there, and be more than a bare mount point
        // (/storage, /mnt/media_rw: an unplugged card's folder is missing under them, and they hold nothing of their own).
        var up = root.absoluteFile.parentFile
        while (up != null && !up.exists()) up = up.parentFile
        if (up == null || !up.isDirectory || up.listFiles() == null) return RootState.UNREADABLE
        val p = up.absolutePath.trimEnd('/')
        if (p.isEmpty() || p == "/storage" || p == "/mnt" || p == "/mnt/media_rw" || p == "/storage/emulated" || p == "/mnt/user") return RootState.UNREADABLE
        return RootState.GONE
    }

    fun scan(rootPath: String, deep: Boolean = false): ScanResult {
        val root = File(rootPath)
        when (rootState(root)) {
            RootState.UNREADABLE -> return ScanResult(emptyList(), emptySet(), unreadable = listOf(rootPath))
            RootState.GONE -> return ScanResult(emptyList(), emptySet()) // (read, and nothing there: its games are gone)
            RootState.OK -> {}
        }
        val absRoot = root.absoluteFile
        val failedDirs = mutableListOf<String>()

        val knownFiles = mutableListOf<File>()
        val m3uFiles = mutableListOf<File>()
        val skipped = mutableSetOf<String>()
        val steamFiles = mutableListOf<File>()
        val droidDeckFiles = mutableListOf<File>()
        val storeFiles = mutableListOf<File>()
        // Update 175: games that are a whole folder (a PS3 game: PS3_GAME / PS3_DISC.SFB inside) — one game each, its
        // folder not walked (every file in it — EBOOT.BIN, ICON0.PNG, PARAM.SFO, the DAT files — was listed as a game).
        val folderGames = mutableListOf<File>()

        root.walkTopDown()
            // (681r: a folder the walk can't open is remembered - what was listed under it stays listed.)
            .onFail { f, _ -> failedDirs += f.absolutePath }
            .onEnter { dir ->
                // (a folder whose listing is refused - File.walk's onFail is not called for it on every Android version)
                if (dir.isDirectory && dir.listFiles() == null) { failedDirs += dir.absolutePath; return@onEnter false }
                if (skipFolder(dir.absoluteFile, absRoot)) false
                else if (dir.absolutePath != absRoot.absolutePath && isFolderGame(dir)) { folderGames += dir; false }
                else true
            }
            .filter { it.isFile }
            .forEach { file ->
                val ext = file.extension.lowercase()
                when {
                    isTrashedOrHiddenName(file.name) -> {}
                    ext == "m3u" -> m3uFiles += file
                    // (Update 478, D1: GameNative's frontend export — "<Game>.steam" holding the Steam AppID — is a PC /
                    // Steam game handed to GameNative, whatever folder it sits in; one that isn't a valid AppID is skipped.)
                    ext == "steam" -> steamFiles += file
                    // (Batch 522: GameNative's other stores' exports - same format, its own id per store.)
                    ext in GAMENATIVE_STORES -> storeFiles += file
                    // (Batch 522: DroidDeck's exported launch file - "<Game>.droiddeck" holding its game id - is a Steam game
                    // started through DroidDeck, whatever folder it sits in, like DroidDeck's own home-screen shortcuts
                    // (PinnedShortcuts: Steam category). A file without a valid id is not listed.)
                    ext == "droiddeck" -> droidDeckFiles += file
                    // (Update 175: never a picture, a text or a disc's system file — in a console's folder every file
                    // used to count as one of its games.)
                    ext in notGames -> {}
                    // (Update 207: a Switch game's update, DLC or mod files aren't games of their own.)
                    (ext == "nsp" || ext == "xci" || ext == "nsz" || ext == "xcz") && isSwitchExtra(file, absRoot) -> {}
                    // (Anything else in a Switch folder's firmware / update / DLC / mods folder — "Firmware 17.0.0.zip" was a game.)
                    inSwitchExtraFolder(file, absRoot) && platformFor(file, rootPath, deep) == "Switch" -> {}
                    platformFor(file, rootPath, deep) != null -> knownFiles += file
                    ext.isNotBlank() -> skipped += ext
                }
            }

        val games = mutableListOf<Game>()
        steamFiles.forEach { f -> gameNativeExport(f)?.let { games += it } }
        droidDeckFiles.forEach { f -> droidDeckExport(f)?.let { games += it } }
        storeFiles.forEach { f -> gameNativeStoreExport(f)?.let { games += it } }
        folderGames.forEach { dir ->
            val platform = folderGamePlatform(dir, rootPath, deep) ?: return@forEach
            games += Game(
                name = folderGameTitle(dir),
                platform = platform,
                hue = hueFor(dir.name),
                sourceType = SourceType.ROM,
                romPath = dir.absolutePath
            )
        }
        val consumedPaths = mutableSetOf<String>()

        // (Batch 523, owner: "after deleting the game from files on my handheld it still appears, even after a rescan".
        // A disc game is its sheet / playlist: deleting the discs left Game.cue / Game.gdi or the playlist Voltcap wrote
        // (Game.m3u) behind, and those alone kept listing the game. A sheet whose track files are all gone, and a playlist
        // whose discs are all gone, are no game any more - left on the card, untouched, but not listed.)
        knownFiles.removeAll { (it.extension.equals("cue", true) || it.extension.equals("gdi", true)) && orphanSheet(it) }

        // The track files a .cue / .gdi sheet points at (Game.bin, Game (Track 2).bin…) are part of that
        // disc, not games of their own: only the sheet is listed, as emulators expect.
        knownFiles.filter { it.extension.equals("cue", true) || it.extension.equals("gdi", true) }.forEach { sheet ->
            sheetTracks(sheet).forEach { consumedPaths += it.absolutePath }
        }
        consumedPaths.removeAll(knownFiles.filter { it.extension.equals("cue", true) || it.extension.equals("gdi", true) }
            .map { it.absolutePath }.toSet())

        // Pass 1: an existing .m3u playlist is authoritative for whatever it lists.
        val m3uListed = mutableSetOf<String>()
        // (Update 325: each listed set's folder and title without any tags — see the lone later disc below.)
        val setBases = mutableMapOf<String, File>()
        m3uFiles.forEach { m3u ->
            val discPaths = parseM3u(m3u).filter { discPresent(it) }
            val platform = discPaths.firstOrNull()?.let { platformFor(it, rootPath, deep) }
            if (platform != null && discPaths.isNotEmpty()) {
                games += Game(
                    name = prettifyName(m3u.nameWithoutExtension),
                    platform = platform,
                    hue = hueFor(m3u.name),
                    sourceType = SourceType.ROM,
                    romPath = m3u.absolutePath
                )
                discPaths.forEach { consumedPaths += it.absolutePath }
                m3uListed += m3u.absolutePath
                setBases.putIfAbsent("${m3u.parent}|${baseTitle(m3u.nameWithoutExtension)}", m3u)
            }
        }

        // Update 177: the same game in two formats side by side (Game.cue and Game.chd, Game.iso and Game.zip) is one
        // game: the best format is kept (CHD, then the console's own image, then cue / iso, archives last), the other
        // reported as a duplicate.
        val duplicates = mutableListOf<Duplicate>()
        // (813, owner: "NUP scanning and duplicate prevention" - Peanuts Native's .nutshell entries: one beside or apart from the
        // same game's dump / .nup (the same title ID, an update's counting as its game's) is that game again, not a second record.)
        if (knownFiles.any { it.extension.equals(NativeRuntimes.NUTSHELL, true) }) {
            NativeRuntimes.nutshellDuplicates(knownFiles.filterNot { it.absolutePath in consumedPaths }.map { f ->
                f.absolutePath to (if (f.extension.equals(NativeRuntimes.NUTSHELL, true)) NativeRuntimes.nutshellTitleId(f.name, nutshellText(f))
                    else NativeRuntimes.titleIdIn(f.name))
            }).forEach { (entry, twin) ->
                consumedPaths += entry
                duplicates += Duplicate(prettifyName(File(twin).nameWithoutExtension), platformFor(File(twin), rootPath, deep) ?: "", twin, entry,
                    sameFolder = File(twin).parent == File(entry).parent)
            }
        }
        val remaining = knownFiles.filterNot { it.absolutePath in consumedPaths }
            .groupBy { "${it.parent}|${it.nameWithoutExtension.lowercase()}" }.values.map { same ->
                if (same.size == 1) same[0] else {
                    val keep = same.minBy { formatRank(it.extension) }
                    same.filter { it !== keep }.forEach { d ->
                        duplicates += Duplicate(prettifyName(keep.nameWithoutExtension), platformFor(keep, rootPath, deep) ?: "", keep.absolutePath, d.absolutePath, sameFolder = true)
                    }
                    keep
                }
            }

        // Pass 2: group whatever's left by (folder, title with disc marker
        // stripped) to find undeclared multi-disc sets. (Update 177: discs each in their own folder —
        // "Game (Disc 1)/Game (Disc 1).cue" — are grouped in the folder above; the extension no longer splits a set.)
        val discGroups = LinkedHashMap<String, MutableList<Pair<Int, File>>>()
        val discGroupTitles = mutableMapOf<String, String>()
        val discGroupDirs = mutableMapOf<String, File>()
        val singleFiles = mutableListOf<File>()

        remaining.forEach { file ->
            val match = discPattern.find(file.nameWithoutExtension)
            val discNumber = match?.groupValues?.get(1)?.toIntOrNull()
            if (match == null || discNumber == null) {
                singleFiles += file
                return@forEach
            }
            val title = cleanupTitle(file.nameWithoutExtension.removeRange(match.range))
            val parent = file.parentFile
            val groupDir = if (parent != null && discPattern.containsMatchIn(parent.name) && parent.parentFile != null) parent.parentFile else parent
            val groupKey = "${groupDir?.path}|${title.lowercase()}"
            discGroups.getOrPut(groupKey) { mutableListOf() } += discNumber to file
            discGroupTitles.putIfAbsent(groupKey, title)
            if (groupDir != null) discGroupDirs.putIfAbsent(groupKey, groupDir)
        }
        // Update 324 (Toni: two-disc games showed as the game and a separate "Disc 2"): disc 1 often carries no tag —
        // "Game (USA).chd" beside "Game (Disc 2) (USA).chd". A set without a disc 1 takes the untagged file of the same
        // title in its folder as disc 1.
        if (discGroups.isNotEmpty() && singleFiles.isNotEmpty()) {
            val untagged = singleFiles.groupBy { "${it.parent}|${cleanupTitle(it.nameWithoutExtension).lowercase()}" }
            discGroups.forEach { (groupKey, discs) ->
                if (discs.any { it.first <= 1 }) return@forEach
                val title = discGroupTitles[groupKey] ?: return@forEach
                val dir = discGroupDirs[groupKey] ?: return@forEach
                val first = untagged["${dir.path}|${title.lowercase()}"]?.minByOrNull { formatRank(it.extension) } ?: return@forEach
                if (singleFiles.remove(first)) discs += 1 to first
            }
        }
        val missingM3u = mutableListOf<MultiDiscSet>()
        discGroups.forEach { (key, discs) ->
            if (discs.size >= 2) discGroupDirs[key]?.let { dir -> setBases.putIfAbsent("${dir.path}|${baseTitle(discGroupTitles[key] ?: "")}", discs.minBy { it.first }.second) }
        }

        var groupsCreated = 0
        var groupWriteFailures = 0

        discGroups.forEach { (groupKey, discs) ->
            if (discs.size < 2) {
                // Update 325 (Toni: "Alone in the Dark still shows disc 2" — beside the USA set and its playlist lay a
                // European "(Europe) (Disc 2).chd" with no disc 1 of its own): a lone later disc of a game whose set is
                // already here (the same folder, the same title whatever its region and other tags) isn't a game of its
                // own — it's listed under Library check › doubles.
                val (num, file) = discs[0]
                val dir = discGroupDirs[groupKey]
                val set = if (num >= 2 && dir != null) setBases["${dir.path}|${baseTitle(discGroupTitles[groupKey] ?: "")}"] else null
                if (set != null) {
                    duplicates += Duplicate(prettifyName(set.nameWithoutExtension), platformFor(file, rootPath, deep) ?: "", set.absolutePath, file.absolutePath, sameFolder = true)
                    return@forEach
                }
                // Only one file actually matched this title — not a real
                // multi-disc set, so don't strip its name; scan it normally.
                singleFiles += discs.map { it.second }
                return@forEach
            }

            // (Update 177: the same disc number twice — two copies — keeps the first.)
            val sortedDiscs = discs.sortedBy { it.first }.distinctBy { it.first }
            val firstFile = sortedDiscs.first().second
            val parentDir = discGroupDirs[groupKey] ?: firstFile.parentFile
            val title = discGroupTitles[groupKey] ?: firstFile.nameWithoutExtension
            val platform = platformFor(firstFile, rootPath, deep)

            if (parentDir == null || platform == null || sortedDiscs.size < 2) {
                singleFiles += sortedDiscs.map { it.second }
                return@forEach
            }

            val m3uFile = File(parentDir, "$title.m3u")
            // (Update 325, Toni: "Alone in the Dark still shows disc 2": these two used to list every disc as a game of
            // its own. A playlist of this name that's already listed (Pass 1) but leaves these discs out — disc 2 missing
            // from it, say — is the game: the discs aren't listed again. One that couldn't be read, or a playlist that
            // can't be written (Android often won't let an app write in the ROM folder): the set is one game started
            // from disc 1, listed under Library check like a set without its playlist.)
            if (m3uFile.exists() && m3uFile.absolutePath in m3uListed) return@forEach
            val firstOnly = Game(name = prettifyName(title), platform = platform, hue = hueFor(title), sourceType = SourceType.ROM, romPath = firstFile.absolutePath)
            if (m3uFile.exists()) {
                // Something's already at this path that Pass 1 didn't parse — don't overwrite or guess.
                missingM3u += MultiDiscSet(title, platform, parentDir, sortedDiscs.map { it.second.relativeTo(parentDir).path })
                games += firstOnly
                return@forEach
            }
            val set = MultiDiscSet(title, platform, parentDir, sortedDiscs.map { it.second.relativeTo(parentDir).path })

            // Update 177: the playlist is only written by itself with Settings › Library › Make .m3u files by itself on;
            // otherwise the set is one game (started from disc 1) and listed under Library check, to make them in one go.
            if (!com.shelf.launcher.data.Features.autoM3u.value) {
                missingM3u += set
                games += Game(
                    name = prettifyName(title),
                    platform = platform,
                    hue = hueFor(title),
                    sourceType = SourceType.ROM,
                    romPath = firstFile.absolutePath
                )
                return@forEach
            }
            val written = writeM3u(set)

            if (written) {
                games += Game(
                    name = prettifyName(title),
                    platform = platform,
                    hue = hueFor(title),
                    sourceType = SourceType.ROM,
                    romPath = m3uFile.absolutePath
                )
                groupsCreated++
            } else {
                groupWriteFailures++
                missingM3u += set
                games += firstOnly
            }
        }

        singleFiles.forEach { file ->
            val platform = platformFor(file, rootPath, deep) ?: return@forEach
            games += Game(
                name = prettifyName(file.nameWithoutExtension),
                platform = platform,
                hue = hueFor(file.name),
                sourceType = SourceType.ROM,
                romPath = file.absolutePath
            )
        }

        return ScanResult(games.sortedBy { it.name }, skipped, groupsCreated, groupWriteFailures, failedDirs = failedDirs.distinct(), missingM3u = missingM3u, duplicates = duplicates)
    }

    /** Batch 523: a .cue / .gdi naming track files of which none is there any more (one naming none is kept). */
    internal fun orphanSheet(sheet: File): Boolean {
        val tracks = sheetTracks(sheet)
        return tracks.isNotEmpty() && tracks.none { it.exists() }
    }

    /** Batch 523: a playlist's disc that is really there (a sheet: with at least one of its tracks). */
    internal fun discPresent(disc: File): Boolean =
        disc.exists() && !((disc.extension.equals("cue", true) || disc.extension.equals("gdi", true)) && orphanSheet(disc))

    /** Files a CUE sheet (`FILE "Game (Track 1).bin" BINARY`) or a GDI list (`1 0 4 2352 track01.bin 0`) names. */
    private fun sheetTracks(sheet: File): List<File> = try {
        val dir = sheet.parentFile
        val lines = sheet.readLines().map { it.trim() }.filter { it.isNotEmpty() }
        if (sheet.extension.equals("cue", true)) {
            lines.filter { it.startsWith("FILE", ignoreCase = true) }.mapNotNull { line ->
                val name = Regex("\"(.+)\"").find(line)?.groupValues?.get(1) ?: line.split(Regex("\\s+")).getOrNull(1)
                name?.let { File(dir, it.substringAfterLast('/').substringAfterLast('\\')) }
            }
        } else {
            // First line is the track count; then "<n> <lba> <type> <sector size> <file> <offset>" (file may be quoted).
            lines.drop(1).mapNotNull { line ->
                val name = Regex("\"(.+)\"").find(line)?.groupValues?.get(1) ?: line.split(Regex("\\s+")).getOrNull(4)
                name?.let { File(dir, it) }
            }
        }
    } catch (e: Exception) {
        emptyList()
    }

    private fun parseM3u(m3u: File): List<File> = try {
        m3u.readLines()
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .map { line -> File(line).let { if (it.isAbsolute) it else File(m3u.parentFile, line) } }
    } catch (e: Exception) {
        emptyList()
    }

    /** Update 325: [raw] without any (…) / […] tags, trimmed and lower case — a set's title whatever its region. */
    private val TAGS = Regex("""\s*[(\[][^)\]]*[)\]]""")
    private fun baseTitle(raw: String): String = cleanupTitle(raw.replace(TAGS, " ")).lowercase()

    private fun cleanupTitle(raw: String): String =
        raw.replace(Regex("""\s+"""), " ")
            // Deliberately does NOT strip brackets: removing a mid-name disc
            // marker from "Parasite Eve II (Disc 1) (USA)" leaves a trailing
            // ")" that belongs to the region tag, and stripping it produced
            // mangled titles like "Parasite Eve II (USA" — which also became
            // the generated .m3u filename.
            .trim(' ', '-', '_')
            .trim()

    // Update 341: a second extension left in the name ("WWE All Stars.dec.iso" → "WWE All Stars", not "….dec").
    private val INNER_EXT = Regex("""\.(dec|nkit|trimmed|trim)$""", RegexOption.IGNORE_CASE)

    // 837 (D652): "Spider-Man" was listed as "Spider Man", "F-Zero" as "F Zero": every hyphen went, for the names written with
    // hyphens instead of spaces ("super-mario-world"). One inside a word stays now; a name without spaces has it as a space, unless
    // it is the only one and a capital or a number follows ("Pac-Man").
    private val HYPHEN = Regex("""(?<=[\p{L}\p{N}])-(?=[\p{L}\p{N}])""")

    internal fun prettifyName(raw: String): String {
        val t = raw.replace(INNER_EXT, "").replace('_', ' ')
        val title = t.replace(TAGS, "").trim()
        val joined = HYPHEN.findAll(title).toList()
        val asSpaces = ' ' !in title && (joined.size > 1 || joined.any { title[it.range.first + 1].isLowerCase() })
        return (if (asSpaces) t.replace('-', ' ') else t.replace(HYPHEN, "\u0000").replace('-', ' ').replace('\u0000', '-'))
            .split(' ')
            .filter { it.isNotBlank() }
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
    }

    /** Deterministic placeholder-gradient hue from the filename, so the same
     * ROM gets the same color across rescans until real art loads. */
    private fun hueFor(seed: String): Int = (seed.hashCode() and 0x7fffffff) % 360
}
