package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.graphics.asAndroidBitmap
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 776 (owner 29 Nov, Smart Artwork Fallback): the pure tier rules. */
class ArtFallback776Test {
    private val auto = Features.MissingArt.AUTOMATIC
    private val crop = Features.MissingArt.CROP

    @Test fun tiersInOrder() {
        assertEquals(ArtTier.A_LANDSCAPE, ArtFallback.tier(landscape = true, picture = true, appIcon = true))
        assertEquals(ArtTier.B_ADAPTED, ArtFallback.tier(landscape = false, picture = true, appIcon = true))
        assertEquals(ArtTier.C_STYLED, ArtFallback.tier(landscape = false, picture = false, appIcon = true))
        assertEquals(ArtTier.D_MINIMAL, ArtFallback.tier(landscape = false, picture = false, appIcon = false))
    }

    @Test fun aPortraitCoverIsKeptWholeOnAWideCard() {
        // Cover look, the wide card (~2.1:1), only a 2:3 cover: whole over its soft copy - a crop would cut ~68 %
        assertTrue(ArtFallback.wholeInWide(auto, banner = true, capsuleLook = false, coverOnly = true, art = null, room = 2.1f))
        // the same unfocused (a portrait card): as it was - it fills
        assertFalse(ArtFallback.wholeInWide(auto, banner = false, capsuleLook = false, coverOnly = true, art = null, room = 0.7f))
        // a wide box scan that nearly fits the card: cropped (little lost)
        assertFalse(ArtFallback.wholeInWide(auto, banner = true, capsuleLook = false, coverOnly = true, art = 1.95f, room = 2.1f))
        // a game with its own wide / hero art: never
        assertFalse(ArtFallback.wholeInWide(auto, banner = true, capsuleLook = false, coverOnly = false, art = null, room = 2.1f))
    }

    @Test fun capsuleLookKeptAndCropIsTheOldLook() {
        assertTrue(ArtFallback.wholeInWide(auto, banner = false, capsuleLook = true, coverOnly = true, art = null, room = 2.1f)) // update 373, unchanged
        assertFalse(ArtFallback.wholeInWide(crop, banner = true, capsuleLook = false, coverOnly = true, art = null, room = 2.1f))
        assertFalse(ArtFallback.wholeInWide(crop, banner = true, capsuleLook = true, coverOnly = true, art = null, room = 2.1f))
    }

    /** 777 (owner: "Do not silently change existing artwork presentation"): As designed is the default and draws exactly as before 776. */
    @Test fun asDesignedChangesNothing() {
        val asIs = Features.MissingArt.AS_DESIGNED
        // (817, owner 3 Dec: Automatic is the default for 0.7.1; As designed stays an explicit choice - MissingArtDefault816Test)
        assertEquals(Features.MissingArt.AUTOMATIC, Features.missingArt.default)
        // the Cover look's wide card crops as before; the Capsule look keeps update 373's whole cover
        assertFalse(ArtFallback.wholeInWide(asIs, banner = true, capsuleLook = false, coverOnly = true, art = null, room = 2.1f))
        assertTrue(ArtFallback.wholeInWide(asIs, banner = false, capsuleLook = true, coverOnly = true, art = null, room = 2.1f))
        // other layouts' wide slots: only with Automatic
        assertFalse(ArtFallback.coverInWide(false, "c", "c", 2f))
        assertTrue(ArtFallback.coverInWide(true, "c", "c", 2f))
        assertFalse(ArtFallback.coverInWide(true, "w", "c", 2f))      // its own wide art: as it is
        assertFalse(ArtFallback.coverInWide(true, "c", "c", 0.7f))    // a portrait slot: as it is
    }

    /** 777: the ambient field takes the icon's colours, never its white glyph or transparent corners (the grey smudge). */
    @Test fun ambientIgnoresGlyphAndCorners() {
        val w = 8; val h = 8
        val red = 0xFFD02020.toInt(); val white = 0xFFFFFFFF.toInt()
        val px = IntArray(w * h) { i -> val x = i % w; val y = i / w
            when { x == 0 && y == 0 -> 0x00000000; x in 3..4 -> white; else -> red } }
        val cells = ambientCells(px, w, h, 3, 2)
        assertTrue(cells.all { it == red })                              // every cell the icon's red, no white mixed in
        val grey = IntArray(w * h) { 0xFF808080.toInt() }
        assertEquals(0xFF808080.toInt(), ambientCells(grey, w, h, 1, 1)[0]) // a colourless icon: its plain average
    }

    @Test fun styledCapsuleKeepsTheIconAMark() {
        assertEquals(176f, styledIconSide(900f, 400f), 0.01f)          // never blown up past 176 dp
        assertEquals(58f, styledIconSide(400f, 100f), 0.01f)           // ~58 % of the card's height
        assertEquals(36f, styledIconSide(120f, 200f), 0.01f)           // at most 30 % of its width
    }

