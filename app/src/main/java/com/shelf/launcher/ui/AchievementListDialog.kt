package com.shelf.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.LaunchedEffect
import com.shelf.launcher.data.ra.RaMatchInfo
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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
    tools: (@Composable () -> Unit)? = null
) {
    com.shelf.launcher.Breadcrumbs.mark("AchievementListDialog")
    var filter by remember {
        mutableStateOf(
            if (startWithMissing) AchievementFilter.LOCKED
            else AchievementFilter.values().firstOrNull { it.name == lastAchievementFilter } ?: AchievementFilter.ALL
        )
    }
    // The achievement whose detail window is open, and the row to give focus
    // back to when it closes.
    var detailId by remember { mutableStateOf<Int?>(null) }
    var returnFocusId by remember { mutableStateOf<Int?>(null) }
    var panel by remember { mutableStateOf<AchPanel?>(null) }
    val panelFocus = remember { AchPanel.values().associateWith { FocusRequester() } }
    val rowFocus = remember { mutableMapOf<Int, FocusRequester>() }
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
    // (Stats belongs to Power cells: another view closes it, so B never spends a press on a panel that isn't there.)
    LaunchedEffect(view) { if (panel == AchPanel.STATS && view != com.shelf.launcher.data.Features.AchView.POWER) panel = null }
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
    // 839: a long set (Dead Cells has 121) opens with its first screenful and gets the rest over the next frames - all of its rows at
    // once held the opening, and every change of filter, for a good part of a second.
    var laid by remember(filterNow, sort, view) { androidx.compose.runtime.mutableIntStateOf(if (wall) 40 else 10) }
    val count = visible.size
    LaunchedEffect(filterNow, sort, view, count) { while (laid < count) { androidx.compose.runtime.withFrameNanos { }; laid += if (wall) 8 else 4 } }
    val shown = if (count <= laid) visible else visible.take(laid)
    // The locked achievement most players have: a good one to go for next.
    val easiestNext = if (hasRarity) achievements.filter { !it.isUnlocked && it.unlockPercent != null }
        .maxByOrNull { it.unlockPercent ?: 0f }?.id else null
    val unlockedCount = achievements.count { it.isUnlocked }

    ShelfDialog(
        icon = Icons.Filled.EmojiEvents,
        title = title,
        subtitle = gameDisplayName(game.name), // (832: the name as every other place writes it, without "(USA)")
        onDismiss = onDismiss,
        maxContentHeightFraction = 0.7f,
        layoutAware = true, // (Update 493: Layout-aware windows, phase 1)
        footer = {
            tools?.invoke()
            if (onOpenHub != null) Chip("All games", accent = false) { onOpenHub() }
            Chip("Close", onClick = onDismiss)
        }
    ) {
        androidx.activity.compose.BackHandler(enabled = detailId != null) {
            val id = detailId; detailId = null; returnFocusId = id
        }
        if (!refreshNote.isNullOrBlank()) {
            MutedNote(refreshNote)
            Spacer(Modifier.height(6.dp))
            Row { Chip("Retry", accent = false) { onRetry() } }
            Spacer(Modifier.height(8.dp))
        }
        // (The old "Linked by title" warning is gone — the link can still be changed under the game's options.)
        when {
            isLoading -> EmptyState("Loading…")
            achievements.isEmpty() -> EmptyState(
                if (emptyText != null) emptyText
                else if (refreshNote.isNullOrBlank()) "No achievement data came back for this game — double-check the linked RetroAchievements ID."
                else "Nothing saved yet for this game. Open it again when you're online.",
                icon = androidx.compose.material.icons.Icons.Filled.EmojiEvents
            )
            else -> {
                // New unlocks since the last look: their own stage, one after another, then the summary.
                if (stageIds.isNotEmpty() && seenKey != null) {
                    val byId = achievements.associateBy { it.id }
                    val stage = stageOrder.mapNotNull { byId[it] }
                        .map { StageBadge(it.id, RaBadges.url(it.badgeName), it.title ?: "Achievement", it.points) }
                    if (stage.isNotEmpty() && !stageDone) {
                        val stageOpen = if (opensOnStage) Modifier.initialFocus() else Modifier
                        NewUnlockStage(stage, unlockedCount, achievements.size,
                            modifier = Modifier.focusRequester(stageFocus).then(stageOpen)
                                .onFocusChanged { stageHasFocus = it.isFocused }
                                .shelfFocusable(RoundedCornerShape(com.shelf.launcher.ui.theme.Ds.rLarge))
                                .semantics { contentDescription = if (stage.size == 1) "New unlock" else "New unlocks" },
                            onLocked = { n -> stageLocked = n }) {
                            com.shelf.launcher.data.AchievementSeen.markAnimated(context, seenKey, stage.map { it.id })
                            if (com.shelf.launcher.data.Features.completionCelebration.value &&
                                com.shelf.launcher.data.AchievementSeen.takeCompletion(context, seenKey)) celebrate = true
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
                if (celebrate) {
                    CompletionCelebration(
                        images = achievements.sortedWith(com.shelf.launcher.data.RA_DISPLAY_ORDER).map { RaBadges.url(it.badgeName) },
                        title = gameDisplayName(game.name), total = achievements.size,
                        onDone = { celebrate = false; stageDone = true }
                    )
                }
                when (view) {
                    com.shelf.launcher.data.Features.AchView.POWER -> PowerHeader(achievements, showStats = false, pending = stagePending)
                    com.shelf.launcher.data.Features.AchView.TROPHY -> TrophyHeader(
                        icon = gameIcon, title = gameDisplayName(game.name), list = achievements, pending = stagePending
                    )
                    else -> ShelfCard {
                    val fraction by androidx.compose.animation.core.animateFloatAsState(
                        shownUnlocked.toFloat() / achievements.size, androidx.compose.animation.core.tween(520), label = "achProgress"
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            com.shelf.launcher.data.achievementProgress(shownUnlocked, achievements.size),
                            color = ShelfTheme.colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.weight(1f))
                        val note = if (shownUnlocked >= achievements.size) "Mastered"
                            else com.shelf.launcher.data.remainingNote(shownUnlocked, achievements.size)
                        if (note != null) Text(note, color = ShelfTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(inkTint(0.12f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(ShelfTheme.accent)
                        )
                    }
                    }
                }
                // (Achievements compact hotfix: the controls are one short bar - the filter in use, the order in use, the view -
                // each opening its own small panel under the bar (one at a time; B or the same chip closes it). The last
                // session's status line and the help are folded away the same way. The achievements come right after.)
                val filterCount = { option: AchievementFilter -> achievements.count {
                    option.test(it) && (option != AchievementFilter.MISSABLE_LEFT || it.missableState(missedMarks) == MissableState.OPEN)
                } }
                Spacer(Modifier.height(8.dp))
                AchControlBar(
                    open = panel,
                    quick = filters.filter { !it.missableOnly }.map { f -> AchQuick(if (f == AchievementFilter.NEXT) f.label else "${f.label} ${filterCount(f)}", f == filterNow) {
                        filter = f; lastAchievementFilter = f.name; panel = null
                    } },
                    missableLabel = if (filters.none { it.missableOnly }) null else if (filterNow.missableOnly) "${filterNow.label} ${filterCount(filterNow)}" else "Missable",
                    missableOn = filterNow.missableOnly,
                    sortLabel = if (filterNow == AchievementFilter.NEXT) null else RaritySort.values().filter { hasRarity || !it.needsRarity }.let { opts -> (if (sort in opts) sort else opts.first()).label },
                    hasSession = !richPresence.isNullOrBlank(),
                    hasStats = view == com.shelf.launcher.data.Features.AchView.POWER,
                    focus = panelFocus,
                    onToggle = { p -> panel = if (panel == p) null else p }
                )
                androidx.activity.compose.BackHandler(enabled = panel != null) { val p = panel; panel = null; panelFocus[p]?.let { f -> runCatching { f.requestFocus() } } }
                AchPanelBody(panel == AchPanel.FILTER) {
                    ChipFlow {
                        filters.filter { it.missableOnly }.forEach { option ->
                            Chip("${option.label} (${filterCount(option)})", accent = option == filterNow, onClick = {
                                filter = option; lastAchievementFilter = option.name
                                panel = null; panelFocus[AchPanel.FILTER]?.let { f -> runCatching { f.requestFocus() } }
                            })
                        }
                    }
                }
                AchPanelBody(panel == AchPanel.SORT) {
                    ChipFlow {
                        RaritySort.values().filter { hasRarity || !it.needsRarity }.forEach { opt ->
                            Chip(opt.label, accent = opt == sort) {
                                sort = opt; panel = null; panelFocus[AchPanel.SORT]?.let { f -> runCatching { f.requestFocus() } }
                            }
                        }
                    }
                }
                AchPanelBody(panel == AchPanel.VIEW) {
                    ChipFlow {
                        com.shelf.launcher.data.Features.AchView.values().forEach { v ->
                            Chip(v.label, accent = view == v) { com.shelf.launcher.data.Features.achView.value = v }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    MutedNote("A (or tap) on an achievement opens its details under ${if (wall) "its row" else "it"}; A again or B closes them." + if (achievements.any { !it.fromSteam }) " Comments open from there." else "")
                    if (achievements.any { it.isMissable }) { Spacer(Modifier.height(4.dp)); MissableLegend() }
                }
                // Power cells' stat tiles (earned, points, rare), folded with the other panels (owner: stats collapsed by default).
                if (view == com.shelf.launcher.data.Features.AchView.POWER) AchPanelBody(panel == AchPanel.STATS) { PowerStats(achievements) }
                // The game's own status line from your last session (where progress like "50/151 Pokémon caught" shows).
                if (!richPresence.isNullOrBlank()) AchPanelBody(panel == AchPanel.SESSION) {
                    Text(richPresence, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 17.sp)
                }
                Spacer(Modifier.height(8.dp))
                if (visible.isEmpty()) {
                    EmptyState(filterNow.emptyText)
                } else {
                    // The badges get their own area (the achievement theme's backdrop), with room for the
                    // unlock and pick animations to rise out of their slots.
                    // (The list opens on its first achievement - not on a control.)
                    val firstFocus = if (opensOnStage) Modifier else Modifier.initialFocus()
                    // (678m: the stage leaves with the focus on it - after the 100 % celebration - the first achievement takes it.)
                    val firstId = visible.firstOrNull()?.id
                    LaunchedEffect(stageDone) {
                        if (stageDone && stageHasFocus && firstId != null) { kotlinx.coroutines.delay(60); runCatching { rowFocus[firstId]?.requestFocus() } }
                    }
                    if (wall) AchievementArea {
                        BadgeWall(
                            items = shown.map { a ->
                                BadgeItem(
                                    key = a.id, image = RaBadges.url(a.badgeName), title = a.title ?: "Achievement",
                                    percent = if (hasRarity) a.unlockPercent else null, unlocked = a.isUnlocked,
                                    points = a.points, missable = a.isMissable,
                                    isNew = a.id in glowIds && a.isUnlocked
                                )
                            },
                            animKey = game.stableKey + filterNow.name + sort.name,
                            selected = detailId,
                            onClick = { item ->
                                val id = item.key as Int
                                detailId = if (detailId == id) null else id
                            },
                            modifierFor = { item -> Modifier.focusRequester(rowFocus.getOrPut(item.key as Int) { FocusRequester() })
                                .then(if (item.key == visible.firstOrNull()?.id) firstFocus else Modifier) },
                            below = { item ->
                                val a = visible.first { it.id == item.key }
                                AchievementInlineDetail(
                                    raGameId = game.raGameId,
                                    achievement = a,
                                    markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED,
                                    onMarkMissed = { missed -> onMarkMissed(a.id, missed) },
                                    comments = comments[a.id],
                                    commentsLoading = a.id in commentsLoading,
                                    commentsFailed = a.id in commentsFailed,
                                    commentsHasMore = a.id in commentsHasMore,
                                    onLoadComments = { onLoadComments(a.id) },
                                    onLoadMoreComments = { onLoadMoreComments(a.id) },
                                    showRarity = showRarity,
                                    onClose = { detailId = null; returnFocusId = a.id }
                                )
                            }
                        )
                    } else if (view == com.shelf.launcher.data.Features.AchView.POWER || view == com.shelf.launcher.data.Features.AchView.TROPHY) {
                        Column(verticalArrangement = Arrangement.spacedBy(if (view == com.shelf.launcher.data.Features.AchView.POWER) 8.dp else 10.dp)) {
                            shown.forEach { a ->
                                val requester = rowFocus.getOrPut(a.id) { FocusRequester() }
                                val toggle = { detailId = if (detailId == a.id) null else a.id }
                                if (view == com.shelf.launcher.data.Features.AchView.POWER) PowerCell(
                                    a, showRarity = hasRarity, missable = a.isMissable,
                                    markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED, expanded = detailId == a.id,
                                    modifier = Modifier.focusRequester(requester).then(if (a.id == visible.firstOrNull()?.id) firstFocus else Modifier), onClick = toggle
                                ) else TrophyRow(
                                    a, showRarity = hasRarity, missable = a.isMissable,
                                    markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED, expanded = detailId == a.id,
                                    modifier = Modifier.focusRequester(requester).then(if (a.id == visible.firstOrNull()?.id) firstFocus else Modifier), onClick = toggle
                                )
                                AchDetailReveal(detailId == a.id) { AchievementInlineDetail(
                                    raGameId = game.raGameId,
                                    achievement = a,
                                    markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED,
                                    onMarkMissed = { missed -> onMarkMissed(a.id, missed) },
                                    comments = comments[a.id],
                                    commentsLoading = a.id in commentsLoading,
                                    commentsFailed = a.id in commentsFailed,
                                    commentsHasMore = a.id in commentsHasMore,
                                    onLoadComments = { onLoadComments(a.id) },
                                    onLoadMoreComments = { onLoadMoreComments(a.id) },
                                    showRarity = showRarity,
                                    onClose = { detailId = null; returnFocusId = a.id }
                                ) }
                            }
                        }
                    } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // (Update 119: each achievement in its own card — they used to share one.)
                        shown.forEach { a -> ShelfCard {
                            val requester = rowFocus.getOrPut(a.id) { FocusRequester() }
                            AchievementRow(
                                a, showRarity = hasRarity, easiestNext = a.id == easiestNext,
                                markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED,
                                modifier = Modifier.focusRequester(requester).then(if (a.id == visible.firstOrNull()?.id) firstFocus else Modifier),
                                expanded = detailId == a.id
                            ) {
                                // A (or tap) opens its details right under it; again closes them.
                                detailId = if (detailId == a.id) null else a.id
                            }
                            AchDetailReveal(detailId == a.id) {
                                AchievementInlineDetail(
                                    raGameId = game.raGameId,
                                    achievement = a,
                                    markedMissed = a.missableState(missedMarks) == MissableState.MARKED_MISSED,
                                    onMarkMissed = { missed -> onMarkMissed(a.id, missed) },
                                    comments = comments[a.id],
                                    commentsLoading = a.id in commentsLoading,
                                    commentsFailed = a.id in commentsFailed,
                                    commentsHasMore = a.id in commentsHasMore,
                                    onLoadComments = { onLoadComments(a.id) },
                                    onLoadMoreComments = { onLoadMoreComments(a.id) },
                                    showRarity = showRarity,
                                    onClose = { detailId = null; returnFocusId = a.id }
                                )
                            }
                        } }
                    }
                }
            }
        }
    }

}

@Composable
private fun AchievementRow(
    achievement: RaAchievementDetail,
    modifier: Modifier = Modifier,
    showRarity: Boolean = false,
    easiestNext: Boolean = false,
    markedMissed: Boolean = false,
    expanded: Boolean = false,
    onClick: () -> Unit = {}
) {
    com.shelf.launcher.Breadcrumbs.mark("AchievementRow")
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .shelfClickable(RoundedCornerShape(12.dp)) { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val badgeUrl = RaBadges.url(achievement.badgeName)
        if (badgeUrl != null) {
            AsyncImage(
                model = badgeUrl,
                contentDescription = null,
                colorFilter = if (achievement.isUnlocked) null else GreyMatrix,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    // Locked badges are grey rather than hidden, so you can
                    // still see what you're working toward.
                    .alpha(if (achievement.isUnlocked) 1f else 0.5f)
            )
        } else {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(inkTint(0.08f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Filled.EmojiEvents, null, tint = ShelfTheme.textMuted, modifier = Modifier.size(20.dp)) }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    achievement.title ?: "Unknown achievement",
                    color = if (achievement.isUnlocked) ShelfTheme.colors.textPrimary else ShelfTheme.textMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (achievement.isMissable) {
                    Spacer(Modifier.width(6.dp))
                    MissableIcon(markedMissed)
                }
                val pct = achievement.unlockPercent
                if (showRarity && pct != null && pct < 5f) RarityPill("Rare", Color(0xFFB08A2E))
                if (easiestNext) RarityPill("Easiest next", ShelfTheme.accent)
            }
            achievement.description?.let {
                Text(it, color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
            }
            val pct = achievement.unlockPercent
            if (showRarity && pct != null) {
                Text(
                    "Unlocked by ${formatPercent(pct)} of players",
                    color = ShelfTheme.textMuted.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }
        achievement.points?.let {
            Spacer(Modifier.width(8.dp))
            Text("$it pts", color = ShelfTheme.textMuted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(6.dp))
        Text(if (expanded) "▲" else "▼", color = ShelfTheme.textMuted, fontSize = 10.sp)
    }
}

/** Achievements compact hotfix (update 529): the list's folded panels - one open at a time. */
internal enum class AchPanel { FILTER, SORT, VIEW, STATS, SESSION }

/** How long a section takes to open or close (owner: about 150-220 ms); reduced motion / Motion off shorten it (MotionLevel). */
internal const val ACH_FOLD_MS = 180

/** 839: a filter in the bar that is one press away: its words, whether it is the one in use, and what a press does. */
private class AchQuick(val label: String, val on: Boolean, val pick: () -> Unit)

/**
 * The achievement list's control bar. 839 (owner: "can't show locked, unlocked, next"): All / Locked / Unlocked / Next up stand in it,
 * one press each - they were inside a folded "Show" panel. Missable (only for a set that has some), the order, View, Stats and - when
 * the game reported one - Last session each open a small panel under the bar; the open one is lit and shows ▴. What doesn't fit
 * goes onto a second line, always whole (it ran off the side).
 */
@Composable
private fun AchControlBar(
    open: AchPanel?, quick: List<AchQuick>, missableLabel: String?, missableOn: Boolean, sortLabel: String?, hasSession: Boolean, hasStats: Boolean,
    focus: Map<AchPanel, FocusRequester>, onToggle: (AchPanel) -> Unit
) {
    fun chev(p: AchPanel) = if (open == p) " ▴" else " ▾"
    ChipFlow {
        quick.forEach { q -> Chip(q.label, accent = q.on, onClick = q.pick) }
        if (missableLabel != null) Chip(missableLabel + chev(AchPanel.FILTER), accent = missableOn || open == AchPanel.FILTER, modifier = Modifier.focusRequester(focus.getValue(AchPanel.FILTER))) { onToggle(AchPanel.FILTER) }
        if (sortLabel != null) Chip("Order: $sortLabel" + chev(AchPanel.SORT), accent = open == AchPanel.SORT, modifier = Modifier.focusRequester(focus.getValue(AchPanel.SORT))) { onToggle(AchPanel.SORT) }
        Chip("View" + chev(AchPanel.VIEW), accent = open == AchPanel.VIEW, modifier = Modifier.focusRequester(focus.getValue(AchPanel.VIEW))) { onToggle(AchPanel.VIEW) }
        if (hasStats) Chip("Stats" + chev(AchPanel.STATS), accent = open == AchPanel.STATS, modifier = Modifier.focusRequester(focus.getValue(AchPanel.STATS))) { onToggle(AchPanel.STATS) }
        if (hasSession) Chip("Last session" + chev(AchPanel.SESSION), accent = open == AchPanel.SESSION, modifier = Modifier.focusRequester(focus.getValue(AchPanel.SESSION))) { onToggle(AchPanel.SESSION) }
    }
}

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

@Composable
private fun RarityPill(text: String, color: Color) {
    Spacer(Modifier.width(6.dp))
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.35f))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(text, color = ShelfTheme.colors.textPrimary, fontSize = 10.sp)
    }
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
private var lastAchievementFilter: String? = null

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
