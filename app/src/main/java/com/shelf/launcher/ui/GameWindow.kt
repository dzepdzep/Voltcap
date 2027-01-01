package com.shelf.launcher.ui

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import kotlinx.coroutines.flow.first
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Layers
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.legibleOn
import com.shelf.launcher.LauncherUiState
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription

/*
 * Update 113: the game window on every layout (it was the Channel grid's only). A or a tap on the game you're on opens
 * it — always on the main screen, growing out of the game you picked — with the game's picture (its preview video
 * once found), name and console, and three buttons: back, Details (turns the window over to the game's details, with
 * "Full details" for the big window) and Play. Each layout has its own look of it (below, [lookFor]).
 * Settings › Home › "Game window" off: A / a tap starts the game straight away.
 */

/** The game window, open while [game] is set. */
internal object GamePopup {
    var game by mutableStateOf<Game?>(null)
    /** Update 413 (D108): A pressed while the window flies back asks for it to open again once it is gone. */
    var reopenRequested = false
    /** The game to open again (set when the closing window finishes with [reopenRequested]). */
    var reopenGame by mutableStateOf<Game?>(null)
    /** 871 (D808): the closing window has turned away - its game's own place on the home can turn back in under it, not once it is gone. */
    var turnedAway by mutableStateOf(false)
    /** v0.6.66: the open window's own close (its flight back), for a B the home screen gets while the window flies out. */
    var requestClose: (() -> Unit)? = null

    /** The window finished closing: with a pending A, hand the same game back to be opened again. */
    fun closed(g: Game) {
        val again = reopenRequested
        if (QaTrace.on) android.util.Log.e("VoltcapQA", "win closed reopen=$again")
        reopenRequested = false
        game = null
        if (again) reopenGame = g
    }

    /**
     * Update 453: the window on screen now (one token per opened window). An A / B that reaches a window AFTER [closed]
     * (its dialog still takes keys for a frame) used to set [reopenRequested] with nobody left to read it, so the NEXT close —
     * seconds later, even in another layout — opened the window again (rapid A B A B ended with it open on Live tiles /
     * Dashboard / Hero, RP Classic). Now such a late press acts at once, and a newly opened window starts with no stale request.
     */
    var current: Any? = null
    /** 675c (QA): when the window on screen now was first composed (uptime ms) - QaClip dumps its age ("popupAgeMs"). */
    @Volatile var openedAt = 0L
    fun opened(token: Any) { current = token; reopenRequested = false; openedAt = android.os.SystemClock.uptimeMillis() }
    /** A pressed on a closing (or just closed) window: open it again once it is gone. */
    fun askAgain(token: Any, g: Game) {
        if (game != null && current === token) reopenRequested = true
        else if (game == null) { if (reopenGame == null) reopenGame = g }
        // (a newer window is already up: this press already did its job)
    }
    /**
     * 678p (D333, KONKR traces k678c2 / k678tv): the closing window [token] reached its end with an A pending - it opens again
     * IN PLACE (the same dialog window) instead of closing and handing the game to a new window a frame later. Across that swap
     * the last B of a rapid A B A B reached no window at all (no window key, no home key in the trace) and the window stayed
     * open, ~1 round in 10 on the TV room and Record crate. True (and the request taken) when this window should open again.
     */
    fun takeReopenInPlace(token: Any): Boolean {
        val again = reopenRequested && game != null && current === token
        if (again) reopenRequested = false
        return again
    }
    /** B pressed on a closing (or just closed) window: take a pending open-again back. */
    fun cancelAgain(token: Any) {
        if (game != null && current === token) reopenRequested = false
        else if (game == null) reopenGame = null
    }
}

/**
 * Where the game you're on was last drawn (in its window), so the game window grows out of it. Plain fields (written
 * while laying out, read once when the window opens); [displayId] tells the main screen from the second one.
 */
internal object GameOrigin {
    /** Marked by the card the layout lifts for the game you're on (whichever game that is). */
    const val FOCUSED = "\u0000focused"
    var key: String? = null
    var rect: Rect? = null
    var displayId: Int = -1
    /** Update 294: when [rect] was last marked (uptime ms). */
    var markedAt = 0L
    /** 529s: the marked picture as last drawn (layouts that fly their object - [LocalPickupSnapshot]), else null. */
    var layer: androidx.compose.ui.graphics.layer.GraphicsLayer? = null
}

/** 529s: the home's picture of the game you're on keeps a copy of itself as drawn ([GameOrigin.layer]) - on in the
 *  layouts whose window flies that very picture (Storage boxes, Cube menu: PickupFlyer), off elsewhere. */
internal val LocalPickupSnapshot = androidx.compose.runtime.staticCompositionLocalOf { false }

/**
 * Update 113: the big logo for [g] (Edit Home's logo part, Hero carousel, Spotlight, the second screen's showcase):
 * your own pick, else SteamGridDB's (Features.bigLogoSgdb, looked up once per game), else — with that off, or without
 * a SteamGridDB key — the artwork's logo from whichever source.
 */
internal fun bigLogo(g: Game, state: LauncherUiState): String? {
    val k = g.stableKey
    state.artOverrides[k]?.logo?.let { return it }
    val any = state.art[k]?.logoUrl
    if (!Features.bigLogoSgdb.state.value || com.shelf.launcher.data.SgdbAuth.apiKey.isNullOrBlank()) return any
    if (any != null && any.contains("steamgriddb", ignoreCase = true)) return any
    return state.sgdbLogos[k]?.takeIf { it.isNotEmpty() }
}

/** Update 400: storage layouts whose picked case opens a plain window (no piece, no scene of their own): it grows out of the case ([GameWindow]'s cardFlight). */
/** Update 403: how visible the window's veil is for a given flight progress: exactly the flight's own progress (0 = piece still in its slot, 1 = landed), so the screen never dims ahead of the movement. */
internal fun flightVeil(lift: Float): Float = lift.coerceIn(0f, 1f)

/** Update 422: scenes that move in from a screen edge themselves (GameWindow doesn't grow them out of the game's card). */
internal val SELF_MOVING_SCENES = setOf(WinScene.CROSS_OPTIONS, WinScene.SIDE_DRAWER, WinScene.DOCK_FLYOUT, WinScene.DISC_PANEL)

/** Update 507: how much the home's own case is hidden while its case flies (all of it until it has landed back). Pure. */
internal fun caseHomeHidden(grow: Float): Float = if (grow > 0.001f) 1f else 0f


internal val PICKUP_CARD_LAYOUTS =setOf(HomeLayout.SHELF, HomeLayout.CONSOLES, HomeLayout.CARDS, HomeLayout.CRATE)

/** Marks [key]'s picture as the game you're on ([on]), so the game window can grow out of it. */
@Composable
internal fun Modifier.gameOrigin(key: String, on: Boolean): Modifier {
    // Update 294 (Toni: "closing a game window, whatever look you use goes back into its place, not somewhere on the
    // screen at random"): the game window flies back to the last picture that marked itself as the game you're on — and
    // a layout can draw the same game more than once: the Hub's cover flow draws its mirror on the floor (upside down,
    // under the real one), and a big spot and its row both draw the game you're on. Whichever was laid out last won, so
    // the piece flew back to its reflection or to the other copy. Now a mirror never marks, a copy that's off the
    // window or has no size doesn't either, and of two copies marked at the same moment the bigger one (the one you're
    // on) stays.
    if (!on || LocalArtMirror.current) return this
    val view = LocalView.current
    val snap = if (LocalPickupSnapshot.current) androidx.compose.ui.graphics.rememberGraphicsLayer() else null
    // (Update 325, Toni: "the Game Boy cartridges still have that ghost layer above and a bit on the left" — screenshots
    // of the game window's Inspect / Wobble: it was the game's own card on the home screen behind the window, still drawn
    // where the piece had come out of it, its edges showing past the piece. Only the 3D carousel hid it (MediaInspect);
    // every layout's card for the game you're on fades out now as its piece comes out, and back as it goes in.)
    // (Update 400: the focused-card marker (FocusedCard) fades out too: it is the card the piece / window comes out of.)
    return this.graphicsLayer { if (MediaInspect.key == key || (key == GameOrigin.FOCUSED && MediaInspect.key != null)) alpha = MediaInspect.pickupReveal.let { pr -> if (pr != null && pr.value > 0.001f) 0f else MediaInspect.cardAlpha(MediaInspect.amount.floatValue, MediaInspect.hold.value) }
        // (529s QA: what the home's copy drew while a trip ran - lined up with the flying copy's own lines, pickupfly.)
        if (QaTrace.on && MediaInspect.pickupReveal != null) QaTrace.event("pickuphome", "a=$alpha r=${MediaInspect.pickupReveal?.value}") }.onGloballyPositioned { c ->
        val r = c.boundsInWindow()
        if (r.width < 4f || r.height < 4f) return@onGloballyPositioned
        val win = c.findRootCoordinates().size
        if (r.right <= 0f || r.bottom <= 0f || r.left >= win.width || r.top >= win.height) return@onGloballyPositioned
        val now = android.os.SystemClock.uptimeMillis()
        val old = GameOrigin.rect
        if (GameOrigin.key == key && old != null && now - GameOrigin.markedAt < 120L && r != old &&
            r.width * r.height < old.width * old.height) return@onGloballyPositioned
        GameOrigin.key = key
        GameOrigin.rect = r
        GameOrigin.markedAt = now
        GameOrigin.displayId = runCatching { view.display?.displayId }.getOrNull() ?: -1
        GameOrigin.layer = snap
    }.then(if (snap == null) Modifier else Modifier.drawWithContent {
        // (529s: drawn through its copy, so the copy is always the picture as you saw it - PickupFlyer flies it.)
        snap.record { this@drawWithContent.drawContent() }
        drawLayer(snap)
    })
}

/** Update 119: what the game window can show where it has room (Home › Layout options › Game window). */
internal enum class WinPart(val label: String) {
    MEDIA("Its disc / cartridge"), DESCRIPTION("Description"), FACTS("Facts"), ACHIEVEMENTS("Achievements"), ICONS("Options, trophies & sync buttons")
}

/**
 * Update 125: where each part of the game window goes, per layout (Home › Layout options › Game window): on the
 * picture, by the game's name (the window's info place), under the buttons, or not at all.
 */
internal enum class WinSlot(val label: String) { PICTURE("On the picture"), INFO("By the name"), BOTTOM("Under the buttons"), OFF("Off") }

/** Update 125: the window's pages — the picture, the details, the game's options and its achievements, all in its style. */
internal enum class WinPage { MAIN, DETAILS, OPTIONS, TROPHIES }

/**
 * Update 213: the picked game's save sync for the window's parts (GamePopupStatus.kt): the small status line under the
 * buttons on every page.
 */
internal class WinStatus(
    val sync: GameSyncView,
    val onSync: () -> Unit,
    val onSyncSetUp: () -> Unit
)
internal val LocalWinStatus = androidx.compose.runtime.staticCompositionLocalOf<WinStatus?> { null }

/** Update 125: one of the game's options, shown on the window's own options page. */
internal class WinOption(val label: String, val sub: String? = null, val destructive: Boolean = false, val onClick: () -> Unit)

/**
 * Update 125: each layout's own placement of the window's parts, kept in Features.gameWindowPlan as
 * "LAYOUT.PART=SLOT" entries. A layout without its own keeps the old every-layout choice (Features.gameWindowShows):
 * shown parts in their usual place, the others off.
 */
internal object WinPlan {
    fun usual(part: WinPart): WinSlot = if (part == WinPart.MEDIA) WinSlot.PICTURE else WinSlot.INFO

    private fun parse(raw: String): Map<String, WinSlot> = raw.split(',').mapNotNull { e ->
        val k = e.substringBefore('=', "").trim(); val v = e.substringAfter('=', "").trim()
        WinSlot.values().firstOrNull { it.name == v }?.let { if (k.isNotEmpty()) k to it else null }
    }.toMap()

    /** [layout]'s placement of every part (read in composition: redraws when it changes). */
    fun of(layout: HomeLayout): Map<WinPart, WinSlot> {
        val saved = parse(Features.gameWindowPlan.state.value)
        val shows = Features.gameWindowShows.state.value
        return WinPart.values().associateWith { p -> saved["${layout.name}.${p.name}"] ?: if (p.name in shows) usual(p) else WinSlot.OFF }
    }

    fun set(layout: HomeLayout, part: WinPart, slot: WinSlot) {
        val m = parse(Features.gameWindowPlan.value).toMutableMap()
        m["${layout.name}.${part.name}"] = slot
        Features.gameWindowPlan.value = m.entries.joinToString(",") { "${it.key}=${it.value.name}" }
    }
}

/** Update 119: where the TV room's screen is (in the window), so the game window opens on the TV itself. */
internal object TvScreen {
    var rect: Rect? = null
    /** 682u: the room's foreground figure standing in front of the set's screen (tv_room_front.png), in px relative to the
     *  screen's top-left - the open window keeps its text and keys out of it (tvFrontKeepOut) and draws the figure in front. */
    var front: Rect? = null
    /** The display it's on (the TV room drawn on the second screen, with the games below, doesn't count). */
    var displayId: Int = -1
}

/** SHOWCASE (update 119, the Grid): the game's disc / cartridge on top in the middle, its name and story under it. */
private enum class Arrange { STACK, SPLIT, LIST, FULL, SHOWCASE }
private enum class Btn { PILL, ROUNDED, SQUARE, LCD, TEXT, TAB }

/** How one layout draws its game window. */
private class WinLook(
    val arrange: Arrange,
    val btn: Btn,
    val veil: Brush,
    /** The window's own panel (null: the parts float on the veil). */
    val panel: Brush?,
    val frame: Color?,
    val frameW: Dp,
    val corner: Dp,
    val mediaCorner: Dp,
    /** A frame round the picture (the TV's bezel, the handheld's screen edge…). */
    val mediaFrame: Color?,
    val mediaFrameW: Dp,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val btnFill: Brush,
    val btnInk: Color,
    val btnOnFill: Brush,
    val btnOnInk: Color,
    val btnBorder: Color?,
    val back: String,
    val details: String,
    val play: String,
    val mono: Boolean = false,
    val caps: Boolean = false,
    /** The details page's own paper (null: the panel's). */
    val paper: Color? = null,
    /** Update 330: faint vertical pinstripes over the panel (Pocket classic's paper), null: none. */
    val stripes: Color? = null,
    /**
     * Update 330: the layout's own colours ARE its look (Pocket classic's paper, the memory-card screen's grey): "The
     * game's colours" / "Theme colours" then only colour its accent (the lit button, the picture's frame), never the panel.
     */
    val keepsPalette: Boolean = false,
    /** Update 476 (D262): the panel has a header band drawn at a fixed share of its height (Storage's blue strip): a full
     *  page — taller than the window — takes the plain [paper] instead, or its header sits half on the band. */
    val bandedPanel: Boolean = false
)

private fun solid(c: Color): Brush = Brush.verticalGradient(listOf(c, c))

private fun mix(a: Color, b: Color, t: Float) = Color(a.red + (b.red - a.red) * t, a.green + (b.green - a.green) * t, a.blue + (b.blue - a.blue) * t, 1f)

/**
 * Update 119: the window in [tint]'s colours (the game's, from its cover, or the theme's) — the panel, the veil, the
 * buttons and the details page — keeping the layout's shapes, words and type. The windows were mostly white or grey.
 */
private fun WinLook.tinted(tint: Color): WinLook {
    if (keepsPalette) {
        // A colour that reads on the layout's own panel: the tint itself, a little deeper on a pale panel.
        val a = if (ink.luminance() < 0.4f) mix(tint, Color.Black, 0.18f) else mix(tint, Color.White, 0.25f)
        val onA = com.shelf.launcher.ui.theme.inkOnFill(a, Color(0xFF1C2026))
        return WinLook(
            arrange, btn, veil, panel, frame, frameW, corner, mediaCorner,
            mediaFrame = if (mediaFrame != null) a else null, mediaFrameW = mediaFrameW,
            ink = ink, muted = muted, accent = a, btnFill = btnFill, btnInk = btnInk, btnOnFill = solid(a), btnOnInk = onA,
            btnBorder = btnBorder, back = back, details = details, play = play, mono = mono, caps = caps, paper = paper,
            stripes = stripes, keepsPalette = true, bandedPanel = bandedPanel
        )
    }
    val deep = mix(tint, Color.Black, 0.55f)
    val rich = mix(tint, Color.Black, 0.25f)
    val glow = mix(tint, Color.White, 0.55f)
    return WinLook(
        arrange, btn,
        veil = Brush.verticalGradient(listOf(deep.copy(alpha = 0.78f), Color.Black.copy(alpha = 0.82f))),
        panel = if (panel != null) Brush.verticalGradient(listOf(rich, deep)) else null,
        frame = if (frame != null) glow.copy(alpha = 0.6f) else null, frameW = frameW, corner = corner, mediaCorner = mediaCorner,
        mediaFrame = if (mediaFrame != null) mix(tint, Color.Black, 0.75f) else null, mediaFrameW = mediaFrameW,
        ink = Color.White, muted = Color.White.copy(alpha = 0.74f), accent = glow,
        btnFill = solid(Color.White.copy(alpha = 0.13f)), btnInk = Color.White,
        btnOnFill = solid(glow), btnOnInk = deep,
        btnBorder = if (btnBorder != null) glow.copy(alpha = 0.45f) else null,
        back = back, details = details, play = play, mono = mono, caps = caps,
        paper = mix(tint, Color.Black, 0.7f)
    )
}

