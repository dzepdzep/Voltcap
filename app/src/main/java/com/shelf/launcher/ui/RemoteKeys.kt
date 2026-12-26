package com.shelf.launcher.ui

import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import androidx.activity.findViewTreeOnBackPressedDispatcherOwner

/**
 * 838 (D688): the phone remote's buttons go to the window that has the controller. They went to the home screen's own window
 * always, so with a game's window, a Settings page or a menu open the D-pad moved the home behind it and B closed nothing.
 */
internal object RemoteKeys {
    fun codeOf(name: String): Int = when (name) {
        "UP" -> KeyEvent.KEYCODE_DPAD_UP; "DOWN" -> KeyEvent.KEYCODE_DPAD_DOWN
        "LEFT" -> KeyEvent.KEYCODE_DPAD_LEFT; "RIGHT" -> KeyEvent.KEYCODE_DPAD_RIGHT
        "A" -> KeyEvent.KEYCODE_BUTTON_A; "B" -> KeyEvent.KEYCODE_BUTTON_B
        "X" -> KeyEvent.KEYCODE_BUTTON_X; "Y" -> KeyEvent.KEYCODE_BUTTON_Y
        "START" -> KeyEvent.KEYCODE_BUTTON_START; "SELECT" -> KeyEvent.KEYCODE_BUTTON_SELECT
        "L1" -> KeyEvent.KEYCODE_BUTTON_L1; else -> KeyEvent.KEYCODE_BUTTON_R1
    }

    /** (Set by its test: the JVM gives no opened window the focus.) */
    internal var hasController: (View) -> Boolean = { it.hasWindowFocus() }

    /** The window of ours with the controller; [home] when Android can't say (before 10) or none has it. */
    fun target(home: View): View =
        if (android.os.Build.VERSION.SDK_INT < 29) home
        else runCatching { android.view.inspector.WindowInspector.getGlobalWindowViews().lastOrNull(hasController) }.getOrNull() ?: home

    /** One press of [name], as from a controller. On the main thread. */
    fun press(home: View, name: String) {
        val v = target(home)
        // (A key handed over like this doesn't end touch mode by itself, and nothing takes the focus in it.)
        if (v.isInTouchMode) runCatching { v.requestFocusFromTouch() }
        val code = codeOf(name)
        if (tap(v, code)) return
        // What Android makes of a button nobody took.
        when (code) {
            KeyEvent.KEYCODE_BUTTON_A -> tap(v, KeyEvent.KEYCODE_DPAD_CENTER)
            KeyEvent.KEYCODE_BUTTON_B -> v.findViewTreeOnBackPressedDispatcherOwner()?.onBackPressedDispatcher?.onBackPressed() ?: tap(v, KeyEvent.KEYCODE_BACK)
        }
    }

    private fun tap(v: View, code: Int): Boolean {
        val now = SystemClock.uptimeMillis()
        val down = v.dispatchKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, code, 0))
        val up = v.dispatchKeyEvent(KeyEvent(now, now + 40, KeyEvent.ACTION_UP, code, 0))
        return down || up
    }
}
