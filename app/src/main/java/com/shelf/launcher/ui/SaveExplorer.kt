package com.shelf.launcher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import kotlinx.coroutines.flow.first
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameSyncStatus
import com.shelf.launcher.data.SyncDirection
import com.shelf.launcher.data.SyncState
import com.shelf.launcher.data.SyncStatusStore
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.onDarkGround
import com.shelf.launcher.data.Features
import kotlinx.coroutines.launch

/** Lets screens outside the home screen (Settings › Sync) open the save browser. */
internal object SaveExplorerHook {
    @Volatile var open: (() -> Unit)? = null
    /**
     * Asks the home screen to open the browser. A counter it watches rather than a callback someone may
     * have cleared: the R1 tile sometimes did nothing because the home screen being rebuilt (dual screen
     * switch, theme change) had cleared the callback after the new one was set.
     */
    val requests = androidx.compose.runtime.mutableIntStateOf(0)
    fun request() { requests.intValue++ }
}

/**
 * The synced saves as a memory-card browser: a grid of game icons (RetroAchievements icon, else the
 * cover), the one you're on gently bobbing, and its details along the bottom — when it was last
 * saved to / fetched from Google Drive. Newest first by default; ◀ ▶ ▲ ▼ move, A opens the game's
 * save window, Y switches the order, B closes.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun SaveExplorerDialog(
    games: List<Game>,
    iconFor: (Game) -> String?,
    onOpenGame: (Game) -> Unit,
    onDismiss: () -> Unit,
    /** When each game was last played (Game.stableKey → millis): the default order. */
    lastPlayed: Map<String, Long> = emptyMap(),
    /** A platform key as the user wants consoles named. */
    consoleName: (String) -> String = { it },
    /** Update 285: Icons only — the game's RetroAchievements icon, else its SteamGridDB logo (else [iconFor]). */
    logoFor: (Game) -> String? = iconFor
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { SyncStatusStore.load(context); com.shelf.launcher.data.SaveCapsules.loadOptions(context) }
    // (Update 239, #112: Filters & look › "PS2 browser style" — read before the first frame.)
    remember { com.shelf.launcher.data.Ps2BrowserStyle.load(context) }
    // (Update 285: PS2 saves show their own icon in Icons only — never on the cards.)
    // (Update 325: and with the "PS2 browser style" switch back, in the card styles too.)
    // (Update 488, K3, owner: "if I choose Memory Card, SD Card, Floppy … it should show that physical object": the PS2 browser
    // switch now does what its note says — a PS2 game's save shows its own PS2 save icon; every other save keeps the chosen
    // physical card with its cover, in the grid and up close alike. Logos instead of covers only with the Icons look.)
    val ps2Style = with(Features) { Features.saveVaultStyle.state.value.showsIcons() }
    // Google Drive sync, right inside the vault: "Sync now" runs a saves sync, then looks for saves again.
    // (Update 151: read before the first frame, so a connected vault never flashes "Not connected".)
    remember { com.shelf.launcher.data.CloudSync.load(context) }
    val cloud by com.shelf.launcher.data.CloudSync.state.collectAsState()
    LaunchedEffect(Unit) { com.shelf.launcher.data.CloudSync.load(context) }
    // Update 151: without Google Drive the vault shows only that, with a button to connect it (as in Settings › Sync).
    val connected = cloud.settings.connected || TestHooks.vaultFixture
    // Only games with real save evidence (save files, memory-card / SAVEDATA saves, saves Drive moved):
    // looking at a game never makes a capsule. Read again each time the browser opens.
    // (Update 496, QA only: `--ez voltcap_test_vault_dry true` — the vault shows the saves it last listed and nothing more: no
    // look for saves, no list rewritten, no sync, no cover lookups. For appearance screenshots; off without the hooks file.)
    val dry = TestHooks.vaultDry
    LaunchedEffect(games, lastPlayed, connected) {
        if (TestHooks.vaultFixture) com.shelf.launcher.data.SaveCapsules.showFixture(context, games)
        else if (dry) com.shelf.launcher.data.SaveCapsules.showCached(context, games)
        else if (connected) com.shelf.launcher.data.SaveCapsules.refresh(context, games, lastPlayed)
    }
    // (Update 241, #76: a sync that wasn't started from here (the watcher, another screen) finishing while the vault is
    // open — the list is read again, so saves that just arrived show without closing it.)
    val fullSync by com.shelf.launcher.data.CloudSync.lastFullSync.collectAsState()
    val openedAtSerial = remember { fullSync.serial }
    LaunchedEffect(fullSync.serial) {
        if (!dry && connected && fullSync.serial > openedAtSerial) {
            com.shelf.launcher.data.DriveOnlySaves.invalidate()
            com.shelf.launcher.data.SaveCapsules.refresh(context, games, lastPlayed)
        }
    }
    val capsules by com.shelf.launcher.data.SaveCapsules.all.collectAsState()
    val capsuleOptions by com.shelf.launcher.data.SaveCapsules.options.collectAsState()
    val scanning by com.shelf.launcher.data.SaveCapsules.loading.collectAsState()
    val syncScope = androidx.compose.runtime.rememberCoroutineScope()
    val syncNow: () -> Unit = {
        if (!dry && cloud.settings.connected && !cloud.running) {
            syncScope.launch {
                runCatching { com.shelf.launcher.data.CloudSync.syncInBackground(context, savesOnly = true)?.await() }
                // Update 151: Drive's folders listed again too (saves from folders this device doesn't sync).
                com.shelf.launcher.data.DriveOnlySaves.invalidate()
                com.shelf.launcher.data.SaveCapsules.refresh(context, games, lastPlayed)
            }
        }
    }
    var connectProblem by remember { mutableStateOf<String?>(null) }
    var connecting by remember { mutableStateOf(false) }
    val driveConnect = rememberDriveConnect { connectProblem = it; connecting = false }
    val connectDrive: () -> Unit = {
        if (!dry && !connecting) {
            connecting = true
            connectProblem = null
            driveConnect {
                connecting = false
                syncScope.launch {
                    // Connecting starts a sync: look for saves again once it's done.
                    kotlinx.coroutines.delay(400)
                    kotlinx.coroutines.withTimeoutOrNull(10 * 60_000L) { com.shelf.launcher.data.CloudSync.state.first { !it.running } }
                    com.shelf.launcher.data.DriveOnlySaves.invalidate()
                    com.shelf.launcher.data.SaveCapsules.refresh(context, games, lastPlayed)
                }
            }
        }
    }
    val connectFocus = remember { FocusRequester() }
    LaunchedEffect(connected) { if (!connected) { kotlinx.coroutines.delay(80); runCatching { connectFocus.requestFocus() } } }
    // Update 151: on a small screen (Retroid Pocket Classic, 620 x 540 dp) the header's buttons go on a line of their own
    // under the title, and the save's details window gets a smaller icon and scrolls (labels were cut and overlapping).
    val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 760
    var showHidden by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    val prefs = remember { context.getSharedPreferences("save_explorer", android.content.Context.MODE_PRIVATE) }
    var byName by remember { mutableStateOf(false) }
    // Saves grouped by console (on by default): the consoles across the top, their saves below.
    var byConsole by remember { mutableStateOf(prefs.getBoolean("by_console", true)) }
    val capsuleByKey = remember(capsules) { capsules.associateBy { it.game.stableKey } }
    // Newest = last played (then last saved) by default; Y switches to A–Z.
    fun recency(e: Pair<Game, GameSyncStatus>): Long =
        maxOf(lastPlayed[e.first.stableKey] ?: 0L, (capsuleByKey[e.first.stableKey]?.lastSaved ?: maxOf(e.second.lastSuccessAt, e.second.updatedAt)) / 2)
    val vaultFilter = Features.saveVaultFilter.state.value
    val all = remember(capsules, capsuleOptions, showHidden, byName, lastPlayed, vaultFilter) {
        val shown = (if (showHidden) capsules.filter { it.game.stableKey in capsuleOptions.hidden }
            else com.shelf.launcher.data.SaveCapsules.visible(capsules, capsuleOptions))
            .filter { com.shelf.launcher.data.SaveCapsules.matches(it, vaultFilter) }
        val list = shown.map { c ->
            c.game to (c.status ?: GameSyncStatus(state = SyncState.PENDING, updatedAt = c.lastSaved))
        }
        if (byName) list.sortedBy { stripRegionTags(it.first.name).lowercase() }
        else list.sortedByDescending { recency(it) }
    }
    // Consoles, the one played most recently first (A–Z with Y).
    val consoles = remember(all, byName) {
        val groups = all.groupBy { it.first.platform }
        val keys = groups.keys.toList()
        if (byName) keys.sortedBy { consoleName(it).lowercase() }
        else keys.sortedByDescending { k -> groups[k].orEmpty().maxOfOrNull { recency(it) } ?: 0L }
    }
    // Grouped: every console is a section (a plain header with a thin line), its saves right under it,
    // all in one scroll. The flat list keeps the sections' order, so `selected` is one index throughout.
    val sections = remember(all, byConsole, consoles) {
        if (!byConsole) listOf("" to all)
        else consoles.map { k -> k to all.filter { it.first.platform == k } }.filter { it.second.isNotEmpty() }
    }
    val entries = remember(sections) { sections.flatMap { it.second } }
    /** Flat index of each section's first save. */
    val sectionStart = remember(sections) {
        var n = 0
        sections.map { val s0 = n; n += it.second.size; s0 }
    }
    // Endless grid (Save Vault › Endless scrolling): the saves repeat, so scrolling (or the D-pad) never hits
    // an end; it starts in the middle copy. `selected` is a global index over all copies; [loc] gives the
    // save's own index. Only with enough saves to fill the screen (a few saves would repeat side by side).
    val n = entries.size
    val endless = Features.saveVaultEndless.state.value && n >= 12
    val loops = if (endless) 31 else 1
    val perCopy = n + (if (byConsole) sections.size else 0)
    fun loc(g: Int): Int = if (n > 0) ((g % n) + n) % n else 0
    fun copyOf(g: Int): Int = if (n > 0) (g / n).coerceIn(0, loops - 1) else 0
    fun home(): Int = if (endless) (loops / 2) * n else 0
    fun sectionOf(index: Int): Int = sectionStart.indexOfLast { it <= loc(index) }.coerceAtLeast(0)
    /** Where a section's header sits in the grid (each earlier section adds one header item); [copy] = which repeat. */
    fun headerGridIndex(section: Int, copy: Int = 0): Int = copy * perCopy + sectionStart.getOrElse(section) { 0 } + section
    /** The grid index of the save at global index [g] (headers counted). */
    fun gridIndexOf(g: Int): Int = copyOf(g) * perCopy + loc(g) + (if (byConsole) sectionOf(g) + 1 else 0)
    var selected by remember { mutableStateOf(0) }
    val gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState()
    // L1 / R1: jump to the previous / next console's first save, its header scrolled to the top.
    var jumpTo by remember { mutableStateOf(-1) }
    // (880, D834: one count a press starts the jump. It hung on [jumpTo] itself, which the jump cleared half way: that ended the jump there,
    // before it had lit the save and looked for the console's name.)
    var jumps by remember { mutableStateOf(0) }
    val firstFocus = remember { FocusRequester() }
    // Endless: start (and restart after a re-sort) in the middle copy, so both directions go on.
    // (838, D695: the list changing by itself - the look for saves done, a sync's saves arriving, one hidden - keeps the save you're on.
    // It threw you back to the first one each time.)
    val held = remember { VaultHeld() }
    LaunchedEffect(endless, entries, byConsole, byName) {
        val keys = entries.map { it.first.stableKey }
        val at = vaultSelection(held, keys, "$byConsole$byName")
        held.sort = "$byConsole$byName"
        if (at <= 0) {
            selected = home()
            if (endless) runCatching { gridState.scrollToItem(headerGridIndex(0, loops / 2)) }
        } else selected = (if (endless) (if (selected / n in 1 until loops - 1) selected / n else loops / 2) * n else 0) + at
        held.index = loc(selected); held.key = keys.getOrNull(held.index)
    }
    LaunchedEffect(selected) { held.index = loc(selected); held.key = entries.getOrNull(held.index)?.first?.stableKey }
    // Slots slide in once, staggered, when the browser opens (not again when scrolled back to).
    val entered = remember { HashSet<String>() }
    // Moving onto the first row scrolls all the way up, so its lifted icons stay inside the window.
    LaunchedEffect(selected) {
        if (jumpTo >= 0) return@LaunchedEffect // (874, D834: the jump below scrolls - the two stopped each other, the console's name left out of view)
        val info = gridState.layoutInfo.visibleItemsInfo
        val cols = info.filter { it.key.toString().startsWith("h:").not() }
            .let { l -> l.firstOrNull()?.let { f -> l.count { it.row == f.row } } }?.coerceAtLeast(1) ?: 1
        val sec = sectionOf(selected)
        // On a section's first row: its header comes into view with it.
        if (loc(selected) - sectionStart.getOrElse(sec) { 0 } < cols) {
            val h = if (byConsole) headerGridIndex(sec, copyOf(selected)) else if (endless) gridIndexOf(selected) else 0
            if (info.none { it.index == h } || (h == 0 && gridState.firstVisibleItemScrollOffset > 0)) gridState.animateScrollToItem(h)
        }
    }
    // (881, D848: a press on the pad right behind L1 / R1 moved the light from the save it was still on. It waits here for the jump, which then
    // goes there in one step, and is carried out from the console's first save.)
    val waiting = remember { VaultPresses() }
    LaunchedEffect(jumps) {
        if (jumpTo < 0) { waiting.carryOut(); return@LaunchedEffect }
        // (871, D820: from the last console round to the first the list walked through all of them, a second and more, nothing outlined)
        val to = headerGridIndex(jumpTo, copyOf(selected))
        runCatching { if (waiting.keys.isNotEmpty() || kotlin.math.abs(gridState.firstVisibleItemIndex - to) > gridState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(12)) gridState.scrollToItem(to) else gridState.animateScrollToItem(to) }
        // The section's first save is composed now: focus it (the D-pad carries on from there).
        kotlinx.coroutines.delay(30)
        firstFocus.takeFocus()
        if (waiting.keys.isNotEmpty()) {
            jumpTo = -1; waiting.carryOut()
            return@LaunchedEffect
        }
        // (874, D834: going up, the light's own "bring me into view" stopped with the save at the top edge, its console's name above it.
        // 880: that one stays off until the jump is over (vaultBring); a last look here, and the next press on the pad ends it at once.)
        repeat(VAULT_JUMP_FRAMES) {
            androidx.compose.runtime.withFrameNanos { }
            if (jumpTo < 0) return@LaunchedEffect
            val head = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == to }
            if (head == null || head.offset.y < gridState.layoutInfo.viewportStartOffset) runCatching { gridState.scrollToItem(to) }
        }
        jumpTo = -1
    }
    // (880, D834: while L1 / R1 brings a console, its name sets where the list stands, not the light coming to the save under it.)
    val ownBring = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
    val vaultBring = remember(ownBring) {
        object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                if (jumpTo >= 0) 0f else ownBring.calculateScrollDistance(offset, size, containerSize)
        }
    }
    // Focus lives on the selected slot: when the details window closes it goes straight back there
    // (it used to land nowhere in particular, so the highlight vanished and the D-pad jumped elsewhere).
    LaunchedEffect(entries.isNotEmpty(), byName, byConsole) {
        // Also after Y re-sorts the grid (the selection goes back to the first slot).
        if (entries.isNotEmpty()) { kotlinx.coroutines.delay(60); runCatching { firstFocus.requestFocus() } }
    }
    // A press: the save's icon lifts out of the grid and flies (in an arc, turning once) into the details
    // window, landing in its spot there, where it keeps turning slowly. Back flies it home again.
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var detail by remember { mutableStateOf<Pair<Game, GameSyncStatus>?>(null) }
    /** Where each slot's icon is on screen (root px), for the flight's start / end. Not state: read on press. */
    val slotRects = remember { HashMap<String, androidx.compose.ui.geometry.Rect>() }
    var hostOffset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    /** The icon's spot in the details window, once laid out. */
    var targetRect by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var flightFrom by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val flight = remember { androidx.compose.animation.core.Animatable(0f) }
    /** The save whose icon is in the air (out or back). */
    var flying by remember { mutableStateOf<Pair<Game, GameSyncStatus>?>(null) }
    var closing by remember { mutableStateOf(false) }
    /** The icon has arrived in the details window (a light sweeps across it from now on). */
    var landed by remember { mutableStateOf(false) }
    val sounds = LocalUiSounds.current
    /** The capsule cracking open in its slot (Capsule style with animations on), before its save comes out. */
    var crackFor by remember { mutableStateOf<String?>(null) }
    val crack = remember { androidx.compose.animation.core.Animatable(0f) }
    fun open(entry: Pair<Game, GameSyncStatus>) {
        if (flying != null || detail != null || crackFor != null) return
        sounds?.play(UiSound.OPEN)
        flightFrom = slotRects["g:$selected"] ?: slotRects[entry.first.stableKey]
        targetRect = null
        landed = false
        closing = false
        // (Update 141: the capsule cracking open before its save comes out is gone, at your request.)
        val crackIt = false
        scope.launch {
            if (crackIt) {
                // Right where the capsule sits: it shakes, light leaks from the seam, the halves twist apart —
                // then the save rises out of it into the details window.
                crackFor = entry.first.stableKey
                crack.snapTo(0f)
                crack.animateTo(1f, tween(780, easing = androidx.compose.animation.core.LinearEasing))
            }
            flying = entry
            detail = entry
            // The details window lays out first, so the flight knows where to land.
            kotlinx.coroutines.withTimeoutOrNull(600) {
                androidx.compose.runtime.snapshotFlow { targetRect }.first { it != null }
            }
            // The cracked capsule holds its save until the flight takes it.
            crackFor = null
            flight.snapTo(0f)
            if (flightFrom != null && targetRect != null) {
                flight.animateTo(1f, tween(720, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            } else flight.snapTo(1f)
            landed = true
            flying = null
        }
    }
    fun close() {
        val d = detail ?: return
        if (closing) return
        closing = true
        // The slot may have moved (scrolling) - fly back to where it is now.
        flightFrom = slotRects["g:$selected"] ?: slotRects[d.first.stableKey] ?: flightFrom
        landed = false
        flying = d
        scope.launch {
            flight.snapTo(1f)
            if (flightFrom != null && targetRect != null) {
                flight.animateTo(0f, tween(520, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            flying = null
            detail = null
            // Back onto the save you had picked: scrolled into view, highlighted, D-pad from here.
            val idx = gridIndexOf(selected)
            if (gridState.layoutInfo.visibleItemsInfo.none { it.index == idx }) runCatching { gridState.scrollToItem(idx) }
            kotlinx.coroutines.delay(40)
            firstFocus.takeFocus()
            androidx.compose.runtime.withFrameNanos { }
            closing = false
        }
    }

    // Everything floats on one slow clock: idle capsules bob out of step, the picked one lifts.
    val clock = rememberInfiniteTransition(label = "memcard")
    // Read only while drawing (lambdas below): reading them here recomposed the whole browser every frame.
    val phaseState = clock.animateFloat(0f, (2 * Math.PI).toFloat(), infiniteRepeatable(tween(2600, easing = androidx.compose.animation.core.LinearEasing)), label = "phase")
    val spinState = if (Features.saveTurn.state.value) {
        clock.animateFloat(0f, 360f, infiniteRepeatable(tween(4200, easing = androidx.compose.animation.core.LinearEasing)), label = "spin")
    } else null
    val phase: () -> Float = { phaseState.value }
    val spin: () -> Float = { spinState?.value ?: 0f }

    Dialog(
        onDismissRequest = { if (detail != null) close() else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ImmersiveDialogWindow()
        // Update 151: the vault is always dark, so its buttons and notes keep light text with a light theme too (they
        // were dark on dark, hard to read).
        val baseColors = ShelfTheme.colors
        // (Update 496, Layout-aware windows phase 3: with "Windows follow the home layout" on, the vault's FRAME follows the
        // layout — its corner and rim. Update 499: beyond the frame — with a dark colour family (Arctic, Cinema, a dark
        // Channel grid palette) the vault's panels, buttons and writing take that layout's own dark panels and resolved
        // accent ([vaultFamilyColors]); the save cards and their artwork are drawn as before. Off (the default): unchanged.)
        val winStyle = WindowLook.current()
        val family = if (winStyle.colored) rememberWindowTokens(winStyle) else null
        val vaultColors = remember(baseColors, family) { vaultFamilyColors(baseColors, family) }
        androidx.compose.runtime.CompositionLocalProvider(com.shelf.launcher.ui.theme.LocalShelfColors provides vaultColors, LocalVaultFamily provides (family != null && !family.light)) {
        val vaultShape = RoundedCornerShape(WindowLook.corner(winStyle, 20.dp, compact, false, WindowLook.layoutCorner()))
        // (Update 497: the Channel rim in the layout's real tile-edge + accent colours, not a fixed blue.)
        val vaultRim = windowRimColor(winStyle)
        Box(
            Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
                .clip(vaultShape)
                .windowRim(winStyle, vaultShape, vaultRim)
                .onGloballyPositioned { hostOffset = it.positionInRoot() }
        ) {
            // The background (Save Vault settings): the theme's (a glow and drifting specks of light),
            // plain, the picked game's art blurred, or floating save icons.
            // (Update 499: a dark layout family lights the top of the vault in its own raised panel tone, not the accent glow.)
            val accentBg = if (family != null && !family.light) androidx.compose.ui.graphics.lerp(family.colors.surfaceRaised, family.colors.accent, 0.18f)
                else ShelfTheme.accent.copy(alpha = 0.26f).compositeOverDark()
            SaveVaultBackground(
                phase, icons = remember(entries) { entries.take(24).mapNotNull { iconFor(it.first) } },
                artUrl = entries.getOrNull(loc(selected))?.let { iconFor(it.first) },
                modifier = Modifier.matchParentSize()
            ) {
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(accentBg, vaultFloor(family)))))
                MemoryCardSky(phase, ShelfTheme.accent, Modifier.matchParentSize())
            }
            // (857: the saves on the left, the picked one up close on the right - half the window beside a few small saves stood
            // empty. On a narrower screen its line stays under the grid, as it was.)
            val vaultFocus = androidx.compose.ui.platform.LocalFocusManager.current
            androidx.compose.runtime.SideEffect {
                waiting.act = { k -> VaultPresses.way(k)?.let { vaultFocus.moveFocus(it) } ?: entries.getOrNull(loc(selected))?.let { open(it) } }
            }
            val side = connected && vaultHasSide(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp)
            Row(Modifier.fillMaxSize()) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onPreviewKeyEvent { e ->
                        if (e.type == KeyEventType.KeyDown && jumpTo >= 0 && detail == null && VaultPresses.waits(e.key)) {
                            if (waiting.keys.isEmpty()) jumps++
                            if (waiting.keys.size < 3) waiting.keys.addLast(e.key)
                            true
                        } else false
                    }
                    .onKeyEvent { e ->
                        when {
                            detail != null || e.type != KeyEventType.KeyUp -> false
                            // 902: as in the achievements: X the order, Y the look.
                            e.key == Key.ButtonX -> { byName = !byName; selected = home(); true }
                            e.key == Key.ButtonY -> {
                                byConsole = !byConsole; selected = home()
                                prefs.edit().putBoolean("by_console", byConsole).apply(); true
                            }
                            // L1 / R1: previous / next console section (wraps round).
                            byConsole && (e.key == Key.ButtonL1 || e.key == Key.ButtonR1) && sections.size > 1 -> {
                                val cur = sectionOf(selected)
                                val next = if (e.key == Key.ButtonR1) (cur + 1) % sections.size else (cur - 1 + sections.size) % sections.size
                                selected = copyOf(selected) * n + sectionStart[next]; jumpTo = next; jumps++ // (881: the jump takes the light there itself; a second try 60 ms later took it back from a press on the pad)
                                sounds?.play(UiSound.MOVE); true
                            }
                            else -> false
                        }
                    }
                    .jumpKeys() // (902: L2 / R2)
                    .padding(if (compact) 12.dp else 18.dp)
            ) {
                // The vault's buttons (Update 151: one list, beside the title on a wide screen, on their own line under it on
                // a small one; without Google Drive only Close).
                val syncChip: @Composable () -> Unit = {
                    Chip(
                        if (cloud.running) "Syncing…" else "Sync", icon = Icons.Filled.Sync,
                        accent = cloud.running, onClick = syncNow
                    )
                }
                val headerChips: @Composable () -> Unit = {
                    if (!side) syncChip()
                    Chip(if (showFilters) "Filters & look ▴" else "Filters & look ▾", accent = showFilters) { showFilters = !showFilters }
                    AchKey("X", if (byName) "Order: A–Z" else "Order: Recent") { byName = !byName; selected = home() }
                    AchKey("Y", if (byConsole) "Look: By console" else "Look: All saves") {
                        byConsole = !byConsole; selected = home()
                        prefs.edit().putBoolean("by_console", byConsole).apply()
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        // (Update 678g, rule 11: the header's name and count line are shown whole - FullText wraps, shrinks, then slides.)
                        FullText(
                            com.shelf.launcher.data.SAVES_NAME, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp,
                            reserve = false
                        )
                        if (connected) FullText(
                            "${all.size} game${if (all.size == 1) "" else "s"}${if (side) "" else " with saves"} · " + (if (byName) "A–Z" else "last played first") +
                                if (byConsole && consoles.size > 1) " · L1 / R1 console" else "",
                            color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 2, reserve = false
                        )
                    }
                    VoltHelpButton(VoltTopic.SAVE_VAULT)
                    // (857: beside the panel Sync stands with Close, so the other three keep to one line.)
                    if (side) { Spacer(Modifier.width(8.dp)); syncChip() }
                    if (connected && !compact && !side) {
                        Spacer(Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { headerChips() }
                    }
                    Spacer(Modifier.width(8.dp))
                    Chip("Close", accent = false, onClick = onDismiss)
                }
                if (connected && (compact || side)) {
                    Spacer(Modifier.height(8.dp))
                    ChipFlow { headerChips() }
                }
                // Filters and the look fold open under the header (scrolling on small screens).
                androidx.compose.animation.AnimatedVisibility(showFilters && connected) {
                    Column(Modifier.padding(top = 8.dp).heightIn(max = if (compact) 180.dp else 230.dp).verticalScroll(rememberScrollState())) {
                        CapsuleFilters(
                            options = capsuleOptions,
                            hiddenCount = capsules.count { it.game.stableKey in capsuleOptions.hidden },
                            unnamedCount = capsules.count { !it.named },
                            showHidden = showHidden,
                            onShowHidden = { showHidden = it; selected = home() },
                            onSyncNow = syncNow,
                            onChange = { t -> com.shelf.launcher.data.SaveCapsules.setOptions(context, t); selected = home() }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (!connected) {
                    // Update 151: Google Drive isn't connected: only that, and the way to connect it.
                    Column(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.Icon(
                            androidx.compose.material.icons.Icons.Filled.CloudOff, contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        FullText(
                            "Not connected to Google Drive", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold,
                            maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center, reserve = false
                        )
                        val problem = connectProblem
                        if (problem != null) {
                            Spacer(Modifier.height(6.dp))
                            FullText(
                                problem, color = Color(0xFFFFB4A0), fontSize = 12.sp, lineHeight = 16.sp, maxLines = 5,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center, reserve = false
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Chip(
                            if (connecting) "Connecting…" else "Connect Google Drive", accent = true,
                            modifier = Modifier.focusRequester(connectFocus), onClick = connectDrive
                        )
                    }
                } else if (entries.isEmpty()) {
                    Column(
                        Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            when {
                                scanning -> "Looking for saves…"
                                showHidden -> "Nothing hidden."
                                else -> "No saves found yet. A game shows up here once it has a real save: an in-game " +
                                    "save file, a save on a PS1 / PS2 memory card or in PSP SAVEDATA, or saves synced with Google Drive."
                            },
                            color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides vaultBring) { LazyVerticalGrid(
                        columns = GridCells.Adaptive(96.dp),
                        state = gridState,
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        // Each slot carries its own headroom for the lift / bob (see SaveSlot), so the
                        // top row is never cut off by the window edge, even after focus scrolling.
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (copy in 0 until loops) sections.forEachIndexed { si, (platform, list) ->
                          if (byConsole) {
                            item(key = "h:$copy:$platform", span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                                ConsoleHeader(consoleName(platform), platform, list.size, current = sectionOf(selected) == si && copyOf(selected) == copy, first = si == 0 && copy == 0)
                            }
                          }
                          val base = sectionStart[si]
                          itemsIndexed(list, key = { _, e -> "$copy:" + e.first.stableKey }) { li, entry ->
                            val i = copy * n + base + li
                            val (game, st) = entry
                            SaveSlot(
                                game = game, status = st, icon = if (ps2Style) logoFor(game) else iconFor(game),
                                appearDelayMs = if (entered.add(game.stableKey)) (i.coerceAtMost(14) * 45) else -1,
                                selected = i == selected,
                                // Each slot bobs a little out of step with its neighbours.
                                bob = { kotlin.math.sin(phase() + i * 0.9f) },
                                spin = spin,
                                // In the air or in the details window: not in its slot.
                                hidden = (detail?.first?.stableKey == game.stableKey || crackFor == game.stableKey) && (!endless || i == selected),
                                onIconPlaced = { slotRects["g:$i"] = it; if (!endless) slotRects[game.stableKey] = it },
                                modifier = if (i == selected) Modifier.focusRequester(firstFocus) else Modifier,
                                // While the details window is up, the grid behind it takes no focus
                                // (the D-pad used to wander into it and pick another save).
                                canFocus = detail == null,
                                // (867, D776, Flip 2: back from a save another one was lit. As the details came and went the window handed the
                                // focus to whichever slot came first, and the vault took that for a move.)
                                onFocus = { if (selected != i && detail == null && flying == null && !closing) { selected = i; jumpTo = -1; sounds?.play(UiSound.MOVE) } },
                                onOpen = { if (detail == null && flying == null && !closing) selected = i; open(entry) },
                                // (Update 239, #112: with the PS2 browser style, a PS2 game's saves as the console shows them.)
                                // (Update 343, Toni: "the PS2 save icon: either all memory cards or all logos, no mix — toggle between those
                                // two": "PS2 browser style" on draws EVERY save as the PS2 browser does (a PS2 game its own 3D save icon,
                                // any other game its logo turning in its place); off, every save gets the vault's own look.)
                                // (Batch 523: the PS2 browser look draws every save so; Icons only a PS2 save's own icon - ps2BrowserFor.)
                                ps2 = when (ps2BrowserFor(Features.saveVaultStyle.state.value, com.shelf.launcher.data.Ps2BrowserStyle.on.value, game.platform)) {
                                    true -> ps2RefsOf(capsuleByKey[game.stableKey]); false -> emptyList(); null -> null
                                }
                            )
                          }
                        }
                    } }
                    if (!side) {
                        Spacer(Modifier.height(10.dp))
                        entries.getOrNull(loc(selected))?.let { (game, st) -> SaveInfoBar(game, st, capsuleByKey[game.stableKey]) }
                    }
                }
            }
            if (side) entries.getOrNull(loc(selected))?.let { entry ->
                val (game, st) = entry
                VaultSidePanel(game, st, capsuleByKey[game.stableKey], if (ps2Style) logoFor(game) else iconFor(game), onOpen = { if (detail == null) open(entry) },
                    modifier = Modifier.fillMaxHeight().padding(top = 12.dp, bottom = 12.dp, end = 12.dp))
            }
            }
            // The picked save, up close. Only fades (no zoom), so the icon's landing spot holds still.
            androidx.compose.animation.AnimatedVisibility(
                visible = detail != null && !closing,
                enter = androidx.compose.animation.fadeIn(tween(240)),
                exit = androidx.compose.animation.fadeOut(tween(220)),
                modifier = Modifier.matchParentSize()
            ) {
                val d = detail
                if (d != null) SaveDetail(
                    game = d.first, st = d.second, icon = if (ps2Style) logoFor(d.first) else iconFor(d.first), phase = phase,
                    // (Update 487, K3: the same object as the grid's slot.)
                    ps2 = when (ps2BrowserFor(Features.saveVaultStyle.state.value, com.shelf.launcher.data.Ps2BrowserStyle.on.value, d.first.platform)) {
                        true -> ps2RefsOf(capsuleByKey[d.first.stableKey]); false -> emptyList(); null -> null
                    },
                    logo = if (ps2Style) logoFor(d.first) else null,
                    capsule = capsuleByKey[d.first.stableKey],
                    hidden = d.first.stableKey in capsuleOptions.hidden,
                    onHide = { h -> com.shelf.launcher.data.SaveCapsules.setHidden(context, d.first.stableKey, h); close() },
                    landed = landed,
                    onIconSpot = { targetRect = it },
                    onOpenSave = { onOpenGame(d.first) },
                    onBack = { close() }
                )
            }
            // The capsule cracking open in its slot.
            val crackRect = flightFrom
            if (crackFor != null && crackRect != null) {
                // (Update 236, #43: its halves in its own colours — the glass in the save's look (else clear), the charge half
                // in its sync state — no longer the theme's accent.)
                val crackGame = detailOrNull(entries, crackFor)
                val crackState = entries.firstOrNull { it.first.stableKey == crackFor }?.second?.state ?: SyncState.PENDING
                CapsuleCrack(
                    crackRect, hostOffset, { crack.value }, capsuleGlass(SaveLookStore.look(crackGame?.stableKey, crackGame?.platform)), stateColor(crackState),
                    crackGame?.let { iconFor(it) }, Modifier.matchParentSize()
                )
            }
            // The icon in flight: from its slot to the details window (or back), in an arc, turning once.
            val f = flying
            val from = flightFrom
            val to = targetRect
            if (f != null && from != null && to != null) {
                // (838, D695: what the slot and the details draw - with icons or the PS2 look the flat cover flew between them.)
                FlyingSaveIcon(
                    f.first, if (ps2Style) logoFor(f.first) else iconFor(f.first), from, to, hostOffset, flight.value, outbound = !closing, state = f.second.state,
                    ps2 = when (ps2BrowserFor(Features.saveVaultStyle.state.value, com.shelf.launcher.data.Ps2BrowserStyle.on.value, f.first.platform)) {
                        true -> ps2RefsOf(capsuleByKey[f.first.stableKey]); false -> emptyList(); null -> null
                    },
                    logo = if (ps2Style) logoFor(f.first) else null
                )
            }
            // (Update 141: the insert / loading moment after a save opened is gone, at your request — the save's
            // details show as soon as it lands.)
        }
        } // (Update 151: CompositionLocalProvider)
    }
}

/** The save you're on in the vault: its key, its place and the order it was in. */
internal class VaultHeld(var key: String? = null, var index: Int = 0, var sort: String? = null)

/** 881 (D848): the presses that came while L1 / R1 was still bringing a console ([keys]), and what each does ([act]). */
private class VaultPresses {
    val keys = ArrayDeque<Key>()
    var act: (Key) -> Unit = {}
    suspend fun carryOut() { while (keys.isNotEmpty()) { androidx.compose.runtime.withFrameNanos { }; act(keys.removeFirst()) } }
    companion object {
        fun way(k: Key): androidx.compose.ui.focus.FocusDirection? = when (k) {
            Key.DirectionDown -> androidx.compose.ui.focus.FocusDirection.Down
            Key.DirectionUp -> androidx.compose.ui.focus.FocusDirection.Up
            Key.DirectionLeft -> androidx.compose.ui.focus.FocusDirection.Left
            Key.DirectionRight -> androidx.compose.ui.focus.FocusDirection.Right
            else -> null
        }
        fun waits(k: Key): Boolean = way(k) != null || k == Key.ButtonA || k == Key.DirectionCenter || k == Key.Enter
    }
}

/** 867: the focus, as soon as the slot it is for is there (a slow frame or two after a scroll it isn't yet, and the light stayed behind). */
private suspend fun FocusRequester.takeFocus() {
    repeat(12) {
        if (runCatching { requestFocus() }.getOrDefault(false)) return
        androidx.compose.runtime.withFrameNanos { }
    }
}

/** Where the selection goes when the vault's list became [keys]: 0 = the first one (just opened, another order, on the first one before). */
/** 880 (D834): how many frames a jump to a console (L1 / R1) keeps its name in view after the light has come to its first save. */
private const val VAULT_JUMP_FRAMES = 12

internal fun vaultSelection(held: VaultHeld, keys: List<String>, sort: String): Int = when {
    keys.isEmpty() || held.sort != sort || held.index == 0 -> 0
    else -> keys.indexOf(held.key).takeIf { it >= 0 } ?: held.index.coerceAtMost(keys.lastIndex)
}

/**
 * A console's section in the save browser: just its name (with a small picture of the console when
 * there is one) and the number of saves, over a thin line - no box. The section you're in gets the
 * accent colour on its line.
 */
@Composable
private fun ConsoleHeader(name: String, platform: String, count: Int, current: Boolean, first: Boolean) {
    val context = LocalContext.current
    val photo by androidx.compose.runtime.produceState<String?>(null, platform, com.shelf.launcher.data.Features.consoleHwPick.state.value) {
        value = runCatching { com.shelf.launcher.data.ConsolePhotos.url(context, platform) }.getOrNull()
    }
    Column(Modifier.fillMaxWidth().padding(top = if (first) 2.dp else 14.dp, bottom = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (photo != null) {
                AsyncImage(
                    model = photo, contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.size(width = 30.dp, height = 20.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                name, color = if (current) Color.White else Color.White.copy(alpha = 0.82f),
                fontSize = 16.sp, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = com.shelf.launcher.ui.fitMin(16.sp), maxFontSize = 16.sp), fontWeight = FontWeight.Bold, maxLines = 3,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(8.dp))
            FullText("$count", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp, reserve = false)
        }
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier.fillMaxWidth().height(1.dp).background(
                Brush.horizontalGradient(
                    listOf(
                        (if (current) ShelfTheme.accent else Color.White).copy(alpha = if (current) 0.9f else 0.28f),
                        Color.White.copy(alpha = 0.04f)
                    )
                )
            )
        )
    }
}

/** Specks of light drifting upward, a few dozen, drawn in one pass. */
@Composable
private fun MemoryCardSky(phaseOf: () -> Float, accent: Color, modifier: Modifier) {
    val specks = remember { List(36) { Triple(Math.random().toFloat(), Math.random().toFloat(), 0.4f + Math.random().toFloat()) } }
    // Its own long clock: each speck rises a whole number of screens per loop, so the loop never jumps.
    val drift = rememberInfiniteTransition(label = "specks").animateFloat(
        0f, 1f, infiniteRepeatable(tween(40_000, easing = androidx.compose.animation.core.LinearEasing)), label = "specksT"
    )
    androidx.compose.foundation.Canvas(modifier) {
        val phase = phaseOf()
        val t = drift.value
        specks.forEachIndexed { i, (x, y, s) ->
            val laps = if (s > 0.9f) 2 else 1
            val yy = ((y - t * laps) % 1f + 1f) % 1f
            val twinkle = 0.35f + 0.35f * kotlin.math.sin(phase * 2 + i).toFloat().coerceIn(-1f, 1f)
            drawCircle(
                color = (if (i % 3 == 0) accent else Color.White).copy(alpha = twinkle * 0.5f),
                radius = 1.2.dp.toPx() * s,
                center = androidx.compose.ui.geometry.Offset(x * size.width, yy * size.height)
            )
        }
    }
}

/** A tint over near-black, so the header glow follows the theme without washing out. */
private fun Color.compositeOverDark(): Color {
    val base = Color(0xFF0B0D16)
    val a = alpha
    return Color(red * a + base.red * (1 - a), green * a + base.green * (1 - a), blue * a + base.blue * (1 - a), 1f)
}

@Composable
private fun SaveSlot(
    game: Game,
    status: GameSyncStatus,
    icon: String?,
    /** Delay before sliding in (ms); -1 = already shown, no entry animation. */
    appearDelayMs: Int,
    selected: Boolean,
    /** How far it bobs right now (-1..1); read only while drawing. */
    bob: () -> Float,
    /** The picked one's slow turn, in degrees (only used with "3D turn" on); read only while drawing. */
    spin: () -> Float,
    /** Its icon is away (flying, or in the details window): the slot shows an empty socket. */
    hidden: Boolean,
    canFocus: Boolean = true,
    onIconPlaced: (androidx.compose.ui.geometry.Rect) -> Unit,
    modifier: Modifier,
    onFocus: () -> Unit,
    onOpen: () -> Unit,
    /** (Update 239, #112: this PS2 game's memory-card saves, when the PS2 browser style draws its slot; null: the vault's style.) */
    ps2: List<Ps2SaveRef>? = null
) {
    val lift by androidx.compose.animation.core.animateFloatAsState(if (selected) 1f else 0f, tween(220), label = "lift")
    val latestFocus by androidx.compose.runtime.rememberUpdatedState(onFocus)
    val latestOpen by androidx.compose.runtime.rememberUpdatedState(onOpen)
    // Two looks (Filters › Look): squares (the default) or upright pills with the save icon in the clear
    // top half and the sync state tinting the bottom half.
    val shape = RoundedCornerShape(50)
    val appear = remember { androidx.compose.animation.core.Animatable(if (appearDelayMs < 0) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (appear.value < 1f) {
            kotlinx.coroutines.delay(appearDelayMs.toLong())
            appear.animateTo(1f, tween(320, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
    val charge = stateColor(status.state)
    Column(
        modifier
            .graphicsLayer {
                alpha = appear.value
                translationY = (1f - appear.value) * 26.dp.toPx()
            }
            .onFocusChanged { if (it.isFocused) onFocus() }
            .onKeyEvent { e ->
                if (e.type == KeyEventType.KeyUp && (e.key == Key.ButtonA || e.key == Key.Enter || e.key == Key.DirectionCenter)) { onOpen(); true } else false
            }
            .focusable(enabled = canFocus)
            // The slot keeps its key across a re-sort (its index changes): always the latest callbacks.
            .pointerInput(Unit) { detectTapGestures(onTap = { latestFocus(); latestOpen() }) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Headroom inside the slot for the lift (10 dp), the bigger scale and the bob: focus scrolling
        // brings the whole slot into view, so the lifted capsule is never clipped by the grid's edge.
        Spacer(Modifier.height(22.dp))
        val turnOn = Features.saveTurn.state.value
        val vaultStyle = Features.saveVaultStyle.state.value
        // (Update 236, #42: this save's colours — its own, else its console's; none = the original look.)
        val look = SaveLookStore.look(game.stableKey, game.platform)
        if (ps2 != null) {
            // (Update 239, #112: the PS2 memory-card browser's look — the save's own icon, else a generic one marked so.)
            Ps2SaveTile(ps2, gameDisplayName(game.name), status.state, selected, lift, bob, hidden, onIconPlaced, game = game, logo = icon)
        } else if (vaultStyle == Features.SaveVaultStyle.SD_CARD || vaultStyle == Features.SaveVaultStyle.MEMORY_CARD || vaultStyle == Features.SaveVaultStyle.FLOPPY || vaultStyle == Features.SaveVaultStyle.CARD_3D) {
            StyledSaveCard(
                vaultStyle, icon, gameDisplayName(game.name), status.state, selected, lift, bob, hidden, onIconPlaced, platform = game.platform,
                spin = spin, look = look
            )
        } else if (vaultStyle == Features.SaveVaultStyle.CAPSULE) {
            CapsuleSaveCard(icon, gameDisplayName(game.name), status.state, selected, lift, bob, hidden, onIconPlaced, look, platform = game.platform)
        } else if (vaultStyle == Features.SaveVaultStyle.ICONS) {
            // (Update 285: the icon on its own — no card, no frame: lifted, bigger and lit when it's the one you're on.)
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .onGloballyPositioned { onIconPlaced(it.boundsInRoot()) }
                    .graphicsLayer {
                        cameraDistance = 12f * density
                        val b = bob()
                        translationY = -(3.dp.toPx() * b) - 10.dp.toPx() * lift
                        if (turnOn) rotationY = if (selected) kotlin.math.sin(Math.toRadians(spin().toDouble())).toFloat() * 28f * lift else b * 4f
                        val s = 1f + 0.14f * lift
                        scaleX = s; scaleY = s
                        alpha = if (hidden) 0.12f else 1f
                        flatTextFor3d() // (Update 294: drawn flat, then turned — Android 13's text cache)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (selected) Box(Modifier.fillMaxSize(0.9f).background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(ShelfTheme.accent.copy(alpha = 0.35f), Color.Transparent))))
                // (Update 330: with the PS2 browser style on, the logo / icon as a solid 3D badge that turns like a PS2 save icon.)
                // (Batch 523, owner: "a real Icons Only look": flat icons, nothing else - the turning 3D badge is the PS2 browser
                // look's now; a game with no icon / logo (or one that fails to load) shows its console's symbol, never a cover.)
                if (icon != null) coil.compose.SubcomposeAsyncImage(model = icon, contentDescription = game.name, contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(0.86f).clip(RoundedCornerShape(10.dp)),
                    error = { VaultIconFallback(game) })
                else VaultIconFallback(game)
                SyncBadge(status.state, 18.dp, Modifier.align(Alignment.TopEnd).padding(2.dp))
            }
        } else Box(
            // The square save icon, as it always was: idle it bobs, picked it lifts and grows (and,
            // with "3D turn", tilts while bobbing and turns slowly like a 3D save icon).
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .onGloballyPositioned { onIconPlaced(it.boundsInRoot()) }
                .graphicsLayer {
                    cameraDistance = 12f * density
                    val b = bob()
                    translationY = -(3.dp.toPx() * b) - 10.dp.toPx() * lift
                    if (turnOn) rotationY = if (selected) kotlin.math.sin(Math.toRadians(spin().toDouble())).toFloat() * 28f * lift else b * 4f
                    flatTextFor3d()
                    val s = 1f + 0.12f * lift
                    scaleX = s; scaleY = s
                    alpha = if (hidden) 0.12f else 1f
                }
                .clip(SquareIconShape)
                .background(Color.White.copy(alpha = 0.06f + 0.06f * lift))
                .border(1.dp + 1.5.dp * lift, if (selected) ShelfTheme.accent else Color.White.copy(alpha = 0.12f), SquareIconShape),
            contentAlignment = Alignment.Center
        ) {
            // (Batch 523: a cover that's missing or fails to load - a save whose game isn't on this device and wasn't found
            // yet - shows its console's symbol, not two letters.)
            if (icon != null) {
                coil.compose.SubcomposeAsyncImage(model = icon, contentDescription = game.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
                    error = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { VaultIconFallback(game) } })
            } else VaultIconFallback(game)
            SyncBadge(status.state, 18.dp, Modifier.align(Alignment.TopEnd).padding(4.dp))
        }
        // A soft shadow under the floating icon, smaller when it floats higher.
        Box(
            Modifier
                .padding(top = 4.dp)
                .width(46.dp * (1f - 0.25f * lift))
                // The bob narrows it while drawing only (no relayout per frame).
                .graphicsLayer { scaleX = (1f - 0.25f * lift - 0.06f * bob()) / (1f - 0.25f * lift).coerceAtLeast(0.1f) }
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.35f))
        )
        Spacer(Modifier.height(4.dp))
        Text(
            gameDisplayName(game.name), color = if (selected) ShelfTheme.accent else Color.White,
            fontSize = 11.sp, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = com.shelf.launcher.ui.fitMin(11.sp), maxFontSize = 11.sp), fontWeight = FontWeight.SemiBold, maxLines = 3, lineHeight = androidx.compose.ui.unit.TextUnit(1.182f, androidx.compose.ui.unit.TextUnitType.Em)
        )
    }
}

/**
 * (Update 236, #42: the capsule — one save as an upright pill, the icon in its clear top half and the sync state tinting
 * the bottom one — on its own, so Appearance… can show it too. [look]: its glass colour.)
 */
@Composable
internal fun CapsuleSaveCard(
    icon: String?,
    name: String,
    state: SyncState,
    selected: Boolean,
    lift: Float,
    bob: () -> Float,
    hidden: Boolean,
    onIconPlaced: (androidx.compose.ui.geometry.Rect) -> Unit,
    look: SaveLook? = null,
    /** Batch 523: the save's console, for its plate when there's no picture. */
    platform: String? = null
) {
    val shape = RoundedCornerShape(50)
    val charge = stateColor(state)
    val glass = look?.shell?.let { Color(it) }
    Box(
        Modifier
            .fillMaxWidth(0.82f)
            .aspectRatio(0.62f)
            .graphicsLayer {
                translationY = -(3.dp.toPx() * bob()) - 10.dp.toPx() * lift
                val s = 1f + 0.10f * lift
                scaleX = s; scaleY = s
                alpha = if (hidden) 0.25f else 1f
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    // (Update 236, #42: the glass in the save's shell colour; with none, clear as it was. The charge
                    // half below keeps showing the sync state.)
                    0f to (glass?.copy(alpha = 0.30f + 0.08f * lift) ?: Color.White.copy(alpha = 0.07f + 0.05f * lift)),
                    0.6f to (glass?.copy(alpha = 0.16f) ?: Color.White.copy(alpha = 0.04f)),
                    0.6f to charge.copy(alpha = 0.22f + 0.14f * lift),
                    1f to charge.copy(alpha = 0.42f + 0.2f * lift)
                )
            )
            .border(1.dp + 1.5.dp * lift, if (selected) ShelfTheme.accent else Color.White.copy(alpha = 0.16f), shape)
            // (Update 241, #44/#46: "SaveVault" and the cloud moulded into the charge half under the seam, in the colour that
            // half shows; only once it's drawn big enough to read — Inspect — never as noise in the grid.)
            .saveVaultMark(androidx.compose.ui.graphics.lerp(Color(0xFF0B0D16), charge, 0.3f).toArgb(), Engraving.Layout.HORIZONTAL, minWidth = 100.dp) { s ->
                markArea(s.width * 0.5f, s.height * 0.655f, s.width * 0.56f, s.height * 0.06f)
            },
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.fillMaxHeight(0.07f))
            // The icon's spot (measured for the flight into the details window).
            Box(
                Modifier
                    .fillMaxWidth(0.80f)
                    .aspectRatio(1f)
                    .onGloballyPositioned { onIconPlaced(it.boundsInRoot()) }
                    .graphicsLayer { alpha = if (hidden) 0f else 1f }
                    .clip(CapsuleIconShape)
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    AsyncImage(model = icon, contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    if (platform != null) VaultArtPlate(platform, name, Modifier.fillMaxSize(), showName = false)
                    else Text(
                        name.take(2).uppercase(),
                        color = Color.White.copy(alpha = 0.8f), fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            // The sync state in the charge half: its icon, not just a colour.
            SyncBadge(state, 16.dp + 2.dp * lift)
            Spacer(Modifier.fillMaxHeight(0.16f))
        }
        // The seam where the two halves of the capsule meet.
        Box(
            Modifier.fillMaxWidth().fillMaxHeight(0.6f).align(Alignment.TopCenter)
        ) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.22f)))
        }
        // Glass highlight down the left side.
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 5.dp)
                .width(4.dp)
                .fillMaxHeight(0.62f)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.10f + 0.08f * lift))
        )
    }
}

/** One save up close: its icon, the details, and a way into its sync window. */
@Composable
private fun SaveDetail(
    game: Game,
    st: GameSyncStatus,
    icon: String?,
    phase: () -> Float,
    /** What the capsule holds (null = only a Drive sync record). */
    capsule: com.shelf.launcher.data.SaveCapsules.Capsule?,
    hidden: Boolean,
    onHide: (Boolean) -> Unit,
    /** The flying icon has arrived: show it here and keep it turning. */
    landed: Boolean,
    /** Reports where the icon sits in this window (root px), for the flight to land on. */
    onIconSpot: (androidx.compose.ui.geometry.Rect) -> Unit,
    onOpenSave: () -> Unit,
    onBack: () -> Unit,
    /** (Update 487, K3: with the PS2 browser style, what the grid's slot draws — the PS2 saves / the logo.) */
    ps2: List<Ps2SaveRef>? = null,
    logo: String? = null
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(80); runCatching { focus.requestFocus() } }
    // (Update 236, #47: Appearance… — this save's object colour; its look read here, so the icon up close follows it live.)
    var showLook by remember { mutableStateOf(false) }
    // (Update 241, #49/#50: Inspect — this save's object up close from every side; only here, inside Save Vault.)
    var showInspect by remember { mutableStateOf(false) }
    val look = SaveLookStore.look(game.stableKey, game.platform)
    val context = LocalContext.current
    val fmt = remember { android.text.format.DateFormat.getLongDateFormat(context) }
    val time = remember { android.text.format.DateFormat.getTimeFormat(context) }
    val last = maxOf(st.lastSuccessAt, st.updatedAt)
    // After landing: one slow, endless turn (a full circle every 8 s) — picking up where the flight's turn
    // ended, facing front — the back showing the card's reverse side, never the cover mirrored.
    val turn = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(landed) {
        if (!landed) return@LaunchedEffect
        turn.snapTo(0f)
        while (true) {
            turn.animateTo(360f, tween(8000, easing = androidx.compose.animation.core.LinearEasing))
            turn.snapTo(0f)
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .pointerInput(Unit) { detectTapGestures { onBack() } },
        contentAlignment = Alignment.Center
    ) {
        // Update 151: on a small screen the window is wider, the icon smaller and the details scroll (they ran off the bottom).
        val compact = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 760
        Row(
            Modifier
                .fillMaxWidth(if (compact) 0.94f else 0.8f)
                .padding(vertical = if (compact) 8.dp else 0.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(ShelfTheme.accent.copy(alpha = 0.3f).compositeOverDark(), Color(0xFF0A0B12))))
                .border(1.dp, ShelfTheme.accent.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(if (compact) 14.dp else 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The icon's spot: measured for the flight; the icon appears here once it has landed.
            // (Update 274, Toni: a tap on the save's object opens Inspect too — it was only the chip below.)
            val canInspect = saveInspectable(game, capsule)
            Box(
                Modifier
                    .size(if (compact) 108.dp else 150.dp)
                    .onGloballyPositioned { onIconSpot(it.boundsInRoot()) }
                    .then(if (canInspect) Modifier.pointerInput(Unit) { detectTapGestures { showInspect = true } } else Modifier),
                contentAlignment = Alignment.Center
            ) {
                // A soft glow on the "floor" under it.
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .width(if (compact) 80.dp else 110.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ShelfTheme.accent.copy(alpha = if (landed) 0.25f else 0.1f))
                )
                if (landed && canInspect) Text(
                    "Tap to inspect", color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp, maxLines = 1,
                    modifier = Modifier.align(Alignment.BottomCenter).offset(y = 14.dp)
                )
                if (landed) {
                    SaveIconCard(
                        game, icon, { turn.value },
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { translationY = -6.dp.toPx() * kotlin.math.sin(phase()) },
                        look = look, state = st.state, ps2 = ps2, logo = logo
                    )
                }
            }
            Spacer(Modifier.width(if (compact) 14.dp else 24.dp))
            // (Update 488b, popup gate R26: the buttons sat at the end of the scrolling column — focusing "Save options" on open
            // scrolled the title's first lines out of the window on the Thor (k3s: "Compatible)" of "Pokemon Silver Version (GB
            // Compatible)"). The facts scroll in the room the buttons leave; the buttons stay whole under them.)
            Column(Modifier.weight(1f)) {
            val facts = rememberScrollState()
            Column(Modifier.weight(1f, fill = false).verticalScroll(facts)) {
                // (838, D695: a save with a lot in it is longer than the window: UP from the buttons, then DOWN / UP read it.)
                if (facts.maxValue in 1 until Int.MAX_VALUE) ScrollStop(facts)
                Text(gameDisplayName(game.name), color = Color.White, fontSize = if (compact) 18.sp else 22.sp, autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = com.shelf.launcher.ui.fitMin(if (compact) 18.sp else 22.sp), maxFontSize = if (compact) 18.sp else 22.sp), fontWeight = FontWeight.Bold, maxLines = 3)
                Text(com.shelf.launcher.data.ConsoleNames.display(game.platform), color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                Spacer(Modifier.height(12.dp))
                val lastSave = maxOf(last, capsule?.lastSaved ?: 0L)
                DetailRow("Last saved", if (lastSave > 0) "${fmt.format(java.util.Date(lastSave))}, ${time.format(java.util.Date(lastSave))} (${syncAgo(lastSave)})" else "Unknown")
                if (capsule != null && !capsule.playedHere) DetailRow("Origin", "Not played through Voltcap (imported or from another device)")
                if (st.lastSuccessAt > 0 || st.state != SyncState.PENDING) {
                DetailRow("Last move", when (st.lastDirection) {
                    SyncDirection.UPLOAD -> "This device → Google Drive"
                    SyncDirection.DOWNLOAD -> "Google Drive → this device"
                    SyncDirection.NONE -> "Nothing moved yet"
                } + (if (st.lastTransferAt > 0L) " (${syncAgo(st.lastTransferAt)})" else "")) // (Update 493, D292: the move's own time when recorded)
                com.shelf.launcher.data.syncLine(st)?.takeIf { it.at > 0L }?.let { DetailRow("Last sync", "${it.label} (${syncAgo(it.at)})") }
                if (st.fileCount > 0) DetailRow("Files", "${st.fileCount}")
                DetailRow("Status", when (st.state) {
                    SyncState.SYNCED -> "Safe on Google Drive"
                    SyncState.CONFLICT -> "Different on two devices — choose which to keep"
                    SyncState.UPLOADING -> "Uploading…"
                    SyncState.DOWNLOADING -> "Downloading…"
                    SyncState.NEEDS_SIGN_IN -> "Google wants you to sign in again"
                    SyncState.OFFLINE -> "Offline"
                    SyncState.ERROR -> st.message ?: "Last sync failed"
                    SyncState.PENDING -> "Waiting to sync"
                })
                }
                // The saves inside (all slots of every memory card for this game, in one capsule).
                val saves = capsule?.saves.orEmpty()
                if (saves.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "${saves.size} save${if (saves.size == 1) "" else "s"} inside", color = ShelfTheme.accent,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    saves.forEach { CapsuleSaveRow(it) }
                }
            }
                Spacer(Modifier.height(if (compact) 12.dp else 18.dp))
                // (Update 274, Toni: "buttons a bit down … centred".)
                ChipFlow(center = true) {
                    Box(Modifier.focusRequester(focus)) { Chip("Save options", accent = true, onClick = onOpenSave) }
                    // (Update 236, #47: the object's colour — not for the Classic squares, which have none.)
                    if (Features.saveVaultStyle.state.value != Features.SaveVaultStyle.CLASSIC && Features.saveVaultStyle.state.value != Features.SaveVaultStyle.ICONS) Chip("Appearance", accent = false) { showLook = true }
                    // (Update 241, #49/#50: the object (or a PS2 save's own 3D icon) in the Free Inspect viewer — only for a
                    // save shown as a 3D object; the Classic squares are flat icons.)
                    if (saveInspectable(game, capsule)) Chip("Inspect", accent = false) { showInspect = true }
                    // Hides the capsule only; the save files are never touched.
                    Chip(if (hidden) "Show in the vault" else "Hide from the vault", accent = false) { onHide(!hidden) }
                    Chip("Back", accent = false, onClick = onBack)
                }
            }
        }
    }
    if (showLook) SaveLookDialog(game, icon, st.state) { showLook = false }
    if (showInspect) SaveInspectDialog(game, icon, st.state, capsule) { showInspect = false }
}

/**
 * The save icon as a card: square (or the pill's icon window), the cover on the front. With "3D turn"
 * on it turns [angle] degrees about its upright axis (the back: the same cover darkened, with the
 * memory-card mark, never mirrored); off, it stays upright and [angle] only sweeps a light across it.
 */
/** Update 487 (K3): what a save is drawn as — in the grid, in flight and up close alike (pure; Batch487Test). */
internal enum class SaveObjectKind { PS2_BROWSER, CARD_3D, DRAWN, CAPSULE, ICON }

/**
 * Batch 523: whether a save is drawn as the PS2 memory-card browser draws it, and how — true: a PS2 save with its own icon
 * (Ps2SaveTile with its memory-card saves); false: drawn by the browser too, but as its logo badge (no PS2 saves to read);
 * null: the vault's own look. PS2 browser look: every save. Icons only: a PS2 save (its own icon IS its icon). The card
 * looks: the "PS2 browser style" switch, as before (update 343: every save then). Pure.
 */
internal fun ps2BrowserFor(style: Features.SaveVaultStyle, switchOn: Boolean, platform: String?): Boolean? {
    val isPs2 = com.shelf.launcher.data.Ps2BrowserStyle.isPs2(platform)
    return when {
        style == Features.SaveVaultStyle.PS2 -> isPs2
        style == Features.SaveVaultStyle.ICONS -> if (isPs2) true else null
        switchOn -> if (isPs2) true else null
        else -> null
    }
}

internal fun saveObjectKind(ps2Browser: Boolean, style: Features.SaveVaultStyle, has3dCard: Boolean): SaveObjectKind = when {
    ps2Browser -> SaveObjectKind.PS2_BROWSER
    style == Features.SaveVaultStyle.CARD_3D -> if (has3dCard) SaveObjectKind.CARD_3D else SaveObjectKind.DRAWN
    style == Features.SaveVaultStyle.MEMORY_CARD || style == Features.SaveVaultStyle.SD_CARD || style == Features.SaveVaultStyle.FLOPPY -> SaveObjectKind.DRAWN
    style == Features.SaveVaultStyle.CAPSULE -> SaveObjectKind.CAPSULE
    else -> SaveObjectKind.ICON
}

@Composable
internal fun SaveIconCard(
    game: Game, icon: String?, angle: () -> Float, modifier: Modifier = Modifier,
    /** (Update 236, #42/#43: the save's colours — its rim and back, the 3D card's shell / badge; null: the original.) */
    look: SaveLook? = null,
    /** (Update 487: its sync state, for the drawn cards' badge.) */
    state: SyncState = SyncState.PENDING,
    /** (Update 487, K3: the PS2 browser style's slot — its PS2 saves, or for any other game its logo.) */
    ps2: List<Ps2SaveRef>? = null,
    logo: String? = null
) {
    val turnOn = Features.saveTurn.state.value
    // Update 487 (K3, owner: "a physical save-card look shows a plain cover in the grid, a memory card once opened"): the
    // save up close (and in flight) is the same object the grid draws — saveObjectKind, one rule for both. The PS2 browser
    // style draws every save as the PS2 browser does in the grid (the icon / logo), so it does up close too; the drawn
    // cards (memory card, SD card, floppy, capsule) are drawn up close as well (they showed the plain cover there).
    val vaultStyle = Features.saveVaultStyle.state.value
    val kind = saveObjectKind(ps2BrowserFor(vaultStyle, com.shelf.launcher.data.Ps2BrowserStyle.on.value, game.platform) != null, vaultStyle, Models3D.saveCardIdFor(look) != null)
    if (kind == SaveObjectKind.PS2_BROWSER && ps2 != null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Ps2SaveTile(ps2, gameDisplayName(game.name), state, false, 0f, { 0f }, false, {}, game = game, logo = logo)
        }
        return
    }
    if (kind == SaveObjectKind.DRAWN || kind == SaveObjectKind.CAPSULE) {
        Box(modifier, contentAlignment = Alignment.Center) {
            if (kind == SaveObjectKind.CAPSULE) CapsuleSaveCard(icon, gameDisplayName(game.name), state, false, 0f, { 0f }, false, {}, look, platform = game.platform)
            else StyledSaveCard(vaultStyle, icon, gameDisplayName(game.name), state, false, 0f, { 0f }, false, {}, platform = game.platform, look = look)
        }
        return
    }
    // Update 141: with the 3D card style, the whole 3D card turns (it used to be its picture turning on its own).
    val card = if (kind == SaveObjectKind.CARD_3D) Models3D.saveCardIdFor(look) else null
    if (card != null) {
        if (turnOn) SwayingModel(card, icon, gameDisplayName(game.name), game.platform, angle, modifier, shell = look?.shell, badge = look?.trim)
        else Model3DArt(card, icon, 0f, modifier, name = gameDisplayName(game.name), alwaysName = true, platform = game.platform, shellOverride = look?.shell, badgeOverride = look?.trim)
        return
    }
    val shape = saveIconShape()
    val latestAngle by androidx.compose.runtime.rememberUpdatedState(angle)
    fun norm(): Float = ((latestAngle() % 360f) + 360f) % 360f
    // The angle is read while drawing; only crossing to the back side recomposes (it used to be every frame).
    val latestTurnOn by androidx.compose.runtime.rememberUpdatedState(turnOn)
    val back by remember { androidx.compose.runtime.derivedStateOf { latestTurnOn && norm().let { it > 90f && it < 270f } } }
    Box(
        modifier
            .graphicsLayer {
                if (turnOn) { cameraDistance = 14f * density; rotationY = norm() }
                flatTextFor3d()
            }
            .clip(shape)
            .background(Color.White.copy(alpha = 0.08f))
            // (Update 236, #43: its rim in the save's colour, else a plain light rim — never the theme's accent.)
            .border(1.5.dp, (look?.shell?.let { Color(it) } ?: Color.White).copy(alpha = if (back) 0.9f else if (look?.shell != null) 0.6f else 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        // Undo the mirror on the back side, so the picture reads the right way round.
        Box(Modifier.fillMaxSize().graphicsLayer { scaleX = if (back) -1f else 1f }, contentAlignment = Alignment.Center) {
            if (icon != null) AsyncImage(model = icon, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else VaultArtPlate(game.platform, game.name, Modifier.fillMaxSize(), nameSize = 16.sp)
            if (back) {
                Box(
                    Modifier
                        .matchParentSize()
                        // (Update 236, #43: the back in the save's colour, else neutral grey — it was the theme's accent.)
                        .background(Brush.linearGradient(listOf((look?.shell?.let { Color(it) } ?: Color.White).copy(alpha = if (look?.shell != null) 0.6f else 0.4f).compositeOverDark().copy(alpha = 0.82f), Color(0xD90A0B12)))),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        androidx.compose.material.icons.Icons.Filled.SdCard, null,
                        tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.fillMaxSize(0.38f)
                    )
                }
            }
        }
        // A light sweep across the face as it turns (drawn from the angle at draw time).
        Box(Modifier.matchParentSize().drawWithContent {
            val sheen = kotlin.math.abs(kotlin.math.sin(Math.toRadians(norm().toDouble()))).toFloat()
            drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.16f * sheen), Color.Transparent)))
        })
    }
}

