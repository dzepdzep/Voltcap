package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.NameBackdrop
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

/*
 * Update 146: Case stacks — a disc-picker style home in Voltcap's own look.
 *
 * A softly lit room (a faint floor grid running back to the horizon in the theme's colour, a cone of light on the
 * middle). The game you're on stands big in the middle as its case, facing you, its name above it. The other games
 * stand edge-on as two stacks of spines: the ones before it on the left, the next ones on the right, each stack going
 * back into the room in perspective (Stacks in perspective; off: flat, straight on), with a mirror floor under them
 * (Mirror floor). Moving to the next game slides its spine out of the right-hand stack, turns it to face you and grows
 * it into the middle while the old one turns back to its spine and joins the left-hand stack — one glide at the
 * Moving between games speed. A bar of round buttons along the bottom (Favourite, Options, Details, Play).
 *
 * D-pad: ◀ ▶ previous / next game (the home screen's own), ▼ the button bar (◀ ▶ along it, A presses, ▲ / B back),
 * ▲ what lies above (status bar / player). Touch: tap a spine to pick that game, tap the case in the middle to open it,
 * swipe sideways to move along the stacks.
 */

/** Spine width / height in the stacks (a little slimmer than the Spines look's cards, so the stacks hold more games). */
private const val STACKS_SPINE = 0.1f

/** A spine in a stack stands this tall against the big case in the middle. */
private const val STACKS_SPINE_K = 0.84f

/** How fast the stacks shrink going back into the room (per spine), with Stacks in perspective on. */
private const val STACKS_DEPTH_K = 0.075f

/** How far each stack is turned toward the middle (degrees), with Stacks in perspective on. */
private const val STACKS_TILT = 18f

/** At most this many spines per stack (the far ones are tiny anyway; fewer to draw on weak handhelds). */
private const val STACKS_MAX_SIDE = 28

/** How far the reflection reaches under a case, as a share of its height. */
private const val STACKS_MIRROR = 0.42f

/** Update 151: how far the 3D case in the middle is turned (degrees), so its spine shows on the left. */
private const val STACKS_CASE_YAW = 24f

@Composable
internal fun StyleCaseStacks(c: StyleCtx, modifier: Modifier = Modifier) {
    androidx.compose.runtime.SideEffect { if (QaTrace.on) QaTrace.count("StkRoot") } // (Update 492, D137: rebuilds per move)
    if (QaTrace.on) { QaProbe("StkPRoot", 0); QaLocals("Root") } // (Update 493, D137 probe)
    val g0 = c.game
    // (912, D137 / D954: the finished fronts of the next cases, not the pictures they are made from: each was made when it was two steps away,
    // which a held direction passes sooner than it takes.)
    if (stacksCaseLook(c.type) && Features.stacks3d.state.value) WarmCaseNeighbours(c, rememberLoopFocus(c), if (com.shelf.launcher.device.MemoryBudget.small(androidx.compose.ui.platform.LocalContext.current)) 3 else WARM_REACH_MAX, loopRowOn(c), realFront = false, pictures = false)
    // (Update 461, D137: no decoding ahead here — measured on the KONKR (A/B, same build, cold start, 2 x 3 runs each) it held
    // 25-35 MB more for no smoother scrolling and no fewer bare cases: Case stacks shows one 3D case, the stacks are spines.)
    // A button bar hidden in Edit Home (or switched off) drops out of the D-pad's way: ▼ then reaches what lies below.
    val barOn = Features.stacksBar.state.value && !LayoutParts.off(HomeLayout.STACKS, "bar")
    val toolsOn = Features.stacksToolbar.state.value && !LayoutParts.off(HomeLayout.STACKS, "tools") && c.shortcuts.isNotEmpty()
    SideEffect {
        StyleNav.side = emptyList()
        // Update 159: ▲ reaches the tool strip along the top (your round shortcuts).
        StyleNav.top = if (toolsOn) c.shortcuts.map { it.onClick } else emptyList()
        StyleNav.topStart = -1
        // ▼: the bottom panel's buttons (update 159: Options, Favourite, Details, Play, left to right as drawn).
        StyleNav.bar = if (g0 == null || !barOn) emptyList() else listOf(
            { c.actions.options(g0) }, { c.actions.favorite(g0) }, { c.actions.open() }, { c.actions.play(g0) }
        )
    }
    // The spines of the games round the one you're on (StyleHome only asks for them on the Game shelf): the nearest
    // first, a short pause between each so moving along doesn't flood the look-ups.
    val games = c.games
    val needSpine by rememberUpdatedState(c.actions.needSpine)
    LaunchedEffect(c.focus, games.size) {
        kotlinx.coroutines.delay(150)
        // (Update 156: with Endless on the stacks go on round the ends, so their spines are looked up too, each once.)
        val loop = loopRowOn(c)
        val seen = HashSet<Int>()
        for (i in ((c.focus - STACKS_MAX_SIDE)..(c.focus + STACKS_MAX_SIDE)).sortedBy { abs(it - c.focus) }) {
            val at = if (loop) i.mod(games.size) else i
            if (!seen.add(at)) continue
            val g = games.getOrNull(at) ?: continue
            val list = c.state.physicalMedia[g.stableKey]
            if (list == null || (BoxTexture.spine(list, g.platform) == null && abs(i - c.focus) <= 10)) {
                needSpine(g)
                kotlinx.coroutines.delay(60)
            }
        }
    }
    // Plain if / else, never an early return out of the layout (it unbalances Compose's groups).
    if (g0 == null) StyleEmpty(modifier) else StacksBody(c, g0, barOn, toolsOn, modifier)
}

