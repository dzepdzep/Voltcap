package com.shelf.launcher.device

import android.content.Context
import android.util.Log
import org.json.JSONObject

/**
 * 905 (owner: "fully remove" the power control): Voltcap no longer sets clocks, power limits or the fan's own speed. What an older version
 * left behind goes back once, on the first start after the update: the clocks it held (only while they can still be on the chip - a restart
 * of the handheld clears them), a fan it had taken over, and Wi-Fi / Bluetooth its Sleep mode had switched off. Then it never writes again.
 */
object PowerRestore {
    private const val TAG = "PowerRestore"
    internal const val PREFS = "power_restore"

    /** The handheld, as far as this needs it (a test puts its own here). */
    internal interface Hardware {
        val ready: Boolean
        fun read(path: String): String?
        fun write(writes: List<Pair<String, String>>): Boolean
        fun exec(command: String): String?
    }

    private object Real : Hardware {
        override val ready get() = RootShell.available
        override fun read(path: String) = RootShell.exec("cat $path")?.trim()?.takeUnless { it.isEmpty() || it.contains("No such file") || it.contains("denied") }
        override fun write(writes: List<Pair<String, String>>) = RootShell.execAll(writes.map { (p, v) -> if (v.contains(' ') || v.contains(':')) "echo '$v' > $p" else "echo $v > $p" })
        override fun exec(command: String) = RootShell.exec(command)
    }

    /** Off the main thread; tried again a little later while the handheld's own service isn't up yet. */
    fun start(context: Context) {
        val app = context.applicationContext
        if (isDone(app)) return
        Thread {
            for (wait in listOf(0L, 5_000L, 20_000L, 60_000L)) {
                if (wait > 0) Thread.sleep(wait)
                if (runCatching { run(app) }.onFailure { Log.w(TAG, "restore", it) }.getOrDefault(false)) break
            }
        }.apply { isDaemon = true; start() }
    }

    private fun prefs(c: Context, name: String) = c.getSharedPreferences(name, Context.MODE_PRIVATE)
    private fun isDone(c: Context) = prefs(c, PREFS).getBoolean("done", false)
    private fun bootStamp(): Long = (System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime()) / 1000L

    /** True: everything is back (or there was nothing). */
    @Synchronized
    internal fun run(c: Context, hw: Hardware = Real): Boolean {
        if (isDone(c)) return true
        val stock = prefs(c, "tuner_stock"); val tuner = prefs(c, "tuner"); val radios = prefs(c, "sleep_radios_state"); val oldRadios = prefs(c, "sleep_radios")
        val off = radios.getStringSet("off", emptySet()).orEmpty() + oldRadios.getStringSet("off", emptySet()).orEmpty()
        val something = stock.all.isNotEmpty() || tuner.contains("global") || tuner.contains("per_game") || off.isNotEmpty()
        if (something && !hw.ready) return false
        var ok = true
        if (something) {
            val sameBoot = kotlin.math.abs(stock.getLong("boot", 0L) - bootStamp()) <= 60L
            val was = runCatching { stock.getString("stock", null)?.let { JSONObject(it) } }.getOrNull()
            if (was != null && sameBoot && stock.getBoolean("dirty", false)) {
                val vendor = runCatching { stock.getString("vendor", null)?.let { JSONObject(it) } }.getOrNull()
                ok = hw.write(clocks(was, vendor, hw))
                if (ok) stock.edit().putBoolean("dirty", false).commit()
                Log.i(TAG, "clocks back: $ok")
            }
            fan(tuner.getString("global", null), tuner.getString("per_game", null), was?.optInt("fanMode", -1)?.takeIf { it >= 0 && sameBoot }, hw)
            if (off.isNotEmpty()) {
                radiosOn(off, hw)
                radios.edit().remove("off").commit(); oldRadios.edit().remove("off").commit()
            }
        }
        if (ok) prefs(c, PREFS).edit().putBoolean("done", true).commit()
        return ok
    }

    private fun safe(path: String) = path.matches(Regex("[A-Za-z0-9_/.@\\-]+"))
    private fun JSONObject.numbers(name: String): Map<String, Int> = optJSONObject(name)?.let { o -> o.keys().asSequence().associateWith { o.getInt(it) } }.orEmpty()

