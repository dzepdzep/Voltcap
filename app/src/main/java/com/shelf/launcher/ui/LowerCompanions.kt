package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.NowPlaying
import com.shelf.launcher.data.SaveCapsules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * 838 (owner, 31 Dec 2026: "One launcher, two screens - not two launchers ... design meaningful lower-screen experiences
 * for ALL existing layouts, not just differently decorated versions of shared templates ... real data and functional
 * controls"): the lower screen's COMPANIONS.
 *
 * 836 gave every layout a lower half in its own look (LowerHalf.kt) and 837 a scene for it (LowerScenes.kt) - but every half
 * said the same four things: the picture, the facts, Play / Details / Achievements and the games beside it, which the upper
 * screen shows already. A companion is what that layout's lower screen is FOR: the TV room's remote, the shelf's case with
 * its back cover and manual, the arcade's deck with the high scores, the memory card's saves, the magazine's pages ...
 * Sixteen of them ([LowerCompanion]); each layout has its own ([companion]), all drawn in the layout's [LowerLook] with
 * the keys, text and rows of LowerHalf.kt - so any companion can stand in any layout (Custom companion, Settings > Screens).
 *
 * - Real data only: play time and last played (the high scores, the history, the quests), RetroAchievements / Steam
 *   achievements (quests, cards), the scraped description and credits (back cover, magazine), the manual on the device,
 *   the saves the Save vault knows (SaveCapsules), the song that is playing. Where there is none, the companion says so.
 * - Every key does something the app already does (StyleActions) - nothing is a picture of a key.
 * - Touch and controller as in the halves: tapOnly + padTarget (SecondPad), keys >= 44 dp, rows 38 dp.
 * - Rule 11: nothing is cut - one-line text steps down then slides (LowerText), long text scrolls (LowerRead), lists show
 *   the rows that fit whole (LowerWholeRows). Rule 14: no entrance, fade or slide anywhere here; a category change swaps
 *   the content in place. No clocks: the time comes from the system's minute tick (rememberMinuteNow).
 * - What the three modes mean, and your pick per layout: [lowerPickFor].
 */

/** What a layout's lower screen is for. */
internal enum class LowerCompanion(val label: String, val blurb: String) {
    REMOTE("Remote control", "The arrows step through games and channels, OK starts the game."),
    CASE("Case and manual", "The case opened: what is inside it, the back cover with the description, the manual."),
    DRIVE("Media drive", "The game as media: its file, its size, its options and its saves."),
    DECK("Arcade deck", "High scores by time played, a stick to step through the games, the coin key."),
    VAULT("Save vault", "This game's real saves and where they stand with the cloud."),
    PAGES("Magazine pages", "The pictures, the review and the contents: turn the pages."),
    MEDIA("Media controls", "The music that is playing: play, pause, skip."),
    HISTORY("Play history", "Where your time went: the games you played most, and all of it together."),
    WIDGETS("Live widgets", "Go on with your last game, the music, the next achievement, notifications: tiles that do things."),
    QUESTS("Quest log", "Quests made of your play time and the achievements still to earn."),
    BINDER("Card binder", "The game's achievements as cards in pockets."),
    CONSOLE("Command line", "Commands for the game: run, info, saves, options, find, sort."),
    SYSTEM("System menu", "Profile, notifications, search, sort, statistics, saves and Settings."),
    GALLERY("Art gallery", "The game in pictures: its screenshots, wide art, backdrop and logo."),
    INDEX("A to Z index", "Jump straight to a letter."),
    DICE("Pick for me", "Voltcap picks four others: any game, one you never played, a favorite, the one longest ago."),
    // 840: seven more, for layouts that shared one
    SHEET("Fact sheet", "A picture of the game, who made it, when, what the critics gave it and how far you are in its story."),
    CATALOGUE("Collections", "Your categories as a list: a tap opens one. What is in the one that is open, search and sort."),
    CHARTS("Top charts", "Three charts of the category: most played, played lately, favorites."),
    SLEEVE("Sleeve notes", "The notes on the sleeve, and the track list beside them: the achievements."),
    QUEUE("Up next", "What to continue, and the games here you have not played yet."),
    STATUS("System status", "Battery, storage, account, cloud saves, notifications, music: the handheld's readouts."),
    TROPHIES("Trophy shelf", "The games here by how far their achievements are, and the next one to earn.")
}

/** 838: the companion [this] layout's lower screen has (null: a two-screen layout or Layout Studio - they have their own lower screen). */
internal val HomeLayout.companion: LowerCompanion? get() = when (this) {
    HomeLayout.TWIN_DESK, HomeLayout.TWIN_ICONS, HomeLayout.TWIN_SHOWCASE, HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON, HomeLayout.CUSTOM -> null
    HomeLayout.TV, HomeLayout.CHAN -> LowerCompanion.REMOTE
    HomeLayout.SHELF, HomeLayout.STACKS, HomeLayout.CASEFLOW, HomeLayout.BOX -> LowerCompanion.CASE
    HomeLayout.COVERDETAILS, HomeLayout.SPOT, HomeLayout.HERO -> LowerCompanion.SHEET
    HomeLayout.STORAGE, HomeLayout.CONSOLES, HomeLayout.LIBRARY, HomeLayout.SIDE -> LowerCompanion.CATALOGUE
    HomeLayout.SHOP, HomeLayout.NIGHT -> LowerCompanion.CHARTS
    HomeLayout.CRATE -> LowerCompanion.SLEEVE
    HomeLayout.RESUME, HomeLayout.HERO_TILES -> LowerCompanion.QUEUE
    HomeLayout.CIRCUIT, HomeLayout.PANELS -> LowerCompanion.STATUS
    HomeLayout.ARCTIC -> LowerCompanion.TROPHIES
    HomeLayout.DISCS -> LowerCompanion.DRIVE
    HomeLayout.ARCADE -> LowerCompanion.DECK
    HomeLayout.MEMCARD, HomeLayout.FILESELECT -> LowerCompanion.VAULT
    HomeLayout.MAGAZINE -> LowerCompanion.PAGES
    HomeLayout.CINEMA -> LowerCompanion.MEDIA
    HomeLayout.TIMELINE -> LowerCompanion.HISTORY
    HomeLayout.LIVE, HomeLayout.TILES, HomeLayout.DASH -> LowerCompanion.WIDGETS
    HomeLayout.POCKET -> LowerCompanion.QUESTS
    HomeLayout.CARDS -> LowerCompanion.BINDER
    HomeLayout.TERMINAL, HomeLayout.GREENCORE -> LowerCompanion.CONSOLE
    HomeLayout.HUB, HomeLayout.BLADES, HomeLayout.CROSS, HomeLayout.BAR -> LowerCompanion.SYSTEM
    HomeLayout.CAMERA, HomeLayout.ARTLIB, HomeLayout.AIRY -> LowerCompanion.GALLERY
    HomeLayout.CLASSIC, HomeLayout.GRID -> LowerCompanion.INDEX
    HomeLayout.ORBIT, HomeLayout.CUBE, HomeLayout.BUBBLES -> LowerCompanion.DICE
}

/** A pick that is no companion: the general dashboard, or the 837 half (the scene, the facts, the games beside it). */
internal const val LOWER_PICK_DASH = "DASH"
internal const val LOWER_PICK_SCENE = "SCENE"

/**
 * 838 (pure): what [layout]'s lower screen shows - a [LowerCompanion]'s name, [LOWER_PICK_SCENE] or [LOWER_PICK_DASH].
 * Universal dashboard: always the dashboard. Adaptive: the layout's own companion. Custom: your pick for this layout
 * ([picks], by the layout's name) where it is one that exists, else as Adaptive. A layout with a lower screen of its own
 * (Twin, Pocket two-screen, Layout Studio) is never touched: it reads as the dashboard here, as before 836.
 */
internal fun lowerPickFor(layout: HomeLayout, mode: Features.SecondMode, picks: Map<String, String>): String {
    if (layout.lowerKind == null || mode == Features.SecondMode.DASHBOARD) return LOWER_PICK_DASH
    val own = layout.companion?.name ?: LOWER_PICK_SCENE
    if (mode != Features.SecondMode.CUSTOM) return own
    val mine = picks[layout.name] ?: return own
    return if (mine == LOWER_PICK_DASH || mine == LOWER_PICK_SCENE || LowerCompanion.entries.any { it.name == mine }) mine else own
}

/** What [layout]'s lower screen shows now (reads the settings; see [lowerPickFor]). */
internal fun lowerPick(layout: HomeLayout): String =
    lowerPickFor(layout, Features.secondMode, Features.secondPicks(Features.secondPerLayout.state.value))

/** 838: what a companion shows beside its own job - yours to switch (Settings > Screens > "On the lower screen"). */
internal enum class LowerPart(val label: String, val blurb: String, val default: Boolean) {
    STATUS("Clock and battery", "In the lower screen's top line too. The main screen has them already.", false),
    MUSIC("Music strip", "The song that is playing with its keys, under the companion.", true),
    GAMES("Games beside it", "A strip of the games next to the one you're on, to tap or flick.", false)
}

internal fun lowerPartOn(p: LowerPart): Boolean = Features.secondPartOn(p.name, p.default, Features.secondParts.state.value)

/** "14:05 · 82%" for the lower screen's top line; it changes with the system's minute tick and the battery, never by a clock of ours. */
@Composable
internal fun lowerStatusLine(): String {
    val now = rememberMinuteNow()
    val battery = rememberBatteryInfo()
    val context = LocalContext.current
    val time = remember(now) { runCatching { android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(now)) }.getOrDefault("") }
    return listOf(time, "${battery.percent}%").filter { it.isNotBlank() }.joinToString(" · ")
}

