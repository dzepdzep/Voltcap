package com.shelf.launcher.ui

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/*
 * Update 507 (owner review of batch 506, P1): the weakest families of the 73-page review get windows of their own home's
 * make instead of a recoloured rectangle — Game shelf and Case stacks bring the case itself forward out of the home and put it
 * back, Card binder turns its card over, Cube menu turns a real cube face, Console hub opens a console's nameplate, Timeline
 * hangs its entry from the year line, Tile home / Grid lift the tile out of the grid. Shared parts stay shared: the facts
 * (SceneFactsBody), the keys (KeyRow / SceneKey: Play first, wrapped lines reachable with the D-pad, never cut), the
 * reveal (0…1, GameWindow's grow) — the window's motion follows Home › Animations › Popup windows.
 */

/** Pure: where a stage of the reveal [k] runs from [a] to [b] (0…1). */
internal fun sceneStage(k: Float, a: Float, b: Float): Float = ((k - a) / (b - a)).coerceIn(0f, 1f)

/** The shape of the game's case as its home draws it (the console's cover frame / real case size), width / height. */
internal fun sceneCaseAspect(platform: String): Float {
    val cp = LookStyles.casePlatform(platform) ?: platform
    return (MediaCovers.used(cp)?.frontAspect ?: realCaseMm(cp)?.let { it.first / it.second } ?: 0.7f).coerceIn(0.5f, 1.6f)
}

/**
 * The game's own case, exactly as the shelf shows it pulled out (its scan, the console's cover frame, or the cover).
 * Shelf flash work (12 Nov): with the shelf's own waiting rule (waitForCase) - without it the window's copy drew the flat cover
 * until the scan came in, so the case that flew out showed another picture for a moment.
 */
@Composable
internal fun SceneCase(ctx: WinSceneCtx, modifier: Modifier, onArtReady: (() -> Unit)? = null) =
    PulledOutCase(ctx.g, ctx.cover, ctx.state.physicalMedia[ctx.g.stableKey], false, modifier, waitForCase = true, onArtReady = onArtReady)

/**
 * Shelf flash work (12 Nov): the case flight's hand-over. The home's copy of the case is hidden only once the flying copy is
 * placed and its picture drawn - in the same frame - so the first frame of the flight is the case itself, where it was. It
 * was hidden from the reveal's first frame, while the flying copy was not placed yet (one frame) and still loading its scan.
 */
internal object CaseFlightGate {
    /** The flying case is drawn (placed, its picture in) - or there is no case flight. */
    val ready = androidx.compose.runtime.mutableStateOf(true)
    /** The longest the home's copy waits for the flying one's scan; then it flies with the shelf's plain case. */
    // (Phase 4, 12 Nov: 250 -> 150. A scan the shelf has drawn is complete in the window's first frame (ShownScans), so the
    // wait only covers a scan neither has yet - where the shelf shows the same plain case the flight starts with.)
    const val MAX_WAIT_MS = 150L
    /** The window whose flight holds the gate (Phase 4: a window that is going away never releases another one's). */
    private var owner: Any? = null
    /** [token]'s case flight starts: the home's copy stays until its flying copy is drawn. */
    fun hold(token: Any) { owner = token; ready.value = false }
    /** [token]'s flying copy is drawn, its wait ran out, or it went away: released - only if it still holds the gate. */
    fun release(token: Any) { if (owner === token) { owner = null; ready.value = true } }
    /** The flying copy on screen is drawn (it belongs to the window holding the gate). */
    fun drawn() { owner = null; ready.value = true }
}

/**
 * How hidden the home's copy of the case is: hidden for the whole flight (as update 507's caseHomeHidden) once the flying copy
 * is [ready], else not at all. Pure.
 */
internal fun caseHomeHiddenGated(grow: Float, ready: Boolean): Float = if (ready && grow > 0.001f) 1f else 0f

/**
 * The case flying out of the home into its place in the window — from the very picture it was on the home ([LocalSceneOrigin],
 * GameWindow's caseFlight), at that size, with a small lift toward you on the way — and back the same way on closing (the home's
 * own copy is hidden meanwhile: MediaInspect). [turnFrom]: it starts turned that far (a case pulled out of a wall of spines turns
 * to face you). Without an origin (from the other screen, Instant), it simply settles in place.
 */
@Composable
internal fun SceneFlyingCase(ctx: WinSceneCtx, modifier: Modifier, turnFrom: Float = 0f, until: Float = 0.86f) {
    val origin = LocalSceneOrigin.current
    var to by remember { mutableStateOf<Rect?>(null) }
    // (Shelf flash work: the flight starts once this copy is placed and its picture drawn - CaseFlightGate.)
    // (GameWindow's reveal waits for the hand-over too, so the flight always starts where the case was.)
    var artReady by remember { mutableStateOf(false) }
    val gated = !CaseFlightGate.ready.value
    LaunchedEffect(to != null, artReady) {
        if (to != null && artReady && !CaseFlightGate.ready.value) CaseFlightGate.drawn()
    }
    Box(modifier.onGloballyPositioned { to = it.boundsInWindow() }.graphicsLayer {
        // (Update 508, owner on the GT78: "arrives in about 0.1 s" — the reveal's own easing already slows its end, a second
        // ease-out on a short stage put the whole trip in its first frames. The trip now spans most of a longer reveal on the
        // reveal's own curve, and the case comes toward you on the way: a little larger mid-flight, lifted, its shadow longest.)
        val k = caseFlightCurve(sceneStage(ctx.reveal(), 0f, until))
        val t = to
        // (Not drawn until the hand-over: the home's copy is still showing.)
        if (gated) { alpha = 0f; return@graphicsLayer }
        if (origin != null && origin.top != Float.MAX_VALUE && t != null && t.height > 0f) {
            val s0 = (origin.height / t.height).coerceIn(0.05f, 3f)
            val arc = kotlin.math.sin(k * Math.PI).toFloat()
            // (Device frames, GT78: from the shelf to its place in the window is a short way — a little left, a little smaller —
            // so moving alone read as "it barely moves". It comes forward on the way: up to a fifth larger, lifted off the
            // shelf, its shadow longest, then settles.)
            val s = (s0 + (1f - s0) * k) * (1f + CASE_FORWARD * arc)
            scaleX = s; scaleY = s
            translationX = (origin.center.x - t.center.x) * (1f - k)
            translationY = (origin.center.y - t.center.y) * (1f - k) - arc * t.height * 0.16f
            rotationY = turnFrom * (1f - k)
            cameraDistance = 14f * density
            // (D285: turned text drawn flat.)
            flatTextFor3d()
            shadowElevation = 6.dp.toPx() + 24.dp.toPx() * arc
        } else {
            val s = 0.9f + 0.1f * k
            scaleX = s; scaleY = s; alpha = k
            shadowElevation = 6.dp.toPx() * k
        }
    }) { SceneCase(ctx, Modifier.fillMaxSize(), onArtReady = { artReady = true }) }
}

/**
 * Update 508: the case's trip along the reveal. The reveal itself already eases in and out (FastOutSlowIn), so the trip
 * follows it as it is — a second ease on top either crammed the trip into its first frames (507's ease-out) or held the case
 * still for its first ~150 ms (an ease-in-out tried first, measured on the GT78). Pure.
 */
internal fun caseFlightCurve(k: Float): Float = k.coerceIn(0f, 1f)

/** Update 508: how much larger the case is at the middle of its trip (it comes toward you). */
internal const val CASE_FORWARD = 0.2f

/** 682y (pure, estimate): whether the console's longest word fits [roomDp] at the plate's smallest readable size (~6.5 dp a letter). */
internal fun noArtNameFits(console: String, roomDp: Float): Boolean =
    (console.split(' ').maxOfOrNull { it.length } ?: 0) * 6.5f <= roomDp

/** 819: the Android app this window is for (null: a console's game). */
internal val WinSceneCtx.appPackage: String? get() = g.appPackage

