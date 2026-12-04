package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.FocusPosition
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.TitlePlacement
import org.junit.Assert.assertEquals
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

/** 774a: the alignment rules. Pure. */
class TextAlignPrefs774Test {
    @Test fun asDesignedKeepsEveryDesign() {
        for (d in HAlign.values()) {
            assertEquals(d, TextAlignPrefs.name(Features.NameAlign.AS_DESIGNED, d))
            assertEquals(d, TextAlignPrefs.category(Features.CategoryAlign.AS_DESIGNED, d, HAlign.END))
        }
    }
    @Test fun choicesWinOverTheDesign() {
        assertEquals(HAlign.START, TextAlignPrefs.name(Features.NameAlign.LEFT, HAlign.CENTER))
        assertEquals(HAlign.CENTER, TextAlignPrefs.name(Features.NameAlign.CENTER, HAlign.START))
        assertEquals(HAlign.END, TextAlignPrefs.name(Features.NameAlign.RIGHT, HAlign.START))
        assertEquals(HAlign.END, TextAlignPrefs.category(Features.CategoryAlign.RIGHT, HAlign.START, null))
    }
    @Test fun likeTheNamesFollowsTheNamesElseTheDesign() {
        assertEquals(HAlign.END, TextAlignPrefs.category(Features.CategoryAlign.MATCH_NAMES, HAlign.START, HAlign.END))
        assertEquals(HAlign.CENTER, TextAlignPrefs.category(Features.CategoryAlign.MATCH_NAMES, HAlign.CENTER, null))
    }
    @Test fun onlyTheLayoutsWithSuchAnAreaTakeIt() {
        assertTrue(TextAlignPrefs.namesHonoured(HomeLayout.CLASSIC))
        assertTrue(!TextAlignPrefs.namesHonoured(HomeLayout.TERMINAL))
        assertTrue(TextAlignPrefs.categoryHonoured(HomeLayout.TILES))
        assertTrue(!TextAlignPrefs.categoryHonoured(HomeLayout.NIGHT))
    }
    @Test fun theDefaultsAreAsDesigned() {
        // (owner: never silently change an existing user's look - both settings start As designed)
        assertEquals(Features.NameAlign.AS_DESIGNED, Features.nameAlign.default)
        assertEquals(Features.CategoryAlign.AS_DESIGNED, Features.categoryAlign.default)
    }
    @Test fun theHomeAndTheNameLineUseTheResolver() {
        fun src(n: String) = listOf("src/main/java/com/shelf/launcher/ui/$n", "app/src/main/java/com/shelf/launcher/ui/$n")
            .map { java.io.File(it) }.first { it.isFile }.readText()
        assertTrue(src("LauncherScreen.kt").contains("TextAlignPrefs.categoryNow(layout, categoryDesignAlign().toHAlign(), names)"))
        assertTrue(src("GameDock.kt").contains("align = TextAlignPrefs.classicNameNow(carousel, pinnedFirst,"))
    }
}

