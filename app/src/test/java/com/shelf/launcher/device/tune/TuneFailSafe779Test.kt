package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** 779 safety audit: the fail-safe rules (pure). */
class TuneFailSafeRules779Test {
    @Test fun theFanKeepsItsSpeedWithinTheGraceThenGoesSafe() {
        assertNull(TuneFailSafe.fanPercent(25, 0L))
        assertNull(TuneFailSafe.fanPercent(25, TuneFailSafe.FAN_GRACE_MS - 1))
        assertEquals(80, TuneFailSafe.fanPercent(25, TuneFailSafe.FAN_GRACE_MS))    // a quiet curve speed goes up
        assertEquals(95, TuneFailSafe.fanPercent(95, 60_000L))                      // a fan already faster is never slowed
        assertEquals(80, TuneFailSafe.fanPercent(null, 60_000L))
    }
    @Test fun theGuardSaysItIsBlindOnlyAfterAWhile() {
        assertFalse(TuneFailSafe.heatBlind(9_999L))
        assertTrue(TuneFailSafe.heatBlind(TuneFailSafe.HEAT_BLIND_MS))
    }
}

/** 779: the heat guard on the QA app's simulated hardware - no readings during a game: blind, step kept, cleared at game end. */
@RunWith(RobolectricTestRunner::class)
class HeatGuardBlind779Test {
    private lateinit var ctx: Context

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(TuneSim.set(true, isolatedQa = true))
        Tuner.resetSupported()
    }
    @After fun tearDown() {
        runCatching { Tuner.onGameEnded(ctx) }
        TuneSim.set(false, isolatedQa = true)
        Tuner.resetSupported()
    }

    @Test fun noReadingsMakeTheGuardSayItIsBlindAndKeepItsStep() {
        val app = "com.example.hot"
        val store = TuneStore(ctx)
        store.setForKey(app, TuneProfile())
        store.heatGuard = true
        store.heatGuardPreset = HeatGuardPreset.AGGRESSIVE
        store.heatGuardC = 85
        Tuner.onGameLaunch(ctx, app, "Hot", app)
        repeat(60) { Tuner.heatTick(95f, 1_000L) }
        val cut = Tuner.status.value.heatCut
        assertTrue(cut > 0)
        assertFalse(Tuner.status.value.heatBlind)
        repeat(9) { Tuner.heatTick(null, 1_000L) }
        assertFalse("not blind before 10 s", Tuner.status.value.heatBlind)
        repeat(2) { Tuner.heatTick(null, 1_000L) }
        assertTrue(Tuner.status.value.heatBlind)
        assertEquals("the step it held stays (the safe direction)", cut, Tuner.status.value.heatCut)
        Tuner.heatTick(90f, 1_000L)
        assertFalse("a reading again: no longer blind", Tuner.status.value.heatBlind)
        repeat(11) { Tuner.heatTick(null, 1_000L) }
        assertTrue(Tuner.status.value.heatBlind)
        Tuner.onGameEnded(ctx)
        assertFalse("the game ended: nothing left over", Tuner.status.value.heatBlind)
    }
}

/** 779: a Curve fan whose driving service stopped goes back to the handheld's own fan mode (simulated hardware). */
@RunWith(RobolectricTestRunner::class)
class ManualFanRelease779Test {
    private lateinit var ctx: Context

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(TuneSim.set(true, isolatedQa = true))
        TuneSim.addFan()
        Tuner.resetSupported()
    }
    @After fun tearDown() {
        runCatching { Tuner.onGameEnded(ctx) }
        TuneSim.set(false, isolatedQa = true)
        Tuner.resetSupported()
    }

    @Test fun theFanGoesBackToTheHandheldWhenNothingDrivesIt() {
        val app = "com.example.fan"
        TuneStore(ctx).setForKey(app, TuneProfile(fan = FanMode.CURVE))
        val before = TuneSim.fanMode
        Tuner.onGameLaunch(ctx, app, "Fan", app)
        assertEquals("Voltcap's manual fan mode while the curve runs", 6, TuneSim.fanMode)
        assertTrue(Tuner.releaseManualFan())
        assertEquals("the handheld's own mode again", before, TuneSim.fanMode)
        assertFalse("nothing to release twice", Tuner.releaseManualFan())
    }

    @Test fun aSystemFanIsLeftAlone() {
        val app = "com.example.sys"
        TuneStore(ctx).setForKey(app, TuneProfile(fan = FanMode.SYSTEM))
        Tuner.onGameLaunch(ctx, app, "Sys", app)
        assertFalse(Tuner.releaseManualFan())
    }
}
