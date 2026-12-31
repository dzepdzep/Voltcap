package com.shelf.launcher.museum

import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaAward
import com.shelf.launcher.data.RaCompletionEntry
import com.shelf.launcher.data.SourceType

/** 911: one thing on show in the museum: a game really mastered (every achievement in hardcore on RetroAchievements, or 100 % on Steam). */
class Exhibit(
    /** "ra:1234" / "steam:620": the same for good, so your own order and marks stay with it. */
    val key: String,
    val title: String,
    val console: String,
    /** When it was mastered (ms); 0 = the account doesn't say. */
    val at: Long,
    val done: Int,
    val total: Int,
    /** RetroAchievements' small picture of the game: shown when the game has no cover here. */
    val icon: String?,
    /** The game on this device; null = only in the account. */
    val game: Game?
) {
    val steam: Boolean get() = key.startsWith("steam:")
    val raId: Int? get() = key.removePrefix("ra:").toIntOrNull()
}

/** What the museum can say while nothing is mastered yet: the game that needs the fewest more. Never shown as a mastery. */
class Closest(val title: String, val done: Int, val total: Int)

object MuseumContent {
    /**
     * Pure: the masteries, newest first. Only RetroAchievements' own "mastered" award (all of them in hardcore) and Steam games with every
     * achievement: "completed" (softcore) and "beaten" are something else and never hang in the Hall of Mastery.
     */
    fun masteries(ra: Collection<RaCompletionEntry>, steam: List<MuseumLedger.Done>, games: List<Game>, raDate: (String?) -> Long): List<Exhibit> {
        val byRa = games.filter { it.raGameId != null }.groupBy { it.raGameId!! }
        val bySteam = games.filter { it.sourceType == SourceType.STEAM && it.steamAppId != null }.groupBy { it.steamAppId!! }
        val fromRa = ra.filter { RaAward.from(it.HighestAwardKind) == RaAward.MASTERED && it.GameID != null }.map { e ->
            val g = byRa[e.GameID]?.firstOrNull()
            val total = e.MaxPossible ?: 0
            Exhibit("ra:${e.GameID}", e.Title?.takeIf { it.isNotBlank() } ?: g?.name ?: "RetroAchievements game ${e.GameID}", e.ConsoleName ?: g?.platform ?: "", raDate(e.HighestAwardDate), e.NumAwardedHardcore ?: total, total, e.ImageIcon, g)
        }
        val fromSteam = steam.mapNotNull { s ->
            val g = bySteam[s.appId]?.firstOrNull()
            // (Without the game here there is no name to put on the plaque: it waits until it is back.)
            val name = g?.name ?: s.name.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            Exhibit("steam:${s.appId}", name, "Steam", s.at, s.total, s.total, null, g)
        }
        return (fromRa + fromSteam).distinctBy { it.key }.sortedWith(compareByDescending<Exhibit> { it.at }.thenBy { it.title })
    }

    /** Pure: the game nearest to a mastery (in hardcore), for the empty hall. */
    fun closest(ra: Collection<RaCompletionEntry>): Closest? = ra
        .filter { RaAward.from(it.HighestAwardKind) != RaAward.MASTERED && (it.MaxPossible ?: 0) > 0 && (it.NumAwardedHardcore ?: 0) in 1 until (it.MaxPossible ?: 0) }
        .minByOrNull { (it.MaxPossible ?: 0) - (it.NumAwardedHardcore ?: 0) }
        ?.let { Closest(it.Title ?: return null, it.NumAwardedHardcore ?: 0, it.MaxPossible ?: 0) }

    fun day(at: Long): String? = if (at <= 0L) null else java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(at))
}
