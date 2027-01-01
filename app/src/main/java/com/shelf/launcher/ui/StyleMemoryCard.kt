package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.Ps2BrowserStyle
import com.shelf.launcher.data.Ps2Icons
import com.shelf.launcher.data.SaveCapsules
import com.shelf.launcher.data.SourceType
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Update 330: Memory card (2000) — the games as save icons on a memory-card screen, in Voltcap's own drawing.
 *
 * A neutral grey (or grey-blue) screen lit from above; the category as the card's name top left with how many games are
 * on it, the game you're on top right (its save's own two-line title where it has one, in yellow) with its console,
 * time played and achievements under it. The games float in loose rows of small icons: the one you're on lifts,
 * brightens with a soft light behind it and turns (or sways); blue arrows show more rows above / below; button hints at
 * the bottom.
 *
 * Each icon is, in this order: the PS2 game's own save icon — its 3D model read (only read) from your memory cards
 * (Ps2Icons, the Save Vault's reader); else the game's icon / logo (your pick, the artwork's logo, the app's icon); else
 * a small disc printed with its cover (disc consoles) or a little box of its cover; else a plain memory-card symbol.
 * Nothing drawn here is ever called the save's icon unless it is (the game window says "Save icon from your memory card"
 * only then).
 *
 * D-pad / stick: ◀ ▶ ▲ ▼ through the icons (the rows scroll), A the game window, L2 / R2 the next card (category);
 * Endless goes round from the last icon to the first. Touch: tap an icon to pick it, tap it again to open it, drag up /
 * down to scroll.
 */

/** Update 330: how many icons a row holds right now (set as the layout draws, read by its key handler). */
internal object MemCardNav {
    @Volatile var cols: Int = 6
}

internal val McYellow = Color(0xFFF6DA4E)
private val McArrow = Color(0xFF2E63E6)
internal val McShadow = Shadow(Color.Black.copy(alpha = 0.75f), Offset(1.5f, 1.5f), 3f)

/** Update 330: the screen behind the icons (Layout options › Background; Your theme: nothing drawn here). */
@Composable
internal fun MemCardBackdrop(modifier: Modifier) {
    val back = Features.mcBack.state.value
    if (back == Features.McBack.THEME) return
    val blue = back == Features.McBack.BLUE
    val centre = if (blue) Color(0xFFC6CFDC) else Color(0xFFCBCCCF)
    val mid = if (blue) Color(0xFF8B96A8) else Color(0xFF909297)
    val edge = if (blue) Color(0xFF3C4556) else Color(0xFF444649)
    Canvas(modifier) {
        drawRect(Brush.radialGradient(listOf(centre, mid, edge), center = Offset(size.width * 0.5f, size.height * 0.38f), radius = max(size.width, size.height) * 0.78f))
        // The light from above, and a little shade at the floor.
        drawRect(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.12f), 0.35f to Color.Transparent))
        drawRect(Brush.verticalGradient(0.72f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.2f)))
    }
}

internal fun memCardOwnsBackground(): Boolean = Features.mcBack.state.value != Features.McBack.THEME

/** Update 330: the Memory card layout. */
@Composable
internal fun StyleMemoryCard(c: StyleCtx, modifier: Modifier = Modifier) {
    val loop = loopRowOn(c)
    SideEffect {
        StyleNav.side = emptyList()
        StyleNav.top = emptyList()
        StyleNav.bar = emptyList()
        StyleLoop.on = loop
    }
    val context = LocalContext.current
    val saveIcons = Features.mcSaveIcons.state.value
    // The saves already on this device (read only, no network): their icons. Once per run, only with PS2 games around.
    LaunchedEffect(saveIcons, c.state.games.size) {
        if (saveIcons && c.state.games.any { Ps2BrowserStyle.isPs2(it.platform) }) {
            runCatching { SaveCapsules.refreshLocal(context, c.state.games, c.state.lastPlayedAt) }
        }
    }
    val caps by SaveCapsules.all.collectAsState()
    val refs = remember(caps, saveIcons) {
        if (!saveIcons) emptyMap() else caps.mapNotNull { cap ->
            if (!Ps2BrowserStyle.isPs2(cap.game.platform)) null else ps2RefsOf(cap).takeIf { it.isNotEmpty() }?.let { cap.game.stableKey to it }
        }.toMap()
    }
    // Plain if / else, never an early return out of the layout.
    if (c.games.isEmpty()) StyleEmpty(modifier) else MemCardScreen(c, refs, modifier)
}

/** One save icon, looked up: its 3D model and what its icon.sys says (title, colours). */
/** [fromDb]: the icon is PS2IODB's for this game, not one of its saves on this device (its title isn't shown as the save's). */
private class McSave(val mesh: Ps2IconMesh?, val sys: Ps2Icons.IconSys?, val fromDb: Boolean = false)

/**
 * The first readable save icon of [refs]; with none, PS2IODB's icon for [game] (Layout options › Icons from PS2IODB).
 * Cached by Ps2Icons / Ps2IconDb; loaded off the main thread.
 */
