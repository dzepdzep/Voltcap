package com.shelf.launcher.ui

import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Close
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.ArtOverride
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.CardSize
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.abs
import kotlin.math.floor

/*
 * The Tile-style home screen (Appearance › Home layout): one row of big
 * square tiles, the name of the game you're on written above its tile in the
 * accent colour, a thick glowing ring around it, and a pill of round shortcut
 * buttons under the row. The selection moves across the visible tiles and the
 * row only scrolls when it reaches an edge, like a console home menu.
 * Wide capsules never appear here.
 */

/** Tile side as a share of the screen height, per Card size. */
private fun tileFraction(size: CardSize): Float = when (size) {
    CardSize.SMALL -> 0.29f
    CardSize.MEDIUM -> 0.34f
    CardSize.LARGE -> 0.40f
}

/** Tile home size (Appearance › Game row › Tile size), 1 = the Card size default. Name, round buttons and pills follow it. */
internal val LocalTileScale = androidx.compose.runtime.staticCompositionLocalOf { 1f }

/**
 * Update 480 (D257, owner: "about 45 % empty at the bottom is excessive"): extra tile height when the tiles sit in the middle
 * with nothing under them (no round buttons) — the row takes some of that room (still ≥ ~4 across, never over two thirds of
 * the screen) and [TileInfoStrip] the rest. 1 = as before.
 */
internal val LocalTileRoom = androidx.compose.runtime.staticCompositionLocalOf { 1f }

/** Geometry of the row, shared by the tiles, the name above them and the touch handling. */
internal class TileRowMetrics(
    val tile: Dp,
    val spacing: Dp,
    val start: Dp,
    val visible: Int
) {
    val stride: Dp get() = tile + spacing
}

@Composable
internal fun tileRowMetrics(size: CardSize): TileRowMetrics {
    val screen = screenSizeDp()
    // Never so big that fewer than four tiles fit across.
    val scale = LocalTileScale.current
    // (Update 317an, Toni: "move them completely to the edge of the screen": the row starts at the screen's left edge —
    // just the focus ring's room — instead of 6.5 % in.)
    // (Update 317as, Toni: "with the coloured frame the frame seems cut off": the frame and its glow reach ~12 dp out from
    // the tile, a little more with the lift — 22 dp in now, so all of it shows.)
    val start = 22.dp
    val byHeight = screen.height * tileFraction(size) * scale * LocalTileRoom.current
    // (Update 488, K1: Layout options › Game spacing scales the gap; 100 % is the standard one.)
    val gapK = com.shelf.launcher.data.Features.tilesSpacing.state.value / 100f
    val spacingFor = { t: Dp -> maxOf(10.dp, t * 0.075f) * gapK }
    // At the default size at least ~4 tiles fit across; bigger sizes may show fewer (never under ~1.6),
    // and never taller than about two thirds of the screen.
    val across = (4.2f / scale).coerceIn(1.6f, 4.2f)
    val maxByWidth = minOf((screen.width - start * 2 - spacingFor(byHeight) * 3) / across, screen.height * 0.62f)
    // Layout options › Games across the screen: exactly that many tiles across (capped at two thirds of the height).
    val n = com.shelf.launcher.data.Features.rowGamesFor(com.shelf.launcher.data.HomeLayout.TILES)
    val tile = if (n > 0) minOf((screen.width - start * 2) / (n + 0.075f * gapK * (n - 1)), screen.height * 0.62f)
        else minOf(byHeight, maxByWidth)
    val spacing = spacingFor(tile)
    val visible = floor(((screen.width - start * 2 + spacing) / (tile + spacing)).toDouble()).toInt().coerceAtLeast(1)
    return TileRowMetrics(tile, spacing, start, visible)
}

/**
 * Where the focused game's name sits on the tile home, shared with the category label so the two
 * always line up — the name follows the selected tile (it moves across the row with the default
 * "Edges" setting, and the row isn't always exactly centred on screen), and a label pinned to the
 * screen edge or centre drifted away from it.
 */
@androidx.compose.runtime.Stable
internal class TileNameAnchor {
    internal var nameX by mutableStateOf<Animatable<Float, androidx.compose.animation.core.AnimationVector1D>?>(null)
    internal var scroll by mutableStateOf<Animatable<Float, androidx.compose.animation.core.AnimationVector1D>?>(null)
    internal var metrics by mutableStateOf<TileRowMetrics?>(null)
    /** -1 left edge, 0 centred on the tile, 1 right edge. */
    internal var align by mutableStateOf(-1)
    /** How many lines the focused game's name takes (1 or 2): with one, the category moves down to it. */
    internal var nameLines by mutableStateOf(1)

    /**
     * The x (px) at which something [widthPx] wide starts when lined up like the game name, kept
     * 8 dp inside the screen; null until the row has been laid out. Read it in a layout block: it
     * follows the row's slide frame by frame.
     */
    fun startPx(density: androidx.compose.ui.unit.Density, widthPx: Int, screenWidthPx: Float, inset: Dp = 0.dp): Float? = with(density) {
        val m = metrics ?: return null
        val nx = nameX?.value ?: return null
        val sc = scroll?.value ?: return null
        val tileX = (m.start.value + nx - sc).dp.toPx()
        val tileW = m.tile.toPx()
        val x = when (align) {
            0 -> tileX + tileW / 2f - widthPx / 2f
            1 -> tileX + tileW - widthPx
            else -> tileX + 2.dp.toPx() - inset.toPx()
        }.let { if (align == 1) it + inset.toPx() else it }
        x.coerceIn(8.dp.toPx() - inset.toPx(), maxOf(8.dp.toPx(), screenWidthPx - widthPx - 8.dp.toPx()))
    }
}

/**
 * Places this (full-width) item's content on the [TileNameAnchor] line; plain start until it's known.
 * [inset]: how far the content's own backdrop pushes its text in, so the text (not the pill) lines up with the name.
 */
internal fun Modifier.onTileNameLine(anchor: TileNameAnchor, screenWidthPx: Float, inset: Dp = 0.dp): Modifier = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minWidth = 0))
    val w = if (constraints.hasBoundedWidth) constraints.maxWidth else p.width
    val density: androidx.compose.ui.unit.Density = this
    layout(w, p.height) {
        val x = anchor.startPx(density, p.width, screenWidthPx, inset) ?: 0f
        p.place(x.toInt(), 0)
    }
}

/**
 * The row of square tiles with the focused game's name above it. [focusedIndex]
 * is the game you're on; taps pick a tile (tapping the picked one opens it),
 * horizontal swipes step through the row.
 */
