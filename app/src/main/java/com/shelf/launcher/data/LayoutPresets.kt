package com.shelf.launcher.data

import com.shelf.launcher.ui.theme.AppTheme

/**
 * A named bundle of look / layout settings. Presets only ever touch the fields
 * listed in [PresetFields] (never library, accounts, sync, hotkeys, lights,
 * music, second-screen dock apps or other device-specific keys), and never lock
 * anything: every option stays editable after applying one.
 *
 * @param theme colour theme to switch to, or null to leave the theme alone.
 */
data class LayoutPreset(
    val id: String,
    val name: String,
    val description: String,
    val builtIn: Boolean,
    val theme: AppTheme?,
    val apply: (AppearanceSettings) -> AppearanceSettings,
    /** The home layout this preset is made for (built-ins); null = your own preset (it has whatever layout you saved). */
    val layout: HomeLayout? = null,
    /** The fields this preset sets (what "(modified)" is measured on); null = every preset field (your own presets). */
    val keys: Set<String>? = null,
    /** Update 125: your own preset with everything on the home screen saved: puts it all back and returns the settings. */
    val restoreAll: (() -> AppearanceSettings?)? = null,
    /**
     * Update 162: the game look's own switches (Tile, Spines, Cartridges, 3D models, Case + disc…) a built-in preset sets
     * with its card artwork, so the look is exactly the one it names; null = left as they are (your own presets, and the
     * layouts that draw the games their own way).
     */
    val look: PresetLook? = null,
    /** Update 162: the layout's own options and the carousel's view, as Features key -> value text (Features.restore). */
    val features: Map<String, String> = emptyMap(),
    /** Update 162: the carousel on (true) or off (false) for [layout]; null = left as it is. */
    val carousel: Boolean? = null,
    /** 848: the Edit Home parts (logo, achievements, news, description...) it puts on [layout] (PresetParts); your own are never touched. */
    val parts: List<PresetPart> = emptyList()
)

/**
 * Update 162: the switches that make one game look out of a card artwork (as Settings › Game look and the R1 Game look
 * tile set them, GameLookPicker.kt). All off = the plain look of the artwork (Covers, Real cases, Cartridges & discs…).
 */
data class PresetLook(
    val tiles: Boolean = false,
    val spines: Boolean = false,
    val carts: Boolean = false,
    val models: Boolean = false,
    val discInCase: Boolean = false,
    val disc3d: Boolean = false,
    val leaning: Boolean = false
) {
    /**
     * The look's name for a preset's summary ("games as …"); null = the card artwork's own name (Covers, Cases…).
     * Update 202: named as the game look's choices call it now (it was Tile, 3D cartridges, Case + its media…).
     */
    fun label(): String? = when {
        tiles -> "Square tiles"
        spines -> "Spines"
        carts -> "Cartridges & discs, disc games on a cartridge"
        models -> "Cartridges & discs"
        leaning -> "Cases with the disc or cartridge beside them"
        disc3d -> "Cases with the disc half out (3D case)"
        discInCase -> "Cases with the disc half out"
        else -> null
    }
}

/** The fields presets control, as name -> string so snapshots survive enum renames. */
object PresetFields {
    private class F(val key: String, val get: (AppearanceSettings) -> String, val set: (AppearanceSettings, String) -> AppearanceSettings?)

    private inline fun <reified E : Enum<E>> e(
        key: String, crossinline get: (AppearanceSettings) -> E, crossinline set: (AppearanceSettings, E) -> AppearanceSettings
    ) = F(key, { get(it).name }, { s, v -> enumValues<E>().firstOrNull { it.name == v }?.let { set(s, it) } })

    private fun i(key: String, get: (AppearanceSettings) -> Int, set: (AppearanceSettings, Int) -> AppearanceSettings) =
        F(key, { get(it).toString() }, { s, v -> v.toIntOrNull()?.let { set(s, it) } })

    private fun b(key: String, get: (AppearanceSettings) -> Boolean, set: (AppearanceSettings, Boolean) -> AppearanceSettings) =
        F(key, { get(it).toString() }, { s, v -> if (v == "true" || v == "false") set(s, v == "true") else null })

    private val fields: List<F> = listOf(
        // The home layout (row, tiles, hero, grid, TV room, the style homes). Saved presets from before it was a
        // field simply don't have it, so applying them keeps the layout you're on.
        e("homeLayout", { it.homeLayout }, { s, v -> s.copy(homeLayout = v) }),
        e("dockPosition", { it.dockPosition }, { s, v -> s.copy(dockPosition = v) }),
        e("tileDockPosition", { it.tileDockPosition }, { s, v -> s.copy(tileDockPosition = v) }),
        e("focusPosition", { it.focusPosition }, { s, v -> s.copy(focusPosition = v) }),
        e("focusedCardStyle", { it.focusedCardStyle }, { s, v -> s.copy(focusedCardStyle = v) }),
        // The game look (covers, cases, cartridges / discs…), one for every layout since update 82.
        e("cardArtType", { it.cardArtType }, { s, v -> s.copy(cardArtType = v) }),
        e("cardSize", { it.cardSize }, { s, v -> s.copy(cardSize = v) }),
        i("tileScale", { it.tileScale }, { s, v -> s.copy(tileScale = v.coerceIn(TILE_SCALE_MIN, TILE_SCALE_MAX)) }),
        e("cardCorners", { it.cardCorners }, { s, v -> s.copy(cardCorners = v) }),
        e("otherGamesLook", { it.otherGamesLook }, { s, v -> s.copy(otherGamesLook = v) }),
        e("focusEffect", { it.focusEffect }, { s, v -> s.copy(focusEffect = v) }),
        b("focusBorder", { it.focusBorder }, { s, v -> s.copy(focusBorder = v) }),
        b("tiltOthers", { it.tiltOthers }, { s, v -> s.copy(tiltOthers = v) }),
        e("infoSpacing", { it.infoSpacing }, { s, v -> s.copy(infoSpacing = v) }),
        e("density", { it.density }, { s, v -> s.copy(density = v) }),
        e("categoryBar", { it.categoryBar }, { s, v -> s.copy(categoryBar = v) }),
        e("categorySide", { it.categorySide }, { s, v -> s.copy(categorySide = v) }),
        e("categoryScreen", { it.categoryScreen }, { s, v -> s.copy(categoryScreen = v) }),
        e("categoryTileArt", { it.categoryTileArt }, { s, v -> s.copy(categoryTileArt = v) }),
        e("categoryTileStyle", { it.categoryTileStyle }, { s, v -> s.copy(categoryTileStyle = v) }),
        e("titlePlacement", { it.titlePlacement }, { s, v -> s.copy(titlePlacement = v) }),
        e("nameSide", { it.nameSide }, { s, v -> s.copy(nameSide = v) }),
        e("nameBackdrop", { it.nameBackdrop }, { s, v -> s.copy(nameBackdrop = v) }),
        e("logoPlacement", { it.logoPlacement }, { s, v -> s.copy(logoPlacement = v) }),
        b("showGameLogos", { it.showGameLogos }, { s, v -> s.copy(showGameLogos = v) }),
        b("showLegend", { it.showLegend }, { s, v -> s.copy(showLegend = v) }),
        b("showStatusBar", { it.showStatusBar }, { s, v -> s.copy(showStatusBar = v) }),
        e("backgroundStyle", { it.backgroundStyle }, { s, v -> s.copy(backgroundStyle = v) }),
        // (858: with the background goes its scene - Undo put the style back and left the scene of a suggested background there.)
        F("sceneTheme", { it.sceneTheme.orEmpty() }, { s, v -> s.copy(sceneTheme = v.takeIf { n -> AppTheme.values().any { it.name == n } }) }),
        e("heroFit", { it.heroFit }, { s, v -> s.copy(heroFit = v) }),
        b("sharpHeroes", { it.sharpHeroes }, { s, v -> s.copy(sharpHeroes = v) }),
        e("rowInfo", { it.rowInfo }, { s, v -> s.copy(rowInfo = v) }),
        b("videoPreviews", { it.videoPreviews }, { s, v -> s.copy(videoPreviews = v) }),
        b("playtimeOnHome", { it.playtimeOnHome }, { s, v -> s.copy(playtimeOnHome = v) }),
        b("bannerButtons", { it.bannerButtons }, { s, v -> s.copy(bannerButtons = v) }),
        b("trophyOnBanner", { it.trophyOnBanner }, { s, v -> s.copy(trophyOnBanner = v) }),
        b("progressOnBanner", { it.progressOnBanner }, { s, v -> s.copy(progressOnBanner = v) }),
        b("coverAchievements", { it.coverAchievements }, { s, v -> s.copy(coverAchievements = v) }),
        b("achievementsOnCards", { it.achievementsOnCards }, { s, v -> s.copy(achievementsOnCards = v) }),
        b("favoriteStar", { it.favoriteStar }, { s, v -> s.copy(favoriteStar = v) }),
        b("lastPlayedOnBanner", { it.lastPlayedOnBanner }, { s, v -> s.copy(lastPlayedOnBanner = v) }),
        b("useSecondScreen", { it.useSecondScreen }, { s, v -> s.copy(useSecondScreen = v) }),
        e("secondPage", { it.secondPage }, { s, v -> s.copy(secondPage = v) }),
        e("secondArtType", { it.secondArtType }, { s, v -> s.copy(secondArtType = v) }),
        e("introStyle", { it.introStyle }, { s, v -> s.copy(introStyle = v) })
    )