@Composable
private fun rememberMcSave(refs: List<Ps2SaveRef>?, game: Game?): McSave? {
    val context = LocalContext.current
    val version = Ps2Icons.version.intValue
    val db = Features.mcDbIcons.state.value && Features.mcSaveIcons.state.value && game != null &&
        com.shelf.launcher.data.Ps2BrowserStyle.isPs2(game.platform)
    val slug = remember(game?.stableKey, db) { if (db && game != null) com.shelf.launcher.data.Ps2IconDb.slugFor(context, game) else null }
    if (refs.isNullOrEmpty() && slug == null) return null
    val initial = remember(refs, slug) {
        refs?.firstNotNullOfOrNull { r -> Ps2Icons.cached(r.id)?.takeIf { it.icon != null } }?.let { it to false }
            ?: slug?.let { com.shelf.launcher.data.Ps2IconDb.cached(it) }?.let { it to true }
    }
    val parsed by produceState(initial, refs, version, slug) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            var firstSys: Ps2Icons.Parsed? = null
            for (r in refs.orEmpty().take(6)) {
                val p = runCatching { Ps2Icons.load(context, r.id) }.getOrNull()
                if (p?.icon != null) return@withContext p to false
                if (firstSys == null && p?.sys != null) firstSys = p
            }
            slug?.let { s -> runCatching { com.shelf.launcher.data.Ps2IconDb.load(context, s) }.getOrNull() }?.takeIf { it.icon != null }?.let { return@withContext it to true }
            firstSys?.let { it to false }
        }
    }
    val icon = parsed?.first?.icon
    val mesh = remember(icon) { icon?.let { runCatching { Ps2IconMesh(it) }.getOrNull() }?.takeIf { it.ok } }
    if (mesh == null && parsed?.first?.sys == null) return null
    return McSave(mesh, parsed?.first?.sys, parsed?.second == true)
}

/** A stable small number per game (its loose place in the row). */
private fun mcJitter(key: String, salt: Int): Float {
    var h = salt * 31 + 7
    for (ch in key) h = h * 131 + ch.code
    return ((h ushr 1) % 1000) / 1000f - 0.5f
}

