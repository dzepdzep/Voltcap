package com.shelf.launcher.ui

import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.legibleOn

/*
 * Updates 333 / 334: the status bar dressed for the layout it's on (Settings › Look & feel › "Status bar matches the
 * layout", on). One status bar (HomeChrome.StatusBar — everything it shows and does unchanged); per layout how it's put
 * together: what's behind it (nothing, an edge shade, a full-width toolbar, one box, separate small segments, an LCD
 * window, a printed label, a line under it), how its pieces are grouped and spaced and what sits between the groups, its
 * type (size, weight, capitals and spacing, a readout's digits, a pixel or a serif face, a glow), the shape of your
 * picture, and small details of the layout's material (tape, record grooves, circuit traces, a gloss, a spine's band).
 * Layouts with a top bar of their own (Pocket Classic / Ribbon, Spotlight's Home menu, Hero tiles' / Twin showcase's pill,
 * Channel grid's clock row) keep theirs: Voltcap's isn't drawn there (AppearanceSettings.statusOn) — nothing twice.
 */

/** What's behind the bar's pieces. */
internal enum class BarBacking {
    /** A soft shade down from the screen's edge (the plain look). */
    SHADE,
    /** Nothing at all: the type carries itself. */
    NONE,
    /** A band across the whole width, a hairline along its inner edge. */
    TOOLBAR,
    /** One box round the pieces. */
    CAPSULE,
    /** Each group of pieces in its own small box. */
    SEGMENTS,
    /** A dark inset readout window. */
    LCD,
    /** A printed label (paper, card). */
    LABEL,
    /** No box: a fine line under the pieces. */
    UNDERLINE,
    /**
     * 676i (owner 16 Nov, Cube option C): one panel hanging from the screen's corner, its inner corner cut like the cube's edge -
     * a lit rim along its two inner edges and the cut, a fine bevel inside the cut. All the pieces on it, no separate boxes.
     */
    FACET
}

/** The small details of a layout's material, drawn with the bar's box. */
internal enum class BarDecor { NONE, TAPE, GROOVES, TRACES, GLOSS, STRIPE }

internal enum class AvatarShape { ROUNDED, CIRCLE, SQUARE }

internal data class StatusLook(
    val backing: BarBacking,
    /** The box's colour (with alpha); TOOLBAR: the band's. */
    val bg: Color = Color.Transparent,
    /** Icons and text. */
    val ink: Color = Color.White,
    /** Points, the progress line. Unspecified: the theme's. */
    val accent: Color = Color.Unspecified,
    /** The box's rim / the toolbar's hairline / the underline / a spine's band. */
    val rim: Color? = null,
    /** A second rim colour (a card's metal edge, gold to silver). */
    val rim2: Color? = null,
    val rimWidth: Dp = 1.dp,
    val corner: Dp = 0.dp,
    /** Cut corners instead of round ones. */
    val cut: Boolean = false,
    /** The edge shade's darkness (0: none). */
    val shade: Float = 0f,
    val font: FontFamily? = null,
    val weight: FontWeight = FontWeight.Medium,
    val clockWeight: FontWeight = FontWeight.Medium,
    val clockSize: TextUnit = 12.sp,
    val caps: Boolean = false,
    /** Letter spacing, in em. */
    val tracking: Float = 0f,
    val iconSize: Dp = 16.dp,
    /** Room between pieces. */
    val gap: Dp = 8.dp,
    /** Drawn between the groups (time · devices · actions · system · you). */
    val sep: String? = null,
    /** A glow under the type (neon, phosphor). */
    val glow: Color? = null,
    /** A soft dark edge under the type (no box behind it). */
    val shadowed: Boolean = false,
    val avatar: AvatarShape = AvatarShape.ROUNDED,
    val avatarSize: Dp = 26.dp,
    /** A ring round your picture (a console dashboard's). */
    val ring: Color? = null,
    val decor: BarDecor = BarDecor.NONE,
    /** Faint unlit "88:88" behind the time (an LCD's segments). */
    val ghost: Boolean = false,
    /** Battery cells in the ink, not the theme's colours (red only when it's really low). */
    val plainBattery: Boolean = true,
    /** Update 339: in the top left corner instead of the right (Night menu: its list fills the right). */
    val left: Boolean = false,
    /** 769a: built from a fixed few-shade palette (Pocket camera's four shades): the contrast guard leaves it as designed. */
    val ownPalette: Boolean = false,
    /** 812 (D473): the RA points in the bar's own ink (and its shadow) - for an unboxed look over a mid-tone scene, where no accent hue
     *  reads on both the scene and its shade (Memory card's pale browser). */
    val pointsInInk: Boolean = false
)

/** The plain look (every layout before update 333, and with the switch off). */
internal val PlainStatusLook = StatusLook(BarBacking.SHADE, shade = 0.32f, plainBattery = false)

