package com.shelf.launcher.ui

import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.asAndroidBitmap

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.roundToInt
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FiberNew
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.imageLoader
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.SpecialFilter
import com.shelf.launcher.data.ArtPick
import com.shelf.launcher.data.CardArtType
import com.shelf.launcher.data.CategorySettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.FocusEffect
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.cardArtFor
import com.shelf.launcher.ui.theme.ShelfTheme

/*
 * The style homes: six whole-screen home layouts with their own menus (Appearance › Game row › Home layout):
 * Dashboard, Live tiles, Side menu, Cross menu, Spotlight and Icon bar. Each one is its own file
 * (StyleDashboard.kt, StyleLiveTiles.kt, StyleSideMenu.kt, StyleCrossMenu.kt, StyleSpotlight.kt,
 * StyleIconBar.kt); this file holds what they share: where the D-pad is ([StyleNav]) and its keys
 * ([styleHomeKey]), the data they draw from ([StyleCtx]), the card artwork, the focus look and the panels.
 * Their options live in StyleHomeSettings.kt. Everything else (details window, L2 / R2, R1 / L1, the status
 * bar, the music player, the second screen) works as on the other layouts.
 */

/** Update 381: ◀ on the first game goes into the menu beside the row only when the row doesn't go round (Endless): with
 *  Endless on the card left of the first game is the last game, and ◀ has to reach it (Dashboard, Side menu). */
internal fun leftReachesMenu(focus: Int, hasMenu: Boolean, rowLoops: Boolean): Boolean = focus == 0 && hasMenu && !rowLoops

/** Which part of a style home the D-pad is on, and what each part's buttons do (set by the layout as it draws). */
internal object StyleNav {
    enum class Zone { GAMES, SIDE, BAR, TOP }

    var zone by mutableStateOf(Zone.GAMES)
    var index by mutableIntStateOf(0)

    /** Each zone's buttons as the layout drew them last (their actions, in order). */
    @Volatile var side: List<() -> Unit> = emptyList()
    @Volatile var bar: List<() -> Unit> = emptyList()
    @Volatile var top: List<() -> Unit> = emptyList()

    /** Live tiles: games per page (5, 3 or 6), for ◀ ▶ ▲ ▼. */
    @Volatile var livePage = 5

    /** The button of the top zone to start on (the tab of the category you're in), or -1 for where it was left. */
    @Volatile var topStart = -1

    /** Where each zone was left, so coming back lands there. */
    private val last = IntArray(Zone.values().size)

    // Update 130: when the game you're on last changed (the press that moved it), so ◀ on the first game only goes into
    // a menu on a new press, not on the stick's next nudge or the press that just landed there.
    internal var dirAt = 0L
    internal var dirFocus = -1
    internal var movedAt = 0L
    internal var enteredAt = 0L
    internal val keysDown = HashSet<Int>()

    // Update 151: ◀ on the first game first only knocks against the start (the game stays selected); a second fresh ◀
    // while still on it goes into the menu. A quick tapper's one extra press used to skip the first game into the menu.
    internal var edgeKnock = false
    /** Update 151: the Side menu's row goes round (Endless): ◀ on the first game slides on to the last instead. */
    @Volatile var sideLoops = false

    fun items(z: Zone): List<() -> Unit> = when (z) {
        Zone.SIDE -> side
        Zone.BAR -> bar
        Zone.TOP -> top
        Zone.GAMES -> emptyList()
    }

    /** Moves into [z] (on the button it was left on). False when it has no buttons. */
    fun enter(z: Zone, at: Long): Boolean {
        val n = items(z).size
        if (n == 0) return false
        zone = z
        index = (if (z == Zone.TOP && topStart >= 0) topStart else last[z.ordinal]).coerceIn(0, n - 1)
        enteredAt = at
        return true
    }

    /** The next [enter] into [z] starts on its first button. */
    fun forget(z: Zone) { last[z.ordinal] = 0 }

    fun leave() {
        last[zone.ordinal] = index
        zone = Zone.GAMES
    }

    fun reset() {
        zone = Zone.GAMES
        index = 0
        topStart = -1
    }

    /** True when the D-pad is on button [i] of [z]. */
    fun on(z: Zone, i: Int): Boolean = zone == z && index == i

    /** A tap on a button: the selection moves there too (so the D-pad carries on from it). */
    fun tapped(z: Zone, i: Int) {
        zone = z
        index = i
    }
}

/**
 * The style homes' keys, called by the home screen before its own D-pad handling. True = handled (the
 * home screen stops there). Menus: ◀ ▶ / ▲ ▼ along, A opens, B (or the way back) returns to the games.
 * On the games: ◀ ▶ are the home screen's own (move a game) except where a layout needs them.
 */