/** The companion [comp] for the game [g], with the parts you left on under it. Fills the room under the lower screen's top line. */
@Composable
internal fun LowerCompanionBody(c: StyleCtx, g: Game, look: LowerLook, comp: LowerCompanion) {
    // (a companion that is the music already has no strip of it)
    val music = c.state.nowPlaying?.takeIf { comp != LowerCompanion.MEDIA && comp != LowerCompanion.WIDGETS && lowerPartOn(LowerPart.MUSIC) }
    val strip = lowerPartOn(LowerPart.GAMES)
    Column(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val tall = maxHeight >= 340.dp
            when (comp) {
                LowerCompanion.REMOTE -> CRemote(c, g, look)
                LowerCompanion.CASE -> CCase(c, g, look, tall)
                LowerCompanion.DRIVE -> CDrive(c, g, look, tall)
                LowerCompanion.DECK -> CDeck(c, g, look)
                LowerCompanion.VAULT -> CVault(c, g, look, tall)
                LowerCompanion.PAGES -> CPages(c, g, look, tall)
                LowerCompanion.MEDIA -> CMedia(c, g, look, tall)
                LowerCompanion.HISTORY -> CHistory(c, g, look, tall)
                LowerCompanion.WIDGETS -> CWidgets(c, g, look)
                LowerCompanion.QUESTS -> CQuests(c, g, look, tall)
                LowerCompanion.BINDER -> CBinder(c, g, look, tall)
                LowerCompanion.CONSOLE -> CConsole(c, g, look)
                LowerCompanion.SYSTEM -> CSystem(c, g, look)
                LowerCompanion.GALLERY -> CGallery(c, g, look, tall)
                LowerCompanion.INDEX -> CIndex(c, g, look, tall)
                LowerCompanion.DICE -> CDice(c, g, look, tall)
                LowerCompanion.SHEET -> CSheet(c, g, look, tall)
                LowerCompanion.CATALOGUE -> CCatalogue(c, g, look, tall)
                LowerCompanion.CHARTS -> CCharts(c, g, look, tall)
                LowerCompanion.SLEEVE -> CSleeve(c, g, look, tall)
                LowerCompanion.QUEUE -> CQueue(c, g, look, tall)
                LowerCompanion.STATUS -> CStatus(c, g, look, tall)
                LowerCompanion.TROPHIES -> CTrophies(c, g, look, tall)
            }
        }
        if (music != null) { Spacer(Modifier.height(6.dp)); LowerMusicBar(c, music, look) }
        if (strip) {
            Spacer(Modifier.height(6.dp))
            LowerStrip(c, look, wide = c.state.appearance.homeLayout.lowerKind == LowerKind.BANNER, modifier = Modifier.fillMaxWidth().height(LOWER_STRIP_DP.dp))
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// The pieces the companions are made of
// ---------------------------------------------------------------------------------------------------------------------

/** A plate in the layout's own ink: the remote's body, a list's ground, a tile. */
internal fun Modifier.cPlate(look: LowerLook, corner: Dp = 12.dp): Modifier {
    val shape = RoundedCornerShape(look.corner.coerceIn(0.dp, corner))
    return clip(shape).background(if (look.pale) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.32f)).border(1.dp, look.ink.copy(alpha = 0.14f), shape)
}

@Composable
internal fun CName(g: Game, look: LowerLook, lines: Int = 2, size: Float = 20f, modifier: Modifier = Modifier) =
    LowerText(gameDisplayName(g.name), look.ink, size, look, modifier, lines = lines, bold = true)

@Composable
internal fun CCaption(text: String, look: LowerLook, modifier: Modifier = Modifier) = LowerText(text, look.muted, 11.5f, look, modifier)

/** "Label   value", one line. */
@Composable
internal fun CFact(label: String, value: String, look: LowerLook) {
    val labelW = (106f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.width(labelW).padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            lowerFactIcon(label)?.let { Icon(it, null, tint = look.accent.copy(alpha = 0.85f), modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp)) }
            Box(Modifier.weight(1f)) { LowerText(label, look.muted, 12f, look) }
        }
        Box(Modifier.weight(1f)) { LowerText(value, look.ink, 14f, look) }
    }
}

