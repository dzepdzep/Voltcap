package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 816 (HW-38 read-only tables, 3 Dec 2026): TuneSim carries the owner's handhelds' REAL tables. RP Classic: two clusters
 * (10 / 12 steps, 1.96 / 2.4 GHz) and an Adreno with 7 levels. KONKR: two clusters (16 / 16 steps, 2.0 / 2.05 GHz) and a Mali -
 * no GPU for the tuner, named so the tuner page says GPU tuning is off. Also the blind reading (HW-36): temp:none = no reading.
 */
@RunWith(RobolectricTestRunner::class)
class TuneReal816Test {
    private lateinit var ctx: Context

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(TuneSim.set(true, isolatedQa = true))
        Tuner.resetSupported()
    }

    @After fun tearDown() { TuneSim.set(false, isolatedQa = true); Tuner.resetSupported() }

    @Test fun rpClassicTablesAreTheRealOnes() {
        assertTrue(TuneSim.realTables("RPC"))
        val c = TuneHardware.clusters()
        assertEquals(listOf("policy0", "policy6"), c.map { it.policy.substringAfterLast('/') })
        assertEquals(1958400, c[0].maxKhz); assertEquals(10, c[0].freqs.size)
        assertEquals(2400000, c[1].maxKhz); assertEquals(12, c[1].freqs.size)
        val g = TuneHardware.gpu()!!
        assertEquals(listOf(1010, 955, 850, 765, 605, 500, 340), g.levelMhz)
        assertNull("an Adreno is tuned - no unsupported-GPU note", TuneHardware.unsupportedGpu())
    }

    @Test fun konkrHasNoTunableGpuAndSaysMali() {
        assertTrue(TuneSim.realTables("KONKR"))
        val c = TuneHardware.clusters()
        assertEquals(2, c.size); assertEquals(2000000, c[0].maxKhz); assertEquals(2050000, c[1].maxKhz)
        assertNull("no kgsl node on a Mali: no GPU writes", TuneHardware.gpu())
        assertEquals("Mali", TuneHardware.unsupportedGpu())
    }

    @Test fun anUnknownHandheldChangesNothing() {
        val before = TuneHardware.clusters().map { it.policy }
        assertTrue(!TuneSim.realTables("NOPE"))
        assertEquals(before, TuneHardware.clusters().map { it.policy })
    }

    @Test fun noReadingIsBlind() {
        TuneSim.tempC = null
        assertNull("temp:none - the guard and the fan see no reading", TuneHardware.socTempC())
    }
}