@Composable
private fun StacksBody(c: StyleCtx, g: Game, barOn: Boolean, toolsOn: Boolean, modifier: Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        if (QaTrace.on) { QaTrace.count("StkBwc"); QaProbe("StkPBwc", 0); QaLocals("Stk") } // (Update 493, D137 probe)
        val compact = maxHeight < 380.dp
        // Update 325 (Toni: "two different sizes show when editing Home"): a part hidden on the home screen still shows in
        // Edit Home (faint, to bring it back) — but it took its room there too, so the games stood smaller and lower than on
        // the home screen. Hidden, it's laid over the screen in Edit Home and takes no room: the same sizes as at home.
        val toolsGhost = toolsOn && HomeEditState.active && HomeWidgets.hidden(LayoutParts.id(HomeLayout.STACKS, "tools"))
        val barGhost = barOn && HomeEditState.active && HomeWidgets.hidden(LayoutParts.id(HomeLayout.STACKS, "bar"))
        val toolsRoom = toolsOn && !toolsGhost
        val barRoom = barOn && !barGhost
        // Update 159 (the loader look): the tool strip on top, the bottom panel with the name, clock and buttons.
        val toolsH = if (toolsRoom) 42.dp else 0.dp
        val nameH = if (barRoom) 0.dp else (if (compact) 42.dp else 56.dp)
        val barH = if (barRoom) (if (compact) 92.dp else 118.dp) else 0.dp
        val stageH = (maxHeight - toolsH - nameH - barH).coerceAtLeast(110.dp)
        if (toolsGhost) Box(
            Modifier.align(Alignment.TopCenter).zIndex(2f).fillMaxWidth().height(42.dp).editablePart(LayoutParts.id(HomeLayout.STACKS, "tools"), "Tool strip"),
            contentAlignment = Alignment.Center
        ) { StacksToolbar(c, Modifier) }
        if (barGhost) Box(
            Modifier.align(Alignment.BottomCenter).zIndex(2f).fillMaxWidth().height(if (compact) 92.dp else 118.dp)
                .editablePart(LayoutParts.id(HomeLayout.STACKS, "bar"), "Bottom panel")
        ) { StacksPanel(c, g, compact, Modifier.fillMaxSize()) }
        Column(Modifier.fillMaxSize()) {
            // (810, D458: the strip keeps clear of the Status Bar 2.0 cluster - it covered the strip's right end - and scrolls when
            // your shortcuts are more than the room left: StacksToolbar rides the shared chip strip)
            if (toolsRoom) Box(
                Modifier.fillMaxWidth().height(toolsH).clearOfStatus().editablePart(LayoutParts.id(HomeLayout.STACKS, "tools"), "Tool strip"),
                contentAlignment = Alignment.Center
            ) { StacksToolbar(c, Modifier) }
            // Without the panel the name stays above the games, as before.
            if (!barRoom) Box(
                Modifier.fillMaxWidth().height(nameH).padding(horizontal = 16.dp)
                    .editablePart(LayoutParts.id(HomeLayout.STACKS, "name"), "Name").nameStopsAtParts(middle = true),
                contentAlignment = Alignment.BottomCenter
            ) {
                androidx.compose.runtime.key(CategorySlide.changes) { androidx.compose.animation.AnimatedContent( // (871, D823: the name in the same frame as the games)
                    targetState = g, label = "stacksName", transitionSpec = { gameSwap() }, contentAlignment = Alignment.BottomCenter
                ) { shown -> StacksName(c, shown, compact) } }
            }
            // Update 159: Carousel (R1 › Carousel, hold for its views — Arch and Box flow among them) works here too: the
            // games as the carousel in the stage, in any game look; else the stacks of spines.
            val stage = Modifier.fillMaxWidth().height(stageH)
            if (HomeLayout.STACKS.name in Features.carouselLayouts.state.value) vcTrace("VC:GameCarousel") { GameCarousel(
                games = c.games, focus = c.focus, art = c.art, overrides = c.state.artOverrides,
                onSelect = c.actions.select, onOpen = c.actions.open, cardArtType = c.type,
                physicalMedia = c.state.physicalMedia, screenshots = c.state.screenshots, onNeedPhysical = c.actions.needPhysical,
                loop = loopRowOn(c), loopTick = c.state.loopTick, loopStep = c.state.loopStep,
                modifier = stage,
                // (Update 489, K1 on the Thor: shown as a carousel (R1 › Carousel) the stacks' Game spacing did nothing.)
                hostGap = Features.stacksSpacing.state.value / 100f
            ) } else vcTrace("VC:StacksStage") { StacksStage(c, stage) }
            if (barRoom) Box(
                Modifier.fillMaxWidth().height(barH).editablePart(LayoutParts.id(HomeLayout.STACKS, "bar"), "Bottom panel")
            ) { StacksPanel(c, g, compact, Modifier.fillMaxSize()) }
        }
    }
}

