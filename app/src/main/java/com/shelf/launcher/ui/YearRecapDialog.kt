package com.shelf.launcher.ui

import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlaytimeStore
import com.shelf.launcher.data.YearRecap
import com.shelf.launcher.ui.theme.Ds
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The recap (see [YearRecap]) for a week, a month or a year: total time, days played, the top three on
 * a podium (their covers drop in, 3rd → 2nd → 1st), the longest streak and session, the most-played
 * list, a bar for every day (week / month) or month (year) and the consoles you played most.
 * ◀ ▶ step back / forward a week, month or year · L1 / R1 switch between week, month and year ·
 * X removes apps (not games) that shouldn't count · ▲ ▼ scroll · B or A closes.
 */
@Composable
internal fun YearRecapDialog(
    period: YearRecap.Period,
    games: List<Game>,
    coverForLib: (String) -> String?,
    /** Update 117: a game from another device that isn't on this one: its cover looked up by name (null: not yet). */
    foreignCover: (String) -> String? = { null },
    /** Update 117: asks for those covers (games made from the other devices' names and consoles). */
    onNeedForeignCovers: (List<Game>) -> Unit = {},
    /** The game's hero picture, for the background when there are no badges to tile. */
    heroFor: (String) -> String? = { null },
    /** RetroAchievements progress per game ID (count + % and masteries). */
    completion: Map<Int, com.shelf.launcher.data.RaCompletionEntry> = emptyMap(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sounds = LocalUiSounds.current
    val byKey = remember(games) { games.associateBy { it.stableKey } }
    val names = LocalTitleOptions.current
    var current by remember(period) { mutableStateOf(period) }
    // Bumped when an app is removed from / put back into recaps, so the recap is added up again.
    var hiddenVersion by remember { mutableStateOf(0) }
    var pickApps by remember { mutableStateOf(false) }
    // (856: the page shown stays until the next one is added up, then title, numbers and pictures change together - it went blank in between.)
    val recap by produceState<YearRecap.Recap?>(null, current, hiddenVersion) {
        value = withContext(Dispatchers.IO) {
            runCatching { YearRecap.build(context, current) { k -> byKey[k]?.platform } }.getOrNull()
        }
    }
    // Achievements of the period: unlocks, count + %, completion changes, milestones.
    val achOf by produceState<Pair<String, com.shelf.launcher.data.RecapAchievements.Result?>?>(null, current) {
        value = current.id to runCatching { com.shelf.launcher.data.RecapAchievements.build(context, current, games, completion) }.getOrNull()
    }
    val shown = recap?.period ?: current
    val ach = achOf?.takeIf { it.first == shown.id }?.second
    LaunchedEffect(period) { YearRecap.markShown(context, period) }
    // Update 117: games played on your other devices that aren't on this one — their name, and their cover (looked up
    // by name) or a disc of their console (Stats › "Recaps include your other devices").
    val others = recap?.otherInfo.orEmpty()
    // (Update 317as, Toni: "Stats don't show pictures of games that aren't on my device": a game played here and since
    // removed was neither in the library nor another device's — no picture at all. Its cover is looked up by the name in
    // its file's address, as the other devices' games are; the console guessed from its folder.)
    val gone = remember(recap) {
        val r = recap ?: return@remember emptyList<String>()
        (r.topGames.map { it.key } + listOfNotNull(r.longestSessionKey, r.firstKey)).distinct()
            .filter { k -> byKey[k] == null && k !in others && k.contains('/') }
    }
    LaunchedEffect(others, gone) {
        val wanted = (if (com.shelf.launcher.data.Features.recapForeignArt.value == com.shelf.launcher.data.Features.RecapForeignArt.COVER)
            others.map { (k, i) -> Game(i.name.ifBlank { k.substringAfterLast('/') }, i.platform, 0, com.shelf.launcher.data.SourceType.ROM, romPath = k) }
        else emptyList()) + gone.map { k -> com.shelf.launcher.data.goneGame(k) }
        if (wanted.isNotEmpty()) onNeedForeignCovers(wanted)
    }
    val coverFor: (String) -> String? = { k ->
        coverForLib(k) ?: (if (byKey[k] == null && k !in others) foreignCover(k) else null) ?: others[k]?.let { info ->
            val disc = com.shelf.launcher.data.SystemLogos.discAsset(info.platform)?.let { "file:///android_asset/$it" }
            if (com.shelf.launcher.data.Features.recapForeignArt.value == com.shelf.launcher.data.Features.RecapForeignArt.DISC) disc
            else foreignCover(k) ?: disc
        }
    }
    val apps = remember { HashMap<String, Game?>() } // (936: PXPlay opened by hand - by its name and icon)
    fun appOf(k: String): Game? = apps.getOrPut(k) { com.shelf.launcher.data.playedApp(context, k) }
    fun nameOf(key: String?): String = key?.let { k ->
        byKey[k]?.name?.let { gameDisplayName(it) } ?: others[k]?.name?.takeIf { it.isNotBlank() }?.let { gameDisplayName(it) }
            ?: appOf(k)?.name ?: k.substringAfterLast('/').substringBeforeLast('.')
    } ?: "—"
    // (829: a game without a cover shows its console, not a blank square)
    val gameOf: (String?) -> Game? = { k -> k?.let { byKey[it] ?: others[it]?.let { i -> Game(i.name, i.platform, 0, com.shelf.launcher.data.SourceType.ROM, romPath = it) } ?: appOf(it) } }
    // Update 418: the period's podium / hero covers and its badges are queued into Coil's cache as soon as the recap is known
    // (non-blocking enqueue; covers of other devices' / removed games arrive through onNeedForeignCovers and re-run this), so
    // the podium, rows and backdrop don't show a blank frame while their picture loads. Disposed with the dialog.
    val artCtx = androidx.compose.ui.platform.LocalContext.current
    val warmUrls = (recap?.topGames.orEmpty().flatMap { listOfNotNull(coverFor(it.key), heroFor(it.key)) } + ach?.badges.orEmpty()).distinct().take(40)
    LaunchedEffect(warmUrls) {
        val loader = coil.Coil.imageLoader(artCtx)
        val hs = warmUrls.filter { it.startsWith("http") }.map { loader.enqueue(coil.request.ImageRequest.Builder(artCtx).data(it).build()) }
        try { kotlinx.coroutines.awaitCancellation() } finally { hs.forEach { h -> h.dispose() } }
    }
    var bar by androidx.compose.runtime.remember { androidx.compose.runtime.mutableIntStateOf(-1) } // (867, D771: Left / Right change the week at once, as the line below says; Up goes to the buttons)
    // (842, D715: opened or used by touch nothing is lit; the first button press lights it.)
    val hostView = androidx.compose.ui.platform.LocalView.current
    var lit by remember { mutableStateOf(openedByPad(hostView)) }
    fun switchTo(p: YearRecap.Period) { if (p.id != current.id) { current = p; sounds?.play(UiSound.MOVE) } }
    fun step(delta: Int) {
        val next = (current.offset + delta).coerceAtMost(0)
        if (next != current.offset || current.id.startsWith("anniv")) switchTo(YearRecap.period(current.kind, next))
    }
    fun cycleKind(delta: Int) {
        val all = YearRecap.Kind.values()
        val to = all[(current.kind.ordinal + delta + all.size) % all.size]
        if (bar in all.indices) bar = to.ordinal // (842, D715: the light stayed on "Week" while R2 went on to the month and the year)
        switchTo(YearRecap.period(to))
    }

    // Update 418: which control the D-pad is on: 0..2 = Week / Month / Year, 3 = prev, 4 = next, -1 = the page below (scrolls).
    // Starts in the page (867); on the buttons left / right move between them and A picks one; the selected period (filled) and
    // the controller-focused button (white ring) are drawn differently.
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(60); runCatching { focus.requestFocus() } }
    LaunchedEffect(current.id) { scroll.scrollTo(0) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ImmersiveDialogWindow()
        // (884: always a dark page with white writing - the light theme's deep accent was dark blue on black here)
        com.shelf.launcher.ui.theme.ProvideDarkGround {
        Box(
            Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(Ds.rXLarge))
                .background(
                    Brush.linearGradient(
                        listOf(
                            ShelfTheme.accent.copy(alpha = 0.55f).compositeOverBlack(),
                            Color(0xFF07080D),
                            ShelfTheme.colors.secondary.copy(alpha = 0.35f).compositeOverBlack()
                        )
                    )
                )
                .focusRequester(focus)
                .focusable()
                .onKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
                    lit = true; KeyInput.lastWasKey = true
                    when (e.key) {
                        Key.DirectionDown -> { if (bar >= 0) bar = -1 else scope.launch { scroll.animateScrollBy(scroll.readStep()) }; true }
                        Key.DirectionUp -> {
                            if (bar < 0 && scroll.value <= 0) bar = current.kind.ordinal
                            else if (bar < 0) scope.launch { scroll.animateScrollBy(-scroll.readStep()) }
                            true
                        }
                        Key.DirectionLeft -> { if (bar >= 0) bar = (bar - 1).coerceAtLeast(0) else step(-1); true }
                        Key.DirectionRight -> { if (bar >= 0) bar = (bar + 1).coerceAtMost(4) else step(1); true }
                        Key.ButtonA, Key.Enter, Key.NumPadEnter, Key.DirectionCenter -> {
                            val kinds = YearRecap.Kind.values()
                            when {
                                // (921: a stretch with nothing in it has one button: the one before.)
                                bar < 0 && recap?.let { it.totalMs <= 0L } == true -> if (e.nativeKeyEvent.repeatCount == 0) step(-1)
                                bar < 0 -> if (e.nativeKeyEvent.repeatCount == 0) onDismiss() // (867: the A that opened it, still held, never closes it)
                                bar < kinds.size -> switchTo(YearRecap.period(kinds[bar]))
                                bar == kinds.size -> step(-1)
                                current.offset < 0 || current.id.startsWith("anniv") -> step(1)
                            }
                            true
                        }
                        // L2 / R2 (and L1 / R1, as before): week → month → year.
                        Key.ButtonL2, Key.ButtonL1, Key.PageUp -> { cycleKind(-1); true }
                        Key.ButtonR2, Key.ButtonR1, Key.PageDown -> { cycleKind(1); true }
                        Key.ButtonX -> { pickApps = true; true }
                        Key.ButtonB, Key.Back, Key.Escape -> { onDismiss(); true }
                        else -> false
                    }
                }
        ) {
            val r = recap
            // The background: the period's badges tiled into a slowly drifting wall, or (no badges) the
            // heroes of its most-played games taking turns.
            RecapBackdrop(
                badges = ach?.badges.orEmpty(),
                heroes = r?.topGames.orEmpty().mapNotNull { heroFor(it.key) ?: coverFor(it.key) }.distinct().take(5)
            )
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth >= RECAP_WIDE
            val titleBeside = maxWidth / androidx.compose.ui.platform.LocalDensity.current.fontScale >= RECAP_TITLE
            Column(
                Modifier.fillMaxSize().verticalScroll(scroll).padding(Ds.s5),
                verticalArrangement = Arrangement.spacedBy(Ds.s4)
            ) {
                // Week / Month / Year, and ◀ ▶ through earlier ones (856: the title between them where there is room, so the page starts higher).
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Ds.s2)) {
                    YearRecap.Kind.values().forEach { k ->
                        RecapPill(k.label, selected = current.kind == k && !current.id.startsWith("anniv"), focused = lit && bar == k.ordinal) { lit = false; bar = k.ordinal; switchTo(YearRecap.period(k)) }
                    }
                    if (titleBeside) FullText(shown.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, reserve = false,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f).padding(horizontal = Ds.s3))
                    else Spacer(Modifier.weight(1f))
                    RecapPill("◀", selected = false, focused = lit && bar == 3) { lit = false; bar = 3; step(-1) }
                    RecapPill("▶", selected = false, focused = lit && bar == 4, enabled = current.offset < 0 || current.id.startsWith("anniv")) { lit = false; step(1) }
                }
                if (!titleBeside) FullText(shown.title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, maxLines = 2, reserve = false)
                if (r == null) {
                    Text("Adding it all up…", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                } else if (r.totalMs <= 0L) {
                    RecapNothing(shown, lit && bar < 0) { step(-1) }
                } else {
                val podium: @Composable () -> Unit = {
                    if (r.topGames.isNotEmpty()) key(shown.id, hiddenVersion) { RecapPodium(r.topGames.take(3), coverFor, ::nameOf, gameOf) }
                }
                // The first screen: how much, against the time before, and the top three.
                if (wide) Row(horizontalArrangement = Arrangement.spacedBy(Ds.s4), verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(0.44f), verticalArrangement = Arrangement.spacedBy(Ds.s3)) { RecapTotal(r); RecapTiles(r, twoRows = true) }
                    Box(Modifier.weight(0.56f)) { podium() }
                } else { RecapTotal(r); podium(); RecapTiles(r, twoRows = false) }
                // When: a week's days, a month's calendar, a year's months - and what stood out beside it.
                if (wide) Row(horizontalArrangement = Arrangement.spacedBy(Ds.s3)) {
                    RecapWhen(r, Modifier.weight(0.56f))
                    RecapHighlights(r, coverFor, ::nameOf, gameOf, Modifier.weight(0.44f))
                } else { RecapWhen(r, Modifier.fillMaxWidth()); RecapHighlights(r, coverFor, ::nameOf, gameOf, Modifier.fillMaxWidth()) }
                // Top games: a card each, two beside each other where there is room.
                if (r.topGames.isNotEmpty()) {
                    RecapHeading("Most played")
                    r.topGames.withIndex().chunked(if (wide) 2 else 1).forEach { line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(Ds.s3)) {
                            line.forEach { (i, g) -> RecapGameCard(i, g, r, coverFor(g.key), heroFor(g.key), nameOf(g.key), gameOf(g.key), Modifier.weight(1f)) }
                            if (wide && line.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                if (r.topPlatforms.isNotEmpty()) RecapConsoles(r) { names.console(it) }
                // Achievements: unlocks, per game count + %, completion changes, milestones.
                ach?.takeIf { !it.isEmpty }?.let { a -> RecapAchievementsSection(a, coverFor, gameOf) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(RECAP_KEYS, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, modifier = Modifier.weight(1f))
                    RecapPill("X  Remove apps", selected = false) { pickApps = true }
                }
                }
            }
            }
        }
        }
    }

    if (pickApps) {
        RecapAppsDialog(current, byKey, ::nameOf, onChanged = { hiddenVersion++ }, onDismiss = {
            pickApps = false
            scope.launch { kotlinx.coroutines.delay(80); runCatching { focus.requestFocus() } }
        })
    }
}

