@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.shelf.launcher.ui

import com.shelf.launcher.data.plain
import com.shelf.launcher.data.categoryBarHere
import com.shelf.launcher.data.withCategoryBar
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusProperties
import androidx.compose.animation.togetherWith
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import androidx.compose.ui.window.DialogProperties
import com.shelf.launcher.AchievementBadgeMode
import com.shelf.launcher.ArtConnectionState
import com.shelf.launcher.data.ArtSource
import com.shelf.launcher.data.MetadataSource
import com.shelf.launcher.data.ScreensaverSettings
import com.shelf.launcher.data.ArtStorageSettings
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.data.BackgroundStyle
import com.shelf.launcher.data.RaAward
import com.shelf.launcher.data.RaBadges
import com.shelf.launcher.data.RaCompletionEntry
import com.shelf.launcher.data.RaProfileStats
import com.shelf.launcher.data.RaRecentAchievement
import com.shelf.launcher.data.RaUserProfile
import com.shelf.launcher.data.UiDensity
import com.shelf.launcher.data.LibraryAppsSettings
import com.shelf.launcher.data.CategorySettings
import com.shelf.launcher.SpecialFilter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.automirrored.filled.ScreenShare
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.shelf.launcher.RaConnectionState
import com.shelf.launcher.ui.theme.AppTheme
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.launch

private data class SettingsCategory(
    val label: String,
    val blurb: String,
    val icon: ImageVector
)

private val CATEGORIES = listOf(
    // Update 82: what used to be one Appearance page with 19 sub-pages, split by what it's about.
    SettingsCategory("Home", "The home layout and its presets, where the games, name and buttons sit, what's next to the row, the details window.", Icons.Filled.Home),
    SettingsCategory("Game look", "Covers, cases, cartridges or discs, their corners, frames and artwork. The same in every layout.", Icons.Filled.Album),
    SettingsCategory("Theme", "Themes and colours, the background, the interface style, size and text, effects and lights.", Icons.Filled.Palette),
    // Update 137: the screensaver has its own place (it was a group inside Theme).
    SettingsCategory("Screensaver", "When it starts, what it shows with and without music, the second screen while it runs, fading to black, and the lights.", Icons.Filled.Bedtime),
    SettingsCategory("Categories", "Which categories and their order, the category name on the home screen, the category screen (Tiles, Slides, Wall, Grid) and each platform's own options.", Icons.Filled.Category),
    SettingsCategory("Achievements", "On the cards and pop-ups while playing, their look, and matching your games to RetroAchievements.", Icons.Filled.EmojiEvents),
    SettingsCategory("Music & sound", "Background music, interface sounds, haptics and video sound.", Icons.Filled.MusicNote),
    SettingsCategory("Controls", "Hotkeys, music buttons, the button legend and what each button does.", Icons.Filled.SportsEsports),
    SettingsCategory("Library", "ROM folders, installed apps, Steam games, shortcuts.", Icons.Filled.Folder),
    SettingsCategory("Accounts", "SteamGridDB, TheGamesDB, ScreenScraper, RetroAchievements, IGDB, RAWG, Discord, Spotify, Steam and RomM.", Icons.Filled.Link),
    SettingsCategory("Emulators", "Which app runs each console.", Icons.Filled.VideogameAsset),
    SettingsCategory("Screens", "Second screen and TV: what goes on each screen when a game starts.", Icons.AutoMirrored.Filled.ScreenShare),
    SettingsCategory("Metadata", "Artwork source, scraping and saved data.", Icons.Filled.Refresh),
    SettingsCategory("Overlay", "On top of your games: performance readout (FPS, CPU, GPU, RAM, temperature), achievements and the music player with lyrics.", Icons.Filled.Layers),
    SettingsCategory("Sync", "Google Drive: game saves, favorites and playtime across your devices.", Icons.Filled.CloudSync),
    SettingsCategory("Permissions", "Everything Voltcap asks Android for, in one list — allow them all in one go.", Icons.Filled.Security),
    SettingsCategory("Device", "Hardware, battery, screen rate, vendor profile and notifications.", Icons.Filled.Memory),
    SettingsCategory("Diagnostics", "Checks everything Voltcap depends on, crash reports, a report to share and Restart Voltcap.", Icons.Filled.BugReport),
    SettingsCategory("Backup", "Move settings, accounts and saved details to another device; first-start setup.", Icons.Filled.Backup),
    // Update 141: the version, the update checker and the extra art packs in one place.
    SettingsCategory("Updates & downloads", "Voltcap's version, checking GitHub for a new one and installing it, and the extra art packs (cartridges, spines, discs, 3D models).", Icons.Filled.SystemUpdate),
)

/**
 * Update 490 (owner-approved S1, read-only grouping): headers over the sidebar in the order it already has — each group is
 * a run of neighbouring categories, nothing moved, renamed or reset. A group starts at the category named here.
 * (Music & sound sits with Achievements and Controls, not under System.)
 */
internal val SETTINGS_GROUPS: List<Pair<String, String>> = listOf(
    "Look" to "Home",                     // Home, Game look, Theme, Screensaver, Categories
    "Play & sound" to "Achievements",     // Achievements, Music & sound, Controls
    "Library & launching" to "Library",   // Library, Accounts, Emulators, Screens, Metadata
    "While you play" to "Overlay",        // Overlay
    "System & data" to "Sync"             // Sync, Permissions, Device, Diagnostics, Backup, Updates & downloads
)

/** 835 (D615): the smallest size a side-menu entry in Settings steps down to (sp) to stay on one line. */
internal const val SETTINGS_NAV_MIN_SP = 12f
/** 835 (D612): the search field's width in the Settings header (dp) - narrower on a narrow window, so the blurb beside it has the room. Pure. */
internal fun settingsSearchWidth(windowDp: Float): Float = if (windowDp < 760f) 200f else 280f

/** Update 490: the group header a category sits under ([SETTINGS_GROUPS]); null before the first group starts. */
internal fun settingsGroupOf(label: String, order: List<String> = SETTINGS_CATEGORY_NAMES): String? {
    val i = order.indexOf(label).takeIf { it >= 0 } ?: return null
    return SETTINGS_GROUPS.filter { (_, first) -> order.indexOf(first).let { it in 0..i } }.maxByOrNull { order.indexOf(it.second) }?.first
}

/** QA (RP Classic pass): the category names, for the explorer to open each one directly (QaExplore "SETTINGS"). */
internal val SETTINGS_CATEGORY_NAMES: List<String> get() = CATEGORIES.map { it.label }

/**
 * Settings: a fixed sidebar of categories on the left, the selected one
 * filled with the accent colour, and that category's controls on the right
 * laid out as cards — icon, title/subtitle, and a trailing action or status.
 */
@Composable
fun SettingsDialog(
    currentTheme: AppTheme,
    badgeMode: AchievementBadgeMode,
    badgeNextToTitle: Boolean,
    steamGridDbState: ArtConnectionState,
    raState: RaConnectionState,
    raUsername: String?,
    igdbConnected: Boolean,
    tgdbConnected: Boolean,
    screenScraperConnected: Boolean,
    artSource: ArtSource,
    metadataSource: MetadataSource,
    scrapeDone: Int,
    scrapeTotal: Int,
    isMatchingAchievements: Boolean,
    onSelectTheme: (AppTheme) -> Unit,
    onSetBadgeMode: (AchievementBadgeMode) -> Unit,
    onToggleBadgePlacement: () -> Unit,
    screensaver: ScreensaverSettings,
    onScreensaverChange: (ScreensaverSettings) -> Unit,
    onPreviewScreensaver: () -> Unit,
    artStorage: ArtStorageSettings,
    artStorageUsedBytes: Long,
    artStorageMissing: Int,
    artSaveDone: Int,
    artSaveTotal: Int,
    onSaveAllArt: () -> Unit,
    onCancelArtSave: () -> Unit,
    onClearSavedArt: () -> Unit,
    onArtStorageChange: (ArtStorageSettings) -> Unit,
    onClearAchievementData: () -> Unit,
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    hasSecondScreen: Boolean,
    raProfile: RaUserProfile?,
    raProfileStats: RaProfileStats,
    raCompletion: Collection<RaCompletionEntry>,
    raRecent: List<RaRecentAchievement>,
    onOpenProfile: () -> Unit,
    libraryApps: LibraryAppsSettings,
    onOpenAppsLibrary: () -> Unit,
    onAppsAlwaysUseIcons: (Boolean) -> Unit,
    categories: CategorySettings,
    onMoveCategory: (String, Int) -> Unit,
    onToggleCategoryHidden: (String) -> Unit,
    onResetCategories: () -> Unit,
    onSectionChange: (String) -> Unit = {},
    onOpenRomLibrary: () -> Unit,
    onOpenSteamGames: () -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenSteamGridDb: () -> Unit,
    onOpenRetroAchievements: () -> Unit,
    onOpenIgdb: () -> Unit,
    onOpenTgdb: () -> Unit,
    onOpenScreenScraper: () -> Unit,
    onSelectMetadataSource: (MetadataSource) -> Unit,
    onSelectArtSource: (ArtSource) -> Unit,
    onOpenEmulators: () -> Unit,
    onScrapeMissing: () -> Unit,
    onRescrapeAll: () -> Unit,
    onCancelScrape: () -> Unit,
    onAutoMatchAchievements: () -> Unit,
    onRehashAchievements: () -> Unit,
    metadataScrapeDone: Int = 0,
    metadataScrapeTotal: Int = 0,
    savedDetailsCount: Int = 0,
    onScrapeMetadata: () -> Unit = {},
    onCancelMetadataScrape: () -> Unit = {},
    onClearMetadata: () -> Unit = {},
    onRefreshAllMetadata: () -> Unit = {},
    onRunSetup: () -> Unit = {},
    /** Profile › Currently playing: open that game's missing achievements (RetroAchievements game ID). */
    onOpenRaGame: (Int) -> Unit = {},
    /** Settings › Stats / Profile: a week, month or year recap. */
    onOpenYearRecap: (com.shelf.launcher.data.YearRecap.Period) -> Unit = {},
    scrapeOptions: com.shelf.launcher.data.ScrapeOptions = com.shelf.launcher.data.ScrapeOptions(),
    onScrapeOptionsChange: (com.shelf.launcher.data.ScrapeOptions) -> Unit = {},
    rawgConnected: Boolean = false,
    onOpenRawg: () -> Unit = {},
    /** For Settings › Stats. */
    games: List<com.shelf.launcher.data.Game> = emptyList(),
    playtime: Map<String, Long> = emptyMap(),
    /** Settings › Library › Collections & status. */
    userCollections: Map<String, Set<String>> = emptyMap(),
    onRenameCollection: (String, String) -> Unit = { _, _ -> },
    onDeleteCollection: (String) -> Unit = {},
    playStatuses: Map<String, com.shelf.launcher.data.StatusEntry> = emptyMap(),
    /** Settings › Emulators › BIOS Manager. */
    libraryPlatforms: List<String> = emptyList(),
    romRoot: String = "",
    onDismiss: () -> Unit,
    /** Open straight into this section (e.g. "Profile" from the avatar). */
    initialCategory: String? = null,
    /** Settings › Screens. */
    screenLayoutsVersion: Int = 0,
    onScreenLayoutsChanged: () -> Unit = {}
) {
    com.shelf.launcher.Breadcrumbs.mark("SettingsDialog")
    // Old name for the Audio section, in case something still opens it by that.
    val wanted = when (initialCategory) {
        "Sounds", "Audio" -> "Music & sound" // (0.6.17: "Audio" renamed)
        "Appearance" -> "Home" // the page before update 82
        else -> initialCategory
    }
    var category by remember {
        mutableStateOf(
            CATEGORIES.firstOrNull { it.label == wanted }
                // Profile and Stats have their own screens now (avatar / Stats shortcut), not in Settings.
                ?: CATEGORIES.first { it.label == "Home" }
        )
    }
    // Settings search (the box in the header): while it has text, the results replace the page.
    var searchQuery by remember { mutableStateOf("") }
    // (Update 490, QA builds only: a query typed into this same box by the test hook — the search itself is unchanged.)
    androidx.compose.runtime.LaunchedEffect(TestHooks.settingsSearch.value) {
        TestHooks.settingsSearch.value?.let { searchQuery = it; TestHooks.settingsSearch.value = null }
    }
    // (Update 148: a search jump that finds nothing on the page gives up after a moment, so the groups close again.)
    var jumpLost by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    LaunchedEffect(SettingsJump.pending) {
        if (SettingsJump.pending != null) {
            kotlinx.coroutines.delay(2_000); SettingsJump.pending = null
            // (841, D704: nothing found - the page itself takes the light, not the side list's first entry.)
            jumpLost++
        }
    }
    // 900: the sections and pages opened up for this visit; a jump opens up the page it goes to and the list it is in.
    val levelContext = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { SettingsLevel.close() } }
    val visited = remember { androidx.compose.runtime.mutableStateListOf<String>() }
    LaunchedEffect(SettingsJump.pending) {
        if (SettingsJump.pending != null) { SettingsLevel.open(category.label, null); subpageMemory[category.label]?.let { SettingsLevel.open(category.label, it) } }
    }
    // 947: a small section behind a row of the page it belongs to (SettingsLevel.doors): that page's line in the list stays lit.
    val door = SettingsLevel.doorOf(category.label)
    val listed = door?.let { d -> CATEGORIES.first { it.label == d.on } } ?: category
    val sectionsShown = CATEGORIES.filter { c -> SettingsLevel.doorOf(c.label) == null && (c == listed || c.label in visited ||
        SettingsLevel.section(c.label) { l -> if (l == "Screens") hasSecondScreen else SettingsLevel.inUse(levelContext, l) }) }
    val sectionsLeftOut = CATEGORIES.map { it.label }.filter { l -> sectionsShown.none { it.label == l } && SettingsLevel.doorOf(l) == null }
    /** The section you came into through its row: B goes back to that row. */
    var cameThrough by remember { mutableStateOf<String?>(null) }
    fun openDoor(d: SettingsLevel.Door) { settingsMovedAt = android.os.SystemClock.uptimeMillis(); subpageMemory[d.section] = d.page; cameThrough = d.section; category = CATEGORIES.first { it.label == d.section } }
    fun leaveDoor(d: SettingsLevel.Door) { settingsMovedAt = android.os.SystemClock.uptimeMillis(); subpageMemory[d.on] = null; lastDoor = d.section; category = CATEGORIES.first { it.label == d.on } }
    val doorNow = androidx.compose.runtime.rememberUpdatedState(door)
    androidx.compose.runtime.DisposableEffect(Unit) { leaveDoorBy = { section -> doorNow.value?.takeIf { it.section == section }?.let { leaveDoor(it) } }; onDispose { leaveDoorBy = null } }
    fun toggleAll() { com.shelf.launcher.data.Features.settingsAll.value = !com.shelf.launcher.data.Features.settingsAll.value; SettingsLevel.close(); visited.clear() }
    LaunchedEffect(category) {
        if (category.label !in visited) visited.add(category.label)
        if (cameThrough != category.label) cameThrough = null
        onSectionChange(category.label)
        if (category.label == "Profile") onOpenProfile()
        // Each section opens where you left it last time (its sub-page, if one was open).
        currentSection = category.label
        lastSubpage = openSubpage
    }

    // 848 (D165): the window - its frame, header and section list - is drawn first, the page in it a frame later. Made together they
    // held the first frame for about 0.2 s on the Pocket Classic: you pressed and nothing happened.
    var pageIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { androidx.compose.runtime.withFrameNanos { }; pageIn = true }
    val sounds = LocalUiSounds.current
    LaunchedEffect(Unit) { sounds?.play(UiSound.OPEN) }
    // A setting can close the window (e.g. "Open the library view now").
    val latestDismiss = androidx.compose.runtime.rememberUpdatedState(onDismiss)
    androidx.compose.runtime.DisposableEffect(Unit) {
        val close: () -> Unit = { latestDismiss.value() }
        SettingsCloser.close = close
        onDispose { if (SettingsCloser.close === close) SettingsCloser.close = null }
    }
    // Start with the current section focused: with nothing focused, the first press after opening
    // only moved focus into the menu, so every button seemed to need pressing twice.
    val openFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val paneFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    // (Update 261, #120 Thor: opened straight at a page — Settings › Sync from a game, the Audio page… — the one try at
    // 50 ms came before the dialog could take focus, so the first D-pad press lit Home at the top of the list and A
    // opened Home instead of staying on the page. It tries again until the page's own entry has the focus.)
    var openFocused by remember { mutableStateOf(false) }
    val windowView = remember { arrayOfNulls<android.view.View>(1) }
    val windowFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val windowHas = remember { booleanArrayOf(false) }; val windowAlone = remember { booleanArrayOf(false) }
    // (852, D751: only when nothing has the light - you may be walking down the page, or typing, by then.)
    LaunchedEffect(jumpLost) { if (jumpLost > 0 && (!windowHas[0] || windowAlone[0])) runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) } }
    val windowScope = androidx.compose.runtime.rememberCoroutineScope()
    val inputModes = androidx.compose.ui.platform.LocalInputModeManager.current
    LaunchedEffect(Unit) {
        // (Measured on the Thor: the dialog's window takes focus only ~3 s after it opens there, so it keeps asking for
        // a while; and the first D-pad press before that lands on the page's entry instead of the list's top — below.)
        var t = 0L
        while (!openFocused && t < 5_000L) {
            kotlinx.coroutines.delay(if (t == 0L) 50L else 150L); t += 150L
            if (openFocused) break
            @OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
            runCatching { inputModes.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard) }
            // (833, D599, Flip 2: the line above asks the screen behind; this window can be in touch mode by itself, and nothing took the focus.)
            windowView[0]?.let { v -> if (v.isInTouchMode) runCatching { v.requestFocusFromTouch() } }
            // (832: opened with words in the search field, the first result - not the side menu, whose first press did nothing with them.
            // 833: the results are drawn a moment after the window, so it waits for them; the side menu only where there are none.)
            if (searchQuery.isBlank()) runCatching { openFocus.requestFocus() }
            else if (runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)) openFocused = true
            else if (t > 1_200L) { runCatching { openFocus.requestFocus() }; openFocused = true }
        }
    }
    val openFocusMod = Modifier.onFocusChanged { if (it.hasFocus && searchQuery.isBlank()) openFocused = true }
    val paneHas = remember { booleanArrayOf(false) }
    val paneFocusMod = Modifier.onFocusChanged { paneHas[0] = it.hasFocus; if (it.hasFocus) openFocused = true }
    // 902: L1 / R1. The light goes along: from a page to the next page's first setting, from the list to that section's line.
    fun turnTo(c: SettingsCategory) {
        val inPage = paneHas[0]
        settingsMovedAt = android.os.SystemClock.uptimeMillis(); settingsFinger = false; openFocused = true
        category = c
        sounds?.play(UiSound.MOVE)
        windowScope.launch {
            repeat(2) { androidx.compose.runtime.withFrameNanos { } }
            windowView[0]?.let { v -> if (v.isInTouchMode) runCatching { v.requestFocusFromTouch() } }
            val there = inPage && runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)
            if (!there) runCatching { openFocus.requestFocus() }
        }
    }
    Dialog(
        // B / Back inside a sub-page goes back to the section's list first.
        onDismissRequest = {
            sounds?.play(UiSound.BACK)
            // (947: the section's own list, or the page its row opens at once - from there B goes back to that row.)
            val root = door?.page
            when {
                openSubpage != root && openSubpage != null -> setSubpage(root)
                door != null && cameThrough == door.section -> leaveDoor(door)
                openSubpage != null && door == null -> setSubpage(null)
                else -> onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) { WithTestScale { // (26 Nov: QA only - this window provides its own density again; null in production -> as before)
        ImmersiveDialogWindow()
        SettingsWindowFlat()
        val ownView = androidx.compose.ui.platform.LocalView.current
        androidx.compose.runtime.SideEffect { windowView[0] = ownView }
        // Small screens (Retroid Pocket Classic and the like): the dialog fills
        // nearly the whole screen, the side list becomes a row of category pills
        // along the top, and paddings shrink — so every option stays reachable.
        androidx.compose.foundation.layout.BoxWithConstraints(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
        val compact = maxWidth < 640.dp || maxHeight < 440.dp
        val narrowHeader = maxWidth < 720.dp || narrowForText()
        // 947: on a low screen (Flip 2, 698x393) title, search and chips took half of it before the first setting: the search goes up beside the title.
        val searchInBar = !compact || (maxWidth >= 600.dp && !narrowForText())
        val windowW = maxWidth
        val winStyle = WindowLook.current()
        Box(
            Modifier
                .noteInput() // (845, D719)
                // 902: L1 / R1 the section before / after, from the page as well as from the list.
                .tabKeys(sectionsShown.size, sectionsShown.indexOf(listed), enabled = searchQuery.isBlank()) { turnTo(sectionsShown[it]) }
                // (839: a finger on the window ends the search for the controller's focus - for its first five seconds it kept pulling the
                // focus, and the side list with it, to the section you came from, also under a tap.)
                .pointerInput(Unit) { awaitPointerEventScope {
                    while (true) if (awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.any { it.pressed }) {
                        openFocused = true; settingsFinger = true
                        if (!windowHas[0]) runCatching { windowFocus.requestFocus() }
                    }
                } }
                // (851, D744, Flip 2: after a tap nothing had the focus, and the first ▼ went to "Home" at the top of the side list. The window
                // itself holds it then - the way of the R1 sheet, 832 - and the first D-pad press goes to the open page's first setting.)
                .onFocusChanged {
                    windowHas[0] = it.hasFocus; windowAlone[0] = it.isFocused
                    if (!it.hasFocus && settingsFinger) windowScope.launch { if (settingsFinger && !windowHas[0]) runCatching { windowFocus.requestFocus() } }
                }
                .onPreviewKeyEvent { e ->
                    if (!windowAlone[0] || e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown || e.nativeKeyEvent.keyCode !in NAV_KEYS) return@onPreviewKeyEvent false
                    windowView[0]?.let { v -> if (v.isInTouchMode) runCatching { v.requestFocusFromTouch() } }
                    settingsFinger = false
                    runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false) || runCatching { openFocus.requestFocus() }.isSuccess
                }
                // (852, D750: only while none of its controls has it. Before Android 13 B goes to "the focusable thing around" first, and this was one:
                // the first B put the light out and closed nothing.)
                .focusProperties { canFocus = !windowHas[0] || windowAlone[0] }
                .focusRequester(windowFocus).focusable()
                // (Update 261: a D-pad press before the page's entry has the focus goes to that entry, not the list's top.)
                .onPreviewKeyEvent { e ->
                    if (e.key != androidx.compose.ui.input.key.Key.Back) settingsFinger = false
                    if (!openFocused && e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown &&
                        e.key in setOf(androidx.compose.ui.input.key.Key.DirectionUp, androidx.compose.ui.input.key.Key.DirectionDown,
                            androidx.compose.ui.input.key.Key.DirectionLeft, androidx.compose.ui.input.key.Key.DirectionRight)
                    ) {
                        if (searchQuery.isBlank() || !runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)) runCatching { openFocus.requestFocus() }
                        openFocused = true; true
                    } else false
                }
                .fillMaxWidth(if (compact) 0.98f else 0.94f)
                .fillMaxHeight(if (compact) 0.96f else 0.94f)
                // (Update 493: the frame follows the home layout when that's switched on — WindowLook; as before otherwise.)
                .windowFrame(winStyle, uiRounded(WindowLook.corner(winStyle, if (compact) 16.dp else 24.dp, compact, com.shelf.launcher.data.Features.pixelUi.value, WindowLook.layoutCorner())))
        ) { WindowColors(winStyle) {
            Column(Modifier.fillMaxSize()) {
                // Header: icon badge + title + subtitle, close button at the end.
                // (Update 144: one slim bar — the description on one line, everything centred — so the settings themselves
                // get the room; it used to take a third of the window on the Odin.)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (compact) 14.dp else 20.dp, vertical = if (compact) 8.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val doorSection = door // (947: its row's own name)
                    IconBadge(category.icon, size = if (compact) 32.dp else 38.dp)
                    Spacer(Modifier.width(if (compact) 10.dp else 14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            doorSection?.name ?: category.label,
                            color = ShelfTheme.colors.textPrimary,
                            fontSize = if (compact) 17.sp else 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        // (838: beside the search field on a narrow window the description had room for three words a line and lost its
                        // last ones - it shows where it has the room to show whole)
                        if (!compact && !narrowHeader) {
                            Text(
                                category.blurb,
                                color = ShelfTheme.textMuted,
                                fontSize = 12.sp,
                                lineHeight = 15.sp
                                // (Update 424, rule 11: the page's blurb wraps instead of ending in "…" — Home's "…where the games, n…"
                                // on the Thor needs three lines beside the search field. 838: no line cap - it always ends.)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    if (searchInBar) {
                        ShelfTextField(
                            searchQuery, { searchQuery = it }, "Search settings",
                            modifier = Modifier.width(settingsSearchWidth(windowW.value).dp), leadingIcon = Icons.Filled.Search
                        )
                        Spacer(Modifier.width(12.dp))
                    }
                    if (compact) KeyHints("L1 / R1" to "Section", modifier = Modifier.padding(end = 10.dp))
                    CloseButton(onDismiss)
                }
                if (!searchInBar) {
                    ShelfTextField(
                        searchQuery, { searchQuery = it }, "Search settings",
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp), leadingIcon = Icons.Filled.Search
                    )
                }

                HeaderDivider()

                Row(Modifier.fillMaxSize()) {
                    if (!compact) {
                        // Sidebar.
                        Column(Modifier.width(220.dp).fillMaxHeight()) {
                        // 902: the section you turned to with L1 / R1 comes into sight in the list.
                        val entryView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
                        LaunchedEffect(category) { androidx.compose.runtime.withFrameNanos { }; runCatching { entryView.bringIntoView() } }
                        SettingsLookAhead(margin = false) { Column(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .jumpKeys()
                                // (0.6.15, #120 Q47: ▶ goes to the page's first setting — it went to whichever card sat
                                // level with the sidebar entry, e.g. Video previews on Audio.)
                                .onPreviewKeyEvent { e ->
                                    if (e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown ||
                                        e.key != androidx.compose.ui.input.key.Key.DirectionRight) return@onPreviewKeyEvent false
                                    // (832: with a search the first result; nothing found = as the screen lies.)
                                    if (searchQuery.isNotBlank()) return@onPreviewKeyEvent runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }.getOrDefault(false)
                                    runCatching { paneFocus.requestFocus() }.isSuccess
                                }
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp)
                        ) {
                            sectionsShown.forEachIndexed { entryAt, entry -> androidx.compose.runtime.key(entry.label) {
                                // (Update 490, S1: a group's header above its first category — text only, never focused. When that
                                // category gets the focus its header is brought into view with it, so ▲ back to the top shows "Look".)
                                val groupTitle = settingsGroupOf(entry.label).takeIf { entryAt == 0 || it != settingsGroupOf(sectionsShown[entryAt - 1].label) }
                                val groupView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
                                val groupScope = androidx.compose.runtime.rememberCoroutineScope()
                                Column(Modifier.then(if (groupTitle != null) Modifier.bringIntoViewRequester(groupView) else Modifier)) {
                                groupTitle?.let { g -> SettingsGroupHeader(g, first = entry == CATEGORIES.first()) }
                                Box(
                                    (if (entry == listed) Modifier.focusRequester(openFocus).then(openFocusMod).bringIntoViewRequester(entryView) else Modifier)
                                        .then(if (groupTitle != null) Modifier.onFocusChanged { f ->
                                            if (f.hasFocus) groupScope.launch { kotlinx.coroutines.delay(120); runCatching { groupView.bringIntoView() } }
                                        } else Modifier)
                                ) {
                                    NavItem(entry, selected = entry == listed) { settingsMovedAt = android.os.SystemClock.uptimeMillis(); category = entry }
                                }
                                }
                                Spacer(Modifier.height(4.dp))
                            } }
                            // 900: the list's end - every setting there is, or the main ones (it stays in sight as the list grows over it).
                            val allView = remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
                            val allNow = com.shelf.launcher.data.Features.settingsAll.state.value
                            val allBefore = remember { mutableStateOf(allNow) }
                            LaunchedEffect(allNow) { if (allBefore.value != allNow) { allBefore.value = allNow; repeat(2) { androidx.compose.runtime.withFrameNanos { } }; runCatching { allView.bringIntoView() } } }
                            Box(Modifier.fillMaxWidth().padding(vertical = 8.dp).height(1.dp).background(inkTint(0.08f)))
                            AllSettingsRow(sectionsLeftOut, Modifier.bringIntoViewRequester(allView)) { toggleAll() }
                        } }
                        KeyHints("L1 / R1" to "Section", "L2 / R2" to "Jump", modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 10.dp))
                        }

                        if (VoltUi.on) VoltageLine(Modifier.fillMaxHeight(), vertical = true)
                        else Box(Modifier.fillMaxHeight().width(1.dp).background(inkTint(0.08f)))
                    }

                    // Content pane.
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (compact) {
                            // (Update 294: whole chips only, "+N ›" for the rest; the page you're on, or the chip with the
                            // D-pad's focus, always whole — WholeChipRow.)
                            // (Update 490, S1: the group of the page you're on, in front of the chips — compact screens have no sidebar.)
                            // (The chip with the D-pad's focus decides, so ◀ ▶ along the chips show the group they reach.)
                            var chipFocus by remember(category) { mutableStateOf(-1) }
                            Row(Modifier.fillMaxWidth().padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            settingsGroupOf((sectionsShown.getOrNull(chipFocus) ?: listed).label)?.let { g ->
                                Text(g, color = ShelfTheme.textMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.width(84.dp))
                            }
                            WholeChipRow(
                                sectionsShown.size + 1, sectionsShown.indexOf(listed),
                                Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 6.dp), spacing = 6.dp,
                                hintColor = ShelfTheme.textMuted
                            ) { ci ->
                                    // 900: the row's last chip: every setting there is, or the main ones.
                                    if (ci >= sectionsShown.size) { Chip(if (com.shelf.launcher.data.Features.settingsAll.state.value) SETTINGS_FEWER else SETTINGS_ALL, accent = false) { toggleAll() }; return@WholeChipRow }
                                    val entry = sectionsShown[ci]
                                    Box((if (entry == listed) Modifier.focusRequester(openFocus).then(openFocusMod) else Modifier)
                                        .onFocusChanged { f -> if (f.hasFocus) chipFocus = ci else if (chipFocus == ci) chipFocus = -1 }) {
                                        // Update 202: the compact chips get the update dot as a "•" after the name.
                                        val dot = entry.label == "Updates & downloads" && com.shelf.launcher.data.AppUpdates.hasNews()
                                        Chip(entry.label + (if (dot) " •" else ""), accent = entry == listed) { category = entry }
                                    }
                            }
                            }
                            ThinDivider()
                        }
                        // A fresh scroll position per category: sharing one kept
                        // the previous (long) page's position, so a new page
                        // opened scrolled down past its top.
                        val paneWeight = Modifier.weight(1f)
                        // Update 459 (owner, RP Classic: "the current category's content simply disappears and the next one
                        // appears"): the pages slide — the next category in from the right, the previous out to the left,
                        // back the other way (SettingsPageSlide).
                        SettingsPageSlide(category, CATEGORIES, paneWeight) { cat, isTarget ->
                        val paneScroll = androidx.compose.runtime.key(cat.label) { rememberScrollState() }
                        val leftOut = androidx.compose.runtime.key(cat.label) { rememberLeftOut() }
                        val paneScope = androidx.compose.runtime.rememberCoroutineScope()
                        SettingsLookAhead {
                        Column(
                            Modifier.fillMaxSize()
                                // (0.6.15: a group the sidebar's ▶ enters at its first setting.)
                                // (Update 459: only the page sliding in — the one sliding out takes no focus.)
                                .then(if (isTarget) Modifier.focusRequester(paneFocus).then(paneFocusMod) else Modifier)
                                .focusGroup()
                                // ▲ ▼ scroll text-only pages that have nothing to focus.
                                .dpadScroll(paneScroll)
                                .verticalScroll(paneScroll)
                                .then(if (compact) Modifier.padding(start = 12.dp, top = 2.dp, end = 12.dp, bottom = 12.dp) else Modifier.padding(20.dp))
                        ) {
                            if (pageIn) CompositionLocalProviderSection(cat.label) { androidx.compose.runtime.CompositionLocalProvider(LocalLeftOut provides leftOut, LocalSettingsPlace provides (cat.label to subpageMemory[cat.label])) {
                            if (isTarget && searchQuery.isNotBlank()) SettingsSearchResults(searchQuery, appearance.homeLayout) { picked ->
                                // (863, D763: an option of another layout: to that layout, where it can be switched on.)
                                val other = SettingsIndex.layoutOf(picked)?.takeIf { it != appearance.homeLayout }
                                val hit = if (other == null) picked else SettingsIndex.E(other.label, "Home", "Layout & presets", null, null).also { presetsBrowse = other }
                                // Straight to it: its section, its sub-page, its group opened.
                                searchQuery = ""
                                subpageMemory[hit.section] = hit.subpage
                                hit.foldKey?.let { openFold(it) }
                                // (Update 148: and scrolled to the setting itself, lit for a moment.)
                                SettingsJump.pending = hit.label
                                val target = CATEGORIES.firstOrNull { it.label == hit.section }
                                if (target != null) {
                                    if (target == category) { currentSection = target.label; setSubpage(hit.subpage) }
                                    category = target
                                }
                            } else {
                            // 947: a section behind a row: its name with ‹, as on a sub-page (a page of its own has that already).
                            SettingsLevel.doorOf(cat.label)?.let { d -> if (subpageMemory[cat.label] == null) PageBackRow(d.name) { leaveDoor(d) } }
                            when (cat.label) {
                                "Home" -> HomeContent(currentTheme, onSelectTheme, appearance, onAppearanceChange)
                                "Game look" -> GameLookContent(appearance, onAppearanceChange)
                                "Theme" -> Column {
                                    ThemeContent(
                                        currentTheme, onSelectTheme, screensaver, onScreensaverChange, onPreviewScreensaver,
                                        appearance, onAppearanceChange, hasSecondScreen
                                    )
                                    DoorRows("Theme") { openDoor(it) }
                                }
                                "Screensaver" -> Column {
                                    ScreensaverCard(screensaver, onScreensaverChange, onPreviewScreensaver)
                                    // (0.6.15: "Lights off with the screensaver" is under Theme › Controller lights, with the other light settings.)
                                }
                                "Achievements" -> Column {
                                AchievementsContent(
                                    raState == RaConnectionState.ON, raUsername, onOpenRetroAchievements,
                                    // (827: the two achievement settings that belong to another page - a way there, not a copy)
                                    { section, subpage, label ->
                                        val target = CATEGORIES.first { it.label == section }
                                        subpageMemory[section] = subpage
                                        SettingsJump.pending = label
                                        category = target
                                    },
                                    badgeMode, badgeNextToTitle, onSetBadgeMode, onToggleBadgePlacement,
                                    appearance, onAppearanceChange,
                                    isMatchingAchievements, onAutoMatchAchievements, onRehashAchievements
                                )
                                // (947: with the list of the achievement pages only - it stood under each of the five.)
                                if (subpageMemory[cat.label] == null) FormGap(8f)
                                if (subpageMemory[cat.label] == null) FoldGroup("Volt Museum", summary = "Walk past every game you mastered", key = "ach_museum") { MuseumSettings() }
                                }
                                "Profile" -> Column {
                                    // The profile has nothing to select, so ▼ used to jump
                                    // straight to Close. This invisible stop takes the
                                    // D-pad and scrolls the page instead (see scrollStop).
                                    ScrollStop(paneScroll)
                                    ProfileContent(
                                        raState == RaConnectionState.ON, raProfile, raProfileStats, raCompletion, raRecent,
                                        onOpenGame = onOpenRaGame
                                    )
                                    if (raState == RaConnectionState.ON) RaWeeklyCard(onOpenRaGame)
                                    if (raState == RaConnectionState.ON) RaFriendsCard()
                                    Spacer(Modifier.height(12.dp))
                                    RecapsCard(onOpenYearRecap)
                                }
                                "Categories" -> CategoriesContent(
                                    appearance, onAppearanceChange, categories, onMoveCategory, onToggleCategoryHidden, onResetCategories,
                                    userCollections, onRenameCollection, onDeleteCollection
                                )
                                "Library" -> Column {
                                    // Sub-groups that fold open (the page used to be one long run of cards).
                                    FoldGroup("Your games", summary = "ROMs, Steam, apps, shortcuts", key = "lib_games", startOpen = true) {
                                    LibraryContent(
                                    onOpenRomLibrary, onOpenSteamGames, onOpenShortcuts,
                                    libraryApps, onOpenAppsLibrary, onAppsAlwaysUseIcons
                                )
                                    }
                                DoorRows("Library") { openDoor(it) }
                                // (827: after the folders and apps - it stood above them, first thing on the page.)
                                FoldGroup("Smart Continue & Living Library", summary = "What you play most and what's unfinished, marks on covers", key = "lib_living") { LivingLibrarySettings() }
                                FoldGroup("What should I play? (Volt IQ)", summary = "Picks for the time and battery you have", key = "lib_iq") { VoltIqSettings() }
                                FoldGroup("Duplicates & regions", summary = "The same game twice, and which region shows", key = "lib_regions") {
                                RegionDuplicatesCard(appearance, onAppearanceChange)
                                }
                                FoldGroup("Running games & quick resume", summary = "Games still open, and going back to them", key = "lib_running") {
                                QuickResumeRow(appearance, onAppearanceChange)
                                RunningGamesCard()
                                }
                                FoldGroup("Import from other frontends", summary = "ES-DE, Pegasus, Daijisho", key = "lib_import") {
                                FrontendImportCard(games, listOf(romRoot).filter { it.isNotBlank() } + games.mapNotNull { g -> g.romPath?.substringBeforeLast("/")?.substringBeforeLast("/") }.distinct().take(12))
                                }
                                FoldGroup("ES-DE artwork", summary = "Covers, screenshots, clips ES-DE downloaded (read only)", key = "lib_esde") {
                                EsdeMediaCard()
                                }
                                FoldGroup("Screenshots", summary = "Your own pictures of your games", key = "lib_shots") {
                                ScreenshotSettings(appearance, onAppearanceChange)
                                }
                                FoldGroup("Save Vault", summary = "How it looks, which saves it shows", key = "lib_vault") {
                                SaveVaultCard()
                                }
                                FoldGroup("Sorting & category order", summary = appearance.sortMode.label, key = "lib_sort") {
                                MutedNote("Which categories there are, their order, collections and the one Voltcap starts in: Settings › Categories.")
                                Spacer(Modifier.height(12.dp))
                                ShelfCard {
                                    SectionLabel("Sort games by")
                                    MutedNote("Games without the information (no score yet, no achievements…) go last, A–Z. Recently played and Most played keep their own order. You can also sort each category on its own from the sort button above the games.")
                                    Spacer(Modifier.height(8.dp))
                                    ToggleChips(
                                        com.shelf.launcher.data.SortMode.values().toList(),
                                        setOf(appearance.sortMode),
                                        label = { it.label }
                                    ) { picked ->
                                        val mode = (picked - appearance.sortMode).firstOrNull() ?: appearance.sortMode
                                        onAppearanceChange(appearance.copy(sortMode = mode))
                                    }
                                    // 0.6.15: Metacritic scores from a file you load.
                                    Spacer(Modifier.height(8.dp))
                                    MetacriticFileRow()
                                }
                                }
                                }
                                "Accounts" -> Column {
                                    AccountsContent(
                                        steamGridDbState, raState, raUsername, tgdbConnected, screenScraperConnected,
                                        igdbConnected, onOpenSteamGridDb, onOpenRetroAchievements, onOpenTgdb,
                                        onOpenScreenScraper, onOpenIgdb, rawgConnected, onOpenRawg
                                    )
                                    FormGap(8f)
                                    FoldGroup("Discord", summary = "What you play, on your profile", key = "acc_discord") { DiscordCard(appearance, onAppearanceChange) }
                                    FoldGroup("Spotify", summary = "Your playlists and the player", key = "acc_spotify") { SpotifySettingsCard() }
                                    FoldGroup("Steam", summary = "Your Steam achievements", key = "acc_steam") { SteamAccountCard() }
                                    val rommOn = LocalContext.current.let { c -> remember { com.shelf.launcher.data.RommCredentialsStore(c).load() != null } }
                                    if (settingShows("RomM", more = !rommOn)) FoldGroup("RomM", summary = "Games from your own server", key = "acc_romm") { RommSettingsCard() }
                                }
                                "Emulators" -> Column {
                                    FoldGroup("Emulators", key = "emu_list", startOpen = true) { EmulatorsContent(onOpenEmulators) }
                                    FoldGroup("BIOS Manager", summary = "Finds, checks and tidies your BIOS files", key = "emu_bios") { BiosManagerCard(libraryPlatforms, romRoot) }
                                }
                                "Sync" -> Column { CloudSyncContent(); DoorRows("Sync") { openDoor(it) } }
                                "Screens" -> Column {
                                    ScreensSettingsContent(
                                        appearance = appearance,
                                        onAppearanceChange = onAppearanceChange,
                                        games = games,
                                        version = screenLayoutsVersion,
                                        onChanged = onScreenLayoutsChanged
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    SecondScreenExtras(appearance, onAppearanceChange, hasSecondScreen)
                                    // Update 188.
                                    if (hasSecondScreen) {
                                        // D3 (update 485): its own brightness, apart from the main screen's.
                                        Spacer(Modifier.height(12.dp))
                                        ShelfCard { SecondBrightnessChoice() }
                                        Spacer(Modifier.height(12.dp))
                                        FoldGroup("Dim the screens", summary = "When nobody uses them: both together, or only the second one", key = "second_dim") { ShelfCard { SecondDimSettings() } }
                                    }
                                }
                                "Stats" -> Column {
                                    CalendarCard { CalendarDoor.ask = true } // (930)
                                    Spacer(Modifier.height(12.dp))
                                    RecapsCard(onOpenYearRecap)
                                    Spacer(Modifier.height(12.dp))
                                    StatsContent(
                                        games, playtime, raCompletion,
                                        weeklyRecap = appearance.weeklyRecap,
                                        onWeeklyRecap = { onAppearanceChange(appearance.copy(weeklyRecap = it)) },
                                        statuses = if (appearance.playStatus) playStatuses else emptyMap()
                                    )
                                }
                                "Permissions" -> PermissionsSetup(showAll = true)
                                // (0.6.15: their notification switches are under Device › Notifications only.)
                                "Overlay" -> Column {
                                    PerfSettingsCard()
                                    // (827: from Device - it opens over a running game, like the rest of this page.)
                                    Spacer(Modifier.height(10.dp))
                                    SwitchRow(
                                        Icons.Filled.Menu, "In-game Quick menu",
                                        "Achievements and saved Bluetooth headsets / controllers over a running game: a Quick Settings tile (\"Voltcap quick menu\") and a button in the in-game panel.",
                                        com.shelf.launcher.data.Features.quickMenuInGame.state.value, { com.shelf.launcher.data.Features.quickMenuInGame.value = it }
                                    )
                                }
                                "Device" -> Column {
                                    // (827: from Screens)
                                    FoldGroup("Home app", summary = "Voltcap as Android's home screen", key = "home_screens") { HomeLauncherCard() }
                                    FoldGroup("This device", summary = "Model, Android, connected controllers, vendor profile", key = "dev_info") { DeviceInfoContent(paneScroll) }
                                    // Update 187.
                                    FoldGroup("Battery saver", summary = "Voltcap rests at low battery and while you play", key = "dev_saver") { ShelfCard { BatterySaverSettings() } }
                                    FoldGroup("Battery watcher", summary = "How much battery Voltcap uses, and what to change", key = "dev_battery") { BatteryWatchCard() }
                                    FoldGroup("Works on this device", summary = "Which effects and features this handheld can run", key = "dev_compat") { DeviceCompatCard() }
                                    FoldGroup("Gesture hint", summary = "The white navigation pill", key = "dev_gesture") { GestureHintCard() }
                                    // 0.6.15.
                                    FoldGroup("Screen rate", summary = "Voltcap at the screen's fastest refresh rate", key = "dev_rate") { ScreenRateCard() }
                                    FoldGroup("Quick Settings tiles", summary = "Voltcap's tiles in Android's pull-down menu", key = "dev_tiles") { QsTilesCard() }
                                    FoldGroup("Notifications", summary = "Overlays, volume mixer", key = "dev_notes") { NotificationSettings() }
                                    // (0.6.15: "Pause music when closed / when locking" moved to Audio › Background music.)
                                    // (0.6.17: "Restart Voltcap" moved to Diagnostics.)
                                }
                                "Diagnostics" -> Column {
                                    val diagCtx = androidx.compose.ui.platform.LocalContext.current
                                    val emuPlatforms = remember { com.shelf.launcher.data.EmulatorSettingsStore(diagCtx).loadAll().keys }
                                    DiagnosticsContent(games, emuPlatforms)
                                    // 0.6.17: from Device, so everything for "something's wrong" is on one page.
                                    Spacer(Modifier.height(10.dp))
                                    ActionCard(
                                        Icons.Filled.RestartAlt, "Restart Voltcap",
                                        "Closes the app and opens it again, so every setting is read afresh.",
                                        { com.shelf.launcher.data.Backup.restart(diagCtx) }
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    CrashReportsCard()
                                    Spacer(Modifier.height(12.dp))
                                    PerfRecordCard()
                                }
                                "Backup" -> BackupContent(onRunSetup)
                                "Updates & downloads" -> UpdatesContent()
                                "Music & sound" -> SoundsContent(appearance, currentTheme, onAppearanceChange)
                                "Controls" -> Column {
                                    ControlsContent(appearance, onAppearanceChange)
                                    // (827: a page like the section's others - it was a group that stood under every one of them.)
                                    CollapsibleSection("Phone remote") { WebRemoteCard() }
                                }
                                "Metadata" -> {
                                    MetadataContent(
                                        artSource, metadataSource, scrapeDone, scrapeTotal, isMatchingAchievements,
                                        onSelectArtSource, onSelectMetadataSource,
                                        onScrapeMissing, onRescrapeAll, onCancelScrape, onAutoMatchAchievements, onRehashAchievements,
                                        metadataScrapeDone, metadataScrapeTotal, savedDetailsCount,
                                        onScrapeMetadata, onCancelMetadataScrape, onClearMetadata,
                                        onRefreshAllMetadata, scrapeOptions, onScrapeOptionsChange, rawgConnected
                                    )
                                    CollapsibleSection("Saved on this device") {
                                    SavedArtCard(
                                        artStorage, artStorageUsedBytes, artStorageMissing, artSaveDone, artSaveTotal,
                                        onSaveAllArt, onCancelArtSave, onClearSavedArt, onArtStorageChange,
                                        onClearMetadata, onClearAchievementData
                                    )
                                    }
                                }
                            }
                            }
                            // 900: what this page leaves out, by name; a press shows it, from the page's top.
                            if (searchQuery.isBlank() && leftOut.isNotEmpty()) LeftOutRow(leftOut) {
                                val sub = subpageMemory[cat.label]
                                runCatching { paneFocus.requestFocus(androidx.compose.ui.focus.FocusDirection.Enter) }
                                SettingsLevel.open(cat.label, sub)
                                paneScope.launch { paneScroll.scrollTo(0) }
                            }
                            } }
                        }
                        }
                        }
                        // (Update 144: no Close button floating under the settings any more — ✕ at the top and B close.)
                    }
                }
            }
        } }
        }
    } }
}

// ---- Category bodies ----

@Composable
private fun HomeContent(
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("HomeContent")
    // Update 133: "Only for this layout" — what you change here can be kept for the layout on screen only.
    LayoutOnlyCard(appearance, onAppearanceChange)
    // Moving things by hand: one place to find it (it used to sit only under Music player and the home Options menu).
    // (947: with the few settings its row opens Edit Home itself - the page in between only held that button and its keys.)
    if (fewWords() && subpageMemory[LocalSettingsSection.current ?: currentSection] == null)
        PageRow(EDIT_HOME, SettingsHints.of(EDIT_HOME), takesFocus = { false }) { HomeEditState.open() }
    else CollapsibleSection("Move & resize (Edit Home)") {
        ShelfCard {
            // (928: a paragraph of ten lines stood here.)
            MutedNote(
                "Everything on the home screen can sit somewhere else: music player, shortcuts, names, clock, cards, the games themselves. " +
                    "Tap a part, drag it, and pull its corner to make it bigger or smaller. + Add brings more parts, news and achievements too."
            )
            Spacer(Modifier.height(6.dp))
            KeyHints(
                "D-pad" to "Move", "L1 / R1" to "Next part", "L2 / R2" to "Size", "X" to "Put it back", "Y" to "Undo",
                "R3" to "Art position", "A / B" to "Done"
            )
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                Chip("Edit Home…") { HomeEditState.open() }
                Chip("Put everything back", accent = false) { HomeWidgets.resetAll() }
            }
            Spacer(Modifier.height(6.dp))
            MutedNote("Also on the home screen: Options menu › Edit Home. Moving the round shortcuts: Settings › Home › Round shortcuts.")
        }
    }
    CollapsibleSection("Layout & presets") {
        PresetsCard(appearance, currentTheme, onAppearanceChange, onSelectTheme)
    }
    CollapsibleSection("Layout options") {
        LayoutOptionsCard(appearance, onAppearanceChange)
    }
    // Everything about the round shortcut buttons in one place (they used to be spread over Layout options,
    // Move & resize and each style layout's options).
    CollapsibleSection("Round shortcuts") {
        RoundShortcutsContent(appearance, onAppearanceChange)
    }
    // Everything about the name line, in one place.
    CollapsibleSection("Name & logo") {
        NameAndCategoryContent(appearance, onAppearanceChange)
    }
    CollapsibleSection("Next to the row") {
        FoldGroup("Game header", summary = "Title, stat boxes, Play — parts, size, place", key = "home_header", startOpen = true) {
            ShelfCard { HomeHeaderSettings() }
        }
        Spacer(Modifier.height(10.dp))
        RowInfoContent(appearance, onAppearanceChange)
        Spacer(Modifier.height(10.dp))
        FoldGroup("Game details per view", summary = "Developer, genre, release date, publisher, description", key = "game_facts") {
            GameFactsSettings()
        }
    }
    CollapsibleSection("Extras on the home screen") {
        HomeExtrasCard(appearance, onAppearanceChange)
    }
    // Everything about the home screen's music player in one place (it used to be under Music & sound).
    CollapsibleSection("Music player") {
        MusicPlayerAppearance(appearance, onAppearanceChange)
        if (!currentTheme.motif.reactive) {
            Spacer(Modifier.height(8.dp))
            MutedNote("The music themes (Settings › Theme › Themes & colours) have their own player, equalizer and lyric placement: pick one to see their options.")
        }
    }
    CollapsibleSection("Details window") {
        ShelfCard {
            SectionLabel("What the details window shows")
            MutedNote("Pick what appears when you press A on a game. The game's options are the cog in its top-right corner.")
            Spacer(Modifier.height(8.dp))
            ToggleChips(
                com.shelf.launcher.data.DetailsSection.values().toList(),
                appearance.detailsSections,
                label = { it.label }
            ) { onAppearanceChange(appearance.copy(detailsSections = it)) }
        }
        Spacer(Modifier.height(12.dp))
        ShelfCard {
            SectionLabel("Background")
            MutedNote("What sits behind the details. If a game doesn't have it, colours from its art are draped over the window instead.")
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                com.shelf.launcher.data.DetailsBackdrop.values().filter { it != com.shelf.launcher.data.DetailsBackdrop.BLURRED_HERO }.forEach { b ->
                    Chip(b.label, accent = appearance.detailsBackdrop == b) {
                        onAppearanceChange(appearance.copy(detailsBackdrop = b))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        ShelfCard { GamePopupSettings() }
        Spacer(Modifier.height(12.dp))
        FoldGroup("Game details", summary = "Add missing info", key = "home_details") {
            SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Offer to add missing info",
                    subtitle = "When a game's details window is missing something (video, score, time to beat, " +
                        "artwork…), an \"Add missing\" button there fetches it.",
                    checked = appearance.offerMissing,
                    onChange = { onAppearanceChange(appearance.copy(offerMissing = it)) },
                    modifier = m
                )
            }
            }
        }
    }
    CollapsibleSection("Animations") {
            // Update 480 (B4): one level for every transition — popups, Settings, R1, categories, drawer, profile picker, Details,
            // More / Less, dialogs (MotionLevel.kt). Each keeps its own design; only how much time it takes changes.
            ShelfCard {
                val F = com.shelf.launcher.data.Features
                RowChoice("Motion", com.shelf.launcher.data.Features.Motion.values(), F.motion.state.value, { it.label }) { F.motion.value = it }
                MutedNote(
                    when (F.motion.state.value) {
                        com.shelf.launcher.data.Features.Motion.OFF -> "Windows, menus and pages appear at once. Long names still slide so you can read them; the layouts' own scenes keep moving."
                        com.shelf.launcher.data.Features.Motion.SUBTLE -> "The same animations, quicker and calmer."
                        com.shelf.launcher.data.Features.Motion.NORMAL -> "Every animation as designed."
                        com.shelf.launcher.data.Features.Motion.EXPRESSIVE -> "The same animations with more time to play out."
                    } + " Android's \"Remove animations\" always turns them off."
                )
            }
            Spacer(Modifier.height(8.dp))
MoreSettings("Moving between games") {
            // Update 137: moving between games, first and in one place (the wide place's change used to just appear).
            ShelfCard {
                SectionLabel("Moving between games")
                // Update 141: how fast the games slide along (rows and carousels).
                val glide = com.shelf.launcher.data.Features.rowGlide.state.value
                ChipFlow {
                    com.shelf.launcher.data.Features.RowGlide.values().forEach { v ->
                        Chip("Slide: " + v.label, accent = glide == v) { com.shelf.launcher.data.Features.rowGlide.value = v }
                    }
                }
                FormGap(4f)
                MutedNote("How the games slide along when you move, in the rows and the carousels. Quick was the old one (so fast the next game seemed to just appear).")
                Spacer(Modifier.height(6.dp))
                MutedNote("Wide capsules, the game you're on at the left: Slides in moves the row along and widens the next game where it stands (nothing disappears); Fades in and Just appears keep one fixed wide place that the next game replaces.")
                FormGap(8f)
                val swap = com.shelf.launcher.data.Features.capsuleSwap.state.value
                ChipFlow {
                    com.shelf.launcher.data.Features.CapsuleSwap.values().forEach { v ->
                        Chip(v.label, accent = swap == v) { com.shelf.launcher.data.Features.capsuleSwap.value = v }
                    }
                }
                Spacer(Modifier.height(6.dp))
                MotionPrefs.observe()
                val lay = appearance.homeLayout
                val pop = (MotionPrefs.pop(lay) * 100).toInt()
                PercentSlider("How far the game you're on stands out (this layout)", pop, { MotionPrefs.setOverride(lay, "pop", it.toString()) }, max = 300, live = true)
                if (pop == 0) MutedNote("At 0 % the game you're on doesn't grow at all when you move onto it.")
            }
            Spacer(Modifier.height(8.dp))
}

            SettingsGrid {
            // Update 151: the case opens, the cartridge or disc is thrown in (LaunchThrow.kt).
            // (Update 295: one choice — the plug-in by default, the cover rising as the alternative; the separate
            // "Launch animation" switch is folded in here.)
            item { m ->
                Box(m) { ShelfCard {
                    val F = com.shelf.launcher.data.Features
                    RowChoice("Starting a game", com.shelf.launcher.data.Features.LaunchThrow.values(), F.launchThrow.state.value, { it.label }) { F.launchThrow.value = it }
                    MutedNote(
                        when (F.launchThrow.state.value) {
                            com.shelf.launcher.data.Features.LaunchThrow.THROW -> "The game's media goes in: a case opens and its disc or cartridge comes out, a cartridge slots in under the screen, a disc drops into a tray. With covers and capsules, its cartridge or disc is pulled out from behind the picture first. Where that can't play (a full-screen picture), the cover rises instead. Under a second."
                            com.shelf.launcher.data.Features.LaunchThrow.COVER -> "The cover rises, light runs round its edge and it flares — then straight into the game (under a second)."
                            else -> "Straight into the game."
                        }
                    )
                } }
            }
            more("New game arrival") { m ->
                SwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "New game arrival",
                    subtitle = "When a scan finds a new game, its cover drops into a glowing capsule at the top of the home screen for a few seconds (several at once: they stack).",
                    checked = appearance.arrivalAnim,
                    onChange = { onAppearanceChange(appearance.copy(arrivalAnim = it)) },
                    modifier = m
                )
            }
            more("Details window grows out of the game") { m ->
                SwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Details window grows out of the game",
                    subtitle = "A opens the details window from the card you're on, springing up to full size (off: it just fades in).",
                    checked = appearance.popupZoom,
                    onChange = { onAppearanceChange(appearance.copy(popupZoom = it)) },
                    modifier = m
                )
            }
            item { m ->
                Box(m) { ShelfCard {
                    RowChoice("Startup intro", com.shelf.launcher.data.IntroStyle.values(), appearance.introStyle, { it.label }) {
                        onAppearanceChange(appearance.copy(introStyle = it))
                    }
                    MutedNote("The Voltcap logo drawn in light, with its own sound, when the app starts. Full is about 2.6 seconds, Short under one. Any button skips it.")
                    var previewIntro by remember { mutableStateOf(false) }
                    Spacer(Modifier.height(6.dp))
                    Chip("Preview", accent = false) { previewIntro = true }
                    if (previewIntro) {
                        IntroPreviewDialog(
                            style = appearance.introStyle.takeIf { it != com.shelf.launcher.data.IntroStyle.OFF }
                                ?: com.shelf.launcher.data.IntroStyle.FULL,
                            onDone = { previewIntro = false }
                        )
                    }
                } }
            }
            // Update 332: what a fresh start shows — "Who's playing?" (profiles) and the games rolling in.
            item { m ->
                Box(m) { ShelfCard {
                    val F = com.shelf.launcher.data.Features
                    RowChoice("Start-up", com.shelf.launcher.data.Features.StartupMode.values(), F.startupMode.state.value, { it.label }) { F.startupMode.value = it }
                    MutedNote("Only when Voltcap starts (or the device does) — never when you come back from a game. Who's playing? sets the profile: its favorites, Continue playing, play time and RetroAchievements account.")
                    Spacer(Modifier.height(6.dp))
                    SwitchRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = "Games roll in",
                        subtitle = "After Who's playing?, the games slide into your layout one after another.",
                        checked = F.rolloutOn.state.value,
                        onChange = { F.rolloutOn.value = it }
                    )
                    FormGap(8f)
                    if (F.rolloutOn.state.value) RowChoice("Speed", com.shelf.launcher.data.Features.RolloutSpeed.values(), F.rolloutSpeed.state.value, { it.label }) { F.rolloutSpeed.value = it }
                    Spacer(Modifier.height(6.dp))
                    Chip("Who's playing? now", accent = false) { ProfilePicker.request = true }
                    MoreSettings("Who's playing? look") {
                    // v0.6.67: its look (ProfileLooks.kt) — a small picture of each, and a full-screen preview where L1 / R1 change it.
                    Spacer(Modifier.height(10.dp))
                    ChoiceLabel("Who's playing? look", bottom = 6.dp)
                    PickerLookThumbs()
                    Spacer(Modifier.height(8.dp))
                    Chip("Preview the looks", accent = false) { ProfilePicker.preview = true }
                    MutedNote("The preview uses your profiles; picking one there only closes it. Each profile's own colour: Edit (Ⓨ) on Who's playing?.")
                    }
                } }
            }
            more("The wide capsule opening") { m -> Box(m) { ShelfCard { CapsuleRevealChoice() } } }
            more("Moving discs and cartridges") { m -> Box(m) { ShelfCard { MediaMotionChoice() } } }
            // Update 109 / 112: how things come in — everywhere (and each layout its own, below), each with a preview.
            more("Pages and categories") { m ->
                Box(m) { ShelfCard {
                    val F = com.shelf.launcher.data.Features
                    val cur = if (!F.animPageSlide.state.value) com.shelf.launcher.data.Features.PageAnim.NONE else F.pageAnim.state.value
                    RowChoice("Pages and categories (everywhere)", com.shelf.launcher.data.Features.PageAnim.values(), cur, { it.label }) { F.animPageSlide.value = true; F.pageAnim.value = it }
                    MutedNote("A new page or category: it slides in from the side you went to, fades over, or just changes.")
                    Spacer(Modifier.height(6.dp))
                    PageSlidePreview(cur)
                } }
            }
            more("The game's info") { m ->
                Box(m) { ShelfCard {
                    val F = com.shelf.launcher.data.Features
                    val cur = if (!F.animRiseIn.state.value) com.shelf.launcher.data.Features.InfoAnim.NONE else F.infoAnim.state.value
                    RowChoice("The game's info (everywhere)", com.shelf.launcher.data.Features.InfoAnim.values(), cur, { it.label }) { F.animRiseIn.value = true; F.infoAnim.value = it }
                    MutedNote("When you move to another game: its name, info and panels rise softly into place, fade in, or just appear.")
                    Spacer(Modifier.height(6.dp))
                    RiseInPreview(cur)
                } }
            }
            // Update 507: the layouts' own popup windows, apart from the game's info above.
            more("Popup windows") { m ->
                Box(m) { ShelfCard {
                    val F = com.shelf.launcher.data.Features
                    RowChoice("Popup windows", com.shelf.launcher.data.Features.PopupAnim.values(), F.popupAnim.state.value, { it.label }) { F.popupAnim.value = it }
                    MutedNote("A layout's own game window: it opens and closes with its layout's own motion (the case comes forward, the disc slides out…), or instantly. Motion Off and Android's Remove animations always make it instant.")
                } }
            }
            more("How far the game you're on stands out") { m ->
                Box(m) { ShelfCard {
                    val F = com.shelf.launcher.data.Features
                    PercentSlider("How far the game you're on stands out", F.focusPop.state.value, { F.focusPop.value = (it / 10) * 10 }, min = 0, max = 300, valueText = { "$it %" })
                    MutedNote("100 % is each layout's own lift. Higher: it grows further out of the row (wide capsules too, evenly from their middle); 0: it stays level with the others.")
                    Spacer(Modifier.height(6.dp))
                    StandOutPreview(F.focusPop.state.value / 100f)
                } }
            }
            more("Only the game you're on spins") { m ->
                SwitchRow(
                    Icons.Filled.AutoAwesome, "Only the game you're on spins",
                    "Spinning, bobbing and hopping discs, cartridges and cases: only the game you're on (off: every game on screen).",
                    com.shelf.launcher.data.Features.motionFocusedOnly.state.value, { com.shelf.launcher.data.Features.motionFocusedOnly.value = it },
                    modifier = m
                )
            }
            more("Each layout its own") { m -> Box(m) { ShelfCard {
                SectionLabel("Each layout its own")
                MutedNote("Everything here is the general choice. A layout's own animations (the game's picture coming in, its info, pages, how far the game you're on stands out) are in Home › Layout options, under that layout's other options.")
            } } }
            more("Pictures fade over each other") { m ->
                Box(m) { ShelfCard {
                    SwitchRow(
                        Icons.Filled.AutoAwesome, "Pictures fade over each other",
                        "The next game's picture fades in over the last one, so there's never a flash of black (off: it replaces it at once).",
                        com.shelf.launcher.data.Features.animHeldPictures.state.value, { com.shelf.launcher.data.Features.animHeldPictures.value = it }
                    )
                    Spacer(Modifier.height(6.dp))
                    PicturesPreview(com.shelf.launcher.data.Features.animHeldPictures.state.value)
                } }
            }
            }
    }
}

/** Settings › Game look: how every game is drawn, in every home layout. */
@Composable
private fun GameLookContent(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("GameLookContent")
    CollapsibleSection("Covers, cases & discs") {
        GameMediaCard(appearance, onChange)
    }
    // Update 131: your cartridge, spine and disc-console packs, downloaded (data/Packs.kt).
    CollapsibleSection("Extra art packs") {
        PacksCard()
    }
    CollapsibleSection("Cards") {
        CardShapeCard(appearance, onChange)
    }
    CollapsibleSection("Frames & mastered games") {
        FoldGroup("Frame & shimmer", summary = "The frame round the game you're on", key = "cards_frame", startOpen = true) {
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Coloured frame",
                    subtitle = "The accent-coloured frame around the game you're on, in every home layout. The glow is Game look › Cards › Effect.",
                    checked = appearance.focusBorder,
                    onChange = { onChange(appearance.copy(focusBorder = it)) },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Shimmer on mastered games",
                    subtitle = "The light running along the golden border of mastered games.",
                    checked = appearance.masteredShimmer,
                    onChange = { onChange(appearance.copy(masteredShimmer = it)) },
                    modifier = m
                )
            }
        }
        }
        FoldGroup("Mastered games", summary = appearance.masteredStyle.label, key = "cards_mastered") {
        ShelfCard {
            SectionLabel("Mastered frame colour")
            ChipFlow {
                Chip("Gold / silver", accent = !appearance.masteredThemeColor) { onChange(appearance.copy(masteredThemeColor = false)) }
                Chip("Theme colour", accent = appearance.masteredThemeColor) { onChange(appearance.copy(masteredThemeColor = true)) }
            }
            Spacer(Modifier.height(12.dp))
            SectionLabel("Mastered games")
            com.shelf.launcher.data.MasteredStyle.values().forEach { style ->
                RadioLine(style.label, appearance.masteredStyle == style, style.blurb) {
                    onChange(appearance.copy(masteredStyle = style))
                }
            }
        }
        }
    }
    CollapsibleSection("Artwork") {
        FoldGroup("Animated artwork", summary = if (appearance.animatedArt) "On" else "Off", key = "art_animated", startOpen = true) {
            SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Gif,
                    title = "Animated artwork",
                    subtitle = "Covers, heroes and logos that are GIFs, animated WebPs or animated PNGs play instead of " +
                        "standing still - your own picks, or SteamGridDB's animated ones. Android 9 and newer. " +
                        "Uses a little more battery.",
                    checked = appearance.animatedArt,
                    onChange = { onChange(appearance.copy(animatedArt = it)) },
                    modifier = m
                )
            }
            // Update 148: every game's animated cover moving, or only the one you're on (lighter on small handhelds).
            if (appearance.animatedArt) item { m ->
                SwitchRow(
                    icon = Icons.Filled.Gif,
                    title = "Only the cover you're on animates",
                    subtitle = "On (default): a game's animated cover, banner or background plays only while you're on it — " +
                        "the other games show their plain cover (the animation's first frame), in every layout and on both " +
                        "screens. Off: every animated picture plays.",
                    checked = com.shelf.launcher.data.Features.animatedFocusOnly.state.value,
                    onChange = { com.shelf.launcher.data.Features.animatedFocusOnly.value = it },
                    modifier = m
                )
            }
            if (appearance.animatedArt) item { m ->
                SwitchRow(
                    icon = Icons.Filled.CloudDownload,
                    title = "Fetch animated art when scraping",
                    subtitle = "SteamGridDB's animated covers and heroes are used first, the still ones where a game has " +
                        "none. Applies to newly scraped games (or Re-scrape artwork). The artwork picker always lists both.",
                    checked = appearance.preferAnimatedArt,
                    onChange = { onChange(appearance.copy(preferAnimatedArt = it)) },
                    modifier = m
                )
            }
            }
        }
        FoldGroup("Artwork priority", summary = com.shelf.launcher.data.Features.artPriority.state.value.label, key = "art_priority") {
        ShelfCard {
            SectionLabel("Artwork priority")
            LongNote(
                "Which picture fills the background on the home screen, the hero carousel, the game popup and the " +
                    "second screen. A background you picked yourself (Artwork & details) always wins, and each game can " +
                    "have its own priority (Game settings › Look for this game)."
            )
            Spacer(Modifier.height(4.dp))
            val prio = com.shelf.launcher.data.Features.artPriority.state.value
            com.shelf.launcher.data.Features.ArtPriority.values().forEach { option ->
                RadioLine(option.label, prio == option, option.blurb) { com.shelf.launcher.data.Features.artPriority.value = option }
            }
            if (prio == com.shelf.launcher.data.Features.ArtPriority.SMART && !appearance.animatedArt) {
                Spacer(Modifier.height(4.dp))
                MutedNote("Animated heroes are skipped while Animated artwork is off (above).")
            }
            if (prio == com.shelf.launcher.data.Features.ArtPriority.SMART) {
                MutedNote("Games scraped before this update learn about their animated hero with Re-scrape artwork.")
            }
        }
        }
        FoldGroup("Sharpness", summary = "Smooth or crisp pictures", key = "art_sharp") {
            SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Upscale small backgrounds",
                    subtitle = "Low-resolution background art (old screenshots, small heroes) is blown up crisply " +
                        "instead of looking blurry. Big images are left alone.",
                    checked = appearance.sharpHeroes,
                    onChange = { onChange(appearance.copy(sharpHeroes = it)) },
                    modifier = m
                )
            }
            }
        }
    }
}

/** Settings › Theme: the theme and its colours, the background, the interface style, size and text, effects. */
@Composable
private fun ThemeContent(
    currentTheme: AppTheme,
    onSelectTheme: (AppTheme) -> Unit,
    screensaver: ScreensaverSettings,
    onScreensaverChange: (ScreensaverSettings) -> Unit,
    onPreviewScreensaver: () -> Unit,
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    hasSecondScreen: Boolean
) {
    val onChange = onAppearanceChange
    com.shelf.launcher.Breadcrumbs.mark("ThemeContent")
    val context = LocalContext.current
    val pickWallpaper = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            onChange(appearance.copy(wallpaperUri = uri.toString(), backgroundStyle = BackgroundStyle.WALLPAPER))
        }
    }

    CollapsibleSection("Themes & colours") {
        FoldGroup("Themes", summary = currentTheme.label, key = "theme_browser", startOpen = true) {
            ShelfCard {
                ColorsFollowRow(currentTheme)
                // (Update 490, display only: where the colours on screen come from now.)
                ColorOriginLine()
                Spacer(Modifier.height(10.dp))
                ThemeSwatches(currentTheme, onSelectTheme)
            }
        }
        // Colours, blur, dim and motion of this theme (and where artwork colours come from).
        FoldGroup("Colours & look", summary = "Colours, blur, dim, motion", key = "theme_look") {
            ThemeLookCard(currentTheme)
        }
        FoldGroup("Favorites & rotation", summary = "Themes that change by themselves", key = "theme_rotation") {
            ThemeRotationCard()
        }
        // Your own animated themes and music visualizers (a checked, size-capped text file each), and how to make one.
        CustomPacks.ensureLoaded(androidx.compose.ui.platform.LocalContext.current)
        FoldGroup("Your own themes & visualizers", summary = CustomPacks.summary(), key = "theme_custom_packs") {
            ShelfCard { CustomPacksCard() }
        }
        if (currentTheme.motif.reactive) {
            FoldGroup("Music theme: player, equalizer & lyrics", key = "theme_music", startOpen = true) {
                ShelfCard { NowPlayingThemeCard(appearance, onAppearanceChange) }
            }
        }
        // Extras for the theme in use (or picked as the animated scene).
        val sceneTheme = appearance.sceneTheme?.let { n -> AppTheme.values().firstOrNull { it.name == n } }
        if (currentTheme == AppTheme.RETRO_BOUNCE || sceneTheme == AppTheme.RETRO_BOUNCE) {
            Spacer(Modifier.height(10.dp))
            ShelfCard { RetroBounceSettings() }
        }
        if (currentTheme == AppTheme.LYRIC_CLOUD || sceneTheme == AppTheme.LYRIC_CLOUD) {
            Spacer(Modifier.height(10.dp))
            ShelfCard { LyricCloudSettings() }
        }
        val lyricTheme = listOf(currentTheme, sceneTheme).firstOrNull { it != null && it.motif.lyrics && it != AppTheme.LYRIC_CLOUD }
        if (lyricTheme != null) {
            Spacer(Modifier.height(10.dp))
            ShelfCard { LyricThemeSettings(lyricTheme) }
        }
        // Update 119: the Lyric cloud over the album cover too; the trophy themes' mastered-only switch.
        if (currentTheme == AppTheme.LYRIC_CLOUD || sceneTheme == AppTheme.LYRIC_CLOUD) {
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                Icons.Filled.Album, "Album cover behind the words",
                "The song's cover fills the screen, softened and dimmed. Off: the theme's own music scene.",
                com.shelf.launcher.data.Features.lyricCoverBg.state.value, { com.shelf.launcher.data.Features.lyricCoverBg.value = it }
            )
        }
        val trophyTheme = listOf(currentTheme, sceneTheme).firstOrNull { it == AppTheme.TROPHY_VAULT || it == AppTheme.BADGE_BOUNCE }
        if (trophyTheme != null) {
            Spacer(Modifier.height(10.dp))
            ShelfCard {
                SectionLabel(trophyTheme.label)
                MutedNote("Your games you mastered most recently, then your unlocked achievements — the last 30 days' and the ones in the lists of the games you played last.")
                Spacer(Modifier.height(6.dp))
                SwitchRow(
                    Icons.Filled.EmojiEvents, "Only mastered games",
                    "Just the games you mastered (and Steam games at 100 %), newest first.",
                    com.shelf.launcher.data.Features.trophyMasteredOnly.state.value, { com.shelf.launcher.data.Features.trophyMasteredOnly.value = it }
                )
            }
        }
    }
    // Update 24: the Volt look (VoltSettings.kt).
    CollapsibleSection("Interface style") { InterfaceStyleSettings() }
    CollapsibleSection("Background") {
        FoldGroup("Behind the dock", summary = appearance.backgroundStyle.label, key = "bg_dock", startOpen = true) {
            ShelfCard {
            ChoiceLabel("Behind the dock", bottom = 6.dp)
            ChipFlow {
                BackgroundStyle.values().forEach { style ->
                    Chip(style.label, accent = appearance.backgroundStyle == style) {
                        if (style == BackgroundStyle.WALLPAPER && appearance.wallpaperUri == null) {
                            pickWallpaper.launch(arrayOf("image/*", "video/*"))
                        } else {
                            onChange(appearance.copy(backgroundStyle = style))
                        }
                    }
                }
                if (appearance.backgroundStyle == BackgroundStyle.WALLPAPER) {
                    Chip("Choose another picture or video…", accent = false) { pickWallpaper.launch(arrayOf("image/*", "video/*")) }
                }
            }
            FormGap(4f)
            if (appearance.backgroundStyle == BackgroundStyle.WALLPAPER) {
                MutedNote(
                    "Your own picture - or something that moves: a GIF, an animated WebP or a short video (MP4, WebM), " +
                        "played muted and looping. It pauses whenever the home screen isn't in front, while the screen " +
                        "is off and after a few idle minutes."
                )
            }
            Spacer(Modifier.height(12.dp))
            DockBackingSettings()
            }
        }
        FoldGroup("Shade on the game's art", summary = com.shelf.launcher.data.Features.heroShade.state.value.label, key = "bg_shade", startOpen = true) {
            ShelfCard {
                LongNote(
                    "Whenever the game's art is the background (Game art, Blurred art, the art behind the Side menu, Spotlight and Icon bar). " +
                        "Console style is how a PS5-like home does it: darker from the left edge where the text is, along the top and the bottom, " +
                        "and slightly in the corners, so the middle of the picture shines and the text reads on any art."
                )
                Spacer(Modifier.height(8.dp))
                ChipFlow {
                    com.shelf.launcher.data.Features.HeroShade.values().forEach { m ->
                        Chip(m.label, accent = com.shelf.launcher.data.Features.heroShade.state.value == m) { com.shelf.launcher.data.Features.heroShade.value = m }
                    }
                }
                if (com.shelf.launcher.data.Features.heroShade.state.value != com.shelf.launcher.data.Features.HeroShade.OFF) {
                    Spacer(Modifier.height(8.dp))
                    PercentSlider(
                        "Strength", com.shelf.launcher.data.Features.heroShadeStrength.state.value,
                        { com.shelf.launcher.data.Features.heroShadeStrength.value = it }, min = 0, max = 100, live = true,
                        valueText = { "$it %" }
                    )
                }
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    Icons.Filled.Contrast, "Darken bright pictures",
                    "White and very light pictures are darkened a little, only as far as the names on them need. Dark pictures stay as they are.",
                    com.shelf.launcher.data.Features.brightArtShade.state.value, { com.shelf.launcher.data.Features.brightArtShade.value = it }
                )
                Spacer(Modifier.height(6.dp))
                MutedNote("For the full console feel, also try Motion & transitions › \"Quick fade + slow zoom\": the art drifts in slowly, like the PS5's.")
            }
        }
        // (0.6.17: one place for it — this used to set only the Voltcap row with covers, while each layout's own choice sat
        // in its Layout options. It shows and sets the layout on screen; "Use it in every layout" sets them all.)
        com.shelf.launcher.data.Features.heroFitByLayout.state.value
        val bgLayout = appearance.homeLayout
        val bgFit = com.shelf.launcher.data.HeroFitPlan.of(bgLayout, appearance.heroFit, appearance.cardArtType)
        FoldGroup("Background picture", summary = bgFit.label, key = "bg_picture") {
            ShelfCard {
                MutedNote("Colours, blur and dim are per theme: Theme › Theme look.")
                Spacer(Modifier.height(6.dp))
            ChoiceLabel("On ${bgLayout.label}", bottom = 6.dp)
            ChipFlow {
                com.shelf.launcher.data.HeroFit.values().forEach { fit ->
                    Chip(fit.label, accent = bgFit == fit) {
                        com.shelf.launcher.data.HeroFitPlan.put(bgLayout, fit)
                        if (bgLayout == com.shelf.launcher.data.HomeLayout.CLASSIC) onChange(appearance.copy(heroFit = fit))
                    }
                }
            }
            FormGap(4f)
            MutedNote("Fill the screen: top to bottom, the sides of wide art cut off. Whole picture: all of it across the top, a soft blurred copy fills the rest. This sets ${bgLayout.label}, the layout on screen.")
            Spacer(Modifier.height(4.dp))
            ChipFlow {
                Chip("Use it in every layout", accent = false) {
                    com.shelf.launcher.data.HeroFitPlan.putAll(bgFit)
                    onChange(appearance.copy(heroFit = bgFit))
                }
            }
            }
        }
        FoldGroup("Motion & transitions", summary = appearance.heroMotion.label, key = "bg_motion") {
            ShelfCard {
            ChoiceLabel("Background art motion", bottom = 6.dp)
            ChipFlow {
                com.shelf.launcher.data.HeroMotion.values().forEach { m ->
                    Chip(m.label, accent = appearance.heroMotion == m) { onChange(appearance.copy(heroMotion = m)) }
                }
            }
            Spacer(Modifier.height(8.dp))
            HeroMotionPreview(appearance.heroMotion)
            Spacer(Modifier.height(8.dp))
            ChoiceLabel("Transition speed", bottom = 6.dp)
            ChipFlow {
                com.shelf.launcher.data.Features.Speed.values().forEach { speed ->
                    Chip(speed.label, accent = com.shelf.launcher.data.Features.transitionSpeed.state.value == speed) {
                        com.shelf.launcher.data.Features.transitionSpeed.value = speed
                    }
                }
            }
            if (appearance.heroMotion == com.shelf.launcher.data.HeroMotion.QUICK_ZOOM || appearance.heroMotion == com.shelf.launcher.data.HeroMotion.KEN_BURNS) {
                Spacer(Modifier.height(8.dp))
                ChoiceLabel("Zoom while you rest on a game", bottom = 6.dp)
                ChipFlow {
                    listOf(5, 10, 15, 20, 25).forEach { pct ->
                        Chip("$pct %", accent = appearance.heroZoomPercent == pct) { onChange(appearance.copy(heroZoomPercent = pct)) }
                    }
                }
            }
            MutedNote(
                "Quick fade keeps the old picture until the new one has loaded, then fades it in fast — no blank flash. " +
                    "Slide, Parallax push, Zoom through, Portal, Cover Flow, Pixel dissolve, CRT switch and Memory card move the new " +
                    "picture in instead; Ken Burns pans slowly while you rest. Speed applies to all of them (and the hero carousel). " +
                    "The zoom drifts slowly closer (about 20 s) and then stays; it pauses while a game runs."
            )
            }
        }
        if (appearance.backgroundStyle == BackgroundStyle.ANIMATED) {
            FoldGroup("Animated scene", summary = "A moving picture behind your games", key = "bg_scene") {
                ShelfCard {
                ChoiceLabel("Animated scene", bottom = 6.dp)
                // Everywhere, or only in the category the home screen is showing right now.
                var perCategory by remember { mutableStateOf(false) }
                val catKey = HomeContext.categoryKey
                val catScenes = remember(appearance.categoryScenes) { com.shelf.launcher.data.CategoryScenes.parse(appearance.categoryScenes) }
                ChipFlow {
                    Chip("Everywhere", accent = !perCategory) { perCategory = false }
                    Chip("Only in ${HomeContext.categoryLabel}", accent = perCategory) { perCategory = true }
                }
                Spacer(Modifier.height(6.dp))
                if (perCategory) {
                    ScenePicker(catScenes[catKey]) { pick ->
                        val next = if (pick == null) catScenes - catKey else catScenes + (catKey to pick)
                        onChange(appearance.copy(categoryScenes = com.shelf.launcher.data.CategoryScenes.format(next)))
                    }
                } else {
                    ScenePicker(appearance.sceneTheme) { onChange(appearance.copy(sceneTheme = it)) }
                }
                MutedNote(
                    if (perCategory) "This scene plays only while ${HomeContext.categoryLabel} is shown; \"Follow theme\" " +
                        "removes it there. Switch category on the home screen to set another one."
                    else "Pick any scene, whatever theme you use. Each plays in its own colours; " +
                        "\"Follow theme\" uses the active theme's scene and colours."
                )
                if (catScenes.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    ChoiceLabel("Scenes per category", bottom = 6.dp)
                    ChipFlow {
                        catScenes.forEach { (key, theme) ->
                            val label = AppTheme.values().firstOrNull { it.name == theme }?.label ?: theme
                            Chip("${categoryKeyLabel(key)}: $label  ✕", accent = false) {
                                onChange(appearance.copy(categoryScenes = com.shelf.launcher.data.CategoryScenes.format(catScenes - key)))
                            }
                        }
                    }
                }

                }
            }
            FoldGroup("Scene style", summary = "How that picture is drawn", key = "bg_scene_style") {
                ShelfCard {
                // ---- Scene style ----
                Spacer(Modifier.height(12.dp))
                ChoiceLabel("Scene style", bottom = 6.dp)
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Colours from the game you're on",
                    subtitle = "The scene takes its colours from the cover of the game you're resting on, gliding " +
                        "to the next game's after a moment. (Music scenes always use the song's cover.)",
                    checked = appearance.sceneFromCover,
                    onChange = { onChange(appearance.copy(sceneFromCover = it)) }
                )
                FormGap(8f)
                SwitchRow(
                    icon = Icons.Filled.Schedule,
                    title = "Follow the time of day",
                    subtitle = "Pink-gold at dawn, a little lighter by day, orange and violet at dusk, deep and cool at night.",
                    checked = appearance.sceneTimeOfDay,
                    onChange = { onChange(appearance.copy(sceneTimeOfDay = it)) }
                )
                FormGap(8f)
                SwitchRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Fade between scenes",
                    subtitle = "When the scene changes (another theme, or a category with its own scene) the new one dissolves in.",
                    checked = appearance.sceneFade,
                    onChange = { onChange(appearance.copy(sceneFade = it)) }
                )
                FormGap(8f)
                if (hasSecondScreen) {
                    SwitchRow(
                        icon = Icons.AutoMirrored.Filled.ScreenShare,
                        title = "Animate only on the second screen",
                        subtitle = "The scene moves behind the second screen's page; the main screen keeps a still frame of it (calmer, and easier on the battery).",
                        checked = appearance.sceneSecondOnly,
                        onChange = { onChange(appearance.copy(sceneSecondOnly = it)) }
                    )
                }
                if (hasSecondScreen) {
                    Spacer(Modifier.height(6.dp))
                    SectionLabel("Scene on the second screen")
                    ScenePicker(appearance.secondSceneTheme) { onChange(appearance.copy(secondSceneTheme = it)) }
                    MutedNote("Pick the scene for the second screen; \"Follow theme\" plays the same one as the main screen. The colours are always the main screen's, so the two screens never clash.")
                }
                MutedNote("Speed, particles, colour shift and darkening are part of each theme's look now: Theme › Theme look.")
                }
            }
        }
    }
    CollapsibleSection("Size & text") {
        // (901: in front - one press does what the choices below it do one by one.)
        SwitchRow(
            icon = Icons.Filled.Visibility, title = "Easy to see",
            subtitle = "A thick frame round what you're on, black or white letters, a bit heavier, and panels you can't see through. " +
                "Good in bright sun and on small screens. Your own settings stay as they are.",
            checked = com.shelf.launcher.data.Features.easyToSee.state.value, onChange = { com.shelf.launcher.data.Features.easyToSee.value = it }
        )
        Spacer(Modifier.height(8.dp))
        ShelfCard {
                    SectionLabel("Size")
                    MutedNote("Scales cards, text and popups together.")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        UiDensity.values().forEach { d ->
                            Chip(d.label, accent = appearance.density == d) { onChange(appearance.copy(density = d)) }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SectionLabel("Spacing")
                    MutedNote("Roomy or Tight: how much room between cards, rows and settings. Sizes stay the same.")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        com.shelf.launcher.data.Features.Density.values().forEach { d ->
                            Chip(d.label, accent = com.shelf.launcher.data.Features.density.state.value == d) {
                                com.shelf.launcher.data.Features.density.value = d
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    SectionLabel("Text size")
                    MutedNote("Only the text: smaller letters, same layout.")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        listOf(90 to "Small", 100 to "Normal").forEach { (v, label) ->
                            Chip(label, accent = appearance.textScale == v) { onChange(appearance.copy(textScale = v)) }
                        }
                    }
        }
    }
    CollapsibleSection("Effects & battery") {
        FoldGroup("Performance", summary = appearance.performanceMode.label, key = "home_perf") {
            SettingsGrid {
            item { m ->
                Box(m) { ShelfCard {
                    RowChoice("Performance", com.shelf.launcher.data.PerformanceMode.values(), appearance.performanceMode, { it.label }) {
                        onChange(appearance.copy(performanceMode = it))
                    }
                    val perfContext = LocalContext.current
                    val slow = remember { com.shelf.launcher.device.DevicePerformance.isLowEnd(perfContext) }
                    MutedNote(
                        "Lite keeps the glow on the game you're on still (nothing redraws while you just look), " +
                            "blurs backgrounds the cheap way and skips upscaling — smoother on slower handhelds and " +
                            "lighter on the battery. Automatic picks " + (if (slow) "Lite on this device." else "full effects on this device.")
                    )
                } }
            }
            // Update 159: the decoded art stays in memory (a bigger share, kept while a game runs).
            item { m ->
                Box(m) {
                    SwitchRow(
                        icon = Icons.Filled.Memory,
                        title = "Keep art in memory",
                        subtitle = "Every picture is read from storage once and kept: switching layouts, looks and categories, or coming back from a game, shows the art at once. It uses more memory; Android can still take it back when a game really needs it. Takes effect after Voltcap restarts.",
                        checked = com.shelf.launcher.data.Features.keepArt.state.value,
                        onChange = { com.shelf.launcher.data.Features.keepArt.value = it }
                    )
                }
            }
            // Update 162: the carousel and the open / inspect animation in full on Lite too.
            item { m ->
                Box(m) {
                    SwitchRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = "Full animations on Lite",
                        subtitle = "The carousel's category slide and opening a game (its box, cartridge or disc flying out and turning) stay in full even with Lite effects. Off: Lite shows a quick fade instead.",
                        checked = com.shelf.launcher.data.Features.motionOnLite.state.value,
                        onChange = { com.shelf.launcher.data.Features.motionOnLite.value = it }
                    )
                }
            }
            }
        }
        // (0.6.17: from Theme › Background, where it only showed with an animated background — the frame rate, idle saving
        // and the second screen's slowdown are for the whole app.)
        FoldGroup("Quality & battery", summary = appearance.sceneQuality.label, key = "bg_quality") {
            ShelfCard {
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.AutoAwesome,
                title = "Animate on Lite",
                subtitle = "Keeps the animated background moving even when Lite effects are on (or chosen " +
                    "automatically for this device). Lite otherwise shows a still frame. Uses a little more " +
                    "battery and GPU; it still stops while the screen is off or a game is running.",
                checked = appearance.animateOnLite,
                onChange = { onChange(appearance.copy(animateOnLite = it)) }
            )
            Spacer(Modifier.height(10.dp))
            ChoiceLabel("Background quality", bottom = 6.dp)
            ChipFlow {
                com.shelf.launcher.data.SceneQuality.values().forEach { q ->
                    Chip(q.label, accent = appearance.sceneQuality == q) { onChange(appearance.copy(sceneQuality = q)) }
                }
            }
            // Update 125: the frame rate for the whole app.
            Spacer(Modifier.height(10.dp))
            RowChoice("Background frame rate", com.shelf.launcher.data.Features.SceneFps.values(), com.shelf.launcher.data.Features.sceneFps.state.value, { it.label }) {
                com.shelf.launcher.data.Features.sceneFps.value = it
            }
            MutedNote(
                if (com.shelf.launcher.data.Features.sceneFps.state.value == com.shelf.launcher.data.Features.SceneFps.AUTO)
                    "Automatic saves battery: the background runs calmer when nobody touches the screen and under popups."
                else "The animated backgrounds run at this rate all the time, everywhere in Voltcap (never lowered to save battery). They still stop while the screen is off or a game is running."
            )
            if (appearance.sceneQuality == com.shelf.launcher.data.SceneQuality.AUTO && com.shelf.launcher.device.FrameWatch.steps.intValue > 0) {
                Spacer(Modifier.height(4.dp))
                MutedNote("Automatic lowered it ${com.shelf.launcher.device.FrameWatch.steps.intValue} step(s) this session because the home screen kept missing frames on this device. Pick a quality yourself to keep it fixed.")
            }
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.AutoAwesome,
                title = "Half-resolution scenes",
                subtitle = "The animated scenes are drawn at half the screen's resolution (a quarter of the pixels " +
                    "each frame) and smoothly stretched. They're soft light, noise and glows, so it hardly shows, " +
                    "and the graphics chip does far less work. Turn it off if a scene looks too soft to you.",
                checked = com.shelf.launcher.data.Features.sceneHalfRes.state.value,
                onChange = { com.shelf.launcher.data.Features.sceneHalfRes.value = it }
            )
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.Bedtime,
                title = "Second screen slower when unused",
                subtitle = "When nobody has touched the second screen for 20 seconds, its animated background runs " +
                    "at about 15 frames a second. A touch there brings it back to full speed at once.",
                checked = com.shelf.launcher.data.Features.secondSlowWhenUnused.state.value,
                onChange = { com.shelf.launcher.data.Features.secondSlowWhenUnused.value = it }
            )
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.Bedtime,
                title = "Save power when idle",
                subtitle = "After 30 seconds without a button press the background slows to about 30 frames a " +
                    "second (15 after three minutes) and the card effects hold still; the next press brings them " +
                    "back at once. A music visualizer keeps its speed while music plays. The background holds a " +
                    "still frame only while something covers the whole screen (the screensaver, a category page, " +
                    "a guide or a picture viewer); under a popup that leaves it showing, it runs at about 15.",
                checked = appearance.idleSaver,
                onChange = { onChange(appearance.copy(idleSaver = it)) }
            )
            FormGap(8f)
            LongNote(
                "If the home screen stutters with an animated background (Retroid Pocket Classic, Konkr and " +
                    "other lighter handhelds), pick Low or Lowest: the scene is drawn at a fraction of the " +
                    "screen's resolution and fewer times a second, then smoothly stretched — the soft glows " +
                    "look almost the same. Automatic picks Low on slower devices."
            )
            }
        }
    }
    CollapsibleSection("Controller lights") {
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Controller lights",
                    subtitle = "Voltcap sets the stick / controller RGB lights. Colour, brightness and Off / System setting are under R1 › Lights.",
                    checked = appearance.lightsEnabled,
                    onChange = { onAppearanceChange(appearance.copy(lightsEnabled = it)) },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Lights off with the screensaver",
                    subtitle = "When the screensaver fades to black, the controller lights go dark too.",
                    checked = appearance.lightsOffWithScreensaver,
                    onChange = { onAppearanceChange(appearance.copy(lightsOffWithScreensaver = it)) },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Lights pulse with the music",
                    subtitle = "While music plays and Voltcap is on screen, the lights beat in the colour of the song's " +
                        "cover (to the real sound with \"React to the real beat\" on, otherwise to a steady beat).",
                    checked = appearance.lightsMusic,
                    onChange = { onAppearanceChange(appearance.copy(lightsMusic = it)) },
                    modifier = m
                )
            }
            item { m ->
                val lightsCtx = androidx.compose.ui.platform.LocalContext.current
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Lights in the theme colour",
                    subtitle = "The lights follow the theme's accent colour (and change with it). Off: the colour picked under R1.",
                    checked = appearance.lightsColor == com.shelf.launcher.data.LIGHTS_THEME_COLOR,
                    onChange = {
                        // (0.6.17: turning it off brings back the colour you had picked under R1 — it always went back to
                        // orange.) The picked colour is kept aside while the theme colour is used.
                        val keep = lightsCtx.getSharedPreferences("voltcap_lights", android.content.Context.MODE_PRIVATE)
                        val color = if (it) {
                            if (appearance.lightsColor != com.shelf.launcher.data.LIGHTS_THEME_COLOR) keep.edit().putInt("picked", appearance.lightsColor).apply()
                            com.shelf.launcher.data.LIGHTS_THEME_COLOR
                        } else keep.getInt("picked", 0xFFFF6A00.toInt())
                        onAppearanceChange(appearance.copy(lightsColor = color))
                    },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Flash on achievement unlock",
                    subtitle = "The stick lights blink yellow when you unlock something — on AYN handhelds even while you play.",
                    checked = appearance.flashOnUnlock,
                    onChange = { onAppearanceChange(appearance.copy(flashOnUnlock = it)) },
                    modifier = m
                )
            }
            // (905: from the old Performance page.)
            item { m -> StatusLightCard(m) }
        }
    }
}

/** Settings › Achievements: on the cards and pop-ups, their look, and matching games to RetroAchievements. */
@Composable
private fun AchievementsContent(
    raConnected: Boolean,
    raUsername: String?,
    onOpenRetroAchievements: () -> Unit,
    goTo: (section: String, subpage: String?, label: String) -> Unit,
    badgeMode: AchievementBadgeMode,
    badgeNextToTitle: Boolean,
    onSetBadgeMode: (AchievementBadgeMode) -> Unit,
    onToggleBadgePlacement: () -> Unit,
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    isMatchingAchievements: Boolean,
    onAutoMatchAchievements: () -> Unit,
    onRehashAchievements: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("AchievementsContent")
    // 827 (owner: "achievements should show Steam achievements settings as well"): where the achievements come from - the same
    // cards as under Accounts, so everything about achievements is on this page.
    CollapsibleSection(ACH_SOURCES) {
        SettingsHeading("RetroAchievements")
        ConnectionCard(
            "RetroAchievements", raUsername?.let { "Signed in as $it" } ?: "Achievements for your console games",
            connected = raConnected, onClick = onOpenRetroAchievements
        )
        SteamAccountCard()
        FormGap(8f)
        MutedNote("The same accounts as under Settings › Accounts.")
    }
    CollapsibleSection("Achievement views") {
        ShelfCard {
            RowChoice("A game's achievements", com.shelf.launcher.data.Features.AchView.values(), com.shelf.launcher.data.Features.achView.state.value, { it.label }) {
                com.shelf.launcher.data.Features.achView.value = it
            }
            MutedNote(
                when (com.shelf.launcher.data.Features.achView.state.value) {
                    com.shelf.launcher.data.Features.AchView.POWER -> "Voltcap's own: the set as a battery charging up, each achievement a capsule cell — lit when unlocked (gold when rare), its points and a rarity bar."
                    com.shelf.launcher.data.Features.AchView.TROPHY -> "Like a console's trophy list: big badges, a tier from the points (bronze, silver, gold), \"Common | 84% of players earned\", the date, the description beside it."
                    com.shelf.launcher.data.Features.AchView.BADGES -> "The badge wall: square badges with their names."
                    com.shelf.launcher.data.Features.AchView.LIST -> "The plain list."
                }
            )
            // (Achievements compact hotfix, update 529, owner: no row opens by itself any more - A opens one, and its comments are a
            // folded section of their own. The "Show comments" switch of update 151 had nothing left to switch; its pref stays stored.)
            Spacer(Modifier.height(10.dp))
            // (827: "Badge wall" under Lists, pop-ups & rarity was only ever about Steam games - beside the other views now.)
            RowChoice("A Steam game's achievements", arrayOf(true, false), appearance.achievementBadges, { if (it) "Badges" else "List" }) {
                onAppearanceChange(appearance.copy(achievementBadges = it))
            }
            MutedNote("Badges: square badges with the name and how many players have it. List: one under another, with the descriptions.")
            Spacer(Modifier.height(10.dp))
            RowChoice("The Achievements screen", com.shelf.launcher.data.Features.AchHubView.values(), com.shelf.launcher.data.Features.achHubView.state.value, { it.label }) {
                com.shelf.launcher.data.Features.achHubView.value = it
            }
            MutedNote(
                when (com.shelf.launcher.data.Features.achHubView.state.value) {
                    com.shelf.launcher.data.Features.AchHubView.POWER -> "Every game a battery that charges with its achievements; full and gold once mastered."
                    com.shelf.launcher.data.Features.AchHubView.SCORECARD -> "Tiles with the game's picture, two rings (unlocked and hardcore) and the percentage, with your mastered games, unlocks and this month on top."
                    com.shelf.launcher.data.Features.AchHubView.LIST -> "The plain list with a progress bar per game."
                }
            )
        }
    }
    CollapsibleSection("Achievements on cards & pop-ups") {
        FoldGroup("On the cards", summary = "Shimmer, badge & progress bar, trophy count", startOpen = true) {
        // (Next version, Toni: "remove genuinely duplicate settings". The shimmer switch itself is in Game look › Frames &
        // mastered games only — the same stored value; its look stays here while it's on.)
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Achievements on the cards",
                    subtitle = "Every trophy pill, progress bar and NEW mark on covers and the wide capsule. " +
                        "Off hides them all; the options below pick which ones show.",
                    checked = appearance.achievementsOnCards,
                    onChange = { onAppearanceChange(appearance.copy(achievementsOnCards = it)) },
                    modifier = m
                )
            }
            if (appearance.masteredShimmer) more("Shimmer look") { m ->
                ShelfCard {
                    SectionLabel("Shimmer look")
                    ChipFlow {
                        com.shelf.launcher.data.ShimmerStyle.values().forEach { st ->
                            Chip(st.label, accent = appearance.shimmerStyle == st) { onAppearanceChange(appearance.copy(shimmerStyle = st)) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        // Where the badge / progress bar goes and what it shows — first, since
        // it's the setting people look for here.
        ShelfCard {
            Text("Badge & progress bar", color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            MutedNote("The achievement badge of the game you're on.")
            Spacer(Modifier.height(10.dp))
            ChoiceLabel("Where it shows", bottom = 6.dp)
            ChipFlow {
                Chip("Under the card", accent = appearance.progressOnBanner && !appearance.progressAbove && !badgeNextToTitle) {
                    if (badgeNextToTitle) onToggleBadgePlacement()
                    onAppearanceChange(appearance.copy(progressOnBanner = true, progressAbove = false))
                }
                Chip("Next to the title", accent = appearance.progressOnBanner && !appearance.progressAbove && badgeNextToTitle) {
                    if (!badgeNextToTitle) onToggleBadgePlacement()
                    onAppearanceChange(appearance.copy(progressOnBanner = true, progressAbove = false))
                }
                Chip("Above the title", accent = appearance.progressOnBanner && appearance.progressAbove) {
                    onAppearanceChange(appearance.copy(progressOnBanner = true, progressAbove = true))
                }
                Chip("Off", accent = !appearance.progressOnBanner) {
                    onAppearanceChange(appearance.copy(progressOnBanner = false))
                }
            }
            Spacer(Modifier.height(12.dp))
            ChoiceLabel("What it shows", bottom = 6.dp)
            ChipFlow {
                Chip("Progress bar", accent = badgeMode == AchievementBadgeMode.PROGRESS) {
                    onSetBadgeMode(AchievementBadgeMode.PROGRESS)
                }
                Chip("Latest unlock", accent = badgeMode == AchievementBadgeMode.RECENT_UNLOCK) {
                    onSetBadgeMode(AchievementBadgeMode.RECENT_UNLOCK)
                }
            }
        }
MoreSettings("Trophy count") {
        Spacer(Modifier.height(12.dp))
        ShelfCard {
            Text("Trophy count", color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            MutedNote("The small \"🏆 12/40\" pill on the art.")
            Spacer(Modifier.height(10.dp))
            // Update 129: the same choice as the R1 Achievements tile (covers, cartridges, discs, every layout).
            RowChoice("Where on the game", com.shelf.launcher.data.Features.AchPlace.values(),
                // (849: a corner picked before Automatic came is still that corner)
                com.shelf.launcher.data.Features.achPlace.state.value.let { p -> if (p == com.shelf.launcher.data.Features.AchPlace.AUTO && appearance.trophyCorner != com.shelf.launcher.data.CardCorner.TOP_RIGHT) com.shelf.launcher.data.Features.AchPlace.CORNER else p }, { it.label }) {
                com.shelf.launcher.data.Features.achPlace.value = it
                if (it == com.shelf.launcher.data.Features.AchPlace.AUTO) onAppearanceChange(appearance.copy(trophyCorner = com.shelf.launcher.data.CardCorner.TOP_RIGHT))
            }
            RowChoice("Corner", com.shelf.launcher.data.CardCorner.values(), appearance.trophyCorner, { it.label }) {
                // Update 151: picking a corner also puts the count in the corner (it did nothing while "Where on the
                // game" was Above / Next to the name / Under, so the right-hand corners seemed out of reach).
                com.shelf.launcher.data.Features.achPlace.value = com.shelf.launcher.data.Features.AchPlace.CORNER
                onAppearanceChange(appearance.copy(trophyCorner = it, achievementsOnCards = true, coverAchievements = true))
            }
            ChipFlow {
                Chip(if (appearance.coverAchievements) "✓ On covers" else "On covers", accent = appearance.coverAchievements) {
                    onAppearanceChange(appearance.copy(coverAchievements = !appearance.coverAchievements))
                }
                Chip(if (appearance.trophyOnBanner) "✓ On the wide capsule" else "On the wide capsule", accent = appearance.trophyOnBanner) {
                    onAppearanceChange(appearance.copy(trophyOnBanner = !appearance.trophyOnBanner))
                }
            }
        }
}

        }
        FoldGroup("Lists, pop-ups & rarity", summary = "Fly-in, pop-ups while playing, rarity, tips") {
        Spacer(Modifier.height(12.dp))
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Recent unlocks on covers",
                    subtitle = "A \"NEW\" trophy on covers of games where you recently unlocked something.",
                    checked = appearance.coverRecentUnlocks,
                    onChange = { onAppearanceChange(appearance.copy(coverRecentUnlocks = it)) },
                    modifier = m
                )
            }
            // Unlock pop-ups, rarity and tips live with the other achievement options (they used to sit
            // under Controller lights).
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Unlock pop-ups while playing",
                    subtitle = "A notification with the badge, description and points slides in over the game for every unlock " +
                        "(Voltcap checks every 45 s). Android asks once to allow notifications.",
                    checked = appearance.unlockPopups,
                    onChange = { onAppearanceChange(appearance.copy(unlockPopups = it)) },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Rarity",
                    subtitle = "\"Unlocked by 12 % of players\" under each achievement, Rare under 5 %, and an Easiest next mark on the locked one most players have.",
                    checked = appearance.showRarity,
                    onChange = { onAppearanceChange(appearance.copy(showRarity = it)) },
                    modifier = m
                )
            }
            more("Badges fly in") { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Badges fly in",
                    subtitle = "When an achievement list opens, the badges swoop in from the sides and lock into place one after another.",
                    checked = appearance.achievementFlyIn,
                    onChange = { onAppearanceChange(appearance.copy(achievementFlyIn = it)) },
                    modifier = m
                )
            }
            more("Fly-in sounds") { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Fly-in sounds",
                    subtitle = "A retro swoop as they fly and a star pop as each one locks in. Uses the UI sounds' volume.",
                    checked = appearance.achievementFlySounds,
                    onChange = { onAppearanceChange(appearance.copy(achievementFlySounds = it)) },
                    modifier = m
                )
            }
            more("Tips") { m ->
                SwitchRow(
                    icon = Icons.Filled.EmojiEvents,
                    title = "Tips",
                    subtitle = "The set's official guide and what people wrote on the game's RetroAchievements page — in the details window and behind its Tips button.",
                    checked = appearance.showTips,
                    onChange = { onAppearanceChange(appearance.copy(showTips = it)) },
                    modifier = m
                )
            }
        }
        }
    }
    AchievementLookSettings()
    CollapsibleSection("Matching achievements") {
        ShelfCard {
            SectionLabel("RetroAchievements")
            Text(
                "Games are matched automatically in the background by hashing each file, the same " +
                    "way the emulator does, and the results are saved on the device. Files that can't " +
                    "be hashed (like .cso or .7z) fall back to their title. Manual IDs always win. " +
                    "A file is only hashed again when it changes; \"Re-check everything\" downloads fresh " +
                    "game lists and re-matches every game using the saved hashes.",
                color = ShelfTheme.textMuted, fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
            if (isMatchingAchievements) {
                Text("Matching in the background…", color = ShelfTheme.textMuted, fontSize = 12.sp)
            } else {
                ChipFlow {
                    Chip("Check new games", modifier = jumpAnchor("Check new games"), onClick = onAutoMatchAchievements)
                    Chip("Re-check everything", accent = false, modifier = jumpAnchor("Re-check everything"), onClick = onRehashAchievements)
                }
            }
            Spacer(Modifier.height(12.dp))
            SectionLabel("Steam")
            MutedNote("A Steam game is matched by its Steam AppID. Where Voltcap couldn't find it, or found the wrong game: open the game's achievements and set it there.")
        }
    }
    // (827: two more about achievements that live with the settings they belong to)
    if (subpageMemory[LocalSettingsSection.current ?: currentSection] == null) {
        MoreSettings("Over a game, and the lights") {
        SettingsHeading("Elsewhere")
        MenuRow(Icons.Filled.Layers, "Achievements over a game", "Settings › Overlay") { goTo("Overlay", null, "Achievements over games") }
        FormGap(8f)
        MenuRow(Icons.Filled.Lightbulb, "Flash the lights on an unlock", "Settings › Theme › Controller lights") { goTo("Theme", "Controller lights", "Flash on achievement unlock") }
        }
    }
}

/** 827: Settings › Achievements › the accounts the achievements come from. */
internal const val ACH_SOURCES = "RetroAchievements & Steam"

/** Settings › Screens: the second screen's own look and tools (below the per-game screen layouts). */
@Composable
private fun SecondScreenExtras(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit, hasSecondScreen: Boolean) {
        // 0.6.17: "Use the second screen" is only at the top of this page now (it was here twice).
        // (827: "Home app" moved to Device - it isn't about the second screen.)
        FoldGroup("Second screen art & music", summary = "What the other screen shows", key = "second_look") {
            // Update 189: the look of the whole second screen.
            ShelfCard {
                StyleChoice("Look", com.shelf.launcher.data.Features.SecondLook.values(), com.shelf.launcher.data.Features.secondLook.state.value, { it.label }) {
                    com.shelf.launcher.data.Features.secondLook.value = it
                }
                MutedNote(
                    if (com.shelf.launcher.data.Features.secondLook.state.value == com.shelf.launcher.data.Features.SecondLook.SHOWCASE)
                        "The game's art fills the screen with its logo in the middle; small floating bars at the top (you, the page — tap it for the next one — notifications, battery, time) and a floating dock of round app icons with a home button. Swipe for the other pages."
                    else "The page names along the top, the page in a card and the dock as a bar along the bottom."
                )
            }
            Spacer(Modifier.height(10.dp))
            SecondScreenLookCard(appearance, onChange)
        }
        // Update 177: the Games page's console folders — their look, a folder pack, a picture per console.
        FoldGroup("Second screen Games page", summary = "Folders, tiles, cards or logos; folder icons (GIFs move); folder packs; the top screen following it", key = "second_games") {
            SecondGamesSettings()
        }
        FoldGroup("Second screen tools", summary = "Widget Board, Screen Mirror, Wall, wallpaper, virtual second screen", key = "second_tools") {
            SecondScreenToolsSettings(hasSecondScreen)
        }
}

/** Settings › Library › Save Vault: how it looks and which saves it shows. */
@Composable
private fun SaveVaultCard() {
        ShelfCard {
            MutedNote("How the Save Vault (your saves on memory cards, SD cards, floppies or capsules) looks and which saves it shows.")
            Spacer(Modifier.height(8.dp))
            SaveVaultSettings()
        }
}

/** Appearance › Second screen art & music: which picture, the blur sliders, the full-screen player. */
@Composable
private fun SecondScreenLookCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("SecondScreenLookCard")
    ShelfCard {
        RowChoice(
            "Art page shows",
            arrayOf(com.shelf.launcher.data.SecondArtType.HERO, com.shelf.launcher.data.SecondArtType.SCREENSHOTS),
            if (appearance.secondArtType == com.shelf.launcher.data.SecondArtType.SCREENSHOTS || appearance.secondArtType == com.shelf.launcher.data.SecondArtType.SLIDESHOW)
                com.shelf.launcher.data.SecondArtType.SCREENSHOTS else com.shelf.launcher.data.SecondArtType.HERO,
            { if (it == com.shelf.launcher.data.SecondArtType.SCREENSHOTS) "Screenshots" else it.label }
        ) { onChange(appearance.copy(secondArtType = it)) }
        RowChoice("Details page shows first", arrayOf(true, false), appearance.secondDetailsCase, { if (it) "The case (tap opens it)" else "The cartridge / disc" }) {
            onChange(appearance.copy(secondDetailsCase = it))
        }
        // (827: "Arrows between pages" is at the top of this same page.)
        Spacer(Modifier.height(10.dp))
        PercentSlider(
            "Blur of the artwork behind the second screen",
            appearance.secondArtBlur,
            { onChange(appearance.copy(secondArtBlur = it)) }
        )
        Spacer(Modifier.height(14.dp))
        RowChoice(
            "Music page layout",
            com.shelf.launcher.data.SecondMusicLayout.values(),
            appearance.secondMusicLayout,
            { it.label }
        ) { onChange(appearance.copy(secondMusicLayout = it)) }
        MutedNote("Lyrics stage = the cover with a visualizer, synced lyrics, a clock, stats and effects (stays up when paused). Full screen = the player takes over the whole second screen. Classic card = the older layout.")
        // Update 200: the Lyrics stage's own options, grouped, right under the layout choice (LyricsStage.kt).
        if (appearance.secondMusicLayout == com.shelf.launcher.data.SecondMusicLayout.STAGE) {
            Spacer(Modifier.height(10.dp))
            LyricsStageSettings()
        }
        if (appearance.secondMusicLayout == com.shelf.launcher.data.SecondMusicLayout.VISUALIZER) {
            Spacer(Modifier.height(6.dp))
            SwitchRow(
                icon = Icons.Filled.MusicNote,
                title = "Album cover on the visualizer",
                subtitle = "Off: just the visualizer, the song's name and controls below it. Themes that show the cover themselves never get a second one.",
                checked = appearance.secondVisualizerArt,
                onChange = { onChange(appearance.copy(secondVisualizerArt = it)) }
            )
        }
        Spacer(Modifier.height(4.dp))
        MutedNote("The blurred album art behind the music players is under Home › Music player.")
    }
    Spacer(Modifier.height(10.dp))
    SettingsGrid {
        item { m -> com.shelf.launcher.ui.spotify.LyricsOptInRow(m) }
        item { m ->
            SwitchRow(
                icon = Icons.Filled.MusicNote,
                title = "Lyrics in the full player",
                subtitle = "Shows the song's lyrics under the controls (synced when available, from LRCLIB).",
                checked = appearance.secondMusicLyrics,
                onChange = { onChange(appearance.copy(secondMusicLyrics = it)) },
                modifier = m
            )
        }
        item { m ->
            SwitchRow(
                icon = Icons.AutoMirrored.Filled.ScreenShare,
                title = "Player over the artwork",
                subtitle = "Off: the small player stays off the Art page and only shows on the Music page.",
                checked = appearance.secondPlayerOverArt,
                onChange = { onChange(appearance.copy(secondPlayerOverArt = it)) },
                modifier = m
            )
        }
    }
}

@Composable
private fun ScreensaverCard(
    settings: ScreensaverSettings,
    onChange: (ScreensaverSettings) -> Unit,
    onPreview: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("ScreensaverCard")
    SettingsGrid {
        item { m ->
            SwitchRow(
                icon = Icons.Filled.Palette,
                title = "Screensaver",
                subtitle = "Your library's art with a clock. Drifts and dims to protect OLED screens.",
                checked = settings.enabled,
                onChange = { onChange(settings.copy(enabled = it)) },
                modifier = m
            )
        }
        if (settings.enabled) item { m ->
            SwitchRow(
                icon = Icons.Filled.MusicNote,
                title = "Show music while playing",
                subtitle = "Shows the song — cover, title, progress — instead of the slideshow.",
                checked = settings.showMusic,
                onChange = { onChange(settings.copy(showMusic = it)) },
                modifier = m
            )
        }
    }
    if (settings.enabled) {
        Spacer(Modifier.height(10.dp))
        ShelfCard {
            // (838: both rows wrap - at large text "5 min" was a sliver under "Preview now", "Never" an empty pill)
            SectionLabel("Start after")
            ChipFlow {
                listOf(1, 3, 5, 10).forEach { minutes ->
                    Chip("$minutes min", accent = settings.idleMinutes == minutes) {
                        onChange(settings.copy(idleMinutes = minutes))
                    }
                }
                Chip("Preview now", accent = false, onClick = onPreview)
            }
            Spacer(Modifier.height(14.dp))
            // What it shows: the library slideshow or an animated theme; with music, the song card or a music theme.
            var pickFor by remember { mutableStateOf<String?>(null) }
            SectionLabel("Without music")
            ChipFlow {
                com.shelf.launcher.data.SaverStyle.values().forEach { st ->
                // (Update 125: "Animated theme" covers every theme, the music visualizers too.)
                    Chip(st.label, accent = settings.style == st) { onChange(settings.copy(style = st)) }
                }
                if (settings.style == com.shelf.launcher.data.SaverStyle.THEME) {
                    val name = settings.theme?.let { n -> runCatching { AppTheme.valueOf(n).label }.getOrNull() } ?: "Your current theme"
                    Chip("Theme: $name…", accent = false) { pickFor = "theme" }
                }
            }
            // (Update 238, #87: the slideshow's heroes — every one, or only games with an animated (scraped) hero.)
            if (settings.style == com.shelf.launcher.data.SaverStyle.SLIDESHOW) {
                if (settingShows("Which heroes the slideshow shows", more = settings.heroes == com.shelf.launcher.data.SaverHeroes.values().first())) {
                Spacer(Modifier.height(8.dp))
                SectionLabel("Heroes")
                ChipFlow {
                    com.shelf.launcher.data.SaverHeroes.values().forEach { hv ->
                        Chip(hv.label, accent = settings.heroes == hv) { onChange(settings.copy(heroes = hv)) }
                    }
                }
                FormGap(4f)
                MutedNote("Animated heroes play in the slideshow. Only animated heroes: just the games with one (SteamGridDB's animated heroes); none yet, and every hero shows.")
                }
            }
            Spacer(Modifier.height(8.dp))
            SectionLabel("With music")
            ChipFlow {
                com.shelf.launcher.data.SaverMusicStyle.values().forEach { st ->
                    Chip(st.label, accent = settings.musicStyle == st) { onChange(settings.copy(musicStyle = st)) }
                }
                if (settings.musicStyle == com.shelf.launcher.data.SaverMusicStyle.THEME) {
                    val name = settings.musicTheme?.let { n -> runCatching { AppTheme.valueOf(n).label }.getOrNull() } ?: "Now playing"
                    Chip("Theme: $name…", accent = false) { pickFor = "music" }
                }
                Chip(if (settings.stayWithMusic) "✓ Stay on while music plays" else "Stay on while music plays", accent = settings.stayWithMusic) {
                    onChange(settings.copy(stayWithMusic = !settings.stayWithMusic))
                }
            }
            FormGap(4f)
            MutedNote("Stay on while music plays: no fade to black and the screen doesn't switch off while a song is playing.")
            pickFor?.let { which ->
                SaverThemePicker(
                    music = which == "music",
                    current = if (which == "music") settings.musicTheme else settings.theme,
                    onPick = { picked ->
                        onChange(if (which == "music") settings.copy(musicTheme = picked) else settings.copy(theme = picked))
                        pickFor = null
                    },
                    onDismiss = { pickFor = null }
                )
            }
            Spacer(Modifier.height(14.dp))
            // (947: only with a second screen there.)
            val saverContext = LocalContext.current
            if (settingShows("Second screen while it runs", more = remember { com.shelf.launcher.data.ScreenPlacement.secondScreen(saverContext) } == null)) {
            RowChoice(
                "Second screen while it runs",
                com.shelf.launcher.data.SecondScreenSaver.values(),
                com.shelf.launcher.data.SecondScreenSaver.shown(settings.secondScreen,
                    com.shelf.launcher.data.Features.secondSaverPicked.state.value, com.shelf.launcher.data.Features.screensTogether.state.value), // (895)
                { it.label }
            ) { com.shelf.launcher.data.Features.secondSaverPicked.value = true; onChange(settings.copy(secondScreen = it)) }
            }
            SectionLabel("Fade to black after")
            MutedNote("True black turns OLED pixels off completely — no burn-in, least battery.")
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                listOf(5 to "5 min", 10 to "10 min", 30 to "30 min", 0 to "Never").forEach { (minutes, label) ->
                    Chip(label, accent = settings.blackoutMinutes == minutes) {
                        onChange(settings.copy(blackoutMinutes = minutes))
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryContent(
    onOpenRomLibrary: () -> Unit,
    onOpenSteamGames: () -> Unit,
    onOpenShortcuts: () -> Unit,
    libraryApps: LibraryAppsSettings,
    onOpenAppsLibrary: () -> Unit,
    onAppsAlwaysUseIcons: (Boolean) -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("LibraryContent")
    val c = LocalContext.current
    val pxplay = remember { runCatching { c.packageManager.getApplicationInfo(com.shelf.launcher.data.GameClients.PXPLAY, 0) }.isSuccess }
    SettingsHeading("Games")
    SettingsGrid {
        item { m -> ActionCard(Icons.Filled.Folder, "ROM folders", "Choose a folder and scan for games", onOpenRomLibrary, m) }
        item { m -> ActionCard(Icons.Filled.VideogameAsset, "Steam games", "Games launched through GameNative", onOpenSteamGames, m) }
        // 931: PS5 / PS4 games out of PXPlay, each its own game here.
        item { m -> ActionCard(Icons.Filled.Cast, "PXPlay games", if (pxplay) "Add a PS5 or PS4 game that starts straight from Voltcap" else "PS5 and PS4 games from the PXPlay app, started from here", { PinShortcutActivity.addGame(c, com.shelf.launcher.data.GameClients.PXPLAY) }, m) }
    }
    SettingsHeading("Apps")
    SettingsGrid {
        item { m ->
            ActionCard(
                Icons.Filled.Apps,
                "Apps in your library",
                "${libraryApps.mode.label} — choose apps, mark emulators",
                onOpenAppsLibrary,
                m
            )
        }
        item { m ->
            ActionCard(
                Icons.Filled.VideogameAsset,
                "Android games or apps?",
                "Choose which installed apps count as Android games",
                onOpenAppsLibrary,
                m
            )
        }
        item { m -> ActionCard(Icons.Filled.Apps, "Shortcuts", "Pinned apps, reachable from L1", onOpenShortcuts, m) }
        item { m ->
            SwitchRow(
                icon = Icons.Filled.Apps,
                title = "Apps always use their own icon",
                subtitle = "Icon on a blurred backdrop instead of scraped art. Per app: Start › Use app icon as art.",
                checked = libraryApps.alwaysUseIcons,
                onChange = onAppsAlwaysUseIcons,
                modifier = m
            )
        }
    }
}

@Composable
private fun AccountsContent(
    steamGridDbState: ArtConnectionState,
    raState: RaConnectionState,
    raUsername: String?,
    tgdbConnected: Boolean,
    screenScraperConnected: Boolean,
    igdbConnected: Boolean,
    onOpenSteamGridDb: () -> Unit,
    onOpenRetroAchievements: () -> Unit,
    onOpenTgdb: () -> Unit,
    onOpenScreenScraper: () -> Unit,
    onOpenIgdb: () -> Unit,
    rawgConnected: Boolean,
    onOpenRawg: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("AccountsContent")
    SettingsHeading("Artwork")
    SettingsGrid {
        item { m ->
            ConnectionCard(
                "SteamGridDB", "Covers, backgrounds, and logos",
                connected = steamGridDbState == ArtConnectionState.ON, onClick = onOpenSteamGridDb, modifier = m
            )
        }
        accountCard(tgdbConnected, "TheGamesDB") { m ->
            ConnectionCard(
                "TheGamesDB", "Alternative art source, strong retro coverage",
                connected = tgdbConnected, onClick = onOpenTgdb, modifier = m
            )
        }
    }
    SettingsHeading("Details & achievements")
    SettingsGrid {
        item { m ->
            ConnectionCard(
                "ScreenScraper", "ROM art, details and clips by checksum",
                connected = screenScraperConnected, onClick = onOpenScreenScraper, modifier = m
            )
        }
        item { m ->
            ConnectionCard(
                "IGDB", "Summaries, scores, screenshots, how long to beat",
                connected = igdbConnected, onClick = onOpenIgdb, modifier = m
            )
        }
        item { m ->
            ConnectionCard(
                "RetroAchievements",
                raUsername?.let { "Signed in as $it" } ?: "Achievement progress and unlocks",
                connected = raState == RaConnectionState.ON, onClick = onOpenRetroAchievements, modifier = m
            )
        }
        accountCard(rawgConnected, "RAWG") { m ->
            ConnectionCard(
                "RAWG", "Metacritic scores and average playtime",
                connected = rawgConnected, onClick = onOpenRawg, modifier = m
            )
        }
    }
}

/** 947: an extra source for the same things: here once it's connected, else named at the page's foot. */
private fun SettingsGridScope.accountCard(connected: Boolean, name: String, content: @Composable (Modifier) -> Unit) =
    if (connected) item(content) else more(name, content)

@Composable
private fun EmulatorsContent(onOpenEmulators: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("EmulatorsContent")
    ActionCard(
        Icons.Filled.VideogameAsset,
        "Per-console emulators",
        "Assign an app (and core, where needed) to each system",
        onOpenEmulators
    )
}

/**
 * Update 147: one button for everything a game can have (it was spread over Scraping, Game details, Game look and the
 * spines, and the video clips were only ever looked up when a game was shown).
 * Update 151: its own card at the top of Settings › Metadata › Scraping (it used to be a section of its own).
 */
@Composable
private fun EverythingAtOnceCard() {
    ShelfCard {
        val E = com.shelf.launcher.data.EverythingScrape
        val running = E.stage != null
        var parts by remember { mutableStateOf(com.shelf.launcher.data.EverythingScrape.Part.values().toSet()) }
        Text("Fetch everything that's missing", modifier = jumpAnchor("Fetch everything that's missing"), color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        LongNote(
            "Gets what your games don't have yet; what they have stays as it is. Artwork (the kinds ticked under Scraping), details (ticked under " +
                "Game details), its real case, disc, cartridge and spine scans, screenshots and a video clip for Video previews. " +
                "One after another in the background; it pauses while you play."
        )
        Spacer(Modifier.height(8.dp))
        if (running) {
            val prog = E.progress
            Text(
                (E.stage ?: "") + (prog?.let { "  ·  ${it.first} / ${it.second}" } ?: "…"),
                color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
            if (prog != null) TaskProgressLine(prog.first, prog.second)
            Spacer(Modifier.height(6.dp))
            Chip("Stop", accent = false) { E.stop?.invoke() }
        } else {
            ChipFlow {
                com.shelf.launcher.data.EverythingScrape.Part.values().forEach { part ->
                    val on = part in parts
                    Chip((if (on) "✓ " else "") + part.label, accent = on) { parts = if (on) parts - part else parts + part }
                }
            }
            Spacer(Modifier.height(8.dp))
            Chip("Fetch everything missing", enabled = parts.isNotEmpty()) { E.run?.invoke(parts) }
            Spacer(Modifier.height(4.dp))
            MutedNote("Real cases, discs and spines and the video clips come from ScreenScraper (Settings › Accounts).")
        }
        // Update 148: the clips kept on the device, to play without Wi-Fi and start at once.
        Spacer(Modifier.height(10.dp))
        val F = com.shelf.launcher.data.Features
        val ctx = androidx.compose.ui.platform.LocalContext.current
        var clipStats by remember { mutableStateOf(0 to 0L) }
        LaunchedEffect(F.clipsOffline.state.value, E.stage) {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                com.shelf.launcher.data.ClipStore.init(ctx)
                clipStats = com.shelf.launcher.data.ClipStore.count() to com.shelf.launcher.data.ClipStore.usedBytes()
            }
        }
        MoreSettings("Save clips on the device") {
        SwitchRow(
            Icons.Filled.CloudDownload, "Save clips on the device",
            "The preview clips are kept on this handheld, so they play without Wi-Fi and start at once (a few MB each). " +
                "Off: they stream each time. Saved now: ${clipStats.first} clips, ${clipStats.second / (1024 * 1024)} MB.",
            F.clipsOffline.state.value, { on -> F.clipsOffline.value = on; if (on) E.saveClips?.invoke() }
        )
        if (F.clipsOffline.state.value) {
            Spacer(Modifier.height(6.dp))
            RowChoice("Up to", arrayOf(500, 1024, 2048, 4096), F.clipsMaxMb.state.value, { if (it >= 1024) "${it / 1024} GB" else "$it MB" }) { F.clipsMaxMb.value = it }
            Chip("Delete the saved clips", accent = false) {
                com.shelf.launcher.data.ClipStore.clear(); clipStats = 0 to 0L
            }
        }
        }
    }
}

@Composable
private fun MetadataContent(
    artSource: ArtSource,
    metadataSource: MetadataSource,
    scrapeDone: Int,
    scrapeTotal: Int,
    isMatchingAchievements: Boolean,
    onSelectArtSource: (ArtSource) -> Unit,
    onSelectMetadataSource: (MetadataSource) -> Unit,
    onScrapeMissing: () -> Unit,
    onRescrapeAll: () -> Unit,
    onCancelScrape: () -> Unit,
    onAutoMatchAchievements: () -> Unit,
    onRehashAchievements: () -> Unit,
    metadataScrapeDone: Int,
    metadataScrapeTotal: Int,
    savedDetailsCount: Int,
    onScrapeMetadata: () -> Unit,
    onCancelMetadataScrape: () -> Unit,
    onClearMetadata: () -> Unit,
    onRefreshAllMetadata: () -> Unit,
    scrapeOptions: com.shelf.launcher.data.ScrapeOptions,
    onScrapeOptionsChange: (com.shelf.launcher.data.ScrapeOptions) -> Unit,
    rawgConnected: Boolean
) {
    com.shelf.launcher.Breadcrumbs.mark("MetadataContent")
    // Update 151: "Everything at once" is no longer its own section at the top of the page (it felt out of place
    // there): its card is the first thing under Scraping (EverythingAtOnceCard).
    CollapsibleSection("Artwork source", startExpanded = false) {
        ShelfCard {
            SectionLabel("Artwork source")
            Spacer(Modifier.height(4.dp))
            Text(
                "Tried first. If it has nothing for a game, the other one fills in.",
                color = ShelfTheme.textMuted, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            ArtSource.values().forEach { source ->
                RadioLine(source.label, source == artSource) { onSelectArtSource(source) }
            }
        }
    }
    // Update 137: each look's pictures from their own source.
    CollapsibleSection("Artwork source per look", startExpanded = false) {
        ShelfCard {
            SectionLabel("Artwork source per look")
            MutedNote("Where each kind of picture is fetched from first; the main artwork source and then the others fill in what it doesn't have. Takes effect for new games, and for all of them with \"Fetch all artwork again\" below.")
            val F = com.shelf.launcher.data.Features
            listOf(
                Triple("Covers (Covers look)", F.artSourceCover, "cover"),
                Triple("Wide capsules (Capsule look)", F.artSourceWide, "wide"),
                Triple("Backgrounds (Hero look, behind the games)", F.artSourceHero, "hero"),
                Triple("Logos", F.artSourceLogo, "logo")
            ).forEach { (label, pref, _) ->
                Spacer(Modifier.height(8.dp))
                ChoiceLabel(label, bottom = 6.dp)
                val now = pref.state.value
                ChipFlow {
                    Chip("Same as main (${artSource.label.substringBefore(" (")})", accent = now.isBlank()) { pref.value = "" }
                    ArtSource.values().forEach { src ->
                        val on = now == src.name
                        Chip(src.label.substringBefore(" ("), accent = on) { pref.value = src.name }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Real cases, discs, cartridges, labels and spines", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            // (Update 202: the looks named as Game look calls them now.)
            MutedNote("Cases, Cartridges & discs and Spines: only ScreenScraper has these scans (and RetroAchievements a box front). Connect ScreenScraper under Accounts; they're fetched as you reach each game.")
            Spacer(Modifier.height(8.dp))
            ChipFlow { Chip("Fetch all artwork again") { onRescrapeAll() } }
        }
    }
    CollapsibleSection("Details source", startExpanded = false) {
        ShelfCard {
            SectionLabel("Details source")
            Spacer(Modifier.height(4.dp))
            Text(
                "Fills the window you open with A on a game.",
                color = ShelfTheme.textMuted, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            MetadataSource.values().forEach { source ->
                RadioLine(source.label, source == metadataSource, source.blurb) { onSelectMetadataSource(source) }
            }
        }
    }
    CollapsibleSection("Game details", startExpanded = true) {
        ShelfCard {
            SectionLabel("Game details")
            Text(
                if (metadataScrapeTotal > 0) "Downloading: $metadataScrapeDone / $metadataScrapeTotal"
                else "${gamesCount(savedDetailsCount)} saved on this device. Saved details open instantly and work offline.",
                color = ShelfTheme.textMuted, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            SectionLabel("What to download")
            Spacer(Modifier.height(6.dp))
            ToggleChips(
                com.shelf.launcher.data.DetailField.values().toList(),
                scrapeOptions.details,
                label = { it.label }
            ) { onScrapeOptionsChange(scrapeOptions.copy(details = it)) }
            if (com.shelf.launcher.data.DetailField.METACRITIC in scrapeOptions.details && !rawgConnected) {
                Spacer(Modifier.height(6.dp))
                MutedNote("Metacritic scores come from RAWG — connect it under Accounts to get them.")
            }
            Spacer(Modifier.height(12.dp))
            ChipFlow {
                if (metadataScrapeTotal > 0) {
                    Chip("Stop", onClick = onCancelMetadataScrape)
                } else {
                    Chip("Download missing", onClick = onScrapeMetadata)
                    Chip("Refresh all", accent = false, onClick = onRefreshAllMetadata)
                    Chip("Clear saved", accent = false, onClick = onClearMetadata)
                }
            }
            if (metadataScrapeTotal == 0) {
                Spacer(Modifier.height(6.dp))
                MutedNote(
                    "Download missing visits games without one of the ticked details (like a Metacritic score). " +
                        "Refresh all looks every game up again. Only ticked details are changed."
                )
            }
        }
    }
    CollapsibleSection("Scraping", startExpanded = true) {
        // Update 151: "Fetch everything that's missing" (and the saved clips) on top of Scraping.
        EverythingAtOnceCard()
        // (947: the card above fetches all of it in one press; here while it runs, and for picking single kinds.)
        if (settingShows("What to download", more = scrapeTotal == 0)) {
        Spacer(Modifier.height(10.dp))
        ShelfCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionLabel("Scraping")
                    Text(
                        if (scrapeTotal > 0) "In progress: $scrapeDone / $scrapeTotal games (each one's pictures saved on the device as it's found)"
                        else "Runs in the background and saves as it goes.",
                        color = ShelfTheme.textMuted, fontSize = 12.sp
                    )
                }
                if (scrapeTotal > 0) {
                    Chip("Stop", onClick = onCancelScrape)
                }
            }
            if (scrapeTotal > 0) TaskProgressLine(scrapeDone, scrapeTotal)
            if (scrapeTotal == 0) {
                Spacer(Modifier.height(10.dp))
                SectionLabel("What to download")
                Spacer(Modifier.height(6.dp))
                ToggleChips(
                    com.shelf.launcher.data.ArtField.values().toList(),
                    scrapeOptions.art,
                    label = { it.label }
                ) { onScrapeOptionsChange(scrapeOptions.copy(art = it)) }
                Spacer(Modifier.height(8.dp))
                Chip(
                    if (scrapeOptions.manuals) "✓ Manuals" else "Manuals",
                    accent = scrapeOptions.manuals
                ) { onScrapeOptionsChange(scrapeOptions.copy(manuals = !scrapeOptions.manuals)) }
                MutedNote(
                    "Scanned game manuals (PDF) from ScreenScraper: found with the artwork, downloaded the first time you open " +
                        "one (the booklet in an opened case, or Manual in the game window) and then kept with the saved art. " +
                        "A manual next to the ROM always wins."
                )
                // Update 204: manuals on their own — look every game up now, or download them all onto the device.
                ManualsBulkRow()
                Spacer(Modifier.height(12.dp))
                ChipFlow {
                    Chip("Scrape missing", onClick = onScrapeMissing)
                    Chip("Re-scrape all", accent = false, onClick = onRescrapeAll)
                }
                Spacer(Modifier.height(6.dp))
                MutedNote("Only the ticked kinds of artwork are fetched or replaced; the rest stays as it is.")
            }
        }
        }
        // 947: the section's other pages, where it is a row of Library's (SettingsLevel.doors) and this its first page.
        MoreSettings("Where pictures and details come from · Saved on this device") {
            SettingsHeading("More about covers & details")
            listOf("Artwork source", "Artwork source per look", "Details source", "Game details", "Saved on this device").forEach { page ->
                PageRow(page, SettingsHints.of(page), takesFocus = { lastSubpage == page }) { lastSubpage = page; setSubpage(page, "Metadata") }
            }
        }
    }
}

/**
 * Update 204: Settings › Artwork › Scraping › Manuals — Find manuals (ask ScreenScraper about every game now) and
 * Download all manuals (and put every manual found on the device), with their progress and Stop.
 */
@Composable
private fun ManualsBulkRow() {
    val L = com.shelf.launcher.data.ManualLinks
    val bulk = L.bulk
    Spacer(Modifier.height(8.dp))
    if (bulk != null) {
        Text(
            (if (bulk.downloading) "Downloading manuals: " else "Looking for manuals: ") + "${bulk.done} / ${bulk.total}" +
                (if (bulk.downloading) " · ${bulk.found} saved" else " · ${bulk.found} found"),
            color = ShelfTheme.textMuted, fontSize = 12.sp
        )
        TaskProgressLine(bulk.done, bulk.total)
        Spacer(Modifier.height(6.dp))
        ChipFlow { Chip("Stop") { L.stopAll?.invoke() } }
    } else {
        // (Update 320: kept on the device ahead, or only previewed when opened.)
        val keep = com.shelf.launcher.data.Features.manualKeep.state.value
        SectionLabel("Manuals on this device")
        ChipFlow {
            com.shelf.launcher.data.Features.ManualKeep.values().forEach { m ->
                Chip(m.label, accent = keep == m) {
                    com.shelf.launcher.data.Features.manualKeep.value = m
                    if (m == com.shelf.launcher.data.Features.ManualKeep.AHEAD) L.runAll?.invoke(true)
                }
            }
        }
        FormGap(4f)
        MutedNote(
            if (keep == com.shelf.launcher.data.Features.ManualKeep.AHEAD) "Every manual found is downloaded onto this device in the background, for reading offline (manuals take space: Settings › Library › Covers & details shows how much)."
            else "A manual is fetched only while you read it and deleted when you close it — nothing is kept. Manuals already on the device still open from there."
        )
        Spacer(Modifier.height(6.dp))
        ChipFlow {
            Chip("Find manuals", accent = false, modifier = jumpAnchor("Find manuals")) { L.runAll?.invoke(false) }
            Chip("Download all manuals", accent = false, modifier = jumpAnchor("Download all manuals")) { L.runAll?.invoke(true) }
        }
        FormGap(4f)
        MutedNote(
            "${L.foundCount()} manuals found so far. Find manuals asks ScreenScraper about every game now (not only while " +
                "scraping); Download all manuals also saves every one found onto this device, for reading offline."
        )
    }
}

/** Discord "Playing …" status. */
@Composable
private fun DiscordCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    val context = LocalContext.current
    val installed = remember {
        runCatching { context.packageManager.getPackageInfo("com.discord", 0); true }.getOrDefault(false)
    }
    fun activity(): android.app.Activity? {
        // Dialogs wrap the context; find the activity underneath.
        var c: android.content.Context? = context
        while (c is android.content.ContextWrapper && c !is android.app.Activity) c = c.baseContext
        return c as? android.app.Activity
    }
    // The link's state changes in the background (sign-in happens in Discord) — check it often.
    var link by remember { mutableStateOf(com.shelf.launcher.data.DiscordPresence.linkState()) }
    var status by remember { mutableStateOf(com.shelf.launcher.data.DiscordPresence.status()) }
    LaunchedWhileActive {
        while (true) {
            link = com.shelf.launcher.data.DiscordPresence.linkState()
            status = com.shelf.launcher.data.DiscordPresence.status()
            kotlinx.coroutines.delay(700)
        }
    }
    SettingsHeading("Discord")
    ShelfCard {
        SwitchRow(
            icon = Icons.Filled.VideogameAsset,
            title = "Show what you're playing on Discord",
            subtitle = "\"Playing GoldenEye 007 · Nintendo 64\" with a timer on your profile, cleared when you're back in Voltcap.",
            checked = appearance.discordPresence,
            onChange = { on ->
                onChange(appearance.copy(discordPresence = on))
                if (on) activity()?.let { com.shelf.launcher.data.DiscordPresence.attach(it) }
                else { com.shelf.launcher.data.DiscordPresence.setEnabled(false); com.shelf.launcher.data.DiscordPresence.clear() }
            }
        )
        if (appearance.discordPresence) {
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.EmojiEvents,
                title = "What you're doing in the game",
                subtitle = "For games on RetroAchievements: the game's own status under its name — \"Route 3 · 50 Pokémon caught\" — updated about every minute.",
                checked = appearance.discordRichPresence,
                onChange = { onChange(appearance.copy(discordRichPresence = it)) }
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(active = link == 2 && status == 3)
                Spacer(Modifier.width(8.dp))
                Text(
                    when {
                        link == 2 && status == 3 -> "Connected — your status shows while you play."
                        link == 2 || link == 1 -> "Signing in to Discord…"
                        link == 3 -> "Couldn't connect: " + com.shelf.launcher.data.DiscordPresence.linkError()
                        else -> "Not connected yet."
                    },
                    color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            ChipFlow {
                if (link != 2) {
                    Chip(if (link == 1) "Waiting for Discord…" else "Connect Discord", enabled = link != 1) {
                        activity()?.let { com.shelf.launcher.data.DiscordPresence.attach(it) }
                        com.shelf.launcher.data.DiscordPresence.connect()
                    }
                } else {
                    Chip("Disconnect", accent = false) { com.shelf.launcher.data.DiscordPresence.disconnect() }
                }
            }
            Spacer(Modifier.height(8.dp))
            MutedNote(
                "Connect once: Discord opens (the app, or a browser tab), you tap Authorize, and you're sent back " +
                    "here. Voltcap then signs in by itself every time. " +
                    (if (!installed) "Installing the Discord app makes signing in quicker. " else "") +
                    "Still not showing? Discord › Settings › Content & Social › turn on sharing your activity."
            )
        }
    }
}

/** Export / import everything, and the first-start setup again. */
@Composable
private fun BackupContent(onRunSetup: () -> Unit) {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<android.net.Uri?>(null) }
    /** A backup being looked at in the Import Preview (from a file, Drive or a nearby device). */
    var incoming by remember { mutableStateOf<org.json.JSONObject?>(null) }
    var includeGameData by remember { mutableStateOf(false) }
    var includeDeviceSetup by remember { mutableStateOf(false) }
    var includeAccounts by remember { mutableStateOf(true) }
    // Writing / reading a backup (with game data it can be large) runs off the main thread.
    val backupScope = androidx.compose.runtime.rememberCoroutineScope()
    val exportFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) backupScope.launch {
            message = "Saving…"
            message = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { com.shelf.launcher.data.Backup.export(context, uri, includeGameData, includeDeviceSetup, includeAccounts) }
            }.fold({ "Saved ($it settings files). Copy it to the other device and import it there." }, { "Couldn't save: ${it.plain()}" })
        }
    }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingImport = uri
    }
    ShelfCard {
        SectionLabel("Move to another device")
        MutedNote(
            "One file with your settings — game data only if you tick it below. " +
                "Importing replaces the settings on the other device; its own game data stays unless the file has some. " +
                "Logins and API keys go along only with \"Include accounts\" below."
        )
        Spacer(Modifier.height(10.dp))
        Chip(
            if (includeGameData) "✓ Include game data" else "Include game data",
            accent = includeGameData
        ) { includeGameData = !includeGameData }
        Spacer(Modifier.height(4.dp))
        MutedNote(
            if (includeGameData) "Game details, artwork choices, favorites, playtime and achievement matches go along — " +
                "only useful if the other device has the same games in the same folders."
            else "Settings and accounts only. Each device keeps its own game details, favorites and playtime."
        )
        Spacer(Modifier.height(10.dp))
        Chip(
            // (838: the button says what it does, its note what goes along - the long one didn't fit a narrow page)
            if (includeDeviceSetup) "✓ Include this device's setup" else "Include this device's setup",
            accent = includeDeviceSetup
        ) { includeDeviceSetup = !includeDeviceSetup }
        Spacer(Modifier.height(4.dp))
        MutedNote("Its folders, emulators and screens. Only useful for restoring on this same device; importing on another device skips it.")
        Spacer(Modifier.height(10.dp))
        Chip(
            if (includeAccounts) "✓ Include accounts" else "Include accounts",
            accent = includeAccounts
        ) { includeAccounts = !includeAccounts }
        Spacer(Modifier.height(4.dp))
        MutedNote(
            if (includeAccounts) "RetroAchievements, SteamGridDB, TheGamesDB, ScreenScraper, IGDB, RAWG and Steam go along, so the other device is signed in right away. " +
                "The file then contains your keys: keep it private. Google Drive, Spotify and Discord sign in on each device."
            else "No logins in the file: sign in again on the other device."
        )
        Spacer(Modifier.height(10.dp))
        // Default place: Internal storage › Voltcap › Voltcap settings sync › voltcap-backup.json - one file,
        // replaced on every export, so a sync app (or a USB copy) always has the latest.
        val canFolder = com.shelf.launcher.data.AppStorage.canUseRootFolder()
        val driveConnect = rememberDriveConnect { message = it }
        var syncExists by remember { mutableStateOf(canFolder && com.shelf.launcher.data.Backup.syncFile().isFile) }
        ChipFlow {
            Chip("Export") {
                if (canFolder) backupScope.launch {
                    message = "Saving…"
                    message = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching { com.shelf.launcher.data.Backup.exportToSyncFolder(context, includeGameData, includeDeviceSetup, includeAccounts) }
                    }.fold({ syncExists = true; "Saved ($it settings files) to Internal storage › Voltcap › Voltcap settings sync › voltcap-backup.json." },
                        { "Couldn't save: ${it.plain()}" })
                } else {
                    message = "To save into Internal storage › Voltcap › Voltcap settings sync, allow \"All files access\" for Voltcap " +
                        "(below), or pick a place with Export to…"
                }
            }
            // Update 144: the same backup to Google Drive, so a new install takes it back in its first-start setup
            // (Welcome › Yes — from Google Drive). Signs in to Drive first when needed.
            Chip("Export to Google Drive", accent = false) {
                message = "Connecting to Google Drive…"
                driveConnect {
                    backupScope.launch {
                        message = "Saving to Google Drive…"
                        message = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            runCatching { com.shelf.launcher.data.Backup.exportToDrive(context, includeGameData, includeDeviceSetup, includeAccounts) }
                        }.fold({ "Saved ($it settings files) to Google Drive › Voltcap › voltcap-backup.json. A new install takes it back in its first-start setup." },
                            { "Couldn't save to Google Drive: ${it.plain()}" })
                    }
                }
            }
            if (syncExists) Chip("Import from Voltcap settings sync", accent = false) {
                pendingImport = android.net.Uri.fromFile(com.shelf.launcher.data.Backup.syncFile())
            }
            // Update 422: a safe-mode start that cleared the look settings kept a copy (CrashGuard): one tap puts it back.
            if (com.shelf.launcher.CrashGuard.hasResetBackup(context)) Chip("Undo the safe-mode reset", accent = true) {
                val back = com.shelf.launcher.CrashGuard.restoreResetSettings(context)
                message = if (back.isEmpty()) "Nothing to put back." else "Put back: ${back.joinToString(", ")}. Restart Voltcap to see it everywhere."
            }
            Chip("Export to…", accent = false) { exportFile.launch("voltcap-backup.json") }
            Chip("Import…", accent = false) { importFile.launch(arrayOf("application/json", "text/plain", "*/*")) }
            if (!canFolder) Chip("Allow all files access", accent = false) {
                runCatching {
                    context.startActivity(
                        android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                            .setData(android.net.Uri.parse("package:" + context.packageName))
                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
        message?.let {
            Spacer(Modifier.height(8.dp))
            MutedNote(it)
        }
        // Update 149: the same Drive backup made by itself, every day or week.
        Spacer(Modifier.height(12.dp))
        run {
            val F = com.shelf.launcher.data.Features
            val every = F.autoBackup.state.value
            RowChoice("Automatic backup to Google Drive", com.shelf.launcher.data.AutoBackupWorker.Every.values(), every, { it.label }) { e ->
                F.autoBackup.value = e
                runCatching { com.shelf.launcher.data.AutoBackupWorker.schedule(context) }
                // (Signs in to Drive now, so the first one can run.)
                if (e != com.shelf.launcher.data.AutoBackupWorker.Every.OFF && !com.shelf.launcher.data.CloudSync.state.value.settings.connected) {
                    message = "Connecting to Google Drive…"
                    driveConnect { message = "Google Drive connected: the backup runs by itself from now on." }
                }
            }
            if (every != com.shelf.launcher.data.AutoBackupWorker.Every.OFF) {
                SwitchRow(
                    Icons.Filled.CloudDownload, "With accounts",
                    "Logins and API keys go into the automatic backup too, so a new device is signed in right away. The file is in your own Google Drive.",
                    F.autoBackupAccounts.state.value, { F.autoBackupAccounts.value = it }
                )
                FormGap(8f)
                val last = F.autoBackupAt.state.value.toLongOrNull()
                MutedNote(
                    "Settings, game data" + (if (F.autoBackupAccounts.state.value) " and accounts" else "") +
                        " to Google Drive › Voltcap › voltcap-backup.json, with Wi-Fi and enough battery, never during a game. " +
                        (if (last != null) "Last one: " + java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT).format(java.util.Date(last)) + "."
                        else "None yet.")
                )
            }
        }
        // A picked file goes through the Import Preview first (nothing is replaced until confirmed).
        androidx.compose.runtime.LaunchedEffect(pendingImport) {
            val uri = pendingImport ?: return@LaunchedEffect
            pendingImport = null
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { com.shelf.launcher.data.Backup.readDocument(context, uri) } }
                .onSuccess { incoming = it }
                .onFailure { message = "Couldn't read it: ${it.plain()}" }
        }
    }
    Spacer(Modifier.height(12.dp))
    MoreSettings("Share settings with another device") { SettingsShareCard(onReceived = { incoming = it }) }
    incoming?.let { root ->
        val preview = remember(root) { runCatching { com.shelf.launcher.data.SettingsTransfer.preview(context, root) }.getOrNull() }
        Spacer(Modifier.height(12.dp))
        if (preview == null) MutedNote("That backup couldn't be read.")
        else ImportPreviewCard(
            preview,
            onApply = { excluded ->
                incoming = null
                // Writing the settings runs off the main thread; the restart follows on it (update 91).
                backupScope.launch {
                    message = "Importing…"
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching { com.shelf.launcher.data.SettingsTransfer.apply(context, preview, excluded) }
                    }
                        .onSuccess { com.shelf.launcher.data.Backup.restart(context) }
                        .onFailure { message = "Couldn't import: ${it.plain()}" }
                }
            },
            onCancel = { incoming = null }
        )
    }
    FormGap(12f)
    MoreSettings("Where Voltcap keeps its files") {
        AppStorageCard()
        Spacer(Modifier.height(12.dp))
    }
    BackupProfilesCard()
    Spacer(Modifier.height(12.dp))
    ShelfCard {
        SectionLabel("First-start setup")
        MutedNote("The guided setup from the first start: ROM folders, accounts, home screen.")
        Spacer(Modifier.height(10.dp))
        Chip("Run setup again", accent = false, onClick = onRunSetup)
    }
    Spacer(Modifier.height(12.dp))
    ResetAppCard()
}

/**
 * A settings group that folds open and shut, so a long page is a short list
 * of headings. Which groups are open is remembered while the app runs.
 */
@Composable
internal fun CollapsibleSection(title: String, startExpanded: Boolean = false, content: @Composable () -> Unit) {
    // Sub-pages: a section's page first lists its groups; picking one shows only that group
    // (‹ or B goes back). startExpanded is kept for callers but no longer used.
    @Suppress("UNUSED_VARIABLE") val unused = startExpanded
    val shape = uiRounded(14.dp)
    // (Update 459: a page sliding out keeps its own sub-page while the next one slides in — SettingsPageSlide.)
    val sec = LocalSettingsSection.current
    val section = sec ?: currentSection
    val open = subpageMemory[section]
    when (open) {
        null -> {
            if (!settingShows(title, "$section/$title" in SettingsLevel.morePages)) return
            // Coming back from this sub-page: its row gets the focus again.
            PageRow(title, SettingsHints.of(title), takesFocus = { lastSubpage == title }) { lastSubpage = title; setSubpage(title, section) }
        }
        title -> {
            val door = SettingsLevel.doorOf(section)
            PageBackRow(title) { if (door != null && door.page == title) leaveDoorBy?.invoke(section) else setSubpage(door?.page, section) }
            Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                androidx.compose.runtime.CompositionLocalProvider(LocalPageTitle provides title) { content() }
            }
        }
        else -> Unit
    }
}

/** A row that opens a page: its icon, name and what is in it, and ›. */
@Composable
private fun PageRow(title: String, about: String?, takesFocus: () -> Boolean, onOpen: () -> Unit) {
    val shape = uiRounded(14.dp)
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { if (takesFocus()) { kotlinx.coroutines.delay(30); runCatching { focus.requestFocus() } } }
    Spacer(Modifier.height(8.dp))
    Row(
        Modifier
            .fillMaxWidth()
            .focusRequester(focus)
            .voltSurface(shape, alpha = 0.75f)
            .shelfClickable(shape) { onOpen() }
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(groupIconFor(title), size = 30.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            about?.let { Text(it, color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp) }
        }
        Spacer(Modifier.width(10.dp))
        Text("›", color = if (VoltUi.on) ShelfTheme.accent else ShelfTheme.textMuted, fontSize = 20.sp)
    }
}

/** The top of an opened page: ‹ and its name; a press goes back. */
@Composable
private fun PageBackRow(title: String, onBack: () -> Unit) {
    val shape = uiRounded(14.dp)
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(30); runCatching { focus.requestFocus() } }
    Row(
        Modifier
            .fillMaxWidth()
            .focusRequester(focus)
            .clip(shape)
            .shelfClickable(shape) { onBack() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("‹", color = ShelfTheme.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(10.dp))
        FullText(title, color = ShelfTheme.colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, reserve = false)
    }
    if (VoltUi.on) VoltageLine(Modifier.fillMaxWidth().padding(horizontal = 6.dp))
}

/** 947: the small sections that stand on [on]'s page (SettingsLevel.doors), on its own list only. */
@Composable
private fun DoorRows(on: String, onOpen: (SettingsLevel.Door) -> Unit) {
    if (subpageMemory[on] != null) return
    SettingsLevel.doors.filter { it.on == on }.forEach { d ->
        PageRow(d.name, d.about, takesFocus = { (lastDoor == d.section).also { if (it) lastDoor = null } }) { onOpen(d) }
    }
}

/**
 * Settings search: every setting whose name (or its group / page / section) has all the words typed, best matches
 * first, each with where it lives. Picking one jumps there (see [SettingsIndex], made by tools/settings_index/gen.py).
 */
@Composable
private fun SettingsSearchResults(query: String, layout: com.shelf.launcher.data.HomeLayout, onPick: (SettingsIndex.E) -> Unit) {
    val sections = remember { CATEGORIES.map { it.label }.toSet() }
    val words = query.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
    val hits = remember(query, layout) {
        SettingsIndex.all.asSequence()
            .filter { it.section in sections }
            .mapNotNull { e ->
                val label = e.label.lowercase()
                val all = listOfNotNull(e.label, e.foldTitle, e.subpage, e.section, SettingsLevel.placeOf(e.section)).joinToString(" ").lowercase() // (947: "covers & details")
                if (!words.all { it in all }) return@mapNotNull null
                val score = when {
                    label.startsWith(words.first()) -> 0
                    words.all { it in label } -> 1
                    else -> 2
                }
                score to e
            }
            .sortedBy { it.first }
            .map { it.second }
            .sortedBy { e -> SettingsIndex.layoutOf(e).let { it != null && it != layout } } // (863: what the layout in use has comes first)
            .take(60)
            .toList()
    }
    if (hits.isEmpty()) {
        MutedNote("Nothing called that. Try another word (e.g. \"blur\", \"lyrics\", \"mixer\").")
        return
    }
    MutedNote("${hits.size} setting${if (hits.size == 1) "" else "s"} — pick one to go there.")
    Spacer(Modifier.height(6.dp))
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        hits.forEach { e ->
            val shape = uiRounded(12.dp)
            Column(
                Modifier.fillMaxWidth().voltSurface(shape, alpha = 0.7f).shelfClickable(shape) { onPick(e) }
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                FullText(e.label, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, reserve = false)
                FullText(
                    listOfNotNull(SettingsLevel.placeOf(e.section), e.subpage?.takeIf { it != SettingsLevel.doorOf(e.section)?.page }, e.foldTitle?.takeIf { it != e.label && it != e.subpage }).distinct().joinToString(" › "),
                    color = ShelfTheme.textMuted, fontSize = 11.sp, reserve = false
                )
                SettingsIndex.layoutOf(e)?.takeIf { it != layout }?.let {
                    FullText("Only in ${it.label}. This opens that layout's page, where you can switch to it.", color = ShelfTheme.textMuted, fontSize = 11.sp, reserve = false)
                }
            }
        }
    }
}

/** Open / closed settings groups, kept for as long as the app runs. */
private val openSections = androidx.compose.runtime.mutableStateMapOf<String, Boolean>()

/** The settings sub-page that is open (null = the section's list of sub-pages). */
private val openSubpage: String? get() = subpageMemory[currentSection]
/** 947: the section whose row you came back to (its row gets the focus), and the way back of the window that is open. */
internal const val EDIT_HOME = "Move & resize (Edit Home)"
private var lastDoor: String? = null
private var leaveDoorBy: ((String) -> Unit)? = null
/** The sub-page last opened, so its row is focused again on the way back. */
private var lastSubpage: String? = null
/**
 * Which sub-page each section has open, so coming back into Settings continues where you were.
 * (839, owner: "tapping on settings sometimes doesn't open the subcategories": the open sub-page was kept twice - here, unseen by the
 * screen, and in a state for the section on screen. A page drawn while you were still on your way to it read this one; the tap then
 * changed the other and nothing opened, until something else redrew the page. One place now, and the screen follows it.)
 */
private val subpageMemory = androidx.compose.runtime.mutableStateMapOf<String, String?>()
private var currentSection by androidx.compose.runtime.mutableStateOf("")

/**
 * Opens Settings straight at a setting (R1 › hold a tile): [section]'s [subpage] and its [foldKey] group open.
 * The caller then opens Settings with [section] as the start category.
 */
internal fun prepareSettingsJump(section: String, subpage: String?, foldKey: String?, label: String? = null) {
    subpageMemory[section] = subpage
    foldKey?.let { openFold(it) }
    SettingsJump.pending = label
}

private fun setSubpage(title: String?, section: String = currentSection) {
    settingsMovedAt = android.os.SystemClock.uptimeMillis()
    subpageMemory[section] = title
}

/** The theme browser's place: which group is open and the theme you were on (kept while the app runs). */
private object ThemeBrowserMemory {
    var group by androidx.compose.runtime.mutableStateOf<com.shelf.launcher.ui.theme.ThemeGroup?>(null)
    var lastGroup: com.shelf.launcher.ui.theme.ThemeGroup? = null
    var focused: AppTheme? = null
    /** Theme browser filter: ALL, FAV, or a ThemeKind name. */
    var filter by androidx.compose.runtime.mutableStateOf("ALL")
}

// ---- Shared pieces ----

/** Tick-box chips, a few per row: ticked ones are filled with the accent. */
@Composable
private fun <T> ToggleChips(
    all: List<T>,
    selected: Set<T>,
    label: (T) -> String,
    onChange: (Set<T>) -> Unit
) {
    ChipFlow {
        all.forEach { item ->
            val on = item in selected
            Chip((if (on) "✓ " else "") + label(item), accent = on) {
                onChange(if (on) selected - item else selected + item)
            }
        }
    }
}

/** Update 490 (S1): a sidebar group header — small muted text, not focusable, so the D-pad still steps category to category. */
@Composable
private fun SettingsGroupHeader(title: String, first: Boolean) {
    Text(
        title.uppercase(), color = ShelfTheme.textMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 14.dp, top = if (first) 0.dp else 10.dp, bottom = 4.dp)
    )
}

@Composable
private fun NavItem(entry: SettingsCategory, selected: Boolean, onClick: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("NavItem")
    val volt = VoltUi.on
    val accent = ShelfTheme.accent
    Row(
        Modifier
            .fillMaxWidth()
            // Volt: the picked section glows (a soft accent halo behind the gold fill).
            .then(if (volt && selected) Modifier.drawBehind {
                drawRoundRect(accent.copy(alpha = 0.22f), topLeft = androidx.compose.ui.geometry.Offset(-3.dp.toPx(), -3.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width + 6.dp.toPx(), size.height + 6.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(15.dp.toPx()))
            } else Modifier)
            .clip(uiRounded(12.dp))
            .background(
                if (selected && volt) voltFill()
                else androidx.compose.ui.graphics.SolidColor(if (selected) accent else Color.Transparent)
            )
            .shelfClickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            entry.icon, null,
            tint = if (selected) onAccentColor() else ShelfTheme.accent.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(12.dp))
        // (835, D615: "Updates & downloads" was the one entry on two lines - a hair too wide at 14 sp. An entry steps down to
        // SETTINGS_NAV_MIN_SP to keep one line like the others; at larger text it still wraps whole, never cut.)
        FitText(
            entry.label,
            color = if (selected) onAccentColor() else ShelfTheme.colors.textPrimary,
            maxSize = 14.sp, minSize = SETTINGS_NAV_MIN_SP.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, wholeWords = true,
            // Update 202: weighted (without filling) so the update dot below always has room beside a long label.
            modifier = Modifier.weight(1f, fill = false)
        )
        // Update 202: a dot on "Updates & downloads" while a newer Voltcap (not skipped) is waiting.
        if (entry.label == "Updates & downloads" && com.shelf.launcher.data.AppUpdates.hasNews()) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (selected) onAccentColor() else ShelfTheme.accent)
            )
        }
    }
}


@Composable
private fun ThemeSwatches(current: AppTheme, onSelect: (AppTheme) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("ThemeSwatches")
    // The theme the D-pad (or a finger) is on: previewed live above the list without applying it.
    var hovered by remember { mutableStateOf<AppTheme?>(null) }
    val shown = hovered ?: current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // The live preview sits right above the choices (the list scrolls under it, inside its own box),
        // so it's always in view while browsing.
        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(uiRounded(com.shelf.launcher.ui.theme.Ds.rMedium))
                .border(
                    2.dp,
                    Brush.linearGradient(listOf(shown.colors.accent, shown.colors.secondary)),
                    uiRounded(com.shelf.launcher.ui.theme.Ds.rMedium)
                )
        ) {
            androidx.compose.animation.Crossfade(targetState = shown, animationSpec = androidx.compose.animation.core.tween(250), label = "themePreview") { th ->
                ThemeScene(th.motif, th.colors, Modifier.fillMaxSize())
            }
            Row(
                Modifier.align(Alignment.BottomStart).padding(8.dp)
                    .clip(uiRounded(50)).background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ThemeBadge(shown, 20.dp)
                Spacer(Modifier.width(6.dp))
                FullText(
                    shown.label + " · " + shown.group.label +
                        (if (!shown.recolorable) " · ⊘ own colours" else if (shown.mostlyOwnColors) " · ◐ mostly own colours" else "") +
                        if (shown != current) "   A: use it" else "",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false
                )
            }
        }
        // Favourite (★, used by theme rotation) for the theme being previewed, and filters.
        val favs = com.shelf.launcher.data.Features.favoriteThemes.state.value
        ChipFlow {
            val fav = shown.name in favs
            Chip(if (fav) "★ ${shown.label} is a favorite" else "☆ Add ${shown.label} to favorites", accent = fav) {
                com.shelf.launcher.data.Features.favoriteThemes.toggle(shown.name)
            }
            Chip("▶ Full preview", accent = false) { ScenePreview.theme = shown }
        }
        FormGap(8f)
        ScenePreview.theme?.let { th -> FullThemePreview(th) { ScenePreview.theme = null } }
        // Update 109: which devices the theme is best on (every theme), and for a video loop how much of the device it uses.
        ThemeDeviceNote(shown)
        ChipFlow {
            listOf("ALL" to "All", "FAV" to "★ Favorites", "STATIC" to "Static", "CALM" to "Calm", "ANIMATED" to "Animated").forEach { (k, l) ->
                Chip(l, accent = ThemeBrowserMemory.filter == k) { ThemeBrowserMemory.filter = k }
            }
        }
        FormGap(4f)
        val filtered: List<AppTheme>? = when (val f = ThemeBrowserMemory.filter) {
            "ALL" -> null
            "FAV" -> AppTheme.values().filter { it.name in favs }
            else -> AppTheme.values().filter { it.kind.name == f }
        }
        if (filtered != null) {
            if (filtered.isEmpty()) MutedNote(if (ThemeBrowserMemory.filter == "FAV") "No favorites yet: focus a theme and pick ☆ above." else "Nothing here yet.")
            else androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(ThemeTileWidth),
                modifier = Modifier.fillMaxWidth().height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(ThemeTileGap),
                verticalArrangement = Arrangement.spacedBy(ThemeTileGap)
            ) {
                items(filtered.size, key = { filtered[it].name }) { i ->
                    val theme = filtered[i]
                    ThemeTile(theme, theme == current, onFocus = { hovered = it }, focusFirst = i == 0, favorite = theme.name in favs) { onSelect(theme); hovered = null }
                }
            }
        }
        // Every theme by what it is: first the groups (like the Appearance pages), then the group's
        // themes, each with a picture of its own scene, its icon and its colours. The open group and the
        // theme you were on are remembered, so coming back continues there.
        val sections = remember { com.shelf.launcher.ui.theme.ThemeGroup.values().map { g -> g to AppTheme.values().filter { it.group == g } }.filter { it.second.isNotEmpty() } }
        val openGroup = ThemeBrowserMemory.group
        if (filtered != null) {
            // The filtered grid above replaces the groups.
        } else if (openGroup == null) {
            Column(Modifier.fillMaxWidth().height(380.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sections.forEach { (group, themes) ->
                    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
                    LaunchedEffect(Unit) {
                        if (ThemeBrowserMemory.lastGroup == group || (ThemeBrowserMemory.lastGroup == null && current.group == group)) {
                            kotlinx.coroutines.delay(40); runCatching { focus.requestFocus() }
                        }
                    }
                    val shape = uiRounded(com.shelf.launcher.ui.theme.Ds.rMedium)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .focusRequester(focus)
                            .clip(shape)
                            .background(ShelfTheme.colors.surfaceRaised.copy(alpha = 0.75f))
                            .shelfClickable(shape) { ThemeBrowserMemory.lastGroup = group; ThemeBrowserMemory.group = group }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // A few of the group's badges as its icon.
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            themes.take(3).forEach { ThemeBadge(it, 24.dp) }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(group.label, color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        if (current.group == group) Text("● in use  ", color = ShelfTheme.accent, fontSize = 11.sp)
                        Text("${themes.size}", color = ShelfTheme.textMuted, fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("›", color = ShelfTheme.textMuted, fontSize = 20.sp)
                    }
                }
            }
        } else {
            val themes = sections.firstOrNull { it.first == openGroup }?.second.orEmpty()
            val back = remember { androidx.compose.ui.focus.FocusRequester() }
            val shape = uiRounded(com.shelf.launcher.ui.theme.Ds.rSmall)
            Row(
                Modifier
                    .fillMaxWidth()
                    .focusRequester(back)
                    .clip(shape)
                    .shelfClickable(shape) { ThemeBrowserMemory.group = null }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("‹", color = ShelfTheme.accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                FullText(openGroup.label, color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, reserve = false)
            }
            // B goes back to the groups first.
            androidx.activity.compose.BackHandler { ThemeBrowserMemory.group = null }
            val resume = ThemeBrowserMemory.focused?.takeIf { it.group == openGroup } ?: current.takeIf { it.group == openGroup } ?: themes.firstOrNull()
            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Adaptive(ThemeTileWidth),
                state = androidx.compose.foundation.lazy.grid.rememberLazyGridState(initialFirstVisibleItemIndex = themes.indexOf(resume).coerceAtLeast(0)),
                modifier = Modifier.fillMaxWidth().height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(ThemeTileGap),
                verticalArrangement = Arrangement.spacedBy(ThemeTileGap)
            ) {
                items(themes.size, key = { themes[it].name }) { i ->
                    val theme = themes[i]
                    ThemeTile(
                        theme, theme == current,
                        onFocus = { hovered = it; if (it != null) ThemeBrowserMemory.focused = it },
                        focusFirst = theme == resume,
                        favorite = theme.name in favs
                    ) { onSelect(theme); hovered = null }
                }
            }
        }
        LongNote("Every theme has its own scene: pick \"Animated theme\" under Behind the dock to use it as the home background. Its colours, blur and dim are in Theme look below. ⊘ keeps its own colours (album cover, game art or a picture); ◐ mostly its own: custom colours only tint it.")
    }
}

/** Under the theme preview (update 109): "Best on …" for every theme. (Update 119: the video loop themes are gone.) */
@Composable
private fun ThemeDeviceNote(theme: AppTheme) {
    Column(
        Modifier.fillMaxWidth().clip(uiRounded(10.dp)).background(ShelfTheme.colors.surfaceRaised.copy(alpha = 0.6f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text("Best on: " + themeBestOn(theme), color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

/** Which devices a theme is best on (Theme browser, update 109): every theme says so. */
internal fun themeBestOn(theme: AppTheme): String {
    val m = theme.motif
    return when {
        m.custom -> "Depends on your pack: Voltcap slows it to 30 fps if it proves heavy."
        m.still || theme.kind == com.shelf.launcher.data.Features.ThemeKind.STATIC -> "Any device: a still picture costs nothing, even on budget handhelds."
        m.showcase -> "Any device: it's your game's own art, gently moving."
        m.reactive -> "Mid-range and up (Retroid Pocket 4 Pro / 5, AYN Odin 2 family) for smooth music visuals; on budget handhelds pick Lite effects."
        theme.kind == com.shelf.launcher.data.Features.ThemeKind.CALM -> "Any device: slow, quiet motion, light on battery."
        else -> "Most handhelds (Retroid Pocket 4 Pro / 5, AYN Odin 2 family); on budget ones (Pocket Classic, Anbernic RG) Lite effects keeps it smooth."
    } + if (android.os.Build.VERSION.SDK_INT < 33 && !m.still) " (Android 12 and older draw a simpler version.)" else ""
}

/** One theme in the browser: a still of its scene, framed in its own colours, its icon and its name. */
@Composable
private fun ThemeTile(theme: AppTheme, selected: Boolean, onFocus: (AppTheme?) -> Unit, focusFirst: Boolean = false, favorite: Boolean = false, onClick: () -> Unit) {
    val requester = remember { androidx.compose.ui.focus.FocusRequester() }
    if (focusFirst) LaunchedEffect(Unit) { kotlinx.coroutines.delay(60); runCatching { requester.requestFocus() } }
    val context = androidx.compose.ui.platform.LocalContext.current
    val c = theme.colors
    val thumb by produceKeyed(ThemeThumbs.cached(theme), theme, theme) {
        if (value == null) value = ThemeThumbs.get(context, theme)
    }
    val shape = uiRounded(10.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(ThemeTileWidth)
            .focusRequester(requester)
            .onFocusChanged { if (it.isFocused) onFocus(theme) }
            .shelfClickable(shape) { onClick() }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(ThemeTileWidth * 0.62f)
                .clip(shape)
                .background(Brush.linearGradient(listOf(c.background, c.accent.copy(alpha = 0.6f), c.secondary.copy(alpha = 0.5f))))
                .border(
                    width = if (selected) 2.5.dp else 1.5.dp,
                    brush = Brush.linearGradient(
                        if (selected) listOf(c.accent, c.secondary) else listOf(c.accent.copy(alpha = 0.7f), c.secondary.copy(alpha = 0.45f))
                    ),
                    shape = shape
                )
        ) {
            thumb?.let {
                androidx.compose.foundation.Image(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            // What it is (its icon), ringed with the colours it uses.
            ThemeBadge(theme, 24.dp, Modifier.align(Alignment.BottomStart).padding(4.dp))
            if (favorite) Text("★", color = Color(0xFFFFD54A), fontSize = 14.sp, modifier = Modifier.align(Alignment.TopStart).padding(4.dp))
            // Keeps its own colours (⊘) or mostly does (◐): Theme look's colour choices won't (fully) change it.
            if (theme.ownColors) {
                Box(
                    Modifier.align(Alignment.BottomEnd).padding(4.dp).size(16.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center
                ) { Text(if (theme.recolorable) "◐" else "⊘", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).padding(4.dp).size(16.dp).clip(CircleShape).background(c.accent),
                    contentAlignment = Alignment.Center
                ) { Text("✓", color = c.background, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Spacer(Modifier.height(4.dp))
        FullText(
            theme.label,
            color = if (selected) ShelfTheme.accent else ShelfTheme.textMuted,
            fontSize = 11.sp, lineHeight = androidx.compose.ui.unit.TextUnit(1.182f, androidx.compose.ui.unit.TextUnitType.Em), maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * Row of still previews, one per theme scene, plus "Follow theme". The previews never animate
 * (Lite on, animate-on-Lite off inside), so a long list costs one draw each.
 */
@Composable
private fun ScenePicker(selected: String?, onPick: (String?) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("ScenePicker")
    val themes = remember { AppTheme.values().toList() }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(ThemeTileGap)) {
        item {
            ScenePickerTile("Follow theme", selected == null, null, onClick = { onPick(null) })
        }
        items(themes.size) { i ->
            val theme = themes[i]
            ScenePickerTile(theme.label, selected == theme.name, theme, onClick = { onPick(theme.name) })
        }
    }
}

/** A scene's still picture, the same as in the theme browser (no live shader per tile); its colours until it is there. */
@Composable
internal fun SceneStill(theme: AppTheme, modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val thumb by produceKeyed(ThemeThumbs.cached(theme), theme, theme) {
        if (value == null) value = ThemeThumbs.get(context, theme)
    }
    Box(modifier.background(Brush.linearGradient(listOf(theme.colors.background, theme.colors.accent.copy(alpha = 0.6f))))) {
        thumb?.let { androidx.compose.foundation.Image(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
    }
}

@Composable
internal fun ScenePickerTile(label: String, selected: Boolean, theme: AppTheme?, /** 862: colours to show instead (top, bottom). */ swatch: List<Color> = emptyList(), onClick: () -> Unit) {
    val shape = uiRounded(10.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(96.dp).shelfClickable(shape) { onClick() }
    ) {
        Box(
            Modifier
                .size(width = 96.dp, height = 56.dp)
                .clip(shape)
                .background(ShelfTheme.colors.surfaceRaised)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) ShelfTheme.accent else winTint(0.15f),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (theme != null) {
                SceneStill(theme, Modifier.fillMaxSize())
                ThemeBadge(theme, 20.dp, Modifier.align(Alignment.BottomStart).padding(3.dp))
            } else if (swatch.size > 1) {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(swatch)))
            } else {
                Icon(Icons.Filled.Palette, null, tint = ShelfTheme.textMuted, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        FullText(
            label,
            color = if (selected) ShelfTheme.accent else ShelfTheme.textMuted,
            fontSize = 11.sp, maxLines = 2, reserve = false,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/** One width and one gap for every theme / scene tile, so the lists line up the same everywhere. */
private val ThemeTileWidth = 96.dp
private val ThemeTileGap = 10.dp

@Composable
private fun SavedArtCard(
    settings: ArtStorageSettings,
    usedBytes: Long,
    missing: Int,
    saveDone: Int,
    saveTotal: Int,
    onSaveAll: () -> Unit,
    onCancel: () -> Unit,
    onClear: () -> Unit,
    onChange: (ArtStorageSettings) -> Unit,
    onClearDetails: () -> Unit,
    onClearAchievements: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("SavedArtCard")
    ShelfCard {
        SectionLabel("Saved on this device")
        LongNote(
            "Covers, wide art, backgrounds, logos, box / disc / spine scans and screenshots are kept on the device as files, " +
                "so they load instantly and work offline. Each one is saved the first time it loads and stays until you clear it — " +
                "Android, updates and restarts never remove it."
        )
        Spacer(Modifier.height(10.dp))
        val usedMb = usedBytes / (1024 * 1024)
        Text(
            "Using " + formatMb(usedMb.toInt()) + " of " + (if (settings.unlimited) "unlimited" else formatMb(settings.maxMegabytes)) + when {
                saveTotal > 0 -> " · saving $saveDone / $saveTotal"
                missing > 0 && com.shelf.launcher.data.ArtStorage.nearlyFull(usedBytes, settings.maxBytes) ->
                    " · full, $missing images not saved (raise the size below)"
                missing > 0 -> " · $missing images not saved yet"
                missing == 0 -> " · everything saved"
                else -> ""
            },
            color = ShelfTheme.colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        if (saveTotal > 0) TaskProgressLine(saveDone, saveTotal)
        Spacer(Modifier.height(12.dp))
        ChipFlow {
            if (saveTotal > 0) {
                Chip("Stop", accent = false, onClick = onCancel)
            } else {
                Chip("Save all now", onClick = onSaveAll)
            }
            Chip("Clear saved art", accent = false, onClick = onClear)
        }
        Spacer(Modifier.height(10.dp))
        MutedNote(
            "Game details (summaries, scores, playtimes) and RetroAchievements data (profile, progress, " +
                "awards, achievement lists) are saved too, and refreshed whenever you're online."
        )
        Spacer(Modifier.height(10.dp))
        ChipFlow {
            Chip("Clear saved details", accent = false, onClick = onClearDetails)
            Chip("Clear achievement data", accent = false, onClick = onClearAchievements)
        }
        Spacer(Modifier.height(14.dp))
        SectionLabel("Space it may use")
        ChipFlow {
            listOf(
                256 to "250 MB", 512 to "500 MB", 1024 to "1 GB", 2048 to "2 GB", 4096 to "4 GB",
                8192 to "8 GB", 16384 to "16 GB", 32768 to "32 GB",
                com.shelf.launcher.data.ArtStorageSettings.UNLIMITED to "Unlimited"
            ).forEach { (mb, label) ->
                Chip(label, accent = settings.maxMegabytes == mb) { onChange(settings.copy(maxMegabytes = mb)) }
            }
        }
        FormGap(4f)
        MutedNote(
            if (settings.unlimited) "No limit: everything stays until you clear it (only the device's free space limits it)."
            else "When full, new images aren't saved (the saved ones stay); raise the size to save the rest."
        )
    }
    Spacer(Modifier.height(12.dp))
    SwitchRow(
        icon = Icons.Filled.Refresh,
        title = "Save new artwork automatically",
        subtitle = "After scraping and at startup, only images not saved yet. Images the server refuses are tried again after a few days; it stops when the store is full.",
        checked = settings.autoSave,
        onChange = { onChange(settings.copy(autoSave = it)) }
    )
    // Update 190.
    Spacer(Modifier.height(12.dp))
    SwitchRow(
        icon = Icons.Filled.Refresh,
        title = "Keep getting artwork in the background",
        subtitle = "Artwork keeps downloading while you play, use another app or the screen is off — a quiet notification shows the count while it runs. Off: it waits until you're back in Voltcap.",
        checked = com.shelf.launcher.data.Features.artInBackground.state.value,
        onChange = { com.shelf.launcher.data.Features.artInBackground.value = it }
    )
    Spacer(Modifier.height(12.dp))
    SwitchRow(
        icon = Icons.Filled.Refresh,
        title = "Save game details automatically",
        subtitle = "Fetches every game's summary, score and playtimes in the background once a details source is connected.",
        checked = settings.autoSaveDetails,
        onChange = { onChange(settings.copy(autoSaveDetails = it)) }
    )
    // Update 114: every game's spine (its box scans) from ScreenScraper, not only as the shelf comes to it.
    Spacer(Modifier.height(12.dp))
    SwitchRow(
        icon = Icons.Filled.Refresh,
        title = "Scrape spines for every game",
        subtitle = "Looks up each game's box scans on ScreenScraper in the background (its spine, full box and disc), so the Shelf, " +
            "TV room and the Spines look show the game's own spine everywhere. Off: looked up only as a game comes on screen.",
        checked = com.shelf.launcher.data.Features.spineScrape.state.value,
        onChange = { com.shelf.launcher.data.Features.spineScrape.value = it; if (it) com.shelf.launcher.data.SpineScrape.run?.invoke(false) }
    )
    FormGap(8f)
    val spineProgress = com.shelf.launcher.data.SpineScrape.progress
    ChipFlow {
        if (spineProgress != null) {
            Chip("Spines ${spineProgress.first} / ${spineProgress.second} · Stop", accent = false) { com.shelf.launcher.data.SpineScrape.stop?.invoke() }
        } else {
            Chip("Scrape spines now", accent = false) { com.shelf.launcher.data.SpineScrape.run?.invoke(true) }
            // Update 141.
            Chip("Only the missing real covers", accent = false) { com.shelf.launcher.data.SpineScrape.runMissingReal?.invoke() }
        }
    }
    FormGap(4f)
    MutedNote("Scrape spines now: every game without its own spine is asked again, even ones asked recently. Only the missing real covers: just the games with no box scan, disc / cartridge or full box yet (cases, discs, cartridges, spines) — the others aren't touched. Both need ScreenScraper (Settings › Accounts).")
    // Update 205: what the real-media look-ups found, kind by kind, and what's saved on the device.
    Spacer(Modifier.height(12.dp))
    RealMediaReport()
}

/**
 * Update 205: Settings › Metadata › Scraping › Real media. While a real-media look-up runs: the game and console being
 * looked up, games done / to do, and each kind of picture counted on its own (found, none on ScreenScraper), plus the
 * games ScreenScraper doesn't know and the look-ups that failed, with why. After: the same, marked finished. And the
 * library's own count — what every game has and how much of it is saved on the device (Count) — with Save them all.
 */
@Composable
private fun RealMediaReport() {
    val R = com.shelf.launcher.data.ScanReport
    SectionLabel("Real media")
    val running = R.running
    val total = R.total
    if (running || R.finishedAt > 0L) {
        val head = if (running) {
            "Looking up" + (R.console?.let { " $it" } ?: "") + " — ${R.done} / $total games" + (R.game?.let { " · $it" } ?: "")
        } else "Finished — ${R.done} / $total games looked up"
        FullText(head, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
        if (running) TaskProgressLine(R.done, total)
        Spacer(Modifier.height(6.dp))
        val found = R.found; val none = R.none
        R.KINDS.forEach { (label, name) ->
            val f = found[label] ?: 0; val n = none[label] ?: 0
            if (f > 0 || n > 0) FullText(
                "$name: $f found" + (if (n > 0) ", $n none on ScreenScraper" else ""),
                color = ShelfTheme.textMuted, fontSize = 12.sp, reserve = false
            )
        }
        if (R.unknown > 0) Text("${R.unknown} game" + (if (R.unknown == 1) "" else "s") + " not on ScreenScraper (or no sure match)", color = ShelfTheme.textMuted, fontSize = 12.sp)
        if (R.failed > 0) Text(
            "${R.failed} look-up" + (if (R.failed == 1) "" else "s") + " failed: " + R.failReasons.entries.joinToString(", ") { "${it.key} (${it.value})" } +
                " — Only the missing real covers asks them again.",
            color = com.shelf.launcher.ui.theme.Ds.warning, fontSize = 12.sp, lineHeight = 15.sp
        )
    } else {
        MutedNote("Nothing looked up since Voltcap started. The counts show here while Scrape spines now, Only the missing real covers or Fetch everything missing run.")
    }
    Spacer(Modifier.height(8.dp))
    val lib = R.library
    if (lib != null) {
        Text("In your library: ${lib.scanned} of ${lib.games} games have real media", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        R.KINDS.forEach { (label, name) ->
            val h = lib.have[label] ?: 0
            if (h > 0) FullText("$name: $h · ${lib.saved[label] ?: 0} saved on the device", color = ShelfTheme.textMuted, fontSize = 12.sp, reserve = false)
        }
    }
    ChipFlow {
        Chip("Count", accent = false) { R.count?.invoke() }
        Chip("Save them all on the device", accent = false) { R.saveAll?.invoke() }
    }
    FormGap(4f)
    MutedNote("Count: what every game has, read from what's saved (no look-ups). Pictures not saved on the device load over the network the first time they're shown. Save them all: every game's real media the looks use (fronts, backs, spines, cartridges, discs, labels) — it can be a lot; it stops when the art store is full.")
}

/** Update 119: a background job's progress as a bar that fills up (scraping, saving art). */
@Composable
internal fun TaskProgressLine(done: Int, total: Int) {
    val f by androidx.compose.animation.core.animateFloatAsState(
        if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f, androidx.compose.animation.core.tween(400), label = "task"
    )
    Spacer(Modifier.height(8.dp))
    Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(ShelfTheme.accent.copy(alpha = 0.2f))) {
        Box(Modifier.fillMaxWidth(f).fillMaxHeight().background(ShelfTheme.accent))
    }
}

// ---- Appearance extras ----

internal val ACCENT_CHOICES = listOf(
    0xFFE8A33D, 0xFFFF6B6B, 0xFFFF4FA3, 0xFFC77DFF, 0xFF7C83FF, 0xFF4C8DFF,
    0xFF3DD6F5, 0xFF2EC4B6, 0xFF7FD17F, 0xFFC6E377, 0xFFFFD166, 0xFFFFFFFF
).map { it.toInt() }

internal val BACKGROUND_CHOICES = listOf(
    0xFF000000, 0xFF0C0D11, 0xFF101418, 0xFF0B1220, 0xFF120A1E, 0xFF0B0F0C, 0xFF1A0F0B, 0xFF121212
).map { it.toInt() }


/**
 * Settings › Home › Layout options: everything about where the games sit in the home layout in use — the row's
 * place, the game you're on, the carousel, each layout's own options, card size and spacing. How the games are drawn
 * is Settings › Game look; picking the layout is Home › Layout & presets.
 */
@Composable
private fun LayoutOptionsCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    val tileLayout = appearance.homeLayout == com.shelf.launcher.data.HomeLayout.TILES
    ShelfCard {
        SectionLabel(appearance.homeLayout.label)
        MutedNote("The options of the layout in use. Another layout: Home › Layout & presets. Each layout keeps its own card size and spacing.")
        Spacer(Modifier.height(8.dp))
        // Update 480 (C2): this layout's own colours over the theme's.
        LayoutColorsGroup(appearance.homeLayout)
        // Update 358 (Toni): Tile home's Switch style, on by default (TileSwitch.kt); off is Tile home as before.
        if (tileLayout) {
            val F = com.shelf.launcher.data.Features
            // Update 847 (owner's picture): the big tall cover with the name beside it (TileBig.kt).
            SwitchRow(
                Icons.Filled.ViewCarousel, "Big cover",
                "The game you're on as a big tall cover with its name and play time beside it, the others smaller next to it, and your round buttons at the top. Off: square tiles.",
                F.tileBig.state.value, { F.tileBig.value = it }
            )
            FormGap(8f)
            // (867, D770: always here. It was shown with Big cover only, so a search for it found nothing to light.)
            val big = F.tileBig.state.value
            SwitchRow(
                Icons.Filled.Folder, "Collections as folders",
                "Your own collections stand between the games as folders, in All games. A opens one, B goes back." + if (big) "" else " Turning this on turns on Big cover too.",
                big && F.tileFolders.state.value, { F.tileFolders.value = it; if (it) F.tileBig.value = true }
            )
            FormGap(8f)
            FoldGroup(
                "Switch style", key = "lo_tile_switch", startOpen = true,
                summary = if (F.tileSwitch.state.value) "On" else "Off: Tile home's own look"
            ) {
                SwitchRow(
                    Icons.Filled.SportsEsports, "Switch style",
                    "Tile home dressed like a console home menu. Off: Tile home's own look as before. Your round buttons keep their size.",
                    F.tileSwitch.state.value, { F.tileSwitch.value = it }
                )
                FormGap(8f)
                // Update 480 (D257).
                SwitchRow(
                    Icons.Filled.Info, "Game facts under the tiles",
                    "With the tiles in the middle and no round buttons under them: the console, time played, last played and achievements of the game you're on, and slightly bigger tiles.",
                    F.tileInfoStrip.state.value, { F.tileInfoStrip.value = it }
                )
                FormGap(8f)
                if (F.tileSwitch.state.value) {
                    SwitchRow(
                        Icons.Filled.Wallpaper, "Plain background",
                        "A calm grey behind the tiles. Off: the background you picked shows again (game art, the gameplay clip, your wallpaper or a theme), with the tiles over it.",
                        F.tileSwitchPlain.state.value, { F.tileSwitchPlain.value = it }
                    )
                    FormGap(8f)
                    SwitchRow(
                        Icons.Filled.Person, "Profiles top-left",
                        "Every profile's picture in the top-left corner, the one playing ringed. Tap them to switch who's playing.",
                        F.tileSwitchProfiles.state.value, { F.tileSwitchProfiles.value = it }
                    )
                    FormGap(8f)
                    SwitchRow(
                        Icons.Filled.CropFree, "Thin focus frame",
                        "A thin bright frame that gently pulses round the game you're on, instead of the thick glowing ring.",
                        F.tileSwitchFrame.state.value, { F.tileSwitchFrame.value = it }
                    )
                    FormGap(8f)
                    SwitchRow(
                        Icons.Filled.HorizontalRule, "Hint bar",
                        "A thin line across the bottom over the button hints (while the button legend is shown).",
                        F.tileSwitchHints.state.value, { F.tileSwitchHints.value = it }
                    )
                }
            }
        }
        // Update 148: the page in folds (it was one long scroll): the game window, background & names, the carousel.
        FoldGroup(
            "Game window", key = "lo_window",
            summary = if (com.shelf.launcher.data.Features.gameWindow.state.value) "On" + (if (com.shelf.launcher.data.Features.winBanner.state.value) " · Banner page" else "") + " · what it shows" else "Off: A starts the game"
        ) {
        // Update 113: the game window, every layout (its look follows the layout).
        SwitchRow(
            Icons.Filled.OpenInNew, "Game window",
            "A or a tap on the game you're on opens a window in this layout's own style on the main screen: Play, Details, Back. " +
                "Off: A starts the game straight away (the details stay on the details hotkey and the game's options).",
            com.shelf.launcher.data.Features.gameWindow.state.value, { com.shelf.launcher.data.Features.gameWindow.value = it }
        )
        // Update 119: the classic details window instead (this layout only), the window's colours and what it shows.
        if (com.shelf.launcher.data.Features.gameWindow.state.value) {
            val F = com.shelf.launcher.data.Features
            // Update 421: the same choices as R1 › Popup (PopupStyle.offered), not just own / classic, so the two never disagree.
            val lname = appearance.homeLayout.name
            F.popupStyleByLayout.state.value; F.classicWindowLayouts.state.value // (re-read on change)
            val setHere = androidx.compose.ui.platform.LocalView.current
            val offered = PopupStyle.offered(lname, PopupStyle.hasRowNow(runCatching { setHere.display?.displayId }.getOrNull() ?: -1))
            val choices: Array<PopupStyle?> = (listOf<PopupStyle?>(null) + offered).toTypedArray()
            val chosen: PopupStyle? = if (PopupStyle.isOwnChoice(lname) || PopupStyle.opensClassic(lname)) PopupStyle.current(lname) else null
            RowChoice("In ${appearance.homeLayout.label}, A opens", choices, chosen, { st -> if (st == null) "Default (${PopupStyle.globalDefault().short})" else st.label }) { st ->
                if (st == null) PopupStyle.useDefault(lname) else PopupStyle.set(lname, st)
            }
            MutedNote("Now: ${PopupStyle.current(lname).label} — ${PopupStyle.describe(PopupStyle.current(lname))}" + (if (PopupStyle.isOwnChoice(lname)) " (chosen for this layout; R1 › Popup shows the same list)." else " (the default for every layout below).") +
                (if (offered.none { PopupStyle.rowStyle(it) }) " The row styles are hidden: this layout has no row with the game you're on." else ""))
            FormGap(12f)
            // Update 330: the layouts with a window of their own (WinScenes.kt) — it, or the standard window in their colours.
            if (winSceneFor(appearance.homeLayout) != null) {
                RowChoice("${appearance.homeLayout.label}'s window", arrayOf(true, false), F.winScenes.state.value, { if (it) "Built into the layout" else "Standard window" }) { F.winScenes.value = it }
                // (Update 346: say so when a choice for every layout below is what opens instead — it isn't changed for you.)
                val overriding = when {
                    F.winMotion.state.value == com.shelf.launcher.data.Features.WinMotion.SHARED -> "\"Its motion: Shared move\""
                    F.winMotion.state.value != com.shelf.launcher.data.Features.WinMotion.NONE -> "\"Its motion: ${F.winMotion.state.value.label}\" (where the layout has a row to open; else the style below)"
                    F.winBanner.state.value -> "\"Its style: Banner page\""
                    else -> null
                }
                if (overriding != null && F.winScenes.state.value && !PopupStyle.isOwnChoice(appearance.homeLayout.name)) MutedNote("Opens instead: $overriding, the default for all layouts below. Pick Own for ${appearance.homeLayout.label} in R1 › Popup, or set the default to Off / The layout's own.")
            }
            // Update 146: the banner page — one look for every layout (art banner, Play strip, tabs).
            RowChoice("Its style (default for all layouts)", arrayOf(false, true), F.winBanner.state.value, { if (it) "Banner page" else "The layout's own" }) { F.winBanner.value = it }
            // Update 249 (#119): the window as a move of the home screen itself (RowRevealWindow.kt).
            RowChoice("Its motion (default for all layouts)", com.shelf.launcher.data.Features.WinMotion.values(), F.winMotion.state.value, { it.label }) { F.winMotion.value = it }
            MutedNote("The row opens up: the row with the game you're on rises into its page, the cover growing to its left. Row reveal: the art and the game stay where they are; the other games fade, the name rises, Play / Continue and the buttons slide down and the details appear. Shared move: the art stays, the row drops away, the category, the name and its play time travel to their places on the page and the rest fades in. Off: the style above.")
            FormGap(12f)
            RowChoice("Its colours (all layouts)", com.shelf.launcher.data.Features.WinColors.values(), F.gameWindowColors.state.value, { it.label }) { F.gameWindowColors.value = it }
            MutedNote("The game's colours come from its cover; the layout's own keeps each layout's look as it was.")
            FormGap(12f)
            // Update 125: what the window shows and where, for this layout on its own.
            SectionLabel("What it shows and where (${appearance.homeLayout.label})")
            MutedNote("On the picture, by the game's name, under the buttons, or off. Play / Continue is always the first button. The ⚙ and 🏆 buttons turn the window to the game's options and achievements.")
            FormGap(12f)
            val plan = WinPlan.of(appearance.homeLayout)
            WinPart.values().forEach { p ->
                RowChoice(p.label, WinSlot.values(), plan[p] ?: WinSlot.OFF, { it.label }) { WinPlan.set(appearance.homeLayout, p, it) }
            }
            // Update 122: disc games as their case with the disc half out of it (the default), or the disc alone.
            if ((plan[WinPart.MEDIA] ?: WinSlot.OFF) != WinSlot.OFF) SwitchRow(
                Icons.Filled.Album, "Case with the disc",
                "Disc games show their case with the disc half out of it, spinning. Off: the disc alone. Cartridges stay cartridges.",
                F.gameWindowCase.state.value, { F.gameWindowCase.value = it }
            )
        }
        }
        // (0.6.17: "Background & game names" went — the background picture is set per layout in Theme › Background ›
        // Background picture, the names in Home › Name & logo, with "Save changes for: Only this layout" there.)
        Spacer(Modifier.height(8.dp))
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.TV) {
            MutedNote(
                "The game you're on plays on an old TV: its video clip (ScreenScraper), else its screenshots in turn, else its art — " +
                    "in a lit room. The console's banner above, Volt on the TV, the story and facts under it."
            )
            Spacer(Modifier.height(8.dp))
            RowChoice("Games beside the TV", TvRoom.Games.values(), com.shelf.launcher.data.Features.tvRoomGames.state.value, { it.label }) {
                com.shelf.launcher.data.Features.tvRoomGames.value = it
            }
            if (com.shelf.launcher.data.Features.tvRoomGames.state.value == TvRoom.Games.SPINES) {
                MutedNote("The games show as R1 › Look picks: covers, wide capsules, cases, cartridges and discs. The Spines look shows the cases turned to their spines.")
            }
            // Update 129: what the game you're on shows once pulled out of the shelf (shared with the Game shelf).
            if (com.shelf.launcher.data.Features.tvRoomGames.state.value == TvRoom.Games.SHELF) {
                RowChoice("Pulled out, it shows", com.shelf.launcher.data.Features.ShelfPulled.values(), com.shelf.launcher.data.Features.shelfPulled.state.value, { it.label }) {
                    com.shelf.launcher.data.Features.shelfPulled.value = it
                }
            }
            if (com.shelf.launcher.data.Features.tvRoomGames.state.value == TvRoom.Games.CAROUSEL) {
                MutedNote("The game you're on big in the middle and lit up, the next ones each side smaller and behind it. ◀ ▶ move.")
                FormGap(12f)
                RowChoice(
                    "Games each side", arrayOf(1, 2, 3, 4, 5, 0),
                    if (com.shelf.launcher.data.Features.carouselEdge.state.value) 0 else com.shelf.launcher.data.Features.tvCarouselSide.state.value,
                    { if (it == 0) "To the edge" else it.toString() }
                ) {
                    // (Update 119: "To the edge" — games all the way to the screen's edges.)
                    com.shelf.launcher.data.Features.carouselEdge.value = it == 0
                    if (it > 0) com.shelf.launcher.data.Features.tvCarouselSide.value = it
                }
                // Update 129: how big the carousel's games are (every carousel).
                PercentSlider(
                    "Game size", com.shelf.launcher.data.Features.carouselSize.state.value,
                    { com.shelf.launcher.data.Features.carouselSize.value = (it / 5) * 5 }, min = 60, max = 200, valueText = { "$it %" }
                )
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    Icons.Filled.ViewInAr, "Tilt the other games",
                    "The games aside turn, like pages. Off: they face you.",
                    com.shelf.launcher.data.Features.tvCarouselTilt.state.value, { com.shelf.launcher.data.Features.tvCarouselTilt.value = it }
                )
                CarouselTiltChoices()
            }
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                Icons.Filled.Title, "Names under the games",
                "Each cartridge / disc / box beside the TV with the game's name under it.",
                com.shelf.launcher.data.Features.tvRoomNames.state.value, { com.shelf.launcher.data.Features.tvRoomNames.value = it }
            )
            FormGap(8f)
            // Update 107.
            SwitchRow(
                Icons.Filled.Title, "Game info under the TV",
                "The game's info strip on the floor under the set, so the games beside it get the whole height. Off: under the games.",
                com.shelf.launcher.data.Features.tvInfoUnder.state.value, { com.shelf.launcher.data.Features.tvInfoUnder.value = it }
            )
            FormGap(8f)
            SwitchRow(
                Icons.Filled.Title, "Recent badges on the wall",
                "Your recently unlocked achievement badges on the wall between the lamp and the TV, newest at the top.",
                com.shelf.launcher.data.Features.tvRecentBadges.state.value, { com.shelf.launcher.data.Features.tvRecentBadges.value = it }
            )
        }
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) MutedNote(
            "The category as a grid filling the screen. What the cards show (covers, wide capsules, boxes, cartridges / discs…) is Settings › Game look. ◀ ▶ ▲ ▼ move, L2 / R2 change the category."
        )
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) FormGap(10f)
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) SwitchRow(
            Icons.Filled.Apps, "Games as square tiles",
            // (Update 235, #15/#16: Tile home is a layout again — "like", no longer "what used to be".)
            "Every game is its cover as a rounded square tile (like the Tile home), whatever the game look is set to (the focused one grows with a ring).",
            com.shelf.launcher.data.Features.gridTiles.state.value, { com.shelf.launcher.data.Features.gridTiles.value = it }
        )
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) FormGap(8f)
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) {
            RowChoice("The game you're on", com.shelf.launcher.data.Features.GridFocus.values(), com.shelf.launcher.data.Features.gridFocus.state.value, { it.label }) {
                com.shelf.launcher.data.Features.gridFocus.value = it
            }
            MutedNote(
                when (com.shelf.launcher.data.Features.gridFocus.state.value) {
                    com.shelf.launcher.data.Features.GridFocus.LIFT -> "It rises a little and turns slowly left and right."
                    com.shelf.launcher.data.Features.GridFocus.OUTLINE -> "A ring in the theme colour round it, nothing else."
                    com.shelf.launcher.data.Features.GridFocus.GLOW -> "The glow / electric effect from Game look › Cards › Effect, and it grows a little."
                }
            )
        }
        // Update 105: the game size of this layout in %, for every layout (also R1 › Size, hold).
        if (!tileLayout) {
            GameSizeSlider(appearance, onChange)
            Spacer(Modifier.height(8.dp))
        }
        // Update 488 (K1): Tile home's own room between the tiles (100 % = as before).
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.TILES) {
            PercentSlider("Game spacing", com.shelf.launcher.data.Features.tilesSpacing.state.value,
                { com.shelf.launcher.data.Features.tilesSpacing.value = it.coerceIn(50, 250) }, min = 50, max = 250, valueText = { "$it %" })
            Spacer(Modifier.height(8.dp))
        }
        // The style homes (Dashboard, Live tiles, Side menu, Cross menu, Spotlight, Icon bar): each its own options (StyleHomeSettings.kt).
        if (appearance.homeLayout.styleHome) FoldGroup(
            "${appearance.homeLayout.label} options", summary = styleHomeSummary(appearance.homeLayout),
            key = "style_" + appearance.homeLayout.name, startOpen = true
        ) { StyleHomeSettings(appearance.homeLayout) }
        // (Update 104: the Side menu can be a carousel too.)
        if (appearance.homeLayout != com.shelf.launcher.data.HomeLayout.TV && (!appearance.homeLayout.styleHome ||
                appearance.homeLayout == com.shelf.launcher.data.HomeLayout.SIDE ||
                appearance.homeLayout == com.shelf.launcher.data.HomeLayout.STACKS)) { // (Update 159: Case stacks too)
            // Carousel look for this layout (TV room: Games beside the TV › Carousel).
            val layoutName = appearance.homeLayout.name
            val carouselOn = layoutName in com.shelf.launcher.data.Features.carouselLayouts.state.value
            // (Update 148: in a fold of its own.)
            FoldGroup(
                "Carousel", key = "lo_carousel",
                summary = if (carouselOn) "On · " + com.shelf.launcher.data.Features.carouselView.state.value.label else "Off"
            ) {
            SwitchRow(
                Icons.Filled.ViewInAr, "Carousel look",
                if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.HERO) "The covers above and below the selected one turn away from it, like pages."
                else "The game you're on big in the middle, the next ones each side smaller and tucked behind it.",
                carouselOn, { com.shelf.launcher.data.Features.carouselLayouts.toggle(layoutName) }
            )
            FormGap(8f)
            if (carouselOn && appearance.homeLayout != com.shelf.launcher.data.HomeLayout.HERO) {
                RowChoice(
                    "Games each side", arrayOf(1, 2, 3, 4, 5, 0),
                    if (com.shelf.launcher.data.Features.carouselEdge.state.value) 0 else com.shelf.launcher.data.Features.tvCarouselSide.state.value,
                    { if (it == 0) "To the edge" else it.toString() }
                ) {
                    // (Update 119: "To the edge" — games all the way to the screen's edges.)
                    com.shelf.launcher.data.Features.carouselEdge.value = it == 0
                    if (it > 0) com.shelf.launcher.data.Features.tvCarouselSide.value = it
                }
                // Update 129: how big the carousel's games are (every carousel).
                PercentSlider(
                    "Game size", com.shelf.launcher.data.Features.carouselSize.state.value,
                    { com.shelf.launcher.data.Features.carouselSize.value = (it / 5) * 5 }, min = 60, max = 200, valueText = { "$it %" }
                )
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    Icons.Filled.ViewInAr, "Tilt the other games",
                    "The games aside turn, like pages. Off: they face you. (Shared by every carousel.)",
                    com.shelf.launcher.data.Features.tvCarouselTilt.state.value, { com.shelf.launcher.data.Features.tvCarouselTilt.value = it }
                )
                CarouselTiltChoices()
            }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.HERO) FoldGroup("Hero carousel options", summary = "Covers side, card style, transition, dim / blur", startOpen = true) { HeroCarouselSettings() }
        // Update 104: the game info parts (logo, description…) on the other layouts too.
        if (!appearance.homeLayout.styleHome && appearance.homeLayout != com.shelf.launcher.data.HomeLayout.HERO) {
            MoreSettings("Game info on screen") { // (947: Edit Home's + Add has the same parts)
            OverlayPartsChoice(appearance.homeLayout)
            Spacer(Modifier.height(8.dp))
            }
        }
        if (tileLayout) {
            MutedNote(
                "Big square tiles in one row, the name above the one you're on and round buttons under it " +
                    "(▼ to reach them; with the tiles at the bottom the buttons sit above them, ▲). Card size sets the tile size; wide capsules are off in this layout."
            )
            FormGap(12f)
            // (Update 315: Tile home's own place, in the middle by default — the Voltcap row keeps its own.)
            RowChoice("Where the tiles sit", com.shelf.launcher.data.DockPosition.values(), appearance.tileDockPosition, { it.label }) {
                // (Batch 521: a new place drops the row's Edit Home move up / down, as R1's Row tile does.)
                if (it != appearance.tileDockPosition) tileRowPlaceReset(appearance, it)
                onChange(appearance.copy(tileDockPosition = it))
            }
            RowChoice("Game you're on", com.shelf.launcher.data.TileFocus.values(), appearance.tileFocus, { it.label }) {
                onChange(appearance.copy(tileFocus = it))
            }
            Spacer(Modifier.height(6.dp))
            PercentSlider(
                "Tile size",
                ((appearance.tileScale - com.shelf.launcher.data.TILE_SCALE_MIN) * 100) /
                    (com.shelf.launcher.data.TILE_SCALE_MAX - com.shelf.launcher.data.TILE_SCALE_MIN),
                { v ->
                    val pct = com.shelf.launcher.data.TILE_SCALE_MIN +
                        v * (com.shelf.launcher.data.TILE_SCALE_MAX - com.shelf.launcher.data.TILE_SCALE_MIN) / 100
                    onChange(appearance.copy(tileScale = (pct / 5) * 5))
                },
                // The slider runs 0–100 over the size range; show the real size.
                valueText = { v ->
                    "${((com.shelf.launcher.data.TILE_SCALE_MIN + v * (com.shelf.launcher.data.TILE_SCALE_MAX - com.shelf.launcher.data.TILE_SCALE_MIN) / 100) / 5) * 5} %"
                }
            )
            MutedNote("Bigger tiles for small screens. The name, round buttons and category pills grow with them.")
            MutedNote("The round buttons (shown or not, where, colours, size, which ones): Settings › Home › Round shortcuts.")
            MutedNote("The category's name above the tiles: Settings › Categories › On the home screen.")
        }
        if (!tileLayout && !appearance.homeLayout.styleHome) {
            RowChoice("Where the row sits", com.shelf.launcher.data.DockPosition.values(), appearance.dockPosition, { it.label }) {
                onChange(appearance.copy(dockPosition = it))
            }
            // (Update 237, #30: the Voltcap row's no-tiles look, like Hero carousel's Covers beside the hero.)
            if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.CLASSIC) {
                if (settingShows("Other games in the row", more = com.shelf.launcher.data.Features.dockOtherGames.state.value == com.shelf.launcher.data.Features.DockOtherGames.ALL)) {
                val otherGames = com.shelf.launcher.data.Features.dockOtherGames.state.value
                RowChoice("Other games in the row", com.shelf.launcher.data.Features.DockOtherGames.values(), otherGames, { it.label }) {
                    com.shelf.launcher.data.Features.dockOtherGames.value = it
                }
                if (otherGames != com.shelf.launcher.data.Features.DockOtherGames.ALL) MutedNote(
                    if (otherGames == com.shelf.launcher.data.Features.DockOtherGames.NONE)
                        "No cards: just the game's name, its info and the background art. ◀ ▶ (or a swipe where the row was) still moves through the games."
                    else "Only the card of the game you're on, in its usual place; ◀ ▶ still moves through the games. " +
                        "(With the carousel look on, the carousel's own games each side apply.)"
                )
                }
            }
            RowChoice("Game you're on", com.shelf.launcher.data.FocusPosition.values(), appearance.focusPosition, { it.label }) {
                onChange(appearance.copy(focusPosition = it))
            }
            // Update 488 (K1): the Voltcap row's own room between the games (100 % = as before).
            if (settingShows("Spacing", more = com.shelf.launcher.data.Features.rowSpacing.state.value == 100)) {
            if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.CLASSIC) PercentSlider(
                "Game spacing", com.shelf.launcher.data.Features.rowSpacing.state.value,
                { com.shelf.launcher.data.Features.rowSpacing.value = it.coerceIn(50, 300) }, min = 50, max = 300, valueText = { "$it %" }
            )
            if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.CLASSIC) FormGap(6f)
            }
            // "Wide for the first game only" makes sense only with the game you're on at the left end.
            val leftEnd = appearance.focusPosition == com.shelf.launcher.data.FocusPosition.LEFT
            RowChoice(
                "It shows as",
                com.shelf.launcher.data.FocusedCardStyle.values()
                    .filter { leftEnd || it != com.shelf.launcher.data.FocusedCardStyle.FIRST_ONLY }.toTypedArray(),
                appearance.focusedCardStyle, { it.label }
            ) {
                onChange(appearance.copy(focusedCardStyle = it))
            }
            // (Update 141: "first one wide" is a fixed capsule that never rolls out — nothing to choose there.)
            if (appearance.focusedCardStyle == com.shelf.launcher.data.FocusedCardStyle.WIDE) MoreSettings("The wide capsule opening") { CapsuleRevealChoice() }
            // (777: every layout's wide slots follow it, not only this row's wide card.)
            MoreSettings("Missing wide artwork · Whole covers") { MissingArtChoice() }
            if (appearance.focusedCardStyle == com.shelf.launcher.data.FocusedCardStyle.FIRST_ONLY) {
                MutedNote(
                    if (leftEnd) "The first game of the row (the one you played last, with the usual sort) is a fixed wide " +
                        "capsule at the left that stays put; the others scroll as covers next to it. (In a looping row it unfolds only while you're on it.)"
                    else "Only works with the game you're on at the left end — in the middle every game unfolds."
                )
            }
        }
        if (appearance.homeLayout != com.shelf.launcher.data.HomeLayout.HERO && appearance.homeLayout != com.shelf.launcher.data.HomeLayout.TV && !appearance.homeLayout.styleHome) {
            FormGap(6f)
            RowChoice(
                if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) "Card size (how many fit across)" else "Card size",
                com.shelf.launcher.data.CardSize.values(), appearance.cardSize, { it.label }
            ) {
                onChange(appearance.copy(cardSize = it))
            }
            if (appearance.homeLayout == com.shelf.launcher.data.HomeLayout.CLASSIC || appearance.homeLayout == com.shelf.launcher.data.HomeLayout.TILES ||
                appearance.homeLayout == com.shelf.launcher.data.HomeLayout.GRID) {
                val layout = appearance.homeLayout
                val now = com.shelf.launcher.data.Features.rowGamesFor(layout)
                val choices = if (layout == com.shelf.launcher.data.HomeLayout.GRID) arrayOf(0, 3, 4, 5, 6, 7, 8, 10) else arrayOf(0, 3, 4, 5, 6, 7, 8, 10, 12)
                RowChoice(if (layout == com.shelf.launcher.data.HomeLayout.GRID) "Games per row" else "Games across the screen", choices, now, { if (it == 0) "Auto" else it.toString() }) {
                    com.shelf.launcher.data.Features.setRowGames(layout, it)
                }
                // (Batch 520, K1: the Game grid's room between the cards, 100 % = as before.)
                if (layout == com.shelf.launcher.data.HomeLayout.GRID) PercentSlider(
                    "Game spacing", com.shelf.launcher.data.Features.gridSpacing.state.value,
                    { com.shelf.launcher.data.Features.gridSpacing.value = it.coerceIn(50, 250) }, min = 50, max = 250, valueText = { "$it %" }
                )
                MutedNote(
                    if (now == 0) "Auto: as many as fit at the card size above."
                    else "$now games across: the card size follows from it" + (if (layout == com.shelf.launcher.data.HomeLayout.CLASSIC) " (the wide game you're on counts as one)." else ".")
                )
            }
        }
        if (settingShows("Spacing", more = appearance.infoSpacing == com.shelf.launcher.data.InfoSpacing.TIGHT)) {
        FormGap(6f)
        RowChoice("Space between categories, name and row", com.shelf.launcher.data.InfoSpacing.values(), appearance.infoSpacing, { it.label }) {
            onChange(appearance.copy(infoSpacing = it))
        }
        }
        if (settingShows("Other games tilt away", more = !appearance.tiltOthers)) {
        RowChoice("Other games tilt away while scrolling", arrayOf(false, true), appearance.tiltOthers, { if (it) "On" else "Off" }) {
            onChange(appearance.copy(tiltOthers = it))
        }
        }
    }
    // Update 119: this layout's own animations, with its other options (they were under Home › Animations).
    Spacer(Modifier.height(12.dp))
    MoreSettings("Animations in this layout") { ShelfCard { LayoutAnimChoices(appearance.homeLayout, appearance.heroMotion) } }
}

/**
 * Settings › Game look › Covers, cases & discs: what every game is drawn as, the same in every home layout, and the
 * switches that go with it (discs for all, cases, templates, games from several consoles).
 * Update 202: the four main looks and their choices first (GameLookPicker), the finer options in "More look options".
 */
@Composable
private fun GameMediaCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    ShelfCard {
        GameLookPicker(appearance, onChange)
        Spacer(Modifier.height(12.dp))
        val artNow = appearance.cardArtType
        MoreSettings("Categories with several consoles") {
        // Lists that mix consoles: one size for every card by default.
        RowChoice("Categories with several consoles", com.shelf.launcher.ui.MixedArt.values(), com.shelf.launcher.data.Features.mixedArt.state.value, { it.label }) {
            com.shelf.launcher.data.Features.mixedArt.value = it
        }
        MutedNote(
            when (com.shelf.launcher.data.Features.mixedArt.state.value) {
                com.shelf.launcher.ui.MixedArt.BASIC -> "Where the games come from several consoles (Recently played, Favorites, a mixed category…) box art, cartridges and discs stay as picked, each in its own shape, fitted to the same slot."
                com.shelf.launcher.ui.MixedArt.AS_CHOSEN -> "Mixed lists use the game look above as it is: each console's own cartridge / disc shape, so sizes can differ."
                com.shelf.launcher.ui.MixedArt.COVER -> "Every game in a mixed list as its cover."
                com.shelf.launcher.ui.MixedArt.CAPSULE -> "Every game in a mixed list as its wide capsule."
                com.shelf.launcher.ui.MixedArt.DISC -> "Every game in a mixed list as a CD (the PS2 CD's size). Cartridge games get a plain CD with their cartridge label on it."
                com.shelf.launcher.ui.MixedArt.CARTRIDGE -> "Every game in a mixed list as a cartridge. Disc games get a plain generic cartridge (the Game Boy shell without its branding) with their disc label on it."
            }
        )
        }
        // Update 202: the finer options (what spines, cases and cartridges look like up close, per console) in a fold under
        // the look's choices, so the page starts with what matters; the switches the choices now set are gone from it.
        Spacer(Modifier.height(10.dp))
        FoldGroup("More look options", summary = "Spines, case shapes and backs, cartridge backs, regions, moving discs", key = "look_more") {
        // Update 147: one style for every spine (Spines look, Game shelf, the carousels' spines).
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Matching spines",
            subtitle = "On: every game's spine is Voltcap's spine of its console with the game's name, so they all look alike. Off (default): a game's real spine scan when it has one.",
            checked = com.shelf.launcher.data.Features.spinesOwn.state.value,
            onChange = { com.shelf.launcher.data.Features.spinesOwn.value = it }
        )
        // Update 391: how physical every upright spine looks (one pref, also in Game shelf's settings).
        Spacer(Modifier.height(10.dp))
        RowChoice("Spine depth", com.shelf.launcher.data.Features.SpineDepth.values(), com.shelf.launcher.data.Features.spineDepth.state.value, { it.label }) {
            com.shelf.launcher.data.Features.spineDepth.value = it
        }
        MutedNote("Bevelled edges, a rounded back and a shadow where the spine stands on the shelf, over the spine's own picture. Off: flat.")
        // Update 169: the cases take the cover's shape.
        Spacer(Modifier.height(10.dp))
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Steam / Android cases fit the cover",
            subtitle = "On (default): Voltcap's Steam and Android cases take the shape of the game's cover — the band on top stays, the window grows or shrinks to the cover, so it fills it with no bars beside it. Off: one case shape for all, the cover fitted into it.",
            checked = com.shelf.launcher.data.Features.ownCaseFit.state.value,
            onChange = { com.shelf.launcher.data.Features.ownCaseFit.value = it }
        )
        FormGap(8f)
        // Update 847 (on since the owner saw the side by side: CLAUDE.md R25).
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Console look for games without a cover",
            subtitle = "On (default): a case with no cover comes in its console's colours, with the game's name in big letters and a picture of the console. Off: one plain colour with the name.",
            checked = com.shelf.launcher.data.Features.caseConsoleFront.state.value,
            onChange = { com.shelf.launcher.data.Features.caseConsoleFront.value = it }
        )
        FormGap(8f)
        // 848 (D185). (877: only without the labels laid out like the real ones - those fill the whole sticker already.)
        if (!RealLabels.on) {
            SwitchRow(
                icon = Icons.Filled.ViewWeek,
                title = "Full stickers on Game Boy Advance cartridges",
                subtitle = "For games without a picture of their real label. On: the sticker is as big as the real one, the whole cover in its middle and the cover's colours beside it. Off (default): a narrow sticker as wide as the cover.",
                checked = com.shelf.launcher.data.Features.gbaFullLabel.state.value,
                onChange = { com.shelf.launcher.data.Features.gbaFullLabel.value = it }
            )
            FormGap(8f)
        }
        // 859.
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Realistic cartridge shapes",
            subtitle = "On (default): the cartridges Voltcap draws have the real ones' shape, grooves and light. Off: the simpler drawings. Pictures of real cartridges stay as they are.",
            checked = com.shelf.launcher.data.Features.litCarts.state.value,
            onChange = { com.shelf.launcher.data.Features.litCarts.value = it }
        )
        // 873.
        if (com.shelf.launcher.data.Features.litCarts.state.value) {
            FormGap(8f)
            SwitchRow(
                icon = Icons.Filled.ViewWeek,
                title = "Labels laid out like the real ones",
                subtitle = "On (default): the picture fills the whole sticker, with the logo and the strips that console's stickers have. Off: the cover in the middle of the sticker. Pictures of real labels stay as they are.",
                checked = com.shelf.launcher.data.Features.realLabels.state.value,
                onChange = { com.shelf.launcher.data.Features.realLabels.value = it }
            )
        }
        // 879.
        FormGap(8f)
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Case sides like the real ones",
            subtitle = "For games without a picture of their real side. On (default): the sides of cases and boxes are laid out as that console's real ones, with the game's own logo and colours. Off: the simple side with the name. Pictures of real sides stay as they are.",
            checked = com.shelf.launcher.data.Features.caseSpines.state.value,
            onChange = { com.shelf.launcher.data.Features.caseSpines.value = it }
        )
        FormGap(8f)
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Console cases fit the cover too",
            subtitle = "On: the consoles' case templates (Game look › More look options) take the cover's shape as well. Off (default): they keep the real case's shape and size.",
            checked = com.shelf.launcher.data.Features.allCaseFit.state.value,
            onChange = { com.shelf.launcher.data.Features.allCaseFit.value = it }
        )
        FormGap(8f)
        // Update 170.
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Printed case backs",
            subtitle = "On (default): turning an opened game's 3D case round shows a back printed like a real one — its console's back cover (barcode, seals, rating box) over the game's art, with its screenshots and description. A game with its back scanned shows the scan. Off: plain plastic.",
            checked = com.shelf.launcher.data.Features.printedBacks.state.value,
            onChange = { com.shelf.launcher.data.Features.printedBacks.value = it }
        )
        FormGap(8f)
        // Update 305: the generated backs' age rating and the cardboard boxes' other sides.
        RowChoice(
            "Age rating on generated backs", com.shelf.launcher.data.Features.BackRating.values(),
            com.shelf.launcher.data.Features.backRating.state.value, { it.label }
        ) { com.shelf.launcher.data.Features.backRating.value = it }
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Another rating when that one isn't known",
            subtitle = "On (default): when the chosen body has no rating for a game, another body's (USK, PEGI, ESRB…) is printed, with its name. Off: only the chosen body's.",
            checked = com.shelf.launcher.data.Features.backRatingOthers.state.value,
            onChange = { com.shelf.launcher.data.Features.backRatingOthers.value = it }
        )
        FormGap(8f)
        LongNote("A rating is printed only when it was found for that very game — Steam's store record for a Steam game, the game's ScreenScraper record for a ROM — as plain text (\"USK 16\"), not the rating body's own symbol. Nothing is guessed: no rating found, none printed. Android apps have no public rating source, so none. Backs printed from a console's own back template keep that template's print and get nothing added.")
        FormGap(12f)
        RowChoice(
            "Box sides (cardboard boxes)", com.shelf.launcher.data.Features.BoxSides.values(),
            com.shelf.launcher.data.Features.boxSides.state.value, { it.label }
        ) { com.shelf.launcher.data.Features.boxSides.value = it; com.shelf.launcher.data.Features.boxSidesChosen.value = true }
        MutedNote("A cardboard box's right side, top and bottom — a real scan of that side or your own picture of it (Artwork & details › Box right side / top / bottom) always comes first. Plain colour from the box art (default): every other side in one colour taken from the cover's artwork, on card, nothing printed. Fill missing sides: a print made from the game's title, its console's logo and its box's colours. Authentic only: only pictures you've marked as a real packaging scan. Plain cardboard: plain card. The box's size and shape never change.")
        FormGap(12f)
        // (Update 319, Toni: the printed sides on or off, and when off each side in the cover's colours, or not.)
        if (com.shelf.launcher.data.Features.boxSides.state.value.let { it != com.shelf.launcher.data.Features.BoxSides.FILL && it != com.shelf.launcher.data.Features.BoxSides.COLOUR }) {
            val colored = com.shelf.launcher.data.Features.boxSideColors.state.value
            SectionLabel("Sides in the cover's colours")
            ChipFlow {
                listOf("RIGHT" to "Right side", "TOP" to "Top", "BOTTOM" to "Bottom").forEach { (id, label) ->
                    val on = id in colored
                    Chip((if (on) "✓ " else "") + label, accent = on) {
                        com.shelf.launcher.data.Features.boxSideColors.value = if (on) colored - id else colored + id
                    }
                }
            }
            FormGap(4f)
            MutedNote("A side with no picture of its own takes the colour of the cover's edge that meets it, as a real box's print carries on round its corners. Off: plain card.")
        }
        // (Update 195's "Authentic drawn cartridges" switch stood here. Update 202: it's Cartridges & discs › Cartridge ›
        // "Real shell for each console" now, which sets it. Any game can still go on any shell: its menu › Cartridge shell…)
        // Update 200: the cartridges' backs.
        RowChoice(
            "Cartridge backs", com.shelf.launcher.data.Features.CartBackStyle.values(),
            com.shelf.launcher.data.Features.cartBackStyle.state.value, { it.label }
        ) { com.shelf.launcher.data.Features.cartBackStyle.value = it }
        MutedNote("Turn a drawn cartridge round to see its back: its screws, connector and panels as on the real one, with the maker's moulded text and stickers — or plain, without any console's branding (a game on another console's shell is plain by default).")
        FormGap(10f)
        // Update 462: the photo-made shells (PhotoShells).
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Photo-real Game Boy paks",
            subtitle = "On (default): a drawn Game Boy / Game Boy Color / Game Boy Advance pak is made from a real cartridge photo of the same shell from your own library (an official game's cartridge picture, e.g. Pokémon Silver's) — its real plastic, moulded lettering, ridges and light — with the game's own label laid into the sticker recess. Without such a photo in your library: the drawn shell.",
            checked = com.shelf.launcher.data.Features.photoShells.state.value,
            onChange = { com.shelf.launcher.data.Features.photoShells.value = it; PhotoShells.reset() }
        )
        FormGap(8f)
        // Update 210: real special editions (MediaEditions).
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Real special editions",
            subtitle = "On (default): a game whose real cartridge had its own plastic or shell — the gold Majora's Mask, Pokémon Crystal's clear cyan, the DS infrared Pokémon cards, Boktai's solar cartridge — is drawn on it, when its file name says which release it is (\"(USA)\", \"(Europe)\"). Games with more than one real edition (a grey re-release too) stay on the standard shell: pick one in the game's menu › Cartridge shell…. Colours are approximate.",
            checked = com.shelf.launcher.data.Features.realEditions.state.value,
            onChange = { com.shelf.launcher.data.Features.realEditions.value = it }
        )
        FormGap(8f)
        // Update 198: opening cases.
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Open cases side by side",
            subtitle = "On: a game's case opens by itself once it's out in the game window (and on the second screen's Details page): the case to the left, its disc or cartridge out next to it. Off (default): tap the case (or click a stick) to open it, then tap the disc to take it out.",
            checked = com.shelf.launcher.data.Features.inspectOpenAtStart.state.value,
            onChange = { com.shelf.launcher.data.Features.inspectOpenAtStart.value = it }
        )
        FormGap(8f)
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Cases that open on the second screen",
            subtitle = "On (default): the second screen's Details page shows the game's case in 3D — tap it to open it, its disc or cartridge comes out beside it, drag to turn either. Off: the flat case and its media, flipped with a tap, as before.",
            checked = com.shelf.launcher.data.Features.secondOpenCase.state.value,
            onChange = { com.shelf.launcher.data.Features.secondOpenCase.value = it }
        )
        // Update 274 (Toni): Inspect or Wobble, and the sway when it's left alone.
        Spacer(Modifier.height(8.dp))
        StyleChoice(
            "In the game window", com.shelf.launcher.data.Features.InspectMode.values(),
            com.shelf.launcher.data.Features.inspectMode.state.value, { it.label }
        ) { com.shelf.launcher.data.Features.inspectMode.value = it; com.shelf.launcher.data.Features.inspectModeAsked.value = true }
        MutedNote("Inspect: drag (or the right stick) to turn the case, cartridge or disc and look at every side; tap it to turn it once round. Wobble: it just sways gently, as on the home rows — no turning by hand. Save Vault's Inspect always turns by hand.")
        FormGap(10f)
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Sway when left alone",
            subtitle = "On (default): once it has turned back to face you, the piece sways gently left and right, as on the home rows, until you touch it again — also in Save Vault's Inspect. Off: it stands still.",
            checked = com.shelf.launcher.data.Features.inspectSway.state.value,
            onChange = { com.shelf.launcher.data.Features.inspectSway.value = it }
        )
        FormGap(8f)
        // Update 238 (#116/#117): a piece turned in the game window stays turned a while, then turns back slowly.
        SwitchRow(
            icon = Icons.Filled.ViewWeek,
            title = "Turned pieces turn back by themselves",
            subtitle = "On (default): a case, cartridge or disc you've turned or tilted in the game window (or a save in Save Vault's Inspect) stays at its angle for a moment once you let go, then turns back slowly to face you. Off: it stays as you left it. Drag (or the right stick) sideways to turn it, up / down to look over its top or under it; press Y or hold a finger on it to put it straight again.",
            checked = com.shelf.launcher.data.Features.inspectAutoReturn.state.value,
            onChange = { com.shelf.launcher.data.Features.inspectAutoReturn.value = it }
        )
        if (com.shelf.launcher.data.Features.inspectAutoReturn.state.value) {
            Spacer(Modifier.height(8.dp))
            StyleChoice(
                "Stay turned for", com.shelf.launcher.data.Features.InspectHold.values(),
                com.shelf.launcher.data.Features.inspectHold.state.value, { it.label }
            ) { com.shelf.launcher.data.Features.inspectHold.value = it }
            StyleChoice(
                "Turning back", com.shelf.launcher.data.Features.InspectReturnSpeed.values(),
                com.shelf.launcher.data.Features.inspectReturnSpeed.state.value, { "${it.label} (${it.ms / 100 / 10f} s)" }
            ) { com.shelf.launcher.data.Features.inspectReturnSpeed.value = it }
        }
        // Update 191: real cases per region (CaseCatalog.kt).
        Spacer(Modifier.height(8.dp))
        StyleChoice(
            "Case region", com.shelf.launcher.data.Features.CaseRegionChoice.values(),
            com.shelf.launcher.data.Features.caseRegion.state.value, { it.label }
        ) { com.shelf.launcher.data.Features.caseRegion.value = it }
        LongNote("The 3D cases are drawn as sold in each region: a PAL PlayStation case is thicker, a European DS case clear, a Japanese GameCube case small and clear, a Super Famicom box a different shape. A game's file name says its region — (USA), (Europe), (Japan); this picks one for games whose name doesn't.")
        FormGap(10f)
        // (Update 202: the case looks' size notes went — Case size's choices say it — and so did "Original cases": it's
        // Cases › Case › "Your game's real case scan" / "Always the drawn case" now.)
        if (artNow == com.shelf.launcher.data.CardArtType.DISC) {
            // (Update 202: Every game as a disc turns this on; off keeps cartridge games as their cover, as before.)
            SwitchRow(
                icon = Icons.Filled.Album, title = "Cartridge games as discs too",
                subtitle = "On: every console game is a disc — cartridge games get a plain CD with their label (or cover) on it. Off: disc and UMD games show their disc, the others their cover.",
                checked = com.shelf.launcher.data.Features.discsForAll.state.value,
                onChange = { com.shelf.launcher.data.Features.discsForAll.value = it }
            )
            Spacer(Modifier.height(8.dp))
        }
        if (artNow == com.shelf.launcher.data.CardArtType.CASE || artNow == com.shelf.launcher.data.CardArtType.CASE_REAL) {
            // Update 123: spines cut out of other scans are off unless asked for.
            SwitchRow(
                icon = Icons.Filled.Album,
                title = "Spines cut from box scans",
                subtitle = "Off (default): only ScreenScraper's real spine scans; a game without one gets its console's spine with its name. On: a game without a spine scan uses a strip cut out of its full box scan (or its 3D box), which can be cut in the wrong place.",
                checked = com.shelf.launcher.data.Features.spineCuts.state.value,
                onChange = { com.shelf.launcher.data.Features.spineCuts.value = it }
            )
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.ViewInAr,
                title = "3D glass boxes (older look)",
                subtitle = "Off (default): the official flat case, the console's printed cover frame with the game's cover in it. On: the older 3D box under glass.",
                checked = com.shelf.launcher.data.Features.box3d.state.value,
                onChange = { com.shelf.launcher.data.Features.box3d.value = it }
            )
            Spacer(Modifier.height(10.dp))
            SwitchRow(
                icon = Icons.Filled.ViewInAr,
                title = "Spines on boxes",
                subtitle = "The 3D box, turned a little so its real spine shows at the side. Off (default): the case facing you, front alone.",
                checked = com.shelf.launcher.data.Features.boxSpine.state.value,
                onChange = { com.shelf.launcher.data.Features.boxSpine.value = it }
            )
            Spacer(Modifier.height(10.dp))
        }
        SwitchRow(
            icon = Icons.Filled.Layers,
            title = "Cover templates",
            subtitle = "Covers go into each console's own cover template (its printed border, real proportions); the TV room's shelf of spines uses the console's own spines. Games from several consoles together show plain covers, all one size. Off: plain covers.",
            checked = com.shelf.launcher.data.Features.coverTemplates.state.value,
            onChange = { com.shelf.launcher.data.Features.coverTemplates.value = it }
        )
        Spacer(Modifier.height(10.dp))
        // (Update 202: "Disc in its case" is Cases › "Half out" and Cartridges & discs › Disc games › "Their case" now.)
        if (artNow == com.shelf.launcher.data.CardArtType.CASE || artNow == com.shelf.launcher.data.CardArtType.CASE_REAL ||
            artNow == com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC || artNow == com.shelf.launcher.data.CardArtType.DISC) {
            // Update 151: the 3D box (or your 3D case) with its disc.
            if (com.shelf.launcher.data.Features.discCase.state.value) {
                SwitchRow(
                    icon = Icons.Filled.ViewInAr,
                    title = "3D case with the disc",
                    subtitle = "Off (default): the flat case. On: the 3D box with the disc half out of it.",
                    checked = com.shelf.launcher.data.Features.discCase3d.state.value,
                    onChange = { com.shelf.launcher.data.Features.discCase3d.value = it }
                )
                Spacer(Modifier.height(10.dp))
            }
        }
        // (Update 202: "Case with its cartridge / disc" is Cases › Its disc or cartridge › "Beside it" now.)
        MediaMotionChoice()
        Spacer(Modifier.height(10.dp))
        if (artNow == com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC) {
            val hidden = appearance.hiddenMedia
            SectionLabel("Shown")
            ChipFlow {
                listOf("cartridge" to "Cartridges & cards", "disc" to "Discs & UMDs").forEach { (kind, label) ->
                    val on = kind !in hidden
                    Chip((if (on) "✓ " else "") + label, accent = on) {
                        val next = if (on) hidden + kind else hidden - kind
                        onChange(appearance.copy(hiddenMedia = next))
                    }
                }
            }
            FormGap(4f)
            MutedNote("Switched off: those games show their cover instead.")
            // (Update 202: MediaShellSwitch's "Use Voltcap's drawn cartridges / discs" is Cartridges & discs › "The game's
            // own photo" now; its two finer options stay here.)
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                Icons.Filled.Album, "Bigger GameCube discs",
                "GameCube discs are 8 cm, so they're drawn smaller than 12 cm discs. On: as big as the others.",
                com.shelf.launcher.data.Features.bigGcDiscs.state.value, { com.shelf.launcher.data.Features.bigGcDiscs.value = it }
            )
            Spacer(Modifier.height(8.dp))
            SectionLabel("Game Boy Color cartridges")
            ChipFlow {
                com.shelf.launcher.data.Features.GbcCart.values().forEach { c ->
                    Chip(c.label, accent = com.shelf.launcher.data.Features.gbcCart.state.value == c) { com.shelf.launcher.data.Features.gbcCart.value = c }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        }
    }
}

/** Settings › Game look › Cards: corners, the other games, the effect on the game you're on, the favourite star. */
@Composable
private fun CardShapeCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    ShelfCard {
        RowChoice("Corners", com.shelf.launcher.data.CardCorners.values(), appearance.cardCorners, { it.label }) {
            onChange(appearance.copy(cardCorners = it))
        }
        RowChoice("Other games", com.shelf.launcher.data.OtherGamesLook.values(), appearance.otherGamesLook, { it.label }) {
            onChange(appearance.copy(otherGamesLook = it))
        }
        RowChoice("Effect on the game you're on", com.shelf.launcher.data.FocusEffect.values(), appearance.focusEffect, { it.label }) {
            onChange(appearance.copy(focusEffect = it))
        }
        // 0.6.17.
        SwitchRow(
            Icons.Filled.Star, "Metacritic score",
            "A small badge with the game's Metacritic score on the game you're on — green from 75, yellow from 50, red below. Scores come from the game's details (RAWG) or your scores file.",
            com.shelf.launcher.data.Features.metacriticChip.state.value, { com.shelf.launcher.data.Features.metacriticChip.value = it }
        )
        // (827: the cover → wide capsule animation is in Home › Animations.)
        FormGap(8f)
        SwitchRow(
            Icons.Filled.Lightbulb, "Cover light", "A soft light in the colours of the game you're on, behind its card.",
            com.shelf.launcher.data.Features.coverLight.state.value, { com.shelf.launcher.data.Features.coverLight.value = it }
        )
        FormGap(6f)
        MutedNote("Corners apply to covers, wide capsules and the details window — the golden border of mastered games follows them.")
    }
    Spacer(Modifier.height(12.dp))
    SettingsGrid {
        item { m ->
            SwitchRow(
                icon = Icons.Filled.Star,
                title = "Favorite star",
                subtitle = "The small star on covers of your favorites.",
                checked = appearance.favoriteStar,
                onChange = { onChange(appearance.copy(favoriteStar = it)) },
                modifier = m
            )
        }
    }
}

/** Settings › Home › Extras on the home screen: the status bar, what the wide capsule carries, play time, video previews. */
@Composable
private fun HomeExtrasCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
            SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.VideogameAsset,
                    title = "Play time on the home screen",
                    subtitle = "How long you've played the game you're on, just under the row (never on the cards).",
                    checked = appearance.playtimeOnHome,
                    onChange = { onChange(appearance.copy(playtimeOnHome = it)) },
                    modifier = m
                )
            }
            // (0.6.15: "Video previews" is under Music & sound › Video previews only.)
            }
            FormGap(10f)
    SettingsGrid {
        more("Buttons on the wide capsule") { m ->
            SwitchRow(
                icon = Icons.Filled.VideogameAsset,
                title = "Buttons on the wide capsule",
                subtitle = "Play, favorite and ••• on the game you're on.",
                checked = appearance.bannerButtons,
                onChange = { onChange(appearance.copy(bannerButtons = it)) },
                modifier = m
            )
        }
        more("Last played on the wide capsule") { m ->
            SwitchRow(
                icon = Icons.Filled.VideogameAsset,
                title = "\"Played … ago\" on the wide capsule",
                subtitle = "When you last played the game you're on.",
                checked = appearance.lastPlayedOnBanner,
                onChange = { onChange(appearance.copy(lastPlayedOnBanner = it)) },
                modifier = m
            )
        }
        // Update 479 (B3): one choice — Follow layout / Always / Minimal / Hidden ("Hidden" is the old switch turned off).
        item { m ->
            Box(m) { ShelfCard {
                val F = com.shelf.launcher.data.Features
                val modes = arrayOf("Follow layout", "Always", "Minimal", "Hidden")
                val now = if (!appearance.showStatusBar) "Hidden" else F.statusMode.state.value.label
                RowChoice("Status bar", modes, now, { it }) { pick ->
                    if (pick == "Hidden") onChange(appearance.copy(showStatusBar = false))
                    else {
                        F.statusMode.value = com.shelf.launcher.data.Features.StatusMode.values().first { it.label == pick }
                        if (!appearance.showStatusBar) onChange(appearance.copy(showStatusBar = true))
                    }
                }
                MutedNote(
                    when (now) {
                        "Follow layout" -> "Each layout decides: the full bar (clock, battery, Wi-Fi, search, your profile) on most, just the clock and battery over Cinema's and Arctic's pictures, and none where a layout has its own bar."
                        "Always" -> "The full bar on every layout that doesn't draw its own: clock, battery, Wi-Fi, search and your profile."
                        "Minimal" -> "Just the clock and the battery, everywhere."
                        else -> "No status bar. The layouts' own clocks and bars stay."
                    }
                )
            } }
        }
        // Update 333: the status bar dressed for each layout (StatusLooks.kt); off: the plain shade everywhere.
        more("Status bar matches the layout") { m ->
            SwitchRow(
                icon = Icons.Filled.Palette,
                title = "Status bar matches the layout",
                subtitle = "Each layout's own style for the clock and icons (a capsule, a toolbar, an LCD, paper…). Off: the plain bar everywhere.",
                checked = com.shelf.launcher.data.Features.statusMatchesLayout.state.value,
                onChange = { com.shelf.launcher.data.Features.statusMatchesLayout.value = it },
                modifier = m
            )
        }
        // 791 / 806: the status bar (Status Bar 2.0 - the only status bar since 0.7.1) on the layout you're on: its placement, the reveal
        // time and the live preview. (The 790 preview switch is gone - Features.migrateStatusBar2.)
        more("The status bar on this layout") { m -> StatusBar2Settings(appearance.homeLayout, m) }
    }
    StatusBarSettingsCard()
}

/** Appearance › Name & category: where the name and the category label sit,
 * how they look (the same style for both), and how names are written. */
@Composable
private fun NameAndCategoryContent(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    ShelfCard {
        MutedNote("The category's own name, logos and animation: Settings › Categories › On the home screen.")
        Spacer(Modifier.height(8.dp))
        com.shelf.launcher.data.Features.namesByLayout.state.value
        RowChoice("Game's name sits", com.shelf.launcher.data.RowSide.values(), com.shelf.launcher.data.NamePlan.of(appearance.homeLayout, appearance.titlePlacement, appearance.nameSide).second, { it.label }) {
            com.shelf.launcher.data.NamePlan.clear(appearance.homeLayout)
            onChange(appearance.copy(nameSide = it))
        }
        MutedNote("Automatic: above the row — or under it when the games are at the top (then the name moves off the wide capsule too).")
        Spacer(Modifier.height(10.dp))
        RowChoice("Style (name and category)", com.shelf.launcher.data.NameBackdrop.values(), appearance.nameBackdrop, { it.label }) {
            onChange(appearance.copy(nameBackdrop = it, nameCapsule = it == com.shelf.launcher.data.NameBackdrop.DARK))
        }
        MutedNote(
            "Like the cards: the cards' colour, corners and frame. Theme colour, Accent bar, Neon sign and Slanted tag follow your theme. " +
                "Every style keeps the names readable on bright pictures with at least a thin dark edge. How soft it is: Theme › Background › Behind the dock, \"Blur behind the names\" (Crisp takes it away)."
        )
MoreSettings("Names over pictures") {
        // (839: from Theme › Background › Behind the dock, where nobody looked for it.)
        Spacer(Modifier.height(10.dp))
        RowChoice("Names over pictures", com.shelf.launcher.data.Features.NameContrast.values(), com.shelf.launcher.data.Features.nameContrast.state.value, { it.label }) {
            com.shelf.launcher.data.Features.nameContrast.value = it
        }
        MutedNote("For the styles with a shadow. Soft shadow: a wide, light one. Dark edge: a tight dark edge round the letters. Dark pill: that, and the Icon bar's small name under the tiles sits on a dark pill.")

}
        // 774a (owner 29 Nov): name / category alignment - As designed by default (nothing changes until picked).
        MoreSettings("Alignment") {
            Spacer(Modifier.height(14.dp))
            NameCategoryAlignment(appearance)
        }
    }
    Spacer(Modifier.height(10.dp))
        SettingsGrid {
            more("Where the name shows") { m ->
                Column(
                    m
                        .clip(uiRounded(16.dp))
                        .background(ShelfTheme.colors.surfaceRaised)
                        .padding(16.dp)
                ) {
                    SectionLabel("Where the name shows")
                    MutedNote("On the wide capsule, or on its own line right next to the row (above or under — see \"Game's name sits\" above). Only the game you're on shows its name.")
                    Spacer(Modifier.height(8.dp))
                    // (0.6.17: a layout that still has a name place of its own — from its Layout options before they
                    // moved here — shows it; picking one here makes it follow this setting again.)
                    com.shelf.launcher.data.Features.namesByLayout.state.value
                    val nameLayout = appearance.homeLayout
                    val shownPlace = com.shelf.launcher.data.NamePlan.of(nameLayout, appearance.titlePlacement, appearance.nameSide).first
                    ChipFlow {
                        // BELOW is the old "under" choice — the side is its own setting now.
                    com.shelf.launcher.data.TitlePlacement.values().filter { it != com.shelf.launcher.data.TitlePlacement.BELOW }.forEach { p ->
                            Chip(p.label, accent = shownPlace == p ||
                                (p == com.shelf.launcher.data.TitlePlacement.ABOVE && shownPlace == com.shelf.launcher.data.TitlePlacement.BELOW)) {
                                com.shelf.launcher.data.NamePlan.clear(nameLayout)
                                onChange(appearance.copy(titlePlacement = p))
                            }
                        }
                    }
                }
            }
            // (0.6.17: "Clean up game names" and "Hide everything in brackets" are one choice now; the game logo's
            // switch and its place are one choice, and where logos come from one card.)
            item { m ->
                Column(m.clip(uiRounded(16.dp)).background(ShelfTheme.colors.surfaceRaised).padding(16.dp)) {
                    SectionLabel("Game names")
                    val namesNow = if (appearance.hideAllBrackets) 2 else if (appearance.hideRegionTags) 1 else 0
                    ChipFlow {
                        listOf("As in the file", "Clean", "Shortest").forEachIndexed { i, label ->
                            Chip(label, accent = namesNow == i) {
                                onChange(appearance.copy(hideRegionTags = i >= 1, hideAllBrackets = i == 2))
                            }
                        }
                    }
                    FormGap(4f)
                    MutedNote(
                        when (namesNow) {
                            0 -> "Names exactly as your files have them: \"Zelda (USA) (En,Fr) [!]\"."
                            1 -> "Regions, languages and patch tags go — \"Zelda (USA) (En,Fr) (60 FPS)\" shows as \"Zelda\". Disc and revision numbers stay."
                            else -> "Every ( ) and [ ] part goes — \"(Rev 1)\", \"[v1.2]\", \"(Disc 2)\" too — plus loose \"v1.2\" / \"Patch\" endings."
                        }
                    )
                }
            }
            item { m ->
                Column(m.clip(uiRounded(16.dp)).background(ShelfTheme.colors.surfaceRaised).padding(16.dp)) {
                    SectionLabel("Game logo")
                    MutedNote("The game's logo next to its name on the game you're on, the wide capsule and the details window.")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        Chip("Off", accent = !appearance.showGameLogos) { onChange(appearance.copy(showGameLogos = false)) }
                        com.shelf.launcher.data.LogoPlacement.values().forEach { p ->
                            Chip(p.label, accent = appearance.logoPlacement == p && appearance.showGameLogos) {
                                onChange(appearance.copy(logoPlacement = p, showGameLogos = true))
                            }
                        }
                    }
                }
            }
            more("Where logos come from") { m ->
                Column(m.clip(uiRounded(16.dp)).background(ShelfTheme.colors.surfaceRaised).padding(16.dp)) {
                    SectionLabel("Where logos come from")
                    ChipFlow {
                        Chip((if (appearance.raLogos) "✓ " else "") + "RetroAchievements icons", accent = appearance.raLogos) {
                            onChange(appearance.copy(raLogos = !appearance.raLogos))
                        }
                        val sgdb = com.shelf.launcher.data.Features.bigLogoSgdb.state.value
                        Chip((if (sgdb) "✓ " else "") + "Big logos from SteamGridDB", accent = sgdb) {
                            com.shelf.launcher.data.Features.bigLogoSgdb.value = !sgdb
                        }
                    }
                    FormGap(4f)
                    MutedNote(
                        "RetroAchievements icons: by the name, the game's RetroAchievements icon instead of a logo (games linked to RetroAchievements). " +
                            "Big logos from SteamGridDB: Edit Home's logo, the Hero carousel, Spotlight and the second screen use SteamGridDB's logo. " +
                            "A logo you picked yourself always wins."
                    )
                }
            }
            // (Update 325: "Full console names" is gone — the official names always show.)
            more("Console name on the wide card") { m ->
                SwitchRow(
                    icon = Icons.Filled.VideogameAsset,
                    title = "Console name on the wide card",
                    subtitle = "The console's name under the game's name on the game you're on.",
                    checked = appearance.showConsoleName,
                    onChange = { onChange(appearance.copy(showConsoleName = it)) },
                    modifier = m
                )
            }
            // Update 329 (Toni: "on by default the real official names — the short ones could be turned on by the user").
            item { m ->
                val short = com.shelf.launcher.data.Features.shortConsoleNames.state.value
                SwitchRow(
                    icon = Icons.Filled.VideogameAsset,
                    title = "Short console names",
                    subtitle = "PS2, GBA, SNES… on the categories, tabs and game details instead of the official names " +
                        "(PlayStation 2, Game Boy Advance…). Off: the official names. Cases, cartridges and discs always " +
                        "print the official name.",
                    checked = short,
                    onChange = { com.shelf.launcher.data.Features.shortConsoleNames.value = it },
                    modifier = m
                )
            }
        }
    }

/** Appearance › Next to the row: game info and/or news, under the row (games
 * at the top or middle) or above it (games at the bottom). */
@Composable
private fun RowInfoContent(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    ShelfCard {
        RowChoice("Show", com.shelf.launcher.data.RowInfo.values(), appearance.rowInfo, { it.label }) {
            onChange(appearance.copy(rowInfo = it))
        }
        MutedNote(
            "Game info: year, genre, developer, Metacritic, time to beat, achievements and a line of the story " +
                "(from the details you've downloaded). News: headlines that change every few seconds — tap one to read it."
        )
        if (appearance.rowInfo == com.shelf.launcher.data.RowInfo.NEWS || appearance.rowInfo == com.shelf.launcher.data.RowInfo.BOTH) {
            Spacer(Modifier.height(12.dp))
            listOf(true to "Retro & handhelds", false to "Games in general").forEach { (retro, heading) ->
                SectionLabel(heading)
                ChipFlow {
                    com.shelf.launcher.data.NewsFeed.SOURCES.filter { it.retro == retro }.forEach { src ->
                        val on = src.id in appearance.newsSources
                        Chip((if (on) "✓ " else "") + src.name, accent = on) {
                            val next = if (on) appearance.newsSources - src.id else appearance.newsSources + src.id
                            onChange(appearance.copy(newsSources = next))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

/** Settings › Controls: hotkeys, music buttons, the legend, and a cheat sheet. */
@Composable
private fun ControlsContent(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("ControlsContent")
    CollapsibleSection("Hotkeys", startExpanded = true) {
        HotkeysCard(appearance, onChange)
    }
    CollapsibleSection("Music buttons", startExpanded = true) {
        MusicControlsCard(appearance, onChange)
    }
    CollapsibleSection("Button legend", startExpanded = true) {
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.VideogameAsset,
                    title = "Button legend",
                    subtitle = "A slim strip with the main buttons along the bottom. R3 (right stick press) shows every control on a small card.",
                    checked = appearance.showLegend,
                    onChange = { onChange(appearance.copy(showLegend = it)) },
                    modifier = m
                )
            }
        }
        FormGap(10f)
        ShelfCard {
            SectionLabel("Printed on the buttons")
            MutedNote("What your controller's face buttons say. PlayStation shapes sit like Xbox letters: ✕ bottom, ○ right, □ left, △ top.")
            Spacer(Modifier.height(6.dp))
            ChipFlow {
                com.shelf.launcher.data.ButtonGlyphs.values().forEach { g ->
                    Chip(g.label, accent = appearance.buttonGlyphs == g) { onChange(appearance.copy(buttonGlyphs = g)) }
                }
            }
            Spacer(Modifier.height(12.dp))
            HandheldControllerStyle()
            MoreSettings("System button layout") {
            SectionLabel("System button layout")
            val detected = com.shelf.launcher.data.SystemButtonLayout.abSwapped
            MutedNote(
                when (appearance.buttonLayout) {
                    com.shelf.launcher.data.ButtonLayoutMode.AUTO -> "Follows the handheld's own Xbox / Retro setting, read from your button presses. " + when (detected) {
                        null -> "Not seen yet: press A or B once."
                        true -> "Right now: Retro layout (A and B swapped)."
                        false -> "Right now: Xbox layout."
                    } + " If the legend stays wrong after switching, this device swaps the buttons where apps can't see it: pick Xbox or Retro by hand."
                    com.shelf.launcher.data.ButtonLayoutMode.XBOX -> "Always treated as Xbox layout (the bottom button is A to the system)."
                    com.shelf.launcher.data.ButtonLayoutMode.NINTENDO -> "Always treated as Retro layout (A on the right; the right button is A to the system)."
                }
            )
            Spacer(Modifier.height(6.dp))
            ChipFlow {
                com.shelf.launcher.data.ButtonLayoutMode.values().forEach { m ->
                    Chip(m.label, accent = appearance.buttonLayout == m) { onChange(appearance.copy(buttonLayout = m)) }
                }
            }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MutedNote("Legend preview: ")
                listOf("A", "B", "X", "Y").forEach { k ->
                    Spacer(Modifier.width(6.dp))
                    GlyphPill(k, panelInk())
                }
            }
        }
    }
    CollapsibleSection("What the buttons do") {
        ShelfCard {
            // (855: a list with the buttons drawn, as on the help card - it was one long paragraph.)
            Text("On the home screen", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            ButtonList(homeButtonRows() + ("R3" to "This list, on the home screen"))
            MutedNote("No sticks? Give the jobs of L3 and R3 to a hotkey (Settings › Controls › Hotkeys).")
            Spacer(Modifier.height(10.dp))
            Text("In every window", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            ButtonList(windowButtonRows())
            Spacer(Modifier.height(10.dp))
            Text("In a game's window", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            ButtonList(listOf("◀ ▶" to "Between the buttons", "Right stick" to "Scrolls the text", "A" to "Choose", "B" to "Close"))
        }
    }
}

/** Six hotkeys: a button (or Select + button) and what it does. */
@Composable
private fun HotkeysCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    var pickingAppFor by remember { mutableStateOf<Int?>(null) }
    val buttons = com.shelf.launcher.data.MusicButton.values()
    val actions = com.shelf.launcher.data.HotkeyAction.values()
    fun update(index: Int, hk: com.shelf.launcher.data.Hotkey) =
        onChange(appearance.copy(hotkeys = appearance.hotkeys.toMutableList().also { it[index] = hk }))
    ShelfCard {
        MutedNote("Press a chip to change it. \"Select + …\" = hold Select and press the other button. M1 / M2 are the back buttons (AYN Odin 2 Portal and other AYN handhelds). No stick presses? \"Jump by letter (L3)\" and \"All controls (R3)\" can go on any button here.")
        appearance.hotkeys.forEachIndexed { index, hk ->
            Spacer(Modifier.height(12.dp))
            Text("Hotkey ${index + 1}", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            ChipFlow {
                Chip(hk.button.label, accent = hk.button != com.shelf.launcher.data.MusicButton.NONE) {
                    // Next button nothing else uses (music buttons and the other hotkeys).
                    val taken = appearance.musicButtons.values.toSet() +
                        appearance.hotkeys.filterIndexed { i, _ -> i != index }.map { it.button }
                    var next = hk.button
                    do {
                        next = buttons[(next.ordinal + 1) % buttons.size]
                    } while (next != com.shelf.launcher.data.MusicButton.NONE && next in taken)
                    update(index, hk.copy(button = next))
                }
                Chip(hk.action.label, accent = false) {
                    val next = actions[(hk.action.ordinal + 1) % actions.size]
                    update(index, hk.copy(action = next))
                }
                if (hk.action == com.shelf.launcher.data.HotkeyAction.OPEN_APP) {
                    Chip(hk.appLabel ?: "Choose app…", accent = false) { pickingAppFor = index }
                }
            }
        }
        MoreSettings("Ideas") {
        Spacer(Modifier.height(14.dp))
        SectionLabel("Ideas")
        com.shelf.launcher.data.HOTKEY_TIPS.forEach { MutedNote("• $it") }
        }
    }
    pickingAppFor?.let { index ->
        val installed by com.shelf.launcher.data.InstalledAppsHub.apps.collectAsState()
        val apps = remember(installed) { installed.map { it.name to it.packageName.orEmpty() } }
        ShelfMenuDialog(title = "Open which app?", onDismiss = { pickingAppFor = null }, icon = Icons.Filled.Apps) {
            apps.forEach { (label, pkg) ->
                MenuRow(Icons.Filled.Apps, label, pkg) {
                    appearance.hotkeys.getOrNull(index)?.let { hk ->
                        update(index, hk.copy(action = com.shelf.launcher.data.HotkeyAction.OPEN_APP, packageName = pkg, appLabel = label))
                    }
                    pickingAppFor = null
                }
            }
        }
    }
}

/**
 * Settings › Home › Round shortcuts: the only place for the round shortcut buttons: shown or not and where (by the
 * tiles, a corner ☰, anywhere), their colours and highlight, size, which buttons, moving them, and how many of them
 * the current layout's own menus show.
 */
@Composable
private fun RoundShortcutsContent(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    val layout = appearance.homeLayout
    val tile = layout == com.shelf.launcher.data.HomeLayout.TILES
    val ownMenu = layout.styleHome && styleHasShortcuts(layout)
    val spots = com.shelf.launcher.data.ShortcutSpot.values()
    ShelfCard {
        MutedNote(
            "Your round shortcut buttons (Shortcuts, Saves, What should I play?, Edit Home, Volt, Settings…). " +
                if (tile) "In the Tile home they sit by the tiles (▼ reaches them; with the tiles at the bottom the buttons sit above them, ▲)."
                else "In this layout they can fold into a small ☰ in a corner or float anywhere."
        )
        Spacer(Modifier.height(10.dp))
        // One choice: hidden, or where. (In the Tile home "By the row" is under the tiles; elsewhere it means off,
        // and picking it never switches the Tile home's buttons off.)
        val none = "none"
        val values: Array<Any> = (if (tile) listOf<Any>(none) else emptyList<Any>()).plus(spots.toList()).toTypedArray()
        val current: Any = when {
            !appearance.tileShortcuts -> if (tile) none else com.shelf.launcher.data.ShortcutSpot.ROW
            else -> appearance.shortcutSpot
        }
        RowChoice("Round shortcut buttons", values, current, { v ->
            when {
                v == none -> "Hidden"
                v == com.shelf.launcher.data.ShortcutSpot.ROW -> if (tile) "Under the tiles" else "Off"
                else -> (v as com.shelf.launcher.data.ShortcutSpot).label
            }
        }) { v ->
            when {
                v == none -> onChange(appearance.copy(tileShortcuts = false))
                v == com.shelf.launcher.data.ShortcutSpot.ROW && !tile -> onChange(appearance.copy(shortcutSpot = com.shelf.launcher.data.ShortcutSpot.ROW))
                else -> onChange(appearance.copy(tileShortcuts = true, shortcutSpot = v as com.shelf.launcher.data.ShortcutSpot))
            }
        }
        if (ownMenu) MutedNote("This layout already has them in its own menu, so the corner ☰ stays away here (it shows on the other layouts).")
        if (ownMenu) FormGap(12f)
        val shown = appearance.tileShortcuts && (tile || appearance.shortcutSpot != com.shelf.launcher.data.ShortcutSpot.ROW)
        if (shown || ownMenu) {
            RowChoice("Button colours", arrayOf(false, true), appearance.tileShortcutTheme, { if (it) "Theme colour" else "Their own colours" }) {
                onChange(appearance.copy(tileShortcutTheme = it))
            }
            RowChoice("Highlight", com.shelf.launcher.data.ShortcutHighlight.values(), appearance.shortcutHighlight, { it.label }) {
                onChange(appearance.copy(shortcutHighlight = it))
            }
        }
        val f = com.shelf.launcher.data.Features
        PercentSlider("Button size", f.shortcutScale.state.value, { f.shortcutScale.value = it }, min = 60, max = 160, live = true)
        Spacer(Modifier.height(10.dp))
        ChoiceLabel("Buttons (also used by the layouts' menus)", bottom = 6.dp)
        val hidden = f.shortcutHidden.state.value
        ChipFlow {
            HomeShortcutNames.forEach { name ->
                val on = name !in hidden
                Chip((if (on) "✓ " else "") + name, accent = on) { f.shortcutHidden.toggle(name) }
            }
        }
        Spacer(Modifier.height(10.dp))
        ChoiceLabel("App icons in the L1 shortcuts", bottom = 6.dp)
        ChipFlow {
            Chip("Their own colours", accent = !f.shortcutThemedIcons.state.value) { f.shortcutThemedIcons.value = false }
            Chip("Theme colours", accent = f.shortcutThemedIcons.state.value) { f.shortcutThemedIcons.value = true }
        }
        Spacer(Modifier.height(10.dp))
        // Moving them: Edit Home (they float where you put them from then on).
        if (!ownMenu) ChipFlow {
            Chip("Move them (Edit Home)…", accent = false, modifier = jumpAnchor("Move them (Edit Home)…")) {
                if (!shown) onChange(appearance.copy(tileShortcuts = true, shortcutSpot = com.shelf.launcher.data.ShortcutSpot.FREE))
                HomeEditState.open(); HomeEditState.selected = HomeWidgets.SHORTCUTS
            }
        }
    }
    // The current layout's own menus made of these buttons (Dashboard, Live tiles, Console hub).
    if (layout.styleHome && styleHasShortcutSettings(layout)) {
        Spacer(Modifier.height(10.dp))
        ShelfCard {
            SectionLabel("In ${layout.label}")
            Spacer(Modifier.height(6.dp))
            StyleShortcutSettings(layout)
        }
    }
}

/** One labelled row of choices, as wrapping chips. */
@Composable
internal fun <T> RowChoice(label: String, values: Array<T>, current: T, name: (T) -> String, onPick: (T) -> Unit) {
    // (815, D485: the anchor holds the label AND its choices - a search jump lands the D-pad on the choices, not nowhere)
    Column(jumpAnchor(label)) {
    ChoiceLabel(label, bottom = 6.dp)
    // Visual choices (layouts, artwork, …) get a little drawing per option (OptionIcons.kt).
    if (values.all { pictogramFor(it) != null }) PictoChoice(values, current, name, onPick)
    else ChipFlow {
        values.forEach { v -> Chip(name(v), accent = v == current) { onPick(v) } }
    }
    }
    Spacer(Modifier.height(14.dp))
}

/** Settings › Music & sound: interface sounds, haptics, your own sounds, music player,
 * lyrics, music buttons and the preview clips' sound. */
@Composable
private fun SoundsContent(appearance: AppearanceSettings, currentTheme: AppTheme, onChange: (AppearanceSettings) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("SoundsContent")
    CollapsibleSection("Sound & feel", startExpanded = true) {
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Navigation sounds",
                    subtitle = "Clicks and chimes when moving, selecting, going back, opening menus and starting games.",
                    checked = appearance.soundsEnabled,
                    onChange = { onChange(appearance.copy(soundsEnabled = it)) },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Vibration,
                    title = "Haptics",
                    subtitle = "A tick when moving and a tap when selecting — through the device's motor, or the controller's rumble.",
                    checked = appearance.haptics,
                    onChange = { onChange(appearance.copy(haptics = it)) },
                    modifier = m
                )
            }
        }
        if (appearance.haptics) {
            Spacer(Modifier.height(10.dp))
            ShelfCard {
                SectionLabel("Haptic strength")
                Spacer(Modifier.height(8.dp))
                ChipFlow {
                    listOf(30 to "Light", 60 to "Medium", 100 to "Strong").forEach { (v, label) ->
                        Chip(label, accent = appearance.hapticStrength == v) {
                            onChange(appearance.copy(hapticStrength = v))
                        }
                    }
                }
            }
        }
        if (appearance.soundsEnabled) {
            Spacer(Modifier.height(10.dp))
            ShelfCard {
                SectionLabel("Sound style")
                MutedNote(
                    "Console is soft and airy, like a PlayStation menu. Chill is softer still, with a big airy room. " +
                        "Electric is synth blips and sparks. 32-bit is crunchy late-90s console blips. Dark fantasy is " +
                        "harp, crystal and a far bell. Soft chimes is the original set."
                )
                Spacer(Modifier.height(8.dp))
                val preview = LocalUiSounds.current
                ChipFlow {
                    com.shelf.launcher.data.SoundStyle.values().forEach { style ->
                        Chip(style.label, accent = appearance.soundStyle == style) {
                            onChange(appearance.copy(soundStyle = style))
                            // Heard straight away, even while the theme's music brings its own set.
                            preview?.preview(style, UiSound.SELECT)
                        }
                    }
                }
                MoreSettings("Sounds match the music") {
                Spacer(Modifier.height(10.dp))
                val loopNow = appearance.musicLoopFor(currentTheme)
                val ownSet = loopNow.sounds
                SwitchRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Sounds match the music",
                    subtitle = when {
                        !appearance.themeSounds -> "Off: your sound style everywhere."
                        ownSet != null -> "Now: ${ownSet.label} (goes with ${loopNow.label}). Console-menu, 32-bit and " +
                            "dark fantasy music bring their own sounds; the rest use your style."
                        else -> "Console-menu, 32-bit and dark fantasy music bring their own sounds; this theme uses your style."
                    },
                    checked = appearance.themeSounds,
                    onChange = { onChange(appearance.copy(themeSounds = it)) }
                )
                }
            }
            Spacer(Modifier.height(10.dp))
            ShelfCard {
                SectionLabel("Volume")
                MutedNote("Follows your media volume.")
                Spacer(Modifier.height(8.dp))
                ChipFlow {
                    listOf(25, 50, 75, 100).forEach { v ->
                        Chip("$v %", accent = appearance.soundVolume == v) { onChange(appearance.copy(soundVolume = v)) }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            MoreSettings("Your own sounds") { CustomSoundsCard() }
        }
    }
    CollapsibleSection("Background music", startExpanded = true) {
        BackgroundMusicCard(appearance, onChange)
        // (0.6.15: from Settings › Device, so all music switches are in one place.)
        Spacer(Modifier.height(8.dp))
        SwitchRow(
            Icons.Filled.MusicOff, "Pause music when closed",
            "Closing a dual-screen / clamshell handheld: Spotify, any music app and Voltcap's own music pause. Locking with the power button doesn't.",
            com.shelf.launcher.data.Features.pauseOnClose.state.value, { com.shelf.launcher.data.Features.pauseOnClose.value = it }
        )
        FormGap(8f)
        MoreSettings("Also pause when locking") { SwitchRow(
            Icons.Filled.MusicOff, "Also pause when locking",
            "The power button or the screen timing out pauses music apps too (off: they keep playing with the screen off). Voltcap's own music pauses with the screen off unless \"Keep playing with the screen off\" is on.",
            com.shelf.launcher.data.Features.pauseOnLock.state.value, { com.shelf.launcher.data.Features.pauseOnLock.value = it }
        ) }
    }
    CollapsibleSection("Video previews", startExpanded = true) {
        SettingsGrid {
            // Update 151: the on / off switch here too (on by default): a game's scraped clip plays over its big
            // background or hero picture once you rest on it.
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Movie,
                    title = "Video previews",
                    subtitle = "Rest on a game to play its clip over Game art or Blurred art. Your wallpaper, Animated theme and Black stay as selected.",
                    checked = appearance.videoPreviews,
                    onChange = { onChange(appearance.copy(videoPreviews = it)) },
                    modifier = m
                )
            }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.Movie,
                    title = "Video sound",
                    subtitle = if (appearance.videoPreviews) {
                        "Play the preview clips with their sound."
                    } else {
                        "Video previews are off (Home › Extras on the home screen) — turning this on switches them on too."
                    },
                    checked = appearance.videoSound && appearance.videoPreviews,
                    onChange = { onChange(appearance.copy(videoSound = it, videoPreviews = appearance.videoPreviews || it)) },
                    modifier = m
                )
            }
        }
    }
}

/**
 * Which buttons control the music from the home screen. Each chip cycles
 * through the choices; "Select + …" means hold Select and press the button.
 */
@Composable
private fun MusicControlsCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    val buttons = com.shelf.launcher.data.MusicButton.values()
    ShelfCard {
        SectionLabel("Music controls")
        MutedNote(
            "Control Spotify (or whatever is playing) without opening anything. Press a chip to change its " +
                "button. \"Select + …\" = hold Select, press the other button; Select alone still opens the menu."
        )
        com.shelf.launcher.data.MusicAction.values().forEach { action ->
            val current = appearance.musicButtons[action] ?: com.shelf.launcher.data.MusicButton.NONE
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    action.label,
                    color = ShelfTheme.colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Chip(current.label, accent = current != com.shelf.launcher.data.MusicButton.NONE) {
                    // Next button nobody else uses (Off can always be picked).
                    val taken = appearance.musicButtons.filterKeys { it != action }.values.toSet() +
                        appearance.hotkeys.map { it.button }
                    var next = current
                    do {
                        next = buttons[(next.ordinal + 1) % buttons.size]
                    } while (next != com.shelf.launcher.data.MusicButton.NONE && next in taken)
                    onChange(appearance.copy(musicButtons = appearance.musicButtons + (action to next)))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Chip("Reset to defaults", accent = false) {
            onChange(appearance.copy(musicButtons = com.shelf.launcher.data.DEFAULT_MUSIC_BUTTONS))
        }
    }
}

/** Shelf as the device's home screen. */
@Composable
private fun HomeLauncherCard() {
    val context = LocalContext.current
    var refresh by remember { mutableStateOf(0) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val isDefault = remember(refresh) { com.shelf.launcher.data.HomeLauncher.isDefault(context) }
    val offered = remember(refresh) { com.shelf.launcher.data.HomeLauncher.isOffered(context) }
    ShelfCard {
        SectionLabel("Home app")
        if (isDefault) {
            Text("✓ Voltcap is your home app", color = ShelfTheme.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
        }
        MutedNote(
            when {
                isDefault -> "The home button and starting the device open Voltcap."
                offered -> "Voltcap can be picked as the home app — choose it in Android's list."
                else -> "Make Voltcap open on the home button and when the device starts, like a console."
            }
        )
        Spacer(Modifier.height(10.dp))
        ChipFlow {
            if (!isDefault) {
                Chip("Use Voltcap as home app") {
                    com.shelf.launcher.data.HomeLauncher.setOffered(context, true)
                    refresh++
                }
            } else {
                Chip("Choose another home app", accent = false) {
                    com.shelf.launcher.data.HomeLauncher.openHomePicker(context)
                }
            }
            if (offered && !isDefault) {
                Chip("Stop offering Voltcap", accent = false) {
                    com.shelf.launcher.data.HomeLauncher.setOffered(context, false)
                    refresh++
                }
            }
        }
    }
}

/** Lets each interface sound be swapped for an audio file of your own. */
/** Settings › Music & sound › Background music: the theme's own loop, your own file, or off — with its own volume. */
@Composable
private fun BackgroundMusicCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("BackgroundMusicCard")
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    // Copying the file (up to 30 MB) runs off the main thread.
    val importScope = androidx.compose.runtime.rememberCoroutineScope()
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importScope.launch {
            val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { BackgroundMusicFiles.import(context, uri) }
            if (result.error != null) {
                error = result.error
            } else {
                error = null
                onChange(
                    appearance.copy(
                        musicMode = com.shelf.launcher.data.BackgroundMusicMode.CUSTOM,
                        musicCustomName = result.name,
                        musicCustomStamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }
    ShelfCard {
        RowChoice(
            "Background music",
            com.shelf.launcher.data.BackgroundMusicMode.values(),
            appearance.musicMode,
            { it.label }
        ) { onChange(appearance.copy(musicMode = it)) }
        MutedNote(
            "Theme music is a calm, endless loop composed for Voltcap — built in, nothing to download. " +
                "It pauses while a game or another app is in front, and while a music app is playing."
        )
        // Update 202: the music fades out when the screen goes off / the screensaver fades to black, unless this is on.
        Spacer(Modifier.height(6.dp))
        SwitchRow(
            Icons.Filled.MusicOff, "Keep playing with the screen off",
            "Off: the music fades out when the screen turns off, the lid closes or the screensaver fades to black, and comes back when you do. " +
                "(\"Pause music when closed\", further down this section, still pauses it when the lid closes.)",
            com.shelf.launcher.data.Features.keepMusicScreenOff.state.value,
            { com.shelf.launcher.data.Features.keepMusicScreenOff.value = it }
        )
        if (appearance.musicMode == com.shelf.launcher.data.BackgroundMusicMode.THEME) {
            Spacer(Modifier.height(10.dp))
            // The loops Voltcap has (many themes share one): pick one, or let the theme decide. Under each:
            // which themes use it.
            SectionLabel("Track")
            val loops = remember {
                com.shelf.launcher.ui.theme.MusicLoop.values().map { loop ->
                    loop to com.shelf.launcher.ui.theme.AppTheme.values().filter { it.musicLoop == loop }
                }
            }
            val picked = com.shelf.launcher.ui.theme.MusicLoop.named(appearance.musicTrack)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Chip("Follow the theme", accent = picked == null) { onChange(appearance.copy(musicTrack = "")) }
                MutedNote("Each theme plays the loop that fits it. Under each loop: the themes that use it.")
                FormGap(8f)
                loops.forEach { (loop, users) ->
                    Chip(loop.label, accent = picked == loop) { onChange(appearance.copy(musicTrack = loop.name)) }
                    if (!fewWords()) MutedNote("Used by: " + users.take(6).joinToString(", ") { it.label } + if (users.size > 6) " and ${users.size - 6} more" else "")
                }
            }
        }
        if (appearance.musicMode == com.shelf.launcher.data.BackgroundMusicMode.CUSTOM) {
            Spacer(Modifier.height(10.dp))
            LabelWithActions(label = {
                Column {
                    Text("Your track", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    FullText(
                        appearance.musicCustomName.ifBlank { "None picked yet" },
                        color = ShelfTheme.textMuted, fontSize = 11.sp, reserve = false
                    )
                }
            }) {
                Chip("Choose…", accent = false) { pick.launch(arrayOf("audio/*")) }
                if (appearance.musicCustomName.isNotBlank()) {
                    Chip("Remove", accent = false) {
                        BackgroundMusicFiles.clear(context)
                        onChange(appearance.copy(musicCustomName = "", musicCustomStamp = System.currentTimeMillis()))
                    }
                }
            }
            error?.let {
                Spacer(Modifier.height(6.dp))
                Text(it, color = com.shelf.launcher.ui.theme.Ds.danger, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        PercentSlider(
            "Music volume (separate from the interface sounds)",
            appearance.musicVolume,
            { onChange(appearance.copy(musicVolume = it)) },
            enabled = appearance.musicMode != com.shelf.launcher.data.BackgroundMusicMode.OFF
        )
    }
}

@Composable
private fun CustomSoundsCard() {
    com.shelf.launcher.Breadcrumbs.mark("CustomSoundsCard")
    val context = LocalContext.current
    val sounds = LocalUiSounds.current
    // Bumped after every change so the "Custom" labels re-read.
    var version by remember { mutableStateOf(0) }
    var picking by remember { mutableStateOf<UiSound?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    // Reading the picked file (up to 3 MB, maybe from a cloud provider) runs off the main thread (update 91).
    val importScope = androidx.compose.runtime.rememberCoroutineScope()
    val pickSound = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val sound = picking
        picking = null
        if (uri != null && sound != null) importScope.launch {
            val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { CustomSounds.import(context, sound, uri) }
            error = result
            sounds?.reload(sound)
            version++
            if (result == null) sounds?.play(sound)
        }
    }
    ShelfCard {
        SectionLabel("Your own sounds")
        MutedNote("Pick a short audio file (MP3, OGG, WAV…) for any of these. Reset brings back Voltcap's own sound.")
        error?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = com.shelf.launcher.ui.theme.Ds.danger, fontSize = 12.sp)
        }
        UiSound.values().forEach { sound ->
            val custom = remember(version) { CustomSounds.has(context, sound) }
            Spacer(Modifier.height(10.dp))
            LabelWithActions(label = {
                Column {
                    Text(sound.label, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (custom) "Your sound" else "Voltcap's sound", color = ShelfTheme.textMuted, fontSize = 11.sp)
                }
            }) {
                Chip("Play", accent = false) { sounds?.play(sound) }
                Chip("Choose…", accent = false) {
                    picking = sound
                    pickSound.launch(arrayOf("audio/*"))
                }
                if (custom) {
                    Chip("Reset", accent = false) {
                        CustomSounds.clear(context, sound)
                        sounds?.reload(sound)
                        version++
                    }
                }
            }
        }
    }
}

/** A row of colour dots; the first (⌀) means "theme default". */
@Composable
internal fun ColorChoices(choices: List<Int>, selected: Int?, onPick: (Int?) -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("ColorChoices")
    ChipFlow {
        ColorDot(null, selected == null) { onPick(null) }
        choices.forEach { argb -> ColorDot(argb, selected == argb) { onPick(argb) } }
    }
}

@Composable
private fun ColorDot(argb: Int?, selected: Boolean, onClick: () -> Unit) {
    com.shelf.launcher.Breadcrumbs.mark("ColorDot")
    Box(
        Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(argb?.let { Color(it) } ?: winTint(0.08f))
            .border(
                if (selected) 3.dp else 1.dp,
                if (selected) ShelfTheme.colors.textPrimary else winTint(0.2f),
                CircleShape
            )
            .shelfClickable(CircleShape) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (argb == null) Text("⌀", color = ShelfTheme.textMuted, fontSize = 14.sp)
    }
}

// ---- Profile ----

/** Week / month / year recaps, one press each (Settings › Stats and › Profile). */
@Composable
internal fun RecapsCard(onOpen: (com.shelf.launcher.data.YearRecap.Period) -> Unit) {
    val Y = com.shelf.launcher.data.YearRecap
    val context = LocalContext.current
    val now = remember { com.shelf.launcher.data.YearRecap.Kind.values().map { Y.period(it) } }
    // (857: the three recaps as cards with their time on them - a paragraph and five small buttons told nothing yet.)
    val times by androidx.compose.runtime.produceState<List<Long>?>(null, com.shelf.launcher.data.Features.recapOtherDevices.state.value) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { Y.totals(context, now) }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        now.forEachIndexed { i, p -> RecapEntry("This ${p.kind.label.lowercase()}", times?.get(i), Modifier.weight(1f)) { onOpen(p) } }
    }
    Spacer(Modifier.height(10.dp))
    ChipFlow {
        Chip("Last week", accent = false) { onOpen(Y.period(com.shelf.launcher.data.YearRecap.Kind.WEEK, -1)) }
        Chip("Last month", accent = false) { onOpen(Y.period(com.shelf.launcher.data.YearRecap.Kind.MONTH, -1)) }
        Chip("Last year", accent = false) { onOpen(Y.period(com.shelf.launcher.data.YearRecap.Kind.YEAR, -1)) }
    }
    Spacer(Modifier.height(6.dp))
    MutedNote("Your recaps: a podium, streaks and when you played. The year's opens by itself every December and on your Voltcap anniversary.")
}

/** 857: one recap as a card: which one, the time in it, and that it opens. */
@Composable
private fun RecapEntry(label: String, ms: Long?, modifier: Modifier, onClick: () -> Unit) {
    val shape = uiRounded(16.dp)
    val accent = ShelfTheme.accent
    Column(
        modifier.voltSurface(shape)
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(accent.copy(alpha = 0.26f), accent.copy(alpha = 0.05f))), shape)
            .shelfClickable(shape) { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        FullText(label, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, reserve = false)
        FullText(ms?.let { if (it <= 0L) "0 min" else com.shelf.launcher.data.PlaytimeStore.format(it) } ?: " ", color = ShelfTheme.colors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black, reserve = false)
        FullText("Open the recap", color = ShelfTheme.textMuted, fontSize = 11.sp, maxLines = 2, reserve = false)
    }
}

@Composable
internal fun ProfileContent(
    connected: Boolean,
    profile: RaUserProfile?,
    stats: RaProfileStats,
    completion: Collection<RaCompletionEntry>,
    recent: List<RaRecentAchievement>,
    onOpenGame: (Int) -> Unit = {},
    /** 921: the button to Settings › Accounts while nothing is connected (Settings itself has the accounts beside it). */
    connect: (@Composable () -> Unit)? = null
) {
    com.shelf.launcher.Breadcrumbs.mark("ProfileContent")
    if (!connected && profile == null) {
        ShelfCard {
            EmptyState("Connect RetroAchievements under Accounts to see your profile, awards and unlocks here.", icon = Icons.Filled.EmojiEvents, action = connect)
        }
    } else {

    // Who you are
    ShelfCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val avatar = profilePictureUrl(RaBadges.mediaUrl(profile?.UserPic))
            if (avatar != null) {
                AsyncImage(
                    model = avatar, contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.size(64.dp).clip(uiRounded(16.dp))
                )
            } else {
                IconBadge(Icons.Filled.Person, size = 64.dp) // (921: a figure, not an empty square)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(profile?.User ?: "—", color = ShelfTheme.colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    listOfNotNull(
                        profile?.TotalPoints?.let { "%,d points".format(it) },
                        profile?.TotalTruePoints?.let { "%,d RetroPoints".format(it) },
                        profile?.Rank?.let { "rank #%,d".format(it) }
                    ).joinToString("  ·  "),
                    color = ShelfTheme.textMuted,
                    fontSize = 13.sp
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))

    // Totals
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        StatTile("Played", stats.gamesPlayed.toString(), Modifier.weight(1f))
        StatTile("Mastered", stats.mastered.toString(), Modifier.weight(1f))
        StatTile("Beaten", stats.beaten.toString(), Modifier.weight(1f))
        val pct = if (stats.achievementsPossible > 0) stats.achievementsEarned * 100 / stats.achievementsPossible else 0
        StatTile("Unlocks", "${stats.achievementsEarned} ($pct%)", Modifier.weight(1f))
    }
    Spacer(Modifier.height(12.dp))

    // Games you've been playing lately, with how far along you are.
    val lately = completion
        .withIndex()
        .sortedWith(compareByDescending<IndexedValue<RaCompletionEntry>> { it.value.MostRecentAwardedDate ?: "" }
            .thenBy { it.index })
        .map { it.value }
        .filter { (it.MaxPossible ?: 0) > 0 }
        .take(5)
    ShelfCard {
        SectionLabel("Currently playing")
        if (lately.isEmpty()) {
            EmptyState("No games with progress yet.")
        } else {
            // A (or a tap) on a game: its achievements, opened on the ones still missing.
            lately.forEach { entry -> ProgressRow(entry, onClick = entry.GameID?.let { id -> { onOpenGame(id) } }) }
        }
    }
    Spacer(Modifier.height(12.dp))

    // Recent awards
    val awarded = completion
        .filter { RaAward.from(it.HighestAwardKind) != null }
        .sortedByDescending { it.HighestAwardDate ?: "" }
        .take(8)
    ShelfCard {
        SectionLabel("Recent awards")
        if (awarded.isEmpty()) {
            EmptyState("No mastered or beaten games yet.")
        } else {
            awarded.forEach { entry -> AwardRow(entry, onClick = entry.GameID?.let { id -> { onOpenGame(id) } }) }
        }
    }
    Spacer(Modifier.height(12.dp))

    // Recent unlocks, one row per game (its unlocks under it); A on a game opens its achievements.
    ShelfCard {
        SectionLabel("Unlocked this week")
        if (recent.isEmpty()) {
            EmptyState("Nothing unlocked in the last 7 days.")
        } else {
            val byGame = recent.groupBy { it.GameID ?: -(it.GameTitle?.hashCode() ?: 0) }.values.toList()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                byGame.take(8).forEach { list -> UnlockGameRow(list, onClick = list.first().GameID?.let { id -> { onOpenGame(id) } }) }
            }
        }
    }
    }
}

/** One game in "Unlocked this week": its icon, name, console and points, then its unlocked badges in a row. */
@Composable
private fun UnlockGameRow(unlocks: List<RaRecentAchievement>, onClick: (() -> Unit)?) {
    val first = unlocks.first()
    val shape = uiRounded(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ShelfTheme.colors.surfaceRaised.copy(alpha = 0.6f))
            .then(if (onClick != null) Modifier.shelfClickable(shape) { onClick() } else Modifier)
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val icon = RaBadges.mediaUrl(first.GameIcon)
            if (icon != null) AsyncImage(model = icon, contentDescription = null, modifier = Modifier.size(38.dp).clip(uiRounded(8.dp)))
            else Box(Modifier.size(38.dp).clip(uiRounded(8.dp)).background(ShelfTheme.accent.copy(alpha = 0.2f)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                FullText(first.GameTitle ?: "Game", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
                FullText(listOfNotNull(first.ConsoleName, "${unlocks.size} unlocked").joinToString("  ·  "), color = ShelfTheme.textMuted, fontSize = 11.sp,
                    maxLines = 2, reserve = false)
            }
            Text("${unlocks.sumOf { it.Points ?: 0 }} pts", color = ShelfTheme.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            unlocks.take(8).forEach { a ->
                val badge = RaBadges.url(a.BadgeName)
                if (badge != null) AsyncImage(model = badge, contentDescription = a.Title, modifier = Modifier.size(30.dp).clip(uiRounded(6.dp)))
            }
            if (unlocks.size > 8) Text("+${unlocks.size - 8}", color = ShelfTheme.textMuted, fontSize = 11.sp)
            Spacer(Modifier.weight(1f))
            FullText(unlocks.first().Title ?: "", color = ShelfTheme.textMuted, fontSize = 11.sp, maxLines = 2, reserve = false,
                modifier = Modifier.weight(2f, fill = false))
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    com.shelf.launcher.Breadcrumbs.mark("StatTile")
    Column(
        modifier
            .clip(uiRounded(14.dp))
            .background(ShelfTheme.colors.surfaceRaised)
            .padding(12.dp)
    ) {
        FullText(value, color = ShelfTheme.colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, reserve = false)
        Row(verticalAlignment = Alignment.CenterVertically) { StatMark(label); Text(label, color = ShelfTheme.textMuted, fontSize = 11.sp) }
    }
}

/** A game with its icon, console and a progress bar of unlocks. */
@Composable
private fun ProgressRow(entry: RaCompletionEntry, onClick: (() -> Unit)? = null) {
    val possible = entry.MaxPossible ?: 0
    val earned = maxOf(entry.NumAwarded ?: 0, entry.NumAwardedHardcore ?: 0)
    val fraction = if (possible > 0) (earned.toFloat() / possible).coerceIn(0f, 1f) else 0f
    val award = RaAward.from(entry.HighestAwardKind)
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(uiRounded(12.dp)).shelfClickable(uiRounded(12.dp)) { onClick() } else Modifier)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = RaBadges.mediaUrl(entry.ImageIcon)
        if (icon != null) {
            AsyncImage(model = icon, contentDescription = null, modifier = Modifier.size(42.dp).clip(uiRounded(8.dp)))
        } else {
            Box(Modifier.size(42.dp).clip(uiRounded(8.dp)).background(ShelfTheme.accent.copy(alpha = 0.2f)))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FullText(entry.Title ?: "Game", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false,
                    modifier = Modifier.weight(1f, fill = false))
                if (award != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(award.label.uppercase(), color = winAccentInk(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(entry.ConsoleName ?: "", color = ShelfTheme.textMuted, fontSize = 11.sp)
            Spacer(Modifier.height(5.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(uiRounded(3.dp))
                    .background(winTint(0.12f))
            ) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(ShelfTheme.accent))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text("${(fraction * 100).toInt()} %", color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("$earned/$possible", color = ShelfTheme.textMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AwardRow(entry: RaCompletionEntry, onClick: (() -> Unit)? = null) {
    com.shelf.launcher.Breadcrumbs.mark("AwardRow")
    val award = RaAward.from(entry.HighestAwardKind)
    if (award != null) {
    val tint = when (award) {
        RaAward.MASTERED -> Color(0xFFF5C542)
        RaAward.COMPLETED -> Color(0xFFD5DAE1)
        RaAward.BEATEN_HARDCORE -> Color(0xFF7FD3F5)
        RaAward.BEATEN -> Color(0xFFB0BEC5)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(uiRounded(12.dp)).shelfClickable(uiRounded(12.dp)) { onClick() } else Modifier)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = RaBadges.mediaUrl(entry.ImageIcon)
        if (icon != null) {
            AsyncImage(model = icon, contentDescription = null, modifier = Modifier.size(38.dp).clip(uiRounded(8.dp)))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            FullText(entry.Title ?: "Game", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
            Text(entry.ConsoleName ?: "", color = ShelfTheme.textMuted, fontSize = 11.sp)
        }
        Box(
            Modifier
                .clip(uiRounded(50))
                .background(tint.copy(alpha = 0.18f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(award.label, color = tint.onWindow(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
    }
}

// ---- Category order ----

/**
 * Pass 4 / update 375: Settings › Categories › Home layout per category. Every category (All games, specials, consoles,
 * collections) with the layout it shows; pressing one opens the confirmable layout picker (picture, description, Apply,
 * Follow the default, Cancel). Many categories can be edited without leaving Settings; editing one never moves you to it,
 * and the default layout is only ever changed by picking a layout in a category that has no layout of its own.
 */
@Composable
private fun CategoryLayoutsCard(appearance: AppearanceSettings) {
    // (Read as state, so the card follows every change.)
    com.shelf.launcher.data.Features.catLayouts.state.value; com.shelf.launcher.data.Features.catLayoutDefault.state.value
    val all = com.shelf.launcher.data.CategoryLayouts.all()
    val def = com.shelf.launcher.data.CategoryLayouts.defaultLayout() ?: appearance.homeLayout
    val here = CategoryLayoutActions.currentKey()
    val keys = CategoryLayoutActions.keys()
    var editing by remember { mutableStateOf<String?>(null) }
    ShelfCard {
        SectionLabel("Every category")
        MutedNote("Press a category to pick its layout. The others follow the default (${def.label}).")
        Spacer(Modifier.height(6.dp))
        keys.forEach { k ->
            val own = all[k]
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(com.shelf.launcher.data.categoryKeyLabel(k) + if (k == here) " (you're here)" else "",
                        color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (own != null) own.label else "Follows the default · ${def.label}", color = ShelfTheme.textMuted, fontSize = 12.sp)
                }
                Chip("Change", accent = own != null) { editing = k }
            }
        }
        if (all.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Chip("Reset all", accent = false) { CategoryLayoutActions.clear() }
        }
    }
    editing?.let { k ->
        val own = all[k]
        val name = com.shelf.launcher.data.categoryKeyLabel(k)
        LayoutPickerDialog(
            title = "Home layout · $name",
            note = if (own != null) "$name opens in ${own.label}. Choose another and Apply, or follow the default (${def.label})."
            else "$name follows the default (${def.label}). Choose a layout and Apply to give it its own.",
            active = own ?: def,
            onApply = { l -> CategoryLayoutActions.apply(k, l) },
            onDismiss = { editing = null },
            followLabel = "Follow default",
            followsDefault = own == null,
            onFollow = { CategoryLayoutActions.apply(k, null) }
        )
    }
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun CategoryGameLooksCard(appearance: AppearanceSettings) {
    com.shelf.launcher.data.Features.catGameLooks.state.value
    val all = com.shelf.launcher.data.CategoryGameLooks.all()
    val key = CategoryLayoutActions.currentKey()
    val own = all[key]
    val name = com.shelf.launcher.data.categoryKeyLabel(key)
    val choices = listOf(
        com.shelf.launcher.data.CardArtType.COVER, com.shelf.launcher.data.CardArtType.CAPSULE, com.shelf.launcher.data.CardArtType.CASE,
        com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC, com.shelf.launcher.data.CardArtType.DISC
    )
    ShelfCard {
        SectionLabel("This category: $name")
        MutedNote(
            if (own != null) "$name always shows its games as ${own.label}. Pick another game look while you're in it and it keeps that one."
            else "$name shows its games the way its home layout does (${appearance.cardArtType.label})."
        )
        Spacer(Modifier.height(6.dp))
        ChipFlow {
            choices.forEach { c -> Chip(c.label, accent = own == c) { CategoryGameLookActions.set(c) } }
            Chip("Follow the layout", accent = own == null) { CategoryGameLookActions.set(null) }
        }
        if (all.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            SectionLabel("Categories with their own game look")
            Spacer(Modifier.height(4.dp))
            all.entries.sortedBy { com.shelf.launcher.data.categoryKeyLabel(it.key) }.forEach { (k, l) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${com.shelf.launcher.data.categoryKeyLabel(k)} · ${l.label}", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Chip("Reset", accent = false) { CategoryGameLookActions.reset(k) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Chip("Reset all", accent = false) { CategoryGameLookActions.clear() }
        }
    }
    Spacer(Modifier.height(10.dp))
}

/** Pass 5: what Settings › Categories › Game look per category does (set by the launcher screen). */
internal object CategoryGameLookActions {
    var set: (com.shelf.launcher.data.CardArtType?) -> Unit = {}
    var reset: (String) -> Unit = {}
    var clear: () -> Unit = {}
}

/** Pass 4: what Settings › Categories › Home layout per category does (set by the launcher screen, which has the view model). */
internal object CategoryLayoutActions {
    var currentKey: () -> String = { "ALL" }
    var keys: () -> List<String> = { listOf("ALL") }
    var apply: (String, com.shelf.launcher.data.HomeLayout?) -> Unit = { _, _ -> }
    var set: (com.shelf.launcher.data.HomeLayout?) -> Unit = {}
    var reset: (String) -> Unit = {}
    var clear: () -> Unit = {}
}

private fun categoryLabel(key: String): String = when (key) {
    CategorySettings.ALL -> "All"
    CategorySettings.CONSOLES -> "Consoles (each console)"
    CategorySettings.COLLECTIONS -> "Collections, franchises & status"
    // Update 132: only shown on the Cross menu.
    SpecialFilter.TROPHIES.name -> "Achievements (Cross menu only)"
    else -> runCatching { SpecialFilter.valueOf(key).label }.getOrDefault(key)
}

@Composable
private fun CategoryOrderCard(
    categories: CategorySettings,
    onMove: (String, Int) -> Unit,
    onToggleHidden: (String) -> Unit,
    onReset: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("CategoryOrderCard")
    val known = CategorySettings.known(SpecialFilter.values().map { it.name })
    val order = categories.normalized(known)
    ShelfCard {
        SectionLabel("Category order")
        MutedNote("The order of the category pills above the dock, and of L2 / R2. Hidden ones are skipped.")
        Spacer(Modifier.height(8.dp))
        // QA pass 3 (D36): rows keyed by category and focus kept on the category that moved, so ▲ / ▲ / ▲ keeps moving the
        // same one (before, focus stayed on the row slot and the next press moved the neighbour). At the top / bottom the
        // pressed arrow turns off, so focus goes to the other arrow of the same category.
        val ups = androidx.compose.runtime.remember { mutableMapOf<String, androidx.compose.ui.focus.FocusRequester>() }
        val downs = androidx.compose.runtime.remember { mutableMapOf<String, androidx.compose.ui.focus.FocusRequester>() }
        var follow by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Pair<String, Int>?>(null) }
        androidx.compose.runtime.LaunchedEffect(follow, order) {
            val (k, d) = follow ?: return@LaunchedEffect
            val i = order.indexOf(k)
            val wantUp = if (d < 0) i > 0 else i == order.lastIndex
            runCatching { (if (wantUp) ups[k] else downs[k])?.requestFocus() }
            follow = null
        }
        order.forEachIndexed { index, key -> androidx.compose.runtime.key(key) {
            val hidden = key in categories.hidden
            val up = ups.getOrPut(key) { androidx.compose.ui.focus.FocusRequester() }
            val down = downs.getOrPut(key) { androidx.compose.ui.focus.FocusRequester() }
            // (838: on a narrow screen the buttons stand under the name - "Achievements" broke inside the word beside them)
            LabelWithActions(Modifier.padding(vertical = 4.dp), label = {
                Text(
                    "${index + 1}.  ${categoryLabel(key)}",
                    color = if (hidden) ShelfTheme.textMuted else ShelfTheme.colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }) {
                Chip("▲", accent = false, enabled = index > 0, modifier = Modifier.focusRequester(up)) { onMove(key, -1); follow = key to -1 }
                Chip("▼", accent = false, enabled = index < order.lastIndex, modifier = Modifier.focusRequester(down)) { onMove(key, 1); follow = key to 1 }
                Chip(if (hidden) "Hidden" else "Shown", accent = !hidden) { onToggleHidden(key) }
            }
        } }
        Spacer(Modifier.height(8.dp))
        Chip("Reset order", accent = false, onClick = onReset)
    }
}

/**
 * Update 133: Settings › Home › Save changes for — All layouts / Only <the layout on screen> (data/LayoutOnly.kt). What
 * changes in Settings › Home while "Only" is picked is kept for that layout; the others keep the shared settings. Back to
 * "All layouts" each time you leave Settings › Home.
 */
@Composable
private fun LayoutOnlyCard(appearance: AppearanceSettings, onAppearanceChange: (AppearanceSettings) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val layout = appearance.homeLayout
    // Noting what changes starts here and is kept when Settings › Home closes (or another tab opens).
    androidx.compose.runtime.DisposableEffect(Unit) {
        com.shelf.launcher.data.LayoutOnly.begin(context, layout)
        onDispose { com.shelf.launcher.data.LayoutOnly.end(context) }
    }
    val only = com.shelf.launcher.data.LayoutOnly.onlyThis.value
    val own = com.shelf.launcher.data.LayoutOnly.count(context, layout)
    // (854: on a sub-page one line - with its explanation it took the top quarter of a handheld's screen on every page of Home. "Only" keeps
    // its words everywhere: it changes what the page does.)
    val inPage = subpageMemory[LocalSettingsSection.current ?: currentSection] != null
    if (settingShows("Save changes for one layout", more = !only && own == 0)) ShelfCard {
        if (inPage) MutedNote("Save changes for") else SectionLabel("Save changes for")
        ChipFlow {
            Chip("All layouts", accent = !only) { com.shelf.launcher.data.LayoutOnly.setOnlyThis(context, false) }
            Chip("Only " + layout.label, accent = only) { com.shelf.launcher.data.LayoutOnly.setOnlyThis(context, true) }
        }
        if (inPage && !only) return@ShelfCard
        Spacer(Modifier.height(4.dp))
        MutedNote(
            if (only) "What you change in Settings › Home now is kept for ${layout.label} only; the other layouts keep theirs. Back to All layouts when you leave Settings › Home."
            else "What you change in Settings › Home is for every layout. Pick Only ${layout.label} to keep changes for this layout alone."
        )
        if (own > 0) {
            Spacer(Modifier.height(6.dp))
            MutedNote("${layout.label} has $own setting${if (own == 1) "" else "s"} of its own.")
            Spacer(Modifier.height(4.dp))
            ChipFlow {
                Chip("Use the shared settings here again", accent = false) {
                    if (com.shelf.launcher.data.LayoutOnly.clear(context, layout)) onAppearanceChange(com.shelf.launcher.data.AppearanceStore(context).load())
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
}

/** Settings › Startup intro › Preview: plays the intro full screen; any button or tap ends it early. */
@Composable
private fun IntroPreviewDialog(style: com.shelf.launcher.data.IntroStyle, onDone: () -> Unit) {
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    Dialog(onDismissRequest = onDone, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ImmersiveDialogWindow()
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .focusRequester(focus)
                .focusable()
                .onKeyEvent { e -> if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyUp) onDone(); true }
                .pointerInput(Unit) { detectTapGestures { onDone() } }
        ) {
            VoltcapIntro(onDone = onDone, style = style)
        }
    }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(50); runCatching { focus.requestFocus() } }
}

/** Settings › Backup: keep Voltcap's files in its private folder or in a visible "Voltcap" folder. */
@Composable
private fun AppStorageCard() {
    val context = LocalContext.current
    var root by remember { mutableStateOf(com.shelf.launcher.data.AppStorage.useRootFolder(context)) }
    var refresh by remember { mutableStateOf(0) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val o = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refresh++ }
        lifecycleOwner.lifecycle.addObserver(o)
        onDispose { lifecycleOwner.lifecycle.removeObserver(o) }
    }
    val allowed = remember(refresh) { com.shelf.launcher.data.AppStorage.canUseRootFolder() }
    ShelfCard {
        SectionLabel("Where Voltcap keeps its files")
        LongNote("Saved artwork, guides, your music and sounds, ROM list, RetroAchievements data, crash reports, settings snapshots and a full settings copy (Settings/voltcap-settings.json), and Drive sync backups / conflicts. Only Android's own settings database and your sign-ins have to stay private.")
        Spacer(Modifier.height(6.dp))
        RadioLine("Voltcap's private folder", !root, "Android/data — hidden, removed with the app.") {
            root = false; com.shelf.launcher.data.AppStorage.setUseRootFolder(context, false)
        }
        RadioLine("A \"Voltcap\" folder on the storage", root, "Internal storage / Voltcap — you can see, copy and back it up; it stays if the app is removed.") {
            root = true; com.shelf.launcher.data.AppStorage.setUseRootFolder(context, true)
        }
        if (root && !allowed) {
            Spacer(Modifier.height(6.dp))
            MutedNote("Needs \"All files access\" for Voltcap. Until then it keeps using the private folder.")
            FormGap(8f)
            ChipFlow {
                Chip("Allow all files access") {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                                .setData(android.net.Uri.parse("package:" + context.packageName))
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            }
        }
        if (root) {
            Spacer(Modifier.height(4.dp))
            MutedNote("Takes effect the next time Voltcap starts; everything is copied over then (saved art is fetched again instead).")
        }
    }
}


/** "750 MB" / "2.5 GB". */
private fun formatMb(mb: Int): String = if (mb >= 1024) {
    val gb = mb / 1024f
    if (gb >= 10f || gb == gb.toInt().toFloat()) "${gb.toInt()} GB" else "%.1f GB".format(java.util.Locale.US, gb)
} else "$mb MB"


/** [base]'s strength and brightness with [hueFrom]'s hue (at least [minSat] / [minVal]), as ARGB. */
internal fun withHueOf(hueFrom: Int, base: Int, minSat: Float, minVal: Float): Int {
    val h = FloatArray(3).also { android.graphics.Color.colorToHSV(hueFrom, it) }
    val b = FloatArray(3).also { android.graphics.Color.colorToHSV(base, it) }
    return android.graphics.Color.HSVToColor(floatArrayOf(h[0], maxOf(b[1], minSat), maxOf(b[2], minVal)))
}

/** Appearance › Music player: the home screen's music player and its lyrics. */
@Composable
private fun MusicPlayerAppearance(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
        // (947: whether it shows at all comes first.)
        SettingsGrid {
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Music player",
                    subtitle = "A small player in the top-left corner while Spotify or another music app plays. " +
                        com.shelf.launcher.data.ShelfNotificationListener.requirementNote(androidx.compose.ui.platform.LocalContext.current),
                    checked = appearance.miniPlayer,
                    onChange = { onChange(appearance.copy(miniPlayer = it)) },
                    modifier = m
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        // Edit Home: move the player anywhere on the home screen (touch or controller), not only a corner.
        if (settingShows("Anywhere with Edit Home", more = HomeWidgets.position(HomeWidgets.MUSIC) == null)) {
        ShelfCard {
            SectionLabel("Position")
            MutedNote("Pick a corner below, or put it anywhere with Edit Home (also in the home Options menu). Settings closes while you move it.")
            Spacer(Modifier.height(6.dp))
            ChipFlow {
                Chip("Edit Home…") { HomeEditState.open() }
                if (HomeWidgets.position(HomeWidgets.MUSIC) != null) Chip("Back to its corner", accent = false) { HomeWidgets.reset(HomeWidgets.MUSIC) }
            }
        }
        Spacer(Modifier.height(10.dp))
        }
        MoreSettings("Album art behind the players") {
        // The cover's blur behind every music player (corner, R1, full player, second screen, screensaver).
        ShelfCard {
            SectionLabel("Album art behind the players")
            ChipFlow {
                Chip(if (appearance.secondMusicBlurArt) "✓ Blurred album art" else "Blurred album art", accent = appearance.secondMusicBlurArt) {
                    onChange(appearance.copy(secondMusicBlurArt = !appearance.secondMusicBlurArt))
                }
            }
            Spacer(Modifier.height(8.dp))
            PercentSlider(
                "Blur strength",
                appearance.secondMusicBlur,
                { onChange(appearance.copy(secondMusicBlur = it)) },
                enabled = appearance.secondMusicBlurArt
            )
            MutedNote("Behind every music player: the corner and R1 players, the full player, the second screen, over games and the screensaver.")
        }
        Spacer(Modifier.height(10.dp))
        }
        ShelfCard {
            RowChoice("Where the player sits", com.shelf.launcher.data.MusicPlayerPosition.values(), appearance.musicPlayerPosition, { it.label }) {
                onChange(appearance.copy(musicPlayerPosition = it, miniPlayer = true))
            }
            val lyricsContext = androidx.compose.ui.platform.LocalContext.current
            RowChoice("Where the lyrics show", com.shelf.launcher.data.LyricsPosition.values(), appearance.lyricsPosition, { it.label }) {
                onChange(appearance.copy(lyricsPosition = it, miniPlayerLyrics = true, miniPlayer = true))
                // The music themes place their own lyrics: move those too, so the change shows right away
                // whichever background is on ("Away from the cover" keeps the theme's own place).
                when (it) {
                    com.shelf.launcher.data.LyricsPosition.WITH_PLAYER -> com.shelf.launcher.data.MusicLyricsSpot.IN_PLAYER
                    com.shelf.launcher.data.LyricsPosition.TOP -> com.shelf.launcher.data.MusicLyricsSpot.TOP
                    com.shelf.launcher.data.LyricsPosition.BOTTOM -> com.shelf.launcher.data.MusicLyricsSpot.BOTTOM
                    com.shelf.launcher.data.LyricsPosition.AWAY -> null
                }?.let { spot -> com.shelf.launcher.data.MusicThemeSettings.setLyricsSpot(lyricsContext, spot) }
            }
            MoreSettings("How the lyrics move") { LyricsLayoutSettings() }
            MutedNote("A hotkey can show / hide it too (Settings › Controls).")
        }
        Spacer(Modifier.height(10.dp))
        MoreSettings("Visualizer") {
        ShelfCard { CornerVisualizerSettings() }
        Spacer(Modifier.height(10.dp))
        }
        SettingsGrid {
            item { m -> com.shelf.launcher.ui.spotify.LyricsOptInRow(m) }
            item { m ->
                SwitchRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Lyrics under the player",
                    subtitle = if (appearance.miniPlayer) {
                        "The current line of the song, synced when available (from LRCLIB)."
                    } else {
                        "Turn the music player on to see lyrics."
                    },
                    checked = appearance.miniPlayerLyrics && appearance.miniPlayer,
                    onChange = { onChange(appearance.copy(miniPlayerLyrics = it, miniPlayer = appearance.miniPlayer || it)) },
                    modifier = m
                )
            }
            // Update 117.
            more("Player in the layout's style") { m ->
                SwitchRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Player in the layout's style",
                    subtitle = "The small player takes each layout's own look: an LCD on the Circuit board, a white pill on the Channel grid, " +
                        "a flat tile on Live tiles, a wooden label on the Shelf… Off: the album art's colour everywhere.",
                    checked = com.shelf.launcher.data.Features.musicSkins.state.value,
                    onChange = { com.shelf.launcher.data.Features.musicSkins.value = it },
                    modifier = m
                )
            }
        }
}


/** Pick the screensaver's theme: every animated theme (music themes only for [music]), with its badge. */
@Composable
internal fun SaverThemePicker(music: Boolean, current: String?, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    // Update 125: every theme can be the screensaver, the music visualizers too (they move with the music; without
    // music they idle along). The fitting ones come first.
    val themes = remember(music) { AppTheme.values().sortedBy { if (it.motif.reactive == music) 0 else 1 } }
    // (837, D634: the shared window - it scrolls and its button always shows; on a small screen with large text the rest was below the edge.)
    ShelfDialog(icon = androidx.compose.material.icons.Icons.Filled.Palette, title = if (music) "Music theme" else "Theme", subtitle = "For the screensaver", onDismiss = onDismiss, scrollable = false) {
            // (917: beside each other - one a line left two thirds of the window empty and sixty steps to the last one)
            val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
            ClearOfFade { _ -> androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                androidx.compose.foundation.lazy.grid.GridCells.Adaptive(200.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)),
                Modifier.fillMaxWidth().weight(1f, fill = false).sceneFadeEdges(gridState, POPUP_FADE), gridState, horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) { Row {
                    Chip(if (music) "Now playing (default)" else "Your current theme", accent = current == null) { onPick(null) }
                } }
                items(themes.size) { i ->
                    val t = themes[i]
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                        ThemeBadge(t, 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Chip(t.label, accent = current == t.name) { onPick(t.name) }
                    }
                }
            } }
    }
}

/** Appearance › Startup categories: the category Voltcap opens on, and whether the category screen comes first. */
@Composable
private fun StartupCategoriesCard(appearance: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    ShelfCard {
        SectionLabel("Start in")
        MutedNote("The category Voltcap opens on. Continue playing opens on All until you've played something.")
        Spacer(Modifier.height(8.dp))
        ChipFlow {
            // Update 125: more to start in — the smart lists and the Android games.
            buildList {
                addAll(listOf(
                    "RECENT" to "Continue playing", "LAST" to "Where I left off", "ALL" to "All",
                    "FAVORITES" to "Favorites", "MOST_PLAYED" to "Most played",
                    "IN_PROGRESS" to "In progress", "ALMOST_MASTERED" to "Almost mastered", "MASTERED" to "Mastered",
                    "NEVER_PLAYED" to "Never played", "FORGOTTEN" to "Not played lately",
                    "P:" + com.shelf.launcher.ANDROID_GAMES_PLATFORM to "Android games"
                ))
                if (com.shelf.launcher.data.Features.smartContinue.state.value) add("SMART_CONTINUE" to "Smart Continue")
            }.forEach { (key, label) ->
                Chip(label, accent = appearance.startCategory == key) { onChange(appearance.copy(startCategory = key)) }
            }
        }
    }
}

/** Carousel tilt: outward / inward, and both sides or only one (shown while "Tilt the other games" is on). */
@Composable
private fun CarouselTiltChoices() {
    val f = com.shelf.launcher.data.Features
    // Update 104: more carousel views and options (shared by every carousel).
    RowChoice("View", com.shelf.launcher.ui.CarouselView.values(), f.carouselView.state.value, { it.label }) {
        f.carouselView.value = it
        // (Update 134: Arc and Turned row stand on a glossy floor — the reflection comes on with them; switch it off below.
        // Update 147: the Spine wall too, and all three on the dark stage, like a disc loader's case views.)
        if (it.cases) { f.carouselReflect.value = true; f.carouselStage.value = true }
    }
    CarouselViewPreview(f.carouselView.state.value)
    // Update 137: where each view works, said right here (it used to depend on the layout without saying so).
    val v = f.carouselView.state.value
    MutedNote(
        when {
            // (Update 149: the Voltcap row has used the full carousel since update 141.)
            // (Update 238, #21)
            v == com.shelf.launcher.ui.CarouselView.SPINE_PULL -> "${v.label}: the cases packed side by side, spines facing you; the one you're on slides straight out toward you and turns to face you. Real 3D cases with a case look; other looks stand as in Spine wall, the Tiles carousel as in Record flip."
            v.cases -> "${v.label}: real 3D cases in the Voltcap row, Grid, Side menu and TV room carousels. In the Tiles carousel the covers stand as in ${com.shelf.launcher.ui.Carousel.flatView.label}."
            v == com.shelf.launcher.ui.CarouselView.TUCKED || v == com.shelf.launcher.ui.CarouselView.FLIP || v == com.shelf.launcher.ui.CarouselView.FLAT || v == com.shelf.launcher.ui.CarouselView.POP ->
                "${v.label}: every carousel (Voltcap row, Tiles, Grid, Side menu, TV room). With Spines aside (Covers look) the games beside the middle one are slim spines in Grid, Side menu and TV room."
            else -> "${v.label}: every carousel (Voltcap row, Tiles, Grid, Side menu, TV room)."
        } + " Hero has its own carousel (Hero carousel options)."
    )
    FormGap(10f)
    // Update 187: Box flow's box you're on sways as it moves.
    if (v == com.shelf.launcher.ui.CarouselView.BOX_FLOW) SwitchRow(
        Icons.Filled.ViewInAr, "Box sways as you move",
        "The box you're on leans a little into each move and settles facing you when you stop.",
        f.boxFlowTilt.state.value, { f.boxFlowTilt.value = it }
    )
    if (v == com.shelf.launcher.ui.CarouselView.BOX_FLOW) FormGap(8f)
    if (v == com.shelf.launcher.ui.CarouselView.TUCKED || v == com.shelf.launcher.ui.CarouselView.FLIP || v == com.shelf.launcher.ui.CarouselView.FLAT || v == com.shelf.launcher.ui.CarouselView.POP) {
        val sp = f.spineLook.state.value
        ChipFlow { Chip((if (sp) "✓ " else "") + "Spines aside", accent = sp) { f.spineLook.value = !sp } }
    }
    Spacer(Modifier.height(6.dp))
    PercentSlider("Spacing", f.carouselGap.state.value, { f.carouselGap.value = (it / 5) * 5 }, min = 60, max = 160, valueText = { "$it %" })
    // Update 185: the gap set by hand alone, or wider for a short list.
    SwitchRow(
        Icons.Filled.ViewInAr, "Spread out a short list",
        "With only a few games they stand further apart, so the sides aren't empty. Off: Spacing alone sets the gap.",
        f.carouselSpread.state.value, { f.carouselSpread.value = it }
    )
    FormGap(8f)
    SwitchRow(
        // (Update 325, Toni: turning it off made the cartridges' carousel smooth on the Thor — every game drawn twice.)
        Icons.Filled.ViewInAr, "Reflection", "A faint mirror image of each game under it, as on a glossy floor. Every game is drawn twice — with To the edge and the cartridges / discs looks, off makes scrolling smoother.",
        f.carouselReflect.state.value, { f.carouselReflect.value = it }
    )
    FormGap(8f)
    // Update 147: the black stage of a disc loader's case views (on with Arc, Spine wall and Turned row).
    SwitchRow(
        Icons.Filled.ViewInAr, "Dark stage", "The carousel stands on a dark floor that fades into black, the background dimmed around it.",
        f.carouselStage.state.value, { f.carouselStage.value = it }
    )
    FormGap(8f)
    // Update 187.
    if (f.carouselStage.state.value) SwitchRow(
        Icons.Filled.ViewInAr, "Stage in the game's colours",
        "The stage's light and floor take the colours of the cover you're on, gliding to the next game's. Off: your colour.",
        f.carouselStageGameColor.state.value, { f.carouselStageGameColor.value = it }
    )
    if (f.carouselStage.state.value) FormGap(8f)
    // Update 134: real 3D cases in any view.
    SwitchRow(
        Icons.Filled.ViewInAr, "3D cases",
        if (f.carouselView.state.value.cases) "Always on in ${f.carouselView.state.value.label}: each game a real case, cover on the front, its spine on the side."
        // (Update 162: the case looks only — cartridges, cards and discs show as themselves.)
        else "Each game a real case: cover on the front, its spine on the side, turned in true 3D. Cartridges, cards and discs show as themselves.",
        f.carousel3d.state.value || f.carouselView.state.value.cases, { f.carousel3d.value = it }
    )
    // Update 158: the 3D case you're on faces you (default) or stands turned like the others.
    if (f.carousel3d.state.value || f.carouselView.state.value.cases) {
        Spacer(Modifier.height(6.dp))
        com.shelf.launcher.ui.PickedFacingChoice(note = false)
    }
    if (!f.tvCarouselTilt.state.value) return
    RowChoice("Tilt direction", com.shelf.launcher.ui.TiltDir.values(), f.tvCarouselTiltDir.state.value, { it.label }) { f.tvCarouselTiltDir.value = it }
    RowChoice("Tilt which games", com.shelf.launcher.ui.TiltSides.values(), f.tvCarouselTiltSides.state.value, { it.label }) { f.tvCarouselTiltSides.value = it }
}


/**
 * Settings › Categories: everything about categories in one place (it used to be spread over Library, Appearance ›
 * Name & category, Appearance › Category screen › Platform browser and Startup categories).
 */
@Composable
private fun CategoriesContent(
    appearance: AppearanceSettings,
    onChange: (AppearanceSettings) -> Unit,
    categories: CategorySettings,
    onMoveCategory: (String, Int) -> Unit,
    onToggleCategoryHidden: (String) -> Unit,
    onResetCategories: () -> Unit,
    userCollections: Map<String, Set<String>>,
    onRenameCollection: (String, String) -> Unit,
    onDeleteCollection: (String) -> Unit
) {
    val F = com.shelf.launcher.data.Features
    Column {
        MutedNote("A category is a console, a collection or a smart list (Favorites, Continue playing…). L2 / R2 step through them on the home screen; the category screen shows them all at once.")
        Spacer(Modifier.height(10.dp))
        FoldGroup("Which categories", summary = "Order, hidden ones, collections, where Voltcap starts", key = "cat_which", startOpen = true) {
            CategoryOrderCard(categories, onMoveCategory, onToggleCategoryHidden, onResetCategories)
            Spacer(Modifier.height(12.dp))
            StartupCategoriesCard(appearance, onChange)
            Spacer(Modifier.height(12.dp))
            CollectionsSettings(appearance, onChange, userCollections, onRenameCollection, onDeleteCollection)
        }
        // Pass 4: each category its own home layout (data/CategoryLayouts.kt).
        FoldGroup("Home layout per category", summary = "A console, collection or list can keep its own home layout", key = "cat_layouts") {
            CategoryLayoutsCard(appearance)
        }
        // Pass 5: each category its own game look (data/CategoryGameLooks.kt).
        FoldGroup("Game look per category", summary = "A console, collection or list can show its games its own way", key = "cat_game_looks") {
            CategoryGameLooksCard(appearance)
        }
        FoldGroup("On the home screen", summary = "The category's name above the games, logos, L2 / R2", key = "cat_home") {
            ShelfCard {
                // Update 315: each layout keeps its own (the R1 Categories tile sets the same), shown as that layout shows it.
                val catLayout = appearance.homeLayout
                RowChoice(
                    "Category name · " + catLayout.label, com.shelf.launcher.data.CategoryBars.choices(catLayout).toTypedArray(),
                    appearance.categoryBarHere, { com.shelf.launcher.data.CategoryBars.short(catLayout, it) }
                ) {
                    onChange(appearance.withCategoryBar(catLayout, it))
                }
                MutedNote(
                    when (catLayout) {
                        in com.shelf.launcher.data.CategoryBars.MENU -> "On this layout the categories are its own menu, so they always show."
                        in com.shelf.launcher.data.CategoryBars.OWN -> "This layout shows the category in its own design. Each layout keeps its own choice."
                        in com.shelf.launcher.data.CategoryBars.BAR -> "Every category as a bar, just the one you're in, or none. Each layout keeps its own choice."
                        else -> "Just the category you're in at a free spot of this layout, every category as a bar, or none. Each layout keeps its own choice."
                    }
                )
                FormGap(12f)
                RowChoice("It sits", com.shelf.launcher.data.RowSide.values(), appearance.categorySide, { it.label }) {
                    onChange(appearance.copy(categorySide = it))
                }
                // Update 212: the title on the layouts that show no category of their own (CategoryTitle.kt).
                RowChoice("Category title", com.shelf.launcher.data.Features.CategoryTitleMode.values(), F.categoryTitle.state.value, { it.label }) {
                    F.categoryTitle.value = it
                }
                MutedNote("On a layout that doesn't show the category itself (or with its category tabs hidden), its title: clear when you switch, then dimmed but readable; or always clear; or off. Move, size or hide it in Edit Home.")
                // Console / platform categories only: keep the name in one fixed place (or hide it).
                FormGap(6f)
                ChoiceLabel("Console categories", bottom = 6.dp)
                ChipFlow {
                    com.shelf.launcher.data.Features.ConsoleNamePin.values().forEach { p ->
                        Chip(p.label, accent = F.consoleNamePin.state.value == p) {
                            F.consoleNamePin.value = p
                            // Pinned / hidden works on the single category name.
                            if (p != com.shelf.launcher.data.Features.ConsoleNamePin.FLOW && appearance.categoryBarHere == com.shelf.launcher.data.CategoryBar.FULL) {
                                onChange(appearance.withCategoryBar(appearance.homeLayout, com.shelf.launcher.data.CategoryBar.CURRENT))
                            }
                        }
                    }
                }
                FormGap(4f)
                MutedNote("Pinned, a console's name stays put above the games (centred or at the left) while its look still changes with each category.")
                Spacer(Modifier.height(14.dp))
                RowChoice("When the category changes", com.shelf.launcher.data.CategoryAnim.values(), appearance.categoryAnim, { it.label }) {
                    onChange(appearance.copy(categoryAnim = it))
                }
                SwitchRow(
                    Icons.Filled.SwapHoriz, "Games slide in", "With L2 / R2 the games slide in from that side.",
                    F.categorySlide.state.value, { F.categorySlide.value = it }
                )
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    icon = Icons.Filled.VideogameAsset,
                    title = "Console logos next to the name",
                    subtitle = "RetroAchievements' little system icon beside a console's name on the home screen (needs a RetroAchievements account). Never on the category screen.",
                    checked = appearance.categoryLogos,
                    onChange = { onChange(appearance.copy(categoryLogos = it)) }
                )
                Spacer(Modifier.height(6.dp))
                MutedNote("The name's style (backdrop, glow…) is shared with the game's name: Home › Name & logo. A scene of its own per category: Theme › Background › Animated scene.")
            }
        }
        FoldGroup("Category screen", summary = F.platformView.state.value.label, key = "cat_screen", startOpen = true) {
            ShelfCard {
                RowChoice("When it opens", com.shelf.launcher.data.CategoryScreenMode.values(), appearance.categoryScreen, { it.label }) {
                    onChange(appearance.copy(categoryScreen = it))
                }
                ChoiceLabel("Look", bottom = 6.dp)
                ChipFlow {
                    com.shelf.launcher.data.Features.PlatformView.values().forEach { v -> Chip(v.label, accent = F.platformView.state.value == v) { F.platformView.value = v } }
                }
                Spacer(Modifier.height(6.dp))
                MutedNote(categoryLookNote(F.platformView.state.value))
                Spacer(Modifier.height(8.dp))
                // Pass 4: Follow home layout (Features.followLookFor).
                SwitchRow(
                    Icons.Filled.SwapHoriz, "Follow home layout",
                    "The look goes with the home layout of the category you open it from (Case stacks → System Stage, TV room → Channel Surf…). Now: " +
                        F.followLookFor(appearance.homeLayout).label + ". Off: the look picked above.",
                    F.pbFollowHome.state.value, { F.pbFollowHome.value = it }
                )
                FormGap(8f)
                // Update 462: the themed pickers (ThemedPicker / themedLookFor).
                SwitchRow(
                    Icons.Filled.SwapHoriz, "Themed pickers",
                    "Pocket Quest, Green Core and Pocket classic open their own systems page; Channel grid, Cinema and Arctic hub a picker in their style. Same categories, order and controls. Off: the look above.",
                    F.pbThemed.state.value, { F.pbThemed.value = it }
                )
                Spacer(Modifier.height(14.dp))
                ChoiceLabel("Cards show", bottom = 6.dp)
                ChipFlow {
                    com.shelf.launcher.data.CategoryTileArt.values().forEach { a -> Chip(a.label, accent = F.categoryArt.state.value == a) { F.categoryArt.value = a } }
                }
                Spacer(Modifier.height(6.dp))
                MutedNote(
                    when (F.categoryArt.state.value) {
                        com.shelf.launcher.data.CategoryTileArt.SLIDESHOW -> "Each card slowly fades through the art of the games in it (only the cards on screen move; still with Lite effects)."
                        com.shelf.launcher.data.CategoryTileArt.LAST_PLAYED -> "Each card shows the game you played last in it — its first game when you haven't played any yet."
                        com.shelf.launcher.data.CategoryTileArt.COVERS -> "A few of its covers, fanned out."
                        com.shelf.launcher.data.CategoryTileArt.CONSOLE -> "A photo of the console (consoles; the others fade through their games)."
                        com.shelf.launcher.data.CategoryTileArt.PLAIN -> "Just its colour and its name."
                    } + " The same in all four looks. Your own picture for a card (Y on it) always wins; X removes it."
                )
                // (Update 330: which model of a console its own picture shows — cards, Console stack, Save Vault.)
                Spacer(Modifier.height(10.dp))
                ConsolePicturesPicker()
                Spacer(Modifier.height(14.dp))
                if (F.platformView.state.value == com.shelf.launcher.data.Features.PlatformView.TILES) {
                    RowChoice("Cards", com.shelf.launcher.data.CategoryTileStyle.values(), appearance.categoryTileStyle, { it.label }) {
                        onChange(appearance.copy(categoryTileStyle = it))
                    }
                }
                CategoryLookOptions(F.platformView.state.value)
            }
        }
        FoldGroup("Per platform", summary = "Intro videos, music, scraped logo / photo / fan art", key = "cat_platform") {
            ShelfCard { PerPlatformSettings() }
        }
    }
}


/**
 * Settings › Theme › Themes: right where you pick a theme, what its colours follow — its own colours, the game you're
 * on, or the music playing (the album cover). Sets this theme's colour source (Colours & look › Colours) and where
 * artwork colours come from; "Every theme" sets it for all themes that can be recoloured.
 */
@Composable
private fun ColorsFollowRow(theme: AppTheme) {
    val f = com.shelf.launcher.data.Features
    val look = f.lookFor(theme.name)
    val now = when {
        !theme.recolorable -> null
        // (Update 240, #23: your own Custom colours show as their own choice — they read as "Its own colours" before.)
        look.colorSource == com.shelf.launcher.data.Features.ColorSource.CUSTOM -> "custom"
        look.colorSource != com.shelf.launcher.data.Features.ColorSource.GAME -> "theme"
        f.artColorSource.state.value == com.shelf.launcher.data.Features.ArtColorSource.ALBUM -> "music"
        else -> "game"
    }
    SectionLabel("Colours follow")
    if (!theme.recolorable) {
        MutedNote("${theme.label} keeps its own colours (it takes them from its own art or the album cover).")
        return
    }
    Spacer(Modifier.height(6.dp))
    var allThemes by remember { mutableStateOf(false) }
    fun apply(choice: String) {
        val targets = if (allThemes) AppTheme.values().filter { it.recolorable } else listOf(theme)
        targets.forEach { t ->
            val l = f.lookFor(t.name)
            // (Update 240, #23: "Your colours" puts back the accent / background you picked (Colours & look › Custom) —
            // following the game or the music never erases them, they're kept in the theme's look and come back here.)
            val src = when (choice) {
                "theme" -> com.shelf.launcher.data.Features.ColorSource.THEME
                "custom" -> if (l.accent != null || l.background != null) com.shelf.launcher.data.Features.ColorSource.CUSTOM else return@forEach
                else -> com.shelf.launcher.data.Features.ColorSource.GAME
            }
            // (Another theme's Custom colours stay as they are with "Every theme"; this theme can go back to its own.)
            if (t == theme || l.colorSource != com.shelf.launcher.data.Features.ColorSource.CUSTOM || choice != "theme") f.setLook(t.name, l.copy(colorSource = src))
        }
        when (choice) {
            "game" -> f.artColorSource.value = com.shelf.launcher.data.Features.ArtColorSource.GAME
            "music" -> f.artColorSource.value = com.shelf.launcher.data.Features.ArtColorSource.ALBUM
        }
    }
    ChipFlow {
        Chip("Its own colours", accent = now == "theme") { apply("theme") }
        // (Update 240, #23) Only when you've picked colours of your own for this theme.
        if (look.accent != null || look.background != null) {
            Chip("Your colours", accent = now == "custom") { apply("custom") }
        }
        Chip("The game you're on", accent = now == "game") { apply("game") }
        Chip("The music playing", accent = now == "music") { apply("music") }
        Chip(if (allThemes) "✓ Every theme" else "Only this theme", accent = false) { allThemes = !allThemes }
    }
    Spacer(Modifier.height(4.dp))
    // (Update 240, #23: following the art, the accent can stay yours — Features.artKeepAccent.)
    if (now == "game" || now == "music") {
        Spacer(Modifier.height(4.dp))
        val keep = f.artKeepAccent.state.value
        ChipFlow {
            Chip((if (keep) "✓ " else "") + "Keep my accent", accent = keep) { f.artKeepAccent.toggle() }
        }
    }
    Spacer(Modifier.height(4.dp))
    MutedNote(
        when (now) {
            "game" -> (if (f.artKeepAccent.state.value) "Background and panels" else "Background, panels and accent") +
                " take the colours of the game you're on, once you stop on it, gliding over. Colours are kept readable."
            "music" -> "The colours of the album cover while music plays; the game's when nothing plays." +
                (if (f.artKeepAccent.state.value) " The accent stays yours (the theme's, if you never picked one)." else "")
            "custom" -> "The accent and background you picked (Colours & look › Colours)."
            else -> "The theme as it was made."
        }
    )
}


/** Settings › Game look › Covers, cases & discs: how discs, cartridges and cases move — spin, bounce, both, or still. */
@Composable
private fun MediaMotionChoice() {
    val f = com.shelf.launcher.data.Features
    SectionLabel("Moving discs, cartridges & cases")
    Spacer(Modifier.height(6.dp))
    RowChoice("Discs", com.shelf.launcher.data.Features.MediaMotion.values(), f.discMotion.state.value, { it.label }) { f.discMotion.value = it }
    Spacer(Modifier.height(6.dp))
    RowChoice("Cartridges", com.shelf.launcher.data.Features.MediaMotion.values(), f.cartMotion.state.value, { it.label }) { f.cartMotion.value = it }
    Spacer(Modifier.height(6.dp))
    RowChoice("Cases", com.shelf.launcher.data.Features.MediaMotion.values(), f.caseMotion.state.value, { it.label }) { f.caseMotion.value = it }
    Spacer(Modifier.height(4.dp))
    MutedNote(
        "Discs: spin = turning like it's playing, bounce = a slow soft bob. Cartridges: spin = turning slowly left and right, " +
            "bounce = a little hop. Cases (box art) move like cartridges. Both moves together, or still. Off with Lite effects or animations off."
    )
    Spacer(Modifier.height(6.dp))
    MediaMotionPreview(f.discMotion.state.value, f.cartMotion.state.value, f.caseMotion.state.value)
}


/** 776 (owner, Smart Artwork Fallback): Missing artwork - how a wide card shows a game / app with no landscape picture. */
@Composable
internal fun MissingArtChoice() {
    val f = com.shelf.launcher.data.Features
    FormGap(6f)
    RowChoice("Missing wide artwork", com.shelf.launcher.data.Features.MissingArt.values(), f.missingArt.state.value, { it.label }) { f.missingArt.value = it }
    MutedNote(
        when (f.missingArt.state.value) {
            com.shelf.launcher.data.Features.MissingArt.AS_DESIGNED -> "Each layout shows games and apps without wide art the way it always has."
            com.shelf.launcher.data.Features.MissingArt.AUTOMATIC -> "Wide cards on every layout: a game with only a cover shows the whole cover over a soft copy of itself " +
                "(never stretched, nothing cut off); an app without art gets a card made from its own icon and colours; a game with no " +
                "picture at all, its console's picture or logo on the console's colour - in lists, small pictures and the background too. Pick a wide picture for one game in its Artwork & details."
            com.shelf.launcher.data.Features.MissingArt.CROP -> "The cover fills a wide card, cropped to it (its top and bottom are cut off)."
        }
    )
    FormGap(6f)
    SwitchRow(Icons.Filled.Image, "Whole covers", "Every cover is shown whole and its tile takes its shape, so the games in a row differ in size. Off: all the same size, the cover fills its tile.", f.wholeCovers.state.value, { f.wholeCovers.value = it })
}

/** Cover → wide capsule (Home › Animations, Home › Layout options, Game look › Cards): how the game you're on opens wide. */
@Composable
private fun CapsuleRevealChoice(firstOnly: Boolean = false) {
    val f = com.shelf.launcher.data.Features
    // Update 129: "Wide for the first game only" keeps its own (off by default).
    val pref = if (firstOnly) f.capsuleRevealFirst else f.capsuleReveal
    RowChoice(if (firstOnly) "First game's wide capsule" else "Cover → wide capsule", com.shelf.launcher.data.Features.CapsuleReveal.values(), pref.state.value, { it.label }) {
        pref.value = it
    }
    MutedNote(
        when (pref.state.value) {
            com.shelf.launcher.data.Features.CapsuleReveal.ROLL -> "Quick and smooth: the wide art rolls out from the left over the cover, with a soft edge."
            com.shelf.launcher.data.Features.CapsuleReveal.SLIDE -> "The cover slides out to the left while the wide art slides in from the right."
            com.shelf.launcher.data.Features.CapsuleReveal.FLIP -> "The card turns over like a playing card: the cover on the front, the wide art on the back."
            com.shelf.launcher.data.Features.CapsuleReveal.SWEEP -> "A band of light runs across while the wide art fades in."
            com.shelf.launcher.data.Features.CapsuleReveal.WIPE -> "The older hard-edged wipe from the left."
            com.shelf.launcher.data.Features.CapsuleReveal.NONE -> "No animation: the wide art is simply there."
        }
    )
    Spacer(Modifier.height(6.dp))
    CapsuleRevealPreview(pref.state.value)
}


/**
 * The game size of [a]'s layout in % (update 105): its own size where it has one (Tile home, Cross menu, Icon bar),
 * else a per-layout size, on top of Small / Medium / Large on the Voltcap row, the Grid and the paged layouts.
 * Also on the R1 Size tile (hold).
 */
@Composable
internal fun GameSizeSlider(a: AppearanceSettings, onChange: (AppearanceSettings) -> Unit) {
    val range = GameSize.sliderRange(a.homeLayout)
    PercentSlider(
        if (GameSize.stepsOnly(a.homeLayout)) "Game size (fine)" else "Game size",
        GameSize.sliderPct(a).coerceIn(range),
        { GameSize.setSlider(a, (it / 5) * 5, onChange) },
        min = range.first, max = range.last, valueText = { "$it %" }
    )
}

/** Layout options › Game info on screen (update 93): which of the Voltcap row's info parts this layout shows too. */
@Composable
internal fun OverlayPartsChoice(layout: com.shelf.launcher.data.HomeLayout) {
    val f = com.shelf.launcher.data.Features
    val on = f.overlayPartsFor(layout)
    val screen = screenSizeDp(); val font = androidx.compose.ui.platform.LocalDensity.current.fontScale
    SectionLabel("Game info on screen")
    Spacer(Modifier.height(6.dp))
    ChipFlow {
        // Update 104: the game's logo and description too, on every layout.
        overlayChoices(layout).forEach { (id, label) ->
            val sel = id in on
            Chip((if (sel) "✓ " else "") + label, accent = sel) { HomePartsQuick.add(layout, id, screen.width.value, screen.height.value, font) }
        }
    }
    Spacer(Modifier.height(6.dp))
    FormGap(6f)
    RowChoice("Behind them", com.shelf.launcher.data.Features.PartBacking.values(), f.partBacking.state.value, { it.label }) { f.partBacking.value = it }
    // Update 133: how solid that backing is (the parts had become too see-through).
    if (f.partBacking.state.value != com.shelf.launcher.data.Features.PartBacking.NONE) {
        Spacer(Modifier.height(4.dp))
        PercentSlider("Backing", f.partBackingSolid.state.value, { f.partBackingSolid.value = ((it / 5) * 5).coerceIn(0, 100) }, min = 0, max = 100, valueText = { if (it == 0) "Light" else "$it %" })
    }
    Spacer(Modifier.height(4.dp))
    LongNote(
        "One press puts a part on this layout, in a free place where there is one; drag it anywhere in Edit Home. They are " +
            "the same parts as the Voltcap row's game header, info and news. Which stat boxes and buttons show: Settings › Home › Next to the row › Game header."
    )
    if (on.isNotEmpty()) {
        Spacer(Modifier.height(6.dp))
        Chip("Edit Home…") { HomeEditState.open() }
    }
    // QA: (C15) the real Edit Home keys (HomeEdit.onKey): Start saves, Select hides / shows the part, L3 opens the parts list.
    MutedNote("In Edit Home: L3 (☰ Elements) lists the parts, Select hides or shows the one you're on, Start saves.")
}


/**
 * 0.6.18: the handheld's own Controller style (AYN / Retroid: Xbox or Retro) — the same setting as Android's Handheld
 * Settings › Input › Controller style and its Quick Settings tile, and the R1 Controller tile. Only on handhelds that have it.
 */
@Composable
private fun HandheldControllerStyle() {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var tick by remember { mutableStateOf(0) }
    val state by androidx.compose.runtime.produceState<com.shelf.launcher.device.ControlState?>(null, tick) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                com.shelf.launcher.device.DeviceControls.handheldSettingsIntent(context) // (looked up here, off the main thread)
                if (com.shelf.launcher.device.DeviceControl.CONTROLLER_STYLE in com.shelf.launcher.device.DeviceControls.available(context))
                    com.shelf.launcher.device.DeviceControls.read(context, com.shelf.launcher.device.DeviceControl.CONTROLLER_STYLE)
                else null
            }.getOrNull()
        }
    }
    val st = state ?: return
    SectionLabel("Handheld's controller style")
    MutedNote("The handheld's own switch (Android's Handheld Settings › Input › Controller style, also the R1 Controller tile): which way its built-in buttons reach games and apps. Now: ${st.value}.")
    Spacer(Modifier.height(6.dp))
    ChipFlow {
        listOf(true to "Xbox", false to "Retro").forEach { (xbox, label) ->
            Chip(label, accent = st.value == label) {
                scope.launch {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { com.shelf.launcher.device.DeviceControls.setControllerStyle(xbox) }
                    tick++
                }
            }
        }
        val hs = remember { com.shelf.launcher.device.DeviceControls.handheldSettingsIntent(context) }
        if (hs != null) Chip("Handheld Settings", accent = false) { runCatching { context.startActivity(hs) } }
    }
    Spacer(Modifier.height(12.dp))
}


/**
 * Update 457 (D172, RP Classic perfetto trace: every Settings frame drew a 1368 x 1160 buffer on a 1240 x 1080 screen): the
 * dialog window kept the dialog theme's elevation, so Android gave it surface insets for a drop shadow and rendered that
 * shadow round the window — which covers the whole screen, so the shadow was never seen, yet it was redrawn with every
 * scroll frame. The Settings window is flat now (elevation 0, no insets): same picture, fewer pixels and no shadow pass.
 * QA A/B: `--ez voltcap_test_settingsflat false` (session).
 */
@Composable
private fun SettingsWindowFlat() {
    val view = androidx.compose.ui.platform.LocalView.current
    val flat = TestHooks.settingsFlat.value
    androidx.compose.runtime.DisposableEffect(view, flat) {
        val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
        if (window != null && flat) runCatching { window.setElevation(0f); window.decorView.elevation = 0f }
        onDispose { }
    }
}

/**
 * Update 457 (D172, owner: "the new settings just spawn in"): ▼ moved focus and the pane scrolled only until the focused row
 * touched the bottom edge, so the row after it was never in view — every new setting popped in from under the edge. Focus
 * scrolling now keeps a look-ahead margin (56 dp, at most a quarter of the pane) above and below
 * the focused row, so the next setting is already sliding in before you reach it. Touch / fling scrolling is not affected;
 * a row taller than the pane still aligns as before. QA A/B: `--ez voltcap_test_lookahead false` (session).
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun SettingsLookAhead(margin: Boolean = true, content: @Composable () -> Unit) {
    val on = margin && TestHooks.settingsLookAhead.value
    val wanted = with(androidx.compose.ui.platform.LocalDensity.current) { 56.dp.toPx() }
    val default = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
    val spec = androidx.compose.runtime.remember(on, wanted, default) {
        object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                if (settingsStill()) 0f else if (!on) default.calculateScrollDistance(offset, size, containerSize)
                else lookAheadDistance(offset, size, containerSize, wanted)
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides spec, content = content
    )
}

/** 839: Settings was last used with a finger, not with a controller (read when the focus moves the list). */
private var settingsFinger = false
/** 839: when a sub-page or a section was last opened or left. */
private var settingsMovedAt = 0L

/**
 * 839: with a finger, no list slides along while a page opens or closes. The focus goes from place to place then (the row that had it is
 * gone, the one you came from gets it back) and each stop slid the list - and Android takes a tap on a sliding list as "stop", so a tap
 * right after Back opened nothing. A controller and a jump from the search scroll as before.
 */
private fun settingsStill(): Boolean =
    settingsFinger && SettingsJump.pending == null && android.os.SystemClock.uptimeMillis() - settingsMovedAt < 600L

/** Scroll distance that shows the item at [offset] / [size] with up to [wanted] px of its neighbours (pure, unit-tested). */
internal fun lookAheadDistance(offset: Float, size: Float, containerSize: Float, wanted: Float): Float {
    val margin = minOf(wanted, containerSize / 4f, ((containerSize - size) / 2f).coerceAtLeast(0f))
    val lead = offset - margin
    val trail = offset + size + margin
    return when {
        lead >= 0f && trail <= containerSize -> 0f
        lead < 0f && trail > containerSize -> 0f
        kotlin.math.abs(lead) < kotlin.math.abs(trail - containerSize) -> lead
        else -> trail - containerSize
    }
}

/** Update 459: the Settings section a page belongs to (SettingsPageSlide shows two while one slides out). */
private val LocalSettingsSection = androidx.compose.runtime.staticCompositionLocalOf<String?> { null }

@Composable
private fun CompositionLocalProviderSection(section: String, content: @Composable () -> Unit) =
    androidx.compose.runtime.CompositionLocalProvider(LocalSettingsSection provides section, content = content)

/** Update 459: how long a Settings page takes to slide in (ms) — short and eased, so it reads as one move. */
internal const val SETTINGS_SLIDE_MS = 260

/** Update 459: the hold before the slide starts (ms) — see SettingsPageSlide. */
internal const val SETTINGS_SLIDE_HOLD_MS = 80

/** Update 459: +1 when [to] comes after [from] in [order] (slides in from the right), −1 before, 0 the same (pure). */
internal fun <T> slideDirection(order: List<T>, from: T, to: T): Int {
    val a = order.indexOf(from); val b = order.indexOf(to)
    return if (a < 0 || b < 0 || a == b) 0 else if (b > a) 1 else -1
}

/**
 * Update 459 (owner, RP Classic): changing the Settings category replaced the page in one frame. Now the pages slide as
 * a carousel — the next category in from the right while the one you leave goes left, back the other way — over
 * [SETTINGS_SLIDE_MS] with an easing that settles without a snap. Only placement moves (no re-measure per frame); the
 * page sliding out is cut off from input (no focus can enter it, touches on it are swallowed) and keeps its own scroll
 * and sub-page; a new press mid-slide simply retargets it. [content] gets the page's category and whether it's the one
 * sliding in (or shown).
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun <T : Any> SettingsPageSlide(current: T, order: List<T>, modifier: Modifier, content: @Composable (T, Boolean) -> Unit) {
    androidx.compose.animation.AnimatedContent(
        targetState = current,
        modifier = modifier.clipToBounds(),
        transitionSpec = {
            val dir = slideDirection(order, initialState, targetState).let { if (it == 0) 1 else it }
            // (A short hold first: the new page's first frame — composed and drawn for the first time — is the slow one
            // (~100 ms on the RP Classic); the slide starts after it, so it doesn't jump half-way in on its first step.)
            val spec = androidx.compose.animation.core.tween<androidx.compose.ui.unit.IntOffset>(SETTINGS_SLIDE_MS, delayMillis = SETTINGS_SLIDE_HOLD_MS, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            (androidx.compose.animation.slideInHorizontally(spec) { w -> dir * w } togetherWith
                androidx.compose.animation.slideOutHorizontally(spec) { w -> -dir * w })
                .using(androidx.compose.animation.SizeTransform(clip = true) { _, _ -> androidx.compose.animation.core.snap() })
        },
        label = "settingsPage"
    ) { page ->
        val isTarget = transition.targetState == androidx.compose.animation.EnterExitState.Visible
        Box(
            Modifier.fillMaxSize()
                .focusProperties { if (!isTarget) enter = { androidx.compose.ui.focus.FocusRequester.Cancel } }
                .focusGroup()
        ) {
            content(page, isTarget)
            if (!isTarget) Box(Modifier.matchParentSize().pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.forEach { it.consume() } }
            })
        }
    }
}

/**
 * 774a (owner 29 Nov): Settings › Home › Name & logo › Alignment - how the game's / app's name and the category row line up in
 * their own area, with a live preview of the layout on screen. Both "As designed" by default. "Save changes for: Only this
 * layout" at the top of Settings › Home keeps a choice for one layout (LayoutOnly), like every Home setting. Text alignment only:
 * the R1 Focus position (where the game you're on stands) and the artwork are not touched.
 */
@Composable
internal fun NameCategoryAlignment(appearance: AppearanceSettings) {
    val F = com.shelf.launcher.data.Features
    val layout = appearance.homeLayout
    SectionLabel("Alignment")
    RowChoice("Game & app names", com.shelf.launcher.data.Features.NameAlign.values(), F.nameAlign.state.value, { it.label }) { F.nameAlign.value = it }
    RowChoice("Category row", com.shelf.launcher.data.Features.CategoryAlign.values(), F.categoryAlign.state.value, { it.label }) { F.categoryAlign.value = it }
    // The preview: this layout's design values resolved the way the home resolves them (TextAlignPrefs).
    val carousel = com.shelf.launcher.data.HomeLayout.CLASSIC.name in F.carouselLayouts.state.value
    val focusCenter = appearance.focusPosition == com.shelf.launcher.data.FocusPosition.CENTER
    // (810, D452 - KONKR on 806: the preview said 'Right' while Classic showed the name only in its banner, at the left - with names
    // inside a wide focused card there is no name line under the row for the choice to move. The preview shows what the home draws.)
    val classicLine = layout != com.shelf.launcher.data.HomeLayout.CLASSIC || TextAlignPrefs.classicLineShown(appearance.titlePlacement,
        (appearance.focusedCardStyle == com.shelf.launcher.data.FocusedCardStyle.WIDE ||
            (appearance.focusedCardStyle == com.shelf.launcher.data.FocusedCardStyle.FIRST_ONLY && pinnedFirstOn(appearance))) && !tileLookOn(appearance),
        pinnedFirstOn(appearance))
    // (812, D452: on Classic the preview shows what the row really drew (TextAlignPrefs.classicDrawn) - the rule worked out here only
    // until the row has been drawn)
    val classicShown = if (layout == com.shelf.launcher.data.HomeLayout.CLASSIC) TextAlignPrefs.classicPreview(TextAlignPrefs.classicDrawn, classicLine,
        TextAlignPrefs.classicNameNow(carousel, pinnedFirstOn(appearance), focusCenter)) else null
    val classicLineNow = classicShown?.first ?: classicLine
    val nameAlign = classicShown?.second ?: TextAlignPrefs.nameNow(layout, HAlign.START)
    val catDesign = if (layout == com.shelf.launcher.data.HomeLayout.TILES) when (appearance.tileFocus) {
        com.shelf.launcher.data.TileFocus.CENTER -> HAlign.CENTER
        com.shelf.launcher.data.TileFocus.RIGHT -> HAlign.END
        else -> HAlign.START
    } else if (focusCenter && !pinnedFirstOn(appearance)) HAlign.CENTER else HAlign.START
    // (the category row's "Like the names" follows the name line's rule as the home does - LauncherScreen categoryAlign)
    val catAlign = TextAlignPrefs.categoryNow(layout, catDesign, if (layout == com.shelf.launcher.data.HomeLayout.CLASSIC)
        TextAlignPrefs.classicNameNow(carousel, pinnedFirstOn(appearance), focusCenter) else null)
    Spacer(Modifier.height(8.dp))
    Column(
        Modifier.fillMaxWidth().clip(uiRounded(12.dp)).background(Color.Black.copy(alpha = 0.35f)).padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics(mergeDescendants = true) { contentDescription = "Preview: category row ${catAlign.name.lowercase()}, names ${nameAlign.name.lowercase()}" }
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp, catAlign.horizontal())) {
            listOf("All", "PlayStation 2", "SNES").forEachIndexed { i, c ->
                Text(c, color = if (i == 1) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(uiRounded(10.dp)).background(if (i == 1) ShelfTheme.accent else Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 3.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Shadow of the Colossus", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            textAlign = nameAlign.text(), modifier = Modifier.fillMaxWidth())
    }
    Spacer(Modifier.height(6.dp))
    MutedNote(
        (if (TextAlignPrefs.namesHonoured(layout)) "On ${layout.label} the game's name on its own line follows it (a name on the art keeps the card's design)" +
            (if (layout == com.shelf.launcher.data.HomeLayout.CLASSIC && !classicLineNow) " - with names inside the card there is no such line: the name stands in the banner, at the left (Game names › Above / Below the row gives it its line)"
            else if (layout == com.shelf.launcher.data.HomeLayout.CLASSIC && (carousel || pinnedFirstOn(appearance))) " (not with the carousel or \"first game wide\" - the name keeps the left there, clear of the big logo)" else "")
        else "${layout.label} keeps its own design for the game's name") + "; " +
            (if (TextAlignPrefs.categoryHonoured(layout)) "the category row follows it." else "its categories keep their own design.") +
            " As designed = the layout's own (nothing changes). Only text alignment - not where the game you're on stands (R1 Focus position)."
    )
    Spacer(Modifier.height(10.dp))
}