/** Updates 333 / 334: [layout]'s status bar. [paleBehind]: a pale backdrop under it (update 329). */
@Composable
internal fun statusLookFor(layout: HomeLayout, paleBehind: Boolean): StatusLook {
    if (!Features.statusMatchesLayout.state.value) return PlainStatusLook.copy(shade = if (paleBehind) 0.62f else 0.32f)
    // (QA pass 2, D22: only the bars that use the accent read it — read for every layout, its glide re-composed the
    // whole home screen ~100 times a second while the colours followed the game.)
    val acc = when (layout) {
        HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.GRID, HomeLayout.HERO, HomeLayout.SPOT, HomeLayout.CASEFLOW,
        HomeLayout.HERO_TILES, HomeLayout.TWIN_SHOWCASE, HomeLayout.BAR -> Color.Unspecified
        else -> ShelfTheme.accent
    }
    val pixel = pocketFont()
    // (769a, P12 contrast: every look's type checked against its own box; unchanged where it already reads.)
    val backdrop = if (paleBehind) Color.White else ShelfTheme.colors.background
    return legibleBar(when (layout) {
        // Voltcap row: Voltcap's own — the edge shade only, clean.
        HomeLayout.CLASSIC -> StatusLook(BarBacking.SHADE, shade = if (paleBehind) 0.55f else 0.26f)
        // Tile home: a bolder, bigger time, square picture, wider calm gaps.
        HomeLayout.TILES -> StatusLook(BarBacking.SHADE, shade = if (paleBehind) 0.5f else 0.22f, clockWeight = FontWeight.Bold, clockSize = 14.sp, gap = 11.dp, avatar = AvatarShape.SQUARE)
        // Grid: tight and small over a screen full of covers.
        HomeLayout.GRID -> StatusLook(BarBacking.SHADE, shade = if (paleBehind) 0.5f else 0.3f, iconSize = 14.dp, gap = 6.dp, clockSize = 11.sp, avatarSize = 22.dp)
        // Hero / Spotlight: cinematic — nothing behind, a large light time, fine dots between, a soft dark edge.
        HomeLayout.HERO, HomeLayout.SPOT -> StatusLook(
            BarBacking.NONE, shade = 0.12f, clockSize = 16.sp, clockWeight = FontWeight.Light, weight = FontWeight.Light,
            sep = "·", gap = 9.dp, shadowed = true, avatar = AvatarShape.CIRCLE, avatarSize = 28.dp
        )
        // Case flow: a dark stage — small spaced capitals, nothing else.
        HomeLayout.CASEFLOW -> StatusLook(BarBacking.NONE, ink = Color(0xFFD9DCE2), caps = true, tracking = 0.14f, clockSize = 11.sp, weight = FontWeight.Normal, iconSize = 14.dp, gap = 11.dp, avatar = AvatarShape.CIRCLE, avatarSize = 22.dp)
        // Hero tiles / Twin showcase (their Voltcap bar on): a small dark pill like their own.
        HomeLayout.HERO_TILES, HomeLayout.TWIN_SHOWCASE -> StatusLook(BarBacking.CAPSULE, bg = Color.Black.copy(alpha = 0.5f), corner = 50.dp, iconSize = 14.dp, gap = 6.dp, clockWeight = FontWeight.SemiBold, avatar = AvatarShape.CIRCLE, avatarSize = 22.dp)
        // Icon bar: each group its own round button, like the bar's shortcut icons.
        HomeLayout.BAR -> StatusLook(BarBacking.SEGMENTS, bg = Color(0xB3161A21), rim = Color.White.copy(alpha = 0.16f), corner = 50.dp, gap = 6.dp, iconSize = 15.dp, avatar = AvatarShape.CIRCLE, avatarSize = 24.dp)
        // Dashboard: a frosted panel like its widgets, a big time first, rules between.
        HomeLayout.DASH -> when (Features.dashPanel.state.value) {
            // (Update 339: the panels' own glass — light, dark or the theme's colour.)
            Features.PanelLook.DARK -> StatusLook(BarBacking.CAPSULE, bg = Color(0x99101318), rim = Color.White.copy(alpha = 0.16f), corner = 12.dp, clockSize = 16.sp, clockWeight = FontWeight.SemiBold, sep = "|", decor = BarDecor.GLOSS, avatarSize = 24.dp)
            Features.PanelLook.THEME -> StatusLook(BarBacking.CAPSULE, bg = mixC(acc, Color.Black, 0.55f).copy(alpha = 0.75f), rim = acc.copy(alpha = 0.5f), corner = 12.dp, clockSize = 16.sp, clockWeight = FontWeight.SemiBold, sep = "|", decor = BarDecor.GLOSS, avatarSize = 24.dp)
            else -> StatusLook(BarBacking.CAPSULE, bg = Color.White.copy(alpha = 0.12f), rim = Color.White.copy(alpha = 0.24f), corner = 12.dp, clockSize = 16.sp, clockWeight = FontWeight.SemiBold, sep = "|", decor = BarDecor.GLOSS, avatarSize = 24.dp)
        }
        // Live tiles: flat square tiles, capitals, no rounding anywhere.
        HomeLayout.LIVE -> {
            // (Update 339: the tiles' own colour — the theme's, green, or the game's.)
            val tile = when (Features.liveColor.state.value) {
                Features.LiveColor.GREEN -> Color(0xFF107C10)
                else -> acc
            }
            StatusLook(
                BarBacking.SEGMENTS, bg = if (paleBehind) Color(0xE6303030) else tile.copy(alpha = 0.92f),
                corner = 0.dp, caps = true, weight = FontWeight.Normal, clockWeight = FontWeight.Light, clockSize = 13.sp, gap = 3.dp, avatar = AvatarShape.SQUARE, avatarSize = 24.dp,
                accent = if (paleBehind) tile else Color.White
            )
        }
        // Side menu: a dark band across the top, the theme's trim under it, spaced capitals like a menu.
        HomeLayout.SIDE -> (if (Features.sideGold.state.value) Color(0xFFD9B45A) else acc).let { trim ->
            // (Update 339: the menu's own trim — the theme's colour, or gold.)
            StatusLook(BarBacking.TOOLBAR, bg = Color(0xA6080A0E), rim = trim.copy(alpha = 0.85f), accent = trim, rimWidth = 2.dp, gap = 12.dp, caps = true, tracking = 0.06f, clockSize = 11.sp, iconSize = 15.dp, avatarSize = 22.dp)
        }
        // Cross menu: floating light type, nothing behind (its own icons float the same way).
        HomeLayout.CROSS -> StatusLook(BarBacking.NONE, shade = 0.08f, clockSize = 15.sp, clockWeight = FontWeight.Light, weight = FontWeight.Light, gap = 13.dp, shadowed = true, avatar = AvatarShape.CIRCLE, iconSize = 15.dp)
        // Console hub / Resume: a console dashboard's corner — no box, a bold time, your picture round with the theme's ring.
        HomeLayout.HUB, HomeLayout.RESUME -> StatusLook(
            BarBacking.NONE, shade = 0.16f, shadowed = true, clockSize = 15.sp, clockWeight = FontWeight.Bold, gap = 11.dp,
            avatar = AvatarShape.CIRCLE, avatarSize = 30.dp, ring = acc
        )
        // Channel grid (its Voltcap bar on): a soft pale pill with a thick light rim, grey ink.
        HomeLayout.CHAN -> StatusLook(
            BarBacking.CAPSULE, bg = if (paleBehind) Color(0xF2FFFFFF) else Color(0xCC2A313B), ink = if (paleBehind) Color(0xFF4A5461) else Color.White,
            accent = if (paleBehind) Color(0xFF2E8BFF) else Color.Unspecified,
            rim = if (paleBehind) Color(0xFFB9C6D6) else Color.White.copy(alpha = 0.2f), rimWidth = 2.dp, corner = 50.dp, avatar = AvatarShape.CIRCLE, avatarSize = 24.dp
        )
        // Library panel: a desktop library's toolbar — flat band, small type, square picture, rules between.
        HomeLayout.LIBRARY -> StatusLook(BarBacking.TOOLBAR, bg = Color(0xE61B1F25), rim = Color.White.copy(alpha = 0.1f), clockSize = 11.sp, iconSize = 14.dp, gap = 9.dp, sep = "|", avatar = AvatarShape.SQUARE, avatarSize = 20.dp)
        // TV room: a set's on-screen display — green phosphor capitals with a glow.
        HomeLayout.TV -> StatusLook(
            BarBacking.NONE, ink = Color(0xFFCCFFD2), accent = Color(0xFF8CFF9E), font = FontFamily.Monospace, caps = true,
            clockSize = 14.sp, clockWeight = FontWeight.Bold, glow = Color(0xFF39FF6A), gap = 11.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp, shade = 0.12f
        )
        // Game shelf / Case stacks / Console stack: a spine label — a printed strip, a coloured band at its end.
        // Update 374: the collector label keeps its shape, band and capitals, but its paper, ink, band and accent come from the
        // active theme (it was a fixed cream / brown / red that stood out over every dark theme).
        HomeLayout.SHELF, HomeLayout.STACKS -> themedLabel(acc, paleBehind).let { t ->
            StatusLook(
                BarBacking.LABEL, bg = t.bg, ink = t.ink, accent = t.accent, corner = 2.dp,
                decor = BarDecor.STRIPE, rim = acc, caps = true, tracking = 0.05f, clockSize = 11.sp, clockWeight = FontWeight.Bold,
                iconSize = 14.dp, gap = 7.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp
            )
        }
        // Console stack: a console's front panel — dark plastic, a lit band at its end, small capitals.
        HomeLayout.CONSOLES -> StatusLook(
            BarBacking.LABEL, bg = Color(0xEB25282E), ink = Color(0xFFE3E6EA), accent = acc, corner = 3.dp, decor = BarDecor.STRIPE, rim = acc,
            caps = true, tracking = 0.06f, clockSize = 11.sp, clockWeight = FontWeight.Bold, iconSize = 14.dp, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp
        )
        // Disc station: a CD player's LCD window — green digits, unlit 88:88 behind.
        HomeLayout.DISCS -> StatusLook(
            // (Update 339: the player's dark panels and the theme's colour lit in the readout, as the layout has them.)
            BarBacking.LCD, bg = mixC(ShelfTheme.colors.surface, Color.Black, 0.45f).copy(alpha = 0.95f), ink = mixC(acc, Color.White, 0.55f), accent = acc,
            rim = mixC(acc, Color.Black, 0.55f), rimWidth = 1.5.dp, corner = 4.dp, font = FontFamily.Monospace, clockSize = 14.sp, clockWeight = FontWeight.Bold,
            ghost = true, iconSize = 14.dp, gap = 7.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp, glow = acc
        )
        // Record crate: a record's centre label — cream, a serif face, printed rings.
        HomeLayout.CRATE -> themedLabel(acc, paleBehind).let { t ->
            StatusLook(
                BarBacking.LABEL, bg = t.bg, ink = t.ink, accent = t.accent, rim = acc.copy(alpha = 0.6f),
                corner = 50.dp, font = FontFamily.Serif, clockSize = 13.sp, clockWeight = FontWeight.Bold, decor = BarDecor.GROOVES,
                avatar = AvatarShape.CIRCLE, avatarSize = 22.dp, iconSize = 15.dp
            )
        }
        // Card binder: a card's header strip — a metal edge (gold to silver), small capitals.
        HomeLayout.CARDS -> StatusLook(
            BarBacking.LABEL, bg = Color(0xE614161C), accent = Color(0xFFE2C77D), rim = Color(0xFFE2C77D), rim2 = Color(0xFFB9C2CC),
            rimWidth = 1.5.dp, corner = 5.dp, caps = true, tracking = 0.08f, clockSize = 11.sp, clockWeight = FontWeight.Bold, gap = 7.dp, avatarSize = 22.dp
        )
        // Cardboard box: a kraft paper label, taped down, typed.
        HomeLayout.BOX -> Features.boxCardboard.state.value.let { b ->
            // (Update 339: a label of the box's own cardboard — brown, white or dark.)
            val dark = b == Features.BoxCardboard.DARK
            StatusLook(
                BarBacking.LABEL, bg = Color(b.top).copy(alpha = 0.95f), ink = if (dark) Color(0xFFEDE4D6) else Color(0xFF34240F), accent = if (dark) Color(0xFFE0A96A) else Color(0xFF7A2E1B), corner = 1.dp,
                font = FontFamily.Monospace, decor = BarDecor.TAPE, clockSize = 12.sp, clockWeight = FontWeight.Bold, iconSize = 14.dp, gap = 7.dp,
                avatar = AvatarShape.SQUARE, avatarSize = 20.dp
            )
        }
        // Storage boxes: small tabs in the box's own wallpaper colours.
        HomeLayout.STORAGE -> (StorageWallTint.color ?: acc).let { w ->
            // (Update 339: pale tabs like the boxes' own white panels, edged in the box's wallpaper colour.)
            // (Update 374: tabs tinted by the wallpaper colour instead of near-white ones.)
            val t = themedLabel(w, paleBehind)
            StatusLook(BarBacking.SEGMENTS, bg = t.bg, ink = t.ink, accent = t.accent, rim = w.copy(alpha = 0.6f), rimWidth = 1.5.dp, corner = 7.dp, gap = 5.dp, clockWeight = FontWeight.Bold, iconSize = 15.dp, avatarSize = 22.dp)
        }
        // Circuit board: a green chip readout, cut corners, faint traces.
        HomeLayout.CIRCUIT -> when (Features.circuitColors.state.value) {
            // (Update 339: the board's own colours — the theme's, the green board, or the black one.)
            Features.CircuitColors.GREEN -> StatusLook(
                BarBacking.LCD, bg = Color(0xF00B2A12), ink = Color(0xFF8CFF9E), accent = Color(0xFFD9FF8C), rim = Color(0xFF2E7D46),
                corner = 5.dp, cut = true, font = FontFamily.Monospace, decor = BarDecor.TRACES, iconSize = 14.dp, gap = 7.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp
            )
            Features.CircuitColors.DARK -> StatusLook(
                BarBacking.LCD, bg = Color(0xF00E1013), ink = Color(0xFFDCE2EA), accent = acc, rim = Color(0xFF2A2E35),
                corner = 5.dp, cut = true, font = FontFamily.Monospace, decor = BarDecor.TRACES, iconSize = 14.dp, gap = 7.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp
            )
            Features.CircuitColors.THEME -> StatusLook(
                BarBacking.LCD, bg = ShelfTheme.colors.surface.copy(alpha = 0.95f), ink = mixC(acc, Color.White, 0.5f), accent = acc, rim = ShelfTheme.colors.surfaceRaised,
                corner = 5.dp, cut = true, font = FontFamily.Monospace, decor = BarDecor.TRACES, iconSize = 14.dp, gap = 7.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp
            )
        }
        // Timeline: a date strip — no box, spaced capitals, the theme's ruled line with ticks under it.
        HomeLayout.TIMELINE -> StatusLook(BarBacking.UNDERLINE, rim = acc, rimWidth = 2.dp, caps = true, tracking = 0.1f, clockSize = 11.sp, weight = FontWeight.Normal, clockWeight = FontWeight.Bold, gap = 10.dp, shade = 0.18f, sep = "/", avatarSize = 22.dp)
        // Arcade cabinets: a marquee — dark glass, neon capitals.
        // Update 348: the arcade's LED readout — a smoked panel in a dark metal frame, amber pixel digits (unlit segments
        // behind the time), glowing a little; "Your theme" room: the theme-coloured capsule as before.
        HomeLayout.ARCADE -> if (Features.arRoom.state.value != Features.ArRoom.THEME) StatusLook(
            BarBacking.LCD, bg = Color(0xF00B0B0E), ink = Color(0xFFFFB84D), accent = Color(0xFFFFB84D), rim = Color(0xFF3B3D44), rimWidth = 1.5.dp,
            corner = 3.dp, font = pixel, clockSize = 13.sp, clockWeight = FontWeight.Bold, ghost = true, glow = Color(0xFFFF8A1E),
            iconSize = 15.dp, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp
        ) else StatusLook(
            // (Update 339: the cabinets' own colour — the theme's — lit like their marquee.)
            BarBacking.CAPSULE, bg = mixC(acc, Color.Black, 0.82f).copy(alpha = 0.9f), ink = mixC(acc, Color.White, 0.8f), accent = acc, rim = acc.copy(alpha = 0.7f),
            rimWidth = 1.5.dp, corner = 4.dp, caps = true, tracking = 0.1f, glow = acc, clockWeight = FontWeight.Bold, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp
        )
        // Twin desk: instruments printed on the paper — no box, dark ink, thin rules between.
        HomeLayout.TWIN_DESK -> StatusLook(BarBacking.NONE, ink = Color(0xFF1D2430), accent = Color(0xFFE5484D), sep = "|", font = FontFamily.Monospace, clockSize = 12.sp, clockWeight = FontWeight.Bold, iconSize = 15.dp, gap = 9.dp, avatar = AvatarShape.CIRCLE, avatarSize = 22.dp)
        // Twin icons: a clean pale strip like its top screen.
        HomeLayout.TWIN_ICONS -> if (Features.twinIconsTone.state.value == Features.TwinTone.LIGHT)
            // (Update 339: its top screen's own tone — light, or the theme-tinted dark one — and the theme's colour.)
            StatusLook(BarBacking.TOOLBAR, bg = Color(0xE6EEF1F5), ink = Color(0xFF26303C), accent = acc, rim = Color(0x26000000), iconSize = 15.dp, gap = 9.dp, avatarSize = 22.dp)
        else StatusLook(BarBacking.TOOLBAR, bg = Color(0x80161C27), ink = Color.White.copy(alpha = 0.92f), accent = acc, rim = Color.White.copy(alpha = 0.12f), iconSize = 15.dp, gap = 9.dp, avatarSize = 22.dp)
        // Green Core: dark green glass, cut corners, green capitals.
        HomeLayout.GREENCORE -> StatusLook(BarBacking.CAPSULE, bg = gcTone(Color(0xB30E2A16)), ink = gcTone(Color(0xFFCFFFD8)), accent = gcTone(Color(0xFF6CF29A)), rim = gcTone(Color(0x9939D27A)), corner = 8.dp, cut = true, caps = true, tracking = 0.08f, clockSize = 11.sp, clockWeight = FontWeight.Bold, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp)
        // Pocket Quest (with Voltcap's bar): each group in its own blue window with a gold edge, pixel type.
        HomeLayout.POCKET -> StatusLook(BarBacking.SEGMENTS, bg = Color(0xF21B2766), accent = Color(0xFFFFD34A), rim = Color(0xFFFFD34A), rimWidth = 1.5.dp, corner = 3.dp, font = pixel, clockSize = 12.sp, gap = 5.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp)
        // Cube menu: small indigo cubes, one per group.
        HomeLayout.CUBE -> Features.cubeTint.state.value.let { t ->
            // (Update 339: the cube's own tint — indigo, lilac, smoke or the theme's.)
            val tint = if (t == Features.CubeTint.THEME) acc else Color(t.argb)
            // (676i, owner 16 Nov - option C "Cube facet": one panel hanging from the corner, its inner corner cut like the
            // cube's edge, the cube's lit rim - no separate outlined boxes. Same pieces, same sizes, read at x1.0 and x1.3.)
            StatusLook(BarBacking.FACET, bg = mixC(tint, Color.Black, 0.5f).copy(alpha = 0.86f), rim = mixC(tint, Color.White, 0.42f).copy(alpha = 0.85f), accent = mixC(tint, Color.White, 0.45f), rimWidth = 1.dp, corner = 12.dp, gap = 9.dp, avatar = AvatarShape.ROUNDED, clockWeight = FontWeight.Bold, avatarSize = 22.dp)
        }
        // Memory card: the 2000s browser's pale grey — no box, its dark grey type.
        HomeLayout.MEMCARD -> if (Features.mcBack.state.value == Features.McBack.THEME)
            // (Update 339: on its grey the dark grey type and the browser's gold; on the theme's background, light.)
            StatusLook(BarBacking.NONE, ink = Color(0xFFF2F4F7), accent = acc, shadowed = true, weight = FontWeight.Normal, clockWeight = FontWeight.Normal, clockSize = 13.sp, gap = 10.dp, avatar = AvatarShape.SQUARE, avatarSize = 24.dp)
        else StatusLook(BarBacking.NONE, ink = Color(0xFF3A414B), accent = Color(0xFF9C6408), weight = FontWeight.Normal, clockWeight = FontWeight.Normal, clockSize = 13.sp, gap = 10.dp, avatar = AvatarShape.SQUARE, avatarSize = 24.dp)
        // File select: chunky — a thick gold-rimmed blue box, bold capitals.
        HomeLayout.FILESELECT -> StatusLook(BarBacking.CAPSULE, bg = Color(0xF21F2A8C), accent = Color(0xFFFFD34A), rim = Color(0xFFFFD34A), rimWidth = 2.5.dp, corner = 6.dp, caps = true, weight = FontWeight.Bold, clockWeight = FontWeight.Black, clockSize = 13.sp, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp)
        // Airy home: its two-tone pixel display — no box, pixel type in its slate ink.
        HomeLayout.AIRY -> StatusLook(BarBacking.NONE, ink = Color(0xFF3C4A5A), accent = Color(Features.ahAccent.state.value.argb), font = pixel, clockSize = 12.sp, gap = 9.dp, avatar = AvatarShape.CIRCLE, avatarSize = 22.dp)
        // Night menu: moonlit type, nothing behind (its title sits just under the bar).
        HomeLayout.NIGHT -> Features.nmColor.state.value.let { n ->
            // (Update 339: its own night colour — midnight, crimson, emerald — and up in the left corner, Toni: the menu's
            // slanted list fills the right.)
            StatusLook(BarBacking.NONE, ink = Color(0xFFEAF2FF), accent = Color(n.hi), glow = Color(n.hi).copy(alpha = 0.6f), weight = FontWeight.Light, clockWeight = FontWeight.Normal, clockSize = 13.sp, gap = 10.dp, sep = "·", avatar = AvatarShape.CIRCLE, avatarSize = 22.dp, left = true)
        }
        // Orbit deck: deep space — no box, light type, glowing dots between.
        HomeLayout.ORBIT -> Features.odColor.state.value.let { o ->
            // (Update 339: the deck's own space colour.)
            StatusLook(BarBacking.NONE, accent = mixC(Color(o.glow), Color.White, 0.25f), glow = Color(o.glow), weight = FontWeight.Light, clockWeight = FontWeight.Light, clockSize = 14.sp, tracking = 0.06f, sep = "•", gap = 10.dp, avatar = AvatarShape.CIRCLE, avatarSize = 24.dp)
        }
        // Update 344, Blades: no box, light type over the dark room, the blades' own colour for the points.
        HomeLayout.BLADES -> bladePalette().let { b ->
            StatusLook(BarBacking.NONE, ink = Color(0xFFF2F6EE), accent = b.glow, glow = b.hi.copy(alpha = 0.5f), weight = FontWeight.Normal, clockWeight = FontWeight.Light, clockSize = 15.sp, gap = 10.dp, sep = "·", avatar = AvatarShape.SQUARE, avatarSize = 24.dp)
        }
        // Update 344, Bubble home: a handheld's slim bar — no box, light type with a soft shadow over the wallpaper.
        HomeLayout.BUBBLES -> StatusLook(BarBacking.NONE, ink = Color.White, accent = Color(0xFF7FD0FF), shadowed = true, weight = FontWeight.Medium, clockWeight = FontWeight.Medium, clockSize = 13.sp, gap = 9.dp, avatar = AvatarShape.CIRCLE, avatarSize = 22.dp)
        // Update 344, Pocket camera: its four shades and pixel type, each group in a small chunky box.
        HomeLayout.CAMERA -> Features.pcPalette.state.value.shades.let { s ->
            StatusLook(BarBacking.SEGMENTS, bg = Color(s[1]), ink = Color(s[3]), accent = Color(s[2]), rim = Color(s[0]), rimWidth = 2.dp, corner = 0.dp, font = pixel, clockSize = 12.sp, gap = 5.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp, ownPalette = true)
        }
        // Update 344, Panel dashboard: a clean light strip in the dashboard's own ink.
        HomeLayout.PANELS -> panelPalette().let { pp ->
            StatusLook(BarBacking.NONE, ink = pp.ink, accent = pp.accent, shadowed = pp.ink.luminance() > 0.5f, weight = FontWeight.Normal, clockWeight = FontWeight.Light, clockSize = 15.sp, gap = 10.dp, avatar = AvatarShape.ROUNDED, avatarSize = 24.dp)
        }
        // Update 344, Game magazine: a printed strip — the issue's paper colour, its ink and accent.
        HomeLayout.MAGAZINE -> magStyle(Features.mgStyle.state.value).let { m ->
            StatusLook(BarBacking.CAPSULE, bg = m.paper.copy(alpha = 0.92f), ink = m.ink, accent = m.accent, rim = m.ink, rimWidth = 1.5.dp, corner = 0.dp, font = m.head, caps = true, tracking = 0.06f, clockWeight = FontWeight.Black, clockSize = 13.sp, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp)
        }
        // Update 344, Rental shop: a black shop-sign strip with the neon's colour for the points.
        HomeLayout.SHOP -> StatusLook(BarBacking.CAPSULE, bg = Color(0xE6121212), ink = Color(0xFFFFF4E0), accent = Color(0xFFFF4FD8), rim = Color(0xFFFF4FD8).copy(alpha = 0.7f), rimWidth = 1.5.dp, corner = 4.dp, caps = true, tracking = 0.08f, glow = Color(0xFFFF4FD8), clockWeight = FontWeight.Black, clockSize = 13.sp, gap = 8.dp, avatar = AvatarShape.SQUARE, avatarSize = 22.dp)
        // Update 344, Terminal: the monitor's own phosphor, fixed-width capitals, a reverse-video box.
        HomeLayout.TERMINAL -> termColors(Features.tmTheme.state.value).let { t ->
            StatusLook(BarBacking.SEGMENTS, bg = t.bg, ink = t.fg, accent = t.accent, rim = t.fg, rimWidth = 1.dp, corner = 0.dp, font = FontFamily.Monospace, caps = true, clockSize = 13.sp, gap = 5.dp, avatar = AvatarShape.SQUARE, avatarSize = 20.dp)
        }
        // Layout Studio: the theme's colours (its palette follows the theme).
        HomeLayout.CUSTOM -> StatusLook(BarBacking.CAPSULE, bg = mixC(acc, Color.Black, 0.7f).copy(alpha = 0.7f), rim = acc.copy(alpha = 0.45f), corner = 10.dp, avatarSize = 24.dp)
        // The Pocket Classic / Ribbon bars are their own (Voltcap's isn't drawn there); anything else: the plain look.
        else -> PlainStatusLook.copy(shade = if (paleBehind) 0.62f else 0.32f)
    }, backdrop)
}

