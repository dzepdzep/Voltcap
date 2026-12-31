package com.shelf.launcher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shelf.launcher.ui.theme.ShelfTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Update 902: the same buttons in every window (tools/qa/INPUT_CONTRACT.md, "In a window or on a page"). The home's own are in [InputContract].
 *
 *  A  what is lit · B  back · L1 / R1  the tab, page or section before / after · L2 / R2  a big step through the list ·
 *  X  its order, or its second action · Y  its look, or put the view back · Start  options of what is lit.
 *
 * A window with nothing to step through gives L2 / R2 the same as L1 / R1, never something else.
 */
internal object WindowKeys {
    /** How many D-pad presses L2 / R2 is worth in a list. */
    const val JUMP = 5

    fun tab(k: Key): Int = when (k) { Key.ButtonL1 -> -1; Key.ButtonR1 -> 1; else -> 0 }
    fun jump(k: Key): Int = when (k) { Key.ButtonL2, Key.PageUp -> -1; Key.ButtonR2, Key.PageDown -> 1; else -> 0 }

    /** The tab [step] on from [at], round at the ends. */
    fun next(at: Int, step: Int, count: Int): Int = if (count <= 0) at else (at.coerceAtLeast(0) + step).mod(count)
}

/** L1 / R1 anywhere in this window: the tab before / after [at]. The press that opened it, still held, turns nothing. */
@Composable
internal fun Modifier.tabKeys(count: Int, at: Int, enabled: Boolean = true, onTab: (Int) -> Unit): Modifier {
    val pick by rememberUpdatedState(onTab)
    return onPreviewKeyEvent { e -> enabled && tabKey(e, count, at) { pick(it) } }
}

/** The same for a window that takes its keys in one place ([ShelfDialog]'s onKeys). */
internal fun tabKey(e: KeyEvent, count: Int, at: Int, onTab: (Int) -> Unit): Boolean {
    val step = WindowKeys.tab(e.key)
    if (step == 0 || count < 2) return false
    if (e.type == KeyEventType.KeyDown && e.nativeKeyEvent.repeatCount == 0) onTab(WindowKeys.next(at, step, count))
    return true
}

/** L2 / R2: [WindowKeys.JUMP] presses of ▲ ▼ at once, or [scroll] reads on where nothing can be lit. A list composes its rows as it goes: one step a frame. */
@Composable
internal fun Modifier.jumpKeys(scroll: (suspend (Int) -> Unit)? = null): Modifier {
    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val running = remember { arrayOfNulls<Job>(1) }
    return onKeyEvent { e ->
        val step = WindowKeys.jump(e.key)
        if (step == 0) return@onKeyEvent false
        if (e.type == KeyEventType.KeyDown && running[0]?.isActive != true) running[0] = scope.launch {
            for (i in 0 until WindowKeys.JUMP) {
                if (!focus.moveFocus(if (step > 0) FocusDirection.Down else FocusDirection.Up)) { if (i == 0) scroll?.invoke(step); break }
                withFrameNanos { }
            }
        }
        true
    }
}

/** What the shoulder buttons do here, in the one look used everywhere. Only while the buttons are in use: a finger has the tabs themselves. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun KeyHints(vararg hints: Pair<String, String>, modifier: Modifier = Modifier) {
    if (LocalInputModeManager.current.inputMode != InputMode.Keyboard) return
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        hints.forEach { (key, what) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlyphPill(key, panelInk())
                if (what.isNotEmpty()) {
                    Spacer(Modifier.width(5.dp))
                    WholeWordsText(what, color = ShelfTheme.textMuted, fontSize = 11.sp) // (907, D951: "Pag" / "e" at the largest text)
                }
            }
        }
    }
}
