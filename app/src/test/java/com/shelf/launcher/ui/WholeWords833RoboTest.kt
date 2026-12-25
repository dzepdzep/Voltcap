package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 833 (D600, found on the Flip 2: "Super Nintendo Entertainme / nt System"): with the longest console names chosen, no layout breaks a word in the middle, also with larger text. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WholeWords833RoboTest(private val size: String, private val scale: Float) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} x{1}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>("w853dp-h480dp-land-hdpi", 1f), arrayOf<Any>("w853dp-h480dp-land-hdpi", 1.3f), arrayOf<Any>("w640dp-h480dp-land-hdpi", 1.3f))
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun noLayoutBreaksAWord() {
        RuntimeEnvironment.setQualifiers(size); RuntimeEnvironment.setFontScale(scale)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val games = listOf("ActRaiser" to "SNES", "Axelay" to "SNES", "Castlevania: Dracula X" to "SNES", "Final Fantasy Mystic Quest" to "SNES", "Sonic" to "Genesis", "Gunpey" to "WonderSwanColor", "Metal Slug" to "NGPC")
            .mapIndexed { i, (n, p) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.bin") }
        val meta = games.associate { it.stableKey to GameMetadata(it.name, "What happens in this game.", 1999, 90, 10, listOf("Racing"), "Placeholder Interactive", 5.0, 10.0, 20.0, publisher = "X") }
        var layout by mutableStateOf(HomeLayout.ARTLIB); var platform by mutableStateOf<String?>("SNES")
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val st = LauncherUiState(games = games, metadata = meta, platformFilter = platform, physicalMedia = games.associate { it.stableKey to emptyList() }, appearance = AppearanceSettings(homeLayout = layout),
                raProgress = games.associate { it.stableKey to com.shelf.launcher.data.RaGameProgress(40, 400, 10, 100) })
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout, platform) { Box(Modifier.fillMaxSize().background(Color(0xFF101014)).padding(top = 34.dp)) {
                StyleHome(layout, st, emptyMap(), emptyList(), actions)
            } } }
        }
        val bad = sortedSetOf<String>(); var texts = 0
        for (l in HomeLayout.pickable) for (p in listOf("SNES", "WonderSwanColor", null)) {
            compose.runOnUiThread { layout = l; platform = p }; frames(24)
            val seen = mutableListOf<TextLayoutResult>()
            fun walk(s: androidx.compose.ui.semantics.SemanticsNode) {
                if (!s.layoutInfo.isPlaced) return
                s.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(seen); s.children.forEach(::walk)
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
            texts += seen.size
            for (r in seen) if (brokenWord(r)) bad += "$l ${p ?: "All"}: " + (0 until r.lineCount).joinToString(" / ") { r.layoutInput.text.text.substring(r.getLineStart(it), r.getLineEnd(it)).trim() }
        }
        assertTrue("texts seen: $texts", texts > 300)
        assertEquals("words broken in the middle", "", bad.joinToString("\n"))
    }
}
