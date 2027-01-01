package com.shelf.launcher.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.LaunchedEffect
import com.shelf.launcher.data.ra.RaMatchInfo
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaBadges
import com.shelf.launcher.data.ra.MissableState
import com.shelf.launcher.data.ra.missableState
import com.shelf.launcher.ui.theme.ShelfTheme

@Composable
fun AchievementListDialog(
    game: Game,
    achievements: List<RaAchievementDetail>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    /** Open on the locked ones — what's still missing. */
    startWithMissing: Boolean = false,
    /** Community comments per achievement ID (loaded when one is opened). */
    comments: Map<Int, List<com.shelf.launcher.data.RaComment>> = emptyMap(),
    commentsLoading: Set<Int> = emptySet(),
    onLoadComments: (Int) -> Unit = {},
    /** What the game reported last time you played it (Rich Presence), if this game. */
    richPresence: String? = null,
    /** "Unlocked by 12 % of players", Rare, Easiest next (Appearance › Achievements). */
    showRarity: Boolean = true,
    /** "Couldn't refresh — showing saved data from …" (null = nothing to say). */
    refreshNote: String? = null,
    /** Achievement IDs the person marked "I missed this" (user-confirmed only). */
    missedMarks: Set<Int> = emptySet(),
    onMarkMissed: (Int, Boolean) -> Unit = { _, _ -> },
    /** Achievements with older comments to load, and the loader. */
    commentsHasMore: Set<Int> = emptySet(),
    onLoadMoreComments: (Int) -> Unit = {},
    /** Achievements whose comments failed to load (shown with a retry hint). */
    commentsFailed: Set<Int> = emptySet(),
    /** How the game is linked to RetroAchievements (null = not linked / unknown). */
    matchInfo: RaMatchInfo? = null,
    /** Opens the RetroAchievements matching dialog for this game. */
    onFixLink: () -> Unit = {},
    /** Fetch the achievements again (shown next to the refresh note). */
    onRetry: () -> Unit = {},
    /** Opens the Achievements screen with every game (null = no button). */
    onOpenHub: (() -> Unit)? = null,
    /** The game's icon (RetroAchievements), for the trophy list's header. */
    gameIcon: String? = null,
    /** 831: the same page for a Steam game (SteamAchievementsDialog): its name, what an empty list says, chips of its own. */
    title: String = "Achievements",
    emptyText: String? = null,
    /** 921: the button that goes with [emptyText] (connect the account). */
    emptyAction: (@Composable () -> Unit)? = null,
    tools: (@Composable () -> Unit)? = null
) {
    com.shelf.launcher.Breadcrumbs.mark("AchievementListDialog")
    // (899: opened from a game window's page: on the achievement you were on there, in all of them where your last filter leaves it out.)
    val startOn = remember { WinAchAt.take(game.stableKey) }
    var filter by remember {
        mutableStateOf(
            if (startOn != null && achievements.any { it.id == startOn }) achievements.first { it.id == startOn }.let { a -> AchievementFilter.values().firstOrNull { it.name == lastAchievementFilter && it.test(a) && !it.missableOnly } ?: AchievementFilter.ALL }
            else if (startWithMissing) AchievementFilter.LOCKED
            else AchievementFilter.values().firstOrNull { it.name == lastAchievementFilter } ?: AchievementFilter.ALL
        )
    }
    // Narrow window or large text: the achievement whose details stand open under its row, and the row to give the focus back to.
    var detailId by remember { mutableStateOf<Int?>(null) }
    var returnFocusId by remember { mutableStateOf<Int?>(null) }
    val rowFocus = remember { mutableMapOf<Int, FocusRequester>() }
    // 899: the achievement you are on, in every filter its own; where the controller is.
    val chosen = remember { androidx.compose.runtime.mutableStateMapOf<AchievementFilter, Int>().apply { if (startOn != null) put(filter, startOn) } }
    val tabFocus = remember { FocusRequester() }
    val paneFocus = remember { FocusRequester() }
    var listHas by remember { mutableStateOf(false) }
    var paneHas by remember { mutableStateOf(false) }
    var commentsFor by remember { mutableStateOf<Int?>(null) }
    var hop by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    /** The controller is in the list or beside it (not on the filters or the keys below): a change of filter keeps its light there. */
    var boardHeld by remember { mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val sounds = LocalUiSounds.current
    LaunchedEffect(returnFocusId) {
        val id = returnFocusId ?: return@LaunchedEffect
        kotlinx.coroutines.delay(60)
        runCatching { rowFocus[id]?.requestFocus() }
        returnFocusId = null
    }
    // (Achievements compact hotfix, update 529, owner: "do NOT automatically expand rows merely because the D-pad rests on them":
    // the rest-to-open of update 151 is gone - A (or a tap) opens one achievement's details, A again closes them, B closes them
    // first. Comments load only when you open them. The old switch (Features.achCommentsAuto) is kept, unread.)
    // B closes what is open inside the list before it closes the list: the open details, then the open control panel.
    // (The handler sits INSIDE the dialog's content (below): the dialog window takes Back first, so one registered out here never
    // ran and B closed the whole list - Flip 2, 13 Nov, ach_after3.)
    val hasRarity = showRarity && achievements.any { it.unlockPercent != null }
    // Order: unlocked first then the locked ones (greyed), the set's own, unlock order (timeline),
    // or most-unlocked first (easiest) / least (rarest).
    // (Update 119: the set's own order by default.)
    var sort by remember { mutableStateOf(RaritySort.SET) }
    // What's new since the last look (AchievementSeen): animate once, glow until viewed.
    val context = androidx.compose.ui.platform.LocalContext.current
    val seenKey = com.shelf.launcher.data.AchievementSeen.keyFor(game)
    val seenAll by com.shelf.launcher.data.AchievementSeen.all.collectAsState()
    val seenRec = seenKey?.let { seenAll[it] }
    // Captured once when opened, so the glow stays while the list is open (it's cleared on close).
    val glowIds = remember(seenKey, achievements.isNotEmpty()) { seenRec?.glow.orEmpty() }
    val stageIds = remember(seenKey, achievements.isNotEmpty()) {
        if (com.shelf.launcher.data.Features.unlockAnimation.value) seenRec?.pending.orEmpty() else emptySet()
    }
    var stageDone by remember { mutableStateOf(false) }
    var celebrate by remember { mutableStateOf(false) }
    // (681y, owner H12 "progress animations": the page's progress (Power cells' battery, the trophy header, the summary bar) counted
    // the new unlocks before the stage had shown them - the battery was already full while the badges still waited dim in their
    // slots. It now counts each one as it locks in, and the bar / battery / percentage fill up to it at the shared motion speed;
    // opening a page with nothing new shows the progress as it is, with no fill (old unlocks never replay).)
    val stageOrder = remember(stageIds, achievements) {
        achievements.filter { it.id in stageIds && it.isUnlocked }.sortedWith(com.shelf.launcher.data.RA_DISPLAY_ORDER).map { it.id }
    }
    var stageLocked by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val stagePending = if (seenKey == null) emptySet() else achStagePending(stageOrder, stageLocked)
    val shownUnlocked = achShownUnlocked(achievements, stagePending)
    // (678m, owner 17 Nov H12 "Recently Unlocked is skipped - it auto-scrolls to the list": the page gave its opening focus to
    // the first achievement, and focusing that row scrolled the body past the new-unlocks stage above it. With new unlocks
    // waiting the page opens on the stage itself - it is in view, a controller has the focus there and ▼ goes on to the
    // controls and the list; without any the first achievement takes the focus as before. Decided once per opening.)
    val opensOnStage = remember(seenKey, achievements.isNotEmpty()) { achOpensOnNewUnlocks(stageIds, achievements) }
    val stageFocus = remember { FocusRequester() }
    var stageHasFocus by remember { mutableStateOf(false) }
    androidx.compose.runtime.DisposableEffect(seenKey) {
        onDispose { if (seenKey != null) com.shelf.launcher.data.AchievementSeen.markViewed(context, seenKey) }
    }
    LaunchedEffect(seenKey, achievements.isNotEmpty()) {
        // Without the animation switch, pending unlocks are simply consumed (they never replay later).
        if (seenKey != null && achievements.isNotEmpty() && stageIds.isEmpty()) {
            seenRec?.pending?.takeIf { it.isNotEmpty() }?.let { com.shelf.launcher.data.AchievementSeen.markAnimated(context, seenKey, it) }
            if (com.shelf.launcher.data.Features.completionCelebration.value &&
                com.shelf.launcher.data.AchievementSeen.takeCompletion(context, seenKey)) celebrate = true
        }
    }
    // Power cells, trophy list, badge wall or list (Settings › Achievements; the chips here change it too).
    val view = com.shelf.launcher.data.Features.achView.state.value
    val wall = view == com.shelf.launcher.data.Features.AchView.BADGES
    // (831: the missable filters only for a set that has some - a filter kept from another game that has none here shows all.)
    // (839: "Next up" - what is still locked, what most players have first - only when the players' shares are known.)
    val filters = AchievementFilter.values().filter { f -> (!f.missableOnly || achievements.any { it.isMissable }) && (f != AchievementFilter.NEXT || hasRarity) }
    val filterNow = if (filter in filters) filter else AchievementFilter.ALL
    val visible = achievements.filter(filterNow.test)
        .filter { filterNow != AchievementFilter.MISSABLE_LEFT || it.missableState(missedMarks) == MissableState.OPEN }
        .let { list ->
        when {
            filterNow == AchievementFilter.NEXT -> list.sortedWith(compareByDescending<RaAchievementDetail> { it.unlockPercent ?: -1f }.then(com.shelf.launcher.data.RA_DISPLAY_ORDER))
            sort == RaritySort.UNLOCKED_FIRST -> list.sortedWith(
                compareByDescending<RaAchievementDetail> { it.isUnlocked }.then(com.shelf.launcher.data.RA_DISPLAY_ORDER)
            )
            sort == RaritySort.TIMELINE -> list.sortedWith(
                compareByDescending<RaAchievementDetail> { it.isUnlocked }
                    .thenByDescending { it.dateEarnedHardcore ?: it.dateEarned ?: "" }
                    .then(com.shelf.launcher.data.RA_DISPLAY_ORDER)
            )
            !hasRarity || sort == RaritySort.SET -> list.sortedWith(com.shelf.launcher.data.RA_DISPLAY_ORDER)
            sort == RaritySort.EASIEST -> list.sortedByDescending { it.unlockPercent ?: -1f }
            else -> list.sortedBy { it.unlockPercent ?: 101f }
        }
    }
    val sel = visible.firstOrNull { it.id == chosen[filterNow] } ?: visible.firstOrNull()
    // 839: a long set (Dead Cells has 121) opens with its first screenful and gets the rest over the next frames - all of its rows at
    // once held the opening, and every change of filter, for a good part of a second. (899: at least as far as the one you were on.)
    var laid by remember(filterNow, sort, view) { androidx.compose.runtime.mutableIntStateOf(maxOf(if (wall) 40 else 10, visible.indexOf(sel) + 7)) }
    val count = visible.size
    LaunchedEffect(filterNow, sort, view, count) { while (laid < count) { androidx.compose.runtime.withFrameNanos { }; laid += if (wall) 8 else 4 } }
    val shown = if (count <= laid) visible else visible.take(laid)
    // The locked achievement most players have: a good one to go for next.
    val easiestNext = if (hasRarity) achievements.filter { !it.isUnlocked && it.unlockPercent != null }
        .maxByOrNull { it.unlockPercent ?: 0f }?.id else null
    val unlockedCount = achievements.count { it.isUnlocked }

    // 899: what the buttons do from anywhere on the board.
    fun light(id: Int?) { id?.let { runCatching { rowFocus[it]?.requestFocus() } } }
    val hold = remember { AchHold() }
    fun pick(f: AchievementFilter) { if (f != filterNow) hold.wait(boardHeld); filter = f; lastAchievementFilter = f.name; detailId = null; commentsFor = null }
    val stepFilter = { d: Int -> val i = filters.indexOf(filterNow) + d; if (i in filters.indices) { sounds?.play(UiSound.MOVE); pick(filters[i]) } }
    val orders = RaritySort.values().filter { hasRarity || !it.needsRarity }
    val order = if (sort in orders) sort else orders.first()
    val stepOrder = { if (filterNow != AchievementFilter.NEXT) { sounds?.play(UiSound.SELECT); hold.wait(boardHeld); sort = orders[(orders.indexOf(order) + 1) % orders.size] } }
    val stepLook = { sounds?.play(UiSound.SELECT); hold.wait(boardHeld); com.shelf.launcher.data.Features.AchView.values().let { v -> com.shelf.launcher.data.Features.achView.value = v[(view.ordinal + 1) % v.size] } }
    val jump = { d: Int ->
        val i = visible.indexOf(sel); val to = achJump(i, d, visible.size)
        if (to != i && i >= 0) { laid = maxOf(laid, to + 7); chosen[filterNow] = visible[to].id; hop++ }
    }
    // Another filter, order or look, or a jump: the light stands on the achievement you are on there, the moment its row is.
    val place = listOf(filterNow, sort, view, hop)
    val placed = remember { arrayOf<Any?>(place) }
    LaunchedEffect(place) {
        if (placed[0] == place) return@LaunchedEffect
        placed[0] = place
        if (!boardHeld) return@LaunchedEffect
        var tries = 0
        while (tries++ < 3) { androidx.compose.runtime.withFrameNanos { }; light(sel?.id); if (listHas) break }
        if (!listHas) { runCatching { tabFocus.requestFocus() }; boardHeld = true } // (nothing here: the filters, to go on)
        hold.over()
    }
    val earnedPoints = if (achievements.any { (it.points ?: 0) > 0 }) "${achievements.filter { it.isUnlocked && it.id !in stagePending }.sumOf { it.points ?: 0 }} of ${achievements.sumOf { it.points ?: 0 }} points" else null
    val gone = shownUnlocked.toFloat() / achievements.size.coerceAtLeast(1)
    val fraction by androidx.compose.animation.core.animateFloatAsState(gone, androidx.compose.animation.core.tween(520), label = "achProgress")

    // (At a large text size the keys leave the last session no room beside them: it goes on in the line under the game's name, which slides.)
    val large = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.15f
    ShelfDialog(
        icon = Icons.Filled.EmojiEvents,
        title = title,
        onDismiss = onDismiss,
        widthFraction = 0.96f,
        scrollable = false,
        layoutAware = true, // (Update 493: Layout-aware windows, phase 1)
        head = {
            AchBoardHead(
                title, gameDisplayName(game.name), gameIcon,
                line = if (achievements.isEmpty()) "" else listOfNotNull("$shownUnlocked of ${achievements.size}", earnedPoints, richPresence?.takeIf { large && it.isNotBlank() }?.let { "Last session: $it" }).joinToString("  ·  "),
                frac = fraction, full = achievements.isNotEmpty() && shownUnlocked >= achievements.size,
                power = view == com.shelf.launcher.data.Features.AchView.POWER, onDismiss = onDismiss
            )
        },
        onKeys = { e -> achievements.isNotEmpty() && achBoardKeys(e, stepFilter, jump, stepOrder, stepLook) },
        footer = {
            // (The game's own status line from your last session: "50/151 Pokémon caught".)
            if (!richPresence.isNullOrBlank() && achievements.isNotEmpty() && !large) Box(Modifier.weight(1f).align(Alignment.CenterVertically).padding(start = 4.dp, end = 6.dp)) {
                StableFullText("Last session: $richPresence", color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 2, reserve = false)
            }
            tools?.invoke()
            if (achievements.isNotEmpty()) {
                if (filterNow != AchievementFilter.NEXT) AchKey("X", "Order: ${order.label}", onHeld = { boardHeld = false }) { stepOrder() }
                AchKey("Y", "Look: ${view.label}", onHeld = { boardHeld = false }) { stepLook() }
            }
            if (onOpenHub != null) Chip("All games", accent = false) { onOpenHub() }
            if (achievements.isEmpty()) Chip("Close", onClick = onDismiss)
        }
    ) {
        // B goes back one step at a time: the open comments, the details, then the page. (The handlers sit INSIDE the dialog's content: its
        // window takes Back first, so one registered out there never ran and B closed the whole list - Flip 2, 13 Nov, ach_after3.)
        androidx.activity.compose.BackHandler(enabled = detailId != null) { val id = detailId; detailId = null; returnFocusId = id }
        androidx.activity.compose.BackHandler(enabled = commentsFor != null || paneHas) {
            if (commentsFor != null) { commentsFor = null; runCatching { paneFocus.requestFocus() } } else light(sel?.id)
        }
        if (isLoading || achievements.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isLoading) EmptyState("Loading…") else EmptyState(
                    if (emptyText != null) emptyText
                    else if (refreshNote.isNullOrBlank()) "No achievement data came back for this game — double-check the linked RetroAchievements ID."
                    else "Nothing saved yet for this game. Open it again when you're online.",
                    icon = androidx.compose.material.icons.Icons.Filled.EmojiEvents, action = emptyAction
                )
                if (!isLoading && !refreshNote.isNullOrBlank()) { MutedNote(refreshNote); Spacer(Modifier.height(8.dp)); Chip("Retry", accent = false) { onRetry() } }
            } }
            return@ShelfDialog
        }
        val filterCount = { option: AchievementFilter -> achievements.count {
            option.test(it) && (option != AchievementFilter.MISSABLE_LEFT || it.missableState(missedMarks) == MissableState.OPEN)
        } }
        AchWaits(hold)
        AchTabs(filters.map { f -> AchFilterTab(f.label, if (f == AchievementFilter.NEXT) null else filterCount(f), f == filterNow) { pick(f) } }, tabFocus, stepFilter, onHeld = { boardHeld = false }) { light(sel?.id) }
        if (!refreshNote.isNullOrBlank()) Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { MutedNote(refreshNote) }
            Spacer(Modifier.width(10.dp)); Chip("Retry", accent = false) { onRetry() }
        }
        Spacer(Modifier.height(8.dp))
        // New unlocks since the last look: their own stage, one after another, then the summary.
        val byId = achievements.associateBy { it.id }
        val stage = if (seenKey == null) emptyList() else stageOrder.mapNotNull { byId[it] }.map { StageBadge(it.id, RaBadges.url(it.badgeName), it.title ?: "Achievement", it.points) }
        if (celebrate) CompletionCelebration(
            images = achievements.sortedWith(com.shelf.launcher.data.RA_DISPLAY_ORDER).map { RaBadges.url(it.badgeName) },
            title = gameDisplayName(game.name), total = achievements.size,
            onDone = { celebrate = false; stageDone = true }
        )
        // (678m: the stage leaves with the focus on it - after the 100 % celebration - the first achievement takes it.)
        LaunchedEffect(stageDone) { if (stageDone && stageHasFocus) { kotlinx.coroutines.delay(60); light(sel?.id) } }
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val two = achTwoPane(maxWidth, androidx.compose.ui.platform.LocalDensity.current.fontScale)
            val scroll = androidx.compose.foundation.rememberScrollState()
            LaunchedEffect(filterNow) { if (chosen[filterNow] == null) scroll.scrollTo(0) }
            // (The list opens on its first achievement - not on a control.)
            val firstFocus = if (opensOnStage) Modifier else Modifier.initialFocus()
            val openedOn = remember { sel?.id }
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val list: @Composable () -> Unit = {
                    Column(
                        Modifier.weight(1.08f).fillMaxHeight().onFocusChanged { listHas = it.hasFocus; if (it.hasFocus) boardHeld = true }
                            .onKeyEvent { e ->
                                // RIGHT: on to what can be done with this one (in the badge wall first along its row).
                                if (!two || e.type != KeyEventType.KeyDown || e.key != Key.DirectionRight) false
                                else { if (!wall || !focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Right)) runCatching { paneFocus.requestFocus() }; true }
                            }
                            .dpadScroll(scroll).sceneFadeEdges(scroll, edge = 16.dp).verticalScroll(scroll).padding(bottom = 6.dp)
                    ) {
                        if (stage.isNotEmpty() && !stageDone && seenKey != null) {
                            val stageOpen = if (opensOnStage) Modifier.initialFocus() else Modifier
                            NewUnlockStage(stage, unlockedCount, achievements.size,
                                modifier = Modifier.focusRequester(stageFocus).then(stageOpen)
                                    .onFocusChanged { stageHasFocus = it.isFocused }
                                    .shelfFocusable(RoundedCornerShape(com.shelf.launcher.ui.theme.Ds.rLarge))
                                    .semantics { contentDescription = if (stage.size == 1) "New unlock" else "New unlocks" },
                                maxCell = if (two) 72.dp else 104.dp,
                                onLocked = { n -> stageLocked = n }) {
                                com.shelf.launcher.data.AchievementSeen.markAnimated(context, seenKey, stage.map { it.id })
                                if (com.shelf.launcher.data.Features.completionCelebration.value &&
                                    com.shelf.launcher.data.AchievementSeen.takeCompletion(context, seenKey)) celebrate = true
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        if (visible.isEmpty()) EmptyState(filterNow.emptyText)
                        val openDetail: @Composable (RaAchievementDetail) -> Unit = { a ->
                            AchievementInlineDetail(
                                raGameId = game.raGameId, achievement = a,
                                markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED,
                                onMarkMissed = { missed -> onMarkMissed(a.id, missed) },
                                comments = comments[a.id], commentsLoading = a.id in commentsLoading, commentsFailed = a.id in commentsFailed,
                                commentsHasMore = a.id in commentsHasMore,
                                onLoadComments = { onLoadComments(a.id) }, onLoadMoreComments = { onLoadMoreComments(a.id) },
                                showRarity = showRarity, onClose = { detailId = null; returnFocusId = a.id }
                            )
                        }
                        // Beside the pane A goes on to it; alone it opens the details under the row, A again closes them.
                        val press = { a: RaAchievementDetail ->
                            chosen[filterNow] = a.id
                            if (two) runCatching { paneFocus.requestFocus() } else detailId = if (detailId == a.id) null else a.id
                            Unit
                        }
                        val spot = { a: RaAchievementDetail ->
                            Modifier.focusRequester(rowFocus.getOrPut(a.id) { FocusRequester() })
                                .onFocusChanged { if (it.isFocused) { if (commentsFor != a.id) commentsFor = null; chosen[filterNow] = a.id } }
                                // (Held down at the end of the list: it stays there; a press of its own goes on to the keys below.)
                                .onPreviewKeyEvent { e -> e.nativeKeyEvent.repeatCount > 0 && (e.key == Key.DirectionDown && a.id == visible.last().id || e.key == Key.DirectionUp && a.id == visible.first().id) }
                                .then(if (a.id == openedOn) firstFocus else Modifier)
                        }
                        if (wall && visible.isNotEmpty()) AchievementArea {
                            BadgeWall(
                                items = shown.map { a ->
                                    BadgeItem(
                                        key = a.id, image = RaBadges.url(a.badgeName), title = a.title ?: "Achievement",
                                        percent = if (hasRarity) a.unlockPercent else null, unlocked = a.isUnlocked,
                                        points = a.points, missable = a.isMissable, isNew = a.id in glowIds && a.isUnlocked
                                    )
                                },
                                animKey = game.stableKey + filterNow.name + sort.name,
                                selected = if (two) sel?.id else detailId,
                                onClick = { item -> byId[item.key as Int]?.let(press) },
                                modifierFor = { item -> byId[item.key as Int]?.let(spot) ?: Modifier },
                                below = { item -> if (!two) byId[item.key as Int]?.let { openDetail(it) } }
                            )
                        } else Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            shown.forEach { a -> androidx.compose.runtime.key(a.id) {
                                val missed = a.missableState(missedMarks) == MissableState.MARKED_MISSED
                                AchLine(a, view, hasRarity, missed, selected = if (two) a.id == sel?.id else detailId == a.id, isNew = a.id in glowIds && a.isUnlocked, modifier = spot(a), describe = !two) { press(a) }
                                if (!two) AchDetailReveal(detailId == a.id) { openDetail(a) }
                            } }
                        }
                    }
                }
                androidx.compose.runtime.CompositionLocalProvider(LocalPopupScroll provides PopupScroll(scroll, androidx.compose.ui.platform.LocalView.current)) {
                    AchCentred(list)
                }
                if (two && sel != null) AchPane(
                    sel, showRarity = hasRarity, easiest = sel.id == easiestNext, markedMissed = sel.missableState(missedMarks) == MissableState.MARKED_MISSED,
                    raGameId = game.raGameId, tier = view == com.shelf.launcher.data.Features.AchView.TROPHY, first = paneFocus,
                    commentsOpen = commentsFor == sel.id,
                    onComments = { open ->
                        commentsFor = if (open) sel.id else null
                        if (open && comments[sel.id] == null && sel.id !in commentsLoading) onLoadComments(sel.id)
                    },
                    comments = RaCommentsState(comments[sel.id], sel.id in commentsLoading, sel.id in commentsFailed, sel.id in commentsHasMore, { onLoadComments(sel.id) }, { onLoadMoreComments(sel.id) }),
                    onMarkMissed = { m -> onMarkMissed(sel.id, m) }, onBack = { light(sel.id) },
                    modifier = Modifier.weight(1f).fillMaxHeight(), onFocus = { paneHas = it; if (it) boardHeld = true }
                )
            }
        }
    }

}

