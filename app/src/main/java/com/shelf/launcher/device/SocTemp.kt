package com.shelf.launcher.device

/** The chip's temperature, read only (the charging log, the stick lights as a temperature light). */
object SocTemp {
    /** The CPU / GPU thermal zones' numbers (thermal_zoneN). */
    @Volatile private var zones: List<String>? = null

    /**
     * The hottest CPU / GPU zone, °C; null without the handheld's own root service. Blocking.
     * (Update 201: AYN's service answers with the first line only: the zone list and the readings each come back on one line.)
     */
    fun read(): Float? {
        if (!RootShell.available) return null
        val z = zones ?: run {
            val out = RootShell.execJoined("for z in /sys/class/thermal/thermal_zone*; do echo \"\${z##*zone} \$(cat \$z/type)\"; done", ';')
                ?: return null
            out.split(';').mapNotNull { entry ->
                val parts = entry.trim().split(' ')
                if (parts.size < 2 || parts[0].toIntOrNull() == null) return@mapNotNull null
                val type = parts[1].lowercase()
                // "socd" is the SoC droop detector (a level, not a temperature).
                if ((type.contains("cpu") || type.contains("gpu") || type.contains("soc")) && type != "socd") parts[0] else null
            }.take(24).also { zones = it }
        }
        if (z.isEmpty()) return null
        val out = RootShell.execJoined("for n in ${z.joinToString(" ")}; do cat /sys/class/thermal/thermal_zone\$n/temp; done") ?: return null
        return out.split(Regex("\\s+")).mapNotNull { it.trim().toFloatOrNull() }
            .map { if (it > 1000f) it / 1000f else it }.filter { it in 5f..130f }.maxOrNull()
    }
}
