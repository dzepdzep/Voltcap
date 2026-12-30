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
        WindowInputWatch()
        CompositionLocalProvider(LocalDensity provides withRoom(LocalAppScale.current.on(own)), content = content)
    }
}

/**
 * 895: a key, touch or stick in this window counts as using Voltcap. A Dialog's input never passes the activity, so the second screen dimmed
 * a minute after Settings was opened, in the middle of using it.
 */
@Composable
private fun WindowInputWatch() {
    val window = (androidx.compose.ui.platform.LocalView.current.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return
    androidx.compose.runtime.DisposableEffect(window) {
        val original = window.callback
        if (original == null) return@DisposableEffect onDispose {}
        fun used() { SecondDim.poke(); HomeIdle.touchedElsewhere() }
        val wrapped = object : android.view.Window.Callback by original {
            override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean { used(); return original.dispatchKeyEvent(event) }
            override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean { used(); return original.dispatchTouchEvent(event) }
            override fun dispatchGenericMotionEvent(event: android.view.MotionEvent): Boolean { used(); return original.dispatchGenericMotionEvent(event) }
            // (Java default methods, which "by" leaves out)
            override fun onProvideKeyboardShortcuts(data: MutableList<android.view.KeyboardShortcutGroup>?, menu: android.view.Menu?, deviceId: Int) =
                original.onProvideKeyboardShortcuts(data, menu, deviceId)
            override fun onPointerCaptureChanged(hasCapture: Boolean) { if (android.os.Build.VERSION.SDK_INT >= 26) original.onPointerCaptureChanged(hasCapture) }
        }
        window.callback = wrapped
        onDispose { if (window.callback === wrapped) window.callback = original }
    }
}

/** 895: neither screen dims while this is on ([SecondDim.watch]). */
@Composable
internal fun KeepScreensLit(on: Boolean = true) {
    if (on) androidx.compose.runtime.DisposableEffect(Unit) { SecondDim.watch(true); onDispose { SecondDim.watch(false) } }
}

/** 870: Voltcap's own size settings as factors on the system's: [size] on everything, [text] on the letters alone. */
@androidx.compose.runtime.Immutable
internal data class AppScale(val size: Float = 1f, val text: Float = 1f) {
    fun on(d: Density): Density = if (size == 1f && text == 1f) d else Density(d.density * size, d.fontScale * text)
}

/** 894 (D907, D908): the least room Voltcap's screens are laid out for, on the shorter side - what Android keeps for its own display size too. */
internal const val LEAST_ROOM_DP = 320f

/**
 * 894 (Thor, 444 dp high): [d] with the parts no larger than leaves [LEAST_ROOM_DP] on a window [shortPx] short: the largest sizes together left 296
 * there and 40 of the 53 game windows had lines and keys cut. Never smaller than the handheld's own size ([ownDensity]); the letters keep their factor. Pure.
 */
internal fun densityWithRoom(d: Density, shortPx: Int, ownDensity: Float): Density {
    if (shortPx <= 0 || shortPx / d.density >= LEAST_ROOM_DP - 0.5f) return d
    val to = maxOf(shortPx / LEAST_ROOM_DP, minOf(d.density, ownDensity))
    return if (to < d.density) Density(to, d.fontScale) else d
}

/** [densityWithRoom] for the window this is drawn in (each screen's own). */
@Composable
internal fun withRoom(d: Density): Density {
    val context = androidx.compose.ui.platform.LocalContext.current
    val config = androidx.compose.ui.platform.LocalConfiguration.current
    val short = androidx.compose.runtime.remember(context, config) { shortSidePx(context) }
    return androidx.compose.runtime.remember(d, short) { densityWithRoom(d, short, android.util.DisplayMetrics.DENSITY_DEVICE_STABLE / 160f) }
}

private fun shortSidePx(context: android.content.Context): Int = runCatching {
    if (android.os.Build.VERSION.SDK_INT >= 30)
        context.getSystemService(android.view.WindowManager::class.java).currentWindowMetrics.bounds.let { minOf(it.width(), it.height()) }
    else context.resources.displayMetrics.let { minOf(it.widthPixels, it.heightPixels) }
}.getOrElse { context.resources.displayMetrics.let { minOf(it.widthPixels, it.heightPixels) } }
