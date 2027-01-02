package com.shelf.launcher.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.Icon
import com.shelf.launcher.ui.InkText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.FocusEffect
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.NameBackdrop
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.roundToInt

/*
 * Update 146: Library panel — a home laid out like a PC game library.
 *
 * Left: a panel about the game you're on (its cover big at the top, its name and console, three small boxes with the
 * time played, the achievements and when it was last played, a few lines about it, then Play and Details).
 * Right: the category's games as a grid in the layout's card artwork, gliding up and down so the game you're on stays
 * in view. Along the top: the categories as tabs (the one you're in lit, with its game count) and the L2 / R2 hints.
 *
 * D-pad: ▲ ▼ ◀ ▶ move in the grid; ◀ on the first column goes into the panel's buttons (▲ ▼ between them, ▶ / B back);
 * ▲ on the top row goes up to the tabs (◀ ▶ along them, A opens one, ▼ / B back); ▼ on the last row reaches what lies
 * below (round shortcuts / music player). Touch: tap a game to pick it, tap it again to open it; tap a tab, Play or Details.
 * Options: Settings › Home › Layout options (Library panel).
 */

/** What the key handler needs from the last drawing (it runs outside Compose). */
internal object LibraryNav {
    /** Games per row as the grid was last laid out: the step for ▲ ▼. */
    @Volatile var cols = 5
}

@Composable
internal fun StyleLibrary(c: StyleCtx, modifier: Modifier = Modifier) {
    val panelOn = Features.libPanel.state.value
    val tabsOn = Features.libTabs.state.value
    // A part hidden in Edit Home is skipped by the D-pad (like the other layouts, update 109).
    val panelOff = LayoutParts.off(HomeLayout.LIBRARY, "panel")
    val tabsOff = LayoutParts.off(HomeLayout.LIBRARY, "tabs")
    val g0 = c.game
    // Outside the category cycle (e.g. Rediscover) there's only the one tab: the category you're in.
    val single = c.stop < 0 || c.stops.isEmpty()
    SideEffect {
        StyleNav.bar = emptyList()
        // ◀ from the first column: Play, then Details, stacked in the panel (▲ ▼ between them).
        StyleNav.side = if (!panelOn || panelOff || g0 == null) emptyList() else listOf({ c.actions.play(g0) }, { c.actions.open() })
        // ▲ from the top row: the tabs; A on one jumps to that category (as many L2 / R2 steps as it is away).
        StyleNav.top = if (!tabsOn || tabsOff) emptyList()
            else if (single) listOf({ c.actions.category(1) })
            else c.stops.indices.map { t -> { if (t != c.stop) c.actions.openCategory(t - c.stop) } }
        // Going up lands on the tab of the category you're in.
        StyleNav.topStart = if (single) 0 else c.stop
        // Update 156: Endless on (for libraryKey: ◀ / ▶ at the ends go round).
        StyleLoop.on = loopRowOn(c)
    }
    // The tab to start on is this layout's own: another layout's top row starts where it was left again.
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { StyleNav.topStart = -1 } }
    BoxWithConstraints(modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        val compact = maxHeight < 380.dp
        val roomy = maxHeight >= 470.dp
        // About a quarter of the width, never so narrow its boxes squash, never so wide the grid starves.
        val panelW = (maxWidth * 0.28f).coerceIn(168.dp, 380.dp)
        Column(Modifier.fillMaxSize()) {
            if (tabsOn) {
                // (791, Status Bar 2.0: the tab strip shares its line with the status pieces while it keeps room for its tabs; a crowded /
                // x1.3 bar puts the strip just under it - squeezed, it showed one icon and "+5".)
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
                    // (813, D488 - RP Classic on 810: a 433 ms frame on the wrap with the old panel beside the new grid. Named sections, so
                    // a hardware trace (ltrace.sh + systrace.py) says which part the time goes to: strip, panel or grid.)
                    vcTraceC("VC:libTabs") { LibraryTabs(c, compact, Modifier.besideStatus(maxWidth, 300.dp, 10.dp).fillMaxWidth().editablePart(LayoutParts.id(HomeLayout.LIBRARY, "tabs"), "Category tabs")) }
                }
                Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
            }
            Row(Modifier.weight(1f).fillMaxWidth()) {
                if (panelOn && g0 != null) {
                    vcTraceC("VC:libPanel") { LibraryPanel(
                        c, g0, compact, roomy,
                        Modifier.width(panelW).fillMaxHeight().padding(bottom = 4.dp)
                            .editablePart(LayoutParts.id(HomeLayout.LIBRARY, "panel"), "Game panel")
                    ) }
                    Spacer(Modifier.width(if (compact) 8.dp else 12.dp))
                }
                // Plain if / else (never an early return out of the Row).
                if (c.games.isEmpty()) {
                    StyleEmpty(Modifier.weight(1f))
                } else {
                    vcTraceC("VC:libGrid") { LibraryGrid(c, Modifier.weight(1f).fillMaxHeight()) }
                }
            }
        }
    }
}

