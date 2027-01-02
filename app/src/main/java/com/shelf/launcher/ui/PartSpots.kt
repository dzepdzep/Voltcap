package com.shelf.launcher.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.shelf.launcher.data.HomeLayout

/**
 * 860: where each layout is free for an Edit Home part, and how several share it. Measured on the app's own home with every preset of
 * the layout (PresetHome848RoboTest, VOLTCAP_PRESETSHOT=free, and tools/qa/tools/partspots.py), at a 16:9 and a 4:3 handheld, then looked
 * at one by one. A layout that isn't listed has no free place.
 */
internal object PartSpots {
    /** A free piece of the screen, as fractions of it. Parts sit at its [ax] side (0 left, 1 right) and stack from its top ([ay] 0) or bottom (1). */
    class Spot(val l: Float, val t: Float, val r: Float, val b: Float, val ax: Float = 1f, val ay: Float = 0f)

    /** A part's place: the room it has (dp), at which side of it, and its size (1 = as it is). */
    data class Place(val room: Rect, val scale: Float, val ax: Float, val ay: Float)

    /** About how big a part is at normal size (dp). */
    fun natural(part: String): Pair<Float, Float> = when (part) {
        HomeWidgets.LOGO, HomeWidgets.LOGO_SGDB -> 300f to 140f
        HomeWidgets.LOGO_RA -> 120f to 120f
        HomeWidgets.ACH -> 300f to 132f
        HomeWidgets.PROGRESS -> 260f to 40f
        HomeWidgets.DESC -> 380f to 130f
        HomeWidgets.NEWS -> 380f to 90f
        HomeWidgets.CLIP -> CLIP_W to CLIP_W * 9f / 16f
        HomeWidgets.PLAYER, HomeWidgets.MUSIC -> PLAYER_W to 61f
        HomeWidgets.AWARD -> 170f to 60f
        HomeWidgets.STREAK -> 232f to 100f
        else -> 360f to 90f
    }

    /** 953 (D1054): in Panel dashboard's narrow right column news and the description are laid out narrower and a line taller, so their words stay readable. */
    fun natural(part: String, layout: HomeLayout?): Pair<Float, Float> = when {
        layout == HomeLayout.DASH && part == HomeWidgets.NEWS -> 290f to 108f
        layout == HomeLayout.DASH && part == HomeWidgets.DESC -> 290f to 130f
        else -> natural(part)
    }

    const val CLIP_W = 288f
    const val PLAYER_W = 192f
    /** Cards under each other are all this wide, so a stack has straight edges. */
    private const val COLUMN = 288f
    private const val GAP = 8f

    /** The smallest a part may get: its words still readable. */
    private fun least(part: String, layout: HomeLayout): Float = when (part) {
        HomeWidgets.LOGO, HomeWidgets.LOGO_SGDB, HomeWidgets.LOGO_RA -> 0.45f
        HomeWidgets.CLIP -> 0.6f
        HomeWidgets.NEWS, HomeWidgets.DESC -> if (layout == HomeLayout.DASH) 0.6f else 0.64f
        HomeWidgets.PLAYER -> 0.92f // (its words and buttons are small already)
        else -> 0.7f
    }

    private fun wanted(part: String, room: Float, layout: HomeLayout): Float = when (part) {
        HomeWidgets.LOGO, HomeWidgets.LOGO_SGDB, HomeWidgets.LOGO_RA -> 0.8f
        HomeWidgets.AWARD, HomeWidgets.STREAK -> 0.95f
        else -> minOf(room, COLUMN) / natural(part, layout).first
    }.coerceAtMost(if (part == HomeWidgets.PLAYER) 1.5f else 1f)

