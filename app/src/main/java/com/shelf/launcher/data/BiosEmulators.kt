package com.shelf.launcher.data

import java.io.File

/** One file an emulator wants, under [path] in its BIOS folder. */
data class BiosSlot(val path: String, val what: String, val optional: Boolean, val md5s: Set<String>) {
    val base: String get() = path.substringAfterLast('/')
}

/**
 * What one emulator needs for one console.
 * [any]: it takes every BIOS of that console by content, whatever its name (DuckStation, the PS2 emulators); no [slots] then.
 * [needOne]: one of the slots is enough (a region each). [required]: games don't start without.
 */
data class BiosTarget(
    val emulator: String, val folder: String, val platform: String, val slots: List<BiosSlot>, val any: String? = null,
    val needOne: Boolean = false, val required: Boolean = false,
    /** Folders the emulator really reads and Voltcap may write to. Empty: Android keeps its folder private, see [pick]. */
    val places: List<File> = emptyList(),
    /** What to do inside the emulator: "In <emulator>, <pick>." */
    val pick: String = ""
)

/**
 * Update 820: the standalone emulators. Android hides an app's own folder (Android/data) from every other app, so most of them
 * can only be pointed at the organised folder from inside their own settings: [Standalone.pick] says where.
 * From their own documentation: DuckStation README ("a PS1 BIOS is required, any version or region"), ARMSX2 README and
 * armsx2.net/docs/importing-bios, NetherSX2 (BIOS import in App Settings), Flycast wiki (dc_boot.bin in "data", optional),
 * PCSX2 / libretro docs (any PS2 BIOS name), Joey64 README (64DD IPL found by checksum), xemu docs (MCPX + flash BIOS).
 */
object BiosEmulators {
    private class Standalone(
        val name: String, val platforms: Set<String>, val packages: Set<String>, val pick: String, val required: Boolean,
        /** name the emulator wants -> name in the checksum list. */
        val files: List<Pair<String, String>> = emptyList(), val any: Boolean = false, val needOne: Boolean = false,
        /** Shared-storage folders older or re-pointed builds read. */
        val places: List<String> = emptyList()
    )