@Composable
internal fun TileHomeRow(
    /** When each game was last played (Living Library). */
    lastPlayedAt: Map<String, Long> = emptyMap(),
    games: List<Game>,
    art: Map<String, GameArt>,
    artOverrides: Map<String, ArtOverride>,
    focusedIndex: Int,
    raProgress: Map<String, RaGameProgress>,
    favorites: Set<String>,
    cardArtType: CardArtType,
    cardSize: CardSize,
    /** Selection is on the shortcut buttons: the ring dims, the name stays. */
    dimmed: Boolean,
    onFocus: (Int) -> Unit,
    onOpen: (Game) -> Unit,
    physicalMedia: Map<String, List<Pair<String, String>>> = emptyMap(),
    screenshots: Map<String, List<String>> = emptyMap(),
    /** Mastered / completed games (they shimmer like on the classic row). */
    awards: Map<String, com.shelf.launcher.data.RaAward> = emptyMap(),
    /** The game's name under the tiles instead of above (tiles at the top of the screen). */
    nameBelow: Boolean = false,
    /** Where the selected tile sits. */
    focusAnchor: com.shelf.launcher.data.TileFocus = com.shelf.launcher.data.TileFocus.EDGES,
    /** Shared with the category label so it sits exactly where the name does. */
    nameAnchor: TileNameAnchor? = null,
    /** Where the tiles start (root px), for "Whole picture" (the hero ends right above them). */
    onTilesTop: ((Float) -> Unit)? = null,
    /** QA: the tiles' own middle (root y), for Middle placement — the name line above them isn't part of it. */
    onTilesMid: ((Float) -> Unit)? = null,
    /** Asks for a game's box / label scans (only for the few games around the focus). */
    onNeedPhysical: (Game) -> Unit = {},
    /** Asks for a game's screenshots (Screenshot card art). */
    onNeedScreenshots: (Game) -> Unit = {},
    /** Update 156: Endless (R1) — the tiles go round (the first games again after the last); the view model's D-pad
     *  step ([loopTick] / [loopStep]) tells the row which way a step went. */
    loop: Boolean = LocalCardLook.current.loopRow,
    loopTick: Int = 0,
    loopStep: Int = 0
) {
    com.shelf.launcher.Breadcrumbs.mark("TileHomeRow")
    // "Carousel look" (Appearance › Game row): the tile you're on in the middle, the next ones each side smaller,
    // tucked behind it and optionally turned away (Carousel); the name sits centred over it.
    val carousel = com.shelf.launcher.data.HomeLayout.TILES.name in com.shelf.launcher.data.Features.carouselLayouts.state.value
    @Suppress("NAME_SHADOWING") val focusAnchor = if (carousel) com.shelf.launcher.data.TileFocus.CENTER else focusAnchor
    val m0 = tileRowMetrics(cardSize)
    // Update 156: going round needs two games at least.
    // (824, D557, owner: "when it's only 2 or a bit more games, like skips back and forward": moving to the edges, a row that shows
    // all its games has nowhere to go round to - the tiles changed places under the highlight and crept along the screen a tile a
    // press. They stand still now and the highlight walks them, round the ends too. Fill the row on goes round as before.)
    val looping = loop && games.size >= 2 && !(focusAnchor == com.shelf.launcher.data.TileFocus.EDGES &&
        games.size <= m0.visible && !com.shelf.launcher.data.Features.endlessFill.state.value)
    val wraps by rememberUpdatedState(loop && games.size >= 2) // (a swipe goes round past the ends either way, like the D-pad)
    // Box / label scans (and screenshots) for the tiles around the one you're on, after the selection rests a
    // moment, one at a time — as the other layouts do (the lookups are remembered by the view model).
    androidx.compose.runtime.LaunchedEffect(focusedIndex, cardArtType, games.size) {
        val shots = cardArtType == CardArtType.SCREENSHOT
        if (!shots && !cardArtType.wantsMedia()) return@LaunchedEffect
        kotlinx.coroutines.delay(150)
        for (i in intArrayOf(focusedIndex, focusedIndex + 1, focusedIndex - 1, focusedIndex + 2, focusedIndex - 2, focusedIndex + 3)) {
            // Update 156: going round, the games past either end are the ones from the other end.
            val g = (if (looping) games.getOrNull(i.mod(games.size)) else games.getOrNull(i)) ?: continue
            if (shots) { if (!screenshots.containsKey(g.stableKey)) { onNeedScreenshots(g); kotlinx.coroutines.delay(100) } }
            else if (!physicalMedia.containsKey(g.stableKey)) { onNeedPhysical(g); kotlinx.coroutines.delay(100) }
        }
    }
    val seenAll by com.shelf.launcher.data.AchievementSeen.all.collectAsState()
    val hiddenMedia = LocalHiddenMedia.current
    // Games from several consoles: box art is the plain cover, the same size on every tile.
    val mixedRow = remember(games) { mixedConsoles(games) }
    // "Box art · real sizes": every case against the biggest one in the row.
    val realRef = remember(games, cardArtType) { realCaseRef(cardArtType, games) }
    // (Update 317as, Toni: "with Endless the games still don't show at the literal edge of the screen on the left": the row
    // started right at the edge, so the game before was all off the screen. With Endless (moving to the edges) the row
    // starts 30 % of a tile in: the game before shows cut by the screen's left edge, as the next ones are on the right.)
    val screenW = screenSizeDp().width
    val m = if (looping && focusAnchor == com.shelf.launcher.data.TileFocus.EDGES) {
        val start = m0.tile * 0.3f + m0.spacing
        TileRowMetrics(m0.tile, m0.spacing, start, ((screenW - start - m0.start + m0.spacing) / m0.stride).toInt().coerceAtLeast(1))
    } else m0
    val strideDpValue = m.stride.value
    if (games.isNotEmpty()) {
        val n = games.size
        val focus = focusedIndex.coerceIn(0, n - 1)
        // Update 156: the tile you're on, on the endless row when Endless is on (the games repeat both ways, so last ->
        // first slides one tile on like any step); with Endless off it is just [focus].
        val loopTap = remember { LoopTap() }
        val vFocus = rememberLoopPlace(focus, n, looping, loopTick, loopStep, games, loopTap)
        // First fully visible tile: moves only when the selection reaches an edge.
        val window = remember(n, m.visible) { intArrayOf(0) }
        var first = window[0]
        if (vFocus < first) first = vFocus
        if (vFocus > first + m.visible - 1) first = vFocus - m.visible + 1
        if (!looping) first = first.coerceIn(0, maxOf(0, n - m.visible))
        window[0] = first
        var rowWidth by remember { mutableStateOf(0.dp) }
        val rowDensity = LocalDensity.current
        // Where the game you're on sits (Appearance › Game row): moving only at the edges (default),
        // or held at the left, the middle or the right with the row sliding under it.
        val anchorFirst: Float = when (focusAnchor) {
            com.shelf.launcher.data.TileFocus.EDGES -> first.toFloat()
            com.shelf.launcher.data.TileFocus.LEFT -> vFocus.toFloat()
            // Exactly in the middle of the screen, so the name, the category and the round buttons
            // (all centred) line up with it.
            // Measured on the row itself (not the display's size, which can leave out the navigation
            // bar's room and put the "middle" left of the real middle).
            com.shelf.launcher.data.TileFocus.CENTER -> tileCenterAnchor(vFocus, (if (rowWidth > 0.dp) rowWidth else screenSizeDp().width).value, m.tile.value, m.start.value, m.stride.value)
            com.shelf.launcher.data.TileFocus.RIGHT -> (vFocus - m.visible + 1).toFloat()
        }
        // (Update 156: going round, the tiles before the first game are the last ones, so the row may start before it.)
        if (focusAnchor != com.shelf.launcher.data.TileFocus.EDGES) first = if (looping) floor(anchorFirst).toInt() else anchorFirst.toInt().coerceAtLeast(0)

        // Scroll position in dp. A long jump (wrapping from the last game to the
        // first) snaps instead of racing past the whole library.
        val scroll = remember(CategorySlide.changes) { Animatable(anchorFirst * strideDpValue) }
        // Update 369: the row's width is measured after the first frame; the middle anchor moved with it, and the row then
        // glided a few dp from the first guess to the real middle on opening. A new width snaps instead.
        val lastRowWidth = remember { floatArrayOf(rowWidth.value) }
        LaunchedEffect(anchorFirst, strideDpValue) {
            val target = anchorFirst * strideDpValue
            val resized = abs(rowWidth.value - lastRowWidth[0]) > 0.5f
            lastRowWidth[0] = rowWidth.value
            if (tileScrollSnaps(target, scroll.value, strideDpValue, m.visible, resized)) scroll.snapTo(target)
            else scroll.glideOn(target, edgeSpring(dockMotion()))
        }
        // The name follows the ring with the same motion as the row.
        // (Update 156: on the endless row's place, so going round glides one tile like any step.)
        val nameX = remember(CategorySlide.changes) { Animatable(vFocus * strideDpValue) }
        LaunchedEffect(vFocus, strideDpValue) {
            val target = vFocus * strideDpValue
            if (abs(target - nameX.value) > strideDpValue * (m.visible + 1)) nameX.snapTo(target)
            else nameX.glideOn(target, edgeSpring(dockMotion()))
        }

        if (nameAnchor != null) {
            nameAnchor.nameX = nameX
            nameAnchor.scroll = scroll
            nameAnchor.metrics = m
            nameAnchor.align = when (focusAnchor) {
                com.shelf.launcher.data.TileFocus.CENTER -> 0
                com.shelf.launcher.data.TileFocus.RIGHT -> 1
                else -> -1
            }
        }

        // Thumbnails around the focus (see ArtRequests.thumbRequest): fast scrolling shows these instead
        // of empty tiles while the sharp art decodes.
        val thumbContext = LocalContext.current
        LaunchedEffect(focus / 6, n, cardArtType) {
            val reach = if (com.shelf.launcher.device.MemoryBudget.small(thumbContext)) 10 else 16
            val urls = ((focus - reach)..(focus + reach)).mapNotNull { i ->
                // Update 156: going round, the games past either end are the ones from the other end.
                val game = (if (looping) games.getOrNull(i.mod(n)) else games.getOrNull(i)) ?: return@mapNotNull null
                val o = artOverrides[game.stableKey]
                val a = art[game.stableKey]
                val gArt = artForGame(cardArtType, game.platform, hiddenMedia, mixedRow, gameKey = game.stableKey)
                cardArtUrl(gArt, false, o?.cover ?: a?.gridUrl, o?.wide ?: a?.wideGridUrl, o?.hero ?: a?.heroUrl,
                    typedArtFor(gArt, physicalMedia[game.stableKey], screenshots[game.stableKey], game.platform, game.stableKey))
            }
            val handles = prefetchThumbs(thumbContext, urls)
            try { kotlinx.coroutines.awaitCancellation() } finally {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { kotlinx.coroutines.delay(1500) }
                handles.forEach { it.dispose() }
            }
        }

        val currentFocus by rememberUpdatedState(focus)
        val currentOnFocus by rememberUpdatedState(onFocus)
        val currentCount by rememberUpdatedState(n)
        val focusedGame = games[focus]
        val titles = LocalTitleOptions.current

        val screenWidthPx = with(LocalDensity.current) { (if (rowWidth > 0.dp) rowWidth else screenSizeDp().width).toPx() }
        Column(Modifier.fillMaxWidth().categorySlide().onSizeChanged { rowWidth = with(rowDensity) { it.width.toDp() } }) {
            val nameLine: @Composable () -> Unit = {
            // The game's name, right above its tile, in the accent colour.
            val ts = LocalTileScale.current
            // Two lines for long names (never "…" after a few words); lined up with the categories:
            // centred on the tile when the selection sits in the middle, its right edge when it sits
            // at the right, its left edge otherwise.
            val align = when (focusAnchor) {
                com.shelf.launcher.data.TileFocus.CENTER -> 0
                com.shelf.launcher.data.TileFocus.RIGHT -> 1
                else -> -1
            }
            // One-line names take one line's room (the category above moves down to them — no gap);
            // the room for the second line goes above the category instead (see LauncherScreen), so the
            // row itself never jumps.
            // (Under the tiles it keeps both lines' room: the round buttons below must not move.)
            // Lines counted with no height limit (the box's own height must not decide it).
            val shownName = titles.display(focusedGame.name)
            val measurer = androidx.compose.ui.text.rememberTextMeasurer()
            val textStyle = uiFontStyle().merge(
                androidx.compose.ui.text.TextStyle(fontSize = 15.sp * ts, lineHeight = 18.sp * ts, fontWeight = FontWeight.SemiBold)
            )
            // 940 (D1010, owner 1 Jan: "fixed size, so they don't change"): over the tiles the name is one line, as wide as the screen has room for. Its
            // width of 2.4 tiles sent a long one onto a second line, and that pushed the categories up for that game and down again for the next.
            val nameRoom = with(LocalDensity.current) { if (nameBelow) maxOf(m.tile * 2.4f, 220.dp) else maxOf(screenWidthPx.toDp() - 16.dp, 220.dp) }
            val nameMost = if (nameBelow) 2 else 1
            val maxNamePx = with(LocalDensity.current) { nameRoom.roundToPx() }
            val measuredLines = remember(shownName, textStyle, maxNamePx) {
                measurer.measure(
                    shownName,
                    textStyle,
                    maxLines = nameMost,
                    constraints = androidx.compose.ui.unit.Constraints(maxWidth = maxNamePx)
                ).lineCount.coerceIn(1, 2)
            }
            // (Update 362, Thor: "game names spawn in when moving": the name's auto-sizing text drew nothing for ~5 frames
            // after each change while it fitted itself. The size that fits two lines is worked out here in one go instead.)
            val fitSp = remember(shownName, textStyle, maxNamePx) {
                var fs = 15f
                while (fs > 11f) {
                    val r = measurer.measure(
                        shownName, textStyle.merge(androidx.compose.ui.text.TextStyle(fontSize = fs.sp * ts, lineHeight = (fs * 1.2f).sp * ts)),
                        maxLines = nameMost, constraints = androidx.compose.ui.unit.Constraints(maxWidth = maxNamePx)
                    )
                    if (!r.hasVisualOverflow) break
                    fs -= 1f
                }
                fs
            }
            if (nameAnchor != null) androidx.compose.runtime.SideEffect { nameAnchor.nameLines = measuredLines }
            val lines = if (nameBelow) 2 else measuredLines
            // Tall enough for the lines at the system's font size too (a bigger font pushed the name up
            // over the category label).
            val lineDp = with(LocalDensity.current) { (18.sp * ts).toDp() }
            val boxH = if (lines == 1) maxOf(24.dp * ts, lineDp + 7.dp) /* (848, x1.3: a pixel short - a whole name slid) */ else maxOf(46.dp * ts, lineDp * 2 + 10.dp)
            val nameBarColor = ShelfTheme.accent
            // (523y: the game's name over the tiles fades with the row under a row-style window - the window shows the name itself.)
            var nameTop by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
            Box(Modifier.fillMaxWidth().height(boxH).onGloballyPositioned { val y = it.localToRoot(androidx.compose.ui.geometry.Offset.Zero).y; if (y != nameTop) nameTop = y }.then(if (ActiveWinMotion.value != com.shelf.launcher.data.Features.WinMotion.NONE)
                Modifier.graphicsLayer { alpha = RowReveal.sharedAlpha() } else Modifier)) {
                // (758a, rule 11: FullText - still sized in one go above (autoFit off, no pop-in) inside the fixed name box
                // (reserve off, the tile row never moves); a name too long for two lines at 11 sp slides along one line.)
                FullText(
                    shownName,
                    // (0.6.17: white with a bar in the theme's colour under it — the name in the theme's colour vanished on
                    // pictures of the same colour.)
                    color = Color.White,
                    fontSize = fitSp.sp * ts,
                    lineHeight = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Em),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = nameMost,
                    autoFit = false, reserve = false,
                    textAlign = when (align) { 0 -> androidx.compose.ui.text.style.TextAlign.Center; 1 -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start },
                    style = nameTextStyle(com.shelf.launcher.data.NameBackdrop.SHADOW),
                    modifier = Modifier
                        .align(if (nameBelow) Alignment.TopStart else Alignment.BottomStart)
                        // The next game's name rises into place (update 108).
                        // (Update 362, Thor: "game names spawn in when moving" — it faded from nothing over 320 ms while the row
                        // slid, so it looked blank and then popped in. Now it never drops below half and settles in 180 ms.)
                        .riseOnChange(focusedGame.stableKey, floor = 0.5f, ms = 180)
                        .padding(bottom = if (nameBelow) 0.dp else 6.dp, top = if (nameBelow) 4.dp else 0.dp)
                        .widthIn(max = nameRoom)
                        .layout { measurable, constraints ->
                            // (940, D1011: up to the parts you put beside it)
                            val parts = partsNamesKeepFrom()
                            val edge = 8.dp.toPx()
                            val (from, to) = if (parts.isEmpty()) edge to screenWidthPx - edge else PartRects.nameStretch(
                                androidx.compose.ui.geometry.Rect(edge, nameTop, screenWidthPx - edge, nameTop + boxH.toPx()), parts,
                                (m.start.value + nameX.value - scroll.value).dp.toPx(), gap = 10.dp.toPx(), least = NAME_LEAST.toPx(), touch = 3.dp.toPx())
                            val p = measurable.measure(constraints.copy(minWidth = 0, maxWidth = if (parts.isEmpty()) constraints.maxWidth else minOf(constraints.maxWidth, (to - from).toInt())))
                            layout(p.width, p.height) {
                                val tileX = (m.start.value + nameX.value - scroll.value).dp.toPx()
                                val tileW = m.tile.toPx()
                                val x = when (align) {
                                    0 -> tileX + tileW / 2f - p.width / 2f
                                    1 -> tileX + tileW - p.width
                                    else -> tileX + 2.dp.toPx()
                                }
                                p.place(x.coerceIn(from, maxOf(from, to - p.width)).toInt(), 0)
                            }
                        }
                        // (Sprint 527, owner's same-frame comparison: the name was still faint on a near-white clip - over a
                        // background clip it takes the same soft local scrim as the pills and the status bar. After the
                        // placement above: Flip 2 t527l, drawn before it the scrim sat ~70 px left of the name it was for.)
                        .then(if (ClipBackdrop.on) Modifier.videoTextScrim() else Modifier)
                        .drawBehind {
                            val barW = nameBarWidth(size.width, 28.dp.toPx())
                            val barH = 2.5.dp.toPx()
                            val bx = when (align) { 0 -> (size.width - barW) / 2f; 1 -> size.width - barW; else -> 2.dp.toPx() }
                            drawRoundRect(
                                nameBarColor, androidx.compose.ui.geometry.Offset(bx, size.height + 2.dp.toPx()),
                                androidx.compose.ui.geometry.Size(barW, barH), androidx.compose.ui.geometry.CornerRadius(barH / 2f)
                            )
                        }
                )
            }
            }
            if (!nameBelow) nameLine()
            val ringPx = with(LocalDensity.current) { 8.dp.toPx() }
            Box(
                Modifier
                    .fillMaxWidth()
                    // Room for the ring outside the tiles.
                    .height(m.tile + 16.dp)
                    // Held at the left or the right: the game you're on is the last thing seen on that side — the tiles
                    // that went past it slide away behind that edge instead of showing beside it.
                    .then(
                        if (focusAnchor == com.shelf.launcher.data.TileFocus.LEFT || focusAnchor == com.shelf.launcher.data.TileFocus.RIGHT) {
                            val leftHeld = focusAnchor == com.shelf.launcher.data.TileFocus.LEFT
                            Modifier.drawWithContent {
                                val ring = 8.dp.toPx()
                                val edge = if (leftHeld) m.start.toPx() - ring
                                else m.start.toPx() + (m.visible - 1) * m.stride.toPx() + m.tile.toPx() + ring
                                clipRect(left = if (leftHeld) edge else 0f, right = if (leftHeld) size.width else edge) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                        } else Modifier
                    )
                    // (QA pass 3, D30: the tiles' middle as an alignment line, read by Middle placement in the SAME layout pass —
                    // measured after placing, it arrived a frame late whenever the name above the tiles changed height:
                    // the row jumped ~15 px for one frame on a move.)
                    .layout { m, c ->
                        val pl = m.measure(c)
                        layout(pl.width, pl.height, mapOf(TilesMidLine to pl.height / 2, TilesTopLine to 0)) { pl.place(0, 0) }
                    }
                    .then(
                        if (onTilesTop != null || onTilesMid != null) Modifier.onGloballyPositioned {
                            // The tiles themselves start 8 dp in (the ring's room).
                            onTilesTop?.invoke(it.positionInRoot().y + ringPx)
                            onTilesMid?.invoke(it.positionInRoot().y + it.size.height / 2f)
                        } else Modifier
                    )
                    .pointerInput(strideDpValue, looping) {
                        val stepPx = m.stride.toPx()
                        var accumulated = 0f
                        var target = 0
                        detectHorizontalDragGestures(
                            onDragStart = { accumulated = 0f; target = currentFocus },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                accumulated += dragAmount
                                while (accumulated <= -stepPx) {
                                    accumulated += stepPx
                                    // (Update 226, #105: with Endless on, a swipe goes round past the last game too.)
                                    target = if (wraps) (target + 1).mod(currentCount) else (target + 1).coerceAtMost(currentCount - 1)
                                    currentOnFocus(target)
                                }
                                while (accumulated >= stepPx) {
                                    accumulated -= stepPx
                                    target = if (wraps) (target - 1).mod(currentCount) else (target - 1).coerceAtLeast(0)
                                    currentOnFocus(target)
                                }
                            }
                        )
                    }
            ) {
                // Only the tiles that can be on screen (plus one page either side,
                // so scrolling in from the neighbours never shows a gap).
                // (Update 137: a carousel packs them closer — as many as reach past the screen's edges.)
                val reach = if (carousel) Carousel.flatReach(m.tile.value, screenSizeDp().width.value / 2f) else 0
                // (Update 156: going round, [i] is a place on the endless row: game i mod n, each copy its own key.)
                val from = minOf(first - m.visible, vFocus - reach).let { if (looping) it else it.coerceAtLeast(0) }
                val to = maxOf(first + m.visible * 2, vFocus + reach).let { if (looping) it else it.coerceAtMost(n - 1) }
                // (Update 226, #105: each game once. With fewer games than the row holds, going round drew every game
                // two or three times side by side — copies the D-pad never lands on. Kept: the games before the one you're
                // on as far as they're seen on that side (none when it's held at the left: those slide away behind the
                // edge; all the others when held at the right), the rest after it.)
                val loopBefore = when (focusAnchor) {
                    com.shelf.launcher.data.TileFocus.LEFT -> 0
                    com.shelf.launcher.data.TileFocus.RIGHT -> n - 1
                    com.shelf.launcher.data.TileFocus.CENTER -> (n - 1) / 2
                    // (Update 317al: one more before the row's first, so a game shows past the left edge too when there are
                    // more games than fit — the one leaving slides off instead of vanishing.)
                    com.shelf.launcher.data.TileFocus.EDGES -> vFocus - window[0] + (if (n > m.visible) 1 else 0)
                }
                // (Update 246, #60: the places picked before the loop — a `continue` in it made Compose give each pass its
                // own group, so a step that moved every game one place along threw them all away and built them again.)
                // (Update 317ak, Toni: "the games don't go to the end, and the far left one just disappears": each game once
                // cut the row short and dropped the game leaving on the left at once. Only needed when the row holds nearly
                // all the games — with more than fit (plus the one sliding off each side) no game shows twice on the screen.)
                // (Update 317aq, Toni: with Endless on the row still stopped short of the right edge — with only a few more games
                // than fit, once each couldn't fill both edges. Now once each only when the games don't fill the row at all;
                // otherwise the slivers at the two edges may show the same game's two ends of the loop.)
                val onceOnly = looping && n <= m.visible
                // (Sprint 525, owner: "a three-game collection visually looks like three games, including at viewport
                // boundaries" - 317aq's slivers showed the same game at both edges with a few more games than fit. With Fill
                // the row off, a row of fewer games than places can touch the screen now draws each game once: its copy
                // nearest the screen's middle, as the row glides (so the game sliding off one edge leaves as its copy comes in
                // at the other, at the end of the glide). Fill the row on keeps every copy.)
                val rowW = (if (rowWidth > 0.dp) rowWidth else screenSizeDp().width).value
                val edgeOnce = looping && !onceOnly && !com.shelf.launcher.data.Features.endlessFill.value &&
                    n < tilesTouchingScreen(rowW, m.tile.value, strideDpValue)
                val onceFirst by remember(scroll, edgeOnce, n, vFocus, rowW, strideDpValue) {
                    androidx.compose.runtime.derivedStateOf {
                        if (!edgeOnce) 0 else tilesOnceFirst(scroll.value / strideDpValue, tilesMiddle(rowW, m.start.value, m.tile.value, strideDpValue), n, vFocus)
                    }
                }
                // (824, D557: OnceGlide - held at one place, the leaving copy fades out as its next one fades in.)
                val once = rememberOnceGlide(n, onceOnly, m.visible) { nameX.value / strideDpValue }
                for (i in (from..to).filter { i -> !(onceOnly && !once.built(i, vFocus, loopBefore)) && !(edgeOnce && i !in onceFirst until onceFirst + n) }) {
                    val game = games[if (looping) i.mod(n) else i]
                    key(game.stableKey, if (looping) i.floorDiv(n) else 0) {
                        // Update 203: a cartridge turns as a solid piece (its thickness showing) — the tile hands it the
                        // turn instead of turning the flat picture (SolidPiece.kt).
                        val solidCart = carousel && artForGame(cardArtType, game.platform, hiddenMedia, mixedRow, gameKey = game.stableKey) == com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC
                        ProvidePieceTurn(if (solidCart) PieceTurn({ Carousel.placeFlat(i - nameX.value / strideDpValue, Carousel.side).turnY }, 12f) else null) {
                        HomeTile(
                            game = game,
                            art = art[game.stableKey],
                            override = artOverrides[game.stableKey],
                            focused = i == vFocus,
                            dimmed = dimmed,
                            tile = m.tile,
                            progress = raProgress[game.stableKey],
                            favorite = game.stableKey in favorites,
                            cardArtType = artForGame(cardArtType, game.platform, hiddenMedia, mixedRow, gameKey = game.stableKey),
                            typedArtUrl = typedArtFor(artForGame(cardArtType, game.platform, hiddenMedia, mixedRow, gameKey = game.stableKey), physicalMedia[game.stableKey], screenshots[game.stableKey], game.platform, game.stableKey),
                            award = awards[game.stableKey],
                            realCase = realRef,
                            mixed = mixedRow,
                            asDisc = cardArtType == com.shelf.launcher.data.CardArtType.DISC,
                            living = livingLook(
                                lastPlayedAt[game.stableKey], raProgress[game.stableKey],
                                freshUnlock = com.shelf.launcher.data.AchievementSeen.keyFor(game)?.let { seenAll[it]?.glow?.isNotEmpty() } == true
                            ),
                            // (Update 156: a tapped copy is where the selection goes.)
                            onTap = { if (i == vFocus) onOpen(game) else if (looping) { loopTap.virtual = i; onFocus(i.mod(n)) } else onFocus(i) },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .zIndex(if (carousel) Carousel.placeFlat((i - vFocus).toFloat(), Carousel.side).z else if (i == vFocus) 1f else 0f)
                                .offset {
                                    val x = (m.start.value + i * strideDpValue - scroll.value).dp
                                    IntOffset(x.roundToPx(), 0)
                                }
                                // (the carousel moves the tile inside its own layer: the fade is in there, an outer one would cut it to its old place)
                                .then(if (once.short && !carousel) Modifier.graphicsLayer { alpha = once.alpha(i, loopBefore) } else Modifier)
                                // (523y, KONKR klab523w: under a row-style window (Row reveal / Row opens / Shared) the other tiles
                                // stayed at full strength under its buttons; they fade with the row as the Voltcap row's cards do.)
                                .then(if (ActiveWinMotion.value != com.shelf.launcher.data.Features.WinMotion.NONE)
                                    Modifier.graphicsLayer { alpha = RowReveal.alphaFor(i == vFocus) } else Modifier)
                                .then(
                                    if (carousel) Modifier.graphicsLayer {
                                        // Distance from the game you're on, gliding with the row.
                                        val rel = i - nameX.value / strideDpValue
                                        val d = abs(rel)
                                        val side = Carousel.side
                                        val sign = if (rel < 0f) -1f else 1f
                                        // From its place in the row to its place in the carousel.
                                        // (Update 137: in the carousel view picked — Wheel, Deck, Flat row… — not only Tucked behind.)
                                        val pl = Carousel.placeFlat(rel, side)
                                        translationX = (m.tile.toPx() * pl.x) - rel * m.stride.toPx()
                                        translationY = pl.y * size.height
                                        val sc = pl.scale
                                        scaleX = sc; scaleY = sc
                                        alpha = pl.alpha * once.alpha(i, loopBefore)
                                        rotationY = if (solidCart) 0f else pl.turnY
                                        rotationZ = pl.turnZ
                                        cameraDistance = 12f * density
                                        if (rotationY != 0f) flatTextFor3d()
                                    } else Modifier
                                )
                                .then(if (i == vFocus) Modifier.focusedCard() else Modifier)
                        )
                        }
                    }
                }
            }
            if (nameBelow) nameLine()
        }
    }
}

