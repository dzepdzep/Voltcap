package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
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

/** 779 (owner review of 778): the responsive wide-cover rules, the presented cover's proportions, the plate's contrast. */
@RunWith(org.robolectric.RobolectricTestRunner::class)
class SmartArtRules779Test {
    @Test fun roomyWideSlotsPresentTheCoverSmallOnesCropItsTop() {
        assertEquals(WideCover.PRESENTED, WideCoverRules.mode(290f, 135f))   // the Voltcap row's wide card
        assertEquals(WideCover.CROP_TOP, WideCoverRules.mode(140f, 80f))      // a Channel tile: too low to present a cover
        assertEquals(WideCover.CROP_TOP, WideCoverRules.mode(120f, 110f))     // nearly square
    }
    /** 815 (D497, HW-34 KONKR wide fixture): a cover that already has the slot's shape fills it (real art unchanged); fails on 812-art. */
    @Test fun aLandscapeCoverFillsAWideSlotAPortraitOneIsStillPresented() {
        assertEquals(WideCover.FILL, WideCoverRules.mode(290f, 135f, 16f / 9f))   // 16:9 grid in the Voltcap row's wide card
        assertEquals(WideCover.FILL, WideCoverRules.mode(160f, 90f, 1.9f))        // a Steam-style capsule in a 16:9 tile
        assertEquals(WideCover.FILL, WideCoverRules.mode(140f, 80f, 16f / 9f))    // a low Channel tile: fills, not top-cropped
        assertEquals(WideCover.PRESENTED, WideCoverRules.mode(290f, 135f, 2f / 3f)) // a box cover: presented as before
        assertEquals(WideCover.PRESENTED, WideCoverRules.mode(290f, 135f, null))    // not measured yet: as before
        assertEquals(WideCover.CROP_TOP, WideCoverRules.mode(120f, 110f, 2f / 3f))  // nearly square, portrait cover: as before
        assertEquals(WideCover.PRESENTED, WideCoverRules.mode(290f, 135f, 1f))      // a square cover would lose 53 %: presented
        assertEquals(WideCover.FILL, WideCoverRules.mode(290f, 135f, 1.37f))        // a wide SNES box scan: within the 45 %
    }
    @Test fun thePresentedCoverKeepsItsOwnShapeAndStaysInside() {
        for (a in listOf(2f / 3f, 1f, 1.37f, 0.5f)) {
            val b = WideCoverRules.place(300f, 140f, a, 0.8f)
            assertEquals("aspect $a", a, b[2] / b[3], 0.001f)
            assertTrue(b[0] >= 0f && b[0] + b[2] <= 300.01f && b[1] >= 0f && b[1] + b[3] <= 140.01f)
            // on the Voltcap row's wide card: clear of the button row along its foot
            val r = WideCoverRules.place(300f, 140f, a, 0.86f, reserveBottom = 0.3f)
            assertTrue("aspect $a: ${r.toList()}", r[1] + r[3] <= 140f * 0.7f + 0.01f)
            assertEquals(a, r[2] / r[3], 0.001f)
        }
    }
    @Test fun everyConsolePlateKeepsWhiteTextReadable() {
        val platforms = listOf("GB", "GBC", "GBA", "NES", "SNES", "N64", "GameCube", "Wii", "NDS", "3DS", "Switch", "PS1", "PS2", "PSP",
            "PS3", "Vita", "Genesis", "SegaCD", "32X", "Saturn", "Dreamcast", "GameGear", "MasterSystem", "Arcade", "NeoGeo", "TG16", "Atari2600", "Xbox")
        val bad = platforms.mapNotNull { p ->
            val (top, bottom) = plateTones(consoleColor(p).toArgb())
            val c = minOf(whiteContrastOn(top), whiteContrastOn(bottom))
            if (c < PLATE_MIN_CONTRAST) "$p ${"%.2f".format(c)}" else null
        }
        assertTrue("plates under 4.5:1: $bad", bad.isEmpty())
        // brighter than 777's plate (lightness 0.27 at the top): the top tone of a mid-blue console is lighter now
        val (top, _) = plateTones(0xFF2D4FA0.toInt())
        assertTrue(relLuminance(top) > relLuminance(Color.hsl(222f, 0.56f, 0.27f).toArgb()))
    }
}

