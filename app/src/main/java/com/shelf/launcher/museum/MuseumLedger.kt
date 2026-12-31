package com.shelf.launcher.museum

import android.content.Context
import com.shelf.launcher.data.SteamAchievements
import com.shelf.launcher.data.SteamTrophies
import org.json.JSONArray
import org.json.JSONObject

/**
 * 911: the Steam games Voltcap saw at 100 %, with the day of the last achievement. Steam can't be asked for "everything I finished", and the
 * Trophy vault only knows the games looked at since the start, so what it finds is written down here (per Steam account).
 */
object MuseumLedger {
    data class Done(val appId: Int, val at: Long, val total: Int, val name: String)

    private const val FILE = "museum_steam"

    fun load(c: Context): List<Done> { val a = account(c) ?: return emptyList(); return read(prefs(c).getString(a, null)) }

    /** Takes over what the Trophy vault holds now; a game that got new achievements and isn't complete any more leaves the list. */
    fun note(c: Context, name: (Int) -> String?) {
        val account = account(c) ?: return
        val before = load(c)
        val now = merge(before, SteamTrophies.mastered.value.map { m -> Done(m.appId, m.at, SteamTrophies.known(m.appId)?.first?.size ?: 0, name(m.appId).orEmpty()) }) { id ->
            SteamTrophies.known(id)?.first?.let { l -> l.isNotEmpty() && l.any { !it.achieved } } == true
        }
        if (now != before) prefs(c).edit().putString(account, write(now)).apply()
    }

    /** Pure. */
    internal fun merge(before: List<Done>, found: List<Done>, broken: (Int) -> Boolean): List<Done> {
        val all = before.associateBy { it.appId }.toMutableMap()
        found.filter { it.total > 0 }.forEach { f -> all[f.appId] = f.copy(name = f.name.ifBlank { all[f.appId]?.name.orEmpty() }) }
        return all.values.filterNot { broken(it.appId) }.sortedByDescending { it.at }
    }

    internal fun write(l: List<Done>): String = JSONArray().apply { l.forEach { put(JSONObject().put("a", it.appId).put("t", it.at).put("n", it.total).put("s", it.name)) } }.toString()

    internal fun read(s: String?): List<Done> = runCatching {
        val a = JSONArray(s ?: return emptyList())
        (0 until a.length()).map { i -> a.getJSONObject(i).let { Done(it.getInt("a"), it.getLong("t"), it.optInt("n"), it.optString("s")) } }
    }.getOrDefault(emptyList())

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private fun account(c: Context): String? = SteamAchievements.account(c)?.toString()?.hashCode()?.toString()
}