/**
 * The D-pad on the grid (Update 146): row by row. Returns true when handled.
 * ◀ on the first column → the panel's buttons; ▲ on the top row → the tabs (else what lies above);
 * ▼ on the last row → what lies below.
 */
internal fun libraryKey(ctx: StyleKeyCtx): Boolean {
    val count = ctx.count
    if (count <= 0) {
        // No games: the tabs and the panel can still be reached.
        return when (ctx.key) {
            Key.DirectionUp -> if (StyleNav.top.isNotEmpty()) ctx.enterZone(StyleNav.Zone.TOP) else ctx.reach(true)
            Key.DirectionDown -> ctx.reach(false)
            else -> ctx.take()
        }
    }
    val cols = LibraryNav.cols.coerceAtLeast(1)
    val f = ctx.focus.coerceIn(0, count - 1)
    val row = f / cols
    val col = f % cols
    val lastRow = (count - 1) / cols
    // Update 156 (review): every move adds its step to StyleLoop.walked ([d]: -1 / +1 going round), so with Endless the
    // grid counts on exactly (a ▼ onto a shorter last row could be taken as a step back round before).
    fun go(target: Int, d: Int = target - f): Boolean {
        if (target != f && target in 0 until count) {
            StyleLoop.walked += d
            ctx.setFocus(target)
            ctx.sound(UiSound.MOVE)
        }
        return ctx.take()
    }
    return when (ctx.key) {
        Key.DirectionUp -> when {
            row > 0 -> go(f - cols)
            StyleNav.top.isNotEmpty() -> ctx.enterZone(StyleNav.Zone.TOP)
            else -> ctx.reach(true)
        }
        Key.DirectionDown -> when {
            row >= lastRow -> ctx.reach(false)
            f + cols < count -> go(f + cols)
            // The row below is shorter: its last game.
            else -> go(count - 1)
        }
        Key.DirectionLeft -> when {
            col > 0 -> go(f - 1)
            // Into the panel only on a fresh press a moment after landing on the first column (as the other layouts do,
            // update 130), so a held ◀ or a quick second press doesn't shoot past the game into the buttons.
            StyleNav.side.isNotEmpty() -> if (ctx.first && StyleNav.dirAt - StyleNav.movedAt > 280) ctx.enterZone(StyleNav.Zone.SIDE) else ctx.take()
            // Update 156: Endless on, ◀ on the first game: on round to the last game (one step back, see LibraryGrid).
            f == 0 && libraryLoops(count) -> go(count - 1, -1)
            else -> go(f - 1)
        }
        // ▶ on the last column carries on to the first game of the next row.
        // Update 156: Endless on, ▶ on the last game: on round to the first game (one step on: the grid carries on
        // with the games again, see LibraryGrid).
        Key.DirectionRight -> if (f == count - 1 && libraryLoops(count)) go(0, 1) else go(f + 1)
        else -> false
    }
}

/** Update 156: Endless on for the Library panel (set as it draws) and at least two games. */
private fun libraryLoops(count: Int): Boolean = StyleLoop.on && count >= 2

