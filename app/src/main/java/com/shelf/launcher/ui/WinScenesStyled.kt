package com.shelf.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.HomeLayout

/*
 * Update 425 (owner review of the 423 popups): layouts that shared one window now each get a window in their own home's look.
 * The scene enum stays the same (POCKET_LCD, INDEX_CARD); the window picks its face from the layout it opened in
 * ([LocalSceneLayout], provided by GameWindow). Functional parts stay shared: the facts (SceneFactsBody), the keys (KeyRow /
 * SceneKey, Play first, the wrapped lines reachable with the D-pad).
 *  - Pocket classic: a white handheld menu with a blue title bar and pixel type (lp_pocket_classic).
 *  - Pocket ribbon: a plain white information sheet, thin grey rules, the cartridge's art big (lp_pocket_ribbon).
 *  - Pocket Quest: a deep technical panel in the layout's own palette (pqPalette), cut corners (lp_pocket).
 *  - Game shelf: a dark wood shelf panel with the case brought forward on it (lp_shelf).
 *  - Case stacks: a compact slate panel beside the 3D case that flies out of its stack (lp_stacks).
 *  - Console stack: a console module — its bay, its LED, the layout's highlight rim (lp_consoles).
 *  - Cover details: the facts and keys beside the big case already on the screen, never over it (lp_coverdetails).
 */

/** Update 425: the home layout a scene window opened in (null outside GameWindow). */
internal val LocalSceneLayout = staticCompositionLocalOf<HomeLayout?> { null }

@Composable
internal fun PocketPopup(ctx: WinSceneCtx) = when (LocalSceneLayout.current) {
    HomeLayout.POCKET_CLASSIC -> PocketClassicMenu(ctx)
    HomeLayout.POCKET_RIBBON -> PocketRibbonSheet(ctx)
    HomeLayout.POCKET -> PocketQuestPanel(ctx)
    else -> PocketScreen(ctx)
}

@Composable
internal fun ShelfFamilyPopup(ctx: WinSceneCtx) = when (LocalSceneLayout.current) {
    HomeLayout.SHELF -> GameShelfWindow(ctx)
    HomeLayout.STACKS -> CaseStackWindow(ctx)
    HomeLayout.CONSOLES -> ConsoleModule(ctx)
    HomeLayout.COVERDETAILS -> CoverDetailPanel(ctx)
    else -> IndexCard(ctx)
}

/** Ink that reads on [c]. */
private fun onColour(c: Color) = com.shelf.launcher.ui.theme.inkOnFill(c, Color(0xFF15171C))

/** A power-on / rise entrance shared by these windows (each passes its own motion). */
private fun Modifier.sceneEnter(ctx: WinSceneCtx, rise: Float = 0.18f, squash: Boolean = false, prewarm: Boolean = false): Modifier = graphicsLayer {
    val e = sceneEase(ctx.reveal())
    if (squash) { scaleY = 0.04f + 0.96f * e; scaleX = 0.94f + 0.06f * e } else translationY = (1f - e) * size.height * rise
    // (529t, KONKR pk529t2: with a pickup the window's first drawing (its art, its text) came mid-trip - two ~115 ms frames, the
    // card jumped to the bay. [prewarm]: drawn from the first frame at an alpha no one sees, so that work is done before the
    // trip starts - pickupSettle waits it out.)
    alpha = maxOf((ctx.reveal() * 2.5f).coerceIn(0f, 1f), if (prewarm) PREWARM_ALPHA else 0f)
    // (529t, KONKR pk529t6 frame log: 99 / 201 / 124 ms frames while the module unfolded - its text squashed to a new height
    // every frame is drawn afresh at each scale. While it unfolds it is drawn once, flat, into its own buffer, and only that
    // picture is squashed - as flatTextFor3d does for turned layers.)
    if (squash && ctx.reveal() < 0.999f) compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen
}

/** The game's picture whole in a framed well (never stretched). */
@Composable
private fun ArtWell(ctx: WinSceneCtx, art: String?, modifier: Modifier, frame: Color, well: Color, shape: Shape, crop: Boolean = false) {
    Box(modifier.winCoverShape(ctx).clip(shape).background(well).border(2.dp, frame, shape)) {
        // (Batch 523: Smart Fill instead of a whole picture between bars.)
        art?.let { if (crop) SlotImage(rememberStyleArtRequest(it), null, Modifier.matchParentSize().padding(3.dp), contentScale = ContentScale.Crop)
            else SmartArt(it, null, Modifier.matchParentSize().padding(3.dp), well = well) }
            ?: SceneNoArt(ctx, Modifier.matchParentSize().padding(3.dp), consoleNamedBeside = true)
    }
}

/** Title, facts and keys: the shared inside of these windows. */
@Composable
private fun ColumnScope.FactsAndKeys(ctx: WinSceneCtx, label: Color, value: Color, font: FontFamily?, keys: Modifier = Modifier, key: @Composable (WinAction) -> Unit) {
    // (822, D549: every one of these windows names the console in its heading - not a second time among the facts.)
    SceneFactsBody(ctx, label, value, font, omit = setOf("Console"))
    Spacer(Modifier.height(8.dp))
    Box(keys) { PocketKeys(ctx, key) }
}

/** (745a) The Pocket faces' keys: on the window's own pages the row keeps the first page's slots - Play stays put. */
@Composable
private fun PocketKeys(ctx: WinSceneCtx, key: @Composable (WinAction) -> Unit) =
    KeyRow(sceneKeys(ctx), 6.dp, slots = if (ctx.page == WinPage.MAIN) 0 else PAGE_SLOTS) { key(it) }