/** A row of a list that is a key: lit while the controller is on it, tinted while it is the one [on]. [content] gets its ink. */
/** (843, D629: on a lit row only the title changed its colour - Pocket Quest's gold points stood on the gold key, 1.4 : 1. Everything on it takes the key's own ink.) */
internal fun LowerLook.onLit(): LowerLook = LowerLook(
    base, panel, frame, frameW, corner, mediaCorner, mediaFrame, mediaFrameW, ink = litInk, muted = litInk, accent = litInk,
    btnFill, btnInk, btnOnFill, btnOnInk, btnBorder, btnShape, textKeys, details, play, mono, caps, stripes, litInk, under, pale, shades, tone
)

@Composable
internal fun CRow(
    look: LowerLook, id: String, desc: String, on: Boolean = false, rowHeight: Dp = LocalLowerRow.current, onClick: () -> Unit,
    content: @Composable RowScope.(Color, LowerLook) -> Unit
) {
    val lit = SecondPad.active && SecondPad.focused == id
    val shape = RoundedCornerShape(6.dp)
    Row(
        Modifier.fillMaxWidth().height(rowHeight).clip(shape)
            .then(if (lit) Modifier.background(look.btnOnFill) else if (on) Modifier.background(look.accent.copy(alpha = 0.22f)) else Modifier)
            .padTarget(id) { onClick() }.tapOnly { onClick() }
            .semantics { contentDescription = desc; role = Role.Button }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) { content(if (lit) look.litInk else look.ink, if (lit) look.onLit() else look) }
}

/**
 * [count] rows of keys [rowHeight] high, the ones that fit whole in the room, from the first. (A key that has no room is not
 * made at all - a row that is only left unplaced would still be there for a screen reader and the controller.)
 */