/**
 * X in a recap: the apps with play in it (only apps — a recorded browser or video player that isn't
 * a game; games always count), each one switched in or out of every recap.
 */
@Composable
internal fun RecapAppsDialog(
    period: YearRecap.Period,
    byKey: Map<String, Game>,
    nameOf: (String?) -> String,
    onChanged: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val keys by produceKeyed<List<YearRecap.GameTime>?>(null, period, period) {
        value = withContext(Dispatchers.IO) { YearRecap.keysIn(context, period) }
    }
    var hidden by remember { mutableStateOf(YearRecap.hiddenKeys(context)) }
    ShelfDialog(icon = androidx.compose.material.icons.Icons.Filled.Apps, title = "Remove apps from recaps",
        subtitle = "Apps that were recorded but aren't games. Games always count.", onDismiss = onDismiss, widthFraction = 0.7f) {
        val k = keys
        // Apps: an app entry in the library, or a package name that isn't in the library at all.
        val apps = k?.filter { g -> byKey[g.key]?.sourceType == com.shelf.launcher.data.SourceType.APP || (byKey[g.key] == null && !g.key.contains('/') && g.key.contains('.') && !g.key.startsWith("steam:")) }
        when {
            apps == null -> MutedNote("Loading…")
            apps.isEmpty() -> EmptyState("No apps were played in this stretch — only games, and those always count.", icon = androidx.compose.material.icons.Icons.Filled.Apps)
            else -> apps.forEach { g ->
                val off = g.key in hidden
                MenuRow(
                    if (off) androidx.compose.material.icons.Icons.Filled.VisibilityOff else androidx.compose.material.icons.Icons.Filled.Visibility,
                    nameOf(g.key),
                    (if (off) "Left out of recaps" else "Counted") + " · " + PlaytimeStore.format(g.ms)
                ) {
                    YearRecap.setHidden(context, g.key, !off)
                    hidden = YearRecap.hiddenKeys(context)
                    onChanged()
                }
            }
        }
    }
}