/** How long a section takes to open or close (owner: about 150-220 ms); reduced motion / Motion off shorten it (MotionLevel). */
internal const val ACH_FOLD_MS = 180

/** A folded panel's body: grows open under its header in [ACH_FOLD_MS], and folds away again (nothing kept on screen). */
@Composable
internal fun AchPanelBody(open: Boolean, content: @Composable () -> Unit) {
    androidx.compose.animation.AnimatedVisibility(
        visible = open,
        enter = androidx.compose.animation.expandVertically(androidx.compose.animation.core.tween(ACH_FOLD_MS), expandFrom = Alignment.Top) +
            androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(ACH_FOLD_MS)),
        exit = androidx.compose.animation.shrinkVertically(androidx.compose.animation.core.tween(ACH_FOLD_MS - 30), shrinkTowards = Alignment.Top) +
            androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(ACH_FOLD_MS - 60))
    ) {
        // (What opens is brought into view once it has grown - details under the last row, comments under a detail - so the
        // list scrolls to it instead of opening it off screen.)
        val bring = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
        LaunchedEffect(Unit) { kotlinx.coroutines.delay(ACH_FOLD_MS + 30L); runCatching { bring.bringIntoView() } }
        Column(Modifier.fillMaxWidth().bringIntoViewRequester(bring).padding(top = 6.dp)) { content() }
    }
}