@Composable
private fun MemCardScreen(c: StyleCtx, refs: Map<String, List<Ps2SaveRef>>, modifier: Modifier) {
    val select by rememberUpdatedState(c.actions.select)
    val open by rememberUpdatedState(c.actions.open)
    val latestFocus by rememberUpdatedState(c.focus)
    val animate = rememberAnimationsEnabled()
    val lite = LocalLiteEffects.current
    val active = rememberIsActive()
    val windowOpen = GamePopup.game != null
    val sizePref = Features.mcSize.state.value
    val spacing = Features.mcSpacing.state.value
    val loose = Features.mcArrange.state.value == Features.McArrange.LOOSE
    val depth = Features.mcDepth.state.value
    val selMode = Features.mcSelected.state.value
    val showHints = Features.mcHints.state.value
    val floatOn = Features.mcFloat.state.value && animate && !lite && active && !windowOpen && !HomeIdle.calm
    val count = c.games.size
    val focus = c.focus.coerceIn(0, count - 1)
    val density = LocalDensity.current
    val clock = rememberGcClock(floatOn, 1f, 40)

    BoxWithConstraints(modifier.fillMaxSize()) {
        // (894, D908, the largest text: the lines under both names were cut - the header is as tall as its words under the clock.)
        val words = maxOf(reservedLinesHeight(20.sp, fontWeight = FontWeight.SemiBold) + reservedLinesHeight(14.sp),
            (LocalStatusLane.current.reach - 6.dp).coerceAtLeast(0.dp) + reservedLinesHeight(18.sp, 20.sp, FontWeight.Bold) + reservedLinesHeight(12.sp)) + 14.dp
        val headerH = maxOf((maxHeight * 0.2f).coerceIn(64.dp, 108.dp), minOf(words, maxHeight * 0.32f))
        val hintsH = if (showHints) 30.dp else 10.dp
        val areaW = maxWidth
        val areaH = (maxHeight - headerH - hintsH).coerceAtLeast(60.dp)
        val cols = (areaW / sizePref.cell.dp).toInt().coerceIn(3, 12)
        SideEffect { MemCardNav.cols = cols }
        val rows = (count + cols - 1) / cols
        val baseH = minOf(areaW / cols * 0.82f, areaH)
        val visRows = floor(areaH / baseH).toInt().coerceAtLeast(1)
        // (847: a card with only a few games - its rows stand in the middle, a single row a little bigger; they sat in the top
        // left corner of an empty card.)
        val grow = mcFew(count, cols, visRows)
        val cellW = areaW / cols * grow
        val rowH = baseH * grow
        val leadX = if (rows == 1) (areaW - cellW * count) / 2 else 0.dp
        val leadY = if (rows < visRows) (areaH - rowH * rows) / 2 else 0.dp
        val focusRow = focus / cols
        // The first row in view: moves only as far as needed to keep the icon you're on in view.
        val topHolder = remember { intArrayOf(0) }
        var top = topHolder[0]
        if (focusRow < top) top = focusRow
        if (focusRow > top + visRows - 1) top = focusRow - visRows + 1
        top = top.coerceIn(0, max(0, rows - visRows))
        topHolder[0] = top
        val scroll = remember(CategorySlide.changes) { Animatable(top.toFloat()) }
        LaunchedEffect(top, animate) {
            if (animate && kotlin.math.abs(scroll.value - top) < 6f) scroll.glideOn(top.toFloat(), stepSpring(280)) // (851, D741)
            else scroll.snapTo(top.toFloat())
        }
        // As the home opens the icons come in one after another. (871, rule 14: not again for every category - the card stood empty for a moment.)
        val intro = remember { Animatable(if (animate) 0f else 1f) }
        LaunchedEffect(animate) {
            if (!animate) { intro.snapTo(1f); return@LaunchedEffect }
            intro.animateTo(1f, tween(620, easing = LinearEasing))
        }
        val firstRow by remember(scroll, rows) { derivedStateOf { floor(scroll.value).toInt().coerceAtLeast(0) } }
        val iconSize = cellW * spacing.icon
        val rowHPx = with(density) { rowH.toPx() }

        MemCardHeader(c, refs[c.game?.stableKey], headerH)

        // Update 341: room above the first row (over the header's foot) for the icon you're on to jump into — it was cut
        // off at the top edge there.
        val head = minOf(28.dp, headerH)
        val headPx = with(density) { head.toPx() }
        Box(
            Modifier.padding(top = headerH - head).width(areaW).height(areaH + head).clipToBounds()
                // The rows fade out at the top and bottom edges instead of being cut.
                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val f = (18.dp.toPx() / size.height).coerceIn(0.01f, 0.3f)
                    val ft = ((18.dp.toPx() + headPx) / size.height).coerceIn(0.01f, 0.4f)
                    // Update 341: only where rows are cut — on the first row the icon you're on jumped up into the fade
                    // and its top went see-through.
                    val topCut = scroll.value.coerceIn(0f, 1f)
                    val botCut = if (firstRow + visRows < rows) 1f else 0f
                    drawRect(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 1f - topCut), ft to Color.Black, 1f - f to Color.Black,
                            1f to Color.Black.copy(alpha = 1f - botCut)
                        ),
                        blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
                    )
                }
                .pointerInput(cols, count) {
                    var acc = 0f
                    detectVerticalDragGestures(onDragStart = { acc = 0f }) { change, dy ->
                        change.consume()
                        acc += dy
                        val step = rowHPx * 0.8f
                        while (acc <= -step) { acc += step; (latestFocus + cols).takeIf { it < count }?.let { select(it) } }
                        while (acc >= step) { acc -= step; (latestFocus - cols).takeIf { it >= 0 }?.let { select(it) } }
                    }
                }
        ) {
            val from = (firstRow - 1).coerceAtLeast(0)
            val to = min(rows - 1, firstRow + visRows + 1)
            for (r in from..to) {
                for (col in 0 until cols) {
                    val i = r * cols + col
                    if (i >= count) break
                    val g = c.games[i]
                    key(g.stableKey) {
                        val dx = if (loose) mcJitter(g.stableKey, 1) * cellW.value * 0.09f else 0f
                        val dy = if (loose) mcJitter(g.stableKey, 2) * rowH.value * 0.16f else 0f
                        val order = ((r - firstRow).coerceAtLeast(0) * cols + col)
                        McCell(
                            c, g, i, selected = i == focus, refs = refs[g.stableKey], iconSize = iconSize, iconW = minOf(cellW * 0.8f, iconSize * 1.45f),
                            depth = depth, selMode = selMode, clock = clock, floatOn = floatOn,
                            intro = intro, introDelay = (order * 0.035f).coerceAtMost(0.6f),
                            modifier = Modifier
                                .offset { IntOffset(((leadX.value + col * cellW.value + dx) * density.density).roundToInt(), ((leadY.value + (r - scroll.value) * rowH.value + dy) * density.density + headPx).roundToInt()) }
                                .size(cellW, rowH).qaLit(i == focus, g), // (775c: the walk's mark, after the transform so it moves with the piece - QA tests only)
                            onTap = { if (latestFocus == i) open() else select(i) }
                        )
                    }
                }
            }
            // More rows above / below: the card's blue arrows.
            val moreAbove = top > 0
            val moreBelow = top + visRows < rows
            val pulse = if (animate && !lite) rememberInfiniteTransition(label = "mcArrow").animateFloat(
                0.55f, 1f, infiniteRepeatable(tween(900), androidx.compose.animation.core.RepeatMode.Reverse), label = "mcArrowA"
            ) else null // (842, D717: read while drawing)
            if (moreAbove) McArrowMark(true, pulse, Modifier.align(Alignment.TopCenter).padding(top = 2.dp))
            if (moreBelow) McArrowMark(false, pulse, Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp))
        }
        if (showHints) McHints(Modifier.align(Alignment.BottomCenter).height(hintsH).padding(bottom = 6.dp))
    }
}

/** 847: how much bigger the icons of a card with one row of [count] games are, where [visRows] rows of [cols] fit. */
internal fun mcFew(count: Int, cols: Int, visRows: Int): Float =
    if (count !in 1..cols || visRows < 2) 1f else (cols.toFloat() / count).coerceIn(1f, 1.3f)

@Composable
private fun McArrowMark(up: Boolean, alpha: androidx.compose.runtime.State<Float>?, modifier: Modifier) {
    Canvas(modifier.size(22.dp, 13.dp).graphicsLayer { this.alpha = alpha?.value ?: 1f }) {
        val p = Path().apply {
            if (up) { moveTo(size.width / 2f, 0f); lineTo(size.width, size.height); lineTo(0f, size.height) }
            else { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2f, size.height) }
            close()
        }
        drawPath(p, McArrow)
    }
}