@Composable
internal fun CList(count: Int, rowHeight: Dp, modifier: Modifier = Modifier, /** 844: a few rows in a high room stand further apart, up to this. */ upTo: Dp = rowHeight,
    /** 848: what stands under the rows where they leave room for it ([LOWER_REST_DP]). */ rest: (@Composable (Modifier) -> Unit)? = null, row: @Composable (Int) -> Unit) {
    BoxWithConstraints(modifier) {
        val n = if (maxHeight < rowHeight) 0 else lowerFit(maxHeight.value, rowHeight.value, 0f).coerceAtMost(count)
        // (848: rows that can't have covers under them may stand further apart still)
        val covers = rest != null && n == count && maxHeight - upTo * n >= LOWER_REST_DP.dp + 8.dp
        val most = if (covers || upTo <= rowHeight || maxWidth < 280.dp) maxOf(rowHeight, upTo) else upTo * 1.3f // (not in a narrow list: the picture takes the name's room)
        val high = if (n == 0) rowHeight else (maxHeight / n).coerceIn(rowHeight, most)
        val left = maxHeight - high * n
        androidx.compose.runtime.CompositionLocalProvider(LocalLowerRow provides high) {
            Column(Modifier.fillMaxWidth()) {
                for (i in 0 until n) row(i)
                if (rest != null && covers) { Spacer(Modifier.height(8.dp)); rest(Modifier.fillMaxWidth().height(left - 8.dp)) }
            }
        }
    }
}

/** 844: how high the rows of the list you are in are ([CList]). */
internal val LocalLowerRow = androidx.compose.runtime.compositionLocalOf { LOWER_ROW_DP.dp }
internal val LOWER_ROW_HIGH = 52.dp

/** 942 (D1023): how a game's name stands in a list row [row] dp high: its lines and how far it may step down. One size for every name of a list. Pure. */
internal fun lowerRowName(row: Float, fontScale: Float): Pair<Int, Float> = if (row >= 39.5f * fontScale.coerceAtLeast(1f)) 2 to 1f else 1 to 0.86f

/** A game's name in a list row ([lowerRowName]): a long one on two lines where the row has them, beside the others' size - it stood there half as small. */
@Composable
internal fun LowerRowName(g: Game, ink: Color, look: LowerLook) {
    val (lines, least) = lowerRowName(LocalLowerRow.current.value, LocalDensity.current.fontScale)
    FitText(
        look.say(gameDisplayName(g.name)), color = ink, maxSize = 14.sp, minSize = (14f * least).sp, maxLines = lines, extraLine = false,
        style = look.type(), slideWhenCut = true, wholeWords = true
    )
}

/** One key of a row of keys. */
internal class CKey(val id: String, val label: String, val primary: Boolean = false, val picked: Boolean = false, val desc: String = label, val run: () -> Unit)

internal fun cPlay(c: StyleCtx, g: Game, look: LowerLook) = CKey("lh-play", look.play, primary = true) { c.actions.play(g) }
internal fun cDetails(c: StyleCtx, look: LowerLook) = CKey("lh-details", look.details) { c.actions.open() }
internal fun cAchievements(c: StyleCtx, g: Game) = CKey("lh-ach", "Achievements") { c.actions.achievements(g) }

@Composable
internal fun CKeys(look: LowerLook, keys: List<CKey>, modifier: Modifier = Modifier.fillMaxWidth(), star: (@Composable () -> Unit)? = null) {
    BoxWithConstraints(modifier) {
        val weights = keys.map { lowerKeyWeight(it.label) + if (it.primary) 2f else 0f }
        // (844: a picture on every key of the row where they fit beside the words; the terminal has words only)
        val icons = !(look.textKeys && look.mono) && lowerKeysTakeIcons(keys.map { it.label }, weights, maxWidth.value - 6f * (keys.size - 1) - (if (star != null) LOWER_KEY_DP + 6f else 0f), LocalDensity.current.fontScale)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((i, k) in keys.withIndex()) LowerKey(
                look, k.id, k.label, Modifier.weight(weights[i]),
                primary = k.primary, picked = k.picked, desc = k.desc, icon = if (icons && !k.label.startsWith("▶")) lowerKeyIcon(k.id) else null, onClick = k.run
            )
            star?.invoke()
        }
    }
}

/** The star (X on a game closes it while it is open in the background - the star is for a game that isn't, as in the halves). */
@Composable
internal fun CStar(c: StyleCtx, g: Game, look: LowerLook) {
    val fav = g.stableKey in c.state.favorites
    if (g.stableKey !in com.shelf.launcher.data.RunningGames.keys) LowerIconKey(
        look, "lh-fav", if (fav) Icons.Filled.Star else Icons.Filled.StarBorder, if (fav) "Remove from favorites" else "Add to favorites", on = fav
    ) { c.actions.favorite(g) }
}

/** The keys every companion ends with: Play and the star, then [extras] - on one line, or Play on its own where the screen is [tall]. */
@Composable
internal fun CBottom(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean, extras: List<CKey>) {
    if (tall && extras.isNotEmpty()) Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        CKeys(look, listOf(cPlay(c, g, look))) { CStar(c, g, look) }
        CKeys(look, extras)
    } else CKeys(look, listOf(cPlay(c, g, look)) + extras) { CStar(c, g, look) }
}

/** Two columns over the keys: the thing in your hand on the left, the game's name and what the companion knows on the right. */
@Composable
internal fun CSplit(
    c: StyleCtx, g: Game, look: LowerLook, tall: Boolean, extras: List<CKey>, left: Float = 0.42f, caption: String? = null,
    above: (@Composable () -> Unit)? = null, device: @Composable BoxScope.() -> Unit, info: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Box(Modifier.weight(left).fillMaxHeight(), content = device)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f - left).fillMaxHeight()) {
                if (caption != null) { CCaption(caption, look); Spacer(Modifier.height(4.dp)) }
                info()
            }
        }
        Spacer(Modifier.height(6.dp))
        if (above != null) { above(); Spacer(Modifier.height(6.dp)) }
        CBottom(c, g, look, tall, extras)
    }
}

