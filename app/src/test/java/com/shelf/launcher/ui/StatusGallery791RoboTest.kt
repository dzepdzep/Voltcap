package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.data.statusMinimal
import com.shelf.launcher.data.statusOn
import com.shelf.launcher.ui.theme.AppTheme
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
 * 791 STATUS BAR 2.0 - the visual-approval gallery (owner 30 Nov: "Generate a complete updated before/after gallery for all 53
 * layouts. Use representative real retail game artwork and populated game libraries ... Empty layouts are not sufficient").
 *
 * Every layout with a populated 12-game library whose box art and in-game snaps are REAL RETAIL ARTWORK (libretro-thumbnails, fetched
 * into app/build/realart by tools/qa/tools/fetch_realart.py; never committed), the focused game's art behind the layout as the home's
 * Art background draws it. Style homes are the real StyleHome under LauncherScreen's padding rules; Classic, Tiles, Hero, Grid and TV
 * room are REBUILT FROM THEIR REAL PARTS (the art backdrop + GameDock / TileHomeRow / HeroCarouselBackdrop + HeroCarouselLayer /
 * HomeGameGrid / TvRoomHome), not the whole LauncherScreen (it needs the app's view model).
 *
 * VOLTCAP_SBGALLERY=main     every layout: today x1.0, 2.0 x1.0, today x1.3 crowded, 2.0 x1.3 crowded (+ settled for contextual)
 * VOLTCAP_SBGALLERY=variants representative layouts: themes, scale extremes, screen sizes, battery / charging, transitions, overrides
 * VOLTCAP_SBGALLERY=nova     every layout at the Retroid Pocket Nova's 4:3 screen (1280 x 960 px at 2x = 640 x 480 dp): x1.0, x1.3, apps, Steam discs
 * VOLTCAP_SBLAYOUTS=A,B      only these layouts.        Output: app/build/sbgallery791/. CLOUD RENDER - not hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-mdpi")
internal open class StatusGallery791RoboTest {
    /** VOLTCAP_SBSHARDS=1: this class takes every second layout, [StatusGallery791bRoboTest] the others (two forks at once). */
    protected open val shard = 0
    /** 829: mode "hd" (a handheld's real pixels: 1280 x 960) runs only in the [StatusGallery829Hd] classes, every other mode only in the first two. */
    protected open val hd = false
    private val sharded = System.getenv("VOLTCAP_SBSHARDS") != null
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val mode = System.getenv("VOLTCAP_SBGALLERY")
    private val only = System.getenv("VOLTCAP_SBLAYOUTS")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
    /** 821: VOLTCAP_SBLOOKS=disc,spine: only these looks, in this order (modes looks / looksw). */
    private val onlyLooks = System.getenv("VOLTCAP_SBLOOKS")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
    /** 829: VOLTCAP_SBART: another folder with the same pictures (large ones with a fine line pattern: softening shows). */
    private val artDir = File(System.getenv("VOLTCAP_SBART") ?: "build/realart")

    @org.junit.Before fun warm() {
        org.junit.Assume.assumeTrue("gallery: VOLTCAP_SBGALLERY=main|variants", mode != null)
        org.junit.Assume.assumeTrue("hd: its own classes", hd == (mode == "hd"))
        System.getenv("VOLTCAP_SBSTYLEPX")?.toIntOrNull()?.let { TestHooks.styleArtPx = it }
        org.junit.Assume.assumeTrue("real artwork missing: run tools/qa/tools/fetch_realart.py", File(artDir, "box_Chrono_Trigger.png").exists())
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        Features.caseConsoleFront.value = System.getenv("VOLTCAP_CASEFRONT") != "0"
        // (821: every game's scans are known - none -, as in the app after its first read; else a spine / 3D case stays a dark strip)
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        // (VOLTCAP_SBBIGCACHE: Coil's memory cache at a handheld's size - Robolectric's memory class makes it tiny; diagnosis of the
        // cases that stayed blank on Rental shop / Cardboard box / Game shelf)
        // (829, hd: the app's own PNG reader too - SmoothPng)
        if (hd || System.getenv("VOLTCAP_SBBIGCACHE") != null) {
            val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            coil.Coil.setImageLoader(coil.ImageLoader.Builder(ctx).memoryCache { coil.memory.MemoryCache.Builder(ctx).maxSizeBytes(384 * 1024 * 1024).build() }.components { add(com.shelf.launcher.data.SmoothPng.Factory()) }.build())
        }
    }
    @org.junit.After fun reset() {
        TestHooks.styleArtPx = 0; TestHooks.statusFake.value = null; StatusV2Prefs.resetForTest(); Features.statusMode.value = Features.StatusMode.FOLLOW
        for (l in OWN_HEADER_WITH_BAR) setOwnBar(l, false)
        Features.spineLook.value = false; Features.squareTiles.value = false; Features.caseConsoleFront.value = true
    }

    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    /** Coil decodes off the main thread: real time, as a handheld would. */
    private fun settleLoads() { frames(40); repeat(14) { Thread.sleep(40); frames(3) }; frames(30) }

    // ---- the library: 12 real games ----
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
    private val appGames by lazy { games.mapIndexed { i, g -> TestApps.all.getOrNull(i / 2)?.takeIf { i % 2 == 0 }?.let { TestApps.install(it); it.game } ?: g } }
    private val steamGames = games.map { it.copy(platform = "Steam") }
    /** 829: nothing has a picture, and the consoles are the ones without a drawn logo, the stores and a few common ones. */
    private val LONG = "The Legend of Zelda: Ocarina of Time - Master Quest"
    private val bareGames = listOf(LONG to "N64", "Chrono Trigger" to "SNES", "Mario Kart World" to "Switch2", "Halo Infinite" to "XboxSeries", "Forza Horizon 4" to "XboxOne",
        "Hades" to "Epic", "The Witcher 3" to "GOG", "Fallout" to "Amazon", "Celeste" to "PC", "Doki Doki Panic" to "FDS", "Congo Bongo" to "SG1000",
        "Hotel Mario" to "CDi", "Pitfall" to "Atari5200").mapIndexed { i, (n, p) -> Game(n, p, 1, SourceType.ROM, romPath = "/b/$i.rom") }
    private fun f(kind: String, stem: String) = File(artDir, "${kind}_$stem.png").absolutePath
    private val art = games.indices.associate { i -> games[i].stableKey to GameArt(gridUrl = f("box", lib[i].third), heroUrl = f("sna", lib[i].third)) }
    private val shots = games.indices.associate { i -> games[i].stableKey to listOf(f("sna", lib[i].third)) }

    /** One picture: what's drawn, how, and its name. */
    private data class Shot(
        val layout: HomeLayout, val v2: Boolean, val name: String,
        val big: Boolean = false, val fake: Map<String, Int> = PLAIN,
        val theme: AppTheme = AppTheme.EMBER, val w: Dp = 640.dp, val h: Dp = 427.dp,
        val density: Float = 1f, val font: Float = 1f, val focus: String = "Chrono Trigger",
        val settleMs: Long = 0, val placementOverride: StatusPlacement? = null, val mode: Features.StatusMode = Features.StatusMode.FOLLOW,
        /** The layouts that draw their own header with Voltcap's bar switched on in their options (Spotlight, Channel, Hero tiles, Twin showcase). */
        val ownBar: Boolean = false,
        /** 818: every game a Steam game (DroidDeck) and the Discs look: the custom Steam CD on every layout. */
        val steamDiscs: Boolean = false,
        /** 819: half the library Android apps without art (their icons), the selected one too. */
        val apps: Boolean = false,
        /** 821: only the first [few] games (0 = all 12); Endless on. */
        val few: Int = 0, val loop: Boolean = false,
        /** 829: [bareGames]: no picture of any kind. */
        val bare: Boolean = false,
        /** 845: play times, details and achievements are known. */
        val rich: Boolean = false,
        /** 821: the game look (R1 › Game look), one of [LOOKS]; empty = covers. */
        val look: String = ""
    )
    companion object {
        /** 821: every game look the picker offers (GameLookPicker), by a short name. */
        val LOOKS = listOf("spine", "tile", "wide", "widefocus", "case", "casereal", "cart", "disc", "hero", "shot")
        val PLAIN = mapOf("batt" to 76, "wifi" to 1)
        val CROWDED = mapOf("notes" to 3, "pads" to 2, "points" to 12345, "trophy" to 2, "batt" to 14, "wifi" to 1)
    }

    private var shot by mutableStateOf<Shot?>(null)
    private var cluster by mutableStateOf<Rect?>(null)

    @Test fun gallery() {
        val dir = File("build/sbgallery791").apply { mkdirs() }
        val list = ArrayList<Shot>()
        org.junit.Assume.assumeTrue("second half: VOLTCAP_SBSHARDS=1", sharded || shard == 0)
        val layouts = HomeLayout.entries.filter { only == null || it.name in only }.filterIndexed { i, _ -> !sharded || i % 2 == shard }
        // (VOLTCAP_SBAFTERONLY=1: only the 2.0 pictures - "today" doesn't change while 2.0 is worked on)
        val afterOnly = System.getenv("VOLTCAP_SBAFTERONLY") != null
        if (mode == "main" || mode == "all") for (l in layouts) {
            list += Shot(l, true, "${l}_a10")
            list += Shot(l, true, "${l}_a13c", big = true, fake = CROWDED)
            // (owner: "Spotlight: include the missing previews" - the own-header layouts also with Voltcap's bar switched on)
            if (l in OWN_HEADER_WITH_BAR) {
                list += Shot(l, true, "${l}_bar_a10", ownBar = true)
                list += Shot(l, true, "${l}_bar_a13c", big = true, fake = CROWDED, ownBar = true)
            }
        }
        if (mode == "nova" || mode == "novaall") for (l in layouts) {
            list += Shot(l, true, "${l}_nova10", w = 640.dp, h = 480.dp)
            list += Shot(l, true, "${l}_nova13", w = 640.dp, h = 480.dp, big = true, fake = CROWDED)
            list += Shot(l, true, "${l}_novaapps", w = 640.dp, h = 480.dp, apps = true, focus = "DroidDeck")
            list += Shot(l, true, "${l}_novasteam", w = 640.dp, h = 480.dp, steamDiscs = true)
        }
        // (821: the same 4:3 screen away from the first game: a middle one, the last one, a category of 3, Endless on)
        // (845: the main screen of a two-screen handheld with everything known about the game - to lay above its lower screen)
        if (mode == "thor") for (l in layouts) list += Shot(l, true, "${l}_thortop", w = 960.dp, h = 540.dp, rich = true)
        if (mode == "noart") for (l in layouts) list += Shot(l, true, "${l}_noart", w = 640.dp, h = 480.dp, bare = true)
        // (noart13: the same at the largest text; noartw: a 16:9 handheld, on a game with a long name)
        if (mode == "noart13") for (l in layouts) list += Shot(l, true, "${l}_noart13", w = 640.dp, h = 480.dp, bare = true, big = true, focus = LONG)
        if (mode == "noartw") for (l in layouts) list += Shot(l, true, "${l}_noartw", w = 960.dp, h = 540.dp, bare = true, focus = LONG)
        // (847: few = the first three games on a Flip 2 and a 16:9 handheld; VOLTCAP_CASEFRONT=1: cases without a cover show their console)
        if (mode == "few") for (l in layouts) {
            list += Shot(l, true, "${l}_few2", w = 853.dp, h = 480.dp, few = 2)
            list += Shot(l, true, "${l}_few4", w = 853.dp, h = 480.dp, few = 4)
        }
        // (926: a library / category without a single game)
        if (mode == "none") for (l in layouts) list += Shot(l, true, "${l}_none", w = 853.dp, h = 480.dp, few = -1)
        // (847: with VOLTCAP_SBART on a folder of very light pictures: do the names still read?)
        if (mode == "light") for (l in layouts) list += Shot(l, true, "${l}_light", w = 853.dp, h = 480.dp, focus = "Metroid Fusion")
        if (mode == "hd") for (l in layouts) list += Shot(l, true, "${l}_hd", w = 640.dp, h = 480.dp)
        if (mode == "nova2" || mode == "novaall") for (l in layouts) {
            list += Shot(l, true, "${l}_novamid", w = 640.dp, h = 480.dp, focus = "Metroid Fusion", fake = CROWDED)
            list += Shot(l, true, "${l}_novalast", w = 640.dp, h = 480.dp, focus = "The Legend of Zelda: The Minish Cap")
            list += Shot(l, true, "${l}_novafew", w = 640.dp, h = 480.dp, few = 3)
            list += Shot(l, true, "${l}_novaloop", w = 640.dp, h = 480.dp, focus = "The Legend of Zelda: The Minish Cap", loop = true, big = true, fake = CROWDED)
        }
        // (821, the owner: "some looks don't display well on some layouts": every look on every layout. looks = the Nova's 4:3
        // screen on a PlayStation game between a GBA and an SNES one; looksw = the same on a 16:9 handheld.)
        if (mode == "looks" || mode == "looksw") for (l in layouts) for (k in onlyLooks ?: LOOKS)
            list += Shot(l, true, "${l}_${mode}_$k", w = if (mode == "looks") 640.dp else 960.dp, h = if (mode == "looks") 480.dp else 540.dp,
                focus = "Final Fantasy VII", look = k)
        if (mode == "variants" || mode == "all") for (l in layouts.filter { only != null || it in VARIANT_LAYOUTS }) {
            for (t in listOf(AppTheme.COBALT, AppTheme.MATCHA, AppTheme.MONO)) list += Shot(l, true, "${l}_theme_${t}", theme = t)
            list += Shot(l, true, "${l}_x085", density = 0.9f, font = 0.85f)
            list += Shot(l, true, "${l}_x15", density = 1.25f, font = 1.5f, fake = CROWDED)
            list += Shot(l, true, "${l}_rpclassic", w = 620.dp, h = 540.dp)
            list += Shot(l, true, "${l}_flip2", w = 698.dp, h = 393.dp)
            list += Shot(l, true, "${l}_odin", w = 960.dp, h = 540.dp, fake = CROWDED)
            list += Shot(l, true, "${l}_thorbottom", w = 553.dp, h = 482.dp)
            list += Shot(l, true, "${l}_charging", fake = mapOf("batt" to 42, "chg" to 1, "wifi" to 1))
            list += Shot(l, true, "${l}_low", fake = mapOf("batt" to 9, "wifi" to 0))
            list += Shot(l, true, "${l}_dark", focus = "Castlevania: Symphony of the Night")
            list += Shot(l, true, "${l}_bright", focus = "Super Mario World")
            list += Shot(l, true, "${l}_always", mode = Features.StatusMode.ALWAYS, fake = CROWDED)
            list += Shot(l, true, "${l}_minimal", mode = Features.StatusMode.MINIMAL)
            for (p in listOf(StatusPlacement.INTEGRATED, StatusPlacement.FLOATING, StatusPlacement.CONTEXTUAL))
                list += Shot(l, true, "${l}_over_${p}", placementOverride = p, fake = CROWDED)
        }
        compose.mainClock.autoAdvance = false
        compose.setContent { shot?.let { Scene(it) } }
        val metrics = File(dir, "metrics_$mode${if (shard == 0) "" else "_b"}.tsv")
        metrics.writeText("name\tlayout\tv2\tplacement\tcluster_l\tcluster_t\tcluster_r\tcluster_b\n")
        for (s in list) {
            // (806: no "before" shots any more - Status Bar 2.0 is the only status bar; the 791 before / after pairs are in git history)
            Features.statusMode.value = s.mode
            StatusV2Prefs.resetForTest()
            s.placementOverride?.let { StatusV2Prefs.setOverride(s.layout, it) }
            TestHooks.statusFake.value = s.fake
            setOwnBar(s.layout, s.ownBar)
            Features.spineLook.value = s.look == "spine"; Features.squareTiles.value = s.look == "tile"
            if (shot?.layout != s.layout || shot?.w != s.w) cluster = null
            // (the first picture of a layout: a throwaway render first, so every cover is decoded and cached when the real one draws)
            // (VOLTCAP_SBNOWARM: no throwaway render first - diagnosing loads a re-keyed composition may leave unfinished)
            val noWarm = System.getenv("VOLTCAP_SBNOWARM") != null
            if (shot?.layout != s.layout && !noWarm) { shot = s.copy(name = "_warm"); settleLoads(); settleLoads(); if (s.layout == HomeLayout.CLASSIC) repeat(4) { settleLoads() } }
            if (noWarm && shot?.layout != s.layout) { shot = s; repeat(6) { settleLoads() } }
            shot = s
            settleLoads()
            if (s.settleMs > 0) { compose.mainClock.advanceTimeBy(s.settleMs); frames(20) }
            save(dir, s.name, s)
            // CONTEXTUAL: the 4 s reveal for what just changed, then the essentials again
            if (s.v2 && s.fake == CROWDED && statusPlacementFor(s.layout) == StatusPlacement.CONTEXTUAL && s.name.endsWith("_a13c")) {
                compose.mainClock.advanceTimeBy(StatusV2Prefs.revealMs() + 500L); frames(20)
                save(dir, s.name.replace("_a13c", "_a13s"), s)
            }
            val c = cluster
            metrics.appendText("${s.name}\t${s.layout}\t${s.v2}\t${if (s.v2) statusPlacementFor(s.layout) else StatusPlacement.BAND}\t" +
                (c?.let { "${it.left.toInt()}\t${it.top.toInt()}\t${it.right.toInt()}\t${it.bottom.toInt()}" } ?: "-\t-\t-\t-") + "\n")
        }
    }


    private fun save(dir: File, name: String, s: Shot) {
        val v = host!!
        val full = if (System.getenv("VOLTCAP_SBSOFTWARE") != null)
            android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            else hardwareShot(v)
        val d = v.resources.displayMetrics.density
        val w = (s.w.value * d).toInt().coerceAtMost(full.width); val h = (s.h.value * d).toInt().coerceAtMost(full.height)
        val b = android.graphics.Bitmap.createBitmap(full, 0, 0, w, h)
        java.io.FileOutputStream(File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        if (System.getenv("VOLTCAP_SBTEXT") != null) saveTexts(dir, name)
    }

    /** 848 (VOLTCAP_SBTEXT): every text on the picture with its size and place, for the reading check (textread848.py). */
    private fun saveTexts(dir: File, name: String) {
        val out = StringBuilder()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            val get = n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult) { null }
            if (get != null) {
                val res = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                get.action?.invoke(res)
                val r = n.boundsInRoot
                res.firstOrNull()?.let { t ->
                    val px = with(t.layoutInput.density) { t.layoutInput.style.fontSize.let { f -> if (f.isSp) f.toPx() else 0f } }
                    out.append("${px}\t${r.left.toInt()}\t${r.top.toInt()}\t${r.right.toInt()}\t${r.bottom.toInt()}\t${if (n.config.getOrElseNullable(QaClip.Slides) { null } == true) "SLIDES" else ""}\t${t.layoutInput.text.text.replace('\n', ' ')}\n")
                }
            }
            n.children.forEach { walk(it) }
        }
        compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach { walk(it) }
        File(dir, "$name.texts").writeText(out.toString())
    }

    @androidx.compose.runtime.Composable
    private fun Scene(s: Shot) {
        host = androidx.compose.ui.platform.LocalView.current.rootView
        val d0 = androidx.compose.ui.platform.LocalDensity.current
        val dens = if (s.big) androidx.compose.ui.unit.Density(d0.density * 1.15f, d0.fontScale * 1.3f)
            else androidx.compose.ui.unit.Density(d0.density * s.density, d0.fontScale * s.font)
        // (the screen this picture is of: its size in the scaled world, for the bar's width rules)
        val cfg0 = androidx.compose.ui.platform.LocalConfiguration.current
        val cfg = android.content.res.Configuration(cfg0).apply {
            screenWidthDp = (s.w.value * d0.density / dens.density).toInt(); screenHeightDp = (s.h.value * d0.density / dens.density).toInt()
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopStart) { Box(Modifier.size(s.w, s.h)) {
            // (821: screenSizeDp() reads the window, not the configuration - without this, cards, tiles and windows were sized for the
            // test's own 960 x 600 dp window in every picture of another screen, the Nova ones of 818 - 820 too.)
            val win0 = androidx.compose.ui.platform.LocalWindowInfo.current
            val win = androidx.compose.runtime.remember(win0, s.w, s.h, d0.density) { object : androidx.compose.ui.platform.WindowInfo by win0 {
                override val containerSize = androidx.compose.ui.unit.IntSize((s.w.value * d0.density).toInt(), (s.h.value * d0.density).toInt())
            } }
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides dens, androidx.compose.ui.platform.LocalConfiguration provides cfg,
                androidx.compose.ui.platform.LocalWindowInfo provides win) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = s.theme) {
                    androidx.compose.runtime.key(s.layout, s.name) { Home(s) }
                }
            }
        } }
    }

    private fun richState(st: LauncherUiState): LauncherUiState {
        val fg = st.visibleGames[st.focusedIndex]; val now = System.currentTimeMillis(); val day = 86_400_000L
        fun key(n: String) = st.games.first { it.name == n }.stableKey
        val ach = (1..12).map { i -> com.shelf.launcher.data.RaAchievementDetail(i, "Achievement $i", "What you do to earn number $i", 5 * i, null, null, if (i <= 8) "2026-11-01 10:00:00" else null, null, unlockPercent = 100f - i * 7f, displayOrder = i) }
        val meta = com.shelf.launcher.data.GameMetadata(fg.name, "An adventure across a wide world. Gather your party, learn what happened long ago and stop it from happening again.",
            2001, 91, 34, listOf("Role-playing", "Adventure"), "Studio North", 14.0, 24.5, 41.0, metacritic = 88, publisher = "Harbor Games")
        return st.copy(playtime = mapOf(key("Chrono Trigger") to 80_000_000L, key("Super Metroid") to 30_000_000L, key("Advance Wars") to 4_000_000L),
            lastPlayedAt = mapOf(key("Chrono Trigger") to now - 40 * day, key("Super Metroid") to now - day, key("Advance Wars") to now - 300 * day),
            raAchievementDetails = mapOf(fg.stableKey to ach), favorites = setOf(key("Chrono Trigger")), metadata = mapOf(fg.stableKey to meta))
    }

    @androidx.compose.runtime.Composable
    private fun Home(s: Shot) {
        val l = s.layout
        val games = (if (s.bare) bareGames else if (s.steamDiscs) steamGames else if (s.apps) appGames else games).let { if (s.few != 0) it.take(maxOf(0, s.few)) else it }
        val focus = games.sortedBy { it.name.lowercase() }.indexOfFirst { it.name == s.focus }.coerceAtLeast(0)
        val a = AppearanceSettings(homeLayout = l, loopRow = s.loop).let { look(it, s.look) }.let { if (s.steamDiscs) it.copy(cardArtType = com.shelf.launcher.data.CardArtType.DISC) else it }
        val st = LauncherUiState(games = games, focusedIndex = focus, appearance = a, art = art, screenshots = shots,
            // (829: the look-up answered "no scans", as the app always gets - unanswered, the Game shelf keeps its plain waiting case)
            physicalMedia = if (s.bare) games.associate { it.stableKey to emptyList() } else emptyMap(),
            gameAppPackages = if (s.apps) TestApps.all.map { it.pkg }.toSet() else emptySet()).let { if (s.rich) richState(it) else it }
        val vis = st.visibleGames
        val fg = vis.getOrNull(st.focusedIndex)
        if (s.few < 0) androidx.compose.runtime.SideEffect { EmptyShelf.text = EmptyShelf.textFor(System.getenv("VOLTCAP_SBQUERY").orEmpty(), System.getenv("VOLTCAP_SBCAT") == null); EmptyShelf.add = {}.takeIf { EmptyShelf.text.startsWith("No games yet") } }
        val dens = androidx.compose.ui.platform.LocalDensity.current
        val place = if (a.statusOn) statusPlacementNow(l) else StatusPlacement.BAND
        // (the scene's right edge in root px: the scene sits at the window's top left)
        val rootW = s.w.value * androidx.compose.ui.platform.LocalView.current.resources.displayMetrics.density
        var barH by androidx.compose.runtime.remember { mutableStateOf(0) }
        val barDp = with(dens) { barH.toDp() }
        val topFree = 12.dp
        val lane = if (place == StatusPlacement.BAND) StatusLane() else cluster?.let { r ->
            val left = r.center.x < rootW / 2
            with(dens) { StatusLane(place, left, (if (left) r.right else rootW - r.left).coerceAtLeast(0f).toDp(), r.bottom.toDp(), if (l.drawsUnderStatusBar()) 0.dp else topFree) }
        } ?: StatusLane(place, height = barDp, contentTop = if (l.drawsUnderStatusBar()) 0.dp else topFree)
        val band = if (!a.statusOn) topFree else if (place == StatusPlacement.BAND) maxOf(46.dp, barDp + 4.dp)
            else if (l.statusStartsBelow()) maxOf(topFree, lane.height + 4.dp) else topFree
        val under = if (!a.statusOn) topFree else if (place == StatusPlacement.BAND) maxOf(46.dp, barDp + 4.dp) else lane.height + 4.dp
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        Box(Modifier.fillMaxSize().background(com.shelf.launcher.ui.theme.ShelfTheme.colors.background)) {
            // The home's Art background: the focused game's art, dimmed (LauncherScreen's backdrop).
            if (l != HomeLayout.HERO) fg?.let { g ->
                coil.compose.AsyncImage(model = shots[g.stableKey]?.firstOrNull(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                if (mode == "light") { BrightArtShade(shots[g.stableKey]?.firstOrNull()); HeroShade() } else Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)))
            }
            if (s.bare && l != HomeLayout.HERO) fg?.let { ArtlessHome(it, artlessReserve(l)) }
            if (s.bare) HomeScans.map = st.physicalMedia
            // The style homes' own full-screen layer (Twin desk's paper, Live tiles' pale backdrop, Cross menu's wash...), as LauncherScreen draws it.
            if (l.styleHome) StyleBackLayer(l, fg?.stableKey, fg?.let { shots[it.stableKey]?.firstOrNull() }, if (a.statusOn) 46.dp else 0.dp, 0.dp, themeShowsArt = true, game = fg)
            CompositionLocalProvider(LocalStatusLane provides lane) {
                when {
                    l.styleHome -> StyleHome(l, st, art, emptyList(), actions,
                        modifier = Modifier.fillMaxSize().padding(top = if (l.drawsUnderStatusBar()) 0.dp else band,
                            start = if (l == HomeLayout.SIDE || l.fullBleed()) 0.dp else 12.dp, end = if (l.fullBleed()) 0.dp else 12.dp, bottom = 8.dp),
                        statusInset = if (l.drawsUnderStatusBar()) under else 0.dp)
                    l == HomeLayout.CLASSIC -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                        CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = s.loop, spines = s.look == "spine",
                            squareTiles = s.look == "tile", capsules = s.look == "wide",
                            focusedWide = s.look.isEmpty() || s.look == "wide" || s.look == "widefocus")) {
                            GameDock(games = vis, art = art, focusedIndex = st.focusedIndex, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                                onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(),
                                onToggleFavorite = {}, artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                                recentUnlocks = emptyList(), onCycleBadgeMode = {}, loopTick = 0, loopStep = 0,
                                cardArtType = a.cardArtFor(), screenshots = shots)
                        }
                    }
                    l == HomeLayout.TILES -> Box(Modifier.fillMaxSize().padding(bottom = 8.dp), contentAlignment = Alignment.BottomCenter) {
                        TileHomeRow(games = vis, screenshots = shots, art = art, artOverrides = emptyMap(), focusedIndex = st.focusedIndex,
                            raProgress = emptyMap(), favorites = emptySet(), cardArtType = a.cardArtFor(), cardSize = a.cardSize,
                            dimmed = false, onFocus = {}, onOpen = {}, loop = s.loop, loopTick = 0, loopStep = 0)
                    }
                    l == HomeLayout.HERO -> Box(Modifier.fillMaxSize()) {
                        HeroCarouselBackdrop(heroUrl = fg?.let { shots[it.stableKey]?.firstOrNull() }, fallbackUrl = fg?.let { art[it.stableKey]?.gridUrl }, gameKey = fg?.stableKey, game = fg)
                        HeroCarouselLayer(games = vis, focused = st.focusedIndex, page = 0, coverFor = { g -> art[g.stableKey]?.gridUrl },
                            wideFor = { g -> heroWideArt(a.cardArtFor(), null, art[g.stableKey]?.heroUrl, shots[g.stableKey]?.firstOrNull()) },
                            info = fg?.let { g -> HeroInfo(g, g.name, null, com.shelf.launcher.data.ConsoleNames.label(g.platform), 0L, null,
                                null, listOfNotNull(YEARS[g.name]?.toString()), emptyList(), 0, 0, emptySet(), shots[g.stableKey].orEmpty(), null, 0, null) },
                            cardArtType = a.cardArtFor(), categoryLabel = "All", onSelect = {}, onOpen = {}, onPage = {}, onOpenAchievements = {}, onOpenScreenshot = { _, _ -> },
                            onOpenGuide = {}, onLoadMedia = {})
                    }
                    l == HomeLayout.GRID -> HomeGameGrid(games = vis, focus = st.focusedIndex, art = art, overrides = emptyMap(), physicalMedia = emptyMap(),
                        screenshots = shots, cardArtType = a.cardArtFor(), onSelect = {}, onOpen = {}, onNeedPhysical = {}, onNeedScreenshots = {},
                        modifier = Modifier.fillMaxSize().padding(top = gridTop(place, band, lane), start = 12.dp, end = 12.dp, bottom = 6.dp))
                    l == HomeLayout.TV -> TvRoomHome(games = vis, focus = st.focusedIndex, art = art, overrides = emptyMap(), screenshots = shots,
                        videoUrls = emptyMap(), metadata = emptyMap(), playtime = emptyMap(), lastPlayed = emptyMap(), nowPlaying = null, videoSound = false,
                        onSelect = {}, onOpen = {}, onNeedMedia = {}, cardArtType = a.cardArtFor(),
                        modifier = Modifier.fillMaxSize().padding(top = gridTop(place, band, lane), bottom = 8.dp, start = 14.dp, end = 14.dp))
                }
            }
            if (a.statusOn) Box(Modifier.fillMaxWidth().align(Alignment.TopCenter).testTag("sbgallery_bar")
                .onSizeChanged { barH = it.height }) {
                StatusBar(scrapeDone = 0, scrapeTotal = 0, raMatchDone = 0, raMatchTotal = 0, artSaveDone = 0, artSaveTotal = 0,
                    raProfile = com.shelf.launcher.data.RaUserProfile(User = "Toni", TotalPoints = 1234),
                    onSearchButtonClick = {}, lookLayout = l, minimal = a.statusMinimal,
                    notificationCount = 0, modifier = Modifier.fillMaxWidth(), onCluster = { if (cluster != it) cluster = it })
            }
        }
    }

    /** 821: the settings GameLookPicker writes for a look (the spine and tile switches are set beside the picture). */
    private fun look(a: AppearanceSettings, k: String): AppearanceSettings {
        val t = com.shelf.launcher.data.CardArtType.entries.associateBy { it.name }
        return when (k) {
            "" -> a
            "spine", "tile" -> a.copy(focusedCardStyle = com.shelf.launcher.data.FocusedCardStyle.COVER)
            "widefocus" -> a.copy(focusedCardStyle = com.shelf.launcher.data.FocusedCardStyle.WIDE)
            else -> a.copy(cardArtType = t.getValue(mapOf("wide" to "CAPSULE", "case" to "CASE", "casereal" to "CASE_REAL",
                "cart" to "CARTRIDGE_DISC", "disc" to "DISC", "hero" to "HERO", "shot" to "SCREENSHOT").getValue(k)))
        }
    }

    /** Grid and TV room: today's band, or (2.0) under the measured cluster. */
    private fun gridTop(place: StatusPlacement, band: Dp, lane: StatusLane): Dp = if (place == StatusPlacement.BAND) band else maxOf(12.dp, lane.reach + 12.dp + 4.dp)

    /** The games' first release years (a fact Hero carousel shows). */
    private val YEARS = mapOf("Chrono Trigger" to 1995, "Super Metroid" to 1994, "Super Mario World" to 1990, "Metroid Fusion" to 2002,
        "Golden Sun" to 2001, "Advance Wars" to 2001, "The Legend of Zelda: The Minish Cap" to 2004, "Castlevania: Symphony of the Night" to 1997,
        "Final Fantasy VII" to 1997, "Metal Gear Solid" to 1998, "Super Mario 64" to 1996, "Sonic the Hedgehog 2" to 1992)

    private val OWN_HEADER_WITH_BAR = setOf(HomeLayout.SPOT, HomeLayout.CHAN, HomeLayout.HERO_TILES, HomeLayout.TWIN_SHOWCASE)
    private fun setOwnBar(l: HomeLayout, on: Boolean) {
        Features.spotStatusBar.value = on && l == HomeLayout.SPOT
        Features.chanStatusBar.value = on && l == HomeLayout.CHAN
        Features.heroTilesStatusBar.value = on && l == HomeLayout.HERO_TILES
        Features.twinShowStatusBar.value = on && l == HomeLayout.TWIN_SHOWCASE
    }

    private val VARIANT_LAYOUTS = setOf(HomeLayout.CLASSIC, HomeLayout.HERO, HomeLayout.SPOT, HomeLayout.CUBE, HomeLayout.BOX, HomeLayout.BAR,
        HomeLayout.ARCADE, HomeLayout.MEMCARD, HomeLayout.NIGHT, HomeLayout.STORAGE, HomeLayout.CINEMA, HomeLayout.CHAN)
}

/** The other half of the layouts, in a second test fork (VOLTCAP_SBSHARDS=1). */
internal class StatusGallery791bRoboTest : StatusGallery791RoboTest() { override val shard = 1 }

/** 829: the Nova's own pixels (640 x 480 dp at x2), for how sharp the pictures are (mode hd). */
@Config(qualifiers = "w960dp-h600dp-land-xhdpi")
internal open class StatusGallery829HdRoboTest : StatusGallery791RoboTest() { override val hd = true }
@Config(qualifiers = "w960dp-h600dp-land-xhdpi")
internal class StatusGallery829HdbRoboTest : StatusGallery829HdRoboTest() { override val shard = 1 }