    private val LIST = listOf(
        Standalone("DuckStation", setOf("PS1"), setOf("com.github.stenzek.duckstation"), "open App Settings > BIOS > Import BIOS and choose the folder", true, any = true, places = listOf("DuckStation/bios")),
        Standalone("ePSXe", setOf("PS1"), setOf("com.epsxe.ePSXe"), "choose it in its preferences, under BIOS", false, any = true, places = listOf("epsxe/bios")),
        Standalone("NetherSX2", setOf("PS2"), setOf("xyz.aethersx2.android", "xyz.aethersx2.custom", "xyz.aethersx2.cturnip", "xyz.aethersx2.tturnip"),
            "open App Settings > BIOS > Import BIOS and choose the folder", true, any = true, places = listOf("NetherSX2/bios", "AetherSX2/bios")),
        Standalone("ARMSX2", setOf("PS2"), setOf("com.armsx2", "come.nanodata.armsx2", "come.nanodata.armsx2.debug", "com.nanodata.armsx2"),
            "choose the folder as its BIOS Location (setup wizard or settings)", true, any = true, places = listOf("ARMSX2/bios")),
        Standalone("EmuCoreX", setOf("PS2"), setOf("com.sbro.emucorex"), "choose the folder as its BIOS folder in the settings", true, any = true),
        Standalone("Flycast", setOf("Dreamcast"), setOf("com.flycast.emulator"), "put it in the \"data\" folder of its Home Directory (Settings > General)", false,
            listOf("dc_boot.bin" to "dc/dc_boot.bin"), places = listOf("Flycast/data")),
        Standalone("Flycast", setOf("Naomi"), setOf("com.flycast.emulator"), "put it in the \"data\" folder of its Home Directory (Settings > General)", true,
            listOf("naomi.zip" to "dc/naomi.zip", "naomi2.zip" to "dc/naomi2.zip", "hod2bios.zip" to "dc/hod2bios.zip", "f355dlx.zip" to "dc/f355dlx.zip",
                "f355bios.zip" to "dc/f355bios.zip", "airlbios.zip" to "dc/airlbios.zip"), needOne = true, places = listOf("Flycast/data")),
        Standalone("Flycast", setOf("Atomiswave"), setOf("com.flycast.emulator"), "put it in the \"data\" folder of its Home Directory (Settings > General)", true,
            listOf("awbios.zip" to "dc/awbios.zip"), needOne = true, places = listOf("Flycast/data")),
        Standalone("melonDS", setOf("NDS"), setOf("me.magnum.melonds", "me.magnum.melonds.dev", "me.magnum.melonds.nightly", "me.magnum.melondualds"),
            "turn on the custom BIOS in its settings and choose the folder", false, listOf("bios7.bin" to "bios7.bin", "bios9.bin" to "bios9.bin", "firmware.bin" to "firmware.bin")),
        Standalone("NooDS", setOf("NDS"), setOf("com.hydra.noods"), "choose each file in its settings, under BIOS", false,
            listOf("bios7.bin" to "bios7.bin", "bios9.bin" to "bios9.bin", "firmware.bin" to "firmware.bin")),
        Standalone("DraStic", setOf("NDS"), setOf("com.dsemu.drastic"), "copy them into its \"system\" folder", false,
            listOf("nds_bios_arm7.bin" to "bios7.bin", "nds_bios_arm9.bin" to "bios9.bin", "nds_firmware.bin" to "firmware.bin"), places = listOf("DraStic/system")),
        Standalone("Yaba Sanshiro 2", setOf("Saturn"), setOf("org.devmiyax.yabasanshioro2", "org.devmiyax.yabasanshioro2.pro", "org.uoyabause.android", "org.uoyabause.android.pro"),
            "choose it in its settings, under BIOS", false, listOf("saturn_bios.bin" to "saturn_bios.bin"), places = listOf("yabause/bios")),
        Standalone("Saturn.emu", setOf("Saturn"), setOf("com.explusalpha.SaturnEmu"), "choose it in its Options, under BIOS", true,
            listOf("sega_101.bin" to "sega_101.bin", "mpr-17933.bin" to "mpr-17933.bin"), needOne = true),
        Standalone("MD.emu", setOf("SegaCD"), setOf("com.explusalpha.MdEmu"), "choose each one in its Options, under CD BIOS", true,
            listOf("bios_CD_U.bin" to "bios_CD_U.bin", "bios_CD_E.bin" to "bios_CD_E.bin", "bios_CD_J.bin" to "bios_CD_J.bin"), needOne = true),
        Standalone("PCE.emu", setOf("PCEngineCD"), setOf("com.PceEmu"), "choose it in its Options, under System Card", true, listOf("syscard3.pce" to "syscard3.pce")),
        Standalone("Lynx.emu", setOf("Lynx"), setOf("com.explusalpha.LynxEmu"), "choose it in its Options, under Boot ROM", true, listOf("lynxboot.img" to "lynxboot.img")),
        Standalone("NEO.emu", setOf("NeoGeo"), setOf("com.explusalpha.NeoEmu", "com.explusalpha.neoemu"), "put it in the same folder as the games", true,
            listOf("neogeo.zip" to "neogeo.zip")),
        Standalone("MAME4droid", setOf("Arcade", "NeoGeo"), setOf("com.seleuco.mame4droid", "com.seleuco.mame4d2024"), "put it in its ROMs folder (Neo Geo games)", false,
            listOf("neogeo.zip" to "neogeo.zip")),
        Standalone("Joey64", setOf("N64"), setOf(NativeRuntimes.JOEY64_PACKAGE), "open Settings > Library > BIOS (64DD disks only)", false, listOf("64DD_IPL.bin" to "64DD_IPL.bin")),
        Standalone("Dolphin", setOf("GameCube"), setOf("org.dolphinemu.dolphinemu", "org.dolphinemu.handheld", "org.dolphinemu.mmjr"),
            "copy them into the GC folder of its user folder (only for the start-up animation)", false,
            listOf("USA/IPL.bin" to "dolphin-emu/Sys/GC/USA/IPL.bin", "EUR/IPL.bin" to "dolphin-emu/Sys/GC/EUR/IPL.bin", "JAP/IPL.bin" to "dolphin-emu/Sys/GC/JAP/IPL.bin"),
            places = listOf("dolphin-emu/GC")),
        Standalone("X1 BOX", setOf("Xbox"), setOf("com.izzy2lost.x1box"), "choose the files in its first-start setup", true,
            listOf("mcpx_1.0.bin" to "xemu/mcpx_1.0.bin", "Complex_4627v1.03.bin" to "xemu/Complex_4627v1.03.bin")),
    )

    /** Consoles where one region's BIOS is enough; which of a core's files count towards that. */
    private val ONE_IS_ENOUGH = mapOf<String, (BiosDb.Need) -> Boolean>(
        "PS1" to { _ -> true }, "SegaCD" to { n -> n.path.contains("bios_CD") }, "Saturn" to { n -> n.what.contains("BIOS") && !n.path.endsWith(".zip") },
        "NeoGeo" to { _ -> true }, "NeoGeoCD" to { n -> !n.what.contains("Y-ZOOM") }, "3DO" to { n -> !n.what.contains("Kanji") && !n.path.contains("saot") },
        "PCEngineCD" to { n -> n.path.contains("syscard") }, "Naomi" to { _ -> true }, "Atomiswave" to { n -> n.path.contains("awbios") }, "Amiga" to { n -> !n.path.contains("CD") }
    )
    /** Cores with a working replacement of their own: the real BIOS is better, not needed. */
    private val OWN_REPLACEMENT = setOf("pcsx_rearmed" to "PS1", "yabause" to "Saturn")
    private const val RETROARCH = "RetroArch"

