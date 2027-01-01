package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.HomeLayout

/*
 * 836 (owner, 31 Dec 2026: "The 2nd screen on devices like the AYN Thor already has fitting styles with some layouts - which can we
 * expand on?" - "Do many more than just those"): EVERY layout that had none gets its own second-screen half.
 *
 * Five layouts were built for two screens (TwinScreens.kt: Twin desk / icons / showcase, Pocket classic / ribbon); the other 47 showed
 * the general dashboard (SecondScreenHome), whatever the layout looked like. Now each of them draws a lower half for the game you're on
 * - its picture, name and facts, Play / Details / Achievements / Favorite, the games beside it to tap or flick through, and the
 * category - in the SAME hand as the game window that layout opens: its panel, frame, inks, keys, type and words (GameWindow's
 * lookFor, through [lowerLookFor]). Four arrangements ([LowerKind]), by what the layout is: a case in your hand, a wide picture, a
 * list of names, a wall of covers.
 *
 * - Touch: every key and game is a tap; a sideways (list: up / down) drag steps through the games.
 * - Controller: SecondPad (▼ past the main screen's last row comes here; ◀ ▶ ▲ ▼, A, B back up) - every key is a padTarget.
 * - Nothing scrolls and nothing is cut: the games shown are a window round the one you're on, as many as fit whole; facts that
 *   have no room are left out whole (the window has them all).
 * - Rule 14: a category change swaps the games in place - there is no entrance, fade or slide anywhere in this file.
 * - The dashboard stays one tap away (the Dashboard key; the arrow in its header comes back), and Settings › Screens ›
 *   "Second screen follows the layout" > Universal dashboard turns the halves off altogether.
 * - 838: what a half shows is its layout's COMPANION now (LowerCompanions.kt: the TV room's remote, the shelf's case and manual,
 *   the memory card's saves ...); the four arrangements below are the pick "Scene and facts" (Custom companion).
 */

/** How a layout's lower half is arranged. */
internal enum class LowerKind {
    /** The thing in your hand: the cover upright on the left, its facts and keys beside it. */
    SPLIT,
    /** A wide picture across the screen, the name on it, the keys under it. */
    BANNER,
    /** The games as a list of names in the layout's type, the picture and keys beside it. */
    LIST,
    /** A wall of covers to tap, the game you're on along the bottom. */
    GRID
}

/** 836: the arrangement of [this] layout's lower half; null = it has its own two-screen design, or none (Layout Studio is yours to build). */
internal val HomeLayout.lowerKind: LowerKind? get() = when (this) {
    HomeLayout.TWIN_DESK, HomeLayout.TWIN_ICONS, HomeLayout.TWIN_SHOWCASE, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON,
    HomeLayout.CUSTOM -> null
    // cases, boxes, discs, cabinets: something you hold
    HomeLayout.TV, HomeLayout.SHELF, HomeLayout.STACKS, HomeLayout.CASEFLOW, HomeLayout.BOX, HomeLayout.STORAGE, HomeLayout.SHOP,
    HomeLayout.DISCS, HomeLayout.CONSOLES, HomeLayout.CRATE, HomeLayout.CARDS, HomeLayout.COVERDETAILS, HomeLayout.ARCADE,
    HomeLayout.CUBE, HomeLayout.HUB, HomeLayout.ORBIT,
    // (837: a bubble is something you hold too - the game in its glossy bubble, as on the layout's own screen)
    HomeLayout.BUBBLES -> LowerKind.SPLIT
    // layouts led by a wide picture
    HomeLayout.CLASSIC, HomeLayout.TILES, HomeLayout.HERO, HomeLayout.HERO_TILES, HomeLayout.SPOT, HomeLayout.CINEMA, HomeLayout.DASH,
    HomeLayout.LIVE, HomeLayout.RESUME, HomeLayout.MAGAZINE, HomeLayout.ARTLIB, HomeLayout.AIRY,
    HomeLayout.TIMELINE, HomeLayout.PANELS -> LowerKind.BANNER
    // menus and lists
    HomeLayout.SIDE, HomeLayout.CROSS, HomeLayout.TERMINAL, HomeLayout.FILESELECT, HomeLayout.MEMCARD, HomeLayout.LIBRARY,
    HomeLayout.NIGHT, HomeLayout.BLADES, HomeLayout.GREENCORE, HomeLayout.POCKET, HomeLayout.CAMERA, HomeLayout.ARCTIC,
    HomeLayout.CIRCUIT -> LowerKind.LIST
    // grids of icons
    HomeLayout.GRID, HomeLayout.CHAN, HomeLayout.BAR -> LowerKind.GRID
}

