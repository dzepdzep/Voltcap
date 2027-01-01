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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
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
 * 836 (owner: "Do many more than just those"): every layout without a two-screen design of its own draws its own lower half on the
 * second screen (LowerHalf.kt), in the look of the game window it opens.
 *
 * For each of those layouts, at the AYN Thor's lower screen (553 x 482 dp) at x1.0 and the largest text, and on a low 16:9 one:
 * the game's name is there, every key and game is whole on the screen, at least 24 dp to the finger (R26) and overlaps no other;
 * the keys do what they say; the controller finds them (SecondPad).
 *
 * VOLTCAP_LOWER=1 (or a list of layouts) also writes the pictures to app/build/lower836/ - CLOUD RENDER, not a second screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal class LowerHalf836RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private val pictures = System.getenv("VOLTCAP_LOWER")
    /** For the pictures: another game in the middle (a tall cover, a wide one, one with no picture) - the files get its first word. */
    private val star = System.getenv("VOLTCAP_LOWER_GAME")?.takeIf { it.isNotBlank() } ?: "Golden Sun"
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
    private val games = lib.mapIndexed { i, (n, p, _) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
    private val sorted = games.sortedBy { it.name.lowercase() }
    private fun f(kind: String, stem: String) = File(artDir, "${kind}_$stem.png").absolutePath
    /** The real covers when they were fetched (the pictures); without them every game is a name on a plate - the checks are the same. */
    private val art = if (File(artDir, "box_Chrono_Trigger.png").exists())
        games.indices.associate { i -> games[i].stableKey to GameArt(gridUrl = f("box", lib[i].third), heroUrl = f("sna", lib[i].third)) } else emptyMap()

    private class Shot(val layout: HomeLayout, val w: Dp, val h: Dp, val font: Float, val focus: String, val name: String)
    private var shot by mutableStateOf<Shot?>(null)
    private var host: android.view.View? = null
    private val log = ArrayList<String>()

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun settleLoads() { frames(30); repeat(10) { Thread.sleep(40); frames(3) }; frames(20) }

    @org.junit.Before fun warm() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        HomeScans.map = games.associate { it.stableKey to emptyList() }
    }
    /** 838: these are the checks of the 837 half (the scene, the facts, the games beside it) - today a layout's pick "Scene and facts". */
    @org.junit.Before fun theSceneHalf() {
        Features.setSecondMode(Features.SecondMode.CUSTOM)
        Features.secondPerLayout.value = HomeLayout.entries.joinToString(";") { it.name + "=" + LOWER_PICK_SCENE }
    }
    @org.junit.After fun putBack() {
        TwinScreens.dashboard = false; SecondPad.leave(); SecondScreenShown.value = false; Features.secondOwnHalf.value = true
        Features.secondModeSaved.value = ""; Features.secondPerLayout.value = ""
    }

    private fun state(s: Shot): LauncherUiState {
        val fg = sorted.first { it.name == s.focus }
        val ach = (1..12).map { i -> RaAchievementDetail(i, "Achievement $i", "A description", 5, null, null, if (i <= 8) "2026-11-01 10:00:00" else null, null) }
        return LauncherUiState(games = games, focusedIndex = sorted.indexOf(fg), appearance = AppearanceSettings(homeLayout = s.layout), art = art,
            playtime = mapOf(fg.stableKey to 12_000_000L), lastPlayedAt = mapOf(fg.stableKey to System.currentTimeMillis() - 5 * 86_400_000L),
            raAchievementDetails = mapOf(fg.stableKey to ach), favorites = setOf(sorted[1].stableKey))
    }

    private fun actions() = StyleActions(
        select = { log += "select $it" }, open = { log += "open" }, play = { log += "play ${it.name}" }, category = { log += "category $it" },
        achievements = { log += "achievements ${it.name}" }, favorite = { log += "favorite ${it.name}" }, needPhysical = {}, needMedia = {}
    )

    @androidx.compose.runtime.Composable
    private fun Scene(s: Shot) {
        host = androidx.compose.ui.platform.LocalView.current.rootView
        val d0 = androidx.compose.ui.platform.LocalDensity.current
        val dens = androidx.compose.ui.unit.Density(d0.density, d0.fontScale * s.font)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(s.w, s.h)) {
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides dens, LocalOnSecondScreen provides true) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = AppTheme.EMBER) {
                    androidx.compose.runtime.key(s.name) {
                        val st = state(s)
                        val vis = st.visibleGames
                        val stops = listOf(StyleStop(null, null, "All", null), StyleStop(null, "SNES", "Super Nintendo", null), StyleStop(null, "GBA", "Game Boy Advance", null))
                        LowerHalfScreen(StyleCtx(st, vis, st.focusedIndex, art, emptyList(), actions(), st.appearance.cardArtFor(s.layout), true, stops, 0, "All"))
                    }
                }
            }
        } }
    }

    private fun words(n: SemanticsNode) = (n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() + " " +
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()).trim()
    private fun buttons(): List<SemanticsNode> = compose.onAllNodes(SemanticsMatcher("button") { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)
    private fun texts(): List<String> = compose.onAllNodes(SemanticsMatcher("text") { words(it).isNotEmpty() }, useUnmergedTree = true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false).map { words(it) }
    private fun tap(label: String) {
        compose.onAllNodes(SemanticsMatcher(label) { it.config.getOrNull(SemanticsProperties.Role) == Role.Button &&
            it.config.getOrNull(SemanticsProperties.ContentDescription)?.any { d -> d.equals(label, ignoreCase = true) } == true }, useUnmergedTree = true)[0]
            .performTouchInput { click() }
        frames(6)
    }

    private fun save(s: Shot) {
        val dir = File("build/lower836").apply { mkdirs() }
        val v = host!!
        val full = hardwareShot(v)
        val d = v.resources.displayMetrics.density
        val b = android.graphics.Bitmap.createBitmap(full, 0, 0, (s.w.value * d).toInt().coerceAtMost(full.width), (s.h.value * d).toInt().coerceAtMost(full.height))
        java.io.FileOutputStream(File(dir, "${s.name}.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val halves = HomeLayout.entries.filter { it.lowerKind != null }

    @Test fun whichLayoutsHaveAHalf() {
        // the five built for two screens keep their own bottom; Layout Studio is the owner's to build; every other layout has one
        for (l in HomeLayout.entries) {
            if (l.isTwin || l == HomeLayout.CUSTOM) assertNull("$l keeps its own", l.lowerKind) else assertNotNull("$l has a half", l.lowerKind)
        }
        assertEquals(HomeLayout.entries.size - 6, halves.size)
        // each arrangement is used
        assertEquals(LowerKind.entries.toSet(), halves.map { it.lowerKind }.toSet())
        // the switch in Settings > Screens turns them off
        assertTrue(lowerHalfOn(HomeLayout.TV)); assertFalse(lowerHalfOn(HomeLayout.TWIN_DESK))
        Features.secondOwnHalf.value = false
        assertFalse(lowerHalfOn(HomeLayout.TV))
    }

    @Test fun theWindowOfGamesStaysInsideTheList() {
        assertEquals(0, lowerWindowStart(0, 12, 5)); assertEquals(0, lowerWindowStart(2, 12, 5)); assertEquals(1, lowerWindowStart(3, 12, 5))
        assertEquals(7, lowerWindowStart(11, 12, 5)); assertEquals(7, lowerWindowStart(10, 12, 5))
        assertEquals(0, lowerWindowStart(2, 3, 5)); assertEquals(0, lowerWindowStart(0, 0, 5)); assertEquals(0, lowerWindowStart(4, 12, 0))
        for (size in 1..30) for (count in 1..9) for (focus in 0 until size) {
            val s = lowerWindowStart(focus, size, count)
            assertTrue("the game you're on is in the window ($focus of $size, $count)", focus in s until s + count)
            assertTrue(s >= 0 && (size <= count || s + count <= size))
        }
        assertEquals(8, lowerFit(529f, 56f, 6f)); assertEquals(1, lowerFit(20f, 56f, 6f)); assertEquals(1, lowerFit(100f, 0f, 6f))
        // the wall of covers: the biggest covers that show the whole category on one page - the Thor's lower screen and a low 16:9 one
        assertEquals(6 to 2, lowerWall(529f, 330f, 6f, 12)); assertEquals(9 to 2, lowerWall(616f, 190f, 6f, 12))
        assertEquals(4 to 1, lowerWall(529f, 330f, 6f, 3))
        lowerWall(529f, 330f, 6f, 400).let { (c, r) -> assertTrue("a big category: pages of ~74 dp covers", c == 6 && r >= 1) }
        for (n in 1..60) lowerWall(529f, 330f, 6f, n).let { (c, r) -> assertTrue(c >= 1 && r >= 1 && ((529f - 6f * (c - 1)) / c) >= 55f) }
        // a row of keys shares its width by the words' lengths; the strip is taller on a tall half
        assertTrue(lowerKeyWeight("Catalogue card") > lowerKeyWeight("Info") && lowerKeyWeight("Achievements") > lowerKeyWeight("Details"))
        assertEquals(78f, lowerStripHeight(300f), 0f); assertEquals(104f, lowerStripHeight(410f), 0f)
        assertEquals("Today", lowerAgo(3_600_000L)); assertEquals("Yesterday", lowerAgo(86_400_000L + 5)); assertEquals("5 days ago", lowerAgo(5 * 86_400_000L))
        assertEquals("3 weeks ago", lowerAgo(21 * 86_400_000L)); assertEquals("4 months ago", lowerAgo(120 * 86_400_000L)); assertEquals("2 years ago", lowerAgo(800 * 86_400_000L))
    }

    @Test fun everyHalfIsWholeOnTheLowerScreen() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        val only = pictures?.split(Regex("[ ,]+"))?.filter { it.isNotBlank() && it != "1" }?.toSet().orEmpty()
        val sizes = listOf(Triple(553.dp, 482.dp, "thor"), Triple(640.dp, 360.dp, "wide"))
        val bad = ArrayList<String>()
        for (l in halves) {
            if (only.isNotEmpty() && l.name !in only) continue
            for ((w, h, tag) in sizes) for (font in listOf(1f, 1.3f)) {
                // a game in the middle of the list with a long name beside it
                val s = Shot(l, w, h, font, star, "${l}_${tag}_x${if (font == 1f) "10" else "13"}${if (star == "Golden Sun") "" else "_" + star.substringBefore(' ')}")
                shot = s
                if (pictures != null) settleLoads() else frames(12)
                val where = s.name
                val all = texts().joinToString(" | ").lowercase()
                if (star.lowercase() !in all) bad += "$where: the game's name is missing"
                val bs = buttons()
                if (bs.size < 6) bad += "$where: only ${bs.size} keys"
                val screen = Rect(0f, 0f, w.value, h.value)
                val rects = bs.map { words(it) to it.boundsInRoot }
                for ((name, r) in rects) {
                    if (r.left < -0.5f || r.top < -0.5f || r.right > screen.right + 0.5f || r.bottom > screen.bottom + 0.5f) bad += "$where: '$name' is off the screen $r"
                    if (r.width < 24f || r.height < 24f) bad += "$where: '$name' is too small to touch (${r.width} x ${r.height})"
                }
                for (i in rects.indices) for (j in i + 1 until rects.size) {
                    val a = rects[i].second; val b = rects[j].second
                    val ow = minOf(a.right, b.right) - maxOf(a.left, b.left); val oh = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
                    if (ow > 1f && oh > 1f) bad += "$where: '${rects[i].first}' and '${rects[j].first}' overlap"
                }
                for (key in listOf("Achievements", "Next category", "Previous category", "Dashboard"))
                    if (rects.none { it.first.contains(key, ignoreCase = true) }) bad += "$where: no $key key"
                if (pictures != null) save(s)
            }
        }
        assertTrue(bad.take(40).joinToString("\n"), bad.isEmpty())
    }

    @Test fun theKeysDoWhatTheySay() {
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        SecondScreenShown.value = true
        for (l in listOf(HomeLayout.TV, HomeLayout.HERO, HomeLayout.SIDE, HomeLayout.GRID)) { // one of each arrangement
            shot = Shot(l, 553.dp, 482.dp, 1f, "Golden Sun", "keys_$l"); frames(12)
            val at = sorted.indexOfFirst { it.name == "Golden Sun" }
            log.clear()
            tap("Next category"); tap("Previous category"); tap("Achievements"); tap("Add to favorites")
            assertEquals("$l", listOf("category 1", "category -1", "achievements Golden Sun", "favorite Golden Sun"), log.toList())
            // a game beside it: a tap goes to it; the one you're on: its window
            log.clear()
            tap(sorted[at + 1].name.let { gameDisplayName(it) }); tap("Golden Sun")
            assertEquals("$l", listOf("select ${at + 1}", "open"), log.toList())
            // the controller comes here and finds a key
            assertTrue("$l: SecondPad has somewhere to go", SecondPad.enter())
            assertNotNull(SecondPad.focused); SecondPad.leave()
            // the dashboard is one key away
            TwinScreens.dashboard = false
            tap("Dashboard"); assertTrue("$l", TwinScreens.dashboard); TwinScreens.dashboard = false
        }
        // Play: the first key by its own word in each look ("Play", "Start", "Power on" ...) - its place is the key after the category's
        shot = Shot(HomeLayout.SHELF, 553.dp, 482.dp, 1f, "Golden Sun", "keys_play"); frames(12)
        log.clear()
        val play = buttons().first { n -> words(n).let { it.isNotBlank() && it.lowercase() in setOf("play", "start", "continue") } }
        compose.onAllNodes(SemanticsMatcher("play") { it.id == play.id }, useUnmergedTree = true)[0].performTouchInput { click() }; frames(6)
        assertEquals(listOf("play Golden Sun"), log.toList())
    }

    /** 837: every layout's stage keeps its picture inside the box it is given, big enough to see and to tap, whatever the box. */
    @Test fun everyStageKeepsItsPictureInside() {
        val staged = halves.filter { lowerStage(it) != null }
        // every half is dressed: a stage for its picture, or (the three walls of covers) what the wall stands on
        for (l in halves) assertTrue("$l has a scene", lowerStage(l) != null || (l.lowerKind == LowerKind.GRID && lowerWallDressed(l)))
        assertEquals(halves.size - 3, staged.size)
        lowerWallCells(200f, 4, 6, 50f, 70f, 6f).let { cs ->
            assertEquals(6, cs.size); assertEquals(Rect(0f, 27f, 50f, 97f), cs[0]); assertEquals(Rect(56f, 103f, 106f, 173f), cs[5])
            assertTrue(cs.all { it.top >= 0f && it.bottom <= 200f })
        }
        assertTrue(lowerWallCells(200f, 0, 6, 50f, 70f, 6f).isEmpty()); assertTrue(lowerWallCells(200f, 4, 0, 50f, 70f, 6f).isEmpty())
        for (l in listOf(HomeLayout.TV, HomeLayout.CRATE, HomeLayout.ARCADE, HomeLayout.SHELF, HomeLayout.DISCS, HomeLayout.CINEMA, HomeLayout.TERMINAL, HomeLayout.CIRCUIT))
            assertTrue("$l has a scene", lowerStage(l) != null)
        // the art's box in a tall half, a low one, a banner's and a list's - at 1 and 2.75 px to the dp
        val boxes = listOf(212f to 250f, 246f to 150f, 529f to 210f, 616f to 110f, 258f to 150f, 300f to 96f)
        for (l in staged) for ((w, h) in boxes) for (dp in listOf(1f, 2.75f)) {
            val box = Size(w * dp, h * dp)
            val r = lowerStage(l)!!.slot(box, dp)
            val where = "$l in $w x $h dp at x$dp: $r"
            assertTrue("inside its box - $where", r.left >= -0.5f && r.top >= -0.5f && r.right <= box.width + 0.5f && r.bottom <= box.height + 0.5f)
            assertTrue("big enough to tap (24 dp) and to see - $where", r.width >= 40f * dp && r.height >= 40f * dp)
            if (lowerStage(l)!!.round) assertEquals("a disc is round - $where", r.width, r.height, 0.5f)
        }
        // the helpers: the same dots every time, a fitted rect inside its room
        assertEquals(lowerNoise(7), lowerNoise(7), 0f); assertTrue((0 until 200).all { lowerNoise(it) in 0f..1f }); assertTrue((0 until 50).map { lowerNoise(it) }.toSet().size > 40)
        Rect(10f, 20f, 210f, 120f).fitted(1f).let { assertEquals(100f, it.width, 0.01f); assertEquals(100f, it.height, 0.01f); assertEquals(60f, it.left, 0.01f); assertEquals(20f, it.top, 0.01f) }
        Rect(0f, 0f, 100f, 300f).fitted(2f, ay = 1f).let { assertEquals(100f, it.width, 0.01f); assertEquals(50f, it.height, 0.01f); assertEquals(250f, it.top, 0.01f) }
        assertEquals("3 / 12", lowerPlace(2, 12)); assertEquals("1 / 1", lowerPlace(0, 1)); assertEquals("12 / 12", lowerPlace(40, 12))
    }

    @Test fun aCategoryChangeNeverReplaysAnything() {
        // rule 14: the half has no entrance, fade or slide to replay - the games swap in place
        val src = File("src/main/java/com/shelf/launcher/ui/LowerHalf.kt").readText().substringAfter("internal enum class LowerKind")
        for (w in listOf("AnimatedContent", "AnimatedVisibility", "animateFloatAsState", "Animatable(", "Crossfade", "TextOverflow.Ellipsis"))
            assertFalse("$w in LowerHalf.kt", w in src)
        // 837: nor do the scenes - no clock, no animation, nothing that moves
        val scenes = File("src/main/java/com/shelf/launcher/ui/LowerScenes.kt").readText().substringAfter("internal class LowerTag")
        for (w in listOf("AnimatedContent", "animateFloatAsState", "Animatable(", "withFrameNanos", "rememberInfiniteTransition", "LaunchedEffect", "currentTimeMillis", "TextOverflow.Ellipsis"))
            assertFalse("$w in LowerScenes.kt", w in scenes)
        // and the second screen asks for it before the dashboard, after the two-screen layouts' own
        val host = File("src/main/java/com/shelf/launcher/ui/LauncherScreen.kt").readText()
        assertTrue(host.indexOf("TwinScreens.ctx?.let { TwinSecondScreen(it) }") < host.indexOf("LowerHalfScreen(lowerCtx())"))
        assertTrue("lowerHalfOn(state.appearance.homeLayout) && SecondScreenShown.value && !TwinScreens.dashboard" in host)
        assertTrue("the way back from the dashboard", "(state.appearance.homeLayout.isTwin || lowerHalfOn(state.appearance.homeLayout)) && TwinScreens.dashboard" in host)
    }
}