internal fun styleHomeKey(
    event: KeyEvent,
    layout: HomeLayout,
    count: Int,
    focus: Int,
    setFocus: (Int) -> Unit,
    category: (Boolean) -> Unit,
    sound: (UiSound) -> Unit,
    /** Past the layout's last menu / bar at the top ([Boolean] true) or the bottom: what lies there (HomeReach). */
    reach: (Boolean) -> Boolean = { false }
): Boolean {
    // Update 462: Select (Settings), Start (game options), R1 (quick menu) and L1 (shortcuts) are the home screen's on every
    // layout, unless the layout owns that button right now (InputContract). Its handler never sees them otherwise.
    when (InputContract.route(event.nativeKeyEvent.keyCode, layout, InputContract.live())) {
        InputContract.Route.HOME -> return false
        InputContract.Route.HOLD -> return true
        InputContract.Route.LAYOUT -> Unit
    }
    // Update 448 (D147): a two-screen layout (Twin desk / icons / showcase, Pocket classic / ribbon) with the second screen's
    // own dashboard open: its game list, grid, spots and buttons are on the lower screen, hidden under the dashboard, so ▼
    // goes past them — to what lies under the games on the main screen (HomeReach) and then onto the dashboard (SecondPad) —
    // instead of walking controls you can't see. The other keys work as before. Nothing changes while the dashboard is closed.
    if (event.key == Key.DirectionDown && TwinScreens.dashboard && layout.isTwin) {
        val dCode = event.nativeKeyEvent.keyCode
        if (event.type == KeyEventType.KeyUp) { StyleNav.keysDown.remove(dCode); return true }
        if (event.type == KeyEventType.KeyDown) {
            StyleNav.keysDown += dCode
            if (event.nativeKeyEvent.repeatCount == 0 && reach(false)) StyleNav.reset()
        }
        return true
    }
    // Update 181: the Pocket layouts take every key themselves (their panels, pages and ribbon).
    if (layout == HomeLayout.POCKET_CLASSIC) return pocketClassicKey(event, reach)
    if (layout == HomeLayout.POCKET_RIBBON) return pocketRibbonKey(event, reach)
    // Update 202: Green Core takes its menu, games and systems pages itself (StyleGreenCore.kt).
    if (layout == HomeLayout.GREENCORE) return greenCoreKey(event, reach)
    // Update 202: Pocket Quest takes every key too (its games, panel, top bar and pages; StylePocketQuest.kt).
    if (layout == HomeLayout.POCKET) return pocketQuestKey(event, reach, sound)
    // (Update 239, #93: the Cube menu takes every key too — its big cube, the docked cube, the games and buttons; StyleCube.kt.)
    if (layout == HomeLayout.CUBE) return cubeKey(event, reach, sound)
    // Update 344: Blades takes every key too (its blades and lists; StyleBlades.kt).
    if (layout == HomeLayout.BLADES) return bladesKey(event, reach)
    // Update 344: so does Bubble home (its bubbles, folders and LiveArea pages; StyleBubbles.kt).
    if (layout == HomeLayout.BUBBLES) return bubblesKey(event, reach)
    if (layout == HomeLayout.CAMERA) return pocketCameraKey(event, reach)
    if (layout == HomeLayout.PANELS) return panelsKey(event, reach)
    if (layout == HomeLayout.MAGAZINE) return magazineKey(event, reach)
    if (layout == HomeLayout.SHOP) return rentalShopKey(event, reach)
    if (layout == HomeLayout.TERMINAL) return terminalKey(event, reach)
    // Next version: Cinema and Arctic hub take their rows (and Arctic its rail) themselves.
    if (layout == HomeLayout.CINEMA) return cinemaKey(event, reach)
    if (layout == HomeLayout.ARCTIC) return arcticKey(event, reach)
    // Update 374: Artwork library takes its list, rail and Play button itself.
    if (layout == HomeLayout.ARTLIB) return artLibKey(event, reach)
    // (Update 325: Twin icons' category page takes the keys while it's open.)
    if (layout == HomeLayout.TWIN_ICONS && TwinNav.cats.value) return twinCatsKey(event, sound)
    val code = event.nativeKeyEvent.keyCode
    val down = event.type == KeyEventType.KeyDown
    val up = event.type == KeyEventType.KeyUp
    if (up && StyleNav.keysDown.remove(code)) return true
    val first = event.nativeKeyEvent.repeatCount == 0
    val k = event.key
    val isDir = k == Key.DirectionLeft || k == Key.DirectionRight || k == Key.DirectionUp || k == Key.DirectionDown

    val zone = StyleNav.zone
    if (zone != StyleNav.Zone.GAMES) {
        val items = StyleNav.items(zone)
        if (items.isEmpty()) {
            StyleNav.reset()
            return false
        }
        if (isDir) {
            if (!down) return true
            // Resume's four shortcuts sit in a 2 × 2 block under the game: the arrows move across it. Update 119: ▲ from
            // its top row goes straight back up to the game (it used to be ▶ only, which was hard to find), ▶ from the
            // right-hand column on to the Discover cards.
            if (layout == HomeLayout.RESUME && zone == StyleNav.Zone.SIDE) {
                val idx = StyleNav.index
                var next = idx
                var back = false
                var toCards = false
                when (k) {
                    Key.DirectionUp -> if (idx >= 2) next = idx - 2 else back = first
                    Key.DirectionDown -> if (idx + 2 <= items.lastIndex) next = idx + 2
                    Key.DirectionLeft -> if (idx % 2 == 1) next = idx - 1
                    Key.DirectionRight -> if (idx % 2 == 0 && idx + 1 <= items.lastIndex) next = idx + 1
                        else if (first && StyleNav.bar.isNotEmpty()) toCards = true else back = first
                    else -> Unit
                }
                if (next != idx) { StyleNav.index = next; sound(UiSound.MOVE) }
                if (back) { StyleNav.leave(); sound(UiSound.MOVE) }
                if (toCards) { StyleNav.leave(); if (StyleNav.enter(StyleNav.Zone.BAR, event.nativeKeyEvent.eventTime)) sound(UiSound.MOVE) }
                StyleNav.keysDown += code
                return true
            }
            // Update 130, Circuit board: the power switch (Play) sits above Settings and Details, so the arrows follow that:
            // ▼ from Play to Settings, ▲ from Settings / Details back to Play, ◀ ▶ between those two; ▲ from Play back to the
            // board. (▼ from Play used to do nothing — only ◀ ▶ got away from it.)
            if (layout == HomeLayout.CIRCUIT && zone == StyleNav.Zone.BAR && items.size >= 3) {
                val idx = StyleNav.index
                var next = idx
                when (k) {
                    Key.DirectionUp -> if (idx == 0) { if (first) { StyleNav.leave(); sound(UiSound.MOVE) } } else next = 0
                    Key.DirectionDown -> if (idx == 0) next = 1 else if (first && reach(false)) StyleNav.reset()
                    Key.DirectionLeft -> if (idx == 2) next = 1
                    Key.DirectionRight -> if (idx == 1) next = 2
                    else -> Unit
                }
                if (next != idx) { StyleNav.index = next; sound(UiSound.MOVE) }
                StyleNav.keysDown += code
                return true
            }
            val vertical = zone == StyleNav.Zone.SIDE
            val along = if (vertical) k == Key.DirectionUp || k == Key.DirectionDown else k == Key.DirectionLeft || k == Key.DirectionRight
            // A tab that stands for the category you're in (Icon bar "only the category you're in", Spotlight's names):
            // ◀ ▶ step through the categories there, like L2 / R2.
            // (Update 125: Spotlight's Row & menu look has round buttons up there instead: ◀ ▶ walk along them.)
            val categoryTab = zone == StyleNav.Zone.TOP && ((layout == HomeLayout.SPOT && Features.spotLook.value == Features.SpotLook.CINEMA) || layout == HomeLayout.CIRCUIT ||
                (layout == HomeLayout.BAR && Features.barIcons.state.value && Features.barTabsCurrent.state.value))
            if (along && categoryTab) {
                category(k == Key.DirectionRight)
                sound(UiSound.MOVE)
            } else if (along) {
                val d = if (k == Key.DirectionRight || k == Key.DirectionDown) 1 else -1
                val next = (StyleNav.index + d).coerceIn(0, items.lastIndex)
                if (next != StyleNav.index) {
                    StyleNav.index = next
                    sound(UiSound.MOVE)
                } else if (first && layout == HomeLayout.RESUME && zone == StyleNav.Zone.BAR && d < 0 && StyleNav.side.isNotEmpty()) {
                    // Resume (update 119): ◀ from the first Discover card back to the shortcuts.
                    StyleNav.leave()
                    if (StyleNav.enter(StyleNav.Zone.SIDE, event.nativeKeyEvent.eventTime)) sound(UiSound.MOVE)
                } else if (first && layout == HomeLayout.CUSTOM && zone == StyleNav.Zone.BAR && d < 0 && CustomSceneNow.direction == "column") {
                    // Update 176: a custom layout's column — ◀ from its first button back to the games (▶ went there).
                    StyleNav.leave()
                    sound(UiSound.MOVE)
                } else if (first && layout == HomeLayout.DASH && zone == StyleNav.Zone.TOP && d < 0 && StyleNav.side.isNotEmpty()) {
                    // Dashboard: ◀ from Play goes on to the menu on the left.
                    StyleNav.leave()
                    if (StyleNav.enter(StyleNav.Zone.SIDE, event.nativeKeyEvent.eventTime)) sound(UiSound.MOVE)
                } else if (first && zone == StyleNav.Zone.SIDE && reach(d < 0)) {
                    // (Update 234, #14: ▲ on the menu's first button / ▼ on its last goes on to what lies there, e.g. a
                    // music player moved above or below the menu.)
                    StyleNav.reset()
                }
            } else if (first) {
                // The way back to the games: ▶ from a menu on the left, ▲ from a bar under them, ▼ from one above.
                val back = when (zone) {
                    StyleNav.Zone.SIDE -> k == Key.DirectionRight
                    // Spotlight with its tiles at the bottom has Play and the cards above them: back is ▼ there.
                    StyleNav.Zone.BAR -> if ((layout == HomeLayout.SPOT && Features.spotTilesAt.state.value == Features.SpotSide.BOTTOM && Features.spotLook.value == Features.SpotLook.CINEMA) ||
                        (layout == HomeLayout.BAR && Features.barGamesAt.state.value == Features.SpotSide.BOTTOM)) k == Key.DirectionDown else k == Key.DirectionUp
                    StyleNav.Zone.TOP -> k == Key.DirectionDown
                    StyleNav.Zone.GAMES -> false
                }
                if (back) {
                    StyleNav.leave()
                    sound(UiSound.MOVE)
                } else if (k == Key.DirectionUp || k == Key.DirectionDown) {
                    val goingUp = k == Key.DirectionUp
                    if ((layout == HomeLayout.SPOT || (layout == HomeLayout.BAR && Features.barGamesAt.state.value == Features.SpotSide.BOTTOM)) &&
                        zone == StyleNav.Zone.BAR && goingUp && StyleNav.top.isNotEmpty()) {
                        // Spotlight with the tiles at the bottom: from Play & the cards ▲ goes on up to the category names.
                        StyleNav.leave()
                        if (StyleNav.enter(StyleNav.Zone.TOP, event.nativeKeyEvent.eventTime)) sound(UiSound.MOVE)
                    } else if (reach(goingUp)) {
                        // Past the layout's last row of buttons: what lies beyond (round shortcuts, music player).
                        StyleNav.reset()
                    }
                }
            }
            StyleNav.keysDown += code
            return true
        }
        return when (k) {
            Key.ButtonA, Key.Enter, Key.DirectionCenter -> {
                if (up && event.nativeKeyEvent.downTime >= StyleNav.enteredAt) {
                    sound(UiSound.OPEN)
                    items.getOrNull(StyleNav.index)?.invoke()
                }
                true
            }
            Key.ButtonB, Key.Back -> {
                if (up) {
                    StyleNav.leave()
                    sound(UiSound.BACK)
                }
                true
            }
            else -> false
        }
    }

    // On the games.
    // Update 158: Card binder — Y (or a hold of A) turns the card over, A plays, B turns it back (StyleCardBinder.kt).
    if (layout == HomeLayout.CARDS && !isDir && cardBinderButton(event, sound)) return true
    // Update 330: Cardboard box — Y turns the case you're on round, B turns it back.
    if (layout == HomeLayout.BOX && !isDir && cardboardBoxButton(event, sound)) return true
    if (!isDir || !down) return false
    val at = event.nativeKeyEvent.eventTime
    if (focus != StyleNav.dirFocus) { StyleNav.movedAt = StyleNav.dirAt; StyleNav.edgeKnock = false }
    StyleNav.dirAt = at
    StyleNav.dirFocus = focus
    // ◀ on the first game into the menu beside it: a fresh press, a moment after landing on that game (update 130: the
    // stick's quick repeats — and a fast second press — went straight past the first game into the menu, so it seemed
    // it could never be reached).
    // Update 151: and only after one ◀ has already knocked against the start while on it (see StyleNav.edgeKnock).
    val menuOk = first && at - StyleNav.movedAt > 280 && StyleNav.edgeKnock
    fun take(): Boolean {
        StyleNav.keysDown += code
        return true
    }
    fun enter(z: StyleNav.Zone): Boolean {
        if (first && StyleNav.enter(z, at)) sound(UiSound.MOVE)
        return take()
    }
    // Update 151: ◀ on the first game that doesn't go into the menu: it knocks against the start (the next fresh ◀ goes in).
    fun knock(): Boolean {
        // (Only a press made while resting on it counts, not a stray second event of the press that landed there.)
        if (first && !StyleNav.edgeKnock && at - StyleNav.movedAt > 280) { StyleNav.edgeKnock = true; EdgeBump.hit(-1) }
        return take()
    }
    fun leftToMenu(): Boolean = if (menuOk) { StyleNav.edgeKnock = false; enter(StyleNav.Zone.SIDE) } else knock()
    when (layout) {
        HomeLayout.SIDE -> return when (k) {
            // (Update 234, #14: with no menu buttons ▲ goes on to what lies above instead of doing nothing.)
            Key.DirectionUp -> if (StyleNav.side.isNotEmpty()) enter(StyleNav.Zone.SIDE) else { if (first) reach(true); take() }
            Key.DirectionDown -> { if (first) reach(false); take() }
            // Update 151: knock first, then the menu (leftToMenu); with Endless on ◀ slides on round to the last game.
            Key.DirectionLeft -> if (leftReachesMenu(focus, StyleNav.side.isNotEmpty(), StyleNav.sideLoops)) leftToMenu() else false
            else -> false
        }
        HomeLayout.SPOT -> {
            // Tiles at the bottom: Play, the dots and the cards sit above them, so ▲ goes there and ▼ is the end of the screen.
            // Tiles on top: ▲ goes up to the category names (or past them).
            // (Update 125: the Row & menu look always has its tiles on top.)
            // (Update 219, #08: with nothing above the tiles to go to — Title & Play hidden, no cards — ▲ goes up to the
            // category names as with the tiles on top, instead of doing nothing.)
            val bottom = Features.spotTilesAt.state.value == Features.SpotSide.BOTTOM && Features.spotLook.value == Features.SpotLook.CINEMA &&
                StyleNav.bar.isNotEmpty()
            return when (k) {
                if (bottom) Key.DirectionUp else Key.DirectionDown -> enter(StyleNav.Zone.BAR)
                if (bottom) Key.DirectionDown else Key.DirectionUp -> {
                    if (first && !(k == Key.DirectionUp && StyleNav.enter(StyleNav.Zone.TOP, at).also { if (it) sound(UiSound.MOVE) })) reach(k == Key.DirectionUp)
                    take()
                }
                else -> false
            }
        }
        HomeLayout.BAR -> {
            // (Update 235, #08: games at the bottom — Play & the round buttons sit above the tiles, so ▲ goes to them.)
            val low = Features.barGamesAt.state.value == Features.SpotSide.BOTTOM && StyleNav.bar.isNotEmpty()
            val toBar = if (low) Key.DirectionUp else Key.DirectionDown
            return when (k) {
                // ▼ (▲ with the games at the bottom): Play / Continue and the round buttons under the game's name (update 101), then past them.
                toBar -> { if (first && !StyleNav.enter(StyleNav.Zone.BAR, at).also { if (it) sound(UiSound.MOVE) }) reach(k == Key.DirectionUp); take() }
                Key.DirectionUp -> { if (first && !StyleNav.enter(StyleNav.Zone.TOP, at).also { if (it) sound(UiSound.MOVE) }) reach(true); take() }
                Key.DirectionDown -> { if (first) reach(false); take() }
                else -> false
            }
        }
        HomeLayout.HUB -> return when (k) {
            Key.DirectionUp -> if (StyleNav.top.isNotEmpty()) enter(StyleNav.Zone.TOP) else { if (first) reach(true); take() }
            Key.DirectionDown -> if (StyleNav.bar.isNotEmpty()) enter(StyleNav.Zone.BAR) else { if (first) reach(false); take() }
            else -> false
        }
        // Circuit board (update 106): ◀ ▶ along the board (the home screen's own), ▲ the category LCD, ▼ the switch.
        HomeLayout.CIRCUIT -> return when (k) {
            Key.DirectionUp -> if (StyleNav.top.isNotEmpty()) enter(StyleNav.Zone.TOP) else { if (first) reach(true); take() }
            // Update 125: ▼ always lands on the power switch (Play), not on the button it was left on.
            Key.DirectionDown -> if (StyleNav.bar.isNotEmpty()) { StyleNav.forget(StyleNav.Zone.BAR); enter(StyleNav.Zone.BAR) } else { if (first) reach(false); take() }
            else -> false
        }
        HomeLayout.RESUME -> return when (k) {
            // qa-ok: ONEPRESS (deliberate, update 382 audit: Resume's big spot draws one game, no row shows the last game left of it; ▼ also reaches the menu)
            Key.DirectionLeft -> if (focus == 0 && StyleNav.side.isNotEmpty()) leftToMenu() else false // Update 151: knock first
            // (Update 119: ▼ goes to the shortcuts right under the game; the Discover cards are ▶ from them.)
            Key.DirectionDown -> if (StyleNav.side.isNotEmpty()) enter(StyleNav.Zone.SIDE) else if (StyleNav.bar.isNotEmpty()) enter(StyleNav.Zone.BAR) else { if (first) reach(false); take() }
            Key.DirectionUp -> { if (first) reach(true); take() }
            else -> false
        }
        HomeLayout.DASH -> return when (k) {
            // ▲: Play in the Now playing card (update 101); ◀ from it (or ◀ on the first game) the menu.
            Key.DirectionUp -> if (StyleNav.top.isNotEmpty()) enter(StyleNav.Zone.TOP) else if (StyleNav.side.isNotEmpty()) enter(StyleNav.Zone.SIDE) else { if (first) reach(true); take() }
            Key.DirectionDown -> if (StyleNav.bar.isNotEmpty()) enter(StyleNav.Zone.BAR) else { if (first) reach(false); take() }
            // Update 381: with Endless on the row shows the last game left of the first one, so ◀ goes round to it (▲ is the way into the menu).
            Key.DirectionLeft -> if (leftReachesMenu(focus, StyleNav.side.isNotEmpty(), StyleNav.sideLoops)) leftToMenu() else false // Update 151: knock first
            else -> false
        }
        // Update 330: Memory card — loose rows of icons: ◀ ▶ along (on round the row ends into the next row), ▲ ▼ a row
        // up / down (the rows scroll); past the top / bottom row what lies there. Endless: the last icon goes round to the first.
        HomeLayout.MEMCARD -> {
            if (count == 0) return false
            val cols = MemCardNav.cols.coerceAtLeast(1)
            val loop = StyleLoop.on && count >= 2
            val target: Int? = when (k) {
                Key.DirectionLeft -> if (focus > 0) focus - 1 else if (loop) count - 1 else null
                Key.DirectionRight -> if (focus < count - 1) focus + 1 else if (loop) 0 else null
                Key.DirectionUp -> if (focus - cols >= 0) focus - cols else null
                Key.DirectionDown -> when {
                    focus + cols < count -> focus + cols
                    focus / cols < (count - 1) / cols -> count - 1 // the last row is shorter: its last icon
                    else -> null
                }
                else -> return false
            }
            if (target != null && target != focus) {
                setFocus(target)
                sound(UiSound.MOVE)
            } else if (first && (k == Key.DirectionUp || k == Key.DirectionDown)) reach(k == Key.DirectionUp)
            else if (first && target == null) EdgeBump.hit(if (k == Key.DirectionLeft) -1 else 1)
            return take()
        }
        HomeLayout.CHAN -> {
            // Pages of a grid (update 104: each page stays put). ▲ ▼ move a row within the page — past its bottom row
            // the Channel grid's round buttons (then what lies beyond).
            // ◀ ▶ move along the row; past its end they turn the page, onto the same row of the next / previous page.
            val cols = Features.chanCols.state.value
            val rows = 3
            if (count == 0) return false
            if (Features.gridsContinuous.value) {
                // Update 112: one long strip of columns (the games run down each column): ◀ ▶ a column over, ▲ ▼ along it.
                val r = focus % rows
                // Update 156: Endless on: ◀ on the first column goes round to the last one, ▶ on the last to the first
                // (the strip carries on with the games again, see ContinuousGrid); [round] tells it which way.
                val loop = StyleLoop.on && count >= 2
                var round = 0
                val target: Int? = when (k) {
                    Key.DirectionUp -> if (r > 0) focus - 1 else null
                    Key.DirectionDown -> if (r < rows - 1 && focus + 1 < count) focus + 1 else null
                    Key.DirectionLeft -> if (focus - rows >= 0) focus - rows
                        else if (loop) { round = -1; ((count - 1) / rows * rows + r).coerceAtMost(count - 1) } else null
                    Key.DirectionRight -> when {
                        focus + rows < count -> focus + rows
                        // The last column is shorter: its last game.
                        (focus / rows + 1) * rows < count -> count - 1
                        loop -> { round = 1; r.coerceAtMost(count - 1) }
                        else -> null
                    }
                    else -> return false
                }
                if (target != null && target != focus) {
                    if (round != 0) StyleLoop.wrapped(round)
                    setFocus(target)
                    sound(UiSound.MOVE)
                } else if (first && (k == Key.DirectionUp || k == Key.DirectionDown)) {
                    val zoneThere = if (k == Key.DirectionUp) StyleNav.Zone.TOP else StyleNav.Zone.BAR
                    if (StyleNav.enter(zoneThere, at)) sound(UiSound.MOVE) else reach(k == Key.DirectionUp)
                }
                return take()
            }
            val per = cols * rows
            val pageStart = focus - focus % per
            val pos = focus - pageStart
            val r = pos / cols
            val col = pos % cols
            // Update 156: Endless on: ◀ ▶ past the first / last page go round (the last page's first game: [lastStart]).
            val loop = StyleLoop.on && count >= 2
            val lastStart = (count - 1) / per * per
            var round = 0
            val target: Int? = when (k) {
                Key.DirectionUp -> if (r > 0) focus - cols else null
                Key.DirectionDown -> when {
                    r >= rows - 1 -> null
                    focus + cols < count -> focus + cols
                    pageStart + (r + 1) * cols < count -> count - 1 // the row below is shorter: its last game
                    else -> null
                }
                Key.DirectionLeft -> when {
                    col > 0 -> focus - 1
                    pageStart > 0 -> (focus - per + cols - 1).coerceAtMost(count - 1)
                    // Update 156: Endless on: from the first page round to the same row of the last one.
                    loop -> { if (lastStart > 0) round = -1; (lastStart + r * cols + cols - 1).coerceAtMost(count - 1) }
                    else -> null
                }
                Key.DirectionRight -> when {
                    col < cols - 1 && focus + 1 < count -> focus + 1
                    pageStart + per < count -> (pageStart + per + r * cols).coerceAtMost(count - 1)
                    // Update 156: Endless on: from the last page round to the same row of the first one.
                    loop -> { if (lastStart > 0) round = 1; (r * cols).coerceAtMost(count - 1) }
                    else -> null
                }
                else -> return false
            }
            if (target != null && target in 0 until count && target != focus) {
                // Update 156: a page turned round slides in like any next / previous page (see StyleChannelGrid).
                if (round != 0) StyleLoop.wrapped(round)
                setFocus(target)
                sound(UiSound.MOVE)
            } else if (first && (k == Key.DirectionUp || k == Key.DirectionDown)) {
                val zoneThere = if (k == Key.DirectionUp) StyleNav.Zone.TOP else StyleNav.Zone.BAR
                if (StyleNav.enter(zoneThere, at)) sound(UiSound.MOVE) else reach(k == Key.DirectionUp)
            }
            return take()
        }
        HomeLayout.CROSS -> {
            // ◀ ▶ change the category (the icons along the top), ▲ ▼ the game in the list.
            when (k) {
                Key.DirectionLeft, Key.DirectionRight -> {
                    category(k == Key.DirectionRight)
                    sound(UiSound.MOVE)
                }
                else -> {
                    val d = if (k == Key.DirectionDown) 1 else -1
                    val next = (focus + d).coerceIn(0, (count - 1).coerceAtLeast(0))
                    // (887, D875: each step leaves word which way it went - with two games both ways are equally short, and every other ▼ came in from above.)
                    if (next != focus) {
                        StyleLoop.walked += d
                        setFocus(next)
                        sound(UiSound.MOVE)
                    } else if (k == Key.DirectionDown && first && count > 1) {
                        // Update 166: ▼ from the last game goes round to the first.
                        StyleLoop.walked += d
                        setFocus(0)
                        sound(UiSound.MOVE)
                    } else if (k == Key.DirectionUp && first && count > 1 && StyleLoop.on) {
                        // (Update 234, #14: with Endless on ▲ from the first game goes round to the last.)
                        StyleLoop.walked += d
                        setFocus(count - 1)
                        sound(UiSound.MOVE)
                    } else if (first) reach(k == Key.DirectionUp)
                }
            }
            return take()
        }
        HomeLayout.SHELF -> return when (k) {
            // ▲ ▼: the nearest game on the shelf above / below.
            Key.DirectionUp, Key.DirectionDown -> {
                val next = ShelfHome.vertical(focus, if (k == Key.DirectionDown) 1 else -1)
                if (next != null && next != focus) {
                    setFocus(next)
                    sound(UiSound.MOVE)
                } else if (first) reach(k == Key.DirectionUp)
                take()
            }
            else -> false
        }
        // Update 158: Hero tiles handles its own keys (StyleHeroTiles.kt).
        HomeLayout.HERO_TILES -> return heroTilesKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 158: the two-screen layouts handle their own keys (TwinDesk.kt / TwinIcons.kt).
        HomeLayout.TWIN_DESK, HomeLayout.TWIN_ICONS -> {
            val twinCtx = StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
            return if (layout == HomeLayout.TWIN_DESK) twinDeskKey(twinCtx) else twinIconsKey(twinCtx)
        }
        // Update 307: Twin showcase's grid runs in columns (TwinShowcase.kt).
        HomeLayout.TWIN_SHOWCASE -> return twinShowcaseKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 158: Card binder handles its own ▲ ▼ (StyleCardBinder.kt); ◀ ▶ are the home screen's own.
        HomeLayout.CARDS -> return cardBinderKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 158: Record crate handles its own keys (StyleRecordCrate.kt).
        // Update 176: Custom layout (StyleCustom.kt).
        HomeLayout.CUSTOM -> return customLayoutKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 330: Case flow (StyleCaseFlow.kt): ▲ ▼ beyond; ◀ ▶ the home screen's own.
        HomeLayout.CASEFLOW -> return caseFlowKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 330, phase 2.
        HomeLayout.BOX -> return cardboardBoxKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        HomeLayout.STORAGE -> return storageBoxesKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        HomeLayout.FILESELECT -> return fileSelectKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 330, phase 3.
        HomeLayout.ORBIT, HomeLayout.AIRY, HomeLayout.NIGHT -> {
            val ctx = StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
            return when (layout) {
                HomeLayout.ORBIT -> orbitDeckKey(ctx)
                HomeLayout.AIRY -> airyHomeKey(ctx)
                else -> nightMenuKey(ctx)
            }
        }
        HomeLayout.CRATE -> return recordCrateKey(
            StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
        )
        // Update 146: the newer layouts handle their own keys (in their own files) through [StyleKeyCtx].
        HomeLayout.LIBRARY, HomeLayout.STACKS, HomeLayout.TIMELINE, HomeLayout.ARCADE, HomeLayout.CONSOLES, HomeLayout.DISCS, HomeLayout.COVERDETAILS -> {
            val ctx = StyleKeyCtx(
                key = k, first = first, focus = focus, count = count, setFocus = setFocus, sound = sound,
                category = category, enterZone = { z -> enter(z) }, reach = { up -> if (first) reach(up); take() }, take = { take() }
            )
            return when (layout) {
                HomeLayout.LIBRARY -> libraryKey(ctx)
                HomeLayout.STACKS -> caseStacksKey(ctx)
                HomeLayout.TIMELINE -> timelineKey(ctx)
                HomeLayout.ARCADE -> arcadeKey(ctx)
                HomeLayout.DISCS -> discStationKey(ctx)
                HomeLayout.COVERDETAILS -> coverDetailsKey(ctx)
                else -> consoleStackKey(ctx)
            }
        }
        HomeLayout.LIVE -> {
            val move = liveMove(focus, k, StyleNav.livePage)
            if (move == null) {
                if (k == Key.DirectionDown) {
                    if (StyleNav.bar.isNotEmpty()) return enter(StyleNav.Zone.BAR)
                    if (first) reach(false)
                }
                return take()
            }
            // ▲ on the top row: the category names (update 101), then what lies above.
            if (k == Key.DirectionUp && move == focus) {
                if (first && !StyleNav.enter(StyleNav.Zone.TOP, at).also { if (it) sound(UiSound.MOVE) }) reach(true)
                return take()
            }
            // Update 156: Endless (R1): ▶ past the last page goes round to the first page, ◀ past the first to the last
            // (LiveLoop.kt); the page slides in like any next page.
            val round = liveWrap(focus, k, StyleNav.livePage, count, move)
            if (round >= 0) {
                if (round != focus) {
                    LiveLoop.wrapped(focus, round, if (k == Key.DirectionRight) 1 else -1)
                    setFocus(round)
                    sound(UiSound.MOVE)
                }
                return take()
            }
            val next = move.coerceIn(0, (count - 1).coerceAtLeast(0))
            if (next != focus && move >= 0 && (move < count || next / StyleNav.livePage != focus / StyleNav.livePage)) {
                setFocus(next)
                sound(UiSound.MOVE)
            }
            return take()
        }
        else -> return false
    }
}

