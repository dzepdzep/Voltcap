package com.shelf.launcher.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.ConsoleLogos
import com.shelf.launcher.data.ConsolePhotos
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.PlatformInfo
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.abs
import kotlin.math.sign

/*
 * The platform browser: the category screen as Slides (one platform at a time, like a console's shelf
 * card), Wall (slanted slices of art with the logo in the middle) or Grid (a horizontal grid of cards,
 * optionally tall 2:3, with a reorder mode). Every part is switchable (Settings › Appearance ›
 * Platform browser). Works with the controller (◀ ▶ ▲ ▼, A, B, Y options, X random game, Start to pick a
 * platform up in the grid), touch (tap, swipe, long press / drag) and on the second screen (Wall).
 */

// ---------------------------------------------------------------------------------------------
// Slide layout (the slide editor)
// ---------------------------------------------------------------------------------------------

/** Where something sits on the slide, as fractions of its width and height. */
data class FRect(val x: Float, val y: Float, val w: Float, val h: Float)

/** The parts of a platform slide you can place and size freely. */
enum class SlideEl(val label: String) {
    COVERS("Cover fan"), SHADOW("Shadow"), LOGO("Logo"), ICON("Icon"), NAME("Platform name"),
    COUNT("Game count"), MAKER("Maker and year"), LASTPLAYED("Last played card")
}

object SlideLayout {
    val slideDefaults: Map<String, FRect> = mapOf(
        SlideEl.COVERS.name to FRect(0.07f, 0.10f, 0.30f, 0.78f),
        SlideEl.SHADOW.name to FRect(0.05f, 0.80f, 0.34f, 0.10f),
        SlideEl.LOGO.name to FRect(0.44f, 0.20f, 0.46f, 0.26f),
        SlideEl.ICON.name to FRect(0.44f, 0.06f, 0.07f, 0.11f),
        SlideEl.NAME.name to FRect(0.44f, 0.50f, 0.50f, 0.10f),
        SlideEl.COUNT.name to FRect(0.44f, 0.62f, 0.50f, 0.07f),
        SlideEl.MAKER.name to FRect(0.44f, 0.70f, 0.30f, 0.06f),
        SlideEl.LASTPLAYED.name to FRect(0.76f, 0.60f, 0.18f, 0.32f)
    )

    /** The Wall view on the second screen: its own layout, one for platforms and one for games. */
    val wallDefaults: Map<String, FRect> = mapOf(
        "SLICES" to FRect(0f, 0f, 1f, 1f),
        "LOGO" to FRect(0.30f, 0.30f, 0.40f, 0.30f),
        "NAME" to FRect(0.30f, 0.62f, 0.40f, 0.08f),
        "COUNT" to FRect(0.30f, 0.71f, 0.40f, 0.06f)
    )

    /** "KEY=x,y,w,h;…" laid over [defaults]; anything missing or malformed keeps the default. */
    fun parse(raw: String, defaults: Map<String, FRect>): Map<String, FRect> {
        val out = defaults.toMutableMap()
        raw.split(';').forEach { part ->
            val pieces = part.split('=')
            if (pieces.size == 2 && pieces[0] in defaults) {
                val n = pieces[1].split(',').mapNotNull { it.toFloatOrNull() }
                if (n.size == 4) out[pieces[0]] = FRect(n[0].coerceIn(-0.3f, 1.2f), n[1].coerceIn(-0.3f, 1.2f), n[2].coerceIn(0.02f, 1.5f), n[3].coerceIn(0.02f, 1.5f))
            }
        }
        return out
    }

    fun encode(map: Map<String, FRect>): String =
        map.entries.joinToString(";") { "${it.key}=${it.value.x},${it.value.y},${it.value.w},${it.value.h}" }

    /** Which element's switch in Settings is on. */
    fun shown(el: String): Boolean = when (el) {
        SlideEl.COVERS.name -> Features.pbShowCovers.value
        SlideEl.SHADOW.name -> Features.pbShowShadow.value
        SlideEl.LOGO.name -> Features.pbShowLogo.value
        SlideEl.ICON.name -> Features.pbShowIcon.value
        SlideEl.NAME.name -> Features.pbShowName.value
        SlideEl.COUNT.name -> Features.pbShowCount.value
        SlideEl.MAKER.name -> Features.pbShowMaker.value
        SlideEl.LASTPLAYED.name -> Features.pbShowLastPlayed.value
        else -> true
    }

    fun toggle(el: String) {
        when (el) {
            SlideEl.COVERS.name -> Features.pbShowCovers.toggle()
            SlideEl.SHADOW.name -> Features.pbShowShadow.toggle()
            SlideEl.LOGO.name -> Features.pbShowLogo.toggle()
            SlideEl.ICON.name -> Features.pbShowIcon.toggle()
            SlideEl.NAME.name -> Features.pbShowName.toggle()
            SlideEl.COUNT.name -> Features.pbShowCount.toggle()
            SlideEl.MAKER.name -> Features.pbShowMaker.toggle()
            SlideEl.LASTPLAYED.name -> Features.pbShowLastPlayed.toggle()
        }
    }
}

// ---------------------------------------------------------------------------------------------
// State and controller keys
// ---------------------------------------------------------------------------------------------

/** The platform highlighted in the browser right now (null when it is closed): its own music plays meanwhile. */
object PlatformBrowserFocus {
    val platform = mutableStateOf<String?>(null)
}

/** What the music overrides look at on the home screen: the game you are on and its platform. */
internal data class MusicContext(val gameKey: String?, val platform: String?)

/** What the platform browser is doing right now (kept by the launcher screen). */
class PlatformBrowserState {
    /** The tile picked up for moving in the grid (-1 = none). */
    var grabbed by mutableIntStateOf(-1)
    /** +1 when the last move went right / forward, -1 left. The animations follow it. */
    var direction by mutableIntStateOf(1)
    /** The slide editor is open. */
    var editing by mutableStateOf(false)
    var editEl by mutableStateOf(SlideEl.LOGO.name)
    /** The Platform Options menu is open for this tile. */
    var options by mutableStateOf<CategoryTile?>(null)
    /** The slide layout being edited (saved to Features as it changes). */
    var layout by mutableStateOf<Map<String, FRect>>(SlideLayout.slideDefaults)

