package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 773a (owner 29 Nov: "fix the confirmed x1.3 Pocket classic / Pocket ribbon 'Full details' and 'Full list' key-row clipping -
 * the sizing issue, not the font"): on a window's own pages, every key's word is laid out INSIDE its key - all its lines within
 * the key's box (the key clips: a line laid out outside it is cut). Pocket classic, Pocket ribbon, Pocket (Quest) and a few
 * non-pixel windows as controls; Details and Achievements pages; KONKR size; x1.0 and x1.3.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class PageKeyWhole773aRoboTest(private val layout: HomeLayout, private val big: Boolean, private val page: WinPage) {
    companion object {
        val LAYOUTS = listOf(HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON, HomeLayout.POCKET, HomeLayout.CAMERA,
            HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.BAR, HomeLayout.NIGHT)
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} big={1} {2}")
        fun cases(): List<Array<Any>> = LAYOUTS.flatMap { l -> listOf(false, true).flatMap { b ->
            listOf(WinPage.DETAILS, WinPage.TROPHIES).map { p -> arrayOf<Any>(l, b, p) } } }
        val KEY_WORDS = setOf("Full details", "Full list", "FULL DETAILS", "FULL LIST")
        /** The pixel-font faces (volt_pixel, ascent 1 em) whose ink is checked too. */
        val PIXEL = setOf(HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON, HomeLayout.POCKET, HomeLayout.CAMERA)
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun textOf(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
    private fun layoutOf(n: SemanticsNode): TextLayoutResult? {
        val out = mutableListOf<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
        return out.firstOrNull()
    }

    @Test fun pageKeyWordsInsideTheirKeys() {
        val g = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso")
        val list = (1..12).map { i -> RaAchievementDetail(i, "Achievement $i", "Synthetic $i.", 5 + i, null, null, "2026-11-01 10:00:00", null, displayOrder = i) }
        val state = LauncherUiState().copy(raAchievementDetails = mapOf(g.stableKey to list),
            raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 12, NumAchieved = 12)))
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(layout, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
            frames(180)
            TestHooks.winPage.value = page
            frames(180)
            val tag = "$layout x${if (big) 1.3 else 1.0} $page"
            val words = compose.onAllNodes(SemanticsMatcher("key word") { textOf(it) in KEY_WORDS }, useUnmergedTree = true).fetchSemanticsNodes()
            org.junit.Assume.assumeTrue("$tag: no Full details / Full list key on this page", words.isNotEmpty())
            val problems = mutableListOf<String>()
            for (w in words) {
                val r = layoutOf(w) ?: continue
                // the key = the nearest clickable ancestor
                var k: SemanticsNode? = w.parent
                while (k != null && !k.config.contains(SemanticsActions.OnClick)) k = k.parent
                val key = k ?: continue
                val keyBox = key.boundsInRoot
                val textTop = w.boundsInRoot.top + r.getLineTop(0)
                val textBottom = w.boundsInRoot.top + r.getLineBottom(r.lineCount - 1)
                if (System.getenv("VOLTCAP_KEYPROBE") != null)
                    println("KEYPROBE $tag '${textOf(w)}' lines=${r.lineCount} text=[${"%.1f".format(textTop)}..${"%.1f".format(textBottom)}] key=[${keyBox.top}..${keyBox.bottom}] font=${r.layoutInput.style.fontSize} lh=${r.layoutInput.style.lineHeight}")
                if (textTop < keyBox.top - 0.5f || textBottom > keyBox.bottom + 0.5f)
                    problems += "'${textOf(w)}' ${r.lineCount} line(s) laid out ${"%.1f".format(textTop)}..${"%.1f".format(textBottom)} in a key ${keyBox.top}..${keyBox.bottom} - cut"
                // The pixel faces (volt_pixel: ascent = 1 em): the first line's ink top is baseline - font size; it must stand clear
                // of the key's top edge (x1.3 before 773a: flush - its top row of pixels merged into the key's border).
                if (layout in PIXEL) {
                    val fontPx = with(r.layoutInput.density) { r.layoutInput.style.fontSize.toPx() }
                    val inkTop = w.boundsInRoot.top + r.getLineBaseline(0) - fontPx
                    val inkBottom = w.boundsInRoot.top + r.getLineBaseline(r.lineCount - 1)
                    if (System.getenv("VOLTCAP_KEYPROBE") != null) println("KEYINK $tag ink=[${"%.1f".format(inkTop)}..${"%.1f".format(inkBottom)}] key=[${keyBox.top}..${keyBox.bottom}]")
                    if (inkTop < keyBox.top + 1.5f) problems += "'${textOf(w)}' ink top ${"%.1f".format(inkTop)} on / above the key's top edge ${keyBox.top}"
                    if (inkBottom > keyBox.bottom - 1.5f) problems += "'${textOf(w)}' baseline ${"%.1f".format(inkBottom)} on / below the key's bottom edge ${keyBox.bottom}"
                }
            }
            assertTrue("$tag:\n" + problems.joinToString("\n"), problems.isEmpty())
        } finally { TestHooks.scale.value = null; TestHooks.winPage.value = null }
    }
}

