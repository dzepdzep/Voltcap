package com.shelf.launcher.device.tune

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * 816 (owner 3 Dec 2026: "the KONKR information-only patch"): the tuner page names an unsupported Mali GPU. Information only -
 * no setting, choice or write changes; the rest of AutoTDP stays on claude/autotdp-071.
 */
@RunWith(RobolectricTestRunner::class)
class KonkrGpuNote816Test {
    private val ui = (File("src/main/java/com/shelf/launcher/ui/TunerContent.kt").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/ui/TunerContent.kt")).readText().replace("\r\n", "\n")
    private val hw = (File("src/main/java/com/shelf/launcher/device/tune/TuneHardware.kt").takeIf { it.exists() }
        ?: File("app/src/main/java/com/shelf/launcher/device/tune/TuneHardware.kt")).readText().replace("\r\n", "\n")

    @After fun off() { TuneSim.set(false, isolatedQa = true) }

    @Test fun noMaliNoNote() {
        assertNull("a host without a Mali path names nothing", TuneHardware.unsupportedGpu())
        TuneSim.set(true, isolatedQa = true)
        assertNull("never in the simulator", TuneHardware.unsupportedGpu())
    }

    @Test fun itOnlyChecksThatPathsExist() {
        val body = hw.substringAfter("fun unsupportedGpu(): String? {").substringBefore("\n    }\n")
        assertTrue(body.contains("File(\"/sys/class/misc/mali0\").exists()") && body.contains("File(\"/proc/gpufreq\").exists()"))
        listOf("RootShell", "write", "exec", "echo").forEach { assertTrue("no $it in the check", !body.contains(it)) }
    }

    @Test fun theNoteIsShownAndNothingElseChanges() {
        assertTrue(ui.contains("MutedNote(\"GPU tuning off: this handheld's \$it graphics chip isn't supported.\")"))
        assertEquals("the 'no root service' card, the power target's CPU / GPU choice (AutoTDP, 0.7.1), the tuner editor and the underclock card", 5, Regex("UnsupportedGpuNote\\(").findAll(ui).count())
        assertTrue("the CPU / GPU choice stays", ui.contains("Chip(\"CPU and GPU\", accent = !p.cpuOnly)") && ui.contains("Chip(\"CPU only\", accent = p.cpuOnly)"))
    }
}