    private fun same(a: String, b: String) = EmulatorRegistry.samePlatform(a, b)

    /** What a RetroArch core wants for a console; null when it wants nothing. */
    internal fun forCore(db: BiosDb, core: String, platform: String, place: File?): BiosTarget? {
        val pick = "open Settings > Directory > System/BIOS and choose the folder"
        val places = listOfNotNull(place)
        if (core == "pcsx2") return BiosTarget("RetroArch (PCSX2)", "$RETROARCH/pcsx2/bios", platform, emptyList(), any = "PS2", required = true,
            places = places.map { File(it, "pcsx2/bios") }, pick = pick)
        val needs = db.cores[core].orEmpty().filter { n -> n.platforms.any { same(it, platform) } }
        if (needs.isEmpty()) return null
        val one = ONE_IS_ENOUGH.entries.firstOrNull { same(it.key, platform) }?.value
        val own = OWN_REPLACEMENT.any { it.first == core && same(it.second, platform) }
        val slots = needs.map { n -> BiosSlot(n.path, n.what, if (one != null) !one(n) else (n.optional || own), db.accepted(n.path)) }
        val label = CoreRegistry.coresFor(platform).firstOrNull { it.id == core }?.displayName ?: core
        return BiosTarget("$RETROARCH ($label)", RETROARCH, platform, slots, needOne = one != null,
            required = !own && slots.any { !it.optional }, places = places, pick = pick)
    }

    private fun Standalone.target(db: BiosDb, platform: String, storage: File): BiosTarget = BiosTarget(
        name, name, platform,
        files.map { (want, listed) -> BiosSlot(want, listed.substringAfterLast('/'), !required, db.accepted(listed)) },
        any = if (any) platforms.first() else null, needOne = needOne, required = required,
        places = places.map { File(storage, it) }.filter { it.isDirectory }, pick = pick
    )

    /**
     * Everything this handheld needs: for each console with games or an emulator chosen in Settings, the chosen emulator (its
     * core in RetroArch) and every other installed emulator that wants a BIOS for it. [raSystem]: RetroArch's system folder.
     */
    fun targets(
        db: BiosDb, platforms: Collection<String>, configs: Map<String, EmulatorConfig>, installed: Set<String>, storage: File, raSystem: (String) -> File?
    ): List<BiosTarget> {
        val consoles = (platforms + configs.filter { it.value.packageName in installed }.keys).filter { it.isNotBlank() }.distinctBy { p -> p.lowercase().filter { it.isLetterOrDigit() } }
        return consoles.sorted().flatMap { platform ->
            val cfg = configs.entries.firstOrNull { same(it.key, platform) }?.value?.takeIf { it.packageName in installed }
            val out = ArrayList<BiosTarget>()
            val ra = cfg?.packageName?.takeIf { CoreRegistry.isRetroArch(it) }
            if (ra != null) {
                val core = cfg.coreExtraValue?.let { CoreRegistry.fixCorePath(it).substringAfterLast('/').removeSuffix("_libretro_android.so") }
                    ?: CoreRegistry.coresFor(platform).firstOrNull()?.id
                core?.let { forCore(db, it, platform, raSystem(ra)) }?.let(out::add)
            }
            LIST.filter { s -> s.platforms.any { same(it, platform) } && s.packages.any { it in installed } }.forEach { out.add(it.target(db, platform, storage)) }
            // No emulator chosen and none known here, but RetroArch is installed: its usual core.
            if (out.isEmpty() && cfg == null) installed.firstOrNull { CoreRegistry.isRetroArch(it) }?.let { pkg ->
                CoreRegistry.coresFor(platform).firstNotNullOfOrNull { forCore(db, it.id, platform, raSystem(pkg)) }?.let(out::add)
            }
            out.distinctBy { it.emulator }
        }
    }

    /** `system_directory` of a retroarch.cfg; null for its default or a path that isn't a full one. */
    internal fun systemDirectory(cfg: String): String? =
        Regex("""(?m)^\s*system_directory\s*=\s*"?([^"\r\n]*)"?""").find(cfg)?.groupValues?.get(1)?.trim()?.takeIf { it.startsWith("/") }
}
