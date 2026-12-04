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
 * 811 (owner 2 Dec: coverless entries in wide capsules, hero cards and banners; real retail covers preserved): Cinema, Arctic,
 * Magazine, Twin showcase, Night (row thumbnails) and Twin desk (list tiles) - before (As designed) and after (Missing wide artwork › Automatic) with
 *  - a library where every game has its own art: the two settings draw the same (real art untouched - the shared SmartTileArt /
 *    SmartBackdrop hand over to the layout's own drawing);
 *  - a library of an Android game, an app, a cover-only game and a game with nothing: Automatic changes what is drawn (presented
 *    covers, styled app cards, console plates) - no dark box with a name.
 * VOLTCAP_SHEET811=1 writes PNGs to app/build/sheet811 (CLOUD RENDER).
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-mdpi")
internal class SmartArt811RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() {
        JvmImageDecoding.install(ctx) // (812: real pictures in a local Windows render too)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue; StyleArtFailed.clear()
        // (the heroes' slow zoom would make two captures differ by time alone - animations off, as a device with them off)
        android.provider.Settings.Global.putFloat(ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
    }
    @org.junit.After fun reset() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }
    private var host: android.view.View? = null
    private val ctx get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()

    private fun settle(n: Int = 40) = repeat(n) {
        Thread.sleep(15); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40))
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
    }
    /** A frame once the screen has stopped changing (pictures loaded, fades done): two captures in a row the same, up to ~6 s. */
    private fun stableShot(): android.graphics.Bitmap {
        var prev = shot()
        repeat(20) {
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
        if (System.getenv("VOLTCAP_SHEET811") == null) return
        val dir = java.io.File("build/sheet811").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun file(name: String, w: Int, h: Int, top: Int, bottom: Int, label: String): String {
        val f = java.io.File(System.getProperty("java.io.tmpdir"), "g811_$name.png")
        if (!f.exists()) java.io.FileOutputStream(f).use { out ->
            android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
                val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                p.shader = android.graphics.LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), top, bottom, android.graphics.Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p); p.shader = null
                p.color = -1; p.textSize = h / 9f; p.isFakeBoldText = true; p.textAlign = android.graphics.Paint.Align.CENTER
                c.drawText(label, w / 2f, h / 5f, p)
                p.color = 0x66FFFFFF; c.drawCircle(w / 2f, h * 0.55f, minOf(w, h) / 4f, p)
            }.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        return JvmImageDecoding.path(f) // (812: loads on Windows too)
    }
    private fun icon(): android.graphics.Bitmap = android.graphics.Bitmap.createBitmap(432, 432, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
        val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        p.shader = android.graphics.LinearGradient(0f, 0f, 432f, 432f, 0xFF00897B.toInt(), 0xFF283593.toInt(), android.graphics.Shader.TileMode.CLAMP)
        c.drawRoundRect(0f, 0f, 432f, 432f, 96f, 96f, p); p.shader = null
        p.color = -1; c.drawCircle(216f, 216f, 110f, p); p.color = 0xFF00897B.toInt(); c.drawCircle(216f, 216f, 60f, p)
    }
    private fun install(pkg: String, label: String) {
        val pm = shadowOf(ctx.packageManager)
        pm.installPackage(android.content.pm.PackageInfo().apply {
            packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg; name = label }
        })
        pm.setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, icon()))
        AppIconCache.invalidate(pkg)
    }

    @Test fun tileChoiceIsPure() {
        assertEquals(SmartTile.OWN, smartTileChoice(own = true, ownIsCover = false, cover = true, wide = true, app = false))   // real wide art
        assertEquals(SmartTile.OWN, smartTileChoice(own = true, ownIsCover = true, cover = true, wide = false, app = false))   // a poster slot keeps its cover
        assertEquals(SmartTile.COVER_PRESENTED, smartTileChoice(own = true, ownIsCover = true, cover = true, wide = true, app = false))
        assertEquals(SmartTile.COVER_PRESENTED, smartTileChoice(own = false, ownIsCover = false, cover = true, wide = true, app = false))
        assertEquals(SmartTile.APP, smartTileChoice(own = false, ownIsCover = false, cover = false, wide = true, app = true))
        assertEquals(SmartTile.PLATE, smartTileChoice(own = false, ownIsCover = false, cover = false, wide = true, app = false))
    }

    @Test fun realArtUntouchedArtlessImproved() {
        install("com.example.tide", "Tide Runner")
        // (the game with nothing first and focused - the layouts' focused panels then show the fallback)
        val artless = listOf(
            Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/2.sfc"),
            Game("Star Knight: The Lost Crown", "PS1", 1, SourceType.ROM, romPath = "/r/1.chd"),
            Game("Tide Runner", "Android", 1, SourceType.APP, packageName = "com.example.tide"),
            Game("Ember Tactics", "GBA", 1, SourceType.ROM, romPath = "/r/3.gba"))
        val artlessArt = mapOf(artless[1].stableKey to GameArt(gridUrl = file("cover", 600, 900, 0xFF0B2A5C.toInt(), 0xFF6A1B4D.toInt(), "STAR KNIGHT"), heroUrl = null))
        val full = listOf(
            Game("Crimson Drift", "PS2", 1, SourceType.ROM, romPath = "/r/4.iso"),
            Game("Glass Garden", "SNES", 1, SourceType.ROM, romPath = "/r/5.sfc"),
            Game("Iron Bloom", "GBA", 1, SourceType.ROM, romPath = "/r/6.gba"))
        val fullArt = full.mapIndexed { i, g ->
            g.stableKey to GameArt(gridUrl = file("c$i", 600, 900, 0xFF4E342E.toInt() + i * 0x1100, 0xFF1A237E.toInt(), g.name.uppercase()),
                wideGridUrl = file("w$i", 920, 430, 0xFF1B5E20.toInt() + i * 0x0011, 0xFF81C784.toInt(), g.name.uppercase()),
                heroUrl = file("h$i", 1280, 720, 0xFF37474F.toInt(), 0xFFFF7043.toInt() - i * 0x0100, g.name.uppercase()))
        }.toMap()
        var layout by mutableStateOf(HomeLayout.CINEMA)
        var lib by mutableIntStateOf(0)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                androidx.compose.runtime.key(layout, lib) {
                    val games = if (lib == 0) full else artless
                    val art = if (lib == 0) fullArt else artlessArt
                    StyleHome(layout, LauncherUiState(games = games, focusedIndex = 0, appearance = AppearanceSettings(homeLayout = layout, loopRow = false)),
                        art, emptyList(), StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {}),
                        modifier = Modifier.fillMaxSize())
                }
            }
        }
        fun diff(a: android.graphics.Bitmap, b: android.graphics.Bitmap): Int {
            var d = 0
            for (y in 0 until a.height step 3) for (x in 0 until a.width step 3) if (a.getPixel(x, y) != b.getPixel(x, y)) d++
            return d
        }
        val report = StringBuilder()
        val fails = ArrayList<String>()
        val layouts = listOf(HomeLayout.CINEMA, HomeLayout.ARCTIC, HomeLayout.MAGAZINE, HomeLayout.TWIN_SHOWCASE, HomeLayout.NIGHT, HomeLayout.TWIN_DESK)
        // (a first pass under both settings loads every picture into memory - the compared frames then differ only by the setting,
        // not by which picture had finished loading)
        for (l in layouts) for (li in 0..1) for (style in Features.MissingArt.values()) { Features.missingArt.value = style; layout = l; lib = li; settle(); settle(30) }
        for (l in layouts) for (li in 0..1) {
            val s = HashMap<String, android.graphics.Bitmap>()
            for (style in listOf(Features.MissingArt.AS_DESIGNED, Features.MissingArt.AUTOMATIC)) {
                Features.missingArt.value = style
                layout = l; lib = li; settle(); settle(20)
                val tag = if (style == Features.MissingArt.AS_DESIGNED) "before" else "after"
                s[tag] = stableShot().also { save(it, "${l.name.lowercase()}_${if (li == 0) "real_art" else "artless"}_$tag") }
            }
            val d = diff(s["before"]!!, s["after"]!!)
            report.append("$l ${if (li == 0) "real-art" else "artless"} diff=$d\n")
            if (li == 0 && d > 300) fails += "$l: real art changed under Automatic ($d px)"
            // (Night and Twin desk change their small row / list tiles; the others repaint whole tiles and grounds)
            if (li == 1 && d < (if (l == HomeLayout.NIGHT || l == HomeLayout.TWIN_DESK) 150 else 1500)) fails += "$l: Automatic left the artless library as it was ($d px)"
        }
        println("SMARTART811\n$report")
        assertTrue(fails.joinToString("\n") + "\n" + report, fails.isEmpty())
    }
}