/** 819: the Android app this entry is (null: a console's game). */
internal val com.shelf.launcher.data.Game.appPackage: String? get() = packageName?.takeIf { sourceType == com.shelf.launcher.data.SourceType.APP }

/**
 * 819 (owner, 23 Dec, DroidDeck in the Grid window: "this Android icon showing for all"): a window's picture room for an app without art
 * is the app's own icon on its colours, as its home tile - every window printed the same "A / Android" plate, or stood empty.
 * [iconX]: where it stands across a wide room (its middle; a banner with words at its left keeps the icon at the right).
 */
@Composable
internal fun WinAppArt(pkg: String, modifier: Modifier, iconX: Float = 0.5f) {
    if (ArtFallback.automatic()) AppArtScene(pkg, modifier, iconX = iconX) else AppIconArt(pkg, wide = false, modifier = modifier)
}

/** 819: a window's big picture where the game has none: an app's icon, else the console's own plate (Missing art: Classic keeps the black). */
@Composable
internal fun WinNoPicture(g: com.shelf.launcher.data.Game, modifier: Modifier) {
    val app = g.appPackage
    if (app != null) WinAppArt(app, modifier) else if (ArtFallback.automatic()) HeroArtlessBackdrop(g, modifier, logo = true)
}

/** No picture: a purposeful plate — the console's initials big, the console's name under them — never an empty black box. */
@Composable
internal fun SceneNoArt(ctx: WinSceneCtx, modifier: Modifier, ink: Color = Color.White, consoleNamedBeside: Boolean = false) {
    val app = ctx.appPackage
    if (app != null) { WinAppArt(app, modifier); return }
    // (829: the console itself; its name under it where nothing beside the plate says it)
    if (ArtFallback.automatic()) { NoArtCover(ctx.g.platform, ctx.g.hue, ctx.console.takeIf { !consoleNamedBeside }, modifier, lane = null, optional = true); return }
    Box(modifier.background(placeholderBrush(ctx.g.hue)), contentAlignment = Alignment.Center) {
        BoxWithConstraints(Modifier.padding(6.dp), contentAlignment = Alignment.Center) {
        val room = constraints.maxWidth
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // (795b, D420 - RP Classic Cube x1.3: in a 92 px plate the 22 sp initials wrapped 'PS / 2' and ran out of it - one line,
            // fitted to the plate, never split.)
            FitText(studioInitials(ctx.console), ink, maxSize = 22.sp, minSize = 9.sp, maxLines = 1, fontWeight = FontWeight.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, style = androidx.compose.ui.text.TextStyle(letterSpacing = 1.sp),
                lineHeightRatio = 1.1f, extraLine = false, stillWhenCut = true, modifier = Modifier.weight(1f, fill = false))
            // (Batch 523, Inspect test: "Super Nintendo Entertainme" - a word wider than the plate was cut; whole words now, the size
            // stepping down until the longest one fits.)
            // (684a, H16 survey: Timeline's compact plate is 52 dp inside - "PlayStation" at the readable minimum broke as
            // "PlayStati / on 2". Where the window names the console beside the plate, a caption whose longest word cannot fit
            // whole is left out: the initials stay, the full name is right beside it - never a word broken, never cut.)
            val measurer = rememberTextMeasurer(cacheSize = 4)
            val style = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            val longest = remember(ctx.console, room, style) {
                val word = ctx.console.split(' ', '\n').maxByOrNull { it.length } ?: ""
                if (word.isEmpty()) 0 else measurer.measure(word, style, softWrap = false, maxLines = 1).size.width
            }
            // (822, D546, Cube 4:3 x1.3: "Entertainmen / t System" - the estimate below knows no text size. Measured at the smallest one too.)
            val least = remember(ctx.console, style) {
                ctx.console.split(' ', '\n').maxOfOrNull { measurer.measure(it, style.copy(fontSize = fitMin(10.sp)), softWrap = false, maxLines = 1).size.width } ?: 0
            }
            // (merge of 682y and 684a: and never where even the readable minimum can't hold the longest word - the Icon bar's
            // 60 dp plate with "Super Nintendo Entertainment System" - the initials stand alone there)
            if (least <= room && noArtCaptionShown(consoleNamedBeside, longest, room) && noArtNameFits(ctx.console, with(androidx.compose.ui.platform.LocalDensity.current) { room.toDp().value }))
                WholeWordsText(ctx.console, color = ink.copy(alpha = 0.75f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, lineHeight = 12.sp, textAlign = TextAlign.Center)
        }
        }
    }
}

/** 684a: the no-art plate's console caption is shown unless the window names the console beside the plate and the caption's
 *  longest word (at its readable size, [longestPx]) is wider than the plate's room ([roomPx]). Pure. */
internal fun noArtCaptionShown(consoleNamedBeside: Boolean, longestPx: Int, roomPx: Int): Boolean =
    !consoleNamedBeside || roomPx == androidx.compose.ui.unit.Constraints.Infinity || longestPx <= roomPx

/** The game's picture filling its room (Smart Fill, Batch 523: a light crop, else whole over its soft copy — never bars), or [SceneNoArt]. */
@Composable
private fun SceneArt(ctx: WinSceneCtx, url: String?, modifier: Modifier, well: Color, consoleNamedBeside: Boolean = false) {
    SmartArt(url, ctx.name, modifier, well = well, noArt = { m -> SceneNoArt(ctx, m, consoleNamedBeside = consoleNamedBeside) })
}

/** 819: the cover in a window's picture room; none, or one that doesn't load: [SceneNoArt] - these rooms stood empty. */
@Composable
internal fun WinCover(ctx: WinSceneCtx, modifier: Modifier, noArt: @Composable (Modifier) -> Unit = { m -> SceneNoArt(ctx, m, consoleNamedBeside = true) }) {
    if (ctx.cover != null) SmartArt(ctx.cover, ctx.name, modifier, request = rememberCoverRequest(ctx.cover), noArt = noArt) else noArt(modifier)
}

/**
 * 869: a window's picture frame takes the cover's own shape, as the home screens' tiles do (866) - a square cover stood in a tall frame between
 * two dull bars, a tall one in a square frame. At the top beside the words that start there, else [up] / [across] the middle. The frame's place
 * in the window stays as it is: nothing moves when the cover comes in late. (872: whatever "Whole covers" says, it stands alone here.)
 */
internal fun Modifier.winCoverShape(ctx: WinSceneCtx, up: Float = 0f, across: Float = 0f): Modifier = coverShape(wholeShape(ctx.cover, alone = true), up = up, across = across)

private fun inkOn(c: Color) = com.shelf.launcher.ui.theme.inkOnFill(c, Color(0xFF15171C))

// ───────────────────────────── Game shelf: the case comes off the shelf ─────────────────────────────

/** Update 507: Game shelf / Case stacks lay the window out round the case: (case width dp, window width dp). Pure. */
internal fun caseWindowGeometry(maxW: Float, maxH: Float, aspect: Float, bigText: Boolean = false): Pair<Float, Float> {
    val compact = maxH < 380f || maxW < 560f
    // (529r, owner P0 - ×1.3: with large text on a compact window the case stands a little smaller (52 % of the height, the
    // same on every page - it never jumps), so the card beside it has the width its words need.)
    val caseH = minOf(maxH * (if (compact && bigText) 0.52f else if (compact) 0.6f else 0.7f), 340f)
    val caseW = minOf(caseH * aspect, maxW * 0.3f).coerceAtLeast(64f)
    return caseW to minOf(maxW, 900f)
}

