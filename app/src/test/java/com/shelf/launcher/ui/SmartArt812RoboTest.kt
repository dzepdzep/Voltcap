package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.CardSize
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 812 (owner 2 Dec: the remaining surfaces - Hub big tile, Dashboard Now playing, Panels, details overlay, screen saver, Tile home,
 * cover-only hero grounds; "genuinely attractive icon-based artwork" for apps / emulators / utilities in every shape; covers whole):
 *  - the pure rules (AppArtScene's shapes and placement, the screen saver's slides);
 *  - real art untouched: a library where every game has its own art draws the same under As designed and Automatic on every new
 *    surface;
 *  - the comparison gallery: an Android game, an emulator, a utility, a cover-only game, a game with nothing and a game with real art,
 *    each focused in turn on the hero surfaces, and every StyleHome layout, Tile home, the details overlay and the screen saver,
 *    before (As designed) / after (Automatic). VOLTCAP_SHEET812=1 writes PNGs to app/build/sheet812 (CLOUD RENDER, Robolectric).
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class SmartArt812RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        JvmImageDecoding.install(ctx) // (812: real pictures in a local Windows render too)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; StyleArtFailed.clear()
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
    }
    @org.junit.After fun reset() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }
    private var host: android.view.View? = null
    private val ctx get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    private val sheet = System.getenv("VOLTCAP_SHEET812") != null

    private fun settle(n: Int = 40) = repeat(n) {
        Thread.sleep(15); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40))
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
    }
    private fun stableShot(): android.graphics.Bitmap {
        var prev = shot()
        repeat(14) {
            settle(10)
            val now = shot()
            if (now.sameAs(prev)) return now
            prev = now
        }
        return prev
    }
    private fun shot(): android.graphics.Bitmap =
        host!!.let { v -> android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) } }
    private fun save(b: android.graphics.Bitmap, name: String) {
        if (!sheet) return
        val dir = java.io.File("build/sheet812").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun diff(a: android.graphics.Bitmap, b: android.graphics.Bitmap): Int {
        var d = 0
        for (y in 0 until a.height step 3) for (x in 0 until a.width step 3) if (a.getPixel(x, y) != b.getPixel(x, y)) d++
        return d
    }

    // ---- synthetic, original pictures (no third-party art) ----
    private fun file(name: String, w: Int, h: Int, top: Int, bottom: Int, label: String): String {
        val f = java.io.File(System.getProperty("java.io.tmpdir"), "g812_$name.png")
        if (!f.exists()) java.io.FileOutputStream(f).use { out ->
            android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
                val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                p.shader = android.graphics.LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), top, bottom, android.graphics.Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p); p.shader = null
                p.color = -1; p.textSize = minOf(w, h) / 9f; p.isFakeBoldText = true; p.textAlign = android.graphics.Paint.Align.CENTER
                c.drawText(label, w / 2f, h / 6f, p)
                p.color = 0x66FFFFFF; c.drawCircle(w / 2f, h * 0.58f, minOf(w, h) / 4f, p)
                p.color = 0x99FFFFFF.toInt(); c.drawRect(w * 0.08f, h * 0.9f, w * 0.92f, h * 0.93f, p)
            }.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        return JvmImageDecoding.path(f) // (812: loads on Windows too)
    }
    /** An app icon: [bg1] -> [bg2] rounded square with a [kind] glyph (0 game ring, 1 emulator pad, 2 utility folder). */
    private fun icon(bg1: Int, bg2: Int, glyph: Int, kind: Int): android.graphics.Bitmap =
        android.graphics.Bitmap.createBitmap(432, 432, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
            val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            p.shader = android.graphics.LinearGradient(0f, 0f, 432f, 432f, bg1, bg2, android.graphics.Shader.TileMode.CLAMP)
            c.drawRoundRect(0f, 0f, 432f, 432f, 96f, 96f, p); p.shader = null
            p.color = glyph
            when (kind) {
                0 -> { c.drawCircle(216f, 216f, 110f, p); p.color = bg1; c.drawCircle(216f, 216f, 60f, p) }
                1 -> { c.drawRoundRect(86f, 150f, 346f, 290f, 60f, 60f, p); p.color = bg2
                    c.drawRect(126f, 208f, 186f, 232f, p); c.drawRect(144f, 190f, 168f, 250f, p)
                    c.drawCircle(276f, 202f, 16f, p); c.drawCircle(300f, 236f, 16f, p) }
                else -> { c.drawRoundRect(96f, 130f, 220f, 180f, 18f, 18f, p); c.drawRoundRect(96f, 160f, 336f, 310f, 22f, 22f, p) }
            }
        }
    private fun install(pkg: String, label: String, ic: android.graphics.Bitmap) {
        val pm = shadowOf(ctx.packageManager)
        pm.installPackage(android.content.pm.PackageInfo().apply {
            packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg; name = label }
        })
        pm.setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, ic))
        AppIconCache.invalidate(pkg)
    }

    // ---- pure rules ----
    @Test fun sceneShapes() {
        assertEquals(AppScene.TINY, appSceneOf(48f, 48f))
        assertEquals(AppScene.BANNER, appSceneOf(300f, 60f))
        assertEquals(AppScene.BANNER, appSceneOf(600f, 150f))
        assertEquals(AppScene.WIDE, appSceneOf(300f, 140f))
        assertEquals(AppScene.HERO, appSceneOf(640f, 427f))
        assertEquals(AppScene.SQUARE, appSceneOf(120f, 120f))
        assertEquals(AppScene.PORTRAIT, appSceneOf(100f, 150f))
    }

    @Test fun scenePlacementKeepsIconWholeAndTextClear() {
        val slots = listOf(48f to 48f, 300f to 60f, 600f to 150f, 300f to 140f, 640f to 427f, 120f to 120f, 100f to 150f, 220f to 330f, 1280f to 720f)
        for ((w, h) in slots) for (titled in listOf(false, true)) for (reserve in listOf(0f, 0.34f)) for (top in listOf(0f, 0.26f)) {
            val s = appSceneOf(w, h)
            val p = appScenePlace(s, w, h, titled, reserveBottom = reserve, reserveTop = top)
            val (cx, cy, side) = Triple(p[0], p[1], p[2])
            val tag = "$s ${w}x$h titled=$titled reserve=$reserve top=$top"
            assertTrue("$tag: icon inside the slot, clear of the reserved bands", cx - side / 2 >= -0.01f && cx + side / 2 <= w + 0.01f &&
                cy - side / 2 >= h * top - 0.01f && cy + side / 2 <= h * (1 - reserve) + 0.01f)
            assertTrue("$tag: icon never over 176 dp", side <= 176.01f)
            assertTrue("$tag: icon readable", side >= minOf(24f, minOf(w, h * (1 - reserve - top)) * 0.9f) - 0.01f)
            if (titled && p[5] > 0f && p[6] > 0f) {
                // the name's box never overlaps the icon
                val tx0 = p[3]; val ty0 = p[4]; val tx1 = tx0 + p[5]; val ty1 = ty0 + p[6]
                val overlap = tx0 < cx + side / 2 && tx1 > cx - side / 2 && ty0 < cy + side / 2 && ty1 > cy - side / 2
                assertTrue("$tag: name clear of the icon", !overlap)
                assertTrue("$tag: name inside the slot", tx0 >= 0f && tx1 <= w + 0.01f && ty1 <= h + 0.01f)
            }
        }
    }

    @Test fun saverSlidesFillOnlyWithAutomatic() {
        val games = listOf(
            Game("Hero Game", "PS2", 1, SourceType.ROM, romPath = "/r/a.iso"),
            Game("Cover Game", "SNES", 1, SourceType.ROM, romPath = "/r/b.sfc"),
            Game("Tool", "App", 1, SourceType.APP, packageName = "com.example.tool"), // (an Android game the detector knows, see gameAppPackages)
            Game("Nothing", "GBA", 1, SourceType.ROM, romPath = "/r/c.gba"),
            Game("Gallery", "App", 1, SourceType.APP, packageName = "com.example.gallery")) // (850: a plain app)
        val art = mapOf(games[0].stableKey to GameArt(gridUrl = "c0", heroUrl = "h0"), games[1].stableKey to GameArt(gridUrl = "c1", heroUrl = null))
        val st = LauncherUiState(games = games, art = art, gameAppPackages = setOf("com.example.tool"))
        val before = saverSlides(st, games, automatic = false)
        assertEquals(listOf("h0"), before.map { it.imageUrl })
        val after = saverSlides(st, games, automatic = true).sortedBy { it.title }
        assertEquals(listOf("Cover Game", "Hero Game", "Tool"), after.map { it.title })
        assertTrue(after.first { it.title == "Cover Game" }.coverOnly)
        assertEquals("com.example.tool", after.first { it.title == "Tool" }.packageName)
        // a library with enough heroes keeps its heroes only
        val many = (0 until SAVER_FILL_BELOW).map { Game("H$it", "PS2", 1, SourceType.ROM, romPath = "/r/h$it.iso") }
        val manyArt = many.associate { it.stableKey to GameArt(gridUrl = null, heroUrl = "h${it.name}") } + art
        val all = many + games
        assertTrue(saverSlides(LauncherUiState(games = all, art = manyArt), all, automatic = true).none { it.coverOnly || it.packageName != null })
    }

    // ---- renders ----
    private lateinit var lib: List<Game>
    private lateinit var libArt: Map<String, GameArt>
    private lateinit var full: List<Game>
    private lateinit var fullArt: Map<String, GameArt>

    private fun libraries() {
        install("com.example.tide", "Tide Runner", icon(0xFF00897B.toInt(), 0xFF283593.toInt(), -1, 0))
        install("com.example.pocketemu", "Pocket Emu", icon(0xFFFF7043.toInt(), 0xFFC62828.toInt(), 0xFFFFF3E0.toInt(), 1))
        install("com.example.fileshelf", "File Shelf", icon(0xFFF5F7FA.toInt(), 0xFFDDE3EA.toInt(), 0xFF1E88E5.toInt(), 2))
        lib = listOf(
            Game("Tide Runner", "Android", 1, SourceType.APP, packageName = "com.example.tide"),
            Game("Pocket Emu", "Android", 1, SourceType.APP, packageName = "com.example.pocketemu"),
            Game("File Shelf", "Android", 1, SourceType.APP, packageName = "com.example.fileshelf"),
            Game("Star Knight: The Lost Crown", "PS1", 1, SourceType.ROM, romPath = "/r/1.chd"),
            Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/2.sfc"),
            Game("Crimson Drift", "PS2", 1, SourceType.ROM, romPath = "/r/4.iso"))
        libArt = mapOf(
            lib[3].stableKey to GameArt(gridUrl = file("cover", 600, 900, 0xFF0B2A5C.toInt(), 0xFF6A1B4D.toInt(), "STAR KNIGHT"), heroUrl = null),
            lib[5].stableKey to GameArt(gridUrl = file("c_crimson", 600, 900, 0xFF4E342E.toInt(), 0xFF1A237E.toInt(), "CRIMSON DRIFT"),
                wideGridUrl = file("w_crimson", 920, 430, 0xFF1B5E20.toInt(), 0xFF81C784.toInt(), "CRIMSON DRIFT"),
                heroUrl = file("h_crimson", 1280, 720, 0xFF37474F.toInt(), 0xFFFF7043.toInt(), "CRIMSON DRIFT")))
        full = listOf(
            Game("Crimson Drift", "PS2", 1, SourceType.ROM, romPath = "/r/4.iso"),
            Game("Glass Garden", "SNES", 1, SourceType.ROM, romPath = "/r/5.sfc"),
            Game("Iron Bloom", "GBA", 1, SourceType.ROM, romPath = "/r/6.gba"),
            Game("Lantern Bay", "PS1", 1, SourceType.ROM, romPath = "/r/7.chd"))
        fullArt = full.mapIndexed { i, g ->
            g.stableKey to GameArt(gridUrl = file("c$i", 600, 900, 0xFF4E342E.toInt() + i * 0x1100, 0xFF1A237E.toInt(), g.name.uppercase()),
                wideGridUrl = file("w$i", 920, 430, 0xFF1B5E20.toInt() + i * 0x0011, 0xFF81C784.toInt(), g.name.uppercase()),
                heroUrl = file("h$i", 1280, 720, 0xFF37474F.toInt(), 0xFFFF7043.toInt() - i * 0x0100, g.name.uppercase()))
        }.toMap()
    }

    /** Surfaces rendered: a StyleHome layout, or one of these. */
    private enum class Surf { STYLE, TILES, DETAILS, SAVER, DOCK }
    private val focusNames = listOf("android_game", "emulator", "utility", "cover_only", "no_art", "real_art")

    @Test fun realArtUntouchedAndGallery() {
        libraries()
        var surf by mutableStateOf(Surf.STYLE)
        var layout by mutableStateOf(HomeLayout.CINEMA)
        var useFull by mutableStateOf(false)
        var focus by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                androidx.compose.runtime.key(surf, layout, useFull, focus) {
                    val games = if (useFull) full else lib
                    val art = if (useFull) fullArt else libArt
                    val f = focus.coerceIn(0, games.size - 1)
                    when (surf) {
                        Surf.STYLE -> {
                            // (the apps are added to the library, as the owner's are; the focus follows the game by name - the home sorts the list)
                            val base = LauncherUiState(games = games, art = art, appearance = AppearanceSettings(homeLayout = layout, loopRow = false),
                                libraryApps = com.shelf.launcher.data.LibraryAppsSettings(added = games.mapNotNull { it.packageName }.toSet()))
                            val at = base.visibleGames.indexOfFirst { it.stableKey == games[f].stableKey }.coerceAtLeast(0)
                            StyleHome(layout, base.copy(focusedIndex = at),
                                art, emptyList(), StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {}),
                                modifier = Modifier.fillMaxSize())
                        }
                        Surf.TILES -> Box(Modifier.fillMaxSize().background(Color(0xFF15171C)).padding(top = 120.dp)) {
                            TileHomeRow(games = games, art = art, artOverrides = emptyMap(), focusedIndex = f, raProgress = emptyMap(), favorites = emptySet(),
                                cardArtType = CardArtType.COVER, cardSize = CardSize.MEDIUM, dimmed = false, onFocus = {}, onOpen = {})
                        }
                        Surf.DOCK -> CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = false)) {
                            Column(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                                GameDock(games = games, art = art, focusedIndex = f, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                                    onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {},
                                    artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                                    recentUnlocks = emptyList(), onCycleBadgeMode = {})
                            }
                        }
                        Surf.DETAILS -> androidx.compose.runtime.key(f) {
                            val g = games[f]
                            GameDetailsOverlay(game = g, art = art[g.stableKey], artOverride = null, metadata = null, metadataLoading = false, metadataReady = true,
                                raProgress = null, achievements = emptyList(), achievementsLoading = false, lastPlayedAt = null, playtimeMs = null, isFavorite = false,
                                scrollState = rememberScrollState(), selectedAction = DetailsAction.PLAY, onAction = {}, fillScreen = true)
                        }
                        Surf.SAVER -> androidx.compose.runtime.key(f) {
                            val g = games[f]
                            val slides = saverSlides(LauncherUiState(games = listOf(g), art = art), listOf(g), ArtFallback.automatic())
                            ScreenSaver(slides = slides, nowPlaying = null, showMusic = false, blackoutMinutes = 0, onDismiss = {})
                        }
                    }
                }
            }
        }
        val heroLayouts = listOf(HomeLayout.CINEMA, HomeLayout.ARCTIC, HomeLayout.DASH, HomeLayout.HUB, HomeLayout.PANELS, HomeLayout.RESUME,
            HomeLayout.MAGAZINE, HomeLayout.TWIN_SHOWCASE)
        val rowLayouts = HomeLayout.values().filter { it !in heroLayouts && styleHomeDraws(it) }
        val report = StringBuilder()
        val fails = ArrayList<String>()
        fun pair(name: String, check: (Int) -> Unit = {}) {
            val s = HashMap<String, android.graphics.Bitmap>()
            for (style in listOf(Features.MissingArt.AS_DESIGNED, Features.MissingArt.AUTOMATIC)) {
                Features.missingArt.value = style
                settle(); settle(20)
                val tag = if (style == Features.MissingArt.AS_DESIGNED) "before" else "after"
                s[tag] = stableShot().also { save(it, "${name}_$tag") }
            }
            val d = diff(s["before"]!!, s["after"]!!)
            report.append("$name diff=$d\n"); check(d)
        }
        // 1. real art untouched on every new surface (a library where every game has its own art)
        useFull = true
        for (l in heroLayouts + listOf(HomeLayout.LIVE, HomeLayout.CHAN, HomeLayout.SPOT)) { surf = Surf.STYLE; layout = l; focus = 0
            pair("realcheck_${l.name.lowercase()}") { if (it > 300) fails += "$l: real art changed under Automatic ($it px)" } }
        for (sf in listOf(Surf.TILES, Surf.DETAILS)) { surf = sf; focus = 0
            pair("realcheck_${sf.name.lowercase()}") { if (it > 300) fails += "$sf: real art changed under Automatic ($it px)" } }
        // (the screen saver's slow zoom runs on the wall clock - two captures differ by time alone; its check is the slides it shows)
        val st = LauncherUiState(games = full, art = fullArt)
        if (saverSlides(st, full, false).map { it.imageUrl }.toSet() != saverSlides(st, full, true).map { it.imageUrl }.toSet())
            fails += "SAVER: a library with real art shows other slides under Automatic"
        if (!sheet) { println("SMARTART812\n$report"); assertTrue(fails.joinToString("\n") + "\n" + report, fails.isEmpty()); return }
        // 2. the gallery: the mixed library, each entry focused on the hero surfaces; the row layouts once
        useFull = false
        for (l in heroLayouts) for (i in lib.indices) { surf = Surf.STYLE; layout = l; focus = i; pair("${l.name.lowercase()}_${focusNames[i]}") }
        for (sf in listOf(Surf.DETAILS, Surf.SAVER, Surf.TILES, Surf.DOCK)) for (i in lib.indices) { surf = sf; focus = i; pair("${sf.name.lowercase()}_${focusNames[i]}") }
        for (l in rowLayouts) { surf = Surf.STYLE; layout = l; focus = 3; pair("row_${l.name.lowercase()}") }
        // shapes: the app scene alone in every slot shape, before / after
        println("SMARTART812\n$report")
        java.io.File("build/sheet812/report.txt").writeText(report.toString())
        assertTrue(fails.joinToString("\n") + "\n" + report, fails.isEmpty())
    }

    /** Whether StyleHome draws [l] itself (the classic row / grid / tiles / hero carousel are drawn by LauncherScreen). */
    private fun styleHomeDraws(l: HomeLayout): Boolean = l !in setOf(HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.GRID, HomeLayout.HERO, HomeLayout.TV)

    @Test fun appSceneShapesSheet() {
        if (!sheet) return
        libraries()
        var style by mutableStateOf(Features.MissingArt.AS_DESIGNED)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                androidx.compose.runtime.key(style) {
                    Column(Modifier.fillMaxSize().background(Color(0xFF15171C)).padding(6.dp)) {
                        for ((pkg, name) in listOf("com.example.tide" to "Tide Runner", "com.example.pocketemu" to "Pocket Emu", "com.example.fileshelf" to "File Shelf")) {
                            Row(Modifier.padding(bottom = 6.dp)) {
                                AppIconArt(pkg, wide = true, modifier = Modifier.size(250.dp, 117.dp), title = name)
                                Box(Modifier.size(6.dp))
                                AppIconArt(pkg, wide = false, modifier = Modifier.size(117.dp, 117.dp))
                                Box(Modifier.size(6.dp))
                                AppIconArt(pkg, wide = false, modifier = Modifier.size(78.dp, 117.dp))
                                Box(Modifier.size(6.dp))
                                Box(Modifier.size(160.dp, 117.dp)) {
                                    if (ArtFallback.automatic()) AppArtScene(pkg, Modifier.size(160.dp, 56.dp), title = name)
                                    else AppIconArt(pkg, wide = true, modifier = Modifier.size(160.dp, 56.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        for (s in listOf(Features.MissingArt.AS_DESIGNED, Features.MissingArt.AUTOMATIC)) {
            Features.missingArt.value = s; style = s; settle(); settle(20)
            save(stableShot(), "shapes_apps_${if (s == Features.MissingArt.AS_DESIGNED) "before" else "after"}")
        }
    }
}
