package com.shelf.launcher.ui

import androidx.compose.material.icons.filled.Bolt
import androidx.compose.ui.semantics.semantics
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.statusOn
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.ui.theme.ShelfTheme

/*
 * Circuit board (update 106): Voltcap's own home layout — no console's look, made for the name.
 *
 * The games are chips on a circuit board, plugged into one glowing power line across the middle of the screen,
 * one above it, the next below it, zig-zagging along. Each chip has its silkscreen label (U1, U2…) and a trace down to
 * its pad on the line. The game you're on is powered: its trace lights up, it lifts, and a spark runs along the line to
 * it as you move. Current flows along the line while you rest. Top left the category on a small LCD (◀ ▶ there, or
 * L2 / R2), top right a clock and battery LCD. Bottom left a readout of the game (name, console, time played, an
 * achievement "charge" bar); bottom right a power switch (Play) and Details. ◀ ▶ move along the board, ▼ reaches
 * Play and Details, ▲ the category.
 */

private val LcdGreen = Color(0xFF0D1410)
private val LcdEdgeGreen = Color(0xFF2C3A31)

/** Update 112: the LCDs follow the board's colours (the theme's surface on a theme-coloured board). */
private val Lcd: Color
    @Composable get() = when (Features.circuitColors.state.value) {
        Features.CircuitColors.THEME -> ShelfTheme.colors.surface
        Features.CircuitColors.GREEN -> LcdGreen
        Features.CircuitColors.DARK -> Color(0xFF0E1013)
    }
private val LcdEdge: Color
    @Composable get() = when (Features.circuitColors.state.value) {
        Features.CircuitColors.THEME -> ShelfTheme.colors.surfaceRaised
        Features.CircuitColors.GREEN -> LcdEdgeGreen
        Features.CircuitColors.DARK -> Color(0xFF2A2E35)
    }

/** 864: what's written on the LCDs and on the board: white, or dark where the theme's own board is a pale one. */
private val LcdInk: Color
    @Composable get() = com.shelf.launcher.ui.theme.textOn(Lcd, Color.White)

/** The board's colour: the green board's green, else the theme's accent in the traces. */
@Composable
private fun boardInk(): Color = if (Features.circuitColors.state.value == Features.CircuitColors.GREEN) Color(0xFF7CE0A0) else ShelfTheme.accent

@Composable
internal fun StyleCircuit(c: StyleCtx, modifier: Modifier) {
    val g = c.game
    val ink = boardInk()
    // Update 109: a part hidden in Edit Home is skipped by the D-pad.
    val lcdOff = LayoutParts.off(HomeLayout.CIRCUIT, "category")
    val switchOff = LayoutParts.off(HomeLayout.CIRCUIT, "switch")
    SideEffect {
        StyleNav.side = emptyList()
        // ▲: the category LCD (◀ ▶ step through categories there, A goes to the next).
        StyleNav.top = if (c.stops.size > 1 && !lcdOff) listOf({ c.actions.category(1) }) else emptyList()
        StyleNav.topStart = 0
        // ▼ (update 112): the power switch (Play), then Settings (the game's own settings) and Details (its window).
        StyleNav.bar = if (g == null || switchOff) emptyList() else listOf({ c.actions.play(g) }, { c.actions.options(g) }, { c.actions.open() })
    }
    BoxWithConstraints(modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
        val compact = maxHeight < 380.dp
        Column(Modifier.fillMaxSize()) {
            // (791, Status Bar 2.0: one clock - the status bar's chip readout takes the board's own clock LCD's place on this line;
            // the board's LCD clock shows when the status bar is hidden. 806: always, 2.0 is the status bar.)
            val barReadout = c.state.appearance.statusOn
            Row(Modifier.fillMaxWidth().then(if (barReadout) Modifier.clearOfStatus().statusHeaderLine() else Modifier) /* (894, D908) */, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Box(Modifier.editablePart(LayoutParts.id(HomeLayout.CIRCUIT, "category"), "Category LCD")) { CircuitCategory(c, ink) } }
                if (!barReadout) Box(Modifier.editablePart(LayoutParts.id(HomeLayout.CIRCUIT, "clock"), "Clock LCD")) { CircuitClock(ink) }
            }
            if (g == null) {
                StyleEmpty(Modifier.weight(1f))
            } else {
                CircuitBoard(c, ink, Modifier.weight(1f).fillMaxWidth())
                // Update 112: a fixed height, so a game with an achievement bar (or a long name) never moves the board or the
                // buttons; the buttons are pinned bottom right (moved only in Edit Home), whatever the readout does.
                // (896, the largest text: the charge bar was cut across at the readout's foot - its three lines grow with the text.
                // 897: on a low screen they took the chips' room, which stood in the category LCD - there the charge is a number on the second line)
                val charge = if (compact && androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f) 0 else 1
                val lines = with(androidx.compose.ui.platform.LocalDensity.current) { (19.sp.toPx() + 15.sp.toPx() * (1 + charge)).toDp() } + if (compact) 21.dp else 33.dp
                Box(Modifier.fillMaxWidth().height(maxOf(if (compact) 78.dp else 96.dp, lines)).padding(bottom = if (compact) 2.dp else 6.dp)) {
                    GameContent(
                        targetState = g, label = "circuitReadout", transitionSpec = { gameSwap() },
                        contentAlignment = Alignment.BottomStart,
                        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth(0.58f).editablePart(LayoutParts.id(HomeLayout.CIRCUIT, "readout"), "Game readout").nameStopsAtParts()
                    ) { shown -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomStart) { CircuitReadout(c, shown, ink, compact, bar = charge == 1) } }
                    Box(Modifier.align(Alignment.BottomEnd).editablePart(LayoutParts.id(HomeLayout.CIRCUIT, "switch"), "Power switch, Settings & Details")) { CircuitSwitch(c, g, ink, compact) }
                }
            }
        }
    }
}