private val SquareIconShape = RoundedCornerShape(16.dp)

@Composable
private fun saveIconShape(): androidx.compose.ui.graphics.Shape = when (Features.saveVaultStyle.state.value) {
    Features.SaveVaultStyle.CAPSULE -> CapsuleIconShape
    Features.SaveVaultStyle.CLASSIC, Features.SaveVaultStyle.ICONS, Features.SaveVaultStyle.PS2 -> SquareIconShape
    else -> RoundedCornerShape(6.dp)
}

/** The icon window of a capsule: round on top like the capsule's cap, gently rounded below. */
private val CapsuleIconShape = RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomStartPercent = 18, bottomEndPercent = 18)

/**
 * The icon on its way between its slot ([from]) and the details window ([to]): [p] 0 = in the slot,
 * 1 = landed. It rises in an arc, grows to its new size and turns one full circle, so it arrives
 * facing front - exactly how the details window then carries on turning it.
 */
private fun detailOrNull(entries: List<Pair<Game, GameSyncStatus>>, key: String?): Game? =
    // Null when the save left the list (update 91: it used to take the first save, or crash on an empty list).
    entries.firstOrNull { it.first.stableKey == key }?.first

/**
 * The capsule cracking open where it sits, before its save comes out: it shivers, light leaks along the seam and
 * a burst grows behind it, then the two halves twist apart (the glass top up and to the left, the charge half
 * down and to the right) and fade, leaving the save icon free to fly. [p] runs 0..1 (read while drawing).
 */