/** The categories as tabs along the top: the one you're in lit (with its game count), L2 / R2 at the ends. */
@Composable
private fun LibraryTabs(c: StyleCtx, compact: Boolean, modifier: Modifier) {
    val step by rememberUpdatedState(c.actions.category)
    val open by rememberUpdatedState(c.actions.openCategory) // (894, D906: a picked tab opens, also an empty one)
    val stopNow by rememberUpdatedState(c.stop)
    val single = c.stop < 0 || c.stops.isEmpty()
    val singleNow by rememberUpdatedState(single)
    val tabs: List<Pair<String, ImageVector>> = if (single) listOf(c.categoryLabel to Icons.Filled.Apps) else c.stops.map { it.label to it.icon }
    CategoryTitle.Native() // (Update 212: the layout's own category title.)
    val current = if (single) 0 else c.stop
    val inTop = StyleNav.zone == StyleNav.Zone.TOP
    // The tab the D-pad is on while up there, else the category you're in: that one is kept in view.
    val lit = (if (inTop) StyleNav.index else current).coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
    val accent = ShelfTheme.accent
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        LibraryHint("L2", compact) { step(-1) }
        Spacer(Modifier.width(6.dp))
        // (Update 294: whole tabs only, "+N ›" for the rest, the lit one always whole — WholeChipRow.)
        WholeChipRow(tabs.size, lit, Modifier.weight(1f), spacing = if (compact) 2.dp else 4.dp, hintSize = if (compact) 11.sp else 12.sp) { t ->
                val (label, icon) = tabs[t]
                val here = t == current
                val dpad = inTop && StyleNav.index == t
                val shape = RoundedCornerShape(50)
                Column(
                    Modifier
                        .clip(shape)
                        .background(if (dpad) Color.White.copy(alpha = 0.16f) else if (here) accent.copy(alpha = 0.16f) else Color.Transparent)
                        .border(if (dpad) 2.dp else 0.dp, if (dpad) accent else Color.Transparent, shape)
                        .pointerInput(t) {
                            detectTapGestures {
                                StyleNav.tapped(StyleNav.Zone.TOP, t)
                                if (singleNow) step(1) else if (t != stopNow && stopNow >= 0) open(t - stopNow)
                            }
                        }
                        .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 3.dp else 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = if (here) accent else Color.White.copy(alpha = 0.6f), modifier = Modifier.size(if (compact) 12.dp else 14.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            label, color = Color.White.copy(alpha = if (here || dpad) 1f else 0.8f), fontSize = if (compact) 12.sp else 14.sp,
                            fontWeight = if (here) FontWeight.Bold else FontWeight.Medium, maxLines = 1, softWrap = false,
                            style = nameTextStyle(NameBackdrop.SHADOW)
                        )
                        if (here) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                c.games.size.toString(), color = accentOnGround(accentOnPicture(accent)), fontSize = if (compact) 10.sp else 12.sp, fontWeight = FontWeight.SemiBold,
                                maxLines = 1, softWrap = false, style = groundEdge() // (887, D870)
                            )
                        }
                    }
                    // A thin accent line under the category you're in.
                    Box(Modifier.padding(top = 2.dp).width(if (here) 22.dp else 0.dp).height(2.dp).clip(RoundedCornerShape(1.dp)).background(accent))
                }
        }
        Spacer(Modifier.width(6.dp))
        LibraryHint("R2", compact) { step(1) }
    }
}

/** The small L2 / R2 hint at either end of the tabs (a tap steps the category too). */
@Composable
private fun LibraryHint(text: String, compact: Boolean, onTap: () -> Unit) {
    val tap by rememberUpdatedState(onTap)
    val shape = RoundedCornerShape(6.dp)
    Box(
        Modifier.clip(shape).background(Color.Black.copy(alpha = 0.35f)).border(1.dp, Color.White.copy(alpha = 0.35f), shape)
            .pointerInput(Unit) { detectTapGestures { tap() } }
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        // (674o, KONKR x1.3 k674n: "R2" sat 6 px high in its chip - a Text's line box keeps room for descenders under capitals.
        // The shared InkGlyph centres the letters' own ink; the size still follows the font scale (sp -> dp here).)
        val ts = with(androidx.compose.ui.platform.LocalDensity.current) { (if (compact) 10.sp else 11.sp).toDp() }
        InkGlyph(text, Color.White.copy(alpha = 0.85f), ts)
    }
}

/**
 * The panel on the left: the game you're on (its picture, name, console, three small boxes and a few lines about it)
 * swapping in as you move, with Play and Details pinned at the bottom so they never jump.
 */
@Composable
private fun LibraryPanel(c: StyleCtx, g: Game, compact: Boolean, roomy: Boolean, modifier: Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.stylePanel(Features.PanelLook.DARK, 0.92f, shape)) {
        GameContent(
            targetState = g, label = "libraryPanel", transitionSpec = { gameSwap() },
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { shown -> LibraryPanelInfo(c, shown, compact, roomy) }
        LibraryButtons(c, g, compact)
    }
}

