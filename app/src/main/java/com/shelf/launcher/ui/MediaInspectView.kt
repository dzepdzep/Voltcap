package com.shelf.launcher.ui

import androidx.compose.ui.layout.layout
import android.view.InputDevice
import android.view.MotionEvent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.Packs
import com.shelf.launcher.data.cardArtFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/*
 * Update 162: opening a game from its physical piece. When the game look draws the game as the real thing (a case, a
 * cartridge, a card, a disc, a 3D model), opening it lifts that piece out of its place: it separates, comes forward
 * and grows on one side of the game window while the other games step back (MediaInspect.amount, read by the
 * carousel), then turns slowly round once to show its front, side and back where it has them, and settles facing you.
 * A horizontal drag on it (or the right stick) turns it yourself; let go and it eases back. Closing turns it back,
 * shrinks it and flies it back exactly to its place (GameOrigin, read again then). The window's buttons and info stay
 * beside it. With the window's animation off, Lite effects or the system's animations off it just fades in and out.
 * Everything that moves is read while drawing; the pictures are the cards' own (mediaArtModel, Models3D's caches).
 */

/** Update 162: what the inspected piece is drawn as. */
internal enum class InspectKind {
    /** A case in 3D (Case3D): front, spine, back. */
    BOX,
    /** A cartridge / card: its face, a band of shell for its thickness, a plain rear shell. */
    SLAB,
    /** A disc: its label, a thin edge, the data side. */
    DISC
    // (Update 200: MODEL — a piece of the 3D shape library turned through its pre-rendered angles, 20° apart, like a
    // slide show — is gone: the 3D cartridges looks are drawn shells now, SLAB with the shell's own depth.)
}

/** Update 162: everything the inspected piece needs, worked out from the game look the home screen draws it in. */
internal class InspectPiece(
    val game: Game,
    val kind: InspectKind,
    /** Width / height of its front. */
    val aspect: Float,
    /** SLAB / DISC: its thickness against its longest side. */
    val depth: Float,
    /** The drawn cartridge / disc (as the card draws it). */
    val pick: MediaPick?,
    val label: Any?,
    val labelIsScan: Boolean,
    /** The game's own cartridge / disc picture ("Real discs") instead of a drawn one. */
    val realScan: String?,
    val cover: Any?,
    /** BOX: the case's front; MODEL: the picture in its window. */
    val front: Any?,
    /** BOX: the back cut out of the full box scan (update 170: else its printed back, [PrintedBack]; null: plain plastic). */
    var back: Any?,
    val physical: List<Pair<String, String>>?,
    /** Update 200: unused (it was the retired MODEL kind's 3D piece); always null. */
    val model: String?,
    /** SLAB: its shell's colour (side and back). */
    val tone: Color,
    /** DISC: a mini disc drawn at its real size (70 %). */
    val smallDisc: Boolean
) {
    /** Update 166: MODEL: the game's logo (SteamGridDB's, or yours), printed on the piece's back label. */
    var logo: Any? = null
    /** Update 189: BOX: the disc / cartridge inside it (comes out when the case is opened); null: nothing to show. */
    var content: InspectPiece? = null
}

/**
 * Update 189: the disc / cartridge that's in [g]'s case — its own picture when it was scraped, else the drawn one (its
 * console's disc or cartridge with the cover as the label), else a plain disc for a disc console.
 */
private fun contentPieceFor(g: Game, state: LauncherUiState): InspectPiece? {
    val k = g.stableKey
    val physical = state.physicalMedia[k].withoutFlat() // (Update 208: no flat-colour stand-ins, FlatArt)
    val cover: Any? = state.artOverrides[k]?.cover ?: state.art[k]?.gridUrl
    val small = Features.bigGcDiscs.state.value.not()
    // Update 202: an Android game's scraped "cartridge" / "disc label" pictures are its store art (ScreenScraper's Android
    // entries), not a piece: WWE All Stars' opened case held a bare cover. It holds Voltcap's own green Android cartridge
    // (mediaFor → ANDROID_CART, or the shell you picked for it) with its cover as the label.
    val scans = if (androidOwnCase(g.platform)) null else physical
    // (Update 293, Toni: "use the real cartridges with the real cases": what lies in a game's case is its real cartridge /
    // disc — its own photo, else its console's authentic shell — never one of the custom looks' pieces.)
    // (Update 294, Toni: "same cartridge in and out of the case as on the home row": a cartridge is the piece the home row /
    // Hub cover flow draws — mediaPiece is the carousel's own choice (a shell picked in the game's menu first, then the
    // look's shell, e.g. your pack's Game Boy / N64 shell), wearing the same real label scan. Only a disc console keeps
    // update 293's rule: its real disc, never a pack's cartridge-shaped optical shell.)
    val discConsole = MediaShell.of(g.platform)?.let { it.disc || it == MediaShell.UMD } == true
    val piece = runCatching {
        if (discConsole) RealMedia.wanted { mediaPiece(g, CardArtType.CARTRIDGE_DISC, scans, cover, small, false) }
        else mediaPiece(g, CardArtType.CARTRIDGE_DISC, scans, cover, small, false)
    }.getOrNull()
    if (piece != null && (piece.kind == InspectKind.DISC || piece.kind == InspectKind.SLAB)) return piece
    return if (mediaRound(g.platform)) InspectPiece(
        g, InspectKind.DISC, 1f, 0.012f, MediaPick(MediaShell.DISC, genericDiscKey(g.platform)), cover, false, null, cover, null, null,
        physical, null, PLAIN_SHELL, false
    ) else null
}

/** Update 198: how far an opened case moves aside (share of its width) and shrinks, beside what came out of it. */
internal const val CASE_ASIDE_SHIFT = 0.25f
internal const val CASE_ASIDE_SHRINK = 0.48f

/** (Update 238, #116/#117: the case's own slight tilt (Case3D's default pitch), and how far a case may be tilted on top of it.) */
internal const val CASE_PITCH = 4f

/** 673b: how much of its place a piece flying from it is drawn at (its card's own margin - as before). */
internal const val PULL_FILL = 0.94f

/** 673b: how much of its box an inspected case is drawn at (InspectCase's Case3D fill). */
internal const val INSPECT_CASE_FILL = 0.97f

/** 673b: how much bigger than its home place a piece lifted where it stands gets (a disc out of its tray, Coverflow's case). */
internal const val IN_PLACE_DISC_GROW = 1.29f
internal const val IN_PLACE_CASE_GROW = 1.08f

/** 673b: the windows whose piece, asked for with Inspect, is lifted where it stands beside their panel (GameWindow). */
internal fun inspectsInPlace(scene: WinScene?, layout: com.shelf.launcher.data.HomeLayout): Boolean =
    scene == WinScene.DISC_PANEL || (scene == WinScene.INDEX_CARD && layout == com.shelf.launcher.data.HomeLayout.COVERDETAILS)

/**
 * 673b (pure, Inspect673Test): the place of a piece lifted where it stands - its home place [o] (window px) grown by [grow]
 * round its middle (or toward its left, [keepRight]), and [hintPx] more under it for "Tap the case…" (MediaInspectPiece keeps
 * that room under the piece, so the piece itself stays centred on its home place's height).
 */
internal fun inPlaceSlot(o: Rect, grow: Float, hintPx: Float, keepRight: Boolean = false): Rect {
    val w = o.width * grow; val h = o.height * grow
    // (673b, KONKR x1.3 pkk673k / pkk673l: Disc station's panel overlaps the deck's edge on a narrow screen and its edge was drawn
    // over the lifted disc. There the disc rises toward the deck's open side: its right edge stays where the tray's was.)
    val left = if (keepRight) o.right - w else o.center.x - w / 2f
    return Rect(left, o.center.y - h / 2f, left + w, o.center.y + h / 2f + hintPx)
}

/** 673b (pure, Inspect673Test): [a] degrees as the shorter turn, in (-180, 180]. */
internal fun shortTurn(a: Float): Float { var x = a % 360f; if (x > 180f) x -= 360f; if (x <= -180f) x += 360f; return x }

/** 673b (pure, Inspect673Test): how much of the home pose is left at lift [k] - all at 0, none at 1, eased at both ends. */
internal fun pullEase(k: Float): Float { val e = (1f - k).coerceIn(0f, 1f); return e * e * (3f - 2f * e) }
/**
 * (Update 238, #117: 0° … 176° all told — never past upside down, where its missing bottom face would show.)
 * (Update 240, #117: Case3D draws its bottom now, so a case tilts all the way round like the other pieces, over its top
 * and under its bottom: −180° … 180°, wrapped.)
 */
internal const val BOX_PITCH_MIN = -180f
internal const val BOX_PITCH_MAX = 180f
/** (Update 238, #116: the slow return's curve — a gentle start, a long soft landing.) */
private val RETURN_EASE = CubicBezierEasing(0.45f, 0f, 0.25f, 1f)

/**
 * Update 198: [g]'s case for the second screen's Details page — always its case (scanned front, printed back), with what's
 * inside for opening it.
 */
internal fun secondCasePiece(g: Game, state: LauncherUiState): InspectPiece {
    val k = g.stableKey
    val cover: Any? = state.artOverrides[k]?.cover ?: state.art[k]?.gridUrl
    return boxPiece(g, state.physicalMedia[k].withoutFlat(), cover, own = !LookStyles.caseForAll(), mixed = false).also {
        if (it.back == null && Features.printedBacks.state.value) it.back = printedBackFor(g, state, it.aspect)
        it.content = contentPieceFor(g, state)
    }
}

/**
 * Update 198: a case that opens, standing on its own (the second screen's Details page): a tap opens it — its lid swings,
 * the case moves aside and its disc / cartridge comes out next to it (a tap on that puts it back), a drag turns either,
 * and it can start opened (Features.inspectOpenAtStart).
 */
@Composable
internal fun OpenableCase(piece: InspectPiece, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    val motion = remember(piece.game.stableKey) { InspectMotion().apply { started = true; lift.floatValue = 1f } }
    val yawOf: () -> Float = remember(motion) { { motion.yaw() } }
    val openOf: () -> Float = remember(motion) { { motion.lid.floatValue } }
    val itemInCase: () -> Boolean = remember(motion) { { motion.out.floatValue <= 0.001f } }
    val caseItem = remember(piece) { caseItemOf(piece.content) }
    val startOpen = Features.inspectOpenAtStart.state.value
    LaunchedEffect(piece.game.stableKey, startOpen) {
        if (startOpen && piece.content != null && !motion.opened) { delay(250); motion.toggleCase(scope, true, true) }
    }
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val bw = constraints.maxWidth.toFloat(); val bh = constraints.maxHeight.toFloat()
        val aspect = piece.aspect.coerceIn(0.25f, 4f)
        val itemPlace = remember(piece, aspect) { openItemPlace(piece, aspect) }
        // Update 202: the manual's booklet in the open lid (only for a game that has a manual).
        val hasManual = rememberHasManual(piece.game)
        val bookPlace = remember(piece, aspect, hasManual) { if (hasManual) openBookletPlace(piece, aspect) else null }
        // (Room for the disc beside it once it's out: the case a little smaller than the whole space.)
        val w = minOf(bw * 0.9f, bh * 0.92f * aspect).coerceAtLeast(8f)
        val h = w / aspect
        val left = (bw - w) / 2f
        val top = (bh - h) / 2f
        Box(
            Modifier
                .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                .size(with(density) { w.toDp() }, with(density) { h.toDp() })
                .graphicsLayer {
                    val o = motion.out.floatValue
                    if (o > 0f) {
                        val s = 1f - CASE_ASIDE_SHRINK * o
                        scaleX = s; scaleY = s
                        translationX = -w * CASE_ASIDE_SHIFT * o
                        translationY = -h * 0.06f * o
                    }
                }
                .pointerInput(piece.content, itemPlace, bookPlace) {
                    detectTapGestures(onTap = { at ->
                        val sw = size.width.toFloat(); val sh = size.height.toFloat()
                        val onItem = itemPlace?.hit(at.x, at.y, sw, sh) == true
                        // (Update 202: a tap on the booklet opens the manual; everything else as before.)
                        if (!tapBooklet(motion, piece, bookPlace, onItem, at.x, at.y, sw, sh)) motion.tapCase(scope, piece.content != null, onItem)
                    })
                }
                .pointerInput(piece.content, itemPlace, bookPlace) {
                    // (Update 319: a short touch that hardly moved is the tap — see inspectTap.)
                    var downAt = androidx.compose.ui.geometry.Offset.Zero
                    var moved = 0f
                    var downTime = 0L
                    detectHorizontalDragGestures(
                        onDragStart = { at -> downAt = at; moved = 0f; downTime = android.os.SystemClock.uptimeMillis() },
                        onDragEnd = {
                            motion.release(scope)
                            if (moved < 28.dp.toPx() && android.os.SystemClock.uptimeMillis() - downTime < 400L) {
                                val sw = size.width.toFloat(); val sh = size.height.toFloat()
                                val onItem = itemPlace?.hit(downAt.x, downAt.y, sw, sh) == true
                                if (!tapBooklet(motion, piece, bookPlace, onItem, downAt.x, downAt.y, sw, sh)) motion.tapCase(scope, piece.content != null, onItem)
                            }
                        },
                        onDragCancel = { motion.release(scope) }
                    ) { change, dx ->
                        change.consume(); moved += kotlin.math.abs(dx); motion.nudge(dx * 0.42f)
                    }
                }
        ) {
            Case3D(
                piece.game, piece.front, piece.physical, 0f, aspect, Modifier.fillMaxSize(),
                back = piece.back, yawOf = yawOf, fill = 0.97f, openOf = openOf, inside = caseItem, showItemOf = itemInCase
            )
        }
        val content = piece.content
        if (content != null) InspectContent(piece, content, motion, left, top, w, h, aspect, scope)
    }
}

/**
 * Update 200: where the disc / cartridge lies in the opened case, as Case3D draws it (the open book fitted in the case's
 * own box: the lid left of the middle, the tray right of it), for telling a tap on it from a tap on the case.
 */
internal class OpenItemPlace(private val shape: Float, private val r: FloatArray, private val onLid: Boolean, private val box: Boolean) {
    fun hit(x: Float, y: Float, bw: Float, bh: Float): Boolean {
        if (box) return true
        val fit = minOf(bh, bw / shape.coerceAtLeast(0.05f)) * 0.97f
        val k = 1f / 1.92f
        val w2 = fit * shape * k; val h2 = fit * k
        val x0 = if (onLid) bw / 2f - w2 else bw / 2f
        val top = bh / 2f - h2 / 2f
        val m = w2 * 0.08f
        return x >= x0 + r[0] * w2 - m && x <= x0 + r[2] * w2 + m && y >= top + r[1] * h2 - m && y <= top + r[3] * h2 + m
    }
}

internal fun openItemPlace(piece: InspectPiece, aspect: Float): OpenItemPlace? {
    val c = piece.content ?: return null
    val disc = c.kind == InspectKind.DISC
    val cAspect = if (disc) 1f else c.aspect.coerceIn(0.3f, 3f)
    val spec = CaseCatalog.forGame(piece.game)
    val kind = CaseInside.kindFor(spec, piece.game.platform, disc)
    val shape = spec?.aspect?.coerceIn(0.55f, 1.85f) ?: aspect
    return OpenItemPlace(shape, CaseInside.itemRect(kind, shape, cAspect, spec), spec?.mediaLeft == true, kind == CaseInside.Kind.BOX)
}

/**
 * Update 202: where the manual's booklet lies in the opened case — on the lid's side, as CaseInside.lid draws it
 * (CaseInside.bookletRect) — for telling a tap on it apart; null where the case has none (a cardboard box, or a case
 * holding its disc in the lid).
 */
internal fun openBookletPlace(piece: InspectPiece, aspect: Float): OpenItemPlace? {
    val c = piece.content
    val spec = CaseCatalog.forGame(piece.game)
    val kind = CaseInside.kindFor(spec, piece.game.platform, c?.let { it.kind == InspectKind.DISC })
    val shape = spec?.aspect?.coerceIn(0.55f, 1.85f) ?: aspect
    val r = CaseInside.bookletRect(spec, kind, shape) ?: return null
    return OpenItemPlace(shape, r, onLid = true, box = false)
}

/**
 * Update 202: a tap on the open case's booklet ([bookPlace]; the lid open and nothing taken out, and not on the disc,
 * [onItem]) opens the game's manual (downloaded first if needed). True when it did — then the case stays as it is.
 */
/**
 * A tap on the inspected piece at [at] (in its [sw] × [sh] box): a case opens / takes out what's in it / opens its
 * manual's booklet; a cartridge, disc or 3D piece turns once round. Update 319: shared by the tap and by a short touch
 * that hardly moved (it used to count as a drag, and the tap was lost).
 */
internal fun inspectTap(
    piece: InspectPiece, motion: InspectMotion, scope: CoroutineScope, itemPlace: OpenItemPlace?, bookPlace: OpenItemPlace?,
    at: androidx.compose.ui.geometry.Offset, sw: Float, sh: Float
) {
    val onItem = itemPlace?.hit(at.x, at.y, sw, sh) == true
    // (Update 191: a cardboard box opens too — its top flap.)
    // (Update 200: a step at a time — open, then a tap on the disc takes it out.)
    // (Update 202: a tap on the booklet in the open lid opens the manual.)
    if (piece.kind == InspectKind.BOX && tapBooklet(motion, piece, bookPlace, onItem, at.x, at.y, sw, sh)) Unit
    else if (piece.kind == InspectKind.BOX) motion.tapCase(scope, piece.content != null, onItem)
    // (Update 199: a cartridge, disc or 3D piece has nothing to open: it turns once round.)
    else motion.spinOnce(scope)
}

internal fun tapBooklet(
    motion: InspectMotion, piece: InspectPiece, bookPlace: OpenItemPlace?, onItem: Boolean, x: Float, y: Float, bw: Float, bh: Float
): Boolean {
    if (bookPlace == null || onItem || !motion.opened || motion.lid.floatValue < 0.9f || motion.out.floatValue > 0.1f) return false
    if (!bookPlace.hit(x, y, bw, bh)) return false
    val open = com.shelf.launcher.data.ManualLinks.open ?: return false
    open(piece.game)
    return true
}

/** Update 189: what the opening case draws lying in it, from its [content]. */
internal fun caseItemOf(content: InspectPiece?): CaseItem? = content?.let { c ->
    // (Update 282: the drawn piece's shell, so the one lying in the case is the same piece — CaseFaces — wearing what it
    // wears out of the case: on a library shell a disc game's cover, never its round disc-label scan, as PhysicalMedia.)
    val pick = c.pick?.platform?.takeIf { c.kind == InspectKind.SLAB && c.realScan == null }
    val discOnShell = pick != null && c.labelIsScan && c.cover != null && (pick == GENERIC_CART || pick.startsWith(SHELL_PREFIX) &&
        MediaShell.of(pick.substringAfter('|', ""))?.let { it.disc || it == MediaShell.UMD } == true)
    CaseItem(c.realScan, if (discOnShell) c.cover else c.label ?: c.cover, if (c.kind == InspectKind.DISC) 1f else c.aspect, c.tone.toArgbInt(), c.kind == InspectKind.DISC,
        pick = pick, scan = c.labelIsScan && !discOnShell)
}