    val keys: Set<String> get() = fields.map { it.key }.toSet()

    /** Current values of every preset-controlled field. */
    fun read(s: AppearanceSettings): Map<String, String> = fields.associate { it.key to it.get(s) }

    /** Writes [values] onto [s]; unknown keys or values (renamed enums) are skipped. */
    fun write(s: AppearanceSettings, values: Map<String, String>): AppearanceSettings {
        var out = s
        for (f in fields) {
            val v = values[f.key] ?: continue
            out = f.set(out, v) ?: out
        }
        return out
    }
}

object LayoutPresets {
    /**
     * What a built-in preset sets: the home layout, the game look and where things sit — never the theme, the
     * background, the categories, the second screen or anything else. Each starts from Voltcap's standard values for
     * these (so every preset is the same whatever you had), then its own changes on top. Update 162: with the game
     * look's own switches ([LayoutPreset.look]), the layout's own options and its carousel ([LayoutPreset.features],
     * [LayoutPreset.carousel]) — the same set for every preset of one layout, so going from one to another always
     * lands on exactly what it says.
     */
    val BUILT_IN_KEYS: Set<String> = setOf(
        "homeLayout", "cardArtType", "dockPosition", "tileDockPosition", "focusPosition", "focusedCardStyle", "cardSize", "tileScale",
        "cardCorners", "otherGamesLook", "focusEffect", "tiltOthers", "infoSpacing", "titlePlacement", "showGameLogos", "rowInfo"
    )

    /** Update 162: what a preset sets on a layout that draws its games its own way (it keeps your game look). */
    private val KEEP_LOOK_KEYS: Set<String> = BUILT_IN_KEYS - "cardArtType"

    private fun preset(
        id: String, layout: HomeLayout, name: String, description: String,
        /** Update 162: the game look's switches (all off: the artwork's plain look); null keeps your game look as it is. */
        look: PresetLook? = PresetLook(),
        /** Update 162: the layout's own options (and the carousel's view). */
        options: List<Pair<String, String>> = emptyList(),
        /** Update 162: the carousel for this layout on / off (null: left as it is). */
        carousel: Boolean? = null,
        tweak: (AppearanceSettings) -> AppearanceSettings = { it }
    ): LayoutPreset {
        val keys = if (look == null) KEEP_LOOK_KEYS else BUILT_IN_KEYS
        return LayoutPreset(id, name, description, true, null, { cur ->
            val std = PresetFields.read(AppearanceSettings()).filterKeys { it in keys }
            tweak(PresetFields.write(cur, std).copy(homeLayout = layout))
        }, layout, keys, look = look, features = options.toMap(), carousel = carousel, parts = PresetParts.of(id))
    }

    // ---- Update 162: each layout's own options as its presets set them (the defaults are Voltcap's own) ----

    /** One setting as a preset sets it: its key and its value as text (as Features.snapshot writes it). */
    private fun <T> o(p: Features.Pref<T>, v: T = p.default): Pair<String, String> = p.key to when (v) {
        is Enum<*> -> v.name
        is Set<*> -> v.joinToString(",")
        else -> v.toString()
    }

    /**
     * The carousel's view (shared by every carousel), with its games all the way to the screen's edges; the 3D-case
     * views come with their glossy floor and dark stage (as picking them in Settings does) and the case you're on facing you.
     */
    private fun view(v: com.shelf.launcher.ui.CarouselView): List<Pair<String, String>> = buildList {
        add(o(Features.carouselView, v))
        add(o(Features.carouselEdge, true))
        if (v.cases) {
            add(o(Features.carouselReflect, true))
            add(o(Features.carouselStage, true))
            add(o(Features.pickedFaces, true))
        }
    }

    /** 848: the Voltcap row's game header (name, stat boxes, Play): off where the game's logo stands in its place (PresetParts); there
     *  the small logo by the name steps aside too (PresetParts.logoStands), so the logo is there once. */
    private fun headerOpts(on: Boolean) = listOf(o(Features.homeHeader, on))
    /** 848: firmer glass (the slider's own start is 62): small dark text on it was grey on grey over a dark picture. */
    private fun dashOpts() = listOf(o(Features.dashOpacity, 95))
    private fun tileOpts(big: Boolean = false, plain: Boolean = true) = listOf(o(Features.tileBig, big), o(Features.tileSwitchPlain, plain))
    private fun crossOpts(tint: Features.CrossTint = Features.CrossTint.THEME) = listOf(o(Features.crossTint, tint))
    private fun gcOpts(browse: Features.GcBrowse, accent: Features.GcAccent, glow: Int = Features.gcGlow.default) = listOf(
        o(Features.gcBrowse, browse), o(Features.gcAccent, accent), o(Features.gcGlow, glow), o(Features.gcSphereSpeed), o(Features.gcBgMotion), o(Features.gcReducedMotion)
    )
    private fun gridOpts(tiles: Boolean = false) = listOf(o(Features.gridTiles, tiles))
    private fun heroOpts(side: Features.HeroSideCovers = Features.HeroSideCovers.ALL) = listOf(o(Features.heroSideCovers, side))
    // (Update 241, #110: every TV room preset sets "the case you're on facing you" — it was only in the Cartridges one,
    // so going from it to another TV preset left it as that one had it.)
    private fun tvOpts(games: com.shelf.launcher.ui.TvRoom.Games = com.shelf.launcher.ui.TvRoom.Games.SPINES) =
        listOf(o(Features.tvRoomGames, games), o(Features.pickedFaces, true))
    // (Update 241, #110: the options the Live tiles, Spotlight and Icon bar presets differ by — those layouts draw their
    // tiles with fixed corners and (Live, Icon bar) no focus glow, so corners / glow alone never told their presets apart.)
    private fun liveOpts(art: Boolean = false, page: Features.LivePage = Features.LivePage.BIG_FOUR) =
        listOf(o(Features.liveLight, !art), o(Features.liveArt, art), o(Features.livePage, page))
    private fun spotOpts(shape: Features.TileShape = Features.TileShape.SQUARE, look: Features.SpotLook = Features.SpotLook.HOME_MENU) =
        listOf(o(Features.spotLook, look), o(Features.spotShape, shape), o(Features.spotTilesAt, Features.SpotSide.TOP))
    private fun barOpts(art: Boolean = false, at: Features.SpotSide = Features.SpotSide.TOP) =
        listOf(o(Features.barSquares, true), o(Features.barArt, art), o(Features.barGamesAt, at))
    private fun shelfOpts(stand: Features.ShelfStand = Features.ShelfStand.SPINES, wood: Features.ShelfLook = Features.ShelfLook.DARK) =
        listOf(o(Features.shelfStand, stand), o(Features.shelfLook, wood))
    private fun hubOpts(art: Boolean = true) = listOf(o(Features.hubArt, art), o(Features.resNextAch))
    private fun resumeOpts(art: Boolean = true) = listOf(o(Features.resArt, art), o(Features.resNextAch))
    private fun chanOpts(cols: Int = Features.chanCols.default, pale: Boolean = true, art: Boolean = false, palette: Features.ChanPalette = Features.ChanPalette.PALE) =
        listOf(o(Features.chanPalette, palette.name), o(Features.chanDark, palette == Features.ChanPalette.OLED), o(Features.chanCols, cols), o(Features.chanLight, pale), o(Features.chanArt, art))
    private fun circuitOpts(colors: Features.CircuitColors = Features.CircuitColors.THEME) =
        listOf(o(Features.circuitColors, colors), o(Features.circuitCurrent), o(Features.circuitLabels), o(Features.circuitBackdrop))
    private fun libOpts(cols: Int = Features.libCols.default, panel: Boolean = true) =
        listOf(o(Features.libCols, cols), o(Features.libPanel, panel), o(Features.libTabs, true))
    private fun stacksOpts(depth: Boolean = true, toolbar: Boolean = true, mirror: Boolean = true, cases3d: Boolean = true) = listOf(
        o(Features.stacksDepth, depth), o(Features.stacksToolbar, toolbar), o(Features.stacksBar, true),
        o(Features.stacksMirror, mirror), o(Features.stacks3d, cases3d), o(Features.pickedFaces, true)
    )
    private fun timelineOpts(by: Features.TimelineBy) = listOf(o(Features.timelineBy, by), o(Features.timelineDates, true))
    private fun consoleOpts(photos: Boolean = true, games: Int = Features.consoleStackGames.default) =
        listOf(o(Features.consolePhotos, photos), o(Features.consoleStackGames, games))
    private fun discOpts(player: Features.DiscPlayerLook = Features.DiscPlayerLook.PLAYER, calm: Boolean = true, spin: Boolean = true, blur: Int = Features.discBlur.default) =
        listOf(o(Features.discPlayer, player), o(Features.discCalm, calm), o(Features.discSpin, spin), o(Features.discAbout, true), o(Features.discBlur, blur))
    private fun heroTilesOpts(rows: Int = Features.heroTilesRows.default, size: Int = Features.heroTilesSize.default, pale: Boolean = true) =
        listOf(o(Features.heroTilesRows, rows), o(Features.heroTilesSize, size), o(Features.heroTilesDock, true), o(Features.heroTilesPale, pale))
    private fun twinDeskOpts(clock: Features.TwinClock = Features.TwinClock.ANALOGUE) = listOf(o(Features.twinClock, clock), o(Features.twinCalendar, true))
    private fun twinIconsOpts(cols: Int = Features.twinCols.default) = listOf(o(Features.twinCols, cols))
    private fun crateOpts(wood: Features.CrateWood = Features.CrateWood.LIGHT) = listOf(o(Features.crateSpin, true), o(Features.crateWood, wood))
    private fun cardsOpts(fan: Int = Features.cardsFan.default, frame: Features.CardFrame = Features.CardFrame.CONSOLE) =
        listOf(o(Features.cardsFan, fan), o(Features.cardsSheen, true), o(Features.cardsFrame, frame))

