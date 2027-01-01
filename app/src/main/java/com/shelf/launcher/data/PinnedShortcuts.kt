package com.shelf.launcher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Process
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Home-screen shortcuts other apps add, as games. DroidDeck (0.3.1+) offers "Add to home screen" for its Steam
 * and added games; Android sends that request to the default launcher — Voltcap — which used to ignore it. Now
 * Voltcap asks "Add to Voltcap?" (PinShortcutActivity) and the game shows up under the app's name ("DroidDeck"),
 * launching through the shortcut itself, exactly like the stock home screen would.
 *
 * Stored as plain lines "package\tshortcutId\tlabel" (device-only). The game's key is "shortcut:package/id".
 *
 * 931 (owner: PS5 games out of PXPlay): an app that offers a game as a home-screen *widget* instead (PXPlay 9) works the same way.
 * The widget is Voltcap's own, never shown; starting the game presses it ([launchWidget]). Its line has two more columns (the widget's
 * id, the console) and its key is "widget:package/name", so a game added again keeps its time and its art.
 */
object PinnedShortcuts {
    private const val PREFS = "pinned_shortcuts"
    private const val PREFIX = "shortcut:"
    private const val WIDGET = "widget:"

    data class Entry(val packageName: String, val id: String, val label: String, /** 931: the widget behind it, 0 = a shortcut. */ val widget: Int = 0, val platform: String = "") {
        val key get() = (if (widget != 0) WIDGET else PREFIX) + packageName + "/" + id
    }

    /** 931: a widget's entry for the game [name]. The id starts with a letter, so no number in a name is ever taken for a Steam AppID. */
    fun widgetEntry(pkg: String, name: String, widget: Int, platform: String) =
        Entry(pkg, "g-" + name.lowercase().filter { it.isLetterOrDigit() }.ifEmpty { "$widget" }, name.trim(), widget, platform)

    private val _version = MutableStateFlow(0)
    /** Bumps when a shortcut is added or removed (the library re-reads). */
    val version: StateFlow<Int> = _version

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(c: Context): List<Entry> =
        prefs(c).getString("list", null).orEmpty().lines().mapNotNull { line ->
            val p = line.split('\t')
            if (p.size < 3 || p[0].isBlank() || p[1].isBlank()) null else Entry(p[0], p[1], p[2], p.getOrNull(3)?.toIntOrNull() ?: 0, p.getOrNull(4).orEmpty())
        }

    private fun save(c: Context, list: List<Entry>) {
        prefs(c).edit().putString("list", list.joinToString("\n") { e ->
            (listOf(e.packageName, e.id, e.label) + if (e.widget != 0) listOf("${e.widget}", e.platform) else emptyList()).joinToString("\t") { it.replace('\t', ' ').replace('\n', ' ') }
        }).apply()
        _version.value++
    }

    fun add(c: Context, e: Entry) {
        val (old, rest) = load(c).partition { it.key == e.key }
        old.filter { it.widget != 0 && it.widget != e.widget }.forEach { com.shelf.launcher.ui.AppWidgets.delete(c, it.widget) }
        save(c, rest + e)
    }

    fun remove(c: Context, key: String) {
        val (gone, rest) = load(c).partition { it.key == key }
        gone.filter { it.widget != 0 }.forEach { com.shelf.launcher.ui.AppWidgets.delete(c, it.widget) }
        save(c, rest)
    }

    fun isShortcut(game: Game): Boolean = game.romPath?.let { it.startsWith(PREFIX) || it.startsWith(WIDGET) } == true

    /** Batch 522: the app a shortcut game belongs to ("com.droiddeck.launcher"), or null. */
    fun packageOf(game: Game): String? = parse(game.romPath.orEmpty())?.first

    private fun parse(key: String): Pair<String, String>? {
        if (!key.startsWith(PREFIX) && !key.startsWith(WIDGET)) return null
        val rest = key.substringAfter(':')
        val slash = rest.indexOf('/')
        if (slash <= 0 || slash == rest.length - 1) return null
        return rest.substring(0, slash) to rest.substring(slash + 1)
    }

    /** The games: platform = the app's name (DroidDeck → "Steam"), so they get their own category. */
    fun games(c: Context): List<Game> {
        val pm = c.packageManager
        return load(c).map { e ->
            // DroidDeck's games are Steam games: they go in the Steam category (art scraped like any Steam game).
            val appName = if (e.platform.isNotBlank()) e.platform
                else if (e.packageName == GameClients.DROIDDECK) "Steam"
                else if (e.packageName == GameClients.PXPLAY) "PS5" // (931: a PXPlay shortcut is a game on the PlayStation, not an app.)
                else runCatching { pm.getApplicationLabel(pm.getApplicationInfo(e.packageName, 0)).toString() }.getOrDefault("Shortcuts")
            Game(
                name = e.label,
                platform = appName,
                hue = (e.label.hashCode() and 0x7fffffff) % 360,
                sourceType = SourceType.ROM,
                romPath = e.key
            )
        }
    }

