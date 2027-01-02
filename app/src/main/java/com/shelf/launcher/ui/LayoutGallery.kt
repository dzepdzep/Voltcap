package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/*
 * Update 956: picking a home layout from its picture. It was a wall of 53 names with one small picture of the one you were on; now every
 * layout is a picture with its name under it, sorted into six groups. The same gallery for the R1 Layout tile, a category's own layout,
 * Settings > Home > Layout & presets and the first start. The pictures: layoutPreviewRes (LayoutPreviews.kt).
 */
internal object LayoutGroups {
    class Group(val label: String, val layouts: List<HomeLayout>)

    val all = listOf(
        Group("Rows and tiles", listOf(HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.GRID, HomeLayout.LIBRARY, HomeLayout.HERO_TILES, HomeLayout.CHAN, HomeLayout.BAR,
            HomeLayout.DASH, HomeLayout.LIVE, HomeLayout.AIRY, HomeLayout.TIMELINE)),
        Group("The game's picture, big", listOf(HomeLayout.HUB, HomeLayout.SPOT, HomeLayout.CINEMA, HomeLayout.ARCTIC, HomeLayout.HERO, HomeLayout.ARTLIB, HomeLayout.RESUME, HomeLayout.SIDE)),
        Group("Cases, discs and cards", listOf(HomeLayout.CASEFLOW, HomeLayout.STACKS, HomeLayout.COVERDETAILS, HomeLayout.SHELF, HomeLayout.BOX, HomeLayout.SHOP,
            HomeLayout.CRATE, HomeLayout.DISCS, HomeLayout.CARDS)),
        Group("Like the old consoles", listOf(HomeLayout.CUBE, HomeLayout.BLADES, HomeLayout.PANELS, HomeLayout.CROSS, HomeLayout.NIGHT, HomeLayout.ORBIT, HomeLayout.BUBBLES,
            HomeLayout.MEMCARD, HomeLayout.GREENCORE, HomeLayout.FILESELECT, HomeLayout.STORAGE, HomeLayout.CAMERA)),
        Group("Something different", listOf(HomeLayout.TV, HomeLayout.ARCADE, HomeLayout.CONSOLES, HomeLayout.POCKET, HomeLayout.MAGAZINE, HomeLayout.CIRCUIT, HomeLayout.TERMINAL, HomeLayout.CUSTOM)),
        Group("Made for two screens", listOf(HomeLayout.TWIN_SHOWCASE, HomeLayout.TWIN_ICONS, HomeLayout.TWIN_DESK, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON))
    )

    /** Where [l]'s tile sits in the gallery's list (the groups' headings count too). */
    fun indexOf(l: HomeLayout): Int {
        var n = 0
        for (g in all) { n++; val i = g.layouts.indexOf(l); if (i >= 0) return n + i; n += g.layouts.size }
        return 0
    }

    /** Where the row with [l] begins, [columns] wide: its group's heading when it is the first row under it. */
    fun rowStart(l: HomeLayout, columns: Int): Int {
        val i = all.first { l in it.layouts }.layouts.indexOf(l); val n = indexOf(l)
        return if (i < columns) n - i - 1 else n - i % columns
    }

