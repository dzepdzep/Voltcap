package com.shelf.launcher.ui

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.shelf.launcher.data.Features
import com.shelf.launcher.device.audio.MixerNotification
import com.shelf.launcher.device.tune.GameNotification

/*
 * Settings › Device › Notifications (and a row on the Overlay page): switch off the notifications of the overlays and
 * the volume mixer.
 *
 * The mixer's is Voltcap's own choice, so its switch just works. The overlays run as a foreground service, and Android
 * requires it to have a notification (it turns a channel Voltcap itself lowers back on), so only the person can hide
 * it: its switch opens that channel in Android's settings, and reads back what was picked there. Hidden, the overlays
 * keep working; on Android 13+ they're still listed in the pull-down's "active apps" list.
 */

/** Which notification a row is about. */
internal enum class VoltNote { OVERLAY, MIXER }

/** Both switches (Device › Notifications). */
@Composable
internal fun NotificationSettings() {
    Column {
        MutedNote(
            "Hide the notifications Voltcap shows while you play. Hidden, everything keeps working; " +
                "the overlay one opens Android's switch for it (Android requires it while the overlays run, so only you can hide it)."
        )
        Spacer(Modifier.height(8.dp))
        NotificationSwitch(VoltNote.OVERLAY)
        if (com.shelf.launcher.device.audio.AppMixer.available(LocalContext.current)) NotificationSwitch(VoltNote.MIXER)
    }
}

/** One notification's switch. */
@Composable
internal fun NotificationSwitch(which: VoltNote) {
    val context = LocalContext.current
    // Read again whenever Voltcap comes back from Android's settings.
    var rev by remember { mutableIntStateOf(0) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val o = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                rev++
                // The notification follows what was picked there.
                if (which != VoltNote.MIXER) runCatching { GameNotification.refresh(context) }
            }
        }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }
    @Suppress("UNUSED_EXPRESSION") rev
    when (which) {
        VoltNote.MIXER -> SwitchRow(
            Icons.Filled.VolumeUp, "Volume mixer notification",
            "Per-app volume (− / +) in Android's pull-down. Off: no notification; the mixer (R1 › Mixer) still works.",
            Features.mixerNotification.state.value,
            { on ->
                Features.mixerNotification.value = on
                MixerNotification.refreshAsync(context)
            }
        )
        VoltNote.OVERLAY -> {
            val channel = GameNotification.CHANNEL_OVERLAY
            remember(Unit) { GameNotification.ensureChannels(context); 0 }
            val on = GameNotification.shown(context, channel)
            SwitchRow(
                Icons.Filled.Layers, "Overlay notification",
                "Size and opacity buttons for the overlays while you play." +
                    " Opens Android's switch for it" + (if (on) " — turn it off there to hide it." else " — it's hidden now; turn it on there to bring it back."),
                on,
                { openChannelSettings(context, channel) }
            )
        }
    }
    Spacer(Modifier.height(6.dp))
}

/** Android's page for one of Voltcap's notification channels (its app page before Android 8). */
private fun openChannelSettings(context: android.content.Context, channel: String) {
    val intent = if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        .putExtra(Settings.EXTRA_CHANNEL_ID, channel)
    else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:" + context.packageName))
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
}