@Composable
internal fun GameShelfWindow(ctx: WinSceneCtx) {
    val a = ctx.accent; val cream = Color(0xFFF1E6D3); val label = Color(0xFFC9A57A)
    val aspect = sceneCaseAspect(ctx.g.platform)
    val (caseWv, totalWv) = caseWindowGeometry(ctx.maxW.value, ctx.maxH.value, aspect, bigPageText())
    val caseW = caseWv.dp
    Row(Modifier.width(totalWv.dp).heightIn(max = ctx.maxH), verticalAlignment = Alignment.CenterVertically) {
        // The case, taken off the shelf, standing on a ledge of the same wood. (Beside an inspected piece — Inspect — the piece
        // is the case: the card alone.)
        if (!ctx.inspecting) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SceneFlyingCase(ctx, Modifier.width(caseW).height(caseW / aspect))
            Box(Modifier.width(caseW + 26.dp).height(9.dp).graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.3f, 0.7f) }
                .clip(RoundedCornerShape(2.dp)).background(Brush.verticalGradient(listOf(Color(0xFF8A6544), Color(0xFF4A3524)))))
            Box(Modifier.width(caseW + 16.dp).height(6.dp).graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.3f, 0.7f) }
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent))))
        }
        if (!ctx.inspecting) Spacer(Modifier.width(18.dp))
        // The shelf's own card, sliding out from behind the case once it is off the shelf.
        Column(Modifier.weight(1f).heightIn(max = ctx.maxH).graphicsLayer {
            val e = sceneEase(sceneStage(ctx.reveal(), 0.32f, 1f))
            translationX = (1f - e) * -44.dp.toPx(); alpha = e
            shape = RoundedCornerShape(6.dp); clip = true
            shadowElevation = 14.dp.toPx() * e
        }.background(Brush.verticalGradient(listOf(Color(0xFF34281D), Color(0xFF1C1610)))).drawBehind {
            // The wood's grain: long faint lines, a little wavy.
            val step = 9.dp.toPx(); var y = 14.dp.toPx(); var i = 0
            while (y < size.height) {
                val p = Path().apply {
                    moveTo(0f, y)
                    var x = 0f
                    while (x < size.width) { x += size.width / 6f; lineTo(x, y + kotlin.math.sin((x / size.width + i * 0.37f) * 6.28f).toFloat() * 1.6f) }
                }
                drawPath(p, Color(0xFF5A4330).copy(alpha = if (i % 3 == 0) 0.32f else 0.16f), style = androidx.compose.ui.graphics.drawscope.Stroke(1f))
                y += step; i++
            }
        }.border(1.dp, Color(0xFF6B5039).copy(alpha = 0.7f), RoundedCornerShape(6.dp))) {
            // The shelf's lip.
            Box(Modifier.fillMaxWidth().height(6.dp).background(Brush.verticalGradient(listOf(Color(0xFF7A5A3E), Color(0xFF3E2E21)))))
            // (529k: Details / Achievements / Options are further cards of this shelf - ShelfFamilyPages.)
            val shelfKey: @Composable (WinAction) -> Unit = { k ->
                SceneKey(k, Color(0xFF3A2D21), a, cream, inkOn(a), Color(0xFF5A4532), a, RoundedCornerShape(4.dp), size = 12.sp)
            }
            ShelfFamilyPages(ctx, Modifier.padding(start = 14.dp, end = 14.dp, top = if (bigPageText()) 8.dp else 10.dp, bottom = if (bigPageText()) 10.dp else 14.dp), Color(0xFFE6C891), cream,
                Color.Black.copy(alpha = 0.22f), { k ->
                    // (529o: the pages' keys as full-width bars of the shelf's own wood - PageBars.)
                    SceneKey(k, Color(0xFF3A2D21), a, cream, inkOn(a), Color(0xFF5A4532), a, RoundedCornerShape(4.dp), size = 12.sp, lineHeight = 15.sp, wide = true)
                },
                // (529r, owner P0: with large text the pages take the shelf's whole height - lip 6 + padding 10 / 14 - not 86 % of it.)
                pageHeight = if (bigPageText()) (ctx.maxH - 24.dp).coerceAtLeast(200.dp) else shelfPageHeight(ctx.maxH)) { live, keys ->
                // The console on the shelf's brass label holder.
                Text(ctx.headConsole.uppercase(), color = Color(0xFF2A1E12), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp,
                    modifier = Modifier.clip(RoundedCornerShape(2.dp)).background(Brush.verticalGradient(listOf(Color(0xFFE6C891), Color(0xFFB08A50))))
                        .padding(horizontal = 8.dp, vertical = 2.dp))
                Spacer(Modifier.height(6.dp))
                StableFullText(ctx.name, color = cream, fontSize = 21.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f, fill = false)) { SceneFactsBody(ctx, label, cream, null, omit = setOf("Console")) }
                Spacer(Modifier.height(8.dp))
                KeyRow(keys, 6.dp) { k -> shelfKey(k) }
            }
        }
    }
}

// ───────────────────────────── Case stacks: the case comes out of its stack ─────────────────────────────

@Composable
internal fun CaseStackWindow(ctx: WinSceneCtx) {
    val a = ctx.accent; val ink = Color(0xFFEDEAF3); val muted = Color(0xFFA9A2B8)
    val aspect = sceneCaseAspect(ctx.g.platform)
    val (caseWv, totalWv) = caseWindowGeometry(ctx.maxW.value, ctx.maxH.value, aspect, bigPageText())
    val caseW = caseWv.dp
    val stackShape = RoundedCornerShape(16.dp)
    Row(Modifier.width(totalWv.dp).heightIn(max = ctx.maxH), verticalAlignment = Alignment.CenterVertically) {
        // Out of the wall of spines: it slides out spine-first and turns to show its front, over its own glow on the floor.
        if (!ctx.inspecting) Box(contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.width(caseW * 1.3f).height(18.dp).offset(y = 10.dp).graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.35f, 0.8f) }
                .background(Brush.radialGradient(listOf(a.copy(alpha = 0.45f), Color.Transparent))))
            SceneFlyingCase(ctx, Modifier.width(caseW).height(caseW / aspect), turnFrom = 68f)
        }
        if (!ctx.inspecting) Spacer(Modifier.width(20.dp))
        Column(Modifier.weight(1f).heightIn(max = ctx.maxH).graphicsLayer {
            val e = sceneEase(sceneStage(ctx.reveal(), 0.3f, 1f))
            translationY = (1f - e) * 26.dp.toPx(); alpha = e
            shape = RoundedCornerShape(16.dp); clip = true
        }.background(Brush.verticalGradient(listOf(Color(0xFF2C2438), Color(0xFF1A1522))))
            // The case's spine down the card's edge, in the stack's lit colour.
            .drawBehind { drawRect(Brush.verticalGradient(listOf(a, a.copy(alpha = 0.25f))), size = androidx.compose.ui.geometry.Size(5.dp.toPx(), size.height)) }
            .border(1.dp, Color.White.copy(alpha = 0.08f), stackShape).padding(start = 20.dp, end = 16.dp, top = if (bigPageText()) 10.dp else 14.dp, bottom = if (bigPageText()) 10.dp else 14.dp)) {
            // (529k: Details / Achievements / Options are further cards of the stack - ShelfFamilyPages.)
            val stackKey: @Composable (WinAction) -> Unit = { k ->
                SceneKey(k, Color.White.copy(alpha = 0.06f), a, ink, inkOn(a), Color.White.copy(alpha = 0.14f), a, RoundedCornerShape(50), size = 12.sp)
            }
            ShelfFamilyPages(ctx, Modifier, a, ink, Color.White.copy(alpha = 0.05f), { k ->
                SceneKey(k, Color.White.copy(alpha = 0.06f), a, ink, inkOn(a), Color.White.copy(alpha = 0.14f), a, RoundedCornerShape(50), size = 12.sp, lineHeight = 15.sp, wide = true)
            }, pageHeight = if (bigPageText()) (ctx.maxH - 20.dp).coerceAtLeast(200.dp) else shelfPageHeight(ctx.maxH)) { live, keys -> // (529r: the card's whole height)
                Text(listOfNotNull(ctx.headConsole, ctx.headYear).joinToString("  ·  ").uppercase(), color = a, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(2.dp))
                StableFullText(ctx.name, color = ink, fontSize = 21.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                Spacer(Modifier.height(8.dp))
                Column(Modifier.weight(1f, fill = false)) { SceneFactsBody(ctx, muted, ink, null, omit = setOf("Console", "Year")) }
                Spacer(Modifier.height(8.dp))
                KeyRow(keys, 6.dp) { k -> stackKey(k) }
            }
        }
    }
}

