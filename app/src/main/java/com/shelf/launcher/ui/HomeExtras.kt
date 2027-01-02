package com.shelf.launcher.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.abs

/*
 * Home screen extras (update 27): the games slide in when the category changes, a soft light in the colours
 * of the game you're on behind its card, and the status bar's battery as a little charge gauge.
 */

/** Which way the last category change went (+1 next, -1 previous): the slide comes from that side. */
internal object CategorySlide {
    var dir by mutableIntStateOf(1)
    /** The category on screen (set by the home screen). */
    var key by mutableStateOf("")
    /**
     * Counts L2 / R2 category steps. The slide plays only on a step: it used to follow [key], and anything
     * that rewrote the category (a library refresh while art was saving) replayed it — the row kept
     * jumping right and back.
     */
    var tick by mutableIntStateOf(0)
    fun step(direction: Int) { dir = direction; tick++; QaTrace.event("category", "step $direction tick $tick") }
    /**
     * Update 162: carousels on screen (GameCarousel) that slide their own collection along their path on a category
     * change — the slide round them ([categorySlide]) then stays still, so the two never move at once.
     */
    var pathOwners = 0

    /**
     * Update 394 (PERMANENT: a category change never visually reloads an unchanged layout): when the filter last changed
     * (monotonic ms). Written by the view model in the same call that changes the category, i.e. before the frame that shows
     * the new games, so everything that animates a change of GAME (gameSwap, riseOnChange, the per-layout info fades)
     * can tell "the game changed because the category did" and swap at once. Moving between games is unaffected.
     */
    @Volatile var changedAt = Long.MIN_VALUE / 2
    fun markChange() { changedAt = System.nanoTime() / 1_000_000L; changes++ }
    /**
     * 871 (D823, D824): counts the category changes ([markChange]). A row's own place is remembered with it (`remember(CategorySlide.changes)`):
     * the new category's row is made at its game, in the very frame that shows it - it was drawn at the last category's place first.
     */
    @Volatile var changes = 0
        private set
    /**
     * Update 396: the category swap is over as soon as YOU move to another game (`LauncherViewModel.moveFocus`). Before, the
     * 600 ms window below also swallowed the animation of the first presses after L2 / R2; it is now only the upper bound for a slow load.
     */
    fun endChange() { changedAt = Long.MIN_VALUE / 2 }
    /** True for the frames in which the games on screen are the new category's (a swap here is a category swap, never an entrance). */
    fun justChanged(): Boolean = System.nanoTime() / 1_000_000L - changedAt < 600L
}

/** For a hand-written transitionSpec (`spec@{ categoryQuiet()?.let { return@spec it }; ... }`): None while a category change swaps the games, or a button is held (851). */
internal fun <S> androidx.compose.animation.AnimatedContentTransitionScope<S>.categoryQuiet(): androidx.compose.animation.ContentTransform? =
    if (CategorySlide.justChanged() || StepPace.held()) quietSwap() else null

/** A game-info transition that is None while a category change is swapping the games in, [spec] otherwise (update 394). */
internal fun <S> androidx.compose.animation.AnimatedContentTransitionScope<S>.unlessCategoryChange(
    spec: androidx.compose.animation.AnimatedContentTransitionScope<S>.() -> androidx.compose.animation.ContentTransform
): androidx.compose.animation.ContentTransform =
    if (CategorySlide.justChanged() || StepPace.held()) quietSwap() else spec()

/**
 * 886: AnimatedContent for a game's name, facts or picture. Made anew with each category ([CategorySlide.changes], as 871's rows), so the new game's
 * content stands there in the very frame its category does: with no transition at all the last game's still lay in it for one frame (Case flow, Flip 2).
 */
@Composable
internal fun <S> GameContent(
    targetState: S, modifier: Modifier = Modifier,
    transitionSpec: androidx.compose.animation.AnimatedContentTransitionScope<S>.() -> androidx.compose.animation.ContentTransform,
    contentAlignment: androidx.compose.ui.Alignment = androidx.compose.ui.Alignment.TopStart, label: String = "gameContent", contentKey: (S) -> Any? = { it },
    content: @Composable androidx.compose.animation.AnimatedContentScope.(S) -> Unit
) {
    androidx.compose.runtime.key(CategorySlide.changes) {
        androidx.compose.animation.AnimatedContent(targetState, modifier, transitionSpec, contentAlignment, label, contentKey, content)
    }
}