private fun Color.toArgbInt(): Int = android.graphics.Color.argb((alpha * 255).toInt(), (red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt())

internal val PLAIN_SHELL = Color(0xFF2C2E34)
internal val CUSTOM_SHELL = Color(0xFF55585F)
/** Update 202: Voltcap's own Android cartridge's green (tpl_cart_android). */
internal val ANDROID_SHELL = Color(0xFF26965B)

/** A cartridge's / card's thickness against its longest side. */
internal fun slabDepth(shell: MediaShell?): Float = when (shell) {
    MediaShell.DS, MediaShell.DS3, MediaShell.SWITCH, MediaShell.VITA, MediaShell.CARD, MediaShell.HUCARD -> 0.055f
    MediaShell.UMD -> 0.066f // (Update 207: Sony's 4.2 mm against 64 mm)
    MediaShell.N64, MediaShell.SNES, MediaShell.BLACK_CART -> 0.15f
    else -> 0.12f
}

/** The plain colour of a shell's back and side. */
internal fun shellTone(shell: MediaShell?): Color = when (shell) {
    MediaShell.SNES, MediaShell.NES, MediaShell.GB, MediaShell.GBC -> Color(0xFF9D9FA6)
    MediaShell.HUCARD -> Color(0xFFD5D6DA)
    MediaShell.N64, MediaShell.GBA -> Color(0xFF45474E)
    else -> PLAIN_SHELL
}

/** The shape the card draws [pick] in (a template cartridge has its own; with only the cover, its label frame's). */
private fun slabAspect(pick: MediaPick, labelIsScan: Boolean): Float {
    val own = isCustomPiece(pick.platform)
    if (own) return pick.aspect.coerceIn(0.3f, 3f)
    val tpl = MediaTemplates.of(pick.platform)
    // (Update 169: the plain shell always, as TemplateMedia draws it.)
    val c = tpl?.cart ?: tpl?.label
    return (c?.aspect ?: pick.aspect).coerceIn(0.3f, 3f)
}

/**
 * Update 162: the piece [g] is drawn as on the home screen, or null when its card isn't a physical piece (covers, wide
 * capsules…: the game window opens as before). Read in composition (it follows the look's switches).
 */
internal fun inspectPieceFor(g: Game, state: LauncherUiState): InspectPiece? =
    // (Testing hook's shell first, whatever the look draws: TestHooks `voltcap_test_inspect`.)
    // (Update 291, Toni: "inspect media should show the case as well": an Inspect request (the button / the menu) always
    // takes forcedPieceOf — the game's case with its cartridge / disc inside — before whatever the look draws.)
    ((if (MediaInspect.force == g.stableKey) forcedPieceOf(g, state) else null)
        ?: inspectPieceOf(g, state))?.also {
        it.logo = state.artOverrides[g.stableKey]?.logo ?: state.art[g.stableKey]?.logoUrl
        // Update 170: a case without its back scanned gets a printed one (Settings › Game look › Printed case backs).
        // (Update 302: no back scan — TheGamesDB's is asked for once, with your key; it replaces the printed one when found.)
        if (it.kind == InspectKind.BOX && it.back == null) com.shelf.launcher.data.TgdbBacks.request(g)
        // (Update 305: and its verified details for the printed back — ratings, publisher… — once.)
        if (it.kind == InspectKind.BOX && it.back == null && Features.printedBacks.state.value) com.shelf.launcher.data.PackagingFactsStore.request(g)
        if (it.kind == InspectKind.BOX && it.back == null && Features.printedBacks.state.value) it.back = printedBackFor(g, state, it.aspect)
        // Update 189: what's inside, for opening it.
        if (it.kind == InspectKind.BOX) it.content = contentPieceFor(g, state)
    }

/**
 * Update 170: what [g]'s printed back is made of: its console's back cover (the case's console — R1 › Case picks one for
 * all), the hero art behind (else the cover), its screenshots and its description, in the case's shape [aspect].
 */
internal fun printedBackFor(g: Game, state: LauncherUiState, aspect: Float): PrintedBack {
    val k = g.stableKey
    val o = state.artOverrides[k]; val a = state.art[k]
    // (Update 305: the game's verified details — its Steam store / ScreenScraper record — and its metadata: what a back
    // without a console template prints (CollectorBacks). Steam's own description and screenshots stand in where the
    // scrapers had none.)
    val facts = com.shelf.launcher.data.PackagingFactsStore.of(k)
    val meta = state.metadata[k]
    val shots = state.screenshots[k].orEmpty().ifEmpty { facts?.shots.orEmpty() }
    return PrintedBack(
        // (Update 305: a Steam / Android game's back is its own case's — as its front and spine are, whatever R1 › Case.)
        if (MediaCovers.own(g.platform) != null) g.platform else LookStyles.casePlatform(g.platform),
        o?.hero ?: a?.heroUrl ?: o?.cover ?: a?.gridUrl,
        shots.take(4),
        meta?.summary?.takeIf { it.isNotBlank() } ?: facts?.description,
        aspect,
        // (Update 305: the printed title without the file's bracketed tags.)
        printTitle(g.name),
        publisher = facts?.publisher ?: meta?.publisher?.takeIf { it.isNotBlank() },
        developer = facts?.developer ?: meta?.developer?.takeIf { it.isNotBlank() },
        year = meta?.releaseYear ?: facts?.year,
        players = facts?.players,
        features = facts?.features.orEmpty(),
        rating = facts?.let {
            com.shelf.launcher.data.PackagingFactsStore.pick(it.ratings, Features.backRating.state.value.system, Features.backRatingOthers.state.value)
        }
    )
}

/**
 * Update 274 (Toni): the game's menu › Inspect…: its cartridge / card / disc as the cartridge-and-disc look draws it,
 * else its case — for a look that draws a plain cover (inspectPieceOf has nothing to show then).
 */
private fun forcedPieceOf(g: Game, state: LauncherUiState): InspectPiece? {
    val k = g.stableKey
    val physical = state.physicalMedia[k].withoutFlat()
    val cover: Any? = state.artOverrides[k]?.cover ?: state.art[k]?.gridUrl
    // (Testing only: TestHooks `voltcap_test_inspect` — this shell, nothing saved.)
    MediaInspect.testShell?.let { id ->
        // (Update 286, testing only: "case" — the game's case as the case looks draw it, whatever the look; for checking
        // every face of the cases and boxes at set angles.)
        if (id == "case") return casePiece(g, physical, cover, false)
        // (Update 462, testing only: "media" — the piece the cartridge-and-disc look draws (the real cartridge photo when it
        // has one), for the real-vs-drawn contact sheet.)
        if (id == "media") physical?.firstOrNull { it.first == "Disc / cartridge" }?.second?.let { real ->
            val shell = MediaShell.of(g.platform)
            return InspectPiece(g, InspectKind.SLAB, (CoverAspects.rawOf(real) ?: shell?.aspect ?: 1f).coerceIn(0.3f, 3f), slabDepth(shell), null, null, false, real, cover, null, null,
                physical, null, shellTone(shell), false)
        }
        // (Update 276: "pack:<shape>" — a pack shape picked as the shell; "cc:<console>" — the game on your pack.)
        if (id.startsWith("pack:") || id.startsWith("cc:")) {
            val ms = MediaShell.values().first { !it.disc && it != MediaShell.UMD }
            val pick = if (id.startsWith("pack:")) {
                val look = CartLook.values().firstOrNull { it.key == id.removePrefix("pack:") } ?: return@let
                MediaPick(ms, SHELL_PREFIX + "pack:" + look.key + "~opaque|" + g.platform, look.aspect)
            } else id.removePrefix("cc:").let { c -> MediaPick(MediaShell.GB, CUSTOM_CART + c, CustomCarts.aspectFor(c)) }
            return InspectPiece(g, InspectKind.SLAB, pick.aspect, CustomCarts.depthForPick(pick.platform) ?: slabDepth(null), pick, cover, false, null, cover, null, null, physical, null,
                CustomPieceTones.of(pick.platform) ?: CUSTOM_SHELL, false)
        }
        // (Update 462: "id~colour" — a shell in one of its colours / materials, e.g. "gbc_dual~m:pkmn_silver".)
        val sh = CartShells.of(id.substringBefore('~')) ?: return@let
        val ms = MediaShell.of(g.platform)?.takeIf { !it.disc && it != MediaShell.UMD } ?: MediaShell.values().first { !it.disc && it != MediaShell.UMD }
        val pick = MediaPick(ms, SHELL_PREFIX + id + "|" + g.platform, sh.aspect)
        // (Update 460: the game's real / custom label scan on that shell, as the home screen draws it — the hook drew the cover
        // only, so update 459's comparison sheets showed covers where the game had its real label.)
        val testArt = MediaInspect.testArt
        // (Update 463: a test picture named "lab_…" is a label scan — laid on the sticker as a real one is — not a cover.)
        val scan = if (testArt != null) testArt.takeIf { it.substringAfterLast('/').startsWith("lab_") } else drawnLabelScan(physical, g.platform)
        val cv: Any? = testArt ?: cover
        val gx = MediaInspect.testTitle?.let { g.copy(name = it) } ?: g
        return InspectPiece(gx, InspectKind.SLAB, sh.aspect, CartProto.depth(sh), pick, scan ?: cv, scan != null, null, cv, null, null, physical, null, shellTone(ms), false)
    }
    // (673b, owner 14 Nov: "Disc Station: the real disc lifts and returns for Inspect / Zoom." There the piece asked for is the
    // disc in the player's tray - the one that leaves it - not a case round it.)
    if (state.appearance.homeLayout == HomeLayout.DISCS && mediaKind(g.platform) == "disc") inspectPieceOf(g, state)?.let { return it }
    val small = Features.bigGcDiscs.state.value.not()
    val mixed = mixedConsoles(state.visibleGames)
    // (Update 291, Toni: "inspect media should show the case as well": the case first — it opens (a stick click) to the
    // cartridge / disc it holds (contentPieceFor) — and the piece alone only where a case can't be made.)
    return runCatching { casePiece(g, physical, cover, mixed) }.getOrNull()
        ?: runCatching { mediaPiece(g, CardArtType.CARTRIDGE_DISC, physical, cover, small, mixed) }.getOrNull()
}

private fun inspectPieceOf(g: Game, state: LauncherUiState): InspectPiece? {
    val a = state.appearance
    val k = g.stableKey
    val p = g.platform
    val physical = state.physicalMedia[k].withoutFlat() // (Update 208: no flat-colour stand-ins, FlatArt)
    val cover: Any? = state.artOverrides[k]?.cover ?: state.art[k]?.gridUrl
    val wide: Any? = state.artOverrides[k]?.wide ?: state.art[k]?.wideGridUrl
    val small = Features.bigGcDiscs.state.value.not()
    // (Update 162 (review): a list mixing consoles draws its games by "Mixed categories", as the carousel's cards do.)
    val mixed = mixedConsoles(state.visibleGames)
    // Disc station: a disc game's disc, whatever the look (as LaunchThrow's). (Update 425, owner: "do not invent a physical disc for
    // cartridge-based platforms merely to populate the popup" — a cartridge / card game's window shows what the look draws for it.)
    if (a.homeLayout == HomeLayout.DISCS && mediaKind(p) == "disc") {
        val pick = mediaFor(p, asDisc = true)
            ?.takeIf { it.shell.disc || it.shell == MediaShell.UMD || it.platform.startsWith(GENERIC_DISC) }
            ?: MediaPick(MediaShell.DISC, genericDiscKey(if (p == "App") "Android" else p))
        val typed = if (mediaKind(p) != "disc") null else typedArtFor(CardArtType.CARTRIDGE_DISC, physical, null, p, g.stableKey)
        val label = typed ?: cover ?: wide
        val isScan = typed != null && label == typed
        return if (pick.shell == MediaShell.UMD) InspectPiece(
            g, InspectKind.SLAB, slabAspect(pick, isScan), slabDepth(MediaShell.UMD), pick, label, isScan, null, cover, null, null,
            physical, null, shellTone(MediaShell.UMD), false
        ) else InspectPiece(
            g, InspectKind.DISC, 1f, 0.012f, pick, label, isScan, null, cover, null, null, physical, null, PLAIN_SHELL,
            pick.shell == MediaShell.MINI_DISC && small
        )
    }
    val chosen = a.cardArtFor()
    // (Update 162 (review): the carousel's 3D cases (MediaInspect.drawnAsCase) count for the case looks too — a console
    // without a template case is still a 3D case there; mixed lists as the cards draw them.)
    val drawnAsCase = MediaInspect.drawnAsCase == k
    return when (artForGame(chosen, p, a.hiddenMedia, mixed, gameKey = g.stableKey)) {
        CardArtType.CASE -> if (!isFreeMedia(CardArtType.CASE, p) && !drawnAsCase) null else casePiece(g, physical, cover, mixed)
        CardArtType.CARTRIDGE_DISC -> mediaPiece(g, chosen, physical, cover, small, mixed)
        // A cover look the carousel draws as 3D cases (it says so for the game you're on): the box with the cover on its
        // front, as the carousel shows it. (Update 200: never the shape library's pre-rendered case any more.)
        CardArtType.COVER -> if (!drawnAsCase) null else boxPiece(g, physical, cover, own = true, mixed = mixed, scanFront = false)
        else -> null
    }
}

private fun casePiece(g: Game, physical: List<Pair<String, String>>?, cover: Any?, mixed: Boolean): InspectPiece {
    val casePlatform = LookStyles.casePlatform(g.platform)
    // One console's case picked for all (R1 › Case): its shape only, never this game's scans in it.
    val own = !LookStyles.caseForAll()
    // (Update 200: the shape library's pre-rendered 3D case — R1 › 3D in a case look — is retired: the drawn Case3D.)
    return boxPiece(g, physical, cover, own, mixed)
}

private fun boxPiece(
    g: Game, physical: List<Pair<String, String>>?, cover: Any?, own: Boolean, mixed: Boolean,
    /** Update 162 (review): the scanned case front on it (the case looks); false: the cover, as the cover look's 3D cases. */
    scanFront: Boolean = true
): InspectPiece {
    // The case's own scanned front (Original cases), else the cover; the back cut from the full box scan, if there's one.
    val scan = if (own) BoxTexture.front(physical, g.platform) else null
    // (Update 202: an Android game's own case shows its cover in the Android band's window — its scraped "box" is store
    // art, used only when there's no cover; androidOwnCase.)
    val front = if (scan != null && (cover == null || (scanFront && Features.originalCases.state.value && !androidOwnCase(g.platform)))) scan else cover ?: scan
    // (Update 205: ScreenScraper's own back scan first — the whole back, nothing to cut; the back cut out of the full
    // box scan only without one.)
    val back = if (own) physical?.firstOrNull { it.first == "Back of the box" }?.second
        ?: BoxTexture.fullScan(physical)?.let { BoxTexture.model(it, BoxPart.BACK, g.platform) } else null
    return InspectPiece(
        g, InspectKind.BOX, case3dAspect(g, mixed), 0f, null, null, false, null, cover, front, back, physical, null, PLAIN_SHELL, false
    )
}

private fun mediaPiece(
    g: Game, chosen: CardArtType, physical: List<Pair<String, String>>?, cover: Any?, small: Boolean, mixed: Boolean
): InspectPiece? {
    val p = g.platform
    val typed = typedArtFor(CardArtType.CARTRIDGE_DISC, physical, null, p, g.stableKey)
    // (Update 162 (review): [mixed] as the cards ask for it — "All CDs" / "All cartridges" draw the generic piece.)
    val pick = mediaFor(p, mixed, chosen == CardArtType.DISC, gameKey = g.stableKey)
    // (Update 200: the 3D cartridges looks come here as drawn shells — a SLAB at the shell's own depth below, turning
    // smoothly — never the pre-rendered 3D models.)
    // "Real discs": the game's own cartridge / disc picture. (Update 200: not in the 3D cartridges looks — the cards
    // draw their drawn piece there, drawnMediaWanted.)
    // (Update 205: exactly as the cards decide — its own photo when "Use its own photo" is on and it has one, else the
    // drawn piece. Since 202 the cards showed the photo while the window still showed the drawn shell with the cover on
    // it, so a game turned into another cartridge when opened. A shell picked for the game wins in both: typedArtFor.)
    val real = realScanOf(CardArtType.CARTRIDGE_DISC, typed)
    if (real != null) {
        val shell = MediaShell.of(p)
        // (Update 207: a UMD's photo is the UMD — its shell, a flat slab — never a spinning disc; PSP games turned into a
        // round disc here because a UMD counts as round for its label.)
        return if (mediaRound(p) && shell != MediaShell.UMD) InspectPiece(
            g, InspectKind.DISC, 1f, 0.012f, null, null, false, real, cover, null, null, physical, null, PLAIN_SHELL, false
        ) else InspectPiece(
            // (Update 207: at the photo's own shape once it's known, so the back cut to its outline lines up.)
            g, InspectKind.SLAB, ((real as? String)?.let { CoverAspects.rawOf(it) } ?: shell?.aspect ?: 1f).coerceIn(0.3f, 3f), slabDepth(shell), null, null, false, real, cover, null, null,
            physical, null, shellTone(shell), false
        )
    }
    if (pick == null) return null
    // (Update 205: the drawn piece wears its real label scan when it has one, as on the home screen.)
    // (Update 305: the real disc lying in its case — RealMedia, also with Cartridges only on — wears its label: your own
    // label pick or its label scan; it always showed the cover there.)
    val labelScan = if (typed == null) drawnLabelScan(physical, p)
        ?: (if (RealMedia.on && pick.shell.disc) physical?.firstOrNull { it.first == "Disc label" }?.second else null) else null
    val label = typed ?: labelScan ?: cover
    val isScan = typed != null || labelScan != null
    val custom = isCustomPiece(pick.platform)
    val tpl = if (custom) null else MediaTemplates.of(pick.platform)
    return when {
        // "Disc in its case": the card shows the case — that's what comes out.
        tpl != null && discCaseOn(tpl, pick.platform) -> boxPiece(g, physical, cover, own = true, mixed = mixed)
        pick.shell.disc -> InspectPiece(
            g, InspectKind.DISC, 1f, 0.012f, pick, label, isScan, null, cover, null, null, physical, null, PLAIN_SHELL,
            pick.shell == MediaShell.MINI_DISC && small
        )
        else -> InspectPiece(
            g, InspectKind.SLAB, slabAspect(pick, isScan),
            // (Update 195: a library shell at its own real thickness.)
            // (Update 306: a pack shape at its real cartridge's thickness — CustomCarts.depthForPick.)
            // (779 prototype: CartProto.depth - the shell's own depth unless a model's step is on in a test.)
            if (pick.platform.startsWith(SHELL_PREFIX)) (CartShells.split(pick.platform).first?.shell?.let { CartProto.depth(it) } ?: CustomCarts.depthForPick(pick.platform) ?: 0.12f).coerceIn(0.02f, 0.4f)
            else if (custom) CustomCarts.depthForPick(pick.platform) ?: slabDepth(null)
            else slabDepth(pick.shell), pick, label, isScan, null,
            cover, null, null, physical, null,
            // (Update 202: Voltcap's Android cartridge is green — its edge and the card lying in the case too.)
            // (Update 228, #36: a custom piece in its own plastic — the library shell's colour, the pack picture's once
            // read — not grey.)
            if (custom) CustomPieceTones.of(pick.platform) ?: CUSTOM_SHELL else if (pick.platform == ANDROID_CART) ANDROID_SHELL else shellTone(pick.shell), false
        )
    }
}

/** Update 162: where [key]'s card is now (window px), when it's marked on this screen ([displayId]); else null. */
internal fun inspectOrigin(key: String, displayId: Int): Rect? {
    val r = GameOrigin.rect ?: return null
    if (GameOrigin.key != key && GameOrigin.key != GameOrigin.FOCUSED) return null
    if (GameOrigin.displayId >= 0 && displayId >= 0 && GameOrigin.displayId != displayId) return null
    if (r.width < 4f || r.height < 4f || r.top == Float.MAX_VALUE) return null
    return r
}

/**
 * Update 162: the inspected piece's motion, owned by the game window. Plain float states, read only while drawing
 * (nothing recomposes while it flies or turns).
 */
/** 0.6.18: a flick's gentle coast — the most it starts with (°/s), the least that counts, where it stops, and the friction (1/s). */
internal const val FLING_MAX = 480f
internal const val FLING_MIN = 60f
internal const val FLING_STOP = 6f
internal const val FLING_FRICTION = 1.9f

internal class InspectMotion {
    /** 0 = in its place on the home screen, 1 = out in front. */
    val lift = mutableFloatStateOf(0f)
    /**
     * Update 498 (Batch C, Inspect): two-finger pinch zoom (1..[INSPECT_ZOOM_MAX]) and pan, read only while drawing.
     * One finger still turns it; Y / a long press puts zoom and pan back with the pose. Faded out with [lift] on the way back.
     */
    val zoom = mutableFloatStateOf(1f)
    val panX = mutableFloatStateOf(0f)
    val panY = mutableFloatStateOf(0f)
    fun pinch(dz: Float, dx: Float, dy: Float, w: Float, h: Float) {
        if (closing || !started) return
        val (z, x, y) = inspectPinchStep(zoom.floatValue, panX.floatValue, panY.floatValue, dz, dx, dy, w, h)
        zoom.floatValue = z; panX.floatValue = x; panY.floatValue = y
    }
    fun resetZoom() { zoom.floatValue = 1f; panX.floatValue = 0f; panY.floatValue = 0f; resetContentZoom() }

    /**
     * Batch 523 (owner: "pinch-to-zoom works on cases, but NOT on extracted CDs / discs or cartridges"): what came out of the
     * case is drawn by its own composable (InspectContent) over the case's side, with its own touch handlers — the case's
     * pinch handler sits on the case's Box, a sibling, so two fingers on the disc / cartridge never reached it and the disc's
     * drag handler took them as a turn. It now has the same pinch / pan (same limits: [inspectPinchStep]), its own zoom,
     * eased back with its turn ([releaseContent]), reset by Y / long press ([resetPose]) and when it goes back in the case.
     */
    val contentZoom = mutableFloatStateOf(1f)
    val contentPanX = mutableFloatStateOf(0f)
    val contentPanY = mutableFloatStateOf(0f)
    fun pinchContent(dz: Float, dx: Float, dy: Float, w: Float, h: Float) {
        if (closing || !started || out.floatValue < 0.5f) return
        contentEase?.cancel()
        val (z, x, y) = inspectPinchStep(contentZoom.floatValue, contentPanX.floatValue, contentPanY.floatValue, dz, dx, dy, w, h)
        contentZoom.floatValue = z; contentPanX.floatValue = x; contentPanY.floatValue = y
    }
    fun resetContentZoom() { contentZoom.floatValue = 1f; contentPanX.floatValue = 0f; contentPanY.floatValue = 0f }

    /*
     * Update 504 (owner: "pause the automatic motion while I handle it, then let it settle back"): fingers on the piece now
     * (counted in the pinch handler's Initial pass, which sees every touch first). The first finger down pauses everything
     * that moves by itself — the showcase turn, the sway (folded into the pose, no jump), a fling, a return under way, the
     * slow turn of what came out of the case ([idlePaused]) — so the piece follows the gesture alone. Only when the last
     * finger lifts does [release] start the wait (Stay turned for, 3 s by default); then zoom, pan and pose ease back
     * together in [INSPECT_IDLE_RETURN_MS] and the idle motion carries on from where it stopped. Any new touch cancels the
     * wait / the return at once.
     */
    var fingers = 0
    val idlePaused = androidx.compose.runtime.mutableStateOf(false)
    /** Update 504: the turn of what came out of the case, 0..1, advanced only while not [idlePaused] (no restart, no jump). */
    val contentPhase = mutableFloatStateOf(0f)
    /** Update 504: when two fingers last moved it — a tap that ends a pinch never opens / turns / closes anything. */
    var lastPinchAt = 0L
    fun pinchedJustNow(): Boolean = android.os.SystemClock.uptimeMillis() - lastPinchAt < 450L
    fun touchDown() {
        fingers = maxOf(fingers, 1)
        if (closing || !started) return
        spinJob?.cancel(); easeJob?.cancel(); contentEase?.cancel(); stopSway()
        idlePaused.value = true
        if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect pause fingers=$fingers")
    }
    fun touchUp(scope: CoroutineScope) {
        fingers = 0
        // (A fling still turning it is the last interaction: it calls release when it stops.)
        if (spinJob?.isActive != true && easeJob?.isActive != true) release(scope)
    }
    /** The showcase turn, degrees (positive: the front turns right, so its left side — a case's spine — shows). */
    val turn = mutableFloatStateOf(0f)
    /** Your own turn on top (drag / right stick). */
    val manual = mutableFloatStateOf(0f)
    /** Its opacity (the short cross-fade used instead of the flight). */
    val fade = mutableFloatStateOf(1f)
    /**
     * Update 274 (Toni): the gentle sway, degrees — ±24° left and right over [CART_SPIN_MS], as the pieces on the home
     * rows sway — while it's left alone: after its turn back (Features.inspectSway), and all the time with Wobble
     * (Features.inspectMode). Any touch, the stick, Y or a tap folds it into the turn and stops it (no jump).
     */
    val sway = mutableFloatStateOf(0f)
    private var swayJob: Job? = null
    /** Update 274: Wobble — it can't be turned by hand (drag, stick, tap's turn, Y); it only sways. */
    var handsOff = false

    /** Update 274, testing only: held at a set angle (MediaInspect.testPose) — no turn, no sway. */
    var frozen = false
    fun holdAt(yaw: Float, pitchDeg: Float) {
        frozen = true
        spinJob?.cancel(); easeJob?.cancel(); swayJob?.cancel(); sway.floatValue = 0f
        turn.floatValue = 0f; manual.floatValue = yaw; pitch.floatValue = pitchDeg
    }

    /** Update 274: starts the sway, fading in, unless it's swaying already, closing, or a case is open. */
    fun startSway(scope: CoroutineScope) {
        // (Update 504: every way back to rest — the settle-back, Y, a tap's turn once round — ends here: idle motion resumes.)
        if (fingers == 0) idlePaused.value = false
        if (closing || !started || frozen) return
        if (!handsOff && !Features.inspectSway.state.value) return
        if (swayJob?.isActive == true) return
        swayJob = scope.launch {
            var t = 0f
            var amp = 0f
            var last = -1L
            while (!closing) {
                val now = withFrameNanos { it }
                if (last > 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    // (Not while a case is open — the open book is drawn from the front only.)
                    val caseBusy = opened || lid.floatValue > 0.001f || out.floatValue > 0.001f
                    val target = if (caseBusy) 0f else 1f
                    amp += (target - amp) * (dt * 1.6f).coerceAtMost(1f)
                    t += dt
                    sway.floatValue = 24f * amp * sin(t * 1000f / CART_SPIN_MS * 2f * PI.toFloat())
                }
                last = now
            }
        }
    }

    /** Update 274: stops the sway where it is, folded into your own turn, so nothing jumps. */
    fun stopSway() {
        swayJob?.cancel(); swayJob = null
        val s = sway.floatValue
        if (s != 0f) { manual.floatValue += s; sway.floatValue = 0f }
    }
    /** The right stick's left / right (−1…1), 0 at rest. */
    val stick = mutableFloatStateOf(0f)
    /** Where it came from (window px); on the way back its place is read again. */
    var from: Rect? = null
    /**
     * Update 330: it comes out of a box where it stood spine-out (Cardboard box): it starts turned to its spine, at its
     * spine's height, and turns to face you as it comes forward — and back to its spine on its way home.
     */
    var fromSpine = false
    /** Update 330: how far it's turned from facing you when it starts out from a spine (90: spine-on). */
    var spineYaw = 90f
    /**
     * 673b: it starts as it stood at home - turned [fromYaw]°, tilted [fromPitch]° more than a piece is, drawn at [fromFill] of
     * its place's height - and eases to facing you as it comes forward; back the same way (Coverflow details' big case).
     */
    var fromYaw = 0f
    var fromPitch = 0f
    var fromFill = PULL_FILL
    /** 673b: a disc from Disc station's turning tray - it starts at the angle the tray had turned it to ([fromRoll]) and lands
     *  at the tray's angle then ([DiscTray]), turning upright on its way out. */
    var rollHome = false
    var fromRoll = 0f
    /** 673b: the piece has been drawn since it [started] (MediaInspectPiece) - open(awaitDrawn) waits for it. */
    val drawnOnce = mutableStateOf(false)
    /** Update 400: the case's front picture is drawn-ready (set by its Case3D). */
    @Volatile var artReady = false
    // (673b: observed - the piece's layer reads it, so the frame that hides its home copy (MediaInspect.hold) is the frame that
    // draws it; a plain field left the piece at alpha 0 until the lift's first tick - Flip 2 pkf673i: Disc station's tray empty
    // for a frame as Inspect lifted its disc.)
    var started by mutableStateOf(false)
    var closing = false
    /** A 3D model: it turns only as far as its pictures go (±60°). */
    var limited = false
    /** Update 189: a case's lid, 0 shut … 1 wide open. */
    val lid = mutableFloatStateOf(0f)
    /** Update 189: 0 the disc / cartridge in its case … 1 out in the middle, the case aside. */
    val out = mutableFloatStateOf(0f)
    /** Update 189: the case is (being) opened. */
    var opened = false
    /** Update 189: your own turn of what came out of the case (a drag on it), degrees. */
    val contentTurn = mutableFloatStateOf(0f)
    private var contentEase: Job? = null

    /** Update 189: turns what came out of the case [deg] more by hand. */
    fun nudgeContent(deg: Float) { contentEase?.cancel(); contentTurn.floatValue += deg }

    /**
     * Update 324 (Toni: "a disc or cartridge taken out of its case can't be turned all the way round, only in the
     * cartridge / disc looks"): it tilts over its top and under its bottom too (−180…180, wrapped), as a piece of the
     * Cartridges & discs looks does; it comes back with [releaseContent].
     */
    val contentPitch = mutableFloatStateOf(0f)
    fun nudgeContentPitch(deg: Float) {
        contentEase?.cancel()
        var p = contentPitch.floatValue + deg
        if (p > 180f) p -= 360f
        if (p < -180f) p += 360f
        contentPitch.floatValue = p
    }

    /**
     * Update 189: let go: it turns back to face you (the short way). (Update 238, #116: after the hold you picked, slowly
     * — or not at all with "Turned pieces turn back by themselves" off; turning it again stops the return at once.)
     */
    fun releaseContent(scope: CoroutineScope, touch: Boolean = true) {
        contentEase?.cancel()
        // (Update 505, found with the printed test disc: a drag on the disc / cartridge out of its case paused nothing — its own
        // slow turn went on under your finger and through the wait. Same rule as [release]: never while a finger is down, then
        // the wait, then 360 ms back after a touch (the stick keeps "Turning back"), then its idle turn carries on.)
        if (touch && fingers > 0) return
        val hold = Features.inspectHold.state.value.ms
        val back = Features.inspectAutoReturn.state.value
        val dur = if (touch) INSPECT_IDLE_RETURN_MS else Features.inspectReturnSpeed.state.value.ms
        contentEase = scope.launch {
            delay(hold)
            if (back) {
                val now = contentTurn.floatValue
                val to = (now / 360f).roundToInt() * 360f
                val p0 = contentPitch.floatValue
                val z0 = contentZoom.floatValue; val x0 = contentPanX.floatValue; val y0 = contentPanY.floatValue
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect content settle hold=$hold dur=$dur touch=$touch turn=$now->$to zoom=$z0")
                animate(0f, 1f, animationSpec = tween(dur, easing = if (touch) FastOutSlowInEasing else RETURN_EASE)) { k, _ ->
                    contentTurn.floatValue = now + (to - now) * k
                    contentPitch.floatValue = p0 * (1f - k)
                    // (Batch 523: its zoom and pan come back with it, as the case's do.)
                    contentZoom.floatValue = z0 + (1f - z0) * k; contentPanX.floatValue = x0 * (1f - k); contentPanY.floatValue = y0 * (1f - k)
                }
                contentTurn.floatValue = 0f
                contentPitch.floatValue = 0f
                resetContentZoom()
            } else if (contentZoom.floatValue != 1f || contentPanX.floatValue != 0f || contentPanY.floatValue != 0f) {
                // (Batch 523: with "turn back by themselves" off the turn stays, the zoom still eases back - as the case's.)
                val z0 = contentZoom.floatValue; val x0 = contentPanX.floatValue; val y0 = contentPanY.floatValue
                animate(0f, 1f, animationSpec = tween(dur, easing = FastOutSlowInEasing)) { k, _ ->
                    contentZoom.floatValue = z0 + (1f - z0) * k; contentPanX.floatValue = x0 * (1f - k); contentPanY.floatValue = y0 * (1f - k)
                }
                resetContentZoom()
            }
            if (fingers == 0) idlePaused.value = false
        }
    }

    /** Update 238 (#117): your tilt over its top / under its bottom, degrees (positive: its top comes towards you). */
    val pitch = mutableFloatStateOf(0f)
    /** Update 238 (#117): the right stick's up / down (−1…1), 0 at rest. */
    val stickY = mutableFloatStateOf(0f)
    /**
     * Update 238 (#117): a case — its own slight tilt (CASE_PITCH) added in yawSign. (Update 240, #117: it tilts all the
     * way round now too, as a cartridge / card / disc does (−180…180, wrapped): Case3D has its bottom face.)
     */
    var boxPitch = false

    /** Update 238 (#117): tilts it [deg] more by hand (stops the showcase turn and any return). Not while a case is open. */
    fun nudgePitch(deg: Float) {
        if (closing || !started || handsOff) return
        // (The open book — CaseOpenDraw — is drawn only from the front.)
        if (opened || lid.floatValue > 0.001f || out.floatValue > 0.001f) return
        spinJob?.cancel(); easeJob?.cancel(); stopSway()
        var p = pitch.floatValue + deg
        // (Update 240, #117: wrapped for a case too — it was held to 0…176° all told.)
        if (p > 180f) p -= 360f else if (p < -180f) p += 360f
        pitch.floatValue = p
    }

    /**
     * Update 238 (#117): −1 while it's tilted past upright (upside down), else 1 — a sideways drag / stick turns it the
     * way your finger goes even then.
     */
    fun yawSign(): Float {
        val total = pitch.floatValue + (if (boxPitch) CASE_PITCH else 0f)
        return if (cos(Math.toRadians(total.toDouble())) < 0.0) -1f else 1f
    }

    /** Update 238 (#117): its tilt back to upright (the short way), over [ms]. */
    private suspend fun levelPitch(ms: Int) {
        val p0 = pitch.floatValue
        if (abs(p0) > 0.1f) animate(p0, 0f, animationSpec = tween(ms, easing = FastOutSlowInEasing)) { v, _ -> pitch.floatValue = v }
        pitch.floatValue = 0f
    }

    /**
     * Update 238 (#117): back to how it first stood — facing you, upright (Y, or a long press on it). At once,
     * whatever the return settings say.
     */
    fun resetPose(scope: CoroutineScope) {
        if (closing || !started) return
        resetZoom() // (Update 498: zoom and pan back too — also with Wobble on, which only blocks the turn)
        if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect reset zoom=${zoom.floatValue} pan=${panX.floatValue},${panY.floatValue}")
        if (handsOff) return
        spinJob?.cancel(); easeJob?.cancel(); contentEase?.cancel(); stopSway()
        easeJob = scope.launch {
            val total = turn.floatValue + manual.floatValue
            val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
            turn.floatValue = total; manual.floatValue = 0f
            val p0 = pitch.floatValue
            val c0 = contentTurn.floatValue
            val cTo = (c0 / 360f).roundToInt() * 360f
            animate(0f, 1f, animationSpec = tween(480, easing = FastOutSlowInEasing)) { v, _ ->
                turn.floatValue = total + (front - total) * v
                pitch.floatValue = p0 * (1f - v)
                contentTurn.floatValue = c0 + (cTo - c0) * v
            }
            turn.floatValue = 0f; pitch.floatValue = 0f; contentTurn.floatValue = 0f
            startSway(scope)
        }
    }
    private var caseJob: Job? = null

    /**
     * Update 189: opens the case (it turns to face you, the lid swings open — not a cardboard box, [hinged] false —
     * then, with something inside, [hasContent], the case moves aside and that comes out) or closes it again.
     */
    fun toggleCase(scope: CoroutineScope, hinged: Boolean, hasContent: Boolean) {
        if (closing || !started) return
        caseJob?.cancel(); stopSway()
        opened = !opened
        caseJob = scope.launch {
            if (opened) {
                spinJob?.cancel(); easeJob?.cancel()
                levelPitch(300) // (Update 238, #117: upright first — the open book is drawn from the front only.)
                val total = turn.floatValue + manual.floatValue
                val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
                turn.floatValue = total
                manual.floatValue = 0f
                if (abs(front - total) > 0.5f) animate(total, front, animationSpec = tween(380, easing = FastOutSlowInEasing)) { v, _ -> turn.floatValue = v }
                turn.floatValue = 0f
                if (hinged) animate(lid.floatValue, 1f, animationSpec = tween(760, easing = CubicBezierEasing(0.35f, 0f, 0.2f, 1f))) { v, _ -> lid.floatValue = v }
                if (hasContent) {
                    delay(if (hinged) 260 else 0)
                    animate(out.floatValue, 1f, animationSpec = tween(700, easing = CubicBezierEasing(0.3f, 0f, 0.15f, 1f))) { v, _ -> out.floatValue = v }
                }
            } else {
                if (out.floatValue > 0f) animate(out.floatValue, 0f, animationSpec = tween(560, easing = FastOutSlowInEasing)) { v, _ -> out.floatValue = v }
                if (lid.floatValue > 0f) animate(lid.floatValue, 0f, animationSpec = tween(620, easing = FastOutSlowInEasing)) { v, _ -> lid.floatValue = v }
            }
            caseStepDone() // (Update 504)
        }
    }
    /**
     * Update 200: opening a step at a time. [openLid] opens the case (turned to face you, its lid swung open, what's in it
     * still lying in it, so the open case can be looked at and turned); [takeOut] lifts the disc / cartridge out beside it;
     * [putBack] lays it back in the open case; [closeCase] puts it back and shuts the lid.
     */
    fun openLid(scope: CoroutineScope) {
        if (closing || !started) return
        caseJob?.cancel(); stopSway()
        opened = true
        caseJob = scope.launch {
            spinJob?.cancel(); easeJob?.cancel()
            levelPitch(300) // (Update 238, #117: upright first.)
            val total = turn.floatValue + manual.floatValue
            val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
            turn.floatValue = total
            manual.floatValue = 0f
            if (abs(front - total) > 0.5f) animate(total, front, animationSpec = tween(380, easing = FastOutSlowInEasing)) { v, _ -> turn.floatValue = v }
            turn.floatValue = 0f
            animate(lid.floatValue, 1f, animationSpec = tween(760, easing = CubicBezierEasing(0.35f, 0f, 0.2f, 1f))) { v, _ -> lid.floatValue = v }
            caseStepDone() // (Update 504)
        }
    }

    fun takeOut(scope: CoroutineScope) {
        if (closing || !started) return
        caseJob?.cancel(); stopSway()
        opened = true
        caseJob = scope.launch {
            // (Turned to face you first, so it lifts out of where it's seen lying.)
            spinJob?.cancel(); easeJob?.cancel()
            levelPitch(300) // (Update 238, #117: upright too.)
            val total = turn.floatValue + manual.floatValue
            val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
            turn.floatValue = total; manual.floatValue = 0f
            if (abs(front - total) > 0.5f) animate(total, front, animationSpec = tween(300, easing = FastOutSlowInEasing)) { v, _ -> turn.floatValue = v }
            turn.floatValue = 0f
            if (lid.floatValue < 1f) animate(lid.floatValue, 1f, animationSpec = tween(500, easing = FastOutSlowInEasing)) { v, _ -> lid.floatValue = v }
            animate(out.floatValue, 1f, animationSpec = tween(700, easing = CubicBezierEasing(0.3f, 0f, 0.15f, 1f))) { v, _ -> out.floatValue = v }
            caseStepDone() // (Update 504)
        }
    }

    fun putBack(scope: CoroutineScope) {
        if (closing) return
        caseJob?.cancel()
        // (Update 324: back in the case upright.)
        contentEase?.cancel(); contentPitch.floatValue = 0f
        // (Batch 523: back in the case at its own size - the next time it comes out it starts unzoomed, centred.)
        val z0 = contentZoom.floatValue; val x0 = contentPanX.floatValue; val y0 = contentPanY.floatValue
        caseJob = scope.launch {
            if (z0 != 1f || x0 != 0f || y0 != 0f) animate(0f, 1f, animationSpec = tween(200, easing = FastOutSlowInEasing)) { k, _ ->
                contentZoom.floatValue = z0 + (1f - z0) * k; contentPanX.floatValue = x0 * (1f - k); contentPanY.floatValue = y0 * (1f - k)
            }
            resetContentZoom()
            if (out.floatValue > 0f) animate(out.floatValue, 0f, animationSpec = tween(560, easing = FastOutSlowInEasing)) { v, _ -> out.floatValue = v }
            caseStepDone() // (Update 504)
        }
    }

    /**
     * Update 504: a tap / stick click that opens the case, takes out or puts back what's in it is an interaction that ends
     * here: it cancelled the pending settle-back (easeJob), so the idle motion of what came out (its slow turn) carries on
     * from where it stopped instead of staying paused until the next touch. Never while a finger is still down.
     */
    private fun caseStepDone() {
        if (fingers == 0) idlePaused.value = false
        if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect resume (case step)")
    }

    fun closeCase(scope: CoroutineScope) {
        if (closing) return
        caseJob?.cancel()
        opened = false
        caseJob = scope.launch {
            if (out.floatValue > 0f) animate(out.floatValue, 0f, animationSpec = tween(560, easing = FastOutSlowInEasing)) { v, _ -> out.floatValue = v }
            if (lid.floatValue > 0f) animate(lid.floatValue, 0f, animationSpec = tween(620, easing = FastOutSlowInEasing)) { v, _ -> lid.floatValue = v }
            startSway(scope) // (Update 274: shut again, it sways again.)
        }
    }

    /**
     * Update 200: a tap on the case. Shut: it opens. Open with the disc in it: a tap on the disc ([onItem]) takes it out,
     * a tap elsewhere shuts it. With the disc out: the disc goes back and the case shuts.
     */
    fun tapCase(scope: CoroutineScope, hasContent: Boolean, onItem: Boolean) {
        when {
            !opened -> openLid(scope)
            out.floatValue > 0.5f -> closeCase(scope)
            hasContent && onItem -> takeOut(scope)
            else -> closeCase(scope)
        }
    }

    /** Update 200: a click of either stick: open → take out → put back and shut, one step a click. */
    fun stickClick(scope: CoroutineScope, hasContent: Boolean) {
        when {
            !opened -> openLid(scope)
            hasContent && out.floatValue < 0.5f -> takeOut(scope)
            else -> closeCase(scope)
        }
    }

    private var openJob: Job? = null
    private var spinJob: Job? = null
    private var easeJob: Job? = null

    /** The angle to draw it at now. */
    fun yaw(): Float {
        val k = lift.floatValue
        // A little turn as it flies (and square again when it lands), so it moves like a thing, not a picture.
        val fly = if (fromSpine) {
            // (Update 330: from its spine (90°) to its front, eased.)
            val e = (1f - k).coerceIn(0f, 1f)
            spineYaw * e * e * (3f - 2f * e)
        } else if (fromYaw != 0f) fromYaw * pullEase(k) // (673b: from the angle it stood at home)
        else if (k > 0f && k < 1f) -14f * sin(PI.toFloat() * k) else 0f
        val y = turn.floatValue + manual.floatValue + fly + sway.floatValue
        return if (limited) y.coerceIn(-60f, 60f) else y
    }

    /**
     * 0.6.18 (Toni): let go of a drag with speed and it keeps turning, slower and slower, until it stops — then the usual
     * return ([release]). Gentle on purpose: at most [FLING_MAX]° a second and an easy friction, so even a hard flick
     * turns it about three quarters round at most. A new touch / the stick / Y / a tap stop it (nudge, nudgePitch,
     * spinOnce and resetPose cancel spinJob). [vYaw] / [vPitch]: degrees a second as you let go.
     */
    fun fling(scope: CoroutineScope, vYaw: Float, vPitch: Float) {
        if (closing || !started || handsOff) { release(scope); return }
        var vy = vYaw.coerceIn(-FLING_MAX, FLING_MAX)
        val caseBusy = opened || lid.floatValue > 0.001f || out.floatValue > 0.001f
        var vp = if (caseBusy) 0f else vPitch.coerceIn(-FLING_MAX * 0.6f, FLING_MAX * 0.6f)
        if (abs(vy) < FLING_MIN && abs(vp) < FLING_MIN) { release(scope); return }
        spinJob?.cancel(); easeJob?.cancel(); stopSway()
        spinJob = scope.launch {
            var last = -1L
            while ((abs(vy) >= FLING_STOP || abs(vp) >= FLING_STOP) && !closing) {
                val now = withFrameNanos { it }
                if (last > 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    var m = manual.floatValue + vy * dt
                    if (limited) {
                        val lo = -60f - turn.floatValue; val hi = 60f - turn.floatValue
                        if (m < lo || m > hi) { m = m.coerceIn(lo, hi); vy = 0f }
                    }
                    manual.floatValue = m
                    if (vp != 0f) {
                        var p = pitch.floatValue + vp * dt
                        if (p > 180f) p -= 360f else if (p < -180f) p += 360f
                        pitch.floatValue = p
                    }
                    val k = kotlin.math.exp(-FLING_FRICTION * dt)
                    vy *= k; vp *= k
                }
                last = now
            }
            release(scope)
        }
    }

    /** Turns it [deg] more by hand (stops the showcase turn). */
    fun nudge(deg: Float) {
        if (handsOff) return
        spinJob?.cancel(); easeJob?.cancel(); stopSway()
        var m = manual.floatValue + deg
        if (limited) m = m.coerceIn(-60f - turn.floatValue, 60f - turn.floatValue)
        manual.floatValue = m
    }

    /**
     * Update 199: a tap on a cartridge, disc or 3D piece (nothing to open): it turns once round to show every side (a 3D
     * model: to one side, the other and back), from facing you. A drag or the stick stops it.
     */
    fun spinOnce(scope: CoroutineScope) {
        if (closing || !started || handsOff || lift.floatValue < 0.999f || spinJob?.isActive == true) return
        easeJob?.cancel(); stopSway()
        spinJob = scope.launch {
            val total = turn.floatValue + manual.floatValue
            val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
            turn.floatValue = 0f
            // (Update 238, #117: upright again too, in the same move.)
            val p0 = pitch.floatValue
            animate(0f, 1f, animationSpec = tween(220, easing = FastOutSlowInEasing)) { v, _ ->
                manual.floatValue = total + (front - total) * v
                pitch.floatValue = p0 * (1f - v)
            }
            manual.floatValue = 0f; pitch.floatValue = 0f
            showcase()
            startSway(scope)
        }
    }

    /**
     * Let go: it eases back to facing you. (Update 238, #116/#117: it stays at its angle — turned and tilted — for the
     * hold you picked (Settings › Game look › More look options › "Stay turned for" / "Turning back"), then turns back
     * slowly and gently, upright as well; with "Turned pieces turn back by themselves" off it stays as you left it. A
     * drag, the stick, a tap or Y stops the return at once — nudge / nudgePitch / spinOnce / resetPose cancel it.)
     */
    fun release(scope: CoroutineScope, touch: Boolean = true) {
        if (closing) return
        easeJob?.cancel()
        // (Update 504: never while a finger is still on it — the wait starts when the last one lifts.)
        if (touch && fingers > 0) return
        val hold = Features.inspectHold.state.value.ms
        val turnBack = Features.inspectAutoReturn.state.value
        // (Update 504: after a touch, zoom, pan and pose come back together quickly (300–400 ms, owner); the stick keeps the
        // "Turning back" speed. With "turn back by themselves" off the pose stays where you left it — zoom and pan still
        // come back, so the piece is never left enlarged off its place.)
        val dur = if (touch) INSPECT_IDLE_RETURN_MS else Features.inspectReturnSpeed.state.value.ms
        easeJob = scope.launch {
            delay(hold)
            val total = turn.floatValue + manual.floatValue
            val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
            val m0 = manual.floatValue
            val mTo = if (turnBack) front - turn.floatValue else m0
            val p0 = pitch.floatValue
            val z0 = zoom.floatValue; val x0 = panX.floatValue; val y0 = panY.floatValue
            if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect settle hold=$hold dur=$dur touch=$touch zoom=$z0 yaw=$m0->$mTo pitch=$p0")
            if (m0 != mTo || p0 != 0f && turnBack || z0 != 1f || x0 != 0f || y0 != 0f) {
                animate(0f, 1f, animationSpec = tween(dur, easing = if (touch) FastOutSlowInEasing else RETURN_EASE)) { v, _ ->
                    manual.floatValue = m0 + (mTo - m0) * v
                    if (turnBack) pitch.floatValue = p0 * (1f - v)
                    zoom.floatValue = z0 + (1f - z0) * v; panX.floatValue = x0 * (1f - v); panY.floatValue = y0 * (1f - v)
                }
            }
            if (turnBack) pitch.floatValue = 0f
            // (Batch 523: the case's own zoom only - what came out eases its zoom back with its turn, releaseContent.)
            zoom.floatValue = 1f; panX.floatValue = 0f; panY.floatValue = 0f
            if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect resume")
            idlePaused.value = false // (the slow turn of what came out carries on where it stopped)
            startSway(scope) // (Update 274: still again, it goes back to its sway.)
        }
    }

    /**
     * Out it comes: [full] the flight (else a short fade, the carousel stepping back at once); [spin] then turns it once
     * round to show it from every side.
     */
    fun open(scope: CoroutineScope, full: Boolean, spin: Boolean, awaitDrawn: Boolean = false) {
        if (started) return
        started = true
        if (!awaitDrawn) MediaInspect.hold.value = true // (Update 401, D86: its card stays hidden while it flies)
        openJob = scope.launch {
            if (awaitDrawn) {
                // (673b: a piece lifted where it stands is drawn at its home place first - in the game window, its own surface -
                // and only then does its home copy go. Flip 2 pkf673j, Disc station: the home screen's frame without the disc
                // reached the screen ~80 ms before the window's first frame with it, the tray empty in between. At most 400 ms,
                // then two more frames for the window's frame to be shown; the two coincide meanwhile.)
                val t0 = android.os.SystemClock.uptimeMillis()
                while (!drawnOnce.value && android.os.SystemClock.uptimeMillis() - t0 < 400L) withFrameNanos { }
                withFrameNanos { }; withFrameNanos { }
                MediaInspect.hold.value = true
            }
            if (!full) {
                lift.floatValue = 1f
                MediaInspect.amount.floatValue = 1f
                fade.floatValue = 0f
                animate(0f, 1f, animationSpec = tween(160)) { v, _ -> fade.floatValue = v }
                startSway(scope)
                return@launch
            }
            animate(0f, 1f, animationSpec = tween(680, easing = CubicBezierEasing(0.33f, 0f, 0.2f, 1f))) { v, _ -> // (Update 402: a gentler, longer ease — the old curve did most of the flight in the first 3 frames.)
                lift.floatValue = v
                MediaInspect.amount.floatValue = v
            }
            // (Update 274: Wobble skips the turn once round — it just sways.)
            if (spin && !closing && !handsOff) spinJob = scope.launch { showcase(); startSway(scope) }
            else startSway(scope)
        }
    }

    /** The slow turn once round (a 3D model: to one side, the other, and back), ending facing you. */
    private suspend fun showcase() {
        delay(160)
        val ease = CubicBezierEasing(0.45f, 0f, 0.4f, 1f)
        if (limited) {
            animate(0f, 1f, animationSpec = tween(3600, easing = ease)) { v, _ -> turn.floatValue = 60f * sin(2f * PI.toFloat() * v) }
            turn.floatValue = 0f
        } else {
            animate(0f, 360f, animationSpec = tween(3600, easing = ease)) { v, _ -> turn.floatValue = v }
            // (A full turn is facing you again; counted from 0 so letting go eases the short way.)
            turn.floatValue = 0f
        }
    }

    /** Back it goes: turns to face you, shrinks and flies to its place ([full]; else a short fade). Ends with amount 0. */
    suspend fun close(full: Boolean) {
        stopSway()
        closing = true
        openJob?.cancel(); spinJob?.cancel(); easeJob?.cancel(); caseJob?.cancel()
        // (Update 189: an opened case goes back together first — quickly.)
        if (out.floatValue > 0f || lid.floatValue > 0f) {
            if (full) {
                if (out.floatValue > 0f) animate(out.floatValue, 0f, animationSpec = tween(260)) { v, _ -> out.floatValue = v }
                if (lid.floatValue > 0f) animate(lid.floatValue, 0f, animationSpec = tween(300)) { v, _ -> lid.floatValue = v }
            }
            out.floatValue = 0f; lid.floatValue = 0f; opened = false
        }
        if (!started) { MediaInspect.amount.floatValue = 0f; MediaInspect.hold.value = false; return }
        if (!full) {
            animate(fade.floatValue, 0f, animationSpec = tween(140)) { v, _ -> fade.floatValue = v }
            MediaInspect.hold.value = false
        } else coroutineScope {
            val total = turn.floatValue + manual.floatValue
            val front = if (limited) 0f else (total / 360f).roundToInt() * 360f
            // (Both in the same frame: no jump.)
            turn.floatValue = total
            manual.floatValue = 0f
            launch { animate(total, front, animationSpec = tween(420, easing = FastOutSlowInEasing)) { v, _ -> turn.floatValue = v } }
            launch { levelPitch(420) } // (Update 238, #117: upright again on its way back.)
            animate(lift.floatValue, 0f, animationSpec = tween(520, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f))) { v, _ ->
                lift.floatValue = v
                MediaInspect.amount.floatValue = v
                if (v < 0.06f) MediaInspect.hold.value = false // (Update 402: the card comes back only as the piece lands on it — 0.35 showed two copies for the last third of the flight.)
            }
        }
        MediaInspect.hold.value = false
        MediaInspect.amount.floatValue = 0f
    }
}

