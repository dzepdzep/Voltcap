package com.shelf.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.SpecialFilter
import com.shelf.launcher.data.CategorySettings
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** 884 (D867): where a category opens - the game you were on there last time (set by the home screen; the view model remembers it). */
internal object CategoryLanding { @Volatile var at: ((LauncherUiState) -> Int)? = null }

/** 884 (pure): [size] places of [n] around [at], the nearest first; past an end the row's other end with [loop], else none. */
internal fun aroundLanding(at: Int, n: Int, size: Int, loop: Boolean): List<Int> {
    if (n <= 0) return emptyList()
    val here = at.coerceIn(0, n - 1)
    val out = LinkedHashSet<Int>()
    var d = 0
    while (out.size < minOf(size, n) && d <= n) {
        for (i in if (d == 0) listOf(here) else listOf(here + d, here - d)) {
            if (out.size < size) if (loop) out += i.mod(n) else if (i in 0 until n) out += i
        }
        d++
    }
    return out.toList()
}

/** 884 (D867): the homes that draw every game as a 3D case whatever the card's look: theirs have to be ready too. */
internal fun caseHome(l: com.shelf.launcher.data.HomeLayout): Boolean = l == com.shelf.launcher.data.HomeLayout.CASEFLOW ||
    l == com.shelf.launcher.data.HomeLayout.STACKS || l == com.shelf.launcher.data.HomeLayout.SHOP

/**
 * Update 156: the categories either side of the one you're in (the next L2 / R2) are got ready while you look at this
 * one: their list of games worked out, and their first games' covers decoded (a small copy of each, and the card's
 * own size for the first few). Switching category sometimes showed empty cards for a second while every cover was
 * read from storage at once. Starts a moment after you land in a category and stops the moment you leave it.
 */
