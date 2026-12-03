package com.shelf.launcher.ui

import android.os.Looper
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocusable
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.requestFocus
import com.shelf.launcher.AchievementBadgeMode
import com.shelf.launcher.ArtConnectionState
import com.shelf.launcher.RaConnectionState
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.ArtStorageSettings
import com.shelf.launcher.data.CategorySettings
import com.shelf.launcher.data.LibraryAppsSettings
import com.shelf.launcher.data.RaProfileStats
import com.shelf.launcher.data.ScreensaverSettings
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.time.Duration

/**
 * 813 (D486 - KONKR on 810, INJECTED D-pad): the REAL Settings window, Home › Extras on the home screen - DOWN on 'Hidden' (the last
 * chip of the Status bar card) went up to the search box, then the 'Theme' tab, then back down. 812's copy of the page from its shared
 * pieces did not reproduce it; this is the page itself, its keys sent through its own dialog window as a controller's arrive.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w640dp-h427dp-land-hdpi")
class SettingsExtras486RoboTest {
    private val compose = createComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }
    private fun key(code: Int) {
        val d = ShadowDialog.getLatestDialog() ?: error("Settings is not showing")
        d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code)); frames(1)
        d.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code)); frames(12)
    }
    private fun label(n: SemanticsNode): String {
        val c = n.config
        val own = ((c.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: "") + " " +
            (c.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ") ?: "")).trim()
        return if (own.isNotEmpty()) own else n.children.joinToString(" ") { label(it) }.trim()
    }
    private fun focused(): String = compose.onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
        .joinToString(" | ") { label(it).take(60) }

    @Test fun downFromHiddenStaysOnThePage() {
        compose.mainClock.autoAdvance = false
        prepareSettingsJump("Home", "Extras on the home screen", null)
        compose.setContent {
            com.shelf.launcher.ui.theme.ShelfLauncherTheme {
                SettingsDialog(
                    currentTheme = com.shelf.launcher.ui.theme.AppTheme.values().first(), badgeMode = AchievementBadgeMode.PROGRESS, badgeNextToTitle = false,
                    steamGridDbState = ArtConnectionState.OFF, raState = RaConnectionState.OFF, raUsername = null, igdbConnected = false,
                    tgdbConnected = false, screenScraperConnected = false, artSource = com.shelf.launcher.data.ArtSource.values().first(),
                    metadataSource = com.shelf.launcher.data.MetadataSource.values().first(), scrapeDone = 0, scrapeTotal = 0,
                    isMatchingAchievements = false, onSelectTheme = {}, onSetBadgeMode = {}, onToggleBadgePlacement = {},
                    screensaver = ScreensaverSettings(), onScreensaverChange = {}, onPreviewScreensaver = {},
                    artStorage = ArtStorageSettings(), artStorageUsedBytes = 0L, artStorageMissing = 0, artSaveDone = 0, artSaveTotal = 0,
                    onSaveAllArt = {}, onCancelArtSave = {}, onClearSavedArt = {}, onArtStorageChange = {}, onClearAchievementData = {},
                    appearance = AppearanceSettings(), onAppearanceChange = {}, hasSecondScreen = false, raProfile = null,
                    raProfileStats = RaProfileStats(), raCompletion = emptyList(), raRecent = emptyList(), onOpenProfile = {},
                    libraryApps = LibraryAppsSettings(), onOpenAppsLibrary = {}, onAppsAlwaysUseIcons = {}, categories = CategorySettings(),
                    onMoveCategory = { _, _ -> }, onToggleCategoryHidden = {}, onResetCategories = {}, onOpenRomLibrary = {},
                    onOpenSteamGames = {}, onOpenShortcuts = {}, onOpenSteamGridDb = {}, onOpenRetroAchievements = {}, onOpenIgdb = {},
                    onOpenTgdb = {}, onOpenScreenScraper = {}, onSelectMetadataSource = {}, onSelectArtSource = {}, onOpenEmulators = {},
                    onScrapeMissing = {}, onRescrapeAll = {}, onCancelScrape = {}, onAutoMatchAchievements = {}, onRehashAchievements = {},
                    onDismiss = {}, initialCategory = "Home"
                )
            }
        }
        frames(90)
        // (the window the system gives focus to when it opens: its Compose view takes view focus, as on the handheld)
        compose.runOnUiThread {
            val d = ShadowDialog.getLatestDialog()!!
            fun firstCompose(v: android.view.View): android.view.View? = when {
                v is androidx.compose.ui.platform.ViewRootForTest -> v
                v is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { firstCompose(v.getChildAt(it)) }
                else -> null
            }
            val cv = firstCompose(d.window!!.decorView)!!
            cv.isFocusable = true; cv.requestFocusFromTouch()
            cv.dispatchWindowFocusChanged(true)
        }
        frames(4)
        key(KeyEvent.KEYCODE_DPAD_DOWN) // (a controller key: keyboard input mode, as on the handheld)
        println("D486 after one DOWN: '${focused()}'")
        repeat(3) { key(KeyEvent.KEYCODE_DPAD_DOWN); println("D486 then: '${focused()}'") }
        val hidden = compose.onAllNodes(isFocusable() and hasAnyDescendant(hasText("Hidden")), useUnmergedTree = true)
        val nodes = hidden.fetchSemanticsNodes()
        assertTrue("the Extras page with its Status bar card is not showing:\n" + compose.onAllNodes(hasText("Status bar", substring = true), useUnmergedTree = true).fetchSemanticsNodes().joinToString { label(it) }, nodes.isNotEmpty())
        val i = nodes.indices.minByOrNull { nodes[it].boundsInRoot.width * nodes[it].boundsInRoot.height }!!
        hidden[i].requestFocus(); frames(12)
        assertTrue("could not focus 'Hidden': ${focused()}", focused().startsWith("Hidden"))
        val trail = ArrayList<String>()
        repeat(3) { key(KeyEvent.KEYCODE_DPAD_DOWN); trail += focused() }
        println("D486 DOWN x3 from 'Hidden': $trail")
        val first = trail.first()
        assertTrue("DOWN from 'Hidden' went to '$first' (810 KONKR: up to the search box) - trail $trail",
            first.isNotBlank() && !first.contains("Search", ignoreCase = true) && first != "Hidden")
        assertTrue("DOWN kept leaving the page: $trail", trail.none { it.isBlank() || it.contains("Search settings", ignoreCase = true) || it == "Theme" })
    }
}
