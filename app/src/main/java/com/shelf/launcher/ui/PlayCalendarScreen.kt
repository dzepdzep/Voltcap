package com.shelf.launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlayCalendar
import com.shelf.launcher.data.PlaytimeStore
import com.shelf.launcher.data.RecapAchievements
import com.shelf.launcher.data.SourceType
import com.shelf.launcher.ui.theme.Ds
import com.shelf.launcher.ui.theme.ShelfTheme
import com.shelf.launcher.ui.theme.inkOnFill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.shelf.launcher.ui.ScaledDialog as Dialog

/** Opens the play calendar from a page that isn't the home screen's own (Settings, the QA hook). */
internal object CalendarDoor { var ask by mutableStateOf(false) }

/** The streak's flame, from its tip to its foot. */
private val FLAME = listOf(Color(0xFFFFC24B), Color(0xFFFF6A2B))

/** From here on the chosen day stands beside the month. */
private val CALENDAR_WIDE = 560.dp

/** How many of a day's badges show before the rest is a number. */
internal fun badgesShown(count: Int, room: Int): Int = if (count <= room) count else (room - 1).coerceAtLeast(1)

/**
 * 930 (the owner's wish): a month, every day you played marked with the game you played most, the flame for your days in a row, and beside it
 * what was played on the chosen day, for how long, and the achievements earned. D-pad: a day; L1 / R1 (and L2 / R2) the month before / after;
 * A goes into the day's games and opens one; Y back to today. Touch: tap a day, swipe the month.
 */
@Composable
internal fun PlayCalendarScreen(
    games: List<Game>,
    coverFor: (String) -> String?,
    onNeedForeignCovers: (List<Game>) -> Unit = {},
    onOpenGame: (Game) -> Unit = {},
    onDismiss: () -> Unit,
    /** Tests: a book made by hand. */
    given: PlayCalendar.Book? = null,
    unlocksGiven: Map<Long, List<PlayCalendar.Unlock>>? = null
) {
    val context = LocalContext.current
    val sounds = LocalUiSounds.current
    val byKey = remember(games) { games.associateBy { it.stableKey } }
    val book by produceState(given) { if (given == null) value = withContext(Dispatchers.IO) { runCatching { PlayCalendar.load(context) }.getOrNull() ?: PlayCalendar.book(emptyList(), System.currentTimeMillis()) } }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        ImmersiveDialogWindow()
        com.shelf.launcher.ui.theme.ProvideDarkGround {
            val accent = ShelfTheme.accent
            Box(
                Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.92f).clip(RoundedCornerShape(Ds.rXLarge))
                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.30f).compositeOver(Color(0xFF0B0C12)), Color(0xFF0B0C12), ShelfTheme.colors.secondary.copy(alpha = 0.16f).compositeOver(Color(0xFF0B0C12)))))
            ) {
                book?.let { b -> CalendarPage(b, byKey, coverFor, onNeedForeignCovers, onOpenGame, onDismiss, unlocksGiven) { sounds?.play(UiSound.MOVE) } }
            }
        }
    }
}