// ───────────────────────────── Tile home / Grid: the tile lifted out of the grid ─────────────────────────────

/**
 * Batch 523: the lifted tile's (width, height) dp for a [tile] dp square and the picture's shape [art] (w / h, null =
 * unknown: the square): a portrait picture makes a tile 0.86 as wide and as tall as its shape asks, up to [maxH] and 1.5
 * tiles; a wide one a lower tile, never under 0.62 tiles. Pure.
 */
internal fun tileLiftSize(tile: Float, art: Float?, maxH: Float): Pair<Float, Float> {
    if (art == null || !art.isFinite() || art <= 0f) return tile to tile
    val a = art.coerceIn(0.55f, 2.2f)
    val w = if (a < 0.95f) tile * 0.86f else tile
    val h = (w / a).coerceIn(tile * 0.62f, minOf(tile * 1.5f, maxOf(maxH, tile)))
    return w to h
}

/** Update 508: Tile home's type size — a size up on a small screen (GT78 960×640), as before on a large one. Pure. */
internal fun tileLiftType(compact: Boolean): Float = if (compact) 1.18f else 1f

/** 891 (D892): the lit key of Tiles' and Grid's window. Play is filled with the accent all the time, so another key in it looked chosen along with Play: it is
 * in the window's ink (white on a dark card), as in the Voltcap row's window. */
private fun tileLit(k: WinAction, a: Color, ink: Color): Color = if (k.primary) a else ink.copy(alpha = 1f)

@Composable
internal fun TileLiftCard(ctx: WinSceneCtx) {
    val a = ctx.accent
    // The home's own ground (the theme's surface), not a white card pasted on a dark grid.
    val surface = themeDark(com.shelf.launcher.ui.theme.ShelfTheme.colors.surfaceRaised.copy(alpha = 1f), 0.35f)
    val ink = com.shelf.launcher.ui.theme.textOn(surface, Color.White)
    val words = remember(a, surface) { com.shelf.launcher.ui.theme.legibleArtAccent(a, surface, surface, 4f) } // (885, D871: a pale game colour on a light card)
    val muted = ink.copy(alpha = 0.6f)
    val w = minOf(ctx.maxW, 700.dp)
    val compact = ctx.maxH < 400.dp || ctx.maxW < 560.dp
    // (Update 508, owner on the GT78: "text and action labels are too small". On a small screen the tile gives up some width
    // to the writing, and the writing — title, console, facts, keys — is set a size up; the window itself does not grow.)
    val tile = minOf(w * (if (compact) 0.24f else 0.34f), ctx.maxH * (if (compact) 0.42f else 0.55f), 230.dp)
    val type = tileLiftType(compact)
    val lift = 14.dp
    // (Batch 523, owner — WWE SmackDown: a portrait cover sat between grey bars in the square tile, with empty card under
    // it. The lifted tile takes the picture's own shape: a portrait cover makes a taller, slightly narrower tile that runs
    // down the card's side; a wide picture a lower one. The card is never shorter than the tile beside it.)
    // (831: the shape the card opened with, for as long as it is open. A picture that came in later turned the square tile into a tall
    // one and the keys beside it moved and grew under the thumb; until it is known the tile has the console's own case shape.)
    val art = remember(ctx.g.stableKey) { CoverAspects.rawOf(ctx.cover ?: ctx.wide) ?: sceneCaseAspect(ctx.g.platform) }
    val (tileW, tileH) = tileLiftSize(tile.value, art, ctx.maxH.value * (if (compact) 0.66f else 0.72f))
        .let { it.first.dp to it.second.dp }
    val anim = rememberAnimationsEnabled()
    // (Popup motion work: the page change's direction, for the tile turn - forward turns right to left, back left to right.)
    val lastPage = remember { arrayOf(ctx.page) }
    val turnDir = remember { intArrayOf(1) }
    if (lastPage[0] != ctx.page) { turnDir[0] = pageDirection(TILE_TABS, lastPage[0], ctx.page); lastPage[0] = ctx.page }
    Box(Modifier.width(w).heightIn(max = ctx.maxH).onPreviewKeyEvent { e ->
        // (Popup motion work: L1 / R1 walk Info, Details, Achievements, Options - as their keys open them.)
        if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        val step = when (e.key) { Key.ButtonL1 -> -1; Key.ButtonR1 -> 1; else -> return@onPreviewKeyEvent false }
        val to = pageStep(TILE_TABS.filter { it in ctx.pages }, ctx.page, step)
        if (to != ctx.page) ctx.open(to)
        true
    }) {
        // The card behind: it unrolls downward from the tile's row.
        Row(Modifier.padding(top = lift).fillMaxWidth().heightIn(min = tileH - lift + 14.dp).graphicsLayer {
            val e = sceneEase(sceneStage(ctx.reveal(), 0.25f, 1f))
            scaleY = 0.2f + 0.8f * e; transformOrigin = TransformOrigin(0.5f, 0f); alpha = e
            shape = RoundedCornerShape(18.dp); clip = true
            shadowElevation = 12.dp.toPx() * e
        }.background(surface).drawBehind {
            // The grid it came from: a row of faint tiles along the card's top edge, above its writing. (819, RP Nova: three rows of
            // them stood in the corner, under the name's end and "Last played".)
            val c = 7.dp.toPx(); val gap = 3.dp.toPx()
            for (q in 0 until 6) {
                val x = size.width - 14.dp.toPx() - (q + 1) * (c + gap)
                drawRoundRect(a.copy(alpha = 0.16f + 0.06f * (q % 2)), Offset(x, gap), androidx.compose.ui.geometry.Size(c, c), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
            }
        }.border(1.dp, ink.copy(alpha = 0.1f), RoundedCornerShape(18.dp)).padding(start = tileW + 28.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)) {
            // Popup motion work (Tiles, owner-approved direction): the card's writing turns over like a tile for each page - the
            // old side turns away, the new one turns in, right to left going forward, left to right going back - while the lifted
            // tile and the card stay. Details / Achievements / Options are the card's own pages (no other design).
            val tileKeys = rememberPageKeys(ctx)
            androidx.compose.animation.AnimatedContent(
                targetState = ctx.page,
                transitionSpec = {
                    if (!anim) androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                    else androidx.compose.animation.fadeIn(tween(1, delayMillis = NATIVE_PAGE_MS / 2)) togetherWith
                        androidx.compose.animation.fadeOut(tween(1, delayMillis = NATIVE_PAGE_MS / 2))
                },
                contentKey = { it },
                modifier = Modifier.weight(1f),
                label = "tilePage"
            ) { p ->
                val live = p == ctx.page
                val turn by transition.animateFloat(
                    transitionSpec = { if (!anim) snap() else tween(NATIVE_PAGE_MS / 2, delayMillis = if (targetState == androidx.compose.animation.EnterExitState.Visible) NATIVE_PAGE_MS / 2 else 0) },
                    label = "tileTurn"
                ) { st ->
                    when (st) {
                        androidx.compose.animation.EnterExitState.PreEnter -> -90f * turnDir[0]
                        androidx.compose.animation.EnterExitState.Visible -> 0f
                        androidx.compose.animation.EnterExitState.PostExit -> 90f * turnDir[0]
                    }
                }
                Column(Modifier.graphicsLayer {
                    rotationY = turn; cameraDistance = 12f * density
                    alpha = if (kotlin.math.abs(turn) >= 89.5f) 0f else 1f
                    flatTextFor3d()
                }) {
                    // (529m: the side that is turning away draws its own page and keys - LocalShownPage, rememberPageKeys.)
                    androidx.compose.runtime.CompositionLocalProvider(LocalShownPage provides p) {
                    if (p == WinPage.MAIN) {
                        StableFullText(ctx.name, color = ink, fontSize = (20f * type).sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                        Text(ctx.headConsole, color = words, fontSize = (12f * type).sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Column(Modifier.weight(1f, fill = false)) { SceneFactsBody(ctx, muted, ink, upperLabels = false, omit = setOf("Console"), scale = type) }
                        Spacer(Modifier.height(10.dp))
                        KeyRow(tileKeys(p, live), 6.dp) { k ->
                            SceneKeyStyled(k, if (k.primary) a else ink.copy(alpha = 0.08f), tileLit(k, a, ink), if (k.primary) inkOn(a) else ink, inkOn(tileLit(k, a, ink)),
                                ink.copy(alpha = 0.16f), a, RoundedCornerShape(50), size = (12f * type).sp, pad = if (compact) 11.dp else 10.dp, height = 36.dp)
                        }
                    } else TileLiftPage(ctx, p, live, ink, muted, a, type, compact,
                        // (529r, owner P0: with large text the page side takes more of the window - 92 % - for its list)
                        (ctx.maxH * (if (bigPageText()) 0.98f else 0.86f) - lift).coerceAtLeast(tileH), tileKeys(p, live))
                    }
                }
            }
        }
        // The tile itself, lifted above the card's edge, its focus ring on: it pops forward first, then the card unrolls under it.
        Box(Modifier.padding(start = 14.dp).size(tileW, tileH).graphicsLayer {
            val k = sceneStage(ctx.reveal(), 0f, 0.55f)
            val pop = if (ctx.closing()) 0f else 0.06f * kotlin.math.sin(k * Math.PI.toFloat())
            val s = 0.7f + 0.3f * sceneEase(k) + pop
            scaleX = s; scaleY = s; alpha = (k * 3f).coerceIn(0f, 1f)
            shape = RoundedCornerShape(14.dp); clip = true
            shadowElevation = 16.dp.toPx() * k
        }.border(3.dp, a, RoundedCornerShape(14.dp)).padding(3.dp).clip(RoundedCornerShape(11.dp))) {
            SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize(), lerp(surface, Color.Black, 0.3f))
        }
    }
}

/** Tiles' pages in key order (Info, Details, Achievements, Options). */
internal val TILE_TABS = listOf(WinPage.MAIN, WinPage.DETAILS, WinPage.TROPHIES, WinPage.OPTIONS)

/**
 * Tiles' Details / Achievements / Options (popup motion work): the card's other side - the page's name over the game's, the page
 * in a soft tile of the card's ground, the page's keys as the card's round keys. Taller than Info so the page has room.
 */
@Composable
private fun TileLiftPage(ctx: WinSceneCtx, p: WinPage, live: Boolean, ink: Color, muted: Color, a: Color, type: Float, compact: Boolean, height: Dp,
    keys: List<WinAction> = sceneKeys(ctx).map { if (live) it else it.inert() }) {
    Column(Modifier.height(height)) {
        // (529r, owner P0 - ×1.3: with large text the page's name and the game's share one heading, as on the shelf cards.)
        val big = bigPageText()
        if (big) PageHeading(winPageTitle(p), ctx.name, a, ink, pageSize = (13f * type).sp, nameSize = (17f * type).sp, caps = false, oneLine = ctx.pageTight())
        else {
            Text(winPageTitle(p), color = com.shelf.launcher.ui.theme.legibleArtAccent(a, themeDark(com.shelf.launcher.ui.theme.ShelfTheme.colors.surfaceRaised.copy(alpha = 1f), 0.35f), themeDark(com.shelf.launcher.ui.theme.ShelfTheme.colors.surfaceRaised.copy(alpha = 1f), 0.35f), 4f), fontSize = (13f * type).sp, fontWeight = FontWeight.Bold)
            StableFullText(ctx.name, color = ink, fontSize = (17f * type).sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false)
        }
        Spacer(Modifier.height(if (big) 4.dp else 8.dp))
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ink.copy(alpha = 0.05f)).padding(if (big) 6.dp else 8.dp)) {
            // (682ad, P2 batch 6: the card's other side in the home's own tiles - WinPagesTile.kt; the shared rows are gone.)
            OwnPageRoom(ctx, p) { TilePage(ctx, p, live, ink, muted, a, Modifier.fillMaxSize()) }
        }
        Spacer(Modifier.height(if (big) 8.dp else 10.dp))
        // (682ab: Play keeps the first half of the row on every page)
        KeyRow(keys, 6.dp, slots = PAGE_SLOTS) { k ->
            SceneKeyStyled(k, if (k.primary) a else ink.copy(alpha = 0.08f), tileLit(k, a, ink), if (k.primary) inkOn(a) else ink, inkOn(tileLit(k, a, ink)),
                ink.copy(alpha = 0.16f), a, RoundedCornerShape(50), size = (12f * type).sp, pad = if (compact) 11.dp else 10.dp, height = if (big) 32.dp else 36.dp)
        }
    }
}

