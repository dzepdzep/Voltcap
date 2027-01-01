package com.shelf.launcher.data

import android.content.Context
import java.util.Calendar
import java.util.TimeZone

/**
 * 930 (the owner's wish): what was played on which day. Built from the same sessions as the recaps and Stats (your other handhelds' too while
 * "Recaps include your other devices" is on, apps taken out of the recaps left out). A day is its number on the calendar where the handheld
 * is ([localDay]); play over midnight counts on both days. Days before the first session kept are "not known", never "not played".
 */
object PlayCalendar {
    /** One game on one day: how long, in how many goes, and when it was first started that day. */
    data class GamePlay(val key: String, val ms: Long, val times: Int, val first: Long)

    data class Day(val id: Long, val ms: Long, val games: List<GamePlay>)

    /** An achievement earned on a day: its badge and its name, where known. */
    data class Unlock(val badge: String?, val title: String?)

    class Book(
        val days: Map<Long, Day>,
        /** The first day anything is known about; null: nothing yet. */
        val since: Long?,
        /** The log is full: older sessions were dropped, so the days around [since] may have had more play. */
        val cut: Boolean,
        val today: Long,
        /** Days in a row up to today (or yesterday: today isn't over), its first day, and the most there ever were. */
        val streak: Int, val streakFrom: Long, val best: Int,
        val others: Map<String, OtherDevices.Info> = emptyMap()
    ) {
        fun playedToday() = today in days
        fun inStreak(day: Long) = streak > 0 && day >= streakFrom && day < streakFrom + streak
    }

    private const val CRUMB = 60_000L

    /** A session cut where a day ends. Less than a minute over midnight stays with the rest. Pure. */
    fun split(s: PlaytimeStore.Session, zone: TimeZone = TimeZone.getDefault()): List<PlaytimeStore.Session> {
        val out = ArrayList<PlaytimeStore.Session>()
        var at = s.start; var left = s.ms
        while (left > 0) {
            val end = startOf(localDay(at, zone) + 1, zone)
            val part = if (end <= at) left else minOf(left, end - at)
            out += PlaytimeStore.Session(s.key, at, part); at += part; left -= part
        }
        if (out.size > 1 && out.last().ms < CRUMB) { val c = out.removeAt(out.lastIndex); out[out.lastIndex] = out.last().let { it.copy(ms = it.ms + c.ms) } }
        if (out.size > 1 && out.first().ms < CRUMB) { val c = out.removeAt(0); out[0] = out.first().let { it.copy(ms = it.ms + c.ms) } }
        return out
    }

    /** When [day] begins. Pure. */
    fun startOf(day: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val (y, m, d) = dateOf(day)
        return Calendar.getInstance(zone).apply { clear(); set(y, m, d) }.timeInMillis
    }

    /** Year, month (0 = January) and day of the month of [day]. Pure. */
    fun dateOf(day: Long): Triple<Int, Int, Int> = utc().apply { timeInMillis = day * 86_400_000L }.let { Triple(it.get(Calendar.YEAR), it.get(Calendar.MONTH), it.get(Calendar.DAY_OF_MONTH)) }

    /** The day a date is. Months run over (month 12 = January of the year after). Pure. */
    fun dayOf(year: Int, month: Int, day: Int): Long = Math.floorDiv(utc().apply { clear(); set(year, month, day) }.timeInMillis, 86_400_000L)

    private fun utc() = Calendar.getInstance(TimeZone.getTimeZone("UTC"))

    /** The first of the month [day] is in. Pure. */
    fun monthOf(day: Long): Long = dateOf(day).let { (y, m, _) -> dayOf(y, m, 1) }

    /** The first of the month [n] months from the one [month] is in. Pure. */
    fun monthFrom(month: Long, n: Int): Long = dateOf(month).let { (y, m, _) -> dayOf(y, m + n, 1) }

    /** The same day of the month, [n] months on; the last one where that month is shorter. Pure. */
    fun sameDay(day: Long, n: Int): Long = monthFrom(day, n).let { first -> minOf(first + dateOf(day).third - 1, monthFrom(first, 1) - 1) }

    /** The day in the top left corner of a month's page: the month's first week, its weeks starting on [firstDay] (Calendar.MONDAY ...). Pure. */
    fun pageStart(month: Long, firstDay: Int): Long {
        val weekday = Math.floorMod(month + 4, 7L).toInt() + 1 // (1 January 1970 was a Thursday; Calendar.SUNDAY = 1)
        return month - Math.floorMod(weekday - firstDay, 7)
    }

    /** The calendar from [sessions]. [full] = the log has reached its size. Pure. */
    fun book(sessions: List<PlaytimeStore.Session>, now: Long, full: Boolean = false, others: Map<String, OtherDevices.Info> = emptyMap(), zone: TimeZone = TimeZone.getDefault()): Book {
        val today = localDay(now, zone)
        val played = sessions.filter { it.ms > 0 }
        val days = played.flatMap { split(it, zone) }.groupBy { localDay(it.start, zone) }.mapValues { (id, list) ->
            Day(id, list.sumOf { it.ms }, list.groupBy { it.key }.map { (k, s) -> GamePlay(k, s.sumOf { it.ms }, s.size, s.minOf { it.start }) }.sortedByDescending { it.ms })
        }
        var end = today; if (end !in days) end--
        var n = 0; while (end - n in days) n++
        var best = 0; var run = 0; var prev = Long.MIN_VALUE
        days.keys.sorted().forEach { d -> run = if (d == prev + 1) run + 1 else 1; best = maxOf(best, run); prev = d }
        return Book(days, days.keys.minOrNull(), full, today, n, end - n + 1, best, others)
    }

    /** Reads it all. Blocking: off the main thread. */
    fun load(c: Context, now: Long = System.currentTimeMillis()): Book {
        val hidden = YearRecap.hiddenKeys(c)
        val sessions = YearRecap.allSessions(c)
        // 932: PXPlay and its like, opened by hand: the day and the time, under the app's name (the games started from here are counted by name).
        val streams = runCatching {
            val games = PinnedShortcuts.games(c).mapNotNull { g -> PinnedShortcuts.packageOf(g)?.takeIf(PlayReady::streams)?.let { g.stableKey to it } }.toMap()
            ContinueApps.unnamed(ContinueApps.streams(c), sessions, games).filter { !StatsExclusions.excluded(c, it.key) }
        }.getOrDefault(emptyList())
        val all = (sessions + streams).filter { it.key !in hidden }
        val others = if (Features.recapOtherDevices.value) runCatching { OtherDevices.info(c) }.getOrDefault(emptyMap()) else emptyMap()
        return book(all, now, sessions.size >= PlaytimeStore.SESSION_LOG_MAX, others)
    }
}