/** One achievement's details opening under its row (the same fold). */
@Composable
internal fun AchDetailReveal(open: Boolean, content: @Composable () -> Unit) = AchPanelBody(open, content)

/**
 * A folded section's header inside a detail (Details, Comments): its name, a small count when there is one, and a chevron; A or
 * a tap opens and closes it.
 */
@Composable
internal fun AchFoldHeader(title: String, open: Boolean, count: String? = null, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).shelfClickable(RoundedCornerShape(8.dp)) { onToggle() }
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title.uppercase(), color = ShelfTheme.accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        if (count != null) { Spacer(Modifier.width(6.dp)); Text(count, color = ShelfTheme.textMuted, fontSize = 10.sp) }
        Spacer(Modifier.weight(1f))
        AchChevron(open, ShelfTheme.textMuted)
    }
}

/** The fold's chevron (as FoldGroup draws it): down when closed, up when open. */
@Composable
internal fun AchChevron(open: Boolean, tint: Color) {
    Icon(androidx.compose.material.icons.Icons.Filled.ExpandMore, if (open) "Close" else "Open", tint = tint,
        modifier = Modifier.size(20.dp).graphicsLayerRotate(if (open) 180f else 0f))
}

private fun Modifier.graphicsLayerRotate(deg: Float) = this.then(Modifier.graphicsLayer { rotationZ = deg })

