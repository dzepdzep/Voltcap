package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaBadges
import com.shelf.launcher.data.RaComment
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.legibleOn

/*
 * 899 (owner, 30 Dec: "achievement navigation still needs a lot of improvement, please fix and make it much nicer to look at and control").
 * The achievement page is one steady board: the game and its progress in one line, the filters as tabs L1 / R1 turn from anywhere, the
 * achievements as short rows at the left and the one you are on in full at the right. Nothing unfolds between the rows, so nothing moves
 * but the list itself; its light stays near the middle. X steps the order, Y the look, L2 / R2 a screenful; A or RIGHT goes to what can be
 * done with the achievement, B or LEFT back to it. On a narrow window or at large text the details open under the row as before.
 */

/** Room for the list and the achievement beside it: 520 dp at the normal text size, more as the text grows (pure). */
internal fun achTwoPane(width: Dp, fontScale: Float): Boolean = width / fontScale.coerceAtLeast(1f) >= 440.dp

/** The place in a list of [n] a screenful ([step] rows) on or back from [from] (pure). */
internal fun achJump(from: Int, dir: Int, n: Int, step: Int = 6): Int = if (n <= 0) 0 else (from + dir * step).coerceIn(0, n - 1)

/**
 * Another filter, order or look puts the light on its achievement there - but the row it was on is gone a moment earlier, and the light fell
 * on whatever came first (the filters lit up in between, with their sound). While the page turns, the light waits here, unseen.
 */
internal class AchHold {
    val spot = FocusRequester()
    var on = false; private set
    /** Before the page changes; [held]: the controller is on the board (not on the filters or the keys). */
    fun wait(held: Boolean) { if (held) { on = true; runCatching { spot.requestFocus() } } }
    fun over() { on = false }
}
@Composable
internal fun AchWaits(hold: AchHold) = Box(Modifier.size(1.dp).focusRequester(hold.spot).focusProperties { canFocus = hold.on }.focusable())

