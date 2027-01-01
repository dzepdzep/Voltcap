package com.shelf.launcher.data

import com.shelf.launcher.data.PlayCalendar as P
import com.shelf.launcher.data.PlaytimeStore.Session
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 930: the play calendar's counting: days, midnight, the summer clock, years, days in a row. */
class PlayCalendar930Test {
    private val zone = TimeZone.getTimeZone("Europe/Vienna")
    private fun at(y: Int, m: Int, d: Int, h: Int = 12, min: Int = 0) = Calendar.getInstance(zone).apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis
    private val min = 60_000L
    private fun book(now: Long, vararg s: Session, full: Boolean = false) = P.book(s.toList(), now, full, zone = zone)

    @Test fun playOverMidnightCountsOnBothDays() {
        val b = book(at(2027, 1, 1), Session("a", at(2026, 12, 31, 23, 30), 90 * min))
        assertEquals(30 * min, b.days[P.dayOf(2026, 11, 31)]!!.ms); assertEquals(60 * min, b.days[P.dayOf(2027, 0, 1)]!!.ms)
        assertEquals("over the turn of the year", 2, b.streak)
        // Seconds over midnight are no second day.
        val few = book(at(2027, 1, 1), Session("a", at(2026, 12, 31, 23, 0), 60 * min + 20_000))
        assertEquals(setOf(P.dayOf(2026, 11, 31)), few.days.keys); assertEquals(60 * min + 20_000, few.days.values.single().ms)
        val late = P.split(Session("a", at(2026, 12, 31, 23, 59) + 40_000, 60 * min), zone)
        assertEquals(1, late.size); assertEquals(P.dayOf(2027, 0, 1), localDay(late[0].start, zone)); assertEquals(60 * min, late[0].ms)
    }

    @Test fun theLongAndTheShortDay() { // (28 March 2027 has 23 hours there, 31 October 25)
        val spring = P.split(Session("a", at(2027, 3, 27, 23), 27 * 60 * min), zone)
        assertEquals(listOf(60L, 23 * 60L, 3 * 60L), spring.map { it.ms / min })
        val autumn = P.split(Session("a", at(2027, 10, 30, 23), 27 * 60 * min), zone)
        assertEquals(listOf(60L, 25 * 60L, 60L), autumn.map { it.ms / min })
    }

    @Test fun daysInARow() {
        val d = { day: Int -> Session("a", at(2026, 12, day), 20 * min) }
        val b = book(at(2026, 12, 20), d(3), d(4), d(5), d(6), d(18), d(19))
        assertEquals("today isn't over", 2, b.streak); assertFalse(b.playedToday()); assertEquals(4, b.best); assertEquals(P.dayOf(2026, 11, 18), b.streakFrom)
        assertTrue(b.inStreak(P.dayOf(2026, 11, 19))); assertFalse(b.inStreak(P.dayOf(2026, 11, 20))); assertFalse(b.inStreak(P.dayOf(2026, 11, 6)))
        assertEquals("a day without play ends it", 0, book(at(2026, 12, 21), d(18), d(19)).streak)
        assertEquals(0, book(at(2026, 12, 21)).best); assertNull(book(at(2026, 12, 21)).since)
    }

    @Test fun aDaysGamesMostTimeFirst() {
        val b = book(at(2026, 12, 20, 22), Session("a", at(2026, 12, 20, 9), 20 * min), Session("b", at(2026, 12, 20, 10), 30 * min), Session("a", at(2026, 12, 20, 18), 15 * min), Session("c", at(2026, 12, 20, 11), 0))
        assertEquals(listOf(P.GamePlay("a", 35 * min, 2, at(2026, 12, 20, 9)), P.GamePlay("b", 30 * min, 1, at(2026, 12, 20, 10))), b.days[b.today]!!.games)
    }

    @Test fun monthsAndTheirPages() {
        assertEquals(P.dayOf(2027, 0, 1), P.monthFrom(P.dayOf(2026, 11, 1), 1)); assertEquals(P.dayOf(2026, 11, 1), P.monthFrom(P.dayOf(2027, 0, 1), -1))
        assertEquals("31 January, a month on", P.dayOf(2027, 1, 28), P.sameDay(P.dayOf(2027, 0, 31), 1)); assertEquals(P.dayOf(2028, 1, 29), P.sameDay(P.dayOf(2028, 0, 31), 1))
        // January 2027 begins on a Friday.
        assertEquals(P.dayOf(2026, 11, 28), P.pageStart(P.dayOf(2027, 0, 1), Calendar.MONDAY)); assertEquals(P.dayOf(2026, 11, 27), P.pageStart(P.dayOf(2027, 0, 1), Calendar.SUNDAY))
        assertEquals(P.dayOf(2026, 11, 26), P.pageStart(P.dayOf(2027, 0, 1), Calendar.SATURDAY))
        assertEquals("a month beginning on the week's first day", P.dayOf(2027, 1, 1), P.pageStart(P.dayOf(2027, 1, 1), Calendar.MONDAY))
    }
}