/** Top left: the card (category) and how many games are on it. Top right: the game you're on. */
@Composable
private fun MemCardHeader(c: StyleCtx, refs: List<Ps2SaveRef>?, height: Dp) {
    val g = c.game
    val titles = LocalTitleOptions.current
    val save = if (Features.mcTitle.state.value) rememberMcSave(refs, null) else null
    val outline = TextStyle(shadow = McShadow)
    // The card's name is the layout's own category label (no second title over it); R1 › Categories › Off takes it away.
    val caption = CategoryTitle.captionOn(c.state.appearance)
    if (caption) CategoryTitle.Native(null)
    // (791, Status Bar 2.0 - owner: "Memory Card: improve header readability and contrast": the white title and count, and the status
    // line above them, sat on the pale browser grey. A soft shade from the screen's top behind the header only, fading out under it.
    // 806: always - 2.0 is the status bar.)
    val shade = true
    Row(Modifier.fillMaxWidth().height(height)
        .then(if (shade) Modifier.drawBehind {
            val up = 24.dp.toPx()
            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.34f), Color.Black.copy(alpha = 0.16f), Color.Transparent),
                startY = -up, endY = size.height), topLeft = androidx.compose.ui.geometry.Offset(-14.dp.toPx(), -up),
                size = androidx.compose.ui.geometry.Size(size.width + 28.dp.toPx(), size.height + up))
        } else Modifier)
        .padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.Top) {
        // (790, Status Bar 2.0: the card's name keeps its room - a crowded status line compacts beside it instead of touching it.)
        if (!caption) Spacer(Modifier.weight(0.45f)) else Row(Modifier.weight(0.45f), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.statusHeaderLine(keepWidth = true, align = false), verticalAlignment = Alignment.CenterVertically) {
            GenericCardSymbol(Modifier.size(30.dp))
            Spacer(Modifier.width(8.dp))
            // (867, D773: a part beside it has its place from there on - a longer name shrinks, then slides)
            val parts = Features.overlayPartsFor(com.shelf.launcher.data.HomeLayout.MEMCARD).isNotEmpty()
            Column(if (parts) Modifier.widthIn(max = screenSizeDp().width * PartSpots.MEMCARD_NAME - 52.dp) else Modifier) {
                FullText(c.categoryLabel, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, style = outline)
                val n = c.games.size
                Text("$n ${if (n == 1) "Game" else "Games"}", color = Color.White.copy(alpha = 0.92f), fontSize = 14.sp, maxLines = 1, style = outline)
            }
            }
        }
        if (Features.mcTitle.state.value && g != null) {
            // (790, Status Bar 2.0: the status line sits over the game's name - the name starts under it.)
            val laneTop = (LocalStatusLane.current.reach - 6.dp).coerceAtLeast(0.dp) // (the header's own 6 dp top padding)
            Column(Modifier.weight(0.55f).padding(top = laneTop, start = 14.dp).nameStopsAtParts(end = true), horizontalAlignment = Alignment.End) {
                val l1 = save?.takeIf { !it.fromDb }?.sys?.line1?.takeIf { it.isNotBlank() }
                val l2 = save?.takeIf { !it.fromDb }?.sys?.line2?.takeIf { it.isNotBlank() }
                if (l1 != null) {
                    FullText(l1, color = McYellow, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.End, style = outline)
                    if (l2 != null) FullText(l2, color = McYellow, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.End, style = outline)
                } else {
                    // (676y, D342 - Nova x1.3: a two-line name left the info line under it cut at the header's foot. Where the
                    // header can't hold both, the name keeps one line - shrinking, then sliding (rule 11).)
                    val nameLines = if (height - 12.dp - laneTop >= reservedLinesHeight(18.sp, 20.sp, FontWeight.Bold, style = outline, lines = 2) +
                        reservedLinesHeight(12.sp, style = outline)) 2 else 1
                    FullText(titles.display(g.name), color = McYellow, fontSize = 18.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, maxLines = nameLines, textAlign = TextAlign.End, style = outline)
                }
                val bits = listOfNotNull(
                    titles.console(g.platform).takeIf { it.isNotBlank() },
                    c.playtime(g)?.let { stylePlaytime(it) },
                    c.progress(g)?.let { (e, t) -> "★ $e / $t" }
                )
                if (bits.isNotEmpty()) FullText(bits.joinToString("  ·  "), color = Color.White, fontSize = 12.sp, maxLines = 1, textAlign = TextAlign.End, style = outline)
            }
        } else Spacer(Modifier.weight(0.55f))
    }
}

/** The few button hints along the bottom. */
@Composable
private fun McHints(modifier: Modifier) {
    val outline = TextStyle(shadow = McShadow)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
        @Composable
        fun Hint(button: String, word: String) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(16.dp).clip(CircleShape).background(Color(0xFF2A2C31).copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
                    InkGlyph(button, Color.White, 9.dp) // (Batch 521: centred by its ink)
                }
                Spacer(Modifier.width(5.dp))
                Text(word, color = Color.White, fontSize = 12.sp, style = outline)
            }
        }
        Hint("A", "Enter")
        Hint("L2", "Previous card")
        Hint("R2", "Next card")
        Hint("R1", "Options")
    }
}

