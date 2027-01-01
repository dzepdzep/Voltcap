package com.shelf.launcher.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.NameBackdrop
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

/*
 * 936 (owner, 1 Jan 2027: "i dont like the cube game popup, make it much better, something like the first screen on it"): Cube menu's game
 * window is Cube menu's own room now (CubeHub.kt) - the violet light, the rays, the floor - with the glass cube standing in it, and the game
 * on the cube: its cover on the face turned to you, Details on the top, the achievements on the right face, Options on the small cube in front,
 * as the home's cube carries Games, Systems, Apps and Settings. The cube turns to the page you are on; a tap on a face opens it. The name,
 * the facts and the keys stand beside it with no box round them. (Was a flat slab in front of a black screen.)
 */

/** Where the cube and the words stand in a window of [w] x [h] dp. Pure. */
internal class CubeRoom(val beside: Boolean, val cubeW: Float, val cubeH: Float, val half: Float, val cy: Float)

/** How much of a face the cover takes, and how far it stands out of the glass (half edges). */
internal const val CUBE_ART = 0.86f
internal const val CUBE_ART_Z = 1.05f

internal fun cubeRoom(w: Float, h: Float, font: Float): CubeRoom {
    val beside = w >= 440f && w > h * 1.1f
    // (Large text needs its width: the cube's share gives some up.)
    val cubeW = if (beside) w * (0.42f - ((font - 1f) * 0.12f).coerceIn(0f, 0.08f)) else w
    val cubeH = if (beside) h else h * 0.36f
    // Turned, the cube is about 3.1 half edges wide with its glow; with its floor and the small cube 3.5 high.
    val half = minOf(cubeW / 3.1f, cubeH / 3.5f, 150f)
    return CubeRoom(beside, cubeW, cubeH, half, cubeH / 2f - half * 0.2f)
}

/** Yaw and pitch of the cube for a page, in degrees: the face that is the page comes round to you. Pure. */
internal fun cubeWinPose(p: WinPage): Pair<Float, Float> = when (p) {
    WinPage.DETAILS -> -30f to 42f
    WinPage.TROPHIES -> -58f to 20f
    else -> -25f to 23f
}

/** A point ([x], [y], [z] in half edges) of the cube turned by [yaw] then tipped by [pitch] (radians), from its middle, in half edges. Pure. */
internal fun cubePoint(x: Float, y: Float, z: Float, yaw: Float, pitch: Float, out: FloatArray, at: Int) {
    val x1 = x * cos(yaw) + z * sin(yaw)
    val z1 = -x * sin(yaw) + z * cos(yaw)
    val y2 = y * cos(pitch) - z1 * sin(pitch)
    val k = CUBE_F / (CUBE_F - (y * sin(pitch) + z1 * cos(pitch)))
    out[at] = x1 * k; out[at + 1] = -y2 * k
}

/** The cover's place while the cube faces you flat, in half edges across (the camera brings what stands nearer closer). */
internal const val CUBE_ART_FLAT = 2f * CUBE_ART * CUBE_F / (CUBE_F - CUBE_ART_Z)

/** How far the cube has turned to its page's pose at [reveal]: flat while the cover is on its way to it, so it lands on the face as it is. Pure. */
internal fun cubeWinTurn(reveal: Float): Float { val t = sceneStage(reveal, 0.45f, 1f); return t * t * (3f - 2f * t) }

@Composable
internal fun cubeWinTint(): Color {
    val pick = Features.cubeTint.state.value
    return if (pick == Features.CubeTint.THEME) ShelfTheme.accent else lerp(Color(pick.argb), Color(0xFFB07CFF), 0.35f)
}

@Composable
private fun cubeWinMoves(): Boolean = !Features.cubeReducedMotion.state.value && rememberAnimationsEnabled() && !LocalLiteEffects.current &&
    rememberIsActive() && !HomeIdle.calm && Features.cubeIdle.state.value

