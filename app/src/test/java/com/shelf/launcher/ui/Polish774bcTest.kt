package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 774b (D404) / 774c (D405): the pure rules. */
class Polish774bcTest {
    @Test fun questShotsLeaveTheButtonsTheirRoom() {
        // (measured KONKR x1.0: panel ~390 dp, the buttons' row ~276 dp - 40 % would have left them 222 dp)
        val w = pqShotsWidth(390.dp, 276.dp)
        assertTrue("shots $w", w <= 390.dp - 276.dp - 12.dp + 0.5.dp)
        assertEquals(0.dp, pqShotsWidth(360.dp, 276.dp))          // less than a useful column - no screenshots
        assertEquals(240.dp, pqShotsWidth(600.dp, 276.dp))        // a wide panel keeps its 40 %
    }
    @Test fun wholeWordsBreakAfterHyphensOnly() {
        assertEquals("Banjo-​Kazooie", wholeWordsShown("Banjo-Kazooie"))
        assertEquals("Ape Escape", wholeWordsShown("Ape Escape"))
        assertEquals("Kazooie", longestWholeUnit("Banjo-Kazooie"))
        assertEquals("Escape", longestWholeUnit("Ape Escape"))
    }
}

/**
 * 774c (D405, the PixelSheet773 render: "Banjo-Kaz / ooie", "Ape Escap / e"): the Voltcap row's no-art cards in the global Pixel
 * UI style ("32-bit everywhere"), x1.0 and x1.3, KONKR size - no card caption breaks a line inside a word (a word either fits
 * whole on its line, or the caption slides on one line).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class PixelCardWords774cRoboTest(private val big: Boolean, private val pixel: Boolean) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "big={0} pixel={1}")
        fun cases(): List<Array<Any>> = listOf(false, true).flatMap { b -> listOf(true, false).map { p -> arrayOf<Any>(b, p) } }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @org.junit.After fun reset() { Features.uiFont.value = Features.UiFont.NORMAL }
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    @Test fun cardCaptionsKeepWordsWhole() {
        if (pixel) Features.uiFont.value = Features.UiFont.PIXEL
        val names = listOf("Advance Wars", "Ape Escape", "Banjo-Kazooie", "Chrono Trigger", "Golden Sun", "Gunstar Heroes", "Spyro the Dragon")
        val games = names.mapIndexed { i, n -> Game(n, "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = false)) {
                        Column(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                            GameDock(games = games, art = emptyMap(), focusedIndex = 0, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                                onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {},
                                artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                                recentUnlocks = emptyList(), onCycleBadgeMode = {})
                        }
                    }
                }
            }
        }
        frames(120)
        val broken = mutableListOf<String>()
        var checked = 0
        compose.onAllNodes(SemanticsMatcher("caption") { n ->
            n.config.getOrNull(SemanticsProperties.Text)?.any { t -> names.any { it == t.text.replace("​", "") } } == true
        }, useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
            val out = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
            val r = out.firstOrNull() ?: return@forEach
            checked++
            if (brokenWord(r)) broken += "'${r.layoutInput.text.text}' lines ${(0 until r.lineCount).map { r.layoutInput.text.text.substring(r.getLineStart(it), r.getLineEnd(it)) }}"
        }
        assertTrue("x${if (big) 1.3 else 1.0} pixel=$pixel: no caption measured", checked > 0)
        assertTrue("x${if (big) 1.3 else 1.0} pixel=$pixel: words broken inside:\n" + broken.joinToString("\n"), broken.isEmpty())
    }
}