    fun loadLayout() { layout = SlideLayout.parse(Features.pbSlideLayout.value, SlideLayout.slideDefaults) }

    fun saveLayout() { Features.pbSlideLayout.value = SlideLayout.encode(layout) }

    fun move(dx: Float, dy: Float) {
        val r = layout[editEl] ?: return
        layout = layout + (editEl to r.copy(x = (r.x + dx).coerceIn(-0.3f, 1.1f), y = (r.y + dy).coerceIn(-0.3f, 1.1f)))
    }

    /** Grows or shrinks the element around its centre. */
    fun resize(factor: Float) {
        val r = layout[editEl] ?: return
        val nw = (r.w * factor).coerceIn(0.03f, 1.2f)
        val nh = (r.h * factor).coerceIn(0.03f, 1.2f)
        layout = layout + (editEl to FRect(r.x + (r.w - nw) / 2f, r.y + (r.h - nh) / 2f, nw, nh))
    }

    fun cycleElement(step: Int) {
        val all = SlideEl.values().filter { it != SlideEl.ICON }.toTypedArray()
        val i = all.indexOfFirst { it.name == editEl }.coerceAtLeast(0)
        editEl = all[(i + step + all.size) % all.size].name
    }

    fun resetLayout() { layout = SlideLayout.slideDefaults; saveLayout() }
}

/**
 * The controller on the platform browser. Returns true when the key was used (the caller returns true too).
 * [index] is the highlighted tile; [setIndex] moves it.
 */
internal fun platformBrowserKey(
    event: KeyEvent,
    st: PlatformBrowserState,
    view: Features.PlatformView,
    tiles: List<CategoryTile>,
    index: Int,
    setIndex: (Int) -> Unit,
    onPick: () -> Unit,
    onClose: () -> Unit,
    onRandom: () -> Unit,
    onReorder: (from: Int, to: Int) -> Unit,
    onMoveSound: () -> Unit,
    onBackSound: () -> Unit
): Boolean {
    val down = event.type == KeyEventType.KeyDown
    val up = event.type == KeyEventType.KeyUp
    if (!down && !up) return true
    if (st.editing) {
        if (!down) return true
        when (event.key) {
            Key.DirectionLeft -> st.move(-0.01f, 0f)
            Key.DirectionRight -> st.move(0.01f, 0f)
            Key.DirectionUp -> st.move(0f, -0.01f)
            Key.DirectionDown -> st.move(0f, 0.01f)
            Key.ButtonL1 -> { st.cycleElement(-1); onMoveSound() }
            Key.ButtonR1 -> { st.cycleElement(1); onMoveSound() }
            // 902: as in Edit Home - L2 / R2 the size, X puts the part back.
            Key.ButtonL2 -> st.resize(0.96f)
            Key.ButtonR2 -> st.resize(1.04f)
            Key.ButtonX -> { SlideLayout.slideDefaults[st.editEl]?.let { st.layout = st.layout + (st.editEl to it) }; onMoveSound() }
            Key.ButtonA, Key.Enter, Key.DirectionCenter -> SlideLayout.toggle(st.editEl)
            Key.ButtonSelect -> st.resetLayout()
            Key.ButtonB, Key.Back, Key.ButtonStart -> { st.saveLayout(); st.editing = false; onBackSound() }
            else -> Unit
        }
        return true
    }
    val count = tiles.size
    // Wide cards in the grid sit in two rows: ▲ ▼ move between them, ◀ ▶ jump a whole column.
    val rows = if (view == Features.PlatformView.GRID && !Features.pbTallCards.value) 2 else 1
    // Pass 4: the new looks step their own way (CategoryLooks.kt): along a row, down a column (◀ ▶ too), or a grid.
    val nav = lookNavOf(view)
    // (Generations goes by release year: the steps are taken in that order, the saved order stays as it is.)
    val order = lookOrder(view, tiles)
    if (down) {
        var step = 0
        when (event.key) {
            Key.DirectionLeft -> step = if (nav == LookNav.ROW || nav == LookNav.GRID) -rows else -1
            Key.DirectionRight -> step = if (nav == LookNav.ROW || nav == LookNav.GRID) rows else 1
            Key.DirectionUp -> step = when (nav) { LookNav.COLUMN -> -1; LookNav.GRID -> -DRAWER_COLS; else -> if (rows > 1) -1 else 0 }
            Key.DirectionDown -> step = when (nav) { LookNav.COLUMN -> 1; LookNav.GRID -> DRAWER_COLS; else -> if (rows > 1) 1 else 0 }
            else -> Unit
        }
        if (step != 0 && count > 0 && order != null && st.grabbed < 0) {
            val at = order.indexOf(index).coerceAtLeast(0)
            val next = order[(at + step).mod(order.size)]
            if (next != index) { st.direction = if (step > 0) 1 else -1; setIndex(next); onMoveSound() }
            return true
        }
        if (step != 0 && count > 0) {
            // Wraps round at both ends (the last platform goes on to the first); picked up for moving, it stops at the ends.
            // (A grid of drawers: ▲ ▼ stop at the top / bottom row instead of wrapping onto another column.)
            // (764a: Grid's two rows go by column and row - ▲ ▼ stay in the column, ◀ ▶ in the row; gridStep.)
            val vertical = event.key == Key.DirectionUp || event.key == Key.DirectionDown
            val next = if (nav == LookNav.ROW && rows > 1) gridStep(index, if (vertical) 0 else step.sign, if (vertical) step.sign else 0, count, rows, wrap = st.grabbed < 0)
                else if (st.grabbed >= 0) (index + step).coerceIn(0, count - 1)
                else if (nav == LookNav.GRID && abs(step) == DRAWER_COLS) (index + step).let { if (it in 0 until count) it else index }
                else (index + step).mod(count)
            // A platform picked up only swaps with other platforms (not "All games", Favorites…).
            val blocked = st.grabbed >= 0 && tiles.getOrNull(next)?.platform == null
            if (next != index && !blocked) {
                st.direction = if (step > 0) 1 else -1
                if (st.grabbed >= 0) {
                    onReorder(index, next)
                    st.grabbed = next
                }
                setIndex(next)
                onMoveSound()
            }
        }
        // (902: L2 / R2 are the big step everywhere; L1 / R1 the same here - there are no tabs.)
        if ((event.key == Key.ButtonL1 || event.key == Key.ButtonL2) && count > 0 && st.grabbed < 0) { st.direction = -1; setIndex((index - 3).coerceAtLeast(0)); onMoveSound() }
        if ((event.key == Key.ButtonR1 || event.key == Key.ButtonR2) && count > 0 && st.grabbed < 0) { st.direction = 1; setIndex((index + 3).coerceAtMost(count - 1)); onMoveSound() }
        return true
    }
    when (event.key) {
        Key.ButtonA, Key.Enter, Key.DirectionCenter -> {
            if (st.grabbed >= 0) { st.grabbed = -1; onMoveSound() } else onPick()
        }
        Key.ButtonB, Key.Back -> {
            if (st.grabbed >= 0) { st.grabbed = -1; onBackSound() } else onClose()
        }
        Key.ButtonY -> tiles.getOrNull(index)?.let { st.options = it }
        Key.ButtonX -> onRandom()
        // Start: pick a platform up to move it (Grid). (Update 212: always — no separate switch; a hold does it by touch.)
        Key.ButtonStart -> if (view == Features.PlatformView.GRID && tiles.getOrNull(index)?.platform != null) {
            st.grabbed = if (st.grabbed >= 0) -1 else index
            onMoveSound()
        }
        else -> Unit
    }
    return true
}