    @Test fun iconsLoadAtTheSizeTheyAreDrawn() {
        assertEquals(192, ArtFallback.iconPx(96f))
        assertEquals(192, ArtFallback.iconPx(220f))
        assertEquals(288, ArtFallback.iconPx(300f))
        assertEquals(384, ArtFallback.iconPx(420f))
        assertEquals(384, ArtFallback.iconPx(2000f))   // never more
    }
}

/**
 * 776: the Voltcap row, Cover look, the game you're on opening wide with only a portrait cover (red band at its top, blue at its
 * bottom - where a crop cuts). Automatic: both bands visible on the wide card (the whole cover); Crop to fill (the look before
 * 776): neither. Fails on the old code (the band is cut away). VOLTCAP_SHEET776=1 writes PNGs to app/build/sheet776 (CLOUD RENDER).
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class SmartArt776RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; JvmImageDecoding.install(androidx.test.core.app.ApplicationProvider.getApplicationContext()) }
    @org.junit.After fun reset() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun shot(): android.graphics.Bitmap {
        val v = host!!
        return android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
    }
    private fun save(b: android.graphics.Bitmap, name: String) {
        if (System.getenv("VOLTCAP_SHEET776") == null) return
        val dir = java.io.File("build/sheet776").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** A 600 x 900 "cover": red band (top 12 %), blue band (bottom 12 %), grey between with a white title block. */
    private fun coverFile(): String {
        val f = java.io.File(System.getProperty("java.io.tmpdir"), "cover776.png")
        if (!f.exists()) {
            val b = android.graphics.Bitmap.createBitmap(600, 900, android.graphics.Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(b); val p = android.graphics.Paint()
            c.drawColor(0xFF7A7F88.toInt())
            p.color = 0xFFE01010.toInt(); c.drawRect(0f, 0f, 600f, 108f, p)
            p.color = 0xFF1030E0.toInt(); c.drawRect(0f, 792f, 600f, 900f, p)
            p.color = -1; c.drawRect(90f, 300f, 510f, 520f, p)
            java.io.FileOutputStream(f).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        return JvmImageDecoding.path(f) // (812: loads on Windows too)
    }

    private fun count(b: android.graphics.Bitmap, pred: (Int, Int, Int) -> Boolean): Int {
        var n = 0
        for (y in 0 until b.height step 2) for (x in 0 until b.width step 2) {
            val c = b.getPixel(x, y); if (pred((c shr 16) and 255, (c shr 8) and 255, c and 255)) n++
        }
        return n
    }

    @Test fun coverOnlyGameOpensWideWhole() {
        val cover = coverFile()
        val games = listOf("Cover Only", "Second", "Third").mapIndexed { i, n -> Game(n, "PS1", 1, SourceType.ROM, romPath = "/r/$i.chd") }
        val art = mapOf(games[0].stableKey to GameArt(gridUrl = cover, heroUrl = null))
        var style by mutableStateOf(Features.MissingArt.AS_DESIGNED)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Features.missingArt.value = style
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                CompositionLocalProvider(LocalCardLook provides CardLook(loopRow = false)) {
                    Column(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                        GameDock(games = games, art = art, focusedIndex = 0, lastPlayedAt = emptyMap(), raProgress = emptyMap(),
                            onFocus = {}, onLaunch = {}, onOpenOptions = {}, onViewAchievements = {}, favorites = emptySet(), onToggleFavorite = {},
                            artOverrides = emptyMap(), badgeMode = com.shelf.launcher.AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                            recentUnlocks = emptyList(), onCycleBadgeMode = {})
                    }
                }
            }
        }
        // (Coil decodes off the main thread: wait until the cover is drawn - the crop shows its grey middle)
        frames(120)
        repeat(40) { if (count(shot()) { r, g, b -> r in 110..135 && g in 115..140 && b in 125..150 } < 200) { Thread.sleep(100); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); frames(6) } }
        val red = { r: Int, g: Int, b: Int -> r > 180 && g < 70 && b < 70 }
        val blue = { r: Int, g: Int, b: Int -> b > 60 && b > r * 2 && b > g * 2 } // (under the card's bottom shade it is darker)
        val before = shot(); save(before, "cover_only_AS_DESIGNED_before")
        style = Features.MissingArt.AUTOMATIC
        frames(60); repeat(10) { Thread.sleep(100); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); frames(6) }
        val after = shot(); save(after, "cover_only_AUTOMATIC_after")
        val rb = count(before, red); val bb = count(before, blue); val ra = count(after, red); val ba = count(after, blue)
        println("SMARTART776 crop red=$rb blue=$bb | automatic red=$ra blue=$ba")
        // (779: the cover stands above the card's button row - smaller than 776's, so its 12 % top band is ~140 px here at mdpi)
        assertTrue("Automatic: the cover's top band must show on the wide card (red=$ra)", ra > 100)
        assertTrue("Automatic: the cover's bottom band must show too (blue=$ba)", ba > 200)
        assertTrue("Automatic shows more of the cover than the crop (red $ra vs $rb)", ra > rb * 2)
        assertTrue("the crop was measured with the cover drawn", count(before) { r, g, b -> r in 110..135 && g in 115..140 && b in 125..150 } >= 200)
    }
}

