package com.shelf.launcher.device.tune

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** 0.7.1 (owner, 3 Dec): AutoTDP ships with the fan exactly as in 0.7.0 - the 779 fan changes stay off until HW-36 passes. */
class FanUnchanged071Test {
    @Test fun fanChangesAreOff() = assertFalse(TuneFailSafe.FAN_CHANGES_ENABLED)

    @Test fun theServiceOnlyReachesTheFanChangesThroughTheSwitch() {
        val src = listOf("app/src/main/java/com/shelf/launcher/device/tune/TuneService.kt", "src/main/java/com/shelf/launcher/device/tune/TuneService.kt")
            .map(::File).first { it.isFile }.readText().replace("\r\n", "\n")
        assertTrue(src.contains("if (TuneFailSafe.FAN_CHANGES_ENABLED) runCatching { Tuner.releaseManualFan() }"))
        assertTrue(src.contains("if (TuneFailSafe.FAN_CHANGES_ENABLED && ownsFan && temp == null)"))
        assertFalse("no other caller", Regex("""(?<!ENABLED\) runCatching \{ )Tuner\.releaseManualFan\(\)""").containsMatchIn(src))
    }
}
