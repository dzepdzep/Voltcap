package com.shelf.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 814 (owner, 3 Dec 2026 - Classic / Voltcap row alignment): ONE content inset for the home's column. The game header (title,
 * metadata, stats, Play and its round buttons, the platform label and the header's controls on the right), the category strip's
 * first pill and right margin, the category label / name line over the row ([dockTextStart]) and the row's first card at its
 * resting place (GameDock's left end) all start - and end - here, instead of 24 / 16 dp in the header, ~8 dp at the strip and
 * ~6 dp (0 dp unframed) at the row. The row and the strip still scroll edge to edge: only their resting place moves.
 * The card's focus frame is drawn inside the card (Modifier.border) and no card or pill scales on focus, so the card's own edge
 * is the visible edge; the soft glow reaches outward, inside the inset.
 */
internal object HomeInset {
    /** Below this width (dp) the narrow inset - every handheld in the QA set at x1.0 and x1.3. */
    const val NARROW_BELOW_DP = 700

    /** The game header's own side padding since it was added (compact / wide) - the text column keeps its place. */
    val narrow: Dp = 16.dp
    val wide: Dp = 24.dp

    /** The breathing room above the category strip (header to strip) and below it (strip to the row or the name line);
     *  the user's Game row > Spacing ([com.shelf.launcher.data.InfoSpacing]) is added below it, as before. */
    val stripGap: Dp = 8.dp

    /** Pure: the inset for a screen [screenWidthDp] wide. */
    fun inset(screenWidthDp: Int): Dp = if (screenWidthDp < NARROW_BELOW_DP) narrow else wide
}

/** The home column's shared left / right inset for the current screen ([HomeInset]). */
@Composable
internal fun homeContentInset(): Dp = HomeInset.inset(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp)

/**
 * 815 (D496): the root x (px) where a layout's category title starts while it hasn't been moved - the layout's own content edge,
 * read from the part it registered (keepPartsClear); null = the safe zone's edge as before. Console hub: its profile row.
 */
internal fun categoryTitleEdgePx(layout: com.shelf.launcher.data.HomeLayout): Float? = when (layout) {
    com.shelf.launcher.data.HomeLayout.HUB -> PartRects.rootPx[PartRects.layoutId(layout, "top")]?.left
    // (815b, D496 - KONKR x1.3: the 'All games' pill at the safe zone's 16 px, the panel and the tile frames at 20 px (2.7 dp))
    // (948: Spotlight's Home menu: the line under its icons)
    com.shelf.launcher.data.HomeLayout.HERO_TILES, com.shelf.launcher.data.HomeLayout.SPOT -> PartRects.rootPx[contentEdgeId(layout)]?.left
    else -> null
}

/** 815b: the key a layout's content edge is kept under - NOT a "layout:" region, so the title never steps out of it (PartRects.layoutIds). */
internal fun contentEdgeId(layout: com.shelf.launcher.data.HomeLayout): String = "edge:${layout.name}"

/** 815b (D496): records where a layout's content starts (root px) for its category title ([categoryTitleEdgePx]); gone with the layout. */
@androidx.compose.runtime.Composable
internal fun androidx.compose.ui.Modifier.contentEdge(layout: com.shelf.launcher.data.HomeLayout): androidx.compose.ui.Modifier {
    val id = contentEdgeId(layout)
    androidx.compose.runtime.DisposableEffect(id) { onDispose { PartRects.rootPx.remove(id) } }
    return this.onGloballyPositioned { c ->
        val r = c.boundsInRoot()
        if (PartRects.rootPx[id] != r) PartRects.rootPx[id] = r
    }
}
