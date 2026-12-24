package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import org.junit.After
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

/**
 * 824 (owner, 24 Dec: "still somewhat weird when it's only 2 or a bit more games, like skips back and forward"): the movement itself, frame by
 * frame, with very few games. Pictures only (VOLTCAP_FEW824="CLASSIC HERO" or ALL, _N=2,3; _CAROUSEL=1: with the carousel look): build/few824/<layout>_<n>_<press>_<frame>.png
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class FewGames824SheetTest(private val layout: HomeLayout, private val n: Int) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} n={1}")
        fun rows(): List<Array<Any>> {
            val want = System.getenv("VOLTCAP_FEW824").orEmpty().split(Regex("[ ,]+")).filter { it.isNotBlank() }
            val ls = (FillWalk772aRoboTest.walkLayouts() + HomeLayout.HERO).filter { want == listOf("ALL") || it.name in want }.ifEmpty { listOf(HomeLayout.CLASSIC) }
            val ns = System.getenv("VOLTCAP_FEW824_N")?.split(",")?.mapNotNull { it.trim().toIntOrNull() } ?: listOf(2)
            return ls.flatMap { l -> ns.map { arrayOf<Any>(l, it) } }
        }
        private val NAMES = listOf("Chrono Trigger", "Golden Sun", "Mario Kart 64", "Vagrant Story", "Okami")
        private val PLATS = listOf("SNES", "GBA", "N64", "PS1", "PS2")
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_FEW824") != null); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    // (the hardware renderer, as StatusGallery791: View.draw cuts half-transparent moved layers - Airy, Night, Cards, Pocket)
    private fun hardwareShot(v: android.view.View): android.graphics.Bitmap {
        val w = v.width; val h = v.height
        val node = android.graphics.RenderNode("shot").apply { setPosition(0, 0, w, h) }
        v.draw(node.beginRecording(w, h)); node.endRecording()
        val reader = android.media.ImageReader.newInstance(w, h, android.graphics.PixelFormat.RGBA_8888, 1)
        val hw = android.graphics.HardwareRenderer().apply { setSurface(reader.surface); setContentRoot(node) }
        try {
            hw.createRenderRequest().setWaitForPresent(true).syncAndDraw()
            val img = reader.acquireNextImage()
            val p = img.planes[0]
            val wide = android.graphics.Bitmap.createBitmap(p.rowStride / p.pixelStride, h, android.graphics.Bitmap.Config.ARGB_8888)
            wide.copyPixelsFromBuffer(p.buffer)
            img.close()
            return android.graphics.Bitmap.createBitmap(wide, 0, 0, w, h)
        } finally { hw.destroy(); reader.close(); node.discardDisplayList() }
    }

    private fun frames(k: Int) = repeat(k) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.After fun reset() { Features.carouselLayouts.value = emptySet() }
    @Test fun sheet() {
        val carousel = System.getenv("VOLTCAP_FEW824_CAROUSEL") != null
        if (carousel) Features.carouselLayouts.value = setOf(layout.name)
        val games = (0 until n).map { i -> Game(NAMES[i], PLATS[i], 1, SourceType.ROM, romPath = "/r/$i.chd") }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout, loopRow = true)))
        val actions = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        var host: android.view.View? = null
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            if (layout == HomeLayout.CLASSIC) androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = true)) {
                // (the Classic / Voltcap row - GameDock - as the home draws it with Endless on)
                GameDock(games = state.visibleGames, art = emptyMap(), focusedIndex = state.focusedIndex, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                    onFocus = { state = state.copy(focusedIndex = it) }, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(),
                    onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                    recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = state.loopTick, loopStep = state.loopStep)
            }
            else if (layout == HomeLayout.HERO) androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier) {
                HeroCarouselLayer(games = state.visibleGames, focused = state.focusedIndex, page = 0, coverFor = { null }, info = null, categoryLabel = "All",
                    onSelect = { state = state.copy(focusedIndex = it) }, onOpen = {}, onPage = {}, onOpenAchievements = {}, onOpenScreenshot = { _, _ -> }, onOpenGuide = {}, onLoadMedia = {},
                    loop = true, loopTick = state.loopTick, loopStep = state.loopStep)
            }
            else if (layout == HomeLayout.TILES) TileHomeRow(games = state.visibleGames, art = emptyMap(), artOverrides = emptyMap(), focusedIndex = state.focusedIndex,
                raProgress = emptyMap(), favorites = emptySet(), cardArtType = state.appearance.cardArtFor(), cardSize = state.appearance.cardSize,
                dimmed = false, onFocus = { state = state.copy(focusedIndex = it) }, onOpen = {}, loop = state.appearance.loopRow, loopTick = state.loopTick, loopStep = state.loopStep)
            else StyleHome(layout, state, emptyMap(), emptyList(), actions)
        }
        frames(120)
        val dir = java.io.File("build/few824").apply { mkdirs() }
        fun shot(tag: String) { val b = hardwareShot(host!!)
            java.io.FileOutputStream(java.io.File(dir, "${layout}${if (carousel) "-CAR" else ""}_${n}_$tag.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        var tick = 0
        for (press in 1..2) {
            shot("${press}_00"); tick++
            state = state.copy(focusedIndex = (state.focusedIndex + 1).mod(n), loopTick = tick, loopStep = 1)
            var f = 0
            for (at in listOf(1, 4, 8, 13, 45)) { frames(at - f); f = at; shot("${press}_%02d".format(at)) }
        }
    }
}