/**
 * Update 162: the right stick turns the piece (left / right); let go and it eases back. Set on the game window's own
 * view (the stick goes to the focused window); asleep while the stick rests.
 */
@Composable
internal fun InspectStick(motion: InspectMotion) {
    val view = LocalView.current
    val resetScope = rememberCoroutineScope() // (Update 238, #117: Y's reset)
    DisposableEffect(view, motion) {
        view.setOnGenericMotionListener { _, ev ->
            if (ev.isFromSource(InputDevice.SOURCE_JOYSTICK) && ev.action == MotionEvent.ACTION_MOVE) {
                val rx = ev.getAxisValue(MotionEvent.AXIS_Z)
                motion.stick.floatValue = if (abs(rx) > 0.25f) rx else 0f
                // (Update 238, #117: its up / down tilts it.)
                val ry = ev.getAxisValue(MotionEvent.AXIS_RZ)
                motion.stickY.floatValue = if (abs(ry) > 0.25f) ry else 0f
            }
            // (Update 162 (review): never taken — the same event carries the left stick, which Android turns into D-pad
            // presses for the window's buttons only when nobody handles it.)
            false
        }
        onDispose { view.setOnGenericMotionListener(null) }
    }
    // Update 201: the stick click and the right stick, taken where the game window's own window gets them, before any
    // of its parts. Both went only to the part that has the focus — and right after the window opened, or after a finger
    // turned the piece, nothing in it had: the first click was lost (the case opened, took out or closed only on the
    // second click) and the stick didn't turn it.
    DisposableEffect(view, motion) {
        val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
        val original = window?.callback
        if (window == null || original == null) return@DisposableEffect onDispose { }
        val wrapped = object : android.view.Window.Callback by original {
            override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
                val code = event.keyCode
                val hook = MediaInspect.stickClick
                if (hook != null && (code == android.view.KeyEvent.KEYCODE_BUTTON_THUMBL || code == android.view.KeyEvent.KEYCODE_BUTTON_THUMBR)) {
                    if (event.action == android.view.KeyEvent.ACTION_DOWN && event.repeatCount == 0) hook()
                    return true
                }
                // Update 238 (#117): Y puts the piece back as it first stood (facing you, upright) — only while it's out
                // and nothing in the window takes Y (the stick clicks stay the case's / the turn's).
                if (code == android.view.KeyEvent.KEYCODE_BUTTON_Y && motion.started && !motion.closing && motion.lift.floatValue >= 0.999f) {
                    if (event.action == android.view.KeyEvent.ACTION_DOWN && event.repeatCount == 0) motion.resetPose(resetScope)
                    return true
                }
                return original.dispatchKeyEvent(event)
            }
            override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
                if (event.isFromSource(InputDevice.SOURCE_JOYSTICK) && event.action == MotionEvent.ACTION_MOVE) {
                    val rx = event.getAxisValue(MotionEvent.AXIS_Z)
                    motion.stick.floatValue = if (abs(rx) > 0.25f) rx else 0f
                    val ry = event.getAxisValue(MotionEvent.AXIS_RZ) // (Update 238, #117: the tilt)
                    motion.stickY.floatValue = if (abs(ry) > 0.25f) ry else 0f
                }
                // (Never taken here either: the left stick still moves through the window's buttons.)
                return original.dispatchGenericMotionEvent(event)
            }
        }
        window.callback = wrapped
        onDispose { if (window.callback === wrapped) window.callback = original }
    }
    LaunchedEffect(motion) {
        // (Update 162 (review): ends once it's closing — held stick and closing made this loop spin without ever waiting.)
        // (Update 238, #117: the stick's up / down tilts it too — over its top, under its bottom.)
        val held = { abs(motion.stick.floatValue) > 0.25f || abs(motion.stickY.floatValue) > 0.25f }
        while (!motion.closing) {
            snapshotFlow { held() }.first { it }
            if (motion.closing) break
            var last = -1L
            // (Update 198: with the disc / cartridge out of its case, the stick turns that — it used to flip the case
            // aside behind it.)
            val content = motion.out.floatValue > 0.5f
            // (Update 505: turning what came out with the stick pauses its own slow turn too; releaseContent resumes it.)
            if (content) motion.idlePaused.value = true
            while (held() && !motion.closing) {
                val now = withFrameNanos { it }
                if (last > 0L) {
                    val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                    val deg = motion.stick.floatValue * 200f * dt
                    if (content) motion.nudgeContent(deg)
                    else {
                        if (deg != 0f) motion.nudge(deg * motion.yawSign())
                        val tilt = motion.stickY.floatValue * 160f * dt
                        if (tilt != 0f) motion.nudgePitch(tilt)
                    }
                }
                last = now
            }
            if (content) motion.releaseContent(this, touch = false) else motion.release(this, touch = false)
        }
    }
}