    // (Update 239, #93: the Cube menu's own options.)
    private fun cubeOpts(
        dock: Features.CubeDock = Features.CubeDock.LEFT, home: Boolean = true,
        tint: Features.CubeTint = Features.CubeTint.INDIGO, face: Features.CubeFace = Features.CubeFace.LOGO
    ) = listOf(
        o(Features.cubeHome, home), o(Features.cubeDock, dock), o(Features.cubeFace, face), o(Features.cubeTint, tint),
        o(Features.cubeExtraFaces), o(Features.cubeIdle), o(Features.cubeSize), o(Features.cubeBackdrop), o(Features.cubeReducedMotion)
    )

    /** Update 330: Memory card's options. */
    private fun memCardOpts(back: Features.McBack = Features.McBack.GREY, size: Features.McSize = Features.McSize.MEDIUM,
                            arrange: Features.McArrange = Features.McArrange.LOOSE) = listOf(
        o(Features.mcSize, size), o(Features.mcSpacing), o(Features.mcArrange, arrange), o(Features.mcDepth), o(Features.mcSelected),
        o(Features.mcBack, back), o(Features.mcSaveIcons), o(Features.mcTitle), o(Features.mcHints), o(Features.mcFloat)
    )

    /** Update 330: Case flow's options. */
    private fun caseFlowOpts(side: Features.CfSide = Features.CfSide.FRONTS, curve: Int = 45, reflect: Boolean = true) = listOf(
        o(Features.cfSide, side), o(Features.cfCurve, curve), o(Features.cfSpacing), o(Features.cfSize), o(Features.cfAngle),
        o(Features.cfPitch), o(Features.cfSpeed), o(Features.cfReflect, reflect), o(Features.cfStage), o(Features.cfTitle)
    )

    /** Update 330: phase 2 layouts' options. */
    private fun boxOpts(arrange: Features.BoxArrange = Features.BoxArrange.NEAT, board: Features.BoxCardboard = Features.BoxCardboard.KRAFT,
                        size: Features.BoxCaseSize = Features.BoxCaseSize.MEDIUM, label: Features.BoxLabel = Features.BoxLabel.STICKER) = listOf(
        o(Features.boxArrange, arrange), o(Features.boxSpacing), o(Features.boxLift), o(Features.boxTilt), o(Features.boxCaseSize, size),
        o(Features.boxLabel, label), o(Features.boxSwitch), o(Features.boxCardboard, board), o(Features.boxSpeed)
    )
    private fun orbitOpts(color: Features.OdColor = Features.OdColor.BLUE, ring: Features.OdRing = Features.OdRing.NORMAL) = listOf(
        o(Features.odRing, ring), o(Features.odTilt), o(Features.odColor, color), o(Features.odSpin), o(Features.odStars)
    )
    private fun airyOpts(accent: Features.AhAccent = Features.AhAccent.ORANGE, size: Features.AhSize = Features.AhSize.MEDIUM) = listOf(
        o(Features.ahSize, size), o(Features.ahAccent, accent), o(Features.ahCurve), o(Features.ahBubbles), o(Features.ahLcd)
    )
    private fun nightOpts(color: Features.NmColor = Features.NmColor.NIGHT, rows: Features.NmRows = Features.NmRows.SEVEN) = listOf(
        o(Features.nmRows, rows), o(Features.nmColor, color), o(Features.nmMoon), o(Features.nmWater)
    )
    private fun bladesOpts(color: Features.BlColor = Features.BlColor.GREEN, start: Features.BlStart = Features.BlStart.GAMES) = listOf(
        o(Features.blColor, color), o(Features.blStart, start), o(Features.blBadges), o(Features.blMotion), o(Features.blSounds)
    )
    private fun bubblesOpts(wall: Features.BvWall = Features.BvWall.SKY, opens: Features.BvOpens = Features.BvOpens.BUBBLES) = listOf(
        o(Features.bvOpens, opens), o(Features.bvWall, wall), o(Features.bvFolders), o(Features.bvFloat), o(Features.bvSounds)
    )
    private fun cameraOpts(pal: Features.PcPalette = Features.PcPalette.GREEN, shift: Features.PcShift = Features.PcShift.SHUTTER) = listOf(
        o(Features.pcPalette, pal), o(Features.pcShift, shift), o(Features.pcGrid), o(Features.pcSounds)
    )
    private fun panelsOpts(color: Features.PdColor = Features.PdColor.GREEN) = listOf(
        o(Features.pdColor, color), o(Features.pdStart), o(Features.pdProfile), o(Features.pdSounds)
    )
    private fun magazineOpts(style: Features.MgStyle = Features.MgStyle.BOLD) = listOf(
        o(Features.mgStyle, style), o(Features.mgShot), o(Features.mgDesk), o(Features.mgSounds)
    )
    private fun shopOpts(wall: Features.RsWall = Features.RsWall.PURPLE, cases: Features.RsCases = Features.RsCases.CASES) = listOf(
        o(Features.rsCases, cases), o(Features.rsRows), o(Features.rsWall, wall), o(Features.rsNeon), o(Features.rsSounds)
    )
    private fun terminalOpts(theme: Features.TmTheme = Features.TmTheme.GREEN, crt: Features.TmCrt = Features.TmCrt.LIGHT) = listOf(
        o(Features.tmTheme, theme), o(Features.tmCrt, crt), o(Features.tmPixel), o(Features.tmBoot), o(Features.tmSounds)
    )
    private fun storageOpts(size: Features.StSize = Features.StSize.COMPACT, wall: Features.StWallpaper = Features.StWallpaper.PER_BOX) = listOf(
        o(Features.stSize, size), o(Features.stSpacing), o(Features.stWallpaper, wall), o(Features.stPreview), o(Features.stCursor), o(Features.stMotion)
    )
    private fun fileOpts(page: Features.FsPage = Features.FsPage.FOUR, colors: Features.FsColors = Features.FsColors.BRIGHT) = listOf(
        o(Features.fsPage, page), o(Features.fsSpacing), o(Features.fsBounce), o(Features.fsColors, colors), o(Features.fsSounds), o(Features.fsPattern)
    )

    // (847: the eight layouts that had no preset of their own)
    private fun arcadeOpts(mode: Features.ArMode = Features.ArMode.SHOWCASE, cab: Features.ArCab = Features.ArCab.UPRIGHT, room: Features.ArRoom = Features.ArRoom.CARPET) = listOf(
        o(Features.arMode, mode), o(Features.arCab, cab), o(Features.arRoom, room), o(Features.arView), o(Features.arSpacing), o(Features.arScreen), o(Features.arSideArt), o(Features.arCrt), o(Features.arcadeGameColors)
    )
    private fun cinemaOpts(hero: Features.CnHero = Features.CnHero.BIG, tiles: Features.CnTiles = Features.CnTiles.WIDE, accent: Features.CnAccent = Features.CnAccent.CINEMA) = listOf(
        o(Features.cnHero, hero), o(Features.cnTiles, tiles), o(Features.cnAccent, accent), o(Features.cnSpacing), o(Features.cnLogo), o(Features.cnRowContinue), o(Features.cnRowFav), o(Features.cnRowMost), o(Features.cnRowNew)
    )
    private fun arcticOpts(nav: Features.ArNav = Features.ArNav.FOLD, art: Features.ArArt = Features.ArArt.FANART, first: Features.ArFirst = Features.ArFirst.SPOTLIGHT) = listOf(
        o(Features.arNav, nav), o(Features.arArt, art), o(Features.arFirst, first), o(Features.arClock), o(Features.arRowContinue), o(Features.arRowFav), o(Features.arRowMost), o(Features.arRowNew)
    )
    private fun questOpts(theme: Features.PqTheme = Features.PqTheme.ISLAND, media: Features.PqMedia = Features.PqMedia.CARTS, size: Features.PqSize = Features.PqSize.MEDIUM) = listOf(
        o(Features.pqTheme, theme), o(Features.pqBackground), o(Features.pqAccent), o(Features.pqMedia, media), o(Features.pqSize, size), o(Features.pqDescription), o(Features.pqScreenshots)
    )
    private fun pocketClassicOpts(accent: String = Features.classicAccent.default, analogue: Boolean = true) = listOf(
        o(Features.classicAccent, accent), o(Features.classicAnalogue, analogue), o(Features.classicCalendar), o(Features.classicToolbar), o(Features.classicArt), o(Features.classicTopArt)
    )
    private fun pocketRibbonOpts(accent: String = Features.ribbonAccent.default, icon: Int = Features.ribbonIcon.default, cart: Boolean = true) = listOf(
        o(Features.ribbonAccent, accent), o(Features.ribbonTop), o(Features.ribbonIcon, icon), o(Features.ribbonGap), o(Features.ribbonNames), o(Features.ribbonStatus), o(Features.ribbonGlow), o(Features.ribbonCart, cart)
    )