@Composable
internal fun HomeTile(
    game: Game,
    art: GameArt?,
    override: ArtOverride?,
    focused: Boolean,
    dimmed: Boolean,
    tile: Dp,
    progress: RaGameProgress?,
    favorite: Boolean,
    cardArtType: CardArtType,
    typedArtUrl: String?,
    award: com.shelf.launcher.data.RaAward? = null,
    living: LivingLook = LivingLook(),
    /** "Box art · real sizes": the biggest case in the row, so this one is drawn at its real size next to it. */
    realCase: RealCaseRef? = null,
    /** The row mixes consoles (Mixed categories: "All CDs" / "All cartridges" use the generic one where a game has none). */
    mixed: Boolean = false,
    /** The layout's card artwork is "Discs only": a cartridge game is drawn as the generic CD. */
    asDisc: Boolean = false,
    /** Update 847 (Tile home › Big cover): a tall cover sized by [modifier], its art asked for at this height (px); [tile] then only sizes the badges. 0 = a square tile. */
    tallPx: Int = 0,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val look = LocalCardLook.current
    val titles = LocalTitleOptions.current
    val accent = ShelfTheme.accent
    // Softer corners than the classic cards: squares read best a little rounded.
    val corner = (look.cornerDp.coerceAtLeast(6) * 1.1f).dp
    val shape = RoundedCornerShape(corner)
    // The ring pops in fast and fades out a touch slower.
    val ring by animateFloatAsState(
        targetValue = if (focused) (if (dimmed) 0.45f else 1f) else 0f,
        animationSpec = tween(if (focused) 110 else 160),
        label = "tileRing"
    )
    val coverUrl = override?.cover ?: art?.gridUrl
    val wideUrl = liveArt(override?.wide) ?: liveArt(art?.wideGridUrl) // (884, D868: a wide picture that failed gives way to the next)
    val heroUrl = liveArt(override?.hero) ?: liveArt(art?.heroUrl)
    val url = cardArtUrl(cardArtType, false, coverUrl, wideUrl, heroUrl, typedArtUrl)
    val context = LocalContext.current
    val px = with(LocalDensity.current) { tile.roundToPx() }.coerceAtLeast(1)
    val kind = when (url) {
        null -> ArtKind.COVER
        typedArtUrl -> cardArtKind(cardArtType)
        coverUrl -> ArtKind.COVER
        wideUrl -> ArtKind.WIDE
        else -> ArtKind.HERO
    }
    val request = remember(url, kind, px, tallPx) {
        url?.let { artRequest(context, it, kind, if (tallPx > 0) IntSize((tallPx * TileBig.ASPECT).toInt().coerceAtLeast(1), tallPx) else IntSize(px, px)) }
    }
    // Update 358: Tile home › Switch style › Thin focus frame — thin, bright, gently pulsing; no glow or bolts.
    val thin = TileSwitch.frame
    val ringGap = 3.dp
    val ringWidth = if (thin) 2.5.dp else 3.5.dp
    val tap by rememberUpdatedState(onTap)
    // Game row › Effect, as on the classic row: electric bolts around the ring, or a breathing glow.
    // Lite effects: a still glow instead of bolts.
    val lite = LocalLiteEffects.current
    val effect = when {
        !focused || dimmed || thin -> com.shelf.launcher.data.FocusEffect.NONE
        lite && look.focusEffect == com.shelf.launcher.data.FocusEffect.ELECTRIC -> com.shelf.launcher.data.FocusEffect.GLOW
        else -> look.focusEffect
    }
    // ~20 updates a second (not every display frame), and still while the handheld sits idle.
    val pulseNow = rememberFocusPulseState(animate = (effect != com.shelf.launcher.data.FocusEffect.NONE || (thin && focused && !dimmed)) && !lite)
    // (842, D717: read while drawing only)
    fun glowBoost() = if (effect == com.shelf.launcher.data.FocusEffect.GLOW) 0.6f + 0.8f * pulseNow.value else 1f
    // Cartridge / disc / box drawn as the real thing: it stands free in the tile's place (no square behind it, no
    // ring round the square — no empty bands next to the object); a light pool under the one you're on.
    val free = isFreeMedia(cardArtType, game.platform)
    val lane = rememberBadgeLane() // (676a: the tile's badges never overlap - BadgeLane.kt)
    // (866: a cover-only game's tile takes its cover's shape - no blurred ground beside it)
    val shaped = !free && request != null && url == coverUrl && (tallPx > 0 || (wideUrl == null && heroUrl == null)) && ArtFallback.automatic()
    Box(
        modifier
            .then(if (tallPx > 0) Modifier.fillMaxSize() else Modifier.size(tile))
            .coverShape(if (shaped) wholeShape(url) else null)
            .qaGeom("tile:${game.stableKey}", focused)
            .livingLibrary(living, focused, { accent }, (look.cornerDp.coerceAtLeast(6) * 1.1f))
            // Soft glow: a real blurred halo outside the ring.
            .then(if (free) Modifier.mediaFloorGlow(focused && !dimmed, accent) else Modifier)
            .then(
                if (!free && (effect == com.shelf.launcher.data.FocusEffect.GLOW || effect == com.shelf.launcher.data.FocusEffect.ELECTRIC))
                    Modifier.softGlow(
                        accent, corner + ringGap + ringWidth / 2,
                        { (if (effect == com.shelf.launcher.data.FocusEffect.GLOW) 0.5f + 0.6f * pulseNow.value else 0.3f + 0.2f * pulseNow.value) * ring },
                        outset = ringGap + ringWidth / 2
                    )
                else Modifier
            )
            .graphicsLayer {
                // A tiny lift on the tile you're on.
                val s = 1f + 0.02f * ring
                scaleX = s; scaleY = s
            }
            .drawBehind {
                // The accent ring is the coloured frame (Settings › Cards & frames): off = no ring.
                if (ring > 0f && thin && !free) {
                    // The Switch's frame: one thin line, between the accent and white as it pulses.
                    val gap = ringGap.toPx()
                    val w = ringWidth.toPx()
                    val out = gap + w / 2f
                    drawRoundRect(
                        color = lerp(accent, Color.White, 0.25f + 0.45f * pulseNow.value),
                        topLeft = Offset(-out, -out),
                        size = Size(size.width + 2 * out, size.height + 2 * out),
                        cornerRadius = CornerRadius(corner.toPx() + out),
                        alpha = ring,
                        style = Stroke(w)
                    )
                } else if (ring > 0f && look.focusBorder && !free) {
                    val gap = ringGap.toPx()
                    val w = ringWidth.toPx()
                    val out = gap + w / 2f
                    val r = corner.toPx() + out
                    // Soft glow first, then the ring itself: accent, lighter at the top.
                    drawRoundRect(
                        color = accent.copy(alpha = (0.28f * ring * glowBoost()).coerceAtMost(1f)),
                        topLeft = Offset(-out - w, -out - w),
                        size = Size(size.width + 2 * (out + w), size.height + 2 * (out + w)),
                        cornerRadius = CornerRadius(r + w),
                        style = Stroke(w * 2.2f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(lerp(accent, Color.White, 0.45f), accent, lerp(accent, Color.Black, 0.1f)),
                            startY = -out, endY = size.height + out
                        ),
                        topLeft = Offset(-out, -out),
                        size = Size(size.width + 2 * out, size.height + 2 * out),
                        cornerRadius = CornerRadius(r),
                        alpha = ring,
                        style = Stroke(w)
                    )
                }
            }
            .then(
                if (effect == com.shelf.launcher.data.FocusEffect.ELECTRIC && !free) {
                    // Around the ring (gap + half its width out), on top of the art, never clipped.
                    Modifier.electricFrame(accent, corner + ringGap + ringWidth / 2, outset = ringGap + ringWidth / 2)
                } else Modifier
            )
            .runningGlow(game.stableKey in com.shelf.launcher.data.RunningGames.keys, corner)
            .then(
                if (free) Modifier
                else Modifier.shadow(if (focused) 10.dp else 3.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(shape)
                    .background(placeholderBrush(game.hue))
            )
            .pointerInput(game.stableKey) { detectTapGestures { tap() } }
            .badgeTile(lane)
    ) {
        val pick = if (drawnMediaWanted(cardArtType, typedArtUrl, game.platform)) mediaFor(game.platform, mixed, asDisc, gameKey = game.stableKey) else null
        val box3d = if (cardArtType == CardArtType.CASE) caseMarker(game.platform) else null
        // (Update 173: an app without art: its icon on the label / in the case.)
        val artOrIcon = if (pick != null || box3d != null) coverOrAppIcon(game, coverUrl) else null
        // (816-art, RP Classic HW-34: a cover-only game whose cover fails to load is a game without art under Automatic - its
        // console's plate and its name, not a black square; As designed unchanged)
        val coverFailed = ArtFallback.automatic() && coverUrl != null && url == coverUrl && StyleArtFailed.has(coverUrl)
        val shineOn = titles.masteredShimmer && (award == com.shelf.launcher.data.RaAward.MASTERED || award == com.shelf.launcher.data.RaAward.COMPLETED)
        if (pick != null) {
            // Cartridge / disc art, drawn (PhysicalMedia), the label being the scraped label or the cover.
            Box(Modifier.fillMaxSize().then(if (shineOn) Modifier.masteredShineOverShape(if (focused) 0.55f else 0.32f) else Modifier)) {
                // (Update 205: the drawn piece wears its real label scan when it has one.)
                val labelScan = if (typedArtUrl == null) drawnLabelScan(HomeScans.map[game.stableKey], game.platform) else null
                MediaFocus(focused) { PhysicalMedia(pick.shell, labelScan ?: url ?: artOrIcon, Modifier.fillMaxSize().padding(8.dp), platform = pick.platform, labelIsScan = labelScan != null || (typedArtUrl != null && url == typedArtUrl), caseCover = artOrIcon, title = game.name) }
            }
        } else if (box3d != null) {
            // Box art as the real box (template pack), straight from the front.
            Box(Modifier.fillMaxSize().then(if (shineOn) Modifier.masteredShineOverShape(if (focused) 0.55f else 0.32f) else Modifier)) {
                MediaFocus(focused) { CaseArt(
                    game.platform, artOrIcon, typedArtUrl, Modifier.fillMaxSize().padding(6.dp), title = gameDisplayName(game.name), real = realCase,
                    // The coloured frame hugs the case itself.
                    caseModifier = Modifier.laneArt(lane).then(if (focused && !dimmed && look.focusBorder) Modifier.border(2.dp, accent, RoundedCornerShape(2.dp)) else Modifier),
                    // (Update 240, #27/#58: the game and its scans, so a box whose template lies on its back (N64 / SNES) stands as its real 3D case when turned to its spine.)
                    spine = BoxTexture.realSpine(HomeScans.map[game.stableKey], game.platform), game = game, physical = HomeScans.map[game.stableKey]
                ) }
            }
        } else if (realScanOf(cardArtType, typedArtUrl, game.platform) != null) {
            // Update 129: "Real discs": the game's own scan, standing free.
            Box(Modifier.fillMaxSize().then(if (shineOn) Modifier.masteredShineOverShape(if (focused) 0.55f else 0.32f) else Modifier)) {
                MediaFocus(focused) { RealMediaPicture(typedArtUrl!!, mediaRound(game.platform), Modifier.fillMaxSize().padding(8.dp), platform = game.platform, gameKey = game.stableKey) }
            }
        } else if (request != null && url == coverUrl && (tallPx > 0 || (wideUrl == null && heroUrl == null)) && ArtFallback.automatic() && !coverFailed) {
            // (812, Automatic: a cover-only game's cover whole over its own soft colours - the square crop cut a third of it, often
            // its printed title. Games with wide / hero art and every other look: as before.)
            SmartArt(coverUrl!!, game.name, Modifier.fillMaxSize().pixelArtwork(), request = request, tile = true, well = Color.Transparent, // (886: a tile still waiting shows its own colour, not black)
                // (863: Big cover's tall cards: a cover a little wider than the card lost up to a tenth of each side, letters with it.)
                maxCrop = ArtFallback.tileCut(ArtFallback.WHOLE_CUT), onError = { StyleArtFailed.note(coverUrl) })
        } else if (request != null && !coverFailed) {
            AsyncImage(
                model = request,
                contentDescription = game.name,
                contentScale = ContentScale.Crop,
                // Covers are portrait: keep their upper part, where the title and faces usually are.
                alignment = if (kind == ArtKind.COVER) BiasAlignment(0f, -0.35f) else Alignment.Center,
                onError = { url?.let { StyleArtFailed.note(it) } },
                modifier = Modifier.fillMaxSize().pixelArtwork()
            )
        } else if (game.sourceType == SourceType.APP) {
            AppIconArt(game.packageName, wide = false, modifier = Modifier.fillMaxSize())
        } else {
            // No art yet: the name, so the tile still says which game it is.
            // (812, Automatic: on the console's plate - its colour, a soft light - instead of the bare hue square)
            // (829: and the console's picture above the name)
            if (ArtFallback.automatic()) {
                MissingArtPlate(game.platform, game.hue, Modifier.fillMaxSize(), logo = false)
            }
            // (676z, Nova x1.3 badge review: the console badge Auto puts in the bottom right covered the name's last line
            // ("Co[PlayStation 2]ssus"). With the badge at the bottom the name stands above its pill - same corner sums as
            // ConsoleBadge: (tile x 0.13, 11..20 dp) x (pill 1.15 + margins 0.6).)
            val pillAt0 = achChipAlign(look.trophyCorner)
            val consoleAt0 = badgeCornerOr(
                if (pillAt0 == Alignment.TopStart || pillAt0 == Alignment.TopEnd || pillAt0 == Alignment.TopCenter) Alignment.BottomEnd else Alignment.TopStart
            )
            val consoleRoom = if (com.shelf.launcher.data.Features.consoleBadges.state.value &&
                (consoleAt0 == Alignment.BottomEnd || consoleAt0 == Alignment.BottomStart || consoleAt0 == Alignment.BottomCenter))
                (tile * 0.13f).coerceIn(11.dp, 20.dp) * (BadgeLogos.ART_PILL + 0.6f) else 0.dp
            // (the console takes the room the name leaves: with a three-line name on a small tile it is small, or left out)
            val side = if (tallPx > 0) 7.dp else 10.dp
            Column(Modifier.fillMaxSize(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.Bottom) {
            if (ArtFallback.automatic() && !com.shelf.launcher.data.isCollectionKey(game.platform)) androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (maxHeight >= 34.dp) ConsolePicture(game.platform, Modifier.padding(top = if (consoleRoom > 0.dp) tile * 0.09f else tile * 0.2f).fillMaxWidth(0.76f).fillMaxHeight())
            }
            FullText(
                titles.display(game.name),
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 3,
                reserve = false,
                wholeWords = tallPx > 0, still = tallPx > 0,
                // (676z2: fixed content in the tile's lane - the count keeps clear of the name, never over it.)
                modifier = Modifier.padding(start = side, top = 10.dp, end = side, bottom = 10.dp + consoleRoom)
                    .laneContentAt(lane, Alignment.BottomStart, side, 10.dp + consoleRoom)
            )
            }
        }
        if (!focused && look.otherGames != com.shelf.launcher.data.OtherGamesLook.NORMAL) {
            Box(
                Modifier.fillMaxSize().background(
                    Color.Black.copy(alpha = if (look.otherGames == com.shelf.launcher.data.OtherGamesLook.DIMMED) 0.45f else 0.2f)
                )
            )
        }
        // Mastered / completed: the same light sweep as the classic cards (Achievements › Shimmer).
        // Cartridges / discs / boxes carry it over their own shape (above), not a square.
        if (shineOn && !free) {
            MasteredShine(Modifier.fillMaxSize(), if (focused) 0.55f else 0.32f)
        }
        if (!free) AwardOnCover(game.stableKey, focused, corner) // (881, D850)
        if (favorite && look.favoriteStar) {
            Icon(
                Icons.Filled.Star, contentDescription = "Favorite", tint = accent,
                modifier = Modifier.align(Alignment.TopStart).padding(7.dp).size(14.dp)
            )
        }
        val possible = progress?.NumPossibleAchievements
        // (Update 129: placed by the R1 Achievements tile; the corner one keeps the top right.)
        // Update 151: the corner picked (Settings / the R1 Achievements tile), not always the top right.
        val pillAt = achChipAlign(look.trophyCorner)
        // (Update 317am, Toni: the badges lined up, the same size: the achievement count and the state mark take the console
        // badge's height and its distance from the tile's edge — ConsoleBadge sizes its pill from the tile's width.)
        val chipH = (tile * 0.13f).coerceIn(11.dp, 20.dp)
        val chipPad = chipH * 0.3f
        // (Update 317ao: the console badge's corner — picked, else the top right when the count has the top left — and, when
        // the two share a row, the count kept clear of it: it shrinks its text, then ends in "…", never running under it.)
        // (Update 317ap, Toni: "the count is written with …": a tile is too narrow for the count and the logo side by side,
        // so Auto puts the badge in the bottom right when the count is along the top; picked into the same row, the count
        // still keeps clear of it.)
        val badgeAt = badgeCornerOr(
            if (pillAt == Alignment.TopStart || pillAt == Alignment.TopEnd || pillAt == Alignment.TopCenter) Alignment.BottomEnd else Alignment.TopStart
        )
        val topRow = { a: Alignment? -> a == Alignment.TopStart || a == Alignment.TopEnd || a == Alignment.TopCenter }
        val sharesRow = com.shelf.launcher.data.Features.consoleBadges.state.value && pillAt != null && topRow(pillAt) == topRow(badgeAt)
        val pillMax = if (sharesRow) (tile - chipH * 3.4f - chipPad * 4).coerceAtLeast(chipH * 2.5f) else tile
        if (possible != null && possible > 0 && look.achievementsOnCards && titles.coverAchievements && pillAt != null) {
            val earned = progress.NumAchieved ?: 0
            Row(
                Modifier
                    .align(pillAt)
                    .padding(chipPad)
                    .laneBadge(lane, BadgeKind.PROGRESS, pillAt, chipPad)
                    .height(chipH)
                    .widthIn(max = pillMax)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .padding(horizontal = chipH * 0.4f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.EmojiEvents, null, tint = accent, modifier = Modifier.size(10.dp))
                // Update 151: a small upright tick between the trophy and "0/69".
                ProgressTick(height = 8.dp, gap = 3.dp)
                // (753a, rule 11: the whole count - readable size, then slides inside the pill.)
                FullText(
                    "$earned/$possible",
                    color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false,
                    // (896, D917: at the largest text the letters were taller than the pill and lost their foot - never taller than it)
                    fontSize = with(androidx.compose.ui.platform.LocalDensity.current) { if ((chipH * 0.8f).toSp() < 10.sp) (chipH * 0.8f).toSp() else 10.sp },
                    // (Update 317an, Toni: the count sat low in its bubble — the font's own top / bottom room. Trimmed, centred.)
                    style = androidx.compose.ui.text.TextStyle(
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                        lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                            androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center, androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
                        )
                    )
                )
            }
        }
        // Game state mark (Settings › Library › Game states), bottom-left unless the no-art name sits there.
        if (request != null || game.sourceType == SourceType.APP) {
            GameStates.byKey[game.stableKey]?.let { gs ->
                GameStateTag(gs, Modifier.align(Alignment.BottomStart).padding(chipPad).height(chipH), compact = !focused)
            }
        }
        // (Update 317aj, Toni: the console badges — R1 Console badges — on Tile home's tiles too, as on the Voltcap row:
        // the top left, or the top right when the achievement count has the top left. Not on a case printing its console.)
        // (821, D529: on the cartridge / disc / case itself, not in the tile's corner beside it)
        if (pick != null) LanePickArt(lane, pick, Modifier.matchParentSize().padding(8.dp))
        else if (box3d == null && realScanOf(cardArtType, typedArtUrl, game.platform) != null) LaneScanArt(lane, typedArtUrl, game.platform, Modifier.matchParentSize().padding(8.dp))
        ConsoleBadge(game.platform, badgeAt, game.packageName, onCase = box3d != null, lane = lane)
    }
}

