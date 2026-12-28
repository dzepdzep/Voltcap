package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.shelf.launcher.data.ArtOverride
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.CardSize
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

/*
 * Update 847 (owner, 26 Dec 2026, with a picture: "i want tile home to be able to show something like this"). Tile home › Big cover:
 * the game you're on as a big tall cover at the left with its name and play time beside it, the others smaller on the same
 * floor, your collections as folders between them and the round buttons in a pill at the top. Off by default; the "Big cover"
 * presets and Layout options turn it on. The row of square tiles (TileHome.kt) is untouched when it's off.
 */
internal object TileBig {
    val on: Boolean get() = Features.tileBig.state.value
    /** A cover's width to its height: whole covers, nothing cut off. */
    const val ASPECT = 2f / 3f
    /** The other games' size next to the big one. */
    const val SMALL = 0.64f
    /** A folder after every so many games. */
    const val EVERY = 2

    /** The folder you're on (its place in the folders shown); null = a game. */
    var folder by mutableStateOf<Int?>(null)
    /** The folders shown now, and how many games there are (for the D-pad). */
    @Volatile var shown: List<TileFolder> = emptyList()
    @Volatile var games: Int = 0
    /** The category a folder opened, so B goes back out of it. */
    @Volatile var opened: String? = null
    /** Where the pill at the top ends (root px): the row keeps clear of it. */
    var pillBottomPx by mutableStateOf(0f)

    /** What stands at each place: a game's index, or -1 - the folder's index. The folders sit between the first games. */
    fun places(games: Int, folders: Int): IntArray {
        val out = IntArray(games + folders)
        var g = 0; var f = 0; var i = 0
        while (i < out.size) {
            if (f < folders && (g >= games || (g > 0 && g % EVERY == 0 && (i == 0 || out[i - 1] >= 0)))) out[i++] = -1 - f++
            else out[i++] = g++
        }
        return out
    }

    /**
     * ◀ ▶ onto or off a folder: true when the step was taken here ([toGame] picks the game walked onto); false = an ordinary
     * step from game to game.
     */
    fun step(right: Boolean, focus: Int, loop: Boolean, toGame: (Int) -> Unit): Boolean {
        val folders = shown.size
        if (!on || folders == 0 || games <= 0) return false
        val p = places(games, folders)
        val here = p.indexOf(folder?.let { -1 - it } ?: focus.coerceIn(0, games - 1))
        if (here < 0) return false
        val next = (here + if (right) 1 else -1).let { if (loop) it.mod(p.size) else it.coerceIn(0, p.lastIndex) }
        if (folder == null && p[next] >= 0) return false
        StepPace.mark() // (852: a held button runs over the folders at the same pace)
        if (p[next] < 0) folder = -1 - p[next] else { folder = null; toGame(p[next]) }
        return true
    }
}

/** A collection as a folder in the row. */
internal class TileFolder(val key: String, val name: String, val count: Int, val covers: List<String>)

/** The folders of the row: your own collections with games in them, only among all games (a console's games stay a plain row). */
internal fun tileFolders(
    collections: List<com.shelf.launcher.data.ShelfCollection>, games: List<Game>, allGames: Boolean, cover: (Game) -> String?
): List<TileFolder> {
    if (!allGames || collections.isEmpty()) return emptyList()
    val byKey = games.associateBy { it.stableKey }
    return collections.filter { it.kind == com.shelf.launcher.data.ShelfCollection.Kind.USER }.mapNotNull { c ->
        val inIt = c.keys.mapNotNull { byKey[it] }
        if (inIt.isEmpty()) null else TileFolder(c.key, c.name, inIt.size, inIt.asSequence().mapNotNull(cover).distinct().take(3).toList())
    }
}

/**
 * Where everything stands, in dp, for a place [p] in the row that may lie between two games (the row glides through it, so the
 * covers' sizes, their places and the scrolling always belong together). Pure.
 */
internal class TileBigGeo(val bigH: Float, val gap: Float, val start: Float, val rowW: Float, val n: Int, val loop: Boolean) {
    val bigW = bigH * TileBig.ASPECT
    val smallH = bigH * TileBig.SMALL
    val smallW = smallH * TileBig.ASPECT
    val stride = smallW + gap
    /** What the big cover takes more than a small one, with a little more air around its frame. */
    private val more = bigW - smallW + 2 * AIR
    /** How much of the game before shows at the left edge. */
    private val peek = smallW * 0.3f + gap
    private val total = n * stride - gap + more
    private val last = (total + 2 * start - rowW).coerceAtLeast(0f)