/** The board's first line: the game's picture and name, how far you are, close. */
@Composable
internal fun AchBoardHead(title: String, game: String, icon: String?, line: String, frac: Float, full: Boolean, power: Boolean, onDismiss: () -> Unit) {
    val ink = if (full) ShelfTheme.gold else ShelfTheme.accent
    val fill = if (full) ShelfTheme.goldFill else ShelfTheme.accent
    Row(Modifier.fillMaxWidth().padding(start = 18.dp, end = 14.dp, top = 9.dp, bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) Box(Modifier.size(40.dp).clip(uiRounded(9.dp)).background(inkTint(0.06f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.EmojiEvents, null, tint = ink, modifier = Modifier.size(20.dp))
            AsyncImage(icon, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else IconBadge(Icons.Filled.EmojiEvents, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            FullText(game, color = ShelfTheme.colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = headingFont(), reserve = false)
            FullText(listOf(title, line).filter { it.isNotBlank() }.joinToString("  ·  "), color = ShelfTheme.textMuted, fontSize = 12.sp, reserve = false)
        }
        Spacer(Modifier.width(14.dp))
        // Power cells keeps its battery, the other looks a plain bar.
        if (power) AchBattery(frac, fill, Modifier.width(132.dp).height(22.dp))
        else Box(Modifier.width(110.dp).height(6.dp).clip(uiRounded(3.dp)).background(inkTint(0.14f))) { Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).fillMaxHeight().background(fill)) }
        Spacer(Modifier.width(10.dp))
        Text("${(frac * 100).toInt()}%", color = ink, fontSize = 20.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
        Spacer(Modifier.width(14.dp))
        CloseButton(onDismiss, size = 34.dp)
    }
}

/** The battery of the Power cells look: ten cells, the filled ones lit, a cap at the right. */
@Composable
internal fun AchBattery(frac: Float, fill: Color, modifier: Modifier) {
    val shell = inkTint(0.08f); val rim = inkTint(0.35f); val empty = inkTint(0.06f)
    Canvas(modifier) {
        val capW = size.height * 0.22f
        val bodyW = size.width - capW - 4f
        val r = CornerRadius(size.height * 0.22f)
        drawRoundRect(shell, size = Size(bodyW, size.height), cornerRadius = r)
        drawRoundRect(rim, size = Size(bodyW, size.height), cornerRadius = r, style = Stroke(1.dp.toPx()))
        drawRoundRect(rim, topLeft = Offset(bodyW + 2f, size.height * 0.3f), size = Size(capW, size.height * 0.4f), cornerRadius = CornerRadius(3f))
        val cells = 10; val pad = 2.5f.dp.toPx(); val gap = 2.dp.toPx()
        val cw = (bodyW - pad * 2 - gap * (cells - 1)) / cells
        for (i in 0 until cells) {
            val x = pad + i * (cw + gap)
            val part = ((frac * cells) - i).coerceIn(0f, 1f)
            drawRoundRect(empty, topLeft = Offset(x, pad), size = Size(cw, size.height - pad * 2), cornerRadius = CornerRadius(3f))
            if (part > 0f) drawRoundRect(Brush.verticalGradient(listOf(fill, fill.copy(alpha = 0.7f))), topLeft = Offset(x, pad),
                size = Size(cw * part, size.height - pad * 2), cornerRadius = CornerRadius(3f))
        }
    }
}

/** One filter in the strip. */
internal class AchFilterTab(val label: String, val count: Int?, val on: Boolean, val pick: () -> Unit)

/**
 * The filters between L1 and R1. One stop for the controller: LEFT / RIGHT turn them there too, DOWN goes back to the achievement you
 * were on. The one in use is always whole in view.
 */
@Composable
internal fun AchTabs(tabs: List<AchFilterTab>, focus: FocusRequester, onStep: (Int) -> Unit, onHeld: () -> Unit, onDown: () -> Unit) {
    val scroll = rememberScrollState()
    val at = tabs.indexOfFirst { it.on }
    val places = remember { HashMap<Int, IntRange>() }
    LaunchedEffect(at, scroll.maxValue, scroll.viewportSize) {
        if (scroll.maxValue in 1 until Int.MAX_VALUE) places[at]?.let { p -> scroll.animateScrollTo(((p.first + p.last) / 2 - scroll.viewportSize / 2).coerceIn(0, scroll.maxValue)) }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.clip(uiRounded(50)).focusProperties { canFocus = false }.clickable { onStep(-1) }.padding(6.dp)) { GlyphPill("L1", ShelfTheme.colors.textPrimary) }
        Row(
            Modifier.weight(1f, fill = false).clip(uiRounded(50)).background(inkTint(0.06f))
                .focusRequester(focus).onFocusChanged { if (it.isFocused) onHeld() }
                .onKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (e.key) {
                        Key.DirectionLeft -> { onStep(-1); true }
                        Key.DirectionRight -> { onStep(1); true }
                        Key.DirectionDown -> { onDown(); true }
                        else -> false
                    }
                }
                .semantics { contentDescription = "Show: " + tabs.getOrNull(at)?.label.orEmpty() }
                .shelfFocusable(uiRounded(50)).sideFade(scroll).horizontalScroll(scroll).padding(3.dp)
        ) {
            tabs.forEachIndexed { i, t ->
                val ink = if (t.on) onAccentColor() else ShelfTheme.colors.textPrimary
                Row(
                    Modifier.onGloballyPositioned { c -> val x = c.positionInParent().x.toInt(); places[i] = x..(x + c.size.width) }
                        .clip(uiRounded(50)).background(if (t.on) ShelfTheme.accent else Color.Transparent)
                        .focusProperties { canFocus = false }.clickable { t.pick() }.padding(horizontal = 13.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(t.label, color = ink, fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    if (t.count != null) { Spacer(Modifier.width(6.dp)); Text("${t.count}", color = ink.copy(alpha = 0.78f), fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1, softWrap = false) }
                }
            }
        }
        Box(Modifier.clip(uiRounded(50)).focusProperties { canFocus = false }.clickable { onStep(1) }.padding(6.dp)) { GlyphPill("R1", ShelfTheme.colors.textPrimary) }
    }
}

/** A line that goes on past its edge fades out there. */
private fun Modifier.sideFade(state: androidx.compose.foundation.ScrollState): Modifier =
    graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val e = 26.dp.toPx()
        fun edge(from: Float, to: Float) = drawRect(androidx.compose.ui.graphics.Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = from, endX = to),
            topLeft = androidx.compose.ui.geometry.Offset(minOf(from, to), 0f), size = androidx.compose.ui.geometry.Size(e, size.height), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
        if (state.canScrollBackward) edge(0f, e)
        if (state.canScrollForward) edge(size.width, size.width - e)
    }

/** A key of the board's foot: the button it sits on and what it stands at ("X  Order: Set order"); a tap does the same. */
@Composable
internal fun AchKey(symbol: String, label: String, onHeld: () -> Unit = {}, onClick: () -> Unit) {
    Row(
        Modifier.onFocusChanged { if (it.isFocused) onHeld() }.clip(uiRounded(50)).background(inkTint(0.07f)).shelfClickable(uiRounded(50)) { onClick() }.heightIn(min = 35.dp).padding(start = 9.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlyphPill(symbol, ShelfTheme.colors.textPrimary)
        Spacer(Modifier.width(8.dp))
        Text(label, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold)
    }
}

/** An achievement's picture: in colour in its ring once unlocked, grey with a lock before. */
@Composable
internal fun AchBadge(a: RaAchievementDetail, size: Dp, round: Boolean, ring: Color, bright: Boolean = false) {
    val shape = if (round) CircleShape else uiRounded(size * 0.2f)
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().clip(shape).background(Color(0xFF1B1E24)).border(if (a.isUnlocked) 2.dp else 1.dp, if (a.isUnlocked) ring else inkTint(0.2f), shape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.EmojiEvents, null, tint = Color.White.copy(alpha = if (a.isUnlocked) 0.7f else 0.3f), modifier = Modifier.size(size * 0.42f))
            RaBadges.url(a.badgeName)?.let { AsyncImage(it, null, contentScale = ContentScale.Crop, colorFilter = if (a.isUnlocked) null else GreyMatrix,
                modifier = Modifier.fillMaxSize().padding(3.dp).clip(shape).alpha(if (a.isUnlocked) 1f else if (bright) 0.75f else 0.55f)) }
        }
        if (!a.isUnlocked) Box(Modifier.align(Alignment.BottomEnd).size(size * 0.36f).clip(CircleShape).background(Color(0xFF1B1E24)), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Lock, "Locked", tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(size * 0.24f))
        }
    }
}