// ───────────────────────────── Pocket classic ─────────────────────────────

@Composable
private fun PocketClassicMenu(ctx: WinSceneCtx) {
    val paper = Color(0xFFFCFCFD); val ink = Color(0xFF2B2D33)
    // (Update 505: the title bar, frame and the key you're on in Pocket classic's own accent (Layout options › Accent, or the
    // theme's; your accent when this layout has its own colours) — as the home's top bar, clock hand and today's date — was a
    // fixed blue; the rule a pale tint of it.)
    val own = pocketAccent(runCatching { PocketAccent.valueOf(com.shelf.launcher.data.Features.classicAccent.state.value) }.getOrDefault(PocketAccent.BLUE))
    val blue = sceneLit(HomeLayout.POCKET_CLASSIC, own, paper)
    val rule = androidx.compose.ui.graphics.lerp(blue, paper, 0.72f)
    val font = pocketFont()
    val w = minOf(ctx.maxW, 500.dp)
    // (745a, P2 class C: the handheld menu's own pages - DATA / MEDALS / MENU, WinPagesPocket.kt; the title bar names the page.)
    val main = ctx.page == WinPage.MAIN
    val short = pocketShort(ctx)
    val place = rememberPocketPlace(ctx)
    val key: @Composable (WinAction) -> Unit = { a ->
        // (773a, x1.3: "Full details" took two lines at the theme's 24 sp line for a 13 sp word - the pixel font has no descent,
        // so each line's extra room went above it, the first line's was trimmed, and "Full" stood flush on the key's top edge
        // with a wide gap before "details". The key's own line (POCKET_KEY_LINE) and a little room inside it - PageKeyWhole773a.)
        SceneKey(a, paper, blue, ink, onColour(blue), rule, blue, RoundedCornerShape(2.dp), font = font, size = 13.sp, pad = 8.dp, height = 28.dp,
            lineHeight = 13.sp * POCKET_KEY_LINE, padV = POCKET_KEY_PAD_V)
    }
    Column(Modifier.width(w).then(pocketPageBox(ctx, place)).nativeBumpers(ctx).sceneEnter(ctx, squash = true)
        .clip(RoundedCornerShape(4.dp)).background(paper).border(2.dp, rule, RoundedCornerShape(4.dp))) {
        // The title bar of the handheld's own menu.
        if (!main) ClassicPageBar(ctx, blue, onColour(blue), font)
        else Row(Modifier.fillMaxWidth().background(blue).padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(ctx.headConsole.uppercase(), color = onColour(blue), fontSize = 13.sp, fontFamily = font, modifier = Modifier.weight(1f))
            ctx.year?.let { Text(it, color = onColour(blue), fontSize = 13.sp, fontFamily = font) }
        }
        if (!main) Column(Modifier.weight(1f).padding(10.dp)) {
            StableFullText(ctx.name, color = ink, fontSize = if (short) 13.sp else 14.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false)
            Box(Modifier.padding(vertical = if (short) 4.dp else 6.dp).fillMaxWidth().height(2.dp).background(rule))
            PocketPageArea(ctx, PocketInk(PocketFace.CLASSIC, paper, ink, Color(0xFF6E7380), blue, rule, androidx.compose.ui.graphics.lerp(blue, paper, 0.88f), font),
                Modifier.fillMaxWidth().weight(1f), short)
            Spacer(Modifier.height(8.dp))
            PocketKeys(ctx, key)
        } else Column(Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ArtWell(ctx, ctx.cover, Modifier.size(64.dp), blue, androidx.compose.ui.graphics.lerp(blue, paper, 0.88f), RoundedCornerShape(2.dp))
                Spacer(Modifier.width(10.dp))
                StableFullText(ctx.name, color = ink, fontSize = 15.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), reserve = false)
            }
            Box(Modifier.padding(vertical = 7.dp).fillMaxWidth().height(2.dp).background(rule))
            FactsAndKeys(ctx, blue, ink, font) { a -> key(a) }
        }
    }
}

// ───────────────────────────── Pocket ribbon ─────────────────────────────

