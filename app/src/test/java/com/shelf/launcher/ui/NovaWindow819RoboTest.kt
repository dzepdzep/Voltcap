package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.SourceType
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** 819: Android apps with an icon of their own, installed in the test's package manager. */
internal object TestApps {
    class App(val name: String, val pkg: String, val color: Int) {
        val game = Game(name, "App", 1, SourceType.APP, packageName = pkg)
    }
    val all = listOf(
        App("DroidDeck", "com.test.droiddeck", 0xFF2F6BFF.toInt()), App("Remote Play Client", "com.test.remote", 0xFFFF6A3D.toInt()),
        App("Podcasts and Audiobooks", "com.test.pods", 0xFF23B26D.toInt()), App("Browser", "com.test.browser", 0xFFE0A21B.toInt())
    )
    fun install(a: App) {
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        // (a round-cornered tile with a white ring: a shape no plate of Voltcap's draws)
        val bmp = android.graphics.Bitmap.createBitmap(192, 192, android.graphics.Bitmap.Config.ARGB_8888)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        android.graphics.Canvas(bmp).apply {
            p.color = a.color; drawRoundRect(0f, 0f, 192f, 192f, 44f, 44f, p)
            p.color = android.graphics.Color.WHITE; p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = 20f; drawCircle(96f, 96f, 48f, p)
        }
        val pm = shadowOf(ctx.packageManager)
        pm.installPackage(android.content.pm.PackageInfo().apply {
            packageName = a.pkg; applicationInfo = android.content.pm.ApplicationInfo().apply { packageName = a.pkg; name = a.name }
        })
        pm.setApplicationIcon(a.pkg, android.graphics.drawable.BitmapDrawable(ctx.resources, bmp))
        AppIconCache.invalidate(a.pkg)
    }
}