private enum class RaritySort(val label: String, val needsRarity: Boolean = false) {
    UNLOCKED_FIRST("Unlocked first"), TIMELINE("Timeline"), SET("Set order"),
    EASIEST("Most unlocked first", true), RAREST("Rarest first", true)
}

/** The badge wall's own space: the achievement theme's backdrop, and padding so badges can rise. */
@Composable
private fun AchievementArea(content: @Composable () -> Unit) {
    val style = achievementStyle()
    // (No endless clock here: the backdrop draws nothing now, and reading a running clock while
    // composing redrew the whole badge wall on every frame for as long as the list was open.)
    val phase = 0f
    // No clip: badges that jump, pop out or hover may rise above their slots (shared safe-zone rule:
    // room is reserved instead of cutting the motion off). The panel is only painted, not clipped.
    val zone = safeZone()
    val room = if (zone.compact) 22.dp else 30.dp
    Box(
        Modifier
            .fillMaxWidth()
            .background(inkTint(0.03f), RoundedCornerShape(com.shelf.launcher.ui.theme.Ds.rLarge))
            .achievementBackdrop(style, if (style.animatedBackdrop) phase else 0f)
            .padding(start = 10.dp, end = 10.dp, top = room, bottom = 14.dp)
    ) { content() }
}

private fun formatPercent(p: Float): String = when {
    p <= 0f -> "0 %"
    p < 1f -> "<1 %"
    p < 10f -> String.format(java.util.Locale.US, "%.1f %%", p)
    else -> "${p.toInt()} %"
}

