package com.shelf.launcher.data

import android.content.Context
import java.io.File

/**
 * 910 (Volt IQ): is a game ready to be played now - its file there, its emulator installed, its BIOS found, its saves in order. Only what
 * Voltcap can really see; what it can't isn't mentioned. Blocking (files): off the main thread.
 */
object PlayReady {
    enum class Level { GOOD, CARE, STOP }
    data class Note(val level: Level, val text: String)

    /** Streaming apps: the game runs somewhere else. */
    private val STREAMING = setOf(
        GameClients.PXPLAY, "com.nvidia.geforcenow", "com.limelight", "com.valvesoftware.steamlink", "com.microsoft.xcloud", "com.gamepass", "com.gamepass.beta",
        "com.playstation.remoteplay", "com.amazon.luna"
    )

    /** The app that shows [game]: its own, or its shortcut's. */
    private fun appOf(game: Game): String? = if (PinnedShortcuts.isShortcut(game)) PinnedShortcuts.packageOf(game) else game.packageName.takeIf { game.sourceType == SourceType.APP }

    /** 932: a streaming app by its package. */
    fun streams(pkg: String): Boolean = pkg in STREAMING

    fun online(game: Game): Boolean = appOf(game)?.let { it in STREAMING } == true
    fun offlineUnknown(game: Game): Boolean = !online(game) && (game.sourceType != SourceType.ROM || appOf(game) != null)

    fun check(c: Context, game: Game, emulator: String?): List<Note> {
        val pm = c.packageManager
        fun installed(p: String) = runCatching { pm.getApplicationInfo(p, 0).enabled }.getOrDefault(false)
        val out = ArrayList<Note>()
        val path = game.romPath
        if (path != null && path.startsWith("/") && runCatching { File(path).exists() }.getOrDefault(true).not())
            out += Note(Level.STOP, "The game's file isn't there. Is its SD card in?")
        if (game.sourceType == SourceType.ROM) when {
            emulator == null -> out += Note(Level.STOP, "No emulator is set for ${ConsoleNames.label(game.platform)}")
            !installed(emulator) -> out += Note(Level.STOP, "Its emulator isn't installed")
        }
        if (game.sourceType == SourceType.ROM) biosNote(game.platform, BiosManager.last)?.let { out += it }
        if (online(game)) out += Note(Level.CARE, "Needs the internet")
        val sync = SyncStatusStore.get(c, game.stableKey)
        runCatching { CloudSync.saveStatusFor(c, game) }.getOrNull()?.let { line ->
            val bad = sync?.state in setOf(SyncState.CONFLICT, SyncState.ERROR, SyncState.NEEDS_SIGN_IN, SyncState.OFFLINE)
            out += Note(if (bad) Level.CARE else Level.GOOD, line)
        }
        return out
    }

    /** A console whose games don't start without a BIOS, looked for and not found for any of its emulators. */
    internal fun biosNote(platform: String, report: BiosReport?): Note? {
        val mine = report?.statuses?.filter { it.target.platform == platform && it.target.required }.orEmpty()
        return if (mine.isEmpty() || mine.any { it.ready }) null else Note(Level.CARE, "No BIOS found for ${ConsoleNames.label(platform)}")
    }
}
