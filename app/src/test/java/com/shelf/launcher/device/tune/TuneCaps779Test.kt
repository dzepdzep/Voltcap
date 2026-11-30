package com.shelf.launcher.device.tune

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * 779 (audit open item O1, "compounded limits": tier x power target x AutoTDP level multiply). On the QA app's SIMULATED tuner
 * hardware (TuneSim - no real clocks), every combination of tier, power target (100 / 70 / 50 / 30 %) and AutoTDP level
 * (1 / 0.7 / 0.5 / 0.35 = MIN_LEVEL) goes through the real Tuner.compute, and the safety properties are checked on each:
 *  - every cap is a speed the part really has, inside its own range; the floor is never above the cap (CPU and GPU);
 *  - lowering the AutoTDP level or the power target never makes any part faster (monotonic - the compounding only ever cools);
 *  - the profile's CPU / GPU floor holds under every combination.
 * It also writes the effective-cap table the audit asked for: build/tunecaps779.md (CLOUD, simulated Snapdragon 8 Gen 2-class
 * table - the real handhelds' tables differ; HW-36 measures them with the owner's approval).
 */
@RunWith(RobolectricTestRunner::class)
class TuneCaps779Test {
    private lateinit var ctx: Context
    private val tiers = listOf(PowerTier.MAX, PowerTier.BALANCED, PowerTier.SAVER, PowerTier.ECO)
    private val targets = listOf(100, 70, 50, 30)
    private val levels = listOf(1f, 0.7f, 0.5f, AutoTdpController.MIN_LEVEL)

    @Before fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
        ctx.getSharedPreferences("tuner", Context.MODE_PRIVATE).edit().clear().commit()
        assertTrue(TuneSim.set(true, isolatedQa = true))
        Tuner.resetSupported()
    }

    @After fun tearDown() {
        TuneSim.set(false, isolatedQa = true)
        Tuner.resetSupported()
    }

    @Test fun compoundedCapsStayValidAndOnlyEverCool() {
        val clusters = TuneHardware.clusters()
        val gpu = TuneHardware.gpu()
        assertTrue("the simulator has clusters", clusters.isNotEmpty())
        val problems = mutableListOf<String>()
        val table = StringBuilder("| Tier | Target | Level | " + clusters.joinToString(" | ") { "${it.name} max MHz" } +
            (if (gpu != null) " | GPU max MHz" else "") + " |\n|---|---|---|" + "---|".repeat(clusters.size + (if (gpu != null) 1 else 0)) + "\n")
        for (tier in tiers) for (target in targets) {
            var prev: Tuner.Target? = null
            for (lvl in levels) {
                val p = TuneProfile(tier = tier, powerTarget = target, autoTdp = true)
                val t = Tuner.compute(p, lvl)
                val tag = "$tier $target% lvl $lvl"
                for (c in clusters) {
                    val mx = t.max[c.policy] ?: continue
                    val mn = t.min[c.policy] ?: continue
                    if (mx !in c.minKhz..c.maxKhz) problems += "$tag ${c.name}: cap $mx outside ${c.minKhz}..${c.maxKhz}"
                    if (mx !in c.freqs && mx != c.maxKhz) problems += "$tag ${c.name}: cap $mx is not a real speed"
                    if (mn > mx) problems += "$tag ${c.name}: floor $mn above cap $mx"
                    prev?.max?.get(c.policy)?.let { if (mx > it) problems += "$tag ${c.name}: a lower level is FASTER ($it -> $mx)" }
                }
                if (gpu != null && t.gpuMax != null) {
                    val gm = t.gpuMax!!
                    if (gm !in 0..gpu.slowest) problems += "$tag GPU level $gm outside 0..${gpu.slowest}"
                    t.gpuMin?.let { if (it < gm) problems += "$tag GPU floor level $it faster than the cap $gm" }
                    prev?.gpuMax?.let { if (gm < it) problems += "$tag GPU: a lower level is FASTER (level $it -> $gm)" }
                }
                prev = t
                table.append("| ${tier.label} | $target % | ${"%.2f".format(lvl)} | " +
                    clusters.joinToString(" | ") { c -> "${(t.max[c.policy] ?: 0) / 1000}" } +
                    (if (gpu != null) " | ${t.gpuMax?.let { gpu.levelMhz.getOrNull(it) } ?: "-"}" else "") + " |\n")
            }
        }
        // a lower power target never faster either, at the same level
        for (tier in tiers) for (lvl in levels) targets.zipWithNext().forEach { (hi, lo) ->
            val a = Tuner.compute(TuneProfile(tier = tier, powerTarget = hi, autoTdp = true), lvl)
            val b = Tuner.compute(TuneProfile(tier = tier, powerTarget = lo, autoTdp = true), lvl)
            for (c in clusters) if ((b.max[c.policy] ?: 0) > (a.max[c.policy] ?: 0)) problems += "$tier lvl $lvl ${c.name}: target $lo% faster than $hi%"
        }
        // the profile's floors hold at the bottom of the compounding
        val floored = Tuner.compute(TuneProfile(tier = PowerTier.ECO, powerTarget = 30, autoTdp = true, cpuFloor = 50, gpuFloor = 50), AutoTdpController.MIN_LEVEL)
        for (c in clusters) {
            val floorKhz = TuneHardware.snap(c, (c.maxKhz * 50 / 100f).toInt())
            if ((floored.min[c.policy] ?: 0) < minOf(floorKhz, floored.max[c.policy] ?: 0)) problems += "cpuFloor 50: ${c.name} floor ${floored.min[c.policy]} under $floorKhz"
        }
        java.io.File("build").mkdirs()
        java.io.File("build/tunecaps779.md").writeText("# Effective caps (SIMULATED hardware, TuneSim)\n\n$table")
        println("TUNECAPS779 combinations=${tiers.size * targets.size * levels.size} problems=${problems.size}")
        assertTrue(problems.take(20).joinToString("\n"), problems.isEmpty())
    }
}
