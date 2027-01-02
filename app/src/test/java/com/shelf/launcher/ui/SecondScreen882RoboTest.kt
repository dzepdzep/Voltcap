package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.NowPlaying
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SecondMusicLayout
import com.shelf.launcher.data.SecondPage
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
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
 * 882: the second screen (a Thor's lower one, 620 x 516 dp) with a real game on every page, in both looks, and the screensaver in each of its
 * styles. Pictures: app/build/second882. VOLTCAP_SECOND=ALL or names ("SHOW_ART,CLASSIC_MUSIC"); VOLTCAP_SECONDLOOK: BIG, LONG (names), EMPTY (no game
 * art, nothing playing), a theme's name. Box art and screenshots are real (tools/qa/tools/fetch_realart.py, never committed). CLOUD RENDER -
 * never hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w620dp-h516dp-land-xhdpi", shadows = [AllFiles848::class])
internal class SecondScreen882RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val want = System.getenv("VOLTCAP_SECOND")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }
    private val look = System.getenv("VOLTCAP_SECONDLOOK")?.split(',')?.map { it.trim() }.orEmpty()
    private val art = File("build/realart")
    private val part = File("build/partart")
    private val lib = listOf(
        Triple("Metroid Fusion", "GBA", "Metroid_Fusion"), Triple("Chrono Trigger", "SNES", "Chrono_Trigger"), Triple("Super Metroid", "SNES", "Super_Metroid"),
        Triple("Super Mario World", "SNES", "Super_Mario_World"), Triple("Golden Sun", "GBA", "Golden_Sun"), Triple("Advance Wars", "GBA", "Advance_Wars"),
        Triple("Castlevania: Symphony of the Night", "PS1", "Castlevania_-_Symphony_of_the_Night"), Triple("Final Fantasy VII", "PS1", "Final_Fantasy_VII"),
        Triple("Metal Gear Solid", "PS1", "Metal_Gear_Solid"), Triple("Super Mario 64", "N64", "Super_Mario_64"), Triple("Sonic the Hedgehog 2", "Genesis", "Sonic_The_Hedgehog_2")
    )
    private val games = lib.mapIndexed { i, (n, p, _) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.rom", raGameId = 100 + i) }
    private fun box(i: Int) = File(art, "box_${lib[i].third}.png").absolutePath
    private fun shot(i: Int) = File(art, "sna_${lib[i].third}.png").absolutePath
    private var view: android.view.View? = null
    private var now by mutableStateOf("")

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun settle() { frames(40); repeat(10) { Thread.sleep(30); frames(3) }; frames(20) }

    private val np by lazy {
        val long = "LONG" in look
        NowPlaying(if (long) "Quiet Orbit above the Seven Drowned Cities (Extended Night Version)" else "Quiet Orbit", if (long) "The Harbour Lights Orchestra & Friends" else "Harbour Lights",
            "com.example.music", true, "Low Tide", android.graphics.BitmapFactory.decodeFile(box(4)), 214_000L, 83_000L, android.os.SystemClock.elapsedRealtime(), 1f, true)
    }
    private val info by lazy {
        val bare = "EMPTY" in look
        val g = if ("LONG" in look) games[0].copy(name = "Castlevania: Harmony of Despair & the Long Night of the Forgotten Moon") else games[0]
        val list = (0 until 24).map { n -> RaAchievementDetail(100 + n, NAMES[n % NAMES.size], if (n % 6 == 3) "" else ABOUT[n % ABOUT.size], 10, "https://badges.test/${n % 12}",
            if (n % 7 == 4) "missable" else null, if (n < 9) "2026-12-01 10:00:00" else null, null, 40f - n, n) }
        SecondHomeGame(g, if (bare) null else box(0), if (bare) null else shot(0), null, if (bare) null else 9_900_000L, null,
            if (bare) null else RaGameProgress(NumPossibleAchievements = 24, NumAchieved = 9, PossibleScore = 240, ScoreAchieved = 90),
            if (bare) null else GameMetadata(g.name, STORY, 2002, 88, 20, listOf("Adventure", "Action"), "Studio", 12.0, 18.0, 25.0, 90), false, null, emptyList(),
            if (bare) emptyList() else list, shots = if (bare) emptyList() else listOf(shot(0), shot(2)), logoUrl = if (bare) null else File(part, "logo_Metroid_Fusion.png").absolutePath)
    }

    @androidx.compose.runtime.Composable
    private fun Second(what: String) {
        val classic = what.startsWith("CLASSIC_")
        val page = SecondPage.values().firstOrNull { what.substringAfter('_').startsWith(it.name) } ?: SecondPage.ART
        System.getenv("VOLTCAP_FOLDERS")?.let { v -> Features.secondFolderLook.value = Features.FolderLook.valueOf(v) }
        Features.secondLook.value = if (classic) Features.SecondLook.CLASSIC else Features.SecondLook.SHOWCASE
        val music = SecondMusicLayout.values().firstOrNull { what.endsWith("-" + it.name) } ?: SecondMusicLayout.STAGE
        val folders = lib.map { it.second }.distinct().map { p -> GamesFolder(p, com.shelf.launcher.data.ConsoleNames.display(p), lib.count { it.second == p }) }
        SecondScreenHome(
            info = info, page = page, onPage = {}, nowPlaying = if ("EMPTY" in look) null else np, onPlayPause = {}, onNext = {}, onPrevious = {}, onSeek = {}, videoSound = false,
            onNeedMetadata = {}, onNeedVideo = {}, showDock = true, dockApps = games.take(3).mapIndexed { i, g -> g.copy(sourceType = SourceType.APP, packageName = "com.example.a$i") }, allApps = emptyList(), onLaunchApp = {}, onDockChange = {},
            onOpenSettings = {}, options = SecondScreenOptions(musicLayout = music, musicLyrics = true, playerOverArt = what.endsWith("+P")),
            walkthroughContent = { g -> GuideSecondScreenPage(g, g?.let { GuideUiState(it.stableKey) }) {} }, performanceContent = { PerfPage() },
            extraPage = { p ->
                if (p == SecondPage.WIDGETS) WidgetBoardPage(np, {}, {}, {})
                else SecondWallPage(folders.map { f -> CategoryTile("p:" + f.platform, f.name, "${f.count} games", lib.indices.filter { lib[it].second == f.platform }.map(::box), 200, lib.indices.filter { lib[it].second == f.platform }.map(::shot)) },
                    "p:GBA", emptyList(), 0, {}, {})
            },
            gamesPage = { SecondGamesPage(folders, { p -> games.filter { it.platform == p } }, { g -> box(games.indexOf(g)) }, { _, _ -> }) },
            avatarUrl = null, raPoints = 12345
        )
    }

    @androidx.compose.runtime.Composable
    private fun Saver(what: String) {
        val slides = listOf(ScreensaverSlide("Chrono Trigger", "Super Nintendo", shot(1), File(part, "logo_Chrono_Trigger.png").absolutePath))
        when (what) {
            "SAVER_ART" -> ScreenSaver(slides, null, true, 0, {})
            "SAVER_NOLOGO" -> ScreenSaver(listOf(slides[0].copy(title = info.game!!.name, logoUrl = null)), null, true, 0, {})
            "SAVER_COVER" -> ScreenSaver(listOf(slides[0].copy(imageUrl = box(6), coverOnly = true, logoUrl = null, title = "Castlevania: Symphony of the Night", subtitle = "PlayStation")), null, true, 0, {})
            "SAVER_NONE" -> ScreenSaver(emptyList(), null, true, 0, {})
            "SAVER_CLOCK" -> ScreenSaver(slides, null, true, 0, {}, clockOnly = true)
            "SAVER_MUSIC" -> ScreenSaver(slides, np, true, 0, {}, showLyrics = false)
            else -> ScreenSaver(slides, np, true, 0, {}, showLyrics = true)
        }
    }

    @Test fun gallery() {
        assumeTrue(want != null); assumeTrue(File(art, "box_Chrono_Trigger.png").exists())
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        Features.warmUiStores(); TestHooks.previewOnly = true
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        val loader = coil.ImageLoader.Builder(ctx).components {
            add(coil.map.Mapper<String, File> { d, _ -> d.takeIf { it.startsWith("https://badges.test/") }?.let { File(part, "badge${it.substringAfterLast('/')}.png") } })
        }.build()
        com.shelf.launcher.data.ArtStorage::class.java.getDeclaredField("installed").apply { isAccessible = true }.set(null, loader)
        coil.Coil.setImageLoader(loader)
        val pages = SecondPage.values().filter { it != SecondPage.MAGNIFIER && it != SecondPage.MUSIC }.map { it.name } + "ART+P" + SecondMusicLayout.values().map { "MUSIC-" + it.name }
        val all = pages.flatMap { listOf("SHOW_$it", "CLASSIC_$it") } + listOf("SAVER_ART", "SAVER_NOLOGO", "SAVER_COVER", "SAVER_NONE", "SAVER_CLOCK", "SAVER_MUSIC", "SAVER_LYRICS")
        val dir = File("build/second882").apply { mkdirs() }
        compose.mainClock.autoAdvance = false
        val a = AppearanceSettings(textScale = if ("BIG" in look) 130 else 100)
        val theme = look.firstNotNullOfOrNull { l -> com.shelf.launcher.ui.theme.AppTheme.values().firstOrNull { it.name == l } } ?: com.shelf.launcher.ui.theme.AppTheme.EMBER
        now = "start"
        compose.setContent {
            view = androidx.compose.ui.platform.LocalView.current.rootView
            val w = now
            androidx.compose.runtime.key(w) { ShelfLauncherTheme(appTheme = theme, appearance = a) { Box(Modifier.fillMaxSize()) { if (w.startsWith("SAVER_")) Saver(w) else if (w != "start") Second(w) } } }
        }
        for (w in all.filter { "ALL" in want!! || it in want }) runCatching {
            compose.runOnUiThread { now = w }; settle(); hardwareShot(view!!); settle()
            java.io.FileOutputStream(File(dir, "$w${look.joinToString("") { "_$it" }}.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }.onFailure { println("SECOND882 $w: $it") }
    }

    /** 950: with the D-pad alone every key that can be touched on the second screen's normal pages can be lit. */
    @Test fun theDpadReachesEveryKeyOfThePages() {
        Features.warmUiStores(); TestHooks.previewOnly = true
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        compose.mainClock.autoAdvance = false
        SecondScreenShown.value = true; SecondPad.leave()
        now = "start"
        compose.setContent {
            val w = now
            androidx.compose.runtime.key(w) { ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = AppearanceSettings()) {
                androidx.compose.runtime.CompositionLocalProvider(LocalOnSecondScreen provides true) { Box(Modifier.fillMaxSize()) { if (w != "start") Second(w) } } } }
        }
        val bad = ArrayList<String>()
        fun touch() = compose.onAllNodes(androidx.compose.ui.test.hasClickAction(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
        fun word(n: androidx.compose.ui.semantics.SemanticsNode): String = generateSequence(listOf(n)) { l -> l.flatMap { it.children }.ifEmpty { null } }.flatten().joinToString(" ") { k ->
            (k.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.joinToString(" ") { it.text } + " " +
                k.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { emptyList() }.joinToString(" ")).trim() }.trim().take(60)
        val pages = SecondPage.values().filter { it != SecondPage.MAGNIFIER && it != SecondPage.MUSIC }.map { it.name } + "ART+P" + SecondMusicLayout.values().map { "MUSIC-" + it.name }
        for (w in pages.flatMap { listOf("SHOW_$it", "CLASSIC_$it") }) {
            SecondPad.leave(); compose.runOnUiThread { now = w }; frames(40)
            val keys = touch().map { word(it) to it.boundsInWindow }.filter { it.second.width > 1f && it.second.height > 1f }
            if (System.getenv("VOLTCAP_SIZES") != null) {
                for ((n, r) in keys) if (minOf(r.width, r.height) < 56f) println("SIZE $w '$n' ${r.width / 2} x ${r.height / 2} dp $r")
                for (i in keys.indices) for (j in i + 1 until keys.size) { val a = keys[i].second; val b = keys[j].second; val x = a.intersect(b); if (x.width > 2f && x.height > 2f && !(a.contains(b.center) && b.width < a.width * 0.8f) && !(b.contains(a.center) && a.width < b.width * 0.8f)) println("OVER $w '${keys[i].first}' $a '${keys[j].first}' $b") }
            }
            if (!SecondPad.enter()) { bad += "$w: the D-pad finds nothing"; continue }
            val seen = LinkedHashMap<String, androidx.compose.ui.geometry.Rect?>(); val open = ArrayDeque(listOf(SecondPad.focused!!))
            while (open.isNotEmpty() && seen.size < 150) {
                val at = open.removeFirst(); if (at in seen) continue
                seen[at] = SecondPad.rectOf(at)
                for (c in intArrayOf(21, 22, 19, 20)) {
                    if (!SecondPad.active) SecondPad.enter()
                    SecondPad.focus(at); frames(1)
                    for (a in 0..1) SecondPad.key(androidx.compose.ui.input.key.KeyEvent(android.view.KeyEvent(0, 0, a, c, 0)), {})
                    frames(2); if (SecondPad.ringHold) frames(24)
                    SecondPad.focused?.let { if (SecondPad.active && it !in seen) open += it }
                }
            }
            val rects = seen.values.filterNotNull()
            for ((n, r) in keys) if (rects.none { it.overlaps(r.deflate(3f)) }) bad += "$w: '$n' $r can't be reached by pad"
        }
        assertTrue(bad.size.toString() + "\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    /** 951 (D1048): the song's timeline by D-pad: ten seconds a press, several quick ones add up, and up / down leaves it. */
    @Test fun theDpadMovesAlongTheSong() {
        val asked = ArrayList<Long>(); var below = 0
        compose.mainClock.autoAdvance = false; SecondScreenShown.value = true; SecondPad.leave()
        compose.setContent { ShelfLauncherTheme { androidx.compose.runtime.CompositionLocalProvider(LocalOnSecondScreen provides true) {
            androidx.compose.foundation.layout.Column(Modifier.fillMaxSize()) {
                SeekBar(83_000L, 214_000L, true) { asked += it }
                Box(Modifier.fillMaxSize(0.2f).padKey { below++ })
            }
        } } }
        frames(10); assertTrue(SecondPad.enter())
        fun key(c: Int) { for (a in 0..1) SecondPad.key(androidx.compose.ui.input.key.KeyEvent(android.view.KeyEvent(0, 0, a, c, 0)), {}); frames(2) }
        key(22); key(22); key(21); org.junit.Assert.assertEquals(listOf(93_000L, 103_000L, 93_000L), asked)
        repeat(20) { key(21) }; org.junit.Assert.assertEquals("never before its start", 0L, asked.last())
        key(20); key(96); org.junit.Assert.assertEquals("down leaves the line", 1, below)
    }

    @org.junit.After fun reset() { SecondPad.leave(); SecondScreenShown.value = false; TestHooks.previewOnly = false; Features.secondLook.value = Features.SecondLook.SHOWCASE }

    private companion object {
        val NAMES = listOf("First steps", "Quick on the draw", "No one left behind", "Every last secret", "Untouched", "The long way round")
        val ABOUT = listOf("Clear the first area without losing a life", "Beat a rival in under ten seconds", "Bring the whole crew home", "", "Finish a stage without a scratch", "Take every side road there is")
        const val STORY = "A research station high above a quiet planet stops answering. You are sent in alone, with half your gear gone, to find out what " +
            "woke up inside - and why it looks so much like you."
    }
}