    fun grow(i: Int, p: Float): Float = (1f - abs(i - p)).coerceAtLeast(0f)
    fun width(i: Int, p: Float): Float = smallW + (bigW - smallW) * grow(i, p)
    fun height(i: Int, p: Float): Float = smallH + (bigH - smallH) * grow(i, p)
    fun scroll(p: Float): Float = if (loop) p * stride - peek else (p * stride - peek * p.coerceIn(0f, 1f)).coerceIn(0f, last)
    /** The left edge of place [i] on the screen. */
    fun left(i: Int, p: Float): Float {
        val a = floor(p).toInt(); val f = p - a
        val before = when { i <= a -> 0f; i == a + 1 -> 1f - f; else -> 1f }
        return start + i * stride + more * before - scroll(p) + AIR * grow(i, p)
    }
    /** The left edge of the big cover, gliding from place to place. */
    fun bigLeft(p: Float): Float = start + p * stride - scroll(p) + AIR
    /** The name stands at the right of the big cover; near the end of the row, where there's no room, at its left. */
    fun nameRight(place: Int): Boolean = rowW - start - (bigLeft(place.toFloat()) + bigW + gap + AIR) >= maxOf(rowW * 0.36f, 170f)
    fun nameWidth(place: Int): Float {
        val x = bigLeft(place.toFloat())
        return (if (nameRight(place)) rowW - start - (x + bigW + gap + AIR) else x - gap - AIR - start).coerceAtLeast(80f)
    }
    /** The places that can be seen while the row stands at [p]. */
    fun visible(p: Float): IntRange {
        val from = floor(scroll(p) / stride).toInt() - 1
        val to = ceil((scroll(p) + rowW) / stride).toInt() + 1
        return if (loop) from..to else from.coerceAtLeast(0)..to.coerceAtMost(n - 1)
    }

    companion object {
        const val AIR = 5f
        /** Enough games that none shows twice when the row goes round. */
        fun canLoop(n: Int, rowW: Float, stride: Float): Boolean = n >= ceil(rowW / stride).toInt() + 5
    }
}

/** The big cover's height: Card size and Tile size as for the square tiles, or exactly [across] games across the screen. */
internal fun tileBigHeight(size: CardSize, scale: Float, screenW: Float, screenH: Float, across: Int, gapK: Float): Float {
    val most = minOf(screenH * 0.62f, screenW * 0.42f / TileBig.ASPECT)
    if (across > 0) {
        val small = (screenW - 44f) / ((across - 1) * (1f + 0.08f * gapK) + 1f / TileBig.SMALL)
        return (small / TileBig.ASPECT / TileBig.SMALL).coerceIn(90f, most)
    }
    val share = when (size) { CardSize.SMALL -> 0.41f; CardSize.MEDIUM -> 0.48f; CardSize.LARGE -> 0.55f }
    return (screenH * share * scale).coerceIn(90f, maxOf(90f, most))
}

/** Under the name: "12 h 30 m played · 2 days ago · 12 / 45". */
internal fun tileBigFacts(g: Game, playtimeMs: Long?, lastPlayed: Long?, p: RaGameProgress?): String {
    val time = stylePlaytime(playtimeMs, played = (lastPlayed ?: 0L) > 0L)
    val total = p?.NumPossibleAchievements ?: 0
    return listOfNotNull(
        if (time == "Never played") "Not played yet" else "$time played",
        lastPlayed?.takeIf { it > 0L }?.let { lastPlayedLabel(it) },
        if (total > 0) "${p?.NumAchieved ?: 0} of $total achievements" else null
    ).joinToString("  ·  ")
}

