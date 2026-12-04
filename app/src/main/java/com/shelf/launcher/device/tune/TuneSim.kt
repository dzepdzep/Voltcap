package com.shelf.launcher.device.tune

/**
 * 682bd, QA ONLY (owner 25 Nov 21:24 - "verify ... on isolated QA builds"; the KONKR has no vendor root service and the
 * isolated QA app never runs root commands): an in-memory stand-in for the tuner's hardware - three CPU clusters, an
 * Adreno-style GPU level table, thermal zones with a temperature the test sets, a fan - so the tuner, its notification, the
 * heat guard and the R1 tile can be walked on a handheld without touching a single real clock, fan or thermal file.
 *
 * Only [TuneHardware] asks it, and only while [on]; [on] can only be set in the isolated QA app (TestHooks
 * `voltcap_test_tunesim`, QaVariant.isolatedNow). Nothing here reaches RootShell, sysfs or Android settings: reads and
 * writes go to [files], a map. The production app never turns it on.
 */
object TuneSim {
    @Volatile var on = false
        private set

    /** The temperature every simulated CPU / GPU zone reports, °C (set by the test, e.g. a trace step by step). */
    /** (816, HW-36: null = no reading - the blind case the fan fail-safe and the Heat guard sheet answer.) */
    @Volatile var tempC: Float? = 45f

    /** Simulated firmware trip on the guard's zones, °C (the RP Classic's first passive trip). */
    const val TRIP_C = 95

    private const val CPUFREQ = "/sys/devices/system/cpu/cpufreq"
    private const val GPU = "/sys/class/kgsl/kgsl-3d0"
    internal val files = java.util.concurrent.ConcurrentHashMap<String, String>()
    @Volatile var fanMode = 4
    /** Every write the tuner made, in order (the QA log reads it; it says what WOULD have been written). */
    val writes = java.util.concurrent.CopyOnWriteArrayList<String>()

    /** Turns the stand-in on (with a fresh model) or off. Returns false (nothing done) outside the isolated QA app. */
    fun set(enable: Boolean, isolatedQa: Boolean): Boolean {
        if (enable && !isolatedQa) return false
        if (enable) model()
        on = enable
        TuneHardware.resetCaches()
        return true
    }

    private fun model() {
        files.clear(); writes.clear(); tempC = 45f; fanMode = 4
        val clusters = listOf(
            Triple("policy0", "0 1 2", listOf(300000, 691200, 1075200, 1478400, 1804800, 2016000)),
            Triple("policy3", "3 4 5 6", listOf(499200, 1113600, 1555200, 1996800, 2400000, 2803200)),
            Triple("policy7", "7", listOf(595200, 1267200, 1977600, 2496000, 2956800, 3187200))
        )
        clusters.forEach { (pol, cpus, f) ->
            val d = "$CPUFREQ/$pol"
            files["$d/cpuinfo_max_freq"] = f.last().toString(); files["$d/cpuinfo_min_freq"] = f.first().toString()
            files["$d/scaling_available_frequencies"] = f.joinToString(" ")
            files["$d/scaling_available_governors"] = "walt schedutil performance powersave conservative"
            files["$d/related_cpus"] = cpus
            files["$d/scaling_max_freq"] = f.last().toString(); files["$d/scaling_min_freq"] = f.first().toString()
            files["$d/scaling_governor"] = "walt"
        }
        files["$GPU/max_pwrlevel"] = "0"; files["$GPU/min_pwrlevel"] = "6"; files["$GPU/num_pwrlevels"] = "7"
        files["$GPU/gpu_available_frequencies"] = listOf(719, 680, 615, 550, 475, 401, 220).joinToString(" ") { (it * 1_000_000L).toString() }
    }

    /**
     * (780, AutoTDP practical audit) Dense frequency tables in place of the six-step ones: a Snapdragon 8 Gen 2-class layout
     * (A510 / A715 / X3, Adreno 740). ESTIMATED from public kernel tables of that SoC family - NOT read from the owner's
     * handhelds (HW-38 reads the real ones, read-only). Caps snap down to a real step, so the step density decides how far a
     * requested cap really lands - the six-step tables overstate that loss.
     */
    fun denseTables() {
        val clusters = listOf(
            "policy0" to listOf(300000, 403200, 499200, 595200, 691200, 806400, 902400, 998400, 1094400, 1209600, 1305600, 1401600,
                1497600, 1612800, 1708800, 1804800, 1900800, 2016000),
            "policy3" to listOf(499200, 595200, 691200, 806400, 902400, 1017600, 1113600, 1209600, 1324800, 1440000, 1555200, 1670400,
                1785600, 1900800, 1996800, 2112000, 2227200, 2342400, 2419200, 2496000, 2592000, 2688000, 2764800, 2803200),
            "policy7" to listOf(595200, 705600, 806400, 902400, 1017600, 1113600, 1209600, 1324800, 1440000, 1555200, 1670400, 1785600,
                1900800, 1996800, 2112000, 2227200, 2342400, 2419200, 2496000, 2592000, 2688000, 2764800, 2841600, 2956800, 3187200)
        )
        clusters.forEach { (pol, f) ->
            val d = "$CPUFREQ/$pol"
            files["$d/cpuinfo_max_freq"] = f.last().toString(); files["$d/cpuinfo_min_freq"] = f.first().toString()
            files["$d/scaling_available_frequencies"] = f.joinToString(" ")
            files["$d/scaling_max_freq"] = f.last().toString(); files["$d/scaling_min_freq"] = f.first().toString()
        }
        val gpu = listOf(719, 680, 615, 550, 475, 401, 348, 295, 220)
        files["$GPU/min_pwrlevel"] = "${gpu.lastIndex}"; files["$GPU/num_pwrlevels"] = "${gpu.size}"
        files["$GPU/gpu_available_frequencies"] = gpu.joinToString(" ") { (it * 1_000_000L).toString() }
        TuneHardware.resetCaches()
    }