    /** [opt]: a layout option's stored name (Features' key to value), for the layouts that are laid out quite differently with another one. */
    fun of(layout: HomeLayout, w: Float, h: Float, font: Float = 1f, opt: (com.shelf.launcher.data.Features.Pref<*>) -> String = { it.state.value.toString() }): List<Spot> {
        val square = w / h < 1.5f
        val f = com.shelf.launcher.data.Features
        if (threeTwo(w, h) && font <= BIG) {
            if (layout == HomeLayout.SPOT && opt(f.spotLook) == com.shelf.launcher.data.Features.SpotLook.ROW_MENU.name) return listOf(Spot(0.20f, 0.775f, 0.985f, 0.985f))
            if (layout == HomeLayout.BAR && opt(f.barGamesAt) == com.shelf.launcher.data.Features.SpotSide.BOTTOM.name) return listOf(Spot(0.42f, 0.10f, 0.985f, 0.635f))
            if (layout != HomeLayout.SPOT || opt(f.spotLook) != com.shelf.launcher.data.Features.SpotLook.CINEMA.name) mid[layout]?.let { return it }
        }
        when (layout) {
            HomeLayout.SPOT -> when (opt(f.spotLook)) {
                com.shelf.launcher.data.Features.SpotLook.ROW_MENU.name -> return listOf(Spot(0.20f, if (font > BIG && square) 0.715f else 0.70f, 0.985f, 0.98f))
                com.shelf.launcher.data.Features.SpotLook.CINEMA.name -> return listOf(if (square) Spot(0.62f, 0.36f, 0.985f, 0.76f) else Spot(0.60f, 0.40f, 0.985f, 0.97f))
            }
            HomeLayout.BAR -> if (opt(f.barGamesAt) == com.shelf.launcher.data.Features.SpotSide.BOTTOM.name) return listOf(if (square) Spot(if (font > BIG) 0.585f else 0.50f, 0.09f, 0.985f, 0.67f) else Spot(0.42f, 0.10f, 0.985f, 0.68f))
            HomeLayout.ARCTIC -> if (opt(f.arNav) == com.shelf.launcher.data.Features.ArNav.OPEN.name) return if (square) emptyList() else listOf(Spot(0.72f, 0.095f, 0.985f, 0.40f))
            // (943, D1026: on a tall screen like the Thor's its lower covers reach further down, and a player or clip lay on their edge.)
            HomeLayout.CIRCUIT -> if (!square && font <= BIG && h >= 450f) return listOf(Spot(0.375f, 0.74f, 0.765f, 0.97f, ax = 0.5f))
            else -> Unit
        }
        if (font > BIG) (if (square) tallBig[layout] else wideBig[layout])?.let { return it }
        return (if (square) tall[layout] else wide[layout]).orEmpty()
    }

    /**
     * 864: at a large text size these layouts' own words take more room (the game's panel, its facts, a description), so what is free there
     * is smaller. The other layouts leave the same room at every size.
     */
    private const val BIG = 1.12f

    /** 952 (D1052): a small 3:2 screen (GT78 / KONKR, 640 x 427 dp): covers and rows as tall as at 4:3 on a screen hardly higher than a 16:9 one. */
    internal fun threeTwo(w: Float, h: Float): Boolean = w / h >= 1.48f && w / h < 1.62f && h < 470f

    /** 867 (D773): how far (of the width) the Memory card's console name may reach when a part stands beside it. */
    const val MEMCARD_NAME = 0.335f

    /** The Voltcap row's free band now (dp from the top): over its header, categories and row, or under a row at the top. 0, 0 = not known. */
    var rowFree by androidx.compose.runtime.mutableStateOf(0f to 0f)

    /** 953 (D1054): what Panel dashboard's right column leaves free now (dp; between the player card and its music player). null = it has no right column. */
    var dashFree by androidx.compose.runtime.mutableStateOf<Rect?>(null)

    /** [dashFree] as the place for Panel dashboard's parts: under the cards; none when hardly anything is left, or without that column (a narrow screen: the parts lay on its quick keys). */
    fun dashSpots(w: Float, h: Float): List<Spot> = dashFree?.takeIf { it.height >= 44f && it.width >= 120f }
        ?.let { r -> listOf(Spot(r.left / w, r.top / h, r.right / w, r.bottom / h)) }.orEmpty()

