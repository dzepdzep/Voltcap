package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 893 (D513, RP Classic, 3 Dec 2026): a stock snapshot taken during the handheld's app-launch boost kept the raised CPU floor as
 * "stock" (policy0 1478400 instead of 921600 after Stock). Fails on the old code.
 */
@RunWith(RobolectricTestRunner::class)
class StockFloor893Test {
    private lateinit var ctx: Context
    private val p0min = "/sys/devices/system/cpu/cpufreq/policy0/scaling_min_freq"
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

    @Test fun aFloorReadDuringTheLaunchBoostIsNotKeptAsStock() {
        val real = TuneSim.read(p0min)!!
        val raised = TuneHardware.clusters().first { p0min.startsWith(it.policy) }.freqs.first { it > real.toInt() }.toString()
        TuneSim.files[p0min] = raised
        capture()
        TuneSim.files[p0min] = real // the boost is over
        eco()
        TuneStore(ctx).setGlobal(TuneProfile())
        Tuner.restoreStock(ctx)
        assertEquals("the floor the handheld really has", real, TuneSim.read(p0min))
    }

    @Test fun aFloorUnderVoltcapsOwnLimitIsNeverTakenForStock() {
        val floors = TuneHardware.clusters().associate { it.policy to TuneHardware.currentMin(it) }
        val c = TuneHardware.clusters().last()
        val high = c.freqs[c.freqs.size / 2]
        TuneSim.files["${c.policy}/scaling_min_freq"] = "$high"
        capture()
        eco() // (the floors go to the chip's lowest under a limit)
        eco()
        TuneStore(ctx).setGlobal(TuneProfile())
        Tuner.restoreStock(ctx)
        assertEquals("the handheld's own floor comes back ($floors)", "$high", TuneSim.read("${c.policy}/scaling_min_freq"))
    }
}