@Composable
private fun PocketRibbonSheet(ctx: WinSceneCtx) {
    val a = ctx.accent; val paper = Color(0xFFF8F9FA); val ink = Color(0xFF2E3136); val grey = Color(0xFFD3D6DB); val muted = Color(0xFF666C76) // (899: 8A8F98 - 3 to 1 on the paper)
    val font = pocketFont()
    val w = minOf(ctx.maxW, 620.dp)
    // (745a, P2 class C: the information sheet's own pages - Details / Records / Settings under a ribbon of page names,
    // WinPagesPocket.kt; the cartridge's art stays on the left.)
    val main = ctx.page == WinPage.MAIN
    val short = pocketShort(ctx)
    val place = rememberPocketPlace(ctx)
    Column(Modifier.width(w).then(pocketPageBox(ctx, place)).nativeBumpers(ctx).sceneEnter(ctx, rise = 0.06f).pocketPanel(place).background(paper).border(1.dp, grey)) {
        // The thin information bar, as along the ribbon's top.
        // (745a: on its pages in a short window the bar carries the game's name - the sheet's own name line steps back, so the
        // first record stays whole, AchFirstRow x1.3.)
        if (!main && short) StableFullText(ctx.name, color = ink, fontSize = 13.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp))
        else Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            // (893: whole words - "Entertainmen / t" beside "Never played"; the console's short name where they don't fit)
            FullTextOrShort(ctx.console, com.shelf.launcher.data.ConsoleNames.short(ctx.g.platform), color = a, fontSize = 13.sp, style = androidx.compose.material3.LocalTextStyle.current.copy(fontFamily = font),
                maxLines = 2, reserve = false, modifier = Modifier.weight(1f))
            Text(ctx.played, color = muted, fontSize = 13.sp, fontFamily = font)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(grey))
        Row(Modifier.padding(10.dp).then(if (main) Modifier else Modifier.weight(1f))) {
            // The cartridge's art, big, in the ribbon's pale frame.
            ArtWell(ctx, ctx.cover ?: ctx.wide, Modifier.widthIn(max = minOf(w * 0.34f, 190.dp)).aspectRatio(0.82f), grey, Color(0xFFE4E7EB), RoundedCornerShape(0.dp))
            Spacer(Modifier.width(12.dp))
            if (!main) Column(Modifier.weight(1f).fillMaxHeight()) {
                if (!short) {
                    StableFullText(ctx.name, color = ink, fontSize = 15.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false)
                    Spacer(Modifier.height(4.dp))
                }
                PocketPageArea(ctx, PocketInk(PocketFace.RIBBON, paper, ink, muted, a, grey, Color(0xFFE4E7EB), font), Modifier.fillMaxWidth().weight(1f), short)
                Spacer(Modifier.height(if (short) 4.dp else 8.dp))
                PocketKeys(ctx) { k ->
                    SceneKey(k, Color.White, a, ink, onColour(a), grey, a, RoundedCornerShape(0.dp), font = font, size = 12.sp, pad = 8.dp, height = 26.dp,
                        lineHeight = 12.sp * POCKET_KEY_LINE, padV = POCKET_KEY_PAD_V)
                }
                // (the room the first page left under its keys: Play stays where it was - the art beside it is taller than the facts)
                PocketKeyGap(ctx, place, 10.dp)
            } else Column(Modifier.weight(1f).heightIn(min = minOf(w * 0.34f, 190.dp) / 0.82f), verticalArrangement = Arrangement.SpaceBetween) {
                // (822: the keys stand at the art's foot - with fewer facts they floated half way up, and its pages, which keep the
                // room under them, lost it from their first achievement.)
                Column(Modifier.weight(1f, fill = false)) {
                    // (913: at larger text the name steps down, so more than two of the facts stand whole under it)
                    StableFullText(ctx.name, color = ink, fontSize = if (bigPageText()) 13.sp else 17.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                    Spacer(Modifier.height(6.dp))
                    SceneFactsBody(ctx, muted, ink, font, omit = setOf("Console"))
                    Spacer(Modifier.height(8.dp))
                }
                Box(Modifier.pocketKeys(ctx, place)) { PocketKeys(ctx) { k ->
                    SceneKey(k, Color.White, a, ink, onColour(a), grey, a, RoundedCornerShape(0.dp), font = font, size = 12.sp, pad = 8.dp, height = 26.dp,
                        lineHeight = 12.sp * POCKET_KEY_LINE, padV = POCKET_KEY_PAD_V)
                } }
            }
        }
    }
}

// ───────────────────────────── Pocket Quest ─────────────────────────────