private class LabelColors(val bg: Color, val ink: Color, val accent: Color)

/**
 * Update 374: a printed label's colours from the active theme: a surface darkened toward the theme's own surface with the
 * accent worked in (translucent, so the scene shows through), ink from the theme's text colour and kept readable, and the
 * accent lifted away from the surface where it would sink into it. [paleBehind]: a bright scene under it gets a deeper label.
 */
@Composable
private fun themedLabel(tint: Color, paleBehind: Boolean): LabelColors {
    val c = ShelfTheme.colors
    val bg = mixC(mixC(c.surface, Color.Black, if (paleBehind) 0.45f else 0.25f), tint, 0.12f)
    val ink = readableOn(bg, c.textPrimary)
    val accent = readableOn(bg, mixC(tint, ink, 0.2f), min = 3f)
    return LabelColors(bg.copy(alpha = if (paleBehind) 0.92f else 0.84f), ink, accent)
}

internal fun contrast(a: Color, b: Color): Float {
    val l1 = a.luminance() + 0.05f; val l2 = b.luminance() + 0.05f
    return if (l1 > l2) l1 / l2 else l2 / l1
}

/** The backings that put a box / band behind the type (its colour decides what the ink is read against). */
private val BoxedBackings = setOf(BarBacking.TOOLBAR, BarBacking.CAPSULE, BarBacking.SEGMENTS, BarBacking.LCD, BarBacking.LABEL, BarBacking.FACET)