@Composable
private fun CalendarPage(
    book: PlayCalendar.Book, byKey: Map<String, Game>, coverFor: (String) -> String?, onNeedForeignCovers: (List<Game>) -> Unit,
    onOpenGame: (Game) -> Unit, onDismiss: () -> Unit, unlocksGiven: Map<Long, List<PlayCalendar.Unlock>>?, tick: () -> Unit
) {
    val context = LocalContext.current
    val P = PlayCalendar
    var day by remember { mutableLongStateOf(book.today) }
    /** The day's game the D-pad is on; -1 = on the month. */
    var row by remember { mutableIntStateOf(-1) }
    val month = P.monthOf(day)
    // Back to the month the first play is in, never past today.
    val first = P.monthOf(book.since ?: book.today)
    val hostView = androidx.compose.ui.platform.LocalView.current
    var lit by remember { mutableStateOf(openedByPad(hostView)) }
    // qa-ok: STALE-PRODUCE (every achievement here is under its own day: the month before can't stand in this one)
    val unlocks by produceState(unlocksGiven.orEmpty(), month) {
        if (unlocksGiven == null) value = runCatching { RecapAchievements.byDay(context, P.startOf(month), P.startOf(P.monthFrom(month, 1)) - 1) }.getOrDefault(emptyMap())
    }
    val apps = remember { HashMap<String, Game?>() } // (936: an app has its own name and icon; it was looked up as a game called like its package)
    fun gameOf(key: String): Game = byKey[key] ?: book.others[key]?.let { Game(it.name.ifBlank { key.substringAfterLast('/') }, it.platform, 0, SourceType.ROM, romPath = key) } ?: apps.getOrPut(key) { com.shelf.launcher.data.playedApp(context, key) } ?: com.shelf.launcher.data.goneGame(key)
    val page = (0L until 42L).map { P.pageStart(month, Calendar.getInstance().firstDayOfWeek) + it }
    val plays = book.days[day]?.games.orEmpty()
    val unknown = page.flatMap { book.days[it]?.games.orEmpty() }.map { it.key }.distinct().filter { it !in byKey }
    LaunchedEffect(unknown) { unknown.map { gameOf(it) }.filter { it.sourceType != SourceType.APP }.let { if (it.isNotEmpty()) onNeedForeignCovers(it) } }

    fun go(to: Long) {
        val d = to.coerceIn(minOf(first, book.today), book.today)
        if (d != day) { day = d; row = -1; tick() }
    }
    fun turn(n: Int) { val to = P.sameDay(day, n); if (n > 0 || P.monthOf(to) >= first) go(to) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(60); runCatching { focus.requestFocus() } }
    val keys = Modifier.focusRequester(focus).focusable().onKeyEvent { e ->
        if (e.type != KeyEventType.KeyDown) return@onKeyEvent false
        lit = true; KeyInput.lastWasKey = true
        when (e.key) {
            Key.DirectionLeft -> { if (row >= 0) { row = -1; tick() } else go(day - 1); true }
            Key.DirectionRight -> { if (row < 0) go(day + 1); true }
            Key.DirectionUp -> { if (row >= 0) { row--; tick() } else go(day - 7); true }
            Key.DirectionDown -> {
                if (row >= 0) { if (row < plays.lastIndex) { row++; tick() } }
                else if (day + 7 <= book.today) go(day + 7)
                else if (plays.isNotEmpty()) { row = 0; tick() } // (the last week: on into the day's games)
                true
            }
            Key.ButtonA, Key.Enter, Key.NumPadEnter, Key.DirectionCenter -> {
                if (e.nativeKeyEvent.repeatCount == 0) { if (row < 0) { if (plays.isNotEmpty()) { row = 0; tick() } } else plays.getOrNull(row)?.let { g -> byKey[g.key]?.let(onOpenGame) } }
                true
            }
            Key.ButtonL1, Key.ButtonL2, Key.PageUp -> { turn(-1); true }
            Key.ButtonR1, Key.ButtonR2, Key.PageDown -> { turn(1); true }
            Key.ButtonY -> { go(book.today); true }
            Key.ButtonB, Key.Back, Key.Escape -> { if (row >= 0) { row = -1; tick() } else onDismiss(); true }
            else -> false
        }
    }
    BoxWithConstraints(keys.fillMaxSize().padding(Ds.s4)) {
        val scale = LocalDensity.current.fontScale
        val wide = maxWidth >= CALENDAR_WIDE
        val roomy = maxWidth / scale >= 640.dp
        val head: @Composable () -> Unit = { CalendarHead(book, month, first, roomy, wide, onDismiss) { lit = false; turn(it) } }
        val grid: @Composable (Modifier) -> Unit = { m ->
            MonthGrid(book, page, month, day, lit && row < 0, unlocks, coverFor, ::gameOf, { lit = false; go(it) }, { lit = false; turn(it) }, m)
        }
        val shown: @Composable (Modifier) -> Unit = { m -> DayPanel(book, day, unlocks[day].orEmpty(), if (lit) row else -1, coverFor, ::gameOf, byKey, { lit = false; onOpenGame(it) }, m, scrolls = wide) }
        val foot: @Composable () -> Unit = { MonthSums(book, month, unlocks) }
        if (wide) Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(Ds.s3)) {
            head()
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Ds.s4)) { grid(Modifier.weight(0.58f).fillMaxHeight()); shown(Modifier.weight(0.42f).fillMaxHeight()) }
            foot()
        } else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Ds.s3)) {
            head(); grid(Modifier.fillMaxWidth().height((288 * scale.coerceIn(1f, 1.2f)).dp)); foot(); shown(Modifier.fillMaxWidth())
        }
    }
}

