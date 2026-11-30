package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 780: the GBA front prototype is its own switch, off in the app, and its measurements say what is estimated. */
class GbaFrontProto780Test {
    @Test fun offIsProduction() {
        CartProto.off()
        assertTrue(!CartProto.frontOn("gba"))
        CartProto.fronts.value = setOf("gba")
        try { assertTrue(CartProto.frontOn("gba") && !CartProto.frontOn("gb") && CartProto.models.value.isEmpty()) } finally { CartProto.off() }
    }
    @Test fun theRecessSitsAboveTheLabelWindow() {
        val gba = CartShells.of("gba")!!
        assertTrue(GbaFrontProto.FLOOR_Y <= gba.label[1])                    // the recess ends at the window's top (9 mm)
        assertTrue(GbaFrontProto.X0 > 0f && GbaFrontProto.X1 < gba.w)          // inside the face
        assertTrue(GbaFrontProto.TRI_Y >= gba.label[1] + gba.label[3])         // the mark is under the window
        assertEquals(35f, gba.h, 0f)
    }
}

/**
 * 780 (owner, after Batch 779: "Prototype the front-face correction next ... Apply the prototype to the actual Inspect pickup /
 * turn / return renderer ... identical front / side / rear / three-quarter comparisons, Inspect pickup / hold / return, home
 * carousel, at least one close-up side comparison"). CLOUD RENDER, run when asked: VOLTCAP_GBSHEET=1 ... '*GbGeometry780RoboTest*'
 * -> app/build/gbsheet780. CURRENT = production (no prototype); PROPOSED = the GBA's thickness step AND front face on.
 */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1100dp-h760dp-land-mdpi")
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
internal class GbGeometry780RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        org.junit.Assume.assumeTrue("review sheet: VOLTCAP_GBSHEET=1 only", System.getenv("VOLTCAP_GBSHEET") != null)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
    }
    @org.junit.After fun reset() { CartProto.off(); MediaInspect.testShell = null; MediaInspect.force = null }
    private var host: android.view.View? = null
    private fun settle(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun loads() { settle(20); repeat(12) { Thread.sleep(80); settle(6) } }
    private fun save(name: String) {
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
        val dir = java.io.File("build/gbsheet780").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun proto(on: Boolean) { if (on) { CartProto.models.value = setOf("gba"); CartProto.fronts.value = setOf("gba") } else CartProto.off() }
    private fun pieceFor(): InspectPiece {
        val g = Game("Sample Quest", "GBA", 1, SourceType.ROM, romPath = "/r/gba.gba")
        MediaInspect.testShell = "gba"; MediaInspect.force = g.stableKey
        return inspectPieceFor(g, LauncherUiState(games = listOf(g)))!!
    }

    @Test fun views() {
        val poses = listOf("front" to (0f to 0f), "front3q" to (35f to -10f), "side" to (90f to 0f), "shoulder" to (78f to -24f),
            "rear3q" to (145f to -12f), "above" to (20f to 38f), "rear" to (180f to 0f))
        proto(false)
        var piece by mutableStateOf(pieceFor())
        var pose by mutableStateOf(poses[0].second)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.size(760.dp, 640.dp).background(Color(0xFFA9ADB4)), contentAlignment = Alignment.Center) {
                androidx.compose.runtime.key(piece) { Box(Modifier.size(560.dp, 560.dp)) { InspectSlab(piece, { pose.first }, { pose.second }) } }
            }
        }
        for (on in listOf(false, true)) {
            proto(on); piece = pieceFor(); loads()
            for ((name, pp) in poses) { pose = pp; settle(12); save("gba_${name}_${if (on) "proposed" else "current"}") }
        }
    }

    /** The real pickup over the real home (Green core's carousel behind): flight, held and turned, the return. */
    @Test fun pickupOverTheHome() {
        val before = Features.gcBrowse.value
        val finish = Features.modelFinish.value
        Features.gcBrowse.value = Features.GcBrowse.CAROUSEL
        // (the drawn shells with depth - "3D cartridges: Real"; the default look draws the GBA from its template picture, which the
        // prototype doesn't reach - noted in the doc)
        Features.modelFinish.value = com.shelf.launcher.ui.ModelFinish.REAL
        GreenCoreNav.page = GreenCoreNav.Page.GAMES
        try {
            proto(false)
            val names = listOf("Advance Wars", "Golden Sun", "Mother 3", "Metroid Fusion", "Minish Cap", "Wario Land 4")
            val games = names.mapIndexed { i, n -> Game(n, "GBA", 1, SourceType.ROM, romPath = "/r/$i.gba") }
            var piece by mutableStateOf(pieceFor())
            var motion by mutableStateOf(InspectMotion())
            var scope: kotlinx.coroutines.CoroutineScope? = null
            var focus by mutableIntStateOf(3)
            var epoch by mutableIntStateOf(0) // (the home rebuilt when the prototype switch changes: its pieces remember their faces)
            val actions = StyleActions(select = { focus = it }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
            compose.mainClock.autoAdvance = false
            compose.setContent {
                host = androidx.compose.ui.platform.LocalView.current.rootView
                scope = androidx.compose.runtime.rememberCoroutineScope()
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    Box(Modifier.fillMaxSize()) {
                        androidx.compose.runtime.key(epoch) {
                            StyleHome(HomeLayout.GREENCORE, LauncherUiState(games = games, focusedIndex = focus,
                                appearance = AppearanceSettings(homeLayout = HomeLayout.GREENCORE, cardArtType = com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC, loopRow = false)),
                                emptyMap(), emptyList(), actions)
                        }
                        if (motion.started) Box(Modifier.fillMaxSize().background(Color(0x99000000)))
                        androidx.compose.runtime.key(piece, motion) { MediaInspectPiece(piece, motion, Rect(560f, 40f, 1080f, 720f), 0, hint = false) }
                    }
                }
            }
            for (on in listOf(false, true)) {
                proto(on)
                val tag = if (on) "proposed" else "current"
                piece = pieceFor(); motion = InspectMotion(); epoch++; loads()
                save("carousel_$tag")
                val m = motion
                m.from = Rect(470f, 330f, 640f, 460f) // the focused cartridge on the carousel
                m.open(scope!!, full = true, spin = false)
                var f = 0
                for (k in listOf(6, 16, 44)) { settle(k - f); f = k; save("pickup_${tag}_f$k") }
                m.holdAt(70f, -16f); settle(40); save("pickup_${tag}_held_side")
                m.holdAt(30f, -10f); settle(40); save("pickup_${tag}_held_3q")
                val back = scope!!.launch { m.close(full = true) }
                settle(10); save("pickup_${tag}_ret10"); settle(40)
                back.cancel()
            }
        } finally { Features.gcBrowse.value = before; Features.modelFinish.value = finish; GreenCoreNav.page = GreenCoreNav.Page.MENU }
    }
}