@Composable
private fun PocketQuestPanel(ctx: WinSceneCtx) {
    val p = pqPalette()
    val w = minOf(ctx.maxW, 640.dp)
    val shape = CutCornerShape(14.dp)
    // (Update 469 recheck, 1.3× text on the KONKR: beside the inspected cartridge the keys wrapped one or two a line in the
    // column right of the art — seven lines — and the window's height cut the last ones (Inspect, the Saves line). With
    // larger text the keys take the window's whole width under the art.)
    // (868: on a narrow window too - beside the pulled-out cartridge on a 393 dp high handheld only one key at a time had room.)
    val bigText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.1f
    val narrow = !bigText && w < 420.dp
    val under = bigText || narrow
    // (D354, 681p: with large text the keys' words take the size at which two whole one-line keys share the row - 12 sp down
    // to a readable 10 sp - before any word takes a second line.)
    val keySize = if (under) pqKeyTextSize(sceneKeys(ctx).filterNot { it.status }, w - pqPanelPadX(true) * 2, 6.dp) else 12.sp
    val key: @Composable (WinAction) -> Unit = { k -> PqSceneKey(k, p, under, keySize) }
    // (745a, P2 class C: the panel's own pages - Status / Quest log / Commands under cut-corner chips, WinPagesPocket.kt.)
    val main = ctx.page == WinPage.MAIN
    // (869: narrow - its pages' headings step down as on a short window, so the first quest stays whole, AchFirstRow.)
    val short = pocketShort(ctx) || w < 480.dp
    val artW = minOf(w * 0.32f, 165.dp)
    val ink = PocketInk(PocketFace.QUEST, p.top, p.ink, p.muted, p.accent, p.accent.copy(alpha = 0.45f), p.deep, null, light = p.accentLight)
    val place = rememberPocketPlace(ctx)
    Column(Modifier.width(w).then(pocketPageBox(ctx, place)).nativeBumpers(ctx).sceneEnter(ctx, rise = 0.1f).pocketPanel(place)
        .clip(shape).background(Brush.verticalGradient(listOf(p.top, p.bottom))).border(2.dp, p.accent, shape)
        .padding(horizontal = pqPanelPadX(under), vertical = 14.dp)) {
        if (!main && !under) Row(Modifier.weight(1f)) {
            ArtWell(ctx, ctx.cover ?: ctx.wide, Modifier.width(artW).aspectRatio(0.75f), p.accent, p.deep, CutCornerShape(6.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                StableFullText(ctx.name, color = p.ink, fontSize = if (short) 15.sp else 17.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false)
                Box(Modifier.padding(vertical = if (short) 4.dp else 6.dp).fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(p.accent, p.accent.copy(alpha = 0f)))))
                PocketPageArea(ctx, ink, Modifier.fillMaxWidth().weight(1f), short)
                Spacer(Modifier.height(8.dp))
                PocketKeys(ctx) { k -> key(k) }
                PocketKeyGap(ctx, place, 14.dp)
            }
        } else if (!main) {
            // (Large text, keys across the whole width: on its pages the name, the chips and the page above them - no art, so the
            // first quest stays whole.)
            Column(Modifier.weight(1f)) {
                StableFullText(ctx.name, color = p.ink, fontSize = if (short) 15.sp else 17.sp, maxLines = ctx.nameLines(2), fontWeight = FontWeight.Bold, reserve = false)
                Box(Modifier.padding(vertical = if (short) 4.dp else 6.dp).fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(p.accent, p.accent.copy(alpha = 0f)))))
                PocketPageArea(ctx, ink, Modifier.fillMaxWidth().weight(1f), short)
            }
            Spacer(Modifier.height(8.dp)); KeyRow(sceneKeys(ctx), 6.dp, twoLineOnlyWhenAlone = true, slots = PAGE_SLOTS) { key(it) }
        } else if (!under) Row {
            ArtWell(ctx, ctx.cover ?: ctx.wide, Modifier.width(artW).aspectRatio(0.75f), p.accent, p.deep, CutCornerShape(6.dp))
            Spacer(Modifier.width(12.dp))
            // (869: with few facts the keys stand at the art's foot - the room left under them was missing on the panel's own pages, PocketPlace.)
            Column(Modifier.weight(1f).heightIn(min = artW / 0.75f), verticalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f, fill = false)) {
                    Text(ctx.headConsole.uppercase(), color = p.accentLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    StableFullText(ctx.name, color = p.ink, fontSize = 19.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                    Box(Modifier.padding(vertical = 6.dp).fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(p.accent, p.accent.copy(alpha = 0f)))))
                    SceneFactsBody(ctx, p.muted, p.ink, null, omit = setOf("Console"))
                }
                Column(Modifier.padding(top = 8.dp)) { Box(Modifier.pocketKeys(ctx, place)) { PocketKeys(ctx) { k -> key(k) } } }
            }
        } else {
            // (Update 469, owner review of the 469 PDF: the facts in the narrow column right of the art ended in a faded
            // "Played / Trophies" row just above the keys. With larger text: a smaller art beside the name, the facts across the
            // whole width under it (fewer, whole rows), then the keys — measured first, the facts give way.)
            Column(Modifier.weight(1f, fill = false)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ArtWell(ctx, ctx.cover ?: ctx.wide, Modifier.width(if (narrow && ctx.maxH >= 360.dp) minOf(w * 0.28f, 112.dp) else minOf(w * 0.2f, 96.dp)).aspectRatio(0.75f), p.accent, p.deep, CutCornerShape(6.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(ctx.headConsole.uppercase(), color = p.accentLight, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        StableFullText(ctx.name, color = p.ink, fontSize = 19.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                    }
                }
                Box(Modifier.padding(vertical = 6.dp).fillMaxWidth().height(1.dp).background(Brush.horizontalGradient(listOf(p.accent, p.accent.copy(alpha = 0f)))))
                SceneFactsBody(ctx, p.muted, p.ink, null, omit = setOf("Console"))
            }
            Spacer(Modifier.height(8.dp)); KeyRow(sceneKeys(ctx), 6.dp, twoLineOnlyWhenAlone = true) { key(it) }
        }
    }
}

/** D354 (681p): the Pocket Quest window's side padding - 14 dp; 10 dp with large text, where the keys run under the art. */
internal fun pqPanelPadX(under: Boolean): Dp = if (under) 10.dp else 14.dp

/**
 * A Pocket Quest window key. D354 (681p, emulator e679r13, x1.3 beside the pulled-out disc): the window is ~294 dp wide there
 * and "Play game" missed one line by a few px, so the uniform row fell back to two-line keys ("Play / game"). With large text the
 * key's side padding is 6 dp (10 dp otherwise) and the panel's 10 dp: two whole one-line keys between the row's arrows.
 */
@Composable
internal fun PqSceneKey(k: WinAction, p: PqPalette, under: Boolean, size: TextUnit = 12.sp) =
    SceneKey(k, p.deep, p.accent, p.ink, p.onAccent, p.accent.copy(alpha = 0.45f), p.accentLight, CutCornerShape(5.dp), size = size,
        pad = pqKeyPad(under), height = 30.dp)

internal fun pqKeyPad(under: Boolean): Dp = if (under) 6.dp else 10.dp

/** The readable sizes a Pocket Quest key's word may take with large text, largest first (Play draws 15 % larger). */
internal val PQ_KEY_SIZES = listOf(12f, 11.5f, 11f, 10.5f, 10f)

