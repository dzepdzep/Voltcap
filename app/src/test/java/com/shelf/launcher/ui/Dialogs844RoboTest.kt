package com.shelf.launcher.ui

import androidx.compose.ui.semantics.getOrNull
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.test.core.app.ApplicationProvider
import com.shelf.launcher.ArtConnectionState
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.RaConnectionState
import com.shelf.launcher.data.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 837 (owner: "check out the whole app, every single feature"): the app's dialogs, panels and full screens, one picture each, to look at.
 * 844: the same pictures on the dual-screen branch, in the look of a home layout (VOLTCAP_DIALOGS_LAYOUT="BUBBLES TERMINAL").
 * Every one is also drawn (without a picture) in a normal run at one size: it must open and close without an error, and its writing must read.
 *   VOLTCAP_DIALOGS=ALL (or "SortDialog TipsDialog"), VOLTCAP_DIALOGS_SIZE=853x480 (dp), VOLTCAP_DIALOGS_FONT=1.3 -> app/build/dialogs844
 * CLOUD RENDER - never hardware evidence.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w853dp-h480dp-land-hdpi")
internal class Dialogs844RoboTest(private val name: String, private val layoutName: String) {
    companion object {
        /** The home layouts whose look the popups take: a pale one in a normal run (white writing would vanish there). */
        private val layouts get() = System.getenv("VOLTCAP_DIALOGS_LAYOUT").orEmpty().split(Regex("[ ,]+")).filter { it.isNotBlank() }.ifEmpty { listOf("BUBBLES") }
        @JvmStatic @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun names(): List<Array<Any>> {
            val want = System.getenv("VOLTCAP_DIALOGS").orEmpty().split(Regex("[ ,]+")).filter { it.isNotBlank() }
            return all.keys.filter { want.isEmpty() || want == listOf("ALL") || it in want }.flatMap { n -> layouts.map { arrayOf<Any>(n, it) } }
        }

        private val OWN_SCENE = listOf("Browser", "NewArrival", "Recap_", "YearRecap", "UpdatePrompt")
        private val long = "The Legend of the Very Long Name: Chronicles of the Forgotten Kingdom - Game of the Year Edition"
        private val g = Game("Shadow of the Colossus", "PS2", 1, SourceType.ROM, romPath = "/r/sotc.iso")
        private val g2 = Game(long, "GBA", 2, SourceType.ROM, romPath = "/r/long.gba")
        private val steam = Game("Forts", "Steam", 3, SourceType.ROM, steamAppId = 410900)
        private fun app(i: Int, n: String) = Game(n, "App", i, SourceType.APP, packageName = "com.example.app$i")
        private val apps = listOf("RetroArch", "Dolphin Emulator", "Files", "Settings", "Moonlight Game Streaming", "Browser", "Music", "Calendar", "PPSSPP - PSP emulator", "Camera", "Clock", "Photos").mapIndexed { i, n -> app(i, n) }
        private val games = listOf(g, g2, steam) + (1..(System.getenv("VOLTCAP_DIALOGS_GAMES")?.toInt() ?: 18)).map { i -> Game("Sample Game $i", listOf("PS1", "SNES", "GBA", "PSP", "N64")[i % 5], i, SourceType.ROM, romPath = "/r/$i.bin") }
        private val tiles get() = listOf(CategoryTile("ALL", "All games", "21 games", (1..5).map { "art://c$it" }, 210, count = 21, favorites = 3)) +
            listOf("PS1" to "PlayStation", "SNES" to "Super Nintendo", "GBA" to "Game Boy Advance", "PSP" to "PlayStation Portable", "N64" to "Nintendo 64", "PS2" to "PlayStation 2", "Steam" to "Steam").mapIndexed { i, (k, n) ->
                CategoryTile("p:$k", n, "${i + 1} games", (1..4).map { "art://$k$it" }, i * 45, slides = listOf("art://s$k"), count = i + 1, platform = k, lastPlayedCover = "art://$k", lastPlayedTitle = "Sample Game $i", lastPlayedArt = "art://w$k", coverSlides = (1..6).map { "art://$k$it" }) }
        private fun ach(i: Int) = RaAchievementDetail(i, if (i == 2) "A Very Long Achievement Name That Needs Two Lines" else "Defeat colossus $i", "Defeat the colossus number $i without falling once.", 5 * i, "b$i",
            if (i == 3) "missable" else if (i == 4) "progression" else null, if (i % 3 == 0) null else "2026-11-0${1 + i % 9} 10:00:00", if (i % 2 == 0) "2026-11-0${1 + i % 9} 10:00:00" else null, unlockPercent = 4f + i * 6, displayOrder = i)
        private val achs = (1..12).map(::ach)
        private val recent = (1..8).map { i -> RaRecentAchievement("2026-12-${10 + i} 20:1$i:00", i % 2, i, "Defeat colossus $i", "Defeat the colossus number $i.", "b$i", 5 * i, null, if (i < 5) "Shadow of the Colossus" else long, "/Images/i$i.png", if (i < 5) 1 else 2, "PlayStation 2") }
        private val completion = (1..8).map { i -> RaCompletionEntry(i, if (i == 2) long else "Sample Game $i", "/Images/i$i.png", listOf("PlayStation", "SNES", "GBA")[i % 3], 40, i * 5, i * 3, if (i == 8) "mastered" else if (i > 4) "beaten-hardcore" else null, "2026-12-01T10:00:00", "2026-12-1${i % 10}T10:00:00") }
        private val conflict = SyncConflict("PPSSPP", SyncFolder("PPSSPP", "/storage/emulated/0/PSP/SAVEDATA"), "ULUS10041/DATA.BIN", 1_766_000_000_000L, "id", 1_766_100_000_000L, "Retroid Pocket Flip 2")
        private val now = NowPlaying("A Song With Quite A Long Title (Remastered Deluxe Version)", "The Example Band", "com.example.music", true, "The Album", null, 245_000L, 61_000L, 0L, 1f, true)
        private val notes = (1..6).map { i -> ShelfNotification("k$i", "com.example.n$i", listOf("Messages", "Mail", "Calendar")[i % 3], "Notification title $i", "Some text of the notification that is long enough to need a second line on the panel $i.", 1_766_000_000_000L, i % 2 == 0) }
        private val profiles = listOf(Profiles.Profile(0, "Main player"), Profiles.Profile(1, "Second Player With A Long Name", hue = 20f, pinHash = "x"), Profiles.Profile(2, "Guest", hue = 120f))
        private fun nop() {}
        private val info get() = CompanionInfo(long, "GBA", "art://cover", "art://hero", 12_345_678L, 12, 40, 1_766_000_000_000L, "main screen", g2.stableKey)

        private val spotifyNow = com.shelf.launcher.spotify.SpPlaybackState(com.shelf.launcher.spotify.SpDevice("d", "Retroid Pocket Flip 2", "Smartphone", true, false, 60), "off", true, true, 61_000L,
            com.shelf.launcher.spotify.SpTrack(id = "t", name = "A Song With Quite A Long Title (Remastered Deluxe Version)", uri = "spotify:track:t", duration_ms = 245_000L, is_playable = true, type = "track",
                artists = listOf(com.shelf.launcher.spotify.SpArtistRef("a", "The Example Band")), album = com.shelf.launcher.spotify.SpAlbum(id = "b", name = "The Album", images = listOf(com.shelf.launcher.spotify.SpImage("art://g1", 640, 640)))))
        private fun spotifyControls(c: android.content.Context) = com.shelf.launcher.ui.spotify.SpotifyControls(com.shelf.launcher.spotify.SpotifyRepository(c), kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined)) { _, _ -> }
        @Composable private fun VaultShown() {
            androidx.compose.runtime.DisposableEffect(Unit) { TestHooks.vaultFixture = true; TestHooks.vaultDry = true; onDispose { TestHooks.vaultFixture = false; TestHooks.vaultDry = false; VaultArtIndex.fixture = emptyList() } }
            val ready = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            androidx.compose.runtime.LaunchedEffect(Unit) { ready.value = true }
            if (ready.value) SaveExplorerDialog(games, { g -> if (g.name.length % 2 == 0) "art://${g.stableKey}" else null }, {}, {})
        }
        private val all = LinkedHashMap<String, @Composable () -> Unit>()
        private fun show(name: String, what: @Composable () -> Unit) { all[name] = what }
        init {
            show("SortDialog") { SortDialog("PlayStation 2", null, SortMode.NAME, true, {}, {}, {}, {}) }
            show("CollectionPickerDialog") { CollectionPickerDialog(g2, mapOf("Co-op nights" to setOf(g2.stableKey), "Short games" to emptySet(), "Games I still want to finish before next year" to emptySet()), {}, {}, {}) }
            show("PlayStatusDialog") { PlayStatusDialog(g, PlayStatus.PLAYING, {}, {}) }
            show("GameOptionsDialog") { GameOptionsDialog(g, true, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}) }
            show("GamePlayStatsDialog") { GamePlayStatsDialog(g, 12_345_678L, 1_766_000_000_000L, RaGameProgress(NumPossibleAchievements = 40, NumAchieved = 12), {}) }
            show("AppCategoriesDialog") { AppCategoriesDialog(apps[0], false, AppKind.AUTO, false, setOf("PS1"), listOf("PS1", "SNES", "GBA", "PSP", "N64"), true, 2, {}, {}, { _, _ -> }, {}, {}) }
            show("ArtIdDialog") { ArtIdDialog(g, {}, {}) }
            show("ArtworkPickerDialog") { ArtworkPickerDialog(g, ArtCandidates(grids = (1..12).map { "art://g$it" }, wideGrids = (1..6).map { "art://w$it" }, heroes = (1..6).map { "art://h$it" }, logos = (1..3).map { "art://l$it" }), false, null, onSet = { _, _ -> }, onSearch = {}, onClearAll = {}, onDismiss = {}) }
            show("ArtworkPickerEmpty") { ArtworkPickerDialog(g2, null, false, null, onSet = { _, _ -> }, onSearch = {}, onClearAll = {}, onDismiss = {}) }
            show("ArtworkViewer") { ArtworkViewer((1..5).map { GalleryItem(listOf("Cover", "Wide capsule", "Hero")[it % 3], "art://v$it", ArtSlot.values()[it % 3]) }, 1, null, { _, _ -> }, {}) }
            show("CartShellPicker") { CartShellPicker(Game("Probe", "GBA", 1, SourceType.ROM, romPath = "/r/a.gba"), null, {}) }
            show("DsCasePicker") { DsCasePicker(Game("Probe", "NDS", 1, SourceType.ROM, romPath = "/r/a.nds"), {}) }
            show("RaIdDialog") { RaIdDialog(g, RaMatchEntry(2726, "Shadow of the Colossus", RaMatchSource.HASH, "0123456789abcdef0123456789abcdef", null, raConsole = "PlayStation 2"), null, null, false, {}, {}, {}, {}) }
            show("RaLeaderboardsDialog") { RaLeaderboardsDialog(g, {}) }
            show("TipsDialog") { TipsDialog(g, RaGameTips((1..6).map { RaComment("player$it", "2026-12-0$it 10:00:00", "A comment of player $it that says quite a lot about where to go and what to do in the third area of the game.") }, "https://example.org/guide"), {}) }
            show("AchievementDetailDialog") { AchievementDetailDialog(ach(3), false, {}, (1..3).map { RaComment("player$it", "2026-12-0$it 10:00:00", "Stand on the ledge and wait for it to turn round $it.") }, false, false, false, {}, {}, null, true, {}) }
            show("AchievementListDialog") { AchievementListDialog(game = g, achievements = achs, isLoading = false, onDismiss = {}) }
            show("AchievementListEmpty") { AchievementListDialog(game = g, achievements = emptyList(), isLoading = false, onDismiss = {}) }
            show("SteamAchievementsDialog") { SteamAchievementsDialog(steam, emptyList(), false, "Steam didn't answer.", onDismiss = {}) }
            show("SaveSyncDialog") { SaveSyncDialog(g.stableKey, g2.name, "2 files in PPSSPP", onSyncNow = {}, onResolveConflict = {}, onOpenSettings = {}, onDismiss = {}) }
            show("SyncConflictDialog") { SyncConflictDialog(listOf(conflict, conflict.copy(relativePath = "ULUS10041/ICON0.PNG")), g2.name, {}, {}) }
            show("SyncOfflineDialog") { SyncOfflineDialog(g2.name, "No internet connection.", {}, {}, {}) }
            show("SyncStatusDialog") { SyncStatusDialog(g.stableKey, g.name, {}, {}, {}) }
            show("SaveInspectDialog") { SaveInspectDialog(g, null, SyncState.SYNCED, null, {}) }
            show("SaveLookDialog") { SaveLookDialog(g, null, SyncState.SYNCED, {}) }
            show("SaveExplorerDialog") { SaveExplorerDialog(games, { null }, {}, {}) }
            show("ScreenLayoutPickerDialog") { ScreenLayoutPickerDialog(g, ScreenSetup.DUAL, ResolvedLayout(ScreenLayouts.builtIns.first(), null, null), ScreenLayouts.builtIns, listOf("col:Co-op" to "Co-op"), "com.example.emu", onPlayOnce = {}, onSave = { _, _, _ -> }, onClearGameRule = {}, onDismiss = {}) }
            show("EmulatorPickerDialog") { EmulatorPickerDialog("PS2", apps, null, {}, {}) }
            show("EmulatorSettingsDialog") { EmulatorSettingsDialog(listOf("PS1", "PS2", "SNES", "GBA", "PSP", "N64"), mapOf("PS2" to EmulatorConfig("PS2", packageName = "com.example.app0")), apps, {}, {}) }
            show("LibraryDialog") { LibraryDialog(listOf("/storage/emulated/0/ROMs", "/storage/1234-ABCD/Games/Consoles/ROMs"), true, false, "Found 214 games on 12 consoles.", { true }, apps.take(3), onScan = { _, _ -> }, onUnhideApp = {}, onDismiss = {}) }
            show("LibraryDialogNew") { LibraryDialog(emptyList(), false, false, null, { false }, emptyList(), onScan = { _, _ -> }, onUnhideApp = {}, onDismiss = {}) }
            show("AppsLibraryDialog") { AppsLibraryDialog(apps, LibraryAppsSettings(added = setOf("com.example.app4")), emptySet(), setOf("com.example.app0"), onModeChange = {}, onToggleInLibrary = {}, onToggleEmulator = {}, onDismiss = {}) }
            show("AddSteamGameDialog") { AddSteamGameDialog(listOf(steam), GameNativeConfig(), { _, _ -> }, {}, { 0 }, {}, {}) }
            show("SteamImportDialog") { SteamImportDialog(emptySet(), { 0 }, {}) }
            show("FolderBrowserDialog") { FolderBrowserDialog("/storage/emulated/0", {}, {}) }
            show("FirstRunDialog") { FirstRunDialog(SetupStatus(214, true), {}, {}, {}, {}, {}, {}, {}, {}) }
            show("FirstRunFresh") { FirstRunDialog(SetupStatus(), {}, {}, {}, {}, {}, {}, {}, {}) }
            show("PermissionsPromptDialog") { PermissionsPromptDialog({}) }
            show("SteamGridDbDialog") { SteamGridDbDialog(ArtConnectionState.OFF, null, true, {}, {}, {}) }
            show("SteamGridDbFailed") { SteamGridDbDialog(ArtConnectionState.FAILED, "SteamGridDB didn't accept this key.", true, {}, {}, {}) }
            show("RetroAchievementsDialog") { RetroAchievementsDialog(RaConnectionState.OFF, null, null, true, emptyList(), false, { _, _ -> }, {}, {}, {}) }
            show("RetroAchievementsOn") { RetroAchievementsDialog(RaConnectionState.ON, "ExamplePlayer", null, true, recent, false, { _, _ -> }, {}, {}, {}) }
            show("IgdbDialog") { IgdbDialog(false, "IGDB didn't answer. Try again later.", { _, _ -> }, {}, {}) }
            show("RawgDialog") { RawgDialog(false, null, {}, {}, {}) }
            show("TgdbDialog") { TgdbDialog(false, null, {}, {}, {}) }
            show("ScreenScraperDialog") { ScreenScraperDialog(false, null, null, { _, _, _, _ -> }, {}, {}) }
            show("ScreenScraperOn") { ScreenScraperDialog(true, "exampleuser", null, { _, _, _, _ -> }, {}, {}) }
            show("ConnectedDevicesDialog") { ConnectedDevicesDialog({}) }
            show("BackgroundWorkDialog") { BackgroundWorkDialog(LauncherUiState(), {}, {}, {}, {}, {}) }
            show("BatterySaverIntroDialog") { BatterySaverIntroDialog({}, {}) }
            show("BiosDeleteDialog") { BiosDeleteDialog((1..5).map { BiosFound(BiosSource(java.io.File("/storage/emulated/0/BIOS/scph550$it.bin")), BiosDb.Sum(524288, "0", "0"), BiosGrade.VERIFIED, "scph550$it.bin", listOf("PS1"), "PlayStation BIOS") }, {}, {}) }
            show("InspectChoiceDialog") { InspectChoiceDialog({}) }
            show("LayoutPickerDialog") { LayoutPickerDialog("Home layout", "For every category without its own.", HomeLayout.CLASSIC, {}, {}) }
            show("HomeAddSheet") { HomeAddSheet(HomeLayout.CUSTOM, {}) }
            show("HomeElementsSheet") { HomeElementsSheet({}) }
            show("ManualDownloadDialog") { ManualDownloadDialog() }
            show("ManualMissingDialog") { ManualMissingDialog(g2, false, {}, {}) }
            show("MusicOverrideDialog") { MusicOverrideDialog("p:PS2", "PlayStation 2", {}) }
            show("PlatformOptionsDialog") { PlatformOptionsDialog(tiles[2], {}, {}, {}, {}, {}) }
            show("PackTutorialDialog") { PackTutorialDialog({}) }
            show("WhatsNewDialog") { WhatsNewDialog("0.7.2", "## Highlights\n- **BIOS Manager**: finds, checks and tidies your BIOS files.\n- Steam achievements in every window.\n\n## Fixes\n- Rows with few games no longer jump.\n- Whole names everywhere.", {}) }
            show("VoltHubDialog") { androidx.compose.runtime.remember { VoltHub.open = true }; VoltHubDialog() }
            show("YearRecapDialog") { YearRecapDialog(YearRecap.period(YearRecap.Kind.YEAR), games, coverForLib = { null }, onDismiss = {}) }
            show("NewArrival") { NewArrivalShow(listOf("a", "b"), { long }, { null }, { "PlayStation 2" }, {}) }
            show("SessionSummaryCard") { SessionSummaryCard(SessionSummary(g2.stableKey, long, 4_500_000L, 12_345_678L, 3, listOf("Defeat colossus 1", "A Very Long Achievement Name That Needs Two Lines", "Defeat colossus 3"), true, unlockedAfter = 12, achievementTotal = 40, percentBefore = 20, percentAfter = 30).withMilestone(), {}) }
            // full screens and panels
            show("AppDrawer") { AppDrawer(apps, {}, {}) }
            show("AppDrawerEmpty") { AppDrawer(emptyList(), {}, {}) }
            show("ShortcutsPanel") { ShortcutsPanel(apps.take(4), apps, onLaunch = {}, onAdd = {}, onRemove = {}, onDismiss = {}) }
            show("ShortcutsPanelEmpty") { ShortcutsPanel(emptyList(), apps, onLaunch = {}, onAdd = {}, onRemove = {}, onDismiss = {}) }
            show("NotificationsPanel") { NotificationsPanel(true, null, notes, now, {}, {}, {}, {}, {}, {}, {}) }
            show("NotificationsNoAccess") { NotificationsPanel(false, null, emptyList(), null, {}, {}, {}, {}, {}, {}, {}) }
            show("NotificationsNone") { NotificationsPanel(true, null, emptyList(), null, {}, {}, {}, {}, {}, {}, {}) }
            show("FullMusicScreen") { FullMusicScreen(now, true, 50, false, {}, {}, {}, {}, {}, {}) }
            show("FullMusicLyrics") { FullMusicScreen(now, true, 50, true, {}, {}, {}, {}, {}, {}) }
            show("AchievementsHubOff") { AchievementsHub(games, emptyMap(), emptyList(), false, {}, {}, {}) }
            show("ProfileScreen") { ProfileScreen(true, RaUserProfile("ExamplePlayer", null, 12345, 34567, 4321), RaProfileStats(24, 2, 6, 310, 960), completion, recent, {}, {}, {}, {}) }
            show("ProfileScreenOff") { ProfileScreen(false, null, RaProfileStats(), emptyList(), emptyList(), {}, {}, {}, {}) }
            show("StatsScreenEmpty") { StatsScreen(emptyList(), emptyMap(), emptyList(), AppearanceSettings(), {}, emptyMap(), {}, {}) }
            show("CategoryScreen") { CategoryScreen(tiles, 2, {}) }
            show("ProfileSelectScreen") { ProfileSelectScreen(profiles, 0, listOf("ExamplePlayer", null), null, true, {}, {}) }
            show("ProfileEditDialog") { ProfileEditDialog(profiles[1], listOf("ExamplePlayer", null), null, {}, {}) }
            show("WhoIsPlayingScreen") { WhoIsPlayingScreen(listOf("ExamplePlayer", "SecondPlayer"), 0, {}, {}) }
            show("RommBrowser") { RommBrowser({}, {}) }
            show("GuideScreen") { GuideScreen(g, GuideUiState(g.stableKey), {}, {}, {}, {}, {}, {}, {}, {}) }
            show("QuickSettingsCard") { QuickSettingsCard(true, {}) }
            show("ControlsHelpCard") { ControlsHelpCard() }
            // (with play to add up)
            for (k in YearRecap.Kind.values()) show("Recap_$k") {
                val c = androidx.compose.ui.platform.LocalContext.current
                androidx.compose.runtime.remember {
                    val now = System.currentTimeMillis()
                    val log = (0 until 40).map { i -> PlaytimeStore.Session(games[(i * i) % 7].stableKey, now - i * 7 * 3_600_000L - 5_400_000L, 1_200_000L + (i % 5) * 1_900_000L) }.reversed()
                    c.getSharedPreferences("playtime", 0).edit().putString("sessions_json", com.google.gson.Gson().toJson(log)).commit()
                }
                YearRecapDialog(YearRecap.period(k), games, coverForLib = { "art://$it" }, onDismiss = {})
            }
            show("BatteryChargePopup") { BatteryChargePopup {} }
            show("BatterySaverPopup") { BatterySaverPopup {} }
            show("BatteryWatchPopup") { BatteryWatchPopup {} }
            show("GameLookPopup") { GameLookPopup(AppearanceSettings(), {}, {}) }
            show("ProvenanceDialog") { ProvenanceDialog("art://probe", "This picture was made for a PAL case; the game is the American one.", {}, {}) }
            show("ScreenshotViewer") { ScreenshotViewer(listOf(java.io.File("/r/a.png"), java.io.File("/r/b.png")), 0, {}) }
            show("BadgeWall") { BadgeWall((1..9).map { BadgeItem(it, "art://b$it", if (it == 2) long else "Defeat colossus $it", it * 9f, it % 3 != 0, 5 * it, it == 4, null, it == 1) }, "k", 2, {}) }
            show("SecondGamesPage") { SecondGamesPage(listOf("PS1" to "PlayStation", "SNES" to "Super Nintendo", "GBA" to "Game Boy Advance", "PSP" to "PlayStation Portable", "N64" to "Nintendo 64", "PS2" to "PlayStation 2").map { GamesFolder(it.first, it.second, 12) }, { games }, { "art://${it.name}" }, { _, _ -> }) }
            show("SecondWallPage") { SecondWallPage(tiles, "p:SNES", tiles, 1, {}, {}) }
            show("WidgetBoardPage") { WidgetBoardPage(now, {}, {}, {}) }
            show("GuideSecondNone") { GuideSecondScreenPage(null, null) {} }
            show("GuideSecondEmpty") { GuideSecondScreenPage(g, GuideUiState(g.stableKey)) {} }
            for (p in SecondPage.values()) show("Second_$p") {
                SecondScreenHome(SecondHomeGame(g2, "art://cover", "art://hero", "art://wide", 12_345_678L, null, RaGameProgress(NumPossibleAchievements = 40, NumAchieved = 12), GameMetadata("Probe", "A wanderer comes to a forbidden land to bring someone back. Sixteen giants stand between them and that wish, and each one is a riddle of its own: where to climb, when to hold on and when to let go.", 2005, 91, 40, listOf("Action", "Adventure", "Puzzle"), "Example Studio", 6.0, 8.5, 14.0, 91, "Example Publisher"), false, null, recent.take(3), achievements = achs, logoUrl = "art://logo"),
                    p, {}, now, {}, {}, {}, {}, false, {}, {}, true, apps.take(5), apps, {}, {}, {})
            }
            show("SecondNoGame") { SecondScreenHome(SecondHomeGame(null, null, null, null, null, null, null, null, false, null, emptyList()), SecondPage.DETAILS, {}, null, {}, {}, {}, {}, false, {}, {}, true, emptyList(), apps, {}, {}, {}) }
            show("CompanionPanel") { CompanionPanel(g2, "art://cover", "art://hero", 12_345_678L, null, RaGameProgress(NumPossibleAchievements = 40, NumAchieved = 12), now, {}, {}, {}, {}) }
            // 838: the small windows behind a tile, a chip or a menu line
            fun r1(l: HomeLayout = HomeLayout.CLASSIC) = R1Home(appearance = AppearanceSettings().copy(homeLayout = l), setAppearance = {}, themeName = "Voltcap", themeAction = null, themeKey = null, scanning = false, onRescan = {},
                scrapeDone = 0, scrapeTotal = 0, onScrapeMissing = {}, gameKey = g2.stableKey, gameName = g2.name, gamePlatform = "GBA", gameConsole = "Game Boy Advance", consoleSiblings = { emptyList() }, openSettingsAt = { _, _ -> })
            show("GameSizePopup") { GameSizePopup(r1()) {} }
            show("GameSpacingPopup") { GameSpacingPopup(r1(HomeLayout.values().first { R1Spacing.prefFor(it) != null })) {} }
            show("OverlayLayoutPopup") { OverlayLayoutPopup {} }
            show("LayoutListPopup") { LayoutListPopup(r1(), {}) }
            show("R1ChoicePopup") { R1ChoicePopup("Refresh rate", listOf("Automatic", "60 Hz", "90 Hz", "120 Hz", "Follow the game you're on").mapIndexed { i, n -> R1Choice(n, i == 0) {} }) {} }
            show("LightsPopup") { LightsPopup(true, 0xFFE8A33D.toInt(), 70, true, true, listOf("left_joystick", "right_joystick"), { _, _, _ -> }, { _, _ -> }, {}) }
            show("LightsPopupNone") { LightsPopup(false, 0xFFE8A33D.toInt(), 70, false, false, emptyList(), { _, _, _ -> }, { _, _ -> }, {}) }
            show("UpdatePromptDialog") { UpdatePromptDialog(AppUpdates.Release("v0.9.0", "Voltcap 0.9.0", (1..14).joinToString("\n") { "- **Point $it:** something that got better in this version, said in a sentence." }, "https://example.com/a.apk", 95_000_000L, "2026-12-26T10:00:00Z")) }
            show("LayoutEditorDialog") { LayoutEditorDialog(ScreenLayout("own", "My layout for the evening"), ScreenSetup.DUAL, {}, {}) }
            show("GuidePickDialog") { GuidePickDialog("Chapters", (1..14).map { Triple("$it", if (it == 3) long else "Chapter $it", if (it % 2 == 0) "Page $it" else null) }, "3", {}, onPick = {}) }
            show("RecapAppsDialog") { RecapAppsDialog(YearRecap.period(YearRecap.Kind.YEAR), (games + apps).associateBy { it.stableKey }, { it ?: "Unknown" }, {}, {}) }
            show("SyncMovedDialog") { SyncMovedDialog(CloudSync.FullSyncResult(1L, mapOf("PPSSPP" to listOf("ULUS10041/DATA.BIN", "ULUS10041/ICON0.PNG"), "RetroArch" to listOf("saves/long.srm")), mapOf("RetroArch" to listOf("saves/long.srm"))), games, { "art://$it" }, {}) }
            show("SecondScreenAppPicker") { SecondScreenAppPicker(apps, {}, {}) }
            show("SaverThemePicker") { SaverThemePicker(false, null, {}, {}) }
            show("SaverThemePickerMusic") { SaverThemePicker(true, null, {}, {}) }
            show("CompanionScreen") { CompanionScreen(info) {} }
            show("BigMusicPlayer") { BigMusicPlayer(now, true, 40, true, {}, {}, {}, {}, {}, {}, {}) }
            show("FolderIconMenu") { FolderIconMenu(GamesFolder("GBA", "Game Boy Advance", 21), true, {}, {}, {}, {}) }
            show("PackDetailDialog") { PackDetailDialog(CustomPack("own", long, "A person", PackKind.THEME, "", PackReport(listOf("Line 12: a loop has no fixed end", "Too heavy: 140 % of what a handheld draws smoothly"), 140)), {}) }
            show("SpotifyFullPlayer") { com.shelf.launcher.ui.spotify.SpotifyFullPlayer(spotifyNow, spotifyControls(androidx.compose.ui.platform.LocalContext.current), 40, {}, {}) }
            show("SaveExplorerConnected") { VaultShown() }
            show("ConsolePicturesPicker") { ShelfDialog(androidx.compose.material.icons.Icons.Filled.Tune, "Pictures", onDismiss = {}) { ConsolePicturesPicker() } }
            // (841, D707 to D709: as the home opens it on the Flip 2 - under the status bar, on a console with a long name)
            for (v in Features.PlatformView.values().filter { it != Features.PlatformView.TILES }) show("BrowserBar_$v") { // (the longest name is the one looked at)
                PlatformBrowser(tiles.map { if (it.platform == "SNES") it.copy(key = "p:NES", platform = "NES", label = "Nintendo Entertainment System") else if (it.platform == "GBA") it.copy(key = "p:SNES", platform = "SNES", label = "Super Nintendo Entertainment System") else it }, 3,
                    androidx.compose.runtime.remember { PlatformBrowserState() }, v, {}, {}, {}, {}, { _, _ -> }, topInset = androidx.compose.ui.unit.Dp(40f))
            }
            for (v in Features.PlatformView.values().filter { it != Features.PlatformView.TILES }) show("Browser_$v") { PlatformBrowser(tiles, 2, androidx.compose.runtime.remember { PlatformBrowserState() }, v, {}, {}, {}, {}, { _, _ -> }) }
        }
    }

    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val ctx: android.content.Context = ApplicationProvider.getApplicationContext()
    private fun frames(n: Int) = repeat(n) { androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame(); shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16)) }

    /** Each address its own two-colour picture, wide ones wide. */
    private fun pictures() = coil.Coil.setImageLoader(coil.ImageLoader.Builder(ctx).components {
        add(coil.intercept.Interceptor { chain ->
            val k = chain.request.data.toString(); val hue = (k.hashCode() and 0xffff) % 360f
            val wide = k.startsWith("art://w") || k.startsWith("art://h") || k.startsWith("art://s"); val logo = k.startsWith("art://l")
            val w = if (wide) 920 else if (logo) 400 else 400; val h = if (wide) 430 else if (logo) 160 else 560
            val b = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
            val p = android.graphics.Paint(1).apply { shader = android.graphics.LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), android.graphics.Color.HSVToColor(floatArrayOf(hue, .6f, .85f)), android.graphics.Color.HSVToColor(floatArrayOf((hue + 50) % 360, .7f, .35f)), android.graphics.Shader.TileMode.CLAMP) }
            if (logo) android.graphics.Canvas(b).drawRoundRect(0f, 40f, w.toFloat(), 120f, 30f, 30f, p) else android.graphics.Canvas(b).drawPaint(p)
            coil.request.SuccessResult(android.graphics.drawable.BitmapDrawable(ctx.resources, b), chain.request, coil.decode.DataSource.MEMORY)
        })
    }.build())
    @org.junit.After fun putBack() { coil.Coil.reset(); MotionPrefs.layout = HomeLayout.CLASSIC }

    @Test fun opens() {
        val draw = System.getenv("VOLTCAP_DIALOGS") != null
        val (w, h) = (System.getenv("VOLTCAP_DIALOGS_SIZE") ?: "853x480").split("x").map { it.toInt() }
        val font = System.getenv("VOLTCAP_DIALOGS_FONT")?.toFloat() ?: 1f
        org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-hdpi")
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage")
        pictures()
        compose.mainClock.autoAdvance = false
        val on = androidx.compose.runtime.mutableStateOf(true)
        lateinit var root: android.view.View
        val t0 = java.lang.management.ManagementFactory.getThreadMXBean().currentThreadCpuTime
        val theme = System.getenv("VOLTCAP_DIALOGS_THEME")?.let { n -> com.shelf.launcher.ui.theme.AppTheme.entries.first { it.name == n } } // 883: e.g. LOBBY, the light one
        MotionPrefs.layout = HomeLayout.valueOf(layoutName) // 844: the home layout the popups follow
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = theme ?: com.shelf.launcher.ui.theme.AppTheme.EMBER) {
            root = androidx.compose.ui.platform.LocalView.current
            Box(Modifier.fillMaxSize().background(com.shelf.launcher.ui.theme.ShelfTheme.colors.background), contentAlignment = Alignment.Center) { if (on.value) all.getValue(name)() } } }
        frames(if (draw) 90 else 20)
        if (System.getenv("VOLTCAP_DIALOGS_GAMES") != null) println("954 $name with ${games.size} games: ${(java.lang.management.ManagementFactory.getThreadMXBean().currentThreadCpuTime - t0) / 1_000_000} ms") // (954: does it open slower with a big library?)
        if (draw && name == "SaveExplorerConnected") repeat(20) { Thread.sleep(100); frames(6) } // (its saves are made on a thread of their own)
        if (draw && name.startsWith("Browser")) repeat(8) { Thread.sleep(60); frames(4) } // (947: the consoles' pictures are measured on a thread of their own)
        // 844 (D632): every popup takes the layout's window. White writing that was made for a dark one must not vanish in a pale one.
        val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }?.window?.decorView ?: root.rootView
        val shot = hardwareShot(v)
        val weak = run {
            // 883: writing that hardly reads on what is behind it (a list beside the pictures, for the light theme's look-through).
            val nodes = compose.onAllNodes(androidx.compose.ui.test.isDialog().not() and androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false).filter { n -> n.root?.let { (it as? androidx.compose.ui.platform.ViewRootForTest)?.view?.rootView === v.rootView } ?: true }
            // (a line half scrolled out of its box is measured on the box's edge, and a key that can't be pressed yet is pale on purpose)
            val whole = nodes.filter { n -> n.boundsInWindow.height >= n.size.height - 2f && n.boundsInWindow.bottom < shot.height - 6f && generateSequence(n) { it.parent }.none { androidx.compose.ui.semantics.SemanticsProperties.Disabled in it.config } }
            TextContrast883.weak(whole, shot, 3.0)
        }
        if (draw) {
            val f = java.io.File("build/dialogs844/${w}x${h}_x$font" + (theme?.let { "_" + it.name } ?: "") + "_$layoutName").apply { mkdirs() }.resolve("$name.png")
            java.io.FileOutputStream(f).use { shot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            weak.forEach { w -> f.resolveSibling("contrast.txt").appendText("%s\t%.2f\t%s\n".format(name, w.ratio, w.text.replace('\n', ' '))) }
        }
        // (pages with a scenery of their own are not windows of the layout; a sentence scrolled half out of its box is measured on its edge)
        if (OWN_SCENE.none { name.startsWith(it) }) org.junit.Assert.assertTrue("$name on $layoutName: " + weak.joinToString { "${it.text} ${"%.2f".format(it.ratio)}" }, weak.isEmpty())
        compose.runOnUiThread { on.value = false }; frames(10)
    }

    /** 951: with the D-pad alone every key of the window that can be touched can be lit. */
    @Test fun theDpadReachesEveryKey() {
        System.getenv("VOLTCAP_DIALOGS_SIZE")?.split("x")?.let { (w, h) -> org.robolectric.RuntimeEnvironment.setQualifiers("w${w}dp-h${h}dp-land-hdpi") }
        org.robolectric.shadows.ShadowEnvironment.addExternalDir("storage"); pictures()
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.mainClock.autoAdvance = false
        val on = androidx.compose.runtime.mutableStateOf(true)
        lateinit var root: android.view.View
        MotionPrefs.layout = HomeLayout.CLASSIC
        compose.setContent { com.shelf.launcher.ui.theme.ShelfLauncherTheme(appTheme = com.shelf.launcher.ui.theme.AppTheme.EMBER) {
            root = androidx.compose.ui.platform.LocalView.current
            Box(Modifier.fillMaxSize()) { if (on.value) all.getValue(name)() } } }
        frames(40)
        val dlg = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }
        val v = dlg?.window?.decorView ?: root.rootView
        fun nodes(m: androidx.compose.ui.test.SemanticsMatcher) = compose.onAllNodes(m, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
            .filter { n -> (n.root as? androidx.compose.ui.platform.ViewRootForTest)?.view?.rootView === v.rootView }
        fun lit() = nodes(androidx.compose.ui.test.isFocused()).lastOrNull()
        fun word(n: androidx.compose.ui.semantics.SemanticsNode): String = ((n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.map { it.text } +
            n.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) { emptyList() }).joinToString(" ") + " " + n.children.joinToString(" ") { word(it) }).trim().take(50)
        fun press(k: Int) { compose.runOnUiThread { for (a in 0..1) { val e = android.view.KeyEvent(0, 0, a, k, 0); if (dlg != null) dlg.dispatchKeyEvent(e) else v.dispatchKeyEvent(e) } }; frames(3) }
        val keys = nodes(androidx.compose.ui.test.hasClickAction()).filter { n -> androidx.compose.ui.semantics.SemanticsProperties.Disabled !in n.config && n.boundsInWindow.let { it.width > 2f && it.height > 2f } }
        if (lit() == null) press(android.view.KeyEvent.KEYCODE_DPAD_DOWN)
        val first = lit()
        val seen = LinkedHashSet<Int>(); val words = HashSet<String>(); val open = ArrayDeque<Int>(); first?.let { open += it.id; words += word(it) } // (a list makes its rows anew when they come back: by their words too)
        while (open.isNotEmpty() && seen.size < 90) {
            val at = open.removeFirst(); if (!seen.add(at)) continue
            for (k in intArrayOf(20, 22, 21, 19)) {
                val n = nodes(androidx.compose.ui.test.SemanticsMatcher("id") { it.id == at }).firstOrNull() ?: break
                if (lit()?.id != at) { compose.runOnUiThread { n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)?.action?.invoke() }; frames(2) }
                if (dlg?.isShowing == false) break
                press(k)
                lit()?.let { words += word(it); if (it.id !in seen) open += it.id }
            }
        }
        // (lists that scroll away under the walk above: straight down and back up, as you would)
        if (keys.any { it.id !in seen }) for (k in listOf(20, 22, 19, 21)) { var same = 0; var last = -1; repeat(60) { if (same < 30) { press(k); lit()?.let { n -> seen += n.id; words += word(n); if (n.id == last) same++ else { same = 0; last = n.id } } } } }
        val bad = if (first == null && keys.isNotEmpty()) listOf("nothing can be lit, ${keys.size} keys") else keys.filter { it.id !in seen && (word(it).isEmpty() || word(it) !in words) }.map { "'${word(it)}' ${it.boundsInWindow}" }
        // (these step through their pages with a cursor of their own; what stands on the lower screen is SecondPad's: SecondScreen882RoboTest)
        val own = name == "AchievementListDialog" || name.startsWith("Recap_") || name == "YearRecapDialog"
        if (first != null && !own) org.junit.Assert.assertTrue("$name: can't be reached by D-pad: $bad", bad.isEmpty())
        if (name == "BigMusicPlayer") org.junit.Assert.assertTrue("Play is lit when it opens", first != null && "Pause" in word(first)) // (D1047)
        compose.runOnUiThread { on.value = false }; frames(10)
    }
}
