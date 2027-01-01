package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.ScaledDialog as Dialog
import com.shelf.launcher.ui.theme.ShelfTheme
import java.util.concurrent.TimeUnit

/**
 * Update 149: after Voltcap is updated, a short "What's new" card with that version's notes from its GitHub release
 * (the text given to tools\release\release.ps1). Once per version; not on a fresh install, not without notes.
 */
internal object WhatsNew {
    /** The version and its notes to show now, or null. */
    val shown = mutableStateOf<Pair<String, String>?>(null)

    fun check(context: android.content.Context) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences("whats_new", android.content.Context.MODE_PRIVATE)
        val now = com.shelf.launcher.data.AppUpdates.installed(app).first
        val last = prefs.getString("seen", null)
        if (last == now) return
        prefs.edit().putString("seen", now).apply()
        // A fresh install has nothing "new" to tell.
        if (last == null) return
        Thread {
            runCatching {
                val client = okhttp3.OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS).build()
                val url = "https://api.github.com/repos/${com.shelf.launcher.data.AppUpdates.REPO}/releases/tags/v$now"
                client.newCall(okhttp3.Request.Builder().url(url).header("Accept", "application/vnd.github+json").build()).execute().use { r ->
                    if (!r.isSuccessful) return@use
                    val notes = org.json.JSONObject(r.body?.string().orEmpty()).optString("body").trim()
                    if (notes.isNotEmpty()) shown.value = now to notes
                }
            }
        }.apply { isDaemon = true }.start()
    }
}

/** The card itself (shown by the home screen while [WhatsNew.shown] has something). */
@Composable
internal fun WhatsNewDialog(version: String, notes: String, onDismiss: () -> Unit) {
    // (837: the frame every other window has; the notes scroll in it, the button always shows.)
    ShelfDialog(Icons.Filled.AutoAwesome, "What's new", "Voltcap $version", onDismiss, widthFraction = 0.72f, footer = { Chip("OK", modifier = Modifier.initialFocus(), onClick = onDismiss) }) {
                ReadStop()
                // (Markdown marks from the release notes left out. 921: a section's name stands out, and a wrapped point stays in line
                // with its own first word - it was one grey block of text.)
                notes.lines().forEach { raw ->
                    val line = raw.trim().replace("**", "")
                    when {
                        line.isBlank() -> Spacer(Modifier.height(6.dp))
                        line.startsWith("#") -> Text(line.trimStart('#', ' '), color = ShelfTheme.accent, fontSize = 15.sp, lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                        line.startsWith("- ") || line.startsWith("* ") -> Row(Modifier.padding(vertical = 3.dp)) {
                            androidx.compose.material3.Icon(Icons.Filled.Check, null, tint = ShelfTheme.accent, modifier = Modifier.padding(top = 2.dp).size(15.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(line.drop(2).trim(), color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f))
                        }
                        else -> Text(line, color = ShelfTheme.colors.textPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
    }
}