    /** Starts the shortcut (Voltcap must be the home app: Android only lets the launcher do this). */
    fun launch(c: Context, game: Game, options: android.os.Bundle?): LaunchOutcome {
        val (pkg, id) = parse(game.romPath.orEmpty()) ?: return LaunchOutcome.Error("This shortcut entry is broken.")
        load(c).firstOrNull { it.widget != 0 && it.key == game.romPath }?.let { return launchWidget(c, it) }
        if (Build.VERSION.SDK_INT < 25) return LaunchOutcome.Error("Shortcuts need Android 7.1 or newer.")
        val apps = c.getSystemService(LauncherApps::class.java) ?: return LaunchOutcome.Error("Android's launcher service isn't there.")
        if (!runCatching { apps.hasShortcutHostPermission() }.getOrDefault(false)) {
            return LaunchOutcome.Error("Only the home app can open shortcuts: make Voltcap your home app.")
        }
        return try {
            apps.startShortcut(pkg, id, null, options, Process.myUserHandle())
            LaunchOutcome.Launched
        } catch (e: android.content.ActivityNotFoundException) {
            LaunchOutcome.EmulatorNotFound(pkg)
        } catch (e: Exception) {
            // Removed or disabled in the app (a game uninstalled from DroidDeck, say).
            LaunchOutcome.Error("${game.name}: the app no longer has this shortcut (${e.plain()}). Add it again from the app.")
        }
    }

    /** (Tests: what its app drew into the widget; the simulator's widget host leaves it empty.) */
    internal var drawnFor: ((android.view.ViewGroup, Int) -> Unit)? = null

    /** 931: the widget drawn off screen, as its app last filled it in, or null when its app took it away. Main thread. */
    fun widgetView(c: Context, widget: Int): android.view.View? {
        val info = runCatching { com.shelf.launcher.ui.AppWidgets.manager(c).getAppWidgetInfo(widget) }.getOrNull() ?: return null
        return runCatching {
            com.shelf.launcher.ui.AppWidgets.host(c).createView(c.applicationContext, widget, info).also { v ->
                drawnFor?.invoke(v, widget)
                val d = c.resources.displayMetrics.density
                fun px(own: Int, atLeast: Int) = android.view.View.MeasureSpec.makeMeasureSpec(own.coerceAtLeast((atLeast * d).toInt()), android.view.View.MeasureSpec.EXACTLY)
                v.measure(px(info.minWidth, 250), px(info.minHeight, 110))
                v.layout(0, 0, v.measuredWidth, v.measuredHeight)
            }
        }.getOrNull()
    }

    /** 931: what a tap on the widget means: its largest key (a small "Wake up" or settings key beside it never wins); of two as large, the outer one. */
    internal fun widgetKey(root: android.view.View): android.view.View? = tree(root).filter { it.hasOnClickListeners() && it.isEnabled }.maxByOrNull { it.width.toLong() * it.height }

    /** 931: the words on the widget, the largest first: the game's name is one of them. */
    internal fun widgetWords(root: android.view.View, appName: String): List<String> =
        tree(root).filterIsInstance<android.widget.TextView>().sortedByDescending { it.textSize }.map { it.text?.toString().orEmpty().trim() }
            .filter { t -> t.count { it.isLetter() } >= 2 && !t.equals(appName, true) && t.lowercase() !in KEYS }.distinct().toList()

    private val KEYS = setOf("pxplay", "play", "start", "launch", "connect", "wake up", "wake-up", "wake", "remote play", "ps4", "ps5", "playstation", "playstation 4", "playstation 5", "loading", "loading...", "loading…", "offline", "online", "standby", "rest mode")

    /** Every view that is shown, from the outside in. */
    private fun tree(v: android.view.View): Sequence<android.view.View> = sequence {
        if (v.visibility == android.view.View.VISIBLE) {
            yield(v)
            if (v is android.view.ViewGroup) for (i in 0 until v.childCount) yieldAll(tree(v.getChildAt(i)))
        }
    }

    /** 931: presses the widget, as the home screen would. */
    private fun launchWidget(c: Context, e: Entry): LaunchOutcome {
        if (runCatching { c.packageManager.getApplicationInfo(e.packageName, 0) }.isFailure) return LaunchOutcome.EmulatorNotFound(e.packageName)
        val app = runCatching { c.packageManager.let { it.getApplicationLabel(it.getApplicationInfo(e.packageName, 0)).toString() } }.getOrDefault("its app")
        val view = widgetView(c, e.widget) ?: return LaunchOutcome.Error("${e.label}: $app took this game's widget away. Add the game again from $app.")
        val key = widgetKey(view) ?: return LaunchOutcome.Error("${e.label}: $app hasn't filled in this game's widget yet. Open $app once, then try again.")
        return if (runCatching { key.performClick() }.getOrDefault(false)) LaunchOutcome.Launched else LaunchOutcome.Error("${e.label}: $app didn't start it. Open $app and check the connection to your console.")
    }

    /** 931 (QA app: launching is blocked there): what starting this widget game would press. */
    fun widgetPlan(c: Context, game: Game): String? {
        val e = load(c).firstOrNull { it.widget != 0 && it.key == game.romPath } ?: return null
        val v = widgetView(c, e.widget) ?: return "widget gone"
        val k = widgetKey(v)
        return "widget ${e.packageName} key=${k?.let { "${it.javaClass.simpleName} ${it.width}x${it.height} of ${v.width}x${v.height}" } ?: "none"}"
    }
}