@Composable
internal fun CategoryWarmup(state: LauncherUiState) {
    val context = LocalContext.current.applicationContext
    val coverPx = cardArtPx(ArtKind.COVER)
    // 886 (D867): the homes of 3D cases: the finished front of the game each of the next two categories opens on, either way, at once - pressing L2 / R2
    // once a second is faster than the waits below. Then the cases beside it. (Its own effect: nothing it reads holds up the rest.)
    val cases = caseHome(state.appearance.homeLayout)
    val latest by androidx.compose.runtime.rememberUpdatedState(state)
    // (Not for every cover that arrives while a library is being scraped: once there are any.)
    LaunchedEffect(state.platformFilter, state.specialFilter, state.games.size, state.art.isEmpty(), state.appearance.homeLayout) {
        delay(60)
        @Suppress("NAME_SHADOWING") val state = latest
        val lists = withContext(Dispatchers.Default) {
            runCatching {
                val stops = com.shelf.launcher.data.CategoryStops.stops(state)
                if (stops.size < 2) return@runCatching emptyList<List<com.shelf.launcher.data.Game>>()
                val cur = stops.indexOfFirst { (s, p) -> s == state.specialFilter && p == state.platformFilter }
                listOf(1, -1, 2, -2).map { d -> stops[com.shelf.launcher.data.CategoryStops.stepFrom(cur, d, stops.size)] }.distinct().filter { it != state.specialFilter to state.platformFilter }.map { (s, p) ->
                    val next = state.copy(specialFilter = s, platformFilter = p)
                    val all = next.visibleGames
                    aroundLanding(CategoryLanding.at?.invoke(next) ?: 0, all.size, 5, state.appearance.loopRow).map { all[it] }
                }
            }.getOrDefault(emptyList())
        }
        // 887 (D876): the other homes: what each draws of that game, by the very name it asks for it.
        if (!cases) {
            withContext(Dispatchers.IO) { warmLanding(context, state, lists.mapNotNull { it.firstOrNull() }) }
            delay(300)
            withContext(Dispatchers.IO) { warmLanding(context, state, lists.take(2).flatMap { it.drop(1) }) }
            return@LaunchedEffect
        }
        fun warm(g: com.shelf.launcher.data.Game) = caseWarmOf(state, g)
        warmCaseFaces(context, lists.mapNotNull { it.firstOrNull() }.map(::warm))
        delay(300)
        warmCaseFaces(context, lists.take(2).flatMap { it.drop(1) }.map(::warm))
    }
    // 908: your consoles' logos read once, quietly after the start: in "All" each new console read its logo on the screen's thread as you came to it.
    LaunchedEffect(state.games.size) {
        delay(2500)
        if (com.shelf.launcher.device.MemoryBudget.small(context)) return@LaunchedEffect
        val names = withContext(Dispatchers.Default) { state.games.mapTo(LinkedHashSet()) { it.platform }.take(40) }
        withContext(Dispatchers.IO) { for (p in names) { runCatching { PlatformLogos.baked(context, p); PlatformLogos.plain(context, p) }; delay(15) } }
    }
    LaunchedEffect(state.platformFilter, state.specialFilter, state.games.size, coverPx) {
        // Update 205: this category's games were seen — their scans are saved on the device with the rest of the art.
        delay(600)
        val here = withContext(Dispatchers.Default) { runCatching { state.visibleGames.take(60).map { it.stableKey } }.getOrDefault(emptyList()) }
        if (here.isNotEmpty()) HomeScans.seen?.invoke(here)
        delay(600)
        val small = com.shelf.launcher.device.MemoryBudget.small(context)
        val perSide = if (small) 10 else 16
        val sharp = if (small) 4 else 8
        val sideGames = withContext(Dispatchers.Default) {
            runCatching {
                // The same stops as L2 / R2 (data/CategoryStops.kt).
                val stops = com.shelf.launcher.data.CategoryStops.stops(state)
                if (stops.size < 2) return@runCatching emptyList<List<com.shelf.launcher.data.Game>>()
                val cur = stops.indexOfFirst { (s, p) -> s == state.specialFilter && p == state.platformFilter }
                listOf(1, -1).map { d -> stops[com.shelf.launcher.data.CategoryStops.stepFrom(cur, d, stops.size)] }.distinct().map { (s, p) ->
                    // (Worked out once here: the switch itself then finds the list ready.)
                    // (884, D867: round the game it opens on - only its first ones were ready, and Case flow opened on an empty case.)
                    val next = state.copy(specialFilter = s, platformFilter = p)
                    val all = next.visibleGames
                    aroundLanding(CategoryLanding.at?.invoke(next) ?: 0, all.size, perSide, state.appearance.loopRow).map { all[it] }
                }
            }.getOrDefault(emptyList())
        }
        if (sideGames.isEmpty()) return@LaunchedEffect
        val sides = sideGames.map { list ->
            list.flatMap { g ->
                // (Update 205: and the pictures its physical piece is drawn with in the look in use — its own
                // cartridge / disc photo or label, its case front and spine — so they're on the device's cache
                // when the category opens instead of loading one by one over Voltcap's stand-ins.)
                listOfNotNull(state.artOverrides[g.stableKey]?.cover ?: state.art[g.stableKey]?.gridUrl) +
                    mediaWarmUrls(state.appearance.cardArtType, g, state.physicalMedia[g.stableKey])
            }
        }
        // Update 207: the 3D cases' own prints too — their box scan front and spine, decoded as Case3D reads them — for the
        // first games each side. A category opening showed its cases as bare plastic until those had been read.
        val type = state.appearance.cardArtType
        val caseLook = type == com.shelf.launcher.data.CardArtType.CASE || type == com.shelf.launcher.data.CardArtType.CASE_REAL
        if (caseHome(state.appearance.homeLayout) || caseLook && (com.shelf.launcher.data.Features.carousel3d.value || Carousel.view.cases)) {
            warmCase3d(context, sideGames.flatMap { it.take(sharp + 2) }.map { g ->
                case3dModels(g, state.artOverrides[g.stableKey]?.cover ?: state.art[g.stableKey]?.gridUrl, state.physicalMedia[g.stableKey], state.artOverrides[g.stableKey]?.cover == null || !caseHome(state.appearance.homeLayout))
            })
        }
        // (Left to finish even when you switch: what's on its way is what the next category shows.)
        prefetchThumbs(context, sides.flatten())
        val loader = coil.Coil.imageLoader(context)
        val cache = loader.memoryCache
        // Update 398: the first games' picture also in the shared style shape, which the discs' labels, cartridges and style
        // cards read (Disc station showed a blank label for ~3 frames after a category change).
        warmStyleArt(context, sides.flatMap { it.take(3) }.distinct())
        sides.flatMap { it.take(sharp) }.distinct().forEach { url ->
            val req = artRequest(context, url, ArtKind.COVER, coverPx)
            if (req.memoryCacheKey?.let { cache?.get(it) } == null) loader.enqueue(req)
        }
    }
}

/**
 * 887 (D876): the pictures of [games] as the home in use draws them, made ready under the names it asks for: the cover as the style homes' cards draw it
 * (its strips trimmed), Disc station's printed disc (a still picture) and logo, Storage boxes' small sprite, an app's icon. The disc's label was made
 * ready before, but without "still" in its name: never found, a blank disc for seven frames.
 */
