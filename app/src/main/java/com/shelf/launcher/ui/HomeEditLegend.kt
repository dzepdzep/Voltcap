package com.shelf.launcher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.shelf.launcher.ui.theme.ShelfTheme

/*
 * Update 212: Edit Home's toolbar (it replaces the update 151 legend): the selected part and what it reaches, the
 * actions — Elements, + Add, Undo, Preview, Discard, Done — and the button hints with this controller's own glyphs.
 * At the bottom, or at the top while the selected part is low on the screen (so it never sits over what you're
 * placing); it folds away to either side with its arrows. Touch and controller do the same things (HomeEdit.kt › onKey).
 */

/** Narrower than this, the toolbar takes two lines and the hints are short. */
private val TOOLBAR_ONE_LINE = 900.dp

@Composable
internal fun BoxScope.HomeEditToolbar() {
    BoxWithConstraints(Modifier.matchParentSize().zIndex(9f)) {
        val narrow = maxWidth < TOOLBAR_ONE_LINE
        val dens = LocalDensity.current.density
        val sel = HomeEditState.selected
        // Low on the screen (its middle below 62 %): the bar goes to the top. (Sprint 527, Flip 2: read again as the selected
        // part moves - a part moved under the bar by the D-pad / the row order stayed covered; the bounds are a plain map. Not
        // while a finger drags, so the bar never jumps under the finger.)
        val hMax = maxHeight.value
        var atTop by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(HomeEditState.bounds[sel]?.let { it.center.y / dens > hMax * 0.62f } ?: false) }
        androidx.compose.runtime.LaunchedEffect(sel, hMax) {
            while (true) {
                val b = HomeEditState.bounds[sel]
                if (b != null && HomeNest.dragging == null && TileRowEdit.dragging == null) {
                    val want = b.center.y / dens > hMax * 0.62f
                    if (want != atTop) atTop = want
                }
                kotlinx.coroutines.delay(200)
            }
        }
        Column(
            Modifier.align(if (atTop) Alignment.TopCenter else Alignment.BottomCenter).safeZonePadding().widthIn(max = maxWidth - 8.dp)
                .onGloballyPositioned { HomeEditState.chrome["bar"] = it.boundsInRoot() }
                .clip(RoundedCornerShape(16.dp)).background(ShelfTheme.colors.surfaceRaised.copy(alpha = 0.95f))
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LegendFold(-1)
                Spacer(Modifier.width(6.dp))
                Column(Modifier.weight(1f, fill = false)) {
                    // (Update 707a, rule 11: the widget name and scope line are shown whole - shrink, then slide; no reserved height.)
                    FullText(
                        "Edit Home · " + HomeWidgets.label(sel) + if (!HomeEditSession.shown(sel)) " (hidden)" else "",
                        color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, reserve = false
                    )
                    FullText(HomeEditSession.scopeOf(sel), color = ShelfTheme.textMuted, fontSize = 10.sp, maxLines = 1, reserve = false)
                }
                Spacer(Modifier.width(8.dp))
                if (!narrow) ToolbarActions()
                Spacer(Modifier.width(6.dp))
                LegendFold(1)
            }
            if (narrow) { Spacer(Modifier.size(4.dp)); ToolbarActions() }
            Spacer(Modifier.size(4.dp))
            Hints(narrow)
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ToolbarActions() {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ToolKey("Elements", Icons.Filled.Layers) { HomeEditState.elements = true }
        ToolKey("Add", Icons.Filled.Add) { HomeEditState.adding = true }
        ToolKey("Undo", Icons.AutoMirrored.Filled.Undo, enabled = HomeEditSession.undoCount > 0) { HomeEditSession.undo() }
        // (Update 241, #05: Reset this layout on the bar too — it was only in the inspector's More; one step of Undo.)
        ToolKey("Reset layout", Icons.Filled.RestartAlt) { HomeEditSession.resetLayout(HomeEditState.layout) }
        ToolKey("Preview", Icons.Filled.Visibility) { HomeEditState.preview = true }
        // (Update 325: folds the bar to the side — a tab brings it back; the ◀ ▶ beside the part's name pick parts now.)
        ToolKey("Fold", Icons.Filled.UnfoldLess) { HomeEditState.barFolded = 1 }
        ToolKey("Adjust", Icons.Filled.Tune) { HomeEditState.inspectorTab = 0; HomeEditState.styling = HomeEditState.selected }
        ToolKey("Discard", Icons.Filled.Close) { if (HomeEditSession.dirty()) HomeEditState.leaving = true else HomeEditSession.save() }
        ToolKey("Done", Icons.Filled.Check, accent = true) { HomeEditSession.save() }
    }
}