/**
 * D354 (681p): the largest of [PQ_KEY_SIZES] at which every key's word stays on one line with at least two whole keys in a row
 * [rowW] wide (the row's ‹ › gutters left out when it scrolls) - each key measured as SceneKey draws it (sceneKeyWidth's sum).
 * 12 sp when even 10 sp can't (the row then takes its two-line keys, 674c).
 */
@Composable
internal fun pqKeyTextSize(actions: List<WinAction>, rowW: Dp, gap: Dp): TextUnit {
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val style = androidx.compose.material3.LocalTextStyle.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val words = actions.map { sceneLabel(it.label) to it.primary }
    val sz = remember(words, rowW, gap, style, density) {
        fun need(s: Float): Dp = words.maxOf { (w, primary) ->
            val px = measurer.measure(w, style.merge(androidx.compose.ui.text.TextStyle(fontSize = (if (primary) s * 1.15f else s).sp,
                fontWeight = FontWeight.Bold)), maxLines = 1, softWrap = false).size.width
            with(density) { px.toDp() } + (if (primary) 16.dp else 13.dp) + 5.dp + pqKeyPad(true) * 2 + 2.dp // (2 dp: font metrics on devices)
        }
        // (899: a page's only key, Play, stands in the place the first page gave it - half the row: "Play / game" broke there)
        PQ_KEY_SIZES.firstOrNull { s -> pqTwoFit(words.size.coerceAtLeast(2), need(s), rowW, gap) } ?: 12f
    }
    return sz.sp
}

/** D354 (pure): [n] one-line keys [need] wide fit [rowW]: all at once, or two at a time between the scrolling row's gutters. */
internal fun pqTwoFit(n: Int, need: Dp, rowW: Dp, gap: Dp): Boolean =
    need * n + gap * (n - 1) <= rowW || need * 2 + gap <= rowW - KEY_ROW_GUTTER * 2

// ───────────────────────────── Game shelf ─────────────────────────────

// (Update 507: ShelfPanel replaced — WinSceneFamilies.kt.)

// ───────────────────────────── Case stacks ─────────────────────────────

// (Update 507: StackPanel replaced — WinSceneFamilies.kt.)

// ───────────────────────────── Console stack ─────────────────────────────

@Composable
private fun ConsoleModule(ctx: WinSceneCtx) {
    val a = ctx.accent; val ink = Color(0xFFE9EBEF); val muted = Color(0xFF9CA2AD)
    val w = minOf(ctx.maxW, 600.dp)
    val shape = RoundedCornerShape(10.dp)
    // (529t, owner P3: the card you picked from the hand goes into the module's bay as the module opens, and back into the
    // hand on B - PickupOverlay; the bay's own case waits hidden until it has arrived.)
    val origin = LocalSceneOrigin.current
    val flight = androidx.compose.runtime.remember { StorageFlightSlot() }
    val rootAt = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Offset?>(null) }
    androidx.compose.runtime.CompositionLocalProvider(LocalStorageFlight provides (if (origin != null) flight else null)) {
    Box(Modifier.storageFlightRoot { if (rootAt.value != it) rootAt.value = it }) {
    Column(Modifier.width(w).heightIn(max = ctx.maxH).sceneEnter(ctx, squash = true, prewarm = origin != null)
        .then(if (origin != null) Modifier.onGloballyPositioned { flight.panel = it } else Modifier).clip(shape)
        .background(Brush.verticalGradient(listOf(Color(0xFF41454D), Color(0xFF2A2D33), Color(0xFF202227))))
        .border(2.dp, Brush.horizontalGradient(listOf(a, a.copy(alpha = 0.35f))), shape).padding(12.dp)) {
        // The module's front: its bay slot, the LED and the vents, as on the console blocks.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(RoundedCornerShape(50)).background(a))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF121317)))
            Spacer(Modifier.width(10.dp))
            Canvas(Modifier.width(54.dp).height(12.dp)) {
                for (i in 0 until 6) drawLine(Color.Black.copy(alpha = 0.45f), Offset(i * size.width / 6f + 3f, 1f), Offset(i * size.width / 6f + 3f, size.height - 1f), 2f)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row {
            // The game sitting in the bay — (update 507) its own case as the home draws it, not an empty well when it has no cover.
            val aspect = sceneCaseAspect(ctx.g.platform)
            val cw = minOf(w * 0.25f, 130.dp)
            SceneCase(ctx, Modifier.width(cw).height(cw / aspect).storageFlightSlot(true)
                .graphicsLayer { if (storageSlotHidden(origin != null, ctx.reveal())) alpha = 0f })
            Spacer(Modifier.width(12.dp))
            // (529k: Details / Achievements / Options show on the module's own screen beside the bay - ShelfFamilyPages.)
            val moduleKey: @Composable (WinAction) -> Unit = { k ->
                SceneKey(k, Color(0xFF2E3137), a, ink, onColour(a), Color.Black.copy(alpha = 0.5f), a, RoundedCornerShape(6.dp), size = 12.sp)
            }
            ShelfFamilyPages(ctx, Modifier.weight(1f), a, ink, Color(0xFF121317), { k ->
                SceneKey(k, Color(0xFF2E3137), a, ink, onColour(a), Color.Black.copy(alpha = 0.5f), a, RoundedCornerShape(6.dp), size = 12.sp, lineHeight = 15.sp, wide = true)
            }) { live, keys ->
                // (529k, KONKR x1.3 k529k2: the name kept room for three lines and the facts took their full height - with More open
                // the keys ran out of the module and the Saves line and ••• got no room. The name keeps only what it needs; the facts
                // give way to the keys, as in the other shelf-family cards.)
                StableFullText(ctx.name, color = ink, fontSize = 18.sp, maxLines = ctx.nameLines(3), fontWeight = FontWeight.Bold, reserve = false)
                Text(ctx.headConsole.uppercase(), color = a, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(6.dp))
                // (Update 507: the console is on the module's label already — not twice.)
                Column(Modifier.weight(1f, fill = false)) { SceneFactsBody(ctx, muted, ink, null, omit = setOf("Console")) }
                Spacer(Modifier.height(8.dp))
                KeyRow(keys, 6.dp) { k -> moduleKey(k) }
            }
        }
    }
    if (origin != null) PickupTarget(flight, rootAt.value, uniform = false) { SceneCase(ctx, Modifier.fillMaxSize()) }
    }
    }
}

