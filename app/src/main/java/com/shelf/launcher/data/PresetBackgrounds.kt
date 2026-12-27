package com.shelf.launcher.data

import com.shelf.launcher.ui.theme.AppTheme

/**
 * 858 (owner 27 Dec: "add some recommendations that you see fit for the backgrounds for all the presets" - "but don't force it, just a
 * recommendation"): a background that goes well with a built-in preset. Only ever a suggestion beside the preset: applying the
 * preset never touches the background, and nothing here is part of what the preset sets or of "(modified)".
 *
 * [style] / [scene]: Voltcap's own background (Settings › Background) and, for the animated one, its scene - each plays in its own
 * colours, so the theme stays. [options]: the layout's own options that go with it (its own backdrop out of the way, or another of
 * its own colours). None of them: the layout's own background is part of it and there is nothing to pick - [name] says what it is.
 */
data class PresetBackground(
    val name: String, val why: String,
    val style: BackgroundStyle? = null, val scene: AppTheme? = null,
    val options: Map<String, String> = emptyMap()
) {
    val pickable: Boolean get() = style != null || options.isNotEmpty()
}

object PresetBackgrounds {
    private fun off(p: Features.Pref<Boolean>) = mapOf(p.key to "false")
    private fun <T : Enum<T>> set(p: Features.Pref<T>, v: T) = mapOf(p.key to v.name)

    private fun scene(t: AppTheme, why: String, options: Map<String, String> = emptyMap()) = PresetBackground(t.label, why, BackgroundStyle.ANIMATED, t, options)
    private fun art(why: String) = PresetBackground(BackgroundStyle.ART.label, why, BackgroundStyle.ART)
    private fun blurred(why: String) = PresetBackground(BackgroundStyle.BLURRED.label, why, BackgroundStyle.BLURRED)
    private fun colour(name: String, why: String, options: Map<String, String>) = PresetBackground(name, why, options = options)
    private fun own(name: String) = PresetBackground(name, "This layout draws its own background, and it is part of the look.")

