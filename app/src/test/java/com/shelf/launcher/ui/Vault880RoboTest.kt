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

/** 880 (D834, Flip 2): L1 / R1 in the Save Vault leave the console's name in view above its saves, every time round. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Vault880RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun theConsolesNameStaysInView() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        val games = (1..18).map { i -> Game("Sample Game $i", listOf("PS1", "SNES", "GBA", "PSP", "N64")[i % 5], i, SourceType.ROM, romPath = "/r/$i.bin") }
        TestHooks.vaultFixture = true; TestHooks.vaultDry = true
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { SaveExplorerDialog(games, { null }, {}, {}) } }
            frames(60); repeat(20) { Thread.sleep(50); frames(6) }
            val win = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
            fun press(code: Int) { win.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); win.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }
            val out = StringBuilder(); var bad = 0
            for (code in listOf(KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_R1)) repeat(9) { n ->
                press(code); frames(90)
                val saves = compose.onAllNodes(FOCUSED, useUnmergedTree = true).fetchSemanticsNodes()
                val heads = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
                val lit = saves.firstOrNull()?.boundsInRoot
                // (The console's own heading: the nearest line above the lit save that counts its saves.)
                val head = heads.filter { h -> lit != null && COUNT.matches(h.config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString("")) && h.boundsInRoot.height > 4f && h.boundsInRoot.bottom <= lit.top + 12f }
                    .maxByOrNull { it.boundsInRoot.bottom }?.boundsInRoot
                val ok = lit != null && head != null && lit.top - head.bottom < 60f
                if (!ok) bad++
                out.append("${if (code == KeyEvent.KEYCODE_BUTTON_L1) "L1" else "R1"} $n lit=$lit head=$head\n")
            }
            println("VAULT880\n$out")
            assertTrue("$bad without their console's name:\n$out", bad == 0)
        } finally { TestHooks.vaultFixture = false; TestHooks.vaultDry = false; com.shelf.launcher.data.VaultArtIndex.fixture = emptyList() }
    }

    private companion object {
        val FOCUSED = androidx.compose.ui.test.isFocused()
        val COUNT = Regex("\\d+")
    }
}