@Composable
private fun LibraryPanelInfo(c: StyleCtx, g: Game, compact: Boolean, roomy: Boolean) {
    val titles = LocalTitleOptions.current
    val open by rememberUpdatedState(c.actions.open)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // (818, RP Nova x1.3: the texts left the picture 30 dp - a dot. Where they take most of a low panel the picture stands beside
        // the name instead of over it.)
        val low = maxHeight < LIB_LOW_PANEL * androidx.compose.ui.platform.LocalDensity.current.fontScale
        // The game's backdrop, faint, fading out down the top of the panel (a PC library's header).
        c.backdrop(g)?.let { url ->
            Box(Modifier.fillMaxWidth().fillMaxHeight(0.55f).then(Modifier.clipToBounds())) {
                AsyncImage(url, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().slowZoom(g.stableKey).graphicsLayer { alpha = 0.32f })
                // (Update 151: fades into the panel's own dark, which now takes the theme's colour — see stylePanel.)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, themeDark(Color(0xFF0A0E15))))))
            }
        }
        Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 8.dp else 12.dp)) {
            // The picture in the layout's own artwork, as the grid draws it.
            // (Update 230, #25: Spines and the wide looks showed a plain cropped cover here, unlike the grid — now
            // StyleArt for every look: wide art at its own shape, a spine standing in a cover-shaped slot.)
            val aspect = if (spinesOn(c.type)) 0.72f else styleAspect(c.type)
            @Composable fun Picture(m: Modifier) = BoxWithConstraints(
                m.pointerInput(g.stableKey) { detectTapGestures { open() } }, contentAlignment = Alignment.Center
            ) {
                val w = minOf(maxWidth, maxHeight * aspect)
                // (849: the count is in the panel right under it, and on the game in the grid)
                val card = LocalCardLook.current
                androidx.compose.runtime.CompositionLocalProvider(LocalCardLook provides remember(card) { card.copy(achievementsOnCards = false) }) {
                    StyleArt(c, g, Modifier.size(w, w / aspect), corner = 10.dp, nameBeside = true, alone = true) // (809, D445: the panel's title beside it)
                }
            }
            // (896, D916: beside the picture the name takes what the console's line leaves - three lines of it pushed that line half out)
            @Composable fun Names(name: Modifier) {
                FitText(
                    titles.display(g.name), color = Color.White, maxSize = if (compact || low) 15.sp else 19.sp, minSize = if (low) 10.sp else 11.sp,
                    maxLines = if (low) 3 else 2, fontWeight = FontWeight.Bold, wholeWords = low, slideWhenCut = true, reserve = !low, modifier = name.nameStopsAtParts()
                )
                // (810 gallery, x1.3: the official name slid - its short name where it doesn't fit, as Night / Hero)
                FullTextOrShort(
                    titles.console(g.platform), com.shelf.launcher.data.ConsoleNames.short(g.platform), color = accentOnDark(),
                    fontSize = if (compact) 10.sp else 12.sp, fontWeight = FontWeight.SemiBold
                )
            }
            if (low) Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Picture(Modifier.weight(0.42f).fillMaxHeight())
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(0.58f)) { Names(Modifier.weight(1f, fill = false)) }
            } else {
                // The picture, as big as the room left over allows (a tap opens the game's window).
                Picture(Modifier.weight(1f).fillMaxWidth())
                Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
                Names(Modifier)
            }
            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))
            LibraryStats(c, g, compact, few = this@BoxWithConstraints.maxHeight < 100.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale) // (894: the largest text left the name half a line)
            // A few lines about the game, where there's room.
            val summary = c.state.metadata[g.stableKey]?.summary?.trim()?.takeIf { it.isNotEmpty() }
            // (830: its room, the bar's and the name's second line are kept - the cover grew and shrank with every game)
            if (!compact) SteadyPart(summary != null, keep = c.anyStories) {
                // (948: a story longer than its two or three lines slid past as one - now its lines stand and roll up slowly, as in the other layouts.)
                val storyH = with(androidx.compose.ui.platform.LocalDensity.current) { (15.sp * (if (roomy) 3 else 2)).toDp() }
                RollingStory(summary.orEmpty(), Color.White.copy(alpha = 0.72f), 11.sp, 15.sp, storyH, Modifier.padding(top = 8.dp).fillMaxWidth())
            }
        }
    }
}

