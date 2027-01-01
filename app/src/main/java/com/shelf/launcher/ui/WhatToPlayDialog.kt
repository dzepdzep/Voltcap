package com.shelf.launcher.ui

import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlayReady
import com.shelf.launcher.data.PlaySuggest
import com.shelf.launcher.ui.theme.Ds
import com.shelf.launcher.ui.theme.ShelfTheme

/** 910 (Volt IQ): what the window asks the app for. Null = the three plain picks. */
internal class VoltIq(
    /** Reads what is known about the games (files, sessions, measurements), off the main thread. */
    val pick: suspend (PlaySuggest.Ask, Set<String>) -> List<PlaySuggest.Pick>,
    /** Is it ready to be played ([PlayReady]), off the main thread. */
    val ready: suspend (Game, PlaySuggest.Mode) -> List<PlayReady.Note> = { _, _ -> emptyList() },
    /** Percent left, or null while charging. */
    val battery: Int? = null,
    /** "about 3 h 10 min of play", from what was measured here; null = not measured. */
    val playLeft: String? = null,
    /** Travel: brings the saves up to date, and opens your RomM library (null: not set up). */
    val sync: (() -> Unit)? = null,
    val getGames: (() -> Unit)? = null
)

private val TIMES = listOf(0, 15, 30, 60, 120)

/**
 * "What should I play?": three picks from the category you're in, each with why it was picked.
 * A picks one (selects it and opens its details); "Something else" rolls three new ones.
 *
 * 910 (Volt IQ): L1 / R1 what you feel like, X how long you have, Y something else. The games stay the first thing lit.
 */
@Composable
internal fun WhatToPlayDialog(
    suggest: (exclude: Set<String>) -> List<PlaySuggest.Pick>,
    onPick: (Game) -> Unit,
    onDismiss: () -> Unit,
    coverFor: (Game) -> String? = { null },
    iq: VoltIq? = null
) {
    val modes = PlaySuggest.Mode.values()
    val mode = if (iq == null) PlaySuggest.Mode.ANY else Features.iqMode.state.value
    val minutes = if (iq == null) 0 else Features.iqMinutes.state.value
    val ask = PlaySuggest.Ask(mode, minutes, iq?.battery)
    var shown by remember(mode, minutes) { mutableStateOf(emptySet<String>()) }
    var plain by remember { mutableStateOf(if (iq == null) suggest(emptySet()) else emptyList()) }
    // (null: still looking - the rows keep their room, nothing says "nothing here" too early.)
    var found by remember { mutableStateOf<List<PlaySuggest.Pick>?>(null) }
    var round by remember { mutableIntStateOf(0) }
    if (iq != null) LaunchedEffect(mode, minutes, shown, round) {
        val next = iq.pick(ask, shown)
        if (next.isEmpty() && shown.isNotEmpty()) shown = emptySet() else found = next
    }
    val picks = if (iq == null) plain else found.orEmpty()
    val other = {
        if (iq != null) { val more = shown + picks.map { it.game.stableKey }; if (more == shown) round++ else shown = more }
        else {
            shown = shown + picks.map { it.game.stableKey }
            val next = suggest(shown)
            if (next.isEmpty()) { shown = emptySet(); plain = suggest(emptySet()) } else plain = next
        }
    }
    val setMode = { i: Int -> Features.iqMode.value = modes[i] }
    val nextTime = { Features.iqMinutes.value = TIMES[(TIMES.indexOf(minutes) + 1).mod(TIMES.size)] }
    // (The buttons say their own letter, as on the Achievements page: a line of hints beside them took the games' room at large text. There
    // the ✕ at the top closes, so the foot stays one line.)
    val big = iq != null && bigPageText()
    ShelfDialog(
        icon = Icons.Filled.Casino,
        title = "What should I play?",
        subtitle = if (iq == null) "From the category you're in" else mode.line,
        onDismiss = onDismiss,
        widthFraction = if (iq == null) 0.6f else if (screenSizeDp().width < 720.dp) 0.94f else 0.78f,
        head = if (iq == null) null else { { IqHead(iq, ask, found, nextTime, if (big) onDismiss else null) } },
        onKeys = if (iq == null) null else { e ->
            when {
                tabKey(e, modes.size, mode.ordinal, setMode) -> true
                e.key == Key.ButtonX -> { if (e.type == KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount == 0) nextTime(); true }
                e.key == Key.ButtonY -> { if (e.type == KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount == 0) other(); true }
                else -> false
            }
        },
        footer = {
            if (iq?.sync != null && mode == PlaySuggest.Mode.TRAVEL) Chip("Sync saves", accent = false, onClick = iq.sync)
            if (iq?.getGames != null && mode == PlaySuggest.Mode.TRAVEL) Chip(if (big) "Get games" else "Get games from RomM", accent = false, onClick = iq.getGames)
            if (iq != null) AchKey("Y", "Something else") { other() } else Chip("Something else", accent = false) { other() }
            if (!big) Chip("Close", onClick = onDismiss)
        }
    ) {
        if (iq != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GlyphPill("L1", ShelfTheme.colors.textPrimary); Spacer(Modifier.width(8.dp))
                // (917, D960: with no games below, the light went to the first kind whatever kind you were on: it stays on yours.)
                val mine = remember { FocusRequester() }
                val none = found?.isEmpty() == true
                LaunchedEffect(mode, none) { if (none) repeat(6) { kotlinx.coroutines.delay(60); if (runCatching { mine.requestFocus() }.getOrDefault(false)) return@LaunchedEffect } }
                VoltTabs(modes.map { it.label }, mode.ordinal, Modifier.weight(1f), chosen = Modifier.focusRequester(mine), onSelect = setMode)
                Spacer(Modifier.width(8.dp)); GlyphPill("R1", ShelfTheme.colors.textPrimary)
            }
            Spacer(Modifier.height(8.dp))
        }
        if (picks.isEmpty() && (iq == null || found != null)) EmptyState(
            when {
                mode == PlaySuggest.Mode.ANY -> "Nothing to suggest here — everything is finished, dropped or mastered."
                iq != null && Features.voltTalks.state.value -> "Try another kind above, or another category."
                else -> VoltSays.line(ask, 0, true, 12)
            },
            icon = Icons.Filled.SportsEsports
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            picks.forEachIndexed { i, p -> PickRow(p, coverFor(p.game), iq, mode, if (i == 0 && iq != null) Modifier.initialFocus() else Modifier) { onPick(p.game) } }
        }
    }
}

