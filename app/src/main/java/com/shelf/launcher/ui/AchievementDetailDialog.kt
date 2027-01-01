package com.shelf.launcher.ui

import androidx.compose.material.icons.filled.PushPin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.RaAchievementDetail
import com.shelf.launcher.data.RaBadges
import com.shelf.launcher.data.RaComment
import com.shelf.launcher.data.RaMatchSource
import com.shelf.launcher.data.ra.RaMatchInfo
import com.shelf.launcher.ui.theme.ShelfTheme

private val MissableAmber = Color(0xFFE0A030)

/** Small icon-only "missable" marker (amber warning) or, once the person marked it, a muted "marked missed" one. */
@Composable
internal fun MissableIcon(markedMissed: Boolean = false, modifier: Modifier = Modifier) {
    if (markedMissed) {
        Icon(
            Icons.Filled.Block, "Marked as missed",
            tint = ShelfTheme.textMuted, modifier = modifier.size(15.dp)
        )
    } else {
        Icon(
            Icons.Filled.Warning, "Missable",
            tint = ShelfTheme.warning, modifier = modifier.size(15.dp)
        )
    }
}

/** Legend for the two icons above (only shown when the list has a missable). Update 144: labels start with a capital. */
@Composable
internal fun MissableLegend() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Warning, null, tint = ShelfTheme.warning, modifier = Modifier.size(13.dp))
        Text(" Missable  ·  ", color = ShelfTheme.textMuted, fontSize = 12.sp)
        Icon(Icons.Filled.Block, null, tint = ShelfTheme.textMuted, modifier = Modifier.size(13.dp))
        Text(" Marked as missed", color = ShelfTheme.textMuted, fontSize = 12.sp)
    }
}

/** Shown only for a title/fallback match: the game file itself wasn't matched. */
@Composable
internal fun RaMatchWarning(info: RaMatchInfo, onFixLink: () -> Unit, selected: Boolean = false) {
    if (info.source != RaMatchSource.TITLE) return
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MissableAmber.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Warning, null, tint = ShelfTheme.warning, modifier = Modifier.padding(top = 2.dp).size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "Linked by title, not by the game file — achievements may belong to a different version (e.g. Gold vs Silver).",
                color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 16.sp
            )
        }
        val matched = listOfNotNull(info.raTitle, info.raConsole).joinToString(" · ")
        if (matched.isNotBlank()) {
            Text("Matched: $matched", color = ShelfTheme.textMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row { Chip("Fix link", accent = selected) { onFixLink() } }
    }
}

/** Unlock times come from RA as "yyyy-MM-dd HH:mm:ss" (UTC); show them in the system locale/zone. */
internal fun achMoment(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return runCatching {
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
        parser.timeZone = java.util.TimeZone.getTimeZone("UTC")
        val date = parser.parse(raw.trim()) ?: return raw
        java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM, java.text.DateFormat.SHORT).format(date)
    }.getOrDefault(raw)
}

internal fun achType(type: String?): String? = when (type?.trim()?.lowercase()) {
    "missable" -> "Missable"
    "progression" -> "Progression"
    "win_condition" -> "Win condition"
    else -> null // standard / unset: nothing to say
}