@Composable
private fun lookFor(layout: HomeLayout, resumed: Boolean): WinLook {
    val t = ShelfTheme.colors
    val acc = ShelfTheme.accent
    // Update 144: text on an accent fill is dark when the accent is light (Mono's white, pale accents), so
    // "The layout's own" colours don't put white words on a white button.
    val lightAcc = acc.luminance() > 0.5f
    val onAcc = if (lightAcc) Color(0xFF111111) else Color.White
    val playWord = if (resumed) "Continue" else "Play"
    return when (layout) {
        // The Channel grid: a rounded screen on a see-through white (or dark) veil, round-ended buttons.
        HomeLayout.CHAN -> {
            // (Update 329: the Dark version takes the dark window.)
            val light = chanLightLook()
            val ink = if (light) (if (chanPaletteNow() == Features.ChanPalette.PALE) Color(0xFF3B4450) else chanColors().ink) else Color.White
            WinLook(
                Arrange.STACK, Btn.PILL,
                veil = solid(if (light) Color(0xFFF6F8FB).copy(alpha = 0.82f) else Color(0xFF0E1116).copy(alpha = 0.86f)),
                panel = null, frame = null, frameW = 0.dp, corner = 22.dp, mediaCorner = 22.dp,
                mediaFrame = if (light) Color(0xFFB9C3D0) else Color(0xFF3A4350), mediaFrameW = 4.dp,
                ink = ink, muted = ink.copy(alpha = 0.7f), accent = acc,
                btnFill = if (light) Brush.verticalGradient(listOf(Color.White, Color(0xFFDCE2EA))) else Brush.verticalGradient(listOf(Color(0xFF323A46), Color(0xFF1C2129))),
                btnInk = ink,
                btnOnFill = if (light) Brush.verticalGradient(listOf(Color.White, Color(0xFFCFE3F7))) else Brush.verticalGradient(listOf(Color(0xFF3B5470), Color(0xFF22303F))),
                btnOnInk = ink, btnBorder = Color(0xFF8FB4D8),
                back = "Home", details = "Details", play = "Start",
                paper = if (light) Color.White else Color(0xFF1A1F27)
            )
        }
        // The Circuit board: an LCD panel, monospace, buttons as LCD keys.
        HomeLayout.CIRCUIT -> {
            val ink = if (Features.circuitColors.state.value == Features.CircuitColors.GREEN) Color(0xFF7CE0A0) else acc
            val lcd = when (Features.circuitColors.state.value) {
                Features.CircuitColors.THEME -> t.surface
                Features.CircuitColors.GREEN -> Color(0xFF0D1410)
                Features.CircuitColors.DARK -> Color(0xFF0E1013)
            }
            WinLook(
                Arrange.SPLIT, Btn.LCD,
                veil = solid(Color.Black.copy(alpha = 0.78f)),
                panel = solid(lcd), frame = ink, frameW = 2.dp, corner = 6.dp, mediaCorner = 4.dp,
                mediaFrame = ink.copy(alpha = 0.6f), mediaFrameW = 1.dp,
                ink = Color.White, muted = Color.White.copy(alpha = 0.65f), accent = ink,
                btnFill = solid(lcd), btnInk = Color.White.copy(alpha = 0.8f), btnOnFill = solid(ink.copy(alpha = 0.35f)), btnOnInk = Color.White,
                btnBorder = ink.copy(alpha = 0.7f),
                back = "BACK", details = "DETAILS", play = if (resumed) "CONTINUE" else "PLAY", mono = true, caps = true
            )
        }
        // Update 202: Green Core — a dark green machine panel with a thin lit frame, letter-spaced caps and square keys
        // that light up in the layout's colour (Settings › Home › Layout options › Accent colour).
        HomeLayout.GREENCORE -> {
            val gc = greenCoreAccent()
            WinLook(
                Arrange.SPLIT, Btn.SQUARE,
                veil = Brush.verticalGradient(listOf(gcTone(Color(0xE6020A05)), gcTone(Color(0xF0010402)))),
                panel = Brush.verticalGradient(listOf(gcTone(Color(0xFF0D1C12)), gcTone(Color(0xFF050D07)))), frame = gc.copy(alpha = 0.7f), frameW = 1.5.dp,
                corner = 3.dp, mediaCorner = 2.dp, mediaFrame = gc.copy(alpha = 0.4f), mediaFrameW = 1.dp,
                ink = gcTone(Color(0xFFE4FBE8)), muted = gcTone(Color(0xFF9FC7A8)), accent = gc,
                btnFill = solid(gcTone(Color(0xFF0F2416))), btnInk = gcTone(Color(0xFFCDEED4)),
                btnOnFill = Brush.horizontalGradient(listOf(gc.copy(alpha = 0.9f), gc.copy(alpha = 0.6f))), btnOnInk = gcTone(Color(0xFF02110A)),
                btnBorder = gc.copy(alpha = 0.5f),
                back = "BACK", details = "DETAILS", play = if (resumed) "RESUME" else "PLAY", caps = true,
                paper = gcTone(Color(0xFF07120B))
            )
        }
        // The Cross menu: no panel, a soft wave of colour, the choices as a list of words that glow.
        HomeLayout.CROSS -> WinLook(
            Arrange.LIST, Btn.TEXT,
            veil = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), acc.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.75f))),
            panel = null, frame = null, frameW = 0.dp, corner = 0.dp, mediaCorner = 4.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color.White, muted = Color.White.copy(alpha = 0.7f), accent = Color.White,
            btnFill = solid(Color.Transparent), btnInk = Color.White.copy(alpha = 0.6f), btnOnFill = solid(Color.Transparent), btnOnInk = Color.White, btnBorder = null,
            back = "Back", details = "Information", play = if (resumed) "Continue game" else "Start game"
        )
        // The side menu: the choices in a column on the left of the picture.
        HomeLayout.SIDE -> WinLook(
            Arrange.LIST, Btn.ROUNDED,
            veil = solid(Color.Black.copy(alpha = 0.7f)),
            panel = solid(t.surface.copy(alpha = 0.96f)), frame = t.surfaceRaised, frameW = 1.dp, corner = 18.dp, mediaCorner = 12.dp,
            mediaFrame = null, mediaFrameW = 0.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(t.surfaceRaised), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord
        )
        // Live tiles: flat, square, one solid colour.
        HomeLayout.LIVE -> WinLook(
            Arrange.SPLIT, Btn.SQUARE,
            veil = solid(Color.Black.copy(alpha = 0.75f)),
            panel = solid(acc), frame = null, frameW = 0.dp, corner = 0.dp, mediaCorner = 0.dp, mediaFrame = null, mediaFrameW = 0.dp,
            // (The accent is also drawn on the dark details paper, so on a light accent it's a mid grey that shows on both.)
            ink = onAcc, muted = onAcc.copy(alpha = 0.78f), accent = if (lightAcc) Color(0xFF6A6A6A) else Color.White,
            // Update 144: on a light accent the buttons are darker and the focused one is near-black with the
            // accent's words, so neither is white on white. (White words stay readable on the dark details paper.)
            // The unfocused ones are a solid mid grey there, not a see-through black: on the dark paper of the
            // Options / Achievements pages that would be as black as the focused row, and you couldn't see the selection.
            btnFill = solid(if (lightAcc) Color(0xFF5E5E5E) else Color.Black.copy(alpha = 0.22f)), btnInk = Color.White,
            btnOnFill = solid(if (lightAcc) Color(0xFF111111) else Color.White), btnOnInk = acc, btnBorder = null,
            back = "Back", details = "Details", play = if (resumed) "Continue" else "Play",
            paper = Color(0xFF1D1D1D)
        )
        // The dashboard: a dark card with flat accent buttons.
        HomeLayout.DASH -> WinLook(
            Arrange.SPLIT, Btn.SQUARE,
            veil = solid(Color.Black.copy(alpha = 0.72f)),
            panel = Brush.verticalGradient(listOf(t.surfaceRaised, t.surface)), frame = null, frameW = 0.dp, corner = 6.dp, mediaCorner = 4.dp,
            mediaFrame = null, mediaFrameW = 0.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(t.background.copy(alpha = 0.6f)), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord
        )
        // The grid: a rounded card — the game's disc / cartridge on top in the middle, then its name and story (update 119).
        HomeLayout.GRID -> WinLook(
            Arrange.SHOWCASE, Btn.ROUNDED,
            veil = solid(Color.Black.copy(alpha = 0.66f)),
            panel = solid(t.surface), frame = t.surfaceRaised, frameW = 1.dp, corner = 16.dp, mediaCorner = 10.dp,
            mediaFrame = null, mediaFrameW = 0.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(t.surfaceRaised), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord
        )
        // The shelf: the box pulled out on a wooden board, the choices as wooden labels.
        HomeLayout.SHELF -> WinLook(
            Arrange.SPLIT, Btn.TAB,
            veil = solid(Color(0xFF120B06).copy(alpha = 0.78f)),
            panel = Brush.verticalGradient(listOf(Color(0xFF7A5232), Color(0xFF54351F))), frame = Color(0xFF24150B), frameW = 2.dp, corner = 8.dp,
            mediaCorner = 3.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color(0xFFFFF3E2), muted = Color(0xFFFFE2BE).copy(alpha = 0.75f), accent = Color(0xFFFFD08A),
            btnFill = Brush.verticalGradient(listOf(Color(0xFFB98757), Color(0xFF9C6D43))), btnInk = Color(0xFF2A1A0E),
            btnOnFill = Brush.verticalGradient(listOf(Color(0xFFF2D3A6), Color(0xFFD9AE76))), btnOnInk = Color(0xFF2A1A0E), btnBorder = Color(0xFF24150B),
            back = "Put back", details = "Turn over", play = playWord,
            paper = Color(0xFF3A2516)
        )
        // Hero carousel: the picture fills the window, the name and big buttons over its foot.
        HomeLayout.HERO -> WinLook(
            Arrange.FULL, Btn.PILL,
            veil = solid(Color.Black.copy(alpha = 0.8f)),
            panel = solid(Color.Black), frame = null, frameW = 0.dp, corner = 14.dp, mediaCorner = 14.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color.White, muted = Color.White.copy(alpha = 0.75f), accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.16f)), btnInk = Color.White, btnOnFill = solid(Color.White), btnOnInk = Color(0xFF111111), btnBorder = null,
            back = "Back", details = "Details", play = "▶  $playWord",
            paper = Color(0xFF14161B)
        )
        // The TV room: the picture on a TV with a thick bezel, round buttons like a remote's.
        HomeLayout.TV -> WinLook(
            Arrange.STACK, Btn.PILL,
            veil = solid(Color(0xFF07080A).copy(alpha = 0.85f)),
            panel = null, frame = null, frameW = 0.dp, corner = 16.dp, mediaCorner = 10.dp,
            mediaFrame = Color(0xFF1B1C20), mediaFrameW = 14.dp,
            ink = Color.White, muted = Color.White.copy(alpha = 0.7f), accent = acc,
            btnFill = Brush.verticalGradient(listOf(Color(0xFF2E3036), Color(0xFF1A1B1F))), btnInk = Color.White,
            btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = Color(0xFF45474F),
            back = "Back", details = "Info", play = playWord
        )
        // Resume & discover and the hub: a glass card.
        HomeLayout.RESUME, HomeLayout.HUB -> WinLook(
            Arrange.STACK, Btn.ROUNDED,
            veil = solid(Color.Black.copy(alpha = 0.7f)),
            panel = Brush.verticalGradient(listOf(t.surfaceRaised.copy(alpha = 0.92f), t.surface.copy(alpha = 0.95f))), frame = Color.White.copy(alpha = 0.14f), frameW = 1.dp,
            corner = 18.dp, mediaCorner = 12.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.08f)), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = if (layout == HomeLayout.RESUME && resumed) "Resume" else playWord
        )
        // Spotlight and the icon bar: a light, rounded panel.
        HomeLayout.SPOT, HomeLayout.BAR -> WinLook(
            Arrange.STACK, Btn.PILL,
            veil = solid(Color.Black.copy(alpha = 0.62f)),
            panel = solid(Color(0xFFF2F3F5)), frame = null, frameW = 0.dp, corner = 20.dp, mediaCorner = 14.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color(0xFF1E2228), muted = Color(0xFF5E6672), accent = acc,
            btnFill = solid(Color(0xFFE1E4E9)), btnInk = Color(0xFF1E2228), btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord,
            paper = Color.White
        )
        // Update 330 (from PR #12): Pocket classic — the 2004 pocket menu's pale paper screen with faint pinstripes, sharp
        // grey borders, monospace capital labels, the picture and the lit button in the layout's own accent
        // (Layout options › Accent colour). The whole window pipeline (Play, details, achievements, options, saves, Inspect,
        // performance) is the shared one.
        HomeLayout.POCKET_CLASSIC -> {
            val pc = pocketAccent(PocketAccent.values().firstOrNull { it.name == Features.classicAccent.state.value } ?: PocketAccent.BLUE)
            val onPc = com.shelf.launcher.ui.theme.inkOnFill(pc, Color(0xFF24303B))
            WinLook(
                Arrange.SPLIT, Btn.LCD,
                veil = solid(Color(0xFF101823).copy(alpha = 0.79f)),
                panel = Brush.verticalGradient(listOf(Color(0xFFF7F8FA), Color(0xFFE8EBEF))),
                frame = Color(0xFF929AA5), frameW = 2.dp, corner = 3.dp, mediaCorner = 2.dp,
                mediaFrame = pc, mediaFrameW = 2.dp,
                ink = Color(0xFF303943), muted = Color(0xFF5B6674), accent = pc,
                btnFill = solid(Color(0xFFF7F8FA)), btnInk = Color(0xFF303943),
                btnOnFill = solid(pc), btnOnInk = onPc, btnBorder = Color(0xFF929AA5),
                back = "BACK", details = "GAME INFO", play = if (resumed) "CONTINUE" else "START",
                mono = true, caps = true, paper = Color(0xFFFFFFFF), stripes = Color(0xFFE3E7EC).copy(alpha = 0.55f),
                keepsPalette = true
            )
        }
        // Update 330: Memory card — the memory-card screen's own window: smoky grey-blue glass with a thin light edge, white
        // words with the browser's yellow for the lit button and the title's accent, plain text buttons.
        HomeLayout.MEMCARD -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = Brush.verticalGradient(listOf(Color(0xFF3A3D44).copy(alpha = 0.55f), Color(0xFF0E1014).copy(alpha = 0.82f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF5B6270).copy(alpha = 0.92f), Color(0xFF2A2F38).copy(alpha = 0.96f))),
            frame = Color.White.copy(alpha = 0.55f), frameW = 1.dp, corner = 8.dp, mediaCorner = 4.dp,
            mediaFrame = Color.White.copy(alpha = 0.35f), mediaFrameW = 1.dp,
            ink = Color.White, muted = Color(0xFFD4D8E0), accent = Color(0xFFF6DA4E),
            btnFill = solid(Color.White.copy(alpha = 0.10f)), btnInk = Color.White,
            btnOnFill = solid(Color(0xFFF6DA4E)), btnOnInk = Color(0xFF22252B), btnBorder = Color.White.copy(alpha = 0.3f),
            back = "Back", details = "Details", play = if (resumed) "Continue" else "Start",
            paper = Color(0xFF2A2F38), keepsPalette = true
        )
        // Update 330: Case flow — graphite glass under the case that came forward: the case beside the details, round-ended
        // buttons in your accent, a fine light edge.
        HomeLayout.CASEFLOW -> WinLook(
            Arrange.SPLIT, Btn.PILL,
            veil = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.86f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF2A2D35).copy(alpha = 0.94f), Color(0xFF14161B).copy(alpha = 0.97f))),
            frame = Color.White.copy(alpha = 0.18f), frameW = 1.dp, corner = 16.dp, mediaCorner = 6.dp,
            mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color.White, muted = Color(0xFFB9BEC9), accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.09f)), btnInk = Color.White, btnOnFill = solid(acc), btnOnInk = onAcc,
            btnBorder = Color.White.copy(alpha = 0.16f),
            back = "Back", details = "Details", play = playWord,
            paper = Color(0xFF16181D)
        )
        // Update 330: Cardboard box — a storage label: kraft paper, typewriter capitals, a red stamp for the lit button.
        HomeLayout.BOX -> WinLook(
            Arrange.SPLIT, Btn.SQUARE,
            veil = Brush.verticalGradient(listOf(Color(0xFF2A221A).copy(alpha = 0.6f), Color.Black.copy(alpha = 0.85f))),
            panel = Brush.verticalGradient(listOf(Color(0xFFE8D7B4), Color(0xFFD6C08F))),
            frame = Color(0xFF8A6A3C), frameW = 2.dp, corner = 3.dp, mediaCorner = 2.dp,
            mediaFrame = Color(0xFFF7F1E2), mediaFrameW = 4.dp,
            ink = Color(0xFF2B2117), muted = Color(0xFF5E4B33), accent = Color(0xFFB8322A),
            btnFill = solid(Color(0xFFF4EAD3)), btnInk = Color(0xFF2B2117),
            btnOnFill = solid(Color(0xFFB8322A)), btnOnInk = Color(0xFFFFF4E4), btnBorder = Color(0xFF8A6A3C),
            back = "BACK", details = "CONTENTS", play = if (resumed) "CONTINUE" else "PLAY",
            mono = true, caps = true, paper = Color(0xFFF1E6CC), keepsPalette = true
        )
        // Update 330: Storage boxes — the box's entry card: a pale panel under a coloured title band, rounded, friendly.
        HomeLayout.STORAGE -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = Brush.verticalGradient(listOf(Color(0xFF10233A).copy(alpha = 0.6f), Color(0xFF07111D).copy(alpha = 0.86f))),
            panel = Brush.verticalGradient(0f to Color(0xFF4C6A8E), 0.13f to Color(0xFF4C6A8E), 0.13f to Color(0xFFF7F9FC), 1f to Color(0xFFDDE4EE)),
            frame = Color(0xFF2C4766), frameW = 3.dp, corner = 12.dp, mediaCorner = 8.dp,
            mediaFrame = Color(0xFF6E98C4), mediaFrameW = 3.dp,
            ink = Color(0xFF1E2A3A), muted = Color(0xFF4C5E76), accent = Color(0xFFFF5A4E),
            btnFill = solid(Color.White), btnInk = Color(0xFF1E2A3A), btnOnFill = solid(Color(0xFFFF5A4E)), btnOnInk = Color.White,
            btnBorder = Color(0xFF4C6A8E),
            back = "Back", details = "Summary", play = playWord,
            paper = Color(0xFFF7F9FC), keepsPalette = true, bandedPanel = true
        )
        // Update 330: File select — the block opened out: chunky blue with a thick light bevel, yellow for the lit button.
        HomeLayout.FILESELECT -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = Brush.verticalGradient(listOf(Color(0xFF101A52).copy(alpha = 0.6f), Color(0xFF070B2A).copy(alpha = 0.88f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF5B8FF0), Color(0xFF2F63D0), Color(0xFF2350B0))),
            frame = Color(0xFFBFD6FF), frameW = 4.dp, corner = 20.dp, mediaCorner = 10.dp,
            mediaFrame = Color(0xFFBFD6FF), mediaFrameW = 4.dp,
            ink = Color.White, muted = Color(0xFFDDE8FF), accent = Color(0xFFFFE04A),
            btnFill = solid(Color(0xFF1C3F94)), btnInk = Color.White, btnOnFill = solid(Color(0xFFFFE04A)), btnOnInk = Color(0xFF2A2200),
            btnBorder = Color(0xFFBFD6FF),
            back = "Back", details = "Details", play = if (resumed) "Continue" else "Start",
            paper = Color(0xFF1C3F94), keepsPalette = true
        )
        // Update 202: Pocket Quest — a deep blue / indigo panel with a crisp accent (gold) edge and nearly square corners,
        // the picture in a thin accent frame, square buttons; the lit one solid accent with dark words (its theme's palette).
        HomeLayout.POCKET -> {
            val q = pqPalette()
            WinLook(
                Arrange.SPLIT, Btn.SQUARE,
                veil = Brush.verticalGradient(listOf(q.edgeDark.copy(alpha = 0.72f), Color.Black.copy(alpha = 0.84f))),
                panel = Brush.verticalGradient(listOf(q.top, q.bottom)), frame = q.accent, frameW = 2.dp, corner = 4.dp, mediaCorner = 2.dp,
                mediaFrame = q.accentDeep, mediaFrameW = 2.dp,
                ink = q.ink, muted = q.muted, accent = q.accent,
                btnFill = solid(q.deep), btnInk = q.ink,
                btnOnFill = Brush.verticalGradient(listOf(q.accentLight, q.accent, q.accentDeep)), btnOnInk = q.onAccent,
                btnBorder = q.accentDeep,
                back = "Back", details = "Status", play = if (resumed) "Continue" else "Play Game",
                paper = q.deep
            )
        }
        // ---- Update 330, phase 4: the older layouts that still took the Voltcap row's glass window get their own. ----
        // Arcade cabinets: the cabinet's black body under a neon marquee edge, square arcade buttons, capitals.
        HomeLayout.ARCADE -> WinLook(
            Arrange.SPLIT, Btn.SQUARE,
            veil = Brush.verticalGradient(listOf(Color(0xFF12001F).copy(alpha = 0.66f), Color.Black.copy(alpha = 0.88f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF1A1A22), Color(0xFF0B0B10))),
            frame = Color(0xFFFF3DB4), frameW = 3.dp, corner = 6.dp, mediaCorner = 3.dp,
            mediaFrame = Color(0xFF3DE7FF), mediaFrameW = 3.dp,
            ink = Color.White, muted = Color(0xFFB9B4CC), accent = Color(0xFFFFE23D),
            btnFill = solid(Color(0xFF2A2833)), btnInk = Color.White,
            btnOnFill = Brush.verticalGradient(listOf(Color(0xFFFFF08A), Color(0xFFFFC21A))), btnOnInk = Color(0xFF231A00),
            btnBorder = Color(0xFF3DE7FF).copy(alpha = 0.7f),
            back = "EXIT", details = "GAME INFO", play = if (resumed) "CONTINUE" else "PRESS START",
            caps = true, paper = Color(0xFF0B0B18), keepsPalette = true
        )
        // Console stack: the console's matte plastic body, a thin power-LED edge, rounded keys like its front buttons.
        HomeLayout.CONSOLES -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.86f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF3A3E46), Color(0xFF23262C), Color(0xFF1A1C21))),
            frame = acc.copy(alpha = 0.7f), frameW = 2.dp, corner = 10.dp, mediaCorner = 4.dp,
            mediaFrame = Color(0xFF0E0F12), mediaFrameW = 3.dp,
            ink = Color(0xFFEDEFF3), muted = Color(0xFFAEB4BF), accent = acc,
            btnFill = solid(Color(0xFF2D3037)), btnInk = Color(0xFFEDEFF3), btnOnFill = solid(acc), btnOnInk = onAcc,
            btnBorder = Color.White.copy(alpha = 0.12f),
            back = "Back", details = "Details", play = if (resumed) "Continue" else "Power on",
            paper = Color(0xFF1A1C21)
        )
        // Disc station: the player's brushed-silver front with its blue display and LCD keys.
        HomeLayout.DISCS -> WinLook(
            Arrange.SPLIT, Btn.LCD,
            veil = Brush.verticalGradient(listOf(Color(0xFF0A1220).copy(alpha = 0.62f), Color.Black.copy(alpha = 0.86f))),
            panel = Brush.verticalGradient(listOf(Color(0xFFD9DEE5), Color(0xFFAEB5BF), Color(0xFF8D95A1))),
            frame = Color(0xFFF4F6F9), frameW = 2.dp, corner = 14.dp, mediaCorner = 6.dp,
            mediaFrame = Color(0xFF0F2742), mediaFrameW = 4.dp,
            ink = Color(0xFF1C222B), muted = Color(0xFF414A57), accent = Color(0xFF2E8BFF),
            btnFill = solid(Color(0xFFE9ECF1)), btnInk = Color(0xFF1C222B),
            btnOnFill = Brush.verticalGradient(listOf(Color(0xFF8CC4FF), Color(0xFF2E8BFF))), btnOnInk = Color.White,
            btnBorder = Color(0xFF6C7582),
            back = "■ Stop", details = "Info", play = if (resumed) "▶ Continue" else "▶ Play",
            paper = Color(0xFFF1F3F6), keepsPalette = true
        )
        // Hero tiles: the big picture on top, square tiles for the choices, flat dark acrylic.
        HomeLayout.HERO_TILES -> WinLook(
            Arrange.STACK, Btn.SQUARE,
            veil = solid(Color.Black.copy(alpha = 0.72f)),
            panel = Brush.verticalGradient(listOf(Color(0xFF1E2126).copy(alpha = 0.96f), Color(0xFF121418).copy(alpha = 0.98f))),
            frame = null, frameW = 0.dp, corner = 8.dp, mediaCorner = 6.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color.White, muted = Color.White.copy(alpha = 0.7f), accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.1f)), btnInk = Color.White, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord,
            paper = Color(0xFF121418)
        )
        // Twin desk: the desk's light paper — white cards, soft grey keys, the lit one in the desk's blue.
        HomeLayout.TWIN_DESK -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = solid(Color(0xFF1B2330).copy(alpha = 0.6f)),
            panel = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1F3F7))),
            frame = Color(0xFFDDE1E8), frameW = 1.dp, corner = 14.dp, mediaCorner = 10.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color(0xFF1D2430), muted = Color(0xFF5D6676), accent = Color(0xFFE5484D),
            btnFill = solid(Color(0xFFEDEFF3)), btnInk = Color(0xFF1D2430), btnOnFill = solid(Color(0xFFE5484D)), btnOnInk = Color.White,
            btnBorder = null,
            back = "Back", details = "Details", play = playWord,
            paper = Color.White, keepsPalette = true
        )
        // Twin icons: the icon grid's pale shell — rounded squares, a light ring for the lit key.
        HomeLayout.TWIN_ICONS -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = solid(Color(0xFF14181F).copy(alpha = 0.62f)),
            panel = Brush.verticalGradient(listOf(Color(0xFFF4F6F8), Color(0xFFDDE2E8))),
            frame = Color(0xFFB9C1CC), frameW = 2.dp, corner = 18.dp, mediaCorner = 14.dp,
            mediaFrame = Color.White, mediaFrameW = 4.dp,
            ink = Color(0xFF242A33), muted = Color(0xFF5A6370), accent = acc,
            btnFill = solid(Color.White), btnInk = Color(0xFF242A33), btnOnFill = solid(acc), btnOnInk = onAcc,
            btnBorder = Color(0xFFB9C1CC),
            back = "Back", details = "Details", play = playWord,
            paper = Color.White, keepsPalette = true
        )
        // Twin showcase: the showcase's dark stage, rounded icon keys.
        HomeLayout.TWIN_SHOWCASE -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.88f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF1B1E24).copy(alpha = 0.95f), Color(0xFF0E1013).copy(alpha = 0.97f))),
            frame = Color.White.copy(alpha = 0.16f), frameW = 1.dp, corner = 16.dp, mediaCorner = 12.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color.White, muted = Color(0xFFB7BDC8), accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.1f)), btnInk = Color.White, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord,
            paper = Color(0xFF0E1013)
        )
        // Record crate: the sleeve's cream card in a wooden frame, black vinyl keys, the lit one the label's red.
        HomeLayout.CRATE -> WinLook(
            Arrange.SPLIT, Btn.PILL,
            veil = Brush.verticalGradient(listOf(Color(0xFF2A1A0E).copy(alpha = 0.6f), Color.Black.copy(alpha = 0.86f))),
            panel = Brush.verticalGradient(listOf(Color(0xFFF3E9D6), Color(0xFFE2D2B4))),
            frame = Color(0xFF7A4E2A), frameW = 5.dp, corner = 6.dp, mediaCorner = 2.dp,
            mediaFrame = Color(0xFF151515), mediaFrameW = 3.dp,
            ink = Color(0xFF2A1E14), muted = Color(0xFF5E4A36), accent = Color(0xFFD8402F),
            btnFill = Brush.radialGradient(listOf(Color(0xFF3A3A3A), Color(0xFF111111))), btnInk = Color(0xFFF3E9D6),
            btnOnFill = solid(Color(0xFFD8402F)), btnOnInk = Color(0xFFFFF4E4), btnBorder = Color(0xFF7A4E2A),
            back = "Back", details = "Sleeve notes", play = if (resumed) "Continue" else "Play",
            paper = Color(0xFFF3E9D6), keepsPalette = true
        )
        // Card binder: a collectible card — parchment inside a gold foil frame, capitals, the lit key foil gold.
        HomeLayout.CARDS -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = Brush.verticalGradient(listOf(Color(0xFF1A1430).copy(alpha = 0.62f), Color.Black.copy(alpha = 0.86f))),
            panel = Brush.verticalGradient(listOf(Color(0xFFF7EFD9), Color(0xFFE6D6AE))),
            frame = Color(0xFFC9A23A), frameW = 5.dp, corner = 12.dp, mediaCorner = 6.dp,
            mediaFrame = Color(0xFF8C6A1C), mediaFrameW = 3.dp,
            ink = Color(0xFF2B2210), muted = Color(0xFF6A5A36), accent = Color(0xFFC9A23A),
            btnFill = solid(Color(0xFFFBF5E6)), btnInk = Color(0xFF2B2210),
            btnOnFill = Brush.linearGradient(listOf(Color(0xFFFFE9A3), Color(0xFFC9A23A), Color(0xFFFFE08A))), btnOnInk = Color(0xFF2B2210),
            btnBorder = Color(0xFFC9A23A),
            back = "BACK", details = "CARD TEXT", play = if (resumed) "CONTINUE" else "PLAY",
            caps = true, paper = Color(0xFFFBF5E6), keepsPalette = true
        )
        // Pocket ribbon: the 2008 pocket menu's white screen with its light-blue edges, a speech-bubble feel.
        HomeLayout.POCKET_RIBBON -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = solid(Color(0xFF0E1620).copy(alpha = 0.66f)),
            panel = Brush.verticalGradient(listOf(Color.White, Color(0xFFEFF3F7))),
            frame = Color(0xFF8FA3B8), frameW = 3.dp, corner = 12.dp, mediaCorner = 4.dp,
            mediaFrame = Color(0xFF3FA2F0), mediaFrameW = 4.dp,
            ink = Color(0xFF2D3540), muted = Color(0xFF6B7684), accent = Color(0xFF3FA2F0),
            btnFill = solid(Color.White), btnInk = Color(0xFF2D3540), btnOnFill = solid(Color(0xFF3FA2F0)), btnOnInk = Color.White,
            btnBorder = Color(0xFF8FA3B8),
            back = "Back", details = "Info", play = if (resumed) "Continue" else "Start",
            paper = Color.White, keepsPalette = true
        )
        // Cube menu: the cube's indigo glass, a lilac edge, round-ended keys.
        HomeLayout.CUBE -> WinLook(
            Arrange.SPLIT, Btn.PILL,
            veil = Brush.verticalGradient(listOf(Color(0xFF140E33).copy(alpha = 0.6f), Color(0xFF06041A).copy(alpha = 0.88f))),
            panel = Brush.verticalGradient(listOf(Color(0xFF3B2F86).copy(alpha = 0.9f), Color(0xFF1A1450).copy(alpha = 0.95f))),
            frame = Color(0xFFB8A9FF).copy(alpha = 0.8f), frameW = 2.dp, corner = 18.dp, mediaCorner = 12.dp,
            mediaFrame = Color(0xFFB8A9FF).copy(alpha = 0.5f), mediaFrameW = 2.dp,
            ink = Color.White, muted = Color(0xFFD2CBFF), accent = Color(0xFFB8A9FF),
            btnFill = solid(Color.White.copy(alpha = 0.12f)), btnInk = Color.White, btnOnFill = solid(Color(0xFFE6E0FF)), btnOnInk = Color(0xFF1A1450),
            btnBorder = Color(0xFFB8A9FF).copy(alpha = 0.4f),
            back = "Back", details = "Details", play = playWord,
            paper = Color(0xFF1A1450), keepsPalette = true
        )
        // Library panel: the library's dark panel with its tab-shaped keys.
        HomeLayout.LIBRARY -> WinLook(
            Arrange.SPLIT, Btn.TAB,
            veil = solid(Color.Black.copy(alpha = 0.7f)),
            panel = Brush.verticalGradient(listOf(t.surfaceRaised.copy(alpha = 0.96f), t.surface.copy(alpha = 0.98f))),
            frame = Color.White.copy(alpha = 0.1f), frameW = 1.dp, corner = 8.dp, mediaCorner = 6.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.07f)), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = null,
            back = "Back", details = "Details", play = playWord
        )
        // Timeline: a slim card on the line of time — square-ish keys, the accent as the line.
        HomeLayout.TIMELINE -> WinLook(
            Arrange.SPLIT, Btn.ROUNDED,
            veil = solid(Color.Black.copy(alpha = 0.72f)),
            panel = Brush.verticalGradient(listOf(t.surfaceRaised.copy(alpha = 0.96f), t.surface.copy(alpha = 0.98f))),
            frame = acc, frameW = 2.dp, corner = 6.dp, mediaCorner = 4.dp, mediaFrame = acc.copy(alpha = 0.6f), mediaFrameW = 2.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.08f)), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = acc.copy(alpha = 0.3f),
            back = "Back", details = "Details", play = playWord
        )
        // Case stacks: a case's hard plastic — square keys, a thin edge.
        HomeLayout.STACKS -> WinLook(
            Arrange.SPLIT, Btn.SQUARE,
            veil = solid(Color.Black.copy(alpha = 0.72f)),
            panel = Brush.verticalGradient(listOf(Color(0xFF24272D).copy(alpha = 0.96f), Color(0xFF15171B).copy(alpha = 0.98f))),
            frame = Color.White.copy(alpha = 0.2f), frameW = 1.dp, corner = 4.dp, mediaCorner = 2.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = Color.White, muted = Color(0xFFB4BAC4), accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.09f)), btnInk = Color.White, btnOnFill = solid(acc), btnOnInk = onAcc,
            btnBorder = Color.White.copy(alpha = 0.14f),
            back = "Back", details = "Details", play = playWord,
            paper = Color(0xFF15171B)
        )
        // ---- Update 346: the update 344 layouts' own colours for the standard window and every page of their windows (Details,
        // Options, Achievements, Performance) — they took the Voltcap row's theme glass. Each follows its layout's colour option. ----
        // Blades: the lit blade's glossy colour, rounded-off tabs, the lit row the blade's pale glow.
        HomeLayout.BLADES -> {
            val bp = bladePalette()
            WinLook(
                Arrange.SPLIT, Btn.ROUNDED,
                veil = Brush.horizontalGradient(listOf(bp.bg.copy(alpha = 0.55f), bp.bg.copy(alpha = 0.9f))),
                panel = Brush.verticalGradient(listOf(bp.hi, lerp(bp.hi, bp.lo, 0.55f), bp.lo)),
                frame = bp.glow.copy(alpha = 0.55f), frameW = 2.dp, corner = 26.dp, mediaCorner = 4.dp,
                mediaFrame = Color.White.copy(alpha = 0.7f), mediaFrameW = 2.dp,
                ink = Color.White, muted = Color.White.copy(alpha = 0.78f), accent = bp.glow,
                btnFill = solid(Color.Black.copy(alpha = 0.16f)), btnInk = Color.White,
                btnOnFill = Brush.verticalGradient(listOf(Color.White, lerp(bp.glow, Color.White, 0.55f))), btnOnInk = bp.ink,
                btnBorder = Color.White.copy(alpha = 0.18f),
                back = "Back", details = "Details", play = playWord,
                paper = bp.lo, keepsPalette = true
            )
        }
        // Bubble home: the LiveArea's white glass with soft blue, round-ended glossy keys.
        HomeLayout.BUBBLES -> WinLook(
            Arrange.SPLIT, Btn.PILL,
            veil = Brush.verticalGradient(listOf(Color(0xFF1C4C8A).copy(alpha = 0.55f), Color(0xFF071A33).copy(alpha = 0.85f))),
            panel = Brush.verticalGradient(listOf(Color(0xFFFDFEFF), Color(0xFFE3ECF6))),
            frame = Color.White, frameW = 2.dp, corner = 24.dp, mediaCorner = 18.dp,
            mediaFrame = Color.White, mediaFrameW = 3.dp,
            ink = Color(0xFF16202C), muted = Color(0xFF55657A), accent = Color(0xFF2F86E0),
            btnFill = Brush.verticalGradient(listOf(Color.White, Color(0xFFE7EEF6))), btnInk = Color(0xFF16202C),
            btnOnFill = Brush.verticalGradient(listOf(Color(0xFF7CC0FF), Color(0xFF2F86E0))), btnOnInk = Color.White,
            btnBorder = Color(0xFFB9C9DB),
            back = "Back", details = "Details", play = if (resumed) "Continue" else "Start",
            paper = Color.White, keepsPalette = true
        )
        // Pocket camera: the camera's four shades only — the lightest paper, the darkest ink, square blocky keys, capitals.
        HomeLayout.CAMERA -> {
            val sh = cameraPalette(Features.pcPalette.state.value).map { Color(it) }
            WinLook(
                Arrange.SPLIT, Btn.SQUARE,
                veil = solid(sh[0].copy(alpha = 0.82f)),
                panel = solid(sh[3]), frame = sh[0], frameW = 4.dp, corner = 0.dp, mediaCorner = 0.dp,
                mediaFrame = sh[0], mediaFrameW = 3.dp,
                ink = sh[0], muted = sh[1], accent = sh[1],
                btnFill = solid(sh[3]), btnInk = sh[0], btnOnFill = solid(sh[0]), btnOnInk = sh[3], btnBorder = sh[1],
                back = "BACK", details = "INFO", play = if (resumed) "CONTINUE" else "START",
                mono = true, caps = true, paper = sh[2], keepsPalette = true
            )
        }
        // Panel dashboard: a white panel face on the channel's colour, flat square keys, the lit one the dashboard's green.
        HomeLayout.PANELS -> {
            val pp = panelPalette()
            WinLook(
                Arrange.SPLIT, Btn.SQUARE,
                veil = Brush.verticalGradient(listOf(pp.top.copy(alpha = 0.6f), pp.bottom.copy(alpha = 0.92f))),
                panel = Brush.verticalGradient(listOf(pp.panel, lerp(pp.panel, pp.bottom, 0.12f))),
                frame = Color.White.copy(alpha = 0.6f), frameW = 1.dp, corner = 2.dp, mediaCorner = 1.dp,
                mediaFrame = null, mediaFrameW = 0.dp,
                ink = pp.panelInk, muted = pp.panelInk.copy(alpha = 0.66f), accent = pp.accent,
                btnFill = solid(pp.panelInk.copy(alpha = 0.06f)), btnInk = pp.panelInk,
                btnOnFill = solid(lerp(pp.accent, pp.top, 0.35f)), btnOnInk = Color.White, btnBorder = null,
                back = "Back", details = "Details", play = playWord,
                paper = pp.panel, keepsPalette = true
            )
        }
        // Game magazine: the issue's paper and ink, its red (or green) for the lit button, the headline type.
        HomeLayout.MAGAZINE -> {
            val ms = magStyle(Features.mgStyle.state.value)
            WinLook(
                Arrange.SPLIT, Btn.SQUARE,
                veil = solid(ms.desk.copy(alpha = 0.82f)),
                panel = solid(ms.paper), frame = ms.ink.copy(alpha = 0.18f), frameW = 1.dp, corner = 1.dp, mediaCorner = 0.dp,
                mediaFrame = ms.ink, mediaFrameW = 2.dp,
                ink = ms.ink, muted = ms.muted, accent = ms.accent,
                btnFill = solid(ms.paper), btnInk = ms.ink, btnOnFill = solid(ms.accent), btnOnInk = Color.White, btnBorder = ms.ink,
                back = "BACK", details = "THE STORY", play = if (resumed) "CONTINUE!" else "PLAY IT!",
                mono = ms.body == androidx.compose.ui.text.font.FontFamily.Monospace, caps = true, paper = ms.paper, keepsPalette = true
            )
        }
        // Rental shop: the rental tag's yellow card, black keys, the lit one the shop's neon.
        HomeLayout.SHOP -> {
            val sc = shopColors(Features.rsWall.state.value)
            WinLook(
                Arrange.SPLIT, Btn.SQUARE,
                veil = Brush.verticalGradient(listOf(sc.wallTop.copy(alpha = 0.6f), sc.wallBottom.copy(alpha = 0.9f))),
                panel = Brush.verticalGradient(listOf(Color(0xFFFFE15C), Color(0xFFF5CF3A))),
                frame = Color(0xFF1A1508), frameW = 2.dp, corner = 3.dp, mediaCorner = 2.dp,
                mediaFrame = Color(0xFF1A1508), mediaFrameW = 2.dp,
                ink = Color(0xFF1A1508), muted = Color(0xFF4D4220), accent = sc.neon,
                btnFill = solid(Color(0xFF1A1508)), btnInk = Color(0xFFFFE15C), btnOnFill = solid(sc.neon), btnOnInk = Color(0xFF1A1508),
                btnBorder = null,
                back = "BACK", details = "CATALOGUE CARD", play = if (resumed) "CONTINUE" else "RENT & PLAY",
                caps = true, paper = Color(0xFFFFF4C2), keepsPalette = true
            )
        }
        // Terminal: the monitor itself — its phosphor on its glass, reverse video for the lit key, a fixed-width face.
        HomeLayout.TERMINAL -> {
            val tc = termColors(Features.tmTheme.state.value)
            WinLook(
                Arrange.SPLIT, Btn.TEXT,
                veil = solid(Color.Black.copy(alpha = 0.78f)),
                panel = solid(tc.bg), frame = tc.fg, frameW = 2.dp, corner = 0.dp, mediaCorner = 0.dp,
                mediaFrame = tc.dim, mediaFrameW = 1.dp,
                ink = tc.fg, muted = tc.dim, accent = tc.accent,
                btnFill = solid(tc.bg), btnInk = tc.fg, btnOnFill = solid(tc.hi), btnOnInk = tc.hiInk, btnBorder = null,
                back = "ESC", details = "TYPE NFO", play = if (resumed) "RESUME" else "RUN",
                mono = true, caps = true, paper = tc.bg, keepsPalette = true
            )
        }
        // The Voltcap row (and anything else): the theme's own glass panel, round-ended buttons.
        else -> WinLook(
            Arrange.STACK, Btn.PILL,
            veil = solid(Color.Black.copy(alpha = 0.68f)),
            panel = Brush.verticalGradient(listOf(t.surfaceRaised.copy(alpha = 0.95f), t.surface.copy(alpha = 0.97f))), frame = acc.copy(alpha = 0.45f), frameW = 1.dp,
            corner = 20.dp, mediaCorner = 14.dp, mediaFrame = null, mediaFrameW = 0.dp,
            ink = t.textPrimary, muted = ShelfTheme.textMuted, accent = acc,
            btnFill = solid(Color.White.copy(alpha = 0.08f)), btnInk = t.textPrimary, btnOnFill = solid(acc), btnOnInk = onAcc, btnBorder = acc.copy(alpha = 0.35f),
            back = "Back", details = "Details", play = playWord
        )
    }
}

/**
 * 836: what a layout's second-screen half (LowerHalf.kt) takes from its game window's look - the panel, the frame, the picture's
 * edge, the inks, the keys and the words - so the lower screen is drawn in the same hand as the window the layout opens.
 */
internal class LowerLook(
    /** The colour under [panel] (a see-through panel or veil needs one on a screen of its own). */
    val base: Color, val panel: Brush, val frame: Color?, val frameW: Dp, val corner: Dp,
    val mediaCorner: Dp, val mediaFrame: Color?, val mediaFrameW: Dp,
    val ink: Color, val muted: Color, val accent: Color,
    val btnFill: Brush, val btnInk: Color, val btnOnFill: Brush, val btnOnInk: Color, val btnBorder: Color?, val btnShape: Shape,
    /** The key is only its word (the Cross menu). */
    val textKeys: Boolean,
    val details: String, val play: String, val mono: Boolean, val caps: Boolean, val stripes: Color?,
    /** 843: the words of a lit ROW (small ones too); since 844 the same as a lit key's. */
    val litInk: Color = btnOnInk,
    /** 844: the paper a key is cut from, where the layout's window is pale and its scene dark (a see-through key needs one). */
    val under: Color? = null,
    /** 844: the lower screen's ground is a pale one ([lowerGroundPale]). */
    val pale: Boolean = false,
    /** 844: the shades the layout's own screen draws its pictures in (Pocket camera, Terminal), darkest first. */
    val shades: IntArray? = null,
    /** 844: the tone of the room the main screen shows, where it can't run on itself ([LowerGround]). */
    val tone: Color? = null
)

