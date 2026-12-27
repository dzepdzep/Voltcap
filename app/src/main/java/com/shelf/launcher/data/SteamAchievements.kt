package com.shelf.launcher.data

import android.content.Context
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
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

    /**
     * 818: a game's achievements, and what stood in the way ([problem] PRIVATE with a list: its unlocks couldn't be read).
     * 839: [percentsLate] = the list is here before the shares of players ([percentsOf] waits for them).
     * 852 (D752): [otherWay] = you have a key, but the list is the public page's: it writes the achievements' names differently.
     */
    data class Lookup(val list: List<Achievement>, val problem: Problem? = null, val percentsLate: Boolean = false, val otherWay: Boolean = false)

    /** 818: the HTTP code of the last answer on this thread (0: none), for [connect]'s words. */
    private val lastCode = ThreadLocal<Int>()

    /** 839: one answer: its HTTP code (0: none came), the page, and where it points to (a redirect that wasn't followed). */
    internal class Reply(val code: Int, val body: String? = null, val location: String? = null) {
        /** No answer, too many questions, or Steam's own trouble: worth asking again. */
        val silent: Boolean get() = code == 0 || code == 429 || code >= 500
    }

    /** 839: how Steam is asked - (address, follow redirects). The tests put their own answers here. */
    @Volatile internal var http: (String, Boolean) -> Reply = ::overHttp

    private fun overHttp(url: String, follow: Boolean): Reply = runCatching {
        val conn = URL(url).openConnection() as HttpURLConnection
        // (839: they were 12 s and 15 s, one question after another: a slow answer held the page for half a minute.)
        conn.connectTimeout = 6_000; conn.readTimeout = 10_000
        conn.instanceFollowRedirects = follow
        conn.setRequestProperty("Accept-Language", "en")
        try {
            val code = conn.responseCode
            Reply(code, if (code in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else null, conn.getHeaderField("Location"))
        } finally {
            conn.disconnect()
        }
    }.getOrElse { Reply(0) }

    /** 839: asks once more, a moment later, when nothing came or Steam was busy. */
    private suspend fun ask(url: String, follow: Boolean = true): Reply {
        val first = http(url, follow)
        if (!first.silent) return first
        delay(RETRY_MS)
        return http(url, follow)
    }

    private fun Reply.json(): JsonObject? = body?.let { b -> runCatching { JsonParser.parseString(b).asJsonObject }.getOrNull() }

    private const val RETRY_MS = 700L
    /** How long a list waits for the shares of players; later they come after it. */
    private const val PERCENT_WAIT_MS = 1_500L
    private const val PERCENT_TTL_MS = 24L * 60 * 60_000L

    private fun get(url: String): JsonObject? = http(url, true).also { lastCode.set(it.code) }.json()

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    /** A Steam Community page as text (they follow redirects to the profile's own address). */
    private fun getText(url: String): String? = http(url, true).also { lastCode.set(it.code) }.body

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

    private suspend fun forGameOrThrow(context: Context, appId: Int, percents: Boolean = true): List<Achievement>? =
        lookupOrThrow(context, appId, percents).let { if (it.list.isNotEmpty() || it.problem == Problem.NO_ACHIEVEMENTS) it.list else null }

    /** 818: [forGame] with the reason when there's nothing to show - the achievements window says which it is. */
    suspend fun lookup(context: Context, appId: Int): Lookup = withContext(Dispatchers.IO) {
        runCatching { lookupOrThrow(context, appId, percents = true) }.getOrElse { Lookup(emptyList(), Problem.NO_ANSWER) }
    }

    private suspend fun lookupOrThrow(context: Context, appId: Int, percents: Boolean): Lookup {
        val a = account(context) ?: return Lookup(emptyList(), Problem.NOT_CONNECTED)
        val found = lookupFor(a, appId, percents)
        // (852, D752: not from the page that stood in for the Web API - under its spelling every old unlock was a new one, and again on the way back.)
        if (found.list.isNotEmpty() && found.problem == null && !found.otherWay) noteSeen(context, appId, found.list)
        return found
    }

    /** 839: everything a game's list needs, asked at the same time (it was one question after another). */
    internal suspend fun lookupFor(a: Account, appId: Int, percents: Boolean): Lookup = coroutineScope {
        if (percents) startPercents(appId)
        val found = if (a.keyless) keyless(a, appId) else withKey(a, appId).let { keyed ->
            // (839: a refused key, or a Web API that says nothing, still leaves the public pages.)
            if (keyed.problem == Problem.KEY_REFUSED || keyed.problem == Problem.NO_ANSWER) keyless(a, appId).takeIf { it.problem == null }?.copy(otherWay = true) ?: keyed
            else keyed
        }
        if (!percents || found.list.isEmpty()) return@coroutineScope found
        val shares = withTimeoutOrNull(PERCENT_WAIT_MS) { startPercents(appId).await() }
        found.copy(list = withPercents(found.list, shares.orEmpty()), percentsLate = shares == null)
    }

    private suspend fun withKey(a: Account, appId: Int): Lookup = coroutineScope {
        val schemaAsk = async { ask("https://api.steampowered.com/ISteamUserStats/GetSchemaForGame/v2/?key=${enc(a.apiKey)}&appid=$appId&l=english") }
        val playerAsk = async { ask("https://api.steampowered.com/ISteamUserStats/GetPlayerAchievements/v1/?key=${enc(a.apiKey)}&steamid=${a.steamId}&appid=$appId") }
        val answer = schemaAsk.await()
        val game = answer.json() ?: return@coroutineScope Lookup(
            emptyList(), when (answer.code) { 401, 403 -> Problem.KEY_REFUSED; 400, 404 -> Problem.NO_ACHIEVEMENTS; else -> Problem.NO_ANSWER }
        ).also { playerAsk.cancel() }
        val schema = game.getAsJsonObject("game")?.getAsJsonObject("availableGameStats")?.getAsJsonArray("achievements")
            ?: return@coroutineScope Lookup(emptyList(), Problem.NO_ACHIEVEMENTS).also { playerAsk.cancel() }
        val said = playerAsk.await()
        val player = said.json()?.getAsJsonObject("playerstats")?.getAsJsonArray("achievements")
        // (Steam answers 403 "Profile is not public" while Game details is private: the list then shows with nothing unlocked.)
        val hidden = player == null && said.code == 403
        // (831: no answer at this moment is no answer - the list used to come up with everything locked and not a word.)
        val silent = player == null && said.silent
        val mine: Map<String, Pair<Boolean, Long>> = player?.associate { e ->
            val o = e.asJsonObject
            val got: Boolean = o.get("achieved").asInt == 1
            val at: Long = (o.get("unlocktime")?.asLong ?: 0L) * 1000L
            o.get("apiname").asString to Pair(got, at)
        }.orEmpty()
        val list = schema.mapIndexed { i, e ->
            val o = e.asJsonObject
            val id = o.get("name").asString
            val (got, at) = mine[id] ?: Pair(false, 0L)
            Achievement(
                id, o.get("displayName")?.asString ?: id, o.get("description")?.asString.orEmpty(),
                o.get("icon")?.asString, o.get("icongray")?.asString, got, at, null, order = i
            )
        }
        Lookup(newestFirst(list), if (hidden) Problem.PRIVATE else if (silent) Problem.NO_ANSWER else null)
    }

    private fun newestFirst(list: List<Achievement>) =
        list.sortedWith(compareByDescending<Achievement> { it.achieved }.thenByDescending { it.unlockedAt })

    /**
     * 831: what is new since the last look (AchievementSeen, as for RetroAchievements) - only from an answer that really holds your
     * unlocks: a private or failed one has everything locked, and the next good one would make every old unlock new.
     */
    private fun noteSeen(context: Context, appId: Int, list: List<Achievement>) {
        if (list.isEmpty()) return
        val ids = detailIds(list.map { it.id })
        AchievementSeen.observe(context, AchievementSeen.keySteam(appId), list.filter { it.achieved }.map { ids.getValue(it.id) }.toSet(), list.size)
    }

    /** Global unlock rates (public, no key needed), asked for once a day per game: names in lower case → percent. */
    private class Percents(val at: Long, val ask: Deferred<Map<String, Float>?>)
    private val percentAsks = java.util.concurrent.ConcurrentHashMap<Int, Percents>()
    private val percentScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun startPercents(appId: Int): Deferred<Map<String, Float>?> {
        val now = System.currentTimeMillis()
        return percentAsks.compute(appId) { _, had ->
            // (One that got no answer is asked again the next time.)
            val failed = had != null && had.ask.isCompleted && runCatching { had.ask.getCompleted() }.getOrNull() == null
            if (had != null && !failed && now - had.at < PERCENT_TTL_MS) had
            else Percents(now, percentScope.async { runCatching { globalPercents(appId) }.getOrNull() })
        }!!.ask
    }

    /** 839: the shares of players that weren't there with the list ([Lookup.percentsLate]), once they are; null when Steam doesn't give them. */
    suspend fun percentsOf(appId: Int): Map<String, Float>? = runCatching { startPercents(appId).await() }.getOrNull()

    internal fun forgetPercents() = percentAsks.clear()

    private suspend fun globalPercents(appId: Int): Map<String, Float>? =
        ask("https://api.steampowered.com/ISteamUserStats/GetGlobalAchievementPercentagesForApp/v0002/?gameid=$appId").json()
            ?.getAsJsonObject("achievementpercentages")?.getAsJsonArray("achievements")
            ?.associate { e -> val o = e.asJsonObject; o.get("name").asString.lowercase() to o.get("percent").asFloat }

    /**
     * 839: [shares] put on [list]. The public pages write an achievement's name in lower case, the shares as the game does
     * ("ACH_BOSS"): they never met, so without a key no game had them - and no "Next up". Pure.
     */
    fun withPercents(list: List<Achievement>, shares: Map<String, Float>): List<Achievement> =
        if (shares.isEmpty()) list else list.map { a -> shares[a.id.lowercase()]?.let { a.copy(percent = it) } ?: a }

    /** 839: the same for a list already on the screen ([asDetails]' shape). Pure. */
    fun detailsWithPercents(details: List<RaAchievementDetail>, list: List<Achievement>, shares: Map<String, Float>): List<RaAchievementDetail> {
        val ids = detailIds(list.map { it.id })
        val byId = list.mapNotNull { a -> shares[a.id.lowercase()]?.let { ids.getValue(a.id) to it } }.toMap()
        return details.map { d -> byId[d.id]?.let { d.copy(unlockPercent = it) } ?: d }
    }

    /**
     * No key: the game's public stats page (`/stats/<appid>/achievements/?xml=1`).
     * 839: a game whose stats page has a name of its own (Portal 2, Team Fortress 2) sends you there - and drops the `xml=1` on the
     * way, so what came back was a web page and the game counted as private. The name is taken from there and asked for properly.
     */
    private suspend fun keyless(a: Account, appId: Int): Lookup {
        fun page(name: String) = "https://steamcommunity.com/profiles/${a.steamId}/stats/$name/achievements/?xml=1&l=english"
        var r = ask(page(appId.toString()), follow = false)
        if (r.code in 300..399) {
            val name = r.location?.let { statsPageName(it) }
            r = when {
                name == null -> return Lookup(emptyList(), Problem.NO_ACHIEVEMENTS) // (sent back to the profile: the game has none)
                name == appId.toString() -> ask(r.location!!.let { if ("xml=1" in it) it else it + (if ('?' in it) "&" else "?") + "xml=1&l=english" })
                else -> ask(page(enc(name)))
            }
        }
        val xml = r.body ?: return Lookup(emptyList(), if (r.silent) Problem.NO_ANSWER else Problem.PRIVATE)
        return parsePage(xml)
    }

    /** ".../id/you/stats/Portal2?tab=achievements" → "Portal2"; null when it isn't a game's stats page. Pure. */
    internal fun statsPageName(location: String): String? =
        Regex("/stats/(?:appid/)?([^/?#]+)").find(location)?.groupValues?.get(1)?.takeIf { it.isNotBlank() }

    /**
     * Each <achievement> has closed="1" when unlocked, iconClosed (colour) / iconOpen (grey), name, apiname, description and
     * unlockTimestamp. 839: a page that isn't public says so in it (it counted as "no achievements"). Pure.
     */
    internal fun parsePage(xml: String): Lookup {
        if (!xml.contains("<playerstats")) return Lookup(emptyList(), Problem.PRIVATE)
        val list = Regex("<achievement\\b([^>]*)>(.*?)</achievement>", RegexOption.DOT_MATCHES_ALL).findAll(xml).mapIndexed { i, m ->
            val attrs = m.groupValues[1]
            val body = m.groupValues[2]
            val apiName = tag(body, "apiname").orEmpty()
            val got = Regex("closed\\s*=\\s*\"1\"").containsMatchIn(attrs)
            val at = (tag(body, "unlockTimestamp")?.toLongOrNull() ?: 0L) * 1000L
            Achievement(
                apiName.ifBlank { tag(body, "name").orEmpty() }, tag(body, "name") ?: apiName, tag(body, "description").orEmpty(),
                tag(body, "iconClosed"), tag(body, "iconOpen"), got, at, null, order = i
            )
        }.toList()
        val privacy = tag(xml, "privacyState")
        return when {
            list.isNotEmpty() -> Lookup(newestFirst(list))
            privacy != null && privacy != "public" -> Lookup(emptyList(), Problem.PRIVATE)
            else -> Lookup(emptyList(), Problem.NO_ACHIEVEMENTS)
        }
    }
}
