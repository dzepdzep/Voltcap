package com.shelf.launcher.museum

import android.view.KeyEvent
import kotlin.math.abs

/** What a button in the museum asks for. */
enum class MuseumAct { LOOK, BEFORE, NEXT, MAP, VIEW, LEAVE, /** 958: Start: the small menu with the way back to Voltcap. */ MENU }

/**
 * 911: the controller while you walk: left stick (or the D-pad) walks, the right stick looks around, a trigger held walks faster. Only sets
 * [MuseumWalk]'s fields and says which button asked for what; the page does it. No drawing, so it is tested.
 */
class MuseumPad(private val walk: MuseumWalk) {
    private var lx = 0f; private var ly = 0f; private var rx = 0f; private var ry = 0f
    private var hatX = 0f; private var hatY = 0f
    private var trigger = false
    private val held = HashSet<Int>()
    // A finger on the left of the screen: the same as the left stick.
    private var tx = 0f; private var ty = 0f

    /** Sticks, D-pad as an axis, and triggers of one movement event. */
    fun sticks(lx: Float, ly: Float, rx: Float, ry: Float, hatX: Float, hatY: Float, trigger: Float) {
        this.lx = lx; this.ly = ly; this.rx = rx; this.ry = ry; this.hatX = hatX; this.hatY = hatY; this.trigger = trigger > 0.4f
        put()
    }

    fun finger(x: Float, y: Float) { tx = x; ty = y; put() }

    /** True = the museum took the button. [ask] gets what it means, once per press. */
    fun key(code: Int, down: Boolean, first: Boolean, ask: (MuseumAct) -> Unit): Boolean {
        val act = when (code) {
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_SPACE -> MuseumAct.LOOK
            KeyEvent.KEYCODE_BUTTON_L1 -> MuseumAct.BEFORE
            KeyEvent.KEYCODE_BUTTON_R1 -> MuseumAct.NEXT
            KeyEvent.KEYCODE_BUTTON_X -> MuseumAct.MAP
            KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_MENU -> MuseumAct.MENU
            KeyEvent.KEYCODE_BUTTON_Y -> MuseumAct.VIEW
            KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> MuseumAct.LEAVE
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_BUTTON_L2, KeyEvent.KEYCODE_BUTTON_R2 -> { if (down) held += code else held -= code; put(); return true }
            else -> return false
        }
        // (Leaving on letting go: the home screen under it must not get the second half of the press.)
        if (if (act == MuseumAct.LEAVE) !down else down && first) ask(act)
        return true
    }

    /** Lets go of everything: a card or the map opened, or another window is in front. */
    fun release() {
        lx = 0f; ly = 0f; rx = 0f; ry = 0f; hatX = 0f; hatY = 0f; trigger = false; held.clear(); tx = 0f; ty = 0f
        put()
    }

    private fun side(minus: Int, plus: Int) = (if (plus in held) 1f else 0f) - (if (minus in held) 1f else 0f)

    private fun put() {
        val dx = (hatX + side(KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT)).coerceIn(-1f, 1f)
        val dy = (hatY + side(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN)).coerceIn(-1f, 1f)
        walk.walkX = most(lx, tx); walk.walkY = -most(most(ly, ty), dy)
        // (The D-pad turns: with it alone you still get everywhere.)
        walk.lookX = most(rx, dx * 0.8f); walk.lookY = ry
        walk.run = trigger || KeyEvent.KEYCODE_BUTTON_L2 in held || KeyEvent.KEYCODE_BUTTON_R2 in held
    }

    private fun most(a: Float, b: Float) = if (abs(a) >= abs(b)) a else b
}
