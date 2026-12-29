package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 892 (D897, Flip 2): the game windows with the largest text (font 1.6, parts 1.5 on a Flip 2): no line cut at its upper or lower edge. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w569dp-h320dp-land-mdpi")
class LargeText892RoboTest(private val layout: HomeLayout) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases(): List<Array<Any?>> = HomeLayout.entries.map { arrayOf<Any?>(it) }
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun texts(): List<SemanticsNode> {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val out = mutableListOf<SemanticsNode>()
        // (only what is placed: a row a layout leaves out - WholeRows, "gives way" - stays in the tree at its parent's corner)
        fun walk(n: SemanticsNode) {
            if (!n.layoutInfo.isPlaced) return
            if (n.config.getOrNull(SemanticsProperties.Text) != null) out += n
            // (a node that clears its children's semantics - covered content, e.g. Blades' game blade under a page - is what
            // accessibility services see: nothing below it; the unmerged tree still lists it)
            if (n.config.isClearingSemantics) return
            n.children.forEach(::walk)
        }
        roots.forEach { r -> walk(r) }
        return out
    }

    private fun name(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    private fun layoutOf(n: SemanticsNode): TextLayoutResult? {
        val got = mutableListOf<TextLayoutResult>()
        val act = n.config.getOrNull(SemanticsActions.GetTextLayoutResult) ?: return null
        runCatching { act.action?.invoke(got) }
        return got.firstOrNull()
    }


    @Test fun noLineCutAcross() {
        RuntimeEnvironment.setFontScale(1.6f)
        val g = Game("Super Mario 64", "N64", 1, SourceType.ROM, romPath = "/r/p.z64")
        val meta = GameMetadata(null, null, 1997, null, null, listOf("Platformer", "Action"), "QA Studio North", null, null, null)
        val state = LauncherUiState().copy(metadata = mapOf(g.stableKey to meta), raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 10, NumAchieved = 4)))
        compose.mainClock.autoAdvance = false
        compose.setContent { GameWindow(layout, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) }
        frames(180)
        val cut = texts().filter { it.boundsInRoot.width > 0.5f && it.boundsInRoot.height > 0.5f }.mapNotNull { n ->
            val r = layoutOf(n) ?: return@mapNotNull null
            var p = n.parent; var scrolls = false
            while (p != null) { if (p.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null) scrolls = true; p = p.parent }
            if (!scrolls && (n.size.height - n.boundsInRoot.height > 3f || r.multiParagraph.height - r.size.height > 3f)) "'${name(n)}' text ${r.multiParagraph.height} box ${n.size.height} shown ${n.boundsInRoot.height}" else null
        }
        println("892 $layout cut $cut")
        val shot = System.getenv("VOLTCAP_SHOT892"); if (shot != null) java.io.FileOutputStream(java.io.File(java.io.File("build/large892").apply { mkdirs() }, "$layout.png")).use { o ->
            hardwareShot(org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) }
        org.junit.Assert.assertEquals(emptyList<String>(), cut)
    }
}