/**
 * 776 (tier C): an app without art on the Voltcap row's wide card, on a dense screen (xxhdpi): its icon is drawn ~110 dp = 330 px,
 * so it is loaded at that size (288 / 384), not the 192 px copy blown up (soft). Also writes the before / after icon crop
 * (VOLTCAP_SHEET776): the 192 px icon scaled to the drawn size next to the large one.
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-xxhdpi")
internal class SharpAppIcon776RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue }
    private val pkg = "com.example.sharp776"
    private var host: android.view.View? = null

    /** A detailed 512 px icon: a coloured disc with thin rings (fine detail that a 192 px copy loses). */
    private fun icon(): android.graphics.drawable.Drawable {
        val b = android.graphics.Bitmap.createBitmap(512, 512, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.color = 0xFF2E7DD1.toInt(); c.drawRoundRect(0f, 0f, 512f, 512f, 110f, 110f, p)
        p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = 3f; p.color = -1
        for (r in 40..230 step 12) c.drawCircle(256f, 256f, r.toFloat(), p)
        return android.graphics.drawable.BitmapDrawable(androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>().resources, b)
    }

    @org.junit.After fun reset() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }

    /** 777: the ambient field stays calm under white text - never brighter than 0.4, never neon (android.graphics.Color: Robolectric). */
    @Test fun ambientCellsStayCalm() {
        for (c in listOf(0xFFFFFF00.toInt(), 0xFF00FF00.toInt(), 0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFF2E7DD1.toInt())) {
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(ambientCell(c), hsv)
            assertTrue("cell of ${Integer.toHexString(c)}: $hsv", hsv[2] in 0.199f..0.401f && hsv[1] <= 0.601f)
        }
    }

    @Test fun wideAppCardLoadsItsIconSharp() {
        Features.missingArt.value = Features.MissingArt.AUTOMATIC
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val pm = shadowOf(ctx.packageManager)
        pm.installPackage(android.content.pm.PackageInfo().apply {
            packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg; name = "Sharp" }
        })
        val drawable = icon()
        pm.setApplicationIcon(pkg, drawable)
        AppIconCache.invalidate(pkg)
        // (a hero-sized wide card - TV room / Arcade / the second screen's big card: 560 x 300 dp - its icon 156 dp = 468 px here)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(Color(0xFF15171C))) {
                    AppIconArt(pkg, wide = true, modifier = Modifier.size(560.dp, 300.dp), title = "Sharp App")
                }
            }
        }
        repeat(30) {
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
            Thread.sleep(30); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        }
        val large = listOf(288, 384).firstNotNullOfOrNull { AppIconCache.cachedLarge(pkg, it)?.let { b -> it to b } }
        println("SHARP776 large=${large?.first} small=${AppIconCache.cachedIcon(pkg)?.width}")
        assertTrue("the wide card's icon must be loaded at its drawn size (288 / 384), not only 192", large != null)
        if (System.getenv("VOLTCAP_SHEET776") != null) {
            val v = host!!
            val shot = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
            val dir = java.io.File("build/sheet776").apply { mkdirs() }
            java.io.FileOutputStream(java.io.File(dir, "app_hero_card_after.png")).use { shot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            // the icon at the drawn size: the 192 copy scaled up (before) | the large one (after)
            val side = 468
            val cmp = android.graphics.Bitmap.createBitmap(side * 2 + 12, side, android.graphics.Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(cmp); c.drawColor(0xFF15171C.toInt())
            val p = android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)
            val small = (drawable as android.graphics.drawable.BitmapDrawable).bitmap.let { android.graphics.Bitmap.createScaledBitmap(it, 192, 192, true) }
            c.drawBitmap(small, null, android.graphics.Rect(0, 0, side, side), p)
            c.drawBitmap(large!!.second.asAndroidBitmap(), null, android.graphics.Rect(side + 12, 0, side * 2 + 12, side), p)
            java.io.FileOutputStream(java.io.File(dir, "app_icon_192_vs_large.png")).use { cmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
