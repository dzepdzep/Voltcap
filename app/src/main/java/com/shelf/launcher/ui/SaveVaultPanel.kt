package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.ConsoleNames
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameSyncStatus
import com.shelf.launcher.data.SaveCapsules
import com.shelf.launcher.data.SyncState
import com.shelf.launcher.data.syncLine
import com.shelf.launcher.ui.theme.ShelfTheme

/** 857: room beside the saves for the picked one up close (a Flip 2 is 698 dp wide; a 4:3 handheld keeps the line under the grid). Pure. */
internal fun vaultHasSide(screenWidthDp: Int): Boolean = screenWidthDp >= 680

/**
 * Where a save is and how it stands, for the vault's info line and side panel. Update 152: saves that are only on Google Drive
 * (synced from another handheld) said "on this device". Pure.
 */
internal fun vaultWhere(st: GameSyncStatus, capsule: SaveCapsules.Capsule?): String {
    val elsewhere = capsule?.saves?.takeIf { it.isNotEmpty() }?.takeIf { list ->
        list.all { it.where.contains(" · synced from ") || it.kind == SaveCapsules.Kind.DRIVE }
    }?.let { list -> list.firstNotNullOfOrNull { it.where.substringAfter(" · synced from ", "").takeIf { d -> d.isNotBlank() } } ?: "another device" }
    if (elsewhere != null) return "on Google Drive, from $elsewhere"
    if (st.lastSuccessAt <= 0 && st.state == SyncState.PENDING) return "on this device"
    return when (st.state) {
        SyncState.SYNCED -> "safe on Google Drive"
        SyncState.CONFLICT -> "differs on two devices — choose which to keep"
        SyncState.UPLOADING -> "uploading…"
        SyncState.DOWNLOADING -> "downloading…"
        SyncState.NEEDS_SIGN_IN -> "Google wants you to sign in again"
        SyncState.OFFLINE -> "offline"
        SyncState.ERROR -> st.message ?: "last sync failed"
        SyncState.PENDING -> "waiting to sync"
    }
}

/**
 * 857 (owner: "improve the look of the save world"): the picked save up close beside the grid - its picture on its own colours, its
 * name and console, where it is and when it was saved. It changes at once with the save you're on; nothing in it takes the focus
 * (A opens the save, as before), a tap opens it too.
 */
@Composable
internal fun VaultSidePanel(game: Game, st: GameSyncStatus, capsule: SaveCapsules.Capsule?, icon: String?, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val date = remember { android.text.format.DateFormat.getMediumDateFormat(context) }
    val time = remember { android.text.format.DateFormat.getTimeFormat(context) }
    val latestOpen by rememberUpdatedState(onOpen)
    val line = syncLine(st)
    val last = line?.at?.takeIf { it > 0L } ?: (capsule?.lastSaved ?: st.updatedAt)
    val shape = RoundedCornerShape(16.dp)
    val screen = LocalConfiguration.current.screenWidthDp
    Column(
        modifier.width(if (screen >= 800) 224.dp else 196.dp).clip(shape)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f))))
            .border(1.dp, Color.White.copy(alpha = 0.10f), shape)
            .pointerInput(Unit) { detectTapGestures { latestOpen() } }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // The picture takes the room the words leave: whole, on a wash of its own colours.
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (icon != null) {
                SoftCoverGround(icon)
                SlotImage(icon, null, Modifier.fillMaxSize().padding(10.dp).pixelArtwork(), contentScale = ContentScale.Fit)
            } else {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
                Box(Modifier.size(minOf(maxWidth, maxHeight) * 0.92f), contentAlignment = Alignment.Center) { VaultIconFallback(game) }
            }
        }
        Spacer(Modifier.height(10.dp))
        FullText(gameDisplayName(game.name), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 3, textAlign = TextAlign.Center, reserve = false)
        FullText(ConsoleNames.display(game.platform), color = ShelfTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center, reserve = false)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.12f)))
        Spacer(Modifier.height(8.dp))
        val count = capsule?.saves?.size ?: 0
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SyncBadge(st.state, 22.dp)
            Spacer(Modifier.width(8.dp))
            FullText((if (count > 0) "$count save${if (count == 1) "" else "s"} " else "") .plus(vaultWhere(st, capsule)).replaceFirstChar { it.uppercase() },
                color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp, maxLines = 3, reserve = false, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(start = 30.dp)) {
                FullText(line?.label ?: "Last saved", color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, reserve = false)
                FullText(if (last > 0) "${date.format(java.util.Date(last))}, ${time.format(java.util.Date(last))}" else "Never",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
            }
        }
    }
}