/** One icon's place: the light behind the one you're on, its shadow, the icon floating over it. */
@Composable
private fun McCell(
    c: StyleCtx, g: Game, index: Int, selected: Boolean, refs: List<Ps2SaveRef>?, iconSize: Dp, iconW: Dp,
    depth: Features.McDepth, selMode: Features.McSelected, clock: androidx.compose.runtime.FloatState, floatOn: Boolean,
    intro: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>, introDelay: Float, modifier: Modifier, onTap: () -> Unit
) {
    val lift by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow), label = "mcLift")
    val phase = remember(g.stableKey) { (mcJitter(g.stableKey, 3) + 0.5f) * 6.28f }
    Box(
        modifier
            .graphicsLayer {
                val k = ((intro.value - introDelay) / 0.4f).coerceIn(0f, 1f)
                val bob = if (floatOn) sin(clock.floatValue * 1.4f + phase) * 2.2.dp.toPx() else 0f
                translationY = bob - lift * 7.dp.toPx() + (1f - k) * 26.dp.toPx()
                alpha = k
            }
            .pointerInput(index) { detectTapGestures(onTap = { onTap() }) },
        contentAlignment = Alignment.Center
    ) {
        // The soft light behind the icon you're on, and every icon's shadow on the floor.
        Canvas(Modifier.fillMaxSize()) {
            if (lift > 0.01f) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.5f * lift), Color.White.copy(alpha = 0.16f * lift), Color.Transparent),
                        center = center, radius = size.minDimension * 0.58f
                    ), radius = size.minDimension * 0.58f
                )
            }
            val sw = iconSize.toPx() * (0.62f - 0.1f * lift)
            drawOval(
                Color.Black.copy(alpha = 0.2f - 0.08f * lift),
                Offset(center.x - sw / 2f, center.y + iconSize.toPx() * 0.42f), Size(sw, iconSize.toPx() * 0.12f)
            )
        }
        Box(
            Modifier.size(iconW, iconSize)
                .graphicsLayer {
                    val s = 1f + 0.16f * lift
                    scaleX = s; scaleY = s
                    // (835, D611: a dimmed icon was drawn into a box of its own size, which cut the console's soft light off in a straight edge)
                    compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                    alpha = 0.86f + 0.14f * lift
                }
                .gameOrigin(g.stableKey, selected),
            contentAlignment = Alignment.Center
        ) { McIcon(c, g, refs, selected, depth, selMode, clock) }
    }
}

/** The icon itself, in the order the layout's notes give. */
@Composable
private fun McIcon(
    c: StyleCtx, g: Game, refs: List<Ps2SaveRef>?, selected: Boolean, depth: Features.McDepth,
    selMode: Features.McSelected, clock: androidx.compose.runtime.FloatState
) {
    val mesh = rememberMcSave(refs, g)?.mesh
    if (mesh != null) Box(Modifier.fillMaxHeight().aspectRatio(1f).graphicsLayer { scaleX = 1.2f; scaleY = 1.2f }) { McMeshIcon(mesh, selected, selMode, clock) }
    else McArtIcon(c, g, selected, depth, selMode, clock)
}

/** A game without a save icon: its icon / logo, else a disc / box of its cover, else the plain card symbol. */
@Composable
private fun McArtIcon(c: StyleCtx, g: Game, selected: Boolean, depth: Features.McDepth, selMode: Features.McSelected, clock: androidx.compose.runtime.FloatState) {
    // The flat pictures turn a little toward you, and sway when you're on them.
    val swayOn = selected && selMode != Features.McSelected.LIFT
    val tilt = depth.tilt
    val turnMod = Modifier.fillMaxSize().graphicsLayer {
        cameraDistance = 14f * density
        rotationY = -tilt + if (swayOn) sin(clock.floatValue * 2.2f) * 16f else 0f
        flatTextFor3d()
    }
    // The game's own logo (a clear picture that floats well) — your pick, SteamGridDB's or the scraped one — else its
    // RetroAchievements icon: drawn as a solid 3D badge that turns like a save icon.
    val logo = bigLogo(g, c.state) ?: g.raGameId?.let { c.state.raIcons[it] }
    // (Update 348, Toni: the one-colour app icons looked odd here — an app is its own full-colour icon, a solid badge that
    // turns like the logos.)
    val appIcon = if (g.sourceType == SourceType.APP) rememberOwnAppIcon(g.packageName) else null
    val appBmp = remember(appIcon) { appIcon?.asAndroidBitmap() }
    val cover = c.cover(g)
    @Composable
    fun ArtFallback() {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxHeight().aspectRatio(1f), contentAlignment = Alignment.Center) {
                // (Update 330, Toni: "always prefer the real media": the game's own disc / cartridge where it has a scan.)
                val own = ownMediaArt(g, c.state.physicalMedia[g.stableKey])
                when {
                    own != null && own.second == OdMedia.LABEL -> McDiscIcon(own.first, depth, turnMod)
                    own != null -> Box(turnMod, contentAlignment = Alignment.Center) {
                        SlotImage(rememberStyleArtRequest(own.first, trim = true), null, Modifier.fillMaxSize(0.86f), contentScale = ContentScale.Fit)
                    }
                    cover != null && mediaKind(g.platform) == "disc" -> McDiscIcon(cover, depth, turnMod)
                    cover != null -> McBoxIcon(cover, depth, turnMod)
                    // (829: its console - a page of the same card symbol said nothing about the games)
                    ArtFallback.automatic() && com.shelf.launcher.data.ConsoleArt.model(g.platform) != null -> {
                        // (835, D611: its light outside the turned layer, which cut it off in two straight edges)
                        ConsoleLight(); Box(turnMod, contentAlignment = Alignment.Center) { ConsolePicture(g.platform, Modifier.fillMaxSize(), light = false) }
                    }
                    else -> GenericCardSymbol(Modifier.fillMaxSize(0.8f))
                }
            }
        }
    }
    when {
        appIcon != null -> LogoSlab(
            appBmp, Modifier.fillMaxSize(), turning = selected && selMode == Features.McSelected.TURN,
            restAngle = -tilt - 12f, depth = 0.04f + depth.edge * 0.012f,
            fallback = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Image(appIcon, null, Modifier.fillMaxSize(0.8f)) } }
        )
        logo != null -> LogoSlab(
            logo, Modifier.fillMaxSize(), turning = selected && selMode == Features.McSelected.TURN,
            restAngle = -tilt - 12f,
            depth = 0.03f + depth.edge * 0.012f, fallback = { ArtFallback() }
        )
        else -> ArtFallback()
    }
}

