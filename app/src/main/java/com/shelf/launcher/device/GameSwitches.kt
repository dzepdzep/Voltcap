package com.shelf.launcher.device

import android.content.Context
import org.json.JSONObject

/** What a game (or every game of a console) sets on the handheld while it runs; null = left alone. */
data class GameSwitch(
    /** "XBOX" / "NINTENDO": the handheld's own button layout. */
    val buttons: String? = null,
    /** The screen's refresh rate, Hz. */
    val refreshHz: Int? = null,
    /** The 80 % charge limit on / off. */
    val chargeLimit: Boolean? = null
) {
    val any: Boolean get() = buttons != null || refreshHz != null || chargeLimit != null
}

/** Prefs "game_switches" (this handheld only): one entry per game (its stableKey), app ("pkg:...") or console ("plat:..."). */
class GameSwitchStore(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    init { if (!prefs.contains(ENTRIES)) save(fromProfiles(app)) }

    fun all(): Map<String, GameSwitch> = runCatching { read(JSONObject(prefs.getString(ENTRIES, "{}") ?: "{}")) }.getOrDefault(emptyMap())
    fun get(key: String): GameSwitch? = all()[key]
    fun put(key: String, s: GameSwitch?) = save(all().toMutableMap().also { if (s == null) it.remove(key) else it[key] = s })

    /** The one a game uses: its own, else its app's, else its console's - the whole entry, never mixed. */
    fun pick(gameKey: String, packageName: String?, platform: String?): GameSwitch? {
        val m = all()
        return m[gameKey] ?: packageName?.let { m["pkg:$it"] } ?: platform?.takeIf { it.isNotBlank() }?.let { m["plat:$it"] }
    }

    private fun save(m: Map<String, GameSwitch>) {
        val o = JSONObject()
        m.forEach { (k, s) -> o.put(k, JSONObject().apply { s.buttons?.let { put("buttons", it) }; s.refreshHz?.let { put("hz", it) }; s.chargeLimit?.let { put("limit", it) } }) }
        prefs.edit().putString(ENTRIES, o.toString()).apply()
    }

    private fun read(o: JSONObject): Map<String, GameSwitch> = o.keys().asSequence().associateWith { k ->
        val e = o.getJSONObject(k)
        GameSwitch(
            e.optString("buttons").takeIf { it == "XBOX" || it == "NINTENDO" }, e.optInt("hz").takeIf { it > 0 }, if (e.has("limit")) e.getBoolean("limit") else null
        )
    }

    companion object {
        private const val PREFS = "game_switches"
        private const val ENTRIES = "entries"

        /**
         * 905: these three stood in the old performance profiles (prefs "tuner", "per_game"); what was set there is taken over once. An entry
         * without any of them comes along only where an app or a console sets something: it kept that game out of it, and still does.
         */
        internal fun fromProfiles(app: Context): Map<String, GameSwitch> = runCatching {
            val old = app.getSharedPreferences("tuner", Context.MODE_PRIVATE)
            val o = JSONObject(old.getString("per_game", null) ?: return@runCatching emptyMap())
            val consoles = old.getBoolean("console_profiles", true)
            val m = o.keys().asSequence().filter { consoles || !it.startsWith("plat:") }.associateWith { k ->
                val e = o.getJSONObject(k)
                GameSwitch(
                    e.optString("buttonLayout").takeIf { it == "XBOX" || it == "NINTENDO" }, e.optInt("refreshHz").takeIf { it > 0 },
                    if (e.has("chargeLimit") && !e.isNull("chargeLimit")) e.getBoolean("chargeLimit") else null
                )
            }
            val shared = m.any { (k, s) -> s.any && (k.startsWith("pkg:") || k.startsWith("plat:")) }
            m.filter { (_, s) -> s.any || shared }
        }.getOrDefault(emptyMap())
    }
}

/**
 * Sets a game's [GameSwitch] when it starts and puts everything back when you return to Voltcap.
 *
 * What to put back is also saved to disk ("game_extras", internal): Android often closes Voltcap while
 * a heavy game runs, and the buttons used to stay on the game's layout (Xbox / Retro) afterwards.
 */
object GameSwitches {
    private const val PREFS = "game_extras"
    private data class Saved(val hz: Float?, val xbox: Boolean?, val limit: Boolean?)
    @Volatile private var saved: Saved? = null