/** 856: from here on the recap stands in two columns. */
private val RECAP_WIDE = 560.dp

/** From here on (at the normal text size) its title fits between Week / Month / Year and the two arrows. */
private val RECAP_TITLE = 620.dp
private const val RECAP_KEYS = "◀ ▶ earlier / later · L2 R2 week, month, year · B closes"

/** "week", "month", "year" - for a sentence. */
private fun recapNoun(p: YearRecap.Period) = p.kind.label.lowercase()

/** 856: a stretch with no play: said in the middle, with what to press for another one. */
@Composable
private fun RecapNothing(p: YearRecap.Period, lit: Boolean, onEarlier: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(64.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Filled.SportsEsports, null, tint = ShelfTheme.accent, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(Ds.s3))
        Text(if (p.offset < 0) "Nothing played that ${recapNoun(p)}" else "Nothing played this ${recapNoun(p)} yet", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(RECAP_KEYS, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        // (921: on the first days of a week, month or year the page is always empty - the last one is one press away.)
        Spacer(Modifier.height(14.dp))
        RecapPill("◀  " + if (p.offset < 0) "The ${recapNoun(p)} before" else "Last ${recapNoun(p)}", selected = true, focused = lit, onClick = onEarlier)
    }
}

/**
 * 856: how a stretch compares with the one before ([YearRecap.before] - as far as this one has come): the sentence, and whether it is
 * more (true), less (false) or about the same (null). Pure.
 */
internal fun recapCompare(ms: Long, before: Long, noun: String, running: Boolean, format: (Long) -> String): Pair<String, Boolean?> {
    val than = if (running) "at this point last $noun" else "the $noun before"
    val diff = ms - before
    return when {
        kotlin.math.abs(diff) < maxOf(5 * 60_000L, before / 20) -> "About as much as $than" to null
        diff > 0 -> "${format(diff)} more than $than" to true
        else -> "${format(-diff)} less than $than" to false
    }
}

/** The big number, the days, and the comparison. */
@Composable
private fun RecapTotal(r: YearRecap.Recap) {
    Column {
        FullText(PlaytimeStore.format(r.totalMs), color = ShelfTheme.accent, fontSize = 46.sp, fontWeight = FontWeight.Black, reserve = false)
        FullText("played over ${r.days} day${if (r.days == 1) "" else "s"}", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, reserve = false)
        val b = r.beforeMs ?: return@Column
        val (text, more) = recapCompare(r.totalMs, b, recapNoun(r.period), running = r.period.offset == 0) { PlaytimeStore.format(it) }
        Spacer(Modifier.height(Ds.s2))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.1f)).padding(horizontal = 10.dp, vertical = 5.dp)) {
            androidx.compose.material3.Icon(
                when (more) { true -> androidx.compose.material.icons.Icons.Filled.TrendingUp; false -> androidx.compose.material.icons.Icons.Filled.TrendingDown; else -> androidx.compose.material.icons.Icons.Filled.TrendingFlat },
                null, tint = ShelfTheme.accent, modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            FullText(text, color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
        }
    }
}

