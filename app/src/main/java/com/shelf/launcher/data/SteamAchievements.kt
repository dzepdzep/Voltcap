package com.shelf.launcher.data

import android.content.Context
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Steam achievements. Two ways in:
 * - Just your profile (no key): read from your public Steam Community pages (`?xml=1`). Your profile and
 *   its game details must be public.
 * - With a Steam Web API key (steamcommunity.com/dev/apikey) as well: the Web API, for when the public
 *   pages don't answer. Game details still have to be public.
 */
object SteamAchievements {
    /** [apiKey] blank = no key: the public profile pages are used. */
    data class Account(val apiKey: String, val steamId: String) {
        val keyless: Boolean get() = apiKey.isBlank()
    }

    data class Achievement(
        val id: String,
        val name: String,
        val description: String,
        val icon: String?,
        val iconGray: String?,
        val achieved: Boolean,
        val unlockedAt: Long,
        /** Share of all players who have it (Steam's global stats), when Steam gives it. */
        val percent: Float? = null,
        /** Its place in the game's own list. */
        val order: Int = 0
    )

    /** 831: bumps when the account was connected, changed or disconnected (lists of the old one are dropped then). */
    val accountVersion = kotlinx.coroutines.flow.MutableStateFlow(0)

    /** An unlock Steam gave no date for: unlocked, with nothing where the date stands; sorts before every date, so it is never "the latest". */
    private const val NO_DATE = ""

    /**
     * 831: a game's Steam achievements as every achievement page draws them (the RetroAchievements list's own shape): the same IDs
     * each time - negative, so they never meet one of RetroAchievements' -, times in UTC like theirs, no points. Pure.
     */
    fun asDetails(list: List<Achievement>): List<RaAchievementDetail> {
        val utc = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
        val ids = detailIds(list.map { it.id })
        return list.sortedBy { it.order }.map { a ->
            RaAchievementDetail(
                id = ids.getValue(a.id), title = a.name, description = a.description.ifBlank { null }, points = null,
                badgeName = a.icon ?: a.iconGray, type = null,
                dateEarned = if (!a.achieved) null else if (a.unlockedAt > 0) utc.format(java.util.Date(a.unlockedAt)) else NO_DATE,
                dateEarnedHardcore = null, unlockPercent = a.percent, displayOrder = a.order
            )
        }
    }

    /** Steam's names as numbers below zero; two names that fall on the same one are told apart in name order. Pure. */
    internal fun detailIds(names: List<String>): Map<String, Int> {
        val used = HashSet<Int>()
        return names.distinct().sorted().associateWith { n ->
            var id = -1 - (n.hashCode() and 0x3fffffff)
            while (!used.add(id)) id--
            id
        }
    }

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences("steam_account", Context.MODE_PRIVATE)

    /** Your Steam profile picture (saved when connecting, refreshed at start), or null. Compose state. */
    val avatarUrl = androidx.compose.runtime.mutableStateOf<String?>(null)

    /** Reads the saved picture into [avatarUrl] (call once at start). */
    fun loadAvatar(context: Context) { avatarUrl.value = prefs(context).getString("avatar", null) }

    private fun saveAvatar(context: Context, url: String?) {
        if (url.isNullOrBlank()) return
        prefs(context).edit().putString("avatar", url).apply()
        avatarUrl.value = url
    }

