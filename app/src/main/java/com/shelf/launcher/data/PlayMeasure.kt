package com.shelf.launcher.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 910 (Volt IQ): what each game really cost on THIS handheld: the battery it used and, when Voltcap's overlay was counting them, its
 * frames. Only measured, never guessed:
 *  - a session counts when the handheld was unplugged from start to end, Voltcap was awake to see it (the battery watcher's
 *    once-a-minute look, [tick]) and the game was really in front for nearly all of it;
 *  - a number is given only from [ENOUGH_MIN] minutes and [ENOUGH_DROP] percent on ([drain]).
 * Prefs "play_measure": this handheld only (SettingsScopes), never synced - another handheld uses another amount.
 */
object PlayMeasure {
    private const val PREFS = "play_measure"
    private const val KEY_GAMES = "games"
    private const val KEY_OPEN = "open"
    const val ENOUGH_MIN = 20.0
    const val ENOUGH_DROP = 2.0
    private const val MAX_GAMES = 400
    /** A session this short says nothing about the battery. */
    private const val MIN_SESSION_MIN = 5.0
    /** The share of a session Voltcap must have seen with the game in front. */
    private const val SEEN = 0.8

    /** One game's measurements, added up. [platform]: for a console's average. */
    data class Kept(
        val platform: String = "", val minutes: Double = 0.0, val drop: Double = 0.0, val sessions: Int = 0,
        val fpsSum: Double = 0.0, val fpsCount: Int = 0, val at: Long = 0L
    )

    /** The session running now, as kept while the game is in front (Voltcap may be killed meanwhile). */
    data class Open(
        val key: String = "", val platform: String = "", val at: Long = 0L, val level: Float = -1f, val charge: Long = 0L,
        val plugged: Boolean = false, val ticks: Int = 0, val fpsSum: Double = 0.0, val fpsCount: Int = 0
    )

    /** What the battery says now: percent, µAh left (0 = unknown), and whether a charger is in. */
    data class Battery(val level: Float, val charge: Long, val plugged: Boolean)

    enum class From { GAME, CONSOLE, GAMES }

    /** Percent of the battery an hour of play uses here, and what that was measured from. */
    data class Drain(val perHour: Double, val from: From, val minutes: Double)

    /** The frames a game showed here on average, over how many looks. */
    data class Frames(val average: Double, val looks: Int)

    private val gson = Gson()
    private val gamesType = object : TypeToken<Map<String, Kept>>() {}.type
    private val lock = Any()

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun all(c: Context): Map<String, Kept> = prefs(c).getString(KEY_GAMES, null)
        ?.let { runCatching { gson.fromJson<Map<String, Kept>>(it, gamesType) }.getOrNull() } ?: emptyMap()

    private fun open(c: Context): Open? = prefs(c).getString(KEY_OPEN, null)?.let { runCatching { gson.fromJson(it, Open::class.java) }.getOrNull() }?.takeIf { it.key.isNotEmpty() }
    private fun put(c: Context, o: Open?) { prefs(c).edit().apply { if (o == null) remove(KEY_OPEN) else putString(KEY_OPEN, gson.toJson(o)) }.apply() }

