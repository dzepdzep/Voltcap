package com.shelf.launcher.ui

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.CategoryTileStyle
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAward
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.ShelfTheme
import org.junit.Assert.assertEquals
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

/** 884: the Flip 2 findings of qa-883 (D862-D869). CLOUD RENDER. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
internal class Fix884RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private var layout by mutableStateOf(HomeLayout.GRID)
    private var art by mutableStateOf<Map<String, GameArt>>(emptyMap())
    private var focus by mutableIntStateOf(1)
    private var theme by mutableStateOf(AppTheme.LOBBY)
    private var tiles by mutableStateOf(CategoryTileStyle.TILES)
    private var games = listOf("Chrono Trigger" to "SNES", "Jet Grind Radio" to "DC", "Lumines" to "PSP", "Pikmin" to "GC", "Shenmue" to "DC", "Okami" to "PS2", "Rez" to "PS2", "Ico" to "PS2")
        .mapIndexed { i, (n, p) -> Game(n, p, 30 * i, SourceType.ROM, romPath = "/r/$i.rom") }
    private val dead = games.associate { it.stableKey to GameArt(gridUrl = "file:///nowhere/884/${it.name.replace(' ', '_')}.png", heroUrl = null) }

    @org.junit.Before fun start() { Features.warmUiStores(); TestHooks.previewOnly = true; StyleArtFailed.clear(); AwardShine.awards = emptyMap(); StepPace.key(false, 0) }
    @org.junit.After fun end() { StyleArtFailed.clear(); AwardShine.awards = emptyMap(); StepPace.key(false, 0) }

    private fun frames(n: Int, sleep: Long = 0) = repeat(n) {
        if (sleep > 0) Thread.sleep(sleep)
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun shot(): Bitmap = hardwareShot(host!!)
    /** The share of [a]'s rows [from]..[to] (0..1 of the height) that looks different in [b]. */
    private fun differs(a: Bitmap, b: Bitmap, from: Float = 0f, to: Float = 1f): Float {
        val y0 = (a.height * from).toInt(); val h = (a.height * to).toInt() - y0
        val p = IntArray(a.width * h); val q = IntArray(a.width * h)
        a.getPixels(p, 0, a.width, 0, y0, a.width, h); b.getPixels(q, 0, a.width, 0, y0, a.width, h)
        return p.indices.count { i -> (0..16 step 8).any { kotlin.math.abs((p[i] shr it and 255) - (q[i] shr it and 255)) > 12 } } / p.size.toFloat()
    }

    private fun home() {
        compose.mainClock.autoAdvance = false
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val media = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        compose.setContent {
            val st = LauncherUiState(games = games, focusedIndex = focus, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = layout))
            val type = st.appearance.cardArtFor()
            ShelfLauncherTheme { androidx.compose.runtime.key(layout, art) { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) {
                host = androidx.compose.ui.platform.LocalView.current.rootView
                androidx.compose.runtime.CompositionLocalProvider(LocalTitleOptions provides LocalTitleOptions.current.copy(masteredStyle = com.shelf.launcher.data.MasteredStyle.BORDER)) { when (layout) {
                    HomeLayout.CLASSIC -> GameDock(games = games, art = art, focusedIndex = focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(), onFocus = {}, onLaunch = {}, onOpenOptions = {},
                        onViewAchievements = {}, awards = emptyMap(), favorites = emptySet(), onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS,
                        badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = 0, loopStep = 0, cardArtType = type)
                    HomeLayout.HERO -> HeroCarouselLayer(games = games, focused = focus, page = 0, coverFor = { art[it.stableKey]?.gridUrl }, info = null, categoryLabel = "All", onSelect = {}, onOpen = {}, onPage = {},
                        onOpenAchievements = {}, onOpenScreenshot = { _, _ -> }, onOpenGuide = {}, onLoadMedia = {})
                    HomeLayout.GRID -> HomeGameGrid(games = games, focus = focus, art = art, overrides = emptyMap(), physicalMedia = media, screenshots = emptyMap(), cardArtType = type,
                        onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {}, modifier = Modifier.fillMaxSize())
                    else -> StyleHome(layout, st, art, emptyList(), actions)
                } }
            } } }
        }
    }

    /** D868: a cover that can't be read left an empty tile / card / case; now the home looks as it does for games without a cover. */
    @Test fun aDeadCoverLooksLikeNoCover() {
        home(); val bad = mutableListOf<String>()
        for (l in listOf(HomeLayout.GRID, HomeLayout.CLASSIC, HomeLayout.HERO, HomeLayout.CASEFLOW, HomeLayout.CHAN, HomeLayout.STACKS)) {
            compose.runOnUiThread { layout = l; art = emptyMap() }; frames(50, 8); val none = shot()
            StyleArtFailed.clear(); compose.runOnUiThread { art = dead }; frames(90, 10); val gone = shot()
            java.io.File("build/fix884").mkdirs()
            for ((n, b) in listOf("none" to none, "dead" to gone)) java.io.FileOutputStream("build/fix884/${l.name}_$n.png").use { b.compress(Bitmap.CompressFormat.PNG, 90, it) }
            val d = differs(none, gone)
            println("884 dead cover $l: $d"); if (d > 0.02f) bad += "$l $d"
        }
        assertTrue("not as without a cover: $bad", bad.isEmpty())
    }

    /** D869: the mastered game's golden border stood on pictures only, never on a drawn cover. */
    @Test fun theGoldenBorderIsOnDrawnCoversToo() {
        home(); val bad = mutableListOf<String>()
        for (l in listOf(HomeLayout.GRID, HomeLayout.HERO, HomeLayout.CHAN, HomeLayout.LIBRARY)) {
            compose.runOnUiThread { AwardShine.awards = emptyMap(); layout = l }; frames(50, 8); val plain = shot()
            compose.runOnUiThread { AwardShine.awards = games.associate { it.stableKey to RaAward.MASTERED } }; frames(20); val gold = shot()
            java.io.File("build/fix884").mkdirs()
            java.io.FileOutputStream("build/fix884/${l.name}_gold.png").use { gold.compress(Bitmap.CompressFormat.PNG, 90, it) }
            val d = differs(plain, gold)
            println("884 gold $l: $d"); if (d < 0.004f) bad += "$l $d"
        }
        assertTrue("no golden border: $bad", bad.isEmpty())
    }

    /** D866: with the key held (a step every 50 ms) the shelf stood still; the case you pass rises a little out of the row, and only a little. */
    @Test fun theShelfMovesWhileTheKeyIsHeld() {
        games = (1..60).map { Game("Game number $it", "PS2", 6 * it, SourceType.ROM, romPath = "/r/$it.iso") }
        layout = HomeLayout.SHELF; focus = 4; home(); frames(90, 5)
        // (Any later, and the cases from before the key was held are still sinking back.)
        StepPace.key(true, 0); for (i in 5..30) { StepPace.key(true, 1); compose.runOnUiThread { focus = i }; frames(3) }
        val dir = java.io.File("build/fix884").apply { mkdirs() }
        var before = shot()
        val moved = (31..34).map { i ->
            StepPace.key(true, 1); compose.runOnUiThread { focus = i }; frames(3); val b = shot()
            java.io.FileOutputStream(java.io.File(dir, "held_$i.png")).use { b.compress(Bitmap.CompressFormat.PNG, 90, it) }
            differs(before, b, 0.1f, 0.88f).also { before = b }
        }
        println("884 shelf held: $moved")
        assertTrue("the shelf stands still: $moved", moved.all { it > 0.002f })
        assertTrue("more than a little: $moved", moved.all { it < 0.1f })
        // Let go: the whole pull-out.
        StepPace.key(false, 0); frames(70); val out = shot()
        java.io.FileOutputStream(java.io.File(dir, "held_out.png")).use { out.compress(Bitmap.CompressFormat.PNG, 90, it) }
        assertTrue("the case doesn't come out", differs(before, out, 0.1f, 0.88f) > 0.02f)
    }

    /** D862, D864, D865: dark writing on the light theme's category page, in all three tile looks; white as ever on a dark one. */
    @Test fun categoryNamesReadInTheLightTheme() {
        compose.mainClock.autoAdvance = false
        val list = listOf("All games", "Nintendo 64", "Dreamcast").mapIndexed { i, n -> CategoryTile(n, n, "${i + 4} games", emptyList(), 40 * i) }
        var page = Color.Unspecified; var accent = Color.Unspecified
        compose.setContent { ShelfLauncherTheme(appTheme = theme) { page = ShelfTheme.background; accent = themeAccentOnPicture()
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color.Black)) { CategoryScreen(list, 0, {}, style = tiles) } } }
        val weak = mutableListOf<String>()
        for (t in listOf(CategoryTileStyle.TILES, CategoryTileStyle.COMPACT)) for (th in listOf(AppTheme.LOBBY, AppTheme.EMBER)) {
            compose.runOnUiThread { tiles = t; theme = th }; frames(30)
            java.io.File("build/fix884").mkdirs(); java.io.FileOutputStream("build/fix884/cat_${th}_$t.png").use { shot().compress(Bitmap.CompressFormat.PNG, 90, it) }
            for (w in listOf("All games", "Nintendo 64", "Dreamcast", "5 games")) {
                val ink = TextContrast883.inkOf(compose.onAllNodesWithText(w, useUnmergedTree = true).onFirst().fetchSemanticsNode())!!.second
                val q = TextContrast883.ratio(ink.compositeOver(page), page)
                if (q < 4.0) weak += "$th $t '$w' $q"
                if (th == AppTheme.EMBER && w == "Dreamcast") assertEquals(Color.White, ink)
            }
        }
        assertTrue(weak.joinToString(), weak.isEmpty())
        assertEquals("dark themes as before", accentOnPicture(AppTheme.EMBER.colors.accent), accent)
        assertTrue(TextContrast883.ratio(accentOnPicture(AppTheme.LOBBY.colors.accent, light = true), Color(0xFF707070)) >= 3.0) // (the grey the Flip 2 showed under the line)
    }

    /** D863: the vault is dark in every theme; the light theme's deep blue was its writing colour there. */
    @Test fun theVaultsAccentReadsOnItsDarkGround() {
        val c = vaultFamilyColors(AppTheme.LOBBY.colors, null)
        assertTrue("the ? button", TextContrast883.ratio(c.accent, c.surfaceRaised) >= 3.0)
        val q = TextContrast883.ratio(c.accent, Color(0xFF12161D))
        assertTrue("$q", q >= 4.5)
        assertEquals(AppTheme.EMBER.colors, vaultFamilyColors(AppTheme.EMBER.colors, null))
    }

    /** D867: Case flow opened a category on an empty case - only its first games were ready, not the one it opens on. */
    @Test fun theGameACategoryOpensOnIsReadyFirst() {
        assertEquals(listOf(30, 31, 29, 32), aroundLanding(30, 60, 4, loop = false))
        assertEquals(listOf(0, 1, 2, 3), aroundLanding(0, 60, 4, loop = false))
        assertEquals(listOf(0, 1, 59, 2), aroundLanding(0, 60, 4, loop = true))
        assertEquals(listOf(2, 0, 1), aroundLanding(9, 3, 8, loop = true))
        assertEquals(emptyList<Int>(), aroundLanding(0, 0, 8, loop = true))
        assertTrue(listOf(HomeLayout.CASEFLOW, HomeLayout.STACKS, HomeLayout.SHOP).all { caseHome(it) } && !caseHome(HomeLayout.GRID))
    }
}