// ---------------------------------------------------------------------------------------------
// The browser
// ---------------------------------------------------------------------------------------------

/** A platform's scraped pictures (Platform Options › Scrape platform media): its logo, photo, fan art.
 *  The card art itself comes from [CategoryArt] (Settings › Categories › "Cards show"); no RetroAchievements icons. */
private class TileArt(val logo: String?, val photo: String?, val fanart: String?)

@Composable
private fun rememberTileArt(tile: CategoryTile): TileArt {
    val context = LocalContext.current
    remember(context) { PlatformInfo.init(context); true }
    val version = PlatformInfo.version.value
    val media = remember(tile.platform, version) { tile.platform?.let { PlatformInfo.media(it) } }
    return TileArt(media?.logo, tile.customImage ?: media?.photo, media?.fanart)
}

/** "113 Games (9 Favorites)". */
private fun countText(tile: CategoryTile): String {
    val games = if (tile.count == 1) "1 Game" else "${tile.count} Games"
    return if (tile.favorites > 0) "$games (${tile.favorites} ${if (tile.favorites == 1) "Favorite" else "Favorites"})" else games
}

@Composable
fun PlatformBrowser(
    tiles: List<CategoryTile>,
    selectedIndex: Int,
    state: PlatformBrowserState,
    view: Features.PlatformView,
    onFocus: (Int) -> Unit,
    onPick: (Int) -> Unit,
    onClose: () -> Unit,
    onRandom: () -> Unit,
    onReorder: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    /** Room left free at the top for the status bar (the action bar used to sit under it). */
    topInset: androidx.compose.ui.unit.Dp = 0.dp
) {
    com.shelf.launcher.Breadcrumbs.mark("PlatformBrowser")
    val tile = tiles.getOrNull(selectedIndex)
    val art = if (tile != null) rememberTileArt(tile) else null
    // Its own music (if the platform has one) plays while it is highlighted.
    LaunchedEffect(tile?.platform) { PlatformBrowserFocus.platform.value = tile?.platform }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { PlatformBrowserFocus.platform.value = null } }
    // (883: every view here is a dark stage with white writing - a light theme's pale ground made both grey on grey.)
    com.shelf.launcher.ui.theme.ProvideDarkGround {
    Box(modifier.fillMaxSize().background(ShelfTheme.background)) {
        // The platform's card art (its games fading, the last played one…, CategoryArt.kt), dimmed, behind everything.
        if (tile != null && (view == Features.PlatformView.SLIDES || view == Features.PlatformView.GRID)) {
            CategoryArt(tile, CardShape.WIDE, Modifier.fillMaxSize().graphicsLayer { alpha = 0.22f })
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f)))))
        // Pass 4: the new looks follow a swipe too — along their own direction (a column look up / down), one system per
        // 70 dp dragged; Generations in its release-year order.
        val latestIndex by rememberUpdatedState(selectedIndex)
        val latestTiles by rememberUpdatedState(tiles)
        val swipe = if (view.ordinal >= Features.PlatformView.STAGE.ordinal) Modifier.pointerInput(view) {
            val col = lookNavOf(view) == LookNav.COLUMN
            var acc = 0f
            detectDragGestures(onDragStart = { acc = 0f }, onDragEnd = { acc = 0f }, onDragCancel = { acc = 0f }) { change, d ->
                acc += if (col) d.y else d.x
                val stepPx = 70.dp.toPx()
                if (abs(acc) >= stepPx) {
                    change.consume()
                    val dir = if (acc < 0f) 1 else -1
                    acc = 0f
                    val list = latestTiles
                    if (list.isNotEmpty()) {
                        val order = lookOrder(view, list)
                        val next = if (order != null) order[(order.indexOf(latestIndex).coerceAtLeast(0) + dir).mod(order.size)]
                            else (latestIndex + dir).coerceIn(0, list.size - 1)
                        if (next != latestIndex) { state.direction = dir; onFocus(next) }
                    }
                }
            }
        } else Modifier
        val pbTitlePx = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
        val pbBarBottomPx = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
        Box(Modifier.fillMaxSize().padding(top = topInset).then(swipe)) {
        when (view) {
            // (841, D709: the covers start under the title, whatever its size.)
            Features.PlatformView.SLIDES -> SlidesView(tiles, selectedIndex, state, with(LocalDensity.current) { ((pbBarBottomPx.floatValue + pbTitlePx.floatValue) / 2f).toDp() } + 4.dp, onFocus, onPick)
            // (Sprint 528, owner: the header sat on the slices' cover titles - Flip 2 and KONKR. The slices start under the
            // action bar's measured bottom; the black above them is the wall's own ground.)
            Features.PlatformView.WALL -> WallView(tiles, selectedIndex, state.direction, Features.pbAnimate.value, onFocus, onPick,
                Modifier.fillMaxSize().background(Color.Black).padding(top = with(LocalDensity.current) { pbBarBottomPx.floatValue.toDp() }))
            Features.PlatformView.GRID -> GridView(tiles, selectedIndex, state, onFocus, onPick, onReorder)
            // Pass 4 (CategoryLooks.kt).
            Features.PlatformView.STAGE -> StageLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.BLADES -> BladesLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.DRAWERS -> DrawersLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.WORLDS -> WorldsLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.ARCHIVE -> ArchiveLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.CHANNEL -> ChannelLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.GENERATIONS -> GenerationsLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.CONSTELLATION -> ConstellationLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.VAULT -> VaultLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.DASHBOARD -> DashboardLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.WIICHAN -> WiiChannelLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.CINEMA -> CinemaLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            Features.PlatformView.ARCTIC -> ArcticLook(tiles, selectedIndex, Features.pbAnimate.value, onFocus, onPick)
            else -> Unit
        }
        // Action bar: the platform's name, the game count and the random-game button; it animates between views.
        AnimatedContent(
            targetState = view,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(220)) { -it / 2 }) togetherWith (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 2 })
            },
            label = "pbActionBar",
            modifier = Modifier.align(Alignment.TopCenter).onSizeChanged { pbBarBottomPx.floatValue = it.height.toFloat() }
        ) { v ->
            PlatformActionBar(tile, selectedIndex, tiles.size, v, { pbTitlePx.floatValue = it }, onRandom, onClose)
        }
        if (Features.pbShowLegend.value && !state.editing) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                LegendItem("A", "Choose")
                LegendItem("Y", "Options")
                if (Features.pbBarRandom.value) LegendItem("X", "Random game")
                if (view == Features.PlatformView.GRID) LegendItem("Start", if (state.grabbed >= 0) "Put down" else "Move (or hold)")
                LegendItem("B", "Back")
            }
        }
        if (state.editing) SlideEditorBar(state, Modifier.align(Alignment.BottomCenter))
        }
    }
    }
}

