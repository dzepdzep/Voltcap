package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.input.key.KeyEvent as CKey
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.SourceType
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

/** 902 (owner: "Do all five in order", the same buttons everywhere): L1 / R1 tabs, L2 / R2 a big step, X the order, Y the look. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class WindowKeys902RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun texts() = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes().map { it.config[SemanticsProperties.Text].joinToString("") }
    private fun win() = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
    private fun key(code: Int, wait: Int = 40) {
        val t = android.os.SystemClock.uptimeMillis()
        win().dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_DOWN, code, 0)); win().dispatchKeyEvent(KeyEvent(t, t, KeyEvent.ACTION_UP, code, 0)); frames(wait)
    }
    private fun shot(name: String) {
        if (System.getenv("VOLTCAP_SHOT902") == null) return
        val w = win(); val b = android.graphics.Bitmap.createBitmap(w.width, w.height, android.graphics.Bitmap.Config.ARGB_8888); w.draw(android.graphics.Canvas(b))
        java.io.File("build/keys902").mkdirs(); java.io.File("build/keys902/$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun theColumnOfTrophiesTakesTheSameKeysAsTheList() {
        val game = Game("Sample Game 1", "PS1", 1, SourceType.ROM, raGameId = 7, romPath = "/r/1.bin")
        val list = (1..20).map { i -> RaAchievementDetail(i, "Trophy $i", "Do it $i times", 5, null, null, if (i <= 6) "2026-01-0$i 10:00:00" else null, null, 40f - i, i) }
        var full = 0; var closed = 0
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            CrossTrophies(game, LauncherUiState(raAchievementDetails = mapOf(game.stableKey to list)), listOf(game), emptyMap(), false, false, { full++ }, { closed++ })
        } }
        frames(60)
        val before = texts()
        key(KeyEvent.KEYCODE_BUTTON_R1); val next = texts(); shot("trophies")
        assertTrue("R1 is another filter\n$before\n$next", next != before)
        key(KeyEvent.KEYCODE_BUTTON_L1); assertEquals("L1 is the way back", before.toSet(), texts().toSet())
        key(KeyEvent.KEYCODE_BUTTON_R2); assertTrue("R2 a big step", texts().toSet() != before.toSet())
        key(KeyEvent.KEYCODE_BUTTON_Y); assertEquals("Y is the full list", 1 to 0, full to closed)
        key(KeyEvent.KEYCODE_BUTTON_B); assertEquals("B is back", 1, closed)
    }

    @Test fun theSaveVaultSortsWithXAndLooksWithY() {
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        val games = (1..10).map { i -> Game("Sample Game $i", listOf("PS1", "SNES", "GBA", "PSP", "N64")[i % 5], i, SourceType.ROM, romPath = "/r/$i.bin") }
        TestHooks.vaultFixture = true; TestHooks.vaultDry = true
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { SaveExplorerDialog(games, { null }, {}, {}) } }
            frames(60); repeat(20) { Thread.sleep(50); frames(6) }
            fun of(p: String) = texts().first { it.startsWith(p) }
            shot("vault")
            val order = of("Order: "); val look = of("Look: ")
            key(KeyEvent.KEYCODE_BUTTON_X); assertTrue("X the order", of("Order: ") != order && of("Look: ") == look)
            key(KeyEvent.KEYCODE_BUTTON_X); assertEquals(order, of("Order: "))
            key(KeyEvent.KEYCODE_BUTTON_Y); assertTrue("Y the look", of("Look: ") != look && of("Order: ") == order)
            key(KeyEvent.KEYCODE_BUTTON_Y); assertEquals(look, of("Look: "))
        } finally { TestHooks.vaultFixture = false; TestHooks.vaultDry = false; com.shelf.launcher.data.VaultArtIndex.fixture = emptyList() }
    }

    @Test fun theCategoryScreenJumpsAndItsEditorSizesWithTheTriggers() {
        val tiles = (0 until 12).map { i -> CategoryTile("p:P$i", "Console $i", null, emptyList(), i * 20) }
        val st = PlatformBrowserState(); var at = 0
        fun send(code: Int) = platformBrowserKey(CKey(KeyEvent(KeyEvent.ACTION_DOWN, code)), st, Features.PlatformView.GRID, tiles, at, { at = it }, {}, {}, {}, { _, _ -> }, {}, {})
        send(KeyEvent.KEYCODE_BUTTON_R2); val one = at; assertTrue("R2 $at", at >= 3)
        send(KeyEvent.KEYCODE_BUTTON_R1); assertEquals("R1 the same step", 2 * one, at)
        send(KeyEvent.KEYCODE_BUTTON_L2); send(KeyEvent.KEYCODE_BUTTON_L1); assertEquals(0, at)
        st.editing = true; val was = st.layout.getValue(st.editEl)
        send(KeyEvent.KEYCODE_BUTTON_R2); assertTrue(st.layout.getValue(st.editEl).w > was.w)
        send(KeyEvent.KEYCODE_BUTTON_L2); send(KeyEvent.KEYCODE_BUTTON_L2); assertTrue(st.layout.getValue(st.editEl).w < was.w)
        send(KeyEvent.KEYCODE_BUTTON_X); assertEquals("X puts the part back", was, st.layout.getValue(st.editEl))
    }

    /** No window gives a shoulder key a meaning of its own again: X / Y hints are drawn as keys, not written into a chip's name. */
    @Test fun theHintsAreKeysNotWords() {
        val dir = listOf(java.io.File("src/main/java/com/shelf/launcher"), java.io.File("app/src/main/java/com/shelf/launcher")).first { it.isDirectory }
        val bad = dir.walkTopDown().filter { it.extension == "kt" }.flatMap { f -> f.readLines().filter { Regex("""Chip\(.*\((X|Y|L1|R1|L2|R2)\)"""").containsMatchIn(it) }.map { f.name + ": " + it.trim().take(90) } }.toList()
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun theStepsGoRound() {
        assertEquals(0, WindowKeys.next(4, 1, 5)); assertEquals(4, WindowKeys.next(0, -1, 5)); assertEquals(1, WindowKeys.next(-1, 1, 5))
        assertEquals(0, WindowKeys.next(0, 1, 0))
    }
}