@Composable
private fun RecapTiles(r: YearRecap.Recap, twoRows: Boolean) {
    val tiles = listOf("Games" to "${r.gamesPlayed}", "Sessions" to "${r.sessions}", "Best streak" to "${r.longestStreakDays} day${if (r.longestStreakDays == 1) "" else "s"}", "Finished" to "${r.finished}")
    Column(verticalArrangement = Arrangement.spacedBy(Ds.s2)) {
        tiles.chunked(if (twoRows) 2 else 4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Ds.s2)) { row.forEach { (l, v) -> RecapTile(l, v, Modifier.weight(1f)) } }
        }
    }
}

/** The card every part of the recap stands on. */
private fun Modifier.recapCard() = clip(RoundedCornerShape(Ds.rMedium)).background(Color(0xFF0B0C12).copy(alpha = 0.55f))
    .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(Ds.rMedium)).padding(Ds.s3)

/** 856: when it was played: bars for a week or a year, a calendar for a month (31 thin bars said little). They grow in once. */
@Composable
private fun RecapWhen(r: YearRecap.Recap, modifier: Modifier) {
    val lite = LocalLiteEffects.current
    val grow = remember(r.period.id) { Animatable(if (lite) 1f else 0f) }
    LaunchedEffect(r.period.id) { grow.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
    Column(modifier.recapCard(), verticalArrangement = Arrangement.spacedBy(Ds.s2)) {
        FullText(when (r.period.kind) { YearRecap.Kind.YEAR -> "Month by month"; else -> "Day by day" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, reserve = false)
        val max = (r.buckets.maxOrNull() ?: 1L).coerceAtLeast(1L)
        if (r.period.kind == YearRecap.Kind.MONTH) RecapCalendar(r, max, grow)
        else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (r.buckets.size > 7) 4.dp else 8.dp), verticalAlignment = Alignment.Bottom) {
            r.buckets.forEachIndexed { i, ms ->
                val top = i == r.busiest
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    // (The time over the bar: every one in a week; over a year's twelve only the busiest has the room.)
                    Box(Modifier.height(with(androidx.compose.ui.platform.LocalDensity.current) { 14.sp.toDp() })) { FullText(if (ms > 0 && (top || r.buckets.size <= 7)) recapShort(ms) else "", color = Color.White.copy(alpha = if (top) 1f else 0.75f), fontSize = 10.sp,
                        fontWeight = if (top) FontWeight.Bold else FontWeight.Medium, reserve = false) }
                    Spacer(Modifier.height(3.dp))
                    Box(Modifier.fillMaxWidth().height(128.dp), contentAlignment = Alignment.BottomCenter) {
                        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = 0.05f)))
                        if (ms > 0) Box(
                            Modifier.fillMaxWidth().fillMaxHeight((ms.toFloat() / max).coerceAtLeast(0.04f))
                                .graphicsLayer { scaleY = grow.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f) }
                                .clip(RoundedCornerShape(5.dp)).background(ShelfTheme.accent.copy(alpha = if (top) 1f else 0.5f))
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    FullText(r.bucketLabels.getOrElse(i) { "" }, color = Color.White.copy(alpha = if (top) 1f else 0.7f), fontSize = 11.sp, reserve = false)
                }
            }
        }
    }
}

