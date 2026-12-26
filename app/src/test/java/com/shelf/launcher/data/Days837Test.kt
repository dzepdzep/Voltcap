package com.shelf.launcher.data

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

/** 837, D623: "yesterday" is the day before on the calendar, not 24 hours - a game played at 23:00 said "Today" until 23:00 the next day. */
class Days837Test {
    private val vienna: TimeZone = TimeZone.getTimeZone("Europe/Vienna")
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int = 0, zone: TimeZone = vienna): Long =
        Calendar.getInstance(zone).apply { clear(); set(y, mo - 1, d, h, mi) }.timeInMillis

    @Test fun lateEveningIsYesterdayTheNextMorning() {
        assertEquals(1, daysAgo(at(2026, 12, 25, 23), at(2026, 12, 26, 8), vienna))
        assertEquals(0, daysAgo(at(2026, 12, 26, 0, 5), at(2026, 12, 26, 23, 55), vienna))
        assertEquals(1, daysAgo(at(2026, 12, 25, 0, 5), at(2026, 12, 26, 23, 55), vienna))
    }

    /** Just after midnight at home is still the day before in UTC. */
    @Test fun theDayIsTheLocalOne() {
        assertEquals(0, daysAgo(at(2026, 7, 10, 0, 30), at(2026, 7, 10, 20), vienna))
        val la = TimeZone.getTimeZone("America/Los_Angeles")
        assertEquals(0, daysAgo(at(2026, 7, 10, 15, zone = la), at(2026, 7, 10, 22, zone = la), la))
    }

    /** The clocks change on 29 March and 25 October 2026: a day of 23 or 25 hours is one day. */
    @Test fun clockChangesCountAsOneDay() {
        assertEquals(1, daysAgo(at(2026, 3, 28, 12), at(2026, 3, 29, 12), vienna))
        assertEquals(1, daysAgo(at(2026, 10, 24, 23, 30), at(2026, 10, 25, 23, 30), vienna))
        assertEquals(7, daysAgo(at(2026, 10, 20, 22), at(2026, 10, 27, 1), vienna))
    }
}