    /** Fetches the current profile picture again (it may have changed on Steam). */
    suspend fun refreshAvatar(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val a = account(context) ?: return@runCatching
            val url = if (a.keyless) getText("https://steamcommunity.com/profiles/${a.steamId}/?xml=1")?.let { tag(it, "avatarFull") }
            else get("https://api.steampowered.com/ISteamUser/GetPlayerSummaries/v2/?key=${enc(a.apiKey)}&steamids=${a.steamId}")
                ?.getAsJsonObject("response")?.getAsJsonArray("players")?.firstOrNull()?.asJsonObject?.get("avatarfull")?.asString
            saveAvatar(context, url)
        }
    }

    fun account(context: Context): Account? {
        val p = prefs(context)
        val key = p.getString("key", null) ?: return null
        val id = p.getString("id", null) ?: return null
        return Account(key, id)
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
        avatarUrl.value = null
        SteamTrophies.clear()
        accountVersion.value++
    }

    /** 818: why a game's list is empty, as far as Steam says. */
    enum class Problem { NOT_CONNECTED, NO_ANSWER, KEY_REFUSED, PRIVATE, NO_ACHIEVEMENTS }

    /** 818: a game's achievements, and what stood in the way ([problem] PRIVATE with a list: its unlocks couldn't be read). */
    data class Lookup(val list: List<Achievement>, val problem: Problem? = null)

    /** 818: the HTTP code of the last answer on this thread (0: none), for [lookup]. */
    private val lastCode = ThreadLocal<Int>()

    private fun get(url: String): JsonObject? = runCatching {
        lastCode.set(0)
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 12_000; conn.readTimeout = 15_000
        try {
            lastCode.set(conn.responseCode)
            if (conn.responseCode !in 200..299) return@runCatching null
            JsonParser.parseString(conn.inputStream.bufferedReader().use { it.readText() }).asJsonObject
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    /** A Steam Community page as text (they follow redirects to the profile's own address). */
    private fun getText(url: String): String? = runCatching {
        lastCode.set(0)
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 12_000; conn.readTimeout = 15_000
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("Accept-Language", "en")
        try {
            lastCode.set(conn.responseCode)
            if (conn.responseCode !in 200..299) return@runCatching null
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    /** The text of the first <[tag]> in [xml] (CDATA unwrapped), or null. */
    private fun tag(xml: String, tag: String): String? =
        Regex("<$tag>\\s*(?:<!\\[CDATA\\[)?(.*?)(?:]]>)?\\s*</$tag>", RegexOption.DOT_MATCHES_ALL).find(xml)?.groupValues?.get(1)?.trim()

    /** Checks the key, turns a profile name into a SteamID64 and saves both; an error message or null. */
    suspend fun connect(context: Context, apiKey: String, profile: String): String? = withContext(Dispatchers.IO) {
        val before = account(context)
        runCatching { connectOrThrow(context, apiKey, profile) }.getOrElse { "Steam's answer couldn't be read — try again." }
            .also { if (it == null && account(context) != before) accountVersion.value++ }
    }

    private fun connectOrThrow(context: Context, apiKey: String, profile: String): String? {
        val key = apiKey.trim()
        var id = profile.trim().removeSuffix("/").substringAfterLast("/")
        if (id.isBlank()) return "Enter your profile name, link or SteamID64."
        if (key.isEmpty()) return connectKeyless(context, id)
        if (key.length < 20) return "That doesn't look like a Steam Web API key."
        if (!id.matches(Regex("\\d{17}"))) {
            val r = get("https://api.steampowered.com/ISteamUser/ResolveVanityURL/v1/?key=${enc(key)}&vanityurl=${enc(id)}")
                ?: return noAnswer()
            val resp = r.getAsJsonObject("response")
            id = resp?.get("steamid")?.asString ?: return "No Steam profile called \"$id\"."
        }
        val check = get("https://api.steampowered.com/ISteamUser/GetPlayerSummaries/v2/?key=${enc(key)}&steamids=$id")
            ?: return noAnswer()
        val players = check.getAsJsonObject("response")?.getAsJsonArray("players")
        if (players == null || players.size() == 0) return "Profile not found."
        prefs(context).edit().putString("key", key).putString("id", id).apply()
        saveAvatar(context, players[0].asJsonObject.get("avatarfull")?.asString)
        return null
    }

    /** 837 (D644): "Steam refused the key" was said without a connection too. */
    private fun noAnswer(): String =
        if (lastCode.get().let { it == 400 || it == 401 || it == 403 }) "Steam refused the key — check it." else "Steam didn't answer — check the connection and try again."

    /** No key: finds the profile on its public page and checks it's public. */
    private fun connectKeyless(context: Context, name: String): String? {
        val url = if (name.matches(Regex("\\d{17}"))) "https://steamcommunity.com/profiles/$name/?xml=1"
        else "https://steamcommunity.com/id/${enc(name)}/?xml=1"
        val xml = getText(url) ?: return "Steam didn't answer — check your connection and try again."
        val id = tag(xml, "steamID64")?.takeIf { it.matches(Regex("\\d{17}")) }
            ?: return "No Steam profile called \"$name\". Try the link from your profile page, or your SteamID64."
        val privacy = tag(xml, "privacyState")
        if (privacy != null && privacy != "public") {
            return "That profile isn't public. In Steam › Edit profile › Privacy settings, set \"My profile\" and \"Game details\" to Public — or add a Web API key."
        }
        prefs(context).edit().putString("key", "").putString("id", id).apply()
        saveAvatar(context, tag(xml, "avatarFull"))
        return null
    }

    /** Achievements for [appId], unlocked first (newest first), then the rest; null when Steam won't say. */
    suspend fun forGame(context: Context, appId: Int, percents: Boolean = true): List<Achievement>? = withContext(Dispatchers.IO) {
        // An answer in an unexpected shape (a field missing or null) means "Steam won't say", never a crash.
        runCatching { forGameOrThrow(context, appId, percents) }.getOrNull()
    }

    /**
     * AppIDs of the games played lately (the last two weeks), most recent first: the Web API with a key,
     * otherwise the public profile page's "recently played" list. Empty when Steam won't say.
     */
    suspend fun recentlyPlayed(context: Context): List<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val a = account(context) ?: return@runCatching emptyList<Int>()
            if (!a.keyless) {
                get("https://api.steampowered.com/IPlayerService/GetRecentlyPlayedGames/v1/?key=${enc(a.apiKey)}&steamid=${a.steamId}&count=8")
                    ?.getAsJsonObject("response")?.getAsJsonArray("games")
                    ?.mapNotNull { it.asJsonObject.get("appid")?.asInt }.orEmpty()
            } else {
                val xml = getText("https://steamcommunity.com/profiles/${a.steamId}/?xml=1") ?: return@runCatching emptyList<Int>()
                val section = Regex("<mostPlayedGames>(.*?)</mostPlayedGames>", RegexOption.DOT_MATCHES_ALL).find(xml)?.groupValues?.get(1)
                    ?: return@runCatching emptyList<Int>()
                Regex("<mostPlayedGame>(.*?)</mostPlayedGame>", RegexOption.DOT_MATCHES_ALL).findAll(section).mapNotNull { m ->
                    val g = m.groupValues[1]
                    Regex("/app/(\\d+)").find(tag(g, "gameLink").orEmpty())?.groupValues?.get(1)?.toIntOrNull()
                        ?: Regex("/apps/(\\d+)/").find(g)?.groupValues?.get(1)?.toIntOrNull()
                }.distinct().toList()
            }
        }.getOrNull().orEmpty()
    }

    private fun forGameOrThrow(context: Context, appId: Int, percents: Boolean = true): List<Achievement>? =
        lookupOrThrow(context, appId, percents).let { if (it.list.isNotEmpty() || it.problem == Problem.NO_ACHIEVEMENTS) it.list else null }

    /** 818: [forGame] with the reason when there's nothing to show - the achievements window says which it is. */
    suspend fun lookup(context: Context, appId: Int): Lookup = withContext(Dispatchers.IO) {
        runCatching { lookupOrThrow(context, appId, percents = true) }.getOrElse { Lookup(emptyList(), Problem.NO_ANSWER) }
    }

    private fun lookupOrThrow(context: Context, appId: Int, percents: Boolean): Lookup {
        val a = account(context) ?: return Lookup(emptyList(), Problem.NOT_CONNECTED)
        if (a.keyless) {
            val list = forGameKeyless(a, appId, percents)
            return when {
                list == null -> Lookup(emptyList(), if (lastCode.get() == 0) Problem.NO_ANSWER else Problem.PRIVATE)
                list.isEmpty() -> Lookup(list, Problem.NO_ACHIEVEMENTS)
                else -> Lookup(list).also { noteSeen(context, appId, list) }
            }
        }
        val answer = get("https://api.steampowered.com/ISteamUserStats/GetSchemaForGame/v2/?key=${enc(a.apiKey)}&appid=$appId&l=english")
            ?: return Lookup(emptyList(), when (lastCode.get()) { 401, 403 -> Problem.KEY_REFUSED; 400, 404 -> Problem.NO_ACHIEVEMENTS; else -> Problem.NO_ANSWER })
        val schema = answer.getAsJsonObject("game")?.getAsJsonObject("availableGameStats")?.getAsJsonArray("achievements")
            ?: return Lookup(emptyList(), Problem.NO_ACHIEVEMENTS)
        val player = get("https://api.steampowered.com/ISteamUserStats/GetPlayerAchievements/v1/?key=${enc(a.apiKey)}&steamid=${a.steamId}&appid=$appId")
            ?.getAsJsonObject("playerstats")?.getAsJsonArray("achievements")
        // (Steam answers 403 "Profile is not public" while Game details is private: the list then shows with nothing unlocked.)
        val hidden = player == null && lastCode.get() == 403
        // (831: no answer at this moment is no answer - the list used to come up with everything locked and not a word.)
        val silent = player == null && lastCode.get().let { it == 0 || it == 429 || it >= 500 }
        val mine: Map<String, Pair<Boolean, Long>> = player?.associate { e ->
            val o = e.asJsonObject
            val got: Boolean = o.get("achieved").asInt == 1
            val at: Long = (o.get("unlocktime")?.asLong ?: 0L) * 1000L
            o.get("apiname").asString to Pair(got, at)
        }.orEmpty()
        val global: Map<String, Float> = if (percents) globalPercents(appId) else emptyMap()
        val list = schema.mapIndexed { i, e ->
            val o = e.asJsonObject
            val id = o.get("name").asString
            val (got, at) = mine[id] ?: Pair(false, 0L)
            Achievement(
                id, o.get("displayName")?.asString ?: id, o.get("description")?.asString.orEmpty(),
                o.get("icon")?.asString, o.get("icongray")?.asString, got, at, global[id], order = i
            )
        }.sortedWith(compareByDescending<Achievement> { it.achieved }.thenByDescending { it.unlockedAt })
        if (player != null) noteSeen(context, appId, list)
        return Lookup(list, if (hidden) Problem.PRIVATE else if (silent) Problem.NO_ANSWER else null)
    }

    /**
     * 831: what is new since the last look (AchievementSeen, as for RetroAchievements) - only from an answer that really holds your
     * unlocks: a private or failed one has everything locked, and the next good one would make every old unlock new.
     */
    private fun noteSeen(context: Context, appId: Int, list: List<Achievement>) {
        if (list.isEmpty()) return
        val ids = detailIds(list.map { it.id })
        AchievementSeen.observe(context, AchievementSeen.keySteam(appId), list.filter { it.achieved }.map { ids.getValue(it.id) }.toSet(), list.size)
    }

    /** Global unlock rates (public, no key needed); missing → no percentages. */
    private fun globalPercents(appId: Int): Map<String, Float> = runCatching {
        get("https://api.steampowered.com/ISteamUserStats/GetGlobalAchievementPercentagesForApp/v0002/?gameid=$appId")
            ?.getAsJsonObject("achievementpercentages")?.getAsJsonArray("achievements")
            ?.associate { e -> val o = e.asJsonObject; o.get("name").asString to o.get("percent").asFloat }
    }.getOrNull().orEmpty()

    /**
     * No key: the game's public stats page (`/stats/<appid>/achievements/?xml=1`). Each <achievement> has
     * closed="1" when unlocked, iconClosed (colour) / iconOpen (grey), name, apiname, description and
     * unlockTimestamp. Null when the page isn't there (private profile, no stats page for the game).
     */
    private fun forGameKeyless(a: Account, appId: Int, percents: Boolean = true): List<Achievement>? {
        val xml = getText("https://steamcommunity.com/profiles/${a.steamId}/stats/$appId/achievements/?xml=1&l=english") ?: return null
        if (!xml.contains("<playerstats")) return null
        val global = if (percents) globalPercents(appId) else emptyMap()
        return Regex("<achievement\\b([^>]*)>(.*?)</achievement>", RegexOption.DOT_MATCHES_ALL).findAll(xml).mapIndexed { i, m ->
            val attrs = m.groupValues[1]
            val body = m.groupValues[2]
            val apiName = tag(body, "apiname").orEmpty()
            val got = Regex("closed\\s*=\\s*\"1\"").containsMatchIn(attrs)
            val at = (tag(body, "unlockTimestamp")?.toLongOrNull() ?: 0L) * 1000L
            Achievement(
                apiName.ifBlank { tag(body, "name").orEmpty() }, tag(body, "name") ?: apiName, tag(body, "description").orEmpty(),
                tag(body, "iconClosed"), tag(body, "iconOpen"), got, at, global[apiName] ?: global[apiName.lowercase()], order = i
            )
        }.toList().sortedWith(compareByDescending<Achievement> { it.achieved }.thenByDescending { it.unlockedAt })
    }
}