/** Volt and what it says (or the window's name), the battery, and how long you have: one line, so the three games have the room. */
@Composable
private fun IqHead(iq: VoltIq, ask: PlaySuggest.Ask, found: List<PlaySuggest.Pick>?, nextTime: () -> Unit, onClose: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        val talks = Features.voltTalks.state.value
        val battery = iq.battery?.let { "Battery $it %" + (iq.playLeft?.let { l -> " · $l" } ?: "") } ?: "Charging"
        if (talks) VoltBuddy(iq.battery?.let { it / 100f }, Modifier.size(36.dp, 44.dp))
        else Icon(Icons.Filled.Casino, null, tint = ShelfTheme.accent, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            val measured = found.orEmpty().any { p -> p.plan.any { "battery" in it || "charge" in it } }
            val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
            FullText(if (!talks || found == null) "What should I play?" else VoltSays.line(ask, found.size, measured, hour), color = ShelfTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
            FullText(ask.mode.line + " · " + battery, color = ShelfTheme.textMuted, fontSize = 11.sp, maxLines = 2, reserve = false)
        }
        Spacer(Modifier.width(10.dp))
        AchKey("X", "Time: " + if (ask.minutes == 0) "Any" else PlaySuggest.timeLabel(ask.minutes)) { nextTime() }
        if (onClose != null) { Spacer(Modifier.width(8.dp)); CloseButton(onClose) }
    }
}

@Composable
private fun PickRow(p: PlaySuggest.Pick, cover: String?, iq: VoltIq?, mode: PlaySuggest.Mode, modifier: Modifier, onClick: () -> Unit) {
    // (857: each with its own cover - three rows with the same play sign didn't say much about the games.)
    val shape = uiRounded(16.dp)
    val synced by com.shelf.launcher.data.SyncStatusStore.all.collectAsState()
    var notes by remember(p.game.stableKey, mode) { mutableStateOf(emptyList<PlayReady.Note>()) }
    LaunchedEffect(p.game.stableKey, mode, synced[p.game.stableKey]) { if (iq != null) notes = iq.ready(p.game, mode) }
    Row(modifier.fillMaxWidth().voltSurface(shape).shelfClickable(shape) { onClick() }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        StatsCover(p.game, cover, 44.dp, 58.dp)
        Spacer(Modifier.width(4.dp))
        Column(Modifier.weight(1f)) {
            FullText(gameDisplayName(p.game.name), color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
            FullText(com.shelf.launcher.data.ConsoleNames.label(p.game.platform), color = ShelfTheme.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, reserve = false)
            FullText((listOf(p.reason) + p.more).joinToString(" · "), color = ShelfTheme.colors.textPrimary, fontSize = 12.sp, maxLines = 2, reserve = false)
            if (p.plan.isNotEmpty()) FullText(p.plan.joinToString(" · "), color = ShelfTheme.textMuted, fontSize = 11.sp, maxLines = 3, reserve = false)
            p.warn?.let { NoteLine(Icons.Filled.Warning, it, Ds.warning) }
            // What stands in the way is always said; that all is well only when it was asked for.
            notes.filter { it.level != PlayReady.Level.GOOD || mode == PlaySuggest.Mode.TRAVEL }.forEach { n ->
                NoteLine(if (n.level == PlayReady.Level.GOOD) Icons.Filled.CheckCircle else Icons.Filled.Warning, n.text, when (n.level) {
                    PlayReady.Level.GOOD -> Ds.success; PlayReady.Level.CARE -> Ds.warning; PlayReady.Level.STOP -> Ds.danger
                })
            }
        }
        Icon(Icons.Filled.PlayArrow, null, tint = ShelfTheme.accent, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun NoteLine(icon: ImageVector, text: String, tint: androidx.compose.ui.graphics.Color) {
    Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        FullText(text, color = ShelfTheme.colors.textPrimary, fontSize = 11.sp, maxLines = 3, reserve = false)
    }
}