// ───────────────────────────── Cover details ─────────────────────────────

@Composable
private fun CoverDetailPanel(ctx: WinSceneCtx) {
    // The big case stays where the layout shows it (left); the facts and keys open beside it, never over it.
    val a = ctx.accent; val ink = Color.White; val muted = Color.White.copy(alpha = 0.62f)
    val shortPanel = ctx.maxH < 420.dp
    val moreOpen = ctx.tools.any { it.label == "Less" }
    // (529r, owner P0 - KONKR ×1.3: half of a 556 dp wide window left the pages a 200 dp column, where an achievement's
    // name took four lines and the first row never fit. With large text on a compact screen the panel takes 60 % - it still
    // starts right of the big case (which ends at ~38 % of the width) and the home's name beside it stays in view.)
    val big = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.05f
    // (529t, Flip 2 ×1.3 fp529t13: at 60 % the panel's edge ran over the home's own title - "Shadow Of The Colossu". The panel
    // never starts left of where the title's words end (CoverFlight.headRight, window pixels) plus a gap; the window is centred,
    // so its right edge is (window + scene) / 2.)
    val dens = androidx.compose.ui.platform.LocalDensity.current
    val winW = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.width
    val headRight = CoverFlight.headRight
    val room = if (headRight != null && winW > 0) with(dens) { ((winW + ctx.maxW.toPx()) / 2f - headRight).toDp() } - 16.dp else ctx.maxW
    val share = coverPanelShare(ctx.maxW.value, big)
    val panelW = coverPanelWidth(ctx.maxW, share, room)
    Box(Modifier.width(ctx.maxW), contentAlignment = Alignment.CenterEnd) {
        Column(Modifier.width(panelW).heightIn(max = ctx.maxH).sceneEnter(ctx, rise = 0.08f).clip(RoundedCornerShape(12.dp))
            // (Update 471: fully opaque — at 97 % the home screen's big title still showed through faintly behind the name.)
            .background(Color(0xFF0E0F13)).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            // (Update 507: a lit edge toward the case it belongs to.)
            .drawBehind { drawRect(Brush.verticalGradient(listOf(a, a.copy(alpha = 0.2f))), size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height)) }
            .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)) {
            // (Update 469, D215: the panel was 86 % opaque — the home screen's own title and facts, right under it, showed through
            // as a second faded title behind the keys (worst with More open at 1.3×). It hides what it covers now.)
            // (The pages' own keys - Play, Full list, Back - stay a row under the page.)
            val pageKey: @Composable (WinAction) -> Unit = { k ->
                SceneKey(k, Color.White.copy(alpha = 0.07f), a, ink, onColour(a), Color.White.copy(alpha = 0.16f), a, RoundedCornerShape(8.dp),
                    size = 12.sp, pad = 10.dp, height = 30.dp, lineHeight = 15.sp, wide = true)
            }
            // (529k: Details / Achievements / Options are further panels beside the big case - ShelfFamilyPages; the case stays.)
            // (529o: the pages' card shows no second name - the home's big title beside the case already shows it in full.)
            androidx.compose.runtime.CompositionLocalProvider(LocalCoverReading provides CoverReadingProposal.on.value) {
            ShelfFamilyPages(ctx, Modifier, a, ink, Color.White.copy(alpha = 0.05f), pageKey, nameOnCard = false,
                // (529o: the pages take the panel's whole height - it was 86 % of it, the rest unused under the panel.)
                pageHeight = (ctx.maxH - 32.dp).coerceAtLeast(200.dp)) { _, keys ->
                CoverMainBody(ctx, keys, a, ink, muted, shortPanel, moreOpen)
            }
            }
        }
    }
}

/**
 * 529m (owner, #15 6865249152 - visual correction): Cover details' Info panel. The actions are ONE column of full-width bars -
 * Play, Details, then with More: Options, Achievements, Save sync, Inspect - each as wide as the panel, the same height, the
 * icons in one column; never two short keys packed in a row beside a long one alone. The save status is a full-width line of
 * its own under them (not a key); the round ••• is last. The actions are measured first and are never cut or scrolled; the
 * game's lines get the room above them, in this order of giving way:
 *  1. name, lines (console · year, or with More every fact in two plain lines) and, More closed, the facts and story;
 *  2. the lines without the name - the home screen shows the name in large type beside the case, uncovered;
 *  3. with More open at large text on a short screen nothing above the actions: More is then the panel's list of actions
 *     (the deliberate More mechanism); the facts are on Details, one bar away. Nothing is laid out at no height.
 */
