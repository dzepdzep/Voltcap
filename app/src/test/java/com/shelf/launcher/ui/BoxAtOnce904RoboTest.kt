package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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
import kotlin.math.abs

/** 904 (D829, Flip 2: "L2 back to All: 5 frames without a case"): a box seen before is full in the very first frame of its category. CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class BoxAtOnce904RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private fun frame() { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun shot(name: String): IntArray {
        val b = hardwareShot(host!!).copy(android.graphics.Bitmap.Config.ARGB_8888, false)
        if (System.getenv("VOLTCAP_SHOT904") != null) { java.io.File("build/box904").mkdirs(); java.io.File("build/box904/$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) } }
        return IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
    }
    /** The share of the picture that is clearly different, percent. */
    private fun differs(a: IntArray, b: IntArray): Float = 100f * a.indices.count { i -> val x = a[i]; val y = b[i]
        abs((x shr 16 and 255) - (y shr 16 and 255)) + abs((x shr 8 and 255) - (y shr 8 and 255)) + abs((x and 255) - (y and 255)) > 60 } / a.size

    @Test fun theBoxIsFullInTheFirstFrameOfACategorySeenBefore() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; BoxReady.warm.clear(); BoxReady.pieces.evictAll()
        val games = (0 until 34).map { i -> Game("Box Game %02d".format(i), if (i % 3 == 0) "SNES" else if (i % 3 == 1) "PS2" else "GBA", 1, SourceType.ROM, romPath = "/r/$i.bin") }
        val scans = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        var state by mutableStateOf(LauncherUiState(games = games, focusedIndex = 4, physicalMedia = scans, appearance = AppearanceSettings(homeLayout = HomeLayout.BOX)))
        val actions = StyleActions(select = { state = state.copy(focusedIndex = it) }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView; StyleHome(HomeLayout.BOX, state, emptyMap(), emptyList(), actions) }
        fun rest(of: List<Game>) {
            val until = System.nanoTime() + 30_000_000_000L; val keys = of.map { it.stableKey }
            while (keys.any { BoxReady.pieces.get(it) == null } && System.nanoTime() < until) { Thread.sleep(4); frame() }
            repeat(30) { frame() }
        }
        fun go(platform: String?, focus: Int) { CategorySlide.markChange(); state = state.copy(platformFilter = platform, focusedIndex = focus) }
        val shown = { state.visibleGames.filterIndexed { i, _ -> BoxNav.slotBox.getOrNull(i) == BoxNav.slotBox.getOrNull(state.focusedIndex) } }
        repeat(20) { frame() }; rest(shown()); shot("0_warm"); val all = shot("1_all")
        go("PS2", 0); repeat(20) { frame() }; rest(shown()); val ps2 = shot("2_ps2")
        assertTrue("the two boxes look different", differs(all, ps2) > 5f)
        go(null, 4); val steps = (1..8).map { frame(); differs(all, shot("3_back$it")) }
        println("BOX904 back to All, share that differs from the settled box, frame by frame: $steps")
        // (One frame of the test's clock is the new category's first picture.)
        assertTrue("an empty or half full box: $steps", steps.max() < 2f)
    }

    /** 952 (D1051): on a small 3:2 screen the box's label is one line along its top, both arrows beside it, and off the cases' names. */
    @Test @Config(qualifiers = "w640dp-h427dp-land-mdpi") fun theLabelStaysOffTheCases() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val games = (0 until 34).map { i -> Game("Box Game %02d".format(i), "SNES", 1, SourceType.ROM, romPath = "/r/$i.sfc") }
        val state = LauncherUiState(games = games, platformFilter = "SNES", appearance = AppearanceSettings(homeLayout = HomeLayout.BOX))
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { androidx.compose.foundation.layout.Box { StyleHome(HomeLayout.BOX, state, emptyMap(), emptyList(), actions) } }
        repeat(40) { frame() }
        val found = HashMap<String, androidx.compose.ui.geometry.Rect>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.Text) { null }?.forEach { if (n.layoutInfo.isPlaced) found[it.text] = n.boundsInRoot }
            n.children.forEach { walk(it) }
        }
        walk(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
        val label = found.entries.firstOrNull { "BOX 1 OF" in it.key } ?: error("no label: ${found.keys}")
        println("BOX952 label ${label.key} ${label.value}, arrows ${found["◀"]} ${found["▶"]}")
        assertTrue("the label reaches ${label.value.bottom} dp down", label.value.bottom <= 50f)
        for (a in listOf("◀", "▶")) assertTrue("no $a", (found[a]?.width ?: 0f) > 4f)
    }
}