/** What an unlocked achievement is lit in: gold when fewer than one in ten players have it. */
@Composable
internal fun achLit(a: RaAchievementDetail): Color = if ((a.unlockPercent ?: 100f) < 10f) ShelfTheme.gold else ShelfTheme.accent

/** One achievement in the board's list: its picture, its name, and what tells it from the next one. */
@Composable
internal fun AchLine(
    a: RaAchievementDetail, view: Features.AchView, showRarity: Boolean, markedMissed: Boolean, selected: Boolean, isNew: Boolean,
    modifier: Modifier = Modifier, /** What it asks, too: where there is no room for the pane beside the list. */ describe: Boolean = false, onClick: () -> Unit
) {
    val lit = achLit(a)
    val accent = ShelfTheme.accent
    val power = view == Features.AchView.POWER
    val shape = uiRounded(if (power) 30.dp else 12.dp)
    val rarity = if (showRarity) AchRarity.of(a.unlockPercent) else null
    Row(
        modifier.fillMaxWidth().heightIn(min = 58.dp).clip(shape)
            .background(
                when {
                    selected -> Brush.horizontalGradient(listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.14f)))
                    power && a.isUnlocked -> Brush.horizontalGradient(listOf(lit.copy(alpha = 0.20f), inkTint(0.04f)))
                    view == Features.AchView.LIST -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    else -> Brush.horizontalGradient(listOf(inkTint(0.05f), inkTint(0.05f)))
                }
            )
            // (While the controller is in the pane the achievement it belongs to keeps a frame.)
            .then(if (selected) Modifier.border(1.5.dp, accent.copy(alpha = 0.75f), shape) else Modifier)
            .shelfClickable(shape) { onClick() }
            .padding(start = 7.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AchBadge(a, 46.dp, round = power, ring = lit, bright = selected)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            FitText(a.title ?: "Achievement", color = if (a.isUnlocked || selected) ShelfTheme.colors.textPrimary else ShelfTheme.colors.textPrimary.copy(alpha = 0.84f),
                maxSize = 14.sp, minSize = 11.sp, maxLines = 2, fontWeight = FontWeight.Bold, slideWhenCut = true)
            if (describe) a.description?.takeIf { it.isNotBlank() }?.let { Text(it, color = ShelfTheme.textMuted, fontSize = 11.5.sp, lineHeight = 15.sp) }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                a.points?.let {
                    Icon(Icons.Filled.Bolt, "Points", tint = if (a.isUnlocked) lit else ShelfTheme.textMuted, modifier = Modifier.size(12.dp))
                    Text("$it", color = ShelfTheme.colors.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Spacer(Modifier.width(9.dp))
                }
                // (The date once you have it; how many players do while you don't.)
                val day = if (a.isUnlocked) (a.dateEarnedHardcore ?: a.dateEarned)?.takeIf { it.isNotBlank() }?.let(::earnedDay) else null
                if (day != null) Text(day, color = ShelfTheme.textMuted, fontSize = 11.sp, maxLines = 1, softWrap = false)
                else if (rarity != null) Text(achShare(a.unlockPercent ?: 0f), color = rarityInk(rarity), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
            }
        }
        if (isNew) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.clip(uiRounded(50)).background(ShelfTheme.goldFill).padding(horizontal = 7.dp, vertical = 2.dp)) { Text("NEW", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false) }
        }
        if (a.isMissable) { Spacer(Modifier.width(8.dp)); MissableIcon(markedMissed) }
        if (view == Features.AchView.TROPHY) {
            Spacer(Modifier.width(8.dp))
            val t = AchTier.of(a)
            Icon(Icons.Filled.EmojiEvents, t.label, tint = t.color.legibleOn(3f, listOf(ShelfTheme.colors.surface, ShelfTheme.colors.surfaceRaised)), modifier = Modifier.size(20.dp))
        }
    }
}