/**
 * 838 (owner: "every existing window, popup, dialog ... must inherit the active layout's visual identity"): what a GENERAL
 * window (Settings, a dialog, the Save vault) borrows from [layout]'s game window - the ground its writing stands on, its
 * inks, its accent, its frame colour and its corner. The general-window file turns it into a whole colour family (legible by
 * construction: its token maths nudges the inks until they read).
 */
internal class LayoutWindowSeed(val surface: Color, val ink: Color, val muted: Color, val accent: Color, val edge: Color, val corner: Dp, val light: Boolean,
    /** The layout writes in a typewriter face (the terminal, the circuit board...): its windows do too. */ val mono: Boolean = false,
    /** 841: the theme's own ground behind and raised panels, where the layout has no paper of its own and so wears the theme (null: made from [surface]). */
    val bg: Color? = null, val raised: Color? = null)

@Composable
internal fun layoutWindowSeed(layout: HomeLayout): LayoutWindowSeed {
    val l = lookFor(layout, false)
    // (841: the theme the window was opened on - inside a window the colours are the window's own, which came from here)
    val outer = LocalOuterScheme.current
    val t = ShelfTheme.colors
    val theme = Triple(outer?.background ?: t.background, outer?.surface ?: t.surface, outer?.surfaceVariant ?: t.surfaceRaised)
    return androidx.compose.runtime.remember(l.paper, l.ink, l.muted, l.accent, l.frame, l.corner, l.mono, theme) { layoutWindowSeedOf(l.paper, l.ink, l.muted, l.accent, l.frame, l.corner, l.mono, theme) }
}

/**
 * 838 (pure): dark ink = a pale look. The ground is the layout's own paper where it has one that suits its ink (a dark
 * paper under dark ink is no ground for writing). 841: a layout without a paper wears the theme, so its windows stand on
 * the [theme]'s own grounds (behind, surface, raised) where they suit its ink - the theme keeps its identity, the layout
 * gives the frame and the corner. Else a plain ground in the look's tone with a breath of its accent.
 */
internal fun layoutWindowSeedOf(
    paper: Color?, ink: Color, muted: Color, accent: Color, frame: Color?, corner: Dp, mono: Boolean = false, theme: Triple<Color, Color, Color>? = null
): LayoutWindowSeed {
    val light = ink.luminance() < 0.5f
    val ground = if (light) Color(0xFFF4F5F7) else Color(0xFF14171C)
    val plain = androidx.compose.ui.graphics.lerp(ground, accent.copy(alpha = 1f), if (light) 0.04f else 0.08f)
    val own = paper?.compositeOver(ground)
    val paperFits = own?.takeIf { (it.luminance() > 0.4f) == light }
    val themed = if (paperFits == null) theme?.takeIf { (it.second.luminance() > 0.4f) == light && it.second.alpha == 1f } else null
    val surface = paperFits ?: themed?.second ?: plain
    val edge = frame?.compositeOver(surface) ?: androidx.compose.ui.graphics.lerp(surface, ink, 0.3f)
    return LayoutWindowSeed(surface, ink, muted, accent.copy(alpha = 1f), edge, corner, light, mono, bg = themed?.first, raised = themed?.third)
}

/**
 * 843 (pure): the words on a lit key. White on a light accent (2.2 : 1 on Ember's orange) is too faint for a row's small writing: near-black
 * there, as everywhere else in Voltcap a word stands on the accent. A key that reads 3 : 1 or better, or isn't the plain accent ([fill] null), stays as it is.
 */
internal fun lowerKeyInk(fill: Color?, ink: Color): Color =
    if (fill != null && ink == Color.White && com.shelf.launcher.ui.theme.contrastRatio(ink, fill) < 3f) Color(0xFF111111) else ink

/**
 * 836: [layout]'s [LowerLook], from the same [lookFor] its game window uses ([resumed]: the game is open - "Continue").
 * 844: it stands on the home's own scene now ([LowerGround]), so the words take the scene's tone, not the window's: on a dark scene a
 * layout with a paper window writes in the tone of that paper and its keys are cut from it; on a pale one a dark window's keys are white.
 */
@Composable
internal fun lowerLookFor(layout: HomeLayout, resumed: Boolean): LowerLook {
    val l = lookFor(layout, resumed)
    val paleWindow = l.ink.luminance() < 0.5f
    val pale = lowerGroundPale(layout)
    val turned = paleWindow != pale
    val shape: Shape = when (l.btn) {
        Btn.PILL -> RoundedCornerShape(50)
        Btn.ROUNDED -> RoundedCornerShape(10.dp)
        Btn.SQUARE -> RoundedCornerShape(0.dp)
        Btn.LCD -> RoundedCornerShape(6.dp)
        Btn.TEXT -> RoundedCornerShape(4.dp)
        Btn.TAB -> RoundedCornerShape(topStart = 4.dp, topEnd = 14.dp, bottomEnd = 4.dp, bottomStart = 4.dp)
    }
    val base = if (pale) LOWER_PALE else LOWER_DARK
    val paper = (l.paper ?: Color(0xFFF4F5F7)).let { if (it.alpha < 1f) it.compositeOver(Color(0xFFF4F5F7)) else it }
    val ink = when {
        !turned -> l.ink
        pale -> Color(0xFF14171C)
        // (the camera has two tones and no white)
        layout == HomeLayout.CAMERA -> paper
        else -> androidx.compose.ui.graphics.lerp(Color.White, paper, 0.35f)
    }
    val muted = if (turned) ink.copy(alpha = 0.8f) else l.muted
    // (a lit thing on the scene: the layout's accent, deep or light enough to be seen there)
    // (Live tiles' own accent is a grey or white made for its coloured window: here it is the theme's)
    val own = (if (layout == HomeLayout.LIVE) ShelfTheme.accent else l.accent).copy(alpha = 1f)
    val accent = own.legibleOn(if (pale) 3.2f else 4.5f, listOf(if (pale) LOWER_PALE else if (layout == HomeLayout.BUBBLES) Color(0xFF2A5F92) else Color(0xFF2A2D34)))
    val deep = own.legibleOn(3f, listOf(LOWER_PALE))
    // (the theme's grey-blue keys, where the light of the game's picture is the ground: see-through glass takes any tone)
    val glass = !pale && !paleWindow && layout in setOf(HomeLayout.GRID, HomeLayout.SIDE, HomeLayout.CONSOLES, HomeLayout.TV)
    val white = turned && pale // a dark window's layout on its pale scene: white keys, the accent lit
    return LowerLook(
        base = base, panel = solid(Color.Transparent), frame = l.frame, frameW = l.frameW, corner = l.corner,
        mediaCorner = l.mediaCorner, mediaFrame = l.mediaFrame, mediaFrameW = l.mediaFrameW,
        ink = ink, muted = muted, accent = accent,
        btnFill = if (white) solid(Color.White.copy(alpha = 0.86f)) else if (glass) solid(Color.White.copy(alpha = 0.13f)) else l.btnFill, btnInk = if (white) ink else l.btnInk,
        btnOnFill = if (white) solid(deep) else l.btnOnFill,
        // (844, D633: the keys too, not only the rows - white on Side panels' green, Bubble home's and Disc station's pale blue was 2.1 to 2.8 to 1)
        btnOnInk = if (white) lowerKeyInk(deep, Color.White)
            else if (layout == HomeLayout.LIVE && l.ink == Color.White || layout == HomeLayout.DISCS || layout == HomeLayout.BUBBLES || layout == HomeLayout.PANELS) Color(0xFF111111)
            else lowerKeyInk(listOf(l.accent, ShelfTheme.accent).firstOrNull { l.btnOnFill == solid(it) }, l.btnOnInk),
        btnBorder = if (white) ink.copy(alpha = 0.16f) else l.btnBorder, btnShape = shape,
        textKeys = l.btn == Btn.TEXT, details = l.details, play = l.play, mono = l.mono, caps = l.caps, stripes = null,
        under = if (turned && !pale) paper else null, pale = pale,
        shades = when (layout) {
            HomeLayout.CAMERA -> cameraPalette(Features.pcPalette.state.value)
            HomeLayout.TERMINAL -> termColors(Features.tmTheme.state.value).let { tc -> IntArray(4) { i -> androidx.compose.ui.graphics.lerp(tc.bg, tc.fg, i / 3f).toArgb() } }
            else -> null
        },
        tone = when (layout) {
            HomeLayout.BOX -> Color(0xFF8A6238)
            HomeLayout.TV -> Color(0xFF6B2A16)
            HomeLayout.POCKET -> if (pqOwnsBackground()) pqPalette().top.copy(alpha = 1f) else null
            else -> null
        }
    )
}

/**
 * The game window for [layout]: [onPlay] starts [g], [onFullDetails] opens the big details window, [onClose] closes
 * this one. Drawn in its own window over the main screen.
 */