@Composable
private fun CapsuleCrack(
    iconRect: androidx.compose.ui.geometry.Rect,
    host: androidx.compose.ui.geometry.Offset,
    p: () -> Float,
    /** (Update 236, #43: the glass half's colour and the burst's — was the theme's accent.) */
    glass: Color,
    /** (Update 236, #43: the charge half's colour: the sync state's.) */
    charge: Color,
    icon: String?,
    modifier: Modifier
) {
    // The whole capsule around the icon's spot (the icon sits 80 % wide, near the top, of a 0.62 pill).
    val cw = iconRect.width / 0.80f
    val ch = cw / 0.62f
    val left = iconRect.center.x - cw / 2f - host.x
    val top = iconRect.top - ch * 0.07f - host.y
    val seamY = top + ch * 0.6f
    Box(modifier) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val t = p()
            val shake = if (t < 0.35f) kotlin.math.sin(t * 90f) * (1f - t / 0.35f) * 3.dp.toPx() * (t / 0.35f + 0.3f) else 0f
            val open = ((t - 0.4f) / 0.6f).coerceIn(0f, 1f)
            val ease = 1f - (1f - open) * (1f - open)
            val cx = left + cw / 2f
            // The burst behind: grows with the leak, fades as the halves leave.
            val leak = ((t - 0.15f) / 0.35f).coerceIn(0f, 1f)
            val burstA = leak * (1f - open * 0.85f)
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.75f * burstA), glass.copy(alpha = 0.45f * burstA), Color.Transparent), Offset(cx, seamY), cw * (0.6f + 1.6f * leak)), cw * (0.6f + 1.6f * leak), Offset(cx, seamY))
            // Rays fanning out of the seam.
            if (leak > 0f && open < 1f) {
                for (k in 0 until 9) {
                    val ang = Math.toRadians((k * 40.0) + t * 60.0)
                    val len = cw * (0.4f + 0.9f * leak)
                    drawLine(glass.copy(alpha = 0.35f * burstA), Offset(cx, seamY), Offset(cx + (kotlin.math.cos(ang) * len).toFloat(), seamY + (kotlin.math.sin(ang) * len * 0.6f).toFloat()), 2.dp.toPx())
                }
            }
            val r = androidx.compose.ui.geometry.CornerRadius(cw / 2f)
            val fade = 1f - (open - 0.6f).coerceAtLeast(0f) / 0.4f
            // Top half (glass): rises and tips left.
            withTransform({
                translate(shake - cw * 0.25f * ease, -ch * 0.35f * ease)
                rotate(-28f * ease, Offset(cx, seamY))
            }) {
                clipRect(left - cw, top - ch, left + cw * 2f, seamY) {
                    drawRoundRect(Brush.verticalGradient(listOf(glass.copy(alpha = 0.32f * fade), glass.copy(alpha = 0.12f * fade)), top, seamY), Offset(left, top), Size(cw, ch), r)
                    drawRoundRect(Color.White.copy(alpha = 0.55f * fade), Offset(left, top), Size(cw, ch), r, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                }
            }
            // Bottom half (the charge colour): drops and tips right.
            withTransform({
                translate(shake + cw * 0.22f * ease, ch * 0.3f * ease)
                rotate(24f * ease, Offset(cx, seamY))
            }) {
                clipRect(left - cw, seamY, left + cw * 2f, top + ch * 2f) {
                    drawRoundRect(Brush.verticalGradient(listOf(charge.copy(alpha = 0.75f * fade), charge.copy(alpha = 0.45f * fade)), seamY, top + ch), Offset(left, top), Size(cw, ch), r)
                    drawRoundRect(Color.White.copy(alpha = 0.35f * fade), Offset(left, top), Size(cw, ch), r, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                }
            }
            // The seam glowing as it splits.
            drawLine(Color.White.copy(alpha = (leak * (1f - open)).coerceIn(0f, 1f)), Offset(left + cw * 0.08f + shake, seamY), Offset(left + cw * 0.92f + shake, seamY), (1.5f + 3f * leak).dp.toPx())
        }
        // The save itself, in its place inside the capsule until the flight takes it from there.
        val density = androidx.compose.ui.platform.LocalDensity.current
        if (icon != null) AsyncImage(
            icon, null, contentScale = ContentScale.Crop,
            modifier = Modifier
                .graphicsLayer {
                    translationX = iconRect.left - host.x
                    translationY = iconRect.top - host.y
                }
                .size(with(density) { iconRect.width.toDp() }, with(density) { iconRect.height.toDp() })
                .clip(RoundedCornerShape(8.dp))
        )
    }
}

