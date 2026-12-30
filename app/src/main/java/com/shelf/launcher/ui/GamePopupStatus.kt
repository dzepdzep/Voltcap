package com.shelf.launcher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.shelf.launcher.data.CloudSync
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.data.SyncState
import com.shelf.launcher.data.SyncStatusStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * Update 213: what the game popup (GameWindow.kt, GameWindowBanner.kt) says about the picked game's save sync: a small status line on
 * every page.
 *
 * Save sync reads the per-game record (SyncStatusStore) and the sync settings; it never starts a sync or touches a
 * conflict by itself. "Up to date" only when this game's own record says so.
 */

/** How a game's save-sync state reads in the popup. */
internal enum class SyncLook { OK, BUSY, WAIT, ATTENTION, FAIL, OFFLINE, UNKNOWN, OFF }

/** The game's save-sync line: words, kind, icon, and whether a tap opens Settings › Sync (not set up) or the game's sync. */
internal class GameSyncView(
    val text: String, val kind: SyncLook, val setUp: Boolean = false,
    /** Update 225: nothing to open (an Android app: its saves can't be synced) — a tap does nothing. */
    val inert: Boolean = false,
    /** 853: nothing to tell - you don't use save sync, or it is an app: the window leaves the line out (its Save sync key stays). */
    val quiet: Boolean = false
) {
    val icon: ImageVector get() = when (kind) {
        SyncLook.OK -> Icons.Filled.CloudDone
        SyncLook.BUSY -> Icons.Filled.Sync
        SyncLook.WAIT -> Icons.Filled.Schedule
        SyncLook.ATTENTION -> Icons.Filled.Warning
        SyncLook.FAIL -> Icons.Filled.ErrorOutline
        SyncLook.OFFLINE, SyncLook.OFF -> Icons.Filled.CloudOff
        SyncLook.UNKNOWN -> Icons.Filled.HelpOutline
    }
    /** Needs you: shown stronger (and with its own icon, never by colour alone). */
    val urgent: Boolean get() = kind == SyncLook.ATTENTION || kind == SyncLook.FAIL
}

/**
 * The picked game's save sync, live (it follows the sync as it runs). Reads only what's already known: no sync, no
 * network. [syncOn]: the game's own "Sync saves" (Game settings), null = as Settings › Sync.
 */
@Composable
internal fun rememberGameSyncView(g: Game, syncOn: Boolean?): GameSyncView {
    val context = LocalContext.current
    val sync by CloudSync.state.collectAsState()
    val all by SyncStatusStore.all.collectAsState()
    val s = sync.settings
    // Whether a synced folder holds this game's saves (no file reading of saves, no network).
    val matched by produceState<Boolean?>(null, g.stableKey, s.connected, s.syncSaves, s.folders) {
        value = withContext(Dispatchers.IO) { runCatching { CloudSync.canWatchSaves(context, g) }.getOrDefault(false) }
    }
    val st0 = all[g.stableKey]
    // Update 222 (#106): what the files say, not only the last job — a save written after the last upload (size / date
    // differ from what was sent: no reading, no network) and when they last went to / came from Drive for certain.
    val probe by produceState<Pair<Int, Pair<Long, String?>?>?>(null, g.stableKey, matched, st0?.updatedAt, sync.running) {
        value = if (matched != true) null else withContext(Dispatchers.IO) {
            runCatching {
                CloudSync.changedSaves(context, CloudSync.ScopedGame.of(g)).size to CloudSync.lastConfirmedSync(context, g)
            }.getOrNull()
        }
    }
    val unsent = (probe?.first ?: 0) > 0
    val sending = if (com.shelf.launcher.data.SaveObserver.watchingKey() == g.stableKey) " · sending soon" else ""
    // (529m, owner #15: "Save sync is not set up" - complete and plain; the line no longer repeats "Saves:" before it.)
    if (!s.connected) return GameSyncView("Save sync is not set up", SyncLook.OFF, setUp = true, quiet = true)
    if (!s.syncSaves) return GameSyncView("Save sync is off", SyncLook.OFF, setUp = true)
    if (g.sourceType != SourceType.ROM) return GameSyncView("No save sync for apps", SyncLook.OFF, inert = true, quiet = true)
    if (syncOn == false) return GameSyncView("Save sync off for this game", SyncLook.OFF)
    if (sync.needsSignIn) return GameSyncView("Sign in to Google Drive again", SyncLook.ATTENTION, setUp = true)
    val st = all[g.stableKey]
    val everything = if (sync.running && st?.state != SyncState.UPLOADING && st?.state != SyncState.DOWNLOADING) " · syncing all games…" else ""
    return when (st?.state) {
        SyncState.SYNCED -> if (unsent) GameSyncView("Newer save on this device · not sent yet$sending", SyncLook.WAIT)
            else GameSyncView("Saves up to date" + (if (st.lastSuccessAt > 0L) " · ${syncAgo(st.lastSuccessAt)}" else "") + everything, SyncLook.OK)
        SyncState.UPLOADING -> GameSyncView("Uploading saves…", SyncLook.BUSY)
        SyncState.DOWNLOADING -> GameSyncView("Downloading saves…", SyncLook.BUSY)
        SyncState.PENDING -> GameSyncView((if (st.lastSuccessAt > 0L) "Changes waiting to sync" else "Waiting for the first sync") + everything, SyncLook.WAIT)
        SyncState.CONFLICT -> GameSyncView("Save conflict · choose which to keep", SyncLook.ATTENTION)
        SyncState.ERROR -> GameSyncView("Sync failed · Retry", SyncLook.FAIL)
        SyncState.OFFLINE -> GameSyncView("Offline · will retry", SyncLook.OFFLINE)
        SyncState.NEEDS_SIGN_IN -> GameSyncView("Sign in to Google Drive again", SyncLook.ATTENTION, setUp = true)
        null -> when (matched) {
            false -> GameSyncView("No save folder for this game", SyncLook.OFF, setUp = true)
            true -> {
                val last = probe?.second
                when {
                    unsent && last == null -> GameSyncView("Not on Google Drive yet$sending", SyncLook.WAIT)
                    unsent -> GameSyncView("Newer save on this device · not sent yet$sending", SyncLook.WAIT)
                    last != null -> GameSyncView("Saves up to date · ${syncAgo(last.first)}" + (last.second?.let { " · from $it" } ?: "") + everything, SyncLook.OK)
                    else -> GameSyncView("Not checked yet" + everything, SyncLook.UNKNOWN)
                }
            }
            null -> GameSyncView("Save sync", SyncLook.UNKNOWN)
        }
    }
}

/**
 * Update 469: the save line's words without "Saves: Saves up to date" — the status already starts with "Saves"; shorter, so it
 * wraps less often in a narrow window (Cover details at 1.3×).
 */
internal fun savesLabel(t: String): String =
    // (529m, owner #15 6865249152: "Saves: Save sync isn't set up" said it twice. A status that already names the saves or
    // the sync stands as it is; only one that doesn't ("Not checked yet", "Offline · will retry") gets "Saves:" before it.)
    if (Regex("\\b(saves?|sync)\\b", RegexOption.IGNORE_CASE).containsMatchIn(t)) t else "Saves: $t"