internal suspend fun warmLanding(context: android.content.Context, state: LauncherUiState, games: List<com.shelf.launcher.data.Game>) {
    if (TestHooks.warmMode == "off") return
    val loader = coil.Coil.imageLoader(context)
    val px = styleArtPx(context)
    fun ask(r: coil.request.ImageRequest) { if (r.memoryCacheKey?.let { loader.memoryCache?.get(it) } == null) loader.enqueue(r) }
    // (888, D876: with a cover its shape and its calm ground's colour too - Spotlight's square tile stood with black bars round it for a frame.)
    suspend fun coverAhead(url: String) {
        (loader.execute(styleArtRequest(context, url, px, trim = true)).drawable)?.let { d -> CoverAspects.note(url, d.intrinsicWidth.toFloat(), d.intrinsicHeight.toFloat()) }
        CoverTone.load(context, url)
    }
    kotlinx.coroutines.coroutineScope { for (g in games.distinctBy { it.stableKey }) launch {
        val cover = state.artOverrides[g.stableKey]?.cover ?: state.art[g.stableKey]?.gridUrl
        if (cover == null && g.sourceType == com.shelf.launcher.data.SourceType.APP) g.packageName?.let { AppIconCache.cachedIcon(it) ?: AppIconCache.loadIcon(context, it) }
        if (cover == null && state.appearance.homeLayout.styleHome && g.sourceType != com.shelf.launcher.data.SourceType.APP) warmConsolePicture(context, g.platform)
        when (state.appearance.homeLayout) {
            com.shelf.launcher.data.HomeLayout.DISCS -> {
                genericDiscConsole(stationPick(g.platform).platform)?.let { warmBrandedDisc(context, it) }
                (discScanOf(state, g) ?: cover)?.let { ask(styleArtRequest(context, it, px, still = true)) }
                (bigLogo(g, state) ?: state.art[g.stableKey]?.logoUrl)?.let { ask(logoRequest(context, it)) }
            }
            com.shelf.launcher.data.HomeLayout.STORAGE -> {
                val ra = g.raGameId?.let { state.raIcons[it] }
                (ra ?: cover)?.let { softPicture(context, it, 96, ra == null) }
                cover?.let { coverAhead(it) }
            }
            else -> if (state.appearance.homeLayout.styleHome) {
                cover?.let { coverAhead(it) }
                if (state.appearance.homeLayout == com.shelf.launcher.data.HomeLayout.BAR) (state.artOverrides[g.stableKey]?.logo ?: state.art[g.stableKey]?.logoUrl)?.let { ask(logoRequest(context, it)) }
                // (890, D888: the logo of the big picture in the other homes that have one)
                when (state.appearance.homeLayout) {
                    com.shelf.launcher.data.HomeLayout.HERO_TILES -> bigLogo(g, state)?.takeIf { !it.contains("retroachievements", ignoreCase = true) }?.let { ask(logoRequest(context, it)) }
                    com.shelf.launcher.data.HomeLayout.ARTLIB, com.shelf.launcher.data.HomeLayout.CINEMA, com.shelf.launcher.data.HomeLayout.ARCTIC ->
                        (state.artOverrides[g.stableKey]?.logo ?: state.art[g.stableKey]?.logoUrl)?.let { ask(styleArtRequest(context, it, px, trim = true)) }
                    else -> Unit
                }
            }
        }
    } }
}

/** 886: [g]'s case as the homes of 3D cases draw it ([caseHome]): your cover, else the picture found, else its own box front (Original cases). */
internal fun caseWarmOf(state: LauncherUiState, g: com.shelf.launcher.data.Game): CaseWarm {
    val mine = state.artOverrides[g.stableKey]?.cover
    return CaseWarm(g, mine ?: state.art[g.stableKey]?.gridUrl, state.physicalMedia[g.stableKey], mine == null && state.appearance.homeLayout != com.shelf.launcher.data.HomeLayout.STACKS)
}

/**
 * Update 205: the scans [g]'s piece is drawn with in the look [type] (none for covers and art): its photo or label for the
 * cartridge / disc looks, its case front, spine and back for the case looks.
 */
private fun mediaWarmUrls(type: com.shelf.launcher.data.CardArtType, g: com.shelf.launcher.data.Game, physical: List<Pair<String, String>>?): List<String> {
    if (physical.isNullOrEmpty()) return emptyList()
    fun of(label: String) = physical.firstOrNull { it.first == label }?.second
    return when (type) {
        com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC, com.shelf.launcher.data.CardArtType.DISC ->
            listOfNotNull(of("Disc / cartridge"), of("Disc label"))
        com.shelf.launcher.data.CardArtType.CASE, com.shelf.launcher.data.CardArtType.CASE_REAL ->
            listOfNotNull(of("Box"), of("Spine"), of("Back of the box"))
        else -> emptyList()
    }.filter { it.startsWith("http") }
}