/** The round buttons' names, in their order (Settings › Round shortcuts › Buttons). */
internal val HomeShortcutNames = listOf(
    "Categories", "All apps", "Search", "Notifications", "Music", "Achievements", "Stats", "Shortcuts",
    com.shelf.launcher.data.SAVES_NAME, "What should I play?", "Edit Home", "Volt", "Settings"
)

/** One round button under the tiles. */
internal class HomeShortcut(
    val label: String,
    val icon: ImageVector,
    /** Each button has its own colour, like a console's home menu. */
    val tint: Color,
    val onClick: () -> Unit
)

/**
 * The pill of round shortcut buttons under the tiles. [focused] is the button
 * the D-pad is on (null: the selection is on the tiles). Its name shows under
 * the pill; that line's space is always kept, so nothing moves.
 */
/**
 * Batch 522: the room [content] would take, with nothing of it drawn, touched or announced - measured, never placed (an
 * unplaced node isn't drawn, hit-tested or in the semantics a screen reader / QaClip reads). Tile home keeps the round
 * buttons' room under the tiles while they float elsewhere, so nothing else moves.
 */
@Composable
internal fun ReservedRoom(content: @Composable () -> Unit) {
    Box(Modifier.layout { measurable, constraints ->
        val p = measurable.measure(constraints)
        layout(p.width, p.height) { }
    }.clearAndSetSemantics { }) { content() }
}

