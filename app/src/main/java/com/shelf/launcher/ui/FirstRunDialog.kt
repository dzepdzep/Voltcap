package com.shelf.launcher.ui

import com.shelf.launcher.data.plain
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VideogameAsset
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.launch

/** What the first-start setup shows as already done. */
data class SetupStatus(
    val gameCount: Int = 0,
    val artConnected: Boolean = false,
    val raConnected: Boolean = false,
    val detailsConnected: Boolean = false,
    val rawgConnected: Boolean = false,
    val screenScraperConnected: Boolean = false
)

/**
 * First-start setup, like other front-ends have: games, artwork, details,
 * achievements, then the extras. Every step opens the same popup the
 * settings use; each can be skipped and done later from Settings.
 */
@Composable
fun FirstRunDialog(
    status: SetupStatus,
    onRomFolders: () -> Unit,
    onSteamGames: () -> Unit,
    onArtwork: () -> Unit,
    onRetroAchievements: () -> Unit,
    onIgdb: () -> Unit,
    onRawg: () -> Unit,
    onScreenScraper: () -> Unit,
    onFinish: () -> Unit,
    /** The button legend along the bottom of the home screen. */
    showLegend: Boolean = false,
    onShowLegendChange: (Boolean) -> Unit = {},
    /** Update 336: the layout & look (Your home step). */
    appearance: com.shelf.launcher.data.AppearanceSettings? = null,
    theme: com.shelf.launcher.ui.theme.AppTheme? = null,
    onAppearanceChange: (com.shelf.launcher.data.AppearanceSettings) -> Unit = {},
    onSelectTheme: (com.shelf.launcher.ui.theme.AppTheme) -> Unit = {},
    /** Update 336: the consoles in the library and their emulators (Emulators step). */
    emulatorPlatforms: List<String> = emptyList(),
    emulatorConfigs: Map<String, com.shelf.launcher.data.EmulatorConfig> = emptyMap(),
    installedApps: List<com.shelf.launcher.data.Game> = emptyList(),
    onEditPlatform: (String) -> Unit = {},
    /** Update 336: the RetroAchievements accounts' names and the Steam picture (Who's playing step). */
    raNames: List<String?> = listOf(null, null),
    steamAvatar: String? = null,
    /** Update 336: what goes on each screen — only when a second screen is there. */
    screens: (@Composable () -> Unit)? = null
) {
    com.shelf.launcher.Breadcrumbs.mark("FirstRunDialog")
    val context = LocalContext.current
    var step by remember { mutableStateOf(0) }
    // Update 903: five steps to a filled home; the rest only for whoever presses "More to set up".
    var more by remember { mutableStateOf(false) }
    // (Update 336: a test walk opens a given step — TestHooks.)
    androidx.compose.runtime.LaunchedEffect(SetupJump.step) { if (SetupJump.step >= 0) { step = SetupJump.step.coerceAtMost(SETUP_STEPS.lastIndex); if (step >= SETUP_SHORT) more = true; SetupJump.step = -1 } }
    var importMessage by remember { mutableStateOf<String?>(null) }
    val importScope = androidx.compose.runtime.rememberCoroutineScope()
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importScope.launch {
            // (update 91) Reading and applying the backup (files, encrypted stores) runs off the main thread.
            val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching { com.shelf.launcher.data.Backup.import(context, uri) }
            }
            result
                .onSuccess {
                    com.shelf.launcher.data.FirstRun.markDone(context)
                    com.shelf.launcher.data.Backup.restart(context)
                }
                .onFailure { importMessage = "Couldn't import: ${it.plain()}" }
        }
    }
    // Update 144: everything back from Google Drive (the backup Settings › Backup › Export to Google Drive put there, or
    // the settings "Send my settings to Drive" sent), signing in to Drive first.
    var driveBusy by remember { mutableStateOf(false) }
    // Update 147: the receiving half of Share settings (PIN / QR code) shown under the Welcome question.
    var nearby by remember { mutableStateOf(false) }
    val driveConnect = rememberDriveConnect { importMessage = it; driveBusy = false }
    val fromDrive: () -> Unit = {
        driveBusy = true
        importMessage = "Connecting to Google Drive…"
        driveConnect {
            importScope.launch {
                importMessage = "Getting your backup from Google Drive…"
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching { com.shelf.launcher.data.Backup.importFromDrive(context) }
                }
                    .onSuccess {
                        com.shelf.launcher.data.FirstRun.markDone(context)
                        com.shelf.launcher.data.Backup.restart(context)
                    }
                    .onFailure { importMessage = "Couldn't get it: ${it.plain()}"; driveBusy = false }
            }
        }
    }
    // (Update 141: "Extra art" — the art packs question is part of the setup now.)
    // Update 336: emulators (and two screens), who's playing, your home's layout & look, and saves & RomM are part of it.
    val steps = if (more) SETUP_STEPS else SETUP_STEPS.take(SETUP_SHORT)
    val name = steps[step]
    val last = steps.lastIndex
    // 903: the looks are put on as Settings › Home › Layout & presets does. (Kept while the setup is stepped aside: a look may still be landing.)
    val presets = remember { com.shelf.launcher.data.LayoutPresetStore(context.applicationContext) }
    var looksRev by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val applier = if (appearance != null && theme != null) rememberPresetApplier(presets, appearance, theme, onAppearanceChange, onSelectTheme) { looksRev++ } else null
    var allLayouts by remember { mutableStateOf(false) }
    // Update 336: "Have a look" steps the setup aside to see the home screen with the layout just picked.
    var peek by remember { mutableStateOf(false) }
    if (peek) { SetupPeek { peek = false }; return }

    ShelfDialog(
        icon = when (name) {
            "Welcome" -> Icons.Filled.AutoAwesome
            "Permissions" -> Icons.Filled.Security
            "Your games" -> Icons.Filled.Folder
            "Emulators" -> Icons.Filled.VideogameAsset
            "Who's playing" -> Icons.Filled.Groups
            "Your home" -> Icons.Filled.Dashboard
            "Saves & RomM" -> Icons.Filled.CloudSync
            "Artwork" -> Icons.Filled.Image
            "Extra art" -> Icons.Filled.CloudDownload
            "Game details" -> Icons.Filled.Info
            "Achievements" -> Icons.Filled.EmojiEvents
            else -> Icons.Filled.Home
        },
        title = when {
            step == 0 -> "Welcome to Voltcap"
            name == "Emulators" && screens != null -> "Emulators & screens"
            else -> steps[step]
        },
        subtitle = "Step ${step + 1} of ${steps.size}" + if (step >= SETUP_SHORT) " · if you like" else "",
        // 903: L1 / R1 turn the steps, as they turn the pages of every other window; they stop at the ends.
        onKeys = { e ->
            val by = WindowKeys.tab(e.key)
            if (by != 0 && e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount == 0) step = (step + by).coerceIn(0, last)
            by != 0
        },
        // Update 144: B / Back (or a tap outside) goes back one step instead of ending the whole
        // setup for good; only the first step closes it. "Skip setup" / "Start playing" still finish.
        onDismiss = { if (step > 0) step-- else onFinish() },
        maxContentHeightFraction = 0.7f,
        footer = {
            if (step > 0) Chip("Back", accent = false) { step-- }
            if (name == "Your home" && appearance != null) Chip("Have a look", accent = false) { peek = true }
            if (step < last) {
                Chip(if (more) "Start playing" else "Skip setup", accent = false, onClick = onFinish)
                // (903: nothing to press in the step itself: lit here, not on the close cross.)
                val bare = name == "Emulators" && emulatorPlatforms.isEmpty() && screens == null
                androidx.compose.runtime.key(bare) { Chip("Next", modifier = if (bare) Modifier.initialFocus() else Modifier) { step++ } }
            } else {
                if (!more) Chip("More to set up", accent = false) { more = true; step++ }
                Chip("Start playing", onClick = onFinish)
            }
        }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepDots(step, steps.size)
            Spacer(Modifier.width(14.dp))
            KeyHints("L1 / R1" to "step")
        }
        Spacer(Modifier.height(14.dp))
        // What each step is for, in a line (update 122: the mascot that used to say it is gone).
        MutedNote(
            when (name) {
                "Welcome" -> "All your games on one shelf. Four short steps and you can play."
                "Permissions" -> "A few permissions first, so Voltcap can find your games and saves."
                "Your games" -> "Organize your games, emulators and apps, all on one shelf."
                "Emulators" -> "Which app starts each console's games. Voltcap finds them; pick one where it says Not set."
                "Who's playing" -> "Everyone who plays gets a profile: their own favourites, Continue playing, play time and achievements."
                "Your home" -> "Pick the look you like. One press puts it on; you can change it any time in Settings › Home."
                "Saves & RomM" -> "Keep saves in step between handhelds, and download games from your own RomM server."
                "Artwork" -> "Covers and hero art make the shelf shine. Let's fetch some!"
                "Extra art" -> "Cartridges, spines, disc shells and 3D models for the game looks. Download them now or later."
                "Game details" -> "Want summaries, scores and how long each game takes?"
                "Achievements" -> "Track achievements, playtime and more. Every unlock gets its moment!"
                else -> "Customize Voltcap to your liking. Enjoy your games!"
            }
        )
        Spacer(Modifier.height(12.dp))
        // 903: every step opens with what it is for lit (its first control; the look that is on), so A does it and L1 / R1 always reach the window.
        androidx.compose.runtime.key(step) { androidx.compose.foundation.layout.Column(if (name == "Your home" || (name == "Emulators" && emulatorPlatforms.isEmpty() && screens == null)) Modifier else Modifier.initialFocus().focusGroup()) { when (name) {
            "Welcome" -> {
                // 903: new here first; moving from another device (it skips the rest) right under it.
                ShelfCard {
                    Text("New here?", color = ShelfTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    MutedNote(
                        "Your ROMs, Android games and Steam games come together with covers, details and achievements. You choose your games' folder and " +
                            "a look; accounts, players and saves can wait. Every step can be skipped and is in Settings later."
                    )
                    Spacer(Modifier.height(10.dp))
                    ChipFlow { Chip("Set up Voltcap") { step++ } }
                }
                Spacer(Modifier.height(12.dp))
                ShelfCard {
                    Text(
                        "Have you used Voltcap on another device?",
                        color = ShelfTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    MutedNote(
                        "Bring everything along — settings, accounts, artwork choices — and setup is done. On the other device: Settings › Backup › " +
                            "Export to Google Drive, Export to a file, or Share settings (it shows a PIN and a QR code)."
                    )
                    Spacer(Modifier.height(10.dp))
                    ChipFlow {
                        Chip("From Google Drive", accent = false, enabled = !driveBusy) { fromDrive() }
                        // Update 147: straight from the other Voltcap on the same Wi-Fi, with its PIN or QR code.
                        Chip(if (nearby) "✓ From the other device (PIN or QR)" else "From the other device (PIN or QR)", accent = nearby) { nearby = !nearby }
                        Chip("From a backup file…", accent = false) {
                            importFile.launch(arrayOf("application/json", "text/plain", "*/*"))
                        }
                    }
                    importMessage?.let { Spacer(Modifier.height(6.dp)); MutedNote(it) }
                }
                if (nearby) {
                    Spacer(Modifier.height(12.dp))
                    SettingsShareCard(receiveOnly = true) { doc ->
                        importMessage = "Taking it all back…"
                        importScope.launch {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                runCatching { com.shelf.launcher.data.Backup.applyDocument(context, doc, null, "before import from another device") }
                            }
                                .onSuccess {
                                    com.shelf.launcher.data.FirstRun.markDone(context)
                                    com.shelf.launcher.data.Backup.restart(context)
                                }
                                .onFailure { importMessage = "Couldn't import: ${it.plain()}" }
                        }
                    }
                }
            }
            "Permissions" -> PermissionsSetup()
            "Your games" -> {
                ShelfCard {
                    MutedNote(
                        "Pick the folder that holds your ROMs — one sub-folder per console works best " +
                            "(e.g. ROMs/SNES, ROMs/PS2). Sub-folders are searched too. Installed Android games " +
                            "and emulators are found by themselves. Steam games (through GameNative / Winlator) can be added here or later."
                    )
                    Spacer(Modifier.height(10.dp))
                    ChipFlow {
                        Chip("Choose ROM folder", onClick = onRomFolders)
                        Chip("Add Steam games", accent = false, onClick = onSteamGames)
                    }
                    if (status.gameCount > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text("✓ ${gamesCount(status.gameCount)} found", color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            "Artwork" -> {
                MutedNote("Both are free and optional — one is enough to get artwork. Using both fills in more games.")
                Spacer(Modifier.height(8.dp))
                SetupAccount(
                    "SteamGridDB",
                    "Covers, wide banners, backgrounds and logos.",
                    status.artConnected, onArtwork,
                    how = "Sign in at steamgriddb.com (with Steam) › Preferences › API › copy the key › paste it here."
                )
                Spacer(Modifier.height(12.dp))
                SetupAccount(
                    "ScreenScraper",
                    "Best for retro ROMs: box art, discs, video previews, details.",
                    status.screenScraperConnected, onScreenScraper,
                    how = "Make a free account at screenscraper.fr › enter the same username and password here."
                )
            }
            "Extra art" -> PacksSetupStep()
            "Emulators" -> {
                if (emulatorPlatforms.isEmpty()) ShelfCard {
                    MutedNote("No consoles yet: choose your ROM folder in the step “Your games”, and each console it finds shows up here with its emulator.")
                } else EmulatorRows(emulatorPlatforms, emulatorConfigs, installedApps, onEditPlatform)
                if (screens != null) {
                    Spacer(Modifier.height(16.dp))
                    SectionLabel("Two screens")
                    MutedNote("A second screen was found. Choose what goes on each one — for the home and for each console's games.")
                    Spacer(Modifier.height(8.dp))
                    screens()
                }
            }
            "Who's playing" -> WhoPlaysSetupStep(raNames, steamAvatar)
            "Your home" -> {
                // 903: a few looks as pictures; every layout by name under them.
                if (appearance != null && applier != null) {
                    @Suppress("UNUSED_EXPRESSION") looksRev
                    StarterLookGrid(applier.pendingId ?: StarterLooks.inUse(presets.activeId(), appearance.homeLayout), applier.applying) { id ->
                        presets.find(id)?.let { applier.apply(it) }
                    }
                    Spacer(Modifier.height(12.dp))
                    SwitchRow(
                        icon = Icons.Filled.Visibility, title = "Easy to see",
                        subtitle = "A thick frame round what you're on, bigger and bolder letters. Good in bright sun and on small screens.",
                        checked = com.shelf.launcher.data.Features.easyToSee.state.value, onChange = { com.shelf.launcher.data.Features.easyToSee.value = it }
                    )
                    Spacer(Modifier.height(12.dp))
                    MutedNote("On your home: A opens a game · Select is the menu · L2 / R2 change the category · R3 shows every button.")
                    Spacer(Modifier.height(12.dp))
                    Chip(if (allLayouts) "Hide the other layouts" else "All ${com.shelf.launcher.data.HomeLayout.pickable.size} layouts", accent = false) { allLayouts = !allLayouts }
                    if (allLayouts) Spacer(Modifier.height(12.dp))
                }
                // Update 337: the layouts on the right (D-pad or touch), a picture of the one you're on on the left.
                if (appearance != null && allLayouts) {
                    var browse by remember { mutableStateOf(appearance.homeLayout) }
                    ShelfCard {
                        Row(verticalAlignment = Alignment.Top) {
                            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                                LayoutPreview(browse)
                                Spacer(Modifier.height(8.dp))
                                Text(browse.label, color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                MutedNote(layoutBlurb(browse))
                                Spacer(Modifier.height(8.dp))
                                ChipFlow {
                                    val inUse = appearance.homeLayout == browse
                                    Chip(if (inUse) "✓ In use" else "Use it", accent = !inUse) {
                                        onAppearanceChange(appearance.copy(homeLayout = browse))
                                    }
                                    Chip("Have a look", accent = false) {
                                        if (appearance.homeLayout != browse) onAppearanceChange(appearance.copy(homeLayout = browse))
                                        peek = true
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Box(
                                Modifier.weight(1f).heightIn(max = 260.dp)
                                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
                            ) {
                                ChipFlow {
                                    com.shelf.launcher.data.HomeLayout.pickable.forEach { l ->
                                        Chip(
                                            (if (l == appearance.homeLayout) "✓ " else "") + l.label, accent = l == browse,
                                            modifier = Modifier.onFocusChanged { if (it.isFocused) browse = l }
                                        ) { browse = l }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    MutedNote("Ready-made looks for each layout (layout, game look and colours together): Settings › Home › Layout & presets.")
                }
                if (allLayouts) Spacer(Modifier.height(12.dp))
                if (allLayouts) ShelfCard {
                    SectionLabel("Status bar")
                    MutedNote("The clock, battery and icons at the top: dressed for each layout, or the same plain bar everywhere.")
                    Spacer(Modifier.height(8.dp))
                    val matches = com.shelf.launcher.data.Features.statusMatchesLayout.state.value
                    ChipFlow {
                        Chip("Matches the layout", accent = matches) { com.shelf.launcher.data.Features.statusMatchesLayout.value = true }
                        Chip("Plain everywhere", accent = !matches) { com.shelf.launcher.data.Features.statusMatchesLayout.value = false }
                    }
                }
            }
            "Saves & RomM" -> {
                SectionLabel("Save sync (Google Drive)")
                CloudSyncContent()
                Spacer(Modifier.height(16.dp))
                SectionLabel("Your RomM server")
                RommSettingsCard()
            }
            "Game details" -> {
                MutedNote("Optional: summaries, scores and play times in each game's details.")
                Spacer(Modifier.height(8.dp))
                SetupAccount(
                    "IGDB",
                    "Summaries, critic scores and how long each game takes to beat.",
                    status.detailsConnected, onIgdb,
                    how = if (com.shelf.launcher.data.IgdbBuiltInKey.builtIn != null) "Built into Voltcap — just press Turn on." // (Update 516)
                    else "dev.twitch.tv/console › Register Your Application (any name, OAuth redirect http://localhost, " +
                        "category Application Integration) › copy the Client ID, make a Client Secret › paste both here."
                )
                Spacer(Modifier.height(12.dp))
                SetupAccount(
                    "RAWG",
                    "Metacritic scores and average playtime.",
                    status.rawgConnected, onRawg,
                    how = "rawg.io/apidocs › Get API key (free account) › paste the key here."
                )
            }
            "Achievements" -> SetupAccount(
                "RetroAchievements",
                "Trophies for retro games: progress on every cover, mastered games marked, your profile under Select.",
                status.raConnected, onRetroAchievements,
                how = "Free account at retroachievements.org › Settings › Keys › copy the Web API Key › enter your " +
                    "username and that key here. (Unlocking itself happens in the emulator, e.g. RetroArch — sign in there too.)"
            )
            else -> {
                // Checked again whenever you come back from Android's home-app picker.
                val resumed = rememberIsResumed()
                val isHome = remember(resumed) { com.shelf.launcher.data.HomeLauncher.isDefault(context) }
                ShelfCard {
                    SectionLabel("Home app")
                    MutedNote("Open Voltcap with the home button and when the device starts, like a console.")
                    Spacer(Modifier.height(8.dp))
                    if (isHome) {
                        Text("✓ Voltcap is your home app", color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Chip("Use Voltcap as home app") {
                            com.shelf.launcher.data.HomeLauncher.setOffered(context, true)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                ShelfCard {
                    SectionLabel("Button legend")
                    MutedNote(
                        "A slim strip along the bottom with the main buttons. Press R3 (click the right stick) " +
                            "any time to see every control on a small card. Turn the strip on or off here or under " +
                            "Settings › Controls."
                    )
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        Chip("Show it", accent = showLegend) { onShowLegendChange(true) }
                        Chip("Hide it", accent = !showLegend) { onShowLegendChange(false) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                ShelfCard {
                    SectionLabel("Quick Settings tiles")
                    QsTilesCard(compact = true)
                }
                Spacer(Modifier.height(12.dp))
                ShelfCard {
                    SectionLabel("Later, if you like")
                    MutedNote(
                        "• Edit Home: move and resize anything on the home screen (Options menu › Edit Home).\n" +
                            "• Who's playing? any time: R1 › Who's playing, or the Quick menu during a game.\n" +
                            "• Spotify: Settings › Accounts. Spotify only allows this with your own free developer app " +
                            "(needs Premium) — the card there explains the steps. Music controls for any app work without it."
                    )
                }
                Spacer(Modifier.height(12.dp))
                ShelfCard {
                    SectionLabel("Good to know")
                    MutedNote(
                        "A opens a game's details · Select opens the menu · L1 shortcuts · R1 quick menu (sort, sync, quick settings) · " +
                            "L2 / R2 switch category · B shows every category · L3 jumps by letter · R3 shows every control · " +
                            "hold Select + A / ◀ / ▶ to control music."
                    )
                }
            }
        } } }
    }
}

@Composable
private fun SetupAccount(name: String, blurb: String, connected: Boolean, onOpen: () -> Unit, how: String? = null) {
    ShelfCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
            if (connected) {
                Spacer(Modifier.width(8.dp))
                FullText("✓ Connected", color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        MutedNote(blurb)
        if (how != null && !connected) {
            Spacer(Modifier.height(4.dp))
            Text("How: $how", color = ShelfTheme.colors.textPrimary.copy(alpha = 0.85f), fontSize = 12.sp, lineHeight = 16.sp)
        }
        Spacer(Modifier.height(10.dp))
        Chip(if (connected) "Change" else "Connect $name", accent = !connected, onClick = onOpen)
    }
}

@Composable
private fun StepDots(step: Int, count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { i ->
            Box(
                Modifier
                    .size(if (i == step) 10.dp else 7.dp)
                    .clip(CircleShape)
                    .background(if (i <= step) ShelfTheme.accent else inkTint(0.2f))
            )
        }
    }
}

/**
 * Update 336: the first-start setup's players — every profile with its picture and lock, + to add one, Edit for its
 * name, picture, RetroAchievements account and PIN (the same editor as Who's playing?), and what Voltcap shows when it
 * starts.
 */
@Composable
private fun WhoPlaysSetupStep(raNames: List<String?>, steamAvatar: String?) {
    val context = LocalContext.current
    remember { com.shelf.launcher.data.Profiles.ensure(context) }
    val profiles = com.shelf.launcher.data.Profiles.list.value
    @Suppress("UNUSED_VARIABLE") val stamp = com.shelf.launcher.data.Profiles.pictureStamp.value
    var editing by remember { mutableStateOf<com.shelf.launcher.data.Profiles.Profile?>(null) }
    // A locked profile asks for its PIN before it's edited, here too.
    var unlocking by remember { mutableStateOf<com.shelf.launcher.data.Profiles.Profile?>(null) }
    ShelfCard {
        SectionLabel("Players")
        MutedNote("The games, saves and settings are shared. A 4-digit PIN keeps a profile to its owner.")
        Spacer(Modifier.height(10.dp))
        profiles.forEachIndexed { i, p ->
            if (i > 0) Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val model = com.shelf.launcher.data.Profiles.pictureModel(context, p, raNames, steamAvatar)
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Color.hsv(p.hue, 0.5f, 0.75f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (model != null) coil.compose.AsyncImage(
                        model = model, contentDescription = p.name,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.size(38.dp)
                    ) else Text(p.name.trim().take(1).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    FullText(p.name, color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                    if (p.locked) {
                        Spacer(Modifier.width(6.dp))
                        androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Lock, "PIN", tint = ShelfTheme.textMuted, modifier = Modifier.size(15.dp))
                    }
                }
                Chip("Edit", accent = false) { if (p.locked) unlocking = p else editing = p }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (profiles.size < com.shelf.launcher.data.Profiles.MAX) Chip("+ Add a player") {
            com.shelf.launcher.data.Profiles.add(context, "")?.let { editing = it }
        }
    }
    Spacer(Modifier.height(12.dp))
    ShelfCard {
        SectionLabel("When Voltcap starts")
        val mode = com.shelf.launcher.data.Features.startupMode.state.value
        ChipFlow {
            com.shelf.launcher.data.Features.StartupMode.values().forEach { m ->
                Chip(m.label, accent = m == mode) { com.shelf.launcher.data.Features.startupMode.value = m }
            }
        }
        Spacer(Modifier.height(6.dp))
        MutedNote(
            when (mode) {
                com.shelf.launcher.data.Features.StartupMode.CATEGORIES -> "Straight to the categories, as the last player."
                com.shelf.launcher.data.Features.StartupMode.PROFILES_CATEGORIES -> "Who's playing? first, then the categories."
                com.shelf.launcher.data.Features.StartupMode.PROFILES_LAYOUT -> "Who's playing? first, then your layout with the games rolling in."
            }
        )
    }
    unlocking?.let { p ->
        PinPad(
            "PIN for ${p.name}", check = { com.shelf.launcher.data.Profiles.pinOpens(p, it) },
            onDone = { unlocking = null; editing = p }, onCancel = { unlocking = null }
        )
    }
    editing?.let { p ->
        ProfileEditDialog(p, raNames, steamAvatar, onDone = { editing = null }, onRemoved = { editing = null })
    }
}

/**
 * Update 336: the setup stepped aside ("Have a look"): the home screen as it is now, with a small note; any button, Back
 * or a tap brings the setup back.
 */
@Composable
private fun SetupPeek(onBack: () -> Unit) {
    com.shelf.launcher.ui.ScaledDialog(
        onDismissRequest = onBack,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        val window = (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
        androidx.compose.runtime.SideEffect { window?.setDimAmount(0f) }
        ImmersiveDialogWindow()
        val focus = remember { androidx.compose.ui.focus.FocusRequester() }
        androidx.compose.runtime.LaunchedEffect(Unit) { kotlinx.coroutines.delay(80); runCatching { focus.requestFocus() } }
        Box(
            Modifier.fillMaxSize()
                .focusRequester(focus)
                .onKeyEvent { e -> if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyUp) onBack(); true }
                .focusable()
                .pointerInput(Unit) { detectTapGestures { onBack() } },
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                "Setup paused — press any button or tap to go back to it",
                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 22.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.7f)).padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

/** 903: the setup's steps: the first [SETUP_SHORT] lead to a filled home, the others come with "More to set up". */
internal val SETUP_STEPS = listOf(
    "Welcome", "Permissions", "Your games", "Artwork", "Your home",
    "Emulators", "Who's playing", "Achievements", "Game details", "Extra art", "Saves & RomM", "Finishing touches"
)
internal const val SETUP_SHORT = 5

/** Update 336: the step a test walk opens the setup on (TestHooks, `voltcap_test_setup`); -1: none. */
internal object SetupJump {
    var step by mutableStateOf(-1)
}
