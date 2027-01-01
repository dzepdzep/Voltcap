package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.shelf.launcher.data.Game
import com.shelf.launcher.data.SteamAchievements
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.launch

/**
 * Your picture (status bar, Profile): RetroAchievements' [raUrl] or, when chosen under Accounts › Steam, your
 * Steam profile picture (RetroAchievements' when Steam has none saved).
 */
@Composable
internal fun profilePictureUrl(raUrl: String?): String? {
    val steam = com.shelf.launcher.data.SteamAchievements.avatarUrl.value
    // (Update 332: the playing profile's picture — its own, Steam's, its RetroAchievements one, or none: its initial.)
    val context = LocalContext.current
    com.shelf.launcher.data.Profiles.ensure(context)
    val p = com.shelf.launcher.data.Profiles.active()
    val stamp = com.shelf.launcher.data.Profiles.pictureStamp.value
    when (p?.picture) {
        com.shelf.launcher.data.Profiles.Picture.OWN ->
            com.shelf.launcher.data.Profiles.pictureFile(context, p.id).takeIf { it.isFile }?.let { return "file://${it.absolutePath}#$stamp" }
        com.shelf.launcher.data.Profiles.Picture.STEAM -> return steam ?: raUrl
        com.shelf.launcher.data.Profiles.Picture.INITIAL -> return null
        else -> Unit
    }
    val useSteam = com.shelf.launcher.data.Features.avatarSource.state.value == com.shelf.launcher.data.Features.Avatar.STEAM
    return if (useSteam && steam != null) steam else raUrl
}

/** Why a Steam Web API key helps (shown where it can be added). */
private const val STEAM_KEY_WHY =
    "Optional. With a key, new unlocks show up faster (Steam's public pages can be a few minutes behind) and " +
        "your recently played games are read more reliably. Get one free at steamcommunity.com/dev/apikey — any domain name works."