/** 836: [layout] draws its own lower half on the second screen now (it has one and Settings › Screens leaves it on). */
internal fun lowerHalfOn(layout: HomeLayout): Boolean = lowerPick(layout) != LOWER_PICK_DASH

/** The smallest a key or a game is to the finger (dp): R26 asks 24, a handheld's lower screen deserves more. */
internal const val LOWER_KEY_DP = 44f

/**
 * 836 (pure): the games a strip, list or wall shows - [count] of them in a row round [focus], kept inside 0 until [size]
 * (the first index; the window never runs past either end, and is the whole list when it is shorter than [count]).
 */
internal fun lowerWindowStart(focus: Int, size: Int, count: Int): Int =
    if (size <= count || count <= 0) 0 else (focus - count / 2).coerceIn(0, size - count)

/** 836 (pure): how many items [item] wide fit whole in [room] with [gap] between them (at least 1). */
internal fun lowerFit(room: Float, item: Float, gap: Float): Int =
    if (item <= 0f) 1 else ((room + gap) / (item + gap)).toInt().coerceAtLeast(1)

/** The layout's own second-screen half for the game [c] is on. Fills the second screen. */
@Composable
internal fun LowerHalfScreen(c: StyleCtx, modifier: Modifier = Modifier) {
    val layout = c.state.appearance.homeLayout
    val kind = layout.lowerKind ?: return
    val g = c.game
    // (838: what this layout shows down here - its companion, the 837 scene with the facts, or another layout's companion you picked)
    val pick = lowerPick(layout)
    val look = lowerLookFor(layout, resumed = g != null && g.stableKey in com.shelf.launcher.data.RunningGames.keys)
    Box(modifier.fillMaxSize()) {
        LowerGround(c, layout, look)
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)) {
            LowerHeader(c, look, status = pick != LOWER_PICK_SCENE && lowerPartOn(LowerPart.STATUS))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().weight(1f)) {
                val companion = LowerCompanion.entries.firstOrNull { it.name == pick }
                if (g == null) LowerEmpty(look) else if (companion != null) LowerCompanionBody(c, g, look, companion) else when (kind) {
                    LowerKind.SPLIT -> LowerSplit(c, g, look)
                    LowerKind.BANNER -> LowerBanner(c, g, look)
                    LowerKind.LIST -> LowerList(c, g, look)
                    LowerKind.GRID -> LowerGrid(c, g, look)
                }
            }
        }
        // (844: the layout's frame is open at the top now, where the main screen's picture comes in: it fades in down the sides)
        if (look.frame != null && look.frameW > 0.dp) Box(
            Modifier.fillMaxSize().padding(3.dp).border(look.frameW.coerceAtMost(2.dp), Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color.Transparent, 1f to look.frame), RoundedCornerShape(look.corner.coerceAtMost(18.dp)))
                .semantics { this[QaClip.Decor] = true }
        )
        // The game window is open on the main screen: this one steps back and a tap closes the window (as Twin layouts do, update 507),
        // so a game can't be started under it.
        if (GamePopup.game != null) Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).pointerInput(Unit) {
                detectTapGestures { GamePopup.requestClose?.invoke() }
            }
        )
    }
}

internal fun LowerLook.say(s: String): String = if (caps) s.uppercase() else s
internal fun LowerLook.type(): TextStyle = TextStyle(fontFamily = if (mono) FontFamily.Monospace else null)

/** One line of the half's text, whole: it steps down to a readable size, then slides (rule 11). */
@Composable
internal fun LowerText(text: String, color: Color, size: Float, look: LowerLook, modifier: Modifier = Modifier, lines: Int = 1, bold: Boolean = false,
    /** 940: a name in two lines under a picture in the middle - both lines in the middle. */
    center: Boolean = false, /** 942: how far it may step down before it slides (a list's names stay near one size). */ least: Float = 0.72f) {
    FitText(
        look.say(text), color = color, maxSize = size.sp, minSize = (size * least).coerceAtLeast(9.5f).sp, maxLines = lines, modifier = modifier,
        fontWeight = if (bold) FontWeight.SemiBold else null, style = look.type().let { if (center) it.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center) else it }, slideWhenCut = true, wholeWords = true
    )
}

/**
 * The way to the categories beside this one, by name (L2 / R2), and to the dashboard. (844: the one you are in, "3 / 12" and the clock stand
 * on the main screen - down here is where you can go from there.)
 */