/** Comment order everywhere (achievement list, game tips): oldest first by
 * default (reads like a conversation); it used to be newest first (that is also the order they're fetched and paged in, so what's on
 * screen is the latest page); "Oldest first" re-orders what has been loaded.
 * Kept while Voltcap runs. */
internal val commentsNewestFirst = androidx.compose.runtime.mutableStateOf(false)

internal fun sortedComments(list: List<com.shelf.launcher.data.RaComment>): List<com.shelf.launcher.data.RaComment> =
    if (commentsNewestFirst.value) list.sortedByDescending { it.Submitted ?: "" } else list.sortedBy { it.Submitted ?: "" }

/** "Oldest first" / "Newest first". */
@Composable
internal fun CommentOrderChips() {
    ChipFlow {
        Chip("Oldest first", accent = !commentsNewestFirst.value) { commentsNewestFirst.value = false }
        Chip("Newest first", accent = commentsNewestFirst.value) { commentsNewestFirst.value = true }
    }
}

/** Comments come with HTML entities and the odd [url]/[b] tag from the site. */
internal fun cleanComment(text: String): String = text
    .replace(Regex("\\[/?(b|i|u|s|url|img|spoiler|quote|code)(=[^\\]]*)?]", RegexOption.IGNORE_CASE), "")
    .replace("&amp;", "&").replace("&quot;", "\"").replace("&#039;", "'").replace("&#39;", "'")
    .replace("&lt;", "<").replace("&gt;", ">")
    .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
    .trim()