@Composable
internal fun HomeShortcutBar(
    shortcuts: List<HomeShortcut>,
    focused: Int?,
    /** Theme colours (accent) instead of each button's own colour. */
    themed: Boolean = false,
    /** The focused button's name above the pill (the pill sits above the tiles). */
    labelOnTop: Boolean = false,
    highlight: com.shelf.launcher.data.ShortcutHighlight = com.shelf.launcher.data.ShortcutHighlight.RING,
    /** False when it floats (moved in Edit Home): only as wide as its buttons. */
    fillWidth: Boolean = true
) {
    com.shelf.launcher.Breadcrumbs.mark("HomeShortcutBar")
    val accent = ShelfTheme.accent
    // Smaller on small / narrow screens (Retroid Pocket Classic etc.), so the pill never takes over the screen.
    val screen = screenSizeDp()
    val wanted = (minOf(screen.width / 900.dp, screen.height / 500.dp)).coerceIn(0.62f, 1f) * LocalTileScale.current.coerceIn(0.85f, 1.45f) *
        // Settings › Round shortcuts › Size.
        (com.shelf.launcher.data.Features.shortcutScale.state.value / 100f)
    // Never wider than the screen: with many buttons, a big size or a narrow (second) screen the pill used
    // to run off both edges. Buttons 42, gaps 9, ends 12 (dp, times k).
    val n = shortcuts.size.coerceAtLeast(1)
    val fit = (screen.width.value - 24f) / (42f * n + 9f * (n - 1) + 24f)
    val k = minOf(wanted, fit).coerceAtLeast(0.4f)
    val labelLine: @Composable () -> Unit = {
        Box(Modifier.height(22.dp * k), contentAlignment = Alignment.Center) {
            val label = focused?.let { shortcuts.getOrNull(it)?.label }
            if (label != null) {
                Text(label, color = Color.White, fontSize = 12.sp * k.coerceAtLeast(1f), autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = com.shelf.launcher.ui.fitMin(12.sp * k.coerceAtLeast(1f)), maxFontSize = 12.sp * k.coerceAtLeast(1f)), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Clip, softWrap = false,
                    style = nameTextStyle(com.shelf.launcher.data.NameBackdrop.SHADOW))
            }
        }
    }
    Column((if (fillWidth) Modifier.fillMaxWidth() else Modifier), horizontalAlignment = Alignment.CenterHorizontally) {
        if (labelOnTop) labelLine()
        // The pill is drawn behind the buttons rather than clipping them: the highlight round the button
        // you're on (it grows a little) used to be cut off by the pill's rounded ends and its top / bottom.
        val pillColor = ShelfTheme.colors.surface.copy(alpha = 0.72f)
        // "Lift & dot": the pill makes room for the lifted button above and the dot under it, so they stay inside.
        val liftStyle = highlight == com.shelf.launcher.data.ShortcutHighlight.LIFT
        Row(
            Modifier
                .drawBehind {
                    drawRoundRect(pillColor, cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f))
                }
                .padding(
                    start = (if (liftStyle) 14.dp else 12.dp) * k, end = (if (liftStyle) 14.dp else 12.dp) * k,
                    top = (if (liftStyle) 10.dp else 8.dp) * k, bottom = (if (liftStyle) 16.dp else 8.dp) * k
                ),
            horizontalArrangement = Arrangement.spacedBy(9.dp * k),
            verticalAlignment = Alignment.CenterVertically
        ) {
            shortcuts.forEachIndexed { i, s ->
                val on = focused == i
                // Button colours: the theme's accent, or each button's own colour (Settings › Round shortcuts).
                // ("Their own colours" used to become the theme's palette with the Volt look on, so the two looked the same.)
                val tint = if (themed) accent else s.tint
                val click by rememberUpdatedState(s.onClick)
                val lift by animateFloatAsState(if (on) 1f else 0f, tween(if (on) 110 else 160), label = "tileButton")
                val filled = highlight == com.shelf.launcher.data.ShortcutHighlight.FILL
                val lifted = highlight == com.shelf.launcher.data.ShortcutHighlight.LIFT
                Box(
                    Modifier
                        .size(42.dp * k)
                        .graphicsLayer {
                            val sc = 1f + (if (lifted) 0.14f else 0.08f) * lift
                            scaleX = sc; scaleY = sc
                            if (lifted) translationY = -4.dp.toPx() * lift
                        }
                        .drawBehind {
                            if (lift > 0f) {
                                val r = size.minDimension / 2f
                                when (highlight) {
                                    com.shelf.launcher.data.ShortcutHighlight.RING -> {
                                        val w = 2.dp.toPx()
                                        drawCircle(accent.copy(alpha = lift), radius = r + w * 1.5f, style = Stroke(w))
                                    }
                                    com.shelf.launcher.data.ShortcutHighlight.FILL -> drawCircle(
                                        androidx.compose.ui.graphics.Brush.radialGradient(
                                            listOf(tint.copy(alpha = 0.55f * lift), Color.Transparent), radius = r * 1.6f
                                        ), radius = r * 1.6f
                                    )
                                    com.shelf.launcher.data.ShortcutHighlight.LIFT -> {
                                        // A soft glow under the button and the dot, both inside the pill's room. The layer
                                        // is lifted, so undo that for the dot (it stays put on the "floor").
                                        val lifted = 4.dp.toPx() * lift
                                        val sc = 1f + 0.14f * lift
                                        drawCircle(
                                            androidx.compose.ui.graphics.Brush.radialGradient(
                                                listOf(tint.copy(alpha = 0.4f * lift), Color.Transparent),
                                                center = center.copy(y = center.y + r * 0.55f), radius = r * 0.95f
                                            ), radius = r * 0.95f, center = center.copy(y = center.y + r * 0.55f)
                                        )
                                        val dotY = center.y + (size.height - center.y + 5.dp.toPx() * k + lifted) / sc
                                        drawCircle(tint.copy(alpha = lift), radius = 2.5.dp.toPx() * k / sc, center = center.copy(y = dotY))
                                    }
                                }
                            }
                        }
                        .clip(CircleShape)
                        .background(
                            if (filled) lerp(lerp(ShelfTheme.colors.surfaceRaised, tint, 0.16f), tint, 0.9f * lift)
                            else lerp(ShelfTheme.colors.surfaceRaised, tint, 0.16f + 0.14f * lift)
                        )
                        .pointerInput(i) { detectTapGestures { click() } },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        s.icon, contentDescription = s.label,
                        tint = if (filled) lerp(tint, Color.White, lift) else tint,
                        modifier = Modifier.size(22.dp * k)
                    )
                }
            }
        }
        if (!labelOnTop) labelLine()
    }
}

