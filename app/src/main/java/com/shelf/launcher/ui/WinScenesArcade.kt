package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/*
 * Update 347: Arcade cabinets' own game window — the machine's screen in its Insert Coin / service menu: grows out of the
 * monitor it came from (GameWindow's grow from the game's place) and switches on like a tube — a bright line opening into
 * the picture — and off again to a dot when it closes. On it: the game's picture with INSERT COIN blinking under it, the
 * game's name in the arcade's lettering, PRESS START (or CONTINUE) big at the top of a menu with a ▶ cursor, the rest of
 * the window's commands under it, its play time and achievements along the bottom like a high-score line. The other pages
 * (details, options, achievements, performance) on the same screen.
 */

private val ArcInk = Color(0xFFF4F1FF)
private val ArcYellow = Color(0xFFFFE23D)
private val ArcCyan = Color(0xFF3DE7FF)
private val ArcPink = Color(0xFFFF3DB4)
private val ArcDim = Color(0xFF8E89A8)

/** How far the tube is on at [k]: the line across ([line] 0…1) then the picture opening out of it ([open] 0…1). */
internal fun arcadeTube(k: Float): Pair<Float, Float> {
    val t = k.coerceIn(0f, 1f)
    return (t / 0.25f).coerceIn(0f, 1f) to ((t - 0.25f) / 0.75f).coerceIn(0f, 1f)
}