/** Last filter picked, kept while Voltcap runs. */
internal var lastAchievementFilter: String? = null

private enum class AchievementFilter(
    val label: String,
    val emptyText: String,
    val test: (RaAchievementDetail) -> Boolean,
    val missableOnly: Boolean = false
) {
    ALL("All", "No achievements.", { true }),
    LOCKED("Locked", "Everything's unlocked — nice.", { !it.isUnlocked }),
    UNLOCKED("Unlocked", "Nothing unlocked yet.", { it.isUnlocked }),
    NEXT("Next up", "Everything's unlocked — nice.", { !it.isUnlocked }),
    MISSABLE("Missable", "No missable achievements for this game.", { it.isMissable }, true),
    /** Only the missables still to get (not unlocked, and not marked "I missed this"). */
    MISSABLE_LEFT("Missables to get", "No missables left to get — none can slip away now.", { it.isMissable && !it.isUnlocked }, true)
}

/** 678m (H12): the Achievements page opens on its new-unlocks stage (not the first row) when unlocks are waiting to play. */
internal fun achOpensOnNewUnlocks(stageIds: Set<Int>, achievements: List<RaAchievementDetail>): Boolean =
    stageIds.isNotEmpty() && achievements.any { it.id in stageIds && it.isUnlocked }

/**
 * 678o (HW-20 QA): the `voltcap_test_achnew N` hook's N newest unlocks of [g] count as new once more before its page opens, so
 * the new-unlocks stage can be checked on a handheld. Isolated QA app only; a no-op without the hook (the app never calls it
 * otherwise). The hook's number is used once.
 */
internal fun qaMarkNewUnlocks(context: android.content.Context, g: Game, details: List<RaAchievementDetail>?) {
    val n = TestHooks.achNew
    TestHooks.achNew = 0
    if (n <= 0 || !com.shelf.launcher.data.QaVariant.isolated(context)) return
    val key = com.shelf.launcher.data.AchievementSeen.keyFor(g) ?: return
    val ids = qaNewestUnlocks(details.orEmpty(), n)
    com.shelf.launcher.data.AchievementSeen.qaMarkNew(context, key, ids)
    android.util.Log.e("VoltcapQA", "achnew ${g.name}: ${ids.size} of $n marked new")
}

/** The [n] most recently earned unlocked achievements (RetroAchievements dates sort as text: "yyyy-MM-dd HH:mm:ss"). Pure. */
internal fun qaNewestUnlocks(details: List<RaAchievementDetail>, n: Int): List<Int> =
    details.filter { it.isUnlocked }.sortedByDescending { it.dateEarned ?: it.dateEarnedHardcore ?: "" }.take(n).map { it.id }
