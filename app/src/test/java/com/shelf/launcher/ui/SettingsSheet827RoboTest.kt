package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import com.shelf.launcher.AchievementBadgeMode
import com.shelf.launcher.ArtConnectionState
import com.shelf.launcher.RaConnectionState
import com.shelf.launcher.data.*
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
import java.time.Duration

/**
 * 827 (owner: "settings need a lot of polishing"): the real Settings window, every section and sub-page, as pictures to look at.
 * Off unless asked for: VOLTCAP_SETTINGS=ALL (or "Home,Theme"), VOLTCAP_SETTINGS_SIZE="960x2600" (dp; tall = the whole page),
 * VOLTCAP_SETTINGS_FONT=1.3, VOLTCAP_SETTINGS_OPEN=1 (every group open). CLOUD RENDER, written to app/build/settings827.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w960dp-h2600dp-port-mdpi")
class SettingsSheet827RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    private var page by mutableStateOf<Pair<String, String?>?>(null)

    /** The real window, on [page]. */
    private fun show() {
        var look by mutableStateOf(AppearanceSettings())
        val games = (0 until 24).map { i -> Game("Sample Game ${i + 1}", listOf("PS1", "SNES", "GBA", "PSP")[i % 4], 1, SourceType.ROM, romPath = "/r/$i.bin") }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                val p = page
                if (p != null) androidx.compose.runtime.key(p) {
                    SettingsDialog(
                        currentTheme = com.shelf.launcher.ui.theme.AppTheme.values().first(), badgeMode = AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                        steamGridDbState = ArtConnectionState.values().first(), raState = RaConnectionState.values().first(), raUsername = null,
                        igdbConnected = false, tgdbConnected = false, screenScraperConnected = false, artSource = ArtSource.values().first(), metadataSource = MetadataSource.values().first(),
                        scrapeDone = 0, scrapeTotal = 0, isMatchingAchievements = false, onSelectTheme = {}, onSetBadgeMode = {}, onToggleBadgePlacement = {},
                        screensaver = ScreensaverSettings(), onScreensaverChange = {}, onPreviewScreensaver = {}, artStorage = ArtStorageSettings(), artStorageUsedBytes = 0, artStorageMissing = 0,
                        artSaveDone = 0, artSaveTotal = 0, onSaveAllArt = {}, onCancelArtSave = {}, onClearSavedArt = {}, onArtStorageChange = {}, onClearAchievementData = {},
                        appearance = look, onAppearanceChange = { look = it }, hasSecondScreen = false, raProfile = null, raProfileStats = RaProfileStats(), raCompletion = emptyList(), raRecent = emptyList(),
                        onOpenProfile = {}, libraryApps = LibraryAppsSettings(), onOpenAppsLibrary = {}, onAppsAlwaysUseIcons = {}, categories = CategorySettings(), onMoveCategory = { _, _ -> },
                        onToggleCategoryHidden = {}, onResetCategories = {}, onOpenRomLibrary = {}, onOpenSteamGames = {}, onOpenShortcuts = {}, onOpenSteamGridDb = {}, onOpenRetroAchievements = {},
                        onOpenIgdb = {}, onOpenTgdb = {}, onOpenScreenScraper = {}, onSelectMetadataSource = {}, onSelectArtSource = {}, onOpenEmulators = {}, onScrapeMissing = {}, onRescrapeAll = {},
                        onCancelScrape = {}, onAutoMatchAchievements = {}, onRehashAchievements = {}, games = games, libraryPlatforms = listOf("PS1", "SNES", "GBA", "PSP"), romRoot = "/roms",
                        onDismiss = {}, initialCategory = p.first
                    )
                }
            }
        }
        frames(5)
    }

    private fun open(section: String, sub: String?) { prepareSettingsJump(section, sub, null); compose.runOnUiThread { page = section to sub }; frames(45) }
    private fun label(n: SemanticsNode): String {
        val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""
        return t.ifBlank { n.children.joinToString(" ") { label(it) }.trim() }
    }
    private fun focused() = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).joinToString { label(it) }
    private fun key(code: Int) {
        val d = org.robolectric.shadows.ShadowDialog.getLatestDialog()
        compose.runOnUiThread { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)) }; frames(1)
        compose.runOnUiThread { d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)) }; frames(8)
    }
    /** The window's Compose view takes view focus out of touch mode, as a controller's first key does on the handheld (486's way). */
    private fun controllerFocus() {
        compose.runOnUiThread {
            fun firstCompose(v: android.view.View): android.view.View? = when (v) {
                is androidx.compose.ui.platform.ViewRootForTest -> v
                is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { firstCompose(v.getChildAt(it)) }
                else -> null
            }
            val cv = firstCompose(org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView)!!
            cv.isFocusable = true; cv.requestFocusFromTouch(); cv.dispatchWindowFocusChanged(true)
        }
        frames(4)
    }
    /** Every place DOWN stops at on the open page: from the search box to the section's entry, RIGHT into the page, then down. */
    private fun walkDown(): List<String> {
        controllerFocus()
        key(KeyEvent.KEYCODE_DPAD_DOWN); key(KeyEvent.KEYCODE_DPAD_RIGHT)
        val out = arrayListOf(focused())
        repeat(30) { key(KeyEvent.KEYCODE_DPAD_DOWN); val f = focused(); if (f == out.last() || f == out[0]) return out; out.add(f) }
        return out
    }

    /** (Owner: "tidied up in the right categories - achievements should show Steam achievements settings as well".) */
    @Test @Config(qualifiers = "w640dp-h480dp-land-mdpi") fun theMovedSettingsAreWhereYouLookAndTheControllerReachesThem() {
        org.junit.Assume.assumeTrue("every group open: the lists are longer than the walk", System.getenv("VOLTCAP_SETTINGS_OPEN") == null)
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        show()
        val want = listOf(
            Triple("Achievements", null, listOf("RetroAchievements & Steam", "Matching achievements", "Achievements over a game", "Flash the lights on an unlock")),
            Triple("Achievements", ACH_SOURCES, listOf("RetroAchievements Achievements for your console games", "Use a Web API key (optional)")),
            Triple("Achievements", "Achievement views", listOf("Badges")),
            Triple("Library", null, listOf("ROM folders", "Smart Continue & Living Library")),
            Triple("Device", null, listOf("Home app", "Notifications")),
            Triple("Controls", null, listOf("Hotkeys", "Phone remote")),
        )
        val missed = ArrayList<String>()
        for ((section, sub, stops) in want) {
            open(section, sub)
            val seen = walkDown()
            println("WALK827 $section/$sub: $seen")
            for (s in stops) if (seen.none { it.startsWith(s) || s in it.split(", ") }) missed.add("$section/$sub: $s")
        }
        assertTrue("DOWN never reached: $missed", missed.isEmpty())
    }

    @Test fun pages() {
        // (The simulator has no storage; Backup asks for it.)
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        val want = System.getenv("VOLTCAP_SETTINGS"); assumeTrue(want != null)
        val sections = if (want == "ALL") SETTINGS_CATEGORY_NAMES else want.split(",")
        val (w, h) = (System.getenv("VOLTCAP_SETTINGS_SIZE") ?: "960x2600").split("x").map { it.toInt() }
        val font = System.getenv("VOLTCAP_SETTINGS_FONT")?.toFloat() ?: 1f
        org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-${if (w > h) "land" else "port"}-mdpi")
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        val dir = java.io.File("build/settings827/${w}x${h}_x$font" + (System.getenv("VOLTCAP_SETTINGS_LAYOUT")?.let { "_$it" } ?: "")).apply { mkdirs() }
        val pages = sections.flatMap { s -> listOf<Pair<String, String?>>(s to null) + SettingsIndex.all.filter { it.section == s && it.subpage != null }.map { s to it.subpage }.distinct() }
        if (System.getenv("VOLTCAP_SETTINGS_OPEN") != null) SettingsIndex.all.mapNotNull { it.foldKey }.distinct().forEach { openFold(it) }
        System.getenv("VOLTCAP_SETTINGS_LAYOUT")?.let { MotionPrefs.layout = com.shelf.launcher.data.HomeLayout.valueOf(it) } // (845: in the look of a home layout)
        show()
        frames(5)
        for ((k, p) in pages.withIndex()) {
            prepareSettingsJump(p.first, p.second, null)
            compose.runOnUiThread { page = p }
            frames(45)
            val v = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
            val name = "%03d_%s".format(k, (p.first + (p.second?.let { "__$it" } ?: "")).replace(Regex("[^A-Za-z0-9_]+"), "-"))
            java.io.File(dir, "$name.png").outputStream().use { hardwareShot(v).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            println("SETTINGSHOT $name")
        }
    }
}