@Composable
internal fun LegendItem(button: String, label: String, /** 940: the writing's colour (the category screen stands on the theme's own ground). */ ink: Color = Color.White) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // (Batch 521: the letter centred by its ink in a pill of fixed height.)
        Box(
            Modifier.height(18.dp).widthIn(min = 18.dp).clip(RoundedCornerShape(50)).background(ink.copy(alpha = 0.85f))
                .padding(horizontal = if (button.length > 1) 7.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) { InkGlyph(button, com.shelf.launcher.ui.theme.inkOnFill(ink), 10.dp) }
        Spacer(Modifier.width(6.dp))
        Text(label, color = ink.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PlatformActionBar(tile: CategoryTile?, index: Int, total: Int, view: Features.PlatformView, onTitleHeight: (Float) -> Unit, onRandom: () -> Unit, onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            when (view) { Features.PlatformView.SLIDES -> "Platforms"; Features.PlatformView.WALL -> "Wall"; Features.PlatformView.TILES, Features.PlatformView.GRID -> "All platforms"; else -> view.label },
            color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.onSizeChanged { onTitleHeight(it.height.toFloat()) }
        )
        Spacer(Modifier.width(12.dp))
        if (tile != null) Text("${index + 1} / $total", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        if (tile != null && Features.pbBarCount.value) {
            Text(
                countText(tile), color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xB8101216)).padding(horizontal = 12.dp, vertical = 6.dp) // (837: dark, to read on a light look too)
            )
            Spacer(Modifier.width(10.dp))
        }
        if (Features.pbBarRandom.value) {
            Chip("Random game", accent = true, onClick = onRandom)
            Spacer(Modifier.width(10.dp))
        }
        CloseButton(onClose)
    }
}

// ---------------------------------------------------------------------------------------------
// Slides
// ---------------------------------------------------------------------------------------------

@Composable
private fun SlidesView(
    tiles: List<CategoryTile>, selected: Int, state: PlatformBrowserState, titleBottom: androidx.compose.ui.unit.Dp,
    onFocus: (Int) -> Unit, onPick: (Int) -> Unit
) {
    val animate = Features.pbAnimate.value
    val latestIndex by rememberUpdatedState(selected)
    val latestCount by rememberUpdatedState(tiles.size)
    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(state.editing) {
                if (!state.editing) {
                    var total = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { total = 0f },
                        onDragEnd = {
                            if (total < -80f && latestIndex < latestCount - 1) { state.direction = 1; onFocus(latestIndex + 1) }
                            else if (total > 80f && latestIndex > 0) { state.direction = -1; onFocus(latestIndex - 1) }
                        }
                    ) { _, amount -> total += amount }
                }
            }
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                val dir = if (animate) state.direction else 0
                if (dir == 0) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                else (fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 10 * dir }) togetherWith
                    (fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 10 * dir })
            },
            label = "pbSlides",
            modifier = Modifier.fillMaxSize()
        ) { idx ->
            val tile = tiles.getOrNull(idx)
            if (tile != null) PlatformSlide(tile, state, Modifier.fillMaxSize(), titleBottom = titleBottom, onTap = { if (!state.editing) onPick(idx) })
        }
    }
}