@Composable
internal fun GameWindow(
    layout: HomeLayout,
    g: Game,
    state: LauncherUiState,
    art: Map<String, GameArt>,
    onClose: () -> Unit,
    onPlay: () -> Unit,
    onFullDetails: () -> Unit,
    onNeedMedia: (Game) -> Unit,
    onOptions: () -> Unit = {},
    onAchievements: () -> Unit = {},
    onSync: () -> Unit = {},
    /** Update 125: the game's options, shown on the window's own page in its style (empty: [onOptions] opens the menu). */
    options: List<WinOption> = emptyList(),
    /** Update 132: loads an achievement's comments (the achievements page shows them under the one you open). */
    onLoadComments: (Int) -> Unit = {},
    /** Update 213: Settings › Sync (save sync not set up, or no folder for the game). */
    onSyncSetUp: () -> Unit = {},
    /** Update 213: the game's own "Sync saves" (Game settings), null = as Settings › Sync. */
    syncOn: Boolean? = null
) {
    // Update 347: Play ignores the first moments after the window opens — a quick second press of A (or a double tap)
    // meant for opening the window started the game while it was still growing in (found testing rapid open / close).
    // (678p: a holder - a window that opens again in place (D333) starts its Play guard again.)
    val openedAt = remember(g.stableKey) { longArrayOf(android.os.SystemClock.uptimeMillis()) }
    val playNow by rememberUpdatedState(onPlay)
    @Suppress("NAME_SHADOWING")
    // Update 412: a window that is already flying back (B pressed) never starts the game: a quick A after a B (rapid A B A)
    // reached the Play button of the closing window and launched the game instead of opening the case again.
    val closingFlag = remember(g.stableKey) { booleanArrayOf(false) }
    // (Update 453: this window's identity for late A / B presses — see [GamePopup.current].)
    val winToken = remember(g.stableKey) { Any() }
    DisposableEffect(winToken) { GamePopup.opened(winToken); onDispose { } }
    val onPlay: () -> Unit = {
        // (Update 467, popup gate: the left-over A release is a key's — a TOUCH on Play after opening with A was taken for
        // it and did nothing the first time (Twin layouts open on A's press). It is cleared either way.)
        val orphan = HomeKeyGuard.takeOrphanRelease() && KeyInput.lastWasKey
        if (QaTrace.on) android.util.Log.e("VoltcapQA", "win play closing=${closingFlag[0]} since=${android.os.SystemClock.uptimeMillis() - openedAt[0]} homeA=$orphan")
        // (v0.6.66, D135: the release of the A whose press opened the window on the home screen is not a Play press.)
        if (orphan) Unit
        else if (closingFlag[0]) GamePopup.askAgain(winToken, g) else if (playAllowed(android.os.SystemClock.uptimeMillis() - openedAt[0])) playNow()
    }
    // Update 213: its save sync (GamePopupStatus.kt), for every style of the window.
    val syncView = rememberGameSyncView(g, syncOn)
    // Update 249 (#119): the game window as a move of the home screen itself (Game window › Its motion, R1 › Popup) —
    // where the game you're on has a place on this screen; else the usual window below.
    val rowMotion = PopupStyle.motion(layout.name)
    // Update 285 (Toni: "every popup an option to inspect the media"): the Inspect button beside the window's icons — the
    // game's piece comes out in a column of the window, whatever the look draws (the menu's Inspect…, MediaInspect.force).
    // From the banner page and Game Glance it opens this window with the piece out.
    var askedInspect by remember(g.stableKey) { mutableStateOf(false) }
    val inspectOther: (() -> Unit)? = if (g.sourceType != com.shelf.launcher.data.SourceType.APP) ({
        MediaInspect.testShell = null; MediaInspect.testPose = null; MediaInspect.testArt = null; MediaInspect.testTitle = null
        MediaInspect.force = g.stableKey
        askedInspect = true
    }) else null
    // Update 421: Classic means the classic details window, whichever path set the game (second screen, reopen, a
    // layout's own button): never this layout's scene. An explicit Inspect (MediaInspect.force) still opens here.
    // (Popup infrastructure, 12 Nov: which presentation opens is decided in one place, winPresentation (WinPageFlow.kt).)
    val presentation = winPresentation(layout, askedInspect, MediaInspect.force == g.stableKey)
    if (presentation == WinPresentation.CLASSIC) {
        val toDetails by rememberUpdatedState(onFullDetails)
        androidx.compose.runtime.LaunchedEffect(g.stableKey) { toDetails() }
        return
    }
    // (Update 250, #119: the shared move — Game Glance's open, GlanceWindow.kt.)
    if (presentation == WinPresentation.GLANCE) {
        GlanceWindow(g, state, art, onClose, onPlay, onFullDetails, onNeedMedia, onOptions, onAchievements, onInspect = inspectOther)
        return
    }
    if (presentation == WinPresentation.ROW_MOTION &&
        RowMotionWindow(rowMotion, g, state, art, onClose, onPlay, onFullDetails, onNeedMedia, onOptions, onAchievements, onInspect = inspectOther)) return
    // Update 146: the banner page (Settings › Game window › Style), the same for every layout.
    // (A row motion with no row to open falls back to the banner page where the banner is the default, else to the layout's own.)
    if (presentation == WinPresentation.BANNER || (presentation == WinPresentation.ROW_MOTION && PopupStyle.banner(layout.name))) {
        BannerGameWindow(
            layout, g, state, art, onClose, onPlay, onFullDetails, onNeedMedia, onOptions, onAchievements, onSync, options, onLoadComments,
            sync = syncView.takeUnless { it.quiet }, onSyncSetUp = onSyncSetUp,
            onInspect = inspectOther
        )
        return
    }
    val o = state.artOverrides[g.stableKey]
    val a = art[g.stableKey]
    val cover = o?.cover ?: a?.gridUrl
    val wide = o?.wide ?: a?.wideGridUrl ?: o?.hero ?: a?.heroUrl ?: cover
    val backdrop = com.shelf.launcher.data.ArtPick.backdrop(g, state.artOverrides, art, state.screenshots) ?: wide
    val resumed = state.lastPlayedAt[g.stableKey] != null
    // Update 119: in the game's colours (its cover's), the theme's, or the layout's own.
    val colors = Features.gameWindowColors.state.value
    val coverBmp = rememberSoftBitmap(if (colors == Features.WinColors.GAME) cover else null, 64)
    val gameTint = rememberArtColor(coverBmp, ShelfTheme.accent)
    val base = lookFor(layout, resumed)
    val look = when (colors) {
        Features.WinColors.LAYOUT -> base
        Features.WinColors.THEME -> base.tinted(ShelfTheme.accent)
        Features.WinColors.GAME -> base.tinted(if (coverBmp != null) gameTint else ShelfTheme.accent)
    }
    val plan = WinPlan.of(layout)
    // Update 330: the layout's own window (WinScenes.kt), unless it's switched off (Settings › Game window).
    val scene = if (Features.winScenes.state.value) winSceneFor(layout) else null
    // The TV room: the window opens on the TV's own screen (update 119).
    val hereView = LocalView.current
    val hereDisplay = runCatching { hereView.display?.displayId }.getOrNull() ?: -1
    val tvRect = if (layout == HomeLayout.TV && (TvScreen.displayId == hereDisplay || TvScreen.displayId < 0)) TvScreen.rect else null
    // Where it grows from: the game's picture on the main screen, else (picked on the second screen) up from the
    // bottom edge, else the middle.
    val view = LocalView.current
    // (529s: the picture as it was drawn on the home, for PickupFlyer - same game / focused card as [origin].)
    val originLayer = remember(g.stableKey) { if (GameOrigin.key == g.stableKey || GameOrigin.key == GameOrigin.FOCUSED) GameOrigin.layer else null }
    val origin = remember(g.stableKey) {
        val here = runCatching { view.display?.displayId }.getOrNull() ?: -1
        if ((GameOrigin.key == g.stableKey || GameOrigin.key == GameOrigin.FOCUSED) && GameOrigin.rect != null) {
            if (GameOrigin.displayId == here || GameOrigin.displayId < 0) GameOrigin.rect else Rect(0f, Float.MAX_VALUE, 0f, Float.MAX_VALUE)
        } else null
    }
    // Update 162: a game the look draws as its physical piece (case, cartridge, card, disc, 3D model) opens by inspecting
    // it (MediaInspectView.kt): the piece comes out of its card, forward and bigger on one side of the window, and turns
    // to show every side; the window's parts sit beside it; closing flies it back to its place. Not on the TV room's
    // set, nor picked on the other screen (no card here to come out of); the other looks open as before.
    val fromOtherScreen = origin != null && origin.top == Float.MAX_VALUE
    // (Update 285, Toni: "if using the cartridge and stuff, it's always moved to the window to be inspected": picked on
    // the other screen too — there's no card here to fly from, so it grows in where it stands.)
    // (Update 330: File select's and Storage boxes' own windows open out of the file / the icon itself — their piece
    // comes out only when asked for, with the Inspect button.)
    val sceneOwnsOpen = (scene == WinScene.FILE_CARD || scene == WinScene.STORAGE_RECORD || scene == WinScene.MEMCARD_INFO ||
        scene == WinScene.ORBIT_TERMINAL || scene == WinScene.AIRY_PANEL || scene == WinScene.NIGHT_STATUS ||
        scene == WinScene.BLADE_GUIDE || scene == WinScene.BUBBLE_CARD || scene == WinScene.CAMERA_MENU || scene == WinScene.PANEL_DETAIL ||
        scene == WinScene.MAG_PAGE || scene == WinScene.TERM_RUN || scene == WinScene.ARCADE_MENU || scene == WinScene.WII_PREVIEW ||
        // (Update 421: these grow out of the picture / face itself; a physical piece only when Inspect asks for it.)
        scene == WinScene.CORE_PANEL || scene == WinScene.CUBE_FACE || scene == WinScene.GALLERY_PLACARD ||
        // (673b, owner 14 Nov: "Disc Station: the disc stays seated for ordinary info panels; the real disc lifts and returns
        // for Inspect / Zoom." The deck's panel opens beside the player with its disc still turning in the tray; Inspect lifts
        // that disc out (forcedPieceOf: the disc itself there, not a case) and B puts it back in the tray.)
        scene == WinScene.DISC_PANEL) && !askedInspect && MediaInspect.force != g.stableKey
    val pieceNow = if (tvRect == null && !sceneOwnsOpen) inspectPieceFor(g, state) else null
    val inspect = remember(g.stableKey, askedInspect) { pieceNow != null }
    // (Decided once as it opens; its details follow the game's scans as they come in.)
    val lastPiece = remember(g.stableKey) { arrayOfNulls<InspectPiece>(1) }
    if (pieceNow != null) lastPiece[0] = pieceNow
    val piece = if (inspect) pieceNow ?: lastPiece[0] else null
    // (673b: Disc station's disc and Coverflow details' case are lifted where they stand when Inspect is pressed in their open
    // window - the panel stays where it is (Flip 2 pkf673h: the window's parts went to InspectLayout's side and faded in again
    // from nothing, the tray empty for 5 frames). The piece rises a little toward you from its place and turns there; B puts it
    // back and the window goes.)
    val pieceAtOpen = remember(g.stableKey) { piece != null }
    val inPlace = piece != null && !pieceAtOpen && inspectsInPlace(scene, layout) && origin != null && origin.top != Float.MAX_VALUE
    val motion = remember(g.stableKey) { InspectMotion().also { it.from = origin } }
    // (Update 162: a piece turns all the way round. Update 200: the drawn shells of the 3D cartridges looks too — the
    // pre-rendered 3D models and their InspectModel are retired.)
    motion.limited = false
    // (Update 330: the Cardboard box's case comes out of the box spine first — it turns to face you as it comes forward.)
    motion.fromSpine = scene == WinScene.BOX_SHEET && piece?.kind == InspectKind.BOX && origin != null
    motion.spineYaw = BoxNav.startYaw // (Update 402: where the case really stands when A pulls it — spine-on, or as turned with Y.)
    // (673b, owner 14 Nov: "Coverflow: the case stays anchored for the side info panel; the actual case is pulled and rotated
    // for Inspect, then restored." Coverflow details' big case is the origin (StyleCoverDetails marks it): the piece starts as
    // that case stands - turned, tilted, its size on the stage - and eases to facing you on its way; back the same way.)
    val coverPull = scene == WinScene.INDEX_CARD && layout == HomeLayout.COVERDETAILS && piece?.kind == InspectKind.BOX && origin != null
    val spineDepthNow = com.shelf.launcher.data.Features.spineDepth.state.value
    motion.fromYaw = if (!coverPull) 0f else if (PickedFacing.faces) bigCaseYaw(spineDepthNow) else PickedFacing.TURN
    motion.fromPitch = if (coverPull) bigCasePitch(spineDepthNow) - CASE_PITCH else 0f
    motion.fromFill = if (coverPull) bigCaseFill(spineDepthNow) / INSPECT_CASE_FILL else PULL_FILL
    // (673b: Disc station's disc leaves its turning tray at the tray's angle and lands at the tray's angle then.)
    motion.rollHome = scene == WinScene.DISC_PANEL && piece?.kind == InspectKind.DISC
    if (motion.rollHome && !motion.started) motion.fromRoll = DiscTray.angleOf(g.stableKey) ?: 0f
    // (Update 274: Settings › Game look › In the game window: Wobble — it only sways, no turning by hand.)
    motion.handsOff = com.shelf.launcher.data.Features.inspectMode.state.value == com.shelf.launcher.data.Features.InspectMode.WOBBLE
    val inspectScope = rememberCoroutineScope()
    // Update 200: the stick click for the piece, also from the home screen's key handler (MediaInspect.stickClick).
    val pieceForStick by rememberUpdatedState(piece)
    val hasPiece = piece != null
    androidx.compose.runtime.DisposableEffect(motion, hasPiece) {
        if (!hasPiece) return@DisposableEffect onDispose { }
        val hook: () -> Unit = {
            val pc = pieceForStick
            if (pc != null) { if (pc.kind == InspectKind.BOX) motion.stickClick(inspectScope, pc.content != null) else motion.spinOnce(inspectScope) }
        }
        MediaInspect.stickClick = hook
        onDispose { if (MediaInspect.stickClick === hook) MediaInspect.stickClick = null }
    }
    // The flight and the turn with the window's animation on (Home › Animations), the system's animations on and no
    // Lite effects; otherwise a short fade.
    val sysAnims = rememberAnimationsEnabled()
    val lite = LocalLiteEffects.current
    // (Update 162: Lite keeps it too with Effects & battery › Full animations on Lite, on by default.)
    // Update 400 ("selected games disappear from their original position and suddenly appear in the popup"): picking a
    // case up is a physical movement, not an info entrance. With Info on "Just appear" (the default since 393) the flight was
    // off: the card vanished at once and the piece popped in at its final place. The flight now follows only the system's
    // animation setting and Lite; "Just appear" only skips the showcase turn.
    val fullInspect = sysAnims && (!lite || Features.motionOnLite.state.value)
    // Update 507: a layout's own window (its scene, its flight, its showcase turn) follows Home › Animations › Popup windows
    // (Follow layout / Instant); the plain window without a scene keeps following the game's info, as before.
    val layoutMotion = if (scene != null || piece != null) MotionPrefs.popup() else MotionPrefs.info() != Features.InfoAnim.NONE
    val inspectTurn = fullInspect && layoutMotion
    // The grow: 0 = drawn over the game it came from, 1 = in its place. Starts once the window's place is known.
    // (Update 162: kept out here, so closing can fade the window out while the piece flies back.)
    val grow = remember { Animatable(0f) }
    val closeNow by rememberUpdatedState(onClose)
    // Update 162: closing turns the piece back and flies it to its place first, then the window goes.
    // (Update 330: a layout's own window without a piece goes back the way it came — into its game's place — first.)
    var shrinking by remember { mutableStateOf(false) }
    // (678p, D333: each opening of this window - 0 the first, +1 for every time it opens again in place; the opening effects
    // below are keyed on it, so the same opening plays again in the same dialog window.)
    var openSeq by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    // Update 400: see [cardFlight] below (declared here: the close path needs it).
    // (529t: Record crate's sleeve itself comes out and turns over - sleeveFlip, a spriteFlight - instead of a window grown out of it.)
    // (529t: Card binder's card the same way - out of its pocket, over to its stats side.)
    // (672b, owner 14 Nov: Case flow's case lifts out of the flow, turns into the window and goes back to exactly its place -
    // the same trip; the window no longer grows out of a case that stays in the row.)
    val sleeveFlip = ((scene == WinScene.RECORD_SLEEVE && layout == HomeLayout.CRATE) || (scene == WinScene.CARD_BACK && layout == HomeLayout.CARDS) ||
        (scene == WinScene.CASE_MEDIA && layout == HomeLayout.CASEFLOW)) && piece == null && originLayer != null && origin != null && origin.top != Float.MAX_VALUE && layoutMotion && sysAnims
    // (529t: Console stack's card goes into the module's bay - consoleFlight, a spriteFlight.)
    val consoleFlight = scene == WinScene.INDEX_CARD && layout == HomeLayout.CONSOLES && piece == null && originLayer != null && origin != null && origin.top != Float.MAX_VALUE && layoutMotion && sysAnims
    val cardFlight = piece == null && (scene == null || scene == WinScene.RECORD_SLEEVE || scene == WinScene.CARD_BACK || scene == WinScene.INDEX_CARD) && layout in PICKUP_CARD_LAYOUTS && sysAnims && origin != null && origin.top != Float.MAX_VALUE && MotionPrefs.popup() && !sleeveFlip && !consoleFlight
    // Update 507 (owner, P1: "the selected physical case should naturally come forward and return to its original position"):
    // Game shelf and Case stacks fly the case itself out of the home into the window's room and back (SceneFlyingCase); the
    // window is not scaled out of the card, its card slides out beside the case. (Update 508: declared here — the close path
    // times its return too.)
    val caseFlight = scene == WinScene.INDEX_CARD && piece == null && (layout == HomeLayout.SHELF || layout == HomeLayout.STACKS) &&
        origin != null && origin.top != Float.MAX_VALUE && (layoutMotion || cardFlight)
    // 529s (owner P3, physical pickups): Storage boxes' sprite leaves its slot and hops onto the record's stand, the record
    // switching on round it, and hops back into the same slot (WinSceneStorageFlight.kt). The window isn't scaled out of the
    // icon any more; the box's copy is hidden for the whole trip.
    // (Cube menu, same direction: the game's picture travels into the turning face's inset and back - CubeTurnFace.)
    // (672b, owner 14 Nov: Rental shop - the case comes off its shelf as drawn and is held beside the tag, its slot empty, and goes
    // back into the same slot on B - RentalTag. Only with the shelf's own picture of it (originLayer).)
    val shopFlight = scene == WinScene.SHOP_TAG && layout == HomeLayout.SHOP && piece == null && originLayer != null && origin != null && origin.top != Float.MAX_VALUE && layoutMotion && sysAnims
    val spriteFlight = ((scene == WinScene.STORAGE_RECORD || scene == WinScene.CUBE_FACE) && piece == null && origin != null && origin.top != Float.MAX_VALUE && layoutMotion) || sleeveFlip || consoleFlight || shopFlight
    // (TV room, same direction: the case you picked leaves the games and goes into the set - it slips into the switch-on line
    // as the picture opens out of it; closing, the picture shrinks back into the line and the case comes out and goes home.
    // Only with the case's own picture from the home (originLayer); otherwise the set switches on as before.)
    // (529s: the home's copy is gone from the window's first frame - the flying copy is drawn there from that frame on, at the
    // home's place, as the home's own picture - until the window has gone again; PickupOverlay, TvCaseFlyer.)
    var pickupRootAt by remember { mutableStateOf(Offset.Zero) }
    val tvFlight = tvRect != null && piece == null && origin != null && origin.top != Float.MAX_VALUE && originLayer != null && sysAnims && MotionPrefs.popup()
    val closedHandOver = remember { booleanArrayOf(false) }
    if (scene == WinScene.FILE_CARD) DisposableEffect(Unit) {
        val watch = inspectScope.launch { androidx.compose.runtime.snapshotFlow { shrinking && grow.value < FILE_TURNED }.collect { GamePopup.turnedAway = it } }
        onDispose { watch.cancel(); GamePopup.turnedAway = false }
    }
    if (QaTrace.on) LaunchedEffect(Unit) { android.util.Log.e("VoltcapQA", "pickup layout=$layout scene=$scene sprite=$spriteFlight tv=$tvFlight case=$caseFlight origin=${origin != null} layer=${originLayer != null} anim=$layoutMotion") }
    if (spriteFlight || tvFlight) DisposableEffect(Unit) { PickupStage.clear(); onDispose { PickupStage.clear(); if (originLayer != null) pickupHandBack() } }
    val close: () -> Unit = {
        // v0.6.66 popup audit (GT78, Case stacks, A B A B at 250 ms): the A while it flew back asked for it to open again
        // (D108), but the B after it fell on the closing window and was lost, so it opened again and stayed open — the next
        // A then started the game. A close asked for while it is already closing now takes the pending re-open back.
        if (QaTrace.on) android.util.Log.e("VoltcapQA", "win close again=${closingFlag[0]}")
        if (closingFlag[0]) GamePopup.reopenRequested = false
        closingFlag[0] = true
        if (piece == null && (((scene != null || cardFlight) && (cardFlight || layoutMotion)) || tvFlight) && grow.value > 0.05f) {
            if (!shrinking) {
                shrinking = true
                inspectScope.launch {
                    grow.animateTo(0f, if (tvFlight) tween(TV_FLIGHT_CLOSE_MS, easing = LinearEasing) else if (sleeveFlip) tween(SLEEVE_FLIP_CLOSE_MS, easing = FastOutSlowInEasing) else tween(pickupFlightMs(sceneCloseMs(scene), caseFlight, spriteFlight, open = false), easing = FastOutSlowInEasing)) { if ((spriteFlight || tvFlight) && originLayer != null) pickupFrame(maxOf(value, 0.01f)) }
                    // (678p, D333: an A pressed while it flew back - it opens again here, in this same window: nothing is handed
                    // back, no new window is made, so every key of a rapid A B A B keeps reaching this window.)
                    if (GamePopup.takeReopenInPlace(winToken)) {
                        if (QaTrace.on) android.util.Log.e("VoltcapQA", "win reopen in place")
                        closingFlag[0] = false
                        shrinking = false
                        openedAt[0] = android.os.SystemClock.uptimeMillis()
                        GamePopup.opened(winToken)
                        openSeq++
                        return@launch
                    }
                    // (529s, KONKR frames pk529s10: the box's sprite was missing for one frame as the window went - the home
                    // copy follows grow a frame late (snapshotFlow) and the flying copy left with the window. The landed
                    // sprite is handed over first: the home copy is drawn for one frame under the flying one, same place.)
                    if (spriteFlight || tvFlight) { closedHandOver[0] = true; pickupHandBack(); androidx.compose.runtime.withFrameNanos { } }
                    closeNow()
                }
            }
        } else if (piece == null || !motion.started) closeNow()
        else if (!motion.closing) {
            motion.closing = true
            inspectScope.launch {
                if (fullInspect) launch { grow.animateTo(0f, tween(420, delayMillis = 80, easing = FastOutSlowInEasing)) }
                motion.close(fullInspect)
                // (678p, D333: the piece back at its place with an A pending - it comes out again in this same window.)
                if (GamePopup.takeReopenInPlace(winToken)) {
                    if (QaTrace.on) android.util.Log.e("VoltcapQA", "win reopen in place (piece)")
                    motion.closing = false
                    motion.started = false
                    closingFlag[0] = false
                    openedAt[0] = android.os.SystemClock.uptimeMillis()
                    GamePopup.opened(winToken)
                    openSeq++
                    return@launch
                }
                if (MediaInspect.key == g.stableKey) MediaInspect.key = null
                closeNow()
            }
        }
    }
    // (v0.6.66: the home screen's B reaches this close while the window isn't taking keys yet.)
    val closeLatest by rememberUpdatedState(close)
    DisposableEffect(g.stableKey) {
        val hook: () -> Unit = { closeLatest() }
        GamePopup.requestClose = hook
        onDispose { if (GamePopup.requestClose === hook) GamePopup.requestClose = null }
    }
    // (However it closes — Play, Details, the options… — the carousel gets its games back.)
    val mySeq = remember(g.stableKey) { MediaInspect.forceSeq }
    DisposableEffect(g.stableKey) {
        val k = g.stableKey
        onDispose {
            if (motion.started) { MediaInspect.amount.floatValue = 0f; MediaInspect.hold.value = false }
            if (MediaInspect.key == k) MediaInspect.key = null
            // (Update 274: the menu's Inspect… is for this opening only — unless a newer one was asked for meanwhile.)
            if (MediaInspect.force == k && MediaInspect.forceSeq == mySeq) { MediaInspect.force = null; MediaInspect.testShell = null; MediaInspect.testPose = null; MediaInspect.testArt = null; MediaInspect.testTitle = null }
        }
    }
    // (529o: whether a control inside the window has the focus - read by the controller re-home below, no recomposition.)
    val focusSeen = remember(g.stableKey) { booleanArrayOf(false) }
    com.shelf.launcher.ui.ScaledDialog(
        onDismissRequest = close,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) { WithTestScale {
        ImmersiveDialogWindow()
        val achKeys = remember { arrayOfNulls<(androidx.compose.ui.input.key.KeyEvent) -> Boolean>(1) }
        // (v0.6.66, D135: an A pressed inside the window is the window's own — a Play click after it is real.)
        androidx.compose.foundation.layout.Box(Modifier.noteInput().onPreviewKeyEvent { e ->
            if (QaTrace.on) android.util.Log.e("VoltcapQA", "winkey ${e.nativeKeyEvent.keyCode} ${e.type}")
            // (682aq8, D391: keys pressed in the game window are input too - the window's dialog never passes them through the
            // activity, so after half an hour of D-pad in a window the home behind it had dimmed to black as if left alone.)
            HomeIdle.poke()
            if (!closingFlag[0] && achKeys[0]?.invoke(e) == true) return@onPreviewKeyEvent true // (899: X / Y on the achievements page)
            if (UnlockMoment.key(e)) return@onPreviewKeyEvent true // (831: any button skips the new unlocks playing over the window)
            // v0.6.66 popup polish (Odin, Twin desk, A B A B at 120 ms): the second A came down while the window flew back, but
            // a button clicks on release and the window was gone by then — the open-again was lost and the last B fell on the
            // home screen (it opened the category screen). While closing, A asks for it again on its press; its release is
            // then the home screen's orphan (HomeKeyGuard), never a Play click in the window that opens again.
            if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && HomeKeyGuard.isOpenKey(e.key) && closingFlag[0]) {
                GamePopup.askAgain(winToken, g); HomeKeyGuard.aDown = true
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "win reopen on press")
                return@onPreviewKeyEvent true
            }
            // (…and a B on its press while it still flies back takes that open-again back: its release comes after the window
            // is gone, so it never reached anything — A B A B left the window open again, and the next A started the game.)
            if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && closingFlag[0] &&
                (e.key == androidx.compose.ui.input.key.Key.ButtonB || e.key == androidx.compose.ui.input.key.Key.Back)) {
                if ((GamePopup.reopenRequested || GamePopup.reopenGame != null) && QaTrace.on) android.util.Log.e("VoltcapQA", "win reopen cancelled")
                GamePopup.cancelAgain(winToken)
                return@onPreviewKeyEvent true
            }
            if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && HomeKeyGuard.isOpenKey(e.key)) HomeKeyGuard.aDown = false
            // Update 487 (D265): L2 / R2 turn the open window's story (Twin hinge window) when it has pages.
            if (WinStory.pager != null && !closingFlag[0]) {
                if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) { if (WinStory.key(e.key)) return@onPreviewKeyEvent true }
                else if (e.key == androidx.compose.ui.input.key.Key.ButtonL2 || e.key == androidx.compose.ui.input.key.Key.ButtonR2) return@onPreviewKeyEvent true
            }
            false
        }.onFocusChanged { focusSeen[0] = it.hasFocus }) {
        val playFocus = remember { FocusRequester() }
        // (Update 233, #120: opened with a button after a touch — leave Android's touch mode first, so Play is lit at once
        // and the first ◀ / ▶ moves; it only lit Play, and A, ▶, A started the game.)
        val keyView = androidx.compose.ui.platform.LocalView.current
        LaunchedEffect(Unit) { kotlinx.coroutines.delay(20); KeyInput.leaveTouchMode(keyView) }
        // (529m, KONKR k529l3 with the QA trace: after a tap on an Achievements row, R1 / L1 / A reached nothing - no "winkey"
        // at all - until B closed the window. Android's touch mode took the focus from the window's view, which is not focusable
        // in touch mode, so the controller's buttons had nowhere to go. The window's view keeps its focus through a touch now;
        // touch itself is unchanged.)
        androidx.compose.runtime.DisposableEffect(keyView) {
            val was = keyView.isFocusableInTouchMode
            keyView.isFocusableInTouchMode = true
            onDispose { keyView.isFocusableInTouchMode = was }
        }
        // Update 122: always opens on Play / Continue. The window can take a moment to get the focus
        // (from a touch, or picked on the second screen): ask again until something in it has the focus.
        var focusInside by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            // (Update 125: the first three asks always go to Play — something else in the window, e.g. an icon, could
            // take the focus first, and then Play was never picked.)
            // (Update 347: one more ask a second later — a window opened while the app was taking its focus back could
            // still have nothing lit after 1.5 s.)
            for ((n, wait) in longArrayOf(60, 140, 250, 400, 700, 1000).withIndex()) {
                kotlinx.coroutines.delay(wait)
                if (focusInside && n >= 3) break
                runCatching { playFocus.requestFocus() }
            }
        }
        // Update 129: the popup's own window can get the key focus only after those asks (opened with A, from the second
        // screen, or a slow handheld) — then Play wasn't lit until another press. Ask once more the moment it gets it.
        val windowInfo = androidx.compose.ui.platform.LocalWindowInfo.current
        var askedOnFocus by remember { mutableStateOf(false) }
        LaunchedEffect(windowInfo.isWindowFocused) {
            if (windowInfo.isWindowFocused && !askedOnFocus) {
                askedOnFocus = true
                KeyInput.leaveTouchMode(keyView) // (Update 233, #120)
                kotlinx.coroutines.delay(30)
                runCatching { playFocus.requestFocus() }
            }
        }
        LaunchedEffect(g.stableKey) { onNeedMedia(g) }
        // (Update 285: the Inspect button is gone once the piece is out — the D-pad back onto Play.)
        LaunchedEffect(askedInspect) { if (askedInspect) { kotlinx.coroutines.delay(80); runCatching { playFocus.requestFocus() } } }
        // Update 125: the picture, the details, the options and the achievements are pages of the same window.
        // (682j: the page change hands the focus over in the same event - WinPageFlow.PageHandoff.)
        val handoff = remember { PageHandoff() }
        val pageBox = remember { HandoffPage(WinPage.MAIN, handoff) }
        pageBox.own = nativePages(scene) || tvRect != null
        var page by pageBox
        // (Popup motion work: the control that opened the current page - B comes back onto it. Shared with SceneBody.)
        // ([1], 682j: the picture's Details key - where a return lands when the page's own key isn't on the picture.)
        val pageOpener = remember(g.stableKey) { arrayOfNulls<FocusRequester>(2) }
        val pageOpeners = remember(pageOpener) { PageOpeners(pageOpener) }
        val details = page != WinPage.MAIN
        val listFocus = remember { FocusRequester() }
        androidx.activity.compose.BackHandler(enabled = details) { page = WinPage.MAIN }
        // (529o, #15 queue 1 - KONKR tf529a with the QA trace: after a tap on an Achievements row nothing in the window had the
        // focus - Compose drops it on a touch - so R1 / L1 / A went nowhere ("winkey" 0) until a D-pad press, which Android eats
        // to leave touch mode. A controller button that finds nothing lit now leaves touch mode, puts the focus where a page
        // change puts it (Play on the first page, the first row on the others) and R1 / L1 / R2 / L2 are then delivered there,
        // so the page turns at once. A, Start, X, Y and the D-pad only light that control: a press that finds nothing lit never
        // clicks Play. B and touch are unchanged.)
        val pageNow by androidx.compose.runtime.rememberUpdatedState(page)
        val winFocusManager = androidx.compose.ui.platform.LocalFocusManager.current
        androidx.compose.runtime.DisposableEffect(keyView) {
            val again = booleanArrayOf(false)
            val rehome = androidx.core.view.ViewCompat.OnUnhandledKeyEventListenerCompat { v, ev ->
                val code = ev.keyCode
                // (682aq5 diagnostics, QA app only: a D-pad press nothing in the window took)
                if (ev.action == android.view.KeyEvent.ACTION_DOWN && code in NAV_KEYS && com.shelf.launcher.data.QaVariant.isolatedNow)
                    android.util.Log.e("VoltcapQA", "win unhandled ${android.view.KeyEvent.keyCodeToString(code)} seen=${focusSeen[0]} focus=${v.findFocus()?.javaClass?.simpleName}")
                if (again[0] || focusSeen[0] || closingFlag[0] || ev.action != android.view.KeyEvent.ACTION_DOWN || ev.repeatCount > 0 ||
                    code !in WIN_REHOME_LIGHT && code !in WIN_REHOME_DELIVER) return@OnUnhandledKeyEventListenerCompat false
                KeyInput.lastWasKey = true
                if (v.isInTouchMode) runCatching { v.requestFocusFromTouch() }
                val first = if (pageNow == WinPage.MAIN) playFocus else listFocus
                val lit = runCatching { first.requestFocus() }.getOrNull() == true ||
                    runCatching { playFocus.requestFocus() }.getOrNull() == true ||
                    runCatching { winFocusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) }.getOrNull() == true
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "win refocus $code lit=$lit")
                if (!lit) return@OnUnhandledKeyEventListenerCompat false
                if (code in WIN_REHOME_DELIVER) { again[0] = true; try { v.dispatchKeyEvent(ev) } finally { again[0] = false } }
                true
            }
            androidx.core.view.ViewCompat.addOnUnhandledKeyEventListener(keyView, rehome)
            onDispose { androidx.core.view.ViewCompat.removeOnUnhandledKeyEventListener(keyView, rehome) }
        }
        val winStatus = WinStatus(syncView, onSync, onSyncSetUp)
        val hasTrophies = state.raAchievementDetails[g.stableKey].orEmpty().isNotEmpty()
        // Update 202: a Manual button beside the window's small icons, only for a game that has a manual.
        val hasManual = rememberHasManual(g)
        // 899: X shows the next lot from anywhere on the page - the light waits at the hand-over's holder while the rows change and stands on the
        // first of the new ones; Y is the page's Full list key.
        val achTurn = remember { androidx.compose.runtime.mutableIntStateOf(0) }
        val showAch = {
            val all = state.raAchievementDetails[g.stableKey].orEmpty()
            if (winAchShows(all).size > 1) {
                handoff.hold()
                Features.winTrophyOrder.value = nextWinAchShow(all, trophyOrderFor(all, Features.winTrophyOrder.value))
                achTurn.intValue++
            }
        }
        val fullList = { WinAchAt.openOn(g.stableKey); onAchievements() }
        androidx.compose.runtime.SideEffect { achKeys[0] = keys@{ e ->
            if (pageNow != WinPage.TROPHIES || e.key != androidx.compose.ui.input.key.Key.ButtonX && e.key != androidx.compose.ui.input.key.Key.ButtonY) return@keys false
            if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount == 0 && !handoff.holding) { if (e.key == androidx.compose.ui.input.key.Key.ButtonX) showAch() else fullList() }
            true
        } }
        LaunchedEffect(achTurn.intValue) {
            if (achTurn.intValue == 0) return@LaunchedEffect
            repeat(2) { androidx.compose.runtime.withFrameNanos { } }
            lightFirstAch(listFocus, winFocusManager)
            if (handoff.focused) runCatching { winFocusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) }
            handoff.release { keyView.dispatchKeyEvent(it) }
        }
        androidx.compose.runtime.DisposableEffect(g.stableKey) { WinAchAt.last = null; onDispose { } }
        val extras = WinExtras(
            plan,
            onOptions = { if (options.isNotEmpty()) page = WinPage.OPTIONS else onOptions() },
            // (Update 127: on the Cross menu the achievements open as the menu's own column, CrossTrophies.kt.)
            onAchievements = { if (hasTrophies && !crossTrophiesOn(layout)) page = WinPage.TROPHIES else onAchievements() },
            onSync = onSync,
            onFullAchievements = fullList,
            onAchShow = showAch,
            onLoadComments = onLoadComments,
            onManual = if (hasManual) ({ com.shelf.launcher.data.ManualLinks.open?.invoke(g); Unit }) else null,
            // (Update 285: only while no piece is out — not for apps, nor on the TV room's set / from the other screen.)
            onInspect = if (piece == null && tvRect == null && g.sourceType != com.shelf.launcher.data.SourceType.APP) ({
                MediaInspect.testShell = null; MediaInspect.testPose = null; MediaInspect.testArt = null; MediaInspect.testTitle = null
                MediaInspect.force = g.stableKey
                askedInspect = true
            }) else null
        )
        // (673b, QA only: `--es voltcap_test_wininspect on` presses this window's Inspect as its own key does - the Inspect trips'
        // recordings, pickup529.sh THEN=inspect.)
        val qaInspect = TestHooks.winInspect.value
        LaunchedEffect(qaInspect) {
            if (qaInspect == true) {
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "win inspect asked available=${extras.onInspect != null} scene=$scene")
                extras.onInspect?.invoke()
            }
            if (qaInspect != null) TestHooks.winInspect.value = null
        }
        // (682s, QA only: `--es voltcap_test_winpage details|options|trophies` turns to that page as its own button does -
        // Options / Achievements through the same callbacks, so a window without the page does what its button does.)
        val qaPage = TestHooks.winPage.value
        LaunchedEffect(qaPage) {
            when (qaPage) {
                null -> return@LaunchedEffect
                WinPage.OPTIONS -> extras.onOptions()
                WinPage.TROPHIES -> extras.onAchievements()
                else -> page = qaPage
            }
            TestHooks.winPage.value = null
        }
        // Turning the window over swaps the buttons: the D-pad's place goes back to Play (the button it was on may be gone),
        // or to the first row of the options / achievements.
        var turned by remember { mutableStateOf(false) }
        // (Popup motion work: one rule, WinPageFlow.pageFocusTarget. Back on the first page the opener is asked first - it used to
        // be Play at 60 ms and the opener at 120 ms, so Play was lit for a moment and a quick A after B started the game. A layout
        // window that draws its own pages keeps the leaving page inert and without requesters, so the new page's focus is asked
        // at once - no ignored first press while the pages move.)
        // (682j: the hand-over's holder - invisible, it can only take the focus while a page change holds it.)
        androidx.compose.foundation.layout.Box(Modifier.size(0.dp)
            .focusProperties { canFocus = handoff.holding }
            .focusRequester(handoff.focus)
            .onFocusChanged { handoff.focused = it.isFocused }
            .onKeyEvent { handoff.keep(it.nativeKeyEvent) }
            .focusable())
        LaunchedEffect(page, pageBox.turns.intValue) {
            if (!turned) { turned = true; return@LaunchedEffect }
            val opener = pageOpener[0]
            // (682ar: whether the focus ends on Play - then the confirm presses kept while the page changed are not handed to it)
            var onPlay = false
            when (pageFocusTarget(page, opener != null, ownDetails = nativePages(scene) || tvRect != null)) {
                PageFocus.LIST -> {
                    // (A native page's leaving copy holds no requester and is inert: no wait for it - Phase 2, WinFocusRoboTest: the
                    // 60 ms left nothing lit for 4 frames and an L1 / R1 in them was lost. The shared page still waits for its own.)
                    if (!nativePages(scene)) kotlinx.coroutines.delay(60)
                    // (899: the achievements page opens on its first achievement - its order key is one Up away.)
                    if (!(if (page == WinPage.TROPHIES) lightFirstAch(listFocus, winFocusManager) else focusWhenAttached(listFocus))) { onPlay = true; runCatching { playFocus.requestFocus() } }
                }
                PageFocus.OPENER -> {
                    pageOpener[0] = null
                    // (682j: when the page's own key isn't on the picture - Options behind More, an icon the layout doesn't draw -
                    // the return lands on the picture's Details key, still not Play: B / L1 / R1 then A never starts the game.)
                    if (!focusWhenAttached(opener!!) && pageOpener[1]?.let { it !== opener && focusWhenAttached(it, 3) } != true) {
                        onPlay = true; runCatching { playFocus.requestFocus() }
                    }
                }
                PageFocus.PLAY -> {
                    if (!nativePages(scene)) kotlinx.coroutines.delay(60) // (as LIST: no wait on a native page)
                    onPlay = true
                    if (!focusWhenAttached(playFocus)) runCatching { playFocus.requestFocus() }
                }
            }
            // (682j: the new page has its control lit - the presses kept while the pages changed go to it, in order.)
            // (nothing was lit - the next control takes it, which may be Play: no kept confirm press for it either)
            if (handoff.focused) { onPlay = true; runCatching { winFocusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Next) } }
            handoff.release(onPlay) { keyView.dispatchKeyEvent(it) }
        }
        var target by remember { mutableStateOf<Rect?>(null) }
        // Update 400: a storage layout's window without a piece of its own (Game shelf, Console stack, Card binder, Record crate)
        // still grows out of the case that was picked and goes back into its slot, whatever Info is set to: [cardFlight].
        // Update 507: the layout's own popup motion (Follow layout / Instant), no longer the game's info setting.
        val anim = layoutMotion || cardFlight
        // (Update 330: Orbit deck's disc leaves the orbit and comes forward on its own, the window opening round it — the
        // scene draws that flight (WinScenes.kt OdFlyingDisc); the window itself isn't scaled out of the disc. Its disc
        // on the orbit fades as the flying one takes over, and back as it lands.)
        val discFlight = scene == WinScene.ORBIT_TERMINAL && piece == null && origin != null && origin.top != Float.MAX_VALUE && anim
        if (scene == WinScene.TWIN_HINGE) {
            // Update 507: the Twin layouts' other screen dims with the window (TwinSecondScreen), and back as it closes.
            LaunchedEffect(Unit) { androidx.compose.runtime.snapshotFlow { grow.value }.collect { TwinScreens.popupReveal.floatValue = it.coerceIn(0f, 1f) } }
            DisposableEffect(Unit) { onDispose { TwinScreens.popupReveal.floatValue = 0f } }
        }
        if (discFlight || cardFlight || caseFlight || spriteFlight || tvFlight) {
            LaunchedEffect(Unit) {
                MediaInspect.key = g.stableKey
                // (Update 507: the flying case IS the home's case — its copy at home is gone and back only once the case has
                // landed; a cross-fade showed two cases on the way.)
                // (Shelf flash work, 12 Nov: gone from the frame the flying copy is drawn - placed, its scan in - not from the
                // reveal's first frame: CaseFlightGate. At most MAX_WAIT_MS, then it flies with the shelf's plain case.)
                if (caseFlight) {
                    CaseFlightGate.hold(winToken)
                    launch { kotlinx.coroutines.delay(CaseFlightGate.MAX_WAIT_MS); CaseFlightGate.release(winToken) }
                }
                // (529s: the flying copy is hidden at home only once the window has drawn it - the window can take a few
                // frames to show (KONKR pk529s12: the case was gone for 4 frames before its flying copy appeared).)
                androidx.compose.runtime.snapshotFlow { Triple(grow.value, CaseFlightGate.ready.value, PickupStage.drawn) }.collect { (gv, ready, drawn) ->
                    MediaInspect.amount.floatValue = if (caseFlight) caseHomeHiddenGated(gv, ready) else if ((spriteFlight || tvFlight) && originLayer != null) return@collect /* (set on the trip's own frames: pickupFrame) */ else if (spriteFlight || tvFlight) caseHomeHidden(gv) else gv.coerceIn(0f, 1f)
                }
            }
            DisposableEffect(Unit) { onDispose { MediaInspect.amount.floatValue = 0f; CaseFlightGate.release(winToken); if (MediaInspect.key == g.stableKey) MediaInspect.key = null } }
        }
        LaunchedEffect(target != null, openSeq) {
            if (target == null) return@LaunchedEffect
            // (Shelf flash work: a case flight opens once the flying case is drawn - CaseFlightGate, at most its MAX_WAIT_MS -
            // so its first frame is the case where it was, not a jump along its way.)
            if (caseFlight && anim) androidx.compose.runtime.snapshotFlow { CaseFlightGate.ready.value }.first { it }
            // (529s: the trip starts from the frame the flying copy is drawn at home, at most PICKUP_WAIT_MS.)
            if (spriteFlight && originLayer != null) { pickupSettle(); MediaInspect.pickupReveal = grow.asState() }
            // (529t: the sleeve's trip and turn over an even curve - LinearOutSlowIn put the whole trip and turn in its first ~130 ms
            // (Flip 2 frames pkf529u: the front jumped to edge-on in one frame).)
            if (!anim) grow.snapTo(1f) else if (sleeveFlip) grow.animateTo(1f, tween(SLEEVE_FLIP_OPEN_MS, easing = FastOutSlowInEasing)) { pickupFrame(value) } else grow.animateTo(1f, tween(if (discFlight) 620 else pickupFlightMs(sceneOpenMs(scene), caseFlight, spriteFlight, open = true), easing = if (scene == WinScene.TERM_RUN || scene == WinScene.CAMERA_MENU || scene == WinScene.ARCADE_MENU) LinearEasing
                else if (caseFlight || spriteFlight) androidx.compose.animation.core.LinearOutSlowInEasing else FastOutSlowInEasing)) { if (spriteFlight && originLayer != null) pickupFrame(value) }
        }
        // Update 506 (motion polish, device finding: Cross menu's second movement after closing; Case Flow still fading with
        // Motion = Off): the dialog's own platform window dimmed what's behind it and faded in / out on the system's clock,
        // outside Voltcap's motion level and after the scene had already gone. The dim is now drawn here (the same amount, see
        // winSysDim) with the window's own reveal, and the system's window fade is off whenever the window animates itself or
        // motion is Off — one movement, closing ends when the scene does, and Off is immediate.
        val dlgView = LocalView.current
        var sysDim by remember { mutableStateOf(0f) }
        // (Update 507: Popup windows › Instant also means no system fade — the layout's own window opens and closes at once.)
        val ownMotion = anim || MotionLevel.scaleFactor == 0f || ((scene != null || piece != null) && !MotionPrefs.popup())
        DisposableEffect(dlgView, ownMotion) {
            val win = (dlgView.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
            if (win != null) runCatching {
                sysDim = winSysDim(win.attributes.flags, win.attributes.dimAmount)
                win.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                if (ownMotion) win.setWindowAnimations(0)
                if (QaTrace.on) android.util.Log.e("VoltcapQA", "win sysdim=$sysDim ownMotion=$ownMotion")
            }
            onDispose { }
        }
        // Update 162: the piece's place beside the window's parts (window px), known after the first layout; it comes
        // out once that's known, and the right stick turns it.
        var slot by remember { mutableStateOf<Rect?>(null) }
        // (673b: lifted where it stands - its place a little bigger round its home place, room for the case's hint under it.)
        val hintPx = with(androidx.compose.ui.platform.LocalDensity.current) { 40.dp.toPx() }
        if (inPlace) LaunchedEffect(Unit) {
            val o = origin ?: return@LaunchedEffect
            slot = inPlaceSlot(o, if (piece?.kind == InspectKind.DISC) IN_PLACE_DISC_GROW else IN_PLACE_CASE_GROW,
                if (piece?.kind == InspectKind.BOX && piece.content != null) hintPx else 0f, keepRight = scene == WinScene.DISC_PANEL)
        }
        if (piece != null) {
            InspectStick(motion)
            // (Update 162 (review): keyed on the motion too — another game shown in the open window gets its own.)
            LaunchedEffect(slot != null, motion, openSeq) {
                if (slot == null) return@LaunchedEffect
                // Update 400: the cover is in memory before the case flies (else it flew as a blank slab and the picture popped in).
                if (fullInspect && piece.kind == InspectKind.BOX && piece.front is String) {
                    val t0 = android.os.SystemClock.uptimeMillis()
                    while (!motion.artReady && android.os.SystemClock.uptimeMillis() - t0 < 450L) kotlinx.coroutines.delay(16)
                }
                MediaInspect.key = g.stableKey
                motion.open(inspectScope, fullInspect, spin = inspectTurn, awaitDrawn = inPlace) // (Update 164: the turn too on Lite, with Full animations on Lite; 673b: in place - its home copy goes once it is drawn)
            }
        }
        androidx.compose.runtime.CompositionLocalProvider(LocalWinStatus provides winStatus) {
        // (Update 506: the platform dim, now the window's own — it comes and goes with the reveal; read while drawing. Disc station's
        // window opens beside the player, which stays in view: its own veil is the whole dim there.)
        if (sysDim > 0f && scene != WinScene.DISC_PANEL && !(scene == WinScene.INDEX_CARD && layout == HomeLayout.COVERDETAILS)) Box(Modifier.fillMaxSize().drawBehind {
            val k = grow.value.coerceIn(0f, 1f) * (if (piece != null && !inPlace) flightVeil(motion.lift.floatValue) else 1f)
            drawRect(Color.Black.copy(alpha = sysDim * k))
        })
        if (tvRect != null) {
            // On the TV: the room stays lit round it, the window fills the set's screen, switching on like an old TV.
            LaunchedEffect(openSeq) { if (!anim && !tvFlight) grow.snapTo(1f) else if (tvFlight) { pickupSettle(); MediaInspect.pickupReveal = grow.asState(); grow.animateTo(1f, tween(TV_FLIGHT_OPEN_MS, easing = LinearEasing)) { pickupFrame(value) } } else grow.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
            val d = androidx.compose.ui.platform.LocalDensity.current
            // (529s: with the case going in, B / a tap outside run the trip back first - [close].)
            val onClose: () -> Unit = if (tvFlight) close else onClose
            // (The set switching on: all of the reveal, or - with the case going in - its second half, once the case is in.)
            val tvOn: () -> Float = if (tvFlight) ({ tvSetOn(grow.value) }) else ({ grow.value })
            // (P2 / 681g: L1 / R1 walk the set's teletext pages wherever the D-pad is - on the picture's keys under the set too.)
            val tvPagesCtx = with(d) { tvSceneCtx(look, g, state, backdrop, cover, page, { page = it }, playFocus, listFocus, onClose, extras, options, tvRect.width.toDp(), tvRect.height.toDp(), openers = pageOpeners) }
            BoxWithConstraints(Modifier.fillMaxSize().nativeBumpers(tvPagesCtx).then(if (tvFlight) Modifier.drawBehind { drawRect(Color.Black.copy(alpha = 0.35f * grow.value.coerceIn(0f, 1f))) } else Modifier.background(Color.Black.copy(alpha = 0.35f))).pointerInput(Unit) { detectTapGestures { onClose() } }) {
                with(d) {
                    // Update 125: the name and the buttons go under the set when there's room, so nothing covers the
                    // game's picture (they sat over its lower half, over the faces); over its foot only when there isn't.
                    val below = maxHeight - tvRect.bottom.toDp()
                    val outside = below >= 74.dp
                    // (682k: an armed removing row's confirmation - under the set when the panel is there, else on the set's masthead.)
                    // (682u, owner 18 Nov: "the TV popup collides with the figure standing in front of it" - permanent rule R27:
                    // a foreground character never covers a popup, its text or its keys. The figure stays where it stands in the
                    // painting, drawn in front as in the room; the window's text and keys keep out of its corner and the panel
                    // under the set starts past it. No movement, no disappearing - the room is unchanged when the window closes.)
                    val keep = TvScreen.front?.let { tvFrontKeepOut(tvRect.width, tvRect.height, it, 6.dp.toPx()) }
                    val tvConfirm = remember(g.stableKey) { NativeConfirm() }
                    val tvRoom = remember(tvConfirm, outside) { TvConfirmRoom(tvConfirm, underSet = outside) }
                    Box(
                        Modifier.offset(tvRect.left.toDp(), tvRect.top.toDp()).size(tvRect.width.toDp(), tvRect.height.toDp())
                            .graphicsLayer { val k = tvOn(); scaleY = 0.04f + 0.96f * k; scaleX = 0.6f + 0.4f * k; alpha = maxOf((k * 3f).coerceAtMost(1f), if (tvFlight) PREWARM_ALPHA else 0f) }
                            .clip(RoundedCornerShape(10.dp)).background(Color.Black)
                            .pointerInput(Unit) { detectTapGestures { } }
                            .onFocusChanged { if (it.hasFocus) focusInside = true }
                    ) {
                        Box(Modifier.fillMaxSize().padding(start = (keep?.screenStart ?: 0f).toDp())) {
                            androidx.compose.runtime.CompositionLocalProvider(LocalPageOpeners provides pageOpeners, LocalTvConfirm provides tvRoom) { TvWindowBody(look, g, state, backdrop, cover, page, { page = it }, playFocus, listFocus, onClose, onPlay, onFullDetails, extras, options, controlsInside = !outside) }
                        }
                    }
                    val panelStart = keep?.panelStart ?: -6.dp.toPx()
                    if (outside) Box(
                        Modifier.offset(tvRect.left.toDp() + panelStart.toDp(), tvRect.bottom.toDp() + 8.dp).width(tvRect.width.toDp() + 6.dp - panelStart.toDp())
                            .graphicsLayer { alpha = tvOn().coerceIn(0f, 1f) }
                            .clip(RoundedCornerShape(12.dp)).background(Color(0xFF15161A).copy(alpha = 0.94f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .pointerInput(Unit) { detectTapGestures { } }
                            .onFocusChanged { if (it.hasFocus) focusInside = true }
                            .padding(8.dp)
                    ) {
                        androidx.compose.foundation.layout.Column {
                            TvConfirmStrip(tvRoom, page)
                            androidx.compose.runtime.CompositionLocalProvider(LocalPageOpeners provides pageOpeners) { TvControls(look, g, page, { page = it }, playFocus, onClose, onPlay, onFullDetails, extras, roomy = tvRect.width.toDp() > 380.dp) }
                        }
                    }
                    // (682u: the figure in front of the set, as in the room - over the window's black screen, dimmed as the room is.)
                    TvScreen.front?.let { fr -> TvFrontFigure(Rect(tvRect.left + fr.left, tvRect.top + fr.top, tvRect.left + fr.right, tvRect.top + fr.bottom)) {
                        0.35f * (if (tvFlight) grow.value.coerceIn(0f, 1f) else 1f) } }
                    // (529s: the case on its way into the set and back.)
                    if (tvFlight && originLayer != null && origin != null) TvCaseFlyer(origin, tvRect, originLayer) { grow.value }
                }
            }
        } else Box(Modifier.fillMaxSize().onPreviewKeyEvent { e ->
            // Update 189: a click of the right stick (which turns the piece) opens / closes its case.
            val pc = piece
            val code = e.nativeKeyEvent.keyCode
            if (pc != null && (code == android.view.KeyEvent.KEYCODE_BUTTON_THUMBR || code == android.view.KeyEvent.KEYCODE_BUTTON_THUMBL)) {
                // (Update 199: a cartridge, disc or 3D piece turns once round instead.)
                // (Update 200: either stick's click, acted on as it goes down — one click a step: open, take out, put back
                // and shut. It took two clicks.)
                if (e.nativeKeyEvent.action == android.view.KeyEvent.ACTION_DOWN && e.nativeKeyEvent.repeatCount == 0) {
                    if (pc.kind == InspectKind.BOX) motion.stickClick(inspectScope, pc.content != null) else motion.spinOnce(inspectScope)
                }
                true
            } else false
        }) {
          Box(
            Modifier.fillMaxSize()
                // Update 403: with a flying piece the veil (and the window) fade in WITH the flight (lift), not on their own clock:
                // `grow` starts at the first layout, the flight only after the piece's slot is known and its cover is in memory
                // (up to 450 ms), so the screen dimmed for ~8 frames before anything moved.
                // (Update 507: with the case flying back the window's content isn't faded — the case stays solid all the way to
                // its place; only the veil follows the reveal. The card beside it has its own staged fade.)
                .then(if (spriteFlight) Modifier.onGloballyPositioned { val p = it.positionInWindow(); if (p != pickupRootAt) pickupRootAt = p } else Modifier)
                .graphicsLayer { alpha = if (caseFlight || spriteFlight) 1f else grow.value.coerceIn(0f, 1f) * (if (piece != null && !inPlace) flightVeil(motion.lift.floatValue) else 1f) }
                .then((scene?.let { if (it == WinScene.TWIN_HINGE && layout == HomeLayout.TWIN_DESK) twinDeskVeil else if (it == WinScene.INDEX_CARD && layout == HomeLayout.COVERDETAILS) coverDetailsVeil else sceneVeilFor(it) /* (505: Shop / Bubbles in your wall's colours) */ } ?: look.veil).let { veil ->
                    if (caseFlight || spriteFlight) Modifier.drawBehind { drawRect(veil, alpha = grow.value.coerceIn(0f, 1f)) } else Modifier.background(veil)
                })
                .pointerInput(Unit) { detectTapGestures { close() } },
            contentAlignment = Alignment.Center
        ) {
            // (936: Cube menu's window stands in Cube menu's own room, over the whole screen.)
            if (scene == WinScene.CUBE_FACE) CubeWinRoom { if (caseFlight || spriteFlight) grow.value.coerceIn(0f, 1f) else 1f }
            // (937: and Circuit board's on its board.)
            if (scene == WinScene.CHIP_SHEET) CircuitWinRoom { if (caseFlight || spriteFlight) grow.value.coerceIn(0f, 1f) else 1f }
            BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 14.dp), contentAlignment = Alignment.Center) {
                val maxW = maxWidth
                val maxH = maxHeight
                if (piece != null && !inPlace) {
                    // Update 162: the piece's side, and the window's parts beside it (InspectLayout).
                    InspectLayout(
                        maxW, maxH, motion,
                        onSlot = { r -> if (r != slot) slot = r },
                        onPlaced = { r -> if (target == null) target = r },
                        onFocusIn = { focusInside = true }
                    ) { w, h ->
                        if (scene != null) androidx.compose.runtime.CompositionLocalProvider(LocalSceneLayout provides layout) { SceneBody(scene, look, g, state, cover, wide, backdrop, page, { page = it }, w, h, playFocus, listFocus, close, onPlay, onFullDetails, extras, options, pageOpener, closing = { motion.closing }) { motion.lift.floatValue } }
                        else androidx.compose.runtime.CompositionLocalProvider(LocalPageOpeners provides pageOpeners) { WindowBody(look, g, state, cover, wide, backdrop, page, { page = it }, w, h, playFocus, listFocus, close, onPlay, onFullDetails, extras, options) }
                    }
                } else Box(
                    Modifier
                        .onGloballyPositioned { if (target == null) target = it.boundsInWindow() }
                        .graphicsLayer {
                            val to = target
                            // (673b: Coverflow details' side panel keeps its own entrance - its big case marks itself as the
                            // origin only for Inspect's pull, the panel never grows out of it.)
                            val from = if (scene == WinScene.INDEX_CARD && layout == HomeLayout.COVERDETAILS) null else origin
                            val k = grow.value
                            if (to == null) { alpha = 0f; return@graphicsLayer }
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                            if (discFlight || caseFlight || spriteFlight || scene in SELF_MOVING_SCENES) {
                                // (Its scene flies the disc and opens the rest round it. Update 422: the screen-edge scenes —
                                // Cross options, Side drawer, Dock flyout — slide in from their own edge, not out of the card.)
                            } else if (from == null || !anim) {
                                val s = 0.86f + 0.14f * k
                                scaleX = s; scaleY = s
                            } else if (from.top == Float.MAX_VALUE) {
                                // From the second screen: up from below the main screen's bottom edge.
                                translationY = (1f - k) * (size.height * 0.9f + to.height)
                                val s = 0.7f + 0.3f * k
                                scaleX = s; scaleY = s
                            } else {
                                val s0x = (from.width / to.width).coerceIn(0.05f, 1f)
                                val s0y = (from.height / to.height).coerceIn(0.05f, 1f)
                                scaleX = s0x + (1f - s0x) * k
                                scaleY = s0y + (1f - s0y) * k
                                translationX = (from.center.x - to.center.x) * (1f - k)
                                translationY = (from.center.y - to.center.y) * (1f - k)
                                // (Update 330: File select — the file block turns over (StyleFileSelect's FileBlock turns
                                // its front away) and its back grows out into this: hidden for the first half, then turning
                                // in from edge-on.)
                                if (scene == WinScene.FILE_CARD) {
                                    val t = ((k - FILE_TURNED) / (1f - FILE_TURNED)).coerceIn(0f, 1f)
                                    alpha = if (k < FILE_TURNED) 0f else 1f
                                    rotationY = -90f * (1f - t)
                                    cameraDistance = 18f * density
                                    flatTextFor3d()
                                }
                            }
                        }
                        // Taps inside the window never close it.
                        .pointerInput(Unit) { detectTapGestures { } }
                        .onFocusChanged { if (it.hasFocus) focusInside = true }
                ) {
                    if (scene != null) androidx.compose.runtime.CompositionLocalProvider(LocalSceneOrigin provides (if (discFlight || caseFlight || spriteFlight) origin else null), LocalSceneOriginLayer provides (if (spriteFlight) originLayer else null)) {
                        androidx.compose.runtime.CompositionLocalProvider(LocalSceneLayout provides layout) { SceneBody(scene, look, g, state, cover, wide, backdrop, page, { page = it }, maxW, maxH, playFocus, listFocus, close, onPlay, onFullDetails, extras, options, pageOpener, closing = { shrinking }) { grow.value } }
                    }
                    else androidx.compose.runtime.CompositionLocalProvider(LocalPageOpeners provides pageOpeners) { WindowBody(look, g, state, cover, wide, backdrop, page, { page = it }, maxW, maxH, playFocus, listFocus, close, onPlay, onFullDetails, extras, options) }
                }
            }
            // (529s: the picked object's trip, drawn here from the window's first frame - PickupOverlay.)
            if (spriteFlight && origin != null && originLayer != null) Box(Modifier.matchParentSize()) { PickupOverlay(origin, originLayer, { pickupRootAt }) { grow.value } }
          }
            // Update 162: the piece itself, over the window (it flies from its card to its side and back).
            // (Update 471, owner review: "Tap the case to open it" sat under the case while its window was already open beside
            // it — the hint now only comes with Inspect asked for, not with a window that opens by taking the case out.)
            if (piece != null) MediaInspectPiece(piece, motion, slot, hereDisplay, hint = askedInspect)
        }
        // (831: new unlocks play here too, over the window's own achievements page.)
        WindowUnlockMoment(g, state.raAchievementDetails[g.stableKey].orEmpty(), onPage = page == WinPage.TROPHIES)
        }
    }
    } }
}