/** "12% of players" */
internal fun achShare(p: Float): String = (if (p <= 0f) "0%" else if (p < 1f) "<1%" else if (p < 10f) String.format(java.util.Locale.getDefault(), "%.1f%%", p) else "${p.toInt()}%") + " of players"

/**
 * The achievement you are on, in full: its picture, name, what to do, how rare, when; at its foot what can be done with it - always whole,
 * the text above scrolls. Comments take the text's place while they are open.
 */
@Composable
internal fun AchPane(
    a: RaAchievementDetail, showRarity: Boolean, easiest: Boolean, markedMissed: Boolean, raGameId: Int?, tier: Boolean,
    first: FocusRequester, commentsOpen: Boolean, onComments: (Boolean) -> Unit, comments: RaCommentsState,
    onMarkMissed: (Boolean) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier, onFocus: (Boolean) -> Unit
) {
    val lit = achLit(a)
    val glow = if (a.isUnlocked) lit.copy(alpha = 0.20f) else inkTint(0.05f)
    var within by remember { mutableStateOf(false) }
    // (At a large text size what it asks comes first: a smaller picture, the keys in one word.)
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.3f
    Column(
        modifier.clip(uiRounded(18.dp)).background(inkTint(0.04f)).background(Brush.verticalGradient(0f to glow, 0.55f to Color.Transparent))
            .border(1.dp, inkTint(0.08f), uiRounded(18.dp))
            .onFocusChanged { within = it.hasFocus; onFocus(it.hasFocus) }
            .onKeyEvent { e -> if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionLeft) { onBack(); true } else false }
            .padding(if (large) 10.dp else 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AchBadge(a, if (commentsOpen || large) 40.dp else 66.dp, round = false, ring = lit)
            Spacer(Modifier.width(if (large) 9.dp else 13.dp))
            Column(Modifier.weight(1f)) {
                Text(if (a.isUnlocked) "UNLOCKED" else if (easiest) "LOCKED  ·  EASIEST NEXT" else "LOCKED", color = if (a.isUnlocked) lit.onWindow(over = glow) else ShelfTheme.textMuted,
                    fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp, maxLines = 1, softWrap = false)
                Spacer(Modifier.height(2.dp))
                FitText(a.title ?: "Achievement", color = ShelfTheme.colors.textPrimary, maxSize = if (commentsOpen || large) 14.sp else 17.sp, minSize = 12.sp, maxLines = if (commentsOpen || large) 2 else 3,
                    fontWeight = FontWeight.Bold, slideWhenCut = true)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (commentsOpen) AchComments(comments, Modifier.weight(1f).fillMaxWidth(), grab = within) else {
            val scroll = rememberScrollState()
            LaunchedEffect(a.id) { scroll.scrollTo(0) }
            Column(Modifier.weight(1f).fillMaxWidth().sceneFadeEdges(scroll, edge = 14.dp).verticalScroll(scroll)) {
                if (scroll.maxValue in 1 until Int.MAX_VALUE) ScrollStop(scroll)
                Text(a.description?.takeIf { it.isNotBlank() } ?: "No description.", color = ShelfTheme.colors.textPrimary, fontSize = 13.5.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(8.dp))
                val rarity = if (showRarity) AchRarity.of(a.unlockPercent) else null
                val points = a.points?.let { countOf(it, "point") }
                if (rarity != null) {
                    val ink = rarityInk(rarity)
                    val p = a.unlockPercent ?: 0f
                    Row { Box(Modifier.weight(1f).padding(end = 8.dp)) { AchFact(rarity.label + "  ·  " + achShare(p), ink) }; if (points != null) AchFact(points, ShelfTheme.colors.textPrimary) }
                    Box(Modifier.padding(top = 4.dp, bottom = 5.dp).fillMaxWidth().height(4.dp).clip(uiRounded(2.dp)).background(inkTint(0.12f))) {
                        Box(Modifier.fillMaxWidth((p / 100f).coerceIn(0.01f, 1f)).fillMaxHeight().background(ink))
                    }
                }
                val worth = listOfNotNull(points.takeIf { rarity == null }, if (tier) AchTier.of(a).label else null, achType(a.type)).joinToString("  ·  ")
                if (worth.isNotEmpty()) AchFact(worth, ShelfTheme.textMuted)
                val hard = achMoment(a.dateEarnedHardcore); val soft = achMoment(a.dateEarned)
                if (hard != null) AchFact("Hardcore  ·  $hard", ShelfTheme.textMuted) else if (soft != null) AchFact("Unlocked  ·  $soft", ShelfTheme.textMuted)
                if (a.isMissable) Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    MissableIcon(markedMissed); Spacer(Modifier.width(6.dp))
                    AchFact(when { a.isUnlocked -> "Missable - you have it"; markedMissed -> "You marked it as missed"; else -> "Missable: easy to lose for good" }, ShelfTheme.textMuted)
                }
            }
        }
        val pin = raGameId != null && !a.isUnlocked
        val missed = a.isMissable && !a.isUnlocked
        if (!a.fromSteam || pin || missed) {
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                if (!a.fromSteam) Chip(if (commentsOpen) (if (large) "Close" else "Close comments") else "Comments" + (comments.list?.let { " ${it.size}${if (comments.more) "+" else ""}" } ?: ""),
                    accent = commentsOpen, modifier = Modifier.focusRequester(first)) { onComments(!commentsOpen) }
                if (commentsOpen) {
                    Chip(if (large) (if (commentsNewestFirst.value) "Newest" else "Oldest") else if (commentsNewestFirst.value) "Newest first" else "Oldest first", accent = false) { commentsNewestFirst.value = !commentsNewestFirst.value }
                    if (comments.more) Chip(if (comments.loading) "Loading…" else "Load older", accent = false, enabled = !comments.loading) { comments.onMore() }
                } else {
                    if (pin && raGameId != null) {
                        val on = com.shelf.launcher.data.RaPin.isPinned(raGameId, a.id)
                        Chip(if (large) (if (on) "Unpin" else "Pin") else if (on) "Unpin from the game" else "Pin in the game", accent = on, modifier = if (a.fromSteam) Modifier.focusRequester(first) else Modifier) { com.shelf.launcher.data.RaPin.toggle(raGameId, a.id) }
                    }
                    if (missed) Chip(if (large) (if (markedMissed) "Not missed" else "Missed") else if (markedMissed) "Not missed" else "I missed this", accent = false, modifier = if (a.fromSteam && !pin) Modifier.focusRequester(first) else Modifier) { onMarkMissed(!markedMissed) }
                }
            }
        }
    }
}