/** The page's name, the month between its two arrows, and the flame. */
@Composable
private fun CalendarHead(book: PlayCalendar.Book, month: Long, first: Long, roomy: Boolean, /** One line, its name left out. */ tight: Boolean, onDismiss: () -> Unit, turn: (Int) -> Unit) {
    val title: @Composable (Modifier) -> Unit = { m -> Row(m, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.CalendarMonth, null, tint = ShelfTheme.accent, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(Ds.s2))
        FullText("Play calendar", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black, reserve = false)
    } }
    val months: @Composable (Modifier) -> Unit = { m -> Row(m, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Arrow("◀", "The month before", month > first) { turn(-1) }
        FullText(monthName(month), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, reserve = false, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 150.dp, max = 220.dp).padding(horizontal = Ds.s2))
        Arrow("▶", "The month after", month < PlayCalendar.monthOf(book.today)) { turn(1) }
    } }
    if (roomy) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        title(Modifier.weight(1f)); months(Modifier); Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { Flame(book) }
        Spacer(Modifier.width(Ds.s2)); CloseButton(onDismiss)
    } else if (tight) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.CalendarMonth, "Play calendar", tint = ShelfTheme.accent, modifier = Modifier.size(24.dp)); Spacer(Modifier.width(Ds.s2))
        months(Modifier); Spacer(Modifier.weight(1f)); Flame(book); Spacer(Modifier.width(Ds.s2)); CloseButton(onDismiss)
    } else Column(verticalArrangement = Arrangement.spacedBy(Ds.s2)) {
        Row(verticalAlignment = Alignment.CenterVertically) { title(Modifier.weight(1f)); CloseButton(onDismiss) }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(Ds.s2)) { months(Modifier); Flame(book) }
    }
}

@Composable
private fun Arrow(sign: String, says: String, on: Boolean, press: () -> Unit) = Box(
    Modifier.size(40.dp, 32.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = if (on) 0.10f else 0.04f)).clickable(enabled = on, onClick = press).semantics { contentDescription = says },
    contentAlignment = Alignment.Center
) { Text(sign, color = Color.White.copy(alpha = if (on) 0.9f else 0.25f), fontSize = 13.sp) }

/** What the flame says. Pure. */
internal fun streakWords(streak: Int, playedToday: Boolean, best: Int): Pair<String, String> = when {
    streak <= 0 -> "No streak yet" to (if (best > 1) "Best: $best days" else "Play two days in a row")
    else -> (if (streak == 1) "1 day" else "$streak days in a row") to (if (!playedToday) "Play today to keep it" else if (best > streak) "Best: $best days" else if (streak > 1) "Your best so far" else "Play tomorrow too")
}

@Composable
private fun Flame(book: PlayCalendar.Book) {
    val (big, small) = streakWords(book.streak, book.playedToday(), book.best)
    val on = book.streak > 0
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(if (on) Brush.horizontalGradient(FLAME.map { it.copy(alpha = 0.22f) }) else SolidColor(Color.White.copy(alpha = 0.06f)))
            .border(1.dp, if (on) FLAME[1].copy(alpha = 0.55f) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(start = 10.dp, end = 16.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.LocalFireDepartment, null, tint = if (on) (if (book.playedToday()) FLAME[1] else FLAME[0]) else Color.White.copy(alpha = 0.35f), modifier = Modifier.size(26.dp))
        Spacer(Modifier.width(Ds.s2))
        Column {
            Text(big, color = Color.White, fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold)
            Text(small, color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, lineHeight = 13.sp)
        }
    }
}

