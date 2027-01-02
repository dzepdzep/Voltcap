package com.shelf.launcher.data

import com.shelf.launcher.ui.HomeWidgets
import com.shelf.launcher.ui.PartStyles

/** 848: one Edit Home part a built-in preset puts on its layout: [part] as in HomeWidgets, its place (fractions, as Edit Home keeps it) and size. */
data class PresetPart(val part: String, val x: Float, val y: Float, val scale: Float = 1f) {
    /** 860: no place of its own: it finds a free one on the layout itself (ui/PartSpots). */
    val auto: Boolean get() = x < 0f
}

/**
 * 848 (owner 26 Dec: "put the Edit Home stuff like achievements, logos, news into the fitting presets"): the parts that come with
 * the built-in presets - only on layouts with free room on the art, one or two each - and putting them on the home.
 *
 * Whatever you placed, moved, resized or styled yourself is never touched: with a part of your own on the layout, a preset leaves
 * all of them as they are. What it placed itself (kept in Features.presetParts) goes when another preset comes, and Undo puts the
 * parts back with everything else.
 */
object PresetParts {
    private fun logo(x: Float, y: Float, s: Float = 0.8f) = PresetPart(HomeWidgets.LOGO, x, y, s)
    private fun ach(x: Float, y: Float, s: Float = 0.8f) = PresetPart(HomeWidgets.ACH, x, y, s)
    private fun bar(x: Float, y: Float, s: Float = 0.9f) = PresetPart(HomeWidgets.PROGRESS, x, y, s)
    private fun desc(x: Float, y: Float, s: Float = 0.85f) = PresetPart(HomeWidgets.DESC, x, y, s)
    private fun news(x: Float, y: Float, s: Float = 0.8f) = PresetPart(HomeWidgets.NEWS, x, y, s)
    private fun award(x: Float, y: Float, s: Float = 0.9f) = PresetPart(HomeWidgets.AWARD, x, y, s)

    /** 860: in a free place of the layout, out of the way of the others. */
    private fun free(vararg parts: String) = parts.map { PresetPart(it, -1f, -1f) }