/** [box] (translucent) laid over [under]. */
internal fun barBoxOver(box: Color, under: Color): Color {
    val a = box.alpha
    return Color(box.red * a + under.red * (1 - a), box.green * a + under.green * (1 - a), box.blue * a + under.blue * (1 - a), 1f)
}

/**
 * 810 (D473, pure): what the bar's type is read against - its box where it has one (barIsBoxed), else the side its ink was chosen
 * for (dark ink: a pale ground, light ink: a dark one). Coarse on purpose: the box / the ink are the look's own decision.
 */
internal fun statusGround(look: StatusLook): Color =
    if (barIsBoxed(look)) look.bg.copy(alpha = 1f) else if (look.ink.luminance() < 0.5f) Color(0xFFEDEDED) else Color(0xFF161616)

/** 810 (D473, pure): [c] made to reach [min] against [ground] - lightness only (legibleOn), else white / black, whichever reads. */
internal fun statusReadable(c: Color, ground: Color, min: Float): Color = c.legibleOn(min, listOf(ground)).let { f ->
    if (contrast(f, ground) >= min) f else if (contrast(Color.White, ground) >= contrast(Color.Black, ground)) Color.White else Color.Black
}

/** 769a (P12 contrast): the look's box is mostly opaque (below 60 % the scene decides; the bar's shade / shadow carry the type). */
internal fun barIsBoxed(look: StatusLook): Boolean = look.backing in BoxedBackings && look.bg.alpha >= 0.6f

/**
 * 769a (P12 contrast): the status bar's type kept readable on its own box, laid over [backdrop] (white where the layout says a
 * pale backdrop is under the bar, else the theme's background). The ink must reach 4.5:1, a specified accent (points, the
 * progress line) 3:1; one that doesn't only has its lightness moved (hue and saturation kept, legibleOn) just far enough. White /
 * black type keeps its colour and the box moves instead: the Live tiles' white type on the theme's accent (an orange tile
 * 2.5:1, a yellow one ~1.3:1) now sits on a deeper tile of the same hue. Looks that already read come
 * back unchanged (the same instance), so every layout's own colours stay as designed; [StatusLook.ownPalette] looks (a fixed
 * few-shade palette) are left to the owner's decision.
 */
internal fun legibleBar(look: StatusLook, backdrop: Color): StatusLook {
    if (!barIsBoxed(look) || look.ownPalette) return look
    var bg = look.bg
    var under = barBoxOver(bg, backdrop)
    // White or black type is the look's identity (the Live tiles' white on the tile colour): the box gets deeper / paler
    // instead, its hue kept; a tinted ink (an LCD's readout colour) is moved itself.
    val neutralInk = look.ink.alpha >= 0.99f && (look.ink == Color.White || look.ink == Color.Black)
    if (neutralInk && contrast(look.ink, under) < 4.5f) {
        val moved = bg.copy(alpha = 1f).legibleOn(4.6f, listOf(look.ink)).copy(alpha = bg.alpha)
        if (contrast(look.ink, barBoxOver(moved, backdrop)) >= 4.5f) { bg = moved; under = barBoxOver(bg, backdrop) }
    }
    // (A mid-tone box - an orange tile - can't be reached by moving away from its "side": then white or black, whichever reads.)
    fun fit(c: Color, min: Float): Color = c.legibleOn(min, listOf(under)).let { f ->
        if (contrast(f, under) >= min) f else if (contrast(Color.White, under) >= contrast(Color.Black, under)) Color.White else Color.Black
    }
    val ink = fit(look.ink, 4.5f)
    val accent = if (look.accent == Color.Unspecified) look.accent else fit(look.accent, 3f)
    return if (ink == look.ink && accent == look.accent && bg == look.bg) look else look.copy(bg = bg, ink = ink, accent = accent)
}

