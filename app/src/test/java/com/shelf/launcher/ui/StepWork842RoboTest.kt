package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.RaAward
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import org.junit.Assume.assumeTrue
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
 * 842 (D137 / D716): how much a home rebuilds for one step to the next game. The survey of every one: VOLTCAP_STEPS=1, app/build/steps842.txt.
 * Before 842 the five below rebuilt 973-3289 parts a step: every game on screen, on every frame of the glide.
 */
@OptIn(InternalComposeTracingApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class StepWork842RoboTest {
    /** Parts made again in 1.6 s that still count as quiet (a cursor, a clock). */
    private val QUIET = 40

    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var focus by mutableIntStateOf(20)
    private var layout by mutableStateOf(HomeLayout.STACKS)
    private var category by mutableStateOf<String?>(null)
    private fun frames(n: Int) = repeat(n) { if (shimmer) EffectClock.shimmer.floatValue += 0.016f; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    @Test fun survey() {
        assumeTrue(System.getenv("VOLTCAP_STEPS") != null)
        java.io.File("build/steps842.txt").writeText(steps(HomeLayout.pickable).sortedByDescending { it.second }.joinToString("\n") { "${it.second} ${it.third}" })
    }
    @Test fun surveyAtRest() {
        assumeTrue(System.getenv("VOLTCAP_STEPS") != null)
        java.io.File("build/rest842.txt").writeText(steps(HomeLayout.pickable, rest = true).sortedByDescending { it.second }.joinToString("\n") { "${it.second} ${it.third}" })
    }

    @Test fun aStepRebuildsOnlyWhatMoves() {
        val most = mapOf(HomeLayout.GRID to 500, HomeLayout.TV to 500, HomeLayout.SHELF to 1100, HomeLayout.SHOP to 800, HomeLayout.SIDE to 600, HomeLayout.CIRCUIT to 600, HomeLayout.CUSTOM to 650,
            HomeLayout.CLASSIC to 900, HomeLayout.HERO to 700)
        val over = steps(most.keys.toList()).filter { it.second > most.getValue(it.first) }
        org.junit.Assert.assertTrue("rebuilt per step: " + over.joinToString("\n") { "${it.second} ${it.third}" }, over.isEmpty())
    }

    @androidx.compose.runtime.Composable private fun Home(st: LauncherUiState, actions: StyleActions) {
        val g = st.games; val art = st.appearance.cardArtFor()
        when (layout) {
            HomeLayout.CLASSIC -> androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = true)) {
                GameDock(games = g, art = emptyMap(), focusedIndex = focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(), onFocus = {}, onLaunch = {}, onOpenOptions = {},
                    onViewAchievements = {}, awards = awards, favorites = emptySet(), onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS,
                    badgeNextToTitle = false, recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = 0, loopStep = 0, cardArtType = art)
            }
            HomeLayout.TILES -> TileHomeRow(games = g, art = emptyMap(), artOverrides = emptyMap(), focusedIndex = focus, raProgress = emptyMap(), favorites = emptySet(), cardArtType = art,
                cardSize = st.appearance.cardSize, dimmed = false, onFocus = {}, onOpen = {}, loop = false, loopTick = 0, loopStep = 0)
            HomeLayout.HERO -> Box(Modifier.fillMaxSize()) { HeroCarouselLayer(games = g, focused = focus, page = 0, coverFor = { null }, info = null, categoryLabel = "All", onSelect = {}, onOpen = {}, onPage = {},
                onOpenAchievements = {}, onOpenScreenshot = { _, _ -> }, onOpenGuide = {}, onLoadMedia = {}) }
            HomeLayout.GRID -> HomeGameGrid(games = g, focus = focus, art = emptyMap(), overrides = emptyMap(), physicalMedia = st.physicalMedia, screenshots = emptyMap(), cardArtType = art,
                onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {}, modifier = Modifier.fillMaxSize())
            HomeLayout.TV -> TvRoomHome(games = g, focus = focus, art = emptyMap(), overrides = emptyMap(), screenshots = emptyMap(), videoUrls = emptyMap(), metadata = emptyMap(),
                playtime = emptyMap(), lastPlayed = emptyMap(), nowPlaying = null, videoSound = false, onSelect = {}, onOpen = {}, onNeedMedia = {}, cardArtType = art, modifier = Modifier.fillMaxSize())
            else -> StyleHome(layout, st, emptyMap(), emptyList(), actions)
        }
    }

    /** D717: Grid and TV room made every game again ~20 times a second while you only looked at them. */
    @Test fun atRestNothingIsRebuiltOverAndOver() {
        val over = steps(listOf(HomeLayout.GRID, HomeLayout.TV, HomeLayout.TILES, HomeLayout.SIDE, HomeLayout.SPOT, HomeLayout.CIRCUIT, HomeLayout.HERO_TILES, HomeLayout.LIBRARY, HomeLayout.MEMCARD, HomeLayout.SHOP, HomeLayout.POCKET_RIBBON), rest = true).filter { it.second > QUIET }
        org.junit.Assert.assertTrue("rebuilt in 1.6 s at rest: " + over.joinToString("\n") { "${it.second} ${it.third}" }, over.isEmpty())
    }

    private var awards by mutableStateOf<Map<String, RaAward>>(emptyMap())
    /** 844 (D730): a mastered game's golden frame made its whole card again ~24 times a second while you only looked at it. */
    @Test fun aMasteredGameIsNotRebuiltByItsShimmer() {
        awards = (1..60).associate { "/r/$it.iso" to RaAward.MASTERED } + (1..60).associate { Game("Game number $it", "PS2", it, SourceType.ROM, romPath = "/r/$it.iso").stableKey to RaAward.MASTERED }
        shimmer = true
        val r = steps(listOf(HomeLayout.CLASSIC), rest = true).single()
        org.junit.Assert.assertTrue("rebuilt in 1.6 s with the shimmer running: ${r.second} ${r.third}", r.second <= QUIET)
    }
    private var shimmer = false
    private var host: android.view.View? = null

    /** Pictures along a step, to look at: VOLTCAP_FILM=1 -> app/build/film844. */
    @Test fun film() {
        assumeTrue(System.getenv("VOLTCAP_FILM") != null)
        val dir = java.io.File("build/film844").apply { mkdirs() }
        steps(listOf(HomeLayout.CLASSIC, HomeLayout.HERO)) { l, step, f ->
            if (step == 2 && f in listOf(0, 3, 6, 9, 13, 20, 49)) hardwareShot(host!!).let { b -> java.io.File(dir, "${l.name}_%02d.png".format(f)).outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) } }
        }
    }

    /**
     * 845 (D732): the grid that scrolls on glides a column over (it jumped: "Pages: just change" is the default). The tiles look alike, so
     * a jump shows next to no change and a glide shows them on the way.
     */
    @Test fun theGridGlides() = org.junit.Assert.assertTrue("the grid jumps: ${onTheWay()}", onTheWay().max() > 0.08f)

    /** ... unless "just changes" is picked for the layout itself. */
    @Test fun theGridJumpsWhenPicked() {
        val was = Features.layoutAnims.value; val home = MotionPrefs.layout
        try { MotionPrefs.layout = HomeLayout.CHAN; Features.layoutAnims.value = "CHAN.page=NONE"; val seen = onTheWay(); org.junit.Assert.assertTrue("it glides: $seen", seen.max() < 0.05f) }
        finally { Features.layoutAnims.value = was; MotionPrefs.layout = home }
    }

    private var seenOnTheWay: List<Float>? = null
    /** The most of the grid that differs from before the press at any moment of a step, for five steps. */
    private fun onTheWay(): List<Float> = seenOnTheWay ?: run {
        fun shot(): IntArray { val b = hardwareShot(host!!); val k = android.graphics.Bitmap.createScaledBitmap(b, 160, 90, true); return IntArray(160 * 90).also { k.getPixels(it, 0, 160, 0, 0, 160, 90) } }
        var before = IntArray(0); val most = FloatArray(5)
        steps(listOf(HomeLayout.CHAN), start = { before = shot() }) { _, n, f ->
            if (f < 24 && f % 3 == 1) { val now = shot(); most[n] = maxOf(most[n], now.indices.count { kotlin.math.abs((now[it] and 255) - (before[it] and 255)) > 24 } / now.size.toFloat()) }
            if (f == 49) before = shot()
        }
        println("grid, seen on the way: ${most.toList()}"); most.toList().also { seenOnTheWay = it }
    }

    /**
     * 845: where something pops instead of moving. One press on every home, each frame against the one before, in tiles: a tile that gets
     * most of its whole change in one frame, and a big one, popped. VOLTCAP_POPS=1 -> app/build/pops845 (the list, and before / after pictures).
     */
    @Test fun pops() {
        assumeTrue(System.getenv("VOLTCAP_POPS") != null)
        val dir = java.io.File("build/pops845").apply { deleteRecursively(); mkdirs() }
        val want = System.getenv("VOLTCAP_POPS").orEmpty().split(Regex("[ ,]+")); val layouts = HomeLayout.pickable.filter { want == listOf("1") || it.name in want }
        val w = 427; val h = 240; val cols = 32; val rows = 18
        var before = IntArray(0); var film = ArrayList<IntArray>()
        fun shot(): IntArray { val b = hardwareShot(host!!); val k = android.graphics.Bitmap.createScaledBitmap(b, w, h, true); return IntArray(w * h).also { k.getPixels(it, 0, w, 0, 0, w, h) } }
        fun lum(c: Int) = (c shr 16 and 255) * 3 + (c shr 8 and 255) * 6 + (c and 255)
        steps(layouts, start = { before = shot() }) { l, step, f ->
            if (step != 0 || f > 30) return@steps
            if (f == 0) film = arrayListOf(before)
            film += shot()
            if (f == 30) {
                val hits = ArrayList<Triple<Int, Int, Float>>()
                for (t in 0 until cols * rows) {
                    val x0 = t % cols * w / cols; val y0 = t / cols * h / rows; val x1 = x0 + w / cols; val y1 = y0 + h / rows
                    val d = (1 until film.size).map { n -> var q = 0L; for (y in y0 until y1) for (x in x0 until x1) q += kotlin.math.abs(lum(film[n][y * w + x]) - lum(film[n - 1][y * w + x])); q / 10f / ((x1 - x0) * (y1 - y0)) }
                    val top = d.indices.maxBy { d[it] }
                    if (d[top] > 22f && d[top] > 0.6f * d.sum()) hits += Triple(t, top + 1, d[top])
                }
                val byFrame = hits.groupBy { it.second }.maxByOrNull { it.value.size }
                java.io.File(dir, "list.txt").appendText("${hits.size} ${l.name} worst frame ${byFrame?.key} (${byFrame?.value?.size} tiles)\n")
                if (byFrame != null && byFrame.value.size >= 3) {
                    val n = byFrame.key; val o = android.graphics.Bitmap.createBitmap(w * 4, h, android.graphics.Bitmap.Config.ARGB_8888)
                    val marked = film[n].copyOf(); for (q in byFrame.value) { val x0 = q.first % cols * w / cols; val y0 = q.first / cols * h / rows; for (x in x0 until x0 + w / cols) { marked[y0 * w + x] = -0xff01 }; for (y in y0 until y0 + h / rows) marked[y * w + x0] = -0xff01 }
                    listOf(film[n - 1], film[n], marked, film.last()).forEachIndexed { i, p -> o.setPixels(p, 0, w, i * w, 0, w, h) }
                    java.io.File(dir, "${l.name}.png").outputStream().use { o.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
                }
            }
        }
    }

    /**
     * 851 (D741): Right held down, a press every 50 ms as Android repeats it - the row runs behind the game picked. To look at: VOLTCAP_HELD=1 (or homes) ->
     * app/build/held851, each home while it runs (three moments) and at rest.
     */
    @Test fun held() {
        assumeTrue(System.getenv("VOLTCAP_HELD") != null)
        val want = System.getenv("VOLTCAP_HELD").orEmpty().split(Regex("[ ,]+"))
        val dir = java.io.File("build/held851").apply { mkdirs() }
        Features.tileBig.value = "BIG" in want // (TILES BIG = Tile home's Big cover)
        if ("FLIP" in want) { Features.carouselView.value = CarouselView.FLIP; Features.carouselLayouts.value += HomeLayout.CLASSIC.name } // (CLASSIC FLIP = the Record flip preset)
        heldShots(HomeLayout.pickable.filter { want == listOf("1") || it.name in want }) { l, shots ->
            val w = shots[0].width / 2; val h = shots[0].height / 2; val o = android.graphics.Bitmap.createBitmap(w * 2, h * 2, android.graphics.Bitmap.Config.ARGB_8888)
            shots.forEachIndexed { i, b -> android.graphics.Canvas(o).drawBitmap(android.graphics.Bitmap.createScaledBitmap(b, w, h, true), (i % 2 * w).toFloat(), (i / 2 * h).toFloat(), null) }
            java.io.File(dir, "${l.name}${if (TileBig.on) "_BIG" else ""}.png").outputStream().use { o.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
        }
    }

    /** The covers as they come (other tests leave the setting for missing pictures changed: their stand-ins aren't blue). */
    private fun <T> plainCovers(run: () -> T): T { val was = Features.missingArt.value; Features.missingArt.value = Features.MissingArt.AUTOMATIC; try { return run() } finally { Features.missingArt.value = was } }
    /** How much of a picture is cover (the test's covers are blue on a grey ground). */
    private fun covers(b: android.graphics.Bitmap): Float {
        val k = android.graphics.Bitmap.createScaledBitmap(b, 160, 90, true); val p = IntArray(160 * 90).also { k.getPixels(it, 0, 160, 0, 0, 160, 90) }
        return p.count { val u = it and 255; u > (it shr 16 and 255) + 22 && u > (it shr 8 and 255) + 14 } / p.size.toFloat()
    }

    /**
     * 851 (D741, Flip 2): Right held down, the covers were gone - Cinema's and Resume's rows stood empty (0.67, 0.73 of the covers at rest), Blades had no
     * big cover (0.17), Cover details none (0.46), the Voltcap row's wide place was a hole (0.65).
     */
    @Test fun heldKeepsItsCovers() = plainCovers { heldCovers(HomeLayout.CLASSIC, HomeLayout.CINEMA, HomeLayout.ARCTIC, HomeLayout.RESUME, HomeLayout.BLADES, HomeLayout.COVERDETAILS, HomeLayout.CUBE) }
    @Test fun heldKeepsTheBigCover() { val was = Features.tileBig.value; try { Features.tileBig.value = true; plainCovers { heldCovers(HomeLayout.TILES) } } finally { Features.tileBig.value = was } }
    private fun heldCovers(vararg layouts: HomeLayout) {
        val thin = ArrayList<String>()
        // (852: Cinema keeps the row you were on. Left on "Not played yet" - thirty games - by another test, the row came to its end and the home went over to "All" halfway.)
        CinemaNav.cursor.row = 0; CinemaNav.cursor.cols.clear(); CinemaNav.hero = -1
        heldShots(layouts.toList()) { l, shots ->
            val rest = covers(shots[3]); val held = shots.take(3).map { covers(it) / rest }
            println("held $l $held of $rest"); if (rest < 0.02f || held.min() < 0.85f) thin += "$l $held of $rest"
        }
        org.junit.Assert.assertTrue("covers missing while Right is held: $thin", thin.isEmpty())
    }

    /** 851: let go, the Voltcap row's fixed wide place hands over to the row's own wide card: at the same spot, no frame looks different. */
    @Test fun lettingGoDoesNotBlink() = plainCovers {
        val moved = ArrayList<Float>()
        steps(listOf(HomeLayout.CLASSIC), presses = 17, every = 3) { _, n, f ->
            if (n == 16 && f == 2) {
                frames(16); var last: IntArray? = null
                repeat(40) {
                    frames(1); val k = android.graphics.Bitmap.createScaledBitmap(hardwareShot(host!!), 320, 180, true); val now = IntArray(320 * 180).also { p -> k.getPixels(p, 0, 320, 0, 0, 320, 180) }
                    if (System.getenv("VOLTCAP_HELD") != null) java.io.File("build/letgo").apply { mkdirs() }.resolve("%02d.png".format(it)).outputStream().use { o -> hardwareShot(host!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 90, o) }
                    last?.let { b -> moved += now.indices.count { i -> kotlin.math.abs((now[i] and 255) - (b[i] and 255)) > 20 } / now.size.toFloat() }
                    last = now
                }
            }
        }
        println("letting go: $moved"); org.junit.Assert.assertTrue("something blinks as the button is let go: $moved", moved.size == 39 && moved.max() < 0.01f)
    }

    /** 852 (D749): Endless, round to the left past the first game, then a category with one game: Resume ended Voltcap; and a new category's row stands at once. */
    @Test fun resumeStandsAtOnceInANewCategory() = plainCovers {
        var st by mutableStateOf(LauncherUiState(games = (1..40).map { Game("Game number $it", "PS2", it, SourceType.ROM, romPath = "/r/$it.iso") }, focusedIndex = 0, appearance = AppearanceSettings().copy(homeLayout = HomeLayout.RESUME, loopRow = true)))
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) { host = androidx.compose.ui.platform.LocalView.current.rootView; StyleHome(HomeLayout.RESUME, st, emptyMap(), emptyList(), actions) } } }
        frames(50); val all = st.games
        repeat(3) { compose.runOnUiThread { st = st.copy(focusedIndex = (st.focusedIndex - 1).mod(40), loopTick = st.loopTick + 1, loopStep = -1) }; frames(30) }
        compose.runOnUiThread { CategorySlide.markChange(); st = st.copy(games = all.take(1), focusedIndex = 0) }; frames(20)
        compose.runOnUiThread { CategorySlide.markChange(); st = st.copy(games = all, focusedIndex = 20) }; frames(60); val rest = covers(hardwareShot(host!!))
        val seen = ArrayList<Float>(); compose.runOnUiThread { CategorySlide.markChange(); st = st.copy(games = all.drop(2), focusedIndex = 0) }
        repeat(4) { frames(1); seen += covers(hardwareShot(host!!)) / rest }
        println("resume new category $seen of $rest"); org.junit.Assert.assertTrue("the row is empty: $seen of $rest", rest > 0.1f && seen.min() > 0.9f)
    }

    /** 871 (D823, D824, rule 14): L2 back to a category with a remembered game - its row stands at that game from the first frame that shows it. */
    @Test fun aNewCategoryStandsAtItsGameAtOnce() = plainCovers {
        val homes = listOf(HomeLayout.SIDE, HomeLayout.SPOT, HomeLayout.HUB, HomeLayout.BAR, HomeLayout.CIRCUIT, HomeLayout.HERO_TILES, HomeLayout.LIBRARY, HomeLayout.TIMELINE, HomeLayout.FILESELECT, HomeLayout.ARCTIC,
            HomeLayout.CINEMA, HomeLayout.LIVE, HomeLayout.CHAN, HomeLayout.DASH, HomeLayout.RESUME, HomeLayout.NIGHT, HomeLayout.COVERDETAILS, HomeLayout.ARTLIB, HomeLayout.CROSS, HomeLayout.CUSTOM, HomeLayout.POCKET, HomeLayout.CUBE, HomeLayout.MEMCARD, HomeLayout.AIRY, HomeLayout.BUBBLES, HomeLayout.MAGAZINE,
            HomeLayout.CONSOLES, HomeLayout.ORBIT, HomeLayout.PANELS, HomeLayout.CARDS, HomeLayout.HERO, HomeLayout.TV, HomeLayout.TILES, HomeLayout.CLASSIC, HomeLayout.GRID,
            HomeLayout.SHOP, HomeLayout.BLADES, HomeLayout.TWIN_DESK, HomeLayout.TWIN_SHOWCASE).let { some -> // (874)
            if (System.getenv("VOLTCAP_CATSHOT") == "ALL") HomeLayout.pickable else some }
        val dir = System.getenv("VOLTCAP_CATSHOT")?.let { java.io.File("build/catstand871").apply { mkdirs() } }
        fun game(n: Int, sys: String) = Game("$sys game $n", sys, n, SourceType.ROM, romPath = "/$sys/$n.iso")
        val one = (1..60).map { game(it, "PS2") }; val two = (1..45).map { game(it, "GBA") }
        ArcticNav.cursor.row = 0; ArcticNav.cursor.cols.clear(); CinemaNav.cursor.row = 0; CinemaNav.cursor.cols.clear(); CinemaNav.hero = -1
        var st by mutableStateOf(LauncherUiState(games = one, focusedIndex = 1, appearance = AppearanceSettings()))
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false; layout = homes[0]
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) {
            host = androidx.compose.ui.platform.LocalView.current.rootView; Home(st.copy(appearance = st.appearance.copy(homeLayout = layout)), actions) } } } }
        fun shot(name: String): IntArray { val b = hardwareShot(host!!); if (dir != null) java.io.File(dir, "$name.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 90, it) }
            val k = android.graphics.Bitmap.createScaledBitmap(b, 320, 180, true); return IntArray(320 * 180).also { k.getPixels(it, 0, 320, 0, 0, 320, 180) } }
        val late = ArrayList<String>()
        for (l in homes) {
            // (Both categories seen once, as when you come back to one: their pictures load on other threads, on a busy machine after the frames looked at.)
            compose.runOnUiThread { CategorySlide.markChange(); layout = l; focus = 22; st = st.copy(games = two, focusedIndex = 22) }; frames(40); Thread.sleep(60); frames(10)
            compose.runOnUiThread { CategorySlide.markChange(); layout = l; focus = 1; st = st.copy(games = one, focusedIndex = 1) }; frames(if (l == HomeLayout.TERMINAL) 200 else 60)
            compose.runOnUiThread { CategorySlide.markChange(); focus = 22; st = st.copy(games = two, focusedIndex = 22) }
            val seen = (0..3).map { frames(1); shot("${l.name}_$it") }; frames(80); val rest = shot("${l.name}_rest")
            val off = seen.map { f -> f.indices.count { kotlin.math.abs((f[it] and 255) - (rest[it] and 255)) > 24 } / f.size.toFloat() }
            if (dir != null) java.io.File(dir, "list.txt").appendText("$l $off\n"); if (off.drop(2).max() > (if (l == HomeLayout.BUBBLES) 0.12f else 0.05f)) late += "$l $off"
        }
        org.junit.Assert.assertTrue("not at its game at once: $late", late.isEmpty())
    }

    /** 874 (D760, Flip 2): Record flip held - the game in the middle was a miniature, it widened from its spine's shape for longer than a press lasts. */
    @Test fun recordFlipHeldKeepsItsBigGame() = plainCovers {
        val was = Features.carouselView.value; val on = Features.carouselLayouts.value
        try { Features.carouselView.value = CarouselView.FLIP; Features.carouselLayouts.value = on + HomeLayout.CLASSIC.name; heldCovers(HomeLayout.CLASSIC) }
        finally { Features.carouselView.value = was; Features.carouselLayouts.value = on }
    }

    /** 851 (D742, rule 14): L2 / R2 on Consoles - the new games stand there at once; they vanished after one frame and came out of the console again. */
    @Test fun consolesChangesItsCategoryAtOnce() = plainCovers {
        var rest = 0f; val seen = ArrayList<Float>()
        steps(listOf(HomeLayout.CONSOLES), start = { frames(60); rest = covers(hardwareShot(host!!)) }, presses = 1, every = 1) { _, _, _ ->
            compose.runOnUiThread { CategorySlide.markChange(); category = "PS2" }
            repeat(14) { frames(1); seen += covers(hardwareShot(host!!)) / rest }
        }
        println("consoles $seen of $rest")
        org.junit.Assert.assertTrue("the games go away: $seen of $rest", rest > 0.05f && seen.drop(1).min() > 0.75f)
    }

    /** Three pictures while Right is held (16 presses, one every three frames) and one at rest, for each home. */
    private fun heldShots(layouts: List<HomeLayout>, done: (HomeLayout, List<android.graphics.Bitmap>) -> Unit) {
        val shots = ArrayList<android.graphics.Bitmap>()
        steps(layouts, start = { shots.clear() }, presses = 17, every = 3) { l, n, f ->
            if (n in listOf(7, 11, 15) && f == 2) shots += hardwareShot(host!!).copy(android.graphics.Bitmap.Config.ARGB_8888, false)
            if (n == 16 && f == 2) { frames(70); shots += hardwareShot(host!!).copy(android.graphics.Bitmap.Config.ARGB_8888, false); done(l, shots.toList()) }
        }
    }

    /** What each home makes again for one step; [rest]: in 1.6 s without a press. */
    private fun steps(layouts: List<HomeLayout>, rest: Boolean = false, start: () -> Unit = {}, presses: Int = 5, every: Int = 50, look: ((HomeLayout, Int, Int) -> Unit)? = null): List<Triple<HomeLayout, Int, String>> {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val games = (1..60).map { Game("Game number $it", "PS2", it, SourceType.ROM, romPath = "/r/$it.iso") }
        val media = games.associate { it.stableKey to emptyList<Pair<String, String>>() }
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        val seen = HashMap<String, Int>(); var on = false
        Composer.setTracer(object : CompositionTracer {
            override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) { seen.merge(info.substringBefore(" (") + "@" + info.substringAfterLast('(').substringBefore(')'), 1, Int::plus) }
            override fun traceEventEnd() {}
            override fun isTraceInProgress() = on
        })
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val st = LauncherUiState(games = games, focusedIndex = focus, platformFilter = category, physicalMedia = media, appearance = AppearanceSettings().copy(homeLayout = layout))
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(Color(0xFF101318))) {
                host = androidx.compose.ui.platform.LocalView.current.rootView
                androidx.compose.runtime.CompositionLocalProvider(LocalTitleOptions provides LocalTitleOptions.current.copy(masteredStyle = com.shelf.launcher.data.MasteredStyle.BORDER)) { Home(st, actions) }
            } } }
        }
        val rows = mutableListOf<Triple<HomeLayout, Int, String>>()
        val times = if (rest) 1 else 5
        for (l in layouts) {
            compose.runOnUiThread { layout = l; focus = 20 }; frames(if (rest) 120 else 50); seen.clear(); on = true
            // (At rest: pictures are loaded on other threads in real time, later on a busy machine, and each is made once as it comes in.
            // So it looks again, up to 12 times 1.6 s, until one look is quiet; what never stops is in every one of them and fails.
            // Each look's count is kept in build/quiet842.txt.)
            if (rest) {
                val looks = mutableListOf<Int>()
                do { if (looks.isNotEmpty()) Thread.sleep(100); seen.clear(); frames(100); looks += seen.filterKeys { "shelf.launcher" in it }.values.sum() } while (looks.last() > QUIET && looks.size < 12)
                java.io.File("build/quiet842.txt").appendText("$l $looks\n")
            } else repeat(presses) { n -> if (n == 0) start(); compose.runOnUiThread { if (every < 10) StepPace.mark(); focus++ }; if (look == null) frames(40) else repeat(every) { frames(1); look(l, n, it) } }
            on = false; val own = seen.filterKeys { "shelf.launcher" in it }
            rows += Triple(l, own.values.sum() / times, own.entries.sortedByDescending { it.value }.take(9).joinToString("  ") { "${it.key.substringAfterLast("launcher.").substringBefore('@').removePrefix("ui.")}(${it.key.substringAfter('@')})=${it.value / times}" }.let { "$l: ${seen.values.sum() / times} all, $it" })
        }
        Composer.setTracer(null)
        return rows
    }
}