/**
 * Update 146: what a newer style home's key handler gets (see [styleHomeKey]) — called for a D-pad direction press
 * (KeyDown) while the D-pad is on the games (menus / bars are handled by [styleHomeKey] itself).
 * Return true when handled, false to let the home screen do its default (◀ ▶ = previous / next game).
 */
internal class StyleKeyCtx(
    /** The direction pressed. */
    val key: Key,
    /** A fresh press (not the auto-repeat of a held one). */
    val first: Boolean,
    /** The game you're on (index in the category) and how many there are. */
    val focus: Int,
    val count: Int,
    /** Moves to another game (play [sound] UiSound.MOVE yourself). */
    val setFocus: (Int) -> Unit,
    val sound: (UiSound) -> Unit,
    /** L2 / R2: true = next category, false = previous. */
    val category: (Boolean) -> Unit,
    /** Moves the D-pad into a zone's buttons (StyleNav.top / side / bar, set by the layout as it draws); true = handled. */
    val enterZone: (StyleNav.Zone) -> Boolean,
    /** Past the layout's edge: up (true) or down — the status bar / player above or below (HomeReach); true = handled. */
    val reach: (Boolean) -> Boolean,
    /** Swallows the key (and its release); returns true. */
    val take: () -> Boolean
)

/**
 * Live tiles: where a key goes from game [i] on pages of [page] games (big tile first). Null = off the
 * bottom of the page (▼ goes to the shortcut tiles) or nowhere.
 */
internal fun liveMove(i: Int, key: Key, page: Int): Int? {
    val base = i - i % page
    val s = i % page
    return when (page) {
        3 -> when (key) {
            Key.DirectionRight -> when (s) { 0 -> i + 1; else -> base + 3 }
            Key.DirectionLeft -> when (s) { 0 -> if (base > 0) base - 2 else i; else -> base }
            Key.DirectionUp -> if (s == 2) i - 1 else i
            Key.DirectionDown -> if (s == 1) i + 1 else null
            else -> i
        }
        6 -> when (key) {
            Key.DirectionRight -> if (s % 3 < 2) i + 1 else base + 6 + (s - 2)
            Key.DirectionLeft -> if (s % 3 > 0) i - 1 else if (base > 0) base - 6 + s + 2 else i
            Key.DirectionUp -> if (s >= 3) i - 3 else i
            Key.DirectionDown -> if (s < 3) i + 3 else null
            else -> i
        }
        else -> when (key) {
            Key.DirectionRight -> when (s) { 0, 1, 3 -> i + 1; else -> base + 5 }
            Key.DirectionLeft -> when (s) { 0 -> if (base > 0) base - 3 else i; 1, 3 -> base; else -> i - 1 }
            Key.DirectionUp -> if (s >= 3) i - 2 else i
            Key.DirectionDown -> if (s == 1 || s == 2) i + 2 else null
            else -> i
        }
    }
}

/** What the style homes do with the home screen. */
internal class StyleActions(
    val select: (Int) -> Unit,
    /** The details window of the game you're on. */
    val open: () -> Unit,
    /** Starts a game straight away. */
    val play: (Game) -> Unit,
    /** Category steps (+ forward / − back), as L2 / R2. */
    val category: (Int) -> Unit,
    /** The game's achievements. */
    val achievements: (Game) -> Unit,
    /** 893 (D899): the category picked from a list or a tab, that many steps away - an empty one too (a step of [category] passes over those, as L2 / R2). */
    val openCategory: (Int) -> Unit = category,
    /** Update 132: X on a game — closes it when it's still open in the background, else favourite on / off. */
    val favorite: (Game) -> Unit = {},
    val needPhysical: (Game) -> Unit,
    val needMedia: (Game) -> Unit,
    /** Game shelf: the game's scraped spine (fetched again once for lists saved before spines were scraped). */
    val needSpine: (Game) -> Unit = needPhysical,
    /** The built-in music player card (Dashboard, Live tiles). */
    val mediaPlayPause: () -> Unit = {},
    val mediaNext: () -> Unit = {},
    val mediaPrevious: () -> Unit = {},
    val mediaSeek: (Long) -> Unit = {},
    /** The game's own settings window, and its save sync (Icon bar's buttons). */
    val options: (Game) -> Unit = {},
    val sync: (Game) -> Unit = {},
    /** The corner buttons of the Channel grid (update 104): the profile, Settings, notifications and save sync. */
    val profile: () -> Unit = {},
    val settings: () -> Unit = {},
    val notifications: () -> Unit = {},
    val cloud: () -> Unit = {},
    /** The details window itself (the Channel grid's own game window opens it from its Details button). */
    val details: () -> Unit = open,
    /** The game's achievement list (update 104: Resume / Hub show the next ones to earn behind their card). */
    val needAchievements: (Game) -> Unit = {},
    /** Update 158: the R1 quick settings panel and the screensaver (Twin desk's round buttons). */
    val quickMenu: () -> Unit = {},
    val screensaver: () -> Unit = {},
    /** Update 181: the statistics page (play time, activity) and the achievements page (Pocket layouts). */
    val stats: () -> Unit = {},
    val achievementsHub: () -> Unit = {},
    /** Update 202: the game's details looked up (Pocket Quest's panel: summary, year, genre), sort & filter, search. */
    val needMetadata: (Game) -> Unit = {},
    val sort: () -> Unit = {},
    val search: () -> Unit = {},
    /** Update 347: the game's gameplay clip looked up (Arcade cabinets' screen), whatever Video previews is set to. */
    val needVideo: (Game) -> Unit = {},
    /** 838 (the lower screen's companions, LowerCompanions.kt): the game's manual, the music player, the Save vault. */
    val manual: (Game) -> Unit = {},
    val music: () -> Unit = {},
    val vault: () -> Unit = {}
)

/** One stop of the category cycle (as L2 / R2 go through them). */
/** A5 (update 482): game counts per category key as each category shows them ([com.shelf.launcher.LauncherUiState.countIn]). */
@Composable
internal fun categoryCounts(c: StyleCtx): Map<String, Int> {
    val s = c.state
    return remember(s.games, s.libraryApps, s.collections, s.gameAppPackages, s.appearance.hideDuplicates, s.favorites, c.stops) {
        c.stops.mapNotNull { it.platform }.distinct().associateWith { s.countIn(it) }
    }
}

/** A5 (update 483): how many games "All games" opens ([com.shelf.launcher.LauncherUiState.libraryGames]). */
@Composable
internal fun libraryCount(c: StyleCtx): Int {
    val s = c.state
    return remember(s.games, s.libraryApps, s.gameAppPackages, s.appearance.hideDuplicates, s.favorites) { s.libraryGames().size }
}

internal class StyleStop(val special: SpecialFilter?, val platform: String?, val label: String, val logo: String?) {
    /** The icon for a stop without a console logo. */
    val icon: ImageVector get() = when (special) {
        null -> when {
            platform == null -> Icons.Filled.Apps
            com.shelf.launcher.data.isCollectionKey(platform) -> Icons.Filled.Folder
            else -> Icons.Filled.SportsEsports
        }
        SpecialFilter.FAVORITES -> Icons.Filled.Star
        SpecialFilter.RECENT -> Icons.Filled.History
        SpecialFilter.MOST_PLAYED -> Icons.Filled.TrendingUp
        SpecialFilter.MASTERED -> Icons.Filled.EmojiEvents
        SpecialFilter.IN_PROGRESS -> Icons.Filled.Timelapse
        SpecialFilter.ALMOST_MASTERED -> Icons.Filled.MilitaryTech
        SpecialFilter.NEVER_PLAYED -> Icons.Filled.FiberNew
        SpecialFilter.FORGOTTEN -> Icons.Filled.Bedtime
        SpecialFilter.EMULATORS -> Icons.Filled.Memory
        SpecialFilter.SMART_CONTINUE -> Icons.Filled.PlayCircle
        SpecialFilter.REDISCOVER -> Icons.Filled.Explore
        // Update 132: the Cross menu's Trophies category.
        SpecialFilter.TROPHIES -> Icons.Filled.WorkspacePremium
    }
}

/**
 * 828 (D577): a stop's mark in one colour - the console's plain logo from the app's own pictures, else its icon. Arctic's rail, Art
 * library and Side menu asked for the logo as an SVG with a plain AsyncImage, which can't read one: the place stayed empty.
 */
@Composable
internal fun StopMark(stop: StyleStop?, tint: Color, logoSize: Modifier, iconSize: Modifier, wordSize: Modifier = logoSize) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val logo = remember(stop?.platform, stop?.logo) { stop?.platform?.takeIf { stop.logo != null }?.let { PlatformLogos.oneColour(context, it) } }
    val words = stop?.platform?.takeIf { logo != null && logo.width > logo.height * MARK_WIDE }?.let { markWords(com.shelf.launcher.data.ConsoleNames.short(it)) }
    if (words != null) androidx.compose.foundation.layout.Box(wordSize, contentAlignment = Alignment.Center) {
        FitText(words, color = tint, maxSize = 11.sp, minSize = 6.sp, maxLines = words.count { it == '\n' } + 1, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeightRatio = 1.05f)
    } else if (logo != null) SharpImage(logo, null, logoSize, colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(tint))
    else Icon(stop?.icon ?: Icons.Filled.Apps, null, tint = tint, modifier = iconSize)
}

/** 828: a logo wider than this many times its height is an unreadable streak in a square place. */
private const val MARK_WIDE = 2.6f

/** 828 (pure): a console's short name for a small square place, a word a line ("Mega\nDrive"); null when it is too long for one. */
internal fun markWords(short: String): String? = short.split(' ', '-').filter { it.isNotEmpty() }.takeIf { w -> w.size <= 2 && w.all { it.length <= 7 } }?.joinToString("\n")

/** Everything a style home draws from, read from the home screen's state. */
internal class StyleCtx(
    val state: LauncherUiState,
    val games: List<Game>,
    val focus: Int,
    val art: Map<String, GameArt>,
    val shortcuts: List<HomeShortcut>,
    val actions: StyleActions,
    /** This layout's card artwork (Appearance › Cards). */
    val type: CardArtType,
    val mixed: Boolean,
    val stops: List<StyleStop>,
    /** The stop you're in now (-1 when it isn't in the cycle, e.g. Rediscover). */
    val stop: Int,
    val categoryLabel: String
) {
    val game: Game? get() = games.getOrNull(focus)
    /** 848 (D61): the same home without a game you're on - one object that stays while only that changes ([stillCtx]). */
    var still: StyleCtx? = null
    /** What a game's picture is drawn from: this for the game you're on, [still] for the rest, so a step makes only the two that change again. */
    fun forGame(g: Game): StyleCtx = if (g.stableKey == game?.stableKey) this else still ?: this
    // (835, D607: a link that failed to load this session counts as none - the next picture in line, else the place's own "no
    // picture" look. Before, a dozen layouts kept asking for it and showed an empty tile.)
    fun cover(g: Game): String? = (state.artOverrides[g.stableKey]?.cover ?: art[g.stableKey]?.gridUrl).loadable()
    fun wide(g: Game): String? = state.artOverrides[g.stableKey]?.wide.loadable() ?: art[g.stableKey]?.wideGridUrl.loadable()
        ?: state.artOverrides[g.stableKey]?.hero.loadable() ?: art[g.stableKey]?.heroUrl.loadable() ?: cover(g)
    fun backdrop(g: Game): String? = ArtPick.backdrop(g, state.artOverrides, art, state.screenshots).loadable()
    fun logo(g: Game): String? = state.artOverrides[g.stableKey]?.logo ?: art[g.stableKey]?.logoUrl
    fun playtime(g: Game): Long? = state.playtime[g.stableKey]?.takeIf { it > 0L }
    fun lastPlayed(g: Game): Long? = state.lastPlayedAt[g.stableKey]
    /** 830: some game here has achievements / a story: the room for them is kept on every game ([SteadyPart]). */
    val anyAchievements: Boolean get() = state.raProgress.isNotEmpty() || state.raAchievementDetails.isNotEmpty()
    val anyStories: Boolean get() = state.metadata.isNotEmpty()
    /** Earned / total achievements, when the game has any. */
    fun progress(g: Game): Pair<Int, Int>? {
        val list = state.raAchievementDetails[g.stableKey].orEmpty()
        val p = state.raProgress[g.stableKey]
        val total = if (list.isNotEmpty()) list.size else p?.NumPossibleAchievements ?: 0
        if (total <= 0) return null
        val earned = if (list.isNotEmpty()) list.count { it.isUnlocked } else p?.NumAchieved ?: 0
        return earned to total
    }
    /** The stop [d] steps away from the one you're in, wrapping round. */
    fun stopAt(d: Int): StyleStop? = if (stops.isEmpty() || stop < 0) null else stops[(stop + d).mod(stops.size)]
}

/**
 * 848 (pure): the [StyleCtx.still] for [now]: [was] itself when nothing but the game you're on changed. Every step makes a new state, and
 * with it every picture on screen was made again, though only the game you left and the one you came to look any different. Its
 * actions are never used by a picture. The comparison is cheap: unchanged lists and maps are the same objects.
 */
internal fun stillCtx(now: StyleCtx, was: StyleCtx?): StyleCtx {
    val s = now.state.copy(focusedIndex = 0)
    // (The shown games are listed anew for every state: the same games in the same places is the same list.)
    val sameGames = was != null && (was.games === now.games || (was.games.size == now.games.size && was.games.indices.all { was.games[it] === now.games[it] }))
    return if (was != null && sameGames && was.art === now.art && was.type == now.type && was.mixed == now.mixed &&
        was.stop == now.stop && was.categoryLabel == now.categoryLabel && was.state == s) was
    else StyleCtx(s, now.games, -1, now.art, now.shortcuts, now.actions, now.type, now.mixed, now.stops, now.stop, now.categoryLabel)
}

/** The category cycle (what L2 / R2 step through), the same order the view model uses. */
internal fun styleStops(state: LauncherUiState, titles: TitleOptions): Pair<List<StyleStop>, Int> {
    // (Update 219, #04: in your own tile order too — CategoryTileOrder — exactly as LauncherViewModel.categoryStops
    // steps; before, a reordered tile list made a tapped tab open a different category.)
    // (Update 367: the list itself is data/CategoryStops.kt — the same one L2 / R2 use, with the tiles you took off the category
    // screen left out; before, this copy kept them, so a tapped tab could open another category than the one it showed.)
    val stops = com.shelf.launcher.data.CategoryStops.stops(state).map { (special, platform) ->
        when {
            special != null -> StyleStop(special, null, special.label, null)
            platform == null -> StyleStop(null, null, "All", null)
            state.collections.any { it.key == platform } -> StyleStop(null, platform, state.collections.first { it.key == platform }.name, null)
            // Only the colour logos shipped with the app (your ES-DE set), never downloaded; else the category symbol.
            else -> StyleStop(null, platform, titles.console(platform), com.shelf.launcher.data.SystemLogos.bundled(platform) ?: PlatformLogos.url(platform)) // (829: the added logos too)
        }
    }
    val current = stops.indexOfFirst { it.special == state.specialFilter && it.platform == state.platformFilter }
    return stops to current
}

/** "Never played", "45 min", "3 h 20 min". [played]: it has been started (a last-played date) — then no time
 *  recorded reads "Under a minute", not "Never played" next to its "Last played" date (update 136). */
internal fun stylePlaytime(ms: Long?, played: Boolean = false): String {
    if (ms == null || ms <= 0L) return if (played) "Under a minute" else NEVER_PLAYED
    val min = (ms / 60_000L).toInt()
    return when {
        min < 1 -> "Under a minute"
        min < 60 -> "$min min"
        else -> "${min / 60} h" + if (min % 60 > 0) " ${min % 60} min" else ""
    }
}

/** 836 (D619): [stylePlaytime] as the value beside a "Played" label: "Never" - "Played  Never played" said it twice. */
internal fun playedFact(ms: Long?, played: Boolean): String = stylePlaytime(ms, played).let { if (it == NEVER_PLAYED) "Never" else it }
/** 836: the value beside a "Time" / "Play time" label: "0 min" for a game never played. */
internal fun playTimeFact(ms: Long?, played: Boolean): String = stylePlaytime(ms, played).let { if (it == NEVER_PLAYED) "0 min" else it }
/** 836: "Played 9 h 5 min" / "Never played" on one line. */
internal fun playedWords(ms: Long?, played: Boolean): String = stylePlaytime(ms, played).let { if (it == NEVER_PLAYED) it else "Played $it" }
/** 836: a last-played day inside a line: "last today", "last yesterday" (dates stay as they are). */
internal fun dayInLine(day: String): String = if (day == "Today" || day == "Yesterday") day.lowercase() else day
private const val NEVER_PLAYED = "Never played"

/** Width / height of a card for an artwork type (style homes). */
internal fun styleAspect(type: CardArtType): Float = if (type == CardArtType.COVER && Features.spineLook.state.value) SPINE_ASPECT
    // Update 171: the Tile look in the other layouts too (Library panel and the rest): every cover a square tile.
    else if (type == CardArtType.COVER && carouselTiles()) 1f
    else when (type) {
    CardArtType.COVER, CardArtType.CASE, CardArtType.CASE_REAL, CardArtType.DISC -> 0.72f
    CardArtType.CAPSULE, CardArtType.HERO, CardArtType.SCREENSHOT -> 1.78f
    CardArtType.CARTRIDGE_DISC -> 1f
}

/** The text colour that reads on a style panel. */
@Composable
internal fun panelInk(look: Features.PanelLook): Color = when (look) {
    Features.PanelLook.LIGHT -> Color(0xFF243140)
    Features.PanelLook.DARK -> Color.White
    Features.PanelLook.THEME -> ShelfTheme.colors.textPrimary
}