/** 856: a bar's time in the few letters over it: "45m", "2.5h", "31h". Pure. */
internal fun recapShort(ms: Long): String {
    val min = ms / 60_000L
    return when { min < 1 -> "<1m"; min < 60 -> "${min}m"; min < 600 -> Math.round(ms / 360_000.0).let { "${it / 10}" + (if (it % 10 == 0L) "" else ".${it % 10}") + "h" }; else -> "${min / 60}h" }
}

/** 856: how many empty places stand before the 1st in a calendar whose weeks start on Monday. Pure. */
internal fun recapLead(from: Long): Int =
    (java.util.Calendar.getInstance().apply { timeInMillis = from }.get(java.util.Calendar.DAY_OF_WEEK) - java.util.Calendar.MONDAY + 7) % 7

/** A month as its calendar: each day the stronger the more was played, the busiest ringed. */
@Composable
private fun RecapCalendar(r: YearRecap.Recap, max: Long, grow: Animatable<Float, *>) {
    val lead = remember(r.period.from) { recapLead(r.period.from) }
    val names = remember { (0..6).map { d -> java.text.SimpleDateFormat("EE", java.util.Locale.getDefault()).format(java.util.Calendar.getInstance().apply { clear(); set(2024, 0, 1 + d) }.time).take(2) } }
    val today = if (r.period.offset == 0) java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH) else Int.MAX_VALUE
    val accent = ShelfTheme.accent
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            names.forEach { FullText(it, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, reserve = false, modifier = Modifier.weight(1f)) }
        }
        (0 until lead + r.buckets.size).chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                (0 until 7).forEach { col ->
                    val day = week.getOrNull(col)?.minus(lead)?.takeIf { it >= 0 }
                    if (day == null) Spacer(Modifier.weight(1f)) else {
                        val k = r.buckets[day].toFloat() / max
                        val strong = if (k > 0f) 0.24f + 0.76f * k else 0f
                        Box(
                            Modifier.weight(1f).height(26.dp).clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = if (day < today) 0.06f else 0.02f))
                                .drawBehind { drawRect(accent.copy(alpha = strong * grow.value)) }
                                .then(if (day == r.busiest && k > 0f) Modifier.border(1.5.dp, Color.White, RoundedCornerShape(5.dp)) else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${day + 1}", fontSize = 11.sp, fontWeight = if (k > 0f) FontWeight.Bold else FontWeight.Normal, maxLines = 1,
                                color = if (strong * accent.luminance() > 0.26f) Color(0xFF101114) else Color.White.copy(alpha = if (k > 0f) 1f else if (day < today) 0.6f else 0.3f))
                        }
                    }
                }
            }
        }
    }
}

/** 856: what stood out, each with its game's cover: the longest session, the first game, the busiest day. */
@Composable
private fun RecapHighlights(r: YearRecap.Recap, coverFor: (String) -> String?, nameOf: (String?) -> String, gameOf: (String?) -> Game?, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Ds.s2)) {
        RecapHighlight("Longest session", nameOf(r.longestSessionKey), PlaytimeStore.format(r.longestSessionMs), r.longestSessionKey?.let(coverFor), gameOf(r.longestSessionKey), null)
        RecapHighlight("First game of the ${recapNoun(r.period)}", nameOf(r.firstKey), null, r.firstKey?.let(coverFor), gameOf(r.firstKey), null)
        RecapHighlight(if (r.period.kind == YearRecap.Kind.YEAR) "Busiest month" else "Busiest day", r.busiestLabel.replaceFirstChar { it.uppercase() },
            PlaytimeStore.format(r.buckets.getOrElse(r.busiest) { 0L }), null, null, androidx.compose.material.icons.Icons.Filled.LocalFireDepartment)
    }
}