    /**
     * The places of [parts] (first come, first placed) on [layout], [w] x [h] dp, none over another and none over [taken]. A part that
     * finds no room is left out. [dockTop]: the Voltcap row at the top: its free half is the lower one.
     */
    fun place(layout: HomeLayout, parts: List<String>, w: Float, h: Float, font: Float = 1f, dockTop: Boolean = false,
        taken: List<Rect> = emptyList(), spots: List<Spot> = of(layout, w, h, font)): Map<String, Place> {
        // As big as they like; when one finds no room that way, all of them a little smaller.
        var best: Map<String, Place> = emptyMap()
        for (k in listOf(1f, 0.88f, 0.78f, 0.7f, 0.6f)) {
            val got = placeAt(layout, parts, w, h, font, dockTop, taken, spots, k)
            if (got.size > best.size) best = got
            if (best.size == parts.distinct().size) break
        }
        return best
    }

    private fun placeAt(layout: HomeLayout, parts: List<String>, w: Float, h: Float, font: Float, dockTop: Boolean, taken: List<Rect>, spots: List<Spot>, k: Float): Map<String, Place> {
        class Free(val r: Rect, val ax: Float, val ay: Float)
        val turned = dockTop && layout == HomeLayout.CLASSIC
        var free = spots.map { s ->
            if (turned) Free(Rect(s.l * w, (1f - s.b) * h, s.r * w, (1f - s.t) * h), s.ax, 1f - s.ay) else Free(Rect(s.l * w, s.t * h, s.r * w, s.b * h), s.ax, s.ay)
        }
        // What you placed yourself: the biggest piece left beside it stays free.
        for (t in taken) free = free.flatMap { f ->
            val r = f.r
            if (!r.overlaps(t)) listOf(f) else listOf(
                Rect(r.left, r.top, r.right, t.top - GAP), Rect(r.left, t.bottom + GAP, r.right, r.bottom),
                Rect(r.left, r.top, t.left - GAP, r.bottom), Rect(t.right + GAP, r.top, r.right, r.bottom)
            ).filter { it.width > 0f && it.height > 0f }.maxByOrNull { it.width * it.height }?.let { listOf(Free(it, f.ax, f.ay)) }.orEmpty()
        }
        val out = LinkedHashMap<String, Place>()
        for (part in parts) {
            val (nw, nh0) = natural(part, layout)
            val nh = if (part == HomeWidgets.CLIP || part == HomeWidgets.LOGO || part == HomeWidgets.LOGO_SGDB || part == HomeWidgets.LOGO_RA) nh0 else nh0 * (0.35f + 0.65f * font)
            fun size(f: Free) = minOf((wanted(part, f.r.width, layout) * k).coerceAtLeast(least(part, layout)), f.r.width / nw, f.r.height / nh)
            // (The place where it can be biggest; the first one when it is as big in several.)
            val at = free.filter { size(it) >= least(part, layout) }.maxByOrNull { (size(it) * 50f).toInt() } ?: continue
            val s = size(at); val pw = nw * s; val ph = nh * s; val r = at.r
            val x = r.left + (r.width - pw) * at.ax
            val y = if (at.ay > 0.5f) r.bottom - ph else r.top
            val room = Rect(x, y, x + pw, y + ph)
            out[part] = Place(room, s, at.ax, at.ay)
            val left = ArrayList<Free>()
            // Under it (or over it) the whole width; beside it, as tall as it is.
            if (at.ay > 0.5f) left += Free(Rect(r.left, r.top, r.right, y - GAP), at.ax, at.ay) else left += Free(Rect(r.left, y + ph + GAP, r.right, r.bottom), at.ax, at.ay)
            if (x - GAP - r.left > r.right - (x + pw) - GAP) left += Free(Rect(r.left, y, x - GAP, y + ph), at.ax, at.ay)
            else left += Free(Rect(x + pw + GAP, y, r.right, y + ph), at.ax, at.ay)
            free = free.flatMap { if (it === at) left.filter { l -> l.r.width >= 90f && l.r.height >= 26f } else listOf(it) }
        }
        return out
    }