@Composable
internal fun TileBigRow(
    games: List<Game>,
    folders: List<TileFolder>,
    art: Map<String, GameArt>,
    artOverrides: Map<String, ArtOverride>,
    focusedIndex: Int,
    raProgress: Map<String, RaGameProgress>,
    favorites: Set<String>,
    cardArtType: CardArtType,
    cardSize: CardSize,
    dimmed: Boolean,
    onFocus: (Int) -> Unit,
    onOpen: (Game) -> Unit,
    onOpenFolder: (TileFolder) -> Unit,
    /** Under the name: how long you've played it, … */
    facts: (Game) -> String,
    lastPlayedAt: Map<String, Long> = emptyMap(),
    physicalMedia: Map<String, List<Pair<String, String>>> = emptyMap(),
    screenshots: Map<String, List<String>> = emptyMap(),
    awards: Map<String, com.shelf.launcher.data.RaAward> = emptyMap(),
    nameAnchor: TileNameAnchor? = null,
    onTilesTop: ((Float) -> Unit)? = null,
    onTilesMid: ((Float) -> Unit)? = null,
    onNeedPhysical: (Game) -> Unit = {},
    onNeedScreenshots: (Game) -> Unit = {},
    loop: Boolean = LocalCardLook.current.loopRow
) {
    com.shelf.launcher.Breadcrumbs.mark("TileBigRow")
    if (games.isEmpty()) return
    val screen = screenSizeDp()
    val density = LocalDensity.current
    val gapK = Features.tilesSpacing.state.value / 100f
    var rowWidth by remember { mutableStateOf(0.dp) }
    val rowW = (if (rowWidth > 0.dp) rowWidth else screen.width).value
    val bigH = tileBigHeight(cardSize, LocalTileScale.current, rowW, screen.height.value, Features.rowGamesFor(com.shelf.launcher.data.HomeLayout.TILES), gapK)
    val places = remember(games.size, folders.size) { TileBig.places(games.size, folders.size) }
    val n = places.size
    val gap = maxOf(11f, bigH * TileBig.SMALL * TileBig.ASPECT * 0.08f) * gapK
    val start = 18f
    val looping = loop && TileBigGeo.canLoop(n, rowW, bigH * TileBig.SMALL * TileBig.ASPECT + gap)
    val geo = remember(bigH, gap, rowW, n, looping) { TileBigGeo(bigH, gap, start, rowW, n, looping) }
    val folderOn = TileBig.folder?.takeIf { it in folders.indices }
    val focus = focusedIndex.coerceIn(0, games.lastIndex)
    val slot = places.indexOf(folderOn?.let { -1 - it } ?: focus).coerceAtLeast(0)

    // The place on the endless row: the nearest copy of the game walked onto. A new list starts over.
    val turn = remember { intArrayOf(slot, n, 0, CategorySlide.changes) }
    if (turn[1] != n || !looping || turn[2] == 0 || turn[3] != CategorySlide.changes) { turn[0] = slot; turn[1] = n; turn[2] = if (looping) 1 else 0 }
    else {
        var d = slot - turn[0].mod(n)
        if (d > n / 2) d -= n else if (d < -(n / 2)) d += n
        turn[0] += d
    }
    turn[3] = CategorySlide.changes
    val v = turn[0]
    val place = remember(CategorySlide.changes) { Animatable(v.toFloat()) }
    val run = remember(v) { StepPace.held() }
    fun placeNow() = heldNear(place.value, v.toFloat(), run) // (867, D760)
    LaunchedEffect(v, n, looping) {
        // A category change, a long way or another list: simply there (rule 14).
        if (CategorySlide.justChanged() || abs(v - place.value) > maxOf(TRAIL.toFloat(), ceil(rowW / geo.stride))) place.snapTo(v.toFloat())
        else place.glideOn(v.toFloat(), edgeSpring(dockMotion()))
    }

    if (nameAnchor != null) {
        // The category's name lines up with the row's left edge.
        val still = remember { Animatable(0f) }
        nameAnchor.nameX = still; nameAnchor.scroll = still; nameAnchor.align = -1
        nameAnchor.metrics = remember(geo) { TileRowMetrics(geo.bigW.dp, geo.gap.dp, geo.start.dp, maxOf(1, (rowW / geo.stride).toInt())) }
    }

    val hidden = LocalHiddenMedia.current
    val mixed = remember(games) { mixedConsoles(games) }
    val realRef = remember(games, cardArtType) { realCaseRef(cardArtType, games) }
    val seenAll by com.shelf.launcher.data.AchievementSeen.all.collectAsState()
    LaunchedEffect(focus, cardArtType, games.size) {
        val shots = cardArtType == CardArtType.SCREENSHOT
        if (!shots && !cardArtType.wantsMedia()) return@LaunchedEffect
        kotlinx.coroutines.delay(150)
        for (i in intArrayOf(focus, focus + 1, focus - 1, focus + 2, focus + 3, focus + 4)) {
            val g = games.getOrNull(if (looping) i.mod(games.size) else i) ?: continue
            if (shots) { if (!screenshots.containsKey(g.stableKey)) { onNeedScreenshots(g); kotlinx.coroutines.delay(100) } }
            else if (!physicalMedia.containsKey(g.stableKey)) { onNeedPhysical(g); kotlinx.coroutines.delay(100) }
        }
    }
    val context = LocalContext.current
    fun coverOf(g: Game) = artOverrides[g.stableKey]?.cover ?: art[g.stableKey]?.gridUrl
    LaunchedEffect(focus / 6, games.size) {
        val handles = prefetchThumbs(context, ((focus - 14)..(focus + 16)).mapNotNull { games.getOrNull(if (looping) it.mod(games.size) else it)?.let(::coverOf) })
        try { kotlinx.coroutines.awaitCancellation() } finally {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { kotlinx.coroutines.delay(1500) }
            handles.forEach { it.dispose() }
        }
    }

    val nowSlot by rememberUpdatedState(v)
    fun goTo(s: Int) {
        val what = places[if (looping) s.mod(n) else s.coerceIn(0, n - 1)]
        if (what < 0) TileBig.folder = -1 - what else { TileBig.folder = null; onFocus(what) }
    }
    val go by rememberUpdatedState(::goTo)
    val ring = 8.dp
    Box(
        Modifier.fillMaxWidth().categorySlide().onSizeChanged { rowWidth = with(density) { it.width.toDp() } }
            .height(geo.bigH.dp + ring * 2)
            .layout { m, c -> val pl = m.measure(c); layout(pl.width, pl.height, mapOf(TilesMidLine to pl.height / 2, TilesTopLine to 0)) { pl.place(0, 0) } }
            .onGloballyPositioned { onTilesTop?.invoke(it.positionInRoot().y); onTilesMid?.invoke(it.positionInRoot().y + it.size.height / 2f) }
            .pointerInput(geo) {
                val step = geo.stride.dp.toPx()
                var moved = 0f; var target = 0
                detectHorizontalDragGestures(onDragStart = { moved = 0f; target = nowSlot }, onHorizontalDrag = { change, by ->
                    change.consume(); moved += by
                    while (abs(moved) >= step) {
                        val d = if (moved < 0f) 1 else -1
                        moved += d * step
                        target = if (looping) target + d else (target + d).coerceIn(0, n - 1)
                        go(target)
                    }
                })
            }
    ) {
        // The row's own fade under a row-style game window, as the square tiles do.
        val faded = ActiveWinMotion.value != Features.WinMotion.NONE
        // (851, D741: and back to where the row still is - with Right held it runs two or three games behind.)
        val reach = trailing(v) { placeNow() }
        val settled = minOf(geo.visible(reach.first.toFloat()).first, geo.visible(v.toFloat()).first)..maxOf(geo.visible(reach.last.toFloat()).last, geo.visible(v.toFloat()).last)
        // One step's worth on both sides, so nothing pops in at the edges on the way.
        for (i in ((settled.first - 1)..(settled.last + 1)).filter { looping || it in 0 until n }) {
            val what = places[i.mod(n)]
            val on = i == v
            val at = Modifier.layout { m, _ ->
                val p = placeNow()
                val w = geo.width(i, p).dp.roundToPx(); val h = geo.height(i, p).dp.roundToPx()
                val pl = m.measure(Constraints.fixed(w, h))
                layout(w, h) { pl.place(0, 0) }
            }
            val spot = Modifier.zIndex(if (on) 1f else 0f).offsetPx {
                val p = placeNow()
                IntOffset(geo.left(i, p).dp.roundToPx(), ring.roundToPx() + geo.bigH.dp.roundToPx() - geo.height(i, p).dp.roundToPx())
            }.then(if (faded) Modifier.graphicsLayer { alpha = RowReveal.alphaFor(on) } else Modifier)
            if (what < 0) {
                val f = folders[-1 - what]
                key(f.key, if (looping) i.floorDiv(n) else 0) {
                    TileFolderCard(f, on, dimmed, onTap = { if (on) onOpenFolder(f) else go(i) }, modifier = spot.then(at))
                }
            } else {
                val game = games[what]
                key(game.stableKey, if (looping) i.floorDiv(n) else 0) {
                    val kind = artForGame(cardArtType, game.platform, hidden, mixed, gameKey = game.stableKey)
                    HomeTile(
                        game = game, art = art[game.stableKey], override = artOverrides[game.stableKey],
                        focused = on, dimmed = dimmed, tile = (geo.smallW * 1.12f).dp, tallPx = with(density) { geo.bigH.dp.roundToPx() },
                        progress = raProgress[game.stableKey], favorite = game.stableKey in favorites, cardArtType = kind,
                        typedArtUrl = typedArtFor(kind, physicalMedia[game.stableKey], screenshots[game.stableKey], game.platform, game.stableKey),
                        award = awards[game.stableKey], realCase = realRef, mixed = mixed, asDisc = cardArtType == CardArtType.DISC,
                        living = livingLook(lastPlayedAt[game.stableKey], raProgress[game.stableKey],
                            freshUnlock = com.shelf.launcher.data.AchievementSeen.keyFor(game)?.let { seenAll[it]?.glow?.isNotEmpty() } == true),
                        onTap = { if (on) onOpen(game) else go(i) },
                        modifier = spot.then(at).then(if (on) Modifier.focusedCard() else Modifier)
                    )
                }
            }
        }
        // The name and the play time, beside the big cover and over the others.
        val f = folderOn?.let { folders[it] }
        val game = games[focus]
        val name = f?.name ?: LocalTitleOptions.current.display(game.name)
        val under = f?.let { if (it.count == 1) "1 game" else "${it.count} games" } ?: facts(game)
        val right = geo.nameRight(v)
        val ts = LocalTileScale.current.coerceIn(0.85f, 1.3f)
        val style = nameTextStyle(com.shelf.launcher.data.NameBackdrop.SHADOW)
        val align = if (right) TextAlign.Start else TextAlign.End
        Column(
            Modifier.zIndex(2f)
                .layout { m, _ ->
                    val w = geo.nameWidth(v).dp.roundToPx()
                    val pl = m.measure(Constraints(minWidth = w, maxWidth = w, maxHeight = ((geo.bigH - geo.smallH - 4f).dp).roundToPx().coerceAtLeast(1)))
                    layout(pl.width, pl.height) {
                        val x = geo.bigLeft(placeNow()).dp.toPx()
                        val gapPx = (geo.gap + TileBigGeo.AIR).dp.toPx()
                        pl.place((if (right) x + geo.bigW.dp.toPx() + gapPx else x - gapPx - w).toInt(), ring.roundToPx())
                    }
                }
                .then(if (faded) Modifier.graphicsLayer { alpha = RowReveal.sharedAlpha() } else Modifier)
                .riseOnChange(f?.key ?: game.stableKey, floor = 0.5f, ms = 180)
        ) {
            FullText(name, color = Color.White, fontSize = 20.sp * ts, fontWeight = FontWeight.SemiBold, maxLines = 1, textAlign = align, style = style, modifier = Modifier.fillMaxWidth())
            FullText(under, color = Color.White.copy(alpha = 0.86f), fontSize = 13.sp * ts, fontWeight = FontWeight.Medium, maxLines = 1, textAlign = align, style = style,
                modifier = Modifier.fillMaxWidth().padding(top = 1.dp))
        }
    }
}