/** The game's name over the case, and a line under it: its console and the time played. */
@Composable
private fun StacksName(c: StyleCtx, g: Game, compact: Boolean) {
    val titles = LocalTitleOptions.current
    Column(Modifier.fillMaxWidth().padding(bottom = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FitText(
            titles.display(g.name), Color.White, maxSize = if (compact) 16.sp else 21.sp, minSize = if (compact) 16.sp else 21.sp, maxLines = 1, extraLine = false, // (941, D1019)
           
            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, style = nameTextStyle(NameBackdrop.SHADOW), slideWhenCut = true, reserve = true // (830)
        )
        Text(
            titles.console(g.platform) + "  ·  " + stylePlaytime(c.playtime(g), c.lastPlayed(g) != null),
            color = Color.White.copy(alpha = 0.7f), fontSize = if (compact) 10.sp else 12.sp, maxLines = 1, softWrap = false,
            style = nameTextStyle(NameBackdrop.SHADOW)
        )
    }
}

/**
 * Where everything stands on the stage, in px (worked out once per screen size / option, read every frame of a glide).
 * [r] everywhere is a game's place against the one in the middle: 0 = in the middle, 1 = the first spine of the right
 * stack, −1 the first of the left one, fractions while it glides.
 */
private class StacksGeo(
    val caseW: Dp, val caseH: Dp, val spineW: Dp,
    val caseWPx: Float, val caseHPx: Float, val spineWPx: Float,
    /** The middle of the stage, the floor line and the horizon the stacks run back to. */
    val cx: Float, val floorY: Float, val horizonY: Float,
    /** From the middle to the first spine's middle; one spine's step at the front of a stack. */
    val x0: Float, val pitch: Float,
    val depthK: Float, val tiltDeg: Float, val nSide: Int
) {
    private fun depthScale(d: Float): Float = if (depthK > 0f) 1f / (1f + depthK * d) else 1f

    /** How far along its stack spine [d] (0 = the first) stands: the steps shrink going back, like things far away. */
    private fun along(d: Float): Float = if (depthK > 0f) pitch * ln(1f + depthK * d) / depthK else pitch * d

    /** 0 = facing you … 1 = edge-on (its spine showing), eased so the turn starts and ends softly. */
    fun turn(r: Float): Float {
        val t = abs(r).coerceAtMost(1f)
        return t * t * (3f - 2f * t)
    }

    fun x(r: Float): Float {
        val a = abs(r)
        val side = if (r < 0f) -1f else 1f
        return if (a < 1f) cx + side * x0 * a else cx + side * (x0 + along(a - 1f))
    }

    fun scale(r: Float): Float {
        val a = abs(r)
        return if (a < 1f) 1f + (STACKS_SPINE_K - 1f) * a else STACKS_SPINE_K * depthScale(a - 1f)
    }

    /** Where its foot stands: on the floor line, or higher up toward the horizon further back. */
    fun base(r: Float): Float {
        val a = abs(r)
        return if (a < 1f || depthK <= 0f) floorY else horizonY + (floorY - horizonY) * depthScale(a - 1f)
    }

    fun tilt(r: Float): Float = (if (r < 0f) -1f else 1f) * tiltDeg * abs(r).coerceAtMost(1f)

    /** The last spine or so of each stack fades out instead of stopping hard. */
    fun alpha(r: Float): Float = (nSide + 1f - abs(r)).coerceIn(0f, 1f)
}

/** The stage: the room's floor, the two stacks and the case in the middle; swipe to move along. */
@Composable
private fun StacksStage(c: StyleCtx, modifier: Modifier) {
    androidx.compose.runtime.SideEffect { if (QaTrace.on) QaTrace.count("StkStage") } // (Update 492, D137: rebuilds per move)
    val select by rememberUpdatedState(c.actions.select)
    val open by rememberUpdatedState(c.actions.open)
    val latestFocus by rememberUpdatedState(c.focus)
    val count = c.games.size
    val latestCount by rememberUpdatedState(count)
    val keys = remember(c.games) { gameKeys(c.games) }
    val depth = Features.stacksDepth.state.value
    val mirror = Features.stacksMirror.state.value
    val lite = LocalLiteEffects.current
    val glide = Features.rowGlide.state.value
    val animate = rememberAnimationsEnabled()
    val accent = ShelfTheme.accent
    // Update 156: with Endless on the games repeat in both stacks and the place you're on counts on (EndlessRow.kt), so
    // going past the last game to the first slides the next spine out like any step. Off: just the game you're on.
    val loop = loopRowOn(c)
    val latestLoop by rememberUpdatedState(loop)
    val vFocus = rememberLoopFocus(c)
    // Where the stage is (in games): glides from game to game at the Moving between games speed, so the spine coming out,
    // its turn and its growing all follow one smooth motion (a held D-pad carries on from where it is, no restarts).
    val pos = remember(CategorySlide.changes) { Animatable(vFocus.toFloat()) }
    // Update 146: which list the stage was showing, so a new category (other games, maybe with the game you're on near
    // the old place) jumps straight to its game instead of gliding through the new list's spines.
    val firstKey = keys.firstOrNull()
    val shownList = remember { arrayOfNulls<Any>(2) }
    // (Update 230, #20: holding the D-pad glides on in one smooth motion — each step carries the glide's speed on instead of
    // stopping and starting again, and a fast hold no longer jumps ahead. The glide runs in its own scope, so a new step
    // takes it over at its current speed; the place and game it last went to tell a re-sort from a move.)
    val scope = rememberCoroutineScope()
    val lastTo = remember { intArrayOf(vFocus) }
    val lastGame = remember { arrayOfNulls<String>(1) }
    LaunchedEffect(vFocus, count, firstKey) {
        val target = vFocus.toFloat()
        val newList = shownList[0] != firstKey || shownList[1] != count
        shownList[0] = firstKey
        shownList[1] = count
        val from = lastTo[0]
        lastTo[0] = vFocus
        val gameKey = if (count > 0) keys.getOrNull(if (loop) vFocus.mod(count) else vFocus) else null
        val same = gameKey != null && gameKey == lastGame[0]
        lastGame[0] = gameKey
        // A new category goes straight to its game instead of racing past dozens of spines.
        if (!animate || newList) pos.snapTo(target)
        else {
            // (Update 230, #20: the same game at a new place (the list re-sorted, art came in) stays where it is, no glide
            // through other spines.)
            if (vFocus != from && same) pos.snapTo(pos.value + (vFocus - from))
            // A long jump (the first / last game, a letter, a far tap): only the last two steps glide.
            else if (abs(vFocus - from) > 12) pos.snapTo(target + if (vFocus > from) -2f else 2f)
            if (pos.value != target || pos.targetValue != target) scope.launch {
                pos.animateTo(target, glideSpring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = glide.stiffness))
            }
        }
    }
    // Read where things are drawn, not while composing: a glide moves the spines without rebuilding them every frame.
    // Only these change during a glide: the game left of the middle, whether it is between two games, and which of the
    // two is nearer the middle (that one is drawn on top, so the case coming in isn't hidden behind the one leaving).
    val lo by remember(pos) { derivedStateOf { floor(pos.value).toInt() } }
    val between by remember(pos) { derivedStateOf { pos.value - floor(pos.value) > 0.001f } }
    val past by remember(pos) { derivedStateOf { pos.value - floor(pos.value) > 0.5f } }
    // (Update 230, #20: one reader of the glide for all the games, so a step doesn't rebuild every game on the stage.)
    val posFn: () -> Float = remember(pos) { { pos.value } }
    // (842, D137 - Flip 2, 21-24 % of the frames late with Right held: which game is drawn over which changed for every game on each
    // step, and was handed to each as it was built - so every spine in both stacks was built again per step. Read where they are placed.)
    val order: (Int) -> Float = remember {
        { i: Int -> if (i == lo || (between && i == lo + 1)) 1000f - (if ((i == lo) == !past) 0 else 1) else -abs(i - lo).toFloat() }
    }
    // A tap brings the D-pad back to the games too (as on the Library), then picks / opens the game.
    val tap: (Int) -> Unit = remember {
        { i: Int ->
            if (StyleNav.zone != StyleNav.Zone.GAMES) StyleNav.leave()
            if (i == GridHome.focus) open() else select(i)
        }
    }
    val density = LocalDensity.current
    BoxWithConstraints(modifier.clipToBounds()) {
        val w = maxWidth
        val h = maxHeight
        val k = GameSize.scale(HomeLayout.STACKS)
        // Room under the floor line for the reflection (or just a little air without it).
        val under = if (mirror) (h * 0.17f).coerceIn(14.dp, 90.dp) else 10.dp
        val floorAt = h - under
        val caseLook = stacksCaseLook(c.type)
        val aspect = if (caseLook) 0.72f else styleAspect(c.type).coerceIn(0.6f, 1.8f)
        var caseH = ((floorAt - 8.dp) * 0.94f * k).coerceIn(60.dp, (floorAt - 4.dp).coerceAtLeast(60.dp))
        var caseW = caseH * aspect
        // Small screens / wide art: never more than about two fifths of the width, so both stacks keep room.
        val maxCaseW = w * 0.42f
        if (caseW > maxCaseW) { caseW = maxCaseW; caseH = caseW / aspect }
        val spineW = caseH * STACKS_SPINE
        val gapSide = (caseW * 0.12f).coerceIn(12.dp, 40.dp)
        val x0 = caseW / 2 + gapSide + spineW * STACKS_SPINE_K / 2
        // (Update 488, K1: Layout options › Game spacing — 100 % is the standard pitch; more opens a gap between the spines.)
        val pitch = spineW * STACKS_SPINE_K * stacksPitchK(com.shelf.launcher.data.Features.stacksSpacing.state.value) + 1.5.dp
        val avail = (w / 2 - x0 - 4.dp).coerceAtLeast(0.dp)
        val depthK = if (depth) STACKS_DEPTH_K else 0f
        // How many spines fit in each stack before the screen's edge.
        // (Capped before it becomes an Int, so a huge screen / tiny case can't overflow it.)
        val nSide = if (depthK > 0f) {
            ((exp(depthK * (avail / pitch)) - 1f) / depthK).coerceIn(0f, 1000f).toInt() + 2
        } else (avail / pitch).coerceIn(0f, 1000f).toInt() + 2
        // (Update 488b, K1 on the Thor: the spacing slider changed nothing until the screen was rebuilt — the pitch wasn't a key.)
        val geo = remember(w, h, caseW, caseH, depthK, density, mirror, pitch, nSide) {
            with(density) {
                StacksGeo(
                    caseW, caseH, spineW, caseW.toPx(), caseH.toPx(), spineW.toPx(),
                    cx = (w / 2).toPx(), floorY = floorAt.toPx(), horizonY = (floorAt - caseH * 0.55f).toPx(),
                    x0 = x0.toPx(), pitch = pitch.toPx(), depthK = depthK, tiltDeg = if (depthK > 0f) STACKS_TILT else 0f,
                    nSide = nSide.coerceIn(1, STACKS_MAX_SIDE)
                )
            }
        }
        val stepPx by rememberUpdatedState(with(density) { (pitch * 1.6f).toPx() })

        // The room: soft light from above, the floor grid in the theme's colour, a pool of light under the middle.
        // Update 159: the room (dark back wall, shaded floor grid, light cone) is gone — it showed as a dark box with a shade
        // across the middle of the screen. The stacks stand straight on your background now.

        Box(
            Modifier.fillMaxSize().pointerInput(Unit) {
                // Swipe along the stacks: a game per step (a swipe to the left brings the next ones in from the right).
                var acc = 0f
                detectHorizontalDragGestures(onDragEnd = { acc = 0f }, onDragCancel = { acc = 0f }) { change, dx ->
                    change.consume()
                    acc += dx
                    val n = latestCount
                    if (n > 0) {
                        var target = latestFocus
                        // (Update 230, #20: with Endless on a swipe goes round past the last / first game too, like the D-pad.)
                        val wrap = latestLoop
                        while (acc <= -stepPx) { acc += stepPx; target = if (wrap) (target + 1).mod(n) else (target + 1).coerceAtMost(n - 1) }
                        while (acc >= stepPx) { acc -= stepPx; target = if (wrap) (target - 1).mod(n) else (target - 1).coerceAtLeast(0) }
                        if (target != latestFocus) {
                            if (StyleNav.zone != StyleNav.Zone.GAMES) StyleNav.leave()
                            select(target)
                        }
                    }
                }
            }
        ) {
            // (Update 156: on the endless row these are places on it; [real] is the game standing there, one key per copy.)
            val first = if (loop) lo - geo.nSide - 1 else (lo - geo.nSide - 1).coerceAtLeast(0)
            val last = if (loop) lo + geo.nSide + 2 else (lo + geo.nSide + 2).coerceAtMost(count - 1)
            val inGames = StyleNav.zone == StyleNav.Zone.GAMES
            // (Update 246, #60: the places picked before the loop — a `continue` in it made Compose give each pass its
            // own group, so a step that moved every game one place along threw them all away and built them again.)
            // (824, D557: OnceGlide - the leaving copy fades out as its next one fades in.)
            val once = rememberOnceGlide(count, loop, last - first + 1, posFn)
            for (i in (first..last).filter { i -> once.built(i, vFocus) }) {
                // (Update 218, #105: going round a short list, each game once — no copies of the same game at the sides.)
                val real = if (loop) i.mod(count) else i
                key(if (loop) "${keys[real]}#${Math.floorDiv(i, count)}" else keys[i]) {
                    // The front only for the game(s) in the middle: the one there, and the one coming in while it glides.
                    val near = i == lo || (between && i == lo + 1)
                    // In the middle the nearer of the two (going / coming) is on top; the stacks behind, the far spines last.
                    // (842: that is [order], read as they are placed; here only how far from the middle, for the reflections.)
                    val dist = if (near) 0 else abs(i - lo)
                    // (Update 230, #20: the fronts of the games a step or two from the middle are made ahead (hidden while
                    // edge-on), so a game coming in doesn't stall the glide or pop in while its front is built.)
                    val front = near || abs(i - lo) <= 2
                    StacksItem(
                        c.games[real], c.state.physicalMedia[c.games[real].stableKey], if (!front) null else if (i == vFocus) c else c.still ?: c, i, geo, posFn, near = near,
                        // Edge-on exactly in the middle the spine is a sliver: it takes no taps then (the case does).
                        spineTaps = !(i == lo && !between),
                        mirror = mirror && (near || (!lite && dist <= 12) || (lite && dist <= 3)),
                        focused = i == vFocus && inGames, tap = tap, order = order,
                        game = real, centre = i == vFocus, shown = { once.alpha(i) }
                    )
                }
            }
        }
    }
}