    /**
     * (816, HW-38) The owner's handhelds' REAL tables, read-only over USB on 3 Dec 2026 (docs/qa-evidence/hw-20261203-freqtables):
     * "RPC" = Retroid Pocket Classic (SG4250P: cpu0-5 / cpu6-7, Adreno kgsl 7 levels); "KONKR" = GT78 (MT6785: cpu0-5 / cpu6-7,
     * a Mali GPU - no kgsl node, so the tuner has no GPU to drive; the Mali marker lets the UI say so). Replaces the model's tables.
     */
    fun realTables(handheld: String): Boolean {
        val t = REAL[handheld] ?: return false
        files.keys.filter { it.startsWith(CPUFREQ) || it.startsWith(GPU) || it.startsWith(MALI) }.forEach { files.remove(it) }
        t.cpu.forEach { (pol, cpus, f) ->
            val d = "$CPUFREQ/$pol"
            files["$d/cpuinfo_max_freq"] = f.last().toString(); files["$d/cpuinfo_min_freq"] = f.first().toString()
            files["$d/scaling_available_frequencies"] = f.joinToString(" ")
            files["$d/scaling_available_governors"] = "walt schedutil performance powersave"
            files["$d/related_cpus"] = cpus
            files["$d/scaling_max_freq"] = f.last().toString(); files["$d/scaling_min_freq"] = f.first().toString()
            files["$d/scaling_governor"] = "walt"
        }
        if (t.gpuMhz.isNotEmpty()) {
            files["$GPU/max_pwrlevel"] = "0"; files["$GPU/min_pwrlevel"] = "${t.gpuMhz.lastIndex}"; files["$GPU/num_pwrlevels"] = "${t.gpuMhz.size}"
            files["$GPU/gpu_available_frequencies"] = t.gpuMhz.joinToString(" ") { (it * 1_000_000L).toString() }
        }
        if (t.mali) files[MALI] = "mali"
        TuneHardware.resetCaches()
        return true
    }
    internal class Table(val cpu: List<Triple<String, String, List<Int>>>, val gpuMhz: List<Int>, val mali: Boolean)
    internal const val MALI = "/sys/class/misc/mali0"
    internal val REAL = mapOf(
        "RPC" to Table(listOf(
            Triple("policy0", "0 1 2 3 4 5", listOf(499200, 672000, 806400, 921600, 1094400, 1286400, 1478400, 1632000, 1804800, 1958400)),
            Triple("policy6", "6 7", listOf(691200, 960000, 1190400, 1344000, 1497600, 1651200, 1900800, 2054400, 2131200, 2208000, 2304000, 2400000))),
            listOf(1010, 955, 850, 765, 605, 500, 340), mali = false),
        "KONKR" to Table(listOf(
            Triple("policy0", "0 1 2 3 4 5", listOf(500000, 774000, 875000, 975000, 1075000, 1175000, 1275000, 1375000, 1500000, 1618000,
                1666000, 1733000, 1800000, 1866000, 1933000, 2000000)),
            Triple("policy6", "6 7", listOf(774000, 835000, 919000, 1002000, 1085000, 1169000, 1308000, 1419000, 1530000, 1670000, 1733000,
                1796000, 1860000, 1923000, 1986000, 2050000))),
            emptyList(), mali = true)
    )

    /** (779) Gives the stand-in a PWM fan (duty / period), as AYN handhelds have - off by default, so older tests see no fan. */
    fun addFan() { files["/sys/class/gpio5_pwm2/duty"] = "50"; files["/sys/class/gpio5_pwm2/period"] = "100"; TuneHardware.resetCaches() }

    fun read(path: String): String? = files[path]

    fun write(path: String, value: String) { files[path] = value; writes += "$path=$value" }

    /** (817d, tests only: a file the simulated kernel refuses - a write to it fails like a refused root command.) */
    @Volatile internal var refuse: ((String) -> Boolean)? = null

    fun policies(): String = files.keys.filter { it.endsWith("/cpuinfo_max_freq") }.map { it.substringBeforeLast('/') }.sorted().joinToString(" ")
}
