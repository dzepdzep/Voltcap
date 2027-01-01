package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** 823 (D556): the Timeline's period heading ("Never played") is drawn whole - its row was a little lower than the line, so p and y lost their tails. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class TimelineHeading823RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }

    @Test fun theHeadingKeepsItsTails() {
        val games = listOf("Chrono Trigger", "EarthBound").mapIndexed { i, n -> Game(n, "SNES", 1, SourceType.ROM, romPath = "/r/$i.sfc") }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        // (width, height, text scale: the compact and the roomy page)
        var case by mutableStateOf(Triple(640.dp, 427.dp, 1f))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density, case.third)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    Box(Modifier.size(case.first, case.second)) {
                        StyleHome(HomeLayout.TIMELINE, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = HomeLayout.TIMELINE, loopRow = false)),
                            emptyMap(), emptyList(), actions, modifier = Modifier.fillMaxSize(), statusInset = 46.dp)
                    }
                }
            }
        }
        for (c in listOf(Triple(640.dp, 427.dp, 1f), Triple(640.dp, 427.dp, 1.3f), Triple(900.dp, 590.dp, 1f), Triple(900.dp, 590.dp, 1.3f))) {
            case = c
            repeat(20) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
            val seen = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
            fun walk(n: SemanticsNode) {
                val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                out.firstOrNull()?.takeIf { r -> r.layoutInput.text.text == "Never played" && r.layoutInput.style.fontWeight == androidx.compose.ui.text.font.FontWeight.Black }?.let { seen += it }
                n.children.forEach { walk(it) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
            org.junit.Assert.assertTrue("$c: no heading found", seen.isNotEmpty())
            // 921: the one row there is fills the screen, its name still on it, and "Never played" is not under every game again.
            val art = compose.onAllNodes(androidx.compose.ui.test.hasText("Chrono Trigger"), useUnmergedTree = true).fetchSemanticsNodes().maxByOrNull { it.boundsInRoot.bottom }!!.boundsInRoot
            org.junit.Assert.assertTrue("$c: the name ends at ${art.bottom}: the lower half is empty", art.bottom > c.second.value * 0.68f)
            org.junit.Assert.assertTrue("$c: the name ends at ${art.bottom}: off the screen", art.bottom + 14f * c.third <= c.second.value)
            val never = compose.onAllNodes(androidx.compose.ui.test.hasText("Never played", substring = true), useUnmergedTree = true).fetchSemanticsNodes().size
            org.junit.Assert.assertTrue("$c: 'Never played' stands there $never times", never <= 2)
            seen.forEach { org.junit.Assert.assertFalse("$c: 'Never played' is ${it.multiParagraph.height} high in ${it.size.height}", it.didOverflowHeight) }
        }
    }
}