/** One achievement in full: description, unlock info, rarity, "I missed this" and community comments. */
@Composable
fun AchievementDetailDialog(
    achievement: RaAchievementDetail,
    markedMissed: Boolean,
    onMarkMissed: (Boolean) -> Unit,
    comments: List<RaComment>?,
    commentsLoading: Boolean,
    commentsFailed: Boolean,
    commentsHasMore: Boolean,
    onLoadComments: () -> Unit,
    onLoadMoreComments: () -> Unit,
    matchInfo: RaMatchInfo?,
    showRarity: Boolean,
    onDismiss: () -> Unit
) {
    com.shelf.launcher.Breadcrumbs.mark("AchievementDetailDialog")
    var detailsOpen by remember(achievement.id) { mutableStateOf(false) }
    var commentsOpen by remember(achievement.id) { mutableStateOf(false) }
    ShelfDialog(
        icon = Icons.Filled.EmojiEvents,
        title = achievement.title ?: "Unknown achievement",
        subtitle = achievement.points?.let { countOf(it, "point") },
        onDismiss = onDismiss,
        maxContentHeightFraction = 0.75f,
        layoutAware = true // (Update 497, 1C: the detail / comments window follows the home layout like the list)
    ) {
        // B folds an open section before it closes the window (inside the dialog: its window takes Back before the activity).
        androidx.activity.compose.BackHandler(enabled = detailsOpen || commentsOpen) { if (commentsOpen) commentsOpen = false else detailsOpen = false }
        ShelfCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val badgeUrl = RaBadges.url(achievement.badgeName)
                if (badgeUrl != null) {
                    AsyncImage(
                        model = badgeUrl,
                        contentDescription = null,
                        colorFilter = if (achievement.isUnlocked) null else GreyMatrix,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .alpha(if (achievement.isUnlocked) 1f else 0.4f)
                    )
                } else {
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(winTint(0.08f)))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        achievement.description ?: "No description.",
                        color = ShelfTheme.colors.textPrimary, fontSize = 14.sp, lineHeight = 19.sp
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            // (Achievements compact hotfix: the status stays in view; dates, points, rarity, type and the set fold under Details.)
            Text(if (achievement.isUnlocked) "Unlocked" else "Locked", color = if (achievement.isUnlocked) ShelfTheme.accent else ShelfTheme.textMuted,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            AchFoldHeader("Details", detailsOpen) { detailsOpen = !detailsOpen }
            AchPanelBody(detailsOpen) { Column {
            val soft = achMoment(achievement.dateEarned)
            val hard = achMoment(achievement.dateEarnedHardcore)
            if (!achievement.isUnlocked) {
                DetailLine("Status", "Locked")
            } else {
                DetailLine("Status", "Unlocked")
                if (soft != null) DetailLine(if (achievement.fromSteam) "Date" else "Softcore", soft) // (831: Steam has no softcore)
                if (hard != null) DetailLine("Hardcore", hard)
            }
            achievement.points?.let { DetailLine("Points", "$it") }
            val pct = achievement.unlockPercent
            if (showRarity && pct != null) DetailLine("Rarity", "Unlocked by ${formatRarity(pct)} of players")
            achType(achievement.type)?.let { DetailLine("Type", it) }
            if (matchInfo != null && matchInfo.isVerified) {
                DetailLine("Set", "Verified by file hash")
            }
            } }
        }

        if (achievement.isMissable) {
            Spacer(Modifier.height(10.dp))
            ShelfCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MissableIcon(markedMissed)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            achievement.isUnlocked -> "Missable — you already have this one."
                            markedMissed -> "Missable — you marked this as missed."
                            else -> "Missable — the set author flagged it as easy to lose for good."
                        },
                        color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 16.sp
                    )
                }
                // RetroAchievements can't tell whether it's still obtainable, so this is only ever your own mark.
                if (!achievement.isUnlocked) {
                    Spacer(Modifier.height(8.dp))
                    Row { Chip(if (markedMissed) "Undo" else "I missed this", accent = !markedMissed) { onMarkMissed(!markedMissed) } }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        // (Folded until asked for; fetched when first opened.)
        AchFoldHeader("Community comments", commentsOpen, count = comments?.let { "${it.size}${if (commentsHasMore) "+" else ""}" }) {
            commentsOpen = !commentsOpen
            if (commentsOpen && comments == null && !commentsLoading) onLoadComments()
        }
        AchPanelBody(commentsOpen) { Column {
        when {
            comments == null && commentsLoading -> MutedNote("Loading comments…")
            comments == null && commentsFailed -> {
                MutedNote("Couldn't load comments.")
                Spacer(Modifier.height(6.dp))
                Row { Chip("Retry", accent = false) { onLoadComments() } }
            }
            comments == null -> MutedNote("Loading comments…")
            comments.isEmpty() -> MutedNote("No comments on this one yet.")
            else -> {
                // Newest first, whatever has been loaded so far.
                comments.sortedByDescending { it.Submitted ?: "" }.forEach { c ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(winTint(0.06f))
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            (c.User ?: "Someone") + (c.Submitted?.let(::earnedDay)?.let { "  ·  $it" } ?: ""),
                            color = ShelfTheme.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(cleanComment(c.CommentText.orEmpty()), color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
                if (commentsHasMore) {
                    Spacer(Modifier.height(6.dp))
                    Row {
                        if (commentsLoading) MutedNote("Loading older comments…")
                        else Chip("Load older", accent = false) { onLoadMoreComments() }
                    }
                }
                if (commentsFailed) {
                    Spacer(Modifier.height(4.dp))
                    MutedNote("Couldn't load more — try \"Load older\" again.")
                }
            }
        }
        } }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, color = ShelfTheme.textMuted, fontSize = 12.sp, modifier = Modifier.width(76.dp))
        Text(value, color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
    }
}

private fun formatRarity(p: Float): String = when {
    p <= 0f -> "0 %"
    p < 1f -> "<1 %"
    p < 10f -> String.format(java.util.Locale.getDefault(), "%.1f %%", p)
    else -> "${p.toInt()} %"
}

/**
 * One achievement's details shown right under its row (instead of a popup): unlock dates, rarity,
 * type, the missable mark and the community comments — compact, and every comment reachable with
 * the D-pad so the list scrolls along. Comments run oldest → newest by default (switchable).
 */
@Composable
internal fun AchievementInlineDetail(
    achievement: RaAchievementDetail,
    markedMissed: Boolean,
    onMarkMissed: (Boolean) -> Unit,
    comments: List<RaComment>?,
    commentsLoading: Boolean,
    commentsFailed: Boolean,
    commentsHasMore: Boolean,
    onLoadComments: () -> Unit,
    onLoadMoreComments: () -> Unit,
    showRarity: Boolean,
    onClose: () -> Unit,
    /** RetroAchievements game id: offers "Pin to the in-game overlay" for a locked achievement. */
    raGameId: Int? = null
) {
    // (Achievements compact hotfix, update 529: the comments stay folded until you open them - and only then are they fetched.
    // B closes them before it closes the details.)
    var commentsOpen by remember(achievement.id) { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = commentsOpen) { commentsOpen = false }
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = 50.dp, end = 4.dp, bottom = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(winTint(0.05f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        // Facts on one or two short lines.
        val facts = buildList {
            if (!achievement.isUnlocked) add("Locked")
            else {
                achMoment(achievement.dateEarnedHardcore)?.let { add("Hardcore $it") }
                    ?: achMoment(achievement.dateEarned)?.let { add("Unlocked $it") }
                    ?: add("Unlocked")
            }
            val pct = achievement.unlockPercent
            if (showRarity && pct != null) add("${formatRarity(pct)} of players")
            achType(achievement.type)?.let { add(it) }
        }
        Text(facts.joinToString("  ·  "), color = ShelfTheme.textMuted, fontSize = 11.sp, lineHeight = 15.sp)
        if (raGameId != null && !achievement.isUnlocked) {
            // The one you're working on stays visible in the in-game RetroAchievements overlay.
            val pinned = com.shelf.launcher.data.RaPin.isPinned(raGameId, achievement.id)
            Spacer(Modifier.height(6.dp))
            Chip(if (pinned) "Pinned to the in-game overlay · unpin" else "Pin to the in-game overlay", accent = pinned, icon = Icons.Filled.PushPin) {
                com.shelf.launcher.data.RaPin.toggle(raGameId, achievement.id)
            }
        }
        if (achievement.isMissable && !achievement.isUnlocked) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MissableIcon(markedMissed)
                Spacer(Modifier.width(6.dp))
                Chip(if (markedMissed) "Undo \"missed\"" else "I missed this", accent = false) { onMarkMissed(!markedMissed) }
            }
        }
        // (831: Steam has no comments on an achievement.)
        if (!achievement.fromSteam) {
        Spacer(Modifier.height(6.dp))
        AchFoldHeader("Comments", commentsOpen, count = comments?.let { "${it.size}${if (commentsHasMore) "+" else ""}" }) {
            commentsOpen = !commentsOpen
            if (commentsOpen && comments == null && !commentsLoading) onLoadComments()
        }
        AchPanelBody(commentsOpen) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            Chip(if (commentsNewestFirst.value) "Newest first" else "Oldest first", accent = false) {
                commentsNewestFirst.value = !commentsNewestFirst.value
            }
        }
        Spacer(Modifier.height(4.dp))
        val loadOlder: @Composable () -> Unit = {
            if (commentsHasMore) {
                Spacer(Modifier.height(4.dp))
                Row {
                    if (commentsLoading) MutedNote("Loading older comments…")
                    else Chip("Load older", accent = false) { onLoadMoreComments() }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
        when {
            comments == null && commentsFailed -> Row { Chip("Couldn't load — retry", accent = false) { onLoadComments() } }
            comments == null -> MutedNote("Loading comments…")
            comments.isEmpty() -> MutedNote("No comments on this one yet.")
            else -> {
                // Older pages sit at the top when reading oldest → newest.
                if (!commentsNewestFirst.value) loadOlder()
                sortedComments(comments).forEach { c ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            // Focusable so ▲ ▼ walk through the comments (and the list scrolls with them).
                            .shelfClickable(RoundedCornerShape(8.dp)) { }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            (c.User ?: "Someone") + (c.Submitted?.let(::earnedDay)?.let { "  ·  $it" } ?: ""),
                            color = ShelfTheme.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                        )
                        Text(cleanComment(c.CommentText.orEmpty()), color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, lineHeight = 15.sp)
                    }
                }
                if (commentsNewestFirst.value) loadOlder()
                if (commentsFailed) MutedNote("Couldn't load more — try \"Load older\" again.")
            }
        }
        }
        }
    }
}