/** The save's own 3D icon: held at a three-quarter turn, turning (or swaying) when you're on it. */
@Composable
private fun McMeshIcon(mesh: Ps2IconMesh, selected: Boolean, selMode: Features.McSelected, clock: androidx.compose.runtime.FloatState) {
    val buffer = remember { SoftBuffer() }
    val turning = selected && selMode == Features.McSelected.TURN
    val turn = if (turning) rememberInfiniteTransition(label = "mcTurn").animateFloat(
        0f, 360f, infiniteRepeatable(tween(7_000, easing = LinearEasing)), label = "mcTurnA"
    ) else null
    val sway = selected && selMode == Features.McSelected.SWAY
    // The icon's own animation plays on the one you're on (as the console's browser plays it).
    val frame = if (selected && mesh.animated) MediaClock.rememberFrameTime() else null
    Canvas(Modifier.fillMaxSize()) {
        val a = turn?.value ?: if (sway) -25f + sin(clock.floatValue * 2.2f) * 22f else -25f
        frame?.let { mesh.animate(it.longValue / 1_000_000_000f) }
        drawPs2Mesh(mesh, buffer, a, null)
    }
}

/** A small disc printed with the game's cover, lying back a little, with its edge. */
@Composable
private fun McDiscIcon(cover: String, depth: Features.McDepth, turnMod: Modifier) {
    Box(turnMod.graphicsLayer { rotationX = 28f; cameraDistance = 14f * density; flatTextFor3d() }, contentAlignment = Alignment.Center) {
        val d = Modifier.fillMaxSize(0.86f)
        Box(d.offset(0.dp, (1.5f + depth.edge).dp).clip(CircleShape).background(Color(0xFF6C7078)))
        Box(d.clip(CircleShape).background(Color(0xFFD9DCE1))) {
            SlotImage(cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) // (835, D607: a failed link is remembered)
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                drawCircle(Color.White.copy(alpha = 0.18f), r, style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.08f))
                drawCircle(Color(0xFFBFC3C9), r * 0.3f)
                drawCircle(Color(0xFF55595F), r * 0.12f)
                drawArc(Color.White.copy(alpha = 0.25f), 200f, 60f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(r * 0.5f),
                    topLeft = Offset(r * 0.35f, r * 0.35f), size = Size(r * 1.3f, r * 1.3f))
            }
        }
    }
}

/** A little box of the game's cover, its spine side showing. */
@Composable
private fun McBoxIcon(cover: String, depth: Features.McDepth, turnMod: Modifier) {
    BoxWithConstraints(turnMod, contentAlignment = Alignment.Center) {
        val h = maxHeight * 0.9f
        val w = minOf(h * 0.7f, maxWidth * 0.78f)
        val side = w * (0.1f + depth.edge * 0.03f)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (depth.edge > 0f) Box(
                Modifier.width(side).height(h * 0.97f)
                    .graphicsLayer { transformOrigin = TransformOrigin(1f, 0.5f); rotationY = 62f; cameraDistance = 14f * density; flatTextFor3d() }
                    .background(Color(0xFF2B2E33))
            ) {
                SlotImage(cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = 0.55f,
                    colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.35f), androidx.compose.ui.graphics.BlendMode.Darken))
            }
            Box(Modifier.width(w).height(h).clip(RoundedCornerShape(2.dp)).background(Color(0xFF202226))
                .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(2.dp))) {
                SlotImage(cover, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.Transparent, Color.Transparent))))
            }
        }
    }
}

/** Update 330: Settings › Home › Layout options (Memory card). Every one its own "mc_…" Features pref. */
@Composable
internal fun MemoryCardSettings() {
    LongNote(
        "Your games as small save icons floating on a memory-card screen: the category top left, the game you're on top right. " +
            "PS2 games show the 3D icon of their own save when one is on your memory cards (only read, never changed); the others " +
            "their icon or logo, a small disc or box of their cover, or a plain memory-card symbol. ◀ ▶ ▲ ▼ move, A opens the game, " +
            "L2 / R2 the next category. Tap an icon to pick it, again to open it; drag to scroll."
    )
    Spacer(Modifier.height(10.dp))
    StyleChoice("Icon size", Features.McSize.values(), Features.mcSize.state.value, { it.label }) { Features.mcSize.value = it }
    StyleChoice("Spacing", Features.McSpacing.values(), Features.mcSpacing.state.value, { it.label }) { Features.mcSpacing.value = it }
    StyleChoice("Arrangement", Features.McArrange.values(), Features.mcArrange.state.value, { it.label }) { Features.mcArrange.value = it }
    StyleChoice("Depth", Features.McDepth.values(), Features.mcDepth.state.value, { it.label }) { Features.mcDepth.value = it }
    MutedNote("How far the drawn icons turn toward you and how thick their edge looks. Save icons are always the save's own 3D model.")
    StyleChoice("The icon you're on", Features.McSelected.values(), Features.mcSelected.state.value, { it.label }) { Features.mcSelected.value = it }
    StyleChoice("Background", Features.McBack.values(), Features.mcBack.state.value, { it.label }) { Features.mcBack.value = it }
    Spacer(Modifier.height(8.dp))
    Toggle(Icons.Filled.Save, "Save icons from your memory cards", "PS2 games show their own save's 3D icon when one is found on this device's memory cards. Off: the game's own artwork.", Features.mcSaveIcons)
    Toggle(Icons.Filled.Save, "Icons from PS2IODB", "PS2 games without a save here show their save icon from PS2IODB (ps2iodb.com, the community's archive of PS2 save icons) — fetched once when it's first shown, then kept.", Features.mcDbIcons)
    Toggle(Icons.Filled.Title, "Title at the top right", "The game you're on: its save's own title where it has one, else its name, with console, time played and achievements.", Features.mcTitle)
    Toggle(Icons.Filled.Help, "Button hints", "A, L2 / R2 and R1 along the bottom.", Features.mcHints)
    Toggle(Icons.Filled.Waves, "Floating icons", "The icons float gently; they rest when the home screen goes quiet, with Lite effects and with Android's animations off.", Features.mcFloat)
}