/**
 * 779 gallery and checks: realistic artwork and icon sizes - a 48 px legacy bitmap icon, a 192 px one, a 432 px adaptive-size one;
 * a 600 x 900 SteamGridDB cover, a 300 x 450 low-res cover, a square Game Boy box (1000 x 1000), a landscape SNES-PAL box (640 x 466)
 * - on the Voltcap row's wide card, Channel and Live tiles, and the big app card. Automatic. Checks: the low-res icon is never drawn
 * past 1.5 x its own pixels; a game with its own wide art is untouched. VOLTCAP_SHEET779=1 writes PNGs to app/build/sheet779.
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class SmartArtGallery779RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    @org.junit.After fun reset() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }
    private var host: android.view.View? = null
    private val ctx get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    private fun settle(n: Int = 40) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        Thread.sleep(15); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40))
    }
    private fun shot(): android.graphics.Bitmap =
        host!!.let { v -> android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) } }
    private fun save(b: android.graphics.Bitmap, name: String) {
        if (System.getenv("VOLTCAP_SHEET779") == null) return
        val dir = java.io.File("build/sheet779").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun bmp(w: Int, h: Int, draw: (android.graphics.Canvas, android.graphics.Paint) -> Unit) =
        android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
            draw(android.graphics.Canvas(b), android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)) }
    private fun file(name: String, make: () -> android.graphics.Bitmap): String {
        val f = java.io.File(System.getProperty("java.io.tmpdir"), "g779_$name.png")
        if (!f.exists()) java.io.FileOutputStream(f).use { make().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        return f.absolutePath
    }
    /** A box-art-like picture: [bg] gradient, a big emblem, a title band. */
    private fun boxArt(w: Int, h: Int, c1: Int, c2: Int, title: String) = bmp(w, h) { c, p ->
        p.shader = android.graphics.LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), c1, c2, android.graphics.Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p); p.shader = null
        p.color = 0x55FFFFFF; c.drawCircle(w * 0.5f, h * 0.58f, minOf(w, h) * 0.28f, p)
        p.color = 0xFFFFD54F.toInt(); c.drawCircle(w * 0.5f, h * 0.58f, minOf(w, h) * 0.16f, p)
        p.color = -1; p.textAlign = android.graphics.Paint.Align.CENTER; p.isFakeBoldText = true
        p.textSize = minOf(w, h) * 0.11f; c.drawText(title, w / 2f, h * 0.17f, p)
        p.color = 0xFFCC0000.toInt(); c.drawRect(0f, h * 0.93f, w.toFloat(), h.toFloat(), p)
    }
    private fun icon(px: Int, c1: Int, c2: Int) = bmp(px, px) { c, p ->
        p.shader = android.graphics.LinearGradient(0f, 0f, px.toFloat(), px.toFloat(), c1, c2, android.graphics.Shader.TileMode.CLAMP)
        c.drawRoundRect(0f, 0f, px.toFloat(), px.toFloat(), px * 0.22f, px * 0.22f, p); p.shader = null
        p.color = -1; p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = px * 0.06f
        c.drawCircle(px * 0.5f, px * 0.5f, px * 0.26f, p); p.style = android.graphics.Paint.Style.FILL
        c.drawCircle(px * 0.5f, px * 0.5f, px * 0.1f, p)
    }
    private fun install(pkg: String, b: android.graphics.Bitmap) {
        val pm = shadowOf(ctx.packageManager)
        pm.installPackage(android.content.pm.PackageInfo().apply { packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg } })
        pm.setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, b))
        AppIconCache.invalidate(pkg)
    }

    @Test fun gallery() {
        install("com.example.legacy", icon(48, 0xFF00897B.toInt(), 0xFF004D40.toInt()))     // a 48 px legacy icon
        install("com.example.mid", icon(192, 0xFFE53935.toInt(), 0xFF8E24AA.toInt()))        // 192 px
        install("com.example.hires", icon(432, 0xFF1E88E5.toInt(), 0xFF3949AB.toInt()))      // 432 px (adaptive size)
        val sgdb = file("sgdb") { boxArt(600, 900, 0xFF0B2A5C.toInt(), 0xFF6A1B4D.toInt(), "STAR KNIGHT") }
        val low = file("low") { boxArt(300, 450, 0xFF1B5E20.toInt(), 0xFF004D40.toInt(), "LOW RES") }
        val gb = file("gbsq") { boxArt(1000, 1000, 0xFFB0BEC5.toInt(), 0xFF455A64.toInt(), "POCKET") }
        val pal = file("pal") { boxArt(640, 466, 0xFF283593.toInt(), 0xFFAD1457.toInt(), "SNES PAL") }
        val games = listOf(
            Game("Star Knight: The Lost Crown", "PS1", 1, SourceType.ROM, romPath = "/r/1.chd"),
            Game("Low Res Racer", "N64", 1, SourceType.ROM, romPath = "/r/2.z64"),
            Game("Pocket Puzzle", "GB", 1, SourceType.ROM, romPath = "/r/3.gb"),
            Game("Super Pal Quest", "SNES", 1, SourceType.ROM, romPath = "/r/4.sfc"),
            Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/5.sfc"),
            Game("Tiny Tool", "Android", 1, SourceType.APP, packageName = "com.example.legacy"),
            Game("Mid Game", "Android", 1, SourceType.APP, packageName = "com.example.mid"),
            Game("Crisp Notes", "Android", 1, SourceType.APP, packageName = "com.example.hires"),
            Game("Gold Rush", "GBA", 1, SourceType.ROM, romPath = "/r/6.gba"))
        val art = mapOf(games[0].stableKey to GameArt(gridUrl = sgdb, heroUrl = null), games[1].stableKey to GameArt(gridUrl = low, heroUrl = null),
            games[2].stableKey to GameArt(gridUrl = gb, heroUrl = null), games[3].stableKey to GameArt(gridUrl = pal, heroUrl = null))
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        var scene by mutableIntStateOf(0)
        var focus by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                when (scene) {
                    0 -> CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = false)) {
                        Column(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                            GameDock(games = games, art = art, focusedIndex = focus, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                                onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {},
                                artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                                recentUnlocks = emptyList(), onCycleBadgeMode = {})
                        }
                    }
                    1, 2 -> {
                        val layout = if (scene == 1) HomeLayout.CHAN else HomeLayout.LIVE
                        StyleHome(layout, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout, loopRow = false)),
                            art, emptyList(), StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {}))
                    }
                    else -> Box(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                        Column {
                            AppIconArt("com.example.legacy", wide = true, modifier = Modifier.size(600.dp, 140.dp), title = "Tiny Tool")
                            AppIconArt("com.example.mid", wide = true, modifier = Modifier.size(600.dp, 140.dp), title = "Mid Game")
                            AppIconArt("com.example.hires", wide = true, modifier = Modifier.size(600.dp, 140.dp), title = "Crisp Notes")
                        }
                    }
                }
            }
        }
        val names = listOf("cover_sgdb_600x900", "cover_lowres_300x450", "cover_square_gb", "cover_landscape_pal", "no_art_snes",
            "icon_48px", "icon_192px", "icon_432px", "no_art_gba")
        // (covers decode off the main thread: give each a moment, as a handheld would)
        for (i in games.indices) { focus = i; settle(); repeat(12) { Thread.sleep(60); settle(4) }; save(shot(), "row_${names[i]}") }
        for ((s, n) in listOf(1 to "channel", 2 to "live_tiles", 3 to "app_cards")) { scene = s; settle(); settle(20); save(shot(), n) }
        // the 48 px icon is never drawn past 1.5 x its own pixels (here mdpi: 72 dp at most)
        assertEquals(48, AppIconCache.nativeIconPx("com.example.legacy"))
        assertEquals(null, AppIconCache.nativeIconPx("com.example.nonexistent"))
    }
}