/** Time played, achievements (earned / total with a thin bar) and last played: three small boxes, or three lines when narrow. */
@Composable
private fun LibraryStats(c: StyleCtx, g: Game, compact: Boolean, few: Boolean = false) {
    val played = stylePlaytime(c.playtime(g), c.lastPlayed(g) != null)
    val progress = c.progress(g)
    val ach = progress?.let { "${it.first} / ${it.second}" } ?: "None"
    val last = c.lastPlayed(g)?.let { lastPlayedLabel(it) } ?: "Never"
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 250.dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LibraryStatBox("PLAY TIME", played, null, compact, Modifier.weight(1f))
                LibraryStatBox("ACHIEVEMENTS", ach, progress, compact, Modifier.weight(1f), bar = c.anyAchievements)
                LibraryStatBox("LAST PLAYED", last, null, compact, Modifier.weight(1f))
            }
        } else {
            // A narrow panel (small screens): one line each, label left, value right.
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.07f))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                LibraryStatLine("PLAY TIME", played)
                LibraryStatLine("ACHIEVEMENTS", ach)
                SteadyPart(progress != null, keep = c.anyAchievements) { LibraryBar(progress ?: (0 to 1)) }
                if (!few) LibraryStatLine("LAST PLAYED", last)
            }
        }
    }
}

@Composable
private fun LibraryStatBox(label: String, value: String, progress: Pair<Int, Int>?, compact: Boolean, modifier: Modifier, bar: Boolean = false) {
    Column(
        modifier.clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 7.dp, vertical = if (compact) 4.dp else 6.dp)
    ) {
        FullText(label, color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        // (810, D474 - KONKR / RP Classic x1.3 on 808: 'Never played' slid in its stat box (127 px of 143). Two whole-word lines
        // before any slide.)
        FitText(value, color = Color.White, maxSize = if (compact) 11.sp else 12.sp, minSize = 8.sp, maxLines = 2, fontWeight = FontWeight.SemiBold, wholeWords = true, slideWhenCut = true)
        SteadyPart(progress != null, keep = bar) { Box(Modifier.padding(top = 3.dp)) { LibraryBar(progress ?: (0 to 1)) } }
    }
}

@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun LibraryStatLine(label: String, value: String) {
    // (810 gallery, KONKR x1.3: 'Never played' slid beside its label in the narrow panel. Label left, value right while both fit;
    // else the value takes the next line, whole.)
    androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
            modifier = Modifier.padding(end = 6.dp).align(Alignment.CenterVertically))
        FullText(value, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, textAlign = TextAlign.End)
    }
}

/** The thin achievements bar (gold once mastered). */
@Composable
private fun LibraryBar(progress: Pair<Int, Int>) {
    val (earned, total) = progress
    val share = if (total > 0) (earned.toFloat() / total).coerceIn(0f, 1f) else 0f
    Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.18f))) {
        Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(if (earned >= total) com.shelf.launcher.ui.theme.Ds.gold else ShelfTheme.accent))
    }
}

/** Play (accent) and Details, stacked: the panel's buttons (◀ from the first column, ▲ ▼ between them). */
@Composable
private fun LibraryButtons(c: StyleCtx, g: Game, compact: Boolean) {
    val play by rememberUpdatedState(c.actions.play)
    val open by rememberUpdatedState(c.actions.open)
    val game by rememberUpdatedState(g)
    Column(
        Modifier.fillMaxWidth().padding(start = if (compact) 8.dp else 12.dp, end = if (compact) 8.dp else 12.dp, bottom = if (compact) 8.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)
    ) {
        LibraryButton("Play", Icons.Filled.PlayArrow, primary = true, on = StyleNav.on(StyleNav.Zone.SIDE, 0), compact = compact) {
            StyleNav.tapped(StyleNav.Zone.SIDE, 0); play(game)
        }
        LibraryButton("Details", Icons.Filled.Info, primary = false, on = StyleNav.on(StyleNav.Zone.SIDE, 1), compact = compact) {
            StyleNav.tapped(StyleNav.Zone.SIDE, 1); open()
        }
    }
}