@Composable
private fun MonthGrid(
    book: PlayCalendar.Book, page: List<Long>, month: Long, day: Long, lit: Boolean, unlocks: Map<Long, List<PlayCalendar.Unlock>>,
    coverFor: (String) -> String?, gameOf: (String) -> Game, pick: (Long) -> Unit, turn: (Int) -> Unit, modifier: Modifier
) {
    val max = page.filter { PlayCalendar.monthOf(it) == month }.maxOfOrNull { book.days[it]?.ms ?: 0L }?.coerceAtLeast(1L) ?: 1L
    val names = remember(page.first()) { val f = utcFormat("EEE"); page.take(7).map { f.format(Date(it * 86_400_000L)).trimEnd('.') } }
    val turnNow by rememberUpdatedState(turn)
    Column(modifier.pointerInput(Unit) {
        var x = 0f
        detectHorizontalDragGestures(onDragStart = { x = 0f }, onDragEnd = { if (kotlin.math.abs(x) > 56.dp.toPx()) turnNow(if (x < 0) 1 else -1) }) { c, by -> c.consume(); x += by }
    }) {
        Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) { names.forEach { FullText(it, color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp, textAlign = TextAlign.Center, reserve = false, modifier = Modifier.weight(1f)) } }
        page.chunked(7).forEach { week ->
            Row(Modifier.weight(1f).fillMaxWidth()) { week.forEachIndexed { i, d ->
                DayCell(book, d, PlayCalendar.monthOf(d) == month, d == day, d == day && lit, max, unlocks[d].orEmpty().isNotEmpty(), coverFor, gameOf,
                    joinLeft = i > 0, joinRight = i < 6, { pick(d) }, Modifier.weight(1f).fillMaxHeight())
            } }
        }
    }
}

/** One day: its number, the stronger its colour the more was played, the day's main game in its corner, and the flame's line under days in a row. */
@Composable
private fun DayCell(
    book: PlayCalendar.Book, d: Long, inMonth: Boolean, chosen: Boolean, lit: Boolean, max: Long, trophy: Boolean, coverFor: (String) -> String?, gameOf: (String) -> Game,
    joinLeft: Boolean, joinRight: Boolean, press: () -> Unit, modifier: Modifier
) {
    val play = book.days[d]
    val future = d > book.today
    val known = book.since != null && d >= book.since && !future
    val ground = Color(0xFF15171F)
    val strong = if (play == null) 0f else 0.22f + 0.60f * (play.ms.toFloat() / max).coerceIn(0f, 1f)
    val fill = if (play != null) lerp(ground, ShelfTheme.accent, strong) else ground.copy(alpha = if (known) 0.9f else 0.45f)
    val ink = if (play != null) inkOnFill(fill, Color(0xFF101114)) else Color.White.copy(alpha = if (future) 0.28f else if (known) 0.72f else 0.45f)
    val shape = RoundedCornerShape(8.dp)
    val flame = play != null && ((d - 1) in book.days || (d + 1) in book.days)
    val says = dayName(d) + if (play != null) ", ${PlaytimeStore.format(play.ms)}" else if (known) ", nothing played" else ""
    BoxWithConstraints(
        modifier.graphicsLayer { alpha = if (inMonth) 1f else 0.32f }
            .drawBehind {
                // The flame's line: under every day of a run, joined to its neighbours.
                if (flame) {
                    val gap = 2.dp.toPx(); val h = 3.dp.toPx(); val y = size.height - h
                    val l = if (joinLeft && (d - 1) in book.days) -0.5f else gap + 6.dp.toPx(); val r = if (joinRight && (d + 1) in book.days) size.width + 0.5f else size.width - gap - 6.dp.toPx()
                    drawRoundRect(if (book.inStreak(d)) FLAME[1] else FLAME[0].copy(alpha = 0.55f), Offset(l, y), Size(r - l, h), androidx.compose.ui.geometry.CornerRadius(if (l > 0f || r < size.width) h / 2 else 0f))
                }
            }
            .padding(start = 2.dp, end = 2.dp, top = 1.dp, bottom = 5.dp)
            .clip(shape).background(fill)
            .then(if (chosen) Modifier.border(if (lit) 3.dp else 2.dp, Color.White, shape) else if (d == book.today) Modifier.border(1.5.dp, ShelfTheme.accent, shape) else Modifier)
            .clickable(enabled = !future, onClick = press).semantics { contentDescription = says }
    ) {
        val s = LocalDensity.current.fontScale
        val cover = play != null && inMonth && maxHeight >= 34.dp && maxWidth >= 46.dp * s.coerceAtLeast(1f)
        Text("${PlayCalendar.dateOf(d).third}", color = ink, fontSize = 12.sp, lineHeight = 13.sp, fontWeight = if (play != null || d == book.today) FontWeight.Black else FontWeight.Medium, modifier = Modifier.padding(start = 6.dp, top = 4.dp))
        if (play != null && maxHeight >= 38.dp * s && (!cover || maxWidth >= 58.dp * s)) Text(recapShort(play.ms), color = ink, fontSize = 10.sp, lineHeight = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 4.dp))
        val artW = maxWidth * (if (maxWidth >= 58.dp) 0.48f else 0.42f); val artH = minOf(maxHeight - 8.dp, 54.dp)
        if (cover) {
            val g = gameOf(play!!.games.first().key)
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)) { StatsCoverBox(g, coverFor(g.stableKey), minOf(artH * 0.74f, artW), artH) }
            if (trophy) Icon(Icons.Filled.EmojiEvents, null, tint = Color(0xFFFFC83D), modifier = Modifier.align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 2.dp).size(15.dp)
                .background(Color(0xE6101114), RoundedCornerShape(50)).padding(2.dp))
        }
    }
}