@Composable
internal fun ArcadeMenu(ctx: WinSceneCtx) {
    val font = pocketFont()
    val w = minOf(ctx.maxW, 800.dp)
    val h = minOf(ctx.maxH, 500.dp)
    val compact = h < 380.dp
    val big = if (compact) 15.sp else 19.sp
    val small = if (compact) 9.sp else 11.sp
    val line = if (compact) 11.sp else 13.sp
    val glow = TextStyle(fontFamily = font, shadow = Shadow(ArcCyan.copy(alpha = 0.55f), Offset.Zero, 10f))
    val reduced = !rememberAnimationsEnabled() || LocalLiteEffects.current
    // The coin dropping in (Layout options › Arcade sounds; nothing when off).
    androidx.compose.runtime.LaunchedEffect(Unit) { LayoutKitSounds.play(LayoutKit.ARCADE, KitSound.OPEN, null) }
    // INSERT COIN blinks (about once a second; still on Lite / with animations off).
    // (682aj, owner 23 Nov 18:23 - Arcade stutter: the blink was an endless animation stepped to on / off - it asked for a new
    // frame of the whole cabinet, glowing text and all, 60+ times a second while only two changes a second show. Now the two
    // changes are the only frames: the same 560 ms on, 560 ms dim.)
    val blink = if (reduced) null else androidx.compose.runtime.produceState(1f) {
        while (true) { kotlinx.coroutines.delay(ARCADE_BLINK_MS); value = if (value > 0.5f) 0f else 1f }
    }
    Box(
        Modifier.size(w, h).graphicsLayer {
            // The tube switching on: a line across, then the picture opening out of it; off: back to the line, then a dot.
            val (ln, op) = arcadeTube(ctx.reveal())
            scaleX = 0.03f + 0.97f * ln
            scaleY = 0.012f + 0.988f * op
            alpha = if (ln <= 0f) 0f else 1f
        }
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF2A2A30), Color(0xFF0E0E12))))
            .padding(if (compact) 8.dp else 12.dp)
    ) {
        // The tube's face.
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)).background(Brush.radialGradient(listOf(Color(0xFF15123A), Color(0xFF07061A), Color(0xFF020208))))) {
            Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 14.dp else 22.dp, vertical = if (compact) 8.dp else 14.dp)) {
                // The top line: the game, like a high-score table's header.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // (Update 478, D271: shrinks, then slides — a long name was cut at 2 lines.)
                    WinFullText(ctx.name.uppercase(), color = ArcYellow, fontSize = big, maxLines = ctx.nameLines(2), lineHeight = big * 1.22f, style = glow.copy(shadow = Shadow(ArcPink, Offset(2f, 2f), 0f)), modifier = Modifier.weight(1f))
                }
                // (682p: the page's name on a line of its own - beside a long name at x1.3 the two ran over each other)
                Spacer(Modifier.height(if (compact) 5.dp else 7.dp)) // (819: 3 dp still touched under two lines; 682ag: the title's pixel glyphs touched the line under it)
                // (682ag, owner review 23 Nov: the cabinet's own screens carry their name as the panel's head - INSTRUCTIONS, HIGH
                // SCORES, SERVICE MODE - so the line here only names the shared Performance page; its glyphs touched the title.)
                Text(listOfNotNull(ctx.headConsole, ctx.headYear, ctx.headDeveloper).joinToString("  ·  ").uppercase(), color = ArcCyan, fontSize = small, maxLines = 2,
                    lineHeight = small * ARCADE_LINE, style = glow)
                Spacer(Modifier.height(if (compact) 4.dp else 8.dp))
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    // The picture, INSERT COIN under it.
                    // (682r: on the cabinet's own screens the picture steps back - the table had a third of the width at x1.3)
                    Column(Modifier.weight(if (ctx.page == WinPage.MAIN) 0.40f else 0.32f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.weight(1f).fillMaxWidth().border(2.dp, ArcPink.copy(alpha = 0.7f), RoundedCornerShape(4.dp)).padding(3.dp).clip(RoundedCornerShape(3.dp)).background(Color.Black)) {
                            val shot = ctx.state.screenshots[ctx.g.stableKey]?.firstOrNull()
                            val pic = shot ?: ctx.backdrop ?: ctx.wide ?: ctx.cover
                            if (pic != null) SlotImage(rememberStyleArtRequest(pic), ctx.name, Modifier.fillMaxSize().pixelArtwork(),
                                contentScale = if (shot != null) ContentScale.Fit else ContentScale.Crop)
                            // (682r: in the narrower picture of the cabinet's own screens the no-art name a size down - "COLOSS / US")
                            // (682ag, owner review 23 Nov: "COLOSSU / S" on RP Classic x1.3 - whole words, a size down where one doesn't fit)
                            // (950, D1043: the console itself, as in every other window - it was a black frame with the name from the line above in it)
                            else if (ctx.appPackage != null || ArtFallback.automatic()) SceneNoArt(ctx, Modifier.fillMaxSize(), consoleNamedBeside = ctx.appPackage == null)
                            else androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalTextStyle provides glow) {
                                // (893: in the lines the picture has room for, whole words - a long name was cut at its foot and "CASTLEVANI / A" broken)
                                val fs = if (ctx.page == WinPage.MAIN) line else small
                                androidx.compose.foundation.layout.BoxWithConstraints(Modifier.align(Alignment.Center).padding(8.dp)) {
                                    val lines = (constraints.maxHeight / with(androidx.compose.ui.platform.LocalDensity.current) { (fs * ARCADE_LINE).toPx() }).toInt().coerceIn(1, 6)
                                    // (a word wider than the picture even at its least size: one sliding line)
                                    val word = ctx.name.uppercase().split(' ').maxByOrNull { it.length }.orEmpty()
                                    val wide = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 1).measure(word, androidx.compose.material3.LocalTextStyle.current.copy(fontSize = fitMin(fs), fontFamily = font), softWrap = false, maxLines = 1).size.width > constraints.maxWidth
                                    WinFullText(ctx.name.uppercase(), color = ArcYellow, fontSize = fs, fontFamily = font, lineHeight = fs * ARCADE_LINE, maxLines = if (wide) 1 else lines)
                                }
                            }
                            Canvas(Modifier.fillMaxSize()) {
                                var y = 0f
                                while (y < size.height) { drawRect(Color.Black.copy(alpha = 0.2f), Offset(0f, y), Size(size.width, 1.5f)); y += 3.5f }
                            }
                        }
                        Spacer(Modifier.height(if (compact) 3.dp else 6.dp))
                        // (682r, RP Classic x1.3: one line only, "INSERT" was all that showed under the narrower picture - it wraps
                        // between its words now, a size down on the cabinet's own screens)
                        Text("INSERT COIN", color = ArcYellow, fontSize = if (ctx.page == WinPage.MAIN) line else small, style = glow,
                            lineHeight = (if (ctx.page == WinPage.MAIN) line else small) * ARCADE_LINE,
                            modifier = Modifier.graphicsLayer { alpha = blink?.value?.let { if (it > 0.5f) 1f else 0.4f } ?: 1f }) // (922: 0.15 read as a smudge over the line under it)
                    }
                    Spacer(Modifier.width(if (compact) 10.dp else 18.dp))
                    // (682ag: on the attract screen the menu takes 60 % - its words had 54 % at x1.3)
                    Column(Modifier.weight(if (ctx.page == WinPage.MAIN) 0.60f else 0.68f).fillMaxHeight()) {
                        if (ctx.page == WinPage.MAIN) {
                            val s = rememberScrollState()
                            // (922: the story under the menu, as an attract screen tells it - the tube's lower half was dark.)
                            TopThenRest(Modifier.weight(1f).fillMaxWidth(), 10.dp, top = {
                            Column(Modifier.sceneFadeEdges(s).verticalScroll(s), verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 3.dp)) {
                                val rows = ctx.buttons.filter { !it.back } + ctx.tools + ctx.buttons.filter { it.back }
                                rows.forEach { a -> ArcadeMenuRow(a, font, if (a.primary) big else line, compact) }
                                if (ctx.chips.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    ctx.chips.forEach { a ->
                                        SceneControl(a, Modifier.fillMaxWidth(), minTouch = 24.dp) { on ->
                                            Text(sceneLabel(a.label).uppercase(), color = if (on) ArcYellow else if (a.urgent) Color(0xFFFF8A3D) else ArcDim, fontSize = small, maxLines = 3,
                                                // (Update 476, D264: the pixel font's glyphs are taller than the theme's line height —
                                                // a status that wrapped ("BALANCED · AUTOTDP BALANCED · / DEVICE DEFAULT") had its lines touching.)
                                                lineHeight = small * ARCADE_LINE, style = TextStyle(fontFamily = font), modifier = Modifier.fillMaxWidth().padding(start = 14.dp))
                                        }
                                    }
                                }
                            }
                            }, rest = { RestStory(ctx, ArcCyan.copy(alpha = 0.85f), small, small * 1.6f, Modifier.padding(start = 14.dp, end = 6.dp), family = font, words = { it.uppercase() }) })
                        } else {
                            // (682p, P2 batch 2: the cabinet's own screens - INSTRUCTIONS, HIGH SCORES, SERVICE MODE - WinPagesArcade.kt.)
                            NativePages(ctx, Modifier.weight(1f).fillMaxWidth().border(2.dp, ArcCyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp)).clip(RoundedCornerShape(4.dp)),
                                label = "arcadePage", move = ::arcadeMove) { pg, pageLive ->
                                ArcadePage(ctx, pg, pageLive, font, line, small, Modifier.fillMaxSize().padding(6.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                            ctx.buttons.forEach { a -> ArcadeMenuRow(a, font, line, compact) }
                            // (682af, KONKR x1.0 gk10: on SERVICE MODE - PRESS START alone - the screen above took the second row's room
                            // and PRESS START sat a row lower than on the other screens. A page keeps two rows: the missing one is
                            // held by an unseen row - no focus, touch or semantics (LocalMeasureOnly).)
                            if (ctx.buttons.none { !it.primary && !it.back && !it.status }) Box(Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics { statusProbe = true }) {
                                androidx.compose.runtime.CompositionLocalProvider(LocalMeasureOnly provides true) { ArcadeMenuRow(PAGE_KEY_REF, font, line, compact) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (compact) 7.dp else 9.dp)) // (922: INSERT COIN stood on this line's heads)
                // The bottom line: what's known about you and the game, like the high-score line.
                Text(
                    listOfNotNull(ctx.playedWords.uppercase(), if (ctx.total > 0) "ACHIEVEMENTS ${ctx.earned}/${ctx.total}" else null, ctx.last?.let { "LAST " + it.uppercase() })
                        .joinToString("   ") { it.replace(' ', '\u00A0') }, // (870: a second line starts with a whole fact)
                    // (682ag: the pixel glyphs need their own line height - the two lines ran into each other at x1.3)
                    color = ArcInk, fontSize = small, maxLines = 2, style = glow, lineHeight = small * ARCADE_LINE
                )
            }
            // The tube: scan lines, its curve, the glass.
            Canvas(Modifier.fillMaxSize()) {
                var y = 0f
                while (y < size.height) { drawRect(Color.Black.copy(alpha = 0.16f), Offset(0f, y), Size(size.width, 1.5f)); y += 3.5f }
                drawRect(Brush.radialGradient(0f to Color.Transparent, 0.7f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f), center = center, radius = size.maxDimension * 0.62f))
                drawRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Transparent), start = Offset.Zero, end = Offset(size.width * 0.5f, size.height * 0.5f)))
                // The line it switches on from: bright while the picture is still opening.
                val (_, op) = arcadeTube(ctx.reveal())
                if (op < 1f) drawRect(Color.White.copy(alpha = (1f - op) * 0.85f), Offset(0f, size.height / 2f - size.height * 0.5f * op), Size(size.width, size.height * op.coerceAtLeast(0.02f)))
            }
        }
    }
}