@Composable
private fun CoverMainBody(ctx: WinSceneCtx, keys: List<WinAction>, a: Color, ink: Color, muted: Color, shortPanel: Boolean, moreOpen: Boolean) {
    val compact = shortPanel && moreOpen
    val measurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 8)
    val base = androidx.compose.material3.LocalTextStyle.current
    val nameSize = if (shortPanel) 20.sp else 24.sp
    val nameLines = if (shortPanel) 2 else 3
    val info = if (moreOpen) coverInfoLine(ctx) else ctx.console + (ctx.headYear?.let { " · $it" } ?: "")
    val played = if (moreOpen) coverPlayedLine(ctx) else null
    androidx.compose.ui.layout.SubcomposeLayout(Modifier.fillMaxWidth()) { c ->
        val w = c.maxWidth
        val loose = androidx.compose.ui.unit.Constraints(maxWidth = w)
        val gap = 10.dp.roundToPx()
        val act = subcompose("actions") { CoverActionColumn(ctx, keys, a, ink, muted, compact) }.map { it.measure(loose) }
        val actH = act.sumOf { it.height }
        val bounded = c.hasBoundedHeight
        val room = if (bounded) c.maxHeight - actH - gap else Int.MAX_VALUE
        fun h(t: String, size: androidx.compose.ui.unit.TextUnit, lh: androidx.compose.ui.unit.TextUnit, weight: FontWeight, lines: Int = Int.MAX_VALUE) =
            measurer.measure(t, base.merge(androidx.compose.ui.text.TextStyle(fontSize = size, lineHeight = lh, fontWeight = weight)),
                maxLines = lines, constraints = androidx.compose.ui.unit.Constraints(maxWidth = w)).size.height
        val linesH = h(info, 13.sp, 17.sp, FontWeight.SemiBold) + (played?.let { h(it, 12.sp, 16.sp, FontWeight.SemiBold) + 2.dp.roundToPx() } ?: 0)
        // The name at its readable minimum on one line (StableFullText fits itself into what it gets, then slides).
        val nameMin = h(ctx.name.take(1), fitMin(nameSize), fitMin(nameSize) * 1.2f, FontWeight.Bold, 1)
        val variant = when {
            linesH + nameMin <= room -> 0
            linesH <= room -> 1
            // (922: no room for the lines but for the name: the name alone, not a bare column of keys)
            nameMin <= room -> 3
            else -> 2
        }
        val head = if (variant == 2) emptyList() else subcompose("head$variant") {
            CoverHeadLines(ctx, variant != 1, if (variant == 3) "" else info, if (variant == 3) null else played, nameSize, if (variant == 3) 1 else nameLines, a, ink, muted)
        }.map { it.measure(androidx.compose.ui.unit.Constraints(maxWidth = w, maxHeight = if (bounded) room.coerceAtLeast(0) else androidx.compose.ui.unit.Constraints.Infinity)) }
        val headH = head.sumOf { it.height }
        // More closed: the facts and story under the lines, in what is left (they give way, as before - update 471).
        val factsRoom = if (bounded) room - headH - 10.dp.roundToPx() else androidx.compose.ui.unit.Constraints.Infinity
        val facts = if (!moreOpen && variant == 0 && factsRoom >= 28.dp.roundToPx()) subcompose("facts") {
            Column(Modifier.fillMaxWidth()) { SceneFactsBody(ctx, muted, ink, null, omit = COVER_DETAIL_OMIT) }
        }.map { it.measure(androidx.compose.ui.unit.Constraints(maxWidth = w, maxHeight = factsRoom)) } else emptyList()
        val factsH = facts.sumOf { it.height }
        val topH = headH + (if (factsH > 0) 10.dp.roundToPx() + factsH else 0)
        val total = topH + (if (topH > 0) gap else 0) + actH
        layout(w, if (bounded) minOf(total, c.maxHeight) else total) {
            var y = 0
            head.forEach { it.place(0, y); y += it.height }
            if (factsH > 0) { y += 10.dp.roundToPx(); facts.forEach { it.place(0, y); y += it.height } }
            if (topH > 0) y += gap
            act.forEach { it.place(0, y); y += it.height }
        }
    }
}

/** 529m: the name (when [name]) and the panel's plain lines - console · year, or with More every fact and what you've played. */
@Composable
private fun CoverHeadLines(ctx: WinSceneCtx, name: Boolean, info: String, played: String?, nameSize: androidx.compose.ui.unit.TextUnit, nameLines: Int,
    a: Color, ink: Color, muted: Color) {
    Column(Modifier.fillMaxWidth()) {
        if (name) StableFullText(ctx.name, color = ink, fontSize = nameSize, modifier = Modifier.weight(1f, fill = false), maxLines = nameLines,
            fontWeight = FontWeight.Bold, lineHeight = nameSize * 1.2f, reserve = false)
        // (Update 471: with More open every fact moves up into two plain lines - console · year · maker · genre, then what you've
        // played. 529m: words kept together where a line can break evenly - no lone last word.)
        if (info.isNotEmpty()) Text(info, color = a, fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold,
            style = androidx.compose.material3.LocalTextStyle.current.copy(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph))
        if (played != null) Text(played, color = muted, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 2.dp))
    }
}

/**
 * 529m (owner, #15): the panel's actions - full-width bars of one height, one action a bar, in the window's order; then the
 * save status as a full-width line (its icon level with its first line, the words kept whole); the round ••• last.
 */