/**
 * Update 162: the piece itself, drawn over the game window: it flies between its card ([InspectMotion.from], read
 * again on the way back) and its place [slot] (window px) beside the window's parts. Fills the window (no taps of its
 * own outside the piece).
 */
@Composable
internal fun MediaInspectPiece(piece: InspectPiece, motion: InspectMotion, slot: Rect?, displayId: Int, hint: Boolean = true) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    // Update 292: Inspect is on screen (for the freeze snapshot of a crash report).
    DisposableEffect(displayId) {
        com.shelf.launcher.data.crash.FreezeWatchdog.state("inspectOnDisplay$displayId", "since " + java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date()))
        onDispose { com.shelf.launcher.data.crash.FreezeWatchdog.state("inspectOnDisplay$displayId", null) }
    }
    // Where this overlay sits in the window (the places are in window px).
    val win = remember { FloatArray(2) }
    val yawOf: () -> Float = remember(motion) { { motion.yaw() } }
    // Update 189: the opening case (CaseOpen.kt): its lid, what lies in it, and whether that's still in it.
    val openOf: () -> Float = remember(motion) { { motion.lid.floatValue } }
    val itemInCase: () -> Boolean = remember(motion) { { motion.out.floatValue <= 0.001f } }
    val caseItem = remember(piece) { caseItemOf(piece.content) }
    // Update 238 (#117): its tilt, read while drawing; a case tilts only over its top (InspectMotion.boxPitch).
    val pitchOf: () -> Float = remember(motion) { { motion.pitch.floatValue } }
    SideEffect { motion.boxPitch = piece.kind == InspectKind.BOX }
    // (Update 274, testing only: held at the angle asked for, once it has landed.)
    LaunchedEffect(piece.game.stableKey) {
        val tp = MediaInspect.testPose ?: return@LaunchedEffect
        snapshotFlow { motion.lift.floatValue >= 0.999f }.first { it }
        delay(250)
        motion.holdAt(tp[0], tp.getOrElse(1) { 0f })
    }
    // Update 198: Settings › Game look › "Open cases side by side": once it has landed, it opens by itself.
    val startOpen = Features.inspectOpenAtStart.state.value
    LaunchedEffect(piece.game.stableKey, startOpen) {
        if (startOpen && piece.kind == InspectKind.BOX && piece.content != null) {
            snapshotFlow { motion.lift.floatValue >= 0.999f }.first { it }
            delay(200)
            if (!motion.opened && !motion.closing) motion.toggleCase(scope, true, true)
        }
    }
    Box(Modifier.fillMaxSize().onGloballyPositioned { c -> val o = c.positionInWindow(); win[0] = o.x; win[1] = o.y }) {
        if (slot != null) {
            // Update 186: a box at its scan's own shape (CoverAspects, noted when the card drew it), so its front isn't cut.
            // (Update 191: not when the real case's shape is known — CaseCatalog.kt.)
            val scanShape = if (piece.kind == InspectKind.BOX && piece.game.platform != "PS1" && CaseCatalog.forGame(piece.game) == null)
                CoverAspects.rawOf(piece.front?.toString())?.coerceIn(piece.aspect * 0.75f, piece.aspect * 1.33f) else null
            val aspect = (scanShape ?: piece.aspect).coerceIn(0.25f, 4f)
            // As big as fits its side of the window (some room kept for its turn and its shadow).
            // (Update 186: always as big as fits — the real-size scaling made a PlayStation or Game Boy case small here,
            // where it stands alone.)
            // (Update 188: bigger still — it stood small in its space on the AYN Thor.)
            // (Update 199: a case that opens keeps room under it for "Tap the case…" — a tall GameCube case pushed it off
            // the bottom of the screen.)
            val hintRoom = if (piece.kind == InspectKind.BOX && piece.content != null) with(density) { 40.dp.toPx() } else 0f
            val roomH = (slot.height - hintRoom).coerceAtLeast(slot.height * 0.6f)
            val itemPlace = remember(piece, aspect) { if (piece.kind == InspectKind.BOX) openItemPlace(piece, aspect) else null }
            // Update 202: the manual's booklet in the open lid (a game with a manual; tap it to read).
            val hasManual = rememberHasManual(piece.game)
            val bookPlace = remember(piece, aspect, hasManual) { if (hasManual && piece.kind == InspectKind.BOX) openBookletPlace(piece, aspect) else null }
            val w = minOf(slot.width * 0.98f, roomH * 0.95f * aspect).coerceAtLeast(8f)
            val h = w / aspect
            val left = slot.left + (slot.width - w) / 2f
            val top = slot.top + (roomH - h) / 2f
            val key = piece.game.stableKey
            Box(
                Modifier
                    .offset { IntOffset((left - win[0]).roundToInt(), (top - win[1]).roundToInt()) }
                    .size(with(density) { w.toDp() }, with(density) { h.toDp() })
                    // (Update 498, Batch C: pinch zoom / pan — draw-time only, scaled in with the lift so the flight back
                    // starts from where it is without a jump.)
                    .graphicsLayer {
                        val k = motion.lift.floatValue
                        val z = 1f + (motion.zoom.floatValue - 1f) * k
                        if (z != 1f || motion.panX.floatValue != 0f || motion.panY.floatValue != 0f) {
                            scaleX = z; scaleY = z
                            translationX = motion.panX.floatValue * k; translationY = motion.panY.floatValue * k
                        }
                    }
                    // Two fingers: pinch / pan, taken in the Initial pass so the one-finger turn and the tap below see
                    // those touches as consumed (their gestures stop); a single finger is never touched here.
                    .pointerInput(piece.kind) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            motion.touchDown() // (Update 504: hands on — the automatic motion pauses)
                            var pinched = false
                            while (true) {
                                val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                val down = ev.changes.count { it.pressed }
                                motion.fingers = down
                                if (down == 0) break
                                if (down >= 2) {
                                    pinched = true
                                    motion.lastPinchAt = android.os.SystemClock.uptimeMillis()
                                    val dz = ev.calculateZoom()
                                    val dp = ev.calculatePan()
                                    motion.pinch(dz, dp.x * motion.zoom.floatValue, dp.y * motion.zoom.floatValue, size.width.toFloat(), size.height.toFloat()) // (local deltas are scaled by the zoom layer above)
                                    ev.changes.forEach { if (it.positionChanged()) it.consume() }
                                }
                            }
                            motion.touchUp(scope) // (Update 504: last finger up — the wait for the settle-back starts)
                            // (Update 500: QA evidence for the touch check — only with the test hooks / in the QA app.)
                            if (pinched && QaTrace.on) android.util.Log.e("VoltcapQA", "inspect pinch zoom=${"%.2f".format(motion.zoom.floatValue)} " +
                                "pan=${motion.panX.floatValue.roundToInt()},${motion.panY.floatValue.roundToInt()} size=${size.width}x${size.height} opened=${motion.out.floatValue > 0f}")
                        }
                    }
                    .graphicsLayer {
                        val k = motion.lift.floatValue
                        alpha = motion.fade.floatValue
                        // (Update 162 (review): not drawn over its card before it comes out — no frame of both at once.)
                        if (!motion.started) alpha = 0f
                        else if (k < 1f) {
                            // On the way back its card's place is read again (the carousel may have settled meanwhile).
                            val f = (if (motion.closing) inspectOrigin(key, displayId) else null) ?: motion.from
                            if (f != null && f.width > 1f && f.top != Float.MAX_VALUE) {
                                // Its size on the card (fitted in its slot as the card draws it), growing to its size here,
                                // a little bigger mid-way as it comes forward, lifted a little on its way.
                                // (Update 330: from a spine — the case turned side-on — at the spine's height.)
                                val sw = if (motion.fromSpine) f.height * aspect else minOf(f.width * motion.fromFill, f.height * motion.fromFill * aspect)
                                val s0 = (sw / w).coerceIn(0.05f, 4f)
                                val pop = sin(PI.toFloat() * k)
                                val s = (s0 + (1f - s0) * k) * (1f + 0.06f * pop)
                                scaleX = s; scaleY = s
                                translationX = (f.center.x - (left + w / 2f)) * (1f - k)
                                translationY = (f.center.y - (top + h / 2f)) * (1f - k) - (if (motion.fromSpine) 0f else h * 0.07f * pop)
                                if (motion.rollHome) rotationZ = shortTurn(if (motion.closing) DiscTray.angleOf(key) ?: motion.fromRoll else motion.fromRoll) * pullEase(k)
                            } else {
                                // No card to come from: it grows in where it stands.
                                val s = 0.6f + 0.4f * k
                                scaleX = s; scaleY = s
                                alpha = motion.fade.floatValue * k
                            }
                        }
                    }
                    // (673b: drawn once since it started - InspectMotion.open(awaitDrawn) hides its home copy only after this.)
                    .drawWithContent { drawContent(); if (motion.started && !motion.drawnOnce.value) motion.drawnOnce.value = true }
                    // Update 189: an opened case moves aside (and shrinks) while what's in it comes out.
                    .graphicsLayer {
                        val o = motion.out.floatValue
                        if (o > 0f) {
                            val s = 1f - CASE_ASIDE_SHRINK * o
                            scaleX = s; scaleY = s
                            // (Update 189 (Thor): not so far — it went off the screen's left edge. Update 198: to the left
                            // half, beside what came out.)
                            translationX = -w * CASE_ASIDE_SHIFT * o
                            translationY = -h * 0.06f * o
                        }
                    }
                    // Update 189: a tap on a case opens it (and closes it again).
                    .pointerInput(piece.kind, piece.content, itemPlace, bookPlace) {
                        // (Update 238, #117: a long press puts it back as it first stood — facing you, upright.)
                        detectTapGestures(onLongPress = { if (!motion.pinchedJustNow()) motion.resetPose(scope) }, onTap = { at ->
                            if (!motion.pinchedJustNow()) inspectTap(piece, motion, scope, itemPlace, bookPlace, at, size.width.toFloat(), size.height.toFloat())
                        })
                    }
                    // A horizontal drag turns it yourself; let go and it eases back.
                    // (Update 238, #116/#117: a drag up / down tilts it over its top or under its bottom; let go and it
                    // stays a while, then turns back slowly — InspectMotion.release.)
                    .pointerInput(piece.kind) {
                        // (0.6.18: how fast your finger went as you let go — a flick keeps it turning, slowing to a stop.)
                        val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                        // (Update 319, Toni: "touching the case doesn't open it — it's realised after some time": a finger
                        // that moved a few pixels made the touch a drag, and the tap was lost. A short touch that hardly
                        // moved counts as the tap.)
                        var downAt = androidx.compose.ui.geometry.Offset.Zero
                        var moved = 0f
                        var downTime = 0L
                        detectDragGestures(
                            onDragStart = { at -> tracker.resetTracking(); downAt = at; moved = 0f; downTime = android.os.SystemClock.uptimeMillis() },
                            onDragEnd = {
                                if (moved < 28.dp.toPx() && android.os.SystemClock.uptimeMillis() - downTime < 400L) {
                                    motion.release(scope)
                                    if (!motion.pinchedJustNow()) inspectTap(piece, motion, scope, itemPlace, bookPlace, downAt, size.width.toFloat(), size.height.toFloat())
                                } else {
                                    val v = tracker.calculateVelocity()
                                    motion.fling(scope, v.x * 0.42f * motion.yawSign(), v.y * 0.42f)
                                }
                            },
                            onDragCancel = { motion.release(scope) }
                        ) { change, drag ->
                            change.consume()
                            moved += drag.getDistance()
                            tracker.addPosition(change.uptimeMillis, change.position)
                            if (!motion.closing) {
                                if (drag.x != 0f) motion.nudge(drag.x * 0.42f * motion.yawSign())
                                if (drag.y != 0f) motion.nudgePitch(drag.y * 0.42f)
                            }
                        }
                    }
            ) {
                InspectShadow(motion)
                when (piece.kind) {
                    InspectKind.BOX -> InspectCase(piece, aspect, motion, yawOf, openOf, caseItem, itemInCase)
                    InspectKind.SLAB -> InspectSlab(piece, yawOf, pitchOf)
                    InspectKind.DISC -> InspectDisc(piece, yawOf, pitchOf, sheen = motion.rollHome)
                    // (Update 200: no MODEL any more — InspectModel's pre-rendered pictures are retired.)
                }
            }
            // Update 189: what was in the case, out in the middle (CaseInside places where it lay).
            val content = piece.content
            if (content != null && piece.kind == InspectKind.BOX) InspectContent(piece, content, motion, left - win[0], top - win[1], w, h, aspect, scope)
            // Update 189: how to open it, said once it's out.
            if (hint && piece.kind == InspectKind.BOX && piece.content != null) OpenHint(
                motion, left - win[0], top + h - win[1], w,
                // (Update 260: a PSP game's is a UMD, not a cartridge.)
                when (piece.content?.kind) { InspectKind.DISC -> "disc"; else -> if (piece.content?.game?.platform?.let { MediaShell.of(it) } == MediaShell.UMD) "UMD" else if (piece.content?.game?.platform in setOf("NDS", "3DS", "Switch", "PSVita")) "card" else "cartridge" },
                manual = bookPlace != null
            )
        }
    }
}

