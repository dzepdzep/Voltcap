package com.shelf.launcher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.RaBadges
import com.shelf.launcher.data.SteamAchievements
import com.shelf.launcher.data.SteamTrophies
import com.shelf.launcher.museum.Exhibit
import com.shelf.launcher.museum.MuseumContent
import com.shelf.launcher.museum.MuseumLedger
import com.shelf.launcher.museum.PictureFrom

/** Settings › Museum asks for it from inside its own window. */
internal object MuseumDoor {
    var ask by mutableStateOf(false)
    var shut by mutableStateOf(false)
}

/** 911: a Steam game seen at 100 % is written down for the museum (the Trophy vault forgets it with the next start). */
@Composable
internal fun MuseumKeeper(state: LauncherUiState) {
    if (!Features.museum.state.value) return
    val context = LocalContext.current
    val found = SteamTrophies.mastered.value
    val games = state.games
    LaunchedEffect(found) {
        if (found.isNotEmpty()) kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { MuseumLedger.note(context) { id -> games.firstOrNull { it.steamAppId == id }?.name } }
        }
    }
}

/** What there is to show, from what Voltcap already knows (your account's list, Steam's games seen at 100 %, your covers and play time). */
@Composable
internal fun MuseumHost(
    state: LauncherUiState, onRefresh: () -> Unit, onAchievements: (Game) -> Unit, onLook: (Game) -> Unit, onPlay: (Game) -> Unit, onDismiss: () -> Unit, onConsole: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val steamFound = SteamTrophies.mastered.value
    var steam by remember { mutableStateOf<List<MuseumLedger.Done>?>(null) }
    var account by remember { mutableStateOf(state.raCompletionById.isNotEmpty()) }
    LaunchedEffect(Unit) {
        onRefresh()
        val played = state.games.filter { it.steamAppId != null }.sortedByDescending { state.lastPlayedAt[it.stableKey] ?: 0L }.mapNotNull { it.steamAppId }.take(8)
        runCatching { SteamTrophies.refresh(context, played) }
    }
    LaunchedEffect(steamFound) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { MuseumLedger.note(context) { id -> state.games.firstOrNull { it.steamAppId == id }?.name } }
            val l = runCatching { MuseumLedger.load(context) }.getOrDefault(emptyList())
            val signed = state.raUsername != null || SteamAchievements.account(context) != null
            steam = l; account = signed || state.raCompletionById.isNotEmpty()
        }
    }
    // (A few milliseconds of reading: the page opens with its rooms, not with an empty one that fills.)
    val done = steam ?: return
    val made = TestHooks.museum.intValue
    val mastered = remember(state.raCompletionById, done, state.games, made) { if (made > 0) madeUp(state.games, made) else MuseumContent.masteries(state.raCompletionById.values, done, state.games, TrophyShelf::raTime) }
    // 955: the wings, from what Voltcap measured and you marked on this handheld.
    val exhibits = remember(mastered, state.playtime, state.playStatuses, state.appearance.playStatus) {
        val label = com.shelf.launcher.data.ConsoleNames::label
        // (QA: made-up hours and marks as well, so the test app has every room.)
        val own = state.games.filter { it.sourceType != com.shelf.launcher.data.SourceType.APP }
        val time = if (made > 0) own.take(10).withIndex().associate { (i, g) -> g.stableKey to (70L - i * 7) * 3_600_000L } else state.playtime
        val marks = if (made > 0) own.drop(own.size / 2).take(5).associate { it.stableKey to com.shelf.launcher.data.StatusEntry(com.shelf.launcher.data.PlayStatus.FINISHED, 1_766_000_000_000L) }
        else if (state.appearance.playStatus) state.playStatuses else emptyMap()
        mastered + MuseumContent.played(state.games, time, state.lastPlayedAt, label) +
            MuseumContent.finished(state.games, marks, state.raCompletionById, if (made > 0) emptyList() else mastered, TrophyShelf::raTime, label) +
            MuseumContent.consoles(state.games, state.playtime, label)
    }
    val nothing = remember(state.raCompletionById, account) { MuseumContent.nothing(account, state.raCompletionById.isNotEmpty() || steamFound.isNotEmpty(), MuseumContent.closest(state.raCompletionById.values)) }
    val show = MuseumShow(
        exhibits, nothing,
        picture = { e -> picture(state, e) },
        facts = { e -> facts(state, e) },
        onAchievements = { e -> (e.game ?: e.raId?.let { raStandIn(it, state.raCompletionById[it]) })?.let(onAchievements) },
        onLook = onLook, onPlay = onPlay, onConsole = onConsole
    )
    MuseumScreen(show, onDismiss)
}

