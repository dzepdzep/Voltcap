package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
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
import java.io.File
import java.time.Duration

/**
 * 822 (D542 - D544): WindowWordsSurvey682Test's rules on a 4:3 handheld (Retroid Pocket Nova, 640 x 480 dp) with the longest console name
 * ("Super Nintendo Entertainment System"; that survey's game is a PS2 one on 3:2) - no word broken inside itself, no text cut at its box or by
 * a parent, no key cut in half - on every layout's window: its first page, More and its own pages, x1.0 and x1.3. CLOUD RENDER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class LongConsole822RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun nodes(what: SemanticsMatcher, unmerged: Boolean) = compose.onAllNodes(what, useUnmergedTree = unmerged).fetchSemanticsNodes()

    /** [keys]: also the keys shown in part - the first page and More; a page's list may end in half a row, it scrolls. */
    private fun findings(keys: Boolean = false): List<String> {
        val text = SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }
        val out = mutableListOf<String>()
        nodes(text, true).forEach { n ->
            clipFindingOf(n)?.let { out += it }
            val l = mutableListOf<TextLayoutResult>().also { r -> n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r) }.firstOrNull() ?: return@forEach
            val inkW = inkedWidth((0 until l.lineCount).map { l.getLineLeft(it) }, (0 until l.lineCount).map { l.getLineRight(it) })
            val cut = cutAtEdge(inkW, l.size.width, l.multiParagraph.height, l.size.height, l.multiParagraph.didExceedMaxLines)
            surveyRule(l.layoutInput.text.text, brokenWord(l), cut, l.layoutInput.softWrap, l.lineCount)?.let { out += it }
        }
        // A key shown in part (its visible height less than its own, but not scrolled away whole).
        if (keys) nodes(SemanticsMatcher("key") { it.config.getOrNull(SemanticsActions.OnClick) != null }, false).forEach { n ->
            val seen = n.boundsInRoot.height
            if (seen > 2f && seen < n.size.height - 2f && n.size.height < 90) {
                val name = n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
                out += "key '$name' cut: ${seen.toInt()} of ${n.size.height} px"
            }
        }
        return out.distinct()
    }

    private fun sweep(scale: Float, layouts: List<HomeLayout>) {
        val g = Game("ActRaiser", "SNES", 1, SourceType.ROM, romPath = "/r/a.sfc")
        val state = LauncherUiState().copy(raProgress = mapOf(g.stableKey to RaGameProgress(NumPossibleAchievements = 120, NumAchieved = 0)),
            raAchievementDetails = mapOf(g.stableKey to pageSurveyAchievements()))
        val shown = mutableStateOf<HomeLayout?>(null)
        val bad = mutableListOf<String>()
        val before = com.shelf.launcher.data.Features.winScenes.state.value
        if (layouts.size > 1) CoverFlight.headRight = null // (a home another test showed)
        com.shelf.launcher.data.Features.winScenes.state.value = true
        val dir = File("build/longconsole822").apply { mkdirs() }
        try {
            TestHooks.scale.value = scale to (if (scale > 1f) 1.15f else 1f)
            compose.mainClock.autoAdvance = false
            compose.setContent { shown.value?.let { l -> key(l) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                GameWindow(l, g, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}, options = pageSurveyOptions()) } } } }
            for (l in layouts) {
                shown.value = l; frames(90)
                bad += findings(keys = true).map { "$l x$scale: $it" }
                if (System.getenv("VOLTCAP_LC822") != null) org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView?.let { v ->
                    val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888); v.draw(android.graphics.Canvas(b))
                    java.io.FileOutputStream(File(dir, "${l}_$scale.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                }
                if (winSceneFor(l) in MORE_SCENES) {
                    TestHooks.winMore.value = true; frames(50)
                    bad += findings(keys = true).map { "$l x$scale More: $it" }
                    TestHooks.winMore.value = null; frames(10)
                }
                for (p in listOf(WinPage.DETAILS, WinPage.OPTIONS) + (if (crossTrophiesOn(l)) emptyList() else listOf(WinPage.TROPHIES))) {
                    TestHooks.winPage.value = p; frames(50)
                    bad += findings().map { "$l x$scale $p: $it" }
                }
                TestHooks.winPage.value = WinPage.MAIN; frames(10); TestHooks.winPage.value = null
                shown.value = null; frames(15)
            }
        } finally {
            TestHooks.scale.value = null; TestHooks.winMore.value = null; TestHooks.winPage.value = null
            com.shelf.launcher.data.Features.winScenes.state.value = before
        }
        File(dir, "findings_${scale}_${layouts.first()}.txt").writeText(bad.joinToString("\n"))
        assertTrue(bad.joinToString("\n", prefix = "${bad.size}:\n"), bad.isEmpty())
    }

    private val all = HomeLayout.values().filter { it != HomeLayout.TV } // (the TV room's window needs the set: WindowWordsSurvey682Test)
    private val half = all.size / 2
    @Test fun normalA() = sweep(1f, all.take(half))
    @Test fun normalB() = sweep(1f, all.drop(half))
    @Test fun largeA() = sweep(1.3f, all.take(half))
    @Test fun largeB() = sweep(1.3f, all.drop(half))

    /** 834 (D606): Cover details beside a home title that reaches far to the right - the panel keeps room for whole words. */
    @Test fun coverDetailsBesideALongTitle() = try { CoverFlight.headRight = 600f; sweep(1.3f, listOf(HomeLayout.COVERDETAILS)) }
        finally { CoverFlight.headRight = null }
}
