package com.shelf.launcher.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Texture
import com.shelf.launcher.ui.InkText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import kotlin.math.sin

/*
 * Update 330: File select (1996) — your games as chunky 3D save-file blocks, in Voltcap's own drawing.
 *
 * A page of four (2 × 2; or six, or eight) bevelled blocks on a deep blue screen with a slowly drifting diamond pattern,
 * "SELECT FILE" over them and the category as the page's name. Each block is a file: its console's name, the game's cover in a
 * little window, its name, a star with the achievements earned, and time played. The block you're on bounces and rocks
 * gently, lit; A opens the game's window, which grows out of the block. Past the page's edge the next page slides in.
 * Colours: bright (a different one per file), the game's own (from its cover), or soft. Optional console-era blips.
 * D-pad: ◀ ▶ ▲ ▼ through the page (past its sides the page before / after), L2 / R2 the next category.
 * Touch: tap a block to pick it, again to open it; swipe to turn the page.
 */

/** Update 330: the page's grid as drawn (read by its key handler). */
internal object FileSelectNav {
    @Volatile var cols: Int = 2
    @Volatile var rows: Int = 2
    /** The colour of the file you're on (its window — WinScenes' FileCardBack — is its back, in the same colour). */
    @Volatile var openColor: Long = 0xFF2F7BE0
    /** Counts the moves (the optional blip plays on each). */
    val moves = androidx.compose.runtime.mutableIntStateOf(0)
}

/** Update 330: File select's D-pad: through the page, past its sides to the page before / after (same row). */
internal fun fileSelectKey(ctx: StyleKeyCtx): Boolean {
    val cols = FileSelectNav.cols.coerceAtLeast(1)
    val rows = FileSelectNav.rows.coerceAtLeast(1)
    val per = cols * rows
    val n = ctx.count
    if (n == 0) return false
    val f = ctx.focus
    val page = f / per
    val pos = f % per
    val r = pos / cols
    val col = pos % cols
    val pages = (n + per - 1) / per
    val loop = StyleLoop.on && pages > 1
    val target: Int? = when (ctx.key) {
        Key.DirectionLeft -> when {
            col > 0 -> f - 1
            page > 0 -> ((page - 1) * per + r * cols + cols - 1).coerceAtMost(n - 1)
            loop -> ((pages - 1) * per + r * cols + cols - 1).coerceAtMost(n - 1)
            else -> null
        }
        Key.DirectionRight -> when {
            col < cols - 1 && f + 1 < n -> f + 1
            page < pages - 1 -> ((page + 1) * per + r * cols).coerceAtMost(n - 1)
            loop -> (r * cols).coerceAtMost(n - 1)
            else -> null
        }
        Key.DirectionUp -> if (r > 0) f - cols else return ctx.reach(true)
        Key.DirectionDown -> when {
            r < rows - 1 && f + cols < n -> f + cols
            r < rows - 1 && page * per + (r + 1) * cols < n -> n - 1
            else -> return ctx.reach(false)
        }
        else -> return false
    }
    if (target != null && target != f) {
        ctx.setFocus(target); ctx.sound(UiSound.MOVE)
        FileSelectNav.moves.intValue++
    } else if (ctx.first) EdgeBump.hit(if (ctx.key == Key.DirectionLeft) -1 else 1)
    return ctx.take()
}

private val FsBright = listOf(Color(0xFFE5483C), Color(0xFF2F7BE0), Color(0xFF3DB24E), Color(0xFFF0B429), Color(0xFF9B59D0), Color(0xFF1FB3B8), Color(0xFFE7739C), Color(0xFFEE7F2D))
private val FsSoft = listOf(Color(0xFFD99A93), Color(0xFF8FB2D9), Color(0xFF94C79C), Color(0xFFE3CC8C), Color(0xFFB9A2D3), Color(0xFF8CCBCC), Color(0xFFE2A9BC), Color(0xFFE0B08A))
private val FsShadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(2f, 2f), 2f)

