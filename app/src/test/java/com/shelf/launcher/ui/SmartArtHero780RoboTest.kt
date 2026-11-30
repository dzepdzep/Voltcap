package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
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
 * 780 (owner after 779: Smart Artwork "other important wide-art slots"): the hero carousel's full-screen backdrop for a game with
 * no hero and no cover. As designed: unchanged (the plain ground - pixel-identical to before). Automatic: an app's icon colour
 * field, a console game's console plate. VOLTCAP_SHEET780=1 writes app/build/sheet780/hero_*.png (CLOUD RENDER).
 */
@RunWith(org.robolectric.RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h400dp-land-mdpi")
class SmartArtHero780RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.Before fun warm() { Features.warmUiStores() }
    @org.junit.After fun reset() { Features.missingArt.value = Features.MissingArt.AS_DESIGNED }
    private var host: android.view.View? = null
    private val ctx get() = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    private fun settle(n: Int = 30) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun shot(): android.graphics.Bitmap = host!!.let { v ->
        android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) } }
    private fun save(b: android.graphics.Bitmap, name: String) {
        if (System.getenv("VOLTCAP_SHEET780") == null) return
        val dir = java.io.File("build/sheet780").apply { mkdirs() }
        java.io.FileOutputStream(java.io.File(dir, "$name.png")).use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun same(a: android.graphics.Bitmap, b: android.graphics.Bitmap): Boolean {
        val pa = IntArray(a.width * a.height); a.getPixels(pa, 0, a.width, 0, 0, a.width, a.height)
        val pb = IntArray(b.width * b.height); b.getPixels(pb, 0, b.width, 0, 0, b.width, b.height)
        return pa.contentEquals(pb)
    }
    private fun colours(b: android.graphics.Bitmap): Int {
        val s = HashSet<Int>(); for (y in 0 until b.height step 9) for (x in 0 until b.width step 9) s += b.getPixel(x, y) and 0xF0F0F0
        return s.size
    }

    @Test fun artlessGamesGetABackdropOnlyWithAutomatic() {
        val pkg = "com.example.heroapp"
        val icon = android.graphics.Bitmap.createBitmap(192, 192, android.graphics.Bitmap.Config.ARGB_8888).also { b ->
            val c = android.graphics.Canvas(b); val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
            p.shader = android.graphics.LinearGradient(0f, 0f, 192f, 192f, 0xFFF4511E.toInt(), 0xFF6A1B9A.toInt(), android.graphics.Shader.TileMode.CLAMP)
            c.drawRoundRect(0f, 0f, 192f, 192f, 40f, 40f, p)
        }
        shadowOf(ctx.packageManager).installPackage(android.content.pm.PackageInfo().apply { packageName = pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = pkg } })
        shadowOf(ctx.packageManager).setApplicationIcon(pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, icon))
        AppIconCache.invalidate(pkg)
        val cases = listOf(
            "app" to Game("Hero App", "Android", 1, SourceType.APP, packageName = pkg),
            "snes" to Game("Moonlit Caravan", "SNES", 1, SourceType.ROM, romPath = "/r/m.sfc"),
            "gba" to Game("Gold Rush", "GBA", 1, SourceType.ROM, romPath = "/r/g.gba"))
        var game by mutableStateOf(cases[0].second)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.size(640.dp, 400.dp).background(Color(0xFF101114))) {
                androidx.compose.runtime.key(game) { HeroCarouselBackdrop(heroUrl = null, fallbackUrl = null, gameKey = game.stableKey, game = game) }
            }
        }
        for ((name, g) in cases) {
            game = g
            Features.missingArt.value = Features.MissingArt.AS_DESIGNED; settle(); repeat(6) { Thread.sleep(40); settle(4) }
            val before = shot(); save(before, "hero_${name}_as_designed")
            Features.missingArt.value = Features.MissingArt.AUTOMATIC; settle(); repeat(6) { Thread.sleep(40); settle(4) }
            val after = shot(); save(after, "hero_${name}_automatic")
            Features.missingArt.value = Features.MissingArt.AS_DESIGNED; settle()
            val again = shot()
            assertTrue("$name: As designed changed", same(before, again))
            assertTrue("$name: Automatic drew nothing new (${colours(before)} vs ${colours(after)} colours)", colours(after) > colours(before) + 3)
        }
    }
}