/** 851: a fade of [ms] between two games' names or pictures; at once while a category change swaps them (rule 14) or a button is held. */
internal fun swapFade(ms: Int): androidx.compose.animation.core.FiniteAnimationSpec<Float> =
    if (CategorySlide.justChanged() || StepPace.held()) androidx.compose.animation.core.snap() else androidx.compose.animation.core.tween(ms)

/**
 * The games slide in from the side the category change came from (Appearance › Game row › Slide between
 * categories). Plays on each L2 / R2 step ([CategorySlide.tick]); only the drawing moves (graphicsLayer), never the layout.
 */
@Composable
internal fun Modifier.categorySlide(): Modifier {
    val tick = CategorySlide.tick
    val anim = remember { Animatable(0f) }
    // QA (V2): the step this slide has caught up with. In the frame the category changes (and the two frames the
    // slide waits) the row used to be drawn in place at full strength, then jump aside and slide back — the new games
    // flashed. Until the effect has snapped, the drawing already uses the slide's start position (StyleCrossMenu, 166).
    var seen by remember { mutableIntStateOf(tick) }
    // Update 112: Slide / Fade / Just change (Home › Animations, per layout too).
    MotionPrefs.observe()
    val kind = MotionPrefs.page()
    val on = Features.categorySlide.state.value && !LocalLiteEffects.current && kind != Features.PageAnim.NONE
    val slide = kind == Features.PageAnim.SLIDE
    LaunchedEffect(tick) {
        if (tick == seen) return@LaunchedEffect
        // (Update 162: not round a carousel that slides its games along its own path, CategorySlide.pathOwners.)
        if (!on || CategorySlide.pathOwners > 0) { seen = tick; return@LaunchedEffect }
        anim.snapTo(CategorySlide.dir.toFloat())
        seen = tick
        // (Update 207: started once the new category has been drawn — two frames on — and a little longer, so the time
        // spent making it doesn't eat the slide: it jumped part of the way, then rushed.)
        androidx.compose.runtime.withFrameNanos { }
        androidx.compose.runtime.withFrameNanos { }
        anim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
    }
    return this.graphicsLayer {
        val pending = on && CategorySlide.tick != seen && CategorySlide.pathOwners == 0 && !QaFault.on("slide_old")
        val v = if (pending) CategorySlide.dir.toFloat() else anim.value
        translationX = if (slide) v * 64.dp.toPx() else 0f
        alpha = 1f - abs(v) * (if (slide) 0.75f else 1f)
    }
}

/**
 * 874 (D827, D828): the way a layout's own games come in on a category change, for the layouts that draw it themselves: 1 or -1 (the side they
 * come from) running to 0. In the frame [key] changes in it already is at its start - the new games stood there for a frame, vanished
 * and slid in. Read it while drawing. Off with the slide itself (Home > Animations, "Slide between categories") and in Lite.
 */
@Composable
internal fun rememberCategoryIn(key: Any, ms: Int): () -> Float {
    fun side(): Float = if (CategorySlide.dir < 0) -1f else 1f
    val anim = remember { Animatable(0f) }
    var seen by remember { mutableStateOf(key) }
    MotionPrefs.observe()
    val on = Features.categorySlide.state.value && !LocalLiteEffects.current && rememberAnimationsEnabled() && MotionPrefs.page() != Features.PageAnim.NONE
    val now = androidx.compose.runtime.rememberUpdatedState(key)
    val onNow = androidx.compose.runtime.rememberUpdatedState(on)
    LaunchedEffect(key) {
        if (key == seen) return@LaunchedEffect
        if (!on) { anim.snapTo(0f); seen = key; return@LaunchedEffect }
        anim.snapTo(side())
        seen = key
        // (as categorySlide: started once the new games have been drawn)
        androidx.compose.runtime.withFrameNanos { }
        androidx.compose.runtime.withFrameNanos { }
        anim.animateTo(0f, tween(ms, easing = FastOutSlowInEasing))
    }
    return remember { { val v = anim.value; if (seen == now.value) v else if (onNow.value) side() else 0f } }
}

