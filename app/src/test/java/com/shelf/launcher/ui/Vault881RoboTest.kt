package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 881 (D848, Flip 2): Down right behind L1 / R1 in the Save Vault leads where it does when there is time between the two. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Vault881RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    /** The save the light is on, by its name in the panel on the right (the text furthest to the right). */
    private fun lit(): String {
        val key = androidx.compose.ui.semantics.SemanticsProperties.Text
        if (compose.onAllNodes(androidx.compose.ui.test.isFocused(), useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) return "none"
        return compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(key), useUnmergedTree = true).fetchSemanticsNodes()
            .filter { NAME.matches(it.config[key].joinToString("")) }.maxByOrNull { it.boundsInRoot.center.x }?.config?.get(key)?.joinToString("") ?: "?"
    }

    @Test fun downRightBehindTheShoulderKey() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        val games = (1..10).map { i -> Game("Sample Game $i", listOf("PS1", "SNES", "GBA", "PSP", "N64")[i % 5], i, SourceType.ROM, romPath = "/r/$i.bin") }
        TestHooks.vaultFixture = true; TestHooks.vaultDry = true
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { SaveExplorerDialog(games, { null }, {}, {}) } }
            frames(60); repeat(20) { Thread.sleep(50); frames(6) }
            val win = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
            fun press(code: Int) { win.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); win.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }
            fun step(code: Int, gap: Int): Pair<String, String> { val from = lit(); press(code); frames(gap); press(KeyEvent.KEYCODE_DPAD_DOWN); frames(90); return from to lit() }
            val out = StringBuilder(); var bad = 0; var seen = 0
            for (code in listOf(KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_BUTTON_L1)) {
                // With all the time in the world: where the two keys lead from each save.
                val slow = HashMap<String, String>()
                repeat(14) { val (a, b) = step(code, 90); slow[a] = b }
                for (gap in listOf(0, 1, 3)) repeat(8) {
                    val (a, b) = step(code, gap); val want = slow[a]
                    if (want != null) { seen++; if (b != want) bad++ }
                    out.append("${if (code == KeyEvent.KEYCODE_BUTTON_L1) "L1" else "R1"} gap $gap: $a -> $b (slowly: $want)\n")
                }
            }
            println("VAULT881 $bad of $seen\n$out")
            assertTrue("only $seen compared\n$out", seen >= 12)
            assertTrue("$bad of $seen wrong:\n$out", bad == 0)
        } finally { TestHooks.vaultFixture = false; TestHooks.vaultDry = false; com.shelf.launcher.data.VaultArtIndex.fixture = emptyList() }
    }

    private companion object {
        // (SaveCapsules.showFixture: six of ours, six from "another device")
        val NAME = Regex("Sample Game \\d+|WWE SmackDown! vs. RAW|Pokemon Crystal|Metroid Prime|Chrono Trigger|Wipeout 2097|Golden Sun")
    }
}
