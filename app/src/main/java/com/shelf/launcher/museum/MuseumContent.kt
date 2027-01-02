package com.shelf.launcher.museum

import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlayStatus
import com.shelf.launcher.data.RaAward
import com.shelf.launcher.data.RaCompletionEntry
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.StatusEntry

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
    val game: Game?,
    /** 955: which room it belongs to. Everything but [RoomKind.MASTERY] says what it is in its own words: [says] on the gold line, [more] under it. */
    val kind: RoomKind = RoomKind.MASTERY,
    private val says: String? = null, private val more: String? = null,
    /** The number its room adds up: milliseconds played, or games of a console. */
    val amount: Long = 0
) {
    /** The gold line of its plaque. */
    val line: String get() = says ?: (if (steam) "Every achievement" else "Mastered") + (MuseumContent.day(at)?.let { " · $it" } ?: "")
    /** 956: engraved in its frame: what it was and the day; null = nothing to engrave (hours played and consoles have no such day). */
    val engraved: Pair<String, String?>? get() = when (kind) {
        RoomKind.MASTERY -> (if (steam) "Every achievement" else "Mastered") to MuseumContent.day(at)
        RoomKind.FINISHED -> MuseumContent.day(at)?.let { line.substringBefore(" · ") to it } // (Finished, Beaten or Completed: as its line says)
        else -> null
    }
    /** The small line under it. */
    val small: String get() = more ?: listOf(console, if (total > 0) "$done of $total" + (if (steam) "" else " in hardcore") else "").filter { it.isNotBlank() }.joinToString(" · ")
    val steam: Boolean get() = key.startsWith("steam:")
    val raId: Int? get() = key.removePrefix("ra:").toIntOrNull()
}

/** What the museum can say while nothing is mastered yet: the game that needs the fewest more. Never shown as a mastery. */
class Closest(val title: String, val done: Int, val total: Int)

object MuseumContent {
    /** What the entrance says while no exhibit hangs: only what is known. [account]: signed in somewhere; [known]: its list has been read. */
    fun nothing(account: Boolean, known: Boolean, closest: Closest?): Pair<String, List<String>> = when {
        !account -> "Not signed in yet" to listOf("Sign in to RetroAchievements or Steam under Settings, Achievements.", "Every game you master there gets its own place in the hall.")
        !known -> "Nothing read yet" to listOf("Your account's list of games hasn't been read on this handheld yet.", "Come back once it has been online.")
        else -> "Nothing mastered yet" to listOfNotNull(
            "The first game you master gets the first place in the hall.",
            closest?.let { "Closest now: ${it.title}, ${it.done} of ${it.total} in hardcore." }
        )
    }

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

    private const val HOUR = 3_600_000L
    /** How many of your most played games hang: one room of them. */
    const val MOST = 8
    /** At most this many finished games and consoles (three rooms, two rooms). */
    const val FINISHED_MOST = 24
    const val CONSOLES_MOST = 16

    private fun isGame(g: Game) = g.sourceType != SourceType.APP || g.platform != "App"
    private fun hours(ms: Long) = if (ms < 10 * HOUR && ms % HOUR >= 60_000L) "${ms / HOUR} h ${ms % HOUR / 60_000L} min" else "${ms / HOUR} h"
    private fun join(vararg s: String?) = s.filter { !it.isNullOrBlank() }.joinToString(" · ")

    /** 955, pure: the games you played longest on this handheld, from an hour on. The time is the one Voltcap measured. */
    fun played(games: List<Game>, playtime: Map<String, Long>, lastPlayed: Map<String, Long>, label: (String) -> String): List<Exhibit> = games.filter(::isGame)
        .distinctBy { it.stableKey }.mapNotNull { g -> playtime[g.stableKey]?.takeIf { it >= HOUR }?.let { g to it } }
        .sortedWith(compareByDescending<Pair<Game, Long>> { it.second }.thenBy { it.first.name }).take(MOST)
        .map { (g, ms) ->
            val last = lastPlayed[g.stableKey] ?: 0L
            Exhibit("play:${g.stableKey}", g.name, label(g.platform), last, 0, 0, null, g, RoomKind.PLAYED, "${hours(ms)} played", join(label(g.platform), day(last)?.let { "last played $it" }), ms)
        }

