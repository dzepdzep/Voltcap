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
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(it) + " " + SimpleDateFormat("HH:mm", Locale.getDefault()).format(it)
} ?: raw.trim()

/** The same day as "yyyy-MM-dd" (a list grouped by day). */
internal fun earnedDayKey(raw: String): String = stampOf(raw)?.let { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(it) } ?: raw.trim().take(10)
