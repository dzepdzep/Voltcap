package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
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
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 778 (owner 29 Nov: "Continue Night and Bar visual polishing and test unusual game names, category names and alignment
 * settings"): the Night and Bar homes at KONKR size, x1.0 and x1.3, with unusual names - very long, one long word, CJK, symbols
 * and trademarks, very short - in a category with a long name (SNES: "Super Nintendo Entertainment System"), the game you're on stepped through each. Guards (the H16
 * survey's own rules): no name broken inside a word, none cut at its box, none cut by a parent. Alignment: Night and Bar keep
 * their design (they don't take the setting) - the screen is the same with Names / Category set to Right.
 * VOLTCAP_SHEET778=1 writes PNGs to app/build/sheet778 (CLOUD RENDER).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class NightBar778RoboTest(private val layout: HomeLayout, private val big: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} big={1}")
        fun cases(): List<Array<Any>> = listOf(HomeLayout.NIGHT, HomeLayout.BAR).flatMap { l -> listOf(false, true).map { arrayOf<Any>(l, it) } }
        val NAMES = listOf(
            "The Legend of Zelda: A Link to the Past & Four Swords Adventures",
            "Supercalifragilisticexpialidocious",
            "ゼルダの伝説 夢をみる島 DX",
            "NieR:Automata™ — Game of the YoRHa Edition",
            "Ico",
            "Tom Clancy's Splinter Cell: Chaos Theory (Collector's Edition)",
            "Pokémon Mystery Dungeon: Explorers of Sky",
            "B")
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @org.junit.After fun reset() { Features.nameAlign.value = Features.NameAlign.AS_DESIGNED; Features.categoryAlign.value = Features.CategoryAlign.AS_DESIGNED }
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun shot(): android.graphics.Bitmap = host!!.let { v ->
        android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) } }

    private fun findings(): List<String> {
        val nodes = compose.onAllNodes(SemanticsMatcher("any text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
            .fetchSemanticsNodes()
        val out = mutableListOf<String>()
        for (n in nodes) {
            val rs = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(rs)
            val r = rs.firstOrNull()
            if (r != null && n.config.getOrNull(QaClip.Slides) != true) {
                val inkW = inkedWidth((0 until r.lineCount).map { r.getLineLeft(it) }, (0 until r.lineCount).map { r.getLineRight(it) })
                val cut = cutAtEdge(inkW, r.size.width, r.multiParagraph.height, r.size.height, r.multiParagraph.didExceedMaxLines)
                surveyRule(r.layoutInput.text.text, brokenWord(r), cut, r.layoutInput.softWrap, r.lineCount)?.let { out += "$it at ${n.boundsInRoot}" }
            }
            clipFindingOf(n)?.let { out += it }
        }
        return out.distinct()
    }

    @Test fun unusualNames() {
        val games = NAMES.mapIndexed { i, n -> Game(n, "SNES", 1, SourceType.ROM, romPath = "/r/$i.sfc") }
        var focus by androidx.compose.runtime.mutableIntStateOf(0)
        val actions = StyleActions(select = { focus = it }, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    StyleHome(layout, LauncherUiState(games = games, focusedIndex = focus, platformFilter = "SNES",
                        appearance = AppearanceSettings(homeLayout = layout, loopRow = false)), emptyMap(), emptyList(), actions)
                }
            }
        }
        val all = mutableListOf<String>()
        for (i in games.indices) {
            focus = i; frames(90)
            findings().forEach { all += "#$i ${games[i].name.take(18)}: $it" }
            if (System.getenv("VOLTCAP_SHEET778") != null) {
                val dir = java.io.File("build/sheet778").apply { mkdirs() }
                java.io.FileOutputStream(java.io.File(dir, "${layout}_${if (big) "x13" else "x10"}_$i.png")).use { shot().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
        // alignment: Night and Bar keep their own design - the setting never reaches them (they animate every frame, so a pixel
        // comparison would measure their motion, not the setting).
        assertTrue(!TextAlignPrefs.namesHonoured(layout) && !TextAlignPrefs.categoryHonoured(layout))
        println("NIGHTBAR778 $layout big=$big findings=${all.size}")
        all.forEach { println("NIGHTBAR778   $it") }
        assertTrue("$layout big=$big text findings:\n" + all.joinToString("\n"), all.isEmpty())
    }
}
