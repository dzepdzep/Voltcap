package com.shelf.launcher.device

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File

/** 905: the power control is gone; the handheld gets its own values back once, and nothing else is written. INJECTED - no hardware. */
@RunWith(RobolectricTestRunner::class)
class PowerRestore905RoboTest {
    private val app get() = RuntimeEnvironment.getApplication()
    private fun prefs(n: String) = app.getSharedPreferences(n, Context.MODE_PRIVATE)
    private val cpu = "/sys/devices/system/cpu/cpufreq/policy0"
    private val msm = "/sys/module/msm_performance/parameters/cpu_max_freq"
    private val gpu = "/sys/class/kgsl/kgsl-3d0"

    private class Fake(override var ready: Boolean = true, val files: Map<String, String> = emptyMap(), var fan: Int? = null) : PowerRestore.Hardware {
        val wrote = ArrayList<Pair<String, String>>(); val ran = ArrayList<String>()
        override fun read(path: String) = files[path]
        override fun write(writes: List<Pair<String, String>>): Boolean { wrote += writes; return true }
        override fun exec(command: String): String? {
            if (command == "settings get system fan_mode") return fan?.toString()
            ran += command; return ""
        }
    }
    private val chip = mapOf("$gpu/max_pwrlevel" to "3", "$gpu/num_pwrlevels" to "8", "$cpu/related_cpus" to "0 1", "$cpu/cpuinfo_max_freq" to "1804800")
    private fun held(sameBoot: Boolean) = prefs("tuner_stock").edit()
        .putString("stock", """{"max":{"$cpu":1804800},"min":{"$cpu":300000},"gov":{"$cpu":"walt"},"gpuMax":0,"gpuMin":7,"fanMode":4}""")
        .putString("vendor", """{"$msm":"0:0 1:0"}""").putBoolean("dirty", true)
        .putLong("boot", (System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime()) / 1000L - if (sameBoot) 0 else 9_000).commit()

    @Test fun whatItHeldGoesBackOnceInTheKernelsOrder() {
        held(true); val hw = Fake(files = chip)
        assertTrue(PowerRestore.run(app, hw))
        assertEquals(listOf("$cpu/scaling_governor" to "walt", "$cpu/scaling_max_freq" to "1804800", "$cpu/scaling_min_freq" to "300000", "$cpu/scaling_max_freq" to "1804800",
            "$gpu/min_pwrlevel" to "7", "$gpu/max_pwrlevel" to "0", "$gpu/min_pwrlevel" to "7", msm to "0:1804800 1:1804800"), hw.wrote)
        val again = Fake(files = chip); assertTrue(PowerRestore.run(app, again))
        assertTrue(again.wrote.isEmpty() && again.ran.isEmpty())
    }

    @Test fun afterARestartNoClockIsWritten() {
        held(false); val hw = Fake(files = chip)
        assertTrue(PowerRestore.run(app, hw)); assertTrue(hw.wrote.isEmpty())
    }

    @Test fun aCapIsNeverWrittenWhenTheTopIsUnknown() {
        assertNull(PowerRestore.noCap(msm, "0:0 5:0", mapOf(0 to 1804800)))
        assertEquals("0:1804800 1:900000", PowerRestore.noCap(msm, "0:0 1:900000", mapOf(0 to 1804800)))
    }

    @Test fun theFan() {
        fun fan(now: Int, profile: String?): List<String> {
            prefs("power_restore").edit().clear().commit(); prefs("tuner").edit().clear().putString("global", profile).putString("per_game", "{}").commit()
            return Fake(fan = now).also { assertTrue(PowerRestore.run(app, it)) }.ran
        }
        assertEquals("its own curve has nobody driving it", listOf("settings put system fan_mode 4"), fan(6, """{"fan":"CURVE"}"""))
        assertEquals("a custom fan that is yours", emptyList<String>(), fan(6, """{"fan":"KEEP"}"""))
        assertEquals("your own mode", emptyList<String>(), fan(5, """{"fan":"CURVE"}"""))
    }

    @Test fun radiosSleepModeSwitchedOffComeBack() {
        prefs("sleep_radios_state").edit().putStringSet("off", setOf("wifi")).commit()
        val hw = Fake(); assertTrue(PowerRestore.run(app, hw))
        assertTrue("svc wifi enable" in hw.ran); assertFalse(hw.ran.any { "bluetooth" in it })
    }

    @Test fun itWaitsForTheHandheldsService() {
        held(true); val hw = Fake(ready = false, files = chip)
        assertFalse(PowerRestore.run(app, hw)); assertTrue(hw.wrote.isEmpty())
        hw.ready = true; assertTrue(PowerRestore.run(app, hw)); assertTrue(hw.wrote.isNotEmpty())
    }

    /** Buttons, screen rate and the 80 % limit stood in the old profiles: taken over once, a later change is not overwritten. */
    @Test fun aGamesOwnSwitchesAreTakenOver() {
        prefs("tuner").edit().putString("per_game", """{"g1":{"tier":"QUIET","buttonLayout":"NINTENDO","refreshHz":60},"g2":{"tier":"QUIET"},"plat:PS2":{"chargeLimit":true}}""").commit()
        val s = GameSwitchStore(app)
        assertEquals(GameSwitch("NINTENDO", 60, null), s.get("g1"))
        assertEquals("g2 kept itself out of its console's entry", GameSwitch(), s.pick("g2", null, "PS2"))
        assertEquals(true, s.pick("g3", null, "PS2")!!.chargeLimit)
        s.put("g1", null); assertNull(GameSwitchStore(app).get("g1"))
    }

    @Test fun nothingOfItIsLeft() {
        val main = File("src/main").walkTopDown().filter { it.extension == "kt" || it.name == "AndroidManifest.xml" }.toList()
        assertTrue(main.size > 200)
        for (f in main) for (w in listOf("AutoTdp", "UnderclockTile", "TunerTileService", ".TuneService", "HeatGuard", "SleepModeCard")) assertFalse("${f.name}: $w", w in f.readText())
        assertFalse(com.shelf.launcher.ui.SettingsIndex.all.any { it.section == "Performance" || Regex("TDP|underclock|power profile|sleep mode", RegexOption.IGNORE_CASE).containsMatchIn(it.label) })
        assertFalse(QsTiles.all.any { "power" in it.id || "underclock" in it.id })
    }
}