@Composable
private fun FlyingSaveIcon(
    game: Game,
    icon: String?,
    from: androidx.compose.ui.geometry.Rect,
    to: androidx.compose.ui.geometry.Rect,
    host: androidx.compose.ui.geometry.Offset,
    p: Float,
    outbound: Boolean,
    state: SyncState = SyncState.PENDING,
    ps2: List<Ps2SaveRef>? = null,
    logo: String? = null
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val w = to.width.coerceAtLeast(1f)
    val sizeDp = with(density) { w.toDp() }
    val cx = from.center.x + (to.center.x - from.center.x) * p - host.x
    // The arc: up and over, highest halfway.
    val cy = from.center.y + (to.center.y - from.center.y) * p - host.y - kotlin.math.sin(Math.PI * p).toFloat() * w * 0.55f
    val scale = (from.width / w) + (1f - from.width / w) * p
    // With "3D turn": one turn forwards out, one turn back the other way, ending square in the slot.
    // Without: upright all the way, the angle only sweeps a light across the face.
    val angle = if (outbound) 360f * p else -360f * (1f - p)
    val flightShape = saveIconShape()
    val square = ps2 == null && (Features.saveVaultStyle.state.value == Features.SaveVaultStyle.CLASSIC || (Features.saveVaultStyle.state.value == Features.SaveVaultStyle.CARD_3D && Models3D.saveCardId() == null))
    // (Update 236, #42: in the save's colours on the way too.)
    val look = SaveLookStore.look(game.stableKey, game.platform)
    SaveIconCard(
        game, icon, { angle },
        Modifier
            .size(sizeDp)
            .graphicsLayer {
                translationX = cx - w / 2f
                translationY = cy - w / 2f
                scaleX = scale; scaleY = scale
                // (Update 209: no shadow under a 3D card — the shadow is the square's, not the card's: a dark square flew
                // with it and stood behind it in the details window.)
                // (838, D695: nor under any other that isn't square itself.)
                shadowElevation = if (!square) 0f else 18.dp.toPx() * kotlin.math.sin(Math.PI * p).toFloat()
                shape = flightShape
            },
        look = look, state = state, ps2 = ps2, logo = logo
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, modifier = Modifier.width(84.dp))
        Text(value, color = Color.White, fontSize = 13.sp)
    }
}

