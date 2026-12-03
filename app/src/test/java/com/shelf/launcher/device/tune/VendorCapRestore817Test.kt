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

/**
 * 817c (RP Classic, 3 Dec 2026: after Restore stock on 0.7.0 the CPUs were held at 499 / 691 MHz until a reboot).
 * msm_performance reads "cpu:0" for "no cap"; the tuner saved that before its first limit and wrote it back when the limit
 * went away - a 0 written to cpu_max_freq IS a cap (the kernel raises it to the lowest step). Fails on the old code.
 */
@RunWith(RobolectricTestRunner::class)
class VendorCapRestore817Test {
    private lateinit var ctx: Context
    private val msm = "/sys/kernel/msm_performance/parameters/cpu_max_freq"
    private val unset = "0:0 1:0 2:0 3:0 4:0 5:0 6:0 7:0"
    /** TuneSim's model: policy0 = cpus 0-2 (top 2016000), policy3 = 3-6 (2803200), policy7 = 7 (3187200). */
    private val noCap = "0:2016000 1:2016000 2:2016000 3:2803200 4:2803200 5:2803200 6:2803200 7:3187200"

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        listOf("tuner", "tuner_stock_sim").forEach { ctx.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
        assertTrue(TuneSim.set(true, isolatedQa = true))
        TuneSim.write(msm, unset)
        TuneHardware.resetCaches()
        Tuner.resetSupported()
    }

    @After fun tearDown() { TuneSim.set(false, isolatedQa = true); Tuner.resetSupported() }

    @Test fun stockAfterALimitNeverWritesAZeroCap() {
        Tuner.start(ctx)
        TuneStore(ctx).setGlobal(TuneProfile(tier = PowerTier.ECO, governor = PowerTier.ECO.governor))
        Tuner.applyGlobal(ctx)
        val limited = TuneSim.read(msm)!!
        assertFalse("Eco writes real caps", limited.contains(":0 ") || limited.endsWith(":0"))
        TuneStore(ctx).setGlobal(TuneProfile())
        Tuner.restoreStock(ctx)
        val after = TuneSim.read(msm)!!
        assertFalse("no cpu:0 cap written back: $after", Regex("(^|\\s)\\d+:0(\\s|$)").containsMatchIn(after))
        assertEquals("each CPU back to its cluster's top speed", noCap, after)
    }

    @Test fun msmNoCapOnlyRewritesZerosInMaxLists() {
        val tops = (0..2).associateWith { 2016000 } + (3..6).associateWith { 2803200 } + mapOf(7 to 3187200)
        assertEquals(noCap, Tuner.msmNoCap(msm, unset, tops))
        assertEquals("real vendor caps stay", "0:1497600 3:1996800", Tuner.msmNoCap(msm, "0:1497600 3:1996800", tops))
        assertEquals("min lists unchanged (0 = no floor)", unset, Tuner.msmNoCap("/sys/kernel/msm_performance/parameters/cpu_min_freq", unset, tops))
        assertEquals("boosts unchanged", "1", Tuner.msmNoCap("/proc/sys/walt/sched_boost", "1", tops))
        assertNull("a CPU without a known top: nothing written", Tuner.msmNoCap(msm, "8:0", tops))
    }
}