/** The category on a small LCD; ◀ ▶ (or a tap on the arrows) step through them. */
@Composable
private fun CircuitCategory(c: StyleCtx, ink: Color) {
    val on = StyleNav.on(StyleNav.Zone.TOP, 0)
    val shape = RoundedCornerShape(6.dp)
    Row(
        Modifier.clip(shape).background(Lcd.copy(alpha = 0.92f))
            .border(if (on) 2.dp else 1.dp, if (on) ink else LcdEdge, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("◀", color = ink.copy(alpha = 0.95f), fontSize = 12.sp, modifier = Modifier.pointerInput(Unit) { detectTapGestures { c.actions.category(-1) } })
        Spacer(Modifier.width(8.dp))
        CategoryTitle.Native() // (Update 212: the layout's own category title.)
        FullText(
            c.categoryLabel.uppercase(), color = ink, fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            maxLines = 1, modifier = Modifier.weight(1f, fill = false).widthIn(max = 260.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text("▶", color = ink.copy(alpha = 0.95f), fontSize = 12.sp, modifier = Modifier.pointerInput(Unit) { detectTapGestures { c.actions.category(1) } })
    }
}

/** Clock and battery on an LCD. */
@Composable
private fun CircuitClock(ink: Color) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val now = rememberMinuteNow() // (832, D596)
    val time = remember(now) { android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(now)) }
    val battery = rememberBatteryInfo()
    val shape = RoundedCornerShape(6.dp)
    Row(
        Modifier.clip(shape).background(Lcd.copy(alpha = 0.92f)).border(1.dp, LcdEdge, shape).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(batteryIconFor(battery.percent, battery.charging), null, tint = ink.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text("${battery.percent}%", color = ink.copy(alpha = 0.85f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.width(10.dp))
        Text(time, color = ink, fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
    }
}

/** 828 (D573): the piece at board place [i] is a disc or cartridge on its own, not a picture filling the chip. */
private fun loosePiece(c: StyleCtx, i: Int): Boolean {
    val g = c.games.getOrNull(if (c.games.isEmpty()) -1 else i.mod(c.games.size)) ?: return false
    return c.type == com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC || c.type == com.shelf.launcher.data.CardArtType.DISC && mediaKind(g.platform) == "disc"
}

/**
 * The board: the games as chips zig-zagging along the power line, the one you're on at about a third of the width.
 * Swipe to move along it, tap a chip to pick it (tap it again to open it).
 */
@Composable
private fun CircuitBoard(c: StyleCtx, ink: Color, modifier: Modifier) {
    val select by rememberUpdatedState(c.actions.select)
    val open by rememberUpdatedState(c.actions.open)
    val latestFocus by rememberUpdatedState(c.focus)
    val count = c.games.size
    // Update 125: with Endless on the board goes round — the chips repeat, and from the last game the board glides on
    // to the first ([vf] is the place on that endless board, EndlessRow.kt).
    val loop = loopRowOn(c)
    val vf = rememberLoopFocus(c)
    // Where the board is (in games): glides between them, and the spark runs while it does.
    val pos = remember(CategorySlide.changes) { Animatable(vf.toFloat()) } // (871, D823)
    LaunchedEffect(vf) {
        // A long jump (a new category, the first / last game): straight there, no spark racing across the board.
        if (kotlin.math.abs(pos.value - vf) > 6f) pos.snapTo(vf.toFloat())
        else pos.glideOn(vf.toFloat(), stepSpring(320)) // (851, D741)
    }
    val moving = !LocalLiteEffects.current && rememberAnimationsEnabled() && !calmHere() && Features.circuitCurrent.state.value
    val clock = MediaClock.rememberFrameTime(running = moving)
    val labels = Features.circuitLabels.state.value
    val pulse = rememberFocusPulseState(animate = !LocalLiteEffects.current && LocalCardLook.current.focusEffect != com.shelf.launcher.data.FocusEffect.NONE)
    BoxWithConstraints(
        modifier.pointerInput(count, loop) {
            var acc = 0f
            detectHorizontalDragGestures(onDragEnd = { acc = 0f }) { change, dx ->
                change.consume()
                acc += dx
                val step = 56.dp.toPx()
                var target = latestFocus
                while (acc <= -step) { acc += step; if (loop) StyleLoop.walked += 1; target = if (loop) (target + 1).mod(count) else (target + 1).coerceAtMost(count - 1); select(target) }
                while (acc >= step) { acc -= step; if (loop) StyleLoop.walked -= 1; target = if (loop) (target - 1).mod(count) else (target - 1).coerceAtLeast(0); select(target) }
            }
        }.categorySlide()
    ) {
        val k = GameSize.scale(HomeLayout.CIRCUIT)
        val aspect = styleAspect(c.type).coerceIn(0.6f, 1.8f)
        // A chip: as tall as fits above (or below) the line with its trace and label.
        val chipH = ((maxHeight / 2f - 30.dp) * 0.86f * k).coerceIn(44.dp, 220.dp)
        val chipW = chipH * aspect
        val step = chipW * 0.62f
        // (835, D616: the silkscreen label stood beside its chip, in a gap a quarter of a chip wide - "U10" and, at larger text,
        // every label was half behind the next chip. It is printed between the chip and the line now, at the chip's outer corner
        // (half a chip of room), as tall as that strip allows whatever the text size.)
        val busY = maxHeight / 2f
        val anchorX = maxWidth * 0.3f
        val lead = 14.dp
        // (Pass 5, D57: the chips on screen as a derived range — read raw here, the whole board was re-composed on every
        // frame of a glide; it changes only when a chip comes in or goes out at an edge.)
        val before = (anchorX / step).toInt() + 2; val after = ((maxWidth - anchorX) / step).toInt() + 2
        val span by remember(pos, loop, count, before, after) {
            androidx.compose.runtime.derivedStateOf {
                val f = (kotlin.math.floor(pos.value).toInt() - before).let { if (loop) it else it.coerceAtLeast(0) }
                val l = (kotlin.math.ceil(pos.value).toInt() + after).let { if (loop) it else it.coerceAtMost(count - 1) }
                f..l
            }
        }
        val first = span.first; val last = span.last

        // The traces, pads and the power line under the chips.
        Canvas(Modifier.fillMaxSize()) {
            val y = busY.toPx()
            val stepPx = step.toPx()
            val ax = anchorX.toPx()
            val leadPx = lead.toPx()
            val chipHPx = chipH.toPx()
            // The line: a soft glow under a bright core.
            drawLine(ink.copy(alpha = 0.16f), Offset(0f, y), Offset(size.width, y), strokeWidth = 12.dp.toPx(), cap = StrokeCap.Round)
            drawLine(ink.copy(alpha = 0.75f), Offset(0f, y), Offset(size.width, y), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            // Current flowing along it (dashes moving right), while you rest on a game.
            if (moving) {
                val phase = -((clock.longValue / 1_000_000L) % 1200L) / 1200f * 24.dp.toPx()
                drawLine(
                    Color.White.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 19.dp.toPx()), phase)
                )
            }
            for (i in first..last) {
                val x = ax + (i - pos.value) * stepPx
                val up = Math.floorMod(i, 2) == 0
                val on = i == vf
                val col = if (on) ink else ink.copy(alpha = 0.35f)
                val endY = if (up) y - leadPx else y + leadPx
                // The trace from the pad to the chip, with a little dog-leg.
                drawLine(col, Offset(x, y), Offset(x, endY), strokeWidth = (if (on) 3.dp else 2.dp).toPx())
                drawCircle(if (on) Color.White else col, radius = (if (on) 5.dp else 3.5.dp).toPx(), center = Offset(x, y))
                drawCircle(Color.Black.copy(alpha = 0.5f), radius = 1.5.dp.toPx(), center = Offset(x, y))
                // A via beside the pad.
                drawCircle(col, radius = 3.dp.toPx(), center = Offset(x + stepPx * 0.5f, if (up) y + leadPx * 0.9f else y - leadPx * 0.9f), style = Stroke(1.dp.toPx()))
                if (on) {
                    // The chip's outline glow on the board. (828, D573: round under a disc or a loose cartridge - the plain box of light
                    // stood behind them as a brown panel.)
                    val top = if (up) endY - chipHPx else endY
                    if (loosePiece(c, vf)) {
                        val r = maxOf(chipW.toPx(), chipHPx) * 0.68f
                        val mid = Offset(x, top + chipHPx / 2)
                        drawCircle(Brush.radialGradient(0.6f to ink.copy(alpha = 0.34f + 0.14f * pulse.value), 1f to Color.Transparent, center = mid, radius = r), r, mid)
                    } // (866: a chip's own light is drawn with it, in its cover's shape)
                }
            }
            // The spark: runs along the line to the game you're on while the board glides.
            val gap = vf - pos.value
            if (kotlin.math.abs(gap) > 0.02f) {
                val padX = ax + (vf - pos.value) * stepPx
                val tail = (if (gap > 0) -1f else 1f) * minOf(kotlin.math.abs(gap) * stepPx, 90.dp.toPx())
                drawLine(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.White), startX = padX + tail, endX = padX),
                    Offset(padX + tail, y), Offset(padX, y), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round
                )
                drawCircle(Color.White, radius = 5.dp.toPx(), center = Offset(padX, y))
                drawCircle(ink.copy(alpha = 0.45f), radius = 12.dp.toPx(), center = Offset(padX, y))
            }
        }
        // The chips.
        // (Update 246, #60: the places picked before the loop — a `continue` in it made Compose give each pass its
        // own group, so a step that moved every game one place along threw them all away and built them again.)
        // (824, D557: OnceGlide - the leaving copy fades out as its next one fades in.)
        val onceBefore = minOf(kotlin.math.ceil(anchorX / step).toInt(), (count - 1) / 2)
        val once = rememberOnceGlide(count, loop, last - first + 1) { pos.value }
        for (i in (first..last).filter { i -> once.built(i, vf, onceBefore) }) {
            // (Update 174: each game once in a short category.)
            // (Update 226, #105: as many before yours as fit left of it — the rest go after it, on screen.)
            val real = if (loop) i.mod(count) else i
            val g = c.games[real]
            val up = Math.floorMod(i, 2) == 0
            val on = i == vf
            val sel = on && StyleNav.zone == StyleNav.Zone.GAMES
            androidx.compose.runtime.key(if (loop) "${g.stableKey}#${Math.floorDiv(i, count)}" else g.stableKey) {
                val lift by styleLiftState(sel)
                // (Placed in the layout step, so the glide moves the chip without composing it again.)
                fun xNow() = anchorX + step * (i - pos.value) - chipW / 2
                val y = if (up) busY - lead - chipH else busY + lead
                Box(
                    Modifier
                        .offset { androidx.compose.ui.unit.IntOffset(xNow().roundToPx(), y.roundToPx()) }
                        .size(chipW, chipH)
                        .zIndex(if (on) 2f else 1f)
                        // Update 125: the game window grows out of the chip, like on the other layouts.
                        .then(if (on) Modifier.focusedCard() else Modifier)
                        .graphicsLayer {
                            val s = 1f + 0.1f * lift
                            scaleX = s; scaleY = s
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, if (up) 1f else 0f)
                            alpha = (if (on) 1f else 0.82f) * once.alpha(i, onceBefore)
                        }
                        .pointerInput(real) { detectTapGestures { if (real == GridHome.focus) open() else select(real) } }
                ) {
                    // (866: the chip has its cover's shape - its light and its legs too; the lower row hangs from its traces)
                    val shape = if (c.type == com.shelf.launcher.data.CardArtType.COVER) wholeShape(c.cover(g)) else null
                    val foot = if (up) 1f else 0f
                    val loose = loosePiece(c, i)
                    if (on && !loose) Canvas(Modifier.fillMaxSize().coverShape(shape, up = foot)) {
                        val o = 6.dp.toPx()
                        drawRect(ink.copy(alpha = 0.12f + 0.08f * pulse.value), Offset(-o, -o), androidx.compose.ui.geometry.Size(size.width + 2 * o, size.height + 2 * o))
                    }
                    StyleArt(c, g, Modifier.fillMaxSize(), corner = 4.dp, focused = sel, fx = if (sel) pulse else null, ring = ink, foot = foot)
                    // The chip's legs along the side facing away from the line. (828: a disc has none - they hung in the air over it.)
                    if (!loose) Canvas(Modifier.fillMaxSize().coverShape(shape, up = foot)) {
                        val legs = 6
                        val lw = 2.dp.toPx(); val lh = 4.dp.toPx()
                        val ly = if (up) 0f else size.height - lh
                        for (n in 0 until legs) {
                            val lx = size.width * (n + 1) / (legs + 1f) - lw / 2
                            drawRect(Color(0xFFB8BEC6).copy(alpha = if (on) 0.9f else 0.55f), Offset(lx, if (up) ly - lh else ly + lh), androidx.compose.ui.geometry.Size(lw, lh))
                        }
                    }
                }
                // The board's printing: the chip's number at its trace. (866: it stood between the chips, "U11" half under the next one.)
                if (labels) Text(
                    "U${real + 1}", color = (if (on) ink else LcdInk.copy(alpha = 0.45f)), fontSize = with(androidx.compose.ui.platform.LocalDensity.current) { 9.dp.toSp() },
                    lineHeight = with(androidx.compose.ui.platform.LocalDensity.current) { 11.dp.toSp() }, fontFamily = FontFamily.Monospace,
                    modifier = Modifier.offset { androidx.compose.ui.unit.IntOffset((xNow() + chipW / 2 + 4.dp).roundToPx(), (if (up) busY - lead + 0.5.dp else busY + 2.5.dp).roundToPx()) }
                        // (810, D474: the board's printing - the next chip may stand over it, as on a real board; graders leave it out)
                        .semantics { this[QaClip.Decor] = true }
                )
            }
        }
    }
}