/**
 * A soft light in the colours of the game you're on (its cover's palette), centred behind its card and
 * following it. Draw it behind the games. Only the drawing updates as the card moves.
 */
@Composable
internal fun CoverLight(artUrl: Any?) {
    val palette = rememberArtPalette(artUrl, enabled = artUrl != null)
    val c1 by animateColorAsState(palette?.accent ?: ShelfTheme.accent, tween(600), label = "coverLight1")
    val c2 by animateColorAsState(palette?.secondary ?: ShelfTheme.colors.secondary, tween(600), label = "coverLight2")
    var origin by remember { mutableStateOf(Offset.Zero) }
    Canvas(Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }) {
        val r = FocusedCardRect.rect ?: return@Canvas
        val center = Offset(r.center.x - origin.x, r.center.y - origin.y)
        val radius = maxOf(r.width, r.height) * 1.25f + 60.dp.toPx()
        drawCircle(
            Brush.radialGradient(
                0f to c1.copy(alpha = 0.42f), 0.45f to c2.copy(alpha = 0.16f), 1f to Color.Transparent,
                center = center, radius = radius
            ),
            radius, center
        )
    }
}

/**
 * The battery as a little charge gauge: five cells in the theme's colours (red when low), a bolt over it while
 * charging. Square in the 32-bit console look.
 */
@Composable
internal fun VoltBattery(percent: Int, charging: Boolean, low: Color, outline: Color = Color.White, fill: Color? = null) {
    val accent = ShelfTheme.accent
    val second = lerpColor(accent, ShelfTheme.colors.secondary, 0.6f)
    val pixel = VoltUi.pixel
    // (Update 493: the pulse read while drawing — read here it re-ran the gauge every frame of the pulse.)
    // (682at, owner 24 Nov - option 2: the bolt breathed again for ~10 s after every press. Now, like the plain battery's light,
    // only as charging feedback - charging starting, its level changing, Voltcap back in front: two breaths at the full frame
    // rate, then eased to its steady glow and still. ChargeLight.legacy: the old rule, QA A/B only.)
    val legacyLight = ChargeLight.legacy.value
    val legacyPulse = rememberFocusPulseState(animate = charging && legacyLight)
    val boltS = remember { androidx.compose.runtime.mutableFloatStateOf(FOCUS_PULSE_REST) }
    val active = rememberIsActive()
    val may by androidx.compose.runtime.rememberUpdatedState(charging && active && rememberAnimationsEnabled() && !calmHere())
    LaunchedEffect(charging, percent, active, legacyLight) {
        if (legacyLight) return@LaunchedEffect
        if (!may) { boltS.floatValue = FOCUS_PULSE_REST; return@LaunchedEffect }
        // (from the breath's place at its steady glow: no dip first)
        val t0 = androidx.compose.runtime.withFrameMillis { it } - focusPulsePhaseMs(FOCUS_PULSE_REST)
        var ms = 0L
        while (ms < CHARGE_FEEDBACK_SWEEPS * 2200L && may) {
            ms = androidx.compose.runtime.withFrameMillis { it } - t0
            boltS.floatValue = focusPulseAt(ms)
        }
        val from = boltS.floatValue
        val e0 = androidx.compose.runtime.withFrameMillis { it }
        while (true) {
            val k = ((androidx.compose.runtime.withFrameMillis { it } - e0) / FOCUS_PULSE_SETTLE_MS.toFloat()).coerceIn(0f, 1f)
            boltS.floatValue = from + (FOCUS_PULSE_REST - from) * (k * k * (3f - 2f * k))
            if (k >= 1f) break
        }
    }
    val pulseS: androidx.compose.runtime.State<Float> = if (legacyLight) legacyPulse else boltS
    Canvas(Modifier.size(width = 26.dp, height = 13.dp)) {
        val nub = 2.5.dp.toPx()
        val w = size.width - nub
        val h = size.height
        val stroke = 1.3.dp.toPx()
        val corner = CornerRadius(if (pixel) 0f else 3.dp.toPx())
        // (Update 333: in the status bar's ink — a pale capsule's dark one.)
        drawRoundRect(outline.copy(alpha = 0.85f), topLeft = Offset(stroke / 2, stroke / 2), size = Size(w - stroke, h - stroke), cornerRadius = corner, style = Stroke(stroke))
        drawRect(outline.copy(alpha = 0.85f), topLeft = Offset(w, h * 0.3f), size = Size(nub, h * 0.4f))
        val isLow = !charging && percent < 15
        val cells = 5
        val filled = ((percent + 19) / 20).coerceIn(0, cells)
        val pad = 2.4.dp.toPx()
        val gap = 1.dp.toPx()
        val cw = (w - pad * 2 - gap * (cells - 1)) / cells
        for (i in 0 until filled) {
            val t = if (cells > 1) i / (cells - 1f) else 0f
            // (Update 334: [fill] — the status bar's ink — instead of the theme's colours, which read as a warning on warm themes.)
            val c = if (isLow) low else fill?.copy(alpha = 0.92f - 0.1f * t) ?: lerpColor(accent, second, t)
            drawRect(c, topLeft = Offset(pad + i * (cw + gap), pad), size = Size(cw, h - pad * 2))
        }
        if (charging) {
            val bw = h * 0.55f; val bh = h * 0.95f
            val x0 = (w - bw) / 2; val y0 = (h - bh) / 2
            drawPath(Path().apply {
                moveTo(x0 + bw * 0.62f, y0); lineTo(x0 + bw * 0.05f, y0 + bh * 0.58f); lineTo(x0 + bw * 0.46f, y0 + bh * 0.58f)
                lineTo(x0 + bw * 0.34f, y0 + bh); lineTo(x0 + bw * 0.95f, y0 + bh * 0.38f); lineTo(x0 + bw * 0.54f, y0 + bh * 0.38f); close()
            }, outline.copy(alpha = 0.6f + 0.4f * pulseS.value))
        }
    }
}