/** One platform's slide: grey skewed bands, then whichever parts are switched on, placed by the layout. */
@Composable
internal fun PlatformSlide(
    tile: CategoryTile,
    state: PlatformBrowserState,
    modifier: Modifier = Modifier,
    layout: Map<String, FRect> = state.layout,
    /** 841 (D709): the bar's title ends here; the covers never start above it (the editor shows them as placed). */
    titleBottom: androidx.compose.ui.unit.Dp = 0.dp,
    onTap: () -> Unit = {}
) {
    val art = rememberTileArt(tile)
    val editing = state.editing
    val density = LocalDensity.current
    BoxWithConstraints(modifier.pointerInput(Unit) { detectTapGestures { onTap() } }) {
        val w = maxWidth
        val h = maxHeight
        val wPx = with(density) { w.toPx() }
        val hPx = with(density) { h.toPx() }
        val covers = layout[SlideEl.COVERS.name] ?: SlideLayout.slideDefaults.getValue(SlideEl.COVERS.name)
        if (Features.pbBands.value) {
            val band = Color.hsl(tile.hue.toFloat(), 0.12f, 0.45f)
            Canvas(Modifier.fillMaxSize()) {
                val skew = size.height * 0.12f
                for (k in 0 until 3) {
                    val left = size.width * (covers.x - 0.05f + k * 0.055f)
                    val bw = size.width * 0.04f
                    val p = Path().apply {
                        moveTo(left + skew, 0f); lineTo(left + skew + bw, 0f); lineTo(left + bw, size.height); lineTo(left, size.height); close()
                    }
                    drawPath(p, band.copy(alpha = 0.10f + 0.05f * k))
                }
            }
        }
        // (Sprint 528, owner's audit "Slides: duplicate names": without a logo picture the logo part writes the name in big
        // letters - the name line under it said it again. The name line stays out then; the editor still shows it.)
        val nameTwice = art.logo == null && SlideLayout.shown(SlideEl.LOGO.name)
        // (841: the shadow lies under the covers - it was drawn after them, a dark spot on the front one.)
        SlideEl.values().filter { it != SlideEl.ICON }.sortedBy { if (it == SlideEl.SHADOW) 0 else 1 }.forEach { el ->
            val r = layout[el.name]
            val on = SlideLayout.shown(el.name) && !(el == SlideEl.NAME && nameTwice)
            // In the editor a switched-off part stays visible, faint, so it can still be found and switched on.
            if (r != null && (on || editing)) {
                val selectedEl = editing && state.editEl == el.name
                val low = if (el == SlideEl.COVERS && !editing) (titleBottom - h * r.y).coerceIn(0.dp, h * r.h / 3) else 0.dp
                Box(
                    Modifier
                        .offset(w * r.x, h * r.y + low)
                        .size(w * r.w, h * r.h - low)
                        .graphicsLayer { alpha = if (on) 1f else 0.3f }
                        .then(
                            if (editing) Modifier
                                .border(if (selectedEl) 2.dp else 1.dp, if (selectedEl) ShelfTheme.accent else Color.White.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                                .pointerInput(el.name) {
                                    detectDragGestures(onDragStart = { state.editEl = el.name }) { change, drag ->
                                        change.consume()
                                        state.move(drag.x / wPx, drag.y / hPx)
                                    }
                                }
                            else Modifier
                        )
                ) {
                    SlidePart(el, tile, art)
                }
            }
        }
    }
}

@Composable
private fun SlidePart(el: SlideEl, tile: CategoryTile, art: TileArt) {
    when (el) {
        SlideEl.COVERS -> {
            val covers = tile.covers.take(3)
            if (covers.isEmpty()) {
                CategoryArt(tile, CardShape.WIDE, Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)))
            } else BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                // (837, D639: on a 4:3 screen the box is tall and narrow - covers as tall as it fanned out under the name beside it and off
                // the left edge. The fan is never wider than the box and a fifth of it each side.)
                val fanH = minOf(maxHeight, ((maxWidth * 1.4f - 56.dp) / 0.733f).coerceAtLeast(40.dp))
                Box(Modifier.fillMaxWidth().height(fanH), contentAlignment = Alignment.Center) {
                // Back to front: the left and right covers fanned out behind the middle one.
                val order = covers.withIndex().toList().reversed()
                order.forEach { (i, url) ->
                    val angle = when (i) { 0 -> 0f; 1 -> -9f; else -> 9f }
                    val shift = when (i) { 0 -> 0.dp; 1 -> (-28).dp; else -> 28.dp }
                    AsyncImage(
                        model = url, contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxHeight(if (i == 0) 1f else 0.9f)
                            .aspectRatio(2f / 3f)
                            .offset(x = shift)
                            .rotate(angle)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
                }
            }
        }
        SlideEl.SHADOW -> Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)),
                RoundedCornerShape(50)
            )
        )
        SlideEl.LOGO -> {
            val logo = art.logo
            if (logo != null) AsyncImage(model = logo, contentDescription = tile.label, contentScale = ContentScale.Fit, alignment = Alignment.CenterStart, modifier = Modifier.fillMaxSize())
            else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                FullText(tile.label, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, maxLines = 2, lineHeight = androidx.compose.ui.unit.TextUnit(1.059f, androidx.compose.ui.unit.TextUnitType.Em), reserve = false)
            }
        }
        // The RetroAchievements system icon is gone (update 81); the part stays so saved slide designs still load.
        SlideEl.ICON -> Unit
        SlideEl.NAME -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
            FullText(tile.label, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false)
        }
        // (762a, P5 polish: the count and the maker line were plain one-line Texts in a box of a fixed share of the slide - at
        // x1.3 on the KONKR (640 x 427 dp) "MICROSOFT 2005" needs ~179 of the maker box's 192 dp, a scraped maker ("Sony
        // Computer Entertainment 1994") or a box made smaller in the slide editor was simply cut off. Both now shrink to their
        // readable minimum, then slide, like the name line above them; the boxes keep their sizes.)
        SlideEl.COUNT -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
            FullText(countText(tile), color = ShelfTheme.accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false)
        }
        SlideEl.MAKER -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
            val line = tile.platform?.let { PlatformInfo.line(it) }
            if (line != null) FullText(line, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, maxLines = 1, reserve = false)
        }
        SlideEl.LASTPLAYED -> {
            val cover = tile.lastPlayedCover
            if (cover != null) Column(
                Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = 0.40f)).padding(6.dp)
            ) {
                Text("LAST PLAYED", color = Color.White.copy(alpha = 0.7f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(4.dp))
                // (Update 202: the cover's file's flat strips trimmed — coverModel / TrimMargins.kt.)
                AsyncImage(model = coverModel(cover), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(6.dp)))
                tile.lastPlayedTitle?.let {
                    Spacer(Modifier.height(4.dp))
                    FullText(it, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, reserve = false)
                }
            }
        }
    }
}