/** [pref] when it reads on [bg] (contrast >= [min]), else white or black, whichever reads better. */
private fun readableOn(bg: Color, pref: Color, min: Float = 4.5f): Color =
    if (contrast(bg, pref) >= min) pref else if (contrast(bg, Color.White) >= contrast(bg, Color.Black)) Color.White else Color.Black

private fun mixC(a: Color, b: Color, t: Float) =Color(a.red + (b.red - a.red) * t, a.green + (b.green - a.green) * t, a.blue + (b.blue - a.blue) * t, 1f)

/** [look]'s colours, eased when the layout changes. */
@Composable
internal fun animatedLook(look: StatusLook): StatusLook {
    val bg by animateColorAsState(look.bg, tween(260), label = "barBg")
    val ink by animateColorAsState(look.ink, tween(260), label = "barInk")
    return look.copy(bg = bg, ink = ink)
}

private fun StatusLook.shape(): Shape = if (cut) CutCornerShape(corner) else RoundedCornerShape(corner)

internal fun StatusLook.avatarShape(): Shape = when (avatar) {
    AvatarShape.CIRCLE -> CircleShape
    AvatarShape.SQUARE -> RoundedCornerShape(3.dp)
    AvatarShape.ROUNDED -> RoundedCornerShape(8.dp)
}

/** Whether the pieces sit in one box (CAPSULE, LCD, LABEL). */
internal val StatusLook.boxed: Boolean get() = backing == BarBacking.CAPSULE || backing == BarBacking.LCD || backing == BarBacking.LABEL || backing == BarBacking.FACET

/** The box round all the pieces (CAPSULE, LCD, LABEL) or the ruled line under them (UNDERLINE). */
internal fun Modifier.statusContainer(look: StatusLook, atBottom: Boolean = false): Modifier = when {
    look.backing == BarBacking.FACET -> this.drawBehind { drawFacet(look, atBottom) }
        .padding(start = if (look.left) 6.dp else look.corner + 8.dp, end = if (look.left) look.corner + 8.dp else 4.dp, top = 3.dp, bottom = 4.dp)
    look.boxed -> {
        val shape = look.shape()
        val round = look.corner >= 12.dp
        this.drawBehind { look.drawDecorUnder(this) }
            .background(look.bg, shape)
            .then(
                when {
                    look.rim2 != null && look.rim != null -> Modifier.border(look.rimWidth, Brush.linearGradient(listOf(look.rim, look.rim2, look.rim)), shape)
                    look.rim != null && look.decor != BarDecor.STRIPE -> Modifier.border(look.rimWidth, look.rim, shape)
                    else -> Modifier
                }
            )
            .drawBehind { look.drawDecorOver(this) }
            .padding(
                start = if (look.decor == BarDecor.STRIPE) 11.dp else if (round) 11.dp else 8.dp,
                end = if (round) 4.dp else 4.dp, top = 2.dp, bottom = 2.dp
            )
    }
    look.backing == BarBacking.UNDERLINE -> this.drawBehind {
        val r = look.rim ?: return@drawBehind
        val h = look.rimWidth.toPx()
        drawRect(r, Offset(0f, size.height - h), Size(size.width, h))
        // Ticks along it (a timeline's, a horizon's).
        val step = 16.dp.toPx()
        var x = 0f
        while (x <= size.width) { drawRect(r.copy(alpha = 0.55f), Offset(x, size.height - h - 3.dp.toPx()), Size(1.dp.toPx(), 3.dp.toPx())); x += step }
    }.padding(bottom = 6.dp)
    else -> this
}

/**
 * 676i: the FACET panel. It runs past the cluster to the screen's edges (the bar's own padding: 6 dp to the top / bottom edge, 12 dp
 * to the side), so it hangs from the corner; the corner that faces into the screen is cut by [StatusLook.corner].
 */
private fun DrawScope.drawFacet(look: StatusLook, atBottom: Boolean) {
    val outY = 6.dp.toPx(); val outX = (if (look.left) 14.dp else 12.dp).toPx(); val c = look.corner.toPx()
    val w = size.width; val h = size.height
    // In the panel's own frame: x grows away from the screen's side edge, y away from its top / bottom edge.
    fun pt(x: Float, y: Float): Offset {
        val px = if (look.left) x else w - x
        val py = if (atBottom) h - y else y
        return Offset(px, py)
    }
    val inner = w // the box's side that faces into the screen, measured from its screen-side edge
    val face = androidx.compose.ui.graphics.Path().apply {
        moveTo(pt(-outX, -outY).x, pt(-outX, -outY).y)
        lineTo(pt(inner, -outY).x, pt(inner, -outY).y)
        lineTo(pt(inner, h - c).x, pt(inner, h - c).y)
        lineTo(pt(inner - c, h).x, pt(inner - c, h).y)
        lineTo(pt(-outX, h).x, pt(-outX, h).y)
        close()
    }
    drawPath(face, look.bg)
    val rim = look.rim ?: return
    val sw = look.rimWidth.toPx()
    // The lit edges: down the inner side, along the cut, along the bottom to the screen's edge.
    val edge = androidx.compose.ui.graphics.Path().apply {
        moveTo(pt(inner, -outY).x, pt(inner, -outY).y)
        lineTo(pt(inner, h - c).x, pt(inner, h - c).y)
        lineTo(pt(inner - c, h).x, pt(inner - c, h).y)
        lineTo(pt(-outX, h).x, pt(-outX, h).y)
    }
    drawPath(edge, rim, style = Stroke(sw))
    // The bevel inside the cut: the cube's second edge, fainter.
    val b = 3.dp.toPx()
    drawLine(rim.copy(alpha = rim.alpha * 0.45f), pt(inner - b, h - c + b * 0.4f), pt(inner - c + b * 0.4f, h - b), sw)
}

/** One group's own box (SEGMENTS). */
internal fun Modifier.statusSegment(look: StatusLook): Modifier =
    if (look.backing != BarBacking.SEGMENTS) this
    else {
        val shape = look.shape()
        this.background(look.bg, shape)
            .then(if (look.rim != null) Modifier.border(look.rimWidth, look.rim, shape) else Modifier)
            .padding(horizontal = if (look.corner >= 12.dp) 8.dp else 6.dp, vertical = 3.dp)
    }

/** Under the box: tape strips sticking out past its ends (the kraft label). */
private fun StatusLook.drawDecorUnder(s: DrawScope) = with(s) {
    if (decor == BarDecor.TAPE) {
        val tw = 18.dp.toPx(); val th = size.height * 0.7f
        val tape = Color(0xB3F3EBD3)
        rotate(-14f, Offset(0f, size.height * 0.5f)) { drawRect(tape, Offset(-tw * 0.5f, size.height * 0.15f), Size(tw, th)) }
        rotate(12f, Offset(size.width, size.height * 0.5f)) { drawRect(tape, Offset(size.width - tw * 0.5f, size.height * 0.15f), Size(tw, th)) }
    }
}

/** Over the box (behind the pieces): grooves, traces, a gloss, a spine's band. */
private fun StatusLook.drawDecorOver(s: DrawScope) = with(s) {
    when (decor) {
        BarDecor.GROOVES -> for (k in 1..2) {
            // A record label's printed rings, inset from its edge.
            val inset = (1.5f + k * 2.2f) * density
            val h = size.height - inset * 2
            drawRoundRect(ink.copy(alpha = 0.14f), Offset(inset, inset), Size(size.width - inset * 2, h), CornerRadius(h / 2), style = Stroke(0.8f * density))
        }
        BarDecor.TRACES -> {
            val c = ink.copy(alpha = 0.14f); val w = 1f * density
            val y1 = size.height * 0.2f; val y2 = size.height * 0.84f
            drawLine(c, Offset(0f, y1), Offset(size.width * 0.28f, y1), w)
            drawLine(c, Offset(size.width * 0.28f, y1), Offset(size.width * 0.34f, y2), w)
            drawLine(c, Offset(size.width * 0.34f, y2), Offset(size.width, y2), w)
            drawCircle(c, 1.8f * density, Offset(size.width * 0.28f, y1)); drawCircle(c, 1.8f * density, Offset(size.width * 0.34f, y2))
        }
        BarDecor.GLOSS -> drawRoundRect(
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.15f), Color.Transparent), endY = size.height * 0.55f),
            cornerRadius = CornerRadius(corner.toPx().coerceAtMost(size.height / 2)), size = Size(size.width, size.height * 0.55f)
        )
        BarDecor.STRIPE -> {
            drawRect(rim ?: accent, Offset.Zero, Size(4.dp.toPx(), size.height))
            drawRect(ink.copy(alpha = 0.2f), Offset(0f, size.height - 1f * density), Size(size.width, 1f * density))
        }
        else -> Unit
    }
}

