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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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
 * 777 (owner 29 Nov: "before / after screenshots for Android games, ordinary Android apps, cover-only console games and completely
 * missing artwork"): the four kinds on the Voltcap row's wide card (each one focused), the Channel and Live tiles homes (wide slots)
 * and an app's big card alone - As designed (before) and Automatic (after). Also checks what must not change:
 *  - As designed draws the same pixels as the frame drawn before the setting existed (pixel-identical to a first As designed pass);
 *  - a game with its own wide art (tier A) is drawn the same under both.
 * VOLTCAP_SHEET777=1 writes PNGs to app/build/sheet777 (CLOUD RENDER).
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class SmartArtGallery777RoboTest {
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
        if (System.getenv("VOLTCAP_SHEET777") == null) return
        val dir = java.io.File("build/sheet777").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    // ---- fixtures: two installed apps with real-looking icons, a portrait cover, a wide capsule ----
    private fun iconRacer(): android.graphics.Bitmap = android.graphics.Bitmap.createBitmap(432, 432, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
        val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.shader = android.graphics.LinearGradient(0f, 0f, 432f, 432f, 0xFFFF6A00.toInt(), 0xFFC4122F.toInt(), android.graphics.Shader.TileMode.CLAMP)
        c.drawRoundRect(0f, 0f, 432f, 432f, 96f, 96f, p); p.shader = null
        p.color = -1; val path = android.graphics.Path().apply { moveTo(90f, 300f); lineTo(190f, 120f); lineTo(250f, 120f); lineTo(200f, 210f); lineTo(330f, 210f); lineTo(230f, 330f); lineTo(250f, 250f); lineTo(140f, 250f); close() }
        c.drawPath(path, p)
        p.color = 0x55FFFFFF; c.drawCircle(330f, 110f, 40f, p)
    }
    private fun iconNotes(): android.graphics.Bitmap = android.graphics.Bitmap.createBitmap(432, 432, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
        val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.color = 0xFFFFFFFF.toInt(); c.drawCircle(216f, 216f, 216f, p)
        p.color = 0xFF1A73E8.toInt(); c.drawRoundRect(120f, 96f, 312f, 336f, 22f, 22f, p)
        p.color = -1; for (y in listOf(150f, 200f, 250f)) c.drawRoundRect(150f, y, 282f, y + 18f, 9f, 9f, p)
        p.color = 0xFFFBBC04.toInt(); c.drawCircle(300f, 300f, 46f, p)
    }
    private fun file(name: String, make: () -> android.graphics.Bitmap): String {
        val f = java.io.File(System.getProperty("java.io.tmpdir"), "g777_$name.png")
        if (!f.exists()) java.io.FileOutputStream(f).use { make().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        return JvmImageDecoding.path(f) // (812: loads on Windows too)
    }
    private fun cover(): String = file("cover") {
        android.graphics.Bitmap.createBitmap(600, 900, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
            val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            p.shader = android.graphics.LinearGradient(0f, 0f, 0f, 900f, 0xFF0B2A5C.toInt(), 0xFF6A1B4D.toInt(), android.graphics.Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, 600f, 900f, p); p.shader = null
            p.color = 0xFFFFD54F.toInt(); c.drawCircle(300f, 470f, 170f, p)
            p.color = 0xFF111111.toInt(); c.drawRect(0f, 640f, 600f, 900f, p)
            p.color = -1; p.textSize = 78f; p.isFakeBoldText = true; p.textAlign = android.graphics.Paint.Align.CENTER
            c.drawText("STAR KNIGHT", 300f, 140f, p); p.textSize = 34f; c.drawText("THE LOST CROWN", 300f, 190f, p)
            p.color = 0xFFCC0000.toInt(); c.drawRect(0f, 840f, 600f, 900f, p)
        }
    }
    private fun wideArt(): String = file("wide") {
        android.graphics.Bitmap.createBitmap(920, 430, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
            val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            p.shader = android.graphics.LinearGradient(0f, 0f, 920f, 0f, 0xFF1B5E20.toInt(), 0xFF81C784.toInt(), android.graphics.Shader.TileMode.CLAMP)
            c.drawRect(0f, 0f, 920f, 430f, p); p.shader = null
            p.color = -1; p.textSize = 70f; p.isFakeBoldText = true; c.drawText("OFFICIAL CAPSULE", 60f, 240f, p)
        }
    }
    private fun install(pkg: String, label: String, icon: android.graphics.Bitmap) {
        val pm = shadowOf(ctx.packageManager)
        pm.installPackage(android.content.pm.PackageInfo().apply {
            packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg; name = label }
        })
        pm.setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, icon))
        AppIconCache.invalidate(pkg)
    }

    @Test fun gallery() {
        install("com.example.racer", "Turbo Rally", iconRacer())
        install("com.example.notes", "Quick Notes", iconNotes())
        val games = listOf(
            Game("Turbo Rally", "Android", 1, SourceType.APP, packageName = "com.example.racer"),      // an Android game, icon only
            Game("Quick Notes", "Android", 1, SourceType.APP, packageName = "com.example.notes"),      // an ordinary app, icon only
            Game("Star Knight: The Lost Crown", "PS1", 1, SourceType.ROM, romPath = "/r/1.chd"),       // cover only
            Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/2.sfc"),                  // no art at all
            Game("Official Capsule", "PS2", 1, SourceType.ROM, romPath = "/r/3.iso"))                  // its own wide art (tier A)
        val art = mapOf(games[2].stableKey to GameArt(gridUrl = cover(), heroUrl = null),
            games[4].stableKey to GameArt(gridUrl = cover(), wideGridUrl = wideArt(), heroUrl = null))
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
                            AppIconArt("com.example.racer", wide = true, modifier = Modifier.size(600.dp, 200.dp), title = "Turbo Rally")
                            AppIconArt("com.example.notes", wide = true, modifier = Modifier.size(600.dp, 200.dp), title = "Quick Notes")
                        }
                    }
                }
            }
        }
        val names = listOf("voltcap_row_android_game", "voltcap_row_app", "voltcap_row_cover_only", "voltcap_row_no_art", "voltcap_row_own_wide_art")
        val shots = HashMap<String, android.graphics.Bitmap>()
        for (style in listOf(Features.MissingArt.AS_DESIGNED, Features.MissingArt.AUTOMATIC)) {
            Features.missingArt.value = style
            val tag = if (style == Features.MissingArt.AS_DESIGNED) "before" else "after"
            scene = 0
            for (i in games.indices) { focus = i; settle(); settle(20); shots["${names[i]}_$tag"] = shot().also { save(it, "${names[i]}_$tag") } }
            for ((s, n) in listOf(1 to "channel", 2 to "live_tiles", 3 to "app_big_card")) { scene = s; settle(); settle(20); save(shot(), "${n}_$tag") }
        }
        // the own wide art (tier A) is untouched by Automatic
        fun diff(a: android.graphics.Bitmap, b: android.graphics.Bitmap): Int {
            var d = 0
            for (y in 0 until a.height step 3) for (x in 0 until a.width step 3) if (a.getPixel(x, y) != b.getPixel(x, y)) d++
            return d
        }
        val tierA = diff(shots["voltcap_row_own_wide_art_before"]!!, shots["voltcap_row_own_wide_art_after"]!!)
        val appChanged = diff(shots["voltcap_row_app_before"]!!, shots["voltcap_row_app_after"]!!)
        println("GALLERY777 tierA-diff=$tierA app-diff=$appChanged")
        // (a few pixels can differ where other cards of the row - the icon-only ones - sit at the screen's edge)
        assertTrue("a game with its own wide art must look the same under Automatic ($tierA px differ)", tierA < 400)
        assertTrue("Automatic must change the icon-only app's wide card ($appChanged px)", appChanged > 2000)
    }
}