/**
 * Update 330: [g]'s case as the game window will show it (the case it's lifted out of the Cardboard box as), drawn unseen
 * where it stands, so its front, back and spine pictures are ready when it comes out — it flew out as a plain coloured
 * slab, then showed its whole box scan for a moment, while they loaded.
 */
@Composable
internal fun PrewarmInspectCase(g: Game, state: LauncherUiState, modifier: Modifier) {
    val k = g.stableKey
    val piece = remember(k, state.physicalMedia[k], state.artOverrides[k], state.art[k]) {
        runCatching { forcedPieceOf(g, state) }.getOrNull()?.also {
            if (it.kind == InspectKind.BOX && it.back == null && Features.printedBacks.state.value) it.back = printedBackFor(g, state, it.aspect)
        }
    } ?: return
    if (piece.kind != InspectKind.BOX) return
    val realScan = Features.originalCases.state.value && !LookStyles.caseForAll() && !androidOwnCase(g.platform) &&
        piece.front != null && piece.front == BoxTexture.front(piece.physical, g.platform)
    Box(modifier.graphicsLayer { alpha = 0.004f }) {
        Case3D(g, piece.front, piece.physical, 0f, piece.aspect, Modifier.fillMaxSize(), pitch = CASE_PITCH, realFront = realScan, back = piece.back, fill = 0.97f)
    }
}

/**
 * Update 238 (#117): the inspected case, tilted by [InspectMotion.pitch] on top of its own slight tilt. Its own
 * composable, so only it follows the tilt (Case3D takes its pitch as a plain value). Case3D (CaseDraw) culls each face
 * by its winding, so the front, spine, edge, top and back show correctly at any tilt from 0° to 176°; it has no bottom
 * face, so the tilt never goes under it (BOX_PITCH_MIN / MAX). (Update 240, #117: it has its bottom now — the whole way
 * round, −180° … 180°.)
 */
@Composable
private fun InspectCase(
    piece: InspectPiece, aspect: Float, motion: InspectMotion, yawOf: () -> Float, openOf: () -> Float,
    caseItem: CaseItem?, itemInCase: () -> Boolean
) {
    val tilt = motion.pitch.floatValue.coerceIn(BOX_PITCH_MIN, BOX_PITCH_MAX) +
        // (673b: tilted as it stood at home while it comes forward - read only for such a pull, so no other case recomposes.)
        (if (motion.fromPitch != 0f) motion.fromPitch * pullEase(motion.lift.floatValue) else 0f)
    // Update 311: InspectPiece.front has already selected the actual Box scan when
    // Original cases is on. Tell Case3D that it is a real, fully printed front,
    // just as the shelf's ScanCase does. Otherwise Case3D sees realFront=false
    // and can paste a second console template on top of it (N64 corner/logo).
    val realScan = Features.originalCases.state.value &&
        !LookStyles.caseForAll() &&
        !androidOwnCase(piece.game.platform) &&
        piece.front != null &&
        piece.front == BoxTexture.front(piece.physical, piece.game.platform)
    Case3D(
        piece.game, piece.front, piece.physical, 0f, aspect, Modifier.fillMaxSize(),
        pitch = CASE_PITCH + tilt,
        realFront = realScan,
        // (Update 162: Case3D's back face and its angle read while drawing.)
        back = piece.back, yawOf = yawOf, fill = INSPECT_CASE_FILL,
        // (Update 189: it opens.)
        openOf = openOf, inside = caseItem, showItemOf = itemInCase,
        onFront = { motion.artReady = true }
    )
}

/**
 * Update 189: the disc / cartridge out of its case: it rises from where it lay in the open case (or out of a box's top)
 * to the middle of the piece's side, big, and turns gently (a disc spins slowly); a tap puts it back and closes the case.
 */