/** The room behind the window, over the whole screen; [shown] 0..1 (read while drawing). */
@Composable
internal fun CubeWinRoom(shown: () -> Float) {
    val tint = cubeWinTint()
    val clock = rememberGcClock(cubeWinMoves(), 1f, 30)
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = shown().coerceIn(0f, 1f) }) {
        CubeBackdrop(Modifier.fillMaxSize())
        Spacer(Modifier.fillMaxSize().drawWithCache {
            val wide = size.width > size.height * 1.1f
            val cx = if (wide) size.width * 0.235f else size.width / 2f
            val cy = if (wide) size.height * 0.48f else size.height * 0.2f
            val glow = Brush.radialGradient(listOf(tint.copy(alpha = 0.34f), Color.Transparent), Offset(cx, cy), size.minDimension * 0.8f)
            val blue = Brush.radialGradient(listOf(Color(0xFF3A6BFF).copy(alpha = 0.14f), Color.Transparent), Offset(size.width * 0.82f, size.height * 0.2f), size.minDimension * 0.7f)
            val pink = Brush.radialGradient(listOf(Color(0xFFE04BFF).copy(alpha = 0.12f), Color.Transparent), Offset(size.width * 0.12f, size.height * 0.85f), size.minDimension * 0.6f)
            onDrawBehind {
                drawRect(glow); drawRect(blue); drawRect(pink)
                val t = clock.floatValue
                hubRays(cx, t, tint)
                hubSpecks(t, tint, if (wide) size.width * 0.4f else size.width, clear = true)
            }
        })
    }
}

/** The cube's motion, shared by the cube and the cover on it. */
private class CubeWinPose(val yaw: () -> Float, val pitch: () -> Float, val bob: () -> Float)

@Composable
internal fun CubeTurnFace(ctx: WinSceneCtx) {
    val tint = cubeWinTint()
    val a = lerp(tint, Color.White, 0.45f)
    val glass = lerp(tint, Color.Black, 0.74f)
    val font = LocalDensity.current.fontScale
    val room = cubeRoom(ctx.maxW.value, ctx.maxH.value, font)
    // (Beside an inspected piece the piece is the game: the words alone.)
    if (ctx.inspecting) { Box(Modifier.width(ctx.maxW).height(ctx.maxH)) { CubeWords(ctx, a, Modifier.fillMaxSize()) } }
    else if (room.beside) Row(Modifier.width(ctx.maxW).height(ctx.maxH)) {
        CubeStand(ctx, room, tint, a, glass)
        CubeWords(ctx, a, Modifier.weight(1f).fillMaxSize().padding(start = 10.dp, top = 6.dp))
    }
    else Column(Modifier.width(ctx.maxW).height(ctx.maxH)) {
        CubeStand(ctx, room, tint, a, glass)
        CubeWords(ctx, a, Modifier.weight(1f).fillMaxSize().padding(top = 6.dp))
    }
}

