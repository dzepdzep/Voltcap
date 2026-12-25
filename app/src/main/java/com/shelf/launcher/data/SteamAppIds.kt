package com.shelf.launcher.data

import android.content.Context
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 818 (owner, 23 Dec: "why aren't Steam achievements being loaded even with an ID and developer key - I added the games through
 * DroidDeck"): the Steam AppID of the Steam games that don't come with one. A DroidDeck game reaches Voltcap as a home-screen
 * shortcut or a `.droiddeck` file, so [Game.steamAppId] was always null for it and everything that asks Steam by AppID (its
 * achievements, the unlock watch, the Trophy vault) never asked at all, whatever account was connected.
 *
 * Where the AppID comes from, best first: the one you set; the id DroidDeck's file or shortcut holds (Steam's own AppIDs are
 * 32-bit; a bigger number is Steam's id for a non-Steam game added to it: no AppID, and no guess by name either); the one
 * Steam store entry with exactly the game's title - asked only while a Steam account is connected.
 */
object SteamAppIds {
    private const val PREFS = "steam_app_ids"
    private const val RECHECK_MS = 7L * 24 * 60 * 60 * 1000

    /** What's saved for a game: [id] (0: none), [byHand], and when it was looked up. */
    internal data class Saved(val id: Int, val byHand: Boolean, val at: Long)

    private val _version = MutableStateFlow(0)
    /** Bumps when an AppID was found, set or should be looked for again (the library re-reads). */
    val version: StateFlow<Int> = _version

    /** Asked since the app started without an answer (no connection): not again until [retry]. */
    private val failed = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    @Volatile private var running = false

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    internal fun parseSaved(raw: String?): Saved? {
        val p = raw?.split('|') ?: return null
        if (p.size != 3) return null
        return Saved(p[1].toIntOrNull() ?: return null, p[0] == "hand", p[2].toLongOrNull() ?: 0L)
    }

    private fun save(c: Context, key: String, id: Int, byHand: Boolean) =
        prefs(c).edit().putString(key, "${if (byHand) "hand" else "auto"}|$id|${System.currentTimeMillis()}").apply()

    /** A Steam game handed over by another app (DroidDeck), which may still need its AppID. */
    fun wants(game: Game): Boolean = game.platform == "Steam" && game.sourceType == SourceType.ROM && game.romPath != null

    /** [games] with the AppIDs known so far (no network, no files). */
    fun apply(c: Context, games: List<Game>): List<Game> {
        if (games.none(::wants)) return games
        val p = prefs(c)
        return games.map { g ->
            if (!wants(g)) g else parseSaved(p.getString(g.stableKey, null))?.id?.takeIf { it > 0 }?.let { g.copy(steamAppId = it) } ?: g
        }
    }

    /** What the hand-over itself says: an AppID, "not a Steam game" (0), or null when it says nothing. Reads a small file. */
    internal fun fromHandover(game: Game): Int? {
        val path = game.romPath ?: return null
        if (PinnedShortcuts.isShortcut(game)) return shortcutNumber(path.substringAfter('/'))?.let(::classifyShortcut)
        val id = if (path.endsWith(".droiddeck", ignoreCase = true)) runCatching {
                File(path).takeIf { it.length() in 1..128 }?.readText()?.let(GameClients::droidDeckId)
            }.getOrNull() else null
        return classify(id ?: return null)
    }

    /** Pure: a Steam id as an AppID; 0 for a non-Steam game's 64-bit id. */
    internal fun classify(id: String): Int? = id.toULongOrNull()?.let { if (it in 1uL..Int.MAX_VALUE.toULong()) it.toInt() else 0 }

    /**
     * Pure: [classify] for a shortcut's number. DroidDeck doesn't document its shortcut ids, so a number that could be a counter or a
     * hash says nothing (null: the title decides): the store's games are multiples of 10, and a small one is as likely a row number.
     */
    internal fun classifyShortcut(id: String): Int? {
        val n = id.toULongOrNull() ?: return null
        return when {
            n >= (1uL shl 63) -> 0
            n in 200uL..Int.MAX_VALUE.toULong() && n % 10uL == 0uL -> n.toInt()
            else -> null
        }
    }

    /**
     * Pure: the game id in a shortcut's id - a bare number, or one named as a game's / Steam's ("game_1245620", "steam-app:620",
     * "droiddeck://game/620"). Anything else (a counter, a random id) says nothing: the title decides then.
     */
    internal fun shortcutNumber(id: String): String? =
        Regex("^(?:[A-Za-z:/._-]*(?:game|app|appid|steam)(?:id)?[:/._=-]*)?([1-9][0-9]{1,19})$", RegexOption.IGNORE_CASE).find(id.trim())?.groupValues?.get(1)

    /** Pure: the AppID of the one store result whose title is exactly [title]; null when none, or several, are. */
    internal fun matchStore(title: String, body: String): Int? {
        val want = TitleMatch.normalize(title).replace(" ", "")
        if (want.isEmpty()) return null
        val items = runCatching { JsonParser.parseString(body).asJsonObject.getAsJsonArray("items") }.getOrNull() ?: return null
        return items.mapNotNull { e ->
            val o = e.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val name = o.get("name")?.takeIf { it.isJsonPrimitive }?.asString ?: return@mapNotNull null
            if (TitleMatch.normalize(name).replace(" ", "") != want) null
            else runCatching { o.get("id").asInt }.getOrNull()?.takeIf { it > 0 }
        }.distinct().singleOrNull()
    }

    /** Pure: an AppID typed or pasted (the number, or a store / community link); null when there's none in it. */
    fun parseInput(text: String): Int? {
        val t = text.trim()
        val digits = Regex("/(?:app|apps|stats|run|rungameid)/(\\d+)").find(t)?.groupValues?.get(1) ?: t
        return digits.takeIf { d -> d.isNotEmpty() && d.all { it in '0'..'9' } }?.toLongOrNull()?.takeIf { it in 1..Int.MAX_VALUE }?.toInt()
    }

    /** Your own AppID for [game] (it wins over everything found), or null to go back to finding it. */
    fun setByHand(c: Context, game: Game, id: Int?) {
        if (id == null) prefs(c).edit().remove(game.stableKey).apply() else save(c, game.stableKey, id, byHand = true)
        retry()
    }

    /** Looks again for the games still without one (a Steam account was just connected). */
    fun retry() { failed.clear(); _version.value++ }

    /** Finds the AppIDs still missing among [games]; bumps [version] when there are new ones. */
    suspend fun resolve(c: Context, games: List<Game>) {
        val open = games.filter { wants(it) && it.steamAppId == null && it.stableKey !in failed }
        if (open.isEmpty() || running) return
        running = true
        try {
            val found = withContext(Dispatchers.IO) {
                val connected = SteamAchievements.account(c) != null
                val now = System.currentTimeMillis()
                var n = 0
                for (g in open) {
                    val known = parseSaved(prefs(c).getString(g.stableKey, null))
                    if (known != null && now - known.at < RECHECK_MS) continue
                    val own = fromHandover(g)
                    if (own != null) { save(c, g.stableKey, own, byHand = false); if (own > 0) n++; continue }
                    if (!connected) continue
                    val body = search(g.name)
                    if (body == null) { failed += g.stableKey; continue }
                    val id = matchStore(g.name, body)
                    // (828: typed in while Steam was being asked - yours stays.)
                    if (parseSaved(prefs(c).getString(g.stableKey, null))?.byHand == true) continue
                    save(c, g.stableKey, id ?: 0, byHand = false)
                    if (id != null) n++
                    kotlinx.coroutines.delay(300)
                }
                n
            }
            if (found > 0) _version.value++
        } finally {
            running = false
        }
    }

    /** Steam's store search for [title] (public, no key), or null without an answer. */
    private fun search(title: String): String? = runCatching {
        val term = URLEncoder.encode(title.replace(Regex("[(\\[][^)\\]]*[)\\]]"), " ").trim(), "UTF-8")
        val conn = URL("https://store.steampowered.com/api/storesearch/?term=$term&l=english&cc=US").openConnection() as HttpURLConnection
        conn.connectTimeout = 12_000; conn.readTimeout = 15_000
        conn.setRequestProperty("User-Agent", "Voltcap")
        try {
            if (conn.responseCode !in 200..299) null else conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()
}