    /** The writes that put the handheld's own values ([stock], read before the first limit) back, in the order the kernel takes them. */
    internal fun clocks(stock: JSONObject, vendor: JSONObject?, hw: Hardware): List<Pair<String, String>> {
        val writes = ArrayList<Pair<String, String>>()
        val max = stock.numbers("max"); val min = stock.numbers("min")
        val governors = stock.optJSONObject("gov")
        max.forEach { (policy, top) ->
            governors?.optString(policy)?.takeIf { it.isNotBlank() }?.let { writes += "$policy/scaling_governor" to it }
            // (The top first - it goes up -, then the floor, then the top again in case the floor had held it.)
            writes += "$policy/scaling_max_freq" to top.toString()
            min[policy]?.let { writes += "$policy/scaling_min_freq" to it.toString() }
            writes += "$policy/scaling_max_freq" to top.toString()
        }
        val gpu = listOf("/sys/class/kgsl/kgsl-3d0", "/sys/devices/platform/soc@0/3d00000.gpu/kgsl/kgsl-3d0").firstOrNull { hw.read("$it/max_pwrlevel") != null }
        if (gpu != null && stock.has("gpuMax")) {
            // (The floor out of the way first, or the kernel refuses the top.)
            val slowest = hw.read("$gpu/num_pwrlevels")?.toIntOrNull()?.minus(1)
            slowest?.let { writes += "$gpu/min_pwrlevel" to it.toString() }
            writes += "$gpu/max_pwrlevel" to stock.getInt("gpuMax").toString()
            (if (stock.has("gpuMin")) stock.getInt("gpuMin") else slowest)?.let { writes += "$gpu/min_pwrlevel" to it.toString() }
            stock.optString("gpuMaxHz").takeIf { it.isNotBlank() }?.let { writes += "$gpu/devfreq/max_freq" to it }
            stock.optString("gpuMinHz").takeIf { it.isNotBlank() }?.let { writes += "$gpu/devfreq/min_freq" to it }
        }
        if (vendor != null) {
            val tops = max.keys.flatMap { p -> cpus(hw.read("$p/related_cpus")).map { it to (hw.read("$p/cpuinfo_max_freq")?.toIntOrNull() ?: max.getValue(p)) } }.toMap()
            vendor.keys().forEach { path -> noCap(path, vendor.getString(path), tops)?.let { writes += path to it } }
        }
        return writes.filter { (p, v) -> safe(p) && v.matches(Regex("[A-Za-z0-9_.:\\- ]+")) }
    }

    private fun cpus(text: String?): List<Int> = text.orEmpty().split(Regex("[\\s,]+")).filter { it.isNotBlank() }.flatMap { part ->
        val r = part.split('-').mapNotNull { it.toIntOrNull() }
        if (r.size == 2 && r[0] <= r[1]) (r[0]..r[1]).toList() else r.take(1)
    }

    /**
     * (817c) msm_performance reads "cpu:0" when nothing caps a CPU, but a 0 written there IS a cap (RP Classic: 499 / 691 MHz until a
     * restart): each becomes that CPU's top speed. Null, nothing written, when a top is unknown.
     */
    internal fun noCap(path: String, value: String, tops: Map<Int, Int>): String? {
        if (!path.endsWith("cpu_max_freq")) return value
        return value.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { e ->
            val cpu = e.substringBefore(':').toIntOrNull()
            if (cpu != null && e.substringAfter(':', "").toIntOrNull() == 0) "$cpu:${tops[cpu] ?: return null}" else e
        }.joinToString(" ")
    }

    /**
     * A fan Voltcap ran itself (its curve, "hold temperature") has nobody setting its speed any more: back to the handheld's own mode, or
     * Smart, its default. A plain mode Voltcap had set goes back when the one from before is known. Any other fan setting is yours: untouched.
     */
    private fun fan(global: String?, games: String?, before: Int?, hw: Hardware) {
        val now = hw.exec("settings get system fan_mode")?.trim()?.toIntOrNull() ?: return
        fun mode(json: String?) = Regex("\"fan\":\"([A-Z_]+)\"").findAll(json.orEmpty()).map { it.groupValues[1] }.toSet()
        val own = mode(global); val all = own + mode(games)
        val wrote = mapOf("QUIET" to 1, "SMART" to 4, "SPORT" to 5)
        val back = when {
            now == 6 && (all.contains("CURVE") || all.contains("HOLD_TEMP")) -> before?.takeIf { it in 1..5 } ?: 4
            before != null && before in 0..5 && before != now && own.any { wrote[it] == now } -> before
            else -> return
        }
        hw.exec("settings put system fan_mode $back")
        Log.i(TAG, "fan mode $now -> $back")
    }

    private fun radiosOn(off: Set<String>, hw: Hardware) {
        // (Both ways: some firmware answers the first one without doing it.)
        if ("wifi" in off) { hw.exec("svc wifi enable"); hw.exec("cmd wifi set-wifi-enabled enabled") }
        if ("bluetooth" in off) { hw.exec("svc bluetooth enable"); hw.exec("cmd bluetooth_manager enable") }
        Log.i(TAG, "radios back on: $off")
    }
}