/** The glass cube with the game on it. */
@Composable
private fun CubeStand(ctx: WinSceneCtx, room: CubeRoom, tint: Color, a: Color, glass: Color) {
    val density = LocalDensity.current
    val reduced = Features.cubeReducedMotion.state.value || !rememberAnimationsEnabled()
    val clock = rememberGcClock(cubeWinMoves(), 1f, 30)
    val (yawT, pitchT) = cubeWinPose(ctx.page)
    val yawA = remember { Animatable(yawT) }
    val pitchA = remember { Animatable(pitchT) }
    LaunchedEffect(yawT, pitchT, reduced) {
        if (reduced) { yawA.snapTo(yawT); pitchA.snapTo(pitchT); return@LaunchedEffect }
        kotlinx.coroutines.coroutineScope {
            launch { yawA.animateTo(yawT, spring(dampingRatio = 0.78f, stiffness = 170f)) }
            launch { pitchA.animateTo(pitchT, spring(dampingRatio = 0.78f, stiffness = 170f)) }
        }
    }
    val pose = remember(ctx.reveal) {
        fun rad(d: Float) = Math.toRadians(d.toDouble()).toFloat()
        CubeWinPose(
            { rad((yawA.value + sin(clock.floatValue * TWO_PI / 11f) * 4f) * cubeWinTurn(ctx.reveal())) },
            { rad((pitchA.value + sin(clock.floatValue * TWO_PI / 8f) * 1.6f) * cubeWinTurn(ctx.reveal())) },
            { sin(clock.floatValue * TWO_PI / 6f) * 0.035f * cubeWinTurn(ctx.reveal()) }
        )
    }
    // The faces: what they open, and what they say.
    val live by rememberUpdatedState(ctx)
    val trophies = ctx.total > 0
    val info = rememberVectorPainter(Icons.Filled.Info)
    val cup = rememberVectorPainter(Icons.Filled.EmojiEvents)
    val cog = rememberVectorPainter(Icons.Filled.Settings)
    val pad = rememberVectorPainter(Icons.Filled.SportsEsports)
    val top = remember(info) { HubFaceArt("Details", info) }
    val right = remember(cup, pad, trophies, ctx.earned, ctx.total, ctx.g.platform) {
        if (trophies) HubFaceArt("${ctx.earned} / ${ctx.total}", cup) else HubFaceArt(com.shelf.launcher.data.ConsoleNames.short(ctx.g.platform), pad)
    }
    val small = remember(cog) { HubFaceArt("Options", cog) }
    val options = WinPage.OPTIONS in ctx.pages
    val tools = remember { CubeTools() }
    val hits = remember { CubeHits() }
    val miniHits = remember { CubeHits() }

    // (A trip needs the home's picture: without one nothing flies, and the cover comes up with the cube instead of after it.)
    val flying = LocalSceneOrigin.current != null && LocalSceneOriginLayer.current != null
    val flight = remember { StorageFlightSlot() }
    var rootAt by remember { mutableStateOf<Offset?>(null) }
    val halfPx = with(density) { room.half.dp.toPx() }
    val cxPx = with(density) { room.cubeW.dp.toPx() / 2f }
    val cyPx = with(density) { room.cy.dp.toPx() }
    val artPx = halfPx * CUBE_ART_FLAT
    androidx.compose.runtime.CompositionLocalProvider(LocalStorageFlight provides (if (flying) flight else null)) {
        Box(Modifier.size(room.cubeW.dp, room.cubeH.dp).storageFlightRoot { if (rootAt != it) rootAt = it }
            .then(if (flying) Modifier.onGloballyPositioned { flight.panel = it } else Modifier)
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val c = live
                    val page = if (miniHits.find(pos.x, pos.y) >= 0) WinPage.OPTIONS else when (hits.find(pos.x, pos.y).let { if (it >= 0) hits.kinds[it] else -1 }) {
                        4 -> WinPage.DETAILS; 1 -> WinPage.TROPHIES; 0 -> WinPage.MAIN; else -> null
                    } ?: return@detectTapGestures
                    if (page == c.page) return@detectTapGestures
                    if (page == WinPage.MAIN) c.setPage(page) else if (page == WinPage.DETAILS || page in c.pages || page == WinPage.TROPHIES && c.total > 0) c.open(page)
                }
            }) {
            Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.1f, 0.6f) }) {
                val t = clock.floatValue
                val grow = 0.86f + 0.14f * sceneEase(sceneStage(ctx.reveal(), 0.1f, 1f))
                val half = halfPx * grow
                val cy = cyPx - pose.bob() * halfPx
                hubFloor(cxPx, cyPx + halfPx * 1.72f, halfPx, tint, 1f)
                hubMiniCubes(tools, cxPx, cy, half * 0.9f, t, tint, right = size.width)
                drawCircle(Brush.radialGradient(listOf(tint.copy(alpha = 0.55f), tint.copy(alpha = 0.12f), Color.Transparent), Offset(cxPx, cy), half * 1.9f), half * 1.9f, Offset(cxPx, cy))
                drawHubCube(tools, hits, cxPx, cy, half, pose.yaw(), pose.pitch(), null, right, top,
                    when (ctx.page) { WinPage.DETAILS -> 4; WinPage.TROPHIES -> 1; WinPage.OPTIONS -> -2; else -> 0 }, tint, lit = 1f, square = true)
            }
            // The cover on the face: a flat square of its own, drawn through the face's corners (never cut, never squeezed).
            Box(Modifier.offset { androidx.compose.ui.unit.IntOffset((cxPx - artPx / 2f).roundToInt(), (cyPx - artPx / 2f).roundToInt()) }
                .size(with(density) { artPx.toDp() }).winCoverShape(ctx, up = 0.5f, across = 0.5f).storageFlightSlot(true)) {
                CubeCover(ctx, a, glass, pose, halfPx, Modifier.fillMaxSize().graphicsLayer { alpha = if (flying) (if (storageSlotHidden(true, ctx.reveal())) 0f else 1f) else sceneStage(ctx.reveal(), 0.1f, 0.6f) })
            }
            if (options) Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = sceneStage(ctx.reveal(), 0.4f, 1f) }) {
                val t = clock.floatValue
                val m = halfPx * 0.3f
                val on = ctx.page == WinPage.OPTIONS
                drawHubCube(tools, miniHits, cxPx + halfPx * 0.92f, cyPx + halfPx * 1.34f + sin(t * TWO_PI / 5f + 1f) * m * 0.1f, m * (if (on) 1.15f else 1f),
                    Math.toRadians(-24.0 + sin(t * TWO_PI / 9f) * 8.0).toFloat(), Math.toRadians(16.0).toFloat(), small, null, null, if (on) 0 else -2, tint, lit = if (on) 1f else 0.8f, small = true)
            }
        }
        if (flying) PickupTarget(flight, rootAt, uniform = false) { CubeCover(ctx, a, glass, pose, halfPx, Modifier.fillMaxSize()) }
    }
}