@Composable
private fun InspectContent(
    piece: InspectPiece, content: InspectPiece, motion: InspectMotion, left: Float, top: Float, w: Float, h: Float, caseAspect: Float,
    scope: CoroutineScope
) {
    val density = LocalDensity.current
    val disc = content.kind == InspectKind.DISC
    val cAspect = if (disc) 1f else content.aspect.coerceIn(0.3f, 3f)
    // (Update 198: side by side with the case — the case on the left, this on the right, no longer over it.)
    val cw = minOf(w * 0.56f, h * 0.84f * cAspect)
    val ch = cw / cAspect
    val endCx = left + w * 0.72f
    val endCy = top + h / 2f
    // (Update 191: the real case — what kind of inside, and where in it — as Case3D draws it; what lies in it decides
    // disc or card, so the disc in the case is the disc that comes out.)
    val spec = remember(piece.game.stableKey, Features.caseRegion.state.value) { CaseCatalog.forGame(piece.game) }
    val kind = CaseInside.kindFor(spec, piece.game.platform, disc)
    // Where it lay: in the open book (the lid left of the hinge, the tray right of it), as Case3D draws it.
    val fw = w * 0.97f; val fh = h * 0.97f
    val k = 1f / 1.92f
    val w2 = fw * k; val h2 = fh * k
    val r = CaseInside.itemRect(kind, caseAspect, cAspect, spec)
    // (Xbox One / Series: in the lid, left of the hinge; its picture runs from the lid's outer edge to the hinge.)
    val onLid = spec?.mediaLeft == true
    val startCx = if (kind == CaseInside.Kind.BOX) left + w / 2f
        else if (onLid) left + w / 2f - w2 + ((r[0] + r[2]) / 2f) * w2
        else left + w / 2f + ((r[0] + r[2]) / 2f) * w2
    // (Update 191: a box's cartridge comes up out of its risen tray.)
    val startCy = if (kind == CaseInside.Kind.BOX) top - h * 0.1f else top + h / 2f - h2 / 2f + ((r[1] + r[3]) / 2f) * h2
    val startW = if (kind == CaseInside.Kind.BOX) cw * 0.5f else (r[2] - r[0]) * w2
    val s0 = (startW / cw).coerceIn(0.1f, 1f)
    val outNow by remember(motion) { androidx.compose.runtime.derivedStateOf { motion.out.floatValue > 0.001f } }
    // (Its slow turn only while it's out.)
    // (Update 504: a clock that stands still while you handle it and carries on from the same place — the infinite
    // transition it was kept running under your fingers. Runs only while the piece is out.)
    if (outNow) LaunchedEffect(motion) {
        var last = -1L
        while (true) {
            val now = withFrameNanos { it }
            if (last > 0L && !motion.idlePaused.value) {
                val dt = ((now - last) / 1_000_000f).coerceAtMost(50f)
                motion.contentPhase.floatValue = (motion.contentPhase.floatValue + dt / 12_000f) % 1f
            }
            last = now
        }
    }
    val spin: androidx.compose.runtime.State<Float>? = if (outNow) motion.contentPhase else null
    // A gentle tilt to and fro (a disc shows its edge and, turned by hand, its data side), plus your own turn.
    val yawOf: () -> Float = { (if (disc) 22f else 16f) * sin(2f * PI.toFloat() * (spin?.value ?: 0f) * 2f) + motion.contentTurn.floatValue }
    Box(
        Modifier
            .offset { IntOffset((endCx - cw / 2f).roundToInt(), (endCy - ch / 2f).roundToInt()) }
            .size(with(density) { cw.toDp() }, with(density) { ch.toDp() })
            .graphicsLayer {
                val o = motion.out.floatValue
                alpha = if (o <= 0.001f) 0f else (o * 5f).coerceAtMost(1f) * motion.fade.floatValue
                val e = o
                val sc = s0 + (1f - s0) * e
                scaleX = sc; scaleY = sc
                // A little lift on its way (up and out of the case).
                val lift = sin(PI.toFloat() * e) * h * 0.08f
                translationX = (startCx - endCx) * (1f - e)
                translationY = (startCy - endCy) * (1f - e) - lift
                if (disc) rotationZ = 360f * (spin?.value ?: 0f)
            }
            // (Batch 523: its own pinch zoom / pan, draw-time only - the same rule as the case's layer.)
            .graphicsLayer {
                val z = motion.contentZoom.floatValue
                if (z != 1f || motion.contentPanX.floatValue != 0f || motion.contentPanY.floatValue != 0f) {
                    scaleX = z; scaleY = z
                    translationX = motion.contentPanX.floatValue; translationY = motion.contentPanY.floatValue
                }
            }
            // (Update 200: only while it's out. Unseen in the case it stood over the case's right half and took the taps
            // meant for the case — a finger on the case didn't open it.)
            .then(if (!outNow) Modifier else Modifier
                .pointerInput(Unit) {
                    // (Update 505: hands on what came out — its slow turn and the settle-back pause, as on the case (504); the
                    // wait starts when the last finger lifts. Initial pass: before the tap / drag below, which stay as they were.)
                    // (Batch 523: two fingers zoom / pan it - consumed here, so the turn and tap below stop, as on the case.)
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                        motion.touchDown()
                        var pinched = false
                        do {
                            val ev = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            val down = ev.changes.count { it.pressed }
                            motion.fingers = down
                            if (down >= 2) {
                                pinched = true
                                motion.lastPinchAt = android.os.SystemClock.uptimeMillis()
                                val dz = ev.calculateZoom()
                                val dp = ev.calculatePan()
                                val z = motion.contentZoom.floatValue
                                motion.pinchContent(dz, dp.x * z, dp.y * z, size.width.toFloat(), size.height.toFloat())
                                ev.changes.forEach { if (it.positionChanged()) it.consume() }
                            }
                        } while (ev.changes.any { it.pressed })
                        motion.touchUp(scope)
                        if (pinched) {
                            motion.releaseContent(scope)
                            if (QaTrace.on) android.util.Log.e("VoltcapQA", "inspect content pinch zoom=${"%.2f".format(motion.contentZoom.floatValue)} " +
                                "pan=${motion.contentPanX.floatValue.roundToInt()},${motion.contentPanY.floatValue.roundToInt()} size=${size.width}x${size.height}")
                        }
                    }
                }
                .pointerInput(Unit) {
                    // (Update 200: a tap lays it back in the open case; a tap on the case then shuts it.)
                    detectTapGestures(onTap = { if (motion.out.floatValue > 0.5f && !motion.pinchedJustNow()) motion.putBack(scope) })
                }
                // A drag turns it round (a disc: over to its data side); up / down tilts it over (update 324); let go and it
                // comes back.
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { motion.releaseContent(scope) },
                        onDragCancel = { motion.releaseContent(scope) }
                    ) { change, drag ->
                        change.consume()
                        if (motion.out.floatValue > 0.5f) {
                            if (drag.x != 0f) motion.nudgeContent(drag.x * 0.5f)
                            if (drag.y != 0f) motion.nudgeContentPitch(drag.y * 0.5f)
                        }
                    }
                })
    ) {
        val pitchOf: () -> Float = { motion.contentPitch.floatValue }
        if (disc) InspectDisc(content, yawOf, pitchOf) else InspectSlab(content, yawOf, pitchOf)
    }
}

/**
 * Update 189: "Tap the case to open it", under the case for a few seconds once it's out. Update 200: then, the first time
 * it's opened, "Tap the disc to take it out" (cartridge / card) for a few seconds.
 */