    private val byPreset: Map<String, PresetBackground> by lazy {
        val f = Features
        val spot = off(f.spotArt); val side = off(f.sideArt); val hub = off(f.hubArt); val res = off(f.resArt)
        val chan = off(f.chanLight); val tiles = off(f.tileSwitchPlain); val room = set(f.arRoom, Features.ArRoom.THEME)
        val quest = set(f.pqBackground, Features.PqBackground.VOLTCAP)
        mapOf(
            // Voltcap row
            "row_std" to scene(AppTheme.CHILL_MOON, "A quiet night sea: the row stands on its dark lower half."),
            "row_shelf" to scene(AppTheme.CHILL_SILK, "Folds of light in two corners, the middle dark for the big cover."),
            "row_discs" to scene(AppTheme.HOLO_FOIL, "The colours of a disc turned in the light."),
            "l_tiles" to scene(AppTheme.CHILL_MESH, "Soft colours without a picture: only the tiles stand out."),
            "tiles_big" to scene(AppTheme.CHILL_CLOUDS, "A wide sunrise sky behind the big tiles."),
            "tiles_media" to scene(AppTheme.CHILL_BLADES, "Dark green glass with two arcs of light: nothing in the way of the row."),
            "row_arch" to scene(AppTheme.CHILL_PLANET, "The planet's edge bends as the arch does."),
            "row_recede" to scene(AppTheme.PRISM_ATRIUM, "Frames going into the distance, the way the row does."),
            "row_flip" to scene(AppTheme.CHILL_SHADE, "Leaf shadows on warm paper, like a Sunday with the records."),
            "row_deck" to scene(AppTheme.ORBIT_STATION, "A ringed planet where the row leaves the screen free."),
            "row_even" to scene(AppTheme.CALM_RIBBON, "One thin ribbon of light behind a plain row."),
            "row_many" to scene(AppTheme.CONSTELLATION, "A starry sky: many small covers, nothing in their way."),
            // Tile home
            "tile_home" to scene(AppTheme.STILL_GLOW, "As calm as the plain grey, with a little colour.", tiles),
            "tile_home_big" to scene(AppTheme.CHILL_ORBS, "Glass bubbles in the corners, round like the buttons.", tiles),
            "tile_home_cover" to blurred("The game's own colours, soft enough for the name beside the cover."),
            "tile_home_cover_plain" to scene(AppTheme.STILL_HORIZON, "Nearly plain: only a far horizon.", tiles),
            "tile_home_small" to scene(AppTheme.CHILL_PEAKS, "A snowy night above the small tiles.", tiles),
            // Hero carousel
            "l_hero" to art("The layout is made for it: the art is the screen."),
            "hero_boxes" to art("The layout is made for it: the art is the screen."),
            "hero_discs" to art("The layout is made for it: the art is the screen."),
            "hero_carts" to art("The layout is made for it: the art is the screen."),
            // Grid
            "l_grid" to scene(AppTheme.CHILL_HEX, "Dark, with a pattern only in the corners: the covers do the talking."),
            "grid_capsules" to scene(AppTheme.CHILL_RAIN, "Lights behind a rainy window, the middle dark for the wide art."),
            "grid_boxes" to scene(AppTheme.CHILL_LIGHT, "Morning light on a wall, as if the cases stood on a shelf there."),
            "grid_carts" to scene(AppTheme.PIXEL_VALLEY, "A 16-bit valley for a wall of cartridges."),
            "grid_boxflow" to scene(AppTheme.PS2_HAZE, "Columns in blue haze behind the 3D cases."),
            "grid_dense" to PresetBackground("Black", "So many covers are picture enough.", BackgroundStyle.BLACK),
            // TV room
            "l_tv" to own("The TV room"), "tv_boxes" to own("The TV room"), "tv_spines" to own("The TV room"), "tv_models" to own("The TV room"),
            // Dashboard
            "l_dash" to scene(AppTheme.CHILL_RAIN, "Lights behind a rainy window, soft through the glass panels."),
            "dash_wide" to scene(AppTheme.CHILL_CITY, "A city at dusk behind the panels."),
            "dash_boxes" to scene(AppTheme.CHILL_GLADE, "A dark wood with fireflies behind the panels."),
            // Live tiles
            "l_live" to scene(AppTheme.PIXEL_FLOW, "Small flat squares at the edges, as flat as the tiles.", off(f.liveLight)),
            "live_soft" to blurred("The game's art, soft: the tiles stay easy to read."),
            "live_six" to scene(AppTheme.CHILL_HEX, "Dark, with a pattern only in the corners.", off(f.liveLight)),
            // Side menu
            "l_side" to scene(AppTheme.CHILL_PEAKS, "The same view for every game: mountains and a lit cabin beside the menu.", side),
            "side_boxes" to scene(AppTheme.CHILL_GLADE, "A dark wood with fireflies beside the dark menu.", side),
            "side_turned" to scene(AppTheme.CHILL_DUNES, "Dunes at sunset over the row of cases.", side),
            "side_carts" to scene(AppTheme.CAMPFIRE, "A fire at night over the cartridges.", side),
            // Cross menu
            "l_cross" to scene(AppTheme.XMB_WAVE, "The slow wave this kind of menu is known for."),
            "cross_discs" to scene(AppTheme.CALM_RIBBON, "A quieter wave: two thin lines of light."),
            "cross_ocean" to scene(AppTheme.DEEP_SEA, "Light falling through water behind the ocean blue."),
            "cross_ember" to scene(AppTheme.CHILL_DUNES, "A red desert evening behind the ember red."),
            // Spotlight
            "l_spot" to scene(AppTheme.CHILL_POLAR, "Northern lights under the tiles, the same for every game.", spot),
            "spot_wide" to scene(AppTheme.AURORA, "A green sky over a still lake.", spot),
            "spot_row" to scene(AppTheme.STILL_DUSK, "An evening sky without a picture: calm behind the text.", spot),
            "spot_cinema" to art("The big picture is what this one is about."),
            // Icon bar
            "l_bar" to scene(AppTheme.CHILL_KOI, "A dark pond, the fish at its edges."),
            "bar_round" to scene(AppTheme.CALM_DRIFT, "Quiet dust in the dark where the art fades out."),
            "bar_low" to scene(AppTheme.CHILL_JELLY, "Jellyfish drifting above the low row."),
            // Game shelf
            "l_shelf" to scene(AppTheme.CHILL_RAIN, "A rainy window behind the shelves.", off(f.shelfBackdrop)),
            "shelf_glow" to scene(AppTheme.CHILL_LIGHT, "Morning light on the wall behind the wood.", off(f.shelfBackdrop)),
            "shelf_glass" to scene(AppTheme.CHILL_HEX, "Cool and dark behind the glass shelves.", off(f.shelfBackdrop)),
            // Console hub, Resume & discover
            "hub_std" to scene(AppTheme.CHILL_CITY, "One view for every game: a city at dusk.", hub),
            "hub_boxes" to scene(AppTheme.CHILL_PLANET, "A planet's edge under the cards."),
            "res_std" to scene(AppTheme.CHILL_CLOUDS, "One view for every game: above the clouds.", res),
            "res_theme" to scene(AppTheme.STILL_HORIZON, "Nearly plain: only a far horizon."),
            "res_boxes" to scene(AppTheme.NEBULA, "A dim cloud in space, dark where the text stands.", res),
            // Channel grid
            "chan_std" to scene(AppTheme.PLAZA, "Grey-blue with glass bubbles: made in the same spirit.", chan),
            "chan_wide" to blurred("The game's art, soft: the wide tiles stay easy to read."),
            "chan_dark" to scene(AppTheme.CALM_DRIFT, "Nearly black, with a little life in it.", chan),
            "chan_many" to scene(AppTheme.SHALLOWS, "Sunlight on shallow water behind the tiles.", chan),
            // Circuit board, Green Core
            "l_circuit" to scene(AppTheme.CIRCUIT, "Traces with current running through them, all over the screen.", off(f.circuitBackdrop)),
            "circuit_green" to scene(AppTheme.CHILL_BLADES, "Dark green glass behind the green board.", off(f.circuitBackdrop)),
            "circuit_dark" to scene(AppTheme.VECTOR, "Thin glowing lines on black.", off(f.circuitBackdrop)),
            "gc_std" to colour("Ice blue", "The same machine with a cold blue core.", set(f.gcAccent, Features.GcAccent.CYAN)),
            "gc_carousel" to colour("Lime", "A brighter core behind the carousel.", set(f.gcAccent, Features.GcAccent.LIME)),
            "gc_ice" to colour("White", "The coldest of them.", set(f.gcAccent, Features.GcAccent.WHITE)),
            "gc_amber" to colour("Red alert", "The same machine on alarm.", set(f.gcAccent, Features.GcAccent.RED)),
            // Library panel, Case stacks, Timeline
            "lib_std" to scene(AppTheme.NEBULA, "A dim cloud in space beside the panel."),
            "lib_boxes" to scene(AppTheme.CHILL_LIGHT, "Morning light on a wall behind the cases."),
            "lib_wall" to scene(AppTheme.CHILL_SILK, "Folds of light only in the corners."),
            "stacks_std" to scene(AppTheme.PS2_HAZE, "Columns in blue haze between the stacks."),
            "stacks_loader" to scene(AppTheme.CHILL_HEX, "A technical pattern in the corners."),
            "stacks_flat" to scene(AppTheme.BOLD_BANDS, "Flat colour for the flat stacks."),
            "tl_played" to scene(AppTheme.CHILL_DUNES, "A long way back, at sunset."),
            "tl_released" to scene(AppTheme.PIXEL_VALLEY, "A 16-bit valley for a walk through the years."),
            "tl_added" to scene(AppTheme.CHILL_CLOUDS, "A morning sky for what's new."),
            // Consoles, Disc station, Hero tiles
            "con_std" to scene(AppTheme.CHILL_CITY, "A city at dusk behind the pile."),
            "con_drawn" to scene(AppTheme.VECTOR, "Glowing outlines, as drawn as the consoles."),
            "disc_collection" to scene(AppTheme.HOLO_FOIL, "The colours of a disc turned in the light.", off(f.discCalm)),
            "disc_art" to blurred("The colours of the game on the disc."),
            "disc_still" to PresetBackground("Black", "Nothing moves, nothing shines: the lightest on the battery.", BackgroundStyle.BLACK),
            "ht_std" to scene(AppTheme.STILL_GLOW, "Dark and calm instead of the pale backdrop.", off(f.heroTilesPale)),
            "ht_big" to scene(AppTheme.CHILL_MOON, "The sea at night under the big row."),
            "ht_dark" to scene(AppTheme.CHILL_MESH, "Soft colours without a picture under the tiles."),
            // Two screens
            "twin_desk" to own("Squared paper"), "twin_desk_digital" to own("Squared paper"),
            "twin_icons" to own("Its own two screens"), "twin_icons_big" to own("Its own two screens"),
            "twin_showcase" to own("The game's big picture"), "twin_showcase_one" to own("The game's big picture"),
            // Record crate, Card binder
            "crate_std" to scene(AppTheme.CHILL_SHADE, "Leaf shadows on warm paper beside the light wood."),
            "crate_shop" to scene(AppTheme.CHILL_RAIN, "Rain on the shop's window."),
            "cards_std" to scene(AppTheme.CHILL_SILK, "Folds of light behind the hand of cards."),
            "cards_collector" to scene(AppTheme.HOLO_FOIL, "The shine of a holo card, all over."),
            "cards_straight" to scene(AppTheme.CHILL_MESH, "Soft colours without a picture: only the cards stand out."),
            // Cube menu, Memory card, Case flow
            "cube_std" to scene(AppTheme.PRISM_ATRIUM, "Frames of light going into the distance behind the glass.", off(f.cubeBackdrop)),
            "cube_band" to scene(AppTheme.CHILL_ORBS, "Violet glass bubbles for the lilac cube.", off(f.cubeBackdrop)),
            "cube_smoke" to scene(AppTheme.CALM_DRIFT, "Quiet grey dust for the grey glass.", off(f.cubeBackdrop)),
            "memcard_std" to scene(AppTheme.PS2_HAZE, "Columns in blue haze behind the save icons.", set(f.mcBack, Features.McBack.THEME)),
            "memcard_blue" to scene(AppTheme.CALM_RIBBON, "Blue and quiet, one ribbon of light.", set(f.mcBack, Features.McBack.THEME)),
            "memcard_rows" to scene(AppTheme.STILL_GLOW, "A calm dark blue behind the straight rows.", set(f.mcBack, Features.McBack.THEME)),
            "caseflow_std" to scene(AppTheme.CHILL_MOON, "The sea at night instead of the stage.", off(f.cfStage)),
            "caseflow_spines" to scene(AppTheme.CHILL_CITY, "A city at dusk behind the spines.", off(f.cfStage)),
            "caseflow_deep" to scene(AppTheme.CHILL_PLANET, "The planet's edge bends as the cases do.", off(f.cfStage)),
            // Their own rooms: another of their own colours, where they have one
            "box_std" to colour("Dark box", "The same cases against dark cardboard.", set(f.boxCardboard, Features.BoxCardboard.DARK)),
            "box_white" to own("The white box"), "box_messy" to own("The brown box"), "box_dark" to own("The dark box"),
            "orbit_std" to colour("Violet", "The same orbit in violet space.", set(f.odColor, Features.OdColor.VIOLET)),
            "orbit_violet" to colour("Deep blue", "The same orbit in blue space.", set(f.odColor, Features.OdColor.BLUE)),
            "orbit_graphite" to colour("Deep blue", "The same small ring in blue space.", set(f.odColor, Features.OdColor.BLUE)),
            "airy_std" to own("Light air with bubbles"), "airy_blue" to own("Light air with bubbles"), "airy_green" to own("Light air with bubbles"),
            "night_std" to colour("Emerald", "The same moon over green water.", set(f.nmColor, Features.NmColor.EMERALD)),
            "night_crimson" to colour("Midnight blue", "The same big bars under a blue sky.", set(f.nmColor, Features.NmColor.NIGHT)),
            "night_emerald" to colour("Crimson", "The same small bars under a red sky.", set(f.nmColor, Features.NmColor.CRIMSON)),
            "blades_std" to colour("Theme colour", "The blades in the colour of your theme.", set(f.blColor, Features.BlColor.THEME)),
            "blades_silver" to colour("Blue", "The same start on blue blades.", set(f.blColor, Features.BlColor.BLUE)),
            "blades_blue" to colour("Orange", "The same blades, warm.", set(f.blColor, Features.BlColor.ORANGE)),
            "bubbles_std" to colour("Mint", "A fresh green behind the bubbles.", set(f.bvWall, Features.BvWall.MINT)),
            "bubbles_live" to own("The game's art"),
            "bubbles_sunset" to colour("The game's art", "The bubbles over the picture of the game you're on.", set(f.bvWall, Features.BvWall.GAME)),
            "bubbles_night" to colour("Sunset", "The same bubbles an hour earlier.", set(f.bvWall, Features.BvWall.SUNSET)),
            "camera_std" to colour("Backlit", "The same photos on a lit screen.", set(f.pcPalette, Features.PcPalette.BACKLIT)),
            "camera_grey" to colour("Sepia", "Old photographs.", set(f.pcPalette, Features.PcPalette.SEPIA)),
            "camera_sepia" to colour("Red", "The same photos in a darkroom's light.", set(f.pcPalette, Features.PcPalette.RED)),
            "panels_std" to colour("Theme colour", "The panels in the colour of your theme.", set(f.pdColor, Features.PdColor.THEME)),
            "panels_silver" to colour("Graphite", "The same panels, dark.", set(f.pdColor, Features.PdColor.GRAPHITE)),
            "panels_graphite" to colour("Silver", "The same panels, light.", set(f.pdColor, Features.PdColor.SILVER)),
            "magazine_bold" to own("The wooden desk"), "magazine_glossy" to own("The wooden desk"), "magazine_computer" to own("The wooden desk"),
            "shop_std" to colour("Midnight blue", "The same shop, late at night.", set(f.rsWall, Features.RsWall.BLUE)),
            "shop_teal" to colour("Purple", "The same shop with purple walls.", set(f.rsWall, Features.RsWall.PURPLE)),
            "shop_midnight" to colour("Teal", "The same shop with teal walls.", set(f.rsWall, Features.RsWall.TEAL)),
            "terminal_green" to own("The green screen"), "terminal_amber" to own("The amber screen"),
            "terminal_dos" to own("The blue screen"), "terminal_white" to own("The white-on-black screen"),
            "storage_std" to colour("One wallpaper for every box", "Calmer when you go from box to box.", set(f.stWallpaper, Features.StWallpaper.ONE)),
            "storage_roomy" to colour("A wallpaper per box", "Each category in its own pattern.", set(f.stWallpaper, Features.StWallpaper.PER_BOX)),
            "files_std" to own("Deep blue"), "files_more" to own("Deep blue"), "files_six" to own("Deep blue"),
            "arcade_std" to scene(AppTheme.SYNTHWAVE, "Pink light on black instead of the carpet.", room),
            "arcade_hall" to colour("Neon stage", "The same machines on a lit stage.", set(f.arRoom, Features.ArRoom.NEON)),
            "arcade_candy" to scene(AppTheme.CHILL_CITY, "The city outside the game centre.", room),
            "arcade_bartop" to scene(AppTheme.CHILL_RAIN, "A rainy evening at the bar.", room),
            "cinema_std" to own("The dark hall"), "cinema_posters" to own("The dark hall"), "cinema_mixed" to own("The dark hall"),
            "arctic_std" to colour("Blurred fanart", "The same picture, soft: the rows are easier to read.", set(f.arArt, Features.ArArt.BLURRED)),
            "arctic_calm" to colour("Plain", "No picture at all: the calmest.", set(f.arArt, Features.ArArt.PLAIN)),
            "arctic_open" to colour("Blurred fanart", "Soft pictures behind the open rail.", set(f.arArt, Features.ArArt.BLURRED)),
            "coverdetails_std" to own("The game's art"), "coverdetails_roomy" to own("The game's art"), "coverdetails_tight" to own("The game's art"),
            "artlib_std" to own("The game's art"),
            "quest_island" to scene(AppTheme.PIXEL_WORLD, "A whole pixel world to look down on.", quest),
            "quest_sunset" to scene(AppTheme.CHILL_DUNES, "Dunes at sunset instead of the ruins.", quest),
            "quest_ocean" to scene(AppTheme.DEEP_SEA, "Light falling through water, with bubbles.", quest),
            "quest_lab" to scene(AppTheme.ENERGY_CORE, "A core of light in the dark lab.", quest),
            "pclassic_std" to own("Its own two screens"), "pclassic_digital" to own("Its own two screens"), "pclassic_pink" to own("Its own two screens"),
            "pribbon_std" to own("Its own two screens"), "pribbon_big" to own("Its own two screens"), "pribbon_purple" to own("Its own two screens")
        )
    }

