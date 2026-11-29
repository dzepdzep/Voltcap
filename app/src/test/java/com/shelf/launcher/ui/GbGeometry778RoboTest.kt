package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 778 prototype: the proposed numbers, and that the prototype is off - production geometry - unless a test turns it on. */
class GbGeometry778Test {
    @Test fun offIsProduction() {
        CartProto.on.value = false
        for (id in listOf("gb", "gbc_dual", "gbc", "gba")) {
            val sh = CartShells.of(id)!!
            assertNull(CartProto.geom(sh))
            assertEquals(sh.depth.coerceIn(0.02f, 0.4f), CartProto.depth(sh), 0f)
        }
    }
    @Test fun proposedNumbers() {
        CartProto.on.value = true
        try {
            val gba = CartShells.of("gba")!!
            assertEquals(9f / 60f, CartProto.depth(gba), 1e-4f)              // 9 mm over the 60 mm grip (was 8)
            assertEquals(22.5f / 35f, CartProto.geom(gba)!!.fullTo, 1e-4f)
            assertEquals(6f / 9f, CartProto.geom(gba)!!.thin, 1e-4f)
            val gb = CartShells.of("gb")!!
            assertEquals(gb.depth, CartProto.depth(gb), 1e-4f)                // the Game Boy's 7.8 mm unchanged
            assertTrue(CartProto.geom(gb)!!.fullTo in 0.8f..0.9f)
            assertFalse(CartProto.STEPS.values.any { it.estimated.isBlank() }) // every step says what is estimated
        } finally { CartProto.on.value = false }
    }
}

/**
 * 778 (owner 29 Nov: "Render current versus proposed geometry from identical front, side, three-quarter and rear camera positions.
 * Also show the proposed cartridges in actual shelves and during pickup / return"). CLOUD RENDER review sheets, runs when asked:
 * VOLTCAP_GBSHEET=1 ... --tests '*GbGeometry778RoboTest*' -> PNGs in app/build/gbsheet778.
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1100dp-h760dp-land-mdpi")
internal class GbGeometry778RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        org.junit.Assume.assumeTrue("review sheet: VOLTCAP_GBSHEET=1 only", System.getenv("VOLTCAP_GBSHEET") != null)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
    }
    @org.junit.After fun reset() { CartProto.on.value = false }
    private var host: android.view.View? = null
    private fun settle(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun save(name: String) {
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
        val dir = java.io.File("build/gbsheet778").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** The same camera for current and proposed: 0 front, 35 three-quarter, 80 side, 145 rear three-quarter, 180 rear. */
    @Test fun cameras() {
        val shells = listOf("gb" to "GB", "gbc_dual" to "GBC", "gbc" to "GBC", "gba" to "GBA")
        val yaws = listOf(0f, 35f, 80f, 145f, 180f)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Column(Modifier.background(Color(0xFF2A2D33)).padding(6.dp)) {
                for ((id, console) in shells) Row(verticalAlignment = Alignment.CenterVertically) {
                    for (y in yaws) Box(Modifier.size(200.dp, 180.dp).padding(6.dp), contentAlignment = Alignment.Center) {
                        ProvidePieceTurn(PieceTurn({ y }, 12f)) {
                            PhysicalMedia(MediaShell.of(console)!!, null, Modifier.size(170.dp, 160.dp), platform = "$SHELL_PREFIX$id|$console", title = "Sample Quest")
                        }
                    }
                }
            }
        }
        for (proto in listOf(false, true)) { CartProto.on.value = proto; settle(90); save(if (proto) "cameras_proposed" else "cameras_current") }
    }

    /** On a home that turns its cartridges (Green core's carousel, Game Boy Advance games), at rest and during a move. */
    @Test fun shelfAndMove() {
        val before = Features.gcBrowse.value
        Features.gcBrowse.value = Features.GcBrowse.CAROUSEL
        GreenCoreNav.page = GreenCoreNav.Page.GAMES
        try {
            val names = listOf("Advance Wars", "Golden Sun", "Mother 3", "Metroid Fusion", "Minish Cap", "Wario Land 4", "Kuru Kuru", "Pinball")
            val games = names.mapIndexed { i, n -> Game(n, if (i % 3 == 2) "GB" else "GBA", 1, SourceType.ROM, romPath = "/r/$i.gba") }
            var focus by mutableIntStateOf(3)
            val actions = StyleActions(select = { focus = it }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
            compose.mainClock.autoAdvance = false
            compose.setContent {
                host = androidx.compose.ui.platform.LocalView.current.rootView
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    StyleHome(HomeLayout.GREENCORE, LauncherUiState(games = games, focusedIndex = focus,
                        appearance = AppearanceSettings(homeLayout = HomeLayout.GREENCORE, cardArtType = com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC, loopRow = false)),
                        emptyMap(), emptyList(), actions)
                }
            }
            for (proto in listOf(false, true)) {
                CartProto.on.value = proto
                val tag = if (proto) "proposed" else "current"
                focus = 3; settle(120); save("shelf_rest_$tag")
                focus = 4
                // the move: the next cartridge comes forward (picked), the one you were on goes back (returned)
                settle(5); save("shelf_move1_$tag"); settle(6); save("shelf_move2_$tag"); settle(60)
            }
        } finally { Features.gcBrowse.value = before; GreenCoreNav.page = GreenCoreNav.Page.MENU }
    }
}