/** The buttons' hints, with the glyphs printed on this controller (GlyphPill). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun Hints(narrow: Boolean) {
    val list = buildList {
        add("A" to "Adjust"); add("B" to "Back")
        add("✚" to "Move"); add("L1" to if (narrow) "R1 Pick" else "R1 Pick part")
        add("L2" to "R2 Size"); add("A" to if (narrow) "+ ✚ Size" else "held + ✚ Size") // (Update 241, #05)
        add("X" to "Reset part"); add("Y" to "Undo")
        add("SELECT" to "Hide"); add("START" to "Done")
    }
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        list.forEach { (k, l) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (k == "✚") Text("✚", color = ShelfTheme.colors.textPrimary, fontSize = 12.sp) else GlyphPill(k, panelInk())
                Spacer(Modifier.width(4.dp))
                Text(l, color = ShelfTheme.textMuted, fontSize = 10.sp, maxLines = 1, softWrap = false)
            }
        }
    }
    // Update 325 (Toni: "a tutorial of what does what in the legend"): the touch controls, now that the parts have no size
    // or stretch handles.
    Spacer(Modifier.height(3.dp))
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        listOf(
            "☝" to "Tap: pick a part", "◀ ▶" to "Next part", "☝" to "Drag: move it", "✌" to "Two fingers: bigger / smaller",
            "✕" to "Take it off", "✎" to (if (narrow) "Adjust: stretch" else "Adjust: stretch, style, line up")
        ).forEach { (k, l) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(k, color = ShelfTheme.colors.textPrimary, fontSize = 11.sp)
                Spacer(Modifier.width(4.dp))
                Text(l, color = ShelfTheme.textMuted, fontSize = 10.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

/** One button of the toolbar. */
@Composable
private fun ToolKey(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, accent: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (accent) ShelfTheme.accent else Color.White.copy(alpha = if (enabled) 0.10f else 0.04f))
            .pointerInput(label, enabled) { detectTapGestures { if (enabled) onClick() } }
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        // (940: real pictures; the signs "☰ ⟲ ◉ ⇲ ✎" came out of whatever font had them, each another size)
        val ink = if (accent) onAccentColor() else ShelfTheme.colors.textPrimary.copy(alpha = if (enabled) 1f else 0.4f)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        androidx.compose.material3.Icon(icon, null, tint = ink, modifier = Modifier.size(13.dp))
        Text(
            label, color = ink,
            fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false
        ) }
    }
}

/** The arrow that folds the toolbar away to that side ([side] -1 left, 1 right). */
@Composable
private fun LegendFold(side: Int) {
    // (Update 325, Toni: "the arrows next to Edit Home · Music player are misleading — they look like they go through
    // everything on the screen, but they fold the bar away": they step through the parts now, as L1 / R1; the bar folds
    // away with its own ⇲ Fold button.)
    Box(
        Modifier.size(28.dp).clip(RoundedCornerShape(50)).background(ShelfTheme.colors.surface)
            .pointerInput(side) { detectTapGestures { HomeEditState.pickStep(side) } },
        contentAlignment = Alignment.Center
    ) { Text(if (side < 0) "◀" else "▶", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp) }
}