/** Update 330: the deep blue screen with its slowly drifting diamond pattern (Layout options › Pattern). */
@Composable
internal fun FileSelectBackdrop(modifier: Modifier) {
    val pattern = Features.fsPattern.state.value
    val animate = rememberAnimationsEnabled() && pattern && !LocalLiteEffects.current && rememberIsActive() && !HomeIdle.calm
    val clock = rememberGcClock(animate, 1f, 30)
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF1B2A7A), Color(0xFF101A52), Color(0xFF070B2A))))
        if (!pattern) return@Canvas
        val u = 46.dp.toPx()
        val shift = (clock.floatValue * 14f) % u
        var y = -u
        var row = 0
        while (y < size.height + u) {
            var x = -u + (if (row % 2 == 0) 0f else u / 2) + shift
            while (x < size.width + u) {
                val p = Path().apply { moveTo(x, y - u * 0.22f); lineTo(x + u * 0.22f, y); lineTo(x, y + u * 0.22f); lineTo(x - u * 0.22f, y); close() }
                drawPath(p, Color.White.copy(alpha = 0.05f))
                x += u
            }
            y += u / 2; row++
        }
    }
}

@Composable
internal fun StyleFileSelect(c: StyleCtx, modifier: Modifier = Modifier) {
    val loop = loopRowOn(c)
    SideEffect {
        StyleNav.side = emptyList()
        StyleNav.top = emptyList()
        StyleNav.bar = emptyList()
        StyleLoop.on = loop
    }
    // Console-era blips on each move (off by default).
    val context = LocalContext.current
    val sounds = LocalUiSounds.current
    val blips = Features.fsSounds.state.value
    val tick = FileSelectNav.moves.intValue
    LaunchedEffect(tick) { if (blips && tick > 0) RetroFx.play(context, sounds, RetroSound.LOCK, 1.4f) }
    if (c.games.isEmpty()) StyleEmpty(modifier) else FileSelectScreen(c, modifier)
}

@Composable
private fun FileSelectScreen(c: StyleCtx, modifier: Modifier) {
    val page0 = Features.fsPage.state.value
    SideEffect { FileSelectNav.cols = page0.cols; FileSelectNav.rows = page0.rows }
    val per = page0.cols * page0.rows
    val count = c.games.size
    val focus = c.focus.coerceIn(0, count - 1)
    val page = focus / per
    val pages = (count + per - 1) / per
    val animate = rememberAnimationsEnabled()
    val select by rememberUpdatedState(c.actions.select)
    val latestFocus by rememberUpdatedState(c.focus)
    val latestCount by rememberUpdatedState(count)
    val caption = CategoryTitle.captionOn(c.state.appearance)
    if (caption) CategoryTitle.Native(null)
    val outline = TextStyle(shadow = FsShadow)
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 6.dp)) {
        // (791, Status Bar 2.0: the status capsule joins this title line while "SELECT FILE" and the category keep a readable width;
        // a crowded / x1.3 bar puts the title line just under it instead - the crowded render squeezed "PAGE 1" to a letter a line.)
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        Row(Modifier.besideStatus(maxWidth, 330.dp, 12.dp).fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text("SELECT FILE", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black, style = outline)
            // (523z2, KONKR text x1.3: the category ran into "SELECT FILE" and lost its end - "...ENTERTAINMENT" without
            // "SYSTEM". It keeps a gap and takes only the room left, shown whole - it fits, else it slides - right-aligned as before.)
            Column(Modifier.weight(1f).padding(start = 14.dp), horizontalAlignment = Alignment.End) {
                if (caption) FullText(c.categoryLabel.uppercase(), color = Color(0xFFFFD84A), fontSize = 15.sp, fontWeight = FontWeight.Bold, style = outline, maxLines = 1)
                if (pages > 1) Text("PAGE ${page + 1} / $pages", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, style = outline)
            }
        }
        }
        // (821, D528: the block you're on swings 2 degrees and grows - in the top row its corner came over the foot of "SELECT FILE".)
        Spacer(Modifier.height(14.dp))
        // (871, D823: made anew for a new category - the page going out was drawn with the new games once more, its first ones.)
        androidx.compose.runtime.key(CategorySlide.changes) { AnimatedContent(
            targetState = c.categoryLabel to page, label = "fsPage",
            transitionSpec = {
                if (!animate || StepPace.held()) fadeIn(tween(0)) togetherWith fadeOut(tween(0)) // (863, D761: a button held)
                else if (targetState.first != initialState.first) fadeIn(tween(0)) togetherWith fadeOut(tween(0)) // (394: a new category swaps at once)
                else {
                    val dir = if (targetState.second >= initialState.second) 1 else -1
                    (slideInHorizontally(tween(340)) { it * dir } + fadeIn(tween(220))) togetherWith (slideOutHorizontally(tween(340)) { -it * dir } + fadeOut(tween(220))) using
                        // (Update 826, D562: not cut at the page's edge while it turns - the block you're on swings past it, so its
                        // side was sliced off and popped back in when the page stood still.)
                        androidx.compose.animation.SizeTransform(clip = false)
                }
            },
            modifier = Modifier.fillMaxWidth().weight(1f).pointerInput(per, count) {
                var acc = 0f
                detectHorizontalDragGestures(onDragStart = { acc = 0f }) { ch, dx ->
                    ch.consume(); acc += dx
                    if (acc <= -120f) { acc = 0f; val p = latestFocus / per + 1; if (p * per < latestCount) select(p * per) }
                    if (acc >= 120f) { acc = 0f; val p = latestFocus / per - 1; if (p >= 0) select(p * per) }
                }
            }
        ) { (_, pg) -> FilePage(c, pg, page0, focus, animate) } }
    }
}