@Composable
private fun LowerHeader(c: StyleCtx, look: LowerLook, status: Boolean = false) {
    Row(Modifier.fillMaxWidth().height(LOWER_KEY_DP.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val before = c.stopAt(-1); val after = c.stopAt(1)
        if (c.stops.size > 1 && before != null && after != null) {
            LowerKey(look, "lh-cat-prev", before.label, Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft, desc = "Previous category") { c.actions.openCategory(-1) }
            LowerKey(look, "lh-cat-next", after.label, Modifier.weight(1f), icon = Icons.AutoMirrored.Filled.KeyboardArrowRight, iconEnd = true, desc = "Next category") { c.actions.openCategory(1) }
        } else Spacer(Modifier.weight(1f))
        // (838: the time and the battery, for who wants them here too)
        if (status) Box(Modifier.width((92f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp), contentAlignment = Alignment.CenterEnd) {
            LowerText(lowerStatusLine(), look.muted, 12f, look)
        }
        // (Layout options > "Open normal second screen", as on the two-screen layouts: the way to the pages and the dock)
        if (Features.twinDashboardAccess.state.value)
            LowerKey(look, "lh-dash", "Dashboard", Modifier.width(132.dp), icon = Icons.Filled.Dashboard) { TwinScreens.dashboard = true }
    }
}

/** 844: the paper under a key, where the layout's window is pale and the lower screen's scene dark. */
private fun Modifier.keyPaper(look: LowerLook): Modifier = if (look.under != null && !look.textKeys) background(look.under) else this

/** A square key with a picture on it (its name is read out). */
@Composable
internal fun LowerIconKey(look: LowerLook, id: String, icon: ImageVector, label: String, on: Boolean = false, onClick: () -> Unit) {
    val lit = SecondPad.active && SecondPad.focused == id
    Box(
        Modifier.size(LOWER_KEY_DP.dp).clip(look.btnShape).keyPaper(look).background(if (lit || on) look.btnOnFill else look.btnFill)
            .then(if (look.btnBorder != null) Modifier.border(1.5.dp, if (lit) look.accent else look.btnBorder, look.btnShape) else Modifier)
            .padTarget(id) { onClick() }.tapOnly { onClick() }
            .semantics { contentDescription = label; role = Role.Button },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = if (lit || on) look.btnOnInk else look.btnInk, modifier = Modifier.size(22.dp)) }
}

/** A key with its word, in the layout's key shape; [primary] is the lit one (Play). */
@Composable
internal fun LowerKey(
    look: LowerLook, id: String, label: String, modifier: Modifier = Modifier, primary: Boolean = false, icon: ImageVector? = null,
    /** 838: a key that is switched on (the side of the case that is up), and what it is read out as when its word is short ("OK"). */
    picked: Boolean = false, desc: String = label, /** 844: the picture after the word (the way on). */ iconEnd: Boolean = false, onClick: () -> Unit
) {
    val lit = SecondPad.active && SecondPad.focused == id
    val on = primary || lit || picked
    Row(
        modifier.height(LOWER_KEY_DP.dp).clip(look.btnShape).keyPaper(look).background(if (on) look.btnOnFill else look.btnFill)
            .then(if (on && look.textKeys) Modifier.background(look.ink.copy(alpha = LOWER_TEXT_LIT)) else Modifier)
            .then(if (look.btnBorder != null && !look.textKeys) Modifier.border(1.5.dp, if (on) look.accent else look.btnBorder, look.btnShape) else Modifier)
            .padTarget(id) { onClick() }.tapOnly { onClick() }
            .semantics { contentDescription = desc; role = Role.Button }
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null && !iconEnd) { Icon(icon, null, tint = if (on) look.btnOnInk else look.btnInk, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
        Box(Modifier.weight(1f, fill = false)) { LowerText(label, if (on) look.btnOnInk else look.btnInk, 15f, look, bold = true) }
        if (icon != null && iconEnd) { Spacer(Modifier.width(6.dp)); Icon(icon, null, tint = if (on) look.btnOnInk else look.btnInk, modifier = Modifier.size(18.dp)) }
    }
}

/** How strongly a words-only look (the Cross menu: no key fills) plates the key or the name that is lit. */
internal const val LOWER_TEXT_LIT = 0.14f

/** 836 (pure): a key's share of a row of keys - by the length of its word, so "Catalogue card" isn't squeezed beside "Play". */
internal fun lowerKeyWeight(label: String): Float = (label.length.coerceIn(4, 16) + 4).toFloat()

/** Play, Details, Achievements and Favorite for [g]: Play on its own line where there is room ([stacked]), else all in one. */
@Composable
internal fun LowerKeys(c: StyleCtx, g: Game, look: LowerLook, stacked: Boolean, modifier: Modifier = Modifier) {
    val fav = g.stableKey in c.state.favorites
    val running = g.stableKey in com.shelf.launcher.data.RunningGames.keys
    @Composable
    fun Star() {
        // (X on a game closes it while it is open in the background - the star is for a game that isn't.)
        if (!running) LowerIconKey(look, "lh-fav", if (fav) Icons.Filled.Star else Icons.Filled.StarBorder,
            if (fav) "Remove from favorites" else "Add to favorites", on = fav) { c.actions.favorite(g) }
    }
    if (stacked) Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LowerKey(look, "lh-play", look.play, Modifier.weight(1f), primary = true) { c.actions.play(g) }
            Star()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LowerKey(look, "lh-details", look.details, Modifier.weight(lowerKeyWeight(look.details))) { c.actions.open() }
            LowerKey(look, "lh-ach", "Achievements", Modifier.weight(lowerKeyWeight("Achievements"))) { c.actions.achievements(g) }
        }
    } else Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LowerKey(look, "lh-play", look.play, Modifier.weight(lowerKeyWeight(look.play) + 2f), primary = true) { c.actions.play(g) }
        LowerKey(look, "lh-details", look.details, Modifier.weight(lowerKeyWeight(look.details))) { c.actions.open() }
        LowerKey(look, "lh-ach", "Achievements", Modifier.weight(lowerKeyWeight("Achievements"))) { c.actions.achievements(g) }
        Star()
    }
}

