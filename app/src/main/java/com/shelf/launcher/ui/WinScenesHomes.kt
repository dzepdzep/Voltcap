package com.shelf.launcher.ui

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

/*
 * Next version: the windows of Cinema and Arctic hub (see WinScenes.kt for how a layout's own window works).
 * - Cinema Premiere: the billboard grown into the game's own page — its art across the top, rising out of the tile you
 *   picked and settling as the page opens out from it; the logo or name over the art, a line of facts, Play as the big
 *   white key, the other actions as round keys with their names under them, the story and achievements beside them.
 * - Arctic info drawer: a drawer sliding out from the right edge, the poster you picked standing on the left; in the
 *   drawer the clear logo, an info list with icons, the plot, and the actions as a media-centre list (icon, name, the one
 *   you're on a full-width bar).
 * The other pages (details, options, achievements, performance) are GameWindow's own, drawn inside each window.
 */

private fun homeWinPageName(p: WinPage) = when (p) {
    WinPage.MAIN -> "Overview"; WinPage.DETAILS -> "Details"; WinPage.OPTIONS -> "Options"; WinPage.TROPHIES -> "Achievements"
}

// ---------------------------------------------------------------------------------------------------------------------
// Cinema Premiere
// ---------------------------------------------------------------------------------------------------------------------