@Composable
private fun RecapHighlight(label: String, value: String, extra: String?, cover: String?, game: Game?, icon: androidx.compose.ui.graphics.vector.ImageVector?) {
    Row(Modifier.fillMaxWidth().recapCard(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 34.dp, height = 44.dp).clip(RoundedCornerShape(Ds.rSmall)).background(ShelfTheme.accent.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
            if (icon != null) androidx.compose.material3.Icon(icon, null, tint = ShelfTheme.accent, modifier = Modifier.size(20.dp))
            else if (cover != null) AsyncImage(cover, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else RecapNoArt(game)
        }
        Spacer(Modifier.width(Ds.s3))
        Column(Modifier.weight(1f)) {
            FullText(label, color = Color.White.copy(alpha = 0.68f), fontSize = 11.sp, maxLines = 2, reserve = false)
            FullText(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
        }
        if (extra != null) { Spacer(Modifier.width(Ds.s2)); Text(extra, color = ShelfTheme.accent, fontSize = 14.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false) }
    }
}

/** 856: one of the most played: its cover over its own picture, the time, and how much of the whole it was. */
@Composable
private fun RecapGameCard(i: Int, g: YearRecap.GameTime, r: YearRecap.Recap, cover: String?, hero: String?, name: String, game: Game?, modifier: Modifier) {
    Box(modifier.height(76.dp).clip(RoundedCornerShape(Ds.rMedium)).background(Color(0xFF0B0C12).copy(alpha = 0.62f))) {
        if (hero != null) {
            AsyncImage(hero, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.42f })
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xE60B0C12), Color(0x990B0C12)))))
        }
        Box(Modifier.fillMaxSize().border(1.dp, if (i == 0) ShelfTheme.accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.09f), RoundedCornerShape(Ds.rMedium)))
        Row(Modifier.fillMaxSize().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.fillMaxHeight().width(44.dp).clip(RoundedCornerShape(Ds.rSmall)).background(ShelfTheme.accent.copy(alpha = 0.25f))) {
                if (cover != null) AsyncImage(cover, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) else RecapNoArt(game)
            }
            Spacer(Modifier.width(Ds.s3))
            Column(Modifier.weight(1f)) {
                FullText("${i + 1}. $name", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
                Spacer(Modifier.height(5.dp))
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.14f))) {
                    Box(Modifier.fillMaxWidth((g.ms.toFloat() / r.totalMs).coerceIn(0.02f, 1f)).fillMaxHeight().background(ShelfTheme.accent))
                }
            }
            Spacer(Modifier.width(Ds.s3))
            Column(horizontalAlignment = Alignment.End) {
                Text(PlaytimeStore.format(g.ms), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1, softWrap = false)
                Text("${g.sessions} session${if (g.sessions == 1) "" else "s"}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

/** 856: the consoles as one bar of the whole time, each named under it with its time and share. */
@Composable
private fun RecapConsoles(r: YearRecap.Recap, label: (String) -> String) {
    val rest = (r.totalMs - r.topPlatforms.sumOf { it.second }).coerceAtLeast(0L)
    val parts = r.topPlatforms.map { label(it.first) to it.second } + (if (rest * 100 >= r.totalMs) listOf("Others" to rest) else emptyList())
    // (One colour, stronger to fainter in the order of the time; the names stand under it in the same order.)
    val accent = ShelfTheme.accent
    fun shade(i: Int) = if (i >= r.topPlatforms.size) Color.White.copy(alpha = 0.25f) else accent.copy(alpha = listOf(1f, 0.68f, 0.46f, 0.3f)[i.coerceIn(0, 3)])
    Column(Modifier.fillMaxWidth().recapCard(), verticalArrangement = Arrangement.spacedBy(Ds.s3)) {
        FullText("Consoles", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, reserve = false)
        Row(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(50)), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            parts.forEachIndexed { i, (_, ms) -> Box(Modifier.weight((ms.toFloat() / r.totalMs).coerceAtLeast(0.012f)).fillMaxHeight().background(shade(i))) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Ds.s3)) {
            parts.forEachIndexed { i, (name, ms) ->
                Row(Modifier.weight(1f)) {
                    Box(Modifier.padding(top = 4.dp).size(9.dp).clip(androidx.compose.foundation.shape.CircleShape).background(shade(i)))
                    Spacer(Modifier.width(6.dp))
                    Column {
                        FullText(name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, reserve = false)
                        FullText("${PlaytimeStore.format(ms)} · ${recapShare(ms, r.totalMs)}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, maxLines = 2, reserve = false)
                    }
                }
            }
        }
    }
}

/** "38 %", and "<1 %" rather than nothing. Pure. */
internal fun recapShare(ms: Long, total: Long): String = (ms * 100.0 / total.coerceAtLeast(1L)).let { if (it < 1.0) "<1 %" else "${Math.round(it)} %" }

/** 1st in the middle (tallest), 2nd on the left, 3rd on the right. The blocks rise, then the covers drop in and bounce, 3rd first. */
@Composable
private fun RecapPodium(top: List<YearRecap.GameTime>, coverFor: (String) -> String?, nameOf: (String?) -> String, gameOf: (String?) -> Game?) {
    val context = LocalContext.current
    val sounds = LocalUiSounds.current
    // Slot order on screen: 2nd, 1st, 3rd.
    val slots = listOf(1, 0, 2).filter { it < top.size }
    val rise = remember { Animatable(0f) }
    val drops = remember { List(3) { Animatable(0f) } }
    LaunchedEffect(Unit) {
        RetroFx.warm(context)
        rise.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        for (place in (top.size - 1) downTo 0) {
            launch {
                drops[place].animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 260f))
            }
            kotlinx.coroutines.delay(170)
            RetroFx.play(context, sounds, RetroSound.LAND, pitch = 1f + (2 - place) * 0.08f)
            kotlinx.coroutines.delay(if (place == 1) 260 else 200)
        }
        RetroFx.play(context, sounds, RetroSound.LOCK)
    }
    val medal = listOf(Color(0xFFF5C542), Color(0xFFCBD3DC), Color(0xFFD08A4E))
    // (843: where there is room the steps are wider, so a long name stands in two or three lines instead of sliding past.)
    androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
    val share = maxWidth / slots.size.coerceAtLeast(1)
    // (856: in a narrow half all three get smaller together - the third had what the first two left it.)
    val k = (maxWidth / 344.dp).coerceIn(0.6f, 1f)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
        slots.forEach { place ->
            val g = top[place]
            val coverW = when (place) { 0 -> 92.dp; 1 -> 76.dp; else -> 70.dp } * k
            val blockH = when (place) { 0 -> 74.dp; 1 -> 52.dp; else -> 38.dp }
            val drop = drops[place].value
            Column(
                Modifier.width(minOf(coverW + 90.dp, share).coerceAtLeast(coverW + 34.dp * k)).padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .graphicsLayer {
                            // (837, D658: it bounces up off its name - the spring ran past its end, so the cover fell through the name.)
                            val d = drops[place].value
                            // (880, Flip 2: from less high up, and seen only near its place: it fell across the week's date.)
                            translationY = -kotlin.math.abs(1f - d) * 60.dp.toPx()
                            alpha = ((d - 0.4f) * 3f).coerceIn(0f, 1f)
                            val squash = 1f + (1f - kotlin.math.abs(1f - d) * 12f).coerceAtLeast(0f) * (kotlin.math.abs(drops[place].velocity) / 8f).coerceAtMost(1f) * 0.08f
                            scaleY = 1f / squash; scaleX = squash
                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)
                        }
                        .size(width = coverW, height = coverW * 1.35f)
                        .clip(RoundedCornerShape(Ds.rSmall))
                        .border(2.dp, medal[place].copy(alpha = if (place == 0) 0.9f else 0.6f), RoundedCornerShape(Ds.rSmall))
                ) {
                    val cover = coverFor(g.key)
                    if (cover != null) AsyncImage(cover, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    else Box(Modifier.fillMaxSize().background(ShelfTheme.accent.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                        val game = gameOf(g.key)
                        if (game != null && ArtFallback.automatic()) RecapNoArt(game)
                        else Text(nameOf(g.key).take(2), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(4.dp))
                FullText(nameOf(g.key), color = Color.White.copy(alpha = 0.9f * drop.coerceIn(0f, 1f)), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 3, reserve = false, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                FullText(PlaytimeStore.format(g.ms), color = Color.White.copy(alpha = 0.6f * drop.coerceIn(0f, 1f)), fontSize = 10.sp, reserve = false)
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(blockH * rise.value)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(Brush.verticalGradient(listOf(medal[place].copy(alpha = 0.85f), medal[place].copy(alpha = 0.35f)))),
                    contentAlignment = Alignment.Center
                ) {
                    if (rise.value > 0.6f) Text("${place + 1}", color = Color(0xFF15161C), fontSize = if (place == 0) 26.sp else 20.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
    }
}

@Composable
private fun RecapPill(label: String, selected: Boolean, enabled: Boolean = true, focused: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier
            .then(if (focused) Modifier.graphicsLayer { scaleX = 1.08f; scaleY = 1.08f } else Modifier)
            .clip(RoundedCornerShape(50))
            .background(if (selected) ShelfTheme.accent else Color.White.copy(alpha = if (enabled) 0.1f else 0.04f))
            .then(if (focused) Modifier.border(2.dp, Color.White, RoundedCornerShape(50)) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(label, color = if (selected) Color(0xFF101114) else Color.White.copy(alpha = if (enabled) 0.85f else 0.3f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RecapHeading(text: String) {
    Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun RecapTile(label: String, value: String, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(Ds.rMedium))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(Ds.rMedium))
            .padding(horizontal = Ds.s3, vertical = Ds.s2)
    ) {
        FullText(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, maxLines = 2, reserve = false)
        Row(verticalAlignment = Alignment.CenterVertically) { StatMark(label); FullText(label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, maxLines = 2, reserve = false) }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Row {
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, modifier = Modifier.width(170.dp))
        FullText(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, reserve = false)
    }
}

private fun Color.compositeOverBlack(): Color = Color(red * alpha, green * alpha, blue * alpha, 1f)

/** The recap's achievements: the total, the newest badges, each game's count + %, completion changes and milestones. */
@Composable
private fun RecapAchievementsSection(a: com.shelf.launcher.data.RecapAchievements.Result, coverFor: (String) -> String?, gameOf: (String?) -> Game?) {
    RecapHeading("Achievements")
    Row(verticalAlignment = Alignment.Bottom) {
        Text("${a.count}", color = Color(0xFFFFC94D), fontSize = 34.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(Ds.s2))
        Text(
            "unlocked" + if (a.points > 0) " · ${a.points} points" else "",
            color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, modifier = Modifier.padding(bottom = 6.dp)
        )
    }
    if (a.badges.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            a.badges.take(12).forEach { b ->
                AsyncImage(model = b, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(6.dp)))
            }
        }
    }
    a.games.take(6).forEach { g ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            val pic = g.key?.let(coverFor) ?: g.icon
            if (pic != null) AsyncImage(model = pic, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(width = 30.dp, height = 40.dp).clip(RoundedCornerShape(Ds.rSmall)))
            else Box(Modifier.size(width = 30.dp, height = 40.dp).clip(RoundedCornerShape(Ds.rSmall)).background(ShelfTheme.accent.copy(alpha = 0.25f))) { RecapNoArt(gameOf(g.key)) }
            Spacer(Modifier.width(Ds.s3))
            FullText(gameDisplayName(g.name), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2,
                reserve = false, modifier = Modifier.weight(1f))
            Text("+${g.count}", color = Color(0xFFFFC94D), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            if (g.total > 0) {
                Spacer(Modifier.width(Ds.s3))
                Text(com.shelf.launcher.data.achievementProgress(g.unlocked, g.total), color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
            }
        }
    }
    if (a.changes.isNotEmpty()) {
        RecapHeading("Completion")
        a.changes.take(5).forEach { c ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                FullText(gameDisplayName(c.name), color = Color.White, fontSize = 13.sp, maxLines = 2, reserve = false, modifier = Modifier.weight(1f))
                Text("${c.before}% → ${c.after}%", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(Ds.s2))
                Box(Modifier.width(90.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.1f))) {
                    Box(Modifier.fillMaxWidth(c.after / 100f).fillMaxHeight().background(Color(0xFFFFC94D)))
                    Box(Modifier.fillMaxWidth(c.before / 100f).fillMaxHeight().background(ShelfTheme.accent))
                }
            }
        }
    }
    if (a.milestones.isNotEmpty()) {
        RecapHeading("Milestones")
        a.milestones.forEach { (game, text) -> Fact(text, gameDisplayName(game)) }
    }
}

/**
 * Behind the recap: its badges tiled into a wall that drifts very slowly (dimmed so the numbers read),
 * or — no badges — the heroes of its top games crossfading every few seconds. One layer moves; it stops
 * with the dialog.
 */
@Composable
private fun RecapBackdrop(badges: List<String>, heroes: List<String>) {
    val liteStill = LocalLiteEffects.current
    if (badges.isNotEmpty()) {
        val drift = if (liteStill) null else androidx.compose.animation.core.rememberInfiniteTransition(label = "recapWall").animateFloat(
            0f, 1f, androidx.compose.animation.core.infiniteRepeatable(tween(60_000, easing = androidx.compose.animation.core.LinearEasing)), label = "recapDrift"
        )
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(Ds.rXLarge))) {
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = drift?.value ?: 0f
                        translationX = -p * 72.dp.toPx()
                        translationY = -p * 36.dp.toPx()
                        rotationZ = -8f
                        scaleX = 1.35f; scaleY = 1.35f
                        alpha = 0.16f
                    },
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                repeat(10) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(start = if (row % 2 == 0) 0.dp else 36.dp)) {
                        repeat(18) { col ->
                            AsyncImage(model = badges[(row * 7 + col) % badges.size], contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.size(62.dp).clip(RoundedCornerShape(8.dp)))
                        }
                    }
                }
            }
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x99000000), Color(0x33000000), Color(0xCC000000)))))
        }
    } else if (heroes.isNotEmpty()) {
        var i by androidx.compose.runtime.remember(heroes) { mutableStateOf(0) }
        LaunchedEffect(heroes, liteStill) {
            if (liteStill || heroes.size < 2) return@LaunchedEffect
            while (true) { kotlinx.coroutines.delay(7000); i = (i + 1) % heroes.size }
        }
        androidx.compose.animation.Crossfade(targetState = heroes[i % heroes.size], animationSpec = tween(1600), label = "recapHero",
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(Ds.rXLarge))) { url ->
            AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.22f })
        }
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(Ds.rXLarge)).background(Brush.verticalGradient(listOf(Color(0x66000000), Color(0xCC000000)))))
    }
}

/** 829: a recap game with no cover: an app's icon, else its console (NoArtCover.kt); a game no longer known: nothing (the accent square). */
@Composable
private fun RecapNoArt(g: Game?) {
    if (g == null) return
    if (g.sourceType == com.shelf.launcher.data.SourceType.APP) AppIconArt(g.packageName, wide = false, modifier = Modifier.fillMaxSize()) else NoArtThumb(g)
}
