package com.shelf.launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.window.DialogProperties
import com.shelf.launcher.ui.theme.LocalAppScale

/**
 * 870: every window of Voltcap's own (a popup, the game window, Settings) at the size chosen under Settings, Size & text. A Dialog is
 * a window of its own and starts with the system's size again, so "Size" and "Text size" only ever changed the home screen behind it.
 * The same as Compose's Dialog in everything else.
 */
@Composable
internal fun ScaledDialog(onDismissRequest: () -> Unit, properties: DialogProperties = DialogProperties(), content: @Composable () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest, properties) {
        val own = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides LocalAppScale.current.on(own), content = content)
    }
}

/** 870: Voltcap's own size settings as factors on the system's: [size] on everything, [text] on the letters alone. */
@androidx.compose.runtime.Immutable
internal data class AppScale(val size: Float = 1f, val text: Float = 1f) {
    fun on(d: Density): Density = if (size == 1f && text == 1f) d else Density(d.density * size, d.fontScale * text)
}