/** The slide editor's bar: choose a part, make it smaller or bigger, switch it on or off, reset, done. */
@Composable
private fun SlideEditorBar(state: PlatformBrowserState, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.72f)).padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            "Drag a part, or ◀ ▶ ▲ ▼ to move it · L1 / R1 choose a part · L2 / R2 size · X put it back · A show / hide · Select reset · B done",
            color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp
        )
        Spacer(Modifier.height(6.dp))
        ChipFlow {
            SlideEl.values().filter { it != SlideEl.ICON }.forEach { el ->
                Chip((if (SlideLayout.shown(el.name)) "" else "(off) ") + el.label, accent = state.editEl == el.name) { state.editEl = el.name }
            }
        }
        Spacer(Modifier.height(6.dp))
        ChipFlow {
            Chip("Smaller", accent = false) { state.resize(0.94f) }
            Chip("Bigger", accent = false) { state.resize(1.06f) }
            Chip(if (SlideLayout.shown(state.editEl)) "Hide it" else "Show it", accent = false) { SlideLayout.toggle(state.editEl) }
            Chip("Reset", accent = false) { state.resetLayout() }
            Chip("Done") { state.saveLayout(); state.editing = false }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Wall
// ---------------------------------------------------------------------------------------------

/** A slanted slice: the top edge shifted right by [skewPx]; [gapPx] keeps a thin line between neighbours. */
private class SliceShape(private val skewPx: Float, private val gapPx: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = skewPx.coerceAtMost(size.width * 0.45f)
        val p = Path().apply {
            moveTo(s + gapPx, 0f)
            lineTo(size.width - gapPx, 0f)
            lineTo(size.width - s - gapPx, size.height)
            lineTo(gapPx, size.height)
            close()
        }
        return Outline.Generic(p)
    }
}

/**
 * The Wall: a row of slanted slices of each platform's art, the one you are on wider, its logo in the middle.
 * Switching platform slides the slices in the direction you are browsing. Also used on the second screen
 * ([layout] places the logo / name / count there).
 */
