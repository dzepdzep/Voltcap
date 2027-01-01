package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 936 (owner: "i dont like the cube game popup ... something like the first screen on it"): Cube menu's window is Cube menu's room with the game
 * on the cube. A tap on a face opens it; the cover is on the cube once its trip from the row is over, and on its way out before.
 * VOLTCAP_CUBE936=1: pictures in app/build/cube936 (CLOUD RENDER; covers out of app/build/realart where they are there).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h540dp-land-mdpi")
class CubeWindow936RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val pictures = System.getenv("VOLTCAP_CUBE936") != null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun nodes(): List<SemanticsNode> { val out = mutableListOf<SemanticsNode>()
        fun walk(s: SemanticsNode) { if (s.layoutInfo.isPlaced) { out += s; s.children.forEach(::walk) } }
        compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk); return out }
    private fun says(t: String) = nodes().any { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text == t } == true }
    private fun dialog() = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
    private fun shot(name: String) {
        if (!pictures) return
        java.io.FileOutputStream(File(File("build/cube936").apply { mkdirs() }, "$name.png")).use { o -> hardwareShot(dialog().window!!.decorView).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) }
    }
    private fun tap(x: Float, y: Float) {
        hardwareShot(dialog().window!!.decorView).recycle() // (the faces know where they are once drawn)
        val t = android.os.SystemClock.uptimeMillis()
        for (a in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_UP)) {
            val e = android.view.MotionEvent.obtain(t, t + 40, a, x, y, 0); compose.runOnUiThread { dialog().window!!.decorView.dispatchTouchEvent(e) }; e.recycle(); frames(2)
        }
    }
    @org.junit.After fun clean() { GameOrigin.key = null; GameOrigin.rect = null; GameOrigin.layer = null; RuntimeEnvironment.setFontScale(1f) }

    private fun open(title: String = "Chrono Trigger", console: String = "SNES", stem: String = "Chrono_Trigger", bare: Boolean = false, from: Rect? = null, layer: Boolean = false, onClose: () -> Unit = {}) {
        Features.warmUiStores()
        val g = Game(title, console, 1, SourceType.ROM, romPath = "/r/$stem.rom")
        val box = File("build/realart/box_$stem.png"); val sna = File("build/realart/sna_$stem.png")
        val art = if (box.exists()) mapOf(g.stableKey to GameArt(gridUrl = box.absolutePath, heroUrl = sna.absolutePath)) else emptyMap()
        val ach = (1..12).map { i -> com.shelf.launcher.data.RaAchievementDetail(i, "Achievement $i", "What you do to earn number $i", 5 + i, null, null, if (i % 3 == 0) "2026-11-01 10:00:00" else null, null, unlockPercent = 10f + i, displayOrder = i) }
        val meta = GameMetadata(title, "Three friends find a gate that leads through time. What they see at the other end of it sends them from the first people to the last day, to keep the world from ending.", 1995, 91, 34,
            listOf("Role-playing"), "Studio North", 14.0, 24.5, 41.0)
        val st = LauncherUiState(games = listOf(g), appearance = AppearanceSettings(homeLayout = HomeLayout.CUBE), art = art)
            .let { if (bare) it else it.copy(metadata = mapOf(g.stableKey to meta), raAchievementDetails = mapOf(g.stableKey to ach), playtime = mapOf(g.stableKey to 80_000_000L), lastPlayedAt = mapOf(g.stableKey to System.currentTimeMillis() - 86_400_000L)) }
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        if (from != null) { GameOrigin.key = g.stableKey; GameOrigin.rect = from }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            // (The home's own picture, as homeCardMark keeps it.)
            val snap = androidx.compose.ui.graphics.rememberGraphicsLayer()
            if (layer) androidx.compose.runtime.remember {
                snap.record(androidx.compose.ui.unit.Density(1f), androidx.compose.ui.unit.LayoutDirection.Ltr, androidx.compose.ui.unit.IntSize(from!!.width.toInt(), from.height.toInt())) {
                    drawRect(androidx.compose.ui.graphics.Color(0xFF3C9090)); drawCircle(androidx.compose.ui.graphics.Color(0xFFF0E6C8), size.width * 0.26f, center.copy(y = size.height * 0.4f))
                }
                GameOrigin.layer = snap
            }
            GameWindow(HomeLayout.CUBE, g, st, art, onClose = onClose, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, options = listOf(WinOption("Add to favorites") {}, WinOption("Game settings") {})) } }
    }
    private fun settle() { frames(40); repeat(8) { Thread.sleep(30); frames(3) }; frames(60) }

    @Test fun theFacesOpenTheirPages() {
        open(); settle(); shot("game")
        assertTrue(says("Chrono Trigger"))
        // The cube stands in the window's left part: its right side, its top, the small cube, its front (where cubeRoom puts them).
        val r = cubeRoom(960f - 44f, 540f - 28f - 32f, 1f); val x = 22f + r.cubeW / 2f; val y = 14f + r.cy; val h = r.half
        tap(x + h * 1.15f, y - h * 0.1f); frames(60); assertTrue("right side: achievements", says("ACHIEVEMENTS")); shot("achievements")
        tap(x - h * 0.1f, y - h * 1.15f); frames(60); assertTrue("top: details", says("DETAILS")); shot("details")
        tap(x + h * 0.92f, y + h * 1.34f); frames(60); assertTrue("small cube: options", says("OPTIONS")); shot("options")
        tap(x - h * 0.3f, y + h * 0.3f); frames(60); assertTrue("front: the game", !says("OPTIONS") && !says("DETAILS"))
    }

    @Test fun aGameWithNothingKnown() {
        open("A Quiet Little Game", "N64", "none", bare = true); settle(); shot("bare")
        assertTrue(says("A Quiet Little Game"))
    }

    @Test fun squareAndTallCovers() {
        open("Golden Sun", "GBA", "Golden_Sun"); settle(); shot("square")
        assertNotNull(nodes().firstOrNull { it.config.getOrNull(SemanticsActions.OnClick) != null })
    }

    /** The cover's whole trip: pictures of the opening and the closing, one every other frame. */
    @Test fun theCoverComesAndGoes() {
        open("Final Fantasy VII", "PS1", "Final_Fantasy_VII", from = Rect(630f, 150f, 795f, 380f), layer = true)
        for (i in 0 until 26) { frames(2); if (i < 2) Thread.sleep(60); shot("open_%02d".format(i)) }
        settle(); shot("open_end")
        compose.runOnUiThread { dialog().onBackPressed() }
        for (i in 0 until 14) { frames(2); if (dialog().isShowing) shot("close_%02d".format(i)) }
        assertEquals("the home's own picture is back", 0f, com.shelf.launcher.ui.MediaInspect.amount.floatValue, 0.001f)
    }

    /** Marked, but without the home's picture of it: nothing can fly, so the cover may not wait for a trip. */
    @Test fun withoutThePictureTheCoverComesWithTheCube() {
        val s = File("src/main/java/com/shelf/launcher/ui/WinSceneCube.kt").readText()
        assertTrue(s.contains("LocalSceneOrigin.current != null && LocalSceneOriginLayer.current != null"))
        open("Final Fantasy VII", "PS1", "Final_Fantasy_VII", from = Rect(630f, 150f, 795f, 380f)); frames(26); shot("nolayer")
    }
}
