package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.HomeLayout
import com.shelf.launcher.data.dockHere

/*
 * 860 (owner 27 Dec: "make it all toggleable by single press ... simple and doable easily", "I don't want it overlapping with the other
 * stuff"): the Edit Home parts as one switch each. A part switched on here goes to a free place of the layout by itself (PartSpots) and
 * keeps out of the way of the others; one that has no room left isn't offered. Moved in Edit Home, a part stays where it was put.
 */
internal object HomePartsQuick {
    /** The parts with a switch, in the order shown. */
    val list = listOf(
        HomeWidgets.NEWS to "News", HomeWidgets.ACH to "Achievements", HomeWidgets.CLIP to "Game clip", HomeWidgets.PLAYER to "Music player",
        HomeWidgets.LOGO to "Game logo", HomeWidgets.DESC to "Description", HomeWidgets.PROGRESS to "Progress bar", HomeWidgets.AWARD to "Award",
        HomeWidgets.STREAK to "Play streak"
    )

    /** The parts of [layout] that find their place themselves: switched on here or by a preset, and never moved by you. */
    fun auto(layout: HomeLayout): List<String> {
        val moved = HomeWidgets.parse(Features.widgetPositions.state.value)
        val marked = Features.autoParts.state.value
        return Features.overlayPartsFor(layout).filter { val id = HomeWidgets.overlayId(layout, it); id in marked && id !in moved }
    }

    /** Where what you placed yourself on [layout] is (dp), for the others to keep clear of. */
    private fun taken(layout: HomeLayout, w: Float, h: Float): List<Rect> {
        val moved = HomeWidgets.parse(Features.widgetPositions.state.value)
        val scales = HomeWidgets.parseScales(Features.widgetScales.state.value)
        val ids = Features.overlayPartsFor(layout).map { HomeWidgets.overlayId(layout, it) }.filter { it in moved } +
            listOfNotNull(HomeWidgets.MUSIC.takeIf { it in moved && HomeWidgets.PLAYER !in Features.overlayPartsFor(layout) })
        return ids.filter { !HomeWidgets.hidden(it) }.map { id ->
            PartRects.at[id] ?: run {
                val n = PartSpots.natural(HomeWidgets.baseId(id)); val s = scales[id] ?: 1f; val at = moved.getValue(id)
                val x = 14f + at.first * (w - 28f - n.first * s).coerceAtLeast(0f); val y = 10f + at.second * (h - 20f - n.second * s).coerceAtLeast(0f)
                Rect(x, y, x + n.first * s, y + n.second * s)
            }
        }
    }

    /** The places of [layout]'s own-finding parts on a [w] x [h] dp screen; [plus]: with one more of them on. */
    fun places(layout: HomeLayout, w: Float, h: Float, font: Float, dockTop: Boolean, plus: String? = null): Map<String, PartSpots.Place> =
        PartSpots.place(layout, auto(layout).let { a -> if (plus == null || plus in a) a else a + plus }, w, h, font, taken = taken(layout, w, h),
            // (The Voltcap row's free band is where its own pieces leave it: with the game header on, a big row, large text...)
            dockTop = dockTop && PartSpots.rowFree.second <= 0f,
            spots = if (layout == HomeLayout.CLASSIC && PartSpots.rowFree.second > 0f) PartSpots.rowFree.let { (t, b) -> listOf(PartSpots.Spot(0.02f, t / h, 0.985f, b / h)) }
                else if (layout == HomeLayout.DASH) PartSpots.dashSpots(w, h) else PartSpots.of(layout, w, h, font))

    fun on(layout: HomeLayout, part: String): Boolean =
        part in Features.overlayPartsFor(layout) && !HomeWidgets.hidden(HomeWidgets.overlayId(layout, part))

    /** The switch: on = the place it had when you moved it, else a free one; off = its place is kept. */
    fun turn(layout: HomeLayout, part: String) {
        val id = HomeWidgets.overlayId(layout, part)
        val wasOn = on(layout, part)
        if (wasOn) { Features.toggleOverlayPart(layout, part); return }
        if (id !in HomeWidgets.parse(Features.widgetPositions.value) && id !in Features.autoParts.value) Features.autoParts.value = Features.autoParts.value + id
        HomeWidgets.restore(id)
        if (part !in Features.overlayPartsFor(layout)) Features.toggleOverlayPart(layout, part)
    }
}

/**
 * 933 (D999): a part picked from a list of all parts (+ Add, "Game info on screen"). In a free place where the layout has one; where it has
 * none the part is yours to place: it stays where Edit Home shows it (it was shown there and gone after Done). True: it has no free place.
 */
internal fun HomePartsQuick.add(layout: HomeLayout, part: String, w: Float, h: Float, font: Float): Boolean {
    turn(layout, part)
    val id = HomeWidgets.overlayId(layout, part)
    if (!on(layout, part) || id !in Features.autoParts.value || part in places(layout, w, h, font, dockTop = false)) return false
    Features.autoParts.value = Features.autoParts.value - id
    return true
}

/**
 * Where the Voltcap row leaves the screen free, for the parts that place themselves (PartSpots.rowFree): from the status bar to the first
 * of its own pieces - the game header, the categories, the row - or under them with the row at the top. In 6 dp steps, so a title one
 * line longer on one game doesn't move them.
 */
