package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.NameBackdrop
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * 791 STATUS BAR 2.0 settings, Home › Extras (806: always - 2.0 is the status bar since 0.7.1; owner 30 Nov):
 *  - "Add per-layout placement overrides" / "Allow users to choose Integrated, Floating or Contextual wherever compatible":
 *    the layout you're on - its design, or one of the placements it allows (StatusPlacement / statusPlacementsAllowed);
 *  - "Make contextual reveal duration configurable, with the current four-second duration as the default";
 *  - "Add an interactive live preview": the real StatusBar dressed and placed for that layout over a picture, with buttons
 *    that bring in a notification / a controller so the contextual reveal and the crowded bar can be seen live.
 * Every control is a Chip (D-pad / A, touch). Follow layout / Always / Minimal stay the row above this card.
 */
@Composable
internal fun StatusBar2Settings(layout: HomeLayout, modifier: Modifier = Modifier) {
    val overText = Features.statusV2Over.state.value // (re-read when an override changes)
    val allowed = layout.statusPlacementsAllowed()
    val design = layout.statusPlacement2()
    val chosen = StatusV2Prefs.override(layout)?.takeIf { it in allowed }
    val now = chosen ?: design
    var demoNotes by remember { mutableStateOf(0) }
    var demoPads by remember { mutableStateOf(0) }
    Box(modifier) {
        ShelfCard {
            SectionLabel("Status bar on ${layout.label}")
            // ---- the live preview ----
            StatusBar2Preview(layout, now, demoNotes, demoPads, overText)
            FormGap(8f)
            // (827: quiet chips - they try the preview out, they aren't settings that are on)
            ChipFlow {
                Chip("Bring in a notification", accent = false) { demoNotes = (demoNotes + 1).coerceAtMost(12) }
                Chip("Connect a controller", accent = false) { demoPads = (demoPads + 1) % 3 }
                if (demoNotes > 0 || demoPads > 0) Chip("Clear", accent = false) { demoNotes = 0; demoPads = 0 }
            }
            FormGap(8f)
            // ---- placement on this layout ----
            if (layout == HomeLayout.CHAN && Features.chanStatusBar.state.value)
                MutedNote("Voltcap's status bar is on here (Channel's layout options): a small cluster in the corner, the grid starts under it.")
            else if (allowed.isEmpty()) MutedNote("${layout.label} draws its own header: the battery and waiting notifications are in it.")
            else {
                SectionLabel("Placement here")
                ChipFlow {
                    Chip("Layout's design (${design.label})", accent = chosen == null) { StatusV2Prefs.setOverride(layout, null) }
                    for (p in allowed) if (p != design) Chip(p.label, accent = chosen == p) { StatusV2Prefs.setOverride(layout, p) }
                }
                FormGap(4f)
                MutedNote(now.explain)
            }
            FormGap(8f)
            // ---- contextual reveal ----
            SectionLabel("Contextual: show everything for")
            val reveal = Features.statusV2Reveal.state.value
            ChipFlow {
                for (sec in listOf(0, 2, 4, 6, 10)) Chip(if (sec == 0) "Never" else "$sec s", accent = reveal == sec) { Features.statusV2Reveal.value = sec }
            }
            FormGap(4f)
            MutedNote("When a controller connects or a notification comes in, a contextual layout shows its whole status for this long, then only the essentials again. The R1 panel always has everything.")
            val others = StatusV2Prefs.overrides().keys.filter { it != layout }
            if (others.isNotEmpty()) {
                FormGap(8f)
                MutedNote("Your own placement on: " + others.joinToString(", ") { it.label } + ".")
                Chip("Use every layout's design", accent = false) { for (l in others) StatusV2Prefs.setOverride(l, null) }
            }
        }
    }
}

/** 791: the real bar for [layout] placed [place], over a picture with a stand-in header - what the home will show. */
@Composable
private fun StatusBar2Preview(layout: HomeLayout, place: StatusPlacement, notes: Int, pads: Int, @Suppress("UNUSED_PARAMETER") key: String) {
    val bright = remember { Brush.linearGradient(listOf(Color(0xFF9CC3E6), Color(0xFFE2A86E), Color(0xFF4B3150), Color(0xFF15131C))) }
    Box(
        Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(10.dp)).background(bright)
            .border(1.dp, ShelfTheme.colors.surfaceRaised, RoundedCornerShape(10.dp))
    ) {
        // The layout's own header line, where Integrated joins it.
        Column(Modifier.align(Alignment.TopStart).padding(start = 14.dp, top = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("All", color = Color.White, fontSize = 18.sp, style = nameTextStyle(NameBackdrop.SHADOW))
            Text("12 games", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, style = nameTextStyle(NameBackdrop.SHADOW))
        }
        // (815, D486: the preview's chips - a connected controller - are pictures, not focus stops)
        androidx.compose.runtime.CompositionLocalProvider(LocalStatusPreview provides true) { StatusBar(
            scrapeDone = 0, scrapeTotal = 0, raMatchDone = 0, raMatchTotal = 0, artSaveDone = 0, artSaveTotal = 0,
            raProfile = null, onSearchButtonClick = {}, lookLayout = layout, placement = place,
            demo = mapOf("notes" to notes, "pads" to pads),
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
        ) }
    }
}

internal val StatusPlacement.label: String get() = when (this) {
    StatusPlacement.INTEGRATED -> "Integrated"
    StatusPlacement.FLOATING -> "Floating"
    StatusPlacement.CONTEXTUAL -> "Contextual"
    StatusPlacement.BAND -> "Own header"
}

private val StatusPlacement.explain: String get() = when (this) {
    StatusPlacement.INTEGRATED -> "In the layout's own header line, in its own material; the header makes room beside it."
    StatusPlacement.FLOATING -> "A small cluster in the corner over the art, with a soft shade behind it only."
    StatusPlacement.CONTEXTUAL -> "Just the time, battery, your picture and what's waiting; the rest shows for a moment when it changes."
    StatusPlacement.BAND -> "The layout's own header shows the status."
}
