package com.shelf.launcher.data

import com.shelf.launcher.data.PlaytimeStore.Session
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 932: PXPlay's own time in the play calendar, never counted twice beside a game started from Voltcap. */
@RunWith(RobolectricTestRunner::class)
class Streams932Test {
    private val m = 60_000L
    private val px = GameClients.PXPLAY
    private val games = mapOf("widget:$px/g-astro" to px)

    @Test fun eachTimeInFrontIsKept() {
        fun e(t: Int, at: Long) = ContinueApps.Ev(px, "A", t, at)
        val r = ContinueApps.foreground(listOf(e(ContinueApps.RESUMED, 10 * m), e(ContinueApps.PAUSED, 40 * m), e(ContinueApps.RESUMED, 90 * m)), setOf(px), 0, 100 * m)
        assertEquals(listOf(Session(px, 10 * m, 30 * m), Session(px, 90 * m, 10 * m)), r.stretches)
    }

    @Test fun shortBreaksAreOneStretchAndItReadsBack() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val raw = ContinueApps.packStreams(listOf(Session(px, 0, 10 * m), Session(px, 11 * m, 5 * m), Session(px, 60 * m, 5 * m)))
        app.getSharedPreferences(Profiles.run { ensure(app); fileFor("continue_apps") }, 0).edit().putString("streams", raw).commit()
        assertEquals(listOf(Session(px, 0, 15 * m), Session(px, 60 * m, 5 * m)), ContinueApps.streams(app))
        val day = PlayCalendar.load(app, now = 2 * 3600_000L)
        assertEquals(20 * m, day.days.values.sumOf { it.ms }); assertEquals(px, day.days.values.single().games.single().key)
        ContinueApps.clear(app, px)
        assertEquals(emptyList<Session>(), ContinueApps.streams(app))
    }

    /** 936: the recap counts PXPlay's own time as the calendar does, by its name; PXPlay opened from Voltcap is in both logs and counts once (D1004). */
    @Test fun theRecapCountsItOnce() {
        val app = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        assertEquals(listOf(Session(px, 200 * m, 15 * m)), ContinueApps.unnamed(listOf(Session(px, 100 * m, 30 * m), Session(px, 200 * m, 15 * m)), listOf(Session(px, 100 * m, 30 * m)), emptyMap()))
        val now = System.currentTimeMillis()
        app.getSharedPreferences(Profiles.run { ensure(app); fileFor("continue_apps") }, 0).edit().putString("streams", ContinueApps.packStreams(listOf(Session(px, now - 40 * m, 25 * m)))).commit()
        val week = YearRecap.Period(now - 60 * m, now, "t", "t", YearRecap.Kind.WEEK, 0)
        assertEquals(25 * m, YearRecap.build(app, week) { null }.totalMs); assertEquals(px, YearRecap.build(app, week) { null }.topGames.single().key)
        assertEquals(listOf(25 * m), YearRecap.totals(app, listOf(week))); assertEquals(px, YearRecap.keysIn(app, week).single().key)
        ContinueApps.clear(app, px)
        // its name and icon, not "psplay.grill"
        org.robolectric.Shadows.shadowOf(app.packageManager).installPackage(android.content.pm.PackageInfo().apply { packageName = px; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = px; nonLocalizedLabel = "PXPlay" } })
        assertEquals("PXPlay", playedApp(app, px)?.name); assertEquals(SourceType.APP, playedApp(app, px)?.sourceType)
        assertEquals(null, playedApp(app, "/roms/gba/a.gba")); assertEquals(null, playedApp(app, "com.not.there"))
    }

    @Test fun aGameStartedHereIsNotCountedAgain() {
        // The game ran 60 min in front, with a break; afterwards 20 min something else in PXPlay.
        val s = listOf(Session(px, 100 * m, 30 * m), Session(px, 200 * m, 30 * m), Session(px, 300 * m, 20 * m), Session("com.limelight", 100 * m, 30 * m))
        assertEquals(listOf(Session("com.limelight", 100 * m, 30 * m), Session(px, 300 * m, 20 * m)),
            ContinueApps.unnamed(s, listOf(Session("widget:$px/g-astro", 100 * m, 60 * m)), games).sortedBy { it.start })
        assertEquals("another game changes nothing", s.sortedBy { it.start }, ContinueApps.unnamed(s, listOf(Session("/roms/x.sfc", 100 * m, 60 * m)), games).sortedBy { it.start })
        // Half an hour by hand before the game: that half stays.
        assertEquals(listOf(Session(px, 0, 30 * m)), ContinueApps.unnamed(listOf(Session(px, 0, 60 * m)), listOf(Session("widget:$px/g-astro", 30 * m, 30 * m)), games))
    }
}