/** What was played on [day], most time first, and the achievements earned. */
@Composable
private fun DayPanel(
    book: PlayCalendar.Book, day: Long, unlocks: List<PlayCalendar.Unlock>, row: Int, coverFor: (String) -> String?, gameOf: (String) -> Game, library: Map<String, Game>,
    open: (Game) -> Unit, modifier: Modifier, scrolls: Boolean
) {
    val context = LocalContext.current
    val play = book.days[day]
    val scroll = remember(day) { androidx.compose.foundation.ScrollState(0) }
    Column(
        modifier.clip(RoundedCornerShape(Ds.rMedium)).background(Color(0xFF0B0C12).copy(alpha = 0.6f)).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(Ds.rMedium)).padding(Ds.s3)
    ) {
        FullText(remember(day) { dayShort(day) }, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, maxLines = 2, reserve = false)
        val ago = book.today - day
        Text(listOfNotNull(if (ago == 0L) "Today" else if (ago == 1L) "Yesterday" else null, play?.let { PlaytimeStore.format(it.ms) }).joinToString("  ·  ").ifEmpty { if (ago < 31) "$ago days ago" else "" }.ifEmpty { " " },
            color = if (play != null) ShelfTheme.accent else Color.White.copy(alpha = 0.7f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(Ds.s2))
        Column((if (scrolls) Modifier.weight(1f).verticalScroll(scroll) else Modifier).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (play == null) Column(Modifier.fillMaxWidth().padding(vertical = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val (sign, words) = emptyDayWords(book, day, monthDay(book.since))
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.07f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.SportsEsports, null, tint = ShelfTheme.accent.copy(alpha = 0.8f), modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.height(Ds.s2))
                Text(sign, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                if (words.isNotEmpty()) Text(words, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, start = 8.dp, end = 8.dp))
            }
            play?.games?.forEachIndexed { i, p ->
                val g = gameOf(p.key)
                GameRow(g, coverFor(p.key), p, android.text.format.DateFormat.getTimeFormat(context).format(Date(p.first)), i == row, library[p.key]?.let { { open(it) } })
            }
            if (unlocks.isNotEmpty()) DayBadges(unlocks)
        }
    }
}