/** Behind the whole bar: the edge shade, and the toolbar's band with its hairline. */
internal fun Modifier.statusBacking(look: StatusLook, atBottom: Boolean): Modifier = this.drawBehind {
    if (look.shade > 0f) drawRect(
        Brush.verticalGradient(
            if (atBottom) listOf(Color.Transparent, Color.Black.copy(alpha = look.shade))
            else listOf(Color.Black.copy(alpha = look.shade), Color.Transparent),
            startY = 0f, endY = size.height
        )
    )
    if (look.backing == BarBacking.TOOLBAR) {
        drawRect(look.bg)
        look.rim?.let { r ->
            val h = look.rimWidth.toPx()
            drawRect(r, Offset(0f, if (atBottom) 0f else size.height - h), Size(size.width, h))
        }
    }
}

/** The bar's type: the layout's face, spacing and glow / shadow over [base]. */
internal fun StatusLook.textStyle(base: TextStyle): TextStyle {
    var st = base
    font?.let { st = st.merge(TextStyle(fontFamily = it)) }
    if (tracking != 0f) st = st.merge(TextStyle(letterSpacing = TextUnit(tracking, TextUnitType.Em)))
    val sh = glow?.let { Shadow(it.copy(alpha = 0.85f), Offset.Zero, 12f) }
        ?: if (shadowed) Shadow(Color.Black.copy(alpha = 0.75f), Offset(0f, 1.5f), 5f) else null
    if (sh != null) st = st.merge(TextStyle(shadow = sh))
    return st
}

/** [s] in capitals where the look wants them. */
internal fun StatusLook.cased(s: String): String = if (caps) s.uppercase() else s

/**
 * Update 333: a layout drawing its own clock on the home screen (Case stacks' panel, Channel grid's bar) marks it while
 * it's there; the status bar then leaves its clock out — never two clocks.
 */
/** 677g: a layout drawing the playing profile itself (ConsoleProfile, Channel grid's corner) - the bar leaves its picture and points out. */
internal object OwnProfile {
    var count by androidx.compose.runtime.mutableIntStateOf(0)
        private set

    @Composable
    fun Mark() {
        androidx.compose.runtime.DisposableEffect(Unit) {
            count++
            onDispose { count-- }
        }
    }
}

internal object OwnClock {
    var count by androidx.compose.runtime.mutableIntStateOf(0)
        private set