    val presetIds: Set<String> get() = byPreset.keys

    fun of(presetId: String): PresetBackground? = byPreset[presetId]

    /** The background is [b] right now. */
    fun isOn(b: PresetBackground, a: AppearanceSettings): Boolean {
        if (!b.pickable) return false
        if (b.style != null && a.backgroundStyle != b.style) return false
        if (b.scene != null && a.sceneTheme != b.scene.name) return false
        if (b.options.isEmpty()) return true
        val now = Features.snapshot { it !in b.options }
        return b.options.all { (k, v) -> now[k] == v }
    }

    // What was there before you took a suggestion, so one press brings it back: "presetId|STYLE|scene|key=value|...".

    /** Your own background is remembered, and what shows now is still a suggestion you took (not something you picked since). */
    fun canGoBack(a: AppearanceSettings): Boolean {
        val b = of(Features.presetBackBefore.value.substringBefore('|')) ?: return false
        return if (b.style == null) isOn(b, a) else a.backgroundStyle == b.style && (b.scene == null || a.sceneTheme == b.scene.name)
    }

    /** You chose the suggestion of [presetId]: the settings with it (its layout options are set right away). */
    fun use(presetId: String, a: AppearanceSettings): AppearanceSettings {
        val b = of(presetId)?.takeIf { it.pickable } ?: return a
        // (From one suggestion to another: "back" still means your own.)
        val was = Features.presetBackBefore.value
        val old = if (canGoBack(a)) read(was) else null
        val opts = Features.snapshot { it !in b.options } + (old?.third?.filterKeys { it in b.options } ?: emptyMap())
        // (Options an earlier suggestion turned that this one doesn't touch go back at once.)
        old?.third?.filterKeys { it !in b.options }?.takeIf { it.isNotEmpty() }?.let { Features.restore(it) }
        Features.presetBackBefore.value = (listOf(presetId, old?.first ?: a.backgroundStyle.name, (if (old != null) old.second else a.sceneTheme).orEmpty()) +
            opts.map { "${it.key}=${it.value}" }).joinToString("|")
        Features.restore(b.options)
        return if (b.style == null) a else a.copy(backgroundStyle = b.style, sceneTheme = b.scene?.name ?: a.sceneTheme)
    }

    /** Back to the background from before. */
    fun back(a: AppearanceSettings): AppearanceSettings {
        if (!canGoBack(a)) return a
        val (style, scene, opts) = read(Features.presetBackBefore.value)
        Features.presetBackBefore.value = ""
        Features.restore(opts)
        return a.copy(backgroundStyle = BackgroundStyle.entries.firstOrNull { it.name == style } ?: a.backgroundStyle, sceneTheme = scene.ifEmpty { null })
    }

    private fun read(s: String): Triple<String, String, Map<String, String>> {
        val bits = s.split('|')
        return Triple(bits.getOrElse(1) { "" }, bits.getOrElse(2) { "" }, bits.drop(3).filter { '=' in it }.associate { it.substringBefore('=') to it.substringAfter('=') })
    }
}