/** QA only: masteries that never happened, for a test app without an account ([TestHooks.museum]). */
private fun madeUp(games: List<Game>, n: Int): List<Exhibit> = games.filter { it.sourceType != com.shelf.launcher.data.SourceType.APP }.let { l ->
    if (l.isEmpty()) emptyList() else (0 until n).map { i ->
        val g = l[i % l.size]
        Exhibit("ra:${900_000 + i}", g.name, g.platform, 1_766_000_000_000L - i * 41L * 86_400_000L, 20 + i, 20 + i, null, g.takeIf { i % 5 != 4 })
    }
}

private fun picture(state: LauncherUiState, e: Exhibit): PictureFrom? {
    if (e.kind == com.shelf.launcher.museum.RoomKind.CONSOLES) return com.shelf.launcher.data.ConsoleArt.model(e.console)?.let { PictureFrom(it, false) }
    val key = e.game?.stableKey
    (key?.let { state.artOverrides[it]?.cover ?: state.art[it]?.gridUrl })?.let { return PictureFrom(it, false) }
    return RaBadges.mediaUrl(e.icon)?.let { PictureFrom(it, true) }
}

private fun facts(state: LauncherUiState, e: Exhibit): List<Pair<String, String>> {
    if (e.kind == com.shelf.launcher.museum.RoomKind.CONSOLES) {
        // (955: of that console's games; the same name the exhibit has.)
        val own = state.games.filter { it.sourceType != com.shelf.launcher.data.SourceType.APP && com.shelf.launcher.data.ConsoleNames.label(it.platform) == e.title }
        return listOfNotNull(
            own.maxByOrNull { state.playtime[it.stableKey] ?: 0L }?.takeIf { (state.playtime[it.stableKey] ?: 0L) >= 60_000L }?.let { "Most played" to gameDisplayName(it.name) },
            own.mapNotNull { state.lastPlayedAt[it.stableKey] }.maxOrNull()?.let { "Last played" to lastPlayedLabel(it) },
            own.count { it.stableKey in state.favorites }.takeIf { it > 0 }?.let { "Favorites" to "$it" }
        )
    }
    val key = e.game?.stableKey ?: return emptyList()
    val last = state.lastPlayedAt[key]
    return listOfNotNull(
        state.playtime[key]?.takeIf { it > 0L && e.kind != com.shelf.launcher.museum.RoomKind.PLAYED }?.let { "Played here" to stylePlaytime(it) },
        last?.let { "Last played" to lastPlayedLabel(it) },
        // (A mastery says it already.)
        e.game?.raGameId?.takeIf { e.kind != com.shelf.launcher.museum.RoomKind.MASTERY }?.let { state.raCompletionById[it] }?.let { c ->
            val all = c.MaxPossible ?: 0; if (all > 0) "Achievements" to "${maxOf(c.NumAwarded ?: 0, c.NumAwardedHardcore ?: 0)} of $all" else null
        }
    )
}

/** Settings › Achievements › Volt Museum. */
@Composable
internal fun MuseumSettings() {
    ShelfCard {
        SwitchRow(
            Icons.Filled.AccountBalance, "Volt Museum", "A small museum you walk through: every game you mastered, the ones you played most and finished, and your consoles. Off: it is offered nowhere.",
            Features.museum.state.value, { Features.museum.value = it }
        )
        if (Features.museum.state.value) {
            ChipFlow { Chip("Walk in") { MuseumDoor.ask = true } }
            MutedNote("Also under Achievements, and as a shortcut in the L1 panel. It draws only while it is open.")
        }
    }
    if (Features.museum.state.value) MuseumLook()
}