/** File select: how far the window is out when its block has turned edge-on (under it the block shows, over it the window). */
internal const val FILE_TURNED = 0.42f

/** Update 347: how long after the window opens Play starts accepting a press (see GameWindow). */
internal const val PLAY_GUARD_MS = 450L

/** The plain / TV windows' opener names (PageOpeners). */
internal const val OPENER_DETAILS = "details"
internal const val OPENER_OPTIONS = "options"
internal const val OPENER_TROPHIES = "trophies"

internal fun playAllowed(sinceOpenMs: Long): Boolean = sinceOpenMs >= PLAY_GUARD_MS

/**
 * Update 347: how long a layout's own window takes to open / close — the ones that draw themselves in steps (the DOS box,
 * the camera's screen) a little longer, so their steps can be seen; everything else as before.
 */
internal fun sceneOpenMs(scene: WinScene?): Int = when (scene) {
    WinScene.TERM_RUN -> 560
    WinScene.ARCADE_MENU -> 440
    WinScene.CAMERA_MENU -> 420
    WinScene.MAG_PAGE, WinScene.BUBBLE_CARD, WinScene.CARD_BACK, WinScene.CUBE_FACE -> 400
    WinScene.PANEL_DETAIL, WinScene.BLADE_GUIDE -> 380
    // (Update 529: Night menu's panels come in layer after layer - the last command settles at the end of the reveal.)
    WinScene.NIGHT_STATUS -> 400
    else -> 320
}

/**
 * Update 508 (owner, GT78: "the case arrives in about 0.1 s"): the case flying out of Game shelf / Case stacks gets a journey
 * you can follow — 470 ms out (on a curve that starts moving at once: the GT78 spends its first ~100 ms building the
 * window, and an ease-in start then looked like the case standing still), 380 ms back (the card beside it is ready well inside that; Play stays guarded by
 * [PLAY_GUARD_MS] as before, and B closes at once from any point). Other windows keep their own times. Pure.
 */
internal fun caseFlightMs(base: Int, caseFlight: Boolean, open: Boolean): Int = if (!caseFlight) base else if (open) 470 else 380

/** 529s: Storage boxes' sprite trip (box → stand 520 ms, back 420 ms) - long enough to follow, as the cases' ([caseFlightMs]). Pure. */
internal fun pickupFlightMs(base: Int, caseFlight: Boolean, spriteFlight: Boolean, open: Boolean): Int =
    if (spriteFlight) (if (open) 520 else 420) else caseFlightMs(base, caseFlight, open)

internal fun sceneCloseMs(scene: WinScene?): Int = when (scene) {
    WinScene.FILE_CARD -> 340
    WinScene.ORBIT_TERMINAL -> 480
    WinScene.TERM_RUN -> 420
    WinScene.ARCADE_MENU -> 340
    WinScene.CAMERA_MENU, WinScene.BUBBLE_CARD -> 340
    WinScene.MAG_PAGE, WinScene.PANEL_DETAIL, WinScene.BLADE_GUIDE -> 300
    WinScene.NIGHT_STATUS -> 320
    else -> 260
}

/** Update 506: how much the dialog's platform window dimmed behind it (0 when it didn't) — drawn by the window itself now. */
internal fun winSysDim(flags: Int, dimAmount: Float): Float =
    if (flags and android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND != 0) dimAmount.coerceIn(0f, 1f) else 0f

/** Update 162: the window's parts are beside the inspected piece — no second disc / cartridge drawn among them. */
private val LocalWinInspect = androidx.compose.runtime.staticCompositionLocalOf { false }

/**
 * Update 162: the game window while its piece is out (MediaInspectView.kt): the piece's side ([onSlot]: its place, window
 * px) and the window's parts ([body], given their room) beside it, never over it — side by side, or the piece above on
 * a tall screen. The parts slide in as the piece comes out ([InspectMotion.lift]).
 */
@Composable
private fun InspectLayout(
    maxW: Dp, maxH: Dp, motion: InspectMotion, onSlot: (Rect) -> Unit, onPlaced: (Rect) -> Unit, onFocusIn: () -> Unit,
    body: @Composable (Dp, Dp) -> Unit
) {
    val gap = 14.dp
    val slotMod = Modifier.onGloballyPositioned { c -> onSlot(c.boundsInWindow()) }
    val bodyMod = Modifier
        .onGloballyPositioned { onPlaced(it.boundsInWindow()) }
        .graphicsLayer {
            val b = ((motion.lift.floatValue - 0.3f) / 0.7f).coerceIn(0f, 1f)
            alpha = b
            translationX = (1f - b) * 36.dp.toPx()
        }
        // Taps inside the window never close it.
        .pointerInput(Unit) { detectTapGestures { } }
        .onFocusChanged { if (it.hasFocus) onFocusIn() }
    if (maxW >= maxH * 0.95f) {
        val slotW = maxW * 0.4f
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(slotMod.width(slotW).fillMaxHeight())
            Spacer(Modifier.width(gap))
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Box(bodyMod) { CompositionLocalProvider(LocalWinInspect provides true) { body(maxW - slotW - gap, maxH) } }
            }
        }
    } else {
        val slotH = maxH * 0.38f
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(slotMod.fillMaxWidth().height(slotH))
            Spacer(Modifier.height(gap))
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(bodyMod) { CompositionLocalProvider(LocalWinInspect provides true) { body(maxW, maxH - slotH - gap) } }
            }
        }
    }
}

/**
 * Update 119: what the window shows besides its picture and buttons, and the small buttons' actions. Update 125: where
 * each part goes ([plan], this layout's own); the options and achievements turn the window to their page.
 */
private class WinExtras(
    val plan: Map<WinPart, WinSlot>, val onOptions: () -> Unit, val onAchievements: () -> Unit, val onSync: () -> Unit,
    /** The big achievement list (the button on the window's achievements page). */
    val onFullAchievements: () -> Unit = onAchievements,
    /** Update 132: loads an achievement's comments from RetroAchievements (shown under it on the achievements page). */
    val onLoadComments: (Int) -> Unit = {},
    /** Update 202: opens the game's manual (null: it has none — no Manual button). */
    val onManual: (() -> Unit)? = null,
    /** Update 285: brings the game's piece out to turn round (null: it's out already — no Inspect button). */
    val onInspect: (() -> Unit)? = null,
    /** 899: the achievements page shows the next lot - all, locked, unlocked, next up (X). */
    val onAchShow: () -> Unit = {}
) {
    fun has(p: WinPart) = (plan[p] ?: WinSlot.OFF) != WinSlot.OFF
    fun at(p: WinPart, slot: WinSlot) = (plan[p] ?: WinSlot.OFF) == slot
    /** Any of the text parts (facts, achievements, story) at [slot]. */
    fun textAt(slot: WinSlot) = at(WinPart.FACTS, slot) || at(WinPart.ACHIEVEMENTS, slot) || at(WinPart.DESCRIPTION, slot)
}

/**
 * Update 125: the window's buttons, Play / Continue always first (the D-pad starts on it), then the page's own: Details
 * and Back on the picture; Full details and Back on the details; the full list and Back on the achievements; Back on
 * the options.
 */
private fun winButtonItems(
    look: WinLook, page: WinPage, setPage: (WinPage) -> Unit, onClose: () -> Unit, onPlay: () -> Unit,
    onFullDetails: () -> Unit, extras: WinExtras,
    /** Phase 2: Details registers as the page's opener (B comes back onto it). */
    openers: PageOpeners? = null
): List<Triple<String, () -> Unit, Boolean>> {
    val rest: List<Pair<String, () -> Unit>> = when (page) {
        WinPage.MAIN -> listOf(look.details to { openers?.opened(OPENER_DETAILS); setPage(WinPage.DETAILS) }, look.back to onClose)
        WinPage.DETAILS -> listOf("Full details" to onFullDetails, "Back" to { setPage(WinPage.MAIN) })
        WinPage.TROPHIES -> listOf("Full list" to extras.onFullAchievements, "Back" to { setPage(WinPage.MAIN) })
        WinPage.OPTIONS -> listOf("Back" to { setPage(WinPage.MAIN) })
    }
    return listOf(Triple(look.play, onPlay, true)) + rest.map { (l, f) -> Triple(l, f, false) }
}

/**
 * The game's own disc / cartridge (its scan, else Voltcap's drawn one with its label), else its cover (update 119).
 * Update 122: a disc game shows its case with the disc half out of it by default (Home › Game window › Case with the disc).
 */
@Composable
private fun WinGameMedia(g: Game, state: LauncherUiState, cover: String?, modifier: Modifier) {
    val physical = state.physicalMedia[g.stableKey]
    val pick = mediaFor(g.platform, gameKey = g.stableKey)
    // Update 128: on your cartridge pack (Cartridges look) it's that cartridge, never its disc case or a disc scan.
    // (Update 200: the 3D cartridges looks' drawn shells count as custom pieces — the pre-rendered 3D models are retired.)
    val custom = pick?.platform?.let { isCustomPiece(it) } == true
    // (Update 286, Toni: "real cartridge artwork ignored for our custom ones" — Pokémon Silver's window showed the drawn
    // silver cartridge: every console's own authentic shell counts as a "custom piece" here, so a cartridge game never
    // showed its photo. The photo now follows the same rule as the cards: typedArtFor — a shell you picked for the game or
    // its console, Cartridges only and your pack still win; "Drawn only" still draws.)
    val realScan = realScanOf(com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC,
        typedArtFor(com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC, physical, null, g.platform, g.stableKey))
        ?.takeIf { physical?.any { p -> p.first == "Disc / cartridge" && p.second == it } == true }
    val tpl = MediaTemplates.of(g.platform)
    val caseOn = Features.gameWindowCase.state.value && tpl?.disc != null && tpl.box != null && pick != null && !custom
    Box(modifier, contentAlignment = Alignment.Center) {
        when {
            caseOn -> {
                val label = physical?.firstOrNull { it.first == "Disc label" }?.second
                val caseScan = BoxTexture.caseScan(physical, g.platform)
                val (front, frontIsBox) = boxFront(tpl!!.box!!, cover, caseScan)
                DiscInCase(
                    tpl, front, frontIsBox, label ?: cover, Modifier.fillMaxSize(),
                    realDisc = realScan.takeIf { !mediaShellsOn }, platform = g.platform,
                    // Update 202: the game's own spine on the case's side, as its closed case shows it (the Portal's
                    // game window showed the console's plain template spine instead).
                    realSpine = BoxTexture.realSpine(physical ?: HomeScans.map[g.stableKey], g.platform)
                )
            }
            pick != null && !mediaShellsOn && realScan != null ->
                AsyncImage(realScan, g.name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
            pick != null -> {
                val label = physical?.firstOrNull { it.first == "Disc label" }?.second
                MediaFocus(true) { PhysicalMedia(pick.shell, label ?: cover, Modifier.fillMaxSize(), platform = pick.platform, labelIsScan = label != null, caseCover = cover, title = g.name) }
            }
            // Update 202: the cover at its own shape (CoverAspects once it has loaded), as big as the place allows, filling
            // that box edge to edge (Crop, centred) — it was fitted into the square place (Fit), its rounded corners
            // clipping empty room instead of the art. Its file's flat strips trimmed (TrimMargins.kt).
            cover != null -> BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                val boxA = if (maxHeight.value > 0f && maxHeight.value.isFinite()) maxWidth / maxHeight else 0.7f
                val a = CoverAspects.of(cover) ?: 0.7f
                val cw = if (a >= boxA) maxWidth else maxHeight * a
                val ch = if (a >= boxA) maxWidth / a else maxHeight
                SlotImage(
                    rememberStyleArtRequest(cover, trim = true), g.name, contentScale = ContentScale.Crop, alignment = Alignment.Center,
                    onSuccess = { r -> r.painter.intrinsicSize.let { sz -> CoverAspects.note(cover, sz.width, sz.height) } },
                    modifier = Modifier.size(cw, ch).clip(RoundedCornerShape(8.dp))
                )
            }
        }
    }
}

/** Whether [platform]'s game shows as a case with its disc (a disc console with a case template). */
private fun discCaseFits(platform: String): Boolean = MediaTemplates.of(platform).let { it?.disc != null && it.box != null } &&
    mediaFor(platform).let { it != null && !isCustomPiece(it.platform) }

/** Facts, achievements and the story, as chosen (update 119). [descLines]: 0 = no story. */
@Composable
private fun WinInfo(
    look: WinLook, g: Game, state: LauncherUiState, extras: WinExtras, descLines: Int, ink: Color = look.ink, muted: Color = look.muted, center: Boolean = false,
    /** Update 125: only the parts placed here. */
    slot: WinSlot = WinSlot.INFO
) {
    val titles = LocalTitleOptions.current
    val meta = state.metadata[g.stableKey]
    val align = if (center) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
    val family = if (look.mono) FontFamily.Monospace else null
    Column(horizontalAlignment = if (center) Alignment.CenterHorizontally else Alignment.Start) {
        if (extras.at(WinPart.FACTS, slot)) {
            val facts = listOfNotNull(
                meta?.releaseYear?.toString(), meta?.developer, meta?.genres?.take(2)?.joinToString(", ")?.takeIf { it.isNotBlank() },
                state.lastPlayedAt[g.stableKey]?.let { "Last played " + dayInLine(lastPlayedLabel(it)) }
            )
            if (facts.isNotEmpty()) androidx.compose.material3.Text(
                // (Update 129: two lines, so the year, maker, genres and last played aren't cut off with "…".)
                // (Update 285: up to three lines, a little smaller until it all fits — "Racing, …", "Last played …".)
                // (Update 329, seen on the AYN Thor: "Last / played Today" broke across two lines in the narrower windows —
                // each fact keeps its words together now (no-break spaces inside it), the line breaks between them.)
                facts.joinToString("  ·  ") { it.replace(' ', '\u00A0') }.let { if (look.caps) it.uppercase() else it }, color = muted, maxLines = 3,
                autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 12.sp),
                textAlign = align, fontFamily = family
            )
        }
        if (extras.at(WinPart.ACHIEVEMENTS, slot)) {
            val list = state.raAchievementDetails[g.stableKey].orEmpty()
            val p = state.raProgress[g.stableKey]
            val total = if (list.isNotEmpty()) list.size else p?.NumPossibleAchievements ?: 0
            val earned = if (list.isNotEmpty()) list.count { it.isUnlocked } else p?.NumAchieved ?: 0
            if (total > 0) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.EmojiEvents, null, tint = look.accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    // (Shelf fitting work, physical-media audit 5a: "Achievements 141 /" - one line beside a fixed 70 dp bar, the
                    // total was cut in a narrow window. The words take the room the bar leaves, a size step smaller, two lines.)
                    androidx.compose.material3.Text(
                        (if (look.caps) "ACHIEVEMENTS" else "Achievements") + " $earned\u00A0/\u00A0$total", color = ink, fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 2, fontFamily = family,
                        autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 12.sp),
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.width(70.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(ink.copy(alpha = 0.2f))) {
                        Box(Modifier.fillMaxWidth((earned.toFloat() / total).coerceIn(0f, 1f)).fillMaxHeight().background(look.accent))
                    }
                }
            }
        }
        val summary = meta?.summary?.takeIf { it.isNotBlank() }
        if (descLines > 0 && extras.at(WinPart.DESCRIPTION, slot) && summary != null) {
            Spacer(Modifier.height(6.dp))
            StoryPreview(summary, descLines, ink.copy(alpha = 0.88f), align, family)
        }
    }
}

/**
 * 868 (rule 11): the opening of a story in [lines] lines - as many whole sentences as fit, never "…" (it ended in the middle of a sentence: "to
 * find out what …"). A first sentence longer than that runs on under a soft fade. The Details page - its button / a tap on the window - has it whole.
 */
@Composable
internal fun StoryPreview(
    story: String, most: Int, ink: Color, align: androidx.compose.ui.text.style.TextAlign? = null, family: androidx.compose.ui.text.font.FontFamily? = null,
    style: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current.merge(androidx.compose.ui.text.TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontFamily = family)),
    /** 870: the window opened before the story was known (WinSceneCtx.held): its room stays what the whole [lines] take, so nothing moves when it comes. */
    keep: Boolean = false
) {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    androidx.compose.foundation.layout.BoxWithConstraints {
        val room = constraints.maxWidth
        // (893: only the lines the room has whole - its last one stood cut across under the window's edge; none fits: no story here)
        // (942, D1022: measured, not reckoned - in Airy on the Nova the last of four lines stood without its feet.)
        val lines = if (!constraints.hasBoundedHeight) most else remember(story, style, room, most, constraints.maxHeight) {
            storyLinesMeasured(most, constraints.maxHeight) { n ->
                measurer.measure(story.trim(), style, maxLines = n, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room)).let { it.size.height to it.lineCount }
            }
        }
        if (lines < 1) return@BoxWithConstraints
        val (text, whole) = remember(story, lines, style, room) {
            wholeSentences(story) { !measurer.measure(it, style, maxLines = lines, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room)).hasVisualOverflow }
        }
        val kept = if (!keep) 0.dp else with(androidx.compose.ui.platform.LocalDensity.current) {
            measurer.measure(story, style, maxLines = lines, constraints = androidx.compose.ui.unit.Constraints(maxWidth = room)).size.height.toDp()
        }
        androidx.compose.material3.Text(
            text, color = ink, style = style, maxLines = lines, textAlign = align,
            overflow = androidx.compose.ui.text.style.TextOverflow.Clip, // qa-ok: TRUNCATE (story preview under a fade; Details page shows it whole)
            modifier = if (whole) Modifier.heightIn(min = kept) else Modifier.graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }.drawWithContent {
                drawContent()
                drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Black.copy(alpha = 0.15f)), startY = size.height - 18.dp.toPx(), endY = size.height),
                    blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
            }
        )
    }
}

/** 942 (pure, D1022): the most lines, [most] at the most, whose drawn height ([tall]: height and the lines it has) stands in [room] px (one px of rounding). */
internal fun storyLinesMeasured(most: Int, room: Int, tall: (Int) -> Pair<Int, Int>): Int {
    var n = most
    while (n >= 1) {
        val (h, has) = tall(n)
        if (h <= room + 1) return n
        n = minOf(n, has) - 1
    }
    return 0
}

/** 868 (pure): the longest opening of [story] in whole sentences that [fits], and whether there is one (else the story as it is, to fade out). */
internal fun wholeSentences(story: String, fits: (String) -> Boolean): Pair<String, Boolean> {
    val t = story.trim()
    if (fits(t)) return t to true
    val ends = Regex("[.!?][\"'”’)]?(?=\\s)").findAll(t).map { it.range.last + 1 }.toList()
    return ends.lastOrNull { fits(t.substring(0, it)) }?.let { t.substring(0, it) to true } ?: (t to false)
}