// ───────────────────────────── Card binder: the card turns over ─────────────────────────────

/** Update 508: the card front's bottom line — the console, and the year when it is known (no stray dash). Pure. */
/** 685a (pure): the binder card's front is out of sight - turned edge-on (first half of the turn done) or not yet shown. */
internal fun cardFrontAway(reveal: Float): Boolean = sceneStage(reveal, 0f, 0.5f) >= 0.999f || reveal < 0.02f

internal fun cardFrontLine(console: String, year: String?): String = console.uppercase() + (year?.takeIf { it.isNotBlank() }?.let { "  ·  $it" } ?: "")

@Composable
internal fun CardTurnOver(ctx: WinSceneCtx) {
    val h = minOf(ctx.maxH, 520.dp)
    val short = h < 420.dp
    val w = minOf(ctx.maxW, if (short) 620.dp else 560.dp)
    val pal = rememberCardPalette(ctx.cover, if (ctx.total > 0) ctx.earned to ctx.total else null, ctx.g)
    val face = Color(0xFFF7F3EA); val ink = Color(0xFF1E1A14)
    val cardShape = RoundedCornerShape(14.dp)
    // (529t, owner P3: with a pickup the binder's own card comes out of its pocket and turns (PickupOverlay); this front isn't
    // drawn then, and the back turns in from edge-on once the card is here - flipBackTurn.)
    val pickedUp = LocalSceneOrigin.current != null
    // (685a, H16 parent-clip guard: once the front had turned edge-on it was drawn at alpha 0 but stayed laid out, its texts
    // still in the tree - name, console and trophies twice, "hidden by a parent" in QA dumps. Out of sight, it is not composed:
    // frontAway changes only when the turn crosses its ends (open: in at 2 %, out at half; close: back in at half, edge-on),
    // never per frame.)
    val frontAway by remember(ctx.reveal) { androidx.compose.runtime.derivedStateOf { cardFrontAway(ctx.reveal()) } }
    Box(Modifier.width(w).heightIn(max = h).pickupFlipTarget(pickedUp), contentAlignment = Alignment.Center) {
        // The front, as it sits in the binder, turning away (first half of the turn)…
        if (!pickedUp && !frontAway) Box(Modifier.matchParentSize().graphicsLayer {
            val k = sceneStage(ctx.reveal(), 0f, 0.5f)
            rotationY = k * 90f
            cameraDistance = 14f * density
            flatTextFor3d()
            alpha = if (cardFrontAway(ctx.reveal())) 0f else 1f
            shape = cardShape; clip = true
        }.background(pal.frame).padding(7.dp).clip(RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            // (Update 508, owner: "the front face shows almost only the cover". The binder card's front as a collectable card
            // is printed: its name bar, the picture whole in its window, and its line of console, year and trophies.)
            Column(Modifier.fillMaxSize().background(face)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StableFullText(ctx.name, color = ink, fontSize = 15.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), reserve = false)
                    Box(Modifier.size(10.dp).clip(CircleShape).background(pal.star))
                }
                Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp).border(3.dp, pal.frame, RoundedCornerShape(4.dp)).padding(3.dp)) {
                    SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize(), Color(0xFF26221C))
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(cardFrontLine(ctx.headConsole, ctx.year.known()), color = ink.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp, modifier = Modifier.weight(1f))
                    if (ctx.total > 0) Text("★ ${ctx.earned}/${ctx.total}", color = Color(0xFFB0302A), fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        // …and its back, turning in (second half): the stats side of the card.
        Column(Modifier.fillMaxWidth().heightIn(max = h).graphicsLayer {
            val k = if (pickedUp) 1f - flipBackTurn(ctx.reveal()) else sceneStage(ctx.reveal(), 0.5f, 1f)
            rotationY = if (pickedUp) -90f * flipBackTurn(ctx.reveal()) else (1f - sceneEase(k)) * -90f
            cameraDistance = 14f * density
            alpha = if (pickedUp) 1f else if (k <= 0.001f) 0f else 1f
            shape = cardShape; clip = true
            shadowElevation = 16.dp.toPx() * k
            flatTextFor3d()
        }.background(pal.frame).padding(7.dp).clip(RoundedCornerShape(10.dp)).background(face).padding(10.dp)) {
            // The card's title bar.
            Row(verticalAlignment = Alignment.CenterVertically) {
                StableFullText(ctx.name, color = ink, fontSize = 18.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), reserve = false)
                if (ctx.total > 0) Text("${ctx.earned}/${ctx.total}", modifier = Modifier.padding(start = 8.dp), color = Color(0xFFB0302A), fontSize = 13.sp, fontWeight = FontWeight.Black)
            }
            Box(Modifier.padding(vertical = 5.dp).fillMaxWidth().height(2.dp).background(pal.frame))
            // (682w, P2 batch 3: the card's text box shows its other sections - CARD TEXT, MOVES, RULES - WinPagesCard.kt; the
            // picture window steps back to a small one beside them.)
            val onPage = ctx.page != WinPage.MAIN
            Row(Modifier.weight(1f, fill = onPage)) {
                // The picture window: the cover whole, at its own shape (no strip).
                Box(Modifier.widthIn(max = minOf(w * (if (onPage) 0.16f else if (short) 0.24f else 0.3f), 150.dp)).aspectRatio(0.72f).winCoverShape(ctx).border(3.dp, pal.frame, RoundedCornerShape(4.dp)).padding(3.dp)) {
                    SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize(), Color(0xFF26221C))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(ctx.headConsole.uppercase() + (if (onPage) "  ·  " + cardSection(ctx.page) else ctx.year.known()?.let { "  ·  $it" } ?: ""), color = ink.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    if (!onPage) SceneFactsBody(ctx, ink.copy(alpha = 0.55f), ink, omit = setOf("Console", "Year"))
                    else NativePages(ctx, Modifier.weight(1f).fillMaxWidth(), label = "cardPage", move = ::cardMove) { pg, pageLive ->
                        CardPage(ctx, pg, pageLive, ink, pal.rim, pal.star, Modifier.fillMaxSize())
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            KeyRow(sceneKeys(ctx), slots = sceneKeySlots(ctx)) { k ->
                // (891, D892: Play was the same dark key as the one you are on: that one is in the card's star colour now)
                SceneKeyStyled(k, if (k.primary) Color(0xFF2A2620) else Color.White, pal.star, if (k.primary) pal.star else ink, Color(0xFF2A2620),
                    ink.copy(alpha = 0.35f), ink, RoundedCornerShape(50), size = 11.sp)
            }
        }
    }
}

// ───────────────────────────── Cube menu: a face of the cube turns toward you ─────────────────────────────

/** Update 508: how the cube's faces take the light (lerp amounts toward white / black). */
internal class CubeShade(val topLight: Float, val topFar: Float, val sideTop: Float, val sideFoot: Float)
internal val cubeShade = CubeShade(topLight = 0.38f, topFar = 0.12f, sideTop = 0.52f, sideFoot = 0.84f)

@Composable
internal fun CubeTurnFace(ctx: WinSceneCtx) {
    val side = minOf(ctx.maxW - 40.dp, ctx.maxH - 30.dp, 470.dp)
    val tintPick = com.shelf.launcher.data.Features.cubeTint.state.value
    val tint = if (tintPick == com.shelf.launcher.data.Features.CubeTint.THEME) ctx.accent else Color(tintPick.argb)
    val a = lerp(tint, Color.White, 0.25f)
    val faceTop = lerp(tint, Color.Black, 0.38f); val faceBottom = lerp(tint, Color.Black, 0.74f)
    val depth = 22.dp
    // 529s (owner P3, physical pickups): the game's picture leaves its place in the row and travels into the face's inset as
    // the face turns in, and back out into its place as it turns away - one picture (WinSceneStorageFlight.kt PickupTarget / PickupOverlay).
    val origin = LocalSceneOrigin.current
    val flight = remember { StorageFlightSlot() }
    flight.panelAt = with(LocalDensity.current) { Offset(0f, depth.toPx()) }
    var rootAt by remember { mutableStateOf<Offset?>(null) }
    val flying = origin != null
    androidx.compose.runtime.CompositionLocalProvider(LocalStorageFlight provides (if (flying) flight else null)) {
    Box(Modifier.size(side + depth, side + depth).storageFlightRoot { if (rootAt != it) rootAt = it }) {
        // The cube's top and right faces (its depth), drawn behind the face: it reads as a solid cube, not a card.
        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.2f, 0.7f) }) {
            val d = depth.toPx(); val s = side.toPx()
            // (Update 508, owner: "subtle light and shading on the top and side faces". One light, up and to the left: the top
            // catches it — brightest at its back-left corner — the side is in shade, darkest toward the floor; the edges facing
            // the light carry a fine highlight, the far ones a dark line. Drawn once with the face, no per-frame light.)
            val top = Path().apply { moveTo(0f, d); lineTo(d, 0f); lineTo(d + s, 0f); lineTo(s, d); close() }
            drawPath(top, Brush.linearGradient(listOf(lerp(tint, Color.White, cubeShade.topLight), lerp(tint, Color.Black, cubeShade.topFar)),
                start = Offset(d, 0f), end = Offset(s, d)))
            val right = Path().apply { moveTo(s, d); lineTo(d + s, 0f); lineTo(d + s, s); lineTo(s, s + d); close() }
            drawPath(right, Brush.verticalGradient(listOf(lerp(tint, Color.Black, cubeShade.sideTop), lerp(tint, Color.Black, cubeShade.sideFoot)), startY = 0f, endY = s + d))
            // A faint band of shade along the side's front edge (where it turns away from the light).
            drawPath(right, Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.22f), Color.Transparent), startX = s, endX = s + d * 0.6f))
            val hi = Color.White.copy(alpha = 0.55f); val lo = Color.Black.copy(alpha = 0.45f); val px = 1.2f.dp.toPx()
            drawLine(hi, Offset(0f, d), Offset(s, d), px)                 // top face's front edge, toward the light
            drawLine(hi.copy(alpha = 0.35f), Offset(0f, d), Offset(d, 0f), px) // its left edge
            drawLine(hi.copy(alpha = 0.25f), Offset(s, d), Offset(d + s, 0f), px) // the corner where top meets side
            drawLine(lo, Offset(d + s, 0f), Offset(d + s, s), px)         // the side's far edge
            drawLine(lo.copy(alpha = 0.3f), Offset(d, 0f), Offset(d + s, 0f), px) // the top's back edge
        }
        // The front face: opaque glass (no picture showing through the writing), turning a quarter in on its left edge.
        Column(Modifier.offset(y = depth).size(side).graphicsLayer {
            val e = sceneEase(ctx.reveal())
            rotationY = (1f - e) * -90f
            transformOrigin = TransformOrigin(0f, 0.5f)
            cameraDistance = 10f * density
            alpha = if (ctx.reveal() < 0.02f) (if (flying) PREWARM_ALPHA else 0f) else 1f
            shape = RoundedCornerShape(6.dp); clip = true
            flatTextFor3d()
        }.then(if (flying) Modifier.onGloballyPositioned { flight.panel = it } else Modifier).background(Brush.linearGradient(listOf(faceTop, faceBottom)))
            // (Update 508: the same light on the front — a soft sheen from its top-left corner.)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), start = Offset.Zero, end = Offset(260f, 260f)))
            .border(2.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.4f))), RoundedCornerShape(6.dp)).padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                // The game on the face as a square inset, whole.
                // (682q: on the cube's other faces the inset is a small mark - the face's room goes to the page)
                val inset = if (ctx.page == WinPage.MAIN) minOf(side * 0.3f, 120.dp) else 52.dp
                Box(Modifier.size(inset).winCoverShape(ctx).storageFlightSlot(true)
                    // (871, D814: its frame comes with the picture that flies in - it stood there empty)
                    .graphicsLayer { if (storageSlotHidden(flying, ctx.reveal())) alpha = 0f }.clip(RoundedCornerShape(4.dp)).border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(4.dp))) {
                    // (682q: the small mark on the other faces is the picture only - a game without one shows the face's glass,
                    // never its console's name squeezed into 52 dp)
                    // (682ag: not an empty square - the console's initials on the game's colour, as the no-art plates)
                    if (ctx.page != WinPage.MAIN && (ctx.cover ?: ctx.wide) == null && ctx.appPackage == null) Box(Modifier.fillMaxSize().background(placeholderBrush(ctx.g.hue)), contentAlignment = Alignment.Center) {
                        if (ArtFallback.automatic()) NoArtThumb(ctx.g) else
                        Text(studioInitials(ctx.console), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false) // qa-ok: TRUNCATE-CLIP (2-4 initials in a 52 dp mark)
                    }
                    else SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize().graphicsLayer { if (storageSlotHidden(flying, ctx.reveal())) alpha = 0f }, faceBottom)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).graphicsLayer { if (flying) alpha = sceneStage(ctx.reveal(), 0.8f, 1f) }) { // (871, D814: once the picture has passed)
                    val facePage = rememberHeadingPage(ctx.page) // (682ag: the face's name turns with the face, not before it)
                    // (893: whole words - "ENTERTAIN / MENT" with large text; the console's short name where they don't fit)
                    if (facePage == WinPage.MAIN) FullTextOrShort(ctx.console.uppercase(), com.shelf.launcher.data.ConsoleNames.short(ctx.g.platform).uppercase(), color = a, fontSize = 10.sp, fontWeight = FontWeight.Black,
                        style = androidx.compose.material3.LocalTextStyle.current.copy(letterSpacing = 1.5.sp), maxLines = 3, reserve = false)
                    else if (ctx.pageTight()) WinFullText(cubePageName(facePage), color = a, fontSize = 10.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    else Text(cubePageName(facePage), color = a, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    StableFullText(ctx.name, color = Color.White, fontSize = if (ctx.page == WinPage.MAIN) 20.sp else 15.sp, maxLines = if (ctx.page == WinPage.MAIN) 3 else 2,
                        fontWeight = FontWeight.Black, reserve = false)
                }
            }
            // (682r: on the other faces the gaps tighten - the face's room goes to the page)
            Spacer(Modifier.height(if (ctx.page == WinPage.MAIN) 8.dp else 4.dp))
            // (682q, P2 batch 2: the cube's other faces - SPECS, CUBES, CONTROLS - WinPagesCube.kt; face 1 is the game.)
            // (868: the face always fills - with few facts the keys stood in its middle over an empty lower half; they are at its foot now.)
            NativePages(ctx, Modifier.weight(1f).fillMaxWidth(), label = "cubePage", move = ::cubeMove) { pg, pageLive ->
                if (pg == WinPage.MAIN) Column { SceneFactsBody(ctx, Color.White.copy(alpha = 0.6f), Color.White, omit = setOf("Console")) }
                else CubePage(ctx, pg, pageLive, a, faceBottom, Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(if (ctx.page == WinPage.MAIN) 8.dp else 4.dp))
            KeyRow(sceneKeys(ctx), slots = sceneKeySlots(ctx)) { k ->
                SceneKey(k, Color.Black.copy(alpha = 0.35f), a, Color.White, inkOn(a), Color.White.copy(alpha = 0.3f), Color.White, RoundedCornerShape(6.dp))
            }
        }
        if (origin != null) PickupTarget(flight, rootAt, uniform = false) {
            SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize().clip(RoundedCornerShape(4.dp)), faceBottom)
        }
    }
    }
}