    /** One short line about [l]; the long one is layoutBlurb. No else: a new layout doesn't compile without its line. */
    fun line(l: HomeLayout): String = when (l) {
        HomeLayout.CLASSIC -> "One row, everything about the game above it"
        HomeLayout.TILES -> "Big square tiles, round shortcuts close by"
        HomeLayout.GRID -> "Many covers at once"
        HomeLayout.LIBRARY -> "The game in a panel, a wall of covers beside it"
        HomeLayout.HERO_TILES -> "A wide picture on top, small tiles under it"
        HomeLayout.CHAN -> "Light and calm, big friendly tiles"
        HomeLayout.BAR -> "Shortcuts on top, your games in a row under them"
        HomeLayout.DASH -> "Glass panels: menu, game, player and status"
        HomeLayout.LIVE -> "Flat coloured tiles, one of them big"
        HomeLayout.AIRY -> "White and airy, with soft bubbles"
        HomeLayout.TIMELINE -> "Your games by when you played them"
        HomeLayout.HUB -> "The game's picture fills the screen, big tiles on it"
        HomeLayout.SPOT -> "Small tiles on top, a lot of picture"
        HomeLayout.CINEMA -> "Rows of wide pictures, like a film library"
        HomeLayout.ARCTIC -> "A menu at the side, your games in rows"
        HomeLayout.HERO -> "A curved column of covers beside the picture"
        HomeLayout.ARTLIB -> "A list on glass over the game's picture"
        HomeLayout.RESUME -> "Carry on where you stopped, more to discover"
        HomeLayout.SIDE -> "A dark menu at the side, the row at the foot"
        HomeLayout.CASEFLOW -> "Your games as real boxes, one in front"
        HomeLayout.STACKS -> "One big case between two stacks of spines"
        HomeLayout.COVERDETAILS -> "One big box with its story beside it"
        HomeLayout.SHELF -> "A bookcase full of spines"
        HomeLayout.BOX -> "Looking down into boxes packed with cases"
        HomeLayout.SHOP -> "The shelves of a 1990s rental shop"
        HomeLayout.CRATE -> "Record sleeves to flip through"
        HomeLayout.DISCS -> "A disc player with the game in its tray"
        HomeLayout.CARDS -> "Collector's cards, fanned out like a hand"
        HomeLayout.CUBE -> "A glass cube you turn, each side a menu"
        HomeLayout.BLADES -> "Five green blades sliding over each other"
        HomeLayout.PANELS -> "Panels running off into the distance"
        HomeLayout.CROSS -> "Categories across, games down"
        HomeLayout.NIGHT -> "Slanted bars under a full moon"
        HomeLayout.ORBIT -> "Your games circling in space"
        HomeLayout.BUBBLES -> "Glossy bubbles, a page at a time"
        HomeLayout.MEMCARD -> "Little save icons on a memory card"
        HomeLayout.GREENCORE -> "A glowing green core with a menu beside it"
        HomeLayout.FILESELECT -> "Four save files on a deep blue screen"
        HomeLayout.STORAGE -> "Boxes of little icons, each on its own paper"
        HomeLayout.CAMERA -> "Four shades of green and chunky pixels"
        HomeLayout.TV -> "An old TV in a lit room"
        HomeLayout.ARCADE -> "Every game its own arcade machine"
        HomeLayout.CONSOLES -> "A pile of consoles that slide out their games"
        HomeLayout.POCKET -> "A pocket role-playing game's menu"
        HomeLayout.MAGAZINE -> "Each game a story in an open magazine"
        HomeLayout.CIRCUIT -> "Chips on a glowing circuit board"
        HomeLayout.TERMINAL -> "Green letters on an old monitor"
        HomeLayout.CUSTOM -> "Your own, or one somebody made"
        HomeLayout.TWIN_SHOWCASE -> "The picture above, rows of icons below"
        HomeLayout.TWIN_ICONS -> "One big icon above, all the others below"
        HomeLayout.TWIN_DESK -> "Clock and calendar above, your games below"
        HomeLayout.POCKET_CLASSIC -> "A 2004 pocket menu: clock above, panels below"
        HomeLayout.POCKET_RIBBON -> "A 2008 pocket menu: a picture above, a ribbon below"
    }
}

/**
 * Every layout as a picture, in groups; it opens on [active] with the focus there. [marked] wears the accent (the one chosen, else the one in use).
 */
@Composable
internal fun LayoutGallery(active: HomeLayout, marked: HomeLayout, onFocus: (HomeLayout) -> Unit, modifier: Modifier = Modifier, onPick: (HomeLayout) -> Unit) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceAtLeast(1f)
        val columns = (maxWidth / (150.dp * scale)).toInt().coerceIn(2, 5)
        val rows = remember(columns) { LayoutGroups.all.flatMap { it.layouts.chunked(columns) } }
        // (Opens with the row of the one in use on top, under its group's heading when it is that group's first.)
        val grid = rememberLazyGridState(initialFirstVisibleItemIndex = remember { LayoutGroups.rowStart(active, columns) })
        val asks = remember { HomeLayout.pickable.associateWith { FocusRequester() } }
        val scope = rememberCoroutineScope()
        val walk = remember { object { var at = active; var job: Job? = null } }
        // The D-pad's own steps: the focus search found nothing past a heading whose row wasn't drawn yet, and the list ended there.
        fun step(to: HomeLayout, down: Boolean) {
            walk.at = to; walk.job?.cancel()
            walk.job = scope.launch {
                val n = LayoutGroups.indexOf(to)
                while (grid.layoutInfo.visibleItemsInfo.none { it.index == n }) { withFrameNanos { }; if (grid.scrollBy(if (down) 46f else -46f) == 0f) break }
                runCatching { asks.getValue(to).requestFocus() } // (from here it is brought into sight as anything with the focus is)
            }
        }
        fun key(e: KeyEvent): Boolean {
            val r = rows.indexOfFirst { walk.at in it }; val c = rows[r].indexOf(walk.at)
            val to = when (e.key) {
                Key.DirectionDown -> rows.getOrNull(r + 1)?.let { it[c.coerceAtMost(it.lastIndex)] }
                Key.DirectionUp -> rows.getOrNull(r - 1)?.let { it[c.coerceAtMost(it.lastIndex)] }
                Key.DirectionRight -> rows[r].getOrNull(c + 1) ?: rows.getOrNull(r + 1)?.first() ?: walk.at
                Key.DirectionLeft -> rows[r].getOrNull(c - 1) ?: rows.getOrNull(r - 1)?.last() ?: walk.at
                else -> return false
            } ?: return walk.job?.isActive == true // (past the first and the last row: the window's own buttons - once the focus has caught up with a held key)
            if (e.type == KeyEventType.KeyDown) step(to, e.key == Key.DirectionDown || e.key == Key.DirectionRight)
            return true
        }
        ClearOfFade { _ -> LazyVerticalGrid(
            GridCells.Fixed(columns), Modifier.fillMaxSize().onPreviewKeyEvent { key(it) }.sceneFadeEdges(grid, POPUP_FADE), state = grid, contentPadding = PaddingValues(vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LayoutGroups.all.forEach { g ->
                item(key = g.label, span = { GridItemSpan(maxLineSpan) }) { GroupName(g.label) }
                items(g.layouts, key = { it.name }) { l ->
                    LayoutTile(l, inUse = l == active, on = l == marked, Modifier.focusRequester(asks.getValue(l)).onFocusChanged { if (it.isFocused) { walk.at = l; onFocus(l) } }
                        .then(if (l == active) Modifier.initialFocus() else Modifier)) { onPick(l) }
                }
            }
        } }
    }
}