/** An empty day's two lines: not played, or not known. Pure. */
internal fun emptyDayWords(book: PlayCalendar.Book, day: Long, since: String): Pair<String, String> = when {
    book.since == null -> "Nothing here yet" to "Play something and the day gets its mark."
    day == book.today -> "Nothing played yet today" to (if (book.streak > 1) "Play something and it is ${book.streak + 1} days in a row." else "")
    day >= book.since -> "Nothing played" to ""
    book.cut -> "Not known" to "Voltcap keeps the newest plays. What it still has begins on $since."
    else -> "Not known" to "Voltcap's notes begin on $since."
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GameRow(g: Game, cover: String?, p: PlayCalendar.GamePlay, from: String, lit: Boolean, open: (() -> Unit)?) {
    val shape = RoundedCornerShape(12.dp)
    val seen = remember { BringIntoViewRequester() }
    LaunchedEffect(lit) { if (lit) runCatching { seen.bringIntoView() } }
    Row(
        Modifier.fillMaxWidth().bringIntoViewRequester(seen).clip(shape).background(Color.White.copy(alpha = if (lit) 0.16f else 0.06f))
            .then(if (lit) Modifier.border(2.dp, Color.White, shape) else Modifier)
            .then(if (open != null) Modifier.clickable(onClick = open) else Modifier).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatsCoverBox(g, cover, 36.dp, 48.dp); Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            FullText(gameDisplayName(g.name), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
            Text(if (p.times == 1) "From $from" else "From $from · ${p.times} times", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
        }
        Spacer(Modifier.width(Ds.s2))
        Text(PlaytimeStore.format(p.ms), color = ShelfTheme.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DayBadges(unlocks: List<PlayCalendar.Unlock>) {
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.EmojiEvents, null, tint = Color(0xFFFFC83D), modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp))
            Text(if (unlocks.size == 1) "1 achievement" else "${unlocks.size} achievements", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val room = ((maxWidth + 6.dp) / 42.dp).toInt().coerceAtLeast(2); val n = badgesShown(unlocks.size, room)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                unlocks.take(n).forEach { u ->
                    val url = u.badge?.let { liveArt(it) }
                    Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x33FFC83D)).semantics { u.title?.let { contentDescription = it } }, contentAlignment = Alignment.Center) {
                        if (url == null) Icon(Icons.Filled.EmojiEvents, null, tint = Color(0xFFFFC83D), modifier = Modifier.size(20.dp))
                        else AsyncImage(model = url, contentDescription = null, modifier = Modifier.fillMaxSize(), onError = { StyleArtFailed.note(url) })
                    }
                }
                if (unlocks.size > n) Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) { FullText("+${unlocks.size - n}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, reserve = false) }
            }
        }
    }
}

/**
 * The calendar for a small card: read when it comes up, and again each time you come back to Voltcap or another player takes over.
 * (938: it starts with what was read last for this player - the week's flames came up grey and lit a moment later on every page.)
 */
@Composable
internal fun rememberPlayBook(): PlayCalendar.Book? {
    val context = LocalContext.current
    val player = com.shelf.launcher.data.Profiles.activeId.value
    return produceState(lastPlayBook?.takeIf { it.first == player }?.second, com.shelf.launcher.data.Features.recapOtherDevices.state.value, rememberIsActive(), player) {
        val read = withContext(Dispatchers.IO) { runCatching { PlayCalendar.load(context) }.getOrNull() }
        withContext(Dispatchers.Main.immediate) { // (the app is there already; a test's clock would hand it over on the reading thread)
            if (read != null) { lastPlayBook = player to read; value = read } else if (lastPlayBook?.first != player) value = null
        }
    }.value
}

/** The calendar read last and whose it is (main thread only). */
private var lastPlayBook: Pair<Int, PlayCalendar.Book>? = null

/** The last seven days as round marks, today ringed. */
@Composable
internal fun WeekDots(book: PlayCalendar.Book?, ink: Color, dot: Dp = 24.dp, modifier: Modifier = Modifier, spread: Boolean = false) {
    val f = remember { utcFormat("EEE") }
    val today = book?.today ?: com.shelf.launcher.data.localDay(System.currentTimeMillis())
    Row(modifier, horizontalArrangement = if (spread) Arrangement.SpaceBetween else Arrangement.spacedBy(6.dp)) { (today - 6..today).forEach { d ->
        val played = book != null && d in book.days
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(dot).clip(RoundedCornerShape(50)).background(if (played) FLAME[1] else ink.copy(alpha = 0.10f)).then(if (d == today) Modifier.border(1.5.dp, ink.copy(alpha = 0.7f), RoundedCornerShape(50)) else Modifier), contentAlignment = Alignment.Center) {
                if (played) Icon(Icons.Filled.LocalFireDepartment, null, tint = Color.White, modifier = Modifier.size(dot * 0.62f))
            }
            Text(f.format(Date(d * 86_400_000L)).take(2), color = ink.copy(alpha = 0.75f), fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    } }
}

