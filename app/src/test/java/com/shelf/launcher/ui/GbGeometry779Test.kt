package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 779: the prototype is switched per model - one model's proposal never reaches the others. */
class GbGeometryPerModel779Test {
    @Test fun oneModelOnly() {
        try {
            CartProto.models.value = setOf("gba")
            assertNotNull(CartProto.geom(CartShells.of("gba")!!))
            for (id in listOf("gb", "gbc", "gbc_dual")) {
                val sh = CartShells.of(id)!!
                assertNull(id, CartProto.geom(sh))
                assertEquals(id, sh.depth.coerceIn(0.02f, 0.4f), CartProto.depth(sh), 0f)
            }
            CartProto.models.value = setOf("gbc")
            assertNull(CartProto.geom(CartShells.of("gbc_dual")!!)) // the clear dual pak is its own model
            assertNotNull(CartProto.geom(CartShells.of("gbc")!!))
        } finally { CartProto.off() }
        assertTrue(CartProto.models.value.isEmpty())
    }

    @Test fun theGbcNoteSaysWhatIsAHypothesis() {
        val gbc = CartProto.STEPS.getValue("gbc")
        assertEquals(7.8f, gbc.fullT, 0f)
        assertTrue(gbc.estimated.contains("hypothesis"))
    }
}

/**
 * 779 (owner, Batch 778 review: "Extend the comparison to the game-window Inspect lift and genuine pickup / return animation,
 * with convincing side and three-quarter views"). CLOUD RENDER review sheets, run when asked:
 * VOLTCAP_GBSHEET=1 ... --tests '*GbGeometry779RoboTest*' -> app/build/gbsheet779. Current (no model on) vs proposed (the one
 * model on), same camera, same frame.
 */
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1100dp-h760dp-land-mdpi")
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
internal class GbGeometry779RoboTest {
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
    private fun save(name: String) {
        val v = host!!
        val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
        val dir = java.io.File("build/gbsheet779").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun pieceFor(id: String, console: String): InspectPiece {
        val g = Game("Sample Quest", console, 1, SourceType.ROM, romPath = "/r/$id.gb")
        MediaInspect.testShell = id; MediaInspect.force = g.stableKey
        return inspectPieceFor(g, LauncherUiState(games = listOf(g)))!!
    }

    /** Big Inspect views - the game window's own renderer - three-quarter (55, 125), side (90) and from below (pitch 28). */
    @Test fun inspectViews() {
        val models = listOf("gb" to "GB", "gbc" to "GBC", "gbc_dual" to "GBC", "gba" to "GBA")
        val poses = listOf(55f to -12f, 90f to 0f, 125f to -12f, 70f to 28f)
        CartProto.off()
        var piece by mutableStateOf(pieceFor(models[0].first, models[0].second))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Row(Modifier.background(Color(0xFF2A2D33)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                for ((yaw, pitch) in poses) Box(Modifier.size(260.dp, 380.dp).padding(10.dp), contentAlignment = Alignment.Center) {
                    androidx.compose.runtime.key(piece) { Box(Modifier.size(220.dp, 340.dp)) { InspectSlab(piece, { yaw }, { pitch }) } }
                }
            }
        }
        for ((id, console) in models) {
            CartProto.off(); piece = pieceFor(id, console)
            settle(30); repeat(12) { Thread.sleep(80); settle(6) }; settle(30); save("inspect_${id}_current")
            CartProto.models.value = setOf(id)
            piece = pieceFor(id, console) // (its depth: the model's full thickness)
            settle(30); repeat(12) { Thread.sleep(80); settle(6) }; settle(30); save("inspect_${id}_proposed")
        }
    }

    /** The lift out of the game window and back: the same piece at lift 0.15 / 0.45 / 0.8 / 1, current then proposed. */
    @Test fun liftAndReturn() {
        CartProto.off()
        var piece by mutableStateOf(pieceFor("gba", "GBA"))
        var motion by mutableStateOf(InspectMotion())
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color(0xFF1E2127))) {
                androidx.compose.runtime.key(piece, motion) { MediaInspectPiece(piece, motion, Rect(560f, 60f, 1060f, 700f), 0, hint = false) }
            }
        }
        for ((id, console) in listOf("gba" to "GBA", "gb" to "GB")) for (proto in listOf(false, true)) {
            CartProto.models.value = if (proto) setOf(id) else emptySet()
            piece = pieceFor(id, console); motion = InspectMotion()
            motion.lift.floatValue = 0.15f; settle(10); repeat(12) { Thread.sleep(80); settle(4) }
            for (k in listOf(0.15f, 0.45f, 0.8f, 1f)) {
                motion.lift.floatValue = k; settle(8)
                save("lift_${id}_${if (proto) "proposed" else "current"}_${(k * 100).toInt()}")
            }
        }
    }
}
