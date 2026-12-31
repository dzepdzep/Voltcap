package com.shelf.launcher.ui

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val STAMP = Regex("""^(\d{4}-\d{2}-\d{2})[ T](\d{2}:\d{2}(?::\d{2})?).*""")

/** A RetroAchievements time ("2026-12-01 10:00:00" or "2026-12-01T10:00:00+00:00", always UTC) as a moment; null for any other text. */
private fun stampOf(raw: String): Date? = STAMP.find(raw.trim())?.let { m ->
    val time = m.groupValues[2].let { if (it.length == 5) "$it:00" else it }
    runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC"); isLenient = false }.parse(m.groupValues[1] + " " + time)
    }.getOrNull()
}

/**
 * Update 876: the day an achievement was earned (or a comment written), as people write it and like "Last played" beside it:
 * "Dec 1, 2026", in the handheld's own language and time. Every list showed the raw text of the site ("2026-12-01 10:00:00"),
 * whose day is the UTC one. Text that isn't such a time stays as given. [caps]: for a page
 * that writes in capitals.
 */
internal fun earnedDay(raw: String, caps: Boolean = false): String =
    stampOf(raw)?.let { DateFormat.getDateInstance(DateFormat.MEDIUM).format(it).let { d -> if (caps) d.uppercase() else d } } ?: raw.trim()

/** [earnedDay] with the time ("Dec 1, 2026 10:00"). */
internal fun earnedDayAndTime(raw: String): String = stampOf(raw)?.let {
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(it) + " " + dayClock(it)
} ?: raw.trim()

/** 919: only the time of it ("10:00"), in the handheld's own time: the timeline's days were already the handheld's, its times the site's. Empty without one. */
internal fun earnedClock(raw: String): String = stampOf(raw)?.let(::dayClock) ?: ""

/** 919: a time of day as the handheld writes it, 12 or 24 hours (these places always wrote 24). */
internal fun dayClock(at: java.util.Date): String = DateFormat.getTimeInstance(DateFormat.SHORT).format(at).replace('\u202F', ' ')

/** The same day as "yyyy-MM-dd" (a list grouped by day). */
internal fun earnedDayKey(raw: String): String = stampOf(raw)?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it) } ?: raw.trim().take(10)

/** 919: a plain calendar day ("2026-12-31", e.g. a release's) in words, "31 Dec 2026"; no time zone in it, so it never moves to the day before. */
internal fun plainDayText(iso: String): String = runCatching {
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(iso.trim().take(10))!!)
}.getOrDefault(iso.trim())