/** A small round button in the window's style: the game's options, its achievements, its save sync (update 119). */
@Composable
private fun WinIconButton(look: WinLook, icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, size: Dp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    val shape: Shape = when (look.btn) { Btn.SQUARE -> RoundedCornerShape(0.dp); Btn.LCD -> RoundedCornerShape(6.dp); else -> CircleShape }
    Box(
        modifier.size(size)
            .graphicsLayer { val k = if (focused) 1.08f else 1f; scaleX = k; scaleY = k }
            .clip(shape)
            .background(if (focused) look.btnOnFill else if (look.btn == Btn.TEXT) solid(Color.White.copy(alpha = 0.1f)) else look.btnFill)
            .then(if (look.btnBorder != null) Modifier.border(if (focused) 2.dp else 1.dp, if (focused) look.accent else look.btnBorder, shape) else Modifier)
            .clickable(interactionSource = source, indication = null) { sounds?.play(UiSound.SELECT); onClick() },
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.Icon(icon, label, tint = if (focused) look.btnOnInk else look.btnInk, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun WinIcons(look: WinLook, extras: WinExtras, size: Dp = 40.dp, slot: WinSlot = WinSlot.INFO) {
    if (!extras.at(WinPart.ICONS, slot)) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        // (Phase 2: they register as the page's opener - B comes back onto them, never onto Play.)
        val openers = LocalPageOpeners.current
        WinIconButton(look, androidx.compose.material.icons.Icons.Filled.Settings, "Game options", size, { openers?.opened(OPENER_OPTIONS); extras.onOptions() },
            if (openers != null) Modifier.focusRequester(openers.requester(OPENER_OPTIONS)) else Modifier)
        WinIconButton(look, androidx.compose.material.icons.Icons.Filled.EmojiEvents, "Achievements", size, { openers?.opened(OPENER_TROPHIES); extras.onAchievements() },
            if (openers != null) Modifier.focusRequester(openers.requester(OPENER_TROPHIES)) else Modifier)
        WinIconButton(look, androidx.compose.material.icons.Icons.Filled.CloudSync, "Save sync", size, extras.onSync)
        // Update 202: the game's manual (downloaded the first time it's opened).
        extras.onManual?.let { WinIconButton(look, androidx.compose.material.icons.Icons.Filled.MenuBook, "Manual", size, it) }
        // Update 285: Inspect — half a case, half a cartridge (InspectIcon).
        extras.onInspect?.let { WinIconButton(look, InspectIcon.vector, "Inspect", size, it) }
    }
}

/**
 * Update 119: the window on the TV room's set — the picture fills the screen. Update 125: the name and the buttons sit
 * under the set ([TvControls]) unless there's no room there ([controlsInside]: then over the picture's foot, as before).
 */
/** P2 (681g): the TV room window's scene context - what its teletext pages share with the layouts' own pages (NativePageKit). */
@Composable
private fun tvSceneCtx(
    look: WinLook, g: Game, state: LauncherUiState, backdrop: String?, cover: String?, page: WinPage, setPage: (WinPage) -> Unit,
    playFocus: FocusRequester, listFocus: FocusRequester, onClose: () -> Unit, extras: WinExtras, options: List<WinOption>,
    maxW: androidx.compose.ui.unit.Dp, maxH: androidx.compose.ui.unit.Dp,
    /** 682j: the window's openers - the set's L1 / R1 (made outside the openers' provider) register theirs too, so L1 / B back
     *  to the picture land on the key of the page you left, never on Play. */
    openers: PageOpeners? = LocalPageOpeners.current
): WinSceneCtx {
    val titles = LocalTitleOptions.current
    val status = LocalWinStatus.current
    val meta = state.metadata[g.stableKey]
    val list = state.raAchievementDetails[g.stableKey].orEmpty()
    val p = state.raProgress[g.stableKey]
    return WinSceneCtx(
        g = g, state = state, cover = cover, wide = null, backdrop = backdrop, logo = null,
        name = titles.display(g.name),
        console = if (g.sourceType == com.shelf.launcher.data.SourceType.APP) "Android" else titles.console(g.platform),
        playtime = state.playtime[g.stableKey]?.takeIf { it > 0L }, lastPlayed = state.lastPlayedAt[g.stableKey],
        year = meta?.releaseYear?.toString(), developer = meta?.developer?.takeIf { it.isNotBlank() },
        genres = meta?.genres?.take(2)?.joinToString(", ")?.takeIf { it.isNotBlank() },
        summary = meta?.summary?.takeIf { it.isNotBlank() },
        earned = if (list.isNotEmpty()) list.count { it.isUnlocked } else p?.NumAchieved ?: 0,
        total = if (list.isNotEmpty()) list.size else p?.NumPossibleAchievements ?: 0,
        page = page, setPage = setPage, playFocus = playFocus, listFocus = listFocus,
        buttons = emptyList(), tools = emptyList(), chips = emptyList(), close = onClose,
        inspecting = false, accent = look.accent, maxW = maxW, maxH = maxH, reveal = { 1f },
        pageBody = {},
        pageFor = { pg, m, live ->
            val lf = if (live) listFocus else remember { FocusRequester() }
            when (pg) {
                WinPage.MAIN -> {}
                WinPage.DETAILS -> WindowDetails(look, g, state, cover, m, focus = lf)
                WinPage.OPTIONS -> WindowOptions(look, options, lf, m)
                WinPage.TROPHIES -> WindowTrophies(look, g, state, lf, m, extras.onLoadComments)
            }
        },
        // (A page opened from the picture registers its opener as the set's keys do, so B comes back onto it.)
        open = { to ->
            if (page == WinPage.MAIN) when (to) {
                WinPage.DETAILS -> openers?.opened(OPENER_DETAILS)
                WinPage.OPTIONS -> openers?.opened(OPENER_OPTIONS)
                WinPage.TROPHIES -> openers?.opened(OPENER_TROPHIES)
                else -> {}
            }
            when (to) {
                WinPage.OPTIONS -> extras.onOptions()
                WinPage.TROPHIES -> extras.onAchievements()
                else -> setPage(to)
            }
        },
        pages = buildSet {
            add(WinPage.MAIN); add(WinPage.DETAILS)
            if (list.isNotEmpty()) add(WinPage.TROPHIES)
            if (options.isNotEmpty()) add(WinPage.OPTIONS)
        },
        options = options
    )
}

@Composable
private fun TvWindowBody(
    look: WinLook, g: Game, state: LauncherUiState, backdrop: String?, cover: String?, page: WinPage, setPage: (WinPage) -> Unit,
    playFocus: FocusRequester, listFocus: FocusRequester, onClose: () -> Unit, onPlay: () -> Unit, onFullDetails: () -> Unit,
    extras: WinExtras, options: List<WinOption>, controlsInside: Boolean
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val roomy = maxWidth > 380.dp
        // (P2 / 681g: the set's own pages - its TELETEXT service, WinPagesTv.kt. The TV window is no layout scene, so it gets the
        // little scene context the native pages share: the game, its facts, its achievements, the options, focus and openers.)
        val tctx = tvSceneCtx(look, g, state, backdrop, cover, page, setPage, playFocus, listFocus, onClose, extras, options, maxWidth, maxHeight)
        var controlsH by remember { mutableStateOf(0) }
        val footRoom = if (controlsInside) with(androidx.compose.ui.platform.LocalDensity.current) { controlsH.toDp() } else 0.dp
        NativePages(tctx, Modifier.fillMaxSize(), label = "tvPage", move = ::ttxMove) { pg, live ->
            if (pg == WinPage.MAIN) Box(Modifier.fillMaxSize()) {
                if (backdrop != null) SmartArt(backdrop, null, Modifier.fillMaxSize().pixelArtwork(), request = rememberBackdropRequest(backdrop), maxCrop = SmartFill.maxCropFor(backdrop, cover))
                else WinNoPicture(g, Modifier.fillMaxSize()) // (819: an app on the set - its icon; the console's plate; not a dark tube)
                val video = state.videoUrls[g.stableKey]
                VideoCrossfade(video, state.appearance.videoSound, Modifier.fillMaxSize())
                if (controlsInside) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.88f)))))
                WinPicturePart(look, g, state, cover, extras, Modifier.fillMaxSize(), nameShown = false)
            } else TvTeletext(tctx, pg, live, Modifier.fillMaxSize(), footRoom)
        }
        if (controlsInside) Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().onSizeChanged { controlsH = it.height }.padding(10.dp)) {
            TvControls(look, g, page, setPage, playFocus, onClose, onPlay, onFullDetails, extras, roomy)
        }
        // The old set's glass: faint scanlines over everything.
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            var y = 0f
            val step = 3.dp.toPx()
            while (y < size.height) { drawRect(Color.Black.copy(alpha = 0.12f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Size(size.width, 1f)); y += step }
        }
    }
}

/** Update 125: the TV window's name and buttons (Play first), under the set or over the picture's foot. */
@Composable
private fun TvControls(
    look: WinLook, g: Game, page: WinPage, setPage: (WinPage) -> Unit, playFocus: FocusRequester, onClose: () -> Unit,
    onPlay: () -> Unit, onFullDetails: () -> Unit, extras: WinExtras, roomy: Boolean
) {
    val titles = LocalTitleOptions.current
    Column(Modifier.fillMaxWidth()) {
        if (page == WinPage.MAIN) {
            WinText(look, titles.display(g.name), Color.White, 17, FontWeight.Bold, shadow = true)
            Spacer(Modifier.height(6.dp))
        }
        val status = LocalWinStatus.current
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            val openers = LocalPageOpeners.current
            // (682ag, owner review 23 Nov, TV room option 2 / D367: on the TV's own pages the strip holds Play and the page's own
            // key only - the Back key is gone (B still goes back, the B hint says so); two page slots with the "Full details"
            // reference keep Play the same width and place on Details, Achievements and Options. The figure's keep-out stays.)
            val tvItems = winButtonItems(look, page, setPage, onClose, onPlay, onFullDetails, extras, openers = openers)
                .filterNot { page != WinPage.MAIN && it.first == "Back" }
            // (672a, Flip 2 x1.3 popup gate f672e: three equal keys left "Full details" a third of the strip - cut even at the
            // smallest size the keys shrink to. Each key now asks for its word's width at the keys' own size: equal keys while
            // every word fits its third (as before), else widths by word, else Play | Back over a whole-width Full details -
            // never a cut word, never smaller than asked.)
            // (673g, owner brief 15 Nov - one row of identical keys, scrolling a whole key at a time where they don't fit: the
            // strip's keys are a uniform group now - no longer 672a's widths by word or Play | Back over Full details.)
            Box(Modifier.weight(1f)) {
                val labels = tvItems.map { if (look.caps) it.first.uppercase() else it.first }
                // (682ag, RP Classic / KONKR x1.3 hardware rag13 / kag13: the strip shows one key at a time and kept the scroll of the
                // page before - Info's 2nd key - so a page opened with "Full details" in view and Play scrolled out (Play 232 px
                // off its Options place). Each page's strip starts fresh: Play in view, in the same place on every page.)
                androidx.compose.runtime.key(page) {
                ButtonRow(tvItems.map { it.first }) {
                    UniformKeyRow(tvItems.indices.map { i -> WinAction(labels[i], androidx.compose.material.icons.Icons.Filled.PlayArrow, tvItems[i].second, primary = tvItems[i].third) }, 6.dp,
                        slots = if (page != WinPage.MAIN) PAGE_SLOTS else 0) { a ->
                        val i = labels.indexOf(a.label)
                        // (i < 0: the page row's measuring reference - not one of this page's keys; drawn by the same key, measure
                        // only - LocalMeasureOnly - and pressing nothing)
                        val (l, f, isPlay) = if (i >= 0) tvItems[i] else Triple(a.label, {}, false)
                        WinButton(
                            look, if (i >= 0) labels[i] else if (look.caps) a.label.uppercase() else a.label,
                            if (isPlay) Modifier.focusRequester(playFocus)
                                else if (openers != null && page == WinPage.MAIN && l == look.details) Modifier.focusRequester(openers.requester(OPENER_DETAILS)) else Modifier,
                            wideButton = false, stretch = true, compact = true, onClick = f
                        )
                    }
                }
                }
            }
            // (The small buttons only when there's room for them.)
            if (roomy && page == WinPage.MAIN) {
                WinIcons(look, extras, 32.dp)
                WinIcons(look, extras, 32.dp, WinSlot.BOTTOM)
            }
        }
        if (roomy) WinStatusLine(look)
    }
}

/**
 * Update 125: the parts placed "On the picture": the disc / cartridge in its lower right corner, the facts,
 * achievements and story in its lower left (under the name when [nameShown]), the small buttons in its top right.
 */
@Composable
private fun WinPicturePart(look: WinLook, g: Game, state: LauncherUiState, cover: String?, extras: WinExtras, modifier: Modifier, nameShown: Boolean, showcase: Boolean = false) {
    Box(modifier) {
        // (Update 162: not while the piece itself is out beside the window.)
        if (!showcase && !LocalWinInspect.current && extras.at(WinPart.MEDIA, WinSlot.PICTURE) && mediaFor(g.platform, gameKey = g.stableKey) != null) WinGameMedia(
            g, state, cover, Modifier.align(Alignment.BottomEnd).padding(10.dp).fillMaxHeight(0.46f)
                .aspectRatio(if (Features.gameWindowCase.state.value && discCaseFits(g.platform)) 1.35f else 1f)
        )
        if (extras.textAt(WinSlot.PICTURE)) {
            if (!nameShown) Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.6f)))))
            Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(0.62f).padding(start = 14.dp, end = 14.dp, bottom = if (nameShown) 64.dp else 12.dp)) {
                WinInfo(look, g, state, extras, descLines = 2, ink = Color.White, muted = Color.White.copy(alpha = 0.82f), slot = WinSlot.PICTURE)
            }
        }
        if (extras.at(WinPart.ICONS, WinSlot.PICTURE)) Box(Modifier.align(Alignment.TopEnd).padding(10.dp)) {
            WinIcons(look, extras, 36.dp, WinSlot.PICTURE)
        }
    }
}

/** Update 125: the parts placed "Under the buttons". */
@Composable
private fun WinBottomPart(look: WinLook, g: Game, state: LauncherUiState, cover: String?, extras: WinExtras, width: Dp?, center: Boolean = false) {
    // (Update 162: not while the piece itself is out beside the window.)
    val media = !LocalWinInspect.current && extras.at(WinPart.MEDIA, WinSlot.BOTTOM) && mediaFor(g.platform, gameKey = g.stableKey) != null
    val text = extras.textAt(WinSlot.BOTTOM)
    val icons = extras.at(WinPart.ICONS, WinSlot.BOTTOM)
    if (!media && !text && !icons) return
    Spacer(Modifier.height(10.dp))
    Row((if (width != null) Modifier.width(width) else Modifier.fillMaxWidth()), verticalAlignment = Alignment.CenterVertically) {
        if (media) {
            WinGameMedia(g, state, cover, Modifier.height(70.dp).aspectRatio(if (Features.gameWindowCase.state.value && discCaseFits(g.platform)) 1.35f else 1f))
            Spacer(Modifier.width(10.dp))
        }
        if (text) Box(Modifier.weight(1f)) { WinInfo(look, g, state, extras, descLines = 2, center = center && !media, slot = WinSlot.BOTTOM) }
        else Spacer(Modifier.weight(1f))
        if (icons) { Spacer(Modifier.width(8.dp)); WinIcons(look, extras, 38.dp, WinSlot.BOTTOM) }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun WindowBody(
    look: WinLook, g: Game, state: LauncherUiState, cover: String?, wide: String?, backdrop: String?,
    page: WinPage, setPage: (WinPage) -> Unit, maxW: Dp, maxH: Dp, playFocus: FocusRequester, listFocus: FocusRequester,
    onClose: () -> Unit, onPlay: () -> Unit, onFullDetails: () -> Unit, extras: WinExtras, options: List<WinOption>
) {
    val details = page != WinPage.MAIN
    val panelShape = RoundedCornerShape(look.corner)
    val panelMod = Modifier
        .then(if (look.panel != null) Modifier.clip(panelShape).background(look.panel) else Modifier)
        .then(look.stripes?.takeIf { look.panel != null }?.let { line ->
            Modifier.drawBehind {
                val step = 3.dp.toPx(); val w = (step / 3f).coerceAtLeast(1f)
                var x = 0f
                while (x < size.width) { drawRect(line, androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Size(w, size.height)); x += step }
            }
        } ?: Modifier)
        .then(if (look.frame != null && look.frameW > 0.dp) Modifier.border(look.frameW, look.frame, panelShape) else Modifier)
        .padding(if (look.panel != null) 14.dp else 0.dp)
    val titles = LocalTitleOptions.current
    val name = titles.display(g.name)
    val sub = listOfNotNull(titles.console(g.platform), state.playtime[g.stableKey]?.takeIf { it > 0L }?.let { stylePlaytime(it) }).joinToString("  ·  ")
    // The buttons: Play / Continue first (update 125), then the page's own.
    val status = LocalWinStatus.current
    @Composable
    fun Buttons(vertical: Boolean, fill: Boolean = false) {
        val openers = LocalPageOpeners.current
        val all = winButtonItems(look, page, setPage, onClose, onPlay, onFullDetails, extras, openers)
        fun btnMod(l: String, isPlay: Boolean): Modifier =
            if (isPlay) Modifier.focusRequester(playFocus)
            else if (openers != null && page == WinPage.MAIN && l == look.details) Modifier.focusRequester(openers.requester(OPENER_DETAILS)) else Modifier
        if (vertical) Column(verticalArrangement = Arrangement.spacedBy(if (look.btn == Btn.TEXT) 4.dp else 10.dp)) {
            // (673g, owner brief 15 Nov: a vertical menu's keys all the same width and height, edges in line.)
            ButtonRow(all.map { it.first }) {
                UniformKeyColumn(all.map { (l, f, isPlay) -> WinAction(l, androidx.compose.material.icons.Icons.Filled.PlayArrow, f, primary = isPlay) },
                    if (look.btn == Btn.TEXT) 4.dp else 10.dp) { a ->
                    WinButton(look, if (look.caps) a.label.uppercase() else a.label, btnMod(a.label, a.primary), wideButton = true, onClick = a.onClick)
                }
            }
            // (Update 119: the game's options, achievements and save sync under them.)
            if (!details) WinIcons(look, extras)
            WinStatusLine(look)
        } else BoxWithConstraints(if (fill) Modifier.fillMaxWidth() else Modifier) {
          // (Update 261, #120: a row wider than the window ran off its right edge — Twin desk / Twin icons' icons, the
          // Disc station window's Details and Back on the RP Classic. Estimated from the words: when the buttons alone
          // don't fit they share the width; when the icons don't fit beside them
          // they go to a row under them.)
          fun est(items: List<Triple<String, () -> Unit, Boolean>>) = items.sumOf { (l, _, _) -> l.length * 9 + 60 } + (items.size - 1) * 12
          val share = fill || maxWidth.value < est(all)
          val iconsBelow = !share && !details && maxWidth.value < est(all) + (3 + (if (extras.onManual != null) 1 else 0) + (if (extras.onInspect != null) 1 else 0)) * 52
          Column(if (share) Modifier.fillMaxWidth() else Modifier, horizontalAlignment = Alignment.CenterHorizontally) {
            if (share) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // [share]: the buttons share the width (a narrow column).
                // (673g: one row of identical keys - UniformKeyRow - scrolling where it doesn't fit.)
                ButtonRow(all.map { it.first }) {
                    UniformKeyRow(all.map { (l, f, isPlay) -> WinAction(l, androidx.compose.material.icons.Icons.Filled.PlayArrow, f, primary = isPlay) }, 8.dp) { a ->
                        WinButton(look, if (look.caps) a.label.uppercase() else a.label, btnMod(a.label, a.primary), wideButton = false, stretch = true, onClick = a.onClick)
                    }
                }
            } else {
                // (Update 291, Toni: "the icon isn't reachable": the Inspect icon was the fifth round icon, and on the Cube
                // layout's window (Mario Party, Animal Crossing) it ran past the window's right edge — the estimate above is
                // only a guess from the words. A FlowRow puts whatever doesn't fit on a second line instead.)
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    // (673g: the window's keys one uniform group; its round icons stay their own group beside / under them.)
                    ButtonRow(all.map { it.first }) {
                        Box {
                            UniformKeyRow(all.map { (l, f, isPlay) -> WinAction(l, androidx.compose.material.icons.Icons.Filled.PlayArrow, f, primary = isPlay) }, 12.dp) { a ->
                                WinButton(look, if (look.caps) a.label.uppercase() else a.label, btnMod(a.label, a.primary), wideButton = false, stretch = false, onClick = a.onClick)
                            }
                        }
                    }
                    if (!details && !iconsBelow) WinIcons(look, extras, 44.dp)
                }
            }
            if (iconsBelow) Box(Modifier.padding(top = 8.dp)) { WinIcons(look, extras, 40.dp) }
            // (Update 261, #120 Thor: in a narrow window — the Grid's and the Dashboard's — the round icons shared the row
            // with the three buttons and squeezed their words to "Conti", "Detail"; they get a row of their own under them.)
            if (share && !details) Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                WinIcons(look, extras, 38.dp)
            }
            WinStatusLine(look)
          }
        }
    }
    @Composable
    fun Media(m: Modifier, showName: Boolean) {
        val shape = RoundedCornerShape(look.mediaCorner)
        val framed = look.mediaFrame != null && look.mediaFrameW > 0.dp
        Box(
            m.then(if (framed) Modifier.clip(RoundedCornerShape(look.mediaCorner + look.mediaFrameW)).background(look.mediaFrame!!).padding(look.mediaFrameW) else Modifier)
                .clip(shape).background(if (details) (look.paper ?: Color.Black) else Color.Black)
                // A tap on the picture turns it over (picture ⇄ details); the options and achievements pages take their own taps.
                .then(
                    if (page == WinPage.MAIN || page == WinPage.DETAILS)
                        Modifier.pointerInput(page) { detectTapGestures { setPage(if (page == WinPage.MAIN) WinPage.DETAILS else WinPage.MAIN) } }
                    else Modifier
                )
        ) {
            AnimatedContent(
                targetState = page, label = "gameWindowPage",
                transitionSpec = { unlessCategoryChange { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) } }
            ) { pg ->
                when (pg) {
                    WinPage.MAIN -> Box(Modifier.fillMaxSize()) {
                        // (Batch 523, Smart Fill: the cover standing in for a missing backdrop shows whole over its soft copy.)
                        if (backdrop != null) SmartArt(backdrop, null, Modifier.fillMaxSize().pixelArtwork(), request = rememberBackdropRequest(backdrop), maxCrop = SmartFill.maxCropFor(backdrop, cover))
                        else WinNoPicture(g, Modifier.fillMaxSize()) // (819: an app's icon / the console's plate, not a black picture)
                        val video = state.videoUrls[g.stableKey]
                        VideoCrossfade(video, state.appearance.videoSound, Modifier.fillMaxSize())
                        if (showName) {
                            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.72f)))))
                            // (Update 199: the name stops short of the disc / cartridge drawn in the picture's lower right.)
                            val mediaHere = look.arrange != Arrange.SHOWCASE && !LocalWinInspect.current && extras.at(WinPart.MEDIA, WinSlot.PICTURE) &&
                                mediaFor(g.platform, gameKey = g.stableKey) != null
                            val mediaAspect = if (Features.gameWindowCase.state.value && discCaseFits(g.platform)) 1.35f else 1f
                            val nameW = if (mediaHere) (0.97f - 0.46f * mediaAspect / 1.78f).coerceIn(0.4f, 1f) else 1f
                            // (Update 329, seen on the AYN Thor: in the narrow window beside Case stacks' case / Disc station's
                            // disc the picture is short, and a two-line name at 22 sp pushed the console line out of it — cut
                            // in half at the bottom. The name steps down with the picture's height.)
                            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
                                val nameSize = when { maxHeight < 125.dp -> 15; maxHeight < 175.dp -> 18; else -> 22 }
                                val pad = if (maxHeight < 125.dp) 10.dp else 16.dp
                                Column(Modifier.align(Alignment.BottomStart).fillMaxWidth(nameW).padding(pad)) {
                                    WinText(look, name, Color.White, nameSize, FontWeight.Bold, shadow = true)
                                    if (sub.isNotBlank()) WholeRows { WinText(look, sub, Color.White.copy(alpha = 0.85f), if (nameSize < 22) 11 else 13, FontWeight.Normal, shadow = true) } // (892: whole or not at all - with large text only its top showed)
                                }
                            }
                        }
                        // Update 119 / 125: what's placed on the picture (the Grid's window has its disc on top instead).
                        WinPicturePart(look, g, state, cover, extras, Modifier.fillMaxSize(), nameShown = showName, showcase = look.arrange == Arrange.SHOWCASE)
                    }
                    WinPage.DETAILS -> WindowDetails(look, g, state, cover, Modifier.fillMaxSize())
                    WinPage.OPTIONS -> WindowOptions(look, options, listFocus, Modifier.fillMaxSize())
                    WinPage.TROPHIES -> WindowTrophies(look, g, state, listFocus, Modifier.fillMaxSize(), extras.onLoadComments)
                }
            }
        }
    }
    // Update 426 (Thor, WWE SmackDown! Vs. Raw: the achievements list drawn as one thin bar inside the picture's slot): a page
    // opens as a readable page of the window's own size, in its colours; B / Back brings the window back.
    if (details) ExpandedWinPage(look, name, sub, page, maxH, { 1f }, { m ->
        when (page) {
            WinPage.MAIN -> {}
            WinPage.DETAILS -> WindowDetails(look, g, state, cover, m)
            WinPage.OPTIONS -> WindowOptions(look, options, listFocus, m)
            WinPage.TROPHIES -> WindowTrophies(look, g, state, listFocus, m, extras.onLoadComments)
        }
    }) { _ -> Buttons(vertical = false) }
    else when (look.arrange) {
        // The picture (16:9) on top, the buttons under it.
        Arrange.STACK -> {
            // (Update 119: facts, achievements and two lines of the story under the picture, when chosen and there's room.)
            val info = extras.textAt(WinSlot.INFO) && maxH > 300.dp
            val bottom = (extras.textAt(WinSlot.BOTTOM) || extras.at(WinPart.MEDIA, WinSlot.BOTTOM) || extras.at(WinPart.ICONS, WinSlot.BOTTOM)) && !details
            // (Update 260: + the status line under the buttons — "Saves: …" and the power mode — which had no room and
            // showed as two cut-off slivers at the window's bottom edge on the Thor and the RP Classic.)
            // (Update 274, Toni: "buttons a bit down / centred" — beside an inspected piece on the Flip 2 the window is
            // narrow, so the small round icons go to a row of their own under the buttons, and the facts + achievements +
            // two lines of story are ~100 dp, not 74: the status line was still squeezed to two empty slivers at the
            // bottom edge. Room for both now; the picture gives way.)
            val inner = (maxW - (if (look.panel != null) 28.dp else 0.dp)).coerceAtLeast(120.dp)
            val iconsRow = if (!details && inner < 600.dp) 52.dp else 0.dp
            val btnRoom = 100.dp + iconsRow + (if (info) 104.dp else 0.dp) + (if (bottom) 82.dp else 0.dp) + (if (status != null) 46.dp else 0.dp)
            val screenW = minOf(inner, (maxH - btnRoom - (if (look.panel != null) 28.dp else 0.dp)) * 1.78f).coerceAtLeast(120.dp)
            // (Update 318, Toni: "sometimes stuff gets cut off and I can't scroll down there": the room above is a guess — a
            // fact line that wraps, a long title — so the window now scrolls when it still doesn't fit; the D-pad's focus
            // brings the save / performance line into view.)
            // (Update 321: measured, not guessed — the picture is laid out last and takes the height the facts, buttons and
            // status line leave (never wider than the estimate), so nothing is pushed off the bottom and nothing scrolls.)
            Column(
                panelMod.heightIn(max = (maxH - (if (look.panel != null) 28.dp else 0.dp)).coerceAtLeast(120.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Media(Modifier.weight(1f, fill = false).widthIn(max = screenW).aspectRatio(1.78f, matchHeightConstraintsFirst = true), showName = true)
                if (info && !details) {
                    Spacer(Modifier.height(8.dp))
                    // (Update 330, phase 4: never narrower than the window — beside an inspected case on Hero tiles the
                    // picture shrinks to a small tile, and the facts under it broke into a word per line.)
                    Box(Modifier.width(maxOf(screenW, minOf(inner, 380.dp)))) { WinInfo(look, g, state, extras, descLines = 2) }
                }
                Spacer(Modifier.height(14.dp))
                Buttons(vertical = false)
                if (!details) WinBottomPart(look, g, state, cover, extras, screenW)
            }
        }
        // Update 119 (the Grid): the game's disc / cartridge on top in the middle, its name, facts and story under it.
        Arrange.SHOWCASE -> {
            val w = minOf(maxW, 560.dp)
            val h = minOf(maxH, w * 1.05f)
            Column(panelMod.width(w).heightIn(max = h), horizontalAlignment = Alignment.CenterHorizontally) {
                if (!details) {
                    // (Update 162: the picture instead while the piece itself is out beside the window.)
                    if (!LocalWinInspect.current && (extras.at(WinPart.MEDIA, WinSlot.PICTURE) || extras.at(WinPart.MEDIA, WinSlot.INFO))) {
                        WinGameMedia(g, state, cover, Modifier.fillMaxWidth().height((h * 0.36f).coerceIn(90.dp, 220.dp)))
                        Spacer(Modifier.height(10.dp))
                    } else {
                        Media(Modifier.fillMaxWidth().height((h * 0.36f).coerceIn(90.dp, 220.dp)), showName = false)
                        Spacer(Modifier.height(10.dp))
                    }
                    WinText(look, name, look.ink, 22, FontWeight.Bold)
                    if (sub.isNotBlank()) WinText(look, sub, look.muted, 13, FontWeight.Normal)
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().weight(1f, fill = false)) { WinInfo(look, g, state, extras, descLines = if (h > 380.dp) 5 else 3, center = true) }
                } else Media(Modifier.fillMaxWidth().height((h * 0.62f).coerceAtLeast(140.dp)), showName = false)
                Spacer(Modifier.height(12.dp))
                Buttons(vertical = false, fill = true)
                if (!details) WinBottomPart(look, g, state, cover, extras, null, center = true)
            }
        }
        // The picture fills the window; the name and the buttons over its foot.
        Arrange.FULL -> {
            val w = minOf(maxW, maxH * 1.78f)
            // (Update 261, #120 Thor: on a handheld the picture is ~380 dp tall — the name, facts, story, buttons and status
            // line ran past it, cut at the top and the buttons cut in half at the bottom. The story only where there's
            // room, and the column scrolls (the buttons in view) if it still doesn't fit.)
            val roomy = w / 1.78f > 470.dp
            // (Update 261, #120 RP Classic: the game's cartridge / disc drawn on the picture's lower right sat over the
            // last buttons; the buttons stop short of it, sharing their width.)
            val mediaOnPicture = !LocalWinInspect.current && extras.at(WinPart.MEDIA, WinSlot.PICTURE) && mediaFor(g.platform, gameKey = g.stableKey) != null
            Box(panelMod.width(w).height(w / 1.78f).clip(RoundedCornerShape(look.corner))) {
                Media(Modifier.fillMaxSize(), showName = false)
                if (!details) {
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.85f)))))
                    val scroll = rememberScrollState()
                    LaunchedEffect(scroll.maxValue) { if (scroll.maxValue > 0) scroll.scrollTo(scroll.maxValue) }
                    Column(Modifier.align(Alignment.BottomStart).verticalScroll(scroll).padding(if (roomy) 22.dp else 14.dp)) {
                        WinText(look, name, Color.White, if (roomy) 28 else 22, FontWeight.Bold, shadow = true)
                        if (sub.isNotBlank()) WinText(look, sub, Color.White.copy(alpha = 0.85f), 14, FontWeight.Normal, shadow = true)
                        Spacer(Modifier.height(6.dp))
                        // (On a handheld the facts too would push the name off the top: the name, buttons and icons only.)
                        if (roomy) Box(Modifier.fillMaxWidth(0.7f)) { WinInfo(look, g, state, extras, descLines = 2, ink = Color.White, muted = Color.White.copy(alpha = 0.8f)) }
                        Spacer(Modifier.height(14.dp))
                        if (!roomy) Box(Modifier.fillMaxWidth(if (mediaOnPicture) 0.6f else 0.82f)) { Buttons(vertical = false, fill = true) }
                        else Buttons(vertical = false)
                        Box(Modifier.fillMaxWidth(0.7f)) { WinBottomPart(look, g, state, cover, extras, null) }
                    }
                } else Box(Modifier.align(Alignment.BottomEnd).padding(14.dp)) { Buttons(vertical = false) }
            }
        }
        // The cover (or the game's look) on the left, its facts and the buttons on the right.
        Arrange.SPLIT -> {
            val h = minOf(maxH, maxW * 0.56f).coerceAtLeast(160.dp)
            Row(panelMod.width(minOf(maxW, h * 1.9f)).height(h), verticalAlignment = Alignment.CenterVertically) {
                // (Update 162: no cover beside the info while the piece itself is out beside the window.)
                if (!LocalWinInspect.current) {
                    Box(Modifier.fillMaxHeight().aspectRatio(0.72f, matchHeightConstraintsFirst = true).coverShape(wholeShape(cover), up = 0.5f).clip(RoundedCornerShape(look.mediaCorner)).background(placeholderBrush(g.hue))) {
                        // (Update 202: Crop fills the place; the cover's file's flat strips trimmed — rememberCoverRequest.)
                        // (Batch 523: Smart Fill - a light crop, else the whole cover over its soft copy.)
                        if (cover != null) SmartArt(cover, g.name, Modifier.fillMaxSize().pixelArtwork(), request = rememberCoverRequest(cover))
                        else if (g.appPackage != null) WinAppArt(g.appPackage!!, Modifier.fillMaxSize()) else NoArtThumb(g)
                    }
                    Spacer(Modifier.width(16.dp))
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    WinText(look, name, look.ink, 22, FontWeight.Bold)
                    if (sub.isNotBlank()) WinText(look, sub, look.muted, 13, FontWeight.Normal)
                    if (!details) { Spacer(Modifier.height(4.dp)); WinInfo(look, g, state, extras, descLines = if (h > 300.dp) 2 else 0) }
                    Spacer(Modifier.height(10.dp))
                    Media(Modifier.fillMaxWidth().weight(1f), showName = false)
                    Spacer(Modifier.height(12.dp))
                    Buttons(vertical = false, fill = true)
                    if (!details) WinBottomPart(look, g, state, cover, extras, null)
                }
            }
        }
        // A column of choices beside the picture.
        Arrange.LIST -> {
            val h = minOf(maxH, maxW * 0.5f).coerceAtLeast(160.dp)
            Row(panelMod.width(minOf(maxW, h * 2.2f)).height(h), verticalAlignment = Alignment.CenterVertically) {
                // (Update 199: the column scrolls when a long name and the facts leave no room for the last choice.)
                Box(Modifier.width(240.dp).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                        WinText(look, name, look.ink, 20, FontWeight.Bold)
                        if (sub.isNotBlank()) WinText(look, sub, look.muted, 12, FontWeight.Normal)
                        if (!details) { Spacer(Modifier.height(4.dp)); WinInfo(look, g, state, extras, descLines = 0) }
                        Spacer(Modifier.height(if (h > 300.dp) 16.dp else 8.dp))
                        Buttons(vertical = true)
                        if (!details) WinBottomPart(look, g, state, cover, extras, null)
                    }
                }
                Spacer(Modifier.width(18.dp))
                Media(Modifier.weight(1f).fillMaxHeight(), showName = false)
            }
        }
    }
}