/**
 * The round shortcuts folded into one small ☰ button in a corner: tap it and they drop out as a column
 * (upwards in a bottom corner), tap one or ☰ again to fold them away.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun CornerShortcuts(
    shortcuts: List<HomeShortcut>,
    themed: Boolean,
    top: Boolean,
    start: Boolean,
    modifier: Modifier = Modifier,
    /** The button the D-pad is on, in the order they're drawn (HomeReach); they fold out while it's set. */
    focused: Int? = null,
    /**
     * v0.6.66 (D131): one line that scrolls (swipe, or follows the D-pad) inside the width it's given, instead of a second line —
     * in the status bar's band and on whole-screen layouts, where a second line lay on the layout's own content.
     */
    oneLine: Boolean = false
) {
    var openTouch by remember { mutableStateOf(false) }
    val always = com.shelf.launcher.data.Features.shortcutsOpen.state.value
    val open = openTouch || focused != null || always
    val accent = ShelfTheme.accent
    // One straight line along the edge, away from the corner: ☰ first, the buttons after it — onto a
    // second line when the screen is too narrow for all of them (they used to run off the far edge).
    Row(
        modifier
            .clip(if (open) RoundedCornerShape(22.dp) else RoundedCornerShape(50))
            .background(if (open) ShelfTheme.colors.surface.copy(alpha = 0.85f) else Color.Transparent)
            .padding(if (open) 4.dp else 0.dp),
        verticalAlignment = if (top) Alignment.Top else Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val toggle: @Composable () -> Unit = {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ShelfTheme.colors.surface.copy(alpha = 0.85f))
                    .tapOnly { openTouch = !open },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (open) Icons.Filled.Close else Icons.Filled.Menu,
                    contentDescription = if (open) "Close shortcuts" else "Shortcuts",
                    tint = if (themed) accent else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        // Update 144: with 'In a corner: always open' the shortcuts can't fold, so the ✕ (which did nothing) is left out.
        if (start && !always) toggle()
        if (open && oneLine) {
            val ordered = if (start) shortcuts else shortcuts.reversed()
            val scroll = androidx.compose.foundation.rememberScrollState()
            val density = androidx.compose.ui.platform.LocalDensity.current
            // (The button the D-pad is on is scrolled fully into view; laid out from the ☰'s side, so a right-hand ☰ scrolls from the end.)
            LaunchedEffect(focused, scroll.viewportSize, ordered.size) {
                val f = focused ?: return@LaunchedEffect
                val to = ShortcutCorner.scrollFor(
                    f, ordered.size, fromEnd = !start, stride = with(density) { 40.dp.toPx() }, size = with(density) { 34.dp.toPx() },
                    viewport = scroll.viewportSize.toFloat(), current = scroll.value.toFloat()
                )
                if (to != null) scroll.animateScrollTo(kotlin.math.round(to).toInt())
            }
            Row(
                Modifier.weight(1f, fill = false).horizontalScroll(scroll, reverseScrolling = !start),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ordered.forEachIndexed { i, s -> CornerShortcutButton(s, themed, accent, focused == i) { openTouch = false; s.onClick() } }
            }
        } else if (open) {
            androidx.compose.foundation.layout.FlowRow(
                Modifier.weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(6.dp, if (start) Alignment.Start else Alignment.End),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (if (start) shortcuts else shortcuts.reversed()).forEachIndexed { i, s ->
                    CornerShortcutButton(s, themed, accent, focused == i) { openTouch = false; s.onClick() }
                }
            }
        }
        if (!start && !always) toggle()
    }
}