/**
 * Text that is longer than its room: it scrolls (a drag; ▲ ▼ on the controller while it is lit) - never cut (rule 11).
 * It is a stop for the controller only while there is something to scroll.
 */
@Composable
internal fun LowerRead(text: String, look: LowerLook, modifier: Modifier = Modifier, id: String = "lh-read") {
    // (842, D620: a new text starts at its top - the next game's story opened where the last one had been scrolled to)
    val scroll = androidx.compose.runtime.key(text) { rememberScrollState() }
    val scope = rememberCoroutineScope()
    val lit = SecondPad.active && SecondPad.focused == id
    val step = with(LocalDensity.current) { 96.dp.toPx() }
    Box(
        modifier.clip(RoundedCornerShape(6.dp))
            .then(if (lit) Modifier.border(1.5.dp, look.accent, RoundedCornerShape(6.dp)) else Modifier)
            .then(if (scroll.maxValue > 0) Modifier.padTarget(id, onMove = { d ->
                when {
                    d == 3 && scroll.canScrollForward -> { scope.launch { scroll.scrollBy(step) }; true }
                    d == 2 && scroll.canScrollBackward -> { scope.launch { scroll.scrollBy(-step) }; true }
                    else -> false
                }
            }) {} else Modifier)
            .verticalScroll(scroll)
    ) {
        // (844: a story is read, not shouted - the capitals stay with the captions and the keys)
        Text(text, color = look.ink, fontSize = 13.sp, lineHeight = 18.sp, style = look.type(), modifier = Modifier.padding(2.dp))
    }
}

/** 838 (pure): "3:45" for [ms]; "1:02:03" from an hour. */
internal fun lowerClock(ms: Long): String {
    val s = (ms / 1000L).coerceAtLeast(0L)
    val h = s / 3600L; val m = (s % 3600L) / 60L; val sec = s % 60L
    return if (h > 0L) "$h:${m.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}" else "$m:${sec.toString().padStart(2, '0')}"
}

/** 838 (pure): "1.2 GB", "340 MB", "12 KB" for [bytes] (nothing for none). */
internal fun lowerBytes(bytes: Long): String = when {
    bytes <= 0L -> ""
    bytes >= 1_000_000_000L -> "${bytes / 1_000_000_000L}.${(bytes % 1_000_000_000L) / 100_000_000L} GB"
    bytes >= 1_000_000L -> "${bytes / 1_000_000L} MB"
    bytes >= 1_000L -> "${bytes / 1_000L} KB"
    else -> "$bytes B"
}

/** The song that is playing with its keys: previous, play / pause, next. */
@Composable
internal fun LowerMusicBar(c: StyleCtx, np: NowPlaying, look: LowerLook, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(LOWER_KEY_DP.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CTransport(c, np, look)
        Box(Modifier.weight(1f).padding(start = 6.dp)) {
            LowerText(listOfNotNull(np.title, np.artist).joinToString(" - ").ifBlank { "Music" }, look.ink, 14f, look)
        }
    }
}

