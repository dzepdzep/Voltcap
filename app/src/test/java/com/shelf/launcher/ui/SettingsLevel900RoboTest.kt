package com.shelf.launcher.ui

import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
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
 * 900 (owner: "Do all five in order", simple settings first): Settings shows what people use, the rest is one press away - never lost: a page names
 * what it leaves out, the search opens it, and "Show all settings" brings everything back.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
class SettingsLevel900RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    @org.junit.After fun reset() { Features.settingsAll.value = false; SettingsJump.pending = null; SettingsLevel.close() }

    private var page by mutableStateOf<Pair<String, String?>?>(null)

    /** The real window, on [page]. */
    private fun show() {
        var look by mutableStateOf(AppearanceSettings())
        val games = (0 until 24).map { i -> Game("Sample Game ${i + 1}", listOf("PS1", "SNES", "GBA", "PSP")[i % 4], 1, SourceType.ROM, romPath = "/r/$i.bin") }
        compose.mainClock.autoAdvance = false
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.entries.firstOrNull { it.name == System.getenv("VOLTCAP_DIALOGS_THEME") } ?: com.shelf.launcher.ui.theme.AppTheme.EMBER) {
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

    private fun label(n: SemanticsNode): String {
        val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""
        return t.ifBlank { n.children.joinToString(" ") { label(it) }.trim() }
    }
    private fun all(): List<SemanticsNode> {
        val out = mutableListOf<SemanticsNode>()
        fun walk(n: SemanticsNode) { out += n; n.children.forEach(::walk) }
        compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().forEach(::walk)
        return out
    }
    private fun texts() = all().mapNotNull { n -> n.config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } }
    private fun has(t: String) = texts().any { it == t }
    private fun lit(): String = compose.onAllNodes(isFocused()).fetchSemanticsNodes().lastOrNull()?.let { label(it) }.orEmpty()
    private fun open(section: String, sub: String? = null, fold: String? = null, jump: String? = null) { Features.warmUiStores(); prepareSettingsJump(section, sub, fold, jump); page = section to sub; show(); frames(60) }
    private fun press(text: String) {
        val n = all().last { x -> x.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.OnClick) != null && label(x).startsWith(text) }
        compose.runOnUiThread { n.config[androidx.compose.ui.semantics.SemanticsActions.OnClick].action!!() }; frames(60)
    }

    @Test fun theListHasTheMainSectionsAndTheRestIsNamed() {
        open("Home")
        for (s in listOf("Home", "Theme", "Library", "Backup")) assertTrue(s, has(s))
        for (s in SettingsLevel.moreSections) assertTrue("$s is left out", !has(s))
        assertTrue(texts().any { t -> SettingsLevel.moreSections.all { it in t } })
        press(SETTINGS_ALL)
        for (s in SettingsLevel.moreSections) assertTrue("$s is back", has(s))
        assertTrue(has(SETTINGS_FEWER)); assertTrue(has("Round shortcuts"))
        press(SETTINGS_FEWER)
        assertTrue(!has("Diagnostics")); assertTrue(!has("Round shortcuts"))
    }

    @Test fun aPageNamesWhatItLeavesOutAndShowsIt() {
        open("Home")
        assertTrue(!has("Round shortcuts")); assertTrue(texts().any { "Round shortcuts · Next to the row · Details window" in it })
        press("More on this page")
        for (p in listOf("Round shortcuts", "Next to the row", "Details window")) assertTrue(p, has(p))
        assertTrue(!has("More on this page"))
        assertTrue("the light is on the page: '${lit()}'", lit().isNotBlank())
        assertTrue("only this page", !Features.settingsAll.value)
    }

    @Test fun aSearchResultThatIsLeftOutOpens() {
        open("Library", null, "lib_shots", "Add a folder")
        frames(120)
        assertTrue(has("Screenshots")); assertTrue(has("Add a folder"))
        assertTrue("the jump arrived", SettingsJump.pending == null)
    }

    @Test fun aSettingLeftOutOfALongPageStaysOnceTheSearchFoundIt() {
        open("Home", "Animations", null, "New game arrival")
        frames(150)
        assertTrue("the jump arrived", SettingsJump.pending == null); assertTrue(has("New game arrival"))
    }

    /** 902: L1 / R1 turn the sections, from the list and from a page; the light goes along; L2 / R2 a big step. */
    @Test fun theShoulderKeysTurnTheSections() {
        open("Home")
        val win = org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView
        fun key(code: Int) { win.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); win.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(60) }
        fun x() = compose.onAllNodes(isFocused()).fetchSemanticsNodes().last().boundsInRoot.left
        fun y() = compose.onAllNodes(isFocused()).fetchSemanticsNodes().last().boundsInRoot.top
        key(KeyEvent.KEYCODE_DPAD_DOWN); key(KeyEvent.KEYCODE_DPAD_LEFT) // into the list
        val names = SETTINGS_CATEGORY_NAMES.filter { it !in SettingsLevel.moreSections }
        key(KeyEvent.KEYCODE_BUTTON_R1); val second = lit(); val listX = x()
        assertTrue("R1 lit '$second'", second.isNotBlank() && second in names)
        key(KeyEvent.KEYCODE_DPAD_RIGHT); assertTrue("on the page", x() > listX + 100)
        key(KeyEvent.KEYCODE_BUTTON_R1)
        assertTrue("still on a page: '${lit()}' ${x()}", x() > listX + 100)
        System.getenv("VOLTCAP_SHOT902")?.let {
            val b = android.graphics.Bitmap.createBitmap(win.width, win.height, android.graphics.Bitmap.Config.ARGB_8888); win.draw(android.graphics.Canvas(b))
            java.io.File("build/keys902").mkdirs(); java.io.File("build/keys902/settings.png").outputStream().use { o -> b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, o) }
        }
        val top = y(); val first = lit()
        key(KeyEvent.KEYCODE_BUTTON_R2); assertTrue("R2 went on from '$first'", lit() != first)
        key(KeyEvent.KEYCODE_BUTTON_L2); assertTrue("L2 back: '${lit()}' ${y()} $top", lit() == first)
        key(KeyEvent.KEYCODE_BUTTON_L1); key(KeyEvent.KEYCODE_BUTTON_L1)
        key(KeyEvent.KEYCODE_DPAD_LEFT); assertTrue("in the list: '${lit()}'", x() <= listX + 4)
        assertTrue("two sections back: '${lit()}'", lit() == names.first())
    }

    /** Every name in the lists is a place Settings really has (a renamed page would come back unseen, or vanish without a word). */
    @Test fun everyPlaceExists() {
        val e = SettingsIndex.all
        for (s in SettingsLevel.moreSections) assertTrue(s, e.any { it.section == s })
        for (p in SettingsLevel.morePages) assertTrue(p, e.any { it.section + "/" + it.subpage == p })
        for (f in SettingsLevel.moreFolds) assertTrue(f, e.any { it.foldKey == f })
    }
}