// ───────────────────────────── Console hub: the console's nameplate ─────────────────────────────

@Composable
internal fun HubNameplate(ctx: WinSceneCtx) {
    val a = ctx.accent
    val w = minOf(ctx.maxW, 680.dp)
    val compact = ctx.maxH < 400.dp
    val metal = Brush.linearGradient(listOf(Color(0xFF3E434C), Color(0xFF262A30), Color(0xFF3A3F47)))
    val plate = RoundedCornerShape(10.dp)
    // (P2 / 681d: the plate's own pages - WinPagesHub.kt; a steady height on them so the service record has room to scroll.)
    Column(Modifier.width(w).heightIn(max = if (ctx.page != WinPage.MAIN) minOf(ctx.maxH, 460.dp) else ctx.maxH).nativeBumpers(ctx).graphicsLayer {
        // Out of the console list on the left: it slides in from that side, the nameplate first.
        val e = sceneEase(ctx.reveal())
        translationX = (1f - e) * -size.width * 0.18f
        alpha = (ctx.reveal() * 2f).coerceIn(0f, 1f)
        shape = plate; clip = true
        shadowElevation = 14.dp.toPx() * e
    }.background(metal).drawBehind {
        // Brushed metal and the plate's four screws.
        var y = 0f; val step = 3.dp.toPx()
        while (y < size.height) { drawLine(Color.White.copy(alpha = 0.025f), Offset(0f, y), Offset(size.width, y), 1f); y += step }
        val r = 3.dp.toPx(); val m = 9.dp.toPx()
        listOf(Offset(m, m), Offset(size.width - m, m), Offset(m, size.height - m), Offset(size.width - m, size.height - m)).forEach { c ->
            drawCircle(Color(0xFF15171B), r, c); drawLine(Color(0xFF6A707A), c - Offset(r * 0.7f, 0f), c + Offset(r * 0.7f, 0f), 1.2f)
        }
    }.border(2.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Black.copy(alpha = 0.45f))), plate)) {
        // The console's engraved nameplate across the top, its power light in the hub's colour.
        Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 12.dp).graphicsLayer { alpha = sceneStage(ctx.reveal(), 0f, 0.5f) },
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(9.dp).clip(CircleShape).background(a).border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape))
            Spacer(Modifier.width(10.dp))
            Text(ctx.headConsole.uppercase(), color = Color(0xFFD7DEE8), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp, modifier = Modifier.weight(1f))
            ctx.year?.let { Text(it, color = Color(0xFFD7DEE8).copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
        }
        Box(Modifier.padding(horizontal = 22.dp, vertical = 8.dp).fillMaxWidth().height(2.dp)
            .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.White.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.5f)))))
        Row(Modifier.padding(start = 22.dp, end = 22.dp, bottom = 18.dp).weight(1f, fill = ctx.page != WinPage.MAIN)) {
            // The game seated in the console: its own case (a smaller seat while the plate shows another face).
            val aspect = sceneCaseAspect(ctx.g.platform)
            // (682v, owner 18 Nov: "Console Hub: improve available horizontal space for achievements and options" - on those two
            // faces the seated case slims to a narrow seat, smoothly, and the gap tightens; Details keeps its 20 % seat.)
            // (682ab, KONKR + RP Classic x1.0: with Details on the wider seat the keys under the plate started further right than
            // on the other faces - Play moved. Every page has the narrow seat now; the main face keeps its own.)
            val slim = ctx.page != WinPage.MAIN
            val cwTarget = minOf(w * (if (slim) 0.11f else if (compact || ctx.page != WinPage.MAIN) 0.2f else 0.26f), 170.dp)
            val cw by androidx.compose.animation.core.animateDpAsState(cwTarget,
                if (rememberAnimationsEnabled()) tween(NATIVE_PAGE_MS, easing = androidx.compose.animation.core.FastOutSlowInEasing) else androidx.compose.animation.core.snap(), label = "hubSeat")
            SceneCase(ctx, Modifier.width(cw).height(cw / aspect))
            Spacer(Modifier.width(if (slim) 10.dp else 16.dp))
            Column(Modifier.weight(1f)) {
                NativePages(ctx, Modifier.weight(1f, fill = ctx.page != WinPage.MAIN).fillMaxWidth(), label = "hubPage", move = ::hubMove) { pg, pageLive ->
                    if (pg == WinPage.MAIN) Column {
                        StableFullText(ctx.name, color = Color.White, fontSize = 21.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                        Spacer(Modifier.height(6.dp))
                        Column(Modifier.weight(1f, fill = false)) { SceneFactsBody(ctx, Color.White.copy(alpha = 0.5f), Color.White, omit = setOf("Console", "Year")) }
                    } else HubPage(ctx, pg, pageLive, Modifier.fillMaxSize())
                }
                Spacer(Modifier.height(8.dp))
                KeyRow(sceneKeys(ctx), slots = sceneKeySlots(ctx)) { k ->
                    SceneKeyStyled(k, if (k.primary) a else Color.Black.copy(alpha = 0.3f), Color.White, if (k.primary) inkOn(a) else Color.White, Color.Black,
                        Color.White.copy(alpha = 0.2f), Color.White, RoundedCornerShape(4.dp))
                }
            }
        }
    }
}

