package com.shelf.launcher.ui

import androidx.activity.enableEdgeToEdge
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.data.GameClients
import com.shelf.launcher.data.PinnedShortcuts
import com.shelf.launcher.ui.theme.ShelfLauncherTheme
import com.shelf.launcher.ui.theme.ShelfTheme

/**
 * "Add to home screen" from another app (DroidDeck's game shortcuts, a browser, an emulator…): Android asks the
 * home app — Voltcap — to confirm. A small card: Add to Voltcap / Cancel. Added shortcuts become games in a
 * category named after the app ([PinnedShortcuts]).
 *
 * 931: widgets too. Another app's widget ("Add to home screen" in PXPlay 9 on a game), or one picked here ([addGame], [addToBoard]):
 * as a game of its own, or on the second screen's Widget Board. Android's own question and the widget's own settings page come
 * between; whatever is cancelled leaves nothing behind.
 */
class PinShortcutActivity : ComponentActivity() {
    private enum class Step { SHORTCUT, WHERE, PICK, NONE, WAIT, LOOK, NAME }

    private var request: LauncherApps.PinItemRequest? = null
    private var step by mutableStateOf(Step.WAIT)
    private var appName by mutableStateOf("")
    private var words by mutableStateOf<List<String>>(emptyList())
    private var pkg = ""
    private var provider: ComponentName? = null
    private var choices: List<Pair<String, ComponentName>> = emptyList()
    private var asGame = true
    private val pxplayHere get() = runCatching { packageManager.getApplicationInfo(GameClients.PXPLAY, 0) }.isSuccess
    private var widget = 0
    private var kept = false

    override fun onCreate(savedInstanceState: Bundle?) {
        com.shelf.launcher.CrashGuard.install(this)
        super.onCreate(savedInstanceState)
        // Update 136: drawn edge to edge like Voltcap's home, with the bars hidden from the start. Without it Android
        // painted a black navigation-bar strip along the bottom while this window was open, even with the bar hidden.
        enableEdgeToEdge()
        runCatching { SystemBars.apply(window) }
        com.shelf.launcher.data.Features.init(this)
        if (Build.VERSION.SDK_INT < 26) { finish(); return }
        val apps = getSystemService(LauncherApps::class.java)
        val req = runCatching { apps?.getPinItemRequest(intent) }.getOrNull()
        val info = req?.shortcutInfo
        val picked = intent.getStringExtra(EXTRA_PACKAGE)
        val board = intent.getStringExtra(EXTRA_BOARD)?.let(ComponentName::unflattenFromString)
        request = req
        val offered = req?.takeIf { it.requestType == LauncherApps.PinItemRequest.REQUEST_TYPE_APPWIDGET }?.let { runCatching { it.getAppWidgetProviderInfo(this) }.getOrNull() }?.provider
        when {
            req != null && !req.isValid -> { finish(); return }
            info != null && req.requestType == LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT -> { pkg = info.`package`; step = Step.SHORTCUT }
            offered != null -> { pkg = offered.packageName; provider = offered; step = Step.WHERE }
            board != null -> { pkg = board.packageName; asGame = false }
            picked != null -> {
                pkg = picked
                choices = gameWidgetsFirst(AppWidgets.providers(this).filter { it.second.provider.packageName == picked }.map { (label, i) -> label.substringAfter(" · ") to i.provider })
                step = when (choices.size) { 0 -> Step.NONE; 1 -> Step.WAIT; else -> Step.PICK }
            }
            else -> { finish(); return }
        }
        val label = (info?.longLabel ?: info?.shortLabel)?.toString()?.takeIf { it.isNotBlank() } ?: info?.id.orEmpty()
        appName = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
        val theme = runCatching { com.shelf.launcher.data.ThemeStore(this).load() }.getOrNull()
        val appearance = runCatching { com.shelf.launcher.data.AppearanceStore(this).load() }.getOrNull()
        val add = {
            // accept() pins it for us (the app sees it as added); then it's a game in the library.
            if (info != null && runCatching { req!!.accept() }.getOrDefault(false)) {
                PinnedShortcuts.add(this, PinnedShortcuts.Entry(pkg, info.id, label))
            } else say("Android didn't add this shortcut. Try again from $appName.")
            finish()
        }
        setContent {
            val body: @Composable () -> Unit = {
                val close = { finish() }
                when (step) {
                    Step.SHORTCUT -> PinCard(label, "A shortcut from $appName. It shows up as a game under \"${if (pkg == GameClients.PXPLAY) "PlayStation 5" else appName}\" and opens that game directly.", close) {
                        Chip("Cancel", accent = false, onClick = close)
                        Chip("Add", accent = true, modifier = Modifier.initialFocus(), onClick = add)
                    }
                    Step.WHERE -> PinCard(appName, "$appName offers a widget. As a game it gets its own cover and starts with one press; on the Widget Board it shows on the second screen.", close) {
                        Chip("Cancel", accent = false, onClick = close)
                        Chip("Widget Board", accent = false) { asGame = false; begin(provider!!) }
                        Chip("As a game", accent = true, modifier = Modifier.initialFocus()) { asGame = true; begin(provider!!) }
                    }
                    Step.PICK -> PinCard("Which widget?", "$appName has more than one. Pick the one for a single game.", close) {
                        choices.forEachIndexed { i, (name, p) -> Chip(name, accent = i == 0, modifier = if (i == 0) Modifier.initialFocus() else Modifier) { begin(p) } }
                    }
                    Step.NONE -> PinCard("Nothing to add yet", if (pkg == GameClients.PXPLAY) (if (pxplayHere) "This PXPlay has no game widgets. They come with PXPlay 9: update it, then try again." else "PXPlay isn't on this handheld. It streams your PlayStation here; with version 9 or newer its games can be added to Voltcap.") else "$appName offers no widgets.", close) {
                        Chip("Close", accent = true, modifier = Modifier.initialFocus(), onClick = close)
                    }
                    Step.WAIT -> Box(Modifier.fillMaxSize()) // (Android's own question or the widget's settings page is in front)
                    Step.LOOK -> PinCard("One moment", "$appName is filling in its widget.", close) { Chip("Cancel", accent = false, modifier = Modifier.initialFocus(), onClick = close) }
                    Step.NAME -> WidgetGameCard(appName, words, playStation = pkg == GameClients.PXPLAY, onAdd = ::addGame, onCancel = close)
                }
            }
            if (theme != null && appearance != null) ShelfLauncherTheme(appTheme = theme, appearance = appearance) { body() }
            else ShelfLauncherTheme { body() }
        }
        if (board != null) begin(board) else if (picked != null && choices.size == 1) begin(choices[0].second)
    }

