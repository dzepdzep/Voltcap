package com.shelf.launcher.ui

import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.shelf.launcher.data.plain
import com.shelf.launcher.data.Romm
import com.shelf.launcher.data.RommCredentialsStore
import com.shelf.launcher.data.RommPlatform
import com.shelf.launcher.data.RommRom
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Opens the RomM browser from anywhere (Settings › Accounts › RomM, the R1 menu). The home screen shows it. */
object RommUi {
    var showing by mutableStateOf(false)
}

/**
 * RomM (update 93): your RomM server's library — consoles across the top, their games as covers, a search. A tap on a
 * game downloads it into its console's ROM folder ([Romm.download]); games already on the handheld say so. Downloads
 * keep going after this closes; when they finish the library is scanned again ([onAdded]).
 */
@Composable
fun RommBrowser(onDismiss: () -> Unit, onAdded: () -> Unit, given: com.shelf.launcher.data.RommCredentials? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val creds = remember { given ?: RommCredentialsStore(context).load() }
    var platforms by remember { mutableStateOf<List<RommPlatform>?>(null) }
    var picked by remember { mutableStateOf<RommPlatform?>(null) }
    var search by remember { mutableStateOf("") }
    val games = remember { mutableStateListOf<RommRom>() }
    var total by remember { mutableStateOf(0) }
    /** How far the server's list has been read, and how often a page had to be asked for again (offline for a moment). */
    var asked by remember { mutableStateOf(0) }
    var retries by remember { mutableStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var askFor by remember { mutableStateOf<RommRom?>(null) }
    var rev by remember { mutableStateOf(0) }
    val progress by Romm.progress.collectAsState()
    val message by Romm.message.collectAsState()

    LaunchedEffect(creds) {
        if (creds == null) return@LaunchedEffect
        runCatching { Romm.platforms(creds) }
            .onSuccess { platforms = it; if (picked == null) picked = it.firstOrNull() }
            .onFailure { error = "Couldn't reach RomM: " + it.plain() }
    }
    // Update 144: which load is the current one. A new console or search always starts a fresh load (it used to be
    // dropped while an older page was still loading, so the old console's games stayed); older results are thrown away.
    var gen by remember { mutableStateOf(0) }
    // A page of the console's games (again when the search changes, after a short pause).
    suspend fun loadMore(reset: Boolean) {
        val c = creds ?: return
        val p = picked ?: return
        if (!reset && loading) return
        val my = if (reset) ++gen else gen
        loading = true
        try {
            val page = Romm.roms(c, p.id, search, if (reset) 0 else asked)
            if (my == gen) {
                if (reset) games.clear()
                // (838, D674: a game already in the list - the server's list changed between two pages - ended Voltcap: two tiles, one key.)
                val here = games.mapTo(HashSet()) { it.id }
                val new = page.items.filter { here.add(it.id) }
                games.addAll(new)
                // (852: a server that answers every page with the same games has no more of them.)
                total = if (new.isEmpty() && !reset) asked + page.items.size else page.total
                // How far the server's list has been read (not games.size: one that came twice would be asked for for ever).
                asked = if (page.items.isEmpty()) total else (if (reset) 0 else asked) + page.items.size
                error = null
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            if (my == gen) {
                error = "Couldn't load the games: " + e.plain()
                if (!reset) { loading = false; delay(5_000); retries++ }
            }
        } finally { if (my == gen) loading = false }
    }
    LaunchedEffect(picked, search) {
        delay(if (search.isBlank()) 0 else 450)
        loadMore(reset = true)
    }
    // Downloads: progress, and moving finished ones into the ROM folder.
    LaunchedEffect(Unit) {
        while (true) {
            val added = withContext(Dispatchers.IO) { runCatching { Romm.poll(context) }.getOrDefault(0) }
            if (added > 0) { onAdded(); rev++ }
            delay(1500)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ImmersiveDialogWindow()
        // (902: L1 / R1 the console before / after, L2 / R2 a big step)
        val consoles = platforms.orEmpty()
        fun show(p: RommPlatform) { if (p != picked) { picked = p; games.clear(); total = 0; asked = 0; loading = true } }
        Box(Modifier.fillMaxSize().background(ShelfTheme.background)
            .tabKeys(consoles.size, consoles.indexOf(picked)) { show(consoles[it]) }.jumpKeys()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("RomM", color = ShelfTheme.colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    picked?.let { FullText("${it.name} · ${gamesCount(total)}", color = ShelfTheme.textMuted, fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(1f)) }
                        ?: Spacer(Modifier.weight(1f))
                    Chip("Close", accent = false) { onDismiss() }
                }
                Spacer(Modifier.height(8.dp))
                // Update 144: if / else instead of an early return out of the Column (that crashes this Compose compiler).
                if (creds == null) {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { EmptyState("RomM isn't set up yet. It needs your server's address and a Client API token.", icon = androidx.compose.material.icons.Icons.Filled.CloudOff) {
                        SettingsGoChip("Set up RomM", "Accounts", "RomM (download games from your RomM server)", Modifier.initialFocus(), onDismiss)
                    } }
                } else {
                    (message ?: error)?.let {
                        Text(it, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0x33E0A030)).padding(10.dp))
                        Spacer(Modifier.height(6.dp))
                    }
                    platforms?.let { list ->
                        // (838, D673: one strip that scrolls - every console at once took the whole screen from the games on a big server.)
                        WholeChipRow(list.size, list.indexOf(picked), Modifier.fillMaxWidth()) { i ->
                            val p = list[i]
                            Chip("${p.name} (${p.romCount})", accent = p == picked, modifier = if (p == list.firstOrNull()) Modifier.initialFocus() else Modifier) {
                                // Update 144: empty the list at once, so paging can't fetch the new console's games at the old list's offset.
                                // Marked as loading too, so "No games here." doesn't flash before the new console's first page
                                // (the fresh load that picked starts always runs and clears it).
                                show(p)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    ShelfTextField(search, { search = it }, "Search this console", modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    val state = rememberLazyGridState()
                    LaunchedEffect(state, picked) {
                        // (838: a page asked for while another one loads was dropped, and the list stopped there until you scrolled up again.)
                        snapshotFlow {
                            val count = state.layoutInfo.totalItemsCount
                            val last = state.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            (if (!loading && count > 0 && last >= count - 8 && asked < total) asked else -1) to retries
                        }.collect { (from, _) -> if (from >= 0) loadMore(reset = false) }
                    }
                    LazyVerticalGrid(
                        GridCells.Adaptive(118.dp), state = state, modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(games, key = { it.id }) { rom ->
                            val p = picked ?: return@items
                            val onDevice = remember(rom.id, rev) { Romm.isOnDevice(context, p, rom) }
                            val pct = progress[rom.id]
                            RommGameCard(rom, p.voltcapPlatform ?: p.name, Romm.coverUrl(creds, rom.coverPath), creds.authHeader, onDevice, pct) {
                                when {
                                    pct != null -> askFor = rom
                                    onDevice -> error = "${rom.name} is already on the handheld."
                                    else -> askFor = rom
                                }
                            }
                        }
                    }
                    if (games.isEmpty() && error == null) {
                        if (platforms == null || loading) MutedNote("Asking your RomM server…")
                        else MutedNote(if (platforms?.isEmpty() == true) "Your RomM server has no games yet." else if (search.isNotBlank()) "Nothing on this console matches \"${search.trim()}\"." else "No games here.")
                    }
                }
            }
            askFor?.let { rom ->
                val p = picked
                val downloading = progress[rom.id] != null
                RommConfirm(
                    title = rom.name,
                    message = if (downloading) "It's downloading. Stop it?"
                        else "Download ${formatBytes(rom.sizeBytes)} into ${p?.let { Romm.targetDir(context, it).absolutePath } ?: "your ROM folder"}?",
                    confirm = if (downloading) "Stop" else "Download",
                    onConfirm = {
                        askFor = null
                        if (p == null || creds == null) return@RommConfirm
                        if (downloading) Romm.cancel(context, rom.id)
                        else Romm.download(context, creds, p, rom)?.let { error = it }
                    },
                    onDismiss = { askFor = null }
                )
            }
        }
    }
}

@Composable
private fun RommGameCard(rom: RommRom, console: String, cover: String?, auth: String, onDevice: Boolean, progress: Float?, onClick: () -> Unit) {
    val context = LocalContext.current
    val request = remember(cover) {
        cover?.let { coil.request.ImageRequest.Builder(context).data(it).addHeader("Authorization", auth).crossfade(true).build() }
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).shelfClickable(RoundedCornerShape(12.dp)) { onClick() }.padding(6.dp)
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.72f).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.08f))) {
            // (838: a game without a cover - or one that can't be loaded - has its console's plate, not a grey field.)
            var failed by remember(cover) { mutableStateOf(false) }
            if (request == null || failed) VaultArtPlate(console, rom.name, Modifier.fillMaxSize(), nameSize = 12.sp)
            else AsyncImage(request, rom.name, contentScale = ContentScale.Crop, onError = { failed = true }, modifier = Modifier.fillMaxSize())
            if (onDevice) Text(
                "✓ On device", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopStart).padding(4.dp).clip(RoundedCornerShape(6.dp))
                    .background(Color(0xCC2E9E5B)).padding(horizontal = 5.dp, vertical = 2.dp)
            )
            if (progress != null) LinearProgressIndicator(
                progress = { progress }, color = ShelfTheme.accent,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(5.dp)
            )
        }
        Spacer(Modifier.height(5.dp))
        // (751a, rule 11: the whole name - two lines kept so the tiles line up, a readable size, then a slide)
        FullText(rom.name, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
        Text(
            if (progress != null) "Downloading ${(progress * 100).toInt()} %" else formatBytes(rom.sizeBytes),
            color = ShelfTheme.textMuted, fontSize = 10.sp, maxLines = 1
        )
    }
}

/** A small question card over the browser (scrim behind; the first button takes the focus). */
@Composable
private fun RommConfirm(title: String, message: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val focus = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    androidx.activity.compose.BackHandler { onDismiss() }
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.width(420.dp).clip(RoundedCornerShape(16.dp)).background(ShelfTheme.colors.surfaceRaised).padding(16.dp)
        ) {
            FullText(title, color = ShelfTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
            Spacer(Modifier.height(6.dp))
            Text(message, color = ShelfTheme.textMuted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.focusRequester(focus)) { Chip(confirm) { onConfirm() } }
                Chip("Cancel", accent = false) { onDismiss() }
            }
        }
    }
}

private fun formatBytes(b: Long): String = when {
    b <= 0 -> ""
    b >= 1L shl 30 -> "%.1f GB".format(b / (1L shl 30).toDouble())
    b >= 1L shl 20 -> "%.0f MB".format(b / (1L shl 20).toDouble())
    else -> "%.0f KB".format(b / 1024.0)
}