/** The layout's card artwork is a case look (box art, or the plain cover / spines, which stand as a case here). */
internal fun stacksCaseLook(type: CardArtType): Boolean =
    type == CardArtType.CASE || type == CardArtType.CASE_REAL || type == CardArtType.COVER

/**
 * One game on the stage: a box with its spine and its front meeting at a corner. Edge-on (in a stack) only the spine
 * shows; turning, both do; in the middle only the front. Everything that moves is read from [pos] while drawing.
 */
@Composable
private fun StacksItem(
    g: Game, physical: List<Pair<String, String>>?,
    // 842 (D137): only for a game whose front is made (null: a spine, nothing else). The home's state is a new object on every step;
    // handed to every spine it had all of them built again.
    c: StyleCtx?, i: Int, geo: StacksGeo, pos: () -> Float, near: Boolean, spineTaps: Boolean, mirror: Boolean,
    focused: Boolean, tap: (Int) -> Unit, order: (Int) -> Float,
    // Update 156: [i] is the place on the stage (it keeps counting on the endless row), [game] the game standing there,
    // [centre] whether it is the place you're on.
    game: Int, centre: Boolean, shown: () -> Float
) {
    androidx.compose.runtime.SideEffect { if (QaTrace.on) QaTrace.count("StkItem") } // (Update 492, D137: rebuilds per move)
    val onTap by rememberUpdatedState(tap)
    // (929, D137 / D965: a case standing in a stack shows its spine and nothing else, but its buffer - each turned case has one, and one for
    // its reflection - was as wide as the whole case: forty of them, about 45 MB, filled the graphics memory. As wide as the spine now, about
    // the same middle; the whole case only for those whose front is made.)
    val wide = if (c != null) geo.caseW else geo.spineW
    val widePx = if (c != null) geo.caseWPx else geo.spineWPx
    Box(
        // (Update 826, D561: the layer reaches down over the reflection. A turned layer is drawn into its own buffer, cut to its
        // size (flatTextFor3d) - the reflection, under it, was cut off: it went out for every move and popped back in at the end,
        // and the spines at the sides, always turned, never had one.)
        Modifier
            .layout { m, c0 -> val p = m.measure(c0); layout(p.width, p.height) { p.place(0, 0, order(i)) } }
            .size(wide, geo.caseH)
            .layerRoomBelow(geo.caseH * (if (mirror) STACKS_MIRROR else 0f))
            .graphicsLayer {
                val r = i - pos()
                val s = geo.scale(r)
                translationX = geo.x(r) - widePx / 2f
                translationY = geo.base(r) - geo.caseHPx
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin(0.5f, geo.caseHPx / size.height.coerceAtLeast(1f))
                rotationY = geo.tilt(r)
                cameraDistance = 12f * density
                alpha = geo.alpha(r) * shown()
                flatTextFor3d() // Update 177: drawn flat, then turned (Android 13 text cache)
            }
            .padding(bottom = geo.caseH * (if (mirror) STACKS_MIRROR else 0f))
            .stacksMirror(mirror)
    ) {
        // The spine face (always there: the stacks are made of it).
        Box(
            Modifier
                .size(geo.spineW, geo.caseH)
                .graphicsLayer {
                    val r = i - pos()
                    val th = geo.turn(r) * 90f
                    val rad = Math.toRadians(th.toDouble())
                    val cs = cos(rad).toFloat()
                    val sn = sin(rad).toFloat()
                    val left0 = (widePx - (geo.caseWPx * cs + geo.spineWPx * sn)) / 2f
                    if (r >= 0f) {
                        // Coming from (or going to) the right-hand stack: the spine on the left of the corner.
                        translationX = left0 + geo.spineWPx * sn - geo.spineWPx
                        transformOrigin = TransformOrigin(1f, 0.5f)
                        rotationY = -(90f - th)
                    } else {
                        translationX = left0 + geo.caseWPx * cs
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        rotationY = 90f - th
                    }
                    cameraDistance = 12f * density
                    alpha = if (th < 1f) 0f else 1f
                    flatTextFor3d() // Update 177: drawn flat, then turned (Android 13 text cache)
                }
                .then(if (spineTaps) Modifier.pointerInput(game) { detectTapGestures { onTap(game) } } else Modifier)
        ) {
            // (Update 503: lit like the Game shelf's spines — Settings › Game shelf › Spine depth, the same draw (SpineDepth.kt):
            // bevelled edges, the case's rounded back, a per-game tone so a packed stack doesn't look stamped. Off = as before.
            // Drawn once into the spine's own layer; the stack's movement only moves that layer.)
            GameSpine(g, physical, Modifier.fillMaxSize().spineDepth(g.stableKey.hashCode()))
        }
        // The front face: shown only while it is in (or coming into / leaving) the middle (edge-on its alpha is 0 below).
        // (Update 230, #20: made a step or two ahead ([c] is given); it takes taps and reports itself only once [near].)
        if (c != null) Box(
            Modifier
                .size(geo.caseW, geo.caseH)
                .graphicsLayer {
                    val r = i - pos()
                    val th = geo.turn(r) * 90f
                    val rad = Math.toRadians(th.toDouble())
                    val cs = cos(rad).toFloat()
                    val sn = sin(rad).toFloat()
                    val left0 = (geo.caseWPx - (geo.caseWPx * cs + geo.spineWPx * sn)) / 2f
                    if (r >= 0f) {
                        translationX = left0 + geo.spineWPx * sn
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        rotationY = th
                    } else {
                        translationX = left0 + geo.caseWPx * cs - geo.caseWPx
                        transformOrigin = TransformOrigin(1f, 0.5f)
                        rotationY = -th
                    }
                    cameraDistance = 12f * density
                    alpha = if (th > 89f) 0f else 1f
                    flatTextFor3d() // Update 177: drawn flat, then turned (Android 13 text cache)
                }
                .then(if (centre && near) Modifier.focusedCard(frame = false) else Modifier).qaLitGame(centre && near, g) // (777b: the walk reads which game is lit)
                .then(if (near) Modifier.pointerInput(game) { detectTapGestures { onTap(game) } } else Modifier)
        ) {
            StacksFront(c, g, focused, Modifier.fillMaxSize())
        }
    }
}