    private fun say(text: String) = android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_LONG).show()

    /** Takes a place for the widget and asks Android for it (it asks the person once per app). */
    private fun begin(p: ComponentName) {
        provider = p; step = Step.WAIT
        widget = runCatching { AppWidgets.host(this).allocateAppWidgetId() }.getOrDefault(0)
        if (widget == 0) { say("Android has no room for this widget."); finish(); return }
        if (runCatching { AppWidgets.manager(this).bindAppWidgetIdIfAllowed(widget, p) }.getOrDefault(false)) bound()
        else runCatching {
            @Suppress("DEPRECATION")
            startActivityForResult(Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widget).putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, p), ASK_BIND)
        }.onFailure { say("This Android doesn't let other apps show widgets."); finish() }
    }

    /** It is ours: an app that asked for it says itself which game it is, else the widget's own settings page does. */
    private fun bound() {
        val req = request
        if (req != null) {
            if (runCatching { req.accept(Bundle().apply { putInt(AppWidgetManager.EXTRA_APPWIDGET_ID, widget) }) }.getOrDefault(false)) done()
            else { say("Android didn't add this widget. Try again from $appName."); finish() }
            return
        }
        val settings = runCatching { AppWidgets.manager(this).getAppWidgetInfo(widget)?.configure }.getOrNull()
        if (settings == null) { done(); return }
        // (The host starts it, not an intent of our own: most of these pages aren't open to other apps.)
        runCatching { AppWidgets.host(this).startAppWidgetConfigureActivityForResult(this, widget, 0, ASK_SETTINGS, allowStart()) }
            .onFailure { say("$appName's settings for this widget didn't open."); finish() }
    }

    private fun allowStart(): Bundle? = if (Build.VERSION.SDK_INT >= 34) android.app.ActivityOptions.makeBasic()
        .setPendingIntentBackgroundActivityStartMode(android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED).toBundle() else null

    @Deprecated("Android's widget host only answers this way")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != ASK_BIND && requestCode != ASK_SETTINGS) return
        if (resultCode != RESULT_OK) finish() else if (requestCode == ASK_BIND) bound() else done()
    }

    private fun done() {
        if (!asGame) { WidgetBoardItems.add("app:$widget"); kept = true; say("Added to the Widget Board."); finish(); return }
        // Its app fills the widget in a moment later: up to three seconds for the game's name, then you type it.
        val main = android.os.Handler(mainLooper)
        fun look(left: Int) {
            if (isFinishing || isDestroyed) return
            words = PinnedShortcuts.widgetView(this, widget)?.let { PinnedShortcuts.widgetWords(it, appName) }.orEmpty()
            if (words.isEmpty() && left > 0) { step = Step.LOOK; main.postDelayed({ look(left - 1) }, 300) } else step = Step.NAME
        }
        look(10)
    }

    private fun addGame(name: String, platform: String) {
        PinnedShortcuts.add(this, PinnedShortcuts.widgetEntry(pkg, name, widget, platform))
        kept = true
        say("$name is in your library.")
        finish()
    }

    override fun onDestroy() {
        if (isFinishing && !kept && widget != 0) AppWidgets.delete(this, widget)
        super.onDestroy()
    }

    // Update 130: Hide navigation bar applies to this window too (it used to bring the bar back while open).
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) runCatching { SystemBars.apply(window) }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (keyCode == android.view.KeyEvent.KEYCODE_BUTTON_B) { finish(); return true }
        return super.onKeyDown(keyCode, event)
    }

    companion object {
        private const val EXTRA_PACKAGE = "voltcap_game_from"
        private const val EXTRA_BOARD = "voltcap_board_widget"
        private const val ASK_BIND = 931
        private const val ASK_SETTINGS = 932

        private fun open(c: Context, key: String, value: String) {
            runCatching { c.startActivity(Intent(c, PinShortcutActivity::class.java).putExtra(key, value).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }

        /** One game out of the app [pkg] (PXPlay) as a game here, through that app's own widget. */
        fun addGame(c: Context, pkg: String) = open(c, EXTRA_PACKAGE, pkg)

        /** The widget [provider] on the Widget Board. */
        fun addToBoard(c: Context, provider: ComponentName) = open(c, EXTRA_BOARD, provider.flattenToString())
    }
}

/** The small card in the middle: what is added, a line about it, [body] and the keys. */
@Composable
internal fun PinCard(title: String, line: String, onCancel: () -> Unit, body: (@Composable () -> Unit)? = null, keys: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).pointerInput(Unit) { detectTapGestures { onCancel() } }.imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.widthIn(max = 420.dp).padding(16.dp).clip(uiRounded(18.dp))
                .background(ShelfTheme.colors.surface.copy(alpha = 0.97f))
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(18.dp)
        ) {
            Text("Add to Voltcap", color = ShelfTheme.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = headingFont())
            Spacer(Modifier.height(6.dp))
            Text(title, color = ShelfTheme.colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(line, color = ShelfTheme.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
            if (body != null) { Spacer(Modifier.height(12.dp)); body() }
            Spacer(Modifier.height(14.dp))
            androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(8.dp)) { keys() }
        }
    }
}

