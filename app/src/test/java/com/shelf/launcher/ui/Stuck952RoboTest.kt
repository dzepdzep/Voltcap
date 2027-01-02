package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** 952 (D1053): a screen follows its state while a background thread keeps telling Compose about changes ([oneThreadComposeRule]; VOLTCAP_STUCK = how many times). */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Stuck952RoboTest(private val n: Int) {
    companion object { @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}") fun p() = (0 until (System.getenv("VOLTCAP_STUCK")?.toIntOrNull() ?: 20)).map { arrayOf<Any>(it) } }
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var focus by mutableIntStateOf(0)
    @Volatile private var seen = -1
    private fun frames(k: Int) = repeat(k) { Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    @Test fun follows() {
        val noise = mutableIntStateOf(0); var go = true; val errs = java.util.Collections.synchronizedList(mutableListOf<String>())
        val t = if (n % 2 == 1) Thread { try { while (go) { noise.intValue++; Snapshot.sendApplyNotifications() } } catch (e: Throwable) { errs += e.stackTraceToString() } } else null
        compose.mainClock.autoAdvance = false
        compose.setContent { val at = focus; val x = noise.intValue; androidx.compose.runtime.SideEffect { seen = at + x * 0 }; Box(androidx.compose.ui.Modifier) }
        frames(3); t?.start()
        var stuck = 0
        repeat(60) { compose.runOnUiThread { focus++ }; var k = 0; while (seen != focus && k++ < 60) frames(1); if (seen != focus) stuck++ }
        go = false; t?.join()
        val before = seen; frames(60)
        println("STUCK952 $n noise=${n % 2 == 1} stuck=$stuck last=$before after=$seen of $focus")
        org.junit.Assert.assertTrue("the background thread ended: ${errs.firstOrNull()?.take(900)}", errs.isEmpty())
        org.junit.Assert.assertEquals("the screen stood still", 0, stuck)
    }
}