/**
 * The game facing you: its case (the console's case, or the game's own scanned one) for the case looks; the layout's
 * own artwork for the others. The focus ring in the accent colour while the D-pad is on the games.
 */
@Composable
internal fun StacksFront(c: StyleCtx, g: Game, focused: Boolean, modifier: Modifier) {
    androidx.compose.runtime.SideEffect { if (QaTrace.on) QaTrace.count("StkFront") } // (Update 492, D137: rebuilds per move)
    val k = g.stableKey
    val on = k == c.game?.stableKey
    val accent = ShelfTheme.accent
    val caseLook = stacksCaseLook(c.type)
    // (The Spines look: the stacks are its spines already, so the middle shows the plain cover, never a case.)
    val spines = spinesOn(c.type)
    if (caseLook && !spines && Features.stacks3d.state.value) {
        // Update 151: a real 3D case (the carousels' case drawing: its cover on the front, its spine on the side), turned a
        // little so its spine shows (Cases in 3D; off: the flat case below).
        val lane = rememberBadgeLane() // (676a: BadgeLane.kt)
        // (821, D530: the case stands on the floor with the spines beside it - a case lower than its place (PlayStation's square
        // one, a Super Nintendo box) hung in its middle, its reflection cut off from it.)
        Box(modifier.gameOrigin(k, on).rolloutItem().graphicsLayer { translationY = lane.footGap.toFloat() }.badgeTile(lane)) {
            Case3D(
                // Update 158: facing you straight on by default; turned (its spine showing) with "Turned like the others".
                g, c.cover(g), c.state.physicalMedia[k], if (PickedFacing.faces) 0f else STACKS_CASE_YAW, case3dAspect(g, false),
                Modifier.fillMaxSize().awardShine(k, focused), frame = focused, frameColor = if (EasySee.on) Color.White else accent
            )
            LaneMediaArt(lane, case3dAspect(g, false), false, Modifier.matchParentSize(), frac = 0.94f) // (Case3D's own fill)
            // (Update 202: no badge over a case front printed with its console's band — it showed twice.)
            ConsoleBadge(g.platform, packageName = g.packageName, onCase = MediaCovers.used(g.platform) != null, lane = lane)
            StacksProgress(c, g, on, lane)
        }
    } else if (caseLook && !spines && caseMarker(g.platform) != null) {
        // (Update 485, KONKR: the game's own scans also when the library hasn't handed them in yet — HomeScans, as Case3D
        // reads them — so a picked cover far off the box's shape can give way to the box scan, CaseArt.)
        val scans = c.state.physicalMedia[k] ?: HomeScans.of(k)
        val scan = typedArtFor(CardArtType.CASE, scans, c.state.screenshots[k], g.platform)
        val lane = rememberBadgeLane() // (676a)
        Box(modifier.gameOrigin(k, on).rolloutItem().graphicsLayer { translationY = lane.footGap.toFloat() }.badgeTile(lane)) { // (821, D530)
            MediaFocus(on) {
                CaseArt(
                    // (Update 173: an app without art: its icon in the case.)
                    g.platform, coverOrAppIcon(g, c.cover(g)), scan, Modifier.fillMaxSize().awardShine(k, focused), title = gameDisplayName(g.name),
                    caseModifier = Modifier.laneArt(lane).then(if (focused) Modifier.border(2.dp, accent, RoundedCornerShape(2.dp)) else Modifier).easyFrame(focused, 2.dp),
                    // (Update 240, #27/#58: the game and its scans, so a box whose template lies on its back (N64 / SNES) stands as its real 3D case when turned to its spine.)
                    spine = BoxTexture.realSpine(scans, g.platform), game = g, physical = scans
                )
            }
            // (Update 202: the case's printed band shows the console already.)
            ConsoleBadge(g.platform, packageName = g.packageName, onCase = true, lane = lane)
            StacksProgress(c, g, on, lane)
        }
    } else if (caseLook) {
        // No case for its console (or the Spines look, whose spines are the stacks already): the plain cover.
        val corner = LocalCardLook.current.cornerDp.coerceAtMost(10).dp
        val cover = c.cover(g)
        // Update 159: the cover in its own shape, standing on the floor in the middle of the case's place — it was cut to
        // that place (a tall box lost its logo) with a dark square showing round a wide one.
        androidx.compose.foundation.layout.BoxWithConstraints(modifier, contentAlignment = Alignment.BottomCenter) {
        val boxA = if (maxHeight.value > 0f) maxWidth / maxHeight else 0.7f
        val a = CoverAspects.of(cover) ?: boxA
        val w = if (a >= boxA) maxWidth else maxHeight * a
        val h = if (a >= boxA) maxWidth / a else maxHeight
        val lane = rememberBadgeLane() // (676a)
        Box(
            Modifier.size(w, h).gameOrigin(k, on)
                .then(if (focused) Modifier.styleFocus(true, corner, 0.75f, accent) else Modifier)
                .clip(uiRounded(corner)).background(placeholderBrush(g.hue)).badgeTile(lane)
        ) {
            if (cover != null) AsyncImage(
                // (Update 202: its file's flat strips trimmed first — TrimMargins.kt — so the shape noted is the art's own.)
                rememberStyleArtRequest(cover, trim = true), g.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().pixelArtwork(),
                onSuccess = { r -> r.painter.intrinsicSize.let { sz -> CoverAspects.note(cover, sz.width, sz.height) } }
            )
            else if (g.sourceType == com.shelf.launcher.data.SourceType.APP) AppIconArt(g.packageName, wide = false, modifier = Modifier.fillMaxSize())
            else if (ArtFallback.automatic()) NoArtCover(g, LocalTitleOptions.current.display(g.name), lane = lane)
            else Text(
                LocalTitleOptions.current.display(g.name), color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp,
                textAlign = TextAlign.Center, maxLines = 4, modifier = Modifier.align(Alignment.Center).padding(8.dp)
            )
            ConsoleBadge(g.platform, packageName = g.packageName, lane = lane)
            StacksProgress(c, g, on, lane)
        }
        }
    } else {
        // Cartridges / discs, wide capsules, screenshots: the layout's own artwork, with its focus effect.
        val pulse = rememberFocusPulseState(animate = focused && !LocalLiteEffects.current && LocalCardLook.current.focusEffect != com.shelf.launcher.data.FocusEffect.NONE)
        StyleArt(c, g, modifier, focused = focused, fx = if (focused) pulse else null, stand = true)
    }
}