/** 842 (D619): how long you rest on a game before its companion asks for what it doesn't have yet (ms), as the layouts' own screens wait. */
internal const val LOWER_REST_MS = 300L

/**
 * 842 (D619): what a companion shows of [g] that may have to be fetched - its story ([story]), its achievements ([achievements]).
 * Asked for once you REST on the game: a direction held through forty games asked the servers forty times. A list that is here
 * already isn't asked for again (the achievements window fetches it afresh).
 */
@Composable
internal fun LowerNeeds(c: StyleCtx, g: Game, story: Boolean = false, achievements: Boolean = false) {
    val ctx by rememberUpdatedState(c)
    LaunchedEffect(g.stableKey, story, achievements) {
        if (!story && !achievements) return@LaunchedEffect
        kotlinx.coroutines.delay(LOWER_REST_MS)
        if (story) ctx.actions.needMetadata(g)
        if (achievements && ctx.state.raAchievementDetails[g.stableKey].isNullOrEmpty()) ctx.actions.needAchievements(g)
    }
}

/** 842 (D622, pure): what stands where a list of achievements would be: on its way, not here, or none known ([progress]: earned to all, when known). */
internal fun lowerNoAchievements(progress: Pair<Int, Int>?, loading: Boolean): String = when {
    loading -> "Loading the achievements"
    progress != null -> "The list isn't here yet. Achievements opens it."
    else -> "No achievements are known for this game."
}

/** What is known about [g], most telling first: console and year, time played, when, achievements. */
@Composable
internal fun lowerFacts(c: StyleCtx, g: Game): List<Pair<String, String>> {
    val titles = LocalTitleOptions.current
    val year = c.state.metadata[g.stableKey]?.releaseYear
    val last = c.lastPlayed(g)
    val now = remember(g.stableKey, last) { System.currentTimeMillis() }
    return buildList {
        add("System" to titles.console(g.platform) + (year?.let { " · $it" } ?: ""))
        add("Played" to stylePlaytime(c.playtime(g), played = last != null))
        if (last != null) add("Last time" to lowerAgo(now - last))
        c.progress(g)?.let { (e, t) -> add("Achievements" to "$e of $t") }
    }
}

/** 836 (pure): "Today", "Yesterday", "5 days ago", "3 weeks ago", "4 months ago", "2 years ago" for [ms] since then. */
internal fun lowerAgo(ms: Long): String {
    val days = (ms / 86_400_000L).toInt()
    return when {
        days <= 0 -> "Today"
        days == 1 -> "Yesterday"
        days < 14 -> "$days days ago"
        days < 60 -> "${days / 7} weeks ago"
        days < 730 -> "${days / 30} months ago"
        else -> "${days / 365} years ago"
    }
}

/** The facts one under the other; the ones that have no room are left out whole (never half a line). */
@Composable
internal fun LowerFacts(c: StyleCtx, g: Game, look: LowerLook, modifier: Modifier = Modifier) {
    val facts = lowerFacts(c, g)
    val labelW = (98f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    val progress = c.progress(g)
    LowerWholeRows(modifier) {
        for ((k, v) in facts) Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(labelW).padding(end = 8.dp)) { LowerText(k, look.muted, 12f, look) }
            Box(Modifier.weight(1f)) { LowerText(v, look.ink, 14f, look) }
        }
        // (how far along the achievements are, where there is room for the bar)
        if (progress != null) Box(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp).height(6.dp).clip(RoundedCornerShape(50)).background(look.muted.copy(alpha = 0.28f))) {
            Box(Modifier.fillMaxWidth(progress.first.toFloat() / progress.second.coerceAtLeast(1)).fillMaxHeight().background(look.accent))
        }
    }
}

