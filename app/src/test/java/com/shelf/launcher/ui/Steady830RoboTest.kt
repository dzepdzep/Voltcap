package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration
import kotlin.math.abs

/**
 * 830 (owner, 25 Dec: "I don't like stuff jumping around and in size"): what stands still on a home must stand still whichever game you
 * are on - a long name, a missing fact or a cover of another shape never moves or resizes a button, a label or the row. A review tool
 * (VOLTCAP_STEADY=ALL or layout names); it prints STEADYX lines:
 *  - MOVES: a label or button that is there for every game stands elsewhere (or has another size) for one of them;
 *  - TITLE: the selected game's name starts at another height, or is written in another size;
 *  - LATE: something moves when the facts or the cover of the game you are already on come in.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
open class Steady830RoboTest(private val layout: HomeLayout, private val on: Boolean) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun rows(): List<Array<Any>> = rowsOf(0)
        /** Every third layout, so three forks share the work ([Steady830bRoboTest], [Steady830cRoboTest]). */
        fun rowsOf(shard: Int): List<Array<Any>> {
            val want = System.getenv("VOLTCAP_STEADY").orEmpty().split(Regex("[ ,]+")).filter { it.isNotBlank() }
            val ls = HomeLayout.entries.filter { it != HomeLayout.TV && it != HomeLayout.GRID && (want == listOf("ALL") || it.name in want) }.filterIndexed { i, _ -> i % 3 == shard }
            return ls.map { arrayOf<Any>(it, true) }.ifEmpty { listOf(arrayOf<Any>(HomeLayout.CLASSIC, false)) }
        }
    }
    init { @Suppress("LeakingThis") if (!strict) {
        // (VOLTCAP_STEADY_AT="w960dp-h540dp-land-mdpi": another screen; VOLTCAP_STEADY_FONT=1.3: another text size)
        if (on) System.getenv("VOLTCAP_STEADY_AT")?.let { org.robolectric.RuntimeEnvironment.setQualifiers(it) }
        if (on) System.getenv("VOLTCAP_STEADY_FONT")?.toFloatOrNull()?.let { org.robolectric.RuntimeEnvironment.setFontScale(it) }
    } }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { org.junit.Assume.assumeTrue("review tool: VOLTCAP_STEADY only", on); Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @After fun reset() { GreenCoreNav.page = GreenCoreNav.Page.MENU }

    /** The part of it every test run does ([SteadyHomes830RoboTest]): a finding fails. */
    protected open val strict: Boolean get() = false
    /** Every game on another console: a long console name wraps the facts where a short one doesn't. */
    protected open val consolesDiffer: Boolean get() = false
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun settle() { if (strict) { frames(70); return }; frames(50); repeat(8) { Thread.sleep(30); frames(3) }; frames(30) }

    /** One label on the screen: where, and how large its letters are (0 = no text). */
    private data class Spot(val r: Rect, val size: Float)
    private fun spots(): Map<String, List<Spot>> {
        val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes()
        val screen = roots.map { it.boundsInRoot }.maxBy { it.width * it.height } // (a game window is a root of its own; the one under it is empty)
        val out = LinkedHashMap<String, MutableList<Spot>>()
        fun label(s: SemanticsNode): String? = s.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }
            ?: s.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ")
        fun deep(s: SemanticsNode): String? = label(s) ?: s.children.firstNotNullOfOrNull { deep(it) }
        fun walk(s: SemanticsNode) {
            if (!s.layoutInfo.isPlaced) return
            val b = Rect(s.positionInRoot.x, s.positionInRoot.y, s.positionInRoot.x + s.size.width, s.positionInRoot.y + s.size.height)
            if (b.width > 1f && b.height > 1f && b.overlaps(screen)) {
                label(s)?.takeIf { it.isNotBlank() }?.let { t ->
                    val res = mutableListOf<TextLayoutResult>()
                    s.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(res)
                    out.getOrPut(t) { mutableListOf() } += Spot(b, res.firstOrNull()?.layoutInput?.style?.fontSize?.value ?: 0f)
                }
                if (s.config.getOrNull(SemanticsActions.OnClick) != null) deep(s)?.let { out.getOrPut("[button] $it") { mutableListOf() } += Spot(b, 0f) }
            }
            s.children.forEach(::walk)
        }
        roots.forEach(::walk)
        return out
    }
    private fun Rect.s() = "%d,%d %dx%d".format(left.toInt(), top.toInt(), width.toInt(), height.toInt())
    private fun near(a: Rect, b: Rect) = abs(a.left - b.left) < 2f && abs(a.top - b.top) < 2f && abs(a.width - b.width) < 2f && abs(a.height - b.height) < 2f
    private fun save(n: String) {
        if (System.getenv("VOLTCAP_STEADY_SHOTS") == null) return
        File(File("build/steady830").apply { mkdirs() }, "${layout}_$n.png").outputStream().use { hardwareShot(org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }?.window?.decorView ?: host!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** WINLATE (VOLTCAP_STEADY_WIN): a game window that is open keeps its buttons where they are when the game's facts, badges and cover come in. */
    @Test fun window() {
        org.junit.Assume.assumeTrue("review tool: VOLTCAP_STEADY_WIN only", strict || System.getenv("VOLTCAP_STEADY_WIN") != null)
        val g = Game("Castlevania: Dracula X", "SNES", 1, SourceType.ROM, romPath = "/r/4.sfc")
        val pic = File("build/realart/box_Sonic_The_Hedgehog_2.png").takeIf { it.exists() }?.absolutePath
        val bare = LauncherUiState(games = listOf(g), physicalMedia = mapOf(g.stableKey to emptyList()),
            metadataLoading = setOf(g.stableKey), raAchievementDetailsLoading = setOf(g.stableKey))
        val meta = GameMetadata(g.name, "A long account of what happens in this game, over and over, until it no longer fits in the lines of a small handheld's screen. ".repeat(3).trim(),
            1995, 90, 10, listOf("Action", "Platformer"), "Konami", 5.0, 10.0, 20.0, publisher = "Konami")
        val list = (1..12).map { com.shelf.launcher.data.RaAchievementDetail(it, "Achievement number $it", "What it is for.", 5, null, null, if (it % 3 == 0) null else "2026-11-01 10:00:00", null, unlockPercent = 10f, displayOrder = it) }
        val steps = listOf("nothing found" to bare.copy(metadataLoading = emptySet()), "facts" to bare.copy(metadataLoading = emptySet(), metadata = mapOf(g.stableKey to meta)),
            "achievements" to bare.copy(metadataLoading = emptySet(), raAchievementDetailsLoading = emptySet(), metadata = mapOf(g.stableKey to meta), raAchievementDetails = mapOf(g.stableKey to list), raProgress = mapOf(g.stableKey to RaGameProgress(12, 100, 8, 60))))
        var state by mutableStateOf(bare)
        var art by mutableStateOf<Map<String, GameArt>>(emptyMap())
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { GameWindow(layout, g, state, art, onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } }
        frames(180)
        val found = mutableListOf<String>()
        var a = spots(); save("w0")
        org.junit.Assert.assertTrue("$layout: the window shows nothing", a.size > 3)
        for ((k, what) in (steps.map { it.first } + "cover").withIndex()) {
            if (k < steps.size) state = steps[k].second else art = mapOf(g.stableKey to GameArt(gridUrl = pic, heroUrl = pic?.replace("box_", "sna_")))
            settle(); val b = spots(); save("w${k + 1}")
            for ((l, v) in a) { val w = b[l] ?: continue; if (v.size == 1 && w.size == 1 && !near(v[0].r, w[0].r)) found += "WINLATE $what '$l': ${v[0].r.s()} -> ${w[0].r.s()}" }
            a = b
        }
        if (strict) org.junit.Assert.assertEquals("$layout: a button of the open window moves when the game's facts come in", "",
            found.filter { "[button]" in it && "WINLATE cover" !in it && "Save sync is not" !in it }.joinToString("\n"))
        println("STEADY $layout found=${found.size}" + found.distinct().take(24).joinToString("") { "\n   STEADYX $layout | $it" })
    }

    @Test fun review() {
        org.junit.Assume.assumeTrue(strict || System.getenv("VOLTCAP_STEADY_WIN") == null)
        if (layout == HomeLayout.GREENCORE) GreenCoreNav.page = GreenCoreNav.Page.GAMES
        // (one console, so its own name and look stay out of it: name length, facts and the cover's shape are what differs)
        // (VOLTCAP_STEADY_MIXED: every game on another console - long and short names of those too)
        val mixed = consolesDiffer || !strict && System.getenv("VOLTCAP_STEADY_MIXED") != null
        val consoles = listOf("SNES", "PC", "Genesis", "GBA", "PS1", "WonderSwanColor", "N64")
        val names = listOf("Contra", "Super Mario World", "The Legend of Zelda: A Link to the Past and Four Swords", "Axelay", "Castlevania: Dracula X", "Donkey Kong Country 3: Dixie Kong's Double Trouble!", "F-Zero")
        val games = names.mapIndexed { i, n -> Game(n, if (mixed) consoles[i] else "SNES", 1, SourceType.ROM, romPath = "/r/$i.sfc") }
        val pics = listOf("box_Super_Mario_World", "box_Golden_Sun", "box_Chrono_Trigger", "box_Metal_Gear_Solid", "box_Sonic_The_Hedgehog_2", "box_Super_Mario_64", "box_Advance_Wars")
        fun file(n: String) = File("build/realart/$n.png").takeIf { !strict && it.exists() }?.absolutePath
        val art = games.mapIndexed { i, g -> g.stableKey to GameArt(gridUrl = file(pics[i]), heroUrl = file(pics[i].replace("box_", "sna_"))) }.toMap()
        fun meta(i: Int) = GameMetadata(names[i], if (i % 2 == 0) "A short line." else "A long account of what happens in this game, over and over, until it no longer fits in two or three lines of a small handheld's screen, however small it is written.",
            1990 + i, 90, 10, if (i % 2 == 0) listOf("Action") else listOf("Role-playing", "Adventure", "Platformer"), "Nintendo EAD", 5.0, 10.0, 20.0, publisher = "Nintendo")
        // (games 0, 1, 2, 5 have everything; 3 and 6 nothing; 4 only achievements)
        val full = listOf(0, 1, 2, 5)
        val scans = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        fun facts(st: LauncherUiState, have: List<Int>) = st.copy(
            metadata = have.associate { games[it].stableKey to meta(it) }, playtime = have.associate { games[it].stableKey to 3_600_000L * (it + 1) },
            lastPlayedAt = have.associate { games[it].stableKey to System.currentTimeMillis() - 86_400_000L * (it + 1) },
            raProgress = (have + 4).associate { games[it].stableKey to RaGameProgress(40, 400, 10 + it, 100) })
        var pictures by mutableStateOf(art)
        var state by mutableStateOf(facts(LauncherUiState(games = games, focusedIndex = 0, physicalMedia = scans, screenshots = games.associate { g -> g.stableKey to listOfNotNull(art[g.stableKey]?.heroUrl) },
            appearance = AppearanceSettings(homeLayout = layout)), full))
        val vis = state.visibleGames
        val at = { i: Int -> vis.indexOfFirst { it.stableKey == games[i].stableKey } }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val fg = state.visibleGames.getOrNull(state.focusedIndex)
            Box(Modifier.fillMaxSize()) {
                when (layout) {
                    HomeLayout.CLASSIC -> CompositionLocalProvider(LocalCardLook provides CardLook()) {
                        GameDock(games = state.visibleGames, art = pictures, focusedIndex = state.focusedIndex, lastPlayedAt = state.lastPlayedAt, raProgress = state.raProgress,
                            onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {}, artOverrides = emptyMap(),
                            badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {},
                            loopTick = 0, loopStep = 0, screenshots = state.screenshots)
                    }
                    HomeLayout.HERO -> HeroCarouselLayer(games = state.visibleGames, focused = state.focusedIndex, page = 0, coverFor = { pictures[it.stableKey]?.gridUrl },
                        info = fg?.let { g -> val m = state.metadata[g.stableKey]; val p = state.raProgress[g.stableKey]
                            HeroInfo(g, g.name, null, com.shelf.launcher.data.ConsoleNames.label(g.platform), state.playtime[g.stableKey] ?: 0L, state.lastPlayedAt[g.stableKey],
                                m?.summary, listOfNotNull(m?.releaseYear?.toString(), m?.developer), emptyList(), p?.NumAchieved ?: 0, p?.NumPossibleAchievements ?: 0, emptySet(), emptyList(), null, 0, null) },
                        categoryLabel = "All", onSelect = {}, onOpen = {}, onPage = {}, onOpenAchievements = {}, onOpenScreenshot = { _, _ -> }, onOpenGuide = {}, onLoadMedia = {})
                    HomeLayout.TILES -> TileHomeRow(games = state.visibleGames, art = pictures, artOverrides = emptyMap(), focusedIndex = state.focusedIndex, raProgress = state.raProgress,
                        favorites = emptySet(), cardArtType = state.appearance.cardArtFor(), cardSize = state.appearance.cardSize, dimmed = false, onFocus = {}, onOpen = {}, screenshots = state.screenshots)
                    else -> StyleHome(layout, state, pictures, emptyList(), actions)
                }
            }
        }
        settle(); settle()
        val found = mutableListOf<String>()
        val seen = LinkedHashMap<Int, Map<String, List<Spot>>>()
        for (i in games.indices) { state = state.copy(focusedIndex = at(i)); settle(); seen[i] = spots(); save("g$i") }
        fun title(i: Int, m: Map<String, List<Spot>>) = m.entries.filter { !it.key.startsWith("[button]") && it.key.equals(names[i], true) }.flatMap { it.value }.filter { it.size > 0f }.maxByOrNull { it.size }
        // MOVES: labels standing there once for every game that aren't a game's name
        // (a name written with places to break in it is a name; a console's word on a coverless card belongs to the card)
        fun plain(t: String) = t.filter { it.isLetterOrDigit() }
        fun aCount(k: String) = strict && k.none { it.isLetter() } // ("· 3" beside a row's name: another row may have that count next)
        val always = seen.getValue(0).keys.filter { k -> !aCount(k) && names.none { plain(k).contains(plain(it), true) || k.length > 5 && it.startsWith(k, true) } && !(strict && k == "SNES") && seen.values.all { it[k]?.size == 1 } }
        for (k in always) {
            val base = seen.getValue(0).getValue(k)[0]
            val off = seen.filter { !near(it.value.getValue(k)[0].r, base.r) || abs(it.value.getValue(k)[0].size - base.size) > 0.3f }
            if (off.isNotEmpty()) found += "MOVES '$k': 0=${base.r.s()} " + off.entries.joinToString(" ") { "${it.key}=${it.value.getValue(k)[0].let { s -> s.r.s() + if (abs(s.size - base.size) > 0.3f) " @%.1f".format(s.size) else "" }}" }
        }
        val titles = seen.mapValues { title(it.key, it.value) }
        if (titles.values.any { it != null }) {
            val t = titles.mapNotNull { (i, s) -> s?.let { i to it } }
            if (t.maxOf { it.second.r.top } - t.minOf { it.second.r.top } > 2f || t.maxOf { it.second.size } - t.minOf { it.second.size } > 0.6f)
                found += "TITLE " + t.joinToString(" ") { "${it.first}=y%d h%d @%.1f".format(it.second.r.top.toInt(), it.second.r.height.toInt(), it.second.size) }
        }
        // LATE: on game 1 without facts, then with; then without its cover, then with
        fun late(what: String, before: () -> Unit, after: () -> Unit) {
            before(); settle(); val a = spots(); save("${what}0"); after(); settle(); val b = spots(); save("${what}1")
            // (another game's card: the step also puts games into "Continue playing", and that row makes room for them)
            for ((k, v) in a) { val w = b[k] ?: continue; if (aCount(k)) continue; if (strict && names.withIndex().any { (n, name) -> n != 1 && plain(k).contains(plain(name), true) }) continue; if (v.size == 1 && w.size == 1 && (!near(v[0].r, w[0].r) || abs(v[0].size - w[0].size) > 0.3f)) found += "LATE $what '$k': ${v[0].r.s()} -> ${w[0].r.s()}" }
        }
        state = state.copy(focusedIndex = at(1)); settle()
        late("facts", { state = facts(state, listOf(0, 2, 5)).let { s -> s.copy(raProgress = s.raProgress) } }, { state = facts(state, full) })
        late("cover", { pictures = art - games[1].stableKey }, { pictures = art })
        if (strict) org.junit.Assert.assertEquals("$layout: something moves from game to game", "", found.filter { it.startsWith("MOVES") || it.startsWith("LATE facts") }.joinToString("\n"))
        println("STEADY $layout found=${found.size}" + found.distinct().take(24).joinToString("") { "\n   STEADYX $layout | $it" })
    }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class Steady830bRoboTest(layout: HomeLayout, on: Boolean) : Steady830RoboTest(layout, on) {
    companion object { @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}") fun rows(): List<Array<Any>> = Steady830RoboTest.rowsOf(1) }
}

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class Steady830cRoboTest(layout: HomeLayout, on: Boolean) : Steady830RoboTest(layout, on) {
    companion object { @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}") fun rows(): List<Array<Any>> = Steady830RoboTest.rowsOf(2) }
}

/** The homes that jumped (D583), in every test run: no button, label or fact moves with the game, or when its facts come in. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
class SteadyHomes830RoboTest(layout: HomeLayout) : Steady830RoboTest(layout, true) {
    override val strict get() = true
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun rows(): List<Array<Any>> = listOf(HomeLayout.BAR, HomeLayout.LIBRARY, HomeLayout.STORAGE, HomeLayout.GREENCORE, HomeLayout.CINEMA, HomeLayout.ARCADE,
            HomeLayout.ARTLIB, HomeLayout.CUBE, HomeLayout.COVERDETAILS).map { arrayOf<Any>(it) }
    }
}

/** 832 (D594, found on the Flip 2): the same at a 16:9 handheld's size, every game on another console. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
class SteadyWide832RoboTest(layout: HomeLayout) : Steady830RoboTest(layout, true) {
    override val strict get() = true
    override val consolesDiffer get() = true
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun rows(): List<Array<Any>> = listOf(HomeLayout.ARCTIC, HomeLayout.ARTLIB).map { arrayOf<Any>(it) }
    }
}