/**
 * 899: how solid a light panel is at [opacity] (0..1). Its writing is dark, so over dark art it can't be as thin as a dark panel: at the usual
 * 62 % it came out a muddy grey with grey words on it. The setting still makes it thinner and thicker. Pure.
 */
internal fun lightPanelAlpha(opacity: Float): Float = 0.66f + 0.32f * opacity.coerceIn(0f, 1f)

/** A glass / dark / theme panel behind part of a style home. */
@Composable
internal fun Modifier.stylePanel(look: Features.PanelLook, opacity: Float, shape: Shape): Modifier {
    val (fill, edge) = when (look) {
        Features.PanelLook.LIGHT -> Color.White.copy(alpha = lightPanelAlpha(opacity)) to Color.White.copy(alpha = 0.75f)
        // Update 151: the dark glass takes the theme's colour (it was one fixed grey whatever the theme).
        Features.PanelLook.DARK -> themeDark(Color(0xFF0A0E15)).copy(alpha = 0.85f * opacity) to ShelfTheme.accent.copy(alpha = 0.16f)
        Features.PanelLook.THEME -> ShelfTheme.colors.surface.let { it.copy(alpha = if (it.luminance() > 0.4f) lightPanelAlpha(opacity) else 0.9f * opacity) } to ShelfTheme.accent.copy(alpha = 0.3f)
    }
    if (EasySee.on) return this.clip(shape).background(fill.copy(alpha = fill.alpha.coerceAtLeast(0.94f))).border(1.dp, edge, shape)
    return this.clip(shape).background(fill).border(1.dp, edge, shape)
}

/** The focus look on a style home's card: the layout's own effect (soft glow / electric) and an outline. */
@Composable
internal fun Modifier.styleFocus(on: Boolean, corner: Dp, pulse: Float, color: Color = ShelfTheme.accent, outline: Dp = 2.dp, alpha: (() -> Float)? = null): Modifier =
    styleFocus(on, corner, { pulse }, color, outline, alpha)

/** 842 (D716): the same with the breathing glow read while drawing - read any earlier, the card (or its whole layout) was made again ~20 times a second. */
@Composable
internal fun Modifier.styleFocus(on: Boolean, corner: Dp, pulse: () -> Float, color: Color = ShelfTheme.accent, outline: Dp = 2.dp, alpha: (() -> Float)? = null): Modifier {
    if (!on) return this
    val look = LocalCardLook.current
    val lite = LocalLiteEffects.current
    val effect = if (lite && look.focusEffect == FocusEffect.ELECTRIC) FocusEffect.GLOW else look.focusEffect
    val shape = uiRounded(corner)
    // Update 389: [alpha] (read while drawing) fades the whole look — a followed row's highlight moves with the row (EndlessRow.kt).
    val fade: () -> Float = alpha ?: { 1f }
    return this.qaLit(true) // (Sprint 525: the lit game, for the Fill-the-row test)
        .then(
            when (effect) {
                FocusEffect.GLOW -> Modifier.softGlow(color, corner, { (0.55f + 0.6f * pulse()) * fade() })
                FocusEffect.ELECTRIC -> Modifier.softGlow(color, corner, { (0.3f + 0.2f * pulse()) * fade() }).electricFrame(color, corner)
                else -> Modifier
            }
        )
        .then(if (alpha == null) Modifier.border(outline, color, shape) else Modifier.fadeBorder(outline, color, shape, alpha))
}

/** Update 389: [Modifier.border] with an alpha read while drawing (inside the bounds, like the border). */
internal fun Modifier.fadeBorder(width: Dp, color: Color, shape: Shape, alpha: () -> Float): Modifier = drawWithContent {
    drawContent()
    val a = alpha().coerceIn(0f, 1f)
    if (a > 0f) {
        val sw = width.toPx()
        translate(sw / 2f, sw / 2f) {
            drawOutline(
                shape.createOutline(androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw), layoutDirection, this),
                color, a, androidx.compose.ui.graphics.drawscope.Stroke(sw)
            )
        }
    }
}

/**
 * A game's picture for a style home, filling [modifier]: the layout's card artwork (cover, capsule, the drawn
 * cartridge / disc, the box…), or forced [square] (the cover cropped square) / [wide] (capsule → hero → cover).
 */
@Composable
internal fun StyleArt(
    c: StyleCtx,
    g: Game,
    modifier: Modifier,
    square: Boolean = false,
    wide: Boolean = false,
    corner: Dp = LocalCardLook.current.cornerDp.dp,
    focused: Boolean = false,
    /** The focus pulse: with [focused], the layout's focus effect is drawn (a pool of light under a free-standing
     *  cartridge / disc / box, the glow / electric frame and an outline round a card). Null: no effect. */
    fx: androidx.compose.runtime.State<Float>? = null, // (842, D716: a State, read while drawing)
    ring: Color = ShelfTheme.accent,
    outline: Dp = 2.dp,
    /** Update 389: the highlight's strength 0..1, read while drawing (a followed row: it fades with the row's glide). Null: full. */
    focusAlpha: (() -> Float)? = null,
    /** 802 (D418): the caller knows the tile is drawn small (Twin icons' tray is laid out large and drawn scaled to fit, so the
     *  tile's own size can't tell) - a square tile without art then always takes the roomy name plate. */
    smallTile: Boolean = false,
    /** 809 (D445): the caller shows this game's whole name in its own title right beside the picture (Twin desk's rows, Library's
     *  panel). A no-art picture whose name can't be shown whole inside it then shows no name text - never a faded slice of it. */
    nameBeside: Boolean = false,
    /** 835 (D615): off where the console badge would stand over the name printed on a cartridge or disc without its scan (Pocket Quest's row). */
    badgeOnPrint: Boolean = !nameBeside,
    /** 810 (D463): false = a no-art tile shows no name plate - the caller names the game right over it (Magazine's headline over its
     *  product shot). The ground, the badge and drawn media as usual. */
    showPlate: Boolean = true,
    /** 821 (D530): the layout has a floor the games stand on (Case stacks, the Cube's games with their mirror): a cartridge, disc or
     *  case smaller than its place stands on the place's foot instead of hanging in its middle. */
    stand: Boolean = false,
    /** 866: where a cover smaller than its place stands: 1 on its foot, 0 hanging from its top (Circuit's lower row, plugged in from above). */
    foot: Float = 1f,
    /** 872: the picture stands alone (a big preview beside a list), not in a row of games: its cover is whole in its own shape whatever "Whole covers" says. */
    alone: Boolean = false
) = StyleArtBody(c.forGame(g), g, modifier, square, wide, corner, focused, fx, ring, outline, focusAlpha, smallTile, nameBeside, badgeOnPrint, showPlate, stand, foot, alone) // (848, D61)

/** 871 (D819): the shape [StyleArt]'s [square] tile takes for [g]'s cover (Whole covers on), for a frame drawn round it; null: the whole tile. */
internal fun Modifier.tileCoverShape(c: StyleCtx, g: Game, square: Boolean = true): Modifier {
    val cover = c.cover(g)?.takeUnless { StyleArtFailed.has(it) }
    return if (!square || cover == null || c.wide(g) != cover || !ArtFallback.automatic()) this else coverShape(wholeShape(cover), up = 0.5f)
}

/** [StyleArt], skipped while nothing it draws changed: [c] is [StyleCtx.still] for a game you're not on. */
@Composable
private fun StyleArtBody(
    c: StyleCtx, g: Game, modifier: Modifier, square: Boolean, wide: Boolean, corner: Dp, focused: Boolean, fx: androidx.compose.runtime.State<Float>?,
    ring: Color, outline: Dp, focusAlpha: (() -> Float)?, smallTile: Boolean, nameBeside: Boolean, badgeOnPrint: Boolean, showPlate: Boolean, stand: Boolean, foot: Float, alone: Boolean
) {
    // (Update 332: the games rolling in after "Who's playing?" — Rollout; nothing while it isn't running.)
    @Suppress("NAME_SHADOWING") val modifier = modifier.rolloutItem()
    val titles = LocalTitleOptions.current
    EnsureUserCovers() // (Update 235, #24: the covers you picked — typedArtFor / CaseArt put them in the case, not the scan)
    val k = g.stableKey
    val o = c.state.artOverrides[k]
    val a = c.art[k]
    val cover = o?.cover ?: a?.gridUrl
    val shape = uiRounded(corner)
    val lit = focused && fx != null
    if (square || wide) {
        // (810, D451: a picture that failed to load counts as none - StyleArtFailed)
        val url = (if (wide) c.wide(g) else cover ?: c.wide(g))?.takeUnless { StyleArtFailed.has(it) }
        // (Update 113: the game you're on reports where it is, so the game window grows out of it.)
        val lane = rememberBadgeLane() // (676a: the tile's badges never overlap - BadgeLane.kt)
        // (866: a cover-only game's square tile takes its cover's shape instead of a ground beside it)
        val coverOnly = url != null && !wide && url == cover && c.wide(g) == cover && ArtFallback.automatic()
        androidx.compose.foundation.layout.BoxWithConstraints(modifier.coverShape(if (coverOnly) wholeShape(url) else null, up = 0.5f).gameOrigin(k, k == c.game?.stableKey).then(if (lit) Modifier.styleFocus(true, corner, { fx?.value ?: 0f }, ring, outline, focusAlpha) else Modifier).qaLitGame(lit, g).clip(shape).background(placeholderBrush(g.hue)).badgeTile(lane, LocalBadgeOverlayBottom.current)) {
            // (801, D418 - the owner's choice 1 Dec, "More room": the 800 small plate (3 dp, 7.5 sp) still left the name only the room
            // under the console badge's band - two lines at x1.3 on the KONKR's ~48 dp Twin tile. A small square tile WITHOUT art
            // drops the console badge, so its name has the whole tile (no band); the Open bar and the game window name the game and
            // its console. Tiles with art, apps and bigger tiles exactly as before.)
            // (802, D418 - the 801 re-run, KONKR x1.3: no change on the device - the Twin tray lays its tiles out at ~56-65 dp and
            // draws the whole tray scaled to fit (TwinScreens), so the size test never fired. The tray says so: smallTile.)
            val noArt = url == null && g.sourceType != com.shelf.launcher.data.SourceType.APP
            // (808, D445 - KONKR x1.3 on 806: Channel with its bar, Bar and Hero tiles - the plate under the console badge's band had one
            // line left, 'Pokemon Emerald' / 'Shadow Of The Colossus' faded at the edge. The owner's "More room" (801) for every no-art
            // tile whose name can't be shown whole under the band at the readable minimum: it drops the badge and corner chips too.
            // Decided while the tile is measured - never a frame with the badge first.)
            val plateMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
            val plateStyle = androidx.compose.material3.LocalTextStyle.current
            val dens = androidx.compose.ui.platform.LocalDensity.current
            val plateName = titles.display(g.name)
            val needRoom = noArt && !smallTile && androidx.compose.runtime.remember(plateName, maxWidth, maxHeight, plateStyle, dens) {
                !namePlateFitsUnderBand(plateName, maxWidth, maxHeight, plateMeasurer, plateStyle, dens,
                    com.shelf.launcher.data.Features.consoleBadges.value)
            }
            val nameShare = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
            val roomy = noArt && (smallTile || namePlateRoomy(true, minOf(maxWidth, maxHeight)) || needRoom)
            when {
                // (Update 202: a cover with its file's flat strips trimmed — TrimMargins.kt; Crop fills the tile.)
                // (777, Missing wide artwork › Automatic: a wide slot with only the portrait cover shows it whole over its soft copy.)
                url != null && ArtFallback.coverInWide(ArtFallback.automatic(), url, cover, if (wide) 2f else 1f) ->
                    CoverInWideSlot(cover!!, g.name, Modifier.fillMaxSize(), request = rememberStyleArtRequest(cover, trim = true), tile = true) // (779: presented where there is room, else top crop)
                // (812, Automatic: a cover-only game's square tile - the Hub's big tile, Resume, Twin icons - shows the cover whole over its own
                // soft colours where the square crop would cut more than 16 %; games with wide / hero art crop their cover as before)
                url != null && coverOnly -> // (c.wide falls back to the cover: no wide / hero art)
                    SmartArt(url, g.name, Modifier.fillMaxSize().pixelArtwork(), request = rememberStyleArtRequest(url, trim = true), onError = { StyleArtFailed.note(url) }, tile = true, well = Color.Transparent /* (888, D884: a waiting tile shows its own colour, not black) */, maxCrop = ArtFallback.tileCut())
                url != null -> SlotImage(rememberStyleArtRequest(url, trim = url == cover), g.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().pixelArtwork(),
                    onError = { StyleArtFailed.note(url) }) // (Update 156: StyleArtRequests.kt)
                g.sourceType == com.shelf.launcher.data.SourceType.APP -> AppIconArt(g.packageName, wide = wide, modifier = Modifier.fillMaxSize())
                // (809, D445: a picture too small for the whole name, whose name stands whole beside it - no faded slice)
                // (829: and any small thumb with its name beside it - Twin desk's list repeated the name in 7 sp over the console's picture)
                nameBeside && ArtFallback.automatic() && minOf(maxWidth, maxHeight) < 72.dp -> NoArtThumb(g)
                nameBeside && roomy && androidx.compose.runtime.remember(plateName, maxWidth, maxHeight, plateStyle, dens) {
                    !namePlateFitsUnderBand(plateName, maxWidth, maxHeight, plateMeasurer, plateStyle, dens, badges = false, tiny = true)
                } -> {
                    // (811, Smart Artwork - Automatic: the tile too small for a name, whose title stands beside it (Twin desk's list,
                    // Library rows), shows the console's plate with its logo instead of an empty hue square)
                    NoArtThumb(g)
                }
                // (777, Automatic: a wide slot with no picture at all gets the calm plate in the game's hue under its name.)
                wide && ArtFallback.automatic() -> {
                    NoArtCover(g, titles.display(g.name).takeIf { showPlate }, lane = if (roomy) null else lane, badge = !roomy, small = roomy, nameShare = nameShare)
                }
                // (829: no name on the tile - its console, not an empty plate)
                !showPlate -> NoArtThumb(g)
                // (811, Smart Artwork - Automatic: every coverless tile, square too, stands on its console's plate under its name -
                // one look across tiles, cards and lists; 829: with the console's picture; As designed: the hue placeholder as before)
                ArtFallback.automatic() -> NoArtCover(g, titles.display(g.name), lane = if (roomy) null else lane, badge = !roomy, small = roomy, nameShare = nameShare)
                else -> StyleNamePlate(titles.display(g.name), lane = if (roomy) null else lane, small = roomy)
            }
            // (884, D869: on a drawn cover too)
            AwardOnCover(k, focused, corner, if (lit) outline else 0.dp, shine = focused) // (881, D850)
            // Update 115: the console's badge.
            androidx.compose.runtime.CompositionLocalProvider(LocalBadgeLane provides lane) {
                // (874, D831: a square or landscape cover shown whole on a wide tile reaches the long badge's place - its short form there)
                val coverBeside = wide && url != null && ArtFallback.coverInWide(ArtFallback.automatic(), url, cover, 2f) && (CoverAspects.rawOf(cover) ?: 0f) > 0.9f
                if (!roomy) ConsoleBadge(g.platform, badgeAutoAt(!wide && url != null && url == cover), g.packageName, compact = coverBeside)
                // (804, D418 follow-up - RP Classic pop10 on 803: on the focused Twin icons / Twin desk tile without art the
                // achievement chip ('40%') now sat on the name the roomy plate spreads over the whole tile (badgecheck "PROGRESS
                // covers text", popclip home overlap). A roomy tile keeps no corner chips at all - the game window shows the progress.)
                if (!roomy) StyleProgressChip(c, g, nameShare = if (noArt) nameShare.floatValue else 0f, wide = wide || noArt, cover = !wide && url != null && url == cover)
                if (!roomy) StyleMetacriticChip(c, g)
            }
        }
        return
    }
    // Update 113, Spines look: the game as its spine.
    if (spinesOn(c.type)) {
        // (821, D531: the frame is on the spine itself - it was as wide as a cover round a thin spine on Library, Circuit board,
        // Consoles and the Cube, whose places are wider than a spine.)
        Box(modifier.gameOrigin(k, k == c.game?.stableKey).qaLitGame(lit, g)) {
            GameSpine(g, c.state.physicalMedia[k], Modifier.fillMaxSize(), fit = true,
                body = if (lit) Modifier.styleFocus(true, corner, { fx?.value ?: 0f }, ring, outline, focusAlpha) else Modifier)
        }
        return
    }
    val hiddenMedia = LocalHiddenMedia.current
    val gArt = artForGame(c.type, g.platform, hiddenMedia, c.mixed, gameKey = g.stableKey)
    val typed = typedArtFor(gArt, c.state.physicalMedia[k], c.state.screenshots[k], g.platform, k)
    // (Update 205: the drawn piece wears its real label scan when it has one.)
    val labelScan = if (typed == null) drawnLabelScan(c.state.physicalMedia[k], g.platform) else null
    val url = cardArtUrl(gArt, false, cover, o?.wide ?: a?.wideGridUrl, o?.hero ?: a?.heroUrl, typed)?.takeUnless { StyleArtFailed.has(it) } // (810, D451)
    val free = isFreeMedia(gArt, g.platform) || (drawnMediaWanted(gArt, typed, g.platform) && MediaShell.of(g.platform) != null)
    val pick = if (drawnMediaWanted(gArt, typed, g.platform)) mediaFor(g.platform, c.mixed, c.type == CardArtType.DISC, gameKey = g.stableKey) else null
    val box3d = if (gArt == CardArtType.CASE) caseMarker(g.platform) else null
    // Update 173: an app without art wears its icon on its cartridge's label / case front (the window stayed black).
    val appIcon = if (url == null && cover == null && g.sourceType == com.shelf.launcher.data.SourceType.APP && (pick != null || box3d != null)) {
        rememberOwnAppIcon(g.packageName)?.let { androidx.compose.runtime.remember(it) { it.asAndroidBitmap() } }
    } else null
    // Free-standing media get the pool of light under them, never a frame round their slot.
    val fxMod = if (!lit) Modifier else if (free) Modifier.mediaFloorGlow(true, ring) else Modifier.styleFocus(true, corner, { fx?.value ?: 0f }, ring, outline, focusAlpha)
    // (866: a flat cover's card takes the cover's own shape - its frame, glow and badges with it)
    val flat = url != null && url == cover && pick == null && box3d == null && realScanOf(gArt, typed, g.platform) == null &&
        !ArtFallback.coverInWide(ArtFallback.automatic(), url, cover, styleAspect(c.type))
    val here = modifier.coverShape(if (flat) wholeShape(url, alone) else null, up = foot).gameOrigin(k, k == c.game?.stableKey).qaLitGame(lit, g) // (777b: the walk reads which game is lit)
    val lane = rememberBadgeLane() // (676a: BadgeLane.kt)
    // (821, D530: on a layout with a floor the piece is lowered onto it, its badges with it)
    val floor = if (stand && free) Modifier.graphicsLayer { translationY = lane.footGap.toFloat() } else Modifier
    val tileMod = (if (free) here.then(fxMod).then(floor) else here.then(fxMod).clip(shape).background(placeholderBrush(g.hue))).badgeTile(lane, LocalBadgeOverlayBottom.current)
    // (809, D445 - the cloud plate check (PlateRule809RoboTest) on Library RP Classic x1.3: 808's room for a no-art name reached only
    // the square / wide tiles; a card (cover-shaped) with only its name kept the console badge's band and faded 'Castlevania: Symph'
    // in one line of a 65 x 85 dp card. The same rule here: a plain no-art card whose name can't be shown whole under the band at the
    // readable minimum drops the badge and corner chips and gives the name the whole card; one too small even for that, with the
    // name whole beside it (nameBeside), shows no name text. Media, cases, scans, covers and apps exactly as before.)
    if (pick == null && box3d == null && realScanOf(gArt, typed, g.platform) == null && url == null && g.sourceType != com.shelf.launcher.data.SourceType.APP) {
        androidx.compose.foundation.layout.BoxWithConstraints(tileMod) {
            val plateMeasurer = androidx.compose.ui.text.rememberTextMeasurer()
            val plateStyle = androidx.compose.material3.LocalTextStyle.current
            val dens = androidx.compose.ui.platform.LocalDensity.current
            val plateName = titles.display(g.name)
            val badges = com.shelf.launcher.data.Features.consoleBadges.value
            val roomy = androidx.compose.runtime.remember(plateName, maxWidth, maxHeight, plateStyle, dens, badges) {
                !namePlateFitsUnderBand(plateName, maxWidth, maxHeight, plateMeasurer, plateStyle, dens, badges)
            }
            // (829: and any small card with its name beside or under it - the console alone, as the square tiles above)
            val none = nameBeside && ArtFallback.automatic() && minOf(maxWidth, maxHeight) < 72.dp || nameBeside && roomy && androidx.compose.runtime.remember(plateName, maxWidth, maxHeight, plateStyle, dens) {
                !namePlateFitsUnderBand(plateName, maxWidth, maxHeight, plateMeasurer, plateStyle, dens, badges = false, tiny = true)
            }
            // (777 / merge with 809-810: a landscape card with no picture at all, Missing wide artwork › Automatic - the calm console plate
            // under the name; the no-art cards are handled here since 809, so the plate moved here from the card path below)
            // (811: also a card too small for a name whose title stands beside it - the plate with the console's logo, not an empty square)
            // (811: every coverless card under Automatic - the logo only where no name is printed over it)
            // (829: the console's picture with the name - NoArtCover.kt)
            val nameShare = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
            NoArtCover(g, plateName.takeIf { !none && showPlate }, lane = if (roomy) null else lane, badge = !roomy, small = roomy, nameShare = nameShare)
            AwardOnCover(k, focused, corner, if (lit) outline else 0.dp, shine = focused) // (884, D869)
            if (!roomy) androidx.compose.runtime.CompositionLocalProvider(LocalBadgeLane provides lane) {
                ConsoleBadge(g.platform, packageName = g.packageName)
                StyleProgressChip(c, g, nameShare = nameShare.floatValue, wide = true)
                StyleMetacriticChip(c, g)
            }
        }
        return
    }
    Box(tileMod) {
        when {
            pick != null -> MediaFocus(g.stableKey == c.game?.stableKey) { PhysicalMedia(pick.shell, labelScan ?: url ?: appIcon, Modifier.fillMaxSize().padding(4.dp).awardShine(k, focused), platform = pick.platform, labelIsScan = labelScan != null || (typed != null && url == typed), caseCover = cover ?: appIcon, title = g.name) }
            box3d != null -> MediaFocus(g.stableKey == c.game?.stableKey) { CaseArt(
                g.platform, cover ?: appIcon, typed, Modifier.fillMaxSize().padding(2.dp).awardShine(k, focused), title = gameDisplayName(g.name),
                caseModifier = Modifier.laneArt(lane).then(if (!focused) Modifier else if (focusAlpha == null) Modifier.border(2.dp, ring, RoundedCornerShape(2.dp)) else Modifier.fadeBorder(2.dp, ring, RoundedCornerShape(2.dp), focusAlpha)),
                // (Update 240, #27/#58: the game and its scans, so a box whose template lies on its back (N64 / SNES) stands as its real 3D case when turned to its spine.)
                spine = BoxTexture.realSpine(c.state.physicalMedia[k], g.platform), game = g, physical = c.state.physicalMedia[k]
            ) }
            // Update 129: "Real discs": the game's own scan, standing free.
            realScanOf(gArt, typed, g.platform) != null -> MediaFocus(g.stableKey == c.game?.stableKey) {
                RealMediaPicture(typed!!, mediaRound(g.platform), Modifier.fillMaxSize().padding(4.dp).awardShine(k, focused), platform = g.platform, gameKey = k)
            }
            // (Update 202: a cover with its file's flat strips trimmed — TrimMargins.kt; Crop fills the card.)
            // (777, Missing wide artwork › Automatic: a landscape card with only the portrait cover shows it whole over its soft copy.)
            url != null && ArtFallback.coverInWide(ArtFallback.automatic(), url, cover, styleAspect(c.type)) ->
                CoverInWideSlot(cover!!, g.name, Modifier.fillMaxSize(), request = rememberStyleArtRequest(cover, trim = true), tile = true) // (779: presented where there is room, else top crop)
            // (853, Whole covers: a cover of another shape than the card - square ones in tall cards lost the sides of their title)
            url != null && url == cover && (alone || ArtFallback.wholeCovers()) -> WholeCover(url, g.name, rememberStyleArtRequest(url, trim = true), onError = { StyleArtFailed.note(url) })
            url != null -> SlotImage(rememberStyleArtRequest(url, trim = url == cover), g.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().pixelArtwork(),
                onError = { StyleArtFailed.note(url) }) // (Update 156: StyleArtRequests.kt)
            g.sourceType == com.shelf.launcher.data.SourceType.APP -> AppIconArt(g.packageName, wide = styleAspect(c.type) > 1f, modifier = Modifier.fillMaxSize())
            styleAspect(c.type) > 1f && ArtFallback.automatic() -> { MissingArtPlate(g.platform, g.hue, Modifier.fillMaxSize(), logo = false); StyleNamePlate(titles.display(g.name), lane = lane) }
            else -> StyleNamePlate(titles.display(g.name), lane = lane)
        }
        if (!free) AwardOnCover(k, focused, corner, if (lit) outline else 0.dp, shine = focused) // (881, D850)
        // (821, D529: where the piece really stands, for its badges)
        if (pick != null) LanePickArt(lane, pick, Modifier.matchParentSize().padding(4.dp))
        else if (box3d == null && realScanOf(gArt, typed, g.platform) != null) LaneScanArt(lane, typed, g.platform, Modifier.matchParentSize().padding(4.dp))
        // Update 115: the console's badge (update 141: on every look, cartridges, discs and cases too).
        androidx.compose.runtime.CompositionLocalProvider(LocalBadgeLane provides lane) {
            // (821, D532: not on a case printing its console's band - 202's rule, which the Voltcap row, Tile home, Hero and Case
            // stacks already had; a layout drawn by StyleArt said the console twice)
            // (834, D604: nor over the first line of the name printed on a cartridge without a scan, where the caller names game and console right beside it)
            val printed = pick != null && labelScan == null && url == null && appIcon == null
            // (940: on a disc the badge lay over the title at its top - Pocket Quest, Pocket ribbon; at its foot, as on a cover)
            val round = !printed && if (pick != null) pickIsDisc(pick) else box3d == null && realScanOf(gArt, typed, g.platform) != null && mediaRound(g.platform)
            ConsoleBadge(g.platform, cornerAuto = badgeAutoAt(flat || round), packageName = g.packageName, onCase = box3d != null || printed && !badgeOnPrint)
            // (834, D604: a cartridge or disc without its scan has the game's name printed on it - a thin bar along the foot, not a chip over its lines)
            StyleProgressChip(c, g, printed = printed, cover = flat || round, round = round,
                wide = !round && (styleAspect(c.type) > 1f || url == null || pick != null || box3d != null || realScanOf(gArt, typed, g.platform) != null))
            StyleMetacriticChip(c, g)
        }
    }
}