    fun battery(c: Context): Battery {
        val i = runCatching { c.applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) }.getOrNull()
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = (i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100).coerceAtLeast(1)
        val plugged = (i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val charge = runCatching { (c.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager)?.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER) }.getOrNull()
        return Battery(if (level < 0) -1f else level * 100f / scale, charge?.takeIf { it > 0 } ?: 0L, plugged)
    }

    @Volatile private var watching = false

    /** A charger put in for a minute between two looks counts too (the battery watcher starts this). */
    fun watchCharger(c: Context) {
        if (watching) return
        watching = true
        val app = c.applicationContext
        runCatching {
            app.registerReceiver(object : BroadcastReceiver() {
                override fun onReceive(x: Context, i: Intent) { runCatching { synchronized(lock) { open(app)?.let { put(app, it.copy(plugged = true)) } } } }
            }, IntentFilter(Intent.ACTION_POWER_CONNECTED))
        }
    }

    /** A game was started from Voltcap. */
    fun begin(c: Context, game: Game, at: Long = System.currentTimeMillis(), b: Battery = battery(c)) = synchronized(lock) {
        put(c, if (Features.batteryWatch.value && b.level >= 0f) Open(game.stableKey, game.platform, at, b.level, b.charge, b.plugged) else null)
    }

    /** The battery watcher's look, once a minute, with a game or another app in front and the screen on. */
    fun tick(c: Context, plugged: Boolean, fps: Float? = null) = synchronized(lock) {
        val o = open(c) ?: return@synchronized
        put(c, o.copy(plugged = o.plugged || plugged, ticks = o.ticks + 1,
            fpsSum = o.fpsSum + (fps ?: 0f), fpsCount = o.fpsCount + if (fps != null) 1 else 0))
    }

    /** Back in Voltcap. [activeMs]: the time the game was really in front, when Android tells. */
    fun end(c: Context, activeMs: Long? = null, now: Long = System.currentTimeMillis(), b: Battery = battery(c)) = synchronized(lock) {
        val o = open(c) ?: return@synchronized
        put(c, null)
        val kept = all(c)
        val next = add(kept[o.key], o, activeMs, now, b) ?: return@synchronized
        val out = (kept + (o.key to next)).entries.sortedByDescending { it.value.at }.take(MAX_GAMES).associate { it.key to it.value }
        prefs(c).edit().putString(KEY_GAMES, gson.toJson(out)).apply()
    }

    /** [before] with the session [o] added, or null when the session says nothing (its frames still count when its battery doesn't). */
    internal fun add(before: Kept?, o: Open, activeMs: Long?, now: Long, b: Battery): Kept? {
        val old = before ?: Kept(o.platform)
        val minutes = (now - o.at) / 60_000.0
        val seen = minutes > 0 && o.ticks >= minutes * SEEN - 1 && (activeMs == null || activeMs / 60_000.0 >= minutes * SEEN)
        val drop = dropOf(o, b)
        val counts = minutes >= MIN_SESSION_MIN && seen && !o.plugged && !b.plugged && drop != null
        val frames = o.fpsCount > 0
        if (!counts && !frames) return null
        return old.copy(
            platform = o.platform, at = now,
            minutes = old.minutes + if (counts) minutes else 0.0, drop = old.drop + if (counts) drop!! else 0.0, sessions = old.sessions + if (counts) 1 else 0,
            fpsSum = old.fpsSum + o.fpsSum, fpsCount = old.fpsCount + o.fpsCount
        )
    }

    /** Percent used: from the battery's own counter when it agrees with the level (finer than whole percents), else the level. */
    private fun dropOf(o: Open, b: Battery): Double? {
        if (o.level <= 0f || b.level < 0f || b.level > o.level) return null
        val byLevel = (o.level - b.level).toDouble()
        if (o.charge <= 0L || b.charge <= 0L || b.charge > o.charge) return byLevel
        val byCharge = (o.charge - b.charge) * o.level.toDouble() / o.charge
        return if (kotlin.math.abs(byCharge - byLevel) <= 1.5) byCharge else byLevel
    }

    private fun drainOf(k: Collection<Kept>, from: From): Drain? {
        val minutes = k.sumOf { it.minutes }; val drop = k.sumOf { it.drop }
        return if (minutes >= ENOUGH_MIN && drop >= ENOUGH_DROP) Drain(drop * 60.0 / minutes, from, minutes) else null
    }

    /** What an hour of [game] uses: its own measurements, else its console's, else all games' - or null: nothing measured yet. */
    fun drain(all: Map<String, Kept>, game: Game): Drain? =
        all[game.stableKey]?.let { drainOf(listOf(it), From.GAME) }
            ?: drainOf(all.values.filter { it.platform == game.platform }, From.CONSOLE)
            ?: drainOf(all.values, From.GAMES)

    /** Any game: for "about 3 h of play left". */
    fun average(all: Map<String, Kept>): Drain? = drainOf(all.values, From.GAMES)

    /** At least five looks (five minutes) before a frame rate is told. */
    fun frames(all: Map<String, Kept>, key: String): Frames? = all[key]?.takeIf { it.fpsCount >= 5 }?.let { Frames(it.fpsSum / it.fpsCount, it.fpsCount) }
}