/** One round button of the corner ☰'s row (ringed and a little larger while the D-pad is on it). */
@Composable
private fun CornerShortcutButton(s: HomeShortcut, themed: Boolean, accent: Color, on: Boolean, onTap: () -> Unit) {
    val tint = if (themed) accent else s.tint
    Box(
        Modifier
            .size(34.dp)
            .graphicsLayer { val k = if (on) 1.12f else 1f; scaleX = k; scaleY = k }
            .clip(CircleShape)
            .background(lerp(ShelfTheme.colors.surfaceRaised, tint, if (on) 0.45f else 0.2f))
            .border(if (on) 2.dp else 0.dp, if (on) accent else Color.Transparent, CircleShape)
            .tapOnly(onTap),
        contentAlignment = Alignment.Center
    ) {
        Icon(s.icon, contentDescription = s.label, tint = tint, modifier = Modifier.size(18.dp))
    }
}

/** QA pass 3 (D30): where the tiles' middle is, for Tile home's "Middle" placement (LauncherScreen). */
internal val TilesMidLine = androidx.compose.ui.layout.HorizontalAlignmentLine { a, _ -> a }
/** The tiles' top (Tile home Middle with the round buttons under them centres tiles + buttons as one group, as the Switch home does). */
internal val TilesTopLine = androidx.compose.ui.layout.HorizontalAlignmentLine { a, _ -> a }

