package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performSemanticsAction
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.HomeLayout
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 831 (owner: "check the r1 tiles"): the real R1 panel on every home layout. Every tile that changes the home changes something when
 * it is pressed (or says why not), and the tiles stand in one even grid, whole, at x1.0 and x1.3. VOLTCAP_R1831=1 writes pictures to
 * app/build/r1831 (CLOUD RENDER).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h480dp-land-xhdpi")
class R1Panel831RoboTest(private val size: String, private val scale: Float) {
    companion object {
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} x{1}")
        fun cases(): List<Array<Any>> = listOf("w640dp-h480dp-land-xhdpi", "w960dp-h540dp-land-xhdpi").flatMap { s -> listOf(arrayOf<Any>(s, 1f), arrayOf<Any>(s, 1.3f)) }
        /** Tiles that open something, or belong to the device: not a change of the home. */
        val OPENS = listOf("Wi-Fi", "Bluetooth", "Do not disturb", "Play Spotify", "Pause music", com.shelf.launcher.data.SAVES_NAME, "Edit home", "Home parts", "Who's playing", "Layout options",
            "Rescan", "Missing art", "RomM", "Sort", "Theme", "Layout", "Look", "One screen", "Dual screen", "Art position", "Battery", "Volume", "Settings", "Android", "Edit", "Android settings")
        val shotLayouts = setOf(HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.SPOT, HomeLayout.SHOP, HomeLayout.TERMINAL, HomeLayout.BUBBLES, HomeLayout.BOX, HomeLayout.CAMERA, HomeLayout.CHAN, HomeLayout.SHELF, HomeLayout.STORAGE, HomeLayout.LIVE, HomeLayout.CINEMA)
    }
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val app get() = RuntimeEnvironment.getApplication()

    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    private fun desc(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()
    private val tile = SemanticsMatcher("tile") { n -> n.config.contains(SemanticsActions.OnClick) && desc(n).isNotEmpty() }
    private var look by mutableStateOf(AppearanceSettings())
    private var page by mutableStateOf(0)

    private fun home() = R1Home(appearance = look, setAppearance = { look = it }, themeName = "Voltcap", themeAction = null, themeKey = com.shelf.launcher.ui.theme.AppTheme.values().first().name,
        scanning = false, onRescan = {}, scrapeDone = 0, scrapeTotal = 0, onScrapeMissing = {}, gameKey = "/r/a.sfc", gameName = "Sample", gamePlatform = "SNES", gameConsole = "Super Nintendo",
        consoleSiblings = { emptyList() }, openSettingsAt = { _, _ -> })

    private fun show(settle: Int = 40, page: Int = 0) {
        RuntimeEnvironment.setQualifiers(size); RuntimeEnvironment.setFontScale(scale)
        app.getSharedPreferences("r1_tiles", 0).edit().putBoolean("more_open", true).commit()
        R1Pages.page = page
        compose.mainClock.autoAdvance = false
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme {
            androidx.compose.runtime.key(look.homeLayout) {
                NotificationsPanel(hasAccess = true, errorMessage = null, notifications = emptyList(), nowPlaying = null, onPlayPause = {}, onNext = {}, onPrevious = {}, onSeek = {},
                    onDismissNotification = {}, onOpenNotificationApp = {}, onDismiss = {}, sortLabel = "Sort\nA–Z", onSort = {}, gameLook = "Covers", onCycleGameLook = {}, home = home())
            }
        } }
        frames(settle)
    }
    private fun shot(name: String) {
        if (System.getenv("VOLTCAP_R1831") == null) return
        val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
        val f = java.io.File("build/r1831").apply { mkdirs() }.resolve("${name}_${size.substringBefore('-')}_x$scale.png")
        java.io.FileOutputStream(f).use { hardwareShot(v).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }
    // (The stores are shared by the whole test run: what the presses change is put back.)
    private val before = com.shelf.launcher.data.Features.snapshot()
    @org.junit.After fun putBack() { com.shelf.launcher.data.Features.restore(before); R1Undo.clear(); MotionPrefs.layout = HomeLayout.CLASSIC }
    private fun state(): String = look.toString() + "|" + com.shelf.launcher.data.Features.snapshot() + "|" + compose.onAllNodes(tile).fetchSemanticsNodes().map { desc(it) } + "|" + java.io.File(app.applicationInfo.dataDir, "shared_prefs").list().orEmpty().map { it.removeSuffix(".xml") }.plus("voltcap_features")
        .distinct().filter { it != "r1_tiles" }.sorted().joinToString { it + app.getSharedPreferences(it, 0).all.toSortedMap() }

    /**
     * 848 (D514): the handheld's own tiles stand there from the panel's first frame, as last read. They came in later and pushed the tiles
     * after them into other rows, under a finger that was already down.
     */
    @Test fun theHandheldsTilesAreThereFromTheFirstFrame() {
        val was = r1DeviceCache
        try {
            r1DeviceCache = listOf(com.shelf.launcher.device.DeviceControl.AIRPLANE to com.shelf.launcher.device.ControlState(on = false))
            show(settle = 1, page = 1)
            org.junit.Assert.assertTrue("no Airplane tile on the first frame", compose.onAllNodes(tile).fetchSemanticsNodes().any { desc(it).startsWith("Airplane") })
        } finally { r1DeviceCache = was; R1Pages.page = 0 }
    }

    @Test fun everyTileDoesSomethingAndStandsInTheGrid() {
        show()
        val bad = mutableListOf<String>()
        for (l in HomeLayout.values()) {
            if (l !in HomeLayout.pickable) continue
            compose.runOnUiThread { MotionPrefs.layout = l; look = AppearanceSettings().copy(homeLayout = l) } // (845: in the layout's own window)
            frames(20)
            val nodes = compose.onAllNodes(tile).fetchSemanticsNodes().filter { n -> n.size.width == n.size.height && n.size.width >= 60 }
            if (nodes.size < 8) bad += "$l: only ${nodes.size} tiles: ${nodes.map { desc(it) }}"
            // One grid: at most five columns, the same left edges in every row.
            val cols = nodes.map { it.positionInRoot.x.toInt() }.toSortedSet().fold(mutableListOf<Int>()) { a, x -> if (a.isEmpty() || x - a.last() > 3) a += x; a }
            if (cols.size > 5) bad += "$l: ${cols.size} columns $cols"
            val gaps = cols.zipWithNext { a, b -> b - a }
            if (gaps.isNotEmpty() && gaps.max() - gaps.min() > 4) bad += "$l: uneven columns $gaps"
            // Tiles don't touch, and every tile's name is whole (nothing slides under a tile).
            for (r in nodes.groupBy { it.positionInRoot.y.toInt() }.values) r.sortedBy { it.positionInRoot.x }.zipWithNext { a, b ->
                if (b.positionInRoot.x - (a.positionInRoot.x + a.size.width) < 4) bad += "$l: \"${desc(a)}\" touches \"${desc(b)}\"" }
            compose.onAllNodes(SemanticsMatcher("slides") { n -> n.config.getOrNull(QaClip.Slides) == true }, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
                .map { n -> n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty() }.distinct().forEach { bad += "$l: \"$it\" doesn't fit" }
            if (l in shotLayouts) shot(l.name)
            if (scale != 1f || size.startsWith("w960")) continue
            for (name in nodes.map { desc(it) }.filter { d -> OPENS.none { o -> d.replace('\n', ' ') == o || d.substringBefore('\n') == o } }) {
                val hit = compose.onAllNodes(SemanticsMatcher("tile $name") { n -> n.config.contains(SemanticsActions.OnClick) && desc(n) == name })
                if (hit.fetchSemanticsNodes().isEmpty()) continue // (its words changed with another tile's press)
                val before = state(); org.robolectric.shadows.ShadowToast.reset()
                hit[0].performSemanticsAction(SemanticsActions.OnClick); frames(4)
                if (state() == before && org.robolectric.shadows.ShadowToast.getTextOfLatestToast() == null) bad += "$l: \"${name.replace('\n', ' ')}\" changed nothing"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    /** 845: the panel takes every layout's window - its words read on the pale ones too, and the switch off gives the plain panel back. */
    @Test fun thePanelReadsInEveryLayoutsWindow() {
        org.junit.Assume.assumeTrue(scale == 1f && size.startsWith("w640"))
        show()
        val bad = mutableListOf<String>()
        for (l in HomeLayout.pickable) {
            compose.runOnUiThread { MotionPrefs.layout = l; look = AppearanceSettings().copy(homeLayout = l) }
            frames(20)
            val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
            val picture = hardwareShot(v)
            val words = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true).fetchSemanticsNodes()
                .filter { n -> n.boundsInWindow.height >= n.size.height - 2f && n.boundsInWindow.bottom < picture.height - 24f }
            if (words.size < 8) bad += "$l: only ${words.size} words found"
            TextContrast883.weak(words, picture, 3.0).forEach { bad += "$l: \"${it.text.replace('\n', ' ')}\" ${"%.2f".format(it.ratio)} : 1 (${it.ink} on ${it.ground})" }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }

    @Test fun devicePageInTheGrid() {
        show()
        compose.runOnUiThread { R1Pages.page = 1 }
        frames(30)
        shot("device")
        assertTrue(compose.onAllNodes(tile).fetchSemanticsNodes().isNotEmpty())
        R1Pages.page = 0
    }

    /** 832 (D593, Flip 2): L1 / R1 turn the page as soon as the panel is open, without a D-pad press first; a button held down counts once. */
    @Test fun shouldersTurnThePageAtOnce() {
        show()
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        fun key(code: Int, repeat: Int = 0) {
            val t = android.os.SystemClock.uptimeMillis()
            d.dispatchKeyEvent(android.view.KeyEvent(t, t, android.view.KeyEvent.ACTION_DOWN, code, repeat)); frames(2)
            if (repeat == 0) { d.dispatchKeyEvent(android.view.KeyEvent(t, t, android.view.KeyEvent.ACTION_UP, code, 0)); frames(30) }
        }
        key(android.view.KeyEvent.KEYCODE_BUTTON_R1); org.junit.Assert.assertEquals("R1", 1, R1Pages.page)
        key(android.view.KeyEvent.KEYCODE_BUTTON_L1); org.junit.Assert.assertEquals("L1", 0, R1Pages.page)
        key(android.view.KeyEvent.KEYCODE_BUTTON_R1, repeat = 3); org.junit.Assert.assertEquals("held", 0, R1Pages.page)
        R1Pages.page = 0
    }

    private fun press(code: Int) {
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!
        d.dispatchKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, code)); frames(1)
        d.dispatchKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, code)); frames(8)
    }
    private fun lit(): String = compose.onAllNodes(androidx.compose.ui.test.isFocused(), useUnmergedTree = false).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString("|") { desc(it) }

    /** 846 (D719, Flip 2): a touch on the sheet counts, so what is opened from it by touch has nothing lit; a button counts again. */
    @Test fun aTouchOnTheSheetCounts() {
        KeyInput.lastWasKey = true; show()
        val w = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
        val t = android.os.SystemClock.uptimeMillis()
        for (a in listOf(android.view.MotionEvent.ACTION_DOWN, android.view.MotionEvent.ACTION_CANCEL)) w.dispatchTouchEvent(android.view.MotionEvent.obtain(t, t, a, w.width - 60f, 60f, 0)); frames(3)
        org.junit.Assert.assertFalse("a touch", KeyInput.lastWasKey)
        press(android.view.KeyEvent.KEYCODE_DPAD_DOWN); assertTrue("a button", KeyInput.lastWasKey)
    }

    /** 833 (D598, Flip 2): opened by the pad, the first tile is lit and the D-pad moves on from it - without a page turned first. */
    @Test fun theDpadMovesAsSoonAsThePanelIsOpen() {
        KeyInput.lastWasKey = true // (R1 opened it; its window is in touch mode all the same, as on the handheld)
        show(); frames(60)
        val first = lit()
        assertTrue("open: lit is '$first'", first.startsWith("Wi-Fi"))
        press(android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
        assertTrue("right: '${lit()}'", lit().startsWith("Bluetooth"))
        press(android.view.KeyEvent.KEYCODE_BUTTON_R1); frames(30)
        val second = lit()
        assertTrue("R1: '$second'", second.isNotEmpty() && !second.startsWith("Bluetooth"))
        press(android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
        assertTrue("R1, right: '${lit()}'", lit().isNotEmpty() && lit() != second)
        R1Pages.page = 0; KeyInput.lastWasKey = false
    }

    /** 833: opened by touch nothing is lit; the first D-pad press lights the first tile, the next one moves. */
    @Test fun afterTouchTheFirstPressLightsTheFirstTile() {
        KeyInput.lastWasKey = false
        show(); frames(60)
        assertTrue("touch: '${lit()}'", !lit().startsWith("Wi-Fi"))
        press(android.view.KeyEvent.KEYCODE_DPAD_DOWN)
        assertTrue("first press: '${lit()}'", lit().startsWith("Wi-Fi"))
        press(android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
        assertTrue("second press: '${lit()}'", lit().startsWith("Bluetooth"))
    }
}