@Composable
internal fun WallView(
    tiles: List<CategoryTile>,
    selected: Int,
    direction: Int,
    animate: Boolean,
    onFocus: (Int) -> Unit,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    layout: Map<String, FRect> = SlideLayout.wallDefaults,
    /** The layout editor (second screen): the three parts get an outline and can be dragged. */
    editing: Boolean = false,
    editKey: String = "LOGO",
    onEditKey: (String) -> Unit = {},
    onLayoutChange: (Map<String, FRect>) -> Unit = {}
) {
    val density = LocalDensity.current
    val latestLayout by rememberUpdatedState(layout)
    val visible = 9
    val start = (selected - visible / 2).coerceIn(0, (tiles.size - visible).coerceAtLeast(0))
    val window = tiles.drop(start).take(visible)
    val shift = remember { Animatable(0f) }
    // Update 285 (Toni: "I want this window to move between categories, not fade the new category in"): each slice keeps
    // its platform (keyed), so the wide window moves along to the next slice as it widens and the last one narrows. When
    // the row itself moves on a slice (to keep the one you're on in the middle), it slides by exactly one slice's width —
    // it was a fixed 140 dp bump while every slice swapped its picture, so the new category faded in.
    val slotDp = remember { androidx.compose.runtime.mutableFloatStateOf(140f) }
    val lastStart = remember { androidx.compose.runtime.mutableIntStateOf(start) }
    LaunchedEffect(selected) {
        val moved = start - lastStart.intValue
        lastStart.intValue = start
        if (animate && moved != 0) {
            shift.snapTo(moved * slotDp.floatValue)
            shift.animateTo(0f, tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        }
    }
    val skew = with(density) { 54.dp.toPx() }
    val gap = with(density) { 2.dp.toPx() }
    BoxWithConstraints(modifier.background(Color.Black)) {
        // The slice's own box size, read here: nested scopes below can't use the implicit maxWidth / maxHeight.
        val boxW = maxWidth
        val boxH = maxHeight
        // (One narrow slice's width: the row's width plus the overlaps, shared by the weights — 1 each, 2.8 for the wide one.)
        val n = window.size.coerceAtLeast(1)
        slotDp.floatValue = (boxW.value + (n - 1) * 54f) / (n - 1 + 2.8f)
        val accentColor = ShelfTheme.accent
        Row(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = shift.value * density.density },
            horizontalArrangement = Arrangement.spacedBy((-54).dp)
        ) {
            window.forEachIndexed { i, tile ->
                androidx.compose.runtime.key(tile.key) {
                    val index = start + i
                    val sel = index == selected
                    val weight by animateFloatAsState(if (sel) 2.8f else 1f, tween(260), label = "wallWeight")
                    WallSlice(tile, sel, skew, gap, Modifier.weight(weight).fillMaxHeight()) { if (sel) onPick(index) else onFocus(index) }
                }
            }
        }
        val wallNameRoom = with(density) { 34.sp.toDp() } * 2 + 8.dp
        val tile = tiles.getOrNull(selected)
        val r = layout["LOGO"] ?: SlideLayout.wallDefaults.getValue("LOGO")
        val name = layout["NAME"] ?: SlideLayout.wallDefaults.getValue("NAME")
        val countRect = layout["COUNT"] ?: SlideLayout.wallDefaults.getValue("COUNT")
        if (tile != null) {
            AnimatedContent(
                targetState = tile,
                transitionSpec = {
                    val dir = if (animate) direction else 0
                    // (Update 285: the logo and name move across with the window — no fading.)
                    if (dir == 0) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                    else {
                        // (From the slice it's on — one slice along — to the middle; the old one moves off the other way, going.)
                        val step = (slotDp.floatValue * density.density).toInt()
                        slideInHorizontally(tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { step * dir } togetherWith
                            (slideOutHorizontally(tween(260, easing = androidx.compose.animation.core.FastOutSlowInEasing)) { -step * dir } + fadeOut(tween(140)))
                    }
                },
                label = "wallLogo",
                modifier = Modifier.fillMaxSize()
            ) { t ->
                val art = rememberTileArt(t)
                val wPx = with(density) { boxW.toPx() }
                val hPx = with(density) { boxH.toPx() }
                // In the editor each part is outlined (the chosen one in the accent colour) and can be dragged.
                fun edit(key: String): Modifier =
                    if (!editing) Modifier
                    else Modifier
                        .border(if (editKey == key) 2.dp else 1.dp, if (editKey == key) accentColor else Color.White.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .pointerInput(key) {
                            detectDragGestures(onDragStart = { onEditKey(key) }) { change, drag ->
                                change.consume()
                                val cur = latestLayout[key] ?: return@detectDragGestures
                                onLayoutChange(latestLayout + (key to cur.copy(x = (cur.x + drag.x / wPx).coerceIn(-0.3f, 1.1f), y = (cur.y + drag.y / hPx).coerceIn(-0.3f, 1.1f))))
                            }
                        }
                Box(Modifier.fillMaxSize()) {
                    // (with a logo the box is as set; a small preview of the wall never gives more than half its height)
                    val logoH = if (art.logo != null) boxH * r.h else maxOf(boxH * r.h, minOf(wallNameRoom, boxH * 0.5f))
                    Box(
                        // (896, D913 - Thor, the largest text: the box was hardly higher than its own margin and the console's name was cut
                        // in half. It holds two lines of the name at least, about its own middle.)
                        Modifier.offset(boxW * r.x, boxH * r.y - (logoH - boxH * r.h) / 2).size(boxW * r.w, logoH)
                            .clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.35f)).then(edit("LOGO")),
                        contentAlignment = Alignment.Center
                    ) {
                        val logo = art.logo
                        if (logo != null) AsyncImage(model = logo, contentDescription = t.label, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(14.dp))
                        else LookName(t, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 34.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp), reserve = false)
                    }
                    // (Sprint 528: no logo picture - the logo box already writes the name; the small name line only in the editor)
                    if (art.logo != null || editing) Box(Modifier.offset(boxW * name.x, boxH * name.y).width(boxW * name.w).heightIn(min = boxH * name.h).then(edit("NAME")), contentAlignment = Alignment.Center) {
                        FullText(t.label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false)
                    }
                    // (763a, P5 polish: the count was a plain one-line Text in a box of a fixed share of the wall - a box made
                    // smaller in the wall editor, or a long count at x1.3, was simply cut. It shrinks to its readable minimum,
                    // then slides, like the name line above; the box keeps its size.)
                    // (893, the Thor's lower screen with large text: the box was lower than its one line - "0 Games" in half. At least a line.)
                    Box(Modifier.offset(boxW * countRect.x, boxH * countRect.y).width(boxW * countRect.w).heightIn(min = boxH * countRect.h).then(edit("COUNT")), contentAlignment = Alignment.Center) {
                        // (883: white on its own dark pill - in the theme's colour it was lost on the bright slices behind it.)
                        FullText(countText(t), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, reserve = false,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.55f)).padding(horizontal = 12.dp, vertical = 3.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WallSlice(tile: CategoryTile, selected: Boolean, skewPx: Float, gapPx: Float, modifier: Modifier, onClick: () -> Unit) {
    val latest by rememberUpdatedState(onClick)
    Box(
        modifier
            .clip(SliceShape(skewPx, gapPx))
            .background(Brush.linearGradient(listOf(Color.hsl(tile.hue.toFloat(), 0.45f, 0.30f), Color.hsl(((tile.hue + 40) % 360).toFloat(), 0.4f, 0.10f))))
            .pointerInput(Unit) { detectTapGestures { latest() } }
    ) {
        CategoryArt(tile, CardShape.TALL, Modifier.fillMaxSize())
        // The ones you are not on are dimmed so the logo and the selected slice stand out.
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = if (selected) 0.18f else 0.52f)))
    }
}

// ---------------------------------------------------------------------------------------------
// Grid
// ---------------------------------------------------------------------------------------------

@Composable
private fun GridView(
    tiles: List<CategoryTile>, selected: Int, state: PlatformBrowserState,
    onFocus: (Int) -> Unit, onPick: (Int) -> Unit, onReorder: (Int, Int) -> Unit
) {
    val tall = Features.pbTallCards.value
    val rows = if (tall) 1 else 2
    val gridState = rememberLazyGridState()
    val columnFirst = selected / rows
    LaunchedEffect(selected, rows) {
        val info = gridState.layoutInfo
        val visible = info.visibleItemsInfo
        val first = visible.firstOrNull()?.index ?: 0
        val last = visible.lastOrNull()?.index ?: 0
        if (visible.isEmpty() || selected <= first + rows - 1 || selected >= last - rows + 1) {
            val to = (columnFirst - 1).coerceAtLeast(0) * rows
            if (StepPace.held()) gridState.scrollToItem(to) else gridState.animateScrollToItem(to) // (896, D915)
        }
    }
    val latestTiles by rememberUpdatedState(tiles)
    val latestReorder by rememberUpdatedState(onReorder)
    val latestFocus by rememberUpdatedState(onFocus)
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    // Update 212: the card being dragged (by its key), the finger and the edge scroll (as the classic category screen).
    val drag = remember { DragState() }
    fun cardAt(p: androidx.compose.ui.geometry.Offset): Int? = gridState.layoutInfo.visibleItemsInfo.firstOrNull { info ->
        p.x >= info.offset.x && p.x < info.offset.x + info.size.width && p.y >= info.offset.y && p.y < info.offset.y + info.size.height
    }?.index
    fun moveUnder(p: androidx.compose.ui.geometry.Offset) {
        val k = drag.key ?: return
        val cur = latestTiles.indexOfFirst { it.key == k }
        val target = cardAt(p) ?: return
        // (A console only swaps with consoles: All games, Favorites… keep their places here.)
        if (cur >= 0 && target != cur && latestTiles.getOrNull(target)?.platform != null) {
            latestReorder(cur, target)
            state.grabbed = target
            latestFocus(target)
        }
    }
    LaunchedEffect(drag.edge != 0f) {
        while (drag.edge != 0f && drag.key != null) {
            androidx.compose.runtime.withFrameNanos { }
            gridState.scrollBy(drag.edge)
            drag.pos?.let { moveUnder(it) }
        }
    }
    LazyHorizontalGrid(
        rows = GridCells.Fixed(rows),
        state = gridState,
        // Update 212: hold a console's card to pick it up and drag it (always — the "Drag-and-drop reorder" switch is
        // gone); near the left or right edge the grid scrolls on. Held, any other card opens its options.
        modifier = Modifier.fillMaxSize().padding(top = 70.dp, bottom = 44.dp).pointerInput(Unit) {
            val slop = viewConfiguration.touchSlop
            val holdMs = viewConfiguration.longPressTimeoutMillis
            val edgePx = 56.dp.toPx()
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                val start = cardAt(down.position) ?: return@awaitEachGesture
                val ended = withTimeoutOrNull(holdMs) {
                    var stop = false
                    while (!stop) {
                        val c = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                        if (c == null || !c.pressed || (c.position - down.position).getDistance() > slop) stop = true
                    }
                    true
                }
                if (ended == true) return@awaitEachGesture
                val tile = latestTiles.getOrNull(start) ?: return@awaitEachGesture
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                if (tile.platform == null) {
                    // Not a console: its options (it can't move in the grid).
                    state.options = tile
                } else {
                    state.grabbed = start
                    latestFocus(start)
                    drag.key = tile.key
                }
                // The rest of this touch belongs to the hold (no tap on the card when the finger lifts).
                while (true) {
                    val c = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                    c.consume()
                    if (!c.pressed) break
                    if (drag.key == null) continue
                    drag.pos = c.position
                    drag.edge = when {
                        c.position.x < edgePx -> -(edgePx - c.position.x).coerceAtMost(edgePx) / 4f
                        c.position.x > size.width - edgePx -> (c.position.x - (size.width - edgePx)).coerceAtMost(edgePx) / 4f
                        else -> 0f
                    }
                    moveUnder(c.position)
                }
                drag.edge = 0f; drag.pos = null
                if (drag.key != null) { drag.key = null; state.grabbed = -1 }
            }
        },
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 32.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(tiles, key = { _, t -> t.key }) { index, tile ->
            val isSel = index == selected
            val grabbed = state.grabbed == index
            val latestSel by rememberUpdatedState(isSel)
            val latestIndex by rememberUpdatedState(index)
            Box {
                GridCard(
                    tile, tall, isSel, grabbed,
                    Modifier.pointerInput(tile.key) {
                        detectTapGestures(
                            onTap = { if (state.grabbed >= 0) state.grabbed = -1 else if (latestSel) onPick(latestIndex) else onFocus(latestIndex) }
                        )
                    }
                )
                // (Update 212: a console's drag handle on the card you're on, and on the one you're moving.)
                if (tile.platform != null && (isSel || grabbed)) DragHandleBadge(Modifier.align(Alignment.TopEnd).padding(6.dp))
            }
        }
    }
}

@Composable
private fun GridCard(tile: CategoryTile, tall: Boolean, selected: Boolean, grabbed: Boolean, modifier: Modifier) {
    val art = rememberTileArt(tile)
    val scale by animateFloatAsState(if (grabbed) 1.08f else if (selected) 1.04f else 1f, tween(160), label = "gridCard")
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .fillMaxHeight()
            .aspectRatio(if (tall) 2f / 3f else 16f / 10f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color.hsl(tile.hue.toFloat(), 0.45f, 0.28f), Color.hsl(((tile.hue + 40) % 360).toFloat(), 0.4f, 0.10f))))
            .border(if (selected || grabbed) 3.dp else 0.dp, if (grabbed) Color.White else if (selected) ShelfTheme.accent else Color.Transparent, shape)
    ) {
        CategoryArt(tile, if (tall) CardShape.TALL else CardShape.WIDE, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))))
        val logo = art.logo
        Column(Modifier.align(Alignment.BottomStart).padding(10.dp)) {
            if (logo != null && Features.pbShowLogo.value) AsyncImage(model = logo, contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.CenterStart, modifier = Modifier.height(26.dp).fillMaxWidth(0.8f))
            if (Features.pbShowName.value) LookName(tile, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, lineHeight = androidx.compose.ui.unit.TextUnit(1.143f, androidx.compose.ui.unit.TextUnitType.Em), reserve = false)
            if (Features.pbShowCount.value) FullText(countText(tile), color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp, maxLines = 1, reserve = false)
        }
        // (764a: two rows of wide cards - a picked-up card also moves ▲ ▼ inside its column.)
        if (grabbed) Text(
            if (tall) "◀ ▶" else "◀ ▶ ▲ ▼", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f)).padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
