package com.shelf.launcher.ui

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.shelf.launcher.LauncherUiState
import com.shelf.launcher.LauncherViewModel
import com.shelf.launcher.data.BiosManager
import com.shelf.launcher.data.CloudSync
import com.shelf.launcher.data.Features
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.PlayMeasure
import com.shelf.launcher.data.PlayReady
import com.shelf.launcher.data.PlaySuggest
import com.shelf.launcher.data.PlaytimeStore
import com.shelf.launcher.data.RommCredentialsStore
import com.shelf.launcher.data.SteamTrophies
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** 910 (Volt IQ): what Voltcap already knows, put together for [PlaySuggest]. Nothing is fetched, nothing leaves the handheld. */
internal object IqFacts {
    private val bios = Mutex()

    /** How long you usually play a game at a time: the middle one of its sessions of five minutes and more, from three on. */
    fun usual(sessions: List<PlaytimeStore.Session>): Map<String, Int> = sessions.filter { it.ms >= 5 * 60_000L }.groupBy { it.key }
        .filterValues { it.size >= 3 }.mapValues { (_, l) -> (l.map { it.ms }.sorted()[l.size / 2] / 60_000L).toInt() }

    /**
     * 955: the hours you gave to every kind of game (IGDB's own names), game by game; only games played for an hour and more count.
     * A kind is yours from five hours on in at least two other games: one long game alone says nothing about a taste.
     */
    class Taste(genres: Map<String, List<String>>, playtime: Map<String, Long>) {
        private val by = HashMap<String, MutableMap<String, Long>>()
        private val most: Long
        init {
            playtime.forEach { (key, ms) -> if (ms >= 3_600_000L) genres[key].orEmpty().distinct().forEach { by.getOrPut(it) { HashMap() }[key] = ms } }
            most = by.values.maxOfOrNull { it.values.sum() } ?: 0L
        }

        fun of(key: String, genres: List<String>): PlaySuggest.Taste? = genres.mapNotNull { k ->
            val others = by[k]?.filterKeys { it != key } ?: return@mapNotNull null
            val ms = others.values.sum()
            if (others.size < 2 || ms < 5 * 3_600_000L) null else PlaySuggest.Taste(k, (ms / 3_600_000L).toInt(), ms.toFloat() / most)
        }.maxByOrNull { it.hours }
    }

    fun taste(state: LauncherUiState) = Taste(state.metadata.mapValues { it.value.genres }, state.playtime)

    fun of(state: LauncherUiState, measured: Map<String, PlayMeasure.Kept>, usual: Map<String, Int>, taste: Taste? = null): (Game) -> PlaySuggest.Facts = { g ->
        val meta = state.metadata[g.stableKey]
        PlaySuggest.Facts(
            drain = PlayMeasure.drain(measured, g), frames = PlayMeasure.frames(measured, g.stableKey), usualMinutes = usual[g.stableKey],
            hours = (meta?.normallyHours ?: meta?.hastilyHours)?.takeIf { it > 0 },
            achievements = g.steamAppId?.let { SteamTrophies.known(it) }?.first?.let { l -> l.count { it.achieved } to l.size },
            online = PlayReady.online(g), offlineUnknown = PlayReady.offlineUnknown(g),
            taste = meta?.genres?.let { taste?.of(g.stableKey, it) }, critics = meta?.criticScore?.takeIf { (meta.criticCount ?: 0) >= 3 } ?: meta?.metacritic
        )
    }

    /** Travel looks for the BIOS files once (their check reads the storage); otherwise only what was found before is said. */
    suspend fun ready(c: Context, state: LauncherUiState, game: Game, emulator: String?, mode: PlaySuggest.Mode): List<PlayReady.Note> = withContext(Dispatchers.IO) {
        if (mode == PlaySuggest.Mode.TRAVEL && BiosManager.last == null) bios.withLock {
            if (BiosManager.last == null) runCatching { BiosManager.check(c, state.games.map { it.platform }.distinct(), state.romRootPath) }
        }
        runCatching { PlayReady.check(c, game, emulator) }.getOrDefault(emptyList())
    }
}

@Composable
internal fun rememberVoltIq(state: LauncherUiState, viewModel: LauncherViewModel, onGetGames: () -> Unit): VoltIq? {
    if (!Features.voltIq.state.value) return null
    val context = LocalContext.current.applicationContext
    val battery = rememberBatteryInfo()
    val measured = remember { PlayMeasure.all(context) }
    val romm = remember { runCatching { RommCredentialsStore(context).load() != null }.getOrDefault(false) }
    val percent = battery.percent.takeIf { !battery.charging }
    return VoltIq(
        pick = { ask, exclude ->
            withContext(Dispatchers.IO) {
                val sessions = PlaytimeStore(context).loadSessions()
                PlaySuggest.pick(
                    state.visibleGames, state.lastPlayedAt, state.playtime, state.favorites,
                    if (state.appearance.playStatus) state.playStatuses else emptyMap(),
                    state.raCompletionById, exclude, ask = ask, facts = IqFacts.of(state, measured, IqFacts.usual(sessions), IqFacts.taste(state))
                )
            }
        },
        ready = { g, mode -> IqFacts.ready(context, state, g, viewModel.emulatorFor(g), mode) },
        battery = percent,
        playLeft = percent?.let { p -> PlayMeasure.average(measured)?.let { d -> "about ${PlaySuggest.timeLabel((p * 60 / d.perHour).toInt())} of play" } },
        sync = if (CloudSync.isActive(context)) { { CloudSync.syncInBackground(context, savesOnly = true); Unit } } else null,
        getGames = if (romm) onGetGames else null
    )
}

/** Settings > Library: Volt IQ and Volt's words, each its own switch. */
@Composable
internal fun VoltIqSettings() {
    ShelfCard {
        SwitchRow(
            Icons.Filled.Casino, "Volt IQ", "\"What should I play?\" asks what you feel like and how long you have, and looks at the battery. Off: three plain picks.",
            Features.voltIq.state.value, { Features.voltIq.value = it }
        )
        if (Features.voltIq.state.value) SwitchRow(
            Icons.Filled.EmojiEmotions, "Volt says a line", "The little battery with a face and its words over the picks",
            Features.voltTalks.state.value, { Features.voltTalks.value = it }
        )
        MutedNote("Battery use is measured on this handheld while you play unplugged with the Battery watcher on. It stays on this handheld.")
    }
}
