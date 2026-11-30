package com.shelf.launcher.ui

import android.os.Looper
import kotlinx.coroutines.launch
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

    /**
     * 779b (owner's GBA review: "Rendering larger close-ups of the side profile, upper shoulder and three-quarter views ... neutral,
     * brighter comparison lighting and the exact same camera angles"): one GBA pak large, on a neutral mid-grey, at each camera -
     * current (production) then proposed (the GBA model on). app/build/gbsheet779/gba_<pose>_<current|proposed>.png.
     */
    @Test fun gbaCloseUps() {
        val poses = listOf("front3q" to (35f to -10f), "side" to (90f to 0f), "shoulder" to (78f to -24f),
            "rear3q" to (145f to -12f), "below" to (60f to 30f), "rear" to (180f to 0f))
        CartProto.off()
        var piece by mutableStateOf(pieceFor("gba", "GBA"))
        var pose by mutableStateOf(poses[0].second)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.size(760.dp, 640.dp).background(Color(0xFFA9ADB4)), contentAlignment = Alignment.Center) {
                androidx.compose.runtime.key(piece) { Box(Modifier.size(520.dp, 520.dp)) { InspectSlab(piece, { pose.first }, { pose.second }) } }
            }
        }
        for (proto in listOf(false, true)) {
            CartProto.models.value = if (proto) setOf("gba") else emptySet()
            piece = pieceFor("gba", "GBA")
            settle(20); repeat(12) { Thread.sleep(80); settle(6) }
            for ((name, pp) in poses) { pose = pp; settle(12); save("gba_${name}_${if (proto) "proposed" else "current"}") }
        }
    }

    /**
     * The genuine pickup and return (InspectMotion.open / close - the 680 ms flight from the card's place on the home screen): flight
     * frames 4 / 12 / 22 / 44, then turned in the hand (holdAt 62 degrees), then the return frames 8 / 18 - current, then proposed.
     */
    @Test fun liftAndReturn() {
        CartProto.off()
        var piece by mutableStateOf(pieceFor("gba", "GBA"))
        var motion by mutableStateOf(InspectMotion())
        var scope: kotlinx.coroutines.CoroutineScope? = null
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            scope = androidx.compose.runtime.rememberCoroutineScope()
            Box(Modifier.fillMaxSize().background(Color(0xFFA9ADB4))) {
                androidx.compose.runtime.key(piece, motion) { MediaInspectPiece(piece, motion, Rect(520f, 40f, 1080f, 720f), 0, hint = false) }
            }
        }
        for ((id, console) in listOf("gba" to "GBA", "gb" to "GB")) for (proto in listOf(false, true)) {
            CartProto.models.value = if (proto) setOf(id) else emptySet()
            val tag = "${id}_${if (proto) "proposed" else "current"}"
            piece = pieceFor(id, console); motion = InspectMotion()
            settle(4); repeat(10) { Thread.sleep(60); settle(2) }
            val m = motion
            m.from = Rect(60f, 520f, 230f, 620f) // its card on the home screen, lower left
            m.open(scope!!, full = true, spin = false)
            var f = 0
            for (k in listOf(4, 12, 22, 44)) { settle(k - f); f = k; save("lift_${tag}_f$k") }
            m.holdAt(62f, -14f); settle(40); save("lift_${tag}_held")
            val back = scope!!.launch { m.close(full = true) }
            settle(8); save("lift_${tag}_ret8"); settle(10); save("lift_${tag}_ret18"); settle(40)
            back.cancel()
        }
    }
}