    @Composable
    fun Mark() {
        androidx.compose.runtime.DisposableEffect(Unit) {
            count++
            onDispose { count-- }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------------------
// 790 STATUS BAR 2.0 - the status bar (806, owner 1 Dec 2026: it replaces the original band in v0.7.1). Owner: "the status information integrated differently into each
// layout ... not 53 layouts with the same generic status overlay attached". Three ways of placing it, chosen per layout:
//  INTEGRATED - in the layout's own header line: the layout's top row ends where the pieces start (clearOfStatus), its material
//               (label, facet, tab) kept; no band across the screen.
//  FLOATING   - a small cluster in the corner over the art, a soft local shade behind it only (readable on any picture); the art
//               and the layout start at the top.
//  CONTEXTUAL - the essentials only (time, battery, what's waiting - notifications / a trophy - and your picture); the rest is in
//               the R1 panel, and shows for a moment when it changes (a controller connects, a notification comes in).
// BAND is what remains of the old band: the layouts that draw their own header (Channel, the Pocket layouts - battery and alerts go
// into it) and a home with the status bar hidden (nothing is drawn; the layout keeps its usual top). Follow layout / Always / Minimal
// keep their meaning: Always shows every piece in the layout's placement, Minimal the clock and battery.
// The room the bar takes is MEASURED (the cluster's bounds, LocalStatusLane) - not max(46 dp, ...) - so x1.3 type and a crowded bar
// move the layout's header aside by exactly what they take.
// ---------------------------------------------------------------------------------------------------------------------------------

internal enum class StatusPlacement { BAND, INTEGRATED, FLOATING, CONTEXTUAL }

/**
 * 790 / 791: the 2.0 design's placement for each layout, chosen one by one from the populated renders (owner 30 Nov: "each layout must
 * receive individual design attention"; directions approved: Integrated, Floating, Contextual). docs/claude/STATUS_BAR_2_790.md has the
 * reason for every layout.
 */
internal fun HomeLayout.statusPlacement2(): StatusPlacement = when (this) {
    // FLOATING - art-led layouts and ones whose top is picture or open space: a quiet corner, nothing over their art.
    HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.HERO, HomeLayout.SPOT, HomeLayout.CINEMA, HomeLayout.ARCTIC,
    HomeLayout.COVERDETAILS, HomeLayout.ARTLIB, HomeLayout.CROSS, HomeLayout.HERO_TILES, HomeLayout.TWIN_SHOWCASE,
    HomeLayout.CUSTOM, HomeLayout.ORBIT, HomeLayout.AIRY, HomeLayout.BLADES, HomeLayout.BUBBLES, HomeLayout.PANELS,
    HomeLayout.SHOP, HomeLayout.GRID, HomeLayout.TV -> StatusPlacement.FLOATING
    // CONTEXTUAL - full-screen "machines" and the Night / Bar menus: only what matters, their titles undisturbed.
    HomeLayout.ARCADE, HomeLayout.CASEFLOW, HomeLayout.NIGHT, HomeLayout.BAR -> StatusPlacement.CONTEXTUAL
    // INTEGRATED - layouts with a header, a top strip or a material of their own: the pieces join it.
    HomeLayout.CUBE, HomeLayout.BOX, HomeLayout.STORAGE, HomeLayout.MEMCARD, HomeLayout.DASH,
    HomeLayout.LIVE, HomeLayout.SIDE, HomeLayout.SHELF, HomeLayout.HUB, HomeLayout.RESUME, HomeLayout.CIRCUIT, HomeLayout.LIBRARY,
    HomeLayout.STACKS, HomeLayout.TIMELINE, HomeLayout.CONSOLES, HomeLayout.DISCS, HomeLayout.TWIN_DESK, HomeLayout.TWIN_ICONS,
    HomeLayout.CRATE, HomeLayout.CARDS, HomeLayout.GREENCORE, HomeLayout.FILESELECT, HomeLayout.CAMERA, HomeLayout.MAGAZINE,
    HomeLayout.TERMINAL -> StatusPlacement.INTEGRATED
    // Their own header (no Voltcap bar): Channel, the Pocket layouts - battery and alerts go into it (NativeHeaderStatus).
    HomeLayout.CHAN, HomeLayout.POCKET, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON -> StatusPlacement.BAND
}

/**
 * 791: the 2.0 refinements of a layout's look (owner: "Avoid excessive pills, outlines, shadows and heavy typography"; per-layout notes):
 * groups in separate pills become one quiet container; the Cardboard box's taped label becomes a marking printed on the carton;
 * Memory card's grey type becomes the header's own outlined white. BAND: the look as it was.
 */
internal fun StatusLook.refined2(layout: HomeLayout?, p: StatusPlacement): StatusLook {
    if (p == StatusPlacement.BAND || layout == null) return this
    return when (layout) {
        // Bar (owner: "reduce separate pill backgrounds and unify the cluster"): one slim smoked capsule, no outline.
        HomeLayout.BAR, HomeLayout.LIVE -> if (backing == BarBacking.SEGMENTS)
            copy(backing = BarBacking.CAPSULE, bg = bg.copy(alpha = (bg.alpha * 0.8f).coerceAtMost(0.62f)), rim = null, corner = 50.dp, gap = 9.dp) else this
        // Terminal / Pocket camera: one status line of the screen itself (like a terminal's status line), not a pill per group.
        HomeLayout.TERMINAL, HomeLayout.CAMERA -> if (backing == BarBacking.SEGMENTS)
            copy(backing = BarBacking.LCD, corner = 2.dp, gap = 10.dp) else this
        // Cardboard box (owner: "integrate the indicators naturally into the cardboard aesthetic"): printed on the carton like its
        // handling marks - the carton's own ink, a printed rule round it, no paper, no tape.
        // (791 review: transparent, the marking ran off the carton's edge onto the dark behind it and its brown ink vanished - it
        // keeps a ground of the carton's own kraft, so it reads on the box and past it.)
        // (owner 30 Nov: "make the border slightly more subtle so it looks like ink printed on cardboard rather than another UI
        // container" - a thin, faint rule like a printed box marking.)
        HomeLayout.BOX -> copy(decor = BarDecor.NONE, rim = ink.copy(alpha = 0.26f), rimWidth = 1.dp, corner = 1.dp,
            weight = FontWeight.Bold, shadowed = false, glow = null)
        // Twin desk: its dark instrument ink sat over the art above its paper panels (only the points read) - a slip of the desk's
        // own paper behind it, a fine rule, nothing else.
        HomeLayout.TWIN_DESK -> copy(backing = BarBacking.LABEL, bg = Color(0xF2F6F3EA), rim = ink.copy(alpha = 0.22f), corner = 3.dp, shade = 0f)
        // Memory card (owner: "improve header readability and contrast"): the header's own outlined white over the pale browser.
        // (with the header's soft top shade - StyleMemoryCard - so the card's own white title and the status read together)
        // (812, D473 - 810 hardware, KONKR crowded and RP Classic x1.0 / x1.3: the points stayed dark orange on the grey - the light ink
        // made the contrast rule assume a dark ground. The points take the header's white and its shadow, as the clock does.)
        HomeLayout.MEMCARD -> copy(ink = Color(0xFFF7F8FA), shadowed = true, weight = FontWeight.Medium, clockWeight = FontWeight.SemiBold, pointsInInk = true)
        else -> this
    }
}

/** 790 / 806: what applies to [layout] now: your override (791) before the layout's design; BAND only without a layout. */
@Composable
internal fun statusPlacementNow(layout: HomeLayout?): StatusPlacement {
    Features.statusV2Over.state.value // (re-read when an override changes)
    return statusPlacementOf(layout, Features.chanStatusBar.state.value)
}

/**
 * 806 (owner: "Status Bar 2.0 ... completely replace the original status bar"; "Do not maintain two competing status bar systems"):
 * [layout]'s placement. Channel draws its own header (battery and alerts in it) - but with its "Status bar" option on ([chanBar])
 * it took the old band; now the cluster floats in the corner and Channel starts just under it (statusStartsBelow), like Dashboard.
 * Pure apart from the overrides.
 */
internal fun statusPlacementOf(layout: HomeLayout?, chanBar: Boolean): StatusPlacement = when {
    layout == null -> StatusPlacement.BAND
    layout == HomeLayout.CHAN && chanBar -> StatusPlacement.FLOATING
    else -> statusPlacementFor(layout)
}

/** 791: [layout]'s placement: your override where it's one the layout allows, else the layout's design. */
internal fun statusPlacementFor(layout: HomeLayout): StatusPlacement =
    StatusV2Prefs.override(layout)?.takeIf { it in layout.statusPlacementsAllowed() } ?: layout.statusPlacement2()

/**
 * 791: the placements [this] layout can take (owner: "Allow users to choose Integrated, Floating or Contextual wherever compatible").
 * Layouts that draw their own header (no Voltcap bar) take none; the Voltcap-row homes with nothing at the top (Classic, Tiles, Hero)
 * have no header to integrate into - Floating or Contextual.
 */
internal fun HomeLayout.statusPlacementsAllowed(): List<StatusPlacement> = when (this) {
    HomeLayout.CHAN, HomeLayout.POCKET, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON -> emptyList()
    HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.HERO -> listOf(StatusPlacement.FLOATING, StatusPlacement.CONTEXTUAL)
    else -> listOf(StatusPlacement.INTEGRATED, StatusPlacement.FLOATING, StatusPlacement.CONTEXTUAL)
}

/** 791: the per-layout overrides and the reveal time (Features.statusV2Over / statusV2Reveal). */
internal object StatusV2Prefs {
    fun overrides(): Map<HomeLayout, StatusPlacement> = Features.statusV2Over.value.split(';').mapNotNull { kv ->
        val (k, v) = kv.split('=').takeIf { it.size == 2 } ?: return@mapNotNull null
        val l = HomeLayout.entries.firstOrNull { it.name == k.trim() } ?: return@mapNotNull null
        val p = StatusPlacement.entries.firstOrNull { it.name == v.trim() } ?: return@mapNotNull null
        l to p
    }.toMap()
    fun override(l: HomeLayout): StatusPlacement? = overrides()[l]
    /** null: back to the layout's design. */
    fun setOverride(l: HomeLayout, p: StatusPlacement?) {
        val m = overrides().toMutableMap()
        if (p == null || p == l.statusPlacement2()) m.remove(l) else m[l] = p
        Features.statusV2Over.value = m.entries.sortedBy { it.key.name }.joinToString(";") { "${it.key.name}=${it.value.name}" }
    }
    fun revealMs(): Long = Features.statusV2Reveal.value * 1000L
    /** (tests) */
    fun resetForTest() { Features.statusV2Over.value = ""; Features.statusV2Reveal.value = 4 }
}

/** 790: [this] look placed [p]'s way: no band across the screen outside BAND (the shade / toolbar strip go; boxes, labels, facets stay). */
internal fun StatusLook.placed(p: StatusPlacement): StatusLook = when (p) {
    StatusPlacement.BAND -> this
    StatusPlacement.FLOATING, StatusPlacement.CONTEXTUAL ->
        if (backing == BarBacking.SHADE || backing == BarBacking.TOOLBAR || backing == BarBacking.NONE || backing == BarBacking.UNDERLINE)
            copy(backing = BarBacking.NONE, shade = 0f, shadowed = glow == null && ink.luminance() > 0.5f)
        else copy(shade = 0f)
    StatusPlacement.INTEGRATED -> copy(shade = 0f, backing = if (backing == BarBacking.TOOLBAR || backing == BarBacking.SHADE) BarBacking.NONE else backing)
}

/**
 * 790: a soft shade behind the cluster only (FLOATING / CONTEXTUAL with nothing else behind the pieces): readable over any
 * picture, gone at its edges - instead of a band across the whole screen. Dark under light type, pale under dark type.
 */
internal fun Modifier.statusFloatShade(look: StatusLook, on: Boolean): Modifier = if (!on || look.boxed || look.backing == BarBacking.SEGMENTS) this else this.drawBehind {
    val c = if (look.ink.luminance() > 0.5f) Color.Black else Color.White
    for ((grow, a) in listOf(12f to 0.07f, 8f to 0.08f, 4f to 0.10f, 0f to 0.12f)) {
        val g = grow * density
        drawRoundRect(c.copy(alpha = a), Offset(-g, -g * 0.6f), Size(size.width + 2 * g, size.height + 1.2f * g), CornerRadius((size.height / 2 + g)))
    }
}

/** 790: the room the status pieces take (LauncherScreen measures the cluster; BAND: none - the layout is already below the band). */
internal data class StatusLane(
    val placement: StatusPlacement = StatusPlacement.BAND, val left: Boolean = false, val width: Dp = 0.dp, val height: Dp = 0.dp,
    /** Where the layout itself starts (from the screen's top): what lies under the cluster is [height] - [contentTop] of it. */
    val contentTop: Dp = 0.dp
) {
    /** How far into the layout the cluster reaches (0 under BAND). */
    val reach: Dp get() = if (placement == StatusPlacement.BAND) 0.dp else (height - contentTop).coerceAtLeast(0.dp)
}

internal val LocalStatusLane = androidx.compose.runtime.compositionLocalOf { StatusLane() }

/**
 * 790: a layout's top row keeps clear of the status pieces beside it - its end (or start, for a look on the left) stops [gap] short of
 * the measured cluster. Nothing outside the 2.0 placements (BAND: the layout is below the band already).
 */
@Composable
internal fun Modifier.clearOfStatus(gap: Dp = 8.dp): Modifier {
    val lane = LocalStatusLane.current
    // (791: the room eases to a new width - a notification arriving doesn't make the header jump; only this header re-lays out)
    // (the first measurement snaps - nothing slides in when the home appears)
    val anim = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(lane.width, Dp.VectorConverter) }
    androidx.compose.runtime.LaunchedEffect(lane.width) { // qa-ok: SNAP-ANIMATE (a snap is drawn at its target by the layout below in the same frame the key changes - no frame of the old value)
        if (anim.value <= 0.dp || lane.width <= 0.dp) anim.snapTo(lane.width) else anim.animateTo(lane.width, androidx.compose.animation.core.tween(240))
    }
    if (lane.placement == StatusPlacement.BAND || lane.width <= 0.dp) return this
    // (read in the layout phase: the glide re-measures this row only, no recomposition per frame)
    val target = lane.width
    return this.then(androidx.compose.ui.Modifier.layout { m, c ->
        // (a jump the effect will snap - from nothing, or with animations off - is drawn at its target at once, never one frame of
        // the old value first; only a glide between two real widths reads the animation)
        val now = anim.value
        val w = if (now <= 0.dp || target <= 0.dp) target else now
        val pad = (w + gap).roundToPx().coerceAtMost(if (c.hasBoundedWidth) c.maxWidth else Int.MAX_VALUE)
        val p = m.measure(c.offset(horizontal = -pad))
        layout(p.width + pad, p.height) { p.place(if (lane.left) pad else 0, 0) }
    })
}

/**
 * 810 (D471 - Timeline x1.3 on 806: the header kept 73 px beside the crowded cluster for '<name> · Never played' (396) and RP
 * Classic's category 93 for 246 - marquees no one can read): a header that needs [minRoom] beside the status pieces stays beside
 * them ([clearOfStatus]'s sums) while the room left holds that, else it starts under the cluster at its whole width ([belowStatus]'s).
 * Decided in the layout pass from the width it is given - never a frame of the squeezed form first.
 */
@Composable
internal fun Modifier.clearOfStatusOrBelow(minRoom: Dp, gap: Dp = 8.dp): Modifier {
    val lane = LocalStatusLane.current
    if (lane.placement == StatusPlacement.BAND || lane.width <= 0.dp) return this
    return this.then(androidx.compose.ui.Modifier.layout { m, c ->
        val pad = (lane.width + gap).roundToPx()
        if (statusBeside(if (c.hasBoundedWidth) c.maxWidth else Int.MAX_VALUE, pad, minRoom.roundToPx())) {
            val p = m.measure(c.offset(horizontal = -pad))
            layout(p.width + pad, p.height) { p.place(if (lane.left) pad else 0, 0) }
        } else {
            val top = (lane.reach + 4.dp).roundToPx()
            val p = m.measure(c.offset(vertical = -top))
            layout(p.width, p.height + top) { p.place(0, top) }
        }
    })
}

/**
 * 810: [clearOfStatusOrBelow] for a block that does NOT span the screen (Cover details' head: the left part of the top) - it clears
 * only what really meets the cluster, from where it sits on the screen (measured as placed; until then it lays out as it is, so
 * nothing is squeezed or moved for a cluster that is nowhere near it). Then: narrower by the overlap while it keeps [minRoom], else
 * under the cluster at its whole width.
 */
@Composable
internal fun Modifier.clearOfStatusWhereItMeets(minRoom: Dp, gap: Dp = 8.dp): Modifier {
    val lane = LocalStatusLane.current
    val at = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(Float.NaN to 0f) } // (own left, root width) px
    if (lane.placement == StatusPlacement.BAND || lane.width <= 0.dp) return this
    return this
        .then(androidx.compose.ui.Modifier.onGloballyPositioned { lc ->
            val l = lc.positionInRoot().x; val rw = lc.findRootCoordinates().size.width.toFloat()
            if (at.value.first != l || at.value.second != rw) at.value = l to rw
        })
        .then(androidx.compose.ui.Modifier.layout { m, c ->
            val (left, rootW) = at.value
            val pad = (lane.width + gap).toPx()
            val overlap = if (left.isNaN() || rootW <= 0f || !c.hasBoundedWidth) 0
                else statusOverlap(left, c.maxWidth.toFloat(), rootW, pad, lane.left)
            when {
                overlap <= 0 -> { val p = m.measure(c); layout(p.width, p.height) { p.place(0, 0) } }
                c.maxWidth - overlap >= minRoom.roundToPx() -> {
                    val p = m.measure(c.offset(horizontal = -overlap))
                    layout(p.width + overlap, p.height) { p.place(if (lane.left) overlap else 0, 0) }
                }
                else -> {
                    val top = (lane.reach + 4.dp).roundToPx()
                    val p = m.measure(c.offset(vertical = -top))
                    layout(p.width, p.height + top) { p.place(0, top) }
                }
            }
        })
}

/** 810 (pure): how many px of a block at [left] .. [left] + [width] lie under a cluster of [pad] px at the screen's right (or left). */
internal fun statusOverlap(left: Float, width: Float, rootW: Float, pad: Float, clusterLeft: Boolean): Int =
    kotlin.math.ceil(if (clusterLeft) pad - left else left + width - (rootW - pad)).toInt().coerceAtLeast(0)

/** 810 (pure, D471): whether a header [minRoom] px wide stays beside a status cluster taking [lanePx] of [width]. */
internal fun statusBeside(width: Int, lanePx: Int, minRoom: Int): Boolean = width == Int.MAX_VALUE || width - lanePx >= minRoom

/** 790: for what can't move aside (a full-width panel at the top): starts under the measured cluster. */
@Composable
internal fun Modifier.belowStatus(gap: Dp = 4.dp): Modifier {
    val lane = LocalStatusLane.current
    if (lane.placement == StatusPlacement.BAND || lane.reach <= 0.dp) return this
    return this.padding(top = lane.reach + gap)
}

/**
 * 790: the line the layout's own header sits on (root px, its vertical centre) - published by the header ([statusHeaderLine]) while a
 * 2.0 placement is on, read by StatusBar, which sets its cluster on that line: the clock and the layout's title read as ONE row.
 */
internal object StatusHeader {
    var centerY by androidx.compose.runtime.mutableStateOf<Float?>(null)
    /** The right edge (root px) of a header at the left that keeps its whole width: the status cluster compacts (its own levels -
     *  StatusFit) to the room right of it instead of lying over it. */
    var reserveEnd by androidx.compose.runtime.mutableStateOf<Float?>(null)
    /** 894 (D908): a layout's own clock row (Channel grid), or the card in the middle of Card binder (root px) - the floating category name keeps clear of it as of the status bar's. */
    var ownCorner by androidx.compose.runtime.mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
}

/** 894: a header that keeps its width beside the clock takes this much of the screen at most. */
internal const val STATUS_KEEP_MAX = 0.62f

/** 790: this row is the layout's header line - the status pieces line up with it (2.0 placements only; nothing under BAND). */
@Composable
internal fun Modifier.statusHeaderLine(keepWidth: Boolean = false, align: Boolean = true): Modifier {
    val on = LocalStatusLane.current.placement != StatusPlacement.BAND
    androidx.compose.runtime.DisposableEffect(on, keepWidth) { onDispose { StatusHeader.centerY = null; StatusHeader.reserveEnd = null } }
    if (!on) return this
    // (894, D908, the largest text: Bar's and Pocket camera's long console name left the clock no room at all - it ran out of the screen.)
    return this.then(if (keepWidth) androidx.compose.ui.Modifier.widthIn(max = screenSizeDp().width * STATUS_KEEP_MAX) else Modifier).then(Modifier.onGloballyPositioned {
        val r = it.boundsInRoot()
        val y = if (align) r.center.y else null
        if (StatusHeader.centerY != y) StatusHeader.centerY = y
        val end = if (keepWidth) r.right else null
        if (StatusHeader.reserveEnd != end) StatusHeader.reserveEnd = end
    })
}

/**
 * 790: a header row beside the status pieces when it keeps at least [minWidth] of [available] there (its line shared with them),
 * otherwise just under them (x1.3 type, a crowded bar) - never squeezed out of sight (rule 11).
 */
@Composable
internal fun Modifier.besideStatus(available: Dp, minWidth: Dp, gap: Dp = 8.dp): Modifier {
    val lane = LocalStatusLane.current
    if (lane.placement == StatusPlacement.BAND) return this
    return if (available - lane.width - gap >= minWidth) this.clearOfStatus(gap).statusHeaderLine() else this.belowStatus(2.dp)
}


/**
 * 791 (owner: "Integrate battery and alerts into Channel's and Pocket's native headers"): how many notifications wait, for a layout's own
 * header - the same count as the status bar's bell (806: always, the 2.0 status bar is the status bar).
 */
@Composable
internal fun rememberNativeAlerts(): Int {
    val resumed = rememberIsResumed()
    val none = androidx.compose.runtime.remember { kotlinx.coroutines.flow.MutableStateFlow<List<com.shelf.launcher.data.ShelfNotification>>(emptyList()) }
    val notes = (if (resumed) com.shelf.launcher.data.ShelfNotificationListener.notifications else none).collectAsState().value
    val fake = TestHooks.statusFake.value?.get("notes")
    return fake ?: notes.count { !it.ongoing }
}

/** 791: the battery in a layout's own type - its icon (low: red) and the level, charging shown by the icon. */
@Composable
internal fun NativeBattery(ink: Color, size: TextUnit) {
    val fake = TestHooks.statusFake.value
    val b = rememberBatteryInfo().let { real -> fake?.get("batt")?.let { BatteryInfo(it, fake["chg"] == 1) } ?: real }
    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        androidx.compose.material3.Icon(batteryIconFor(b.percent, b.charging), null, tint = if (b.percent < 15 && !b.charging) LowBatteryColor else ink.copy(alpha = 0.85f),
            modifier = Modifier.padding(end = 3.dp).then(Modifier.size(16.dp)))
        androidx.compose.material3.Text("${b.percent}%", color = ink, fontSize = size, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
    }
}


/** 791: the manual reveal (HotkeyAction.SHOW_STATUS): StatusBar shows everything for the reveal time after [request]. */
internal object StatusReveal {
    var at by androidx.compose.runtime.mutableLongStateOf(0L)
        private set
    fun request() { at = android.os.SystemClock.uptimeMillis() }
}


/**
 * 791: layouts whose top is a full-width panel, sign or page that can't move aside (Dashboard's "Now playing" card, Disc station's
 * "Now selected" panel, Magazine's spread, Rental shop's neon sign): under Status Bar 2.0 they start just under the measured cluster
 * (lane + 4 dp) instead of under a 46 dp band - less room given back, nothing covered (owner: "Do not sacrifice usability simply to
 * reclaim space").
 */
internal fun HomeLayout.statusStartsBelow(): Boolean = this == HomeLayout.DASH || this == HomeLayout.DISCS || this == HomeLayout.MAGAZINE ||
    this == HomeLayout.SHOP || this == HomeLayout.LIVE ||
    // (806: Channel with its "Status bar" option on - its top row can't move aside; it starts under the floating cluster)
    this == HomeLayout.CHAN ||
    // (Layout Studio: your own layouts put anything top-right - its big title did at x1.3; it starts under the cluster)
    this == HomeLayout.CUSTOM
