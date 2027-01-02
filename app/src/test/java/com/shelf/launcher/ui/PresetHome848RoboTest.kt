package com.shelf.launcher.ui

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.getOrNull
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.data.AppearanceSettings
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.GameArt
import com.shelf.launcher.data.GameMetadata
import com.shelf.launcher.data.LayoutPresets
import com.shelf.launcher.data.NewsFeed
import com.shelf.launcher.data.NewsItem
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaGameProgress
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * 848: the built-in layout presets on the REAL, whole home (LauncherScreen with the app's own view model, a 12-game library put into
 * its state), each applied as Settings applies it - parts, options and all. Pictures: app/build/presets848/<size>_<preset>.png.
 *
 * VOLTCAP_PRESETS=1 (every preset) or a comma list of ids / layouts ("l_hero,HUB"); VOLTCAP_PRESETSHOT=parts: only those with parts.
 * Box art and screenshots are real (tools/qa/tools/fetch_realart.py, never committed); logos and badges are plain stand-ins from
 * app/build/partart. CLOUD RENDER - not hardware evidence.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w698dp-h393dp-land-hdpi", shadows = [AllFiles848::class])
internal open class PresetHome848RoboTest {
    protected open val size = "flip2"
    private val compose = oneThreadComposeRule()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(RegisterComposeTestActivity()).around(compose)
    private val want = System.getenv("VOLTCAP_PRESETS")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
    /** 903: VOLTCAP_STARTER=1: the invented games of tools/starter/covers.py (build/starterart), for the pictures of the first start's looks. */
    private val starter = System.getenv("VOLTCAP_STARTER") != null
    private val art = File(if (starter) "build/starterart" else "build/realart")
    private val part = File(if (starter) "build/starterart" else "build/partart")

    /** 903: each look's picture with a game of its own in front. */
    private var lead = "Moonlit Harbor"
    private val leads = mapOf("tile_home_cover" to "Cloud Garden", "hub_std" to "Castle of Embers", "l_spot" to "Star Courier", "cinema_std" to "Sunset Circuit", "arctic_std" to "Frost Peak",
        "l_grid" to "Desert Road", "chan_std" to "Deep Blue Drift", "caseflow_std" to "Neon Alley", "stacks_std" to "Castle of Embers", "l_hero" to "Lantern Night", "l_shelf" to "Robot Parade", "l_cross" to "Star Courier",
        "l_tiles" to "Lantern Night", "l_side" to "Sunset Circuit")

    /** 938: VOLTCAP_PRESETGAMES=3: a library of that many games (the one you're on among them). */
    private val few = System.getenv("VOLTCAP_PRESETGAMES")?.toIntOrNull()
    private val lib = all().let { l -> if (few == null) l else l.sortedBy { it.first != FOCUS }.take(few) }
    /** 943: VOLTCAP_PRESETYEARS=2: the games came out in only so many years (Timeline: long rows); -3: counted the other way, the game you're on in the last one. */
    private val years = System.getenv("VOLTCAP_PRESETYEARS")?.toIntOrNull() ?: 9

    /** 940: VOLTCAP_PRESETSHOT=steps: the same home with a short, a long and a very long name in front, one after the other. */
    private val steps get() = System.getenv("VOLTCAP_PRESETSHOT") == "steps"
    private fun all() = if (steps) STEPS.mapIndexed { i, n -> Triple(n, listOf("PS1", "GBA", "PS1", "SNES", "PS1", "N64")[i % 6], listOf("Castle_of_Embers", "Star_Courier", "Cloud_Garden", "Frost_Peak", "Moonlit_Harbor", "Neon_Alley")[i % 6]) }
        else if (starter) listOf("Moonlit Harbor" to "PS1", "Sunset Circuit" to "SNES", "Star Courier" to "GBA", "Castle of Embers" to "PS1", "Deep Blue Drift" to "N64", "Neon Alley" to "Genesis",
        "Pine Valley" to "GBA", "Desert Road" to "SNES", "Cloud Garden" to "PS1", "Robot Parade" to "N64", "Frost Peak" to "SNES", "Lantern Night" to "GBA").map { (n, p) -> Triple(n, p, n.replace(' ', '_')) } else listOf(
        Triple("Chrono Trigger", "SNES", "Chrono_Trigger"), Triple("Super Metroid", "SNES", "Super_Metroid"),
        Triple("Super Mario World", "SNES", "Super_Mario_World"), Triple("Metroid Fusion", "GBA", "Metroid_Fusion"),
        Triple("Golden Sun", "GBA", "Golden_Sun"), Triple("Advance Wars", "GBA", "Advance_Wars"),
        Triple("The Legend of Zelda: The Minish Cap", "GBA", "Legend_of_Zelda_The_-_The_Minish_Cap"),
        Triple("Castlevania: Symphony of the Night", "PS1", "Castlevania_-_Symphony_of_the_Night"),
        Triple("Final Fantasy VII", "PS1", "Final_Fantasy_VII"), Triple("Metal Gear Solid", "PS1", "Metal_Gear_Solid"),
        Triple("Super Mario 64", "N64", "Super_Mario_64"), Triple("Sonic the Hedgehog 2", "Genesis", "Sonic_The_Hedgehog_2")
    )
    private val games = lib.mapIndexed { i, (n, p, _) -> Game(n, p, 1, SourceType.ROM, romPath = "/r/$i.rom", raGameId = 100 + i) }
    private fun <T> each(f: (Int) -> T): Map<String, T> = games.indices.associate { games[it].stableKey to f(it) }