@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun CinemaPremiere(ctx: WinSceneCtx) {
    val w = minOf(ctx.maxW, 860.dp)
    val h = minOf(ctx.maxH, 560.dp)
    val compact = h < 400.dp
    val accent = cinemaAccent()
    Box(
        Modifier.width(w).height(h).graphicsLayer {
            // Opens out of the tile: up from a little smaller, its corners rounding in as it settles.
            val k = ctx.reveal().coerceIn(0f, 1f)
            val e = 1f - (1f - k) * (1f - k) * (1f - k)
            val s = 0.82f + 0.18f * e
            scaleX = s; scaleY = s
            transformOrigin = TransformOrigin(0.5f, 0.62f)
            alpha = (k * 2.2f).coerceIn(0f, 1f)
            shape = RoundedCornerShape(10.dp); clip = true
            shadowElevation = 24.dp.toPx() * e
        }.background(Color(0xFF181818))
    ) {
        Column(Modifier.fillMaxSize()) {
            // The art: the game's backdrop with a slow drift in, fading into the page.
            // (Update 507, owner review of 506: the title no longer sits on the picture — it has its own line under it, see below.)
            // (682r, AchFirstRow x1.3: on the service's own screens the band steps back to a strip, the title line with it - the
            // EPISODES list had 51 of an episode's 95 px.)
            val onPage = ctx.page != WinPage.MAIN
            Box(Modifier.fillMaxWidth().height(h * (if (onPage) 0.10f else if (compact) 0.30f else 0.36f)).clipToBounds()) {
                val art = ctx.backdrop ?: ctx.wide ?: ctx.cover
                // (Update 469: the window-wide backdrop at the screen's size — rememberBackdropRequest — not the 360–720 px card decode.)
                // (Batch 523, Smart Fill: a cover standing in for the backdrop shows whole over its soft copy instead of a band cut
                // out of its middle.)
                if (art != null) SmartArt(
                    art, null, Modifier.fillMaxSize().graphicsLayer {
                        val k = ctx.reveal().coerceIn(0f, 1f); val z = 1.14f - 0.14f * k; scaleX = z; scaleY = z
                    }, request = if (art == ctx.cover) rememberStyleArtRequest(art) else rememberBackdropRequest(art), maxCrop = SmartFill.maxCropFor(art, ctx.cover)
                )
                // (682ag, owner review 23 Nov: no picture left the opening scene an empty dark band - a title card instead: the
                // projector's beam over the game's colour, the console as the studio's card.)
                else CinemaNoArtBand(ctx, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.55f to Color(0xFF181818).copy(alpha = 0.35f), 1f to Color(0xFF181818))))
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to Color(0xFF181818).copy(alpha = 0.7f), 0.5f to Color.Transparent)))
            }
            // The title line: on the page's own dark, never over the art (a busy or bright picture can't swallow it); a lit edge
            // in Cinema's colour (its red, or your colours) marks the premiere. Rises in with the window.
            Row(
                Modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 2.dp).graphicsLayer {
                    val k = ctx.reveal().coerceIn(0f, 1f); translationY = (1f - k) * 18.dp.toPx(); alpha = k
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.width(4.dp).height(if (onPage) 26.dp else if (compact) 34.dp else 50.dp).clip(RoundedCornerShape(2.dp)).background(accent))
                Spacer(Modifier.width(12.dp))
                LogoOrName(ctx.logo, ctx.name, Modifier.height(if (onPage) 32.dp else if (compact) 40.dp else 56.dp).fillMaxWidth(0.7f)) { StableFullText(ctx.name, color = Color.White, fontSize = if (onPage) 18.sp else if (compact) 22.sp else 30.sp, fontWeight = FontWeight.Black, maxLines = ctx.nameLines(2), reserve = false) }
            }
            // Update 487 (E7 Cinema actions, owner-approved): the round keys run under both columns (the page's whole width)
            // instead of under the facts only — there, 5 of the 8 fitted and Manual / Inspect / Back wrapped below the window.
            // (674c, KONKR x1.3 k674a: on a short window the round keys' row left Play 35 px of a 58 dp key - its word cut, and
            // smaller than the keys (the gate's Play-first rule, D333). There Play is the first key of that row, its white plate
            // filling the same cell as every other key; on a taller window it stays the big key over them.)
            val playInRow = ctx.maxH < 440.dp
            Column(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 10.dp)) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Column(Modifier.weight(1.25f).fillMaxHeight()) {
                    // (Update 506's premiere bar over the facts moved to the title line's lit edge, update 507.)
                    // The line of facts, the "mastered" green like a match score.
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (ctx.total > 0 && ctx.earned >= ctx.total) { Text("MASTERED", color = Color(0xFF46D369), fontSize = 13.sp, fontWeight = FontWeight.Black); Spacer(Modifier.width(10.dp)) }
                        FullText(listOfNotNull(ctx.year.known(), ctx.headConsole, ctx.genres.known()?.substringBefore(",")).joinToString("   "), color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp,
                            maxLines = if (onPage) 1 else 2, lineHeight = 17.sp, reserve = false) // (893: a long console's name slid the year away over empty room)
                    }
                    Spacer(Modifier.height(if (onPage) 4.dp else 10.dp))
                    if (ctx.page == WinPage.MAIN && !playInRow) {
                        val play = ctx.buttons.filter { it.primary }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            play.forEach { a ->
                                SceneControl(a, Modifier) { on ->
                                    // (673g: as tall as the round keys with their names (the popup gate's Play-first rule) - the
                                    // streaming app's big white Play.)
                                    Row(
                                        Modifier.heightIn(min = if (compact) 58.dp else 66.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = if (on) 1f else 0.9f))
                                            .then(if (on) Modifier.border(3.dp, accent, RoundedCornerShape(6.dp)) else Modifier)
                                            .padding(horizontal = 22.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(a.icon, null, tint = Color.Black, modifier = Modifier.size(22.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(a.label, color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else if (ctx.page == WinPage.MAIN && compact) {
                        // (922: a low window has no side column - the story and how far you are stood nowhere, and its middle was empty.)
                        // (Only in whole lines: with very large text on a small screen the keys leave no room, and a sliver of it showed.)
                        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                            val whole = with(androidx.compose.ui.platform.LocalDensity.current) { 17.sp.toDp() } + 4.dp
                            if (maxHeight >= whole) Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth()) { RestStory(ctx, Color.White.copy(alpha = 0.85f), 13.sp, 18.sp, Modifier.widthIn(max = 640.dp)) }
                        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            FullText(ctx.playedWords + (ctx.last?.let { "  ·  last " + dayInLine(it) } ?: ""), color = Color.White.copy(alpha = 0.66f), fontSize = 12.sp, maxLines = 1, reserve = false, modifier = Modifier.weight(1f, fill = false))
                            if (ctx.total > 0) {
                                Spacer(Modifier.width(18.dp))
                                Icon(androidx.compose.material.icons.Icons.Filled.EmojiEvents, null, tint = accent, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${ctx.earned} / ${ctx.total}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(10.dp))
                                Box(Modifier.width(120.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.18f))) {
                                    Box(Modifier.fillMaxHeight().fillMaxWidth((ctx.earned.toFloat() / ctx.total).coerceIn(0f, 1f)).background(accent))
                                }
                            }
                        }
                            }
                        }
                    } else if (ctx.page != WinPage.MAIN) {
                        // (674d: only the other pages - k674c drew the page body and these keys on the main page too where Play
                        // went into the round keys' row, the main page's own keys squeezed to 5 px.)
                        // (682o, P2 batch 2: the service's own screens - MORE INFO, EPISODES, MY LIST & MORE - WinPagesCinema.kt.)
                        NativePages(ctx, Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.05f)),
                            label = "cinemaPage", move = ::cinemaMove) { pg, pageLive ->
                            CinemaPage(ctx, pg, pageLive, accent, Modifier.fillMaxSize().padding(8.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        // (674d, owner brief 15 Nov: the page's keys one row of identical keys - they were as wide as their words.)
                        // (682ab: two page slots - Play keeps the first half with or without the page's own key)
                        UniformKeyRow(ctx.buttons, 8.dp, slots = PAGE_SLOTS) { a ->
                                SceneControl(a, Modifier) { on ->
                                    Box(Modifier.uniformFill().clip(RoundedCornerShape(4.dp)).background(if (on) Color.White else Color(0xFF333333)).padding(horizontal = 14.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center) {
                                        Text(a.label, color = if (on) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                                    }
                                }
                        }
                    }
                }
                if (ctx.page == WinPage.MAIN && !compact) {
                    Spacer(Modifier.width(18.dp))
                    // The story and the achievements, as the side column of the page.
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        val s = rememberScrollState()
                        // (Update 428, D107: reachable with the D-pad — it only scrolled by touch.)
                        // (Update 478: a focus stop only when there is something to read — with no story / maker / kinds it
                        // was an empty control 18 px wide (T3 meta=none, Odin), under the gate's 24 dp.)
                        val readable = !ctx.summary.isNullOrBlank() || ctx.developer != null || ctx.genres != null
                        Column(Modifier.weight(1f).fillMaxWidth().then(if (readable) Modifier.sceneReadable(s, ctx.accent, onlyWhenScrolls = true) else Modifier).sceneFadeEdges(s).verticalScroll(s)) {
                            ctx.summary?.takeIf { it.isNotBlank() }?.let { Text(it, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 19.sp) }
                            Spacer(Modifier.height(8.dp))
                            Text(listOfNotNull(ctx.developer?.let { "Developer: $it" }, ctx.genres?.let { "Genres: $it" }).joinToString("\n"),
                                color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, lineHeight = 17.sp)
                        }
                        Text(ctx.playedWords + (ctx.last?.let { "  ·  last " + dayInLine(it) } ?: ""), color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        if (ctx.total > 0) {
                            Spacer(Modifier.height(4.dp))
                            Box(Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.18f))) {
                                Box(Modifier.fillMaxHeight().fillMaxWidth(ctx.earned.toFloat() / ctx.total).background(accent))
                            }
                            Text("${ctx.earned} of ${ctx.total} achievements", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                        }
                    }
                }
            }
            if (ctx.page == WinPage.MAIN) {
                val rest = ctx.buttons.filter { !it.primary && !it.back } + ctx.tools
                val back = ctx.buttons.filter { it.back }
                Spacer(Modifier.height(8.dp))
                // The other actions as round keys with their names under them (as a streaming app's "My list", "Rate");
                // each key is as wide as its name, which stays whole on one line.
                // (Update 478, R26: they wrap to a second line instead of scrolling sideways — a key half under the
                // window's edge measured 18 px wide on the Odin (T3 o477T3A), and actions never sit in a scrolling row.)
                // (673g, owner brief 15 Nov: the round keys stay round - a streaming app's own controls - but as ONE group of
                // identical cells (the widest name's), one row that scrolls a whole key at a time, never wrapped.)
                val first = if (playInRow) ctx.buttons.filter { it.primary } else emptyList()
                UniformKeyRow(first + rest + back, 8.dp) { a ->
                        if (a.primary) SceneControl(a, Modifier) { on ->
                            Row(
                                Modifier.uniformFill().heightIn(min = 36.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = if (on) 1f else 0.9f))
                                    .then(if (on) Modifier.border(3.dp, accent, RoundedCornerShape(6.dp)) else Modifier)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(a.icon, null, tint = Color.Black, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(a.label, color = Color.Black, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2)
                            }
                        } else
                        SceneControl(a, Modifier.widthIn(min = if (compact) 58.dp else 66.dp)) { on ->
                            Column(Modifier.uniformFill(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Box(
                                    Modifier.size(if (compact) 38.dp else 44.dp).clip(CircleShape)
                                        .background(if (on) Color.White else Color(0xFF2A2A2A))
                                        .border(2.dp, if (a.urgent) accent else if (on) Color.White else Color.White.copy(alpha = 0.45f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) { Icon(a.icon, null, tint = if (on) Color.Black else Color.White, modifier = Modifier.size(20.dp)) }
                                Spacer(Modifier.height(3.dp))
                                // (v0.6.66 popup polish: 10 sp at 72 % was hard to read on the GT78's small screen.)
                                Text(a.label, color = Color.White.copy(alpha = if (on) 1f else 0.86f), fontSize = if (compact) 12.sp else 11.sp,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, softWrap = false,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                }
            }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// Arctic info drawer
// ---------------------------------------------------------------------------------------------------------------------

/** 682ag (pure): Arctic's menu width - the split's share (45 %), more where its longest word needs it, never over 60 %. */
internal fun arcticMenuWidth(totalDp: Float, needDp: Float, splitGap: Float): Float =
    maxOf((totalDp - splitGap) * 0.45f, needDp).coerceAtMost((totalDp - splitGap) * 0.6f)

/** 682ag (pure): the info list puts the field over its value where a 92 dp field column leaves the value under 120 dp. */
internal fun arcticStackFacts(infoDp: Float): Boolean = infoDp - 92f < 120f

@Composable
internal fun ArcticDrawer(ctx: WinSceneCtx) {
    val w = minOf(ctx.maxW, 900.dp)
    val h = minOf(ctx.maxH, 560.dp)
    val compact = h < 400.dp
    // (Update 469, D213: with larger text (1.3×) on a short screen — the KONKR, 427 dp — the eight action rows didn't fit beside
    // the facts and Back was cut. Then the actions take the drawer's whole width in two columns; the facts stay on Details.)
    val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    // (Recheck at 1.3× on the KONKR: its drawer is compact (< 400 dp) — the first fix tested !compact and missed it; Back was
    // still cut by the list's scroll. Compact or not, larger text on a short drawer takes the two columns.)
    val big = fontScale > 1.1f && h < 480.dp
    // (Two columns only where each gets ~150 dp: beside the inspected case the drawer is ~230 dp and the words were cut
    // ("ls D", "syn"). There one column with tighter rows — eight rows of 1.3× text fit a 400 dp drawer.)
    val tight = big && (w * 0.66f - 44.dp) >= 300.dp
    // (Also a compact drawer whose rows don't fit at the normal height — the Odin at display size larger, its Performance key
    // in the list: Back cut by 12 px. Rows ~ line + 12 dp padding + 2 dp gap; the logo, title and rule take ~130 dp.)
    val lineDp = with(androidx.compose.ui.platform.LocalDensity.current) { 18.sp.toDp() }
    val rowsNeed = (lineDp + 14.dp) * (ctx.buttons.size + ctx.tools.size)
    val dense = (big && !tight) || (compact && rowsNeed > h - 130.dp)
    val accent = ctx.accent
    Box(Modifier.width(w).height(h)) {
        // The poster you picked, standing on the left as the drawer comes out past it.
        Box(
            // (942, D1021, the Nova: no wider than what the drawer leaves - it ran on under it.)
            Modifier.align(Alignment.CenterStart).height(minOf(h * 0.78f, (w * 0.34f - 14.dp) / 0.68f)).aspectRatio(0.68f).winCoverShape(ctx, 0.5f, 0.5f).graphicsLayer {
                val k = ctx.reveal().coerceIn(0f, 1f)
                translationX = (1f - k) * 40.dp.toPx()
                alpha = k
                shape = RoundedCornerShape(12.dp); clip = true
                shadowElevation = 18.dp.toPx() * k
            }.background(Color(0xFF1B2633))
        ) {
            ctx.cover?.let { SmartArt(it, ctx.name, Modifier.fillMaxSize(), maxCrop = SmartFill.maxCropFor(it, ctx.cover)) }
                ?: ArcticNoArt(ctx, Modifier.fillMaxSize()) // (682y: no picture - the console's plate, not an empty panel)
        }
        // The drawer.
        Column(
            Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.66f).graphicsLayer {
                val k = ctx.reveal().coerceIn(0f, 1f)
                val e = 1f - (1f - k) * (1f - k)
                translationX = (1f - e) * size.width * 0.9f
                shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp); clip = true
            }.background(Brush.horizontalGradient(listOf(Color(0xF2101A26), Color(0xFA0B121B))))
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            LogoOrName(ctx.logo, ctx.name, Modifier.height(if (compact) 36.dp else 52.dp).fillMaxWidth()) { StableFullText(ctx.name, color = Color.White, fontSize = if (compact) 20.sp else 26.sp, fontWeight = FontWeight.Bold, maxLines = ctx.nameLines(2), reserve = false) }
            Text(homeWinPageName(rememberHeadingPage(ctx.page)).uppercase(), color = accent, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
            Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.12f)))
            if (ctx.page == WinPage.MAIN) { androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f)) {
                // (682ag, owner review 23 Nov - Arctic, RP Classic x1.3: "Achievements" was cut in the menu and the info values
                // wrapped almost letter by letter beside a fixed 92 dp field column. The menu takes the width its longest word
                // needs (from the split's share up to 60 % of the drawer); the info list gets the rest and, where that is too
                // narrow for the field column and a value side by side, puts the field over its value - same text sizes.)
                val acts = ctx.buttons.filter { !it.back } + ctx.tools + ctx.buttons.filter { it.back }
                val arcMeasurer = androidx.compose.ui.text.rememberTextMeasurer(cacheSize = 8)
                val arcDens = androidx.compose.ui.platform.LocalDensity.current
                val arcStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                val longestPx = acts.flatMap { it.label.split(' ') }.maxOfOrNull { arcMeasurer.measure(it, arcStyle, softWrap = false, maxLines = 1).size.width } ?: 0
                val totalW = maxWidth
                val menuW = arcticMenuWidth(maxWidth.value, with(arcDens) { longestPx.toDp() }.value + 20f + 12f + 24f + 4f, splitGap = 18f).dp
                Row(Modifier.fillMaxSize()) {
                    // The actions as a media-centre list.
                    val s = rememberScrollState()
                    @Composable fun actionRow(a: WinAction, m: Modifier, fixed: Boolean = false) {
                            SceneControl(a, m) { on ->
                                Row(
                                    // ([fixed]: the row's height is set by its slot (D284) — the band fills it, the word centred.)
                                    Modifier.fillMaxWidth().then(if (fixed) Modifier.fillMaxHeight() else Modifier).clip(RoundedCornerShape(8.dp))
                                        .background(if (on) accent else Color.Transparent).padding(horizontal = 12.dp, vertical = if (fixed) 0.dp else if (dense) 3.dp else if (compact || tight || h < 500.dp) 6.dp else 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(a.icon, null, tint = if (on) Color.Black else if (a.urgent) accent else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(12.dp))
                                    // (Update 467: its own line height — the theme's 24 sp line made every row 36 dp and pushed Back
                                    // half off the drawer on the KONKR.)
                                    FullText(a.label, color = if (on) Color.Black else Color.White, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = if (a.primary || on) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                    }
                    if (tight) {
                        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            acts.chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    pair.forEach { a -> actionRow(a, Modifier.weight(1f)) }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else androidx.compose.foundation.layout.BoxWithConstraints(Modifier.then(if (compact) Modifier.weight(0.9f) else Modifier.width(menuW)).fillMaxHeight()) {
                        // (Update 488, D284: the rows share the drawer's room — on the Thor (1080p) Back was cut 57 px at the bottom of
                        // the scrolling list. Each row its design height when there is room, down to a 26 dp row; scrolling below that.)
                        val lineH = with(androidx.compose.ui.platform.LocalDensity.current) { 18.sp.toDp() }
                        val rowH = fitRowHeight(maxHeight, acts.size, 2.dp, lineH + (if (dense) 6.dp else if (compact || tight || h < 500.dp) 12.dp else 18.dp), maxOf(26.dp, lineH + 6.dp))
                        Column(Modifier.fillMaxSize().then(if (rowH == null) Modifier.sceneFadeEdges(s).verticalScroll(s) else Modifier), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            acts.forEach { a -> actionRow(a, Modifier.fillMaxWidth().then(if (rowH != null) Modifier.height(rowH) else Modifier), fixed = rowH != null) }
                        }
                    }
                    if (!compact && !tight) {
                        Spacer(Modifier.width(18.dp))
                        // The info list and the plot.
                        val s2 = rememberScrollState()
                        // (Update 428, D107: the plot reachable with the D-pad — its last rows were cut for a controller. 836, D621: only when there is
                        // more to read - three facts in a big empty ring took the D-pad for nothing.)
                        val infoW = totalW - menuW - 18.dp
                        val stack = arcticStackFacts(infoW.value)
                        Column(Modifier.weight(1f).fillMaxHeight().sceneReadable(s2, accent, onlyWhenScrolls = true).sceneFadeEdges(s2).verticalScroll(s2)) {
                            @Composable fun line(k: String, v: String?) {
                                if (v.isNullOrBlank()) return
                                if (stack) Column(Modifier.padding(vertical = 2.dp)) {
                                    Text(k, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, lineHeight = 14.sp)
                                    WholeWordsText(v, color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 16.sp)
                                } else Row(Modifier.padding(vertical = 2.dp)) {
                                    Text(k, color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp, modifier = Modifier.width(92.dp))
                                    WholeWordsText(v, color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                }
                            }
                            line("System", ctx.console)
                            line("Released", ctx.year)
                            line("Developer", ctx.developer)
                            line("Genre", ctx.genres)
                            line("Played", ctx.playedFact)
                            line("Last played", ctx.last)
                            if (ctx.total > 0) line("Achievements", "${ctx.earned} / ${ctx.total}")
                            ctx.summary?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(8.dp))
                                Text(it, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                }
                }
            } else {
                // (682y, P2 batch 4: the drawer's own pages - its info list, its media-centre lists - WinPagesArctic.kt.)
                NativePages(ctx, Modifier.weight(1f).fillMaxWidth(), label = "arcticPage", move = ::arcticMove) { pg, pageLive ->
                    ArcticPage(ctx, pg, pageLive, Modifier.fillMaxSize())
                }
                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ctx.buttons.forEach { a ->
                        SceneControl(a, Modifier) { on ->
                            Text(a.label, color = if (on) Color.Black else Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(if (on) accent else Color.White.copy(alpha = 0.08f)).padding(horizontal = 14.dp, vertical = 7.dp))
                        }
                    }
                }
            }
        }
    }
}
