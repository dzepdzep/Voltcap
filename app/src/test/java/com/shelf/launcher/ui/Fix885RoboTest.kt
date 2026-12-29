package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.CategoryTileStyle
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAward
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.onDarkGround
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.ShelfTheme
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

/** 885 (D870): a light theme's deep accent and dark names on the homes' dark ground. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
internal class Fix885RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var layout by mutableStateOf(HomeLayout.GRID)
    private var theme by mutableStateOf(AppTheme.LOBBY)
    private val games = listOf("Chrono Trigger" to "SNES", "Shenmue" to "DC", "Pikmin" to "GC", "Okami" to "PS2", "Lumines" to "PSP", "Ico" to "PS2")
        .mapIndexed { i, (n, p) -> Game(n, p, 30 * i, SourceType.ROM, romPath = "/r/$i.rom") }

    @org.junit.Before fun start() { Features.warmUiStores(); TestHooks.previewOnly = true; Features.sideGold.value = false }
    @org.junit.After fun end() { Features.sideGold.value = true }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun inks(): List<Pair<String, Color>> {
        val all = mutableListOf<androidx.compose.ui.semantics.SemanticsNode>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { all += n; n.children.forEach(::walk) }
        compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return all.mapNotNull { TextContrast883.inkOf(it) }.filter { it.first.isNotBlank() }
    }

    @Test fun smallWritingReadsOnTheDarkHomes() {
        compose.mainClock.autoAdvance = false
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.setContent {
            val st = LauncherUiState(games = games, focusedIndex = 1, physicalMedia = media, lastPlayedAt = games.associate { it.stableKey to 1_780_000_000_000L }, appearance = AppearanceSettings().copy(homeLayout = layout))
            ShelfLauncherTheme(appTheme = theme) { androidx.compose.runtime.key(layout, theme) { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) {
                if (layout == HomeLayout.GRID) HomeGameGrid(games = games, focus = 1, art = emptyMap(), overrides = emptyMap(), physicalMedia = media, screenshots = emptyMap(), cardArtType = st.appearance.cardArtFor(),
                    onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {}, modifier = Modifier.fillMaxSize())
                else StyleHome(layout, st, emptyMap(), emptyList(), actions)
            } } }
        }
        val ground = Color(0xFF181828); val bad = mutableListOf<String>()
        val deep = AppTheme.LOBBY.colors.accent.copy(alpha = 1f)
        for (l in listOf(HomeLayout.GRID, HomeLayout.LIBRARY, HomeLayout.TIMELINE, HomeLayout.CONSOLES, HomeLayout.COVERDETAILS, HomeLayout.SIDE, HomeLayout.SHELF, HomeLayout.BAR)) {
            compose.runOnUiThread { theme = AppTheme.LOBBY; layout = l }; frames(60)
            val light = inks(); assertTrue("$l: no writing", light.isNotEmpty())
            light.filter { it.second.copy(alpha = 1f) == deep }.forEach { bad += "$l '${it.first}' in the deep accent" }
            if (l == HomeLayout.GRID) light.filter { (n, _) -> games.any { it.name == n } }.also { assertTrue("Grid's names", it.isNotEmpty()) }
                .forEach { (n, c) -> val q = TextContrast883.ratio(c.compositeOver(ground), ground); if (q < 4.5) bad += "GRID '$n' $q" }
            // A dark theme: its own accent, as before.
            compose.runOnUiThread { theme = AppTheme.EMBER }; frames(60)
            val dark = AppTheme.EMBER.colors.accent
            if (l != HomeLayout.SHELF || inks().any { it.second == dark }) println("885 $l dark accent: ${inks().count { it.second.copy(alpha = 1f) == dark }}")
        }
        assertEquals(emptyList<String>(), bad)
        assertEquals("dark themes as before", AppTheme.EMBER.colors.accent, with(AppTheme.EMBER.colors) { onDarkGround().accent })
        assertTrue(TextContrast883.ratio(AppTheme.LOBBY.colors.onDarkGround().accent, ground) >= 4.5)
    }
}
