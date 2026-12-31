package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

/**
 * 835 (D607 - whole-UI review, cloud gallery: two games whose pictures were not there). A cover link that fails to load (a file gone,
 * a card unmounted, no network) left an EMPTY tile with no name in the layouts that draw their own cards - Airy, Bubbles, Blades,
 * File select, Orbit, Memory card, Card binder, Pocket ribbon, the Voltcap row, Grid, TV room - while the layouts built on StyleArt
 * showed the console's picture and the name (810). The shared picture slot now remembers every failed link and StyleCtx.cover / wide /
 * backdrop count it as none. Fails on 834 (the links are never remembered; the slot keeps asking), passes after. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class FailedArt835RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); StyleArtFailed.clear() }

    private fun settle() = repeat(60) {
        Thread.sleep(20)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
    }

    /** The pictures on screen that carry a game's name (a slot still asking for that game's art). */
    private fun SemanticsNode.pictures(out: MutableList<String> = ArrayList()): MutableList<String> {
        if (config.getOrNull(SemanticsProperties.Role) == Role.Image) config.getOrNull(SemanticsProperties.ContentDescription)?.let { out += it }
        children.forEach { it.pictures(out) }
        return out
    }

    @Test fun aLinkCountsAsNoneOnceItFailed() {
        assertEquals("a", "a".loadable())
        assertNull((null as String?).loadable())
        StyleArtFailed.note("a", now = 1_000L)
        assertTrue(StyleArtFailed.has("a", now = 1_000L + StyleArtFailed.RETRY_MS - 1))
        // (asked again after the retry time: a network back, a file restored)
        assertTrue(!StyleArtFailed.has("a", now = 1_000L + StyleArtFailed.RETRY_MS))
        assertEquals("b", artLinkOf("b"))
        assertNull(artLinkOf(java.io.File("/x")))
        assertNull(artLinkOf(null))
    }

    @Test fun theSharedSlotRemembersAFailedLink() {
        val plain = "file:///nowhere/835/plain.png"; val styled = "file:///nowhere/835/styled.png"
        compose.setContent {
            Box(Modifier.size(200.dp)) {
                SlotImage(plain, null, Modifier.size(80.dp))
                SlotImage(rememberStyleArtRequest(styled, trim = true), null, Modifier.size(80.dp))
            }
        }
        settle(); compose.waitForIdle()
        assertTrue("a plain link that failed is remembered", StyleArtFailed.has(plain))
        assertTrue("a style request's link that failed is remembered", StyleArtFailed.has(styled))
    }

    @Test fun aDeadCoverIsNoLongerAskedForInTheLayoutsWithTheirOwnCards() {
        val names = listOf("Chrono Trigger", "Crash Bandicoot", "Jet Grind Radio", "Lumines", "Pikmin")
        val games = names.mapIndexed { i, n -> Game(n, listOf("SNES", "PS1", "DC", "PSP", "GC")[i], 1, SourceType.ROM, romPath = "/r/835_$i.rom") }
        // Every picture points at a file that isn't there (a cover deleted, a card unmounted).
        val art = games.associate { it.stableKey to GameArt(gridUrl = "file:///nowhere/835/${it.stableKey}.png", heroUrl = null) }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        // (starts on another layout: each one below is built anew after the memo is emptied - a picture that already failed is not asked for twice)
        var current by mutableStateOf(HomeLayout.DASH)
        compose.mainClock.autoAdvance = false // (these homes never stand still: bubbles drift, lights glow - the clock is stepped by hand)
        compose.setContent {
            Box(Modifier.size(640.dp, 427.dp)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    androidx.compose.runtime.key(current) {
                        val layout = current
                        StyleHome(layout, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout)),
                            art, emptyList(), actions, modifier = Modifier.fillMaxSize().padding(top = 34.dp))
                    }
                }
            }
        }
        val fails = ArrayList<String>()
        for (layout in listOf(HomeLayout.AIRY, HomeLayout.BUBBLES, HomeLayout.BLADES, HomeLayout.FILESELECT, HomeLayout.ORBIT, HomeLayout.MEMCARD,
            HomeLayout.CARDS, HomeLayout.POCKET_RIBBON, HomeLayout.POCKET)) {
            StyleArtFailed.clear()
            current = layout
            settle()
            val link = "file:///nowhere/835/${games[0].stableKey}.png"
            if (!StyleArtFailed.has(link)) fails += "$layout: the dead cover of the game you're on is not remembered (it is asked for again and again: an empty tile)"
            val still = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { it.pictures() }.filter { it in names }
            if (still.isNotEmpty()) fails += "$layout: a picture slot still stands for $still although its link failed"
        }
        assertTrue("dead covers (D607):\n" + fails.joinToString("\n"), fails.isEmpty())
    }

    /** The cards that are not built on StyleCtx read the memo themselves (the Voltcap row, Grid, the TV room). */
    @Test fun theRowGridAndTvRoomReadTheMemo() {
        fun src(name: String) = listOf("src/main", "app/src/main").map { java.io.File("$it/java/com/shelf/launcher/ui/$name") }.first { it.exists() }.readText()
        assertTrue("GameCard", "artOverride?.cover.loadable() ?: art?.gridUrl.loadable()" in src("GameCard.kt") && "onError = { StyleArtFailed.note(url) }" in src("GameCard.kt"))
        assertTrue("GridHome", "o?.cover.loadable() ?: a?.gridUrl.loadable()" in src("GridHome.kt"))
        assertTrue("TvRoomHome", "art[k]?.gridUrl.loadable()" in src("TvRoomHome.kt") && "onError = { StyleArtFailed.note(url) }" in src("TvRoomHome.kt"))
        // (the shared cover / case card of the TV room and Pocket classic)
        assertTrue("Carousel", "overrides[g.stableKey]?.cover.loadable() ?: art[g.stableKey]?.gridUrl.loadable()" in src("Carousel.kt") && "onError = { StyleArtFailed.note(cover) }" in src("Carousel.kt"))
        assertTrue("StyleCtx", "fun cover(g: Game): String? = (state.artOverrides[g.stableKey]?.cover ?: art[g.stableKey]?.gridUrl).loadable()" in src("StyleHomes.kt"))
    }
}
