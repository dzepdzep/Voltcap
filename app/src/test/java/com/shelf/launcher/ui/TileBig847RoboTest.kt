package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.CardSize
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.ShelfCollection
import com.shelf.launcher.data.SourceType
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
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

/** Update 847 (the owner's picture): Tile home › Big cover - the folders' places, the D-pad's way over them, the row's geometry, and pictures (VOLTCAP_BIG=1 -> app/build/big847). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h600dp-land-xhdpi")
class TileBig847RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    @org.junit.After fun reset() { com.shelf.launcher.data.Features.tileBig.value = false; TileBig.folder = null; TileBig.shown = emptyList(); TileBig.games = 0 }

    @Test fun foldersStandBetweenTheGames() {
        assertArrayEquals(intArrayOf(0, 1, -1, 2, 3, -2, 4, 5, 6), TileBig.places(7, 2))
        assertArrayEquals(intArrayOf(0, -1, -2), TileBig.places(1, 2))
        assertArrayEquals(intArrayOf(0, 1, 2), TileBig.places(3, 0))
        for (g in 1..12) for (f in 0..6) { val p = TileBig.places(g, f); assertEquals((0 until g).toList(), p.filter { it >= 0 }); assertEquals((0 until f).toList(), p.filter { it < 0 }.map { -1 - it }) }
    }

    /** Every place is reached with single presses, both ways, round the ends with Endless on. */
    @Test fun oneStepPerPress() {
        com.shelf.launcher.data.Features.tileBig.value = true
        TileBig.shown = List(2) { TileFolder("col:$it", "F$it", 3, emptyList()) }; TileBig.games = 5
        for (right in listOf(true, false)) for (loop in listOf(true, false)) {
            var g = if (right) 0 else 4; TileBig.folder = null
            val seen = ArrayList<Int>()
            repeat(7) {
                seen += TileBig.folder?.let { -1 - it } ?: g
                if (!TileBig.step(right, g, loop) { g = it }) g = (g + if (right) 1 else -1).let { if (loop) it.mod(5) else it.coerceIn(0, 4) }
            }
            val p = TileBig.places(5, 2).toList()
            assertEquals("right=$right loop=$loop", if (right) p else p.reversed(), seen)
            if (loop) assertEquals(if (right) 0 else 4, g)
        }
    }

    @Test fun theRowHoldsTogether() {
        for ((w, h) in listOf(698f to 393f, 640f to 480f, 960f to 540f, 393f to 698f, 553f to 482f)) for (size in CardSize.entries) for (n in listOf(1, 3, 7, 40)) for (loop in listOf(false, true)) {
            val bh = tileBigHeight(size, 1f, w, h, 0, 1f)
            val probe = TileBigGeo(bh, 8f, 22f, w, n, false)
            if (loop && !TileBigGeo.canLoop(n, w, probe.stride)) continue
            val geo = TileBigGeo(bh, 8f, 22f, w, n, loop)
            var p = 0f
            while (p <= n - 1) {
                for (i in geo.visible(p)) {
                    if (i + 1 in geo.visible(p)) assertEquals("no overlap, even gaps", geo.left(i, p) + geo.width(i, p) + 8f + TileBigGeo.AIR * (geo.grow(i, p) + geo.grow(i + 1, p)), geo.left(i + 1, p), 0.05f)
                }
                assertEquals(geo.bigLeft(p), if (p == p.toInt().toFloat()) geo.left(p.toInt(), p) else geo.bigLeft(p), 0.05f)
                p += 0.25f
            }
            for (i in 0 until n) {
                assertTrue("$w x $h $size n=$n i=$i whole", geo.bigLeft(i.toFloat()) >= 0f && geo.bigLeft(i.toFloat()) + geo.bigW <= w + 0.1f)
                assertTrue("room for the name", geo.nameWidth(i) >= 80f)
            }
        }
    }

    @Test fun onlyYourOwnCollectionsBecomeFolders() {
        val c = listOf(ShelfCollection("col:RPGs", "RPGs", ShelfCollection.Kind.USER, setOf(games[0].stableKey, games[1].stableKey)),
            ShelfCollection("col:Empty", "Empty", ShelfCollection.Kind.USER, setOf("gone")), ShelfCollection("fr:Mario", "Mario", ShelfCollection.Kind.FRANCHISE, setOf(games[2].stableKey)))
        assertEquals(listOf("RPGs"), tileFolders(c, games, true) { null }.map { it.name })
        assertEquals(2, tileFolders(c, games, true) { null }[0].count)
        assertTrue(tileFolders(c, games, false) { null }.isEmpty())
    }

    // ---- drawn ----
    private val lib = listOf("Chrono Trigger" to "SNES", "Super Metroid" to "SNES", "Golden Sun" to "GBA", "Metroid Fusion" to "GBA", "Final Fantasy VII" to "PS1", "Metal Gear Solid" to "PS1",
        "Super Mario World" to "SNES", "Advance Wars" to "GBA", "Super Mario 64" to "N64", "Castlevania: Symphony of the Night" to "PS1", "Sonic The Hedgehog 2" to "Genesis", "The Legend of Zelda: The Minish Cap" to "GBA")
    private val games = List(24) { i -> val (n, p) = lib[i % 12]; Game(if (i < 12) n else "$n 2", p, 1, SourceType.ROM, romPath = "/r/$i.rom") }
    private fun file(kind: String, n: String): String? {
        val stem = (if (n.startsWith("The Legend")) "Legend of Zelda, The - The Minish Cap" else n).removeSuffix(" 2").let { if (it == "Sonic The Hedgehog") "Sonic The Hedgehog 2" else it }.replace(":", " -").replace(",", "").replace(' ', '_')
        return File("build/realart", "${kind}_$stem.png").takeIf { it.exists() }?.absolutePath ?: madeArt(kind)
    }
    /** Where the real covers aren't there (GitHub): a drawn one, so every game still has a cover (without one its card names it too). */
    private fun madeArt(kind: String): String = File("build/tmp/big847_$kind.png").apply {
        if (!exists()) {
            parentFile?.mkdirs()
            val b = android.graphics.Bitmap.createBitmap(600, if (kind == "box") 840 else 400, android.graphics.Bitmap.Config.ARGB_8888)
            for (y in 0 until b.height) for (x in 0 until b.width) b.setPixel(x, y, android.graphics.Color.rgb(x * 255 / b.width, y * 255 / b.height, (x xor y) and 255))
            outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }.absolutePath
    private var focus by mutableIntStateOf(0)
    private var bare by mutableStateOf(false)
    private var folders by mutableStateOf<List<TileFolder>>(emptyList())
    private var host: android.view.View? = null
    private var list by mutableStateOf(games)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private val shape = mutableStateOf(Triple(698, 393, 1f))
    private fun show(loop: Boolean = false) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            host = androidx.compose.ui.platform.LocalView.current.rootView
            val (w, h, font) = shape.value
            val d = androidx.compose.ui.platform.LocalDensity.current
            val win0 = androidx.compose.ui.platform.LocalWindowInfo.current
            val win = object : androidx.compose.ui.platform.WindowInfo by win0 { override val containerSize = androidx.compose.ui.unit.IntSize((w * d.density).toInt(), (h * d.density).toInt()) }
            val cfg = android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current).apply { screenWidthDp = w; screenHeightDp = h }
            CompositionLocalProvider(androidx.compose.ui.platform.LocalDensity provides Density(d.density, font), androidx.compose.ui.platform.LocalWindowInfo provides win,
                androidx.compose.ui.platform.LocalConfiguration provides cfg) {
                com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) {
                    Box(Modifier.size(w.dp, h.dp).background(Color(0xFF2D2F33))) {
                        val g = list[focus.coerceIn(list.indices)]
                        if (!bare) file("sna", g.name)?.let { coil.compose.AsyncImage(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop); Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f))) }
                        Box(Modifier.align(Alignment.Center).fillMaxWidth()) {
                            TileBigRow(games = list, folders = folders, art = if (bare) emptyMap() else list.associate { it.stableKey to GameArt(gridUrl = file("box", it.name), heroUrl = file("sna", it.name)) },
                                artOverrides = emptyMap(), focusedIndex = focus, raProgress = mapOf(list[0].stableKey to RaGameProgress(NumPossibleAchievements = 45, NumAchieved = 12)),
                                favorites = emptySet(), cardArtType = CardArtType.COVER, cardSize = CardSize.MEDIUM, dimmed = false, onFocus = { focus = it }, onOpen = {}, onOpenFolder = {},
                                facts = { tileBigFacts(it, 95_400_000L, 1L, RaGameProgress(NumPossibleAchievements = 45, NumAchieved = 12)) }, loop = loop)
                        }
                        TileBigPill(true, 70f, w * d.density - 200f, 70f) {
                            CompositionLocalProvider(LocalTileScale provides 0.85f) {
                                HomeShortcutBar(listOf(Icons.Filled.GridView, Icons.Filled.Apps, Icons.Filled.Search, Icons.Filled.MusicNote, Icons.Filled.Settings).mapIndexed { i, ic ->
                                    HomeShortcut("Button $i", ic, listOf(Color(0xFFFF9F43), Color(0xFF4CD964), Color(0xFF36C5F0), Color(0xFFB57BFF), Color(0xFFC7CDD6))[i]) {} }, null, fillWidth = false)
                            }
                        }
                    }
                }
            }
        }
        frames(20)
    }
    private fun collections() = listOf(TileFolder("col:RPGs", "RPGs", 5, listOf("Chrono Trigger", "Golden Sun", "Final Fantasy VII").mapNotNull { file("box", it) }), TileFolder("col:Couch co-op", "Couch co-op", 1, listOfNotNull(file("box", "Super Mario World"))))

    @Test fun theNameFollows() {
        show(); compose.onNodeWithText("Chrono Trigger").assertExists()
        focus = 9; frames(60); compose.onNodeWithText("Castlevania: Symphony of the Night").assertExists()
        folders = collections(); TileBig.folder = 1; frames(60); assertEquals("on the folder and beside it", 2, compose.onAllNodes(androidx.compose.ui.test.hasText("1 game"), useUnmergedTree = true).fetchSemanticsNodes().size)
        TileBig.folder = null; focus = 23; frames(60); compose.onNodeWithText("The Legend of Zelda: The Minish Cap 2").assertExists()
    }

    @Test fun pictures() {
        assumeTrue(System.getenv("VOLTCAP_BIG") != null)
        val dir = File("build/big847").apply { mkdirs() }
        folders = collections(); show()
        fun save(n: String) {
            frames(20); repeat(14) { Thread.sleep(40); frames(3) }; frames(40)
            val (w, h, _) = shape.value; val d = host!!.resources.displayMetrics.density
            val full = hardwareShot(host!!)
            val b = android.graphics.Bitmap.createBitmap(full, 0, 0, (w * d).toInt().coerceAtMost(full.width), (h * d).toInt().coerceAtMost(full.height))
            File(dir, "$n.png").outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        save("warm"); save("flip2_first"); focus = 4; save("flip2_mid"); TileBig.folder = 0; save("flip2_folder"); TileBig.folder = null; focus = 23; save("flip2_last")
        shape.value = Triple(640, 480, 1f); focus = 0; save("nova_first"); shape.value = Triple(640, 480, 1.3f); focus = 11; save("nova_13")
        shape.value = Triple(698, 393, 1f); bare = true; focus = 4; save("flip2_nocovers"); bare = false; list = games.take(3); folders = emptyList(); focus = 1; save("flip2_few")
    }
}
