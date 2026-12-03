package com.shelf.launcher.device

import android.util.Log

/**
 * HW-40 / HW-39 DEDICATED TEST BUILD ONLY (branch claude/autotdp-hwtest - NEVER merged, never released; owner 3 Dec 2026).
 * The isolated QA app normally never reaches the root service (RootShell, update 500). On this branch, and only on a Retroid
 * Pocket Classic, it may - and then ONLY for what tools/qa/device/hw40/PRestore.java restores independently of the app:
 * the two clusters' scaling_max_freq / scaling_min_freq and the Adreno's max_pwrlevel / min_pwrlevel, never above the
 * handheld's own top speed (no overclock). Reads are allowed; every other root write (governor, msm_performance, boosts, fan,
 * settings, charging, lights...) is dropped and logged "TdpHwTest refused".
 */
object TdpHwTest {
    const val ENABLED = true
    private const val TAG = "TdpHwTest"
    val active: Boolean get() = ENABLED && android.os.Build.MODEL == "Retroid_Pocket_Classic"

    private const val CPU = "/sys/devices/system/cpu/cpufreq/policy"
    /** The RP Classic's own top speeds (docs/qa-evidence/hw-20261203-freqtables/MC94516AQF091001112.txt). */
    private val CEILING = mapOf("0" to 1958400, "6" to 2400000)
    private val CPU_W = Regex("echo ([0-9]{1,8}) > ${CPU}([06])/scaling_(max|min)_freq")
    private val GPU_W = Regex("echo ([0-6]) > /sys/class/kgsl/kgsl-3d0/(max|min)_pwrlevel")
    private const val P = "[A-Za-z0-9_/.,:@*-]+"
    private val READS = listOf(
        Regex("cat /(sys|proc)/$P"),
        Regex("echo ${CPU}\\*"),
        Regex("(cd /sys/$P && )?for f in [A-Za-z0-9_/.,:@ -]+; do echo \"\\\$\\(cat \\\$f\\)\"; done"),
        Regex("for z in /sys/class/thermal/thermal_zone\\*; do echo \"\\\$\\{z##\\*zone\\} \\\$\\(cat \\\$z/type\\)\"; done"),
        Regex("for n in [0-9 ]+; do cat /sys/class/thermal/thermal_zone\\\$n/(temp|trip_point_\\*_temp); done"),
        Regex("settings get system fan_mode"),
        Regex("pidof [A-Za-z0-9._]+"),
    )
    private val JOINED = Regex("\\{ (.*) ; \\} 2>/dev/null \\| tr '\\\\n' '.'")

    fun allowedPart(c: String): Boolean {
        CPU_W.matchEntire(c)?.let { m -> return m.groupValues[1].toInt() <= (CEILING[m.groupValues[2]] ?: 0) }
        if (GPU_W.matches(c)) return true
        val inner = JOINED.matchEntire(c)?.groupValues?.get(1) ?: c
        return READS.any { it.matches(inner) }
    }

    /** The command with only its permitted parts (" ; "-joined batches), or null when nothing in it is permitted. */
    fun filter(cmd: String): String? {
        val parts = if (JOINED.matches(cmd)) listOf(cmd) else cmd.split(" ; ")
        val (ok, refused) = parts.partition { allowedPart(it) }
        refused.forEach { Log.e(TAG, "TdpHwTest refused: $it") }
        val out = ok.takeIf { it.isNotEmpty() }?.joinToString(" ; ") ?: return null
        if (ok.any { it.startsWith("echo ") && " > " in it }) Log.e(TAG, "TdpHwTest write: $out")
        return out
    }
}