@Composable
private fun OpenHint(motion: InspectMotion, left: Float, bottom: Float, w: Float, what: String, manual: Boolean = false) {
    val density = LocalDensity.current
    val shown = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    var second by androidx.compose.runtime.remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        snapshotFlow { motion.lift.floatValue >= 0.999f }.first { it }
        shown.animateTo(1f, tween(300))
        // (Until it's opened or for a few seconds.)
        kotlinx.coroutines.withTimeoutOrNull(3_500) { snapshotFlow { motion.lid.floatValue > 0.05f }.first { it } }
        shown.animateTo(0f, tween(300))
        snapshotFlow { motion.lid.floatValue >= 0.99f && motion.out.floatValue < 0.01f }.first { it }
        second = true
        shown.animateTo(1f, tween(300))
        kotlinx.coroutines.withTimeoutOrNull(3_500) { snapshotFlow { motion.out.floatValue > 0.05f || motion.lid.floatValue < 0.9f }.first { it } }
        shown.animateTo(0f, tween(400))
    }
    val screenWpx = with(density) { androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp.roundToPx() }
    Box(
        Modifier
            .offset { IntOffset(left.roundToInt(), (bottom + with(density) { 6.dp.toPx() }).roundToInt()) }
            .size(with(density) { w.toDp() }, 28.dp)
            .graphicsLayer {
                alpha = shown.value * (1f - motion.out.floatValue) * (if (second) 1f else (1f - motion.lid.floatValue))
                // (Update 201: faded without a layer of its own, which would cut it to the case's width.)
                compositingStrategy = CompositingStrategy.ModulateAlpha
            },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Text(
            // (Update 202: with a manual in the lid, how to read it too.)
            if (second && manual) "Tap the $what to take it out · the manual to read it"
            else if (second) "Tap the $what (or click a stick) to take it out" else "Tap the case (or click a stick) to open it",
            color = Color.White, fontSize = 12.sp, maxLines = 1,
            // Update 201: as wide as it needs, centred under the case — it was cut to the case's width, so under a narrow
            // case "Tap the cartridge (or click a stick) to take it out" lost its end ("… to").
            // (Update 467, popup gate: with large text, under a case near the screen's edge, it ran 12 px off the left
            // edge — "an the case …"; it now slides back inside the screen, still as close to centred as it can be.)
            modifier = Modifier.layout { m, c ->
                val p = m.measure(c.copy(minWidth = 0, maxWidth = androidx.compose.ui.unit.Constraints.Infinity))
                val centred = (c.maxWidth - p.width) / 2
                val edge = 4.dp.roundToPx()
                val absL = left.roundToInt() + centred
                val shift = if (absL < edge) edge - absL else if (absL + p.width > screenWpx - edge) (screenWpx - edge) - (absL + p.width) else 0
                layout(c.maxWidth, p.height) { p.place(centred + shift, 0) }
            }
                .background(Color.Black.copy(alpha = 0.55f), androidx.compose.foundation.shape.RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** Its soft shadow on the floor under it, there once it's out. */
@Composable
private fun BoxScope.InspectShadow(motion: InspectMotion) {
    Spacer(
        Modifier.matchParentSize().drawWithCache {
            val r = size.width * 0.56f
            val c = Offset(size.width / 2f, size.height * 1.03f)
            val brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent), center = c, radius = r)
            onDrawBehind {
                val k = motion.lift.floatValue * motion.fade.floatValue
                if (k > 0.02f) scale(1f, 0.16f, pivot = c) { drawCircle(brush, radius = r, center = c, alpha = k) }
            }
        }
    )
}

/** The piece as the card draws it, standing still (no idle hop or spin: it's turned here). */
@Composable
private fun PieceFace(p: InspectPiece, modifier: Modifier) {
    CompositionLocalProvider(LocalStillPart provides true) {
        val pick = p.pick
        val real = p.realScan
        if (real != null) RealMediaPicture(real, p.kind == InspectKind.DISC, modifier)
        else if (pick != null) {
            val own = isCustomPiece(pick.platform)
            val tpl = if (own) null else MediaTemplates.of(pick.platform)
            // A disc that the card shows in its case: here the disc alone.
            if (tpl?.disc != null && discCaseOn(tpl, pick.platform)) TemplateMedia(
                MediaTpl(null, null, tpl.disc, null), labelScan = if (p.labelIsScan) p.label else null,
                cover = if (p.labelIsScan) null else p.label, modifier = modifier, smallDisc = p.smallDisc
            )
            else PhysicalMedia(pick.shell, p.label, modifier, platform = pick.platform, labelIsScan = p.labelIsScan, caseCover = p.cover, title = p.game.name)
        }
    }
}

/**
 * Turned by [yawOf]: the face squeezed as it turns and shaded, moved as a slab of [depth] would. (Update 238, #117: and
 * tilted by [pitchOf] — drawn through [pieceMatrix] instead of the layer's own scale, which can't tilt.)
 */
private fun Modifier.slabFace(yawOf: () -> Float, depth: Float, pitchOf: () -> Float = { 0f }): Modifier =
    this.graphicsLayer {
        val pose = PiecePose(yawOf(), pitchOf())
        val d = depth * maxOf(size.width, size.height)
        // The front is in front of the middle, the back behind it. (Moved as a layer, so its offscreen picture — the
        // face's own size — never cuts it.)
        val z = if (pose.facing >= 0f) d / 2f else -d / 2f
        translationX = z * pose.sy
        translationY = z * pose.cy * pose.sp
        compositingStrategy = CompositingStrategy.Offscreen
    }.drawWithCache {
        val m = androidx.compose.ui.graphics.Matrix()
        // (Update 294: the face drawn flat into its own picture, and only that squeezed / tilted — its text drawn at a new
        // scale every frame filled Android 13's text cache until the Thor stopped answering.)
        val flat = obtainGraphicsLayer()
        flat.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
        onDrawWithContent {
            flat.record { this@onDrawWithContent.drawContent() }
            // (Squeezed and tilted round its middle: a round face stays inside its own box at any angle.)
            PiecePose(yawOf(), pitchOf()).matrix(m, center, 0f)
            withTransform({ transform(m) }) { drawLayer(flat) }
        }
    }

/**
 * Update 238 (#117): a piece turned [yaw]° round its upright, then tilted [pitch]° round the screen's level (positive:
 * its top comes towards you) — the same order as Case3D's CaseDraw, seen straight on (no perspective, as the cartridges
 * and discs always were). A point (x, y) of its face at depth z (towards you) lands at
 * (x·cos yaw + z·sin yaw, y·cos pitch − x·sin yaw·sin pitch + z·cos yaw·sin pitch), and faces you by cos yaw·cos pitch.
 * At pitch 0 it's exactly the old turn (squeezed by cos yaw, moved by z·sin yaw).
 */
private class PiecePose(yaw: Float, pitch: Float) {
    val cy: Float; val sy: Float; val cp: Float; val sp: Float
    init {
        val ty = Math.toRadians(yaw.toDouble()); val tp = Math.toRadians(pitch.toDouble())
        cy = cos(ty).toFloat(); sy = sin(ty).toFloat(); cp = cos(tp).toFloat(); sp = sin(tp).toFloat()
    }
    /** How much the front faces you (−1 its back, full on). */
    val facing: Float get() = cy * cp
    /** How much of its thickness shows (0 face on … 1 edge on); at pitch 0 it's |sin yaw|. */
    val spread: Float get() = kotlin.math.sqrt((1f - facing * facing).coerceAtLeast(0f))
    /** Sets [m] to draw its face (laid out round [pivot]) at depth [z]. */
    fun matrix(m: androidx.compose.ui.graphics.Matrix, pivot: Offset, z: Float) {
        // (Never quite 0 wide / tall: a face squeezed to nothing drops out — the slices of its sides go with it.)
        val a = if (abs(cy) < 0.01f) (if (cy < 0f) -0.01f else 0.01f) else cy
        val dd = if (abs(cp) < 0.01f) (if (cp < 0f) -0.01f else 0.01f) else cp
        val c = -sy * sp
        m.reset()
        val v = m.values
        v[0] = a; v[1] = c; v[4] = 0f; v[5] = dd
        v[12] = pivot.x - a * pivot.x + z * sy
        v[13] = pivot.y - c * pivot.x - dd * pivot.y + z * cy * sp
    }
}

/**
 * A cartridge / card turning (update 189: a real solid piece). Its face is recorded once and drawn again, darkened,
 * slice after slice through its thickness — so its sides have its own outline and its own colour (a green shell's
 * edge is green, a notched cartridge's edge follows the notch) — then the face in front; from behind, its outline
 * filled with its shell's colour (taken from the picture itself), never the label mirrored. It used to be the face
 * squeezed beside a grey strip that floated apart from it.
 */
@Composable
internal fun InspectSlab(p: InspectPiece, yawOf: () -> Float, pitchOf: () -> Float = { 0f }) {
    val holder = remember { arrayOfNulls<androidx.compose.ui.graphics.layer.GraphicsLayer>(1) }
    // Update 195: a library shell's own back (seam, screws, contacts), shown when it's turned round.
    // (Update 200: its researched back; plain — no maker's markings — on another console's shell, or as set.)
    val backStyle = Features.cartBackStyle.state.value
    // (Update 462b: a photo-made piece turned as the real photo is — its sides and back in its photo's plastic, PhotoShells.)
    val photoV = PhotoShells.version.intValue
    val photoTone: Int? = remember(p.pick?.platform, photoV) {
        p.pick?.platform?.takeIf { it.startsWith(SHELL_PREFIX) }?.let { pp ->
            CartShells.split(pp).first?.takeIf { it.pack == null }?.let { ch -> ch.shell?.let { sh -> PhotoShells.sideTone(sh, CartShells.colourOf(sh, ch.colourKey)) } }
        }
    }
    val labelsV = com.shelf.launcher.data.LabelIds.version.intValue
    val shellBack = remember(p.pick?.platform, p.realScan, backStyle, photoTone, labelsV) {
        // Update 204: the game's own cartridge photo turned round shows its console's real shell's researched back (it
        // was a plain silhouette, so the new backs never showed for the many games with a photo).
        if (p.pick == null && p.realScan != null) ownShellOf(p.game.platform, p.game.stableKey)?.let { sh ->
            // (Update 207: in the photo's own plastic colour when it's been read.)
            val own = ownShellColour(sh, p.game.platform, p.game.stableKey) // (Update 210: its edition's plastic)
            // (Update 228, #36: keyed by the colour — one "photo" key for every photo's back in the cache.)
            val colour = PhotoTones.of(p.realScan)?.let { t -> t.copy(alpha = 1f).toArgb().let { c -> ShellColour("photo:$c", own.name, c, own.opacity) } } ?: own
            runCatching { CartShells.back(sh, colour, 640, backStyle == Features.CartBackStyle.NEUTRAL, boardType = boardTypeOf(p.game)).asImageBitmap() }.getOrNull()
        }
        else p.pick?.platform?.takeIf { it.startsWith(SHELL_PREFIX) }?.let { pp ->
            val (ch, console) = CartShells.split(pp)
            // (Update 306: on another console's shell, that game's console named where the maker's name is — backFor.)
            ch?.shell?.let { sh ->
                val own = CartShells.colourOf(sh, ch.colourKey)
                val colour = photoTone?.let { t -> ShellColour("photo:$t", own.name, t, own.opacity) } ?: own
                runCatching { CartShells.backFor(sh, colour, 640, console, backStyle, boardTypeOf(p.game)).asImageBitmap() }.getOrNull()
            }
        }
    }
    // Update 228 (#36): a custom piece's own plastic from what was picked (CustomPieceTones) wins over the pixel read
    // below — that read failed while the pack picture was still loading (or on a clear shell's faint edge) and was never
    // tried again, so a custom cartridge turned grey here.
    // (Update 240, #92: a library shell's researched bottom — its insertion edge, connector opening and board — drawn
    // on its bottom plane when it's tilted to show it; shells without researched data keep the plain edge.)
    // (Update 275, Toni: the connector end in real 3D — the opening, its walls, the board, its contacts, ribs and plates
    // (CartUnderside.kt) — for a drawn shell, and for a cartridge photo / template on its console's real shell's numbers
    // (stretched to its own shape; no bottom face of its own drawn — its outline isn't the shell's). Shells without
    // researched data keep the plain edge.)
    // (Update 276, Toni: your pack's cartridges too — each pack shape gets the connector end of the real cartridge it's
    // drawn after, fitted to the shell in the picture (CartUndersides.packFit); the optical-system pack's made-up shells
    // a plain Mega Drive-style edge connector (opticalFit). PS Vita / HuCard shapes: flat contacts, plain.)
    val packConsole = p.pick?.platform?.takeIf { it.startsWith(CUSTOM_CART) }?.removePrefix(CUSTOM_CART)
    val packOptical = packConsole?.let { discShellFor(it) } != null
    val packLookNow = packConsole?.takeIf { !packOptical }?.let { CustomCarts.lookFor(it) }
    val packClear = Features.cartClear.state.value &&
        Features.modelFinish.state.value.let { it == ModelFinish.CLEAR || it == ModelFinish.OFF }
    val under = remember(p.pick?.platform, p.realScan, p.game.platform, packOptical, packLookNow, packClear) {
        runCatching {
            val pp = p.pick?.platform
            fun packPlan(fit: CartUndersides.PackFit?, clear: Boolean): UnderPlan? = fit?.let { f ->
                CartShells.of(f.shellId)?.let { sh -> CartUndersides.geo(sh)?.let { g -> UnderPlan(sh, g, if (clear) 0.82f else 1f, full = false, frame = f.frame) } }
            }
            if (pp != null && pp.startsWith(SHELL_PREFIX)) {
                val ch = CartShells.split(pp).first
                if (ch?.pack != null) packPlan(CartUndersides.packFit(ch.pack), ch.clear)
                else ch?.shell?.let { sh -> CartUndersides.geo(sh)?.let { g -> UnderPlan(sh, g, CartShells.colourOf(sh, ch.colourKey).opacity, full = true) } }
            } else if (pp != null && pp.startsWith(CUSTOM_CART)) {
                if (packOptical) packPlan(CartUndersides.opticalFit, false)
                else packLookNow?.let { packPlan(CartUndersides.packFit(it), packClear) }
            } else if (pp == null || (!isCustomPiece(pp) && pp == p.game.platform)) {
                ownShellOf(p.game.platform, p.game.stableKey)?.let { sh ->
                    // (Only when the picture is close to the real shell's shape — else the opening wouldn't sit on it.)
                    if (abs(p.aspect - sh.aspect) / sh.aspect > 0.15f) null
                    else CartUndersides.geo(sh)?.let { g -> UnderPlan(sh, g, 1f, full = false) }
                }
            } else null
        }.getOrNull()
    }
    val customPlatform = p.pick?.platform?.takeIf { isCustomPiece(it) }
    val saved = if (customPlatform != null) rememberCustomPieceTone(customPlatform) else null
    // (Update 241, #45: your pack's cartridge turned round shows its back with its console's logo moulded in —
    // CustomCartBacks — cut to the cartridge's own outline; it was a plain plate.)
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val customBack = remember(customPlatform, saved, backStyle) {
        // (Update 306: a pack shape modelled on a real cartridge shows that cartridge's researched back, in the pack's
        // plastic, with this game's console named on it — CustomCarts.authenticForPick; a pack shape picked in Cartridge
        // shell… too, which had a plain plate.)
        customPlatform?.let { cp -> CustomCarts.authenticForPick(cp) }?.let { (real, console) ->
            val clear = if (customPlatform.startsWith(SHELL_PREFIX)) CartShells.split(customPlatform).first?.clear == true else packClear
            CustomCarts.authenticBack(real, (saved ?: p.tone), clear, console, backStyle, 640)?.asImageBitmap()
        } ?: customPlatform?.removePrefix(CUSTOM_CART)?.takeIf { customPlatform.startsWith(CUSTOM_CART) && CustomCartBacks.applies(it) }?.let { console ->
            runCatching { CustomCartBacks.backImage(ctx, console, (saved ?: p.tone).copy(alpha = 1f).toArgb(), CustomCarts.aspectFor(console)) }.getOrNull()
        }
    }
    // Update 468 (owner, Update 466 review: the GBC pak's 90° edge a flat opaque grey strip, the clear plastic not clear):
    // the measured shell this piece is (its drawn shell, or the console's real shell under its photo) — for its rounded
    // edges, the seam between its halves and its side grips, and, in clear plastic, the board and its parts inside.
    val sideSpec = remember(p.pick?.platform, p.realScan, p.game.platform, p.game.stableKey, labelsV) { SlabSide.of(p) }
    // (779 prototype, CartProto - tests only, null in the app: the pak's back steps in below its grip.)
    val protoModels = CartProto.models.value
    val protoStep = remember(p, protoModels) { if (protoModels.isEmpty()) null else SlabSide.shellOf(p)?.first?.let { CartProto.geom(it) } }
    val sideBits = remember(sideSpec) { SlabSideBits() }
    var shell by androidx.compose.runtime.remember(p) { androidx.compose.runtime.mutableStateOf<Color?>(null) }
    // (Update 257, #35: a PSP game's UMD — not a cartridge shell picked for it — shows its data side from behind.)
    val isUmd = p.pick?.platform?.startsWith(SHELL_PREFIX) != true && customPlatform == null &&
        MediaShell.of(p.game.platform) == MediaShell.UMD
    // (Its frame in a UMD's own white-grey plastic: the colour read off the front is the label's art, often dark.)
    val umdTone = (saved ?: PhotoTones.of(p.realScan) ?: Color(0xFFE2E4E7)).copy(alpha = 1f)
    val umdBack = remember(isUmd, umdTone) {
        if (isUmd) runCatching { UmdBack.picture(umdTone.toArgbInt()).asImageBitmap() }.getOrNull() else null
    }
    // Its shell colour. Update 285 (the Thor's ANR while inspecting, 0.6.21: the main thread waited on the render thread
    // in GraphicsLayer.toImageBitmap → HardwareRenderer.createHardwareBitmap for over 5 s): no longer read back from the
    // drawn face. It comes from what the face is drawn from — a library shell's own colour, else the template / pack
    // picture's edge read off the main thread (its file, not the screen); a photo's tone comes from PhotoTones.
    val ctxTone = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(p, photoTone) {
        val pp = p.pick?.platform
        shell = when {
            pp == null -> null
            pp.startsWith(SHELL_PREFIX) && photoTone != null -> Color(photoTone)
            pp.startsWith(SHELL_PREFIX) -> CartShells.split(pp).first?.let { ch -> ch.shell?.let { sh -> Color(CartShells.colourOf(sh, ch.colourKey).argb) } }
            isCustomPiece(pp) -> null
            else -> MediaTemplates.of(pp)?.cart?.res?.let { res ->
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    runCatching {
                        val o = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4; inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888 }
                        android.graphics.BitmapFactory.decodeResource(ctxTone.resources, res, o)?.let { b -> sampleShell(b).also { b.recycle() } }
                    }.getOrNull()
                }
            }
        }
    }
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val face = obtainGraphicsLayer()
            // (Update 294: drawn flat into its own picture first, then turned / tilted — Android 13's text cache.)
            face.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
            holder[0] = face
            val edge = obtainGraphicsLayer()
            // (Update 205: the sides are the outline in the plastic's colour, in a layer of their own.)
            edge.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
            val lit = obtainGraphicsLayer()
            val back = obtainGraphicsLayer()
            // Update 201: the back is drawn in a layer of its own. Its tone (SrcIn), sheen and shade (SrcAtop) blend with
            // what's already drawn under them — without its own layer that was the game window's whole surface, so each
            // of them filled the piece's whole box: a grey / see-through plate stood over the back of every cartridge
            // (the N64's most of all, its round top inside a square), wider than the cartridge and with its outline
            // showing through. Now they only touch the back itself.
            back.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
            // Update 201: the face's outline made solid (its alpha ×4, the faintest edge pixels dropped) for a back
            // without a drawn one — a clear shell's face is see-through, so its tone was too, and the label (in the
            // slices behind it) showed through mirrored.
            val solid = obtainGraphicsLayer()
            solid.colorFilter = ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix(floatArrayOf(
                1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 4f, -SIDE_CUT.toFloat() // (Update 325: SIDE_CUT)
            )))
            val sheen = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent, Color.Black.copy(alpha = 0.18f)))
            val mx = androidx.compose.ui.graphics.Matrix()
            // (Update 468: the clear pak's wall — the outline less its inside — its seam slice, its grips, its board.)
            val ring = obtainGraphicsLayer().also { it.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen }
            val cut = obtainGraphicsLayer().also { it.blendMode = BlendMode.DstOut }
            val grips = obtainGraphicsLayer().also { it.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen }
            val boardEdge = obtainGraphicsLayer()
            val partsEdge = obtainGraphicsLayer()
            val seam = obtainGraphicsLayer().also { it.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen }
            // (779 prototype only: the lit copy for the rounded edges' and the ledge's highlights.)
            val rim = obtainGraphicsLayer().also { it.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen }
            onDrawWithContent {
                face.record { this@onDrawWithContent.drawContent() }
                // Update 238 (#117): turned and tilted (PiecePose) — over its top and under its bottom the same slices
                // through its thickness make its top / bottom edge (the shell's outline in its plastic colour, a
                // connector edge included), and tilted past upright the back shows the right way up for that angle.
                // [c] says which side faces you, [sn] how much of its thickness shows (both as before at no tilt).
                val pose = PiecePose(yawOf(), pitchOf())
                val c = pose.facing
                val sn = pose.spread
                val w = size.width
                val h = size.height
                val depth = p.depth * maxOf(w, h)
                fun at(z: Float, block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
                    pose.matrix(mx, center, z)
                    withTransform({ transform(mx) }) { block() }
                }
                // (779 prototype: a stepped pak. Behind the thin part's back plane [thinZ] the slices are only the grip's rows - down
                // to [bandY] - and the back is on two planes. Null (always, in the app): an even slab, as before.)
                val stepG = protoStep
                val bandY = stepG?.let { g -> val pw0 = minOf(w, h * p.aspect); val ph0 = pw0 / p.aspect; (h - ph0) / 2f + g.fullTo * ph0 }
                val thinZ = stepG?.let { depth / 2f - it.thin * depth }
                fun band(z: Float, block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit): androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit =
                    if (bandY == null || thinZ == null || z >= thinZ - 0.01f) block
                    else ({ clipRect(-w, -h, 2f * w, bandY) { block() } })
                // The sides: the face's outline, darker, lit a little as they face you. Update 205: in the shell's plastic
                // colour — copies of the whole face showed its label in stripes along the side as it turned.
                val sideTone = (saved ?: shell ?: PhotoTones.of(p.realScan) ?: p.tone).copy(alpha = 1f)
                solid.record { drawLayer(face) }
                // (779 prototype: a stepped pak's sides lit as moulded plastic under a neutral key light - production keeps its own.)
                edge.colorFilter = if (stepG != null) SlabLight.of(0.56f + 0.3f * abs(sn)) else SlabLight.of(0.42f + 0.22f * abs(sn))
                edge.record {
                    drawLayer(solid)
                    drawRect(sideTone, blendMode = BlendMode.SrcIn)
                    drawRect(sheen, blendMode = BlendMode.SrcAtop)
                }
                // (Update 458, D175: up to 72 — a big GBA cartridge side-on wanted ~80, so 48 left them ~2 px apart.)
                val n = kotlin.math.ceil(depth * abs(sn) / 1.2f).toInt().coerceIn(0, 72)
                val ss = sideSpec
                if (n > 0 && ss == null) {
                    // Far to near.
                    for (k in 0..n) {
                        val f = k.toFloat() / n
                        val z = if (c >= 0f) -depth / 2f + depth * f else depth / 2f - depth * f
                        at(z, band(z) { drawLayer(edge) })
                    }
                } else if (n > 0 && ss != null) {
                    // Update 468: the measured shell — see SlabSide.
                    val aspect = p.aspect
                    val pw = minOf(w, h * aspect); val ph = pw / aspect
                    val ppm = pw / ss.shell.w // px per mm across the face
                    val zpm = depth / ss.t // px per mm through its thickness (779: the prototype's full thickness where it has one)
                    val piece = androidx.compose.ui.geometry.Rect((w - pw) / 2f, (h - ph) / 2f, (w + pw) / 2f, (h + ph) / 2f)
                    fun atIn(z: Float, insetPx: Float, block: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) {
                        if (insetPx <= 0.05f) { at(z, block); return }
                        pose.matrix(mx, center, z)
                        withTransform({ transform(mx); scale(1f - 2f * insetPx / pw, 1f - 2f * insetPx / ph, center) }) { block() }
                    }
                    val seamZ = depth / 2f - ss.frontHalf * zpm
                    if (ss.grips) grips.record {
                        // (Its grips: grooves across the front half's sides, 3–14 mm from the top — the GBC Game Pak side photos.)
                        // (Each groove at least ~2.5 px wide as the turn draws it: edge-on, a slice is the face's outline
                        // squeezed to ~1 %, so a groove 0.9 mm in from the edge was a hair and read as a comb of dots.)
                        val gw = (2.5f / abs(pose.cy).coerceAtLeast(0.01f)).coerceIn(0.9f * ppm, pw * 0.45f)
                        for (i in 0 until SlabSide.GRIP_LINES) {
                            val y = piece.top + (SlabSide.GRIP_TOP + i * SlabSide.GRIP_PITCH) * ppm
                            drawRect(Color.Black.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(piece.left, y), androidx.compose.ui.geometry.Size(gw, 0.45f * ppm))
                            drawRect(Color.Black.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(piece.right - gw, y), androidx.compose.ui.geometry.Size(gw, 0.45f * ppm))
                        }
                    }
                    val clear = ss.clear
                    if (clear) {
                        // The wall: the outline less its inside (1.2 mm walls), in the clear plastic.
                        // (At least ~2.5 px as the turn draws it: edge-on a slice is its outline squeezed to ~1 %, and a
                        // 1.2 mm wall there was a hair per slice — the side read as a comb and then vanished. Turned that far,
                        // the wall you look through is the whole side, so the slices fill out to it.)
                        val wall = maxOf(SlabSide.WALL * ppm, 2.5f / abs(pose.cy).coerceAtLeast(0.01f)).coerceAtMost(minOf(pw, ph) / 2f)
                        cut.record { drawLayer(solid) }
                        ring.record {
                            drawLayer(edge)
                            withTransform({ scale(1f - 2f * wall / pw, 1f - 2f * wall / ph, center) }) { drawLayer(cut) }
                        }
                        // What's inside, far to near: the board (1 mm, lying on the back half) and the parts on its label side.
                        val bits = sideBits.at(ss, piece, ppm)
                        if (bits != null) {
                            boardEdge.record { drawImage(bits.board, dstOffset = bits.at, dstSize = bits.size); drawRect(Color(0xFF1C5A3C), blendMode = BlendMode.SrcIn) }
                            partsEdge.record { drawImage(bits.parts, dstOffset = bits.at, dstSize = bits.size); drawRect(Color(0xFF232326), blendMode = BlendMode.SrcIn) }
                            // (779 prototype: the board lies on the back - the thin part's, where the pak steps in.)
                            val zb0 = (thinZ ?: -depth / 2f) + SlabSide.BOARD_FROM_BACK * zpm
                            val zb1 = zb0 + SlabSide.BOARD_T * zpm
                            val zp1 = zb1 + SlabSide.PARTS_T * zpm
                            val nb = kotlin.math.ceil((zb1 - zb0) * abs(sn) / 1.2f).toInt().coerceIn(1, 8)
                            val np = kotlin.math.ceil((zp1 - zb1) * abs(sn) / 1.2f).toInt().coerceIn(1, 10)
                            val ops = ArrayList<Pair<Float, androidx.compose.ui.graphics.layer.GraphicsLayer>>()
                            for (k in 0..nb) ops += (zb0 + (zb1 - zb0) * k / nb) to boardEdge
                            for (k in 1..np) ops += (zb1 + (zp1 - zb1) * k / np) to partsEdge
                            if (c >= 0f) ops.sortBy { it.first } else ops.sortByDescending { it.first }
                            for ((z, l) in ops) at(z) { drawLayer(l) }
                        }
                        // The clear walls over it, as one sheet of plastic (slices overlapping don't add up to opaque).
                        val cv = drawContext.canvas
                        cv.saveLayer(androidx.compose.ui.geometry.Rect(-w, -h, 2f * w, 2f * h), androidx.compose.ui.graphics.Paint().apply { alpha = SlabSide.CLEAR_SIDE_ALPHA })
                    }
                    val layer = if (clear) ring else edge
                    // The seam where the two halves meet (5.8 mm from the front: the side photos) — its own darker copy
                    // (a layer's light is read when the frame is drawn, so the wall's own can't be changed for one slice).
                    // (Update 492, owner's Inspect video: drawn in its place among the slices, far to near — drawn after all of
                    // them, its darkened copy of the whole outline lay over the nearer slices: a dark band down the side.)
                    seam.record { drawLayer(layer); drawRect(Color.Black, alpha = 0.6f, blendMode = BlendMode.SrcAtop) }
                    // (779 prototype: the edges' and the ledge's light - the outline brightened, read where the plastic turns to the light.)
                    if (stepG != null) rim.record { drawLayer(layer); drawRect(Color.White, alpha = 0.28f, blendMode = BlendMode.SrcAtop) }
                    val ledgeH = 0.45f * ppm
                    // (779: the order - far to near, the seam in its place - is slabSliceOrder, tested on its own.)
                    for (k in slabSliceOrder(c, depth, n, seamZ)) {
                        if (k == SLAB_SEAM) { at(seamZ) { drawLayer(seam) }; continue }
                        val f = k.toFloat() / n
                        val z = if (c >= 0f) -depth / 2f + depth * f else depth / 2f - depth * f
                        // (Rounded edges: the slices within 0.5 mm of a face drawn a little smaller — a 0.5 mm radius.)
                        val d = (depth / 2f - abs(z)) / zpm
                        val r = SlabSide.EDGE_R
                        val inset = if (d < r) (r - kotlin.math.sqrt((r * r - (r - d) * (r - d)).coerceAtLeast(0f))) * ppm else 0f
                        // (779 prototype: the rounded edge's slices catch the light; behind the step, the ledge's lip does.)
                        val lip = stepG != null && d < r * 0.8f
                        atIn(z, inset, band(z) { drawLayer(if (lip) rim else layer) })
                        if (stepG != null && bandY != null && thinZ != null && z < thinZ - 0.01f)
                            atIn(z, inset) { clipRect(-w, bandY - ledgeH, 2f * w, bandY) { drawLayer(rim) } }
                        if (ss.grips && z >= seamZ) atIn(z, inset, band(z) { drawLayer(grips) })
                    }
                    if (clear) drawContext.canvas.restore()
                }
                // (Update 275: the bottom face round the openings — a drawn shell's own.)
                val uv = under?.let { u -> CartUndersides.View(u.shell, w, h, depth, pose.cy, pose.sy, pose.cp, pose.sp, stretch = !u.full, frame = u.frame,
                    zScale = stepG?.thin ?: 1f) }
                val plasticArgb = sideTone.toArgb()
                if (under != null && uv != null && under.full) CartUndersides.drawRim(this, under.geo, uv, plasticArgb, under.opacity)
                // Update 458 (D175, Thor: a striped, coloured 1–2 px column down a GBA cartridge's side at 90°): the face is
                // never drawn narrower than 1 % (PiecePose.matrix), so edge-on its label was squeezed into a line of stripes on
                // the side. It fades out over the last few degrees now (edgeOnFade); the sides' slices fill that place.
                val faceA = edgeOnFade(c)
                lit.alpha = faceA
                back.alpha = faceA
                if (c >= 0f) {
                    lit.colorFilter = SlabLight.of(1f - 0.4f * abs(sn))
                    lit.record { drawLayer(face) }
                    at(depth / 2f) { drawLayer(lit) }
                } else {
                    // (Update 201: opaque — a clear shell's sampled colour is see-through.)
                    val tone = (saved ?: shell ?: PhotoTones.of(p.realScan) ?: p.tone).copy(alpha = 1f)
                    back.record {
                        val cb = customBack
                        val sb = shellBack
                        if (cb != null) {
                            drawLayer(solid)
                            drawImage(cb, dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()), blendMode = BlendMode.SrcIn)
                        } else if (sb != null && p.pick == null && p.realScan != null) {
                            // (Update 207: a cartridge photo's back over the whole piece, cut to the photo's own outline —
                            // it was the drawn shell's back at the drawn shell's shape, another cartridge from behind.)
                            drawLayer(solid)
                            drawImage(sb, dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()), blendMode = BlendMode.SrcIn)
                        } else if (sb != null) {
                            // (Update 195: the shell's drawn back, fitted as its front is.)
                            val a = sb.width.toFloat() / sb.height.coerceAtLeast(1)
                            val bw = minOf(size.width, size.height * a); val bh = bw / a
                            drawImage(sb, dstOffset = androidx.compose.ui.unit.IntOffset(((size.width - bw) / 2f).toInt(), ((size.height - bh) / 2f).toInt()),
                                dstSize = androidx.compose.ui.unit.IntSize(bw.toInt(), bh.toInt()))
                        } else if (umdBack != null) {
                            // (Update 257, #35: a UMD's data side seen through its clear back — UmdBack.kt.)
                            drawLayer(solid)
                            drawImage(umdBack, dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()), blendMode = BlendMode.SrcIn)
                        } else {
                            drawLayer(solid)
                            drawRect(tone, blendMode = BlendMode.SrcIn)
                        }
                        drawRect(sheen, blendMode = BlendMode.SrcAtop)
                        drawRect(Color.Black, alpha = 0.4f * abs(sn), blendMode = BlendMode.SrcAtop)
                    }
                    if (bandY != null && thinZ != null) {
                        at(-depth / 2f) { clipRect(-w, -h, 2f * w, bandY) { drawLayer(back) } }
                        at(thinZ) { clipRect(-w, bandY, 2f * w, 2f * h) { drawLayer(back) } }
                    } else at(-depth / 2f) { drawLayer(back) }
                }
                // (Update 275: what's seen through the openings, over the faces — clipped to each opening.)
                // (Update 296, Toni: "floating objects round some cartridges" — seen on Astérix & Obélix XXL's GBA
                // cartridge from behind: the real GBA's corner notches sit at the real shell's foot, and on your pack's
                // GBA shape (narrower at the bottom) or a photo, that's past the piece's own edge, so their dark inner
                // walls hung in the air beside the plug. Now everything seen through the openings is cut to the piece's
                // own outline through its thickness (its slices' silhouettes): nothing can show outside the cartridge.)
                if (under != null && uv != null) {
                    val cv = drawContext.canvas
                    val room = androidx.compose.ui.geometry.Rect(-w, -h, 2f * w, 2f * h)
                    cv.saveLayer(room, androidx.compose.ui.graphics.Paint())
                    CartUndersides.drawInside(this, under.geo, uv, plasticArgb, under.opacity)
                    cv.saveLayer(room, androidx.compose.ui.graphics.Paint().apply { blendMode = BlendMode.DstIn })
                    val mn = n.coerceAtLeast(1)
                    for (k in 0..mn) (-depth / 2f + depth * k / mn).let { z -> at(z, band(z) { drawLayer(solid) }) }
                    cv.restore()
                    cv.restore()
                }
            }
        }
    ) { PieceFace(p, Modifier.fillMaxSize()) }
}