/** The game's readout: name, console, time played and its achievements as a charge bar. */
@Composable
private fun CircuitReadout(c: StyleCtx, g: com.shelf.launcher.data.Game, ink: Color, compact: Boolean, bar: Boolean) {
    val shape = RoundedCornerShape(8.dp)
    val titles = LocalTitleOptions.current
    Column(
        Modifier.widthIn(max = 460.dp).clip(shape).background(Lcd.copy(alpha = 0.9f)).border(1.dp, LcdEdge, shape)
            .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 9.dp)
    ) {
        FitText(titles.display(g.name), LcdInk, maxSize = if (compact) 16.sp else 20.sp, minSize = if (compact) 14.sp else 17.sp, maxLines = 1, fontWeight = FontWeight.Bold, slideWhenCut = true, extraLine = false)
        // (810 gallery, KONKR x1.3: a plain line cut 'SUPER NINTENDO ENTERTAINMENT' at the readout's edge - rule 11. The console's short
        // name where the official one doesn't fit; sliding only if even that doesn't.)
        val played = stylePlaytime(c.playtime(g), c.lastPlayed(g) != null).uppercase()
        val had = c.progress(g)
        if (!bar) {
            val charge = had?.let { "  ⚡ ${it.first}/${it.second}" }.orEmpty()
            FullText(com.shelf.launcher.data.ConsoleNames.short(g.platform).uppercase() + charge + "  ·  " + played, color = ink.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1,
                fontFamily = FontFamily.Monospace)
        } else FullTextOrShort(
            titles.console(g.platform).uppercase() + "  ·  " + played, com.shelf.launcher.data.ConsoleNames.short(g.platform).uppercase() + "  ·  " + played,
            color = ink.copy(alpha = 0.85f), fontSize = 11.sp, style = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace)
        )
        // (830: the charge bar's room is kept - the readout grew and shrank from game to game)
        if (bar) SteadyPart(had != null, keep = c.anyAchievements) {
            val p = had ?: (0 to 1)
            Row(Modifier.padding(top = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.Bolt, null, tint = ink, modifier = Modifier.size(12.dp)) // (899: the sign came out as a yellow picture, pale on pale)
                Spacer(Modifier.width(5.dp))
                // A battery-like charge: ten cells.
                // (940: in a narrow readout the cells get thinner - the count beside them broke into single letters)
                Row(Modifier.weight(1f, fill = false), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    val lit = ((p.first.toFloat() / p.second) * 10f).toInt().coerceIn(0, 10)
                    for (n in 0 until 10) Box(Modifier.weight(1f, fill = false).size(9.dp, 8.dp).background(if (n < lit) ink else ink.copy(alpha = 0.15f)))
                }
                Spacer(Modifier.width(6.dp))
                Text("${p.first}/${p.second}", color = LcdInk.copy(alpha = 0.8f), fontSize = 11.sp, fontFamily = FontFamily.Monospace, maxLines = 1, softWrap = false)
            }
        }
    }
}

