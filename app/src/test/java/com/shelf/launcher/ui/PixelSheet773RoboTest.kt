package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.background
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 773 (owner 29 Nov: "extend the pixel-font comparison to home screens, the global Pixel UI style, category headers, status bar,
 * controller hints, game-window pages, x1.0 and x1.3"): a review sheet, not a check - drawn on the PC (Robolectric native
 * graphics), CLOUD RENDER evidence only. Runs only when asked:
 *   VOLTCAP_PIXELSHEET=1 ./gradlew :app:testDebugUnitTest --tests '*PixelSheet773*'
 * PNGs in app/build/pixelsheet/<screen>_<what>_<x10|x13>.png:
 *  - home_<LAYOUT>: the pixel layouts' home screens (their own headers, category names, hints) with 12 games;
 *  - pixelui_home_CLASSIC / pixelui_window_CLASSIC: the global "32-bit everywhere" font (Features.uiFont = PIXEL) on the Classic
 *    home row and the Classic game window;
 *  - hints / pixelui_hints: the controller legend (ControlBar) in the normal and the global pixel font.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal open class PixelSheet773RoboTest(private val big: Boolean) {
    protected open val screen = "konkr"
    companion object {
        val HOMES = listOf(HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON, HomeLayout.POCKET, HomeLayout.CAMERA,
            HomeLayout.TERMINAL, HomeLayout.ARCADE)
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}")
        fun cases(): List<Array<Any>> = listOf(arrayOf<Any>(false), arrayOf<Any>(true))
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        org.junit.Assume.assumeTrue("review sheet: VOLTCAP_PIXELSHEET=1 only", System.getenv("VOLTCAP_PIXELSHEET") != null)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
    }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    /** The composition's own view (captureToImage waits for an idle screen that never comes on an animated home). */
    private var hostView: android.view.View? = null
    @androidx.compose.runtime.Composable private fun Host() { hostView = androidx.compose.ui.platform.LocalView.current.rootView }

    /** x1.3 for a home: TestHooks.scale reaches the game windows only (their own dialogs), so the home gets the QA scale's density
     *  (font x1.3, size x1.15) here, as a handheld at those settings would. */
    @androidx.compose.runtime.Composable private fun Scaled(content: @androidx.compose.runtime.Composable () -> Unit) {
        val d = androidx.compose.ui.platform.LocalDensity.current
        if (!big) content() else CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides
            androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f)) { content() }
    }

    private fun shot(what: String) = runCatching {
        val v = hostView!!
        val bmp = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
        v.draw(android.graphics.Canvas(bmp))
        val dir = java.io.File("build/pixelsheet").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "${screen}_${what}_${if (big) "x13" else "x10"}.png"))
            .use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }.onFailure { println("PIXELSHEET $what capture failed: $it") }

    private val consoles = listOf("PS2", "SNES", "GBA", "N64", "PS1", "Genesis")
    private val names = listOf("Shadow of the Colossus", "Super Metroid", "Golden Sun", "Paper Mario", "Spyro the Dragon",
        "Gunstar Heroes", "Ico", "Chrono Trigger", "Advance Wars", "Banjo-Kazooie", "Ape Escape", "Ristar")
    private fun state(layout: HomeLayout): LauncherUiState {
        val games = names.mapIndexed { i, n -> Game(n, consoles[i % consoles.size], 1, SourceType.ROM, romPath = "/r/$i.iso") }
        return LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout, loopRow = true),
            raProgress = mapOf(games[0].stableKey to RaGameProgress(NumPossibleAchievements = 40, NumAchieved = 12)))
    }
    private val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})

    private fun scaled(block: () -> Unit) {
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try { block() } finally { TestHooks.scale.value = null }
    }

    @Test fun pixelHomes(): Unit = scaled {
        compose.mainClock.autoAdvance = false
        var layout by androidx.compose.runtime.mutableStateOf(HOMES.first())
        compose.setContent { Host(); com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            Scaled { androidx.compose.runtime.key(layout) { StyleHome(layout, state(layout), emptyMap(), emptyList(), actions) } } } }
        for (l in HOMES) { layout = l; frames(150); shot("home_$l") }
    }

    @Test fun globalPixelFont(): Unit = scaled {
        val before = Features.uiFont.value
        Features.uiFont.value = Features.UiFont.PIXEL
        try {
            compose.mainClock.autoAdvance = false
            var part by androidx.compose.runtime.mutableIntStateOf(0)
            val s = state(HomeLayout.CLASSIC)
            compose.setContent { Host(); com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                when (part) {
                    0 -> Scaled { Column(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                        CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = true)) {
                            GameDock(games = s.visibleGames, art = emptyMap(), focusedIndex = 0, lastPlayedAt = emptyMap(), raProgress = s.raProgress,
                                onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {},
                                artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                                recentUnlocks = emptyList(), onCycleBadgeMode = {})
                        }
                        ControlBar(onMenuClick = {}, onFavorite = {}, onShortcuts = {}, onNotifications = {}, onAchievements = {}, onOptions = {},
                            onSelect = {}, onBack = {})
                    } }
                    else -> GameWindow(HomeLayout.CLASSIC, s.visibleGames[0], s, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {})
                }
            } }
            frames(150); shot("pixelui_home_CLASSIC")
            part = 1; frames(200)
            runCatching {
                val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
                val bmp = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
                v.draw(android.graphics.Canvas(bmp))
                val dir = java.io.File("build/pixelsheet").apply { mkdirs() }
                java.io.FileOutputStream(java.io.File(dir, "${screen}_pixelui_window_CLASSIC_${if (big) "x13" else "x10"}.png"))
                    .use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }.onFailure { println("PIXELSHEET window capture failed: $it") }
        } finally { Features.uiFont.value = before }
    }

    @Test fun controllerHintsNormalFont(): Unit = scaled {
        compose.mainClock.autoAdvance = false
        compose.setContent { Host(); com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            Scaled { Column(Modifier.fillMaxWidth().background(Color(0xFF15171C))) {
                ControlBar(onMenuClick = {}, onFavorite = {}, onShortcuts = {}, onNotifications = {}, onAchievements = {}, onOptions = {},
                    onSelect = {}, onBack = {})
            } }
        } }
        frames(60); shot("hints")
    }
}

@Config(qualifiers = "w620dp-h540dp-land-xhdpi") // (RP Classic, as PageSheetRpcRoboTest)
internal class PixelSheet773RpcRoboTest(big: Boolean) : PixelSheet773RoboTest(big) {
    override val screen = "rpc"
    companion object { @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "big={0}") fun cases() = PixelSheet773RoboTest.cases() }
}