/** 0.6.17: the Metacritic score on the game you're on (Settings › Game look › Cards › Metacritic score), when it has one. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.StyleMetacriticChip(c: StyleCtx, g: Game) {
    if (!com.shelf.launcher.data.Features.metacriticChip.state.value || LocalArtMirror.current) return
    if (g.stableKey != c.game?.stableKey) return
    val score = metacriticScore(c.state.metadata[g.stableKey], g) ?: return
    val look = LocalCardLook.current
    val clash = achChipAlign(look.trophyCorner) == Alignment.BottomEnd
    // (849: under Automatic the count may have the foot's right end - the score takes its left one, off the title)
    val auto = com.shelf.launcher.data.Features.achPlace.state.value == com.shelf.launcher.data.Features.AchPlace.AUTO && look.achievementsOnCards && c.progress(g) != null
    val at = if (clash) Alignment.TopEnd else if (auto && look.trophyCorner == com.shelf.launcher.data.CardCorner.TOP_RIGHT) Alignment.BottomStart else Alignment.BottomEnd
    MetacriticChip(score, Modifier.align(at).padding(6.dp).laneBadge(LocalBadgeLane.current, BadgeKind.SCORE, at, 6.dp))
}

/**
 * Update 125: the achievement progress on the game you're on in every style home (the R1 Progress tile / Game row ›
 * progress bar switch it): a small bar with earned / total and the share, or the mastered trophy. Only on the game
 * you're on, so the rows stay clean; not on the Circuit board (its readout has the charge bar).
 */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.StyleProgressChip(c: StyleCtx, g: Game,
    /** 834: the share of the tile, from the left, where the name stands (a wide tile without art); the chip keeps to the rest. */
    nameShare: Float = 0f,
    /** 834: the game's name is printed on the piece itself. */
    printed: Boolean = false,
    /** 849: a landscape tile, or a piece standing free on its own (a case, cartridge, disc): the chip keeps its corner. */
    wide: Boolean = false,
    /** 867: the picture is the game's cover (its console badge may stand at the foot). */
    cover: Boolean = false,
    /** 940: a disc - its title stands at the top as a cover's does; the count keeps to the rim at its foot. */
    round: Boolean = false) {
    if (LocalArtMirror.current) return
    val look = LocalCardLook.current
    if (!look.achievementsOnCards) return
    // (849: a cover's title stands at its top - Automatic goes to the foot, unless a name lies there (Console hub, Channel) or the tile is a wide picture)
    val at = achChipAlign(look.trophyCorner, footFree = !wide && LocalBadgeOverlayBottom.current <= 0.dp) ?: return
    if (g.stableKey != c.game?.stableKey || c.state.appearance.homeLayout == com.shelf.launcher.data.HomeLayout.CIRCUIT) return
    val (earned, total) = c.progress(g) ?: return
    if (printed) { GameProgressChip(earned, total, Modifier.align(Alignment.BottomCenter), at = Alignment.BottomCenter, slim = true); return }
    if (nameShare > 0f) {
        // (under the picture: the console's badge has the tile's upper edge, and beside it there is no room for the chip)
        Box(Modifier.align(Alignment.BottomEnd).fillMaxWidth(1f - nameShare), contentAlignment = Alignment.BottomEnd) { GameProgressChip(earned, total, Modifier, at = Alignment.BottomEnd) }
        return
    }
    val beside = badgeRoomBeside(cover, at)
    // (940: as tall and wide as the tile, like the console badge's own place - so it is measured after that badge and knows its width in the same frame)
    if (cover && !round && at == Alignment.BottomEnd && beside > 0.dp) Box(Modifier.matchParentSize()) { GameProgressChip(earned, total, Modifier.align(at), at = at, beside = beside, atFoot = true) }
    // (941, D1018: a small disc - Pocket Quest's strip - has no free corner: over its badge the count ended up on the title. The badge alone there, as on
    // the smallest covers; the game's line says the count. A bigger disc keeps it on the rim.)
    else if (cover && round && at == Alignment.BottomEnd && beside > 0.dp) androidx.compose.foundation.layout.BoxWithConstraints(Modifier.matchParentSize()) {
        if (countOnDisc(maxWidth.value)) GameProgressChip(earned, total, Modifier.align(at), at = at, beside = beside)
    }
    else GameProgressChip(earned, total, Modifier.align(at), at = at, beside = beside)
}

/** 941 (pure, dp): a disc this wide has room on its rim for the count over its console badge. */
internal fun countOnDisc(tile: Float): Boolean = tile >= 110f

/** Update 129: where the progress chip sits on a picture (R1 Achievements tile); null when it's off. */
internal fun achChipAlign(corner: com.shelf.launcher.data.CardCorner,
    /** 849: nothing else stands at the picture's foot, so Automatic may put the chip there, off the title. */
    footFree: Boolean = false): Alignment? = when (com.shelf.launcher.data.Features.achPlace.value) {
    com.shelf.launcher.data.Features.AchPlace.OFF -> null
    com.shelf.launcher.data.Features.AchPlace.ABOVE -> Alignment.TopCenter
    com.shelf.launcher.data.Features.AchPlace.NAME -> Alignment.BottomStart
    com.shelf.launcher.data.Features.AchPlace.UNDER -> Alignment.BottomCenter
    com.shelf.launcher.data.Features.AchPlace.CORNER, com.shelf.launcher.data.Features.AchPlace.AUTO ->
        when (com.shelf.launcher.data.Features.achCorner(com.shelf.launcher.data.Features.achPlace.value, corner, footFree)) {
        com.shelf.launcher.data.CardCorner.TOP_LEFT -> Alignment.TopStart
        com.shelf.launcher.data.CardCorner.TOP_RIGHT -> Alignment.TopEnd
        com.shelf.launcher.data.CardCorner.BOTTOM_LEFT -> Alignment.BottomStart
        com.shelf.launcher.data.CardCorner.BOTTOM_RIGHT -> Alignment.BottomEnd
    }
}

/** 940: how the count stands beside the console badge at a small cover's foot. */
internal enum class FootCount { PILL, BAR, NONE }

/** 940 (pure, dp): a [tile] wide cover whose badge takes [taken] at its foot; the count's words need [need] and 10 round them at the least. */
internal fun footCount(tile: Float, taken: Float, need: Float, mastered: Boolean): FootCount = when {
    need + 10f <= tile - taken -> FootCount.PILL
    !mastered && tile - taken - 5f >= 12f -> FootCount.BAR
    else -> FootCount.NONE
}