/**
 * Play as a power switch; under it two small LCD buttons (update 112): Settings (the game's own settings) and Details
 * (its details window). Always the same size, whatever the game.
 */
@Composable
private fun CircuitSwitch(c: StyleCtx, g: com.shelf.launcher.data.Game, ink: Color, compact: Boolean) {
    val playOn = StyleNav.on(StyleNav.Zone.BAR, 0)
    val setOn = StyleNav.on(StyleNav.Zone.BAR, 1)
    val moreOn = StyleNav.on(StyleNav.Zone.BAR, 2)
    val play by rememberUpdatedState(c.actions.play)
    val options by rememberUpdatedState(c.actions.options)
    val open by rememberUpdatedState(c.actions.open)
    val lcd = Lcd
    val lcdEdge = LcdEdge
    val knob by androidx.compose.animation.core.animateFloatAsState(if (playOn) 1f else 0f, tween(200), label = "circuitKnob")
    Column(horizontalAlignment = Alignment.End) {
        val h = if (compact) 40.dp else 48.dp
        // (864, x1.3: the knob stood on the last letters, 'CONTIN'. As wide as its longer word needs beside the knob, the same on every game.)
        val playMeasurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 1)
        val playDens = androidx.compose.ui.platform.LocalDensity.current
        val w = remember(playDens, compact) {
            val word = playMeasurer.measure("CONTINUE", androidx.compose.ui.text.TextStyle(fontSize = if (compact) 11.sp else 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                softWrap = false, maxLines = 1).size.width
            circuitPlayWidth(if (compact) 116.dp else 140.dp, h, with(playDens) { word.toDp() })
        }
        Box(
            Modifier.size(w, h).clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(lcd, if (playOn) ink.copy(alpha = 0.55f) else lcdEdge)))
                .border(if (playOn) 2.dp else 1.dp, if (playOn) ink else lcdEdge, RoundedCornerShape(50))
                .pointerInput(g.stableKey) { detectTapGestures { StyleNav.tapped(StyleNav.Zone.BAR, 0); play(g) } }
        ) {
            Text(
                if (c.lastPlayed(g) != null) "CONTINUE" else "PLAY", color = if (playOn) com.shelf.launcher.ui.theme.textOn(androidx.compose.ui.graphics.lerp(lcd, ink, 0.55f), LcdInk) else LcdInk, fontSize = if (compact) 11.sp else 13.sp,
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp)
            )
            // The switch's knob slides over when it's picked.
            Box(
                Modifier.align(Alignment.CenterEnd).padding(4.dp).offset(x = -(w - h) * KNOB_REST * (1f - knob)).size(h - 8.dp)
                    .clip(RoundedCornerShape(50)).background(if (playOn) Color.White else Color(0xFF9AA39D))
            )
        }
        Spacer(Modifier.height(6.dp))
        val shape = RoundedCornerShape(6.dp)
        // (810, D468 - KONKR x1.3 on 806: the two buttons kept half of Play's width each, 'SETTINGS' 114 px in 95 slid as 'SETTINC'.
        // The pair is as wide as its longer word needs (both halves alike), never narrower than Play.)
        val lcdMeasurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 2)
        val lcdDens = androidx.compose.ui.platform.LocalDensity.current
        val rowW = remember(lcdDens, w) {
            val word = listOf("SETTINGS", "DETAILS").maxOf {
                lcdMeasurer.measure(it, androidx.compose.ui.text.TextStyle(fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                    softWrap = false, maxLines = 1).size.width
            }
            circuitButtonsWidth(w, with(lcdDens) { word.toDp() })
        }
        Row(Modifier.width(rowW), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            @Composable
            fun Lcdb(label: String, on: Boolean, index: Int, m: Modifier, action: () -> Unit) {
                Box(
                    m.clip(shape).background(lcd.copy(alpha = 0.9f)).border(if (on) 2.dp else 1.dp, if (on) ink else lcdEdge, shape)
                        .tapOnly { StyleNav.tapped(StyleNav.Zone.BAR, index); action() }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // (676r, D340 - RP Nova x1.3: "SETTING" / "DETAIL" cut in their half of the row: shrink, then slide - rule 11.)
                    FullText(label, if (on) ink else LcdInk.copy(alpha = 0.75f), 10.sp, maxLines = 1, fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold)
                }
            }
            Lcdb("SETTINGS", setOn, 1, Modifier.weight(1f)) { options(g) }
            Lcdb("DETAILS", moreOn, 2, Modifier.weight(1f)) { open() }
        }
    }
}