/** A column that places only the children that fit whole in its height, in order. */
@Composable
internal fun LowerWholeRows(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        var y = 0
        val placed = ArrayList<androidx.compose.ui.layout.Placeable>()
        for (m in measurables) {
            val room = if (constraints.hasBoundedHeight) constraints.maxHeight - y else Int.MAX_VALUE
            if (room <= 0) break
            val p = m.measure(loose.copy(maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight else loose.maxHeight))
            if (p.height > room) break
            placed += p; y += p.height
        }
        val w = if (constraints.hasBoundedWidth) constraints.maxWidth else (placed.maxOfOrNull { it.width } ?: 0)
        // (844: as tall as its rows where it may be - what stands under it starts there)
        layout(w, y.coerceAtLeast(constraints.minHeight)) {
            var top = 0
            for (p in placed) { p.placeRelative(0, top); top += p.height }
        }
    }
}

/** The game's picture ([wide]: its wide art), in the layout's frame; with none, its name on a plate (835's "no picture" look). A tap opens its window. */
@Composable
internal fun LowerArt(
    c: StyleCtx, g: Game, look: LowerLook, wide: Boolean, modifier: Modifier = Modifier, crop: Boolean = wide,
    align: Alignment = Alignment.Center, round: Boolean = false, staged: Boolean = false
) {
    val url = if (wide) c.wide(g) else c.cover(g) ?: c.wide(g)
    val shape = if (round) CircleShape else RoundedCornerShape(look.mediaCorner.coerceAtMost(16.dp))
    // (843, D631: a white name on a see-through grey tile was 2 : 1 on the pale layouts - there a plain pale tile with the layout's own ink)
    val pale = look.ink.luminance() < 0.5f
    val plate = lerp(look.base, look.ink, 0.14f)
    Box(
        modifier.clip(shape)
            .then(if (url == null && pale) Modifier.background(plate) else if (url == null || crop) Modifier.background(Color.Black.copy(alpha = 0.28f)) else Modifier)
            // (on a stage the scene is the picture's frame: the set's bezel, the card's rim)
            .then(if (!staged && (url == null || crop) && look.mediaFrame != null && look.mediaFrameW > 0.dp) Modifier.border(look.mediaFrameW.coerceAtMost(3.dp), look.mediaFrame, shape) else Modifier)
            .padTarget("lh-art") { c.actions.open() }.tapOnly { c.actions.open() }
            .semantics { contentDescription = "${gameDisplayName(g.name)}: details"; role = Role.Button },
        contentAlignment = Alignment.Center
    ) {
        if (url == null) { if (pale) StyleNamePlate(gameDisplayName(g.name), color = look.ink, lane = null) else StyleNamePlate(gameDisplayName(g.name), lane = null) }
        else SlotImage(url, null, Modifier.fillMaxSize(), contentScale = if (crop) ContentScale.Crop else ContentScale.Fit, alignment = align)
    }
}

/** 837 (pure): "3 / 12" - the game you're on of the category's. */
internal fun lowerPlace(focus: Int, size: Int): String = "${(focus + 1).coerceIn(1, size.coerceAtLeast(1))} / $size"

/**
 * 837: the picture on its layout's stage ([lowerStage]: the TV room's set, the crate's sleeve ...) - the stage is drawn round the
 * place it gives the picture; [onPicture] (a banner's name) stands on the picture. A layout without a stage, and a game without
 * a picture on a disc's stage (its name can't be read on a disc), show the picture as 836 did ([wide], [crop]).
 */