/** The flame and its two lines. */
@Composable
private fun FlameWords(book: PlayCalendar.Book?, ink: Color, flame: Dp, size: Int, modifier: Modifier = Modifier, under: String = "") {
    val on = (book?.streak ?: 0) > 0
    val (big, small) = book?.let { streakWords(it.streak, it.playedToday(), it.best) } ?: (" " to " ")
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.LocalFireDepartment, null, tint = if (on) FLAME[1] else ink.copy(alpha = 0.4f), modifier = Modifier.size(flame))
        Spacer(Modifier.width(Ds.s2))
        Column {
            FullText(big, color = ink, fontSize = size.sp, fontWeight = FontWeight.Black, reserve = false)
            FullText(small + under, color = ink.copy(alpha = 0.75f), fontSize = 11.sp, maxLines = 2, reserve = false)
        }
    }
}

/** Stats' way in: the flame and this week's seven days. */
@Composable
internal fun CalendarCard(onOpen: () -> Unit) = CalendarCardOf(rememberPlayBook(), onOpen)

@Composable
internal fun CalendarCardOf(book: PlayCalendar.Book?, onOpen: () -> Unit) {
    val shape = uiRounded(16.dp)
    val ink = ShelfTheme.colors.textPrimary
    Row(
        Modifier.fillMaxWidth().voltSurface(shape).background(Brush.horizontalGradient(listOf(FLAME[1].copy(alpha = if ((book?.streak ?: 0) > 0) 0.24f else 0.06f), Color.Transparent)), shape).shelfClickable(shape) { onOpen() }.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FlameWords(book, ink, 34.dp, 18, Modifier.weight(1f), under = "  ·  Open the play calendar")
        Spacer(Modifier.width(Ds.s3))
        WeekDots(book, ink)
    }
}

/** The home screen's part: the flame over the last seven days. [open] null: Edit Home. */
@Composable
internal fun HomeStreakPart(open: (() -> Unit)?, book: PlayCalendar.Book? = rememberPlayBook()) {
    val ink = panelInk()
    Column(Modifier.fillMaxWidth().then(if (open != null) Modifier.clickable(onClick = open) else Modifier).padding(2.dp)) {
        FlameWords(book, ink, 28.dp, 15)
        Spacer(Modifier.height(Ds.s2))
        WeekDots(book, ink, dot = 22.dp, modifier = Modifier.fillMaxWidth(), spread = true)
    }
}

/** The second screen's widget: Compact the last seven days, else the flame beside (or over) the month. */
@Composable
internal fun CalendarWidget(size: WidgetSize, open: () -> Unit, book: PlayCalendar.Book? = rememberPlayBook()) {
    val ink = ShelfTheme.colors.textPrimary
    BoxWithConstraints(Modifier.fillMaxSize().clickable(onClick = open).padding(12.dp)) {
        when {
            size == WidgetSize.COMPACT && maxWidth >= 400.dp -> Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) { FlameWords(book, ink, 34.dp, 18, Modifier.weight(1f)); WeekDots(book, ink) }
            size == WidgetSize.COMPACT -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) { FlameWords(book, ink, 26.dp, 15); WeekDots(book, ink, dot = 22.dp, modifier = Modifier.fillMaxWidth(), spread = true) }
            maxWidth >= 330.dp -> Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val big = size == WidgetSize.EXPANDED
                Column(Modifier.weight(0.42f)) {
                    FlameWords(book, ink, if (big) 52.dp else 34.dp, if (big) 24 else 17)
                    if (big && book != null) {
                        val month = PlayCalendar.monthOf(book.today)
                        Spacer(Modifier.height(14.dp)); WeekDots(book, ink, modifier = Modifier.fillMaxWidth(), spread = true)
                        Spacer(Modifier.height(14.dp)); Text(monthLine(book.days.values.filter { PlayCalendar.monthOf(it.id) == month }, 0), color = ink.copy(alpha = 0.8f), fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                MiniMonth(book, ink, Modifier.weight(0.58f).fillMaxHeight())
            }
            else -> Column(Modifier.fillMaxSize()) { FlameWords(book, ink, 24.dp, 14); Spacer(Modifier.height(6.dp)); MiniMonth(book, ink, Modifier.weight(1f).fillMaxWidth()) }
        }
    }
}