    /** At a 16:9 handheld (and wider). */
    private val wide: Map<HomeLayout, List<Spot>> by lazy { mapOf<HomeLayout, List<Spot>>(
        // (The Voltcap row: over its game header, categories and names - where that is, is read from the home: rowFree.)
        HomeLayout.CLASSIC to listOf(Spot(0.02f, 0.095f, 0.985f, 0.395f)),
        HomeLayout.SPOT to listOf(Spot(0.35f, 0.43f, 0.985f, 0.875f)),
        HomeLayout.BAR to listOf(Spot(0.63f, 0.555f, 0.985f, 0.87f)),
        HomeLayout.SIDE to listOf(Spot(0.385f, 0.095f, 0.985f, 0.555f)),
        HomeLayout.HUB to listOf(Spot(0.30f, 0.095f, 0.985f, 0.485f)),
        HomeLayout.TIMELINE to listOf(Spot(0.29f, 0.675f, 0.985f, 0.985f, ay = 1f)),
        HomeLayout.CARDS to listOf(Spot(0.655f, 0.095f, 0.985f, 0.27f)),
        HomeLayout.CASEFLOW to listOf(Spot(0.02f, 0.655f, 0.375f, 0.85f, ax = 0f, ay = 1f), Spot(0.76f, 0.70f, 0.98f, 0.97f, ay = 1f)),
        HomeLayout.CIRCUIT to listOf(Spot(0.375f, 0.72f, 0.765f, 0.985f, ax = 0.5f)),
        HomeLayout.CRATE to listOf(Spot(0.02f, 0.03f, 0.61f, 0.235f, ax = 0f)),
        HomeLayout.CROSS to listOf(Spot(0.67f, 0.32f, 0.985f, 0.97f)),
        HomeLayout.DASH to listOf(Spot(0.722f, 0.845f, 0.983f, 0.985f)),
        HomeLayout.GREENCORE to listOf(Spot(0.715f, 0.87f, 0.985f, 0.99f)),
        HomeLayout.MEMCARD to listOf(Spot(MEMCARD_NAME + 0.01f, 0.03f, 0.62f, 0.275f, ax = 0.5f)),
        HomeLayout.NIGHT to listOf(Spot(0.015f, 0.885f, 0.50f, 0.99f, ax = 0f)),
        HomeLayout.RESUME to listOf(Spot(0.02f, 0.877f, 0.985f, 0.995f)),
        HomeLayout.SHELF to listOf(Spot(0.42f, 0.872f, 0.985f, 0.99f)),
        HomeLayout.CONSOLES to listOf(Spot(0.295f, 0.835f, 0.985f, 0.99f)),
        HomeLayout.ARCTIC to listOf(Spot(0.565f, 0.095f, 0.985f, 0.365f)),
        HomeLayout.CINEMA to listOf(Spot(0.565f, 0.095f, 0.985f, 0.53f)),
        HomeLayout.COVERDETAILS to listOf(Spot(0.46f, 0.325f, 0.985f, 0.50f)),
        HomeLayout.ARTLIB to listOf(Spot(0.53f, 0.09f, 0.957f, 0.252f))
    ) }

    /** 864: a 16:9 handheld with large text (measured at 1.3). */
    private val wideBig: Map<HomeLayout, List<Spot>> by lazy { mapOf(
        HomeLayout.CASEFLOW to listOf(Spot(0.02f, 0.655f, 0.37f, 0.86f, ax = 0f, ay = 1f), Spot(0.74f, 0.70f, 0.98f, 0.86f, ay = 1f)),
        HomeLayout.CIRCUIT to listOf(Spot(0.47f, 0.725f, 0.73f, 0.985f, ax = 0.5f)),
        HomeLayout.CONSOLES to listOf(Spot(0.295f, 0.862f, 0.985f, 0.995f)),
        HomeLayout.COVERDETAILS to listOf(Spot(0.46f, 0.375f, 0.985f, 0.50f)),
        HomeLayout.CROSS to listOf(Spot(0.775f, 0.32f, 0.985f, 0.97f)),
        HomeLayout.MEMCARD to listOf(Spot(MEMCARD_NAME + 0.01f, 0.03f, 0.51f, 0.275f, ax = 0.5f)),
        HomeLayout.ARCTIC to listOf(Spot(0.605f, 0.095f, 0.985f, 0.365f)),
        // (871, D822: the key hints take two lines there)
        HomeLayout.SPOT to listOf(Spot(0.35f, 0.43f, 0.985f, 0.79f))
    ) }

