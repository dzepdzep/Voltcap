package com.shelf.launcher.ui

import com.shelf.launcher.ui.theme.ShelfTheme
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlaySuggest

/**
 * "What should I play?": three picks from the category you're in, each with why it was picked.
 * A picks one (selects it and opens its details); "Something else" rolls three new ones.
 */
@Composable
internal fun WhatToPlayDialog(
    suggest: (exclude: Set<String>) -> List<PlaySuggest.Pick>,
    onPick: (Game) -> Unit,
    onDismiss: () -> Unit,
    coverFor: (Game) -> String? = { null }
) {
    var shown by remember { mutableStateOf(emptySet<String>()) }
    var picks by remember { mutableStateOf(suggest(emptySet())) }
    ShelfDialog(
        icon = Icons.Filled.Casino,
        title = "What should I play?",
        subtitle = "From the category you're in",
        onDismiss = onDismiss,
        widthFraction = 0.6f,
        footer = {
            Chip("Something else", accent = false) {
                shown = shown + picks.map { it.game.stableKey }
                val next = suggest(shown)
                if (next.isEmpty()) { shown = emptySet(); picks = suggest(emptySet()) } else picks = next
            }
            Chip("Close", onClick = onDismiss)
        }
    ) {
        if (picks.isEmpty()) EmptyState("Nothing to suggest here — everything is finished, dropped or mastered.", icon = androidx.compose.material.icons.Icons.Filled.SportsEsports)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            picks.forEach { p ->
                // (857: each with its own cover - three rows with the same play sign didn't say much about the games.)
                val shape = uiRounded(16.dp)
                Row(Modifier.fillMaxWidth().voltSurface(shape).shelfClickable(shape) { onPick(p.game) }.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatsCover(p.game, coverFor(p.game), 44.dp, 58.dp)
                    Spacer(Modifier.width(4.dp))
                    Column(Modifier.weight(1f)) {
                        FullText(gameDisplayName(p.game.name), color = ShelfTheme.colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, reserve = false)
                        FullText(com.shelf.launcher.data.ConsoleNames.label(p.game.platform), color = ShelfTheme.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, reserve = false)
                        FullText(p.reason, color = ShelfTheme.textMuted, fontSize = 12.sp, maxLines = 2, reserve = false)
                    }
                    Icon(Icons.Filled.PlayArrow, null, tint = ShelfTheme.accent, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