/**
 * Update 330: the window drawn by the layout itself (WinScenes.kt) — the same game, buttons, pages and focus as
 * [WindowBody], handed over as a [WinSceneCtx]: Play / Continue first (the D-pad starts on it), the page's own buttons,
 * the small tools (options, achievements, save sync, manual, inspect), the save chip, and the details /
 * options / achievements pages drawn in the layout's colours for the scene to frame. [reveal]: how far
 * the window is open (0…1), for the scene's own entrance.
 */
@Composable
private fun SceneBody(
    scene: WinScene, look: WinLook, g: Game, state: LauncherUiState, cover: String?, wide: String?, backdrop: String?,
    page: WinPage, setPage: (WinPage) -> Unit, maxW: Dp, maxH: Dp, playFocus: FocusRequester, listFocus: FocusRequester,
    onClose: () -> Unit, onPlay: () -> Unit, onFullDetails: () -> Unit, extras: WinExtras, options: List<WinOption>,
    pageOpener: Array<FocusRequester?>,
    closing: () -> Boolean = { false },
    reveal: () -> Float
) {
    val titles = LocalTitleOptions.current
    val status = LocalWinStatus.current
    val meta = state.metadata[g.stableKey]
    val I = androidx.compose.material.icons.Icons.Filled
    val toMain = { setPage(WinPage.MAIN) }
    // Update 347: back from Details / Options / Achievements, the D-pad lands on the button that opened the page (it
    // went to Play).
    val detailsF = remember { FocusRequester() }
    pageOpener[1] = detailsF // (682j: the return's second choice - GameWindow's page effect)
    val optionsF = remember { FocusRequester() }
    val trophiesF = remember { FocusRequester() }
    // (Popup motion work: the opener is GameWindow's [pageOpener]; its page effect brings the D-pad back to it, with no Play
    // in between. A page turned to from another page (L1 / R1) keeps the first page's opener.)
    fun opener(f: FocusRequester, act: () -> Unit): () -> Unit = { if (page == WinPage.MAIN) pageOpener[0] = f; act() }
    // v0.6.67 (update 451): the windows that showed every action as a wall of chips keep Play, Details, Achievements (819) and Back in
    // view and put the rest (Options, Save sync, Manual, Inspect, the save line) behind
    // More, opened in place. B closes More first; focus goes to the first revealed action, and back to More when it closes.
    val compactMore = scene in MORE_SCENES && page == WinPage.MAIN
    var moreOpen by remember(g.stableKey) { mutableStateOf(false) }
    val moreF = remember { FocusRequester() }
    val showAll = !compactMore || moreOpen
    androidx.activity.compose.BackHandler(enabled = compactMore && moreOpen) { moreOpen = false; moreRefocus(moreF) }
    // (QA, update 452: `--es voltcap_test_winmore on` opens More as its own button does; the state is logged while tracing.)
    val qaMore = TestHooks.winMore.value
    LaunchedEffect(qaMore, compactMore) {
        if (qaMore == true && compactMore && !moreOpen) { moreOpen = true; moreRefocus(optionsF) }
        if (qaMore != null) TestHooks.winMore.value = null
    }
    LaunchedEffect(moreOpen, compactMore) { if (QaTrace.on) android.util.Log.e("VoltcapQA", "win more=${if (!compactMore) "n/a" else if (moreOpen) "open" else "closed"} scene=$scene") }
    // (Batch 523, QA design lab only - PopupLab "actions": Play, Details, a round ••• More beside it; Back leaves the row for a
    // corner hint. Everyone else: exactly as before.)
    val labActions = PopupLab.active.actions // (523t: approved - everyone)
    val pageBackIsHint = labActions && nativePages(scene)
    val moreKey = if (!compactMore) null else if (moreOpen) WinAction("Less", I.ExpandLess, { moreOpen = false; moreRefocus(moreF) }, focus = moreF)
        // (673g, owner brief 15 Nov: "One MORE button, never MORE plus three dots" - its word and a stack icon, no dots.)
        else WinAction("More", I.Layers, { moreOpen = true; moreRefocus(optionsF) }, focus = moreF)
    val buttons = buildList {
        add(WinAction(look.play.lowercase().replaceFirstChar { it.uppercase() }, I.PlayArrow, onPlay, focus = playFocus, primary = true))
        when (page) {
            WinPage.MAIN -> {
                add(WinAction(look.details.lowercase().replaceFirstChar { it.uppercase() }, I.Info, opener(detailsF) { setPage(WinPage.DETAILS) }, focus = detailsF))
                // (Owner, 13 Nov: "on every pop-up, the last thing that's shown from the options should be the 3 dots, not anything
                // else beside it" - so More / Less is no longer in this row beside Details: it closes the tools below, after Inspect.)
                if (!labActions) add(WinAction(look.back.lowercase().replaceFirstChar { it.uppercase() }, I.Close, onClose, back = true))
            }
            // (529r, owner P0 - KONKR ×1.3: a layout that draws its own pages shows the "Ⓑ Back" hint under the window on every
            // page (its tap goes back a page there too), so a Back bar on the page was the same action twice and cost the page a
            // whole row - the first achievement got a sliver. As on the first page since 523t: Back is the hint. Shared pages,
            // which have no hint, keep their Back key.)
            WinPage.DETAILS -> { add(WinAction("Full details", I.Description, onFullDetails)); if (!pageBackIsHint) add(WinAction("Back", I.Close, toMain, back = true)) }
            WinPage.TROPHIES -> { add(WinAction("Full list", I.FormatListBulleted, extras.onFullAchievements)); if (!pageBackIsHint) add(WinAction("Back", I.Close, toMain, back = true)) }
            WinPage.OPTIONS -> if (!pageBackIsHint) add(WinAction("Back", I.Close, toMain, back = true))
        }
    }
    val allTools = buildList {
        // (819, owner 23 Dec: "instead of Inspect everywhere on the popup I'd prefer Achievements" - Achievements stands right after
        // Details, in view without More; Inspect is behind More, last. An app has none, so it keeps Play, Details, More.)
        add(WinAction(PopupLab.PINNED, I.EmojiEvents, opener(trophiesF, extras.onAchievements), focus = trophiesF))
        add(WinAction("Options", I.Settings, opener(optionsF, extras.onOptions), focus = optionsF))
        add(WinAction("Save sync", I.CloudSync, extras.onSync))
        extras.onManual?.let { add(WinAction("Manual", I.MenuBook, it)) }
        extras.onInspect?.let { add(WinAction("Inspect", InspectIcon.vector, it)) }
    }
    val allChips = buildList {
        status?.let { st ->
            val sv = st.sync
            // (673g: status lines, not keys - KeyRow puts them under the window's keys.)
            if (!sv.quiet) add(WinAction(savesLabel(sv.text), sv.icon, if (sv.inert) ({}) else if (sv.setUp) st.onSyncSetUp else st.onSync, urgent = sv.urgent, status = true))
        }
    }
    val pinned = allTools.filter { PopupLab.isPinned(it) && PopupLab.pinsAchievements(g) }
    val tools = when {
        !compactMore -> allTools
        labActions -> (if (moreOpen) allTools else pinned) + moreKey!!
        moreOpen -> allTools + moreKey!!
        else -> pinned + moreKey!!
    }
    // (A save problem stays in view: it needs you.)
    val chips = if (showAll) allChips else allChips.filter { it.urgent }
    val list = state.raAchievementDetails[g.stableKey].orEmpty()
    val p = state.raProgress[g.stableKey]
    val total = if (list.isNotEmpty()) list.size else p?.NumPossibleAchievements ?: 0
    val earned = if (list.isNotEmpty()) list.count { it.isUnlocked } else p?.NumAchieved ?: 0
    // (830: opened while the game's details are looked up - their room is there from the start, so nothing moves when they come in)
    val hold = rememberWinHold(g, state)
    val noFact = if (hold.details) WIN_NO_FACT else null
    val ctx = WinSceneCtx(
        g = g, state = state, cover = cover, wide = wide, backdrop = backdrop, logo = bigLogo(g, state),
        name = titles.display(g.name),
        console = if (g.sourceType == com.shelf.launcher.data.SourceType.APP) "Android" else titles.console(g.platform),
        playtime = state.playtime[g.stableKey]?.takeIf { it > 0L },
        lastPlayed = state.lastPlayedAt[g.stableKey],
        year = meta?.releaseYear?.toString() ?: noFact, developer = meta?.developer?.takeIf { it.isNotBlank() } ?: noFact,
        genres = meta?.genres?.take(2)?.joinToString(", ")?.takeIf { it.isNotBlank() } ?: noFact,
        summary = meta?.summary?.takeIf { it.isNotBlank() }.let { if (hold.details) heldStory(it, g.stableKey in state.metadataLoading) else it },
        trophiesRoom = hold.trophies, held = hold.details,
        earned = earned, total = total,
        page = page, setPage = setPage, playFocus = playFocus, listFocus = listFocus,
        buttons = buttons, tools = tools, chips = chips, close = onClose,
        inspecting = LocalWinInspect.current, accent = twinAccent(state.appearance.homeLayout, look.accent), maxW = maxW, maxH = if (labActions && (page == WinPage.MAIN || nativePages(scene))) maxH - BACK_HINT_ROOM else maxH, reveal = reveal,
        closing = closing,
        pageBody = { m ->
            when (page) {
                WinPage.MAIN -> {}
                WinPage.DETAILS -> WindowDetails(look, g, state, cover, m)
                WinPage.OPTIONS -> WindowOptions(look, options, listFocus, m)
                WinPage.TROPHIES -> WindowTrophies(look, g, state, listFocus, m, extras.onLoadComments)
            }
        },
        // (Popup motion work: a native scene draws a page that is leaving with its own, unattached list focus.)
        pageFor = { p, m, live ->
            val lf = if (live) listFocus else remember { FocusRequester() }
            when (p) {
                WinPage.MAIN -> {}
                WinPage.DETAILS -> WindowDetails(look, g, state, cover, m, focus = lf)
                WinPage.OPTIONS -> WindowOptions(look, options, lf, m)
                WinPage.TROPHIES -> WindowTrophies(look, g, state, lf, m, extras.onLoadComments)
            }
        },
        // (P2 / 681a: a layout drawing its own pages lays the game's options out in its own way - NativePageKit.)
        options = options,
        pages = buildSet {
            add(WinPage.MAIN); add(WinPage.DETAILS)
            if (list.isNotEmpty() && LocalSceneLayout.current?.let { crossTrophiesOn(it) } != true) add(WinPage.TROPHIES)
            if (options.isNotEmpty()) add(WinPage.OPTIONS)
        },
        open = { p ->
            when (p) {
                WinPage.DETAILS -> opener(detailsF) { setPage(WinPage.DETAILS) }()
                WinPage.TROPHIES -> opener(trophiesF, extras.onAchievements)()
                WinPage.OPTIONS -> opener(optionsF, extras.onOptions)()
                else -> setPage(p)
            }
        }
    )
    // Update 426: Details / Options / Achievements / Performance were drawn inside the scene's own small picture or panel
    // (the Wii preview's well, a cartridge label, a card) — microscopic lists. They now open as a readable page of their
    // own in the window's colours, the scene's quick window coming back on B / Back.
    // (Popup motion work: a layout that draws its own pages (WinPageFlow.NATIVE_PAGE_SCENES) keeps them - Storage's record
    // turning its tabs - instead of the shared page; that swap was the "Storage → unrelated Details" regression.)
    if (sharedPageFor(scene, page)) SceneExpandedPage(look, ctx, page, maxW, maxH, reveal)
    // (523x, Flip 2 fp523u: in the window's corner the hint lay over the scene's own keys - Arctic's System, Channel grid's Start,
    // the Pocket scenes' Inspect. It stands under the window now, in room the scene gives up for it (BACK_HINT_ROOM).)
    // (529l, KONKR page walk k529s1, frame by frame: Info -> Details changed in one frame in all four shelf layouts while the
    // later page changes moved. Leaving the main page moved the scene from this branch to the plain one below - a new
    // composition, so the scene's own page motion started from nothing. A layout that draws its own pages stays in this
    // branch on every page.)
    // (P2 681h, emulator walk run 44182839168: D-pad Down from Play lands on the Back hint under the window - outside the scene's
    // own root, so L1 / R1 stopped turning a native layout's pages there. The bumpers are the whole window's.)
    else if (labActions && (page == WinPage.MAIN || nativePages(scene))) androidx.compose.foundation.layout.Column(
        if (nativePages(scene)) Modifier.nativeBumpers(ctx) else Modifier, horizontalAlignment = Alignment.End) {
        // (523z, kp523y / fp523y BAR / CROSS / SIDE own windows: scenes that fill the height they're given left the hint 0 px tall.
        // The hint is measured first; the scene gets the rest.)
        Box(Modifier.weight(1f, fill = false)) { DrawWinScene(scene, ctx) }
        // (529m, frame review k529l2: on a page the hint's room went to the scene, so the case and card jumped at the first
        // frame of Info -> Details. A layout with its own pages keeps the hint - and its room - on every page.)
        // (529r: on a page the hint goes back to the first page, as B does there; on the first page it closes the window.)
        Row(Modifier.padding(top = 4.dp)) {
            if (page == WinPage.TROPHIES && winAchShows(list).size > 1) WinAchShowHint(winAchShowWord(list, trophyOrderFor(list, Features.winTrophyOrder.state.value)), extras.onAchShow)
            LabBackHint({ if (page != WinPage.MAIN) setPage(WinPage.MAIN) else onClose() })
        }
    }
    else DrawWinScene(scene, ctx)
}

/**
 * v0.6.67 (update 451): the layout windows that get More (they showed all nine actions and two status lines at once). The others
 * already have a compact design of their own (Channel grid's More, Cinema's icons, Bubbles, Cards, Memory card, Arctic's drawer;
 * Airy and the Discover card joined the list below) or are a console-style menu list by design (Arcade, Camera, Terminal, Cross, Night, Side, Panels, Magazine, Shop,
 * Storage, Box, Orbit, Blades).
 */
/** 523x: the height the Back hint takes under a scene (hint 28 dp + 4 dp gap). */
internal val BACK_HINT_ROOM = 32.dp

internal val MORE_SCENES = setOf(
    WinScene.VOLT_PANEL, WinScene.INDEX_CARD, WinScene.TWIN_HINGE, WinScene.GALLERY_PLACARD, WinScene.LIVE_PANEL, WinScene.DASH_CARD,
    WinScene.SPOT_POSTER, WinScene.HUB_PLATE, WinScene.CHIP_SHEET, WinScene.LIBRARY_PAGE, WinScene.TIMELINE_ENTRY, WinScene.HERO_BANNER,
    WinScene.TILE_CARD, WinScene.POCKET_LCD, WinScene.DISC_PANEL, WinScene.CORE_PANEL, WinScene.CUBE_FACE, WinScene.RECORD_SLEEVE,
    WinScene.CASE_MEDIA, WinScene.FILE_CARD, WinScene.STUDIO_PANEL,
    // (Update 477, D266: Airy's eight round keys took two rows on the KONKR and the chips' second line — Played, ★ — was not
    // drawn. Play, Details, Back, Inspect and More in one row; the rest opens in the panel's well with More.)
    WinScene.AIRY_PANEL,
    // (Update 529, master sprint Phase 3, Flip 2 f529a: Resume's discover card showed all seven actions as chips — Play, Details,
    // Options, Achievements, Save sync, Inspect and the save line. It draws its keys with SceneKey, so it takes the approved row:
    // Play, Details, ••• and Inspect in view, the rest behind More in the same card.)
    WinScene.DISCOVER_CARD
)

/** Focus [f] once the actions it belongs to are drawn (More / Less swap places in the same frame). */
private fun moreRefocus(f: FocusRequester) {
    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ runCatching { f.requestFocus() } }, 90)
}

internal fun winPageTitle(page: WinPage): String = when (page) {
    WinPage.MAIN -> ""
    WinPage.DETAILS -> "Details"
    WinPage.OPTIONS -> "Options"
    WinPage.TROPHIES -> "Achievements"
}

/** Update 426: a layout window's page, as big as the window's room allows (max 1100 × the height), in [look]'s colours. */
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun SceneExpandedPage(look: WinLook, ctx: WinSceneCtx, page: WinPage, maxW: Dp, maxH: Dp, reveal: () -> Float) {
    ExpandedWinPage(look, ctx.name, ctx.console, page, maxH, reveal, ctx.pageBody) { compact ->
        androidx.compose.foundation.layout.FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically
        ) {
            // (673g: the page's keys one row of identical keys.)
            ButtonRow(ctx.buttons.map { it.label }) {
                UniformKeyRow(ctx.buttons.filterNot { it.status }, 12.dp) { a ->
                    WinButton(look, if (look.caps) a.label.uppercase() else a.label, if (a.focus != null) Modifier.focusRequester(a.focus) else Modifier, wideButton = false, compact = compact, onClick = a.onClick)
                }
            }
        }
    }
}

/** Update 426: the expanded page itself — header, the page filling the room, the page's keys ([keys]) along the bottom. */
@Composable
private fun ExpandedWinPage(
    look: WinLook, name: String, console: String, page: WinPage, maxH: Dp, reveal: () -> Float,
    body: @Composable (Modifier) -> Unit, keys: @Composable (Boolean) -> Unit
) {
    val shape = RoundedCornerShape(look.corner.coerceIn(6.dp, 26.dp))
    // (The window's own panel; a look whose parts float on the veil takes its details paper — the Wii window's white — and
    // only a look with neither gets a dark glass.)
    val own = look.panel != null || look.paper != null
    val panel = (if (look.bandedPanel) look.paper?.let { solid(it) } else null) ?: look.panel ?: look.paper?.let { solid(it) } ?: solid(Color(0xF2121519))
    val ink = if (own) look.ink else Color.White
    val muted = if (own) look.muted else Color.White.copy(alpha = 0.7f)
    val compact = maxH < 420.dp
    val enter = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(200)) }
    Column(
        Modifier.widthIn(max = 1100.dp).fillMaxWidth().height(maxH)
            .graphicsLayer {
                val k = enter.value * reveal().coerceIn(0f, 1f)
                alpha = k; val s = 0.96f + 0.04f * k; scaleX = s; scaleY = s
            }
            .clip(shape).background(panel)
            .then(if (look.frame != null && look.frameW > 0.dp) Modifier.border(look.frameW, look.frame, shape) else Modifier.border(1.dp, look.accent.copy(alpha = 0.45f), shape))
            .pointerInput(Unit) { detectTapGestures { } }
            .padding(horizontal = if (compact) 14.dp else 22.dp, vertical = if (compact) 10.dp else 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(width = 4.dp, height = if (compact) 30.dp else 40.dp).background(look.accent, RoundedCornerShape(2.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                androidx.compose.material3.Text(
                    winPageTitle(page).let { if (look.caps) it.uppercase() else it }, color = look.accent,
                    fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.Bold, fontFamily = if (look.mono) FontFamily.Monospace else null
                )
                StableFullText(name, color = ink, fontSize = if (compact) 17.sp else 22.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
            }
            androidx.compose.material3.Text(console, color = muted, fontSize = if (compact) 12.sp else 14.sp, maxLines = 2)
        }
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
        Box(Modifier.weight(1f).fillMaxWidth()) { body(Modifier.fillMaxSize()) }
        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
        keys(compact)
    }
}

/**
 * Update 213: the small line under the window's buttons, on every page: the game's save sync (a tap / A opens its
 * sync, or Settings › Sync when it isn't set up). An icon
 * with short words; stronger only when something needs you.
 */
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun WinStatusLine(look: WinLook) {
    val st = LocalWinStatus.current ?: return
    if (st.sync.quiet) return // (853)
    Spacer(Modifier.height(6.dp))
    // (Update 285, Toni: "make sure everything is to be seen": the chips go onto a second line when they don't fit beside
    // each other, each in full — they were cut with "…" and, on the Thor's top screen, cut off by the window's edge.)
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val sv = st.sync
        WinStatusChip(look, sv.icon, savesLabel(sv.text), urgent = sv.urgent, onClick = if (sv.inert) ({}) else if (sv.setUp) st.onSyncSetUp else st.onSync)
    }
}

@Composable
private fun WinStatusChip(look: WinLook, icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, urgent: Boolean, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    val shape = RoundedCornerShape(50)
    val warn = Color(0xFFFFB74D)
    Row(
        // (Update 478: 24 dp at least — a touch target — whatever the line height of its text: WinFullText's tighter line
        // made the chip 45 px on the Odin, under the gate's 24 dp.)
        Modifier.heightIn(min = 24.dp).clip(shape)
            .background(if (focused) look.btnOnFill else solid(if (urgent) warn.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.22f)))
            .then(if (urgent && !focused) Modifier.border(1.dp, warn.copy(alpha = 0.7f), shape) else Modifier)
            .clickable(interactionSource = source, indication = null) { sounds?.play(UiSound.SELECT); onClick() }
            .padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val ink = if (focused) look.btnOnInk else if (urgent) warn else Color.White.copy(alpha = 0.82f)
        androidx.compose.material3.Icon(icon, null, tint = ink, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        // (Update 478, D271: a long status — "Saves: up to date · 14 min ago" on a narrow key — slides instead of being cut.)
        WinFullText(
            text, color = ink, fontSize = 11.sp, fontWeight = if (urgent) FontWeight.Bold else FontWeight.Medium, maxLines = 2,
            fontFamily = if (look.mono) FontFamily.Monospace else null
        )
    }
}