    /** 864: a 4:3 handheld with large text (measured at 1.3). */
    private val tallBig: Map<HomeLayout, List<Spot>> by lazy { mapOf(
        HomeLayout.CASEFLOW to listOf(Spot(0.02f, 0.70f, 0.35f, 0.875f, ax = 0f, ay = 1f), Spot(0.65f, 0.74f, 0.98f, 0.875f, ay = 1f)),
        HomeLayout.CIRCUIT to listOf(Spot(0.51f, 0.712f, 0.985f, 0.785f, ax = 0.5f)),
        HomeLayout.CONSOLES to listOf(Spot(0.30f, 0.78f, 0.985f, 0.985f)),
        HomeLayout.COVERDETAILS to listOf(Spot(0.47f, 0.405f, 0.985f, 0.495f)),
        HomeLayout.MEMCARD to listOf(Spot(0.18f, 0.205f, 0.82f, 0.272f, ax = 0.5f))
    ) }

    /** 952 (D1052): a small 3:2 handheld ([threeTwo]), where the 16:9 places lay over the layout's own words and keys. No entry: as [wide]. */
    private val mid: Map<HomeLayout, List<Spot>> by lazy { mapOf(
        HomeLayout.SPOT to listOf(Spot(0.60f, 0.475f, 0.985f, 0.81f)),
        HomeLayout.CIRCUIT to listOf(Spot(0.35f, 0.70f, 0.7375f, 0.985f, ax = 0.5f)),
        HomeLayout.CASEFLOW to listOf(Spot(0.02f, 0.655f, 0.375f, 0.83f, ax = 0f, ay = 1f), Spot(0.76f, 0.70f, 0.98f, 0.97f, ay = 1f)),
        HomeLayout.CARDS to listOf(Spot(0.69f, 0.095f, 0.985f, 0.27f))
    ) }

    /** At a 4:3 handheld. */
    private val tall: Map<HomeLayout, List<Spot>> by lazy { mapOf<HomeLayout, List<Spot>>(
        HomeLayout.CLASSIC to listOf(Spot(0.02f, 0.08f, 0.985f, 0.40f)),
        HomeLayout.SPOT to listOf(Spot(0.25f, 0.665f, 0.985f, 0.835f)),
        HomeLayout.BAR to listOf(Spot(0.635f, 0.545f, 0.985f, 0.88f)),
        HomeLayout.SIDE to listOf(Spot(0.41f, 0.08f, 0.985f, 0.55f)),
        HomeLayout.HUB to listOf(Spot(0.32f, 0.11f, 0.985f, 0.49f)),
        HomeLayout.TIMELINE to listOf(Spot(0.27f, 0.655f, 0.985f, 0.985f, ay = 1f)),
        HomeLayout.CARDS to listOf(Spot(0.713f, 0.08f, 0.988f, 0.27f)),
        HomeLayout.CASEFLOW to listOf(Spot(0.02f, 0.72f, 0.36f, 0.885f, ax = 0f, ay = 1f), Spot(0.63f, 0.74f, 0.98f, 0.885f, ay = 1f)),
        HomeLayout.CIRCUIT to listOf(Spot(0.42f, 0.73f, 0.73f, 0.98f, ax = 0.5f)),
        HomeLayout.GREENCORE to listOf(Spot(0.68f, 0.875f, 0.985f, 0.985f)),
        HomeLayout.MEMCARD to listOf(Spot(0.18f, 0.205f, 0.82f, 0.272f, ax = 0.5f)),
        HomeLayout.NIGHT to listOf(Spot(0.015f, 0.875f, 0.53f, 0.985f, ax = 0f)),
        HomeLayout.RESUME to listOf(Spot(0.02f, 0.835f, 0.985f, 0.985f)),
        HomeLayout.SHELF to listOf(Spot(0.45f, 0.895f, 0.985f, 0.985f)),
        HomeLayout.CONSOLES to listOf(Spot(0.30f, 0.765f, 0.985f, 0.985f)),
        HomeLayout.ARCTIC to listOf(Spot(0.58f, 0.09f, 0.985f, 0.30f)),
        HomeLayout.CINEMA to listOf(Spot(0.56f, 0.10f, 0.985f, 0.56f)),
        HomeLayout.COVERDETAILS to listOf(Spot(0.47f, 0.30f, 0.985f, 0.49f)),
        HomeLayout.ARTLIB to listOf(Spot(0.55f, 0.10f, 0.985f, 0.35f))
    ) }
}