/** The game's cover, whole and in its own shape, standing just out of the cube's front glass and turning with it. */
@Composable
private fun CubeCover(ctx: WinSceneCtx, a: Color, glass: Color, pose: CubeWinPose, halfPx: Float, modifier: Modifier) {
    val matrix = remember { android.graphics.Matrix() }
    val src = remember { FloatArray(8) }
    val dst = remember { FloatArray(8) }
    val shape = RoundedCornerShape(8.dp)
    Box(modifier.drawWithContent {
        val w = size.width; val h = size.height
        src[0] = 0f; src[1] = 0f; src[2] = w; src[3] = 0f; src[4] = w; src[5] = h; src[6] = 0f; src[7] = h
        val yaw = pose.yaw(); val pitch = pose.pitch(); val up = pose.bob() * halfPx
        // (Its size is what it has facing you flat - CUBE_ART_FLAT: its half across and up in half edges.)
        val x = w * CUBE_ART / (halfPx * CUBE_ART_FLAT); val y = h * CUBE_ART / (halfPx * CUBE_ART_FLAT)
        cubePoint(-x, y, CUBE_ART_Z, yaw, pitch, dst, 0); cubePoint(x, y, CUBE_ART_Z, yaw, pitch, dst, 2)
        cubePoint(x, -y, CUBE_ART_Z, yaw, pitch, dst, 4); cubePoint(-x, -y, CUBE_ART_Z, yaw, pitch, dst, 6)
        for (i in 0 until 4) { dst[i * 2] = w / 2f + dst[i * 2] * halfPx; dst[i * 2 + 1] = h / 2f + dst[i * 2 + 1] * halfPx - up }
        matrix.reset()
        if (!matrix.setPolyToPoly(src, 0, dst, 0, 4)) { drawContent(); return@drawWithContent }
        drawIntoCanvas { cv ->
            cv.nativeCanvas.save(); cv.nativeCanvas.concat(matrix)
            this@drawWithContent.drawContent()
            cv.nativeCanvas.restore()
        }
    }) {
        // (Its own picture first, as flatTextFor3d: words drawn under a turning perspective filled the render thread's text memory - update 294.)
        Box(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            Box(Modifier.fillMaxSize().clip(shape).background(glass).border(1.5.dp, a.copy(alpha = 0.85f), shape)) {
                SceneArt(ctx, ctx.cover ?: ctx.wide, Modifier.fillMaxSize(), glass)
            }
        }
    }
}