/**
 * 773b (cloud render x1.3): the Pocket faces' Achievements head - the order key beside the count had a sliver at x1.3 ("Order: Se"
 * slid in it). Its whole words show without sliding (beside the count where they fit, else on their own line), x1.0 and x1.3,
 * KONKR and RP Classic sizes. Fails on the 745a head (one Row, the key weight(1f, fill = false) after the count).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h540dp-land-xhdpi") // (RP Classic, as PageSheetRpcRoboTest; the KONKR subclass below)
internal open class PocketOrderKey773bRoboTest(private val layout: HomeLayout, private val big: Boolean) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} big={1}")
        fun cases(): List<Array<Any>> = listOf(HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON, HomeLayout.POCKET)
            .flatMap { l -> listOf(false, true).map { b -> arrayOf<Any>(l, b) } }
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun textOf(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()

    @Test fun orderKeyWordsWhole() {
        val g = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/s.iso")
        val list = (1..12).map { i -> RaAchievementDetail(i, "Achievement $i", "Synthetic $i.", 5 + i, null, null, if (i % 3 == 0) null else "2026-11-01 10:00:00", null, displayOrder = i) }
        val state = LauncherUiState().copy(raAchievementDetails = mapOf(g.stableKey to list),
            raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 12, NumAchieved = 8)))
        val before = com.shelf.launcher.data.Features.winTrophyOrder.value
        com.shelf.launcher.data.Features.winTrophyOrder.value = com.shelf.launcher.data.Features.TrophyOrder.SET
        TestHooks.scale.value = if (big) 1.3f to 1.15f else null
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(layout, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
            frames(180)
            TestHooks.winPage.value = WinPage.TROPHIES
            frames(180)
            val tag = "$layout x${if (big) 1.3 else 1.0} ${org.robolectric.RuntimeEnvironment.getQualifiers().substringBefore("-land")}"
            val keys = compose.onAllNodes(SemanticsMatcher("order key") { textOf(it).uppercase().startsWith("ORDER:") }, useUnmergedTree = true).fetchSemanticsNodes()
            assertTrue("$tag: no order key", keys.isNotEmpty())
            for (k in keys) assertTrue("$tag: the order key's words slide ('${textOf(k)}' ${k.boundsInRoot})", k.config.getOrNull(QaClip.Slides) != true)
        } finally {
            TestHooks.scale.value = null; TestHooks.winPage.value = null; com.shelf.launcher.data.Features.winTrophyOrder.value = before
        }
    }
}

@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class PocketOrderKey773bKonkrRoboTest(l: HomeLayout, b: Boolean) : PocketOrderKey773bRoboTest(l, b) {
    companion object { @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} big={1}") fun cases() = PocketOrderKey773bRoboTest.cases() }
}

/** 773b: the Pocket Achievements head's form. Pure. */
class PocketHeadForm773bTest {
    @Test fun ribbonPrefersTheFullCountThenTheShortOneThenTwoLines() {
        assertTrue(pocketHeadForm(true, 400, 150, 130, 10, 200, 90) == PocketHead.LINE)
        // (measured KONKR x1.3: room 351, key 255 / 216 at its minimum, counts 205 / 106)
        assertTrue(pocketHeadForm(true, 351, 255, 216, 12, 205, 106) == PocketHead.SHORT)
        assertTrue(pocketHeadForm(true, 300, 255, 216, 12, 205, 106) == PocketHead.STACKED)
    }
    @Test fun otherFacesKeepTheirLine() {
        assertTrue(pocketHeadForm(false, 100, 193, 160, 10, 200, 90) == PocketHead.LINE)
    }
}