    // (Placed on the app's real home at the Flip 2's size and at 4:3, PresetHome848RoboTest: only where both have the room, and never
    // what the layout says itself - Hero carousel, Coverflow details, the Dashboard, the shelves, Consoles, Cross menu, Arcade and the rest go without.)
    private val byPreset: Map<String, List<PresetPart>> = mapOf(
        "row_shelf" to listOf(logo(0.5f, 0.10f)),
        "row_discs" to listOf(logo(0f, 0.12f, 0.9f), ach(1f, 0.16f)),
        "tiles_media" to listOf(logo(0.5f, 0.12f)),
        "row_arch" to listOf(logo(0.5f, 0.08f, 0.65f)),
        "row_recede" to listOf(logo(0f, 0.12f)) + free(HomeWidgets.DESC),
        "l_spot" to listOf(ach(1f, 0.72f)),
        "spot_wide" to listOf(news(1f, 0.76f, 0.72f)), // (952: clear of the name under the wide cover)
        "l_bar" to listOf(ach(1f, 0.45f)),
        "bar_round" to listOf(news(1f, 0.45f)),
        "l_side" to listOf(logo(0.45f, 0.14f, 0.55f), ach(1f, 0.18f)),
        "side_boxes" to listOf(desc(1f, 0.18f)),
        "side_turned" to listOf(logo(0.7f, 0.12f)),
        "hub_std" to listOf(logo(0.03f, 0.15f, 0.65f), ach(1f, 0.18f)),
        "hub_boxes" to listOf(logo(0.03f, 0.15f, 0.65f), news(1f, 0.18f)),
        "tl_played" to listOf(ach(1f, 1f)),
        "tl_released" to listOf(desc(1f, 1f)), // (943, D1027: no second name: with three games in a year it lay over their covers)
        "tl_added" to listOf(news(1f, 1f)),
        "arctic_std" to free(HomeWidgets.ACH),
        "arctic_calm" to free(HomeWidgets.NEWS),
        "cinema_std" to listOf(ach(1f, 0.2f)),
        "cinema_posters" to listOf(news(1f, 0.2f)),
        // 860: in the layout's free place, one to three that go with what the preset is about.
        "l_tiles" to free(HomeWidgets.NEWS, HomeWidgets.PLAYER),
        "row_many" to free(HomeWidgets.PLAYER, HomeWidgets.NEWS),
        "row_even" to free(HomeWidgets.CLIP, HomeWidgets.ACH),
        "row_deck" to free(HomeWidgets.CLIP, HomeWidgets.DESC),
        "row_flip" to free(HomeWidgets.PLAYER, HomeWidgets.NEWS),
        "spot_row" to free(HomeWidgets.NEWS, HomeWidgets.PLAYER),
        "spot_cinema" to free(HomeWidgets.ACH, HomeWidgets.PLAYER),
        "bar_low" to free(HomeWidgets.CLIP, HomeWidgets.PLAYER),
        "side_carts" to free(HomeWidgets.CLIP, HomeWidgets.PLAYER),
        "l_circuit" to free(HomeWidgets.PLAYER, HomeWidgets.PROGRESS),
        "circuit_green" to free(HomeWidgets.NEWS),
        "circuit_dark" to free(HomeWidgets.CLIP),
        "con_std" to free(HomeWidgets.PLAYER, HomeWidgets.PROGRESS),
        "con_drawn" to free(HomeWidgets.NEWS),
        "crate_std" to free(HomeWidgets.PLAYER),
        "crate_shop" to free(HomeWidgets.PLAYER, HomeWidgets.AWARD),
        "l_cross" to free(HomeWidgets.CLIP, HomeWidgets.PLAYER),
        "cross_discs" to free(HomeWidgets.PLAYER),
        "cross_ocean" to free(HomeWidgets.CLIP),
        "cross_ember" to free(HomeWidgets.ACH, HomeWidgets.PLAYER),
        "memcard_std" to free(HomeWidgets.PLAYER, HomeWidgets.PROGRESS),
        "memcard_blue" to free(HomeWidgets.PLAYER),
        "memcard_rows" to free(HomeWidgets.PROGRESS),
        "l_shelf" to free(HomeWidgets.PROGRESS),
        "shelf_glow" to free(HomeWidgets.PROGRESS),
        "shelf_glass" to free(HomeWidgets.PROGRESS),
        "caseflow_std" to free(HomeWidgets.PLAYER),
        "caseflow_deep" to free(HomeWidgets.PLAYER, HomeWidgets.AWARD),
        "cards_std" to free(HomeWidgets.AWARD),
        "cards_collector" to free(HomeWidgets.PLAYER),
        "cinema_mixed" to free(HomeWidgets.CLIP),
        "arctic_open" to free(HomeWidgets.PLAYER, HomeWidgets.AWARD),
        "coverdetails_std" to free(HomeWidgets.PLAYER),
        "coverdetails_roomy" to free(HomeWidgets.NEWS),
        "artlib_std" to free(HomeWidgets.PLAYER),
        "night_std" to free(HomeWidgets.PROGRESS)
    )

    fun of(presetId: String): List<PresetPart> = byPreset[presetId].orEmpty()
    val presetIds: Set<String> get() = byPreset.keys

    // ---- what a preset placed: "LAYOUT@presetId|part=x,y,scale|…;LAYOUT@…" ----

    private data class Placed(val presetId: String, val parts: List<PresetPart>)

    private fun f(v: Float, digits: Int) = "%.${digits}f".format(java.util.Locale.US, v)

    private fun read(): Map<String, Placed> = Features.presetParts.value.split(';').mapNotNull { e ->
        val bits = e.split('|')
        val at = bits[0].indexOf('@')
        if (at <= 0) return@mapNotNull null
        bits[0].substring(0, at) to Placed(bits[0].substring(at + 1), bits.drop(1).mapNotNull { b ->
            val v = b.substringAfter('=', "").split(',').mapNotNull { it.toFloatOrNull() }
            if (v.size < 3) null else PresetPart(b.substringBefore('='), v[0], v[1], v[2])
        })
    }.toMap()

    private fun write(m: Map<String, Placed>) {
        Features.presetParts.value = m.entries.filter { it.value.parts.isNotEmpty() }.joinToString(";") { (l, p) ->
            "$l@${p.presetId}" + p.parts.joinToString("") { "|${it.part}=${f(it.x, 4)},${f(it.y, 4)},${f(it.scale, 2)}" }
        }
    }