/**
 * A light blur of the background (and a soft shade) only behind the games, their names and the categories —
 * [band] in root pixels — fading out above and below so there's no hard edge. [strength] 1..100. Android 12+
 * blurs; older versions (and [liteBlur]) get just the soft shade. [backdrop] redraws the background to blur.
 */
@Composable
internal fun SoftRowBlur(
    band: androidx.compose.ui.geometry.Rect, strength: Int, liteBlur: Boolean,
    /** 949 (D1040): the game has a picture of its own. Without one its console is drawn there - softened, it was a grey smear; then only the shade. */
    picture: Boolean = true,
    backdrop: @Composable () -> Unit
) {
    val k = strength / 100f
    // (fades with the picture under it, so stepping between a game with and one without a picture has no jump)
    val soft = androidx.compose.animation.core.animateFloatAsState(if (picture) 1f else 0f, androidx.compose.animation.core.tween(170), label = "rowSoft")
    val drawn by androidx.compose.runtime.remember { androidx.compose.runtime.derivedStateOf { soft.value > 0.01f } }
    val canBlur = !liteBlur && android.os.Build.VERSION.SDK_INT >= 31
    val feather = with(androidx.compose.ui.platform.LocalDensity.current) { 46.dp.toPx() }
    fun mask(w: Float, h: Float): Brush = softBandBrush(band, w, h, feather, Color.Black)
    if (canBlur && drawn) {
        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxSize()
                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen; alpha = soft.value }
                .drawWithContent {
                    drawContent()
                    drawRect(mask(size.width, size.height), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                }
                .blur((6f + 18f * k).dp, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle)
        ) { backdrop() }
    }
    // The soft shade on top of it (the only part on older Android).
    Canvas(Modifier.fillMaxSize()) {
        val m = mask(size.width, size.height)
        drawRect(m, alpha = (if (canBlur) 0.22f + 0.16f * (1f - soft.value) else 0.38f) * (0.4f + 0.6f * k))
    }
}

/**
 * A soft mask for the game-UI band: [color] over [band] (root pixels), fading out over [feather] instead of
 * a hard edge. A band that starts at the left edge (Hero layout) fades out to the right, a row band fades
 * out above and below. Edges that touch the screen edge stay solid to the edge.
 */