/**
 * 774a: the Voltcap row's name line and the category row as the home draws them (GameDock + PlatformFilterRow), KONKR size,
 * x1.0 / x1.3, every name choice x three category choices, Focus position Left and Middle: the name stands where it is asked
 * (left at the cards' edge / centred / right with the same gap), the pills likewise; nothing overlaps, nothing leaves the screen.
 * "As designed" draws exactly as before (left with Focus position Left, centred with Middle). PNGs: build/alignsheet/.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class AlignSheet774RoboTest(private val big: Boolean, private val focusCenter: Boolean) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "big={0} focusCenter={1}")
        fun cases(): List<Array<Any>> = listOf(false, true).flatMap { b -> listOf(false, true).map { f -> arrayOf<Any>(b, f) } }
    }

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @org.junit.After fun reset() { Features.nameAlign.value = Features.NameAlign.AS_DESIGNED; Features.categoryAlign.value = Features.CategoryAlign.AS_DESIGNED }

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private var hostView: android.view.View? = null
    private fun textOf(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
    private fun node(t: String): Rect = compose.onAllNodes(SemanticsMatcher(t) { textOf(it) == t }, useUnmergedTree = true).fetchSemanticsNodes()
        .firstOrNull()?.boundsInRoot ?: error("'$t' not drawn")

    @Test fun nameAndCategoryStandWhereAsked() {
        val games = listOf("Shadow of the Colossus", "Ico", "Okami").mapIndexed { i, n -> Game(n, "PS2", 1, SourceType.ROM, romPath = "/r/$i.iso") }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            hostView = androidx.compose.ui.platform.LocalView.current.rootView
            val d = androidx.compose.ui.platform.LocalDensity.current
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides (if (big) androidx.compose.ui.unit.Density(d.density * 1.15f, d.fontScale * 1.3f) else d)) {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = false, focusPosition = if (focusCenter) FocusPosition.CENTER else FocusPosition.LEFT),
                    LocalTitleOptions provides TitleOptions(placement = TitlePlacement.ABOVE, showLogos = false)) {
                    Column(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                        val names = TextAlignPrefs.classicNameNow(false, false, focusCenter)
                        val design = if (focusCenter) HAlign.CENTER else HAlign.START
                        PlatformFilterRow(platforms = listOf("PS2", "SNES"), selected = "PS2", special = null, order = emptyList(),
                            onSelect = {}, onSelectSpecial = {}, keys = listOf("ALL", "p:PS2", "p:SNES"),
                            align = TextAlignPrefs.categoryNow(HomeLayout.CLASSIC, design, names).horizontal())
                        GameDock(games = games, art = emptyMap(), focusedIndex = 0, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                            onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {},
                            artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                            recentUnlocks = emptyList(), onCycleBadgeMode = {})
                    }
                }
            } }
        }
        val combos = listOf(Features.NameAlign.AS_DESIGNED to Features.CategoryAlign.AS_DESIGNED,
            Features.NameAlign.LEFT to Features.CategoryAlign.MATCH_NAMES, Features.NameAlign.CENTER to Features.CategoryAlign.MATCH_NAMES,
            Features.NameAlign.RIGHT to Features.CategoryAlign.MATCH_NAMES, Features.NameAlign.RIGHT to Features.CategoryAlign.LEFT,
            Features.NameAlign.CENTER to Features.CategoryAlign.RIGHT)
        val problems = mutableListOf<String>()
        for ((n, c) in combos) {
            Features.nameAlign.value = n; Features.categoryAlign.value = c
            frames(90)
            runCatching {
                val v = hostView!!
                val bmp = android.graphics.Bitmap.createBitmap(v.width, v.height / 2, android.graphics.Bitmap.Config.ARGB_8888)
                v.draw(android.graphics.Canvas(bmp))
                val dir = java.io.File("build/alignsheet").apply { mkdirs() }
                java.io.FileOutputStream(java.io.File(dir, "x${if (big) 13 else 10}_${if (focusCenter) "mid" else "left"}_${n}_$c.png"))
                    .use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            }
            if (System.getenv("VOLTCAP_ALIGNPROBE") != null) compose.onAllNodes(SemanticsMatcher("t") { textOf(it).isNotEmpty() || it.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick) }, useUnmergedTree = true)
                .fetchSemanticsNodes().forEach { println("ALIGNPROBE '${textOf(it)}' click=${it.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)} ${it.boundsInRoot}") }
            val w = hostView!!.width.toFloat()
            val name = node("Shadow of the Colossus")
            // (the pills: the words above the name line - the row's cards are under it; a pill's word is its extent less its padding)
            val tappables = compose.onAllNodes(SemanticsMatcher("pill words") { textOf(it).isNotEmpty() },
                useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }.filter { it.bottom <= name.top + 1f && it.width > 1f }
            assertTrue("no pills drawn", tappables.isNotEmpty())
            val pills = Rect(tappables.minOf { it.left }, tappables.minOf { it.top }, tappables.maxOf { it.right }, tappables.maxOf { it.bottom })
            val tag = "x${if (big) 1.3 else 1.0} focus=${if (focusCenter) "middle" else "left"} names=$n category=$c"
            val wantName = TextAlignPrefs.name(n, if (focusCenter) HAlign.CENTER else HAlign.START)
            val wantCat = TextAlignPrefs.category(c, if (focusCenter) HAlign.CENTER else HAlign.START, wantName)
            fun at(r: Rect, a: HAlign, what: String) {
                val ok = when (a) {
                    HAlign.START -> r.left < w * 0.12f
                    HAlign.CENTER -> kotlin.math.abs(r.center.x - w / 2f) < w * 0.06f
                    HAlign.END -> r.right > w * 0.88f
                }
                if (!ok) problems += "$tag: $what at ${r.left.toInt()}..${r.right.toInt()} of $w, asked $a"
            }
            at(name, wantName, "name"); at(pills, wantCat, "pills")
            if (name.overlaps(pills)) problems += "$tag: name $name overlaps the pills $pills"
            if (name.left < 0f || name.right > w || pills.left < 0f || pills.right > w) problems += "$tag: off screen (name $name, pills $pills)"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}

/** 774a: Settings › Home › Name & logo › Alignment - both choices offered with every value, the live preview follows them. */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class AlignSettings774RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun reset() { Features.nameAlign.value = Features.NameAlign.AS_DESIGNED; Features.categoryAlign.value = Features.CategoryAlign.AS_DESIGNED }

    private fun texts() = compose.onAllNodes(SemanticsMatcher("t") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true)
        .fetchSemanticsNodes().map { n -> n.config.getOrNull(SemanticsProperties.Text)!!.joinToString(" ") { it.text } }
    private fun preview() = compose.onAllNodes(SemanticsMatcher("preview") {
        it.config.getOrNull(SemanticsProperties.ContentDescription)?.any { d -> d.startsWith("Preview:") } == true }).fetchSemanticsNodes()
        .first().config[SemanticsProperties.ContentDescription].first()

    @Test fun choicesAndLivePreview() {
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            androidx.compose.foundation.layout.Column { NameCategoryAlignment(com.shelf.launcher.data.AppearanceSettings(homeLayout = HomeLayout.CLASSIC)) } } }
        compose.waitForIdle()
        val shown = texts()
        for (l in listOf("Alignment", "Game & app names", "Category row", "As designed", "Left", "Centre", "Right", "Like the names"))
            assertTrue("'$l' not offered: $shown", shown.any { it.contains(l) })
        assertEquals("Preview: category row start, names start", preview())
        Features.nameAlign.value = Features.NameAlign.RIGHT; Features.categoryAlign.value = Features.CategoryAlign.MATCH_NAMES
        compose.waitForIdle()
        assertEquals("Preview: category row end, names end", preview())
        Features.categoryAlign.value = Features.CategoryAlign.CENTER
        compose.waitForIdle()
        assertEquals("Preview: category row center, names end", preview())
    }
}