/** 864 (pure): the Play switch's width - [least], or as much as [word] needs beside the [h] high switch's knob where it rests. */
internal fun circuitPlayWidth(least: androidx.compose.ui.unit.Dp, h: androidx.compose.ui.unit.Dp, word: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp =
    maxOf(least, (14.dp + word + 7.dp + (h - 4.dp) - h * KNOB_REST) / (1f - KNOB_REST))

/** How far from its end the knob rests, as a share of its way. */
private const val KNOB_REST = 0.12f

/** 810 (D468, pure): the Settings / Details pair's width - Play's [playW], or two halves that each hold [word] with 8 dp a side. */
internal fun circuitButtonsWidth(playW: androidx.compose.ui.unit.Dp, word: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp =
    maxOf(playW, (word + 16.dp) * 2 + 6.dp)

/** The circuit board behind the layout (whole screen): faint traces, vias and pads, in the board's colour. */
@Composable
internal fun CircuitBackdrop(modifier: Modifier = Modifier) {
    val ink = boardInk()
    val bg = when (Features.circuitColors.state.value) {
        Features.CircuitColors.GREEN -> Brush.verticalGradient(listOf(Color(0xFF0B1A12), Color(0xFF06100B)))
        Features.CircuitColors.DARK -> Brush.verticalGradient(listOf(Color(0xFF0D0F14), Color(0xFF07080B)))
        // Update 112: the board in your theme's colours (its background, a touch lighter at the top).
        Features.CircuitColors.THEME -> ShelfTheme.colors.let { t -> Brush.verticalGradient(listOf(androidx.compose.ui.graphics.lerp(t.background, t.surface, 0.5f), t.background)) }
    }
    Canvas(modifier.background(bg)) {
        val rnd = java.util.Random(4242)
        val grid = 28.dp.toPx()
        val cols = (size.width / grid).toInt() + 1
        val rows = (size.height / grid).toInt() + 1
        val line = ink.copy(alpha = 0.07f)
        repeat((cols * rows) / 5) {
            var x = rnd.nextInt(cols) * grid
            var y = rnd.nextInt(rows) * grid
            val segs = 2 + rnd.nextInt(3)
            repeat(segs) {
                val horizontal = rnd.nextBoolean()
                val len = (1 + rnd.nextInt(4)) * grid * (if (rnd.nextBoolean()) 1 else -1)
                val nx = if (horizontal) x + len else x
                val ny = if (horizontal) y else y + len
                drawLine(line, Offset(x, y), Offset(nx, ny), strokeWidth = 1.5.dp.toPx())
                x = nx; y = ny
            }
            drawCircle(line.copy(alpha = 0.12f), radius = 3.dp.toPx(), center = Offset(x, y), style = Stroke(1.dp.toPx()))
        }
    }
}