/** The last step of a game out of a widget: its name (read off the widget when it shows one) and, for PXPlay, its console. */
@Composable
internal fun WidgetGameCard(appName: String, words: List<String>, playStation: Boolean, onAdd: (String, String) -> Unit, onCancel: () -> Unit) {
    var name by remember { mutableStateOf(words.firstOrNull().orEmpty()) }
    var platform by remember { mutableStateOf(if (playStation) "PS5" else "") }
    PinCard(
        if (words.isEmpty()) "Which game is it?" else "Is this the game?",
        "The name finds its cover and its story. Play opens it in $appName.", onCancel,
        body = {
            ShelfTextField(name, { name = it }, "The game's name", Modifier.fillMaxWidth())
            if (playStation) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PS5" to "PlayStation 5", "PS4" to "PlayStation 4").forEach { (id, label) -> Chip(label, accent = platform == id) { platform = id } }
                }
            }
        }
    ) {
        Chip("Cancel", accent = false, onClick = onCancel)
        Chip("Add", accent = true, enabled = name.isNotBlank(), modifier = if (name.isNotBlank()) Modifier.initialFocus() else Modifier) { if (name.isNotBlank()) onAdd(name.trim(), platform) }
    }
}

/** 933 (pure): an app's widgets with the ones for a game first (PXPlay lists its whole-console widget before "Start PS5 game"). */
internal fun <T> gameWidgetsFirst(all: List<Pair<String, T>>): List<Pair<String, T>> = all.sortedByDescending { Regex("\\bgames?\\b", RegexOption.IGNORE_CASE).containsMatchIn(it.first) }