/**
 * Update 330 (Toni: "the icon expands into a PS2 system-browser info screen"): Memory card's game window, as the
 * console's browser shows a save you've picked. The grey screen stays; the game's icon comes forward big on the left,
 * turning slowly over its light (its own animation playing), the card and console at the top left, the save's title in
 * yellow at the top right with the game's facts under it, and the choices as words along the bottom — the one you're
 * on lit with a soft glow — over the button hints. The details, options and achievements pages show on a dark glass
 * panel on the right.
 */
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
internal fun MemCardWindow(ctx: WinSceneCtx) {
    val g = ctx.g
    val caps by SaveCapsules.all.collectAsState()
    val saveIcons = Features.mcSaveIcons.state.value
    val refs = remember(caps, g.stableKey, saveIcons) {
        if (!saveIcons) null else caps.firstOrNull { it.game.stableKey == g.stableKey }?.let { ps2RefsOf(it) }?.takeIf { it.isNotEmpty() }
    }
    val save = rememberMcSave(refs, g)
    val clock = rememberGcClock(rememberAnimationsEnabled(), 1f, 30)
    val outline = TextStyle(shadow = McShadow)
    val l1 = save?.takeIf { !it.fromDb }?.sys?.line1?.takeIf { it.isNotBlank() }
    val l2 = save?.takeIf { !it.fromDb }?.sys?.line2?.takeIf { it.isNotBlank() }
    // (730a, P2 class C: the browser's own screens on the glass panel - WinPagesMemCard.kt. L1 / R1 turn the pages wherever the
    // D-pad is; on a page the facts make way (they are on INFORMATION) and the panel takes the room from under the title to
    // above the choices, measured.)
    val onPage = ctx.page != WinPage.MAIN
    val density = androidx.compose.ui.platform.LocalDensity.current
    var bottomRoom by remember { androidx.compose.runtime.mutableStateOf(96.dp) }
    Box(Modifier.size(ctx.maxW, ctx.maxH).nativeBumpers(ctx)) {
        // The card and its console, top left.
        // (730a, ShelfText MEMCARD x1.3: a long console name ran one line under the save's title at the right - and was cut
        // there. The block keeps to the left of the title's column and the name wraps.)
        Row(Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 4.dp).fillMaxWidth(0.44f), verticalAlignment = Alignment.CenterVertically) {
            GenericCardSymbol(Modifier.size(30.dp))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f, fill = false)) {
                Text("Memory card", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, style = outline)
                // (893, large text: its fourth line stood behind the card)
                if (bigPageText()) FullTextOrShort(ctx.console, com.shelf.launcher.data.ConsoleNames.short(ctx.g.platform), color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp, lineHeight = 16.sp, style = outline, maxLines = 2, reserve = false)
                else Text(ctx.console, color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp, lineHeight = 16.sp, style = outline)
            }
        }
        // The save's title and the facts, top right.
        val tight = ctx.pageTight() // (914: large text in a low window - the achievement you're on is whole)
        Column(Modifier.align(Alignment.TopEnd).padding(end = 8.dp, top = 4.dp, bottom = bottomRoom).fillMaxWidth(0.52f).fillMaxHeight(),
            horizontalAlignment = Alignment.End) {
            if (l1 != null) {
                FullText(l1, color = McYellow, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.End, style = outline)
                if (l2 != null) FullText(l2, color = McYellow, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.End, style = outline)
            } else FullText(ctx.name, color = McYellow, fontSize = if (tight) 16.sp else 21.sp, lineHeight = if (tight) 18.sp else 24.sp, fontWeight = FontWeight.Bold, maxLines = if (tight) 1 else 2, textAlign = TextAlign.End, style = outline)
            Spacer(Modifier.height(if (tight) 3.dp else 6.dp))
            if (onPage) {
                val heading = rememberHeadingPage(ctx.page)
                Column(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF1C1E22).copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = if (tight) 4.dp else 8.dp)) {
                    McPageHeading(nativeTabs(ctx.pages), if (heading == WinPage.MAIN) ctx.page else heading)
                    Spacer(Modifier.height(if (tight) 2.dp else 6.dp))
                    NativePages(ctx, Modifier.weight(1f).fillMaxWidth(), label = "mcPage", move = ::mcMove) { pg, pageLive ->
                        MemCardPage(ctx, pg, pageLive, Modifier.fillMaxSize())
                    }
                }
            } else listOfNotNull(
                listOfNotNull(ctx.year, ctx.developer).joinToString("  ·  ").takeIf { it.isNotBlank() },
                ctx.genres,
                ctx.playedWords + (ctx.last?.let { "  ·  $it" } ?: ""),
                if (ctx.total > 0) "Achievements  ${ctx.earned} / ${ctx.total}" else null,
                if (save?.mesh != null) (if (save.fromDb) "Icon from PS2IODB" else "Save icon from your memory card") else null
            ).forEach { FullText(it, color = Color.White, fontSize = 13.sp, maxLines = 1, textAlign = TextAlign.End, style = outline) }
            // (937: the story on the browser's glass beside the icon - the middle of the screen stood empty)
            if (!onPage && !bigPageText() && ctx.maxH >= 400.dp) ctx.summary?.takeIf { it.isNotBlank() }?.let { story ->
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF1C1E22).copy(alpha = 0.55f)).border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)) { StoryPreview(story, 6, Color.White.copy(alpha = 0.92f), keep = ctx.held) }
                }
            }
        }
        // The icon, big, over its light.
        Box(
            Modifier.align(Alignment.CenterStart).padding(start = ctx.maxW * 0.06f).fillMaxHeight(0.62f).aspectRatio(1f)
                .graphicsLayer {
                    val k = ctx.reveal().coerceIn(0f, 1f)
                    val s = 0.55f + 0.45f * k
                    scaleX = s; scaleY = s
                    translationY = sin(clock.floatValue * 1.2f) * 4.dp.toPx()
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.14f), Color.Transparent),
                    center = center, radius = size.minDimension * 0.55f), radius = size.minDimension * 0.55f)
                val sw = size.width * 0.5f
                drawOval(Color.Black.copy(alpha = 0.16f), Offset(center.x - sw / 2f, size.height * 0.88f), Size(sw, size.height * 0.07f))
            }
            val mesh = save?.mesh
            if (mesh != null) Box(Modifier.fillMaxSize(0.92f)) { McMeshIcon(mesh, true, Features.McSelected.TURN, clock) }
            else {
                val logo = ctx.logo ?: g.raGameId?.let { ctx.state.raIcons[it] }
                val appIcon = if (g.sourceType == SourceType.APP) rememberOwnAppIcon(g.packageName) else null
                val appBmp = remember(appIcon) { appIcon?.asAndroidBitmap() }
                when {
                    appIcon != null -> LogoSlab(appBmp, Modifier.fillMaxSize(0.8f), turning = true, fast = false, depth = 0.05f,
                        fallback = { Image(appIcon, null, Modifier.fillMaxSize(0.7f)) })
                    logo != null -> LogoSlab(logo, Modifier.fillMaxSize(0.92f), turning = true, fast = false, depth = 0.05f,
                        fallback = { ctx.cover?.let { McBoxIcon(it, Features.McDepth.values().last(), Modifier.fillMaxSize(0.8f)) } })
                    ctx.cover != null -> McBoxIcon(ctx.cover, Features.McDepth.values().last(), Modifier.fillMaxSize(0.8f))
                    ArtFallback.automatic() && com.shelf.launcher.data.ConsoleArt.model(g.platform) != null -> ConsolePicture(g.platform, Modifier.fillMaxSize(0.86f)) // (829)
                    else -> GenericCardSymbol(Modifier.fillMaxSize(0.6f))
                }
            }
        }
        // The choices along the bottom, then the hints.
        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).onSizeChanged { sz ->
            val r = with(density) { sz.height.toDp() } + 4.dp + 6.dp
            if (r != bottomRoom) bottomRoom = r
        }, horizontalAlignment = Alignment.CenterHorizontally) {
            // (673g, owner brief 15 Nov: the choices one row of identical choices - each word's glow the same size - scrolling
            // a whole choice at a time where they don't fit; the save status stays its own line under them.)
            // (682as, CI on 730a - PlayPlace682ab MEMCARD: Start was 295 dp wide on INFORMATION / MEMORY BLOCKS and 73 dp on COMMANDS.
            // On a page the row is measured with the page keys' reference, as the other native layouts do - Start keeps its place.)
            UniformKeyRow(ctx.buttons + if (ctx.page == WinPage.MAIN) ctx.tools else emptyList(), 6.dp,
                slots = if (ctx.page == WinPage.MAIN) 0 else PAGE_SLOTS) { a ->
                    SceneControl(a, Modifier) { on ->
                        val glow by animateFloatAsState(if (on) 1f else 0f, tween(180), label = "mcWord")
                        Box(
                            Modifier.uniformFill().drawBehind {
                                if (glow > 0.01f) drawRoundRect(
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f * glow), Color(0xFF9CC2FF).copy(alpha = 0.35f * glow))),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f)
                                )
                            }.padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(a.label, color = Color.White, fontSize = if (a.primary) 20.sp else 17.sp,
                                fontWeight = if (on || a.primary) FontWeight.Bold else FontWeight.Normal, maxLines = 1,
                                style = TextStyle(shadow = if (on) Shadow(Color(0xFF2E63E6).copy(alpha = 0.9f), Offset.Zero, 12f) else McShadow))
                        }
                    }
            }
            if (ctx.chips.isNotEmpty()) Row(Modifier.padding(top = 0.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ctx.chips.forEach { a ->
                    // (Update 470, D212: the Saves line was 14 dp to touch; 24 dp now, the 12 sp words unchanged.)
                    SceneControl(a, Modifier, minTouch = 24.dp) { on ->
                        Text(a.label, color = if (a.urgent) McYellow else Color.White.copy(alpha = if (on) 1f else 0.8f), fontSize = 12.sp, maxLines = 1,
                            style = outline, textDecoration = if (on) androidx.compose.ui.text.style.TextDecoration.Underline else null)
                    }
                }
            }
        }
    }
}
