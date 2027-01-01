package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent as AKey
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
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
import kotlin.random.Random

/**
 * Update 937: every game window and every lower screen with keys and taps at random, while what is known about the game comes, changes and goes (cover,
 * facts, achievements, stars): nothing may crash. VOLTCAP_MONKEY=<steps per layout> (VOLTCAP_SEED for other ways); a short round always runs.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w853dp-h482dp-land-mdpi")
class Monkey937RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val games = (1..9).map { Game(if (it == 3) "A Very Long Name of a Game That Goes On and On: The Second Part" else "Game number $it", listOf("PS1", "SNES", "N64")[it % 3], 1, SourceType.ROM, romPath = "/r/$it.rom") }
    private var layout by mutableStateOf(HomeLayout.BAR)
    private var st by mutableStateOf(LauncherUiState(games = games))
    private var round by mutableIntStateOf(0)
    private var open by mutableStateOf(true)
    private val steps = System.getenv("VOLTCAP_MONKEY")?.toInt() ?: 8
    private val seed = System.getenv("VOLTCAP_SEED")?.toInt() ?: 0

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    @org.junit.After fun back() { SecondPad.leave(); SecondScreenShown.value = false; GamePopup.game = null; StyleNav.reset() }

    /** Another state of what is known: the game you're on and its facts, each there or not. */
    private fun known(r: Random, l: HomeLayout): LauncherUiState {
        val n = listOf(1, 2, 4, 9).random(r); val lib = games.take(n); val at = r.nextInt(n); val g = lib[at]; val now = System.currentTimeMillis()
        val ach = (1..listOf(1, 3, 40).random(r)).map { i -> RaAchievementDetail(i, "Achievement $i", "What you do", 5, null, null, if (r.nextBoolean()) "2026-11-01 10:00:00" else null, null, unlockPercent = 9f, displayOrder = i) }
        val meta = GameMetadata(g.name, if (r.nextBoolean()) "A story that goes on for a while. ".repeat(r.nextInt(1, 30)) else null, if (r.nextBoolean()) 1995 else null, 91, 34, if (r.nextBoolean()) listOf("Role-playing", "Action") else emptyList(), "Studio North", 14.0, 24.5, 41.0)
        return LauncherUiState(games = lib, focusedIndex = at, appearance = AppearanceSettings(homeLayout = l),
            art = if (r.nextBoolean()) mapOf(g.stableKey to GameArt(gridUrl = "/no/such/cover.png", heroUrl = if (r.nextBoolean()) "/no/such/wide.png" else null)) else emptyMap(),
            metadata = if (r.nextBoolean()) mapOf(g.stableKey to meta) else emptyMap(),
            raAchievementDetails = if (r.nextBoolean()) mapOf(g.stableKey to ach) else emptyMap(),
            favorites = if (r.nextBoolean()) setOf(g.stableKey) else emptySet(),
            playtime = if (r.nextBoolean()) lib.associate { it.stableKey to 5_000_000L } else emptyMap(), lastPlayedAt = if (r.nextBoolean()) lib.associate { it.stableKey to now - 86_400_000L } else emptyMap(),
            physicalMedia = lib.associate { it.stableKey to emptyList() })
    }

    private val keys = intArrayOf(AKey.KEYCODE_DPAD_LEFT, AKey.KEYCODE_DPAD_RIGHT, AKey.KEYCODE_DPAD_UP, AKey.KEYCODE_DPAD_DOWN, AKey.KEYCODE_DPAD_DOWN, AKey.KEYCODE_BUTTON_A, AKey.KEYCODE_BUTTON_A, AKey.KEYCODE_BUTTON_X,
        AKey.KEYCODE_BUTTON_Y, AKey.KEYCODE_BUTTON_L1, AKey.KEYCODE_BUTTON_R1, AKey.KEYCODE_BUTTON_R1, AKey.KEYCODE_BUTTON_L2, AKey.KEYCODE_BUTTON_R2, AKey.KEYCODE_BUTTON_START, AKey.KEYCODE_BUTTON_B)

    private fun each(layouts: List<HomeLayout>, step: (Random, MutableList<String>) -> Unit) {
        val bad = ArrayList<String>()
        for (l in layouts) {
            val r = Random(l.ordinal * 31 + seed * 1000); val did = ArrayList<String>()
            try {
                org.robolectric.shadows.ShadowDialog.reset() // (941: Robolectric keeps every dialog ever shown - a long round filled the memory with closed windows)
                compose.runOnUiThread { SecondPad.leave(); st = known(r, l); layout = l; round++; open = true }; frames(20)
                repeat(steps) {
                    if (r.nextInt(5) == 0) { did += "facts"; compose.runOnUiThread { st = known(r, l) } } else step(r, did)
                    frames(r.nextInt(1, 8))
                }
                frames(10)
            } catch (e: Throwable) {
                val t = generateSequence(e) { it.cause }.last()
                bad += "$l: $t\n    ${t.stackTrace.filter { "shelf" in it.className }.take(4).joinToString("\n    ")}\n    after ${did.takeLast(8)}"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun windows() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(round) { if (open) GameWindow(layout, st.games[st.focusedIndex.coerceIn(0, st.games.size - 1)], st, st.art, onClose = { open = false }, onPlay = {},
            onFullDetails = {}, onNeedMedia = {}, options = listOf(WinOption("Add to favorites") {}, WinOption("Hide from library", "Takes it off your library", destructive = true) {})) } } }
        each(HomeLayout.entries) { r, did ->
            if (!open) { did += "open"; compose.runOnUiThread { round++; open = true }; frames(6) }
            val dlg = org.robolectric.shadows.ShadowDialog.getLatestDialog()
            if (r.nextInt(6) == 0) {
                val at = Offset(r.nextFloat(), r.nextFloat()); did += "tap $at"
                compose.onAllNodes(isRoot()).onLast().performTouchInput { click(Offset(width * at.x, height * at.y)) }
            } else if (dlg != null && dlg.isShowing) {
                val k = keys[r.nextInt(keys.size)]; did += AKey.keyCodeToString(k).removePrefix("KEYCODE_")
                compose.runOnUiThread { dlg.dispatchKeyEvent(AKey(AKey.ACTION_DOWN, k)) }; frames(1); compose.runOnUiThread { dlg.dispatchKeyEvent(AKey(AKey.ACTION_UP, k)) }
            }
        }
    }

    @Test fun lowerScreens() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        compose.mainClock.autoAdvance = false
        val actions = StyleActions(select = { i -> st = st.copy(focusedIndex = i.coerceIn(0, st.games.size - 1)) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val stops = listOf(StyleStop(null, null, "All", null), StyleStop(null, "SNES", "Super Nintendo", null))
        compose.setContent { Box(Modifier.size(553.dp, 482.dp)) { CompositionLocalProvider(LocalOnSecondScreen provides true) { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(round) {
            LowerHalfScreen(StyleCtx(st, st.visibleGames, st.focusedIndex, st.art, emptyList(), actions, st.appearance.cardArtFor(layout), true, stops, 0, "All"))
        } } } } }
        compose.runOnUiThread { SecondScreenShown.value = true }
        each(HomeLayout.entries.filter { it.lowerKind != null }) { r, did ->
            when (r.nextInt(6)) {
                0, 1 -> { val at = Offset(553f * r.nextFloat(), 482f * r.nextFloat()); did += "tap $at"; compose.onAllNodes(isRoot()).onFirst().performTouchInput { click(at) } }
                2 -> { did += "enter"; compose.runOnUiThread { SecondPad.enter() } }
                else -> { val k = keys[r.nextInt(keys.size)]; did += AKey.keyCodeToString(k).removePrefix("KEYCODE_"); compose.runOnUiThread { SecondPad.key(KeyEvent(AKey(AKey.ACTION_DOWN, k))) {}; SecondPad.key(KeyEvent(AKey(AKey.ACTION_UP, k))) {} } }
            }
        }
    }
}