/** [slabSliceOrder]'s mark for the seam. */
internal const val SLAB_SEAM = -1

/**
 * Update 492 (owner's Inspect video), made its own function in 779: the measured pak's slices 0..[n] in drawing order with the
 * seam ([SLAB_SEAM]) in its place - far to near, so the seam lands right before the first slice nearer than [seamZ], whichever
 * way the pak faces ([c] >= 0: its front towards you); never after them all (its dark copy lay over the nearer slices). Pure.
 */
internal fun slabSliceOrder(c: Float, depth: Float, n: Int, seamZ: Float): IntArray {
    val out = IntArray(n + 2); var i = 0; var done = false
    for (k in 0..n) {
        val z = if (c >= 0f) -depth / 2f + depth * k / n else depth / 2f - depth * k / n
        if (!done && (if (c >= 0f) z > seamZ else z < seamZ)) { done = true; out[i++] = SLAB_SEAM }
        out[i++] = k
    }
    if (!done) out[i] = SLAB_SEAM
    return out
}

/** Update 468: the clear Game Boy pak's board parts for [g] — its ROM header's cartridge type (GbBoard); null: unknown. */
internal fun boardTypeOf(g: Game): Int? = com.shelf.launcher.data.LabelIds.of(g.name)?.cartType

/**
 * Update 468 (owner, Update 466 review: "show real thickness and rounded shell edges… correct the transparent plastic side,
 * with the internal board visible"): the Game Boy family's pak as measured from the photos of the real one —
 * https://commons.wikimedia.org/wiki/File:Nintendo_Game_Boy_Color_Game_Pak_Right_Side.jpg , …Left_Side.jpg , …Top.jpg
 * (Mitch Mastroni, CC BY-SA 4.0): 7.7–7.8 mm thick; the front half 5.8 mm, the back half 2.0 mm, the seam between them a fine
 * dark line; eight grip grooves across the front half's sides 4–13 mm from the top; corners rounded ~0.5 mm. The clear pak
 * (https://commons.wikimedia.org/wiki/File:Nintendo-Game-Boy-Color-Cartridge.jpg , Evan-Amos, public domain): pale clear
 * walls you see the green board through, the board lying on the back half (PokemonSilverBoard.jpg: chips on the label
 * side). Measured for the Game Boy, black Color and clear Color paks (one mould); the GBA and the special paks are not.
 */
internal class SlabSide(
    val shell: CartShell, val clear: Boolean, val boardType: Int?, val grips: Boolean,
    /** 779: the thickness the slices span (mm) and the seam's distance from the front (mm) - the prototype's where it has them. */
    val t: Float = shell.t, val frontHalf: Float = FRONT_HALF
) {
    companion object {
        const val FRONT_HALF = 5.8f
        const val GRIP_TOP = 4f; const val GRIP_PITCH = 1.3f; const val GRIP_LINES = 8
        const val WALL = 1.2f
        const val BOARD_FROM_BACK = 1.2f; const val BOARD_T = 1f; const val PARTS_T = 1.5f
        const val EDGE_R = 0.5f
        const val CLEAR_SIDE_ALPHA = 0.5f
        private val MEASURED = setOf("gb", "gbc", "gbc_dual")

        fun of(p: InspectPiece): SlabSide? = runCatching {
            val (sh, colour) = shellOf(p) ?: return@runCatching null
            // (779 prototype - tests only: a model with its step on gets the measured-shell side too, with its own numbers.)
            val proto = CartProto.step(sh)
            if (sh.id !in MEASURED && proto == null) return@runCatching null
            val clear = colour.opacity < 0.85f && CartBacks.of(sh.id)?.board != null
            SlabSide(sh, clear, if (clear) boardTypeOf(p.game) else null, grips = sh.id in MEASURED,
                t = proto?.fullT ?: sh.t, frontHalf = proto?.seamFromFront ?: FRONT_HALF)
        }.getOrNull()

        /** The drawn shell an Inspect piece is (a picked shell, or the shell of the game's own photo of that shape) and its colour. */
        fun shellOf(p: InspectPiece): Pair<CartShell, ShellColour>? = runCatching {
            val pp = p.pick?.platform
            when {
                pp != null && pp.startsWith(SHELL_PREFIX) -> {
                    val ch = CartShells.split(pp).first ?: return@runCatching null
                    if (ch.pack != null) return@runCatching null
                    val sh = ch.shell ?: return@runCatching null
                    sh to CartShells.colourOf(sh, ch.colourKey)
                }
                pp == null && p.realScan != null -> {
                    val sh = ownShellOf(p.game.platform, p.game.stableKey) ?: return@runCatching null
                    // (Only a photo of that very shape — as the connector end, `under`.)
                    if (abs(p.aspect - sh.aspect) / sh.aspect > 0.15f) return@runCatching null
                    sh to ownShellColour(sh, p.game.platform, p.game.stableKey)
                }
                else -> null
            }
        }.getOrNull()
    }
}

/** Update 468: the clear pak's board pictures at the size it's drawn (GbBoard), made once per size. */
internal class SlabSideBits {
    class Bits(val board: androidx.compose.ui.graphics.ImageBitmap, val parts: androidx.compose.ui.graphics.ImageBitmap, val at: androidx.compose.ui.unit.IntOffset, val size: androidx.compose.ui.unit.IntSize)
    private var key = ""
    private var made: Bits? = null
    fun at(ss: SlabSide, piece: androidx.compose.ui.geometry.Rect, ppm: Float): Bits? {
        val m = CartBacks.of(ss.shell.id)?.board ?: return null
        // (The back's millimetres are seen from behind: from the front the board sits mirrored across the shell.)
        val x = ss.shell.w - m[0] - m[2]
        val at = androidx.compose.ui.unit.IntOffset((piece.left + x * ppm).roundToInt(), (piece.top + m[1] * ppm).roundToInt())
        val size = androidx.compose.ui.unit.IntSize((m[2] * ppm).roundToInt().coerceAtLeast(4), (m[3] * ppm).roundToInt().coerceAtLeast(4))
        val k = "${ss.boardType}|$at|$size"
        if (k != key) {
            key = k
            made = runCatching {
                Bits(GbBoard.chipSide(ss.boardType, size.width, size.height).asImageBitmap(), GbBoard.partsOnly(ss.boardType, size.width, size.height).asImageBitmap(), at, size)
            }.getOrNull()
        }
        return made
    }
}

/** Update 275: what InspectSlab draws of a piece's connector end (CartUnderside.kt). */
private class UnderPlan(
    val shell: CartShell, val geo: CartUndersides.Geo, val opacity: Float, val full: Boolean,
    /** Update 276: where the shell sits in a pack picture (CartUndersides.View's frame). */
    val frame: FloatArray? = null
)

/** Update 189: the shell's colour in a cartridge / card picture — the first solid pixel in from its left edge, half-way down. */
private fun sampleShell(b: android.graphics.Bitmap): Color? {
    val y = b.height / 2
    for (x in 0 until (b.width / 3)) {
        val px = b.getPixel(x, y)
        if ((px ushr 24) > 200) {
            // A few pixels further in (past the outline).
            val inX = (x + b.width / 40).coerceAtMost(b.width - 1)
            return Color(b.getPixel(inX, y))
        }
    }
    return null
}

/** Update 189: a brightness filter in 20 steps (made once each). */
private object SlabLight {
    private val cache = arrayOfNulls<ColorFilter>(21)
    fun of(l: Float): ColorFilter? {
        val i = (l.coerceIn(0f, 1f) * 20f).roundToInt()
        if (i >= 20) return null
        cache[i]?.let { return it }
        val k = i / 20f
        return ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToScale(k, k, k, 1f) }).also { cache[i] = it }
    }
}

/** A disc turning: its label, a thin edge, its data side. */
@Composable
private fun InspectDisc(p: InspectPiece, yawOf: () -> Float, pitchOf: () -> Float = { 0f }, sheen: Boolean = false) {
    // (Update 162 (review): both sides stay composed and the one facing you is picked while drawing — swapping them in
    // composition dropped the label's picture each time it turned over, and recomposed mid-turn.)
    // (Update 189: a mini disc at its real 8 cm against 12 cm.)
    val k = if (p.smallDisc) 80f / 120f else 1f
    // Update 189: its real format, for its data side (DiscUnderside.kt): from the console at once, from the image after.
    val format by produceKeyed(DiscFormats.quick(p.game.platform), p.game.stableKey, p.game.stableKey) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching { DiscFormats.of(p.game) }.getOrDefault(value) }
    }
    // Update 288: the edge is the disc's own outline — its label face recorded (below) and drawn again, darker, slice
    // after slice through its thickness, as the cartridges' sides are (InspectSlab). It was a grey ring / strip drawn
    // at a set size (98 % of the box), so on a disc whose picture is a little smaller (most photos) a grey band stood
    // out round its rim whenever it was turned or tilted ("a small grey layer on the edges"); now the edge is exactly
    // the disc's own rim, in the rim's own colour, and nothing reaches past it.
    // ([0] the label side, [1] the data side — the edge follows the side facing you: from behind, the label's own
    // outline showed its colour round the smaller data side.)
    val faceLayer = remember { arrayOfNulls<androidx.compose.ui.graphics.layer.GraphicsLayer>(2) }
    // (Read by the edge so it's drawn again once the face has been recorded the first time.)
    val faceReady = remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        Spacer(
            Modifier.matchParentSize().drawWithCache {
                val mx = androidx.compose.ui.graphics.Matrix()
                val edge = obtainGraphicsLayer()
                onDrawBehind {
                    val pose = PiecePose(yawOf(), pitchOf())
                    val face = faceLayer[if (pose.facing >= 0f) 0 else 1]
                    if (!faceReady.value || face == null) return@onDrawBehind
                    val sn = pose.spread
                    val d = maxOf(p.depth * k * maxOf(size.width, size.height), 2f)
                    val n = kotlin.math.ceil(d * sn / 1.2f).toInt().coerceIn(0, 24)
                    if (n == 0) return@onDrawBehind
                    edge.colorFilter = SlabLight.of(0.42f + 0.22f * sn)
                    edge.record(size = androidx.compose.ui.unit.IntSize(size.width.roundToInt(), size.height.roundToInt())) {
                        // (The data side is a little smaller than the box: in its middle, as it's laid out.)
                        translate((size.width - face.size.width) / 2f, (size.height - face.size.height) / 2f) { drawLayer(face) }
                    }
                    // Far to near (the face itself is drawn over the nearest).
                    val c = pose.facing
                    for (i in 0..n) {
                        val f = i.toFloat() / n
                        val z = if (c >= 0f) -d / 2f + d * f else d / 2f - d * f
                        pose.matrix(mx, center, z)
                        withTransform({ transform(mx) }) { drawLayer(edge) }
                    }
                }
            }
        )
        // (Update 238, #117: label or data side by which one faces you, tilted too — cos yaw · cos pitch, PiecePose.)
        Box(
            Modifier.matchParentSize().slabFace(yawOf, p.depth * k, pitchOf).drawWithContent {
                drawContent()
                val dark = 0.35f * PiecePose(yawOf(), pitchOf()).spread
                if (dark > 0.01f) drawRect(Color.Black, alpha = dark, blendMode = BlendMode.SrcAtop)
            },
            contentAlignment = Alignment.Center
        ) {
            PieceFace(p, Modifier.fillMaxSize().graphicsLayer { alpha = if (PiecePose(yawOf(), pitchOf()).facing >= 0f) 1f else 0f }
                // (673b, D326: Disc station's lifted disc keeps the station's light sheen - it lost it as it left the tray and got
                // it back as it landed. Over the label only, turning and squeezing with it; not in the edge's slices.)
                .then(if (sheen) Modifier.discSheen(if (p.smallDisc) 80f / 120f else 1f) else Modifier)
                // (Update 288: recorded, unturned, for the edge's slices behind it.)
                .drawWithCache {
                    val l = obtainGraphicsLayer()
                    // (Update 294: flat into its own picture — the edge's slices draw it at a new angle every frame.)
                    l.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
                    faceLayer[0] = l
                    onDrawWithContent {
                        l.record { this@onDrawWithContent.drawContent() }
                        drawLayer(l)
                        if (!faceReady.value) faceReady.value = true
                    }
                })
            DiscDataSide(format, yawOf, Modifier.fillMaxSize(k * 0.98f).graphicsLayer { alpha = if (PiecePose(yawOf(), pitchOf()).facing >= 0f) 0f else 1f }
                .drawWithCache {
                    val l = obtainGraphicsLayer()
                    l.compositingStrategy = androidx.compose.ui.graphics.layer.CompositingStrategy.Offscreen
                    faceLayer[1] = l
                    onDrawWithContent {
                        l.record { this@onDrawWithContent.drawContent() }
                        drawLayer(l)
                    }
                })
        }
    }
}

/**
 * A disc's data side (update 189: as its real format looks — DiscUnderside.kt — the light and the rainbow moving as it
 * turns). Drawn into the face's own layer so the hole goes through.
 */
@Composable
private fun DiscDataSide(format: DiscFormat, yawOf: () -> Float, modifier: Modifier) {
    Spacer(
        modifier.drawBehind {
            val r = minOf(size.width, size.height) / 2f
            drawDiscUnderside(Offset(size.width / 2f, size.height / 2f), r, format, yawOf())
        }
    )
}

/*
 * (Update 200: InspectModel and its helpers — the 3D shape library's pre-rendered pictures, every 20° round, crossfaded —
 * are gone with the MODEL kind: they turned like a slide show. The drawn pieces turn smoothly as SLABs.)
 */


/** Update 498: the most a piece is zoomed in Inspect. */
internal const val INSPECT_ZOOM_MAX = 3f
/** Update 504: how long zoom, pan and pose take to settle back after a touch (owner: 300–400 ms, eased). */
internal const val INSPECT_IDLE_RETURN_MS = 360

/**
 * Update 498: one pinch step — zoom kept in 1..[INSPECT_ZOOM_MAX], the pan kept so the zoomed piece still covers its own place
 * (at zoom 1 there is nothing to pan: it snaps back to the middle).
 */
internal fun inspectPinchStep(zoom: Float, panX: Float, panY: Float, dz: Float, dx: Float, dy: Float, w: Float, h: Float): Triple<Float, Float, Float> {
    val z = (zoom * (if (dz.isFinite() && dz > 0f) dz else 1f)).coerceIn(1f, INSPECT_ZOOM_MAX)
    val mx = (z - 1f) * w / 2f
    val my = (z - 1f) * h / 2f
    return Triple(z, (panX + dx).coerceIn(-mx, mx), (panY + dy).coerceIn(-my, my))
}