/** Update 125: the small progress chip (bar, earned / total and share — or the mastered trophy), for any layout. */
@Composable
internal fun GameProgressChip(earned: Int, total: Int, modifier: Modifier = Modifier,
    /** 676a: the corner [modifier] aligns it to, and the tile's badge lane (BadgeLane.kt): it keeps clear of the console badge. */
    at: Alignment? = null, lane: BadgeLane? = LocalBadgeLane.current,
    /** 834: a piece with the name printed on it, down to its foot: the bar alone, along that foot. */
    slim: Boolean = false,
    /** 867: the width something beside it takes (a console badge at the foot): the short form where the long one wouldn't fit. */
    beside: Dp = 0.dp,
    /** 940: a cover with its console badge at the foot too: the count beside that badge, else a thin bar there - never up on the title. */
    atFoot: Boolean = false) {
    val inLane = if (at != null) lane else null
    if (total <= 0) return
    val mastered = earned >= total
    val pct = (earned * 100f / total).roundToInt()
    // Update 136: on a narrow card the chip keeps to what fits — the trophy alone, or earned / total without the bar
    // (the word was cut to "MASTE" on the Dashboard's covers).
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
    val chipW = maxWidth
    // (672c, KONKR x1.3 Cube menu Classic (k673a): on a 43 dp card "80%" at the larger text needed 46 dp with the chip's
    // margins and was cut by the card's edge ("80⁹"). The words are measured at the size they are drawn (the text scale
    // included); a chip that wouldn't fit keeps its words and gives up margin instead (2 + 4 dp a side, not 5 + 7); on a
    // card too narrow even for that, the chip is the bar alone - the count is on the window and the game's line.)
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val dens = androidx.compose.ui.platform.LocalDensity.current
    // (940: measured and drawn in one and the same type - Hero tiles' looser letters made the pill wider than it was counted)
    val chipStyle = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp,
        lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified)
    fun wordW(t: String): androidx.compose.ui.unit.Dp = with(dens) { measurer.measure(t, chipStyle, maxLines = 1, softWrap = false).size.width.toDp() }
    val count = "$earned/$total"
    // (940: on the small covers of Hero tiles, the Icon bar, the Dashboard, Twin icons... the count found no room beside the console badge and
    // stood on the game's title. The badge is measured before the count: what it really takes, not a guess.)
    val console = remember(inLane) { androidx.compose.runtime.derivedStateOf { inLane?.boxes?.get(BadgeKind.CONSOLE) } }.value
    val drawScale = LocalBadgeDrawScale.current
    val foot = console.takeIf { atFoot && beside > 0.dp }
    @Suppress("NAME_SHADOWING") val beside = if (foot == null) beside else with(dens) { (foot.mx + foot.w + foot.reach + laneGapPx(BADGE_GAP.toPx(), drawScale)).toDp() + 1.dp /* rounding */ }
    // (676a, RP Nova x1.3 Grid n676x13: "6/10 · 60%" was cut inside its own pill - the full form was estimated at its words +
    // 66 dp and needs its words + the bar (34) + the tick (9) + its padding (14) + its margin (10) = + 67 dp, so on a 116 dp
    // card the "%" was clipped. The full form only where it fits with that real width and a little room; else the compact one.)
    // (676x, Nova x1.3 Blades v676x13: the full form chosen with 2 dp too little - "%" cut by 5 px. A little more room asked.)
    val compact = maxWidth - beside < 112.dp || (!mastered && wordW("$count · $pct%") + 67.dp + 8.dp > chipW - beside)
    val word = if (mastered) "" else if (!compact) "$count · $pct%" else if (wordW(count) + 24.dp <= chipW) count else "$pct%"
    val need = if (mastered) (if (compact) 14.dp else 16.dp + wordW("MASTERED")) else wordW(word) + (if (compact) 0.dp else 42.dp)
    val tight = need + 24.dp > chipW - (if (foot == null) 0.dp else beside)
    if (foot != null && compact) when (footCount(chipW.value, beside.value, need.value, mastered)) {
        FootCount.PILL -> Unit
        // (no room for a bar either: the badge alone - the game's line and its window say the count)
        FootCount.NONE -> return@BoxWithConstraints
        FootCount.BAR -> {
            val my = with(dens) { (foot.my + foot.h / 2).toDp() } - 2.dp
            Box(Modifier.padding(horizontal = 5.dp, vertical = my).laneBadge(inLane, BadgeKind.PROGRESS, at ?: Alignment.BottomEnd, 5.dp, my)
                .width(chipW - beside - 5.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.Black.copy(alpha = 0.62f))) {
                Box(Modifier.fillMaxWidth(earned.toFloat() / total).fillMaxHeight().background(ShelfTheme.accent))
            }
            return@BoxWithConstraints
        }
    }
    val barOnly = !mastered && (slim || compact && need + 12.dp > chipW)
    if (barOnly) {
        Box(Modifier.padding(horizontal = 4.dp, vertical = 5.dp).laneBadge(inLane, BadgeKind.PROGRESS, at ?: Alignment.TopEnd, 4.dp, 5.dp).width((chipW - 8.dp).coerceAtLeast(8.dp)).height(4.dp).clip(RoundedCornerShape(2.dp))
            .background(Color.Black.copy(alpha = 0.62f))) {
            Box(Modifier.fillMaxWidth(earned.toFloat() / total).fillMaxHeight().background(ShelfTheme.accent))
        }
        return@BoxWithConstraints
    }
    Row(
        Modifier.padding(if (tight) 2.dp else 5.dp).laneBadge(inLane, BadgeKind.PROGRESS, at ?: Alignment.TopEnd, if (tight) 2.dp else 5.dp)
            .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.62f)).padding(horizontal = if (tight) 4.dp else 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mastered) {
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.EmojiEvents, "Mastered", tint = com.shelf.launcher.ui.theme.Ds.gold, modifier = Modifier.size(if (compact) 14.dp else 12.dp))
            if (!compact) {
                Spacer(Modifier.width(4.dp))
                Text("MASTERED", color = com.shelf.launcher.ui.theme.Ds.gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        } else {
            if (!compact) {
                Box(Modifier.width(34.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.25f))) {
                    Box(Modifier.fillMaxWidth(earned.toFloat() / total).fillMaxHeight().background(ShelfTheme.accent))
                }
                // Update 151: a small upright tick between the bar and "0/69", so they read as two parts.
                ProgressTick()
            }
            // (0.6.17: on the smallest pictures — Twin icons, Pocket Quest's strip — "107/155" was cut to "107/1": the
            // share alone there. 672c: chosen by the words' measured width above, not 6 dp a letter.)
            // (676a: never clipped - a word that still ends up a hair too wide steps its size down, rule 11.)
            Text(word, color = Color.White, style = chipStyle, maxLines = 1, softWrap = false,
                autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(minFontSize = com.shelf.launcher.ui.fitMin(10.sp), maxFontSize = 10.sp))
        }
    }
    }
}

/** The game's name in the middle of a card that has no picture yet. */
@Composable
internal fun StyleNamePlate(name: String, color: Color = Color.White.copy(alpha = 0.92f), lane: BadgeLane? = LocalBadgeLane.current,
    /** 802 (D418): the caller knows the tile is drawn small - the tiny plate's margin and floor whatever its laid-out size. */
    small: Boolean = false) {
    // (800, D418 - KONKR Twin icons x1.3: a 49 dp tile left the name 56 x 26 px inside its 6 dp padding and the console band - one
    // line at the 10 sp minimum, 'Mario K' / 'Pokem' faded at the edge. A tile under 56 dp keeps 3 dp and may go to 7.5 sp (9.75 sp
    // at x1.3) - two whole lines; bigger tiles exactly as before.)
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().semantics { this[QaClip.Plate] = true }) { // (800, D442: QA dumps only)
    val tiny = small || namePlateTiny(maxWidth)
    // (812, D445: a tiny plate's margin 2 dp at the sides, 1 dp top and bottom, its lines 1.1 em apart - a 35-letter name holds 4 whole
    // lines on a 40 dp tile)
    val plateLh = androidx.compose.ui.unit.TextUnit(if (tiny) NAME_PLATE_TINY_LH else 1.167f, androidx.compose.ui.unit.TextUnitType.Em)
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = if (tiny) 2.dp else 6.dp, vertical = if (tiny) 1.dp else 6.dp), contentAlignment = Alignment.Center) {
        // (676z, Nova x1.3 badge review: a narrow coverless card broke its name inside a word - "Coloss / us". The size steps
        // down until the longest word fits on a line (to the readable minimum; past it the name slides - FullText).)
        val measurer = androidx.compose.ui.text.rememberTextMeasurer()
        val style = androidx.compose.material3.LocalTextStyle.current
        val avail = constraints.maxWidth
        // (676z, Nova badge review + badgecheck "covers text": the console badge sat over the plate's first line on ~20 layouts
        // (Bar, Chan, Cross, Hero tiles, Library, Cube, Twin...). On a card with a badge lane the plate leaves the console's
        // band free - the same sums as ConsoleBadge (tile x 0.13, 11..20 dp) x (pill 1.15 + margins 0.6), at its corner.)
        val tileW = maxWidth + if (tiny) 4.dp else 12.dp
        val consoleCorner = badgeCornerOr(Alignment.TopStart)
        val band = if (lane != null && com.shelf.launcher.data.Features.consoleBadges.state.value && tileW >= 44.dp)
            (tileW * 0.13f).coerceIn(11.dp, 20.dp) * (BadgeLogos.ART_PILL + 0.6f) - 6.dp else 0.dp
        val atTop = consoleCorner == Alignment.TopStart || consoleCorner == Alignment.TopEnd || consoleCorner == Alignment.TopCenter
        // (795, D418 - KONKR Twin icons x1.0: 'Shadow Of The Colossus' took 3 lines (54 px) in the 45 px under the console band - its
        // last line cut at the tile's edge. The size also steps down until the whole name fits the height left, to the readable minimum.)
        val availH = if (constraints.hasBoundedHeight) constraints.maxHeight - with(androidx.compose.ui.platform.LocalDensity.current) { band.coerceAtLeast(0.dp).roundToPx() } else Int.MAX_VALUE
        val fontScale = androidx.compose.ui.platform.LocalDensity.current.fontScale
        val asked = listOf(name, avail, availH, style, fontScale, androidx.compose.ui.platform.LocalDensity.current.density, tiny, plateLh)
        val size = remember(asked) { plateSizes.get(asked) ?: run {
            val longest = name.split(' ').maxByOrNull { it.length }.orEmpty()
            val min = if (tiny) tinyPlateMin(fontScale) else fitMin(12.sp).value
            var sp = 12f
            while (sp > min && avail > 0 &&
                measurer.measure(longest, style.copy(fontSize = sp.sp), maxLines = 1, softWrap = false).size.width > avail) sp -= 0.5f
            fun lh(s: Float) = style.copy(fontSize = s.sp, lineHeight = plateLh)
            // (835, D614 - Twin icons x1.3: "Pokemon Mystery Dungeon: Explorers of Sky" needs five lines; the measure stopped at four, found they
            // fit at 8.5 sp and left one faded "Pokemon" - with every line counted it steps down to where all five stand.)
            while (sp > min && avail > 0 && availH > 0 && availH != Int.MAX_VALUE &&
                measurer.measure(name, lh(sp), maxLines = NAME_PLATE_LINES, constraints = androidx.compose.ui.unit.Constraints(maxWidth = avail)).let { it.size.height > availH || it.hasVisualOverflow }) sp -= 0.5f
            // (797, D414 / D418 - RP Classic Bar x1.3 / KONKR Twin icons: even at the readable minimum the name needed 3 lines (105 px)
            // where the tile left 57 - the last lines were cut. Only the lines the height holds: the still text then condenses / fades
            // its end inside them, never a line cut through.)
            // (812, D445: up to NAME_PLATE_LINES where the tile's height holds them; counted by measuring that many real lines - one
            // line's height times n came out a line more than FullText then reserved (RP Classic x1.3: 4 lines in a 34 dp plate))
            val lines = if (availH == Int.MAX_VALUE || availH <= 0) 4 else
                (NAME_PLATE_LINES downTo 1).firstOrNull { n -> measurer.measure(List(n) { "Ag" }.joinToString("\n"), lh(sp), maxLines = n, softWrap = false).size.height <= availH } ?: 1
            (sp.sp to lines).also { plateSizes.put(asked, it) }
        } }
        FullText(
            name, color = color, fontSize = size.first, lineHeight = plateLh,
            textAlign = TextAlign.Center, maxLines = size.second,
            // (810, D445 - KONKR Bar x1.0 / x1.3, RP Bar x1.3, Circuit x1.3: on a 40-50 dp tile 'SmackDown', 'Colossus', 'Dragonfly',
            // 'Superstar' needed more than the 0.78 condensing at the tiny floor and faded - an unselected tile with no title beside
            // it. The tiny plate's still text condenses further, and at x1.3 its floor steps a little lower - tinyPlateMin.)
            stillMin = if (tiny) NAME_PLATE_TINY_CONDENSE else STILL_CONDENSE_MIN,
            // (778, owner - unusual names on Night / Bar: "Supercalifragilistic…", "NieR:Automata™" broke inside the word on a
            // coverless card. Words whole, as D405's card captions: a word that can't fit at the readable size is drawn still and
            // a little condensed, else on one line with a soft fade - the layout's own name line shows the whole title.)
            wholeWords = true, still = true,
            // (676e: in the band the card's badges leave free - BadgeLane.kt laneContent)
            modifier = Modifier.padding(top = if (atTop) band.coerceAtLeast(0.dp) else 0.dp, bottom = if (!atTop) band.coerceAtLeast(0.dp) else 0.dp)
                .laneContent(lane, if (tiny) 2.dp else 6.dp, shiftY = if (atTop) band.coerceAtLeast(0.dp) else 0.dp)
        )
    }
    }
}

/** 909: the sizes worked out for the names on tiles, kept for the way back (a dozen measurements each). */
private val plateSizes = android.util.LruCache<List<Any?>, Pair<androidx.compose.ui.unit.TextUnit, Int>>(600)

/**
 * 808 (D445): whether [name] fits a no-art tile of [tileW] x [tileH] under the console badge's band - the plate's own sums (6 dp margin,
 * the band from StyleNamePlate, the readable minimum fitMin(12 sp), up to 4 lines, words whole). False = the name would fade at the edge:
 * the tile takes the roomy plate (no badge, no corner chips). 809: also cards (StyleArt's cover-shaped path); without a band (badges
 * off, a tile under 44 dp) the name is measured with no band; [tiny] measures the roomy plate itself (no band, 3 dp, 7.5 sp).
 */
internal fun namePlateFitsUnderBand(
    name: String, tileW: androidx.compose.ui.unit.Dp, tileH: androidx.compose.ui.unit.Dp,
    measurer: androidx.compose.ui.text.TextMeasurer, style: androidx.compose.ui.text.TextStyle,
    density: androidx.compose.ui.unit.Density, badges: Boolean,
    /** 809: the roomy plate's sums instead - no band, 3 dp margin, the tiny floor ([NAME_PLATE_TINY_MIN]); with [badges] false. */
    tiny: Boolean = false
): Boolean {
    if (tileW.value <= 0f || tileH.value <= 0f || name.isBlank()) return true // (not measured yet)
    // (809: with no band - console badges off, or a tile under 44 dp, as StyleNamePlate - the name is still measured: one that can't
    // be shown whole at the floor takes the roomy plate too)
    val band = if (tiny || !badges || tileW < 44.dp) 0.dp else (tileW * 0.13f).coerceIn(11.dp, 20.dp) * (BadgeLogos.ART_PILL + 0.6f) - 6.dp
    val margin = if (tiny) 4.dp else 12.dp
    val availW = with(density) { (tileW - margin).roundToPx() }
    // (835, D613 - Channel x1.3: three lines of 68.25 px counted as whole in 68 where the plate's own rounding left 68 - and the name stood
    // there as one faded line. One px spare: what counts as whole here is whole there.)
    val availH = with(density) { (tileH - (if (tiny) 2.dp else margin) - band.coerceAtLeast(0.dp)).roundToPx() } - 1
    if (availW <= 0 || availH <= 0) return false
    val st = style.copy(fontSize = if (tiny) NAME_PLATE_TINY_MIN.sp else fitMin(12.sp), lineHeight = androidx.compose.ui.unit.TextUnit(if (tiny) NAME_PLATE_TINY_LH else 1.167f, androidx.compose.ui.unit.TextUnitType.Em))
    val longest = name.split(' ').maxByOrNull { it.length }.orEmpty()
    if (measurer.measure(longest, st, maxLines = 1, softWrap = false).size.width > availW) return false
    val r = measurer.measure(name, st, maxLines = 4, constraints = androidx.compose.ui.unit.Constraints(maxWidth = availW))
    return !r.hasVisualOverflow && r.size.height <= availH
}

/**
 * 810 (D463, one shared rule): whether StyleArt draws [g]'s name on the tile's own picture - a square / wide tile with no art (not an
 * app): the name plate. A caption that repeats the name over or under such a tile is a duplicate (Channel's focused plate, the Hub's
 * focused caption, Live tiles' names, Twin showcase's top panel showed it twice); callers leave theirs out then.
 */
internal fun StyleCtx.nameOnPicture(g: Game, wide: Boolean): Boolean =
    g.sourceType != com.shelf.launcher.data.SourceType.APP && pictureMissing(if (wide) wide(g) else (cover(g) ?: wide(g)))

/**
 * 815 (pure, D491 - RP Classic on 812: Live / Channel / Hub showed a no-art name twice where the picture's link FAILED to load - StyleArt
 * draws the name plate for a failed link (810, StyleArtFailed) but this rule only asked whether a link existed, so the caption stayed
 * too): the tile shows no picture when there is no link or its link failed - the same test StyleArt uses.
 */
internal fun pictureMissing(url: String?, failed: (String) -> Boolean = { StyleArtFailed.has(it) }): Boolean = url == null || failed(url)

/** 800 (D418): a name plate on a tile under 56 dp is "tiny" - less padding, a smaller floor ([NAME_PLATE_TINY_MIN]). Pure. */
internal fun namePlateTiny(tileW: androidx.compose.ui.unit.Dp): Boolean = tileW < 56.dp

/** 801 (D418, owner "More room", pure): a square tile without art under 56 dp - its console badge stays out and its name plate
 *  takes the whole tile (no band); 0 = not measured yet. */
internal fun namePlateRoomy(noArt: Boolean, tile: androidx.compose.ui.unit.Dp): Boolean = noArt && tile.value > 0f && namePlateTiny(tile)

/** 800 (D418): the tiny plate's smallest size (sp) - 9.75 sp at x1.3, where these tiles get this small. */
internal const val NAME_PLATE_TINY_MIN = 7.5f

/** 812 (D445): a tiny plate's line spacing (em) - tighter than a roomy plate's 1.167. */
internal const val NAME_PLATE_TINY_LH = 1.1f

/** 812 (D445): the most lines a no-art name plate takes, where the tile's height holds them. */
internal const val NAME_PLATE_LINES = 5

/** 810 (D445): how far the tiny plate's still text may condense - a long single word on a 40 dp tile stays whole, still legible. */
internal const val NAME_PLATE_TINY_CONDENSE = 0.6f // (812: 0.66 -> 0.6, D445 - a 31 dp tile's "SmackDown")

/**
 * 810 (D445, pure): the tiny plate's floor (sp) at [fontScale]. At x1.0 [NAME_PLATE_TINY_MIN]; with larger text (x1.3) it may step
 * a little under 7.5 sp - never under 115 % of what x1.0 draws (8.6 dp at x1.3 against 7.5 dp), so a 40 dp tile's long word
 * ('SmackDown') stays whole instead of fading. Never under 6.5 sp.
 */