@Composable
internal fun LowerStaged(
    c: StyleCtx, g: Game, look: LowerLook, wide: Boolean, modifier: Modifier = Modifier, crop: Boolean = wide,
    onPicture: (@Composable BoxScope.() -> Unit)? = null
) {
    val stage = lowerStage(c.state.appearance.homeLayout)?.takeUnless { it.round && (c.cover(g) ?: c.wide(g)) == null }
    if (stage == null) {
        Box(modifier) { LowerArt(c, g, look, wide, Modifier.fillMaxSize(), crop); onPicture?.invoke(this) }
        return
    }
    val dp = LocalDensity.current.density
    Box(modifier.drawWithContent {
        val r = stage.slot(size, dp)
        stage.behind?.invoke(this, r, look); drawContent(); stage.over?.invoke(this, r, look)
    }) {
        Layout(
            content = { Box { LowerArt(c, g, look, stage.wide, Modifier.fillMaxSize(), stage.crop, stage.align, stage.round, staged = true); onPicture?.invoke(this) } },
            modifier = Modifier.fillMaxSize()
        ) { measurables, constraints ->
            val w = constraints.maxWidth; val h = constraints.maxHeight
            val r = stage.slot(Size(w.toFloat(), h.toFloat()), dp)
            val p = measurables[0].measure(Constraints.fixed(r.width.toInt().coerceAtLeast(1), r.height.toInt().coerceAtLeast(1)))
            layout(w, h) { p.place(r.left.toInt(), r.top.toInt()) }
        }
        // (a word printed on the scene: the magazine's flag, the terminal's window title - decoration, not a control)
        stage.tag?.let { t ->
            Box(Modifier.align(t.at).padding(6.dp).background(t.fill(look), RoundedCornerShape(2.dp)).padding(horizontal = 6.dp, vertical = 2.dp).semantics { this[QaClip.Decor] = true }) {
                Text(t.text, color = t.ink(look), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = if (look.mono) FontFamily.Monospace else null, softWrap = false)
            }
        }
    }
}

/** SPLIT: the cover upright on the left; the name, the facts and the keys beside it; the games beside it along the bottom. */
@Composable
private fun LowerSplit(c: StyleCtx, g: Game, look: LowerLook) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val roomH = maxHeight
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            LowerStaged(c, g, look, wide = false, modifier = Modifier.weight(0.4f).fillMaxHeight())
            Spacer(Modifier.width(12.dp))
            BoxWithConstraints(Modifier.weight(0.6f).fillMaxHeight()) {
                // (Play on its own line wherever the column is tall enough for two lines of keys under the name - on a low screen
                // at the largest text one line squeezed "Catalogue card" beside "Achievements"; the facts take what is left)
                val roomy = maxHeight >= 150.dp
                Column(Modifier.fillMaxSize()) {
                    LowerText(gameDisplayName(g.name), look.ink, 21f, look, lines = 2, bold = true)
                    Spacer(Modifier.height(4.dp))
                    LowerFacts(c, g, look, Modifier.fillMaxWidth().weight(1f))
                    Spacer(Modifier.height(6.dp))
                    LowerKeys(c, g, look, stacked = roomy, modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LowerStrip(c, look, wide = false, modifier = Modifier.fillMaxWidth().height(lowerStripHeight(roomH.value).dp))
    }
}

/** BANNER: the wide picture with the name on it, the keys in a row, the games beside it as wide thumbnails. */
@Composable
private fun LowerBanner(c: StyleCtx, g: Game, look: LowerLook) {
    Column(Modifier.fillMaxSize()) {
        LowerStaged(c, g, look, wide = true, modifier = Modifier.fillMaxWidth().weight(1f)) {
            // (the name stands on the picture: white on a shade, whatever the layout's own inks are)
            Column(
                Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))))
                    .padding(start = 12.dp, end = 12.dp, top = 22.dp, bottom = 8.dp)
            ) {
                LowerText(gameDisplayName(g.name), Color.White, 21f, look, bold = true)
                LowerText(lowerFacts(c, g).joinToString("  ·  ") { it.second }, Color.White.copy(alpha = 0.86f), 13f, look)
            }
        }
        Spacer(Modifier.height(8.dp))
        LowerKeys(c, g, look, stacked = false, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        LowerStrip(c, look, wide = true, modifier = Modifier.fillMaxWidth().height(LOWER_STRIP_DP.dp))
    }
}

/** 836 (pure, dp): the strip of games under a cover - [LOWER_STRIP_DP], a third taller where the half is [roomH] high or more. */
internal fun lowerStripHeight(roomH: Float): Float = if (roomH >= 380f) LOWER_STRIP_DP * 4f / 3f else LOWER_STRIP_DP

/** The height of the strip of games along the bottom (dp). */
internal const val LOWER_STRIP_DP = 78f

/**
 * The games beside the one you're on: as many as fit whole, the one you're on lit. A tap goes to a game (on the lit one: its
 * window); a sideways drag steps through them, one game for every game's width.
 */
