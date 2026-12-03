package com.shelf.launcher.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * HW-40 test build: only the limit files PRestore restores; CPU values only the RP Classic's recorded steps (no overclock);
 * valid min / max combinations only; reads pass; everything else - governor, boosts, fan, thermal, settings - is dropped.
 */
@RunWith(RobolectricTestRunner::class)
class TdpHwTestFilterTest {
    private val c = "/sys/devices/system/cpu/cpufreq"
    private val g = "/sys/class/kgsl/kgsl-3d0"

    @Before fun fresh() = TdpHwTest.resetState()

    @Test fun cpuWritesOnlyTheRecordedSteps() {
        TdpHwTest.STEPS.getValue("0").forEach { assertTrue("$it", TdpHwTest.allowedPart("echo $it > $c/policy0/scaling_max_freq")) }
        TdpHwTest.STEPS.getValue("6").forEach { assertTrue("$it", TdpHwTest.allowedPart("echo $it > $c/policy6/scaling_max_freq")) }
        listOf(902400, 900000, 1958399, 2000000, 0, 1).forEach { assertFalse("not a step: $it", TdpHwTest.allowedPart("echo $it > $c/policy0/scaling_max_freq")) }
        assertFalse("no overclock", TdpHwTest.allowedPart("echo 2500000 > $c/policy6/scaling_max_freq"))
        assertFalse("policy0's top is not a policy6 step", TdpHwTest.allowedPart("echo 1958400 > $c/policy6/scaling_max_freq"))
        assertFalse("no other cluster", TdpHwTest.allowedPart("echo 806400 > $c/policy3/scaling_max_freq"))
        assertFalse("levels 0..6 only", TdpHwTest.allowedPart("echo 7 > $g/max_pwrlevel"))
    }

    @Test fun minMaxCombinationsStayValid() {
        // Eco-like caps from the originals: max down to a step above the min - fine
        assertEquals("echo 806400 > $c/policy0/scaling_max_freq", TdpHwTest.filter("echo 806400 > $c/policy0/scaling_max_freq"))
        assertNull("a min above the (new) max is refused", TdpHwTest.filter("echo 921600 > $c/policy0/scaling_min_freq"))
        assertEquals("echo 672000 > $c/policy0/scaling_min_freq", TdpHwTest.filter("echo 672000 > $c/policy0/scaling_min_freq"))
        assertNull("a max below the (new) min is refused", TdpHwTest.filter("echo 499200 > $c/policy0/scaling_max_freq"))
        // GPU: the max level (speed cap) may not be slower than the min level; widen the min first, then the max
        assertEquals("a min level faster than the new max level is dropped from the batch", "echo 6 > $g/min_pwrlevel ; echo 4 > $g/max_pwrlevel",
            TdpHwTest.filter("echo 6 > $g/min_pwrlevel ; echo 4 > $g/max_pwrlevel ; echo 2 > $g/min_pwrlevel"))
        TdpHwTest.resetState()
        assertEquals("echo 4 > $g/max_pwrlevel", TdpHwTest.filter("echo 4 > $g/max_pwrlevel ; echo 2 > $g/min_pwrlevel"))
        // restoring the originals in PRestore's order (max before min) always passes
        TdpHwTest.resetState(); TdpHwTest.filter("echo 806400 > $c/policy0/scaling_max_freq ; echo 4 > $g/max_pwrlevel")
        val restore = "echo 1958400 > $c/policy0/scaling_max_freq ; echo 2400000 > $c/policy6/scaling_max_freq ; echo 0 > $g/max_pwrlevel ; " +
            "echo 499200 > $c/policy0/scaling_min_freq ; echo 691200 > $c/policy6/scaling_min_freq ; echo 6 > $g/min_pwrlevel"
        assertEquals(restore, TdpHwTest.filter(restore))
    }

    @Test fun everythingElseIsDropped() {
        listOf("echo powersave > $c/policy0/scaling_governor", "echo '0:806400' > /sys/kernel/msm_performance/parameters/cpu_min_freq",
            "echo 0 > /proc/sys/walt/sched_boost", "settings put system fan_mode 6", "echo 100 > /sys/class/gpio5_pwm2/duty",
            "echo 95000 > /sys/class/thermal/thermal_zone1/trip_point_0_temp", "echo disabled > /sys/class/thermal/thermal_zone1/mode",
            "rm -rf /data", "cat /sys/x ; reboot", "echo 1 > /sys/class/power_supply/battery/input_suspend")
            .forEach { assertFalse(it, TdpHwTest.allowedPart(it)) }
        assertNull(TdpHwTest.filter("settings put system fan_mode 6"))
        assertEquals("echo 806400 > $c/policy0/scaling_max_freq",
            TdpHwTest.filter("echo powersave > $c/policy0/scaling_governor ; echo 806400 > $c/policy0/scaling_max_freq ; echo 0 > /proc/sys/walt/sched_boost"))
    }

    @Test fun theTunersReadsPass() {
        assertTrue(TdpHwTest.allowedPart("cat $c/policy0/scaling_available_frequencies"))
        assertTrue(TdpHwTest.allowedPart("echo $c/policy*"))
        assertTrue(TdpHwTest.allowedPart("{ cd $c && for f in policy0/scaling_max_freq policy6/scaling_max_freq; do echo \"\$(cat \$f)\"; done ; } 2>/dev/null | tr '\\n' '|'"))
        assertTrue(TdpHwTest.allowedPart("{ for z in /sys/class/thermal/thermal_zone*; do echo \"\${z##*zone} \$(cat \$z/type)\"; done ; } 2>/dev/null | tr '\\n' ';'"))
        assertTrue(TdpHwTest.allowedPart("{ for n in 1 2 3; do cat /sys/class/thermal/thermal_zone\$n/temp; done ; } 2>/dev/null | tr '\\n' ' '"))
        assertTrue(TdpHwTest.allowedPart("settings get system fan_mode"))
        assertFalse(TdpHwTest.allowedPart("{ settings put system fan_mode 6 ; } 2>/dev/null | tr '\\n' ' '"))
    }

    /** (D511 / D512 session) msm cpu_max_freq: recorded steps or "no cap" per CPU 0-7; never 0 - a 0 IS a cap (D511). */
    @Test fun msmMaxListsOnlyStepsOrNoCap() {
        val m = "/sys/kernel/msm_performance/parameters/cpu_max_freq"
        listOf("0:672000 1:672000 2:672000 3:672000 4:672000 5:672000 6:960000 7:960000",
            "0:1958400 1:1958400 2:1958400 3:1958400 4:1958400 5:1958400 6:2400000 7:2400000",
            "0:2147483647 1:2147483647 2:2147483647 3:2147483647 4:2147483647 5:2147483647 6:2147483647 7:2147483647")
            .forEach { assertTrue(it, TdpHwTest.allowedPart("echo '$it' > $m")) }
        listOf("0:0 1:0 2:0 3:0 4:0 5:0 6:0 7:0", "0:672000 6:0", "6:1958400", "0:2400000", "8:672000", "0:672000 0:806400", "0:900000", "")
            .forEach { assertFalse("refused: $it", TdpHwTest.allowedPart("echo '$it' > $m")) }
        assertFalse("unquoted / other forms refused", TdpHwTest.allowedPart("echo 0:672000 > $m"))
    }
}