/** How thick a block is: what shows of it under its face. */
private val BLOCK_DEPTH = 7.dp

@Composable
private fun FilePage(c: StyleCtx, page: Int, layout: Features.FsPage, focus: Int, animate: Boolean) {
    val per = layout.cols * layout.rows
    val spacing = Features.fsSpacing.state.value / 100f
    val gap = (14f * spacing).dp
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(gap)) {
        for (r in 0 until layout.rows) {
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(gap * 1.4f)) {
                for (col in 0 until layout.cols) {
                    val slot = r * layout.cols + col
                    val i = page * per + slot
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        if (i < c.games.size) key(c.games[i].stableKey) { FileBlock(c, c.games[i], i, slot, i == focus, animate) } else FileEmpty()
                    }
                }
            }
        }
    }
}

/** 939: a file nobody has started yet: the block's place as a faint hollow (a few games left half the page bare). Nothing to pick. */
@Composable
private fun FileEmpty() {
    val shape = RoundedCornerShape(18.dp)
    Box(Modifier.fillMaxSize().padding(bottom = BLOCK_DEPTH).clip(shape).background(Color.Black.copy(alpha = 0.16f)).border(2.dp, Color.White.copy(alpha = 0.16f), shape))
}

/** One file: a chunky bevelled block with its console's name, the cover in a window, the name, stars and time played. */
@Composable
private fun FileBlock(c: StyleCtx, g: Game, index: Int, slot: Int, on: Boolean, animate: Boolean) {
    val select by rememberUpdatedState(c.actions.select)
    val open by rememberUpdatedState(c.actions.open)
    val latestFocus by rememberUpdatedState(c.focus)
    val titles = LocalTitleOptions.current
    val colors = Features.fsColors.state.value
    val bounceK = Features.fsBounce.state.value / 100f
    val cover = c.cover(g)
    val coverBmp = rememberSoftBitmap(if (colors == Features.FsColors.GAME) cover else null, 48)
    val gameTint = rememberArtColor(coverBmp, FsBright[slot % FsBright.size])
    val base = when (colors) {
        Features.FsColors.BRIGHT -> FsBright[slot % FsBright.size]
        Features.FsColors.SOFT -> FsSoft[slot % FsSoft.size]
        Features.FsColors.GAME -> gameTint
    }
    // (899: the gold block and the soft ones - white stood at 1.9 to 1 there)
    val ink = fsInk(base)
    val lit by animateFloatAsState(if (on) 1f else 0f, if (animate) spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium) else tween(0), label = "fsLit")
    if (on) SideEffect { FileSelectNav.openColor = base.toArgb().toLong() and 0xFFFFFFFFL }
    // (Its window opened: the block turns over — its back grows out into the window, WinScenes' FileCardBack — and turns
    // back once the window has gone back into it.)
    val opened = on && Features.winScenes.state.value && GamePopup.game?.stableKey == g.stableKey && !GamePopup.turnedAway // (871, D808)
    val turnAway by animateFloatAsState(if (opened) 1f else 0f, if (animate) tween(if (opened) 150 else 220) else tween(0), label = "fsTurn")
    val run = on && animate && bounceK > 0f && rememberIsActive() && !HomeIdle.calm && GamePopup.game == null
    val clock = rememberGcClock(run, 1f, 45)
    // (845, D733: how much it rocks - it settles; the block you left stood straight in one frame.)
    val rock by animateFloatAsState(if (run) 1f else 0f, if (animate) tween(220) else tween(0), label = "fsRock")
    // (Toni: "replace File A / B / C / D with the console the game belongs to": the block's label is its console's name.)
    val consoleLabel = if (g.sourceType == com.shelf.launcher.data.SourceType.APP) "ANDROID" else titles.console(g.platform).uppercase()
    Box(
        // (Update 826, D562: its layer reaches down over its thickness - a turned layer is cut to its size, so the block you're on
        // lost its lower edge while it rocked.)
        Modifier.fillMaxSize().qaLit(on)
            .zIndex(if (on) 2f else 0f)
            .layerRoomBelow(BLOCK_DEPTH)
            .graphicsLayer {
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, (size.height - BLOCK_DEPTH.toPx()) / 2f / size.height.coerceAtLeast(1f))
                val t = clock.floatValue
                val bob = sin(t * 5.5f) * 4.dp.toPx() * bounceK * rock
                // (835, D617: in the top row it rocks where it is - lifted as well, its corner came over the foot of "SELECT FILE")
                translationY = (if (slot < FileSelectNav.cols) 0f else -lit * 6.dp.toPx() * bounceK) + bob * lit
                rotationZ = sin(t * 2.6f) * 2.2f * bounceK * lit * rock
                rotationY = sin(t * 1.8f) * 7f * bounceK * lit * rock + 90f * turnAway
                cameraDistance = 16f * density
                val s = 1f + 0.05f * lit * bounceK.coerceAtMost(1f)
                scaleX = s; scaleY = s
                alpha = if (turnAway > 0.97f) 0f else 0.8f + 0.2f * lit
                // (Its name is text: a turned layer is drawn flat first — Android 13's text cache hung the Thor without it.)
                flatTextFor3d()
            }
            .padding(bottom = BLOCK_DEPTH)
            .pointerInput(index) { detectTapGestures { if (latestFocus == index) open() else select(index) } }
    ) {
        val shape = RoundedCornerShape(18.dp)
        // The block's thickness under it.
        Box(Modifier.fillMaxSize().offset(0.dp, BLOCK_DEPTH).clip(shape).background(mixC(base, Color.Black, 0.5f)))
        Box(
            Modifier.fillMaxSize().clip(shape)
                .background(Brush.verticalGradient(listOf(mixC(base, Color.White, 0.28f), base, mixC(base, Color.Black, 0.18f))))
                .border(3.dp, if (on) Color(0xFFFFE65C) else mixC(base, Color.White, 0.45f), shape)
                .gameOrigin(g.stableKey, on)
                .padding(10.dp)
        ) {
            // The shine along the top bevel.
            Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                drawRoundRect(Color.White.copy(alpha = 0.28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2))
            }
            // (848: eight blocks on a page are about as wide as they are high - beside the cover there was room for half a word and the
            // stars stood one figure to a line. There the name goes under both, across the block.)
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().padding(top = 4.dp)) {
            if (fsNameUnder(maxWidth.value, maxHeight.value)) { FsNarrowBlock(c, g, cover, base, ink, consoleLabel, on); return@BoxWithConstraints }
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.fillMaxHeight(0.86f).aspectRatio(0.75f).coverShape(wholeShape(cover), up = 0.5f).clip(RoundedCornerShape(8.dp))
                        .background(mixC(base, Color.Black, 0.45f)).border(3.dp, mixC(base, Color.White, 0.6f), RoundedCornerShape(8.dp)).padding(3.dp)
                        .clip(RoundedCornerShape(5.dp))
                ) {
                    if (cover != null) CoverOnCard(cover, g.name, rememberStyleArtRequest(cover, trim = true)) // (855: whole)
                    else if (g.sourceType == com.shelf.launcher.data.SourceType.APP) AppIconArt(g.packageName, wide = false, modifier = Modifier.fillMaxSize())
                    else NoArtThumb(g)
                }
                Spacer(Modifier.width(10.dp))
                // (523z2, KONKR text x1.3: a two-line name pushed the stars down to the block's edge and "Never played" out of
                // it. Where the block is too short for all five lines the name takes one line - shown whole, it fits or
                // slides - and the stars and the time played stay; with room it is two lines as before.)
                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                val fsd = androidx.compose.ui.platform.LocalDensity.current
                // (The heights FullText really keeps - reservedLinesHeight - not an estimate: the first try, ×1.3 on the KONKR,
                // under-counted the console line and still drew two lines.)
                val twoNeed = reservedLinesHeight(12.sp, fontWeight = FontWeight.Black) +
                    reservedLinesHeight(17.sp, 19.sp, FontWeight.Black, lines = 2) + 4.dp +
                    maxOf(16.dp, reservedLinesHeight(13.sp, fontWeight = FontWeight.Bold)) + reservedLinesHeight(12.sp)
                val boxH = maxHeight
                // (893, the largest text: even made smaller the four lines ran over the card's foot - the time goes beside the stars there)
                val beside = boxH < (twoNeed - reservedLinesHeight(17.sp, 19.sp, FontWeight.Black, lines = 1)) * 0.86f
                // (And checked after layout: if the column still came out taller than the block, one line.)
                var overflowed by remember(g.stableKey, boxH) { mutableStateOf(false) }
                val nameLines = if (overflowed) 1 else fsTitleLines(with(fsd) { boxH.toPx() }, with(fsd) { twoNeed.toPx() })
                if (QaTrace.on) SideEffect { android.util.Log.e("VoltcapQA", "fs '${g.name.take(20)}' box=$boxH need2=$twoNeed lines=$nameLines over=$overflowed") }
                // (D342 / A4, 791: at x1.5 even the one-line block was taller than the card - "Never played" lost half its height at the
                // card's foot. When that happens the column is drawn a little smaller (never under 75 %) so every line is whole; the
                // two-line -> one-line step above comes first.)
                Column(Modifier.layout { m, cs ->
                    val p = m.measure(cs.copy(maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                    val room = if (cs.hasBoundedHeight) cs.maxHeight else p.height
                    val k = if (nameLines == 1 && p.height > room) (room.toFloat() / p.height).coerceAtLeast(0.75f) else 1f
                    val h = if (k < 1f) room else p.height
                    layout(p.width, h) {
                        p.placeWithLayer(0, (h - p.height) / 2) { scaleX = k; scaleY = k; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f) }
                    }
                }.onSizeChanged { if (nameLines == 2 && it.height > with(fsd) { boxH.toPx() } + 1f) overflowed = true }) {
                    // (818, RP Nova: the console's short name where the official one doesn't fit the block, instead of a slide.)
                    FullTextOrShort(consoleLabel, if (g.sourceType == com.shelf.launcher.data.SourceType.APP) consoleLabel else titles.consoleShort(g.platform).uppercase(),
                        color = ink.copy(alpha = 0.95f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                    FullText(titles.display(g.name), color = ink, fontSize = 17.sp, lineHeight = 19.sp, fontWeight = FontWeight.Black, maxLines = nameLines, still = !on, style = if (ink == Color.White) TextStyle(shadow = FsShadow) else TextStyle())
                    Spacer(Modifier.height(4.dp))
                    val p = c.progress(g)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Canvas(Modifier.width(16.dp).height(16.dp)) { fsStar(Color(0xFFFFE04A)) }
                        Text(
                            " × ${p?.first ?: 0}" + (p?.let { "  / ${it.second}" } ?: ""),
                            color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false
                        )
                        if (beside) FullText(stylePlaytime(c.playtime(g), c.lastPlayed(g) != null), color = ink.copy(alpha = 0.95f), fontSize = 12.sp, maxLines = 1, still = !on, reserve = false,
                            modifier = Modifier.padding(start = 10.dp).weight(1f, fill = false))
                    }
                    if (!beside) Text(stylePlaytime(c.playtime(g), c.lastPlayed(g) != null), color = ink.copy(alpha = 0.95f), fontSize = 12.sp, maxLines = 1)
                }
                }
            }
            }
        }
    }
}