/**
 * Update 369: the row's first-tile position (in tiles) that puts tile [vFocus] exactly in the middle of a row [rowW] dp wide
 * (tile width [tile], row start [start], stride [stride], all dp).
 */
internal fun tileCenterAnchor(vFocus: Int, rowW: Float, tile: Float, start: Float, stride: Float): Float =
    vFocus - ((rowW / 2f - tile / 2f - start) / stride)

/** Update 369: whether the row jumps to [target] instead of gliding: a long way ([visible] + 1 tiles), or the row was resized. */
internal fun tileScrollSnaps(target: Float, current: Float, stride: Float, visible: Int, resized: Boolean): Boolean =
    resized || abs(target - current) > stride * (visible + 1)

/**
 * Update 480 (D257): the focused game's facts under the tiles — console, time played, last played, achievements — as the
 * tile home's own rounded pills, lined up with the name above (it follows the focused tile). Shown in the room the round
 * buttons would take when there are none. Not focusable: the controller path is unchanged.
 */
@Composable
internal fun TileInfoStrip(
    game: com.shelf.launcher.data.Game,
    console: String,
    playtimeMs: Long?,
    lastPlayed: Long?,
    achievements: Pair<Int, Int>?,
    anchor: TileNameAnchor,
    modifier: Modifier = Modifier
) {
    val scale = LocalTileScale.current
    val screenW = with(androidx.compose.ui.platform.LocalDensity.current) { screenSizeDp().width.toPx() }
    val pills = listOfNotNull(
        console.takeIf { it.isNotBlank() }?.let { androidx.compose.material.icons.Icons.Filled.SportsEsports to it },
        // (Same rule as the windows: a game with a last-played date but no time recorded reads "Under a minute".)
        androidx.compose.material.icons.Icons.Filled.Schedule to stylePlaytime(playtimeMs, played = (lastPlayed ?: 0L) > 0L).let { if (it == "Never played") "Not played yet" else it },
        lastPlayed?.takeIf { it > 0L }?.let { androidx.compose.material.icons.Icons.Filled.History to lastPlayedLabel(it) },
        achievements?.let { (e, t) -> Icons.Filled.EmojiEvents to "$e / $t" }
    )
    androidx.compose.runtime.key(game.stableKey) {
        Row(
            modifier.fillMaxWidth().onTileNameLine(anchor, screenW),
            horizontalArrangement = Arrangement.spacedBy(8.dp * scale), verticalAlignment = Alignment.CenterVertically
        ) {
            for ((icon, text) in pills) {
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.34f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp * scale, vertical = 6.dp * scale),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(15.dp * scale))
                    Spacer(Modifier.width(6.dp * scale))
                    StableFullText(text, color = Color.White, fontSize = 13.sp * scale, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

/** Sprint 525: the most tiles of [tile] dp, every [stride] dp, that can touch a row [width] dp wide at once. Pure. */
internal fun tilesTouchingScreen(width: Float, tile: Float, stride: Float): Int =
    if (stride <= 0f) Int.MAX_VALUE else kotlin.math.ceil((width + tile) / stride).toInt()

/** Sprint 525: the place (in tiles from the row's scroll place) standing at the middle of a row [width] dp wide. Pure. */
internal fun tilesMiddle(width: Float, start: Float, tile: Float, stride: Float): Float =
    if (stride <= 0f) 0f else (width / 2f - start - tile / 2f) / stride

/**
 * Sprint 525: going round [n] games with fewer games than places on the screen (Fill the row off), the first of the [n]
 * places drawn - each game's copy nearest the middle ([scrollPlace] + [middle]), always including the game you're on
 * ([focus]). Pure.
 */
internal fun tilesOnceFirst(scrollPlace: Float, middle: Float, n: Int, focus: Int): Int {
    if (n <= 0) return focus
    var l = kotlin.math.floor(scrollPlace + middle - n / 2f).toInt() + 1
    if (focus < l) l = focus
    if (focus > l + n - 1) l = focus - n + 1
    return l
}

/** 940 (D1009, pure): the bar under the name: two fifths of it, at least [least], never wider than the name ("Ico" is narrower than [least]: that crashed the home). */
internal fun nameBarWidth(name: Float, least: Float): Float = maxOf(name * 0.4f, least).coerceAtMost(name.coerceAtLeast(0f))
