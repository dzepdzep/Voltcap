package com.shelf.launcher.data

/**
 * 837 (D623): days as on the calendar, where the handheld is. "Today", "yesterday", "3 days ago" were counted in blocks of 24 hours: a game
 * played at 23:00 still said "Today" the next morning, and days in a row were cut at midnight in London, not at yours.
 */
internal fun localDay(at: Long, zone: java.util.TimeZone = java.util.TimeZone.getDefault()): Long = Math.floorDiv(at + zone.getOffset(at), 86_400_000L)

/** Calendar days between [at] and [now]: 0 today, 1 yesterday (never negative, should a clock have been wrong). */
internal fun daysAgo(at: Long, now: Long = System.currentTimeMillis(), zone: java.util.TimeZone = java.util.TimeZone.getDefault()): Int =
    (localDay(now, zone) - localDay(at, zone)).coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