@Composable
private fun GroupName(text: String) = Row(Modifier.fillMaxWidth().padding(start = 2.dp, top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
    Text(text, color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.width(10.dp))
    Box(Modifier.weight(1f).height(1.dp).background(inkTint(0.12f)))
}

@Composable
private fun LayoutTile(l: HomeLayout, inUse: Boolean, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = uiRounded(12.dp)
    Column(
        modifier.semantics { selected = on; contentDescription = l.label + if (inUse) ", in use" else "" }.shelfClickable(shape, filled = true /* no glow over the picture */, onClick = onClick).clip(shape)
            .background(if (on) ShelfTheme.accent.copy(alpha = 0.26f) else inkTint(0.07f)).padding(5.dp)
    ) {
        Box {
            // (Read off the main thread at the tile's own size and kept: 53 of them came in on the way down the list.)
            coil.compose.AsyncImage(layoutPreviewRes(l), null, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(uiRounded(8.dp)).background(inkTint(0.06f)), contentScale = ContentScale.Crop)
            if (inUse) Box(Modifier.align(Alignment.TopEnd).padding(5.dp).size(20.dp).clip(CircleShape).background(ShelfTheme.accent), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Check, null, Modifier.size(14.dp), tint = onAccentColor())
            }
        }
        Spacer(Modifier.height(5.dp))
        FullText(l.label, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

/** The window's one line on top: its name, and the layout the focus is on with a few words about it. [note]: what to do here, until the first step. */
@Composable
internal fun LayoutHead(title: String, l: HomeLayout, inUse: Boolean, note: String?, onDismiss: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 9.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(Icons.Filled.Dashboard)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            FullText(title, color = ShelfTheme.colors.textPrimary, fontSize = 17.sp, modifier = Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold)
            if (note != null) FullText(note, color = ShelfTheme.textMuted, fontSize = 13.sp, modifier = Modifier.fillMaxWidth())
            else Row(verticalAlignment = Alignment.CenterVertically) {
                Text(l.label, color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                FullText(LayoutGroups.line(l) + if (inUse) " · in use" else "", color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.width(10.dp))
        CloseButton(onDismiss)
    }
}

/** The gallery in a window of its own where a press is the whole pick: Settings (its page shows the layout, its presets and "Use it") and the first start. */
@Composable
internal fun LayoutGalleryDialog(active: HomeLayout, marked: HomeLayout, onDismiss: () -> Unit, onPick: (HomeLayout) -> Unit) {
    var shown by remember { mutableStateOf(active) }
    ShelfDialog(
        icon = Icons.Filled.Dashboard, title = "Layouts", onDismiss = onDismiss, widthFraction = 0.96f, scrollable = false,
        head = { LayoutHead("${HomeLayout.pickable.size} layouts", shown, shown == active, null, onDismiss) }
    ) { LayoutGallery(active, marked, onFocus = { shown = it }, Modifier.weight(1f)) { onPick(it); onDismiss() } }
}

/**
 * The layout being looked at, in Settings and the first start: its picture, its name, what it is, and [buttons]
 * after the one that opens the gallery. Picture and words beside each other where there is room.
 */
@Composable
internal fun LayoutChoice(browse: HomeLayout, inUse: HomeLayout, onBrowse: (HomeLayout) -> Unit, buttons: @Composable () -> Unit = {}) {
    var gallery by remember { mutableStateOf(false) }
    val words: @Composable (Modifier) -> Unit = { m ->
        Column(m) {
            Text(browse.label, color = ShelfTheme.colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            if (browse == inUse) Text("In use now", color = ShelfTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(layoutBlurb(browse).substringAfter(": ").replaceFirstChar { it.uppercase() }, color = ShelfTheme.colors.textPrimary.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 17.sp)
            Spacer(Modifier.height(10.dp))
            ChipFlow {
                Chip("All ${HomeLayout.pickable.size} layouts", accent = browse == inUse) { gallery = true }
                buttons()
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth > 460.dp) Row(verticalAlignment = Alignment.CenterVertically) {
            LayoutPreview(browse, Modifier.weight(0.46f))
            Spacer(Modifier.width(16.dp))
            words(Modifier.weight(0.54f))
        } else Column { LayoutPreview(browse); Spacer(Modifier.height(10.dp)); words(Modifier) }
    }
    if (gallery) LayoutGalleryDialog(inUse, browse, onDismiss = { gallery = false }, onPick = onBrowse)
}