    /** Still exactly where and as the preset put it: not moved, resized, stretched or restyled since. */
    private fun untouched(layout: HomeLayout, p: PresetPart): Boolean {
        val id = HomeWidgets.overlayId(layout, p.part)
        val at = HomeWidgets.parse(Features.widgetPositions.value)[id]
        if (p.auto) return at == null && id in Features.autoParts.value && id !in HomeWidgets.parseScales(Features.widgetScales.value) &&
            id !in HomeWidgets.parseStretch(Features.widgetStretch.value) && id !in PartStyles.parse(Features.partStyles.value)
        if (at == null) return false
        val s = HomeWidgets.parseScales(Features.widgetScales.value)[id] ?: 1f
        return kotlin.math.abs(at.first - p.x) < 0.001f && kotlin.math.abs(at.second - p.y) < 0.001f && kotlin.math.abs(s - p.scale) < 0.011f &&
            id !in HomeWidgets.parseStretch(Features.widgetStretch.value) && id !in PartStyles.parse(Features.partStyles.value)
    }

    /** The parts on [layout] that are yours: every one a preset didn't place, or that you changed since ([again]: the same preset once more, its own ones go back). */
    private fun own(layout: HomeLayout, again: String): List<String> {
        val placed = read()[layout.name]
        return now(layout).filter { it != HomeWidgets.CATEGORY }.filter { id ->
            val p = placed?.parts?.firstOrNull { it.part == id }
            p == null || (placed.presetId != again && !untouched(layout, p))
        }
    }

    private fun now(layout: HomeLayout): List<String> = Features.overlayParts.value.split(';')
        .firstOrNull { it.substringBefore('=') == layout.name }?.substringAfter('=', "")?.split(',')?.filter { it.isNotBlank() }.orEmpty()

    /** True when applying [presetId] leaves the parts on [layout] as they are, because some of them are yours. */
    fun keepsYours(presetId: String, layout: HomeLayout): Boolean = own(layout, presetId).isNotEmpty()

    /** The preset in use put parts on [layout] and one of them was moved, changed or taken off since ("Reset to preset" puts them back). */
    fun changed(presetId: String, layout: HomeLayout?): Boolean {
        val placed = layout?.let { read()[it.name] }?.takeIf { it.presetId == presetId } ?: return false
        val shown = now(layout)
        return placed.parts.any { it.part !in shown || !untouched(layout, it) }
    }

    /** The game's logo stands on [layout] because a preset put it there (still shown, moved or not). */
    fun logoStands(layout: HomeLayout): Boolean = HomeWidgets.LOGO in now(layout) && read()[layout.name]?.parts.orEmpty().any { it.part == HomeWidgets.LOGO }

    /** Puts the preset's parts on [layout] (and takes an earlier preset's off); with a part of your own there, nothing changes. */
    fun apply(presetId: String, layout: HomeLayout, parts: List<PresetPart> = of(presetId)) {
        if (keepsYours(presetId, layout)) return
        val all = read().toMutableMap()
        val pos = HomeWidgets.parse(Features.widgetPositions.value).toMutableMap()
        val scales = HomeWidgets.parseScales(Features.widgetScales.value).toMutableMap()
        val stretch = HomeWidgets.parseStretch(Features.widgetStretch.value).toMutableMap()
        val styles = PartStyles.parse(Features.partStyles.value).toMutableMap()
        val auto = Features.autoParts.value.toMutableSet()
        val old = all[layout.name]?.parts.orEmpty()
        val shown = now(layout)
        old.forEach { p ->
            val id = HomeWidgets.overlayId(layout, p.part)
            pos -= id; scales -= id; stretch -= id; styles -= id; auto -= id
            if (p.part in shown) Features.toggleOverlayPart(layout, p.part)
        }
        val left = now(layout)
        parts.forEach { p ->
            val id = HomeWidgets.overlayId(layout, p.part)
            if (p.auto) { pos -= id; scales -= id; auto += id } else { pos[id] = p.x to p.y; scales[id] = p.scale; auto -= id }
            stretch -= id; styles -= id // (852: its look too, or it stayed "modified" for good)
            if (p.part !in left) Features.toggleOverlayPart(layout, p.part)
        }
        if (old.isEmpty() && parts.isEmpty()) return
        if (Features.autoParts.value != auto) Features.autoParts.value = auto
        Features.widgetPositions.value = HomeWidgets.format(pos)
        Features.widgetScales.value = HomeWidgets.formatScales(scales)
        Features.widgetStretch.value = HomeWidgets.formatStretch(stretch)
        PartStyles.format(styles).let { if (it != Features.partStyles.value) Features.partStyles.value = it }
        if (parts.isEmpty()) all -= layout.name else all[layout.name] = Placed(presetId, parts)
        write(all)
    }
}