@Composable
private fun LibraryButton(label: String, icon: ImageVector, primary: Boolean, on: Boolean, compact: Boolean, onTap: () -> Unit) {
    val tap by rememberUpdatedState(onTap)
    val accent = ShelfTheme.accent
    val shape = RoundedCornerShape(8.dp)
    val ink = if (primary) onAccentColor() else Color.White
    Row(
        Modifier.fillMaxWidth().height(if (compact) 32.dp else 38.dp)
            .graphicsLayer { val s = if (on) 1.03f else 1f; scaleX = s; scaleY = s }
            .clip(shape)
            .background(if (primary) accent else Color.White.copy(alpha = if (on) 0.2f else 0.1f))
            .border(if (on) 2.dp else 1.dp, if (on) Color.White else Color.White.copy(alpha = if (primary) 0f else 0.22f), shape)
            .pointerInput(Unit) { detectTapGestures { tap() } },
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = ink, modifier = Modifier.size(if (compact) 16.dp else 18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = ink, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
    }
}

/**
 * The category's games as a grid (only the rows near the screen are composed). It glides up / down with the Moving
 * between games speed so the game you're on keeps about half a row of the games above and below it in view.
 */
@Composable
private fun LibraryGrid(c: StyleCtx, modifier: Modifier) {
    val keys = remember(c.games) { gameKeys(c.games) }
    val glide = Features.rowGlide.state.value
    // Spines would make cells many times taller than wide: they stand in a cell twice as tall as wide instead.
    val aspect = if (spinesOn(c.type)) 0.5f else styleAspect(c.type).coerceIn(0.5f, 1.9f)
    val corner = LocalCardLook.current.cornerDp.coerceAtMost(12).dp
    val inGames = StyleNav.zone == StyleNav.Zone.GAMES
    val density = LocalDensity.current
    BoxWithConstraints(modifier) {
        // The layout's game size (Small / Medium / Large) gives fewer, bigger games per row or more, smaller ones;
        // never so many that a game is narrower than a thumb.
        val k = GameSize.scale(HomeLayout.LIBRARY).coerceAtLeast(0.5f)
        val maxCols = (maxWidth / 64.dp).toInt().coerceAtLeast(2)
        val cols = (Features.libCols.state.value / k).roundToInt().coerceIn(2, maxCols)
        SideEffect { LibraryNav.cols = cols }
        val vGap = if (maxHeight < 300.dp) 8.dp else 12.dp
        val pad = 10.dp
        val gapPx = with(density) { vGap.toPx() }
        // Update 156: Endless on (and more than one row of games): the games repeat down the grid, each round starting
        // on a new row, and the place you're on counts on round (libraryKey's steps, the ends included),
        // so going from the last game to the first just carries on a row down, like any ▶ — nothing jumps back up.
        val n = c.games.size
        // (Update 226, #105: only with more games than the screen shows at once — with more than one row but fewer than
        // a screenful, the next round's rows showed the same games again under the first ones.)
        val cellH = (maxWidth - pad * 2 - 10.dp * (cols - 1)) / cols / aspect + 20.dp
        val shownRows = ((maxHeight + vGap) / (cellH + vGap)).toInt() + 2
        val loop = loopRowOn(c) && n > cols * shownRows
        val tap = remember { LoopTap() }
        // (Update 156, review: counted by the exact steps libraryKey made, StyleLoop.walked.)
        val v = rememberWalkedPlace(c.focus, n, loop, StyleLoop.walked, c.games, tap)
        // One round of the grid: its games and the empty cells that fill out its last row.
        val stride = ((n + cols - 1) / cols).coerceAtLeast(1) * cols
        val total = if (loop) stride * LOOP_COPIES else n
        val half = LOOP_COPIES / 2
        val focusCell = if (loop) ((half + Math.floorDiv(v, n)) * stride + v.mod(n)).coerceIn(0, total - 1) else c.focus
        val state = rememberLazyGridState(initialFirstVisibleItemIndex = ((focusCell / cols) - 1).coerceAtLeast(0) * cols)
        // (896, D916: on a low screen the row above and yours don't both fit - the grid then stands with yours whole at its foot, as the Grid does.)
        fun standAt(row: Int): Pair<Int, Int> {
            val info = state.layoutInfo
            val h = info.visibleItemsInfo.firstOrNull()?.size?.height ?: 0
            val room = info.viewportEndOffset - with(density) { pad.toPx() }
            return (row - 1).coerceAtLeast(0) * cols to if (h == 0 || row <= 0) 0 else (h * 2 + gapPx - room).coerceIn(0f, h + gapPx).roundToInt()
        }
        StandAtOnce({ standAt(focusCell / cols) }, state::requestScrollToItem) // (871, D823)
        // The games and the games per row the grid was last moved for: when either changes (a new category, Small /
        // Large) the positions the grid last laid out belong to the old ones, so they can't be glided from.
        val shownFor = remember { arrayOfNulls<Any>(1) }
        /** How far the grid has to move for cell [f] (null: far away, straight there). */
        fun deltaTo(f: Int): Float? {
            val row = f / cols
            val lastRow = (total - 1) / cols
            val info = state.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.index == f }
            val near = info.visibleItemsInfo.firstOrNull() ?: return null
            val nearRow = near.index / cols
            if (item == null && kotlin.math.abs(row - nearRow) > 3) return null
            val h = (item ?: near).size.height
            val step = h + gapPx
            // A game just off the screen (a held ▲ ▼ outrunning the glide): where it is worked out from the first game
            // on screen (every row is as tall), so it still glides there instead of jumping.
            val top = item?.offset?.y?.toFloat() ?: (near.offset.y + (row - nearRow) * step)
            // Back on the top row: all the way up (the top row sits at 0 then).
            if (row == 0) return top
            val bottom = top + h
            val end = info.viewportEndOffset - with(density) { pad.toPx() }
            val topLimit = (end - h).coerceIn(0f, step * 0.45f) // (896, D916: never so much of the row above that yours isn't whole)
            val bottomLimit = end - (if (row < lastRow) step * 0.45f else 0f)
            return when {
                top < topLimit -> top - topLimit
                // (Never so far that the game's top goes above the limit, on a screen too short for both.)
                bottom > bottomLimit -> minOf(bottom - bottomLimit, top - topLimit).coerceAtLeast(0f)
                else -> 0f
            }
        }
        // (896, D915: a held step stands there at once - the same place its glide would have reached.)
        val held = rememberHeldStep(focusCell) {
            val by = deltaTo(focusCell)
            val near = state.layoutInfo.visibleItemsInfo.firstOrNull()
            if (by == null || near == null) standAt(focusCell / cols).let { (i, off) -> state.requestScrollToItem(i, off) }
            else if (kotlin.math.abs(by) > 0.5f) {
                val step = near.size.height + gapPx
                val at = ((near.index / cols) * step - near.offset.y + by).coerceAtLeast(0f)
                val r = (at / step).toInt()
                state.requestScrollToItem((r * cols).coerceAtMost(total - 1), (at - r * step).roundToInt())
            }
        }
        LaunchedEffect(focusCell, cols, keys, loop) {
            // (Update 156: the cell you're on, which with Endless is in one of the rounds.)
            val f = focusCell
            if (f < 0 || f >= total) return@LaunchedEffect
            val sig = Triple(keys, cols, loop)
            val fresh = shownFor[0] != sig
            shownFor[0] = sig
            if (!fresh && held.took(f)) return@LaunchedEffect
            val delta = if (fresh) null else deltaTo(f)
            if (delta == null) {
                // Far away (a new category, a jump): straight there, a row of context above it.
                standAt(f / cols).let { (i, off) -> state.scrollToItem(i, off) }
                return@LaunchedEffect
            }
            val spec = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = if (StepPace.held()) maxOf(glide.stiffness, HELD_PULL) else glide.stiffness)
            if (kotlin.math.abs(delta) > 0.5f) state.animateScrollBy(delta, spec)
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols), state = state,
            modifier = Modifier.fillMaxSize().categorySlide(),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(vGap),
            // Room for the glow round the edge games.
            contentPadding = PaddingValues(pad)
        ) {
            // Update 156: with Endless, cell i shows game i % stride of its round (the cells past the last game are empty).
            items(total, key = { i -> if (loop) { val j = i % stride; if (j < n) "${keys[j]}#${i / stride}" else "pad#$i" } else keys[i] }) { i ->
                val j = if (loop) i % stride else i
                if (j < n) {
                    LibraryTile(
                        c, j, aspect, corner, inGames, on = i == focusCell, column = i % cols, cols = cols,
                        // A tap picks the round that was tapped (so the grid doesn't run off to another one).
                        onPick = if (loop) ({ tap.virtual = (i / stride - half) * n + j }) else null
                    )
                } else {
                    Spacer(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** 818: a Library panel whose info part is lower than this (times the text size) puts the picture beside the name. */
private val LIB_LOW_PANEL = 200.dp

/** 818: a Library grid tile narrower than this gives its name two lines. */
private val LIB_NARROW_TILE = 96.dp

/** 855: a still narrower one (Box library, six to a row) three - "Castlevania: Symphony of the Night" stood cut on one line. */
private val LIB_TINY_TILE = 74.dp

/** One game in the grid: its card art, lifted and lit when you're on it, its name under it. */
@Composable
private fun LibraryTile(
    c: StyleCtx, i: Int, aspect: Float, corner: Dp, inGames: Boolean,
    // Update 156: with Endless only the cell you're on (not every round of the game) is lit; [onPick] runs before a tap selects.
    on: Boolean = i == c.focus, onPick: (() -> Unit)? = null,
    /** Update 329: its column, so a disc / cartridge sticking out to the right tucks behind the next game. */
    column: Int = 0, cols: Int = 1
) {
    val g = c.games[i]
    val sel = on && inGames
    val select by rememberUpdatedState(c.actions.select)
    val open by rememberUpdatedState(c.actions.open)
    val pick by rememberUpdatedState(onPick) // (Update 156)
    val lift by styleLiftState(sel)
    // Only the game you're on runs the focus pulse, so the rest of the grid stays still.
    val pulse = if (sel) rememberFocusPulseState(animate = !LocalLiteEffects.current && LocalCardLook.current.focusEffect != FocusEffect.NONE) else null
    val titles = LocalTitleOptions.current
    // (Update 329, seen on the AYN Thor: with Case + media each disc sticks out of its case to the right and was drawn over
    // the next game's case — each game now sits a little above the one on its left, the one you're on above all.)
    Column(Modifier.zIndex(if (on) 1f else column / (cols + 1f))) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(aspect)
                .graphicsLayer {
                    val s = 1f + 0.06f * lift
                    scaleX = s; scaleY = s
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
                .then(if (on) Modifier.focusedCard() else Modifier)
                .pointerInput(i) {
                    detectTapGestures {
                        // A tap brings the D-pad back to the games too.
                        if (StyleNav.zone != StyleNav.Zone.GAMES) StyleNav.leave()
                        if (i == GridHome.focus) open() else { pick?.invoke(); select(i) } // (Update 156: pick)
                    }
                }
        ) {
            StyleArt(c, g, Modifier.fillMaxSize(), corner = corner, focused = sel, fx = pulse, ring = ShelfTheme.accent, nameBeside = true) // (829: its name stands under it)
            // The D-pad is up in the tabs or in the panel: the game you're on keeps a quieter outline.
            if (on && !sel) Box(Modifier.matchParentSize().border(1.5.dp, ShelfTheme.accent.copy(alpha = 0.6f), uiRounded(corner)))
        }
        Spacer(Modifier.height(4.dp))
        // (818, RP Nova - 5 columns beside the panel on a 640 dp screen: every name slid in a 70 dp tile ('stlevania: Symp'). A narrow
        // tile gives its name two whole-word lines, still on the games you're not on; a wide one keeps its one line.
        // 835, D610: a wide one's too - eight long names slid at once; the one you're on still slides to show it whole.)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val narrow = maxWidth < LIB_NARROW_TILE
            FullText(
                // (842, D706 - Flip 2, a nearly white picture: the paler orange was 1.5 : 1 on it. The one you're on is told by its frame, bold
                // and full white, whose dark edge reads on any picture.)
                titles.display(g.name), color = if (on) Color.White else Color.White.copy(alpha = 0.92f), fontSize = 11.sp,
                fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, maxLines = if (maxWidth < LIB_TINY_TILE) 3 else if (narrow) 2 else 1,
                lineHeight = if (narrow) 13.sp else androidx.compose.ui.unit.TextUnit.Unspecified, wholeWords = narrow, still = !on,
                style = nameTextStyle(NameBackdrop.SHADOW), modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Settings › Home › Layout options (Library panel). */
@Composable
internal fun LibrarySettings() {
    LongNote("Like a PC game library: the game you're on at the left, the others as a grid beside it. In a panel on the left (its cover, time played, achievements, last played, a few lines about it, Play and Details), the category's games as a grid on the right, and the categories as tabs along the top. ▲ ▼ ◀ ▶ move in the grid, ◀ from the first column reaches Play and Details, ▲ from the top row the tabs (L2 / R2 change the category too).")
    Spacer(Modifier.height(10.dp))
    Text("Games per row", color = ShelfTheme.textMuted, fontSize = 12.sp)
    Spacer(Modifier.height(6.dp))
    // Chips rather than a slider: the slider's D-pad steps are 5 at a time, too coarse for 3–8.
    ChipFlow { (3..8).forEach { n -> Chip("$n", accent = n == Features.libCols.state.value) { Features.libCols.value = n } } }
    Spacer(Modifier.height(12.dp))
    SwitchRow(
        Icons.Filled.ViewModule, "Game panel on the left",
        "The game you're on with its cover, time played, achievements and Play / Details. Off: the grid fills the width.",
        Features.libPanel.state.value, { Features.libPanel.value = it }
    )
    Spacer(Modifier.height(8.dp))
    SwitchRow(
        Icons.Filled.Tab, "Category tabs along the top",
        "Every category as a tab, the one you're in lit with its game count. ▲ from the top row goes up to them.",
        Features.libTabs.state.value, { Features.libTabs.value = it }
    )
    Spacer(Modifier.height(8.dp))
}
