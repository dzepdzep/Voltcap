package com.shelf.launcher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.shelf.launcher.data.HomeLayout

/**
 * Update 375: the one layout picker with a confirmation step (R1 hold on the Layout tile, Settings › Categories › Home layout
 * per category). Moving the D-pad over a layout only shows its picture and what it is; pressing it makes it the candidate;
 * nothing changes on the home screen until Apply. Cancel / Back leave everything as it was. The list stays open while you
 * browse and keeps its scroll position.
 *
 * [active] is the layout in force (marked with a tick); [followLabel] adds a "Follow …" button for pickers that can remove an
 * override ([onFollow]); [followsDefault] says nothing is overridden now.
 */
@Composable
internal fun LayoutPickerDialog(
    title: String,
    note: String,
    active: HomeLayout,
    onApply: (HomeLayout) -> Unit,
    onDismiss: () -> Unit,
    followLabel: String? = null,
    followsDefault: Boolean = false,
    onFollow: () -> Unit = {},
    /** Update 490 (R1): an extra button, e.g. "Options for <layout>…" from the R1 Layout tile's hold. */
    optionsLabel: String? = null,
    onOptions: () -> Unit = {}
) {
    // (956: the layouts as pictures, in groups - LayoutGallery.kt; a wall of names with one small picture of the one you were on before.)
    var shown by remember { mutableStateOf(active) }
    var candidate by remember { mutableStateOf<HomeLayout?>(null) }
    val applyReq = remember { FocusRequester() }
    val pick = candidate
    val ready = pick != null && pick != active
    // Controller: choosing a layout (A) moves the focus on to Apply, so Apply is one more press, not a walk past the whole list.
    LaunchedEffect(pick) { if (ready) { kotlinx.coroutines.delay(60); runCatching { applyReq.requestFocus() } } }
    var moved by remember { mutableStateOf(false) } // (what to do here is said until the first step; then what the layout is)
    ShelfDialog(
        icon = Icons.Filled.Dashboard, title = title, onDismiss = onDismiss, widthFraction = 0.96f, scrollable = false,
        head = { LayoutHead(title, shown, shown == active, note.takeIf { !moved }, onDismiss) },
        footer = {
            if (followLabel != null) Chip(followLabel, accent = false, enabled = !followsDefault) { onFollow(); onDismiss() }
            if (optionsLabel != null) Chip(optionsLabel, accent = false) { onDismiss(); onOptions() }
            Chip("Cancel", accent = false, onClick = onDismiss)
            Chip(if (ready) "Apply ${pick!!.label}" else "Apply", accent = ready, enabled = ready, modifier = Modifier.focusRequester(applyReq)) { onApply(pick!!); onDismiss() }
        }
    ) {
        LayoutGallery(active, marked = pick ?: active, onFocus = { if (it != shown) moved = true; shown = it }, Modifier.weight(1f)) { l -> candidate = l; shown = l; moved = true }
    }
}
