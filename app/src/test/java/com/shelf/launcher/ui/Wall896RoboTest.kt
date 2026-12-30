package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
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

/** 896 (D913, Thor's lower screen, the largest text): the Wall's console name stands whole in its box - the box was hardly higher than its margin. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Wall896RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test @Config(qualifiers = "w413dp-h260dp-land-mdpi") fun low() = look()
    @Test @Config(qualifiers = "w413dp-h180dp-land-mdpi") fun veryLow() = look()

    private fun look() {
        Features.warmUiStores(); compose.mainClock.autoAdvance = false
        val tiles = listOf("Super Nintendo Entertainment System", "Game Boy Advance", "PlayStation").mapIndexed { i, n -> CategoryTile("p:$i", n, "3 games", emptyList(), 3, platform = null) }
        var view: android.view.View? = null
        compose.setContent { view = androidx.compose.ui.platform.LocalView.current.rootView; ShelfLauncherTheme { CompositionLocalProvider(LocalDensity provides Density(1f, 1.6f)) { Box(Modifier.fillMaxSize()) {
            WallView(tiles, 0, 0, animate = false, onFocus = {}, onPick = {}, modifier = Modifier.fillMaxSize())
        } } } }
        repeat(40) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
        if (System.getenv("VOLTCAP_SHOT896") != null) { java.io.File("build/held896").mkdirs(); hardwareShot(view!!)
            java.io.FileOutputStream(java.io.File("build/held896/WALL${view!!.height}.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        val n = compose.onAllNodes(hasText(tiles[0].label), useUnmergedTree = true).fetchSemanticsNodes().maxByOrNull { it.size.width * it.size.height }!!
        val got = ArrayList<androidx.compose.ui.text.TextLayoutResult>(); n.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(got)
        // (the letters as laid out against the room the box really leaves them: its own height, less the margin the text keeps)
        val seen = n.boundsInRoot.height; val lines = got[0].getLineBottom(got[0].lineCount - 1) - got[0].getLineTop(0)
        println("WALL896 seen $seen, lines $lines x ${got[0].lineCount}, size ${got[0].size}, font ${got[0].layoutInput.style.fontSize}, overflow ${got[0].didOverflowHeight}")
        assertTrue("the name is $lines px high in ${got[0].size.height}, $seen shown", lines <= got[0].size.height + 1f && lines <= seen + 1f && !got[0].didOverflowHeight)
        assertTrue(got[0].layoutInput.style.fontSize.value >= 12f)
    }

    /** The big card's achievement line: whole, then the count and share, the count, the share alone - never one that slides cut. */
    @Test fun theLineThatFits() {
        val whole = "24/120 · 20%  ·  4 remaining"
        assertEquals(whole, progressLine(200f, 1f, 24, 120, whole)); assertEquals("24/120 · 20%", progressLine(100f, 1f, 24, 120, whole))
        assertEquals("24/120", progressLine(60f, 1f, 24, 120, whole)); assertEquals("20%", progressLine(40f, 1.6f, 24, 120, whole))
    }
}