    /** The game that runs (to set a change made while it does). */
    private class Running(val key: String, val pkg: String?, val platform: String?)
    @Volatile private var running: Running? = null

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** What the running game's entry set (to tell Voltcap's own writes from changes made in Android's shade). */
    @Volatile private var appliedHz: Int? = null
    @Volatile private var appliedXbox: Boolean? = null

    /** A game starts. Blocking. */
    @Synchronized
    fun onGameLaunch(context: Context, key: String, packageName: String?, platform: String?) {
        running = Running(key, packageName, platform)
        GameSwitchStore(context).pick(key, packageName, platform)?.let { apply(context, it) }
    }

    /** Back in Voltcap (also after Voltcap was closed in between). Blocking. */
    @Synchronized
    fun onGameEnded(context: Context) { running = null; restore(context) }

    /** An entry was changed: at once, if it is the running game's. */
    fun changed(context: Context) {
        val app = context.applicationContext
        val r = running ?: return
        Thread {
            runCatching {
                synchronized(this) {
                    if (running !== r) return@synchronized
                    restore(app)
                    GameSwitchStore(app).pick(r.key, r.pkg, r.platform)?.let { apply(app, it) }
                }
            }
        }.start()
    }

    /**
     * Android's shade (or the handheld's own tile) changed the refresh rate or the button layout while a
     * game runs with its own: that's the player's choice now, so it isn't undone when the game ends.
     * Blocking (a root read for the button layout).
     */
    fun onSystemChange(context: Context, key: String) {
        val s = saved ?: load(context) ?: return
        when (key) {
            "peak_refresh_rate", "min_refresh_rate" -> {
                val want = appliedHz ?: return
                // The screen takes a moment to switch (also after Voltcap's own change): look once it has.
                Thread.sleep(1_500L)
                if (appliedHz != want) return
                val now = Math.round(DeviceControls.currentRefreshRate(context))
                if (s.hz != null && kotlin.math.abs(now - want) > 1) update(context, s.copy(hz = null))
            }
            "flip_button_layout" -> {
                val want = appliedXbox ?: return
                val now = DeviceControls.controllerIsXbox() ?: return
                if (s.xbox != null && now != want) update(context, s.copy(xbox = null))
            }
        }
    }

    private fun update(context: Context, s: Saved) {
        saved = s
        store(context, s)
    }

    private fun apply(context: Context, p: GameSwitch) {
        if (!p.any) return
        runCatching {
            // A game started straight after another: keep the values from before the first one.
            val earlier = saved ?: load(context)
            val prevHz = if (p.refreshHz != null) earlier?.hz ?: DeviceControls.currentRefreshRate(context) else earlier?.hz
            val prevXbox = if (p.buttons != null) earlier?.xbox ?: DeviceControls.controllerIsXbox() else earlier?.xbox
            val prevLimit = if (p.chargeLimit != null) earlier?.limit ?: ChargeLimiter.isOn(context) else earlier?.limit
            update(context, Saved(prevHz, prevXbox, prevLimit))
            appliedHz = p.refreshHz
            appliedXbox = p.buttons?.let { it == "XBOX" }
            p.refreshHz?.let { DeviceControls.setRefreshRate(it.toFloat()) }
            p.buttons?.let { DeviceControls.setControllerXbox(it == "XBOX") }
            p.chargeLimit?.let { want -> if (ChargeLimiter.isOn(context) != want) ChargeLimiter.toggle(context) }
        }
    }

    private fun restore(context: Context) {
        val s = saved ?: load(context) ?: return
        saved = null
        appliedHz = null
        appliedXbox = null
        prefs(context).edit().clear().apply()
        runCatching {
            s.hz?.let { DeviceControls.setRefreshRate(it) }
            s.xbox?.let { DeviceControls.setControllerXbox(it) }
            s.limit?.let { want -> if (ChargeLimiter.isOn(context) != want) ChargeLimiter.toggle(context) }
        }
    }

    private fun store(context: Context, s: Saved) {
        prefs(context).edit()
            .putBoolean("pending", true)
            .putFloat("hz", s.hz ?: -1f)
            .putString("xbox", s.xbox?.let { if (it) "1" else "0" } ?: "")
            .putString("limit", s.limit?.let { if (it) "1" else "0" } ?: "")
            .commit()
    }

    private fun load(context: Context): Saved? {
        val p = prefs(context)
        if (!p.getBoolean("pending", false)) return null
        fun flag(k: String) = when (p.getString(k, "")) { "1" -> true; "0" -> false; else -> null }
        return Saved(p.getFloat("hz", -1f).takeIf { it > 0f }, flag("xbox"), flag("limit"))
    }
}