/** One line of the menu: ▶ on the one you're on, it lit in yellow; Play big at the top. */
@Composable
private fun ArcadeMenuRow(a: WinAction, font: androidx.compose.ui.text.font.FontFamily, size: androidx.compose.ui.unit.TextUnit, compact: Boolean) {
    // (Update 470, D212: the compact menu's lines were 17 dp to touch; now 24 dp, the yellow bar drawn as before.)
    SceneControl(a, Modifier.fillMaxWidth(), minTouch = 24.dp) { on ->
        Row(
            Modifier.fillMaxWidth().background(if (on) ArcYellow else Color.Transparent, RoundedCornerShape(3.dp))
                .padding(horizontal = 6.dp, vertical = if (a.primary) (if (compact) 3.dp else 6.dp) else (if (compact) 1.dp else 2.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // (674m, glyph gate f674j: "▶ " put its own trailing space in the arrow's box - the arrow's ink 16 % left of the box's
            // middle. The arrow alone in its box, then a gap; on the other lines the same arrow unseen keeps the words in line, and
            // it is no part of a line's name (accessibility, QA).)
            Text("▶", color = if (on) Color(0xFF1A1300) else Color.Transparent, fontSize = size, style = TextStyle(fontFamily = font),
                modifier = Modifier.clearAndSetSemantics {})
            Spacer(Modifier.width(6.dp))
            // (682ag, owner 23 Nov 11:21, RP Classic x1.3: "ACHIEVEMEN / TS" - the line keeps its words whole, a size down where
            // the longest one doesn't fit, with the pixel font's own line height.)
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalTextStyle provides
                TextStyle(fontFamily = font, shadow = if (on) null else Shadow(ArcCyan.copy(alpha = 0.45f), Offset.Zero, 8f))) {
                WholeWordsText(a.label.uppercase(), color = if (on) Color(0xFF1A1300) else if (a.primary) ArcYellow else if (a.urgent) Color(0xFFFF8A3D) else ArcInk,
                    fontSize = size, fontFamily = font, lineHeight = size * ARCADE_LINE, modifier = Modifier.weight(1f))
            }
        }
    }
}



/** Update 476 (D264): the arcade font's line height as a share of its size — room for its tall pixel glyphs and a gap. */
internal const val ARCADE_LINE = 1.35f

/** 682aj: INSERT COIN's half blink (ms) - one state change each, no frames between. */
internal const val ARCADE_BLINK_MS = 560L