/**
 * 819: a review sheet, not a check - every layout's game window at the Retroid Pocket Nova's 640 x 480 dp for an app without art and for a
 * game without a cover. VOLTCAP_NOVAWIN=ALL (or layouts, comma separated). PNGs in app/build/novawin/. CLOUD RENDER - never hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-mdpi")
internal class NovaWindow819RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }

    private fun picture(): android.graphics.Bitmap {
        val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
        return android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888).also { v.draw(android.graphics.Canvas(it)) }
    }

    /** An app's window shows the app's icon (its blue) and never the console plate's lone "A" - in every window with a picture room. */
    @Test fun appsShowTheirOwnIcon() {
        val app = TestApps.all[0]; TestApps.install(app)
        val before = com.shelf.launcher.data.Features.winScenes.state.value
        com.shelf.launcher.data.Features.winScenes.state.value = true
        val shown = androidx.compose.runtime.mutableStateOf<HomeLayout?>(null)
        val bad = mutableListOf<String>()
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent {
                shown.value?.let { l -> androidx.compose.runtime.key(l) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    GameWindow(l, app.game, LauncherUiState(), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } } }
            }
            for (l in ICON_WINDOWS) {
                shown.value = l
                frames(30); repeat(6) { Thread.sleep(25); frames(4) }; frames(20)
                val bmp = picture(); var blue = 0
                for (y in 0 until bmp.height step 2) for (x in 0 until bmp.width step 2) {
                    val p = bmp.getPixel(x, y); val r = p shr 16 and 255; val g = p shr 8 and 255; val b = p and 255
                    if (b > 110 && b > g * 2.2f && r < g * 0.62f) blue++ // (its blue, also under a window's shade)
                }
                if (blue < 60) bad += "$l: icon not drawn ($blue)"
                val lone = androidx.compose.ui.test.SemanticsMatcher("A") { n -> n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.any { it.text == "A" } }
                if (compose.onAllNodes(lone).fetchSemanticsNodes().isNotEmpty()) bad += "$l: the console plate's 'A'"
                shown.value = null; frames(20)
            }
        } finally { com.shelf.launcher.data.Features.winScenes.state.value = before }
        org.junit.Assert.assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** Owner, 23 Dec: Achievements in view beside Play and Details, Inspect behind More; a plain app has neither in view. */
    @Test fun achievementsInViewInspectBehindMore() {
        val before = com.shelf.launcher.data.Features.winScenes.state.value
        com.shelf.launcher.data.Features.winScenes.state.value = true
        val rom = Game("Castlevania: Symphony of the Night", "PS1", 1, SourceType.ROM, romPath = "/r/c.bin")
        val app = TestApps.all[0].also { TestApps.install(it) }.game
        val shown = androidx.compose.runtime.mutableStateOf<Pair<HomeLayout, com.shelf.launcher.data.Game>?>(null)
        // On screen: a key slid out of its row has no visible bounds.
        fun has(word: String) = listOf(androidx.compose.ui.test.hasText(word, ignoreCase = true), androidx.compose.ui.test.hasContentDescription(word, ignoreCase = true))
            .any { m -> compose.onAllNodes(m, useUnmergedTree = true).fetchSemanticsNodes().any { it.boundsInRoot.width > 1f && it.boundsInRoot.height > 1f } }
        val bad = mutableListOf<String>()
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent {
                shown.value?.let { (l, g) -> androidx.compose.runtime.key(l, g.stableKey) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    GameWindow(l, g, LauncherUiState(), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } } }
            }
            for (l in listOf(HomeLayout.GRID, HomeLayout.CLASSIC, HomeLayout.HUB, HomeLayout.AIRY, HomeLayout.FILESELECT, HomeLayout.CUBE, HomeLayout.TILES, HomeLayout.SHELF, HomeLayout.CASEFLOW)) {
                shown.value = l to rom; frames(50)
                if (!has("Achievements") && !has("Trophies")) bad += "$l: Achievements not in view"
                if (has("Inspect")) bad += "$l: Inspect still in view"
                shown.value = null; frames(20)
            }
            shown.value = HomeLayout.GRID to app; frames(50)
            if (has("Achievements")) bad += "a plain app shows Achievements"
        } finally { com.shelf.launcher.data.Features.winScenes.state.value = before }
        org.junit.Assert.assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** 838 (D697): at the Flip 2's size the row slid More away beside the long word; "Trophies" lets every key stand. */
    @Test @org.robolectric.annotation.Config(qualifiers = "w853dp-h480dp-land-hdpi") fun everyKeyStandsOnTheFlip2() {
        val before = com.shelf.launcher.data.Features.winScenes.state.value
        com.shelf.launcher.data.Features.winScenes.state.value = true
        val rom = Game("Castlevania: Symphony of the Night", "PS1", 1, SourceType.ROM, romPath = "/r/c.bin")
        val shown = androidx.compose.runtime.mutableStateOf<HomeLayout?>(null)
        fun has(word: String) = listOf(androidx.compose.ui.test.hasText(word, ignoreCase = true), androidx.compose.ui.test.hasContentDescription(word, ignoreCase = true))
            .any { m -> compose.onAllNodes(m, useUnmergedTree = true).fetchSemanticsNodes().any { it.boundsInRoot.width > 1f && it.boundsInRoot.height > 1f } }
        val bad = mutableListOf<String>()
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent {
                shown.value?.let { l -> androidx.compose.runtime.key(l) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    GameWindow(l, rom, LauncherUiState(), emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {}) } } }
            }
            for (l in listOf(HomeLayout.GRID, HomeLayout.TILES, HomeLayout.HERO)) {
                shown.value = l; frames(60)
                for (w in listOf("Details", "Trophies", "More")) if (!has(w)) bad += "$l: $w not in view"
                shown.value = null; frames(20)
            }
        } finally { com.shelf.launcher.data.Features.winScenes.state.value = before }
        org.junit.Assert.assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** A plain two-line note's lines stand together, a big title's apart (the base style's fixed 24 sp line did neither). */
    @Test fun plainTextLinesFollowTheirSize() {
        val h = IntArray(4)
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme { androidx.compose.foundation.layout.Column {
            listOf("one" to 11, "one\ntwo" to 11, "one" to 30, "one\ntwo" to 30).forEachIndexed { i, (t, s) ->
                androidx.compose.material3.Text(t, fontSize = androidx.compose.ui.unit.TextUnit(s.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp), onTextLayout = { h[i] = it.size.height }) }
        } } }
        compose.waitForIdle()
        val small = (h[1] - h[0]) / 11f; val big = (h[3] - h[2]) / 30f
        org.junit.Assert.assertEquals("small: ${h.toList()}", com.shelf.launcher.ui.theme.BODY_LINE, small, 0.15f)
        org.junit.Assert.assertEquals("big: ${h.toList()}", com.shelf.launcher.ui.theme.BODY_LINE, big, 0.15f)
    }

    private companion object {
        val ICON_WINDOWS = listOf(HomeLayout.GRID, HomeLayout.TILES, HomeLayout.AIRY, HomeLayout.ARCTIC, HomeLayout.ARTLIB, HomeLayout.BAR, HomeLayout.BLADES,
            HomeLayout.CARDS, HomeLayout.CHAN, HomeLayout.CLASSIC, HomeLayout.CRATE, HomeLayout.CUBE, HomeLayout.CUSTOM, HomeLayout.DASH, HomeLayout.FILESELECT,
            HomeLayout.HERO, HomeLayout.LIBRARY, HomeLayout.LIVE, HomeLayout.MAGAZINE, HomeLayout.PANELS, HomeLayout.POCKET, HomeLayout.RESUME, HomeLayout.SPOT,
            HomeLayout.TIMELINE, HomeLayout.TV, HomeLayout.TWIN_DESK, HomeLayout.SHELF, HomeLayout.STACKS, HomeLayout.HUB, HomeLayout.CONSOLES)
        // (Cover details and Disc station: the window lies beside the home's own case / disc - no picture of its own)
    }

    @Test fun windows() {
        val want = System.getenv("VOLTCAP_NOVAWIN")
        assumeTrue("review sheet: only when VOLTCAP_NOVAWIN is set", want != null)
        System.getenv("VOLTCAP_NOVAWIN_AT")?.let { org.robolectric.RuntimeEnvironment.setQualifiers(it) } // (another handheld's screen)
        val layouts = HomeLayout.values().filter { want == "ALL" || it.name in want!!.split(',') }
        TestApps.all.forEach(TestApps::install)
        val app = TestApps.all[0].game
        val rom = Game("Castlevania: Symphony of the Night", "PS1", 1, SourceType.ROM, romPath = "/r/c.bin")
        val long = Game("Pokemon Mystery Dungeon: Explorers of Sky", "Super Nintendo", 1, SourceType.ROM, romPath = "/r/p.nds")
        val now = System.currentTimeMillis()
        val state = LauncherUiState().copy(physicalMedia = mapOf(app.stableKey to emptyList(), rom.stableKey to emptyList(), long.stableKey to emptyList()), playtime = mapOf(app.stableKey to 32_700_000L, rom.stableKey to 32_700_000L),
            lastPlayedAt = mapOf(app.stableKey to now, rom.stableKey to now))
        val before = com.shelf.launcher.data.Features.winScenes.state.value
        com.shelf.launcher.data.Features.winScenes.state.value = true
        val dir = java.io.File("build/novawin").apply { mkdirs() }
        val now3 = androidx.compose.runtime.mutableStateOf<Triple<HomeLayout, Game, Int>?>(null)
        try {
            compose.mainClock.autoAdvance = false
            compose.setContent {
                val t = now3.value
                if (t != null) androidx.compose.runtime.key(t) { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                    GameWindow(t.first, t.second, state, emptyMap(), onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {},
                        options = listOf(WinOption("Add to favorites") {}, WinOption("Game settings") {})) } }
            }
            for (l in layouts) for ((tag, g, big) in listOf(Triple("app10", app, false), Triple("app13", app, true), Triple("rom10", rom, false), Triple("long13", long, true))) {
                TestHooks.scale.value = if (big) 1.3f to 1.15f else null
                now3.value = Triple(l, g, if (big) 1 else 0)
                // (icons load off the main thread: a little real time, as a handheld would)
                frames(30); repeat(6) { Thread.sleep(25); frames(4) }; frames(20)
                runCatching {
                    val bmp = picture()
                    java.io.FileOutputStream(java.io.File(dir, "${l}_$tag.png")).use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                }.onFailure { println("NOVAWIN $l $tag failed: $it") }
                now3.value = null; frames(20)
            }
        } finally {
            TestHooks.scale.value = null; com.shelf.launcher.data.Features.winScenes.state.value = before
        }
    }
}