/** Settings › Accounts: Steam achievements — just your public profile, or with a Web API key as well. */
@Composable
internal fun SteamAccountCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var account by remember { mutableStateOf(SteamAchievements.account(context)) }
    SteamAccountState.connected = account != null
    var key by remember { mutableStateOf("") }
    var profile by remember { mutableStateOf("") }
    var note by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var withKey by remember { mutableStateOf(false) }
    fun connect(k: String, p: String) {
        busy = true
        scope.launch {
            val err = SteamAchievements.connect(context, k, p)
            busy = false
            if (err == null) {
                account = SteamAchievements.account(context); note = null; key = ""; withKey = false
                com.shelf.launcher.data.SteamAppIds.retry() // (818: DroidDeck's games can be looked up at Steam now)
            } else note = err
        }
    }
    SettingsHeading("Steam achievements")
    ShelfCard {
        val a = account
        if (a != null) {
            MutedNote(
                "Connected (SteamID ${a.steamId}" + (if (a.keyless) ", through your public profile" else ", with your Web API key") +
                    "). Steam games show their achievements in the details window and the Trophy vault."
            )
            Spacer(Modifier.height(8.dp))
            if (a.keyless && withKey) {
                MutedNote(STEAM_KEY_WHY)
                Spacer(Modifier.height(6.dp))
                ShelfTextField(key, { key = it.trim() }, "Web API key", password = true)
                Spacer(Modifier.height(8.dp))
            }
            // Which picture is yours in the status bar and on the Profile page.
            val pic = com.shelf.launcher.data.Features.avatarSource.state.value
            MutedNote("Profile picture (status bar and Profile):")
            Spacer(Modifier.height(4.dp))
            ChipFlow {
                com.shelf.launcher.data.Features.Avatar.values().forEach { opt ->
                    Chip(opt.label, accent = pic == opt) {
                        com.shelf.launcher.data.Features.avatarSource.value = opt
                        if (opt == com.shelf.launcher.data.Features.Avatar.STEAM) scope.launch { SteamAchievements.refreshAvatar(context) }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            note?.let { MutedNote(it); Spacer(Modifier.height(6.dp)) }
            ChipFlow {
                if (a.keyless) {
                    if (!withKey) Chip("Add a Web API key (optional)", accent = false) { withKey = true; note = null }
                    else Chip(if (busy) "Checking…" else "Save key", enabled = !busy && key.isNotBlank()) { connect(key, a.steamId) }
                } else {
                    Chip(if (busy) "Checking…" else "Remove the key", accent = false, enabled = !busy) { connect("", a.steamId) }
                }
                Chip("Disconnect", accent = false) { SteamAchievements.clear(context); account = null; note = null }
            }
        } else {
            MutedNote(
                "No key needed: in Steam › Edit profile › Privacy settings, set \"My profile\" and \"Game details\" to Public, " +
                    "then enter your profile name, link or SteamID64."
            )
            Spacer(Modifier.height(8.dp))
            ShelfTextField(profile, { profile = it }, "Profile name, link or SteamID64")
            Spacer(Modifier.height(8.dp))
            if (withKey) {
                MutedNote(STEAM_KEY_WHY)
                Spacer(Modifier.height(6.dp))
                ShelfTextField(key, { key = it.trim() }, "Web API key", password = true)
                Spacer(Modifier.height(8.dp))
            }
            note?.let { MutedNote(it); Spacer(Modifier.height(6.dp)) }
            ChipFlow {
                Chip(if (busy) "Checking…" else "Connect", enabled = !busy && profile.isNotBlank()) { connect(if (withKey) key else "", profile) }
                if (!withKey) Chip("Use a Web API key (optional)", accent = false) { withKey = true }
                else Chip("Without a key", accent = false) { withKey = false; key = "" }
            }
        }
    }
}

/**
 * A Steam game's achievements. 831: the page every other game has ([AchievementListDialog]: its views, filters, orders, new-unlock
 * stage), with the game's AppID to set or change (a DroidDeck game) - it was a plain list of its own before.
 */
@Composable
internal fun SteamAchievementsDialog(
    game: Game,
    achievements: List<com.shelf.launcher.data.RaAchievementDetail>,
    loading: Boolean,
    /** What stood in the way of (fresh) achievements, null when nothing did. */
    note: String?,
    showRarity: Boolean = true,
    onRetry: () -> Unit = {},
    onOpenHub: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // (818: a DroidDeck game's AppID may be found, or set below, while this is open - the library's own copy has it then.)
    val idVersion by com.shelf.launcher.data.SteamAppIds.version.collectAsState()
    val known = remember(idVersion, game) { com.shelf.launcher.data.SteamAppIds.apply(context, listOf(game)).first() }
    var relink by remember { mutableStateOf(false) }
    val connected = SteamAccountState.connected
    if (known.steamAppId == null || relink) ShelfDialog(
        icon = Icons.Filled.EmojiEvents, title = "Steam achievements", subtitle = gameDisplayName(game.name), onDismiss = { if (relink) relink = false else onDismiss() }, widthFraction = 0.8f
    ) { SteamAppIdEntry(game, known.steamAppId) { relink = false } }
    else AchievementListDialog(
        game = known, achievements = achievements,
        // (Not asked yet - the first moment - counts as loading, not as "none".)
        isLoading = achievements.isEmpty() && connected && (loading || note == null),
        onDismiss = onDismiss, showRarity = showRarity, refreshNote = note.takeIf { achievements.isNotEmpty() }, onRetry = onRetry, onOpenHub = onOpenHub,
        title = "Steam achievements",
        emptyText = if (connected) note ?: steamProblemText(null) else steamProblemText(SteamAchievements.Problem.NOT_CONNECTED),
        emptyAction = if (connected) null else ({ SettingsGoChip("Connect Steam", "Accounts", "Steam achievements", Modifier.initialFocus(), onDismiss) }),
        tools = {
            if (connected && achievements.isEmpty() && !loading && note != null) Chip("Try again", accent = false) { onRetry() }
            if (com.shelf.launcher.data.SteamAppIds.wants(game)) Chip("AppID ${known.steamAppId}", accent = false) { relink = true }
        }
    )
}

/** 818: what stood in the way of a game's Steam achievements, and what to do about it. */
internal fun steamProblemText(p: SteamAchievements.Problem?): String = when (p) {
    SteamAchievements.Problem.NOT_CONNECTED -> "Connect your Steam account to see this game's achievements here (Settings › Accounts › Steam achievements)."
    SteamAchievements.Problem.NO_ANSWER -> "Steam didn't answer. Check your connection and open this again."
    SteamAchievements.Problem.KEY_REFUSED -> "Steam refused the Web API key. Save it again, or remove it, under Settings › Accounts › Steam achievements."
    SteamAchievements.Problem.PRIVATE -> "Steam won't share your unlocks for this game. In Steam › Edit profile › Privacy settings, set \"My profile\" and \"Game details\" to Public."
    SteamAchievements.Problem.NO_ACHIEVEMENTS, null -> "Steam has no achievements for this game."
}

/** 818: a game from another app (DroidDeck) whose Steam AppID isn't known, or is the wrong one: set it here. */
@Composable
private fun SteamAppIdEntry(game: Game, current: Int?, onDone: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf(current?.toString().orEmpty()) }
    val id = com.shelf.launcher.data.SteamAppIds.parseInput(text)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!SteamAccountState.connected) MutedNote(steamProblemText(SteamAchievements.Problem.NOT_CONNECTED))
        MutedNote(
            (if (current == null) "Voltcap doesn't know which Steam game this is yet. " else "") +
                "Enter its Steam AppID, or paste its store page link (store.steampowered.com/app/620 is Portal 2, AppID 620)."
        )
        ShelfTextField(text, { text = it }, "Steam AppID or store link")
        ChipFlow {
            Chip("Save AppID", enabled = id != null) {
                com.shelf.launcher.data.SteamAppIds.setByHand(context, game, id); onDone()
            }
            if (current != null) Chip("Find it automatically", accent = false) {
                com.shelf.launcher.data.SteamAppIds.setByHand(context, game, null); onDone()
            }
        }
    }
}

/** Whether a Steam account is connected (read once per process; updated by the card). */
internal object SteamAccountState {
    @Volatile var connected: Boolean = false
    fun init(context: android.content.Context) { connected = SteamAchievements.account(context) != null }
}