@Composable
private fun stateColor(state: SyncState): Color = when (state) {
    SyncState.SYNCED -> Color(0xFF6FD08C)
    SyncState.CONFLICT, SyncState.ERROR, SyncState.NEEDS_SIGN_IN -> Color(0xFFE8A33D)
    SyncState.UPLOADING, SyncState.DOWNLOADING -> ShelfTheme.accent
    else -> Color.White.copy(alpha = 0.4f)
}

/** One save inside a capsule: its own title, where it lives, when. */
@Composable
private fun CapsuleSaveRow(item: com.shelf.launcher.data.SaveCapsules.SaveItem) {
    val context = LocalContext.current
    val fmt = remember { android.text.format.DateFormat.getMediumDateFormat(context) }
    // (Update 274: 46 dp — the name and "where" lines ran into the next row at the handheld's font size, Flip 2.)
    Row(Modifier.fillMaxWidth().height(46.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(
                if (item.kind == com.shelf.launcher.data.SaveCapsules.Kind.MEMORY_CARD) ShelfTheme.accent else Color.White.copy(alpha = 0.5f)
            )
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            // (Update 151: one line each: two of each never fit the 38 dp row and were cut through. 678g, rule 11: a long one slides.)
            FullText(item.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, reserve = false)
            FullText(item.where, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, reserve = false)
        }
        if (item.modified > 0) Text(fmt.format(java.util.Date(item.modified)), color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1, modifier = Modifier.padding(start = 6.dp)) // (Update 151: one line)
    }
}