    /**
     * 955, pure: games you finished, newest first: marked as finished here, or beaten / completed on RetroAchievements. Each says which; a game that
     * hangs in the Hall of Mastery isn't shown again.
     */
    fun finished(games: List<Game>, marked: Map<String, StatusEntry>, ra: Map<Int, RaCompletionEntry>, mastered: List<Exhibit>, raDate: (String?) -> Long, label: (String) -> String): List<Exhibit> {
        val there = mastered.mapNotNull { it.game?.stableKey }.toSet(); val raThere = mastered.mapNotNull { it.raId }.toSet()
        return games.filter(::isGame).distinctBy { it.stableKey }.filter { it.stableKey !in there && it.raGameId !in raThere }.mapNotNull { g ->
            val own = marked[g.stableKey]?.takeIf { it.status == PlayStatus.FINISHED }
            val e = g.raGameId?.let { ra[it] }
            val award = when (RaAward.from(e?.HighestAwardKind)) {
                RaAward.COMPLETED -> "Completed" to "every achievement, softcore"
                RaAward.BEATEN_HARDCORE -> "Beaten" to "in hardcore"
                RaAward.BEATEN -> "Beaten" to "in softcore"
                else -> null
            }
            if (own == null && award == null) return@mapNotNull null
            val at = own?.at?.takeIf { it > 0 } ?: if (award != null) raDate(e?.HighestAwardDate) else 0L
            Exhibit("done:${g.stableKey}", g.name, label(g.platform), at, 0, 0, e?.ImageIcon, g, RoomKind.FINISHED, join(if (own != null) "Finished" else award!!.first, day(at)), join(label(g.platform), if (own != null) null else award!!.second))
        }.distinctBy { it.game?.raGameId ?: it.key }.sortedWith(compareByDescending<Exhibit> { it.at }.thenBy { it.title }).take(FINISHED_MOST)
    }

    /** 955, pure: the consoles your games are for, the ones with the most games first. */
    fun consoles(games: List<Game>, playtime: Map<String, Long>, label: (String) -> String): List<Exhibit> = games.filter { it.sourceType != SourceType.APP }.distinctBy { it.stableKey }
        .groupBy { label(it.platform) }.entries.sortedWith(compareByDescending<Map.Entry<String, List<Game>>> { it.value.size }.thenBy { it.key }).take(CONSOLES_MOST)
        .map { (name, l) ->
            val ms = l.sumOf { playtime[it.stableKey] ?: 0L }
            Exhibit("console:${l.first().platform}", name, l.first().platform, 0L, 0, 0, null, null, RoomKind.CONSOLES, count(l.size), if (ms >= HOUR) "${hours(ms)} played" else "On this handheld", l.size.toLong())
        }

    fun count(n: Int) = if (n == 1) "1 game" else "$n games"

    /** What a room's sign says under its name. */
    fun under(r: Room): String? = when (r.kind) {
        RoomKind.ENTRANCE -> null
        RoomKind.MASTERY -> {
            val c = java.util.Calendar.getInstance()
            val y = r.slots.map { it.exhibit.at }.filter { it > 0 }.map { c.timeInMillis = it; c.get(java.util.Calendar.YEAR) }
            if (y.isEmpty()) null else if (y.min() == y.max()) "${y.min()}" else "${y.max()} to ${y.min()}"
        }
        RoomKind.PLAYED -> "${hours(r.slots.sumOf { it.exhibit.amount })} in ${count(r.slots.size)}"
        RoomKind.FINISHED -> count(r.slots.size)
        RoomKind.CONSOLES -> count(r.slots.sumOf { it.exhibit.amount }.toInt())
    }

    /** What stands at the end of a row of rooms. */
    fun end(kind: RoomKind, all: List<Exhibit>): String {
        val l = all.filter { it.kind == kind }
        return when (kind) {
            RoomKind.PLAYED -> "${hours(l.sumOf { it.amount })} together"
            RoomKind.FINISHED -> if (l.size == 1) "1 game finished" else "${l.size} games finished"
            RoomKind.CONSOLES -> if (l.size == 1) "1 console" else "${l.size} consoles"
            else -> if (l.isEmpty()) "Your first mastery goes here" else if (l.size == 1) "1 game mastered" else "${l.size} games mastered"
        }
    }

    /** Pure: the game nearest to a mastery (in hardcore), for the empty hall. */
    fun closest(ra: Collection<RaCompletionEntry>): Closest? = ra
        .filter { RaAward.from(it.HighestAwardKind) != RaAward.MASTERED && (it.MaxPossible ?: 0) > 0 && (it.NumAwardedHardcore ?: 0) in 1 until (it.MaxPossible ?: 0) }
        .minByOrNull { (it.MaxPossible ?: 0) - (it.NumAwardedHardcore ?: 0) }
        ?.let { Closest(it.Title ?: return null, it.NumAwardedHardcore ?: 0, it.MaxPossible ?: 0) }

    /** What was done for it, in plain words. */
    fun how(e: Exhibit): String = (if (e.total > 0) "All ${e.total} achievements" else "Every achievement") + if (e.steam) " on Steam" else ", in hardcore"

    fun day(at: Long): String? = if (at <= 0L) null else java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(at))
}
