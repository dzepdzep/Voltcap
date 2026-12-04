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
import androidx.compose.ui.semantics.SemanticsNode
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
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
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
 * 795c (D433, RP Classic x1.0 Console hub: the focused tile's progress pill was drawn over its name caption - 'Colossus48/120 - 40%').
 * The badges' real bounds against every text that is not a badge's own, on the Hub, KONKR and RP Classic, x1.0 and x1.3. Built on
 * BadgeGap352RoboTest's harness. (Original D352 notes below.)
 * 794 (D352, KONKR k678n10 / kc678o13: "Twin icons: console and progress badges closer than the lane's 6 dp - 4 dp on the small
 * tile, 4.7 dp on the big card"): the badges' real laid-out bounds (BadgeLane's QA tags, as QaClip dumps them for badgecheck.py)
 * on the Twin icons home, KONKR and RP Classic, x1.0 and x1.3, with achievement progress on every game. Any two badges of one
 * tile must be at least 6 dp apart (1 px rounding). CLOUD RENDER - S1's badgecheck on the device dumps is the final word.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class HubCaption433RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores() }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private data class Case(val w: Dp, val h: Dp, val density: Float, val font: Float, val focus: Int)

    private fun gap(a: Rect, b: Rect): Float {
        val dx = maxOf(b.left - a.right, a.left - b.right)
        val dy = maxOf(b.top - a.bottom, a.top - b.bottom)
        return if (dx < 0 && dy < 0) maxOf(dx, dy) else maxOf(dx, dy)
    }

    @Test fun hubBadgesNeverCoverTheCaption() {
        val plats = listOf("SNES", "GBA", "PS1", "Genesis", "N64", "GBC", "NES", "PSP")
        val names = listOf("Shadow Of The Colossus", "Castlevania: Symphony of the Night", "Okami", "Golden Sun: The Lost Age", "Mario Kart 64", "Pokemon Emerald", "Metroid Fusion", "Chrono Trigger")
        val games = plats.mapIndexed { i, p -> Game(names[i], p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
        val progress = games.associate { it.stableKey to RaGameProgress(NumPossibleAchievements = 64, NumAchieved = 23) }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        var case by mutableStateOf<Case?>(null)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val c = case ?: return@setContent
            val d0 = androidx.compose.ui.platform.LocalDensity.current
            val dens = androidx.compose.ui.unit.Density(d0.density * c.density, d0.fontScale * c.font)
            val cfg = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current).apply {
                screenWidthDp = (c.w.value / c.density).toInt(); screenHeightDp = (c.h.value / c.density).toInt()
            }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(c.w, c.h)) {
                CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides dens, androidx.compose.ui.platform.LocalConfiguration provides cfg) {
                    com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                        androidx.compose.runtime.key(c) {
                            val st = LauncherUiState(games = games, focusedIndex = c.focus, raProgress = progress,
                                appearance = AppearanceSettings(homeLayout = HomeLayout.HUB, loopRow = false))
                            StyleHome(HomeLayout.HUB, st, emptyMap(), emptyList(), actions,
                                modifier = Modifier.fillMaxSize().padding(top = 46.dp, start = 12.dp, end = 12.dp, bottom = 8.dp))
                        }
                    }
                }
            } }
        }
        val screens = listOf("KONKR" to (640.dp to 427.dp), "RPClassic" to (620.dp to 540.dp))
        val scales = listOf("1.0" to (1f to 1f), "1.3" to (1.15f to 1.3f))
        val found = ArrayList<String>(); val bad = ArrayList<String>(); var pairs = 0
        for ((sn, wh) in screens) for ((scale, df) in scales) for (focus in listOf(0, 3)) {
            case = Case(wh.first, wh.second, df.first, df.second, focus); frames(40)
            val badges = ArrayList<Pair<String, Rect>>(); val texts = ArrayList<Pair<String, Rect>>()
            fun walk(n: SemanticsNode) {
                val placed = n.layoutInfo.isPlaced && n.boundsInRoot.width > 0f
                n.config.getOrNull(BadgeTag)?.let { t -> if (placed) badges += t.substringBefore('#') to n.boundsInRoot }
                n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString(" ") { it.text }?.let { t ->
                    if (placed && t.isNotBlank()) texts += t to n.boundsInRoot
                }
                n.children.forEach { walk(it) }
            }
            compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
            for ((kind, b) in badges) for ((t, r) in texts) {
                if (b.contains(r.center)) continue // the badge's own words
                val ox = minOf(b.right, r.right) - maxOf(b.left, r.left); val oy = minOf(b.bottom, r.bottom) - maxOf(b.top, r.top)
                pairs++
                if (ox > 2f && oy > 2f) bad += "$sn x$scale focus $focus: $kind over '${t.take(30)}' (${ox.toInt()}x${oy.toInt()} px)"
            }
            found += "$sn x$scale f$focus: ${badges.size} badges, ${texts.size} texts"
        }
        println("HUBCAPTION433: $pairs badge / text pairs\n" + found.joinToString("\n") + "\nproblems:\n" + bad.joinToString("\n"))
        org.junit.Assume.assumeTrue("no badge / text pair - nothing to measure (NOT TESTED)", pairs > 0)
        org.junit.Assert.assertTrue("Hub badges over a text (D433):\n" + bad.joinToString("\n"), bad.isEmpty())
    }
}