/** Save Vault switches: which kinds of saves show, and the look. Changing them never touches a save. */
@Composable
private fun CapsuleFilters(
    options: com.shelf.launcher.data.SaveCapsules.Options,
    hiddenCount: Int,
    unnamedCount: Int,
    showHidden: Boolean,
    onShowHidden: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onChange: ((com.shelf.launcher.data.SaveCapsules.Options) -> com.shelf.launcher.data.SaveCapsules.Options) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().horizontalScrollCompat(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Chip("Memory cards", accent = options.memoryCards) { onChange { it.copy(memoryCards = !it.memoryCards) } }
        Chip("External / imported", accent = options.external && !options.onlyPlayedHere) { onChange { it.copy(external = !it.external) } }
        Chip("Only played in Voltcap", accent = options.onlyPlayedHere) { onChange { it.copy(onlyPlayedHere = !it.onlyPlayedHere) } }
        Chip(if (showHidden) "Hidden ($hiddenCount) ✓" else "Hidden ($hiddenCount)", accent = showHidden) { onShowHidden(!showHidden) }
        // 0.6.18: saves that don't say which game they are — off by default.
        if (unnamedCount > 0) Chip("Saves without a game name ($unnamedCount)", accent = options.unnamed) { onChange { it.copy(unnamed = !it.unnamed) } }
    }
    if (unnamedCount > 0 && !options.unnamed) {
        Spacer(Modifier.height(6.dp))
        MutedNote(
            "$unnamedCount save${if (unnamedCount == 1) "" else "s"} that don't say which game they are (\"Unassigned 3DS save\", a number, a code) " +
                "aren't on the wall. They're kept and still sync; turn on \"Saves without a game name\" to see them."
        )
    }
    // The look, filter and background (the same settings as Settings › Appearance › Save Vault), and
    // what the sync badges mean.
    // Google Drive: what's connected, when it last synced, and the switch for syncing around games.
    Spacer(Modifier.height(8.dp))
    SaveVaultSyncRow(onSyncNow)
    Spacer(Modifier.height(8.dp))
    SaveVaultSettings(onDark = true)
    Spacer(Modifier.height(6.dp))
    SyncLegend()
}