    private var view: android.view.View? = null
    private var shown by mutableStateOf(true)
    /** 864: VOLTCAP_PRESETLOOK, a comma list on every preset at once: BIG (text x1.3), LONG (long names), a theme's name, a player colour's. */
    private val look = System.getenv("VOLTCAP_PRESETLOOK")?.split(',')?.map { it.trim() }.orEmpty()
    private fun frames(n: Int) = repeat(n) {
        androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications(); compose.mainClock.advanceTimeByFrame()
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(16))
    }
    /** 885: the writing under 3:1 on what is really drawn behind it, to contrast.txt beside the pictures (only when a theme is asked for). */
    private fun contrast(dir: File, name: String, nodes: List<androidx.compose.ui.semantics.SemanticsNode>, shot: android.graphics.Bitmap) {
        if (theme == com.shelf.launcher.ui.theme.AppTheme.EMBER) return
        val all = mutableListOf<androidx.compose.ui.semantics.SemanticsNode>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) { all += n; n.children.forEach(::walk) }
        nodes.forEach(::walk)
        TextContrast883.weak(all, shot, 3.0).forEach { w -> File(dir, "contrast.txt").appendText("%s\t%.2f\t%s\t%06X on %06X\n".format(java.util.Locale.US, name, w.ratio,
            w.text.replace('\n', ' '), w.ink.toArgb() and 0xFFFFFF, w.ground.toArgb() and 0xFFFFFF)) }
    }
    private val theme get() = look.firstNotNullOfOrNull { l -> com.shelf.launcher.ui.theme.AppTheme.values().firstOrNull { it.name == l } } ?: com.shelf.launcher.ui.theme.AppTheme.EMBER

    private fun settle() { frames(40); repeat(10) { Thread.sleep(30); frames(3) }; frames(20) }

    @Suppress("UNCHECKED_CAST")
    private fun flow(vm: LauncherViewModel) = LauncherViewModel::class.java.getDeclaredField("_uiState").apply { isAccessible = true }.get(vm) as
        kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>

    private fun fill(st: LauncherUiState, a: AppearanceSettings): LauncherUiState {
        val list = games.indices.associate { i -> games[i].stableKey to (0 until 24).map { n ->
            val got = n < 6 + i
            RaAchievementDetail(i * 100 + n, NAMES[n % NAMES.size], if (n % 6 == 3) "" else ABOUT[n % ABOUT.size], 10, "https://badges.test/${(n + i) % 12}", null, if (got) "2026-12-01 10:00:00" else null, null, 40f - n, n)
        } }
        return st.copy(
            games = games, libraryLoaded = true, appearance = a, focusedIndex = games.sortedBy { it.name.lowercase() }.indexOfFirst { it.name == (if (starter) lead else FOCUS) },
            art = each { GameArt(gridUrl = File(art, "box_${lib[it].third}.png").absolutePath, heroUrl = File(art, "sna_${lib[it].third}.png").absolutePath,
                logoUrl = File(part, "logo_${lib[it].third}.png").absolutePath) },
            screenshots = each { listOf(File(art, "sna_${lib[it].third}.png").absolutePath) },
            physicalMedia = each { emptyList() }, metadataReady = false,
            metadata = each { GameMetadata(games[it].name, STORY, 1994 + (if (years > 0) it % years else -years - 1 - it % -years), 88, 20, listOf("Adventure", "Action"), "Studio", 12.0, 18.0, 25.0, 90) },
            playtime = each { 3_600_000L * (2 + it) + 900_000L }, lastPlayedAt = each { System.currentTimeMillis() - 86_400_000L * (1 + it) },
            raProgress = each { RaGameProgress(NumPossibleAchievements = 24, NumAchieved = 6 + it, PossibleScore = 240, ScoreAchieved = 60 + it * 10) },
            raAchievementDetails = list, raCompletionById = if ("GOLD" in look) games.indices.associate { 100 + it to com.shelf.launcher.data.RaCompletionEntry(HighestAwardKind = if (it % 2 == 0) "mastered" else "completed") } else emptyMap(), nowPlaying = com.shelf.launcher.data.NowPlaying(if ("LONG" in look) "Quiet Orbit above the Seven Drowned Cities (Extended Night Version)" else "Quiet Orbit", if ("LONG" in look) "The Night Shift Orchestra & the Harbour Choir" else "The Night Shift", "music.test", true, durationMs = 214_000)
        )
    }

    @Test fun gallery() {
        assumeTrue(want != null); assumeTrue(File(art, "box_${lib[0].third}.png").exists())
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        com.shelf.launcher.data.FirstRun.markDone(ctx)
        Features.warmUiStores(); com.shelf.launcher.data.Packs.version.intValue
        TestHooks.previewOnly = true
        TestHooks.statusFake.value = mapOf("batt" to 76, "wifi" to 1)
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        for (s in NewsFeed.SOURCES) NewsFeed.seed(s.id, emptyList())
        NewsFeed.seed("timeextension", listOf(NewsItem("A lost handheld prototype has been found and saved after 25 years", "", "Time Extension", System.currentTimeMillis() - 7_200_000)))
        val loader = coil.ImageLoader.Builder(ctx).memoryCache { coil.memory.MemoryCache.Builder(ctx).maxSizeBytes(256 * 1024 * 1024).build() }.components {
            add(coil.map.Mapper<String, File> { d, _ -> d.takeIf { it.startsWith("https://badges.test/") }?.let { File(part, "badge${it.substringAfterLast('/')}.png") } })
        }.build()
        // (The app puts its own loader in as soon as it starts: this one stands in for it.)
        com.shelf.launcher.data.ArtStorage::class.java.getDeclaredField("installed").apply { isAccessible = true }.set(null, loader)
        coil.Coil.setImageLoader(loader)
        val dir = File("build/presets848").apply { mkdirs() }
        val vm = LauncherViewModel(ctx)
        val plain = AppearanceSettings(loopRow = true, textScale = if (LOOK_BIG in look) 130 else 100 /* (867: Voltcap's own text size - the parts missed it) */, introStyle = com.shelf.launcher.data.IntroStyle.OFF)
        val s = flow(vm)
        compose.mainClock.autoAdvance = false
        s.value = fill(s.value, plain)
        val start = Features.snapshot().mapValues { it.value.toString() }
        compose.setContent {
            view = androidx.compose.ui.platform.LocalView.current.rootView
            val a = s.value.appearance
            run {
                ShelfLauncherTheme(appTheme = look.firstNotNullOfOrNull { l -> com.shelf.launcher.ui.theme.AppTheme.values().firstOrNull { it.name == l } } ?: com.shelf.launcher.ui.theme.AppTheme.EMBER, appearance = a) { LauncherScreen(vm) }
            }
        }
        settle(); settle()
        val withParts = System.getenv("VOLTCAP_PRESETSHOT") == "parts"
        // (956: VOLTCAP_PRESETS=LAYOUTS: every layout as it is, lp_<layout> - the pictures of the layout picker, with VOLTCAP_STARTER=1; LAYOUTS,CUBE: only that one.)
        val bare0 = if ("LAYOUTS" in want!!) com.shelf.launcher.data.HomeLayout.pickable.filter { want.size == 1 || it.name in want }
            .map { l -> com.shelf.launcher.data.LayoutPreset("lp_${l.name.lowercase()}", l.label, "", true, null, { it.copy(homeLayout = l) }, l) } else emptyList()
        val list = if (bare0.isNotEmpty()) bare0 else LayoutPresets.builtIns.filter { p -> ("1" in want!! || p.id in want || p.layout?.name in want) && (!withParts || p.parts.isNotEmpty()) }.let { l -> if ("ONE" in want!!) LayoutPresets.builtIns.distinctBy { it.layout } else l } // (877: ONE: a preset per layout)
        for (p in list.take(1) + list) { // (The first one twice: its covers were still loading in the first picture of a run.)
            Features.restore(start)
            // (877: CARTS in VOLTCAP_PRESETLOOK: the cartridges / discs look on every layout.)
            val a = p.apply(plain).let { if ("CARTS" in look) it.copy(cardArtType = com.shelf.launcher.data.CardArtType.CARTRIDGE_DISC) else it }.let { if ("GOLD" in look) it.copy(masteredStyle = com.shelf.launcher.data.MasteredStyle.BORDER) else it }
            applyPresetExtras(p, a); lead = leads[p.id] ?: if (bare0.isEmpty()) "Moonlit Harbor" else LEADS[bare0.indexOf(p) % LEADS.size]
            // (881: GOLD: every game mastered or completed, with the golden border.)
            // (879: SIDES: the sides of cases laid out like the real ones; SPINES: the spines look on every layout.)
            if ("SIDES" in look) Features.caseSpines.value = true
            if ("SPINES" in look) Features.spineLook.value = true
            look.firstNotNullOfOrNull { l -> Features.PlayerColour.values().firstOrNull { it.name == l } }?.let { Features.playerColour.value = it }
            val back = System.getenv("VOLTCAP_PRESETSHOT") == "back" // (858: with the background suggested with it)
            s.value = fill(s.value, if (back) com.shelf.launcher.data.PresetBackgrounds.use(p.id, a)
                // (943: VOLTCAP_PRESETSCENE=TWIN_SPIRAL: that scene behind every preset.)
                else System.getenv("VOLTCAP_PRESETSCENE")?.let { a.copy(backgroundStyle = com.shelf.launcher.data.BackgroundStyle.ANIMATED, sceneTheme = it) } ?: a)
            // (867: VOLTCAP_PRESETPLUS: these parts on as well, one press each as in Settings.)
            System.getenv("VOLTCAP_PRESETPLUS")?.split(',')?.forEach { x -> if (!HomePartsQuick.on(a.homeLayout, x)) HomePartsQuick.turn(a.homeLayout, x) }
            settle(); settle()
            if (steps) { stepThrough(p.id, s, dir); continue }
            val bare = System.getenv("VOLTCAP_PRESETSHOT") == "bare"
            val cut = System.getenv("VOLTCAP_PRESETSHOT") == "cut" // (853: the covers cut to fill their cards, to compare)
            if (cut) { Features.wholeCovers.value = false; settle() }
            if (bare) { Features.overlayParts.value = ""; settle() }
            // (860: what's free on each layout: no parts, a black background, and where everything with words or a press on it is - tools/qa/tools/partspots.py.)
            if (System.getenv("VOLTCAP_PRESETSHOT") == "free") {
                Features.overlayParts.value = ""
                com.shelf.launcher.data.PresetBackgrounds.all(p.id).firstOrNull { it.scene != null || it.style != null }?.let { Features.restore(it.options) }
                s.value = fill(s.value, a.copy(backgroundStyle = com.shelf.launcher.data.BackgroundStyle.BLACK)); settle(); settle()
                hardwareShot(view!!); settle()
                val d = view!!.resources.displayMetrics.density
                val seen = ArrayList<Pair<String, androidx.compose.ui.geometry.Rect>>()
                File(dir, "${size}_${p.id}${look.joinToString("") { "_$it" }}_free.txt").printWriter().use { w ->
                    fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
                        val c = n.config; val b = n.boundsInRoot
                        val what = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString(" ") { it.text }
                            ?: c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.joinToString(" ")
                            ?: if (c.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)) "press" else null
                        if (what != null && b.width > 0 && b.height > 0) w.println("%.1f %.1f %.1f %.1f %s".format(java.util.Locale.US, b.left / d, b.top / d, b.right / d, b.bottom / d, what.replace('\n', ' ')))
                        if (what != null && b.width > 0 && b.height > 0) seen += what to androidx.compose.ui.geometry.Rect(b.left / d, b.top / d, b.right / d, b.bottom / d)
                        n.children.forEach(::walk)
                    }
                    compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().take(1).forEach(::walk)
                }
                // (952: the places the layout's own parts would get, over its own words and keys: clash.txt.)
                val sw = view!!.width / d; val sh = view!!.height / d
                if (p.layout != com.shelf.launcher.data.HomeLayout.CLASSIC && p.layout != com.shelf.launcher.data.HomeLayout.TILES) {
                    val sets = listOf(p.parts.filter { it.auto }.map { it.part }) + HomePartsQuick.list.map { listOf(it.first) }
                    for (set in sets) for ((part, at) in PartSpots.place(p.layout ?: continue, set, sw, sh, spots = if (p.layout == com.shelf.launcher.data.HomeLayout.DASH) PartSpots.dashSpots(sw, sh) else PartSpots.of(p.layout!!, sw, sh))) for ((what, r) in seen) {
                        if (r.width * r.height > (if (what == "press") 0.06f else 0.3f) * sw * sh) continue
                        val x = r.intersect(at.room)
                        if (x.width > 2f && x.height > 2f) File(dir, "clash.txt").appendText("$size ${p.id} ${p.layout} ${set.size} $part ${at.room.left.toInt()},${at.room.top.toInt()},${at.room.right.toInt()},${at.room.bottom.toInt()} over '$what' ${r.left.toInt()},${r.top.toInt()},${r.right.toInt()},${r.bottom.toInt()}\n")
                    }
                }
                java.io.FileOutputStream(File(dir, "${size}_${p.id}${look.joinToString("") { "_$it" }}_free.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                continue
            }
            hardwareShot(view!!); settle() // (Pictures start to fade in when they are first drawn: here only as a shot is taken.)
            java.io.FileOutputStream(File(dir, "${size}_${p.id}${if (bare) "_bare" else if (cut) "_cut" else if (back) "_back" else ""}${look.joinToString("") { "_$it" }}.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            contrast(dir, p.id, listOf(compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().first()), hardwareShot(view!!))
        }
    }

    /** 940: what lies on what, and which part moves, as the name in front gets longer: steps.txt and a picture of each. */
    private fun stepThrough(id: String, s: kotlinx.coroutines.flow.MutableStateFlow<LauncherUiState>, dir: File) {
        val log = File(dir, "${size}_steps.txt")
        val d = view!!.resources.displayMetrics.density
        // (VOLTCAP_STEPSHAND: as the owner does in Edit Home: the achievements put by hand right beside the name of a short-named game.)
        val l = s.value.appearance.homeLayout
        val hand = System.getenv("VOLTCAP_STEPSHAND") != null
        fun texts() = VisibleText940.of(compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().first())
        var before: Map<String, androidx.compose.ui.geometry.Rect>? = null
        // 941: the home's own line about the game (its play time, else its year) stays where it is, whatever the name's length.
        val facts = ArrayList<String>()
        val order = games.sortedBy { it.name.lowercase() }
        STEPS.forEachIndexed { n, name ->
            s.value = s.value.copy(focusedIndex = order.indexOfFirst { it.name == name },
                metadata = s.value.metadata.mapValues { (k, m) -> val g = games.first { it.stableKey == k }; m.copy(summary = if (STEPS.indexOf(g.name) % 3 == 1) "A short story." else STORY) })
            HomeIdle.poke() // (941: a long run let the screensaver over the later homes)
            settle(); hardwareShot(view!!); settle()
            if (n == 0 && hand) {
                Features.overlayParts.value = ""; settle()
                val own = texts().filter { it.first.equals(name, ignoreCase = true) }.maxByOrNull { it.second.height }?.second
                log.appendText("$id\tNAME\t0\t${own?.let { "${(it.left / d).toInt()},${(it.top / d).toInt()} ${(it.width / d).toInt()}x${(it.height / d).toInt()}" }}\n")
                if (own == null) return
                HomePartsQuick.turn(l, HomeWidgets.ACH); val key = HomeWidgets.overlayId(l, HomeWidgets.ACH)
                HomeWidgets.set(key, 0f, 0f); settle(); settle()
                val b = PartRects.at[key]; val sw = view!!.width / d; val sh = view!!.height / d
                if (b != null) HomeWidgets.set(key, ((maxOf(own.right / d + 14f, own.left / d + 150f) - 14f) / (sw - 28f - b.width)).coerceIn(0f, 1f), ((own.top / d - 10f - 20f) / (sh - 20f - b.height)).coerceIn(0f, 1f))
                settle(); settle()
            }
            val at = PartRects.at.toMap()
            before?.let { b -> at.forEach { (k, r) -> b[k]?.let { o -> if (kotlin.math.abs(o.left - r.left) > 1.5f || kotlin.math.abs(o.top - r.top) > 1.5f) log.appendText("$id\tMOVES\t$n\t$k ${o.left.toInt()},${o.top.toInt()} -> ${r.left.toInt()},${r.top.toInt()}\n") } } }
            before = at
            val shown = texts()
            if (hand) at[HomeWidgets.overlayId(l, HomeWidgets.ACH)]?.let { p -> shown.filter { it.first.equals(name, ignoreCase = true) }.forEach { (t, r) ->
                val x = r.intersect(androidx.compose.ui.geometry.Rect(p.left * d, p.top * d, p.right * d, p.bottom * d))
                if (x.width > 4 * d && x.height > 4 * d) log.appendText("$id\tUNDER\t$n\t'${t.take(30)}' runs ${(x.width / d).toInt()} dp under the part (${(r.left / d).toInt()},${(r.top / d).toInt()} ${(r.width / d).toInt()}x${(r.height / d).toInt()})\n")
            } }
            facts += shown.filter { (t, _) -> Regex("(^|\\D)${n + 2} ?h ?15|(^|\\D)${n + 1994}(\\D|$)").containsMatchIn(t) }.map { (_, r) -> (r.center.y / d).toInt() }.distinct().sorted().joinToString(",")
            if (n == STEPS.lastIndex && facts.distinct().size > 1) log.appendText("$id\tSHIFT\t-\tfacts at y ${facts.joinToString(" | ")}\n")
            for (i in shown.indices) for (j in i + 1 until shown.size) {
                val x = shown[i].second.intersect(shown[j].second)
                if (shown[i].first != shown[j].first && x.width > 4 * d && x.height > 4 * d)
                    log.appendText("$id\tOVER\t$n\t'${shown[i].first.take(40)}' on '${shown[j].first.take(40)}' ${(x.width / d).toInt()}x${(x.height / d).toInt()} at ${(x.left / d).toInt()},${(x.top / d).toInt()}\n")
            }
            java.io.FileOutputStream(File(dir, "${size}_${id}_step$n${look.joinToString("") { "_$it" }}.png")).use { hardwareShot(view!!).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    /**
     * 868: every layout's own game window with a game's real cover, art, story, achievements and playtime (NovaWindow819's sheet has none of
     * them). VOLTCAP_PRESETWINS=ALL or layouts, comma separated; VOLTCAP_PRESETLOOK=BIG for large text;
     * VOLTCAP_PRESETWINPAGE=DETAILS | TROPHIES | OPTIONS | PERF | MORE for another page of it. CLOUD RENDER - never hardware evidence.
     */
    @Test fun windows() {
        val wins = System.getenv("VOLTCAP_PRESETWINS")?.split(',')
        val winPage = System.getenv("VOLTCAP_PRESETWINPAGE")
        assumeTrue(wins != null); assumeTrue(File(art, "box_Chrono_Trigger.png").exists())
        val ctx = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.app.Application>()
        Features.warmUiStores(); TestHooks.previewOnly = true
        HomeScans.map = games.associate { it.stableKey to emptyList() }
        val loader = coil.ImageLoader.Builder(ctx).components {
            add(coil.map.Mapper<String, File> { d, _ -> d.takeIf { it.startsWith("https://badges.test/") }?.let { File(part, "badge${it.substringAfterLast('/')}.png") } })
        }.build()
        com.shelf.launcher.data.ArtStorage::class.java.getDeclaredField("installed").apply { isAccessible = true }.set(null, loader)
        coil.Coil.setImageLoader(loader)
        val dir = File("build/presetwins").apply { mkdirs() }
        val plain = AppearanceSettings(textScale = if (LOOK_BIG in look) 130 else 100)
        val now = mutableStateOf<Pair<com.shelf.launcher.data.HomeLayout, Game>?>(null)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val t = now.value
            if (t != null) androidx.compose.runtime.key(t) {
                val a = plain.copy(homeLayout = t.first)
                ShelfLauncherTheme(appTheme = theme, appearance = a) {
                    val st = fill(LauncherUiState(), a)
                    GameWindow(t.first, t.second, st, st.art, onClose = {}, onPlay = {}, onFullDetails = {}, onNeedMedia = {},
                        options = REAL_OPTIONS)
                }
            }
        }
        for (l in com.shelf.launcher.data.HomeLayout.values().filter { "ALL" in wins!! || it.name in wins }) for ((tag, i) in listOf("square" to 3, "tall" to 11)) {
            now.value = l to games[i]; settle()
            winPage?.let { if (it == "MORE") TestHooks.winMore.value = true else TestHooks.winPage.value = WinPage.valueOf(it); settle() }
            runCatching {
                val v = org.robolectric.shadows.ShadowDialog.getLatestDialog()!!.window!!.decorView
                hardwareShot(v); settle()
                java.io.FileOutputStream(File(dir, "${size}_${l.name}_$tag${winPage?.let { "_$it" } ?: ""}${look.joinToString("") { "_$it" }}.png")).use { hardwareShot(v).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
                contrast(dir, "${l.name}_$tag", listOf(compose.onAllNodes(androidx.compose.ui.test.isRoot(), useUnmergedTree = true).fetchSemanticsNodes().last()), hardwareShot(v))
            }.onFailure { println("PRESETWINS $l $tag: $it") }
            now.value = null; frames(20)
        }
    }

    @org.junit.After fun reset() { TestHooks.previewOnly = false; TestHooks.statusFake.value = null; for (x in NewsFeed.SOURCES) NewsFeed.forget(x.id) }

    private companion object {
        const val FOCUS = "Metroid Fusion"
        val LEADS = listOf("Moonlit Harbor", "Cloud Garden", "Sunset Circuit", "Castle of Embers", "Star Courier", "Frost Peak", "Desert Road", "Lantern Night", "Deep Blue Drift", "Neon Alley", "Robot Parade")
        val STEPS = listOf("Forts", "Castlevania: Symphony of the Night", "The Legend of the Very Long Name: Chronicles of the Forgotten Kingdom - Game of the Year Edition", "Golden Sun", "Shadow of the Colossus", "Ico")
        const val LOOK_BIG = "BIG"
        val NAMES = listOf("First steps", "Quick on the draw", "No one left behind", "Every last secret", "Untouched", "The long way round")
        val ABOUT = listOf("Clear the first area without losing a life", "Beat a rival in under ten seconds", "Bring the whole crew home", "", "Finish a stage without a scratch", "Take every side road there is")
        const val STORY = "A research station high above a quiet planet stops answering. You are sent in alone, with half your gear gone, to find out what " +
            "woke up inside - and why it looks so much like you."
    }
}

/** "All files access" is on: the view model asks at once, and Robolectric has no storage to answer about. */
@org.robolectric.annotation.Implements(android.os.Environment::class)
internal class AllFiles848 : org.robolectric.shadows.ShadowEnvironment() {
    companion object { @org.robolectric.annotation.Implementation @JvmStatic fun isExternalStorageManager(): Boolean = true }
}

/** The same at a 4:3 handheld's screen (640 x 480 dp). */
@Config(qualifiers = "w640dp-h480dp-land-hdpi", shadows = [AllFiles848::class])
internal class PresetHome848bRoboTest : PresetHome848RoboTest() { override val size = "nova" }

/** 940: the same at the Thor's main screen (960 x 540 dp). */
@Config(qualifiers = "w960dp-h540dp-land-hdpi", shadows = [AllFiles848::class])
internal class PresetHome848cRoboTest : PresetHome848RoboTest() { override val size = "thor" }

/** 952: the same at the KONKR's 3:2 screen (640 x 427 dp). */
@Config(qualifiers = "w640dp-h427dp-land-hdpi", shadows = [AllFiles848::class])
internal class PresetHome848dRoboTest : PresetHome848RoboTest() { override val size = "konkr" }

/** The options a ROM really has (gameWindowOptions), for the pictures. */
private val REAL_OPTIONS = listOf(WinOption("Add to favorites") {}, WinOption("Game settings", "Sync, second screen, artwork, look — for this game") {},
    WinOption("Music", "Music of its own while you're on it") {}, WinOption("Guide", "Walkthrough that follows where you are") {},
    WinOption("Status: none", "Playing, finished, dropped or wishlist") {}, WinOption("Collections", "Add it to one of your own lists") {},
    WinOption("Emulator for Game Boy Advance", "Which app — and core — runs this console") {}, WinOption("Achievement matching", "Hash, custom hash or game ID") {},
    WinOption("Hide from library", destructive = true) {})
