package com.shelf.launcher.device

import android.util.Log

/**
 * HW-40 / HW-39 DEDICATED TEST BUILD ONLY (branch claude/autotdp-hwtest - NEVER merged, never released; owner 3 Dec 2026).
 * The isolated QA app normally never reaches the root service (RootShell, update 500). On this branch, and only on a Retroid
 * Pocket Classic, it may - and then ONLY for what tools/qa/device/hw40/PRestore.java restores independently of the app:
 * the two clusters' scaling_max_freq / scaling_min_freq and the Adreno's max_pwrlevel / min_pwrlevel.
 * CPU values must be one of the handheld's recorded supported steps (never above its own top: no overclock); GPU levels 0..6.
 * Combinations are checked against the state written so far, starting from the recorded originals: a CPU min never above that
 * cluster's max, a GPU max level never slower than its min level. Since the D511 / D512 session also msm_performance's
 * cpu_max_freq (each CPU a recorded step or "no cap", never 0), which PRestore v2 resets to "no cap". Reads pass; every other
 * root write (governor, msm cpu_min_freq, boosts, fan, thermal, settings, charging, lights...) is dropped and logged "TdpHwTest refused".
 */
object TdpHwTest {
    const val ENABLED = true
    private const val TAG = "TdpHwTest"
    // (Build.MODEL has spaces - adb's "Retroid_Pocket_Classic" listing replaces them; the first build failed closed on that)
    val active: Boolean get() = ENABLED && android.os.Build.MODEL == "Retroid Pocket Classic" && android.os.Build.DEVICE == "parrot"

    private const val CPU = "/sys/devices/system/cpu/cpufreq/policy"
    /** The RP Classic's supported steps (docs/qa-evidence/hw-20261203-freqtables/MC94516AQF091001112.txt, hw40/ranges.txt). */
    val STEPS = mapOf(
        "0" to listOf(499200, 672000, 806400, 921600, 1094400, 1286400, 1478400, 1632000, 1804800, 1958400),
        "6" to listOf(691200, 960000, 1190400, 1344000, 1497600, 1651200, 1900800, 2054400, 2131200, 2208000, 2304000, 2400000))
    private const val GPU_LEVELS = 7

    /** The limits as written so far; starts at the recorded originals (hw40/orig.txt). */
    private val cpuMax = HashMap<String, Int>()
    private val cpuMin = HashMap<String, Int>()
    private var gpuMax = 0
    private var gpuMin = GPU_LEVELS - 1
    init { resetState() }

    @Synchronized fun resetState() {
        STEPS.forEach { (p, s) -> cpuMax[p] = s.last(); cpuMin[p] = s.first() }
        gpuMax = 0; gpuMin = GPU_LEVELS - 1
    }

    /** (D511 / D512 session) msm_performance's per-CPU caps - restored independently by PRestore v2 ("no cap" for CPUs 0-7). */
    private const val NO_CAP = 2147483647
    private val MSM_W = Regex("echo '([0-9: ]+)' > /sys/kernel/msm_performance/parameters/cpu_max_freq")
    private fun clusterOf(cpu: Int) = if (cpu <= 5) "0" else "6"

    /** One entry per CPU 0-7 at most, each a recorded step of its cluster or "no cap" - never 0 (a 0 IS a cap at the lowest step, D511). */
    private fun msmOk(list: String): Boolean {
        val seen = HashSet<Int>()
        val entries = list.trim().split(Regex(" +")).filter { it.isNotEmpty() }
        if (entries.isEmpty()) return false
        return entries.all { e ->
            val cpu = e.substringBefore(':').toIntOrNull(); val khz = e.substringAfter(':', "").toIntOrNull()
            cpu != null && khz != null && cpu in 0..7 && seen.add(cpu) && (khz == NO_CAP || khz in STEPS.getValue(clusterOf(cpu)))
        }
    }

    private val CPU_W = Regex("echo ([0-9]{1,8}) > ${CPU}([06])/scaling_(max|min)_freq")
    private val GPU_W = Regex("echo ([0-9]) > /sys/class/kgsl/kgsl-3d0/(max|min)_pwrlevel")
    private const val P = "[A-Za-z0-9_/.,:@*-]+"
    private val READS = listOf(
        Regex("cat /(sys|proc)/$P"),
        Regex("echo ${CPU}\\*"),
        Regex("(cd /sys/$P && )?for f in [A-Za-z0-9_/.,:@ -]+; do echo \"\\\$\\(cat \\\$f\\)\"; done"),
        // (read-only: these loops print the thermal zones' types / temperatures to the output - nothing is written there)
        Regex("for z in /sys/class/thermal/thermal_zone\\*; do echo \"\\\$\\{z##\\*zone\\} \\\$\\(cat \\\$z/type\\)\"; done"),
        Regex("for n in [0-9 ]+; do cat /sys/class/thermal/thermal_zone\\\$n/(temp|trip_point_\\*_temp); done"),
        Regex("settings get system fan_mode"),
        Regex("pidof [A-Za-z0-9._]+"),
    )
    private val JOINED = Regex("\\{ (.*) ; \\} 2>/dev/null \\| tr '\\\\n' '.'")

    /** Whether [c] may run now; with [commit], a permitted write updates the tracked limits. */
    @Synchronized fun allowedPart(c: String, commit: Boolean = false): Boolean {
        CPU_W.matchEntire(c)?.let { m ->
            val v = m.groupValues[1].toInt(); val p = m.groupValues[2]; val isMax = m.groupValues[3] == "max"
            if (v !in STEPS.getValue(p)) return false
            val ok = if (isMax) v >= cpuMin.getValue(p) else v <= cpuMax.getValue(p)
            if (ok && commit) (if (isMax) cpuMax else cpuMin)[p] = v
            return ok
        }
        GPU_W.matchEntire(c)?.let { m ->
            val v = m.groupValues[1].toInt(); val isMax = m.groupValues[2] == "max"
            if (v !in 0 until GPU_LEVELS) return false
            // (level 0 = fastest: the max level may not be slower - a higher number - than the min level)
            val ok = if (isMax) v <= gpuMin else v >= gpuMax
            if (ok && commit) { if (isMax) gpuMax = v else gpuMin = v }
            return ok
        }
        MSM_W.matchEntire(c)?.let { return msmOk(it.groupValues[1]) }
        val inner = JOINED.matchEntire(c)?.groupValues?.get(1) ?: c
        return READS.any { it.matches(inner) }
    }

    /** The command with only its permitted parts (" ; "-joined batches, checked in order), or null when none is permitted. */
    @Synchronized fun filter(cmd: String): String? {
        val parts = if (JOINED.matches(cmd)) listOf(cmd) else cmd.split(" ; ")
        val ok = ArrayList<String>()
        parts.forEach { if (allowedPart(it, commit = true)) ok += it else Log.e(TAG, "TdpHwTest refused: $it") }
        val out = ok.takeIf { it.isNotEmpty() }?.joinToString(" ; ") ?: return null
        if (ok.any { it.startsWith("echo ") && " > " in it }) Log.e(TAG, "TdpHwTest write: $out")
        return out
    }
}