/** Update 125: one row of the window's own lists (options, achievements), in its colours and button shape. */
@Composable
private fun WinRow(look: WinLook, modifier: Modifier = Modifier, onClick: () -> Unit, minHeight: Dp = 44.dp, content: @Composable androidx.compose.foundation.layout.RowScope.(Boolean) -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    val shape: Shape = when (look.btn) {
        Btn.PILL -> RoundedCornerShape(14.dp)
        Btn.ROUNDED -> RoundedCornerShape(10.dp)
        Btn.SQUARE -> RoundedCornerShape(0.dp)
        Btn.LCD -> RoundedCornerShape(6.dp)
        Btn.TEXT -> RoundedCornerShape(4.dp)
        Btn.TAB -> RoundedCornerShape(topStart = 4.dp, topEnd = 12.dp, bottomEnd = 4.dp, bottomStart = 4.dp)
    }
    Row(
        modifier.fillMaxWidth().heightIn(min = minHeight)
            .clip(shape)
            .background(if (focused) look.btnOnFill else if (look.btn == Btn.TEXT) solid(Color.Transparent) else look.btnFill)
            .then(if (look.btnBorder != null) Modifier.border(if (focused) 2.dp else 1.dp, if (focused) look.accent else look.btnBorder, shape) else Modifier)
            .clickable(interactionSource = source, indication = null) { sounds?.play(UiSound.SELECT); onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) { content(focused) }
}

/** Update 125: the game's options as a page of the window (they used to open a separate menu over it). */
@Composable
private fun WindowOptions(look: WinLook, options: List<WinOption>, listFocus: FocusRequester, modifier: Modifier) {
    val paper = LocalNativePageHost.current?.paper ?: look.paper ?: Color(0xFF15181E) // (529k: a native page draws on its card)
    Column(
        modifier.background(paper).pageScroll().padding(if (LocalNativePageHost.current != null) 4.dp else 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEachIndexed { i, opt ->
            WinRow(look, if (i == 0) Modifier.focusRequester(listFocus) else Modifier, onClick = opt.onClick) { on ->
                Column(Modifier.weight(1f)) {
                    val ink = when {
                        on -> look.btnOnInk
                        opt.destructive -> com.shelf.launcher.ui.theme.dangerOn(look.btnInk)
                        else -> look.btnInk
                    }
                    // (Phase 6, 12 Nov, rule 11 / static TRUNCATE: an option's long name ended in "…" (Night's Options page, the
                    // ShelfTextRoboTest). Whole now: two lines, then a readable smaller size, then it slides.)
                    WinFullText(
                        if (look.caps) opt.label.uppercase() else opt.label, color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 2, fontFamily = if (look.mono) FontFamily.Monospace else null, lineHeight = 18.sp
                    )
                    // (529l, KONKR k529s1: Coverflow details' narrower page showed "Sync, second screen, artwork, look — for" - the
                    // line slid with its end out of view. A line that doesn't fit takes a second line before it slides.)
                    opt.sub?.let {
                        WinFullText(it, color = ink.copy(alpha = 0.72f), fontSize = 11.sp, maxLines = 2, fontFamily = if (look.mono) FontFamily.Monospace else null, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}

private val LockedGrey = androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) })

/**
 * Update 125: the game's achievements as a page of the window, in its style: how many you have, then each one —
 * earned in colour, still to get in grey.
 * Update 132: the first row is the order (A steps through Set order, Still to get first, Earned first, Latest earned
 * first, Most points first, Rarest first; it stays for every game), and A on an achievement opens it under itself: all
 * of what it asks, when you earned it, how many players have it, and the comments people left on RetroAchievements.
 */
@Composable
private fun WindowTrophies(look: WinLook, g: Game, state: LauncherUiState, listFocus: FocusRequester, modifier: Modifier, onLoadComments: (Int) -> Unit = {}) {
    val paper = LocalNativePageHost.current?.paper ?: look.paper ?: Color(0xFF15181E) // (529k: a native page draws on its card)
    val light = LocalNativePageHost.current?.let { !it.dark } ?: ((paper.red * 0.3f + paper.green * 0.59f + paper.blue * 0.11f) > 0.6f)
    val ink = if (light) Color(0xFF2E3640) else Color.White
    val details = state.raAchievementDetails[g.stableKey]
    val picked = Features.winTrophyOrder.state.value
    val order = remember(details, picked) { trophyOrderFor(details.orEmpty(), picked) }
    val list = remember(details, order) { trophyOrder(details.orEmpty(), order) }
    val earned = details.orEmpty().count { it.isUnlocked }
    val total = details.orEmpty().size
    var openId by remember(g.stableKey) { mutableStateOf<Int?>(null) }
    // (529o, ×1.3 KONKR: on a native page the card's label already says Achievements - the counter is the count alone, one
    // line, and the card's well is the margin; "Achievements / 8 / 10" took two lines and no achievement row was left in view.)
    val native = LocalNativePageHost.current != null
    // The order: A steps to the next one.
    val orderRow: @Composable (Modifier, Boolean) -> Unit = { m, compact ->
        WinRow(look, m.focusRequester(listFocus), onClick = {
            Features.winTrophyOrder.value = nextTrophyOrder(details.orEmpty(), order)
        }, minHeight = if (compact) 38.dp else 44.dp) { on ->
            val rowInk = if (on) look.btnOnInk else look.btnInk
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.SwapVert, null, tint = rowInk, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            androidx.compose.material3.Text(
                // (529p, ×1.3 KONKR Coverflow details: one line cut it to "Order: Set" beside the hint - it wraps whole now.)
                // (529r: on the count's line - compact - its swap icon says "order"; the order's own name is whole.)
                (if (compact) (if (look.caps) order.label.uppercase() else order.label) else if (look.caps) "ORDER: " + order.afterOrder.uppercase() else "Order: " + order.afterOrder),
                color = rowInk, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 2, lineHeight = 16.sp, modifier = Modifier.weight(1f), fontFamily = if (look.mono) FontFamily.Monospace else null
            )
            // (529r: on a native page - a narrow card - the hint is the controller's A in its ring, as the window's "Ⓑ Back"
            // is drawn, so "Order: Set order" keeps one line; the words stay on the wider shared page.)
            if (native || compact) Box(Modifier.size(18.dp).border(1.dp, rowInk.copy(alpha = 0.55f), androidx.compose.foundation.shape.CircleShape)
                .semantics { contentDescription = "A: next order" }, contentAlignment = Alignment.Center) { InkGlyph("A", rowInk.copy(alpha = 0.7f), 11.dp) }
            else androidx.compose.material3.Text("A: next", color = rowInk.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 1, lineHeight = 14.sp)
        }
    }
    val progress: @Composable (Modifier) -> Unit = { m ->
        Box(m.clip(RoundedCornerShape(3.dp)).background(ink.copy(alpha = 0.18f))) {
            Box(Modifier.fillMaxWidth(if (total == 0) 0f else earned.toFloat() / total).fillMaxHeight().background(look.accent))
        }
    }
    // (529r, owner P0 "the first achievement must be fully visible": on a short page - a native card, or a shared page under
    // trophiesTightBelow - the order control sits on the count's line and the progress bar becomes a thin line under it, so
    // the list starts with the achievements; nothing is dropped. Taller pages keep the order as the list's first row.)
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.background(paper).padding(if (native) 4.dp else 10.dp)) {
    val tight = native || maxHeight < TROPHIES_TIGHT_BELOW.dp
    // (688a, H16 TV room x1.3 at KONKR size: the window on the set's screen is ~190 dp wide - on the count's line "Set order" had
    // 20 px and broke inside its words, and beside a 36 dp badge and the points an achievement's name had 80 px ("Unbreakable"
    // broke). On a page this narrow the order takes its own line under the count, and the points go under a smaller badge, so the
    // name gets the row's width. Wider pages are unchanged.)
    val narrow = !native && maxWidth < TROPHIES_NARROW_BELOW.dp
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.EmojiEvents, null, tint = look.accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            androidx.compose.material3.Text(
                // (on a short page the page's own title says Achievements; the line keeps the count and the order control)
                (if (native || tight) "" else if (look.caps) "ACHIEVEMENTS  " else "Achievements  ") + "$earned / $total", color = ink, fontSize = 15.sp,
                fontWeight = FontWeight.Bold, fontFamily = if (look.mono) FontFamily.Monospace else null, maxLines = 1, lineHeight = 19.sp
            )
            Spacer(Modifier.width(10.dp))
            if (tight && !narrow) orderRow(Modifier.weight(1f), true) else progress(Modifier.weight(1f).height(if (narrow) 3.dp else 5.dp))
        }
        if (narrow) { Spacer(Modifier.height(4.dp)); orderRow(Modifier.fillMaxWidth(), true) }
        else if (tight) { Spacer(Modifier.height(4.dp)); progress(Modifier.fillMaxWidth().height(3.dp)) }
        Spacer(Modifier.height(if (native) 6.dp else 8.dp))
        val on6 = remember { intArrayOf(-1) } // (899: the achievement the controller is on; L2 / R2 go six on, as in every achievement list)
        val focusTo = androidx.compose.ui.platform.LocalFocusManager.current
        Column(Modifier.fillMaxWidth().weight(1f).onPreviewKeyEvent { e ->
            val dir = when (e.key) { androidx.compose.ui.input.key.Key.ButtonL2 -> -1; androidx.compose.ui.input.key.Key.ButtonR2 -> 1; else -> return@onPreviewKeyEvent false }
            if (on6[0] < 0) return@onPreviewKeyEvent false
            if (e.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) repeat(kotlin.math.abs(achJump(on6[0], dir, list.size) - on6[0])) {
                focusTo.moveFocus(if (dir > 0) androidx.compose.ui.focus.FocusDirection.Down else androidx.compose.ui.focus.FocusDirection.Up)
            }
            true
        }.pageScroll(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            if (!tight && !narrow) orderRow(Modifier, false)
            list.forEachIndexed { at, a ->
                androidx.compose.runtime.key(a.id) {
                    val opened = openId == a.id
                    // (Achievements compact hotfix, update 529: opening an achievement shows its facts; its comments are a folded row
                    // of their own, fetched only when opened.)
                    WinRow(look, Modifier.onFocusChanged { WinAchAt.focus(a.id, it.isFocused); if (it.isFocused) on6[0] = at else if (on6[0] == at) on6[0] = -1 }, onClick = { openId = if (opened) null else a.id }) { on ->
                        val rowInk = if (on) look.btnOnInk else look.btnInk
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                com.shelf.launcher.data.RaBadges.url(a.badgeName), a.title, contentScale = ContentScale.Crop,
                                colorFilter = if (a.isUnlocked) null else LockedGrey, alpha = if (a.isUnlocked) 1f else 0.55f,
                                modifier = Modifier.size(if (narrow) 28.dp else 36.dp).clip(RoundedCornerShape(6.dp))
                            )
                            if (narrow) a.points?.let {
                                androidx.compose.material3.Text("$it", color = rowInk.copy(alpha = if (a.isUnlocked) 0.9f else 0.5f), fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 14.sp, maxLines = 1, softWrap = false)
                            }
                        }
                        Spacer(Modifier.width(if (narrow) 6.dp else 10.dp))
                        Column(Modifier.weight(1f)) {
                            // (Rule 11, achievements hotfix 529: no "…" - the name wraps whole; the description is whole once the row is
                            // open (A), and while it's closed it fits two lines by shrinking readably, then slides.)
                            // (529r, owner P0 - Coverflow ×1.3 showed a sliver of the first row: these texts took the theme's 24 sp line,
                            // so a 13 sp name in two lines was ~62 dp at ×1.3. Their own line heights now - same size, nothing hidden.)
                            androidx.compose.material3.Text(
                                a.title ?: "Achievement", color = rowInk.copy(alpha = if (a.isUnlocked || on) 1f else 0.62f), fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold, fontFamily = if (look.mono) FontFamily.Monospace else null, lineHeight = 17.sp
                            )
                            a.description?.let {
                                if (opened) androidx.compose.material3.Text(
                                    it, color = rowInk.copy(alpha = if (a.isUnlocked || on) 0.78f else 0.5f), fontSize = 11.sp, lineHeight = 14.sp
                                ) else WinFullText(it, color = rowInk.copy(alpha = if (a.isUnlocked || on) 0.78f else 0.5f), fontSize = 11.sp, maxLines = 2, lineHeight = 14.sp)
                            }
                        }
                        if (!narrow) a.points?.let {
                            Spacer(Modifier.width(8.dp))
                            androidx.compose.material3.Text("$it", color = rowInk.copy(alpha = if (a.isUnlocked) 0.9f else 0.5f), fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
                        }
                    }
                    AchDetailReveal(opened) { TrophyMore(look, ink, a, state.raComments[a.id], a.id in state.raCommentsLoading) { onLoadComments(a.id) } }
                }
            }
        }
    }
}
}

/** Update 132: the achievements page's order ([Features.TrophyOrder]); ties keep the set's own order. */
internal fun trophyOrder(all: List<com.shelf.launcher.data.RaAchievementDetail>, order: Features.TrophyOrder): List<com.shelf.launcher.data.RaAchievementDetail> {
    val set = all.sortedWith(com.shelf.launcher.data.RA_DISPLAY_ORDER)
    fun earnedAt(a: com.shelf.launcher.data.RaAchievementDetail) = a.dateEarnedHardcore ?: a.dateEarned ?: ""
    return when (order) {
        Features.TrophyOrder.SET -> set
        Features.TrophyOrder.TO_GET -> set.sortedBy { it.isUnlocked }
        Features.TrophyOrder.EARNED -> set.sortedBy { !it.isUnlocked }
        Features.TrophyOrder.LATEST -> set.filter { it.isUnlocked }.sortedByDescending { earnedAt(it) } + set.filter { !it.isUnlocked }
        Features.TrophyOrder.POINTS -> set.sortedByDescending { it.points ?: 0 }
        Features.TrophyOrder.RARE -> set.sortedBy { it.unlockPercent ?: 101f }
        Features.TrophyOrder.LOCKED -> set.filter { !it.isUnlocked }
        Features.TrophyOrder.UNLOCKED -> set.filter { it.isUnlocked }
        Features.TrophyOrder.NEXT -> set.filter { !it.isUnlocked }.sortedByDescending { it.unlockPercent ?: -1f }
    }
}

/**
 * 839: the orders that say something about this set, as A steps through them - the ones that leave achievements out first after the
 * set's own; no points on Steam, no "Locked only" when nothing is, no "Next up" without players' numbers. Pure.
 */
internal fun trophyOrders(all: List<com.shelf.launcher.data.RaAchievementDetail>): List<Features.TrophyOrder> {
    val got = all.count { it.isUnlocked }
    val mixed = got in 1 until all.size
    val rated = all.any { it.unlockPercent != null }
    return listOf(Features.TrophyOrder.SET, Features.TrophyOrder.LOCKED, Features.TrophyOrder.UNLOCKED, Features.TrophyOrder.NEXT, Features.TrophyOrder.TO_GET,
        Features.TrophyOrder.EARNED, Features.TrophyOrder.LATEST, Features.TrophyOrder.POINTS, Features.TrophyOrder.RARE).filter { o -> when (o) {
            Features.TrophyOrder.SET -> true
            Features.TrophyOrder.NEXT -> rated && got < all.size
            Features.TrophyOrder.RARE -> rated
            Features.TrophyOrder.POINTS -> all.any { (it.points ?: 0) > 0 }
            Features.TrophyOrder.LATEST -> got > 0
            else -> mixed
        } }
}

/** 839: the order a set is shown in: the one you picked, or the set's own where yours would say nothing here. Pure. */
internal fun trophyOrderFor(all: List<com.shelf.launcher.data.RaAchievementDetail>, picked: Features.TrophyOrder): Features.TrophyOrder =
    if (picked in trophyOrders(all)) picked else Features.TrophyOrder.SET

/** 839: the order after [now] for this set. Pure. */
internal fun nextTrophyOrder(all: List<com.shelf.launcher.data.RaAchievementDetail>, now: Features.TrophyOrder): Features.TrophyOrder =
    trophyOrders(all).let { it[(it.indexOf(now) + 1) % it.size] }

/** Update 132: under an opened achievement — when you earned it, how rare it is, and the comments people left. */
@Composable
private fun TrophyMore(look: WinLook, ink: Color, a: com.shelf.launcher.data.RaAchievementDetail, comments: List<com.shelf.launcher.data.RaComment>?, loading: Boolean, onLoad: () -> Unit) {
    var commentsOpen by remember(a.id) { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = commentsOpen) { commentsOpen = false }
    Column(
        Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, bottom = 4.dp)
            .clip(RoundedCornerShape(8.dp)).background(ink.copy(alpha = 0.07f)).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val facts = buildList {
            (a.dateEarnedHardcore ?: a.dateEarned)?.let { add(("Earned " + earnedDay(it)).trim() + if (a.dateEarnedHardcore != null) " (hardcore)" else "") }
            a.unlockPercent?.let { add("%.1f %% of players have it".format(it)) }
            if (a.isMissable) add("Missable")
        }
        if (facts.isNotEmpty()) androidx.compose.material3.Text(facts.joinToString("  ·  "), color = look.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 15.sp)
        WinRow(look, onClick = { commentsOpen = !commentsOpen; if (commentsOpen && comments == null && !loading) onLoad() }) { on ->
            val rowInk = if (on) look.btnOnInk else look.btnInk
            androidx.compose.material3.Text(
                (if (look.caps) "COMMENTS" else "Comments") + (comments?.let { "  ${it.size}" } ?: ""), color = rowInk, fontSize = 12.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontFamily = if (look.mono) FontFamily.Monospace else null
            )
            AchChevron(commentsOpen, rowInk)
        }
        AchPanelBody(commentsOpen) { Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { when {
            comments == null && loading -> androidx.compose.material3.Text("Loading comments…", color = ink.copy(alpha = 0.6f), fontSize = 11.sp)
            comments == null -> androidx.compose.material3.Text("Couldn't load the comments (no connection?). Close Comments and open them again to try again.", color = ink.copy(alpha = 0.6f), fontSize = 11.sp)
            comments.isEmpty() -> androidx.compose.material3.Text("No comments yet.", color = ink.copy(alpha = 0.6f), fontSize = 11.sp)
            else -> {
                comments.take(8).forEach { cm ->
                    Column {
                        WinFullText(
                            (cm.User ?: "Player") + (cm.Submitted?.let { "  ·  " + earnedDay(it) } ?: ""),
                            color = ink.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                        )
                        androidx.compose.material3.Text(cm.CommentText.orEmpty().trim(), color = ink, fontSize = 11.sp)  // (whole, rule 11)
                    }
                }
                // (The page shows the newest 8; the rest are never hidden silently - Full list has them all, with Load older.)
                if (comments.size > 8) androidx.compose.material3.Text(
                    "8 of ${comments.size} comments here - Full list shows them all.", color = ink.copy(alpha = 0.6f), fontSize = 11.sp
                )
            }
        } } }
    }
}

@Composable
private fun WinText(look: WinLook, text: String, color: Color, size: Int, weight: FontWeight, shadow: Boolean = false) {
    // (Update 285, Toni: everything to be seen — up to two lines, smaller until it fits. Update 478, D271: then it slides —
    // a very long name stopped at two lines, cut, in the TV / Layout Studio windows.)
    WinFullText(
        if (look.caps) text.uppercase() else text, color = color, fontSize = size.sp, fontWeight = weight, maxLines = 2,
        fontFamily = if (look.mono) FontFamily.Monospace else null,
        style = if (shadow) nameTextStyle(com.shelf.launcher.data.NameBackdrop.SHADOW) else androidx.compose.material3.LocalTextStyle.current
    )
}

/** One of the window's buttons, drawn in the layout's own way; the one the D-pad is on takes the "on" colours. */
@Composable
private fun WinButton(look: WinLook, label: String, modifier: Modifier, wideButton: Boolean, stretch: Boolean = false, compact: Boolean = false, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val sounds = LocalUiSounds.current
    LaunchedEffect(focused) { if (focused) sounds?.play(UiSound.MOVE) }
    val shape: Shape = when (look.btn) {
        Btn.PILL -> RoundedCornerShape(50)
        Btn.ROUNDED -> RoundedCornerShape(10.dp)
        Btn.SQUARE -> RoundedCornerShape(0.dp)
        Btn.LCD -> RoundedCornerShape(6.dp)
        Btn.TEXT -> RoundedCornerShape(4.dp)
        Btn.TAB -> RoundedCornerShape(topStart = 4.dp, topEnd = 14.dp, bottomEnd = 4.dp, bottomStart = 4.dp)
    }
    val w = when {
        look.btn == Btn.TEXT || stretch -> null
        wideButton -> 200.dp
        look.btn == Btn.SQUARE -> 130.dp
        else -> 140.dp
    }
    val h = if (compact) 32.dp else when (look.btn) { Btn.TEXT -> 34.dp; Btn.LCD -> 36.dp; else -> 44.dp }
    val uniformKey = LocalUniformKey.current
    Box(
        modifier
            // (Update 129: at least this wide, wider when its word needs it — "Achievements" used to end in "…".)
            .then(if (w != null) Modifier.widthIn(min = w) else Modifier)
            .height(h)
            // (673g, owner brief 15 Nov: "Button sizes must not change when an action becomes focused" - in a uniform group the
            // lit key keeps its size; its fill and edge show it.)
            .graphicsLayer { if (look.btn != Btn.TEXT && !uniformKey) { val k = if (focused) 1.05f else 1f; scaleX = k; scaleY = k } }
            .clip(shape)
            .background(if (focused) look.btnOnFill else look.btnFill)
            .then(if (look.btnBorder != null) Modifier.border(if (focused && look.btn != Btn.SQUARE) 2.5.dp else 1.5.dp, if (focused) look.accent else look.btnBorder, shape) else Modifier)
            // (682ag: a page row's measuring reference is drawn, never focused, touched or heard - LocalMeasureOnly)
            .then(if (LocalMeasureOnly.current) Modifier else Modifier.clickable(interactionSource = source, indication = null) { sounds?.play(UiSound.SELECT); onClick() })
            .padding(horizontal = if (look.btn == Btn.TEXT) 6.dp else if (compact) 6.dp else 14.dp),
        contentAlignment = if (look.btn == Btn.TEXT) Alignment.CenterStart else Alignment.Center
    ) {
        if (look.btn == Btn.TEXT) {
            // The Cross menu's words: the one you're on bigger and glowing.
            androidx.compose.material3.Text(
                label, color = if (focused) look.btnOnInk else look.btnInk, fontSize = if (focused) 19.sp else 16.sp,
                fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1,
                style = if (focused) androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(Color.White.copy(alpha = 0.9f), blurRadius = 14f)) else androidx.compose.ui.text.TextStyle.Default
            )
        } else if (uniformKey) {
            // (673g: in a uniform group every key is as wide as the widest word needs at the full size - nothing shrinks, and
            // the group measures this text's own width (a BoxWithConstraints can't be asked for it).)
            androidx.compose.material3.Text(
                label, color = if (focused) look.btnOnInk else look.btnInk, fontSize = (if (compact) 12f else if (look.btn == Btn.LCD) 13f else 15f).sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, fontFamily = if (look.mono) FontFamily.Monospace else null   // qa-ok: TRUNCATE-CLIP (its group is as wide as its word)
            )
        } else androidx.compose.foundation.layout.BoxWithConstraints(contentAlignment = Alignment.Center) {
            // (Update 476, D259: in a row where one word had to shrink — "Full details" on the TV's Details page — its
            // neighbours kept the full size: three sizes in one row. Each button measures the size its word fits at (the
            // real text layout, 0.5 sp steps down to 9 sp — what auto-size did); the row's buttons share the smallest
            // (LocalButtonRowSize); alone, a button keeps its own. 476a read the size back from auto-size's layout, which
            // reports the asked size, not the one drawn: the TV still showed three sizes on hardware.)
            val base = if (compact) 12f else if (look.btn == Btn.LCD) 13f else 15f
            val family = if (look.mono) FontFamily.Monospace else null
            val measurer = androidx.compose.ui.text.rememberTextMeasurer()
            val textStyle = androidx.compose.material3.LocalTextStyle.current
            val maxW = constraints.maxWidth
            val own = remember(label, maxW, base, family, textStyle) {
                buttonFitSize(base) { sz ->
                    maxW == androidx.compose.ui.unit.Constraints.Infinity || measurer.measure(label,
                        textStyle.merge(androidx.compose.ui.text.TextStyle(fontSize = sz.sp, fontWeight = FontWeight.SemiBold, fontFamily = family)),
                        maxLines = 1, softWrap = false).size.width <= maxW
                }
            }
            val row = LocalButtonRowSize.current
            LaunchedEffect(row, own) { if (row != null) row.floatValue = sharedButtonSize(row.floatValue, own) }
            val size = row?.let { minOf(own, it.floatValue) } ?: own
            androidx.compose.material3.Text(
                label, color = if (focused) look.btnOnInk else look.btnInk, fontSize = size.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, fontFamily = family   // qa-ok: TRUNCATE-CLIP (sized to fit its button: buttonFitSize)
            )
        }
    }
}

/** Update 476 (D259): the font size (sp) the buttons of one row share — set by [ButtonRow], lowered by any button that shrank. */
internal val LocalButtonRowSize = androidx.compose.runtime.compositionLocalOf<androidx.compose.runtime.MutableFloatState?> { null }

/** Update 476 (D259): the largest size from [base] sp down to 9 sp, in 0.5 sp steps, at which [fits]; 9 when none does. */
internal fun buttonFitSize(base: Float, fits: (Float) -> Boolean): Float {
    var s = base
    while (s > 9f && !fits(s)) s -= 0.5f
    return s.coerceAtLeast(9f)
}

/** The row's shared size after a button laid its word out at [used] sp (only ever goes down; NaN / unset sizes ignored). */
internal fun sharedButtonSize(current: Float, used: Float): Float = if (used.isNaN() || used <= 0f) current else minOf(current, used)

/**
 * 672a: the width (px) each of the TV strip's compact keys needs for its whole word at the keys' own size ([WinButton] compact:
 * 12 sp SemiBold in the look's family, 6 dp each side) and 2 dp to spare - the size asked for, never a shrunk one.
 */
@Composable
private fun tvKeyNeeds(look: WinLook, labels: List<String>): List<Int> {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val textStyle = androidx.compose.material3.LocalTextStyle.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val family = if (look.mono) FontFamily.Monospace else null
    val size = if (look.btn == Btn.TEXT) 19.sp else 12.sp
    return remember(labels, textStyle, density, family, size) {
        val chrome = with(density) { 14.dp.roundToPx() }
        labels.map { l ->
            measurer.measure(l, textStyle.merge(androidx.compose.ui.text.TextStyle(fontSize = size, fontWeight = FontWeight.SemiBold, fontFamily = family)),
                maxLines = 1, softWrap = false).size.width + chrome
        }
    }
}

/**
 * 672a (pure, CompactX13Fixes672Test): the TV strip's keys in rows of (key, weight). Every word fitting an equal share: one row of
 * equal keys (the look as before). Else, all words fitting the strip: one row, each key weighted by its word (so each gets at
 * least its word). Else the fewest rows that keep every word whole, Play first ([pageBarRows]: Play | Back over Full details).
 */
internal fun tvKeyRows(need: List<Int>, width: Int, gap: Int): List<List<Pair<Int, Float>>> {
    if (need.isEmpty()) return emptyList()
    fun row(ix: List<Int>): List<Pair<Int, Float>> {
        val share = (width - gap * (ix.size - 1)) / ix.size
        return if (ix.all { need[it] <= share }) ix.map { it to 1f } else ix.map { it to need[it].coerceAtLeast(1).toFloat() }
    }
    if (width <= 0 || need.sum() + gap * (need.size - 1) <= width) return listOf(row(need.indices.toList()))
    return pageBarRows(need, width, gap).map { row(it) }
}

/** Update 476 (D259): [content]'s buttons share one font size; [key] (the labels) starts it afresh when the words change. */
@Composable
private fun ButtonRow(key: Any, content: @Composable () -> Unit) {
    val size = remember(key) { androidx.compose.runtime.mutableFloatStateOf(99f) }
    androidx.compose.runtime.CompositionLocalProvider(LocalButtonRowSize provides size) { content() }
}

/**
 * 529k: a page drawn inside a layout's own card (ShelfFamilyPages and the next families): its paper (the card's well shows
 * through: transparent), whether that card is dark, and what the card already shows beside the page - the case / cover, the
 * game's name - so Details does not repeat them.
 */
internal class NativePageHost(val paper: Color, val dark: Boolean, val showsCover: Boolean, val showsName: Boolean)
internal val LocalNativePageHost = androidx.compose.runtime.staticCompositionLocalOf<NativePageHost?> { null }

/** The details page inside the window (its story, facts, play time and achievements), in the layout's colours. */
@Composable
private fun WindowDetails(look: WinLook, g: Game, state: LauncherUiState, cover: String?, modifier: Modifier,
    /** 682j: on a layout's own Details page the story is the page's own first stop (an invisible one that scrolls with the
     *  D-pad, as ScrollStop) - a page turn lights it, never Play. Null on the shared page (its own rule: Play). */
    focus: FocusRequester? = null) {
    val paper = LocalNativePageHost.current?.paper ?: look.paper ?: Color(0xFF15181E) // (529k: a native page draws on its card)
    val light = LocalNativePageHost.current?.let { !it.dark } ?: ((paper.red * 0.3f + paper.green * 0.59f + paper.blue * 0.11f) > 0.6f)
    val ink = if (light) Color(0xFF2E3640) else Color.White
    val muted = if (light) Color(0xFF6A7584) else Color.White.copy(alpha = 0.7f)
    val meta = state.metadata[g.stableKey]
    val titles = LocalTitleOptions.current
    // (Update 476, D253: on a narrow page — Cross's column beside its options, the half-width cards of Stacks / Box / Pocket —
    // the full-height cover took all but 61 dp and the text broke mid-word over 114 lines. The text keeps at least
    // DETAILS_MIN_TEXT; the cover shrinks first (top-aligned, its shape kept), and when even a small cover doesn't fit beside
    // the text it goes above it. Nothing is hidden: every fact and the whole story stay on the page.)
    // (529o, ×1.3 KONKR: on a native page the card's well already has its margin - 16 dp more left three lines of text.)
    BoxWithConstraints(modifier.background(paper).padding(if (LocalNativePageHost.current != null) 6.dp else 16.dp)) {
    val host = LocalNativePageHost.current
    // (529k: on a native page the card shows the case beside it already - no second cover.)
    val fit = if (host?.showsCover == true) null else detailsCoverFit(maxWidth.value, maxHeight.value)
    val stackedCoverH = minOf(maxHeight * 0.45f, 160.dp)
    val coverBox: @Composable (Modifier) -> Unit = { m ->
        Box(m.coverShape(wholeShape(cover), up = 0f, across = 0f).clip(RoundedCornerShape(8.dp)).background(placeholderBrush(g.hue))) {
            // (Update 202: the cover's file's flat strips trimmed — rememberCoverRequest; Crop fills the place.)
            if (cover != null) SmartArt(cover, null, Modifier.fillMaxSize(), request = rememberCoverRequest(cover))
            else if (g.appPackage != null) WinAppArt(g.appPackage!!, Modifier.fillMaxSize()) else NoArtThumb(g)
        }
    }
    val stacked = fit == null && host?.showsCover != true
    Row(Modifier.fillMaxSize()) {
        if (fit != null) {
            coverBox(Modifier.width(fit.dp).aspectRatio(0.72f))
            Spacer(Modifier.width(DETAILS_GAP.dp))
        }
        val storyScroll = androidx.compose.foundation.rememberScrollState()
        Column(Modifier.weight(1f).fillMaxHeight().then(if (focus != null) Modifier.storyStop(focus, storyScroll) else Modifier).pageScroll(storyScroll)) {
            if (stacked) {
                coverBox(Modifier.height(stackedCoverH).aspectRatio(0.72f))
                Spacer(Modifier.height(10.dp))
            }
            // (Update 470, long-name run: "From TV / Animation" and the rest of the name was cut at two lines — the column
            // scrolls, so the name and the facts wrap in full.)
            // (Update 471: no word split across lines — "(Parmentat / ion)" in the Box's narrow column; the size steps down instead.)
            if (host?.showsName != true) WholeWordsText(titles.display(g.name), color = ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = if (look.mono) FontFamily.Monospace else null,
                modifier = Modifier.fillMaxWidth())
            val facts = listOfNotNull(
                titles.console(g.platform), meta?.releaseYear?.toString(), meta?.developer,
                meta?.genres?.take(2)?.joinToString(", ")?.takeIf { it.isNotBlank() }
            ).joinToString("  ·  ")
            // (529o: the theme's 24 sp line made each wrapped fact line twice as tall as its words at ×1.3.)
            androidx.compose.material3.Text(facts, color = muted, fontSize = 12.sp, lineHeight = 16.sp)
            Spacer(Modifier.height(8.dp))
            val list = state.raAchievementDetails[g.stableKey].orEmpty()
            val p = state.raProgress[g.stableKey]
            val total = if (list.isNotEmpty()) list.size else p?.NumPossibleAchievements ?: 0
            val earned = if (list.isNotEmpty()) list.count { it.isUnlocked } else p?.NumAchieved ?: 0
            val played = listOfNotNull(
                state.playtime[g.stableKey]?.takeIf { it > 0L }?.let { "Played " + stylePlaytime(it) },
                state.lastPlayedAt[g.stableKey]?.let { "Last played " + dayInLine(lastPlayedLabel(it)) },
                if (total > 0) "Achievements $earned / $total" else null
            )
            if (played.isNotEmpty()) {
                androidx.compose.material3.Text(played.joinToString("  ·  "), color = if (light) ShelfTheme.accent else look.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
                Spacer(Modifier.height(8.dp))
            }
            androidx.compose.material3.Text(meta?.summary?.takeIf { it.isNotBlank() } ?: "No description yet.", color = ink.copy(alpha = 0.9f), fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
    }
}

/** 529r: a shared Achievements page shorter than this (dp) puts its order control on the count's line. */
internal const val TROPHIES_TIGHT_BELOW = 330f
/** 688a: below this width (dp) the achievements page gives the order its own line and the names the row (the TV room's set). */
internal const val TROPHIES_NARROW_BELOW = 240f

internal const val DETAILS_MIN_TEXT = 200f   // dp the details text column keeps, at least (≈ 28 characters of 13 sp)
internal const val DETAILS_GAP = 14f
internal const val DETAILS_MIN_COVER = 64f

/**
 * Update 476 (D253): the cover's width (dp) on the details page of [w] x [h] dp (inside its padding): full height (0.72 : 1)
 * when the text still keeps [DETAILS_MIN_TEXT]; narrower (top-aligned) when not; null = no room beside the text even for a
 * [DETAILS_MIN_COVER] cover — the cover goes above the text.
 */
internal fun detailsCoverFit(w: Float, h: Float): Float? {
    val full = h * 0.72f
    val room = w - DETAILS_GAP - DETAILS_MIN_TEXT
    return when {
        room >= full -> full
        room >= DETAILS_MIN_COVER -> room
        else -> null
    }
}

/** (529o) Controller buttons that, finding nothing lit in the game window after a touch, only put the focus back. */
internal val WIN_REHOME_LIGHT = setOf(
    android.view.KeyEvent.KEYCODE_BUTTON_A, android.view.KeyEvent.KEYCODE_BUTTON_X, android.view.KeyEvent.KEYCODE_BUTTON_Y,
    android.view.KeyEvent.KEYCODE_BUTTON_START, android.view.KeyEvent.KEYCODE_ENTER, android.view.KeyEvent.KEYCODE_DPAD_CENTER,
    android.view.KeyEvent.KEYCODE_DPAD_UP, android.view.KeyEvent.KEYCODE_DPAD_DOWN, android.view.KeyEvent.KEYCODE_DPAD_LEFT,
    android.view.KeyEvent.KEYCODE_DPAD_RIGHT
)

/** (529o) …and the page keys, which are then delivered to it, so the first press after a touch turns the page. */
internal val WIN_REHOME_DELIVER = setOf(
    android.view.KeyEvent.KEYCODE_BUTTON_R1, android.view.KeyEvent.KEYCODE_BUTTON_L1,
    android.view.KeyEvent.KEYCODE_BUTTON_R2, android.view.KeyEvent.KEYCODE_BUTTON_L2
)


/** 682j: a page's text as a D-pad stop of its own (as [ScrollStop]): ▲ ▼ scroll it while there is more, then let the press move on. */
@Composable
internal fun Modifier.storyStop(focus: FocusRequester, scroll: androidx.compose.foundation.ScrollState): Modifier {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    return this.focusRequester(focus).onKeyEvent { e ->
        if (e.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onKeyEvent false
        when (e.key) {
            androidx.compose.ui.input.key.Key.DirectionDown -> if (scroll.value < scroll.maxValue) { scope.launch { scroll.animateScrollBy(scroll.readStep()) }; true } else false
            androidx.compose.ui.input.key.Key.DirectionUp -> if (scroll.value > 0) { scope.launch { scroll.animateScrollBy(-scroll.readStep()) }; true } else false
            else -> false
        }
    }.focusable()
}
