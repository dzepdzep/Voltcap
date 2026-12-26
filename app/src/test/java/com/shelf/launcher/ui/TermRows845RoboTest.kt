package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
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

/** 846 (D736): the Terminal window's commands keep their size and place whichever one you are on (the ► is in a taller fallback font). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-xhdpi")
class TermRows845RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun rows() = compose.onAllNodes(SemanticsMatcher("rows") { it.config.contains(SemanticsActions.OnClick) }).fetchSemanticsNodes()
        .map { (it.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { t -> t.text }.orEmpty()) to it.boundsInRoot }

    private fun check() {
        val g = Game("Probe Quest", "SNES", 1, SourceType.ROM, romPath = "/r/p.sfc")
        val before = Features.winScenes.state.value; Features.winScenes.state.value = true
        val gen = androidx.compose.runtime.mutableIntStateOf(0)
        fun input(byPad: Boolean) { KeyInput.lastWasKey = byPad; androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(!byPad) }
        fun lit() = compose.onAllNodes(androidx.compose.ui.test.isFocused()).fetchSemanticsNodes(atLeastOneRootRequired = false).flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.map { it.text }
        try {
            input(false); compose.mainClock.autoAdvance = false
            compose.setContent { androidx.compose.runtime.key(gen.intValue) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(HomeLayout.TERMINAL, g, LauncherUiState(), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, options = listOf(WinOption("Add to favorites") {})) } } }
            frames(180); val touch = rows(); assertTrue("lit by touch: ${lit()}", lit().isEmpty())
            input(true); compose.runOnUiThread { gen.intValue++ }; frames(180)
            val pad = rows(); assertTrue("nothing lit with the pad", lit().isNotEmpty())
            println("TERMROWS touch $touch"); println("TERMROWS pad ${lit()} $pad")
            assertEquals("the commands change size when one is picked", touch.map { it.second }, pad.map { it.second })
        } finally { Features.winScenes.state.value = before }
    }

    @Test fun commandsStay() = check()
    @Test fun commandsStayInPixels() { val was = Features.tmPixel.value; try { Features.tmPixel.value = !was; check() } finally { Features.tmPixel.value = was } }
}