@Composable
internal fun LowerStrip(c: StyleCtx, look: LowerLook, wide: Boolean, modifier: Modifier = Modifier) {
    val focus by rememberUpdatedState(c.focus)
    val size by rememberUpdatedState(c.games.size)
    val select by rememberUpdatedState(c.actions.select)
    BoxWithConstraints(modifier) {
        val gap = 6.dp
        val itemW = maxHeight * (if (wide) 1.6f else 0.72f)
        val n = lowerFit(maxWidth.value, itemW.value, gap.value)
        val start = lowerWindowStart(c.focus, c.games.size, n)
        val stepPx = with(LocalDensity.current) { (itemW + gap).toPx() }
        Row(
            Modifier.fillMaxSize().pointerInput(stepPx) {
                var acc = 0f
                detectHorizontalDragGestures(onDragStart = { acc = 0f }) { change, dx ->
                    change.consume(); acc += dx
                    while (acc <= -stepPx) { acc += stepPx; if (focus < size - 1) select(focus + 1) }
                    while (acc >= stepPx) { acc -= stepPx; if (focus > 0) select(focus - 1) }
                }
            },
            horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally)
        ) {
            for (i in start until minOf(start + n, c.games.size)) LowerTile(c, look, i, wide, Modifier.width(itemW).fillMaxHeight())
        }
    }
}

/** One game of a strip or wall: its picture (its name on a plate without one), an accent edge on the one you're on. */
@Composable
internal fun LowerTile(c: StyleCtx, look: LowerLook, i: Int, wide: Boolean, modifier: Modifier, id: String = "lh-g-$i") {
    val game = c.games[i]
    val on = i == c.focus
    val url = if (wide) c.wide(game) else c.cover(game) ?: c.wide(game)
    val shape = RoundedCornerShape(look.mediaCorner.coerceAtMost(8.dp))
    val name = gameDisplayName(game.name)
    Box(
        modifier.clip(shape).background(Color.Black.copy(alpha = 0.3f))
            .then(if (on) Modifier.border(2.5.dp, look.accent, shape) else Modifier)
            .padTarget(id) { if (on) c.actions.open() else c.actions.select(i) }
            .tapOnly { if (on) c.actions.open() else c.actions.select(i) }
            .semantics { contentDescription = name; role = Role.Button },
        contentAlignment = Alignment.Center
    ) {
        if (url == null) StyleNamePlate(name, lane = null)
        else SlotImage(url, null, Modifier.fillMaxSize().alpha(if (on) 1f else 0.78f), contentScale = ContentScale.Crop)
    }
}