/** Save Vault's Google Drive row: state, last sync, "Sync now" and "sync around games". */
@Composable
private fun SaveVaultSyncRow(onSyncNow: () -> Unit) {
    val context = LocalContext.current
    val cloud by com.shelf.launcher.data.CloudSync.state.collectAsState()
    val st = cloud.settings
    Text("Sync", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    // Update 144: not connected is a note, not a button that did nothing when pressed.
    // (Light text like the rest of this dark panel; MutedNote follows the theme and can be dark.)
    if (!st.connected) Text("Google Drive isn't connected (Settings › Sync).", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, lineHeight = 16.sp)
    ChipFlow {
        if (st.connected) {
            Chip(if (cloud.running) (cloud.progress ?: "Syncing…") else "Sync now", accent = cloud.running, onClick = onSyncNow)
            Chip(if (st.syncAroundGames) "✓ Sync around games" else "Sync around games", accent = st.syncAroundGames) {
                com.shelf.launcher.data.CloudSync.updateSettings(context) { it.copy(syncAroundGames = !it.syncAroundGames) }
            }
            Chip(if (st.syncSaves) "✓ Sync saves" else "Sync saves", accent = st.syncSaves) {
                com.shelf.launcher.data.CloudSync.updateSettings(context) { it.copy(syncSaves = !it.syncSaves) }
            }
        }
    }
    if (st.connected && st.lastSyncAt > 0) {
        val ago = android.text.format.DateUtils.getRelativeTimeSpanString(st.lastSyncAt, System.currentTimeMillis(), android.text.format.DateUtils.MINUTE_IN_MILLIS)
        FullText("Last sync $ago" + (st.lastResult?.let { " · $it" } ?: ""), color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, maxLines = 2, reserve = false)
    }
}

@Composable
private fun Modifier.horizontalScrollCompat(): Modifier =
    this.then(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()))

