package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.NowPlaying
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
 * 838 (owner: "One launcher, two screens ... meaningful lower-screen experiences for ALL existing layouts ... real data and
 * functional controls"): the lower screen's companions (LowerCompanions.kt) and the three modes.
 *
 * For every layout that has one, at the AYN Thor's lower screen (553 x 482 dp) and a low 16:9 one, at x1.0 and the largest
 * text: the game's name is there, every key is whole on the screen, at least 24 dp to the finger (R26) and overlaps no other,
 * Play, the category keys and the Dashboard key are there; again with every part switched on and music playing (the least
 * room there is). The keys of each companion (sixteen in 838, seven more in 840) do what they say. The modes and your picks resolve as documented.
 *
 * VOLTCAP_COMPANION=1 (or a list of layouts) also writes the pictures to app/build/companion838/ - CLOUD RENDER (Robolectric),
 * not a second screen and not hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class Companion838RoboTest {
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private val pictures = System.getenv("VOLTCAP_COMPANION")
    private val two = System.getenv("VOLTCAP_LOWER_TWO") != null
    /** (942) VOLTCAP_LOWER_NAME=<a long name>: Golden Sun under another name, its pictures kept. */
    private val other = System.getenv("VOLTCAP_LOWER_NAME")?.takeIf { it.isNotBlank() }
    private val star = other ?: System.getenv("VOLTCAP_LOWER_GAME")?.takeIf { it.isNotBlank() } ?: "Golden Sun"
    private val artDir = File("build/realart")
    private val lib = listOf(
        Triple("Chrono Trigger", "SNES", "Chrono_Trigger"), Triple("Super Metroid", "SNES", "Super_Metroid"),
        Triple("Super Mario World", "SNES", "Super_Mario_World"), Triple("Metroid Fusion", "GBA", "Metroid_Fusion"),
        Triple("Golden Sun", "GBA", "Golden_Sun"), Triple("Advance Wars", "GBA", "Advance_Wars"),
        Triple("The Legend of Zelda: The Minish Cap", "GBA", "Legend_of_Zelda_The_-_The_Minish_Cap"),
        Triple("Castlevania: Symphony of the Night", "PS1", "Castlevania_-_Symphony_of_the_Night"),
        Triple("Final Fantasy VII", "PS1", "Final_Fantasy_VII"), Triple("Metal Gear Solid", "PS1", "Metal_Gear_Solid"),
        Triple("Super Mario 64", "N64", "Super_Mario_64"), Triple("Sonic the Hedgehog 2", "Genesis", "Sonic_The_Hedgehog_2")
    )
    private val games = lib.mapIndexed { i, (n, p, _) -> Game(if (other != null && n == "Golden Sun") other else n, p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
    private val sorted = games.sortedBy { it.name.lowercase() }
    private fun f(kind: String, stem: String) = File(artDir, "${kind}_$stem.png").absolutePath
    private val art = if (File(artDir, "box_Chrono_Trigger.png").exists())
        games.indices.associate { i -> games[i].stableKey to GameArt(gridUrl = f("box", lib[i].third), heroUrl = f("sna", lib[i].third)) } else emptyMap()

    private class Shot(val layout: HomeLayout, val w: Dp, val h: Dp, val font: Float, val focus: String, val name: String, val music: Boolean = false, val new: Boolean = false, val bare: Boolean = false)
    private var shot by mutableStateOf<Shot?>(null)
    private var host: android.view.View? = null
    private var playWord = ""
    private val log = ArrayList<String>()

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    /** What [Scene] last put on the screen. */
    private var drawn: Shot? = null
    /**
     * 938: the page asked for is on the screen. (A page with the play calendar reads it in the background; the test clock lets that read end on its
     * own thread, in the middle of the next page's change, and that page then came later than the twelve frames - by chance, with other tests beside it.)
     */
    private fun arrived() {
        repeat(100) { if (drawn !== shot) { Thread.sleep(10); frames(2) } }
        assertTrue("${shot?.name} never came", drawn === shot)
    }
    private fun settleLoads() { frames(30); repeat(10) { Thread.sleep(40); frames(3) }; frames(20) }

    @org.junit.Before fun warm() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        HomeScans.map = games.associate { it.stableKey to emptyList() }
    }
    @org.junit.After fun putBack() {
        TwinScreens.dashboard = false; SecondPad.leave(); SecondScreenShown.value = false; Features.secondOwnHalf.value = true
        Features.secondModeSaved.value = ""; Features.secondPerLayout.value = ""; Features.secondParts.value = emptySet()
    }

    private val day = 86_400_000L
    private fun key(name: String) = sorted.first { it.name == (if (other != null && name == "Golden Sun") other else name) }.stableKey
    private fun state(s: Shot): LauncherUiState {
        val fg = sorted.first { it.name == s.focus }
        val now = System.currentTimeMillis()
        val ach = (1..12).map { i ->
            RaAchievementDetail(i, "Achievement $i", "What you do to earn number $i", 5 * i, null, null, if (i <= 8) "2026-11-01 10:00:00" else null, null, unlockPercent = 100f - i * 7f, displayOrder = i)
        }
        val meta = GameMetadata(
            fg.name, "An adventure across a wide world. Gather your party, learn what happened long ago and stop it from happening again. " +
                "Every town has its own story, every dungeon its own trick, and the road between them is never as short as it looks on the map.",
            2001, 91, 34, listOf("Role-playing", "Adventure"), "Studio North", 14.0, 24.5, 41.0, metacritic = 88, publisher = "Harbor Games"
        )
        val full = LauncherUiState(
            games = games, focusedIndex = sorted.indexOf(fg), appearance = AppearanceSettings(homeLayout = s.layout), art = art,
            playtime = mapOf(fg.stableKey to 12_000_000L, key("Chrono Trigger") to 80_000_000L, key("Super Metroid") to 30_000_000L, key("Advance Wars") to 4_000_000L),
            lastPlayedAt = mapOf(fg.stableKey to now - 5 * day, key("Chrono Trigger") to now - 40 * day, key("Super Metroid") to now - day, key("Advance Wars") to now - 300 * day),
            screenshots = if (art.isEmpty()) emptyMap() else mapOf(fg.stableKey to (listOf(lib[games.indexOf(fg)].third) + lib.map { it.third }.filter { it != lib[games.indexOf(fg)].third }.take(3)).map { f("sna", it) }),
            raAchievementDetails = mapOf(fg.stableKey to ach), favorites = setOf(sorted[1].stableKey, key("Chrono Trigger")), metadata = mapOf(fg.stableKey to meta),
            nowPlaying = if (s.music) NowPlaying("A long song title that goes on for a while", "The Band", "com.example.music", true, album = "The Album", durationMs = 225_000L, positionMs = 60_000L) else null
        )
        // (849: a library nobody has played in yet, a game without achievements)
        if (s.bare) return full.copy(playtime = full.playtime - fg.stableKey, lastPlayedAt = full.lastPlayedAt - fg.stableKey, raAchievementDetails = emptyMap(), metadata = emptyMap(), screenshots = emptyMap(),
            art = art.mapValues { (k, a) -> if (k == fg.stableKey) a.copy(heroUrl = null) else a })
        // (939: VOLTCAP_LOWER_TWO: a library of two games - pictures only)
        if (two) { val own = listOf(fg, sorted.first { it.name == "Chrono Trigger" }).sortedBy { it.name.lowercase() }
            return full.copy(games = own, focusedIndex = own.indexOf(fg), favorites = emptySet(), playtime = full.playtime.filterKeys { k -> own.any { it.stableKey == k } }, lastPlayedAt = full.lastPlayedAt.filterKeys { k -> own.any { it.stableKey == k } }) }
        return if (!s.new) full else full.copy(playtime = emptyMap(), lastPlayedAt = emptyMap(), raAchievementDetails = emptyMap(), favorites = emptySet())
    }

    private fun actions() = StyleActions(
        select = { log += "select $it" }, open = { log += "open" }, play = { log += "play ${it.name}" }, category = { log += "category $it" },
        achievements = { log += "achievements ${it.name}" }, favorite = { log += "favorite ${it.name}" }, needPhysical = {}, needMedia = {},
        mediaPlayPause = { log += "playpause" }, mediaNext = { log += "next song" }, mediaPrevious = { log += "previous song" },
        options = { log += "options ${it.name}" }, sync = { log += "sync ${it.name}" }, profile = { log += "profile" }, settings = { log += "settings" },
        notifications = { log += "notifications" }, cloud = { log += "cloud" }, quickMenu = { log += "quick" }, stats = { log += "stats" },
        achievementsHub = { log += "hub" }, sort = { log += "sort" }, search = { log += "search" },
        manual = { log += "manual ${it.name}" }, music = { log += "music" }, vault = { log += "vault" }
    )

    @androidx.compose.runtime.Composable
    private fun Scene(s: Shot) {
        host = androidx.compose.ui.platform.LocalView.current.rootView
        androidx.compose.runtime.SideEffect { drawn = s }
        val d0 = androidx.compose.ui.platform.LocalDensity.current
        val dens = androidx.compose.ui.unit.Density(d0.density, d0.fontScale * s.font)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(s.w, s.h)) {
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides dens, LocalOnSecondScreen provides true) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
                    androidx.compose.runtime.key(s.name) {
                        val st = state(s)
                        val vis = st.visibleGames
                        val stops = listOf(StyleStop(null, null, "All", null), StyleStop(null, "SNES", "Super Nintendo", null), StyleStop(null, "GBA", "Game Boy Advance", null))
                        playWord = lowerLookFor(s.layout, resumed = false).play
                        LowerHalfScreen(StyleCtx(st, vis, st.focusedIndex, st.art, emptyList(), actions(), st.appearance.cardArtFor(s.layout), true, stops, 0, "All"))
                    }
                }
            }
        } }
    }

    private fun words(n: SemanticsNode) = (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() + " " +
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()).trim()
    private fun described(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()
    private fun buttons(): List<SemanticsNode> = compose.onAllNodes(SemanticsMatcher("button") { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)
    /** Everything the screen says, in small letters (some looks write in capitals). */
    private fun texts(): String = compose.onAllNodes(SemanticsMatcher("text") { words(it).isNotEmpty() }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString(" | ") { words(it) }.lowercase()
    private fun tap(label: String) {
        val nodes = compose.onAllNodes(SemanticsMatcher(label) { it.config.getOrNull(SemanticsProperties.Role) == Role.Button &&
            it.config.getOrNull(SemanticsProperties.ContentDescription)?.any { d -> d.equals(label, ignoreCase = true) } == true }, useUnmergedTree = true)
        assertTrue("no key '$label' in: ${buttons().joinToString { described(it) }}", nodes.fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty())
        nodes[0].performTouchInput { click() }
        frames(6)
    }

    private fun save(s: Shot) {
        val dir = File("build/companion838").apply { mkdirs() }
        val v = host!!
        val full = hardwareShot(v)
        val d = v.resources.displayMetrics.density
        val b = android.graphics.Bitmap.createBitmap(full, 0, 0, (s.w.value * d).toInt().coerceAtMost(full.width), (s.h.value * d).toInt().coerceAtMost(full.height))
        java.io.FileOutputStream(File(dir, "${s.name}.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val halves = HomeLayout.entries.filter { it.lowerKind != null }
    private val sizes = listOf(Triple(553.dp, 482.dp, "thor"), Triple(640.dp, 360.dp, "wide"))

    /** What is wrong with the lower screen as it stands now ([where] names it in the message). */
    private fun faults(where: String, w: Dp, h: Dp, name: String): List<String> {
        val bad = ArrayList<String>()
        // 844 (owner: "i dont want the 2nd screen to be the same stuff as on the main screen"): the game's name, "3 / 12", the clock and the
        // battery stand on the main screen; the name is only here as a row or a card you can go to
        for (n in compose.onAllNodes(SemanticsMatcher("text") { it.config.getOrNull(SemanticsProperties.Text) != null }, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)) {
            val t = n.config[SemanticsProperties.Text].joinToString(" ") { it.text }.trim()
            val inKey = generateSequence(n) { it.parent }.any { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }
            // (a case or a cartridge whose cover isn't there has the name printed on its front: that is its picture)
            val onThing = generateSequence(n) { it.parent }.any { it.config.getOrNull(SemanticsProperties.TestTag) == LOWER_INSIDE }
            if (!inKey && !onThing && t.equals(name, ignoreCase = true)) bad += "$where: the game's name once more"
            if (Regex("""\d+ / \d+|\d+ ?%|\d{1,2}:\d{2} [AP]M""").containsMatchIn(t)) bad += "$where: '$t' is on the main screen already"
        }
        val bs = buttons()
        val screen = Rect(0f, 0f, w.value, h.value)
        val rects = bs.map { words(it) to it.boundsInRoot }
        for ((key, r) in rects) {
            if (r.left < -0.5f || r.top < -0.5f || r.right > screen.right + 0.5f || r.bottom > screen.bottom + 0.5f) bad += "$where: '$key' is off the screen $r"
            if (r.width < 24f || r.height < 24f) bad += "$where: '$key' is too small to touch (${r.width} x ${r.height})"
        }
        for (i in rects.indices) for (j in i + 1 until rects.size) {
            val a = rects[i].second; val b = rects[j].second
            val ow = minOf(a.right, b.right) - maxOf(a.left, b.left); val oh = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
            if (ow > 1f && oh > 1f) bad += "$where: '${rects[i].first}' and '${rects[j].first}' overlap"
        }
        for (key in listOf(playWord, "Next category", "Previous category", "Dashboard"))
            if (bs.none { described(it).equals(key, ignoreCase = true) }) bad += "$where: no $key key"
        return bad
    }

    @Test fun everyLayoutHasACompanionOfItsOwnKind() {
        // every layout with a lower half has one; the two-screen layouts and Layout Studio keep their own lower screen
        for (l in HomeLayout.entries) assertEquals("$l", l.lowerKind != null, l.companion != null)
        assertEquals(47, halves.size)
        assertEquals("every companion is somebody's", LowerCompanion.entries.toSet(), halves.mapNotNull { it.companion }.toSet())
        // the owner's own examples
        assertEquals(LowerCompanion.REMOTE, HomeLayout.TV.companion); assertEquals(LowerCompanion.CASE, HomeLayout.SHELF.companion)
        assertEquals(LowerCompanion.DRIVE, HomeLayout.DISCS.companion); assertEquals(LowerCompanion.DECK, HomeLayout.ARCADE.companion)
        assertEquals(LowerCompanion.VAULT, HomeLayout.MEMCARD.companion); assertEquals(LowerCompanion.PAGES, HomeLayout.MAGAZINE.companion)
        assertEquals(LowerCompanion.MEDIA, HomeLayout.CINEMA.companion); assertEquals(LowerCompanion.HISTORY, HomeLayout.TIMELINE.companion)
        assertEquals(LowerCompanion.WIDGETS, HomeLayout.LIVE.companion); assertEquals(LowerCompanion.QUESTS, HomeLayout.POCKET.companion)
        assertEquals(LowerCompanion.BINDER, HomeLayout.CARDS.companion)
    }

    @Test fun theThreeModesAndYourPicks() {
        val A = Features.SecondMode.ADAPTIVE; val D = Features.SecondMode.DASHBOARD; val C = Features.SecondMode.CUSTOM
        // nothing is migrated: the 836 switch still says "dashboard or not", the new value only tells Adaptive from Custom
        assertEquals(A, Features.secondModeOf("", true)); assertEquals(D, Features.secondModeOf("", false))
        assertEquals(C, Features.secondModeOf("CUSTOM", true)); assertEquals(D, Features.secondModeOf("CUSTOM", false)); assertEquals(A, Features.secondModeOf("rubbish", true))
        // adaptive: the layout's own; dashboard: always the dashboard; a two-screen layout is never touched
        assertEquals("REMOTE", lowerPickFor(HomeLayout.TV, A, emptyMap())); assertEquals(LOWER_PICK_DASH, lowerPickFor(HomeLayout.TV, D, mapOf("TV" to "CASE")))
        assertEquals(LOWER_PICK_DASH, lowerPickFor(HomeLayout.TWIN_DESK, A, emptyMap())); assertEquals(LOWER_PICK_DASH, lowerPickFor(HomeLayout.CUSTOM, C, mapOf("CUSTOM" to "REMOTE")))
        // custom: your pick for that layout only; a pick that does not exist falls back; adaptive ignores picks
        val picks = Features.secondPicks("TV=CASE;SHELF=SCENE;ARCADE=DASH;CINEMA=NOPE;;broken")
        assertEquals(mapOf("TV" to "CASE", "SHELF" to "SCENE", "ARCADE" to "DASH", "CINEMA" to "NOPE"), picks)
        assertEquals("CASE", lowerPickFor(HomeLayout.TV, C, picks)); assertEquals(LOWER_PICK_SCENE, lowerPickFor(HomeLayout.SHELF, C, picks))
        assertEquals(LOWER_PICK_DASH, lowerPickFor(HomeLayout.ARCADE, C, picks)); assertEquals("MEDIA", lowerPickFor(HomeLayout.CINEMA, C, picks))
        assertEquals("PAGES", lowerPickFor(HomeLayout.MAGAZINE, C, picks)); assertEquals("REMOTE", lowerPickFor(HomeLayout.TV, A, picks))
        // the settings themselves: a mode writes the old switch too, a pick comes and goes, a part remembers only a changed default
        Features.setSecondMode(D); assertFalse(Features.secondOwnHalf.value); assertFalse(lowerHalfOn(HomeLayout.TV))
        Features.setSecondMode(C); assertTrue(Features.secondOwnHalf.value); assertEquals(C, Features.secondMode)
        Features.setSecondPick("TV", "DECK"); assertEquals("DECK", lowerPick(HomeLayout.TV)); assertTrue(lowerHalfOn(HomeLayout.TV))
        Features.setSecondPick("TV", LOWER_PICK_DASH); assertFalse(lowerHalfOn(HomeLayout.TV)); assertTrue(lowerHalfOn(HomeLayout.SHELF))
        Features.setSecondPick("TV", null); assertEquals("REMOTE", lowerPick(HomeLayout.TV))
        Features.setSecondMode(A); assertEquals(A, Features.secondMode)
        assertFalse(lowerPartOn(LowerPart.STATUS)); assertFalse(lowerPartOn(LowerPart.GAMES)) // (844: the clock and the battery are the main screen's)
        Features.secondParts.value = setOf("-STATUS"); assertFalse("turned off before 844: it stays off", lowerPartOn(LowerPart.STATUS)); Features.secondParts.value = emptySet()
        Features.setSecondPart("GAMES", true); Features.setSecondPart("STATUS", true); Features.setSecondPart("MUSIC", false)
        assertTrue(lowerPartOn(LowerPart.GAMES)); assertTrue(lowerPartOn(LowerPart.STATUS)); assertEquals(setOf("+GAMES", "+STATUS", "-MUSIC"), Features.secondParts.value)
        Features.setSecondPart("STATUS", false); assertFalse(lowerPartOn(LowerPart.STATUS))
    }

    @Test fun whatTheCompanionsWorkOut() {
        val keys = listOf("a", "b", "c", "d")
        // the arcade's high scores: played games, most time first; the timeline: newest first
        assertEquals(listOf(2, 0), lowerScores(keys, mapOf("a" to 10L, "c" to 99L, "d" to 0L)))
        assertEquals(listOf("1ST", "2ND", "3RD", "4TH", "11TH", "12TH", "13TH", "21ST", "22ND", "103RD"), listOf(1, 2, 3, 4, 11, 12, 13, 21, 22, 103).map { lowerRank(it) })
        assertEquals(listOf(1, 3), lowerHistory(keys, mapOf("b" to 500L, "d" to 100L)))
        // the index: a tab is the first letter, '#' for the rest; each tab's first game
        assertEquals('#', lowerLetterOf("1942")); assertEquals('Z', lowerLetterOf(" zelda")); assertEquals('#', lowerLetterOf(""))
        assertEquals(mapOf('A' to 0, '#' to 1, 'M' to 2), lowerLetters(listOf("Advance Wars", "3D Maze", "Metroid", "Mario", "another")))
        assertEquals(27, LOWER_TABS.size)
        assertEquals(listOf(3, 3, 2, 2, 1, 1), listOf(400f, 108f, 107f, 70f, 69f, 10f).map { lowerTabRows(it, 6f) })
        // the dice: never the game you're on; a rule with nothing to offer offers nothing
        val last = mapOf("a" to 50L, "c" to 10L)
        assertEquals(2, lowerDice(LowerDice.OLDEST, keys, 0, last, emptySet()) { 0 })
        assertEquals(0, lowerDice(LowerDice.OLDEST, keys, 2, last, emptySet()) { 0 })
        assertEquals(listOf(1, 3), (0..1).map { n -> lowerDice(LowerDice.NEW, keys, 0, last, emptySet()) { n } })
        assertNull(lowerDice(LowerDice.FAVORITE, keys, 0, last, setOf("a")) { 0 }); assertEquals(3, lowerDice(LowerDice.FAVORITE, keys, 0, last, setOf("a", "d")) { 0 })
        assertNull(lowerDice(LowerDice.ANY, listOf("a"), 0, last, emptySet()) { 0 }); assertEquals(3, lowerDice(LowerDice.ANY, keys, 0, last, emptySet()) { 99 })
        // the quests: achievements still to earn first, the ones most players get first; done ones last; the time ones are real minutes
        val ach = listOf(
            RaAchievementDetail(1, "Rare", "d", 25, null, null, null, null, unlockPercent = 3f), RaAchievementDetail(2, "Common", "d", 5, null, null, null, null, unlockPercent = 80f),
            RaAchievementDetail(3, "Got it", "d", 10, null, null, "2026-01-01 10:00:00", null, unlockPercent = 50f)
        )
        val q = lowerQuests(90 * 60_000L, true, ach)
        assertEquals(listOf("Common", "Rare", "Seasoned", "Got it", "First steps", "One hour in"), q.map { it.title })
        assertEquals(listOf(false, false, false, true, true, true), q.map { it.done })
        assertEquals("1 of 10 hours played", q[2].detail); assertEquals("5 pts", q[0].reward)
        assertEquals(listOf("First steps", "One hour in", "Seasoned"), lowerQuests(0L, false, null).map { it.title })
        assertEquals("0 of 60 minutes played", lowerQuests(0L, false, null)[1].detail)
        // small words
        assertEquals("3:45", lowerClock(225_000L)); assertEquals("1:02:03", lowerClock(3_723_000L)); assertEquals("0:00", lowerClock(-5L))
        assertEquals("", lowerBytes(0L)); assertEquals("12 KB", lowerBytes(12_300L)); assertEquals("340 MB", lowerBytes(340_000_000L)); assertEquals("1.2 GB", lowerBytes(1_250_000_000L))
        assertEquals("24 h", lowerHours(24.5)); assertEquals("1.5 h", lowerHours(1.5)); assertEquals("2 h", lowerHours(2.0))
        assertNull(lowerSongShare(10L, 0L, 1f, true, 0L, 100L)); assertEquals(0.5f, lowerSongShare(50_000L, 0L, 1f, false, 100_000L, 999_999L)!!, 0.001f)
        assertEquals(0.6f, lowerSongShare(50_000L, 1_000L, 1f, true, 100_000L, 11_000L)!!, 0.001f); assertEquals(1f, lowerSongShare(50_000L, 1L, 1f, true, 100_000L, 999_999_999L)!!, 0.001f)
        assertTrue(lowerBackText(null).startsWith("No description"))
        val back = lowerBackText(GameMetadata("T", "A story.", 2001, 91, 3, listOf("RPG"), "Dev", null, 24.0, null, publisher = "Pub"))
        assertEquals("A story.\n\nGenre: RPG\nDeveloper: Dev\nPublisher: Pub\nReleased: 2001\nMain story: about 24 h\nCritics: 91 of 100", back)
        // 844: pictures on all keys of a row, or on none
        assertTrue(lowerKeysTakeIcons(listOf("Details", "Search"), listOf(11f, 10f), 260f, 1f)); assertFalse(lowerKeysTakeIcons(listOf("Details", "Achievements"), listOf(11f, 16f), 200f, 1f))
        assertEquals("In sync", lowerSyncWord(com.shelf.launcher.data.SyncState.SYNCED, 0L, 0L)); assertEquals("Not set up for this game", lowerSyncWord(null, 0L, 0L))
        assertEquals("In sync - 3 days ago", lowerSyncWord(com.shelf.launcher.data.SyncState.SYNCED, 5L, 3 * day))
    }

    /** 850: a game just added: a cover and nothing else known about it, in a library that is played. */
    @Test fun aGameWithOnlyACoverIsNotAnEmptyPage() = everyOne("bare") { l, font, name -> Shot(l, sizes[0].first, sizes[0].second, font, star, name, bare = true) }

    /** 849: nothing played, no achievements, no favorites: every lower screen is whole there too, and its lists don't stand empty. */
    @Test fun aNewLibraryIsNotAnEmptyPage() = everyOne("new") { l, font, name -> Shot(l, sizes[0].first, sizes[0].second, font, star, name, new = true) }

    private fun everyOne(tag: String, of: (HomeLayout, Float, String) -> Shot) {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        val only = pictures?.split(Regex("[ ,]+"))?.filter { it.isNotBlank() && it != "1" }?.toSet().orEmpty()
        val bad = ArrayList<String>()
        for (l in halves) {
            if (only.isNotEmpty() && l.name !in only) continue
            for (font in listOf(1f, 1.3f)) {
                val s = of(l, font, "${l}_${tag}_x${if (font == 1f) "10" else "13"}")
                shot = s
                if (pictures != null) settleLoads() else frames(12)
                bad += faults(s.name, s.w, s.h, star)
                if (buttons().size < 7) bad += "${s.name}: only ${buttons().size} keys"
                if (pictures != null) save(s)
            }
        }
        assertTrue(bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test fun everyCompanionIsWholeOnTheLowerScreen() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        val only = pictures?.split(Regex("[ ,]+"))?.filter { it.isNotBlank() && it != "1" }?.toSet().orEmpty()
        val bad = ArrayList<String>()
        for (l in halves) {
            if (only.isNotEmpty() && l.name !in only) continue
            for ((w, h, tag) in sizes) for (font in listOf(1f, 1.3f)) {
                val s = Shot(l, w, h, font, star, "${l}_${tag}_x${if (font == 1f) "10" else "13"}${if (star == "Golden Sun") "" else "_" + star.substringBefore(' ')}", music = l.companion == LowerCompanion.MEDIA || l.companion == LowerCompanion.WIDGETS)
                shot = s
                if (pictures != null) { settleLoads(); if (l == HomeLayout.DISCS) repeat(3) { settleLoads() } } else frames(12)
                bad += faults(s.name, w, h, star)
                if (buttons().size < 7) bad += "${s.name}: only ${buttons().size} keys"
                if (pictures != null) save(s)
            }
        }
        assertTrue(bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test fun withEveryPartOnAndMusicPlayingNothingIsSqueezedOut() {
        // the least room a companion ever has: the music strip and the strip of games under it, at the largest text
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        Features.setSecondPart("GAMES", true)
        val bad = ArrayList<String>()
        for (comp in LowerCompanion.entries) {
            val l = halves.first { it.companion == comp }
            for ((w, h, tag) in sizes) {
                val s = Shot(l, w, h, 1.3f, star, "${l}_${tag}_x13_full", music = true)
                shot = s
                if (pictures != null) settleLoads() else frames(12)
                bad += faults(s.name, w, h, star)
                if (comp != LowerCompanion.MEDIA && comp != LowerCompanion.WIDGETS && buttons().none { described(it) == "Pause music" }) bad += "${s.name}: no music strip"
                if (pictures != null && tag == "thor") save(s)
            }
        }
        assertTrue(bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    private fun pad(code: Int) {
        for (a in intArrayOf(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.ACTION_UP))
            SecondPad.key(androidx.compose.ui.input.key.KeyEvent(android.view.KeyEvent(0, 0, a, code, 0)), {})
        frames(2); if (SecondPad.ringHold) frames(24)
    }
    private val ways = intArrayOf(android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN)

    /** 950 (owner: "did you check the functionality of the new 2nd screen stuff"): with the D-pad alone every key of every lower page can be lit. */
    @Test fun theDpadReachesEveryKeyOfEveryLowerPage() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        SecondScreenShown.value = true
        val bad = ArrayList<String>()
        for (l in halves) for (bare in listOf(false, true)) {
            SecondPad.leave()
            shot = Shot(l, 553.dp, 482.dp, 1f, "Golden Sun", "reach_${l}_$bare", music = !bare, bare = bare); frames(12); arrived()
            if (!SecondPad.enter()) { bad += "$l $bare: the D-pad finds nothing"; continue }
            val seen = LinkedHashMap<String, Rect?>(); val open = ArrayDeque(listOf(SecondPad.focused!!))
            while (open.isNotEmpty()) {
                val at = open.removeFirst(); if (at in seen) continue
                seen[at] = null
                for (w in ways) {
                    if (!SecondPad.active) SecondPad.enter()
                    SecondPad.focus(at); frames(1); if (seen[at] == null) seen[at] = SecondPad.rectOf(at)
                    pad(w)
                    val to = SecondPad.focused
                    if (to == null) bad += "$l $bare: nothing lit after $at" else if (SecondPad.active && to !in seen) open += to
                }
            }
            val rects = seen.values.filterNotNull()
            for (b in buttons()) { val r = b.boundsInWindow; if (r.width > 1f && r.height > 1f && rects.none { it.overlaps(r.deflate(2f)) }) bad += "$l $bare: '${words(b)}' can't be reached by pad" }
        }
        assertTrue(bad.size.toString() + "\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** 950: at random about the lower page - pressing what is lit, the game changing under it as the app does it: the light is never lost, nothing breaks. */
    @Test fun atRandomAboutEveryLowerPage() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        SecondScreenShown.value = true
        val rnd = java.util.Random(950L + (System.getenv("VOLTCAP_SEED")?.toLong() ?: 0L)); val bad = ArrayList<String>()
        for (l in halves) {
            shot = Shot(l, 553.dp, 482.dp, 1f, "Golden Sun", "walk_$l", music = rnd.nextBoolean()); frames(12); arrived(); log.clear()
            repeat(System.getenv("VOLTCAP_MONKEY")?.toInt() ?: 24) { i ->
                if (!SecondPad.active && !SecondPad.enter()) { bad += "$l step $i: the D-pad finds nothing"; return@repeat }
                val was = SecondPad.focused
                val press = rnd.nextInt(3) == 0
                pad(if (press) android.view.KeyEvent.KEYCODE_BUTTON_A else ways[rnd.nextInt(4)])
                TwinScreens.dashboard = false
                val to = log.lastOrNull { it.startsWith("select ") }?.substringAfter(' ')?.toInt(); log.clear()
                if (to != null) { val o = shot!!; if (to !in sorted.indices) bad += "$l step $i: $was picks game $to" else { shot = Shot(l, o.w, o.h, 1f, sorted[to].name, o.name, o.music); frames(8) } }
                if (SecondPad.active && SecondPad.focused == null) bad += "$l step $i: the light is gone after ${if (press) "A on" else "moving from"} $was"
            }
        }
        assertTrue(bad.size.toString() + "\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun theKeysOfEveryCompanionDoWhatTheySay() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        SecondScreenShown.value = true
        val at = sorted.indexOfFirst { it.name == "Golden Sun" }
        fun on(l: HomeLayout, music: Boolean = false) { shot = Shot(l, 553.dp, 482.dp, 1f, "Golden Sun", "keys_$l", music); frames(12); arrived(); log.clear() }
        fun did(vararg what: String) { assertEquals(shot!!.layout.name, what.toList(), log.toList()); log.clear() }
        // every companion: Play plays, the category keys step, the Dashboard is one key away, the controller finds a key
        for (comp in LowerCompanion.entries) {
            on(halves.first { it.companion == comp })
            tap(playWord); tap("Next category"); tap("Previous category"); did("play Golden Sun", "category 1", "category -1")
            assertTrue("$comp: SecondPad has somewhere to go", SecondPad.enter()); assertNotNull(SecondPad.focused); SecondPad.leave()
            TwinScreens.dashboard = false; tap("Dashboard"); assertTrue("$comp", TwinScreens.dashboard); TwinScreens.dashboard = false
        }
        on(HomeLayout.TV)
        tap("Channel up"); tap("Channel down"); tap("Next game"); tap("Previous game"); tap("Add to favorites"); tap("Search"); tap("Sort"); tap("Settings"); tap("Notifications"); tap("Quick settings")
        did("category 1", "category -1", "select ${at + 1}", "select ${at - 1}", "favorite Golden Sun", "search", "sort", "settings", "notifications", "quick")
        // the channels are the categories: a tap tunes straight to one, the one that is on does nothing
        tap("Channel 3: Game Boy Advance"); tap("Channel 1: All"); did("category 2")
        on(HomeLayout.SHELF)
        assertTrue("inside: what the main screen doesn't say", "main story" in texts() && "to go" in texts() && "next to earn" in texts())
        tap("Back of the case"); assertTrue("the back cover reads the description", "gather your party" in texts() && "publisher: harbor games" in texts())
        tap("Manual of the case"); tap("Open manual"); did("manual Golden Sun")
        tap("Inside of the case"); tap("Achievements"); did("achievements Golden Sun")
        on(HomeLayout.DISCS)
        assertTrue("the media: its file", "4.rom" in texts())
        tap("Options"); tap("Saves"); did("options Golden Sun", "sync Golden Sun")
        on(HomeLayout.ARCADE)
        // the high scores are the real play times, most first; a row takes you to that game
        tap("1ST: Chrono Trigger"); tap("3RD: Golden Sun"); tap("Next game"); did("select ${sorted.indexOfFirst { it.name == "Chrono Trigger" }}", "select $at", "select ${at + 1}")
        on(HomeLayout.MEMCARD)
        tap("Sync saves"); tap("Save vault"); tap("Cloud"); did("sync Golden Sun", "vault", "cloud")
        on(HomeLayout.MAGAZINE)
        assertTrue("in pictures, with the story", "gather your party" in texts() && "page 1 of 3" in texts())
        tap("Next page"); assertTrue("the review", "91 of 100" in texts() && "main story" in texts())
        tap("Next page"); assertTrue("the contents", "page 3 of 3" in texts())
        tap(gameDisplayName(sorted[at + 1].name)); tap("Previous page"); tap("Previous page"); did("select ${at + 1}")
        assertTrue("page 1 of 3" in texts())
        on(HomeLayout.CINEMA, music = true)
        assertTrue("the song", "a long song title" in texts() && "3:45" in texts())
        tap("Pause music"); tap("Next song"); tap("Previous song"); tap("Music player"); did("playpause", "next song", "previous song", "music")
        on(HomeLayout.CINEMA)
        assertTrue("no song: it says so", "nothing is playing" in texts()); tap("Music player"); did("music")
        on(HomeLayout.TIMELINE)
        assertTrue("where your time went, most first", texts().indexOf("chrono trigger") in 0 until texts().indexOf("super metroid") && "all together" in texts())
        tap("2: Super Metroid"); tap("Statistics"); did("select ${sorted.indexOfFirst { it.name == "Super Metroid" }}", "stats")
        on(HomeLayout.LIVE, music = true)
        tap("Continue"); tap("Pause music"); tap("Next to earn"); tap("Notifications"); tap("Cloud saves"); tap("Search")
        did("play Super Metroid", "playpause", "achievements Golden Sun", "notifications", "cloud", "search")
        on(HomeLayout.POCKET)
        assertTrue("the quest log counts what is done", "quest log - 10 of 15 done" in texts())
        tap("Quest: Achievement 9"); tap("Quest: Seasoned"); did("achievements Golden Sun", "open") // (842, D625: reading how many hours you played no longer starts the game)
        on(HomeLayout.CARDS)
        assertTrue("collected 8 of 12 cards" in texts()); tap("Card: Achievement 1"); did("achievements Golden Sun")
        on(HomeLayout.TERMINAL)
        tap("Saves"); tap("Options"); tap("Find"); tap("Sort"); tap("Add to favorites"); did("sync Golden Sun", "options Golden Sun", "search", "sort", "favorite Golden Sun")
        on(HomeLayout.HUB)
        tap("Profile"); tap("Notifications"); tap("Search"); tap("Sort"); tap("Statistics"); tap("All achievements"); tap("Cloud saves"); tap("Settings")
        did("profile", "notifications", "search", "sort", "stats", "hub", "cloud", "settings")
        on(HomeLayout.CAMERA)
        // (with no pictures of it - the cloud's art isn't there on every machine - what is in its box, and a tap opens the game)
        if (art.isEmpty()) { tap("Golden Sun: details"); did("open") } else { tap("Next picture"); tap("Picture 1: Screenshot"); did() }
        on(HomeLayout.CLASSIC)
        tap("Jump to S"); tap("Jump to A"); tap("Search"); did("select ${sorted.indexOfFirst { it.name.startsWith("S") }}", "select 0", "search")
        assertTrue("a letter with no game is no key", buttons().none { described(it) == "Jump to Q" })
        on(HomeLayout.ORBIT)
        assertTrue("each pick says which game it is", "advance wars" in texts())
        tap("Longest ago"); did("select ${sorted.indexOfFirst { it.name == "Advance Wars" }}")
        tap("Surprise me"); assertEquals(1, log.size); assertTrue(log[0].startsWith("select ") && log[0] != "select $at")
        log.clear()
        // 840: the seven that layouts sharing a companion got
        val chrono = sorted.indexOfFirst { it.name == "Chrono Trigger" }; val metroid = sorted.indexOfFirst { it.name == "Super Metroid" }
        on(HomeLayout.COVERDETAILS)
        assertTrue("the fact sheet: who made it, the critics, your story against its length",
            "fact sheet" in texts() && "studio north" in texts() && "91 of 100" in texts() && "3.3 h of about 24 h" in texts() && "8 of 12" !in texts())
        tap("Achievements"); did("achievements Golden Sun")
        on(HomeLayout.STORAGE)
        assertTrue("the storage shelf calls them boxes and counts what is in the open one", "boxes" in texts() && "4 of 12" in texts())
        tap("Box: Game Boy Advance"); tap("Box: All"); tap("Search"); tap("Sort"); did("category 2", "search", "sort")
        on(HomeLayout.CONSOLES); tap("System: Super Nintendo"); did("category 1")
        on(HomeLayout.SHOP)
        tap("1: Chrono Trigger"); did("select $chrono")
        tap("Chart: Just returned"); tap("1: Super Metroid"); did("select $metroid")
        tap("Chart: Staff picks"); assertEquals("the favorites, in the shelf's own order", 2, buttons().count { described(it).matches(Regex("\\d+: .*")) })
        on(HomeLayout.NIGHT); tap("Chart: Most played"); tap("2: Super Metroid"); did("select $metroid")
        on(HomeLayout.CRATE)
        assertTrue("the sleeve notes and the tracks beside them", "gather your party" in texts() && "track list - 8 of 12 played through" in texts())
        tap("Track A1: Achievement 1"); did("achievements Golden Sun")
        assertEquals("no two keys with the same name", buttons().size, buttons().map { described(it) }.toSet().size)
        // 954: without a story, what is in its box stands under that one line (half the page was empty)
        shot = Shot(HomeLayout.CRATE, 553.dp, 482.dp, 1f, "Golden Sun", "keys_CRATE_bare", bare = true); frames(12); arrived()
        assertTrue("no story: its cartridge", compose.onAllNodes(SemanticsMatcher("inside") { it.config.getOrNull(SemanticsProperties.TestTag) == LOWER_INSIDE }, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty())
        on(HomeLayout.RESUME)
        assertTrue("continue and not played yet", "continue" in texts() && "not played yet" in texts())
        tap("Super Metroid"); did("select $metroid")
        val fresh = sorted.indexOfFirst { it.name !in setOf("Golden Sun", "Chrono Trigger", "Super Metroid", "Advance Wars") }
        tap(gameDisplayName(sorted[fresh].name)); did("select $fresh")
        on(HomeLayout.CIRCUIT)
        assertTrue("the readouts", "system status" in texts() && "battery" !in texts() && "storage" in texts())
        tap("Account: Not signed in"); tap("Cloud saves: Open the status"); tap("Notifications: None"); tap("Music: Nothing is playing"); tap("Settings: Open")
        did("profile", "cloud", "notifications", "music", "settings")
        on(HomeLayout.ARCTIC)
        assertTrue("the trophy shelf and the next one to earn", "trophy shelf - 0 of 1 complete" in texts() && "next to earn" in texts() && "achievement 9" in texts())
        tap("1: Golden Sun"); tap("All achievements"); did("select $at", "hub")
    }

    @Test fun whatTheNewCompanionsWorkOut() {
        val meta = GameMetadata("T", "A story.", 2001, 91, 3, listOf("RPG", "Adventure"), "Dev", 10.0, 20.0, 40.0, metacritic = 80, publisher = "Pub")
        val sheet = lowerSheet(meta, 5 * 3_600_000L, 3 to 12)
        assertEquals(listOf("Released", "Genre", "Made by", "Published by", "Critics", "Metacritic", "Your story", "Achievements"), sheet.map { it.first })
        assertEquals("5 h of about 20 h", sheet[6].second); assertEquals(0.25f, sheet[6].third!!, 0.001f); assertEquals(0.25f, sheet[7].third!!, 0.001f)
        assertEquals("Not started - about 20 h", lowerSheet(meta, 0L, null).last().second)
        assertEquals(1f, lowerSheet(meta, 90 * 3_600_000L, null).last().third!!, 0f) // (longer than the story: the meter is full, never past it)
        assertTrue(lowerSheet(null, 0L, null).isEmpty())
        assertEquals("Boxes" to "Box", lowerShelfWord(HomeLayout.STORAGE)); assertEquals("Systems" to "System", lowerShelfWord(HomeLayout.CONSOLES)); assertEquals("Collections" to "Collection", lowerShelfWord(HomeLayout.LIBRARY))
        val keys = listOf("a", "b", "c", "d")
        val count = lowerShelfCount(keys, mapOf("a" to 5L, "c" to 9L), setOf("c", "x"), mapOf("a" to 100L, "c" to 50L, "x" to 7L))
        assertEquals(listOf(4, 2, 1), listOf(count.games, count.played, count.favorites)); assertEquals(150L, count.timeMs)
        assertEquals(listOf(0, 2), lowerChart(LowerChart.MOST, keys, mapOf("a" to 100L, "c" to 50L), emptyMap(), emptySet()))
        assertEquals(listOf(2, 0), lowerChart(LowerChart.RECENT, keys, emptyMap(), mapOf("a" to 5L, "c" to 9L), emptySet()))
        assertEquals(listOf(1, 3), lowerChart(LowerChart.FAVORITE, keys, emptyMap(), emptyMap(), setOf("d", "b")))
        assertEquals(listOf("A1", "A2", "A3", "B1", "B2"), (0 until 5).map { lowerTrackNo(it, 5) })
        assertEquals(listOf(2, 0) to listOf(1, 3), lowerQueue(keys, mapOf("a" to 5L, "c" to 9L)))
        assertEquals(0.75f, lowerStorage(32L shl 30, 128L shl 30)!!.second, 0.001f); assertTrue(lowerStorage(32L shl 30, 128L shl 30)!!.first.contains("free of")); assertEquals(null, lowerStorage(1L, 0L))
        assertEquals(listOf(2, 0), lowerTrophies(listOf(1 to 4, null, 3 to 4, 0 to 0)))
        fun ach(id: Int, earned: Boolean, pct: Float) = RaAchievementDetail(id, "A$id", "", 5, null, null, if (earned) "2026-01-01 10:00:00" else null, null, unlockPercent = pct, displayOrder = id)
        assertEquals(3, lowerNextTrophy(listOf(ach(1, true, 90f), ach(2, false, 10f), ach(3, false, 60f)))!!.id); assertEquals(null, lowerNextTrophy(listOf(ach(1, true, 90f)))); assertEquals(null, lowerNextTrophy(null))
        // each layout that got one of its own
        assertEquals(LowerCompanion.SHEET, HomeLayout.SPOT.companion); assertEquals(LowerCompanion.CATALOGUE, HomeLayout.LIBRARY.companion); assertEquals(LowerCompanion.CHARTS, HomeLayout.SHOP.companion)
        assertEquals(LowerCompanion.SLEEVE, HomeLayout.CRATE.companion); assertEquals(LowerCompanion.QUEUE, HomeLayout.RESUME.companion); assertEquals(LowerCompanion.STATUS, HomeLayout.CIRCUIT.companion)
        assertEquals(LowerCompanion.TROPHIES, HomeLayout.ARCTIC.companion)
        assertTrue("no companion is shared by more than four layouts", halves.groupBy { it.companion }.values.all { it.size <= 4 })
    }

    @Test fun yourPickStandsInAnyLayout() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        Features.setSecondMode(Features.SecondMode.CUSTOM)
        // the remote in the magazine, the 837 scene on the TV: each in that layout's own look, whole on the screen
        Features.setSecondPick("MAGAZINE", "REMOTE"); Features.setSecondPick("TV", LOWER_PICK_SCENE)
        shot = Shot(HomeLayout.MAGAZINE, 553.dp, 482.dp, 1f, "Golden Sun", "pick_magazine"); frames(12)
        assertEquals(emptyList<String>(), faults("magazine with the remote", 553.dp, 482.dp, "Golden Sun"))
        log.clear(); tap("Channel up"); assertEquals(listOf("category 1"), log.toList())
        shot = Shot(HomeLayout.TV, 553.dp, 482.dp, 1f, "Golden Sun", "pick_tv"); frames(12)
        assertTrue("the scene half has the games beside it and no remote", buttons().none { described(it) == "Channel up" } && buttons().any { described(it) == gameDisplayName(sorted[5].name) })
    }

    @Test fun nothingHereMovesOrIsCut() {
        // rule 14 / rule 11 / battery: no entrance, fade, slide or clock of our own in the companions, and no ellipsis
        for (file in listOf("LowerCompanions.kt", "LowerCompanions2.kt", "LowerCompanions3.kt", "LowerMore.kt")) {
            val src = File("src/main/java/com/shelf/launcher/ui/$file").readText().substringAfter("*/")
            for (w in listOf("AnimatedContent", "AnimatedVisibility", "animateFloatAsState", "Animatable(", "Crossfade", "withFrameNanos", "rememberInfiniteTransition", "animateScrollTo", "TextOverflow.Ellipsis"))
                assertFalse("$w in $file", w in src)
        }
    }
}