/** The achievement chip on the game you're on (as StyleArt shows it on the other layouts' cards). */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.StacksProgress(c: StyleCtx, g: Game, on: Boolean, lane: BadgeLane?) {
    val look = LocalCardLook.current
    val at = if (on && look.achievementsOnCards) achChipAlign(look.trophyCorner) else null
    val p = if (at != null) c.progress(g) else null
    if (at != null && p != null) GameProgressChip(p.first, p.second, Modifier.align(at), at = at, lane = lane)
}

/**
 * The floor mirror: whatever the case / spine draws is drawn again upside down under its foot, fading out. Drawn from
 * one recorded copy of the picture (no second set of images), so it costs a draw, not a rebuild.
 */
private fun Modifier.stacksMirror(on: Boolean): Modifier = if (!on) this else this.drawWithCache {
    val picture = obtainGraphicsLayer()
    val reflection = obtainGraphicsLayer()
    // Its own layer, so the fade only thins the reflection, not what lies under it.
    reflection.compositingStrategy = CompositingStrategy.Offscreen
    val h = size.height
    val reflH = (h * STACKS_MIRROR).coerceAtLeast(1f)
    val fade = Brush.verticalGradient(0f to Color.White.copy(alpha = 0.32f), 1f to Color.Transparent, startY = 0f, endY = reflH)
    onDrawWithContent {
        picture.record { this@onDrawWithContent.drawContent() }
        drawLayer(picture)
        reflection.record(IntSize(size.width.roundToInt().coerceAtLeast(1), reflH.roundToInt())) {
            // Flipped about the foot: its bottom edge at the top of the reflection.
            withTransform({
                translate(0f, h)
                scale(1f, -1f, pivot = Offset.Zero)
            }) { drawLayer(picture) }
            drawRect(fade, blendMode = BlendMode.DstIn)
        }
        translate(0f, h) { drawLayer(reflection) }
    }
}

