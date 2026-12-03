package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 817d (D512, RP Classic HW-40 T2, 3 Dec 2026): killed under Eco, the reopened app wrote the leftover Eco caps back as
 * "stock". "Limits on the chip" was recorded only after a write where every file succeeded - one refused file (a governor)
 * and nothing was recorded, so the next process read the chip as stock. Fails on the old code.
 */
@RunWith(RobolectricTestRunner::class)
class DirtyMark817dTest {
    private lateinit var ctx: Context
    private val p0max = "/sys/devices/system/cpu/cpufreq/policy0/scaling_max_freq"
    private val prefs get() = ctx.getSharedPreferences("tuner_stock_sim", Context.MODE_PRIVATE)

    private fun field(n: String) = Tuner::class.java.getDeclaredField(n).apply { isAccessible = true }
    /** What a new process starts with: no stock in memory, nothing known about the marker. */
    private fun restart() { listOf("stock", "dirtyWritten", "vendorSaved").forEach { field(it).set(null, null) } }
    private fun capture() = Tuner::class.java.getDeclaredMethod("captureStock", Context::class.java).apply { isAccessible = true }.invoke(Tuner, ctx)

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        listOf("tuner", "tuner_stock_sim").forEach { ctx.getSharedPreferences(it, Context.MODE_PRIVATE).edit().clear().commit() }
        assertTrue(TuneSim.set(true, isolatedQa = true))
        TuneHardware.resetCaches()
        Tuner.resetSupported()
        restart()
        field("appCtx").set(null, ctx.applicationContext)
    }

    @After fun tearDown() { TuneSim.refuse = null; TuneSim.set(false, isolatedQa = true); Tuner.resetSupported() }

    private fun eco() {
        TuneStore(ctx).setGlobal(TuneProfile(tier = PowerTier.ECO, governor = PowerTier.ECO.governor))
        Tuner.applyGlobal(ctx)
    }

    @Test fun killedUnderALimitWithARefusedFileStillRestoresRealStock() {
        val stockMax = TuneSim.read(p0max)!!
        capture()
        TuneSim.refuse = { it.endsWith("scaling_governor") }
        eco()
        assertNotEquals("Eco caps written", stockMax, TuneSim.read(p0max))
        assertTrue("limits recorded as on the chip although a file was refused", prefs.getBoolean("dirty", false))
        // The process is killed; the next one starts with the caps still on the chip.
        restart()
        TuneStore(ctx).setGlobal(TuneProfile())
        capture()
        Tuner.restoreStock(ctx)
        assertEquals("the real stock comes back, not the leftover cap", stockMax, TuneSim.read(p0max))
    }

    @Test fun aCompleteStockWriteClearsTheMarkAndAFailedOneKeepsIt() {
        capture()
        eco()
        assertTrue(prefs.getBoolean("dirty", false))
        TuneSim.refuse = { it.endsWith("scaling_governor") }
        TuneStore(ctx).setGlobal(TuneProfile())
        Tuner.restoreStock(ctx)
        assertTrue("stock not completely back: still marked", prefs.getBoolean("dirty", false))
        TuneSim.refuse = null
        Tuner.restoreStock(ctx)
        assertFalse("stock completely back: cleared", prefs.getBoolean("dirty", false))
    }
}