@Composable
private fun CoverActionColumn(ctx: WinSceneCtx, keys: List<WinAction>, a: Color, ink: Color, muted: Color, compact: Boolean) {
    val more = keys.filter(PopupLab::isMore)
    val status = keys.filter { k -> k !in more && ctx.chips.any { it.label == k.label } }
    val bars = keys.filter { it !in more && it !in status }
    val barH = if (compact) 28.dp else 32.dp
    // (673g, owner brief 15 Nov - vertical menus, WWE SvR 2011 style: every action - More too, the last - a bar of the same width
    // and height in one column; the save status a line of its own under them, not between the keys.)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 6.dp)) {
        UniformKeyColumn(bars + more, if (compact) 5.dp else 6.dp, fill = true) { k ->
            SceneKey(k, Color.White.copy(alpha = 0.07f), a, ink, onColour(a), Color.White.copy(alpha = 0.16f), a, RoundedCornerShape(8.dp),
                size = 12.sp, pad = 12.dp, height = barH, lineHeight = 15.sp, wide = true)
        }
        status.forEach { k -> CoverStatusLine(k, a, ink, muted) }
    }
}

/** 529m: the save status as information - a quiet full-width line, not a key-shaped label; still a stop for A / a tap (it opens sync). */
@Composable
private fun CoverStatusLine(k: WinAction, a: Color, ink: Color, muted: Color) {
    SceneControl(k, Modifier.fillMaxWidth()) { on ->
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(if (on) a.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.035f))
                .border(if (on) 2.dp else 0.dp, if (on) a else Color.Transparent, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(Modifier.width(18.dp).padding(top = 1.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.Icon(k.icon, null, tint = if (k.urgent) Color(0xFFFF8A3D) else muted, modifier = Modifier.size(14.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(k.label, color = if (k.urgent) Color(0xFFFF8A3D) else if (on) ink else muted, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                style = androidx.compose.material3.LocalTextStyle.current.copy(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph))
        }
    }
}

/**
 * Update 507 (owner review: Cover details' window "has no artwork although the home is all about the cover"): the big case the
 * home shows on the left stays in full view — the dim is light there and deep only under the panel on the right.
 */
internal val coverDetailsVeil: Brush = Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.12f), 0.45f to Color.Black.copy(alpha = 0.2f), 0.55f to Color.Black.copy(alpha = 0.62f), 1f to Color.Black.copy(alpha = 0.78f))

/** Update 425: the Disc station window's labels for what the game really comes on. */
internal fun discPanelLabels(platform: String): Pair<String, String> =
    // (Update 506, owner review of the 505 visual report: Disc station's window said "CARTRIDGE / SLOT A" on a disc player whose
    // home says "Disc View" (794; it was "On CD") — the deck plays everything as a disc. Its own terms now: the disc kind the home shows, read as a disc.)
    discKindPlate(discKind(platform)) to "DISC 1 · TRACK 01"

/** Update 506: the home's disc kind as the deck's plate. 794: a game that never came on a disc reads DISC VIEW (it said
 *  COMPACT DISC - a format the cartridge game never shipped on); real formats print as they are (CD-ROM, DVD-ROM...). */
internal fun discKindPlate(kind: String): String = kind.uppercase()

/** Update 471: Cover details' header line already shows these. */
internal val COVER_DETAIL_OMIT = setOf("Console", "Year")
/** With More open: what you've played is on its own line under the console (coverPlayedLine). */
internal val COVER_DETAIL_OMIT_MORE = COVER_DETAIL_OMIT + setOf("Made by", "Genre", "Played", "Last played", "Trophies")
internal fun coverInfoLine(ctx: WinSceneCtx): String = coverInfoLine(ctx.console, ctx.headYear, ctx.developer.known(), ctx.genres.known())
internal fun coverInfoLine(console: String, year: String?, developer: String?, genres: String?): String =
    listOfNotNull(console, year, developer, genres).filter { it.isNotBlank() }.joinToString(" · ")
internal fun coverPlayedLine(ctx: WinSceneCtx): String = coverPlayedLine(ctx.played, ctx.last, ctx.earned, ctx.total)
internal fun coverPlayedLine(played: String, last: String?, earned: Int, total: Int): String =
    listOfNotNull(if (played.startsWith("Never")) played else "Played $played", last?.let { "last " + dayInLine(it) }, if (total > 0) "$earned / $total trophies" else null).joinToString("  ·  ")

/** 529r: Cover details' panel share of the window's width - 60 % with large text on a compact window (< 720 dp), else half. */
internal fun coverPanelShare(maxWdp: Float, bigText: Boolean): Float = if (bigText && maxWdp < 720f) 0.6f else 0.5f

/** 529t: Cover details' panel width - its share of the window (≤ 560 dp), never wider than the [room] right of the home's
 *  title / case column, and never under 40 % of the window. (834, D606: with large text on a compact window, never under half:
 *  beside a long title the pages got 40 % of a 4:3 screen and broke words - "Unbreaka / ble". The panel is opaque.) Pure. */
internal fun coverPanelWidth(maxW: androidx.compose.ui.unit.Dp, share: Float, room: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp =
    minOf(maxW * share, 560.dp, room).coerceAtLeast(maxW * (if (share > 0.5f) 0.5f else 0.4f))

/** 773a: the Pocket faces' key word line - a multiple of its own size, not the theme's 24 sp body line. */
internal const val POCKET_KEY_LINE = 1.2f
/** 773a: room above and below a Pocket key's word, so a two-line word never touches the key's edge. */
internal val POCKET_KEY_PAD_V = 3.dp
