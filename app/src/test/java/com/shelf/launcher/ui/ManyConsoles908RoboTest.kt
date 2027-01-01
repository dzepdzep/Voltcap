package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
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

/**
 * 908 (D137, Thor 31 Dec: Case stacks with Right held, "All" 91-99 % of the frames late, one console 18 %): what the screen's own thread spends
 * per step with many consoles against one. CLOUD, not hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w790dp-h444dp-land-xhdpi")
class ManyConsoles908RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var focus by mutableIntStateOf(0)
    private var many by mutableStateOf(false)
    private val consoles = listOf("SNES", "PS1", "GBA", "N64", "Dreamcast", "GameCube", "PS2", "NES", "Genesis", "PSP", "Saturn", "Wii", "3DS", "NDS", "Switch", "GB")
    private fun lib(all: Boolean) = (0 until 64).map { val p = if (all) consoles[it % consoles.size] else "SNES"; Game("Game number $it", p, it, SourceType.ROM, romPath = "/$all/$it.rom") }
    private val libs = mapOf(false to lib(false), true to lib(true))
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun cpu() = java.lang.management.ManagementFactory.getThreadMXBean().currentThreadCpuTime / 1e6

    private fun held(layout: HomeLayout, all: Boolean): Pair<List<Double>, Int> {
        compose.runOnUiThread { focus = 0; many = all }; frames(60); Thread.sleep(300); frames(20)
        val before = MainThreadPictures.made
        val out = ArrayList<Double>()
        // (VOLTCAP_PROF=1: where the screen's thread is, sampled -> app/build/prof908_*.txt)
        val main = Thread.currentThread(); var on = System.getenv("VOLTCAP_PROF") != null; val inc = HashMap<String, Int>(); var n = 0
        val sampler = if (on) kotlin.concurrent.thread { while (on) { Thread.sleep(1); val st = main.stackTrace; if (st.none { "shelf.launcher.ui.ManyConsoles908RoboTest" in it.className && it.methodName == "frames" }) continue; n++
            st.map { it.className.substringAfterLast('.') + "." + it.methodName + (if ("shelf" in it.className) ":" + it.lineNumber else "") }.toSet().forEach { k -> inc.merge(k, 1, Int::plus) } } } else null
        repeat(40) { compose.runOnUiThread { StepPace.mark(); focus++ }; repeat(3) { val t = cpu(); frames(1); out += cpu() - t; Thread.sleep(8) } }
        on = false; sampler?.join(); if (n > 0) java.io.File("build/prof908_${layout}_$all.txt").writeText("$n\n" + inc.entries.sortedByDescending { it.value }.take(400).joinToString("\n") { "${it.value * 100 / n}% ${it.key}" })
        println("908 $layout ${if (all) "all" else "one"}: mean ${"%.1f".format(out.average())} p90 ${"%.1f".format(out.sorted()[108])} max ${"%.1f".format(out.max())} ms; pictures on the screen's thread ${MainThreadPictures.made - before}")
        return out to MainThreadPictures.made - before
    }

    @Test fun manyConsolesMakeNoPicturesOnTheScreensThread() {
        com.shelf.launcher.data.Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        var layout by mutableStateOf(HomeLayout.STACKS)
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = libs.values.flatten().associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize()) {
            StyleHome(layout, LauncherUiState(games = libs.getValue(many), focusedIndex = focus, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = layout)), emptyMap(), emptyList(), actions)
        } } }
        val bad = ArrayList<String>()
        for (l in listOf(HomeLayout.STACKS, HomeLayout.CASEFLOW, HomeLayout.SHOP)) {
            compose.runOnUiThread { layout = l }
            for (all in listOf(false, true)) held(l, all).let { if (it.second > 0) bad += "$l ${if (all) "all" else "one"}: ${it.second}" }
        }
        assertTrue("made on the screen's thread: $bad", bad.isEmpty())
    }

    /** 912 (D137 / D954): going over the same games again and again, what is painted anew. VOLTCAP_AGAIN=1 prints it. */
    @Test fun goingOverTheSameGamesAgainPaintsNothingAgain() {
        com.shelf.launcher.data.Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        many = true
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = libs.values.flatten().associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize()) {
            StyleHome(HomeLayout.STACKS, LauncherUiState(games = libs.getValue(true), focusedIndex = focus, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = HomeLayout.STACKS)), emptyMap(), emptyList(), actions)
        } } }
        val row = libs.getValue(true).sortedBy { it.name } // (as the home sorts them)
        fun ready(i: Int) = row[i].let { SmallFronts.peek(SmallFronts.key(it, com.shelf.launcher.ui.gameDisplayName(it.name), null)) != null }
        frames(40)
        // (Standing still a moment: the names along the row are made ready.)
        for (n in 0 until 100) { frames(5); Thread.sleep(30); if ((1..16).all(::ready)) break }
        assertTrue("not ready ahead: ${(1..16).filterNot(::ready)}", (1..16).all(::ready))
        val os = java.lang.management.ManagementFactory.getOperatingSystemMXBean() as com.sun.management.OperatingSystemMXBean
        val made = ArrayList<Int>(); val blank = ArrayList<Int>()
        for (pass in 1..3) {
            val m = DerivedArt.misses; val c0 = os.processCpuTime; val t0 = cpu()
            repeat(63) { compose.runOnUiThread { StepPace.mark(); focus = if (pass % 2 == 1) focus + 1 else focus - 1 }; repeat(3) { val f0 = System.nanoTime(); frames(1); Thread.sleep((16 - (System.nanoTime() - f0) / 1000000).coerceIn(1, 16)) }; if (!ready(focus)) blank += focus } // (923: at a display's pace, 16 ms a frame; twice as fast as any handheld holds a direction before)
            made += DerivedArt.misses - m
            println("912 pass $pass: made ${made.last()}, screen's thread ${"%.0f".format(cpu() - t0)} ms, everything ${(os.processCpuTime - c0) / 1000000} ms")
            frames(20); Thread.sleep(300)
        }
        assertTrue("passed as empty cases: $blank", blank.isEmpty())
        // (Before 912: 350, 299 and 286 - the case sides and the drawn fronts pushed each other out of one store.)
        // (After: 121 and 106 alone, 175 and 158 in the whole suite's run on a slower computer.)
        assertTrue("painted again on every pass: $made", made[1] < 220 && made[2] < 220)
    }

    /** 920 (D965): a front only wanted small is drawn small - the same drawing - and the big one is neither made nor kept. */
    @Test fun aFarGamesFrontIsDrawnSmallAndNothingElseIsKept() {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        com.shelf.launcher.data.Features.warmUiStores(); DerivedArt.clear()
        val row = libs.getValue(true).distinctBy { it.platform }
        kotlinx.coroutines.runBlocking { warmCaseFaces(ctx, row.map { CaseWarm(it, null, emptyList(), false) }, smallOnly = true) }
        val bad = ArrayList<String>()
        val far = row.associateWith { SmallFronts.peek(SmallFronts.key(it, gameDisplayName(it.name), null))?.copy(android.graphics.Bitmap.Config.ARGB_8888, false) }
        for (g in row) {
            val title = gameDisplayName(g.name); val spec = CaseCatalog.forGame(g); val tpl = caseTemplateOf(g.platform, spec)
            val fit = tpl?.takeIf { it.isOwn() && com.shelf.launcher.data.Features.ownCaseFit.state.value }?.fitTo(SGDB_COVER_ASPECT)
            val pic = kotlinx.coroutines.runBlocking { consoleBitmap(ctx, g.platform) }; val shape = drawnFrontShape(tpl, fit, spec, case3dAspect(g, false))
            val first = far[g]
            if (first == null) { bad += "${g.platform}: no small front"; continue }
            if (DerivedArt.peekNamed<android.graphics.Bitmap>(drawnFrontKey(title, g.platform, pic != null, shape)) != null) bad += "${g.platform}: the big drawing was kept"
            // the same picture as the big one made small
            val key = SmallFronts.key(g, title, null)
            SmallFronts.clear(); kotlinx.coroutines.runBlocking { warmCaseFaces(ctx, listOf(CaseWarm(g, null, emptyList(), false))) }
            val whole = SmallFronts.peek(key)!!
            if (kotlin.math.abs(first.height - whole.height) > 1) { bad += "${g.platform}: ${first.height} high, not ${whole.height}"; continue }
            var sum = 0L; var n = 0
            for (y in 0 until minOf(first.height, whole.height) step 3) for (x in 0 until minOf(first.width, whole.width) step 3) {
                val a = first.getPixel(x, y); val b = whole.getPixel(x, y); n += 3
                for (sh in intArrayOf(0, 8, 16)) sum += kotlin.math.abs((a shr sh and 255) - (b shr sh and 255))
            }
            if (sum / n.toFloat() > 6f) bad += "${g.platform}: looks different (${sum / n.toFloat()})"
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** Every home, many consoles: what reads or scales a picture on the screen's thread while you go along. VOLTCAP_PICS=1 -> app/build/pics908.txt */
    /** 917 (D954): the first time through the row too, no case is an empty colour: every console has its front without a name from the start. */
    @Test fun everyConsoleHasSomethingToShowFromTheStart() {
        val row = libs.getValue(true)
        SmallFronts.clear()
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = row.associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize()) {
            StyleHome(HomeLayout.STACKS, LauncherUiState(games = row, focusedIndex = 0, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = HomeLayout.STACKS)), emptyMap(), emptyList(), actions)
        } } }
        val t = System.nanoTime()
        fun missing() = row.distinctBy { it.platform }.filter { g ->
            val spec = CaseCatalog.forGame(g); val tpl = caseTemplateOf(g.platform, spec)
            val fit = tpl?.takeIf { it.isOwn() && com.shelf.launcher.data.Features.ownCaseFit.state.value }?.fitTo(SGDB_COVER_ASPECT)
            listOf(true, false).none { SmallFronts.peek(SmallFronts.standKey(g.platform, it, drawnFrontShape(tpl, fit, spec, case3dAspect(g, false)))) != null }
        }
        while (missing().isNotEmpty() && System.nanoTime() - t < 20e9) { frames(2); Thread.sleep(20) }
        assertTrue("no front yet: ${missing().map { it.platform }}", missing().isEmpty())
    }

    @Test fun survey() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_PICS") != null)
        com.shelf.launcher.data.Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        var layout by mutableStateOf(HomeLayout.STACKS); many = true
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = libs.values.flatten().associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize()) {
            val st = LauncherUiState(games = libs.getValue(true), focusedIndex = focus, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = layout))
            if (layout == HomeLayout.CLASSIC) GameDock(games = st.games, art = emptyMap(), focusedIndex = focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(), onFocus = {}, onLaunch = {}, onOpenOptions = {},
                onViewAchievements = {}, awards = emptyMap(), favorites = emptySet(), onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS,
                badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = 0, loopStep = 0, cardArtType = com.shelf.launcher.data.CardArtType.COVER)
            else StyleHome(layout, st, emptyMap(), emptyList(), actions)
        } } }
        val out = java.io.File("build/pics908.txt"); out.writeText("")
        val main = Thread.currentThread()
        val want = System.getenv("VOLTCAP_PICS").orEmpty().split(",")
        for (l in HomeLayout.pickable.filter { it !in listOf(HomeLayout.TILES, HomeLayout.HERO, HomeLayout.GRID, HomeLayout.TV) && (want == listOf("1") || it.name in want) }) {
            compose.runOnUiThread { layout = l; focus = 0 }; frames(50); Thread.sleep(150); frames(10)
            var on = true; val hits = HashMap<String, Int>(); var n = 0; val own = HashMap<String, Int>()
            val t = kotlin.concurrent.thread { while (on) { Thread.sleep(1); val st = main.stackTrace; if (st.none { it.methodName == "frames" }) continue; n++
                st.filter { "shelf.launcher" in it.className && "908" !in it.className }.map { it.className.substringAfterLast('.') + "." + it.methodName + ":" + it.lineNumber }.toSet().forEach { k -> own.merge(k, 1, Int::plus) }
                if (st.take(12).any { e -> listOf("BitmapFactory", "AssetManager", "ImageDecoder", "FileInputStream", "android.graphics.Bitmap", "BitmapNatives", "SharedPreferences").any { it in e.className } })
                    hits.merge(st.filter { "shelf.launcher" in it.className && "908" !in it.className }.take(2).joinToString(" < ") { it.className.substringAfterLast('.') + ":" + it.lineNumber }, 1, Int::plus) } }
            val c = cpu(); repeat(20) { compose.runOnUiThread { StepPace.mark(); focus++ }; repeat(3) { frames(1); Thread.sleep(3) } }; val per = (cpu() - c) / 60
            on = false; t.join()
            if (want != listOf("1")) java.io.File("build/own908_$l.txt").writeText(own.entries.sortedByDescending { it.value }.take(80).joinToString("\n") { "${it.value * 100 / n.coerceAtLeast(1)}% ${it.key}" })
            out.appendText("$l ${"%.1f".format(per)} ms a frame, pictures ${hits.values.sum() * 100 / n.coerceAtLeast(1)}% " + hits.entries.sortedByDescending { it.value }.take(4).joinToString("; ") { "${it.value} ${it.key}" } + "\n")
        }
    }
}