/** 899: a block's writing: white on the deep colours, dark where white would sink into it. Pure. */
internal fun fsInk(base: Color): Color = if (contrast(Color.White, base) >= 2.5f) Color.White else Color(0xFF1B1B1B)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.fsStar(color: Color) {
    val c = Offset(size.width / 2, size.height / 2); val r = size.minDimension / 2
    val p = Path()
    for (i in 0 until 10) {
        val a = Math.PI / 5 * i - Math.PI / 2
        val rr = if (i % 2 == 0) r else r * 0.45f
        val x = c.x + (rr * kotlin.math.cos(a)).toFloat(); val y = c.y + (rr * kotlin.math.sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
    drawPath(p, Color(0xFF7A5A00), style = androidx.compose.ui.graphics.drawscope.Stroke(1.2f))
}

private fun mixC(a: Color, b: Color, t: Float) = Color(a.red + (b.red - a.red) * t, a.green + (b.green - a.green) * t, a.blue + (b.blue - a.blue) * t, 1f)

/** Update 330: Settings › Home › Layout options (File select). Every one its own "fs_…" Features pref. */
@Composable
internal fun FileSelectSettings() {
    LongNote(
        "Your games as chunky save-file blocks, a page at a time: each labelled with its console, with its cover, name, a star with the achievements " +
            "earned and time played. The one you're on bounces and rocks gently. ◀ ▶ ▲ ▼ through the page — past its sides the next " +
            "page slides in — A opens the game, L2 / R2 the next category. Tap a block to pick it, again to open it; swipe to turn the page."
    )
    Spacer(Modifier.height(10.dp))
    StyleChoice("Files on a page", Features.FsPage.values(), Features.fsPage.state.value, { it.label }) { Features.fsPage.value = it }
    PercentSlider("Spacing", Features.fsSpacing.state.value, { Features.fsSpacing.value = it.coerceIn(60, 150) }, min = 60, max = 150, valueText = { "$it %" })
    PercentSlider("Bounce", Features.fsBounce.state.value, { Features.fsBounce.value = it.coerceIn(0, 160) }, min = 0, max = 160,
        valueText = { if (it == 0) "Still" else "$it %" })
    StyleChoice("Block colours", Features.FsColors.values(), Features.fsColors.state.value, { it.label }) { Features.fsColors.value = it }
    Toggle(Icons.Filled.Texture, "Moving pattern", "A slowly drifting diamond pattern on the blue behind the blocks. Off: plain blue.", Features.fsPattern)
    Toggle(Icons.Filled.MusicNote, "Console-era blips", "A short synth blip as you move between files.", Features.fsSounds)
}


/** 523z2: two lines for the name when the block has the room for all five lines, else one (the stars and time stay). */
internal fun fsTitleLines(availablePx: Float, twoLineNeedPx: Float): Int = if (availablePx >= twoLineNeedPx) 2 else 1

/** 848 (pure): whether a block [w] x [h] dp (inside its edge) has too little room beside its cover for a name: under 84 dp. */
internal fun fsNameUnder(w: Float, h: Float): Boolean = w - h * 0.86f * 0.75f - 10f < 84f

/** 848 (pure): the cover's width in a narrow block's upper part of [w] x [h] dp: as high as it is, but at most half as wide as the block. */
internal fun fsCoverWidth(w: Float, h: Float): Float = minOf(h * 0.96f * 0.75f, w * 0.48f)

/** 848: a narrow block (eight on a page): the cover with the console, stars and time beside it, the name under them across the whole block. */
@Composable
private fun FsNarrowBlock(c: StyleCtx, g: Game, cover: String?, base: Color, ink: Color, consoleLabel: String, on: Boolean) {
    val titles = LocalTitleOptions.current
    val app = g.sourceType == com.shelf.launcher.data.SourceType.APP
    Column(Modifier.fillMaxSize()) {
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
        // (Never more than half the block: at 4:3 a high cover left no room for the console and the stars.)
        val coverW = fsCoverWidth(maxWidth.value, maxHeight.value).dp
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.width(coverW).aspectRatio(0.75f).coverShape(wholeShape(cover), up = 0.5f).clip(RoundedCornerShape(7.dp))
                    .background(mixC(base, Color.Black, 0.45f)).border(2.dp, mixC(base, Color.White, 0.6f), RoundedCornerShape(7.dp)).padding(2.dp)
                    .clip(RoundedCornerShape(5.dp))
            ) {
                if (cover != null) CoverOnCard(cover, g.name, rememberStyleArtRequest(cover, trim = true)) // (855: whole)
                else if (app) AppIconArt(g.packageName, wide = false, modifier = Modifier.fillMaxSize())
                else NoArtThumb(g)
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                FullTextOrShort(consoleLabel, if (app) consoleLabel else titles.consoleShort(g.platform).uppercase(), color = ink.copy(alpha = 0.95f), fontSize = 12.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(Modifier.width(13.dp).height(13.dp)) { fsStar(Color(0xFFFFE04A)) }
                    Spacer(Modifier.width(4.dp))
                    val p = c.progress(g)
                    FullText(if (p != null) "${p.first}/${p.second}" else "0", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, still = !on)
                }
                Spacer(Modifier.height(2.dp))
                TrackedFitText(stylePlaytime(c.playtime(g), c.lastPlayed(g) != null), ink.copy(alpha = 0.95f), 11.sp, 0.sp, minSize = 8.sp, minSpacing = (-0.4).sp)
            }
        }
        }
        Spacer(Modifier.height(4.dp))
        FullText(titles.display(g.name), color = ink, fontSize = 14.sp, lineHeight = 16.sp, fontWeight = FontWeight.Black, maxLines = 2, still = !on, wholeWords = true)
    }
}