/**
 * The keys on the games: ◀ ▶ are the home screen's own (previous / next game); ▼ goes to the button bar (landing on Play)
 * or, without one, to what lies below; ▲ to what lies above.
 */
internal fun caseStacksKey(ctx: StyleKeyCtx): Boolean = when (ctx.key) {
    Key.DirectionDown -> if (StyleNav.bar.isNotEmpty()) {
        val wasThere = StyleNav.zone == StyleNav.Zone.BAR
        val handled = ctx.enterZone(StyleNav.Zone.BAR)
        // Play is what you want most from the bar: ▼ always lands on it.
        if (!wasThere && StyleNav.zone == StyleNav.Zone.BAR) StyleNav.index = StyleNav.bar.lastIndex
        handled
    } else ctx.reach(false)
    Key.DirectionUp -> if (StyleNav.top.isNotEmpty()) ctx.enterZone(StyleNav.Zone.TOP) else ctx.reach(true)
    else -> false
}

@Composable
internal fun CaseStacksSettings() {
    LongNote("Your games as stacks of spines either side of the case you're on. Your round shortcuts are a tool strip along the top, and a panel stands along the bottom with the game's name, a big clock, free storage and the number of games. Everything takes your theme's colours. Instead of the stacks: R1 › Carousel, its Arch and Box flow views. ◀ ▶ move, ▲ the tool strip, ▼ the panel's buttons (Options, Favorite, Details, Play). Tap a game to pick it, tap it again to open it, or swipe along.")
    Spacer(Modifier.height(10.dp))
    SwitchRow(
        Icons.Filled.ViewInAr, "Stacks in perspective",
        "The stacks go back into the room, the far spines smaller and higher, turned toward the middle. Off: flat, straight on.",
        Features.stacksDepth.state.value, { Features.stacksDepth.value = it }
    )
    Spacer(Modifier.height(8.dp))
    // Update 159: the loader look's parts.
    SwitchRow(
        Icons.Filled.Tune, "Tool strip",
        "Your round shortcuts as small square buttons along the top (▲ reaches them).",
        Features.stacksToolbar.state.value, { Features.stacksToolbar.value = it }
    )
    Spacer(Modifier.height(8.dp))
    SwitchRow(
        Icons.Filled.PlayArrow, "Bottom panel",
        "The game's name, a big clock, free storage and the number of games, with Options, Favorite, Details and Play (▼ reaches them).",
        Features.stacksBar.state.value, { Features.stacksBar.value = it }
    )
    Spacer(Modifier.height(8.dp))
    SwitchRow(
        Icons.Filled.WbSunny, "Mirror floor",
        "A soft reflection of the cases and spines on a glossy floor.",
        Features.stacksMirror.state.value, { Features.stacksMirror.value = it }
    )
    // Update 151.
    Spacer(Modifier.height(8.dp))
    SwitchRow(
        Icons.Filled.ViewInAr, "Cases in 3D",
        // (Update 158: it faces you by default; "The one you're on" below turns it so its spine shows.)
        "The game in the middle as a real 3D case. Off: its flat case.",
        Features.stacks3d.state.value, { Features.stacks3d.value = it }
    )
    // Update 158: the case in the middle faces you, or stands turned like the others.
    if (Features.stacks3d.state.value) {
        Spacer(Modifier.height(8.dp))
        PickedFacingChoice(note = false)
    }
}


/** Update 488 (K1): Case stacks' spine pitch factor for its Game spacing [pct] (100 = the standard pitch, 1.0). */
internal fun stacksPitchK(pct: Int): Float = (1f + (pct - 100) / 200f).coerceAtLeast(0.75f)
