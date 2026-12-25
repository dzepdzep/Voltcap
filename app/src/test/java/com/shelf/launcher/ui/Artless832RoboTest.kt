package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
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
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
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

/** 832 (D595, found on the Flip 2): a game without a cover - its name is never written over a bright picture of the console. VOLTCAP_ART832=1: pictures in app/build/art832 (CLOUD RENDER). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class Artless832RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private var host: android.view.View? = null
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun settle() { repeat(12) { Thread.sleep(40); frames(5) } }
    private val games = listOf("Crazy Taxi" to "Dreamcast", "Donkey Konga" to "GameCube", "Daxter" to "PSP", "ActRaiser" to "SNES", "Crash Bandicoot" to "PS1", "Halo" to "Xbox", "Wii Sports" to "Wii")
        .mapIndexed { i, (n, p) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.bin") }
    private fun shot(n: String): android.graphics.Bitmap {
        val b = hardwareShot(host!!)
        if (System.getenv("VOLTCAP_ART832") != null) java.io.File("build/art832").apply { mkdirs() }.resolve("$n.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        return b
    }

    @Test fun theConsoleBehindTheNameIsFaint() {
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        var g by mutableStateOf(games[0])
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            Box(Modifier.fillMaxSize().background(Color.Black)) { ArtLibraryBackdrop(Modifier.fillMaxSize(), null, g) } }
        for (x in games) {
            g = x; settle()
            val b = shot("ground_${x.platform}").copy(android.graphics.Bitmap.Config.ARGB_8888, false)
            // The panel's place (right of the list, from a quarter down): white letters need 4.5 : 1, so a ground no brighter than 0.18.
            var bright = 0; var all = 0
            for (py in b.height / 5 until b.height step 3) for (px in b.width * 44 / 100 until b.width step 3) { all++; if (Color(b.getPixel(px, py)).let { 0.2126f * lin(it.red) + 0.7152f * lin(it.green) + 0.0722f * lin(it.blue) } > 0.18f) bright++ }
            assertTrue("${x.platform}: ${100f * bright / all} % of the name's place is too bright for white letters", bright * 1000 < all)
        }
    }
    private fun lin(c: Float) = if (c <= 0.04045f) c / 12.92f else Math.pow(((c + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()

    /** 832: Arctic's story reaches to 0.62 of the room beside the rail; the console starts after it, on 16:9 and on 4:3. */
    @Test fun arcticsConsoleStandsClearOfTheStory() {
        for (w in listOf(427f, 640f, 853f, 960f)) assertTrue("$w", (90f + (w - 90f) * 0.62f) <= w * (1f - 0.05f - 0.28f) + if (w < 600f) 24f else 4f)
        val src = listOf("src/main", "app/src/main").map { java.io.File("$it/java/com/shelf/launcher/ui/StyleArctic.kt") }.first { it.exists() }.readText()
        assertTrue("(w - contentStart) * 0.62f" in src && "artlessWidth = 0.28f" in src)
    }

    @Test fun pictures() {
        org.junit.Assume.assumeTrue(System.getenv("VOLTCAP_ART832") != null)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        val meta = games.associate { it.stableKey to GameMetadata(it.name, "A long account of what happens in this game, over and over, until it no longer fits. ".repeat(4), 1999, 90, 10, listOf("Racing"), "Placeholder Interactive", 5.0, 10.0, 20.0, publisher = "X") }
        var layout by mutableStateOf(HomeLayout.ARTLIB); var at by mutableStateOf(0)
        val actions = StyleActions(select = {}, open = {}, play = {}, category = {}, achievements = {}, needPhysical = {}, needMedia = {})
        compose.mainClock.autoAdvance = false
        compose.setContent { host = androidx.compose.ui.platform.LocalView.current.rootView
            val st = LauncherUiState(games = games, focusedIndex = at, metadata = meta, physicalMedia = games.associate { it.stableKey to emptyList() }, appearance = AppearanceSettings(homeLayout = layout),
                raProgress = games.associate { it.stableKey to com.shelf.launcher.data.RaGameProgress(40, 400, 10, 100) })
            val g = st.visibleGames[at]
            com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.runtime.key(layout) { Box(Modifier.fillMaxSize().background(Color(0xFF101014))) {
                StyleBackLayer(layout, g.stableKey, null, 34.dp, 0.dp, game = g)
                Box(Modifier.fillMaxSize().padding(top = if (layout == HomeLayout.ARCTIC) 0.dp else 34.dp)) { StyleHome(layout, st, emptyMap(), emptyList(), actions) }
            } } }
        }
        for (l in listOf(HomeLayout.ARTLIB, HomeLayout.ARCTIC, HomeLayout.CASEFLOW, HomeLayout.STACKS, HomeLayout.SHELF, HomeLayout.CINEMA)) { layout = l
            for (i in listOf(1, 3, 2)) { at = i; settle(); shot("${l}_$i") } }
    }
}