    private val CASES = PresetLook()

    /** A few presets for each home layout, made for it (Settings › Home › Layout & presets; update 162: every layout has its own). */
    val builtIns: List<LayoutPreset> = listOf(
        // Voltcap row (update 162: the carousel off in the row presets, on in the carousel ones).
        preset("row_std", HomeLayout.CLASSIC, "Voltcap standard",
            "The row along the bottom, the game you're on unfolded into a wide capsule at the left, covers after it.", options = headerOpts(true), carousel = false),
        preset("row_shelf", HomeLayout.CLASSIC, "Cover shelf",
            "Big covers with the one you're on in the middle; the others dimmed and tilting away as you scroll.", options = headerOpts(false), carousel = false) { s ->
            s.copy(focusedCardStyle = FocusedCardStyle.COVER, focusPosition = FocusPosition.CENTER, cardSize = CardSize.LARGE,
                otherGamesLook = OtherGamesLook.DIMMED, tiltOthers = true, focusEffect = FocusEffect.GLOW)
        },
        // (Update 162: "Disc collection" is the Disc station's own preset now; this one is the row of discs.)
        preset("row_discs", HomeLayout.CLASSIC, "Disc row",
            "Every game as its disc in a centred row (cartridge games on a plain CD with their label), a soft glow on the one you're on.", options = headerOpts(false), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.DISC, focusedCardStyle = FocusedCardStyle.COVER, focusPosition = FocusPosition.CENTER,
                focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Tile home is no longer a layout (update 112): its presets are the Voltcap row with the Tile look.
        // (Update 235, #15/#16: Tile home is a layout again — its own presets are further down; these stay the row
        // with the Square tile look.)
        preset("l_tiles", HomeLayout.CLASSIC, "Tile row",
            "Big rounded square covers in one row, the name above the one you're on.", look = PresetLook(tiles = true), options = headerOpts(true), carousel = false) { s ->
            s.copy(cardCorners = CardCorners.ROUND, focusEffect = FocusEffect.GLOW)
        },
        preset("tiles_big", HomeLayout.CLASSIC, "Big tiles",
            "The same tiles a good deal bigger, in the middle of the screen — easy to read on a small handheld.", look = PresetLook(tiles = true), options = headerOpts(true), carousel = false) { s ->
            s.copy(cardCorners = CardCorners.ROUND, focusEffect = FocusEffect.GLOW, cardSize = CardSize.LARGE, dockPosition = DockPosition.MIDDLE)
        },
        preset("tiles_media", HomeLayout.CLASSIC, "Cartridges & discs",
            "Each game as the real thing — its cartridge, card or disc — standing in the row, the one you're on in the middle.", options = headerOpts(false), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CARTRIDGE_DISC, focusedCardStyle = FocusedCardStyle.COVER, focusPosition = FocusPosition.CENTER,
                focusEffect = FocusEffect.GLOW)
        },
        // Update 162: the carousel views on the row.
        preset("row_arch", HomeLayout.CLASSIC, "Arch row",
            "The games fanned in an arch across the screen: the one you're on raised and bigger in front, each step out lower, smaller and leaning outward.",
            options = headerOpts(false) + view(com.shelf.launcher.ui.CarouselView.ARCH), carousel = true) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("row_recede", HomeLayout.CLASSIC, "Receding row",
            "The game you're on big near the left edge, the next ones smaller and turned a little away, stepping back into the distance.",
            options = headerOpts(false) + view(com.shelf.launcher.ui.CarouselView.RECEDE), carousel = true) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // (Update 235, #15/#16: Tile home's own presets. It draws its games as square tiles itself, so your game look
        // and the Square tile look stay as they are; the carousel off.)
        preset("tile_home", HomeLayout.TILES, "Tile home",
            "Big square tiles in one row, the name above the one you're on with a ring round it, round shortcut buttons under the row.",
            look = null, options = tileOpts(), carousel = false),
        preset("tile_home_big", HomeLayout.TILES, "Big tile home",
            "The same tiles a good deal bigger, in the middle of the screen — easy to read on a small handheld.",
            look = null, options = tileOpts(), carousel = false) { s ->
            s.copy(tileScale = 130, tileDockPosition = DockPosition.MIDDLE)
        },
        // Update 847 (owner's picture of 26 Dec).
        preset("tile_home_cover", HomeLayout.TILES, "Big cover",
            "The game you're on as a big tall cover with its name and play time beside it, over the game's own art; your collections as folders, round buttons at the top.",
            look = null, options = tileOpts(big = true, plain = false), carousel = false),
        preset("tile_home_cover_plain", HomeLayout.TILES, "Big cover, calm",
            "The same big cover on a plain calm grey: only the games stand out.",
            look = null, options = tileOpts(big = true), carousel = false),
        // Hero carousel (update 162: the whole column of covers, the column standing still).
        preset("l_hero", HomeLayout.HERO, "Hero carousel",
            "The game's art full screen with its logo, a curved column of covers beside it.", options = heroOpts(), carousel = false) { s ->
            s.copy(showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        preset("hero_boxes", HomeLayout.HERO, "Hero with boxes",
            "The same, with the console's real cases in the column instead of plain covers.", options = heroOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CASE, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        preset("hero_discs", HomeLayout.HERO, "Hero with discs",
            "Discs down the column beside the full-screen art.", options = heroOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.DISC, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        // Grid (update 162: the game look's own shapes, not square tiles; the carousel off but in Box flow).
        preset("l_grid", HomeLayout.GRID, "Cover wall",
            "The whole category as covers filling the screen, a glow on the one you're on.", options = gridOpts(), carousel = false) { s ->
            s.copy(cardSize = CardSize.MEDIUM, focusEffect = FocusEffect.GLOW)
        },
        preset("grid_capsules", HomeLayout.GRID, "Capsule grid",
            "Fewer, bigger cards: every game as its wide capsule art.", options = gridOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CAPSULE, cardSize = CardSize.LARGE, focusEffect = FocusEffect.GLOW)
        },
        preset("grid_boxes", HomeLayout.GRID, "Box collection",
            "Lots of small cases at their real sizes side by side, like a shelf seen from the front.", options = gridOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CASE_REAL, cardSize = CardSize.MEDIUM, cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        // Update 162.
        preset("grid_carts", HomeLayout.GRID, "Cartridge wall",
            "Every game as a cartridge on the wall: its own for cartridge consoles, your cartridge pack for discs and the rest.",
            look = PresetLook(carts = true), options = gridOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CARTRIDGE_DISC, cardSize = CardSize.MEDIUM, focusEffect = FocusEffect.GLOW)
        },
        preset("grid_boxflow", HomeLayout.GRID, "Box flow",
            "Real 3D cases packed tight either side of the one you're on, turned to their spines; moving, the next one slides out and turns to face you.",
            look = CASES, options = gridOpts() + view(com.shelf.launcher.ui.CarouselView.BOX_FLOW), carousel = true) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        // TV room (update 162: the games beside the TV as a grid in the game look, or the carousel).
        preset("l_tv", HomeLayout.TV, "TV room",
            "The game plays on an old TV, its cartridges and discs beside it, the story underneath.", options = tvOpts()) { s ->
            s.copy(cardArtType = CardArtType.CARTRIDGE_DISC, focusEffect = FocusEffect.GLOW)
        },
        preset("tv_boxes", HomeLayout.TV, "TV room with boxes",
            "The same room with the games' cases beside the TV.", options = tvOpts()) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        // Update 162.
        preset("tv_spines", HomeLayout.TV, "TV room · spine wall",
            "Beside the TV a carousel of 3D cases: the one you're on facing you, the others turned to their spines and packed tight.",
            look = CASES, options = tvOpts(com.shelf.launcher.ui.TvRoom.Games.CAROUSEL) + view(com.shelf.launcher.ui.CarouselView.SPINE_WALL)) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        // (Update 200: renamed from "TV room · 3D models" — the 3D cartridges look draws the drawn shells now; its id stays.)
        // (Update 202: "Cartridges", as Game look calls it now — it uses your Cartridge choice, real shells by default.)
        // (Update 241, #110: it set the same look as "TV room" — every Cartridges & discs look is drawn on the 3D finish since
        // update 202, so models = true changed nothing and the two were the same room. Now every game is a cartridge, disc
        // games too, as its name says; "TV room" keeps the discs as discs.)
        preset("tv_models", HomeLayout.TV, "TV room · Cartridges",
            "Every game as a 3D cartridge beside the TV — each console's real shell, disc games on your cartridge pack — the one you're on facing you.",
            look = PresetLook(carts = true, models = true), options = tvOpts()) { s ->
            s.copy(cardArtType = CardArtType.CARTRIDGE_DISC, focusEffect = FocusEffect.GLOW)
        },
        // Dashboard
        preset("l_dash", HomeLayout.DASH, "Dashboard",
            "Glass panels: a round-button menu, the game big in Now playing, Quick access as covers.", options = dashOpts()) { s ->
            s.copy(cardCorners = CardCorners.ROUNDED, focusEffect = FocusEffect.GLOW)
        },
        preset("dash_wide", HomeLayout.DASH, "Dashboard · wide art",
            "The same panels with every game as its wide capsule art.", options = dashOpts()) { s ->
            s.copy(cardArtType = CardArtType.CAPSULE, cardCorners = CardCorners.ROUNDED, focusEffect = FocusEffect.GLOW)
        },
        // Live tiles
        preset("l_live", HomeLayout.LIVE, "Live tiles",
            "Flat square tiles on a pale backdrop, one big and four small, no glow — clean and calm.", options = liveOpts()) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.NONE)
        },
        // (Update 241, #110: was "Soft tiles" — rounded corners and a glow, but Live tiles draws its tiles square and
        // without a glow whatever those say, so it looked exactly like "Live tiles". Its id stays.)
        preset("live_soft", HomeLayout.LIVE, "Live tiles on art",
            "The same flat tiles over the game's own art instead of the pale backdrop.", options = liveOpts(art = true)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.NONE)
        },
        // Side menu (update 162: the row along the bottom, or the turned row of cases).
        preset("l_side", HomeLayout.SIDE, "Side menu",
            "A dark menu with an emblem, the game's art behind it, square covers along the bottom.", carousel = false) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("side_boxes", HomeLayout.SIDE, "Side menu with boxes",
            "The same with the games' real cases along the bottom.", carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CASE, cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("side_turned", HomeLayout.SIDE, "Side menu · turned row",
            "The same menu with the games as a row of 3D cases along the bottom, each turned a little so its spine shows.",
            look = CASES, options = view(com.shelf.launcher.ui.CarouselView.TURNED), carousel = true) { s ->
            s.copy(cardArtType = CardArtType.CASE, cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        // Cross menu
        preset("l_cross", HomeLayout.CROSS, "Cross menu",
            "Categories as icons across the screen, the games as a list going down, with their covers.", options = crossOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // (Update 241, #110: was "Cross menu with discs" — the Cross menu's list always shows wide art (or square tiles
        // with the Tile look), never discs, so it looked exactly like "Cross menu". Now the list's square tiles; id kept.)
        preset("cross_discs", HomeLayout.CROSS, "Cross menu · square tiles",
            "The same list with each game as a rounded square tile instead of its wide art.", look = PresetLook(tiles = true), options = crossOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Spotlight
        preset("l_spot", HomeLayout.SPOT, "Spotlight",
            "The game's art full screen, small square tiles on top, its logo big, Play and activity cards.", options = spotOpts()) { s ->
            s.copy(cardCorners = CardCorners.ROUNDED, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        // (Update 241, #110: the tiles' shape is Spotlight's own option (squares by default), so the capsule artwork alone
        // never showed — it set the tiles to wide now, and both presets set the shape and the tiles on top.)
        preset("spot_wide", HomeLayout.SPOT, "Spotlight · wide art",
            "The same with wide capsule art in the tiles on top.", options = spotOpts(Features.TileShape.WIDE)) { s ->
            s.copy(cardArtType = CardArtType.CAPSULE, cardCorners = CardCorners.ROUNDED, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        // Icon bar
        preset("l_bar", HomeLayout.BAR, "Icon bar",
            "Shortcut icons along the top, a row of square tiles with the selected one big, Start under it, on your theme.", options = barOpts()) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.NONE)
        },
        // (Update 241, #110: the Icon bar draws no focus glow, and its corners stop at 8 dp, so "rounded tiles and a soft
        // glow" was only a slightly rounder corner. Now rounder tiles over the game's art, as the description says.)
        preset("bar_round", HomeLayout.BAR, "Rounded icon bar",
            "The same with rounder tiles, the game's art fading in behind the top of the screen.", options = barOpts(art = true)) { s ->
            s.copy(cardCorners = CardCorners.ROUND, focusEffect = FocusEffect.NONE)
        },
        // Game shelf (update 90; update 162: it draws its own spines and cases, so it keeps your game look).
        preset("l_shelf", HomeLayout.SHELF, "Game shelf",
            "Your games as spines on a bookcase; the one you're on pulled out to show its front.", look = null, options = shelfOpts()) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.NONE)
        },
        preset("shelf_glow", HomeLayout.SHELF, "Turned cases",
            "Every case turned a little on wooden shelves, so its spine and its front both show; a soft glow round the one you pulled out.",
            look = null, options = shelfOpts(Features.ShelfStand.ANGLED, Features.ShelfLook.WOOD)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Console hub, Resume & discover, Channel grid.
        preset("hub_std", HomeLayout.HUB, "Console hub",
            "The game's art full screen, a row of tiles with the one you're on big, Play, Achievements and Details cards under them.", options = hubOpts()) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        // (Update 241, #110: was "Hub with boxes" — the hub's row always crops every game to a square cover, so the cases
        // never showed and it looked exactly like "Console hub". Now the hub on your theme; id kept.)
        preset("hub_boxes", HomeLayout.HUB, "Hub on your theme",
            "The same hub on your theme's background instead of the game's art — calmer as you move.", options = hubOpts(art = false)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("res_std", HomeLayout.RESUME, "Resume & discover",
            "The game you're on as a big square with shortcut tiles under it, the next games in a row, Discover cards.", options = resumeOpts()) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("res_theme", HomeLayout.RESUME, "Resume on your theme",
            "The same, on your theme's background instead of the game's art — calmer as you move.", options = resumeOpts(art = false)) { s ->
            s.copy(cardCorners = CardCorners.ROUNDED, focusEffect = FocusEffect.GLOW)
        },
        preset("chan_std", HomeLayout.CHAN, "Channel grid",
            "Pages of wide tiles on a pale backdrop, the name on the one you're on, a curved bar with the clock.", options = chanOpts()) { s ->
            s.copy(cardCorners = CardCorners.ROUNDED, focusEffect = FocusEffect.GLOW)
        },
        preset("chan_wide", HomeLayout.CHAN, "Wide channels",
            "Three big channels to a row, every game as its wide capsule art, the game's art behind.",
            options = chanOpts(cols = 3, pale = false, art = true)) { s ->
            s.copy(cardArtType = CardArtType.CAPSULE, cardCorners = CardCorners.ROUNDED, focusEffect = FocusEffect.GLOW)
        },
        // Circuit board (update 106)
        preset("l_circuit", HomeLayout.CIRCUIT, "Circuit board",
            "Voltcap's own: your games as chips along a glowing power line, the one you're on powered up.", options = circuitOpts()) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        // Update 162.
        preset("circuit_green", HomeLayout.CIRCUIT, "Green board",
            "The same chips on a classic green board with its labels printed beside them, current flowing along the line.",
            options = circuitOpts(Features.CircuitColors.GREEN)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        // Update 202: Green Core (2001). Keeps your game look (cases, cartridges, discs show by the sphere).
        preset("gc_std", HomeLayout.GREENCORE, "Green Core",
            "A dark green machine dashboard: a living sphere of light on the left, angled menu panels on the right, your games as a list beside the sphere.",
            look = null, options = gcOpts(Features.GcBrowse.LIST, Features.GcAccent.GREEN)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("gc_carousel", HomeLayout.GREENCORE, "Green Core carousel",
            "The same machine dashboard with your games on a curved carousel in front of the sphere, a softer glow.",
            look = null, options = gcOpts(Features.GcBrowse.CAROUSEL, Features.GcAccent.GREEN, 55)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Library panel.
        preset("lib_std", HomeLayout.LIBRARY, "Library panel",
            "The game you're on in a panel on the left with Play and Details, the category's covers as a grid on the right, tabs on top.", options = libOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("lib_boxes", HomeLayout.LIBRARY, "Box library",
            "The same panel with the games' real cases in the grid, six to a row.", options = libOpts(cols = 6)) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        preset("lib_wall", HomeLayout.LIBRARY, "Full library",
            "No panel: the grid fills the width, seven covers to a row, the tabs on top.", options = libOpts(cols = 7, panel = false)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Case stacks.
        preset("stacks_std", HomeLayout.STACKS, "Case stacks",
            "The game you're on as a big 3D case facing you, stacks of spines left and right, the tool strip on top and the panel along the bottom.",
            look = CASES, options = stacksOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        preset("stacks_loader", HomeLayout.STACKS, "Loader",
            "Like a disc loader: the cases in a Box flow, packed tight and turned to their spines either side of the one facing you, the tool strip and the panel round them.",
            look = CASES, options = stacksOpts() + view(com.shelf.launcher.ui.CarouselView.BOX_FLOW), carousel = true) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        preset("stacks_flat", HomeLayout.STACKS, "Flat stacks",
            "The stacks straight on, no mirror floor or tool strip, the case in the middle flat — plain and light.",
            look = CASES, options = stacksOpts(depth = false, toolbar = false, mirror = false, cases3d = false), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Timeline.
        preset("tl_played", HomeLayout.TIMELINE, "Timeline",
            "Your games as a history by when you last played them, a row for each month, the dates under them.",
            options = timelineOpts(Features.TimelineBy.LAST_PLAYED)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("tl_released", HomeLayout.TIMELINE, "Release history",
            "From the oldest game to the newest, a row of cases for each year it came out.",
            options = timelineOpts(Features.TimelineBy.RELEASED)) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        preset("tl_added", HomeLayout.TIMELINE, "New arrivals",
            "The games you added last at the top, a row for each month they came in.",
            options = timelineOpts(Features.TimelineBy.ADDED)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Console stack.
        preset("con_std", HomeLayout.CONSOLES, "Console stack",
            "Your consoles piled on a shelf, the one you're in pulled out and lit, six of its games fanned out of it.", options = consoleOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("con_drawn", HomeLayout.CONSOLES, "Drawn consoles",
            "Each console drawn as a box in its colour with its logo, more games sliding out — no pictures to look up.",
            options = consoleOpts(photos = false, games = 8)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Disc station (always discs: your game look stays).
        preset("disc_collection", HomeLayout.DISCS, "Disc collection",
            "One portable CD player: the game you're on is the disc turning in the tray, its story beside it, the screen behind kept calm.",
            look = null, options = discOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("disc_art", HomeLayout.DISCS, "Disc on its art",
            "The disc sits on the game's own art, softly blurred, with the home screen's background behind as everywhere else.",
            look = null, options = discOpts(player = Features.DiscPlayerLook.ART, calm = false, blur = 8)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("disc_still", HomeLayout.DISCS, "Still player",
            "The CD player with the disc standing still and a calm screen — the lightest on the battery.",
            look = null, options = discOpts(spin = false)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Hero tiles (square tiles of their own: your game look stays).
        preset("ht_std", HomeLayout.HERO_TILES, "Hero tiles",
            "The game's big picture across the top, two rows of square tiles on a pale backdrop, the app dock at the bottom.",
            look = null, options = heroTilesOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("ht_big", HomeLayout.HERO_TILES, "One big row",
            "One row of big tiles under the picture, on your theme's background.",
            look = null, options = heroTilesOpts(rows = 1, size = 100, pale = false)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: the two-screen layouts.
        preset("twin_desk", HomeLayout.TWIN_DESK, "Twin desk",
            "A round clock and this month's calendar on squared paper on top, your games as wide panels on the second screen.",
            look = null, options = twinDeskOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("twin_desk_digital", HomeLayout.TWIN_DESK, "Digital desk",
            "The same desk with a big digital clock beside the calendar.",
            look = null, options = twinDeskOpts(Features.TwinClock.DIGITAL)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("twin_icons", HomeLayout.TWIN_ICONS, "Twin icons",
            "The game you're on as a big framed icon on top, five square icons to a row on the second screen.",
            look = null, options = twinIconsOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("twin_icons_big", HomeLayout.TWIN_ICONS, "Big icons",
            "The same with four bigger icons to a row — easier to hit with a thumb.",
            look = null, options = twinIconsOpts(4)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 307: Twin showcase.
        preset("twin_showcase", HomeLayout.TWIN_SHOWCASE, "Twin showcase",
            "The game you're on as its big picture on top, moving with you; two rows of square icons on the second screen, running on to the right.",
            look = null, options = listOf(o(Features.twinShowRows, 2))) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("twin_showcase_one", HomeLayout.TWIN_SHOWCASE, "Showcase · one row",
            "The same with one row of big icons — easier to hit with a thumb.",
            look = null, options = listOf(o(Features.twinShowRows, 1))) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Record crate.
        preset("crate_std", HomeLayout.CRATE, "Record crate",
            "Your games as sleeves in a light wooden crate; the one you're on lifts out and its record slides out, turning.",
            look = null, options = crateOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("crate_shop", HomeLayout.CRATE, "Record shop",
            "A dark wooden crate like a shop's back room, the record turning as you flip through.",
            look = null, options = crateOpts(Features.CrateWood.DARK)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 162: Card binder.
        preset("cards_std", HomeLayout.CARDS, "Card binder",
            "Your games as collectible cards framed in their console's colour, fanned out like a hand, a shine on the one you land on.",
            look = null, options = cardsOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("cards_collector", HomeLayout.CARDS, "Card collector",
            "A wider fan of cards framed in each game's own colours, mastered games in gold.",
            look = null, options = cardsOpts(fan = 10, frame = Features.CardFrame.ART)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // (Update 239, #93: Cube menu. Keeps your game look — the games in the browser are drawn in it.)
        preset("cube_std", HomeLayout.CUBE, "Cube menu",
            "A translucent cube in a dark indigo room, its sides your categories, its top Apps and its bottom Settings; open a face and the cube docks to the left while the games fill the screen.",
            look = null, options = cubeOpts()) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 330: Memory card. Keeps your game look (the icons are their own drawing).
        preset("memcard_std", HomeLayout.MEMCARD, "Memory card",
            "Your games as small save icons floating in loose rows on a grey memory-card screen, the game you're on lit from behind, its title in yellow at the top right.",
            look = null, options = memCardOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("memcard_blue", HomeLayout.MEMCARD, "Memory card, grey-blue",
            "The same card on a cooler grey-blue screen with bigger icons.",
            look = null, options = memCardOpts(Features.McBack.BLUE, Features.McSize.LARGE)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        // Update 330: Case flow. Keeps your game look (the cases are drawn as cases whatever it is).
        preset("caseflow_std", HomeLayout.CASEFLOW, "Case flow",
            "Real 3D cases on a curved carousel on a dark stage, the one you're on facing you, the others turned toward it, reflections on the floor.",
            look = null, options = caseFlowOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("caseflow_spines", HomeLayout.CASEFLOW, "Case flow, spines",
            "The cases either side show their spines, on a flatter curve.",
            look = null, options = caseFlowOpts(Features.CfSide.SPINES, 20)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("box_std", HomeLayout.BOX, "Cardboard box",
            "Looking down into a brown cardboard box: two tightly packed rows of cases, spines up; more boxes when one is full.",
            look = null, options = boxOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("box_white", HomeLayout.BOX, "White archive box",
            "A white archive box with bigger cases, its name in marker on the cardboard.",
            look = null, options = boxOpts(Features.BoxArrange.NEAT, Features.BoxCardboard.WHITE, Features.BoxCaseSize.LARGE, Features.BoxLabel.MARKER)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("box_messy", HomeLayout.BOX, "Rummaged box",
            "The same brown box after a good rummage: the cases a little crooked and uneven.",
            look = null, options = boxOpts(Features.BoxArrange.MESSY)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("orbit_std", HomeLayout.ORBIT, "Orbit deck",
            "Your games as discs on an orbit round a glowing core in deep blue space, the one you're on at the front, spinning.",
            look = null, options = orbitOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("orbit_violet", HomeLayout.ORBIT, "Orbit deck, violet",
            "The same in violet space, eleven discs round the orbit.",
            look = null, options = orbitOpts(Features.OdColor.VIOLET, Features.OdRing.LARGE)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("airy_std", HomeLayout.AIRY, "Airy home",
            "A light, airy row of rounded tiles under drifting bubbles, the one you're on ringed in orange.",
            look = null, options = airyOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("airy_blue", HomeLayout.AIRY, "Airy home, blue",
            "The same with bigger tiles ringed in blue.",
            look = null, options = airyOpts(Features.AhAccent.BLUE, Features.AhSize.LARGE)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("night_std", HomeLayout.NIGHT, "Night menu",
            "Slanted bars under a full moon over still water, the game you're on framed big beside them.",
            look = null, options = nightOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("night_crimson", HomeLayout.NIGHT, "Night menu, crimson",
            "The same under a crimson sky, five big bars to a screen.",
            look = null, options = nightOpts(Features.NmColor.CRIMSON, Features.NmRows.FIVE)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        // Update 344.
        preset("blades_std", HomeLayout.BLADES, "Blades",
            "Five overlapping green blades — the Games blade open with its list and the game you're on beside it.",
            look = null, options = bladesOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("blades_silver", HomeLayout.BLADES, "Blades, silver spotlight",
            "Silver blades that open on Spotlight: the games you played last, your achievements and gamer card.",
            look = null, options = bladesOpts(Features.BlColor.SILVER, Features.BlStart.SPOTLIGHT)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("bubbles_std", HomeLayout.BUBBLES, "Bubble home",
            "Glossy game bubbles on a sky wallpaper, a page at a time; A unfolds the game's LiveArea with its big Start.",
            look = null, options = bubblesOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("bubbles_live", HomeLayout.BUBBLES, "LiveArea first",
            "Straight into the games' LiveArea pages over their own art — ◀ ▶ from one game's page to the next.",
            look = null, options = bubblesOpts(Features.BvWall.GAME, Features.BvOpens.LIVEAREA)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("camera_std", HomeLayout.CAMERA, "Pocket camera",
            "Your games as dithered photos in four shades of green, the shutter snapping as you move.",
            look = null, options = cameraOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("camera_grey", HomeLayout.CAMERA, "Pocket camera, grey",
            "The pocket model's grey screen; each photo develops line by line.",
            look = null, options = cameraOpts(Features.PcPalette.GREY, Features.PcShift.DEVELOP)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("panels_std", HomeLayout.PANELS, "Panel dashboard",
            "Channels of angled panels on green, your profile beside them; the game you're on big at the front of its row.",
            look = null, options = panelsOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("panels_silver", HomeLayout.PANELS, "Panel dashboard, silver",
            "The same on a light silver dashboard.",
            look = null, options = panelsOpts(Features.PdColor.SILVER)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("magazine_bold", HomeLayout.MAGAZINE, "Game magazine",
            "A bold 90s games magazine open on a wooden desk: each game a two-page feature, the pages turning as you go.",
            look = null, options = magazineOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("magazine_glossy", HomeLayout.MAGAZINE, "Glossy monthly",
            "The same as a clean, glossy 2000s monthly.",
            look = null, options = magazineOpts(Features.MgStyle.GLOSSY)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("magazine_computer", HomeLayout.MAGAZINE, "Computer magazine",
            "An 80s computer magazine: cream paper and typewriter type.",
            look = null, options = magazineOpts(Features.MgStyle.COMPUTER)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("shop_std", HomeLayout.SHOP, "Rental shop",
            "A 90s rental store under a buzzing neon sign: the games as real cases on three shelves, a section per console.",
            look = null, options = shopOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("shop_teal", HomeLayout.SHOP, "Rental shop, your look",
            "Teal walls, the games drawn in your own game look on the shelves.",
            look = null, options = shopOpts(Features.RsWall.TEAL, Features.RsCases.LOOK)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("terminal_green", HomeLayout.TERMINAL, "Terminal",
            "VOLTCAP OS on a green phosphor monitor: your games as a directory listing, a dithered preview, a command line.",
            look = null, options = terminalOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("terminal_amber", HomeLayout.TERMINAL, "Terminal, amber tube",
            "An amber monitor with the full CRT: scanlines, the glass's curve and a faint flicker.",
            look = null, options = terminalOpts(Features.TmTheme.AMBER, Features.TmCrt.FULL)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("terminal_dos", HomeLayout.TERMINAL, "Blue shell",
            "White on blue, like an old file manager, no CRT effects.",
            look = null, options = terminalOpts(Features.TmTheme.DOS, Features.TmCrt.OFF)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("storage_std", HomeLayout.STORAGE, "Storage boxes",
            "Each category a box of 30 small icons on its own wallpaper, a preview of the game you're on beside it.",
            look = null, options = storageOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("storage_roomy", HomeLayout.STORAGE, "Roomy storage boxes",
            "Bigger icons, 20 to a box, on plain wallpaper.",
            look = null, options = storageOpts(Features.StSize.ROOMY, Features.StWallpaper.PLAIN)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("files_std", HomeLayout.FILESELECT, "File select",
            "Four bright save-file blocks to a page on a deep blue screen, stars for achievements.",
            look = null, options = fileOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("files_more", HomeLayout.FILESELECT, "File select, eight files",
            "Eight blocks to a page in each game's own colours.",
            look = null, options = fileOpts(Features.FsPage.EIGHT, Features.FsColors.GAME)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("cube_band", HomeLayout.CUBE, "Cube band",
            "The same cube docked in a band along the top while you browse, lilac glass and the faces' names only — more room across for the games.",
            look = null, options = cubeOpts(dock = Features.CubeDock.TOP, tint = Features.CubeTint.LILAC, face = Features.CubeFace.NAME)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        // Update 847: presets for the layouts that had none. All keep your game look (each draws its games its own way).
        preset("arcade_std", HomeLayout.ARCADE, "Arcade cabinets",
            "The game you're on running on a big upright cabinet in a 1990s arcade, the others as small machines in a row.",
            look = null, options = arcadeOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("arcade_hall", HomeLayout.ARCADE, "Arcade hall",
            "Machines standing round a dark neon room, each built for its game's console.",
            look = null, options = arcadeOpts(Features.ArMode.HALL, Features.ArCab.MIXED, Features.ArRoom.DARK)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("cinema_std", HomeLayout.CINEMA, "Cinema",
            "The game you're on as a big billboard with its logo and story, rows of wide pictures below it.",
            look = null, options = cinemaOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("cinema_posters", HomeLayout.CINEMA, "Cinema, posters",
            "A lower billboard and rows of standing covers in your theme's colour: more games on the screen.",
            look = null, options = cinemaOpts(Features.CnHero.COMPACT, Features.CnTiles.POSTER, Features.CnAccent.THEME)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("arctic_std", HomeLayout.ARCTIC, "Arctic hub",
            "A media centre over the game's art: a rail that folds open at the left, a wide spotlight and rows of your games.",
            look = null, options = arcticOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("arctic_calm", HomeLayout.ARCTIC, "Arctic hub, calm",
            "Standing covers over a softly blurred picture, the rail as icons only.",
            look = null, options = arcticOpts(Features.ArNav.ICONS, Features.ArArt.BLURRED, Features.ArFirst.POSTERS)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("coverdetails_std", HomeLayout.COVERDETAILS, "Coverflow details",
            "The game you're on as a big case with its facts beside it, a shelf of spines gliding along the bottom.",
            look = null, options = listOf(o(Features.cdSpacing))) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("coverdetails_roomy", HomeLayout.COVERDETAILS, "Coverflow details, roomy shelf",
            "The same with the spines standing a little apart, so each name is easier to read.",
            look = null, options = listOf(o(Features.cdSpacing, 200))) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("artlib_std", HomeLayout.ARTLIB, "Artwork library",
            "The game's art across the whole screen, its logo and facts, and your games as a list on a glass panel.",
            look = null) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("quest_island", HomeLayout.POCKET, "Pocket Quest",
            "A handheld adventure menu: blue panels with gold edges, your cartridges along the bottom, a sunny island behind.",
            look = null, options = questOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("quest_sunset", HomeLayout.POCKET, "Pocket Quest, sunset",
            "The same over ruins at sunset, with bigger games shown by their covers.",
            look = null, options = questOpts(Features.PqTheme.SUNSET, Features.PqMedia.COVERS, Features.PqSize.LARGE)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("quest_ocean", HomeLayout.POCKET, "Pocket Quest, ocean",
            "The same deep under water.",
            look = null, options = questOpts(Features.PqTheme.OCEAN)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("pclassic_std", HomeLayout.POCKET_CLASSIC, "Pocket classic",
            "A small two-screen menu: a round clock and a calendar on top, big panels below, in blue.",
            look = null, options = pocketClassicOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("pclassic_digital", HomeLayout.POCKET_CLASSIC, "Pocket classic, digital",
            "The same in green with a digital clock.",
            look = null, options = pocketClassicOpts("GREEN", analogue = false)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("pribbon_std", HomeLayout.POCKET_RIBBON, "Pocket ribbon",
            "The game's picture on top with its cartridge in front, a ribbon of icons below, in sky blue.",
            look = null, options = pocketRibbonOpts()) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        preset("pribbon_big", HomeLayout.POCKET_RIBBON, "Pocket ribbon, big icons",
            "Bigger icons and the picture alone on top.",
            look = null, options = pocketRibbonOpts(icon = 54, cart = false)) { s -> s.copy(focusEffect = FocusEffect.GLOW) },
        // 858: more of them (owner 27 Dec), each from options its layout already has.
        preset("row_flip", HomeLayout.CLASSIC, "Record flip",
            "The games aside packed close and turned to the middle, like flicking through records; the one you're on facing you.",
            look = PresetLook(), options = headerOpts(false) + view(com.shelf.launcher.ui.CarouselView.FLIP), carousel = true) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("row_deck", HomeLayout.CLASSIC, "Deck row",
            "The next games stacked just behind the one you're on, like a deck of cards; the ones before slide off to the left.",
            look = PresetLook(), options = headerOpts(false) + view(com.shelf.launcher.ui.CarouselView.DECK), carousel = true) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("row_even", HomeLayout.CLASSIC, "Even row",
            "Every cover the same size side by side, edge to edge; the one you're on only pops out a little.",
            look = PresetLook(), options = headerOpts(false) + view(com.shelf.launcher.ui.CarouselView.POP), carousel = true) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("row_many", HomeLayout.CLASSIC, "Many small covers",
            "Small covers, so more of your games are on the screen at once.",
            look = PresetLook(), options = headerOpts(true), carousel = false) { s ->
            s.copy(cardSize = CardSize.SMALL, focusedCardStyle = FocusedCardStyle.COVER, focusEffect = FocusEffect.GLOW)
        },
        preset("tile_home_small", HomeLayout.TILES, "Small tile home",
            "The same tiles smaller: more games at once, more of the background to see.",
            look = null, options = tileOpts(), carousel = false) { s ->
            s.copy(tileScale = 80, focusEffect = FocusEffect.GLOW)
        },
        preset("hero_carts", HomeLayout.HERO, "Hero with cartridges",
            "Each game as the real thing down the column: its cartridge, card or disc.",
            look = PresetLook(), options = heroOpts(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CARTRIDGE_DISC, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        preset("grid_dense", HomeLayout.GRID, "Dense wall",
            "Small covers packed close: as many of your games as fit on one screen.",
            look = PresetLook(), options = gridOpts(), carousel = false) { s ->
            s.copy(cardSize = CardSize.SMALL, cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("dash_boxes", HomeLayout.DASH, "Dashboard · boxes",
            "The same glass panels with the games' real cases in Quick access.",
            look = PresetLook(), options = dashOpts()) { s ->
            s.copy(cardArtType = CardArtType.CASE, cardCorners = CardCorners.ROUNDED, focusEffect = FocusEffect.GLOW)
        },
        preset("live_six", HomeLayout.LIVE, "Six even tiles",
            "Six tiles of one size to a page instead of one big and four small: more games, no favourite.",
            look = PresetLook(), options = liveOpts(page = Features.LivePage.SIX)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.NONE)
        },
        preset("side_carts", HomeLayout.SIDE, "Side menu · cartridges",
            "The same menu with each game as its cartridge, card or disc along the bottom.",
            look = PresetLook(), carousel = false) { s ->
            s.copy(cardArtType = CardArtType.CARTRIDGE_DISC, cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("cross_ocean", HomeLayout.CROSS, "Cross menu, ocean",
            "The same menu in deep ocean blue.",
            look = PresetLook(), options = crossOpts(Features.CrossTint.OCEAN)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("cross_ember", HomeLayout.CROSS, "Cross menu, ember",
            "The same menu in a warm ember red.",
            look = PresetLook(), options = crossOpts(Features.CrossTint.EMBER)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("spot_row", HomeLayout.SPOT, "Spotlight · row & menu",
            "A bar of round buttons with your profile on top, the tiles under it, then what the game is about and what you did last.",
            look = PresetLook(), options = spotOpts(look = Features.SpotLook.ROW_MENU)) { s ->
            s.copy(cardCorners = CardCorners.ROUNDED, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        preset("spot_cinema", HomeLayout.SPOT, "Spotlight · big picture",
            "The game's art with its logo big, Play and the activity cards; the tiles small on top.",
            look = PresetLook(), options = spotOpts(look = Features.SpotLook.CINEMA)) { s ->
            s.copy(cardCorners = CardCorners.ROUNDED, showGameLogos = true, focusEffect = FocusEffect.GLOW)
        },
        preset("bar_low", HomeLayout.BAR, "Low icon bar",
            "The same bar with its games along the bottom, the background free above them.",
            look = PresetLook(), options = barOpts(at = Features.SpotSide.BOTTOM)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.NONE)
        },
        preset("shelf_glass", HomeLayout.SHELF, "Display cabinet",
            "Glass shelves with every case facing you, like a cabinet in a shop.",
            look = null, options = shelfOpts(Features.ShelfStand.FRONTS, Features.ShelfLook.GLASS)) { s ->
            s.copy(cardCorners = CardCorners.SQUARE, focusEffect = FocusEffect.GLOW)
        },
        preset("res_boxes", HomeLayout.RESUME, "Resume with boxes",
            "The same home with the games' real cases in the row.",
            look = PresetLook(), options = resumeOpts()) { s ->
            s.copy(cardArtType = CardArtType.CASE, focusEffect = FocusEffect.GLOW)
        },
        preset("chan_dark", HomeLayout.CHAN, "Night channels",
            "The same pages in black and dark grey: easy on the eyes, light on an OLED screen.",
            look = PresetLook(), options = chanOpts(palette = Features.ChanPalette.OLED)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("chan_many", HomeLayout.CHAN, "Many channels",
            "Five small channels to a row, on light blue.",
            look = PresetLook(), options = chanOpts(cols = 5, palette = Features.ChanPalette.BLUE)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("circuit_dark", HomeLayout.CIRCUIT, "Black board",
            "The same chips on a nearly black board, the line in your theme's colour.",
            options = circuitOpts(Features.CircuitColors.DARK)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("gc_ice", HomeLayout.GREENCORE, "Ice core",
            "The same machine dashboard round an ice-blue sphere, your games as a list beside it.",
            look = null, options = gcOpts(Features.GcBrowse.LIST, Features.GcAccent.CYAN)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("gc_amber", HomeLayout.GREENCORE, "Amber core",
            "The same machine dashboard in amber, your games on the curved carousel in front of the sphere.",
            look = null, options = gcOpts(Features.GcBrowse.CAROUSEL, Features.GcAccent.AMBER)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("ht_dark", HomeLayout.HERO_TILES, "Hero tiles on your theme",
            "The game's picture and two rows of tiles, on your theme's background instead of the pale one.",
            look = null, options = heroTilesOpts(pale = false)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("cards_straight", HomeLayout.CARDS, "Straight cards",
            "The same cards standing side by side, no fan: every one straight and easy to read.",
            look = null, options = cardsOpts(fan = 0)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("cube_smoke", HomeLayout.CUBE, "Smoke cube",
            "The same cube in smoky grey glass, only the names on its faces.",
            look = null, options = cubeOpts(tint = Features.CubeTint.SMOKE, face = Features.CubeFace.NAME)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("memcard_rows", HomeLayout.MEMCARD, "Memory card, straight rows",
            "Small save icons in straight rows, the way a full card looked.",
            look = null, options = memCardOpts(size = Features.McSize.SMALL, arrange = Features.McArrange.ROWS)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("caseflow_deep", HomeLayout.CASEFLOW, "Case flow, deep curve",
            "The cases on a much deeper curve: the far ones turn away and step back into the dark.",
            look = null, options = caseFlowOpts(curve = 90)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("box_dark", HomeLayout.BOX, "Dark box",
            "A dark box with small cases: more games to a row, the covers brighter against it.",
            look = null, options = boxOpts(board = Features.BoxCardboard.DARK, size = Features.BoxCaseSize.SMALL)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("orbit_graphite", HomeLayout.ORBIT, "Orbit deck, graphite",
            "A small ring of seven big discs in plain grey space.",
            look = null, options = orbitOpts(Features.OdColor.GRAPHITE, Features.OdRing.SMALL)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("airy_green", HomeLayout.AIRY, "Airy home, green",
            "The same with smaller tiles ringed in green: more of them in the air.",
            look = null, options = airyOpts(Features.AhAccent.GREEN, Features.AhSize.SMALL)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("night_emerald", HomeLayout.NIGHT, "Night menu, emerald",
            "The same under a green sky, nine slim bars to a screen.",
            look = null, options = nightOpts(Features.NmColor.EMERALD, Features.NmRows.NINE)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("blades_blue", HomeLayout.BLADES, "Blades, blue",
            "The same blades in blue, the Games blade open.",
            look = null, options = bladesOpts(Features.BlColor.BLUE)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("bubbles_sunset", HomeLayout.BUBBLES, "Bubble home, sunset",
            "The same bubbles in front of an evening sky.",
            look = null, options = bubblesOpts(Features.BvWall.SUNSET)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("bubbles_night", HomeLayout.BUBBLES, "Bubble home, night",
            "The same bubbles in the dark: easy on the eyes.",
            look = null, options = bubblesOpts(Features.BvWall.NIGHT)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("camera_sepia", HomeLayout.CAMERA, "Pocket camera, sepia",
            "The same photos as old brown prints, the shutter snapping as you move.",
            look = null, options = cameraOpts(Features.PcPalette.SEPIA)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("panels_graphite", HomeLayout.PANELS, "Panel dashboard, graphite",
            "The same panels in dark grey.",
            look = null, options = panelsOpts(Features.PdColor.GRAPHITE)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("shop_midnight", HomeLayout.SHOP, "Rental shop, midnight",
            "The same shop with midnight-blue walls, shortly before it closes.",
            look = null, options = shopOpts(Features.RsWall.BLUE)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("terminal_white", HomeLayout.TERMINAL, "Terminal, paper white",
            "White on black with a light CRT: the easiest one to read.",
            look = null, options = terminalOpts(Features.TmTheme.WHITE)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("files_six", HomeLayout.FILESELECT, "File select, six files",
            "Six blocks to a page in softer colours.",
            look = null, options = fileOpts(Features.FsPage.SIX, Features.FsColors.SOFT)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("arcade_candy", HomeLayout.ARCADE, "Candy cabinets",
            "White sit-down machines in a bright game centre.",
            look = null, options = arcadeOpts(Features.ArMode.SHOWCASE, Features.ArCab.CANDY, Features.ArRoom.CENTER)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("arcade_bartop", HomeLayout.ARCADE, "Bartop machines",
            "Small bartop machines in a clean showroom.",
            look = null, options = arcadeOpts(Features.ArMode.SHOWCASE, Features.ArCab.BARTOP, Features.ArRoom.SHOWROOM)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("cinema_mixed", HomeLayout.CINEMA, "Cinema, mixed rows",
            "The big billboard, posters in the first row and wide pictures in the rest.",
            look = null, options = cinemaOpts(tiles = Features.CnTiles.MIXED)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("arctic_open", HomeLayout.ARCTIC, "Arctic hub, open rail",
            "The rail always open with every category's name, posters first.",
            look = null, options = arcticOpts(Features.ArNav.OPEN, Features.ArArt.FANART, Features.ArFirst.POSTERS)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("coverdetails_tight", HomeLayout.COVERDETAILS, "Coverflow details, tight shelf",
            "The same with the spines packed close: more games on the shelf.",
            look = null, options = listOf(o(Features.cdSpacing, 60))) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("quest_lab", HomeLayout.POCKET, "Pocket Quest, lab",
            "The same in a deep laboratory, with small cartridges: more to a row.",
            look = null, options = questOpts(Features.PqTheme.LAB, size = Features.PqSize.SMALL)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("pclassic_pink", HomeLayout.POCKET_CLASSIC, "Pocket classic, pink",
            "The same in pink with the round clock.",
            look = null, options = pocketClassicOpts("PINK")) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        },
        preset("pribbon_purple", HomeLayout.POCKET_RIBBON, "Pocket ribbon, purple",
            "The same ribbon in purple with small icons: more games beside each other.",
            look = null, options = pocketRibbonOpts("PURPLE", 34)) { s ->
            s.copy(focusEffect = FocusEffect.GLOW)
        }
    )

    /** The built-in presets made for [layout]. */
    fun forLayout(layout: HomeLayout): List<LayoutPreset> = builtIns.filter { it.layout == layout }
}
