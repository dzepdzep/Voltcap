package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.LibraryAppsSettings
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 850 (owner, 27 Dec): a game window's Details key is as bright as the keys beside it; plain apps stay out of the screensaver. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-mdpi")
internal class Owner850RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    @Test fun detailsIsFilledLikeTheKeysBesideIt() {
        var host: android.view.View? = null
        val keys = listOf(WinAction("Details", Icons.Filled.Info, {}), WinAction("Trophies", Icons.Filled.EmojiEvents, {}), WinAction("More", Icons.Filled.Layers, {}))
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            Column(Modifier.fillMaxSize().background(Color(0xFF14161A))) {
                keys.forEach { SceneKey(it, Color(0xFF3A3F48), Color.Yellow, Color.White, Color.Black, Color.Gray, Color.White, RoundedCornerShape(4.dp)) }
            }
        }
        compose.waitForIdle(); shadowOf(Looper.getMainLooper()).idle()
        val v = host!!
        val bmp = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
        val fills = keys.map { k ->
            val b = compose.onNodeWithText(k.label).fetchSemanticsNode().boundsInRoot
            bmp.getPixel(b.center.x.toInt(), (b.top - 2f).toInt().coerceAtLeast(3)) to k.label
        }
        assertEquals("every key but Play has the same fill: $fills", 1, fills.map { it.first }.toSet().size)
        assertEquals(0xFF3A3F48.toInt(), fills[0].first)
    }

    private fun app(name: String) = Game(name, "App", 1, SourceType.APP, packageName = "com.example." + name.lowercase())

    @Test fun plainAppsStayOutOfTheScreensaver() {
        val rom = Game("Quest", "PS2", 1, SourceType.ROM, romPath = "/r/q.iso")
        val steam = Game("Portal", "Steam", 1, SourceType.APP, packageName = "steam.portal")
        val gallery = app("Gallery"); val player = app("Player"); val runner = app("Runner"); val port = app("Port"); val stranger = app("Stranger")
        val games = listOf(rom, steam, gallery, player, runner, port, stranger)
        // (Gallery was put in the library by hand and even has a wide picture; Stranger is only installed)
        val st = LauncherUiState(games = games, gameAppPackages = setOf(runner.packageName!!),
            libraryApps = LibraryAppsSettings(added = setOf(gallery.packageName!!, player.packageName!!), recomps = setOf(port.packageName!!)),
            art = games.associate { it.stableKey to GameArt(gridUrl = "c", heroUrl = "h_" + it.name) } - player.stableKey)
        val pool = saverPool(st).map { it.name }
        listOf("Gallery", "Player", "Stranger").forEach { assertEquals("$it in the pool $pool", false, it in pool) }
        assertEquals(true, pool.containsAll(listOf("Quest", "Runner")))
        for (automatic in listOf(false, true))
            assertEquals(setOf("Quest", "Portal", "Runner", "Port"), saverSlides(st, games, automatic).map { it.title }.toSet())
        // only apps: no slide at all, the clock alone
        assertEquals(emptyList<Any>(), saverSlides(st, listOf(gallery, player), automatic = true))
    }
}