// ───────────────────────────── Timeline: the entry hangs from the year line ─────────────────────────────

internal const val TIMELINE_UNDATED = "YEAR UNKNOWN"

/** Update 508: whether the entry has a year to hang on its node. Pure. */
internal fun timelineDated(year: String?): Boolean = !year.isNullOrBlank() && year.trim() != "—"

@Composable
internal fun TimelineHang(ctx: WinSceneCtx) {
    val a = ctx.accent
    val w = minOf(ctx.maxW, 680.dp)
    // (893: with large text the year ran out of its circle)
    val node = 46.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale.coerceIn(1f, 1.2f)
    val dated = timelineDated(ctx.year.known())
    val compact = ctx.maxH < 400.dp
    // (728a, P2: the entry's own pages - WinPagesTime.kt. On them the entry takes a steady height so the milestones have room to
    // scroll; L1 / R1 turn the pages wherever the D-pad is.)
    val onPage = ctx.page != WinPage.MAIN
    Column(Modifier.width(w).heightIn(max = if (onPage) minOf(ctx.maxH, 480.dp) else ctx.maxH).nativeBumpers(ctx)) {
        // (893: a low window's page with large text needs the line's room - the milestones had none)
        if (!ctx.pageTight()) {
        // The year line: drawn across from the left, its node (the year) on it — inside the window, never over its edge.
        Box(Modifier.fillMaxWidth().height(node), contentAlignment = Alignment.CenterStart) {
            Box(Modifier.fillMaxWidth().height(3.dp).graphicsLayer {
                scaleX = sceneEase(sceneStage(ctx.reveal(), 0f, 0.45f)); transformOrigin = TransformOrigin(0f, 0.5f)
            }.background(Brush.horizontalGradient(listOf(a.copy(alpha = 0.25f), a, a.copy(alpha = 0.25f)))))
            Box(Modifier.padding(start = 28.dp).size(node).graphicsLayer {
                val k = sceneStage(ctx.reveal(), 0.2f, 0.55f)
                val s = sceneEase(k) + 0.12f * kotlin.math.sin(k * Math.PI.toFloat())
                scaleX = s; scaleY = s
            }.clip(CircleShape).then(if (dated) Modifier.background(a) else Modifier.background(themeDark(Color(0xFF1A1D23))))
                .border(3.dp, if (dated) Color.White.copy(alpha = 0.85f) else a, CircleShape), contentAlignment = Alignment.Center) {
                // (Update 508, owner: "no unexplained — for a missing year". An undated game's node is open — a ring in the
                // line's colour with a dot at its heart, its place on the line kept — and the line says why beside it.)
                if (dated) Text(ctx.year!!, color = com.shelf.launcher.ui.theme.textOn(a, inkOn(a), 3f), fontSize = if (bigPageText()) 12.sp else 13.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                else Box(Modifier.size(10.dp).clip(CircleShape).background(a))
            }
            if (!dated) Text(TIMELINE_UNDATED, color = a, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp,
                modifier = Modifier.padding(start = 28.dp + node + 8.dp).graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.35f, 0.6f) }
                    .clip(RoundedCornerShape(50)).background(themeDark(Color(0xFF1A1D23))).border(1.dp, a.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp))
        }
        // The stem from the node down to the entry.
        Box(Modifier.padding(start = 28.dp + node / 2 - 1.dp).width(2.dp).height(12.dp).graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.4f, 0.6f) }.background(a))
        }
        // The entry, unrolling down from the stem.
        Column(Modifier.fillMaxWidth().weight(1f, fill = onPage).graphicsLayer {
            val e = sceneEase(sceneStage(ctx.reveal(), 0.45f, 1f))
            scaleY = 0.3f + 0.7f * e; transformOrigin = TransformOrigin(0.08f, 0f); alpha = e
            shape = RoundedCornerShape(10.dp); clip = true
            shadowElevation = 12.dp.toPx() * e
        }.background(themeDark(Color(0xFF1A1D23))).border(1.dp, a.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(14.dp)) {
            Row(Modifier.weight(1f, fill = onPage), verticalAlignment = Alignment.Top) {
                val aw = if (compact) 64.dp else 86.dp
                Box(Modifier.widthIn(max = aw).aspectRatio(0.72f).winCoverShape(ctx).clip(RoundedCornerShape(4.dp))) { SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize(), Color.Black, consoleNamedBeside = ctx.console.isNotBlank()) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    StableFullText(ctx.name, color = Color.White, fontSize = 19.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                    Text(listOfNotNull(ctx.headConsole, ctx.developer.known()).joinToString(" · "), color = a, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    // (728a: on its pages the entry names the one shown beside the page line - after the old page has gone)
                    val heading = rememberHeadingPage(ctx.page)
                    if (heading != WinPage.MAIN) Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(timePageName(heading), color = a, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Spacer(Modifier.width(8.dp))
                        TimePageLine(nativeTabs(ctx.pages), heading, a)
                    }
                    Spacer(Modifier.height(6.dp))
                    NativePages(ctx, Modifier.weight(1f, fill = onPage).fillMaxWidth(), label = "timePage", move = ::timeMove) { pg, pageLive ->
                        if (pg == WinPage.MAIN) Column { SceneFactsBody(ctx, Color.White.copy(alpha = 0.5f), Color.White, omit = setOf("Console", "Year", "Made by")) }
                        else TimePage(ctx, pg, pageLive, a, Modifier.fillMaxSize())
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            KeyRow(sceneKeys(ctx), slots = sceneKeySlots(ctx)) { k ->
                SceneKeyStyled(k, if (k.primary) a else Color.White.copy(alpha = 0.06f), Color.White, if (k.primary) inkOn(a) else Color.White, Color.Black,
                    Color.White.copy(alpha = 0.12f), a, RoundedCornerShape(6.dp))
            }
        }
    }
}