@Composable
internal fun CTransport(c: StyleCtx, np: NowPlaying, look: LowerLook) {
    LowerIconKey(look, "lh-m-prev", Icons.Filled.SkipPrevious, "Previous song") { c.actions.mediaPrevious() }
    LowerIconKey(look, "lh-m-play", if (np.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (np.isPlaying) "Pause music" else "Play music") { c.actions.mediaPlayPause() }
    LowerIconKey(look, "lh-m-next", Icons.Filled.SkipNext, "Next song") { c.actions.mediaNext() }
}

// ---------------------------------------------------------------------------------------------------------------------
// REMOTE - the TV room, the channel grid
// ---------------------------------------------------------------------------------------------------------------------

@Composable
private fun CRemote(c: StyleCtx, g: Game, look: LowerLook) {
    @Composable
    fun Line(a: (@Composable () -> Unit)?, b: (@Composable () -> Unit)?, d: (@Composable () -> Unit)?) {
        Row(Modifier.padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (k in listOf(a, b, d)) if (k != null) k() else Spacer(Modifier.size(LOWER_KEY))
        }
    }
    Row(Modifier.fillMaxSize()) {
        // the remote: the pad on top (it always fits), then the lines of keys that fit whole
        Box(Modifier.width(172.dp).fillMaxHeight().cPlate(look, 22.dp).padding(horizontal = 14.dp, vertical = 6.dp), contentAlignment = Alignment.TopCenter) {
            val lines: List<@Composable () -> Unit> = listOf(
                { Line(null, { LowerIconKey(look, "lh-ch-up", Icons.Filled.KeyboardArrowUp, "Channel up") { c.actions.category(1) } }, null) },
                {
                    Line(
                        { LowerIconKey(look, "lh-prev", Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous game") { if (c.focus > 0) c.actions.select(c.focus - 1) } },
                        { LowerKey(look, "lh-play", "OK", Modifier.width(LOWER_KEY), primary = true, desc = look.play) { c.actions.play(g) } },
                        { LowerIconKey(look, "lh-next", Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next game") { if (c.focus < c.games.size - 1) c.actions.select(c.focus + 1) } }
                    )
                },
                { Line(null, { LowerIconKey(look, "lh-ch-down", Icons.Filled.KeyboardArrowDown, "Channel down") { c.actions.category(-1) } }, null) },
                {
                    Line(
                        { CStar(c, g, look) },
                        { LowerIconKey(look, "lh-search", Icons.Filled.Search, "Search") { c.actions.search() } },
                        { LowerIconKey(look, "lh-sort", Icons.AutoMirrored.Filled.Sort, "Sort") { c.actions.sort() } }
                    )
                },
                {
                    Line(
                        { LowerIconKey(look, "lh-notif", Icons.Filled.Notifications, "Notifications") { c.actions.notifications() } },
                        { LowerIconKey(look, "lh-quick", Icons.Filled.Tune, "Quick settings") { c.actions.quickMenu() } },
                        { LowerIconKey(look, "lh-settings", Icons.Filled.Settings, "Settings") { c.actions.settings() } }
                    )
                },
                // (848: the remote went on empty for a third of its length)
                {
                    Line(
                        { LowerIconKey(look, "lh-stats", Icons.Filled.BarChart, "Statistics") { c.actions.stats() } },
                        { LowerIconKey(look, "lh-hub", Icons.Filled.EmojiEvents, "All achievements") { c.actions.achievementsHub() } },
                        { LowerIconKey(look, "lh-cloud", Icons.Filled.Cloud, "Cloud saves") { c.actions.cloud() } }
                    )
                }
            )
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val n = lowerFit(maxHeight.value, LOWER_KEY_DP + 6f, 0f).coerceAtMost(lines.size)
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) { for (i in 0 until n) lines[i]() }
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).fillMaxHeight()) {
            // the channels: your categories, the ones round the one that is on that fit whole - a tap tunes to it
            Column(Modifier.fillMaxWidth().weight(1f).cPlate(look).padding(6.dp)) {
                CCaption("Channels", look, Modifier.padding(horizontal = 8.dp))
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                    val n = if (maxHeight < LOWER_ROW_DP.dp) 0 else lowerFit(maxHeight.value, LOWER_ROW_DP, 0f)
                    val start = lowerWindowStart(c.stop, c.stops.size, n)
                    val high = (maxHeight / minOf(n, c.stops.size).coerceAtLeast(1)).coerceIn(LOWER_ROW_DP.dp, LOWER_ROW_HIGH)
                    LowerListAndRest(c, look, high * minOf(n, c.stops.size), maxHeight) {
                        for (i in start until minOf(start + n, c.stops.size)) {
                            CRow(look, "lh-chan-$i", rowHeight = high, desc = "Channel ${i + 1}: ${c.stops[i].label}", on = i == c.stop, onClick = { if (i != c.stop) c.actions.openCategory(i - c.stop) }) { ink, look ->
                                Box(Modifier.width(40.dp)) { LowerText((i + 1).toString().padStart(2, '0'), look.muted, 13f, look, bold = true) }
                                Box(Modifier.weight(1f)) { LowerText(c.stops[i].label, ink, 15f, look) }
                                LowerStopMark(c.stops[i], look, i == c.stop)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            CKeys(look, listOf(cDetails(c, look), cAchievements(c, g)))
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// CASE - the shelf, the stacks, the boxes: front, back cover, manual
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): what the back of the case says - the description, then the credits; a plain sentence when nothing is known yet. */
internal fun lowerBackText(meta: GameMetadata?): String {
    if (meta == null) return "No description for this game yet. It is fetched when the game has been matched."
    val credits = buildList {
        if (meta.genres.isNotEmpty()) add("Genre: " + meta.genres.joinToString(", "))
        meta.developer?.takeIf { it.isNotBlank() }?.let { add("Developer: $it") }
        meta.publisher?.takeIf { it.isNotBlank() }?.let { add("Publisher: $it") }
        meta.releaseYear?.let { add("Released: $it") }
        meta.normallyHours?.takeIf { it > 0.0 }?.let { add("Main story: about ${lowerHours(it)}") }
        (meta.criticScore ?: meta.metacritic)?.let { add("Critics: $it of 100") }
    }
    return listOfNotNull(meta.summary?.trim()?.takeIf { it.isNotEmpty() } ?: "No description for this game yet.", credits.joinToString("\n").takeIf { it.isNotEmpty() })
        .joinToString("\n\n")
}

/** 838 (pure): "24 h", "1.5 h". */
internal fun lowerHours(h: Double): String = if (h >= 10.0 || h == Math.floor(h)) "${h.toInt()} h" else "${(h * 10).toInt() / 10.0} h"

@Composable
private fun CCase(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    var side by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    LowerNeeds(c, g, story = side == 1)
    val pictures = rememberLowerPictures(c, g)
    var at by remember(g.stableKey) { mutableIntStateOf(0) }
    // (the page is tagged with its game: the one of the game before is never shown on this one, not for a frame)
    val loaded by produceState<Pair<String, android.graphics.Bitmap?>?>(null, g.stableKey, side) {
        value = if (side != 2) null else g.stableKey to withContext(Dispatchers.IO) { runCatching { com.shelf.launcher.data.ManualLinks.firstPage(context, g) }.getOrNull() }
    }
    val page = loaded?.takeIf { it.first == g.stableKey }?.second
    val sides = listOf("Inside", "Back", "Manual").mapIndexed { i, word -> CKey("lh-side-$i", word, picked = side == i, desc = "$word of the case") { side = i } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Box(Modifier.weight(0.42f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                when (side) {
                    // (844: the front stands on the main screen - this is what is in the case)
                    0 -> LowerInside(c, g, Modifier.fillMaxSize().padding(8.dp))
                    1 -> LowerPicture(c, g, look, Modifier.fillMaxWidth().aspectRatio(4f / 3f), at, pictures) { at = (at + 1) % pictures.size.coerceAtLeast(1) }
                    else -> page?.let {
                        androidx.compose.foundation.Image(it.asImageBitmap(), "The manual's first page", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                    } ?: Box(Modifier.fillMaxSize().cPlate(look), contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = look.muted, modifier = Modifier.size(40.dp))
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.58f).fillMaxHeight()) {
                when (side) {
                    0 -> LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), alike = true, inside = true)
                    1 -> LowerRead(lowerBackText(c.state.metadata[g.stableKey]), look, Modifier.fillMaxWidth().weight(1f))
                    else -> {
                        LowerRead(
                            if (page != null) "The manual is on this device. Open it to read it on the main screen."
                            else "No manual for this game on this device yet. Open manual looks for one, or lets you pick a file.",
                            look, Modifier.fillMaxWidth().weight(1f)
                        )
                        Spacer(Modifier.height(6.dp))
                        CKeys(look, listOf(CKey("lh-manual", "Open manual") { c.actions.manual(g) }))
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (tall) {
            CKeys(look, sides)
            Spacer(Modifier.height(6.dp))
            CKeys(look, listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g))) { CStar(c, g, look) }
        } else CKeys(look, listOf(cPlay(c, g, look)) + sides + cAchievements(c, g)) { CStar(c, g, look) }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// DRIVE - the disc station, the consoles: the game as media
// ---------------------------------------------------------------------------------------------------------------------

/**
 * 842 (D623): the size of the game's own file; 0 (no line) where the path isn't the game itself: a folder (its entry's own few
 * KB), or a sheet that only names the disc files beside it (cue, m3u ...).
 */
internal fun lowerFileSize(file: java.io.File): Long =
    if (!file.isFile || file.extension.lowercase() in LOWER_SHEETS) 0L else file.length()
private val LOWER_SHEETS = setOf("cue", "gdi", "ccd", "mds", "m3u", "m3u8")

@Composable
private fun CDrive(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val path = g.romPath
    // (tagged with its file, so the size of the game before is never read as this one's)
    val sized by produceState<Pair<String?, Long>>(null to 0L, path) { value = path to if (path == null) 0L else withContext(Dispatchers.IO) { runCatching { lowerFileSize(java.io.File(path)) }.getOrDefault(0L) } }
    val bytes = sized.takeIf { it.first == path }?.second ?: 0L
    val running = g.stableKey in com.shelf.launcher.data.RunningGames.keys
    CSplit(
        c, g, look, tall,
        extras = listOf(CKey("lh-options", "Options") { c.actions.options(g) }, CKey("lh-saves", "Saves") { c.actions.sync(g) }, cAchievements(c, g), cDetails(c, look)),
        caption = if (running) "Its case - the disc is running" else "Its case",
        // (844: the disc turns on the main screen; the case it came out of lies here)
        device = { LowerInside(c, g, Modifier.fillMaxSize().padding(8.dp), case = true) }
    ) {
        LowerWholeRows(Modifier.fillMaxWidth()) {
            CFact("Media", path?.substringAfterLast('/') ?: "Installed app", look)
            if (bytes > 0L) CFact("Size", lowerBytes(bytes), look)
        }
        Spacer(Modifier.height(4.dp))
        LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), alike = true)
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// DECK - the arcade: high scores by time played, the stick, the coin key
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): the games of [keys] that were played, most time first - their places in the list. */
internal fun lowerScores(keys: List<String>, playtime: Map<String, Long>): List<Int> =
    keys.indices.filter { (playtime[keys[it]] ?: 0L) > 0L }.sortedByDescending { playtime[keys[it]] ?: 0L }

/** 838 (pure): "1ST", "2ND", "3RD", "4TH" ... "11TH", "21ST". */
internal fun lowerRank(n: Int): String = "$n" + when {
    n % 100 in 11..13 -> "TH"
    n % 10 == 1 -> "ST"
    n % 10 == 2 -> "ND"
    n % 10 == 3 -> "RD"
    else -> "TH"
}

@Composable
private fun CDeck(c: StyleCtx, g: Game, look: LowerLook) {
    val keys = remember(c.games) { c.games.map { it.stableKey } }
    val scores = remember(keys, c.state.playtime) { lowerScores(keys, c.state.playtime) }
    val timeW = (84f * LocalDensity.current.fontScale.coerceIn(1f, 1.3f)).dp
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.58f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption("High scores - time played", look, Modifier.padding(horizontal = 8.dp))
                if (scores.isEmpty()) LowerNothing(c, look, "No scores yet. Play a game to set one.", Modifier.fillMaxWidth().weight(1f))
                else CList(scores.size, LOWER_ROW_DP.dp, Modifier.fillMaxWidth().weight(1f), upTo = LOWER_ROW_HIGH, rest = { LowerRest(c, look, it) }) { n ->
                    scores[n].let { i ->
                        val game = c.games[i]
                        CRow(look, "lh-score-$n", "${lowerRank(n + 1)}: ${gameDisplayName(game.name)}", on = i == c.focus, onClick = { c.actions.select(i) }) { ink, look ->
                            Box(Modifier.width(40.dp)) { LowerText(lowerRank(n + 1), if (n == 0) look.accent else look.muted, 13f, look, bold = true) }
                            LowerThumb(c, game, look, LocalLowerRow.current - 8.dp) // (848: as on the other lists)
                            Box(Modifier.weight(1f).padding(start = 8.dp)) { LowerRowName(game, ink, look) }
                            Box(Modifier.width(timeW), contentAlignment = Alignment.CenterEnd) { LowerText(stylePlaytime(c.playtime(game), played = true), ink, 12.5f, look) }
                        }
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.42f).fillMaxHeight()) {
                LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        // the deck: the stick, the coin key, the buttons
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LowerIconKey(look, "lh-prev", Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous game") { if (c.focus > 0) c.actions.select(c.focus - 1) }
            LowerIconKey(look, "lh-next", Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next game") { if (c.focus < c.games.size - 1) c.actions.select(c.focus + 1) }
            for (k in listOf(cPlay(c, g, look), cDetails(c, look), cAchievements(c, g)))
                LowerKey(look, k.id, k.label, Modifier.weight(lowerKeyWeight(k.label) + if (k.primary) 2f else 0f), primary = k.primary, onClick = k.run)
            CStar(c, g, look)
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// VAULT - the memory card, the file select, the resume screen: this game's saves
// ---------------------------------------------------------------------------------------------------------------------

/** 838 (pure): where a game's saves stand with the cloud, in words ([lastOk]: the last good sync, 0 = never; [age]: how long ago). */
internal fun lowerSyncWord(state: com.shelf.launcher.data.SyncState?, lastOk: Long, age: Long): String = when (state) {
    null -> "Not set up for this game"
    com.shelf.launcher.data.SyncState.SYNCED -> if (lastOk > 0L) "In sync - ${lowerAgo(age).lowercase()}" else "In sync"
    com.shelf.launcher.data.SyncState.PENDING -> "Waiting to sync"
    com.shelf.launcher.data.SyncState.UPLOADING -> "Uploading"
    com.shelf.launcher.data.SyncState.DOWNLOADING -> "Downloading"
    com.shelf.launcher.data.SyncState.ERROR -> "The last sync failed"
    com.shelf.launcher.data.SyncState.CONFLICT -> "Two versions - pick one"
    com.shelf.launcher.data.SyncState.NEEDS_SIGN_IN -> "Sign in to sync"
    com.shelf.launcher.data.SyncState.OFFLINE -> "Offline"
}

@Composable
private fun CVault(c: StyleCtx, g: Game, look: LowerLook, tall: Boolean) {
    val context = LocalContext.current
    val all by SaveCapsules.all.collectAsState()
    // (what the Save vault read last time, from its own cache - no scan of the storage from here)
    LaunchedEffect(Unit) { runCatching { SaveCapsules.showCached(context, c.state.games) } }
    val capsule = all.firstOrNull { it.game.stableKey == g.stableKey }
    val now = remember(g.stableKey, capsule) { System.currentTimeMillis() }
    val saves = capsule?.saves.orEmpty().sortedByDescending { it.modified }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().weight(1f)) {
            Column(Modifier.weight(0.56f).fillMaxHeight().cPlate(look).padding(6.dp)) {
                CCaption(if (saves.isEmpty()) "Saves" else if (saves.size == 1) "1 save" else "${saves.size} saves", look, Modifier.padding(horizontal = 8.dp))
                if (saves.isEmpty()) LowerNoSaves(if (all.isEmpty()) "The Save vault hasn't read the saves yet. Open it once to see them here." else "No save for this game yet.", look) else CList(saves.size, LOWER_ROW_DP.dp, Modifier.fillMaxWidth().weight(1f)) { n ->
                    saves[n].let { s ->
                        CRow(look, "lh-save-$n", "Save: ${s.title}", onClick = { c.actions.sync(g) }) { ink, look ->
                            Box(Modifier.weight(1f)) { LowerText(s.title.ifBlank { "Save" }, ink, 14f, look) }
                            Box(Modifier.padding(start = 8.dp).width(112.dp), contentAlignment = Alignment.CenterEnd) {
                                LowerText(listOf(lowerBytes(s.sizeBytes), if (s.modified > 0L) lowerAgo(now - s.modified) else "").filter { it.isNotBlank() }.joinToString(" · "), look.muted, 11.5f, look)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(0.44f).fillMaxHeight()) {
                LowerWholeRows(Modifier.fillMaxWidth()) {
                    val status = capsule?.status
                    CFact("Cloud", lowerSyncWord(status?.state, status?.lastSuccessAt ?: 0L, now - (status?.lastSuccessAt ?: now)), look)
                    capsule?.lastSaved?.takeIf { it > 0L }?.let { CFact("Last saved", lowerAgo(now - it), look) }
                    saves.firstOrNull()?.where?.takeIf { it.isNotBlank() }?.let { CFact("Kept in", it, look) }
                }
                Spacer(Modifier.height(4.dp))
                LowerMore(c, g, look, Modifier.fillMaxWidth().weight(1f), alike = true)
            }
        }
        Spacer(Modifier.height(6.dp))
        CBottom(c, g, look, tall, listOf(
            CKey("lh-sync", "Sync saves") { c.actions.sync(g) }, CKey("lh-vault", "Save vault") { c.actions.vault() },
            CKey("lh-cloud", "Cloud") { c.actions.cloud() }, cAchievements(c, g)
        ))
    }
}