@Composable
internal fun RowFreeBand(rowTop: Float, rowBottom: Float, height: Float, a: AppearanceSettings, on: Boolean) {
    val d = LocalDensity.current.density
    val dockTop = a.dockHere == com.shelf.launcher.data.DockPosition.TOP
    val legend = a.showLegend
    val rows = androidx.compose.runtime.rememberUpdatedState(Triple(rowTop, rowBottom, height))
    val band = remember(d, dockTop, legend, on) {
        androidx.compose.runtime.derivedStateOf {
            val (top, bottom, h) = rows.value
            if (!on || top <= 0f || h <= 0f || HomeEditState.active) null else {
                val own = (listOf(HomeWidgets.HEADER) + HomeWidgets.headerParts + HomeWidgets.CATEGORY + HomeWidgets.INFO + HomeWidgets.NEWS)
                    .filter { it in HomeWidgets.present && HomeWidgets.position(it) == null }.mapNotNull { HomeEditState.flowRect[it] }.filter { it.height > 0f }
                if (dockTop) ((kotlin.math.ceil((own.map { it.bottom } + bottom).max() / d / 6f) * 6f + 10f) to (h / d - if (legend) 34f else 10f))
                else 36f to (kotlin.math.floor((own.map { it.top } + top).min() / d / 6f) * 6f - 8f)
            }
        }
    }
    // 871 (D818, Flip 2, Record flip: with Left or Right held the News card jumped between two places): the band is a little higher or lower
    // with every game's name or logo, and a part fitted now under, now beside another. It waits until the row stands, and then
    // only gets smaller - so it fits the tallest name so far, and no part moves for the next game.
    val seen = band.value
    var kept by remember(d, dockTop, legend, on, a, height) { androidx.compose.runtime.mutableStateOf<Pair<Float, Float>?>(null) }
    LaunchedEffect(seen, kept == null) {
        if (seen == null) { kept = null; return@LaunchedEffect }
        kotlinx.coroutines.delay(BAND_RESTS_MS)
        kept = kept?.let { tighter(it, seen) } ?: seen
    }
    val now = if (seen == null) null else kept ?: seen
    androidx.compose.runtime.SideEffect { (now ?: if (HomeEditState.active) PartSpots.rowFree else 0f to 0f).let { if (it != PartSpots.rowFree) PartSpots.rowFree = it } }
}

/** 871: how long the band has to stand before the parts follow it. */
private const val BAND_RESTS_MS = 260L

/** 871 (pure): the free band (top, bottom) that is free in both. */
internal fun tighter(a: Pair<Float, Float>, b: Pair<Float, Float>): Pair<Float, Float> = maxOf(a.first, b.first) to minOf(a.second, b.second)

/**
 * One switch per part of [a]'s home (Settings, the R1 tile): lit = on the screen. Only what still fits is offered; the music player's
 * switch brings its colours with it.
 */
@Composable
internal fun PartSwitches(a: AppearanceSettings, first: FocusRequester? = null, edit: () -> Unit) {
    val layout = a.homeLayout
    val screen = screenSizeDp()
    val w = screen.width.value; val h = screen.height.value
    val font = LocalDensity.current.fontScale // (867, D772: with Voltcap's own text size in it, not Android's alone)
    val dockTop = a.dockHere == com.shelf.launcher.data.DockPosition.TOP
    val fits = HomePartsQuick.list.filter { (p, _) -> HomePartsQuick.on(layout, p) || p in HomePartsQuick.places(layout, w, h, font, dockTop, plus = p) }
    val out = HomePartsQuick.list.filter { it !in fits }
    if (fits.isEmpty()) MutedNote("${layout.label} fills the whole screen, so there is no free place for parts. Edit Home can still put one anywhere.")
    else ChipFlow {
        fits.forEachIndexed { i, (part, label) ->
            val on = HomePartsQuick.on(layout, part)
            Box(if (i == 0 && first != null) Modifier.focusRequester(first) else Modifier) {
                Chip((if (on) "✓ " else "") + label, accent = on) {
                    HomePartsQuick.turn(layout, part)
                }
            }
        }
        Chip("Edit Home…", accent = false) { edit() }
    }
    if (out.isNotEmpty() && fits.isNotEmpty()) MutedNote("No free place now for: " + out.joinToString(", ") { it.second.lowercase() } + ". Switch another one off first, or use Edit Home.")
    if (HomePartsQuick.on(layout, HomeWidgets.PLAYER)) {
        Spacer(Modifier.height(8.dp))
        PlayerColourChoice()
    }
}

/** The small player's colours: the layout's own (as before), or one of four others. Its shape and buttons stay. */
@Composable
internal fun PlayerColourChoice() {
    RowChoice("Music player colours", Features.PlayerColour.values(), Features.playerColour.state.value, { it.label }) { Features.playerColour.value = it }
}

/** The R1 tile's window: the switches, open until you are done. */
@Composable
internal fun HomePartsPopup(home: R1Home, onDismiss: () -> Unit) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(60); runCatching { first.requestFocus() } }
    ShelfDialog(icon = Icons.Filled.Dashboard, title = "On the home screen", subtitle = home.appearance.homeLayout.label, onDismiss = onDismiss,
        footer = { Chip("Done", onClick = onDismiss) }) {
        PartSwitches(home.appearance, first, edit = { onDismiss(); HomeEditState.open() })
        Spacer(Modifier.height(6.dp))
        MutedNote("One press puts a part on this layout, in a free place; one more takes it off. Each layout keeps its own.")
    }
}