/** This month in small: a field a day, the stronger the more was played, today ringed. */
@Composable
private fun MiniMonth(book: PlayCalendar.Book?, ink: Color, modifier: Modifier) {
    val today = book?.today ?: com.shelf.launcher.data.localDay(System.currentTimeMillis())
    val month = PlayCalendar.monthOf(today); val next = PlayCalendar.monthFrom(month, 1)
    val start = PlayCalendar.pageStart(month, Calendar.getInstance().firstDayOfWeek)
    val weeks = ((next - start + 6) / 7).toInt()
    val max = (month until next).maxOf { book?.days?.get(it)?.ms ?: 0L }.coerceAtLeast(1L)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        FullText(monthName(month), color = ink.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, reserve = false)
        repeat(weeks) { w -> Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) { repeat(7) { c ->
            val d = start + w * 7 + c
            if (d < month || d >= next) Spacer(Modifier.weight(1f)) else {
                val ms = book?.days?.get(d)?.ms ?: 0L
                val shape = RoundedCornerShape(5.dp)
                val fill = if (ms > 0) lerp(ShelfTheme.colors.surface, FLAME[1], 0.35f + 0.65f * (ms.toFloat() / max)) else ink.copy(alpha = if (d <= today) 0.09f else 0.04f)
                Box(Modifier.weight(1f).fillMaxHeight().clip(shape).background(fill).then(if (d == today) Modifier.border(1.5.dp, ink, shape) else Modifier), contentAlignment = Alignment.Center) {
                    FullText("${PlayCalendar.dateOf(d).third}", color = if (ms > 0) inkOnFill(fill, Color(0xFF101114)) else ink.copy(alpha = if (d <= today) 0.7f else 0.35f), fontSize = 10.sp, fontWeight = if (ms > 0) FontWeight.Bold else FontWeight.Medium, reserve = false)
                }
            }
        } } }
    }
}

/** The month in one line, and the buttons. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthSums(book: PlayCalendar.Book, month: Long, unlocks: Map<Long, List<PlayCalendar.Unlock>>) {
    val days = book.days.values.filter { PlayCalendar.monthOf(it.id) == month }
    val won = unlocks.entries.filter { PlayCalendar.monthOf(it.key) == month }.sumOf { it.value.size }
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(monthLine(days, won), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        KeyHints("L1 R1" to "Month", "A" to "Games", "Y" to "Today", "B" to "Back")
    }
}

/** "12 days · 18 h 20 min · 6 games · 34 achievements". Pure. */
internal fun monthLine(days: List<PlayCalendar.Day>, unlocks: Int): String {
    fun n(k: Int, one: String) = if (k == 1) "1 $one" else "$k ${one}s"
    if (days.isEmpty()) return listOfNotNull("No play this month", if (unlocks > 0) n(unlocks, "achievement") else null).joinToString("  ·  ")
    return listOfNotNull(n(days.size, "day"), PlaytimeStore.format(days.sumOf { it.ms }), n(days.flatMap { d -> d.games.map { it.key } }.distinct().size, "game"), if (unlocks > 0) n(unlocks, "achievement") else null).joinToString("  ·  ")
}

// (Day numbers are dates without a place, so their names are written in UTC.)
private fun utcFormat(p: String) = SimpleDateFormat(p, Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }
private fun monthName(month: Long) = utcFormat(android.text.format.DateFormat.getBestDateTimePattern(Locale.getDefault(), "LLLLyyyy")).format(Date(month * 86_400_000L))
private fun dayName(day: Long): String = DateFormat.getDateInstance(DateFormat.FULL).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(day * 86_400_000L))
/** The day without its year (the month's title has it). */
private fun dayShort(day: Long): String = utcFormat(android.text.format.DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEdMMMM")).format(Date(day * 86_400_000L))
private fun monthDay(day: Long?): String = day?.let { DateFormat.getDateInstance(DateFormat.LONG).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(it * 86_400_000L)) }.orEmpty()