/** An offset read while placing (the row glides without anything being made again). */
private fun Modifier.offsetPx(at: androidx.compose.ui.unit.Density.() -> IntOffset): Modifier = layout { m, _ ->
    val pl = m.measure(Constraints())
    layout(pl.width, pl.height) { val o = at(); pl.place(o.x, o.y) }
}

/** A collection as a folder: a tab, its name, a few of its covers and how many games are in it. */
@Composable
private fun TileFolderCard(f: TileFolder, focused: Boolean, dimmed: Boolean, onTap: () -> Unit, modifier: Modifier) {
    val accent = ShelfTheme.accent
    val hue = (f.name.lowercase().hashCode().mod(360)).toFloat()
    val front = remember(f.name) { Color.hsl(hue, 0.52f, 0.42f) }
    val back = remember(f.name) { Color.hsl(hue, 0.5f, 0.31f) }
    val tap by rememberUpdatedState(onTap)
    val ringOn = focused && !dimmed
    Box(
        modifier.qaGeom("folder:${f.key}", focused)
            .semantics { contentDescription = "${f.name}, ${f.count} games" }
            .drawBehind {
                val r = CornerRadius(7.dp.toPx())
                val tab = size.height * 0.07f
                // The tab at the back, then the front with a soft light at its top edge.
                drawRoundRect(back, Offset(size.width * 0.46f, 0f), Size(size.width * 0.54f, tab * 3f), r)
                drawRoundRect(back, Offset(0f, tab * 0.55f), Size(size.width, size.height * 0.4f), r)
                drawRoundRect(front, Offset(0f, tab), Size(size.width, size.height - tab), r)
                drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(0.5f, tab + 0.5f), Size(size.width - 1f, size.height - tab - 1f), r, style = Stroke(1.dp.toPx()))
                if (focused) {
                    val w = 2.5.dp.toPx(); val out = 3.dp.toPx() + w / 2f
                    drawRoundRect(lerp(accent, Color.White, 0.4f), Offset(-out, -out), Size(size.width + 2 * out, size.height + 2 * out),
                        CornerRadius(r.x + out), alpha = if (ringOn) 1f else 0.45f, style = Stroke(w))
                }
            }
            .pointerInput(f.key) { detectTapGestures { tap() } }
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 6.dp).padding(top = 14.dp, bottom = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            FullText(f.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Box(Modifier.fillMaxWidth().weight(1f).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                val covers = f.covers
                val mid = (covers.size - 1) / 2f
                covers.forEachIndexed { i, url ->
                    AsyncImage(
                        rememberStyleArtRequest(url), null, contentScale = ContentScale.Crop,
                        modifier = Modifier.zIndex(if (i == covers.size / 2) 1f else 0f)
                            .layout { m, c ->
                                val h = minOf(c.maxHeight.toFloat(), c.maxWidth * 0.62f / TileBig.ASPECT) * 0.94f
                                val pl = m.measure(Constraints.fixed((h * TileBig.ASPECT).toInt().coerceAtLeast(1), h.toInt().coerceAtLeast(1)))
                                layout(pl.width, pl.height) { pl.place(((i - mid) * pl.width * 0.34f).toInt(), 0) }
                            }
                            .graphicsLayer {
                                rotationZ = (i - mid) * 9f
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(3.dp); clip = true; shadowElevation = 3.dp.toPx()
                            }
                            .background(back)
                    )
                }
            }
            FullText(if (f.count == 1) "1 game" else "${f.count} games", color = Color.White.copy(alpha = 0.85f), fontSize = 10.5.sp, maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

/**
 * The round buttons as a pill in the middle of the top (or the bottom, with the row at the top): on the status bar's line when it
 * fits between the profiles and the clock, right under it when it doesn't.
 */
@Composable
internal fun TileBigPill(top: Boolean, leftBusyPx: Float, rightBusyPx: Float?, barBottomPx: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize().layout { m, c ->
        val pl = m.measure(Constraints(maxWidth = c.maxWidth))
        layout(c.maxWidth, c.maxHeight) {
            val x = (c.maxWidth - pl.width) / 2
            val clear = 14.dp.toPx()
            val fits = x >= leftBusyPx + clear && x + pl.width <= (rightBusyPx ?: c.maxWidth.toFloat()) - clear
            val y = when {
                !top -> c.maxHeight - pl.height - 6.dp.roundToPx()
                fits -> 8.dp.roundToPx()
                else -> maxOf(barBottomPx, 36.dp.toPx()).toInt() + 4.dp.roundToPx()
            }
            pl.place(x, y)
        }
    }) {
        Box(Modifier.onGloballyPositioned { val b = if (top) it.positionInRoot().y + it.size.height else 0f; if (TileBig.pillBottomPx != b) TileBig.pillBottomPx = b }) { content() }
    }
}