internal fun softBandBrush(band: androidx.compose.ui.geometry.Rect, w: Float, h: Float, feather: Float, color: Color): Brush {
    val ww = w.coerceAtLeast(1f)
    val hh = h.coerceAtLeast(1f)
    val clear = color.copy(alpha = 0f)
    val sideBand = band.top <= 0.5f && band.bottom >= hh - 0.5f && band.right < ww - 0.5f
    return if (sideBand) {
        val inR = (band.right / ww).coerceIn(0f, 1f)
        val outR = ((band.right + feather * 2.5f) / ww).coerceIn(inR, 1f)
        Brush.horizontalGradient(0f to color, inR to color, outR to clear, 1f to clear, startX = 0f, endX = ww)
    } else {
        val topIn = (band.top / hh).coerceIn(0f, 1f)
        val botIn = (band.bottom / hh).coerceIn(topIn, 1f)
        val top = ((band.top - feather) / hh).coerceIn(0f, topIn)
        val bot = ((band.bottom + feather) / hh).coerceIn(botIn, 1f)
        val stops = ArrayList<Pair<Float, Color>>()
        // Touching the screen edge: solid right up to it.
        if (band.top <= 0.5f) stops += 0f to color else { stops += 0f to clear; stops += top to clear; stops += topIn to color }
        if (band.bottom >= hh - 0.5f) stops += 1f to color else { stops += botIn to color; stops += bot to clear; stops += 1f to clear }
        Brush.verticalGradient(*stops.toTypedArray(), startY = 0f, endY = hh)
    }
}

/** The background blurred only inside the soft game-UI band (Theme look › Blur area: Game UI only). */
@Composable
internal fun SoftBandBlur(band: androidx.compose.ui.geometry.Rect, radius: androidx.compose.ui.unit.Dp, backdrop: @Composable () -> Unit) {
    val feather = with(androidx.compose.ui.platform.LocalDensity.current) { 46.dp.toPx() }
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize()
            .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(softBandBrush(band, size.width, size.height, feather, Color.Black), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
            }
            .blur(radius, androidx.compose.ui.draw.BlurredEdgeTreatment.Rectangle)
    ) { backdrop() }
}

/**
 * Text under a 3D turn (rotationX / rotationY, i.e. perspective) can't be reused by Android's renderer: every frame
 * adds a new cached copy and the cache clean-up gets slower and slower until the app stops answering (seen on the
 * Thor, Android 13). Call last in a graphicsLayer block: a turned layer is then drawn flat into its own buffer and
 * only that picture is turned.
 */
internal fun androidx.compose.ui.graphics.GraphicsLayerScope.flatTextFor3d() {
    if (rotationX != 0f || rotationY != 0f) compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
}

/**
 * Update 826: makes the layers after this [extra] taller at the bottom without changing the room it takes in its parent, for what
 * is drawn under it (a thickness, a reflection): a turned layer ([flatTextFor3d]) is cut to its own size. Put `padding(bottom = extra)`
 * after the graphicsLayer, and turn about the middle / foot of the real part.
 */
internal fun androidx.compose.ui.Modifier.layerRoomBelow(extra: androidx.compose.ui.unit.Dp): androidx.compose.ui.Modifier = this.layout { m, c ->
    val e = extra.roundToPx()
    val p = m.measure(c.copy(minHeight = if (c.hasFixedHeight) c.maxHeight + e else c.minHeight, maxHeight = if (c.hasBoundedHeight) c.maxHeight + e else c.maxHeight))
    layout(p.width, (p.height - e).coerceAtLeast(0)) { p.place(0, 0) }
}

/**
 * Update 398: the transition of a swap that must be instant (a category change). A plain None / None keeps the OLD content on
 * screen, fully opaque, for the first frame next to the new one (the Pocket Quest info showed two titles overlapped for a frame);
 * a snap fade drops the old content and shows the new one in that same frame.
 */
internal fun quietSwap(): androidx.compose.animation.ContentTransform =
    androidx.compose.animation.fadeIn(androidx.compose.animation.core.snap()) togetherWith androidx.compose.animation.fadeOut(androidx.compose.animation.core.snap())