/** An achievement's community comments as the page has them. */
internal class RaCommentsState(val list: List<RaComment>?, val loading: Boolean, val failed: Boolean, val more: Boolean, val onLoad: () -> Unit, val onMore: () -> Unit)

/** [grab]: the controller is in the pane: the first comment takes it once they are there, UP / DOWN read on. */
@Composable
private fun AchComments(c: RaCommentsState, modifier: Modifier, grab: Boolean) {
    val scroll = rememberScrollState()
    val top = remember { FocusRequester() }
    val list = c.list?.let { sortedComments(it) }
    LaunchedEffect(list != null) { if (grab && !list.isNullOrEmpty()) { kotlinx.coroutines.delay(40); runCatching { top.requestFocus() } } }
    Column(modifier.sceneFadeEdges(scroll, edge = 14.dp).verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        when {
            list == null && c.failed -> Row { Chip("Couldn't load - try again", accent = false, modifier = Modifier.focusRequester(top)) { c.onLoad() } }
            list == null -> MutedNote("Loading comments…")
            list.isEmpty() -> MutedNote("No comments on this one yet.")
            else -> {
                list.forEachIndexed { i, m ->
                    Column(
                        Modifier.then(if (i == 0) Modifier.focusRequester(top) else Modifier).fillMaxWidth().clip(uiRounded(9.dp)).background(inkTint(0.05f))
                            .shelfFocusable(uiRounded(9.dp)).semantics(mergeDescendants = true) {}.padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Text((m.User ?: "Someone") + (m.Submitted?.let(::earnedDay)?.let { "  ·  $it" } ?: ""), color = ShelfTheme.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(cleanComment(m.CommentText.orEmpty()), color = ShelfTheme.colors.textPrimary, fontSize = 12.5.sp, lineHeight = 16.sp)
                    }
                }
                if (c.failed) MutedNote("Couldn't load more. Try \"Load older\" again.")
            }
        }
    }
}

@Composable
private fun AchFact(text: String, color: Color) = Text(text, color = color, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)

/** The list scrolls so that the achievement you are on stays near the middle: you always see the next ones. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun AchCentred(content: @Composable () -> Unit) {
    val default = androidx.compose.foundation.gestures.LocalBringIntoViewSpec.current
    val spec = remember(default) {
        object : androidx.compose.foundation.gestures.BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float =
                if (size >= containerSize) default.calculateScrollDistance(offset, size, containerSize) else offset - (containerSize - size) / 2f
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(androidx.compose.foundation.gestures.LocalBringIntoViewSpec provides spec, content = content)
}

/** Buttons that work from anywhere on the board: L1 / R1 the filter, L2 / R2 a screenful, X the order, Y the look. Held shoulders keep jumping, the rest take one press. */
internal fun achBoardKeys(e: androidx.compose.ui.input.key.KeyEvent, onFilter: (Int) -> Unit, onJump: (Int) -> Unit, onOrder: () -> Unit, onLook: () -> Unit): Boolean {
    val act: () -> Unit = when (e.key) {
        Key.ButtonL1 -> ({ onFilter(-1) }); Key.ButtonR1 -> ({ onFilter(1) })
        Key.ButtonL2, Key.PageUp -> ({ onJump(-1) }); Key.ButtonR2, Key.PageDown -> ({ onJump(1) })
        Key.ButtonX -> onOrder; Key.ButtonY -> onLook
        else -> return false
    }
    val jump = e.key == Key.ButtonL2 || e.key == Key.ButtonR2 || e.key == Key.PageUp || e.key == Key.PageDown
    if (e.type == KeyEventType.KeyDown && (jump || e.nativeKeyEvent.repeatCount == 0)) act()
    return true
}