/** LIST: the games as a list of names in the layout's type; the picture, the facts and the keys of the one you're on beside it. */
@Composable
private fun LowerList(c: StyleCtx, g: Game, look: LowerLook) {
    Row(Modifier.fillMaxSize()) {
        LowerNames(c, look, Modifier.weight(0.5f).fillMaxHeight())
        Spacer(Modifier.width(12.dp))
        BoxWithConstraints(Modifier.weight(0.5f).fillMaxHeight()) {
            // (the facts' room: all four and the bar on a tall half, two on a middling one, none on a low one - the picture keeps the rest)
            val factsH = (if (maxHeight >= 370.dp) 104f else if (maxHeight >= 300.dp) 48f else 0f) * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)
            Column(Modifier.fillMaxSize()) {
                LowerStaged(c, g, look, wide = false, modifier = Modifier.fillMaxWidth().weight(1f))
                Spacer(Modifier.height(6.dp))
                if (factsH > 0f) LowerFacts(c, g, look, Modifier.fillMaxWidth().height(factsH.dp))
                Spacer(Modifier.height(6.dp))
                LowerKeys(c, g, look, stacked = true, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** The height of one name in the list (dp at the default text size). */
internal const val LOWER_ROW_DP = 38f

/** The list of names: as many rows as fit whole round the one you're on; a tap goes to a game, an up / down drag steps through. */
@Composable
private fun LowerNames(c: StyleCtx, look: LowerLook, modifier: Modifier) {
    val focus by rememberUpdatedState(c.focus)
    val size by rememberUpdatedState(c.games.size)
    val select by rememberUpdatedState(c.actions.select)
    BoxWithConstraints(modifier) {
        val rowH = (LOWER_ROW_DP * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
        val n = lowerFit(maxHeight.value, rowH.value, 0f)
        val start = lowerWindowStart(c.focus, c.games.size, n)
        val stepPx = with(LocalDensity.current) { rowH.toPx() }
        Column(
            Modifier.fillMaxSize().pointerInput(stepPx) {
                var acc = 0f
                detectVerticalDragGestures(onDragStart = { acc = 0f }) { change, dy ->
                    change.consume(); acc += dy
                    while (acc <= -stepPx) { acc += stepPx; if (focus < size - 1) select(focus + 1) }
                    while (acc >= stepPx) { acc -= stepPx; if (focus > 0) select(focus - 1) }
                }
            }
        ) {
            for (i in start until minOf(start + n, c.games.size)) {
                val on = i == c.focus
                val name = gameDisplayName(c.games[i].name)
                Row(
                    Modifier.fillMaxWidth().height(rowH).clip(look.btnShape)
                        .then(if (on) Modifier.background(look.btnOnFill) else Modifier)
                        .then(if (on && look.textKeys) Modifier.background(look.ink.copy(alpha = LOWER_TEXT_LIT)) else Modifier)
                        .padTarget("lh-g-$i") { if (on) c.actions.open() else c.actions.select(i) }
                        .tapOnly { if (on) c.actions.open() else c.actions.select(i) }
                        .semantics { contentDescription = name; role = Role.Button }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (look.mono) {
                        Box(Modifier.width(34.dp)) { LowerText("%02d".format(i + 1), if (on) look.btnOnInk else look.muted, 12f, look) }
                    }
                    Box(Modifier.weight(1f)) { LowerText(name, if (on) look.btnOnInk else look.ink, 15f, look, bold = on, least = 0.86f) }
                }
            }
        }
    }
}

/** GRID: a wall of covers, a page of it at a time (the page the game you're on is on); that game's name and keys along the bottom. */
@Composable
private fun LowerGrid(c: StyleCtx, g: Game, look: LowerLook) {
    val focus by rememberUpdatedState(c.focus)
    val size by rememberUpdatedState(c.games.size)
    val select by rememberUpdatedState(c.actions.select)
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val gap = 6.dp
            val (cols, rows) = lowerWall(maxWidth.value, maxHeight.value, gap.value, c.games.size)
            val cellW = (maxWidth - gap * (cols - 1)) / cols
            val cellH = cellW / LOWER_COVER
            // (a very low screen: one row of covers as tall as it allows)
            val h = if (cellH > maxHeight) maxHeight else cellH
            val per = cols * rows
            val start = (c.focus / per) * per
            val pagePx = with(LocalDensity.current) { 64.dp.toPx() }
            val layout = c.state.appearance.homeLayout
            val shown = minOf(per, c.games.size - start)
            Column(
                // (837: what this layout's wall stands on - the grid's marks, the channels' tiles, the icon bar - behind the covers)
                Modifier.fillMaxSize().drawBehind { lowerWallDress(layout, look, lowerWallCells(this.size.height, cols, shown, cellW.toPx(), h.toPx(), gap.toPx()), cols, gap.toPx()) }.pointerInput(per, pagePx) {
                    var acc = 0f
                    detectVerticalDragGestures(onDragStart = { acc = 0f }) { change, dy ->
                        change.consume(); acc += dy
                        // (a pull of a finger's width turns the page: the same place on the next / the page before)
                        if (acc <= -pagePx) { acc = 0f; if (focus / per < (size - 1) / per) select(minOf(focus + per, size - 1)) }
                        if (acc >= pagePx) { acc = 0f; if (focus >= per) select(focus - per) }
                    }
                },
                verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically)
            ) {
                for (r in 0 until rows) {
                    val from = start + r * cols
                    if (from >= c.games.size) break
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                        for (i in from until minOf(from + cols, c.games.size)) LowerTile(c, look, i, wide = false, modifier = Modifier.width(cellW).height(h))
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LowerText(gameDisplayName(g.name), look.ink, 18f, look, bold = true)
        Spacer(Modifier.height(6.dp))
        LowerKeys(c, g, look, stacked = false, modifier = Modifier.fillMaxWidth())
    }
}

/** A cover's width over its height. */
internal const val LOWER_COVER = 0.72f

/**
 * 836 (pure, dp): the wall of covers in a room [roomW] x [roomH] - columns and rows of the biggest covers (110 dp wide down to
 * 56) that show all [size] games on one page; a category too big for that gets covers about 74 dp wide, a page at a time.
 */
internal fun lowerWall(roomW: Float, roomH: Float, gap: Float, size: Int): Pair<Int, Int> {
    fun rowsFor(cols: Int): Int = lowerFit(roomH, ((roomW - gap * (cols - 1)) / cols) / LOWER_COVER, gap)
    for (cols in lowerFit(roomW, 110f, gap)..lowerFit(roomW, 56f, gap)) if (cols * rowsFor(cols) >= size) return cols to rowsFor(cols)
    val cols = lowerFit(roomW, 74f, gap)
    return cols to rowsFor(cols)
}

/** A category with no games in it. */
@Composable
private fun LowerEmpty(look: LowerLook) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LowerText("No games here yet", look.muted, 16f, look) }
}

/** The room a key needs (dp), for the tests. */
internal val LOWER_KEY: Dp = LOWER_KEY_DP.dp