/** The words and the keys beside the cube. */
@Composable
private fun CubeWords(ctx: WinSceneCtx, a: Color, modifier: Modifier) {
    Column(modifier.graphicsLayer {
        val k = sceneStage(ctx.reveal(), 0.35f, 1f)
        alpha = k; translationX = (1f - sceneEase(k)) * 26.dp.toPx()
    }) {
        NativePages(ctx, Modifier.weight(1f).fillMaxWidth(), label = "cubePage", move = ::cubeMove) { pg, pageLive ->
            if (pg == WinPage.MAIN) CubeGame(ctx, a)
            else Column(Modifier.fillMaxSize()) {
                CubePageHead(ctx, pg, a)
                Spacer(Modifier.height(6.dp))
                CubePage(ctx, pg, pageLive, a, Modifier.weight(1f).fillMaxWidth())
            }
        }
        Spacer(Modifier.height(8.dp))
        KeyRow(sceneKeys(ctx), gap = 8.dp, slots = sceneKeySlots(ctx)) { k ->
            SceneKey(k, Color.White.copy(alpha = 0.09f), a, Color.White, cubeInkOn(a), Color.White.copy(alpha = 0.22f), Color.White, RoundedCornerShape(12.dp), height = 34.dp)
        }
    }
}

/** The first page: the console, the name large, the facts and the story on a pane of glass. */
@Composable
private fun CubeGame(ctx: WinSceneCtx, a: Color) {
    val roomy = cubeRoomy(ctx)
    // (Low and with the largest text: the name a size smaller and the console's short name, so a fact still has room.)
    val low = ctx.maxH / LocalDensity.current.fontScale < 260.dp
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
        FullTextOrShort(ctx.console.uppercase(), com.shelf.launcher.data.ConsoleNames.short(ctx.g.platform).uppercase(), color = a, fontSize = 11.sp, fontWeight = FontWeight.Black,
            style = androidx.compose.material3.LocalTextStyle.current.copy(letterSpacing = 1.5.sp), maxLines = if (low) 1 else 2, reserve = false)
        StableFullText(ctx.name, color = Color.White, fontSize = if (roomy) 27.sp else if (low) 16.sp else 20.sp, maxLines = 3, fontWeight = FontWeight.Bold, reserve = false)
        Spacer(Modifier.height(if (roomy) 12.dp else if (low) 4.dp else 6.dp))
        CubePane(Modifier.weight(1f, fill = false), if (low) 6.dp else 10.dp) {
            SceneFactsBody(ctx, a.copy(alpha = 0.85f), Color.White, omit = setOf("Console"), scale = if (roomy) 1.2f else 1f)
        }
    }
}

/** A pane of the cube's glass under the facts; none where they gave way to the name and the keys. */
@Composable
private fun CubePane(modifier: Modifier, padV: androidx.compose.ui.unit.Dp, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(modifier.fillMaxWidth().layout { m, c ->
        val p = m.measure(c)
        if (p.height <= (padV * 2).roundToPx() + 1) layout(0, 0) {} else layout(p.width, p.height) { p.place(0, 0) }
    }.clip(shape).background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.11f), Color.White.copy(alpha = 0.04f))))
        .border(1.dp, Color.White.copy(alpha = 0.16f), shape).padding(horizontal = 14.dp, vertical = padV), content = content)
}

/** Another page's head: which one it is, and the game. */
@Composable
private fun CubePageHead(ctx: WinSceneCtx, p: WinPage, a: Color) {
    if (ctx.pageTight()) WinFullText(cubePageName(p), color = a, fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1)
    else androidx.compose.material3.Text(cubePageName(p), color = a, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
    StableFullText(ctx.name, color = Color.White, fontSize = 17.sp, maxLines = 2, fontWeight = FontWeight.Bold, reserve = false)
}