internal fun tinyPlateMin(fontScale: Float): Float =
    if (fontScale <= 1.05f) NAME_PLATE_TINY_MIN else maxOf(6.5f, minOf(NAME_PLATE_TINY_MIN, NAME_PLATE_TINY_MIN / fontScale * 1.15f))


/** A smooth 0 → 1 while [on] (the focus lift of a card). */
@Composable
internal fun styleLift(on: Boolean): Float = styleLiftState(on).value

/** 842 (D716): the lift as a State, for a layer to read while drawing: read in a row's loop it made every card in it again on each frame of a step. */
@Composable
internal fun styleLiftState(on: Boolean): androidx.compose.runtime.State<Float> {
    // Update 116: inside a part set to stay still, nothing lifts.
    if (LocalStillPart.current) return StillPulse(0f)
    // Update 112: how far the game you're on stands out (Home › Animations, per layout too): a share of the layout's own lift.
    MotionPrefs.observe()
    val pop = MotionPrefs.pop()
    return animateFloatAsState(if (on) pop else 0f, tween(if (on) 120 else 170), label = "styleLift")
}

/**
 * The style home for [layout]. Looks up box / disc / screenshot art round the game you're on when the
 * layout's card artwork needs it (like the grid does).
 */
@Composable
internal fun StyleHome(
    layout: HomeLayout,
    state: LauncherUiState,
    art: Map<String, GameArt>,
    shortcuts: List<HomeShortcut>,
    actions: StyleActions,
    modifier: Modifier = Modifier,
    statusInset: Dp = 0.dp
) {
    val titles = LocalTitleOptions.current
    val games = state.visibleGames
    val focus = state.focusedIndex.coerceIn(0, (games.size - 1).coerceAtLeast(0))
    val type = state.appearance.cardArtFor(layout)
    val mixed = remember(games) { mixedConsoles(games) }
    val stopsPair = remember(state.categoryOrder, state.availablePlatforms, state.collections, state.specialFilter, state.platformFilter, titles,
        com.shelf.launcher.data.CategoryTileOrder.version.value) { // (Update 219: your tile order, as styleStops uses it)
        styleStops(state, titles)
    }
    val label = state.specialFilter?.label ?: state.platformFilter?.let { titles.console(it) } ?: "All"
    val c = StyleCtx(state, games, focus, art, shortcuts, actions, type, mixed, stopsPair.first, stopsPair.second, label)
    val stillBox = remember { arrayOfNulls<StyleCtx>(1) }
    c.still = stillCtx(c, stillBox[0]).also { stillBox[0] = it }
    // (Update 147: the Disc station always shows discs, so it wants the disc scans whatever the game look is.)
    val needsLookup = type.wantsMedia() || type == CardArtType.SCREENSHOT || layout == HomeLayout.DISCS ||
        // (Update 330: Orbit deck draws each game's own disc when it has one.)
        (layout == HomeLayout.ORBIT && com.shelf.launcher.data.Features.odReal.state.value) ||
        // (and Memory card its own disc / cartridge for a game with no save icon or logo.)
        layout == HomeLayout.MEMCARD
    LaunchedEffect(focus, type, games.size) {
        if (!needsLookup) return@LaunchedEffect
        kotlinx.coroutines.delay(120)
        // Update 156: with Endless on, the games past the last one are the first ones again (and before the first, the
        // last ones): their scans are asked for too, so the games coming round have their art.
        val round = loopRowOn(c)
        for (i in ((focus - 3)..(focus + 8)).map { if (round) it.mod(games.size) else it }.distinct()) {
            val g = games.getOrNull(i) ?: continue
            if (type == CardArtType.SCREENSHOT) {
                if (!state.screenshots.containsKey(g.stableKey)) { actions.needMedia(g); kotlinx.coroutines.delay(90) }
            } else if (!state.physicalMedia.containsKey(g.stableKey)) { actions.needPhysical(g); kotlinx.coroutines.delay(90) }
        }
    }
    // Game shelf: the spines of the games around the one you're on (a whole shelf or two each way).
    if (layout == HomeLayout.SHELF) LaunchedEffect(focus, games.size) {
        kotlinx.coroutines.delay(150)
        // The nearest games first: moving along keeps restarting this, and the far ones used to be reached before the near ones.
        // Update 156: with Endless on the bookcase goes on round, so the spines past the last game (the first ones again)
        // and before the first are asked for too, each once.
        val roundShelf = loopRowOn(c)
        val seenShelf = HashSet<Int>()
        for (j in ((focus - 30)..(focus + 60)).sortedBy { kotlin.math.abs(it - focus) }) {
            val i = if (roundShelf) j.mod(games.size) else j
            if (!seenShelf.add(i)) continue
            val g = games.getOrNull(i) ?: continue
            val list = state.physicalMedia[g.stableKey]
            // (Update 108: a game whose spine is only cut from its 3D box picture is asked again too, near the one you're
            // on — its real scans may have been added since; the look-up itself only runs when one is due.)
            val ownScan = list != null && list.any { it.first == "Spine" || it.first == BoxTexture.LABEL }
            if (list == null || BoxTexture.spine(list, g.platform) == null || (!ownScan && kotlin.math.abs(j - focus) <= 10)) { actions.needSpine(g); kotlinx.coroutines.delay(60) }
        }
    }
    // Art warm-up (the style homes used to load a card's picture only when it scrolled on screen, which showed as a
    // slow fill-in even for art that was already saved): the games round the one you're on get their card art, wide art
    // and backdrop fetched ahead, the way the Game dock does. Thumbnails for a wide window, a decoded copy for the near ones.
    val warmContext = androidx.compose.ui.platform.LocalContext.current
    val hiddenMediaWarm = LocalHiddenMedia.current
    LaunchedEffect(focus / 2, games.size, type, if (needsLookup) state.physicalMedia else null, if (needsLookup) state.screenshots else null) {
        // The scan loop updates the media maps about every 90 ms: wait for it to settle instead of starting again each time.
        // (Update 157: every second step and sooner — moving on quickly outran the warm-up, the games coming in blank.)
        kotlinx.coroutines.delay(150)
        val small = com.shelf.launcher.device.MemoryBudget.small(warmContext)
        val reach = if (small) 12 else 24
        val near = if (small) 4 else 8
        val thumbs = ArrayList<String>()
        val near1 = ArrayList<String>()
        // Update 202: the ones of them the cards draw as covers (trimmed: StyleArt's rememberStyleArtRequest(trim)), so
        // they're warmed in that shape too.
        val nearCovers = HashSet<String>()
        val backdrops = ArrayList<String>() // (Update 156)
        // Update 156: with Endless on, the art of the games coming round (the first ones past the last game, the last ones
        // before the first) is warmed as well, so going round never shows blank cards. (Doubles are dropped below.)
        val round = loopRowOn(c)
        for (i in (focus - reach)..(focus + reach)) {
            val g = games.getOrNull(if (round) i.mod(games.size) else i) ?: continue
            val k = g.stableKey
            val o = state.artOverrides[k]
            val a = art[k]
            val cover = o?.cover ?: a?.gridUrl
            val gArt = artForGame(type, g.platform, hiddenMediaWarm, mixed, gameKey = g.stableKey)
            val typed = typedArtFor(gArt, state.physicalMedia[k], state.screenshots[k], g.platform)
            val shown = cardArtUrl(gArt, false, cover, o?.wide ?: a?.wideGridUrl, o?.hero ?: a?.heroUrl, typed)
            shown?.let { thumbs += it }
            if (i in (focus - near)..(focus + near)) {
                shown?.let { near1 += it; if (it == cover && !drawnMediaWanted(gArt, typed, g.platform)) nearCovers += it }
                // Update 157: Disc station prints the game's own label scan on its disc when there is one: that too.
                if (layout == HomeLayout.DISCS && mediaKind(g.platform) == "disc") typedArtFor(com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC, state.physicalMedia[k], state.screenshots[k], g.platform)?.let { near1 += it }
                // Update 158: Hero tiles' square tiles show the cover whatever the game look is: that too.
                if (layout == HomeLayout.HERO_TILES) cover?.let { near1 += it; nearCovers += it }
                // Update 158: so do the two-screen layouts' square icons (TwinDesk.kt / TwinIcons.kt).
                if (layout.isTwin) cover?.let { near1 += it; nearCovers += it }
                // Update 158: Card binder's cards show the cover whatever the game look is: that too.
                if (layout == HomeLayout.CARDS) cover?.let { near1 += it; nearCovers += it }
                c.wide(g)?.let { near1 += it }
                if (i in (focus - 3)..(focus + 3)) c.backdrop(g)?.let { backdrops += it }
            }
        }
        val handles = ArrayList<coil.request.Disposable>()
        handles += prefetchThumbs(warmContext, thumbs.distinct())
        // Update 156: the cards' pictures warmed exactly as the cards ask for them (StyleArtRequests.kt): the old
        // 420 px warm-up was a different shape, so the cards read every picture from storage again (a second empty).
        handles += warmStyleArt(warmContext, near1.distinct()) { it in nearCovers }
        val loader = warmContext.imageLoader
        backdrops.distinct().forEach { url ->
            handles += loader.enqueue(coil.request.ImageRequest.Builder(warmContext).data(url).size(coil.size.Size(420, 420)).build())
        }
        try { kotlinx.coroutines.awaitCancellation() } finally {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { kotlinx.coroutines.delay(1500) }
            handles.forEach { it.dispose() }
        }
    }
    // Tap handlers read this (a tap on the game you're on opens it), whatever zone the D-pad is in.
    SideEffect { GridHome.focus = focus }
    androidx.compose.runtime.CompositionLocalProvider(LocalStyleTopInset provides statusInset, LocalInkEdge provides true) {
    @Suppress("NAME_SHADOWING") val modifier = modifier.then(homeSwipe(c, layout)) // (889: a finger moves the games in every home, HomeSwipe.kt)
    when (layout) {
        HomeLayout.DASH -> StyleDashboard(c, modifier)
        HomeLayout.LIVE -> StyleLiveTiles(c, modifier)
        HomeLayout.SIDE -> StyleSideMenu(c, modifier)
        HomeLayout.CROSS -> StyleCrossMenu(c, modifier)
        HomeLayout.SPOT -> StyleSpotlight(c, modifier)
        HomeLayout.BAR -> StyleIconBar(c, modifier)
        HomeLayout.SHELF -> StyleShelf(c, modifier)
        HomeLayout.HUB -> StyleConsoleHub(c, modifier)
        HomeLayout.RESUME -> StyleConsoleResume(c, modifier)
        HomeLayout.CHAN -> StyleChannelGrid(c, modifier)
        HomeLayout.CIRCUIT -> StyleCircuit(c, modifier)
        // Update 146.
        HomeLayout.LIBRARY -> StyleLibrary(c, modifier)
        HomeLayout.STACKS -> vcTrace("VC:CaseStacks") { StyleCaseStacks(c, modifier) }
        HomeLayout.TIMELINE -> StyleTimeline(c, modifier)
        HomeLayout.ARCADE -> StyleArcade(c, modifier)
        HomeLayout.CONSOLES -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleConsoleStack(c, modifier) }
        // Update 147.
        HomeLayout.DISCS -> StyleDiscStation(c, modifier)
        // Update 158.
        HomeLayout.HERO_TILES -> StyleHeroTiles(c, modifier)
        // Update 158: the two-screen layouts (TwinDesk.kt / TwinIcons.kt, the halves shared out in TwinScreens.kt).
        HomeLayout.TWIN_DESK -> StyleTwinDesk(c, modifier)
        HomeLayout.TWIN_ICONS -> StyleTwinIcons(c, modifier)
        // Update 307 (TwinShowcase.kt).
        HomeLayout.TWIN_SHOWCASE -> StyleTwinShowcase(c, modifier)
        // Update 158: Record crate (StyleRecordCrate.kt).
        HomeLayout.CRATE -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleRecordCrate(c, modifier) }
        // Update 158: Card binder (StyleCardBinder.kt).
        HomeLayout.CARDS -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleCardBinder(c, modifier) }
        // Update 176: a layout made by anyone (StyleCustom.kt).
        HomeLayout.CUSTOM -> StyleCustom(c, modifier)
        // Update 181: the Pocket layouts (PocketClassic.kt, PocketRibbon.kt).
        HomeLayout.POCKET_CLASSIC -> StylePocketClassic(c, modifier)
        HomeLayout.POCKET_RIBBON -> StylePocketRibbon(c, modifier)
        // Update 202: Green Core (StyleGreenCore.kt).
        HomeLayout.GREENCORE -> StyleGreenCore(c, modifier)
        // Update 202: Pocket Quest (StylePocketQuest.kt).
        HomeLayout.POCKET -> StylePocketQuest(c, modifier)
        // (Update 239, #93: Cube menu, StyleCube.kt.)
        // (529s: these two fly the picked picture itself into their window - LocalPickupSnapshot.)
        HomeLayout.CUBE -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleCube(c, modifier) }
        // Update 330: Memory card (StyleMemoryCard.kt).
        HomeLayout.MEMCARD -> StyleMemoryCard(c, modifier)
        // Update 330: Case flow (StyleCaseFlow.kt). (672b: its window turns the case itself into the window - LocalPickupSnapshot.)
        HomeLayout.CASEFLOW -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleCaseFlow(c, modifier) }
        // Update 330, phase 2 (StyleCardboardBox.kt, StyleStorageBoxes.kt, StyleFileSelect.kt).
        HomeLayout.BOX -> StyleCardboardBox(c, modifier)
        HomeLayout.STORAGE -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleStorageBoxes(c, modifier) }
        HomeLayout.FILESELECT -> StyleFileSelect(c, modifier)
        // Update 330, phase 3 (StyleOrbitDeck.kt, StyleAiryHome.kt, StyleNightMenu.kt).
        HomeLayout.ORBIT -> StyleOrbitDeck(c, modifier)
        HomeLayout.AIRY -> StyleAiryHome(c, modifier)
        HomeLayout.NIGHT -> StyleNightMenu(c, modifier)
        // Update 344 (StyleBlades.kt).
        HomeLayout.BLADES -> StyleBlades(c, modifier)
        HomeLayout.BUBBLES -> StyleBubbles(c, modifier)
        HomeLayout.CAMERA -> StylePocketCamera(c, modifier)
        HomeLayout.PANELS -> StylePanels(c, modifier)
        HomeLayout.MAGAZINE -> StyleMagazine(c, modifier)
        // (672b: Rental shop's window takes the shelf's own case off the board - LocalPickupSnapshot.)
        HomeLayout.SHOP -> androidx.compose.runtime.CompositionLocalProvider(LocalPickupSnapshot provides true) { StyleRentalShop(c, modifier) }
        HomeLayout.TERMINAL -> StyleTerminal(c, modifier)
        HomeLayout.CINEMA -> StyleCinema(c, modifier)
        HomeLayout.ARCTIC -> StyleArctic(c, modifier)
        HomeLayout.COVERDETAILS -> StyleCoverDetails(c, modifier)
        HomeLayout.ARTLIB -> StyleArtLibrary(c, modifier)
        else -> Unit
    }
    }
}

/**
 * Update 392: the height the host keeps under the status bar, given to the layouts that draw their own art / panels up to the
 * screen's top edge ([drawsUnderStatusBar]); they start their words and panels below it themselves. 0 for every other layout
 * (the host already pads them).
 */
internal val LocalStyleTopInset = androidx.compose.runtime.compositionLocalOf { 0.dp }

/** Cinema and Arctic hub: the art / rail run to the top of the screen, the status bar floats over them (no reserved band). */
internal fun HomeLayout.drawsUnderStatusBar(): Boolean = this == HomeLayout.CINEMA || this == HomeLayout.ARCTIC

/** Update 479 (B1): homes whose art runs to every edge of the screen (no 12 dp side / 8 dp bottom gutter around them). */
internal fun HomeLayout.fullBleed(): Boolean = drawsUnderStatusBar()

/**
 * What a style home draws across the WHOLE screen, behind the status bar and the games (the home screen puts it
 * right over the background): the game's art (Side menu / Spotlight / Icon bar, their option), Spotlight's shade,
 * Cross menu's colour wash and ribbons, Live tiles' pale backdrop (between the status bar and the legend, so their
 * white text stays readable). Drawn here rather than inside the layout so nothing stops short of the screen's edges.
 */
