package com.shelf.launcher.ui

import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameSyncStatus
import com.shelf.launcher.data.SaveCapsules
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.SyncState
import com.shelf.launcher.data.YearRecap
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Updates 856 / 857: what the recap says against the time before, its short times and calendar, and the vault's side panel. */
class Recap856Test {
    private fun at(y: Int, m: Int, d: Int, h: Int = 0, min: Int = 0) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis
    private val hour = 3_600_000L
    private val say = { ms: Long -> "${ms / hour} h" }

    @Test fun aRunningWeekIsComparedAsFarAsItHasCome() {
        // Wednesday 16 December 2026, 15:00.
        val p = YearRecap.period(YearRecap.Kind.WEEK, 0, at(2026, 12, 16, 15))
        val b = YearRecap.before(p)!!
        assertEquals(at(2026, 12, 7), b.first)
        assertEquals(at(2026, 12, 9, 15), b.last)
    }

    @Test fun aFinishedStretchIsComparedWithTheWholeOneBefore() {
        val now = at(2026, 12, 16, 15)
        val week = YearRecap.before(YearRecap.period(YearRecap.Kind.WEEK, -1, now))!!
        assertEquals(at(2026, 11, 30), week.first); assertEquals(at(2026, 12, 7) - 1, week.last)
        // (March against all of February, though March is longer - and February against all 31 days of January.)
        val march = YearRecap.before(YearRecap.period(YearRecap.Kind.MONTH, -9, now))!!
        assertEquals(at(2026, 2, 1), march.first); assertEquals(at(2026, 3, 1) - 1, march.last)
        val feb = YearRecap.before(YearRecap.period(YearRecap.Kind.MONTH, -10, now))!!
        assertEquals(at(2026, 1, 1), feb.first); assertEquals(at(2026, 2, 1) - 1, feb.last)
        val year = YearRecap.before(YearRecap.period(YearRecap.Kind.YEAR, -1, now))!!
        assertEquals(at(2024, 1, 1), year.first); assertEquals(at(2025, 1, 1) - 1, year.last)
    }

    @Test fun theLastDaysOfALongMonthStayInTheShortOneBefore() {
        val b = YearRecap.before(YearRecap.period(YearRecap.Kind.MONTH, 0, at(2026, 3, 30, 12)))!!
        assertEquals(at(2026, 2, 1), b.first); assertEquals(at(2026, 3, 1) - 1, b.last)
    }

    @Test fun anAnniversaryHasNothingBefore() =
        assertNull(YearRecap.before(YearRecap.Period(at(2025, 5, 1), at(2026, 5, 1), "Your first year with Voltcap", "anniv-1")))

    @Test fun moreLessAndAboutTheSame() {
        assertEquals("3 h more than at this point last week" to true, recapCompare(10 * hour, 7 * hour, "week", true, say))
        assertEquals("3 h less than the month before" to false, recapCompare(7 * hour, 10 * hour, "month", false, say))
        assertEquals("About as much as the year before" to null, recapCompare(100 * hour, 101 * hour, "year", false, say))
        // (A few minutes on hardly any play are no trend.)
        assertNull(recapCompare(4 * 60_000L, 60_000L, "week", true, say).second)
    }

    @Test fun aBarSaysWhatTheListSays() {
        assertEquals("<1m", recapShort(20_000L)); assertEquals("45m", recapShort(45 * 60_000L))
        assertEquals("2h", recapShort(2 * hour)); assertEquals("2.5h", recapShort(2 * hour + 30 * 60_000L)); assertEquals("55h", recapShort(55 * hour + 45 * 60_000L))
    }

    @Test fun theCalendarStartsOnMonday() {
        assertEquals("1 June 2026 is a Monday", 0, recapLead(at(2026, 6, 1)))
        assertEquals("1 December 2026 is a Tuesday", 1, recapLead(at(2026, 12, 1)))
        assertEquals("1 November 2026 is a Sunday", 6, recapLead(at(2026, 11, 1)))
    }

    @Test fun aSmallShareIsNotNothing() {
        assertEquals("<1 %", recapShare(1L, 1_000L)); assertEquals("38 %", recapShare(38L, 100L)); assertEquals("100 %", recapShare(5L, 5L))
    }

    @Test fun theVaultSaysWhereASaveIs() {
        val g = Game("Probe", "GBA", 1, SourceType.ROM, romPath = "/r/a.gba")
        fun cap(where: String, kind: SaveCapsules.Kind) = SaveCapsules.Capsule(g, listOf(SaveCapsules.SaveItem("a", where, 1L, 1L, kind)), null, true)
        val pending = GameSyncStatus(state = SyncState.PENDING)
        assertEquals("on this device", vaultWhere(pending, cap("RetroArch saves · a.srm", SaveCapsules.Kind.SAVE_FILE)))
        assertEquals("on Google Drive, from Thor", vaultWhere(pending, cap("RetroArch · synced from Thor", SaveCapsules.Kind.SYNCED_FROM_OTHER_DEVICE)))
        assertEquals("on Google Drive, from another device", vaultWhere(pending, cap("RetroArch", SaveCapsules.Kind.DRIVE)))
        assertEquals("safe on Google Drive", vaultWhere(GameSyncStatus(state = SyncState.SYNCED, lastSuccessAt = 5L), null))
    }

    @Test fun thePanelOnlyWhereThereIsRoom() {
        assertTrue("Flip 2", vaultHasSide(698)); assertTrue("Thor", vaultHasSide(853)); assertFalse("4:3", vaultHasSide(640))
    }
}
