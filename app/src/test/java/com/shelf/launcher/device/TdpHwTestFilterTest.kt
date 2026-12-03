package com.shelf.launcher.device

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** HW-40 test build: only the limit files PRestore restores, never above the RP Classic's top speed; reads pass; the rest is dropped. */
@RunWith(RobolectricTestRunner::class)
class TdpHwTestFilterTest {
    private val c = "/sys/devices/system/cpu/cpufreq"

    @Test fun limitWritesPassWithinTheCeiling() {
        assertTrue(TdpHwTest.allowedPart("echo 902400 > $c/policy0/scaling_max_freq"))
        assertTrue(TdpHwTest.allowedPart("echo 2400000 > $c/policy6/scaling_max_freq"))
        assertTrue(TdpHwTest.allowedPart("echo 4 > /sys/class/kgsl/kgsl-3d0/max_pwrlevel"))
        assertFalse("no overclock", TdpHwTest.allowedPart("echo 2500000 > $c/policy6/scaling_max_freq"))
        assertFalse("no other cluster", TdpHwTest.allowedPart("echo 900000 > $c/policy3/scaling_max_freq"))
    }

    @Test fun everythingElseIsDropped() {
        listOf("echo powersave > $c/policy0/scaling_governor", "echo '0:902400' > /sys/kernel/msm_performance/parameters/cpu_max_freq",
            "echo 0 > /proc/sys/walt/sched_boost", "settings put system fan_mode 6", "echo 100 > /sys/class/gpio5_pwm2/duty",
            "rm -rf /data", "cat /sys/x ; reboot", "echo 1 > /sys/class/power_supply/battery/input_suspend")
            .forEach { assertFalse(it, TdpHwTest.allowedPart(it)) }
        assertNull(TdpHwTest.filter("settings put system fan_mode 6"))
    }

    @Test fun mixedBatchesKeepOnlyThePermittedParts() {
        val out = TdpHwTest.filter("echo powersave > $c/policy0/scaling_governor ; echo 902400 > $c/policy0/scaling_max_freq ; echo 0 > /proc/sys/walt/sched_boost")
        assertEquals("echo 902400 > $c/policy0/scaling_max_freq", out)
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
}