@Composable
internal fun StyleBackLayer(layout: HomeLayout, gameKey: String?, artUrl: String?, topInset: Dp, bottomInset: Dp, themeShowsArt: Boolean = false,
    /** 829: the game, for a layout that paints the whole screen itself: with no picture at all its console stands there (Automatic). */
    game: Game? = null) {
    val own = game?.takeIf { it.sourceType != com.shelf.launcher.data.SourceType.APP && ArtFallback.automatic() }
    val artless = own.takeIf { artUrl == null }
    if (styleArtBehind(layout)) {
        // Icon bar › Cut at the middle: the art fills the top half and fades out at the middle of the screen.
        if (layout == HomeLayout.BAR && Features.barArtCut.state.value) {
            Box(
                Modifier.fillMaxSize()
                    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            androidx.compose.ui.graphics.Brush.verticalGradient(0f to Color.Black, 0.44f to Color.Black, 0.56f to Color.Transparent),
                            blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
                        )
                    }
            ) { DualGridArt(gameKey = gameKey, url = artUrl) }
        } else DualGridArt(gameKey = gameKey, url = artUrl)
    }
    when (layout) {
        HomeLayout.SPOT -> {
            val shade = Features.spotShade.state.value / 100f
            if (shade > 0f) Box(
                Modifier.fillMaxSize().background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = shade * 0.45f), 0.35f to Color.Transparent, 1f to Color.Black.copy(alpha = shade)
                    )
                )
            )
        }
        HomeLayout.CROSS -> CrossBackdrop()
        // The bookcase fills the whole screen (not just the padded home area).
        HomeLayout.SHELF -> if (Features.shelfBackdrop.state.value) ShelfBackdrop(Features.shelfLook.state.value, Modifier.fillMaxSize())
        HomeLayout.HUB, HomeLayout.RESUME -> Box(
            Modifier.fillMaxSize().background(
                androidx.compose.ui.graphics.Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.35f), 0.4f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.72f))
            )
        )
        HomeLayout.CHAN -> if (Features.chanLight.state.value) ChannelBackdrop(Modifier.fillMaxSize())
        HomeLayout.CIRCUIT -> if (Features.circuitBackdrop.state.value) CircuitBackdrop(Modifier.fillMaxSize())
        // Update 158: Hero tiles' pale backdrop (its option; off: the theme's background).
        HomeLayout.HERO_TILES -> if (Features.heroTilesPale.state.value) HeroTilesBackdrop(Modifier.fillMaxSize())
        // Update 426 (Thor, Toni: "a white panel floating over a huge wallpaper"): the pale backdrop fills the WHOLE screen
        // (the status bar turns dark over it, HomeStatusBarPale) — it stopped under the status bar and left a band of the
        // game's art. With "Your theme" and a theme whose background is the game's art, Live tiles draws its own slate
        // instead: the game's art behind the tiles only when "The game's art" is picked for this layout.
        HomeLayout.LIVE -> if (Features.liveLight.state.value && !Features.liveArt.state.value) LiveBackdrop(Modifier.fillMaxSize())
            else if (!Features.liveArt.state.value && themeShowsArt) LiveSlateBackdrop(Modifier.fillMaxSize())
        // Update 176: the custom layout's colour, the game's art and its picture (StyleCustom.kt).
        HomeLayout.CUSTOM -> CustomBackLayer(gameKey, artUrl, artless, own)
        // Update 180: the two-screen layouts filling the top screen (two screens in use): their own background.
        HomeLayout.TWIN_DESK -> if (TwinScreens.fullTop) TwinDeskBackdrop(Modifier.fillMaxSize())
        HomeLayout.TWIN_ICONS -> if (TwinScreens.fullTop) TwinIconsBackdrop(Modifier.fillMaxSize())
        HomeLayout.TWIN_SHOWCASE -> if (TwinScreens.fullTop) TwinShowcaseBackdrop(Modifier.fillMaxSize())
        // Update 181: the Pocket layouts: paper filling the top screen (two screens), else the handheld's light body.
        HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON -> PocketBackdrop(Modifier.fillMaxSize(), paper = TwinScreens.fullTop)
        // Update 202: Green Core's near-black green backdrop over the whole screen (GreenCoreSphere.kt).
        HomeLayout.GREENCORE -> GreenCoreBackdrop(Modifier.fillMaxSize())
        // Update 202: Pocket Quest's pixel-art scenery (PocketQuestScenery.kt; nothing with Voltcap's background picked).
        HomeLayout.POCKET -> PocketQuestBackdrop(Modifier.fillMaxSize())
        // (Update 239, #93: the Cube menu's dark indigo room, its option; off: your theme's background.)
        HomeLayout.CUBE -> if (Features.cubeBackdrop.state.value) CubeBackdrop(Modifier.fillMaxSize())
        // Update 330: the memory-card screen's grey (its option; Your theme: the theme's background).
        HomeLayout.MEMCARD -> MemCardBackdrop(Modifier.fillMaxSize())
        HomeLayout.CASEFLOW -> CaseFlowBackdrop(Modifier.fillMaxSize())
        HomeLayout.BOX -> CardboardBoxBackdrop(Modifier.fillMaxSize())
        HomeLayout.STORAGE -> StorageBoxesBackdrop(Modifier.fillMaxSize())
        HomeLayout.FILESELECT -> FileSelectBackdrop(Modifier.fillMaxSize())
        HomeLayout.ORBIT -> OrbitDeckBackdrop(Modifier.fillMaxSize())
        HomeLayout.AIRY -> AiryHomeBackdrop(Modifier.fillMaxSize())
        HomeLayout.NIGHT -> NightMenuBackdrop(Modifier.fillMaxSize())
        HomeLayout.BLADES -> BladesBackdrop(Modifier.fillMaxSize())
        HomeLayout.BUBBLES -> BubblesBackdrop(Modifier.fillMaxSize())
        HomeLayout.CAMERA -> PocketCameraBackdrop(Modifier.fillMaxSize())
        HomeLayout.PANELS -> PanelsBackdrop(Modifier.fillMaxSize())
        HomeLayout.MAGAZINE -> MagazineBackdrop(Modifier.fillMaxSize())
        HomeLayout.SHOP -> RentalShopBackdrop(Modifier.fillMaxSize())
        HomeLayout.ARCADE -> ArcadeBackdrop(Modifier.fillMaxSize())
        HomeLayout.TERMINAL -> TerminalBackdrop(Modifier.fillMaxSize())
        HomeLayout.CINEMA -> CinemaBackdrop(Modifier.fillMaxSize())
        HomeLayout.ARCTIC -> ArcticBackdrop(Modifier.fillMaxSize())
        HomeLayout.COVERDETAILS -> CoverDetailsBackdrop(Modifier.fillMaxSize(), artUrl)
        HomeLayout.ARTLIB -> ArtLibraryBackdrop(Modifier.fillMaxSize(), artUrl, artless, own)
        else -> Unit
    }
}

/** Whether [layout] already shows the round shortcuts in its own menu (then the corner ☰ copy stays out). */
internal fun styleHasShortcuts(layout: HomeLayout): Boolean = when (layout) {
    HomeLayout.DASH -> Features.dashMenu.state.value || Features.dashQuick.state.value > 0
    HomeLayout.LIVE -> Features.liveBar.state.value > 0
    HomeLayout.SIDE -> true
    HomeLayout.BAR -> Features.barIcons.state.value && !Features.barTabsCurrent.state.value
    HomeLayout.HUB -> Features.hubIcons.state.value
    HomeLayout.RESUME -> true
    // (Update 330, phase 4: Spotlight's Home menu and Row & menu looks have them along their top — the ☰ lay on it.)
    HomeLayout.SPOT -> Features.spotLook.state.value != Features.SpotLook.CINEMA
    // Update 158: Twin icons has them as its tool buttons.
    HomeLayout.TWIN_ICONS -> true
    else -> false
}

/**
 * Update 159: [layout] draws its own solid background over the whole screen (a pale backdrop, the bookcase, the circuit
 * board): the full-screen video preview stays off there — it played over it and hid it (Hero tiles showed the game's
 * clip instead of its pale backdrop).
 */
internal fun styleOwnsBackground(layout: HomeLayout): Boolean = when (layout) {
    HomeLayout.LIVE -> Features.liveLight.state.value && !Features.liveArt.state.value
    HomeLayout.CHAN -> Features.chanLight.state.value && !Features.chanArt.state.value
    HomeLayout.HERO_TILES -> Features.heroTilesPale.state.value
    HomeLayout.SHELF -> Features.shelfBackdrop.state.value
    HomeLayout.CIRCUIT -> Features.circuitBackdrop.state.value
    // Update 176: a custom layout with its own colour / picture.
    HomeLayout.CUSTOM -> customOwnsBackground(CustomSceneNow.scene)
    // Update 180.
    HomeLayout.TWIN_DESK, HomeLayout.TWIN_ICONS, HomeLayout.TWIN_SHOWCASE -> TwinScreens.fullTop
    // Update 181: always their own (the theme's background stays off).
    HomeLayout.POCKET_CLASSIC, HomeLayout.POCKET_RIBBON -> true
    // Update 202: Green Core always draws its own backdrop.
    HomeLayout.GREENCORE -> true
    // Update 202: Pocket Quest with its theme's scenery (Layout options › Background).
    HomeLayout.POCKET -> pqOwnsBackground()
    // (Update 239, #93: the Cube menu with its own backdrop on.)
    HomeLayout.CUBE -> Features.cubeBackdrop.state.value
    // Update 330.
    HomeLayout.MEMCARD -> memCardOwnsBackground()
    HomeLayout.CASEFLOW -> caseFlowOwnsBackground()
    // Update 330: their own room / screen always.
    HomeLayout.BOX, HomeLayout.STORAGE, HomeLayout.FILESELECT -> true
    HomeLayout.ORBIT, HomeLayout.AIRY, HomeLayout.NIGHT -> true
    // Update 344: its own dark room.
    HomeLayout.BLADES -> true
    // Its wallpaper (the game's art: the art behind, as the other layouts with that option).
    HomeLayout.BUBBLES -> Features.bvWall.state.value != Features.BvWall.GAME
    HomeLayout.CAMERA, HomeLayout.PANELS, HomeLayout.MAGAZINE, HomeLayout.SHOP, HomeLayout.TERMINAL -> true
    // Next version: their own room (Cinema's dark hall; Arctic draws the fanart itself).
    HomeLayout.CINEMA, HomeLayout.ARCTIC -> true
    // Update 374: Coverflow details and Artwork library draw the game's art themselves, over their own dark room.
    HomeLayout.COVERDETAILS, HomeLayout.ARTLIB -> true
    // Update 347: Arcade cabinets' room (Layout options › Room; "Your theme" keeps Voltcap's background).
    HomeLayout.ARCADE -> Features.arRoom.state.value != Features.ArRoom.THEME
    else -> false
}

/** Whether [layout] wants the game's art across the whole screen behind it (its own option). */
internal fun styleArtBehind(layout: HomeLayout): Boolean = when (layout) {
    HomeLayout.SIDE -> Features.sideArt.state.value
    HomeLayout.SPOT -> Features.spotArt.state.value
    HomeLayout.BAR -> Features.barArt.state.value
    HomeLayout.HUB -> Features.hubArt.state.value
    HomeLayout.RESUME -> Features.resArt.state.value
    // Update 146: the two pale layouts can show the game's art instead (Settings › Home › Layout options › Background).
    HomeLayout.LIVE -> Features.liveArt.state.value
    HomeLayout.CHAN -> Features.chanArt.state.value
    // Update 344: Bubble home's "The game's art" wallpaper.
    HomeLayout.BUBBLES -> Features.bvWall.state.value == Features.BvWall.GAME
    else -> false
}

/**
 * Update 258 (#68, a fresh install on the PC emulator): what an empty shelf says. It said "No games match." with no
 * search and no games at all — now it says why: the search, an empty library (where to add the ROM folder) or an
 * empty category. Set by the home screen; every layout shows it.
 */
internal object EmptyShelf {
    var text by androidx.compose.runtime.mutableStateOf("No games match.")
    fun textFor(query: String, libraryEmpty: Boolean): String = when {
        query.isNotBlank() -> "No games match “$query”."
        libraryEmpty -> "No games yet — add your ROM folder in Settings › Library › ROM folders."
        else -> "Nothing in this category yet."
    }

    /** 926: opens the ROM folder window; only while the library itself is empty (the card's key, and A on the home). */
    var add by androidx.compose.runtime.mutableStateOf<(() -> Unit)?>(null)
    /** 926: A on a home without a game is the home's then (it goes to the ROM folders): the layouts that take their own keys let it pass. */
    val wantsA: Boolean get() = add != null
    /** What is the matter, and what to do about it: the two parts of [text]. */
    val title: String get() = text.substringBefore(" — ")
    val hint: String get() = when {
        " — " in text -> text.substringAfter(" — ").replaceFirstChar { it.uppercase() }
        text.startsWith("No games match") -> "Try a shorter word, or clear the search."
        text.isBlank() -> ""
        else -> "L2 and R2 take you to the next category."
    }
}

/** The empty shelf's line in a style home. */
@Composable
internal fun StyleEmpty(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyShelfLine()
    }
}

/**
 * 851 (D745, Flip 2: white letters on a pale theme, "No games match ..." could not be read): [EmptyShelf]'s line on a dark plate of its own,
 * as the home's other small labels over pictures - readable on every theme, wallpaper and scene.
 */
@Composable
internal fun EmptyShelfLine(modifier: Modifier = Modifier) {
    // (926: a picture, what is the matter and what to do about it - it was one small grey line on an empty screen, and the first thing a
    // new player sees. Nothing at all while the library is still being read: it drew an empty plate then.)
    if (EmptyShelf.text.isNotBlank()) androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
        val icon = when {
            EmptyShelf.add != null || EmptyShelf.text.startsWith("No games yet") -> Icons.Filled.CreateNewFolder
            EmptyShelf.text.startsWith("No games match") -> Icons.Filled.SearchOff
            else -> Icons.Filled.SportsEsports
        }
        val flat = maxHeight < (if (EmptyShelf.add != null) 212.dp else 160.dp) // (a low place: the picture beside the words)
        val plate = Modifier.clip(RoundedCornerShape(18.dp)).background(Color(0xFF14171C).copy(alpha = 0.86f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
        val accent = ShelfTheme.accent
        val picture: @Composable () -> Unit = {
            Box(Modifier.size(if (flat) 40.dp else 56.dp).clip(CircleShape).background(accent.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(if (flat) 22.dp else 30.dp))
            }
        }
        val words: @Composable (androidx.compose.ui.text.style.TextAlign) -> Unit = { al ->
            Text(EmptyShelf.title, color = Color.White, fontSize = if (flat) 15.sp else 18.sp, lineHeight = if (flat) 19.sp else 23.sp, fontWeight = FontWeight.SemiBold, textAlign = al)
            val hint = if (EmptyShelf.add != null) "Choose the folder your games are in." else EmptyShelf.hint
            if (hint.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(hint, color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp, lineHeight = 18.sp, textAlign = al)
            }
        }
        val key: @Composable () -> Unit = {
            EmptyShelf.add?.let { go ->
                Text("Add games", color = Color(0xFF14171C), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(CircleShape).background(Color.White).clickable { go() }.padding(horizontal = 18.dp, vertical = 9.dp))
            }
        }
        if (flat) Row(plate.widthIn(max = 460.dp).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            picture()
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f, fill = false)) { words(androidx.compose.ui.text.style.TextAlign.Start) }
            if (EmptyShelf.add != null) { Spacer(Modifier.width(12.dp)); key() }
        } else Column(plate.widthIn(max = 380.dp).padding(horizontal = 26.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            picture()
            Spacer(Modifier.height(12.dp))
            words(androidx.compose.ui.text.style.TextAlign.Center)
            if (EmptyShelf.add != null) { Spacer(Modifier.height(14.dp)); key() }
        }
    }
}


/** 0.6.17: a game's Metacritic score — its details (RAWG), else your scores file; null when neither has one. */
internal fun metacriticScore(meta: com.shelf.launcher.data.GameMetadata?, g: Game): Int? =
    meta?.metacritic?.takeIf { it in 1..100 } ?: com.shelf.launcher.data.MetacriticFile.score(g)

/** 0.6.17: the details of every game, for the cards that aren't drawn from a StyleCtx (LauncherScreen keeps it current). */
internal object MetacriticCards {
    var metadata by androidx.compose.runtime.mutableStateOf<Map<String, com.shelf.launcher.data.GameMetadata>>(emptyMap())
}

/** 0.6.17: Metacritic's own colours — green from 75, yellow from 50, red below — with the score in it. */
@Composable
internal fun MetacriticChip(score: Int, modifier: Modifier = Modifier) {
    val bg = when {
        score >= 75 -> Color(0xFF66CC33)
        score >= 50 -> Color(0xFFFFCC33)
        else -> Color(0xFFFF0000)
    }
    Box(
        modifier
            .size(width = 30.dp, height = 24.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .border(1.dp, Color.Black.copy(alpha = 0.35f), RoundedCornerShape(5.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            score.toString(), color = if (score >= 50) Color(0xFF111111) else Color.White,
            fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false
        )
    }
}

/** 0.6.17: true inside a mirror image of a game (the Cube hub's floor): no badges or chips drawn there (they'd read backwards). */
internal val LocalArtMirror = androidx.compose.runtime.staticCompositionLocalOf { false }

/**
 * The name of the game you're on under its card in a row (Cinema, Arctic): as wide as the row leaves it and on up to two lines, so the
 * whole name shows (R18). [restX]: where the card stands once the row has settled, [x]: where it is now - the width and side are the
 * settled ones and the position is read in layout, so the name keeps its wrapping for the whole glide (update 363).
 * 858 (D758): near the right edge the name ends where its card ends. It used to stand still 280 dp from the edge, left of its card.
 */
@Composable
internal fun NameUnderCard(name: String, restX: Dp, cardW: Dp, rowW: Dp, y: Dp, start: Dp = 0.dp, endPad: Dp = 16.dp, x: () -> Dp) {
    val place = nameUnderCard(restX, cardW, rowW, start, endPad)
    Text(
        name, color = Color.White, fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2,
        textAlign = if (place.atEnd) androidx.compose.ui.text.style.TextAlign.End else androidx.compose.ui.text.style.TextAlign.Start,
        modifier = Modifier
            .offset {
                val at = if (place.atEnd) (x() + cardW - place.width).coerceIn(0.dp, start) else x().coerceIn(start, (rowW - 280.dp).coerceAtLeast(start))
                androidx.compose.ui.unit.IntOffset(at.roundToPx(), y.roundToPx())
            }
            .width(place.width).nameStopsAtParts(end = place.atEnd)
    )
}

internal data class NamePlace(val atEnd: Boolean, val width: Dp)

/** (Pure: on which side of the card's name its room is, and how wide it is there.) */
internal fun nameUnderCard(restX: Dp, cardW: Dp, rowW: Dp, start: Dp, endPad: Dp): NamePlace =
    if (restX > (rowW - 280.dp).coerceAtLeast(start)) NamePlace(true, (restX + cardW - start).coerceAtLeast(120.dp))
    else NamePlace(false, (rowW - restX - endPad).coerceAtLeast(120.dp))