@Composable
private fun SaveInfoBar(game: Game, st: GameSyncStatus, capsule: com.shelf.launcher.data.SaveCapsules.Capsule?) {
    val context = LocalContext.current
    val fmt = remember { android.text.format.DateFormat.getMediumDateFormat(context) }
    val time = remember { android.text.format.DateFormat.getTimeFormat(context) }
    // (Update 493, D292: the time and words come from what was recorded — a check that moved nothing no longer reads
    // Fetched-from-Drive.)
    val line = com.shelf.launcher.data.syncLine(st)
    val last = line?.at?.takeIf { it > 0L } ?: (capsule?.lastSaved ?: st.updatedAt)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            // (Update 499: with a dark layout family the info bar is that layout's own panel.)
            .background(if (LocalVaultFamily.current) ShelfTheme.colors.surface.copy(alpha = 0.86f) else Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            // (Update 678g, rule 11: the info bar's name, state line, date and label are shown whole.)
            FullText(gameDisplayName(game.name), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
            FullText(
                com.shelf.launcher.data.ConsoleNames.display(game.platform) + " · " +
                    (capsule?.saves?.size?.takeIf { it > 0 }?.let { n -> "$n save${if (n == 1) "" else "s"} · " } ?: "") + vaultWhere(st, capsule),
                color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 2, reserve = false
            )
        }
        // Update 151: kept to one line each and narrow enough to leave the game's name room on a small screen.
        Column(Modifier.padding(start = 10.dp).widthIn(max = 200.dp), horizontalAlignment = Alignment.End) {
            FullText(
                if (last > 0) "${fmt.format(java.util.Date(last))} ${time.format(java.util.Date(last))}" else "Never",
                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, reserve = false
            )
            FullText(
                line?.label ?: "Last saved",
                color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, reserve = false
            )
        }
    }
}

/**
 * "Browse saves" as its own button: a memory-card icon in the accent colour that breathes gently
 * and catches a light sweep every few seconds, so it stands out from the plain chips around it.
 * [compact] drops the label (icon only).
 */
@Composable
internal fun BrowseSavesButton(onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val accent = ShelfTheme.accent
    val idle = rememberInfiniteTransition(label = "browseSaves")
    val pulse by idle.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(1800, easing = androidx.compose.animation.core.FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    // Shine: crosses once, then rests (most of the 3.6 s cycle is the rest).
    val shine by idle.animateFloat(
        -0.6f, 2.4f,
        infiniteRepeatable(tween(3600, easing = androidx.compose.animation.core.LinearEasing)),
        label = "shine"
    )
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    val sounds = LocalUiSounds.current
    Row(
        modifier
            .graphicsLayer { val s = 1f + 0.035f * pulse + (if (focused) 0.05f else 0f); scaleX = s; scaleY = s }
            .clip(shape)
            .background(
                Brush.horizontalGradient(listOf(accent.copy(alpha = 0.95f), accent.copy(alpha = 0.72f)))
            )
            // A steady rim: reading the pulse here recomposed the button every frame (the pulse lives in the scale).
            .border(if (focused) 2.dp else 1.dp, Color.White.copy(alpha = if (focused) 0.9f else 0.45f), shape)
            .drawWithContent {
                drawContent()
                // The light sweep: a soft diagonal band moving left to right.
                val x = size.width * shine
                drawRect(
                    Brush.linearGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.32f), Color.Transparent),
                        start = androidx.compose.ui.geometry.Offset(x - size.height, 0f),
                        end = androidx.compose.ui.geometry.Offset(x + size.height * 0.6f, size.height)
                    )
                )
            }
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { e ->
                if (e.type == KeyEventType.KeyUp && (e.key == Key.ButtonA || e.key == Key.Enter || e.key == Key.DirectionCenter)) {
                    sounds?.play(UiSound.OPEN); onClick(); true
                } else false
            }
            .focusable()
            .pointerInput(Unit) { detectTapGestures { sounds?.play(UiSound.OPEN); onClick() } }
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            androidx.compose.material.icons.Icons.Filled.SdCard, contentDescription = "Browse saves",
            tint = onAccentColor(), modifier = Modifier.size(18.dp)
        )
        if (!compact) {
            Spacer(Modifier.width(8.dp))
            FullText("Browse saves", color = onAccentColor(), fontSize = 13.sp, fontWeight = FontWeight.Bold, reserve = false)
        }
    }
}


/**
 * Update 499: the Save Vault's own colours. It is always a dark scene (update 151: light writing whatever the theme). With a
 * dark layout colour family its panels / buttons / writing are that family's ([ChannelWindowTokens] — Arctic slate, Cinema
 * black, a dark Channel palette, already contrast-checked); a light family (Channel Pale…) keeps the vault's dark panels.
 */
internal fun vaultFamilyColors(base: com.shelf.launcher.ui.theme.ShelfColors, family: ChannelWindowTokens?): com.shelf.launcher.ui.theme.ShelfColors {
    if (family != null && !family.light) return family.colors
    return if (base.textPrimary.luminance() < 0.5f) base.copy(textPrimary = Color.White, textMuted = Color.White.copy(alpha = 0.62f),
        surface = base.onDarkGround().surface, surfaceRaised = base.onDarkGround().surfaceRaised, // (884: the "?" was a pale button)
        accent = base.onDarkGround().accent) else base // (884, D863: the light theme's deep accent as writing on the dark vault)
}

/** Update 499: the bottom of the vault's background gradient — the family's own darkest panel, else the vault's near-black. */
internal fun vaultFloor(family: ChannelWindowTokens?): Color =
    if (family != null && !family.light) androidx.compose.ui.graphics.lerp(family.colors.background, Color.Black, 0.35f) else Color(0xFF05060B)

/** Update 499: the vault is drawn in a dark layout family's colours ([vaultFamilyColors]). */
internal val LocalVaultFamily = androidx.compose.runtime.staticCompositionLocalOf { false }

/**
 * Batch 523 (owner: "no ugly blank placeholder - a fallback that looks intentionally designed"): a save whose game has no
 * picture anywhere (not here, none recorded by another device, none found by name) wears its console's plate — a restrained
 * gradient in the console's colour (the same tones as Smart App Artwork), the console's own symbol in white and, where
 * there's room, the game's name in whole words. Never a blank label, never two letters.
 */
@Composable
internal fun VaultArtPlate(platform: String, name: String, modifier: Modifier = Modifier, showName: Boolean = true, nameSize: androidx.compose.ui.unit.TextUnit = 10.sp) {
    if (TestHooks.vaultBefore) {
        // (QA before / after only: the old two letters on a blank label.)
        Box(modifier, contentAlignment = Alignment.Center) { Text(gameDisplayName(name).take(2).uppercase(), color = Color.White.copy(alpha = 0.8f), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        return
    }
    val tones = remember(platform) { appArtTones(consoleColor(platform).toArgb()) }
    val sym = remember(platform) { BadgeLogos.symbol(platform) }
    Box(
        modifier.background(Brush.linearGradient(listOf(Color(tones.first), Color(tones.second))))
            .background(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent))),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
            val wide = maxWidth > maxHeight * 1.4f
            val named = showName && maxHeight >= 40.dp && maxWidth >= 48.dp
            val mark: @Composable (Modifier) -> Unit = { m ->
                if (sym != null) AsyncImage(sym.first, platform, m, contentScale = ContentScale.Fit,
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White.copy(alpha = 0.85f)))
                // (No symbol in the set: the console's short key - "PSP" - in whole words, never "PlayStati" cut by the label.)
                else Box(m, contentAlignment = Alignment.Center) {
                    WholeWordsText(if (platform.length <= 6) platform.uppercase() else com.shelf.launcher.data.ConsoleNames.label(platform),
                        Color.White.copy(alpha = 0.85f), 14.sp, Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            if (!named) mark(Modifier.fillMaxSize(0.62f))
            else if (wide) Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                mark(Modifier.fillMaxHeight(0.62f).aspectRatio(1f))
                Spacer(Modifier.width(6.dp))
                WholeWordsText(gameDisplayName(name), Color.White, nameSize, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            } else Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                mark(Modifier.fillMaxWidth(0.5f).weight(1f, fill = false).aspectRatio(1f))
                Spacer(Modifier.height(4.dp))
                WholeWordsText(gameDisplayName(name), Color.White, nameSize, Modifier.fillMaxWidth(), fontWeight = FontWeight.SemiBold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

/** (Batch 523) A save with no icon in the icon looks: its console's plate as a rounded tile (no name: it's under the slot). */
@Composable
internal fun VaultIconFallback(game: Game) {
    VaultArtPlate(game.platform, game.name, Modifier.fillMaxSize(0.86f).clip(RoundedCornerShape(14.dp)), showName = false)
}
